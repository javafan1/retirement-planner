package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.financial.Account;
import com.daviddunn.retirementplanner.domain.income.HouseholdSocialSecurityResult;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions;
import com.daviddunn.retirementplanner.domain.model.Household;
import com.daviddunn.retirementplanner.domain.model.PlanningAssumptions;
import com.daviddunn.retirementplanner.domain.roth.ProjectedRothConversionResult;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.rules.GovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.BasicEstimatedTaxFundingCover;
import com.daviddunn.retirementplanner.domain.tax.FederalTaxCalculator;
import com.daviddunn.retirementplanner.domain.tax.BasicStateTaxEstimator;
import com.daviddunn.retirementplanner.domain.tax.BoundedNiitAuthority;
import com.daviddunn.retirementplanner.domain.tax.StateLocalTaxPolicy;
import com.daviddunn.retirementplanner.domain.tax.TaxFundingCalculator;
import com.daviddunn.retirementplanner.domain.tax.TaxFundingResult;
import com.daviddunn.retirementplanner.domain.tax.TaxIncomeAttribution;
import com.daviddunn.retirementplanner.domain.tax.TaxIncomeCalculator;
import com.daviddunn.retirementplanner.domain.tax.state.TaxHouseholdContext;
import com.daviddunn.retirementplanner.domain.withdrawal.WithdrawalBreakdown;
import com.daviddunn.retirementplanner.domain.withdrawal.WithdrawalStrategy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.UnaryOperator;

import static java.math.BigDecimal.ZERO;

/** Routes ordinary annual settlement to the existing solvers. Controlled settlement remains a separate workflow. */
sealed interface AnnualStateTaxPolicy {
    Settlement settle(Inputs in);

    record Inputs(Household household, LocalDate date, PlanningAssumptions planning, FilingStatus filing,
            GovernmentRules annualRules, ProjectedPortfolio portfolio, WithdrawalBreakdown spending,
            WithdrawalStrategy withdrawalStrategy, BigDecimal conversion, BigDecimal openingRmd,
            HouseholdSocialSecurityResult socialSecurity, BigDecimal availableHouseholdCash,
            Optional<BigDecimal> pension, List<IncomeSourceAttribution> supplementalSources,
            TaxHouseholdContext taxContext, UnaryOperator<IncomeSourceAttribution> attributeWithdrawal,
            BigDecimal cashBeforeTaxFunding) {
        public Inputs {
            supplementalSources = List.copyOf(supplementalSources);
        }

        Inputs afterConversion(ProjectedRothConversionResult result) {
            if (result.getPortfolio() == portfolio && result.getAllocations().isEmpty()) return this;
            var sources = new ArrayList<>(result.getIncomeSources(date.getYear()));
            sources.addAll(supplementalSources);
            return new Inputs(household, date, planning, filing, annualRules, result.getPortfolio(),
                    spending, withdrawalStrategy, result.getTotalConversion(), openingRmd, socialSecurity,
                    availableHouseholdCash, pension, sources, taxContext, attributeWithdrawal, cashBeforeTaxFunding);
        }
    }

    record Settlement(TaxFundingResult ordinary, BasicEstimatedTaxFundingCover.Candidate estimated) { }

    static AnnualStateTaxPolicy ordinary(TaxFundingCalculator calculator) {
        return calculator.stateLocalTaxPolicy() == StateLocalTaxPolicy.DISABLED
                ? new Disabled(calculator) : new Detailed(calculator);
    }

    record Disabled(TaxFundingCalculator calculator) implements AnnualStateTaxPolicy {
        @Override
        public Settlement settle(Inputs in) {
            return settleOrdinary(calculator, in);
        }
    }

    record Detailed(TaxFundingCalculator calculator) implements AnnualStateTaxPolicy {
        @Override
        public Settlement settle(Inputs in) {
            return settleOrdinary(calculator, in);
        }
    }

    private static Settlement settleOrdinary(TaxFundingCalculator calculator, Inputs in) {
        var planning = in.planning();
        return new Settlement(calculator.calculate(in.household(), in.date(), in.portfolio(), in.spending(),
                in.withdrawalStrategy(), in.filing(), in.annualRules(), in.conversion(), ZERO,
                planning.getSocialSecurityColaRate(), planning.getDeathScenarioAssumptions(), in.openingRmd(),
                in.socialSecurity(), in.availableHouseholdCash(), in.pension(), in.supplementalSources(),
                in.taxContext(), planning.getStateTaxAssumptions(), in.attributeWithdrawal(), in.cashBeforeTaxFunding()), null);
    }

    record Estimated(BasicStateTaxEstimatorAssumptions assumptions, BasicEstimatedGovernmentRules rules,
            boolean independent, Set<Account> qualifiedRoth, BoundedNiitAuthority brokerage,
            FederalTaxCalculator federal)
            implements AnnualStateTaxPolicy {
        Estimated(BasicStateTaxEstimatorAssumptions assumptions, BasicEstimatedGovernmentRules rules,
                boolean independent, List<Account> admittedAccounts, FederalTaxCalculator federal) {
            this(assumptions, rules, independent, admittedAccounts.stream()
                            .filter(a -> a.getType() == AccountType.ROTH_IRA || a.getType().isRothEmployerPlan())
                            .collect(java.util.stream.Collectors.toUnmodifiableSet()),
                    new BoundedNiitAuthority(admittedAccounts), federal);
        }

        public Estimated {
            Objects.requireNonNull(assumptions);
            Objects.requireNonNull(rules);
            qualifiedRoth = Set.copyOf(qualifiedRoth);
            Objects.requireNonNull(brokerage);
        }

        @Override
        public Settlement settle(Inputs in) {
            var planning = in.planning();
            int year = in.date().getYear();
            var income = new TaxIncomeCalculator().calculate(in.household(), in.date(),
                    in.spending().getTaxDeferredWithdrawal(), in.openingRmd(), in.conversion(), ZERO,
                    planning.getSocialSecurityColaRate(), planning.getDeathScenarioAssumptions(),
                    in.socialSecurity(), in.pension());
            var sources = new ArrayList<>(in.spending().getIncomeSources());
            sources.addAll(in.supplementalSources());
            income = TaxIncomeAttribution.attach(income, sources, year);
            var context = new BasicStateTaxEstimator.AnnualContext(planning.getProjectionStartDate().getYear(),
                    year, planning.getEconomicAssumptions().getGeneralInflationRate());
            var request = new BasicEstimatedTaxFundingCover.Request(
                    in.portfolio(), in.availableHouseholdCash(),
                    planning.getWithdrawalAssumptions().getWithdrawalStrategyType(), income, in.filing(),
                    in.annualRules(), assumptions, planning.getStateTaxAssumptions().jurisdiction(), context, qualifiedRoth);
            var result = independent
                    ? BasicEstimatedTaxFundingCover.solveIndependent(request, brokerage, in.socialSecurity(),
                            in.withdrawalStrategy(), in.attributeWithdrawal(), federal)
                    : BasicEstimatedTaxFundingCover.solve(request, brokerage);
            return new Settlement(null, result.finalCandidate());
        }
    }
}
