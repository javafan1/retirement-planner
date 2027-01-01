package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.*;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxUnavailableException;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import com.daviddunn.retirementplanner.ui.views.CompatibilityLedger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import static com.daviddunn.retirementplanner.domain.projection.EstimatorSuccessionTest.request;
import static com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.FIXED_AMOUNT;
import static com.daviddunn.retirementplanner.domain.roth.RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR;
import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

class DetailedRetirementTest {
    @TempDir Path directory;

    private RetirementPlan plan(String id) throws Exception {
        return CompatibilityFixtures.planForResults(directory, id);
    }

    private static ProjectionExecutionResult run(RetirementPlan plan) {
        if (plan.getIndependentTaxPolicy().options().niitMode()
                == com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.ON) {
            return IndependentTaxProjection.executeFrozen(plan, BasicEstimatedGovernmentRules.captureBundled().rules(),
                    com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules.captureBundled());
        }
        return IndependentTaxProjection.execute(plan, plan.getIndependentTaxPolicy().options()).outcome();
    }

    @ParameterizedTest
    @ValueSource(strings = {"I06-MI-indMI", "I06-MI-singleRmdConvertBroker"})
    void insufficientAssetsCannotProduceAnAcceptedDetailedSettlement(String id) throws Exception {
        var plan = plan(id);
        for (var account : plan.getAccountPortfolio().getAccounts()) {
            if (account.getCurrentBalance().signum() > 0) account.setCurrentBalance(BigDecimal.ONE);
        }
        var before = CompleteProjectionSnapshot.freeze(plan);
        var failure = assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class, run(plan));
        assertEquals(2026, failure.fundingFailure().calendarYear());
        assertTrue(failure.fundingFailure().shortfallAmount().signum() > 0);
        assertTrue(failure.completedYears().isEmpty());
        assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
    }

    @Test
    void strictScheduledConversionUsesTheDetailedDecision() throws Exception {
        var plan = plan("I06-MI-scheduledOwner");
        assertEquals(DetailedRetirementProfile.DIRECT_IRA_DEATH_YEAR,
                DetailedRetirementProfile.select(plan).orElseThrow());
        com.daviddunn.retirementplanner.domain.roth.RothConversionConfiguration
                .validateTransition(plan, plan.getRothConversionRequest());
        var done = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                IndependentTaxProjection.executeFrozen(plan, BasicEstimatedGovernmentRules.captureBundled().rules(),
                        com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules.captureBundled()));
        assertTrue(done.completedYears().stream().anyMatch(y -> y.getRothConversion().signum() > 0));
    }

    @ParameterizedTest
    @ValueSource(strings = {"scheduledOwner", "scheduledBen"})
    void scheduledSurvivor(String profile) throws Exception {
        var plan = plan("I05-MI-" + profile);
        var before = CompleteProjectionSnapshot.freeze(plan);
        var live = assertInstanceOf(ProjectionExecutionResult.Completed.class, run(plan));
        var inputs = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(before,
                BasicEstimatedGovernmentRules.captureBundled(), null);
        var saved = CompleteProjectionSnapshot.captureIndependentTaxPolicy(UUID.randomUUID(), inputs, live, Instant.now());
        assertEquals(4, saved.version());
        assertEquals(9, saved.annual().schemaVersion());
        var years = saved.restoreProjection().getYears();
        assertEquals(2, years.size());
        assertEquals(0, new BigDecimal("40000").compareTo(years.getFirst().getRequiredMinimumDistribution()));
        assertEquals(0, new BigDecimal(profile.endsWith("Ben") ? "42666.67" : "0")
                .compareTo(years.getLast().getRequiredMinimumDistribution()));
        for (var year : years) {
            assertEquals(0, new BigDecimal("20000").compareTo(year.getSpouseRothConversion()));
            assertEquals(0, year.getPrimaryRothConversion().signum());
        }
        assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
    }

    @ParameterizedTest
    @ValueSource(strings = {"couplePrimaryDiesRmdConvertSched", "couplePrimaryDiesRmdConvertSchedBen",
            "coupleSpouseDiesRmdConvertSched", "coupleSpouseDiesRmdConvertSchedBen"})
    void originalRothSuccession(String profile) throws Exception {
        var plan = plan("I05-MI-" + profile);
        var schedule = plan.getRothConversionRequest();
        plan.setRothConversionRequest(null);
        RothConversionConfiguration.validateTransition(plan, schedule);
        plan.setRothConversionRequest(schedule);
        var saved = scheduledSnapshot(plan, 22);
        var history = saved.annual();
        var graph = history.rothSuccession();
        assertEquals(RothSuccessionExecutionEvidence.FEDERAL_IRA_POLICY, graph.policy());
        assertEquals(FederalRetirementIntegration.POLICY, graph.traditionalPolicy());
        assertTrue(graph.transfers().isEmpty());
        assertEquals(1, graph.ownAccounts().size());
        var event = graph.ownAccounts().getFirst();
        boolean primaryDies = profile.contains("PrimaryDies");
        assertEquals(primaryDies ? 2 : 3, event.source().account());
        assertEquals(primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE, event.originalOwner());
        assertEquals(primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY, event.survivor());
        assertEquals(LocalDate.of(2036, 1, 1), event.effectiveDate());
        assertEquals(0, new BigDecimal("50000").compareTo(event.openingPrincipal()));
        assertFalse(saved.inheritancePlanningDisclosure().contains("employer position"));
        assertTrue(saved.inheritancePlanningDisclosure().contains("became owned by " + event.survivor()));
        for (var year : saved.restoreProjection().getYears()) {
            assertEquals(0, new BigDecimal(year.getCalendarYear() == 2034 ? "0" : "25000").compareTo(year.getRothConversion()));
            assertEquals(0, (primaryDies ? year.getPrimaryRothConversion() : year.getSpouseRothConversion()).signum());
            assertEquals(profile.endsWith("Ben") && year.getCalendarYear() >= 2036, year.beneficiaryIraRmd() != null);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "couplePrimaryDiesFullNoBenefitNoPenSchedOwner", "couplePrimaryDiesFullNoBenefitSchedOwner",
            "coupleSpouseDiesFullNoBenefitNoPenSchedBen", "coupleSpouseDiesFullNoBenefitSchedBen"})
    void scheduledIncomeAndJointFunding(String profile) throws Exception {
        var plan = plan("I05-MI-" + profile);
        var saved = scheduledSnapshot(plan, 22);
        var rows = saved.annual().years();
        boolean pensions = !profile.contains("NoPen");
        for (var row : rows) {
            boolean before = row.year() == 2034;
            assertEquals(0, new BigDecimal(before ? "33048" : "18360").compareTo(row.socialSecurity().householdBenefit()));
            var pension = row.sources().stream().filter(s -> s.pension() != null).toList();
            assertEquals(pensions ? 2 : 0, pension.size());
            if (pensions) {
                assertEquals(0, new BigDecimal(before ? "72000" : "54000").compareTo(pension.stream()
                        .map(s -> s.gross()).reduce(ZERO, BigDecimal::add)));
                assertTrue(row.retainedEnding().signum() > 0);
            }
            assertEquals(0, new BigDecimal("100000").compareTo(row.balances().get(2).endingBalance()));
            assertEquals(0, new BigDecimal(pensions ? "100000" : "98178.40").compareTo(row.balances().get(3).endingBalance()));
            assertEquals(0, new BigDecimal(before ? "0" : "25000").compareTo(row.roth()));
        }
    }

    private static CompleteProjectionSnapshot scheduledSnapshot(RetirementPlan plan) {
        return scheduledSnapshot(plan, 9);
    }

    private static CompleteProjectionSnapshot scheduledSnapshot(RetirementPlan plan, int schema) {
        var saved = captureSchedule(plan, schema);
        CompatibilityLedger.verifySuccession(saved);
        return saved;
    }

    private static CompleteProjectionSnapshot captureSchedule(RetirementPlan plan, int schema) {
        var before = CompleteProjectionSnapshot.freeze(plan);
        var inputs = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(before,
                BasicEstimatedGovernmentRules.captureBundled(), plan.getIndependentTaxPolicy().detailedWithoutNiit()
                        ? null : com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules.captureBundled());
        var live = assertInstanceOf(ProjectionExecutionResult.Completed.class, run(plan));
        var saved = CompleteProjectionSnapshot.captureIndependentTaxPolicy(UUID.randomUUID(), inputs, live, Instant.now());
        assertEquals(schema, saved.annual().schemaVersion());
        assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
        return saved;
    }

    @ParameterizedTest
    @EnumSource(RothRmdSchedulingPolicy.class)
    void survivorStatutoryCutoff(RothRmdSchedulingPolicy policy) throws Exception {
        for (boolean paid : List.of(false, true)) {
            for (boolean beneficiary : List.of(false, true)) {
                var plan = MixedFederalRestorationTest.scheduledIra(!beneficiary, beneficiary, false, 1965, "246000");
                plan.setIndependentTaxPolicy(plan("I05-MI-scheduledOwner").getIndependentTaxPolicy());
                plan.setPlanningAssumptions(plan.getPlanningAssumptions().withStateTaxAssumptions(StateTaxAssumptions.michigan()));
                if (paid) {
                    var survivor = plan.getAccountPortfolio().getAccounts().get(1);
                    survivor.setCurrentBalance(new BigDecimal("236000"));
                    survivor.setOpeningRmdAccountData(new OpeningRmdAccountData(2040, new BigDecimal("246000"),
                            new BigDecimal("10000")));
                }
                plan.setRothConversionRequest(request(FIXED_AMOUNT, "20000", policy, false, 2040));
                var years = scheduledSnapshot(plan).restoreProjection().getYears();
                var first = years.getFirst();
                assertEquals(0, new BigDecimal("50000").compareTo(first.getRequiredMinimumDistribution()));
                assertEquals(0, new BigDecimal(paid ? "10000" : "0").compareTo(first.getRmdDistributedBeforeProjection()));
                assertEquals(0, new BigDecimal(paid ? "40000" : "50000").compareTo(first.getRmdDistributedInProjection()));
                for (var year : years) {
                    assertEquals(0, new BigDecimal(policy == CONTINUE_THROUGH_END_YEAR ? "20000" : "0")
                            .compareTo(year.getRothConversion()));
                }
            }
        }
    }

    @ParameterizedTest
    @EnumSource(value = RothConversionStrategy.class, mode = EnumSource.Mode.EXCLUDE, names = "FIXED_AMOUNT")
    void scheduledFundedTargets(RothConversionStrategy strategy) throws Exception {
        for (boolean primaryDies : List.of(true, false)) {
            var plan = EstimatorSuccessionTest.fill(primaryDies, AccountType.TRADITIONAL_IRA, strategy);
            var deceased = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
            var portfolio = plan.getAccountPortfolio();
            portfolio.getAccounts().stream().filter(a -> a.getType() == AccountType.ROTH_IRA
                    && a.getOwnership() == deceased).toList().forEach(portfolio::removeAccount);
            plan.setIndependentTaxPolicy(plan("I05-MI-scheduledOwner").getIndependentTaxPolicy());
            var saved = scheduledSnapshot(plan);
            var years = saved.restoreProjection().getYears();
            assertEquals(0, years.getFirst().getRothConversion().signum());
            var next = years.getLast();
            var target = new BigDecimal(switch (strategy) {
                case FILL_12_PERCENT_BRACKET -> "50400";
                case FILL_22_PERCENT_BRACKET -> "105700";
                case FILL_24_PERCENT_BRACKET -> "201775";
                case CUSTOM_TAXABLE_INCOME_TARGET -> "120000";
                default -> throw new AssertionError(strategy);
            });
            assertTrue(target.subtract(next.getFederalTaxableIncome()).abs().compareTo(new BigDecimal(".01")) <= 0);
            assertEquals(strategy != RothConversionStrategy.FILL_12_PERCENT_BRACKET,
                    next.getAnnualMedicarePremium().compareTo(new BigDecimal("2434.80")) > 0);
            assertTrue(next.getTaxFundingWithdrawal().signum() > 0);
            assertTrue(next.getStateIncomeTax().signum() > 0);
            assertEquals(0, next.getMichiganRetirementDeduction().signum());
            var receipts = next.getIncomeSources().stream().filter(s -> s.account().isPresent()).toList();
            assertEquals(3, receipts.size());
            assertTrue(receipts.stream().allMatch(s -> s.account().orElseThrow().owner() == deceased
                    && s.owner().orElseThrow() != deceased
                    && (s.successorConversion().isPresent() || s.successorOrdinary().isPresent())));
            assertTrue(receipts.stream().anyMatch(s -> s.successorConversion().isPresent()
                    && s.destination().orElseThrow().owner() == s.owner().orElseThrow()));
            assertTrue(saved.annual().years().getLast().state().michigan().decisions().stream()
                    .allMatch(d -> d.reason().equals("SUCCESSOR_RETIREMENT_QUALIFICATION_UNAVAILABLE")));
            plan.setRothConversionRequest(request(FIXED_AMOUNT, next.getRothConversion().toPlainString(),
                    CONTINUE_THROUGH_END_YEAR, true, 2041));
            // Frozen replays have separate account identities. Compare every retained occurrence and receipt.
            var fixed = scheduledSnapshot(plan);
            assertEquals(saved.annual(), fixed.annual());
        }
    }

    @Test
    void scheduledCapacityAndRefusals() throws Exception {
        var owner = plan("I05null-MI-scheduledOwner");
        var successor = request(FIXED_AMOUNT, "60000", CONTINUE_THROUGH_END_YEAR, true, 2040);
        owner.setRothConversionRequest(null);
        assertTrue(RothConversionConfiguration.scheduling(owner, false).survivorIra());
        RothConversionConfiguration.validateTransition(owner, successor);
        owner.setRothConversionRequest(successor);
        var mixed = scheduledSnapshot(owner).restoreProjection().getYears().getLast();
        var transfers = mixed.getIncomeSources().stream().filter(s -> s.destination().isPresent()).toList();
        assertEquals(2, transfers.size());
        assertEquals(0, new BigDecimal("40000").compareTo(transfers.getFirst().grossAmount()));
        assertTrue(transfers.getFirst().successorConversion().isEmpty());
        assertEquals(0, new BigDecimal("20000").compareTo(transfers.getLast().grossAmount()));
        assertTrue(transfers.getLast().successorConversion().isPresent());
        assertEquals(0, new BigDecimal("40000").compareTo(mixed.getMichiganRetirementDeduction()));

        owner.setRothConversionRequest(request(FIXED_AMOUNT, "120000", CONTINUE_THROUGH_END_YEAR, true, 2040));
        var death = scheduledSnapshot(owner).restoreProjection().getYears().getFirst();
        assertEquals(0, new BigDecimal("20000").compareTo(death.getRothConversionShortfall()));
        assertEquals(0, new BigDecimal("140000").compareTo(death.getAdjustedGrossIncome()));
        assertEquals(0, new BigDecimal("768000").compareTo(death.getEndingAccountSnapshots().getFirst().getEndingBalance()));
        var ben = plan("I05bas-MI-scheduledBen");
        ben.setRothConversionRequest(request(FIXED_AMOUNT, "60000", CONTINUE_THROUGH_END_YEAR, false, 2040));
        var last = scheduledSnapshot(ben).restoreProjection().getYears().getLast();
        assertEquals(0, new BigDecimal("20000").compareTo(last.getRothConversionShortfall()));
        assertTrue(last.beneficiaryIraRmd().requiredAmount().signum() > 0);
        ben.setRothConversionRequest(successor);
        assertThrows(SpousalIraRmdUnavailable.class, () -> run(ben));
        owner.getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(null);
        assertThrows(SpousalIraRmdUnavailable.class, () -> run(owner));
        var missing = plan("I05-TX-scheduledOwner");
        var portfolio = missing.getAccountPortfolio();
        portfolio.removeAccount(portfolio.getAccounts().getLast());
        assertFalse(RothConversionConfiguration.scheduling(missing, false).supported());
        portfolio.addAccount(new RothIRA("Wrong owner", AccountOwnership.PRIMARY, BigDecimal.ONE));
        assertFalse(RothConversionConfiguration.scheduling(missing, false).supported());
        var locked = plan("I05-MI-scheduledOwner");
        var date = LocalDate.of(2040, 1, 1);
        locked.getHousehold().addExpense(new Expense("Beyond living funds", new BigDecimal("400000"),
                GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
        assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class, run(locked));
        var invalid = plan("I05-MI-scheduledOwner");
        invalid.getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(
                new OpeningRmdAccountData(2040, new BigDecimal("808000"), BigDecimal.ONE, true));
        assertThrows(SpousalIraRmdUnavailable.class, () -> run(invalid));
        var young = MixedFederalRestorationTest.scheduledIra(true, false, false, 1982, "0");
        young.setIndependentTaxPolicy(locked.getIndependentTaxPolicy());
        young.setRothConversionRequest(successor);
        var refusal = assertThrows(SpousalIraRmdUnavailable.class, () -> run(young));
        assertTrue(refusal.getMessage().contains("Joint and Last Survivor Table"), refusal::getMessage);
        var full = scheduledSnapshot(plan("I05-MI-coupleSpouseDiesFullSchedBen"), 22);
        var paymentYear = full.annual().years().get(1);
        assertEquals(0, new BigDecimal("120931.20").compareTo(paymentYear.agi()));
        assertEquals(0, new BigDecimal("45325.20").compareTo(paymentYear.michiganDeduction()));
        for (var id : List.of("I05-MI-couplePrimaryDiesRmdConvert", "I06-MI-couplePrimaryDiesRmdConvert")) {
            assertTrue(DetailedRetirementProfile.select(plan(id)).isEmpty(), id);
        }
    }

    @ParameterizedTest
    @EnumSource(RothRmdSchedulingPolicy.class)
    void originalRothCutoffAndGrowth(RothRmdSchedulingPolicy policy) throws Exception {
        for (var profile : List.of("couplePrimaryDiesRmdConvertSchedGrow", "coupleSpouseDiesRmdConvertSchedGrowBen")) {
            var plan = plan("I05-MI-" + profile);
            plan.setRothConversionRequest(request(FIXED_AMOUNT, "25000", policy, false, 2035));
            var saved = captureSchedule(plan, 22);
            var ownership = saved.annual().rothSuccession().ownAccounts().getFirst();
            var prior = saved.annual().years().get(1).balances().get(ownership.source().account());
            assertEquals(0, prior.endingBalance().compareTo(ownership.openingPrincipal()));
            assertEquals(new BigDecimal("54080.00"), ownership.openingPrincipal().setScale(2, java.math.RoundingMode.HALF_UP));
            assertEquals(4, saved.restoreProjection().getYears().size());
            assertTrue(CompatibilityLedger.capture(saved).observation().contains("Survivor ownership effective 2036-01-01"));
            for (var row : saved.annual().years().subList(1, 4)) {
                assertTrue(row.rmdDuring().signum() > 0);
                assertEquals(0, new BigDecimal(policy == CONTINUE_THROUGH_END_YEAR ? "25000" : "0")
                        .compareTo(row.roth()));
                assertEquals(0, row.requestedRoth().compareTo(row.roth()));
            }
        }
    }

    @ParameterizedTest
    @EnumSource(value = RothConversionStrategy.class, mode = EnumSource.Mode.EXCLUDE, names = "FIXED_AMOUNT")
    void originalRothFundedTargets(RothConversionStrategy strategy) throws Exception {
        for (String route : List.of("I05", "I06")) {
            checkFundedTargets(strategy, route);
        }
    }

    @ParameterizedTest
    @EnumSource(value = RothConversionStrategy.class, mode = EnumSource.Mode.EXCLUDE, names = "FIXED_AMOUNT")
    void mixedSchedulesKeepBrokerageLimitsThroughBracketTrials(RothConversionStrategy strategy) throws Exception {
        for (var profile : List.of("couplePrimaryDiesFullNoBenefitSchedOwner", "coupleSpouseDiesFullNoBenefitSchedBen")) {
            var plan = plan("I06-MI-" + profile);
            plan.setRothConversionRequest(request(strategy, "120000", CONTINUE_THROUGH_END_YEAR, false, 2037));
            var saved = scheduledSnapshot(plan, 22);
            for (var year : saved.annual().years()) {
                assertTrue(year.sources().stream().anyMatch(source -> source.niit() != null
                        && source.niit().boundedExclusions().brokerage()));
            }
            var last = saved.annual().years().getLast();
            var amount = last.roth();
            if (strategy == RothConversionStrategy.FILL_12_PERCENT_BRACKET
                    || strategy == RothConversionStrategy.FILL_22_PERCENT_BRACKET && profile.endsWith("Ben")) {
                assertEquals(0, amount.signum());
            } else {
                assertTrue(amount.signum() > 0);
                plan.setRothConversionRequest(request(FIXED_AMOUNT, amount.toPlainString(),
                        CONTINUE_THROUGH_END_YEAR, false, 2037));
                assertEquals(saved.annual(), scheduledSnapshot(plan, 22).annual());
            }
        }
    }

    private void checkFundedTargets(RothConversionStrategy strategy, String route) throws Exception {
        for (var direction : List.of("Primary", "Spouse")) {
            var plan = plan(route + "-MI-couple" + direction + "DiesRmdConvertSched");
            var date = LocalDate.of(2037, 1, 1);
            plan.getHousehold().addExpense(new Expense("Additional spending", new BigDecimal("10000"),
                    GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
            plan.setRothConversionRequest(request(strategy, "120000", CONTINUE_THROUGH_END_YEAR, false, 2037));
            var saved = scheduledSnapshot(plan, 22);
            var year = saved.restoreProjection().getYears().getLast();
            var target = new BigDecimal(switch (strategy) {
                case FILL_12_PERCENT_BRACKET -> "50400";
                case FILL_22_PERCENT_BRACKET -> "105700";
                case FILL_24_PERCENT_BRACKET -> "201775";
                case CUSTOM_TAXABLE_INCOME_TARGET -> "120000";
                default -> throw new AssertionError(strategy);
            });
            assertTrue(target.subtract(year.getFederalTaxableIncome()).abs().compareTo(new BigDecimal(".01")) <= 0);
            assertTrue(year.getTaxFundingWithdrawal().signum() > 0);
            assertTrue(year.getRothConversion().signum() > 0);
            plan.setRothConversionRequest(request(FIXED_AMOUNT, year.getRothConversion().toPlainString(),
                    CONTINUE_THROUGH_END_YEAR, false, 2037));
            assertEquals(saved.annual(), scheduledSnapshot(plan, 22).annual());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"couplePrimaryDiesFullSchedOwner", "coupleSpouseDiesFullSchedBen"})
    void scheduledBenefit(String profile) throws Exception {
        var plan = plan("I05-MI-" + profile);
        var paid = scheduledSnapshot(plan, 22).annual();
        plan.setConditionalBenefits(List.of());
        var control = scheduledSnapshot(plan, 22).annual();
        assertEquals(control.years().getFirst(), paid.years().getFirst());
        assertEquals(control.rothSuccession(), paid.rothSuccession());
        for (int i = 1; i < 4; i++) {
            var row = paid.years().get(i);
            var prior = control.years().get(i);
            assertEquals(0, new BigDecimal("78360").compareTo(row.income()));
            assertEquals(0, new BigDecimal("15606").compareTo(row.taxableSocialSecurity()));
            assertEquals(0, new BigDecimal("6000").compareTo(row.agi().subtract(prior.agi())));
            assertEquals(prior.michiganDeduction(), row.michiganDeduction());
            assertEquals(prior.rmd(), row.rmd());
            assertEquals(prior.roth(), row.roth());
            assertEquals(0, new BigDecimal("255").compareTo(row.stateTax().subtract(prior.stateTax())));
            var delta = new BigDecimal("6000").subtract(row.federalTax().subtract(prior.federalTax()))
                    .subtract(row.stateTax().subtract(prior.stateTax()))
                    .subtract(row.medicare().total().subtract(prior.medicare().total()));
            assertEquals(0, delta.compareTo(row.settlement().retainedHouseholdSurplus()
                    .subtract(prior.settlement().retainedHouseholdSurplus())));
        }
    }

    @Test
    void scheduledBenefitRestrictions() throws Exception {
        for (var profile : List.of("FullNoPenSched", "FullLumpSched", "FullLifeSched", "FullOwner",
                "RmdConvertCondDeathSched", "FullSched", "FullNoBenefitSched")) {
            var plan = plan("I05-MI-couplePrimaryDies" + profile);
            if (profile.equals("FullSched")) {
                var schedule = plan.getRothConversionRequest();
                plan.setRothConversionRequest(new RothConversionRequest(true, 2035, schedule.getAnnualAmount(),
                        null, FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null,
                        new RothConversionRequest.Scheduling(1, 2035, CONTINUE_THROUGH_END_YEAR)));
                assertTrue(DetailedRetirementProfile.select(plan).isEmpty());
                plan.setRothConversionRequest(request(RothConversionStrategy.FILL_22_PERCENT_BRACKET, "0",
                        CONTINUE_THROUGH_END_YEAR, false, 2035));
            } else if (profile.equals("FullNoBenefitSched")) {
                plan.setConditionalBenefits(plan("I05-MI-couplePrimaryDiesCondDate").getConditionalBenefits());
            }
            assertTrue(DetailedRetirementProfile.select(plan).isEmpty(), profile);
        }
    }

    @ParameterizedTest
    @EnumSource(WithdrawalStrategyType.class)
    void scheduledBenefitFunding(WithdrawalStrategyType order) throws Exception {
        var plan = plan("I05-MI-couplePrimaryDiesFullSchedOwner");
        var a = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(a.getEconomicAssumptions(), a.getTaxAssumptions(),
                new WithdrawalAssumptions(order), a.getDeathScenarioAssumptions(), a.getProjectionLengthYears(),
                a.getProjectionStartDate(), a.getStateTaxAssumptions()));
        plan.getAccountPortfolio().getAccounts().get(3).setCurrentBalance(new BigDecimal("10000"));
        var date = LocalDate.of(2035, 1, 1);
        plan.getHousehold().addExpense(new Expense("Survivor spending", new BigDecimal("131000"),
                GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
        var row = scheduledSnapshot(plan, 22).annual().years().get(1);
        assertEquals(0, new BigDecimal("78360").compareTo(row.income()));
        assertEquals(0, new BigDecimal("20325.20").compareTo(row.rmd()));
        assertEquals(0, new BigDecimal("25000").compareTo(row.spouseRoth()));
        assertEquals(0, row.retainedEnding().signum());
        assertTrue(row.taxFunding().signum() > 0);
        var draws = row.sources().stream().filter(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING).toList();
        assertTrue(draws.stream().allMatch(s -> s.owner() == AccountOwnership.SPOUSE));
        assertEquals(0, row.taxFunding().compareTo(draws.stream().map(s -> s.gross()).reduce(ZERO, BigDecimal::add)));
        if (order == WithdrawalStrategyType.TAXABLE_FIRST) {
            assertEquals(List.of(3, 2), draws.stream().map(s -> s.account().account()).toList());
            assertNull(draws.getLast().taxable());
            assertEquals(0, row.balances().get(3).endingBalance().signum());
            assertEquals(0, new BigDecimal("100000").subtract(draws.getLast().gross())
                    .compareTo(row.balances().get(2).endingBalance()));
        } else {
            assertEquals(List.of(1), draws.stream().map(s -> s.account().account()).toList());
            assertEquals(0, row.taxFunding().compareTo(draws.getFirst().taxable()));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I05", "I06"})
    void originalRothRestrictionsAndShortfall(String route) throws Exception {
        var missing = plan(route + "-MI-couplePrimaryDiesRmdConvertSched");
        var portfolio = missing.getAccountPortfolio();
        portfolio.removeAccount(portfolio.getAccounts().getLast());
        assertFalse(RothConversionConfiguration.scheduling(missing, false).supported());
        portfolio.addAccount(new RothIRA("Decedent only", AccountOwnership.PRIMARY, BigDecimal.TEN));
        assertFalse(RothConversionConfiguration.scheduling(missing, false).supported());
        var empty = plan(route + "-MI-couplePrimaryDiesRmdConvertSched");
        empty.getAccountPortfolio().getAccounts().get(2).setCurrentBalance(ZERO);
        assertTrue(DetailedRetirementProfile.select(empty).isEmpty());
        var locked = plan(route + "-MI-couplePrimaryDiesRmdConvertSched");
        var date = LocalDate.of(2035, 1, 1);
        locked.getHousehold().addExpense(new Expense("Beyond living funds", new BigDecimal("560000"),
                GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
        assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class, run(locked));
        for (var profile : List.of("couplePrimaryDiesRmdConvertSched", "couplePrimaryDiesRmdConvertSchedBen")) {
            var plan = plan(route + "-MI-" + profile);
            plan.getAccountPortfolio().getAccounts().get(1).setCurrentBalance(new BigDecimal("100000"));
            plan.setRothConversionRequest(request(FIXED_AMOUNT, "150000", CONTINUE_THROUGH_END_YEAR, false, 2037));
            var original = scheduledSnapshot(plan, 22).restoreProjection().getYears().getLast();
            assertTrue(original.getRothConversionShortfall().signum() > 0);
            assertEquals(0, new BigDecimal("150000").compareTo(original.getRothConversion().add(original.getRothConversionShortfall())));
            assertEquals(0, original.getIncomeSources().stream().filter(s -> s.modeledTaxableAmount().isPresent())
                    .map(s -> s.modeledTaxableAmount().orElseThrow()).reduce(ZERO, BigDecimal::add).compareTo(original.getAdjustedGrossIncome()));
            plan.setRothConversionRequest(request(FIXED_AMOUNT, "150000", CONTINUE_THROUGH_END_YEAR, true, 2037));
            if (profile.endsWith("Ben")) {
                assertThrows(SpousalIraRmdUnavailable.class, () -> run(plan));
            } else {
                var next = scheduledSnapshot(plan, 22).restoreProjection().getYears().getLast();
                var receipts = next.getIncomeSources().stream().filter(s -> s.destination().isPresent()).toList();
                assertEquals(2, receipts.size());
                assertTrue(receipts.getFirst().successorConversion().isEmpty());
                assertTrue(receipts.getLast().successorConversion().isPresent());
                assertEquals(0, receipts.getFirst().grossAmount().compareTo(next.getMichiganRetirementDeduction()));
                assertEquals(0, next.getRothConversionShortfall().signum());
            }
        }
        for (var state : List.of("IA", "PA")) {
            var broker = plan(route + "-" + state + "-couplePrimaryDiesFullNoBenefitNoPenSchedOwner");
            broker.getAccountPortfolio().getAccounts().get(3).setCurrentBalance(ZERO);
            var refusal = assertThrows(StateTaxUnavailableException.class, () -> run(broker));
            assertTrue(refusal.getMessage().contains("MISSING_DISTRIBUTION_BASIS"), refusal::getMessage);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"couplePrimaryDiesRmdConvertSched", "couplePrimaryDiesRmdConvertSchedBen"})
    void successorRothCashHasNoMinimumOrTax(String profile) throws Exception {
        var plan = plan("I05-MI-" + profile);
        var positions = plan.getAccountPortfolio().getAccounts();
        positions.get(0).setCurrentBalance(new BigDecimal("100000"));
        positions.get(1).setCurrentBalance(new BigDecimal("100000"));
        var date = LocalDate.of(2037, 1, 1);
        plan.getHousehold().addExpense(new Expense("Draw successor Roth", new BigDecimal("40000"),
                GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
        var saved = scheduledSnapshot(plan, 22);
        var event = saved.annual().rothSuccession().ownAccounts().getFirst();
        var last = saved.annual().years().getLast();
        var cash = last.sources().stream().filter(s -> event.source().equals(s.account())).toList();
        assertFalse(cash.isEmpty());
        for (var source : cash) {
            assertEquals(IncomeSourceAttribution.Kind.ORDINARY_RETIREMENT_WITHDRAWAL, source.kind());
            assertEquals("MODELED_SPOUSAL_ROTH_IRA_OWNER_V1", source.successorOrdinaryTreatment().name());
            assertEquals(AccountOwnership.SPOUSE, source.owner());
            assertEquals(0, source.taxable().signum());
            assertNull(source.destination());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"couplePrimaryDiesFullNoBenefitNoPenSchedOwner", "coupleSpouseDiesFullNoBenefitNoPenSchedBen"})
    void jointCashThenUnknownBasisBrokerage(String profile) throws Exception {
        var plan = plan("I05-MI-" + profile);
        var checking = plan.getAccountPortfolio().getAccounts().get(3);
        checking.setCurrentBalance(new BigDecimal("10000"));
        var date = LocalDate.of(2035, 1, 1);
        plan.getHousehold().addExpense(new Expense("Survivor needs cash", new BigDecimal("13000"),
                GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
        var saved = scheduledSnapshot(plan, 22);
        var row = saved.annual().years().get(1);
        var owner = profile.contains("PrimaryDies") ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var receipts = row.sources().stream().filter(s -> s.kind() == IncomeSourceAttribution.Kind.ORDINARY_WITHDRAWAL).toList();
        assertEquals(3, receipts.size(), receipts::toString);
        assertEquals(3, receipts.getFirst().account().account());
        assertEquals(IncomeSourceAttribution.Purpose.CASH_FLOW, receipts.getFirst().purpose());
        assertEquals(0, new BigDecimal("6749.60").compareTo(receipts.getFirst().gross()));
        assertEquals(3, receipts.get(1).account().account());
        assertEquals(IncomeSourceAttribution.Purpose.TAX_FUNDING, receipts.get(1).purpose());
        assertEquals(0, new BigDecimal("1428.80").compareTo(receipts.get(1).gross()));
        assertEquals(0, row.taxFunding().compareTo(receipts.get(1).gross().add(receipts.getLast().gross())));
        assertEquals(2, receipts.getLast().account().account());
        assertEquals(IncomeSourceAttribution.Purpose.TAX_FUNDING, receipts.getLast().purpose());
        assertTrue(receipts.stream().allMatch(s -> s.owner() == owner));
        assertNull(receipts.getLast().taxable());
        assertEquals(0, row.balances().get(3).endingBalance().signum());
        assertEquals(0, new BigDecimal("100000").subtract(receipts.getLast().gross())
                .compareTo(row.balances().get(2).endingBalance()));
        assertTrue(saved.independentTaxDisclosure().contains("Brokerage basis is unknown"));
    }

    @Test
    void directEventAndRecipientAreIndependent() throws Exception {
        var plan = plan("I05-MI-coupleSpouseDiesCondDateToSpouse");
        var rows = scheduledSnapshot(plan, 8).annual().years();
        assertEquals(0, new BigDecimal("6000").compareTo(rows.getFirst().income()));
        assertTrue(rows.getFirst().sources().stream().anyMatch(s -> s.conditionalBenefit() != null
                && s.owner() == AccountOwnership.SPOUSE));
        assertTrue(rows.stream().skip(1).allMatch(row -> row.income().signum() == 0));
        plan.setConditionalBenefits(plan("I05-MI-couplePrimaryDiesCondDeath").getConditionalBenefits());
        var noEvent = scheduledSnapshot(plan, 8).annual().years();
        assertTrue(noEvent.stream().allMatch(row -> row.income().signum() == 0
                && row.sources().stream().noneMatch(s -> s.conditionalBenefit() != null)));
    }

    @ParameterizedTest
    @EnumSource(WithdrawalStrategyType.class)
    void directTaxableBoundaries(WithdrawalStrategyType order) throws Exception {
        for (var profile : List.of("PrimaryDiesCondAge", "PrimaryDiesCondLump", "PrimaryDiesCondDeathBroker",
                "PrimaryDiesRmdCondDeath", "SpouseDiesPensionCondDeath", "PrimaryDiesCondDeathConvertSched")) {
            assertTrue(DetailedRetirementProfile.select(plan("I05-MI-couple" + profile)).isEmpty(), profile);
        }
        var first = plan("I05-MI-couplePrimaryDiesCondDate");
        var assumptions = first.getPlanningAssumptions();
        first.setPlanningAssumptions(new PlanningAssumptions(assumptions.getEconomicAssumptions(),
                assumptions.getTaxAssumptions(), new WithdrawalAssumptions(order), assumptions.getDeathScenarioAssumptions(),
                4, LocalDate.of(2026, 7, 1), assumptions.getStateTaxAssumptions()));
        var opening = scheduledSnapshot(first, 8).annual().years().getFirst();
        assertEquals(0, new BigDecimal("3000").compareTo(opening.income()));
        assertEquals(0, opening.taxFunding().signum());
        var other = plan("I05-MI-couplePrimaryDiesCondDeath");
        first.setConditionalBenefits(List.of(first.getConditionalBenefits().getFirst(), other.getConditionalBenefits().getFirst()));
        assertTrue(DetailedRetirementProfile.select(first).isEmpty());
        other.getAccountPortfolio().getAccounts().getLast().setCurrentBalance(BigDecimal.ONE);
        assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class, run(other));
    }

    @Test
    void directIncomeSafeguards() throws Exception {
        for (var suffix : List.of("PensionSurv", "CondLife", "Broker")) {
            var locked = plan("I05null-TX-couplePrimaryDies" + suffix);
            for (var account : locked.getAccountPortfolio().getAccounts()) {
                if (account.getOwnership() != AccountOwnership.PRIMARY) account.setCurrentBalance(BigDecimal.ONE);
            }
            assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class, run(locked));
            locked.setRothConversionRequest(plan("I05-TX-singleConvert").getRothConversionRequest());
            assertTrue(DetailedRetirementProfile.select(locked).isEmpty());
        }
        for (var suffix : List.of("PensionBroker", "CondLifeBroker", "RmdPensionSurv")) {
            assertTrue(DetailedRetirementProfile.select(plan("I05null-TX-couplePrimaryDies" + suffix)).isEmpty());
        }
        for (var suffix : List.of("CondDate", "CondDeath")) {
            var saved = scheduledSnapshot(plan("I05null-TX-couplePrimaryDies" + suffix), 8);
            var rows = saved.annual().years();
            assertEquals(0, new BigDecimal("6000").compareTo(rows.get(suffix.equals("CondDate") ? 0 : 1).income()));
            assertTrue(rows.stream().allMatch(row -> row.stateTax().signum() == 0 && row.taxFunding().signum() > 0));
        }
        var young = plan("I05null-TX-couplePrimaryDiesYoungCondLife");
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class, run(young));
        assertTrue(result.completedYears().get(2).getIncomeSources().stream().anyMatch(s -> s.successorOrdinary().isPresent()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"couplePrimaryDiesPension", "couplePrimaryDiesPensionSurv",
            "coupleSpouseDiesBothPensionSurv", "couplePrimaryDiesCondLife", "couplePrimaryDiesBroker"})
    void directIncomeSuccession(String profile) throws Exception {
        var plan = plan("I05-MI-" + profile);
        var before = CompleteProjectionSnapshot.freeze(plan);
        var live = assertInstanceOf(ProjectionExecutionResult.Completed.class, run(plan));
        var inputs = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(before,
                BasicEstimatedGovernmentRules.captureBundled(), null);
        var saved = CompleteProjectionSnapshot.captureIndependentTaxPolicy(UUID.randomUUID(), inputs, live, Instant.now());
        assertEquals(4, saved.version());
        assertEquals(8, saved.annual().schemaVersion());
        assertTrue(saved.usesFrozenFederalOwnershipForReporting());
        assertEquals(4, saved.restoreProjection().getYears().size());
        assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
    }

    @ParameterizedTest
    @ValueSource(strings = {"couplePrimaryDiesYoung", "couplePrimaryDiesRmd", "couplePrimaryDiesRmdBen",
            "coupleSpouseDiesRmdBen", "coupleSpouseDiesRmdPost"})
    void directIraSuccessionUsesIndependentAuthority(String profile) throws Exception {
        var plan = plan("I05-MI-" + profile);
        var before = CompleteProjectionSnapshot.freeze(plan);
        var live = assertInstanceOf(ProjectionExecutionResult.Completed.class, run(plan));
        var inputs = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(before,
                BasicEstimatedGovernmentRules.captureBundled(), null);
        var saved = CompleteProjectionSnapshot.captureIndependentTaxPolicy(UUID.randomUUID(), inputs, live, Instant.now());
        boolean young = profile.endsWith("Young");
        assertEquals(4, saved.version());
        assertEquals(young ? 8 : 9, saved.annual().schemaVersion());
        assertTrue(saved.usesFrozenFederalOwnershipForReporting());
        assertEquals(young, saved.appliesOwnerAccessibleSuccessors());
        CompatibilityLedger.verifySuccession(saved);
        var years = saved.restoreProjection().getYears();
        int death = plan.getPlanningAssumptions().getDeathScenarioAssumptions().getDeathYear();
        var deceased = profile.contains("PrimaryDies") ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var deathYear = years.stream().filter(y -> y.getCalendarYear() == death).findFirst().orElseThrow();
        assertTrue(deathYear.getIncomeSources().stream().noneMatch(source ->
                source.account().filter(account -> account.owner() == deceased).isPresent()));
        assertEquals(young, deathYear.getRequiredMinimumDistribution().signum() == 0);
        var first = years.get(years.indexOf(deathYear) + 1);
        if (young) {
            var debits = first.getIncomeSources().stream().filter(s -> s.successorOrdinary().isPresent()).toList();
            assertEquals(List.of(IncomeSourceAttribution.Purpose.CASH_FLOW, IncomeSourceAttribution.Purpose.TAX_FUNDING),
                    debits.stream().map(IncomeSourceAttribution::purpose).toList());
            assertTrue(debits.stream().allMatch(s -> s.account().orElseThrow().owner() == deceased
                    && s.owner().orElseThrow() == AccountOwnership.SPOUSE));
            assertEquals(0, first.getRequiredMinimumDistribution().signum());
        } else if (profile.endsWith("Ben")) {
            assertEquals(death + 1, first.beneficiaryIraRmd().firstDistributionYear());
        } else {
            assertNull(first.beneficiaryIraRmd());
        }
        assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
    }

    @ParameterizedTest
    @ValueSource(strings = {"KY", "GA", "OK", "MS", "AL"})
    void trialAndFinalTaxDrawsUseActiveRecipientForEachElection(String code) throws Exception {
        for (var suffix : List.of("Young", "YoungBen")) {
            var plan = plan("I05null-" + code + "-couplePrimaryDies" + suffix);
            var live = assertInstanceOf(ProjectionExecutionResult.Completed.class, run(plan));
            var year = live.completedYears().get(2);
            assertTrue(year.getTaxFundingWithdrawal().signum() > 0);
            var funding = year.getIncomeSources().stream()
                    .filter(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING).toList();
            assertEquals(1, funding.size());
            var receipt = funding.getFirst();
            assertTrue(receipt.successorOrdinary().isPresent());
            assertEquals(AccountOwnership.PRIMARY, receipt.account().orElseThrow().owner());
            assertEquals(AccountOwnership.SPOUSE, receipt.owner().orElseThrow());
            assertEquals(0, year.getTaxFundingWithdrawal().compareTo(receipt.grossAmount()));
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void emptyEmployerPositionsDoNotEstablishExpandedExecution(boolean roth) throws Exception {
        var plan = plan("I05null-TX-all18Owner");
        assertEquals(DetailedRetirementProfile.EXPANDED_SUCCESSION, DetailedRetirementProfile.select(plan).orElseThrow());
        for (var account : plan.getAccountPortfolio().getAccounts()) {
            if (roth ? account.getType().isRothEmployerPlan() : account.getType().isPretaxEmployerPlan()) {
                account.setCurrentBalance(ZERO);
                account.setOpeningRmdAccountData(null);
            }
        }
        assertTrue(DetailedRetirementProfile.select(plan).isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> run(plan));
    }

    @Test
    void directIrasRequireEvidenceAndDoNotAuthorizeConversionsOrDeathYearSpending() throws Exception {
        var missing = plan("I05null-TX-couplePrimaryDiesRmd");
        missing.setPlanningAssumptions(missing.getPlanningAssumptions().withEconomicAssumptions(
                new EconomicAssumptions(ZERO, ZERO, ZERO, ZERO)));
        assertEquals(SpousalIraRmdUnavailable.Reason.FEDERAL_EVIDENCE_REQUIRED,
                assertThrows(SpousalIraRmdUnavailable.class, () -> run(missing)).reason());

        var locked = plan("I05null-TX-couplePrimaryDiesYoung");
        locked.getAccountPortfolio().getAccounts().getLast().setCurrentBalance(BigDecimal.ONE);
        assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class, run(locked));

        var unsupported = plan("I05null-TX-couplePrimaryDiesYoung");
        unsupported.setRothConversionRequest(plan("I05-TX-singleConvert").getRothConversionRequest());
        assertTrue(DetailedRetirementProfile.select(unsupported).isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> run(unsupported));

        var opening = plan("I05null-TX-coupleSpouseDiesRmdPost");
        opening.getAccountPortfolio().getAccounts().getLast().setOpeningRmdAccountData(
                new OpeningRmdAccountData(2034, new BigDecimal("500000"), BigDecimal.ONE));
        assertTrue(DetailedRetirementProfile.select(opening).isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> run(opening));
    }

    @Test
    void noElectionOrIncompletePriorBalanceCannotEstablishAuthority() throws Exception {
        var missing = plan("I05null-AZ-missingElection");
        var election = assertThrows(SpousalIraRmdUnavailable.class, () -> run(missing));
        assertEquals(SpousalIraRmdUnavailable.Reason.FEDERAL_EVIDENCE_REQUIRED, election.reason());

        var expanded = plan("I05bas-TX-all18Ben");
        var contract = expanded.getAccountPortfolio().getAccounts().get(4);
        assertEquals(AccountType.TRADITIONAL_403B, contract.getType());
        contract.setOpeningRmdAccountData(new OpeningRmdAccountData(2040, BigDecimal.ONE, ZERO, true));
        assertEquals(SpousalIraRmdUnavailable.Reason.INCOMPATIBLE_ACCOUNT_HISTORY,
                assertThrows(SpousalIraRmdUnavailable.class, () -> run(expanded)).reason());
        contract.setOpeningRmdAccountData(new OpeningRmdAccountData(2040, contract.getCurrentBalance(), ZERO, false));
        assertEquals(SpousalIraRmdUnavailable.Reason.UNRESOLVED_MANDATORY_DISTRIBUTION,
                assertThrows(SpousalIraRmdUnavailable.class, () -> run(expanded)).reason());
    }

    @ParameterizedTest
    @ValueSource(strings = {"I05null-TX-all18Owner", "I05bas-AZ-all18SpouseDiesBen", "I05-MI-all18Ben"})
    void rolloverSetupUsesCurrentLinksOnlyAfterConsent(String id) throws Exception {
        var plan = plan(id);
        var portfolio = plan.getAccountPortfolio();
        var destination = portfolio.getAccounts().stream().filter(a -> a.getType() == AccountType.ROTH_IRA)
                .findFirst().orElseThrow();
        var survivor = destination.getOwnership();
        portfolio.removeAccount(destination);
        var service = new RothConversionDestinationService();
        assertThrows(SpousalIraRmdUnavailable.class, () -> service.applyRolloverDestinations(plan));
        assertThrows(SpousalIraRmdUnavailable.class, () -> run(plan));
        // Model fresh, unlinked employer products. Inspection must not create the receiving account.
        for (var account : List.copyOf(portfolio.getAccounts())) {
            if (account.getType().isRothEmployerPlan()) {
                portfolio.removeAccount(account);
                portfolio.addAccount(AccountFactory.create(account.getType(), account.getName(),
                        account.getOwnership(), account.getCurrentBalance()));
            }
        }
        var original = CompleteProjectionSnapshot.freeze(plan);
        assertEquals(List.of(survivor), service.ownersRequiringRolloverDestination(plan));
        assertEquals(original, CompleteProjectionSnapshot.freeze(plan));
        assertTrue(service.applyRolloverDestinations(plan));
        assertFalse(service.applyRolloverDestinations(plan));
        var applied = CompleteProjectionSnapshot.freeze(plan);
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class, run(plan));
        assertEquals(3, result.rothSuccession().transfers().size());
        assertTrue(result.rothSuccession().transfers().stream().allMatch(t -> t.destination().owner() == survivor));
        assertEquals(applied, CompleteProjectionSnapshot.freeze(plan));
    }

    @ParameterizedTest
    @ValueSource(strings = {"reportedOwner", "reportedBen", "reportedPrimaryDiesOwner", "reportedPrimaryDiesBen"})
    void actualSuccessorPaysSpendingAndTaxWithoutAnUnverifiedDeduction(String profile) throws Exception {
        var plan = plan("I05null-MI-" + profile);
        var when = LocalDate.of(2034, 1, 1);
        plan.getHousehold().addExpense(new Expense("Spending", new BigDecimal("150000"), GrowthCategory.GENERAL,
                when, when, ExpenseType.ONE_TIME));
        var before = CompleteProjectionSnapshot.freeze(plan);
        var live = assertInstanceOf(ProjectionExecutionResult.Completed.class, run(plan));
        var inputs = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(before,
                BasicEstimatedGovernmentRules.captureBundled(), null);
        var saved = CompleteProjectionSnapshot.captureIndependentTaxPolicy(UUID.randomUUID(), inputs, live, Instant.now());
        CompatibilityLedger.verifySuccession(saved);
        var year = saved.restoreProjection().getYearAt(1);
        assertTrue(year.getFederalIncomeTax().signum() > 0);
        assertTrue(year.getStateIncomeTax().signum() > 0);
        assertTrue(year.getTaxFundingWithdrawal().subtract(year.getTotalIncomeTax()).abs()
                .compareTo(new BigDecimal(".01")) <= 0);
        var debits = year.getIncomeSources().stream().filter(s -> s.successorOrdinary().isPresent()).toList();
        assertEquals(List.of(IncomeSourceAttribution.Purpose.CASH_FLOW, IncomeSourceAttribution.Purpose.TAX_FUNDING),
                debits.stream().map(IncomeSourceAttribution::purpose).toList());
        assertTrue(debits.stream().allMatch(s -> s.account().orElseThrow().owner() != s.owner().orElseThrow()));
        var assessment = saved.annual().years().get(1).state().michigan();
        assertEquals(0, assessment.deduction().signum());
        assertTrue(assessment.decisions().stream().allMatch(d -> d.reason().equals("SUCCESSOR_RETIREMENT_QUALIFICATION_UNAVAILABLE")));
        assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
    }

    @ParameterizedTest
    @ValueSource(strings = {"IA", "PA"})
    void stateEvidenceRemainsRequiredForEarlyRetirementCash(String state) throws Exception {
        var plan = plan("I05-" + state + "-reportedOwner");
        var primary = plan.getHousehold().getPrimaryPerson();
        primary.setBirthDate(LocalDate.of(1982, 6, 15));
        primary.removeIncomeSource(primary.getIncomeSources().getFirst());
        var when = LocalDate.of(2034, 1, 1);
        plan.getHousehold().addExpense(new Expense("Spending", new BigDecimal("150000"), GrowthCategory.GENERAL,
                when, when, ExpenseType.ONE_TIME));
        var refusal = assertThrows(StateTaxUnavailableException.class, () -> run(plan));
        assertEquals(2034, refusal.taxYear());
    }
}
