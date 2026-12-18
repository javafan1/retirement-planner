package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.rules.GovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.NiitUnsupportedInputException;
import com.daviddunn.retirementplanner.domain.tax.TaxFundingCalculator;

import java.util.Objects;
import java.util.function.Supplier;

import static com.daviddunn.retirementplanner.domain.projection.FederalRetirementDecision.Status.*;

/** Prospective federal-only profile and the existing succession gates. No execution or receipt. */
public record FederalRetirementCapability(
        Profile profile,
        FederalRetirementDecision retirement,
        boolean needsOwnerAccessibleSuccessors,
        SpousalIraRmdUnavailable.Reason restriction,
        String detail) {

    public enum Profile { ORDINARY, IRA, SEP_SIMPLE, PRETAX_EMPLOYER, DESIGNATED_ROTH, BOUNDED_NIIT }

    public FederalRetirementCapability {
        Objects.requireNonNull(profile);
        Objects.requireNonNull(retirement);
        Objects.requireNonNull(detail);
    }

    /** Read a detached scenario with the supplied government rules and resolved NIIT selection. */
    public static FederalRetirementCapability inspect(RetirementPlan plan, GovernmentRules rules, boolean modelsNiit) {
        Objects.requireNonNull(plan);
        // This factory binds the supplied rules without selecting a NIIT mode. Only query predicates run.
        var engine = ProjectionEngine.forFrozenIndependentTaxPolicy(new TaxFundingCalculator(), rules);
        var retirement = engine.federalOnlyRetirementDecision(plan);
        var profile = select(plan, engine, () -> retirement);
        boolean accessible = ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(plan);
        try {
            checkSuccession(plan, profile, retirement);
            if (profile == Profile.BOUNDED_NIIT) {
                NonqualifiedAnnuityAdmission.requireBoundedFederalSupported(plan);
            } else {
                NonqualifiedAnnuityAdmission.requireSupported(plan, false, modelsNiit);
            }
            return new FederalRetirementCapability(profile, retirement, accessible, null, "");
        } catch (NiitUnsupportedInputException refusal) {
            return new FederalRetirementCapability(profile, retirement, accessible,
                    SpousalIraRmdUnavailable.Reason.TAX_SOURCE_ATTRIBUTION_UNSUPPORTED, refusal.getMessage());
        } catch (SpousalIraRmdUnavailable refusal) {
            return new FederalRetirementCapability(profile, retirement, accessible,
                    refusal.reason(), refusal.getMessage());
        }
    }

    /** Select only. Keep the live worker's short circuits and leave all admission diagnostics to it. */
    public static Profile select(RetirementPlan plan, ProjectionEngine engine) {
        Objects.requireNonNull(plan);
        Objects.requireNonNull(engine);
        return select(plan, engine, () -> engine.federalOnlyRetirementDecision(plan));
    }

    private static Profile select(RetirementPlan plan, ProjectionEngine engine,
            Supplier<FederalRetirementDecision> retirement) {
        if (plan.getIndependentTaxPolicy() != null) {
            return IndependentTaxProjection.forwardScope(plan).orElse(null) == IndependentTaxProjection.FederalScope.BOUNDED
                    ? Profile.BOUNDED_NIIT : Profile.ORDINARY;
        }
        if (plan.getFinancialCalculationMode() != FinancialCalculationMode.ADVANCED) {
            return Profile.ORDINARY;
        }
        if (engine.requiresBoundedFederalNiit(plan)) return Profile.BOUNDED_NIIT;
        if (engine.requiresFrozenAdvancedRothEmployer(plan)) return Profile.DESIGNATED_ROTH;
        if (ProjectionEngine.hasSepSimpleIra(plan)) return Profile.SEP_SIMPLE;
        if (plan.getAccountPortfolio().getAccounts().stream()
                .anyMatch(account -> account.getType() == AccountType.TRADITIONAL_GOVERNMENTAL_457B)
                || retirement.get().status() == FEDERAL_COMPOSITION_SUPPORTED) {
            return ProjectionEngine.hasPretaxEmployerPlan(plan) ? Profile.PRETAX_EMPLOYER : Profile.IRA;
        }
        return Profile.ORDINARY;
    }

    private static void checkSuccession(RetirementPlan plan, Profile profile, FederalRetirementDecision retirement) {
        boolean exposed = retirement.status() != NO_FEDERAL_SUCCESSION_REQUIRED;
        switch (profile) {
            case ORDINARY -> {
                if (exposed) FederalRetirementIntegration.requireFederalOnlySuccession(plan, retirement,
                        IndependentTaxProjection.forwardScope(plan).orElse(null) == IndependentTaxProjection.FederalScope.STRICT_SUCCESSOR);
            }
            case BOUNDED_NIIT -> {
                if (exposed) {
                    retirement.requireSupported();
                    FederalRetirementIntegration.requireFederalSuccessionSources(plan, retirement);
                }
            }
            case DESIGNATED_ROTH -> FederalRetirementIntegration.requireFrozenAdvancedRothEmployer(plan, retirement);
            case IRA, SEP_SIMPLE, PRETAX_EMPLOYER -> FederalRetirementIntegration.requireFrozenAdvancedIraSuccession(
                    plan, retirement, profile == Profile.SEP_SIMPLE, profile == Profile.PRETAX_EMPLOYER);
        }
        if (exposed && ProjectionEngine.hasOriginalRothEmployer(plan)) {
            // Validate the existing owner, recipient and authorization links. Never retain the account graph.
            try {
                RothEmployerSuccession.federalRothEmployer(plan);
            } catch (IllegalArgumentException refusal) {
                throw new SpousalIraRmdUnavailable(retirement.year(),
                        SpousalIraRmdUnavailable.Reason.UNSUPPORTED_POLICY_OR_ACCOUNT, refusal.getMessage());
            }
        }
    }
}
