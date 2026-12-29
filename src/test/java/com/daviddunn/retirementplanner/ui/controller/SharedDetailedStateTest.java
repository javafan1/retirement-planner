package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.FinancialCapabilityResolution;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.IndependentTaxProjection;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxCalculationStatus;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class SharedDetailedStateTest {
    private static final ObjectMapper JSON = new ObjectMapper().registerModule(new JavaTimeModule());
    @TempDir Path scratch;

    static Stream<String> ordinary() {
        return Stream.concat(ApprovedAdmissions.DETAILED_A.keySet().stream().sorted(), Stream.of("I05-MI-single"));
    }

    @ParameterizedTest
    @MethodSource("ordinary")
    void checkBothPreferencesAllRawModesAndSavedHistory(String id) throws Exception {
        var fixtures = new CompatibilityFixtures(scratch);
        var state = StateTaxJurisdiction.valueOf(id.split("-")[1]);
        var control = "U02-" + state.name() + "-single";
        try (var on = new TaxCompatibilityTest.Session(scratch, true);
             var off = new TaxCompatibilityTest.Session(scratch, false)) {
            var legacy = on.observe(control, fixtures.create(control));
            assertEquals(2, legacy.get("authority"), legacy::toString);
            var reference = on.controller.getAcceptedProjectionSnapshot();
            if (state != StateTaxJurisdiction.MI) verifyHistoricalControl(control, legacy, reference);
            for (var route : List.of("I05null", "I05bas", "I05")) {
                var probe = id.replace("I05", route);
                for (boolean enabled : List.of(true, false)) {
                    var session = enabled ? on : off;
                    var plan = fixtures.create(probe).plan();
                    var mode = switch (route) {
                        case "I05null" -> null;
                        case "I05bas" -> FinancialCalculationMode.BASIC;
                        default -> FinancialCalculationMode.ADVANCED;
                    };
                    assertEquals(mode, plan.getFinancialCalculationMode());
                    var inputs = FinancialCapabilityResolution.Inputs.capture(plan, enabled);
                    assertNull(inputs.preference());
                    var decision = inputs.resolve();
                    assertEquals(FinancialCapabilityResolution.Entry.INDEPENDENT, decision.entry());
                    assertEquals(FinancialCapabilityResolution.Niit.EXPLICIT_OFF, decision.niit());
                    assertEquals(FinancialCapabilityResolution.Boundary.EXECUTION_REQUIRED, decision.boundary());
                    assertEquals(state.usesNoGeneralIndividualIncomeTaxModel()
                            ? FinancialCapabilityResolution.State.SHARED_ZERO
                            : FinancialCapabilityResolution.State.INDIVIDUAL, decision.state());
                    var result = session.observe(probe, new CompatibilityFixtures.Scenario(plan, enabled));
                    assertEquals("CALCULATED", result.get("outcome"), result::toString);
                    var accepted = session.controller.getAcceptedProjectionSnapshot();
                    assertEquals(4, accepted.version());
                    assertEquals(1, accepted.annual().schemaVersion());
                    assertEquals(mode, accepted.restoreInputs().getFinancialCalculationMode());
                    assertEquals(inputs.document(), CompleteProjectionSnapshot.FrozenIndependentTaxInputs
                            .decode(accepted.inputsDocument()).planDocument());
                    assertEquals("State income tax: Detailed State Calculations | " + state.displayName()
                            + " | NIIT: Not Modeled", accepted.independentTaxDisclosure());
                    assertEquals(reference.annual(), accepted.annual());
                    for (var key : List.of("rows", "evidence", "ledger", "ledgerDigest", "replay")) {
                        assertEquals(legacy.get(key), result.get(key), probe + " " + key);
                    }
                    for (var year : accepted.annual().years()) {
                        assertEquals(state, year.state().jurisdiction());
                        assertEquals(StateTaxCalculationStatus.CALCULATED, year.state().status());
                        assertEquals(year.stateTax(), year.state().incomeTax());
                        if (state == StateTaxJurisdiction.MI) {
                            assertFalse(year.state().michigan().decisions().isEmpty());
                        } else {
                            assertNull(year.state().michigan());
                            assertFalse(year.state().limitations().isEmpty());
                        }
                        if (state.usesNoGeneralIndividualIncomeTaxModel() && state != StateTaxJurisdiction.FL) {
                            assertTrue(year.state().limitations().toString().contains("no-general-individual-income-tax-2026-v1"));
                        }
                    }
                    if (!enabled && id.equals(probe)) {
                        if (state != StateTaxJurisdiction.MI) {
                            ApprovedAdmissions.verifyAccepted(result, id, ApprovedAdmissions.DETAILED_A.get(id));
                            var dir = Files.createDirectories(Path.of("target", "2a-observations"));
                            Files.writeString(dir.resolve(id + ".json"), JSON.writeValueAsString(result));
                        }
                        StateAdmissionTest.verifyHistory(scratch, session.controller, accepted);
                    }
                }
            }
        }
    }

    // B2-G predates the certified Medicare MAGI correction. Compare its original monetary observations
    // and ledger, then compare the complete current V2/V4 records (including MAGI) above.
    private static void verifyHistoricalControl(String id, Map<String, Object> result,
            CompleteProjectionSnapshot legacy) throws Exception {
        try (var lines = Files.lines(Path.of("TAX-CONFIG-B2-G-PROPOSED-ADMISSION-TRANSITIONS.csv"))) {
            var prior = lines.skip(1).map(ApprovedAdmissions::fields)
                    .filter(r -> r.getFirst().equals(id)).findFirst().orElseThrow();
            assertEquals(prior.get(1), result.get("fingerprint"));
            assertEquals(prior.get(13), legacy.provenance());
            assertEquals(prior.get(14), legacy.inputDigest());
            assertEquals(ApprovedAdmissions.currentLedger(prior), result.get("ledgerDigest"));
            boolean centCheck = id.equals("U02-NC-single") || id.equals("U02-AL-single");
            if (centCheck) {
                try (var originals = Files.lines(Path.of("src/test/resources/g1h3-medicare.jsonl"))) {
                    var original = originals.filter(line -> line.contains(id.replace("U02", "L04")))
                            .findFirst().orElseThrow();
                    assertEquals(prior.get(16), JSON.readTree(original).required("ledgerDigest").asText());
                }
            }
            var years = prior.get(34).split(" \\| ");
            assertEquals(years.length, legacy.annual().years().size());
            for (int i = 0; i < years.length; i++) {
                var fields = years[i].split("/");
                var annual = legacy.annual().years().get(i);
                assertEquals(Integer.parseInt(fields[0]), annual.year());
                var tax = new BigDecimal(fields[4]);
                var state = new BigDecimal(fields[5]);
                var draw = new BigDecimal(fields[6]);
                // G1H-4 independent decimal oracle. Only 2026 needs another draw and 12% repricing.
                var delta = centCheck && i == 0
                        ? tax.add(state).subtract(draw).multiply(new BigDecimal("1.12")) : BigDecimal.ZERO;
                assertEquals(0, new BigDecimal(fields[1]).compareTo(annual.rmd()));
                assertEquals(0, new BigDecimal(fields[2]).compareTo(annual.roth()));
                assertEquals(0, new BigDecimal(fields[3]).add(delta).compareTo(annual.withdrawal()));
                assertEquals(0, tax.add(delta.multiply(new BigDecimal("0.12"))).compareTo(annual.federalTax()));
                assertEquals(0, state.compareTo(annual.stateTax()));
                assertEquals(0, draw.add(delta).compareTo(annual.taxFunding()));
                assertEquals(0, new BigDecimal(fields[7]).subtract(centCheck ? new BigDecimal("0.01") : BigDecimal.ZERO)
                        .compareTo(annual.ending()));
            }
        }
    }

    @Test
    void sharedAdmissionDoesNotExtendToT06OrOtherLegacyProfiles() throws Exception {
        var fixtures = new CompatibilityFixtures(scratch);
        for (var id : ApprovedAdmissions.DETAILED_A.keySet()) {
            for (var route : List.of("I06null", "I06bas", "I06")) {
                var plan = fixtures.create(id.replace("I05", route)).plan();
                for (boolean enabled : List.of(true, false)) {
                    var capability = FinancialCapabilityResolution.Inputs.capture(plan, enabled).resolve();
                    assertEquals(FinancialCapabilityResolution.Boundary.CONFIGURATION, capability.boundary());
                }
                assertThrows(UnsupportedOperationException.class, () -> IndependentTaxProjection.requireDetailedProfile(plan));
            }
        }
        try (var lines = Files.lines(Path.of("TAX-CONFIG-B2-G-LEGACY-INDEPENDENT-PRESERVATION-CROSSWALK.csv"))) {
            var other = lines.skip(1).map(ApprovedAdmissions::fields)
                    .filter(r -> r.get(6).equals("T05") && !List.of("AR", "MI").contains(r.get(5))).toList();
            assertEquals(99, other.size());
            for (var row : other) {
                var id = row.get(18);
                var plan = fixtures.create(id).plan();
                assertEquals(row.get(20), CompleteProjectionSnapshot.digest(CompleteProjectionSnapshot.freeze(plan)), id);
                var refusal = assertThrows(UnsupportedOperationException.class,
                        () -> IndependentTaxProjection.requireDetailedProfile(plan), id);
                assertEquals("Independent detailed state taxation supports Michigan only.", refusal.getMessage(), id);
            }
        }
    }

    @Test
    void crossStateResultsFabricatedZerosAndStaleCompletionsAreRejected() throws Exception {
        var fixtures = new CompatibilityFixtures(scratch);
        try (var session = new TaxCompatibilityTest.Session(scratch, false)) {
            var controller = session.controller;
            var plan = fixtures.create("I05-AZ-single").plan();
            session.observe("I05-AZ-single", new CompatibilityFixtures.Scenario(plan, false));
            var az = controller.getAcceptedProjectionSnapshot();
            var stale = controller.beginIndependentTaxProjection();
            stale.completion().toCompletableFuture().get(30, TimeUnit.SECONDS);
            plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                    .withStateTaxAssumptions(StateTaxAssumptions.simplified(StateTaxJurisdiction.FL)));
            assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE,
                    controller.finishControlledArkansasProjection(stale));
            assertSame(az, controller.getAcceptedProjectionSnapshot());
            var fresh = controller.beginIndependentTaxProjection();
            fresh.completion().toCompletableFuture().get(30, TimeUnit.SECONDS);
            assertEquals(ApplicationController.ControlledProjectionStatus.ACCEPTED,
                    controller.finishControlledArkansasProjection(fresh));
            var fl = controller.getAcceptedProjectionSnapshot();
            reject(az, fl.provenance(), az.annual());
            reject(az, az.provenance(), fl.annual());
            var serialized = JSON.writeValueAsString(az.annual());
            for (var text : List.of(serialized.replace("AZ-2026-1", "AZ-2026-9"),
                    serialized.replace("261.95", "0.00"))) {
                assertNotEquals(serialized, text);
                reject(az, az.provenance(), JSON.readValue(text, RetainedProjectionSnapshot.class));
            }
        }
    }

    private static void reject(CompleteProjectionSnapshot original, String stamp, RetainedProjectionSnapshot annual) {
        var failure = assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot(
                original.version(), original.id(), original.owner(), original.sourcePlanId(), original.acceptedAt(),
                original.inputsDocument(), original.inputDigest(), stamp, annual,
                original.nonInvestable(), original.summary(), original.people()));
        assertTrue(failure.getMessage().contains("frozen economic replay"), failure::getMessage);
    }

    @Test
    void disposableNativeSamples() throws Exception {
        var fixtures = new CompatibilityFixtures(scratch);
        var repository = new JsonRetirementPlanRepository();
        var samples = Path.of("docs", "STATE-RESTORE-2A-samples");
        for (var id : List.of("I05null-AZ-single", "I05bas-FL-single", "I05-AL-single", "I05-PA-singleYoung",
                "I05-FL-singlePension")) {
            var plan = fixtures.create(id).plan();
            plan.getHousehold().getPrimaryPerson().setMortalityCategory(MortalityCategory.MALE);
            var file = Files.copy(samples.resolve(id + ".json"), scratch.resolve(id + ".json"));
            var loaded = repository.load(file);
            assertEquals(CompleteProjectionSnapshot.freeze(plan), CompleteProjectionSnapshot.freeze(loaded));
            try (var session = new TaxCompatibilityTest.Session(scratch, false)) {
                var result = session.observe(id, new CompatibilityFixtures.Scenario(loaded, false));
                if (id.contains("Young") || id.contains("Pension")) {
                    assertEquals("EXPECTED_REFUSAL", result.get("outcome"), id);
                    assertEquals(id.contains("Young") ? "StateTaxUnavailableException" : "UnsupportedOperationException",
                            result.get("result"), id);
                } else {
                    assertEquals("CALCULATED", result.get("outcome"), id);
                    assertEquals(4, result.get("authority"));
                    assertEquals(1, result.get("schema"));
                }
            }
        }
    }
}
