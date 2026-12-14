package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/** Bounded domestic standard-deduction evidence, not a complete Form 8960. */
public record NetInvestmentIncomeTaxCalculation(String model, FilingStatus filingStatus,
        BigDecimal magi, BigDecimal taxableAnnuities, BigDecimal taxableInterest,
        BigDecimal deductions, BigDecimal magiAdjustment, BigDecimal threshold, BigDecimal rate, BigDecimal tax,
        @com.fasterxml.jackson.annotation.JsonIgnore FrozenNiitRules frozenRules,
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        BoundedNiitAuthority.Exclusions boundedExclusions) {
    public static final String MODEL = "DOMESTIC_RECOGNIZED_INVESTMENT_INCOME_1411_V1";
    @com.fasterxml.jackson.annotation.JsonCreator
    public NetInvestmentIncomeTaxCalculation(
            @com.fasterxml.jackson.annotation.JsonProperty("model") String model,
            @com.fasterxml.jackson.annotation.JsonProperty("filingStatus") FilingStatus filingStatus,
            @com.fasterxml.jackson.annotation.JsonProperty("magi") BigDecimal magi,
            @com.fasterxml.jackson.annotation.JsonProperty("taxableAnnuities") BigDecimal taxableAnnuities,
            @com.fasterxml.jackson.annotation.JsonProperty("taxableInterest") BigDecimal taxableInterest,
            @com.fasterxml.jackson.annotation.JsonProperty("deductions") BigDecimal deductions,
            @com.fasterxml.jackson.annotation.JsonProperty("magiAdjustment") BigDecimal magiAdjustment,
            @com.fasterxml.jackson.annotation.JsonProperty("threshold") BigDecimal threshold,
            @com.fasterxml.jackson.annotation.JsonProperty("rate") BigDecimal rate,
            @com.fasterxml.jackson.annotation.JsonProperty("tax") BigDecimal tax) {
        this(model, filingStatus, magi, taxableAnnuities, taxableInterest, deductions, magiAdjustment, threshold, rate, tax, null);
    }

    public NetInvestmentIncomeTaxCalculation(String model, FilingStatus filingStatus,
            BigDecimal magi, BigDecimal taxableAnnuities, BigDecimal taxableInterest, BigDecimal deductions,
            BigDecimal magiAdjustment, BigDecimal threshold, BigDecimal rate, BigDecimal tax, FrozenNiitRules frozenRules) {
        this(model, filingStatus, magi, taxableAnnuities, taxableInterest, deductions, magiAdjustment, threshold, rate, tax,
                frozenRules, null);
    }

    NetInvestmentIncomeTaxCalculation withBoundedExclusions(BoundedNiitAuthority.Exclusions exclusions) {
        return new NetInvestmentIncomeTaxCalculation(model, filingStatus, magi, taxableAnnuities, taxableInterest,
                deductions, magiAdjustment, threshold, rate, tax, frozenRules, Objects.requireNonNull(exclusions));
    }

    public NetInvestmentIncomeTaxCalculation {
        Objects.requireNonNull(filingStatus);
        for (var value : new BigDecimal[]{magi, taxableAnnuities, taxableInterest, deductions, magiAdjustment, threshold, rate, tax}) {
            Objects.requireNonNull(value);
            if (value.signum() < 0 || value.precision() > 4096 || value.scale() < -1024 || value.scale() > 4096)
                throw new IllegalArgumentException("Invalid NIIT amount.");
        }
        if (!MODEL.equals(model) || boundedExclusions != null && frozenRules == null
                || deductions.signum() != 0 || magiAdjustment.signum() != 0
                || threshold.compareTo(frozenRules == null ? NetInvestmentIncomeTaxRules.threshold(filingStatus) : frozenRules.threshold(filingStatus)) != 0
                || rate.compareTo(frozenRules == null ? NetInvestmentIncomeTaxRules.rate() : frozenRules.rate()) != 0
                || tax.compareTo(taxableAnnuities.add(taxableInterest).min(magi.subtract(threshold).max(BigDecimal.ZERO))
                    .multiply(rate).setScale(2, RoundingMode.HALF_UP)) != 0)
            throw new IllegalArgumentException("Unsupported or inconsistent NIIT evidence.");
    }
}
