package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.AccountReference;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.retirementownership.RetirementOwnershipDisposition;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.RetirementParticipantFacts;
import com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.retirementownership.RetirementOwnershipResolver;
import com.daviddunn.retirementplanner.domain.retirementownership.Spousal401kRollover;
import com.daviddunn.retirementplanner.domain.rmd.RmdBalanceSnapshot;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdMembership;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.rules.RmdRules;
import com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy;
import com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode;
import com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode;

import java.time.LocalDate;
import java.time.Year;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import static com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.Reason.*;

/** Admission and annual binding for the explicitly requested Florida Basic deterministic route. */
final class SpousalIraRmdPolicy {
    enum Treatment { OWNER_IRA, OWNER_ROLLOVER, BENEFICIARY_IRA, BENEFICIARY_401K }
    private final LocalDate opening;
    private final LocalDate death;
    private final EffectiveHouseholdDeathView deaths;
    private final AccountOwnership deceased;
    private final AccountOwnership survivor;
    private final Map<AccountOwnership, LocalDate> births;
    private final List<AccountReference> accounts;
    private final Set<AccountReference> cleared;
    private final SpousalInheritanceAssumption selection;
    private final RmdRules rules;
    private final int survivorStartingAge;
    private final int decedentFirstDistributionYear;
    private final boolean employerRollovers;
    private final boolean contractProfile;
    private final com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable beneficiaryRules;
    private final boolean beneficiaryTreatment;
    private final boolean federal;
    private final boolean beneficiary401k;
    final boolean ordinaryEnabled;
    private final boolean deathYearPolicy;
    private final boolean appliedRothSuccession;
    private final boolean federalRothSuccession;
    private final Treatment treatment;
    private final boolean originalRolloverFamily;
    private final boolean combinedFamilies;
    private final boolean postRbd;
    private final boolean postRbdRollover;

    String rothCompositionPolicy() {
        String family = combinedFamilies ? "COMBINED_IRA_401K" : originalRolloverFamily ? "ORIGINAL_ROLLOVER_IRA"
                : "SINGLE_FAMILY";
        return "FL-BASIC-TRADITIONAL-" + family + "-" + treatment.name().replace('_', '-')
                + (deathYearPolicy ? "-DEATH-YEAR" : "-ORDINARY") + "-V1";
    }

    static boolean requested(RetirementPlan plan) {
        return requested(plan, AccountType.TRADITIONAL_IRA, SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER);
    }

    static boolean rolloverRequested(RetirementPlan plan) {
        return requested(plan, AccountType.TRADITIONAL_401K, SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER);
    }

    static boolean beneficiaryRequested(RetirementPlan plan) {
        return requested(plan, AccountType.TRADITIONAL_IRA, SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY);
    }

    static boolean beneficiary401kRequested(RetirementPlan plan) {
        return requested(plan, AccountType.TRADITIONAL_401K, SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY);
    }

    private static boolean requested(RetirementPlan plan, AccountType sourceType,
            SpousalInheritanceAssumption.Treatment selected) {
        return requestFailure(plan, sourceType, selected) == SpousalInheritanceAdmission.Prerequisite.NONE;
    }

    static SpousalInheritanceAdmission.Prerequisite requestFailure(RetirementPlan plan, AccountType sourceType,
            SpousalInheritanceAssumption.Treatment selected) {
        return requestFailure(plan, sourceType, selected, false);
    }

    private static SpousalInheritanceAdmission.Prerequisite requestFailure(RetirementPlan plan, AccountType sourceType,
            SpousalInheritanceAssumption.Treatment selected, boolean federal) {
        var assumptions = plan.getPlanningAssumptions();
        var choice = assumptions.getEconomicAssumptions().getSpousalInheritance();
        if (choice == null) return SpousalInheritanceAdmission.Prerequisite.MISSING_ELECTION;
        if (choice.treatment() != selected) return SpousalInheritanceAdmission.Prerequisite.DIFFERENT_ELECTION;
        if (!federal && assumptions.getStateTaxAssumptions().jurisdiction() != StateTaxJurisdiction.FL)
            return SpousalInheritanceAdmission.Prerequisite.JURISDICTION;
        if (!federal && FinancialCalculationPolicy.resolved(plan) != FinancialCalculationMode.BASIC)
            return SpousalInheritanceAdmission.Prerequisite.FINANCIAL_MODE;
        if (!plan.getHousehold().hasSpouse()) return SpousalInheritanceAdmission.Prerequisite.SPOUSE_ABSENT;
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(), assumptions.getDeathScenarioAssumptions(),
                Optional.empty());
        int lastYear = finalRequestYear(plan);
        var firstDeath = deaths.firstDeathYear();
        if (firstDeath.isEmpty()) return SpousalInheritanceAdmission.Prerequisite.NO_EFFECTIVE_DEATH;
        if (firstDeath.orElseThrow().getValue() >= lastYear)
            return SpousalInheritanceAdmission.Prerequisite.NO_FOLLOWING_PROJECTION_YEAR;
        boolean matchingSource = false;
        for (var account : plan.getAccountPortfolio().getAccounts()) {
            if (!matchesRequestSource(account, sourceType, deaths, lastYear)) continue;
            matchingSource = true;
            if (sourceType != AccountType.TRADITIONAL_401K
                    || selected == SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY
                    || account.getCurrentBalance().signum() > 0) {
                return SpousalInheritanceAdmission.Prerequisite.NONE;
            }
        }
        return matchingSource ? SpousalInheritanceAdmission.Prerequisite.NO_POSITIVE_OWNER_EMPLOYER_SOURCE
                : SpousalInheritanceAdmission.Prerequisite.NO_MATCHING_DECEASED_SOURCE;
    }

    static boolean matchesRequestSource(com.daviddunn.retirementplanner.domain.financial.Account account,
            AccountType sourceType, EffectiveHouseholdDeathView deaths, int lastYear) {
        return account.getType() == sourceType && !deaths.isAlive(account.getOwnership(), lastYear);
    }

    static boolean originalRothRequest(RetirementPlan plan, SpousalInheritanceAssumption.Treatment election) {
        var independent = plan.getIndependentTaxPolicy();
        // A Roth-only succession can coexist with the survivor's own Traditional IRA.
        // Keep deceased Traditional positions on their existing admission path.
        if (independent != null && (independent.options().stateMode() != StateIncomeTaxMode.OFF
                || independent.options().niitMode() != NiitCalculationMode.OFF
                || requestFailure(plan, AccountType.TRADITIONAL_IRA, election, true)
                        != SpousalInheritanceAdmission.Prerequisite.NO_MATCHING_DECEASED_SOURCE)) return false;
        return FederalRetirementIntegration.supportsTaxSources(plan)
                && plan.getAccountPortfolio().getAccounts().stream().allMatch(account -> switch (account.getType()) {
                    case ROTH_IRA, CHECKING, TRADITIONAL_IRA -> true;
                    default -> false;
                })
                && requestFailure(plan, AccountType.ROTH_IRA, election, true) == SpousalInheritanceAdmission.Prerequisite.NONE;
    }

    private boolean includesEmployer(AccountType type) {
        return type == AccountType.TRADITIONAL_401K || contractProfile && type == AccountType.TRADITIONAL_403B
                || federal && type == AccountType.TRADITIONAL_GOVERNMENTAL_457B;
    }

    private boolean includesOriginalIra(AccountType type) {
        return type == AccountType.TRADITIONAL_IRA || federal && type.isSepOrSimpleIra() || originalRolloverFamily && type == AccountType.ROLLOVER_IRA;
    }

    static boolean originalRolloverRequested(RetirementPlan plan) {
        return requested(plan, AccountType.ROLLOVER_IRA, SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER)
                || requested(plan, AccountType.ROLLOVER_IRA, SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY);
    }

    static int finalRequestYear(RetirementPlan plan) {
        var assumptions = plan.getPlanningAssumptions();
        return assumptions.getProjectionStartDate().getYear() + assumptions.getProjectionLengthYears() - 1;
    }

    SpousalIraRmdPolicy(RetirementPlan plan, RmdRules rules) {
        this(plan, rules, false);
    }

    SpousalIraRmdPolicy(RetirementPlan plan, RmdRules rules, boolean employerRollovers) {
        this(plan, rules, employerRollovers ? Treatment.OWNER_ROLLOVER : Treatment.OWNER_IRA);
    }

    SpousalIraRmdPolicy(RetirementPlan plan, RmdRules rules, Treatment treatment) {
        this(plan, rules, treatment, false);
    }

    SpousalIraRmdPolicy(RetirementPlan plan, RmdRules rules, Treatment treatment, boolean ordinaryEnabled) {
        this(plan, rules, treatment, ordinaryEnabled, false);
    }

    SpousalIraRmdPolicy(RetirementPlan plan, RmdRules rules, Treatment treatment, boolean ordinaryEnabled,
            boolean deathYearPolicy) {
        this(plan, rules, treatment, ordinaryEnabled, deathYearPolicy, false);
    }

    SpousalIraRmdPolicy(RetirementPlan plan, RmdRules rules, Treatment treatment, boolean ordinaryEnabled,
            boolean deathYearPolicy, boolean originalRolloverFamily) {
        this(plan, rules, treatment, ordinaryEnabled, deathYearPolicy, originalRolloverFamily, false);
    }

    SpousalIraRmdPolicy(RetirementPlan plan, RmdRules rules, Treatment treatment, boolean ordinaryEnabled,
            boolean deathYearPolicy, boolean originalRolloverFamily, boolean combinedFamilies) {
        this(plan, rules, treatment, ordinaryEnabled, deathYearPolicy, originalRolloverFamily, combinedFamilies, false);
    }

    SpousalIraRmdPolicy(RetirementPlan plan, RmdRules rules, Treatment treatment, boolean ordinaryEnabled,
            boolean deathYearPolicy, boolean originalRolloverFamily, boolean combinedFamilies, boolean appliedRothSuccession) {
        this(plan, rules, treatment, ordinaryEnabled, deathYearPolicy, originalRolloverFamily, combinedFamilies,
                appliedRothSuccession, false);
    }

    static SpousalIraRmdPolicy federalTraditionalIra(RetirementPlan plan, RmdRules rules,
            SpousalInheritanceAssumption.Treatment election, boolean deathYearPolicy) {
        return federalTraditionalIra(plan, rules, election, deathYearPolicy, false, false, false, false);
    }

    static SpousalIraRmdPolicy federalTraditionalIra(RetirementPlan plan, RmdRules rules,
            SpousalInheritanceAssumption.Treatment election, boolean deathYearPolicy, boolean appliedRothSuccession,
            boolean originalRolloverFamily, boolean employerProfile, boolean contractProfile) {
        return federalTraditionalIra(plan, rules, election, deathYearPolicy, appliedRothSuccession,
                originalRolloverFamily, employerProfile, contractProfile, null);
    }

    static SpousalIraRmdPolicy federalTraditionalIra(RetirementPlan plan, RmdRules rules,
            SpousalInheritanceAssumption.Treatment election, boolean deathYearPolicy, boolean appliedRothSuccession,
            boolean originalRolloverFamily, boolean employerProfile, boolean contractProfile,
            com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable beneficiaryRules) {
        boolean owner = election == SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER;
        boolean governmentalSuccession = requestFailure(plan, AccountType.TRADITIONAL_GOVERNMENTAL_457B, election, true)
                == SpousalInheritanceAdmission.Prerequisite.NONE;
        boolean employerSuccession = governmentalSuccession || employerProfile && requestFailure(plan, AccountType.TRADITIONAL_401K, election, true)
                == SpousalInheritanceAdmission.Prerequisite.NONE
                || contractProfile && requestFailure(plan, AccountType.TRADITIONAL_403B, election, true)
                        == SpousalInheritanceAdmission.Prerequisite.NONE;
        Treatment treatment = employerSuccession
                ? (owner ? Treatment.OWNER_ROLLOVER : Treatment.BENEFICIARY_401K)
                : (owner ? Treatment.OWNER_IRA : Treatment.BENEFICIARY_IRA);
        return new SpousalIraRmdPolicy(plan, rules, treatment, true, deathYearPolicy, originalRolloverFamily,
                employerSuccession, appliedRothSuccession, true, employerProfile || contractProfile || governmentalSuccession, contractProfile, beneficiaryRules);
    }

    private SpousalIraRmdPolicy(RetirementPlan plan, RmdRules rules, Treatment treatment, boolean ordinaryEnabled,
            boolean deathYearPolicy, boolean originalRolloverFamily, boolean combinedFamilies,
            boolean appliedRothSuccession, boolean federal) {
        this(plan, rules, treatment, ordinaryEnabled, deathYearPolicy, originalRolloverFamily,
                combinedFamilies, appliedRothSuccession, federal, false, false);
    }

    private SpousalIraRmdPolicy(RetirementPlan plan, RmdRules rules, Treatment treatment, boolean ordinaryEnabled,
            boolean deathYearPolicy, boolean originalRolloverFamily, boolean combinedFamilies,
            boolean appliedRothSuccession, boolean federal, boolean simplifiedEmployer, boolean contractProfile) {
        this(plan, rules, treatment, ordinaryEnabled, deathYearPolicy, originalRolloverFamily, combinedFamilies,
                appliedRothSuccession, federal, simplifiedEmployer, contractProfile, null);
    }

    private SpousalIraRmdPolicy(RetirementPlan plan, RmdRules rules, Treatment treatment, boolean ordinaryEnabled,
            boolean deathYearPolicy, boolean originalRolloverFamily, boolean combinedFamilies,
            boolean appliedRothSuccession, boolean federal, boolean simplifiedEmployer, boolean contractProfile,
            com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable beneficiaryRules) {
        this.beneficiaryRules = beneficiaryRules;
        this.federal = federal;
        this.contractProfile = contractProfile;
        this.combinedFamilies = combinedFamilies;
        this.appliedRothSuccession = appliedRothSuccession;
        this.federalRothSuccession = federal && appliedRothSuccession;
        this.treatment = treatment;
        this.originalRolloverFamily = originalRolloverFamily;
        this.deathYearPolicy = deathYearPolicy;
        this.rules = rules;
        this.ordinaryEnabled = ordinaryEnabled;
        employerRollovers = treatment == Treatment.OWNER_ROLLOVER;
        beneficiary401k = treatment == Treatment.BENEFICIARY_401K;
        postRbdRollover = deathYearPolicy && employerRollovers;
        beneficiaryTreatment = treatment == Treatment.BENEFICIARY_IRA || beneficiary401k;
        var assumptions = plan.getPlanningAssumptions();
        opening = assumptions.getProjectionStartDate();
        var election = beneficiaryTreatment ? SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY
                : SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER;
        boolean requested = federal ? simplifiedEmployer && (employerRollovers || beneficiary401k)
                || appliedRothSuccession && originalRothRequest(plan, election)
                || appliedRothSuccession && java.util.stream.Stream.of(AccountType.values())
                        .filter(AccountType::isRothEmployerPlan)
                        .anyMatch(type -> requestFailure(plan, type, election, true) == SpousalInheritanceAdmission.Prerequisite.NONE)
                || requestFailure(plan, AccountType.SEP_IRA, election, true)
                        == SpousalInheritanceAdmission.Prerequisite.NONE
                || requestFailure(plan, AccountType.SIMPLE_IRA, election, true)
                        == SpousalInheritanceAdmission.Prerequisite.NONE
                || requestFailure(plan, AccountType.TRADITIONAL_IRA, election, true)
                        == SpousalInheritanceAdmission.Prerequisite.NONE
                || originalRolloverFamily && requestFailure(plan, AccountType.ROLLOVER_IRA, election, true)
                        == SpousalInheritanceAdmission.Prerequisite.NONE
                : switch (treatment) {
            case OWNER_IRA -> requested(plan) || originalRolloverFamily && requested(plan, AccountType.ROLLOVER_IRA, SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER);
            case OWNER_ROLLOVER -> rolloverRequested(plan);
            case BENEFICIARY_IRA -> beneficiaryRequested(plan) || originalRolloverFamily && requested(plan, AccountType.ROLLOVER_IRA, SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY);
            case BENEFICIARY_401K -> beneficiary401kRequested(plan);
        };
        if (!requested)
            throw new SpousalIraRmdUnavailable(opening.getYear(), UNSUPPORTED_POLICY_OR_ACCOUNT,
                federal && originalRolloverFamily ? "The original Traditional or Rollover IRA succession prerequisites are not satisfied."
                        : federal ? "The original Traditional IRA succession prerequisites are not satisfied."
                        : "Applied spousal retirement treatment requires an eligible Florida Basic deterministic request.");
        selection = assumptions.getEconomicAssumptions().getSpousalInheritance();
        deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(), assumptions.getDeathScenarioAssumptions(),
                Optional.empty());
        deceased = deaths.deathDate(AccountOwnership.PRIMARY).isPresent() ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        survivor = deceased == AccountOwnership.PRIMARY ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        death = deaths.deathDate(deceased).orElseThrow();
        if (death.isBefore(opening)) throw refusal(death.getYear(), INVALID_OWNERSHIP_CHRONOLOGY,
                "First death must be within the modeled period.");
        if (beneficiaryTreatment && death.getYear() < 2025) {
            throw refusal(death.getYear(), INVALID_OWNERSHIP_CHRONOLOGY,
                    "This beneficiary method applies to modeled deaths from 2025 onward.");
        }
        var birthDates = new EnumMap<AccountOwnership, LocalDate>(AccountOwnership.class);
        plan.getHousehold().peopleByOwner().forEach((owner, person) -> {
            var birth = person.getBirthDate();
            if (birth == null || !birth.isBefore(death) || birth.isAfter(opening) || birth.getYear() < 1960) {
                throw refusal(death.getYear(), INVALID_OWNERSHIP_CHRONOLOGY,
                        "This policy requires supported birth dates in the 1960-or-later cohort.");
            }
            birthDates.put(owner, birth);
        });
        births = Map.copyOf(birthDates);
        var decedentBirth = births.get(deceased);
        survivorStartingAge = startingAge(births.get(survivor));
        decedentFirstDistributionYear = decedentBirth.getYear() + startingAge(decedentBirth);
        postRbd = !death.isBefore(LocalDate.of(decedentFirstDistributionYear + 1, 4, 1));
        // Keep the frozen death-year policy stamp and annual dispatch. Only the decedent's
        // Traditional admission checks need exposure, including any opening distribution evidence.
        boolean requiresDecedentTraditionalRmd = !federalRothSuccession
                || plan.getAccountPortfolio().getAccounts(deceased).stream().anyMatch(account ->
                        (includesOriginalIra(account.getType()) || includesEmployer(account.getType()))
                                && SpousalInheritanceAdmission.hasFinancialExposure(account));
        if (requiresDecedentTraditionalRmd && deathYearPolicy && (death.getYear() < decedentFirstDistributionYear
                || (beneficiary401k || postRbdRollover) && !postRbd)) {
            throw refusal(death.getYear(), UNSUPPORTED_POLICY_OR_ACCOUNT,
                    "This death-year policy requires compatible account and required beginning date chronology.");
        }
        boolean projectsLivingOwnerMinimum = opening.getYear() <= decedentFirstDistributionYear
                && death.getYear() > decedentFirstDistributionYear;
        if (requiresDecedentTraditionalRmd && deathYearPolicy && (postRbd || projectsLivingOwnerMinimum) && survivorIsMoreThanTenYearsYounger()) {
            throw refusal(death.getYear(), UNSUPPORTED_POLICY_OR_ACCOUNT,
                    "The original retirement account would require the Joint and Last Survivor Table in a modeled distribution year.");
        }
        if (requiresDecedentTraditionalRmd && !deathYearPolicy && death.getYear() >= decedentFirstDistributionYear) {
            throw refusal(death.getYear(), UNRESOLVED_MANDATORY_DISTRIBUTION,
                    "Death was in or after the deceased spouse's earliest applicable owner distribution year.");
        }
        accounts = plan.getAccountPortfolio().getAccounts().stream().map(AccountReference::capture).toList();
        if (new HashSet<>(accounts).size() != accounts.size()) throw refusal(death.getYear(),
                MISSING_OR_DUPLICATE_SOURCE, "The original portfolio contains a duplicate position.");
        var clearedAccounts = new HashSet<AccountReference>();
        for (var account : plan.getAccountPortfolio().getAccounts()) {
            if (simplifiedEmployer && includesEmployer(account.getType())) {
                verifySimplifiedEmployerFacts(account, births.get(account.getOwnership()));
            }
            if ((account.getType() == AccountType.INHERITED_TRADITIONAL_IRA || account.getType() == AccountType.INHERITED_ROTH_IRA)
                    && account.getCurrentBalance().signum() > 0) {
                throw refusal(opening.getYear(), UNSUPPORTED_POLICY_OR_ACCOUNT,
                        "The applied projection has an existing inherited-account obligation.");
            }
            if (account.getOwnership() != deceased) continue;
            if (appliedRothSuccession && (account.getType() == AccountType.ROTH_IRA || account.getType().isRothEmployerPlan())) continue;
            boolean ira = includesOriginalIra(account.getType());
            boolean employer = (employerRollovers || beneficiary401k) && includesEmployer(account.getType());
            if (originalRolloverFamily && !ira && !(combinedFamilies && employer) && account.getType().requiresIndividualOwnership()
                    && SpousalInheritanceAdmission.hasFinancialExposure(account)) {
                throw refusal(death.getYear(), UNSUPPORTED_POLICY_OR_ACCOUNT,
                        "The original IRA-family route cannot apply to this additional deceased-owned account type: "
                                + account.getType() + ".");
            }
            if (!combinedFamilies && deathYearPolicy && !((beneficiary401k || postRbdRollover) ? employer : ira) && account.getType().requiresIndividualOwnership()
                    && account.getCurrentBalance().signum() > 0) {
                throw refusal(death.getYear(), UNSUPPORTED_POLICY_OR_ACCOUNT,
                        "The death-year policy requires complete holdings of the supported account family. "
                        + "The selected " + (beneficiary401k || postRbdRollover ? AccountType.TRADITIONAL_401K
                                : AccountType.TRADITIONAL_IRA)
                        + " route does not cover this additional deceased-owned account type: "
                        + account.getType() + ".");
            }
            if (!ira && !employer || !combinedFamilies && deathYearPolicy && (beneficiary401k || postRbdRollover) && !employer) continue;
            var openingRmd = account.getOpeningRmdAccountData();
            if (originalRolloverFamily && opening.equals(death) && openingRmd != null
                    && openingRmd.getRmdAlreadyDistributedBeforeProjection().signum() > 0) {
                throw refusal(death.getYear(), INCOMPATIBLE_ACCOUNT_HISTORY,
                        "The original IRA-family route requires an unpaid opening-at-death minimum. Previously paid amounts need separate treatment.");
            }
            if (openingRmd != null && (openingRmd.getDistributionYear() != opening.getYear()
                    || (!deathYearPolicy || opening.equals(death))
                        && openingRmd.getRmdAlreadyDistributedBeforeProjection().signum() != 0)) {
                throw refusal(death.getYear(), INCOMPATIBLE_ACCOUNT_HISTORY,
                        "The decedent's opening RMD data conflict with the applicable year or modeled payment chronology.");
            }
            if (deathYearPolicy && requiresDecedentTraditionalRmd) {
                if (employer) {
                    var facts = account.getRetirementParticipantFacts();
                    if (!simplifiedEmployer) verifyEmployerRequiredBeginningDate(account.getName(), facts);
                    if (postRbdRollover && !simplifiedEmployer
                            && !Boolean.TRUE.equals(facts.confirmedPostRbdDirectRollover())) {
                        throw refusal(death.getYear(), UNSUPPORTED_POLICY_OR_ACCOUNT,
                                "Confirm the direct rollover terms for " + account.getName() + ".");
                    }
                }
                if (ira && !account.getRetirementParticipantFacts().equals(RetirementParticipantFacts.UNKNOWN)) {
                    throw refusal(death.getYear(), INCOMPATIBLE_ACCOUNT_HISTORY,
                            "The original traditional IRA has conflicting participant facts.");
                }
                boolean opensAtDeath = opening.equals(death);
                if (opensAtDeath && (openingRmd == null
                        || openingRmd.getPriorDecember31Balance().compareTo(account.getCurrentBalance()) != 0)) {
                    throw refusal(death.getYear(), INCOMPATIBLE_ACCOUNT_HISTORY,
                            "Opening at death requires the preceding December 31 balance to agree with the original opening position.");
                }
                if (opening.getYear() > decedentFirstDistributionYear
                        && (openingRmd == null || !Boolean.TRUE.equals(openingRmd.getPrecedingYearsSatisfied()))) {
                    throw refusal(death.getYear(), UNRESOLVED_MANDATORY_DISTRIBUTION,
                            "Confirm that all earlier calendar-year RMD obligations for the original retirement source are resolved.");
                }
            }
            if (beneficiary401k && employer) {
                // The pre-first-distribution-year gate precedes even the earliest age-based April 1 RBD.
                var facts = AccountReference.capture(account).participantFacts();
                if ((facts.separationDate() != null && facts.separationDate().isAfter(death))
                        || (facts.retirementConditionsMetDate() != null && facts.retirementConditionsMetDate().isAfter(death))) {
                    throw refusal(death.getYear(), INCOMPATIBLE_ACCOUNT_HISTORY,
                            "Dated employer facts conflict with the participant's death.");
                }
            }
            if (ira || (beneficiary401k || postRbdRollover) && employer) clearedAccounts.add(AccountReference.capture(account));
        }
        cleared = Set.copyOf(clearedAccounts);
    }

    private void verifySimplifiedEmployerFacts(com.daviddunn.retirementplanner.domain.financial.Account account,
            LocalDate birth) {
        var facts = account.getRetirementParticipantFacts();
        var firstYearEnd = LocalDate.of(birth.getYear() + startingAge(birth), 12, 31);
        var rbd = LocalDate.of(firstYearEnd.getYear() + 1, 4, 1);
        if (facts.separationStatusOn(firstYearEnd) == RetirementParticipantFacts.SeparationStatus.NOT_SEPARATED
                || facts.retirementConditionsStatusOn(firstYearEnd) == RetirementParticipantFacts.RetirementConditionsStatus.NOT_MET
                || facts.confirmedPostRbdBeneficiaryRequiredBeginningDate() != null
                    && !rbd.equals(facts.confirmedPostRbdBeneficiaryRequiredBeginningDate())
                || account.getOwnership() == deceased && employerRollovers
                    && Boolean.FALSE.equals(facts.confirmedPostRbdDirectRollover())
                || account.getOwnership() == deceased
                    && (facts.separationDate() != null && facts.separationDate().isAfter(death)
                        || facts.retirementConditionsMetDate() != null && facts.retirementConditionsMetDate().isAfter(death))
                || facts.separationDate() != null && facts.separationDate().isBefore(birth)
                || facts.retirementConditionsMetDate() != null && facts.retirementConditionsMetDate().isBefore(birth)) {
            throw refusal(death.getYear(), INCOMPATIBLE_ACCOUNT_HISTORY,
                    "Explicit " + account.getType() + " participant or rollover facts conflict with the modeled employer profile.");
        }
    }

    private void verifyEmployerRequiredBeginningDate(String planName, RetirementParticipantFacts facts) {
        var applicableYearEnd = LocalDate.of(decedentFirstDistributionYear, 12, 31);
        var supportedRbd = LocalDate.of(decedentFirstDistributionYear + 1, 4, 1);
        if (!supportedRbd.equals(facts.confirmedPostRbdBeneficiaryRequiredBeginningDate())
                || facts.separationStatusOn(applicableYearEnd) != RetirementParticipantFacts.SeparationStatus.SEPARATED
                || facts.retirementConditionsStatusOn(applicableYearEnd)
                        != RetirementParticipantFacts.RetirementConditionsStatus.MET
                || facts.separationDate().isBefore(births.get(deceased))
                || facts.retirementConditionsMetDate().isBefore(births.get(deceased))) {
            throw refusal(death.getYear(), INCOMPATIBLE_ACCOUNT_HISTORY,
                    "The 401(k) \"" + planName + "\" requires dated retirement by the applicable-age year and plan "
                    + "confirmation of the legal April 1 required beginning date and compatible sole-spouse payout terms.");
        }
    }

    private boolean survivorIsMoreThanTenYearsYounger() {
        return births.get(survivor).isAfter(births.get(deceased).plusYears(10));
    }

    AccountOwnership survivorOwner() { return survivor; }

    boolean inSurvivorPeriod(int year) { return year >= death.getYear(); }

    SpousalIraRmdMembership membership(int year, ProjectedPortfolio portfolio, RmdBalanceSnapshot prior) {
        return membership(year, portfolio, prior, Map.of(), false);
    }

    SpousalIraRmdMembership mandatoryBeforeRollover(int year, ProjectedPortfolio portfolio, RmdBalanceSnapshot prior) {
        if (!postRbdRollover || year != death.getYear() + 1) return null;
        return new SpousalIraRmdMembership(rolloverPaymentOwnership(year), survivor, prior, portfolio, Map.of(), year,
                death.getYear(), false, false, beneficiaryRules);
    }

    com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership rolloverPaymentOwnership(int year) {
        if (!postRbdRollover || year != death.getYear() + 1) throw refusal(year, INVALID_OWNERSHIP_CHRONOLOGY,
                "The original plan payment belongs to the January rollover year.");
        var intermediateChoice = new SpousalInheritanceAssumption(SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY);
        return RetirementOwnershipResolver.resolveForPlanning(Year.of(year), opening, deaths, births, rules,
                accounts, intermediateChoice, combinedFamilies ? cleared.stream()
                        .filter(source -> includesEmployer(source.type()))
                        .collect(java.util.stream.Collectors.toUnmodifiableSet()) : cleared, Map.of(), true);
    }

    Map<AccountReference, Spousal401kRollover> rolloversAtOpening(
            int year, ProjectedPortfolio portfolio, RmdBalanceSnapshot prior) {
        return rolloversAtOpening(year, portfolio, prior, null);
    }

    Map<AccountReference, Spousal401kRollover> rolloversAtOpening(
            int year, ProjectedPortfolio portfolio, RmdBalanceSnapshot prior, SpousalIraRmdMembership mandatory) {
        if (!employerRollovers || year != death.getYear() + 1) return Map.of();
        if (prior == null || !prior.getSnapshotDate().equals(death.withDayOfYear(death.lengthOfYear()))) {
            throw refusal(year, MISSING_OR_DUPLICATE_SOURCE, "The original employer occurrence requires a December 31 balance.");
        }
        var priorBySource = new HashMap<AccountReference, java.math.BigDecimal>();
        for (var position : prior.getAccountBalances()) {
            if (priorBySource.putIfAbsent(AccountReference.capture(position.getAccount()), position.getBalance()) != null) {
                throw refusal(year, MISSING_OR_DUPLICATE_SOURCE, "The prior balance contains a duplicate account occurrence.");
            }
        }
        var exclusions = new HashMap<AccountReference, java.math.BigDecimal>();
        if (mandatory != null) {
            for (var obligation : mandatory.beneficiaryEmployerObligations()) {
                exclusions.put(obligation.source(), obligation.requiredAmount());
            }
        }
        var result = new LinkedHashMap<AccountReference, Spousal401kRollover>();
        for (var position : portfolio.getAccountBalances()) {
            var account = position.getAccount();
            if (account.getOwnership() != deceased || !includesEmployer(account.getType())) continue;
            var source = AccountReference.capture(account);
            var closing = priorBySource.remove(source);
            if (closing == null) throw refusal(year, MISSING_OR_DUPLICATE_SOURCE, "An original employer occurrence is missing or duplicated.");
            var excluded = postRbdRollover ? exclusions.remove(source) : java.math.BigDecimal.ZERO;
            if (excluded == null) throw refusal(year, UNRESOLVED_MANDATORY_DISTRIBUTION,
                    "The original plan has no verified rollover-year minimum.");
            var eligible = closing.subtract(excluded);
            if (eligible.compareTo(position.getBalance()) != 0) {
                throw refusal(year, INCOMPATIBLE_ACCOUNT_HISTORY, "The original employer opening balance differs from the preceding closing balance.");
            }
            if (eligible.signum() == 0) continue;
            if (death.getYear() < 2025) {
                throw refusal(year, INVALID_OWNERSHIP_CHRONOLOGY,
                        "The modeled death precedes the applicable final employer RMD rules.");
            }
            // The distribution and receipt are both January 1. The modeled sole spouse uses the default
            // life-expectancy method until then. A beneficiary RMD for the rollover year is ineligible,
            // including when its year-end deadline has not passed.
            if (!postRbdRollover && year >= decedentFirstDistributionYear) {
                throw refusal(year, UNRESOLVED_MANDATORY_DISTRIBUTION,
                        "An employer beneficiary distribution is required in the rollover year and must be excluded first.");
            }
            RetirementParticipantFacts facts = source.participantFacts();
            if (facts.separationDate() != null && facts.separationDate().isAfter(death)
                    || facts.retirementConditionsMetDate() != null && facts.retirementConditionsMetDate().isAfter(death)) {
                throw refusal(year, INCOMPATIBLE_ACCOUNT_HISTORY, "Dated employer facts conflict with the participant's death.");
            }
            result.put(source, new Spousal401kRollover(source, survivor, death.plusYears(1), eligible));
        }
        if (!exclusions.isEmpty() || priorBySource.keySet().stream().anyMatch(ref -> ref.owner() == deceased
                && includesEmployer(ref.type()))) {
            throw refusal(year, MISSING_OR_DUPLICATE_SOURCE, "A prior employer balance does not identify an opening position.");
        }
        return java.util.Collections.unmodifiableMap(result);
    }

    SpousalIraRmdMembership membership(int year, ProjectedPortfolio portfolio, RmdBalanceSnapshot prior,
            Map<AccountReference, Spousal401kRollover> rollovers) {
        return membership(year, portfolio, prior, rollovers, false);
    }

    SpousalIraRmdMembership membership(int year, ProjectedPortfolio portfolio, RmdBalanceSnapshot prior,
            Map<AccountReference, Spousal401kRollover> rollovers, boolean ownerAccessibleSuccessors) {
        if (!inSurvivorPeriod(year)) return null;
        for (var position : portfolio.getAccountBalances()) {
            var account = position.getAccount();
            var type = account.getType();
            if (position.getBalance().signum() == 0 || !type.requiresIndividualOwnership()) continue;
            if (appliedRothSuccession && account.getOwnership() == deceased
                    && (type == AccountType.ROTH_IRA || type.isRothEmployerPlan())) continue;
            if (type == AccountType.INHERITED_TRADITIONAL_IRA || type == AccountType.INHERITED_ROTH_IRA
                    || !originalRolloverFamily && account.getOwnership() == survivor && type == AccountType.ROLLOVER_IRA
                    || account.getOwnership() == deceased && !includesOriginalIra(type)
                        && !(includesEmployer(type) && (beneficiary401k
                            || employerRollovers && (year == death.getYear()
                                || rollovers.containsKey(AccountReference.capture(account)))))) {
                throw refusal(year, UNSUPPORTED_POLICY_OR_ACCOUNT,
                        "An unresolved inherited or non-personal-IRA obligation requires separate treatment.");
            }
        }
        if (year == death.getYear() && !(deathYearPolicy && postRbd)) return null;
        var survivorBirth = births.get(survivor);
        int age = year - survivorBirth.getYear();
        if (age >= survivorStartingAge) {
            try {
                rules.getLifeExpectancyFactor(age);
            } catch (IllegalArgumentException unsupported) {
                throw refusal(year, UNSUPPORTED_POLICY_OR_ACCOUNT, "The survivor's Uniform Lifetime divisor is unavailable.");
            }
        }
        var ownership = ownership(year, rollovers);
        return new SpousalIraRmdMembership(ownership, survivor, prior, portfolio, rollovers,
                beneficiaryTreatment && year > death.getYear()
                        && (!federalRothSuccession || ownership.accounts().values().stream().anyMatch(disposition ->
                                disposition.status() == RetirementOwnershipDisposition.Status.ELIGIBLE_SPOUSAL_BENEFICIARY))
                        ? Math.max(death.getYear() + 1, decedentFirstDistributionYear) : null,
                deathYearPolicy && postRbd ? death.getYear() : null, originalRolloverFamily, ownerAccessibleSuccessors, beneficiaryRules);
    }

    com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership ownership(int year) {
        return ownership(year, Map.of());
    }

    com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership ownership(int year,
            Map<AccountReference, Spousal401kRollover> rollovers) {
        var result = reportingOwnership(year, rollovers);
        if (deathYearPolicy) {
            var requiredBindings = postRbdRollover && year > death.getYear() ? rollovers.keySet() : cleared;
            if ((year > death.getYear() || postRbd && year == death.getYear())
                    && requiredBindings.stream().anyMatch(ref -> result.accounts().get(ref).effectiveRmdRecipient().orElse(null) != survivor)) {
                throw refusal(year, UNRESOLVED_MANDATORY_DISTRIBUTION, "Unable to bind the original retirement source to the surviving spouse.");
            }
        } else if (java.util.stream.Stream.concat(cleared.stream(), rollovers.keySet().stream())
                .anyMatch(ref -> result.accounts().get(ref).effectiveRmdRecipient().orElse(null) != survivor)) {
            throw refusal(year, UNRESOLVED_MANDATORY_DISTRIBUTION, "The selected spousal retirement treatment could not be established.");
        }
        return result;
    }

    /** Resolves authority alone, including restricted years without an executable withdrawal. */
    com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership reportingOwnership(int year,
            Map<AccountReference, Spousal401kRollover> rollovers) {
        if (deathYearPolicy) {
            return RetirementOwnershipResolver.resolveForPlanning(Year.of(year), opening, deaths, births, rules,
                    accounts, selection, cleared, postRbdRollover && year <= death.getYear() ? Map.of() : rollovers,
                    true, originalRolloverFamily);
        }
        return beneficiaryTreatment
                ? RetirementOwnershipResolver.resolveForBeneficiaryPlanning(Year.of(year), opening, deaths, births, rules,
                        accounts, selection, cleared, originalRolloverFamily)
                : RetirementOwnershipResolver.resolveForPlanning(Year.of(year), opening, deaths, births, rules,
                        accounts, selection, cleared, rollovers, false, originalRolloverFamily);
    }

    com.daviddunn.retirementplanner.domain.withdrawal.WithdrawalStrategy restrictOrdinaryFunding(
            com.daviddunn.retirementplanner.domain.withdrawal.WithdrawalStrategy strategy, int year,
            SpousalIraRmdMembership membership, boolean rothRestrictedSeparately) {
        if (!inSurvivorPeriod(year)) return strategy;
        var firstPossibleDate = LocalDate.of(year, 1, 1);
        return portfolio -> strategy.orderAccounts(portfolio).stream().filter(position -> {
            var account = position.getAccount();
            var type = account.getType();
            if (account.getOwnership() != deceased || !type.requiresIndividualOwnership()) return true;
            if (rothRestrictedSeparately && type == AccountType.ROTH_IRA) return true;
            return ordinaryEnabled && membership != null
                    && membership.permitsOrdinaryDebit(AccountReference.capture(account), firstPossibleDate);
        }).toList();
    }

    IncomeSourceAttribution attributeDiscretionarySource(int year, IncomeSourceAttribution source,
            SpousalIraRmdMembership membership) {
        var account = source.account().orElse(null);
        if (account == null || account.owner() != deceased || !account.type().requiresIndividualOwnership()
                || source.kind() == IncomeSourceAttribution.Kind.RMD || source.grossAmount().signum() == 0) {
            return source;
        }
        if (!ordinaryEnabled || membership == null
                || source.kind() != IncomeSourceAttribution.Kind.ORDINARY_RETIREMENT_WITHDRAWAL) {
            throw refusal(year, UNSUPPORTED_POLICY_OR_ACCOUNT,
                    "The selected retirement position lacks effective ordinary successor withdrawal authorization.");
        }
        return membership.attributeOrdinaryDebit(source, LocalDate.of(year, 1, 1));
    }

    private static SpousalIraRmdUnavailable refusal(int year, SpousalIraRmdUnavailable.Reason reason, String detail) {
        return new SpousalIraRmdUnavailable(year, reason, detail);
    }

    private int startingAge(LocalDate birthDate) {
        try {
            return rules.getRmdStartingAge(birthDate);
        } catch (IllegalArgumentException unsupported) {
            throw refusal(death.getYear(), UNRESOLVED_MANDATORY_DISTRIBUTION,
                    "No applicable first distribution year was established.");
        }
    }
}
