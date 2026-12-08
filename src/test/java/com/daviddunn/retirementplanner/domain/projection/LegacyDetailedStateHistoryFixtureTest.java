package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultStore;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.persistence.JsonAnalysisSnapshotRepository;
import com.daviddunn.retirementplanner.persistence.JsonApplicationSettingsRepository;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class LegacyDetailedStateHistoryFixtureTest {
    @Test
    void historicalFixtureReopensEvenWhenFreshDispatchIsUnavailable(@TempDir Path folder) throws Exception {
        var controller = new ApplicationController(new JsonRetirementPlanRepository(),
                new JsonApplicationSettingsRepository(folder.resolve("settings.json")),
                new AnalysisResultStore(new JsonAnalysisSnapshotRepository(folder.resolve("results")))) {
            @Override
            public Projection getCurrentProjection() {
                throw new AssertionError("Historical fixture must not call fresh projection dispatch.");
            }
        };
        var golden = LegacyDetailedStateHistoryFixture.michigan(FinancialCalculationMode.BASIC);
        controller.newPlan(golden.restoreExecutionPlan());
        var restored = LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
        var snapshot = controller.getAcceptedProjectionSnapshot();
        assertNull(controller.getCurrentPlan().getBasicStateTaxEstimatorAssumptions());
        assertEquals(golden.inputDigest(), snapshot.inputDigest());
        assertEquals(FinancialCalculationMode.BASIC, snapshot.restoreInputs().getFinancialCalculationMode());
        assertEquals(StateTaxJurisdiction.MI, restored.getFirstYear().getStateTaxJurisdiction());
        assertTrue(restored.getFirstYear().stateTaxCalculation().isPresent());
        assertTrue(restored.getFirstYear().basicEstimatedStateTax().isEmpty());
        assertEquals(0, golden.restoreProjection().getFirstYear().getStateIncomeTax()
                .compareTo(restored.getFirstYear().getStateIncomeTax()));
    }
}
