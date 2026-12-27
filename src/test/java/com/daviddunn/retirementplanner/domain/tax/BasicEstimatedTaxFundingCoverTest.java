package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.benefit.BenefitEvaluationContext;
import com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.PersonReference;
import com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitEvaluator;
import com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityEvaluatorTest;
import com.daviddunn.retirementplanner.domain.financial.*;
import com.daviddunn.retirementplanner.domain.income.HouseholdSocialSecurityResult;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Purpose;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.EffectiveHouseholdDeathView;
import com.daviddunn.retirementplanner.domain.projection.HouseholdCashSettlement;
import com.daviddunn.retirementplanner.domain.projection.ProjectedAccountBalance;
import com.daviddunn.retirementplanner.domain.projection.ProjectedPortfolio;
import com.daviddunn.retirementplanner.domain.projection.ProjectedWithdrawalAllocation;
import com.daviddunn.retirementplanner.domain.projection.ProjectedWithdrawalAllocator;
import com.daviddunn.retirementplanner.domain.rules.*;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.withdrawal.WithdrawalStrategyFactory;
import com.daviddunn.retirementplanner.persistence.GovernmentRulesRepository;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.Set;

import static com.daviddunn.retirementplanner.domain.model.AccountOwnership.PRIMARY;
import static com.daviddunn.retirementplanner.domain.model.WithdrawalStrategyType.TAX_DEFERRED_FIRST;
import static com.daviddunn.retirementplanner.domain.model.WithdrawalStrategyType.TAXABLE_FIRST;
import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

class BasicEstimatedTaxFundingCoverTest {
    private static GovernmentRules rules;
    private static final int YEAR = 2026;

    @BeforeAll
    static void loadRules() throws Exception {
        rules = new GovernmentRulesRepository().load("/rules/government-rules-2026.json");
    }

    @Test
    void exactFederalAndRoundedStateLiabilitiesRequireTheNextCoveringCent() {
        var ira = ira("100000");
        var request = request(rules, "40000", "0", "4", "0", TAX_DEFERRED_FIRST, Set.of(), ira);
        var result = BasicEstimatedTaxFundingCover.solve(request);
        var last = covered(result, "5023.81", "1800.95");
        money("45023.81", last.federal().getAdjustedGrossIncome());
        money("28923.81", last.federal().getTaxableIncome());
        money("3222.8572", last.federal().getFederalIncomeTax());
        money("5023.8072", last.liability());
        money("5023.81", last.paymentRequired());
        money("0.0028", result.excessOverLiability());
        var ledger = HouseholdCashSettlement.settleMinimumSufficient(
                ZERO, ZERO, n("40000"), last.debit(), n("40000"), ZERO, last.liability());
        money("0.0028", ledger.retainedFromTaxFundingSurplus());
        money("100000", last.allocation().getPortfolio().getBalance(ira).add(ledger.ordinaryExpenses())
                .add(ledger.incomeTaxes()).add(ledger.retainedHouseholdSurplus()));
        money("54976.19", last.allocation().getPortfolio().getBalance(ira));
        var lower = result.lowerCent().orElseThrow();
        assertTrue(last.federal().niit().isEmpty());
        assertTrue(lower.federal().niit().isEmpty());
        money("5023.80", lower.debit());
        money("5023.8060", lower.liability());
        money("100000", ira.getCurrentBalance());
        money("60000", request.eligiblePortfolio().getBalance(ira));
        var repeated = BasicEstimatedTaxFundingCover.solve(request).finalCandidate();
        assertEquals(last.state(), repeated.state());
        assertEquals(last.income().getIncomeSources(), repeated.income().getIncomeSources());
    }

    @Test
    void isolatedStateOnlyFixedPointUsesSyntheticFederalDeduction() {
        var result = BasicEstimatedTaxFundingCover.solve(request(synthetic("100000", "0.1"),
                "40000", "0", "4", "0", TAX_DEFERRED_FIRST, Set.of(), ira("100000")));
        var last = covered(result, "1666.67", "1666.67");
        money("41666.67", last.income().getTaxDeferredWithdrawals());
        money("0", last.federal().getFederalIncomeTax());
        money("1666.66", result.lowerCent().orElseThrow().debit());
    }

    @ParameterizedTest
    @ValueSource(strings = {"checking", "savings", "taxable other", "qualified Roth"})
    void cashAndQualifiedRothDoNotIncreaseIncome(String type) {
        var ira = ira("40000");
        Account liquid = switch (type) {
            case "checking" -> new CheckingAccount(type, PRIMARY, n("10000"));
            case "savings" -> new SavingsAccount(type, PRIMARY, n("10000"));
            case "taxable other" -> new TaxableOtherAccount(type, PRIMARY, n("10000"));
            default -> new RothIRA(type, PRIMARY, n("10000"));
        };
        var last = covered(BasicEstimatedTaxFundingCover.solve(request(rules, "40000", "0", "4", "0",
                TAX_DEFERRED_FIRST, liquid instanceof RothIRA ? Set.of(liquid) : Set.of(), ira, liquid)), "4220", "1600");
        money("40000", last.income().getTaxDeferredWithdrawals());
        money("2620", last.federal().getFederalIncomeTax());
        money("0", last.allocation().getPortfolio().getBalance(ira));
        money("5780", last.allocation().getPortfolio().getBalance(liquid));
    }

    @ParameterizedTest
    @ValueSource(strings = {"checking", "savings", "taxable other"})
    void cashFirstFundingExhaustsCashBeforeTaxableIra(String type) {
        var ira = ira("100000");
        Account cash = switch (type) {
            case "checking" -> new CheckingAccount(type, PRIMARY, n("1000"));
            case "savings" -> new SavingsAccount(type, PRIMARY, n("1000"));
            default -> new TaxableOtherAccount(type, PRIMARY, n("1000"));
        };
        // The base obligation is 4,220. The residual after 1,000 cash feeds back at 12% federal
        // plus 4% state, before state cents. 3,833.33 pretax => 3,079.9996 + 1,753.33.
        var last = covered(BasicEstimatedTaxFundingCover.solve(request(rules, "40000", "0", "4", "0",
                TAXABLE_FIRST, Set.of(), ira, cash)), "4833.33", "1753.33");
        money("43833.33", last.income().getTaxDeferredWithdrawals());
        money("0", last.allocation().getPortfolio().getBalance(cash));
        money("56166.67", last.allocation().getPortfolio().getBalance(ira));
    }

    @Test
    void pretaxExhaustionContinuesInOrderAcrossIrasThenQualifiedRoth() {
        var ira = ira("41000");
        var second = new TraditionalIRA("Second IRA", PRIMARY, n("1000"));
        var roth = new RothIRA("Roth", PRIMARY, n("10000"));
        var last = covered(BasicEstimatedTaxFundingCover.solve(request(rules, "40000", "0", "4", "0",
                TAX_DEFERRED_FIRST, Set.of(roth), ira, second, roth)), "4540", "1680");
        money("2860", last.federal().getFederalIncomeTax());
        money("42000", last.income().getTaxDeferredWithdrawals());
        money("0", last.allocation().getPortfolio().getBalance(ira));
        money("0", last.allocation().getPortfolio().getBalance(second));
        money("7460", last.allocation().getPortfolio().getBalance(roth));
    }

    @Test
    void previouslyAvailableHouseholdCashReducesTheAdditionalDebitOnlyOnce() {
        var ira = ira("100000");
        var result = BasicEstimatedTaxFundingCover.solve(request(rules, "40000", "1000", "4", "0",
                TAX_DEFERRED_FIRST, Set.of(), ira));
        var last = covered(result, "3833.33", "1753.33");
        money("4833.33", last.fundingAvailable());
        money("4833.3296", last.liability());
        money("56166.67", last.allocation().getPortfolio().getBalance(ira));
        money("0.0004", result.excessOverLiability());
    }

    @ParameterizedTest
    @CsvSource({"16099.99,0", "16100,0", "16100.01,0.001", "28499.99,1239.999",
            "28500,1240", "28500.01,1240.0012"})
    void repricesOnBothSidesOfFederalDeductionAndBracketEdges(String income, String federal) {
        var result = BasicEstimatedTaxFundingCover.solve(request(rules, income, "5000", "0", "0",
                TAXABLE_FIRST, Set.of(), ira("100000")));
        money("0", result.finalCandidate().debit());
        money(federal, result.finalCandidate().federal().getFederalIncomeTax());
        assertTrue(result.lowerCent().isEmpty());
    }

    @ParameterizedTest
    @CsvSource({"40000,0", "39999.88,0", "39999.875,0.01"})
    void stateDeductionAndHalfCentBoundary(String deduction, String expected) {
        var last = BasicEstimatedTaxFundingCover.solve(request(rules, "40000", "5000", "4", deduction,
                TAXABLE_FIRST, Set.of(), ira("100000"))).finalCandidate();
        money(expected, last.state().estimate().estimatedTax());
    }

    @Test
    void brokerageExhaustionRetainsUnknownGainAndProvesTheAdjacentRothDebit() {
        var brokerage = new BrokerageAccount("Proceeds", PRIMARY, n("2000.001"));
        var roth = new RothIRA("Qualified", PRIMARY, n("3000"));
        var request = request(rules, "40000", "0", "4", "0", TAX_DEFERRED_FIRST, Set.of(roth),
                ira("40000"), brokerage, roth);
        var result = BasicEstimatedTaxFundingCover.solve(request, new BoundedNiitAuthority(List.of(brokerage)));
        var last = covered(result, "4220", "1600");
        money("40000", last.federal().getAdjustedGrossIncome());
        money("2620", last.federal().getFederalIncomeTax());
        money("4219.99", result.lowerCent().orElseThrow().debit());
        money("4220", result.lowerCent().orElseThrow().liability());
        var receipts = last.income().getIncomeSources().stream().filter(s -> s.purpose() == Purpose.TAX_FUNDING).toList();
        assertEquals(2, receipts.size());
        money("2000.001", receipts.getFirst().grossAmount());
        assertTrue(receipts.getFirst().modeledTaxableAmount().isEmpty());
        money("2219.999", receipts.getLast().grossAmount());
        money("0", receipts.getLast().modeledTaxableAmount().orElseThrow());
        var impostor = new BrokerageAccount("Proceeds", PRIMARY, n("2000.001"));
        assertThrows(BasicEstimatedTaxFundingCover.Refusal.class,
                () -> BasicEstimatedTaxFundingCover.solve(request, new BoundedNiitAuthority(List.of(impostor))));
    }

    @Test
    void refusesExhaustedFundsUnclassifiedSourcesAndIneligibleRoth() {
        refusal(BasicEstimatedTaxFundingCover.Reason.INSUFFICIENT_FUNDS, request(rules, "40000", "0",
                "4", "0", TAX_DEFERRED_FIRST, Set.of(), ira("40000")));
        refusal(BasicEstimatedTaxFundingCover.Reason.UNSUPPORTED_INPUT, request(rules, "40000", "0",
                "4", "0", TAX_DEFERRED_FIRST, Set.of(), ira("40000"), new RothIRA("No qualification", PRIMARY, n("10000"))));
        refusal(BasicEstimatedTaxFundingCover.Reason.UNSUPPORTED_INPUT, request(rules, "40000", "0",
                "4", "0", TAX_DEFERRED_FIRST, Set.of(), ira("40000"), new BrokerageAccount("Unknown basis", PRIMARY, n("10000"))));
        refusal(BasicEstimatedTaxFundingCover.Reason.INSUFFICIENT_FUNDS, request(rules, "40000", "0",
                "4", "0", TAX_DEFERRED_FIRST, Set.of(), ira("40000.001")));
        refusal(BasicEstimatedTaxFundingCover.Reason.SEARCH_LIMIT, request(synthetic("0", "1"), "1", "0",
                "0", "0", TAX_DEFERRED_FIRST, Set.of(), ira("200")));
    }

    @Test
    void exactResidualCarriesAcrossYearsAndChangesTaxableSpendingOnce() {
        var ira = ira("100000");
        var firstRequest = request(rules, "40000", "0", "4", "0", TAX_DEFERRED_FIRST, Set.of(), ira);
        var first = covered(BasicEstimatedTaxFundingCover.solve(firstRequest), "5023.81", "1800.95");
        var next = closeYear(first, "40000");
        money("0.0028", next.getRetainedNonQualifiedAssets());
        money("54976.19", next.getBalance(ira));

        // Pin the same bracket and deduction values in the synthetic second calendar year.
        var nextRules = new GovernmentRules("fixed oracle", YEAR + 1, rules.getEffectiveDate().plusYears(1),
                rules.getFederalTaxRules(), rules.getMichiganTaxRules(), rules.getIrmaaRules(),
                rules.getSocialSecurityTaxRules(), rules.getRmdRules());
        var spending = new ProjectedWithdrawalAllocator().allocateAdditionalWithdrawal(next, n("40000"),
                WithdrawalStrategyFactory.create(TAX_DEFERRED_FIRST));
        money("0.0028", spending.getWithdrawalBreakdown().getCashWithdrawal());
        money("39999.9972", spending.getWithdrawalBreakdown().getTaxDeferredWithdrawal());
        money("14976.1928", spending.getPortfolio().getBalance(ira));
        money("0", spending.getPortfolio().getRetainedNonQualifiedAssets());
        var request = followOn(firstRequest, spending.getPortfolio(), income(spending, YEAR + 1), nextRules);
        var result = BasicEstimatedTaxFundingCover.solve(request);
        // AGI 45023.8072; federal 1240 + 0.12*(AGI - 28500); state 4% rounded to cents.
        var second = covered(result, "5023.81", "1800.95");
        money("45023.8072", second.federal().getAdjustedGrossIncome());
        money("3222.856864", second.federal().getFederalIncomeTax());
        money("5023.806864", second.liability());
        money("5023.805664", result.lowerCent().orElseThrow().liability());
        money("5023.81", second.allocation().getWithdrawalBreakdown().getTaxDeferredWithdrawal());
        var closing = closeYear(second, "40000");
        money("9952.3828", closing.getBalance(ira));
        money("0.003136", closing.getRetainedNonQualifiedAssets());
        money("100000", closing.getTotalBalance().add(first.liability()).add(second.liability()).add(n("80000")));
        assertEquals(second.state(), BasicEstimatedTaxFundingCover.solve(request).finalCandidate().state());
        money("0.0028", next.getRetainedNonQualifiedAssets());

        var noSpending = BasicEstimatedTaxFundingCover.solve(followOn(firstRequest, next,
                new TaxIncome(ZERO, ZERO, ZERO, ZERO, ZERO), nextRules)).finalCandidate();
        money("0", noSpending.debit());
        money("0.0028", noSpending.allocation().getPortfolio().getRetainedNonQualifiedAssets());
    }

    @Test
    void retainedFractionIsAllocatedOnceBeforePretaxFunding() {
        var base = request(rules, "40000", "0", "4", "0", TAX_DEFERRED_FIRST, Set.of(), ira("100000"));
        var withCarry = base.eligiblePortfolio().withAdditionalRetainedNonQualifiedAssets(n("0.0028"));
        var last = covered(BasicEstimatedTaxFundingCover.solve(followOn(base, withCarry, base.income(), rules)),
                "5023.81", "1800.95");
        money("0.0028", last.allocation().getWithdrawalBreakdown().getCashWithdrawal());
        money("5023.8072", last.allocation().getWithdrawalBreakdown().getTaxDeferredWithdrawal());
        money("45023.8072", last.state().estimate().federalIncome().pretaxDistributions());
        money("0", last.allocation().getPortfolio().getRetainedNonQualifiedAssets());
    }

    @ParameterizedTest
    @ValueSource(strings = {"checking", "savings", "taxable other"})
    void fractionalCashIsExhaustedBeforePretax(String type) {
        Account cash = switch (type) {
            case "checking" -> new CheckingAccount(type, PRIMARY, n("1000.0028"));
            case "savings" -> new SavingsAccount(type, PRIMARY, n("1000.0028"));
            default -> new TaxableOtherAccount(type, PRIMARY, n("1000.0028"));
        };
        var ira = ira("100000");
        var last = covered(BasicEstimatedTaxFundingCover.solve(request(rules, "40000", "0", "4", "0",
                TAXABLE_FIRST, Set.of(), ira, cash)), "4833.33", "1753.33");
        money("1000.0028", last.allocation().getWithdrawalBreakdown().getCashWithdrawal());
        money("3833.3272", last.allocation().getWithdrawalBreakdown().getTaxDeferredWithdrawal());
        money("3079.999264", last.federal().getFederalIncomeTax());
        money("56166.6728", last.allocation().getPortfolio().getBalance(ira));
        money("0", last.allocation().getPortfolio().getBalance(cash));
    }

    @Test
    void fractionalIraDebitsExhaustTwoAccountsBeforeQualifiedRoth() {
        var first = ira("41000.0028");
        var second = new TraditionalIRA("Second IRA", PRIMARY, n("1000.001"));
        var roth = new RothIRA("Roth", PRIMARY, n("10000.001"));
        var last = covered(BasicEstimatedTaxFundingCover.solve(request(rules, "40000", "0", "4", "0",
                TAX_DEFERRED_FIRST, Set.of(roth), first, second, roth)), "4540.01", "1680");
        money("2000.0038", last.allocation().getWithdrawalBreakdown().getTaxDeferredWithdrawal());
        money("2540.0062", last.allocation().getWithdrawalBreakdown().getRothWithdrawal());
        money("42000.0038", last.federal().getAdjustedGrossIncome());
        money("2860.000456", last.federal().getFederalIncomeTax());
        money("0", last.allocation().getPortfolio().getBalance(first));
        money("0", last.allocation().getPortfolio().getBalance(second));
        money("7459.9948", last.allocation().getPortfolio().getBalance(roth));
    }

    @ParameterizedTest
    @CsvSource({"0.009,0.009,0.001,0", "0.010,0.010,0,0", "0.011,0.010,0,0.001"})
    void oneCentFundingUsesExactSourceCapacity(String cash, String used, String pretax, String unused) {
        // State taxable base starts at 0.125, the exact half-cent threshold at 4%.
        var base = request(synthetic("100000", "0"), "100", "0", "4", "99.875",
                TAXABLE_FIRST, Set.of(), ira("200"));
        var portfolio = base.eligiblePortfolio().withAdditionalRetainedNonQualifiedAssets(n(cash));
        var result = BasicEstimatedTaxFundingCover.solve(followOn(base, portfolio, base.income(), base.rules()));
        var last = covered(result, "0.01", "0.01");
        money(used, last.allocation().getWithdrawalBreakdown().getCashWithdrawal());
        money(pretax, last.allocation().getWithdrawalBreakdown().getTaxDeferredWithdrawal());
        money(unused, last.allocation().getPortfolio().getRetainedNonQualifiedAssets());
    }

    @Test
    void fractionalExistingCashLeavesACentDebitAndExactExcessAtZeroStateRate() {
        var result = BasicEstimatedTaxFundingCover.solve(request(rules, "40000", "2619.999",
                "0", "0", TAX_DEFERRED_FIRST, Set.of(), ira("100000")));
        var last = covered(result, "0.02", "0");
        money("2620.0024", last.liability());
        money("2620.01", last.paymentRequired());
        money("0.0166", result.excessOverLiability());
    }

    @Test
    void rejectsUnsupportedDecimalPrecision() {
        var request = request(rules, "0", "1E-5000", "0", "0", TAX_DEFERRED_FIRST, Set.of(), ira("100"));
        assertEquals(BasicStateTaxEvaluationException.Reason.PRECISION_LIMIT,
                assertThrows(BasicStateTaxEvaluationException.class,
                        () -> BasicEstimatedTaxFundingCover.solve(request)).reason());
    }

    @Test
    void adjacentCentIsRepricedAcrossTheStateRoundingJump() {
        var result = BasicEstimatedTaxFundingCover.solve(request(synthetic("0", "0.00005"),
                "100", "0", "4", "99.885", TAX_DEFERRED_FIRST, Set.of(), ira("200")));
        var last = covered(result, "0.02", "0.01");
        var lower = result.lowerCent().orElseThrow();
        money("0.01", lower.debit());
        money("0.01", lower.state().estimate().estimatedTax());
        money("0.0150005", lower.liability());
        money("0.015001", last.liability());
    }

    private static ProjectedPortfolio closeYear(BasicEstimatedTaxFundingCover.Candidate candidate, String spending) {
        var ledger = HouseholdCashSettlement.settleMinimumSufficient(
                ZERO, ZERO, n(spending), candidate.debit(), n(spending), ZERO, candidate.liability());
        return candidate.allocation().getPortfolio().withAdditionalRetainedNonQualifiedAssets(ledger.retainedHouseholdSurplus());
    }

    private static BasicEstimatedTaxFundingCover.Request followOn(BasicEstimatedTaxFundingCover.Request base,
            ProjectedPortfolio portfolio, TaxIncome income, GovernmentRules government) {
        return new BasicEstimatedTaxFundingCover.Request(portfolio, base.householdCash(), base.strategy(),
                income, base.filingStatus(), government, base.assumptions(), base.residence(),
                new BasicStateTaxEstimator.AnnualContext(YEAR, government.getTaxYear(), ZERO), base.qualifiedRothAccounts());
    }

    private static TaxIncome income(ProjectedWithdrawalAllocation allocation, int year) {
        var withdrawals = allocation.getWithdrawalBreakdown();
        return new TaxIncome(ZERO, ZERO, withdrawals.getTaxDeferredWithdrawal(), ZERO, ZERO,
                withdrawals.getIncomeSources().stream().map(row -> row.inYear(year)).toList());
    }

    @Test
    void executedOpeningRmdAndConversionAreClassifiedOnceWithAdditionalFunding() {
        var ira = ira("100000");
        var roth = new RothIRA("Conversion destination", PRIMARY, ZERO);
        var base = request(rules, "0", "0", "4", "0", TAX_DEFERRED_FIRST, Set.of(), ira, roth);
        var opening = IncomeSourceAttribution.aggregate(Kind.OPENING_RMD, Purpose.CASH_FLOW,
                "Recognized before projection", n("5000"), Optional.of(n("5000"))).inYear(YEAR);
        var conversion = IncomeSourceAttribution.aggregate(Kind.ROTH_CONVERSION, Purpose.CONVERSION,
                "Executed fixed conversion", n("35000"), Optional.of(n("35000"))).inYear(YEAR);
        var income = new TaxIncome(ZERO, ZERO, n("5000"), n("35000"), ZERO, List.of(opening, conversion));
        var postReceipts = base.eligiblePortfolio().withWithdrawal(ira, n("40000")).withBalance(roth, n("35000"));
        var result = BasicEstimatedTaxFundingCover.solve(new BasicEstimatedTaxFundingCover.Request(postReceipts,
                base.householdCash(), base.strategy(), income, base.filingStatus(), rules, base.assumptions(),
                base.residence(), base.context(), Set.of(roth)));
        var last = covered(result, "5023.81", "1800.95");
        var taxIncome = last.state().estimate().federalIncome();
        money("10023.81", taxIncome.pretaxDistributions());
        money("35000", taxIncome.rothConversions());
        money("45023.81", taxIncome.federalAgi());
        money("54976.19", last.allocation().getPortfolio().getBalance(ira));
        money("35000", last.allocation().getPortfolio().getBalance(roth));
        last.state().validateAnnual(YEAR, last.federal(), last.income().getIncomeSources(), n("5000"), ZERO, n("35000"));
    }

    private static BasicEstimatedTaxFundingCover.Request request(GovernmentRules government, String spending,
            String householdCash, String rate, String deduction, WithdrawalStrategyType taxPriority,
            Set<Account> qualified, Account... accounts) {
        var portfolio = new ProjectedPortfolio(Arrays.stream(accounts)
                .map(account -> new ProjectedAccountBalance(account, account.getCurrentBalance())).toList());
        var ordinary = new ProjectedWithdrawalAllocator().allocateAdditionalWithdrawal(portfolio, n(spending),
                WithdrawalStrategyFactory.create(TAX_DEFERRED_FIRST));
        var income = income(ordinary, YEAR);
        var assumptions = new BasicStateTaxEstimatorAssumptions(1, StateTaxJurisdiction.CA, n(rate), ZERO, ZERO,
                n("100"), n("100"), n(deduction), false, BasicStateTaxEstimatorAssumptions.Review.ACCEPTED);
        return new BasicEstimatedTaxFundingCover.Request(ordinary.getPortfolio(), n(householdCash), taxPriority,
                income, FilingStatus.SINGLE, government, assumptions, StateTaxJurisdiction.CA,
                new BasicStateTaxEstimator.AnnualContext(YEAR, YEAR, ZERO), qualified);
    }

    private static GovernmentRules synthetic(String deduction, String rate) {
        return new GovernmentRules("synthetic", YEAR, rules.getEffectiveDate(), List.of(
                new FederalTaxRules(FilingStatus.SINGLE, n(deduction), List.of(new FederalTaxBracket(ZERO, null, n(rate))))),
                rules.getMichiganTaxRules(), rules.getIrmaaRules(), rules.getSocialSecurityTaxRules(), rules.getRmdRules());
    }

    @ParameterizedTest
    @CsvSource({"10000,100,0", "16000,0,1", "24999,50,2", "37000,100,3"})
    void fundingRepricesBothSidesOfEachSocialSecurityTier(String spending, String inclusion, int tier) {
        var request = withBenefits(spending, inclusion, ira("100000"));
        var result = BasicEstimatedTaxFundingCover.solveIndependent(request,
                new BoundedNiitAuthority(List.of()), HouseholdSocialSecurityResult.primaryOnly(n("18000")));
        var last = result.finalCandidate();
        var lower = result.lowerCent().orElseThrow();
        assertTrue(last.covers());
        assertFalse(lower.covers());
        money("0.01", last.debit().subtract(lower.debit()));
        for (var trial : List.of(last, lower)) {
            var taxable = trial.federal().getTaxableSocialSecurity();
            switch (tier) {
                case 0 -> money("0", taxable);
                case 1 -> money(trial.debit().multiply(n("0.50")).toPlainString(), taxable);
                case 2 -> money(n("4500").add(trial.debit().subtract(n("1")).multiply(n("0.85"))).toPlainString(), taxable);
                case 3 -> money("15300", taxable);
                default -> fail();
            }
            money(taxable.multiply(n(inclusion)).movePointLeft(2).toPlainString(),
                    trial.state().estimate().includedSocialSecurity());
            money(n(spending).add(trial.debit()).add(taxable).toPlainString(), trial.federal().getAdjustedGrossIncome());
        }
        if (tier == 1) covered(result, "777.78", "671.11");
    }

    @Test
    void annuitySplitIsFixedWhileBothAdjacentDebitsRepriceSocialSecurity() {
        var date = java.time.LocalDate.of(YEAR, 1, 1);
        var quote = NonqualifiedAnnuityEvaluatorTest.annuity(PersonReference.PRIMARY, date, date,
                "1000", "500", "60000");
        var household = new Household(new Person("Synthetic", "Owner", date.minusYears(70)), null);
        var deaths = EffectiveHouseholdDeathView.resolve(household,
                new DeathScenarioAssumptions(DeathScenario.BOTH_SURVIVE, null), Optional.empty());
        var payment = new ConditionalBenefitEvaluator().evaluate(List.of(quote),
                BenefitEvaluationContext.capture(household, deaths, date, YEAR)).receipts().getFirst();
        var source = IncomeSourceAttribution.conditional(payment);
        var base = withBenefits("10000", "0", ira("100000"));
        var assumptions = new BasicStateTaxEstimatorAssumptions(1, base.residence(), n("4"), ZERO,
                n("100"), n("100"), n("100"), ZERO, false, BasicStateTaxEstimatorAssumptions.Review.ACCEPTED);
        var income = TaxIncomeAttribution.attach(base.income(), List.of(source), YEAR);
        var request = new BasicEstimatedTaxFundingCover.Request(base.eligiblePortfolio(), ZERO, base.strategy(),
                income, base.filingStatus(), rules, assumptions, base.residence(), base.context(), Set.of());
        var authority = new BoundedNiitAuthority(List.of());
        var selected = HouseholdSocialSecurityResult.primaryOnly(n("18000"));
        var result = BasicEstimatedTaxFundingCover.solveIndependent(request, authority, selected);
        var last = covered(result, "777.78", "671.11");
        var lower = result.lowerCent().orElseThrow();
        money("388.89", last.federal().getTaxableSocialSecurity());
        money("388.885", lower.federal().getTaxableSocialSecurity());
        for (var trial : List.of(last, lower)) {
            money("6000", trial.income().getConditionalOrdinaryIncome());
            money("6000", trial.state().estimate().includedPensionAnnuity());
            money("0", trial.state().estimate().includedOther());
            money("0", trial.state().estimate().includedSocialSecurity());
            assertTrue(trial.federal().niit().isEmpty());
            assertEquals(List.of(payment), trial.income().getIncomeSources().stream()
                    .flatMap(s -> s.conditionalBenefit().stream()).toList());
        }
        var duplicate = TaxIncomeAttribution.attach(base.income(), List.of(source, source), YEAR);
        assertEquals(BasicStateTaxEvaluationException.Reason.DUPLICATE_RECEIPT,
                assertThrows(BasicStateTaxEvaluationException.class, () -> BasicEstimatedTaxFundingCover.solveIndependent(
                        followOn(request, request.eligiblePortfolio(), duplicate, rules), authority, selected)).reason());
        var legacy = request(rules, "0", "0", "4", "0", TAXABLE_FIRST, Set.of(), ira("100000"));
        refusal(BasicEstimatedTaxFundingCover.Reason.UNSUPPORTED_INPUT, followOn(legacy, legacy.eligiblePortfolio(),
                TaxIncomeAttribution.attach(legacy.income(), List.of(source), YEAR), rules));
    }

    @Test
    void lastCentExhaustsIraAndUsesBrokerageWithoutAddingGainsToTaxableBenefits() {
        var brokerage = new BrokerageAccount("Brokerage", PRIMARY, n("0.005"));
        var request = withBenefits("16000", "0", ira("16777.775"), brokerage);
        var authority = new BoundedNiitAuthority(List.of(brokerage));
        var selected = HouseholdSocialSecurityResult.primaryOnly(n("18000"));
        var result = BasicEstimatedTaxFundingCover.solveIndependent(request, authority, selected);
        var last = covered(result, "777.78", "671.11");
        money("388.8875", last.federal().getTaxableSocialSecurity());
        money("388.885", result.lowerCent().orElseThrow().federal().getTaxableSocialSecurity());
        var source = last.income().getIncomeSources().getLast();
        assertEquals(AccountType.BROKERAGE, source.account().orElseThrow().type());
        money("0.005", source.grossAmount());
        assertTrue(source.modeledTaxableAmount().isEmpty());
        assertThrows(BasicEstimatedTaxFundingCover.Refusal.class, () ->
                BasicEstimatedTaxFundingCover.solveIndependent(request, authority, HouseholdSocialSecurityResult.zero()));
    }

    private static BasicEstimatedTaxFundingCover.Request withBenefits(String spending, String inclusion, Account... accounts) {
        var base = request(rules, spending, "0", "4", "0", TAX_DEFERRED_FIRST, Set.of(), accounts);
        var sources = new java.util.ArrayList<>(base.income().getIncomeSources());
        sources.add(new IncomeSourceAttribution(Kind.SOCIAL_SECURITY, Purpose.INCOME, Optional.of(PRIMARY),
                Optional.empty(), Optional.empty(), "Social Security", n("18000"), Optional.empty(),
                java.util.OptionalInt.of(YEAR), Optional.empty()));
        var income = new TaxIncome(ZERO, n("18000"), n(spending), ZERO, ZERO, sources);
        var assumptions = new BasicStateTaxEstimatorAssumptions(1, base.residence(), n("4"), n(inclusion),
                ZERO, n("100"), n("100"), ZERO, false, BasicStateTaxEstimatorAssumptions.Review.ACCEPTED);
        return new BasicEstimatedTaxFundingCover.Request(base.eligiblePortfolio(), ZERO, base.strategy(), income,
                base.filingStatus(), rules, assumptions, base.residence(), base.context(), Set.of());
    }

    private static TraditionalIRA ira(String balance) {
        return new TraditionalIRA("IRA", PRIMARY, n(balance));
    }

    private static BasicEstimatedTaxFundingCover.Candidate covered(BasicEstimatedTaxFundingCover.Result result,
            String debit, String stateTax) {
        var candidate = result.finalCandidate();
        money(debit, candidate.debit());
        assertDoesNotThrow(() -> candidate.debit().setScale(2, java.math.RoundingMode.UNNECESSARY));
        money(stateTax, candidate.state().estimate().estimatedTax());
        assertTrue(candidate.covers());
        assertFalse(result.lowerCent().orElseThrow().covers());
        money(debit, result.lowerCent().orElseThrow().debit().add(n("0.01")));
        return candidate;
    }

    private static void refusal(BasicEstimatedTaxFundingCover.Reason reason, BasicEstimatedTaxFundingCover.Request request) {
        assertEquals(reason, assertThrows(BasicEstimatedTaxFundingCover.Refusal.class,
                () -> BasicEstimatedTaxFundingCover.solve(request)).reason());
    }

    private static BigDecimal n(String value) {
        return new BigDecimal(value);
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, n(expected).compareTo(actual), () -> "Expected " + expected + " but was " + actual);
    }
}
