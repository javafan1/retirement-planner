package com.daviddunn.retirementplanner.domain.tax.state;

public interface StateIncomeTaxCalculator {
    /** Admission only. Annual calculations must still qualify the actual recipient and each receipt. */
    enum RetirementCoverage {
        NONE, DIRECT_SPOUSAL_IRA, MIXED_RETIREMENT;

        boolean supports(com.daviddunn.retirementplanner.domain.projection.DetailedRetirementProfile profile) {
            return switch (profile) {
                case ORDINARY_SEP, EXPANDED_SUCCESSION -> this == MIXED_RETIREMENT;
                case IRA_SUCCESSION, DIRECT_IRA, DIRECT_IRA_DEATH_YEAR, SCHEDULED_ORIGINAL_ROTH_IRA ->
                        this == DIRECT_SPOUSAL_IRA || this == MIXED_RETIREMENT;
            };
        }
    }

    default RetirementCoverage retirementCoverage() {
        return RetirementCoverage.NONE;
    }

    ProductionStateTaxResult calculate(StateTaxCalculationRequest request);
}
