package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;

import java.util.Objects;

/** Describes explicitly configured fresh legacy intent. Historical execution retains its original authority. */
public final class LegacyTaxPolicyCompatibility {
    private LegacyTaxPolicyCompatibility() { }

    public enum Source {
        FRESH_CONFIGURATION,
        HISTORICAL_EXECUTION
    }

    public sealed interface Interpretation permits ConfiguredIntent, Unresolved { }

    public record ConfiguredIntent(TaxCalculationOptions options) implements Interpretation {
        public ConfiguredIntent {
            Objects.requireNonNull(options);
        }
    }

    public enum Unresolved implements Interpretation {
        HISTORICAL_EVIDENCE_REQUIRED,
        AMBIGUOUS_LEGACY_MODE,
        MISSING_STATE_TAX_PREFERENCE
    }

    /**
     * Takes captured values only. A missing preference or mode is never replaced with a default.
     * Historical requests ignore both editable values and defer to the legacy historical reader.
     */
    public static Interpretation interpret(Source source, FinancialCalculationMode legacyMode,
            Boolean stateTaxesEnabled) {
        Objects.requireNonNull(source, "Legacy policy source is required.");
        if (source == Source.HISTORICAL_EXECUTION) {
            return Unresolved.HISTORICAL_EVIDENCE_REQUIRED;
        }
        if (legacyMode == null) {
            return Unresolved.AMBIGUOUS_LEGACY_MODE;
        }
        if (stateTaxesEnabled == null) {
            return Unresolved.MISSING_STATE_TAX_PREFERENCE;
        }
        return switch (legacyMode) {
            case BASIC -> configured(stateTaxesEnabled ? StateIncomeTaxMode.ESTIMATOR : StateIncomeTaxMode.OFF,
                    NiitCalculationMode.OFF);
            case ADVANCED -> configured(stateTaxesEnabled ? StateIncomeTaxMode.FIFTY_STATES : StateIncomeTaxMode.OFF,
                    NiitCalculationMode.ON);
        };
    }

    private static ConfiguredIntent configured(StateIncomeTaxMode stateMode, NiitCalculationMode niitMode) {
        return new ConfiguredIntent(new TaxCalculationOptions(stateMode, niitMode));
    }
}
