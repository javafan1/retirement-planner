package com.daviddunn.retirementplanner.ui;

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
        return new ApplicationController(repository, settings) {
            @Override
            public boolean selectsFreshBasicEstimate() {
                return false;
            }
        };
    }
}
