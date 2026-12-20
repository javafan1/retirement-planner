package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.financial.Account;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.DeathScenario;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption.Treatment;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;

import java.time.Year;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

/** Identifier-free explanation of the R2 request gate, before legal and financial execution checks. */
public record SpousalInheritanceAdmission(
        boolean spousePresent, DeathScenario deathScenario, Integer effectiveDeathYear, int finalProjectionYear,
        Integer inheritanceVersion, Treatment inheritanceTreatment, int primaryTraditionalIras, int spouseTraditionalIras,
        Map<AccountType, Integer> deceasedAccountTypes, Map<Route, Prerequisite> routeFailures) {

    public enum Prerequisite {
        NONE, MISSING_ELECTION, DIFFERENT_ELECTION, JURISDICTION, FINANCIAL_MODE, SPOUSE_ABSENT,
        NO_EFFECTIVE_DEATH, NO_FOLLOWING_PROJECTION_YEAR, NO_MATCHING_DECEASED_SOURCE, NO_POSITIVE_OWNER_EMPLOYER_SOURCE
    }

    public enum Route {
        OWNER_IRA(AccountType.TRADITIONAL_IRA, Treatment.SPOUSE_AS_OWNER),
        OWNER_401K(AccountType.TRADITIONAL_401K, Treatment.SPOUSE_AS_OWNER),
        BENEFICIARY_IRA(AccountType.TRADITIONAL_IRA, Treatment.SPOUSE_AS_BENEFICIARY),
        BENEFICIARY_401K(AccountType.TRADITIONAL_401K, Treatment.SPOUSE_AS_BENEFICIARY);

        private final AccountType source;
        private final Treatment treatment;

        Route(AccountType source, Treatment treatment) {
            this.source = source;
            this.treatment = treatment;
        }
    }

    public SpousalInheritanceAdmission {
        deceasedAccountTypes = Map.copyOf(deceasedAccountTypes);
        routeFailures = Map.copyOf(routeFailures);
    }

    static void requireSafeLiveFallback(RetirementPlan plan) {
        requireNoOpeningBeneficiaryObligation(plan);
        if (!plan.getHousehold().hasSpouse()) return;
        var assumptions = plan.getPlanningAssumptions();
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(), assumptions.getDeathScenarioAssumptions(),
                Optional.empty());
        int finalYear = SpousalIraRmdPolicy.finalRequestYear(plan);
        for (var account : plan.getAccountPortfolio().getAccounts()) {
            if (!account.getType().requiresIndividualOwnership() || !hasFinancialExposure(account)) continue;
            var death = deaths.deathDate(account.getOwnership());
            if (death.isEmpty() || death.get().getYear() > finalYear) continue;
            int year = death.get().getYear();
            String reason = year == finalYear ? "Death falls in the final projection year."
                    : assumptions.getEconomicAssumptions().getSpousalInheritance() == null
                            ? "Review the spousal inheritance election."
                            : "The selected inheritance route does not support this account family.";
            throw unavailable(year, "A deceased-owned " + account.getType()
                    + " requires certified retirement treatment. " + reason);
        }
    }

    public static void requireNoOpeningBeneficiaryObligation(RetirementPlan plan) {
        for (var account : plan.getAccountPortfolio().getAccounts()) {
            var type = account.getType();
            if ((type == AccountType.INHERITED_TRADITIONAL_IRA || type == AccountType.INHERITED_ROTH_IRA)
                    && hasFinancialExposure(account)) {
                throw unavailable(plan.getPlanningAssumptions().getProjectionStartDate().getYear(),
                        "An existing " + type + " requires beneficiary distribution treatment "
                        + "that this projection does not support.");
            }
        }
    }

    /** Potential original IRA only. Annual ownership and remaining capacity are determined during execution. */
    static boolean hasDeceasedIra(RetirementPlan plan, int year) {
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(),
                plan.getPlanningAssumptions().getDeathScenarioAssumptions(), Optional.empty());
        return plan.getAccountPortfolio().getAccounts().stream().anyMatch(account ->
                account.getType().getRmdAccountCategory() == com.daviddunn.retirementplanner.domain.rmd.RmdAccountCategory.IRA
                        && hasFinancialExposure(account)
                        && deaths.deathDate(account.getOwnership()).filter(date -> date.getYear() == year).isPresent());
    }

    static boolean hasFinancialExposure(Account account) {
        var opening = account.getOpeningRmdAccountData();
        return account.getCurrentBalance().signum() > 0 || opening != null
                && (opening.getPriorDecember31Balance().signum() > 0
                    || opening.getRmdAlreadyDistributedBeforeProjection().signum() > 0);
    }

    private static SpousalIraRmdUnavailable unavailable(int year, String detail) {
        return new SpousalIraRmdUnavailable(year, SpousalIraRmdUnavailable.Reason.UNSUPPORTED_POLICY_OR_ACCOUNT, detail);
    }

    public static SpousalInheritanceAdmission inspect(RetirementPlan plan) {
        var assumptions = plan.getPlanningAssumptions();
        var deathAssumptions = assumptions.getDeathScenarioAssumptions();
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(), deathAssumptions, Optional.empty());
        var election = assumptions.getEconomicAssumptions().getSpousalInheritance();
        int finalYear = SpousalIraRmdPolicy.finalRequestYear(plan);
        var people = plan.getHousehold().peopleByOwner().keySet();
        var counts = new EnumMap<AccountType, Integer>(AccountType.class);
        int primaryIras = 0;
        int spouseIras = 0;
        for (var account : plan.getAccountPortfolio().getAccounts()) {
            if (account.getType() == AccountType.TRADITIONAL_IRA) {
                if (account.getOwnership() == AccountOwnership.PRIMARY) primaryIras++;
                if (account.getOwnership() == AccountOwnership.SPOUSE) spouseIras++;
            }
            if (people.contains(account.getOwnership())
                    && deaths.deathDate(account.getOwnership()).filter(date -> date.getYear() <= finalYear).isPresent()) {
                counts.merge(account.getType(), 1, Integer::sum);
            }
        }
        var reasons = new EnumMap<Route, Prerequisite>(Route.class);
        for (var route : Route.values()) {
            reasons.put(route, SpousalIraRmdPolicy.requestFailure(plan, route.source, route.treatment));
        }
        return new SpousalInheritanceAdmission(plan.getHousehold().hasSpouse(), deathAssumptions.getDeathScenario(),
                deaths.firstDeathYear().map(Year::getValue).orElse(null), finalYear,
                election == null ? null : election.version(), election == null ? null : election.treatment(),
                primaryIras, spouseIras, counts, reasons);
    }
}
