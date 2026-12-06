package com.daviddunn.retirementplanner.persistence;

import com.daviddunn.retirementplanner.domain.model.BasicStateTaxReferenceCatalog.Field;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.io.IOException;
import java.math.BigDecimal;

import static com.daviddunn.retirementplanner.persistence.TestStateReferenceCatalogs.*;
import static org.junit.jupiter.api.Assertions.*;

class BasicStateTaxReferenceReaderTest {
    @Test
    void parsesExactDecimalsAndProvidesImmutableRepeatableResidenceLookup() throws Exception {
        var catalog = representative(representativeJson());
        var michigan = catalog.lookup(StateTaxJurisdiction.MI).orElseThrow();
        assertEquals(new BigDecimal("4.1250"), michigan.suggestions().get(Field.RATE));
        assertEquals(BigDecimal.ZERO, michigan.suggestions().get(Field.SOCIAL_SECURITY));
        assertFalse(michigan.suggestions().containsKey(Field.PENSION_ANNUITY));
        assertFalse(michigan.suggestions().containsKey(Field.ROTH_CONVERSIONS));
        assertTrue(michigan.requiredReviewFields().contains(Field.PRETAX_DISTRIBUTIONS));
        assertSame(michigan, catalog.lookup(StateTaxJurisdiction.MI).orElseThrow());
        assertTrue(catalog.lookup(StateTaxJurisdiction.WA).isEmpty());
        assertThrows(UnsupportedOperationException.class, () -> catalog.states().clear());
        assertThrows(UnsupportedOperationException.class, () -> michigan.requiredReviewFields().clear());
        assertThrows(UnsupportedOperationException.class, () -> michigan.officialReferences().getFirst().covers().clear());
        assertThrows(UnsupportedOperationException.class, () -> michigan.suggestions().clear());
    }

    @ParameterizedTest
    @CsvSource(delimiter = '|', value = {
            "'\"schemaVersion\": 1'|'\"schemaVersion\": 2'",
            "'\"schemaVersion\": 1'|'\"schemaVersion\": \"1\"'",
            "'\"schemaVersion\": 1'|'\"schemaVersion\": 1, \"schemaVersion\": 1'",
            "'\"schemaVersion\": 1'|'\"schemaVersion\": 1, \"unknown\": true'",
            "'\"schemaVersion\": 1'|'\"schemaVersion\": 1, \"description\": false'",
            "'\"referenceTaxYear\": 2025'|'\"referenceTaxYear\": 1899'",
            "'2026-10-02'|'2026-02-30'",
            "'2026-10-01'|'2026-11-01'",
            "'https://reference.invalid/MI'|'http://reference.invalid/MI'",
            "'https://reference.invalid/MI'|'https://user@reference.invalid/MI'",
            "'https://reference.invalid/MI'|'relative/path'",
            "'https://reference.invalid/MI'|'75'",
            "'\"code\": \"MI\"'|'\"code\": \"DC\"'",
            "'\"code\": \"MI\"'|'\"code\": \"FL\"'",
            "'\"displayName\": \"Michigan\"'|'\"displayName\": 42'",
            "'\"rateMethodology\": \"Synthetic test values. No legal reference data.\",'|''",
            "'\"suggestedPercent\": 4.1250'|'\"suggestedPercent\": 20.001'",
            "'\"suggestedPercent\": 4.1250'|'\"suggestedPercent\": -0.001'",
            "'\"suggestedPercent\": 4.1250'|'\"suggestedPercent\": \"4.1250\"'",
            "'\"suggestedInclusionPercent\": 0'|'\"suggestedInclusionPercent\": 101'",
            "'\"suggestedInclusionPercent\": null'|'\"suggestedInclusionPercent\": 50'",
            "'\"confidence\": \"OFFICIAL_CONDITIONAL\"'|'\"confidence\": \"INSUFFICIENT_EVIDENCE\"'",
            "'\"confidence\": \"OFFICIAL_CONDITIONAL\"'|'\"confidence\": \"ESTIMATE\"'",
            "'\"conditionalRules\": true'|'\"conditionalRules\": false'",
            "'\"incomeTaxApplies\": false'|'\"incomeTaxApplies\": true'",
            "'\"incomeTaxApplies\": false'|'\"incomeTaxApplies\": null'",
            "'\"SOCIAL_SECURITY\"'|'\"SOCIAL_SECURITY\", \"SOCIAL_SECURITY\"'",
            "'\"ROTH_CONVERSIONS\"'|'\"TAKE_HOME_PAY\"'"
    })
    void rejectsMalformedOrUnsafeReference(String oldText, String replacement) throws Exception {
        String original = representativeJson();
        assertTrue(original.contains(oldText));
        String changed = original.replaceFirst(java.util.regex.Pattern.quote(oldText),
                java.util.regex.Matcher.quoteReplacement(replacement == null ? "" : replacement));
        assertThrows(IOException.class, () -> representative(changed));
    }

    @Test
    void productionRejectsPartialAndDuplicatesAndAcceptsTheExactStateSet() throws Exception {
        String partial = representativeJson();
        assertThrows(IOException.class, () -> BasicStateTaxReferenceReader.readProduction(bytes(partial)));
        var mapper = new ObjectMapper();
        var json = (ObjectNode) mapper.readTree(partial);
        var array = json.putArray("states");
        // Structural completeness only. All values in this generated catalog are unresolved test data.
        var example = (ObjectNode) mapper.readTree(partial).get("states").get(2);
        ((ObjectNode) example.get("socialSecurity")).put("treatment", "NOT_VERIFIED")
                .putNull("suggestedInclusionPercent").put("requiresUserReview", true);
        example.put("confidence", "INSUFFICIENT_EVIDENCE");
        example.withArray("requiredReviewFields").add("SOCIAL_SECURITY");
        for (var state : StateTaxJurisdiction.values()) {
            array.add(example.deepCopy().put("code", state.name()).put("displayName", state.displayName()));
        }
        assertEquals(50, BasicStateTaxReferenceReader.readProduction(bytes(json.toString())).states().size());
        array.set(1, array.get(0).deepCopy());
        assertThrows(IOException.class, () -> BasicStateTaxReferenceReader.readProduction(bytes(json.toString())));
    }

    @Test
    void bundledCatalogPassesTheProductionGate() {
        var result = BasicStateTaxReferenceReader.loadBundled();
        assertEquals(50, result.catalog().orElseThrow(() -> new AssertionError(result.diagnostic())).states().size());
        assertTrue(result.diagnostic().isEmpty());
    }
}
