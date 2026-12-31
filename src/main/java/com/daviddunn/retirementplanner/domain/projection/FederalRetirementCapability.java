package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.baseline.RetirementPlanSnapshot;
import com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.roth.RothConversionRequest;
import com.daviddunn.retirementplanner.domain.rules.GovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy;
import com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode;
import com.daviddunn.retirementplanner.domain.tax.NiitUnsupportedInputException;
import com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode;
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
        var policy = plan.getIndependentTaxPolicy();
        if (policy != null) {
            if (policy.options().stateMode() != StateIncomeTaxMode.OFF
                    || policy.options().niitMode() != NiitCalculationMode.ON) return Profile.ORDINARY;
            if (IndependentTaxProjection.forwardScope(plan).orElse(null) == IndependentTaxProjection.FederalScope.BOUNDED) {
                return Profile.BOUNDED_NIIT;
            }
            return strictIndependentProfile(plan, engine, retirement);
        } else {
            if (plan.getFinancialCalculationMode() != FinancialCalculationMode.ADVANCED) return Profile.ORDINARY;
            if (engine.requiresBoundedFederalNiit(plan)) return Profile.BOUNDED_NIIT;
        }
        return productProfile(plan, engine, retirement);
    }

    // A V4 request has no bounded authority. Preserve its strict product and source checks on replay.
    static Profile strictIndependentProfile(RetirementPlan plan, ProjectionEngine engine) {
        return strictIndependentProfile(plan, engine, () -> engine.federalOnlyRetirementDecision(plan));
    }

    private static Profile strictIndependentProfile(RetirementPlan plan, ProjectionEngine engine,
            Supplier<FederalRetirementDecision> retirement) {
        return IndependentTaxProjection.hasSpecialistProducts(plan)
                ? productProfile(plan, engine, retirement) : Profile.ORDINARY;
    }

    private static Profile productProfile(RetirementPlan plan, ProjectionEngine engine,
            Supplier<FederalRetirementDecision> retirement) {
        if (engine.requiresFrozenAdvancedRothEmployer(plan)) return Profile.DESIGNATED_ROTH;
        if (ProjectionEngine.hasSepSimpleIra(plan)) return Profile.SEP_SIMPLE;
        if (plan.getAccountPortfolio().getAccounts().stream()
                .anyMatch(account -> account.getType() == AccountType.TRADITIONAL_GOVERNMENTAL_457B)
                || retirement.get().status() == FEDERAL_COMPOSITION_SUPPORTED) {
            return ProjectionEngine.hasPretaxEmployerPlan(plan) ? Profile.PRETAX_EMPLOYER : Profile.IRA;
        }
        return Profile.ORDINARY;
    }

    public record Setup(FederalRetirementDecision retirement, boolean survivorIra) { }

    /**
     * Check the same source and profile gates as fresh execution on the proposed schedule.
     * Receiving IRA creation and binding need consent, so setup validates those links separately.
     */
    public static Setup requireSetup(RetirementPlan source, RothConversionRequest request) {
        var inputs = RetirementPlanSnapshot.fromRetirementPlan(source);
        var plan = new RetirementPlan(inputs.getHousehold(), inputs.getAccountPortfolio(),
                inputs.getPlanningAssumptions(), request, inputs.getNonInvestableAssets(), null,
                inputs.getConditionalBenefits());
        if (inputs.getFinancialCalculationMode() != null) plan.setFinancialCalculationMode(inputs.getFinancialCalculationMode());
        var policy = inputs.getIndependentTaxPolicy();
        if (policy != null) {
            plan.setIndependentTaxPolicy(policy);
            if (policy.estimatorRequested()) {
                return setup(plan, ProjectionEngine.requireIndependentEstimatedHousehold(plan));
            }
            var detailed = DetailedRetirementProfile.select(plan).orElse(null);
            if (detailed == DetailedRetirementProfile.EXPANDED_SUCCESSION
                    || detailed == DetailedRetirementProfile.SCHEDULED_ORIGINAL_ROTH_IRA
                    || detailed == DetailedRetirementProfile.DIRECT_IRA_DEATH_YEAR && RothConversionRequest.usesVersionedExecution(request)) {
                return setup(plan, new ProjectionEngine().requireDetailedRetirement(plan));
            }
            if (policy.detailedWithoutNiit() && RothConversionRequest.usesVersionedExecution(request)) {
                throw new IllegalArgumentException("This Detailed retirement profile does not support version-1 Roth scheduling.");
            }
            if (policy.options().stateMode() != StateIncomeTaxMode.OFF) {
                throw new IllegalArgumentException("Federal rollover and scheduling require state tax OFF.");
            }
        }
        var engine = new ProjectionEngine();
        var decision = engine.federalOnlyRetirementDecision(plan);
        boolean ordinary = decision.status() == NO_FEDERAL_SUCCESSION_REQUIRED;
        if (ordinary) {
            if (!RothConversionRequest.usesVersionedExecution(request)) return new Setup(decision, false);
            SpousalInheritanceAdmission.requireSafeLiveFallback(plan);
            ProjectionEngine.requireOrdinaryFederalSchedule(plan);
        } else {
            decision.requireSupported();
        }
        var profile = select(plan, engine, () -> decision);
        requireSources(plan, profile, decision);
        if (profile == Profile.BOUNDED_NIIT) {
            NonqualifiedAnnuityAdmission.requireBoundedFederalSupported(plan);
        } else if (ordinary && profile == Profile.ORDINARY) {
            NonqualifiedAnnuityAdmission.requireSupported(plan, false, policy == null
                    ? FinancialCalculationPolicy.modelsNiit(plan)
                    : policy.options().niitMode() == NiitCalculationMode.ON);
        }
        return setup(plan, decision);
    }

    private static Setup setup(RetirementPlan plan, FederalRetirementDecision decision) {
        boolean survivorIra = decision.election() == SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER
                && SpousalInheritanceAdmission.hasDeceasedIra(plan, decision.year());
        return new Setup(decision, survivorIra);
    }

    static void requireEstimatorSources(RetirementPlan plan, GovernmentRules rules,
            FederalRetirementDecision retirement, IndependentTaxProjection.FederalScope scope) {
        boolean bounded = scope == IndependentTaxProjection.FederalScope.BOUNDED;
        if (bounded) {
            NonqualifiedAnnuityAdmission.requireBoundedFederalSupported(plan);
        } else {
            NonqualifiedAnnuityAdmission.requireSupported(plan, false, true);
        }
        if (retirement.status() == NO_FEDERAL_SUCCESSION_REQUIRED) {
            ProjectionEngine.requireOrdinaryFederalSchedule(plan);
        }
        var profile = bounded ? Profile.BOUNDED_NIIT : strictIndependentProfile(plan,
                ProjectionEngine.forFrozenIndependentTaxPolicy(new TaxFundingCalculator(), rules), () -> retirement);
        requireSources(plan, profile, retirement, scope == IndependentTaxProjection.FederalScope.STRICT_SUCCESSOR);
    }

    private static void requireSources(RetirementPlan plan, Profile profile, FederalRetirementDecision retirement) {
        requireSources(plan, profile, retirement, IndependentTaxProjection.forwardScope(plan).orElse(null)
                == IndependentTaxProjection.FederalScope.STRICT_SUCCESSOR);
    }

    private static void requireSources(RetirementPlan plan, Profile profile, FederalRetirementDecision retirement,
            boolean successorAccess) {
        boolean exposed = retirement.status() != NO_FEDERAL_SUCCESSION_REQUIRED;
        switch (profile) {
            case ORDINARY -> {
                if (exposed) FederalRetirementIntegration.requireFederalOnlySuccession(plan, retirement, successorAccess);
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
    }

    private static void checkSuccession(RetirementPlan plan, Profile profile, FederalRetirementDecision retirement) {
        requireSources(plan, profile, retirement);
        if (retirement.status() != NO_FEDERAL_SUCCESSION_REQUIRED && ProjectionEngine.hasOriginalRothEmployer(plan)) {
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
