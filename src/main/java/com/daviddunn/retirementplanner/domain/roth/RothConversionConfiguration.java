package com.daviddunn.retirementplanner.domain.roth;

import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.FederalRetirementCapability;
import com.daviddunn.retirementplanner.domain.projection.FederalRetirementDecision;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;
import com.daviddunn.retirementplanner.domain.projection.ProjectionReadiness;
import com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode;
import java.math.BigDecimal;
import java.util.*;

/** Shared read-only configuration assessment and transition admission for both UI surfaces. */
public final class RothConversionConfiguration {
    private static final RothConversionEligibilityPolicy POLICY = new RothConversionEligibilityPolicy();

    public record Source(AccountOwnership owner, boolean ownerPresent, BigDecimal openingBalance,
            RothConversionEligibilityPolicy.EmployerDistributionAvailability availability,
            Integer firstEligibleYear, boolean destinationReady) { }
    public record Assessment(boolean hasSupportedSource, boolean canEnable, List<Source> sources, String guidance) {
        public Assessment { sources = List.copyOf(sources); }
    }

    public static Assessment assess(RetirementPlan plan) {
        if (plan == null) return new Assessment(false, false, List.of(), "Open a retirement plan to configure conversions.");
        var owners = plan.getHousehold().peopleByOwner().keySet();
        var accounts = plan.getAccountPortfolio().getAccounts();
        int year = plan.getPlanningAssumptions().getProjectionStartDate().getYear();
        var sources = new ArrayList<Source>();
        var messages = new LinkedHashSet<String>();
        boolean canEnable = false;
        for (var source : accounts) {
            if (!RothConversionEligibilityPolicy.isSupportedPretaxSource(source.getType())) continue;
            boolean present = owners.contains(source.getOwnership());
            boolean destination = accounts.stream().anyMatch(a -> a.getOwnership() == source.getOwnership()
                    && RothConversionEligibilityPolicy.isSupportedDestination(a.getType()));
            var availability = POLICY.availabilityAt(source, year);
            var explicit = source.getRothConversionAvailability();
            Integer first = explicit == null ? null : explicit.firstEligibleYear();
            sources.add(new Source(source.getOwnership(), present, source.getCurrentBalance(), availability, first, destination));
            String owner = source.getOwnership() == AccountOwnership.PRIMARY ? "Primary" : "Spouse";
            if (!present) { messages.add("A source account belongs to an owner absent from this household."); continue; }
            canEnable |= availability != RothConversionEligibilityPolicy.EmployerDistributionAvailability.UNAVAILABLE || first != null;
            if (source.getCurrentBalance().signum() <= 0)
                messages.add(owner + " has a supported source with no opening funds; future scheduling remains possible.");
            if (!destination) messages.add(owner + ": no Roth IRA destination is configured. Add a same-owner Roth IRA to execute conversions.");
            if (availability == RothConversionEligibilityPolicy.EmployerDistributionAvailability.UNKNOWN)
                messages.add("Employer distribution availability is unknown. Legacy modeling assumes availability; confirm the employer plan's rules.");
            if (first != null) messages.add(owner + " employer account is modeled as available beginning January 1, " + first + ".");
            else if (availability == RothConversionEligibilityPolicy.EmployerDistributionAvailability.UNAVAILABLE)
                messages.add(owner + " employer account is unavailable throughout the modeled horizon.");
        }
        if (sources.stream().noneMatch(Source::ownerPresent)) messages.add(
                "No eligible pretax retirement account is configured. Add a Traditional IRA, Rollover IRA, or supported traditional employer retirement account to enable Roth conversions.");
        if (!canEnable && plan.getRothConversionRequest() != null && plan.getRothConversionRequest().isEnabled())
            messages.add("The saved schedule is preserved but cannot currently execute. You may explicitly disable it.");
        if (messages.isEmpty()) messages.add("Supported source and same-owner Roth IRA destination configured. Actual conversion depends on available projected funds.");
        return new Assessment(!sources.isEmpty(), canEnable, sources, String.join("\n", messages));
    }

    public record Scheduling(boolean supported, boolean survivorIra, String guidance) { }

    static boolean ordinaryLegacyFederal(RetirementPlan plan, boolean federalOnly) {
        return federalOnly && plan.getIndependentTaxPolicy() == null
                && FederalRetirementDecision.exposedDeath(plan).isEmpty();
    }

    /** Check a versioned, original-source draft so an invalid saved request can still be repaired. */
    public static Scheduling scheduling(RetirementPlan plan, boolean legacyFederalOnly) {
        if (plan == null) return new Scheduling(false, false, "Open a plan to configure scheduling.");
        // Keep historical state and legacy succession setup separate. Ordinary federal
        // requests use the same original-source draft under both policy representations.
        if (plan.getIndependentTaxPolicy() == null && !ordinaryLegacyFederal(plan, legacyFederalOnly)) {
            boolean supported = legacyFederalOnly ? ProjectionEngine.supportsFederalOnlySurvivorScheduling(plan)
                    : ProjectionEngine.supportsVersionedRothScheduling(plan);
            var election = plan.getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance();
            boolean survivor = legacyFederalOnly ? supported && election != null
                    && election.treatment() == SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER
                    : ProjectionEngine.supportsSurvivorIraConversionSources(plan);
            return new Scheduling(supported, survivor, supported ? "" : legacyFederalOnly
                    ? "Review the federal retirement succession and conversion source requirements."
                    : "Versioned scheduling requires a supported Florida Basic normal projection.");
        }
        if (!ProjectionReadiness.isReady(plan)) {
            return new Scheduling(false, false, "Complete household dates to configure a conversion schedule.");
        }
        var draft = plan.getRothConversionRequest();
        if (draft == null) draft = plan.getNewPlanRothSchedulingDraft();
        int opening = plan.getPlanningAssumptions().getProjectionStartDate().getYear();
        int start = draft == null ? opening : draft.getStartYear();
        var frequency = draft == null ? RothConversionFrequency.ANNUAL : draft.getFrequency();
        var schedule = draft == null ? null : draft.getScheduling();
        if (schedule == null) {
            int last = Math.addExact(opening, plan.getPlanningAssumptions().getProjectionLengthYears() - 1);
            schedule = new RothConversionRequest.Scheduling(1,
                    frequency == RothConversionFrequency.ONE_TIME ? start : Math.max(start, last),
                    RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR);
        }
        var proposed = new RothConversionRequest(true, start, draft == null ? BigDecimal.ZERO : draft.getAnnualAmount(),
                draft == null ? null : draft.getStopRule(), draft == null ? RothConversionStrategy.FIXED_AMOUNT : draft.getStrategy(),
                frequency, draft == null ? null : draft.getCustomTargetTaxableIncome(), schedule);
        try {
            return independentOrFederalScheduling(plan, proposed);
        } catch (IllegalArgumentException | UnsupportedOperationException refusal) {
            return new Scheduling(false, false, refusal.getMessage());
        }
    }

    private static Scheduling independentOrFederalScheduling(RetirementPlan plan, RothConversionRequest proposed) {
        if (plan.getIndependentTaxPolicy() != null && plan.getIndependentTaxPolicy().estimatorWithoutNiit()) {
            ProjectionEngine.requireEstimatedOriginalAccounts(plan);
            return new Scheduling(true, false, "");
        }
        if (plan.getIndependentTaxPolicy() != null
                && plan.getIndependentTaxPolicy().options().stateMode() != StateIncomeTaxMode.OFF) {
            return new Scheduling(false, false, "Versioned scheduling is unavailable for this state tax method.");
        }
        var setup = FederalRetirementCapability.requireSetup(plan, proposed);
        return new Scheduling(true, setup.survivorIra(), "");
    }

    public static void validateTransition(RetirementPlan plan, RothConversionRequest proposed) {
        if (proposed == null || !proposed.isEnabled()) return;
        if (plan.getIndependentTaxPolicy() != null) {
            try {
                var eligibility = independentOrFederalScheduling(plan, proposed);
                if (proposed.getScheduling() != null && !eligibility.supported()) {
                    throw new RothConversionRequest.SchedulingUnavailable(eligibility.guidance());
                }
                if (proposed.getSourcePolicy() != null && !eligibility.survivorIra()) {
                    throw new SurvivorIraConversionSources.Unavailable(
                            "A Spouse-as-Owner projection with an eligible original IRA is required.");
                }
            } catch (UnsupportedOperationException refusal) {
                throw new IllegalArgumentException(refusal.getMessage(), refusal);
            }
        } else if (proposed.getSourcePolicy() != null && !ProjectionEngine.supportsSurvivorIraConversionSources(plan)) {
            throw new SurvivorIraConversionSources.Unavailable("Survivor IRA conversion requires an admitted Spouse-as-Owner IRA projection.");
        }
        if (assess(plan).canEnable()) return;
        if (!same(plan.getRothConversionRequest(), proposed))
            throw new IllegalArgumentException("Roth conversions cannot be newly enabled or edited without a supported present-owner source available now or in a future year. The saved schedule remains unchanged.");
    }

    public static RothConversionRequest disabled(RothConversionRequest saved) {
        return saved == null ? null : new RothConversionRequest(false, saved.getStartYear(), saved.getAnnualAmount(),
                saved.getStopRule(), saved.getStrategy(), saved.getFrequency(), saved.getCustomTargetTaxableIncome(), saved.getScheduling(),
                saved.getSourcePolicy());
    }

    public static boolean same(RothConversionRequest a, RothConversionRequest b) {
        if (a == null || b == null) return a == b;
        return a.isEnabled() == b.isEnabled() && a.getStartYear() == b.getStartYear()
                && decimalEquals(a.getAnnualAmount(), b.getAnnualAmount()) && a.getStopRule() == b.getStopRule()
                && a.getStrategy() == b.getStrategy() && a.getFrequency() == b.getFrequency()
                && decimalEquals(a.getCustomTargetTaxableIncome(), b.getCustomTargetTaxableIncome())
                && Objects.equals(a.getScheduling(), b.getScheduling()) && a.getSourcePolicy() == b.getSourcePolicy();
    }

    private static boolean decimalEquals(BigDecimal a, BigDecimal b) {
        return a == null || b == null ? a == b : a.compareTo(b) == 0;
    }
}
