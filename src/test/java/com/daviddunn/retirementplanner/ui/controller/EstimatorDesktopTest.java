package com.daviddunn.retirementplanner.ui.controller;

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
            "I03null,true,MI-coupleBothPensionBrokerRothEmployerReserve,3060.00"})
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
            controller.newPlan();
            controller.open(copy);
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
                assertTrue(controller.currentProjectionDeterministicallyApplicable());
            }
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
