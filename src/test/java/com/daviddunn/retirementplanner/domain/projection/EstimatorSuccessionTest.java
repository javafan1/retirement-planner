package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.Expense;
import com.daviddunn.retirementplanner.domain.financial.ExpenseType;
import com.daviddunn.retirementplanner.domain.financial.GrowthCategory;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.*;
import com.daviddunn.retirementplanner.domain.roth.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.daviddunn.retirementplanner.domain.model.AccountOwnership.*;
import static com.daviddunn.retirementplanner.domain.projection.FederalOnlyExecutionTest.*;
import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

public class EstimatorSuccessionTest {
    private static final BasicEstimatedGovernmentRules RULES = BasicEstimatedGovernmentRules.captureBundled();

    public static RetirementPlan estimate(RetirementPlan plan) {
        plan.setIndependentTaxPolicy(new IndependentPlanTaxPolicy(1,
                new TaxCalculationOptions(StateIncomeTaxMode.ESTIMATOR, NiitCalculationMode.OFF)));
        plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                .withStateTaxAssumptions(StateTaxAssumptions.michigan()));
        var full = new BigDecimal("100");
        plan.setBasicStateTaxEstimatorAssumptions(new BasicStateTaxEstimatorAssumptions(1, StateTaxJurisdiction.MI,
                new BigDecimal("5"), full, full, full, full, ZERO, false,
                BasicStateTaxEstimatorAssumptions.Review.ACCEPTED));
        return plan;
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> expected + " differs from " + actual);
    }

    private static List<ProjectionYear> run(RetirementPlan plan) {
        var before = CompleteProjectionSnapshot.freeze(plan);
        var niit = plan.getIndependentTaxPolicy().options().niitMode() == NiitCalculationMode.ON
                ? FrozenNiitRules.captureBundled() : null;
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                ProjectionEngine.projectIndependentEstimated(plan, RULES, niit));
        assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
        for (var year : result.completedYears()) {
            var income = year.basicEstimatedStateTax().orElseThrow().estimate().federalIncome();
            money(year.getAdjustedGrossIncome().toPlainString(), income.federalAgi());
            money(year.getRothConversion().toPlainString(), income.rothConversions());
            money(year.getBeginningInvestableAssets().add(year.getInvestmentGrowth()).add(year.getGuaranteedIncome())
                    .subtract(year.getHouseholdCashSettlement().ordinaryExpenses()).subtract(year.getAnnualMedicarePremium())
                    .subtract(year.getTotalIncomeTax()).toPlainString(), year.getEndingInvestableAssets());
        }
        var inputs = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(before, RULES, niit,
                plan.getBasicStateTaxEstimatorAssumptions());
        var history = CompleteProjectionSnapshot.captureIndependentTaxPolicy(UUID.randomUUID(), inputs, result, Instant.now());
        assertEquals(21, history.annual().schemaVersion());
        assertEquals(result.completedYears().stream().map(ProjectionYear::basicEstimatedStateTax).toList(),
                history.restoreProjection().getYears().stream().map(ProjectionYear::basicEstimatedStateTax).toList());
        return result.completedYears();
    }

    @Test
    void januaryDeathBeforeAprilRbdDoesNotRepeatTheOpeningPayment() {
        var plan = estimate(SpousalIraDeathYearExecutionTest.opening(true, true, 2036, "246000", "0"));
        var old = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(old.getEconomicAssumptions(), old.getTaxAssumptions(),
                old.getWithdrawalAssumptions(), old.getDeathScenarioAssumptions(), 3, java.time.LocalDate.of(2035, 7, 1),
                old.getStateTaxAssumptions()));
        var accounts = plan.getAccountPortfolio().getAccounts();
        accounts.getFirst().setOpeningRmdAccountData(new OpeningRmdAccountData(
                2035, new BigDecimal("246000"), new BigDecimal("4000")));
        accounts.get(1).setOpeningRmdAccountData(null);
        var years = run(plan);
        money("10000", years.getFirst().getRequiredMinimumDistribution());
        money("6000", years.getFirst().getRmdDistributedInProjection());
        money("500", years.getFirst().getStateIncomeTax());
        money("0", years.get(1).getRequiredMinimumDistribution());
        assertEquals(2037, years.getLast().beneficiaryIraRmd().firstDistributionYear());
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"TRADITIONAL_IRA", "ROLLOVER_IRA", "SEP_IRA", "SIMPLE_IRA"})
    void postRbdIraMinima(AccountType type) {
        for (boolean primary : List.of(true, false)) {
            for (boolean beneficiary : List.of(true, false)) {
                var plan = estimate(SpousalIraDeathYearExecutionTest.opening(primary, beneficiary, 2040, "808000", "246000"));
                replaceIraProduct(plan, 0, type);
                var years = run(plan);
                var death = years.getFirst();
                money("50000", death.getRequiredMinimumDistribution());
                money("2500", death.getStateIncomeTax());
                var receipt = death.getIncomeSources().stream().filter(s -> s.successorRmd().isPresent()).findFirst().orElseThrow();
                assertEquals(primary ? SPOUSE : PRIMARY, receipt.owner().orElseThrow());
                assertEquals(type, receipt.account().orElseThrow().type());
                money("40000", receipt.grossAmount());
                var next = years.getLast();
                money(beneficiary ? "64425.90" : "42362.87", next.getRequiredMinimumDistribution());
                if (beneficiary) money("14.1", next.beneficiaryIraRmd().divisor());
                else assertNull(next.beneficiaryIraRmd());
                plan.getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(null);
                assertThrows(SpousalIraRmdUnavailable.class, () -> ProjectionEngine.projectIndependentEstimated(plan, RULES));
            }
        }
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"TRADITIONAL_IRA", "ROLLOVER_IRA", "SEP_IRA", "SIMPLE_IRA"})
    void preRbdYoungerSurvivorFundsBothDebits(AccountType type) {
        for (boolean primary : List.of(true, false)) {
            for (boolean beneficiary : List.of(true, false)) {
                var plan = estimate(youngSuccessorPlan(type, primary, "40000"));
                if (beneficiary) SpousalBeneficiaryIraRmdExecutionTest.select(plan);
                var year = run(plan).getLast();
                money("0", year.getRequiredMinimumDistribution());
                var receipts = year.getIncomeSources().stream().filter(s -> s.successorOrdinary().isPresent()).toList();
                assertEquals(2, receipts.size());
                money("40000", receipts.getFirst().grossAmount());
                assertEquals(IncomeSourceAttribution.Purpose.TAX_FUNDING, receipts.getLast().purpose());
                money(year.getTaxFundingWithdrawal().toPlainString(), receipts.getLast().grossAmount());
                assertTrue(year.getTaxFundingWithdrawal().compareTo(new BigDecimal("2977.27")) > 0);
                for (var receipt : receipts) {
                    assertEquals(primary ? SPOUSE : PRIMARY, receipt.owner().orElseThrow());
                    assertEquals(primary ? PRIMARY : SPOUSE, receipt.account().orElseThrow().owner());
                    assertEquals(type, receipt.account().orElseThrow().type());
                    money(receipt.grossAmount().toPlainString(), receipt.modeledTaxableAmount().orElseThrow());
                }
            }
        }
    }
    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"TRADITIONAL_401K", "TRADITIONAL_403B", "TRADITIONAL_GOVERNMENTAL_457B"})
    void employerMinimumAndEligibleRemainder(AccountType type) {
        for (boolean primary : List.of(true, false)) {
            for (boolean beneficiary : List.of(true, false)) {
                var plan = estimate(SpousalIraDeathYearExecutionTest.opening(primary, beneficiary, 2040, "808000", "246000"));
                replaceIraProduct(plan, 0, type);
                var years = run(plan);
                money("50000", years.getFirst().getRequiredMinimumDistribution());
                money("768000", years.getFirst().getEndingAccountSnapshots().getFirst().getEndingBalance());
                var next = years.getLast();
                var obligation = next.beneficiary401kRmds().getFirst();
                assertEquals(type, obligation.source().type());
                assertEquals(primary ? SPOUSE : PRIMARY, obligation.beneficiary());
                money("54468.09", obligation.requiredAmount());
                assertEquals(beneficiary ? 0 : 1, next.spousal401kRollovers().size());
                if (!beneficiary) {
                    var rollover = next.spousal401kRollovers().getFirst();
                    assertEquals(obligation.source(), rollover.source());
                    money("713531.91", rollover.eligibleTransferredBalance());
                }
                var young = estimate(youngSuccessorPlan(type, primary, "40000"));
                if (beneficiary) SpousalBeneficiaryIraRmdExecutionTest.select(young);
                var later = run(young).getLast();
                money("0", later.getRequiredMinimumDistribution());
                assertEquals(2, later.getIncomeSources().stream().filter(s -> s.successorOrdinary().isPresent()
                        && s.account().orElseThrow().type() == type).count());
            }
        }
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"ROTH_IRA", "ROTH_401K", "ROTH_403B", "ROTH_GOVERNMENTAL_457B"})
    void qualifiedRothRegardlessOfTraditionalElection(AccountType type) {
        for (boolean primary : List.of(true, false)) {
            for (boolean beneficiary : List.of(true, false)) {
                var plan = estimate(designatedRothSuccessor(type, primary, beneficiary, 1960, true));
                var survivor = primary ? SPOUSE : PRIMARY;
                if (type.isRothEmployerPlan()) {
                    assertThrows(SpousalIraRmdUnavailable.class, () -> ProjectionEngine.projectIndependentEstimated(plan, RULES));
                    var service = new RothConversionDestinationService();
                    assertEquals(List.of(survivor), service.ownersRequiringRolloverDestination(plan));
                    assertTrue(service.applyRolloverDestinations(plan));
                    assertFalse(service.applyRolloverDestinations(plan));
                }
                var years = run(plan);
                money("350000", years.getFirst().getEndingAccountSnapshots().getFirst().getEndingBalance());
                var next = years.getLast();
                money("0", next.getRequiredMinimumDistribution());
                money("16400", next.getAdjustedGrossIncome());
                money("820", next.getStateIncomeTax());
                money("850", next.getTaxFundingWithdrawal());
                if (type.isRothEmployerPlan()) money("0", next.getEndingAccountSnapshots().getFirst().getEndingBalance());
                var payer = next.getIncomeSources().stream().filter(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING)
                        .findFirst().orElseThrow();
                assertEquals(survivor, payer.owner().orElseThrow());
                assertEquals(AccountType.ROTH_IRA, payer.account().orElseThrow().type());
                assertEquals(!type.isRothEmployerPlan(), payer.successorOrdinary().isPresent());
                money("0", payer.modeledTaxableAmount().orElseThrow());
            }
        }
    }
    private static RothConversionRequest request(RothConversionStrategy strategy, String amount,
            RothRmdSchedulingPolicy cutoff, boolean successor, int start) {
        return new RothConversionRequest(true, start, new BigDecimal(amount), null, strategy,
                RothConversionFrequency.ANNUAL, strategy == RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET
                        ? new BigDecimal(amount) : null, new RothConversionRequest.Scheduling(1, 2041, cutoff),
                successor ? RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA : null);
    }

    public static RetirementPlan fill(boolean primary, AccountType product, RothConversionStrategy strategy) {
        var plan = estimate(survivorConversionPlan(primary, false, 1970, "0"));
        replaceIraProduct(plan, 0, product);
        plan.getAccountPortfolio().getAccounts().stream().filter(a -> a.getType() == AccountType.CHECKING)
                .forEach(account -> account.setCurrentBalance(ZERO));
        var date = LocalDate.of(2041, 1, 1);
        plan.getHousehold().addExpense(new Expense("Survivor spending", new BigDecimal("60000"),
                GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
        plan.setRothConversionRequest(request(strategy, "120000", RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR, true, 2040));
        return plan;
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"TRADITIONAL_IRA", "ROLLOVER_IRA", "SEP_IRA", "SIMPLE_IRA"})
    void fundedSuccessorTargetsMatchFixedExecution(AccountType type) {
        for (boolean primary : List.of(true, false)) {
            for (var strategy : List.of(RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET,
                    RothConversionStrategy.FILL_12_PERCENT_BRACKET, RothConversionStrategy.FILL_22_PERCENT_BRACKET,
                    RothConversionStrategy.FILL_24_PERCENT_BRACKET)) {
                var plan = fill(primary, type, strategy);
                assertTrue(RothConversionConfiguration.scheduling(plan, false).survivorIra());
                var years = run(plan);
                money("40000", years.getFirst().getRequiredMinimumDistribution());
                money("0", years.getFirst().getRothConversion());
                var next = years.getLast();
                var target = switch (strategy) {
                    case FILL_12_PERCENT_BRACKET -> "50400";
                    case FILL_22_PERCENT_BRACKET -> "105700";
                    case FILL_24_PERCENT_BRACKET -> "201775";
                    default -> "120000";
                };
                assertTrue(next.getFederalTaxableIncome().subtract(new BigDecimal(target)).abs()
                        .compareTo(new BigDecimal(".01")) <= 0, next.getFederalTaxableIncome()::toPlainString);
                assertEquals(strategy != RothConversionStrategy.FILL_12_PERCENT_BRACKET,
                        next.getAnnualMedicarePremium().compareTo(new BigDecimal("2434.80")) > 0);
                var debits = next.getIncomeSources().stream().filter(s -> s.account().isPresent()).toList();
                assertEquals(3, debits.size());
                for (var debit : debits) {
                    assertEquals(type, debit.account().orElseThrow().type());
                    assertEquals(primary ? SPOUSE : PRIMARY, debit.owner().orElseThrow());
                    assertTrue(debit.successorConversion().isPresent() || debit.successorOrdinary().isPresent());
                }
                var transfer = debits.stream().filter(s -> s.destination().isPresent()).findFirst().orElseThrow();
                assertEquals(transfer.owner().orElseThrow(), transfer.destination().orElseThrow().owner());
                money(next.getRothConversion().toPlainString(), transfer.grossAmount());
                plan.setRothConversionRequest(request(RothConversionStrategy.FIXED_AMOUNT,
                        next.getRothConversion().toPlainString(), RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR, true, 2041));
                var fixed = run(plan).getLast();
                assertEquals(financialFacts(next, next.getIncomeSources()), financialFacts(fixed, fixed.getIncomeSources()));
                assertEquals(transfer.destination(), fixed.getIncomeSources().stream()
                        .filter(s -> s.successorConversion().isPresent()).findFirst().orElseThrow().destination());
                assertEquals(next.basicEstimatedStateTax(), fixed.basicEstimatedStateTax());
                assertEquals(next.getHouseholdCashSettlement(), fixed.getHouseholdCashSettlement());
            }
        }
    }

    @ParameterizedTest
    @EnumSource(RothRmdSchedulingPolicy.class)
    void survivorMinimumControlsCutoff(RothRmdSchedulingPolicy cutoff) {
        for (boolean primary : List.of(true, false)) {
            for (boolean beneficiary : List.of(true, false)) {
                var plan = estimate(sixFamilyPostRbdPlan(primary, beneficiary));
                plan.setRothConversionRequest(request(RothConversionStrategy.FIXED_AMOUNT, "5000", cutoff, false, 2040));
                var years = run(plan);
                money("60000", years.getFirst().getRequiredMinimumDistribution());
                money("5000", years.getFirst().getRothConversion());
                money(cutoff == RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR ? "5000" : "0",
                        years.getLast().getRothConversion());
                assertTrue(years.stream().flatMap(y -> y.getIncomeSources().stream()).noneMatch(s -> s.successorConversion().isPresent()));
            }
        }
    }

    @ParameterizedTest
    @EnumSource(WithdrawalStrategyType.class)
    void combinedProductsAndOriginalPriority(WithdrawalStrategyType order) {
        for (boolean primary : List.of(true, false)) {
            for (boolean beneficiary : List.of(true, false)) {
                var plan = estimate(MixedFederalRestorationTest.mixed(primary, beneficiary));
                var p = plan.getPlanningAssumptions();
                plan.setPlanningAssumptions(new PlanningAssumptions(p.getEconomicAssumptions(), p.getTaxAssumptions(),
                        new WithdrawalAssumptions(order), p.getDeathScenarioAssumptions(), 2, p.getProjectionStartDate(),
                        p.getStateTaxAssumptions()));
                var date = p.getProjectionStartDate();
                plan.getHousehold().addExpense(new Expense("Opening spending", new BigDecimal("75000"),
                        GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
                plan.setRothConversionRequest(request(RothConversionStrategy.FIXED_AMOUNT, "300000",
                        RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR, !beneficiary, 2041));
                var years = run(plan);
                var bounded = run(StrictEstimatorTest.strict(plan));
                assertEquals(years.size(), bounded.size());
                for (int i = 0; i < years.size(); i++) {
                    var y = bounded.get(i);
                    var receipts = y.getIncomeSources().stream().flatMap(s -> s.niit().stream()).toList();
                    assertEquals(1, receipts.size());
                    assertTrue(receipts.getFirst().boundedExclusions().brokerage());
                    money("0", receipts.getFirst().tax());
                    assertEquals(years.get(i).basicEstimatedStateTax(), y.basicEstimatedStateTax());
                    money(years.get(i).getEndingInvestableAssets().toPlainString(), y.getEndingInvestableAssets());
                    assertEquals(financialFacts(years.get(i), years.get(i).getIncomeSources()),
                            financialFacts(y, y.getIncomeSources().stream().filter(s -> s.niit().isEmpty()).toList()));
                    assertEquals(years.get(i).getIncomeSources().stream().flatMap(s -> s.destination().stream()).toList(),
                            y.getIncomeSources().stream().flatMap(s -> s.destination().stream()).toList());
                }
                var death = years.getFirst();
                money("72000", death.getRequiredMinimumDistribution());
                assertTrue(death.getTaxFundingWithdrawal().signum() > 0);
                assertEquals(order == WithdrawalStrategyType.TAXABLE_FIRST, death.getAdjustedGrossIncome()
                        .compareTo(new BigDecimal("72000")) == 0);
                var next = years.getLast();
                assertEquals(4, next.beneficiary401kRmds().size());
                assertEquals(beneficiary ? 0 : 4, next.spousal401kRollovers().size());
                var transfers = next.getIncomeSources().stream().filter(s -> s.destination().isPresent()).toList();
                assertTrue(transfers.getFirst().successorConversion().isEmpty());
                assertEquals(!beneficiary, transfers.getLast().successorConversion().isPresent());
                assertEquals(beneficiary, next.getRothConversionShortfall().signum() > 0);
                if (!beneficiary) money("300000", next.getRothConversion());
                assertTrue(transfers.stream().noneMatch(s -> s.account().orElseThrow().type().isPretaxEmployerPlan()));
            }
        }
    }

    @Test
    void successorOptInCannotOverrideEligibility() {
        var request = request(RothConversionStrategy.FIXED_AMOUNT, "10000",
                RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR, true, 2041);
        var beneficiary = estimate(survivorConversionPlan(true, true, 1970, "0"));
        beneficiary.setRothConversionRequest(request);
        assertFalse(RothConversionConfiguration.scheduling(beneficiary, false).survivorIra());
        assertThrows(SpousalIraRmdUnavailable.class, () -> ProjectionEngine.projectIndependentEstimated(beneficiary, RULES));
        var young = estimate(youngSuccessorPlan(AccountType.TRADITIONAL_IRA, true, "10000"));
        young.setRothConversionRequest(request(RothConversionStrategy.FIXED_AMOUNT, "10000",
                RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR, true, 2035));
        assertThrows(SurvivorIraConversionSources.Unavailable.class, () -> ProjectionEngine.projectIndependentEstimated(young, RULES));
        var ineligible = estimate(youngSuccessorPlan(AccountType.TRADITIONAL_401K, false, "10000"));
        ineligible.setRothConversionRequest(young.getRothConversionRequest());
        assertThrows(SurvivorIraConversionSources.Unavailable.class, () -> ProjectionEngine.projectIndependentEstimated(ineligible, RULES));
    }
    @Test
    void frozenEvidenceRejectsOmittedRothTransfers() {
        var plan = estimate(expandedEmployerPlan(true, false));
        var inputs = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(CompleteProjectionSnapshot.freeze(plan),
                RULES, null, plan.getBasicStateTaxEstimatorAssumptions());
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute());
        var accepted = CompleteProjectionSnapshot.captureIndependentTaxPolicy(UUID.randomUUID(), inputs, result, Instant.now());
        var original = accepted.annual();
        assertEquals(3, original.rothSuccession().transfers().size());
        var altered = new RetainedProjectionSnapshot(original.schemaVersion(), original.accounts(), original.years(),
                null, null, null, List.of(), null, original.spousal401kRollovers(), original.beneficiaryIraObligations(),
                original.beneficiary401kObligations(), null);
        assertThrows(IllegalArgumentException.class, original::restoreProjection);
        var failure = assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot(
                accepted.version(), accepted.id(), accepted.owner(), accepted.sourcePlanId(), accepted.acceptedAt(),
                accepted.inputsDocument(), accepted.inputDigest(), accepted.provenance(), altered,
                accepted.nonInvestable(), accepted.summary(), accepted.people()));
        assertTrue(failure.getMessage().contains("frozen economic replay"));
    }

    @Test
    void deathYearTaxCannotUseTheLockedPosition() {
        var plan = estimate(SpousalIraDeathYearExecutionTest.opening(true, false, 2040, "808000", "0"));
        plan.getAccountPortfolio().getAccounts().getLast().setCurrentBalance(ZERO);
        var date = LocalDate.of(2040, 1, 1);
        plan.getHousehold().addExpense(new Expense("Spend minimum net of Medicare", new BigDecimal("37565.20"),
                GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
        var refused = assertThrows(BasicEstimatedTaxFundingCover.Refusal.class,
                () -> ProjectionEngine.projectIndependentEstimated(plan, RULES));
        assertEquals(BasicEstimatedTaxFundingCover.Reason.INSUFFICIENT_FUNDS, refused.reason());
    }

    @Test
    void noExpansionToAnnuitiesWithSuccession(@org.junit.jupiter.api.io.TempDir java.nio.file.Path folder)
            throws Exception {
        for (var death : List.of("Primary", "Spouse")) {
            var plan = EstimatorConditionalTest.combined(folder, death);
            var owner = death.equals("Primary") ? PRIMARY : SPOUSE;
            plan.getAccountPortfolio().addAccount(new com.daviddunn.retirementplanner.domain.financial.TraditionalIRA(
                    "Deceased IRA", owner, new BigDecimal("200000")));
            var refusal = assertThrows(SpousalIraRmdUnavailable.class,
                    () -> ProjectionEngine.projectIndependentEstimated(plan, RULES));
            assertEquals(SpousalIraRmdUnavailable.Reason.TAX_SOURCE_ATTRIBUTION_UNSUPPORTED, refusal.reason());
            plan.setConditionalBenefits(plan.getConditionalBenefits().stream().filter(b -> b.annuityTerms() == null).toList());
            var years = run(plan);
            money("18000", years.getLast().getSocialSecurityResult().householdBenefit());
            money("6000", years.getLast().basicEstimatedStateTax().orElseThrow().estimate().includedOther());
        }
    }
}
