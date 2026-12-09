package com.daviddunn.retirementplanner.domain.tax;

import java.util.Objects;

/** Explicit plan choices, independent of application settings. */
public record IndependentPlanTaxPolicy(int version, TaxCalculationOptions options) {
    public IndependentPlanTaxPolicy {
        if (version != 1) throw new IllegalArgumentException("Unsupported independent plan tax policy version.");
        Objects.requireNonNull(options, "Independent plan tax choices required.");
    }

    public boolean detailedMichiganRequested() {
        return options.stateMode() == StateIncomeTaxMode.FIFTY_STATES && options.niitMode() == NiitCalculationMode.OFF;
    }

    public void requireSupported(com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction residence) {
        if (detailedMichiganRequested()) {
            if (residence != com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MI) {
                throw new UnsupportedOperationException("Independent detailed state taxation without NIIT supports Michigan only.");
            }
        } else if (options.stateMode() == StateIncomeTaxMode.ESTIMATOR) {
            throw new UnsupportedOperationException(options.niitMode() == NiitCalculationMode.ON
                    ? "The state tax estimator with NIIT on is not supported."
                    : "Use the existing Basic estimator until independent estimator routing is certified.");
        } else if (options.stateMode() == StateIncomeTaxMode.FIFTY_STATES) {
            throw new UnsupportedOperationException("Use the existing Advanced detailed-state path until independent detailed execution with NIIT is certified.");
        } else if (options.niitMode() == NiitCalculationMode.OFF) {
            throw new UnsupportedOperationException("Use the existing federal-only path until independent state and NIIT off routing is certified.");
        } else {
            requireFederalNiit();
        }
    }

    public void requireFederalNiit() {
        if (options.stateMode() != StateIncomeTaxMode.OFF || options.niitMode() != NiitCalculationMode.ON) {
            throw new UnsupportedOperationException("Only State OFF with NIIT ON is supported by this independent execution policy.");
        }
    }
}
