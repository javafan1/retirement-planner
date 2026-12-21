package com.daviddunn.retirementplanner.domain.projection;


import com.daviddunn.retirementplanner.domain.financial.Account;
import com.daviddunn.retirementplanner.domain.income.HouseholdSocialSecurityResult;
import com.daviddunn.retirementplanner.domain.medicare.MedicarePremiumCalculation;
import com.daviddunn.retirementplanner.domain.rules.IrmaaBracket;
import com.daviddunn.retirementplanner.domain.tax.FederalTaxCalculation;

import java.math.RoundingMode;
import java.util.List;

import com.daviddunn.retirementplanner.domain.tax.state.michigan.MichiganTaxCalculation;
import com.daviddunn.retirementplanner.domain.tax.state.ProductionStateTaxResult;
import com.daviddunn.retirementplanner.domain.tax.BasicEstimatedStateTaxSettlement;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.fasterxml.jackson.annotation.JsonIgnore;

import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import java.math.BigDecimal;
import java.util.Objects;

public class ProjectionYear {

    private final List<IncomeSourceAttribution> incomeSources;
    private final MichiganTaxCalculation michiganTaxCalculation;
    private final ProductionStateTaxResult stateTaxCalculation;
    private final StateTaxJurisdiction federalOnlyResidence;
    private final BasicEstimatedStateTaxSettlement basicEstimatedStateTax;
    private final ArkansasValidationTax arkansasValidationTax;
    private final List<com.daviddunn.retirementplanner.domain.retirementownership.Spousal401kRollover> spousal401kRollovers;
    private final com.daviddunn.retirementplanner.domain.rmd.BeneficiaryIraRmd beneficiaryIraRmd;
    private final List<com.daviddunn.retirementplanner.domain.rmd.Beneficiary401kRmd> beneficiary401kRmds;

    @JsonIgnore
    public java.util.Optional<MichiganTaxCalculation> michiganTaxCalculation() {
        return java.util.Optional.ofNullable(michiganTaxCalculation);
    }

    @JsonIgnore
    public List<IncomeSourceAttribution> getIncomeSources() {
        return incomeSources;
    }

    private final int projectionYear;
    private final int calendarYear;

    private final BigDecimal beginningInvestableAssets;
    private final BigDecimal investmentGrowth;

    private final BigDecimal guaranteedIncome;
    private final HouseholdSocialSecurityResult socialSecurityResult;
    private final BigDecimal annualExpenses;

    private final BigDecimal cashFlowNeed;
    private final BigDecimal portfolioWithdrawal;
    private final BigDecimal requiredMinimumDistribution;
    private final BigDecimal rmdDistributedBeforeProjection;
    private final BigDecimal rmdDistributedInProjection;
    private final BigDecimal excessRmd;
    private final BigDecimal taxFundingWithdrawal;

    private final BigDecimal endingInvestableAssets;

    private final List<ProjectedAccountSnapshot> endingAccountSnapshots;

    private final BigDecimal adjustedGrossIncome;
    private final BigDecimal taxableSocialSecurity;
    private final BigDecimal federalTaxableIncome;
    private final BigDecimal federalStandardDeduction;
    private final BigDecimal federalIncomeTax;
    private final BigDecimal michiganIncomeTax;

    /*
     * Primary person's age on December 31 of this
     * projection calendar year. This is reporting
     * metadata and is not a financial-calculation age.
     */
    private final int primaryPersonAge;

    private final BigDecimal michiganRetirementIncome;
    private final BigDecimal michiganRetirementDeduction;
    private final BigDecimal michiganTaxableIncome;

    private final MedicarePremiumCalculation
            medicarePremiumCalculation;

    private final BigDecimal requestedRothConversion;
    private final BigDecimal rothConversion;
    private final BigDecimal primaryRothConversion;
    private final BigDecimal spouseRothConversion;

    private final BigDecimal beginningRetainedNonQualifiedAssets;
    private final BigDecimal retainedNonQualifiedAssetGrowth;
    private final BigDecimal endingRetainedNonQualifiedAssets;
    private final HouseholdCashSettlement householdCashSettlement;

    private final BigDecimal combinedEffectiveTaxRate;

    private final BigDecimal estimatedHeirTax;
    private final BigDecimal afterTaxEstateValue;


    /*
     * Existing compatibility constructor.
     *
     * Roth conversion defaults to zero.
     */
    public ProjectionYear(
            int projectionYear,
            int calendarYear,
            BigDecimal beginningInvestableAssets,
            BigDecimal investmentGrowth,
            BigDecimal guaranteedIncome,
            BigDecimal annualExpenses,
            BigDecimal cashFlowNeed,
            BigDecimal portfolioWithdrawal,
            BigDecimal requiredMinimumDistribution,
            BigDecimal excessRmd,
            BigDecimal endingInvestableAssets,
            Integer primaryPersonAge) {

        this.projectionYear =
                projectionYear;

        this.calendarYear =
                calendarYear;

        this.primaryPersonAge =
                primaryPersonAge;

        this.beginningInvestableAssets =
                Objects.requireNonNull(
                        beginningInvestableAssets,
                        "beginningInvestableAssets");

        this.investmentGrowth =
                Objects.requireNonNull(
                        investmentGrowth,
                        "investmentGrowth");

        this.guaranteedIncome =
                Objects.requireNonNull(
                        guaranteedIncome,
                        "guaranteedIncome");

        this.socialSecurityResult =
                HouseholdSocialSecurityResult.zero();

        this.annualExpenses =
                Objects.requireNonNull(
                        annualExpenses,
                        "annualExpenses");

        this.cashFlowNeed =
                Objects.requireNonNull(
                        cashFlowNeed,
                        "cashFlowNeed");

        this.portfolioWithdrawal =
                Objects.requireNonNull(
                        portfolioWithdrawal,
                        "portfolioWithdrawal");

        this.requiredMinimumDistribution =
                Objects.requireNonNull(
                        requiredMinimumDistribution,
                        "requiredMinimumDistribution");

        this.rmdDistributedBeforeProjection = BigDecimal.ZERO;
        this.rmdDistributedInProjection = requiredMinimumDistribution;

        this.excessRmd =
                Objects.requireNonNull(
                        excessRmd,
                        "excessRmd");

        this.endingInvestableAssets =
                Objects.requireNonNull(
                        endingInvestableAssets,
                        "endingInvestableAssets");

        this.combinedEffectiveTaxRate =
                BigDecimal.ZERO;


        this.beginningRetainedNonQualifiedAssets = BigDecimal.ZERO;
        this.retainedNonQualifiedAssetGrowth = BigDecimal.ZERO;
        this.endingRetainedNonQualifiedAssets = BigDecimal.ZERO;
        this.householdCashSettlement = HouseholdCashSettlement.zero();
//        this.unallocatedCash =
//                Objects.requireNonNull(
//                        unallocatedCash,
//                        "Unallocated cash is required.");
//
//        if (unallocatedCash.signum() < 0) {
//            throw new IllegalArgumentException(
//                    "Unallocated cash cannot be negative.");
//        }

        this.estimatedHeirTax =
                BigDecimal.ZERO;

        this.afterTaxEstateValue =
                BigDecimal.ZERO;

        this.adjustedGrossIncome =
                BigDecimal.ZERO;

        this.taxableSocialSecurity =
                BigDecimal.ZERO;

        this.federalTaxableIncome =
                BigDecimal.ZERO;

        this.federalStandardDeduction =
                BigDecimal.ZERO;

        this.federalIncomeTax =
                BigDecimal.ZERO;

        this.taxFundingWithdrawal =
                BigDecimal.ZERO;

        this.michiganIncomeTax =
                BigDecimal.ZERO;

        this.michiganRetirementIncome =
                BigDecimal.ZERO;

        this.michiganRetirementDeduction =
                BigDecimal.ZERO;

        this.michiganTaxableIncome =
                BigDecimal.ZERO;

        this.medicarePremiumCalculation =
                null;

        this.endingAccountSnapshots =
                List.of();

        this.requestedRothConversion = BigDecimal.ZERO;
        this.rothConversion =
                BigDecimal.ZERO;
        this.incomeSources = List.of();
        this.michiganTaxCalculation = null;
        this.stateTaxCalculation = null;
        this.basicEstimatedStateTax = null;
        this.federalOnlyResidence = null;
        this.arkansasValidationTax = null;
        this.spousal401kRollovers = List.of();
        this.beneficiaryIraRmd = null;
        this.beneficiary401kRmds = List.of();
        this.primaryRothConversion = BigDecimal.ZERO;
        this.spouseRothConversion = BigDecimal.ZERO;
    }


    /*
     * Compatibility constructor with account snapshots.
     *
     * Roth conversion defaults to zero.
     */
    public ProjectionYear(
            int projectionYear,
            int calendarYear,
            BigDecimal beginningInvestableAssets,
            BigDecimal investmentGrowth,
            BigDecimal guaranteedIncome,
            BigDecimal annualExpenses,
            BigDecimal cashFlowNeed,
            BigDecimal portfolioWithdrawal,
            BigDecimal requiredMinimumDistribution,
            BigDecimal excessRmd,
            BigDecimal endingInvestableAssets,
            List<ProjectedAccountSnapshot> endingAccountSnapshots,
            int primaryPersonAge) {

        this.projectionYear =
                projectionYear;

        this.calendarYear =
                calendarYear;

        this.primaryPersonAge =
                primaryPersonAge;

        this.beginningInvestableAssets =
                Objects.requireNonNull(
                        beginningInvestableAssets,
                        "beginningInvestableAssets");

        this.investmentGrowth =
                Objects.requireNonNull(
                        investmentGrowth,
                        "investmentGrowth");

        this.guaranteedIncome =
                Objects.requireNonNull(
                        guaranteedIncome,
                        "guaranteedIncome");

        this.socialSecurityResult =
                HouseholdSocialSecurityResult.zero();

        this.annualExpenses =
                Objects.requireNonNull(
                        annualExpenses,
                        "annualExpenses");

        this.cashFlowNeed =
                Objects.requireNonNull(
                        cashFlowNeed,
                        "cashFlowNeed");

        this.portfolioWithdrawal =
                Objects.requireNonNull(
                        portfolioWithdrawal,
                        "portfolioWithdrawal");

        this.requiredMinimumDistribution =
                Objects.requireNonNull(
                        requiredMinimumDistribution,
                        "requiredMinimumDistribution");

        this.rmdDistributedBeforeProjection = BigDecimal.ZERO;
        this.rmdDistributedInProjection = requiredMinimumDistribution;

        this.excessRmd =
                Objects.requireNonNull(
                        excessRmd,
                        "excessRmd");

        this.endingInvestableAssets =
                Objects.requireNonNull(
                        endingInvestableAssets,
                        "endingInvestableAssets");

        Objects.requireNonNull(
                endingAccountSnapshots,
                "Ending account snapshots are required.");

        this.beginningRetainedNonQualifiedAssets = BigDecimal.ZERO;
        this.retainedNonQualifiedAssetGrowth = BigDecimal.ZERO;
        this.endingRetainedNonQualifiedAssets = BigDecimal.ZERO;
        this.householdCashSettlement = HouseholdCashSettlement.zero();

        this.estimatedHeirTax =
                BigDecimal.ZERO;

        this.afterTaxEstateValue =
                BigDecimal.ZERO;

        this.endingAccountSnapshots =
                List.copyOf(
                        endingAccountSnapshots);

        this.adjustedGrossIncome =
                BigDecimal.ZERO;

        this.taxableSocialSecurity =
                BigDecimal.ZERO;

        this.federalTaxableIncome =
                BigDecimal.ZERO;

        this.combinedEffectiveTaxRate =
                BigDecimal.ZERO;

        this.federalStandardDeduction =
                BigDecimal.ZERO;

        this.federalIncomeTax =
                BigDecimal.ZERO;

        this.taxFundingWithdrawal =
                BigDecimal.ZERO;

        this.michiganIncomeTax =
                BigDecimal.ZERO;

        this.michiganRetirementIncome =
                BigDecimal.ZERO;

        this.michiganRetirementDeduction =
                BigDecimal.ZERO;

        this.michiganTaxableIncome =
                BigDecimal.ZERO;

        this.medicarePremiumCalculation =
                null;

        this.requestedRothConversion = BigDecimal.ZERO;
        this.rothConversion =
                BigDecimal.ZERO;
        this.incomeSources = List.of();
        this.michiganTaxCalculation = null;
        this.stateTaxCalculation = null;
        this.basicEstimatedStateTax = null;
        this.federalOnlyResidence = null;
        this.arkansasValidationTax = null;
        this.spousal401kRollovers = List.of();
        this.beneficiaryIraRmd = null;
        this.beneficiary401kRmds = List.of();
        this.primaryRothConversion = BigDecimal.ZERO;
        this.spouseRothConversion = BigDecimal.ZERO;
    }


    /*
     * Full projection constructor.
     *
     * This constructor is used when tax calculations,
     * Medicare calculations, account snapshots, and
     * Roth conversion results are available.
     */
    public ProjectionYear(
            int projectionYear,
            int calendarYear,
            BigDecimal beginningInvestableAssets,
            BigDecimal investmentGrowth,
            BigDecimal guaranteedIncome,
            HouseholdSocialSecurityResult socialSecurityResult,
            BigDecimal annualExpenses,
            BigDecimal cashFlowNeed,
            BigDecimal portfolioWithdrawal,
            BigDecimal requiredMinimumDistribution,
            BigDecimal rmdDistributedBeforeProjection,
            BigDecimal rmdDistributedInProjection,
            BigDecimal excessRmd,
            BigDecimal beginningRetainedNonQualifiedAssets,
            BigDecimal retainedNonQualifiedAssetGrowth,
            BigDecimal endingRetainedNonQualifiedAssets,
            HouseholdCashSettlement householdCashSettlement,
            BigDecimal endingInvestableAssets,
            List<ProjectedAccountSnapshot> endingAccountSnapshots,
            FederalTaxCalculation federalTaxCalculation,
            MichiganTaxCalculation michiganTaxCalculation,
            MedicarePremiumCalculation medicarePremiumCalculation,
            BigDecimal taxFundingWithdrawal,
            BigDecimal requestedRothConversion,
            BigDecimal rothConversion,
            BigDecimal primaryRothConversion,
            BigDecimal spouseRothConversion,
            BigDecimal estimatedHeirTax,
            BigDecimal afterTaxEstateValue,
            int primaryPersonAge) {
        this(projectionYear,
                calendarYear,
                beginningInvestableAssets,
                investmentGrowth,
                guaranteedIncome,
                socialSecurityResult,
                annualExpenses,
                cashFlowNeed,
                portfolioWithdrawal,
                requiredMinimumDistribution,
                rmdDistributedBeforeProjection,
                rmdDistributedInProjection,
                excessRmd,
                beginningRetainedNonQualifiedAssets,
                retainedNonQualifiedAssetGrowth,
                endingRetainedNonQualifiedAssets,
                householdCashSettlement,
                endingInvestableAssets,
                endingAccountSnapshots,
                federalTaxCalculation,
                michiganTaxCalculation,
                medicarePremiumCalculation,
                taxFundingWithdrawal,
                requestedRothConversion,
                rothConversion,
                primaryRothConversion,
                spouseRothConversion,
                estimatedHeirTax,
                afterTaxEstateValue,
                primaryPersonAge, List.of());
    }

    public ProjectionYear(
            int projectionYear,
            int calendarYear,
            BigDecimal beginningInvestableAssets,
            BigDecimal investmentGrowth,
            BigDecimal guaranteedIncome,
            HouseholdSocialSecurityResult socialSecurityResult,
            BigDecimal annualExpenses,
            BigDecimal cashFlowNeed,
            BigDecimal portfolioWithdrawal,
            BigDecimal requiredMinimumDistribution,
            BigDecimal rmdDistributedBeforeProjection,
            BigDecimal rmdDistributedInProjection,
            BigDecimal excessRmd,
            BigDecimal beginningRetainedNonQualifiedAssets,
            BigDecimal retainedNonQualifiedAssetGrowth,
            BigDecimal endingRetainedNonQualifiedAssets,
            HouseholdCashSettlement householdCashSettlement,
            BigDecimal endingInvestableAssets,
            List<ProjectedAccountSnapshot> endingAccountSnapshots,
            FederalTaxCalculation federalTaxCalculation,
            MichiganTaxCalculation michiganTaxCalculation,
            MedicarePremiumCalculation medicarePremiumCalculation,
            BigDecimal taxFundingWithdrawal,
            BigDecimal requestedRothConversion,
            BigDecimal rothConversion,
            BigDecimal primaryRothConversion,
            BigDecimal spouseRothConversion,
            BigDecimal estimatedHeirTax,
            BigDecimal afterTaxEstateValue,
            int primaryPersonAge,
            List<IncomeSourceAttribution> incomeSources) {
        this(projectionYear, calendarYear, beginningInvestableAssets, investmentGrowth, guaranteedIncome,
                socialSecurityResult, annualExpenses, cashFlowNeed, portfolioWithdrawal, requiredMinimumDistribution,
                rmdDistributedBeforeProjection, rmdDistributedInProjection, excessRmd,
                beginningRetainedNonQualifiedAssets, retainedNonQualifiedAssetGrowth, endingRetainedNonQualifiedAssets,
                householdCashSettlement, endingInvestableAssets, endingAccountSnapshots, federalTaxCalculation,
                ProductionStateTaxResult.michigan(michiganTaxCalculation), medicarePremiumCalculation,
                taxFundingWithdrawal, requestedRothConversion, rothConversion, primaryRothConversion,
                spouseRothConversion, estimatedHeirTax, afterTaxEstateValue, primaryPersonAge, incomeSources);
    }

    public ProjectionYear(
            int projectionYear,
            int calendarYear,
            BigDecimal beginningInvestableAssets,
            BigDecimal investmentGrowth,
            BigDecimal guaranteedIncome,
            HouseholdSocialSecurityResult socialSecurityResult,
            BigDecimal annualExpenses,
            BigDecimal cashFlowNeed,
            BigDecimal portfolioWithdrawal,
            BigDecimal requiredMinimumDistribution,
            BigDecimal rmdDistributedBeforeProjection,
            BigDecimal rmdDistributedInProjection,
            BigDecimal excessRmd,
            BigDecimal beginningRetainedNonQualifiedAssets,
            BigDecimal retainedNonQualifiedAssetGrowth,
            BigDecimal endingRetainedNonQualifiedAssets,
            HouseholdCashSettlement householdCashSettlement,
            BigDecimal endingInvestableAssets,
            List<ProjectedAccountSnapshot> endingAccountSnapshots,
            FederalTaxCalculation federalTaxCalculation,
            ProductionStateTaxResult stateTaxCalculation,
            MedicarePremiumCalculation medicarePremiumCalculation,
            BigDecimal taxFundingWithdrawal,
            BigDecimal requestedRothConversion,
            BigDecimal rothConversion,
            BigDecimal primaryRothConversion,
            BigDecimal spouseRothConversion,
            BigDecimal estimatedHeirTax,
            BigDecimal afterTaxEstateValue,
            int primaryPersonAge,
            List<IncomeSourceAttribution> incomeSources) {
        this(projectionYear, calendarYear, beginningInvestableAssets, investmentGrowth, guaranteedIncome,
                socialSecurityResult, annualExpenses, cashFlowNeed, portfolioWithdrawal, requiredMinimumDistribution,
                rmdDistributedBeforeProjection, rmdDistributedInProjection, excessRmd, beginningRetainedNonQualifiedAssets, retainedNonQualifiedAssetGrowth,
                endingRetainedNonQualifiedAssets, householdCashSettlement, endingInvestableAssets, endingAccountSnapshots, federalTaxCalculation,
                stateTaxCalculation, medicarePremiumCalculation, taxFundingWithdrawal, requestedRothConversion, rothConversion,
                primaryRothConversion, spouseRothConversion, estimatedHeirTax, afterTaxEstateValue, primaryPersonAge,
                incomeSources, null);
    }

    public ProjectionYear(
            int projectionYear,
            int calendarYear,
            BigDecimal beginningInvestableAssets,
            BigDecimal investmentGrowth,
            BigDecimal guaranteedIncome,
            HouseholdSocialSecurityResult socialSecurityResult,
            BigDecimal annualExpenses,
            BigDecimal cashFlowNeed,
            BigDecimal portfolioWithdrawal,
            BigDecimal requiredMinimumDistribution,
            BigDecimal rmdDistributedBeforeProjection,
            BigDecimal rmdDistributedInProjection,
            BigDecimal excessRmd,
            BigDecimal beginningRetainedNonQualifiedAssets,
            BigDecimal retainedNonQualifiedAssetGrowth,
            BigDecimal endingRetainedNonQualifiedAssets,
            HouseholdCashSettlement householdCashSettlement,
            BigDecimal endingInvestableAssets,
            List<ProjectedAccountSnapshot> endingAccountSnapshots,
            FederalTaxCalculation federalTaxCalculation,
            ProductionStateTaxResult stateTaxCalculation,
            MedicarePremiumCalculation medicarePremiumCalculation,
            BigDecimal taxFundingWithdrawal,
            BigDecimal requestedRothConversion,
            BigDecimal rothConversion,
            BigDecimal primaryRothConversion,
            BigDecimal spouseRothConversion,
            BigDecimal estimatedHeirTax,
            BigDecimal afterTaxEstateValue,
            int primaryPersonAge,
            List<IncomeSourceAttribution> incomeSources,
            ArkansasValidationTax arkansasValidationTax) {
        this(projectionYear, calendarYear, beginningInvestableAssets, investmentGrowth, guaranteedIncome,
                socialSecurityResult, annualExpenses, cashFlowNeed, portfolioWithdrawal, requiredMinimumDistribution,
                rmdDistributedBeforeProjection, rmdDistributedInProjection, excessRmd, beginningRetainedNonQualifiedAssets,
                retainedNonQualifiedAssetGrowth, endingRetainedNonQualifiedAssets, householdCashSettlement, endingInvestableAssets,
                endingAccountSnapshots, federalTaxCalculation, stateTaxCalculation, medicarePremiumCalculation, taxFundingWithdrawal,
                requestedRothConversion, rothConversion, primaryRothConversion, spouseRothConversion, estimatedHeirTax,
                afterTaxEstateValue, primaryPersonAge, incomeSources, arkansasValidationTax, List.of(), null, List.of());
    }

    public ProjectionYear(
            int projectionYear, int calendarYear, BigDecimal beginningInvestableAssets, BigDecimal investmentGrowth,
            BigDecimal guaranteedIncome, HouseholdSocialSecurityResult socialSecurityResult, BigDecimal annualExpenses,
            BigDecimal cashFlowNeed, BigDecimal portfolioWithdrawal, BigDecimal requiredMinimumDistribution,
            BigDecimal rmdDistributedBeforeProjection, BigDecimal rmdDistributedInProjection, BigDecimal excessRmd,
            BigDecimal beginningRetainedNonQualifiedAssets, BigDecimal retainedNonQualifiedAssetGrowth,
            BigDecimal endingRetainedNonQualifiedAssets, HouseholdCashSettlement householdCashSettlement,
            BigDecimal endingInvestableAssets, List<ProjectedAccountSnapshot> endingAccountSnapshots,
            FederalTaxCalculation federalTaxCalculation, ProductionStateTaxResult stateTaxCalculation,
            MedicarePremiumCalculation medicarePremiumCalculation, BigDecimal taxFundingWithdrawal,
            BigDecimal requestedRothConversion, BigDecimal rothConversion, BigDecimal primaryRothConversion,
            BigDecimal spouseRothConversion, BigDecimal estimatedHeirTax, BigDecimal afterTaxEstateValue, int primaryPersonAge,
            List<IncomeSourceAttribution> incomeSources, ArkansasValidationTax arkansasValidationTax,
            List<com.daviddunn.retirementplanner.domain.retirementownership.Spousal401kRollover> spousal401kRollovers,
            com.daviddunn.retirementplanner.domain.rmd.BeneficiaryIraRmd beneficiaryIraRmd,
            List<com.daviddunn.retirementplanner.domain.rmd.Beneficiary401kRmd> beneficiary401kRmds) {
        this(projectionYear, calendarYear, beginningInvestableAssets, investmentGrowth, guaranteedIncome,
                socialSecurityResult, annualExpenses, cashFlowNeed, portfolioWithdrawal, requiredMinimumDistribution,
                rmdDistributedBeforeProjection, rmdDistributedInProjection, excessRmd, beginningRetainedNonQualifiedAssets,
                retainedNonQualifiedAssetGrowth, endingRetainedNonQualifiedAssets, householdCashSettlement,
                endingInvestableAssets, endingAccountSnapshots, federalTaxCalculation, stateTaxCalculation,
                medicarePremiumCalculation, taxFundingWithdrawal, requestedRothConversion, rothConversion,
                primaryRothConversion, spouseRothConversion, estimatedHeirTax, afterTaxEstateValue, primaryPersonAge,
                incomeSources, arkansasValidationTax, spousal401kRollovers, beneficiaryIraRmd, beneficiary401kRmds, null);
    }

    ProjectionYear(
            int projectionYear, int calendarYear, BigDecimal beginningInvestableAssets, BigDecimal investmentGrowth,
            BigDecimal guaranteedIncome, HouseholdSocialSecurityResult socialSecurityResult, BigDecimal annualExpenses,
            BigDecimal cashFlowNeed, BigDecimal portfolioWithdrawal, BigDecimal requiredMinimumDistribution,
            BigDecimal rmdDistributedBeforeProjection, BigDecimal rmdDistributedInProjection, BigDecimal excessRmd,
            BigDecimal beginningRetainedNonQualifiedAssets, BigDecimal retainedNonQualifiedAssetGrowth,
            BigDecimal endingRetainedNonQualifiedAssets, HouseholdCashSettlement householdCashSettlement,
            BigDecimal endingInvestableAssets, List<ProjectedAccountSnapshot> endingAccountSnapshots,
            FederalTaxCalculation federalTaxCalculation, ProductionStateTaxResult stateTaxCalculation,
            MedicarePremiumCalculation medicarePremiumCalculation, BigDecimal taxFundingWithdrawal,
            BigDecimal requestedRothConversion, BigDecimal rothConversion, BigDecimal primaryRothConversion,
            BigDecimal spouseRothConversion, BigDecimal estimatedHeirTax, BigDecimal afterTaxEstateValue, int primaryPersonAge,
            List<IncomeSourceAttribution> incomeSources, ArkansasValidationTax arkansasValidationTax,
            List<com.daviddunn.retirementplanner.domain.retirementownership.Spousal401kRollover> spousal401kRollovers,
            com.daviddunn.retirementplanner.domain.rmd.BeneficiaryIraRmd beneficiaryIraRmd,
            List<com.daviddunn.retirementplanner.domain.rmd.Beneficiary401kRmd> beneficiary401kRmds, StateTaxJurisdiction federalOnlyResidence) {
        this(projectionYear, calendarYear, beginningInvestableAssets, investmentGrowth, guaranteedIncome,
                socialSecurityResult, annualExpenses, cashFlowNeed, portfolioWithdrawal, requiredMinimumDistribution,
                rmdDistributedBeforeProjection, rmdDistributedInProjection, excessRmd, beginningRetainedNonQualifiedAssets, retainedNonQualifiedAssetGrowth,
                endingRetainedNonQualifiedAssets, householdCashSettlement, endingInvestableAssets, endingAccountSnapshots, federalTaxCalculation,
                stateTaxCalculation, medicarePremiumCalculation, taxFundingWithdrawal, requestedRothConversion, rothConversion,
                primaryRothConversion, spouseRothConversion, estimatedHeirTax, afterTaxEstateValue, primaryPersonAge,
                incomeSources, arkansasValidationTax, spousal401kRollovers, beneficiaryIraRmd, beneficiary401kRmds,
                federalOnlyResidence, null);
    }

    public ProjectionYear(
            int projectionYear, int calendarYear, BigDecimal beginningInvestableAssets, BigDecimal investmentGrowth,
            BigDecimal guaranteedIncome, HouseholdSocialSecurityResult socialSecurityResult, BigDecimal annualExpenses,
            BigDecimal cashFlowNeed, BigDecimal portfolioWithdrawal, BigDecimal requiredMinimumDistribution,
            BigDecimal rmdDistributedBeforeProjection, BigDecimal rmdDistributedInProjection, BigDecimal excessRmd,
            BigDecimal beginningRetainedNonQualifiedAssets, BigDecimal retainedNonQualifiedAssetGrowth,
            BigDecimal endingRetainedNonQualifiedAssets, HouseholdCashSettlement householdCashSettlement,
            BigDecimal endingInvestableAssets, List<ProjectedAccountSnapshot> endingAccountSnapshots,
            FederalTaxCalculation federalTaxCalculation, ProductionStateTaxResult stateTaxCalculation,
            MedicarePremiumCalculation medicarePremiumCalculation, BigDecimal taxFundingWithdrawal,
            BigDecimal requestedRothConversion, BigDecimal rothConversion, BigDecimal primaryRothConversion,
            BigDecimal spouseRothConversion, BigDecimal estimatedHeirTax, BigDecimal afterTaxEstateValue, int primaryPersonAge,
            List<IncomeSourceAttribution> incomeSources, ArkansasValidationTax arkansasValidationTax,
            List<com.daviddunn.retirementplanner.domain.retirementownership.Spousal401kRollover> spousal401kRollovers,
            com.daviddunn.retirementplanner.domain.rmd.BeneficiaryIraRmd beneficiaryIraRmd,
            List<com.daviddunn.retirementplanner.domain.rmd.Beneficiary401kRmd> beneficiary401kRmds, StateTaxJurisdiction federalOnlyResidence,
            BasicEstimatedStateTaxSettlement basicEstimatedStateTax) {
        this.incomeSources = List.copyOf(Objects.requireNonNull(incomeSources));
        this.spousal401kRollovers = List.copyOf(spousal401kRollovers);
        this.beneficiaryIraRmd = beneficiaryIraRmd;
        this.beneficiary401kRmds = List.copyOf(beneficiary401kRmds);
        if (!this.beneficiary401kRmds.isEmpty()) {
            var sources = new java.util.HashSet<IncomeSourceAttribution.AccountReference>();
            var payable = beneficiaryIraRmd == null ? BigDecimal.ZERO : beneficiaryIraRmd.requiredAmount();
            for (var obligation : this.beneficiary401kRmds) {
                if (obligation.year() != calendarYear || !sources.add(obligation.source())) {
                    throw new IllegalArgumentException("Each beneficiary employer obligation must bind one original source and year.");
                }
                payable = payable.add(obligation.requiredAmount());
            }
            if (payable.compareTo(rmdDistributedInProjection) > 0) {
                throw new IllegalArgumentException("Beneficiary obligations must agree with the annual RMD.");
            }
        }
        if (beneficiaryIraRmd != null && (beneficiaryIraRmd.year() != calendarYear
                || beneficiaryIraRmd.requiredAmount().compareTo(rmdDistributedInProjection) > 0)) {
            throw new IllegalArgumentException("The beneficiary obligation must agree with the annual RMD.");
        }
        if (this.spousal401kRollovers.stream().anyMatch(event -> event.effectiveDate().getYear() != calendarYear)) {
            throw new IllegalArgumentException("A rollover must belong to its effective projection year.");
        }
        this.federalOnlyResidence = federalOnlyResidence;
        this.basicEstimatedStateTax = basicEstimatedStateTax;
        int stateSettlements = (stateTaxCalculation == null ? 0 : 1) + (arkansasValidationTax == null ? 0 : 1)
                + (federalOnlyResidence == null ? 0 : 1) + (basicEstimatedStateTax == null ? 0 : 1);
        if (stateSettlements != 1) {
            throw new IllegalArgumentException("A projection year requires exactly one state tax result.");
        }
        this.stateTaxCalculation = stateTaxCalculation;
        if (basicEstimatedStateTax != null) {
            basicEstimatedStateTax.validateAnnual(calendarYear, federalTaxCalculation, this.incomeSources,
                    rmdDistributedBeforeProjection, rmdDistributedInProjection, rothConversion);
            if (householdCashSettlement == null || householdCashSettlement.incomeTaxes().compareTo(
                    federalTaxCalculation.getFederalIncomeTax().add(basicEstimatedStateTax.estimate().estimatedTax())) != 0) {
                throw new IllegalArgumentException("Basic state estimate does not match annual tax payments.");
            }
        }
        this.arkansasValidationTax = arkansasValidationTax;
        this.michiganTaxCalculation = stateTaxCalculation == null ? null : stateTaxCalculation.michiganDetails().orElse(null);

        this.projectionYear =
                projectionYear;

        this.calendarYear =
                calendarYear;

        this.primaryPersonAge =
                primaryPersonAge;

        this.beginningInvestableAssets =
                Objects.requireNonNull(
                        beginningInvestableAssets,
                        "beginningInvestableAssets");

        this.investmentGrowth =
                Objects.requireNonNull(
                        investmentGrowth,
                        "investmentGrowth");

        this.guaranteedIncome =
                Objects.requireNonNull(
                        guaranteedIncome,
                        "guaranteedIncome");

        this.socialSecurityResult =
                Objects.requireNonNull(
                        socialSecurityResult,
                        "Social Security result is required.");

        this.annualExpenses =
                Objects.requireNonNull(
                        annualExpenses,
                        "annualExpenses");

        this.cashFlowNeed =
                Objects.requireNonNull(
                        cashFlowNeed,
                        "cashFlowNeed");

        this.portfolioWithdrawal =
                Objects.requireNonNull(
                        portfolioWithdrawal,
                        "portfolioWithdrawal");

        this.requiredMinimumDistribution =
                Objects.requireNonNull(
                        requiredMinimumDistribution,
                        "requiredMinimumDistribution");

        this.rmdDistributedBeforeProjection =
                requireNonNegative(
                        rmdDistributedBeforeProjection,
                        "rmdDistributedBeforeProjection");

        this.rmdDistributedInProjection =
                requireNonNegative(
                        rmdDistributedInProjection,
                        "rmdDistributedInProjection");

        this.excessRmd =
                Objects.requireNonNull(
                        excessRmd,
                        "excessRmd");

        this.endingInvestableAssets =
                Objects.requireNonNull(
                        endingInvestableAssets,
                        "endingInvestableAssets");

        Objects.requireNonNull(
                endingAccountSnapshots,
                "Ending account snapshots are required.");

        this.endingAccountSnapshots =
                List.copyOf(
                        endingAccountSnapshots);

        Objects.requireNonNull(
                federalTaxCalculation,
                "Federal tax calculation is required.");

        this.adjustedGrossIncome =
                federalTaxCalculation
                        .getAdjustedGrossIncome();

        this.taxableSocialSecurity =
                federalTaxCalculation
                        .getTaxableSocialSecurity();

        this.federalTaxableIncome =
                federalTaxCalculation
                        .getTaxableIncome();

        this.federalStandardDeduction =
                federalTaxCalculation
                        .getStandardDeduction();

        this.federalIncomeTax =
                federalTaxCalculation
                        .getFederalIncomeTax();



        this.michiganRetirementIncome = java.util.Optional.ofNullable(this.michiganTaxCalculation)
                .map(MichiganTaxCalculation::retirementIncome).orElse(BigDecimal.ZERO);
        this.michiganRetirementDeduction = java.util.Optional.ofNullable(this.michiganTaxCalculation)
                .map(MichiganTaxCalculation::retirementDeduction).orElse(BigDecimal.ZERO);
        this.michiganTaxableIncome = java.util.Optional.ofNullable(this.michiganTaxCalculation)
                .map(MichiganTaxCalculation::taxableIncome).orElse(BigDecimal.ZERO);
        this.michiganIncomeTax = federalOnlyResidence != null ? BigDecimal.ZERO
                : basicEstimatedStateTax != null ? basicEstimatedStateTax.estimate().estimatedTax()
                : arkansasValidationTax == null ? stateTaxCalculation.incomeTax() : arkansasValidationTax.calculation().incomeTax();
        BigDecimal totalIncomeTax =
                this.federalIncomeTax
                        .add(this.michiganIncomeTax);

        if (this.adjustedGrossIncome.signum() == 0) {
            this.combinedEffectiveTaxRate =
                    BigDecimal.ZERO;
        } else {
            this.combinedEffectiveTaxRate =
                    totalIncomeTax
                            .divide(
                                    this.adjustedGrossIncome,
                                    10,
                                    RoundingMode.HALF_UP);
        }

        Objects.requireNonNull(
                medicarePremiumCalculation,
                "Medicare premium calculation is required.");

        this.medicarePremiumCalculation =
                medicarePremiumCalculation;

        this.taxFundingWithdrawal =
                Objects.requireNonNull(
                        taxFundingWithdrawal,
                        "Tax funding withdrawal is required.");

        if (taxFundingWithdrawal.signum() < 0) {
            throw new IllegalArgumentException(
                    "Tax funding withdrawal cannot be negative.");
        }

        this.beginningRetainedNonQualifiedAssets =
                Objects.requireNonNull(
                        beginningRetainedNonQualifiedAssets,
                        "beginningRetainedNonQualifiedAssets");

        this.retainedNonQualifiedAssetGrowth =
                Objects.requireNonNull(
                        retainedNonQualifiedAssetGrowth,
                        "retainedNonQualifiedAssetGrowth");

        this.endingRetainedNonQualifiedAssets =
                Objects.requireNonNull(
                        endingRetainedNonQualifiedAssets,
                        "endingRetainedNonQualifiedAssets");

        this.householdCashSettlement =
                Objects.requireNonNull(
                        householdCashSettlement,
                        "Household cash settlement is required.");
        if (householdCashSettlement.retainedFromTaxFundingSurplus().signum() > 0) {
            var executedFunding = this.incomeSources.stream()
                    .filter(source -> source.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING)
                    .filter(source -> source.taxYear().orElse(-1) == calendarYear)
                    .map(IncomeSourceAttribution::grossAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            if (executedFunding.compareTo(taxFundingWithdrawal) != 0
                    || householdCashSettlement.taxFundingWithdrawal().compareTo(taxFundingWithdrawal) != 0
                    || householdCashSettlement.incomeTaxes().compareTo(totalIncomeTax) != 0
                    || householdCashSettlement.retainedHouseholdSurplus().compareTo(endingRetainedNonQualifiedAssets) > 0) {
                throw new IllegalArgumentException("Retained tax-funding surplus contradicts the annual execution or ending balance.");
            }
        }

        this.requestedRothConversion = requireNonNegative(
                requestedRothConversion,
                "requestedRothConversion");

        this.rothConversion =
                Objects.requireNonNull(
                        rothConversion,
                        "Roth conversion is required.");

        if (rothConversion.signum() < 0) {
            throw new IllegalArgumentException(
                    "Roth conversion cannot be negative.");
        }

        if (rothConversion.compareTo(this.requestedRothConversion) > 0) {
            throw new IllegalArgumentException(
                    "Executed Roth conversion cannot exceed requested conversion.");
        }

        this.primaryRothConversion = requireNonNegative(
                primaryRothConversion,
                "primaryRothConversion");

        if ((spouseRothConversion == null) != !socialSecurityResult.hasSpouse()) {
            throw new IllegalArgumentException("Roth and Social Security results must agree on spouse presence.");
        }
        this.spouseRothConversion = spouseRothConversion == null ? null : requireNonNegative(
                spouseRothConversion, "spouseRothConversion");

        if (rothConversion.compareTo(
                this.primaryRothConversion.add(spouseRothConversion == null ? BigDecimal.ZERO : spouseRothConversion)) != 0) {
            throw new IllegalArgumentException(
                    "Household Roth conversion must equal owner conversions.");
        }
        this.estimatedHeirTax =
                Objects.requireNonNull(
                        estimatedHeirTax,
                        "Estimated heir tax is required.");

        if (estimatedHeirTax.signum() < 0) {
            throw new IllegalArgumentException(
                    "Estimated heir tax cannot be negative.");
        }

        this.afterTaxEstateValue =
                Objects.requireNonNull(
                        afterTaxEstateValue,
                        "After-tax estate value is required.");

        if (afterTaxEstateValue.signum() < 0) {
            throw new IllegalArgumentException(
                    "After-tax estate value cannot be negative.");
        }


    }


    public int getProjectionYear() {
        return projectionYear;
    }

    public int getCalendarYear() {
        return calendarYear;
    }

    public BigDecimal getBeginningInvestableAssets() {
        return beginningInvestableAssets;
    }

    public BigDecimal getInvestmentGrowth() {
        return investmentGrowth;
    }

    public BigDecimal getGuaranteedIncome() {
        return guaranteedIncome;
    }

    public HouseholdSocialSecurityResult getSocialSecurityResult() {
        return socialSecurityResult;
    }

    public BigDecimal getAnnualExpenses() {
        return annualExpenses;
    }

    public BigDecimal getCashFlowNeed() {
        return cashFlowNeed;
    }

    public BigDecimal getPortfolioWithdrawal() {
        return portfolioWithdrawal;
    }

    public BigDecimal getRequiredMinimumDistribution() {
        return requiredMinimumDistribution;
    }

    public BigDecimal getRmdDistributedBeforeProjection() {
        return rmdDistributedBeforeProjection;
    }

    public BigDecimal getRmdDistributedInProjection() {
        return rmdDistributedInProjection;
    }

    public BigDecimal getExcessRmd() {
        return excessRmd;
    }

    @JsonIgnore
    public BigDecimal getReinvestableExcessRmd() {
        return getExcessRmd();
    }

    public BigDecimal getEndingInvestableAssets() {
        return endingInvestableAssets;
    }

    public BigDecimal getRothConversion() {
        return rothConversion;
    }

    public BigDecimal getRequestedRothConversion() {
        return requestedRothConversion;
    }

    @JsonIgnore
    public BigDecimal getRothConversionShortfall() {
        return requestedRothConversion.subtract(rothConversion);
    }

    public BigDecimal getPrimaryRothConversion() {
        return primaryRothConversion;
    }

    public BigDecimal getSpouseRothConversion() {
        if (spouseRothConversion == null) throw new IllegalStateException("No spouse Roth conversion result exists.");
        return spouseRothConversion;
    }

    @JsonIgnore
    public java.util.Optional<BigDecimal> spouseRothConversion() {
        return java.util.Optional.ofNullable(spouseRothConversion);
    }

    @JsonIgnore
    public BigDecimal getNetCashFlow() {

        return guaranteedIncome
                .subtract(annualExpenses);
    }

    @JsonIgnore
    public BigDecimal getAssetChange() {

        return endingInvestableAssets
                .subtract(beginningInvestableAssets);
    }

    public List<ProjectedAccountSnapshot>
    getEndingAccountSnapshots() {

        return endingAccountSnapshots;
    }

    @JsonIgnore
    public BigDecimal getEndingBalance(
            Account account) {

        Objects.requireNonNull(
                account,
                "Account is required.");

        return endingAccountSnapshots
                .stream()
                .filter(snapshot ->
                        snapshot.getAccount() == account)
                .map(ProjectedAccountSnapshot::getEndingBalance)
                .findFirst()
                .orElseThrow(
                        () -> new IllegalArgumentException(
                                "Account is not part of this projection year."));
    }

//    public BigDecimal getUnallocatedCash() {
//
//
//        return this.getEndingBalance();
//    }

    public BigDecimal getAdjustedGrossIncome() {
        return adjustedGrossIncome;
    }

    public BigDecimal getTaxableSocialSecurity() {
        return taxableSocialSecurity;
    }

    public BigDecimal getFederalTaxableIncome() {
        return federalTaxableIncome;
    }

    public BigDecimal getFederalIncomeTax() {
        return federalIncomeTax;
    }

    public BigDecimal getCombinedEffectiveTaxRate() {
        return combinedEffectiveTaxRate;
    }

    public BigDecimal getTaxFundingWithdrawal() {
        return taxFundingWithdrawal;
    }

    public int getPrimaryPersonAge() {
        return primaryPersonAge;
    }

    @JsonIgnore
    public java.util.Optional<ProductionStateTaxResult> stateTaxCalculation() {
        return java.util.Optional.ofNullable(stateTaxCalculation);
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public java.util.Optional<ArkansasValidationTax> arkansasValidationTax() {
        return java.util.Optional.ofNullable(arkansasValidationTax);
    }

    public List<com.daviddunn.retirementplanner.domain.retirementownership.Spousal401kRollover> spousal401kRollovers() {
        return spousal401kRollovers;
    }

    public List<com.daviddunn.retirementplanner.domain.rmd.Beneficiary401kRmd> beneficiary401kRmds() {
        return beneficiary401kRmds;
    }

    public com.daviddunn.retirementplanner.domain.rmd.BeneficiaryIraRmd beneficiaryIraRmd() {
        return beneficiaryIraRmd;
    }

    public boolean stateLocalTaxesDisabled() {
        return federalOnlyResidence != null;
    }

    public java.util.Optional<BasicEstimatedStateTaxSettlement> basicEstimatedStateTax() {
        return java.util.Optional.ofNullable(basicEstimatedStateTax);
    }

    public StateTaxJurisdiction getStateTaxJurisdiction() {
        if (basicEstimatedStateTax != null) return basicEstimatedStateTax.estimate().assumptions().jurisdiction();
        if (stateLocalTaxesDisabled()) return federalOnlyResidence;
        if (arkansasValidationTax != null) {
            return StateTaxJurisdiction.AR;
        }
        return stateTaxCalculation == null ? StateTaxJurisdiction.MI : stateTaxCalculation.jurisdiction();
    }

    public BigDecimal getStateIncomeTax() {
        return michiganIncomeTax;
    }

    public BigDecimal getMichiganIncomeTax() {
        if (arkansasValidationTax != null) {
            throw new IllegalStateException("Arkansas validation tax has no Michigan amount.");
        }
        return michiganIncomeTax;
    }

    public BigDecimal getMichiganRetirementIncome() {
        return michiganRetirementIncome;
    }

    public BigDecimal getMichiganRetirementDeduction() {
        return michiganRetirementDeduction;
    }

    public BigDecimal getMichiganTaxableIncome() {
        return michiganTaxableIncome;
    }

    public BigDecimal getTotalIncomeTax() {

        return federalIncomeTax.add(
                michiganIncomeTax);
    }

    public BigDecimal getFederalStandardDeduction() {
        return federalStandardDeduction;
    }

    public BigDecimal getAnnualMedicarePremium() {

        return medicarePremiumCalculation
                .totalAnnualMedicarePremium();
    }

    public BigDecimal getMonthlyPartBPremium() {

        return medicarePremiumCalculation
                .monthlyPartBPremium();
    }

    public BigDecimal getMonthlyPartDPremium() {

        return medicarePremiumCalculation
                .monthlyPartDPremium();
    }

    public BigDecimal getModifiedAdjustedGrossIncome() {

        return medicarePremiumCalculation
                .modifiedAdjustedGrossIncome();
    }

    public MedicarePremiumCalculation
    getMedicarePremiumCalculation() {

        return medicarePremiumCalculation;
    }

    public BigDecimal getAnnualPartBPremium() {

        return medicarePremiumCalculation
                .annualPartBPremium();
    }

    public BigDecimal getAnnualPartDPremium() {

        return medicarePremiumCalculation
                .annualPartDPremium();
    }

    public IrmaaBracket getIrmaaBracket() {

        return medicarePremiumCalculation
                .irmaaBracket();
    }

    public String getIrmaaBracketDisplay() {

        if (medicarePremiumCalculation.coveredMedicareParticipants() == 0) {
            return "Not applicable (no covered participants)";
        }

        return medicarePremiumCalculation
                .irmaaBracket()
                .getDisplayRange();
    }

    public BigDecimal getUnallocatedCash() {
        return getEndingRetainedNonQualifiedAssets();
    }

    private static BigDecimal requireNonNegative(
            BigDecimal amount,
            String fieldName) {

        Objects.requireNonNull(amount, fieldName);

        if (amount.signum() < 0) {
            throw new IllegalArgumentException(
                    fieldName + " cannot be negative.");
        }

        return amount;
    }

    public BigDecimal getBeginningRetainedRmdAssets() {
        return getBeginningRetainedNonQualifiedAssets();
    }

    public BigDecimal getRetainedRmdAssetGrowth() {
        return getRetainedNonQualifiedAssetGrowth();
    }

    public BigDecimal getEndingRetainedRmdAssets() {
        return getEndingRetainedNonQualifiedAssets();
    }

    public BigDecimal getBeginningRetainedNonQualifiedAssets() {
        return beginningRetainedNonQualifiedAssets;
    }

    public BigDecimal getRetainedNonQualifiedAssetGrowth() {
        return retainedNonQualifiedAssetGrowth;
    }

    public BigDecimal getEndingRetainedNonQualifiedAssets() {
        return endingRetainedNonQualifiedAssets;
    }

    public HouseholdCashSettlement getHouseholdCashSettlement() {
        return householdCashSettlement;
    }

    public BigDecimal getRetainedHouseholdSurplus() {
        return householdCashSettlement.retainedHouseholdSurplus();
    }

    public BigDecimal getRetainedFromExcessRmd() {
        return householdCashSettlement.retainedFromExcessRmd();
    }

    public BigDecimal getRetainedFromGuaranteedIncome() {
        return householdCashSettlement.retainedFromGuaranteedIncome();
    }

    @com.fasterxml.jackson.annotation.JsonIgnore
    public BigDecimal getRetainedFromTaxFundingSurplus() {
        return householdCashSettlement.retainedFromTaxFundingSurplus();
    }

    public BigDecimal getEstimatedHeirTax() {
        return estimatedHeirTax;
    }

    public BigDecimal getAfterTaxEstateValue() {
        return afterTaxEstateValue;
    }
}
