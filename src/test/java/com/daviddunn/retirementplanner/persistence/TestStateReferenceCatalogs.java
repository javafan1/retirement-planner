package com.daviddunn.retirementplanner.persistence;

import com.daviddunn.retirementplanner.domain.model.BasicStateTaxReferenceCatalog;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public final class TestStateReferenceCatalogs {
    private TestStateReferenceCatalogs() { }

    public static String representativeJson() throws IOException {
        try (var input = TestStateReferenceCatalogs.class.getResourceAsStream("/state-est-b2/representative-catalog.json")) {
            return new String(input.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    public static BasicStateTaxReferenceCatalog representative(String json) throws IOException {
        return BasicStateTaxReferenceReader.readRepresentative(bytes(json));
    }

    static ByteArrayInputStream bytes(String json) {
        return new ByteArrayInputStream(json.getBytes(StandardCharsets.UTF_8));
    }
}
