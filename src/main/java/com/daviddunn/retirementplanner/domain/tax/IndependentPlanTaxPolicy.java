package com.daviddunn.retirementplanner.domain.tax;

import java.util.Objects;

/** Explicit plan choices, independent of application settings. */
public record IndependentPlanTaxPolicy(int version, TaxCalculationOptions options) {
    public IndependentPlanTaxPolicy {
        if (version != 1) throw new IllegalArgumentException("Unsupported independent plan tax policy version.");
        Objects.requireNonNull(options, "Independent plan tax choices required.");
    }

    public void requireFederalNiit() {
        if (options.stateMode() != StateIncomeTaxMode.OFF || options.niitMode() != NiitCalculationMode.ON) {
            throw new UnsupportedOperationException("Only State OFF with NIIT ON is supported by this independent execution policy.");
        }
    }
}
