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
            "true,TRADITIONAL_401K", "false,TRADITIONAL_401K"})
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
    @CsvSource({"TRADITIONAL_IRA", "ROLLOVER_IRA", "TRADITIONAL_401K"})
    void conversionTaxFundingFeedsBackIntoFederallyTaxableIncome(AccountType family) {
        var plan = family == AccountType.TRADITIONAL_401K
                ? SpousalPostRbd401kExecutionTest.fixture(true, 2030, 1968, 1970, "100000", "100000")
                : SpousalIraDeathYearExecutionTest.opening(true, true, 2030, "100000", "100000", 1968, 1970);
        if (family == AccountType.ROLLOVER_IRA) replaceOriginalIraWithRollover(plan, 1);
        var accounts = plan.getAccountPortfolio();
        accounts.getAccounts().stream().filter(account -> account instanceof com.daviddunn.retirementplanner.domain.financial.CheckingAccount)
                .toList().forEach(accounts::removeAccount);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2031, new BigDecimal("41200"), null,
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null,
                new RothConversionRequest.Scheduling(1, 2031, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR)));
        var policy = switch (family) {
            case TRADITIONAL_401K -> ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY;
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
        portfolio.addAccount(new com.daviddunn.retirementplanner.domain.financial.Traditional403B(
                "Synthetic excluded employer plan", AccountOwnership.SPOUSE, BigDecimal.ONE));
        assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                () -> engine.projectFederalOnly(plan));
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

    @Test
    void employerRolloverYearBracketPricesMandatoryCashAndOnlyConvertsAnIra() {
        var plan = CombinedSpousalExecutionTest.fixture(true, true, false);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2041, BigDecimal.ZERO, null,
                RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET, RothConversionFrequency.ONE_TIME,
                new BigDecimal("50000"),
                new RothConversionRequest.Scheduling(1, 2041, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR),
                RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA));
        var year = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY).getLast();
        // The mandatory cash is $45,293.11. The $50,000 target plus the $16,100 deduction
        // allows $20,806.89 of conversion. The required payment and transfer stay separate.
        money("45293.11", year.getRequiredMinimumDistribution());
        money("20806.89", year.getRothConversion());
        money("66100", year.getAdjustedGrossIncome());
        money("50000", year.getFederalTaxableIncome());
        assertTrue(year.getIncomeSources().stream().filter(receipt -> receipt.kind() == IncomeSourceAttribution.Kind.ROTH_CONVERSION)
                .allMatch(receipt -> receipt.account().orElseThrow().type() == AccountType.TRADITIONAL_IRA));
    }

    @Test
    void decedentAndBeneficiaryEmployerMinimumsDoNotTriggerSurvivorCutoff() {
        var plan = SpousalPostRbd401kExecutionTest.fixture(true, 2040, 1960, 1970, "808000", "100000");
        configureSurvivorSchedule(plan, 2040, RothRmdSchedulingPolicy.PERMANENTLY_STOP_AT_FIRST_RMD,
                RothConversionStrategy.FIXED_AMOUNT, false);
        var rows = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY);
        money("40000", rows.getFirst().getRequiredMinimumDistribution());
        assertTrue(rows.getLast().beneficiary401kRmds().getFirst().requiredAmount().signum() > 0);
        for (var year : rows) money("20000", year.getRothConversion());
    }

    @ParameterizedTest
    @CsvSource({"SKIP_POSITIVE_RMD_YEARS,0", "PERMANENTLY_STOP_AT_FIRST_RMD,0", "CONTINUE_THROUGH_END_YEAR,20000"})
    void originalSurvivorEmployerMinimumTriggersStrategy(RothRmdSchedulingPolicy policy, String conversionAmount) {
        var plan = survivorConversionPlan(true, false, 1965, "100000");
        var portfolio = plan.getAccountPortfolio();
        var ira = portfolio.getAccounts().get(1);
        ira.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                2040, BigDecimal.ZERO, BigDecimal.ZERO, false));
        var employer = new com.daviddunn.retirementplanner.domain.financial.Traditional401K(
                "Synthetic survivor employer", AccountOwnership.SPOUSE, new BigDecimal("246000"));
        employer.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                2040, new BigDecimal("246000"), BigDecimal.ZERO, false));
        portfolio.addAccount(employer);
        configureSurvivorSchedule(plan, 2040, policy, RothConversionStrategy.FIXED_AMOUNT, false);
        var rows = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY);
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
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void employerOnlyPreRbdNeedsNoIraPlaceholder(boolean primaryDies, boolean beneficiary) {
        var plan = SpousalPostRbd401kExecutionTest.fixture(primaryDies, 2030, 1960, 1965, "808000", "0");
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().getFirst().setRetirementParticipantFacts(
                com.daviddunn.retirementplanner.domain.model.RetirementParticipantFacts.UNKNOWN);
        portfolio.getAccounts().stream().filter(account -> account.getType() == AccountType.TRADITIONAL_IRA
                        || account.getType() == AccountType.ROTH_IRA)
                .toList().forEach(portfolio::removeAccount);
        if (!beneficiary) {
            var assumptions = plan.getPlanningAssumptions();
            plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(assumptions.getEconomicAssumptions()
                    .withSpousalInheritance(new com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption(
                            com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER))));
        }
        var next = compareAcrossStates(plan, ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY).getLast();
        money("0", next.getRequiredMinimumDistribution());
        money("0", next.getAdjustedGrossIncome());
        money("808000", next.getEndingAccountSnapshots().getFirst().getEndingBalance());
        if (beneficiary) assertTrue(next.spousal401kRollovers().isEmpty());
        else money("808000", next.spousal401kRollovers().getFirst().eligibleTransferredBalance());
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

    private static RetirementPlan survivorConversionPlan(boolean primaryDies, boolean beneficiary, int survivorBirth,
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

    private static void configureSurvivorSchedule(RetirementPlan plan, int start, RothRmdSchedulingPolicy cutoff,
            RothConversionStrategy strategy, boolean ownSuccessor) {
        plan.setRothConversionRequest(new RothConversionRequest(true, start, new BigDecimal("20000"), null,
                strategy, RothConversionFrequency.ANNUAL,
                strategy == RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET ? new BigDecimal("20000") : null,
                new RothConversionRequest.Scheduling(1, 2041, cutoff),
                ownSuccessor ? RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA : null));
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
