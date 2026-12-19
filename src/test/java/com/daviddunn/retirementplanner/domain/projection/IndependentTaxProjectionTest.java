package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.*;
import com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.income.Pension;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.*;
import com.daviddunn.retirementplanner.domain.tax.state.ProductionStateTaxService;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

public class IndependentTaxProjectionTest {
    private static final TaxCalculationOptions FEDERAL_NIIT =
            new TaxCalculationOptions(StateIncomeTaxMode.OFF, NiitCalculationMode.ON);
    private static final TaxCalculationOptions MICHIGAN_NO_NIIT =
            new TaxCalculationOptions(StateIncomeTaxMode.FIFTY_STATES, NiitCalculationMode.OFF);

    @Test
    void explicitFederalOffBypassesTheDetailedCalculatorEvenForTaxFunding(@TempDir Path scratch) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, "I01adv-MI-singleRmdEmployerConvert");
        var state = new ProductionStateTaxService(
                Map.of(StateTaxJurisdiction.MI, request -> {
                    throw new AssertionError("Detailed state pricing invoked with explicit state OFF");
                }));
        var rules = BasicEstimatedGovernmentRules.captureBundled();
        var worker = ProjectionEngine.forFrozenIndependentTaxPolicy(
                new TaxFundingCalculator(state).withNiitMode(NiitCalculationMode.OFF), rules.rules());
        var expected = assertInstanceOf(ProjectionExecutionResult.Completed.class, worker.projectFederalOnly(plan));
        var actual = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                IndependentTaxProjection.executeFrozen(plan, rules.rules(), null));
        assertTrue(actual.completedYears().stream().anyMatch(y -> y.getTaxFundingWithdrawal().signum() > 0));
        assertEquals(RetainedProjectionSnapshot.captureFederalOnly(expected),
                RetainedProjectionSnapshot.captureFederalOnly(actual));
    }

    @ParameterizedTest
    @EnumSource(value = StateTaxJurisdiction.class, names = {"MI", "AR", "CA"})
    void federalOnlyPositiveNiitIgnoresDetailedStateAdmission(StateTaxJurisdiction residence) {
        var plan = annuityPlan(residence);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2030, amount("294240"),
                RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME));

        var result = IndependentTaxProjection.execute(plan, FEDERAL_NIIT);
        assertEquals(FEDERAL_NIIT, result.options());
        assertEquals(residence, result.residence());
        var year = completed(result).getFirstYear();
        // MFJ: 294240 conversion + 5760 taxable payments; 32200 standard deduction.
        money("300000", year.getAdjustedGrossIncome());
        money("267800", year.getFederalTaxableIncome());
        var niit = year.getIncomeSources().stream().flatMap(s -> s.niit().stream()).toList();
        assertEquals(1, niit.size());
        money("218.88", niit.getFirst().tax());
        money("49468", year.getFederalIncomeTax().subtract(niit.getFirst().tax()));
        money("49686.88", year.getFederalIncomeTax());
        money("10639.20", year.getAnnualMedicarePremium());
        money("294240", year.getRothConversion());
        money("0", year.getRequiredMinimumDistribution());
        money("1454073.92", year.getEndingInvestableAssets());
        money("45926.08", year.getTaxFundingWithdrawal());
        var debit = year.getIncomeSources().stream()
                .filter(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING).toList();
        assertEquals(1, debit.size());
        assertEquals(AccountType.CHECKING, debit.getFirst().account().orElseThrow().type());
        money("45926.08", debit.getFirst().grossAmount());
        assertTrue(year.stateLocalTaxesDisabled());
        assertEquals(residence, year.getStateTaxJurisdiction());
        assertTrue(year.stateTaxCalculation().isEmpty());
        money("0", year.getStateIncomeTax());
        assertEquals(FinancialCalculationMode.ADVANCED, plan.getFinancialCalculationMode());
        money("500000", plan.getAccountPortfolio().getAccounts().getFirst().getCurrentBalance());
    }

    @Test
    void federalOnlyNiitRetainsGenuineCalculatedZero() {
        var year = completed(IndependentTaxProjection.execute(annuityPlan(StateTaxJurisdiction.CA), FEDERAL_NIIT))
                .getFirstYear();
        var niit = year.getIncomeSources().stream().flatMap(s -> s.niit().stream()).toList();
        assertEquals(1, niit.size());
        money("0", niit.getFirst().tax());
        assertTrue(year.stateLocalTaxesDisabled());
    }

    @Test
    void detailedMichiganTaxesPensionWithoutInventingQualification() {
        var plan = pensionPlan(true);
        var strict = assertThrows(NiitUnsupportedInputException.class, () -> new ProjectionEngine().project(plan));
        assertTrue(strict.getMessage().contains("Generic pension"));
        var federalStrict = assertThrows(NiitUnsupportedInputException.class,
                () -> IndependentTaxProjection.execute(plan, FEDERAL_NIIT));
        assertTrue(federalStrict.getMessage().contains("Generic pension"));

        var year = completed(IndependentTaxProjection.execute(plan, MICHIGAN_NO_NIIT)).getFirstYear();
        money("12000", year.getAdjustedGrossIncome());
        money("0", year.getFederalIncomeTax());
        money("0", year.getAnnualMedicarePremium());
        money("0", year.getRequiredMinimumDistribution());
        money("0", year.getRothConversion());
        var state = year.stateTaxCalculation().orElseThrow().michiganDetails().orElseThrow();
        money("0", state.retirementDeduction());
        money("6100", state.taxableIncome());
        money("259.25", state.incomeTax());
        money("259.25", year.getTaxFundingWithdrawal());
        money("9740.75", year.getEndingAccountSnapshots().getFirst().getEndingBalance());
        assertTrue(year.getIncomeSources().stream().noneMatch(s -> s.niit().isPresent()));
        assertTrue(state.eligibilityDecisions().stream().anyMatch(d -> d.reason().equals("PENSION_SOURCE_QUALIFICATION_UNAVAILABLE")));
        money("12000", year.getIncomeSources().stream().filter(s -> s.kind() == IncomeSourceAttribution.Kind.PENSION)
                .findFirst().orElseThrow().modeledTaxableAmount().orElseThrow());
        var debit = year.getIncomeSources().stream()
                .filter(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING).findFirst().orElseThrow();
        assertEquals(AccountType.CHECKING, debit.account().orElseThrow().type());
        money("259.25", debit.grossAmount());
    }

    @Test
    void ordinaryIraDoesNotLendItsIndependentCapabilityToUnsupportedSources() {
        var plan = pensionPlan(true);
        plan.getAccountPortfolio().addAccount(new BrokerageAccount("Unknown basis", AccountOwnership.PRIMARY, amount("10000")));
        assertThrows(UnsupportedOperationException.class, () -> IndependentTaxProjection.execute(plan, MICHIGAN_NO_NIIT));
        assertThrows(NiitUnsupportedInputException.class, () -> IndependentTaxProjection.execute(plan, FEDERAL_NIIT));
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        assertThrows(UnsupportedOperationException.class, () -> IndependentTaxProjection.execute(plan, FEDERAL_NIIT));
    }

    @Test
    void mixedRolloverEstimatorPreservesTheUnreviewedFundingOrderRefusal() {
        var plan = com.daviddunn.retirementplanner.app.projection.BasicEstimatedLiveProjectionTest.plan();
        plan.getAccountPortfolio().addAccount(new RolloverIRA("Rollover", AccountOwnership.PRIMARY, amount("150000")));
        var rules = com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules.captureBundled();
        assertEquals(WithdrawalStrategyType.TAX_DEFERRED_FIRST,
                plan.getPlanningAssumptions().getWithdrawalAssumptions().getWithdrawalStrategyType());
        assertThrows(IllegalArgumentException.class, () -> ProjectionEngine.projectBasicEstimated(plan, rules));
    }

    @Test
    void retainedCashGrowthIsNotInventedAsInvestmentIncome() {
        var plan = pensionPlan(false);
        plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(ZERO);
        plan.setPlanningAssumptions(plan.getPlanningAssumptions().withEconomicAssumptions(
                new EconomicAssumptions(amount(".10"), ZERO, ZERO, ZERO, ZERO)));
        var projection = completed(IndependentTaxProjection.execute(plan, MICHIGAN_NO_NIIT));
        money("11740.75", projection.getFirstYear().getEndingRetainedNonQualifiedAssets());
        var second = projection.getYearAt(1);
        money("12000", second.getAdjustedGrossIncome());
        // The ordinary detailed path rounds $11,740.75 × 10% to cents, half up.
        money("1174.08", second.getRetainedNonQualifiedAssetGrowth());
        money("24655.58", second.getEndingRetainedNonQualifiedAssets());
        assertTrue(second.getIncomeSources().stream().noneMatch(s -> s.niit().isPresent()
                || s.kind() == IncomeSourceAttribution.Kind.INTEREST || s.kind() == IncomeSourceAttribution.Kind.CAPITAL_GAIN));
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        var legacySecond = new ProjectionEngine().project(plan).getYearAt(1);
        assertEquals(0, legacySecond.getEndingRetainedNonQualifiedAssets()
                .compareTo(second.getEndingRetainedNonQualifiedAssets()));

        var strictPlan = annuityPlan(StateTaxJurisdiction.CA);
        strictPlan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(ZERO);
        strictPlan.setPlanningAssumptions(strictPlan.getPlanningAssumptions().withEconomicAssumptions(
                new EconomicAssumptions(amount(".10"), ZERO, ZERO, ZERO, ZERO)));
        var refusal = assertThrows(NiitUnsupportedInputException.class,
                () -> IndependentTaxProjection.execute(strictPlan, FEDERAL_NIIT));
        assertTrue(refusal.getMessage().contains("retained-asset growth"));
    }

    @Test
    void originalStateAndOrdinaryAnnuityValidationStillRefuse() {
        var plan = annuityPlan(StateTaxJurisdiction.MI);
        var unsupported = assertThrows(NiitUnsupportedInputException.class,
                () -> IndependentTaxProjection.execute(plan, MICHIGAN_NO_NIIT));
        assertTrue(unsupported.getMessage().contains("not implemented for Michigan"));
        var assumptions = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(assumptions.getEconomicAssumptions(),
                assumptions.getTaxAssumptions(), assumptions.getWithdrawalAssumptions(),
                assumptions.getDeathScenarioAssumptions(), 1, LocalDate.of(2031, 1, 1),
                assumptions.getStateTaxAssumptions()));
        var basis = assertThrows(NiitUnsupportedInputException.class,
                () -> IndependentTaxProjection.execute(plan, FEDERAL_NIIT));
        assertTrue(basis.getMessage().contains("remaining annuity investment"));
        var basisWithNiitOff = assertThrows(NiitUnsupportedInputException.class,
                () -> NonqualifiedAnnuityAdmission.requireSupported(plan, false, false));
        assertEquals(basis.getMessage(), basisWithNiitOff.getMessage());
    }

    @Test
    void fundingShortageAndUnsupportedProfilesDoNotProduceACompletedResult() {
        var plan = pensionPlan(true);
        plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(ZERO);
        assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class,
                IndependentTaxProjection.execute(plan, MICHIGAN_NO_NIIT).outcome());
        plan.getAccountPortfolio().addAccount(new SepIRA("Unsupported SEP", AccountOwnership.PRIMARY, amount("10000")));
        for (var options : List.of(MICHIGAN_NO_NIIT, FEDERAL_NIIT)) {
            assertThrows(IllegalArgumentException.class, () -> IndependentTaxProjection.execute(plan, options));
        }

        assertThrows(NullPointerException.class, () -> IndependentTaxProjection.execute(plan, null));
        assertThrows(UnsupportedOperationException.class, () -> IndependentTaxProjection.execute(plan,
                new TaxCalculationOptions(StateIncomeTaxMode.ESTIMATOR, NiitCalculationMode.ON)));
        for (var state : List.of(StateTaxJurisdiction.CA, StateTaxJurisdiction.AR)) {
            plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                    .withStateTaxAssumptions(StateTaxAssumptions.simplified(state)));
            assertThrows(UnsupportedOperationException.class,
                    () -> IndependentTaxProjection.execute(plan, MICHIGAN_NO_NIIT));
        }
    }

    private static RetirementPlan annuityPlan(StateTaxJurisdiction residence) {
        var plan = NonqualifiedAnnuityFinancialTest.fixture(true);
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                .withStateTaxAssumptions(StateTaxAssumptions.simplified(residence)));
        return plan;
    }

    public static RetirementPlan pensionPlan(boolean spendPension) {
        var date = LocalDate.of(2026, 1, 1);
        var owner = new Person("Synthetic", "Owner", LocalDate.of(1976, 1, 1));
        owner.addIncomeSource(new Pension("Generic pension", AccountOwnership.PRIMARY, date, null,
                amount("1000"), ZERO, ZERO));
        var household = new Household(owner);
        if (spendPension) household.addExpense(new Expense("Ordinary spending", amount("12000")));
        var plan = new RetirementPlan(household,
                new AccountPortfolio(List.of(new CheckingAccount("Cash", AccountOwnership.PRIMARY, amount("10000")))),
                new PlanningAssumptions(new EconomicAssumptions(ZERO, ZERO, ZERO, ZERO, ZERO),
                        new TaxAssumptions(ZERO, ZERO, ZERO, ZERO, FilingStatus.SINGLE, amount(".25")),
                        new WithdrawalAssumptions(WithdrawalStrategyType.TAXABLE_FIRST),
                        null, 2, date, StateTaxAssumptions.simplified(StateTaxJurisdiction.MI)));
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        return plan;
    }

    private static Projection completed(IndependentTaxProjection.Result result) {
        return assertInstanceOf(ProjectionExecutionResult.Completed.class, result.outcome()).projection();
    }

    private static BigDecimal amount(String text) {
        return new BigDecimal(text);
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, amount(expected).compareTo(actual), actual::toPlainString);
    }
}
