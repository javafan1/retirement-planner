package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;

import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.AccountFactory;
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

public class FederalOnlyExecutionTest {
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
    @CsvSource({"FIXED_AMOUNT,TRADITIONAL_IRA", "CUSTOM_TAXABLE_INCOME_TARGET,TRADITIONAL_IRA",
            "FIXED_AMOUNT,SEP_IRA", "CUSTOM_TAXABLE_INCOME_TARGET,SEP_IRA",
            "FIXED_AMOUNT,SIMPLE_IRA", "CUSTOM_TAXABLE_INCOME_TARGET,SIMPLE_IRA",
            "FIXED_AMOUNT,TRADITIONAL_GOVERNMENTAL_457B", "CUSTOM_TAXABLE_INCOME_TARGET,TRADITIONAL_GOVERNMENTAL_457B"})
    void ordinaryConversionFundsFederalTaxAndNeverPricesStateTax(RothConversionStrategy strategy, AccountType source) {
        var plan = ordinary(FinancialCalculationMode.BASIC);
        if (source != AccountType.TRADITIONAL_IRA) replaceIraProduct(plan, 0, source);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2026,
                strategy == RothConversionStrategy.FIXED_AMOUNT ? new BigDecimal("50000") : BigDecimal.ZERO,
                RothConversionStopRule.NEVER, strategy, RothConversionFrequency.ONE_TIME,
                strategy == RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET ? new BigDecimal("60000") : null));
        var row = compareAcrossStates(plan, source.requiresExpandedEmployerFederalProfile()
                ? ProjectionEngine.FEDERAL_ONLY_EXPANDED_EMPLOYER_POLICY : ProjectionEngine.FEDERAL_ONLY_POLICY).getFirst();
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
        plan.getAccountPortfolio().addAccount(new com.daviddunn.retirementplanner.domain.financial.Roth401K(
                "Synthetic employer Roth", AccountOwnership.PRIMARY, new BigDecimal("50000")));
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
        var row = compareAcrossStates(jointTaxFundingFixture()).getFirst();
        assertJointTaxFunding(row);
    }

    public static RetirementPlan jointTaxFundingFixture() {
        var date = LocalDate.of(2026, 1, 1);
        var household = new Household(new Person("Synthetic", "Primary", LocalDate.of(1965, 1, 1)),
                new Person("Synthetic", "Spouse", LocalDate.of(1966, 1, 1)));
        household.addExpense(new Expense("Synthetic one-time expense", new BigDecimal("41200"),
                GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
        var plan = new RetirementPlan(household, new AccountPortfolio(List.of(
                new TraditionalIRA("Synthetic IRA", AccountOwnership.PRIMARY, new BigDecimal("100000")))),
                new PlanningAssumptions(BigDecimal.ZERO, BigDecimal.ZERO, 1, date));
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        return plan;
    }

    public static void assertJointTaxFunding(ProjectionYear row) {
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

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void mixedOriginalIrasKeepMandatoryObligationsAndRothAuthority(boolean primaryDies, boolean beneficiary) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, 2040, "808000", "246000");
        var accounts = plan.getAccountPortfolio();
        accounts.getAccounts().stream().filter(account -> account.getType() == AccountType.ROTH_IRA)
                .toList().forEach(accounts::removeAccount);
        var decedent = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        accounts.addAccount(new RothIRA("Synthetic deceased Roth", decedent, new BigDecimal("100000")));
        accounts.addAccount(new RothIRA("Synthetic survivor Roth", survivor, new BigDecimal("20000")));
        var rows = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_MIXED_IRAS_POLICY);
        money("50000", rows.getFirst().getRequiredMinimumDistribution());
        money("50000", rows.getFirst().getAdjustedGrossIncome());
        money("1780", rows.getFirst().getFederalIncomeTax());
        money("2434.80", rows.getFirst().getAnnualMedicarePremium());
        money("100000", rows.getFirst().getEndingAccountSnapshots().get(2).getEndingBalance());
        if (beneficiary) money("54468.09", rows.get(1).beneficiaryIraRmd().requiredAmount());
        else assertNull(rows.get(1).beneficiaryIraRmd());
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class, engine.projectFederalOnly(plan));
        var event = result.rothSuccession().ownAccounts().getFirst();
        assertEquals(decedent, event.source().owner());
        assertEquals(survivor, event.survivor());
        assertEquals(LocalDate.of(2041, 1, 1), event.effectiveDate());
        money("100000", event.openingPrincipal());
        assertTrue(result.rothSuccession().transfers().isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"true,2040", "true,2041", "false,2040", "false,2041"})
    void mixedFundingCannotAccessDeceasedRothUntilFollowingJanuary(boolean primaryDies, int spendingYear,
            @org.junit.jupiter.api.io.TempDir java.nio.file.Path directory) throws Exception {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, true, 2040, "0", "1000", 1977, 1978);
        var accounts = plan.getAccountPortfolio();
        accounts.getAccounts().stream().filter(account -> account.getType() == AccountType.ROTH_IRA
                        || account instanceof com.daviddunn.retirementplanner.domain.financial.CheckingAccount)
                .toList().forEach(accounts::removeAccount);
        var decedent = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        accounts.addAccount(new RothIRA("Synthetic deceased Roth", decedent, new BigDecimal("100000")));
        var date = LocalDate.of(spendingYear, 1, 1);
        plan.getHousehold().addExpense(new Expense("Synthetic one-time expense", new BigDecimal("2000"),
                GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
        if (spendingYear == 2040) {
            var refused = assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class, engine.projectFederalOnly(plan));
            assertTrue(refused.completedYears().isEmpty());
            money("1000", refused.fundingFailure().availableAmount());
            return;
        }
        var rows = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_MIXED_IRAS_POLICY);
        var year = rows.getLast();
        money("0", year.getRequiredMinimumDistribution());
        money("2000", year.getPortfolioWithdrawal());
        money("1000", year.getAdjustedGrossIncome());
        money("0", year.getFederalIncomeTax());
        money("99000", year.getEndingAccountSnapshots().getLast().getEndingBalance());
        var receipt = year.getIncomeSources().stream().filter(source ->
                source.account().filter(account -> account.type() == AccountType.ROTH_IRA).isPresent()).findFirst().orElseThrow();
        assertEquals(decedent, receipt.account().orElseThrow().owner());
        assertEquals(survivor, receipt.owner().orElseThrow());
        money("1000", receipt.grossAmount());
        money("0", receipt.modeledTaxableAmount().orElseThrow());

        var controller = new com.daviddunn.retirementplanner.ui.controller.ApplicationController(
                new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository(),
                new com.daviddunn.retirementplanner.persistence.JsonApplicationSettingsRepository(directory.resolve("settings.json")));
        controller.getSettingsService().savePreferences(
                com.daviddunn.retirementplanner.application.settings.ApplicationTheme.LIGHT,
                null, null, false, FinancialCalculationMode.BASIC, false).toCompletableFuture().get();
        controller.newPlan(plan);
        assertNotNull(controller.getCurrentProjection());
        var frozen = controller.getAcceptedProjectionSnapshot();
        var replayed = frozen.restoreProjection().getYears().getLast();
        var direct = assertInstanceOf(ProjectionExecutionResult.Completed.class, engine.projectFederalOnly(plan));
        assertEquals(RetainedProjectionSnapshot.captureFederalOnly(direct), frozen.annual());
        var replayedRoth = replayed.getIncomeSources().stream().filter(source -> source.successorOrdinary().isPresent())
                .findFirst().orElseThrow();
        assertEquals(decedent, replayedRoth.account().orElseThrow().owner());
        assertEquals(survivor, replayedRoth.owner().orElseThrow());
        money("0", replayedRoth.modeledTaxableAmount().orElseThrow());
    }

    @Test
    void mixedRothSuccessorPrincipalGrowsOnceInEachYear() {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, false, 2040, "0", "0", 1977, 1978);
        var accounts = plan.getAccountPortfolio();
        accounts.getAccounts().stream().filter(account -> account.getType() == AccountType.ROTH_IRA
                        || account instanceof com.daviddunn.retirementplanner.domain.financial.CheckingAccount)
                .toList().forEach(accounts::removeAccount);
        accounts.addAccount(new RothIRA("Synthetic Roth growth", AccountOwnership.PRIMARY, new BigDecimal("100000")));
        var assumptions = plan.getPlanningAssumptions();
        var growth = new EconomicAssumptions(new BigDecimal("0.05"), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
                .withSpousalInheritance(assumptions.getEconomicAssumptions().getSpousalInheritance());
        plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(growth));
        var rows = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_MIXED_IRAS_POLICY);
        money("105000", rows.getFirst().getEndingAccountSnapshots().getLast().getEndingBalance());
        money("110250", rows.getLast().getEndingAccountSnapshots().getLast().getEndingBalance());
        for (var row : rows) {
            money("0", row.getRequiredMinimumDistribution());
            money("0", row.getAdjustedGrossIncome());
            money("0", row.getFederalIncomeTax());
        }
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void decedentAndBeneficiaryMinimumsDoNotBlockSurvivorConversion(boolean primaryDies, boolean beneficiary) {
        var plan = survivorConversionPlan(primaryDies, beneficiary, 1970, "100000");
        configureSurvivorSchedule(plan, 2040, RothRmdSchedulingPolicy.PERMANENTLY_STOP_AT_FIRST_RMD,
                RothConversionStrategy.FIXED_AMOUNT, false);
        var years = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_SURVIVOR_CONVERSION_POLICY);
        var death = years.getFirst();
        money("40000", death.getRequiredMinimumDistribution());
        money("20000", death.getRothConversion());
        money("60000", death.getAdjustedGrossIncome());
        money("2840", death.getFederalIncomeTax());
        money("2434.80", death.getAnnualMedicarePremium());
        money("768000", death.getEndingAccountSnapshots().getFirst().getEndingBalance());
        money("80000", death.getEndingAccountSnapshots().get(1).getEndingBalance());
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        for (var row : years) {
            money("20000", row.getRothConversion());
            var conversion = row.getIncomeSources().stream()
                    .filter(source -> source.kind() == IncomeSourceAttribution.Kind.ROTH_CONVERSION).findFirst().orElseThrow();
            assertEquals(survivor, conversion.account().orElseThrow().owner());
            assertEquals(survivor, conversion.destination().orElseThrow().owner());
            money("20000", conversion.modeledTaxableAmount().orElseThrow());
        }
        if (beneficiary) assertTrue(years.getLast().beneficiaryIraRmd().requiredAmount().signum() > 0);
    }

    @ParameterizedTest
    @CsvSource({"true,SKIP_POSITIVE_RMD_YEARS,false", "false,PERMANENTLY_STOP_AT_FIRST_RMD,false",
            "true,SKIP_POSITIVE_RMD_YEARS,true", "false,PERMANENTLY_STOP_AT_FIRST_RMD,true"})
    void survivorOwnMinimumStillTriggersCutoff(boolean primaryDies, RothRmdSchedulingPolicy policy, boolean rollover) {
        var plan = survivorConversionPlan(primaryDies, true, 1965, "246000");
        if (rollover) replaceOriginalIraWithRollover(plan, primaryDies ? 1 : 0);
        configureSurvivorSchedule(plan, 2040, policy, RothConversionStrategy.FIXED_AMOUNT, false);
        var row = compareAcrossStates(plan, rollover ? ProjectionEngine.FEDERAL_ONLY_ROLLOVER_CONVERSION_POLICY
                : ProjectionEngine.FEDERAL_ONLY_SURVIVOR_CONVERSION_POLICY).getFirst();
        money("50000", row.getRequiredMinimumDistribution());
        money("0", row.getRothConversion());
    }

    @ParameterizedTest
    @CsvSource({"true,TRADITIONAL_IRA", "false,TRADITIONAL_IRA", "true,ROLLOVER_IRA", "false,ROLLOVER_IRA",
            "true,TRADITIONAL_401K", "false,TRADITIONAL_401K", "true,TRADITIONAL_403B", "false,TRADITIONAL_403B"})
    void permanentStopRemembersTheSurvivorButCanResumeAfterDecedentOnlyEvent(
            boolean survivorAlreadyHadRmd, AccountType family) {
        var plan = survivorConversionPlan(true, false, survivorAlreadyHadRmd ? 1964 : 1970, "246000");
        var old = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(old.getEconomicAssumptions(), old.getTaxAssumptions(),
                old.getWithdrawalAssumptions(), old.getDeathScenarioAssumptions(), 3, LocalDate.of(2039, 1, 1),
                old.getStateTaxAssumptions()));
        var positions = plan.getAccountPortfolio().getAccounts();
        for (int index = 0; index < 2; index++) {
            var account = positions.get(index);
            account.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                    2039, account.getCurrentBalance(), BigDecimal.ZERO, true));
        }
        if (family == AccountType.ROLLOVER_IRA) replaceOriginalIraWithRollover(plan, 0);
        if (family == AccountType.TRADITIONAL_403B) replaceWithContract(plan, 0);
        if (family == AccountType.TRADITIONAL_401K) {
            var original = positions.getFirst();
            var employer = new com.daviddunn.retirementplanner.domain.financial.Traditional401K(
                    "Synthetic decedent employer", original.getOwnership(), original.getCurrentBalance());
            employer.setOpeningRmdAccountData(original.getOpeningRmdAccountData());
            plan.getAccountPortfolio().replaceAccount(original, employer);
        }
        configureSurvivorSchedule(plan, 2039, RothRmdSchedulingPolicy.PERMANENTLY_STOP_AT_FIRST_RMD,
                RothConversionStrategy.FIXED_AMOUNT, false);
        var executionPolicy = switch (family) {
            case TRADITIONAL_401K -> ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY;
            case TRADITIONAL_403B -> ProjectionEngine.FEDERAL_ONLY_403B_POLICY;
            case ROLLOVER_IRA -> ProjectionEngine.FEDERAL_ONLY_ROLLOVER_CONVERSION_POLICY;
            default -> ProjectionEngine.FEDERAL_ONLY_SURVIVOR_CONVERSION_POLICY;
        };
        var rows = compareAcrossStates(plan, executionPolicy);
        assertTrue(rows.getFirst().getRequiredMinimumDistribution().signum() > 0);
        money("0", rows.getFirst().getRothConversion());
        for (var row : rows.subList(1, 3)) money(survivorAlreadyHadRmd ? "0" : "20000", row.getRothConversion());
    }

    @Test
    void ownerSuccessorConversionAndBracketTargetUseTheActualAuthorizedPrincipal() {
        var plan = survivorConversionPlan(true, false, 1970, "0");
        configureSurvivorSchedule(plan, 2040, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR,
                RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET, true);
        var rows = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_SURVIVOR_CONVERSION_POLICY);
        money("0", rows.getFirst().getRothConversion());
        var next = rows.getLast();
        // No ordinary taxable income or applicable owner minimum. A 16,100 single deduction
        // and 20,000 custom taxable-income target produce 36,100 of room.
        money("36100", next.getRothConversion());
        money("20000", next.getFederalTaxableIncome());
        var source = next.getIncomeSources().stream().filter(receipt -> receipt.successorConversion().isPresent())
                .findFirst().orElseThrow();
        assertEquals(AccountOwnership.PRIMARY, source.account().orElseThrow().owner());
        assertEquals(AccountOwnership.SPOUSE, source.destination().orElseThrow().owner());
        money("731900", next.getEndingAccountSnapshots().getFirst().getEndingBalance());
    }

    @Test
    void effectiveOwnerSuccessorMinimumTriggersSkipInTheFollowingYear() {
        var plan = survivorConversionPlan(true, false, 1965, "0");
        configureSurvivorSchedule(plan, 2040, RothRmdSchedulingPolicy.SKIP_POSITIVE_RMD_YEARS,
                RothConversionStrategy.FIXED_AMOUNT, true);
        var rows = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_SURVIVOR_CONVERSION_POLICY);
        money("40000", rows.getFirst().getRequiredMinimumDistribution());
        money("0", rows.getFirst().getRothConversion());
        // Sole effective-owner IRA starts 2041 with 768,000, age 76 uses divisor 23.7.
        money("32405.06", rows.getLast().getRequiredMinimumDistribution());
        money("0", rows.getLast().getRothConversion());
    }

    @Test
    void hypotheticalDecedentMinimumDoesNotEndTheSurvivorsSchedule() {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, false, 2033, "100000", "100000", 1960, 1970);
        var assumptions = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(assumptions.getEconomicAssumptions(), assumptions.getTaxAssumptions(),
                assumptions.getWithdrawalAssumptions(), assumptions.getDeathScenarioAssumptions(), 4,
                assumptions.getProjectionStartDate(), assumptions.getStateTaxAssumptions()));
        configureSurvivorSchedule(plan, 2033, RothRmdSchedulingPolicy.PERMANENTLY_STOP_AT_FIRST_RMD,
                RothConversionStrategy.FIXED_AMOUNT, false);
        var year = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_SURVIVOR_CONVERSION_POLICY).get(2);
        assertEquals(2035, year.getCalendarYear());
        money("0", year.getRequiredMinimumDistribution());
        money("20000", year.getRothConversion());
    }

    @ParameterizedTest
    @CsvSource({"TRADITIONAL_IRA", "ROLLOVER_IRA", "TRADITIONAL_401K", "TRADITIONAL_403B"})
    void conversionTaxFundingFeedsBackIntoFederallyTaxableIncome(AccountType family) {
        var plan = family == AccountType.TRADITIONAL_401K
                ? SpousalPostRbd401kExecutionTest.fixture(true, 2030, 1968, 1970, "100000", "100000")
                : SpousalIraDeathYearExecutionTest.opening(true, true, 2030, "100000", "100000", 1968, 1970);
        if (family == AccountType.ROLLOVER_IRA) replaceOriginalIraWithRollover(plan, 1);
        if (family == AccountType.TRADITIONAL_403B) replaceWithContract(plan, 0);
        var accounts = plan.getAccountPortfolio();
        accounts.getAccounts().stream().filter(account -> account instanceof com.daviddunn.retirementplanner.domain.financial.CheckingAccount)
                .toList().forEach(accounts::removeAccount);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2031, new BigDecimal("41200"), null,
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null,
                new RothConversionRequest.Scheduling(1, 2031, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR)));
        var policy = switch (family) {
            case TRADITIONAL_401K -> ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY;
            case TRADITIONAL_403B -> ProjectionEngine.FEDERAL_ONLY_403B_POLICY;
            case ROLLOVER_IRA -> ProjectionEngine.FEDERAL_ONLY_ROLLOVER_CONVERSION_POLICY;
            default -> ProjectionEngine.FEDERAL_ONLY_SURVIVOR_CONVERSION_POLICY;
        };
        var next = compareAcrossStates(plan, policy).getLast();
        // Single deduction 16,100. Tax T = 1,240 + .12 × (41,200 + T − 16,100 − 12,400).
        money("41200", next.getRothConversion());
        money("3140.91", next.getFederalIncomeTax());
        money("3140.91", next.getTaxFundingWithdrawal());
        money("44340.91", next.getAdjustedGrossIncome());
        money("196859.09", next.getEndingInvestableAssets());
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void originalRolloverOnlySuccessionAcrossAllStates(boolean primaryDies, boolean beneficiary) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, 2040, "808000", "246000");
        replaceOriginalIraWithRollover(plan, 0);
        replaceOriginalIraWithRollover(plan, 0);
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().stream().filter(account -> account.getType() == AccountType.ROTH_IRA)
                .toList().forEach(portfolio::removeAccount);
        var years = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_ROLLOVER_IRAS_POLICY);
        money("50000", years.getFirst().getRequiredMinimumDistribution());
        money("50000", years.getFirst().getAdjustedGrossIncome());
        money("1780", years.getFirst().getFederalIncomeTax());
        money("2434.80", years.getFirst().getAnnualMedicarePremium());
        if (beneficiary) money("54468.09", years.getLast().beneficiaryIraRmd().requiredAmount());
        else assertNull(years.getLast().beneficiaryIraRmd());
    }

    @Test
    void mixedRolloverBracketConversionAcrossAllStatesUsesEffectiveOwner() {
        var plan = survivorConversionPlan(true, false, 1970, "0");
        replaceOriginalIraWithRollover(plan, 0);
        configureSurvivorSchedule(plan, 2040, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR,
                RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET, true);
        var years = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_ROLLOVER_CONVERSION_POLICY);
        money("40000", years.getFirst().getRequiredMinimumDistribution());
        money("0", years.getFirst().getRothConversion());
        var next = years.getLast();
        money("36100", next.getRothConversion());
        money("20000", next.getFederalTaxableIncome());
        var receipt = next.getIncomeSources().stream().filter(source -> source.successorConversion().isPresent())
                .findFirst().orElseThrow();
        assertEquals(AccountType.ROLLOVER_IRA, receipt.account().orElseThrow().type());
        assertEquals(AccountOwnership.PRIMARY, receipt.account().orElseThrow().owner());
        assertEquals(AccountOwnership.SPOUSE, receipt.destination().orElseThrow().owner());
    }

    @Test
    void survivorRolloverRmdPrecedesFixedConversion() {
        var plan = survivorConversionPlan(true, true, 1965, "246000");
        replaceOriginalIraWithRollover(plan, 1);
        configureSurvivorSchedule(plan, 2040, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR,
                RothConversionStrategy.FIXED_AMOUNT, false);
        var years = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_ROLLOVER_CONVERSION_POLICY);
        var death = years.getFirst();
        money("50000", death.getRequiredMinimumDistribution());
        money("20000", death.getRothConversion());
        money("70000", death.getAdjustedGrossIncome());
        var source = death.getEndingAccountSnapshots().stream()
                .filter(snapshot -> snapshot.getAccount().getType() == AccountType.ROLLOVER_IRA)
                .findFirst().orElseThrow();
        money("216000", source.getEndingBalance());
        var destination = death.getEndingAccountSnapshots().stream().filter(snapshot ->
                snapshot.getAccount().getOwnership() == AccountOwnership.SPOUSE
                        && snapshot.getAccount().getType() == AccountType.ROTH_IRA).findFirst().orElseThrow();
        money("30000", destination.getEndingBalance());
        for (var row : years) {
            assertTrue(row.getIncomeSources().stream().anyMatch(receipt ->
                    receipt.kind() == IncomeSourceAttribution.Kind.ROTH_CONVERSION
                            && receipt.account().orElseThrow().type() == AccountType.ROLLOVER_IRA));
        }
    }

    @Test
    void ownerRmdGroupsTraditionalAndRolloverAndKeepsActualPayingOccurrence() {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, false, 2040, "808000", "246000");
        var portfolio = plan.getAccountPortfolio();
        var rollover = new com.daviddunn.retirementplanner.domain.financial.RolloverIRA(
                "Synthetic second survivor IRA", AccountOwnership.SPOUSE, new BigDecimal("246000"));
        rollover.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                2040, new BigDecimal("246000"), BigDecimal.ZERO, false));
        portfolio.addAccount(rollover);
        var row = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_ROLLOVER_IRAS_POLICY).getFirst();
        money("60000", row.getRequiredMinimumDistribution());
        money("60000", row.getAdjustedGrossIncome());
        var survivorIra = row.getEndingAccountSnapshots().stream().filter(snapshot ->
                snapshot.getAccount().getOwnership() == AccountOwnership.SPOUSE
                        && snapshot.getAccount().getType() == AccountType.TRADITIONAL_IRA).findFirst().orElseThrow();
        money("226000", survivorIra.getEndingBalance());
        money("246000", row.getEndingAccountSnapshots().getLast().getEndingBalance());
        portfolio.addAccount(new com.daviddunn.retirementplanner.domain.financial.Roth401K(
                "Synthetic survivor Roth employer", AccountOwnership.SPOUSE, BigDecimal.ONE));
        var withSurvivorRoth = assertInstanceOf(ProjectionExecutionResult.Completed.class, engine.projectFederalOnly(plan));
        money("60000", withSurvivorRoth.completedYears().getFirst().getRequiredMinimumDistribution());
        assertNull(withSurvivorRoth.rothSuccession());
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void employerPostRbdSettlesAcrossAllStates(boolean primaryDies, boolean beneficiary) {
        var plan = SpousalPostRbd401kExecutionTest.fixture(primaryDies, 2040, 1960, 1965, "808000", "0");
        plan.getAccountPortfolio().getAccounts().getFirst().setRetirementParticipantFacts(
                com.daviddunn.retirementplanner.domain.model.RetirementParticipantFacts.UNKNOWN);
        if (!beneficiary) {
            var assumptions = plan.getPlanningAssumptions();
            plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(assumptions.getEconomicAssumptions()
                    .withSpousalInheritance(new com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption(
                            com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER))));
        }
        var rows = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY);
        money("40000", rows.getFirst().getRequiredMinimumDistribution());
        money("40000", rows.getFirst().getAdjustedGrossIncome());
        money("768000", rows.getFirst().getEndingAccountSnapshots().getFirst().getEndingBalance());
        var next = rows.get(1);
        if (beneficiary) {
            assertEquals(1, next.beneficiary401kRmds().size());
            money("54468.09", next.beneficiary401kRmds().getFirst().requiredAmount());
            assertTrue(next.spousal401kRollovers().isEmpty());
        } else {
            var rollover = next.spousal401kRollovers().getFirst();
            assertEquals(LocalDate.of(2041, 1, 1), rollover.effectiveDate());
            money("713531.91", rollover.eligibleTransferredBalance());
            assertEquals(AccountType.TRADITIONAL_401K, rollover.source().type());
        }
    }

    @ParameterizedTest
    @CsvSource({"true", "false"})
    void employerMixedIrasRetainSeparateDeathYearDebits(boolean owner) {
        var plan = CombinedSpousalExecutionTest.fixture(true, owner, true);
        var portfolio = plan.getAccountPortfolio();
        portfolio.addAccount(new RothIRA("Synthetic survivor Roth", AccountOwnership.SPOUSE, new BigDecimal("10000")));
        var rows = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY);
        var death = rows.getFirst();
        money("40000", death.getRequiredMinimumDistribution());
        money("384000", death.getEndingAccountSnapshots().getFirst().getEndingBalance());
        money("40000", death.getAdjustedGrossIncome());
    }

    @ParameterizedTest
    @CsvSource({"false", "true"})
    void employerRolloverYearBracketPricesMandatoryCashAndOnlyConvertsAnIra(boolean contract) {
        var plan = CombinedSpousalExecutionTest.fixture(true, true, false);
        if (contract) replaceWithContract(plan, 0);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2041, BigDecimal.ZERO, null,
                RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET, RothConversionFrequency.ONE_TIME,
                new BigDecimal("50000"),
                new RothConversionRequest.Scheduling(1, 2041, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR),
                RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA));
        var year = compareAcrossStates(plan, contract ? ProjectionEngine.FEDERAL_ONLY_403B_POLICY
                : ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY).getLast();
        // The mandatory cash is $45,293.11. The $50,000 target plus the $16,100 deduction
        // allows $20,806.89 of conversion. The required payment and transfer stay separate.
        money("45293.11", year.getRequiredMinimumDistribution());
        money("20806.89", year.getRothConversion());
        money("66100", year.getAdjustedGrossIncome());
        money("50000", year.getFederalTaxableIncome());
        assertTrue(year.getIncomeSources().stream().filter(receipt -> receipt.kind() == IncomeSourceAttribution.Kind.ROTH_CONVERSION)
                .allMatch(receipt -> receipt.account().orElseThrow().type() == AccountType.TRADITIONAL_IRA));
    }

    @ParameterizedTest
    @CsvSource({"true", "false"})
    void decedentAndBeneficiaryEmployerMinimumsDoNotTriggerSurvivorCutoff(boolean contract) {
        var plan = SpousalPostRbd401kExecutionTest.fixture(true, 2040, 1960, 1970, "808000", "100000");
        if (contract) replaceWithContract(plan, 0);
        configureSurvivorSchedule(plan, 2040, RothRmdSchedulingPolicy.PERMANENTLY_STOP_AT_FIRST_RMD,
                RothConversionStrategy.FIXED_AMOUNT, false);
        var rows = compareAcrossStates(plan, contract ? ProjectionEngine.FEDERAL_ONLY_403B_POLICY
                : ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY);
        money("40000", rows.getFirst().getRequiredMinimumDistribution());
        assertTrue(rows.getLast().beneficiary401kRmds().getFirst().requiredAmount().signum() > 0);
        for (var year : rows) money("20000", year.getRothConversion());
    }

    @ParameterizedTest
    @CsvSource({"SKIP_POSITIVE_RMD_YEARS,0,false", "PERMANENTLY_STOP_AT_FIRST_RMD,0,false",
            "CONTINUE_THROUGH_END_YEAR,20000,false", "SKIP_POSITIVE_RMD_YEARS,0,true",
            "PERMANENTLY_STOP_AT_FIRST_RMD,0,true", "CONTINUE_THROUGH_END_YEAR,20000,true"})
    void originalSurvivorEmployerMinimumTriggersStrategy(
            RothRmdSchedulingPolicy policy, String conversionAmount, boolean contract) {
        var plan = survivorConversionPlan(true, false, 1965, "100000");
        var portfolio = plan.getAccountPortfolio();
        var ira = portfolio.getAccounts().get(1);
        ira.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                2040, BigDecimal.ZERO, BigDecimal.ZERO, false));
        var employer = contract
                ? new com.daviddunn.retirementplanner.domain.financial.Traditional403B(
                        "Synthetic survivor contract", AccountOwnership.SPOUSE, new BigDecimal("246000"))
                : new com.daviddunn.retirementplanner.domain.financial.Traditional401K(
                        "Synthetic survivor employer", AccountOwnership.SPOUSE, new BigDecimal("246000"));
        employer.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                2040, new BigDecimal("246000"), BigDecimal.ZERO, false));
        portfolio.addAccount(employer);
        configureSurvivorSchedule(plan, 2040, policy, RothConversionStrategy.FIXED_AMOUNT, false);
        var rows = compareAcrossStates(plan, contract ? ProjectionEngine.FEDERAL_ONLY_403B_POLICY
                : ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY);
        var death = rows.getFirst();
        money("50000", death.getRequiredMinimumDistribution());
        money(conversionAmount, death.getRothConversion());
        money("236000", death.getEndingAccountSnapshots().getLast().getEndingBalance());
        if (policy == RothRmdSchedulingPolicy.PERMANENTLY_STOP_AT_FIRST_RMD) {
            money("0", rows.getLast().getRothConversion());
        }
    }

    @Test
    void employerExplicitIncompatibleRbdRefuses() {
        var plan = SpousalPostRbd401kExecutionTest.fixture(true, 2040, 1960, 1965, "808000", "0");
        var employer = plan.getAccountPortfolio().getAccounts().getFirst();
        var facts = employer.getRetirementParticipantFacts();
        employer.setRetirementParticipantFacts(new com.daviddunn.retirementplanner.domain.model.RetirementParticipantFacts(
                facts.separationStatus(), facts.separationDate(), facts.retirementConditionsStatus(),
                facts.retirementConditionsMetDate(), LocalDate.of(2041, 4, 1)));
        var refused = assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                () -> engine.projectFederalOnly(plan));
        assertEquals(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.Reason.INCOMPATIBLE_ACCOUNT_HISTORY,
                refused.reason());
    }

    @ParameterizedTest
    @CsvSource({"true,true,false", "true,false,false", "false,true,false", "false,false,false",
            "true,true,true", "true,false,true", "false,true,true", "false,false,true"})
    void employerOnlyPreRbdNeedsNoIraPlaceholder(boolean primaryDies, boolean beneficiary, boolean contract) {
        var plan = SpousalPostRbd401kExecutionTest.fixture(primaryDies, 2030, 1960, 1965, "808000", "0");
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().getFirst().setRetirementParticipantFacts(
                com.daviddunn.retirementplanner.domain.model.RetirementParticipantFacts.UNKNOWN);
        if (contract) replaceWithContract(plan, 0);
        portfolio.getAccounts().stream().filter(account -> account.getType() == AccountType.TRADITIONAL_IRA
                        || account.getType() == AccountType.ROTH_IRA)
                .toList().forEach(portfolio::removeAccount);
        if (!beneficiary) {
            var assumptions = plan.getPlanningAssumptions();
            plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(assumptions.getEconomicAssumptions()
                    .withSpousalInheritance(new com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption(
                            com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER))));
        }
        var next = compareAcrossStates(plan, contract ? ProjectionEngine.FEDERAL_ONLY_403B_POLICY
                : ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY).getLast();
        money("0", next.getRequiredMinimumDistribution());
        money("0", next.getAdjustedGrossIncome());
        money("808000", next.getEndingAccountSnapshots().getFirst().getEndingBalance());
        if (beneficiary) assertTrue(next.spousal401kRollovers().isEmpty());
        else money("808000", next.spousal401kRollovers().getFirst().eligibleTransferredBalance());
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void contractSuccessionKeepsPerContractRmdsAcrossAllStates(boolean primaryDies, boolean beneficiary) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, 2040, "808000", "246000");
        var portfolio = plan.getAccountPortfolio();
        var original = portfolio.getAccounts().getFirst();
        var contract = new com.daviddunn.retirementplanner.domain.financial.Traditional403B(
                "Synthetic original contract", original.getOwnership(), original.getCurrentBalance());
        contract.setOpeningRmdAccountData(original.getOpeningRmdAccountData());
        portfolio.replaceAccount(original, contract);
        var survivorOriginal = portfolio.getAccounts().get(1);
        var a = new com.daviddunn.retirementplanner.domain.financial.Traditional403B(
                "Synthetic survivor contract A", survivorOriginal.getOwnership(), new BigDecimal("246000"));
        a.setOpeningRmdAccountData(survivorOriginal.getOpeningRmdAccountData());
        portfolio.replaceAccount(survivorOriginal, a);
        var b = new com.daviddunn.retirementplanner.domain.financial.Traditional403B(
                "Synthetic survivor contract B", survivorOriginal.getOwnership(), new BigDecimal("123000"));
        b.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                2040, new BigDecimal("123000"), BigDecimal.ZERO, false));
        portfolio.addAccount(b);
        portfolio.getAccounts().stream().filter(account -> account.getType() == AccountType.ROTH_IRA)
                .toList().forEach(portfolio::removeAccount);
        var years = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_403B_POLICY);
        var first = years.getFirst();
        money("55000", first.getRequiredMinimumDistribution());
        money("55000", first.getAdjustedGrossIncome());
        money("2280", first.getFederalIncomeTax());
        money("2434.80", first.getAnnualMedicarePremium());
        money("768000", first.getEndingAccountSnapshots().getFirst().getEndingBalance());
        money("236000", first.getEndingAccountSnapshots().get(1).getEndingBalance());
        money("118000", first.getEndingAccountSnapshots().getLast().getEndingBalance());
        if (beneficiary) {
            var obligation = years.getLast().beneficiary401kRmds().getFirst();
            assertEquals(AccountType.TRADITIONAL_403B, obligation.source().type());
            money("54468.09", obligation.requiredAmount());
        } else {
            var rollover = years.getLast().spousal401kRollovers().getFirst();
            assertEquals(AccountType.TRADITIONAL_403B, rollover.source().type());
            money("713531.91", rollover.eligibleTransferredBalance());
        }
    }

    private static void replaceWithContract(RetirementPlan plan, int index) {
        var portfolio = plan.getAccountPortfolio();
        var account = portfolio.getAccounts().get(index);
        var contract = new com.daviddunn.retirementplanner.domain.financial.Traditional403B(
                account.getName(), account.getOwnership(), account.getCurrentBalance());
        contract.setOpeningRmdAccountData(account.getOpeningRmdAccountData());
        portfolio.replaceAccount(account, contract);
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"TRADITIONAL_403B", "TRADITIONAL_GOVERNMENTAL_457B"})
    void preRbdBeneficiaryContractDefersUntilDecedentApplicableAge(AccountType type) {
        var plan = SpousalPostRbd401kExecutionTest.fixture(true, 2030, 1960, 1965, "808000", "0");
        replaceIraProduct(plan, 0, type);
        var assumptions = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(assumptions.getEconomicAssumptions(),
                assumptions.getTaxAssumptions(), assumptions.getWithdrawalAssumptions(),
                assumptions.getDeathScenarioAssumptions(), 6, assumptions.getProjectionStartDate(),
                assumptions.getStateTaxAssumptions()));
        var rows = compareAcrossStates(plan, type.requiresExpandedEmployerFederalProfile()
                ? ProjectionEngine.FEDERAL_ONLY_EXPANDED_EMPLOYER_POLICY : ProjectionEngine.FEDERAL_ONLY_403B_POLICY);
        for (var deferred : rows.subList(0, 5)) money("0", deferred.getRequiredMinimumDistribution());
        var first = rows.getLast();
        assertEquals(2035, first.getCalendarYear());
        var obligation = first.beneficiary401kRmds().getFirst();
        assertEquals(AccountOwnership.SPOUSE, obligation.beneficiary());
        assertEquals(type, obligation.source().type());
        money("18.8", obligation.divisor());
        money("42978.72", obligation.requiredAmount());
        money("42978.72", first.getAdjustedGrossIncome());
        money("765021.28", first.getEndingAccountSnapshots().getFirst().getEndingBalance());
    }

    @ParameterizedTest
    @CsvSource({"true", "false"})
    void mixedEmployerAndIraFamiliesUseSeparateDebits(boolean owner) {
        var plan = CombinedSpousalExecutionTest.fixture(true, owner, true);
        var portfolio = plan.getAccountPortfolio();
        portfolio.addAccount(new RothIRA("Synthetic original Roth", AccountOwnership.SPOUSE, new BigDecimal("10000")));
        for (String name : List.of("Synthetic contract A", "Synthetic contract B")) {
            var contract = new com.daviddunn.retirementplanner.domain.financial.Traditional403B(
                    name, AccountOwnership.PRIMARY, new BigDecimal("202000"));
            contract.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                    2040, new BigDecimal("202000"), BigDecimal.ZERO, true));
            portfolio.addAccount(contract);
        }
        var year = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_403B_POLICY).getFirst();
        money("60000", year.getRequiredMinimumDistribution());
        money("60000", year.getAdjustedGrossIncome());
        money("384000", year.getEndingAccountSnapshots().getFirst().getEndingBalance());
        for (var balance : year.getEndingAccountSnapshots().stream()
                .filter(snapshot -> snapshot.getAccount().getType() == AccountType.TRADITIONAL_403B).toList()) {
            money("192000", balance.getEndingBalance());
        }
    }

    private static void replaceOriginalIraWithRollover(RetirementPlan plan, int index) {
        var portfolio = plan.getAccountPortfolio();
        var original = portfolio.getAccounts().get(index);
        assertEquals(AccountType.TRADITIONAL_IRA, original.getType());
        var rollover = new com.daviddunn.retirementplanner.domain.financial.RolloverIRA(
                original.getName(), original.getOwnership(), original.getCurrentBalance());
        rollover.setOpeningRmdAccountData(original.getOpeningRmdAccountData());
        portfolio.removeAccount(original);
        portfolio.addAccount(rollover);
    }

    static RetirementPlan survivorConversionPlan(boolean primaryDies, boolean beneficiary, int survivorBirth,
            String survivorBalance) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, 2040, "808000", survivorBalance,
                1960, survivorBirth);
        var accounts = plan.getAccountPortfolio();
        accounts.getAccounts().stream().filter(account -> account.getType() == AccountType.ROTH_IRA)
                .toList().forEach(accounts::removeAccount);
        accounts.addAccount(new RothIRA("Synthetic primary Roth", AccountOwnership.PRIMARY, new BigDecimal("10000")));
        accounts.addAccount(new RothIRA("Synthetic spouse Roth", AccountOwnership.SPOUSE, new BigDecimal("10000")));
        return plan;
    }

    public static RetirementPlan originalSurvivorConversion(boolean primaryDies, boolean beneficiary) {
        var plan = survivorConversionPlan(primaryDies, beneficiary, 1970, "100000");
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().stream().filter(account -> account.getType() == AccountType.ROTH_IRA
                && account.getOwnership() != survivor).toList().forEach(portfolio::removeAccount);
        configureSurvivorSchedule(plan, 2040, RothRmdSchedulingPolicy.PERMANENTLY_STOP_AT_FIRST_RMD,
                RothConversionStrategy.FIXED_AMOUNT, false);
        return plan;
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void advancedFederalIraConversionUsesOnlyTheSurvivorsOriginalAuthority(boolean primaryDies, boolean beneficiary) {
        var plan = originalSurvivorConversion(primaryDies, beneficiary);
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        plan.setFinancialCalculationMode(com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.ADVANCED);
        var inputs = com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.freezeAdvancedIra(
                com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.freeze(plan));
        var done = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute());
        var death = done.projection().getFirstYear();
        money("40000", death.getRequiredMinimumDistribution());
        money("20000", death.getRothConversion());
        money("60000", death.getAdjustedGrossIncome());
        money("2840", death.getFederalIncomeTax());
        money("2434.80", death.getAnnualMedicarePremium());
        money("768000", death.getEndingAccountSnapshots().getFirst().getEndingBalance());
        money("80000", death.getEndingAccountSnapshots().get(1).getEndingBalance());
        for (var year : done.projection().getYears()) {
            var niit = year.getIncomeSources().stream().flatMap(source -> source.niit().stream()).findFirst().orElseThrow();
            money("0", niit.tax());
            money("0", niit.taxableInterest().add(niit.taxableAnnuities()));
            assertEquals(0, year.getAdjustedGrossIncome().compareTo(niit.magi()));
            var conversion = year.getIncomeSources().stream()
                    .filter(source -> source.kind() == IncomeSourceAttribution.Kind.ROTH_CONVERSION).findFirst().orElseThrow();
            assertEquals(survivor, conversion.account().orElseThrow().owner());
            assertEquals(survivor, conversion.destination().orElseThrow().owner());
        }
        if (beneficiary) assertTrue(done.projection().getYearAt(1).beneficiaryIraRmd().requiredAmount().signum() > 0);
    }

    @ParameterizedTest
    @CsvSource({"SEP_IRA", "SIMPLE_IRA", "TRADITIONAL_401K", "TRADITIONAL_403B",
            "TRADITIONAL_GOVERNMENTAL_457B", "ROTH_401K", "ROTH_IRA", "BROKERAGE"})
    void frozenAdvancedIraRefusesAdditionalUnsupportedProducts(AccountType type) {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, false, 2040, "808000", "246000");
        plan.setFinancialCalculationMode(com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.ADVANCED);
        var owner = AccountOwnership.PRIMARY;
        var balance = new BigDecimal("10000");
        var unsupported = switch (type) {
            case SEP_IRA -> new com.daviddunn.retirementplanner.domain.financial.SepIRA("Other", owner, balance);
            case SIMPLE_IRA -> new com.daviddunn.retirementplanner.domain.financial.SimpleIRA("Other", owner, balance);
            case TRADITIONAL_401K -> new com.daviddunn.retirementplanner.domain.financial.Traditional401K("Other", owner, balance);
            case TRADITIONAL_403B -> new com.daviddunn.retirementplanner.domain.financial.Traditional403B("Other", owner, balance);
            case TRADITIONAL_GOVERNMENTAL_457B ->
                    new com.daviddunn.retirementplanner.domain.financial.TraditionalGovernmental457B("Other", owner, balance);
            case ROTH_401K -> new com.daviddunn.retirementplanner.domain.financial.Roth401K("Other", owner, balance);
            case ROTH_IRA -> new com.daviddunn.retirementplanner.domain.financial.RothIRA("Other", owner, balance);
            case BROKERAGE -> new com.daviddunn.retirementplanner.domain.financial.BrokerageAccount("Other", owner, balance);
            default -> throw new AssertionError(type);
        };
        plan.getAccountPortfolio().addAccount(unsupported);
        var inputs = com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.freezeAdvancedIra(
                com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.freeze(plan));
        if (type == AccountType.BROKERAGE) {
            assertThrows(com.daviddunn.retirementplanner.domain.tax.NiitUnsupportedInputException.class, inputs::execute);
        } else {
            assertThrows(SpousalIraRmdUnavailable.class, inputs::execute);
        }
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"SEP_IRA", "SIMPLE_IRA"})
    void frozenAdvancedSepSimpleKeepsOriginalConversionAndSpendingAuthority(AccountType type) {
        var owner = survivorConversionPlan(true, false, 1970, "0");
        replaceIraProduct(owner, 0, type);
        owner.getAccountPortfolio().getAccounts().stream().filter(account -> account.getType() == AccountType.ROTH_IRA
                && account.getOwnership() == AccountOwnership.PRIMARY).toList().forEach(owner.getAccountPortfolio()::removeAccount);
        configureSurvivorSchedule(owner, 2040, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR,
                RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET, true);
        owner.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        assertTrue(ProjectionEngine.supportsFederalOnlySurvivorScheduling(owner));
        var rows = advancedSepSimple(owner);
        money("40000", rows.getFirst().getRequiredMinimumDistribution());
        money("0", rows.getFirst().getRothConversion());
        var next = rows.getLast();
        money("36100", next.getRothConversion());
        money("20000", next.getFederalTaxableIncome());
        var conversion = next.getIncomeSources().stream().filter(source -> source.successorConversion().isPresent())
                .findFirst().orElseThrow();
        assertEquals(type, conversion.account().orElseThrow().type());
        assertEquals(AccountOwnership.PRIMARY, conversion.account().orElseThrow().owner());
        assertEquals(AccountOwnership.SPOUSE, conversion.destination().orElseThrow().owner());
        var niit = next.getIncomeSources().stream().flatMap(source -> source.niit().stream()).findFirst().orElseThrow();
        money("0", niit.tax());
        money("0", niit.taxableInterest().add(niit.taxableAnnuities()));
        money(next.getAdjustedGrossIncome().toPlainString(), niit.magi());

        var ordinary = ordinary(FinancialCalculationMode.BASIC);
        replaceIraProduct(ordinary, 0, type);
        ordinary.getHousehold().getPrimaryPerson().setBirthDate(LocalDate.of(1976, 1, 1));
        ordinary.getHousehold().addExpense(new Expense("Synthetic expenses", new BigDecimal("40000")));
        var funded = advancedSepSimple(ordinary).getFirst();
        money("866.67", funded.getFederalIncomeTax().setScale(2, java.math.RoundingMode.HALF_UP));
        assertTrue(funded.getIncomeSources().stream().anyMatch(source ->
                source.account().filter(account -> account.type() == type).isPresent()
                        && source.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING));
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"SEP_IRA", "SIMPLE_IRA"})
    void frozenAdvancedSepSimpleRejectsConversionAuthorityTampering(AccountType type) throws Exception {
        var plan = survivorConversionPlan(true, false, 1970, "0");
        replaceIraProduct(plan, 0, type);
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().stream().filter(account -> account.getType() == AccountType.ROTH_IRA
                && account.getOwnership() == AccountOwnership.PRIMARY).toList().forEach(portfolio::removeAccount);
        configureSurvivorSchedule(plan, 2040, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR,
                RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET, true);
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        var inputs = CompleteProjectionSnapshot.freezeAdvancedIra(CompleteProjectionSnapshot.freeze(plan), true);
        var completed = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute());
        var snapshot = CompleteProjectionSnapshot.captureFrozenAdvancedIra(
                java.util.UUID.randomUUID(), inputs, completed, java.time.Instant.now());
        var codec = new com.daviddunn.retirementplanner.persistence.AnalysisSnapshotCodec();
        var encode = codec.getClass().getDeclaredMethod("encodeDocument", Object.class);
        encode.setAccessible(true);
        var decode = codec.getClass().getDeclaredMethod("decodeDocument", byte[].class, Class.class);
        decode.setAccessible(true);
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper()
                .enable(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                .setNodeFactory(com.fasterxml.jackson.databind.node.JsonNodeFactory.withExactBigDecimals(true));
        var encoded = (com.daviddunn.retirementplanner.persistence.AnalysisSnapshotCodec.Encoded)
                encode.invoke(codec, snapshot);
        var restored = assertInstanceOf(CompleteProjectionSnapshot.class,
                decode.invoke(codec, encoded.bytes(), CompleteProjectionSnapshot.class));
        com.fasterxml.jackson.databind.node.ObjectNode original;
        try (var gzip = new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(encoded.bytes()))) {
            original = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(gzip);
        }
        assertEquals(restored, decode.invoke(codec, compressConversionSnapshot(mapper, original), CompleteProjectionSnapshot.class));
        assertEquals(snapshot.id(), restored.id());
        assertEquals(snapshot.annual(), restored.annual());
        assertEquals(6, restored.version());
        assertEquals(16, restored.annual().schemaVersion());
        var projection = restored.restoreProjection();
        money("40000", projection.getFirstYear().getRequiredMinimumDistribution());
        money("0", projection.getFirstYear().getRothConversion());
        var year = projection.getYearAt(1);
        assertTrue(year.stateLocalTaxesDisabled());
        money("36100", year.getRothConversion());
        money("20000", year.getFederalTaxableIncome());
        var receipt = year.getIncomeSources().stream().filter(row -> row.successorConversion().isPresent())
                .findFirst().orElseThrow();
        assertEquals(type, receipt.account().orElseThrow().type());
        assertEquals(AccountOwnership.PRIMARY, receipt.account().orElseThrow().owner());
        assertEquals(AccountOwnership.SPOUSE, receipt.owner().orElseThrow());
        assertEquals(AccountType.ROTH_IRA, receipt.destination().orElseThrow().type());
        assertEquals(AccountOwnership.SPOUSE, receipt.destination().orElseThrow().owner());
        money("36100", receipt.modeledTaxableAmount().orElseThrow());
        money("0", year.getIncomeSources().stream().flatMap(row -> row.niit().stream()).findFirst().orElseThrow().tax());

        for (String fault : List.of("source occurrence", "source product", "effective owner", "receiving account",
                "election", "receipt year")) {
            var document = original.deepCopy();
            var annual = document.path("annual");
            var sources = annual.path("years").path(1).path("sources");
            var conversion = (com.fasterxml.jackson.databind.node.ObjectNode)
                    java.util.stream.StreamSupport.stream(sources.spliterator(), false)
                            .filter(row -> "ROTH_CONVERSION".equals(row.path("kind").asText())).findFirst().orElseThrow();
            var source = (com.fasterxml.jackson.databind.node.ObjectNode) conversion.path("account");
            var destination = (com.fasterxml.jackson.databind.node.ObjectNode) conversion.path("destination");
            int sourceOccurrence = source.path("account").intValue();
            int destinationOccurrence = destination.path("account").intValue();
            assertNotEquals(sourceOccurrence, destinationOccurrence);
            assertEquals(type.name(), annual.path("accounts").path(sourceOccurrence).path("type").asText());
            switch (fault) {
                case "source occurrence" -> source.put("account", destinationOccurrence);
                case "source product" -> ((com.fasterxml.jackson.databind.node.ObjectNode) annual.path("accounts").path(sourceOccurrence))
                        .put("type", type == AccountType.SEP_IRA ? "SIMPLE_IRA" : "SEP_IRA");
                case "effective owner" -> conversion.put("owner", "PRIMARY");
                case "receiving account" -> destination.put("account", sourceOccurrence);
                case "receipt year" -> conversion.put("taxYear", 2040);
                case "election" -> {
                    var envelope = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(snapshot.inputsDocument());
                    String frozenPlan = envelope.path("planDocument").asText();
                    String alteredPlan = frozenPlan.replace("SPOUSE_AS_OWNER", "SPOUSE_AS_BENEFICIARY");
                    assertNotEquals(frozenPlan, alteredPlan);
                    envelope.put("planDocument", alteredPlan);
                    String frozen = mapper.writeValueAsString(envelope);
                    document.put("inputsDocument", frozen).put("inputDigest", CompleteProjectionSnapshot.digest(frozen));
                }
            }
            assertNotEquals(original, document, fault);
            var bytes = compressConversionSnapshot(mapper, document);
            var failure = assertThrows(java.lang.reflect.InvocationTargetException.class,
                    () -> decode.invoke(codec, bytes, CompleteProjectionSnapshot.class), fault);
            var cause = assertInstanceOf(java.io.IOException.class, failure.getCause(), fault);
            String expected = fault.equals("election") ? "Beneficiary-retained assets cannot be converted"
                    : "Frozen federal IRA history differs from Advanced replay";
            assertTrue(cause.getMessage().contains(expected), () -> fault + ": " + cause.getMessage());
        }
    }

    private static byte[] compressConversionSnapshot(com.fasterxml.jackson.databind.ObjectMapper mapper,
            com.fasterxml.jackson.databind.node.ObjectNode snapshot) throws java.io.IOException {
        var output = new java.io.ByteArrayOutputStream();
        try (var gzip = new java.util.zip.GZIPOutputStream(output)) {
            gzip.write(mapper.writeValueAsBytes(snapshot));
        }
        return output.toByteArray();
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"TRADITIONAL_401K", "TRADITIONAL_403B", "TRADITIONAL_GOVERNMENTAL_457B"})
    void advancedFrozenEmployerKeepsOrdinaryFundingAndSuccessorConversion(AccountType type) throws Exception {
        var ordinary = ordinary(FinancialCalculationMode.ADVANCED);
        replaceIraProduct(ordinary, 0, type);
        ordinary.getHousehold().getPrimaryPerson().setBirthDate(LocalDate.of(1976, 1, 1));
        ordinary.getHousehold().addExpense(new Expense("Synthetic expenses", new BigDecimal("40000")));
        var first = advancedEmployer(ordinary).getFirst();
        // $40,000 spending plus tax funding is ordinary income. The fixture has a $32,200 deduction.
        money("866.67", first.getFederalIncomeTax().setScale(2, java.math.RoundingMode.HALF_UP));
        money("40866.67", first.getAdjustedGrossIncome().setScale(2, java.math.RoundingMode.HALF_UP));
        money("459133.33", first.getEndingAccountSnapshots().getFirst().getEndingBalance()
                .setScale(2, java.math.RoundingMode.HALF_UP));
        assertTrue(first.getIncomeSources().stream().anyMatch(row -> row.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING
                && row.account().filter(account -> account.type() == type).isPresent()));

        var successor = CombinedSpousalExecutionTest.fixture(true, true, false);
        replaceIraProduct(successor, 0, type);
        successor.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        successor.setRothConversionRequest(new RothConversionRequest(true, 2041, BigDecimal.ZERO, null,
                RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET, RothConversionFrequency.ONE_TIME,
                new BigDecimal("50000"),
                new RothConversionRequest.Scheduling(1, 2041, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR),
                RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA));
        var inputs = CompleteProjectionSnapshot.freezeAdvancedIra(
                CompleteProjectionSnapshot.freeze(successor), false, true);
        var outcome = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute());
        var year = outcome.completedYears().getLast();
        money("45293.11", year.getRequiredMinimumDistribution());
        money("20806.89", year.getRothConversion());
        money("66100", year.getAdjustedGrossIncome());
        money("50000", year.getFederalTaxableIncome());
        assertEquals(type, year.spousal401kRollovers().getFirst().source().type());
        var conversion = year.getIncomeSources().stream().filter(row -> row.kind() == IncomeSourceAttribution.Kind.ROTH_CONVERSION)
                .findFirst().orElseThrow();
        assertEquals(AccountType.TRADITIONAL_IRA, conversion.account().orElseThrow().type());
        assertEquals(AccountType.ROTH_IRA, conversion.destination().orElseThrow().type());
        for (var row : List.of(first, year)) {
            assertTrue(row.stateLocalTaxesDisabled());
            var niit = row.getIncomeSources().stream().flatMap(source -> source.niit().stream()).findFirst().orElseThrow();
            money("0", niit.tax());
            money("0", niit.taxableInterest().add(niit.taxableAnnuities()));
        }
        var snapshot = CompleteProjectionSnapshot.captureFrozenAdvancedIra(
                java.util.UUID.randomUUID(), inputs, outcome, java.time.Instant.now());
        var codec = new com.daviddunn.retirementplanner.persistence.AnalysisSnapshotCodec();
        var encode = codec.getClass().getDeclaredMethod("encodeDocument", Object.class);
        var decode = codec.getClass().getDeclaredMethod("decodeDocument", byte[].class, Class.class);
        encode.setAccessible(true);
        decode.setAccessible(true);
        var bytes = ((com.daviddunn.retirementplanner.persistence.AnalysisSnapshotCodec.Encoded)
                encode.invoke(codec, snapshot)).bytes();
        assertEquals(snapshot, decode.invoke(codec, bytes, CompleteProjectionSnapshot.class));
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper()
                .enable(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                .setNodeFactory(com.fasterxml.jackson.databind.node.JsonNodeFactory.withExactBigDecimals(true));
        try (var gzip = new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(bytes))) {
            var original = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(gzip);
            for (String fault : List.of("source", "destination", "year")) {
                var altered = original.deepCopy();
                var sourceRows = altered.path("annual").path("years").path(1).path("sources");
                var receipt = (com.fasterxml.jackson.databind.node.ObjectNode) java.util.stream.StreamSupport
                        .stream(sourceRows.spliterator(), false)
                        .filter(row -> "ROTH_CONVERSION".equals(row.path("kind").asText())).findFirst().orElseThrow();
                int sourceIndex = receipt.path("account").path("account").intValue();
                int destinationIndex = receipt.path("destination").path("account").intValue();
                assertNotEquals(sourceIndex, destinationIndex);
                switch (fault) {
                    case "source" -> ((com.fasterxml.jackson.databind.node.ObjectNode) receipt.path("account"))
                            .put("account", destinationIndex);
                    case "destination" -> ((com.fasterxml.jackson.databind.node.ObjectNode) receipt.path("destination"))
                            .put("account", sourceIndex);
                    case "year" -> receipt.put("taxYear", 2040);
                }
                var corrupted = compressConversionSnapshot(mapper, altered);
                var rejected = assertThrows(java.lang.reflect.InvocationTargetException.class,
                        () -> decode.invoke(codec, corrupted, CompleteProjectionSnapshot.class), fault);
                var cause = assertInstanceOf(java.io.IOException.class, rejected.getCause());
                assertTrue(cause.getMessage().contains("Frozen federal IRA history differs from Advanced replay"), cause::getMessage);
            }
        }
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"TRADITIONAL_401K", "TRADITIONAL_403B", "TRADITIONAL_GOVERNMENTAL_457B"})
    void advancedFrozenEmployerRefusesBeneficiaryConversionAndBroaderComposition(AccountType type) {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, true, 2040, "808000", "246000");
        replaceIraProduct(plan, 0, type);
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        configureSurvivorSchedule(plan, 2040, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR,
                RothConversionStrategy.FIXED_AMOUNT, true);
        var refused = assertThrows(SpousalIraRmdUnavailable.class, () -> advancedEmployer(plan));
        assertTrue(refused.getMessage().contains("Beneficiary-retained assets cannot be converted"));
        plan.setRothConversionRequest(null);
        var other = type == AccountType.TRADITIONAL_401K ? AccountType.TRADITIONAL_403B : AccountType.TRADITIONAL_401K;
        plan.getAccountPortfolio().addAccount(AccountFactory.create(other, "Out-of-scope family", AccountOwnership.SPOUSE,
                new BigDecimal("10000")));
        assertThrows(SpousalIraRmdUnavailable.class, () -> advancedEmployer(plan));
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"ROTH_401K", "ROTH_403B", "ROTH_GOVERNMENTAL_457B"})
    void advancedDesignatedRothGrowthAndQualifiedSpending(AccountType type) {
        var date = LocalDate.of(2026, 1, 1);
        var primary = new Person("Synthetic", "Primary", LocalDate.of(1946, 1, 1));
        var household = new Household(primary);
        household.addExpense(new Expense("Synthetic spending", new BigDecimal("40000")));
        var account = AccountFactory.create(type, "Synthetic designated Roth", AccountOwnership.PRIMARY,
                new BigDecimal("500000"));
        var plan = new RetirementPlan(household, new AccountPortfolio(List.of(account)),
                new PlanningAssumptions(new BigDecimal("0.05"), BigDecimal.ZERO, 1, date));
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        // One annual base Medicare premium is payable at this age, in addition to ordinary spending.
        var result = type == AccountType.ROTH_401K ? engine.projectFederalOnly(plan)
                : CompleteProjectionSnapshot.freezeAdvancedRothEmployer(CompleteProjectionSnapshot.freeze(plan)).execute();
        var row = assertInstanceOf(ProjectionExecutionResult.Completed.class, result).completedYears().getFirst();
        money("500000", row.getBeginningInvestableAssets());
        money("25000", row.getInvestmentGrowth());
        money("2434.80", row.getAnnualMedicarePremium());
        money("482565.20", row.getEndingAccountSnapshots().getFirst().getEndingBalance());
        money("0", row.getRequiredMinimumDistribution());
        money("0", row.getFederalIncomeTax());
        money("0", row.getAdjustedGrossIncome());
        assertTrue(row.stateLocalTaxesDisabled());
        var receipt = row.getIncomeSources().stream().filter(source -> source.account()
                .filter(ref -> ref.type() == type).isPresent()).findFirst().orElseThrow();
        money("42434.80", receipt.grossAmount());
        money("0", receipt.modeledTaxableAmount().orElseThrow());
        var niit = row.getIncomeSources().stream().flatMap(source -> source.niit().stream()).findFirst().orElseThrow();
        money("0", niit.magi());
        money("0", niit.taxableInterest().add(niit.taxableAnnuities()));
        money("0", niit.tax());
        money("500000", account.getCurrentBalance());
    }

    @ParameterizedTest
    @CsvSource({"ROTH_401K,true,false,1960,true", "ROTH_401K,false,true,1980,false",
            "ROTH_403B,false,true,1960,true", "ROTH_403B,true,false,1980,false",
            "ROTH_GOVERNMENTAL_457B,true,true,1980,true", "ROTH_GOVERNMENTAL_457B,false,false,1960,false"})
    void advancedDesignatedRothSuccessorSpendingAndTaxFunding(AccountType type,
            boolean primaryDies, boolean beneficiary, int decedentBirth, boolean cashReserve) {
        var plan = designatedRothSuccessor(type, primaryDies, beneficiary, decedentBirth, cashReserve);
        assertTrue(new RothConversionDestinationService().applyRolloverDestinations(plan));
        var completed = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                CompleteProjectionSnapshot.freezeAdvancedRothEmployer(CompleteProjectionSnapshot.freeze(plan)).execute());
        assertDesignatedRothSuccessorOracle(completed.projection(), cashReserve);
        var event = completed.rothSuccession().transfers().getFirst();
        assertEquals(type, event.source().type());
        assertEquals(primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE, event.source().owner());
        assertEquals(AccountType.ROTH_IRA, event.destination().type());
        assertEquals(primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY, event.destination().owner());
        assertEquals(LocalDate.of(2041, 1, 1), event.effectiveDate());
        money(cashReserve ? "350000" : "367500", event.amount());
    }

    public static RetirementPlan designatedRothSuccessor(AccountType type,
            boolean primaryDies, boolean beneficiary, int decedentBirth, boolean cashReserve) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, 2040, "0", "0", decedentBirth, 1965);
        var deceased = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().forEach(portfolio::removeAccount);
        portfolio.addAccount(AccountFactory.create(type, "Synthetic employer Roth", deceased, new BigDecimal("350000")));
        if (cashReserve) {
            portfolio.addAccount(AccountFactory.create(AccountType.CHECKING, "Synthetic reserve",
                    AccountOwnership.JOINT, new BigDecimal("4000")));
        }
        var person = plan.getHousehold().peopleByOwner().get(survivor);
        var oldBenefit = person.getIncomeSources().getFirst();
        person.replaceIncomeSource(oldBenefit, new com.daviddunn.retirementplanner.domain.income.SocialSecurityIncome(
                "Synthetic tax threshold control", survivor, person.getBirthDate().plusYears(67), null,
                new BigDecimal("8000"), 67, BigDecimal.ZERO, 2040));
        if (!cashReserve) {
            var economic = plan.getPlanningAssumptions().getEconomicAssumptions();
            plan.setPlanningAssumptions(plan.getPlanningAssumptions().withEconomicAssumptions(
                    new EconomicAssumptions(new BigDecimal("0.05"), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
                            .withSpousalInheritance(economic.getSpousalInheritance())));
            plan.getHousehold().addExpense(new Expense("Synthetic opening expenses", new BigDecimal("93565.20"),
                    GrowthCategory.GENERAL, LocalDate.of(2040, 1, 1), LocalDate.of(2040, 12, 31), ExpenseType.RECURRING));
        }
        plan.getHousehold().addExpense(new Expense("Synthetic recurring expenses", new BigDecimal("97000"),
                GrowthCategory.GENERAL, LocalDate.of(cashReserve ? 2040 : 2041, 1, 1), null, ExpenseType.RECURRING));
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        return plan;
    }

    public static void assertDesignatedRothSuccessorOracle(Projection projection, boolean cashReserve) {
        var death = projection.getFirstYear();
        var next = projection.getYearAt(1);
        // $96,000 gross Social Security yields $48,000 provisional income. The single
        // calculation includes $4,500 + 85% of $14,000. $300 after deduction costs $30.
        money("9400", death.getTaxableSocialSecurity());
        money("0", death.getFederalIncomeTax());
        money("16400", next.getTaxableSocialSecurity());
        money("16400", next.getAdjustedGrossIncome());
        money("300", next.getFederalTaxableIncome());
        money("30", next.getFederalIncomeTax());
        money("30", next.getTaxFundingWithdrawal());
        money(cashReserve ? "350000" : "367500", death.getEndingAccountSnapshots().getFirst().getEndingBalance());
        money("0", next.getEndingAccountSnapshots().getFirst().getEndingBalance());
        money(cashReserve ? "347100.40" : "382410.20", next.getEndingAccountSnapshots().getLast().getEndingBalance());
        money(cashReserve ? "0" : "18375", next.getInvestmentGrowth());
        for (var year : List.of(death, next)) {
            money("2434.80", year.getAnnualMedicarePremium());
            money("0", year.getRequiredMinimumDistribution());
            money("0", year.getRothConversion());
            money("0", year.getStateIncomeTax());
            assertTrue(year.stateLocalTaxesDisabled());
            var niit = year.getIncomeSources().stream().flatMap(source -> source.niit().stream()).findFirst().orElseThrow();
            money(year == death ? "9400" : "16400", niit.magi());
            money("0", niit.taxableInterest().add(niit.taxableAnnuities()));
            money("0", niit.tax());
        }
        var rothDebits = next.getIncomeSources().stream()
                .filter(source -> source.account().filter(ref -> ref.type() == AccountType.ROTH_IRA).isPresent()).toList();
        assertEquals(2, rothDebits.size());
        rothDebits.forEach(source -> money("0", source.modeledTaxableAmount().orElseThrow()));
        money(cashReserve ? "2869.60" : "3434.80", rothDebits.stream()
                .filter(source -> source.purpose() != IncomeSourceAttribution.Purpose.TAX_FUNDING)
                .findFirst().orElseThrow().grossAmount());
        money("30", rothDebits.stream().filter(source -> source.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING)
                .findFirst().orElseThrow().grossAmount());
    }

    @Test
    void advancedDesignatedRothCanExhaustReceivingAccountAtExactSettlement() {
        var plan = designatedRothSuccessor(AccountType.ROTH_403B, true, true, 1960, true);
        plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("2899.60"));
        assertTrue(new RothConversionDestinationService().applyRolloverDestinations(plan));
        var outcome = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                CompleteProjectionSnapshot.freezeAdvancedRothEmployer(CompleteProjectionSnapshot.freeze(plan)).execute());
        var next = outcome.completedYears().getLast();
        money("2899.60", outcome.rothSuccession().transfers().getFirst().amount());
        money("30", next.getTaxFundingWithdrawal());
        money("0", next.getEndingInvestableAssets());
    }

    @ParameterizedTest
    @CsvSource({
            "inherited,An inherited opening account requires separate federal distribution treatment",
            "chronology,Death falls in the final projection year",
            "mixedRoth,one original designated Roth employer product family",
            "mixedPretax,does not support Traditional 401(k)",
            "brokerage,no supported realized-gain/basis attribution",
            "authority,Confirm the Roth 403(b) rollover",
            "receiver,A Roth IRA owned by the surviving spouse is required",
            "ambiguous,Multiple survivor Roth IRAs require an explicit rollover linkage",
            "cashGrowth,no recognized-interest or realized-gain split",
            "state,expanded employer accounts require Basic mode with state and local income taxes OFF"})
    void advancedDesignatedRothRefusesUnsupportedInputs(String fault, String diagnostic) {
        var plan = designatedRothSuccessor(AccountType.ROTH_403B, true, true, 1960, true);
        var portfolio = plan.getAccountPortfolio();
        var receiving = new RothIRA("Synthetic receiving Roth IRA", AccountOwnership.SPOUSE, BigDecimal.ZERO);
        if (!fault.equals("receiver")) portfolio.addAccount(receiving);
        switch (fault) {
            case "inherited" -> portfolio.addAccount(AccountFactory.createInherited(AccountType.INHERITED_ROTH_IRA,
                    "Synthetic inherited Roth", AccountOwnership.SPOUSE, BigDecimal.ONE,
                    new com.daviddunn.retirementplanner.domain.financial.InheritedAccountInformation(
                            LocalDate.of(1940, 1, 1), LocalDate.of(2039, 1, 1), BeneficiaryRelationship.SPOUSE)));
            case "chronology" -> {
                var old = plan.getPlanningAssumptions();
                plan.setPlanningAssumptions(new PlanningAssumptions(old.getEconomicAssumptions(), old.getTaxAssumptions(),
                        old.getWithdrawalAssumptions(), old.getDeathScenarioAssumptions(), 1,
                        old.getProjectionStartDate(), old.getStateTaxAssumptions()));
            }
            case "mixedRoth" -> portfolio.addAccount(AccountFactory.create(AccountType.ROTH_401K,
                    "Different designated Roth product", AccountOwnership.SPOUSE, BigDecimal.ONE));
            case "mixedPretax" -> portfolio.addAccount(AccountFactory.create(AccountType.TRADITIONAL_401K,
                    "Different pretax product", AccountOwnership.SPOUSE, BigDecimal.ONE));
            case "brokerage" -> portfolio.addAccount(AccountFactory.create(AccountType.BROKERAGE,
                    "Unclassified brokerage", AccountOwnership.SPOUSE, BigDecimal.ONE));
            case "ambiguous" -> portfolio.addAccount(new RothIRA("Second receiving Roth IRA", AccountOwnership.SPOUSE, BigDecimal.ZERO));
            case "cashGrowth" -> {
                var old = plan.getPlanningAssumptions();
                plan.setPlanningAssumptions(old.withEconomicAssumptions(
                        new EconomicAssumptions(new BigDecimal("0.05"), BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO)
                                .withSpousalInheritance(old.getEconomicAssumptions().getSpousalInheritance())));
                assertTrue(new RothConversionDestinationService().applyRolloverDestinations(plan));
            }
            case "authority", "receiver", "state" -> { }
            default -> throw new AssertionError(fault);
        }
        var refusal = assertThrows(RuntimeException.class, () -> {
            if (fault.equals("ambiguous")) new RothConversionDestinationService().applyRolloverDestinations(plan);
            else if (fault.equals("state")) new ProjectionEngine().project(plan);
            else CompleteProjectionSnapshot.freezeAdvancedRothEmployer(CompleteProjectionSnapshot.freeze(plan)).execute();
        });
        assertTrue(refusal.getMessage().contains(diagnostic), refusal::getMessage);
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"ROTH_401K", "ROTH_403B", "ROTH_GOVERNMENTAL_457B"})
    void advancedDesignatedRothHistoryRejectsIndependentFinancialMutations(AccountType product) throws Exception {
        var plan = designatedRothSuccessor(product, true, true, 1960, true);
        assertTrue(new RothConversionDestinationService().applyRolloverDestinations(plan));
        var inputs = CompleteProjectionSnapshot.freezeAdvancedRothEmployer(CompleteProjectionSnapshot.freeze(plan));
        var outcome = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute());
        var snapshot = CompleteProjectionSnapshot.captureFrozenAdvancedIra(
                java.util.UUID.randomUUID(), inputs, outcome, java.time.Instant.now());
        var codec = new com.daviddunn.retirementplanner.persistence.AnalysisSnapshotCodec();
        var encode = codec.getClass().getDeclaredMethod("encodeProjectionDocument", Object.class);
        var decode = codec.getClass().getDeclaredMethod("decodeDocument", byte[].class, Class.class);
        encode.setAccessible(true);
        decode.setAccessible(true);
        var encoded = (com.daviddunn.retirementplanner.persistence.AnalysisSnapshotCodec.Encoded)
                encode.invoke(codec, snapshot);
        assertEquals(snapshot, decode.invoke(codec, encoded.bytes(), CompleteProjectionSnapshot.class));
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper()
                .enable(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                .setNodeFactory(com.fasterxml.jackson.databind.node.JsonNodeFactory.withExactBigDecimals(true));
        var original = mapper.readTree(new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(encoded.bytes())));
        assertEquals(snapshot, decode.invoke(codec, compressConversionSnapshot(mapper, asObject(original)),
                CompleteProjectionSnapshot.class));
        for (String fault : List.of("version", "policy", "digest", "missingRules", "governmentRules", "niitRules",
                "beneficiaryRules", "product", "pretaxProduct", "sourceOccurrence", "originalOwner", "survivor",
                "destination", "rolloverDate", "rolloverAmount", "qualifiedAmount", "qualifiedTax",
                "rmd", "state", "niitReceipt")) {
            var altered = original.deepCopy();
            var envelope = asObject(mapper.readTree(altered.path("inputsDocument").asText()));
            var annual = altered.path("annual");
            var account = asObject(annual.path("accounts").path(0));
            var next = asObject(annual.path("years").path(1));
            var transfer = asObject(annual.path("rothSuccession").path("transfers").path(0));
            int destination = transfer.path("destination").path("account").asInt();
            var withdrawal = asObject(java.util.stream.StreamSupport.stream(next.path("sources").spliterator(), false)
                    .filter(node -> node.path("account").path("account").asInt(-1) == destination
                            && "TAX_FUNDING".equals(node.path("purpose").asText()))
                    .findFirst().orElseThrow());
            String boundary = "Frozen federal IRA history differs from Advanced replay";
            switch (fault) {
                case "version" -> {
                    asObject(altered).put("version", 7);
                    boundary = "policy does not match the complete snapshot version";
                }
                case "policy" -> {
                    envelope.put("policy", CompleteProjectionSnapshot.FROZEN_ADVANCED_IRA_POLICY);
                    boundary = "policy does not match the complete snapshot version";
                }
                case "digest" -> {
                    asObject(altered).put("inputDigest", "0".repeat(64));
                    boundary = "projection input digest mismatch";
                }
                case "missingRules" -> {
                    envelope.remove("niitRules");
                    boundary = "Frozen NIIT rules required";
                }
                case "governmentRules", "niitRules", "beneficiaryRules" -> {
                    var payload = asObject(envelope.path(fault));
                    payload.put("payload", payload.path("payload").asText() + " ");
                    boundary = switch (fault) {
                        case "governmentRules" -> "SHA-256 mismatch";
                        case "niitRules" -> "Frozen NIIT rules SHA-256 mismatch";
                        default -> "Unverified frozen Single Life RMD table";
                    };
                }
                case "product" -> account.put("type", product == AccountType.ROTH_GOVERNMENTAL_457B
                        ? "ROTH_403B" : "ROTH_GOVERNMENTAL_457B");
                case "pretaxProduct" -> account.put("type", "TRADITIONAL_" + product.name().substring("ROTH_".length()));
                case "sourceOccurrence" -> asObject(transfer.path("source")).put("account", destination);
                case "originalOwner" -> account.put("owner", "SPOUSE");
                case "survivor" -> asObject(transfer.path("authorization")).put("survivor", "PRIMARY");
                case "destination" -> asObject(transfer.path("destination")).put("account", 1);
                case "rolloverDate" -> transfer.put("effectiveDate", "2041-01-02");
                case "rolloverAmount" -> transfer.put("amount", new BigDecimal("350000.01"));
                case "qualifiedAmount" -> withdrawal.put("gross", new BigDecimal("30.01"));
                case "qualifiedTax" -> withdrawal.put("taxable", BigDecimal.ONE);
                case "rmd" -> next.put("rmd", BigDecimal.ONE);
                case "state" -> {
                    next.put("stateTax", BigDecimal.ONE);
                    boundary = "Federal-only history requires complete years without state tax";
                }
                case "niitReceipt" -> {
                    asObject(next.findValue("niit")).put("tax", BigDecimal.ONE);
                    boundary = "NIIT";
                }
                default -> throw new AssertionError(fault);
            }
            if (fault.equals("product") && product == AccountType.ROTH_401K
                    || fault.equals("pretaxProduct") && product == AccountType.ROTH_403B) {
                boundary = "Expanded employer account types require their federal-only schema";
            }
            if (List.of("policy", "missingRules", "governmentRules", "niitRules", "beneficiaryRules").contains(fault)) {
                String document = mapper.writeValueAsString(envelope);
                asObject(altered).put("inputsDocument", document);
                asObject(altered).put("inputDigest", CompleteProjectionSnapshot.digest(document));
            }
            assertNotEquals(original, altered, fault);
            var refused = assertThrows(java.lang.reflect.InvocationTargetException.class,
                    () -> decode.invoke(codec, compressConversionSnapshot(mapper, asObject(altered)),
                            CompleteProjectionSnapshot.class), fault);
            assertInstanceOf(java.io.IOException.class, refused.getCause(), fault);
            var diagnosis = new StringBuilder();
            for (Throwable error = refused.getCause(); error != null; error = error.getCause()) {
                diagnosis.append(error.getMessage()).append('\n');
            }
            assertTrue(diagnosis.toString().contains(boundary), fault + " failed at " + diagnosis);
        }
    }

    private static com.fasterxml.jackson.databind.node.ObjectNode asObject(com.fasterxml.jackson.databind.JsonNode node) {
        return (com.fasterxml.jackson.databind.node.ObjectNode) node;
    }

    private static List<ProjectionYear> advancedEmployer(RetirementPlan plan) {
        var inputs = CompleteProjectionSnapshot.freezeAdvancedIra(CompleteProjectionSnapshot.freeze(plan), false, true);
        return assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute()).completedYears();
    }

    private static List<ProjectionYear> advancedSepSimple(RetirementPlan plan) {
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        var inputs = com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.freezeAdvancedIra(
                com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.freeze(plan), true);
        return assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute()).completedYears();
    }

    private static void configureSurvivorSchedule(RetirementPlan plan, int start, RothRmdSchedulingPolicy cutoff,
            RothConversionStrategy strategy, boolean ownSuccessor) {
        plan.setRothConversionRequest(new RothConversionRequest(true, start, new BigDecimal("20000"), null,
                strategy, RothConversionFrequency.ANNUAL,
                strategy == RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET ? new BigDecimal("20000") : null,
                new RothConversionRequest.Scheduling(1, 2041, cutoff),
                ownSuccessor ? RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA : null));
    }

    @ParameterizedTest
    @CsvSource({"existing", "modeled", "mixed"})
    void rothEmployerTransferIsStateIndependent(String profile) {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, false, 2040, "0", "0", 1980, 1981);
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().forEach(portfolio::removeAccount);
        var source = new com.daviddunn.retirementplanner.domain.financial.Roth401K(
                "Synthetic employer Roth", AccountOwnership.PRIMARY, new BigDecimal("350000"));
        portfolio.addAccount(source);
        if (!profile.equals("modeled")) {
            portfolio.addAccount(new com.daviddunn.retirementplanner.domain.financial.RothIRA(
                    "Existing Roth", AccountOwnership.SPOUSE, new BigDecimal("100000")));
        }
        if (profile.equals("mixed")) {
            portfolio.addAccount(new com.daviddunn.retirementplanner.domain.financial.TraditionalIRA(
                    "Traditional IRA", AccountOwnership.PRIMARY, new BigDecimal("100000")));
            portfolio.addAccount(new com.daviddunn.retirementplanner.domain.financial.RolloverIRA(
                    "Rollover IRA", AccountOwnership.PRIMARY, new BigDecimal("100000")));
            portfolio.addAccount(new com.daviddunn.retirementplanner.domain.financial.Traditional401K(
                    "Traditional employer", AccountOwnership.PRIMARY, new BigDecimal("100000")));
            portfolio.addAccount(new com.daviddunn.retirementplanner.domain.financial.Traditional403B(
                    "Traditional contract", AccountOwnership.PRIMARY, new BigDecimal("100000")));
        }
        var setup = new com.daviddunn.retirementplanner.domain.roth.RothConversionDestinationService();
        assertTrue(setup.applyRolloverDestinations(plan));
        var years = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_ROTH_EMPLOYER_POLICY);
        money("0", years.get(1).getAdjustedGrossIncome());
        money("0", years.get(1).getEndingAccountSnapshots().getFirst().getEndingBalance());
        money(profile.equals("modeled") ? "350000" : "450000",
                years.get(1).getEndingAccountSnapshots().get(1).getEndingBalance());
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void rothOnlyDecedentWithAgeGapNeedsNoTraditionalDivisor(boolean primaryDies, boolean beneficiary) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, 2040, "0", "0", 1960, 1971);
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().forEach(portfolio::removeAccount);
        var decedent = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        portfolio.addAccount(new com.daviddunn.retirementplanner.domain.financial.Roth401K(
                "Synthetic Roth employer", decedent, new BigDecimal("350000")));
        portfolio.addAccount(new com.daviddunn.retirementplanner.domain.financial.CheckingAccount(
                "Synthetic Medicare reserve", AccountOwnership.JOINT, new BigDecimal("30000")));
        new com.daviddunn.retirementplanner.domain.roth.RothConversionDestinationService().applyRolloverDestinations(plan);
        var rows = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_ROTH_EMPLOYER_POLICY);
        for (var row : rows) {
            money("0", row.getRequiredMinimumDistribution());
            money("0", row.getAdjustedGrossIncome());
            assertEquals(0, row.getBeginningInvestableAssets().subtract(row.getAnnualMedicarePremium())
                    .compareTo(row.getEndingInvestableAssets()));
        }
        money("0", rows.getLast().getEndingAccountSnapshots().getFirst().getEndingBalance());
        money("350000", rows.getLast().getEndingAccountSnapshots().getLast().getEndingBalance());

        var traditional = new com.daviddunn.retirementplanner.domain.financial.TraditionalIRA(
                "Synthetic decedent Traditional IRA", decedent, BigDecimal.ZERO);
        portfolio.addAccount(traditional);
        var dormant = assertInstanceOf(ProjectionExecutionResult.Completed.class, engine.projectFederalOnly(plan));
        money("350000", dormant.rothSuccession().transfers().getFirst().amount());
        traditional.setCurrentBalance(new BigDecimal("100000"));
        assertTrue(assertThrows(SpousalIraRmdUnavailable.class, () -> engine.projectFederalOnly(plan))
                .getMessage().contains("Joint and Last Survivor Table"));
        traditional.setCurrentBalance(BigDecimal.ZERO);
        traditional.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                2040, new BigDecimal("100000"), BigDecimal.ZERO, true));
        var refusal = assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                () -> engine.projectFederalOnly(plan));
        assertTrue(refusal.getMessage().contains("Joint and Last Survivor Table"));
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void electiveSchedulingAndRothEmployerTransferRemainIndependent(boolean primaryDies, boolean beneficiary) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, 2033, "0", "0", 1970, 1971);
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().forEach(portfolio::removeAccount);
        var decedent = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        portfolio.addAccount(new com.daviddunn.retirementplanner.domain.financial.Roth401K(
                "Synthetic Roth employer", decedent, new BigDecimal("350000")));
        new com.daviddunn.retirementplanner.domain.roth.RothConversionDestinationService().applyRolloverDestinations(plan);
        var legacy = new RothConversionRequest(true, 2034, new BigDecimal("5000"), RothConversionStopRule.NEVER,
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null);
        plan.setRothConversionRequest(legacy);
        var refusal = assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                () -> engine.projectFederalOnly(plan));
        assertEquals("ROTH_CONVERSION_SCHEDULE_REQUIRED", refusal.reason().name());
        assertEquals(2033, refusal.year());
        assertFalse(refusal.getMessage().contains("2033"));
        assertTrue(refusal.getMessage().contains("disable conversions and click Apply"));

        var schedule = new RothConversionRequest.Scheduling(1, 2034, RothRmdSchedulingPolicy.PERMANENTLY_STOP_AT_FIRST_RMD);
        var fixed = new RothConversionRequest(true, 2034, new BigDecimal("5000"), null,
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null, schedule);
        var bracket = new RothConversionRequest(true, 2034, BigDecimal.ZERO, null,
                RothConversionStrategy.FILL_12_PERCENT_BRACKET, RothConversionFrequency.ONE_TIME, null,
                new RothConversionRequest.Scheduling(1, 2034, RothRmdSchedulingPolicy.SKIP_POSITIVE_RMD_YEARS));
        for (var request : java.util.Arrays.asList(null,
                com.daviddunn.retirementplanner.domain.roth.RothConversionConfiguration.disabled(legacy),
                com.daviddunn.retirementplanner.domain.roth.RothConversionConfiguration.disabled(fixed), fixed, bracket)) {
            plan.setRothConversionRequest(request);
            var complete = assertInstanceOf(ProjectionExecutionResult.Completed.class, engine.projectFederalOnly(plan));
            money("350000", complete.rothSuccession().transfers().getFirst().amount());
            for (var row : complete.completedYears()) {
                money("0", row.getRequiredMinimumDistribution());
                money("0", row.getRothConversion());
                money("0", row.getAdjustedGrossIncome());
                money("350000", row.getEndingAccountSnapshots().stream().map(
                        balance -> balance.getEndingBalance()).reduce(BigDecimal.ZERO, BigDecimal::add));
            }
            money("350000", complete.completedYears().getLast().getEndingAccountSnapshots().getLast().getEndingBalance());
        }
        portfolio.addAccount(new com.daviddunn.retirementplanner.domain.financial.TraditionalIRA(
                "Synthetic survivor IRA", survivor, new BigDecimal("100000")));
        portfolio.addAccount(new com.daviddunn.retirementplanner.domain.financial.CheckingAccount(
                "Synthetic reserves", AccountOwnership.JOINT, new BigDecimal("30000")));
        plan.setRothConversionRequest(fixed);
        var fixedYear = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_ROTH_EMPLOYER_POLICY).getLast();
        money("5000", fixedYear.getRothConversion());
        money("5000", fixedYear.getAdjustedGrossIncome());
        money("0", fixedYear.getFederalTaxableIncome());
        money("0", fixedYear.getAnnualMedicarePremium());
        money("355000", fixedYear.getEndingAccountSnapshots().get(1).getEndingBalance());

        // With zero indexing, the Single 12% ceiling is $50,400 and the deduction is $16,100.
        plan.setRothConversionRequest(bracket);
        var bracketYear = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                engine.projectFederalOnly(plan)).completedYears().getLast();
        money("66500", bracketYear.getRothConversion());
        money("66500", bracketYear.getAdjustedGrossIncome());
        money("50400", bracketYear.getFederalTaxableIncome());
        money("5800", bracketYear.getFederalIncomeTax());
        money("0", bracketYear.getAnnualMedicarePremium());
        money("416500", bracketYear.getEndingAccountSnapshots().get(1).getEndingBalance());
    }

    public static RetirementPlan sixFamilyPostRbdPlan(boolean primaryDies, boolean beneficiary) {
        return sixFamilyPostRbdPlan(primaryDies, beneficiary, false);
    }

    private static RetirementPlan sixFamilyPostRbdPlan(
            boolean primaryDies, boolean beneficiary, boolean modeledDestination) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, 2040, "0", "0", 1960, 1966);
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().forEach(portfolio::removeAccount);
        var deceased = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var decedentPretax = List.of(
                new TraditionalIRA("Decedent Traditional IRA", deceased, new BigDecimal("202000")),
                new com.daviddunn.retirementplanner.domain.financial.RolloverIRA("Decedent Rollover IRA", deceased, new BigDecimal("202000")),
                new com.daviddunn.retirementplanner.domain.financial.Traditional401K("Decedent 401(k)", deceased, new BigDecimal("404000")),
                new com.daviddunn.retirementplanner.domain.financial.Traditional403B("Decedent 403(b) A", deceased, new BigDecimal("202000")),
                new com.daviddunn.retirementplanner.domain.financial.Traditional403B("Decedent 403(b) B", deceased, new BigDecimal("202000")));
        for (var account : decedentPretax) {
            account.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                    2040, account.getCurrentBalance(), BigDecimal.ZERO, true));
            portfolio.addAccount(account);
        }
        portfolio.addAccount(new TraditionalIRA("Survivor Traditional IRA", survivor, new BigDecimal("246000")));
        portfolio.addAccount(new RothIRA(modeledDestination ? "Decedent Roth IRA" : "Survivor Roth IRA",
                modeledDestination ? deceased : survivor, new BigDecimal("100000")));
        portfolio.addAccount(new com.daviddunn.retirementplanner.domain.financial.Roth401K(
                "Decedent Roth 401(k)", deceased, new BigDecimal("350000")));
        assertTrue(new com.daviddunn.retirementplanner.domain.roth.RothConversionDestinationService()
                .applyRolloverDestinations(plan));
        return plan;
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void sixFamilyPostRbdSuccessionKeepsEachMandatoryGroupAndTaxFreeTransfer(
            boolean primaryDies, boolean beneficiary) {
        var plan = sixFamilyPostRbdPlan(primaryDies, beneficiary);
        var rows = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_ROTH_EMPLOYER_POLICY);
        var death = rows.getFirst();
        money("60000", death.getRequiredMinimumDistribution());
        money("60000", death.getAdjustedGrossIncome());
        money("27800", death.getFederalTaxableIncome());
        money("2840", death.getFederalIncomeTax());
        money("2434.80", death.getAnnualMedicarePremium());
        money("384000", death.getEndingAccountSnapshots().get(2).getEndingBalance());
        money("192000", death.getEndingAccountSnapshots().get(3).getEndingBalance());
        money("192000", death.getEndingAccountSnapshots().get(4).getEndingBalance());
        money("384000", death.getEndingAccountSnapshots().get(0).getEndingBalance()
                .add(death.getEndingAccountSnapshots().get(1).getEndingBalance()));
        money("350000", death.getEndingAccountSnapshots().get(7).getEndingBalance());
        var next = rows.getLast();
        money("450000", next.getEndingAccountSnapshots().get(6).getEndingBalance());
        money("0", next.getEndingAccountSnapshots().get(7).getEndingBalance());
        money("0", next.getRothConversion());
        assertEquals(beneficiary ? 0 : 3, next.spousal401kRollovers().size());
        assertEquals(3, next.beneficiary401kRmds().size());
        // Each employer must settle the survivor's age-75 Single Life divisor of 14.8.
        assertEquals(List.of("12972.97", "12972.97", "25945.95"), next.beneficiary401kRmds().stream()
                .map(event -> event.requiredAmount().toPlainString()).sorted().toList());
        money(beneficiary ? "87837.84" : "77501.65", next.getRequiredMinimumDistribution());
        money(beneficiary ? "71737.84" : "61401.65", next.getFederalTaxableIncome());
        money(beneficiary ? "10494.3248" : "8220.363", next.getFederalIncomeTax());
        money("2434.80", next.getAnnualMedicarePremium());
        if (!beneficiary) {
            assertEquals(List.of("179027.03", "179027.03", "358054.05"), next.spousal401kRollovers().stream()
                    .map(event -> event.eligibleTransferredBalance().setScale(2).toPlainString()).sorted().toList());
        }
        for (var row : rows) {
            assertEquals(0, row.getBeginningInvestableAssets().subtract(row.getFederalIncomeTax())
                    .subtract(row.getAnnualMedicarePremium()).setScale(2, java.math.RoundingMode.HALF_UP)
                    .compareTo(row.getEndingInvestableAssets()));
        }
    }

    @ParameterizedTest
    @EnumSource(RothRmdSchedulingPolicy.class)
    void sixFamilyCutoffUsesSurvivorRmdAndNeverTheRothTransfer(RothRmdSchedulingPolicy cutoff) {
        var plan = sixFamilyPostRbdPlan(true, true);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2040, new BigDecimal("5000"), null,
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ANNUAL, null,
                new RothConversionRequest.Scheduling(1, 2041, cutoff)));
        var rows = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_ROTH_EMPLOYER_POLICY);
        money("5000", rows.getFirst().getRothConversion());
        var next = rows.getLast();
        money("87634.59", next.getRequiredMinimumDistribution());
        money(cutoff == RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR ? "5000" : "0", next.getRothConversion());
        assertTrue(rows.stream().flatMap(row -> row.getIncomeSources().stream())
                .filter(source -> source.kind() == IncomeSourceAttribution.Kind.ROTH_CONVERSION)
                .allMatch(source -> source.account().orElseThrow().name().equals("Survivor Traditional IRA")));
    }

    @ParameterizedTest
    @CsvSource({"false,496125", "true,385875"})
    void sixFamilyNonzeroGrowthKeepsRothPrincipalAndFollowingJanuaryOrder(
            boolean modeledDestination, String receivingClosingBalance) {
        var plan = sixFamilyPostRbdPlan(false, false, modeledDestination);
        var assumptions = plan.getPlanningAssumptions();
        var old = assumptions.getEconomicAssumptions();
        plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(new EconomicAssumptions(
                new BigDecimal("0.05"), null, old.getGeneralInflationRate(), old.getHealthcareInflationRate(),
                old.getSocialSecurityColaRate(), null, null, old.getSpousalInheritance())));
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class, engine.projectFederalOnly(plan));
        money("367500", result.rothSuccession().transfers().getFirst().amount()
                .setScale(2, java.math.RoundingMode.HALF_UP));
        var transfer = result.rothSuccession().transfers().getFirst();
        var receiving = result.completedYears().getLast().getEndingAccountSnapshots().stream()
                .filter(balance -> balance.getAccount().getName().equals(transfer.destination().name()))
                .findFirst().orElseThrow();
        money(receivingClosingBalance, receiving.getEndingBalance()
                .setScale(2, java.math.RoundingMode.HALF_UP));
    }

    @Test
    void sixFamilyBracketFillPricesOnlyEligibleTraditionalConversion() {
        var plan = sixFamilyPostRbdPlan(false, false);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2040, BigDecimal.ZERO, null,
                RothConversionStrategy.FILL_12_PERCENT_BRACKET, RothConversionFrequency.ONE_TIME, null,
                new RothConversionRequest.Scheduling(1, 2040, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR)));
        var rows = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_ROTH_EMPLOYER_POLICY);
        var death = rows.getFirst();
        // MFJ 12% limit plus standard deduction, less $60,000 of mandatory income.
        money("73000", death.getRothConversion());
        money("133000", death.getAdjustedGrossIncome());
        money("100800", death.getFederalTaxableIncome());
        money("11600", death.getFederalIncomeTax());
        money("2434.80", death.getAnnualMedicarePremium());
        money("523000", rows.getLast().getEndingAccountSnapshots().get(6).getEndingBalance());
    }

    @Test
    void sixFamilyLowReservesSettleSpendingPremiumsAndTaxFeedback() {
        var plan = sixFamilyPostRbdPlan(true, true);
        var assumptions = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(assumptions.getEconomicAssumptions(),
                assumptions.getTaxAssumptions(), new WithdrawalAssumptions(WithdrawalStrategyType.TAX_DEFERRED_FIRST),
                assumptions.getDeathScenarioAssumptions(), assumptions.getProjectionLengthYears(),
                assumptions.getProjectionStartDate(), assumptions.getStateTaxAssumptions()));
        plan.getHousehold().addExpense(new Expense("Synthetic one-time spending", new BigDecimal("60000"),
                GrowthCategory.GENERAL, LocalDate.of(2040, 1, 1), LocalDate.of(2040, 1, 1), ExpenseType.ONE_TIME));
        var outcome = assertInstanceOf(ProjectionExecutionResult.Completed.class, engine.projectFederalOnly(plan));
        var death = outcome.completedYears().getFirst();
        money("60000", death.getRequiredMinimumDistribution());
        money("2434.80", death.getAnnualMedicarePremium());
        // The $60,000 RMD covers spending. Extra pretax cash X pays Medicare and tax:
        // X = 2434.80 + 2840 + 0.12 * X. The independent result rounds to $5,994.09.
        money("65994.09", death.getAdjustedGrossIncome().setScale(2, java.math.RoundingMode.HALF_UP));
        money("3559.29", death.getFederalIncomeTax().setScale(2, java.math.RoundingMode.HALF_UP));
        money("1842005.91", death.getEndingInvestableAssets());
        money("350000", outcome.rothSuccession().transfers().getFirst().amount());
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {
            "CERTIFICATE_OF_DEPOSIT", "MONEY_MARKET", "TREASURY_BILLS", "TAXABLE_OTHER"})
    void cashProductsFundSpendingAndReportExplicitTaxFreePrincipal(AccountType type) {
        for (var mode : FinancialCalculationMode.values()) {
            var plan = ordinary(mode);
            for (var account : List.copyOf(plan.getAccountPortfolio().getAccounts())) {
                plan.getAccountPortfolio().removeAccount(account);
            }
            plan.getHousehold().addExpense(new Expense("Synthetic living expenses", new BigDecimal("10000")));
            plan.getHousehold().addExpense(new Expense("Synthetic discretionary expense", new BigDecimal("5000"),
                    GrowthCategory.GENERAL, LocalDate.of(2026, 1, 1), null, ExpenseType.ONE_TIME));
            var cash = AccountFactory.create(
                    type, "Synthetic cash", AccountOwnership.PRIMARY, new BigDecimal("100000"));
            plan.getAccountPortfolio().addAccount(cash);
            var row = compareAcrossStates(plan).getFirst();
            money("15000", row.getPortfolioWithdrawal());
            money("85000", row.getEndingInvestableAssets());
            money("0", row.getAdjustedGrossIncome());
            assertCashReceipts(row, IncomeSourceAttribution.Purpose.CASH_FLOW, new BigDecimal("15000"));

            // Exercise the other funding strategy with two CASH occurrences in portfolio order.
            var assumptions = plan.getPlanningAssumptions();
            plan.setPlanningAssumptions(new PlanningAssumptions(assumptions.getEconomicAssumptions(),
                    assumptions.getTaxAssumptions(), new WithdrawalAssumptions(WithdrawalStrategyType.TAX_DEFERRED_FIRST),
                    assumptions.getDeathScenarioAssumptions(), 1, LocalDate.of(2026, 1, 1)));
            // Exhaust the first account, continue in portfolio order, then leave a real shortfall.
            cash.setCurrentBalance(new BigDecimal("6000"));
            plan.getAccountPortfolio().addAccount(AccountFactory.create(
                    AccountType.CHECKING, "Synthetic cash", AccountOwnership.PRIMARY, new BigDecimal("9000")));
            row = engine.projectFederalOnly(plan).completedYears().getFirst();
            money("15000", row.getPortfolioWithdrawal());
            money("0", row.getEndingInvestableAssets());
            assertCashReceipts(row, IncomeSourceAttribution.Purpose.CASH_FLOW,
                    new BigDecimal("6000"), new BigDecimal("9000"));
            plan.getAccountPortfolio().getAccounts().getLast().setCurrentBalance(new BigDecimal("4000"));
            var failure = assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class,
                    engine.projectFederalOnly(plan));
            money("5000", failure.fundingFailure().shortfallAmount());
            assertTrue(failure.completedYears().isEmpty());
        }
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {
            "CERTIFICATE_OF_DEPOSIT", "MONEY_MARKET", "TREASURY_BILLS", "TAXABLE_OTHER"})
    void cashProductsFundConversionTaxUsingCheckingSettlement(AccountType type) {
        for (var product : List.of(AccountType.CHECKING, type)) {
            var plan = ordinary(FinancialCalculationMode.BASIC);
            plan.getAccountPortfolio().addAccount(AccountFactory.create(
                    product, "Synthetic cash", AccountOwnership.PRIMARY, new BigDecimal("1000")));
            plan.getAccountPortfolio().addAccount(AccountFactory.create(
                    AccountType.SAVINGS, "Synthetic reserve", AccountOwnership.PRIMARY, new BigDecimal("10000")));
            plan.setRothConversionRequest(new RothConversionRequest(true, 2026, new BigDecimal("50000"),
                    RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT,
                    RothConversionFrequency.ONE_TIME, null));
            var row = engine.projectFederalOnly(plan).completedYears().getFirst();
            money("50000", row.getAdjustedGrossIncome());
            // The fixture uses the default joint filing status: ($50,000 - $32,200) at 10%.
            money("1780", row.getFederalIncomeTax());
            money("1780", row.getTaxFundingWithdrawal());
            money("509220", row.getEndingInvestableAssets());
            assertCashReceipts(row, IncomeSourceAttribution.Purpose.TAX_FUNDING,
                    new BigDecimal("1000"), new BigDecimal("780"));

            plan.setSpouse(new Person("Synthetic", "Spouse", LocalDate.of(1967, 1, 1)));
            select(plan, StateTaxJurisdiction.AZ);
            row = new ProjectionEngine().projectWithOutcome(plan).completedYears().getFirst();
            assertTrue(row.getStateIncomeTax().signum() > 0);
            money("50000", row.getAdjustedGrossIncome());
            assertCashReceipts(row, IncomeSourceAttribution.Purpose.TAX_FUNDING,
                    new BigDecimal("1000"), row.getTotalIncomeTax().subtract(new BigDecimal("1000")));
            assertEquals(0, new BigDecimal("511000").subtract(row.getTotalIncomeTax())
                    .compareTo(row.getEndingInvestableAssets()));
        }
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {
            "CERTIFICATE_OF_DEPOSIT", "MONEY_MARKET", "TREASURY_BILLS", "TAXABLE_OTHER"})
    void cashProductsFundTaxOnIraRmdAndMedicareWithGrowth(AccountType type) {
        var date = LocalDate.of(2026, 1, 1);
        var household = new Household(new Person("Synthetic", "Participant", LocalDate.of(1946, 1, 1)));
        household.addExpense(new Expense("Synthetic healthcare", new BigDecimal("40000"), GrowthCategory.HEALTHCARE));
        var ira = new TraditionalIRA("Synthetic IRA", AccountOwnership.PRIMARY, new BigDecimal("808000"));
        ira.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                2026, new BigDecimal("808000"), BigDecimal.ZERO, false));
        var cash = AccountFactory.create(type, "Synthetic cash", AccountOwnership.PRIMARY, new BigDecimal("100000"));
        var assumptions = new PlanningAssumptions(new BigDecimal("0.02"), BigDecimal.ZERO, 1, date);
        var plan = new RetirementPlan(household, new AccountPortfolio(List.of(ira, cash)), assumptions);
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        var row = engine.projectFederalOnly(plan).completedYears().getFirst();

        // At age 80, $808,000 / 20.2 = $40,000. RMD cash pays healthcare.
        // Joint filing uses a $32,200 deduction and the 10% bracket on the remaining $7,800.
        money("40000", row.getRequiredMinimumDistribution());
        money("40000", row.getAdjustedGrossIncome());
        money("780", row.getFederalIncomeTax());
        money("18160", row.getInvestmentGrowth());
        assertTrue(row.getAnnualMedicarePremium().signum() > 0);
        assertCashReceipts(row, IncomeSourceAttribution.Purpose.TAX_FUNDING, new BigDecimal("780"));
        money("784160", row.getEndingAccountSnapshots().getFirst().getEndingBalance());
        ArizonaBrokerageProjectionRegressionTest.assertCashConservation(row);
        var spending = row.getHouseholdCashSettlement().spendingWithdrawal();
        assertTrue(spending.compareTo(row.getAnnualMedicarePremium()) >= 0);
        assertCashReceipts(row, IncomeSourceAttribution.Purpose.CASH_FLOW, spending);
        var expectedCash = new BigDecimal("101220").subtract(spending)
                .setScale(2, java.math.RoundingMode.HALF_UP);
        money(expectedCash.toPlainString(), row.getEndingAccountSnapshots().getLast().getEndingBalance()
                .setScale(2, java.math.RoundingMode.HALF_UP));
    }

    private static void assertCashReceipts(ProjectionYear row, IncomeSourceAttribution.Purpose purpose,
                                           BigDecimal... amounts) {
        var receipts = row.getIncomeSources().stream()
                .filter(receipt -> receipt.purpose() == purpose
                        && receipt.kind() == IncomeSourceAttribution.Kind.ORDINARY_WITHDRAWAL)
                .toList();
        assertEquals(amounts.length, receipts.size());
        for (int i = 0; i < amounts.length; i++) {
            assertEquals(0, amounts[i].compareTo(receipts.get(i).grossAmount()));
            money("0", receipts.get(i).modeledTaxableAmount().orElseThrow());
        }
    }

    @ParameterizedTest
    @CsvSource({"PRIMARY_DIES,BASIC", "SPOUSE_DIES,BASIC", "PRIMARY_DIES,ADVANCED", "SPOUSE_DIES,ADVANCED"})
    void taxableCashSurvivorAuthorityUsesOriginalOccurrenceInAllStates(DeathScenario death,
            FinancialCalculationMode mode) {
        var plan = SpousalIraRmdExecutionTest.fixture(death, 2034, "0", "0", false);
        var portfolio = plan.getAccountPortfolio();
        List.copyOf(portfolio.getAccounts()).forEach(portfolio::removeAccount);
        plan.setFinancialCalculationMode(mode);
        var types = List.of(AccountType.CERTIFICATE_OF_DEPOSIT, AccountType.MONEY_MARKET, AccountType.SAVINGS,
                AccountType.CHECKING, AccountType.TREASURY_BILLS, AccountType.TAXABLE_OTHER, AccountType.BROKERAGE);
        var survivor = death == DeathScenario.PRIMARY_DIES ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var decedent = survivor == AccountOwnership.PRIMARY ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        for (var type : types) {
            for (var owner : List.of(decedent, survivor, AccountOwnership.JOINT)) {
                var balance = mode == FinancialCalculationMode.ADVANCED && type == AccountType.BROKERAGE
                        ? BigDecimal.ZERO : new BigDecimal("100000");
                portfolio.addAccount(AccountFactory.create(type, "Synthetic duplicate", owner, balance));
            }
        }
        plan.getHousehold().addExpense(new Expense("Synthetic spending", new BigDecimal("15000"), GrowthCategory.HEALTHCARE));
        var rows = compareAcrossStates(plan);
        assertEquals(21, portfolio.getAccounts().size());
        assertTrue(rows.getFirst().getEndingAccountSnapshots().stream().allMatch(snapshot -> snapshot.taxableSuccession() == null));
        var historicalEngine = ProjectionEngine.forLegacyTaxableOwnership(false);
        var originalRows = historicalEngine.projectFederalOnly(plan).completedYears();
        for (int index = 1; index < rows.size(); index++) {
            var row = rows.get(index);
            var original = originalRows.get(index);
            assertEquals(original.getEndingInvestableAssets(), row.getEndingInvestableAssets());
            assertEquals(original.getFederalIncomeTax(), row.getFederalIncomeTax());
            assertEquals(original.getAnnualMedicarePremium(), row.getAnnualMedicarePremium());
            assertEquals(21, row.getEndingAccountSnapshots().size());
            for (int occurrence = 0; occurrence < 21; occurrence++) {
                var balance = row.getEndingAccountSnapshots().get(occurrence);
                assertSame(portfolio.getAccounts().get(occurrence), balance.getAccount());
                assertEquals(original.getEndingAccountSnapshots().get(occurrence).getEndingBalance(), balance.getEndingBalance());
                var input = balance.getAccount().getOwnership();
                if (input == survivor) assertNull(balance.taxableSuccession());
                else assertEquals(new TaxableAccountSuccession(TaxableAccountSuccession.POLICY, 2034, decedent, survivor),
                        balance.taxableSuccession());
            }
        }
        assertTrue(rows.stream().skip(1).flatMap(row -> row.getIncomeSources().stream())
                .anyMatch(receipt -> receipt.taxableSuccession().isPresent()));
        for (var row : rows.subList(1, rows.size())) {
            for (var receipt : row.getIncomeSources()) if (receipt.taxableSuccession().isPresent()) {
                assertEquals(survivor, receipt.owner().orElseThrow());
                assertNotEquals(survivor, receipt.account().orElseThrow().owner());
                money("0", receipt.modeledTaxableAmount().orElseThrow());
            }
        }

        List.copyOf(portfolio.getAccounts()).forEach(portfolio::removeAccount);
        portfolio.addAccount(AccountFactory.create(AccountType.BROKERAGE, "Synthetic brokerage", decedent, new BigDecimal("500000")));
        if (mode == FinancialCalculationMode.ADVANCED) {
            assertThrows(NiitUnsupportedInputException.class, () -> engine.projectFederalOnly(plan));
        } else {
            var receipt = engine.projectFederalOnly(plan).completedYears().get(1).getIncomeSources().stream()
                    .filter(source -> source.taxableSuccession().isPresent()).findFirst().orElseThrow();
            assertEquals(survivor, receipt.owner().orElseThrow());
            assertTrue(receipt.modeledTaxableAmount().isEmpty());
        }
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"SEP_IRA", "SIMPLE_IRA", "TRADITIONAL_GOVERNMENTAL_457B"})
    void pretaxProductsFundEarlyExpensesAndFederalTax(AccountType type) {
        var plan = ordinary(FinancialCalculationMode.BASIC);
        replaceIraProduct(plan, 0, type);
        plan.getHousehold().getPrimaryPerson().setBirthDate(LocalDate.of(1976, 1, 1));
        plan.getHousehold().addExpense(new Expense("Synthetic expenses", new BigDecimal("40000")));
        var year = compareAcrossStates(plan, type.requiresExpandedEmployerFederalProfile()
                ? ProjectionEngine.FEDERAL_ONLY_EXPANDED_EMPLOYER_POLICY : ProjectionEngine.FEDERAL_ONLY_POLICY).getFirst();
        money("0", year.getRequiredMinimumDistribution());
        // The fixture uses the $32,200 joint deduction. T = 10% × ($40,000 + T − $32,200).
        money("866.67", year.getFederalIncomeTax().setScale(2, java.math.RoundingMode.HALF_UP));
        money("40866.67", year.getAdjustedGrossIncome().setScale(2, java.math.RoundingMode.HALF_UP));
        assertTrue(year.getIncomeSources().stream().anyMatch(source ->
                source.account().filter(account -> account.type() == type).isPresent()
                        && source.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING));
        assertThrows(IllegalArgumentException.class, () -> new ProjectionEngine().project(plan));
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        assertThrows(IllegalArgumentException.class, () -> engine.projectFederalOnly(plan));
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void pretaxIraProductsPreserveSeparateSurvivorAuthorityAcrossStates(boolean primaryDies, boolean beneficiary) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, 2040, "808000", "246000");
        int decedent = 0;
        replaceIraProduct(plan, decedent, AccountType.SEP_IRA);
        replaceIraProduct(plan, 1 - decedent, AccountType.SIMPLE_IRA);
        var rows = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_MIXED_IRAS_POLICY);
        money("50000", rows.getFirst().getRequiredMinimumDistribution());
        money("50000", rows.getFirst().getAdjustedGrossIncome());
        money("1780", rows.getFirst().getFederalIncomeTax());
        var cashPayee = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        assertTrue(rows.getFirst().getIncomeSources().stream().anyMatch(source ->
                source.account().filter(account -> account.type() == AccountType.SEP_IRA).isPresent()
                        && source.owner().orElseThrow() == cashPayee && source.successorRmd().isPresent()));
        var next = rows.getLast();
        money(beneficiary ? "64425.90" : "42362.87", next.getRequiredMinimumDistribution());
        if (beneficiary) money("54468.09", next.beneficiaryIraRmd().requiredAmount());
        else assertNull(next.beneficiaryIraRmd());
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"SEP_IRA", "SIMPLE_IRA"})
    void ownerSuccessorUsesOriginalPretaxProductForBracketConversion(AccountType type) {
        var plan = survivorConversionPlan(true, false, 1970, "0");
        replaceIraProduct(plan, 0, type);
        configureSurvivorSchedule(plan, 2040, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR,
                RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET, true);
        var annual = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_SURVIVOR_CONVERSION_POLICY);
        money("40000", annual.getFirst().getRequiredMinimumDistribution());
        money("0", annual.getFirst().getRothConversion());
        money("36100", annual.getLast().getRothConversion());
        money("20000", annual.getLast().getFederalTaxableIncome());
        var conversion = annual.getLast().getIncomeSources().stream()
                .filter(source -> source.successorConversion().isPresent()).findFirst().orElseThrow();
        assertEquals(type, conversion.account().orElseThrow().type());
        assertEquals(AccountOwnership.PRIMARY, conversion.account().orElseThrow().owner());
        assertEquals(AccountOwnership.SPOUSE, conversion.destination().orElseThrow().owner());
    }

    @Test
    void allFourOwnerIraProductsShareTheSameObligationAndActualDebit() {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, false, 2040, "808000", "246000");
        var portfolio = plan.getAccountPortfolio();
        for (var type : List.of(AccountType.ROLLOVER_IRA, AccountType.SEP_IRA, AccountType.SIMPLE_IRA)) {
            var account = AccountFactory.create(type, "Same name", AccountOwnership.SPOUSE, new BigDecimal("246000"));
            account.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                    2040, new BigDecimal("246000"), BigDecimal.ZERO, false));
            portfolio.addAccount(account);
        }
        var year = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_ROLLOVER_IRAS_POLICY).getFirst();
        // $808,000 / 20.2 decedent and four $246,000 / 24.6 survivor balances.
        money("80000", year.getRequiredMinimumDistribution());
        money("206000", year.getEndingAccountSnapshots().get(1).getEndingBalance());
        for (var type : List.of(AccountType.ROLLOVER_IRA, AccountType.SEP_IRA, AccountType.SIMPLE_IRA)) {
            var balance = year.getEndingAccountSnapshots().stream()
                    .filter(snapshot -> snapshot.getAccount().getType() == type).findFirst().orElseThrow();
            money("246000", balance.getEndingBalance());
        }
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"SEP_IRA", "SIMPLE_IRA"})
    void underAgeOwnerSuccessorCanFundOrdinarySpending(AccountType type) {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, false, 2034, "100000", "0", 1969, 1980);
        replaceIraProduct(plan, 0, type);
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().stream().filter(account -> account.getType() == AccountType.CHECKING)
                .toList().forEach(portfolio::removeAccount);
        for (var account : portfolio.getAccounts()) account.setOpeningRmdAccountData(null);
        plan.getHousehold().addExpense(new Expense("Synthetic survivor expense", new BigDecimal("10000"),
                GrowthCategory.GENERAL, LocalDate.of(2035, 1, 1), null, ExpenseType.ONE_TIME));
        var annual = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_MIXED_IRAS_POLICY);
        money("0", annual.getFirst().getRequiredMinimumDistribution());
        var next = annual.getLast();
        money("0", next.getRequiredMinimumDistribution());
        money("10000", next.getAdjustedGrossIncome());
        var debit = next.getIncomeSources().stream().filter(source -> source.successorOrdinary().isPresent())
                .findFirst().orElseThrow();
        assertEquals(AccountOwnership.PRIMARY, debit.account().orElseThrow().owner());
        assertEquals(AccountOwnership.SPOUSE, debit.owner().orElseThrow());
        assertEquals(type, debit.account().orElseThrow().type());
        money("10000", debit.modeledTaxableAmount().orElseThrow());
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void governmental457bKeepsSeparatePlanMinimumsAcrossAllStates(boolean primaryDies, boolean beneficiary) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, 2040, "808000", "246000");
        replaceIraProduct(plan, 0, AccountType.TRADITIONAL_GOVERNMENTAL_457B);
        var portfolio = plan.getAccountPortfolio();
        var source = portfolio.getAccounts().getFirst();
        var second = AccountFactory.create(AccountType.TRADITIONAL_GOVERNMENTAL_457B,
                source.getName(), source.getOwnership(), new BigDecimal("202000"));
        second.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                2040, new BigDecimal("202000"), BigDecimal.ZERO, true));
        portfolio.addAccount(second);
        var years = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_EXPANDED_EMPLOYER_POLICY);
        var death = years.getFirst();
        money("60000", death.getRequiredMinimumDistribution());
        money("60000", death.getAdjustedGrossIncome());
        money("2840", death.getFederalIncomeTax());
        money("768000", death.getEndingAccountSnapshots().getFirst().getEndingBalance());
        money("192000", death.getEndingAccountSnapshots().getLast().getEndingBalance());
        var next = years.getLast();
        if (beneficiary) {
            assertEquals(2, next.beneficiary401kRmds().size());
            money("54468.09", next.beneficiary401kRmds().getFirst().requiredAmount());
            money("13617.02", next.beneficiary401kRmds().getLast().requiredAmount());
        } else {
            assertEquals(2, next.spousal401kRollovers().size());
            money("713531.91", next.spousal401kRollovers().getFirst().eligibleTransferredBalance());
        }
    }

    @ParameterizedTest
    @CsvSource({"ROTH_403B,true,false", "ROTH_403B,false,true",
            "ROTH_GOVERNMENTAL_457B,true,true", "ROTH_GOVERNMENTAL_457B,false,false"})
    void expandedDesignatedRothTransfersRemainTaxFreeAndIndependentOfTraditionalElection(
            AccountType type, boolean primaryDies, boolean beneficiary) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, 2040, "0", "0");
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().forEach(portfolio::removeAccount);
        var deceased = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var source = AccountFactory.create(type, "Synthetic designated Roth", deceased, new BigDecimal("350000"));
        portfolio.addAccount(source);
        portfolio.addAccount(AccountFactory.create(AccountType.CHECKING,
                "Synthetic reserve for death-year Medicare", AccountOwnership.JOINT, new BigDecimal("10000")));
        assertTrue(new com.daviddunn.retirementplanner.domain.roth.RothConversionDestinationService()
                .applyRolloverDestinations(plan));
        var years = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_EXPANDED_EMPLOYER_POLICY);
        money("0", years.getFirst().getRequiredMinimumDistribution());
        money("0", years.getLast().getRequiredMinimumDistribution());
        money("0", years.getLast().getAdjustedGrossIncome());
        // Keep the rollover conservation oracle independent of annual Medicare cash funding.
        var completed = assertInstanceOf(ProjectionExecutionResult.Completed.class, engine.projectFederalOnly(plan));
        var transfer = completed.rothSuccession().transfers().getFirst();
        money("350000", transfer.amount());
        assertEquals(type, transfer.source().type());
        assertEquals(deceased, transfer.source().owner());
        assertEquals(primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY, transfer.destination().owner());
        money("0", years.getLast().getEndingAccountSnapshots().getFirst().getEndingBalance());
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"ROTH_403B", "ROTH_GOVERNMENTAL_457B"})
    void designatedRothCanFundEarlySpendingWithNoTaxOrLifetimeRmd(AccountType type) {
        var plan = ordinary(FinancialCalculationMode.BASIC);
        plan.getHousehold().getPrimaryPerson().setBirthDate(LocalDate.of(1976, 1, 1));
        replaceIraProduct(plan, 0, type);
        plan.getHousehold().addExpense(new Expense("Synthetic expenses", new BigDecimal("25000")));
        var year = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_EXPANDED_EMPLOYER_POLICY).getFirst();
        money("0", year.getRequiredMinimumDistribution());
        money("0", year.getAdjustedGrossIncome());
        money("25000", year.getPortfolioWithdrawal());
        money("475000", year.getEndingInvestableAssets());
        assertThrows(IllegalArgumentException.class, () -> new ProjectionEngine().project(plan));
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        assertThrows(IllegalArgumentException.class, () -> engine.projectFederalOnly(plan));
    }

    public static RetirementPlan expandedEmployerPlan(boolean primaryDies, boolean beneficiary) {
        var plan = sixFamilyPostRbdPlan(primaryDies, beneficiary);
        var portfolio = plan.getAccountPortfolio();
        var deceased = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        for (var type : List.of(AccountType.TRADITIONAL_GOVERNMENTAL_457B, AccountType.SEP_IRA, AccountType.SIMPLE_IRA)) {
            var balance = new BigDecimal(type == AccountType.TRADITIONAL_GOVERNMENTAL_457B ? "202000" : "20200");
            var account = AccountFactory.create(type, "Synthetic mixed retirement", deceased, balance);
            account.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                    2040, balance, BigDecimal.ZERO, true));
            portfolio.addAccount(account);
        }
        portfolio.addAccount(AccountFactory.create(AccountType.ROTH_403B, "Synthetic Roth 403(b)", deceased, new BigDecimal("50000")));
        portfolio.addAccount(AccountFactory.create(AccountType.ROTH_GOVERNMENTAL_457B,
                "Synthetic governmental Roth", deceased, new BigDecimal("75000")));
        for (var type : List.of(AccountType.BROKERAGE, AccountType.CHECKING, AccountType.SAVINGS,
                AccountType.CERTIFICATE_OF_DEPOSIT, AccountType.MONEY_MARKET, AccountType.TREASURY_BILLS,
                AccountType.TAXABLE_OTHER)) {
            portfolio.addAccount(AccountFactory.create(type, "Synthetic mixed taxable or cash",
                    AccountOwnership.JOINT, BigDecimal.ZERO));
        }
        assertTrue(new com.daviddunn.retirementplanner.domain.roth.RothConversionDestinationService()
                .applyRolloverDestinations(plan));
        return plan;
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void expandedEmployerMixKeepsMandatoryFamiliesAndRothTransfersAcrossStates(boolean primaryDies, boolean beneficiary) {
        var plan = expandedEmployerPlan(primaryDies, beneficiary);
        var years = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_EXPANDED_EMPLOYER_POLICY);
        var death = years.getFirst();
        // $60,000 predecessor total, plus $10,000 governmental plan and $1,000 per new IRA.
        money("72000", death.getRequiredMinimumDistribution());
        money("72000", death.getAdjustedGrossIncome());
        money("4280", death.getFederalIncomeTax());
        var completed = assertInstanceOf(ProjectionExecutionResult.Completed.class, engine.projectFederalOnly(plan));
        assertEquals(3, completed.rothSuccession().transfers().size());
        money("475000", completed.rothSuccession().transfers().stream()
                .map(RothSuccessionExecutionEvidence.Transfer::amount).reduce(BigDecimal.ZERO, BigDecimal::add));
        assertTrue(death.getIncomeSources().stream().anyMatch(receipt -> receipt.successorRmd().isPresent()
                && receipt.account().orElseThrow().type() == AccountType.TRADITIONAL_GOVERNMENTAL_457B
                && receipt.owner().orElseThrow() == (primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY)));
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.EnumSource(WithdrawalStrategyType.class)
    void mixedCategoriesConserveCashAndAssetsAcrossStates(WithdrawalStrategyType strategy) {
        var plan = expandedEmployerPlan(true, false);
        var assumptions = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(assumptions.getEconomicAssumptions(),
                assumptions.getTaxAssumptions(), new WithdrawalAssumptions(strategy),
                assumptions.getDeathScenarioAssumptions(), assumptions.getProjectionLengthYears(),
                assumptions.getProjectionStartDate(), assumptions.getStateTaxAssumptions()));
        plan.getAccountPortfolio().getAccounts().stream()
                .filter(account -> account.getTaxTreatment() == TaxTreatment.TAXABLE
                        || account.getTaxTreatment() == TaxTreatment.CASH)
                .forEach(account -> account.setCurrentBalance(new BigDecimal("10000")));
        var rows = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_EXPANDED_EMPLOYER_POLICY);
        var first = rows.getFirst();
        money("1628400", endingByTreatment(first, TaxTreatment.TAX_DEFERRED));
        money("575000", endingByTreatment(first, TaxTreatment.ROTH));
        money("70000", endingByTreatment(first, TaxTreatment.TAXABLE).add(endingByTreatment(first, TaxTreatment.CASH)));
        for (var row : rows) {
            var cash = row.getHouseholdCashSettlement();
            var endingAssets = row.getEndingAccountSnapshots().stream()
                    .map(ProjectedAccountSnapshot::getEndingBalance)
                    .reduce(row.getEndingRetainedNonQualifiedAssets(), BigDecimal::add);
            assertEquals(0, row.getEndingInvestableAssets().compareTo(endingAssets.setScale(2, java.math.RoundingMode.HALF_UP)));
            assertEquals(0, row.getPortfolioWithdrawal().compareTo(cash.projectedPeriodRmdCash()
                    .add(cash.spendingWithdrawal()).add(cash.taxFundingWithdrawal())));
            assertEquals(0, row.getEndingRetainedNonQualifiedAssets().compareTo(row.getBeginningRetainedNonQualifiedAssets()
                    .add(row.getRetainedNonQualifiedAssetGrowth()).add(cash.retainedHouseholdSurplus())));
            assertEquals(0, cash.guaranteedIncome().add(cash.projectedPeriodRmdCash()).add(cash.spendingWithdrawal())
                    .add(cash.taxFundingWithdrawal()).compareTo(cash.ordinaryExpenses().add(cash.medicarePremiums())
                            .add(cash.incomeTaxes()).add(cash.retainedHouseholdSurplus())));
            assertTrue(row.getAfterTaxEstateValue().compareTo(row.getEndingInvestableAssets()) <= 0);
        }
    }

    private static BigDecimal endingByTreatment(ProjectionYear row, TaxTreatment treatment) {
        return row.getEndingAccountSnapshots().stream()
                .filter(snapshot -> snapshot.getAccount().getTaxTreatment() == treatment)
                .map(ProjectedAccountSnapshot::getEndingBalance).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Test
    void governmental457bRmdHasPriorityOverConversionAndNeedsItsOwnAvailableBalance() {
        var plan = ordinary(FinancialCalculationMode.BASIC);
        plan.getHousehold().getPrimaryPerson().setBirthDate(LocalDate.of(1951, 1, 1));
        replaceIraProduct(plan, 0, AccountType.TRADITIONAL_GOVERNMENTAL_457B);
        var source = plan.getAccountPortfolio().getAccounts().getFirst();
        source.setCurrentBalance(new BigDecimal("20000"));
        source.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                2026, new BigDecimal("246000"), BigDecimal.ZERO, false));
        plan.setRothConversionRequest(new RothConversionRequest(true, 2026, new BigDecimal("30000"),
                RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null));
        var year = engine.projectFederalOnly(plan).completedYears().getFirst();
        money("10000", year.getRequiredMinimumDistribution());
        money("10000", year.getRothConversion());
        money("20000", year.getAdjustedGrossIncome());
        source.setRothConversionAvailability(new com.daviddunn.retirementplanner.domain.roth.EmployerRothConversionAvailability(
                com.daviddunn.retirementplanner.domain.roth.EmployerRothConversionAvailability.Status.NOT_YET_AVAILABLE, null));
        money("0", engine.projectFederalOnly(plan).completedYears().getFirst().getRothConversion());
        source.setCurrentBalance(new BigDecimal("1000"));
        plan.getAccountPortfolio().addAccount(AccountFactory.create(AccountType.CHECKING,
                "Synthetic cash cannot pay a plan RMD", AccountOwnership.PRIMARY, new BigDecimal("100000")));
        var refusal = assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class, engine.projectFederalOnly(plan));
        assertEquals(FundingFailure.Stage.ACCOUNT_RMD, refusal.fundingFailure().stage());
        money("9000", refusal.fundingFailure().shortfallAmount());
    }

    @Test
    void governmental457bRmdRunsAfterOtherEmployerFamiliesWithoutReorderingPositions() {
        var plan = ordinary(FinancialCalculationMode.BASIC);
        plan.getHousehold().getPrimaryPerson().setBirthDate(LocalDate.of(1951, 1, 1));
        replaceIraProduct(plan, 0, AccountType.TRADITIONAL_GOVERNMENTAL_457B);
        var portfolio = plan.getAccountPortfolio();
        var governmental = portfolio.getAccounts().getFirst();
        governmental.setCurrentBalance(BigDecimal.ONE);
        governmental.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                2026, new BigDecimal("246000"), BigDecimal.ZERO, false));
        var contract = AccountFactory.create(AccountType.TRADITIONAL_403B,
                "Synthetic later position", AccountOwnership.PRIMARY, BigDecimal.ONE);
        contract.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                2026, new BigDecimal("123000"), BigDecimal.ZERO, false));
        portfolio.addAccount(contract);
        var failure = assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class, engine.projectFederalOnly(plan));
        assertEquals(FundingFailure.Stage.ACCOUNT_RMD, failure.fundingFailure().stage());
        money("5000", failure.fundingFailure().requiredAmount());
        assertSame(governmental, portfolio.getAccounts().getFirst());
    }

    @ParameterizedTest
    @CsvSource({"TRADITIONAL_IRA,true", "ROLLOVER_IRA,false", "TRADITIONAL_401K,true",
            "TRADITIONAL_403B,false", "SEP_IRA,false", "SIMPLE_IRA,true",
            "TRADITIONAL_GOVERNMENTAL_457B,true"})
    void currentOwnerAccessFundsSpendingAndTaxesWhileLegacyRemainsReproducible(AccountType type, boolean primaryDies) {
        var plan = youngSuccessorPlan(type, primaryDies, "40000");
        var current = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                engine.withOwnerAccessibleSuccessors().projectFederalOnly(plan));
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var year = current.completedYears().getLast();
        money("0", year.getRequiredMinimumDistribution());
        money("40000", year.getIncomeSources().stream()
                .filter(source -> source.successorOrdinary().isPresent()
                        && source.purpose() == IncomeSourceAttribution.Purpose.CASH_FLOW)
                .map(IncomeSourceAttribution::grossAmount).reduce(BigDecimal.ZERO, BigDecimal::add));
        // Single standard deduction $16,100, 10% on $12,400 and 12% thereafter.
        // T = 1240 + .12 * (40000 + T - 16100 - 12400).
        money("2977.27", year.getFederalIncomeTax().setScale(2, java.math.RoundingMode.HALF_UP));
        money("2977.27", year.getTaxFundingWithdrawal().setScale(2, java.math.RoundingMode.HALF_UP));
        assertTrue(year.getIncomeSources().stream().filter(source -> source.successorOrdinary().isPresent())
                .allMatch(source -> source.owner().orElseThrow() == survivor
                        && source.account().orElseThrow().type() == type));
        assertEquals(!type.isSepOrSimpleIra() && !type.requiresExpandedEmployerFederalProfile(),
                engine.projectFederalOnly(plan) instanceof ProjectionExecutionResult.InsufficientFunds);
    }

    public static RetirementPlan youngSuccessorPlan(AccountType type, boolean primaryDies, String spending) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, false, 2034, "100000", "0", 1969, 1980);
        replaceIraProduct(plan, 0, type);
        var portfolio = plan.getAccountPortfolio();
        for (var account : portfolio.getAccounts()) {
            account.setOpeningRmdAccountData(null);
            if (account.getType() == AccountType.CHECKING) account.setCurrentBalance(BigDecimal.ZERO);
        }
        plan.getHousehold().addExpense(new Expense("Synthetic successor spending", new BigDecimal(spending),
                GrowthCategory.GENERAL, LocalDate.of(2035, 1, 1), null, ExpenseType.ONE_TIME));
        return plan;
    }

    public static void replaceIraProduct(RetirementPlan plan, int index, AccountType type) {
        var portfolio = plan.getAccountPortfolio();
        var old = portfolio.getAccounts().get(index);
        var product = AccountFactory.create(type, old.getName(), old.getOwnership(), old.getCurrentBalance());
        product.setOpeningRmdAccountData(old.getOpeningRmdAccountData());
        portfolio.replaceAccount(old, product);
    }

    private List<ProjectionYear> compareAcrossStates(RetirementPlan plan) {
        return compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_POLICY);
    }

    private List<ProjectionYear> compareAcrossStates(RetirementPlan plan, String expectedPolicy) {
        List<ProjectionYear> reference = null;
        List<?> referenceGraph = null;
        var decision = engine.federalOnlyRetirementDecision(plan);
        for (var state : STATES) {
            select(plan, state);
            assertEquals(decision, engine.federalOnlyRetirementDecision(plan));
            var completed = assertInstanceOf(ProjectionExecutionResult.Completed.class, engine.projectFederalOnly(plan));
            assertEquals(expectedPolicy, completed.federalOnly().executionPolicy());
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
        return financialFacts(row, row.getIncomeSources());
    }

    static List<?> financialFacts(ProjectionYear row, List<IncomeSourceAttribution> receipts) {
        return java.util.Arrays.asList(row.getCalendarYear(), row.getBeginningInvestableAssets(), row.getInvestmentGrowth(),
                row.getAnnualExpenses(), row.getRequiredMinimumDistribution(), row.getRmdDistributedBeforeProjection(),
                row.getRmdDistributedInProjection(), row.beneficiaryIraRmd(), row.getPortfolioWithdrawal(),
                row.getTaxFundingWithdrawal(), row.getAdjustedGrossIncome(), row.getFederalTaxableIncome(),
                row.getTaxableSocialSecurity(), row.getFederalIncomeTax(), row.getAnnualMedicarePremium(),
                row.getEndingInvestableAssets(), row.getAfterTaxEstateValue(), row.getRothConversion(),
                row.getHouseholdCashSettlement(), row.getAnnualPartBPremium(), row.getAnnualPartDPremium(),
                row.getEndingRetainedNonQualifiedAssets(), row.getFederalStandardDeduction(), row.getRequestedRothConversion(),
                row.getEndingAccountSnapshots().stream().map(ProjectedAccountSnapshot::getEndingBalance).toList(),
                receipts.stream().map(receipt -> List.of(receipt.kind(), receipt.purpose(), receipt.owner(),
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
