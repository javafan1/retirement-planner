package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption.Treatment;
import com.daviddunn.retirementplanner.domain.rules.RmdRules;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.Reason;

import java.util.Optional;
import java.util.OptionalInt;

/** National intent and bounded federal capability. This decision never reads state or mode. */
public record FederalRetirementDecision(Status status, int year, Treatment election,
        boolean deathYearMinimumPolicy, Reason refusal, String detail) {
    public enum Status {
        NO_FEDERAL_SUCCESSION_REQUIRED, FEDERAL_COMPOSITION_SUPPORTED,
        FEDERAL_COMPOSITION_UNSUPPORTED, FEDERAL_EVIDENCE_REQUIRED
    }

    static FederalRetirementDecision assess(RetirementPlan plan, RmdRules rules, boolean mixedIrasAllowed,
            boolean originalRolloverFamily, boolean employerProfile, boolean contractProfile, boolean rothEmployerProfile) {
        var assumptions = plan.getPlanningAssumptions();
        int opening = assumptions.getProjectionStartDate().getYear();
        try {
            SpousalInheritanceAdmission.requireNoOpeningBeneficiaryObligation(plan);
        } catch (SpousalIraRmdUnavailable unsupported) {
            return refused(opening, Status.FEDERAL_COMPOSITION_UNSUPPORTED, unsupported.reason(),
                    "An inherited opening account requires separate federal distribution treatment.");
        }
        int end = SpousalIraRmdPolicy.finalRequestYear(plan);
        var inventory = plan.getAccountPortfolio().getAccounts();
        var exposedDeath = exposedDeath(plan);
        if (exposedDeath.isEmpty()) {
            return new FederalRetirementDecision(Status.NO_FEDERAL_SUCCESSION_REQUIRED, opening, null, false, null, "");
        }
        int year = exposedDeath.getAsInt();
        if (year >= end) {
            return refused(year, Status.FEDERAL_COMPOSITION_UNSUPPORTED, Reason.INVALID_OWNERSHIP_CHRONOLOGY,
                    "Death falls in the final projection year.");
        }
        var selection = assumptions.getEconomicAssumptions().getSpousalInheritance();
        if (selection == null) {
            return refused(year, Status.FEDERAL_EVIDENCE_REQUIRED, Reason.FEDERAL_EVIDENCE_REQUIRED,
                    "Review the spousal inheritance election.");
        }
        boolean rothEmployer = rothEmployerProfile && inventory.stream().anyMatch(account -> account.getType().isRothEmployerPlan());
        var otherFamily = inventory.stream().filter(account -> account.getType().requiresIndividualOwnership()
                && account.getType() != AccountType.TRADITIONAL_IRA
                && !(mixedIrasAllowed && account.getType().isSepOrSimpleIra())
                && !(originalRolloverFamily && account.getType() == AccountType.ROLLOVER_IRA)
                && !(employerProfile && account.getType() == AccountType.TRADITIONAL_401K)
                && !(mixedIrasAllowed && account.getType() == AccountType.TRADITIONAL_GOVERNMENTAL_457B)
                && !(contractProfile && account.getType() == AccountType.TRADITIONAL_403B)
                && !(rothEmployer && account.getType().isRothEmployerPlan())
                && !(mixedIrasAllowed && account.getType() == AccountType.ROTH_IRA)).findFirst();
        if (otherFamily.isPresent()) {
            return refused(year, Status.FEDERAL_COMPOSITION_UNSUPPORTED, Reason.UNSUPPORTED_POLICY_OR_ACCOUNT,
                    "The original Traditional IRA foundation does not cover " + otherFamily.get().getType() + ".");
        }
        boolean deathYear = ProjectionEngine.modeledIraDeathYear(plan);
        try {
            SpousalIraRmdPolicy.federalTraditionalIra(plan, rules, selection.treatment(), deathYear, mixedIrasAllowed || rothEmployer,
                    originalRolloverFamily, employerProfile, contractProfile);
        } catch (SpousalIraRmdUnavailable invalid) {
            var status = switch (invalid.reason()) {
                case UNRESOLVED_MANDATORY_DISTRIBUTION, INCOMPATIBLE_ACCOUNT_HISTORY, MISSING_OR_DUPLICATE_SOURCE ->
                        Status.FEDERAL_EVIDENCE_REQUIRED;
                default -> Status.FEDERAL_COMPOSITION_UNSUPPORTED;
            };
            // Keep the existing source-specific validation diagnostic, without the outer exception prefix.
            return refused(year, status, invalid.reason(), invalid.detail());
        }
        return new FederalRetirementDecision(Status.FEDERAL_COMPOSITION_SUPPORTED, year, selection.treatment(),
                deathYear, null, "");
    }

    public static OptionalInt exposedDeath(RetirementPlan plan) {
        if (!plan.getHousehold().hasSpouse()) return OptionalInt.empty();
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(),
                plan.getPlanningAssumptions().getDeathScenarioAssumptions(), Optional.empty());
        int end = SpousalIraRmdPolicy.finalRequestYear(plan);
        return plan.getAccountPortfolio().getAccounts().stream()
                .filter(account -> account.getType().requiresIndividualOwnership()
                        && SpousalInheritanceAdmission.hasFinancialExposure(account))
                .map(account -> deaths.deathDate(account.getOwnership()))
                .flatMap(Optional::stream).filter(date -> date.getYear() <= end)
                .mapToInt(date -> date.getYear()).min();
    }

    private static FederalRetirementDecision refused(int year, Status status, Reason reason, String detail) {
        return new FederalRetirementDecision(status, year, null, false, reason, detail);
    }

    public void requireSupported() {
        if (status != Status.FEDERAL_COMPOSITION_SUPPORTED) {
            throw new SpousalIraRmdUnavailable(year, refusal == null ? Reason.UNSUPPORTED_POLICY_OR_ACCOUNT : refusal,
                    detail.isEmpty() ? "No original Traditional IRA succession requires execution." : detail);
        }
    }
}
