package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.benefit.BenefitFixtures;
import com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.PersonReference;
import com.daviddunn.retirementplanner.domain.financial.AccountFactory;
import com.daviddunn.retirementplanner.domain.financial.Expense;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.income.Pension;
import com.daviddunn.retirementplanner.domain.income.RetirementIncomeSourceOrigin;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.NiitUnsupportedInputException;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class SharedZeroIncomeTest {
    @TempDir Path scratch;

    private RetirementPlan plan() throws Exception {
        return CompatibilityFixtures.planForResults(scratch, "I05null-TX-positive");
    }

    private static ProjectionExecutionResult execute(RetirementPlan plan) {
        return IndependentTaxProjection.executeFrozen(plan, BasicEstimatedGovernmentRules.captureBundled().rules(), null);
    }

    @ParameterizedTest
    @EnumSource(WithdrawalStrategyType.class)
    void fundingAndRepricingFollowActualDebitsThroughBasisExhaustion(WithdrawalStrategyType order) throws Exception {
        var plan = plan();
        var p = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(p.getEconomicAssumptions(), p.getTaxAssumptions(),
                new WithdrawalAssumptions(order), p.getDeathScenarioAssumptions(), 3,
                p.getProjectionStartDate(), p.getStateTaxAssumptions()));
        var before = CompleteProjectionSnapshot.freeze(plan);
        var frozen = assertInstanceOf(ProjectionExecutionResult.Completed.class, execute(plan));
        var direct = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                IndependentTaxProjection.execute(plan, plan.getIndependentTaxPolicy().options()).outcome());
        assertEquals(3, frozen.completedYears().size());
        var type = order == WithdrawalStrategyType.TAXABLE_FIRST ? AccountType.BROKERAGE : AccountType.TRADITIONAL_IRA;
        for (int i = 0; i < 3; i++) {
            var year = frozen.completedYears().get(i);
            assertEquals(year.getEndingInvestableAssets(), direct.completedYears().get(i).getEndingInvestableAssets());
            var receipt = year.getIncomeSources().stream().flatMap(s -> s.conditionalBenefit().stream())
                    .findFirst().orElseThrow();
            assertEquals(0, new BigDecimal(List.of("5760", "13040", "14400").get(i)).compareTo(receipt.taxable()));
            assertEquals(0, new BigDecimal(i == 0 ? "1360" : "0").compareTo(receipt.annuityBasis().closing()));
            var cash = year.getHouseholdCashSettlement();
            var expected = receipt.taxable().add(year.getRothConversion());
            if (type == AccountType.TRADITIONAL_IRA) expected = expected.add(year.getPortfolioWithdrawal());
            assertEquals(0, expected.compareTo(year.getModifiedAdjustedGrossIncome()));
            assertEquals(0, expected.compareTo(year.getAdjustedGrossIncome()));
            assertEquals(0, cash.medicarePremiums().compareTo(year.getAnnualMedicarePremium()));
            assertEquals(0, cash.incomeTaxes().compareTo(year.getFederalIncomeTax()));
            assertTrue(cash.incomeTaxes().subtract(cash.taxFundingWithdrawal()).abs()
                    .compareTo(new BigDecimal("0.01")) <= 0);
            if (i == 0) {
                assertTrue(cash.taxFundingWithdrawal().signum() > 0 && cash.spendingWithdrawal().signum() > 0);
                for (var purpose : List.of(IncomeSourceAttribution.Purpose.CASH_FLOW, IncomeSourceAttribution.Purpose.TAX_FUNDING)) {
                    var debit = year.getIncomeSources().stream().filter(s -> s.account().isPresent() && s.purpose() == purpose)
                            .findFirst().orElseThrow();
                    assertEquals(type, debit.account().orElseThrow().type());
                    assertEquals(type == AccountType.BROKERAGE, debit.modeledTaxableAmount().isEmpty());
                }
            }
        }
        assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
            "I05,409838.95,14109.60,75829.35", "I06,414693.26,17580.00,77213.26"})
    void deferredTaxFundingRepricesTheMedicareTier(String route, BigDecimal magi, BigDecimal premium,
            BigDecimal tax) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, route + "-FL-positive");
        // Brokerage is exhausted by spending. Only the IRA can pay the incremental tax.
        var brokerage = plan.getAccountPortfolio().getAccounts().getLast();
        assertEquals(AccountType.BROKERAGE, brokerage.getType());
        brokerage.setCurrentBalance(new BigDecimal("1000"));
        plan.getHousehold().addExpense(new Expense("Additional spending", new BigDecimal("15350")));
        boolean modeled = route.equals("I06");
        var frozen = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(CompleteProjectionSnapshot.freeze(plan),
                BasicEstimatedGovernmentRules.captureBundled(), modeled
                        ? com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules.captureBundled() : null);
        var completed = assertInstanceOf(ProjectionExecutionResult.Completed.class, frozen.execute());
        var year = completed.completedYears().getFirst();
        assertEquals(magi, year.getAdjustedGrossIncome().setScale(2, java.math.RoundingMode.HALF_UP));
        assertEquals(premium, year.getAnnualMedicarePremium());
        assertEquals(tax, year.getTaxFundingWithdrawal().setScale(2, java.math.RoundingMode.HALF_UP));
        assertEquals(0, year.getStateIncomeTax().signum());
        assertFalse(year.stateLocalTaxesDisabled());
        var sources = year.getIncomeSources();
        assertTrue(sources.stream().anyMatch(s -> s.purpose() == IncomeSourceAttribution.Purpose.CASH_FLOW
                && s.account().orElseThrow().type() == AccountType.BROKERAGE && s.modeledTaxableAmount().isEmpty()));
        assertTrue(sources.stream().anyMatch(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING
                && s.account().orElseThrow().type() == AccountType.TRADITIONAL_IRA));
        var receipts = sources.stream().flatMap(s -> s.niit().stream()).toList();
        assertEquals(modeled ? 1 : 0, receipts.size());
        if (modeled) {
            assertTrue(receipts.getFirst().boundedExclusions().brokerage());
            assertEquals(new BigDecimal("218.88"), receipts.getFirst().tax());
        }
    }

    @Test
    void onlyTheSharedZeroIncomeProfilesQualify() throws Exception {
        var texas = CompatibilityFixtures.planForResults(scratch, "I06-TX-positive");
        assertThrows(IllegalArgumentException.class, () -> execute(texas)); // Frozen rules are mandatory.
        var positive = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                IndependentTaxProjection.executeFrozen(texas, BasicEstimatedGovernmentRules.captureBundled().rules(),
                        com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules.captureBundled()));
        var year = positive.completedYears().getFirst();
        assertEquals(0, year.getStateIncomeTax().signum());
        assertEquals(0, new BigDecimal("218.88").compareTo(year.getIncomeSources().stream()
                .flatMap(source -> source.niit().stream()).findFirst().orElseThrow().tax()));
        for (var id : List.of("I06-AZ-positive", "I05-AZ-positive", "I05-AR-positive", "I05-FL-annuity",
                "I05-FL-singlePension", "I05-TX-positiveClean")) {
            var other = CompatibilityFixtures.planForResults(scratch, id);
            assertThrows(UnsupportedOperationException.class, () -> execute(other), id);
        }
        var pension = CompatibilityFixtures.planForResults(scratch, "I05-FL-positivePension");
        pension.setRothConversionRequest(null);
        assertThrows(UnsupportedOperationException.class, () -> execute(pension));
        var bracket = plan();
        bracket.setRothConversionRequest(new RothConversionRequest(true, 2030, BigDecimal.ZERO,
                RothConversionStopRule.NEVER, RothConversionStrategy.FILL_22_PERCENT_BRACKET, RothConversionFrequency.ONE_TIME));
        assertThrows(UnsupportedOperationException.class, () -> execute(bracket));
        var extra = plan();
        extra.setConditionalBenefits(List.of(extra.getConditionalBenefits().getFirst(), BenefitFixtures.monthly()));
        assertThrows(UnsupportedOperationException.class, () -> execute(extra));
        var wrongRecipient = plan();
        wrongRecipient.setConditionalBenefits(List.of(BenefitFixtures.change(
                wrongRecipient.getConditionalBenefits().getFirst(), "recipient", PersonReference.SPOUSE)));
        assertThrows(UnsupportedOperationException.class, () -> execute(wrongRecipient));
        for (var owner : List.of(AccountOwnership.SPOUSE, AccountOwnership.JOINT)) {
            var other = plan();
            var portfolio = other.getAccountPortfolio();
            portfolio.removeAccount(portfolio.getAccounts().getLast());
            portfolio.addAccount(AccountFactory.create(AccountType.BROKERAGE, "Other", owner, BigDecimal.TEN));
            assertThrows(UnsupportedOperationException.class, () -> execute(other));
        }
    }

    @Test
    void noSurvivorOrAdditionalIncomeAuthority() throws Exception {
        for (var death : List.of(DeathScenario.PRIMARY_DIES, DeathScenario.SPOUSE_DIES)) {
            var plan = plan();
            var p = plan.getPlanningAssumptions();
            plan.setPlanningAssumptions(new PlanningAssumptions(p.getEconomicAssumptions(), p.getTaxAssumptions(),
                    p.getWithdrawalAssumptions(), new DeathScenarioAssumptions(death, 2031), 3,
                    p.getProjectionStartDate(), p.getStateTaxAssumptions()));
            assertThrows(UnsupportedOperationException.class, () -> execute(plan));
        }
        var other = CompatibilityFixtures.planForResults(scratch, "I05-TX-positivePension");
        var pension = (Pension) other.getHousehold().getPrimaryPerson().getIncomeSources().getLast();
        pension.setSourceOrigin(RetirementIncomeSourceOrigin.INDIVIDUALLY_PURCHASED_CONTRACT);
        assertThrows(UnsupportedOperationException.class, () -> execute(other));
        var annual = plan();
        annual.setRothConversionRequest(new RothConversionRequest(true, 2030, BigDecimal.TEN,
                RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ANNUAL));
        assertThrows(UnsupportedOperationException.class, () -> execute(annual));
    }

    @Test
    void basisDateAndMichiganAnnuityRestrictionsStillApply() throws Exception {
        var plan = plan();
        var p = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(p.getEconomicAssumptions(), p.getTaxAssumptions(),
                p.getWithdrawalAssumptions(), p.getDeathScenarioAssumptions(), 1,
                p.getProjectionStartDate().plusMonths(1), p.getStateTaxAssumptions()));
        assertTrue(assertThrows(NiitUnsupportedInputException.class, () -> execute(plan)).getMessage().contains("investment"));
        var michigan = CompatibilityFixtures.planForResults(scratch, "I05-MI-positiveClean");
        assertTrue(assertThrows(NiitUnsupportedInputException.class, () -> execute(michigan)).getMessage().contains("Michigan"));
    }
}
