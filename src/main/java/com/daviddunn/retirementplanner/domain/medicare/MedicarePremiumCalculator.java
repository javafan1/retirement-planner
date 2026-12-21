package com.daviddunn.retirementplanner.domain.medicare;

import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.rules.GovernmentRules;
import com.daviddunn.retirementplanner.domain.rules.IrmaaBracket;
import com.daviddunn.retirementplanner.domain.tax.FederalTaxCalculation;

import java.math.BigDecimal;
import java.util.Objects;

public final class MedicarePremiumCalculator {

    public static void requireSupportedFilingStatus(FilingStatus status) {
        Objects.requireNonNull(status, "Filing status is required.");
        if (status != FilingStatus.SINGLE && status != FilingStatus.MARRIED_FILING_JOINTLY) {
            throw new UnsupportedOperationException(
                    "Medicare IRMAA rules are unavailable for " + status
                            + ". Projections support Single and Married Filing Jointly only.");
        }
    }

    private static final BigDecimal
            MONTHS_PER_YEAR =
            BigDecimal.valueOf(12);

    public MedicarePremiumCalculation calculate(

            FederalTaxCalculation federalTaxCalculation,

            FilingStatus filingStatus,

            GovernmentRules governmentRules,

            int coveredIndividuals) {

        Objects.requireNonNull(
                federalTaxCalculation,
                "Federal tax calculation is required.");

        requireSupportedFilingStatus(filingStatus);

        Objects.requireNonNull(
                governmentRules,
                "Government rules are required.");

        if (coveredIndividuals < 0) {
            throw new IllegalArgumentException(
                    "Covered individuals cannot be negative.");
        }

        BigDecimal modifiedAdjustedGrossIncome =
                federalTaxCalculation
                        .getAdjustedGrossIncome();

        if (coveredIndividuals == 0) {
            // Retain the income range for reporting if available. No rate or funding is needed.
            var range = governmentRules.getIrmaaRules().findBracket(filingStatus, modifiedAdjustedGrossIncome);
            var zero = BigDecimal.ZERO.setScale(2);
            return new MedicarePremiumCalculation(modifiedAdjustedGrossIncome, range.orElse(null),
                    0, zero, zero, zero, zero, zero);
        }

        IrmaaBracket bracket =
                governmentRules
                        .getIrmaaRules()
                        .getBracket(
                                filingStatus,
                                modifiedAdjustedGrossIncome);

        BigDecimal participantCount =
                BigDecimal.valueOf(coveredIndividuals);

        BigDecimal monthlyPartBPremium =
                bracket.getMonthlyPartBPremium()
                        .multiply(participantCount);

        BigDecimal annualPartBPremium =
                monthlyPartBPremium
                        .multiply(MONTHS_PER_YEAR);

        BigDecimal monthlyPartDPremium =
                bracket.getMonthlyPartDPremium()
                        .multiply(participantCount);

        BigDecimal annualPartDPremium =
                monthlyPartDPremium
                        .multiply(MONTHS_PER_YEAR);

        BigDecimal totalAnnualMedicarePremium =
                annualPartBPremium.add(
                        annualPartDPremium);

        return new MedicarePremiumCalculation(
                modifiedAdjustedGrossIncome,
                bracket,
                participantCount.intValue(),
                monthlyPartBPremium,
                annualPartBPremium,
                monthlyPartDPremium,
                annualPartDPremium,
                totalAnnualMedicarePremium);
    }
}
