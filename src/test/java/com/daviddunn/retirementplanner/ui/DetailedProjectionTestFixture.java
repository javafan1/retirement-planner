package com.daviddunn.retirementplanner.ui;

import com.daviddunn.retirementplanner.app.projection.FinancialCapabilityResolution.Entry;
import com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultStore;
import com.daviddunn.retirementplanner.app.socialsecurity.results.ApplicationAnalysisResults;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;
import com.daviddunn.retirementplanner.persistence.JsonApplicationSettingsRepository;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;

/** Keeps original detailed-policy desktop and analyzer assertions on their certified execution path. */
public final class DetailedProjectionTestFixture {
    private DetailedProjectionTestFixture() {
    }

    public static ApplicationController controller() {
        return controller(new JsonRetirementPlanRepository(), new JsonApplicationSettingsRepository());
    }

    public static ApplicationController controller(JsonRetirementPlanRepository repository,
            JsonApplicationSettingsRepository settings) {
        return controller(repository, settings, ApplicationAnalysisResults.store());
    }

    public static ApplicationController controller(JsonRetirementPlanRepository repository,
            JsonApplicationSettingsRepository settings, AnalysisResultStore results) {
        return new ApplicationController(repository, settings, results) {
            @Override
            protected Entry freshProjectionEntry(boolean stateTaxesEnabled) {
                var entry = super.freshProjectionEntry(stateTaxesEnabled);
                // These predecessor tests explicitly exercised detailed Basic before the estimator.
                if (entry != Entry.ESTIMATOR || getCurrentPlan().getIndependentTaxPolicy() != null) return entry;
                if (ProjectionEngine.selectsArkansas(getCurrentPlan())) return Entry.ARKANSAS;
                return getCurrentPlan().getPlanningAssumptions().getStateTaxAssumptions().jurisdiction()
                        .usesNoGeneralIndividualIncomeTaxModel() ? Entry.SHARED_ZERO : Entry.INDIVIDUAL;
            }
        };
    }
}
