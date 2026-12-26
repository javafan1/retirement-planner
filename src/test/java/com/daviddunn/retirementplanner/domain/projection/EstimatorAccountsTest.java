package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.financial.Account;
import com.daviddunn.retirementplanner.domain.financial.AccountFactory;
import com.daviddunn.retirementplanner.domain.financial.Expense;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.income.SocialSecurityBenefitSelection;
import com.daviddunn.retirementplanner.domain.income.SocialSecurityIncome;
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
            var ss = y.getSocialSecurityResult();
            var receipts = y.getIncomeSources().stream()
                    .filter(s -> s.kind() == IncomeSourceAttribution.Kind.SOCIAL_SECURITY).toList();
            assertEquals(receipts.size(), receipts.stream().map(IncomeSourceAttribution::owner).distinct().count());
            for (var source : receipts) {
                var owner = source.owner().orElseThrow();
                assertTrue(owner == PRIMARY || owner == SPOUSE);
                amount(owner == PRIMARY ? ss.primarySelectedBenefit() : ss.spouseSelectedBenefit(), source.grossAmount());
                assertTrue(source.modeledTaxableAmount().isEmpty());
            }
            amount(ss.householdBenefit(), receipts.stream().map(IncomeSourceAttribution::grossAmount)
                    .reduce(ZERO, BigDecimal::add));
            var estimate = y.basicEstimatedStateTax().orElseThrow().estimate();
            amount(y.getTaxableSocialSecurity(), estimate.federalIncome().socialSecurity());
            amount(y.getTaxableSocialSecurity().multiply(estimate.assumptions().socialSecurityInclusion())
                    .movePointLeft(2), estimate.includedSocialSecurity());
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

    public static RetirementPlan benefits(Path folder, String profile, String spending, String inclusion) throws IOException {
        boolean single = profile.equals("single");
        var start = LocalDate.of(2028, 1, 1);
        var plan = fixture(folder, single ? "I03bas-MI-singleZero"
                : "I03adv-MI-couple" + profile + "DiesLateNoExposureZero", TAXABLE_FIRST, start, single ? 1 : 3);
        var household = plan.getHousehold();
        household.addExpense(new Expense("Spending", new BigDecimal(spending)));
        boolean spouseDies = profile.equals("Spouse");
        add(plan, TRADITIONAL_IRA, single || spouseDies ? PRIMARY : SPOUSE, "500000");
        var claim = com.daviddunn.retirementplanner.domain.income.SocialSecurityRetirementDateCalculator
                .calculateRetirementClaimDate(household.getPrimaryPerson().getBirthDate(), 67);
        household.getPrimaryPerson().addIncomeSource(new SocialSecurityIncome("Primary", PRIMARY,
                claim, null, new BigDecimal(spouseDies ? "400" : "1500"), 67, ZERO));
        if (!single) {
            household.getSpouse().addIncomeSource(new SocialSecurityIncome("Spouse", SPOUSE,
                    claim, null, new BigDecimal(spouseDies ? "1500" : "400"), 67, ZERO));
        }
        var review = plan.getBasicStateTaxEstimatorAssumptions();
        plan.setBasicStateTaxEstimatorAssumptions(new BasicStateTaxEstimatorAssumptions(1, review.jurisdiction(),
                review.planningRate(), new BigDecimal(inclusion), review.pensionAnnuityInclusion(),
                review.pretaxDistributionInclusion(), review.rothConversionInclusion(), ZERO, false, review.review()));
        return plan;
    }

    @Test
    void fundingCrossesFirstThresholdEvenWhenStateExcludesBenefits() throws Exception {
        var plan = benefits(folder, "single", "31565.20", "0");
        assertThrows(BasicEstimatedTaxFundingCover.Refusal.class, () -> ProjectionEngine.projectBasicEstimated(plan, rules));
        var y = project(plan).getFirst();
        money("18000", y.getGuaranteedIncome());
        money("16000", y.getPortfolioWithdrawal().subtract(y.getTaxFundingWithdrawal()));
        amount(y.getTaxFundingWithdrawal().multiply(new BigDecimal("0.5")), y.getTaxableSocialSecurity());
        assertTrue(y.getTaxableSocialSecurity().signum() > 0);
    }

    @ParameterizedTest
    @ValueSource(strings = {"Primary", "Spouse"})
    void spousalExcessThenSurvivorUsesJointThroughDeathAndSingleAfter(String death) throws Exception {
        var years = project(benefits(folder, death, "44000", "50"));
        var both = years.getFirst().getSocialSecurityResult();
        money("27000", both.householdBenefit());
        money("4200", death.equals("Primary") ? both.spouseSpousalExcessBenefit() : both.primarySpousalExcessBenefit());
        for (var y : years.subList(1, 3)) {
            var ss = y.getSocialSecurityResult();
            money("18000", ss.householdBenefit());
            assertEquals(SocialSecurityBenefitSelection.SURVIVOR,
                    death.equals("Primary") ? ss.spouseSelection() : ss.primarySelection());
        }
        assertEquals(2, years.getFirst().getMedicarePremiumCalculation().coveredMedicareParticipants());
        assertEquals(1, years.get(1).getMedicarePremiumCalculation().coveredMedicareParticipants());
        assertEquals(com.daviddunn.retirementplanner.domain.rules.FilingStatus.MARRIED_FILING_JOINTLY,
                years.get(1).getIrmaaBracket().getFilingStatus());
        assertEquals(com.daviddunn.retirementplanner.domain.rules.FilingStatus.SINGLE,
                years.get(2).getIrmaaBracket().getFilingStatus());
        // Death year retains the joint $32,200 deduction and $32,000 combined-income threshold.
        money("3446.15", years.get(1).getTaxableSocialSecurity());
        money("33338.45", years.get(1).getAdjustedGrossIncome());
        money("113.845", years.get(1).getFederalIncomeTax());
        money("3202.03945", years.get(2).getFederalIncomeTax());
        money("11552.85375", years.get(2).getTaxableSocialSecurity());
        assertTrue(years.get(2).getTaxableSocialSecurity().compareTo(years.get(1).getTaxableSocialSecurity()) > 0);
    }

    @Test
    void fundedBenefitCapAndMedicareRepricingUseTheSameAnnualCash() throws Exception {
        var plan = benefits(folder, "single", "94000", "100");
        var year = project(plan).getFirst();
        money("15300", year.getTaxableSocialSecurity());
        var beforeFunding = year.getAdjustedGrossIncome().subtract(year.getTaxFundingWithdrawal());
        assertTrue(beforeFunding.compareTo(new BigDecimal("109000")) < 0);
        assertTrue(year.getModifiedAdjustedGrossIncome().compareTo(new BigDecimal("109000")) > 0);
        assertTrue(year.getAnnualMedicarePremium().compareTo(new BigDecimal("2434.80")) > 0);
        amount(year.getAnnualMedicarePremium().add(new BigDecimal("76000")).add(year.getTaxFundingWithdrawal())
                .add(year.getTaxableSocialSecurity()), year.getModifiedAdjustedGrossIncome());
        var ira = plan.getAccountPortfolio().getAccounts().getFirst();
        ira.setCurrentBalance(year.getPortfolioWithdrawal());
        amount(year.getTaxFundingWithdrawal(), project(plan).getFirst().getTaxFundingWithdrawal());
        ira.setCurrentBalance(year.getPortfolioWithdrawal().subtract(new BigDecimal("0.01")));
        assertEquals(BasicEstimatedTaxFundingCover.Reason.INSUFFICIENT_FUNDS,
                assertThrows(BasicEstimatedTaxFundingCover.Refusal.class, () -> project(plan)).reason());
        ira.setCurrentBalance(ZERO);
        var failure = assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class,
                ProjectionEngine.projectIndependentEstimated(plan, rules));
        assertEquals(FundingFailure.Stage.WITHDRAWAL_ALLOCATION, failure.fundingFailure().stage());
    }

    @ParameterizedTest
    @EnumSource(WithdrawalStrategyType.class)
    void selectedBenefitsCoexistWithAllOriginalProductsAndRmds(WithdrawalStrategyType order) throws Exception {
        for (var household : List.of("single", "couple")) {
            var plan = fixture(folder, "I03null-MI-" + household + "SS", order, LocalDate.of(2035, 1, 1), 2);
            plan.getHousehold().addExpense(new Expense("Additional spending", new BigDecimal("40000")));
            for (var type : AccountType.values()) {
                if (type == INHERITED_ROTH_IRA || type == INHERITED_TRADITIONAL_IRA) continue;
                var owner = !plan.getHousehold().hasSpouse() ? PRIMARY : !type.requiresIndividualOwnership()
                        ? JOINT : type == SEP_IRA || type == ROTH_403B ? SPOUSE : PRIMARY;
                add(plan, type, owner, type.isSubjectToOwnerRmd() ? "30000" : "3000");
            }
            var years = project(plan);
            var later = years.getLast();
            assertEquals(18, later.getEndingAccountSnapshots().size());
            assertTrue(later.getRmdDistributedInProjection().signum() > 0);
            assertTrue(later.getTaxFundingWithdrawal().signum() > 0);
            assertTrue(later.getTaxableSocialSecurity().signum() > 0);
            assertTrue(years.stream().flatMap(y -> y.getIncomeSources().stream())
                    .filter(s -> s.account().map(a -> a.type() == BROKERAGE).orElse(false))
                    .allMatch(s -> s.modeledTaxableAmount().isEmpty()));
        }
    }

    @Test
    void untaxedBenefitsBecomeRetainedCashOnceAndFundLaterSpending() throws Exception {
        var plan = benefits(folder, "single", "0", "100");
        var p = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(p.getEconomicAssumptions(), p.getTaxAssumptions(),
                p.getWithdrawalAssumptions(), p.getDeathScenarioAssumptions(), 2, p.getProjectionStartDate(),
                p.getStateTaxAssumptions()));
        plan.getHousehold().addExpense(new Expense("Later need", new BigDecimal("30000"),
                com.daviddunn.retirementplanner.domain.financial.GrowthCategory.GENERAL, LocalDate.of(2029, 1, 1),
                null, com.daviddunn.retirementplanner.domain.financial.ExpenseType.RECURRING));
        var years = project(plan);
        var first = years.getFirst();
        money("0", first.getTaxableSocialSecurity());
        money("1130.40", years.getLast().getEndingRetainedNonQualifiedAssets());
        money("500000", years.getLast().getEndingBalance(plan.getAccountPortfolio().getAccounts().getFirst()));
        money("0", first.getTaxFundingWithdrawal());
        money("15565.20", first.getEndingRetainedNonQualifiedAssets());
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, mode = EnumSource.Mode.EXCLUDE,
            names = {"INHERITED_TRADITIONAL_IRA", "INHERITED_ROTH_IRA"})
    void eachOriginalProductPaysSpendingAndTaxAlongsideBenefits(AccountType type) throws Exception {
        var plan = benefits(folder, "single", "54000", "50");
        var portfolio = plan.getAccountPortfolio();
        portfolio.removeAccount(portfolio.getAccounts().getFirst());
        add(plan, type, PRIMARY, "100000");
        plan.getHousehold().getPrimaryPerson().addIncomeSource(new com.daviddunn.retirementplanner.domain.income.Pension(
                "Pension", PRIMARY, LocalDate.of(2026, 1, 1), null, new BigDecimal("3000"), ZERO, ZERO));
        var y = project(plan).getFirst();
        money("54000", y.getGuaranteedIncome());
        var payments = y.getIncomeSources().stream().filter(s -> s.account().isPresent()).toList();
        assertEquals(2, payments.size());
        money("2434.80", payments.getFirst().grossAmount());
        assertEquals(TAX_FUNDING, payments.getLast().purpose());
        amount(y.getTaxFundingWithdrawal(), payments.getLast().grossAmount());
        for (var payment : payments) {
            assertEquals(type, payment.account().orElseThrow().type());
            if (type == BROKERAGE) assertTrue(payment.modeledTaxableAmount().isEmpty());
            else amount(type.isSubjectToOwnerRmd() ? payment.grossAmount() : ZERO,
                    payment.modeledTaxableAmount().orElseThrow());
        }
        money(type.isSubjectToOwnerRmd() ? "15300" : "13850", y.getTaxableSocialSecurity());
    }

    @ParameterizedTest
    @ValueSource(strings = {"Primary", "Spouse"})
    void survivorPensionAndSelectedBenefitReachTheSameRecipient(String death) throws Exception {
        var plan = benefits(folder, death, "60000", "50");
        var primaryDies = death.equals("Primary");
        var decedent = primaryDies ? plan.getHousehold().getPrimaryPerson() : plan.getHousehold().getSpouse();
        decedent.addIncomeSource(new com.daviddunn.retirementplanner.domain.income.Pension("Pension",
                primaryDies ? PRIMARY : SPOUSE, LocalDate.of(2026, 1, 1), null,
                new BigDecimal("3000"), ZERO, new BigDecimal("1500")));
        var years = project(plan);
        money("63000", years.getFirst().getGuaranteedIncome());
        for (var year : years.subList(1, 3)) {
            money("36000", year.getGuaranteedIncome());
            var pension = year.getIncomeSources().stream()
                    .filter(s -> s.kind() == IncomeSourceAttribution.Kind.PENSION).findFirst().orElseThrow();
            money("18000", pension.grossAmount());
            assertEquals(primaryDies ? SPOUSE : PRIMARY, pension.owner().orElseThrow());
        }
    }

    private static void money(String expected, BigDecimal actual) {
        amount(new BigDecimal(expected), actual);
    }

    private static void amount(BigDecimal expected, BigDecimal actual) {
        assertEquals(0, expected.compareTo(actual), expected + " vs " + actual);
    }
}
