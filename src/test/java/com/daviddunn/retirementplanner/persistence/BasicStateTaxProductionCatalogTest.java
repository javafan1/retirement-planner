package com.daviddunn.retirementplanner.persistence;

import com.daviddunn.retirementplanner.domain.model.BasicStateTaxReferenceCatalog.Field;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.daviddunn.retirementplanner.domain.model.BasicStateTaxReferenceCatalog.Field.*;
import static com.daviddunn.retirementplanner.domain.model.BasicStateTaxReferenceCatalog.RateType.*;
import static com.daviddunn.retirementplanner.domain.model.BasicStateTaxReferenceCatalog.Treatment.*;
import static org.junit.jupiter.api.Assertions.*;

class BasicStateTaxProductionCatalogTest {
    // Independent TY2025 expectations from the official rate schedules and resident instructions
    // identified in the B3 research matrix. Missing rates intentionally require user entry.
    private static final Map<String, String> FLAT_RATES = Map.ofEntries(
            Map.entry("AZ", "2.5"), Map.entry("CO", "4.4"), Map.entry("GA", "5.19"),
            Map.entry("IA", "3.8"), Map.entry("ID", "5.3"), Map.entry("IL", "4.95"),
            Map.entry("IN", "3.0"), Map.entry("KY", "4.0"), Map.entry("LA", "3.0"),
            Map.entry("MI", "4.25"), Map.entry("MS", "4.4"), Map.entry("NC", "4.25"),
            Map.entry("PA", "3.07"), Map.entry("UT", "4.5"));
    private static final Set<String> NO_GENERAL_TAX = Set.of("AK", "FL", "NH", "NV", "SD", "TN", "TX", "WA", "WY");
    private static final Set<String> CONDITIONAL_SOCIAL_SECURITY = Set.of("CO", "CT", "MN", "MT", "NM", "RI", "UT", "VT", "WV");

    @Test
    void productionCatalogCoversAllStatesWithExactReferenceRatesAndSocialSecurityTreatment() throws Exception {
        try (var input = getClass().getResourceAsStream(BasicStateTaxReferenceReader.RESOURCE)) {
            assertNotNull(input, "Production catalog resource");
            var catalog = BasicStateTaxReferenceReader.readProduction(input);
            assertEquals(1, catalog.schemaVersion());
            assertEquals(2025, catalog.referenceTaxYear());
            assertEquals(50, catalog.states().size());
            assertEquals(Arrays.stream(StateTaxJurisdiction.values()).map(Enum::name).sorted().toList(),
                    catalog.states().stream().map(entry -> entry.code().name()).toList());
            assertThrows(UnsupportedOperationException.class, () -> catalog.states().clear());
            for (var jurisdiction : StateTaxJurisdiction.values()) {
                var entry = catalog.lookup(jurisdiction).orElseThrow();
                var code = jurisdiction.name();
                assertEquals(entry, catalog.lookup(jurisdiction).orElseThrow());
                assertEquals(jurisdiction.displayName(), entry.displayName());
                assertEquals(2025, entry.referenceTaxYear());
                assertTrue(entry.officialReferences().stream().allMatch(source -> source.url().startsWith("https://")), code);
                var covered = EnumSet.noneOf(Field.class);
                entry.officialReferences().forEach(source -> covered.addAll(source.covers()));
                assertTrue(covered.containsAll(entry.suggestions().keySet()), code);
                assertThrows(UnsupportedOperationException.class, () -> entry.suggestions().clear());

                if (NO_GENERAL_TAX.contains(code)) {
                    assertFalse(entry.incomeTaxApplies(), code);
                    assertEquals(NO_INDIVIDUAL_INCOME_TAX, entry.rate().type(), code);
                    assertEquals(EnumSet.allOf(Field.class),
                            entry.suggestions().keySet(), code);
                    assertTrue(entry.suggestions().values().stream().allMatch(value -> value.signum() == 0), code);
                } else {
                    assertTrue(entry.incomeTaxApplies(), code);
                    assertTrue(entry.requiredReviewFields().containsAll(List.of(RATE, DEDUCTION)), code);
                    assertNull(entry.deduction().suggestedAmount(), code);
                    var expectedRate = FLAT_RATES.get(code);
                    if (expectedRate == null) {
                        assertEquals(USER_ENTRY_REQUIRED, entry.rate().type(), code);
                        assertNull(entry.rate().suggestedPercent(), code);
                    } else {
                        assertEquals(FLAT_STATUTORY_RATE, entry.rate().type(), code);
                        assertEquals(0, new BigDecimal(expectedRate).compareTo(entry.rate().suggestedPercent()), code);
                    }
                    for (var field : List.of(PENSION_ANNUITY, PRETAX_DISTRIBUTIONS, ROTH_CONVERSIONS)) {
                        assertFalse(entry.suggestions().containsKey(field), code + " " + field);
                        assertTrue(entry.requiredReviewFields().contains(field), code + " " + field);
                    }
                }
                if (CONDITIONAL_SOCIAL_SECURITY.contains(code)) {
                    assertEquals(CONDITIONAL, entry.socialSecurity().treatment(), code);
                    assertNull(entry.socialSecurity().suggestedInclusionPercent(), code);
                    assertTrue(entry.requiredReviewFields().contains(SOCIAL_SECURITY), code);
                } else {
                    assertEquals(EXCLUDED, entry.socialSecurity().treatment(), code);
                    assertEquals(BigDecimal.ZERO, entry.socialSecurity().suggestedInclusionPercent(), code);
                }
            }
        }
    }

}
