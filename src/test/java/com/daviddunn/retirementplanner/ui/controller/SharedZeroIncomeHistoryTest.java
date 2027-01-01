package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.FinancialCapabilityResolution;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.PersonReference;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.IndependentTaxProjection;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxCalculationStatus;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class SharedZeroIncomeHistoryTest {
    private static final ObjectMapper JSON = new ObjectMapper().registerModule(new JavaTimeModule());
    @TempDir Path scratch;

    @ParameterizedTest
    @ValueSource(strings = {"positive", "positiveBelow", "positivePension"})
    void compareEightResidencesAndSixConfigurationsToFlorida(String profile) throws Exception {
        var fixtures = new CompatibilityFixtures(scratch);
        var id = "I01-FL-" + profile;
        var prior = ApprovedAdmissions.floridaControl(id);
        try (var off = new TaxCompatibilityTest.Session(scratch, false);
             var on = new TaxCompatibilityTest.Session(scratch, true)) {
            var legacy = off.observe(prior.getFirst(), fixtures.create(prior.getFirst()));
            var control = off.observe(id, fixtures.create(id));
            for (var pair : Map.of("fingerprint", 1, "stamp", 13, "inputDigest", 14, "evidence", 15,
                    "ledgerDigest", 16, "replay", 17).entrySet()) {
                assertEquals(prior.get(pair.getValue()), legacy.get(pair.getKey()), pair.getKey());
            }
            for (var pair : Map.of("fingerprint", 19, "stamp", 42, "inputDigest", 44, "evidence", 45,
                    "ledgerDigest", 46, "replay", 47).entrySet()) {
                assertEquals(prior.get(pair.getValue()), control.get(pair.getKey()), pair.getKey());
            }
            assertEquals(legacy.get("rows"), control.get("rows"));
            var federal = off.controller.getAcceptedProjectionSnapshot();
            var rows = JSON.writeValueAsString(control.get("rows")).replace("\"off\":true", "\"off\":false");
            for (var code : List.of("AK", "FL", "NV", "NH", "SD", "TN", "TX", "WY")) {
                var state = StateTaxJurisdiction.valueOf(code);
                var suffix = "-" + code + "-" + profile;
                var niit = fixtures.create("I06" + suffix).plan();
                IndependentTaxProjection.requireDetailedProfile(niit);
                var modeled = off.observe("I06" + suffix, fixtures.create("I06" + suffix));
                assertEquals("CALCULATED", modeled.get("outcome"), modeled::toString);
                var detailed = off.controller.getAcceptedProjectionSnapshot().annual().years().getFirst();
                assertEquals(state, detailed.state().jurisdiction());
                assertEquals(0, detailed.stateTax().signum());
                var receipt = detailed.sources().stream().filter(s -> s.niit() != null).findFirst().orElseThrow().niit();
                assertTrue(receipt.boundedExclusions().brokerage());
                assertEquals(0, new java.math.BigDecimal(profile.equals("positiveBelow") ? "0" : "218.88")
                        .compareTo(receipt.tax()));
                for (var route : List.of("I05null", "I05bas", "I05")) {
                    var probe = route + suffix;
                    for (boolean enabled : List.of(false, true)) {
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
                        assertEquals(FinancialCapabilityResolution.State.SHARED_ZERO, decision.state());
                        assertEquals(FinancialCapabilityResolution.Niit.EXPLICIT_OFF, decision.niit());
                        assertEquals(FinancialCapabilityResolution.Boundary.EXECUTION_REQUIRED, decision.boundary());
                        var result = session.observe(probe, new CompatibilityFixtures.Scenario(plan, enabled));
                        assertEquals("CALCULATED", result.get("outcome"), result::toString);
                        var accepted = session.controller.getAcceptedProjectionSnapshot();
                        assertEquals(4, accepted.version());
                        assertEquals(1, accepted.annual().schemaVersion());
                        assertEquals("INDEPENDENT_" + code + "_DETAILED_NIIT_OFF_V1", accepted.provenance());
                        assertEquals(mode, accepted.restoreInputs().getFinancialCalculationMode());
                        assertEquals(inputs.document(), CompleteProjectionSnapshot.freeze(accepted.restoreInputs()));
                        assertEquals(rows, JSON.writeValueAsString(result.get("rows")), probe);
                        assertEquals(CompleteProjectionSnapshot.digest(rows), result.get("replay"));
                        assertEquals(control.get("ledgerDigest"), result.get("ledgerDigest"));
                        assertEquals(federal.annual().accounts(), accepted.annual().accounts());
                        assertEquals(federal.annual().years().getFirst().sources(), accepted.annual().years().getFirst().sources());
                        checkEvidence(accepted, state, profile);
                        if (state == StateTaxJurisdiction.FL && route.equals("I05") && !enabled) {
                            ApprovedAdmissions.verifyAccepted(result, probe, ApprovedAdmissions.DETAILED_B.get(probe));
                            var folder = Files.createDirectories(Path.of("target", "2ab-observations"));
                            Files.writeString(folder.resolve(probe + ".json"), JSON.writeValueAsString(result));
                        }
                    }
                }
            }
        }
    }

    private static void checkEvidence(CompleteProjectionSnapshot snapshot, StateTaxJurisdiction state, String profile) {
        var disclosure = snapshot.independentTaxDisclosure();
        assertTrue(disclosure.contains(state.displayName() + " | NIIT: Not Modeled"));
        assertTrue(disclosure.contains("Brokerage basis is unknown. Unmodeled income and gains are excluded."));
        var year = snapshot.annual().years().getFirst();
        assertEquals(state, year.state().jurisdiction());
        assertEquals(StateTaxCalculationStatus.CALCULATED, year.state().status());
        assertEquals(0, year.state().incomeTax().signum());
        assertEquals(0, year.stateTax().signum());
        var rules = year.state().limitations().getFirst();
        assertTrue(rules.contains("Full-year " + state.displayName() + " resident."));
        assertTrue(rules.contains(state == StateTaxJurisdiction.FL ? "Florida does not impose individual state income tax."
                : "no-general-individual-income-tax-2026-v1; modeled tax year: 2030."));
        assertTrue(year.sources().stream().allMatch(s -> s.niit() == null && s.calculationMode() == null));
        var payment = year.sources().stream().filter(s -> s.conditionalBenefit() != null).findFirst().orElseThrow()
                .conditionalBenefit();
        assertEquals(PersonReference.PRIMARY, payment.recipient());
        assertEquals(12, payment.months());
        money("14400", payment.gross());
        money("5760", payment.taxable());
        money("10000", payment.annuityBasis().opening());
        money("8640", payment.annuityBasis().recovery());
        money("1360", payment.annuityBasis().closing());
        var pensions = year.sources().stream().filter(s -> s.pension() != null).toList();
        boolean pension = profile.endsWith("Pension");
        assertEquals(pension ? 1 : 0, pensions.size());
        if (pension) {
            var paid = pensions.getFirst();
            assertEquals(AccountOwnership.PRIMARY, paid.owner());
            assertEquals(paid.owner(), paid.pension().owner());
            money("36000", paid.gross());
            money("36000", paid.taxable());
        }
        boolean below = profile.endsWith("Below");
        money(below ? "0" : "294240", year.roth());
        assertEquals(year.requestedRoth(), year.roth());
        money("0", year.spouseRoth());
        money(below ? "5760" : pension ? "336000" : "300000", year.medicare().magi());
        money(below ? "4869.60" : "10639.20", year.medicare().total());
        assertEquals(2, year.medicare().participants());
        for (var source : year.sources()) {
            if (source.account() == null) continue;
            assertEquals(AccountOwnership.PRIMARY, source.owner());
            var account = snapshot.annual().accounts().get(source.account().account());
            if (source.destination() != null) {
                assertEquals(AccountType.TRADITIONAL_IRA, account.type());
                assertEquals(AccountType.ROTH_IRA, snapshot.annual().accounts().get(source.destination().account()).type());
            } else {
                assertEquals(AccountType.BROKERAGE, account.type());
                assertNull(source.taxable());
            }
        }
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> expected + " vs " + actual);
    }

    @Test
    void sameTaxDoesNotPermitSubstitutingResidenceRulesOrPaymentHistory() throws Exception {
        var fixtures = new CompatibilityFixtures(scratch);
        try (var session = new TaxCompatibilityTest.Session(scratch, false)) {
            var tx = "I05-TX-positivePension";
            session.observe(tx, fixtures.create(tx));
            var original = session.controller.getAcceptedProjectionSnapshot();
            var text = JSON.writeValueAsString(original.annual());
            var altered = text.replace("no-general-individual-income-tax-2026-v1",
                    "no-general-individual-income-tax-2026-v2");
            assertNotEquals(text, altered);
            reject(original, JSON.readValue(altered, RetainedProjectionSnapshot.class));
            for (var id : List.of("I05-FL-positivePension", "I05-TX-positive")) {
                session.observe(id, fixtures.create(id));
                reject(original, session.controller.getAcceptedProjectionSnapshot().annual());
            }
        }
    }

    private static void reject(CompleteProjectionSnapshot original, RetainedProjectionSnapshot other) {
        var failure = assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot(
                original.version(), original.id(), original.owner(), original.sourcePlanId(), original.acceptedAt(),
                original.inputsDocument(), original.inputDigest(), original.provenance(), other,
                original.nonInvestable(), original.summary(), original.people()));
        assertTrue(failure.getMessage().contains("frozen economic replay"), failure::getMessage);
    }

    @Test
    void disposablePlans() throws Exception {
        var fixtures = new CompatibilityFixtures(scratch);
        var repository = new JsonRetirementPlanRepository();
        var samples = Path.of("docs", "STATE-RESTORE-2A-samples");
        for (var id : List.of("I05null-FL-positivePension", "I05bas-TX-positive", "I05-NH-positiveBelow")) {
            var plan = fixtures.create(id).plan();
            var file = Files.copy(samples.resolve(id + ".json"), scratch.resolve(id + ".json"));
            var loaded = repository.load(file);
            assertEquals(CompleteProjectionSnapshot.freeze(plan), CompleteProjectionSnapshot.freeze(loaded));
            try (var session = new TaxCompatibilityTest.Session(scratch, false)) {
                var result = session.observe(id, new CompatibilityFixtures.Scenario(loaded, false));
                assertEquals("CALCULATED", result.get("outcome"), result::toString);
                if (id.endsWith("Below")) StateAdmissionTest.verifyHistory(scratch, session.controller,
                        session.controller.getAcceptedProjectionSnapshot());
            }
        }
    }
}
