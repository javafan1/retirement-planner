package com.daviddunn.retirementplanner.ui.controller;

import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.digest;
import static org.junit.jupiter.api.Assertions.*;

/** Reverse only the reviewed G1H-4 differences. Both sides retain independent whole-stream pins. */
final class MedicareComparison {
    private static final ObjectMapper JSON = new ObjectMapper()
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
    private record Prior(String id, String evidence, String binding, List<BigDecimal> magi,
            String ledgerDigest, List<Map<String, Object>> rows) { }

    private final Map<String, Prior> financial = new HashMap<>();
    private final Map<String, Map<String, Object>> previous = new HashMap<>();
    private final Set<String> validations = new HashSet<>();

    MedicareComparison() throws IOException {
        for (var line : Files.readAllLines(Path.of("src/test/resources/g1h3-medicare.jsonl"))) {
            var prior = JSON.readValue(line, Prior.class);
            assertNull(financial.put(prior.id(), prior));
        }
        assertEquals(816, financial.size());
        assertEquals(30, financial.values().stream().filter(p -> p.rows() != null).count());
    }

    /** Return a separate map so all three current streams always observe the live result. */
    Map<String, Object> prior(String id, Map<String, String> register, Map<String, Object> actual) throws IOException {
        var original = new LinkedHashMap<>(actual);
        var prior = financial.get(id);
        if (prior != null) {
            assertEquals("CALCULATED", actual.get("outcome"), id);
            assertNotEquals(prior.evidence(), actual.get("evidence"), id);
            original.put("evidence", prior.evidence());
            if (prior.binding() != null) {
                original.put("stamp", restoreBinding((String) actual.get("stamp"), prior));
            }
            var rows = new ArrayList<Map<String, Object>>();
            for (Object value : (List<?>) actual.get("rows")) {
                var row = new LinkedHashMap<String, Object>();
                ((Map<?, ?>) value).forEach((key, amount) -> row.put((String) key, amount));
                assertEquals(row.get("agi"), row.get("magi"), id);
                if (prior.magi() != null) row.put("magi", prior.magi().get(rows.size()));
                rows.add(row);
            }
            if (prior.rows() != null) {
                assertNotEquals(prior.ledgerDigest(), actual.get("ledgerDigest"), id);
                original.put("ledgerDigest", prior.ledgerDigest());
                original.put("rows", prior.rows());
            } else {
                assertEquals(prior.magi().size(), rows.size(), id);
                original.put("rows", rows);
            }
            original.put("replay", digest(JSON.writeValueAsString(original.get("rows"))));
        } else if (register != null && "EXECUTION_ERROR".equals(register.get("Actual outcome"))) {
            assertTrue(register.get("Refusal message").startsWith("No IRMAA bracket found for filing status "), id);
            assertEquals("EXPECTED_REFUSAL", actual.get("outcome"), id);
            assertTrue(actual.get("msg").toString().startsWith("Medicare IRMAA rules are unavailable for "), id);
            assertEquals(id.startsWith("L02") ? "estimator admission" : "controller projection", actual.get("stage"), id);
            assertEquals(id.startsWith("L02") ? "BasicProjectionUnavailable" : "UnsupportedOperationException",
                    actual.get("result"), id);
            original.put("stage", register.get("Notes").split(" / ")[1]);
            original.put("result", "IllegalArgumentException");
            original.put("msg", register.get("Refusal message"));
            original.put("outcome", "EXECUTION_ERROR");
            assertTrue(validations.add(id));
        } else {
            return actual;
        }
        assertNull(previous.put(id, original));
        return original;
    }

    private static String restoreBinding(String text, Prior prior) {
        return text.replaceAll("binding=[0-9a-f]{64}", "binding=" + prior.binding());
    }

    static Path reconstructed(String stream) {
        return Path.of("target", "g1h3-tax-" + stream + ".jsonl");
    }

    void reconstruct() throws IOException {
        assertEquals(8, validations.size());
        assertEquals(financial.size() + validations.size(), previous.size());
        for (String stream : List.of("compatibility", "capability", "policy")) {
            var before = new StringBuilder();
            for (String line : Files.readAllLines(Path.of("target", "tax-" + stream + ".jsonl"))) {
                var row = JSON.readTree(line);
                String id = row.required("id").asText();
                var old = previous.get(id);
                if (old != null) {
                    if (stream.equals("compatibility")) {
                        line = JSON.writeValueAsString(old);
                    } else if (validations.contains(id)) {
                        if (stream.equals("policy")) {
                            line = line.replace("\"admission\":\"INVALID\"", "\"admission\":\"EXECUTION_ERROR\"");
                        } else {
                            var capability = (com.fasterxml.jackson.databind.node.ObjectNode) row;
                            for (var key : List.of("stage", "result", "msg", "outcome")) {
                                capability.put(key, old.get(key).toString());
                            }
                            capability.put("comparison", "EXECUTION_ERROR");
                            line = JSON.writeValueAsString(capability);
                        }
                    } else if (stream.equals("capability") && financial.get(id).binding() != null) {
                        line = restoreBinding(line, financial.get(id));
                    }
                }
                before.append(line).append('\n');
            }
            Files.writeString(reconstructed(stream), before);
        }
    }
}
