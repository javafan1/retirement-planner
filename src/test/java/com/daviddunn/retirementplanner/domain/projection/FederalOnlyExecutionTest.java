package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.AccountPortfolio;
import com.daviddunn.retirementplanner.domain.financial.Expense;
import com.daviddunn.retirementplanner.domain.financial.ExpenseType;
import com.daviddunn.retirementplanner.domain.financial.GrowthCategory;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.financial.TraditionalIRA;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.tax.NiitUnsupportedInputException;
import com.daviddunn.retirementplanner.domain.tax.TaxFundingCalculator;
import com.daviddunn.retirementplanner.domain.tax.state.ProductionStateTaxService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.*;

class FederalOnlyExecutionTest {
    private static final List<StateTaxJurisdiction> STATES = List.of(StateTaxJurisdiction.values());

    private final ProjectionEngine engine = new ProjectionEngine(new TaxFundingCalculator(
            new ProductionStateTaxService(STATES.stream()
                    .filter(state -> state.productionAdmitted() && state != StateTaxJurisdiction.AR)
                    .collect(Collectors.toMap(state -> state, state -> request -> {
                        throw new AssertionError("State adapter called: " + state.name());
                    })))));

    @Test
    void catalogsExactlyFiftyPersistableResidences() throws Exception {
        assertEquals(50, STATES.size());
        assertEquals(50, STATES.stream().map(Enum::name).distinct().count());
        assertEquals(50, STATES.stream().map(StateTaxJurisdiction::displayName).distinct().count());
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        for (var state : STATES) {
            assertSame(state, StateTaxJurisdiction.fromCode(state.name()));
            assertEquals("\"" + state.name() + "\"", mapper.writeValueAsString(state));
            assertSame(state, mapper.readValue(mapper.writeValueAsString(state), StateTaxJurisdiction.class));
        }
        for (String code : List.of("DC", "PR", "XX", "fl", "1")) {
            assertThrows(IllegalArgumentException.class, () -> StateTaxJurisdiction.fromCode(code));
        }
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(booleans = {false, true})
    void ordinaryPensionSpendingAndMedicareRemainEquivalentOverMultipleYears(boolean married) {
        var date = LocalDate.of(2026, 1, 1);
        var primary = new Person("Synthetic", "Primary", LocalDate.of(1960, 1, 1));
        primary.addIncomeSource(new com.daviddunn.retirementplanner.domain.income.Pension(
                "Synthetic pension", AccountOwnership.PRIMARY, date, null, new BigDecimal("3000"), BigDecimal.ZERO));
        var household = married
                ? new Household(primary, new Person("Synthetic", "Spouse", LocalDate.of(1962, 1, 1)))
                : new Household(primary);
        var portfolio = new AccountPortfolio(List.of(
                new TraditionalIRA("Synthetic primary IRA", AccountOwnership.PRIMARY, new BigDecimal("500000")),
                new com.daviddunn.retirementplanner.domain.financial.SavingsAccount(
                        "Synthetic cash", AccountOwnership.PRIMARY, new BigDecimal("1000"))));
        if (married) {
            portfolio.addAccount(new TraditionalIRA("Synthetic spouse IRA", AccountOwnership.SPOUSE,
                    new BigDecimal("200000")));
        }
        household.addExpense(new Expense("Synthetic spending", new BigDecimal("85000")));
        var plan = new RetirementPlan(household, portfolio,
                new PlanningAssumptions(new BigDecimal("0.02"), BigDecimal.ZERO, 4, date));
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        plan.addNonInvestableAsset(new com.daviddunn.retirementplanner.domain.noninvestable.NonInvestableAsset(
                "Synthetic property", new BigDecimal("150000"), new BigDecimal("0.02")));
        var rows = compareAcrossStates(plan);
        assertEquals(4, rows.size());
        for (var row : rows) {
            assertTrue(row.getFederalIncomeTax().signum() > 0);
            assertTrue(row.getTaxFundingWithdrawal().signum() > 0);
            assertTrue(row.getAnnualMedicarePremium().signum() > 0);
        }
    }

    @ParameterizedTest
    @CsvSource({"true,true,2040", "true,false,2040", "false,true,2040", "false,false,2040",
            "true,false,2033", "false,true,2033"})
    void successionAndCashFlowsAreStateNeutral(boolean primaryDies, boolean beneficiary, int year) {
        var plan = SpousalIraRmdExecutionTest.fixture(primaryDies ? DeathScenario.PRIMARY_DIES : DeathScenario.SPOUSE_DIES,
                year, "202000", "246000", false);
        if (year == 2040) plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, year, "202000", "246000");
        else if (beneficiary) SpousalBeneficiaryIraRmdExecutionTest.select(plan);
        for (var account : List.copyOf(plan.getAccountPortfolio().getAccounts())) {
            if (account.getType() == AccountType.ROTH_IRA) plan.getAccountPortfolio().removeAccount(account);
        }
        assertEquals(FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED,
                engine.federalRetirementDecision(plan).status());
        var rows = compareAcrossStates(plan);
        assertTrue(rows.stream().anyMatch(row -> row.getAnnualMedicarePremium().signum() > 0));
        if (year == 2040) {
            var first = rows.getFirst();
            assertTrue(first.getRequiredMinimumDistribution().signum() > 0);
            assertTrue(first.getIncomeSources().stream().anyMatch(row -> row.successorRmd().isPresent()));
        }
    }

    @ParameterizedTest
    @EnumSource(value = RothConversionStrategy.class, names = {"FIXED_AMOUNT", "CUSTOM_TAXABLE_INCOME_TARGET"})
    void ordinaryConversionFundsFederalTaxAndNeverPricesStateTax(RothConversionStrategy strategy) {
        var plan = ordinary(FinancialCalculationMode.BASIC);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2026,
                strategy == RothConversionStrategy.FIXED_AMOUNT ? new BigDecimal("50000") : BigDecimal.ZERO,
                RothConversionStopRule.NEVER, strategy, RothConversionFrequency.ONE_TIME,
                strategy == RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET ? new BigDecimal("60000") : null));
        var row = compareAcrossStates(plan).getFirst();
        assertTrue(row.getRothConversion().signum() > 0);
        assertTrue(row.getFederalIncomeTax().signum() > 0);
        assertTrue(row.getTaxFundingWithdrawal().signum() > 0);
        if (strategy == RothConversionStrategy.FIXED_AMOUNT) {
            assertEquals(0, new BigDecimal("50000").compareTo(row.getRothConversion()));
        } else {
            assertTrue(new BigDecimal("60000").subtract(row.getFederalTaxableIncome()).abs()
                    .compareTo(new BigDecimal("0.01")) <= 0);
        }
    }

    @Test
    void unsupportedFederalFactsAndEnabledStateAdmissionRemainDistinct() {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, true, 2040, "202000", "246000");
        for (var state : STATES) {
            select(plan, state);
            assertEquals(SpousalIraRmdUnavailable.Reason.UNSUPPORTED_POLICY_OR_ACCOUNT,
                    assertThrows(SpousalIraRmdUnavailable.class, () -> engine.projectFederalOnly(plan)).reason());
        }
        var ordinary = ordinary(FinancialCalculationMode.BASIC);
        select(ordinary, StateTaxJurisdiction.CA);
        assertThrows(IllegalArgumentException.class, () -> engine.projectWithOutcome(ordinary));
        select(ordinary, StateTaxJurisdiction.FL);
        assertThrows(AssertionError.class, () -> engine.projectWithOutcome(ordinary));
    }

    @Test
    void advancedPreservesComputedNiitAndFederalSourceRefusal() {
        var plan = ordinary(FinancialCalculationMode.ADVANCED);
        assertTrue(compareAcrossStates(plan).getFirst().getIncomeSources().stream().anyMatch(
                row -> row.kind() == IncomeSourceAttribution.Kind.NIIT_EVIDENCE));
        var brokerage = new com.daviddunn.retirementplanner.domain.financial.BrokerageAccount(
                "Synthetic brokerage", AccountOwnership.PRIMARY, BigDecimal.ONE);
        plan.getAccountPortfolio().addAccount(brokerage);
        for (var state : STATES) {
            select(plan, state);
            assertThrows(NiitUnsupportedInputException.class, () -> engine.projectFederalOnly(plan));
        }
    }

    @Test
    void conditionalAnnuityReceiptsBypassStateAdmissionAndReachFederalTax() {
        var plan = NonqualifiedAnnuityFinancialTest.fixture(true);
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        assertTrue(compareAcrossStates(plan).getFirst().getIncomeSources().stream().anyMatch(
                source -> source.kind() == IncomeSourceAttribution.Kind.NONQUALIFIED_ANNUITY
                        && source.modeledTaxableAmount().orElseThrow().signum() > 0));
        select(plan, StateTaxJurisdiction.AR);
        assertThrows(ArkansasProjectionUnavailableException.class, () -> engine.projectWithOutcome(plan));
    }

    @Test
    void independentSurvivorDivisorAndDeathYearOwnerObligations() {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, true, 2040, "808000", "246000");
        plan.getAccountPortfolio().getAccounts().stream().filter(account -> account.getType() == AccountType.ROTH_IRA)
                .toList().forEach(plan.getAccountPortfolio()::removeAccount);
        var years = compareAcrossStates(plan);
        var death = years.getFirst();
        // Age 80: 808,000 / 20.2. Age 75: 246,000 / 24.6.
        money("50000", death.getRequiredMinimumDistribution());
        money("50000", death.getAdjustedGrossIncome());
        money("1780", death.getFederalIncomeTax());
        money("768000", death.getEndingAccountSnapshots().getFirst().getEndingBalance());
        var receipt = death.getIncomeSources().stream().filter(row -> row.successorRmd().isPresent()).findFirst().orElseThrow();
        assertEquals(AccountOwnership.SPOUSE, receipt.owner().orElseThrow());
        assertEquals(AccountOwnership.PRIMARY, receipt.account().orElseThrow().owner());
        money("40000", receipt.grossAmount());
        var obligation = years.get(1).beneficiaryIraRmd();
        assertEquals(2041, obligation.firstDistributionYear());
        money("14.1", obligation.divisor());
        // 768,000 / 14.1, rounded to cents, on the original deceased occurrence.
        money("54468.09", obligation.requiredAmount());
    }

    @Test
    void insufficientFederalLiquidityHasTheSameFailureAcrossAllStates() {
        var plan = ordinary(FinancialCalculationMode.BASIC);
        plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("1000"));
        plan.getHousehold().addExpense(new Expense("Synthetic spending", new BigDecimal("5000")));
        FundingFailure reference = null;
        for (var state : STATES) {
            select(plan, state);
            var refused = assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class,
                    engine.projectFederalOnly(plan), state.name());
            assertTrue(refused.completedYears().isEmpty());
            if (reference == null) reference = refused.fundingFailure();
            else assertEquals(reference, refused.fundingFailure(), state.name());
        }
    }

    @Test
    void federalSuccessionEvidenceAndAdvancedModeRefuseAcrossAllStates() {
        for (boolean advanced : List.of(false, true)) {
            var plan = SpousalIraDeathYearExecutionTest.opening(true, true, 2040, "202000", "246000");
            plan.getAccountPortfolio().getAccounts().stream().filter(account -> account.getType() == AccountType.ROTH_IRA)
                    .toList().forEach(plan.getAccountPortfolio()::removeAccount);
            if (advanced) plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
            else plan.getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(null);
            SpousalIraRmdUnavailable reference = null;
            for (var state : STATES) {
                select(plan, state);
                var refusal = assertThrows(SpousalIraRmdUnavailable.class, () -> engine.projectFederalOnly(plan), state.name());
                if (reference == null) reference = refusal;
                else {
                    assertEquals(reference.reason(), refusal.reason(), state.name());
                    assertEquals(reference.getMessage(), refusal.getMessage(), state.name());
                }
            }
        }
    }

    @Test
    void positiveAdvancedNiitUsesFederalEvidenceAcrossAllStates() {
        var plan = NonqualifiedAnnuityFinancialTest.fixture(true);
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2030, new BigDecimal("294240"),
                RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME));
        var row = compareAcrossStates(plan).getFirst();
        // AGI = 294,240 conversion + 5,760 taxable annuity. Only the annuity is net investment income.
        money("300000", row.getAdjustedGrossIncome());
        money("267800", row.getFederalTaxableIncome());
        money("294240", row.getRothConversion());
        money("218.88", row.getIncomeSources().stream().flatMap(source -> source.niit().stream()).findFirst().orElseThrow().tax());
        money("10639.20", row.getAnnualMedicarePremium());
        money("1454073.92", row.getEndingInvestableAssets());
    }

    @Test
    void independentJointTaxFundingFixedPoint() {
        var date = LocalDate.of(2026, 1, 1);
        var household = new Household(new Person("Synthetic", "Primary", LocalDate.of(1965, 1, 1)),
                new Person("Synthetic", "Spouse", LocalDate.of(1966, 1, 1)));
        household.addExpense(new Expense("Synthetic one-time expense", new BigDecimal("41200"),
                GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
        var plan = new RetirementPlan(household, new AccountPortfolio(List.of(
                new TraditionalIRA("Synthetic IRA", AccountOwnership.PRIMARY, new BigDecimal("100000")))),
                new PlanningAssumptions(BigDecimal.ZERO, BigDecimal.ZERO, 1, date));
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        var row = compareAcrossStates(plan).getFirst();
        // t = .10 × (41,200 + t − 32,200), hence t = 1,000 and gross withdrawals = 42,200.
        money("32200", row.getFederalStandardDeduction());
        money("10000", row.getFederalTaxableIncome());
        money("1000", row.getFederalIncomeTax());
        money("1000", row.getTaxFundingWithdrawal());
        money("42200", row.getPortfolioWithdrawal());
        money("57800", row.getEndingAccountSnapshots().getFirst().getEndingBalance());
        money("0", row.getAnnualMedicarePremium());
    }

    private static void money(String expected, BigDecimal actual) {
        assertTrue(new BigDecimal(expected).subtract(actual).abs().compareTo(new BigDecimal("0.01")) <= 0,
                () -> "Expected " + expected + " but was " + actual);
    }

    @Test
    void federalTaxAndMedicareFundingReconcileToPrincipal() {
        var plan = ordinary(FinancialCalculationMode.BASIC);
        plan.getHousehold().getPrimaryPerson().setBirthDate(LocalDate.of(1958, 1, 1));
        var date = LocalDate.of(2026, 1, 1);
        plan.getHousehold().addExpense(new Expense(
                "Synthetic spending", new BigDecimal("41200"), GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
        var row = compareAcrossStates(plan).getFirst();
        assertTrue(row.getAnnualMedicarePremium().signum() > 0);
        assertTrue(row.getFederalIncomeTax().signum() > 0);
        assertTrue(row.getFederalIncomeTax().subtract(row.getTaxFundingWithdrawal()).abs()
                .compareTo(new BigDecimal("0.01")) <= 0);
        assertTrue(new BigDecimal("41200").add(row.getAnnualMedicarePremium()).add(row.getTaxFundingWithdrawal())
                .subtract(row.getPortfolioWithdrawal()).abs().compareTo(new BigDecimal("0.01")) <= 0);
        var expectedClosing = new BigDecimal("500000").subtract(row.getPortfolioWithdrawal())
                .add(row.getRetainedHouseholdSurplus()).setScale(2, java.math.RoundingMode.HALF_UP);
        assertEquals(expectedClosing, row.getEndingInvestableAssets());
    }

    private List<ProjectionYear> compareAcrossStates(RetirementPlan plan) {
        List<ProjectionYear> reference = null;
        List<?> referenceGraph = null;
        var decision = engine.federalRetirementDecision(plan);
        for (var state : STATES) {
            select(plan, state);
            assertEquals(decision, engine.federalRetirementDecision(plan));
            var completed = assertInstanceOf(ProjectionExecutionResult.Completed.class, engine.projectFederalOnly(plan));
            assertEquals(ProjectionEngine.FEDERAL_ONLY_POLICY, completed.federalOnly().executionPolicy());
            assertEquals(decision, completed.federalOnly().retirementDecision());
            var rows = completed.completedYears();
            assertFalse(rows.isEmpty());
            for (var row : rows) {
                assertEquals(state, row.getStateTaxJurisdiction());
                assertTrue(row.stateLocalTaxesDisabled());
                assertEquals(BigDecimal.ZERO, row.getStateIncomeTax());
                assertTrue(row.stateTaxCalculation().isEmpty());
                assertTrue(row.arkansasValidationTax().isEmpty());
            }
            assertThrows(IllegalArgumentException.class, () -> RetainedProjectionSnapshot.capture(completed.projection()));
            var nonInvestable = new com.daviddunn.retirementplanner.domain.noninvestable.NonInvestableAssetProjectionService()
                    .project(plan.getNonInvestableAssets(), completed.projection().getStartYear(),
                            completed.projection().getEndYear());
            var graph = List.of(
                    completed.federalOnly(),
                    RetainedProjectionSnapshot.captureFederalOnly(completed),
                    nonInvestable.stream().map(com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot
                            .NonInvestableYear::capture).toList());
            if (reference == null) {
                reference = rows;
                referenceGraph = graph;
            } else {
                assertEquals(referenceGraph, graph, state.name());
                assertEquals(reference.stream().map(FederalOnlyExecutionTest::financialFacts).toList(),
                        rows.stream().map(FederalOnlyExecutionTest::financialFacts).toList(), state.name());
            }
        }
        return reference;
    }

    private static List<?> financialFacts(ProjectionYear row) {
        return java.util.Arrays.asList(row.getCalendarYear(), row.getBeginningInvestableAssets(), row.getInvestmentGrowth(),
                row.getAnnualExpenses(), row.getRequiredMinimumDistribution(), row.getRmdDistributedBeforeProjection(),
                row.getRmdDistributedInProjection(), row.beneficiaryIraRmd(), row.getPortfolioWithdrawal(),
                row.getTaxFundingWithdrawal(), row.getAdjustedGrossIncome(), row.getFederalTaxableIncome(),
                row.getTaxableSocialSecurity(), row.getFederalIncomeTax(), row.getAnnualMedicarePremium(),
                row.getEndingInvestableAssets(), row.getAfterTaxEstateValue(), row.getRothConversion(),
                row.getHouseholdCashSettlement(), row.getAnnualPartBPremium(), row.getAnnualPartDPremium(),
                row.getEndingRetainedNonQualifiedAssets(), row.getFederalStandardDeduction(), row.getRequestedRothConversion(),
                row.getEndingAccountSnapshots().stream().map(ProjectedAccountSnapshot::getEndingBalance).toList(),
                row.getIncomeSources().stream().map(receipt -> List.of(receipt.kind(), receipt.purpose(), receipt.owner(),
                        receipt.account(), receipt.grossAmount(), receipt.modeledTaxableAmount(), receipt.taxYear(),
                        receipt.successorRmd().map(IncomeSourceAttribution.SuccessorRmd::treatment),
                        receipt.successorOrdinary().map(IncomeSourceAttribution.SuccessorOrdinary::treatment),
                        receipt.niit())).toList());
    }

    private static RetirementPlan ordinary(FinancialCalculationMode mode) {
        var household = new Household(new Person("Synthetic", "Participant", LocalDate.of(1966, 1, 1)));
        var portfolio = new AccountPortfolio(List.of(
                new TraditionalIRA("Original IRA", AccountOwnership.PRIMARY, new BigDecimal("500000")),
                new RothIRA("Roth IRA", AccountOwnership.PRIMARY, BigDecimal.ZERO)));
        var plan = new RetirementPlan(household, portfolio,
                new PlanningAssumptions(BigDecimal.ZERO, BigDecimal.ZERO, 1, LocalDate.of(2026, 1, 1)));
        plan.setFinancialCalculationMode(mode);
        return plan;
    }

    private static void select(RetirementPlan plan, StateTaxJurisdiction state) {
        plan.setPlanningAssumptions(plan.getPlanningAssumptions().withStateTaxAssumptions(StateTaxAssumptions.simplified(state)));
    }
}
