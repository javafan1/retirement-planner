package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.ui.MainWindow;
import com.daviddunn.retirementplanner.ui.views.AssumptionsView;
import com.daviddunn.retirementplanner.ui.views.ResultsSummaryView;
import com.daviddunn.retirementplanner.ui.wizard.NewPlanWizardTestSupport;
import javafx.scene.control.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static com.daviddunn.retirementplanner.ui.wizard.NewPlanWizardTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

class EstimatorDesktopTest {
    @TempDir Path directory;

    @BeforeAll static void start() throws Exception {
        NewPlanWizardTestSupport.startFx();
    }

    @ParameterizedTest
    @CsvSource({"I03null,true,CA-estCA,1800.95", "I03bas,false,CA-estCA,1800.95",
            "I03adv,true,CA-estCA,1800.95", "I03adv,false,CA-estCA,1800.95",
            "I03null,false,MI-coupleBothPension,3060.00",
            "I03bas,true,MI-couplePrimaryDiesNoExposurePensionSurv,1568.64",
            "I03adv,false,MI-coupleSpouseDiesNoExposureSpouseOnlyPensionSurv,1568.64",
            "I03adv,false,MI-product-SEP_IRA-PRIMARY,1535.32",
            "I03null,true,MI-coupleBothPensionBrokerRothEmployerReserve,3060.00",
            "I04null,true,MI-positiveClean,17821.38", "I04null,false,MI-positiveClean,17821.38",
            "I04bas,true,MI-positiveClean,17821.38", "I04bas,false,MI-positiveClean,17821.38",
            "I04adv,true,MI-positiveClean,17821.38", "I04adv,false,MI-positiveClean,17821.38"})
    void reviewAndRecalculateFromResults(String route, boolean preference, String profile, String stateTax) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var plan = fixtures.create(route + "-" + profile).plan();
        if (route.endsWith("null")) plan.copyFinancialCalculationModeFrom(fixtures.create("U01-MI-single").plan());
        var raw = plan.getFinancialCalculationMode();
        var saved = plan.getBasicStateTaxEstimatorAssumptions();
        var file = !profile.equals("CA-estCA") ? directory.resolve("plan.json")
                : Files.createDirectories(Path.of("target", "est-restore-1")).resolve(route + "-CA.json");
        new JsonRetirementPlanRepository().save(plan, file);
        try (var session = new TaxCompatibilityTest.Session(directory, preference)) {
            var controller = session.controller;
            controller.open(file);
            controller.getProjectionRestoration().toCompletableFuture().get(20, TimeUnit.SECONDS);
            var active = controller.getCurrentPlan();
            var window = new AtomicReference<MainWindow>();
            fx(() -> {
                window.set(new MainWindow(controller));
                AssumptionsView assumptions = field(window.get(), "assumptionsView");
                var editor = assumptions.planningModeView();
                window.get().createScene().getRoot().applyCss();
                var pane = (TitledPane) editor.lookup("#basic-state-estimator");
                assertTrue(pane.isVisible());
                assertFalse(pane.isDisabled());
                ComboBox<StateTaxJurisdiction> residence = field(editor, "residence");
                assertEquals(50, residence.getItems().size());
                residence.setValue(StateTaxJurisdiction.NY);
                assertTrue(pane.isDisabled());
                assumptions.cancelChanges();
                assertFalse(pane.isDisabled());
                assertEquals(saved.jurisdiction(), residence.getValue());
                pane.setExpanded(true);
                editor.applyCss();
                ResultsSummaryView results = field(window.get(), "resultsSummaryView");
                var recalculate = (Button) results.lookup("#recalculate-projection");
                ((Button) pane.getContent().lookup("#basic-state-save-draft")).fire();
                recalculate.fire();
                assertFalse(controller.isArkansasProjectionRunning());
                assertNull(controller.getAcceptedProjectionSnapshot());
                Label status = field(window.get(), "statusLabel");
                assertTrue(status.getText().contains("Review and Apply"), status::getText);
                ((Button) pane.getContent().lookup("#basic-state-accept")).fire();
                assertEquals(saved, active.getBasicStateTaxEstimatorAssumptions());
                recalculate.fire();
                assertTrue(controller.isArkansasProjectionRunning());
            });
            awaitPublication(controller);
            var original = controller.getAcceptedProjectionSnapshot();
            fx(() -> {
                assertTrue(original.independentEstimator());
                assertTrue(controller.currentProjectionDeterministicallyApplicable());
                assertEquals(raw, active.getFinancialCalculationMode());
                assertEquals(plan.getIndependentTaxPolicy(), active.getIndependentTaxPolicy());
                assertEquals(preference, controller.stateLocalIncomeTaxesEnabled());
                assertEquals(0, new BigDecimal(stateTax).compareTo(
                        controller.peekCurrentProjection().getYears().getFirst().getStateIncomeTax()));
                Label status = field(window.get(), "statusLabel");
                assertTrue(status.getText().contains(original.independentTaxDisclosure()), status::getText);
                ResultsSummaryView results = field(window.get(), "resultsSummaryView");
                Label range = field(results, "projectionRangeLabel");
                assertTrue(range.getText().contains(stateTax), range::getText);
                if (route.startsWith("I04")) {
                    assertTrue(range.getText().contains("NIIT: CALCULATED"), range::getText);
                    var year = controller.peekCurrentProjection().getFirstYear();
                    assertEquals(new BigDecimal("218.88"), year.getIncomeSources().stream()
                            .flatMap(source -> source.niit().stream()).findFirst().orElseThrow().tax());
                }
                controller.saveCurrentAsBaseline("Reviewed " + saved.planningRate() + "%");
                AssumptionsView assumptions = field(window.get(), "assumptionsView");
                var editor = assumptions.planningModeView();
                var content = ((TitledPane) editor.lookup("#basic-state-estimator")).getContent();
                ((TextField) content.lookup("#basic-state-rate")).setText("3");
                ((Button) content.lookup("#basic-state-accept")).fire();
                assertFalse(controller.currentProjectionDeterministicallyApplicable());
                assertTrue(controller.getProjectionSnapshotNotice().contains("Outdated"));
                assertEquals(original.id(), controller.getAcceptedProjectionSnapshot().id());
                assertEquals(saved, original.restoreExecutionPlan().getBasicStateTaxEstimatorAssumptions());
                ((Button) results.lookup("#recalculate-projection")).fire();
                assertTrue(controller.isArkansasProjectionRunning());
            });
            awaitPublication(controller);
            var edited = controller.getAcceptedProjectionSnapshot();
            assertEquals(original.planDocument(), edited.planDocument());
            assertNotEquals(original.inputDigest(), edited.inputDigest());
            assertTrue(edited.annual().years().getFirst().stateTax()
                    .compareTo(original.annual().years().getFirst().stateTax()) < 0);
            var copy = directory.resolve("edited.json");
            controller.saveAs(copy);
            controller.getSnapshotCopyCompletion().toCompletableFuture().get(30, TimeUnit.SECONDS);
            reopenAndSwap(controller, copy, original, edited);
        }
    }

    @ParameterizedTest
    @CsvSource({"L02,true,coupleBothPension,3060",
            "L02,true,couplePrimaryDiesRmdConvertSched,2803.97",
            "L02,true,couplePrimaryDiesRmdConvertSchedBen,3167.1",
            "L02adv,false,coupleSpouseDiesRmdConvertSched,2803.97",
            "L02adv,false,coupleSpouseDiesRmdConvertSchedBen,3211.07"})
    void legacyHouseholdRequiresExplicitEstimatorApply(String route, boolean preference,
                                                       String profile, BigDecimal finalTax) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var plan = fixtures.create(route + "-MI-" + profile).plan();
        var saved = plan.getBasicStateTaxEstimatorAssumptions();
        var file = directory.resolve("legacy.json");
        new JsonRetirementPlanRepository().save(plan, file);
        try (var session = new TaxCompatibilityTest.Session(directory, preference)) {
            var controller = session.controller;
            controller.open(file);
            controller.getProjectionRestoration().toCompletableFuture().get(20, TimeUnit.SECONDS);
            var active = controller.getCurrentPlan();
            var window = new AtomicReference<MainWindow>();
            fx(() -> {
                window.set(new MainWindow(controller));
                window.get().createScene().getRoot().applyCss();
                AssumptionsView assumptions = field(window.get(), "assumptionsView");
                var editor = assumptions.planningModeView();
                assertNull(active.getIndependentTaxPolicy());
                if (preference) {
                    assertTrue(controller.selectsFreshBasicEstimate());
                    assertEquals("Basic estimated state tax currently supports single-person plans only.",
                            controller.basicProjectionReadinessNotice());
                }
                var revision = controller.getSourcePlanRevision();
                var choice = (CheckBox) editor.lookup("#independent-estimator");
                assertNotNull(choice);
                choice.fire();
                assertNull(active.getIndependentTaxPolicy());
                ((Button) editor.lookup("#cancel-configuration")).fire();
                assertFalse(choice.isSelected());
                assertNull(active.getIndependentTaxPolicy());
                assertEquals(revision, controller.getSourcePlanRevision());
                choice.fire();
                ((Button) editor.lookup("#apply-configuration")).fire();
                assertTrue(active.getIndependentTaxPolicy().estimatorWithoutNiit());
                assertFalse(choice.isVisible());
                assertEquals(plan.getFinancialCalculationMode(), active.getFinancialCalculationMode());
                assertEquals(preference, controller.stateLocalIncomeTaxesEnabled());
                assertEquals(saved, active.getBasicStateTaxEstimatorAssumptions());
                plan.setIndependentTaxPolicy(active.getIndependentTaxPolicy());
                assertEquals(CompleteProjectionSnapshot.freeze(plan), CompleteProjectionSnapshot.freeze(active));
                assertFalse(controller.isArkansasProjectionRunning());
                assertNull(controller.getAcceptedProjectionSnapshot());
                ResultsSummaryView results = field(window.get(), "resultsSummaryView");
                ((Button) results.lookup("#recalculate-projection")).fire();
            });
            awaitPublication(controller);
            var original = controller.getAcceptedProjectionSnapshot();
            assertTrue(original.independentEstimator());
            assertEquals(0, finalTax.compareTo(original.annual().years().getLast().stateTax()));
            controller.saveCurrentAsBaseline("Before rate change");
            fx(() -> {
                AssumptionsView assumptions = field(window.get(), "assumptionsView");
                var pane = (TitledPane) assumptions.planningModeView().lookup("#basic-state-estimator");
                pane.setExpanded(true);
                ((TextField) pane.getContent().lookup("#basic-state-rate")).setText("3");
                ((Button) pane.getContent().lookup("#basic-state-accept")).fire();
                ResultsSummaryView results = field(window.get(), "resultsSummaryView");
                ((Button) results.lookup("#recalculate-projection")).fire();
            });
            awaitPublication(controller);
            var edited = controller.getAcceptedProjectionSnapshot();
            assertNotEquals(original.inputDigest(), edited.inputDigest());
            controller.save();
            reopenAndSwap(controller, file, original, edited);
        }
    }

    @org.junit.jupiter.api.Test
    void legacyEstimatorHistoryRetainsV3AcrossPolicyChange() throws Exception {
        var id = "L02-CA-estCA";
        var scenario = new CompatibilityFixtures(directory).create(id);
        try (var session = new TaxCompatibilityTest.Session(directory, true)) {
            var controller = session.controller;
            session.observe(id, scenario);
            var legacy = controller.getAcceptedProjectionSnapshot();
            assertEquals(3, legacy.version());
            controller.saveCurrentAsBaseline("Legacy estimator");
            fx(() -> {
                var window = new MainWindow(controller);
                window.createScene().getRoot().applyCss();
                AssumptionsView assumptions = field(window, "assumptionsView");
                var editor = assumptions.planningModeView();
                var choice = (CheckBox) editor.lookup("#independent-estimator");
                choice.fire();
                assertTrue(assumptions.save(controller.getCurrentPlan()));
                assertNull(controller.getCurrentPlan().getIndependentTaxPolicy());
                choice.fire();
                ((Button) editor.lookup("#apply-configuration")).fire();
                assertEquals(legacy.id(), controller.getAcceptedProjectionSnapshot().id());
                assertFalse(controller.currentProjectionDeterministicallyApplicable());
                ResultsSummaryView results = field(window, "resultsSummaryView");
                ((Button) results.lookup("#recalculate-projection")).fire();
            });
            awaitPublication(controller);
            var current = controller.getAcceptedProjectionSnapshot();
            assertTrue(current.independentEstimator());
            var file = directory.resolve("mixed.json");
            controller.saveAs(file);
            controller.getSnapshotCopyCompletion().toCompletableFuture().get(30, TimeUnit.SECONDS);
            reopenAndSwap(controller, file, legacy, current);
        }
    }

    private static void reopenAndSwap(ApplicationController controller, Path file,
                                      CompleteProjectionSnapshot original, CompleteProjectionSnapshot edited) throws Exception {
        controller.newPlan();
        controller.open(file);
        controller.getProjectionRestoration().toCompletableFuture().get(30, TimeUnit.SECONDS);
        assertEquals(edited.id(), controller.getAcceptedProjectionSnapshot().id());
        for (var expected : java.util.List.of(original, edited)) {
            assertTrue(controller.commitProjectionSwap(controller.prepareProjectionSwap()
                    .toCompletableFuture().get(30, TimeUnit.SECONDS)));
            controller.save();
            var current = controller.getAcceptedProjectionSnapshot();
            assertEquals(expected.id(), current.id());
            assertEquals(expected.annual(), current.annual());
            assertEquals(expected.restoreExecutionPlan().getBasicStateTaxEstimatorAssumptions(),
                    controller.getCurrentPlan().getBasicStateTaxEstimatorAssumptions());
            assertEquals(expected.restoreInputs().getIndependentTaxPolicy(), controller.getCurrentPlan().getIndependentTaxPolicy());
            assertTrue(controller.currentProjectionDeterministicallyApplicable());
        }
    }

    private static void awaitPublication(ApplicationController controller) throws Exception {
        long limit = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
        while (controller.isArkansasProjectionRunning() && System.nanoTime() < limit) pulses();
        fx(() -> {
            assertFalse(controller.isArkansasProjectionRunning());
            assertNotNull(controller.getAcceptedProjectionSnapshot());
        });
    }
}
