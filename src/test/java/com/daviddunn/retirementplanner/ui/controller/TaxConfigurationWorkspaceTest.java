package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode;
import com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode;
import com.daviddunn.retirementplanner.domain.tax.TaxCalculationOptions;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.ui.MainWindow;
import com.daviddunn.retirementplanner.ui.views.AccountProjectionLedgerView;
import com.daviddunn.retirementplanner.ui.views.AssumptionsView;
import com.daviddunn.retirementplanner.ui.views.ResultsView;
import com.daviddunn.retirementplanner.ui.views.PlanningModeView;
import com.daviddunn.retirementplanner.ui.views.ResultsSummaryView;
import com.daviddunn.retirementplanner.ui.wizard.NewPlanWizardTestSupport;
import javafx.scene.control.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.concurrent.TimeUnit;

import static com.daviddunn.retirementplanner.ui.wizard.NewPlanWizardTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

class TaxConfigurationWorkspaceTest {
    @TempDir Path directory;
    private final JsonRetirementPlanRepository repository = new JsonRetirementPlanRepository();

    @BeforeAll static void start() throws Exception {
        NewPlanWizardTestSupport.startFx();
    }

    private record Desktop(PlanningModeView editor, ResultsSummaryView results, ResultsView yearly,
                           Button recalculate, Label status) {
        static Desktop create(ApplicationController controller) throws Exception {
            var reference = new java.util.concurrent.atomic.AtomicReference<Desktop>();
            fx(() -> reference.set(open(controller)));
            return reference.get();
        }

        static Desktop open(ApplicationController controller) throws Exception {
            var window = new MainWindow(controller);
            window.createScene().getRoot().applyCss();
            AssumptionsView assumptions = field(window, "assumptionsView");
            ResultsSummaryView results = field(window, "resultsSummaryView");
            return new Desktop(assumptions.planningModeView(), results, field(window, "resultsView"),
                    (Button) results.lookup("#recalculate-projection"),
                    field(window, "statusLabel"));
        }

        void verifyFrozenRole(ApplicationController controller, CompleteProjectionSnapshot accepted) {
            var disclosure = accepted.independentTaxDisclosure();
            var header = (Label) yearly.lookup("#yearly-applied-policy");
            assertTrue(header.getText().contains(disclosure), header::getText);
            if (accepted.annual().schemaVersion() == 9 && !accepted.rothSchedulingDisclosure().isEmpty()) {
                assertTrue(header.getText().contains(accepted.rothSchedulingDisclosure()), header::getText);
                assertEquals(accepted.rothConversionDisclosure(), results.prepareProjectionPdfReport().rothConversionDisclosure());
            }
            var ledger = new AccountProjectionLedgerView(controller);
            ledger.refreshProjections();
            var technical = (TitledPane) ledger.lookup("#ledger-technical");
            var details = ((Label) technical.getContent()).getText();
            assertTrue(details.contains(disclosure), details);
            assertTrue(details.contains(accepted.id().toString()), details);
            var pdf = results.prepareProjectionPdfReport().independentTaxDisclosure();
            assertTrue(pdf.contains(disclosure));
            assertTrue(pdf.contains(accepted.id().toString()));
        }

        void choose(StateIncomeTaxMode method, NiitCalculationMode niit) throws Exception {
            ((RadioButton) editor.lookup("#tax-method-" + method.name().toLowerCase(Locale.ROOT))).fire();
            ComboBox<NiitCalculationMode> selector = field(editor, "niitChoice");
            selector.setValue(niit);
        }

        void residence(StateTaxJurisdiction state) throws Exception {
            ComboBox<StateTaxJurisdiction> selector = field(editor, "residence");
            assertEquals(50, selector.getItems().size());
            selector.setValue(state);
        }

        void apply() {
            ((Button) editor.lookup("#apply-configuration")).fire();
        }

        void cancel() {
            ((Button) editor.lookup("#cancel-configuration")).fire();
        }

        String availability() {
            return ((Label) editor.lookup("#calculation-availability")).getText();
        }
    }

    @ParameterizedTest
    @CsvSource({"I03null,true", "I03null,false", "I03bas,true", "I03bas,false", "I03adv,true", "I03adv,false"})
    void allSixPairsPreserveRawPreferenceAndDormantReview(String route, boolean enabled) throws Exception {
        var plan = new CompatibilityFixtures(directory).create(route + "-MI-single").plan();
        var raw = plan.getFinancialCalculationMode();
        if (route.endsWith("null")) assertNull(raw);
        var review = plan.getBasicStateTaxEstimatorAssumptions();
        try (var session = new TaxCompatibilityTest.Session(directory, enabled)) {
            var controller = session.controller;
            controller.newPlan(plan);
            var desktop = Desktop.create(controller);
            for (var method : StateIncomeTaxMode.values()) {
                for (var niit : NiitCalculationMode.values()) {
                    var expected = new TaxCalculationOptions(method, niit);
                    var original = CompleteProjectionSnapshot.freeze(plan);
                    var revision = controller.getSourcePlanRevision();
                    fx(() -> {
                        desktop.choose(method, niit);
                        assertEquals(original, CompleteProjectionSnapshot.freeze(plan));
                        desktop.cancel();
                        assertEquals(original, CompleteProjectionSnapshot.freeze(plan));
                        assertEquals(revision, controller.getSourcePlanRevision());
                        desktop.choose(method, niit);
                        desktop.apply();
                        assertEquals(expected, plan.getIndependentTaxPolicy().options());
                        assertFalse(controller.isArkansasProjectionRunning());
                        assertNull(controller.getAcceptedProjectionSnapshot());
                        assertEquals(enabled, controller.stateLocalIncomeTaxesEnabled());
                    });
                    var file = directory.resolve(method.name() + niit.name() + ".json");
                    controller.saveAs(file);
                    controller.save();
                    var loaded = repository.load(file);
                    assertEquals(expected, loaded.getIndependentTaxPolicy().options());
                    assertEquals(raw, loaded.getFinancialCalculationMode());
                    assertEquals(review, loaded.getBasicStateTaxEstimatorAssumptions());
                }
            }
        }
    }

    @Test
    void legacyAdoptionAndResidenceReviewAreOneTransaction() throws Exception {
        var plan = new CompatibilityFixtures(directory).create("L02-MI-single").plan();
        try (var session = new TaxCompatibilityTest.Session(directory, true)) {
            var controller = session.controller;
            controller.newPlan(plan);
            var original = CompleteProjectionSnapshot.freeze(plan);
            fx(() -> {
                var desktop = Desktop.open(controller);
                var adopt = (CheckBox) desktop.editor.lookup("#adopt-independent-tax");
                for (boolean commit : new boolean[]{false, true}) {
                    adopt.fire();
                    desktop.choose(StateIncomeTaxMode.ESTIMATOR, NiitCalculationMode.ON);
                    desktop.residence(StateTaxJurisdiction.NY);
                    assertTrue(desktop.availability().contains("Review and Apply"), desktop::availability);
                    var pane = (TitledPane) desktop.editor.lookup("#basic-state-estimator");
                    pane.setExpanded(true);
                    ((Button) pane.getContent().lookup("#basic-state-accept")).fire();
                    assertEquals(original, CompleteProjectionSnapshot.freeze(plan));
                    desktop.recalculate.fire();
                    assertFalse(controller.isArkansasProjectionRunning());
                    if (commit) desktop.apply();
                    else {
                        desktop.cancel();
                        assertEquals(original, CompleteProjectionSnapshot.freeze(plan));
                        assertNull(plan.getIndependentTaxPolicy());
                    }
                }
                assertEquals(StateTaxJurisdiction.NY, plan.getBasicStateTaxEstimatorAssumptions().jurisdiction());
                assertEquals(StateTaxJurisdiction.NY, plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction());
                assertEquals(NiitCalculationMode.ON, plan.getIndependentTaxPolicy().options().niitMode());
                assertTrue(controller.blocksFreshBasicAnalysis());
                assertFalse(adopt.isVisible());
            });
        }
    }

    @Test
    void allSixMichiganRunsPublishOnlyOnRequestAndSurviveRefusal() throws Exception {
        var plan = new CompatibilityFixtures(directory).create("I03adv-MI-single").plan();
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var controller = session.controller;
            controller.newPlan(plan);
            var desktop = Desktop.create(controller);
            for (var method : StateIncomeTaxMode.values()) {
                for (var niit : NiitCalculationMode.values()) {
                    var previous = controller.getAcceptedProjectionSnapshot();
                    fx(() -> {
                        desktop.choose(method, niit);
                        desktop.apply();
                        assertSame(previous, controller.getAcceptedProjectionSnapshot());
                        assertFalse(controller.isArkansasProjectionRunning());
                        desktop.recalculate.fire();
                        assertTrue(controller.isArkansasProjectionRunning(), desktop.status::getText);
                    });
                    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
                    while (controller.isArkansasProjectionRunning() && System.nanoTime() < deadline) pulses();
                    fx(() -> {
                        assertFalse(controller.isArkansasProjectionRunning());
                        var accepted = controller.getAcceptedProjectionSnapshot();
                        assertNotNull(accepted, desktop.status::getText);
                        assertNotSame(previous, accepted);
                        assertEquals(new TaxCalculationOptions(method, niit),
                                accepted.restoreInputs().getIndependentTaxPolicy().options());
                        assertTrue(controller.currentProjectionDeterministicallyApplicable());
                        desktop.verifyFrozenRole(controller, accepted);
                    });
                }
            }
            var original = controller.getAcceptedProjectionSnapshot();
            fx(() -> {
                desktop.recalculate.fire();
                assertTrue(controller.isArkansasProjectionRunning());
                desktop.residence(StateTaxJurisdiction.AR);
                assertTrue(desktop.availability().contains("Arkansas"), desktop::availability);
                desktop.apply();
                assertFalse(controller.isArkansasProjectionRunning());
                assertFalse(controller.currentProjectionDeterministicallyApplicable());
                desktop.recalculate.fire();
                assertTrue(desktop.status.getText().contains("Arkansas"), desktop.status::getText);
                assertSame(original, controller.getAcceptedProjectionSnapshot());
                assertNotNull(controller.peekCurrentProjection());
                var disclosure = (Label) desktop.results.lookup("#summary-financial-calculation-mode");
                assertTrue(disclosure.getText().contains("Outdated projection"), disclosure::getText);
                assertTrue(disclosure.getText().contains(original.independentTaxDisclosure()));
                desktop.verifyFrozenRole(controller, original);
            });
            pulses();
            var file = directory.resolve("unsupported.json");
            controller.saveAs(file);
            controller.open(file);
            controller.getProjectionRestoration().toCompletableFuture().get(20, TimeUnit.SECONDS);
            assertEquals(original.id(), controller.getAcceptedProjectionSnapshot().id());
            assertFalse(controller.currentProjectionDeterministicallyApplicable());
            assertEquals(StateTaxJurisdiction.AR, controller.getCurrentPlan().getPlanningAssumptions()
                    .getStateTaxAssumptions().jurisdiction());
        }
    }

    @Test
    void detailedStateChangesPublishOnlyOnRequestAndRetainTheSelectedRole() throws Exception {
        checkDetailedChanges("I05null-MI-single", StateTaxJurisdiction.AZ, StateTaxJurisdiction.FL);
    }

    @Test
    void sharedZeroIncomePublishesOnlyOnRequestWithEitherNiitSelection() throws Exception {
        checkDetailedChanges("I05null-FL-positivePension", StateTaxJurisdiction.TX, StateTaxJurisdiction.FL);
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"Young", "PensionSurv", "Broker", "CondLife"})
    void youngIraStateRefusalRetainsThePriorDetailedRole(String source) throws Exception {
        var plan = new CompatibilityFixtures(directory).create("I05null-MI-couplePrimaryDies" + source).plan();
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var controller = session.controller;
            controller.newPlan(plan);
            var desktop = Desktop.create(controller);
            var states = new java.util.ArrayList<>(java.util.List.of(
                    StateTaxJurisdiction.MI, StateTaxJurisdiction.PA, StateTaxJurisdiction.IA));
            if (source.equals("PensionSurv")) states.add(StateTaxJurisdiction.AL);
            states.add(StateTaxJurisdiction.MI);
            for (var state : states) {
                var previous = controller.getAcceptedProjectionSnapshot();
                fx(() -> {
                    desktop.residence(state);
                    desktop.choose(StateIncomeTaxMode.FIFTY_STATES, NiitCalculationMode.OFF);
                    desktop.apply();
                    assertSame(previous, controller.getAcceptedProjectionSnapshot());
                    assertFalse(controller.isArkansasProjectionRunning());
                    desktop.recalculate.fire();
                    assertTrue(controller.isArkansasProjectionRunning(), desktop.status::getText);
                });
                long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
                while (controller.isArkansasProjectionRunning() && System.nanoTime() < deadline) pulses();
                fx(() -> {
                    assertFalse(controller.isArkansasProjectionRunning());
                    var accepted = controller.getAcceptedProjectionSnapshot();
                    assertNotNull(accepted, desktop.status::getText);
                    assertEquals(StateTaxJurisdiction.MI, accepted.annual().years().getFirst().state().jurisdiction());
                    assertEquals(source.equals("Young"), accepted.appliesOwnerAccessibleSuccessors());
                    if (state != StateTaxJurisdiction.MI) {
                        assertSame(previous, accepted);
                        assertFalse(controller.currentProjectionDeterministicallyApplicable());
                        assertTrue(desktop.status.getText().contains(state.displayName()), desktop.status::getText);
                    }
                    if (state == StateTaxJurisdiction.MI) assertTrue(controller.currentProjectionDeterministicallyApplicable());
                    desktop.verifyFrozenRole(controller, accepted);
                });
            }
        }
    }

    @Test
    void retirementConfigurationsPublishOnlyOnRequestWithEitherNiitSelection() throws Exception {
        for (var profile : java.util.List.of("reportedOwner", "reportedBen", "all18Owner", "all18Ben", "product-SEP_IRA-PRIMARY")) {
            checkDetailedChanges("I05null-MI-" + profile, StateTaxJurisdiction.MI, StateTaxJurisdiction.TX);
        }
    }

    @Test
    void scheduledDetailedChanges() throws Exception {
        checkDetailedChanges("I05null-MI-scheduledOwner", StateTaxJurisdiction.MI, StateTaxJurisdiction.TX);
    }

    private void checkDetailedChanges(String id, StateTaxJurisdiction... residences) throws Exception {
        var plan = new CompatibilityFixtures(directory).create(id).plan();
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var controller = session.controller;
            controller.newPlan(plan);
            var desktop = Desktop.create(controller);
            for (var state : residences) {
                var previous = controller.getAcceptedProjectionSnapshot();
                fx(() -> {
                    desktop.residence(state);
                    desktop.choose(StateIncomeTaxMode.FIFTY_STATES, NiitCalculationMode.OFF);
                    assertTrue(desktop.availability().contains("Eligibility will be checked"), desktop::availability);
                    desktop.apply();
                    assertFalse(controller.isArkansasProjectionRunning());
                    assertSame(previous, controller.getAcceptedProjectionSnapshot());
                    desktop.recalculate.fire();
                    assertTrue(controller.isArkansasProjectionRunning(), desktop.status::getText);
                });
                long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
                while (controller.isArkansasProjectionRunning() && System.nanoTime() < deadline) pulses();
                fx(() -> {
                    var accepted = controller.getAcceptedProjectionSnapshot();
                    assertNotNull(accepted, desktop.status::getText);
                    assertNotSame(previous, accepted);
                    assertEquals(state, accepted.annual().years().getFirst().state().jurisdiction());
                    assertTrue(accepted.independentTaxDisclosure().contains(state.displayName()));
                    assertNull(controller.getCurrentPlan().getFinancialCalculationMode());
                    desktop.verifyFrozenRole(controller, accepted);
                });
            }
            var original = controller.getAcceptedProjectionSnapshot();
            fx(() -> {
                desktop.recalculate.fire();
                desktop.choose(StateIncomeTaxMode.FIFTY_STATES, NiitCalculationMode.ON);
                desktop.apply();
                assertFalse(controller.isArkansasProjectionRunning());
                assertSame(original, controller.getAcceptedProjectionSnapshot());
                assertFalse(controller.currentProjectionDeterministicallyApplicable());
                desktop.verifyFrozenRole(controller, original);
                desktop.recalculate.fire();
                assertTrue(controller.isArkansasProjectionRunning(), desktop.status::getText);
            });
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
            while (controller.isArkansasProjectionRunning() && System.nanoTime() < deadline) pulses();
            fx(() -> {
                var modeled = controller.getAcceptedProjectionSnapshot();
                assertNotSame(original, modeled, desktop.status::getText);
                assertTrue(controller.currentProjectionDeterministicallyApplicable());
                assertEquals(original.annual().schemaVersion(), modeled.annual().schemaVersion());
                assertEquals(NiitCalculationMode.ON, modeled.restoreInputs().getIndependentTaxPolicy().options().niitMode());
                desktop.verifyFrozenRole(controller, modeled);
            });
        }
    }

    @Test
    void unsupportedDetailedIncomeExplainsTheApplicableProfile() throws Exception {
        var plan = new CompatibilityFixtures(directory).create("I05-FL-singlePension").plan();
        try (var session = new TaxCompatibilityTest.Session(directory, true)) {
            session.controller.newPlan(plan);
            var desktop = Desktop.create(session.controller);
            fx(() -> {
                assertTrue(desktop.availability().contains("one primary Traditional IRA"), desktop::availability);
                desktop.recalculate.fire();
                assertTrue(desktop.status.getText().contains("no other income"), desktop.status::getText);
                assertNull(session.controller.getAcceptedProjectionSnapshot());
            });
        }
    }

    @Test
    void waitForHistoryBeforeApplyingWithoutLosingTheDraft() throws Exception {
        var plan = new CompatibilityFixtures(directory).create("I03adv-MI-single").plan();
        var before = CompleteProjectionSnapshot.freeze(plan);
        fx(() -> {
            var view = new AssumptionsView();
            view.load(plan);
            var editor = view.planningModeView();
            new javafx.scene.Scene(editor).getRoot().applyCss();
            view.setTaxConfigurationReady(() -> false);
            ((RadioButton) editor.lookup("#tax-method-off")).fire();
            var apply = (Button) editor.lookup("#apply-configuration");
            apply.fire();
            assertTrue(view.hasPendingTaxConfiguration());
            assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
            view.setTaxConfigurationReady(() -> true);
            apply.fire();
            assertFalse(view.hasPendingTaxConfiguration());
            assertEquals(StateIncomeTaxMode.OFF, plan.getIndependentTaxPolicy().options().stateMode());
        });
    }

    @Test
    void arkansasChoiceCanBeStagedAndKeptDormantWithoutGrantingAdmission() throws Exception {
        var plan = new CompatibilityFixtures(directory).create("I05-MI-single").plan();
        try (var session = new TaxCompatibilityTest.Session(directory, true)) {
            session.controller.newPlan(plan);
            var desktop = Desktop.create(session.controller);
            var initial = CompleteProjectionSnapshot.freeze(plan);
            fx(() -> {
                var policy = (ComboBox<?>) desktop.editor.lookup("#arkansas-low-income-policy");
                for (boolean commit : new boolean[]{false, true}) {
                    desktop.residence(StateTaxJurisdiction.AR);
                    policy.getSelectionModel().selectLast();
                    assertTrue(desktop.availability().contains("Arkansas"));
                    desktop.choose(StateIncomeTaxMode.OFF, NiitCalculationMode.ON);
                    assertEquals(initial, CompleteProjectionSnapshot.freeze(plan));
                    if (commit) desktop.apply();
                    else desktop.cancel();
                }
                var settings = plan.getPlanningAssumptions().getStateTaxAssumptions();
                assertEquals(StateTaxJurisdiction.AR, settings.jurisdiction());
                assertEquals("REGULAR_TAX_ONLY_LOW_INCOME_RELIEF_NOT_MODELED", settings.arkansasLowIncomePolicy().name());
                assertNull(session.controller.getAcceptedProjectionSnapshot());
            });
        }
    }

    @Test
    void detailedPensionWithNiitPublishesTheAssumption() throws Exception {
        var plan = new CompatibilityFixtures(directory).create("I06-MI-indMI").plan();
        try (var session = new TaxCompatibilityTest.Session(directory, true)) {
            var controller = session.controller;
            controller.newPlan(plan);
            var desktop = Desktop.create(controller);
            fx(() -> desktop.recalculate.fire());
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
            while (controller.isArkansasProjectionRunning() && System.nanoTime() < deadline) pulses();
            fx(() -> {
                assertFalse(controller.isArkansasProjectionRunning());
                var accepted = controller.getAcceptedProjectionSnapshot();
                assertNotNull(accepted, desktop.status::getText);
                assertTrue(accepted.independentTaxDisclosure().contains(CompleteProjectionSnapshot.PENSION_NIIT_DISCLOSURE));
                desktop.verifyFrozenRole(controller, accepted);
                assertEquals(NiitCalculationMode.ON, plan.getIndependentTaxPolicy().options().niitMode());
            });
        }
    }

    @Test
    void disposableNativeInputs() throws Exception {
        var samples = Files.createDirectories(Path.of("target", "b3a-samples"));
        for (var id : new String[]{"I03adv-MI-single", "U01-MI-single", "L04-MI-single", "I06-IL-single", "I06-MI-indMI"}) {
            var plan = new CompatibilityFixtures(directory).create(id).plan();
            plan.getHousehold().getPrimaryPerson().setMortalityCategory(
                    com.daviddunn.retirementplanner.domain.model.MortalityCategory.MALE);
            var file = samples.resolve(id + ".json");
            repository.save(plan, file);
            assertEquals(CompleteProjectionSnapshot.freeze(plan), CompleteProjectionSnapshot.freeze(repository.load(file)));
        }
    }
}
