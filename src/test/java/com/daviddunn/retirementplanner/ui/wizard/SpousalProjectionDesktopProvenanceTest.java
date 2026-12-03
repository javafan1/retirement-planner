package com.daviddunn.retirementplanner.ui.wizard;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.SpousalInheritancePlanningEvidence;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;
import com.daviddunn.retirementplanner.domain.projection.SpousalInheritanceAdmission;
import com.daviddunn.retirementplanner.persistence.JsonApplicationSettingsRepository;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.ui.MainWindow;
import com.daviddunn.retirementplanner.ui.MainWindowTestSupport;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import javafx.application.Platform;
import javafx.scene.Parent;
import javafx.scene.control.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static com.daviddunn.retirementplanner.ui.wizard.NewPlanWizardTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

class SpousalProjectionDesktopProvenanceTest {
    @BeforeAll
    static void initializeFx() throws Exception { startFx(); }

    @ParameterizedTest
    @CsvSource({"FL,SPOUSE_AS_OWNER,false", "FL,SPOUSE_AS_BENEFICIARY,false",
            "FL,SPOUSE_AS_OWNER,true", "FL,SPOUSE_AS_BENEFICIARY,true", "MI,SPOUSE_AS_OWNER,false"})
    void newWizardAndDesktopRecalculatePublishTheDisplayedFrozenResult(StateTaxJurisdiction state,
            SpousalInheritanceAssumption.Treatment election, boolean primaryDies, @TempDir Path directory) throws Exception {
        var controller = controller(directory);
        var file = directory.resolve("synthetic-routing.json");
        var saved = new AtomicReference<CompleteProjectionSnapshot>();
        fx(() -> {
            var window = new MainWindow(controller);
            var root = window.createScene().getRoot();
            assertNull(controller.getAcceptedProjectionSnapshot());
            createMarriedPlan(root, controller, state);
            var initial = controller.getAcceptedProjectionSnapshot();
            assertNotNull(initial);
            assertEquals(1, initial.annual().schemaVersion());
            assertEquals(DeathScenario.BOTH_SURVIVE, frozenDeath(initial).getDeathScenario());
            trace(controller, "wizard created", null, null, "automatic generic success");
            chooseElection(window, root, election);
            var summary = field(window, "resultsSummaryView");
            var beforeDeath = controller.getAcceptedProjectionSnapshot();
            setDeathDraft(summary, primaryDies, 2033);
            assertSame(beforeDeath, controller.getAcceptedProjectionSnapshot());
            assertEquals(DeathScenario.BOTH_SURVIVE, controller.getCurrentPlan().getPlanningAssumptions()
                    .getDeathScenarioAssumptions().getDeathScenario());
            trace(controller, "unapplied death draft", beforeDeath, null, "no request");
            if (state == StateTaxJurisdiction.MI) {
                controller.saveAs(file);
                saved.set(controller.getAcceptedProjectionSnapshot());
                ((Button) field(summary, "applyDeathButton")).fire();
                assertEquals(saved.get().id(), controller.getAcceptedProjectionSnapshot().id());
                assertTrue(((Label) field(window, "statusLabel")).getText().contains("selected state tax integration"));
                view(root, "view-account-projection-ledger").fire();
                assertEquals(saved.get().id(), ledgerSnapshot(root).id());
                trace(controller, "Michigan fresh refusal", saved.get(), ledgerSnapshot(root), "typed refusal");
                return;
            }
            ((Button) field(summary, "applyDeathButton")).fire();
            var applied = controller.getAcceptedProjectionSnapshot();
            assertNotEquals(beforeDeath.id(), applied.id());
            assertEquals(2033, frozenDeath(applied).getDeathYear());
            assertEquals(primaryDies ? DeathScenario.PRIMARY_DIES : DeathScenario.SPOUSE_DIES,
                    frozenDeath(applied).getDeathScenario());
            assertEquals(state, applied.restoreInputs().getPlanningAssumptions().getStateTaxAssumptions().jurisdiction());
            assertEquals(FinancialCalculationMode.BASIC, applied.restoreExecutionPlan().getFinancialCalculationMode());
            assertEquals(15, applied.annual().schemaVersion());
            var route = election == SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER
                    ? SpousalInheritanceAdmission.Route.OWNER_IRA : SpousalInheritanceAdmission.Route.BENEFICIARY_IRA;
            assertEquals(state == StateTaxJurisdiction.FL ? SpousalInheritanceAdmission.Prerequisite.NONE
                            : SpousalInheritanceAdmission.Prerequisite.JURISDICTION,
                    SpousalInheritanceAdmission.inspect(controller.getCurrentPlan()).routeFailures().get(route));
            assertEquals("FL-BASIC-TRADITIONAL-IRA-DETERMINISTIC-V1", applied.federalRetirementProfile());
            var original = assertInstanceOf(
                    com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult.Completed.class,
                    ProjectionEngine.forAuthorizedSurvivorFunding().projectSpousalSuccessorOrdinary(applied.restoreExecutionPlan()));
            assertEquals(applied.annual(), com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot
                    .captureFederalTraditionalIra(original.projection()));
            trace(controller, "apply death", beforeDeath, null, "success");
            controller.saveCurrentAsBaseline("Synthetic applied baseline");
            view(root, "view-account-projection-ledger").fire();
            assertEquals(applied.id(), ledgerSnapshot(root).id());
            view(root, "view-results-summary").fire();
            ((Button) root.lookup("#recalculate-projection")).fire();
            var rerun = controller.getAcceptedProjectionSnapshot();
            assertNotEquals(applied.id(), rerun.id());
            assertEquals("Projection updated.", ((Label) field(window, "statusLabel")).getText());
            view(root, "view-account-projection-ledger").fire();
            assertEquals(rerun.id(), ledgerSnapshot(root).id());
            assertLedgerAuthority(root, rerun, primaryDies, election);
            trace(controller, "explicit recalculate", applied, ledgerSnapshot(root), "success");
            controller.saveAs(file);
            saved.set(rerun);

            if (state == StateTaxJurisdiction.FL) {
                view(root, "view-results-summary").fire();
                setDeathDraft(summary, primaryDies, 2035);
                ((Button) field(summary, "applyDeathButton")).fire();
                assertEquals(rerun.id(), controller.getAcceptedProjectionSnapshot().id());
                assertTrue(((Label) field(window, "statusLabel")).getText().contains("final projection year"));
                view(root, "view-account-projection-ledger").fire();
                assertEquals(rerun.id(), ledgerSnapshot(root).id());
                assertEquals("Current (retained — inputs changed)", root.lookup("#ledger-projection") instanceof ComboBox<?> selection
                        ? selection.getValue().toString() : "");
                trace(controller, "final-year refusal", rerun, ledgerSnapshot(root), "typed refusal");
            }
        });

        var reopened = controller(directory);
        var window = new AtomicReference<MainWindow>();
        var root = new AtomicReference<Parent>();
        fx(() -> {
            reopened.open(file);
            window.set(new MainWindow(reopened));
            root.set(window.get().createScene().getRoot());
        });
        reopened.getProjectionRestoration().toCompletableFuture().get(20, TimeUnit.SECONDS);
        fx(() -> {
            assertEquals("Original projection restored from saved results.", ((Label) field(window.get(), "statusLabel")).getText());
            view(root.get(), "view-account-projection-ledger").fire();
            assertEquals(saved.get().id(), ledgerSnapshot(root.get()).id());
            assertEquals(saved.get().annual().schemaVersion(), ledgerSnapshot(root.get()).annual().schemaVersion());
            assertEquals("Current (accepted)", ((ComboBox<?>) root.get().lookup("#ledger-projection")).getValue().toString());
            if (state == StateTaxJurisdiction.FL) assertLedgerAuthority(root.get(), saved.get(), primaryDies, election);
            trace(reopened, "restored", null, ledgerSnapshot(root.get()), "restored success");
            view(root.get(), "view-results-summary").fire();
            ((Button) root.get().lookup("#recalculate-projection")).fire();
            assertEquals("Projection updated.", ((Label) field(window.get(), "statusLabel")).getText());
            assertNotEquals(saved.get().id(), reopened.getAcceptedProjectionSnapshot().id());
        });
    }

    @ParameterizedTest
    @CsvSource({"MI,SPOUSE_AS_OWNER,false,2030", "FL,SPOUSE_AS_BENEFICIARY,false,2030",
            "AR,SPOUSE_AS_OWNER,true,2030", "MI,SPOUSE_AS_BENEFICIARY,true,2030",
            "FL,SPOUSE_AS_OWNER,false,2043", "AR,SPOUSE_AS_BENEFICIARY,false,2043",
            "MI,SPOUSE_AS_OWNER,true,2043", "FL,SPOUSE_AS_BENEFICIARY,true,2043"})
    void federalOnlyWizardApplyAndRecalculateMatchDirectEngine(StateTaxJurisdiction state,
            SpousalInheritanceAssumption.Treatment election, boolean primaryDies, int deathYear,
            @TempDir Path directory) throws Exception {
        var controller = controller(directory);
        controller.getSettingsService().savePreferences(
                com.daviddunn.retirementplanner.application.settings.ApplicationTheme.LIGHT,
                null, null, false, FinancialCalculationMode.BASIC, false).toCompletableFuture().get();
        fx(() -> {
            var window = new MainWindow(controller);
            var root = window.createScene().getRoot();
            createMarriedPlan(root, controller, state, LocalDate.of(2027, 1, 1), deathYear + 2 - 2027 + 1);
            chooseElection(window, root, election);
            var summary = field(window, "resultsSummaryView");
            setDeathDraft(summary, primaryDies, deathYear);
            ((Button) field(summary, "applyDeathButton")).fire();
            var applied = controller.getAcceptedProjectionSnapshot();
            assertEquals(deathYear, frozenDeath(applied).getDeathYear(),
                    ((Label) field(window, "statusLabel")).getText());
            assertEquals(16, applied.annual().schemaVersion());
            assertFalse(controller.isArkansasProjectionRunning());
            var direct = assertInstanceOf(com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult.Completed.class,
                    new ProjectionEngine().projectFederalOnly(applied.restoreExecutionPlan()));
            assertEquals(applied.annual(), com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot.captureFederalOnly(direct));
            assertEquals(state, applied.restoreProjection().getFirstYear().getStateTaxJurisdiction());
            ((Button) root.lookup("#recalculate-projection")).fire();
            assertNotEquals(applied.id(), controller.getAcceptedProjectionSnapshot().id());
            assertEquals(applied.annual(), controller.getAcceptedProjectionSnapshot().annual());
        });
    }

    @ParameterizedTest
    @CsvSource({"opening,SPOUSE_AS_OWNER,2028", "roth,SPOUSE_AS_BENEFICIARY,2028",
            "FIXED_AMOUNT,SPOUSE_AS_OWNER,2028", "FIXED_AMOUNT,SPOUSE_AS_BENEFICIARY,2031",
            "CUSTOM_TAXABLE_INCOME_TARGET,SPOUSE_AS_BENEFICIARY,2028",
            "CUSTOM_TAXABLE_INCOME_TARGET,SPOUSE_AS_OWNER,2031"})
    @SuppressWarnings("unchecked")
    void unsupportedInputsRefuseWhenResidenceChangesAndPreserveTheDisplayedResult(String input,
            SpousalInheritanceAssumption.Treatment election, int conversionYear, @TempDir Path directory) throws Exception {
        var controller = controller(directory);
        controller.getSettingsService().savePreferences(
                com.daviddunn.retirementplanner.application.settings.ApplicationTheme.LIGHT,
                null, null, false, FinancialCalculationMode.BASIC, false).toCompletableFuture().get();
        fx(() -> {
            var window = new MainWindow(controller);
            var scene = window.createScene();
            var root = scene.getRoot();
            createMarriedPlan(root, controller, StateTaxJurisdiction.MI, LocalDate.of(2027, 1, 1), 6);
            chooseElection(window, root, election);
            var summary = field(window, "resultsSummaryView");
            setDeathDraft(summary, true, 2030);
            ((Button) field(summary, "applyDeathButton")).fire();
            var accepted = controller.getAcceptedProjectionSnapshot();
            assertEquals(2030, frozenDeath(accepted).getDeathYear());
            assertTrue(accepted.federalOnly());
            assertTrue(accepted.provenance().contains("/MI/"));

            var plan = controller.getCurrentPlan();
            String detail;
            if (input.equals("opening")) {
                plan.getAccountPortfolio().addAccount(new com.daviddunn.retirementplanner.domain.financial.InheritedTraditionalIRA(
                        "Synthetic inherited IRA", AccountOwnership.SPOUSE, new java.math.BigDecimal("10000"),
                        new com.daviddunn.retirementplanner.domain.financial.InheritedAccountInformation(
                                LocalDate.of(1940, 1, 1), LocalDate.of(2025, 1, 1), BeneficiaryRelationship.CHILD)));
                detail = "An inherited opening account requires separate federal distribution treatment.";
            } else if (input.equals("roth")) {
                plan.getAccountPortfolio().addAccount(new com.daviddunn.retirementplanner.domain.financial.RothIRA(
                        "Synthetic original Roth", AccountOwnership.SPOUSE, new java.math.BigDecimal("10000")));
                detail = "The original Traditional IRA foundation does not cover Roth IRA.";
            } else {
                var strategy = com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.valueOf(input);
                plan.setRothConversionRequest(new com.daviddunn.retirementplanner.domain.roth.RothConversionRequest(
                        true, conversionYear, java.math.BigDecimal.valueOf(1000),
                        conversionYear < 2030 ? com.daviddunn.retirementplanner.domain.roth.RothConversionStopRule.NEVER
                                : com.daviddunn.retirementplanner.domain.roth.RothConversionStopRule.FIRST_HOUSEHOLD_RMD,
                        strategy,
                        com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency.ANNUAL,
                        input.equals("CUSTOM_TAXABLE_INCOME_TARGET") ? java.math.BigDecimal.valueOf(40000) : null));
                detail = "without a Roth conversion or conditional benefit.";
            }
            controller.markModified();
            var direct = assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                    () -> new ProjectionEngine().projectFederalOnly(plan));
            assertTrue(direct.getMessage().contains(detail));
            assertEquals(input.equals("opening") ? 2027 : 2030, direct.year());

            var stage = new javafx.stage.Stage();
            stage.setScene(scene);
            window.setStage(stage);
            stage.show();
            try {
                view(root, "view-assumptions").fire();
                var assumptions = field(window, "assumptionsView");
                ((ComboBox<StateTaxJurisdiction>) field(assumptions, "stateJurisdictionComboBox"))
                        .setValue(StateTaxJurisdiction.FL);
                ((Button) field(assumptions, "applyButton")).fire();
                assertEquals(StateTaxJurisdiction.FL,
                        plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction());
                var second = assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                        () -> new ProjectionEngine().projectFederalOnly(plan));
                assertEquals(direct.reason(), second.reason());
                assertEquals(direct.getMessage(), second.getMessage());
                assertEquals(direct.getMessage(), ((Label) field(window, "statusLabel")).getText());
                assertSame(accepted, controller.getAcceptedProjectionSnapshot());
                var message = javafx.stage.Window.getWindows().stream().filter(javafx.stage.Window::isShowing)
                        .map(w -> w.getScene().lookup("#projection-failure-message"))
                        .filter(Label.class::isInstance).map(Label.class::cast).findFirst().orElseThrow();
                assertTrue(message.getText().contains(direct.getMessage()));
                assertTrue(message.getText().contains("previous successful projection is retained"));
                var dialog = (javafx.stage.Stage) message.getScene().getWindow();
                assertSame(stage, dialog.getOwner());
                assertEquals(javafx.stage.Modality.WINDOW_MODAL, dialog.getModality());
                assertEquals("Projection Could Not Be Calculated", dialog.getTitle());
                var label = (Label) field(summary, "projectionRangeLabel");
                assertTrue(label.getText().startsWith("Retained projection"));
                assertTrue(label.getText().contains("Residence: Michigan"));
                assertTrue(label.getText().contains("Disabled"));
            } finally {
                stage.hide();
            }
        });
    }

    private static ApplicationController controller(Path path) {
        return new ApplicationController(new JsonRetirementPlanRepository(),
                new JsonApplicationSettingsRepository(path.resolve("synthetic-settings.json")));
    }

    private static void createMarriedPlan(Parent root, ApplicationController controller, StateTaxJurisdiction state) {
        createMarriedPlan(root, controller, state, LocalDate.of(2032, 1, 1), 4);
    }

    private static void createMarriedPlan(Parent root, ApplicationController controller, StateTaxJurisdiction state,
            LocalDate start, int length) {
        var before = controller.getCurrentPlan();
        var failure = new AtomicReference<Throwable>();
        Platform.runLater(() -> {
            var pane = activeWizardPane();
            try {
                fill(person(pane, "primary"), "Synthetic", "Primary", LocalDate.of(1964, 5, 6), MortalityCategory.FEMALE);
                ((Button) pane.lookup("#wizard-add-spouse")).fire();
                fill(person(pane, "spouse"), "Synthetic", "Spouse", LocalDate.of(1966, 7, 8), MortalityCategory.MALE);
                button(pane, "Next").fire();
                CompleteWizardFixtures.account(pane, "Synthetic IRA", AccountType.TRADITIONAL_IRA, AccountOwnership.PRIMARY, "100000");
                CompleteWizardFixtures.account(pane, "Synthetic IRA", AccountType.TRADITIONAL_IRA, AccountOwnership.SPOUSE, "100000");
                assertSame(before, controller.getCurrentPlan());
                assertNull(controller.getAcceptedProjectionSnapshot());
                for (int i = 0; i < 4; i++) button(pane, "Next").fire();
                ((DatePicker) pane.lookup("#wizard-assumption-start")).setValue(start);
                ((TextField) pane.lookup("#wizard-assumption-length")).setText(Integer.toString(length));
                var jurisdiction = (ComboBox<?>) pane.lookup("#wizard-assumption-state-of-residence");
                System.out.printf("wizard defaults state=%s; test selects=%s%n", jurisdiction.getValue(), state);
                jurisdiction.getSelectionModel().select(jurisdiction.getItems().indexOf(state));
                button(pane, "Next").fire();
                button(pane, "Create Plan").fire();
            } catch (Throwable problem) {
                failure.set(problem);
                button(pane, "Cancel").fire();
            }
        });
        MainWindowTestSupport.menuBar(root).getMenus().getFirst().getItems().stream()
                .filter(item -> item.getText().equals("New")).findFirst().orElseThrow().fire();
        if (failure.get() != null) throw new AssertionError(failure.get());
        assertNotSame(before, controller.getCurrentPlan());
    }

    @SuppressWarnings("unchecked")
    private static void chooseElection(MainWindow window, Parent root, SpousalInheritanceAssumption.Treatment election) throws Exception {
        view(root, "view-assumptions").fire();
        var assumptions = field(window, "assumptionsView");
        ((ComboBox<FinancialCalculationMode>) field(assumptions, "calculationMode")).setValue(FinancialCalculationMode.BASIC);
        ToggleGroup choices = field(assumptions, "inheritanceChoices");
        choices.selectToggle(choices.getToggles().stream().filter(toggle -> toggle.getUserData() == election)
                .findFirst().orElseThrow());
        ((Button) field(assumptions, "applyButton")).fire();
        view(root, "view-results-summary").fire();
    }

    @SuppressWarnings("unchecked")
    private static void setDeathDraft(Object summary, boolean primaryDies, int year) throws Exception {
        ((ComboBox<String>) field(summary, "deathScenarioComboBox")).setValue(primaryDies ? "Primary Dies" : "Spouse Dies");
        ((TextField) field(summary, "deathYearField")).setText(Integer.toString(year));
        ComboBox<Integer> ages = field(summary, "survivorAgeComboBox");
        assertFalse(ages.getItems().isEmpty());
        ages.getSelectionModel().selectLast();
    }

    private static MenuItem view(Parent root, String id) {
        return MainWindowTestSupport.menuBar(root).getMenus().stream().filter(menu -> menu.getText().equals("View"))
                .findFirst().orElseThrow().getItems().stream().filter(item -> id.equals(item.getId())).findFirst().orElseThrow();
    }

    private static CompleteProjectionSnapshot ledgerSnapshot(Parent root) throws Exception {
        var selection = (ComboBox<?>) root.lookup("#ledger-projection");
        return field(selection.getValue(), "snapshot");
    }

    private static DeathScenarioAssumptions frozenDeath(CompleteProjectionSnapshot snapshot) {
        return snapshot.restoreInputs().getPlanningAssumptions().getDeathScenarioAssumptions();
    }

    @SuppressWarnings("unchecked")
    private static void assertLedgerAuthority(Parent root, CompleteProjectionSnapshot snapshot, boolean primaryDies,
            SpousalInheritanceAssumption.Treatment election) {
        var year = (ComboBox<Integer>) root.lookup("#ledger-year");
        var table = (TableView<?>) root.lookup("#ledger-accounts");
        var status = table.getColumns().stream().filter(column -> column.getText().equals("Account status"))
                .findFirst().orElseThrow();
        var owner = table.getColumns().stream().filter(column -> column.getText().equals("Effective owner / recipient"))
                .findFirst().orElseThrow();
        int deceased = primaryDies ? 0 : 1;
        int survivor = 1 - deceased;
        year.setValue(2033);
        assertEquals(snapshot.annual().schemaVersion() == 15 ? "Restricted" : "Unavailable", status.getCellData(deceased));
        assertEquals(primaryDies ? "SPOUSE" : "PRIMARY", owner.getCellData(survivor));
        for (int calendarYear : new int[]{2034, 2035}) {
            year.setValue(calendarYear);
            if (snapshot.annual().schemaVersion() == 1) {
                assertEquals("Unavailable", owner.getCellData(deceased));
            } else {
                boolean asOwner = election == SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER;
                assertEquals((primaryDies ? "SPOUSE" : "PRIMARY") + (asOwner ? "" : " (beneficiary)"), owner.getCellData(deceased));
                assertEquals(asOwner ? "Spouse as Owner" : "Spouse as Beneficiary", status.getCellData(deceased));
            }
        }
    }

    private static void trace(ApplicationController controller, String step, CompleteProjectionSnapshot before,
            CompleteProjectionSnapshot selected, String outcome) {
        var plan = controller.getCurrentPlan();
        var assumptions = plan.getPlanningAssumptions();
        var death = assumptions.getDeathScenarioAssumptions();
        var current = controller.getAcceptedProjectionSnapshot();
        System.out.printf("%s plan=%s revision=%d digest=%s death=%s/%s mode=%s state=%s election=%s ordinary=%s outcome=%s "
                        + "before=%s current=%s frozenDigest=%s frozenDeath=%s/%s schema=%d policy=%s funding=%s ledger=%s/%s%n",
                step, plan.getPlanId(), controller.getSourcePlanRevision(), CompleteProjectionSnapshot.digest(CompleteProjectionSnapshot.freeze(plan)),
                death.getDeathScenario(), death.getDeathYear(), plan.getFinancialCalculationMode(),
                assumptions.getStateTaxAssumptions().jurisdiction(), assumptions.getEconomicAssumptions().getSpousalInheritance(),
                ProjectionEngine.requestsAppliedSpousalIraRmd(plan), outcome, before == null ? "-" : before.id(), current.id(),
                current.inputDigest(), frozenDeath(current).getDeathScenario(), frozenDeath(current).getDeathYear(),
                current.annual().schemaVersion(), !current.federalRetirementProfile().isEmpty() ? "FEDERAL-SPOUSAL-RETIREMENT-V1"
                        : current.provenance().contains(SpousalInheritancePlanningEvidence.SUCCESSOR_ORDINARY_POLICY)
                        ? SpousalInheritancePlanningEvidence.SUCCESSOR_ORDINARY_POLICY : "generic",
                current.survivorFundingPolicy(), selected == null ? "-" : selected.id(),
                selected == null ? "-" : selected.annual().schemaVersion());
    }
}
