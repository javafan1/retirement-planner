package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.income.Pension;
import com.daviddunn.retirementplanner.domain.income.RetirementIncomeSourceOrigin;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.*;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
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

class PensionNiitTest {
    @TempDir Path folder;

    private RetirementPlan plan(String route, String profile) throws Exception {
        var state = route.startsWith("I06") && profile.startsWith("positive") ? "-FL-" : "-MI-";
        return CompatibilityFixtures.planForResults(folder, route + state + profile);
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), expected + " vs " + actual);
    }

    private static NetInvestmentIncomeTaxCalculation receipt(ProjectionYear year) {
        var receipts = year.getIncomeSources().stream().flatMap(s -> s.niit().stream()).toList();
        assertEquals(1, receipts.size());
        return receipts.getFirst();
    }

    private static List<ProjectionYear> run(RetirementPlan plan, boolean bounded) {
        var document = CompleteProjectionSnapshot.freeze(plan);
        var inputs = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(document,
                BasicEstimatedGovernmentRules.captureBundled(), FrozenNiitRules.captureBundled(),
                plan.getBasicStateTaxEstimatorAssumptions());
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute());
        var snapshot = CompleteProjectionSnapshot.captureIndependentTaxPolicy(UUID.randomUUID(), inputs, result, Instant.EPOCH);
        assertTrue(snapshot.independentTaxDisclosure().contains("Pension qualification has not been verified."));
        assertEquals(document, CompleteProjectionSnapshot.freeze(plan));
        for (var y : snapshot.restoreProjection().getYears()) {
            var evidence = receipt(y);
            assertEquals(bounded, evidence.boundedExclusions() != null);
            money(y.getAdjustedGrossIncome().toPlainString(), evidence.magi());
            money(y.getTotalIncomeTax().toPlainString(), y.getHouseholdCashSettlement().incomeTaxes());
            var expectedEnd = y.getBeginningInvestableAssets().add(y.getInvestmentGrowth()).add(y.getGuaranteedIncome())
                    .subtract(y.getHouseholdCashSettlement().ordinaryExpenses()).subtract(y.getAnnualMedicarePremium())
                    .subtract(y.getTotalIncomeTax());
            // Federal and Detailed tax funding converge within one cent. Estimator cash settlement is exact.
            var difference = expectedEnd.subtract(y.getEndingInvestableAssets()).abs();
            assertTrue(difference.compareTo(y.basicEstimatedStateTax().isPresent() ? ZERO : new BigDecimal("0.01")) <= 0,
                    difference::toPlainString);
            for (var s : y.getIncomeSources()) {
                if (s.kind() != IncomeSourceAttribution.Kind.PENSION) continue;
                assertEquals(y.getCalendarYear(), s.taxYear().orElseThrow());
                assertEquals(s.grossAmount(), s.modeledTaxableAmount().orElseThrow());
                assertTrue(s.pension().isPresent());
            }
        }
        return result.completedYears();
    }

    @ParameterizedTest
    @ValueSource(strings = {"I02bas", "I02null", "I02adv", "I04bas", "I04null", "I04adv",
            "I06bas", "I06null", "I06adv"})
    void ordinaryAndSurvivorIncome(String route) throws Exception {
        for (String profile : List.of("singlePension", "singlePensionClass", "singleMultiPension", "coupleBothPension")) {
            var y = run(plan(route, profile), false).getFirst();
            money(profile.contains("Multi") || profile.contains("Both") ? "72000" : "36000", y.getGuaranteedIncome());
            money("0", receipt(y).tax());
        }
        for (boolean primary : List.of(true, false)) {
            var y = run(plan(route, primary ? "couplePrimaryDiesPensionSurv" : "coupleSpouseDiesBothPensionSurv"),
                    false).get(1);
            money(primary ? "18000" : "54000", y.getGuaranteedIncome());
            var survivor = y.getIncomeSources().stream().filter(s -> s.pension().isPresent()
                    && s.pension().get().originalOwner() != s.owner().orElseThrow()).toList();
            assertEquals(1, survivor.size());
            assertEquals(primary ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE,
                    survivor.getFirst().pension().orElseThrow().originalOwner());
            assertEquals(primary ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY, survivor.getFirst().owner().orElseThrow());
            money("18000", survivor.getFirst().grossAmount());
            if (primary && route.startsWith("I04")) money("34069.7360", receipt(y).magi());
        }
        var ss = run(plan(route, "singleRmdPensionSS"), false).getLast();
        money("19440", ss.getSocialSecurityResult().householdBenefit());
        money("16524", ss.getTaxableSocialSecurity());
        var convert = run(plan(route, "singleRmdPensionConvert"), false).getLast();
        money("25000", convert.getRothConversion());
        if (route.startsWith("I04")) {
            money("18863.20", convert.getRequiredMinimumDistribution());
            money("79863.20", receipt(convert).magi());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I02", "I04"})
    void mixedProductsWithSurvivorPension(String route) throws Exception {
        for (boolean primary : List.of(true, false)) {
            for (boolean beneficiary : List.of(true, false)) {
                var plan = plan(route, "all18" + (primary ? "" : "SpouseDies") + (beneficiary ? "Ben" : "Owner"));
                var person = primary ? plan.getHousehold().getPrimaryPerson() : plan.getHousehold().getSpouse();
                person.addIncomeSource(new Pension("Employer", primary ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE,
                        LocalDate.of(2026, 1, 1), null, new BigDecimal("3000"), ZERO, new BigDecimal("1500")));
                var years = run(plan, true);
                money("72000", years.getFirst().getRequiredMinimumDistribution());
                money("90000", years.getFirst().getAdjustedGrossIncome());
                money(beneficiary ? "103405.39" : "92035.59", years.get(1).getRequiredMinimumDistribution());
                for (var year : years) {
                    money("18000", year.getGuaranteedIncome());
                    money("0", receipt(year).tax());
                }
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I02", "I04", "I06"})
    void inactivePensionAndUnsupportedOrigins(String route) throws Exception {
        for (String profile : List.of("single", "positive", "couplePrimaryDiesPensionSurv")) {
            var plan = plan(route, profile);
            var pension = new Pension("Future arrangement", AccountOwnership.PRIMARY, LocalDate.of(2099, 1, 1),
                    null, BigDecimal.TEN, ZERO);
            plan.getHousehold().getPrimaryPerson().addIncomeSource(pension);
            var year = run(plan, profile.equals("positive")).getFirst();
            assertTrue(year.getIncomeSources().stream().noneMatch(s -> s.description().equals(pension.getName())));
            for (var origin : List.of(RetirementIncomeSourceOrigin.INDIVIDUALLY_PURCHASED_CONTRACT,
                    RetirementIncomeSourceOrigin.OTHER_OR_SPECIAL_ARRANGEMENT)) {
                pension.setSourceOrigin(origin);
                var problem = assertThrows(NiitUnsupportedInputException.class, () -> run(plan, false));
                assertTrue(problem.getMessage().contains(pension.getName()), problem::getMessage);
                assertFalse(problem.getMessage().contains("annuity-enabled"));
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I02", "I04", "I06"})
    void pensionMovesMagiAcrossThresholdWithoutIncreasingInvestmentIncome(String route) throws Exception {
        // Same annuity, conversion and Brokerage funding. Only the monthly pension changes.
        for (int monthly : List.of(2999, 3000, 3001, 4000)) {
            var plan = plan(route, "positive");
            plan.getHousehold().getPrimaryPerson().addIncomeSource(new Pension("Employer", AccountOwnership.PRIMARY,
                    LocalDate.of(2026, 1, 1), null, BigDecimal.valueOf(monthly), ZERO));
            plan.setRothConversionRequest(new RothConversionRequest(true, 2030, new BigDecimal("208240"),
                    RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME));
            var niit = receipt(run(plan, true).getFirst());
            money(Integer.toString(214000 + 12 * monthly), niit.magi());
            money("5760", niit.taxableAnnuities());
            money(monthly == 4000 ? "218.88" : monthly == 3001 ? "0.46" : "0", niit.tax());
        }
        var single = plan(route, "single");
        single.getHousehold().getPrimaryPerson().addIncomeSource(new Pension("Large pension", AccountOwnership.PRIMARY,
                LocalDate.of(2026, 1, 1), null, new BigDecimal("20000"), ZERO));
        var niit = receipt(run(single, false).getFirst());
        money("240000", niit.magi());
        money("200000", niit.threshold());
        money("0", niit.tax());
    }

    @ParameterizedTest
    @ValueSource(strings = {"I02", "I04"})
    void pensionAndAnnuityAtFundedJointThreshold(String route) throws Exception {
        for (boolean bounded : List.of(false, true)) {
            var plan = plan(route, bounded ? "positivePension" : "positiveCleanPension");
            var schedule = new RothConversionRequest.Scheduling(1, 2030, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR);
            for (String target : List.of("217799", "217800", "217801", "220000", "250000")) {
                plan.setRothConversionRequest(new RothConversionRequest(true, 2030, ZERO, null,
                        RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET, RothConversionFrequency.ONE_TIME,
                        new BigDecimal(target), schedule));
                var y = run(plan, bounded).getFirst();
                var niit = receipt(y);
                var room = new BigDecimal(target).add(new BigDecimal("32200")).subtract(niit.magi());
                assertTrue(room.abs().compareTo(new BigDecimal("0.01")) <= 0, room::toPlainString);
                money("250000", niit.threshold());
                money("5760", niit.taxableAnnuities());
                money(switch (target) {
                    case "217801" -> "0.04";
                    case "220000" -> "83.60";
                    case "250000" -> "218.88";
                    default -> "0";
                }, niit.tax());
                assertTrue(y.getTaxFundingWithdrawal().signum() > 0);
                assertTrue(y.getAnnualMedicarePremium().compareTo(new BigDecimal("4869.60")) > 0);
                plan.setRothConversionRequest(new RothConversionRequest(true, 2030, y.getRothConversion(), null,
                        RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null, schedule));
                var fixed = run(plan, bounded).getFirst();
                assertEquals(niit, receipt(fixed));
                assertEquals(y.getHouseholdCashSettlement(), fixed.getHouseholdCashSettlement());
            }
        }
    }
}
