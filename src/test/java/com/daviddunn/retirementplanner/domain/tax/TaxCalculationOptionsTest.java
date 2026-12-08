package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.projection.NonqualifiedAnnuityFinancialTest;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.HashSet;
import java.util.List;

import static com.daviddunn.retirementplanner.domain.tax.LegacyTaxPolicyCompatibility.Source.FRESH_CONFIGURATION;
import static com.daviddunn.retirementplanner.domain.tax.LegacyTaxPolicyCompatibility.Source.HISTORICAL_EXECUTION;
import static org.junit.jupiter.api.Assertions.*;

class TaxCalculationOptionsTest {
    private final ObjectMapper mapper = new ObjectMapper();

    @ParameterizedTest
    @CsvSource({
            "OFF, OFF, Off",
            "ESTIMATOR, ESTIMATOR, Estimator",
            "FIFTY_STATES, 50_STATES, Detailed State Calculations"
    })
    void stateModeUsesStableWireValueAndSeparateLabel(StateIncomeTaxMode mode, String wire, String label)
            throws Exception {
        assertEquals(wire, mode.wireValue());
        assertEquals(label, mode.label());
        assertSame(mode, StateIncomeTaxMode.fromWire(wire));
        assertEquals("\"" + wire + "\"", mapper.writeValueAsString(mode));
        assertSame(mode, mapper.readValue("\"" + wire + "\"", StateIncomeTaxMode.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"OFF", "ON"})
    void niitModeUsesStableWireValue(String wire) throws Exception {
        var mode = NiitCalculationMode.valueOf(wire);
        assertEquals(wire, mode.wireValue());
        assertSame(mode, NiitCalculationMode.fromWire(wire));
        assertEquals("\"" + wire + "\"", mapper.writeValueAsString(mode));
        assertSame(mode, mapper.readValue("\"" + wire + "\"", NiitCalculationMode.class));
    }

    @ParameterizedTest
    @ValueSource(strings = {"ADVANCED", "BASIC", "DETAILED", "FIFTY_STATES", "0", "off", " OFF", ""})
    void rejectsUnknownWireValues(String invalid) throws Exception {
        assertThrows(IllegalArgumentException.class, () -> StateIncomeTaxMode.fromWire(invalid));
        assertThrows(IllegalArgumentException.class, () -> NiitCalculationMode.fromWire(invalid));
        String json = mapper.writeValueAsString(invalid);
        assertThrows(JsonProcessingException.class, () -> mapper.readValue(json, StateIncomeTaxMode.class));
        assertThrows(JsonProcessingException.class, () -> mapper.readValue(json, NiitCalculationMode.class));
    }

    @Test
    void rejectsMissingChoicesAndOrdinalValues() {
        assertThrows(NullPointerException.class, () -> StateIncomeTaxMode.fromWire(null));
        assertThrows(NullPointerException.class, () -> NiitCalculationMode.fromWire(null));
        assertThrows(NullPointerException.class, () -> new TaxCalculationOptions(null, NiitCalculationMode.OFF));
        assertThrows(NullPointerException.class, () -> new TaxCalculationOptions(StateIncomeTaxMode.OFF, null));
        for (String json : List.of("{}", "{\"stateMode\":\"OFF\"}", "{\"niitMode\":\"ON\"}",
                "{\"stateMode\":null,\"niitMode\":\"OFF\"}", "{\"stateMode\":\"OFF\",\"niitMode\":null}",
                "{\"stateMode\":0,\"niitMode\":\"OFF\"}", "{\"stateMode\":\"OFF\",\"niitMode\":1}")) {
            assertThrows(JsonProcessingException.class, () -> mapper.readValue(json, TaxCalculationOptions.class), json);
        }
    }

    @Test
    void allSixPairsAreIndependentValues() throws Exception {
        var seen = new HashSet<TaxCalculationOptions>();
        for (var state : StateIncomeTaxMode.values()) {
            for (var niit : NiitCalculationMode.values()) {
                var options = new TaxCalculationOptions(state, niit);
                assertSame(state, options.stateMode());
                assertSame(niit, options.niitMode());
                var roundTrip = mapper.readValue(mapper.writeValueAsString(options), TaxCalculationOptions.class);
                assertEquals(options, roundTrip);
                assertEquals(options.hashCode(), roundTrip.hashCode());
                assertTrue(seen.add(options));
            }
        }
        assertEquals(6, seen.size());
    }

    @ParameterizedTest
    @CsvSource({
            "BASIC, false, OFF, OFF",
            "BASIC, true, ESTIMATOR, OFF",
            "ADVANCED, false, OFF, ON",
            "ADVANCED, true, FIFTY_STATES, ON"
    })
    void describesExplicitFreshIntent(FinancialCalculationMode legacy, boolean stateEnabled,
            StateIncomeTaxMode state, NiitCalculationMode niit) {
        var result = assertInstanceOf(LegacyTaxPolicyCompatibility.ConfiguredIntent.class,
                LegacyTaxPolicyCompatibility.interpret(FRESH_CONFIGURATION, legacy, stateEnabled));
        assertEquals(new TaxCalculationOptions(state, niit), result.options());
    }

    @Test
    void missingModeRemainsAmbiguousRegardlessOfLegacyAnnuityInference() {
        var plan = NonqualifiedAnnuityFinancialTest.fixture(true);
        var benefits = plan.getConditionalBenefits();
        assertTrue(FinancialCalculationPolicy.modelsNiit(plan));
        assertSame(LegacyTaxPolicyCompatibility.Unresolved.AMBIGUOUS_LEGACY_MODE,
                LegacyTaxPolicyCompatibility.interpret(FRESH_CONFIGURATION, plan.getFinancialCalculationMode(), true));
        assertNull(plan.getFinancialCalculationMode());
        assertEquals(benefits, plan.getConditionalBenefits());

        plan.setConditionalBenefits(List.of());
        assertFalse(FinancialCalculationPolicy.modelsNiit(plan));
        assertSame(LegacyTaxPolicyCompatibility.Unresolved.AMBIGUOUS_LEGACY_MODE,
                LegacyTaxPolicyCompatibility.interpret(FRESH_CONFIGURATION, plan.getFinancialCalculationMode(), false));
        assertNull(plan.getFinancialCalculationMode());
    }

    @Test
    void historicalRequestsDeferToOriginalEvidenceRegardlessOfEditableSettings() {
        for (var mode : FinancialCalculationMode.values()) {
            for (boolean stateEnabled : new boolean[]{false, true}) {
                assertSame(LegacyTaxPolicyCompatibility.Unresolved.HISTORICAL_EVIDENCE_REQUIRED,
                        LegacyTaxPolicyCompatibility.interpret(HISTORICAL_EXECUTION, mode, stateEnabled));
            }
        }
        assertSame(LegacyTaxPolicyCompatibility.Unresolved.HISTORICAL_EVIDENCE_REQUIRED,
                LegacyTaxPolicyCompatibility.interpret(HISTORICAL_EXECUTION, null, null));
    }

    @Test
    void incompletePreferenceAndInvalidSourceDoNotDefault() {
        assertSame(LegacyTaxPolicyCompatibility.Unresolved.MISSING_STATE_TAX_PREFERENCE,
                LegacyTaxPolicyCompatibility.interpret(FRESH_CONFIGURATION, FinancialCalculationMode.BASIC, null));
        assertThrows(NullPointerException.class,
                () -> LegacyTaxPolicyCompatibility.interpret(null, FinancialCalculationMode.BASIC, true));
    }
}
