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
import java.util.concurrent.CountDownLatch;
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
        var controller = com.daviddunn.retirementplanner.ui.DetailedProjectionTestFixture.controller(new JsonRetirementPlanRepository(),
                new JsonApplicationSettingsRepository(directory.resolve("synthetic-settings.json")));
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
            trace(controller, "wizard created", null, null, "explicit generic success");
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

        var reopened = com.daviddunn.retirementplanner.ui.DetailedProjectionTestFixture.controller(new JsonRetirementPlanRepository(),
                new JsonApplicationSettingsRepository(directory.resolve("synthetic-settings.json")));
        var window = new AtomicReference<MainWindow>();
        var root = new AtomicReference<Parent>();
        fx(() -> {
            reopened.open(file);
            window.set(new MainWindow(reopened));
            root.set(window.get().createScene().getRoot());
        });
        reopened.getProjectionRestoration().toCompletableFuture().get(20, TimeUnit.SECONDS);
        // MainWindow queues the view refresh separately when the controller completes.
        var displayed = new CountDownLatch(1);
        fx(() -> {
            var status = (Label) field(window.get(), "statusLabel");
            var notice = reopened.getProjectionSnapshotNotice();
            if (notice.equals(status.getText())) {
                displayed.countDown();
            } else {
                status.textProperty().addListener((property, previous, current) -> {
                    if (notice.equals(current)) displayed.countDown();
                });
            }
        });
        assertTrue(displayed.await(20, TimeUnit.SECONDS), "Restoration notice was not published to the window.");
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
    @CsvSource({"opening,SPOUSE_AS_OWNER,2028", "employer,SPOUSE_AS_BENEFICIARY,2028",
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
            } else if (input.equals("employer")) {
                var portfolio = plan.getAccountPortfolio();
                var source = new com.daviddunn.retirementplanner.domain.financial.Roth401K(
                        "Synthetic employer Roth", AccountOwnership.PRIMARY, new java.math.BigDecimal("10000"));
                var destination = new com.daviddunn.retirementplanner.domain.financial.RothIRA(
                        "Synthetic survivor Roth", AccountOwnership.SPOUSE, java.math.BigDecimal.ZERO);
                portfolio.addAccount(source);
                portfolio.addAccount(destination);
                com.daviddunn.retirementplanner.domain.financial.SpousalRothRolloverLinkage.confirm(
                        portfolio, source, LocalDate.of(2031, 1, 1), AccountOwnership.SPOUSE, destination);
                detail = "Confirm the Roth 401(k) rollover for the current modeled death and receiving Roth IRA.";
            } else {
                var strategy = com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.valueOf(input);
                plan.setRothConversionRequest(new com.daviddunn.retirementplanner.domain.roth.RothConversionRequest(
                        true, conversionYear, java.math.BigDecimal.valueOf(1000),
                        conversionYear < 2030 ? com.daviddunn.retirementplanner.domain.roth.RothConversionStopRule.NEVER
                                : com.daviddunn.retirementplanner.domain.roth.RothConversionStopRule.FIRST_HOUSEHOLD_RMD,
                        strategy,
                        com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency.ANNUAL,
                        input.equals("CUSTOM_TAXABLE_INCOME_TARGET") ? java.math.BigDecimal.valueOf(40000) : null));
                detail = "Roth conversions are enabled, but the applied configuration does not contain a supported version-1 schedule.";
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
                applyResidence(root, StateTaxJurisdiction.FL);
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
                assertEquals(input.equals("opening") || input.equals("employer")
                        ? "Projection Could Not Be Calculated" : "Roth Conversion Schedule Required", dialog.getTitle());
                var label = (Label) field(summary, "projectionRangeLabel");
                assertTrue(label.getText().startsWith("Retained projection"));
                assertTrue(label.getText().contains("Residence: Michigan"));
                assertTrue(label.getText().contains("Disabled"));
            } finally {
                stage.hide();
            }
        });
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(booleans = {false, true})
    @SuppressWarnings("unchecked")
    void federalOnlyMixedIrasFollowSeparateElectionsThroughDesktop(boolean primaryDies, @TempDir Path directory) throws Exception {
        var controller = controller(directory);
        controller.getSettingsService().savePreferences(
                com.daviddunn.retirementplanner.application.settings.ApplicationTheme.LIGHT,
                null, null, false, FinancialCalculationMode.BASIC, false).toCompletableFuture().get();
        var captured = new AtomicReference<CompleteProjectionSnapshot>();
        fx(() -> {
            var window = new MainWindow(controller);
            var root = window.createScene().getRoot();
            createMarriedPlan(root, controller, StateTaxJurisdiction.MI, LocalDate.of(2027, 1, 1), 6, true);
            var summary = field(window, "resultsSummaryView");
            setDeathDraft(summary, primaryDies, 2030);
            ((Button) field(summary, "applyDeathButton")).fire();
            var owner = controller.getAcceptedProjectionSnapshot();
            assertEquals(16, owner.annual().schemaVersion());
            assertTrue(owner.provenance().contains("/SPOUSE_AS_OWNER/"));
            assertEquals(java.time.LocalDate.of(2031, 1, 1), owner.annual().rothSuccession().ownAccounts().getFirst().effectiveDate());
            controller.saveCurrentAsBaseline("Synthetic mixed IRA owner");
            chooseElection(window, root, SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY);
            ((Button) root.lookup("#recalculate-projection")).fire();
            var beneficiary = controller.getAcceptedProjectionSnapshot();
            assertTrue(beneficiary.provenance().contains("/SPOUSE_AS_BENEFICIARY/"));
            assertEquals(owner.annual().rothSuccession().ownAccounts(), beneficiary.annual().rothSuccession().ownAccounts());
            applyResidence(root, StateTaxJurisdiction.FL);
            var current = controller.getAcceptedProjectionSnapshot();
            assertTrue(current.provenance().contains("/FL/"));
            assertEquals(beneficiary.annual(), current.annual());
            view(root, "view-account-projection-ledger").fire();
            assertEquals(current.id(), ledgerSnapshot(root).id());
            var year = (ComboBox<Integer>) root.lookup("#ledger-year");
            var table = (TableView<?>) root.lookup("#ledger-accounts");
            var status = table.getColumns().stream().filter(column -> column.getText().equals("Account status"))
                    .findFirst().orElseThrow();
            int deceasedRoth = primaryDies ? 2 : 3;
            year.setValue(2030);
            assertEquals("Restricted", status.getCellData(deceasedRoth));
            year.setValue(2031);
            assertEquals("Spouse as Owner", status.getCellData(deceasedRoth));
            controller.saveAs(directory.resolve("synthetic-mixed.json"));
            captured.set(current);
        });
        var accepted = captured.get();
        controller.getSnapshotCopyCompletion().toCompletableFuture().get(20, TimeUnit.SECONDS);
        var reopened = controller(directory);
        reopened.open(directory.resolve("synthetic-mixed.json"));
        reopened.getProjectionRestoration().toCompletableFuture().get(20, TimeUnit.SECONDS);
        assertEquals(accepted.id(), reopened.getAcceptedProjectionSnapshot().id());
        assertEquals(accepted.annual(), reopened.getAcceptedProjectionSnapshot().annual());

        var pdf = directory.resolve("synthetic-mixed.pdf");
        new com.daviddunn.retirementplanner.app.export.ProjectionPdfExporter().export(accepted.restoreExecutionPlan(),
                accepted.restoreProjection(), accepted.restoreNonInvestable(),
                new com.daviddunn.retirementplanner.app.export.ProjectionPdfReport("Synthetic mixed projection",
                        accepted.chart(), java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO, null,
                        accepted.inheritancePlanningDisclosure()), pdf);
        try (var pdfDocument = org.apache.pdfbox.Loader.loadPDF(pdf.toFile())) {
            String pdfText = new org.apache.pdfbox.text.PDFTextStripper().getText(pdfDocument);
            assertTrue(pdfText.contains("State and local income taxes"));
            assertTrue(pdfText.contains("2031-01-01"));
        }
        var csv = directory.resolve("synthetic-mixed.csv");
        new com.daviddunn.retirementplanner.app.export.ProjectionCsvExporter().export(
                accepted.restoreProjection(), accepted.restoreNonInvestable(), csv);
        assertTrue(java.nio.file.Files.readString(csv).contains("FL,DISABLED"));
        for (boolean beneficiary : new boolean[]{false, true}) {
            reopened.save();
            var swap = reopened.prepareProjectionSwap().toCompletableFuture().get(20, TimeUnit.SECONDS);
            assertTrue(reopened.commitProjectionSwap(swap));
            var current = reopened.getAcceptedProjectionSnapshot();
            assertEquals(accepted.annual().rothSuccession().ownAccounts(), current.annual().rothSuccession().ownAccounts());
            assertEquals(beneficiary, current.id().equals(accepted.id()));
        }

        var mapper = new com.fasterxml.jackson.databind.ObjectMapper()
                .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        var json = mapper.writeValueAsString(accepted);
        assertEquals(accepted.annual(), mapper.readValue(json, CompleteProjectionSnapshot.class).annual());
        var mutated = json.replaceFirst("\"openingPrincipal\":[0-9.]+", "\"openingPrincipal\":1");
        assertNotEquals(json, mutated);
        assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                () -> mapper.readValue(mutated, CompleteProjectionSnapshot.class));
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void federalRothDestinationRequiresConsentAndAppearsInAccounts(
            boolean primaryDies, boolean beneficiary, @TempDir Path directory) throws Exception {
        var controller = controller(directory);
        controller.getSettingsService().savePreferences(
                com.daviddunn.retirementplanner.application.settings.ApplicationTheme.LIGHT,
                null, null, false, FinancialCalculationMode.BASIC, false).toCompletableFuture().get();
        fx(() -> {
            var window = new MainWindow(controller);
            var root = window.createScene().getRoot();
            createMarriedPlan(root, controller, StateTaxJurisdiction.MI, LocalDate.of(2027, 1, 1), 6, false,
                    AccountType.TRADITIONAL_IRA);
            chooseElection(window, root, beneficiary ? SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY
                    : SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER);
            var decedent = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
            var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
            var portfolio = controller.getCurrentPlan().getAccountPortfolio();
            portfolio.getAccounts().stream().filter(account -> account.getType() == AccountType.ROTH_IRA)
                    .toList().forEach(portfolio::removeAccount);
            var source = new com.daviddunn.retirementplanner.domain.financial.Roth401K(
                    "Synthetic Roth employer", decedent, new java.math.BigDecimal("350000"));
            portfolio.addAccount(source);
            int originalCount = portfolio.getAccounts().size();
            var summary = field(window, "resultsSummaryView");
            setDeathDraft(summary, primaryDies, 2030);
            respondToRothDestination(javafx.scene.control.ButtonBar.ButtonData.CANCEL_CLOSE);
            ((Button) field(summary, "applyDeathButton")).fire();
            assertEquals(originalCount, portfolio.getAccounts().size());
            assertNull(source.getSpousalRothRolloverAuthorization());

            view(root, "view-results-summary").fire();
            respondToRothDestination(javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
            ((Button) root.lookup("#recalculate-projection")).fire();
            assertEquals(originalCount + 1, portfolio.getAccounts().size());
            var ira = portfolio.getAccounts().getLast();
            assertEquals(AccountType.ROTH_IRA, ira.getType());
            assertEquals(survivor, ira.getOwnership());
            assertEquals(0, ira.getCurrentBalance().signum());
            var accounts = (com.daviddunn.retirementplanner.ui.views.AccountsView) field(window, "accountsView");
            assertTrue(accounts.getTable().getItems().contains(ira));
            var linked = source.getSpousalRothRolloverAuthorization();
            assertEquals(2, linked.version());
            ((Button) root.lookup("#recalculate-projection")).fire();
            assertEquals(originalCount + 1, portfolio.getAccounts().size());
            assertSame(linked, source.getSpousalRothRolloverAuthorization());
            assertEquals(19, controller.getAcceptedProjectionSnapshot().annual().schemaVersion());

            var plan = controller.getCurrentPlan();
            var accepted = controller.getAcceptedProjectionSnapshot();
            var legacy = new com.daviddunn.retirementplanner.domain.roth.RothConversionRequest(
                    true, 2031, new java.math.BigDecimal("5000"),
                    com.daviddunn.retirementplanner.domain.roth.RothConversionStopRule.NEVER,
                    com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.FIXED_AMOUNT,
                    com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency.ONE_TIME, null);
            plan.setRothConversionRequest(legacy);
            controller.markModified();
            controller.invalidateProjection();
            view(root, "view-roth-conversions").fire();
            var editor = (com.daviddunn.retirementplanner.ui.views.RothConversionView) field(window, "rothConversionView");
            editor.load(plan);
            var enabled = (CheckBox) field(editor, "enabledCheckBox");
            var apply = (Button) field(editor, "applyButton");
            enabled.setSelected(false);
            assertSame(legacy, plan.getRothConversionRequest());
            var draftRefusal = assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                    controller::getCurrentProjection);
            assertEquals("ROTH_CONVERSION_SCHEDULE_REQUIRED", draftRefusal.reason().name());
            assertSame(accepted, controller.getAcceptedProjectionSnapshot());

            apply.fire();
            assertFalse(plan.getRothConversionRequest().isEnabled());
            var disabled = controller.getAcceptedProjectionSnapshot();
            assertNotEquals(accepted.id(), disabled.id());
            assertEquals(0, disabled.annual().years().stream().map(row -> row.roth())
                    .reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add).signum());
            assertEquals(1, disabled.annual().rothSuccession().transfers().size());

            respondToRothDestination(javafx.scene.control.ButtonBar.ButtonData.OK_DONE);
            enabled.setSelected(true);
            apply.fire();
            assertTrue(plan.getRothConversionRequest().isEnabled());
            assertNull(plan.getRothConversionRequest().getScheduling());
            assertEquals(disabled.id(), controller.getAcceptedProjectionSnapshot().id());
            assertTrue(((Label) field(window, "statusLabel")).getText().contains("supported version-1 schedule"));
        });
    }

    private static void respondToRothDestination(javafx.scene.control.ButtonBar.ButtonData action) {
        javafx.application.Platform.runLater(() -> javafx.stage.Window.getWindows().stream()
                .filter(javafx.stage.Window::isShowing)
                .map(window -> window.getScene().getRoot())
                .filter(javafx.scene.control.DialogPane.class::isInstance)
                .map(javafx.scene.control.DialogPane.class::cast)
                .filter(pane -> pane.getStyleClass().contains("roth-destination-confirmation"))
                .findFirst().ifPresent(pane -> pane.getButtonTypes().stream()
                        .filter(button -> button.getButtonData() == action).findFirst()
                        .ifPresent(button -> ((Button) pane.lookupButton(button)).fire())));
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
            "true,TRADITIONAL_IRA", "false,TRADITIONAL_IRA", "true,ROLLOVER_IRA", "false,ROLLOVER_IRA",
            "true,TRADITIONAL_401K", "false,TRADITIONAL_401K", "true,TRADITIONAL_403B", "false,TRADITIONAL_403B"})
    @SuppressWarnings("unchecked")
    void federalOnlyVersionedScheduleCanBeAppliedFromTheDesktop(boolean primaryDies, AccountType primaryType,
            @TempDir Path directory) throws Exception {
        var controller = controller(directory);
        controller.getSettingsService().savePreferences(
                com.daviddunn.retirementplanner.application.settings.ApplicationTheme.LIGHT,
                null, null, false, FinancialCalculationMode.BASIC, false).toCompletableFuture().get();
        var saved = new AtomicReference<CompleteProjectionSnapshot>();
        var employerOwner = new AtomicReference<CompleteProjectionSnapshot>();
        var policy = switch (primaryType) {
            case ROLLOVER_IRA -> ProjectionEngine.FEDERAL_ONLY_ROLLOVER_CONVERSION_POLICY;
            case TRADITIONAL_401K -> ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY;
            case TRADITIONAL_403B -> ProjectionEngine.FEDERAL_ONLY_403B_POLICY;
            default -> ProjectionEngine.FEDERAL_ONLY_SURVIVOR_CONVERSION_POLICY;
        };
        fx(() -> {
            var window = new MainWindow(controller);
            var root = window.createScene().getRoot();
            createMarriedPlan(root, controller, StateTaxJurisdiction.MI, LocalDate.of(2027, 1, 1), 6, true,
                    primaryType);
            var summary = field(window, "resultsSummaryView");
            setDeathDraft(summary, primaryDies, 2030);
            ((Button) field(summary, "applyDeathButton")).fire();
            view(root, "view-roth-conversions").fire();
            var editor = field(window, "rothConversionView");
            var scheduling = field(editor, "pendingSchedule");
            var versioned = (CheckBox) field(scheduling, "versioned");
            assertFalse(versioned.isDisabled());
            versioned.setSelected(true);
            ((CheckBox) field(editor, "enabledCheckBox")).setSelected(true);
            ((TextField) field(editor, "conversionYearField")).setText("2030");
            ((TextField) field(scheduling, "endYear")).setText("2032");
            ((TextField) field(editor, "conversionAmountField")).setText("5000");
            ((ComboBox<com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency>) field(editor, "frequencyComboBox"))
                    .setValue(com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency.ANNUAL);
            ((Button) field(editor, "applyButton")).fire();
            view(root, "view-results-summary").fire();
            ((Button) root.lookup("#recalculate-projection")).fire();
            var owner = controller.getAcceptedProjectionSnapshot();
            assertTrue(owner.provenance().contains(policy));
            if (primaryType == AccountType.TRADITIONAL_401K || primaryType == AccountType.TRADITIONAL_403B) {
                assertEquals(primaryType == AccountType.TRADITIONAL_401K ? 17 : 18, owner.annual().schemaVersion());
                assertTrue(owner.inheritancePlanningDisclosure().contains("virtual successor IRA"));
                if (primaryDies) {
                    assertEquals(1, owner.annual().spousal401kRollovers().size());
                    employerOwner.set(owner);
                }
            }
            assertEquals(0, java.math.BigDecimal.valueOf(5000).compareTo(owner.annual().years().get(3).roth()));
            controller.saveCurrentAsBaseline("Synthetic survivor conversion owner");
            chooseElection(window, root, SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY);
            var fixedBeneficiary = controller.getAcceptedProjectionSnapshot();
            assertTrue(fixedBeneficiary.provenance().contains("/SPOUSE_AS_BENEFICIARY/"));
            assertEquals(0, java.math.BigDecimal.valueOf(5000).compareTo(fixedBeneficiary.annual().years().getLast().roth()));
            view(root, "view-roth-conversions").fire();
            ((ComboBox<com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy>) field(editor, "strategyComboBox"))
                    .setValue(com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET);
            ((TextField) field(editor, "targetTaxableIncomeField")).setText("20000");
            ((Button) field(editor, "applyButton")).fire();
            var beneficiary = controller.getAcceptedProjectionSnapshot();
            assertNotEquals(fixedBeneficiary.id(), beneficiary.id());
            assertTrue(java.math.BigDecimal.valueOf(20000).subtract(beneficiary.annual().years().getLast().federalTaxable())
                    .abs().compareTo(new java.math.BigDecimal("0.01")) <= 0);
            for (var state : java.util.List.of(StateTaxJurisdiction.FL, StateTaxJurisdiction.AR)) {
                applyResidence(root, state);
                var switched = controller.getAcceptedProjectionSnapshot();
                assertTrue(switched.provenance().contains("/" + state.name() + "/"));
                assertEquals(beneficiary.annual(), switched.annual());
            }
            var arkansas = controller.getAcceptedProjectionSnapshot();
            assertEquals(beneficiary.annual(), arkansas.annual());
            assertFalse(controller.isArkansasProjectionRunning());
            view(root, "view-account-projection-ledger").fire();
            assertEquals(arkansas.id(), ledgerSnapshot(root).id());
            controller.saveAs(directory.resolve("synthetic-conversion.json"));
            saved.set(arkansas);
        });
        controller.getSnapshotCopyCompletion().toCompletableFuture().get(20, TimeUnit.SECONDS);
        var reopened = controller(directory);
        reopened.open(directory.resolve("synthetic-conversion.json"));
        reopened.getProjectionRestoration().toCompletableFuture().get(20, TimeUnit.SECONDS);
        assertEquals(saved.get().annual(), reopened.getAcceptedProjectionSnapshot().annual());
        for (boolean originalCurrent : new boolean[]{false, true}) {
            reopened.save();
            assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(20, TimeUnit.SECONDS)));
            assertEquals(originalCurrent, saved.get().id().equals(reopened.getAcceptedProjectionSnapshot().id()));
        }
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper()
                .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        var accepted = saved.get();
        var pdf = directory.resolve("synthetic-conversion.pdf");
        new com.daviddunn.retirementplanner.app.export.ProjectionPdfExporter().export(accepted.restoreExecutionPlan(),
                accepted.restoreProjection(), accepted.restoreNonInvestable(),
                new com.daviddunn.retirementplanner.app.export.ProjectionPdfReport("Synthetic survivor conversion",
                        accepted.chart(), java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO, null,
                        accepted.inheritancePlanningDisclosure()), pdf);
        try (var doc = org.apache.pdfbox.Loader.loadPDF(pdf.toFile())) {
            assertTrue(new org.apache.pdfbox.text.PDFTextStripper().getText(doc).contains("Roth"));
        }
        var csv = directory.resolve("synthetic-conversion.csv");
        new com.daviddunn.retirementplanner.app.export.ProjectionCsvExporter().export(accepted.restoreProjection(),
                accepted.restoreNonInvestable(), csv);
        assertTrue(java.nio.file.Files.readString(csv).contains("AR,DISABLED"));
        String json = mapper.writeValueAsString(accepted);
        mapper.enable(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
        mapper.setNodeFactory(com.fasterxml.jackson.databind.node.JsonNodeFactory.withExactBigDecimals(true));
        var pristine = mapper.readTree(json);
        assertEquals(accepted.annual(), mapper.treeToValue(pristine, CompleteProjectionSnapshot.class).annual());
        if (employerOwner.get() != null) {
            var original = mapper.readTree(mapper.writeValueAsString(employerOwner.get()));
            assertEquals(employerOwner.get().annual(), mapper.treeToValue(original, CompleteProjectionSnapshot.class).annual());
            for (String field : java.util.List.of("eligibleTransferredBalance", "effectiveDate", "survivor")) {
                var changed = original.deepCopy();
                var event = (com.fasterxml.jackson.databind.node.ObjectNode) changed.at("/annual/spousal401kRollovers/0");
                switch (field) {
                    case "eligibleTransferredBalance" -> event.put(field, 1);
                    case "effectiveDate" -> event.put(field, "2032-01-01");
                    default -> event.put(field, "PRIMARY");
                }
                assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                        () -> mapper.treeToValue(changed, CompleteProjectionSnapshot.class), field);
            }
        }
        if (primaryType == AccountType.ROLLOVER_IRA || primaryType == AccountType.TRADITIONAL_403B) {
            assertTrue(accepted.inheritancePlanningDisclosure().contains(primaryType == AccountType.ROLLOVER_IRA
                    ? "Original rollover IRAs" : "Traditional 403(b) federal-only assumptions"));
            for (String field : java.util.List.of("type", "owner")) {
                var tampered = pristine.deepCopy();
                var original = (com.fasterxml.jackson.databind.node.ObjectNode) java.util.stream.StreamSupport
                        .stream(tampered.at("/annual/accounts").spliterator(), false)
                        .filter(account -> account.path("type").asText().equals(primaryType.name()))
                        .findFirst().orElseThrow();
                original.put(field, field.equals("type") ? "TRADITIONAL_IRA" : "SPOUSE");
                assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                        () -> mapper.treeToValue(tampered, CompleteProjectionSnapshot.class), field);
            }
            for (String field : java.util.List.of("rmd", "growth", "ending", "agi", "taxFunding", "federalTax")) {
                var tampered = pristine.deepCopy();
                ((com.fasterxml.jackson.databind.node.ObjectNode) tampered.at("/annual/years/3")).put(field, 1);
                assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                        () -> mapper.treeToValue(tampered, CompleteProjectionSnapshot.class), field);
            }
            var changedElection = (com.fasterxml.jackson.databind.node.ObjectNode) pristine.deepCopy();
            changedElection.put("provenance", accepted.provenance().replace("/SPOUSE_AS_BENEFICIARY/", "/SPOUSE_AS_OWNER/"));
            assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                    () -> mapper.treeToValue(changedElection, CompleteProjectionSnapshot.class));
            var changedDate = pristine.deepCopy();
            ((com.fasterxml.jackson.databind.node.ObjectNode) changedDate.at("/annual/rothSuccession/ownAccounts/0"))
                    .put("effectiveDate", "2032-01-01");
            assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                    () -> mapper.treeToValue(changedDate, CompleteProjectionSnapshot.class));
        }
        for (String path : java.util.List.of("account", "destination", "owner", "taxable", "taxYear")) {
            var tampered = pristine.deepCopy();
            var receipts = tampered.at("/annual/years/3/sources");
            var conversion = (com.fasterxml.jackson.databind.node.ObjectNode) java.util.stream.StreamSupport
                    .stream(receipts.spliterator(), false).filter(row -> row.path("kind").asText().equals("ROTH_CONVERSION"))
                    .findFirst().orElseThrow();
            switch (path) {
                case "account", "destination" -> ((com.fasterxml.jackson.databind.node.ObjectNode) conversion.path(path))
                        .put("account", 999);
                case "owner" -> conversion.put("owner", primaryDies ? "PRIMARY" : "SPOUSE");
                default -> conversion.put(path, 1);
            }
            assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                    () -> mapper.treeToValue(tampered, CompleteProjectionSnapshot.class), path);
        }
        for (String changed : java.util.List.of(
                json.replace(policy, "UNKNOWN-SURVIVOR-POLICY"),
                json.replaceFirst("\\\"roth\\\":[1-9][0-9.]*", "\\\"roth\\\":1"),
                json.replace("CONTINUE_THROUGH_END_YEAR/", "PERMANENTLY_STOP_AT_FIRST_RMD/"))) {
            assertNotEquals(json, changed);
            assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                    () -> mapper.readValue(changed, CompleteProjectionSnapshot.class));
        }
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
        createMarriedPlan(root, controller, state, start, length, false);
    }

    private static void createMarriedPlan(Parent root, ApplicationController controller, StateTaxJurisdiction state,
            LocalDate start, int length, boolean mixedIras) {
        createMarriedPlan(root, controller, state, start, length, mixedIras, AccountType.TRADITIONAL_IRA);
    }

    private static void createMarriedPlan(Parent root, ApplicationController controller, StateTaxJurisdiction state,
            LocalDate start, int length, boolean mixedIras, AccountType primaryType) {
        var before = controller.getCurrentPlan();
        var failure = new AtomicReference<Throwable>();
        Platform.runLater(() -> {
            var pane = activeWizardPane();
            try {
                fill(person(pane, "primary"), "Synthetic", "Primary", LocalDate.of(1964, 5, 6), MortalityCategory.FEMALE);
                ((Button) pane.lookup("#wizard-add-spouse")).fire();
                fill(person(pane, "spouse"), "Synthetic", "Spouse", LocalDate.of(1966, 7, 8), MortalityCategory.MALE);
                button(pane, "Next").fire();
                CompleteWizardFixtures.account(pane, "Synthetic IRA", primaryType, AccountOwnership.PRIMARY, "100000");
                if (primaryType == AccountType.TRADITIONAL_401K || primaryType == AccountType.TRADITIONAL_403B) {
                    CompleteWizardFixtures.account(pane, "Synthetic primary Traditional IRA",
                            AccountType.TRADITIONAL_IRA, AccountOwnership.PRIMARY, "100000");
                }
                CompleteWizardFixtures.account(pane, "Synthetic IRA", AccountType.TRADITIONAL_IRA, AccountOwnership.SPOUSE, "100000");
                if (mixedIras) {
                    CompleteWizardFixtures.account(pane, "Synthetic Roth", AccountType.ROTH_IRA, AccountOwnership.PRIMARY, "100000");
                    CompleteWizardFixtures.account(pane, "Synthetic Roth", AccountType.ROTH_IRA, AccountOwnership.SPOUSE, "100000");
                }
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
        assertNull(controller.getAcceptedProjectionSnapshot());
        root.applyCss();
        ((Button) root.lookup("#apply-configuration")).fire();
        assertNull(controller.getAcceptedProjectionSnapshot());
        ((Button) root.lookup("#recalculate-projection")).fire();
    }

    @SuppressWarnings("unchecked")
    private static void applyResidence(Parent root, StateTaxJurisdiction state) {
        view(root, "view-planning-mode").fire();
        root.applyCss();
        ((ComboBox<StateTaxJurisdiction>) root.lookup("#state-of-residence")).setValue(state);
        ((Button) root.lookup("#apply-configuration")).fire();
        ((Button) root.lookup("#recalculate-projection")).fire();
    }

    private static void chooseElection(MainWindow window, Parent root, SpousalInheritanceAssumption.Treatment election) throws Exception {
        view(root, "view-planning-mode").fire();
        root.applyCss();
        ((javafx.scene.control.RadioButton) root.lookup("#mode-basic")).fire();
        view(root, "view-assumptions").fire();
        var assumptions = field(window, "assumptionsView");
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
