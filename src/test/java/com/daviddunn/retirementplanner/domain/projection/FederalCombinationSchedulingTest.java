package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.*;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.*;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static com.daviddunn.retirementplanner.domain.projection.FederalOnlyExecutionTest.*;
import static com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.*;
import static com.daviddunn.retirementplanner.domain.roth.RothRmdSchedulingPolicy.*;
import static org.junit.jupiter.api.Assertions.*;

class FederalCombinationSchedulingTest {
    private static final IndependentPlanTaxPolicy T01 = new IndependentPlanTaxPolicy(1,
            new TaxCalculationOptions(StateIncomeTaxMode.OFF, NiitCalculationMode.OFF));

    private static RothConversionRequest schedule(int start, int end, String amount,
            RothConversionStrategy strategy, RothRmdSchedulingPolicy policy, boolean successor) {
        return new RothConversionRequest(true, start, new BigDecimal(amount), null, strategy,
                start == end ? RothConversionFrequency.ONE_TIME : RothConversionFrequency.ANNUAL,
                strategy == CUSTOM_TAXABLE_INCOME_TARGET ? new BigDecimal(amount) : null,
                new RothConversionRequest.Scheduling(1, end, policy),
                successor ? RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA : null);
    }

    // Compare the legacy federal worker (or the Florida V1 scheduler) before binding independent inputs.
    private static List<ProjectionYear> compare(RetirementPlan legacy, boolean ordinary) {
        legacy.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        var engine = new ProjectionEngine();
        var reference = assertInstanceOf(ProjectionExecutionResult.Completed.class, ordinary
                ? engine.projectNormalWithRothScheduling(legacy) : engine.projectFederalOnly(legacy));
        var facts = reference.completedYears().stream().map(row -> {
            var receipts = row.getIncomeSources();
            assertEquals(List.of(FinancialCalculationMode.BASIC),
                    receipts.stream().flatMap(r -> r.calculationMode().stream()).toList());
            return financialFacts(row, receipts.stream().filter(r -> r.calculationMode().isEmpty()).toList());
        }).toList();
        if (ordinary) compareOrdinaryFederal(legacy, facts);
        RetainedProjectionSnapshot first = null;
        ProjectionExecutionResult.Completed result = null;
        for (var mode : new FinancialCalculationMode[]{null, FinancialCalculationMode.BASIC, FinancialCalculationMode.ADVANCED}) {
            var plan = new RetirementPlan(legacy.getHousehold(), legacy.getAccountPortfolio(),
                    legacy.getPlanningAssumptions(), legacy.getRothConversionRequest());
            if (mode != null) plan.setFinancialCalculationMode(mode);
            plan.setIndependentTaxPolicy(T01);
            var before = CompleteProjectionSnapshot.freeze(plan);
            var frozen = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(before,
                    BasicEstimatedGovernmentRules.captureBundled(), null);
            assertEquals(4, frozen.snapshotVersion());
            // AccountReference equality requires the original occurrence. Compare before serialization,
            // then require the entire retained graph (including references) to match after decoding.
            result = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                    IndependentTaxProjection.executeFrozen(plan, frozen.governmentRules().rules(), null));
            var decision = result.federalOnly().retirementDecision();
            assertEquals(ordinary, decision.status() == FederalRetirementDecision.Status.NO_FEDERAL_SUCCESSION_REQUIRED);
            assertEquals(mode, frozen.plan().getFinancialCalculationMode());
            assertFalse(result.federalOnly().modelsNiit());
            assertEquals(facts, result.completedYears().stream().map(row -> financialFacts(row, row.getIncomeSources())).toList());
            var annual = RetainedProjectionSnapshot.captureFederalOnly(result);
            assertEquals(annual, RetainedProjectionSnapshot.captureFederalOnly(
                    assertInstanceOf(ProjectionExecutionResult.Completed.class, frozen.execute())));
            if (first == null) first = annual;
            assertEquals(first, annual);
            assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
        }
        return result.completedYears();
    }

    // Use the protected Florida numerical oracle for the new federal routes.
    // These fixtures have no recognized investment income. Reconcile the separate NIIT receipt.
    private static void compareOrdinaryFederal(RetirementPlan source, List<? extends List<?>> facts) {
        for (var mode : new FinancialCalculationMode[]{null, FinancialCalculationMode.BASIC, FinancialCalculationMode.ADVANCED}) {
            for (boolean independent : List.of(false, true)) {
                var plan = new RetirementPlan(source.getHousehold(), source.getAccountPortfolio(),
                        source.getPlanningAssumptions(), source.getRothConversionRequest());
                if (mode != null) plan.setFinancialCalculationMode(mode);
                if (independent) plan.setIndependentTaxPolicy(new IndependentPlanTaxPolicy(1,
                        new TaxCalculationOptions(StateIncomeTaxMode.OFF, NiitCalculationMode.ON)));
                var setup = RothConversionConfiguration.scheduling(plan, true);
                assertTrue(setup.supported(), setup::guidance);
                assertFalse(setup.survivorIra());
                var before = CompleteProjectionSnapshot.freeze(plan);
                var outcome = independent
                        ? IndependentTaxProjection.executeFrozen(plan, BasicEstimatedGovernmentRules.captureBundled().rules(),
                                FrozenNiitRules.captureBundled())
                        : new ProjectionEngine().projectFederalOnly(plan);
                var completed = assertInstanceOf(ProjectionExecutionResult.Completed.class, outcome);
                boolean modeled = independent || mode == FinancialCalculationMode.ADVANCED;
                assertEquals(modeled, completed.federalOnly().modelsNiit());
                var observed = completed.completedYears().stream().map(row -> {
                    var receipts = row.getIncomeSources();
                    assertEquals(modeled ? 1 : 0, receipts.stream().filter(s -> s.niit().isPresent()).count());
                    if (modeled) {
                        var receipt = BoundedNiitProjectionTest.niit(row);
                        assertEquals(row.getAdjustedGrossIncome(), receipt.magi());
                        assertNull(receipt.boundedExclusions());
                        money("0", receipt.tax());
                    }
                    return financialFacts(row, receipts.stream().filter(s ->
                            s.calculationMode().isEmpty() && s.niit().isEmpty()).toList());
                }).toList();
                assertEquals(facts.size(), observed.size());
                for (int i = 0; i < observed.size(); i++) {
                    assertEquals(numericFacts(facts.get(i)), numericFacts(observed.get(i)));
                }
                assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
            }
        }
    }

    // Adding calculated zero NIIT can change the scale of zero cash entries from 0 to 0.00.
    private static List<?> numericFacts(List<?> facts) {
        return facts.stream().map(value -> {
            if (value instanceof BigDecimal amount && amount.signum() == 0) return BigDecimal.ZERO;
            if (value instanceof HouseholdCashSettlement cash) {
                return numericFacts(List.of(cash.guaranteedIncome(), cash.projectedPeriodRmdCash(),
                        cash.spendingWithdrawal(), cash.taxFundingWithdrawal(), cash.ordinaryExpenses(),
                        cash.medicarePremiums(), cash.incomeTaxes(), cash.retainedHouseholdSurplus(),
                        cash.retainedFromExcessRmd(), cash.retainedFromGuaranteedIncome(),
                        cash.retainedFromTaxFundingSurplus()));
            }
            return value;
        }).toList();
    }

    @Test void explicitPricingCannotOverrideLegacyFederalScheduling(@TempDir Path scratch) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, "L03-FL-singleConvert");
        plan.setRothConversionRequest(schedule(2026, 2026, "5000", FIXED_AMOUNT, CONTINUE_THROUGH_END_YEAR, false));
        var wrong = ProjectionEngine.forIndependentTaxPolicy(new TaxFundingCalculator().withNiitMode(NiitCalculationMode.OFF));
        assertThrows(IllegalArgumentException.class, () -> wrong.projectFederalOnly(plan));
        plan.setIndependentTaxPolicy(new IndependentPlanTaxPolicy(1,
                new TaxCalculationOptions(StateIncomeTaxMode.OFF, NiitCalculationMode.ON)));
        assertThrows(IllegalArgumentException.class, () -> wrong.projectFederalOnly(plan));
    }

    @ParameterizedTest
    @EnumSource(RothRmdSchedulingPolicy.class)
    void ordinaryPaidAndPriorPositiveMinimumFollowFloridaV1(RothRmdSchedulingPolicy policy) {
        var paid = RothSchedulingExecutionTest.plan("246000", "10000");
        paid.setRothConversionRequest(schedule(2026, 2026, "20000", FIXED_AMOUNT, policy, false));
        var opening = compare(paid, true).getFirst();
        money("10000", opening.getRequiredMinimumDistribution());
        money("10000", opening.getRmdDistributedBeforeProjection());
        money("0", opening.getRmdDistributedInProjection());
        money(policy == CONTINUE_THROUGH_END_YEAR ? "20000" : "0", opening.getRothConversion());

        var depleted = RothSchedulingExecutionTest.plan("24600", "0");
        var date = LocalDate.of(2026, 1, 1);
        depleted.getHousehold().addExpense(new Expense("Spend-down", new BigDecimal("22165.20"),
                GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
        depleted.setRothConversionRequest(schedule(2027, 2027, "20000", FIXED_AMOUNT, policy, false));
        var years = compare(depleted, true);
        money("1000", years.getFirst().getRequiredMinimumDistribution());
        money("0", years.get(1).getRequiredMinimumDistribution());
        money(policy == PERMANENTLY_STOP_AT_FIRST_RMD ? "0" : "20000", years.get(1).getRothConversion());
        money("0", years.getLast().getRothConversion());
    }

    @ParameterizedTest
    @CsvSource({"FILL_12_PERCENT_BRACKET,50400", "FILL_22_PERCENT_BRACKET,105700",
            "FILL_24_PERCENT_BRACKET,201775", "CUSTOM_TAXABLE_INCOME_TARGET,75000"})
    void singleBracketFillIncludesTaxableFunding(RothConversionStrategy strategy, String target,
            @TempDir Path scratch) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, "L01-FL-singleConvert");
        plan.setRothConversionRequest(schedule(2026, 2026, target, strategy, CONTINUE_THROUGH_END_YEAR, false));
        var years = compare(plan, true);
        var row = years.getFirst();
        assertTrue(row.getTaxFundingWithdrawal().signum() > 0);
        assertTrue(row.getRothConversion().signum() > 0);
        // Same unrounded convergence criterion as RothConversionBracketFillCalculatorTest.
        assertTrue(row.getFederalTaxableIncome().subtract(new BigDecimal(target)).abs()
                .compareTo(new BigDecimal("0.01")) <= 0);
        assertEquals(0, row.getAdjustedGrossIncome().compareTo(row.getRothConversion().add(row.getPortfolioWithdrawal())));
        money("0", years.getLast().getRothConversion());
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"TRADITIONAL_IRA", "ROLLOVER_IRA", "SEP_IRA", "SIMPLE_IRA"})
    void onlyEffectiveOwnerCanConvertOriginalIra(AccountType type) {
        for (boolean primaryDies : List.of(true, false)) {
            var plan = survivorConversionPlan(primaryDies, false, 1970, "0");
            replaceIraProduct(plan, 0, type);
            plan.setRothConversionRequest(schedule(2040, 2041, "20000", CUSTOM_TAXABLE_INCOME_TARGET,
                    CONTINUE_THROUGH_END_YEAR, true));
            var years = compare(plan, false);
            money("40000", years.getFirst().getRequiredMinimumDistribution());
            money("0", years.getFirst().getRothConversion());
            var next = years.getLast();
            money("36100", next.getRothConversion());
            money("20000", next.getFederalTaxableIncome());
            var receipt = next.getIncomeSources().stream().filter(s -> s.successorConversion().isPresent())
                    .findFirst().orElseThrow();
            assertEquals(type, receipt.account().orElseThrow().type());
            assertEquals(primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE, receipt.account().orElseThrow().owner());
            assertEquals(primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY, receipt.destination().orElseThrow().owner());
            money("36100", receipt.modeledTaxableAmount().orElseThrow());
        }
    }

    @Test void groupedFourIraMinimumDebitsFirstPayer() {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, false, 2040, "808000", "246000");
        for (var type : List.of(AccountType.ROLLOVER_IRA, AccountType.SEP_IRA, AccountType.SIMPLE_IRA)) {
            var account = AccountFactory.create(type, "Same name", AccountOwnership.SPOUSE, new BigDecimal("246000"));
            account.setOpeningRmdAccountData(new OpeningRmdAccountData(2040, account.getCurrentBalance(), BigDecimal.ZERO, false));
            plan.getAccountPortfolio().addAccount(account);
        }
        var death = compare(plan, false).getFirst();
        money("80000", death.getRequiredMinimumDistribution());
        money("206000", death.getEndingAccountSnapshots().get(1).getEndingBalance());
        money("246000", death.getEndingAccountSnapshots().getLast().getEndingBalance());
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"TRADITIONAL_401K", "TRADITIONAL_403B", "TRADITIONAL_GOVERNMENTAL_457B"})
    void employerMinimumPrecedesTransferAndOnlyIraConverts(AccountType product) {
        var plan = CombinedSpousalExecutionTest.fixture(true, true, false);
        if (product != AccountType.TRADITIONAL_401K) replaceIraProduct(plan, 0, product);
        plan.setRothConversionRequest(schedule(2041, 2041, "50000", CUSTOM_TAXABLE_INCOME_TARGET,
                CONTINUE_THROUGH_END_YEAR, true));
        var next = compare(plan, false).getLast();
        money("45293.11", next.getRequiredMinimumDistribution());
        money("20806.89", next.getRothConversion());
        money("50000", next.getFederalTaxableIncome());
        assertEquals(1, next.spousal401kRollovers().size());
        assertTrue(next.getIncomeSources().stream().filter(s -> s.destination().isPresent())
                .allMatch(s -> s.account().orElseThrow().type() == AccountType.TRADITIONAL_IRA));
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void sixFamiliesKeepSeparatePayersAndTransfer(boolean primaryDies, boolean beneficiary) {
        var plan = sixFamilyPostRbdPlan(primaryDies, beneficiary);
        var years = compare(plan, false);
        var death = years.getFirst();
        money("60000", death.getRequiredMinimumDistribution());
        money("2840", death.getFederalIncomeTax());
        money("384000", death.getEndingAccountSnapshots().get(2).getEndingBalance());
        money("192000", death.getEndingAccountSnapshots().get(3).getEndingBalance());
        money("192000", death.getEndingAccountSnapshots().get(4).getEndingBalance());
        var next = years.getLast();
        assertEquals(beneficiary ? 0 : 3, next.spousal401kRollovers().size());
        assertEquals(3, next.beneficiary401kRmds().size());
        money(beneficiary ? "87837.84" : "77501.65", next.getRequiredMinimumDistribution());
        money(beneficiary ? "10494.3248" : "8220.363", next.getFederalIncomeTax());
        money("450000", next.getEndingAccountSnapshots().get(6).getEndingBalance());
        money("0", next.getEndingAccountSnapshots().get(7).getEndingBalance());
    }

    @ParameterizedTest
    @EnumSource(RothRmdSchedulingPolicy.class)
    void onlySurvivorMinimumStopsSixFamilyConversion(RothRmdSchedulingPolicy policy) {
        var plan = sixFamilyPostRbdPlan(true, true);
        plan.setRothConversionRequest(schedule(2040, 2041, "5000", FIXED_AMOUNT, policy, false));
        var years = compare(plan, false);
        money("5000", years.getFirst().getRothConversion());
        money("87634.59", years.getLast().getRequiredMinimumDistribution());
        money(policy == CONTINUE_THROUGH_END_YEAR ? "5000" : "0", years.getLast().getRothConversion());
        assertTrue(years.stream().flatMap(y -> y.getIncomeSources().stream()).noneMatch(s -> s.successorConversion().isPresent()));
    }

    @ParameterizedTest
    @EnumSource(WithdrawalStrategyType.class)
    void expandedScheduledMixRetainsOriginalPayersAndTaxFunding(WithdrawalStrategyType order) {
        var plan = expandedEmployerPlan(false, false);
        var a = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(a.getEconomicAssumptions(), a.getTaxAssumptions(),
                new WithdrawalAssumptions(order), a.getDeathScenarioAssumptions(), 2, a.getProjectionStartDate(),
                a.getStateTaxAssumptions()));
        plan.getAccountPortfolio().getAccounts().stream()
                .filter(account -> account.getOwnership() == AccountOwnership.JOINT)
                .forEach(account -> account.setCurrentBalance(new BigDecimal("10000")));
        var date = a.getProjectionStartDate();
        plan.getHousehold().addExpense(new Expense("Spending", new BigDecimal("75000"),
                GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
        plan.setRothConversionRequest(schedule(2040, 2041, "5000", FIXED_AMOUNT, CONTINUE_THROUGH_END_YEAR, false));
        var years = compare(plan, false);
        var first = years.getFirst();
        money("72000", first.getRequiredMinimumDistribution());
        money("5000", first.getRothConversion());
        assertTrue(first.getTaxFundingWithdrawal().signum() > 0);
        assertEquals(order == WithdrawalStrategyType.TAXABLE_FIRST,
                first.getAdjustedGrossIncome().compareTo(new BigDecimal("77000")) == 0);
        assertEquals(4, years.getLast().spousal401kRollovers().size());
        money("585000", years.getLast().getEndingAccountSnapshots().get(6).getEndingBalance());
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"TRADITIONAL_401K", "TRADITIONAL_403B", "TRADITIONAL_GOVERNMENTAL_457B"})
    void mixedSurvivorEmployerWaitsForAvailability(AccountType type) {
        var plan = survivorConversionPlan(true, false, 1970, "0");
        var source = AccountFactory.create(type, "Survivor employer", AccountOwnership.SPOUSE, new BigDecimal("100000"));
        source.setRothConversionAvailability(new EmployerRothConversionAvailability(
                EmployerRothConversionAvailability.Status.NOT_YET_AVAILABLE, 2041));
        plan.getAccountPortfolio().addAccount(source);
        plan.setRothConversionRequest(schedule(2040, 2041, "20000", FIXED_AMOUNT, CONTINUE_THROUGH_END_YEAR, false));
        var years = compare(plan, false);
        money("20000", years.getFirst().getRothConversionShortfall());
        money("20000", years.getLast().getRothConversion());
        money("80000", years.getLast().getEndingAccountSnapshots().getLast().getEndingBalance());
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"CHECKING", "SAVINGS", "CERTIFICATE_OF_DEPOSIT",
            "MONEY_MARKET", "TREASURY_BILLS", "TAXABLE_OTHER", "BROKERAGE"})
    void jointReservesFundScheduledTaxWithoutChangingIraCapacity(AccountType type) {
        var plan = survivorConversionPlan(true, false, 1970, "100000");
        var account = plan.getAccountPortfolio().getAccounts().stream()
                .filter(a -> a.getType() == AccountType.CHECKING).findFirst().orElseThrow();
        plan.getAccountPortfolio().replaceAccount(account,
                AccountFactory.create(type, "Reserve", AccountOwnership.JOINT, account.getCurrentBalance()));
        replaceIraProduct(plan, 0, AccountType.ROLLOVER_IRA);
        var date = LocalDate.of(2040, 1, 1);
        plan.getHousehold().addExpense(new Expense("Spend RMD", new BigDecimal("40000"),
                GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
        plan.setRothConversionRequest(schedule(2040, 2041, "20000", FIXED_AMOUNT, CONTINUE_THROUGH_END_YEAR, false));
        var row = compare(plan, false).getFirst();
        money("2840", row.getTaxFundingWithdrawal());
        assertTrue(row.getIncomeSources().stream().anyMatch(r -> r.purpose()
                == com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Purpose.TAX_FUNDING
                && r.account().orElseThrow().type() == type));
    }

    @ParameterizedTest
    @CsvSource({"SpouseDies,PRIMARY", "PrimaryDies,SPOUSE"})
    void noDeceasedRetirementAccountsUsesOrdinaryCutoff(String direction, AccountOwnership owner,
            @TempDir Path scratch) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, "L01-FL-couple" + direction + "NoExposure");
        plan.getAccountPortfolio().addAccount(new RothIRA("Roth", owner, BigDecimal.ZERO));
        plan.setRothConversionRequest(schedule(2027, 2028, "5000", FIXED_AMOUNT, SKIP_POSITIVE_RMD_YEARS, false));
        var years = compare(plan, true);
        assertEquals(List.of(0, 5000, 5000, 0), years.stream().map(y -> y.getRothConversion().intValueExact()).toList());
    }

    @ParameterizedTest
    @EnumSource(value = DeathScenario.class, names = {"PRIMARY_DIES", "SPOUSE_DIES"})
    void deathOutsideTheWindowUsesLivingOwnersOnly(DeathScenario direction, @TempDir Path scratch) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, "L01-FL-coupleConvert");
        var a = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(a.getEconomicAssumptions(), a.getTaxAssumptions(),
                a.getWithdrawalAssumptions(), new DeathScenarioAssumptions(direction, 2028), 2,
                a.getProjectionStartDate(), a.getStateTaxAssumptions()));
        plan.setRothConversionRequest(schedule(2026, 2027, "25000", FIXED_AMOUNT, CONTINUE_THROUGH_END_YEAR, false));
        for (var year : compare(plan, true)) {
            money("25000", year.getPrimaryRothConversion());
            money("0", year.getSpouseRothConversion());
        }
    }

    @Test void emptyDeceasedPositionCannotSupplyOrBlockOrdinaryCapacity(@TempDir Path scratch) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, "L03-FL-coupleSpouseDiesNoExposure");
        var accounts = plan.getAccountPortfolio();
        accounts.addAccount(new TraditionalIRA("Empty spouse IRA", AccountOwnership.SPOUSE, BigDecimal.ZERO));
        var request = schedule(2027, 2027, "600000", FIXED_AMOUNT, CONTINUE_THROUGH_END_YEAR, false);
        plan.setRothConversionRequest(request);
        assertTrue(RothConversionConfiguration.scheduling(plan, true).supported());
        assertFalse(RothConversionConfiguration.scheduling(plan, true).survivorIra());
        var engine = new ProjectionEngine();
        var missing = engine.projectFederalOnly(plan).completedYears().get(1);
        money("0", missing.getRothConversion());
        money("600000", missing.getRothConversionShortfall());
        accounts.addAccount(new RothIRA("Primary Roth", AccountOwnership.PRIMARY, BigDecimal.ZERO));
        accounts.addAccount(new CheckingAccount("Reserve", AccountOwnership.PRIMARY, new BigDecimal("300000")));
        var row = engine.projectFederalOnly(plan).completedYears().get(1);
        money("500000", row.getPrimaryRothConversion());
        money("0", row.getSpouseRothConversion());
        money("100000", row.getRothConversionShortfall());
        var empty = accounts.getAccounts().get(1);
        empty.setOpeningRmdAccountData(new OpeningRmdAccountData(2026, BigDecimal.TEN, BigDecimal.ZERO));
        assertTrue(FederalRetirementDecision.exposedDeath(plan).isPresent());
    }

    @Test void originalRolloverStillRequiresJanuaryAgeAndAReceivingRoth() {
        for (int birth : List.of(1971, 1972)) {
            var plan = SpousalIraDeathYearExecutionTest.opening(true, false, 2030, "100000", "0", 1968, birth);
            replaceIraProduct(plan, 0, AccountType.ROLLOVER_IRA);
            plan.setRothConversionRequest(schedule(2031, 2031, "20000", FIXED_AMOUNT, CONTINUE_THROUGH_END_YEAR, true));
            if (birth == 1971) {
                money("20000", compare(plan, false).getLast().getRothConversion());
                var portfolio = plan.getAccountPortfolio();
                portfolio.getAccounts().stream().filter(RothIRA.class::isInstance).toList().forEach(portfolio::removeAccount);
            }
            plan.setIndependentTaxPolicy(T01);
            var refusal = assertThrows(SurvivorIraConversionSources.Unavailable.class, () ->
                    IndependentTaxProjection.executeFrozen(plan, BasicEstimatedGovernmentRules.captureBundled().rules(), null));
            assertTrue(refusal.getMessage().contains(birth == 1971 ? "survivor Roth IRA" : "January 1"));
        }
    }

    @Test void beneficiaryAndOrdinarySchedulesCannotClaimSuccessorCapacity() {
        var beneficiary = sixFamilyPostRbdPlan(true, true);
        beneficiary.setIndependentTaxPolicy(T01);
        var ordinary = RothSchedulingExecutionTest.plan("246000", "0");
        ordinary.setIndependentTaxPolicy(T01);
        for (var plan : List.of(ordinary, beneficiary)) {
            int year = plan.getPlanningAssumptions().getProjectionStartDate().getYear();
            var request = schedule(year, year + 1, "5000", FIXED_AMOUNT, CONTINUE_THROUGH_END_YEAR, true);
            assertThrows(IllegalArgumentException.class, () -> RothConversionConfiguration.validateTransition(plan, request));
            plan.setRothConversionRequest(request);
            assertThrows(IllegalArgumentException.class, () -> IndependentTaxProjection.executeFrozen(plan,
                    BasicEstimatedGovernmentRules.captureBundled().rules(), null));
        }
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> expected + " vs " + actual);
    }
}
