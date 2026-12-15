package com.daviddunn.retirementplanner.ui.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.digest;
import static org.junit.jupiter.api.Assertions.*;

/** Invert only the named success transitions to reproduce all three certified B2-C streams. */
final class ApprovedAdmissions {
    private static final ObjectMapper JSON = new ObjectMapper();
    static final Map<String, Transition> REGISTER = read();

    record Transition(String group, String fingerprint, String diagnostic, String exception,
                      String stage, String classification, String entry, String authority, String schema) { }

    private static Map<String, Transition> read() {
        var result = new LinkedHashMap<String, Transition>();
        try (var lines = Files.lines(Path.of("TAX-CONFIG-B2-D-APPROVED-ADMISSION-TRANSITIONS.csv"))) {
            lines.skip(1).map(TaxCompatibilityTest::columns).forEach(r -> {
                assertEquals(16, r.size());
                assertEquals("CALCULATED", r.get(9));
                assertNull(result.put(r.get(1), new Transition(r.get(0), r.get(2), r.get(3), r.get(4),
                        r.get(5), r.get(6), r.get(10), r.get(11), r.get(12))));
            });
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
        // The B2-C investigation, not the set of rows that happened to succeed, defines the population.
        var authorized = new HashMap<String, String>();
        try (var lines = Files.lines(Path.of("TAX-CONFIG-B2-C-FINANCIAL-RESTRICTION-INVENTORY.csv"))) {
            lines.skip(1).map(TaxCompatibilityTest::columns)
                    .filter(r -> Set.of("B01", "B02", "C26", "C27", "C02").contains(r.getFirst()))
                    .forEach(r -> {
                        for (var id : r.get(22).split(" ")) assertNull(authorized.put(id, r.getFirst()));
                    });
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
        assertEquals(46, result.size());
        assertEquals(authorized.keySet(), result.keySet());
        result.forEach((id, transition) -> assertEquals(authorized.get(id), transition.group(), id));
        return Collections.unmodifiableMap(result);
    }

    static boolean verify(Map<String, String> row, Map<String, Object> result, String id) {
        var change = REGISTER.get(id);
        if (change == null) return false;
        assertEquals(row.get("Scenario ID"), id);
        assertEquals(row.get("Frozen probe SHA256"), change.fingerprint(), id);
        assertEquals("EXPECTED_REFUSAL", row.get("Actual outcome"), id);
        assertEquals(row.get("Refusal message"), change.diagnostic(), id);
        assertEquals(row.get("Notes"), change.exception() + " / " + change.stage(), id);
        assertEquals(row.get("Restriction classification"), change.classification(), id);
        assertEquals("CALCULATED", result.get("outcome"), () -> id + " " + result.get("msg"));
        assertEquals(change.entry(), result.get("entry"), id);
        assertEquals(change.authority(), "V" + result.get("authority"), id);
        assertEquals(change.schema(), result.get("schema").toString(), id);
        result.put("registerClassification", "APPROVED_" + change.group());
        return true;
    }

    static String originalDigest(String stream) throws IOException {
        var seen = new HashSet<String>();
        var original = new StringBuilder();
        for (String line : Files.readAllLines(Path.of("target", "tax-" + stream + ".jsonl"))) {
            var row = (ObjectNode) JSON.readTree(line);
            String id = row.required("id").asText();
            var old = REGISTER.get(id);
            if (old == null) {
                original.append(line).append('\n');
                continue;
            }
            assertTrue(seen.add(id), id);
            switch (stream) {
                case "compatibility" -> {
                    // Preserve the actual input, including absent mode, preference revision and plan digest.
                    row.retain("id", "mode", "resolved", "independent", "preference", "residence",
                            "planDigest", "fingerprint", "entry");
                    row.put("stage", old.stage()).put("result", old.exception()).put("msg", old.diagnostic())
                            .put("outcome", "EXPECTED_REFUSAL").put("registerClassification", old.classification());
                }
                case "policy" -> row.put("admission", old.classification().equals("INVALID_INPUT") ? "INVALID" : "REFUSED")
                        .putNull("authority").putNull("annualSchema");
                case "capability" -> {
                    row.remove("observedNiit");
                    row.put("comparison", "WORKER_RESTRICTION").put("stage", old.stage())
                            .put("result", old.exception()).put("msg", old.diagnostic()).put("outcome", "EXPECTED_REFUSAL")
                            .putNull("authority").putNull("ownerAccessible").putNull("schema").putNull("stamp");
                }
                default -> throw new AssertionError(stream);
            }
            original.append(JSON.writeValueAsString(row)).append('\n');
        }
        assertEquals(REGISTER.keySet(), seen);
        return digest(original.toString());
    }
}
