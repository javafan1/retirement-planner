package com.daviddunn.retirementplanner.domain.tax;

/** A refused Basic estimate. Messages describe the evidence failure without receipt details. */
public final class BasicStateTaxEvaluationException extends IllegalArgumentException {
    public enum Reason {
        UNACCEPTED_CONFIGURATION, RESIDENCE_MISMATCH, UNSUPPORTED_CONFIGURATION_VERSION,
        MISSING_FEDERAL_EVIDENCE, DUPLICATE_RECEIPT, UNSUPPORTED_SOURCE, UNSUPPORTED_ANNUITY,
        INCONSISTENT_EVIDENCE, UNRECONCILED_AGI, INVALID_YEAR, INVALID_INFLATION, INVALID_AMOUNT,
        PRECISION_LIMIT
    }

    private final Reason reason;

    BasicStateTaxEvaluationException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public Reason reason() {
        return reason;
    }
}
