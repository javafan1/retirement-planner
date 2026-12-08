package com.daviddunn.retirementplanner.domain.tax;

import java.util.Objects;

/** Independent selections. A representable pair does not establish financial admission. */
public record TaxCalculationOptions(StateIncomeTaxMode stateMode, NiitCalculationMode niitMode) {
    public TaxCalculationOptions {
        Objects.requireNonNull(stateMode, "State income tax mode is required.");
        Objects.requireNonNull(niitMode, "NIIT mode is required.");
    }
}
