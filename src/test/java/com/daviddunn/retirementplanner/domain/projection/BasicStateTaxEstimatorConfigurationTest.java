package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.montecarlo.MonteCarloPlanDocument;
import com.daviddunn.retirementplanner.app.projection.BasicEstimatedProjectionInputs;
import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.socialsecurity.RetirementPlanScenarioCopyService;
import com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisFingerprintService;
import com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind;
import com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultStore;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions.Readiness;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions.Review;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.persistence.JsonAnalysisSnapshotRepository;
import com.daviddunn.retirementplanner.persistence.JsonApplicationSettingsRepository;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class BasicStateTaxEstimatorConfigurationTest {
    private static final ObjectMapper JSON = new ObjectMapper().registerModule(new JavaTimeModule());

    @ParameterizedTest
    @ValueSource(strings = {
            "\"planningRate\":20.0001", "\"planningRate\":-0.001", "\"planningRate\":null", "\"planningRate\":\"4.25\"",
            "\"planningRate\":NaN", "\"planningRate\":Infinity",
            "\"configurationVersion\":2", "\"configurationVersion\":1.0", "\"jurisdiction\":\"DC\"", "\"jurisdiction\":0",
            "\"indexDeduction\":null", "\"indexDeduction\":1", "\"review\":\"UNKNOWN\"", "\"startingDeduction\":-0.01",
            "\"pensionAnnuityInclusion\":101", "\"socialSecurityInclusion\":-1", "\"pretaxDistributionInclusion\":null",
            "\"rothConversionInclusion\":\"100\""
    })
    void strictWireRejectsInvalidValues(String replacement) throws Exception {
        var valid = JSON.writeValueAsString(settings(StateTaxJurisdiction.MI, Review.ACCEPTED, "4.25"));
        var key = replacement.substring(0, replacement.indexOf(':'));
        var invalid = valid.replaceFirst(java.util.regex.Pattern.quote(key) + ":[^,}]+",
                java.util.regex.Matcher.quoteReplacement(replacement));
        assertNotEquals(valid, invalid);
        assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                () -> JSON.readValue(invalid, BasicStateTaxEstimatorAssumptions.class));
    }

    @Test
    void missingAndDuplicateFieldsDoNotDefault() throws Exception {
        var valid = JSON.writeValueAsString(settings(StateTaxJurisdiction.MI, Review.ACCEPTED, "20.0000"));
        for (var field : List.of("configurationVersion", "indexDeduction", "review", "pensionAnnuityInclusion")) {
            var invalid = valid.replaceFirst("\"" + field + "\":[^,}]+,?", "");
            if (invalid.endsWith(",}")) invalid = invalid.substring(0, invalid.length() - 2) + "}";
            assertNotEquals(valid, invalid);
            var document = invalid;
            assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                    () -> JSON.readValue(document, BasicStateTaxEstimatorAssumptions.class));
        }
        var duplicate = valid.replaceFirst("\\{", "{\"planningRate\":0,");
        assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                () -> JSON.readValue(duplicate, BasicStateTaxEstimatorAssumptions.class));
        assertThrows(IllegalArgumentException.class, () -> settings(StateTaxJurisdiction.MI, Review.ACCEPTED, "20.0001"));
    }

    @Test
    void planSaveSaveAsAndFreshOpenRetainDormantConfigurationAndHistory(@TempDir Path dir) throws Exception {
        var fixture = predecessor(FinancialCalculationMode.BASIC);
        var legacy = JSON.writeValueAsString(fixture.restoreExecutionPlan());
        assertFalse(legacy.contains("basicStateTaxEstimatorAssumptions"));
        assertNull(JSON.readValue(legacy, RetirementPlan.class).getBasicStateTaxEstimatorAssumptions());
        assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class, () -> JSON.readValue(
                legacy.replaceFirst("\\{", "{\"basicStateTaxEstimatorAssumptions\":null,"), RetirementPlan.class));

        var controller = controller(dir.resolve("original"));
        LegacyDetailedStateHistoryFixture.open(controller, dir.resolve("legacy-source.json"), fixture, null);
        var plan = controller.getCurrentPlan();
        var accepted = controller.getAcceptedProjectionSnapshot();
        assertEquals(fixture.inputDigest(), accepted.inputDigest());
        assertThrows(IllegalArgumentException.class, () -> BasicEstimatedProjectionInputs.freeze(plan));
        assertTrue(accepted.restoreProjection().getFirstYear().stateTaxCalculation().isPresent());
        long revision = controller.getSourcePlanRevision();
        var draft = settings(StateTaxJurisdiction.MI, Review.DRAFT, "0.0000");
        controller.applyBasicStateTaxEstimatorAssumptions(plan, draft);
        assertTrue(controller.isModified());
        assertEquals(revision, controller.getSourcePlanRevision());
        assertSame(accepted, controller.getAcceptedProjectionSnapshot());
        var original = dir.resolve("original-plan.json");
        controller.finishPlanSave(controller.preparePlanSave(original, true).toCompletableFuture().get(15, TimeUnit.SECONDS));
        assertEquals(draft, new JsonRetirementPlanRepository().load(original).getBasicStateTaxEstimatorAssumptions());

        var reviewed = settings(StateTaxJurisdiction.MI, Review.ACCEPTED, "20.0000");
        controller.applyBasicStateTaxEstimatorAssumptions(plan, reviewed);
        controller.finishPlanSave(controller.preparePlanSave(original, false).toCompletableFuture().get(15, TimeUnit.SECONDS));
        var fork = dir.resolve("forked-plan.json");
        controller.finishPlanSave(controller.preparePlanSave(fork, true).toCompletableFuture().get(15, TimeUnit.SECONDS));
        var fresh = controller(dir.resolve("reopened"));
        fresh.finishPlanOpen(fresh.preparePlanOpen(fork).toCompletableFuture().get(15, TimeUnit.SECONDS));
        fresh.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertEquals(reviewed, fresh.getCurrentPlan().getBasicStateTaxEstimatorAssumptions());
        assertEquals(accepted.annual(), fresh.getAcceptedProjectionSnapshot().annual());
        assertEquals(accepted.inputDigest(), fresh.getAcceptedProjectionSnapshot().inputDigest());
        var copy = new RetirementPlanScenarioCopyService().copyAsScenario(fresh.getCurrentPlan());
        assertEquals(reviewed, copy.getBasicStateTaxEstimatorAssumptions());
        copy.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        assertEquals(reviewed, copy.getBasicStateTaxEstimatorAssumptions());
        select(copy, StateTaxJurisdiction.FL);
        assertEquals(Readiness.RESIDENCE_MISMATCH, BasicStateTaxEstimatorAssumptions.readiness(
                copy.getBasicStateTaxEstimatorAssumptions(), StateTaxJurisdiction.FL));
        assertEquals(reviewed, copy.getBasicStateTaxEstimatorAssumptions());
        controller.getPlanPreferenceWrite().toCompletableFuture().get(15, TimeUnit.SECONDS);
        fresh.getPlanPreferenceWrite().toCompletableFuture().get(15, TimeUnit.SECONDS);
    }

    @Test
    void historySwapRetainsPlanOwnedSettingsAndFrozenFinancialRows(@TempDir Path dir) throws Exception {
        var controller = controller(dir.resolve("controller"));
        var michigan = predecessor(FinancialCalculationMode.BASIC);
        var florida = LegacyDetailedStateHistoryFixture.florida(michigan);
        LegacyDetailedStateHistoryFixture.open(controller, dir.resolve("legacy-swap-source.json"), michigan, florida);
        var plan = controller.getCurrentPlan();
        var accepted = settings(StateTaxJurisdiction.MI, Review.ACCEPTED, "4.200");
        controller.applyBasicStateTaxEstimatorAssumptions(plan, accepted);

        assertEquals(michigan.inputDigest(), controller.getAcceptedProjectionSnapshot().inputDigest());
        assertNotEquals(michigan.id(), florida.id());
        var file = dir.resolve("history.json");
        controller.finishPlanSave(controller.preparePlanSave(file, true).toCompletableFuture().get(15, TimeUnit.SECONDS));
        controller.getSnapshotCopyCompletion().toCompletableFuture().get(15, TimeUnit.SECONDS);
        for (var expected : List.of(florida, michigan)) {
            assertTrue(controller.commitProjectionSwap(
                    controller.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
            var active = controller.getCurrentPlan();
            assertEquals(accepted, active.getBasicStateTaxEstimatorAssumptions());
            var residence = active.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction();
            assertEquals(expected == michigan ? Readiness.ACCEPTED : Readiness.RESIDENCE_MISMATCH,
                    BasicStateTaxEstimatorAssumptions.readiness(accepted, residence));
            assertEquals(expected.annual(), controller.getAcceptedProjectionSnapshot().annual());
            assertEquals(expected.inputDigest(), controller.getAcceptedProjectionSnapshot().inputDigest());
            assertFalse(controller.getAcceptedProjectionSnapshot().federalOnly());
            assertEquals(FinancialCalculationMode.BASIC,
                    controller.getAcceptedProjectionSnapshot().restoreInputs().getFinancialCalculationMode());
            controller.finishPlanSave(controller.preparePlanSave(file, false).toCompletableFuture().get(15, TimeUnit.SECONDS));
        }
        controller.getPlanPreferenceWrite().toCompletableFuture().get(15, TimeUnit.SECONDS);
    }

    @ParameterizedTest
    @CsvSource({"BASIC,true", "ADVANCED,true", "BASIC,false", "ADVANCED,false"})
    void everyExistingProfileKeepsFinancialEvidenceAndFingerprints(FinancialCalculationMode mode, boolean on) throws Exception {
        var plan = predecessor(mode).restoreExecutionPlan();
        var fingerprint = new AnalysisFingerprintService();
        for (var state : StateTaxJurisdiction.productionChoices()) {
            if (state == StateTaxJurisdiction.AR) continue;
            select(plan, state);
            plan.setBasicStateTaxEstimatorAssumptions(null);
            var financial = priced(plan, on);
            var document = CompleteProjectionSnapshot.freeze(plan);
            var monteCarlo = MonteCarloPlanDocument.capture(plan);
            var socialSecurity = fingerprint.fingerprint(AnalysisKind.COUPLE_EXHAUSTIVE, plan,
                    AnalysisFingerprintService.Inputs.none());
            for (var configuration : List.of(settings(state, Review.ACCEPTED, "4.2500"),
                    settings(state == StateTaxJurisdiction.MI ? StateTaxJurisdiction.FL : StateTaxJurisdiction.MI,
                            Review.DRAFT, "17.500"))) {
                plan.setBasicStateTaxEstimatorAssumptions(configuration);
                assertEquals(financial, priced(plan, on), state.name());
                assertEquals(document, CompleteProjectionSnapshot.freeze(plan));
                assertEquals(monteCarlo, MonteCarloPlanDocument.capture(plan));
                assertEquals(socialSecurity, fingerprint.fingerprint(AnalysisKind.COUPLE_EXHAUSTIVE, plan,
                        AnalysisFingerprintService.Inputs.none()));
            }
        }
    }

    @Test
    void arkansasFundingStaysUnchanged() {
        var plan = ArkansasProjectionIntegrationTest.surplusPlan("200000", 1);
        var engine = ArkansasProjectionIntegrationTest.validationEngine();
        var before = RetainedProjectionSnapshot.captureArkansas(engine.project(plan));
        plan.setBasicStateTaxEstimatorAssumptions(settings(StateTaxJurisdiction.AR, Review.ACCEPTED, "19"));
        assertEquals(before, RetainedProjectionSnapshot.captureArkansas(engine.project(plan)));
    }

    @Test
    void dormantInputsDoNotChangeAdvancedStateOrFederalAdmission() throws Exception {
        var plan = predecessor(FinancialCalculationMode.ADVANCED).restoreExecutionPlan();
        select(plan, StateTaxJurisdiction.CO);
        var engine = new ProjectionEngine();
        var original = assertThrows(IllegalArgumentException.class, () -> engine.project(plan));
        plan.setBasicStateTaxEstimatorAssumptions(settings(StateTaxJurisdiction.CO, Review.ACCEPTED, "0"));
        var after = assertThrows(IllegalArgumentException.class, () -> engine.project(plan));
        assertEquals(original.getClass(), after.getClass());
        assertEquals(original.getMessage(), after.getMessage());

        var expanded = FederalOnlyExecutionTest.expandedEmployerPlan(true, false);
        expanded.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        var federal = assertThrows(RuntimeException.class, () -> engine.projectFederalOnly(expanded));
        expanded.setBasicStateTaxEstimatorAssumptions(settings(StateTaxJurisdiction.FL, Review.ACCEPTED, "0"));
        var federalAfter = assertThrows(RuntimeException.class, () -> engine.projectFederalOnly(expanded));
        assertEquals(federal.getClass(), federalAfter.getClass());
        assertEquals(federal.getMessage(), federalAfter.getMessage());
    }

    private static RetainedProjectionSnapshot priced(RetirementPlan plan, boolean on) {
        var engine = new ProjectionEngine();
        return on ? RetainedProjectionSnapshot.capture(engine.project(plan))
                : RetainedProjectionSnapshot.captureFederalOnly(assertInstanceOf(ProjectionExecutionResult.Completed.class,
                        engine.projectFederalOnly(plan)));
    }

    private static void select(RetirementPlan plan, StateTaxJurisdiction state) {
        plan.setPlanningAssumptions(plan.getPlanningAssumptions().withStateTaxAssumptions(StateTaxAssumptions.simplified(state)));
    }

    private static CompleteProjectionSnapshot predecessor(FinancialCalculationMode mode) throws Exception {
        var name = "/state-est-b0/michigan-" + mode.name().toLowerCase(java.util.Locale.ROOT) + ".json";
        try (var input = BasicStateTaxEstimatorConfigurationTest.class.getResourceAsStream(name)) {
            assertNotNull(input);
            return JSON.readValue(input, CompleteProjectionSnapshot.class);
        }
    }

    private static BasicStateTaxEstimatorAssumptions settings(StateTaxJurisdiction state, Review review, String rate) {
        return new BasicStateTaxEstimatorAssumptions(1, state, new BigDecimal(rate), new BigDecimal("12.3400"),
                new BigDecimal("100.000"), new BigDecimal("35.050"), new BigDecimal("0.000"),
                new BigDecimal("1234.5600"), true, review);
    }

    private static ApplicationController controller(Path folder) {
        return new ApplicationController(new JsonRetirementPlanRepository(),
                new JsonApplicationSettingsRepository(folder.resolve("settings")),
                new AnalysisResultStore(new JsonAnalysisSnapshotRepository(folder.resolve("analysis"))));
    }
}
