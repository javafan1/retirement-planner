package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.financial.Account;
import com.daviddunn.retirementplanner.domain.financial.AccountFactory;
import com.daviddunn.retirementplanner.domain.financial.Expense;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.BasicEstimatedTaxFundingCover;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.RMD;
import static com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Purpose.TAX_FUNDING;
import static com.daviddunn.retirementplanner.domain.model.AccountOwnership.*;
import static com.daviddunn.retirementplanner.domain.model.AccountType.*;
import static com.daviddunn.retirementplanner.domain.model.WithdrawalStrategyType.*;
import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

public class EstimatorAccountsTest {
    @TempDir Path folder;
    private final BasicEstimatedGovernmentRules rules = BasicEstimatedGovernmentRules.captureBundled();

    private static RetirementPlan fixture(Path folder, String profile, WithdrawalStrategyType order,
            LocalDate start, int years) throws IOException {
        var plan = CompatibilityFixtures.planForResults(folder, profile);
        var p = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(p.getEconomicAssumptions(), p.getTaxAssumptions(),
                new WithdrawalAssumptions(order), p.getDeathScenarioAssumptions(), years, start,
                p.getStateTaxAssumptions()));
        var portfolio = plan.getAccountPortfolio();
        List.copyOf(portfolio.getAccounts()).forEach(portfolio::removeAccount);
        return plan;
    }

    private static Account add(RetirementPlan plan, AccountType type, AccountOwnership owner, String balance) {
        var account = AccountFactory.create(type, type.toString(), owner, new BigDecimal(balance));
        plan.getAccountPortfolio().addAccount(account);
        return account;
    }

    public static RetirementPlan mixed(Path folder, WithdrawalStrategyType order) throws IOException {
        var plan = fixture(folder, "I03null-MI-single", order, LocalDate.of(2026, 1, 1), 1);
        add(plan, ROTH_403B, PRIMARY, "100000");
        add(plan, BROKERAGE, PRIMARY, "1500");
        add(plan, SEP_IRA, PRIMARY, "32434.80");
        add(plan, MONEY_MARKET, PRIMARY, "1000");
        return plan;
    }

    private List<ProjectionYear> project(RetirementPlan plan) {
        var result = ProjectionEngine.projectIndependentEstimated(plan, rules);
        assertEquals(ProjectionExecutionResult.Status.COMPLETED, result.status());
        for (var y : result.completedYears()) {
            var cash = y.getHouseholdCashSettlement();
            amount(y.getBeginningInvestableAssets().add(y.getInvestmentGrowth()).add(y.getGuaranteedIncome())
                    .subtract(cash.ordinaryExpenses()).subtract(y.getAnnualMedicarePremium())
                    .subtract(y.getTotalIncomeTax()), y.getEndingInvestableAssets());
            amount(y.getTotalIncomeTax(), cash.incomeTaxes());
            amount(y.getRmdDistributedInProjection(), cash.projectedPeriodRmdCash());
            amount(y.getAdjustedGrossIncome(), y.basicEstimatedStateTax().orElseThrow().estimate().federalIncome().federalAgi());
            assertTrue(y.getIncomeSources().stream().allMatch(s -> s.niit().isEmpty() && s.calculationMode().isEmpty()));
        }
        return result.completedYears();
    }

    @ParameterizedTest
    @EnumSource(WithdrawalStrategyType.class)
    void mixedSpendingAndFundingCrossClassBoundariesAtTheMinimumCent(WithdrawalStrategyType order) throws Exception {
        var plan = mixed(folder, order);
        var y = project(plan).getFirst();
        var rows = y.getIncomeSources().stream().filter(s -> s.account().isPresent()).toList();
        assertEquals(order == TAXABLE_FIRST
                        ? List.of(MONEY_MARKET, BROKERAGE, SEP_IRA, SEP_IRA, ROTH_403B)
                        : List.of(SEP_IRA, MONEY_MARKET, BROKERAGE, ROTH_403B),
                rows.stream().map(s -> s.account().orElseThrow().type()).toList());
        assertEquals(order == TAXABLE_FIRST ? 2 : 3, rows.stream().filter(s -> s.purpose() == TAX_FUNDING).count());
        var broker = rows.stream().filter(s -> s.account().orElseThrow().type() == BROKERAGE).findFirst().orElseThrow();
        assertEquals(order == TAX_DEFERRED_FIRST, broker.purpose() == TAX_FUNDING);
        assertTrue(broker.modeledTaxableAmount().isEmpty());
        money("1500", broker.grossAmount());
        money("590.66", rows.getLast().grossAmount());
        money("0", rows.getLast().modeledTaxableAmount().orElseThrow());
        money("32434.80", y.getAdjustedGrossIncome());
        money("1712.176", y.getFederalIncomeTax());
        money("1378.48", y.getStateIncomeTax());
        money("3090.66", y.getTaxFundingWithdrawal());
        money("0.004", y.getEndingRetainedNonQualifiedAssets());
        money("99409.34", y.getEndingBalance(plan.getAccountPortfolio().getAccounts().getFirst()));
        money("100000", plan.getAccountPortfolio().getAccounts().getFirst().getCurrentBalance());
    }

    @ParameterizedTest
    @EnumSource(WithdrawalStrategyType.class)
    void allEighteenProductsCoexistWithIdenticalResultsAcrossRawModes(WithdrawalStrategyType order) throws Exception {
        for (var profile : List.of("single", "couple")) {
            List<BigDecimal> expected = null;
            for (var mode : List.of("null", "bas", "adv")) {
                var plan = fixture(folder, "I03" + mode + "-MI-" + profile, order, LocalDate.of(2026, 1, 1), 2);
                for (var type : AccountType.values()) {
                    if (type == INHERITED_ROTH_IRA || type == INHERITED_TRADITIONAL_IRA) continue;
                    var owner = !plan.getHousehold().hasSpouse() ? PRIMARY : !type.requiresIndividualOwnership()
                            ? JOINT : type == SEP_IRA || type == ROTH_403B ? SPOUSE : PRIMARY;
                    add(plan, type, owner, type == ROTH_401K ? "200000" : "3000");
                }
                var years = project(plan);
                assertEquals(18, years.getFirst().getEndingAccountSnapshots().size());
                var results = years.stream().flatMap(y -> java.util.stream.Stream.of(y.getAdjustedGrossIncome(),
                        y.getStateIncomeTax(), y.getFederalIncomeTax(), y.getTaxFundingWithdrawal(),
                        y.getEndingInvestableAssets(), y.getAfterTaxEstateValue())).toList();
                if (expected == null) expected = results;
                else assertEquals(expected, results);
            }
        }
    }

    @ParameterizedTest
    @EnumSource(AccountType.class)
    void singleProductsUseOnlyTheirModeledTaxableAmount(AccountType type) throws Exception {
        var plan = CompatibilityFixtures.planForResults(folder, "I03adv-MI-product-" + type.name() + "-PRIMARY");
        if (type == INHERITED_ROTH_IRA || type == INHERITED_TRADITIONAL_IRA) {
            assertThrows(IllegalArgumentException.class, () -> project(plan));
            return;
        }
        for (var y : project(plan)) {
            var paid = y.getIncomeSources().stream().filter(s -> s.account().isPresent())
                    .map(IncomeSourceAttribution::grossAmount).reduce(ZERO, BigDecimal::add);
            amount(y.getPortfolioWithdrawal(), paid.add(y.getBeginningRetainedNonQualifiedAssets()));
            amount(type.isSubjectToOwnerRmd() ? paid : ZERO, y.getAdjustedGrossIncome());
            if (type.isSubjectToOwnerRmd() && y.getCalendarYear() == 2027) {
                money("0.0032", y.getBeginningRetainedNonQualifiedAssets());
                money("36125.1368", paid);
            }
            assertEquals(type.isSubjectToOwnerRmd(), y.getTaxFundingWithdrawal().signum() > 0);
            assertTrue(paid.signum() > 0);
            assertTrue(y.getIncomeSources().stream().flatMap(s -> s.account().stream())
                    .allMatch(ref -> ref.type() == type && ref.owner() == PRIMARY));
            amount(y.getBeginningRetainedNonQualifiedAssets(), y.getIncomeSources().stream()
                    .filter(s -> s.account().isEmpty()).map(IncomeSourceAttribution::grossAmount)
                    .reduce(ZERO, BigDecimal::add));
        }
    }

    public static RetirementPlan opening(Path folder) throws IOException {
        var plan = fixture(folder, "I03adv-MI-couple", TAXABLE_FIRST, LocalDate.of(2026, 7, 1), 2);
        for (var owner : List.of(PRIMARY, SPOUSE)) {
            plan.getHousehold().peopleByOwner().get(owner).setBirthDate(LocalDate.of(1950, 1, 1));
        }
        for (var type : List.of(SEP_IRA, SIMPLE_IRA, ROLLOVER_IRA, TRADITIONAL_401K, TRADITIONAL_403B,
                TRADITIONAL_GOVERNMENTAL_457B)) {
            var owner = type == SIMPLE_IRA || type == TRADITIONAL_403B ? SPOUSE : PRIMARY;
            add(plan, type, owner, "237000").setOpeningRmdAccountData(new OpeningRmdAccountData(2026,
                    new BigDecimal("237000"), new BigDecimal(type == TRADITIONAL_401K ? "10000" : "2000")));
        }
        add(plan, BROKERAGE, JOINT, "100000");
        add(plan, ROTH_GOVERNMENTAL_457B, SPOUSE, "100000");
        return plan;
    }

    @Test
    void openingIrasPoolByOwnerButEmployerMinimumsStaySeparate() throws Exception {
        var plan = opening(folder);
        var years = project(plan);
        var y = years.getFirst();
        money("60000", y.getRequiredMinimumDistribution());
        money("20000", y.getRmdDistributedBeforeProjection());
        money("40000", y.getRmdDistributedInProjection());
        money("60000", y.getAdjustedGrossIncome());
        money("2550", y.getStateIncomeTax());
        money("0", y.getTaxFundingWithdrawal());
        var rmd = y.getIncomeSources().stream().filter(s -> s.kind() == RMD).toList();
        assertEquals(4, rmd.size());
        for (var source : rmd) {
            var ref = source.account().orElseThrow();
            assertTrue(List.of(SEP_IRA, SIMPLE_IRA, TRADITIONAL_403B, TRADITIONAL_GOVERNMENTAL_457B).contains(ref.type()));
            assertEquals(ref.owner(), source.owner().orElseThrow());
            money(ref.type() == SEP_IRA ? "16000" : "8000", source.grossAmount());
        }
        assertTrue(y.getEndingRetainedNonQualifiedAssets().signum() > 0);
        amount(y.getEndingRetainedNonQualifiedAssets(), years.getLast().getBeginningRetainedNonQualifiedAssets());
        var employer = plan.getAccountPortfolio().getAccounts().get(5);
        employer.setCurrentBalance(new BigDecimal("7999"));
        var shortage = assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class,
                ProjectionEngine.projectIndependentEstimated(plan, rules)).fundingFailure();
        assertEquals(FundingFailure.Stage.ACCOUNT_RMD, shortage.stage());
        money("1", shortage.shortfallAmount());
        employer.setOpeningRmdAccountData(null);
        assertThrows(IllegalStateException.class, () -> project(plan));
    }

    @ParameterizedTest
    @ValueSource(strings = {"Primary", "Spouse"})
    void taxableSurvivorPaysTaxAndSpendingButExposedRetirementRefuses(String death) throws Exception {
        var survivor = death.equals("Primary") ? SPOUSE : PRIMARY;
        var deceased = survivor == PRIMARY ? SPOUSE : PRIMARY;
        var plan = fixture(folder, "I03bas-MI-couple" + death + "DiesNoExposure"
                + (survivor == SPOUSE ? "SpouseOnly" : "") + "Pension", TAXABLE_FIRST, LocalDate.of(2026, 1, 1), 4);
        plan.getHousehold().addExpense(new Expense("Extra", new BigDecimal("20000")));
        add(plan, SIMPLE_IRA, survivor, "300000");
        add(plan, BROKERAGE, JOINT, "200000");
        var year = project(plan).getLast();
        var debits = year.getIncomeSources().stream().filter(s -> s.account().isPresent()).toList();
        assertEquals(2, debits.size());
        assertEquals(TAX_FUNDING, debits.getLast().purpose());
        for (var s : debits) {
            assertEquals(JOINT, s.account().orElseThrow().owner());
            assertEquals(survivor, s.owner().orElseThrow());
            assertTrue(s.modeledTaxableAmount().isEmpty());
        }
        add(plan, ROTH_401K, deceased, "1");
        assertThrows(SpousalIraRmdUnavailable.class, () -> project(plan));
    }

    @Test
    void eachAdditionalProductActuallyFundsTaxesOnPensions() throws Exception {
        for (var type : List.of(SEP_IRA, SIMPLE_IRA, TRADITIONAL_GOVERNMENTAL_457B, ROTH_IRA,
                ROTH_401K, ROTH_403B, ROTH_GOVERNMENTAL_457B, BROKERAGE)) {
            var plan = CompatibilityFixtures.planForResults(folder, "I03null-MI-productTaxFund-" + type.name() + "-PRIMARY");
            var y = project(plan).getFirst();
            var debit = y.getIncomeSources().stream().filter(s -> s.purpose() == TAX_FUNDING).toList();
            assertEquals(1, debit.size());
            assertEquals(type, debit.getFirst().account().orElseThrow().type());
            assertEquals(PRIMARY, debit.getFirst().owner().orElseThrow());
            money(type.isSubjectToOwnerRmd() ? "684.48" : "504.80", debit.getFirst().grossAmount());
            money(type.isSubjectToOwnerRmd() ? "72684.48" : "72000", y.getAdjustedGrossIncome());
            if (type == BROKERAGE) assertTrue(debit.getFirst().modeledTaxableAmount().isEmpty());
            else money(type.isSubjectToOwnerRmd() ? "684.48" : "0", debit.getFirst().modeledTaxableAmount().orElseThrow());
        }
    }

    @Test
    void brokerageGrowthAndActualPayerBeforeAndAfterDeath() throws Exception {
        var plan = fixture(folder, "I03adv-MI-couplePrimaryDiesNoExposurePensionGrow",
                TAXABLE_FIRST, LocalDate.of(2026, 1, 1), 4);
        add(plan, BROKERAGE, PRIMARY, "200000");
        add(plan, ROTH_IRA, SPOUSE, "100000");
        var years = project(plan);
        var first = years.getFirst();
        // $36,000 minus $30,000, $4,869.60 Medicare, $380 federal and $1,530 state leaves a deficit.
        money("779.60", first.getTaxFundingWithdrawal());
        var source = first.getIncomeSources().stream().filter(s -> s.purpose() == TAX_FUNDING).findFirst().orElseThrow();
        assertEquals(BROKERAGE, source.account().orElseThrow().type());
        assertTrue(source.modeledTaxableAmount().isEmpty());
        money("12000", first.getInvestmentGrowth());
        money("36000", first.getAdjustedGrossIncome());
        var next = years.get(1);
        money("0", next.getAdjustedGrossIncome());
        var debit = next.getIncomeSources().stream().filter(s -> s.account().isPresent()).findFirst().orElseThrow();
        assertEquals(PRIMARY, debit.account().orElseThrow().owner());
        assertEquals(SPOUSE, debit.owner().orElseThrow());
        assertTrue(debit.modeledTaxableAmount().isEmpty());

        // Leave exactly $10,000 after tax. The next year's first $10,400 comes from that surplus.
        var household = plan.getHousehold();
        household.replaceExpense(household.getExpenses().getFirst(), new Expense("Reduced", new BigDecimal("19220.40")));
        var withCarry = project(plan);
        money("10000", withCarry.getFirst().getEndingRetainedNonQualifiedAssets());
        var following = withCarry.get(1);
        money("10000", following.getBeginningRetainedNonQualifiedAssets());
        money("400", following.getRetainedNonQualifiedAssetGrowth());
        money("0", following.getEndingRetainedNonQualifiedAssets());
        var accountDebit = following.getIncomeSources().stream().filter(s -> s.account().isPresent())
                .map(IncomeSourceAttribution::grossAmount).reduce(ZERO, BigDecimal::add);
        amount(following.getPortfolioWithdrawal(), accountDebit.add(new BigDecimal("10400")));
    }

    @Test
    void taxDrawRaisesMedicareAndRepricesTheAnnualNeed() throws Exception {
        var plan = fixture(folder, "I03bas-MI-singleHigh", TAX_DEFERRED_FIRST, LocalDate.of(2026, 1, 1), 1);
        add(plan, TRADITIONAL_GOVERNMENTAL_457B, PRIMARY, "200000");
        add(plan, BROKERAGE, PRIMARY, "50000");
        var y = project(plan).getFirst();
        money("90000", y.getHouseholdCashSettlement().ordinaryExpenses());
        assertTrue(y.getAnnualMedicarePremium().compareTo(new BigDecimal("2434.80")) > 0);
        amount(y.getAnnualMedicarePremium().add(new BigDecimal("90000")).add(y.getTaxFundingWithdrawal()),
                y.getModifiedAdjustedGrossIncome());
        assertTrue(y.getModifiedAdjustedGrossIncome().compareTo(new BigDecimal("109000")) > 0);
        amount(y.getAdjustedGrossIncome(), y.getModifiedAdjustedGrossIncome());
    }

    @Test
    void newlyAdmittedSingleProductsStillRequireSingleFiling() throws Exception {
        for (var type : List.of(ROLLOVER_IRA, SIMPLE_IRA, ROTH_IRA, BROKERAGE)) {
            var plan = fixture(folder, "I03null-MI-singlefileMARRIED_FILING_JOINTLY", TAXABLE_FIRST,
                    LocalDate.of(2026, 1, 1), 1);
            add(plan, type, PRIMARY, "100000");
            assertThrows(IllegalArgumentException.class, () -> project(plan));
        }
    }

    @Test
    void taxFundingAndSpendingShortagesRemainDistinct() throws Exception {
        var plan = mixed(folder, TAX_DEFERRED_FIRST);
        var accounts = plan.getAccountPortfolio().getAccounts();
        accounts.getFirst().setCurrentBalance(new BigDecimal("590.65"));
        assertEquals(BasicEstimatedTaxFundingCover.Reason.INSUFFICIENT_FUNDS,
                assertThrows(BasicEstimatedTaxFundingCover.Refusal.class, () -> project(plan)).reason());
        accounts.get(2).setCurrentBalance(ZERO);
        var failure = assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class,
                ProjectionEngine.projectIndependentEstimated(plan, rules));
        assertEquals(FundingFailure.Stage.WITHDRAWAL_ALLOCATION, failure.fundingFailure().stage());
        assertTrue(failure.completedYears().isEmpty());
    }

    private static void money(String expected, BigDecimal actual) {
        amount(new BigDecimal(expected), actual);
    }

    private static void amount(BigDecimal expected, BigDecimal actual) {
        assertEquals(0, expected.compareTo(actual), expected + " vs " + actual);
    }
}
