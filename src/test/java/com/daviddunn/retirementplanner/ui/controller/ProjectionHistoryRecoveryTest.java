package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.*;
import com.daviddunn.retirementplanner.app.socialsecurity.results.*;
import com.daviddunn.retirementplanner.domain.model.MortalityCategory;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.persistence.AnalysisSnapshotCodec;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.ui.MainWindow;
import com.daviddunn.retirementplanner.ui.socialsecurity.SnapshotFixtures;
import javafx.scene.control.*;
import javafx.stage.Window;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.File;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicReference;

import static com.daviddunn.retirementplanner.ui.wizard.NewPlanWizardTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

class ProjectionHistoryRecoveryTest {
    @TempDir Path directory;

    @BeforeAll static void start() throws Exception {
        startFx();
    }

    private static <T> T await(CompletionStage<T> task) throws Exception {
        return task.toCompletableFuture().get(30, TimeUnit.SECONDS);
    }

    private static AcceptedAnalysisCompletion completion(UUID owner, Path file) {
        var kind = AnalysisKind.COUPLE_WEIGHTED;
        return new AcceptedAnalysisCompletion(owner, file, kind, UUID.randomUUID(), Instant.now(),
                "a".repeat(64), "b".repeat(64), AnalysisVersions.algorithms(kind), AnalysisVersions.references(kind),
                SnapshotFixtures.couple(), SnapshotFixtures.context());
    }

    private static AnalyzerAssociation link(CompleteProjectionSnapshot projection, AcceptedAnalysisCompletion result) {
        return new AnalyzerAssociation(1, result.planId(), projection.id(), projection.inputDigest(),
                result.kind(), result.runId(), result.inputFingerprint(), result.contextFingerprint(),
                "0".repeat(64), "0".repeat(64), result.completedAt());
    }

    private Map<Path, String> inventory(Path file, UUID owner) throws Exception {
        var hashes = new HashMap<Path, String>();
        try (var files = Files.list(directory.resolve(".retirement-planner-projections").resolve(owner.toString()))) {
            for (var path : files.toList()) hashes.put(path, AnalysisSnapshotCodec.sha256(Files.readAllBytes(path)));
        }
        for (var path : List.of(file, directory.resolve("original.json.bak"), directory.resolve("original.json.bak.rp-owner"))) {
            hashes.put(path, AnalysisSnapshotCodec.sha256(Files.readAllBytes(path)));
        }
        return hashes;
    }

    @Test void cancelAndConfirmOnlyRemoveTheIncompatibleDependency() throws Exception {
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var c = session.controller;
            var file = directory.resolve("original.json");
            var target = directory.resolve("recovered.json");
            var original = c.newPlan(CompatibilityFixtures.planForResults(directory, "L02-MI-couple"));
            original.getHousehold().getPrimaryPerson().setMortalityCategory(MortalityCategory.MALE);
            original.getHousehold().getSpouse().setMortalityCategory(MortalityCategory.FEMALE);
            c.getCurrentProjection();
            c.saveCurrentAsBaseline("Legacy");
            c.invalidateProjection();
            c.getCurrentProjection();
            c.finishPlanSave(await(c.preparePlanSave(file, true)));
            await(c.getSnapshotCopyCompletion());
            var state = original.getProjectionState();
            var obsolete = completion(state.owner(), file);
            var compatible = completion(state.owner(), file);
            var links = List.of(link(original.getProjectionComponents().get(state.baseline().id()), obsolete),
                    link(c.getAcceptedProjectionSnapshot(), compatible));
            original.setProjectionState(new ProjectionRoleManifest(2, state.owner(), state.current(), state.baseline(), links));
            original.installPendingAnalyzerAssociations(Map.of(obsolete.runId(), obsolete, compatible.runId(), compatible));
            c.finishPlanSave(await(c.preparePlanSave(file, false)));
            c.getAnalysisResults().accept(obsolete);
            var slot = new AnalysisResultStore.Slot(state.owner(), obsolete.kind());
            assertEquals(AnalysisResultStore.Durability.SAVED, await(c.getAnalysisResults().whenSettled(slot)).durability());
            var component = directory.resolve(".retirement-planner-projections").resolve(state.owner().toString())
                    .resolve(state.baseline().id() + ".json.gz");
            EstimatorHistoryRepairTest.changeMedicareIncome(file, component, state.baseline().digest());
            var before = inventory(file, state.owner());
            c.newPlan();
            c.open(file);
            await(c.getProjectionRestoration());
            var active = c.getCurrentPlan();
            active.setIndependentTaxPolicy(CompatibilityFixtures.planForResults(directory, "I03-MI-couple").getIndependentTaxPolicy());
            c.markModified();
            c.invalidateProjection();
            var run = c.beginIndependentTaxProjection();
            await(run.completion());
            assertEquals(ApplicationController.ControlledProjectionStatus.ACCEPTED, c.finishControlledArkansasProjection(run));
            var current = c.getAcceptedProjectionSnapshot();
            var manifest = active.getProjectionState();
            var window = new AtomicReference<MainWindow>();
            var destination = new AtomicReference<File>();
            fx(() -> {
                window.set(new MainWindow(c) {
                    @Override protected File choosePlanSaveFile() { return destination.get(); }
                });
                window.get().createScene().getRoot().applyCss();
            });
            invokeSave(window.get(), false, false);
            invokeSave(window.get(), true, false); // Cancel the destination chooser.
            assertFalse(Files.exists(target));
            assertSame(active, c.getCurrentPlan());
            assertSame(manifest, active.getProjectionState());
            assertSame(current, c.getAcceptedProjectionSnapshot());
            assertTrue(c.isModified());
            assertEquals(before, inventory(file, state.owner()));
            var review = c.projectionRecoveryOffer().orElseThrow();
            assertEquals(Set.of(obsolete.runId()), review.excludedRuns());
            assertEquals(1, review.excludedPinCount());
            destination.set(target.toFile());
            invokeSave(window.get(), true, true);
            assertTrue(await(c.getSnapshotCopyCompletion()).isEmpty());
            assertEquals(target, c.getCurrentFile());
            assertFalse(c.isModified());
            c.newPlan();
            c.open(target);
            await(c.getProjectionRestoration());
            assertEquals(current.ownedBy(c.getAnalysisSessionId()), c.getAcceptedProjectionSnapshot());
            var result = c.getCurrentPlan().getProjectionState();
            assertNull(result.baseline());
            assertNull(c.getCurrentPlan().getBaseline());
            assertEquals(List.of(state.current().id()), result.pinnedProjections().stream().map(ProjectionRoleManifest.Reference::id).toList());
            assertEquals(1, result.associations().size());
            assertEquals(compatible.runId(), await(c.loadAssociatedAnalyzer(result.associations().getFirst())).runId());
            assertTrue(await(c.getAnalysisResults().load(new AnalysisResultStore.Slot(result.owner(), obsolete.kind()), target)).isEmpty());
            assertEquals(before, inventory(file, state.owner()));
        }
    }

    @Test void rejectedPinKeepsValidBaselineAndAllEditableInputs() throws Exception {
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var c = session.controller;
            var file = directory.resolve("original.json");
            var target = directory.resolve("recovered.json");
            var original = c.newPlan(CompatibilityFixtures.planForResults(directory, "L02-MI-couple"));
            c.getCurrentProjection();
            c.saveCurrentAsBaseline("Keep");
            var baseline = c.getAcceptedProjectionSnapshot();
            c.invalidateProjection();
            c.getCurrentProjection();
            c.finishPlanSave(await(c.preparePlanSave(file, true)));
            await(c.getSnapshotCopyCompletion());
            var state = original.getProjectionState();
            var obsolete = completion(state.owner(), file);
            var association = link(c.getAcceptedProjectionSnapshot(), obsolete);
            var rich = CompatibilityFixtures.planForResults(directory, "I03-MI-couplePrimaryDiesFullSchedOwner");
            rich.getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(
                    new OpeningRmdAccountData(2034, new BigDecimal("497000.12"), BigDecimal.ZERO, true));
            rich.assignPlanId(state.owner());
            rich.setBaseline(original.getBaseline());
            rich.setProjectionState(new ProjectionRoleManifest(2, state.owner(), null, state.baseline(),
                    List.of(association), List.of(state.current())));
            rich.setProjectionComponentSource(file);
            rich.installPendingAnalyzerAssociations(Map.of(obsolete.runId(), obsolete));
            new JsonRetirementPlanRepository().save(rich, file);
            var input = CompleteProjectionSnapshot.freeze(rich);
            var component = directory.resolve(".retirement-planner-projections").resolve(state.owner().toString())
                    .resolve(state.current().id() + ".json.gz");
            EstimatorHistoryRepairTest.changeMedicareIncome(file, component, state.current().digest());
            var before = inventory(file, state.owner());
            c.newPlan();
            c.open(file);
            await(c.getProjectionRestoration());
            var active = c.getCurrentPlan();
            var run = c.beginIndependentTaxProjection();
            await(run.completion());
            assertEquals(ApplicationController.ControlledProjectionStatus.ACCEPTED, c.finishControlledArkansasProjection(run));
            var current = c.getAcceptedProjectionSnapshot();
            assertEquals(input, CompleteProjectionSnapshot.freeze(active));
            assertThrows(ExecutionException.class, () -> await(c.preparePlanSave(target, true)));
            var review = c.projectionRecoveryOffer().orElseThrow();
            assertFalse(review.excludesBaseline());
            assertEquals(1, review.excludedPinCount());
            assertEquals(Set.of(obsolete.runId()), review.excludedRuns());
            var backup = Files.writeString(directory.resolve("conflict.json.bak"), "existing backup");
            assertThrows(ExecutionException.class, () -> await(c.prepareRecoveredCopy(directory.resolve("conflict.json"), review)));
            assertEquals("existing backup", Files.readString(backup));
            assertFalse(Files.exists(directory.resolve("conflict.json")));
            // A changed component after review must still fail the complete digest check.
            var evidence = Files.readAllBytes(component);
            Files.write(component, new byte[]{1});
            assertThrows(ExecutionException.class, () -> await(c.prepareRecoveredCopy(target, review)));
            assertSame(active, c.getCurrentPlan());
            assertFalse(Files.exists(target));
            Files.write(component, evidence);
            assertThrows(ExecutionException.class, () -> await(c.prepareRecoveredCopy(file.resolve("blocked.json"), review)));
            assertSame(active, c.getCurrentPlan());
            assertSame(current, c.getAcceptedProjectionSnapshot());
            assertEquals(before, inventory(file, state.owner()));
            c.finishPlanSave(await(c.prepareRecoveredCopy(target, review)));
            await(c.getSnapshotCopyCompletion());
            assertNotNull(c.getBaselineProjection());
            assertTrue(c.projectionRecoveryOffer().isEmpty());
            assertThrows(IllegalStateException.class, () -> c.prepareRecoveredCopy(directory.resolve("old.json"), review));
            c.newPlan();
            c.open(target);
            await(c.getProjectionRestoration());
            var copy = c.getCurrentPlan();
            assertEquals(input, CompleteProjectionSnapshot.freeze(copy));
            assertEquals(rich.getBasicStateTaxEstimatorAssumptions(), copy.getBasicStateTaxEstimatorAssumptions());
            assertEquals(current.ownedBy(c.getAnalysisSessionId()), c.getAcceptedProjectionSnapshot());
            assertEquals(baseline.ownedBy(c.getAnalysisSessionId()), copy.getProjectionComponents().get(baseline.id()));
            assertEquals(baseline.id(), copy.getBaseline().getProjectionSnapshotId());
            assertTrue(copy.getProjectionState().associations().isEmpty());
            assertTrue(copy.getProjectionState().pinnedProjections().isEmpty());
            assertEquals(before, inventory(file, state.owner()));
        }
    }

    private static void invokeSave(MainWindow window, boolean confirm, boolean published) throws Exception {
        fx(() -> {
            var text = new AtomicReference<String>();
            var responder = new javafx.animation.AnimationTimer() {
                @Override public void handle(long now) {
                    for (Window dialog : List.copyOf(Window.getWindows())) {
                        if (!(dialog.getScene().getRoot() instanceof DialogPane pane)) continue;
                        var save = pane.getButtonTypes().stream().filter(b -> b.getText().startsWith("Save Recovered Copy")).findFirst();
                        if (save.isPresent()) {
                            text.set(((Label) ((ScrollPane) pane.getContent()).getContent()).getText());
                            ((Button) pane.lookupButton(confirm ? save.get() : ButtonType.CANCEL)).fire();
                            return;
                        }
                        if (pane.getButtonTypes().contains(ButtonType.OK)) {
                            stop();
                            ((Button) pane.lookupButton(ButtonType.OK)).fire();
                        }
                    }
                }
            };
            responder.start();
            var save = MainWindow.class.getDeclaredMethod("onSave");
            save.setAccessible(true);
            try {
                assertEquals(published, save.invoke(window));
                var status = MainWindow.class.getDeclaredField("statusLabel");
                status.setAccessible(true);
                assertNotNull(text.get(), ((Label) status.get(window)).getText());
                assertTrue(text.get().contains("Baseline"));
                assertTrue(text.get().contains("COUPLE WEIGHTED"));
                assertTrue(text.get().contains("links — 1"));
            } finally {
                responder.stop();
            }
        });
    }
}
