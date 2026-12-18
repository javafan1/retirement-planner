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

/** Reverse named differences only. The B2-D register remains independent of B2-E. */
final class ApprovedAdmissions {
    private static final ObjectMapper JSON = new ObjectMapper();
    static final Map<String, Transition> REGISTER = read(false);
    static final Map<String, Transition> FEDERAL = read(true);
    static final String ACCESS = "I02-MI-couplePrimaryDiesYoung";
    static final Map<String, Transition> FORWARD = readForward();

    private static Map<String, Transition> readForward() {
        var result = new LinkedHashMap<String, Transition>();
        try (var lines = Files.lines(Path.of("TAX-CONFIG-B2-E2-APPROVED-ADMISSION-TRANSITIONS.csv"))) {
            lines.skip(1).map(TaxCompatibilityTest::columns).forEach(r -> {
                assertEquals(22, r.size());
                assertEquals("CALCULATED", r.get(9));
                assertEquals("V10", r.get(11));
                assertNull(result.put(r.get(1), new Transition(r.get(0), r.get(2), r.get(3), r.get(4),
                        r.get(5), r.get(6), r.get(10), r.get(11), r.get(12),
                        Map.of("inputDigest", r.get(17), "stamp", r.get(18), "evidence", r.get(19),
                                "ledgerDigest", r.get(20), "replay", r.get(21)))));
            });
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
        assertEquals(Set.of(ACCESS, "I02-MI-all18Owner", "I02-MI-all18Ben",
                "I02-FL-all18Owner", "I02-FL-all18Ben", "I02-FL-all18SpouseDiesOwner",
                "I02-FL-all18SpouseDiesBen"), result.keySet());
        return Map.copyOf(result);
    }
    static final Set<String> SHORTAGES = inventory("B10", 24);
    private static final String SHORTAGE = "Optional[FundingFailure[calendarYear=2035, projectionYearIndex=1, "
            + "primaryAge=Optional[75], spouseAge=Optional[75], stage=WITHDRAWAL_ALLOCATION, owner=Optional.empty, "
            + "requiredAmount=30000.00, availableAmount=0.00, shortfallAmount=30000.00]]";

    record Transition(String group, String fingerprint, String diagnostic, String exception,
                      String stage, String classification, String entry, String authority, String schema,
                      Map<String, String> evidence) { }

    private static Set<String> inventory(String group, int column) {
        try (var lines = Files.lines(Path.of("TAX-CONFIG-B2-C-FINANCIAL-RESTRICTION-INVENTORY.csv"))) {
            return Set.of(lines.skip(1).map(TaxCompatibilityTest::columns)
                    .filter(row -> group.equals(row.getFirst())).findFirst().orElseThrow().get(column).split(" "));
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
    }

    private static Map<String, Transition> read(boolean federal) {
        var result = new LinkedHashMap<String, Transition>();
        try (var lines = Files.lines(Path.of("TAX-CONFIG-B2-" + (federal ? "E" : "D") + "-APPROVED-ADMISSION-TRANSITIONS.csv"))) {
            lines.skip(1).map(TaxCompatibilityTest::columns).forEach(r -> {
                assertEquals(federal ? 22 : 16, r.size());
                assertEquals(ACCESS.equals(r.get(1)) ? "EXPECTED_REFUSAL" : "CALCULATED", r.get(9));
                assertNull(result.put(r.get(1), new Transition(r.get(0), r.get(2), r.get(3), r.get(4),
                        r.get(5), r.get(6), r.get(10), r.get(11), r.get(12),
                        federal ? Map.of("inputDigest", r.get(17), "stamp", r.get(18), "evidence", r.get(19),
                                "ledgerDigest", r.get(20), "replay", r.get(21)) : Map.of())));
            });
        } catch (IOException error) {
            throw new UncheckedIOException(error);
        }
        // The B2-C investigation, not the set of rows that happened to succeed, defines the population.
        var authorized = new HashMap<String, String>();
        for (var group : federal ? Set.of("B03", "B10", "C01") : Set.of("B01", "B02", "C26", "C27", "C02")) {
            for (var id : inventory(group, 22)) assertNull(authorized.put(id, group));
        }
        assertEquals(federal ? 41 : 46, result.size());
        assertEquals(authorized.keySet(), result.keySet());
        result.forEach((id, transition) -> assertEquals(authorized.get(id), transition.group(), id));
        return Collections.unmodifiableMap(result);
    }

    static boolean verify(Map<String, String> row, Map<String, Object> result, String id) {
        if (SHORTAGES.contains(id)) {
            assertEquals(row.get("Scenario ID"), id);
            assertEquals("EXPECTED_REFUSAL", row.get("Actual outcome"));
            assertEquals("EXPECTED_REFUSAL", result.get("outcome"));
            assertEquals(SHORTAGE, result.get("funding"), id);
            result.put("registerClassification", row.get("Restriction classification"));
            return true;
        }
        var change = FORWARD.getOrDefault(id, REGISTER.getOrDefault(id, FEDERAL.get(id)));
        if (change == null) return false;
        assertEquals(row.get("Scenario ID"), id);
        assertEquals(row.get("Frozen probe SHA256"), change.fingerprint(), id);
        assertEquals("EXPECTED_REFUSAL", row.get("Actual outcome"), id);
        assertEquals(row.get("Refusal message"), change.diagnostic(), id);
        assertEquals(row.get("Notes"), change.exception() + " / " + change.stage(), id);
        assertEquals(row.get("Restriction classification"), change.classification(), id);
        verifyAccepted(result, id, change);
        return true;
    }

    static void verifyAccepted(Map<String, Object> result, String id, Transition change) {
        assertEquals(change.fingerprint(), result.get("fingerprint"), id);
        assertEquals("CALCULATED", result.get("outcome"), () -> id + " " + result.get("msg"));
        assertEquals(change.entry(), result.get("entry"), id);
        assertEquals(change.authority(), "V" + result.get("authority"), id);
        assertEquals(change.schema(), result.get("schema").toString(), id);
        change.evidence().forEach((key, value) -> assertEquals(value, result.get(key), id + " " + key));
        result.put("registerClassification", "APPROVED_" + change.group());
    }

    static String originalDigest(String stream, boolean includeState) throws IOException {
        var changes = new LinkedHashMap<>(FEDERAL);
        changes.remove(ACCESS);
        assertEquals(8, SHORTAGES.size());
        for (var id : SHORTAGES) {
            assertNull(changes.put(id, new Transition("B10", "",
                    "Spousal IRA RMD treatment unavailable (2035). The original Traditional IRA succession prerequisites are not satisfied.",
                    "SpousalIraRmdUnavailable", "controller projection", "TEMPORARY_RESTORATION_BLOCKER", "federal", "", "", Map.of())));
        }
        if (includeState) REGISTER.forEach((id, value) -> assertNull(changes.put(id, value)));
        return reverse(stream, changes);
    }

    static String certifiedDigest(String stream) throws IOException {
        return reverse(stream, new LinkedHashMap<>());
    }

    private static String reverse(String stream, Map<String, Transition> changes) throws IOException {
        FORWARD.forEach((id, value) -> assertNull(changes.put(id, value)));
        var seen = new HashSet<String>();
        var original = new StringBuilder();
        for (String line : Files.readAllLines(Path.of("target", "tax-" + stream + ".jsonl"))) {
            var row = (ObjectNode) JSON.readTree(line);
            String id = row.required("id").asText();
            var old = changes.get(id);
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
                            .put("outcome", "EXPECTED_REFUSAL");
                    if (!old.classification().equals("SUPPLEMENT")) row.put("registerClassification", old.classification());
                }
                case "policy" -> row.put("admission", old.classification().equals("INVALID_INPUT") ? "INVALID" : "REFUSED")
                        .putNull("authority").putNull("annualSchema");
                case "capability" -> {
                    row.remove("observedNiit");
                    if (!REGISTER.containsKey(id)) {
                        assertFalse(row.required("alias").asBoolean());
                        var federal = (ObjectNode) row.required("federal");
                        String reason = switch (old.group()) {
                            case "B03", "E2" -> "MODE_INTEGRATION_UNAVAILABLE";
                            case "C01" -> "TAX_SOURCE_ATTRIBUTION_UNSUPPORTED";
                            case "B10" -> "UNSUPPORTED_POLICY_OR_ACCOUNT";
                            default -> throw new AssertionError(id);
                        };
                        if (FORWARD.containsKey(id)) {
                            federal.put("profile", "ORDINARY");
                            row.put("niit", "STRICT");
                        }
                        if (old.group().equals("B10")) {
                            federal.put("profile", "ORDINARY");
                            ((ObjectNode) federal.required("retirement")).put("status", "FEDERAL_COMPOSITION_UNSUPPORTED")
                                    .putNull("election").put("deathYearMinimumPolicy", false).put("refusal", reason)
                                    .put("detail", "The original Traditional IRA succession prerequisites are not satisfied.");
                            row.put("requiredEvidence", "ORDINARY_ANNUAL")
                                    .put("niit", id.startsWith("L03") ? "STRICT" : "LEGACY_OMITTED");
                        }
                        federal.put("restriction", reason).put("detail", old.diagnostic());
                        row.remove("observedProfile");
                        row.putNull("funding").put("boundary", old.group().equals("C01") ? "SOURCE" : "RETIREMENT")
                                .put("detail", old.diagnostic());
                    }
                    row.put("comparison", old.classification().equals("SUPPLEMENT") ? "NON_EQUIVALENT_T02"
                            : REGISTER.containsKey(id) ? "WORKER_RESTRICTION" : "EXACT_BOUNDARY").put("stage", old.stage())
                            .put("result", old.exception()).put("msg", old.diagnostic()).put("outcome", "EXPECTED_REFUSAL")
                            .putNull("authority").putNull("ownerAccessible").putNull("schema").putNull("stamp");
                }
                default -> throw new AssertionError(stream);
            }
            original.append(JSON.writeValueAsString(row)).append('\n');
        }
        assertEquals(changes.keySet(), seen);
        return digest(original.toString());
    }
}
