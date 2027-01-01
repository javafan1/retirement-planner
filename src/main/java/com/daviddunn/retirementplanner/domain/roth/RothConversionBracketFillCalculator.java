package com.daviddunn.retirementplanner.domain.roth;

import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.tax.state.michigan.MichiganTaxContext;
import com.daviddunn.retirementplanner.domain.tax.state.TaxHouseholdContext;
import com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions;
import com.daviddunn.retirementplanner.domain.model.Household;
import com.daviddunn.retirementplanner.domain.model.DeathScenarioAssumptions;
import com.daviddunn.retirementplanner.domain.income.HouseholdSocialSecurityResult;
import com.daviddunn.retirementplanner.domain.projection.ProjectedPortfolio;
import com.daviddunn.retirementplanner.domain.rules.FederalTaxBracket;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.rules.GovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.FederalTaxCalculation;
import com.daviddunn.retirementplanner.domain.tax.TaxFundingCalculator;
import com.daviddunn.retirementplanner.domain.tax.TaxFundingResult;
import com.daviddunn.retirementplanner.domain.withdrawal.WithdrawalBreakdown;
import com.daviddunn.retirementplanner.domain.withdrawal.WithdrawalStrategy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.Function;

public final class RothConversionBracketFillCalculator {

    private static final BigDecimal TOLERANCE =
            new BigDecimal("0.01");

    private static final int MAX_ITERATIONS =
            100;

    private final TaxFundingCalculator
            taxFundingCalculator;

    private final ProjectedPortfolioRothConverter conversionAttribution = new ProjectedPortfolioRothConverter();

    public RothConversionBracketFillCalculator() {

        this(new TaxFundingCalculator());
    }

    public RothConversionBracketFillCalculator(TaxFundingCalculator taxFundingCalculator) {
        this.taxFundingCalculator = Objects.requireNonNull(taxFundingCalculator);
    }

    public BigDecimal calculateConversion(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            FederalTaxBracket targetBracket,
            BigDecimal taxableInterestIncome) {

        Objects.requireNonNull(
                targetBracket,
                "Target federal tax bracket is required.");

        if (!targetBracket.hasUpperBound()) {

            throw new IllegalArgumentException(
                    "Target federal tax bracket has no upper bound.");
        }

        return calculateConversion(
                household,
                projectionDate,
                portfolio,
                existingWithdrawals,
                withdrawalStrategy,
                filingStatus,
                projectedGovernmentRules,
                targetBracket.getUpperBound(),
                taxableInterestIncome);
    }

    public BigDecimal calculateConversion(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal targetTaxableIncome,
            BigDecimal taxableInterestIncome) {

        return calculateConversion(
                household,
                projectionDate,
                portfolio,
                existingWithdrawals,
                withdrawalStrategy,
                filingStatus,
                projectedGovernmentRules,
                targetTaxableIncome,
                taxableInterestIncome,
                null);
    }

    public BigDecimal calculateConversion(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal targetTaxableIncome,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate) {

        return calculateConversion(
                household, projectionDate, portfolio, existingWithdrawals,
                withdrawalStrategy, filingStatus, projectedGovernmentRules,
                targetTaxableIncome, taxableInterestIncome,
                socialSecurityColaRate, null);
    }

    public BigDecimal calculateConversion(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal targetTaxableIncome,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate,
            DeathScenarioAssumptions deathAssumptions) {

        return calculateConversion(
                household,
                projectionDate,
                portfolio,
                existingWithdrawals,
                withdrawalStrategy,
                filingStatus,
                projectedGovernmentRules,
                targetTaxableIncome,
                taxableInterestIncome,
                socialSecurityColaRate,
                deathAssumptions,
                BigDecimal.ZERO);
    }

    public BigDecimal calculateConversion(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal targetTaxableIncome,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate,
            DeathScenarioAssumptions deathAssumptions,
            BigDecimal openingTaxDeferredDistribution) {

        return calculateConversion(
                household,
                projectionDate,
                portfolio,
                existingWithdrawals,
                withdrawalStrategy,
                filingStatus,
                projectedGovernmentRules,
                targetTaxableIncome,
                taxableInterestIncome,
                socialSecurityColaRate,
                deathAssumptions,
                openingTaxDeferredDistribution,
                null);
    }

    public BigDecimal calculateConversion(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal targetTaxableIncome,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate,
            DeathScenarioAssumptions deathAssumptions,
            BigDecimal openingTaxDeferredDistribution,
            HouseholdSocialSecurityResult socialSecurityResult) {

        return calculateConversion(
                household,
                projectionDate,
                portfolio,
                existingWithdrawals,
                withdrawalStrategy,
                filingStatus,
                projectedGovernmentRules,
                targetTaxableIncome,
                taxableInterestIncome,
                socialSecurityColaRate,
                deathAssumptions,
                openingTaxDeferredDistribution,
                socialSecurityResult,
                BigDecimal.ZERO);
    }

    public BigDecimal calculateConversion(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal targetTaxableIncome,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate,
            DeathScenarioAssumptions deathAssumptions,
            BigDecimal openingTaxDeferredDistribution,
            HouseholdSocialSecurityResult socialSecurityResult,
            BigDecimal availableHouseholdCash) {
        return calculateConversion(
                household,
                projectionDate,
                portfolio,
                existingWithdrawals,
                withdrawalStrategy,
                filingStatus,
                projectedGovernmentRules,
                targetTaxableIncome,
                taxableInterestIncome,
                socialSecurityColaRate,
                deathAssumptions,
                openingTaxDeferredDistribution,
                socialSecurityResult,
                availableHouseholdCash,
                Optional.empty());
    }

    public BigDecimal calculateConversion(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal targetTaxableIncome,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate,
            DeathScenarioAssumptions deathAssumptions,
            BigDecimal openingTaxDeferredDistribution,
            HouseholdSocialSecurityResult socialSecurityResult,
            BigDecimal availableHouseholdCash,
            Optional<BigDecimal> authoritativePensionIncome) {
        MichiganTaxContext context = MichiganTaxContext.capture(household, projectionDate, deathAssumptions);
        if (authoritativePensionIncome.isPresent()) {
            context = context.withPensionIncome(Optional.empty());
        }
        return calculateConversion(household, projectionDate, portfolio, existingWithdrawals,
                withdrawalStrategy, filingStatus, projectedGovernmentRules, targetTaxableIncome,
                taxableInterestIncome, socialSecurityColaRate, deathAssumptions,
                openingTaxDeferredDistribution, socialSecurityResult, availableHouseholdCash,
                authoritativePensionIncome, List.of(), context, household.peopleByOwner().keySet());
    }

    public BigDecimal calculateConversion(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal targetTaxableIncome,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate,
            DeathScenarioAssumptions deathAssumptions,
            BigDecimal openingTaxDeferredDistribution,
            HouseholdSocialSecurityResult socialSecurityResult,
            BigDecimal availableHouseholdCash,
            Optional<BigDecimal> authoritativePensionIncome,
            List<IncomeSourceAttribution> supplementalSources,
            MichiganTaxContext michiganContext,
            java.util.Set<com.daviddunn.retirementplanner.domain.model.AccountOwnership> conversionOwners) {
        var context = new TaxHouseholdContext(michiganContext.distributionDate(), michiganContext.birthDates(),
                michiganContext.householdOwners(), michiganContext.activeOwners(), michiganContext.pensionIncome());
        return calculateConversion(household, projectionDate, portfolio, existingWithdrawals, withdrawalStrategy,
                filingStatus, projectedGovernmentRules, targetTaxableIncome, taxableInterestIncome,
                socialSecurityColaRate, deathAssumptions, openingTaxDeferredDistribution,
                socialSecurityResult, availableHouseholdCash, authoritativePensionIncome,
                supplementalSources, context, conversionOwners, StateTaxAssumptions.michigan());
    }

    public BigDecimal calculateConversion(
            Household household,
            LocalDate projectionDate,
            ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals,
            WithdrawalStrategy withdrawalStrategy,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules,
            BigDecimal targetTaxableIncome,
            BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate,
            DeathScenarioAssumptions deathAssumptions,
            BigDecimal openingTaxDeferredDistribution,
            HouseholdSocialSecurityResult socialSecurityResult,
            BigDecimal availableHouseholdCash,
            Optional<BigDecimal> authoritativePensionIncome,
            List<IncomeSourceAttribution> supplementalSources,
            TaxHouseholdContext taxContext,
            java.util.Set<com.daviddunn.retirementplanner.domain.model.AccountOwnership> conversionOwners,
            StateTaxAssumptions stateTaxAssumptions) {
        return calculateConversion(household, projectionDate, portfolio, existingWithdrawals, withdrawalStrategy,
                filingStatus, projectedGovernmentRules, targetTaxableIncome, taxableInterestIncome, socialSecurityColaRate,
                deathAssumptions, openingTaxDeferredDistribution, socialSecurityResult, availableHouseholdCash,
                authoritativePensionIncome, supplementalSources, taxContext, conversionOwners, stateTaxAssumptions, false);
    }

    public BigDecimal calculateConversion(
            Household household, LocalDate projectionDate, ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals, WithdrawalStrategy withdrawalStrategy, FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules, BigDecimal targetTaxableIncome, BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate, DeathScenarioAssumptions deathAssumptions,
            BigDecimal openingTaxDeferredDistribution, HouseholdSocialSecurityResult socialSecurityResult,
            BigDecimal availableHouseholdCash, Optional<BigDecimal> authoritativePensionIncome,
            List<IncomeSourceAttribution> supplementalSources, TaxHouseholdContext taxContext,
            java.util.Set<com.daviddunn.retirementplanner.domain.model.AccountOwnership> conversionOwners,
            StateTaxAssumptions stateTaxAssumptions, boolean priceExecutableFunding) {
        return calculateConversion(household, projectionDate, portfolio, existingWithdrawals, withdrawalStrategy,
                filingStatus, projectedGovernmentRules, targetTaxableIncome, taxableInterestIncome, socialSecurityColaRate,
                deathAssumptions, openingTaxDeferredDistribution, socialSecurityResult, availableHouseholdCash,
                authoritativePensionIncome, supplementalSources, taxContext, conversionOwners, stateTaxAssumptions,
                priceExecutableFunding, SurvivorIraConversionSources.NONE, null);
    }

    public BigDecimal calculateConversion(
            Household household, LocalDate projectionDate, ProjectedPortfolio portfolio,
            WithdrawalBreakdown existingWithdrawals, WithdrawalStrategy withdrawalStrategy, FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules, BigDecimal targetTaxableIncome, BigDecimal taxableInterestIncome,
            BigDecimal socialSecurityColaRate, DeathScenarioAssumptions deathAssumptions,
            BigDecimal openingTaxDeferredDistribution, HouseholdSocialSecurityResult socialSecurityResult,
            BigDecimal availableHouseholdCash, Optional<BigDecimal> authoritativePensionIncome,
            List<IncomeSourceAttribution> supplementalSources, TaxHouseholdContext taxContext,
            java.util.Set<com.daviddunn.retirementplanner.domain.model.AccountOwnership> conversionOwners,
            StateTaxAssumptions stateTaxAssumptions, boolean priceExecutableFunding,
            SurvivorIraConversionSources successors, BigDecimal cashBeforeTaxFunding) {
        supplementalSources = List.copyOf(Objects.requireNonNull(supplementalSources));
        conversionOwners = java.util.Set.copyOf(Objects.requireNonNull(conversionOwners));
        Objects.requireNonNull(taxContext, "Tax household context is required.");
        Objects.requireNonNull(stateTaxAssumptions, "State tax assumptions are required.");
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
                targetTaxableIncome,
                "Target taxable income is required.");

        if (targetTaxableIncome.signum() < 0) {
            throw new IllegalArgumentException(
                    "Target taxable income cannot be negative.");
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

        /*
         * First determine taxable income with
         * no Roth conversion.
         */
        TaxFundingResult preConversionResult =
                taxFundingCalculator.calculate(
                        household,
                        projectionDate,
                        portfolio,
                        existingWithdrawals,
                        withdrawalStrategy,
                        filingStatus,
                        projectedGovernmentRules,
                        BigDecimal.ZERO,
                        taxableInterestIncome,
                        socialSecurityColaRate,
                        deathAssumptions,
                        openingTaxDeferredDistribution,
                        socialSecurityResult,
                        availableHouseholdCash,
                        authoritativePensionIncome, supplementalSources, taxContext, stateTaxAssumptions,
                        null, cashBeforeTaxFunding);

        FederalTaxCalculation
                preConversionFederalTax =
                preConversionResult
                        .getFederalTaxCalculation();

        /*
         * The initial conversion proposal is the
         * remaining room below the target taxable
         * income.
         */
        BigDecimal rothConversion =
                targetTaxableIncome.subtract(
                        preConversionFederalTax
                                .getTaxableIncome());

        /*
         * If there is no room in the bracket,
         * there is nothing to convert.
         */
        if (rothConversion.signum() <= 0) {
            return BigDecimal.ZERO;
        }

        // KY/GA/OK/AL recipient exclusions and MS source qualification require executable
        // trial attribution. Preserve every other jurisdiction's established path.
        // Phase 6E-L reproduced the unowned residual separately for OK and MS.
        BigDecimal attributedCapacity = priceExecutableFunding || taxFundingCalculator.stateLocalTaxPolicy() == com.daviddunn.retirementplanner.domain.tax.StateLocalTaxPolicy.DISABLED
                || stateTaxAssumptions.jurisdiction()
                == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.KY
                || stateTaxAssumptions.jurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.GA
                || stateTaxAssumptions.jurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.OK
                || stateTaxAssumptions.jurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MS
                || stateTaxAssumptions.jurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AL
                ? conversionAttribution.getMaximumConvertibleAmount(portfolio, conversionOwners, projectionDate.getYear(), successors)
                : null;

        var sources = supplementalSources;
        return iterate(targetTaxableIncome, rothConversion, attributedCapacity, portfolio, conversionOwners,
                projectionDate.getYear(), successors, priceExecutableFunding, null, (trial, amount) -> {
            List<IncomeSourceAttribution> trialSources = new ArrayList<>(sources);
            trialSources.addAll(trial.getIncomeSources(projectionDate.getYear()));

            TaxFundingResult taxFundingResult =
                    taxFundingCalculator.calculate(
                            household,
                            projectionDate,
                            priceExecutableFunding ? trial.getPortfolio() : portfolio,
                            existingWithdrawals,
                            withdrawalStrategy,
                            filingStatus,
                            projectedGovernmentRules,
                            amount,
                            taxableInterestIncome,
                            socialSecurityColaRate,
                            deathAssumptions,
                            openingTaxDeferredDistribution,
                            socialSecurityResult,
                            availableHouseholdCash,
                            authoritativePensionIncome, trialSources, taxContext, stateTaxAssumptions,
                            null, cashBeforeTaxFunding);

            return taxFundingResult.getFederalTaxCalculation().getTaxableIncome();
        });
    }

    /** The annual settlement worker prices zero and each executable transfer on its resulting portfolio. */
    public BigDecimal calculateFundedConversion(BigDecimal target, ProjectedPortfolio portfolio,
            Set<AccountOwnership> owners, int year, SurvivorIraConversionSources successors,
            Function<ProjectedRothConversionResult, BigDecimal> taxableIncome) {
        if (Objects.requireNonNull(target).signum() < 0) {
            throw new IllegalArgumentException("Target taxable income cannot be negative.");
        }
        Objects.requireNonNull(taxableIncome);
        owners = Set.copyOf(owners);
        Objects.requireNonNull(successors);
        var opening = conversionAttribution.convertHousehold(portfolio, BigDecimal.ZERO, owners, year, successors);
        var room = target.subtract(taxableIncome.apply(opening));
        if (room.signum() <= 0) return BigDecimal.ZERO;
        var capacity = conversionAttribution.getMaximumConvertibleAmount(portfolio, owners, year, successors);
        // Taxable benefits plus the covering debit can more than double the initial increase.
        // Keep the funded zero point for interpolation on the very first overshoot.
        return iterate(target, room, capacity, portfolio, owners, year, successors, true, room,
                (trial, amount) -> taxableIncome.apply(trial));
    }

    private BigDecimal iterate(BigDecimal targetTaxableIncome, BigDecimal rothConversion, BigDecimal attributedCapacity,
            ProjectedPortfolio portfolio, Set<AccountOwnership> conversionOwners, int year,
            SurvivorIraConversionSources successors, boolean priceExecutableFunding,
            BigDecimal previousDifference, BiFunction<ProjectedRothConversionResult, BigDecimal, BigDecimal> taxableIncome) {
        // The initial proposal is the funded gap at zero, before any capacity limit.
        BigDecimal fundedRoom = rothConversion;
        BigDecimal previousConversion = previousDifference == null ? null : BigDecimal.ZERO;
        for (int iteration = 0; iteration < MAX_ITERATIONS; iteration++) {
            if (attributedCapacity != null) rothConversion = rothConversion.min(attributedCapacity);

            var trial = conversionAttribution.convertHousehold(portfolio, rothConversion, conversionOwners, year, successors);
            if (priceExecutableFunding) rothConversion = trial.getTotalConversion();
            BigDecimal finalTaxableIncome = taxableIncome.apply(trial, rothConversion);

            BigDecimal difference =
                    targetTaxableIncome.subtract(
                            finalTaxableIncome);

            if (attributedCapacity != null && rothConversion.compareTo(attributedCapacity) == 0
                    && difference.signum() > 0) {
                return rothConversion;
            }

            if (difference.abs()
                    .compareTo(TOLERANCE) <= 0) {

                return rothConversion;
            }

            BigDecimal currentConversion =
                    rothConversion;

            // Taxable benefits and funding can more than double the first increase.
            // Use the known lower point only if the ordinary step would erase all room.
            if (previousDifference == null && currentConversion.signum() > 0
                    && currentConversion.add(difference).signum() <= 0) {
                previousConversion = BigDecimal.ZERO;
                previousDifference = fundedRoom;
            }

            if (previousConversion != null &&
                    previousDifference != null &&
                    previousDifference.signum()
                            != difference.signum()) {

                BigDecimal denominator =
                        difference.subtract(
                                previousDifference);

                BigDecimal conversionDifference =
                        previousConversion
                                .subtract(
                                        currentConversion);

                BigDecimal adjustment =
                        difference
                                .multiply(
                                        conversionDifference)
                                .divide(
                                        denominator,
                                        20,
                                        java.math.RoundingMode.HALF_UP);

                rothConversion =
                        currentConversion.add(
                                adjustment);

            } else {

                rothConversion =
                        currentConversion.add(
                                difference);
            }

            previousConversion =
                    currentConversion;

            previousDifference =
                    difference;

            if (rothConversion.signum() < 0) {
                return BigDecimal.ZERO;
            }
        }

        throw new IllegalStateException(
                "Roth conversion bracket calculation did not converge.");
    }
}
