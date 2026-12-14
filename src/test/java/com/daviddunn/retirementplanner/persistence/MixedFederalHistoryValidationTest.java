package com.daviddunn.retirementplanner.persistence;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.projection.MixedFederalRestorationTest;
import com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import java.util.stream.StreamSupport;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class MixedFederalHistoryValidationTest {
    @Test
    void scopeAndFinancialEvidenceRemainBoundToTheCombinedFrozenAuthority() throws Exception {
        var plan = MixedFederalRestorationTest.mixed(true, true);
        var inputs = CompleteProjectionSnapshot.freezeAdvancedBoundedNiit(CompleteProjectionSnapshot.freeze(plan));
        var done = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute());
        var original = CompleteProjectionSnapshot.captureFrozenAdvancedIra(UUID.randomUUID(), inputs, done, Instant.now());
        assertEquals(RetainedProjectionSnapshot.FEDERAL_ONLY_EXPANDED_EMPLOYER_SCHEMA, original.annual().schemaVersion());

        var codec = new AnalysisSnapshotCodec();
        var encoded = codec.encodeProjectionDocument(original).bytes();
        assertTrue(original.equals(codec.decodeDocument(encoded, CompleteProjectionSnapshot.class)), "Original production bytes differ");
        var json = new ObjectMapper().enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                .setNodeFactory(JsonNodeFactory.withExactBigDecimals(true));
        ObjectNode root;
        try (var stream = new GZIPInputStream(new ByteArrayInputStream(encoded))) {
            root = (ObjectNode) json.readTree(stream);
        }
        assertTrue(original.equals(codec.decodeDocument(rewrite(json, root), CompleteProjectionSnapshot.class)), "Equivalent JSON differs");

        for (var change : List.of("digest", "version", "scope", "amount", "payee")) {
            var changed = root.deepCopy();
            String boundary = "differs from Advanced replay";
            switch (change) {
                case "digest" -> {
                    changed.put("inputDigest", "0".repeat(64));
                    boundary = "digest mismatch";
                }
                case "version" -> {
                    changed.put("version", CompleteProjectionSnapshot.FROZEN_ADVANCED_ROTH_EMPLOYER_VERSION);
                    boundary = "does not match the complete snapshot version";
                }
                case "scope" -> {
                    var scope = StreamSupport.stream(changed.at("/annual/years/0/sources").spliterator(), false)
                            .filter(row -> row.hasNonNull("niit")).findFirst().orElseThrow().at("/niit/boundedExclusions");
                    ((ObjectNode) scope).put("brokerage", false);
                }
                case "amount" -> {
                    var balance = (ObjectNode) changed.at("/annual/years/0/balances/0");
                    balance.put("endingBalance", balance.path("endingBalance").decimalValue().add(new BigDecimal(".01")));
                }
                case "payee" -> {
                    var receipt = StreamSupport.stream(changed.at("/annual/years/0/sources").spliterator(), false)
                            .filter(row -> "MODELED_SPOUSAL_DEATH_YEAR_457B_V1".equals(row.path("successorRmdTreatment").asText()))
                            .findFirst().orElseThrow();
                    ((ObjectNode) receipt).put("owner", "PRIMARY");
                }
                default -> throw new AssertionError(change);
            }
            var failure = assertThrows(IOException.class,
                    () -> codec.decodeDocument(rewrite(json, changed), CompleteProjectionSnapshot.class), change);
            var messages = new StringBuilder();
            for (var cause = (Throwable) failure; cause != null; cause = cause.getCause()) messages.append(cause.getMessage()).append('\n');
            assertTrue(messages.toString().contains(boundary), change + ": " + messages);
        }
    }

    private static byte[] rewrite(ObjectMapper mapper, ObjectNode node) throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var stream = new GZIPOutputStream(bytes)) {
            stream.write(mapper.writeValueAsBytes(node));
        }
        return bytes.toByteArray();
    }
}
