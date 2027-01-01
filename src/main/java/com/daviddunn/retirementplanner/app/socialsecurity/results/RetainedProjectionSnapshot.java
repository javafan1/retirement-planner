package com.daviddunn.retirementplanner.app.socialsecurity.results;

import com.daviddunn.retirementplanner.app.socialsecurity.IntegratedSocialSecurityStrategyResult;
import com.daviddunn.retirementplanner.domain.financial.*;
import com.daviddunn.retirementplanner.domain.income.*;
import com.daviddunn.retirementplanner.domain.medicare.MedicarePremiumCalculation;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.*;
import com.daviddunn.retirementplanner.domain.projection.summary.ProjectionMetrics;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.domain.rmd.BeneficiaryIraRmd;
import com.daviddunn.retirementplanner.domain.rmd.Beneficiary401kRmd;
import com.daviddunn.retirementplanner.domain.retirementownership.RetirementOwnershipDisposition;
import com.daviddunn.retirementplanner.domain.retirementownership.Spousal401kRollover;
import com.daviddunn.retirementplanner.domain.rules.*;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.tax.FederalTaxCalculation;
import com.daviddunn.retirementplanner.domain.tax.BasicEstimatedStateTaxSettlement;
import com.daviddunn.retirementplanner.domain.tax.state.*;
import com.daviddunn.retirementplanner.domain.tax.state.michigan.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.*;

/** Lossless retained-result graph used by projection history and detailed analysis payloads. */
@com.fasterxml.jackson.databind.annotation.JsonDeserialize(using = RetainedProjectionSnapshot.Reader.class)
public record RetainedProjectionSnapshot(int schemaVersion, List<AccountData> accounts, List<Annual> years,
        ProjectionMetrics metrics, WeightedSnapshots.Strategy strategy, Boolean advancedSocialSecurityPathUsed,
        List<String> warnings,
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        Arkansas arkansas,
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        List<Rollover> spousal401kRollovers,
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        List<BeneficiaryIraRmd> beneficiaryIraObligations,
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        List<EmployerBeneficiaryObligation> beneficiary401kObligations,
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        RothSuccession rothSuccession) {
    public static final int SCHEMA = 1;
    public static final int AVAILABILITY_SCHEMA = 2;
    public static final int ARKANSAS_SCHEMA = 3;
    public static final int SPOUSAL_IRA_RMD_SCHEMA = 4;
    public static final int SPOUSAL_401K_ROLLOVER_SCHEMA = 5;
    public static final int SPOUSAL_BENEFICIARY_IRA_SCHEMA = 6;
    public static final int SPOUSAL_BENEFICIARY_401K_SCHEMA = 7;
    public static final int SPOUSAL_SUCCESSOR_ORDINARY_SCHEMA = 8;
    public static final int SPOUSAL_DEATH_YEAR_IRA_SCHEMA = 9;
    public static final int SPOUSAL_POST_RBD_401K_SCHEMA = 10;
    public static final int SPOUSAL_POST_RBD_401K_OWNER_SCHEMA = 11;
    public static final int SPOUSAL_ORIGINAL_ROLLOVER_IRA_SCHEMA = 12;
    public static final int SPOUSAL_COMBINED_IRA_401K_SCHEMA = 13;
    public static final int ROTH_SUCCESSION_SCHEMA = 14;
    public static final int FEDERAL_TRADITIONAL_IRA_SCHEMA = 15;
    public static final int FEDERAL_ONLY_SCHEMA = 16;
    public static final int FEDERAL_ONLY_EMPLOYER_SCHEMA = 17;
    public static final int FEDERAL_ONLY_403B_SCHEMA = 18;
    public static final int FEDERAL_ONLY_ROTH_EMPLOYER_SCHEMA = 19;
    public static final int FEDERAL_ONLY_EXPANDED_EMPLOYER_SCHEMA = 20;
    public static final int BASIC_ESTIMATED_SCHEMA = 21;
    public static final int DETAILED_RETIREMENT_SCHEMA = 22;

    private static boolean isContractSuccessor(RetirementOwnershipDisposition.Treatment treatment) {
        return treatment == RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_403B_DIRECT_ROLLOVER_V1
                || treatment == RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_BENEFICIARY_403B_SINGLE_LIFE_V1
                || treatment == RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_DEATH_YEAR_403B_V1;
    }

    private static boolean isGovernmental457bSuccessor(RetirementOwnershipDisposition.Treatment treatment) {
        return treatment == RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_DEATH_YEAR_457B_V1
                || treatment == RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_BENEFICIARY_457B_SINGLE_LIFE_V1
                || treatment == RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_457B_DIRECT_ROLLOVER_V1;
    }

    public static boolean isFederalOnlySchema(int schema) {
        return schema == FEDERAL_ONLY_SCHEMA || schema == FEDERAL_ONLY_EMPLOYER_SCHEMA
                || schema == FEDERAL_ONLY_403B_SCHEMA || schema == FEDERAL_ONLY_ROTH_EMPLOYER_SCHEMA
                || schema == FEDERAL_ONLY_EXPANDED_EMPLOYER_SCHEMA;
    }

    public RetainedProjectionSnapshot(int schemaVersion, List<AccountData> accounts, List<Annual> years,
            ProjectionMetrics metrics, WeightedSnapshots.Strategy strategy, Boolean advancedSocialSecurityPathUsed,
            List<String> warnings, Arkansas arkansas, List<Rollover> rollovers, List<BeneficiaryIraRmd> iraObligations,
            List<EmployerBeneficiaryObligation> employerObligations) {
        this(schemaVersion, accounts, years, metrics, strategy, advancedSocialSecurityPathUsed, warnings, arkansas,
                rollovers, iraObligations, employerObligations, null);
    }

    public record RothSuccession(String policy, String traditionalPolicy, List<RothOwnAccount> ownAccounts,
            List<RothTransfer> transfers) {
        public RothSuccession {
            ownAccounts = List.copyOf(ownAccounts);
            transfers = List.copyOf(transfers);
            if ((!RothSuccessionExecutionEvidence.POLICY.equals(policy)
                    && !RothSuccessionExecutionEvidence.FEDERAL_IRA_POLICY.equals(policy)
                    && !RothSuccessionExecutionEvidence.EMPLOYER_SUCCESSION.equals(policy)
                    && !ProjectionEngine.FEDERAL_ONLY_ROTH_EMPLOYER_POLICY.equals(policy)) || traditionalPolicy == null
                    || ownAccounts.isEmpty() && transfers.isEmpty()) {
                throw new IllegalArgumentException("Missing applied Roth succession evidence.");
            }
        }
    }

    public record RothOwnAccount(Reference source, AccountOwnership originalOwner, AccountOwnership survivor,
            int modeledDeathYear, LocalDate effectiveDate, BigDecimal openingPrincipal) {}

    public record RothTransfer(Reference source, Reference destination, LocalDate effectiveDate,
            BigDecimal amount, BigDecimal sourceOpeningPrincipal, BigDecimal sourceClosingPrincipal,
            BigDecimal destinationOpeningPrincipal, BigDecimal destinationAfterCredit,
            SpousalRothRolloverAuthorization authorization) {}

    public RetainedProjectionSnapshot(int schemaVersion, List<AccountData> accounts, List<Annual> years,
            ProjectionMetrics metrics, WeightedSnapshots.Strategy strategy, Boolean advancedSocialSecurityPathUsed,
            List<String> warnings) {
        this(schemaVersion, accounts, years, metrics, strategy, advancedSocialSecurityPathUsed, warnings, null);
    }

    public RetainedProjectionSnapshot(int schemaVersion, List<AccountData> accounts, List<Annual> years,
            ProjectionMetrics metrics, WeightedSnapshots.Strategy strategy, Boolean advancedSocialSecurityPathUsed,
            List<String> warnings, Arkansas arkansas) {
        this(schemaVersion, accounts, years, metrics, strategy, advancedSocialSecurityPathUsed, warnings, arkansas, null);
    }

    public RetainedProjectionSnapshot(int schemaVersion, List<AccountData> accounts, List<Annual> years,
            ProjectionMetrics metrics, WeightedSnapshots.Strategy strategy, Boolean advancedSocialSecurityPathUsed,
            List<String> warnings, Arkansas arkansas, List<Rollover> spousal401kRollovers) {
        this(schemaVersion, accounts, years, metrics, strategy, advancedSocialSecurityPathUsed, warnings, arkansas,
                spousal401kRollovers, null);
    }

    public RetainedProjectionSnapshot(int schemaVersion, List<AccountData> accounts, List<Annual> years,
            ProjectionMetrics metrics, WeightedSnapshots.Strategy strategy, Boolean advancedSocialSecurityPathUsed,
            List<String> warnings, Arkansas arkansas, List<Rollover> rollovers, List<BeneficiaryIraRmd> iraObligations) {
        this(schemaVersion, accounts, years, metrics, strategy, advancedSocialSecurityPathUsed, warnings, arkansas,
                rollovers, iraObligations, null);
    }

    public RetainedProjectionSnapshot {
        boolean roth = schemaVersion == ROTH_SUCCESSION_SCHEMA;
        boolean federalOnly = isFederalOnlySchema(schemaVersion);
        boolean basicEstimated = schemaVersion == BASIC_ESTIMATED_SCHEMA;
        if (years.stream().anyMatch(year -> (year.basicEstimate() != null) != basicEstimated)
                || basicEstimated && (years.isEmpty() || strategy != null || metrics != null
                        || advancedSocialSecurityPathUsed != null || arkansas != null)) {
            throw new IllegalArgumentException("Basic estimated history requires its dedicated deterministic schema.");
        }
        if (basicEstimated) {
            var first = years.getFirst().basicEstimate();
            int expectedYear = first.context().projectionStartYear();
            for (var year : years) {
                var row = year.basicEstimate();
                if (year.year() != expectedYear++ || !row.estimate().assumptions().equals(first.estimate().assumptions())
                        || row.context().projectionStartYear() != first.context().projectionStartYear()
                        || !row.context().generalInflation().equals(first.context().generalInflation())) {
                    throw new IllegalArgumentException("Basic estimated history requires one frozen run context.");
                }
            }
        }
        boolean detailed = schemaVersion == DETAILED_RETIREMENT_SCHEMA;
        boolean ordinarySep = (schemaVersion == SCHEMA || schemaVersion == AVAILABILITY_SCHEMA)
                && accounts.size() == 1 && accounts.getFirst().type() == AccountType.SEP_IRA
                && accounts.getFirst().owner() == AccountOwnership.PRIMARY && accounts.getFirst().openingRmd() == null;
        boolean detailedIra = detailed && rothSuccession != null
                && RothSuccessionExecutionEvidence.FEDERAL_IRA_POLICY.equals(rothSuccession.policy());
        boolean detailedEmployer = detailed && rothSuccession != null
                && RothSuccessionExecutionEvidence.EMPLOYER_SUCCESSION.equals(rothSuccession.policy());
        if (detailed || ordinarySep) {
            requireDetailedSettlement(years, detailedIra);
            if (detailed && ((!detailedIra && !detailedEmployer)
                    || !FederalRetirementIntegration.POLICY.equals(rothSuccession.traditionalPolicy()))) {
                throw new IllegalArgumentException("Missing independent Detailed succession policy.");
            }
            if (detailedEmployer && (rothSuccession.transfers().isEmpty() || beneficiary401kObligations == null)) {
                throw new IllegalArgumentException("Expanded succession requires employer minimum and transfer evidence.");
            }
            if (detailedIra) requireOriginalRothOwnership(accounts, years, rothSuccession);
            if (ordinarySep && (strategy != null || metrics != null || advancedSocialSecurityPathUsed != null
                    || !warnings.isEmpty())) {
                throw new IllegalArgumentException("Ordinary detailed SEP requires deterministic history.");
            }
        }
        if (!federalOnly && !basicEstimated && !detailed && !ordinarySep
                && accounts.stream().anyMatch(account -> account.type().isSepOrSimpleIra())) {
            throw new IllegalArgumentException("SEP and SIMPLE IRA history requires a federal-only profile.");
        }
        boolean federalRothEmployer = schemaVersion == FEDERAL_ONLY_ROTH_EMPLOYER_SCHEMA;
        boolean expanded = schemaVersion == FEDERAL_ONLY_EXPANDED_EMPLOYER_SCHEMA;
        boolean estimatedSuccession = basicEstimated && (rothSuccession != null || spousal401kRollovers != null
                || beneficiaryIraObligations != null || years.stream().flatMap(year -> year.sources().stream())
                        .anyMatch(row -> row.successorRmdTreatment() != null || row.successorOrdinaryTreatment() != null));
        boolean governmental = expanded || estimatedSuccession || detailedEmployer;
        if (!basicEstimated && !detailed
                && expanded != accounts.stream().anyMatch(account -> account.type().requiresExpandedEmployerFederalProfile())) {
            throw new IllegalArgumentException("Expanded employer account types require their federal-only schema.");
        }
        boolean contracts = schemaVersion == FEDERAL_ONLY_403B_SCHEMA || federalRothEmployer || governmental;
        boolean federalEmployer = schemaVersion == FEDERAL_ONLY_EMPLOYER_SCHEMA || contracts;
        boolean federalIra = schemaVersion == FEDERAL_TRADITIONAL_IRA_SCHEMA;
        if (federalOnly && (arkansas != null || years.stream().anyMatch(year -> year.state() != null
                || year.stateTax().signum() != 0 || year.medicare() == null))) {
            throw new IllegalArgumentException("Federal-only history requires complete years without state tax.");
        }
        if ((federalIra || schemaVersion == FEDERAL_ONLY_SCHEMA) && (spousal401kRollovers != null || beneficiary401kObligations != null
                || metrics != null || strategy != null || advancedSocialSecurityPathUsed != null)) {
            throw new IllegalArgumentException("Federal Traditional IRA history cannot contain employer or analyzer evidence.");
        }
        if (roth && rothSuccession == null || !roth && !federalOnly && !basicEstimated && !detailed && rothSuccession != null
                || rothSuccession != null && !detailed && !(federalOnly || basicEstimated
                        ? RothSuccessionExecutionEvidence.FEDERAL_IRA_POLICY.equals(rothSuccession.policy())
                                && rothSuccession.transfers().isEmpty()
                                || (federalRothEmployer || governmental)
                                    && ProjectionEngine.FEDERAL_ONLY_ROTH_EMPLOYER_POLICY.equals(rothSuccession.policy())
                                    && !rothSuccession.transfers().isEmpty()
                        : RothSuccessionExecutionEvidence.POLICY.equals(rothSuccession.policy()))) {
            throw new IllegalArgumentException("Roth succession evidence requires its applied retained schema and profile.");
        }
        boolean combined = schemaVersion == SPOUSAL_COMBINED_IRA_401K_SCHEMA || roth || federalEmployer;
        boolean deathYear = detailedIra || schemaVersion == FEDERAL_ONLY_SCHEMA || federalIra || schemaVersion == SPOUSAL_DEATH_YEAR_IRA_SCHEMA
                || schemaVersion == SPOUSAL_ORIGINAL_ROLLOVER_IRA_SCHEMA;
        boolean postRbd401k = schemaVersion == SPOUSAL_POST_RBD_401K_SCHEMA;
        boolean postRbdOwner = schemaVersion == SPOUSAL_POST_RBD_401K_OWNER_SCHEMA;
        boolean ordinary = schemaVersion == SPOUSAL_SUCCESSOR_ORDINARY_SCHEMA || deathYear || postRbd401k || postRbdOwner || combined;
        if (postRbd401k && (spousal401kRollovers != null || beneficiary401kObligations == null
                || beneficiary401kObligations.isEmpty() || beneficiaryIraObligations == null
                || !beneficiaryIraObligations.isEmpty())) {
            throw new IllegalArgumentException("Post-RBD employer history requires only per-plan beneficiary obligations.");
        }
        if (postRbdOwner && (spousal401kRollovers == null || beneficiary401kObligations == null
                || beneficiaryIraObligations == null || !beneficiaryIraObligations.isEmpty())) {
            throw new IllegalArgumentException("Post-RBD owner history requires the distributing plan obligations and rollover evidence.");
        }
        boolean employerBeneficiary = schemaVersion == SPOUSAL_BENEFICIARY_401K_SCHEMA
                || ordinary && beneficiary401kObligations != null;
        boolean beneficiary = schemaVersion == SPOUSAL_BENEFICIARY_IRA_SCHEMA || employerBeneficiary
                || ordinary && beneficiaryIraObligations != null;
        boolean rolloverPolicy = schemaVersion == SPOUSAL_401K_ROLLOVER_SCHEMA || ordinary && spousal401kRollovers != null;
        boolean applied = schemaVersion == SPOUSAL_IRA_RMD_SCHEMA || rolloverPolicy || beneficiary || ordinary;
        if (schemaVersion != SCHEMA && schemaVersion != AVAILABILITY_SCHEMA && schemaVersion != ARKANSAS_SCHEMA
                && !applied && !basicEstimated)
            throw new IllegalArgumentException("Unsupported retained-projection schema.");
        if (deathYear && (spousal401kRollovers != null || beneficiary401kObligations != null)) {
            throw new IllegalArgumentException("The death-year policy only accepts traditional IRA evidence.");
        }
        accounts = List.copyOf(accounts); years = List.copyOf(years); warnings = List.copyOf(warnings);
        if (rolloverPolicy != (spousal401kRollovers != null) || rolloverPolicy && beneficiary && !postRbdOwner && !combined) {
            throw new IllegalArgumentException("Rollover evidence requires its applied projection policy.");
        }
        if (beneficiary != (beneficiaryIraObligations != null)) {
            throw new IllegalArgumentException("Beneficiary obligations require their applied projection policy.");
        }
        if (beneficiary) {
            beneficiaryIraObligations = List.copyOf(beneficiaryIraObligations);
            var annual = new HashSet<Integer>();
            if ((!employerBeneficiary && beneficiaryIraObligations.isEmpty())
                    || beneficiaryIraObligations.stream().anyMatch(obligation -> !annual.add(obligation.year()))) {
                throw new IllegalArgumentException("A beneficiary IRA must identify one obligation per applicable year.");
            }
        }
        if (employerBeneficiary != (beneficiary401kObligations != null)) {
            throw new IllegalArgumentException("Employer beneficiary obligations require their applied projection policy.");
        }
        if (employerBeneficiary) {
            beneficiary401kObligations = List.copyOf(beneficiary401kObligations);
            var occurrences = new HashMap<Integer, Set<Integer>>();
            if (beneficiary401kObligations.isEmpty()) {
                throw new IllegalArgumentException("Employer beneficiary history requires original plan obligations.");
            }
            for (var event : beneficiary401kObligations) {
                var original = at(accounts, event.source().account());
                if (!occurrences.computeIfAbsent(event.year(), ignored -> new HashSet<>()).add(event.source().account())
                        || (original.type() != AccountType.TRADITIONAL_401K
                            && !(contracts && original.type() == AccountType.TRADITIONAL_403B)
                            && !(governmental && original.type() == AccountType.TRADITIONAL_GOVERNMENTAL_457B)) || original.owner() == event.beneficiary()
                        || original.owner() == AccountOwnership.JOINT
                        || !original.participant().equals(event.source().participant())) {
                    throw new IllegalArgumentException("A beneficiary obligation must bind one original 401(k) per year.");
                }
            }
        }
        if (spousal401kRollovers != null) {
            spousal401kRollovers = List.copyOf(spousal401kRollovers);
            var seen = new HashSet<Integer>();
            for (var event : spousal401kRollovers) {
                var original = at(accounts, event.source().account());
                if (!seen.add(event.source().account()) || (original.type() != AccountType.TRADITIONAL_401K
                            && !(contracts && original.type() == AccountType.TRADITIONAL_403B)
                            && !(governmental && original.type() == AccountType.TRADITIONAL_GOVERNMENTAL_457B))
                        || original.owner() == event.survivor() || original.owner() == AccountOwnership.JOINT
                        || !original.participant().equals(event.source().participant())) {
                    throw new IllegalArgumentException("Rollover evidence must identify one original employer-plan position.");
                }
            }
        }
        for (var year : years) {
            var succession = new HashMap<Integer, TaxableAccountSuccession>();
            for (var balance : year.balances()) {
                var authority = balance.taxableSuccession();
                if (authority == null) continue;
                var original = at(accounts, balance.account());
                if (authority.deathYear() > year.year() || !authority.appliesTo(original.type(), original.owner())
                        || succession.put(balance.account(), authority) != null) {
                    throw new IllegalArgumentException("Retained taxable survivor authority conflicts with its occurrence or year.");
                }
            }
            for (var row : year.sources()) {
                if (detailedIra && row.successorOrdinaryTreatment() != null) {
                    var treatment = row.successorOrdinaryTreatment();
                    var source = at(accounts, row.account().account());
                    boolean valid = switch (treatment) {
                        case MODELED_SPOUSAL_ROTH_IRA_OWNER_V1 -> source.type() == AccountType.ROTH_IRA;
                        case MODELED_SPOUSE_AS_OWNER_NEXT_YEAR_V1 -> !beneficiary && source.type() == AccountType.TRADITIONAL_IRA;
                        case MODELED_SPOUSAL_BENEFICIARY_IRA_SINGLE_LIFE_V1 -> beneficiary && source.type() == AccountType.TRADITIONAL_IRA;
                        default -> false;
                    };
                    var event = rothSuccession.ownAccounts().getFirst();
                    if (!valid || source.owner() != event.originalOwner() || row.owner() != event.survivor()
                            || year.year() <= event.modeledDeathYear() || row.taxYear() != year.year()) {
                        throw new IllegalArgumentException("Invalid original IRA successor withdrawal.");
                    }
                }
                if (row.kind() == IncomeSourceAttribution.Kind.ORDINARY_WITHDRAWAL && row.account() != null) {
                    var authority = succession.get(row.account().account());
                    var original = at(accounts, row.account().account());
                    if (row.owner() != (authority == null ? original.owner() : authority.survivor())
                            || authority != null && !Objects.equals(row.taxYear(), year.year())) {
                        throw new IllegalArgumentException("Retained withdrawal owner conflicts with its account authority.");
                    }
                }
                if ((isGovernmental457bSuccessor(row.successorRmdTreatment())
                        || isGovernmental457bSuccessor(row.successorOrdinaryTreatment()))
                        && (!governmental || row.account() == null
                            || at(accounts, row.account().account()).type() != AccountType.TRADITIONAL_GOVERNMENTAL_457B)) {
                    throw new IllegalArgumentException("Governmental 457(b) succession requires its original plan and schema.");
                }
                if (!contracts && (isContractSuccessor(row.successorRmdTreatment())
                        || isContractSuccessor(row.successorOrdinaryTreatment()))) {
                    throw new IllegalArgumentException("403(b) succession requires its federal-only schema.");
                }
                if (row.successorOrdinaryTreatment() == RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_ROTH_IRA_OWNER_V1
                        && !roth && !((federalOnly || basicEstimated || detailed) && rothSuccession != null)) {
                    throw new IllegalArgumentException("Roth ownership receipts require applied Roth succession.");
                }
                if (row.successorOrdinaryTreatment() != null && !ordinary) {
                    throw new IllegalArgumentException("Ordinary successor distributions require their applied projection policy.");
                }
                if (row.successorRmdTreatment() != null && !applied) {
                    throw new IllegalArgumentException("Successor RMD rows require an applied projection policy.");
                }
                if (row.successorRmdTreatment() == RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_401K_DIRECT_ROLLOVER_V1
                        && !rolloverPolicy) {
                    throw new IllegalArgumentException("An employer rollover RMD requires its applied projection policy.");
                }
                if (row.successorRmdTreatment()
                        == RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_DEATH_YEAR_IRA_V1) {
                    if (!deathYear && !combined) throw new IllegalArgumentException("The death-year receipt requires its applied policy.");
                    continue;
                }
                if (row.successorRmdTreatment()
                        == RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_DEATH_YEAR_401K_V1) {
                    if (!postRbd401k && !postRbdOwner && !combined) throw new IllegalArgumentException("The employer death-year receipt requires its applied policy.");
                    continue;
                }
                if (combined) continue; // Independent replay checks the receipt against its exact group and election.
                if (postRbdOwner && row.successorRmdTreatment()
                        == RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_401K_DIRECT_ROLLOVER_V1) continue;
                boolean employerReceipt = row.successorRmdTreatment()
                        == RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_BENEFICIARY_401K_SINGLE_LIFE_V1;
                if ((employerReceipt && !employerBeneficiary)
                        || (row.successorRmdTreatment() != null && beneficiary != (employerReceipt
                        || row.successorRmdTreatment() == RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_BENEFICIARY_IRA_SINGLE_LIFE_V1))) {
                    throw new IllegalArgumentException("The successor RMD must match its owner or beneficiary projection policy.");
                }
            }
        }
        if (applied
                && (strategy != null || metrics != null || advancedSocialSecurityPathUsed != null || !warnings.isEmpty()
                    || years.isEmpty() || years.stream().anyMatch(year -> (!federalOnly && !basicEstimated && year.state() == null) || year.medicare() == null))) {
            throw new IllegalArgumentException("Applied spousal IRA RMD history requires a complete deterministic projection.");
        }
        boolean explicitAvailability = accounts.stream().anyMatch(a -> a.rothConversionAvailability() != null);
        if (schemaVersion != ARKANSAS_SCHEMA && !applied && !basicEstimated
                && (schemaVersion == AVAILABILITY_SCHEMA) != explicitAvailability)
            throw new IllegalArgumentException("Retained account availability/schema mismatch.");
        if ((schemaVersion == ARKANSAS_SCHEMA) != (arkansas != null)
                || (arkansas != null && (years.isEmpty() || arkansas.years().size() != years.size()
                        || years.stream().anyMatch(year -> year.state() != null || year.medicare() == null)))) {
            throw new IllegalArgumentException("Incomplete or conflicting Arkansas retained projection.");
        }
        if (arkansas != null) {
            boolean lifePrincipal = arkansas.hasLifePrincipalPolicy();
            if (lifePrincipal && strategy != null || years.stream().flatMap(year -> year.sources().stream())
                    .anyMatch(source -> source.conditionalBenefit() != null && lifePrincipal
                            != (source.conditionalBenefit().taxCharacter() == com.daviddunn.retirementplanner.domain.benefit
                                    .ConditionalBenefitDefinition.TaxCharacter.QUALIFIED_LIFE_INSURANCE_DEATH_PRINCIPAL_EXCLUDED))) {
                throw new IllegalArgumentException("Arkansas life insurance receipts require their deterministic policy.");
            }
            for (int i = 1; i < years.size(); i++) {
                var prior = years.get(i - 1);
                var next = years.get(i);
                if (next.year() != prior.year() + 1 || next.index() != prior.index() + 1
                        || next.beginning().compareTo(prior.ending()) != 0
                        || next.retainedBeginning().compareTo(prior.retainedEnding()) != 0) {
                    throw new IllegalArgumentException("Arkansas retained opening assets do not identify the preceding closing balances.");
                }
            }
        }
        if ((strategy == null) != (advancedSocialSecurityPathUsed == null))
            throw new IllegalArgumentException("Incomplete retained strategy context.");
        if (strategy != null && metrics == null) throw new IllegalArgumentException("Retained strategy metrics are required.");
        if (strategy != null) strategy.restore();
    }
    public static RetainedProjectionSnapshot captureBasicEstimated(Projection projection) {
        return capture(projection, null, null, null, List.of(), BASIC_ESTIMATED_SCHEMA);
    }

    public static RetainedProjectionSnapshot captureIndependentEstimated(ProjectionExecutionResult.Completed result) {
        return capture(result.projection(), null, null, null, List.of(), BASIC_ESTIMATED_SCHEMA, result.rothSuccession());
    }

    public void requireBasicEstimatedAccounts(List<Account> frozenPositions) {
        if (schemaVersion != BASIC_ESTIMATED_SCHEMA
                || !accounts.equals(frozenPositions.stream().map(AccountData::capture).toList())) {
            throw new IllegalArgumentException("Basic estimated history conflicts with the frozen account occurrences.");
        }
    }

    public static RetainedProjectionSnapshot capture(Projection projection) {
        return capture(projection, null, null, null, List.of(), 0);
    }
    // The admitted household has one original Roth IRA per spouse. Ownership changes in place,
    // even when no subsequent withdrawal appears. Frozen V4 replay binds the death and election.
    private static void requireOriginalRothOwnership(List<AccountData> accounts, List<Annual> years,
            RothSuccession evidence) {
        if (!evidence.transfers().isEmpty() || evidence.ownAccounts().size() != 1) {
            throw new IllegalArgumentException("Expected one original Roth IRA ownership event without a transfer.");
        }
        var event = evidence.ownAccounts().getFirst();
        var source = at(accounts, event.source().account());
        var owners = EnumSet.noneOf(AccountOwnership.class);
        var traditional = EnumSet.noneOf(AccountOwnership.class);
        var joint = EnumSet.noneOf(AccountType.class);
        for (var account : accounts) {
            if (account.openingRmd() != null || !account.type().allowsOwnership(account.owner())
                    || !switch (account.type()) {
                        case ROTH_IRA -> owners.add(account.owner());
                        case TRADITIONAL_IRA -> traditional.add(account.owner());
                        case CHECKING, BROKERAGE -> account.owner() == AccountOwnership.JOINT && joint.add(account.type());
                        default -> false;
                    }) {
                throw new IllegalArgumentException("Unexpected original IRA succession account.");
            }
        }
        int deathIndex = event.modeledDeathYear() - years.getFirst().year();
        if (owners.size() != 2 || traditional.size() != 2 || joint.size() == 1 || source.type() != AccountType.ROTH_IRA
                || source.currentBalance().signum() <= 0 || source.owner() != event.originalOwner()
                || !owners.contains(event.survivor()) || source.owner() == event.survivor()
                || !source.participant().equals(event.source().participant())
                || deathIndex < 0 || deathIndex >= years.size() - 1
                || !LocalDate.of(years.get(deathIndex + 1).year(), 1, 1).equals(event.effectiveDate())) {
            throw new IllegalArgumentException("Invalid original Roth IRA identity or succession chronology.");
        }
        var prior = at(years.get(deathIndex).balances(), event.source().account());
        if (prior.account() != event.source().account() || prior.endingBalance().compareTo(event.openingPrincipal()) != 0) {
            throw new IllegalArgumentException("Original Roth IRA principal must equal its projected death-year closing balance.");
        }
    }

    /** This representation is publishable only through the validated complete snapshot. */
    private static void requireDetailedSettlement(List<Annual> years, boolean scheduledIra) {
        if (years.isEmpty() || years.getFirst().state() == null) {
            throw new IllegalArgumentException("Missing detailed retirement settlement.");
        }
        var first = years.getFirst().state();
        boolean modeled = years.getFirst().sources().stream().anyMatch(row -> row.niit() != null);
        int next = years.getFirst().year();
        for (var year : years) {
            var state = year.state();
            if (year.year() != next++ || year.medicare() == null || state == null
                    || state.jurisdiction() != first.jurisdiction() || state.method() != first.method()
                    || state.status() != StateTaxCalculationStatus.CALCULATED || !state.unavailableReasons().isEmpty()
                    || state.incomeTax() == null || state.incomeTax().compareTo(year.stateTax()) != 0
                    || !scheduledIra && (year.roth().signum() != 0 || year.requestedRoth().signum() != 0)
                    || year.sources().stream().anyMatch(row -> row.calculationMode() != null)
                    || year.sources().stream().filter(row -> row.niit() != null).count() != (modeled ? 1 : 0)) {
                throw new IllegalArgumentException("Invalid independent detailed retirement settlement.");
            }
        }
    }

    public static RetainedProjectionSnapshot captureDetailedRetirement(ProjectionExecutionResult.Completed result) {
        return capture(result.projection(), null, null, null, List.of(), DETAILED_RETIREMENT_SCHEMA, result.rothSuccession());
    }

    public static RetainedProjectionSnapshot captureSpousalIraRmd(Projection projection) {
        return capture(projection, null, null, null, List.of(), SPOUSAL_IRA_RMD_SCHEMA);
    }
    public static RetainedProjectionSnapshot captureSpousal401kRollover(Projection projection) {
        return capture(projection, null, null, null, List.of(), SPOUSAL_401K_ROLLOVER_SCHEMA);
    }
    public static RetainedProjectionSnapshot captureSpousalBeneficiaryIraRmd(Projection projection) {
        return capture(projection, null, null, null, List.of(), SPOUSAL_BENEFICIARY_IRA_SCHEMA);
    }
    public static RetainedProjectionSnapshot captureSpousalBeneficiary401kRmd(Projection projection) {
        return capture(projection, null, null, null, List.of(), SPOUSAL_BENEFICIARY_401K_SCHEMA);
    }
    /** Controlled history capture requires annual results produced by the gated Arkansas engine. */
    public static RetainedProjectionSnapshot captureSpousalSuccessorOrdinary(Projection projection) {
        return capture(projection, null, null, null, List.of(), SPOUSAL_SUCCESSOR_ORDINARY_SCHEMA);
    }

    public static RetainedProjectionSnapshot captureCombinedSpousalFamilies(Projection projection) {
        return capture(projection, null, null, null, List.of(), SPOUSAL_COMBINED_IRA_401K_SCHEMA);
    }

    public static RetainedProjectionSnapshot captureOriginalRolloverIraFamily(Projection projection) {
        return capture(projection, null, null, null, List.of(), SPOUSAL_ORIGINAL_ROLLOVER_IRA_SCHEMA);
    }

    public static RetainedProjectionSnapshot captureSpousalIraDeathYear(Projection projection) {
        return capture(projection, null, null, null, List.of(), SPOUSAL_DEATH_YEAR_IRA_SCHEMA);
    }

    public static RetainedProjectionSnapshot captureFederalOnly(ProjectionExecutionResult.Completed result) {
        if (result.federalOnly() == null) throw new IllegalArgumentException("Missing applied federal-only policy.");
        int schema = ProjectionEngine.FEDERAL_ONLY_ROTH_EMPLOYER_POLICY.equals(result.federalOnly().executionPolicy())
                ? FEDERAL_ONLY_ROTH_EMPLOYER_SCHEMA
                : ProjectionEngine.FEDERAL_ONLY_EXPANDED_EMPLOYER_POLICY.equals(result.federalOnly().executionPolicy())
                ? FEDERAL_ONLY_EXPANDED_EMPLOYER_SCHEMA
                : ProjectionEngine.FEDERAL_ONLY_403B_POLICY.equals(result.federalOnly().executionPolicy())
                ? FEDERAL_ONLY_403B_SCHEMA
                : ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY.equals(result.federalOnly().executionPolicy())
                ? FEDERAL_ONLY_EMPLOYER_SCHEMA : FEDERAL_ONLY_SCHEMA;
        return capture(result.projection(), null, null, null, List.of(), schema, result.rothSuccession());
    }

    public static RetainedProjectionSnapshot captureFederalTraditionalIra(Projection projection) {
        return capture(projection, null, null, null, List.of(), FEDERAL_TRADITIONAL_IRA_SCHEMA);
    }

    public static RetainedProjectionSnapshot captureSpousalPostRbd401kOwner(Projection projection) {
        return capture(projection, null, null, null, List.of(), SPOUSAL_POST_RBD_401K_OWNER_SCHEMA);
    }

    public static RetainedProjectionSnapshot captureSpousalPostRbd401k(Projection projection) {
        return capture(projection, null, null, null, List.of(), SPOUSAL_POST_RBD_401K_SCHEMA);
    }

    public static RetainedProjectionSnapshot captureArkansas(Projection projection) {
        return capture(projection, null, null, null, List.of(), ARKANSAS_SCHEMA);
    }
    public static RetainedProjectionSnapshot capture(IntegratedSocialSecurityStrategyResult result) {
        return capture(result.projection(), result.metrics(), WeightedSnapshots.Strategy.from(result.evaluatedStrategy()),
                result.advancedSocialSecurityPathUsed(), result.warnings(), 0);
    }
    public static RetainedProjectionSnapshot captureArkansas(IntegratedSocialSecurityStrategyResult result) {
        return capture(result.projection(), result.metrics(), WeightedSnapshots.Strategy.from(result.evaluatedStrategy()),
                result.advancedSocialSecurityPathUsed(), result.warnings(), ARKANSAS_SCHEMA);
    }
    public static RetainedProjectionSnapshot captureRothSuccession(ProjectionExecutionResult.Completed result) {
        return capture(result.projection(), null, null, null, List.of(), ROTH_SUCCESSION_SCHEMA,
                Objects.requireNonNull(result.rothSuccession()));
    }

    private static RetainedProjectionSnapshot capture(Projection projection, ProjectionMetrics metrics,
            WeightedSnapshots.Strategy strategy, Boolean advanced, List<String> warnings, int scopedSchema) {
        return capture(projection, metrics, strategy, advanced, warnings, scopedSchema, null);
    }

    private static RetainedProjectionSnapshot capture(Projection projection, ProjectionMetrics metrics,
            WeightedSnapshots.Strategy strategy, Boolean advanced, List<String> warnings, int scopedSchema,
            RothSuccessionExecutionEvidence rothEvidence) {
        if (projection.getYears().stream().anyMatch(year ->
                year.stateLocalTaxesDisabled() != isFederalOnlySchema(scopedSchema))) {
            throw new IllegalArgumentException("Federal-only results require a dedicated replay contract before retention.");
        }
        boolean gatedArkansas = scopedSchema == ARKANSAS_SCHEMA;
        var arkansasYears = projection.getYears().stream().flatMap(year -> year.arkansasValidationTax().stream()).toList();
        if (!gatedArkansas && !arkansasYears.isEmpty()) {
            throw new IllegalArgumentException("Arkansas validation output cannot be accepted as production history.");
        }
        Arkansas arkansas = null;
        if (gatedArkansas) {
            if (arkansasYears.isEmpty() || arkansasYears.size() != projection.getYears().size()
                    || arkansasYears.stream().anyMatch(year -> !year.versions().equals(arkansasYears.getFirst().versions()))) {
                throw new IllegalArgumentException("A retained Arkansas run requires one consistent gated policy.");
            }
            arkansas = new Arkansas(1, StateTaxJurisdiction.AR, ProjectionEngine.ALGORITHM_VERSION,
                    arkansasYears.getFirst().versions(),
                    arkansasYears.stream().map(ArkansasYear::capture).toList());
        }
        var registry = new CaptureRegistry();
        for (var year : projection.getYears()) for (var balance : year.getEndingAccountSnapshots()) registry.add(balance.getAccount());
        int version = scopedSchema != 0 ? scopedSchema : registry.accounts.stream().anyMatch(a -> a.rothConversionAvailability() != null)
                ? AVAILABILITY_SCHEMA : SCHEMA;
        var rollovers = projection.getYears().stream().flatMap(year -> year.spousal401kRollovers().stream())
                .map(event -> new Rollover(registry.reference(event.source()), event.survivor(), event.effectiveDate(),
                        event.eligibleTransferredBalance())).toList();
        boolean ordinary = isFederalOnlySchema(version) || version == BASIC_ESTIMATED_SCHEMA
                || version == DETAILED_RETIREMENT_SCHEMA
                || version == FEDERAL_TRADITIONAL_IRA_SCHEMA
                || version == SPOUSAL_SUCCESSOR_ORDINARY_SCHEMA || version == SPOUSAL_DEATH_YEAR_IRA_SCHEMA
                || version == SPOUSAL_ORIGINAL_ROLLOVER_IRA_SCHEMA || version == SPOUSAL_COMBINED_IRA_401K_SCHEMA
                || version == SPOUSAL_POST_RBD_401K_SCHEMA || version == SPOUSAL_POST_RBD_401K_OWNER_SCHEMA
                || version == ROTH_SUCCESSION_SCHEMA;
        boolean rolloverPolicy = version == SPOUSAL_401K_ROLLOVER_SCHEMA || version == SPOUSAL_POST_RBD_401K_OWNER_SCHEMA
                || ordinary && !rollovers.isEmpty();
        if (!rolloverPolicy && !rollovers.isEmpty()) {
            throw new IllegalArgumentException("Employer rollover evidence requires its applied projection schema.");
        }
        var obligations = projection.getYears().stream().map(ProjectionYear::beneficiaryIraRmd).filter(Objects::nonNull).toList();
        var employerObligations = projection.getYears().stream().flatMap(year -> year.beneficiary401kRmds().stream())
                .map(event -> new EmployerBeneficiaryObligation(registry.reference(event.source()), event.year(),
                        event.firstDistributionYear(), event.beneficiary(), event.priorBalance(), event.divisor(),
                        event.requiredAmount())).toList();
        boolean employerBeneficiary = version == SPOUSAL_BENEFICIARY_401K_SCHEMA || ordinary && !employerObligations.isEmpty();
        boolean beneficiary = version == SPOUSAL_BENEFICIARY_IRA_SCHEMA || employerBeneficiary || ordinary && !obligations.isEmpty();
        if ((!beneficiary && !obligations.isEmpty()) || (!employerBeneficiary && !employerObligations.isEmpty())) {
            throw new IllegalArgumentException("Beneficiary obligation evidence requires its applied projection schema.");
        }
        var roth = rothEvidence == null ? null : new RothSuccession(rothEvidence.policy(),
                rothEvidence.traditionalPolicy(),
                rothEvidence.ownAccounts().stream().map(event -> new RothOwnAccount(
                        registry.reference(event.source()), event.source().owner(), event.survivor(),
                        event.effectiveDate().getYear() - 1, event.effectiveDate(), event.openingPrincipal())).toList(),
                rothEvidence.transfers().stream().map(event -> new RothTransfer(registry.reference(event.source()),
                        registry.reference(event.destination()), event.effectiveDate(), event.amount(), event.amount(), BigDecimal.ZERO,
                        event.destinationOpeningPrincipal(), event.destinationOpeningPrincipal().add(event.amount()),
                        event.authorization())).toList());
        return new RetainedProjectionSnapshot(version, registry.accounts,
                projection.getYears().stream().map(y -> Annual.capture(y, registry)).toList(), metrics, strategy, advanced, warnings, arkansas,
                rolloverPolicy ? rollovers : null,
                beneficiary ? obligations : null, employerBeneficiary ? employerObligations : null, roth);
    }
    /**
     * Rebinds validated traditional composition to its frozen occurrence order.
     * This invokes only the ownership policy and does not evaluate a projection year financially.
     */
    public java.util.function.IntFunction<List<RetirementOwnershipDisposition>> traditionalOwnershipForReporting(
            com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot verified) {
        boolean originalIras = schemaVersion == SPOUSAL_ORIGINAL_ROLLOVER_IRA_SCHEMA;
        boolean combined = schemaVersion == SPOUSAL_COMBINED_IRA_401K_SCHEMA;
        boolean ordinary = schemaVersion == SPOUSAL_SUCCESSOR_ORDINARY_SCHEMA;
        boolean federalIra = schemaVersion == FEDERAL_TRADITIONAL_IRA_SCHEMA;
        boolean rothTraditional = rothSuccession != null && !"NONE".equals(rothSuccession.traditionalPolicy());
        boolean federalOnly = isFederalOnlySchema(schemaVersion);
        boolean independentSuccession = verified.independentTaxPolicy() && verified.federalSuccessionApplied();
        if (verified.annual() != this || !(federalOnly || independentSuccession || federalIra || ordinary || originalIras || combined || rothTraditional)) {
            return year -> List.of();
        }
        var frozen = verified.restoreExecutionPlan();
        var positions = frozen.getAccountPortfolio().getAccounts();
        if (positions.size() != accounts.size() || years.getFirst().balances().size() != accounts.size()) {
            return year -> List.of();
        }
        for (int index = 0; index < positions.size(); index++) {
            if (years.getFirst().balances().get(index).account() != index
                    || !AccountData.capture(positions.get(index)).equals(accounts.get(index))) {
                return year -> List.of();
            }
        }
        var references = positions.stream().map(IncomeSourceAttribution.AccountReference::capture).toList();
        var events = new LinkedHashMap<IncomeSourceAttribution.AccountReference, Spousal401kRollover>();
        if (spousal401kRollovers != null) {
            for (var event : spousal401kRollovers) {
                var source = event.source().restore(positions);
                events.put(source, new Spousal401kRollover(source, event.survivor(), event.effectiveDate(),
                        event.eligibleTransferredBalance()));
            }
        }
        if ((independentSuccession || federalOnly) && verified.usesFrozenFederalOwnershipForReporting()) {
            var resolver = verified.frozenFederalOwnershipForReporting(frozen, Map.copyOf(events));
            return resolver == null ? year -> List.of() : year -> {
                var dispositions = resolver.apply(year).accounts();
                return references.stream().map(dispositions::get).toList();
            };
        }
        var engine = new ProjectionEngine();
        if (federalOnly && engine.federalOnlyRetirementDecision(frozen).status()
                == com.daviddunn.retirementplanner.domain.projection.FederalRetirementDecision.Status.NO_FEDERAL_SUCCESSION_REQUIRED) {
            return year -> List.of();
        }
        var resolver = federalOnly ? engine.federalOnlyOwnership(frozen, Map.copyOf(events))
                : federalIra ? engine.retainedFederalTraditionalIraOwnership(frozen) : rothTraditional
                ? engine.retainedRothTraditionalOwnership(frozen, rothSuccession.traditionalPolicy(), Map.copyOf(events))
                : ordinary ? engine.retainedOrdinarySpousalOwnership(frozen, Map.copyOf(events))
                : engine.retainedOriginalIraOwnership(frozen, combined, Map.copyOf(events));
        return year -> {
            var dispositions = resolver.apply(year).accounts();
            return references.stream().map(dispositions::get).toList();
        };
    }

    // Successor receipts need the frozen plan, including ownership before and after a rollover.
    private boolean requiresEstimatorReplay() {
        return schemaVersion == BASIC_ESTIMATED_SCHEMA && (rothSuccession != null || spousal401kRollovers != null
                || beneficiaryIraObligations != null || years.stream().flatMap(year -> year.sources().stream())
                        .anyMatch(row -> row.niit() != null || row.successorRmdTreatment() != null
                                || row.successorOrdinaryTreatment() != null || row.destination() != null && row.account() != null
                                    && at(accounts, row.account().account()).owner() != row.owner()));
    }

    public Projection restoreProjection() {
        if (requiresEstimatorReplay()) throw new IllegalArgumentException("Estimator succession or NIIT requires frozen economic replay.");
        var identities = accounts.stream().map(AccountData::restore).toList();
        if (schemaVersion == SPOUSAL_IRA_RMD_SCHEMA || schemaVersion == SPOUSAL_401K_ROLLOVER_SCHEMA
                || schemaVersion == SPOUSAL_BENEFICIARY_IRA_SCHEMA || schemaVersion == SPOUSAL_BENEFICIARY_401K_SCHEMA
                || schemaVersion == SPOUSAL_SUCCESSOR_ORDINARY_SCHEMA || schemaVersion == SPOUSAL_DEATH_YEAR_IRA_SCHEMA
                || schemaVersion == SPOUSAL_POST_RBD_401K_SCHEMA || schemaVersion == SPOUSAL_POST_RBD_401K_OWNER_SCHEMA
                || schemaVersion == SPOUSAL_ORIGINAL_ROLLOVER_IRA_SCHEMA || schemaVersion == SPOUSAL_COMBINED_IRA_401K_SCHEMA
                || schemaVersion == ROTH_SUCCESSION_SCHEMA || schemaVersion == FEDERAL_TRADITIONAL_IRA_SCHEMA
                || schemaVersion == DETAILED_RETIREMENT_SCHEMA || isFederalOnlySchema(schemaVersion)) {
            throw new IllegalArgumentException("Applied spousal IRA history requires its complete snapshot.");
        }
        return restoreProjection(identities, null, List.of());
    }

    public Projection restoreSpousalIraRmd(com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot verified) {
        if (!verified.spousalIraRmdApplied() || verified.annual() != this) {
            throw new IllegalArgumentException("Spousal IRA history differs from the validated snapshot.");
        }
        var frozen = verified.restoreExecutionPlan();
        var identities = frozen.getAccountPortfolio().getAccounts();
        var engine = new ProjectionEngine();
        if (schemaVersion == SPOUSAL_POST_RBD_401K_SCHEMA) {
            return restoreProjection(identities, engine.spousalPostRbd401kOwnership(frozen), List.of());
        }
        if (schemaVersion == SPOUSAL_DEATH_YEAR_IRA_SCHEMA) {
            return restoreProjection(identities, engine.spousalIraDeathYearOwnership(frozen), List.of());
        }
        if (beneficiary401kObligations != null && schemaVersion != SPOUSAL_POST_RBD_401K_OWNER_SCHEMA) {
            return restoreProjection(identities, engine.spousalBeneficiary401kOwnership(frozen), List.of());
        }
        if (beneficiaryIraObligations != null && schemaVersion != SPOUSAL_POST_RBD_401K_OWNER_SCHEMA) {
            return restoreProjection(identities, engine.spousalBeneficiaryIraOwnership(frozen), List.of());
        }
        if (spousal401kRollovers == null) return restoreProjection(identities, engine.spousalIraRmdOwnership(frozen), List.of());
        var events = new LinkedHashMap<IncomeSourceAttribution.AccountReference, Spousal401kRollover>();
        for (var row : spousal401kRollovers) {
            var event = new Spousal401kRollover(row.source().restore(identities), row.survivor(), row.effectiveDate(),
                    row.eligibleTransferredBalance());
            events.put(event.source(), event);
        }
        if (schemaVersion == SPOUSAL_POST_RBD_401K_OWNER_SCHEMA) {
            var ownership = engine.spousalPostRbd401kOwnerHistory(frozen, events);
            return restoreProjection(identities, ownership.owner(), List.copyOf(events.values()), ownership.beforeRollover());
        }
        return restoreProjection(identities, engine.spousal401kRolloverOwnership(frozen, events), List.copyOf(events.values()));
    }

    private Projection restoreProjection(List<Account> identities,
            java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership> ownership,
            List<Spousal401kRollover> rollovers) {
        return restoreProjection(identities, ownership, rollovers, null);
    }

    private Projection restoreProjection(List<Account> identities,
            java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership> ownership,
            List<Spousal401kRollover> rollovers,
            java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership> beforeRollover) {
        var registry = new CaptureRegistry(); identities.forEach(registry::add);
        var projection = new Projection();
        var byYear = rollovers.stream().collect(java.util.stream.Collectors.groupingBy(event -> event.effectiveDate().getYear()));
        var obligations = beneficiaryIraObligations == null ? Map.<Integer, BeneficiaryIraRmd>of()
                : beneficiaryIraObligations.stream().collect(java.util.stream.Collectors.toUnmodifiableMap(BeneficiaryIraRmd::year,
                        java.util.function.Function.identity()));
        var employerByYear = new HashMap<Integer, Map<IncomeSourceAttribution.AccountReference, Beneficiary401kRmd>>();
        if (beneficiary401kObligations != null) {
            for (var retained : beneficiary401kObligations) {
                var obligation = retained.restore(identities);
                employerByYear.computeIfAbsent(obligation.year(), ignored -> new LinkedHashMap<>())
                        .put(obligation.source(), obligation);
            }
        }
        for (int i = 0; i < years.size(); i++) {
            var year = years.get(i);
            var annualOwnership = ownership != null && year.sources().stream().anyMatch(s -> s.successorRmdTreatment() != null || s.successorOrdinaryTreatment() != null)
                    ? ownership.apply(year.year()) : null;
            var restored = year.restore(identities, arkansas == null ? null : arkansas.years().get(i),
                    arkansas == null ? null : arkansas.versions(), annualOwnership, byYear.getOrDefault(year.year(), List.of()),
                    obligations.get(year.year()), employerByYear.getOrDefault(year.year(), Map.of()),
                    beforeRollover != null && employerByYear.containsKey(year.year()) ? beforeRollover.apply(year.year()) : null);
            // Reject constructor/version drift rather than silently substituting or rounding stored results.
            if (!year.equals(Annual.capture(restored, registry)))
                throw new IllegalArgumentException("Retained projection cannot be reconstructed exactly.");
            projection.addYear(restored);
        }
        return projection;
    }

    /** Schema 5 denotes a pretax own-IRA destination and a verified zero excluded mandatory amount. */
    public record Rollover(Reference source, AccountOwnership survivor, LocalDate effectiveDate,
                           BigDecimal eligibleTransferredBalance) {
        public Rollover {
            Objects.requireNonNull(source);
            Objects.requireNonNull(survivor);
            Objects.requireNonNull(effectiveDate);
            if (survivor == AccountOwnership.JOINT || effectiveDate.getDayOfYear() != 1
                    || Objects.requireNonNull(eligibleTransferredBalance).signum() <= 0) {
                throw new IllegalArgumentException("Invalid retained direct rollover.");
            }
        }
    }

    /** Schema 7 binds each retained employer plan to its own Single Life obligation. */
    public record EmployerBeneficiaryObligation(Reference source, int year, int firstDistributionYear,
            AccountOwnership beneficiary, BigDecimal priorBalance, BigDecimal divisor, BigDecimal requiredAmount) {
        public EmployerBeneficiaryObligation {
            Objects.requireNonNull(source);
            Objects.requireNonNull(beneficiary);
            Objects.requireNonNull(priorBalance);
            Objects.requireNonNull(requiredAmount);
        }

        Beneficiary401kRmd restore(List<Account> identities) {
            return new Beneficiary401kRmd(source.restore(identities), year, firstDistributionYear, beneficiary,
                    priorBalance, divisor, requiredAmount);
        }
    }

    public static final class Reader extends com.fasterxml.jackson.databind.JsonDeserializer<RetainedProjectionSnapshot> {
        private record Wire(int schemaVersion, List<AccountData> accounts, List<Annual> years,
                ProjectionMetrics metrics, WeightedSnapshots.Strategy strategy, Boolean advancedSocialSecurityPathUsed,
                List<String> warnings, Arkansas arkansas, List<Rollover> spousal401kRollovers,
                List<BeneficiaryIraRmd> beneficiaryIraObligations, List<EmployerBeneficiaryObligation> beneficiary401kObligations,
        @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
        RothSuccession rothSuccession) { }

        @Override
        public RetainedProjectionSnapshot deserialize(com.fasterxml.jackson.core.JsonParser parser,
                com.fasterxml.jackson.databind.DeserializationContext context) throws java.io.IOException {
            var node = IncomeReader.TREE.readTree(parser);
            if (!(node instanceof com.fasterxml.jackson.databind.node.ObjectNode object)
                    || (object.has("arkansas") && object.get("arkansas").isNull())
                    || (object.has("spousal401kRollovers") && !object.get("spousal401kRollovers").isArray())
                    || (object.has("beneficiaryIraObligations") && !object.get("beneficiaryIraObligations").isArray())
                    || (object.has("beneficiary401kObligations") && !object.get("beneficiary401kObligations").isArray())
                    || (object.has("rothSuccession") && !object.get("rothSuccession").isObject())) {
                throw com.fasterxml.jackson.databind.JsonMappingException.from(parser, "Invalid retained projection document.");
            }
            if (!object.has("arkansas")) object.putNull("arkansas");
            if (!object.has("spousal401kRollovers")) object.putNull("spousal401kRollovers");
            if (!object.has("beneficiaryIraObligations")) object.putNull("beneficiaryIraObligations");
            if (!object.has("beneficiary401kObligations")) object.putNull("beneficiary401kObligations");
            if (!object.has("rothSuccession")) object.putNull("rothSuccession");
            boolean basicEstimated = object.path("schemaVersion").isIntegralNumber()
                    && object.path("schemaVersion").intValue() == BASIC_ESTIMATED_SCHEMA;
            if (object.path("years").isArray()) {
                for (var row : object.path("years")) {
                    if (!(row instanceof com.fasterxml.jackson.databind.node.ObjectNode annual)
                            || (basicEstimated ? !annual.path("basicEstimate").isObject() : annual.has("basicEstimate"))) {
                        throw com.fasterxml.jackson.databind.JsonMappingException.from(parser,
                                "Retained annual settlement conflicts with its schema.");
                    }
                    // Keep the historical wire bytes unchanged while supplying the new optional creator argument.
                    if (!basicEstimated) annual.putNull("basicEstimate");
                }
            }
            var wire = context.readTreeAsValue(object, Wire.class);
            try {
                var retained = new RetainedProjectionSnapshot(wire.schemaVersion(), wire.accounts(), wire.years(), wire.metrics(),
                        wire.strategy(), wire.advancedSocialSecurityPathUsed(), wire.warnings(), wire.arkansas(), wire.spousal401kRollovers(),
                        wire.beneficiaryIraObligations(), wire.beneficiary401kObligations(), wire.rothSuccession());
                if ((wire.schemaVersion() == DETAILED_RETIREMENT_SCHEMA
                        || (wire.schemaVersion() == SCHEMA || wire.schemaVersion() == AVAILABILITY_SCHEMA)
                        && wire.accounts().stream().anyMatch(a -> a.type() == AccountType.SEP_IRA))
                        && retained.years().stream().flatMap(y -> y.sources().stream()).anyMatch(s -> s.niit() != null)
                        && !Boolean.TRUE.equals(context.getAttribute(
                                com.daviddunn.retirementplanner.domain.tax.IndependentPlanTaxPolicy.class))) {
                    throw new IllegalArgumentException("Detailed retirement NIIT requires independent replay.");
                }
                if (basicEstimated && !retained.requiresEstimatorReplay()) retained.restoreProjection();
                return retained;
            } catch (IllegalArgumentException invalid) {
                throw com.fasterxml.jackson.databind.JsonMappingException.from(parser, invalid.getMessage(), invalid);
            }
        }
    }

    public record Arkansas(int version, StateTaxJurisdiction jurisdiction, String projectionAlgorithm, Map<String, String> versions,
            List<ArkansasYear> years) {
        /** Readable V1 policy identities remain fixed when a future engine changes its effective rules. */
        public static final Map<String, String> V1 = Map.of(
                "arkansas-income-tax-rules", "AR-2026-P2-1",
                "arkansas-tax-funding", "AR-FUNDING-P2-1",
                "arkansas-roth-target", "AR-TARGET-P3A-1");
        static final Map<String, String> CAPPED_FUNDING = Map.of(
                "arkansas-income-tax-rules", "AR-2026-P2-1",
                "arkansas-tax-funding", "AR-FUNDING-P3D2E-1",
                "arkansas-roth-target", "AR-TARGET-P3A-1");
        static final Map<String, String> REACHABLE_TARGET = Map.of(
                "arkansas-income-tax-rules", "AR-2026-P2-1",
                "arkansas-tax-funding", "AR-FUNDING-P3D2E-1",
                "arkansas-roth-target", "AR-TARGET-P3D2G-1");
        private static final Map<String, String> LIFE_PRINCIPAL = ArkansasValidationTax.withLifePrincipalPolicy(REACHABLE_TARGET);
        private static final Map<String, String> REGULAR_ONLY = ArkansasValidationTax.withRegularTaxOnlyPolicy(REACHABLE_TARGET);
        private static final Map<String, String> REGULAR_ONLY_LIFE = ArkansasValidationTax.withRegularTaxOnlyPolicy(LIFE_PRINCIPAL);

        public Arkansas {
            versions = Map.copyOf(versions);
            years = List.copyOf(years);
            if (version != 1 || jurisdiction != StateTaxJurisdiction.AR || !"v1".equals(projectionAlgorithm)
                    || !(versions.equals(V1) || versions.equals(CAPPED_FUNDING) || versions.equals(REACHABLE_TARGET)
                            || versions.equals(LIFE_PRINCIPAL) || versions.equals(REGULAR_ONLY)
                            || versions.equals(REGULAR_ONLY_LIFE))) {
                throw new IllegalArgumentException("Unsupported Arkansas retained jurisdiction, schema or policy.");
            }
        }

        public boolean hasLifePrincipalPolicy() {
            return versions.equals(LIFE_PRINCIPAL) || versions.equals(REGULAR_ONLY_LIFE);
        }

        public boolean hasRegularTaxOnlyPolicy() {
            return versions.equals(REGULAR_ONLY) || versions.equals(REGULAR_ONLY_LIFE);
        }

        public Map<String, String> dependencies() {
            var applicable = new TreeMap<>(versions);
            if (years.stream().noneMatch(year -> year.targetMetrics() != null)) {
                applicable.remove("arkansas-roth-target");
            }
            return Map.copyOf(applicable);
        }
    }

    public record ArkansasYear(ArkansasAnnualProvenance sourceEvidence, List<String> limitations,
            com.daviddunn.retirementplanner.domain.tax.ArkansasMinimumFundingSolver.Metrics fundingMetrics,
            com.daviddunn.retirementplanner.domain.tax.ArkansasRothFunding.TargetMetrics targetMetrics) {
        public ArkansasYear {
            Objects.requireNonNull(sourceEvidence);
            Objects.requireNonNull(fundingMetrics);
            limitations = List.copyOf(limitations);
            if (limitations.isEmpty() || limitations.stream().anyMatch(String::isBlank)
                    || (targetMetrics != null) != (sourceEvidence.targetedFederalTaxableIncome() != null)) {
                throw new IllegalArgumentException("Incomplete Arkansas calculation provenance.");
            }
        }

        static ArkansasYear capture(ArkansasValidationTax result) {
            return new ArkansasYear(result.provenance(), result.calculation().limitations(),
                    result.fundingMetrics(), result.targetMetrics().orElse(null));
        }

        ArkansasValidationTax restore(BigDecimal incomeTax, BigDecimal taxableFunding, Map<String, String> versions) {
            var calculated = new ArkansasProductionTaxCalculator.Result(Optional.of(incomeTax), Optional.empty(), limitations,
                    List.of(), Optional.of(sourceEvidence.election()));
            return new ArkansasValidationTax(calculated, sourceEvidence.filingStatus(), taxableFunding, fundingMetrics,
                    Optional.ofNullable(targetMetrics), versions, sourceEvidence, true);
        }
    }
    public IntegratedSocialSecurityStrategyResult restoreStrategyResult() {
        if (strategy == null) throw new IllegalStateException("No strategy context was captured.");
        return new IntegratedSocialSecurityStrategyResult(strategy.restore(), restoreProjection(), metrics, advancedSocialSecurityPathUsed, warnings);
    }

    public record Inherited(LocalDate birth, LocalDate death, BeneficiaryRelationship relationship) {
        static Inherited capture(InheritedAccountInformation i) {
            return i == null ? null : new Inherited(i.getOriginalOwnerDateOfBirth(), i.getOriginalOwnerDateOfDeath(), i.getBeneficiaryRelationship());
        }
        InheritedAccountInformation restore() { return new InheritedAccountInformation(birth, death, relationship); }
    }
    public record OpeningRmd(int year, BigDecimal priorBalance, BigDecimal alreadyDistributed) {
        static OpeningRmd capture(OpeningRmdAccountData d) {
            return d == null ? null : new OpeningRmd(d.getDistributionYear(), d.getPriorDecember31Balance(), d.getRmdAlreadyDistributedBeforeProjection());
        }
        OpeningRmdAccountData restore() { return new OpeningRmdAccountData(year, priorBalance, alreadyDistributed); }
    }
    private static final Map<AccountType, Class<? extends Account>> ACCOUNT_CLASSES = Map.ofEntries(
            Map.entry(AccountType.ROTH_403B, Roth403B.class),
            Map.entry(AccountType.ROTH_GOVERNMENTAL_457B, RothGovernmental457B.class),
            Map.entry(AccountType.TRADITIONAL_GOVERNMENTAL_457B, TraditionalGovernmental457B.class),
            Map.entry(AccountType.SEP_IRA, SepIRA.class), Map.entry(AccountType.SIMPLE_IRA, SimpleIRA.class),
            Map.entry(AccountType.TRADITIONAL_IRA, TraditionalIRA.class), Map.entry(AccountType.ROLLOVER_IRA, RolloverIRA.class),
            Map.entry(AccountType.ROTH_IRA, RothIRA.class), Map.entry(AccountType.TRADITIONAL_401K, Traditional401K.class),
            Map.entry(AccountType.TRADITIONAL_403B, Traditional403B.class), Map.entry(AccountType.ROTH_401K, Roth401K.class),
            Map.entry(AccountType.BROKERAGE, BrokerageAccount.class), Map.entry(AccountType.CHECKING, CheckingAccount.class),
            Map.entry(AccountType.SAVINGS, SavingsAccount.class), Map.entry(AccountType.INHERITED_TRADITIONAL_IRA, InheritedTraditionalIRA.class),
            Map.entry(AccountType.CERTIFICATE_OF_DEPOSIT, CertificateOfDepositAccount.class),
            Map.entry(AccountType.MONEY_MARKET, MoneyMarketAccount.class),
            Map.entry(AccountType.TREASURY_BILLS, TreasuryBillsAccount.class),
            Map.entry(AccountType.TAXABLE_OTHER, TaxableOtherAccount.class),
            Map.entry(AccountType.INHERITED_ROTH_IRA, InheritedRothIRA.class));
    @com.fasterxml.jackson.databind.annotation.JsonDeserialize(using = AccountDataDecoder.class)
    public record AccountData(AccountType type, String name, AccountOwnership owner, BigDecimal currentBalance,
            OpeningRmd openingRmd, RetirementParticipantFacts participant, Inherited inherited,
            @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
            com.daviddunn.retirementplanner.domain.roth.EmployerRothConversionAvailability rothConversionAvailability) {
        public AccountData(AccountType type, String name, AccountOwnership owner, BigDecimal currentBalance,
                OpeningRmd openingRmd, RetirementParticipantFacts participant, Inherited inherited) {
            this(type, name, owner, currentBalance, openingRmd, participant, inherited, null);
        }
        public AccountData {
            Objects.requireNonNull(type); Objects.requireNonNull(name); Objects.requireNonNull(owner);
            Objects.requireNonNull(currentBalance); Objects.requireNonNull(participant);
            if (rothConversionAvailability != null
                    && !com.daviddunn.retirementplanner.domain.roth.RothConversionEligibilityPolicy.isEmployerPretaxSource(type))
                throw new IllegalArgumentException("Availability belongs only to traditional employer accounts.");
            if ((inherited != null) != (type == AccountType.INHERITED_TRADITIONAL_IRA || type == AccountType.INHERITED_ROTH_IRA))
                throw new IllegalArgumentException("Inherited account metadata mismatch.");
        }
        static AccountData capture(Account a) {
            if (a.getClass() != ACCOUNT_CLASSES.get(a.getType())) throw new IllegalArgumentException("Unsupported retained account class.");
            var inherited = switch (a) {
                case InheritedTraditionalIRA i -> i.getInheritedAccountInformation();
                case InheritedRothIRA i -> i.getInheritedAccountInformation();
                default -> null;
            };
            return new AccountData(a.getType(), a.getName(), a.getOwnership(), a.getCurrentBalance(), OpeningRmd.capture(a.getOpeningRmdAccountData()),
                    a.getRetirementParticipantFacts(), Inherited.capture(inherited), a.getRothConversionAvailability());
        }
        Account restore() {
            Account a = inherited == null ? AccountFactory.create(type, name, owner, currentBalance)
                    : AccountFactory.createInherited(type, name, owner, currentBalance, inherited.restore());
            a.setRetirementParticipantFacts(participant);
            a.setOpeningRmdAccountData(openingRmd == null ? null : openingRmd.restore());
            a.setRothConversionAvailability(rothConversionAvailability);
            return a;
        }
    }

    /** Read original tokens directly: tree round trips must not change BigDecimal precision or scale. */
    public static final class AccountDataDecoder extends com.fasterxml.jackson.databind.JsonDeserializer<AccountData> {
        @Override public AccountData deserialize(com.fasterxml.jackson.core.JsonParser parser,
                com.fasterxml.jackson.databind.DeserializationContext context) throws java.io.IOException {
            if (!parser.isExpectedStartObjectToken())
                throw com.fasterxml.jackson.databind.JsonMappingException.from(parser, "Invalid retained account.");
            AccountType type = null; String name = null; AccountOwnership owner = null; BigDecimal balance = null;
            OpeningRmd opening = null; RetirementParticipantFacts participant = null; Inherited inherited = null;
            com.daviddunn.retirementplanner.domain.roth.EmployerRothConversionAvailability availability = null;
            var seen = new HashSet<String>();
            while (parser.nextToken() != com.fasterxml.jackson.core.JsonToken.END_OBJECT) {
                String field = parser.currentName();
                if (field == null || !seen.add(field))
                    throw com.fasterxml.jackson.databind.JsonMappingException.from(parser, "Duplicate/invalid retained account field.");
                parser.nextToken();
                switch (field) {
                    case "type" -> type = context.readValue(parser, AccountType.class);
                    case "name" -> name = context.readValue(parser, String.class);
                    case "owner" -> owner = context.readValue(parser, AccountOwnership.class);
                    case "currentBalance" -> balance = context.readValue(parser, BigDecimal.class);
                    case "openingRmd" -> opening = context.readValue(parser, OpeningRmd.class);
                    case "participant" -> participant = context.readValue(parser, RetirementParticipantFacts.class);
                    case "inherited" -> inherited = context.readValue(parser, Inherited.class);
                    case "rothConversionAvailability" -> {
                        if (parser.currentToken() == com.fasterxml.jackson.core.JsonToken.VALUE_NULL)
                            throw com.fasterxml.jackson.databind.JsonMappingException.from(parser, "Explicit retained availability cannot be null.");
                        availability = context.readValue(parser,
                                com.daviddunn.retirementplanner.domain.roth.EmployerRothConversionAvailability.class);
                    }
                    default -> throw com.fasterxml.jackson.databind.JsonMappingException.from(parser, "Unknown retained account field: " + field);
                }
            }
            if (!seen.containsAll(Set.of("type", "name", "owner", "currentBalance", "openingRmd", "participant", "inherited")))
                throw com.fasterxml.jackson.databind.JsonMappingException.from(parser, "Missing required retained account field.");
            return new AccountData(type, name, owner, balance, opening, participant, inherited, availability);
        }
    }
    @com.fasterxml.jackson.databind.annotation.JsonDeserialize(using = BalanceReader.class)
    public record Balance(int account, BigDecimal endingBalance,
            @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
            TaxableAccountSuccession taxableSuccession) {
        public Balance(int account, BigDecimal endingBalance) {
            this(account, endingBalance, null);
        }
    }

    public static final class BalanceReader extends com.fasterxml.jackson.databind.JsonDeserializer<Balance> {
        @Override
        public Balance deserialize(com.fasterxml.jackson.core.JsonParser parser,
                com.fasterxml.jackson.databind.DeserializationContext context) throws java.io.IOException {
            com.fasterxml.jackson.databind.JsonNode node = IncomeReader.TREE.readTree(parser);
            if (!node.isObject() || !node.path("account").isIntegralNumber()
                    || !node.path("account").canConvertToInt() || !node.path("endingBalance").isNumber()
                    || node.size() != (node.has("taxableSuccession") ? 3 : 2)
                    || node.has("taxableSuccession") && !node.path("taxableSuccession").isObject()) {
                throw com.fasterxml.jackson.databind.JsonMappingException.from(parser, "Invalid retained account balance.");
            }
            TaxableAccountSuccession authority = null;
            if (node.has("taxableSuccession")) {
                var evidence = node.get("taxableSuccession");
                if (evidence.size() != 4 || !evidence.path("policy").isTextual()
                        || !evidence.path("deathYear").isIntegralNumber()
                        || !evidence.path("deathYear").canConvertToInt() || !evidence.path("decedent").isTextual()
                        || !evidence.path("survivor").isTextual()) {
                    throw com.fasterxml.jackson.databind.JsonMappingException.from(parser, "Invalid taxable account survivor authority.");
                }
                authority = IncomeReader.value(context, node, "taxableSuccession", TaxableAccountSuccession.class);
            }
            return new Balance(node.get("account").intValue(), node.get("endingBalance").decimalValue(), authority);
        }
    }
    public record Reference(int account, RetirementParticipantFacts participant) {
        public Reference { Objects.requireNonNull(participant); }
        IncomeSourceAttribution.AccountReference restore(List<Account> identities) {
            return IncomeSourceAttribution.AccountReference.restore(at(identities, account), participant);
        }
    }
    private static final class CaptureRegistry {
        final List<AccountData> accounts = new ArrayList<>();
        final Map<IncomeSourceAttribution.AccountReference, Integer> references = new HashMap<>();
        void add(Account account) {
            var identity = IncomeSourceAttribution.AccountReference.capture(account);
            if (!references.containsKey(identity)) {
                references.put(identity, accounts.size()); accounts.add(AccountData.capture(account));
            }
        }
        int index(IncomeSourceAttribution.AccountReference reference) {
            var i = references.get(reference);
            if (i == null) throw new IllegalArgumentException("Attribution identity has no retained account snapshot; full account facts are unavailable.");
            return i;
        }
        Reference reference(IncomeSourceAttribution.AccountReference reference) {
            return reference == null ? null : new Reference(index(reference), reference.participantFacts());
        }
    }
    @com.fasterxml.jackson.databind.annotation.JsonDeserialize(using = PensionFactsReader.class)
    public record PensionFacts(AccountOwnership owner, BigDecimal monthly, BigDecimal survivor, BigDecimal cola,
            LocalDate start, LocalDate end, RetirementParticipantFacts participant,
            @com.fasterxml.jackson.annotation.JsonInclude(value = com.fasterxml.jackson.annotation.JsonInclude.Include.CUSTOM,
                    valueFilter = com.daviddunn.retirementplanner.domain.income.PensionPlanClassification.UnknownFilter.class)
            com.daviddunn.retirementplanner.domain.income.PensionPlanClassification planClassification) {
        public PensionFacts(AccountOwnership owner, BigDecimal monthly, BigDecimal survivor, BigDecimal cola,
                LocalDate start, LocalDate end, RetirementParticipantFacts participant) {
            this(owner, monthly, survivor, cola, start, end, participant,
                    com.daviddunn.retirementplanner.domain.income.PensionPlanClassification.UNKNOWN);
        }
        public PensionFacts {
            planClassification = java.util.Objects.requireNonNullElse(planClassification,
                    com.daviddunn.retirementplanner.domain.income.PensionPlanClassification.UNKNOWN);
        }
        public static PensionFacts capture(IncomeSourceAttribution.PensionFacts p) {
            return p == null ? null : new PensionFacts(p.originalOwner(), p.monthlyBenefit(), p.survivorMonthlyBenefit().orElse(null),
                    p.annualColaRate(), p.startDate().orElse(null), p.endDate().orElse(null), p.participantFacts(), p.planClassification());
        }
        IncomeSourceAttribution.PensionFacts restore() {
            return restore(RetirementIncomeSourceOrigin.UNKNOWN);
        }
        IncomeSourceAttribution.PensionFacts restore(RetirementIncomeSourceOrigin origin) {
            return new IncomeSourceAttribution.PensionFacts(owner, monthly, Optional.ofNullable(survivor), cola,
                    Optional.ofNullable(start), Optional.ofNullable(end), participant, planClassification, origin);
        }
    }
    /** Only classification is optional; preserve the retained codec's original strict field contract. */
    public static final class PensionFactsReader extends com.fasterxml.jackson.databind.JsonDeserializer<PensionFacts> {
        @Override
        public PensionFacts deserialize(com.fasterxml.jackson.core.JsonParser parser,
                com.fasterxml.jackson.databind.DeserializationContext context) throws java.io.IOException {
            com.fasterxml.jackson.databind.JsonNode node = IncomeReader.TREE.readTree(parser);
            var required = Set.of("owner", "monthly", "survivor", "cola", "start", "end", "participant");
            var fields = new HashSet<String>();
            if (!node.isObject()) throw com.fasterxml.jackson.databind.JsonMappingException.from(parser, "Retained pension object required.");
            node.fieldNames().forEachRemaining(fields::add);
            if (!fields.containsAll(required) || fields.stream().anyMatch(key -> !required.contains(key) && !key.equals("planClassification")))
                throw com.fasterxml.jackson.databind.JsonMappingException.from(parser, "Missing or unknown retained pension field.");
            return new PensionFacts(IncomeReader.value(context, node, "owner", AccountOwnership.class),
                    IncomeReader.value(context, node, "monthly", BigDecimal.class),
                    IncomeReader.value(context, node, "survivor", BigDecimal.class),
                    IncomeReader.value(context, node, "cola", BigDecimal.class),
                    IncomeReader.value(context, node, "start", LocalDate.class),
                    IncomeReader.value(context, node, "end", LocalDate.class),
                    IncomeReader.value(context, node, "participant", RetirementParticipantFacts.class),
                    IncomeReader.value(context, node, "planClassification",
                            com.daviddunn.retirementplanner.domain.income.PensionPlanClassification.class));
        }
    }
    @com.fasterxml.jackson.databind.annotation.JsonDeserialize(using = IncomeReader.class)
    public record Income(IncomeSourceAttribution.Kind kind, IncomeSourceAttribution.Purpose purpose, AccountOwnership owner,
            Reference account, Reference destination, String description, BigDecimal gross, BigDecimal taxable,
            Integer taxYear, PensionFacts pension,
            @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
            com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitReceipt conditionalBenefit,
            @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
            com.daviddunn.retirementplanner.domain.tax.NetInvestmentIncomeTaxCalculation niit,
            @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
            FinancialCalculationMode calculationMode,
            @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
            RetirementOwnershipDisposition.Treatment successorRmdTreatment,
            @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
            RetirementOwnershipDisposition.Treatment successorOrdinaryTreatment) {
        public Income(IncomeSourceAttribution.Kind kind, IncomeSourceAttribution.Purpose purpose, AccountOwnership owner,
                Reference account, Reference destination, String description, BigDecimal gross, BigDecimal taxable,
                Integer taxYear, PensionFacts pension, com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitReceipt conditionalBenefit,
                com.daviddunn.retirementplanner.domain.tax.NetInvestmentIncomeTaxCalculation niit, FinancialCalculationMode calculationMode,
                RetirementOwnershipDisposition.Treatment successorRmdTreatment) {
            this(kind, purpose, owner, account, destination, description, gross, taxable, taxYear, pension,
                    conditionalBenefit, niit, calculationMode, successorRmdTreatment, null);
        }
        public Income(IncomeSourceAttribution.Kind kind, IncomeSourceAttribution.Purpose purpose, AccountOwnership owner,
                Reference account, Reference destination, String description, BigDecimal gross, BigDecimal taxable,
                Integer taxYear, PensionFacts pension, com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitReceipt conditionalBenefit,
                com.daviddunn.retirementplanner.domain.tax.NetInvestmentIncomeTaxCalculation niit, FinancialCalculationMode calculationMode) {
            this(kind, purpose, owner, account, destination, description, gross, taxable, taxYear, pension,
                    conditionalBenefit, niit, calculationMode, null);
        }
        public Income(IncomeSourceAttribution.Kind kind, IncomeSourceAttribution.Purpose purpose, AccountOwnership owner,
                Reference account, Reference destination, String description, BigDecimal gross, BigDecimal taxable,
                Integer taxYear, PensionFacts pension, com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitReceipt conditionalBenefit,
                com.daviddunn.retirementplanner.domain.tax.NetInvestmentIncomeTaxCalculation niit) {
            this(kind,purpose,owner,account,destination,description,gross,taxable,taxYear,pension,conditionalBenefit,niit,null);
        }
        public Income(IncomeSourceAttribution.Kind kind, IncomeSourceAttribution.Purpose purpose, AccountOwnership owner,
                Reference account, Reference destination, String description, BigDecimal gross, BigDecimal taxable,
                Integer taxYear, PensionFacts pension, com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitReceipt conditionalBenefit) {
            this(kind,purpose,owner,account,destination,description,gross,taxable,taxYear,pension,conditionalBenefit,null);
        }
        public Income(IncomeSourceAttribution.Kind kind, IncomeSourceAttribution.Purpose purpose, AccountOwnership owner,
                Reference account, Reference destination, String description, BigDecimal gross, BigDecimal taxable, Integer taxYear, PensionFacts pension) {
            this(kind,purpose,owner,account,destination,description,gross,taxable,taxYear,pension,null);
        }
        public Income {
            boolean qualifiedRothSuccessor = successorOrdinaryTreatment
                    == RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_ROTH_IRA_OWNER_V1;
            if (successorOrdinaryTreatment != null
                    && (successorOrdinaryTreatment == RetirementOwnershipDisposition.Treatment.NONE
                        || successorOrdinaryTreatment == RetirementOwnershipDisposition.Treatment.ORIGINAL_OWNER
                        || successorRmdTreatment != null || kind != IncomeSourceAttribution.Kind.ORDINARY_RETIREMENT_WITHDRAWAL
                        || purpose != IncomeSourceAttribution.Purpose.CASH_FLOW && purpose != IncomeSourceAttribution.Purpose.TAX_FUNDING
                        || owner == null || owner == AccountOwnership.JOINT || account == null || destination != null
                        || taxYear == null || gross == null || gross.signum() <= 0
                        || (qualifiedRothSuccessor ? taxable == null || taxable.signum() != 0 : !gross.equals(taxable))
                        || pension != null || conditionalBenefit != null || niit != null || calculationMode != null)) {
                throw new IllegalArgumentException("Invalid retained ordinary successor distribution.");
            }
            if (successorRmdTreatment != null
                    && (successorRmdTreatment != RetirementOwnershipDisposition.Treatment.MODELED_SPOUSE_AS_OWNER_NEXT_YEAR_V1
                        && successorRmdTreatment != RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_401K_DIRECT_ROLLOVER_V1
                        && successorRmdTreatment != RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_BENEFICIARY_IRA_SINGLE_LIFE_V1
                        && successorRmdTreatment != RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_BENEFICIARY_401K_SINGLE_LIFE_V1
                        && successorRmdTreatment != RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_DEATH_YEAR_IRA_V1
                        && successorRmdTreatment != RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_DEATH_YEAR_401K_V1
                        && successorRmdTreatment != RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_403B_DIRECT_ROLLOVER_V1
                        && successorRmdTreatment != RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_BENEFICIARY_403B_SINGLE_LIFE_V1
                        && successorRmdTreatment != RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_DEATH_YEAR_403B_V1
                        && !isGovernmental457bSuccessor(successorRmdTreatment)
                        || kind != IncomeSourceAttribution.Kind.RMD || purpose != IncomeSourceAttribution.Purpose.CASH_FLOW
                        || owner == null || owner == AccountOwnership.JOINT || account == null || destination != null
                        || taxYear == null || gross == null || gross.signum() <= 0 || !gross.equals(taxable)
                        || pension != null || conditionalBenefit != null || niit != null || calculationMode != null)) {
                throw new IllegalArgumentException("Invalid retained successor RMD treatment.");
            }
            if ((kind == IncomeSourceAttribution.Kind.FINANCIAL_CALCULATION_POLICY) != (calculationMode != null)
                    || calculationMode != null && (gross.signum() != 0 || taxable == null || taxable.signum() != 0
                        || taxYear == null || owner != null || account != null || destination != null || pension != null
                        || conditionalBenefit != null || niit != null || purpose != IncomeSourceAttribution.Purpose.INCOME))
                throw new IllegalArgumentException("Invalid retained calculation policy.");
            if (calculationMode != null && !description.equals("Financial Calculation Mode: " + calculationMode.label()))
                throw new IllegalArgumentException("Retained policy label differs from its mode.");
            boolean conditionalKind = kind == IncomeSourceAttribution.Kind.CONDITIONAL_RECURRING || kind == IncomeSourceAttribution.Kind.CONDITIONAL_LUMP_SUM || kind == IncomeSourceAttribution.Kind.NONQUALIFIED_ANNUITY;
            if ((kind == IncomeSourceAttribution.Kind.NIIT_EVIDENCE) != (niit != null)
                    || niit != null && (gross.signum() != 0 || taxable == null || taxable.signum() != 0
                        || taxYear == null || account != null || owner != null || destination != null || pension != null || conditionalBenefit != null || purpose != IncomeSourceAttribution.Purpose.INCOME))
                throw new IllegalArgumentException("Invalid retained NIIT evidence.");
            if (conditionalKind != (conditionalBenefit != null)) throw new IllegalArgumentException("Missing or misplaced retained conditional receipt.");
            if (conditionalBenefit != null) {
                var expected = IncomeSourceAttribution.conditional(conditionalBenefit);
                if (kind != expected.kind() || purpose != expected.purpose() || owner != expected.owner().orElseThrow()
                        || account != null || destination != null || pension != null || !description.equals(expected.description())
                        || !gross.equals(expected.grossAmount()) || !taxable.equals(expected.modeledTaxableAmount().orElseThrow())
                        || taxYear == null || taxYear != conditionalBenefit.year())
                    throw new IllegalArgumentException("Inconsistent retained conditional receipt.");
            }
        }
        static Income capture(IncomeSourceAttribution i, CaptureRegistry registry) {
            return new Income(i.kind(), i.purpose(), i.owner().orElse(null), registry.reference(i.account().orElse(null)),
                    registry.reference(i.destination().orElse(null)), i.description(), i.grossAmount(), i.modeledTaxableAmount().orElse(null),
                    i.taxYear().isPresent() ? i.taxYear().getAsInt() : null, PensionFacts.capture(i.pension().orElse(null)),
                    i.conditionalBenefit().orElse(null), i.niit().orElse(null), i.calculationMode().orElse(null),
                    i.successorRmd().map(IncomeSourceAttribution.SuccessorRmd::treatment).orElse(null),
                    i.successorOrdinary().map(IncomeSourceAttribution.SuccessorOrdinary::treatment).orElse(null));
        }
        IncomeSourceAttribution restore(List<Account> identities) {
            return restore(identities, RetirementIncomeSourceOrigin.UNKNOWN);
        }
        IncomeSourceAttribution restore(List<Account> identities, RetirementIncomeSourceOrigin origin) {
            if (successorRmdTreatment != null || successorOrdinaryTreatment != null) {
                throw new IllegalArgumentException("Successor RMD restoration requires applied ownership and debit evidence.");
            }
            return new IncomeSourceAttribution(kind, purpose, Optional.ofNullable(owner),
                    Optional.ofNullable(account).map(r -> r.restore(identities)), Optional.ofNullable(destination).map(r -> r.restore(identities)),
                    description, gross, Optional.ofNullable(taxable), taxYear == null ? OptionalInt.empty() : OptionalInt.of(taxYear),
                    Optional.ofNullable(pension).map(p -> p.restore(origin)), Optional.ofNullable(conditionalBenefit), Optional.ofNullable(niit), Optional.ofNullable(calculationMode));
        }

        IncomeSourceAttribution restoreSuccessorRmd(List<Account> identities,
                RetirementOwnershipDisposition disposition, IncomeSourceAttribution verifiedDebit) {
            return restoreSuccessorRmd(identities, disposition, verifiedDebit, null, null);
        }

        IncomeSourceAttribution restoreSuccessorRmd(List<Account> identities,
                RetirementOwnershipDisposition disposition, IncomeSourceAttribution verifiedDebit,
                BeneficiaryIraRmd beneficiaryObligation, Beneficiary401kRmd employerObligation) {
            var expected = employerObligation == null ? verifiedDebit.forSuccessorRmd(disposition, beneficiaryObligation)
                    : verifiedDebit.forBeneficiary401kRmd(disposition, employerObligation);
            if (successorRmdTreatment != disposition.treatment() || owner != expected.owner().orElseThrow()
                    || taxYear.intValue() != expected.taxYear().getAsInt()
                    || !account.restore(identities).equals(expected.account().orElseThrow())
                    || !account.participant().equals(expected.account().orElseThrow().participantFacts())
                    || !Objects.equals(description, expected.description()) || !gross.equals(expected.grossAmount())) {
                throw new IllegalArgumentException("Retained successor RMD differs from its original account, year, recipient or debit.");
            }
            return expected;
        }
    }

    /** Only the new, known optional receipt is defaulted. All original creator properties stay required. */
    public static final class IncomeReader extends com.fasterxml.jackson.databind.JsonDeserializer<Income> {
        private static final com.fasterxml.jackson.databind.ObjectReader TREE = new com.fasterxml.jackson.databind.ObjectMapper()
                .enable(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                .enable(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_READING_DUP_TREE_KEY)
                .setNodeFactory(com.fasterxml.jackson.databind.node.JsonNodeFactory.withExactBigDecimals(true)).reader();
        @Override public Income deserialize(com.fasterxml.jackson.core.JsonParser parser, com.fasterxml.jackson.databind.DeserializationContext context)
                throws java.io.IOException {
            com.fasterxml.jackson.databind.JsonNode node = TREE.readTree(parser);
            var required = Set.of("kind","purpose","owner","account","destination","description","gross","taxable","taxYear","pension");
            if (!node.isObject()) throw com.fasterxml.jackson.databind.JsonMappingException.from(parser,"Retained income object required.");
            var seen = new HashSet<String>();
            node.fieldNames().forEachRemaining(seen::add);
            var optional = Set.of("conditionalBenefit", "niit", "calculationMode", "successorRmdTreatment", "successorOrdinaryTreatment");
            if (!seen.containsAll(required) || seen.stream().anyMatch(key -> !required.contains(key) && !optional.contains(key)))
                throw com.fasterxml.jackson.databind.JsonMappingException.from(parser,"Missing or unknown retained income field.");
            var successor = RetirementOwnershipDisposition.Treatment.MODELED_SPOUSE_AS_OWNER_NEXT_YEAR_V1;
            var rollover = RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_401K_DIRECT_ROLLOVER_V1;
            var beneficiary = RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_BENEFICIARY_IRA_SINGLE_LIFE_V1;
            if (node.has("successorRmdTreatment") && rollover.name().equals(node.get("successorRmdTreatment").textValue())) {
                successor = rollover;
            }
            if (node.has("successorRmdTreatment") && beneficiary.name().equals(node.get("successorRmdTreatment").textValue())) {
                successor = beneficiary;
            }
            var employerBeneficiary = RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_BENEFICIARY_401K_SINGLE_LIFE_V1;
            if (node.has("successorRmdTreatment") && employerBeneficiary.name().equals(node.get("successorRmdTreatment").textValue())) {
                successor = employerBeneficiary;
            }
            var deathYear = RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_DEATH_YEAR_IRA_V1;
            if (node.has("successorRmdTreatment") && deathYear.name().equals(node.get("successorRmdTreatment").textValue())) {
                successor = deathYear;
            }
            var employerDeathYear = RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_DEATH_YEAR_401K_V1;
            if (node.has("successorRmdTreatment") && employerDeathYear.name().equals(node.get("successorRmdTreatment").textValue())) {
                successor = employerDeathYear;
            }
            var rmdTreatment = node.path("successorRmdTreatment").textValue();
            for (var treatment : List.of(
                    RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_DEATH_YEAR_403B_V1,
                    RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_BENEFICIARY_403B_SINGLE_LIFE_V1,
                    RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_403B_DIRECT_ROLLOVER_V1,
                    RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_DEATH_YEAR_457B_V1,
                    RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_BENEFICIARY_457B_SINGLE_LIFE_V1,
                    RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_457B_DIRECT_ROLLOVER_V1)) {
                if (treatment.name().equals(rmdTreatment)) successor = treatment;
            }
            if (node.has("successorRmdTreatment") && !successor.name().equals(node.get("successorRmdTreatment").textValue())) {
                throw com.fasterxml.jackson.databind.JsonMappingException.from(parser, "Unsupported retained successor RMD treatment.");
            }
            if (node.has("successorOrdinaryTreatment") && !node.get("successorOrdinaryTreatment").isTextual()) {
                throw com.fasterxml.jackson.databind.JsonMappingException.from(parser, "Unsupported ordinary successor treatment.");
            }
            return new Income(value(context,node,"kind",IncomeSourceAttribution.Kind.class), value(context,node,"purpose",IncomeSourceAttribution.Purpose.class),
                    value(context,node,"owner",AccountOwnership.class),value(context,node,"account",Reference.class),value(context,node,"destination",Reference.class),
                    value(context,node,"description",String.class),value(context,node,"gross",BigDecimal.class),value(context,node,"taxable",BigDecimal.class),
                    value(context,node,"taxYear",Integer.class),value(context,node,"pension",PensionFacts.class),
                    value(context,node,"conditionalBenefit",com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitReceipt.class),
                    readNiit(context, node),
                    value(context,node,"calculationMode",FinancialCalculationMode.class),
                    node.has("successorRmdTreatment") ? successor : null,
                    value(context, node, "successorOrdinaryTreatment", RetirementOwnershipDisposition.Treatment.class));
        }
        private record NiitReceipt(String model, FilingStatus filingStatus, BigDecimal magi,
                BigDecimal taxableAnnuities, BigDecimal taxableInterest, BigDecimal deductions,
                BigDecimal magiAdjustment, BigDecimal threshold, BigDecimal rate, BigDecimal tax) { }

        private static com.daviddunn.retirementplanner.domain.tax.NetInvestmentIncomeTaxCalculation readNiit(
                com.fasterxml.jackson.databind.DeserializationContext context, com.fasterxml.jackson.databind.JsonNode node)
                throws java.io.IOException {
            if (context.getAttribute(com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.class)
                    == com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.OFF) {
                if (node.has("niit")) throw com.fasterxml.jackson.databind.JsonMappingException.from(
                        context.getParser(), "Independent NIIT-off history cannot contain NIIT evidence.");
                return null;
            }
            var rules = context.getAttribute(com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules.class);
            var niitNode = node.path("niit");
            var scope = niitNode.path("boundedExclusions");
            boolean bounded = Boolean.TRUE.equals(
                    context.getAttribute(com.daviddunn.retirementplanner.domain.tax.BoundedNiitAuthority.class));
            if (niitNode.isObject() && bounded && (!scope.isObject() || scope.size() != 3
                    || !scope.path("brokerage").isBoolean() || !scope.path("cashGrowth").isBoolean()
                    || !scope.path("retainedSurplusGrowth").isBoolean())
                    || !bounded && !scope.isMissingNode()) {
                throw com.fasterxml.jackson.databind.JsonMappingException.from(context.getParser(),
                        "NIIT scope does not match the frozen execution authority.");
            }
            if (!(rules instanceof com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules frozen)) {
                return value(context, node, "niit", com.daviddunn.retirementplanner.domain.tax.NetInvestmentIncomeTaxCalculation.class);
            }
            if (niitNode.isMissingNode() || niitNode.isNull()) return null;
            var numerical = niitNode;
            com.daviddunn.retirementplanner.domain.tax.BoundedNiitAuthority.Exclusions exclusions = null;
            if (bounded && niitNode.isObject()) {
                var fields = ((com.fasterxml.jackson.databind.node.ObjectNode) niitNode).deepCopy();
                fields.remove("boundedExclusions");
                numerical = fields;
                exclusions = new com.daviddunn.retirementplanner.domain.tax.BoundedNiitAuthority.Exclusions(
                        scope.get("brokerage").booleanValue(), scope.get("cashGrowth").booleanValue(),
                        scope.get("retainedSurplusGrowth").booleanValue());
            }
            var receipt = context.readTreeAsValue(numerical, NiitReceipt.class);
            return new com.daviddunn.retirementplanner.domain.tax.NetInvestmentIncomeTaxCalculation(receipt.model(),
                    receipt.filingStatus(), receipt.magi(), receipt.taxableAnnuities(), receipt.taxableInterest(),
                    receipt.deductions(), receipt.magiAdjustment(), receipt.threshold(), receipt.rate(), receipt.tax(), frozen,
                    exclusions);
        }

        private static <T> T value(com.fasterxml.jackson.databind.DeserializationContext context, com.fasterxml.jackson.databind.JsonNode node,
                String name, Class<T> type) throws java.io.IOException {
            return !node.hasNonNull(name) ? null : context.readTreeAsValue(node.get(name),type);
        }
    }
    public record Decision(Income source, MichiganRetirementEligibility.Qualification qualification, BigDecimal eligibleAmount, String reason) {
        static Decision capture(MichiganRetirementEligibility.Decision d, CaptureRegistry registry) {
            return new Decision(Income.capture(d.source(), registry), d.qualification(), d.eligibleAmount(), d.reason());
        }
        MichiganRetirementEligibility.Decision restore(List<Account> identities) {
            return new MichiganRetirementEligibility.Decision(source.restore(identities), qualification, eligibleAmount, reason);
        }
    }
    public record Michigan(BigDecimal retirementIncome, BigDecimal deduction, BigDecimal taxableIncome, BigDecimal incomeTax,
            BigDecimal ordinaryIncome, BigDecimal exemption, BigDecimal eligibleRetirementIncome, List<Decision> decisions, List<String> limitations) {
        public Michigan { decisions = List.copyOf(decisions); limitations = List.copyOf(limitations); }
        static Michigan capture(MichiganTaxCalculation m, CaptureRegistry registry) {
            return m == null ? null : new Michigan(m.retirementIncome(), m.retirementDeduction(), m.taxableIncome(), m.incomeTax(),
                    m.ordinaryIncome(), m.personalExemption(), m.eligibleRetirementIncome(), m.eligibilityDecisions().stream()
                    .map(d -> Decision.capture(d, registry)).toList(), m.limitations());
        }
        MichiganTaxCalculation restore(List<Account> identities) {
            return new MichiganTaxCalculation(retirementIncome, deduction, taxableIncome, incomeTax, ordinaryIncome, exemption,
                    eligibleRetirementIncome, decisions.stream().map(d -> d.restore(identities)).toList(), limitations);
        }
    }
    public record State(StateTaxJurisdiction jurisdiction, StateTaxAssumptions.CalculationMethod method,
            StateTaxCalculationStatus status, BigDecimal incomeTax, List<String> limitations, Michigan michigan,
            List<StateTaxUnavailableReason> unavailableReasons) {
        public State {
            if (!jurisdiction.productionAdmitted() || jurisdiction == StateTaxJurisdiction.AR) {
                throw new IllegalArgumentException("Historical-only jurisdiction requires its own retained state component.");
            }
            limitations = List.copyOf(limitations); unavailableReasons = List.copyOf(unavailableReasons);
        }
        static State capture(ProductionStateTaxResult s, CaptureRegistry registry) {
            return s == null ? null : new State(s.jurisdiction(), s.calculationMethod(), s.calculationStatus(), s.estimatedIncomeTax().orElse(null),
                    s.limitations(), Michigan.capture(s.michiganDetails().orElse(null), registry), s.unavailableReasons());
        }
        ProductionStateTaxResult restore(List<Account> identities) {
            return new ProductionStateTaxResult(jurisdiction, method, status, Optional.ofNullable(incomeTax), limitations,
                    Optional.ofNullable(michigan).map(m -> m.restore(identities)), unavailableReasons);
        }
    }
    public record Irmaa(FilingStatus filingStatus, BigDecimal minimum, BigDecimal maximum, boolean minimumInclusive,
            boolean maximumInclusive, BigDecimal monthlyB, BigDecimal monthlyD) {
        static Irmaa capture(IrmaaBracket b) {
            return new Irmaa(b.getFilingStatus(), b.getMinimumModifiedAdjustedGrossIncome(), b.getMaximumModifiedAdjustedGrossIncome(),
                    b.isMinimumIncomeInclusive(), b.isMaximumIncomeInclusive(), b.getMonthlyPartBPremium(), b.getMonthlyPartDPremium());
        }
        IrmaaBracket restore() { return new IrmaaBracket(filingStatus, minimum, maximum, minimumInclusive, maximumInclusive, monthlyB, monthlyD); }
    }
    public record Medicare(BigDecimal magi, Irmaa bracket, int participants, BigDecimal monthlyB, BigDecimal annualB,
            BigDecimal monthlyD, BigDecimal annualD, BigDecimal total) {
        static Medicare capture(MedicarePremiumCalculation m) {
            return m == null ? null : new Medicare(m.modifiedAdjustedGrossIncome(), Irmaa.capture(m.irmaaBracket()), m.coveredMedicareParticipants(),
                    m.monthlyPartBPremium(), m.annualPartBPremium(), m.monthlyPartDPremium(), m.annualPartDPremium(), m.totalAnnualMedicarePremium());
        }
        MedicarePremiumCalculation restore() { return new MedicarePremiumCalculation(magi, bracket.restore(), participants, monthlyB, annualB, monthlyD, annualD, total); }
    }
    public record Annual(int index, int year, int primaryAge,
            BigDecimal beginning, BigDecimal growth, BigDecimal income, HouseholdSocialSecurityResult socialSecurity,
            BigDecimal expenses, BigDecimal cashNeed, BigDecimal withdrawal, BigDecimal rmd, BigDecimal rmdBefore,
            BigDecimal rmdDuring, BigDecimal excessRmd, BigDecimal taxFunding, BigDecimal ending, List<Balance> balances,
            BigDecimal agi, BigDecimal taxableSocialSecurity, BigDecimal federalTaxable, BigDecimal federalDeduction,
            BigDecimal federalTax, BigDecimal stateTax, BigDecimal michiganRetirementIncome, BigDecimal michiganDeduction,
            BigDecimal michiganTaxable, BigDecimal effectiveRate, State state, Medicare medicare,
            BigDecimal requestedRoth, BigDecimal roth, BigDecimal primaryRoth, BigDecimal spouseRoth,
            BigDecimal retainedBeginning, BigDecimal retainedGrowth, BigDecimal retainedEnding, HouseholdCashSettlement settlement,
            BigDecimal heirTax, BigDecimal estate, List<Income> sources,
            @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
            BasicEstimatedStateTaxSettlement basicEstimate) {
        public Annual(int index, int year, int primaryAge,
            BigDecimal beginning, BigDecimal growth, BigDecimal income, HouseholdSocialSecurityResult socialSecurity,
            BigDecimal expenses, BigDecimal cashNeed, BigDecimal withdrawal, BigDecimal rmd, BigDecimal rmdBefore,
            BigDecimal rmdDuring, BigDecimal excessRmd, BigDecimal taxFunding, BigDecimal ending, List<Balance> balances,
            BigDecimal agi, BigDecimal taxableSocialSecurity, BigDecimal federalTaxable, BigDecimal federalDeduction,
            BigDecimal federalTax, BigDecimal stateTax, BigDecimal michiganRetirementIncome, BigDecimal michiganDeduction,
            BigDecimal michiganTaxable, BigDecimal effectiveRate, State state, Medicare medicare,
            BigDecimal requestedRoth, BigDecimal roth, BigDecimal primaryRoth, BigDecimal spouseRoth,
            BigDecimal retainedBeginning, BigDecimal retainedGrowth, BigDecimal retainedEnding, HouseholdCashSettlement settlement,
            BigDecimal heirTax, BigDecimal estate, List<Income> sources) {
            this(index, year, primaryAge, beginning, growth, income,
                    socialSecurity, expenses, cashNeed, withdrawal, rmd, rmdBefore,
                    rmdDuring, excessRmd, taxFunding, ending, balances, agi,
                    taxableSocialSecurity, federalTaxable, federalDeduction, federalTax, stateTax, michiganRetirementIncome,
                    michiganDeduction, michiganTaxable, effectiveRate, state, medicare, requestedRoth,
                    roth, primaryRoth, spouseRoth, retainedBeginning, retainedGrowth, retainedEnding,
                    settlement, heirTax, estate, sources, null);
        }

        public Annual {
            balances = List.copyOf(balances);
            sources = List.copyOf(sources);
            if (basicEstimate != null && (state != null || medicare == null || settlement == null
                    || basicEstimate.context().taxYear() != year
                    || basicEstimate.estimate().federalIncome().federalAgi().compareTo(agi) != 0
                    || basicEstimate.estimate().federalIncome().socialSecurity().compareTo(taxableSocialSecurity) != 0
                    || basicEstimate.estimate().estimatedTax().compareTo(stateTax) != 0
                    || settlement.incomeTaxes().compareTo(federalTax.add(stateTax)) != 0)) {
                throw new IllegalArgumentException("Conflicting or inconsistent Basic estimated annual settlement.");
            }
        }
        static Annual capture(ProjectionYear y, CaptureRegistry r) {
            return new Annual(y.getProjectionYear(), y.getCalendarYear(), y.getPrimaryPersonAge(), y.getBeginningInvestableAssets(),
                    y.getInvestmentGrowth(), y.getGuaranteedIncome(), y.getSocialSecurityResult(), y.getAnnualExpenses(), y.getCashFlowNeed(),
                    y.getPortfolioWithdrawal(), y.getRequiredMinimumDistribution(), y.getRmdDistributedBeforeProjection(), y.getRmdDistributedInProjection(),
                    y.getExcessRmd(), y.getTaxFundingWithdrawal(), y.getEndingInvestableAssets(), y.getEndingAccountSnapshots().stream()
                    .map(b -> new Balance(r.index(IncomeSourceAttribution.AccountReference.capture(b.getAccount())), b.getEndingBalance(), b.taxableSuccession())).toList(),
                    y.getAdjustedGrossIncome(), y.getTaxableSocialSecurity(), y.getFederalTaxableIncome(), y.getFederalStandardDeduction(), y.getFederalIncomeTax(),
                    y.getStateIncomeTax(), y.getMichiganRetirementIncome(), y.getMichiganRetirementDeduction(), y.getMichiganTaxableIncome(), y.getCombinedEffectiveTaxRate(),
                    State.capture(y.stateTaxCalculation().orElse(null), r), Medicare.capture(y.getMedicarePremiumCalculation()), y.getRequestedRothConversion(),
                    y.getRothConversion(), y.getPrimaryRothConversion(), y.spouseRothConversion().orElse(null), y.getBeginningRetainedNonQualifiedAssets(),
                    y.getRetainedNonQualifiedAssetGrowth(), y.getEndingRetainedNonQualifiedAssets(), y.getHouseholdCashSettlement(), y.getEstimatedHeirTax(),
                    y.getAfterTaxEstateValue(), y.getIncomeSources().stream().map(i -> Income.capture(i, r)).toList(),
                    y.basicEstimatedStateTax().orElse(null));
        }
        ProjectionYear restore(List<Account> identities, ArkansasYear arkansas, Map<String, String> versions,
                com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership ownership,
                List<Spousal401kRollover> rollovers, BeneficiaryIraRmd beneficiaryObligation,
                Map<IncomeSourceAttribution.AccountReference, Beneficiary401kRmd> employerObligations,
                com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership beforeRollover) {
            var snapshots = balances.stream().map(b -> new ProjectedAccountSnapshot(
                    at(identities, b.account()), b.endingBalance(), b.taxableSuccession())).toList();
            var succession = new HashMap<Integer, TaxableAccountSuccession>();
            for (var balance : balances) {
                if (balance.taxableSuccession() != null) succession.put(balance.account(), balance.taxableSuccession());
            }
            if (state == null && medicare == null && arkansas == null && basicEstimate == null) {
                return new ProjectionYear(index, year, beginning, growth, income, expenses, cashNeed, withdrawal, rmd, excessRmd, ending, snapshots, primaryAge);
            }
            if ((state == null ? 0 : 1) + (arkansas == null ? 0 : 1) + (basicEstimate == null ? 0 : 1) != 1 || medicare == null) {
                throw new IllegalArgumentException("Incomplete retained annual calculation.");
            }
            var origins = new HashMap<Integer, RetirementIncomeSourceOrigin>();
            if (arkansas != null) {
                for (var pension : arkansas.sourceEvidence().pensions()) {
                    origins.put(pension.sourceIndex(), pension.origin());
                }
            }
            var restoredSources = new ArrayList<IncomeSourceAttribution>(sources.size());
            for (int i = 0; i < sources.size(); i++) {
                var row = sources.get(i);
                var authority = row.account() == null ? null : succession.get(row.account().account());
                if (authority != null && row.kind() == IncomeSourceAttribution.Kind.ORDINARY_WITHDRAWAL) {
                    var account = at(identities, row.account().account());
                    var receipt = IncomeSourceAttribution.withdrawal(account, row.gross(), row.kind(), row.purpose())
                            .inYear(year).forTaxableSuccessor(authority);
                    if (row.owner() != authority.survivor() || !Objects.equals(row.taxYear(), year)
                            || !Objects.equals(row.taxable(), receipt.modeledTaxableAmount().orElse(null))
                            || !row.description().equals(account.getName()) || row.destination() != null
                            || row.pension() != null || row.conditionalBenefit() != null || row.niit() != null
                            || row.calculationMode() != null || row.successorOrdinaryTreatment() != null
                            || row.successorRmdTreatment() != null
                            || !row.account().participant().equals(receipt.account().orElseThrow().participantFacts())) {
                        throw new IllegalArgumentException("Invalid frozen taxable survivor withdrawal.");
                    }
                    restoredSources.add(receipt);
                } else if (row.successorOrdinaryTreatment() != null) {
                    // Complete snapshot construction independently replayed and matched every annual debit.
                    var account = at(identities, row.account().account());
                    var reference = IncomeSourceAttribution.AccountReference.capture(account);
                    var disposition = ownership.accounts().get(reference);
                    restoredSources.add(IncomeSourceAttribution.withdrawal(account, row.gross(), row.kind(), row.purpose())
                            .inYear(year).forSuccessorOrdinary(disposition));
                } else if (row.successorRmdTreatment() == null) {
                    restoredSources.add(row.restore(identities, origins.getOrDefault(i, RetirementIncomeSourceOrigin.UNKNOWN)));
                } else {
                    // Complete construction already independently reconciled the source debit and all annual amounts.
                    var account = at(identities, row.account().account());
                    var reference = IncomeSourceAttribution.AccountReference.capture(account);
                    boolean employerMinimum = row.successorRmdTreatment()
                            == RetirementOwnershipDisposition.Treatment.MODELED_SPOUSAL_BENEFICIARY_401K_SINGLE_LIFE_V1;
                    var disposition = (beforeRollover != null && employerMinimum ? beforeRollover : ownership)
                            .accounts().get(reference);
                    var verifiedDebit = IncomeSourceAttribution.withdrawal(account, row.gross(), IncomeSourceAttribution.Kind.RMD,
                            IncomeSourceAttribution.Purpose.CASH_FLOW).inYear(year);
                    restoredSources.add(row.restoreSuccessorRmd(identities, disposition, verifiedDebit, beneficiaryObligation,
                            employerMinimum ? employerObligations.get(reference) : null));
                }
            }
            ArkansasValidationTax arkansasTax = null;
            if (arkansas != null) {
                arkansas.sourceEvidence().validateSources(year, restoredSources);
                var target = arkansas.sourceEvidence().targetedFederalTaxableIncome();
                if (target != null && roth.signum() > 0 && federalTaxable.compareTo(target) > 0) {
                    throw new IllegalArgumentException("Arkansas Roth execution exceeds its captured federal tax target.");
                }
                validateArkansasAccounting();
                var taxableFunding = sources.stream().filter(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING)
                        .map(Income::taxable).filter(Objects::nonNull).reduce(BigDecimal.ZERO, BigDecimal::add);
                arkansasTax = arkansas.restore(stateTax, taxableFunding, versions);
            }
            var federal = new FederalTaxCalculation(agi, taxableSocialSecurity, federalDeduction, federalTaxable, federalTax);
            return new ProjectionYear(index, year, beginning, growth, income, socialSecurity, expenses, cashNeed, withdrawal, rmd,
                    rmdBefore, rmdDuring, excessRmd, retainedBeginning, retainedGrowth, retainedEnding, settlement, ending, snapshots,
                    federal, state == null ? null : state.restore(identities), medicare.restore(), taxFunding, requestedRoth, roth, primaryRoth, spouseRoth,
                    heirTax, estate, primaryAge, restoredSources, arkansasTax, rollovers, beneficiaryObligation,
                    List.copyOf(employerObligations.values()), null, basicEstimate);
        }

        private void validateArkansasAccounting() {
            var funding = sources.stream().filter(s -> s.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING)
                    .map(Income::gross).reduce(BigDecimal.ZERO, BigDecimal::add);
            var conversion = sources.stream().filter(s -> s.kind() == IncomeSourceAttribution.Kind.ROTH_CONVERSION)
                    .map(Income::gross).reduce(BigDecimal.ZERO, BigDecimal::add);
            var retainedDraw = sources.stream().filter(s -> s.kind() == IncomeSourceAttribution.Kind.ORDINARY_WITHDRAWAL
                            && s.account() == null && s.description().equals("Retained household assets"))
                    .map(Income::gross).reduce(BigDecimal.ZERO, BigDecimal::add);
            var accountTotal = balances.stream().map(Balance::endingBalance).reduce(BigDecimal.ZERO, BigDecimal::add);
            var exactSettlement = HouseholdCashSettlement.settleMinimumSufficient(settlement.guaranteedIncome(),
                    settlement.projectedPeriodRmdCash(), settlement.spendingWithdrawal(), settlement.taxFundingWithdrawal(),
                    settlement.ordinaryExpenses(), settlement.medicarePremiums(), settlement.incomeTaxes());
            if (!exactSettlement.equals(settlement)
                    || settlement.guaranteedIncome().compareTo(income) != 0
                    || settlement.projectedPeriodRmdCash().compareTo(rmdDuring) != 0
                    || settlement.taxFundingWithdrawal().compareTo(taxFunding) != 0
                    || settlement.ordinaryExpenses().compareTo(expenses) != 0
                    || settlement.medicarePremiums().compareTo(medicare.total()) != 0
                    || settlement.incomeTaxes().compareTo(federalTax.add(stateTax)) != 0
                    || federalTax.signum() < 0 || stateTax.signum() < 0) {
                throw new IllegalArgumentException("Arkansas retained annual cash settlement does not reconcile.");
            }
            if (funding.compareTo(taxFunding) != 0 || conversion.compareTo(roth) != 0
                    || withdrawal.compareTo(settlement.spendingWithdrawal().add(rmdDuring).add(taxFunding)) != 0) {
                throw new IllegalArgumentException("Arkansas retained withdrawals or conversions do not reconcile.");
            }
            if (balances.stream().anyMatch(b -> b.endingBalance().signum() < 0)
                    || balances.stream().map(Balance::account).distinct().count() != balances.size()
                    || retainedEnding.compareTo(retainedBeginning.add(retainedGrowth).subtract(retainedDraw)
                            .add(settlement.retainedHouseholdSurplus())) != 0
                    || ending.compareTo(accountTotal.add(retainedEnding)) != 0
                    || estate.compareTo(ending.subtract(heirTax)) != 0 || heirTax.signum() < 0) {
                throw new IllegalArgumentException("Arkansas retained balances or estate amounts do not reconcile.");
            }
        }
    }
    private static <T> T at(List<T> values, int index) {
        if (index < 0 || index >= values.size()) throw new IllegalArgumentException("Invalid retained account reference.");
        return values.get(index);
    }
}
