package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.persistence.AnalysisSnapshotCodec;
import com.daviddunn.retirementplanner.ui.MainWindow;
import com.daviddunn.retirementplanner.ui.views.AssumptionsView;
import com.daviddunn.retirementplanner.ui.views.ResultsSummaryView;
import javafx.scene.control.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.io.ByteArrayOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import static com.daviddunn.retirementplanner.ui.wizard.NewPlanWizardTestSupport.*;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.junit.jupiter.api.Assertions.*;

class EstimatorHistoryRepairTest {
    @TempDir Path directory;
    enum History { NONE, FEDERAL, REJECTED_CURRENT, REJECTED_BASELINE }

    @BeforeAll static void start() throws Exception {
        startFx();
    }

    @ParameterizedTest
    @EnumSource(History.class)
    void legacyMarriedHistoryAfterExplicitApply(History history) throws Exception {
        Path file = directory.resolve("married.json");
        Path fork = directory.resolve("copy.json");
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var c = session.controller;
            var plan = CompatibilityFixtures.planForResults(directory, "L02-MI-couple");
            c.newPlan(plan);
            assertNotNull(c.getCurrentProjection());
            var original = c.getAcceptedProjectionSnapshot();
            assertEquals(2, original.version());
            assertEquals(16, original.annual().schemaVersion());
            if (history != History.NONE) c.saveCurrentAsBaseline("Federal result");
            c.invalidateProjection();
            assertNotNull(c.getCurrentProjection());
            assertNotEquals(original.id(), c.getAcceptedProjectionSnapshot().id());
            save(c, file, true);
            save(c, file, false);
            var state = plan.getProjectionState();
            if (history == History.REJECTED_CURRENT || history == History.REJECTED_BASELINE) {
                var ref = history == History.REJECTED_CURRENT ? state.current() : state.baseline();
                var component = directory.resolve(".retirement-planner-projections")
                        .resolve(state.owner().toString()).resolve(ref.id() + ".json.gz");
                changeMedicareIncome(file, component, ref.digest());
            }
            var before = Files.readAllBytes(file);
            var backup = Files.readAllBytes(directory.resolve("married.json.bak"));
            reopen(c, file);
            if (history == History.REJECTED_CURRENT) {
                assertNull(c.getAcceptedProjectionSnapshot());
                assertTrue(c.getProjectionSnapshotNotice().contains("Current (FEDERAL_REPLAY_MEDICARE_MAGI)"));
            }
            if (history == History.REJECTED_BASELINE) {
                assertEquals(state.current().id(), c.getAcceptedProjectionSnapshot().id());
                assertTrue(c.getProjectionSnapshotNotice().contains("Baseline (FEDERAL_REPLAY_MEDICARE_MAGI)"));
            }
            if (history == History.FEDERAL) assertEquals(state.current().id(), c.getAcceptedProjectionSnapshot().id());

            var uncaught = new AtomicReference<Throwable>();
            var previous = new AtomicReference<Thread.UncaughtExceptionHandler>();
            var results = new AtomicReference<ResultsSummaryView>();
            try {
                fx(() -> {
                    previous.set(Thread.currentThread().getUncaughtExceptionHandler());
                    Thread.currentThread().setUncaughtExceptionHandler((thread, ex) -> uncaught.compareAndSet(null, ex));
                    var window = new MainWindow(c);
                    window.createScene().getRoot().applyCss();
                    AssumptionsView assumptions = field(window, "assumptionsView");
                    var editor = assumptions.planningModeView();
                    ((CheckBox) editor.lookup("#adopt-independent-tax")).fire();
                    ((javafx.scene.control.RadioButton) editor.lookup("#tax-method-estimator")).fire();
                    ((Button) editor.lookup("#apply-configuration")).fire();
                    results.set(field(window, "resultsSummaryView"));
                    ((Button) results.get().lookup("#recalculate-projection")).fire();
                });
                long limit = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
                while (c.isArkansasProjectionRunning() && System.nanoTime() < limit) pulses();
                fx(() -> {
                    assertFalse(c.isArkansasProjectionRunning());
                    assertTrue(c.getAcceptedProjectionSnapshot().independentEstimator());
                    TableView<?> table = field(results.get(), "projectionTable");
                    assertFalse(table.getItems().isEmpty());
                    table.getSelectionModel().selectFirst();
                    table.getSelectionModel().selectLast();
                });
                assertNull(uncaught.get(), () -> String.valueOf(uncaught.get()));
                fx(() -> {
                    Label notice = field(results.get(), "comparisonModeText");
                    if (history == History.REJECTED_BASELINE) {
                        assertTrue(notice.getText().contains("unavailable"), notice::getText);
                    } else if (history != History.NONE) {
                        assertNotNull(c.getBaselineProjection());
                        assertTrue(notice.getText().contains("different state"), notice::getText);
                    }
                    assertNull(field(results.get(), "pdfBaselineComparison"));
                });
            } finally {
                fx(() -> Thread.currentThread().setUncaughtExceptionHandler(previous.get()));
            }
            var current = c.getAcceptedProjectionSnapshot();
            assertEquals(4, current.version());
            assertEquals(21, current.annual().schemaVersion());
            if (history == History.REJECTED_BASELINE) {
                for (boolean copy : new boolean[]{false, true}) {
                    var error = assertThrows(ExecutionException.class, () -> save(c, copy ? fork : file, copy));
                    Throwable root = error;
                    while (root.getCause() != null) root = root.getCause();
                    assertInstanceOf(IllegalArgumentException.class, root);
                    assertTrue(root.getMessage().contains("Medicare"), root::getMessage);
                    var diagnostics = c.getPlanSaveDiagnostics();
                    assertEquals(", componentRole=BASELINE, authority=LEGACY_FEDERAL_ONLY, completeVersion=2, annualSchema=16"
                                    + ", worker=FEDERAL-ONLY-STATE-LOCAL-OFF-V1",
                            diagnostics.projectionContext());
                    assertEquals("FEDERAL_REPLAY_MEDICARE_MAGI",
                            com.daviddunn.retirementplanner.persistence.PlanSaveDiagnostics.failureReason(error));
                    assertFalse(diagnostics.fileWritingStarted());
                    assertFalse(diagnostics.atomicReplacementAttempted());
                    assertArrayEquals(before, Files.readAllBytes(file));
                    assertArrayEquals(backup, Files.readAllBytes(directory.resolve("married.json.bak")));
                    assertFalse(Files.exists(fork));
                    assertEquals(state.baseline().id(), c.getCurrentPlan().getProjectionState().baseline().id());
                    assertSame(current, c.getAcceptedProjectionSnapshot());
                }
                var sourcePlan = c.getCurrentPlan();
                var frozen = CompleteProjectionSnapshot.freeze(sourcePlan);
                var settings = sourcePlan.getBasicStateTaxEstimatorAssumptions();
                var consent = c.projectionRecoveryOffer().orElseThrow();
                assertTrue(consent.excludesBaseline());
                assertTrue(consent.dependentAssociations().isEmpty());
                assertThrows(IllegalStateException.class, () -> c.prepareRecoveredCopy(file, consent));
                assertThrows(IllegalStateException.class, () -> c.prepareRecoveredCopy(fork, null));
                Path existing = Files.writeString(directory.resolve("existing.json"), "preserve");
                assertThrows(ExecutionException.class, () -> c.prepareRecoveredCopy(existing, consent)
                        .toCompletableFuture().get(30, TimeUnit.SECONDS));
                assertEquals("preserve", Files.readString(existing));
                assertSame(sourcePlan, c.getCurrentPlan());
                assertEquals(file, c.getCurrentFile());
                var receipt = c.prepareRecoveredCopy(fork, consent).toCompletableFuture().get(30, TimeUnit.SECONDS);
                assertSame(sourcePlan, c.getCurrentPlan());
                c.finishPlanSave(receipt);
                c.getSnapshotCopyCompletion().toCompletableFuture().get(30, TimeUnit.SECONDS);
                assertEquals(fork, c.getCurrentFile());
                assertNotEquals(sourcePlan.getPlanId(), c.getCurrentPlan().getPlanId());
                assertNull(c.getCurrentPlan().getBaseline());
                assertNull(c.getCurrentPlan().getProjectionState().baseline());
                assertRole(current, c.getAcceptedProjectionSnapshot());
                save(c, fork, false);
                var next = directory.resolve("next.json");
                save(c, next, true);
                reopen(c, next);
                assertEquals(frozen, CompleteProjectionSnapshot.freeze(c.getCurrentPlan()));
                assertEquals(settings, c.getCurrentPlan().getBasicStateTaxEstimatorAssumptions());
                assertRole(current, c.getAcceptedProjectionSnapshot());
                verifyIndependentComparison(c, next, current);
                var edited = c.getAcceptedProjectionSnapshot();
                for (var expected : java.util.List.of(current, edited)) {
                    assertTrue(c.commitProjectionSwap(c.prepareProjectionSwap().toCompletableFuture().get(30, TimeUnit.SECONDS)));
                    save(c, next, false);
                    reopen(c, next);
                    assertRole(expected, c.getAcceptedProjectionSnapshot());
                }
                assertArrayEquals(before, Files.readAllBytes(file));
                assertArrayEquals(backup, Files.readAllBytes(directory.resolve("married.json.bak")));
                return;
            }
            save(c, file, false);
            save(c, fork, true);
            reopen(c, fork);
            assertRole(current, c.getAcceptedProjectionSnapshot());
            if (history == History.NONE) {
                assertNull(c.getBaselineProjection());
                verifyIndependentComparison(c, fork, current);
                return;
            }
            for (var expected : java.util.List.of(original, current)) {
                assertTrue(c.commitProjectionSwap(c.prepareProjectionSwap().toCompletableFuture().get(30, TimeUnit.SECONDS)));
                assertRole(expected, c.getAcceptedProjectionSnapshot());
                save(c, fork, false);
                reopen(c, fork);
                assertRole(expected, c.getAcceptedProjectionSnapshot());
                assertNotNull(c.getBaselineProjection());
            }
        }
    }

    @Test
    void applyingNewInputsDuringOpenKeepsOnlyTheUnchangedBaseline() throws Exception {
        var file = directory.resolve("pending.json");
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var c = session.controller;
            c.newPlan(CompatibilityFixtures.planForResults(directory, "L02-MI-coupleBothPension"));
            c.getCurrentProjection();
            c.saveCurrentAsBaseline("Before edit");
            var baseline = c.getAcceptedProjectionSnapshot();
            c.invalidateProjection();
            c.getCurrentProjection();
            save(c, file, true);
            c.newPlan();
            var release = new java.util.concurrent.CountDownLatch(1);
            var barrier = c.getAnalysisResults().background(() -> {
                assertTrue(release.await(30, TimeUnit.SECONDS));
                return null;
            });
            try {
                c.open(file);
                assertFalse(c.getProjectionRestoration().toCompletableFuture().isDone());
                c.getCurrentPlan().setIndependentTaxPolicy(CompatibilityFixtures
                        .planForResults(directory, "I03-MI-coupleBothPension").getIndependentTaxPolicy());
                c.invalidateProjection();
            } finally {
                release.countDown();
            }
            barrier.toCompletableFuture().get(30, TimeUnit.SECONDS);
            c.getProjectionRestoration().toCompletableFuture().get(30, TimeUnit.SECONDS);
            assertNull(c.peekCurrentProjection());
            assertNull(c.getAcceptedProjectionSnapshot());
            assertNotNull(c.getBaselineProjection());
            var run = c.beginIndependentTaxProjection();
            run.completion().toCompletableFuture().get(30, TimeUnit.SECONDS);
            assertEquals(ApplicationController.ControlledProjectionStatus.ACCEPTED, c.finishControlledArkansasProjection(run));
            assertRole(baseline, c.getCurrentPlan().getProjectionComponents().get(baseline.id()));
        }
    }

    private static void verifyIndependentComparison(ApplicationController c, Path file,
                                                    CompleteProjectionSnapshot baseline) throws Exception {
        c.saveCurrentAsBaseline("First independent estimate");
        var window = new AtomicReference<MainWindow>();
        fx(() -> {
            window.set(new MainWindow(c));
            window.get().createScene().getRoot().applyCss();
        });
        for (String rate : java.util.List.of("3", "2")) {
            var previous = c.getAcceptedProjectionSnapshot();
            fx(() -> {
                AssumptionsView assumptions = field(window.get(), "assumptionsView");
                var pane = (TitledPane) assumptions.planningModeView().lookup("#basic-state-estimator");
                pane.setExpanded(true);
                ((TextField) pane.getContent().lookup("#basic-state-rate")).setText(rate);
                ((Button) pane.getContent().lookup("#basic-state-accept")).fire();
                ((Button) assumptions.planningModeView().lookup("#apply-configuration")).fire();
                ResultsSummaryView results = field(window.get(), "resultsSummaryView");
                ((Button) results.lookup("#recalculate-projection")).fire();
            });
            long limit = System.nanoTime() + TimeUnit.SECONDS.toNanos(30);
            while (c.isArkansasProjectionRunning() && System.nanoTime() < limit) pulses();
            fx(() -> {
                assertFalse(c.isArkansasProjectionRunning());
                assertNotEquals(previous.inputDigest(), c.getAcceptedProjectionSnapshot().inputDigest());
                ResultsSummaryView results = field(window.get(), "resultsSummaryView");
                com.daviddunn.retirementplanner.domain.baseline.ProjectionComparison comparison =
                        field(results, "pdfBaselineComparison");
                assertNotNull(comparison);
                assertTrue(comparison.getTotalTaxesChange().signum() < 0);
                TableView<?> table = field(results, "projectionTable");
                table.getSelectionModel().selectFirst();
                assertSame(comparison, field(results, "pdfBaselineComparison"));
            });
        }
        var edited = c.getAcceptedProjectionSnapshot();
        save(c, file, false);
        reopen(c, file);
        assertRole(edited, c.getAcceptedProjectionSnapshot());
        assertRole(baseline, c.getCurrentPlan().getProjectionComponents().get(baseline.id()));
        assertTrue(c.compareProjections().getTotalTaxesChange().signum() < 0);
    }

    private static void assertRole(CompleteProjectionSnapshot expected, CompleteProjectionSnapshot actual) {
        assertEquals(expected.id(), actual.id());
        assertEquals(expected.sourcePlanId(), actual.sourcePlanId());
        assertEquals(expected.inputDigest(), actual.inputDigest());
        assertEquals(expected.version(), actual.version());
        assertEquals(expected.provenance(), actual.provenance());
        assertEquals(expected.annual(), actual.annual());
    }

    private static void save(ApplicationController c, Path file, boolean fork) throws Exception {
        c.finishPlanSave(c.preparePlanSave(file, fork).toCompletableFuture().get(30, TimeUnit.SECONDS));
        c.getSnapshotCopyCompletion().toCompletableFuture().get(30, TimeUnit.SECONDS);
    }

    private static void reopen(ApplicationController c, Path file) throws Exception {
        c.newPlan();
        c.finishPlanOpen(c.preparePlanOpen(file).toCompletableFuture().get(30, TimeUnit.SECONDS));
        c.getProjectionRestoration().toCompletableFuture().get(30, TimeUnit.SECONDS);
    }

    // Match the pre-G1H-4 MAGI from g1h3-medicare.jsonl for L01-MI-couple.
    // Repair the outer checksum so the test reaches the economic replay check.
    static void changeMedicareIncome(Path file, Path component, String digest) throws Exception {
        String raw;
        try (var input = new GZIPInputStream(Files.newInputStream(component))) {
            raw = new String(input.readAllBytes(), UTF_8);
        }
        var changed = raw.replaceAll("\"magi\":[0-9.]+", "\"magi\":30000.00");
        assertNotEquals(raw, changed);
        var bytes = new ByteArrayOutputStream();
        try (var output = new GZIPOutputStream(bytes)) {
            output.write(changed.getBytes(UTF_8));
        }
        Files.write(component, bytes.toByteArray());
        Files.writeString(file, Files.readString(file).replace(digest, AnalysisSnapshotCodec.sha256(bytes.toByteArray())));
    }
}
