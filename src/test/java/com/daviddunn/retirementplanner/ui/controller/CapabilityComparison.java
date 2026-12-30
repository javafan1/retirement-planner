package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.FinancialCapabilityResolution;
import com.daviddunn.retirementplanner.app.projection.FinancialCapabilityResolution.*;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.projection.FederalRetirementCapability;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;

import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

import static com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.*;
import static org.junit.jupiter.api.Assertions.*;

/** A separate observer. The B1 financial and policy streams remain independent of these comparisons. */
final class CapabilityComparison implements AutoCloseable {
    private static final ObjectMapper JSON = new ObjectMapper().enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS);
    private final BufferedWriter output = Files.newBufferedWriter(Path.of("target", "tax-capability.jsonl"));
    private final Map<String, Integer> counts = new TreeMap<>();
    private final List<String> discrepancies = new ArrayList<>();
    private final Set<AccountType> isolated = EnumSet.noneOf(AccountType.class);
    private final Set<String> estimatorStates = new HashSet<>();
    private int bounded;

    CapabilityComparison() throws IOException { }

    Map<String, Object> observe(TaxCompatibilityTest.Session session, String id,
            CompatibilityFixtures.Scenario scenario, boolean alias) throws Exception {
        var prior = session.controller.getAcceptedProjectionSnapshot();
        var preference = session.controller.getSettingsService().taxPreference();
        var inputs = Inputs.capture(scenario.plan(), scenario.enabled());
        var candidate = inputs.resolve();
        assertEquals(candidate.entry(), FinancialCapabilityResolution.freshEntry(scenario.plan(), scenario.enabled()), id);
        assertSame(prior, session.controller.getAcceptedProjectionSnapshot(), id);
        assertEquals(preference, session.controller.getSettingsService().taxPreference(), id);
        assertEquals(inputs, Inputs.capture(scenario.plan(), scenario.enabled()), id);

        var observed = session.observe(id, scenario);
        var policy = candidate.policy();
        var options = policy.prospective().orElseThrow();
        var row = new TreeMap<String, Object>();
        row.put("id", id);
        row.put("alias", alias);
        row.put("fingerprint", observed.get("fingerprint"));
        row.put("rawMode", policy.rawMode().orElse(null));
        row.put("independent", policy.independent().isPresent());
        row.put("preference", policy.applicablePreference().orElse(null));
        row.put("intent", policy.intent().toString());
        row.put("stateMethod", options.stateMode().name());
        row.put("niitSelection", options.niitMode());
        row.put("review", policy.estimatorReadiness().orElse(null));
        row.put("facts", candidate.facts());
        row.put("candidate", candidate.entry());
        row.put("state", candidate.state());
        row.put("niit", candidate.niit());
        row.put("federal", candidate.federal().orElse(null));
        row.put("requiredEvidence", candidate.requiredEvidence());
        row.put("boundary", candidate.boundary());
        row.put("detail", candidate.detail());
        for (String key : List.of("entry", "stage", "result", "outcome", "authority", "schema", "stamp",
                "ownerAccessible", "msg", "funding")) {
            row.put(key, observed.get(key));
        }
        String classification;
        try {
            classification = compare(id, candidate, observed, row);
        } catch (AssertionError mismatch) {
            // Finish writing the complete paired evidence before failing the test.
            discrepancies.add(id + " " + mismatch.getMessage());
            classification = "UNEXPLAINED";
        }
        row.put("comparison", classification);
        output.write(JSON.writeValueAsString(row) + "\n");
        if (!alias) {
            counts.merge(classification, 1, Integer::sum);
            if (candidate.facts().accounts().size() == 1) isolated.add(candidate.facts().accounts().getFirst().product());
            if (candidate.state() == State.ESTIMATOR) estimatorStates.add(candidate.facts().residence().name());
            if (Objects.equals(observed.get("authority"), FROZEN_ADVANCED_BOUNDED_NIIT_VERSION)) bounded++;
        }
        return observed;
    }

    private static String compare(String id, FinancialCapabilityResolution candidate,
            Map<String, Object> observed, Map<String, Object> row) {
        assertEquals(candidate.facts().documentDigest(), observed.get("planDigest"), id);
        assertEquals(candidate.facts().residence(), observed.get("residence"), id);
        String entry = switch (candidate.entry()) {
            case FEDERAL -> "federal";
            case ESTIMATOR -> "estimator";
            case INDEPENDENT -> "independent";
            case INDIVIDUAL -> "individual state";
            case SHARED_ZERO -> "no general tax";
            case ARKANSAS -> "Arkansas";
            case UNRESOLVED -> throw new AssertionError(id);
        };
        assertEquals(entry, observed.get("entry"), id);
        if (observed.containsKey("authority")) {
            assertEquals(Boundary.EXECUTION_REQUIRED, candidate.boundary(), () -> id + " " + candidate.detail());
            verifyAccepted(id, candidate, observed, row);
            return "EXACT_FAMILY";
        }
        assertNull(observed.get("schema"), id);
        if ("EXECUTION_ERROR".equals(observed.get("outcome"))) {
            assertTrue(observed.get("msg").toString().startsWith("No IRMAA bracket"), id);
            assertEquals(Boundary.EXECUTION_REQUIRED, candidate.boundary(), id);
            return "EXECUTION_ERROR";
        }
        assertEquals("EXPECTED_REFUSAL", observed.get("outcome"), id);
        if (observed.containsKey("funding")) {
            assertEquals(Boundary.EXECUTION_REQUIRED, candidate.boundary(), id);
            return "FUNDING_SHORTFALL";
        }
        String message = observed.get("msg").toString();
        String type = observed.get("result").toString();
        if (candidate.boundary() == Boundary.EXECUTION_REQUIRED) {
            // These guards are internal to admission, annual pricing or settlement. Preserve the precise diagnostic.
            return switch (type) {
                case "BasicProjectionUnavailable", "UnsupportedOperationException" -> "WORKER_RESTRICTION";
                case "SpousalIraRmdUnavailable", "NiitUnsupportedInputException", "SchedulingUnavailable",
                        "UnsupportedExecutionException", "IllegalArgumentException", "StateTaxUnavailableException",
                        "ArkansasProjectionUnavailableException", "Refusal" -> "POST_SELECTION_REFUSAL";
                default -> throw new AssertionError(id + " " + message);
            };
        }
        boolean matches = switch (candidate.boundary()) {
            case ESTIMATOR_REVIEW -> type.equals("BasicProjectionUnavailable") && message.startsWith("Review and Apply");
            case JURISDICTION -> message.equals("Unsupported production state tax jurisdiction.");
            case CONFIGURATION, RETIREMENT, SOURCE -> message.contains(candidate.detail());
            default -> false;
        };
        if (!matches) {
            // Another gate can fire before source qualification. Retain both diagnostics for review.
            assertEquals(Boundary.SOURCE, candidate.boundary(), () -> id + " " + message);
            assertTrue(Set.of("SpousalIraRmdUnavailable", "IllegalArgumentException", "SchedulingUnavailable",
                    "UnsupportedOperationException").contains(type), () -> id + " " + message);
            return "EARLIER_GUARD";
        }
        return "EXACT_BOUNDARY";
    }

    private static void verifyAccepted(String id, FinancialCapabilityResolution candidate,
            Map<String, Object> observed, Map<String, Object> row) {
        int version = (int) observed.get("authority");
        String stamp = observed.get("stamp").toString();
        // Interpret existing receipts only after acceptance. Compare the entry, profile and annual NIIT evidence.
        if (candidate.entry() == Entry.FEDERAL) {
            var profile = switch (version) {
                case TAXABLE_SURVIVORSHIP_VERSION -> FederalRetirementCapability.Profile.ORDINARY;
                case FROZEN_ADVANCED_IRA_VERSION -> FederalRetirementCapability.Profile.IRA;
                case FROZEN_ADVANCED_SEP_SIMPLE_VERSION -> FederalRetirementCapability.Profile.SEP_SIMPLE;
                case FROZEN_ADVANCED_EMPLOYER_VERSION -> FederalRetirementCapability.Profile.PRETAX_EMPLOYER;
                case FROZEN_ADVANCED_ROTH_EMPLOYER_VERSION -> FederalRetirementCapability.Profile.DESIGNATED_ROTH;
                case FROZEN_ADVANCED_BOUNDED_NIIT_VERSION -> FederalRetirementCapability.Profile.BOUNDED_NIIT;
                default -> throw new AssertionError(id);
            };
            var federal = candidate.federal().orElseThrow();
            assertEquals(profile, federal.profile(), id);
            assertEquals(federal.needsOwnerAccessibleSuccessors(), observed.get("ownerAccessible"), id);
            row.put("observedProfile", profile);
        } else if (candidate.entry() == Entry.INDEPENDENT) {
            boolean forward = ApprovedAdmissions.FORWARD.containsKey(id) || ApprovedAdmissions.BOUNDED.containsKey(id)
                    || id.startsWith("I02") && ApprovedAdmissions.BOUNDED_PENSIONS.contains(id.substring(3));
            assertEquals(forward ? FROZEN_INDEPENDENT_FEDERAL_VERSION : INDEPENDENT_FEDERAL_NIIT_VERSION, version, id);
            if (forward) {
                assertEquals(candidate.federal().orElseThrow().needsOwnerAccessibleSuccessors(),
                        observed.get("ownerAccessible"), id);
                assertEquals(!ApprovedAdmissions.ACCESS.equals(id), candidate.niit() == Niit.BOUNDED, id);
            }
            String prefix = switch (candidate.state()) {
                case OFF -> "INDEPENDENT_STATE_OFF_";
                case ESTIMATOR -> "INDEPENDENT_ESTIMATOR_";
                case INDIVIDUAL, SHARED_ZERO -> {
                    var state = candidate.facts().residence();
                    String code = state == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MI
                            ? "MICHIGAN" : state.name();
                    yield "INDEPENDENT_" + code + "_DETAILED_";
                }
                default -> throw new AssertionError(id);
            };
            assertTrue(stamp.startsWith(prefix + "NIIT_" + candidate.policy().prospective().orElseThrow().niitMode()), id);
        } else {
            assertEquals(candidate.entry() == Entry.ESTIMATOR ? BASIC_ESTIMATED_VERSION : TAXABLE_SURVIVORSHIP_VERSION,
                    version, id);
        }
        candidate.federal().ifPresent(f -> assertTrue(stamp.contains("/" + f.retirement().status()), id));
        boolean positive = false;
        for (Object year : (List<?>) observed.get("rows")) {
            var annual = (Map<?, ?>) year;
            assertEquals(candidate.niit() == Niit.BOUNDED, annual.get("bounded") != null, id);
            assertEquals(candidate.niit() == Niit.BOUNDED || candidate.niit() == Niit.STRICT, annual.containsKey("niit"), id);
            if (annual.get("niit") instanceof BigDecimal amount && amount.signum() > 0) positive = true;
        }
        row.put("observedNiit", switch (candidate.niit()) {
            case BOUNDED, STRICT -> candidate.niit() + (positive ? "_POSITIVE" : "_ZERO");
            default -> "NO_RECEIPT";
        });
    }

    void verify() {
        assertTrue(discrepancies.isEmpty(), () -> String.join("\n", discrepancies));
        assertEquals(3063, counts.values().stream().mapToInt(Integer::intValue).sum());
        assertEquals(1801, counts.get("EXACT_FAMILY"));
        assertFalse(counts.containsKey("EXECUTION_ERROR"));
        assertEquals(142, bounded);
        assertEquals(50, estimatorStates.size());
        assertEquals(EnumSet.allOf(AccountType.class), isolated);
    }

    @Override
    public void close() throws IOException {
        output.close();
    }
}
