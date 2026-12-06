package com.daviddunn.retirementplanner.persistence;

import com.daviddunn.retirementplanner.domain.model.BasicStateTaxReferenceCatalog;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.StreamReadConstraints;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.cfg.CoercionAction;
import com.fasterxml.jackson.databind.cfg.CoercionInputShape;
import com.fasterxml.jackson.databind.type.LogicalType;

import java.io.IOException;
import java.io.InputStream;
import java.util.Objects;
import java.util.Optional;

/** Strict local reader for optional Basic editor reference data. No network access. */
public final class BasicStateTaxReferenceReader {
    public static final String RESOURCE = "/tax/basic-state-estimator-defaults.json";
    private static final int MAX_BYTES = 512 * 1024;
    private static final ObjectMapper JSON = createMapper();

    private BasicStateTaxReferenceReader() { }

    public record Availability(Optional<BasicStateTaxReferenceCatalog> catalog, String diagnostic) {
        public Availability {
            Objects.requireNonNull(catalog);
            Objects.requireNonNull(diagnostic);
            if (catalog.isPresent() != diagnostic.isEmpty()) {
                throw new IllegalArgumentException("Reference availability requires either a catalog or a diagnostic.");
            }
        }
    }

    public static Availability loadBundled() {
        try (var input = BasicStateTaxReferenceReader.class.getResourceAsStream(RESOURCE)) {
            if (input == null) {
                return new Availability(Optional.empty(), "State reference catalog unavailable. Enter planning values manually.");
            }
            return new Availability(Optional.of(readProduction(input)), "");
        } catch (IOException failure) {
            return new Availability(Optional.empty(), "State reference catalog could not be validated. Enter planning values manually.");
        }
    }

    public static BasicStateTaxReferenceCatalog readProduction(InputStream input) throws IOException {
        var catalog = readRepresentative(input);
        if (catalog.states().size() != 50 || StateTaxJurisdiction.values().length != 50
                || java.util.Arrays.stream(StateTaxJurisdiction.values()).anyMatch(state -> catalog.lookup(state).isEmpty())) {
            throw new IOException("Production state reference catalog requires exactly the 50 supported state identities.");
        }
        return catalog;
    }

    /** Package-scoped fixture reader. The bundled path always runs the production completeness gate. */
    static BasicStateTaxReferenceCatalog readRepresentative(InputStream input) throws IOException {
        var bytes = Objects.requireNonNull(input).readNBytes(MAX_BYTES + 1);
        if (bytes.length > MAX_BYTES) throw new IOException("State reference catalog exceeds the resource size limit.");
        var catalog = JSON.readValue(bytes, BasicStateTaxReferenceCatalog.class);
        if (catalog == null) throw new IOException("State reference catalog must be an object.");
        return catalog;
    }

    private static ObjectMapper createMapper() {
        var factory = JsonFactory.builder()
                .streamReadConstraints(StreamReadConstraints.builder()
                        .maxNestingDepth(16).maxStringLength(8192).maxNumberLength(128).build())
                .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build();
        var mapper = com.fasterxml.jackson.databind.json.JsonMapper.builder(factory)
                .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
                .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
                .enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES)
                .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
                .enable(DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
                .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
                .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS).build();
        mapper.coercionConfigFor(LogicalType.Textual)
                .setCoercion(CoercionInputShape.Integer, CoercionAction.Fail)
                .setCoercion(CoercionInputShape.Float, CoercionAction.Fail)
                .setCoercion(CoercionInputShape.Boolean, CoercionAction.Fail);
        return mapper;
    }
}
