package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.Expense;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Path;

import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

class RothTargetRepairTest {
    @TempDir Path folder;

    private RetirementPlan plan(int configuration, String goal, boolean scheduled) throws Exception {
        var plan = EstimatorRothTest.benefitTarget(folder, goal);
        var mode = configuration <= 2 ? StateIncomeTaxMode.OFF
                : configuration <= 4 ? StateIncomeTaxMode.ESTIMATOR : StateIncomeTaxMode.FIFTY_STATES;
        var niit = configuration % 2 == 0 ? NiitCalculationMode.ON : NiitCalculationMode.OFF;
        plan.setIndependentTaxPolicy(new IndependentPlanTaxPolicy(1, new TaxCalculationOptions(mode, niit)));
        if (!scheduled) {
            plan.setRothConversionRequest(new RothConversionRequest(true, 2028, ZERO, RothConversionStopRule.NEVER,
                    RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET, RothConversionFrequency.ONE_TIME,
                    new BigDecimal(goal)));
        }
        return plan;
    }

    private static ProjectionYear execute(RetirementPlan plan) {
        var options = plan.getIndependentTaxPolicy().options();
        var inputs = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(
                CompleteProjectionSnapshot.freeze(plan), BasicEstimatedGovernmentRules.captureBundled(),
                options.niitMode() == NiitCalculationMode.ON ? FrozenNiitRules.captureBundled() : null,
                options.stateMode() == StateIncomeTaxMode.ESTIMATOR ? plan.getBasicStateTaxEstimatorAssumptions() : null);
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute());
        assertEquals(1, result.completedYears().size());
        return result.completedYears().getFirst();
    }

    private static void within(BigDecimal expected, BigDecimal actual, String tolerance) {
        assertTrue(expected.subtract(actual).abs().compareTo(new BigDecimal(tolerance)) <= 0,
                () -> "Expected " + expected + " within " + tolerance + ", got " + actual);
    }

    private static void exact(String expected, BigDecimal actual) {
        within(new BigDecimal(expected), actual, "0");
    }

    private static ProjectionYear fixed(RetirementPlan plan, BigDecimal amount) {
        var request = plan.getRothConversionRequest();
        plan.setRothConversionRequest(new RothConversionRequest(true, 2028, amount, request.getStopRule(),
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null, request.getScheduling()));
        return execute(plan);
    }

    @ParameterizedTest
    @CsvSource({
            "1,false,13400", "1,true,13400", "2,false,13400", "2,true,13400",
            "3,false,13400", "3,true,13400", "4,false,13400", "4,true,13400", "5,false,13400", "6,false,13400",
            "1,false,18000", "1,true,18000", "2,false,18000", "2,true,18000",
            "3,false,18000", "3,true,18000", "4,false,18000", "4,true,18000", "5,false,18000", "6,false,18000"
    })
    void fundedTarget(int configuration, boolean scheduled, String goal) throws Exception {
        var plan = plan(configuration, goal, scheduled);
        var year = execute(plan);
        assertEquals(2028, year.getCalendarYear());
        exact("18000", year.getGuaranteedIncome());
        exact("16000", year.getPortfolioWithdrawal().subtract(year.getTaxFundingWithdrawal()));
        exact("0", year.getRequiredMinimumDistribution());
        exact("2434.80", year.getAnnualMedicarePremium());
        exact("16100", year.getFederalStandardDeduction());
        var receipts = year.getIncomeSources().stream().flatMap(s -> s.niit().stream()).toList();
        assertEquals(configuration % 2 == 0 ? 1 : 0, receipts.size());
        receipts.forEach(receipt -> exact("0", receipt.tax()));

        boolean estimator = configuration == 3 || configuration == 4;
        boolean first = goal.equals("13400");
        var conversion = year.getRothConversion();
        var target = new BigDecimal(goal);
        var state = estimator ? new BigDecimal(first ? "1253.75" : "1449.25") : ZERO;
        var federal = new BigDecimal(first ? "1360" : "1912");
        var expected = new BigDecimal(first ? "7640" : "9574.486486").subtract(state);
        within(expected, conversion, "0.01");
        within(target, year.getFederalTaxableIncome(), "0.01");
        within(federal, year.getFederalIncomeTax(), "0.002");
        within(state, year.getStateIncomeTax(), "0");
        within(federal.add(state), year.getTaxFundingWithdrawal(), "0.01");
        if (estimator) {
            within(new BigDecimal(first ? "6386.244608" : "8125.233639"), conversion, "0.000001");
        }
        var x = conversion.add(year.getPortfolioWithdrawal());
        var taxableBenefits = x.min(new BigDecimal("25000")).subtract(new BigDecimal("16000"))
                .multiply(new BigDecimal("0.50"))
                .add(x.subtract(new BigDecimal("25000")).max(ZERO).multiply(new BigDecimal("0.85")))
                .min(new BigDecimal("15300"));
        within(taxableBenefits, year.getTaxableSocialSecurity(), "0");
        within(x.add(taxableBenefits), year.getModifiedAdjustedGrossIncome(), "0");
        var transfers = year.getIncomeSources().stream()
                .filter(s -> s.kind() == IncomeSourceAttribution.Kind.ROTH_CONVERSION).toList();
        assertEquals(1, transfers.size());
        var transfer = transfers.getFirst();
        assertEquals(AccountOwnership.PRIMARY, transfer.account().orElseThrow().owner());
        assertEquals(AccountOwnership.PRIMARY, transfer.destination().orElseThrow().owner());
        assertEquals(AccountType.TRADITIONAL_IRA, transfer.account().orElseThrow().type());
        assertEquals(AccountType.ROTH_IRA, transfer.destination().orElseThrow().type());
        within(conversion, transfer.grossAmount(), "0");
        var accounts = year.getEndingAccountSnapshots();
        within(new BigDecimal("500000").subtract(x), accounts.getFirst().getEndingBalance(), "0");
        within(conversion, accounts.getLast().getEndingBalance(), "0");
        within(year.getTaxFundingWithdrawal().subtract(year.getTotalIncomeTax()).max(ZERO),
                year.getEndingRetainedNonQualifiedAssets(), "0");
        within(new BigDecimal("484000").subtract(year.getTotalIncomeTax()), year.getEndingInvestableAssets(), "0.01");

        var replay = fixed(plan, conversion);
        assertEquals(year.getFederalTaxableIncome(), replay.getFederalTaxableIncome());
        assertEquals(year.getTaxFundingWithdrawal(), replay.getTaxFundingWithdrawal());
        assertEquals(sourceValues(year), sourceValues(replay));
        assertEquals(year.getFederalIncomeTax(), replay.getFederalIncomeTax());
        assertEquals(year.getStateIncomeTax(), replay.getStateIncomeTax());
        assertEquals(year.getAnnualMedicarePremium(), replay.getAnnualMedicarePremium());
        assertEquals(year.getEndingInvestableAssets(), replay.getEndingInvestableAssets());
    }

    // Separate frozen executions create distinct Account identities.
    private static java.util.List<?> sourceValues(ProjectionYear year) {
        return year.getIncomeSources().stream().map(source -> java.util.List.of(
                source.kind(), source.purpose(), source.owner(), source.description(),
                source.account().map(IncomeSourceAttribution.AccountReference::type),
                source.destination().map(IncomeSourceAttribution.AccountReference::type),
                source.grossAmount(), source.modeledTaxableAmount(), source.niit())).toList();
    }

    @Test
    void spendingCanExhaustOrLimitAvailableTransfers() throws Exception {
        var plan = plan(2, "18000", false);
        var accounts = plan.getAccountPortfolio().getAccounts();
        accounts.getFirst().setCurrentBalance(new BigDecimal("16000"));
        exact("0", execute(plan).getRothConversion());
        accounts.getFirst().setCurrentBalance(new BigDecimal("21000"));
        var limited = execute(plan);
        exact("5000", limited.getRothConversion());
        exact("0", limited.getEndingAccountSnapshots().getFirst().getEndingBalance());
        within(new BigDecimal("5000").subtract(limited.getTaxFundingWithdrawal()),
                limited.getEndingAccountSnapshots().getLast().getEndingBalance(), "0");
        plan.getAccountPortfolio().removeAccount(accounts.getLast());
        exact("0", execute(plan).getRothConversion());
    }

    @ParameterizedTest
    @ValueSource(ints = {5, 6})
    void detailedSchedulingStillRefused(int configuration) throws Exception {
        var plan = plan(configuration, "13400", true);
        assertThrows(RothConversionRequest.SchedulingUnavailable.class, () -> execute(plan));
    }

    @ParameterizedTest
    @CsvSource({"7640,13399.997943", "9574.48,17999.979943", "9574.49,18000.003722",
            "9574.488,17999.998966", "13400,27096.656482", "18000,37445.454122"})
    void independentFixedPrices(String amount, String taxable) throws Exception {
        var year = fixed(plan(6, "13400", false), new BigDecimal(amount));
        exact(amount, year.getRothConversion());
        within(new BigDecimal(taxable), year.getFederalTaxableIncome(), "0.000001");
    }

    @Test
    void fundedIncomeEqualToOrAboveGoal() throws Exception {
        var plan = plan(6, "1000", false);
        plan.getHousehold().addExpense(new Expense("Additional spending", new BigDecimal("6000")));
        var year = execute(plan);
        assertTrue(year.getFederalTaxableIncome().compareTo(new BigDecimal("1000")) > 0);
        exact("0", year.getRothConversion());
        plan.setRothConversionRequest(new RothConversionRequest(true, 2028, ZERO, RothConversionStopRule.NEVER,
                RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET, RothConversionFrequency.ONE_TIME,
                year.getFederalTaxableIncome()));
        exact("0", execute(plan).getRothConversion());
    }
}
