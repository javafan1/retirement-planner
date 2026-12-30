package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.*;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.roth.RothConversionDestinationService;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxUnavailableException;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import com.daviddunn.retirementplanner.ui.views.CompatibilityLedger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

class DetailedRetirementTest {
    @TempDir Path directory;

    private RetirementPlan plan(String id) throws Exception {
        return CompatibilityFixtures.planForResults(directory, id);
    }

    private static ProjectionExecutionResult run(RetirementPlan plan) {
        return IndependentTaxProjection.execute(plan, plan.getIndependentTaxPolicy().options()).outcome();
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void emptyEmployerPositionsDoNotEstablishExpandedExecution(boolean roth) throws Exception {
        var plan = plan("I05null-TX-all18Owner");
        assertEquals(DetailedRetirementProfile.EXPANDED_SUCCESSION, DetailedRetirementProfile.select(plan).orElseThrow());
        for (var account : plan.getAccountPortfolio().getAccounts()) {
            if (roth ? account.getType().isRothEmployerPlan() : account.getType().isPretaxEmployerPlan()) {
                account.setCurrentBalance(ZERO);
                account.setOpeningRmdAccountData(null);
            }
        }
        assertTrue(DetailedRetirementProfile.select(plan).isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> run(plan));
    }

    @Test
    void noElectionOrIncompletePriorBalanceCannotEstablishAuthority() throws Exception {
        var missing = plan("I05null-AZ-missingElection");
        var election = assertThrows(SpousalIraRmdUnavailable.class, () -> run(missing));
        assertEquals(SpousalIraRmdUnavailable.Reason.FEDERAL_EVIDENCE_REQUIRED, election.reason());

        var expanded = plan("I05bas-TX-all18Ben");
        var contract = expanded.getAccountPortfolio().getAccounts().get(4);
        assertEquals(AccountType.TRADITIONAL_403B, contract.getType());
        contract.setOpeningRmdAccountData(new OpeningRmdAccountData(2040, BigDecimal.ONE, ZERO, true));
        assertEquals(SpousalIraRmdUnavailable.Reason.INCOMPATIBLE_ACCOUNT_HISTORY,
                assertThrows(SpousalIraRmdUnavailable.class, () -> run(expanded)).reason());
        contract.setOpeningRmdAccountData(new OpeningRmdAccountData(2040, contract.getCurrentBalance(), ZERO, false));
        assertEquals(SpousalIraRmdUnavailable.Reason.UNRESOLVED_MANDATORY_DISTRIBUTION,
                assertThrows(SpousalIraRmdUnavailable.class, () -> run(expanded)).reason());
    }

    @ParameterizedTest
    @ValueSource(strings = {"I05null-TX-all18Owner", "I05bas-AZ-all18SpouseDiesBen", "I05-MI-all18Ben"})
    void rolloverSetupUsesCurrentLinksOnlyAfterConsent(String id) throws Exception {
        var plan = plan(id);
        var portfolio = plan.getAccountPortfolio();
        var destination = portfolio.getAccounts().stream().filter(a -> a.getType() == AccountType.ROTH_IRA)
                .findFirst().orElseThrow();
        var survivor = destination.getOwnership();
        portfolio.removeAccount(destination);
        var service = new RothConversionDestinationService();
        assertThrows(SpousalIraRmdUnavailable.class, () -> service.applyRolloverDestinations(plan));
        assertThrows(SpousalIraRmdUnavailable.class, () -> run(plan));
        // Model fresh, unlinked employer products. Inspection must not create the receiving account.
        for (var account : List.copyOf(portfolio.getAccounts())) {
            if (account.getType().isRothEmployerPlan()) {
                portfolio.removeAccount(account);
                portfolio.addAccount(AccountFactory.create(account.getType(), account.getName(),
                        account.getOwnership(), account.getCurrentBalance()));
            }
        }
        var original = CompleteProjectionSnapshot.freeze(plan);
        assertEquals(List.of(survivor), service.ownersRequiringRolloverDestination(plan));
        assertEquals(original, CompleteProjectionSnapshot.freeze(plan));
        assertTrue(service.applyRolloverDestinations(plan));
        assertFalse(service.applyRolloverDestinations(plan));
        var applied = CompleteProjectionSnapshot.freeze(plan);
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class, run(plan));
        assertEquals(3, result.rothSuccession().transfers().size());
        assertTrue(result.rothSuccession().transfers().stream().allMatch(t -> t.destination().owner() == survivor));
        assertEquals(applied, CompleteProjectionSnapshot.freeze(plan));
    }

    @ParameterizedTest
    @ValueSource(strings = {"reportedOwner", "reportedBen", "reportedPrimaryDiesOwner", "reportedPrimaryDiesBen"})
    void actualSuccessorPaysSpendingAndTaxWithoutAnUnverifiedDeduction(String profile) throws Exception {
        var plan = plan("I05null-MI-" + profile);
        var when = LocalDate.of(2034, 1, 1);
        plan.getHousehold().addExpense(new Expense("Spending", new BigDecimal("150000"), GrowthCategory.GENERAL,
                when, when, ExpenseType.ONE_TIME));
        var before = CompleteProjectionSnapshot.freeze(plan);
        var live = assertInstanceOf(ProjectionExecutionResult.Completed.class, run(plan));
        var inputs = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(before,
                BasicEstimatedGovernmentRules.captureBundled(), null);
        var saved = CompleteProjectionSnapshot.captureIndependentTaxPolicy(UUID.randomUUID(), inputs, live, Instant.now());
        CompatibilityLedger.verifySuccession(saved);
        var year = saved.restoreProjection().getYearAt(1);
        assertTrue(year.getFederalIncomeTax().signum() > 0);
        assertTrue(year.getStateIncomeTax().signum() > 0);
        assertTrue(year.getTaxFundingWithdrawal().subtract(year.getTotalIncomeTax()).abs()
                .compareTo(new BigDecimal(".01")) <= 0);
        var debits = year.getIncomeSources().stream().filter(s -> s.successorOrdinary().isPresent()).toList();
        assertEquals(List.of(IncomeSourceAttribution.Purpose.CASH_FLOW, IncomeSourceAttribution.Purpose.TAX_FUNDING),
                debits.stream().map(IncomeSourceAttribution::purpose).toList());
        assertTrue(debits.stream().allMatch(s -> s.account().orElseThrow().owner() != s.owner().orElseThrow()));
        var assessment = saved.annual().years().get(1).state().michigan();
        assertEquals(0, assessment.deduction().signum());
        assertTrue(assessment.decisions().stream().allMatch(d -> d.reason().equals("SUCCESSOR_RETIREMENT_QUALIFICATION_UNAVAILABLE")));
        assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
    }

    @ParameterizedTest
    @ValueSource(strings = {"IA", "PA"})
    void stateEvidenceRemainsRequiredForEarlyRetirementCash(String state) throws Exception {
        var plan = plan("I05-" + state + "-reportedOwner");
        var primary = plan.getHousehold().getPrimaryPerson();
        primary.setBirthDate(LocalDate.of(1982, 6, 15));
        primary.removeIncomeSource(primary.getIncomeSources().getFirst());
        var when = LocalDate.of(2034, 1, 1);
        plan.getHousehold().addExpense(new Expense("Spending", new BigDecimal("150000"), GrowthCategory.GENERAL,
                when, when, ExpenseType.ONE_TIME));
        var refusal = assertThrows(StateTaxUnavailableException.class, () -> run(plan));
        assertEquals(2034, refusal.taxYear());
    }
}
