package com.daviddunn.retirementplanner.domain.roth;

import com.daviddunn.retirementplanner.domain.financial.Account;
import com.daviddunn.retirementplanner.domain.financial.AccountPortfolio;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;
import com.daviddunn.retirementplanner.domain.projection.EffectiveHouseholdDeathView;
import com.daviddunn.retirementplanner.domain.projection.FederalRetirementCapability;

import com.daviddunn.retirementplanner.domain.financial.RothEmployerAccount;
import com.daviddunn.retirementplanner.domain.financial.SpousalRothRolloverLinkage;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.Set;

/** Applies an enabled conversion request and any required modeled Roth destinations as one plan mutation. */
public final class RothConversionDestinationService {
    private static final RothConversionEligibilityPolicy POLICY = new RothConversionEligibilityPolicy();

    public record ApplyResult(boolean changed, List<AccountOwnership> createdOwners) {
        public ApplyResult {
            createdOwners = List.copyOf(createdOwners);
        }
    }

    /** Owners are returned in the established PRIMARY-then-SPOUSE order. */
    public List<AccountOwnership> ownersRequiringDestination(
            RetirementPlan plan,
            RothConversionRequest request) {
        return ownersRequiringDestination(plan, request, false);
    }

    public List<AccountOwnership> ownersRequiringDestination(
            RetirementPlan plan,
            RothConversionRequest request,
            boolean federalOnly) {
        Objects.requireNonNull(plan);
        Objects.requireNonNull(request);
        RothConversionConfiguration.validateTransition(plan, request);
        if (!request.isEnabled()) {
            return List.of();
        }

        int startYear = plan.getPlanningAssumptions().getProjectionStartDate().getYear();
        int endYear = Math.addExact(startYear, plan.getPlanningAssumptions().getProjectionLengthYears() - 1);
        boolean ordinaryLegacy = request.getScheduling() != null
                && RothConversionConfiguration.ordinaryLegacyFederal(plan, federalOnly);
        if (ordinaryLegacy) FederalRetirementCapability.requireSetup(plan, request);
        boolean federalSchedule = request.getScheduling() != null
                && (plan.getIndependentTaxPolicy() != null || ordinaryLegacy);
        if (federalSchedule || request.getSourcePolicy() != null) endYear = Math.min(endYear, request.getScheduling().conversionEndYear());
        int firstScheduledYear = Math.max(startYear, request.getStartYear());
        if (firstScheduledYear > endYear) {
            return List.of();
        }

        Set<AccountOwnership> presentOwners = plan.getHousehold().peopleByOwner().keySet();
        List<Account> accounts = plan.getAccountPortfolio().getAccounts();
        List<AccountOwnership> missing = new ArrayList<>();
        AccountOwnership prospectiveSuccessor = null;
        if (request.getSourcePolicy() != null && (plan.getIndependentTaxPolicy() != null
                || ProjectionEngine.requestsSpousalIraRmd(plan)
                || ProjectionEngine.requestsOriginalRolloverIraFamily(plan)
                || ProjectionEngine.requestsCombinedSpousalFamilies(plan))) {
            var deaths = plan.getPlanningAssumptions().getDeathScenarioAssumptions();
            if (deaths.getDeathYear() != null && deaths.getDeathYear() < endYear) {
                prospectiveSuccessor = switch (deaths.getDeathScenario()) {
                    case PRIMARY_DIES -> AccountOwnership.SPOUSE;
                    case SPOUSE_DIES -> AccountOwnership.PRIMARY;
                    default -> null;
                };
            }
        }
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(),
                plan.getPlanningAssumptions().getDeathScenarioAssumptions(), java.util.Optional.empty());
        for (AccountOwnership owner : List.of(AccountOwnership.PRIMARY, AccountOwnership.SPOUSE)) {
            if (!presentOwners.contains(owner) || hasDestination(accounts, owner)) {
                continue;
            }
            int lastScheduledYear = !federalSchedule ? endYear
                    : Math.min(endYear, deaths.deathDate(owner).map(date -> date.getYear() - 1).orElse(endYear));
            boolean sourceUsableDuringSchedule = firstScheduledYear <= lastScheduledYear && accounts.stream()
                    .filter(account -> account.getOwnership() == owner)
                    .filter(account -> RothConversionEligibilityPolicy.isSupportedPretaxSource(account.getType()))
                    .anyMatch(account -> usableDuringSchedule(account, firstScheduledYear, lastScheduledYear));
            if (sourceUsableDuringSchedule || owner == prospectiveSuccessor) {
                missing.add(owner);
            }
        }
        return List.copyOf(missing);
    }

    /** Mutates only after request validation and all destination accounts have been prepared. */
    public ApplyResult apply(RetirementPlan plan, RothConversionRequest request) {
        return apply(plan, request, false);
    }

    public ApplyResult apply(RetirementPlan plan, RothConversionRequest request, boolean federalOnly) {
        Objects.requireNonNull(plan);
        Objects.requireNonNull(request);
        RothConversionRequest originalRequest = plan.getRothConversionRequest();
        boolean requestChanged = !RothConversionConfiguration.same(originalRequest, request);
        List<AccountOwnership> missingOwners = ownersRequiringDestination(plan, request, federalOnly);
        AccountPortfolio portfolio = plan.getAccountPortfolio();
        List<Account> prepared = new ArrayList<>();
        for (AccountOwnership owner : missingOwners) {
            prepared.add(modeledDestination(portfolio, owner));
        }

        if (prepared.isEmpty() && !requestChanged) {
            return new ApplyResult(false, List.of());
        }

        List<Account> added = new ArrayList<>();
        try {
            for (Account account : prepared) {
                portfolio.addAccount(account);
                added.add(account);
            }
            plan.setRothConversionRequest(request);
        } catch (RuntimeException failure) {
            for (int index = added.size() - 1; index >= 0; index--) {
                portfolio.removeAccount(added.get(index));
            }
            plan.setRothConversionRequest(originalRequest);
            throw failure;
        }
        return new ApplyResult(true, missingOwners);
    }

    private record RolloverSetup(LocalDate death, AccountOwnership survivor, List<RothEmployerAccount> sources) {}

    public List<AccountOwnership> ownersRequiringRolloverDestination(RetirementPlan plan) {
        var setup = rolloverSetup(plan);
        return setup == null || hasDestination(plan.getAccountPortfolio().getAccounts(), setup.survivor())
                ? List.of() : List.of(setup.survivor());
    }

    /** Call after consent if a modeled receiving account is required. */
    public boolean applyRolloverDestinations(RetirementPlan plan) {
        var setup = rolloverSetup(plan);
        if (setup == null) return false;
        var portfolio = plan.getAccountPortfolio();
        boolean changed = !hasDestination(portfolio.getAccounts(), setup.survivor());
        if (changed) portfolio.addAccount(modeledDestination(portfolio, setup.survivor()));
        for (var source : setup.sources()) {
            if (source.getSpousalRothRolloverAuthorization() == null) {
                SpousalRothRolloverLinkage.authorizeFederalAssumption(portfolio, source, setup.death(), setup.survivor());
                changed = true;
            }
        }
        return changed;
    }

    private static RolloverSetup rolloverSetup(RetirementPlan plan) {
        if (plan == null || !plan.getHousehold().hasSpouse()
                || !ProjectionEngine.supportsFederalOnlyRothEmployerSetup(plan)) return null;
        var assumptions = plan.getPlanningAssumptions();
        var scenario = assumptions.getDeathScenarioAssumptions();
        if (scenario.getDeathYear() == null) return null;
        var deceased = switch (scenario.getDeathScenario()) {
            case PRIMARY_DIES -> AccountOwnership.PRIMARY;
            case SPOUSE_DIES -> AccountOwnership.SPOUSE;
            default -> null;
        };
        if (deceased == null) return null;
        var survivor = deceased == AccountOwnership.PRIMARY ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var death = LocalDate.of(scenario.getDeathYear(), 1, 1);
        var portfolio = plan.getAccountPortfolio();
        var sources = portfolio.getAccounts(deceased).stream().filter(RothEmployerAccount.class::isInstance)
                .map(RothEmployerAccount.class::cast)
                .filter(account -> account.getCurrentBalance().signum() != 0 || account.getOpeningRmdAccountData() != null)
                .toList();
        if (sources.isEmpty()) return null;
        try {
            for (var source : sources) {
                SpousalRothRolloverLinkage.validateForFederalSetup(portfolio, source, death, survivor);
            }
        } catch (IllegalArgumentException invalid) {
            throw new com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable(death.getYear(),
                    com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.Reason.UNSUPPORTED_POLICY_OR_ACCOUNT,
                    invalid.getMessage());
        }
        return new RolloverSetup(death, survivor, sources);
    }

    private static RothIRA modeledDestination(AccountPortfolio portfolio, AccountOwnership owner) {
        Set<String> usedNames = new java.util.HashSet<>();
        portfolio.getAccounts().forEach(account -> usedNames.add(normalizedName(account.getName())));
        return new RothIRA(uniqueName(owner, usedNames), owner, BigDecimal.ZERO, true);
    }

    private static boolean usableDuringSchedule(Account account, int firstScheduledYear, int endYear) {
        if (!RothConversionEligibilityPolicy.isEmployerPretaxSource(account.getType())) {
            return true;
        }
        var availability = POLICY.availabilityAt(account, firstScheduledYear);
        if (availability != RothConversionEligibilityPolicy.EmployerDistributionAvailability.UNAVAILABLE) {
            return true;
        }
        var explicit = account.getRothConversionAvailability();
        return explicit != null
                && explicit.firstEligibleYear() != null
                && explicit.firstEligibleYear() <= endYear;
    }

    private static boolean hasDestination(List<Account> accounts, AccountOwnership owner) {
        return accounts.stream().anyMatch(account -> account.getOwnership() == owner
                && RothConversionEligibilityPolicy.isSupportedDestination(account.getType()));
    }

    private static String uniqueName(AccountOwnership owner, Set<String> usedNames) {
        String ownerName = owner == AccountOwnership.PRIMARY ? "Primary" : "Spouse";
        String base = ownerName + " Roth IRA (Modeled)";
        String candidate = base;
        int suffix = 2;
        while (!usedNames.add(normalizedName(candidate))) {
            candidate = base + " " + suffix++;
        }
        return candidate;
    }

    private static String normalizedName(String name) {
        return name.strip().toLowerCase(Locale.ROOT);
    }
}
