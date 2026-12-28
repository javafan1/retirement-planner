package com.daviddunn.retirementplanner.domain.tax;

/** Unsupported tax evidence must abort an analysis, never become portfolio failure. */
public final class NiitUnsupportedInputException extends UnsupportedOperationException {
    public NiitUnsupportedInputException(String detail) {
        this("This annuity-enabled calculation cannot establish complete NIIT treatment: ", detail);
    }

    static NiitUnsupportedInputException pension(String detail) {
        return new NiitUnsupportedInputException("Cannot establish pension treatment for NIIT. ", detail);
    }

    private NiitUnsupportedInputException(String prefix, String detail) {
        super(prefix + detail + " Original inputs and previous results are preserved.");
    }
}
