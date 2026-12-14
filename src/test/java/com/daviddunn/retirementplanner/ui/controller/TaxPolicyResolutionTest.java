package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.montecarlo.MonteCarloPlanDocument;
import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.TaxPolicyResolution;
import com.daviddunn.retirementplanner.app.socialsecurity.RetirementPlanScenarioCopyService;
import com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisFingerprintService;
import com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind;
import com.daviddunn.retirementplanner.application.settings.ApplicationTheme;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions.Readiness;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.tax.*;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

import static com.daviddunn.retirementplanner.app.projection.TaxPolicyResolution.fresh;
import static com.daviddunn.retirementplanner.domain.tax.LegacyTaxPolicyCompatibility.Unresolved.*;
import static org.junit.jupiter.api.Assertions.*;

class TaxPolicyResolutionTest {
    @TempDir Path directory;
    private CompatibilityFixtures fixtures;

    @BeforeEach
    void setup() throws Exception {
        fixtures = new CompatibilityFixtures(directory);
    }

    @ParameterizedTest
    @CsvSource({
            "I01, OFF, OFF", "I02, OFF, ON",
            "I03, ESTIMATOR, OFF", "I04, ESTIMATOR, ON",
            "I05, FIFTY_STATES, OFF", "I06, FIFTY_STATES, ON"
    })
    void independentAlwaysWinsEvenIfUnsupported(String route, StateIncomeTaxMode method, NiitCalculationMode niit)
            throws Exception {
        for (String suffix : new String[]{"bas", "adv", "null"}) {
            var plan = fixtures.create(route + suffix + "-MI-single").plan();
            var original = CompleteProjectionSnapshot.freeze(plan);
            var result = fresh(plan, null);
            assertEquals(result, fresh(plan, true));
            assertEquals(result, fresh(plan, false));
            assertEquals(Optional.ofNullable(plan.getFinancialCalculationMode()), result.rawMode());
            assertEquals(plan.getIndependentTaxPolicy(), result.independent().orElseThrow());
            assertTrue(result.applicablePreference().isEmpty());
            var pair = new TaxCalculationOptions(method, niit);
            assertEquals(new LegacyTaxPolicyCompatibility.ConfiguredIntent(pair), result.intent());
            assertEquals(pair, result.prospective().orElseThrow());
            assertEquals(original, CompleteProjectionSnapshot.freeze(plan));
        }
    }

    @ParameterizedTest
    @CsvSource({
            "L01-MI-single, OFF, OFF", "L02-MI-single, ESTIMATOR, OFF",
            "L03-MI-single, OFF, ON", "L04-MI-single, FIFTY_STATES, ON",
            "U01-MI-single, OFF, OFF", "U02-MI-single, FIFTY_STATES, OFF",
            "U01-FL-annuity, OFF, ON", "U02-FL-annuity, FIFTY_STATES, ON"
    })
    void rawLegacyPresenceAndProspectiveBehavior(String id, StateIncomeTaxMode method, NiitCalculationMode niit)
            throws Exception {
        var scenario = fixtures.create(id);
        var plan = scenario.plan();
        var result = fresh(plan, scenario.enabled());
        assertEquals(scenario.enabled(), result.applicablePreference().orElseThrow());
        var pair = new TaxCalculationOptions(method, niit);
        assertEquals(pair, result.prospective().orElseThrow());
        assertTrue(result.independent().isEmpty());
        if (id.startsWith("U")) {
            assertTrue(result.rawMode().isEmpty());
            assertEquals(AMBIGUOUS_LEGACY_MODE, result.intent());
            assertNull(plan.getFinancialCalculationMode());
            assertNotEquals(pair, fresh(plan, !scenario.enabled()).prospective().orElseThrow());
            plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
            assertTrue(result.rawMode().isEmpty());
        } else {
            assertEquals(new LegacyTaxPolicyCompatibility.ConfiguredIntent(pair), result.intent());
            assertNotEquals(pair, fresh(plan, !scenario.enabled()).prospective().orElseThrow());
            assertEquals(MISSING_STATE_TAX_PREFERENCE, fresh(plan, null).intent());
        }
    }

    @ParameterizedTest
    @CsvSource({"single, ACCEPTED", "reviewDraft, NEEDS_REVIEW", "noReview, UNCONFIGURED",
            "reviewMismatch, RESIDENCE_MISMATCH"})
    void readinessIsSeparateFromTheRequest(String profile, Readiness readiness) throws Exception {
        for (String route : new String[]{"L02", "I03", "I04"}) {
            var plan = fixtures.create(route + "-MI-" + profile).plan();
            var resolution = fresh(plan, true);
            assertEquals(StateIncomeTaxMode.ESTIMATOR, resolution.prospective().orElseThrow().stateMode());
            assertEquals(readiness, resolution.estimatorReadiness().orElseThrow());
        }
    }

    @Test
    void unresolvedAndInvalidDoNotDefault() throws Exception {
        var plan = fixtures.create("U01-MI-single").plan();
        assertEquals(AMBIGUOUS_LEGACY_MODE, fresh(plan, null).intent());
        assertTrue(fresh(plan, null).prospective().isEmpty());
        assertThrows(NullPointerException.class, () -> fresh(null, false));
        var options = new TaxCalculationOptions(StateIncomeTaxMode.FIFTY_STATES, NiitCalculationMode.OFF);
        assertThrows(IllegalArgumentException.class, () -> new IndependentPlanTaxPolicy(2, options));
        assertThrows(NullPointerException.class, () -> new IndependentPlanTaxPolicy(1, null));
        assertThrows(IllegalArgumentException.class, () -> StateIncomeTaxMode.fromWire("INDIVIDUAL_STATE"));
        assertEquals("50_STATES", options.stateMode().wireValue());
    }

    @Test
    void missingModeSurvivesSaveOpenAndPassiveInspection() throws Exception {
        var repository = new JsonRetirementPlanRepository();
        var file = directory.resolve("legacy.json");
        repository.save(fixtures.create("U02-MI-single").plan(), file);
        var original = Files.readAllBytes(file);
        assertFalse(new ObjectMapper().readTree(original).has("financialCalculationMode"));
        var plan = repository.load(file);
        try (var session = new TaxCompatibilityTest.Session(directory, true)) {
            var controller = session.controller;
            controller.newPlan(plan);
            var revision = controller.getSourcePlanRevision();
            var dirty = controller.isModified();
            var setting = controller.getSettingsService().taxPreference();
            assertFalse(controller.selectsFreshBasicEstimate());
            assertTrue(fresh(plan, setting.enabled()).rawMode().isEmpty());
            assertNull(plan.getFinancialCalculationMode());
            assertNull(controller.getAcceptedProjectionSnapshot());
            assertNull(controller.peekCurrentProjection());
            assertEquals(revision, controller.getSourcePlanRevision());
            assertEquals(dirty, controller.isModified());
            assertEquals(setting, controller.getSettingsService().taxPreference());
        }
        repository.save(plan, file);
        assertArrayEquals(original, Files.readAllBytes(file));
    }

    @Test
    void acceptedRolesRemainIndependentAfterPreferenceChangeAndBothSwaps() throws Exception {
        var mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var controller = session.controller;
            var plan = fixtures.create("L03-MI-single").plan();
            controller.newPlan(plan);
            assertNotNull(controller.getCurrentProjection());
            var legacy = controller.getAcceptedProjectionSnapshot();
            controller.saveCurrentAsBaseline("Federal");
            plan.setIndependentTaxPolicy(fixtures.create("I05-MI-single").plan().getIndependentTaxPolicy());
            controller.markModified();
            controller.invalidateProjection();
            assertNull(controller.getCurrentProjection());
            var run = controller.beginIndependentTaxProjection();
            run.completion().toCompletableFuture().get(30, TimeUnit.SECONDS);
            assertEquals(ApplicationController.ControlledProjectionStatus.ACCEPTED,
                    controller.finishControlledArkansasProjection(run));
            var independent = controller.getAcceptedProjectionSnapshot();
            controller.saveAs(directory.resolve("roles.json"));
            controller.getSettingsService().savePreferences(ApplicationTheme.LIGHT, null, null, false,
                    FinancialCalculationMode.BASIC, true).toCompletableFuture().get();
            for (var expected : new CompleteProjectionSnapshot[]{independent, legacy, independent}) {
                if (!controller.getAcceptedProjectionSnapshot().id().equals(expected.id())) {
                    if (controller.isModified()) controller.save();
                    var swap = controller.prepareProjectionSwap().toCompletableFuture().get(30, TimeUnit.SECONDS);
                    assertTrue(controller.commitProjectionSwap(swap));
                }
                var active = controller.getCurrentPlan();
                var current = controller.getAcceptedProjectionSnapshot();
                var baseline = active.getProjectionComponents().get(active.getBaseline().getProjectionSnapshotId());
                assertEquals(expected.id(), current.id());
                assertEquals(expected == legacy ? independent.id() : legacy.id(), baseline.id());
                var graph = mapper.writeValueAsBytes(active);
                var history = mapper.writeValueAsBytes(active.getProjectionComponents());
                var setting = controller.getSettingsService().taxPreference();
                var dirty = controller.isModified();
                var revision = controller.getSourcePlanRevision();
                var displayed = controller.peekCurrentProjection();
                for (var snapshot : new CompleteProjectionSnapshot[]{current, baseline}) {
                    var evidence = TaxPolicyResolution.historical(snapshot);
                    assertEquals(evidence, TaxPolicyResolution.historical(snapshot));
                    assertEquals(snapshot.version(), evidence.authority());
                    assertEquals(snapshot.annual().schemaVersion(), evidence.annualSchema());
                    assertEquals(snapshot.provenance(), evidence.provenance());
                    assertEquals(CompleteProjectionSnapshot.digest(snapshot.inputsDocument()), evidence.inputDigest());
                    assertEquals(snapshot.id().equals(independent.id()), evidence.independent().isPresent());
                }
                fresh(active, setting.enabled());
                assertArrayEquals(graph, mapper.writeValueAsBytes(active));
                assertArrayEquals(history, mapper.writeValueAsBytes(active.getProjectionComponents()));
                assertSame(current, controller.getAcceptedProjectionSnapshot());
                assertSame(baseline, active.getProjectionComponents().get(active.getBaseline().getProjectionSnapshotId()));
                assertSame(displayed, controller.peekCurrentProjection());
                assertEquals(dirty, controller.isModified());
                assertEquals(revision, controller.getSourcePlanRevision());
                assertEquals(setting, controller.getSettingsService().taxPreference());
                assertTrue(controller.blocksFreshBasicAnalysis());
            }
        }
    }

    @Test
    void analyzerCopiesAndFingerprintsHaveDifferentBoundaries() throws Exception {
        var plan = fixtures.create("I03-MI-singleSS").plan();
        var copy = new RetirementPlanScenarioCopyService().copy(plan);
        assertEquals(fresh(plan, true), fresh(copy, false));
        assertNotSame(plan.getHousehold(), copy.getHousehold());
        var mc = MonteCarloPlanDocument.read(MonteCarloPlanDocument.capture(plan));
        assertEquals(plan.getIndependentTaxPolicy(), mc.getIndependentTaxPolicy());
        assertNull(mc.getBasicStateTaxEstimatorAssumptions());
        var fingerprints = new AnalysisFingerprintService();
        var date = LocalDate.of(2026, 1, 1);
        var inputs = new AnalysisFingerprintService.Inputs(BigDecimal.ONE, null, date, date, BigDecimal.ZERO,
                null, null, java.util.List.of(), java.util.List.of(), null);
        var ss = AnalysisKind.INDIVIDUAL_SOCIAL_SECURITY;
        assertEquals(fingerprints.fingerprint(ss, fixtures.create("L03-MI-singleSS").plan(), inputs),
                fingerprints.fingerprint(ss, copy, inputs));
        var failure = assertThrows(IllegalArgumentException.class, () -> fingerprints.fingerprint(
                AnalysisKind.INDIVIDUAL_DETERMINISTIC, copy, AnalysisFingerprintService.Inputs.none()));
        assertTrue(failure.getMessage().contains("independentTaxPolicy"));
        var baseline = fixtures.create("L03-MI-single").plan();
        assertEquals(FinancialCalculationMode.BASIC, FinancialCalculationPolicy.comparisonMode(plan, baseline));
        assertNotEquals(fresh(plan, false).prospective(), fresh(baseline, false).prospective());
    }
}
