package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission;
import com.daviddunn.retirementplanner.domain.income.Pension;
import com.daviddunn.retirementplanner.domain.income.RetirementIncomeSourceOrigin;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules;
import com.daviddunn.retirementplanner.domain.tax.NiitUnsupportedInputException;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import com.daviddunn.retirementplanner.domain.financial.AccountFactory;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.roth.*;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FederalSuccessionCapabilityTest {
    @TempDir Path scratch;

    @ParameterizedTest
    @ValueSource(strings = {"I02null", "I02bas", "I02adv"})
    void strictSavingsAndMixedRetirementUseTheirOwnAuthority(String route) throws Exception {
        var savings = CompatibilityFixtures.planForResults(scratch, route + "-FL-strictSavings");
        assertTrue(RothConversionConfiguration.scheduling(savings, false).survivorIra());
        var strict = forward(savings);
        assertEquals(4, strict.snapshotVersion());
        var years = assertInstanceOf(ProjectionExecutionResult.Completed.class, strict.execute()).completedYears();
        assertEquals(40000, years.getFirst().getRequiredMinimumDistribution().intValueExact());
        for (var year : years) {
            assertNull(BoundedNiitProjectionTest.niit(year).boundedExclusions());
            assertEquals(20000, year.getRothConversion().intValueExact());
        }
        var six = CompatibilityFixtures.planForResults(scratch, route + "-FL-sixFamily");
        assertFalse(ProjectionEngine.hasExcludedOpeningSource(six));
        assertTrue(ProjectionEngine.supportsFederalOnlyRothEmployerSetup(six));
        var mixed = forward(six);
        assertEquals(IndependentTaxProjection.FederalScope.BOUNDED, mixed.scope());
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class, mixed.execute());
        assertEquals(60000, result.completedYears().getFirst().getRequiredMinimumDistribution().intValueExact());
        assertEquals(350000, result.rothSuccession().transfers().getFirst().amount().intValueExact());
        assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(
                mixed.planDocument(), mixed.governmentRules(), mixed.niitRules(), null,
                IndependentTaxProjection.FederalScope.STRICT_SUCCESSOR, mixed.beneficiaryRules()));
    }

    @Test
    void savingsGrowthSelectsBoundedOnlyWithOpeningExposure() throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, "I02null-FL-strictSavings");
        plan.getAccountPortfolio().getAccounts().stream().filter(a -> a.getType() == AccountType.CHECKING)
                .findFirst().orElseThrow().setCurrentBalance(BigDecimal.ZERO);
        var assumptions = plan.getPlanningAssumptions();
        var growth = new com.daviddunn.retirementplanner.domain.model.EconomicAssumptions(
                new BigDecimal("0.04"), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
                .withSpousalInheritance(assumptions.getEconomicAssumptions().getSpousalInheritance());
        plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(growth));
        var mixed = forward(plan);
        assertEquals(IndependentTaxProjection.FederalScope.BOUNDED, mixed.scope());
        var years = assertInstanceOf(ProjectionExecutionResult.Completed.class, mixed.execute()).completedYears();
        assertTrue(BoundedNiitProjectionTest.niit(years.getFirst()).boundedExclusions().cashGrowth());
        plan.getAccountPortfolio().getAccounts().stream().filter(a -> a.getType() == AccountType.SAVINGS)
                .findFirst().orElseThrow().setCurrentBalance(BigDecimal.ZERO);
        assertEquals(4, forward(plan).snapshotVersion());
    }

    @Test
    void boundedBracketFillPricesTaxFromBrokerageWithNoLegacySelection() throws Exception {
        var original = BoundedNiitProjectionTest.fixture(AccountType.BROKERAGE, "0", "0", true);
        var plan = new com.daviddunn.retirementplanner.domain.model.RetirementPlan(original.getHousehold(),
                original.getAccountPortfolio(), original.getPlanningAssumptions());
        plan.setIndependentTaxPolicy(CompatibilityFixtures.planForResults(scratch, "I02null-MI-single").getIndependentTaxPolicy());
        assertNull(plan.getFinancialCalculationMode());
        plan.getAccountPortfolio().addAccount(AccountFactory.create(AccountType.TRADITIONAL_401K,
                "Employer", AccountOwnership.PRIMARY, new BigDecimal("10000")));
        plan.setRothConversionRequest(new RothConversionRequest(true, 2026, BigDecimal.ZERO, RothConversionStopRule.NEVER,
                RothConversionStrategy.FILL_12_PERCENT_BRACKET, RothConversionFrequency.ONE_TIME));
        var inputs = forward(plan);
        var year = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute()).completedYears().getFirst();
        assertEquals(0, new BigDecimal("66500").compareTo(year.getRothConversion()));
        assertEquals(0, new BigDecimal("50400").compareTo(year.getFederalTaxableIncome()));
        assertEquals(0, new BigDecimal("5800").compareTo(year.getTaxFundingWithdrawal()));
        assertTrue(BoundedNiitProjectionTest.niit(year).boundedExclusions().brokerage());
        assertTrue(year.getIncomeSources().stream().noneMatch(r -> r.calculationMode().isPresent()));
    }

    @Test
    void noUnsupportedSourceOrMissingRuleCanEnterBoundedHistory() throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, "I02-FL-positivePension");
        plan.getAccountPortfolio().addAccount(AccountFactory.create(AccountType.TRADITIONAL_401K,
                "Employer", AccountOwnership.PRIMARY, new BigDecimal("10000")));
        var inputs = forward(plan);
        assertEquals(IndependentTaxProjection.FederalScope.BOUNDED, inputs.scope());
        var year = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute()).completedYears().getFirst();
        var receipt = BoundedNiitProjectionTest.niit(year);
        assertTrue(receipt.boundedExclusions().brokerage());
        assertEquals(0, new BigDecimal("336000").compareTo(receipt.magi()));
        assertEquals(0, new BigDecimal("5760").compareTo(receipt.taxableAnnuities()));
        assertEquals(0, new BigDecimal("218.88").compareTo(receipt.tax()));
        assertEquals(0, new BigDecimal("38566.08").compareTo(year.getTaxFundingWithdrawal()));
        assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(
                inputs.planDocument(), inputs.governmentRules(), inputs.niitRules(), null, inputs.scope(), null));
        assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(
                inputs.planDocument(), inputs.governmentRules(), inputs.niitRules(), null,
                IndependentTaxProjection.FederalScope.STRICT_SUCCESSOR, inputs.beneficiaryRules()));

        var pension = pensionIn(plan);
        pension.setSourceOrigin(RetirementIncomeSourceOrigin.INDIVIDUALLY_PURCHASED_CONTRACT);
        var unsupported = forward(plan);
        assertEquals(IndependentTaxProjection.FederalScope.BOUNDED, unsupported.scope());
        var refusal = assertThrows(NiitUnsupportedInputException.class, unsupported::execute);
        assertTrue(refusal.getMessage().contains(pension.getName()));
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.EnumSource(value = AccountType.class,
            names = {"ROLLOVER_IRA", "SEP_IRA", "SIMPLE_IRA", "ROTH_403B", "TRADITIONAL_GOVERNMENTAL_457B"})
    void mixedExposureUsesOriginalProductsAndDoesNotRetryFailedStrictRequests(AccountType type) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, "I02-MI-singleBroker");
        var extra = AccountFactory.create(type, "Additional account", AccountOwnership.PRIMARY, BigDecimal.ZERO);
        plan.getAccountPortfolio().addAccount(extra);
        var broker = plan.getAccountPortfolio().getAccounts().stream()
                .filter(account -> account.getType() == AccountType.BROKERAGE).findFirst().orElseThrow();
        var balance = broker.getCurrentBalance();
        broker.setCurrentBalance(BigDecimal.ZERO);
        var strict = forward(plan);
        assertEquals(4, strict.snapshotVersion());
        assertThrows(IllegalArgumentException.class, () -> ProjectionEngine.projectFrozenIndependentFederal(plan,
                strict.governmentRules().rules(), strict.niitRules(),
                com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable.captureBundled()));
        broker.deposit(balance);
        assertThrows(NiitUnsupportedInputException.class,
                () -> NonqualifiedAnnuityAdmission.requireSupported(plan, false, true));
        assertEquals(IndependentTaxProjection.FederalScope.BOUNDED, forward(plan).scope());
        extra.deposit(new BigDecimal("10000"));
        var mixed = forward(plan);
        assertEquals(IndependentTaxProjection.FederalScope.BOUNDED, mixed.scope());
        var completed = assertInstanceOf(ProjectionExecutionResult.Completed.class, mixed.execute());
        assertTrue(BoundedNiitProjectionTest.niit(completed.completedYears().getFirst()).boundedExclusions().brokerage());
    }

    @ParameterizedTest
    @ValueSource(strings = {"I02", "I02bas", "I02null"})
    void openingExposureDeterminesScopeBeforePricing(String route) throws Exception {
        var retained = CompatibilityFixtures.planForResults(scratch, route + "-MI-singleSurplusGrow");
        var strict = forward(retained);
        assertEquals(4, strict.snapshotVersion());
        assertTrue(assertThrows(NiitUnsupportedInputException.class, strict::execute)
                .getMessage().contains("retained-asset growth"));
        var both = forward(CompatibilityFixtures.planForResults(scratch, route + "-MI-singleSurplusGrowBroker"));
        assertEquals(IndependentTaxProjection.FederalScope.BOUNDED, both.scope());
        var years = assertInstanceOf(ProjectionExecutionResult.Completed.class, both.execute()).completedYears();
        for (var year : years) {
            var flags = BoundedNiitProjectionTest.niit(year).boundedExclusions();
            assertTrue(flags.brokerage());
            assertFalse(flags.cashGrowth());
            assertEquals(year.getCalendarYear() == 2027, flags.retainedSurplusGrowth());
        }
        var cash = CompatibilityFixtures.planForResults(scratch, route + "-MI-singleCashGrow");
        assertEquals(IndependentTaxProjection.FederalScope.BOUNDED, forward(cash).scope());
        cash.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(BigDecimal.ZERO);
        assertEquals(4, forward(cash).snapshotVersion());
    }

    @ParameterizedTest
    @ValueSource(strings = {"PrimaryDies", "SpouseDies", "PrimaryDiesBen", "SpouseDiesBen"})
    void mixedIraScheduleKeepsStrictReceiptsUntilThereIsExcludedExposure(String death) throws Exception {
        var id = "-MI-couple" + death.replace("Dies", "DiesRmdConvertSched");
        var plan = CompatibilityFixtures.planForResults(scratch, "I02null" + id);
        var strict = forward(plan);
        assertEquals(4, strict.snapshotVersion());
        var legacy = CompatibilityFixtures.planForResults(scratch, "L03" + id);
        var historical = CompleteProjectionSnapshot.freezeAdvancedBoundedNiit(CompleteProjectionSnapshot.freeze(legacy));
        var prior = assertInstanceOf(ProjectionExecutionResult.Completed.class, historical.execute()).completedYears();
        var years = assertInstanceOf(ProjectionExecutionResult.Completed.class, strict.execute()).completedYears();
        assertEquals(4, years.size());
        for (int i = 0; i < years.size(); i++) {
            var receipt = BoundedNiitProjectionTest.niit(years.get(i));
            var old = BoundedNiitProjectionTest.niit(prior.get(i));
            assertNull(receipt.boundedExclusions());
            assertEquals(new com.daviddunn.retirementplanner.domain.tax.BoundedNiitAuthority.Exclusions(
                    false, false, false), old.boundedExclusions());
            assertEquals(old.magi(), receipt.magi());
            assertEquals(old.tax(), receipt.tax());
            assertEquals(prior.get(i).getRothConversion(), years.get(i).getRothConversion());
        }
        var broker = AccountFactory.create(AccountType.BROKERAGE, "Broker", AccountOwnership.JOINT, BigDecimal.ZERO);
        plan.getAccountPortfolio().addAccount(broker);
        assertEquals(4, forward(plan).snapshotVersion());
        broker.deposit(BigDecimal.ONE);
        var bounded = forward(plan);
        assertEquals(IndependentTaxProjection.FederalScope.BOUNDED, bounded.scope());
        var first = assertInstanceOf(ProjectionExecutionResult.Completed.class, bounded.execute()).completedYears().getFirst();
        assertTrue(BoundedNiitProjectionTest.niit(first).boundedExclusions().brokerage());
    }

    @Test
    void youngOwnerCannotFundDeathYearFromDecedent() throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, "I02-MI-couplePrimaryDiesYoung");
        plan.getAccountPortfolio().getAccounts().getLast().setCurrentBalance(BigDecimal.ZERO);
        var failure = assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class, forward(plan).execute());
        assertEquals(2027, failure.fundingFailure().calendarYear());
        assertEquals(0, new BigDecimal("30000").compareTo(failure.fundingFailure().shortfallAmount()));
    }

    private static Pension pensionIn(RetirementPlan plan) {
        return plan.getHousehold().members().stream()
                .flatMap(person -> person.getIncomeSources().stream())
                .filter(Pension.class::isInstance)
                .map(Pension.class::cast)
                .findFirst().orElseThrow();
    }

    private static CompleteProjectionSnapshot.FrozenIndependentTaxInputs forward(RetirementPlan plan) {
        return new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(CompleteProjectionSnapshot.freeze(plan),
                BasicEstimatedGovernmentRules.captureBundled(), FrozenNiitRules.captureBundled());
    }

    @ParameterizedTest
    @ValueSource(strings = {"I02", "I02bas"})
    void independentElectionDoesNotBorrowLegacyPricing(String route) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, route + "-MI-scheduledBen");
        var raw = plan.getFinancialCalculationMode();
        var government = BasicEstimatedGovernmentRules.captureBundled();
        var niit = FrozenNiitRules.captureBundled();
        assertThrows(IllegalArgumentException.class, () -> new ProjectionEngine().projectFederalOnly(plan));
        var run = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                IndependentTaxProjection.executeFrozen(plan, government.rules(), niit));
        assertTrue(run.federalOnly().modelsNiit());
        assertEquals(raw, plan.getFinancialCalculationMode());
        var first = run.completedYears().getFirst();
        assertEquals(0, new BigDecimal("2840").compareTo(first.getFederalIncomeTax()));
        var obligation = run.completedYears().getLast().beneficiaryIraRmd();
        assertEquals(2041, obligation.firstDistributionYear());
        assertEquals(0, new BigDecimal("768000").compareTo(obligation.priorBalance()));
        assertEquals(0, new BigDecimal("18").compareTo(obligation.divisor()));
        assertEquals(0, new BigDecimal("42666.67").compareTo(obligation.requiredAmount()));
        assertTrue(run.completedYears().stream().flatMap(year -> year.getIncomeSources().stream())
                .noneMatch(source -> source.calculationMode().isPresent()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"MI-all18Owner", "MI-all18Ben", "FL-all18Owner", "FL-all18Ben",
            "FL-all18SpouseDiesOwner", "FL-all18SpouseDiesBen"})
    void strictCannotSubstituteForBounded(String profile) throws Exception {
        var independent = CompatibilityFixtures.planForResults(scratch, "I02-" + profile);
        var legacy = CompatibilityFixtures.planForResults(scratch, "L03-" + profile);
        var engine = new ProjectionEngine();
        assertFalse(engine.requiresBoundedFederalNiit(independent));
        assertTrue(engine.requiresBoundedFederalNiit(legacy));
        var missing = assertThrows(NiitUnsupportedInputException.class,
                () -> NonqualifiedAnnuityAdmission.requireSupported(independent, false, true));
        assertTrue(missing.getMessage().contains("Brokerage"));
        assertDoesNotThrow(() -> NonqualifiedAnnuityAdmission.requireBoundedFederalSupported(legacy));
        assertThrows(IllegalArgumentException.class, () -> CompleteProjectionSnapshot.freezeAdvancedBoundedNiit(
                CompleteProjectionSnapshot.freeze(independent)));
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                CompleteProjectionSnapshot.freezeAdvancedBoundedNiit(CompleteProjectionSnapshot.freeze(legacy)).execute());
        assertEquals(0, new BigDecimal(profile.endsWith("Ben") ? "103405.39" : "92035.59")
                .compareTo(result.completedYears().getLast().getRequiredMinimumDistribution()));
    }

    @Test
    void strictSuccessionPricesOrdinaryPensionAndRefusesSpecialArrangements() throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, "I02-MI-couplePrimaryDiesPension");
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules();
        var niit = FrozenNiitRules.captureBundled();
        NonqualifiedAnnuityAdmission.requireSupported(plan, false, true);
        var years = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                IndependentTaxProjection.executeFrozen(plan, rules, niit)).completedYears();
        assertEquals(0, new BigDecimal("36000").compareTo(years.getFirst().getGuaranteedIncome()));
        assertEquals(2027, years.get(1).getCalendarYear());
        assertEquals(0, years.get(1).getGuaranteedIncome().signum());
        for (var year : years) {
            var receipt = BoundedNiitProjectionTest.niit(year);
            assertNull(receipt.boundedExclusions());
            assertEquals(0, year.getAdjustedGrossIncome().compareTo(receipt.magi()));
            assertEquals(0, receipt.tax().signum());
        }

        var pension = pensionIn(plan);
        pension.setSourceOrigin(RetirementIncomeSourceOrigin.OTHER_OR_SPECIAL_ARRANGEMENT);
        assertThrows(NiitUnsupportedInputException.class,
                () -> NonqualifiedAnnuityAdmission.requireSupported(plan, false, true));
        var refusal = assertThrows(NiitUnsupportedInputException.class,
                () -> IndependentTaxProjection.executeFrozen(plan, rules, niit));
        assertTrue(refusal.getMessage().contains(pension.getName()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"I02-MI-couplePrimaryDiesCondDeath",
            "I02-MI-couplePrimaryDiesBroker", "I02-MI-coupleSpouseDiesCondDeathLump"})
    void strictRetainsSourceRefusals(String id) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, id);
        assertThrows(NiitUnsupportedInputException.class,
                () -> NonqualifiedAnnuityAdmission.requireSupported(plan, false, true));
        assertThrows(SpousalIraRmdUnavailable.class, () -> IndependentTaxProjection.executeFrozen(plan,
                BasicEstimatedGovernmentRules.captureBundled().rules(), FrozenNiitRules.captureBundled()));
    }
}
