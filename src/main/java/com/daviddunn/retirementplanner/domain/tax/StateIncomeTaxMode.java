package com.daviddunn.retirementplanner.domain.tax;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;

/** State income-tax selection. Detailed execution depends on jurisdiction and scenario support. */
public enum StateIncomeTaxMode {
    OFF("OFF", "Off"),
    ESTIMATOR("ESTIMATOR", "Estimator"),
    FIFTY_STATES("50_STATES", "Detailed State Calculations");

    private final String wireValue;
    private final String label;

    StateIncomeTaxMode(String wireValue, String label) {
        this.wireValue = wireValue;
        this.label = label;
    }

    @JsonValue
    public String wireValue() {
        return wireValue;
    }

    public String label() {
        return label;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static StateIncomeTaxMode fromWire(String value) {
        Objects.requireNonNull(value, "State income tax mode is required.");
        for (var mode : values()) {
            if (mode.wireValue.equals(value)) {
                return mode;
            }
        }
        throw new IllegalArgumentException("Unknown state income tax mode: " + value);
    }
}
