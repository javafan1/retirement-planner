package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.financial.CheckingAccount;
import com.daviddunn.retirementplanner.domain.financial.Expense;
import com.daviddunn.retirementplanner.domain.medicare.MedicarePremiumCalculator;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.tax.FederalTaxCalculation;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

class MedicareSettlementTest {
    @TempDir Path directory;

    private RetirementPlan plan(String profile, String spending) throws Exception {
        var plan = CompatibilityFixtures.planForResults(directory, "L01-MI-" + profile);
        var household = plan.getHousehold();
        household.removeExpense(household.getExpenses().getFirst());
        household.addExpense(new Expense("Living", new BigDecimal(spending)));
        return plan;
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> expected + " vs " + actual);
    }

    private static void consistent(ProjectionYear year) {
        var receipt = year.getMedicarePremiumCalculation();
        assertEquals(0, year.getAdjustedGrossIncome().compareTo(receipt.modifiedAdjustedGrossIncome()));
        assertTrue(receipt.irmaaBracket().contains(year.getAdjustedGrossIncome()));
        assertEquals(0, receipt.annualPartBPremium().add(receipt.annualPartDPremium())
                .compareTo(year.getAnnualMedicarePremium()));
    }

    @Test void grossUpCrossesFirstTierAndFundsTheNewPremiumOnce() throws Exception {
        var plan = plan("single", "93000");
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                new ProjectionEngine().projectFederalOnly(plan));
        var year = result.completedYears().getFirst();
        // T = 5800 + .22 * (93000 + 3583.20 + T - 66500), cent tolerance on successive draws.
        money("3583.20", year.getAnnualMedicarePremium());
        money("15920.90163381508978339741696", year.getTaxFundingWithdrawal());
        money("15920.9023594393197523474317312", year.getFederalIncomeTax());
        money("112504.10163381508978339741696", year.getAdjustedGrossIncome());
        money("112504.10163381508978339741696", year.getPortfolioWithdrawal());
        money("387495.90", year.getEndingInvestableAssets());
        money("500000", plan.getAccountPortfolio().getAccounts().getFirst().getCurrentBalance());
        result.completedYears().forEach(MedicareSettlementTest::consistent);
    }

    @Test void higherVirginiaTierRequiresAnotherTaxPassAcrossTheRoundingBoundary() {
        var plan = VirginiaBrokerageProjectionRegressionTest.plan("mixed");
        var year = new ProjectionEngine().project(plan).getFirstYear();
        consistent(year);
        money("9141.60", year.getAnnualMedicarePremium());
        // The first within-tolerance trial has sources 112069.3448816 and uses 112069.3456516.
        var sources = year.getGuaranteedIncome().add(year.getPortfolioWithdrawal());
        money("112069.35", sources.setScale(2, java.math.RoundingMode.HALF_UP));
        VirginiaBrokerageProjectionRegressionTest.assertCashConservation(year);
    }

    @Test void higherTierCanExhaustTheOpeningAccount() throws Exception {
        var plan = plan("single", "93000");
        var account = plan.getAccountPortfolio().getAccounts().getFirst();
        account.setCurrentBalance(new BigDecimal("112000"));
        var failure = assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class,
                new ProjectionEngine().projectFederalOnly(plan));
        assertTrue(failure.completedYears().isEmpty());
        assertEquals(2026, failure.fundingFailure().calendarYear());
        assertTrue(failure.fundingFailure().shortfallAmount().signum() > 0);
        money("112000", account.getCurrentBalance());
    }

    @Test void retriesAreLocalBoundedAndCompareAmountsNumerically() {
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules().getIrmaaRules();
        var guard = new MedicareSettlement();
        var low = new BigDecimal("2434.80");
        var high = new BigDecimal("3583.20");
        assertTrue(guard.retry(2026, ZERO, low, rules, FilingStatus.SINGLE, false));
        assertTrue(guard.retry(2026, low, high, rules, FilingStatus.SINGLE, false));
        assertTrue(assertThrows(IllegalStateException.class, () -> guard.retry(2026,
                high, low.stripTrailingZeros(), rules, FilingStatus.SINGLE, false)).getMessage().contains("cycle"));
        var fresh = new MedicareSettlement();
        assertFalse(fresh.retry(2027, low, low.stripTrailingZeros(), rules, FilingStatus.SINGLE, false));
        for (int tier = 0; tier < 6; tier++) {
            assertTrue(fresh.retry(2027, BigDecimal.valueOf(tier), BigDecimal.valueOf(tier + 1),
                    rules, FilingStatus.SINGLE, true));
        }
        var failure = assertThrows(SpousalIraRmdUnavailable.class, () -> fresh.retry(2027,
                BigDecimal.valueOf(6), BigDecimal.valueOf(7), rules, FilingStatus.SINGLE, true));
        assertEquals(SpousalIraRmdUnavailable.Reason.MEDICARE_FUNDING_NONCONVERGENCE, failure.reason());
        assertTrue(failure.detail().contains("limit"));
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.EnumSource(WithdrawalStrategyType.class)
    void orderControlsTheTierAndGrowthOccursOnce(WithdrawalStrategyType order) throws Exception {
        var plan = plan("singleBrokerGrow", "93000");
        var a = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(a.getEconomicAssumptions(), a.getTaxAssumptions(),
                new WithdrawalAssumptions(order), a.getDeathScenarioAssumptions(), 1, a.getProjectionStartDate(),
                a.getStateTaxAssumptions()));
        var year = new ProjectionEngine().projectFederalOnly(plan).completedYears().getFirst();
        boolean brokerage = order == WithdrawalStrategyType.TAXABLE_FIRST;
        money("24000", year.getInvestmentGrowth());
        money(brokerage ? "2434.80" : "3583.20", year.getAnnualMedicarePremium());
        money(brokerage ? "528565.20" : "511495.90", year.getEndingInvestableAssets());
        assertEquals(brokerage ? 1 : 2, year.getIncomeSources().stream().filter(s -> s.account().isPresent()).count());
        consistent(year);
    }

    @ParameterizedTest
    @ValueSource(booleans = {true, false})
    void fixedAndBracketFillUseFinalDistributions(boolean fixed) throws Exception {
        var plan = plan("singleConvert", fixed ? "68000" : "30000");
        if (!fixed) {
            plan.setRothConversionRequest(new RothConversionRequest(true, 2026, ZERO, RothConversionStopRule.NEVER,
                    RothConversionStrategy.FILL_22_PERCENT_BRACKET, RothConversionFrequency.ONE_TIME));
        }
        var year = new ProjectionEngine().projectFederalOnly(plan).completedYears().getFirst();
        consistent(year);
        money("3583.20", year.getAnnualMedicarePremium());
        if (fixed) money("25000", year.getRothConversion());
        else assertTrue(year.getFederalTaxableIncome().subtract(new BigDecimal("105700")).abs()
                .compareTo(new BigDecimal("0.01")) <= 0);
        assertEquals(0, year.getAdjustedGrossIncome().compareTo(year.getRothConversion()
                .add(year.getTaxFundingWithdrawal()).add(year.getAnnualExpenses()).add(year.getAnnualMedicarePremium())));
    }

    @ParameterizedTest
    @ValueSource(strings = {"PrimaryDies", "SpouseDies", "PrimaryDiesBen", "SpouseDiesBen"})
    void survivorReceiptsUseTheEffectiveStatus(String scenario) throws Exception {
        var plan = plan("couple" + scenario.replace("Ben", "") + "FullSched"
                + (scenario.endsWith("Ben") ? "Ben" : ""), "30000");
        var years = new ProjectionEngine().projectFederalOnly(plan).completedYears();
        assertEquals(4, years.size());
        for (var year : years) {
            consistent(year);
            assertEquals(year.getCalendarYear() <= 2035 ? FilingStatus.MARRIED_FILING_JOINTLY : FilingStatus.SINGLE,
                    year.getIrmaaBracket().getFilingStatus());
            assertEquals(year.getCalendarYear() == 2034 ? 2 : 1,
                    year.getMedicarePremiumCalculation().coveredMedicareParticipants());
        }
        money("20325.20", years.get(1).getRequiredMinimumDistribution());
        money("25000", years.get(1).getRothConversion());
        assertTrue(years.get(1).getEndingRetainedNonQualifiedAssets().signum() > 0);
    }

    @ParameterizedTest
    @CsvSource({"singleYoung,0", "single,1", "coupleYoung,0", "couple,1", "couple,2"})
    void annualCoverage(String profile, int count) throws Exception {
        var plan = plan(profile, "30000");
        if (profile.equals("couple") && count == 1) {
            plan.getHousehold().spouse().orElseThrow().setBirthDate(LocalDate.of(1962, 1, 1));
        }
        var years = new ProjectionEngine().projectFederalOnly(plan).completedYears();
        var first = years.getFirst();
        assertEquals(count, first.getMedicarePremiumCalculation().coveredMedicareParticipants());
        money(new BigDecimal("2434.80").multiply(BigDecimal.valueOf(count)).toPlainString(),
                first.getAnnualMedicarePremium());
        years.forEach(MedicareSettlementTest::consistent);
    }

    @ParameterizedTest
    @ValueSource(strings = {"singleYoungfileHEAD_OF_HOUSEHOLD", "singlefileQUALIFYING_SURVIVING_SPOUSE",
            "coupleYoungfileMARRIED_FILING_SEPARATELY"})
    void unsupportedStatusPrecedesEvenAnUnfundableFirstYear(String profile) throws Exception {
        var plan = plan(profile, "5000000");
        var failure = assertThrows(UnsupportedOperationException.class,
                () -> new ProjectionEngine().projectFederalOnly(plan));
        assertTrue(failure.getMessage().contains("Single and Married Filing Jointly"));
        assertTrue(failure.getMessage().contains(plan.getPlanningAssumptions().getTaxAssumptions()
                .getFilingStatus().toString()));
    }

    @ParameterizedTest
    @CsvSource({"SINGLE,1", "MARRIED_FILING_JOINTLY,1", "MARRIED_FILING_JOINTLY,2"})
    void publishedTierEdges(FilingStatus status, int people) throws Exception {
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules();
        // Fix AGI at the conversion amount. Cash covers ordinary spending, premium and taxes.
        var plan = plan(status == FilingStatus.SINGLE ? "singleConvert" : "coupleConvert", "30000");
        if (status != FilingStatus.SINGLE && people == 1) {
            plan.getHousehold().spouse().orElseThrow().setBirthDate(LocalDate.of(1962, 1, 1));
        }
        plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("1000000"));
        plan.getAccountPortfolio().addAccount(new CheckingAccount("Cash", AccountOwnership.PRIMARY,
                new BigDecimal("1000000")));
        var engine = new ProjectionEngine();
        int[] limits = status == FilingStatus.SINGLE ? new int[]{109000,137000,171000,205000,500000}
                : new int[]{218000,274000,342000,410000,750000};
        var annual = List.of("2434.80", "3583.20", "5319.60", "7054.80", "8790.00", "9370.80");
        for (int i = 0; i < limits.length; i++) {
            for (int offset = -1; offset <= 1; offset++) {
                var agi = BigDecimal.valueOf(limits[i]).add(BigDecimal.valueOf(offset, 2));
                int tier = offset > 0 || offset == 0 && i == limits.length - 1 ? i + 1 : i;
                var receipt = new MedicarePremiumCalculator().calculate(
                        new FederalTaxCalculation(agi, ZERO, ZERO, agi, ZERO), status, rules, people);
                assertEquals(status, receipt.irmaaBracket().getFilingStatus());
                assertTrue(receipt.irmaaBracket().contains(agi));
                assertEquals(new BigDecimal(annual.get(tier)).multiply(BigDecimal.valueOf(people)),
                        receipt.totalAnnualMedicarePremium());
                plan.setRothConversionRequest(new RothConversionRequest(true, 2026, agi, RothConversionStopRule.NEVER,
                        RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME));
                var year = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                        engine.projectFederalOnly(plan)).completedYears().getFirst();
                consistent(year);
                assertEquals(0, year.getAdjustedGrossIncome().compareTo(agi));
                assertEquals(0, year.getAnnualMedicarePremium().compareTo(receipt.totalAnnualMedicarePremium()));
                assertEquals(0, year.getPortfolioWithdrawal().compareTo(year.getAnnualExpenses()
                        .add(year.getAnnualMedicarePremium()).add(year.getFederalIncomeTax())));
            }
        }
    }

    @Test void uncoveredYearNeedsNoRateEvenIfTheSingleScheduleIsMissing() {
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules();
        var jointOnly = new com.daviddunn.retirementplanner.domain.rules.IrmaaRules(
                rules.getIrmaaRules().getBrackets().stream()
                        .filter(b -> b.getFilingStatus() == FilingStatus.MARRIED_FILING_JOINTLY).toList());
        var partial = new com.daviddunn.retirementplanner.domain.rules.GovernmentRules(
                rules.getRulesVersion(), rules.getTaxYear(), rules.getEffectiveDate(), rules.getFederalTaxRules(),
                rules.getMichiganTaxRules(), jointOnly, rules.getSocialSecurityTaxRules(), rules.getRmdRules());
        var tax = new FederalTaxCalculation(ZERO, ZERO, ZERO, ZERO, ZERO);
        var calculator = new MedicarePremiumCalculator();
        var receipt = calculator.calculate(tax, FilingStatus.SINGLE, partial, 0);
        money("0", receipt.totalAnnualMedicarePremium());
        assertNull(receipt.irmaaBracket());
        assertThrows(IllegalArgumentException.class, () -> calculator.calculate(tax, FilingStatus.SINGLE, partial, 1));
        assertThrows(UnsupportedOperationException.class,
                () -> calculator.calculate(tax, FilingStatus.HEAD_OF_HOUSEHOLD, partial, 0));
    }
}
