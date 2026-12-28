package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultStore;
import com.daviddunn.retirementplanner.application.settings.ApplicationTheme;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.projection.IndependentTaxProjectionTest;
import com.daviddunn.retirementplanner.domain.tax.*;
import com.daviddunn.retirementplanner.persistence.JsonAnalysisSnapshotRepository;
import com.daviddunn.retirementplanner.persistence.JsonApplicationSettingsRepository;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.Arrays;
import java.util.concurrent.TimeUnit;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

class IndependentTaxPolicyPersistenceTest {
    @TempDir Path directory;

    static Stream<TaxCalculationOptions> policies() {
        return Arrays.stream(StateIncomeTaxMode.values()).flatMap(state ->
                Arrays.stream(NiitCalculationMode.values()).map(niit -> new TaxCalculationOptions(state, niit)));
    }

    @ParameterizedTest
    @MethodSource("policies")
    void productionSaveAndSaveAsPreserveEveryPolicy(TaxCalculationOptions options) throws Exception {
        var repository = new JsonRetirementPlanRepository();
        var controller = new ApplicationController(repository,
                new JsonApplicationSettingsRepository(directory.resolve("settings")),
                new AnalysisResultStore(new JsonAnalysisSnapshotRepository(directory.resolve("analysis"))));
        try {
            var original = directory.resolve("original.json");
            var fork = directory.resolve("fork.json");
            var plan = IndependentTaxProjectionTest.pensionPlan(true);
            var policy = new IndependentPlanTaxPolicy(1, options);
            var estimator = new BasicStateTaxEstimatorAssumptions(1, StateTaxJurisdiction.MI,
                    new BigDecimal("4.25"), BigDecimal.ZERO, BigDecimal.TEN, BigDecimal.TEN, BigDecimal.ZERO,
                    new BigDecimal("1200"), true, BasicStateTaxEstimatorAssumptions.Review.ACCEPTED);
            plan.setIndependentTaxPolicy(policy);
            plan.setBasicStateTaxEstimatorAssumptions(estimator);
            controller.newUserPlan(plan);
            assertNull(controller.getCurrentProjection());
            assertTrue(controller.blocksFreshBasicAnalysis());
            assertThrows(IllegalStateException.class,
                    () -> plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC));
            save(controller, original);
            var id = repository.load(original).getPlanId();
            var document = new ObjectMapper().readTree(Files.readString(original));
            assertEquals(options.stateMode().wireValue(), document.at("/independentTaxPolicy/options/stateMode").asText());
            assertEquals(options.niitMode().wireValue(), document.at("/independentTaxPolicy/options/niitMode").asText());

            controller.newPlan();
            controller.getSettingsService().savePreferences(ApplicationTheme.LIGHT, null, null, false,
                    FinancialCalculationMode.BASIC, false).toCompletableFuture().get(20, TimeUnit.SECONDS);
            controller.open(original);
            awaitRestore(controller);
            assertPlan(policy, estimator, controller.getCurrentPlan());
            assertEquals(id, controller.getCurrentPlan().getPlanId());
            assertNull(controller.getAcceptedProjectionSnapshot());
            assertTrue(controller.blocksFreshBasicAnalysis());
            if (options.stateMode() == StateIncomeTaxMode.ESTIMATOR && options.niitMode() == NiitCalculationMode.ON) {
                var run = controller.beginIndependentTaxProjection();
                run.completion().toCompletableFuture().get(30, TimeUnit.SECONDS);
                assertEquals(ApplicationController.ControlledProjectionStatus.ACCEPTED,
                        controller.finishControlledArkansasProjection(run));
                assertTrue(controller.getAcceptedProjectionSnapshot().independentTaxDisclosure()
                        .contains("Pension qualification has not been verified."));
            }

            save(controller, fork);
            controller.newPlan();
            controller.open(fork);
            awaitRestore(controller);
            assertPlan(policy, estimator, controller.getCurrentPlan());
            assertNotEquals(id, controller.getCurrentPlan().getPlanId());
            assertEquals(id, repository.load(original).getPlanId());
        } finally {
            close(controller);
        }
    }

    @Test
    void freshIndependentPlanDoesNotInheritLegacyMode() {
        var plan = com.daviddunn.retirementplanner.domain.factory.RetirementPlanFactory.createSinglePersonPlan();
        assertNull(plan.getFinancialCalculationMode());
        plan.setIndependentTaxPolicy(new IndependentPlanTaxPolicy(1,
                new TaxCalculationOptions(StateIncomeTaxMode.ESTIMATOR, NiitCalculationMode.ON)));
        new ApplicationController().newUserPlan(plan);
        assertNull(plan.getFinancialCalculationMode());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "{\"version\":1,\"options\":{\"stateMode\":\"FIFTY_STATES\",\"niitMode\":\"OFF\"}}",
            "{\"version\":1,\"options\":{\"stateMode\":\"OFF\",\"niitMode\":\"MAYBE\"}}",
            "{\"version\":1,\"options\":{\"stateMode\":\"OFF\"}}",
            "{\"version\":2,\"options\":{\"stateMode\":\"OFF\",\"niitMode\":\"OFF\"}}"
    })
    void invalidExplicitPolicyIsRefusedInsteadOfDefaulted(String json) throws Exception {
        var repository = new JsonRetirementPlanRepository();
        var path = directory.resolve("invalid.json");
        repository.save(IndependentTaxProjectionTest.pensionPlan(true), path);
        var mapper = new ObjectMapper();
        var root = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(Files.readString(path));
        root.set("independentTaxPolicy", mapper.readTree(json));
        Files.writeString(path, mapper.writeValueAsString(root));
        assertThrows(java.io.IOException.class, () -> repository.load(path));
    }

    @Test
    void legacyNullModeStaysAbsentAfterRepositoryRoundTrip() throws Exception {
        var repository = new JsonRetirementPlanRepository();
        var plan = com.daviddunn.retirementplanner.domain.factory.RetirementPlanFactory.createSinglePersonPlan();
        var path = directory.resolve("legacy.json");
        repository.save(plan, path);
        var original = new ObjectMapper().readTree(Files.readString(path));
        assertFalse(original.has("financialCalculationMode"));
        assertFalse(original.has("independentTaxPolicy"));
        var reopened = repository.load(path);
        assertNull(reopened.getFinancialCalculationMode());
        assertNull(reopened.getIndependentTaxPolicy());
        assertEquals(LegacyTaxPolicyCompatibility.Unresolved.AMBIGUOUS_LEGACY_MODE,
                LegacyTaxPolicyCompatibility.interpret(LegacyTaxPolicyCompatibility.Source.FRESH_CONFIGURATION,
                        reopened.getFinancialCalculationMode(), false));
    }

    @Test
    void legacyAndIndependentFederalAcceptedHistoryKeepTheirOwnRoles() throws Exception {
        var repository = new JsonRetirementPlanRepository();
        var controller = new ApplicationController(repository,
                new JsonApplicationSettingsRepository(directory.resolve("settings")),
                new AnalysisResultStore(new JsonAnalysisSnapshotRepository(directory.resolve("analysis"))));
        try {
            controller.getSettingsService().savePreferences(ApplicationTheme.LIGHT, null, null, false,
                    FinancialCalculationMode.ADVANCED, false).toCompletableFuture().get(20, TimeUnit.SECONDS);
            var plan = IndependentTaxProjectionTest.pensionPlan(true);
            var person = plan.getHousehold().getPrimaryPerson();
            person.removeIncomeSource(person.getIncomeSources().getFirst());
            plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("100000"));
            controller.newPlan(plan);
            assertNotNull(controller.getCurrentProjection());
            var legacy = controller.getAcceptedProjectionSnapshot();
            assertNotNull(legacy);
            assertFalse(legacy.independentTaxPolicy());
            controller.saveCurrentAsBaseline("Legacy federal-only");
            var policy = new IndependentPlanTaxPolicy(1, new TaxCalculationOptions(StateIncomeTaxMode.OFF, NiitCalculationMode.ON));
            plan.setIndependentTaxPolicy(policy);
            controller.markModified();
            controller.invalidateProjection();
            var run = controller.beginIndependentTaxProjection();
            run.completion().toCompletableFuture().get(20, TimeUnit.SECONDS);
            assertEquals(ApplicationController.ControlledProjectionStatus.ACCEPTED, controller.finishControlledArkansasProjection(run));
            var independent = controller.getAcceptedProjectionSnapshot();
            assertTrue(independent.independentFederalNiit());
            var file = directory.resolve("mixed.json");
            controller.saveAs(file);
            for (var original : java.util.List.of(legacy, independent)) {
                var swap = controller.prepareProjectionSwap().toCompletableFuture().get(20, TimeUnit.SECONDS);
                assertTrue(controller.commitProjectionSwap(swap));
                var restored = controller.getAcceptedProjectionSnapshot();
                assertEquals(original.id(), restored.id());
                assertEquals(original.inputDigest(), restored.inputDigest());
                assertEquals(original.annual(), restored.annual());
                assertEquals(original.restoreInputs().getIndependentTaxPolicy(), controller.getCurrentPlan().getIndependentTaxPolicy());
                assertTrue(controller.blocksFreshBasicAnalysis());
                controller.save();
            }
        } finally {
            close(controller);
        }
    }

    private static void close(ApplicationController controller) throws Exception {
        controller.getPlanPreferenceWrite().toCompletableFuture().get(20, TimeUnit.SECONDS);
        awaitRestore(controller);
        controller.getSnapshotCopyCompletion().toCompletableFuture().get(20, TimeUnit.SECONDS);
        assertTrue(controller.getAnalysisParameters().drain(Duration.ofSeconds(10)).complete());
        controller.getAnalysisParameters().shutdown();
        assertTrue(controller.getAnalysisResults().drain(Duration.ofSeconds(10)).safeToExit());
        controller.getAnalysisResults().shutdownAfterSuccessfulDrain();
    }

    private static void assertPlan(IndependentPlanTaxPolicy policy, BasicStateTaxEstimatorAssumptions estimator,
            RetirementPlan plan) {
        assertEquals(policy, plan.getIndependentTaxPolicy());
        assertEquals(estimator, plan.getBasicStateTaxEstimatorAssumptions());
        assertEquals(StateTaxJurisdiction.MI, plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction());
        assertEquals(FinancialCalculationMode.ADVANCED, plan.getFinancialCalculationMode());
    }

    private static void save(ApplicationController controller, Path path) throws Exception {
        controller.finishPlanSave(controller.preparePlanSave(path, true).toCompletableFuture().get(20, TimeUnit.SECONDS));
        controller.getSnapshotCopyCompletion().toCompletableFuture().get(20, TimeUnit.SECONDS);
    }

    private static void awaitRestore(ApplicationController controller) throws Exception {
        controller.getProjectionRestoration().toCompletableFuture().get(20, TimeUnit.SECONDS);
    }
}
