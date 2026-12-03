package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.Reason;
import com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy;

/** Integration gates for the original Traditional IRA federal revision. */
public final class FederalRetirementIntegration {
    public static final String POLICY = "FEDERAL-SPOUSAL-RETIREMENT-V1";
    public static final String PROFILE = "FL-BASIC-TRADITIONAL-IRA-DETERMINISTIC-V1";
    public static final String FUNDING = "FEDERAL-AUTHORIZED-SURVIVOR-FUNDING-V1";

    private FederalRetirementIntegration() { }

    public static void requireFloridaBasic(RetirementPlan plan, FederalRetirementDecision decision) {
        decision.requireSupported();
        var state = plan.getPlanningAssumptions().getStateTaxAssumptions();
        if (state.jurisdiction() != StateTaxJurisdiction.FL
                || state.calculationMethod() != StateTaxAssumptions.CalculationMethod.SIMPLIFIED_STATE_ESTIMATE) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.STATE_INTEGRATION_UNAVAILABLE,
                    "Federal Traditional IRA succession is supported, but the selected state tax integration is unavailable.");
        }
        requireBasicSuccessionSources(plan, decision);
    }

    static void requireFederalOnlySuccession(RetirementPlan plan, FederalRetirementDecision decision) {
        decision.requireSupported();
        requireBasicSuccessionSources(plan, decision);
    }

    private static void requireBasicSuccessionSources(RetirementPlan plan, FederalRetirementDecision decision) {
        if (FinancialCalculationPolicy.resolved(plan) != FinancialCalculationMode.BASIC) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.MODE_INTEGRATION_UNAVAILABLE,
                    "Federal Traditional IRA succession is supported, but the selected calculation mode is unavailable.");
        }
        if (!supportsTaxSources(plan)) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.TAX_SOURCE_ATTRIBUTION_UNSUPPORTED,
                    "This integration profile requires the ordinary tax source path without a Roth conversion or conditional benefit.");
        }
    }

    public static boolean supportsTaxSources(RetirementPlan plan) {
        var conversion = plan.getRothConversionRequest();
        return plan.getConditionalBenefits().isEmpty() && (conversion == null || !conversion.isEnabled());
    }
}
