package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.ui.MainWindow;
import com.daviddunn.retirementplanner.ui.dialogs.AccountDialog;
import com.daviddunn.retirementplanner.ui.views.AssumptionsView;
import com.daviddunn.retirementplanner.ui.views.ResultsSummaryView;
import com.daviddunn.retirementplanner.ui.views.RothConversionView;
import com.daviddunn.retirementplanner.ui.wizard.NewPlanWizardTestSupport;
import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.stage.Window;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static com.daviddunn.retirementplanner.ui.wizard.NewPlanWizardTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

class FederalRothDesktopTest {
    @TempDir Path directory;

    @BeforeAll static void start() throws Exception {
        NewPlanWizardTestSupport.startFx();
    }

    @ParameterizedTest
    @CsvSource({"I01adv-MI,true,false", "I02null-FL,false,true", "I02bas-MI,true,true", "I01null-FL,false,false"})
    void bothEditorsPublishFreshResults(String route, boolean preference, boolean summary) throws Exception {
        var plan = new CompatibilityFixtures(directory).create(route + "-coupleSpouseDiesRmdConvertSched").plan();
        var proposed = FederalRothAuthoringTest.extend(plan, true);
        try (var session = new TaxCompatibilityTest.Session(directory, preference)) {
            var controller = session.controller;
            controller.newPlan(plan);
            fx(() -> {
                var window = new MainWindow(controller);
                edit(window, summary);
                apply(window, summary);
                assertEquals(proposed.getSourcePolicy(), plan.getRothConversionRequest().getSourcePolicy());
                assertEquals(2060, plan.getRothConversionRequest().getScheduling().conversionEndYear());
                assertTrue(controller.isArkansasProjectionRunning());
            });
            awaitPublication(controller);
            FederalRothAuthoringTest.assertOwnerReport(controller.getAcceptedProjectionSnapshot());
        }
    }

    @ParameterizedTest
    @CsvSource({"I01adv,true", "I01null,false", "I02null,true", "I02bas,false",
            "L03,true", "L03,false", "L01,true", "L01,false"})
    void ordinaryScheduleCanBeEditedWithoutSuccessorSources(String route, boolean summary) throws Exception {
        var plan = FederalCombinationHistoryTest.bothAlive(
                new CompatibilityFixtures(directory).create(route + "-MI-coupleSpouseDiesRmdConvertSched").plan());
        boolean independent = plan.getIndependentTaxPolicy() != null;
        try (var session = new TaxCompatibilityTest.Session(directory, independent)) {
            var controller = session.controller;
            controller.newPlan(plan);
            fx(() -> {
                var window = new MainWindow(controller);
                Object view = field(window, summary ? "resultsSummaryView" : "rothConversionView");
                Object pending = field(view, summary ? "pendingRothSchedule" : "pendingSchedule");
                assertTrue(((CheckBox) field(pending, "survivorIra")).isDisabled());
                TextField end = field(pending, "endYear");
                assertFalse(end.isDisabled());
                end.setText("2036");
                apply(window, summary);
                assertEquals(2036, plan.getRothConversionRequest().getScheduling().conversionEndYear());
                assertEquals(independent, controller.isArkansasProjectionRunning());
            });
            awaitPublication(controller);
            assertEquals(List.of(0, 25000, 25000, 0), controller.getAcceptedProjectionSnapshot()
                    .restoreProjection().getYears().stream().map(y -> y.getRothConversion().intValueExact()).toList());
        }
    }

    @ParameterizedTest
    @CsvSource({"I02null,true", "I02bas,false", "I02adv,true", "I01null,false", "I01bas,true", "I01adv,false"})
    void sixFamilyPublicationShowsTheAcceptedFederalPolicy(String route, boolean preference) throws Exception {
        var plan = new CompatibilityFixtures(directory).create(route + "-FL-sixFamily").plan();
        var input = directory.resolve("six.json");
        new JsonRetirementPlanRepository().save(plan, input);
        try (var session = new TaxCompatibilityTest.Session(directory, preference)) {
            var controller = session.controller;
            controller.open(input);
            controller.getProjectionRestoration().toCompletableFuture().get(20, TimeUnit.SECONDS);
            assertNull(controller.getAcceptedProjectionSnapshot());
            assertTrue(controller.getProjectionSnapshotNotice().contains("not recorded"));
            var window = new AtomicReference<MainWindow>();
            fx(() -> {
                window.set(new MainWindow(controller));
                ResultsSummaryView summary = field(window.get(), "resultsSummaryView");
                assertFalse(summary.lookup("#summary-spousal-inheritance-planning").isVisible());
                ((Button) summary.lookup("#recalculate-projection")).fire();
                assertTrue(controller.isArkansasProjectionRunning());
            });
            awaitPublication(controller);
            var accepted = controller.getAcceptedProjectionSnapshot();
            assertTrue(controller.currentProjectionDeterministicallyApplicable());
            assertTrue(accepted.federalSuccessionApplied());
            var years = controller.peekCurrentProjection().getYears();
            assertEquals(60000, years.getFirst().getRequiredMinimumDistribution().intValueExact());
            assertEquals(0, new BigDecimal("77501.65").compareTo(years.getLast().getRequiredMinimumDistribution()));
            assertEquals(0, new BigDecimal("1892070.04").compareTo(years.getLast().getEndingInvestableAssets()));
            String disclosure = "State income tax: OFF | NIIT: " + (route.startsWith("I02") ? "CALCULATED" : "Not Modeled");
            fx(() -> {
                Label status = field(window.get(), "statusLabel");
                assertEquals("Independent tax projection updated. " + disclosure, status.getText());
                AssumptionsView assumptions = field(window.get(), "assumptionsView");
                Label help = field(assumptions, "inheritanceNotice");
                assertFalse(help.getText().contains("Florida Basic"));
                assertTrue(help.getText().contains("federal"));
                ComboBox<?> treatment = field(assumptions.planningModeView(), "treatment");
                treatment.getSelectionModel().select(preference ? 0 : 1);
                assertTrue(assumptions.applyChanges());
                assertEquals(!preference, controller.stateLocalIncomeTaxesEnabled());
                assertTrue(status.getText().contains("independent tax policy is unchanged"), status.getText());
                assertEquals(accepted.id(), controller.getAcceptedProjectionSnapshot().id());
                assertTrue(controller.currentProjectionDeterministicallyApplicable());
            });
            controller.save();
            controller.newPlan();
            controller.open(input);
            controller.getProjectionRestoration().toCompletableFuture().get(20, TimeUnit.SECONDS);
            assertEquals(accepted.id(), controller.getAcceptedProjectionSnapshot().id());
            assertEquals("Original projection restored from saved results. " + disclosure,
                    controller.getProjectionSnapshotNotice());
            controller.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst().deposit(BigDecimal.ONE);
            controller.markModified();
            assertTrue(controller.getProjectionSnapshotNotice().contains("Outdated"));
            assertFalse(controller.getProjectionSnapshotNotice().contains("CALCULATED"));
            assertEquals(accepted.id(), controller.getAcceptedProjectionSnapshot().id());
        }
    }

    @ParameterizedTest
    @CsvSource({"true,false", "false,true"})
    void strictSavingsScheduleEditsKeepTheOriginalOwner(boolean summary, boolean preference) throws Exception {
        var plan = new CompatibilityFixtures(directory).create("I02null-FL-strictSavings").plan();
        try (var session = new TaxCompatibilityTest.Session(directory, preference)) {
            var controller = session.controller;
            controller.newPlan(plan);
            fx(() -> {
                var window = new MainWindow(controller);
                Object view = field(window, summary ? "resultsSummaryView" : "rothConversionView");
                TextField amount = field(view, summary ? "rothAmountField" : "conversionAmountField");
                amount.setText("15000");
                apply(window, summary);
                assertTrue(controller.isArkansasProjectionRunning());
            });
            awaitPublication(controller);
            var result = controller.getAcceptedProjectionSnapshot();
            assertEquals(4, result.version());
            assertNull(result.restoreInputs().getFinancialCalculationMode());
            for (var year : result.annual().years()) {
                assertEquals(15000, year.spouseRoth().intValueExact());
                assertEquals(0, year.primaryRoth().signum());
            }
        }
    }

    @Test
    void estimatorShortfallRemainsAnAllocationFailure() throws Exception {
        var plan = new CompatibilityFixtures(directory).create("I03bas-MI-coupleSpouseDiesRmdConvertSched").plan();
        com.daviddunn.retirementplanner.domain.projection.FederalOnlyExecutionTest.replaceIraProduct(plan, 1, AccountType.SIMPLE_IRA);
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().stream().filter(RothIRA.class::isInstance).toList().forEach(portfolio::removeAccount);
        new com.daviddunn.retirementplanner.domain.roth.RothConversionDestinationService()
                .apply(plan, FederalRothAuthoringTest.extend(plan, true));
        var result = com.daviddunn.retirementplanner.domain.projection.ProjectionEngine.projectIndependentEstimated(
                plan, com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules.captureBundled());
        var failure = assertInstanceOf(com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult
                .InsufficientFunds.class, result).fundingFailure();
        assertEquals(2060, failure.calendarYear());
        assertEquals("WITHDRAWAL_ALLOCATION", failure.stage().name());
        assertEquals(0, new BigDecimal("1836.1568").compareTo(failure.shortfallAmount()));
    }

    @ParameterizedTest
    @CsvSource({"I01null,true,TRADITIONAL_IRA", "I02adv,false,TRADITIONAL_IRA",
            "I02bas,true,SEP_IRA", "I02null,false,ROLLOVER_IRA", "I03bas,true,SIMPLE_IRA", "I03adv,false,SEP_IRA"})
    void destinationConsentIsAtomicAndSurvivorSpecific(String route, boolean summary, AccountType product) throws Exception {
        var plan = new CompatibilityFixtures(directory).create(route + "-MI-coupleSpouseDiesRmdConvertSched").plan();
        if (product != AccountType.TRADITIONAL_IRA) {
            com.daviddunn.retirementplanner.domain.projection.FederalOnlyExecutionTest.replaceIraProduct(plan, 1, product);
        }
        FederalRothAuthoringTest.extend(plan, true);
        var accounts = plan.getAccountPortfolio();
        if (route.startsWith("I03")) {
            accounts.getAccounts().get(1).setCurrentBalance(new BigDecimal("550000"));
        }
        accounts.getAccounts().stream().filter(RothIRA.class::isInstance).toList().forEach(accounts::removeAccount);
        try (var session = new TaxCompatibilityTest.Session(directory, true)) {
            var controller = session.controller;
            controller.newPlan(plan);
            fx(() -> {
                var window = new MainWindow(controller);
                edit(window, summary);
                var before = CompleteProjectionSnapshot.freeze(plan);
                var revision = controller.getSourcePlanRevision();
                var prompts = answer("Cancel");
                apply(window, summary);
                assertEquals(1, prompts.get());
                assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
                assertEquals(revision, controller.getSourcePlanRevision());
                assertFalse(controller.isArkansasProjectionRunning());
                prompts = answer("Create Modeled Account");
                apply(window, summary);
                assertEquals(1, prompts.get());
                assertEquals(revision + 1, controller.getSourcePlanRevision());
                assertEquals(3, accounts.getAccounts().size());
                var created = assertInstanceOf(RothIRA.class, accounts.getAccounts().getLast());
                assertTrue(created.isModeledDestination());
                assertEquals(BigDecimal.ZERO, created.getCurrentBalance());
                assertEquals(com.daviddunn.retirementplanner.domain.model.AccountOwnership.PRIMARY, created.getOwnership());
                if (route.startsWith("I03")) {
                    assertFalse(controller.isArkansasProjectionRunning());
                    ResultsSummaryView results = field(window, "resultsSummaryView");
                    ((Button) results.lookup("#recalculate-projection")).fire();
                    assertTrue(controller.isArkansasProjectionRunning());
                }
            });
            awaitPublication(controller);
            var snapshot = controller.getAcceptedProjectionSnapshot();
            if (route.startsWith("I03")) {
                assertTrue(snapshot.independentEstimator());
                assertTrue(snapshot.rothSchedulingDisclosure().contains("survivor-owned"));
            } else if (product != AccountType.TRADITIONAL_IRA) {
                assertTrue(snapshot.provenance().contains("/STRICT_SUCCESSOR/"));
                assertEquals(product, snapshot.annual().accounts().get(1).type());
                assertTrue(snapshot.rothSchedulingDisclosure().contains("survivor-owned"));
            }
            assertTrue(snapshot.restoreProjection().getYears().stream().flatMap(y -> y.getIncomeSources().stream())
                    .anyMatch(s -> s.successorConversion().isPresent()));
            StateAdmissionTest.verifyHistory(directory, controller, snapshot);
        }
    }

    @ParameterizedTest
    @CsvSource({"false,false,false", "true,false,false", "true,true,false", "false,true,true", "true,false,true"})
    void recalculateRequiresConsentForMissingRolloverDestination(boolean preference, boolean missing, boolean estimated)
            throws Exception {
        var plan = new CompatibilityFixtures(directory).create(estimated ? "I03bas-MI-all18Owner" : "I02bas-FL-all18Owner").plan();
        var portfolio = plan.getAccountPortfolio();
        if (missing) {
            for (var account : portfolio.getAccounts()) {
                if (account instanceof RothIRA) portfolio.removeAccount(account);
                if (account.getType().isRothEmployerPlan()) {
                    portfolio.removeAccount(account);
                    portfolio.addAccount(
                            com.daviddunn.retirementplanner.domain.financial.AccountFactory.create(
                                    account.getType(), account.getName(), account.getOwnership(), account.getCurrentBalance()));
                }
            }
        }
        if (estimated && missing) {
            var folder = java.nio.file.Files.createDirectories(Path.of("target", "est-restore-7"));
            new JsonRetirementPlanRepository().save(plan, folder.resolve("Consent.json"));
        }
        try (var session = new TaxCompatibilityTest.Session(directory, preference)) {
            var controller = session.controller;
            controller.newPlan(plan);
            fx(() -> {
                var window = new MainWindow(controller);
                ResultsSummaryView summary = field(window, "resultsSummaryView");
                var recalc = (Button) summary.lookup("#recalculate-projection");
                if (missing) {
                    var prompts = answer("Cancel");
                    recalc.fire();
                    assertEquals(1, prompts.get());
                    assertFalse(controller.isArkansasProjectionRunning());
                    assertTrue(portfolio.getAccounts().stream().noneMatch(RothIRA.class::isInstance));
                }
                var prompts = answer("Create Modeled Account");
                recalc.fire();
                assertEquals(missing ? 1 : 0, prompts.get());
                assertTrue(controller.isArkansasProjectionRunning());
            });
            awaitPublication(controller);
            var result = controller.getAcceptedProjectionSnapshot();
            assertEquals(estimated ? 4 : 10, result.version());
            if (estimated) com.daviddunn.retirementplanner.ui.views.CompatibilityLedger.verifySuccession(result);
            assertEquals(estimated, result.independentEstimator());
            var year = result.restoreProjection().getFirstYear();
            assertEquals(0, new BigDecimal("72000").compareTo(year.getRequiredMinimumDistribution()));
            assertEquals(0, new BigDecimal("4280").compareTo(year.getFederalIncomeTax()));
            assertEquals(3, result.annual().rothSuccession().transfers().size());
            if (missing) {
                var destination = portfolio.getAccounts().stream().filter(RothIRA.class::isInstance).findFirst().orElseThrow();
                assertEquals(0, destination.getCurrentBalance().signum());
                StateAdmissionTest.verifyHistory(directory, controller, result);
            }
        }
    }

    @ParameterizedTest
    @CsvSource({"I03null,true", "I03adv,false"})
    void estimatorRequiresConsentBeforePublishingBothOwners(String route, boolean summary) throws Exception {
        var plan = FederalCombinationHistoryTest.bothAlive(
                new CompatibilityFixtures(directory).create(route + "-MI-coupleSpouseDiesRmdConvertSched").plan());
        var accounts = plan.getAccountPortfolio();
        accounts.getAccounts().stream().filter(RothIRA.class::isInstance).toList().forEach(accounts::removeAccount);
        if (!summary) {
            var sample = java.nio.file.Files.createDirectories(Path.of("target", "est-restore-6")).resolve("consent.json");
            new JsonRetirementPlanRepository().save(plan, sample);
        }
        try (var session = new TaxCompatibilityTest.Session(directory, true)) {
            var controller = session.controller;
            controller.newPlan(plan);
            fx(() -> {
                var window = new MainWindow(controller);
                Object view = field(window, summary ? "resultsSummaryView" : "rothConversionView");
                Object pending = field(view, summary ? "pendingRothSchedule" : "pendingSchedule");
                assertTrue(((CheckBox) field(pending, "survivorIra")).isDisabled());
                ((TextField) field(pending, "endYear")).setText("2036");
                var before = CompleteProjectionSnapshot.freeze(plan);
                var revision = controller.getSourcePlanRevision();
                var prompts = answer("Cancel");
                apply(window, summary);
                assertEquals(1, prompts.get());
                assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
                assertEquals(revision, controller.getSourcePlanRevision());
                prompts = answer("Create Modeled Account");
                apply(window, summary);
                assertEquals(1, prompts.get());
                assertEquals(revision + 1, controller.getSourcePlanRevision());
                assertEquals(2, accounts.getAccounts().stream().filter(RothIRA.class::isInstance)
                        .map(RothIRA.class::cast).filter(RothIRA::isModeledDestination)
                        .map(RothIRA::getOwnership).distinct().count());
                assertFalse(controller.isArkansasProjectionRunning());
                ResultsSummaryView results = field(window, "resultsSummaryView");
                ((Button) results.lookup("#recalculate-projection")).fire();
                assertTrue(controller.isArkansasProjectionRunning());
            });
            awaitPublication(controller);
            var snapshot = controller.getAcceptedProjectionSnapshot();
            assertTrue(snapshot.independentEstimator());
            assertEquals(List.of(0, 25000, 25000, 0), snapshot.restoreProjection().getYears().stream()
                    .map(y -> y.getRothConversion().intValueExact()).toList());
        }
    }

    private static void edit(MainWindow window, boolean summary) throws Exception {
        Object view = field(window, summary ? "resultsSummaryView" : "rothConversionView");
        Object pending = field(view, summary ? "pendingRothSchedule" : "pendingSchedule");
        CheckBox optIn = field(pending, "survivorIra");
        assertFalse(optIn.isDisabled());
        ((TextField) field(pending, "endYear")).setText("2060");
        optIn.fire();
        assertTrue(optIn.isSelected());
    }

    private static void apply(MainWindow window, boolean summary) throws Exception {
        if (summary) {
            ResultsSummaryView view = field(window, "resultsSummaryView");
            ((Button) field(view, "applyRothButton")).fire();
        } else {
            RothConversionView view = field(window, "rothConversionView");
            ((Button) field(view, "applyButton")).fire();
        }
    }

    private static AtomicInteger answer(String choice) {
        var prompts = new AtomicInteger();
        Platform.runLater(() -> List.copyOf(Window.getWindows()).stream().filter(Window::isShowing)
                .map(w -> w.getScene().getRoot()).filter(DialogPane.class::isInstance).map(DialogPane.class::cast)
                .forEach(pane -> {
                    if (pane.getStyleClass().contains("roth-destination-confirmation")) {
                        prompts.incrementAndGet();
                        button(pane, choice).fire();
                    } else ((Button) pane.lookupButton(pane.getButtonTypes().getFirst())).fire();
                }));
        return prompts;
    }

    private static void awaitPublication(ApplicationController controller) throws Exception {
        long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
        while (controller.isArkansasProjectionRunning() && System.nanoTime() < end) pulses();
        fx(() -> {
            assertFalse(controller.isArkansasProjectionRunning());
            assertNotNull(controller.getAcceptedProjectionSnapshot());
            assertTrue(controller.getAcceptedProjectionSnapshot().matches(controller.getCurrentPlan()));
        });
    }

    @Test void inheritedAccountGuidanceExplainsTheOpeningLimit() throws Exception {
        fx(() -> {
            var dialog = new AccountDialog(null);
            ComboBox<AccountType> types = field(dialog, "typeCombo");
            for (var type : List.of(AccountType.INHERITED_TRADITIONAL_IRA, AccountType.INHERITED_ROTH_IRA)) {
                types.setValue(type);
                assertTrue(types.getAccessibleHelp().contains("Beneficiary distributions are not modeled"));
                assertTrue(types.getParent().getChildrenUnmodifiable().stream()
                        .anyMatch(n -> n.isVisible() && n instanceof Label label
                                && label.getText().contains("positive balance")
                                && types.getAccessibleHelp().startsWith(label.getText())));
            }
        });
    }
}
