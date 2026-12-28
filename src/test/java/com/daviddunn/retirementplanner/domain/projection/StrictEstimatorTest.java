package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.*;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

public class StrictEstimatorTest {
    @TempDir Path folder;
    private final BasicEstimatedGovernmentRules rules = BasicEstimatedGovernmentRules.captureBundled();
    private final FrozenNiitRules niit = FrozenNiitRules.captureBundled();

    private RetirementPlan plan(String profile) throws Exception {
        return CompatibilityFixtures.planForResults(folder, "I04-MI-" + profile);
    }

    private static void equal(BigDecimal expected, BigDecimal actual) {
        assertEquals(0, expected.compareTo(actual), expected + " vs " + actual);
    }

    private static NetInvestmentIncomeTaxCalculation receipt(ProjectionYear year) {
        var receipts = year.getIncomeSources().stream().flatMap(s -> s.niit().stream()).toList();
        assertEquals(1, receipts.size());
        return receipts.getFirst();
    }

    private List<ProjectionYear> run(RetirementPlan plan) {
        var document = CompleteProjectionSnapshot.freeze(plan);
        var inputs = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(document, rules, niit,
                plan.getBasicStateTaxEstimatorAssumptions());
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute());
        var snapshot = CompleteProjectionSnapshot.captureIndependentTaxPolicy(UUID.randomUUID(), inputs,
                result, Instant.EPOCH);
        assertEquals(4, snapshot.version());
        assertEquals(21, snapshot.annual().schemaVersion());
        assertTrue(snapshot.independentTaxDisclosure().contains("NIIT: CALCULATED"));
        assertEquals(document, CompleteProjectionSnapshot.freeze(plan));
        for (var y : snapshot.restoreProjection().getYears()) {
            var evidence = receipt(y);
            assertNull(evidence.boundedExclusions());
            assertTrue(y.getIncomeSources().stream().noneMatch(s -> s.calculationMode().isPresent()));
            equal(y.getAdjustedGrossIncome(), evidence.magi());
            equal(y.getFederalIncomeTax().add(y.getStateIncomeTax()), y.getHouseholdCashSettlement().incomeTaxes());
            equal(y.getBeginningInvestableAssets().add(y.getInvestmentGrowth()).add(y.getGuaranteedIncome())
                    .subtract(y.getHouseholdCashSettlement().ordinaryExpenses()).subtract(y.getAnnualMedicarePremium())
                    .subtract(y.getTotalIncomeTax()), y.getEndingInvestableAssets());
            equal(y.getTaxFundingWithdrawal(), y.getIncomeSources().stream()
                    .filter(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING)
                    .map(IncomeSourceAttribution::grossAmount).reduce(ZERO, BigDecimal::add));
        }
        return result.completedYears();
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"INHERITED_TRADITIONAL_IRA", "INHERITED_ROTH_IRA"},
            mode = EnumSource.Mode.EXCLUDE)
    void productAndOwnership(AccountType type) throws Exception {
        for (var owner : AccountOwnership.values()) {
            if (type.requiresIndividualOwnership() && owner == AccountOwnership.JOINT) continue;
            var plan = plan("product-" + type.name() + "-" + owner.name());
            if (type == AccountType.BROKERAGE) {
                assertThrows(NiitUnsupportedInputException.class, () -> run(plan));
                continue;
            }
            for (var year : run(plan)) {
                equal(ZERO, receipt(year).tax());
                equal(type.isSubjectToOwnerRmd() ? year.getPortfolioWithdrawal()
                        .subtract(year.getBeginningRetainedNonQualifiedAssets()) : ZERO, year.getAdjustedGrossIncome());
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"singleBroker", "singleCashGrow", "singleRetainGrow", "singleSurplusGrow",
            "singlePension", "singlePensionClass", "coupleBothPension", "singleCondDate", "singleCondLump"})
    void noWeakerRetry(String profile) throws Exception {
        assertThrows(NiitUnsupportedInputException.class, () -> run(plan(profile)));
    }

    @Test
    void zeroIsCalculatedAcrossModes() throws Exception {
        for (var mode : List.of("null", "bas", "adv")) {
            var plan = CompatibilityFixtures.planForResults(folder, "I04" + mode + "-MI-single");
            var year = run(plan).getFirst();
            equal(new BigDecimal("2155.0168"), year.getFederalIncomeTax());
            equal(new BigDecimal("1535.32"), year.getStateIncomeTax());
            equal(new BigDecimal("3690.34"), year.getTaxFundingWithdrawal());
            equal(ZERO, receipt(year).tax());
        }
    }

    static RetirementPlan strict(RetirementPlan plan) {
        plan.setIndependentTaxPolicy(new IndependentPlanTaxPolicy(1,
                new TaxCalculationOptions(StateIncomeTaxMode.ESTIMATOR, NiitCalculationMode.ON)));
        return plan;
    }

    @Test
    void fixedAnnuityConversionAndPremiumRepriceTogether() throws Exception {
        var plan = plan("positiveClean");
        var y = run(plan).getFirst();
        equal(new BigDecimal("294240"), y.getRothConversion());
        equal(new BigDecimal("5760"), receipt(y).taxableAnnuities());
        equal(new BigDecimal("218.88"), receipt(y).tax());
        equal(new BigDecimal("17580"), y.getAnnualMedicarePremium());
        equal(y.getPortfolioWithdrawal().add(new BigDecimal("300000")), y.getAdjustedGrossIncome());
        // The extra taxable draw is in the 24% bracket. State rounds to cents.
        equal(new BigDecimal("78325.2784"), y.getFederalIncomeTax());
        equal(new BigDecimal("17821.38"), y.getStateIncomeTax());
        equal(new BigDecimal("96146.66"), y.getTaxFundingWithdrawal());
        equal(new BigDecimal("0.0016"), y.getEndingRetainedNonQualifiedAssets());
        var below = run(plan("positiveCleanBelow")).getFirst();
        equal(ZERO, receipt(below).tax());
        equal(new BigDecimal("5760"), receipt(below).taxableAnnuities());
        var v2 = EstimatorConditionalTest.partial(folder, "I04");
        v2.setConditionalBenefits(List.of(v2.getConditionalBenefits().getFirst()));
        assertThrows(NiitUnsupportedInputException.class, () -> run(v2));
    }

    @ParameterizedTest
    @ValueSource(strings = {"217799", "217800", "217801", "220000", "250000"})
    void fundedFillAtJointThresholdMatchesFixedExecution(String target) throws Exception {
        var plan = plan("positiveClean");
        var schedule = new RothConversionRequest.Scheduling(1, 2030, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2030, ZERO, null,
                RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET, RothConversionFrequency.ONE_TIME,
                new BigDecimal(target), schedule));
        var year = run(plan).getFirst();
        var magi = new BigDecimal(target).add(new BigDecimal("32200"));
        var room = magi.subtract(year.getAdjustedGrossIncome());
        assertTrue(room.signum() >= 0 && room.compareTo(new BigDecimal("0.01")) <= 0, room::toPlainString);
        equal(new BigDecimal("250000"), receipt(year).threshold());
        equal(new BigDecimal(switch (target) {
            case "217801" -> "0.04";
            case "220000" -> "83.60";
            case "250000" -> "218.88";
            default -> "0";
        }), receipt(year).tax());
        assertTrue(year.getTaxFundingWithdrawal().signum() > 0);
        assertTrue(year.getAnnualMedicarePremium().compareTo(new BigDecimal("4869.60")) > 0);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2030, year.getRothConversion(), null,
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null, schedule));
        var fixed = run(plan).getFirst();
        assertEquals(receipt(year), receipt(fixed));
        assertEquals(year.getHouseholdCashSettlement(), fixed.getHouseholdCashSettlement());
        if (target.equals("217800")) {
            plan.setRothConversionRequest(new RothConversionRequest(true, 2030, year.getRothConversion().add(room),
                    null, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null, schedule));
            var exact = receipt(run(plan).getFirst());
            equal(exact.threshold(), exact.magi());
            equal(ZERO, exact.tax());
        }
    }

    @Test
    void benefitsOpeningRmdAndQualifiedPrincipal() throws Exception {
        var social = run(strict(EstimatorRothTest.benefitTarget(folder, "50400"))).getFirst();
        equal(new BigDecimal("15300"), social.getTaxableSocialSecurity());
        assertTrue(social.getFederalTaxableIncome().subtract(new BigDecimal("50400")).abs()
                .compareTo(new BigDecimal("0.01")) <= 0);
        var rmd = run(plan("singleRmdConvert")).getLast();
        equal(new BigDecimal("17504.71"), rmd.getRequiredMinimumDistribution());
        equal(new BigDecimal("25000"), rmd.getRothConversion());
        var partial = strict(EstimatorRothTest.openingConversion(folder));
        var portfolio = partial.getAccountPortfolio();
        List.copyOf(portfolio.getAccounts()).stream()
                .filter(account -> account.getType() != AccountType.ROLLOVER_IRA
                        && account.getType() != AccountType.ROTH_IRA)
                .forEach(portfolio::removeAccount);
        partial.setRothConversionRequest(new RothConversionRequest(true, 2026, new BigDecimal("25000"),
                RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME));
        var opening = run(partial).getFirst();
        equal(new BigDecimal("2000"), opening.getRmdDistributedBeforeProjection());
        equal(new BigDecimal("8000"), opening.getRmdDistributedInProjection());
        equal(new BigDecimal("25000"), opening.getRothConversion());
        var life = run(plan("couplePrimaryDiesNoExposureCondLife")).get(1);
        equal(new BigDecimal("10000"), life.getGuaranteedIncome());
        equal(ZERO, receipt(life).taxableAnnuities());
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"TRADITIONAL_IRA", "ROLLOVER_IRA", "SEP_IRA", "SIMPLE_IRA",
            "TRADITIONAL_401K", "TRADITIONAL_403B", "TRADITIONAL_GOVERNMENTAL_457B"})
    void survivorRmdAndYoungerAccess(AccountType product) {
        for (boolean primary : List.of(true, false)) {
            var survivor = primary ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
            for (boolean beneficiary : List.of(true, false)) {
                var plan = strict(EstimatorSuccessionTest.estimate(SpousalIraDeathYearExecutionTest.opening(
                        primary, beneficiary, 2040, "808000", "246000")));
                FederalOnlyExecutionTest.replaceIraProduct(plan, 0, product);
                var years = run(plan);
                var first = years.getFirst();
                equal(new BigDecimal("50000"), first.getRequiredMinimumDistribution());
                equal(new BigDecimal("2500"), first.getStateIncomeTax());
                equal(new BigDecimal("250000"), receipt(first).threshold());
                var next = years.getLast();
                equal(new BigDecimal("200000"), receipt(next).threshold());
                if (product.isPretaxEmployerPlan()) {
                    var minimum = next.beneficiary401kRmds().getFirst();
                    assertEquals(survivor, minimum.beneficiary());
                    equal(new BigDecimal("54468.09"), minimum.requiredAmount());
                    assertEquals(beneficiary ? 0 : 1, next.spousal401kRollovers().size());
                } else {
                    equal(new BigDecimal(beneficiary ? "64425.90" : "42362.87"), next.getRequiredMinimumDistribution());
                }
                var young = strict(EstimatorSuccessionTest.estimate(
                        FederalOnlyExecutionTest.youngSuccessorPlan(product, primary, "40000")));
                if (beneficiary) SpousalBeneficiaryIraRmdExecutionTest.select(young);
                var later = run(young).getLast();
                var debits = later.getIncomeSources().stream().filter(s -> s.successorOrdinary().isPresent()).toList();
                assertEquals(2, debits.size());
                equal(new BigDecimal("40000"), debits.getFirst().grossAmount());
                equal(later.getTaxFundingWithdrawal(), debits.getLast().grossAmount());
                for (var debit : debits) {
                    assertEquals(product, debit.account().orElseThrow().type());
                    assertEquals(survivor, debit.owner().orElseThrow());
                    assertNotEquals(survivor, debit.account().orElseThrow().owner());
                    equal(debit.grossAmount(), debit.modeledTaxableAmount().orElseThrow());
                }
            }
        }
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"ROTH_IRA", "ROTH_401K", "ROTH_403B", "ROTH_GOVERNMENTAL_457B"})
    void designatedTransfersAndDeferredOriginalRoth(AccountType product) {
        for (boolean primary : List.of(true, false)) {
            for (boolean beneficiary : List.of(true, false)) {
                var plan = strict(EstimatorSuccessionTest.estimate(
                        FederalOnlyExecutionTest.designatedRothSuccessor(product, primary, beneficiary, 1960, true)));
                if (!product.isRothEmployerPlan()) {
                    assertThrows(NiitUnsupportedInputException.class, () -> run(plan));
                    continue;
                }
                assertTrue(new RothConversionDestinationService().applyRolloverDestinations(plan));
                var last = run(plan).getLast();
                equal(new BigDecimal("850"), last.getTaxFundingWithdrawal());
                var source = last.getIncomeSources().stream().filter(s ->
                        s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING).findFirst().orElseThrow();
                assertEquals(primary ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY, source.owner().orElseThrow());
                assertEquals(AccountType.ROTH_IRA, source.account().orElseThrow().type());
                equal(ZERO, source.modeledTaxableAmount().orElseThrow());
            }
        }
    }

    public static RetirementPlan strictSuccessor(boolean primary, AccountType type, RothConversionStrategy strategy) {
        var plan = strict(EstimatorSuccessionTest.fill(primary, type, strategy));
        var portfolio = plan.getAccountPortfolio();
        var deceased = primary ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        portfolio.getAccounts().stream().filter(account -> account.getType() == AccountType.ROTH_IRA
                && account.getOwnership() == deceased).toList().forEach(portfolio::removeAccount);
        return plan;
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"TRADITIONAL_IRA", "ROLLOVER_IRA", "SEP_IRA", "SIMPLE_IRA"})
    void optedInSurvivorConversion(AccountType product) {
        for (boolean primary : List.of(true, false)) {
            var strategy = RothConversionStrategy.FILL_24_PERCENT_BRACKET;
            var mixed = strict(EstimatorSuccessionTest.fill(primary, product, strategy));
            if (product != AccountType.TRADITIONAL_IRA) {
                assertThrows(NiitUnsupportedInputException.class, () -> run(mixed));
            }
            var plan = product == AccountType.TRADITIONAL_IRA ? mixed : strictSuccessor(primary, product, strategy);
            assertTrue(RothConversionConfiguration.scheduling(plan, false).survivorIra());
            var years = run(plan);
            equal(ZERO, years.getFirst().getRothConversion());
            var y = years.getLast();
            assertTrue(y.getFederalTaxableIncome().subtract(new BigDecimal("201775")).abs()
                    .compareTo(new BigDecimal("0.01")) <= 0);
            assertTrue(y.getRothConversion().signum() > 0);
            equal(y.getRothConversion(), primary ? y.getSpouseRothConversion() : y.getPrimaryRothConversion());
        }
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({"FILL_12_PERCENT_BRACKET,50400", "FILL_22_PERCENT_BRACKET,105700",
            "FILL_24_PERCENT_BRACKET,201775"})
    void standardTargetsUseActualFunding(RothConversionStrategy strategy, BigDecimal target) throws Exception {
        var plan = plan("singleConvert");
        plan.setRothConversionRequest(new RothConversionRequest(true, 2026, ZERO, null, strategy,
                RothConversionFrequency.ONE_TIME, null,
                new RothConversionRequest.Scheduling(1, 2026, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR)));
        var y = run(plan).getFirst();
        equal(y.getRothConversion().add(y.getPortfolioWithdrawal()), y.getAdjustedGrossIncome());
        var room = target.subtract(y.getFederalTaxableIncome());
        assertTrue(room.signum() >= 0 && room.compareTo(new BigDecimal("0.01")) <= 0);
        assertEquals(strategy != RothConversionStrategy.FILL_12_PERCENT_BRACKET,
                y.getAnnualMedicarePremium().compareTo(new BigDecimal("2434.80")) > 0);
    }

    @ParameterizedTest
    @EnumSource(WithdrawalStrategyType.class)
    void mixCashAndPretaxWithActualTaxPayers(WithdrawalStrategyType order) throws Exception {
        var plan = plan("positiveClean");
        var p = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(new EconomicAssumptions(ZERO, ZERO, ZERO, ZERO),
                p.getTaxAssumptions(), new WithdrawalAssumptions(order), p.getDeathScenarioAssumptions(),
                1, p.getProjectionStartDate(), p.getStateTaxAssumptions()));
        plan.getAccountPortfolio().addAccount(com.daviddunn.retirementplanner.domain.financial.AccountFactory.create(
                AccountType.CHECKING, "Joint reserve", AccountOwnership.JOINT, new BigDecimal("30000")));
        var y = run(plan).getFirst();
        equal(new BigDecimal("218.88"), receipt(y).tax());
        var taxDebits = y.getIncomeSources().stream()
                .filter(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING).toList();
        assertEquals(order == WithdrawalStrategyType.TAXABLE_FIRST ? 2 : 1, taxDebits.size());
        equal(y.getAdjustedGrossIncome(), y.getPortfolioWithdrawal().add(new BigDecimal("300000"))
                .subtract(order == WithdrawalStrategyType.TAXABLE_FIRST ? new BigDecimal("30000") : ZERO));
    }

    @Test
    void noReceiptSubstitutionBetweenOnAndOff() throws Exception {
        var plan = plan("single");
        var on = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(CompleteProjectionSnapshot.freeze(plan),
                rules, niit, plan.getBasicStateTaxEstimatorAssumptions());
        plan.setIndependentTaxPolicy(new IndependentPlanTaxPolicy(1,
                new TaxCalculationOptions(StateIncomeTaxMode.ESTIMATOR, NiitCalculationMode.OFF)));
        var off = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(CompleteProjectionSnapshot.freeze(plan),
                rules, null, plan.getBasicStateTaxEstimatorAssumptions());
        for (var inputs : List.of(on, off)) {
            var wrong = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                    (inputs == on ? off : on).execute());
            assertThrows(IllegalArgumentException.class, () -> CompleteProjectionSnapshot.captureIndependentTaxPolicy(
                    UUID.randomUUID(), inputs, wrong, Instant.EPOCH));
        }
    }
}
