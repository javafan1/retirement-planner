package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.financial.*;
import com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.income.Pension;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.*;
import com.daviddunn.retirementplanner.domain.tax.state.ProductionStateTaxService;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

public class IndependentTaxProjectionTest {
    @ParameterizedTest
    @ValueSource(strings = {"I02", "I02bas", "I02null"})
    void ordinaryStrictNiitUsesExplicitPolicy(String route, @TempDir Path scratch) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, route + "-MI-positiveClean");
        if (route.endsWith("null")) {
            plan.copyFinancialCalculationModeFrom(CompatibilityFixtures.planForResults(scratch, "U01-MI-single"));
        }
        var before = CompleteProjectionSnapshot.freeze(plan);
        RothConversionConfiguration.validateTransition(plan, plan.getRothConversionRequest());
        var outcome = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                IndependentTaxProjection.executeFrozen(plan, BasicEstimatedGovernmentRules.captureBundled().rules(),
                        FrozenNiitRules.captureBundled()));
        assertTrue(outcome.federalOnly().modelsNiit());
        var year = outcome.completedYears().getFirst();
        var receipts = year.getIncomeSources().stream().flatMap(source -> source.niit().stream()).toList();
        assertEquals(1, receipts.size());
        assertNull(receipts.getFirst().boundedExclusions());
        money("218.88", receipts.getFirst().tax());
        money("14109.60", year.getAnnualMedicarePremium());
        money("294240", year.getRothConversion());
        assertEquals(before, CompleteProjectionSnapshot.freeze(plan));

        plan.getAccountPortfolio().addAccount(new BrokerageAccount("Unknown basis", AccountOwnership.PRIMARY, amount("10000")));
        assertThrows(NiitUnsupportedInputException.class, () -> IndependentTaxProjection.execute(plan, FEDERAL_NIIT));
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01", "I01null", "I01adv", "I02", "I02null", "I02bas"})
    void originalRothRequiresFollowingJanuaryForQualifiedSurvivorSpending(String route, @TempDir Path scratch)
            throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch,
                route + "-MI-successPrimaryDiesYoungReserveOwner-ROTH_IRA-PRIMARY");
        var rules = BasicEstimatedGovernmentRules.captureBundled();
        boolean modeled = route.startsWith("I02");
        var niit = modeled ? FrozenNiitRules.captureBundled() : null;
        var reserve = plan.getAccountPortfolio().getAccounts().getLast();
        // Separate boundary exercise. Fund only the year before death, then both years.
        reserve.setCurrentBalance(amount("30000"));
        var failure = assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class,
                new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(
                        CompleteProjectionSnapshot.freeze(plan), rules, niit).execute());
        assertEquals(2027, failure.fundingFailure().calendarYear());
        reserve.setCurrentBalance(amount("60000"));
        var inputs = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(
                CompleteProjectionSnapshot.freeze(plan), rules, niit);
        assertEquals(modeled ? IndependentTaxProjection.FederalScope.BOUNDED : null, inputs.scope());
        var run = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute());
        var annual = RetainedProjectionSnapshot.captureFederalOnly(run);
        for (var year : annual.years().subList(2, 4)) {
            var debit = year.sources().getFirst();
            assertEquals(0, debit.account().account());
            assertEquals(AccountOwnership.SPOUSE, debit.owner());
            assertNotNull(debit.successorOrdinaryTreatment());
            money("30000", debit.gross());
            money("0", debit.taxable());
            money("0", year.agi());
            money("0", year.rmdDuring());
            money("0", year.federalTax());
        }
        money("440000", annual.years().getLast().ending());
        money("500000", plan.getAccountPortfolio().getAccounts().getFirst().getCurrentBalance());
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01", "I01null", "I01adv"})
    void survivorOwnMinimumStopsTheScheduledConversion(String route, @TempDir Path scratch) throws Exception {
        var years = scheduled(scratch, route, "FL-cutoff").years();
        var death = years.getFirst();
        money("50000", death.rmdDuring());
        money("40000", death.sources().getFirst().gross());
        assertNotNull(death.sources().getFirst().successorRmdTreatment());
        money("10000", death.sources().get(1).gross());
        assertNull(death.sources().get(1).successorRmdTreatment());
        money("64425.90", years.getLast().rmdDuring());
        for (var year : years) {
            money("0", year.requestedRoth());
            money("0", year.roth());
            money("10000", year.balances().get(3).endingBalance());
            assertTrue(year.sources().stream().noneMatch(source -> source.destination() != null));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01", "I01null", "I01adv"})
    void decedentAndInheritedMinimaDoNotStopOriginalSurvivorSources(String route, @TempDir Path scratch)
            throws Exception {
        for (var election : List.of("Owner", "Ben")) {
            var years = scheduled(scratch, route, "MI-scheduled" + election).years();
            money("40000", years.getFirst().rmdDuring());
            money(election.equals("Ben") ? "42666.67" : "0", years.getLast().rmdDuring());
            for (var year : years) {
                money("20000", year.roth());
                var receipt = year.sources().getLast();
                assertEquals(AccountOwnership.SPOUSE, receipt.owner());
                assertEquals(1, receipt.account().account());
                assertEquals(3, receipt.destination().account());
                money("20000", receipt.taxable());
            }
            money("60000", years.getLast().balances().get(1).endingBalance());
            money("50000", years.getLast().balances().get(3).endingBalance());
        }
        var plan = scheduledPlan(scratch, route, "MI-scheduledBen");
        var request = plan.getRothConversionRequest();
        plan.setRothConversionRequest(new RothConversionRequest(true, request.getStartYear(), request.getAnnualAmount(),
                null, request.getStrategy(), request.getFrequency(), null, request.getScheduling(),
                RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA));
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules();
        var refusal = assertThrows(SpousalIraRmdUnavailable.class,
                () -> IndependentTaxProjection.executeFrozen(plan, rules, null));
        assertTrue(refusal.getMessage().contains("Beneficiary-retained assets cannot be converted"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01", "I01null", "I01adv"})
    void survivorConversionTaxFundingKeepsTheActualTaxableDebits(String route, @TempDir Path scratch)
            throws Exception {
        var brokerage = scheduled(scratch, route, "FL-funded").years();
        money("2840", brokerage.getFirst().taxFunding());
        money("390", brokerage.getLast().taxFunding());
        for (var year : brokerage) {
            var debit = year.sources().stream().filter(s -> s.purpose().name().equals("TAX_FUNDING")).findFirst().orElseThrow();
            assertEquals(4, debit.account().account());
            assertNull(debit.taxable()); // Brokerage basis and taxable gain are unknown.
            assertEquals(0, year.agi().compareTo(year.rmdDuring().add(year.roth())));
            assertEquals(year.taxFunding(), debit.gross());
            money("20000", year.spouseRoth());
        }
        for (var direction : List.of("Primary", "Spouse")) {
            var death = scheduled(scratch, route, "MI-couple" + direction + "DiesRmdConvertSched").years().get(1);
            money("25000", death.roth());
            money("2877.471696222224384", death.taxFunding());
            money("60312.271696222224384", death.agi());
            money("28112.271696222224384", death.federalTaxable());
            money("2877.47260354666692608", death.federalTax());
            assertEquals(0, death.agi().compareTo(death.sources().stream()
                    .map(s -> s.taxable()).reduce(ZERO, BigDecimal::add)));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01", "I01null", "I01adv"})
    void survivorCannotConvertIntoTheDecedentsRoth(String route, @TempDir Path scratch) throws Exception {
        var plan = scheduledPlan(scratch, route, "MI-couplePrimaryDiesRmdConvertSched");
        var portfolio = plan.getAccountPortfolio();
        var destination = portfolio.getAccounts().getLast();
        assertEquals(AccountType.ROTH_IRA, destination.getType());
        assertEquals(AccountOwnership.SPOUSE, destination.getOwnership());
        portfolio.removeAccount(destination);
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules();
        var outcome = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                IndependentTaxProjection.executeFrozen(plan, rules, null));
        var death = outcome.completedYears().get(1);
        money("25000", death.getRequestedRothConversion());
        money("0", death.getRothConversion());
        money("25000", death.getRothConversionShortfall());
        assertTrue(death.getIncomeSources().stream().noneMatch(s -> s.destination().isPresent()));
    }

    private static RetirementPlan scheduledPlan(Path scratch, String route, String profile) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, route + "-" + profile);
        if (route.equals("I01null")) {
            plan.copyFinancialCalculationModeFrom(CompatibilityFixtures.planForResults(scratch, "U01-MI-single"));
            assertNull(plan.getFinancialCalculationMode());
        }
        return plan;
    }

    private static RetainedProjectionSnapshot scheduled(Path scratch, String route, String profile) throws Exception {
        var plan = scheduledPlan(scratch, route, profile);
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules();
        var original = CompleteProjectionSnapshot.freeze(plan);
        var capability = FederalRetirementCapability.inspect(plan, rules, false);
        assertNull(capability.restriction());
        var outcome = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                IndependentTaxProjection.executeFrozen(plan, rules, null));
        assertEquals(original, CompleteProjectionSnapshot.freeze(plan));
        assertEquals(capability.retirement(), outcome.federalOnly().retirementDecision());
        assertEquals(ProjectionEngine.FEDERAL_ONLY_SURVIVOR_CONVERSION_POLICY, outcome.federalOnly().executionPolicy());
        return RetainedProjectionSnapshot.captureFederalOnly(outcome);
    }

    private static final TaxCalculationOptions FEDERAL_NIIT =
            new TaxCalculationOptions(StateIncomeTaxMode.OFF, NiitCalculationMode.ON);
    private static final TaxCalculationOptions MICHIGAN_NO_NIIT =
            new TaxCalculationOptions(StateIncomeTaxMode.FIFTY_STATES, NiitCalculationMode.OFF);

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"ROTH_401K", "ROTH_403B", "ROTH_GOVERNMENTAL_457B"})
    void strictDesignatedRolloverKeepsOriginalAuthority(AccountType type, @TempDir Path scratch) throws Exception {
        for (boolean primaryDies : List.of(true, false)) {
            var plan = FederalOnlyExecutionTest.designatedRothSuccessor(type, primaryDies, !primaryDies, 1960, primaryDies);
            var raw = CompatibilityFixtures.planForResults(scratch, primaryDies ? "U01-MI-single" : "I02bas-MI-single");
            plan.copyFinancialCalculationModeFrom(raw);
            plan.setIndependentTaxPolicy(new IndependentPlanTaxPolicy(1, FEDERAL_NIIT));
            assertTrue(new RothConversionDestinationService().applyRolloverDestinations(plan));
            var frozen = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(CompleteProjectionSnapshot.freeze(plan),
                    BasicEstimatedGovernmentRules.captureBundled(), FrozenNiitRules.captureBundled());
            assertEquals(IndependentTaxProjection.FederalScope.STRICT_SUCCESSOR, frozen.scope());
            var completed = assertInstanceOf(ProjectionExecutionResult.Completed.class, frozen.execute());
            FederalOnlyExecutionTest.assertDesignatedRothSuccessorOracle(completed.projection(), primaryDies);
            var transfer = completed.rothSuccession().transfers().getFirst();
            assertEquals(type, transfer.source().type());
            assertEquals(primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE, transfer.source().owner());
            assertEquals(primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY, transfer.destination().owner());
            assertEquals(LocalDate.of(2041, 1, 1), transfer.effectiveDate());
            money(primaryDies ? "350000" : "367500", transfer.amount());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"couplePrimaryDiesYoung", "coupleSpouseDiesRmdPost",
            "couplePrimaryDiesRmdBen", "coupleSpouseDiesRmdBen",
            "successSpouseDiesRmdPostReserveBen-SEP_IRA-SPOUSE",
            "successPrimaryDiesRmdPostReserveOwner-SIMPLE_IRA-PRIMARY"})
    void ordinarySuccessionUsesActualDecisionAndBypassesState(String profile, @TempDir Path scratch) throws Exception {
        var state = new ProductionStateTaxService(Map.of(StateTaxJurisdiction.MI, request -> {
            throw new AssertionError("State pricing invoked for federal succession");
        }));
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules();
        var basic = CompatibilityFixtures.planForResults(scratch, "I01-MI-" + profile);
        var oracle = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                IndependentTaxProjection.executeFrozen(basic, rules, null));
        for (var route : List.of("I01", "I01null", "I01adv")) {
            var plan = CompatibilityFixtures.planForResults(scratch, route + "-MI-" + profile);
            if (route.equals("I01null")) assertNull(plan.getFinancialCalculationMode());
            var capability = FederalRetirementCapability.inspect(plan, rules, false);
            assertEquals(FederalRetirementCapability.Profile.ORDINARY, capability.profile());
            assertNull(capability.restriction());
            assertEquals(FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED, capability.retirement().status());
            assertEquals(profile.endsWith("Young"), capability.needsOwnerAccessibleSuccessors());
            var worker = ProjectionEngine.forFrozenIndependentTaxPolicy(
                    new TaxFundingCalculator(state).withNiitMode(NiitCalculationMode.OFF), rules,
                    capability.needsOwnerAccessibleSuccessors());
            var actual = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                    IndependentTaxProjection.executeFrozen(plan, rules, null));
            assertEquals(capability.retirement(), actual.federalOnly().retirementDecision());
            assertEquals("FEDERAL-ONLY-STATE-LOCAL-OFF-V1", actual.federalOnly().executionPolicy());
            var bypass = assertInstanceOf(ProjectionExecutionResult.Completed.class, worker.projectFederalOnly(plan));
            assertEquals(RetainedProjectionSnapshot.captureFederalOnly(oracle),
                    RetainedProjectionSnapshot.captureFederalOnly(actual));
            assertEquals(RetainedProjectionSnapshot.captureFederalOnly(oracle),
                    RetainedProjectionSnapshot.captureFederalOnly(bypass));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"ROLLOVER_IRA", "TRADITIONAL_401K", "TRADITIONAL_403B", "TRADITIONAL_GOVERNMENTAL_457B"})
    void youngSuccessorFundsSpendingAndTaxAfterReserveRunsOut(String product, @TempDir Path scratch) throws Exception {
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules();
        RetainedProjectionSnapshot reference = null;
        for (var route : List.of("I01", "I01null", "I01adv")) {
            var plan = CompatibilityFixtures.planForResults(scratch,
                    route + "-MI-successPrimaryDiesYoungReserveOwner-" + product + "-PRIMARY");
            // Cover only the opening and death years, forcing actual successor debits from January onward.
            plan.getAccountPortfolio().getAccounts().getLast().setCurrentBalance(new BigDecimal("60000"));
            // Expanded plans already support ordinary access without the separate legacy correction.
            assertEquals(!AccountType.valueOf(product).requiresExpandedEmployerFederalProfile(),
                    ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(plan));
            var original = CompleteProjectionSnapshot.freeze(plan);
            var outcome = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                    IndependentTaxProjection.executeFrozen(plan, rules, null));
            var annual = RetainedProjectionSnapshot.captureFederalOnly(outcome);
            assertEquals(original, CompleteProjectionSnapshot.freeze(plan));
            if (reference == null) reference = annual;
            else assertEquals(reference, annual);
            assertSuccessorDebits(product, annual);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"SEP_IRA", "SIMPLE_IRA", "ROLLOVER_IRA", "TRADITIONAL_401K",
            "TRADITIONAL_403B", "TRADITIONAL_GOVERNMENTAL_457B"})
    void strictSuccessorUsesFrozenAccessForSpendingAndTax(String product, @TempDir Path scratch) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch,
                "I02bas-MI-successPrimaryDiesYoungReserveOwner-" + product + "-PRIMARY");
        plan.getAccountPortfolio().getAccounts().getLast().setCurrentBalance(new BigDecimal("60000"));
        var original = CompleteProjectionSnapshot.freeze(plan);
        var frozen = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(original,
                BasicEstimatedGovernmentRules.captureBundled(), FrozenNiitRules.captureBundled());
        assertEquals(IndependentTaxProjection.FederalScope.STRICT_SUCCESSOR, frozen.scope());
        var outcome = assertInstanceOf(ProjectionExecutionResult.Completed.class, frozen.execute());
        assertSuccessorDebits(product, RetainedProjectionSnapshot.captureFederalOnly(outcome));
        for (var year : outcome.completedYears()) {
            var niit = year.getIncomeSources().stream().flatMap(source -> source.niit().stream()).toList();
            assertEquals(1, niit.size());
            assertNull(niit.getFirst().boundedExclusions());
            assertEquals(0, niit.getFirst().tax().signum());
        }
        assertEquals(original, CompleteProjectionSnapshot.freeze(plan));
    }

    private static void assertSuccessorDebits(String product, RetainedProjectionSnapshot annual) {
        assertEquals(AccountType.valueOf(product), annual.accounts().getFirst().type());
        for (var year : annual.years().subList(2, 4)) {
            var debits = year.sources().stream().filter(s -> s.account() != null).toList();
            assertEquals(List.of("CASH_FLOW", "TAX_FUNDING"), debits.stream().map(s -> s.purpose().name()).toList());
            assertEquals(0, new BigDecimal("30000").compareTo(debits.getFirst().gross()));
            assertEquals(new BigDecimal("1613.6357854412800000"), debits.getLast().gross());
            for (var debit : debits) {
                assertEquals(0, debit.account().account());
                assertEquals(AccountOwnership.SPOUSE, debit.owner());
                assertNotNull(debit.successorOrdinaryTreatment());
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I02", "I02bas", "I02null"})
    void strictSpecialistPricesOrdinaryPensionAndRefusesPrivateContract(String route, @TempDir Path scratch) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, route + "-MI-singlePension");
        plan.getAccountPortfolio().addAccount(AccountFactory.create(AccountType.SEP_IRA, "SEP",
                AccountOwnership.PRIMARY, new BigDecimal("10000")));
        var frozen = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(CompleteProjectionSnapshot.freeze(plan),
                BasicEstimatedGovernmentRules.captureBundled(), FrozenNiitRules.captureBundled());
        assertNull(frozen.scope());
        var year = assertInstanceOf(ProjectionExecutionResult.Completed.class, frozen.execute()).completedYears().getFirst();
        var receipt = year.getIncomeSources().stream().flatMap(s -> s.niit().stream()).findFirst().orElseThrow();
        money("0", receipt.tax());
        money("36000", year.getGuaranteedIncome());
        ((Pension) plan.getHousehold().getPrimaryPerson().getIncomeSources().getFirst()).setSourceOrigin(
                com.daviddunn.retirementplanner.domain.income.RetirementIncomeSourceOrigin.INDIVIDUALLY_PURCHASED_CONTRACT);
        var privateContract = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(CompleteProjectionSnapshot.freeze(plan),
                BasicEstimatedGovernmentRules.captureBundled(), FrozenNiitRules.captureBundled());
        var refusal = assertThrows(NiitUnsupportedInputException.class, privateContract::execute);
        assertTrue(refusal.getMessage().contains("Pension 0"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01", "I01null", "I01adv"})
    void expandedRothSuccessionRejectsReplacementDestination(String route, @TempDir Path scratch) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, route + "-FL-all18SpouseDiesBen");
        if (route.equals("I01null")) {
            plan.copyFinancialCalculationModeFrom(CompatibilityFixtures.planForResults(scratch, "U01-MI-single"));
            assertNull(plan.getFinancialCalculationMode());
        }
        var portfolio = plan.getAccountPortfolio();
        var original = assertInstanceOf(RothIRA.class, portfolio.getAccounts().get(6));
        portfolio.removeAccount(original);
        portfolio.addAccount(new RothIRA(original.getName(), original.getOwnership(), original.getCurrentBalance()));
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules();
        var refusal = assertThrows(SpousalIraRmdUnavailable.class,
                () -> IndependentTaxProjection.executeFrozen(plan, rules, null));
        assertTrue(refusal.getMessage().contains("receiving Roth IRA"));
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01", "I01null", "I01adv"})
    void conflictingDecedentRecordsAndFinalYearDeathsRemainUnsupported(String route, @TempDir Path scratch)
            throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch,
                route + "-MI-successPrimaryDiesRmdPostReserveOwner-SEP_IRA-PRIMARY");
        var rules = BasicEstimatedGovernmentRules.captureBundled();
        var engine = ProjectionEngine.forFrozenIndependentTaxPolicy(new TaxFundingCalculator(), rules.rules());
        var original = CompleteProjectionSnapshot.freeze(plan);
        var changed = original.replace("\"deathYear\":2036", "\"deathYear\":2037");
        assertNotEquals(original, changed);
        var finalYear = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(changed, rules, null).plan();
        assertEquals(FederalRetirementDecision.Status.FEDERAL_COMPOSITION_UNSUPPORTED,
                engine.federalOnlyRetirementDecision(finalYear).status());
        plan.getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(
                new OpeningRmdAccountData(2033, new BigDecimal("500000"), BigDecimal.ZERO));
        assertEquals(FederalRetirementDecision.Status.FEDERAL_EVIDENCE_REQUIRED,
                engine.federalOnlyRetirementDecision(plan).status());
        for (var invalid : List.of(plan, finalYear)) {
            var refusal = assertThrows(SpousalIraRmdUnavailable.class,
                    () -> IndependentTaxProjection.executeFrozen(invalid, rules.rules(), null));
            assertEquals(invalid == finalYear ? SpousalIraRmdUnavailable.Reason.INVALID_OWNERSHIP_CHRONOLOGY
                    : SpousalIraRmdUnavailable.Reason.INCOMPATIBLE_ACCOUNT_HISTORY, refusal.reason());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "I01adv-MI-singleRmdEmployerConvert",
            "I01-MI-productTaxFund-SEP_IRA-PRIMARY",
            "I01null-MI-productTaxFund-SEP_IRA-PRIMARY",
            "I01adv-MI-productTaxFund-SEP_IRA-PRIMARY",
            "I01-MI-productTaxFund-SIMPLE_IRA-PRIMARY",
            "I01null-MI-productTaxFund-SIMPLE_IRA-PRIMARY",
            "I01adv-MI-productTaxFund-SIMPLE_IRA-PRIMARY",
            "I01adv-MI-productConvertAvailable-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY"
    })
    void explicitFederalOffBypassesTheDetailedCalculatorEvenForTaxFunding(String id, @TempDir Path scratch) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, id);
        var mode = plan.getFinancialCalculationMode();
        if (id.startsWith("I01null")) assertNull(mode);
        var state = new ProductionStateTaxService(
                Map.of(StateTaxJurisdiction.MI, request -> {
                    throw new AssertionError("Detailed state pricing invoked with explicit state OFF");
                }));
        var rules = BasicEstimatedGovernmentRules.captureBundled();
        var worker = ProjectionEngine.forFrozenIndependentTaxPolicy(
                new TaxFundingCalculator(state).withNiitMode(NiitCalculationMode.OFF), rules.rules());
        var actual = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                IndependentTaxProjection.executeFrozen(plan, rules.rules(), null));
        var expected = assertInstanceOf(ProjectionExecutionResult.Completed.class, worker.projectFederalOnly(plan));
        assertEquals(mode, plan.getFinancialCalculationMode());
        assertEquals(FederalRetirementDecision.Status.NO_FEDERAL_SUCCESSION_REQUIRED,
                actual.federalOnly().retirementDecision().status());
        if (id.contains("productTaxFund")) {
            // Both pensions together cover the tax. The excess stays in the household.
            var first = actual.projection().getFirstYear();
            money("72000", first.getAdjustedGrossIncome());
            money("0", first.getTaxFundingWithdrawal());
            money("2555.20", first.getEndingRetainedNonQualifiedAssets());
        } else {
            assertTrue(actual.completedYears().stream().anyMatch(y -> y.getTaxFundingWithdrawal().signum() > 0));
        }
        var basic = CompatibilityFixtures.planForResults(scratch, "I01" + id.substring(id.indexOf('-')));
        var oracle = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                IndependentTaxProjection.executeFrozen(basic, rules.rules(), null));
        assertEquals(RetainedProjectionSnapshot.captureFederalOnly(oracle),
                RetainedProjectionSnapshot.captureFederalOnly(actual));
        assertEquals(RetainedProjectionSnapshot.captureFederalOnly(expected),
                RetainedProjectionSnapshot.captureFederalOnly(actual));
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01null", "I01", "I01adv"})
    void designatedRothStillRequiresValidChronologyAndOpeningEvidence(String route, @TempDir Path scratch)
            throws Exception {
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules();
        for (var type : List.of(AccountType.ROTH_403B, AccountType.ROTH_GOVERNMENTAL_457B)) {
            var id = route + "-MI-product-" + type.name() + "-PRIMARY";
            var plan = CompatibilityFixtures.planForResults(scratch, id);
            var assumptions = plan.getPlanningAssumptions();
            plan.setPlanningAssumptions(new PlanningAssumptions(assumptions.getEconomicAssumptions(),
                    assumptions.getTaxAssumptions(), assumptions.getWithdrawalAssumptions(), null,
                    2, LocalDate.of(2023, 1, 1), assumptions.getStateTaxAssumptions()));
            var early = assertThrows(IllegalArgumentException.class,
                    () -> IndependentTaxProjection.executeFrozen(plan, rules, null));
            assertTrue(early.getMessage().contains("requires 2024 or later"));
            plan.setPlanningAssumptions(assumptions);
            var opening = assertThrows(IllegalArgumentException.class,
                    () -> plan.getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(
                            new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(2026, amount("500000"), ZERO)));
            assertTrue(opening.getMessage().contains("only valid for owner-RMD-eligible"));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01null", "I01", "I01adv"})
    void employerAvailabilityAndSameOwnerRothDestinationStillControlConversion(String route, @TempDir Path scratch)
            throws Exception {
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules();
        var suffix = "-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY";
        for (var status : List.of("Closed", "Available")) {
            var plan = CompatibilityFixtures.planForResults(scratch, route + "-MI-productConvert" + status + suffix);
            var completed = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                    IndependentTaxProjection.executeFrozen(plan, rules, null));
            money(status.equals("Available") ? "25000" : "0", completed.projection().getFirstYear().getRothConversion());
        }
        var mixed = CompatibilityFixtures.planForResults(scratch, route + "-MI-productConvertAvailable" + suffix);
        var portfolio = mixed.getAccountPortfolio();
        portfolio.removeAccount(portfolio.getAccounts().getLast());
        portfolio.addAccount(new SepIRA("SEP", AccountOwnership.PRIMARY, amount("20000")));
        portfolio.addAccount(new Roth403B("Designated Roth", AccountOwnership.PRIMARY, amount("50000")));
        var noDestination = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                IndependentTaxProjection.executeFrozen(mixed, rules, null));
        money("0", noDestination.projection().getFirstYear().getRothConversion());
    }

    @ParameterizedTest
    @EnumSource(value = StateTaxJurisdiction.class, names = {"MI", "AR", "CA"})
    void federalOnlyPositiveNiitIgnoresDetailedStateAdmission(StateTaxJurisdiction residence) {
        var plan = annuityPlan(residence);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2030, amount("294240"),
                RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME));

        var result = IndependentTaxProjection.execute(plan, FEDERAL_NIIT);
        assertEquals(FEDERAL_NIIT, result.options());
        assertEquals(residence, result.residence());
        var year = completed(result).getFirstYear();
        // MFJ: 294240 conversion + 5760 taxable payments; 32200 standard deduction.
        money("300000", year.getAdjustedGrossIncome());
        money("267800", year.getFederalTaxableIncome());
        var niit = year.getIncomeSources().stream().flatMap(s -> s.niit().stream()).toList();
        assertEquals(1, niit.size());
        money("218.88", niit.getFirst().tax());
        money("49468", year.getFederalIncomeTax().subtract(niit.getFirst().tax()));
        money("49686.88", year.getFederalIncomeTax());
        money("10639.20", year.getAnnualMedicarePremium());
        money("294240", year.getRothConversion());
        money("0", year.getRequiredMinimumDistribution());
        money("1454073.92", year.getEndingInvestableAssets());
        money("45926.08", year.getTaxFundingWithdrawal());
        var debit = year.getIncomeSources().stream()
                .filter(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING).toList();
        assertEquals(1, debit.size());
        assertEquals(AccountType.CHECKING, debit.getFirst().account().orElseThrow().type());
        money("45926.08", debit.getFirst().grossAmount());
        assertTrue(year.stateLocalTaxesDisabled());
        assertEquals(residence, year.getStateTaxJurisdiction());
        assertTrue(year.stateTaxCalculation().isEmpty());
        money("0", year.getStateIncomeTax());
        assertEquals(FinancialCalculationMode.ADVANCED, plan.getFinancialCalculationMode());
        money("500000", plan.getAccountPortfolio().getAccounts().getFirst().getCurrentBalance());
    }

    @Test
    void federalOnlyNiitRetainsGenuineCalculatedZero() {
        var year = completed(IndependentTaxProjection.execute(annuityPlan(StateTaxJurisdiction.CA), FEDERAL_NIIT))
                .getFirstYear();
        var niit = year.getIncomeSources().stream().flatMap(s -> s.niit().stream()).toList();
        assertEquals(1, niit.size());
        money("0", niit.getFirst().tax());
        assertTrue(year.stateLocalTaxesDisabled());
    }

    @Test
    void detailedMichiganTaxesPensionWithoutInventingQualification() {
        var plan = pensionPlan(true);
        var strict = assertThrows(NiitUnsupportedInputException.class, () -> new ProjectionEngine().project(plan));
        assertTrue(strict.getMessage().contains("Generic pension"));
        var federalStrict = assertThrows(NiitUnsupportedInputException.class,
                () -> IndependentTaxProjection.execute(plan, FEDERAL_NIIT));
        assertTrue(federalStrict.getMessage().contains("Generic pension"));

        var year = completed(IndependentTaxProjection.execute(plan, MICHIGAN_NO_NIIT)).getFirstYear();
        money("12000", year.getAdjustedGrossIncome());
        money("0", year.getFederalIncomeTax());
        money("0", year.getAnnualMedicarePremium());
        money("0", year.getRequiredMinimumDistribution());
        money("0", year.getRothConversion());
        var state = year.stateTaxCalculation().orElseThrow().michiganDetails().orElseThrow();
        money("0", state.retirementDeduction());
        money("6100", state.taxableIncome());
        money("259.25", state.incomeTax());
        money("259.25", year.getTaxFundingWithdrawal());
        money("9740.75", year.getEndingAccountSnapshots().getFirst().getEndingBalance());
        assertTrue(year.getIncomeSources().stream().noneMatch(s -> s.niit().isPresent()));
        assertTrue(state.eligibilityDecisions().stream().anyMatch(d -> d.reason().equals("PENSION_SOURCE_QUALIFICATION_UNAVAILABLE")));
        money("12000", year.getIncomeSources().stream().filter(s -> s.kind() == IncomeSourceAttribution.Kind.PENSION)
                .findFirst().orElseThrow().modeledTaxableAmount().orElseThrow());
        var debit = year.getIncomeSources().stream()
                .filter(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING).findFirst().orElseThrow();
        assertEquals(AccountType.CHECKING, debit.account().orElseThrow().type());
        money("259.25", debit.grossAmount());
    }

    @Test
    void ordinaryIraDoesNotLendItsIndependentCapabilityToUnsupportedSources() {
        var plan = pensionPlan(true);
        plan.getAccountPortfolio().addAccount(new BrokerageAccount("Unknown basis", AccountOwnership.PRIMARY, amount("10000")));
        assertThrows(UnsupportedOperationException.class, () -> IndependentTaxProjection.execute(plan, MICHIGAN_NO_NIIT));
        assertThrows(NiitUnsupportedInputException.class, () -> IndependentTaxProjection.execute(plan, FEDERAL_NIIT));
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        assertThrows(UnsupportedOperationException.class, () -> IndependentTaxProjection.execute(plan, FEDERAL_NIIT));
    }

    @Test
    void mixedRolloverEstimatorPreservesTheUnreviewedFundingOrderRefusal() {
        var plan = com.daviddunn.retirementplanner.app.projection.BasicEstimatedLiveProjectionTest.plan();
        plan.getAccountPortfolio().addAccount(new RolloverIRA("Rollover", AccountOwnership.PRIMARY, amount("150000")));
        var rules = com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules.captureBundled();
        assertEquals(WithdrawalStrategyType.TAX_DEFERRED_FIRST,
                plan.getPlanningAssumptions().getWithdrawalAssumptions().getWithdrawalStrategyType());
        assertThrows(IllegalArgumentException.class, () -> ProjectionEngine.projectBasicEstimated(plan, rules));
    }

    @Test
    void retainedCashGrowthIsNotInventedAsInvestmentIncome() {
        var plan = pensionPlan(false);
        plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(ZERO);
        plan.setPlanningAssumptions(plan.getPlanningAssumptions().withEconomicAssumptions(
                new EconomicAssumptions(amount(".10"), ZERO, ZERO, ZERO, ZERO)));
        var projection = completed(IndependentTaxProjection.execute(plan, MICHIGAN_NO_NIIT));
        money("11740.75", projection.getFirstYear().getEndingRetainedNonQualifiedAssets());
        var second = projection.getYearAt(1);
        money("12000", second.getAdjustedGrossIncome());
        // The ordinary detailed path rounds $11,740.75 × 10% to cents, half up.
        money("1174.08", second.getRetainedNonQualifiedAssetGrowth());
        money("24655.58", second.getEndingRetainedNonQualifiedAssets());
        assertTrue(second.getIncomeSources().stream().noneMatch(s -> s.niit().isPresent()
                || s.kind() == IncomeSourceAttribution.Kind.INTEREST || s.kind() == IncomeSourceAttribution.Kind.CAPITAL_GAIN));
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        var legacySecond = new ProjectionEngine().project(plan).getYearAt(1);
        assertEquals(0, legacySecond.getEndingRetainedNonQualifiedAssets()
                .compareTo(second.getEndingRetainedNonQualifiedAssets()));

        var strictPlan = annuityPlan(StateTaxJurisdiction.CA);
        strictPlan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(ZERO);
        strictPlan.setPlanningAssumptions(strictPlan.getPlanningAssumptions().withEconomicAssumptions(
                new EconomicAssumptions(amount(".10"), ZERO, ZERO, ZERO, ZERO)));
        var refusal = assertThrows(NiitUnsupportedInputException.class,
                () -> IndependentTaxProjection.execute(strictPlan, FEDERAL_NIIT));
        assertTrue(refusal.getMessage().contains("retained-asset growth"));
    }

    @Test
    void originalStateAndOrdinaryAnnuityValidationStillRefuse() {
        var plan = annuityPlan(StateTaxJurisdiction.MI);
        var unsupported = assertThrows(NiitUnsupportedInputException.class,
                () -> IndependentTaxProjection.execute(plan, MICHIGAN_NO_NIIT));
        assertTrue(unsupported.getMessage().contains("not implemented for Michigan"));
        var assumptions = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(assumptions.getEconomicAssumptions(),
                assumptions.getTaxAssumptions(), assumptions.getWithdrawalAssumptions(),
                assumptions.getDeathScenarioAssumptions(), 1, LocalDate.of(2031, 1, 1),
                assumptions.getStateTaxAssumptions()));
        var basis = assertThrows(NiitUnsupportedInputException.class,
                () -> IndependentTaxProjection.execute(plan, FEDERAL_NIIT));
        assertTrue(basis.getMessage().contains("remaining annuity investment"));
        var basisWithNiitOff = assertThrows(NiitUnsupportedInputException.class,
                () -> NonqualifiedAnnuityAdmission.requireSupported(plan, false, false));
        assertEquals(basis.getMessage(), basisWithNiitOff.getMessage());
    }

    @Test
    void fundingShortageAndUnsupportedProfilesDoNotProduceACompletedResult() {
        var plan = pensionPlan(true);
        plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(ZERO);
        assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class,
                IndependentTaxProjection.execute(plan, MICHIGAN_NO_NIIT).outcome());
        plan.getAccountPortfolio().addAccount(new SepIRA("Unsupported SEP", AccountOwnership.PRIMARY, amount("10000")));
        for (var options : List.of(MICHIGAN_NO_NIIT, FEDERAL_NIIT)) {
            assertThrows(IllegalArgumentException.class, () -> IndependentTaxProjection.execute(plan, options));
        }

        assertThrows(NullPointerException.class, () -> IndependentTaxProjection.execute(plan, null));
        assertThrows(UnsupportedOperationException.class, () -> IndependentTaxProjection.execute(plan,
                new TaxCalculationOptions(StateIncomeTaxMode.ESTIMATOR, NiitCalculationMode.ON)));
        for (var state : List.of(StateTaxJurisdiction.CA, StateTaxJurisdiction.AR)) {
            plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                    .withStateTaxAssumptions(StateTaxAssumptions.simplified(state)));
            assertThrows(UnsupportedOperationException.class,
                    () -> IndependentTaxProjection.execute(plan, MICHIGAN_NO_NIIT));
        }
    }

    private static RetirementPlan annuityPlan(StateTaxJurisdiction residence) {
        var plan = NonqualifiedAnnuityFinancialTest.fixture(true);
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                .withStateTaxAssumptions(StateTaxAssumptions.simplified(residence)));
        return plan;
    }

    public static RetirementPlan pensionPlan(boolean spendPension) {
        var date = LocalDate.of(2026, 1, 1);
        var owner = new Person("Synthetic", "Owner", LocalDate.of(1976, 1, 1));
        owner.addIncomeSource(new Pension("Generic pension", AccountOwnership.PRIMARY, date, null,
                amount("1000"), ZERO, ZERO));
        var household = new Household(owner);
        if (spendPension) household.addExpense(new Expense("Ordinary spending", amount("12000")));
        var plan = new RetirementPlan(household,
                new AccountPortfolio(List.of(new CheckingAccount("Cash", AccountOwnership.PRIMARY, amount("10000")))),
                new PlanningAssumptions(new EconomicAssumptions(ZERO, ZERO, ZERO, ZERO, ZERO),
                        new TaxAssumptions(ZERO, ZERO, ZERO, ZERO, FilingStatus.SINGLE, amount(".25")),
                        new WithdrawalAssumptions(WithdrawalStrategyType.TAXABLE_FIRST),
                        null, 2, date, StateTaxAssumptions.simplified(StateTaxJurisdiction.MI)));
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        return plan;
    }

    private static Projection completed(IndependentTaxProjection.Result result) {
        return assertInstanceOf(ProjectionExecutionResult.Completed.class, result.outcome()).projection();
    }

    private static BigDecimal amount(String text) {
        return new BigDecimal(text);
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, amount(expected).compareTo(actual), actual::toPlainString);
    }
}
