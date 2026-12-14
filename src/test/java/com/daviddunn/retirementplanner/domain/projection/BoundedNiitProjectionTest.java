package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.AccountFactory;
import com.daviddunn.retirementplanner.domain.financial.AccountPortfolio;
import com.daviddunn.retirementplanner.domain.financial.Expense;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.financial.TraditionalIRA;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.tax.NiitUnsupportedInputException;
import com.daviddunn.retirementplanner.domain.tax.TaxFundingCalculator;
import com.daviddunn.retirementplanner.domain.tax.state.ProductionStateTaxService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

public class BoundedNiitProjectionTest {
    private static final LocalDate OPENING = LocalDate.of(2026, 1, 1);

    @ParameterizedTest
    @ValueSource(strings = {".05", "0", "-.05"})
    void brokerageEconomicReturnAndCashProductsLeaveRecognizedIncomeUnchanged(String rate) {
        var products = Arrays.stream(AccountType.values()).filter(type -> type == AccountType.BROKERAGE
                || type.getTaxTreatment() == TaxTreatment.CASH).toList();
        assertEquals(7, products.size());
        for (var type : products) {
            var plan = fixture(type, rate, "0", false);
            if (type != AccountType.BROKERAGE && number(rate).signum() == 0) {
                // Add a small Brokerage position so the otherwise strictly admissible cash-only case uses the new authority.
                plan.getAccountPortfolio().addAccount(AccountFactory.create(AccountType.BROKERAGE,
                        "Companion Brokerage", AccountOwnership.PRIMARY, number("100")));
            }
            var row = run(plan).getYearAt(0);
            var ownGrowth = number("100000").multiply(number(rate));
            money(ownGrowth, row.getInvestmentGrowth());
            money(number("100000").add(ownGrowth), row.getEndingAccountSnapshots().getFirst().getEndingBalance());
            money("0", row.getAdjustedGrossIncome());
            money("0", row.getFederalIncomeTax());
            var niit = niit(row);
            money("0", niit.tax());
            money("0", niit.taxableInterest());
            assertEquals(type != AccountType.BROKERAGE && ownGrowth.signum() != 0, niit.boundedExclusions().cashGrowth());
            assertEquals(type == AccountType.BROKERAGE || ownGrowth.signum() == 0, niit.boundedExclusions().brokerage());
        }
    }

    @Test
    void brokerageFundsSpendingAndTaxesWithUnknownGain() {
        var spending = run(fixture(AccountType.BROKERAGE, "0", "12000", false)).getYearAt(0);
        money("88000", spending.getEndingInvestableAssets());
        assertBrokerageDebit(spending, IncomeSourceAttribution.Purpose.CASH_FLOW, "12000");
        money("0", spending.getAdjustedGrossIncome());
        money("0", niit(spending).tax());

        var funding = run(fixture(AccountType.BROKERAGE, "0", "0", true)).getYearAt(0);
        money("60000", funding.getAdjustedGrossIncome());
        money("43900", funding.getFederalTaxableIncome());
        // Single 2026: .10 × 12,400 + .12 × (43,900 − 12,400).
        money("5020", funding.getFederalIncomeTax());
        money("5020", funding.getTaxFundingWithdrawal());
        assertBrokerageDebit(funding, IncomeSourceAttribution.Purpose.TAX_FUNDING, "5020");
        money("594980", funding.getEndingInvestableAssets());
        money("94980", funding.getEndingAccountSnapshots().getFirst().getEndingBalance());
    }

    @Test
    void positiveNiitUsesExistingAnnuityAndIsFundedFromBrokerage() {
        var plan = positiveNiitFixture();
        var row = run(plan).getYearAt(0);
        money("300000", row.getAdjustedGrossIncome());
        money("5760", niit(row).taxableAnnuities());
        money("250000", niit(row).threshold());
        money("218.88", niit(row).tax());
        money("49686.88", row.getFederalIncomeTax());
        money("49686.88", row.getTaxFundingWithdrawal());
        assertBrokerageDebit(row, IncomeSourceAttribution.Purpose.CASH_FLOW, "16239.20");
        assertBrokerageDebit(row, IncomeSourceAttribution.Purpose.TAX_FUNDING, "49686.88");
        money("39073.92", row.getEndingAccountSnapshots().stream()
                .filter(account -> account.getAccount().getType() == AccountType.BROKERAGE).findFirst().orElseThrow().getEndingBalance());
    }

    @Test
    void bracketFillAndFinalSettlementAgreeAndInsufficientFundsRemainExplicit() {
        var plan = fixture(AccountType.BROKERAGE, "0", "0", true);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2026, BigDecimal.ZERO, RothConversionStopRule.NEVER,
                RothConversionStrategy.FILL_12_PERCENT_BRACKET, RothConversionFrequency.ONE_TIME));
        var year = run(plan).getFirstYear();
        money("66500", year.getRothConversion());
        money("50400", year.getFederalTaxableIncome());
        money("5800", year.getFederalIncomeTax());
        assertBrokerageDebit(year, IncomeSourceAttribution.Purpose.TAX_FUNDING, "5800");
        money("594200", year.getEndingInvestableAssets());

        var insufficient = fixture(AccountType.BROKERAGE, "0", "150000", false);
        var failure = assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class, frozen(insufficient).execute());
        assertTrue(failure.completedYears().isEmpty());
        money("50000", failure.fundingFailure().shortfallAmount());
    }

    @ParameterizedTest
    @ValueSource(strings = {".05", "-.05"})
    void retainedReturnIsCreditedOnceAndCashPrincipalStaysNontaxable(String rate) {
        var plan = NonqualifiedAnnuityFinancialTest.fixture(true);
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        configure(plan, rate, 3, StateTaxJurisdiction.FL);
        var spendingDate = LocalDate.of(2032, 1, 1);
        plan.getHousehold().addExpense(new Expense("Spend retained surplus", number("15000"),
                com.daviddunn.retirementplanner.domain.financial.GrowthCategory.GENERAL, spendingDate, spendingDate,
                com.daviddunn.retirementplanner.domain.financial.ExpenseType.ONE_TIME));
        var projection = run(plan);
        var first = projection.getYearAt(0);
        money("9530.40", first.getEndingRetainedNonQualifiedAssets());
        var second = projection.getYearAt(1);
        money(number("9530.40").multiply(number(rate)), second.getRetainedNonQualifiedAssetGrowth());
        money(second.getBeginningRetainedNonQualifiedAssets().add(second.getRetainedNonQualifiedAssetGrowth())
                .add(second.getRetainedHouseholdSurplus()), second.getEndingRetainedNonQualifiedAssets());
        money("0", niit(second).taxableInterest());
        assertTrue(niit(second).boundedExclusions().retainedSurplusGrowth());
        var third = projection.getYearAt(2);
        var spending = third.getHouseholdCashSettlement().spendingWithdrawal();
        assertTrue(spending.signum() > 0);
        money(third.getBeginningRetainedNonQualifiedAssets().add(third.getRetainedNonQualifiedAssetGrowth())
                .subtract(spending), third.getEndingRetainedNonQualifiedAssets());
        money("0", niit(third).tax());

        var cash = run(fixture(AccountType.CHECKING, rate, "12000", false)).getYearAt(0);
        var debit = cash.getIncomeSources().stream().filter(source -> source.grossAmount().signum() > 0
                && source.purpose() == IncomeSourceAttribution.Purpose.CASH_FLOW).findFirst().orElseThrow();
        money("12000", debit.grossAmount());
        money("0", debit.modeledTaxableAmount().orElseThrow());
        money("0", cash.getAdjustedGrossIncome());
    }

    @Test
    void priorStrictPathsStillRefuseAndNoStateCollaboratorRuns() {
        var funding = new TaxFundingCalculator(new ProductionStateTaxService(
                Arrays.stream(StateTaxJurisdiction.values())
                        .filter(state -> state.productionAdmitted() && state != StateTaxJurisdiction.AR)
                        .collect(Collectors.toMap(state -> state, state -> request -> {
                            throw new AssertionError("State adapter called: " + state);
                        }))));
        var engine = new ProjectionEngine(funding);
        var plan = fixture(AccountType.BROKERAGE, "0", "0", true);
        assertThrows(NiitUnsupportedInputException.class, () -> engine.projectFederalOnly(plan));
        var cash = fixture(AccountType.CHECKING, ".05", "0", false);
        assertThrows(NiitUnsupportedInputException.class, () -> engine.projectFederalOnly(cash));
        for (var state : StateTaxJurisdiction.values()) {
            configure(plan, "0", 1, state);
            var frozen = frozen(plan);
            var done = assertInstanceOf(ProjectionExecutionResult.Completed.class, ProjectionEngine.projectFrozenAdvancedBoundedNiit(
                    frozen.plan(), frozen.governmentRules().rules(), frozen.niitRules(), frozen.beneficiaryRules(), funding));
            var year = done.projection().getYearAt(0);
            assertTrue(year.stateLocalTaxesDisabled(), state.name());
            money("0", year.getStateIncomeTax());
            money("5020", year.getFederalIncomeTax());
            assertBrokerageDebit(year, IncomeSourceAttribution.Purpose.TAX_FUNDING, "5020");
        }
    }

    @Test
    void brokerageSpendingPreservesOriginalOccurrenceAndEffectiveSurvivor() {
        var household = new Household(new Person("Synthetic", "Primary", LocalDate.of(1970, 6, 1)),
                new Person("Synthetic", "Spouse", LocalDate.of(1972, 6, 1)));
        household.addExpense(new Expense("Synthetic spending", number("12000")));
        var assumptions = SpousalIraRmdExecutionTest.fixture(DeathScenario.PRIMARY_DIES, 2033, "0", "0", false)
                .getPlanningAssumptions().withStateTaxAssumptions(StateTaxAssumptions.simplified(StateTaxJurisdiction.FL));
        var plan = new RetirementPlan(household, new AccountPortfolio(List.of(AccountFactory.create(AccountType.BROKERAGE,
                "Original Brokerage", AccountOwnership.PRIMARY, number("100000")))), assumptions);
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        configure(plan, "0", 1, StateTaxJurisdiction.FL);
        var row = run(plan).getFirstYear();
        var debit = row.getIncomeSources().stream().filter(source -> source.purpose() == IncomeSourceAttribution.Purpose.CASH_FLOW
                && source.account().filter(reference -> reference.type() == AccountType.BROKERAGE).isPresent()).findFirst().orElseThrow();
        assertEquals(AccountOwnership.PRIMARY, debit.account().orElseThrow().owner());
        assertEquals(AccountOwnership.SPOUSE, debit.owner().orElseThrow());
        assertEquals(AccountOwnership.SPOUSE, debit.taxableSuccession().orElseThrow().survivor());
        assertTrue(debit.modeledTaxableAmount().isEmpty());
        money("12000", debit.grossAmount());
        money("88000", row.getEndingInvestableAssets());
    }

    public static RetirementPlan fixture(AccountType type, String rate, String spending, boolean conversion) {
        var household = new Household(new Person("Synthetic", "Owner", LocalDate.of(1970, 1, 1)));
        if (number(spending).signum() != 0) household.addExpense(new Expense("Synthetic spending", number(spending)));
        var portfolio = new AccountPortfolio(List.of(AccountFactory.create(type, "Synthetic " + type,
                AccountOwnership.PRIMARY, number("100000"))));
        if (conversion) {
            portfolio.addAccount(new TraditionalIRA("Synthetic IRA", AccountOwnership.PRIMARY, number("500000")));
            portfolio.addAccount(new RothIRA("Synthetic Roth", AccountOwnership.PRIMARY, BigDecimal.ZERO));
        }
        var plan = new RetirementPlan(household, portfolio, new PlanningAssumptions(
                new EconomicAssumptions(number(rate), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO),
                new TaxAssumptions(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, FilingStatus.SINGLE, BigDecimal.ZERO),
                new WithdrawalAssumptions(WithdrawalStrategyType.TAXABLE_FIRST), 1, OPENING)
                .withStateTaxAssumptions(StateTaxAssumptions.simplified(StateTaxJurisdiction.FL)));
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        if (conversion) plan.setRothConversionRequest(new RothConversionRequest(true, 2026, number("60000"),
                RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME));
        return plan;
    }

    public static RetirementPlan positiveNiitFixture() {
        var plan = NonqualifiedAnnuityFinancialTest.fixture(true);
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        configure(plan, ".05", 1, StateTaxJurisdiction.FL);
        plan.getAccountPortfolio().removeAccount(plan.getAccountPortfolio().getAccounts().getFirst());
        plan.getAccountPortfolio().addAccount(AccountFactory.create(AccountType.BROKERAGE, "Synthetic Brokerage",
                AccountOwnership.PRIMARY, number("100000")));
        plan.getHousehold().addExpense(new Expense("Synthetic spending", number("20000")));
        plan.setRothConversionRequest(new RothConversionRequest(true, 2030, number("294240"),
                RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME));
        return plan;
    }

    static void configure(RetirementPlan plan, String rate, int years, StateTaxJurisdiction state) {
        var old = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(
                new EconomicAssumptions(number(rate), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO),
                old.getTaxAssumptions(), old.getWithdrawalAssumptions(), old.getDeathScenarioAssumptions(),
                years, old.getProjectionStartDate(), StateTaxAssumptions.simplified(state)));
    }

    private static void assertBrokerageDebit(ProjectionYear year, IncomeSourceAttribution.Purpose purpose, String expected) {
        var debits = year.getIncomeSources().stream().filter(source -> source.purpose() == purpose && source.account()
                .filter(account -> account.type() == AccountType.BROKERAGE).isPresent()).toList();
        assertEquals(1, debits.size());
        var debit = debits.getFirst();
        money(expected, debit.grossAmount());
        assertTrue(debit.modeledTaxableAmount().isEmpty());
        assertEquals(AccountOwnership.PRIMARY, debit.owner().orElseThrow());
    }

    private static CompleteProjectionSnapshot.FrozenAdvancedIraInputs frozen(RetirementPlan plan) {
        return CompleteProjectionSnapshot.freezeAdvancedBoundedNiit(CompleteProjectionSnapshot.freeze(plan));
    }

    private static Projection run(RetirementPlan plan) {
        return assertInstanceOf(ProjectionExecutionResult.Completed.class, frozen(plan).execute()).projection();
    }

    public static com.daviddunn.retirementplanner.domain.tax.NetInvestmentIncomeTaxCalculation niit(ProjectionYear row) {
        return row.getIncomeSources().stream().flatMap(source -> source.niit().stream()).findFirst().orElseThrow();
    }

    private static BigDecimal number(String value) { return new BigDecimal(value); }
    private static void money(String expected, BigDecimal actual) { money(number(expected), actual); }
    private static void money(BigDecimal expected, BigDecimal actual) {
        assertTrue(expected.subtract(actual).abs().compareTo(number(".01")) <= 0,
                () -> "Expected " + expected + " but was " + actual);
    }
}
