package com.daviddunn.retirementplanner.domain.tax;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Objects;

/** Federal NIIT selection. OFF means NIIT is not modeled; ON requests guarded NIIT execution. */
public enum NiitCalculationMode {
    OFF("OFF"),
    ON("ON");

    private final String wireValue;

    NiitCalculationMode(String wireValue) {
        this.wireValue = wireValue;
    }

    @JsonValue
    public String wireValue() {
        return wireValue;
    }

    @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
    public static NiitCalculationMode fromWire(String value) {
        Objects.requireNonNull(value, "NIIT mode is required.");
        for (var mode : values()) {
            if (mode.wireValue.equals(value)) {
                return mode;
            }
        }
        throw new IllegalArgumentException("Unknown NIIT mode: " + value);
    }
}
