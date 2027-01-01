package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.income.HouseholdPensionIncomeCalculator.PensionIncomeResult;

import com.daviddunn.retirementplanner.domain.tax.state.StateTaxUnavailableException;

import java.util.Optional;
import java.util.List;
import java.util.ArrayList;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.income.HouseholdSocialSecurityResult;
import com.daviddunn.retirementplanner.domain.model.Household;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.DeathScenarioAssumptions;
import com.daviddunn.retirementplanner.domain.projection.ProjectedPortfolio;
import com.daviddunn.retirementplanner.domain.projection.ProjectedWithdrawalAllocator;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.rules.GovernmentRules;

import com.daviddunn.retirementplanner.domain.tax.state.ProductionStateTaxResult;
import com.daviddunn.retirementplanner.domain.tax.state.ProductionStateTaxService;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxCalculationRequest;
import com.daviddunn.retirementplanner.domain.tax.state.TaxHouseholdContext;
import com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions;
import com.daviddunn.retirementplanner.domain.tax.state.michigan.MichiganTaxContext;
import com.daviddunn.retirementplanner.domain.withdrawal.WithdrawalBreakdown;
import com.daviddunn.retirementplanner.domain.withdrawal.WithdrawalStrategy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

public final class TaxFundingCalculator {

    private static final BigDecimal TOLERANCE =
            new BigDecimal("0.01");

    private static final int MAX_ITERATIONS =
            100;

    private final TaxIncomeCalculator
            taxIncomeCalculator;

    private final FederalTaxCalculator
            federalTaxCalculator;

    private final ProductionStateTaxService
            stateTaxService;

    private final ProjectedWithdrawalAllocator
            withdrawalAllocator;

    public TaxFundingCalculator() {
        this(new ProductionStateTaxService());
    }

    public TaxFundingCalculator(ProductionStateTaxService stateTaxService) {
        this(stateTaxService, false, StateLocalTaxPolicy.ENABLED, new NiitPricing(null, null, null, true));
    }

    // Only unbound legacy calculators infer policy from standalone annual inputs.
    // Legacy provenance still controls receipts after the pricing choice is bound.
    private record NiitPricing(NiitCalculationMode mode, FrozenNiitRules rules,
            BoundedNiitAuthority bounded, boolean legacy) { }

    private final boolean canonicalTrialReceipts;
    private final StateLocalTaxPolicy stateLocalTaxPolicy;
    private final NiitPricing niit;

    public TaxFundingCalculator forProjection(RetirementPlan plan) {
        Objects.requireNonNull(plan, "Retirement plan is required.");
        if (!niit.legacy()) return this;
        var mode = FinancialCalculationPolicy.modelsNiit(plan) ? NiitCalculationMode.ON : NiitCalculationMode.OFF;
        return new TaxFundingCalculator(stateTaxService, canonicalTrialReceipts, stateLocalTaxPolicy,
                new NiitPricing(mode, niit.rules(), null, true));
    }

    /** The controlled funding path shares the run's immutable federal calculator. */
    public FederalTaxCalculator federalPricing() {
        return federalTaxCalculator;
    }

    public boolean modelsNiit() {
        if (niit.mode() == null) throw new IllegalStateException("Bind legacy pricing to a projection first.");
        return niit.mode() == NiitCalculationMode.ON;
    }

    public boolean usesBoundedNiit() {
        return niit.bounded() != null;
    }

    public TaxFundingCalculator forBoundedFederalNiit(FrozenNiitRules rules, BoundedNiitAuthority authority) {
        return withoutStateLocalTax().withBoundedNiit(rules, authority);
    }

    public TaxFundingCalculator withBoundedNiit(FrozenNiitRules rules, BoundedNiitAuthority authority) {
        return new TaxFundingCalculator(stateTaxService, true, stateLocalTaxPolicy,
                new NiitPricing(NiitCalculationMode.ON, Objects.requireNonNull(rules),
                        Objects.requireNonNull(authority), false));
    }

    public Optional<NiitCalculationMode> explicitNiitMode() {
        return niit.legacy() ? Optional.empty() : Optional.of(niit.mode());
    }

    public TaxFundingCalculator withNiitMode(NiitCalculationMode mode) {
        Objects.requireNonNull(mode);
        if (mode == NiitCalculationMode.OFF && niit.rules() != null) {
            throw new IllegalArgumentException("NIIT off cannot bind NIIT rules.");
        }
        return new TaxFundingCalculator(stateTaxService, canonicalTrialReceipts, stateLocalTaxPolicy,
                new NiitPricing(mode, niit.rules(), niit.bounded(), false));
    }

    public TaxFundingCalculator withFrozenLegacyNiitRules(FrozenNiitRules rules) {
        if (!niit.legacy()) throw new IllegalArgumentException("Legacy rules require legacy pricing.");
        return new TaxFundingCalculator(stateTaxService, canonicalTrialReceipts, stateLocalTaxPolicy,
                new NiitPricing(niit.mode(), Objects.requireNonNull(rules), null, true));
    }

    public TaxFundingCalculator withFrozenNiitRules(FrozenNiitRules rules) {
        return new TaxFundingCalculator(stateTaxService, canonicalTrialReceipts, stateLocalTaxPolicy,
                new NiitPricing(NiitCalculationMode.ON, Objects.requireNonNull(rules), niit.bounded(), false));
    }

    public StateLocalTaxPolicy stateLocalTaxPolicy() {
        return stateLocalTaxPolicy;
    }

    public TaxFundingCalculator withCanonicalTrialReceipts() {
        return new TaxFundingCalculator(stateTaxService, true, stateLocalTaxPolicy, niit);
    }

    public TaxFundingCalculator withoutStateLocalTax() {
        return new TaxFundingCalculator(stateTaxService, true, StateLocalTaxPolicy.DISABLED, niit);
    }

    private TaxFundingCalculator(ProductionStateTaxService stateTaxService, boolean canonicalTrialReceipts,
            StateLocalTaxPolicy stateLocalTaxPolicy, NiitPricing niit) {
        this(stateTaxService, canonicalTrialReceipts, stateLocalTaxPolicy, niit, null);
    }

    public TaxFundingCalculator withAnnualPensions(IndependentPlanTaxPolicy policy, PensionIncomeResult pensions) {
        if (!PensionNiitPolicy.applies(policy)
                || policy.detailedRequested() != (stateLocalTaxPolicy == StateLocalTaxPolicy.ENABLED)
                || explicitNiitMode().orElse(null) != NiitCalculationMode.ON) {
            throw new IllegalArgumentException("Pension exclusion requires matching independent NIIT pricing.");
        }
        return new TaxFundingCalculator(stateTaxService, canonicalTrialReceipts,
                stateLocalTaxPolicy, niit, Objects.requireNonNull(pensions));
    }

    private TaxFundingCalculator(ProductionStateTaxService stateTaxService, boolean canonicalTrialReceipts,
            StateLocalTaxPolicy stateLocalTaxPolicy, NiitPricing niit, PensionIncomeResult pensions) {
        this.niit = niit;
        this.canonicalTrialReceipts = canonicalTrialReceipts;
        this.stateLocalTaxPolicy = stateLocalTaxPolicy;

        this.taxIncomeCalculator =
                new TaxIncomeCalculator();

        this.federalTaxCalculator =
                new FederalTaxCalculator(niit.mode(), niit.rules(), niit.bounded(), pensions);

        this.stateTaxService =
                Objects.requireNonNull(stateTaxService);

        this.withdrawalAllocator =
                new ProjectedWithdrawalAllocator();
    }

    public TaxFundingResult calculate(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal rothConversion,
            BigDecimal taxableInterestIncome) {

        return calculate(
                household,
                projectionDate,
                portfolio,
                existingWithdrawals,
                withdrawalStrategy,
                filingStatus,
                projectedGovernmentRules,
                rothConversion,
                taxableInterestIncome,
                null);
    }

    public TaxFundingResult calculate(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal rothConversion,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate) {

        return calculate(
                household, projectionDate, portfolio, existingWithdrawals,
                withdrawalStrategy, filingStatus, projectedGovernmentRules,
                rothConversion, taxableInterestIncome,
                socialSecurityColaRate, null);
    }

    public TaxFundingResult calculate(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal rothConversion,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate,
            DeathScenarioAssumptions deathAssumptions) {

        return calculate(
                household,
                projectionDate,
                portfolio,
                existingWithdrawals,
                withdrawalStrategy,
                filingStatus,
                projectedGovernmentRules,
                rothConversion,
                taxableInterestIncome,
                socialSecurityColaRate,
                deathAssumptions,
                BigDecimal.ZERO);
    }

    /**
     * The opening-year RMD amount has already left the account before the
     * projection starts. It is taxable annual income, but not a projected
     * withdrawal or cash-flow receipt.
     */
    public TaxFundingResult calculate(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal rothConversion,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate,
            DeathScenarioAssumptions deathAssumptions,
            BigDecimal openingTaxDeferredDistribution) {

        return calculate(
                household,
                projectionDate,
                portfolio,
                existingWithdrawals,
                withdrawalStrategy,
                filingStatus,
                projectedGovernmentRules,
                rothConversion,
                taxableInterestIncome,
                socialSecurityColaRate,
                deathAssumptions,
                openingTaxDeferredDistribution,
                null);
    }

    public TaxFundingResult calculate(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal rothConversion,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate,
            DeathScenarioAssumptions deathAssumptions,
            BigDecimal openingTaxDeferredDistribution,
            HouseholdSocialSecurityResult socialSecurityResult) {

        return calculate(
                household,
                projectionDate,
                portfolio,
                existingWithdrawals,
                withdrawalStrategy,
                filingStatus,
                projectedGovernmentRules,
                rothConversion,
                taxableInterestIncome,
                socialSecurityColaRate,
                deathAssumptions,
                openingTaxDeferredDistribution,
                socialSecurityResult,
                BigDecimal.ZERO);
    }

    public TaxFundingResult calculate(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal rothConversion,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate,
            DeathScenarioAssumptions deathAssumptions,
            BigDecimal openingTaxDeferredDistribution,
            HouseholdSocialSecurityResult socialSecurityResult,
            BigDecimal availableHouseholdCash) {
        return calculate(
                household,
                projectionDate,
                portfolio,
                existingWithdrawals,
                withdrawalStrategy,
                filingStatus,
                projectedGovernmentRules,
                rothConversion,
                taxableInterestIncome,
                socialSecurityColaRate,
                deathAssumptions,
                openingTaxDeferredDistribution,
                socialSecurityResult,
                availableHouseholdCash,
                Optional.empty());
    }

    public TaxFundingResult calculate(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal rothConversion,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate,
            DeathScenarioAssumptions deathAssumptions,
            BigDecimal openingTaxDeferredDistribution,
            HouseholdSocialSecurityResult socialSecurityResult,
            BigDecimal availableHouseholdCash,
            Optional<BigDecimal> authoritativePensionIncome) {
        return calculate(
                household,
                projectionDate,
                portfolio,
                existingWithdrawals,
                withdrawalStrategy,
                filingStatus,
                projectedGovernmentRules,
                rothConversion,
                taxableInterestIncome,
                socialSecurityColaRate,
                deathAssumptions,
                openingTaxDeferredDistribution,
                socialSecurityResult,
                availableHouseholdCash,
                authoritativePensionIncome,
                List.of());
    }

    public TaxFundingResult calculate(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal rothConversion,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate,
            DeathScenarioAssumptions deathAssumptions,
            BigDecimal openingTaxDeferredDistribution,
            HouseholdSocialSecurityResult socialSecurityResult,
            BigDecimal availableHouseholdCash,
            Optional<BigDecimal> authoritativePensionIncome,
            List<IncomeSourceAttribution> supplementalSources) {
        MichiganTaxContext context = MichiganTaxContext.capture(household, projectionDate, deathAssumptions);
        if (authoritativePensionIncome.isPresent()) {
            context = context.withPensionIncome(Optional.empty());
        }
        return calculate(household, projectionDate, portfolio, existingWithdrawals,
                withdrawalStrategy, filingStatus, projectedGovernmentRules, rothConversion,
                taxableInterestIncome, socialSecurityColaRate, deathAssumptions,
                openingTaxDeferredDistribution, socialSecurityResult, availableHouseholdCash,
                authoritativePensionIncome, supplementalSources, context);
    }

    public TaxFundingResult calculate(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal rothConversion,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate,
            DeathScenarioAssumptions deathAssumptions,
            BigDecimal openingTaxDeferredDistribution,
            HouseholdSocialSecurityResult socialSecurityResult,
            BigDecimal availableHouseholdCash,
            Optional<BigDecimal> authoritativePensionIncome,
            List<IncomeSourceAttribution> supplementalSources,
            MichiganTaxContext michiganContext) {
        var context = new TaxHouseholdContext(michiganContext.distributionDate(), michiganContext.birthDates(),
                michiganContext.householdOwners(), michiganContext.activeOwners(), michiganContext.pensionIncome());
        return calculate(household, projectionDate, portfolio, existingWithdrawals, withdrawalStrategy,
                filingStatus, projectedGovernmentRules, rothConversion, taxableInterestIncome,
                socialSecurityColaRate, deathAssumptions, openingTaxDeferredDistribution,
                socialSecurityResult, availableHouseholdCash, authoritativePensionIncome,
                supplementalSources, context, StateTaxAssumptions.michigan());
    }

    public TaxFundingResult calculate(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal rothConversion,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate,
            DeathScenarioAssumptions deathAssumptions,
            BigDecimal openingTaxDeferredDistribution,
            HouseholdSocialSecurityResult socialSecurityResult,
            BigDecimal availableHouseholdCash,
            Optional<BigDecimal> authoritativePensionIncome,
            List<IncomeSourceAttribution> supplementalSources,
            TaxHouseholdContext taxContext,
            StateTaxAssumptions stateTaxAssumptions) {
        return calculate(household, projectionDate, portfolio, existingWithdrawals, withdrawalStrategy, filingStatus,
                projectedGovernmentRules, rothConversion, taxableInterestIncome, socialSecurityColaRate, deathAssumptions,
                openingTaxDeferredDistribution, socialSecurityResult, availableHouseholdCash, authoritativePensionIncome,
                supplementalSources, taxContext, stateTaxAssumptions, null, null);
    }

    public TaxFundingResult calculate(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal rothConversion,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate,
            DeathScenarioAssumptions deathAssumptions,
            BigDecimal openingTaxDeferredDistribution,
            HouseholdSocialSecurityResult socialSecurityResult,
            BigDecimal availableHouseholdCash,
            Optional<BigDecimal> authoritativePensionIncome,
            List<IncomeSourceAttribution> supplementalSources,
            TaxHouseholdContext taxContext,
            StateTaxAssumptions stateTaxAssumptions,
            java.util.function.UnaryOperator<IncomeSourceAttribution> attributeWithdrawal) {
        return calculate(household, projectionDate, portfolio, existingWithdrawals, withdrawalStrategy, filingStatus,
                projectedGovernmentRules, rothConversion, taxableInterestIncome, socialSecurityColaRate, deathAssumptions,
                openingTaxDeferredDistribution, socialSecurityResult, availableHouseholdCash, authoritativePensionIncome,
                supplementalSources, taxContext, stateTaxAssumptions, attributeWithdrawal, null);
    }

    public TaxFundingResult calculate(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal rothConversion,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate,
            DeathScenarioAssumptions deathAssumptions,
            BigDecimal openingTaxDeferredDistribution,
            HouseholdSocialSecurityResult socialSecurityResult,
            BigDecimal availableHouseholdCash,
            Optional<BigDecimal> authoritativePensionIncome,
            List<IncomeSourceAttribution> supplementalSources,
            TaxHouseholdContext taxContext,
            StateTaxAssumptions stateTaxAssumptions,
            java.util.function.UnaryOperator<IncomeSourceAttribution> attributeWithdrawal,
            BigDecimal cashBeforeTaxFunding) {
        Objects.requireNonNull(taxContext, "Tax household context is required.");
        Objects.requireNonNull(stateTaxAssumptions);
        supplementalSources = List.copyOf(Objects.requireNonNull(supplementalSources));
        Objects.requireNonNull(authoritativePensionIncome, "Authoritative pension optional is required.");


        Objects.requireNonNull(
                household,
                "Household is required.");

        Objects.requireNonNull(
                projectionDate,
                "Projection date is required.");

        Objects.requireNonNull(
                portfolio,
                "Projected portfolio is required.");

        Objects.requireNonNull(
                existingWithdrawals,
                "Existing withdrawals are required.");

        Objects.requireNonNull(
                withdrawalStrategy,
                "Withdrawal strategy is required.");

        Objects.requireNonNull(
                filingStatus,
                "Filing status is required.");

        Objects.requireNonNull(
                projectedGovernmentRules,
                "Projected government rules are required.");

        Objects.requireNonNull(
                rothConversion,
                "Roth conversion is required.");

        if (rothConversion.signum() < 0) {
            throw new IllegalArgumentException(
                    "Roth conversion cannot be negative.");
        }

        Objects.requireNonNull(
                taxableInterestIncome,
                "Taxable interest income is required.");

        if (taxableInterestIncome.signum() < 0) {
            throw new IllegalArgumentException(
                    "Taxable interest income cannot be negative.");
        }

        Objects.requireNonNull(
                openingTaxDeferredDistribution,
                "Opening tax-deferred distribution is required.");

        if (openingTaxDeferredDistribution.signum() < 0) {
            throw new IllegalArgumentException(
                    "Opening tax-deferred distribution cannot be negative.");
        }

        Objects.requireNonNull(
                availableHouseholdCash,
                "Available household cash is required.");

        if (availableHouseholdCash.signum() < 0) {
            throw new IllegalArgumentException(
                    "Available household cash cannot be negative.");
        }

        BigDecimal additionalWithdrawal =
                BigDecimal.ZERO;

        for (int iteration = 0;
             iteration < MAX_ITERATIONS;
             iteration++) {

            /*
             * Determine how the proposed tax-funding
             * withdrawal would be distributed across
             * account tax treatments.
             */
            WithdrawalBreakdown taxFundingBreakdown =
                    withdrawalAllocator
                            .calculateWithdrawalBreakdown(
                                    portfolio,
                                    additionalWithdrawal,
                                    withdrawalStrategy);

            if (canonicalTrialReceipts && attributeWithdrawal != null) {
                taxFundingBreakdown = taxFundingBreakdown.withIncomeSources(
                        taxFundingBreakdown.getIncomeSources().stream().map(attributeWithdrawal).toList());
            }
            WithdrawalBreakdown totalWithdrawals =
                    existingWithdrawals.plus(
                            taxFundingBreakdown);

            /*
             * Only tax-deferred distributions are
             * ordinary income in the current MVP
             * withdrawal tax model.
             */
            TaxIncome taxIncome =
                    taxIncomeCalculator.calculate(
                            household,
                            projectionDate,
                            totalWithdrawals
                                    .getTaxDeferredWithdrawal(),
                            openingTaxDeferredDistribution,
                            rothConversion,
                            taxableInterestIncome,
                            socialSecurityColaRate,
                            deathAssumptions,
                            socialSecurityResult,
                            authoritativePensionIncome);

            List<IncomeSourceAttribution> trialSources = new ArrayList<>(totalWithdrawals.getIncomeSources());
            trialSources.addAll(supplementalSources);
            taxIncome = TaxIncomeAttribution.attach(taxIncome, trialSources, projectionDate.getYear());

            FederalTaxCalculation federalTaxCalculation =
                    federalTaxCalculator.calculate(
                            taxIncome,
                            filingStatus,
                            projectedGovernmentRules);

            ProductionStateTaxResult stateTaxCalculation = stateLocalTaxPolicy == StateLocalTaxPolicy.DISABLED
                    ? null : stateTaxService.calculate(new StateTaxCalculationRequest(
                    projectionDate.getYear(), filingStatus, taxContext, taxIncome,
                    federalTaxCalculation, projectedGovernmentRules, stateTaxAssumptions));
            if (stateTaxCalculation != null) {
                StateTaxUnavailableException.requireCalculated(stateTaxCalculation, projectionDate.getYear());
            }

            BigDecimal requiredWithdrawal =
                    federalTaxCalculation
                            .getFederalIncomeTax()
                            .add(
                                    stateTaxCalculation == null ? BigDecimal.ZERO : stateTaxCalculation.incomeTax())
                            .subtract(availableHouseholdCash)
                            .max(BigDecimal.ZERO);

            BigDecimal difference =
                    requiredWithdrawal
                            .subtract(additionalWithdrawal)
                            .abs();

            if (difference.compareTo(
                    TOLERANCE) <= 0) {

                /*
                 * Recalculate once using the final withdrawal
                 * amount so that the returned calculations
                 * are based on the final solution.
                 */
                WithdrawalBreakdown finalTaxFundingBreakdown =
                        withdrawalAllocator
                                .calculateWithdrawalBreakdown(
                                        portfolio,
                                        requiredWithdrawal,
                                        withdrawalStrategy);

                if (attributeWithdrawal != null) {
                    finalTaxFundingBreakdown = finalTaxFundingBreakdown.withIncomeSources(
                            finalTaxFundingBreakdown.getIncomeSources().stream().map(attributeWithdrawal).toList());
                }

                WithdrawalBreakdown finalTotalWithdrawals =
                        existingWithdrawals.plus(
                                finalTaxFundingBreakdown);

                TaxIncome finalTaxIncome =
                        taxIncomeCalculator.calculate(
                                household,
                                projectionDate,
                                finalTotalWithdrawals
                                        .getTaxDeferredWithdrawal(),
                                openingTaxDeferredDistribution,
                                rothConversion,
                                taxableInterestIncome,
                                socialSecurityColaRate,
                                deathAssumptions,
                                socialSecurityResult,
                                authoritativePensionIncome);

                List<IncomeSourceAttribution> finalSources = new ArrayList<>(finalTotalWithdrawals.getIncomeSources());
                finalSources.addAll(supplementalSources);
                finalTaxIncome = TaxIncomeAttribution.attach(finalTaxIncome, finalSources, projectionDate.getYear());

                FederalTaxCalculation finalFederalTaxCalculation =
                        federalTaxCalculator.calculate(
                                finalTaxIncome,
                                filingStatus,
                                projectedGovernmentRules);

                ProductionStateTaxResult finalStateTaxCalculation = stateLocalTaxPolicy == StateLocalTaxPolicy.DISABLED
                        ? null : stateTaxService.calculate(new StateTaxCalculationRequest(
                        projectionDate.getYear(), filingStatus, taxContext, finalTaxIncome,
                        finalFederalTaxCalculation, projectedGovernmentRules, stateTaxAssumptions));
                if (finalStateTaxCalculation != null) {
                    StateTaxUnavailableException.requireCalculated(finalStateTaxCalculation, projectionDate.getYear());
                }

                var settledFunding = finalFederalTaxCalculation.getFederalIncomeTax()
                        .add(finalStateTaxCalculation == null ? BigDecimal.ZERO : finalStateTaxCalculation.incomeTax())
                        .subtract(availableHouseholdCash).max(BigDecimal.ZERO);
                if (canonicalTrialReceipts && settledFunding.subtract(requiredWithdrawal).abs().compareTo(TOLERANCE) > 0) {
                    additionalWithdrawal = settledFunding;
                    continue;
                }
                // Standalone tax estimates lack household totals. In an annual trial, both totals
                // include the same pre-tax cash, including any surplus retained after paying taxes.
                // Round only for the convergence check. Never round the debit or tax receipts.
                if (cashBeforeTaxFunding != null && cashBeforeTaxFunding.add(requiredWithdrawal)
                        .setScale(2, java.math.RoundingMode.HALF_UP).compareTo(cashBeforeTaxFunding.add(settledFunding)
                                .setScale(2, java.math.RoundingMode.HALF_UP)) != 0) {
                    additionalWithdrawal = requiredWithdrawal;
                    continue;
                }
                var completedSources = new ArrayList<>(finalTaxIncome.getIncomeSources());
                finalFederalTaxCalculation.niit().ifPresent(value -> completedSources.add(
                        IncomeSourceAttribution.niit(value, projectionDate.getYear())));
                return new TaxFundingResult(
                        requiredWithdrawal,
                        finalFederalTaxCalculation,
                        finalStateTaxCalculation, completedSources, stateLocalTaxPolicy);
            }

            additionalWithdrawal =
                    requiredWithdrawal;
        }

        if (attributeWithdrawal != null) {
            throw new com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable(projectionDate.getYear(),
                    com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.Reason.TAX_FUNDING_NONCONVERGENCE,
                    "Income tax funding calculation did not converge.");
        }
        throw new IllegalStateException("Income tax funding calculation did not converge.");
    }
}
