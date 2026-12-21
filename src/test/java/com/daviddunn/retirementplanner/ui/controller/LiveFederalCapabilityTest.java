package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.FinancialCapabilityResolution;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.projection.FederalRetirementCapability;
import com.daviddunn.retirementplanner.domain.projection.FederalRetirementCapability.Profile;
import com.daviddunn.retirementplanner.domain.projection.FundingFailure;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;
import com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult;
import com.daviddunn.retirementplanner.domain.tax.NiitUnsupportedInputException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class LiveFederalCapabilityTest {
    @TempDir Path directory;
    private CompatibilityFixtures fixtures;

    @BeforeEach
    void setup() throws Exception {
        fixtures = new CompatibilityFixtures(directory);
    }

    // Observe the existing engine predicate without replacing its answer or adding a production hook.
    private static final class Probe extends ProjectionEngine {
        int selections;
        RetirementPlan selected;
        Runnable duringSelection = () -> { };

        @Override
        public boolean requiresBoundedFederalNiit(RetirementPlan plan) {
            var callers = StackWalker.getInstance(StackWalker.Option.RETAIN_CLASS_REFERENCE)
                    .walk(frames -> frames.map(StackWalker.StackFrame::getDeclaringClass).toList());
            assertTrue(callers.contains(FederalRetirementCapability.class));
            assertTrue(callers.contains(FinancialCapabilityResolution.class));
            selections++;
            selected = plan;
            duringSelection.run();
            return super.requiresBoundedFederalNiit(plan);
        }

        @Override
        public ProjectionExecutionResult projectFederalOnly(RetirementPlan plan) {
            assertSame(selected, plan);
            return super.projectFederalOnly(plan);
        }
    }

    private static Probe observe(ApplicationController controller) throws ReflectiveOperationException {
        var field = ApplicationController.class.getDeclaredField("projectionEngine");
        field.setAccessible(true);
        var probe = new Probe();
        field.set(controller, probe);
        return probe;
    }

    @ParameterizedTest
    @CsvSource({
            "L03-MI-product-TRADITIONAL_401K-PRIMARY, ORDINARY, 2",
            "L03-MI-reportedOwner, IRA, 5",
            "L03-MI-product-SEP_IRA-PRIMARY, SEP_SIMPLE, 6",
            "L03-MI-product-SIMPLE_IRA-PRIMARY, SEP_SIMPLE, 6",
            "L03-MI-product-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY, PRETAX_EMPLOYER, 7",
            "L03-MI-successPrimaryDiesRmdLateReserveComboOwner-TRADITIONAL_401K-PRIMARY, PRETAX_EMPLOYER, 7",
            "L03-MI-product-ROTH_403B-PRIMARY, DESIGNATED_ROTH, 8",
            "L03-FL-all18Owner, BOUNDED_NIIT, 9",
            "L03-FL-all18SpouseDiesBen, BOUNDED_NIIT, 9"
    })
    void freshSelectionUsesTheWorkerDocumentAndRules(String id, Profile profile, int version) throws Exception {
        var plan = fixtures.create(id).plan();
        var inputs = FinancialCapabilityResolution.Inputs.capture(plan, false);
        var candidate = inputs.resolve();
        assertEquals(profile, candidate.federal().orElseThrow().profile());
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var controller = session.controller;
            controller.newPlan(plan);
            var probe = observe(controller);
            var projection = controller.getCurrentProjection();
            assertNotNull(projection);
            assertNotSame(plan, probe.selected);
            assertEquals(inputs.document(), CompleteProjectionSnapshot.freeze(probe.selected));
            var accepted = controller.getAcceptedProjectionSnapshot();
            assertEquals(version, accepted.version());
            assertEquals(inputs.document(), accepted.planDocument());
            if (profile != Profile.ORDINARY) {
                var worker = CompleteProjectionSnapshot.FrozenAdvancedIraInputs.decode(version, accepted.inputsDocument());
                var rules = candidate.facts().rules();
                assertEquals(rules.government(), worker.governmentRules().sha256());
                assertEquals(rules.niit(), worker.niitRules().sha256());
                assertEquals(rules.singleLife(), worker.beneficiaryRules().sha256());
            }
            assertSame(projection, controller.getCurrentProjection());
            assertSame(accepted, controller.getAcceptedProjectionSnapshot());
            assertEquals(1, probe.selections);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"revision", "document", "preference", "invalidation"})
    void staleSelectionCannotPublish(String change) throws Exception {
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var controller = session.controller;
            var plan = fixtures.create("L03-MI-singleBroker").plan();
            controller.newPlan(plan);
            var probe = observe(controller);
            var settings = controller.getSettingsService();
            var preference = settings.taxPreference();
            var original = CompleteProjectionSnapshot.freeze(plan);
            probe.duringSelection = () -> {
                assertNull(controller.peekCurrentProjection());
                switch (change) {
                    case "revision" -> controller.markModified();
                    case "document" -> plan.getAccountPortfolio().getAccounts().getLast().setCurrentBalance(BigDecimal.ZERO);
                    case "preference" -> {
                        settings.saveStateLocalIncomeTaxesEnabled(true).toCompletableFuture().join();
                        settings.saveStateLocalIncomeTaxesEnabled(false).toCompletableFuture().join();
                        assertNotEquals(preference, settings.taxPreference());
                    }
                    case "invalidation" -> controller.invalidateProjection();
                    default -> fail(change);
                }
            };
            assertNull(controller.getCurrentProjection());
            assertEquals(original, CompleteProjectionSnapshot.freeze(probe.selected));
            assertNull(controller.getAcceptedProjectionSnapshot());
            assertTrue(controller.getCurrentFundingFailure().isEmpty());
            probe.duringSelection = () -> { };
            assertNotNull(controller.getCurrentProjection());
            assertEquals(change.equals("document") ? 2 : 9, controller.getAcceptedProjectionSnapshot().version());
            assertEquals(2, probe.selections);
        }
    }

    @Test
    void editedCurrentAndFrozenBaselineReopenWithoutLiveSelection() throws Exception {
        var file = directory.resolve("history.json");
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var controller = session.controller;
            var plan = fixtures.create("L03-MI-singleBroker").plan();
            controller.newPlan(plan);
            assertNotNull(controller.getCurrentProjection());
            var first = controller.getAcceptedProjectionSnapshot();
            controller.saveCurrentAsBaseline("Bounded");
            plan.getAccountPortfolio().getAccounts().getLast().setCurrentBalance(BigDecimal.ZERO);
            controller.markModified();
            controller.invalidateProjection();
            assertNull(controller.peekCurrentProjection());
            assertNotNull(controller.getCurrentProjection());
            var second = controller.getAcceptedProjectionSnapshot();
            assertNotEquals(first.id(), second.id());
            assertEquals(9, first.version());
            assertEquals(2, second.version());
            controller.saveAs(file);
            controller.getSnapshotCopyCompletion().toCompletableFuture().get(30, TimeUnit.SECONDS);
            var probe = observe(controller);
            controller.open(file);
            controller.getProjectionRestoration().toCompletableFuture().get(30, TimeUnit.SECONDS);
            assertTrue(controller.isRestoredProjectionMode());
            assertNotNull(controller.getCurrentProjection());
            assertNotNull(controller.getBaselineProjection());
            assertEquals(second.id(), controller.getAcceptedProjectionSnapshot().id());
            assertEquals(first.id(), controller.getCurrentPlan().getBaseline().getProjectionSnapshotId());
            assertEquals(0, probe.selections);
        }
    }

    @Test
    void qualifiedWorkerOwnsRefusalShortfallAndFilingValidation() throws Exception {
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var controller = session.controller;
            var probe = observe(controller);
            controller.newPlan(fixtures.create("L03-FL-positivePension").plan());
            var refusal = assertThrows(NiitUnsupportedInputException.class, controller::getCurrentProjection);
            assertTrue(refusal.getMessage().contains("Generic pension inputs"));
            assertTrue(java.util.Arrays.stream(refusal.getStackTrace())
                    .anyMatch(frame -> frame.getMethodName().equals("projectFrozenAdvancedBoundedNiit")));
            assertNull(controller.getAcceptedProjectionSnapshot());
            controller.newPlan(fixtures.create("L03-MI-successPrimaryDiesRmdOwner-TRADITIONAL_IRA-PRIMARY").plan());
            assertNull(controller.getCurrentProjection());
            var failure = controller.getCurrentFundingFailure().orElseThrow();
            assertEquals(FundingFailure.Stage.WITHDRAWAL_ALLOCATION, failure.stage());
            assertEquals(2035, failure.calendarYear());
            assertNull(controller.getAcceptedProjectionSnapshot());
            controller.newPlan(fixtures.create("L03-MI-couplefileMARRIED_FILING_SEPARATELY").plan());
            var error = assertThrows(UnsupportedOperationException.class, controller::getCurrentProjection);
            assertEquals("Medicare IRMAA rules are unavailable for Married Filing Separately. "
                    + "Projections support Single and Married Filing Jointly only.", error.getMessage());
            assertNull(controller.getAcceptedProjectionSnapshot());
            assertTrue(controller.getCurrentFundingFailure().isEmpty());
            assertEquals(3, probe.selections);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I02-MI-single", "L04-AZ-arizona"})
    void independentAndDetailedStateBypassLegacySelection(String id) throws Exception {
        var scenario = fixtures.create(id);
        try (var session = new TaxCompatibilityTest.Session(directory, scenario.enabled())) {
            var controller = session.controller;
            var probe = observe(controller);
            if (scenario.plan().getIndependentTaxPolicy() != null) {
                controller.newPlan(scenario.plan());
                assertNull(controller.getCurrentProjection());
            }
            var result = session.observe(id, scenario);
            assertEquals(scenario.enabled() ? 2 : 4, result.get("authority"));
            assertEquals(0, probe.selections);
        }
    }
}
