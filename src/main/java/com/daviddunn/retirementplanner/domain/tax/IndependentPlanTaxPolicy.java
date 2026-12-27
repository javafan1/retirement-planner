package com.daviddunn.retirementplanner.domain.tax;

import java.util.Objects;

/** Explicit plan choices, independent of application settings. */
public record IndependentPlanTaxPolicy(int version, TaxCalculationOptions options) {
    public IndependentPlanTaxPolicy {
        if (version != 1) throw new IllegalArgumentException("Unsupported independent plan tax policy version.");
        Objects.requireNonNull(options, "Independent plan tax choices required.");
    }

    public boolean federalOnlyWithoutNiit() {
        return options.stateMode() == StateIncomeTaxMode.OFF && options.niitMode() == NiitCalculationMode.OFF;
    }

    public boolean estimatorWithoutNiit() {
        return options.stateMode() == StateIncomeTaxMode.ESTIMATOR && options.niitMode() == NiitCalculationMode.OFF;
    }

    public boolean detailedMichiganRequested() {
        return options.stateMode() == StateIncomeTaxMode.FIFTY_STATES && options.niitMode() == NiitCalculationMode.OFF;
    }

    public void requireSupported(com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction residence) {
        if (options.stateMode() == StateIncomeTaxMode.FIFTY_STATES) {
            if (residence != com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MI) {
                throw new UnsupportedOperationException("Independent detailed state taxation supports Michigan only.");
            }
        } else if (options.stateMode() == StateIncomeTaxMode.ESTIMATOR && options.niitMode() == NiitCalculationMode.ON) {
            throw new UnsupportedOperationException("The state tax estimator with NIIT on is not supported.");
        }
    }

    public void requireFederalNiit() {
        if (options.stateMode() != StateIncomeTaxMode.OFF || options.niitMode() != NiitCalculationMode.ON) {
            throw new UnsupportedOperationException("Only State OFF with NIIT ON is supported by this independent execution policy.");
        }
    }
}
