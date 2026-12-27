package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.financial.AccountFactory;
import com.daviddunn.retirementplanner.domain.financial.Expense;
import com.daviddunn.retirementplanner.domain.financial.ExpenseType;
import com.daviddunn.retirementplanner.domain.financial.GrowthCategory;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.BasicEstimatedTaxFundingCover;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static com.daviddunn.retirementplanner.domain.model.AccountOwnership.*;
import static com.daviddunn.retirementplanner.domain.model.AccountType.*;
import static com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.*;
import static com.daviddunn.retirementplanner.domain.roth.RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR;
import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

public class EstimatorRothTest {
    @TempDir Path folder;
    private final BasicEstimatedGovernmentRules rules = BasicEstimatedGovernmentRules.captureBundled();

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), expected + " vs " + actual);
    }

    private static RothConversionRequest fixed(int first, int last, String amount, RothRmdSchedulingPolicy policy) {
        return new RothConversionRequest(true, first, new BigDecimal(amount), null, FIXED_AMOUNT,
                first == last ? RothConversionFrequency.ONE_TIME : RothConversionFrequency.ANNUAL, null,
                new RothConversionRequest.Scheduling(1, last, policy));
    }

    private static List<IncomeSourceAttribution> transfers(ProjectionYear year) {
        return year.getIncomeSources().stream()
                .filter(s -> s.kind() == IncomeSourceAttribution.Kind.ROTH_CONVERSION).toList();
    }

    private List<ProjectionYear> project(RetirementPlan plan) {
        var accounts = plan.getAccountPortfolio().getAccounts();
        var opening = accounts.stream().map(a -> a.getCurrentBalance()).toList();
        var result = ProjectionEngine.projectIndependentEstimated(plan, rules);
        assertEquals(ProjectionExecutionResult.Status.COMPLETED, result.status());
        assertEquals(opening, accounts.stream().map(a -> a.getCurrentBalance()).toList());
        for (var year : result.completedYears()) {
            var estimate = year.basicEstimatedStateTax().orElseThrow().estimate();
            money(year.getRothConversion().toPlainString(), estimate.federalIncome().rothConversions());
            money(year.getRothConversion().multiply(estimate.assumptions().rothConversionInclusion())
                    .movePointLeft(2).toPlainString(), estimate.includedRothConversions());
            money(year.getRothConversion().toPlainString(), transfers(year).stream()
                    .map(s -> s.modeledTaxableAmount().orElseThrow()).reduce(ZERO, BigDecimal::add));
            for (var transfer : transfers(year)) {
                assertEquals(transfer.owner().orElseThrow(), transfer.account().orElseThrow().owner());
                assertEquals(transfer.owner().orElseThrow(), transfer.destination().orElseThrow().owner());
                assertEquals(ROTH_IRA, transfer.destination().orElseThrow().type());
                money(transfer.grossAmount().toPlainString(), transfer.modeledTaxableAmount().orElseThrow());
            }
            money(year.getBeginningInvestableAssets().add(year.getInvestmentGrowth()).add(year.getGuaranteedIncome())
                    .subtract(year.getHouseholdCashSettlement().ordinaryExpenses()).subtract(year.getAnnualMedicarePremium())
                    .subtract(year.getTotalIncomeTax()).toPlainString(), year.getEndingInvestableAssets());
            money(year.getTaxableSocialSecurity().toPlainString(), estimate.federalIncome().socialSecurity());
            money(year.getAdjustedGrossIncome().toPlainString(), estimate.federalIncome().federalAgi());
        }
        return result.completedYears();
    }

    @ParameterizedTest
    @EnumSource(RothRmdSchedulingPolicy.class)
    void originalAccountsPayMinimaBeforeCutoffAndExhaustion(RothRmdSchedulingPolicy policy) throws Exception {
        var plan = EstimatorAccountsTest.opening(folder);
        var request = fixed(2026, 2026, "1500000", policy);
        var service = new RothConversionDestinationService();
        assertTrue(RothConversionConfiguration.scheduling(plan, false).supported());
        assertEquals(List.of(PRIMARY, SPOUSE), service.ownersRequiringDestination(plan, request));
        assertEquals(8, plan.getAccountPortfolio().getAccounts().size());
        assertEquals(List.of(PRIMARY, SPOUSE), service.apply(plan, request).createdOwners());
        var years = project(plan);
        var year = years.getFirst();
        money("20000", year.getRmdDistributedBeforeProjection());
        money("40000", year.getRmdDistributedInProjection());
        money("0", years.getLast().getRothConversion());
        if (policy == CONTINUE_THROUGH_END_YEAR) {
            money("1382000", year.getRothConversion());
            money("118000", year.getRothConversionShortfall());
            assertEquals(List.of(SEP_IRA, ROLLOVER_IRA, TRADITIONAL_401K, TRADITIONAL_GOVERNMENTAL_457B,
                    SIMPLE_IRA, TRADITIONAL_403B), transfers(year).stream().map(s -> s.account().orElseThrow().type()).toList());
            assertTrue(year.getTaxFundingWithdrawal().compareTo(new BigDecimal("100000")) > 0);
            assertTrue(year.getIncomeSources().stream().anyMatch(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING
                    && s.account().orElseThrow().type() == BROKERAGE && s.modeledTaxableAmount().isEmpty()));
        } else {
            money("0", year.getRequestedRothConversion());
            assertTrue(transfers(year).isEmpty());
        }
    }

    @Test
    void noCrossOwnerOrDesignatedDestinationAndNoSurvivorSourceOptIn() throws Exception {
        var plan = EstimatorAccountsTest.opening(folder);
        plan.getAccountPortfolio().addAccount(AccountFactory.create(ROTH_IRA, "Only spouse", SPOUSE, ZERO));
        var request = fixed(2026, 2027, "500000", CONTINUE_THROUGH_END_YEAR);
        plan.setRothConversionRequest(request);
        var years = project(plan);
        money("0", years.getFirst().getPrimaryRothConversion());
        money("458000", years.getFirst().getSpouseRothConversion());
        money("42000", years.getFirst().getRothConversionShortfall());
        money("0", years.getLast().getRothConversion());
        var optIn = new RothConversionRequest(true, 2026, BigDecimal.ONE, null, FIXED_AMOUNT,
                RothConversionFrequency.ANNUAL, null, request.getScheduling(),
                RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA);
        assertThrows(IllegalArgumentException.class, () -> RothConversionConfiguration.validateTransition(plan, optIn));
        plan.setRothConversionRequest(optIn);
        assertThrows(SurvivorIraConversionSources.Unavailable.class, () -> project(plan));
    }

    public static RetirementPlan openingConversion(Path folder) throws IOException {
        var plan = EstimatorAccountsTest.opening(folder);
        new RothConversionDestinationService().apply(plan, fixed(2026, 2026, "1500000", CONTINUE_THROUGH_END_YEAR));
        return plan;
    }

    public static RetirementPlan survivor(Path folder, String death) throws IOException {
        var plan = EstimatorConditionalTest.combined(folder, death);
        new RothConversionDestinationService().apply(plan, fixed(2029, 2030, "30000", CONTINUE_THROUGH_END_YEAR));
        return plan;
    }

    @ParameterizedTest
    @ValueSource(strings = {"Primary", "Spouse"})
    void survivorConvertsOnlyOwnOriginalIraAndRepricesBenefits(String death) throws Exception {
        var plan = survivor(folder, death);
        var years = project(plan);
        money("0", years.getFirst().getRothConversion());
        for (var year : years.subList(1, 3)) {
            money("30000", year.getRothConversion());
            assertEquals(death.equals("Primary") ? SPOUSE : PRIMARY, transfers(year).getFirst().owner().orElseThrow());
            money("15300", year.getTaxableSocialSecurity());
        }
        assertTrue(years.getLast().getTaxFundingWithdrawal().signum() > 0);
    }

    private static void target(RetirementPlan plan, RothConversionStrategy strategy, String target, int first, int end) {
        var request = new RothConversionRequest(true, first, ZERO, null, strategy,
                first == end ? RothConversionFrequency.ONE_TIME : RothConversionFrequency.ANNUAL,
                strategy == CUSTOM_TAXABLE_INCOME_TARGET ? new BigDecimal(target) : null,
                new RothConversionRequest.Scheduling(1, end, CONTINUE_THROUGH_END_YEAR));
        new RothConversionDestinationService().apply(plan, request);
    }

    private static void atTarget(String target, ProjectionYear year) {
        assertTrue(year.getRothConversion().signum() > 0);
        assertTrue(year.getFederalTaxableIncome().subtract(new BigDecimal(target)).abs()
                .compareTo(new BigDecimal("0.01")) <= 0, () -> "Target " + target + " vs " + year.getFederalTaxableIncome());
    }

    private void checkAdjacentTransfers(RetirementPlan plan, String target, ProjectionYear fill) {
        var amount = fill.getRothConversion();
        int year = fill.getCalendarYear();
        for (var step : List.of("-0.01", "0", "0.01")) {
            var transfer = amount.add(new BigDecimal(step));
            plan.setRothConversionRequest(fixed(year, year, transfer.toPlainString(), CONTINUE_THROUGH_END_YEAR));
            var priced = project(plan).getFirst();
            int direction = new BigDecimal(step).signum();
            if (direction == 0) {
                money(fill.getFederalTaxableIncome().toPlainString(), priced.getFederalTaxableIncome());
                money(fill.getTaxFundingWithdrawal().toPlainString(), priced.getTaxFundingWithdrawal());
                money(fill.getStateIncomeTax().toPlainString(), priced.getStateIncomeTax());
                money(fill.getAnnualMedicarePremium().toPlainString(), priced.getAnnualMedicarePremium());
                money(fill.getEndingInvestableAssets().toPlainString(), priced.getEndingInvestableAssets());
                assertEquals(fill.getIncomeSources(), priced.getIncomeSources());
            } else {
                assertEquals(direction, priced.getFederalTaxableIncome().compareTo(new BigDecimal(target)));
            }
        }
    }

    @ParameterizedTest
    @CsvSource({"FILL_12_PERCENT_BRACKET,50400", "FILL_22_PERCENT_BRACKET,105700",
            "FILL_24_PERCENT_BRACKET,201775", "CUSTOM_TAXABLE_INCOME_TARGET,75000"})
    void standardAndCustomRepricePretaxFundingAndMedicare(RothConversionStrategy strategy, String target)
            throws Exception {
        var plan = CompatibilityFixtures.planForResults(folder, "I03null-MI-singleConvert");
        target(plan, strategy, target, 2026, 2026);
        var years = project(plan);
        var year = years.getFirst();
        atTarget(target, year);
        money("0", years.getLast().getRothConversion());
        money(year.getRothConversion().add(year.getPortfolioWithdrawal()).toPlainString(), year.getAdjustedGrossIncome());
        assertEquals(strategy == FILL_22_PERCENT_BRACKET || strategy == FILL_24_PERCENT_BRACKET,
                year.getAnnualMedicarePremium().compareTo(new BigDecimal("2434.80")) > 0);
        assertTrue(year.getStateIncomeTax().signum() > 0);
        money(year.getTotalIncomeTax().setScale(2, java.math.RoundingMode.CEILING).toPlainString(),
                year.getTaxFundingWithdrawal());
        checkAdjacentTransfers(plan, target, year);
    }

    public static RetirementPlan benefitTarget(Path folder, String amount) throws IOException {
        var plan = EstimatorAccountsTest.benefits(folder, "single", "31565.20", "100");
        target(plan, CUSTOM_TAXABLE_INCOME_TARGET, amount, 2028, 2028);
        return plan;
    }

    @ParameterizedTest
    @ValueSource(strings = {"5000", "13400", "18000", "50400"})
    void grossBenefitsStayFixedAcrossBothThresholdsAndCap(String target) throws Exception {
        var plan = benefitTarget(folder, target);
        var year = project(plan).getFirst();
        atTarget(target, year);
        money("18000", year.getGuaranteedIncome());
        var pretax = year.getRothConversion().add(year.getPortfolioWithdrawal());
        var taxable = pretax.compareTo(new BigDecimal("25000")) <= 0
                ? pretax.subtract(new BigDecimal("16000")).multiply(new BigDecimal(".5"))
                : pretax.subtract(new BigDecimal("25000")).multiply(new BigDecimal(".85"))
                        .add(new BigDecimal("4500")).min(new BigDecimal("15300"));
        money(taxable.toPlainString(), year.getTaxableSocialSecurity());
        money(taxable.toPlainString(), year.basicEstimatedStateTax().orElseThrow().estimate().includedSocialSecurity());
        checkAdjacentTransfers(plan, target, year);
    }

    @Test
    void zeroRoomUsesFundedEstimatorAndCapacityUsesOnlyExecutableTransfers() throws Exception {
        var plan = benefitTarget(folder, "900");
        var year = project(plan).getFirst();
        assertTrue(year.getFederalTaxableIncome().compareTo(new BigDecimal("900")) > 0);
        money("0", year.getRothConversion());
        target(plan, FILL_24_PERCENT_BRACKET, null, 2028, 2028);
        plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("26000"));
        var capped = project(plan).getFirst();
        money("10000", capped.getRothConversion());
        money("10000", capped.getRequestedRothConversion());
        var tax = capped.getIncomeSources().stream().filter(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING)
                .findFirst().orElseThrow();
        assertEquals(ROTH_IRA, tax.account().orElseThrow().type());
        money("0", tax.modeledTaxableAmount().orElseThrow());
        plan.getAccountPortfolio().removeAccount(plan.getAccountPortfolio().getAccounts().getLast());
        money("0", project(plan).getFirst().getRothConversion());
    }

    public static RetirementPlan survivorFill(Path folder, String death) throws IOException {
        var plan = survivor(folder, death);
        target(plan, FILL_12_PERCENT_BRACKET, null, 2028, 2030);
        return plan;
    }

    @ParameterizedTest
    @ValueSource(strings = {"Primary", "Spouse"})
    void annualTargetsFollowFilingAndSurvivingOriginalOwner(String death) throws Exception {
        var plan = survivorFill(folder, death);
        var owner = death.equals("Primary") ? SPOUSE : PRIMARY;
        var years = project(plan);
        for (var year : years) {
            atTarget(year == years.getLast() ? "50400" : "100800", year);
            assertEquals(owner, transfers(year).getFirst().owner().orElseThrow());
            assertTrue(year.basicEstimatedStateTax().orElseThrow().estimate().includedPensionAnnuity().signum() > 0);
        }
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, mode = EnumSource.Mode.EXCLUDE,
            names = {"INHERITED_TRADITIONAL_IRA", "INHERITED_ROTH_IRA"})
    void eachProductRetainsItsFundingAndConversionRole(AccountType type) throws Exception {
        var plan = EstimatorAccountsTest.benefits(folder, "single", "15565.20", "100");
        var portfolio = plan.getAccountPortfolio();
        portfolio.removeAccount(portfolio.getAccounts().getFirst());
        portfolio.addAccount(AccountFactory.create(type, "Payer", PRIMARY, new BigDecimal("100000")));
        if (!type.isSubjectToOwnerRmd()) {
            portfolio.addAccount(AccountFactory.create(TRADITIONAL_IRA, "Convert all", PRIMARY, new BigDecimal("10000")));
        }
        new RothConversionDestinationService().apply(plan, fixed(2028, 2028, "10000", CONTINUE_THROUGH_END_YEAR));
        var year = project(plan).getFirst();
        money("10000", year.getRothConversion());
        assertEquals(type.isSubjectToOwnerRmd() ? type : TRADITIONAL_IRA,
                transfers(year).getFirst().account().orElseThrow().type());
        var tax = year.getIncomeSources().stream().filter(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING)
                .findFirst().orElseThrow();
        assertEquals(type, tax.account().orElseThrow().type());
        money(year.getTaxFundingWithdrawal().toPlainString(), tax.grossAmount());
        if (type == BROKERAGE) assertTrue(tax.modeledTaxableAmount().isEmpty());
        else money(type.isSubjectToOwnerRmd() ? tax.grossAmount().toPlainString() : "0",
                tax.modeledTaxableAmount().orElseThrow());
    }

    @ParameterizedTest
    @EnumSource(WithdrawalStrategyType.class)
    void partialOpeningAndTrialPayersRespectOrder(WithdrawalStrategyType strategy) throws Exception {
        var plan = EstimatorAccountsTest.opening(folder);
        var p = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(p.getEconomicAssumptions(), p.getTaxAssumptions(),
                new WithdrawalAssumptions(strategy), p.getDeathScenarioAssumptions(), 2, p.getProjectionStartDate(),
                p.getStateTaxAssumptions()));
        plan.getHousehold().addExpense(new Expense(
                "Additional spending", new BigDecimal("75000")));
        target(plan, CUSTOM_TAXABLE_INCOME_TARGET, "201775", 2026, 2026);
        var year = project(plan).getFirst();
        atTarget("201775", year);
        money("20000", year.getRmdDistributedBeforeProjection());
        money("40000", year.getRmdDistributedInProjection());
        var tax = year.getIncomeSources().stream().filter(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING)
                .findFirst().orElseThrow();
        if (strategy == WithdrawalStrategyType.TAXABLE_FIRST) {
            assertEquals(BROKERAGE, tax.account().orElseThrow().type());
            assertTrue(tax.modeledTaxableAmount().isEmpty());
        } else assertTrue(tax.modeledTaxableAmount().orElseThrow().signum() > 0);
        checkAdjacentTransfers(plan, "201775", year);
    }

    @ParameterizedTest
    @EnumSource(RothRmdSchedulingPolicy.class)
    void prepaidAndPriorPositiveMinimumUseStatutoryEvent(RothRmdSchedulingPolicy policy) throws Exception {
        var template = CompatibilityFixtures.planForResults(folder, "I03null-FL-couple");
        for (boolean prepaid : List.of(true, false)) {
            var plan = RothSchedulingExecutionTest.plan(prepaid ? "246000" : "24600", prepaid ? "10000" : "0");
            plan.setIndependentTaxPolicy(template.getIndependentTaxPolicy());
            plan.setBasicStateTaxEstimatorAssumptions(template.getBasicStateTaxEstimatorAssumptions());
            int first = prepaid ? 2026 : 2027;
            if (!prepaid) {
                var start = plan.getPlanningAssumptions().getProjectionStartDate();
                plan.getHousehold().addExpense(new Expense(
                        "Spend-down", new BigDecimal("22165.20"), GrowthCategory.GENERAL, start, start, ExpenseType.ONE_TIME));
            }
            plan.setRothConversionRequest(fixed(first, first, "20000", policy));
            var years = project(plan);
            money(prepaid ? "10000" : "1000", years.getFirst().getRequiredMinimumDistribution());
            money("0", years.get(first - 2026).getRmdDistributedInProjection());
            boolean allowed = prepaid ? policy == CONTINUE_THROUGH_END_YEAR
                    : policy != RothRmdSchedulingPolicy.PERMANENTLY_STOP_AT_FIRST_RMD;
            money(allowed ? "20000" : "0", years.get(first - 2026).getRothConversion());
        }
    }

    @ParameterizedTest
    @CsvSource({"92899.99,2434.80", "92900,2434.80", "92900.01,3583.20"})
    void cashFundedFillAtMedicareTier(String target, String premium) throws Exception {
        var plan = CompatibilityFixtures.planForResults(folder, "I03adv-MI-singleConvert");
        plan.getAccountPortfolio().addAccount(AccountFactory.create(CHECKING, "Cash", PRIMARY, new BigDecimal("200000")));
        target(plan, CUSTOM_TAXABLE_INCOME_TARGET, target, 2026, 2026);
        var year = project(plan).getFirst();
        money(target, year.getFederalTaxableIncome());
        money(premium, year.getAnnualMedicarePremium());
        money(new BigDecimal(target).add(new BigDecimal("16100")).toPlainString(), year.getRothConversion());
        money(year.getRothConversion().toPlainString(), year.getModifiedAdjustedGrossIncome());
        assertTrue(year.getIncomeSources().stream().anyMatch(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING
                && s.account().orElseThrow().type() == CHECKING));
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"TRADITIONAL_401K", "TRADITIONAL_403B",
            "TRADITIONAL_GOVERNMENTAL_457B"})
    void closedEmployerStillFundsTaxesUntilConversionYear(AccountType product) throws Exception {
        var plan = CompatibilityFixtures.planForResults(folder, "I03adv-MI-productConvert-" + product.name() + "-PRIMARY");
        var employer = plan.getAccountPortfolio().getAccounts().getFirst();
        employer.setRothConversionAvailability(new EmployerRothConversionAvailability(
                EmployerRothConversionAvailability.Status.NOT_YET_AVAILABLE, 2027));
        target(plan, FILL_12_PERCENT_BRACKET, null, 2026, 2027);
        var years = project(plan);
        money("0", years.getFirst().getRothConversion());
        assertTrue(years.getFirst().getIncomeSources().stream().anyMatch(s ->
                s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING && s.account().orElseThrow().type() == product));
        atTarget("50400", years.getLast());
        assertEquals(product, transfers(years.getLast()).getFirst().account().orElseThrow().type());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Primary", "Spouse"})
    void legacyAnnualFillIncludesSurvivorPensionAndZeroStateBenefitShare(String death) throws Exception {
        var plan = survivor(folder, death);
        var decedent = death.equals("Primary") ? PRIMARY : SPOUSE;
        plan.getHousehold().peopleByOwner().get(decedent).addIncomeSource(
                new com.daviddunn.retirementplanner.domain.income.Pension("Pension", decedent,
                        plan.getPlanningAssumptions().getProjectionStartDate(), null,
                        new BigDecimal("3000"), ZERO, new BigDecimal("1500")));
        var review = plan.getBasicStateTaxEstimatorAssumptions();
        plan.setBasicStateTaxEstimatorAssumptions(new BasicStateTaxEstimatorAssumptions(1, review.jurisdiction(),
                review.planningRate(), ZERO, review.pensionAnnuityInclusion(), review.pretaxDistributionInclusion(),
                new BigDecimal("25"), ZERO, false, review.review()));
        plan.setRothConversionRequest(new RothConversionRequest(true, 2028, ZERO, RothConversionStopRule.NEVER,
                FILL_22_PERCENT_BRACKET, RothConversionFrequency.ANNUAL));
        var years = project(plan);
        for (var year : years) {
            atTarget(year == years.getLast() ? "105700" : "211400", year);
            var estimate = year.basicEstimatedStateTax().orElseThrow().estimate();
            money("0", estimate.includedSocialSecurity());
            money(year == years.getFirst() ? "41760" : year == years.getLast() ? "32400" : "31040",
                    estimate.includedPensionAnnuity());
            assertTrue(year.getTaxableSocialSecurity().signum() > 0);
        }
    }

    @Test
    void genuineShortageAfterSpendingAndTransferRemainsAFailure() throws Exception {
        var plan = EstimatorAccountsTest.benefits(folder, "single", "31565.20", "0");
        plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("16001"));
        new RothConversionDestinationService().apply(plan, fixed(2028, 2028, "1", CONTINUE_THROUGH_END_YEAR));
        assertEquals(BasicEstimatedTaxFundingCover.Reason.INSUFFICIENT_FUNDS,
                assertThrows(BasicEstimatedTaxFundingCover.Refusal.class, () -> project(plan)).reason());
        target(plan, FILL_12_PERCENT_BRACKET, null, 2028, 2028);
        assertEquals(BasicEstimatedTaxFundingCover.Reason.INSUFFICIENT_FUNDS,
                assertThrows(BasicEstimatedTaxFundingCover.Refusal.class, () -> project(plan)).reason());
        var legacy = CompatibilityFixtures.planForResults(folder, "L02-MI-singleConvert");
        assertThrows(IllegalArgumentException.class, () -> ProjectionEngine.projectBasicEstimated(legacy, rules));
    }
}
