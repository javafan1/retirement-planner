package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.domain.model.DeathScenario;
import com.daviddunn.retirementplanner.domain.model.PlanningAssumptions;
import com.daviddunn.retirementplanner.domain.roth.RothConversionRequest;
import com.daviddunn.retirementplanner.ui.MainWindow;
import com.daviddunn.retirementplanner.ui.dialogs.OpeningRmdDialog;
import com.daviddunn.retirementplanner.ui.views.AssumptionsView;
import com.daviddunn.retirementplanner.ui.views.ResultsSummaryView;
import javafx.scene.control.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

import static com.daviddunn.retirementplanner.ui.wizard.NewPlanWizardTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;

class FederalEditingTest {
    @TempDir Path directory;

    @BeforeAll static void start() throws Exception {
        startFx();
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({"L03,false", "L01,false", "I02null,false", "I01null,false",
            "L03,true", "L01,true", "I02null,true", "I01null,true"})
    void bothSurviveRechecksTheAppliedScheduleWithoutChangingIt(String route, boolean survivorSource) throws Exception {
        var plan = new CompatibilityFixtures(directory).create(route + "-FL-strictSavings").plan();
        if (survivorSource) {
            var saved = plan.getRothConversionRequest();
            plan.setRothConversionRequest(new RothConversionRequest(true, saved.getStartYear(), saved.getAnnualAmount(),
                    null, saved.getStrategy(), saved.getFrequency(), null, saved.getScheduling(),
                    RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA));
        }
        var request = plan.getRothConversionRequest();
        var policy = plan.getIndependentTaxPolicy();
        var mode = plan.getFinancialCalculationMode();
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var controller = session.controller;
            controller.newPlan(plan);
            var window = new AtomicReference<MainWindow>();
            fx(() -> {
                window.set(new MainWindow(controller));
                ResultsSummaryView view = field(window.get(), "resultsSummaryView");
                ((Button) field(view, "applyEconomicButton")).fire();
            });
            settle(controller);
            var accepted = controller.getAcceptedProjectionSnapshot();
            assertNotNull(accepted);
            var original = controller.peekCurrentProjection();
            assertTrue(accepted.federalSuccessionApplied());
            fx(() -> {
                ResultsSummaryView view = field(window.get(), "resultsSummaryView");
                ComboBox<String> death = field(view, "deathScenarioComboBox");
                death.setValue("Both Survive");
                ((Button) field(view, "applyDeathButton")).fire();
            });
            settle(controller);
            assertEquals(DeathScenario.BOTH_SURVIVE, plan.getPlanningAssumptions()
                    .getDeathScenarioAssumptions().getDeathScenario());
            assertSame(request, plan.getRothConversionRequest());
            assertSame(mode, plan.getFinancialCalculationMode());
            assertSame(policy, plan.getIndependentTaxPolicy());
            fx(() -> {
                ResultsSummaryView view = field(window.get(), "resultsSummaryView");
                Object editor = field(view, "pendingRothSchedule");
                assertFalse(((CheckBox) field(editor, "versioned")).isDisabled());
                Label notice = field(window.get(), "projectionFundingNotice");
                if (!survivorSource) {
                    assertTrue(notice.getText().isEmpty(), notice.getText());
                    assertTrue(controller.currentProjectionDeterministicallyApplicable());
                    assertNotSame(accepted, controller.getAcceptedProjectionSnapshot());
                    var fresh = controller.getAcceptedProjectionSnapshot();
                    assertFalse(fresh.federalSuccessionApplied());
                    assertTrue(fresh.rothSchedulingDisclosure().contains("household RMDs"));
                    var first = fresh.restoreProjection().getFirstYear();
                    assertEquals(40000, first.getRequiredMinimumDistribution().intValueExact());
                    assertEquals(780, first.getFederalIncomeTax().intValueExact());
                    assertEquals(486960, first.getAnnualMedicarePremium().movePointRight(2).intValueExact());
                    assertTrue(fresh.annual().years().stream().allMatch(y -> y.spouseRoth().signum() == 0
                            && y.primaryRoth().signum() == 0));
                } else {
                    assertTrue(notice.getText().contains("Survivor IRA sourcing"), notice.getText());
                    assertTrue(notice.getText().contains("Roth Conversions"));
                    assertSame(accepted, controller.getAcceptedProjectionSnapshot());
                    assertSame(original, controller.peekCurrentProjection());
                    assertFalse(controller.currentProjectionDeterministicallyApplicable());
                    assertTrue(((Label) field(view, "projectionRangeLabel")).getText().startsWith("Retained projection"));
                    assertEquals(DeathScenario.PRIMARY_DIES, accepted.restoreInputs().getPlanningAssumptions()
                            .getDeathScenarioAssumptions().getDeathScenario());
                }
            });
        }
    }

    @ParameterizedTest
    @ValueSource(ints = {2035, 2041})
    void dateApplyKeepsTheOriginalEvidenceAndExplainsChronology(int year) throws Exception {
        var plan = new CompatibilityFixtures(directory).create("I02null-FL-strictSavings").plan();
        var a = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(a.getEconomicAssumptions(), a.getTaxAssumptions(),
                a.getWithdrawalAssumptions(), a.getDeathScenarioAssumptions(), 20,
                a.getProjectionStartDate(), a.getStateTaxAssumptions()));
        var account = plan.getAccountPortfolio().getAccounts().getFirst();
        var facts = account.getOpeningRmdAccountData();
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var controller = session.controller;
            controller.newPlan(plan);
            var window = new AtomicReference<MainWindow>();
            fx(() -> {
                window.set(new MainWindow(controller));
                AssumptionsView view = field(window.get(), "assumptionsView");
                DatePicker date = field(view, "projectionStartDatePicker");
                date.getEditor().setText(date.getConverter().toString(LocalDate.of(year, 1, 1)));
                assertTrue(view.applyChanges(), ((Label) field(view, "statusLabel")).getText());
                assertTrue(((Button) field(view, "openingRmdButton")).isVisible());
            });
            settle(controller);
            assertSame(facts, account.getOpeningRmdAccountData());
            fx(() -> {
                String notice = ((Label) field(window.get(), "projectionFundingNotice")).getText();
                assertTrue(notice.contains("2040"), notice);
                assertTrue(notice.contains(year == 2035 ? "December 31, 2034" : "precedes 2041-01-01"), notice);
                assertTrue(notice.contains("Review Opening RMD Information"), notice);
                assertFalse(notice.contains("Florida Basic"));
                AssumptionsView view = field(window.get(), "assumptionsView");
                DatePicker date = field(view, "projectionStartDatePicker");
                date.getEditor().setText(date.getConverter().toString(a.getProjectionStartDate()));
                assertTrue(view.applyChanges());
            });
            settle(controller);
            assertSame(facts, account.getOpeningRmdAccountData());
            assertTrue(controller.currentProjectionDeterministicallyApplicable());
            fx(() -> {
                assertTrue(((Label) field(window.get(), "projectionFundingNotice")).getText().isEmpty());
                assertTrue(((Label) field(window.get(), "statusLabel")).getText()
                        .contains("State income tax: OFF | NIIT: CALCULATED"));
            });
        }
    }

    @Test
    void preAgeRecordCanBeReviewedEvenWhenThereAreNoRequiredEntries() throws Exception {
        var plan = new CompatibilityFixtures(directory).create("I02null-FL-strictSavings").plan();
        plan.getHousehold().getPrimaryPerson().setBirthDate(LocalDate.of(1963, 5, 4));
        var a = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(a.getEconomicAssumptions(), a.getTaxAssumptions(),
                a.getWithdrawalAssumptions(), a.getDeathScenarioAssumptions(), 20,
                LocalDate.of(2035, 1, 1), a.getStateTaxAssumptions()));
        var accounts = plan.getAccountPortfolio().getAccounts();
        var original = accounts.getFirst().getOpeningRmdAccountData();
        fx(() -> {
            var view = new AssumptionsView();
            view.load(plan);
            assertTrue(((Button) field(view, "openingRmdButton")).isVisible());
            var dialog = new OpeningRmdDialog(plan);
            var content = ((ScrollPane) dialog.getDialogPane().getContent()).getContent();
            var checks = content.lookupAll(".check-box");
            assertEquals(2, checks.size());
            var removal = (CheckBox) checks.stream().filter(node ->
                    ((CheckBox) node).getText().contains(accounts.getFirst().getName())).findFirst().orElseThrow();
            assertFalse(removal.isSelected());
            removal.fire();
            assertSame(original, accounts.getFirst().getOpeningRmdAccountData());
            ((Button) dialog.getDialogPane().lookupButton(ButtonType.OK)).fire();
            assertNull(accounts.getFirst().getOpeningRmdAccountData());
            assertNotNull(accounts.get(1).getOpeningRmdAccountData());
        });
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            session.controller.newPlan(plan);
            var run = session.controller.beginIndependentTaxProjection();
            run.completion().toCompletableFuture().get(20, TimeUnit.SECONDS);
            assertEquals(ApplicationController.ControlledProjectionStatus.ACCEPTED,
                    session.controller.finishControlledArkansasProjection(run));
        }
    }

    @Test
    void changedYearDoesNotCopyTheFiveDecedentBalancesPaymentsOrConfirmations() throws Exception {
        var plan = new CompatibilityFixtures(directory).create("I02null-FL-sixFamily").plan();
        var a = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(a.getEconomicAssumptions(), a.getTaxAssumptions(),
                a.getWithdrawalAssumptions(), a.getDeathScenarioAssumptions(), 4,
                LocalDate.of(2039, 1, 1), a.getStateTaxAssumptions()));
        fx(() -> {
            var dialog = new OpeningRmdDialog(plan);
            Map<?, CheckBox> confirmations = field(dialog, "precedingYearConfirmations");
            assertEquals(5, confirmations.size());
            assertTrue(confirmations.values().stream().noneMatch(CheckBox::isSelected));
            for (String name : new String[]{"priorBalanceFields", "distributedFields"}) {
                Map<?, TextField> entries = field(dialog, name);
                assertTrue(entries.values().stream().allMatch(entry -> entry.getText().isBlank()));
            }
            ((Button) dialog.getDialogPane().lookupButton(ButtonType.CANCEL)).fire();
        });
        for (var account : plan.getAccountPortfolio().getAccounts()) {
            var data = account.getOpeningRmdAccountData();
            if (data == null) continue;
            assertEquals(2040, data.getDistributionYear());
            assertEquals(Boolean.TRUE, data.getPrecedingYearsSatisfied());
        }
    }

    private static void settle(ApplicationController controller) throws Exception {
        long end = System.nanoTime() + TimeUnit.SECONDS.toNanos(20);
        while (controller.isArkansasProjectionRunning() && System.nanoTime() < end) pulses();
        pulses();
        assertFalse(controller.isArkansasProjectionRunning());
    }
}
