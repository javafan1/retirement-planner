package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.benefit.*;
import com.daviddunn.retirementplanner.domain.financial.*;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.tax.*;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.*;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static com.daviddunn.retirementplanner.domain.financial.ContractualPremiumDomainTest.premium;
import static com.daviddunn.retirementplanner.domain.projection.FederalOnlyExecutionTest.financialFacts;
import static org.junit.jupiter.api.Assertions.*;

class FederalIncomeFundingTest {
    @TempDir Path directory;
    private static final IndependentPlanTaxPolicy T01 = new IndependentPlanTaxPolicy(1,
            new TaxCalculationOptions(StateIncomeTaxMode.OFF, NiitCalculationMode.OFF));

    private RetirementPlan legacy(String profile) throws Exception {
        return CompatibilityFixtures.planForResults(directory, "L01-MI-" + profile);
    }

    private static List<ProjectionYear> compare(RetirementPlan legacy) {
        var engine = new ProjectionEngine();
        if (ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(legacy)) engine = engine.withOwnerAccessibleSuccessors();
        var oracle = assertInstanceOf(ProjectionExecutionResult.Completed.class, engine.projectFederalOnly(legacy));
        var facts = oracle.completedYears().stream().map(y -> financialFacts(y, y.getIncomeSources().stream()
                .filter(s -> s.calculationMode().isEmpty()).toList())).toList();
        var rules = BasicEstimatedGovernmentRules.captureBundled();
        RetainedProjectionSnapshot first = null;
        List<ProjectionYear> years = List.of();
        for (var mode : new FinancialCalculationMode[]{null, FinancialCalculationMode.BASIC, FinancialCalculationMode.ADVANCED}) {
            var plan = new RetirementPlan(legacy.getHousehold(), legacy.getAccountPortfolio(),
                    legacy.getPlanningAssumptions(), legacy.getRothConversionRequest());
            plan.setConditionalBenefits(legacy.getConditionalBenefits());
            if (mode != null) plan.setFinancialCalculationMode(mode);
            plan.setIndependentTaxPolicy(T01);
            var before = CompleteProjectionSnapshot.freeze(plan);
            var capability = FederalRetirementCapability.inspect(plan, rules.rules(), false);
            assertNull(capability.restriction(), capability::toString);
            var actual = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                    IndependentTaxProjection.executeFrozen(plan, rules.rules(), null));
            assertEquals(facts, actual.completedYears().stream().map(y -> financialFacts(y, y.getIncomeSources())).toList());
            var annual = RetainedProjectionSnapshot.captureFederalOnly(actual);
            var frozen = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(before, rules, null);
            assertEquals(annual, RetainedProjectionSnapshot.captureFederalOnly(
                    assertInstanceOf(ProjectionExecutionResult.Completed.class, frozen.execute())));
            if (first == null) first = annual;
            assertEquals(first, annual);
            assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
            years = actual.completedYears();
        }
        return years;
    }

    @ParameterizedTest
    @ValueSource(strings = {"PrimaryDies", "SpouseDies", "PrimaryDiesBen", "SpouseDiesBen"})
    void fullSchedule(String family) throws Exception {
        var years = compare(legacy("couple" + family.replace("Ben", "") + "FullSched" + (family.endsWith("Ben") ? "Ben" : "")));
        var death = years.get(1);
        var survivor = family.startsWith("Primary") ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        money("105048", years.getFirst().getGuaranteedIncome());
        money("78360", death.getGuaranteedIncome());
        money("18360", death.getSocialSecurityResult().householdBenefit());
        money("15606", death.getTaxableSocialSecurity());
        assertEquals(List.of(18000, 36000), death.getIncomeSources().stream().filter(s -> s.kind() == Kind.PENSION)
                .map(s -> s.grossAmount().intValueExact()).sorted().toList());
        assertTrue(death.getIncomeSources().stream().allMatch(s -> s.owner().orElseThrow() == survivor));
        money("20325.20", death.getRequiredMinimumDistribution());
        money("25000", death.getRothConversion());
        money("10151.744", death.getFederalIncomeTax());
        money("2434.80", death.getAnnualMedicarePremium());
        assertEquals(FilingStatus.MARRIED_FILING_JOINTLY, death.getMedicarePremiumCalculation().irmaaBracket().getFilingStatus());
        assertEquals(FilingStatus.SINGLE, years.get(2).getMedicarePremiumCalculation().irmaaBracket().getFilingStatus());
        money(family.endsWith("Ben") ? "54645.58" : "40281.64", years.get(2).getRequiredMinimumDistribution());
        money(family.endsWith("Ben") ? "1432823.20" : "1439634.14", years.getLast().getEndingInvestableAssets());
    }

    @ParameterizedTest
    @CsvSource({"PrimaryDies,Life,10000", "SpouseDies,Life,10000", "PrimaryDies,Lump,0", "SpouseDies,Lump,0"})
    void insuredPremiumAndOneTimeReceipt(String death, String kind, String excluded) throws Exception {
        var plan = legacy("couple" + death + "Full" + kind + "Sched");
        for (var insured : ContractualPremiumPolicy.Insured.values()) {
            plan.getHousehold().addExpense(premium("1200", insured,
                    LocalDate.of(2034, 7, 1), LocalDate.of(2035, 3, 31)));
        }
        var years = compare(plan);
        money("31200", years.getFirst().getAnnualExpenses());
        money("30300", years.get(1).getAnnualExpenses());
        money("30000", years.get(2).getAnnualExpenses());
        var receipts = years.stream().flatMap(y -> y.getIncomeSources().stream())
                .flatMap(s -> s.conditionalBenefit().stream()).toList();
        assertEquals(1, receipts.size());
        money("10000", receipts.getFirst().gross());
        money(excluded, receipts.getFirst().excluded());
        money("82360", years.get(1).getGuaranteedIncome());
        money(kind.equals("Life") ? "114931.20" : "124931.20", years.get(1).getAdjustedGrossIncome());
        money(kind.equals("Life") ? "121846.16" : "120646.16", years.get(1).getEndingRetainedNonQualifiedAssets());
    }

    @ParameterizedTest
    @ValueSource(strings = {"PrimaryDiesYoungCondLife", "SpouseDiesYoungCondDeathLump",
            "PrimaryDiesYoungCondDeathConvertSched", "SpouseDiesYoungCondConvertSched"})
    void youngerOwnerKeepsOrdinaryAccessWithSupportedBenefits(String profile) throws Exception {
        var plan = legacy("couple" + profile);
        assertTrue(ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(plan));
        var years = compare(plan);
        var scheduled = profile.endsWith("Sched");
        money(scheduled ? "6000" : "10000", years.get(1).getGuaranteedIncome());
        money(scheduled ? "25000" : "0", years.get(2).getRothConversion());
        assertTrue(years.stream().flatMap(y -> y.getIncomeSources().stream()).noneMatch(s -> s.successorConversion().isPresent()));
        if (profile.endsWith("Life")) {
            var debits = years.get(2).getIncomeSources().stream().filter(s -> s.successorOrdinary().isPresent()).toList();
            assertEquals(2, debits.size());
            money("30000", debits.getFirst().grossAmount());
            money("1613.6357854412800000", debits.getLast().grossAmount());
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void quotedAnnuity(boolean contractOnly) throws Exception {
        var plan = legacy("annuity");
        if (contractOnly) {
            var original = plan.getConditionalBenefits().getFirst();
            var a = original.annuityTerms();
            var terms = new NonqualifiedAnnuityTerms(a.acquisitionDate(), a.taxAnnuityStartingDate(),
                    a.excludedPerPayment(), a.originalInvestment(), a.openingInvestment(), a.basisAsOf(),
                    NonqualifiedAnnuityTerms.Qualification.PERSONAL_GENERAL_RULE_FIXED_SINGLE_LIFE_V2);
            plan.setConditionalBenefits(List.of(BenefitFixtures.change(original, "annuityTerms", terms)));
            assertThrows(NiitUnsupportedInputException.class, () -> NonqualifiedAnnuityAdmission.requireSupported(plan, false, true));
        }
        var years = compare(plan);
        assertEquals(List.of(5760, 13040, 14400), years.stream().map(y -> y.getAdjustedGrossIncome().intValueExact()).toList());
        for (var y : years) money("14400", y.getGuaranteedIncome());
        money("1528591.20", years.getLast().getEndingInvestableAssets());
    }

    @ParameterizedTest
    @EnumSource(WithdrawalStrategyType.class)
    void pairedFunding(WithdrawalStrategyType order) throws Exception {
        var plan = legacy("singleBrokerCondAge");
        var a = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(a.getEconomicAssumptions(), a.getTaxAssumptions(),
                new WithdrawalAssumptions(order), a.getDeathScenarioAssumptions(), 2, a.getProjectionStartDate(),
                a.getStateTaxAssumptions()));
        var year = compare(plan).getFirst();
        money("6000", year.getGuaranteedIncome());
        boolean taxable = order == WithdrawalStrategyType.TAXABLE_FIRST;
        money(taxable ? "0" : "1945.6538482913443840", year.getTaxFundingWithdrawal());
        var payer = taxable ? AccountType.BROKERAGE : AccountType.TRADITIONAL_IRA;
        var draws = year.getIncomeSources().stream().filter(s -> s.account().isPresent()).toList();
        assertEquals(taxable ? 1 : 2, draws.size());
        assertTrue(draws.stream().allMatch(s -> s.account().orElseThrow().type() == payer));
        money(taxable ? "6000" : "34380.4538482913443840", year.getAdjustedGrossIncome());
    }

    @Test void retainedReturnAndSpending() throws Exception {
        var plan = legacy("singleRetainGrow");
        plan.getHousehold().addExpense(new Expense("Later need", new BigDecimal("50000"), GrowthCategory.GENERAL,
                LocalDate.of(2027, 1, 1), null, ExpenseType.ONE_TIME));
        var years = compare(plan);
        var second = years.getLast();
        money("31425.20", second.getBeginningRetainedNonQualifiedAssets());
        money("1257.01", second.getRetainedNonQualifiedAssetGrowth());
        money("36000", second.getAdjustedGrossIncome());
        money("520000", years.getFirst().getEndingAccountSnapshots().getFirst().getEndingBalance());
        money("540800", second.getEndingAccountSnapshots().getFirst().getEndingBalance());
        money("14107.41", second.getEndingRetainedNonQualifiedAssets());
    }

    @ParameterizedTest
    @CsvSource({"0.04,10000", "-0.04,-10000"})
    void partialOpeningAndInclusivePaymentDates(String rate, String growth) throws Exception {
        var plan = legacy("singleCashCondAge");
        var a = plan.getPlanningAssumptions();
        var opening = LocalDate.of(2026, 7, 1);
        var end = LocalDate.of(2027, 3, 31);
        var economy = new EconomicAssumptions(new BigDecimal(rate), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO);
        plan.setPlanningAssumptions(new PlanningAssumptions(economy, a.getTaxAssumptions(),
                a.getWithdrawalAssumptions(), a.getDeathScenarioAssumptions(), 2, opening, a.getStateTaxAssumptions()));
        var household = plan.getHousehold();
        household.addExpense(new Expense("Health", new BigDecimal("1200"), GrowthCategory.HEALTHCARE));
        household.addExpense(premium("1200", ContractualPremiumPolicy.Insured.PRIMARY, opening.minusMonths(1), end));
        household.getPrimaryPerson().addIncomeSource(new com.daviddunn.retirementplanner.domain.income.Pension(
                "Scheduled", AccountOwnership.PRIMARY, opening.plusMonths(1), end, new BigDecimal("1000"),
                new BigDecimal(".10"), BigDecimal.ZERO));
        var monthly = BenefitFixtures.change(plan.getConditionalBenefits().getFirst(), "endDate", end);
        plan.setConditionalBenefits(List.of(BenefitFixtures.change(monthly, "annualEscalationRate", new BigDecimal(".10"))));
        var years = compare(plan);
        money(growth, years.getFirst().getInvestmentGrowth());
        money("16200", years.getFirst().getAnnualExpenses());
        money("31500", years.getLast().getAnnualExpenses());
        money("8000", years.getFirst().getGuaranteedIncome());
        money("4950", years.getLast().getGuaranteedIncome());
        money("2434.80", years.getFirst().getAnnualMedicarePremium());
    }

    @Test void annuitantDeathStopsPaymentWithoutCreatingSuccessionAuthority() throws Exception {
        var plan = legacy("annuity");
        var a = plan.getPlanningAssumptions();
        var opening = a.getProjectionStartDate();
        var benefit = NonqualifiedAnnuityEvaluatorTest.annuity(ConditionalBenefitDefinition.PersonReference.SPOUSE,
                opening, opening.plusMonths(6), "1200", "720", "10000");
        plan.setConditionalBenefits(List.of(benefit));
        plan.setPlanningAssumptions(new PlanningAssumptions(a.getEconomicAssumptions(), a.getTaxAssumptions(),
                a.getWithdrawalAssumptions(), new DeathScenarioAssumptions(DeathScenario.SPOUSE_DIES, 2031, 67),
                3, opening, a.getStateTaxAssumptions()));
        var years = compare(plan);
        money("7200", years.getFirst().getGuaranteedIncome());
        money("2880", years.getFirst().getAdjustedGrossIncome());
        money("0", years.get(1).getGuaranteedIncome());
        money("0", years.getLast().getGuaranteedIncome());
        var exposed = legacy("coupleSpouseDiesFullSched");
        exposed.setConditionalBenefits(List.of(NonqualifiedAnnuityEvaluatorTest.annuity(
                ConditionalBenefitDefinition.PersonReference.SPOUSE, exposed.getPlanningAssumptions().getProjectionStartDate(),
                LocalDate.of(2034, 1, 1), "1200", "720", "10000")));
        exposed.setIndependentTaxPolicy(T01);
        var failure = assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                () -> IndependentTaxProjection.executeFrozen(exposed, BasicEstimatedGovernmentRules.captureBundled().rules(), null));
        assertEquals(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.Reason.TAX_SOURCE_ATTRIBUTION_UNSUPPORTED,
                failure.reason());
    }

    @ParameterizedTest
    @EnumSource(value = FilingStatus.class, names = {"MARRIED_FILING_SEPARATELY", "HEAD_OF_HOUSEHOLD", "QUALIFYING_SURVIVING_SPOUSE"})
    void unpricedStatusesHaveNoInstalledIrmaaTable(FilingStatus status) {
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules().getIrmaaRules();
        assertTrue(rules.getBrackets().stream().noneMatch(b -> b.getFilingStatus() == status));
        assertThrows(IllegalArgumentException.class, () -> rules.getBracket(status, BigDecimal.ZERO));
    }

    @Test void medicareSettlementCrossesFirstThresholdInEveryRawMode() throws Exception {
        var plan = legacy("single");
        var household = plan.getHousehold();
        household.removeExpense(household.getExpenses().getFirst());
        household.addExpense(new Expense("Spending", new BigDecimal("93000")));
        var year = compare(plan).getFirst();
        var priced = year.getMedicarePremiumCalculation();
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules().getIrmaaRules();
        var funded = rules.getBracket(FilingStatus.SINGLE, year.getAdjustedGrossIncome());
        // With the second tier funded, T = 5800 + .22 * (96583.20 + T - 66500).
        money("112504.101633815089783397416960", year.getAdjustedGrossIncome());
        assertEquals(year.getAdjustedGrossIncome(), priced.modifiedAdjustedGrossIncome());
        money("109000", priced.irmaaBracket().getMinimumModifiedAdjustedGrossIncome());
        money("3583.20", year.getAnnualMedicarePremium());
        money("387495.90", year.getEndingInvestableAssets());
        money("284.10", funded.getMonthlyPartBPremium());
        money("14.50", funded.getMonthlyPartDPremium());
    }

    @Test void ownerAccessDoesNotAdmitNewNiitOrAgeTriggeredSuccession() throws Exception {
        for (String id : List.of("I02adv-MI-couplePrimaryDiesYoungCondLife", "I01adv-MI-couplePrimaryDiesCondAge")) {
            var plan = CompatibilityFixtures.planForResults(directory, id);
            var decision = FederalRetirementCapability.inspect(plan, BasicEstimatedGovernmentRules.captureBundled().rules(),
                    id.startsWith("I02"));
            assertEquals(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.Reason.TAX_SOURCE_ATTRIBUTION_UNSUPPORTED,
                    decision.restriction(), decision::toString);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01null", "I01bas", "I01adv"})
    void insufficientCashWithAgeBenefit(String mode) throws Exception {
        var plan = CompatibilityFixtures.planForResults(directory, mode + "-MI-singleCashCondAge");
        var account = plan.getAccountPortfolio().getAccounts().getFirst();
        account.setCurrentBalance(new BigDecimal("20000"));
        var result = assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class,
                IndependentTaxProjection.executeFrozen(plan, BasicEstimatedGovernmentRules.captureBundled().rules(), null));
        assertTrue(result.completedYears().isEmpty());
        var failure = result.fundingFailure();
        assertEquals(2026, failure.calendarYear());
        money("24000", failure.requiredAmount());
        money("4000", failure.shortfallAmount());
        money("20000", account.getCurrentBalance());
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> expected + " vs " + actual);
    }
}
