package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.medicare.IrmaaRuleProjectionService;
import com.daviddunn.retirementplanner.domain.model.PlanningAssumptions;
import com.daviddunn.retirementplanner.domain.rules.FederalTaxRules;
import com.daviddunn.retirementplanner.domain.rules.GovernmentRules;
import com.daviddunn.retirementplanner.domain.rules.IrmaaRules;
import com.daviddunn.retirementplanner.domain.rules.MichiganTaxRules;
import com.daviddunn.retirementplanner.domain.tax.state.michigan.MichiganTaxRuleProjectionService;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public final class GovernmentRuleProjectionService {

    private final FederalTaxRuleProjectionService
            federalTaxRuleProjectionService;

    private final MichiganTaxRuleProjectionService
            michiganTaxRuleProjectionService;

    private final IrmaaRuleProjectionService
            irmaaRuleProjectionService;

    public GovernmentRuleProjectionService() {

        this.federalTaxRuleProjectionService =
                new FederalTaxRuleProjectionService();

        this.michiganTaxRuleProjectionService =
                new MichiganTaxRuleProjectionService();

        this.irmaaRuleProjectionService =
                new IrmaaRuleProjectionService();
    }

    public GovernmentRules project(
            GovernmentRules publishedRules,
            PlanningAssumptions planningAssumptions,
            int projectionYear) {
        return project(publishedRules, planningAssumptions, projectionYear, StateLocalTaxPolicy.ENABLED);
    }

    public GovernmentRules project(GovernmentRules publishedRules, PlanningAssumptions planningAssumptions,
            int projectionYear, StateLocalTaxPolicy policy) {
        Objects.requireNonNull(policy);
        Objects.requireNonNull(
                publishedRules,
                "Published government rules are required.");

        Objects.requireNonNull(
                planningAssumptions,
                "Planning assumptions are required.");

        List<FederalTaxRules> projectedFederalRules =
                new ArrayList<>();

        for (FederalTaxRules rules :
                publishedRules.getFederalTaxRules()) {

            projectedFederalRules.add(
                    federalTaxRuleProjectionService.project(
                            rules,
                            publishedRules.getTaxYear(),
                            projectionYear,
                            planningAssumptions));
        }

        // The shared rules container still carries its unused state seed when state tax is off.
        MichiganTaxRules projectedMichiganRules = policy == StateLocalTaxPolicy.DISABLED
                ? publishedRules.getMichiganTaxRules() : michiganTaxRuleProjectionService.project(
                        publishedRules.getMichiganTaxRules(),
                        publishedRules.getTaxYear(),
                        projectionYear,
                        planningAssumptions);

        IrmaaRules projectedIrmaaRules =
                irmaaRuleProjectionService.project(
                        publishedRules.getIrmaaRules(),
                        publishedRules.getTaxYear(),
                        projectionYear,
                        planningAssumptions);

        return new GovernmentRules(
                publishedRules.getRulesVersion(),
                projectionYear,
                publishedRules.getEffectiveDate(),
                projectedFederalRules,
                projectedMichiganRules,
                projectedIrmaaRules,
                publishedRules.getSocialSecurityTaxRules(),
                publishedRules.getRmdRules());
    }
}