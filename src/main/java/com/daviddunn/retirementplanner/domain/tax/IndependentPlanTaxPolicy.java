package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;

import java.util.Objects;

/** Explicit plan choices, independent of application settings. */
public record IndependentPlanTaxPolicy(int version, TaxCalculationOptions options) {
    public static final String MICHIGAN_PROFILE_ONLY = "Independent detailed state taxation supports Michigan only.";

    public IndependentPlanTaxPolicy {
        if (version != 1) throw new IllegalArgumentException("Unsupported independent plan tax policy version.");
        Objects.requireNonNull(options, "Independent plan tax choices required.");
    }

    public boolean federalOnlyWithoutNiit() {
        return options.stateMode() == StateIncomeTaxMode.OFF && options.niitMode() == NiitCalculationMode.OFF;
    }

    public boolean estimatorRequested() {
        return options.stateMode() == StateIncomeTaxMode.ESTIMATOR;
    }

    public boolean estimatorWithoutNiit() {
        return options.stateMode() == StateIncomeTaxMode.ESTIMATOR && options.niitMode() == NiitCalculationMode.OFF;
    }

    public boolean detailedRequested() {
        return options.stateMode() == StateIncomeTaxMode.FIFTY_STATES;
    }

    public boolean detailedWithoutNiit() {
        return options.stateMode() == StateIncomeTaxMode.FIFTY_STATES && options.niitMode() == NiitCalculationMode.OFF;
    }

    /** Jurisdiction check only. The detailed worker also checks the actual household and source inventory. */
    public void requireSupported(StateTaxJurisdiction residence) {
        if (options.stateMode() != StateIncomeTaxMode.FIFTY_STATES || residence == StateTaxJurisdiction.MI) return;
        if (!residence.productionAdmitted() || residence == StateTaxJurisdiction.AR) {
            throw new UnsupportedOperationException(MICHIGAN_PROFILE_ONLY);
        }
    }

    public void requireFederalNiit() {
        if (options.stateMode() != StateIncomeTaxMode.OFF || options.niitMode() != NiitCalculationMode.ON) {
            throw new UnsupportedOperationException("Only State OFF with NIIT ON is supported by this independent execution policy.");
        }
    }
}
