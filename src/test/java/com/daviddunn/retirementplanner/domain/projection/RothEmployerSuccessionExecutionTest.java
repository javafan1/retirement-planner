package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.financial.Roth401K;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.financial.SpousalRothRolloverLinkage;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.roth.RothConversionRequest;
import com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy;
import com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency;
import com.daviddunn.retirementplanner.domain.roth.RothRmdSchedulingPolicy;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class RothEmployerSuccessionExecutionTest {
    @ParameterizedTest
    @CsvSource({"0,350000,370000", "0.05,367500,406875"})
    void federalRolloverAddsToEarlierModeledConversionAndAppliesGrowthOnce(
            String rate, String transferred, String closing) {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, false, 2040, "0", "0", 1980, 1981);
        var accounts = plan.getAccountPortfolio();
        accounts.getAccounts().forEach(accounts::removeAccount);
        var assumptions = plan.getPlanningAssumptions();
        var old = assumptions.getEconomicAssumptions();
        plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(
                new com.daviddunn.retirementplanner.domain.model.EconomicAssumptions(new BigDecimal(rate), null,
                        old.getGeneralInflationRate(), old.getHealthcareInflationRate(), old.getSocialSecurityColaRate(),
                        null, null, old.getSpousalInheritance())));
        accounts.addAccount(new Roth401K("Roth employer", AccountOwnership.PRIMARY, new BigDecimal("350000")));
        accounts.addAccount(new com.daviddunn.retirementplanner.domain.financial.TraditionalIRA(
                "Survivor pretax", AccountOwnership.SPOUSE, new BigDecimal("25000")));
        accounts.addAccount(new com.daviddunn.retirementplanner.domain.financial.CheckingAccount(
                "Reserve", AccountOwnership.JOINT, new BigDecimal("10000")));
        var request = new RothConversionRequest(true, 2040, new BigDecimal("20000"), null,
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null,
                new RothConversionRequest.Scheduling(1, 2040, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR));
        var setup = new com.daviddunn.retirementplanner.domain.roth.RothConversionDestinationService();
        setup.apply(plan, request);
        var receiving = accounts.getAccounts().getLast();
        assertTrue(setup.ownersRequiringRolloverDestination(plan).isEmpty());
        assertTrue(setup.applyRolloverDestinations(plan));
        assertSame(receiving, accounts.getAccounts().getLast());

        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class, new ProjectionEngine().projectFederalOnly(plan));
        money("20000", result.completedYears().getFirst().getAdjustedGrossIncome());
        money("20000", result.completedYears().getFirst().getEndingAccountSnapshots().getLast().getEndingBalance());
        var transfer = result.rothSuccession().transfers().getFirst();
        money(transferred, transfer.amount().setScale(2, java.math.RoundingMode.HALF_UP));
        assertEquals(0, transfer.amount().compareTo(result.completedYears().getFirst()
                .getEndingAccountSnapshots().getFirst().getEndingBalance()));
        money("20000", transfer.destinationOpeningPrincipal());
        var year = result.completedYears().getLast();
        money("0", year.getAdjustedGrossIncome());
        money("0", year.getRothConversion());
        money(closing, year.getEndingAccountSnapshots().getLast().getEndingBalance()
                .setScale(2, java.math.RoundingMode.HALF_UP));
        money("0", year.getEndingAccountSnapshots().getFirst().getEndingBalance());
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void federalModeledDestinationConservesPrincipal(boolean primaryDies, boolean beneficiary) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, 2040, "0", "0", 1980, 1981);
        var accounts = plan.getAccountPortfolio();
        accounts.getAccounts().forEach(accounts::removeAccount);
        var deceased = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var source = new Roth401K("Roth employer", deceased, new BigDecimal("350000"));
        accounts.addAccount(source);
        var service = new com.daviddunn.retirementplanner.domain.roth.RothConversionDestinationService();
        assertEquals(java.util.List.of(survivor), service.ownersRequiringRolloverDestination(plan));
        service.applyRolloverDestinations(plan);
        service.applyRolloverDestinations(plan);
        assertEquals(2, accounts.getAccounts().size());
        var destination = SpousalRothRolloverLinkage.firstDestination(accounts, survivor);
        money("0", destination.getCurrentBalance());
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                new ProjectionEngine().projectFederalOnly(plan));
        money("350000", result.rothSuccession().transfers().getFirst().amount());
        money("350000", result.completedYears().get(1).getEndingAccountSnapshots().getLast().getEndingBalance());
        money("0", result.completedYears().get(1).getAdjustedGrossIncome());
        money("0", result.completedYears().get(1).getRequiredMinimumDistribution());
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void transfersOnceAtTheFollowingOpening(boolean primaryDies, boolean beneficiary) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, 2040, "0", "0", 1980, 1981);
        var accounts = plan.getAccountPortfolio();
        accounts.getAccounts().forEach(accounts::removeAccount);
        var deceased = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var source = new Roth401K("Roth employer source", deceased, new BigDecimal("50000"));
        var destination = new RothIRA("Survivor Roth", survivor, new BigDecimal("40000"));
        accounts.addAccount(source);
        accounts.addAccount(destination);
        var engine = new ProjectionEngine();
        assertThrows(IllegalArgumentException.class, () -> engine.projectSpousalRothEmployerSuccession(plan));

        SpousalRothRolloverLinkage.confirm(accounts, source, LocalDate.of(2040, 1, 1), survivor, destination);
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                engine.projectSpousalRothEmployerSuccession(plan)).projection();
        var deathYear = result.getYearAt(0);
        var transferYear = result.getYearAt(1);
        money("50000", deathYear.getEndingAccountSnapshots().getFirst().getEndingBalance());
        money("40000", deathYear.getEndingAccountSnapshots().getLast().getEndingBalance());
        money("0", transferYear.getEndingAccountSnapshots().getFirst().getEndingBalance());
        money("90000", transferYear.getEndingAccountSnapshots().getLast().getEndingBalance());
        money("0", transferYear.getRothConversion());
        money("0", transferYear.getPortfolioWithdrawal());
        money("0", transferYear.getAdjustedGrossIncome());
        money("0", transferYear.getRequiredMinimumDistribution());
        money("50000", source.getCurrentBalance());
    }

    @ParameterizedTest
    @CsvSource({"true,true", "false,false"})
    void preservesAnOriginalRothIraOccurrenceAndEstablishesFollowingYearOwnership(
            boolean primaryDies, boolean beneficiary) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, 2040, "0", "0", 1980, 1981);
        var accounts = plan.getAccountPortfolio();
        accounts.getAccounts().forEach(accounts::removeAccount);
        var deceased = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var original = new RothIRA("Original Roth", deceased, new BigDecimal("100000"));
        accounts.addAccount(original);
        accounts.addAccount(new RothIRA("Survivor Roth", survivor, new BigDecimal("40000")));

        var completed = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                new ProjectionEngine().projectSpousalRothEmployerSuccession(plan));
        var evidence = completed.rothSuccession().ownAccounts().getFirst();
        assertEquals(survivor, evidence.survivor());
        assertEquals(deceased, evidence.source().owner());
        assertEquals(LocalDate.of(2041, 1, 1), evidence.effectiveDate());
        money("100000", evidence.openingPrincipal());
        for (var year : completed.completedYears()) {
            money("100000", year.getEndingAccountSnapshots().getFirst().getEndingBalance());
            money("40000", year.getEndingAccountSnapshots().getLast().getEndingBalance());
            money("0", year.getAdjustedGrossIncome());
            money("0", year.getRequiredMinimumDistribution());
        }
    }

    @ParameterizedTest
    @CsvSource({"true,true", "false,false"})
    void preservesCombinedMandatoryDistributions(boolean primaryDies, boolean beneficiary) {
        var plan = CombinedSpousalExecutionTest.fixture(primaryDies, !beneficiary, false);
        var deceased = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var accounts = plan.getAccountPortfolio();
        var source = new Roth401K("Roth employer", deceased, new BigDecimal("50000"));
        accounts.addAccount(new RothIRA("Original deceased Roth", deceased, new BigDecimal("100000")));
        accounts.addAccount(source);
        accounts.addAccount(new RothIRA("Survivor Roth", survivor, new BigDecimal("40000")));
        var death = LocalDate.of(2040, 1, 1);
        SpousalRothRolloverLinkage.confirm(accounts, source, death, survivor,
                SpousalRothRolloverLinkage.firstDestination(accounts, survivor));

        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                new ProjectionEngine().projectSpousalRothEmployerSuccession(plan));
        var deathYear = result.completedYears().getFirst();
        money("40000", deathYear.getRequiredMinimumDistribution());
        money("50000", result.rothSuccession().transfers().getFirst().amount());
        assertEquals(1, result.rothSuccession().ownAccounts().size());
    }

    @ParameterizedTest
    @CsvSource({"2040", "2041"})
    void successorRothCanFundSpendingOnlyAfterEffectiveOwnership(int spendingYear) {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, true, 2040, "0", "0", 1980, 1981);
        var accounts = plan.getAccountPortfolio();
        accounts.getAccounts().forEach(accounts::removeAccount);
        accounts.addAccount(new RothIRA("Original primary Roth", AccountOwnership.PRIMARY, new BigDecimal("100000")));
        plan.getHousehold().addExpense(new com.daviddunn.retirementplanner.domain.financial.Expense(
                "One-time spending", new BigDecimal("1000"),
                com.daviddunn.retirementplanner.domain.financial.GrowthCategory.GENERAL,
                LocalDate.of(spendingYear, 1, 1), LocalDate.of(spendingYear, 1, 1), com.daviddunn.retirementplanner.domain.financial.ExpenseType.ONE_TIME));
        var result = new ProjectionEngine().projectSpousalRothEmployerSuccession(plan);
        if (spendingYear == 2040) {
            assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class, result);
            return;
        }
        var year = assertInstanceOf(ProjectionExecutionResult.Completed.class, result).completedYears().getLast();
        var receipt = year.getIncomeSources().stream().filter(source -> source.successorOrdinary().isPresent())
                .findFirst().orElseThrow();
        assertEquals(AccountOwnership.SPOUSE, receipt.owner().orElseThrow());
        assertEquals(AccountOwnership.PRIMARY, receipt.account().orElseThrow().owner());
        money("0", receipt.modeledTaxableAmount().orElseThrow());
        money("99000", year.getEndingAccountSnapshots().getFirst().getEndingBalance());
    }

    @org.junit.jupiter.api.Test
    void rolloverAndConversionShareDestinationWithoutSharingTaxTreatment() {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, true, 2040, "0", "0", 1980, 1981);
        var accounts = plan.getAccountPortfolio();
        accounts.getAccounts().forEach(accounts::removeAccount);
        var source = new Roth401K("Roth employer", AccountOwnership.PRIMARY, new BigDecimal("50000"));
        var destination = new RothIRA("Survivor Roth", AccountOwnership.SPOUSE, new BigDecimal("40000"));
        accounts.addAccount(source);
        accounts.addAccount(destination);
        accounts.addAccount(new com.daviddunn.retirementplanner.domain.financial.TraditionalIRA(
                "Survivor pretax", AccountOwnership.SPOUSE, new BigDecimal("25000")));
        accounts.addAccount(new com.daviddunn.retirementplanner.domain.financial.CheckingAccount(
                "Reserve", AccountOwnership.JOINT, new BigDecimal("10000")));
        SpousalRothRolloverLinkage.confirm(accounts, source, LocalDate.of(2040, 1, 1),
                AccountOwnership.SPOUSE, destination);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2041, new BigDecimal("20000"), null,
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null,
                new RothConversionRequest.Scheduling(1, 2041, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR)));

        var completed = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                new ProjectionEngine().projectSpousalRothEmployerSuccession(plan));
        var year = completed.completedYears().getLast();
        money("110000", year.getEndingAccountSnapshots().get(1).getEndingBalance());
        money("20000", year.getRothConversion());
        money("20000", year.getAdjustedGrossIncome());
        money("50000", completed.rothSuccession().transfers().getFirst().amount());
    }

    @ParameterizedTest
    @EnumSource(RothRmdSchedulingPolicy.class)
    void mixedRothSuccessionKeepsRmdSchedulingAndTraditionalConversionAuthority(RothRmdSchedulingPolicy policy) {
        var plan = CombinedSpousalExecutionTest.fixture(true, true, true);
        plan.getAccountPortfolio().addAccount(new RothIRA("Original primary Roth", AccountOwnership.PRIMARY,
                new BigDecimal("100000")));
        plan.setRothConversionRequest(new RothConversionRequest(true, 2041, new BigDecimal("1000000"), null,
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null,
                new RothConversionRequest.Scheduling(1, 2041, policy),
                RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA));
        var completed = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                new ProjectionEngine().projectSpousalRothEmployerSuccession(plan));
        var year = completed.completedYears().getLast();
        money("45293.11", year.getRequiredMinimumDistribution());
        money(policy == RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR ? "428000" : "0",
                year.getRothConversion());
        assertTrue(year.getIncomeSources().stream()
                .filter(row -> row.kind()
                        == com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.ROTH_CONVERSION)
                .allMatch(row -> row.account().orElseThrow().type()
                        != com.daviddunn.retirementplanner.domain.model.AccountType.TRADITIONAL_401K
                        && row.owner().orElseThrow() == AccountOwnership.SPOUSE));
    }

    @org.junit.jupiter.api.Test
    void mixedBracketFillUsesTaxableTraditionalIncomeAndIgnoresRothOwnershipEvents() {
        var plan = CombinedSpousalExecutionTest.fixture(true, true, false);
        plan.getAccountPortfolio().addAccount(new RothIRA("Original primary Roth", AccountOwnership.PRIMARY,
                new BigDecimal("100000")));
        plan.setRothConversionRequest(new RothConversionRequest(true, 2041, BigDecimal.ZERO, null,
                RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET, RothConversionFrequency.ONE_TIME,
                new BigDecimal("50000"),
                new RothConversionRequest.Scheduling(1, 2041, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR),
                RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA));
        var year = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                new ProjectionEngine().projectSpousalRothEmployerSuccession(plan)).completedYears().getLast();
        money("20806.89", year.getRothConversion());
        money("66100", year.getAdjustedGrossIncome());
        money("50000", year.getFederalTaxableIncome());
        assertTrue(year.getAnnualMedicarePremium().signum() > 0);
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> "Actual " + actual);
    }
}
