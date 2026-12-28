package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.financial.Account;
import com.daviddunn.retirementplanner.domain.income.HouseholdSocialSecurityResult;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.model.TaxTreatment;
import com.daviddunn.retirementplanner.domain.model.WithdrawalStrategyType;
import com.daviddunn.retirementplanner.domain.projection.ProjectedPortfolio;
import com.daviddunn.retirementplanner.domain.projection.ProjectedWithdrawalAllocation;
import com.daviddunn.retirementplanner.domain.projection.ProjectedWithdrawalAllocator;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.rules.GovernmentRules;
import com.daviddunn.retirementplanner.domain.withdrawal.WithdrawalStrategy;
import com.daviddunn.retirementplanner.domain.withdrawal.WithdrawalStrategyFactory;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.UnaryOperator;

/** Bounded estimator pricing. The caller owns account eligibility and household settlement. */
public final class BasicEstimatedTaxFundingCover {
    // Legacy and explicit OFF callers retain the original pricing.
    private static final FederalTaxCalculator FEDERAL = new FederalTaxCalculator(NiitCalculationMode.OFF, null);
    private static final int MAX_ITERATIONS = 100;
    private static final BigDecimal CENT = new BigDecimal("0.01");

    private BasicEstimatedTaxFundingCover() {
    }

    /**
     * The portfolio contains only independently authorized funding balances, after other obligations,
     * and excludes household cash already available for tax. Roth accounts require federal qualification
     * upstream. Income is the typed federal evidence before the additional tax-funding debit.
     */
    public record Request(ProjectedPortfolio eligiblePortfolio, BigDecimal householdCash,
            WithdrawalStrategyType strategy, TaxIncome income, FilingStatus filingStatus, GovernmentRules rules,
            BasicStateTaxEstimatorAssumptions assumptions, StateTaxJurisdiction residence,
            BasicStateTaxEstimator.AnnualContext context, Set<Account> qualifiedRothAccounts) {
        public Request {
            qualifiedRothAccounts = Set.copyOf(qualifiedRothAccounts);
        }
    }

    public record Candidate(ProjectedWithdrawalAllocation allocation, TaxIncome income,
            FederalTaxCalculation federal, BasicEstimatedStateTaxSettlement state, BigDecimal fundingAvailable) {
        public BigDecimal debit() {
            return allocation.getWithdrawalBreakdown().getTotalWithdrawal();
        }

        public BigDecimal liability() {
            return federal.getFederalIncomeTax().add(state.estimate().estimatedTax());
        }

        public BigDecimal paymentRequired() {
            return liability().setScale(2, RoundingMode.CEILING);
        }

        public boolean covers() {
            return fundingAvailable.compareTo(paymentRequired()) >= 0;
        }
    }

    public record Result(Candidate finalCandidate, Optional<Candidate> lowerCent) {
        /** Return this amount to household settlement when the ledger carries exact accrued liabilities. */
        public BigDecimal excessOverLiability() {
            return finalCandidate.fundingAvailable().subtract(finalCandidate.liability());
        }
    }

    public enum Reason { UNSUPPORTED_INPUT, INSUFFICIENT_FUNDS, ALLOCATION_MISMATCH, SEARCH_LIMIT }

    public static final class Refusal extends IllegalArgumentException {
        private final Reason reason;

        private Refusal(Reason reason, String message) {
            super(message);
            this.reason = reason;
        }

        public Reason reason() {
            return reason;
        }
    }

    public static Result solve(Request request) {
        return solve(request, new BoundedNiitAuthority(java.util.List.of()));
    }

    /** Only the original Brokerage identities are used here. Federal pricing remains explicitly NIIT OFF. */
    public static Result solve(Request request, BoundedNiitAuthority brokerage) {
        return solve(request, brokerage, Optional.empty());
    }

    /** T03 fixes gross benefits for the year. Each candidate prices its own taxable portion. */
    public static Result solveIndependent(Request request, BoundedNiitAuthority brokerage,
            HouseholdSocialSecurityResult selected) {
        return solve(request, brokerage, Optional.of(selected));
    }

    private static Result solve(Request request, BoundedNiitAuthority brokerage,
            Optional<HouseholdSocialSecurityResult> selected) {
        return solve(request, brokerage, selected, WithdrawalStrategyFactory.create(request.strategy()), null, FEDERAL);
    }

    /** Carry the annual survivor restrictions and attribution through every trial, including the cent proof. */
    public static Result solveIndependent(Request request, BoundedNiitAuthority brokerage,
            HouseholdSocialSecurityResult selected, WithdrawalStrategy strategy,
            UnaryOperator<IncomeSourceAttribution> attribute) {
        return solveIndependent(request, brokerage, selected, strategy, attribute, FEDERAL);
    }

    public static Result solveIndependent(Request request, BoundedNiitAuthority brokerage,
            HouseholdSocialSecurityResult selected, WithdrawalStrategy strategy,
            UnaryOperator<IncomeSourceAttribution> attribute, FederalTaxCalculator federal) {
        return solve(request, brokerage, Optional.of(selected), strategy, attribute, Objects.requireNonNull(federal));
    }

    private static Result solve(Request request, BoundedNiitAuthority brokerage,
            Optional<HouseholdSocialSecurityResult> selected, WithdrawalStrategy strategy,
            UnaryOperator<IncomeSourceAttribution> attribute, FederalTaxCalculator federal) {
        validate(request, Objects.requireNonNull(brokerage), selected);
        var portfolio = request.eligiblePortfolio();
        var capacity = attribute == null ? portfolio.getTotalBalance()
                : strategy.orderAccounts(portfolio).stream().map(position -> position.getBalance())
                        .reduce(portfolio.getRetainedNonQualifiedAssets(), BigDecimal::add);
        var debit = BigDecimal.ZERO.setScale(2);
        for (int iteration = 0; iteration < MAX_ITERATIONS; iteration++) {
            var candidate = price(request, strategy, attribute, federal, debit);
            if (candidate.covers()) {
                // Independently allocate and reprice the final and adjacent debits.
                var last = price(request, strategy, attribute, federal, debit);
                var lower = debit.signum() == 0 ? Optional.<Candidate>empty()
                        : Optional.of(price(request, strategy, attribute, federal, debit.subtract(CENT)));
                if (!last.covers() || lower.filter(Candidate::covers).isPresent()) {
                    throw new Refusal(Reason.ALLOCATION_MISMATCH,
                            "Final Basic funding coverage or minimum debit could not be verified.");
                }
                return new Result(last, lower);
            }

            // Each source draws min(balance, max(0, debit - preceding balances)).
            // For fixed gross benefits, taxable Social Security is nondecreasing in pretax withdrawals
            // through both thresholds and the cap. Nonnegative state inclusions preserve this ordering.
            // Every cent below this next bound still fails against the current payment requirement.
            debit = candidate.paymentRequired().subtract(request.householdCash()).setScale(2, RoundingMode.CEILING);
            if (debit.compareTo(capacity) > 0) {
                throw new Refusal(Reason.INSUFFICIENT_FUNDS, "Eligible funds cannot cover Basic federal and state taxes.");
            }
        }
        throw new Refusal(Reason.SEARCH_LIMIT, "A covering Basic tax-funding debit could not be proven within 100 trials.");
    }

    private static Candidate price(Request request, WithdrawalStrategy strategy,
            UnaryOperator<IncomeSourceAttribution> attribute, FederalTaxCalculator calculator, BigDecimal debit) {
        var portfolio = request.eligiblePortfolio();
        var allocation = new ProjectedWithdrawalAllocator().allocateTaxFundingWithdrawal(portfolio, debit, strategy);
        var breakdown = allocation.getWithdrawalBreakdown();
        if (attribute != null) {
            breakdown = breakdown.withIncomeSources(breakdown.getIncomeSources().stream().map(attribute).toList());
            allocation = new ProjectedWithdrawalAllocation(allocation.getPortfolio(), breakdown);
        }
        if (breakdown.getTotalWithdrawal().compareTo(debit) != 0
                || portfolio.getTotalBalance().subtract(allocation.getPortfolio().getTotalBalance()).compareTo(debit) != 0) {
            throw new Refusal(Reason.ALLOCATION_MISMATCH, "Basic tax funding differs from the executed account debits.");
        }
        var base = request.income();
        var sources = new ArrayList<>(base.getIncomeSources());
        breakdown.getIncomeSources().forEach(source -> sources.add(source.inYear(request.context().taxYear())));
        var income = new TaxIncome(base.getPensionIncome(), base.getSocialSecurityIncome(),
                base.getTaxDeferredWithdrawals().add(breakdown.getTaxDeferredWithdrawal()), base.getRothConversion(),
                base.getTaxableInterestIncome(), sources).withConditionalOrdinaryIncome(base.getConditionalOrdinaryIncome());
        var federal = calculator.calculate(income, request.filingStatus(), request.rules());
        var state = BasicEstimatedStateTaxSettlement.price(request.assumptions(), request.residence(), income, federal,
                request.context());
        return new Candidate(allocation, income, federal, state, request.householdCash().add(debit));
    }

    private static void validate(Request request, BoundedNiitAuthority brokerage,
            Optional<HouseholdSocialSecurityResult> selected) {
        Objects.requireNonNull(request);
        var grossBenefits = selected.map(HouseholdSocialSecurityResult::householdBenefit).orElse(BigDecimal.ZERO);
        var sources = request.income().getIncomeSources();
        // Only legacy pricing infers NIIT from an annuity. T03 has explicit OFF and no mode receipts.
        boolean conflictingPolicy = selected.isPresent()
                ? sources.stream().anyMatch(source -> source.calculationMode().isPresent())
                : FinancialCalculationPolicy.modelsNiit(sources);
        if (request.rules().getTaxYear() != request.context().taxYear()
                || request.income().getSocialSecurityIncome().compareTo(grossBenefits) != 0
                || conflictingPolicy
                || sources.stream()
                        .anyMatch(source -> source.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING
                                || source.niit().isPresent())) {
            throw new Refusal(Reason.UNSUPPORTED_INPUT,
                    selected.isPresent()
                            ? "Estimator funding requires matching annual rules, selected benefits and pre-funding income without policy or tax receipts."
                            : "Basic funding requires matching annual rules and income before tax funding, with Social Security and NIIT outside this proof.");
        }
        // Spending can exhaust an account before pricing. Check original identity even at zero balance.
        for (var source : request.income().getIncomeSources()) {
            if (brokerage.isBrokerageWithdrawal(source)
                    && source.account().filter(brokerage::includesBrokerage).isEmpty()) {
                throw new Refusal(Reason.UNSUPPORTED_INPUT, "Brokerage spending requires an admitted original account.");
            }
        }
        requireNonnegativeBalance(request.householdCash());
        requireNonnegativeBalance(request.eligiblePortfolio().getRetainedNonQualifiedAssets());
        Set<Account> accounts = Collections.newSetFromMap(new IdentityHashMap<>());
        for (var row : request.eligiblePortfolio().getAccountBalances()) {
            requireNonnegativeBalance(row.getBalance());
            var account = row.getAccount();
            var treatment = account.getType().getTaxTreatment();
            if (!accounts.add(account)
                    || row.getBalance().signum() > 0 && (treatment == TaxTreatment.TAXABLE
                            && !brokerage.includesBrokerage(IncomeSourceAttribution.AccountReference.capture(account))
                    || treatment == TaxTreatment.ROTH && !request.qualifiedRothAccounts().contains(account))) {
                throw new Refusal(Reason.UNSUPPORTED_INPUT,
                        "Basic funding requires distinguishable accounts, classified cash or pretax funds, and qualified Roth funds.");
            }
        }
    }

    private static void requireNonnegativeBalance(BigDecimal balance) {
        BasicStateTaxEstimator.validateDecimal(balance);
        if (balance.signum() < 0) {
            throw new Refusal(Reason.UNSUPPORTED_INPUT, "Basic funding requires nonnegative balances.");
        }
    }
}
