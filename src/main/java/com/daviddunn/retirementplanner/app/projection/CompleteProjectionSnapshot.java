package com.daviddunn.retirementplanner.app.projection;

import com.daviddunn.retirementplanner.domain.tax.PensionNiitPolicy;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxCalculationStatus;

import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.baseline.RetirementPlanSnapshot;
import com.daviddunn.retirementplanner.domain.benefit.BenefitEvaluationContext;
import com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitAdmission;
import com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitEvaluator;
import com.daviddunn.retirementplanner.domain.breakeven.BreakEvenPlanSummary;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.noninvestable.*;
import com.daviddunn.retirementplanner.domain.projection.IndependentTaxProjection;
import com.daviddunn.retirementplanner.domain.projection.FederalRetirementDecision;
import com.daviddunn.retirementplanner.domain.projection.IndependentTaxProjection.FederalScope;
import com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable;
import com.daviddunn.retirementplanner.domain.projection.Projection;
import com.daviddunn.retirementplanner.domain.projection.ArkansasValidationTax;
import com.daviddunn.retirementplanner.domain.projection.EffectiveHouseholdDeathView;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;
import com.daviddunn.retirementplanner.domain.projection.summary.*;
import com.daviddunn.retirementplanner.domain.projection.statistics.ProjectionStatistics;
import com.daviddunn.retirementplanner.persistence.AnalysisSnapshotCodec;
import com.daviddunn.retirementplanner.ui.charts.ProjectionChartModel;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.*;

/** Immutable accepted data. Display restoration constructs detached graphs from certified evidence. */
public record CompleteProjectionSnapshot(int version, UUID id, UUID owner, UUID sourcePlanId, Instant acceptedAt,
        String inputsDocument, String inputDigest, String provenance, RetainedProjectionSnapshot annual,
        List<NonInvestableYear> nonInvestable, Summary summary, BreakEvenPlanSummary people) {
    public static final int VERSION = 1;
    public static final int TAXABLE_SURVIVORSHIP_VERSION = 2;
    public static final int BASIC_ESTIMATED_VERSION = 3;
    public static final int INDEPENDENT_FEDERAL_NIIT_VERSION = 4;
    public static final int FROZEN_INDEPENDENT_FEDERAL_VERSION = 10;
    public static final int FROZEN_ADVANCED_IRA_VERSION = 5;
    public static final int FROZEN_ADVANCED_SEP_SIMPLE_VERSION = 6;
    public static final int FROZEN_ADVANCED_EMPLOYER_VERSION = 7;
    public static final String FROZEN_ADVANCED_EMPLOYER_POLICY = "LEGACY_ADVANCED_FEDERAL_PRETAX_EMPLOYER_FROZEN_RULES_V1";
    public static final int FROZEN_ADVANCED_ROTH_EMPLOYER_VERSION = 8;
    public static final int FROZEN_ADVANCED_BOUNDED_NIIT_VERSION = 9;
    public static final String FROZEN_ADVANCED_BOUNDED_NIIT_POLICY =
            com.daviddunn.retirementplanner.domain.tax.BoundedNiitAuthority.POLICY;
    public static final String FROZEN_ADVANCED_ROTH_EMPLOYER_POLICY =
            "LEGACY_ADVANCED_FEDERAL_DESIGNATED_ROTH_EMPLOYER_FROZEN_RULES_V1";
    public static final String FROZEN_ADVANCED_SEP_SIMPLE_POLICY = "LEGACY_ADVANCED_FEDERAL_SEP_SIMPLE_IRA_FROZEN_RULES_V1";
    public static final String FROZEN_ADVANCED_IRA_POLICY = "LEGACY_ADVANCED_FEDERAL_IRA_SUCCESSION_FROZEN_RULES_V1";
    public static final String INDEPENDENT_FEDERAL_NIIT_POLICY = "INDEPENDENT_STATE_OFF_NIIT_ON_V1";

    private static final String INDEPENDENT_FEDERAL_NO_NIIT_POLICY = "INDEPENDENT_STATE_OFF_NIIT_OFF_V1";
    private static final String INDEPENDENT_ESTIMATOR_POLICY = "INDEPENDENT_ESTIMATOR_NIIT_OFF_V1";
    private static final String ESTIMATOR_NIIT_POLICY = "INDEPENDENT_ESTIMATOR_NIIT_ON_V1";
    public static final String HOUSEHOLD_ESTIMATOR_DISCLOSURE =
            "Planning approximation: one residence, rate, inclusion schedule and annual deduction per household. "
            + "These assumptions and any deduction indexing continue after first death. "
            + "Filing stays joint through the death year, then changes to Single.";
    private static final String INDEPENDENT_MICHIGAN_POLICY = "INDEPENDENT_MICHIGAN_DETAILED_NIIT_OFF_V1";
    private static final String INDEPENDENT_MICHIGAN_NIIT_POLICY = "INDEPENDENT_MICHIGAN_DETAILED_NIIT_ON_V1";
    private static final Set<String> CERTIFIED_GOVERNMENT_RULE_DIGESTS = Set.of(
            "ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2",
            "6b2ab9e9ce09ce101d84b6d9c1128c2f40d1f22ed17f46f6b2df5292560bd0af");

    public record FrozenIndependentTaxInputs(String planDocument,
            com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules governmentRules,
            @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
            com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules niitRules,
            @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
            com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions estimator,
            @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
            FederalScope scope,
            @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
            FrozenSingleLifeRmdTable beneficiaryRules) {

        // Only new requests select a scope. Jackson restores the recorded components directly.
        public FrozenIndependentTaxInputs(String planDocument,
                com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules governmentRules,
                com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules niitRules,
                com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions estimator) {
            this(planDocument, governmentRules, niitRules, estimator,
                    IndependentTaxProjection.forwardScope(executionPlan(restoreInputs(planDocument))).orElse(null));
        }

        private FrozenIndependentTaxInputs(String planDocument,
                com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules governmentRules,
                com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules niitRules,
                com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions estimator,
                FederalScope scope) {
            this(planDocument, governmentRules, niitRules, estimator, scope,
                    scope == null ? null : FrozenSingleLifeRmdTable.captureBundled());
        }

        public int snapshotVersion() {
            return scope == null ? INDEPENDENT_FEDERAL_NIIT_VERSION : FROZEN_INDEPENDENT_FEDERAL_VERSION;
        }

        public FrozenIndependentTaxInputs(String planDocument,
                com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules governmentRules,
                com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules niitRules) {
            this(planDocument, governmentRules, niitRules, null);
        }

        public FrozenIndependentTaxInputs {
            Objects.requireNonNull(planDocument);
            Objects.requireNonNull(governmentRules);
            var inputs = restoreInputs(planDocument);
            if ((scope == null) != (beneficiaryRules == null)
                    || scope != null && (!CERTIFIED_GOVERNMENT_RULE_DIGESTS.contains(governmentRules.sha256())
                            || IndependentTaxProjection.forwardScope(executionPlan(inputs)).orElse(null) != scope)) {
                throw new IllegalArgumentException("Invalid frozen independent federal authority.");
            }
            var policy = Objects.requireNonNull(inputs.getIndependentTaxPolicy());
            if (policy.options().stateMode() == com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode.FIFTY_STATES) {
                IndependentTaxProjection.requireConfiguration(executionPlan(inputs));
                if (!CERTIFIED_GOVERNMENT_RULE_DIGESTS.contains(governmentRules.sha256())) {
                    throw new IllegalArgumentException("Detailed state calculation requires certified government rules.");
                }
            }
            boolean estimated = policy.options().stateMode() == com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode.ESTIMATOR;
            if (estimated != (estimator != null) || estimated &&
                    com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions.readiness(estimator,
                            inputs.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction())
                            != com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions.Readiness.ACCEPTED) {
                throw new IllegalArgumentException("Independent estimator requires frozen accepted assumptions for its residence.");
            }
            if (policy.options().niitMode() == com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.ON) {
                Objects.requireNonNull(niitRules, "NIIT requires verified frozen rules.");
            } else if (niitRules != null) {
                throw new IllegalArgumentException("NIIT off cannot bind NIIT rules.");
            }
        }

        /** V4 state coverage follows the frozen source inventory. V10 binds its scope explicitly. */
        public boolean usesBoundedNiit() {
            return scope == IndependentTaxProjection.FederalScope.BOUNDED
                    || niitRules != null && (estimator != null
                    ? IndependentTaxProjection.usesBoundedEstimatorNiit(plan())
                    : IndependentTaxProjection.usesBoundedDetailedNiit(plan()));
        }

        public static FrozenIndependentTaxInputs decode(String document) {
            try { return JSON.readValue(document, FrozenIndependentTaxInputs.class); }
            catch (java.io.IOException invalid) {
                throw new IllegalArgumentException("Invalid independent tax projection inputs.", invalid);
            }
        }

        public String document() {
            try { return JSON.writeValueAsString(this); }
            catch (java.io.IOException invalid) {
                throw new IllegalArgumentException("Cannot freeze independent tax projection inputs.", invalid);
            }
        }

        public RetirementPlan plan() {
            var plan = executionPlan(restoreInputs(planDocument));
            if (estimator != null) plan.setBasicStateTaxEstimatorAssumptions(estimator);
            return plan;
        }

        public com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult execute() {
            if (scope != null) {
                return ProjectionEngine.projectFrozenIndependentFederal(plan(), governmentRules.rules(), niitRules, beneficiaryRules);
            }
            if (estimator != null) return ProjectionEngine.projectIndependentEstimated(plan(), governmentRules, niitRules);
            return com.daviddunn.retirementplanner.domain.projection.IndependentTaxProjection
                    .executeFrozen(plan(), governmentRules.rules(), niitRules);
        }
    }

    public record FrozenAdvancedIraInputs(String policy, String planDocument,
            com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules governmentRules,
            com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules niitRules,
            com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable beneficiaryRules) {
        public FrozenAdvancedIraInputs {
            var original = restoreInputs(Objects.requireNonNull(planDocument));
            var plan = executionPlan(original);
            boolean sepSimple = ProjectionEngine.hasSepSimpleIra(plan);
            if (!FROZEN_ADVANCED_IRA_POLICY.equals(policy) && !FROZEN_ADVANCED_BOUNDED_NIIT_POLICY.equals(policy)
                    && !(sepSimple && FROZEN_ADVANCED_SEP_SIMPLE_POLICY.equals(policy))
                    && !(!sepSimple && FROZEN_ADVANCED_EMPLOYER_POLICY.equals(policy)
                            && ProjectionEngine.hasPretaxEmployerPlan(plan))
                    && !(FROZEN_ADVANCED_ROTH_EMPLOYER_POLICY.equals(policy) && ProjectionEngine.hasOriginalRothEmployer(plan))) {
                throw new IllegalArgumentException("Unsupported frozen federal IRA policy for the original account inventory.");
            }
            if (original.getFinancialCalculationMode() != FinancialCalculationMode.ADVANCED
                    || original.getIndependentTaxPolicy() != null) {
                throw new IllegalArgumentException("Frozen federal IRA history requires genuine legacy Advanced inputs.");
            }
            // The reviewed full government resource includes federal, RMD, Social Security tax and Medicare rules.
            if (!CERTIFIED_GOVERNMENT_RULE_DIGESTS.contains(Objects.requireNonNull(governmentRules).sha256())) {
                throw new IllegalArgumentException("Unreviewed government rules for frozen federal IRA execution.");
            }
            Objects.requireNonNull(niitRules, "Frozen NIIT rules required.");
            Objects.requireNonNull(beneficiaryRules, "Frozen beneficiary factors required.");
        }

        public static FrozenAdvancedIraInputs decode(String document) {
            try {
                var inputs = JSON.readValue(document, FrozenAdvancedIraInputs.class);
                if (!inputs.document().equals(document)) throw new IllegalArgumentException("Noncanonical frozen federal IRA inputs.");
                return inputs;
            } catch (java.io.IOException invalid) {
                throw new IllegalArgumentException("Invalid frozen federal IRA inputs.", invalid);
            }
        }

        public String document() {
            try { return JSON.writeValueAsString(this); }
            catch (java.io.IOException invalid) { throw new IllegalArgumentException("Cannot freeze federal IRA inputs.", invalid); }
        }

        public RetirementPlan plan() { return executionPlan(restoreInputs(planDocument)); }

        public int snapshotVersion() {
            if (FROZEN_ADVANCED_BOUNDED_NIIT_POLICY.equals(policy)) return FROZEN_ADVANCED_BOUNDED_NIIT_VERSION;
            if (FROZEN_ADVANCED_ROTH_EMPLOYER_POLICY.equals(policy)) return FROZEN_ADVANCED_ROTH_EMPLOYER_VERSION;
            if (FROZEN_ADVANCED_EMPLOYER_POLICY.equals(policy)) return FROZEN_ADVANCED_EMPLOYER_VERSION;
            return FROZEN_ADVANCED_SEP_SIMPLE_POLICY.equals(policy)
                    ? FROZEN_ADVANCED_SEP_SIMPLE_VERSION : FROZEN_ADVANCED_IRA_VERSION;
        }

        public static FrozenAdvancedIraInputs decode(int version, String document) {
            var inputs = decode(document);
            if (inputs.snapshotVersion() != version) {
                throw new IllegalArgumentException("Frozen federal IRA policy does not match the complete snapshot version.");
            }
            return inputs;
        }

        public com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult execute() {
            if (snapshotVersion() == FROZEN_ADVANCED_BOUNDED_NIIT_VERSION) {
                return ProjectionEngine.projectFrozenAdvancedBoundedNiit(plan(), governmentRules.rules(), niitRules,
                        beneficiaryRules);
            }
            if (snapshotVersion() == FROZEN_ADVANCED_ROTH_EMPLOYER_VERSION) {
                return ProjectionEngine.projectFrozenAdvancedRothEmployer(plan(), governmentRules.rules(), niitRules, beneficiaryRules);
            }
            return ProjectionEngine.projectFrozenAdvancedIra(plan(), governmentRules.rules(), niitRules, beneficiaryRules,
                    snapshotVersion() == FROZEN_ADVANCED_SEP_SIMPLE_VERSION,
                    snapshotVersion() == FROZEN_ADVANCED_EMPLOYER_VERSION);
        }
    }

    public static FrozenAdvancedIraInputs freezeAdvancedIra(String planDocument) {
        return freezeAdvancedIra(planDocument, false);
    }

    public static FrozenAdvancedIraInputs freezeAdvancedIra(String planDocument, boolean sepSimple) {
        return freezeAdvancedIra(planDocument, sepSimple, false);
    }

    public static FrozenAdvancedIraInputs freezeAdvancedIra(String planDocument, boolean sepSimple, boolean employer) {
        return freezeAdvancedFederal(planDocument, employer ? FROZEN_ADVANCED_EMPLOYER_POLICY
                : sepSimple ? FROZEN_ADVANCED_SEP_SIMPLE_POLICY : FROZEN_ADVANCED_IRA_POLICY);
    }

    public static FrozenAdvancedIraInputs freezeAdvancedRothEmployer(String planDocument) {
        return freezeAdvancedFederal(planDocument, FROZEN_ADVANCED_ROTH_EMPLOYER_POLICY);
    }

    public static FrozenAdvancedIraInputs freezeAdvancedBoundedNiit(String planDocument) {
        return freezeAdvancedFederal(planDocument, FROZEN_ADVANCED_BOUNDED_NIIT_POLICY);
    }

    private static FrozenAdvancedIraInputs freezeAdvancedFederal(String planDocument, String policy) {
        return new FrozenAdvancedIraInputs(policy, planDocument,
                com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules.captureBundled(),
                com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules.captureBundled(),
                com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable.captureBundled());
    }

    public static CompleteProjectionSnapshot captureFrozenAdvancedIra(UUID owner, FrozenAdvancedIraInputs inputs,
            com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult.Completed completed, Instant acceptedAt) {
        var plan = inputs.plan();
        var projection = completed.projection();
        var document = inputs.document();
        return new CompleteProjectionSnapshot(inputs.snapshotVersion(), UUID.randomUUID(), owner, owner, acceptedAt,
                document, digest(document), frozenAdvancedIraStamp(plan, completed),
                RetainedProjectionSnapshot.captureFederalOnly(completed), basicAssets(plan, projection),
                basicSummary(plan, projection), BreakEvenPlanSummary.from(plan));
    }

    public boolean frozenAdvancedIra() { return version == FROZEN_ADVANCED_IRA_VERSION; }

    public boolean usesFrozenFederalOwnershipForReporting() {
        // Match the verified V4 worker stamp, including its tax options and actual succession decision.
        return independentDetailedSuccession() || independentEstimator() && federalSuccessionApplied()
                || isFrozenAdvancedIraVersion(version) || version == FROZEN_INDEPENDENT_FEDERAL_VERSION
                || version == INDEPENDENT_FEDERAL_NIIT_VERSION
                    && List.of(ProjectionEngine.FEDERAL_ONLY_POLICY, ProjectionEngine.FEDERAL_ONLY_MIXED_IRAS_POLICY,
                            ProjectionEngine.FEDERAL_ONLY_SURVIVOR_CONVERSION_POLICY,
                            ProjectionEngine.FEDERAL_ONLY_ROLLOVER_CONVERSION_POLICY,
                            ProjectionEngine.FEDERAL_ONLY_ROTH_EMPLOYER_POLICY,
                            ProjectionEngine.FEDERAL_ONLY_ROLLOVER_IRAS_POLICY, ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY,
                            ProjectionEngine.FEDERAL_ONLY_403B_POLICY, ProjectionEngine.FEDERAL_ONLY_EXPANDED_EMPLOYER_POLICY)
                        .stream().anyMatch(worker -> provenance.equals(INDEPENDENT_FEDERAL_NO_NIIT_POLICY + "/" + worker
                                + "/" + FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED));
    }

    public java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership>
            frozenFederalOwnershipForReporting(RetirementPlan frozen, java.util.Map<
                    com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.AccountReference,
                    com.daviddunn.retirementplanner.domain.retirementownership.Spousal401kRollover> rollovers) {
        var rules = independentTaxPolicy()
                ? FrozenIndependentTaxInputs.decode(inputsDocument).governmentRules()
                : FrozenAdvancedIraInputs.decode(version, inputsDocument).governmentRules();
        return ProjectionEngine.frozenFederalReportingOwnership(frozen, rules.rules(), rollovers);
    }

    public static boolean isFrozenAdvancedIraVersion(int version) {
        return version == FROZEN_ADVANCED_IRA_VERSION || version == FROZEN_ADVANCED_SEP_SIMPLE_VERSION
                || version == FROZEN_ADVANCED_EMPLOYER_VERSION || version == FROZEN_ADVANCED_ROTH_EMPLOYER_VERSION
                || version == FROZEN_ADVANCED_BOUNDED_NIIT_VERSION;
    }

    private static Projection replayFrozenAdvancedIra(int version, String document, String provenance, RetainedProjectionSnapshot annual,
            List<NonInvestableYear> assets, Summary summary, BreakEvenPlanSummary people) {
        var inputs = FrozenAdvancedIraInputs.decode(version, document);
        var plan = inputs.plan();
        boolean supportedSchema = switch (version) {
            case FROZEN_ADVANCED_EMPLOYER_VERSION -> annual.schemaVersion() == RetainedProjectionSnapshot.FEDERAL_ONLY_EMPLOYER_SCHEMA
                    || annual.schemaVersion() == RetainedProjectionSnapshot.FEDERAL_ONLY_403B_SCHEMA
                    || annual.schemaVersion() == RetainedProjectionSnapshot.FEDERAL_ONLY_EXPANDED_EMPLOYER_SCHEMA;
            case FROZEN_ADVANCED_ROTH_EMPLOYER_VERSION -> annual.schemaVersion() == RetainedProjectionSnapshot.FEDERAL_ONLY_ROTH_EMPLOYER_SCHEMA
                    || annual.schemaVersion() == RetainedProjectionSnapshot.FEDERAL_ONLY_EXPANDED_EMPLOYER_SCHEMA;
            case FROZEN_ADVANCED_BOUNDED_NIIT_VERSION -> RetainedProjectionSnapshot.isFederalOnlySchema(annual.schemaVersion());
            default -> annual.schemaVersion() == RetainedProjectionSnapshot.FEDERAL_ONLY_SCHEMA;
        };
        if (!supportedSchema
                || !(inputs.execute() instanceof com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult.Completed completed)
                || version == FROZEN_ADVANCED_IRA_VERSION && completed.federalOnly().retirementDecision().status()
                        != com.daviddunn.retirementplanner.domain.projection.FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED
                || !frozenAdvancedIraStamp(plan, completed).equals(provenance)
                || !RetainedProjectionSnapshot.captureFederalOnly(completed).equals(annual)) {
            throw new IllegalArgumentException("Frozen federal IRA history differs from Advanced replay.");
        }
        var projection = completed.projection();
        if (!basicAssets(plan, projection).equals(assets) || !basicSummary(plan, projection).equals(summary)
                || !BreakEvenPlanSummary.from(plan).equals(people)) {
            throw new IllegalArgumentException("Frozen federal IRA reporting differs from Advanced replay.");
        }
        return projection;
    }

    private static String frozenAdvancedIraStamp(RetirementPlan plan,
            com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult.Completed completed) {
        return federalOnlyStamp(plan, completed)
                + (ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(plan) ? OWNER_ACCESSIBLE_SUCCESSOR_STAMP : "");
    }

    public static boolean isIndependentVersion(int version) {
        return version == INDEPENDENT_FEDERAL_NIIT_VERSION || version == FROZEN_INDEPENDENT_FEDERAL_VERSION;
    }

    public boolean independentTaxPolicy() {
        return isIndependentVersion(version);
    }

    public boolean independentFederalNiit() {
        return version == FROZEN_INDEPENDENT_FEDERAL_VERSION
                || independentTaxPolicy() && provenance.startsWith(INDEPENDENT_FEDERAL_NIIT_POLICY + "/");
    }

    public boolean independentEstimator() {
        return independentTaxPolicy() && (provenance.equals(INDEPENDENT_ESTIMATOR_POLICY)
                || provenance.equals(ESTIMATOR_NIIT_POLICY));
    }

    private static boolean hasFundedBrokerage(RetirementPlanSnapshot plan) {
        return plan.getAccountPortfolio().getAccounts().stream().anyMatch(account ->
                account.getType() == com.daviddunn.retirementplanner.domain.model.AccountType.BROKERAGE
                        && account.getCurrentBalance().signum() > 0);
    }

    public static final String PENSION_NIIT_DISCLOSURE = "Ordinary pension and survivor payments are modeled as taxable income "
            + "in MAGI and excluded from investment income. Pension qualification has not been verified.";

    private static String pensionDisclosure(RetirementPlanSnapshot inputs) {
        return PensionNiitPolicy.applies(inputs.getIndependentTaxPolicy()) && PensionNiitPolicy.configured(inputs.getHousehold())
                ? " | " + PENSION_NIIT_DISCLOSURE : "";
    }

    public String independentTaxDisclosure() {
        if (!independentTaxPolicy()) return "";
        if (independentEstimator()) {
            var review = annual.years().getFirst().basicEstimate().estimate().assumptions();
            var inputs = restoreInputs();
            String disclosure = "State income tax: ESTIMATOR | " + review.jurisdiction().displayName()
                    + (inputs.getHousehold().hasSpouse() ? " | Household rate: "
                            + review.planningRate().stripTrailingZeros().toPlainString() + "%" : "")
                    + (provenance.equals(ESTIMATOR_NIIT_POLICY) ? " | NIIT: CALCULATED" : " | NIIT: Not Modeled");
            if (annual.years().getFirst().sources().stream()
                    .anyMatch(source -> source.niit() != null && source.niit().boundedExclusions() != null)) {
                disclosure += " (limited scope) | Unclassified taxable cash and retained surplus growth are excluded"
                        + " from taxable income, MAGI and NIIT.";
            }
            if (hasFundedBrokerage(inputs)) {
                disclosure += " | Brokerage basis is unknown. Income and gains from Brokerage are excluded."
                        + " Actual taxes, MAGI and Medicare premiums may differ.";
            }
            return disclosure + pensionDisclosure(inputs);
        }
        if (federalOnly()) return independentFederalNiit() ? "State income tax: OFF | NIIT: CALCULATED" + pensionDisclosure(restoreInputs())
                : "State income tax: OFF | NIIT: Not Modeled";
        var inputs = restoreInputs();
        boolean modeled = inputs.getIndependentTaxPolicy().options().niitMode()
                == com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.ON;
        var residence = annual.years().getFirst().state().jurisdiction();
        String disclosure = "State income tax: Detailed State Calculations | " + residence.displayName() + " | NIIT: "
                + (modeled ? "CALCULATED" : "Not Modeled");
        if (modeled) {
            boolean bounded = annual.years().getFirst().sources().stream()
                    .anyMatch(source -> source.niit() != null && source.niit().boundedExclusions() != null);
            disclosure += bounded ? " (limited scope)" : " (strict)";
            if (bounded) {
                if (hasFundedBrokerage(inputs)) {
                    disclosure += " | Brokerage basis is unknown. Withdrawals are gross proceeds. Gains may be taxable.";
                }
                disclosure += " | Excluded investment income and unclassified cash or retained growth can affect "
                        + "federal and state tax, MAGI, NIIT, Medicare and IRMAA.";
            }
        }
        if (independentDetailedSuccession() && annual.years().getFirst().state().michigan() != null) {
            disclosure += " | Unverified successor distributions receive no Michigan retirement deduction."
                    + " Original accounts are assessed separately.";
        }
        if (!modeled && hasFundedBrokerage(inputs)) {
            return disclosure + " | Brokerage basis is unknown. Unmodeled income and gains are excluded."
                    + " Actual federal and " + residence.displayName() + " tax and MAGI may differ. NIIT may apply.";
        }
        return disclosure + pensionDisclosure(inputs);
    }

    public static CompleteProjectionSnapshot captureIndependentTaxPolicy(UUID owner, FrozenIndependentTaxInputs inputs,
            com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult.Completed completed, Instant acceptedAt) {
        var plan = inputs.plan();
        var projection = completed.projection();
        var document = inputs.document();
        return new CompleteProjectionSnapshot(inputs.snapshotVersion(), UUID.randomUUID(), owner, owner,
                acceptedAt, document, digest(document), independentProvenance(inputs, completed),
                captureIndependentAnnual(inputs, completed), basicAssets(plan, projection),
                basicSummary(plan, projection), BreakEvenPlanSummary.from(plan));
    }

    private static String independentProvenance(FrozenIndependentTaxInputs inputs,
            com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult.Completed completed) {
        if (inputs.estimator() != null) return inputs.niitRules() == null ? INDEPENDENT_ESTIMATOR_POLICY : ESTIMATOR_NIIT_POLICY;
        var plan = inputs.plan();
        var policy = plan.getIndependentTaxPolicy();
        if (policy.detailedRequested()) {
            var residence = plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction();
            if (residence == StateTaxJurisdiction.MI) {
                return policy.detailedWithoutNiit() ? INDEPENDENT_MICHIGAN_POLICY : INDEPENDENT_MICHIGAN_NIIT_POLICY;
            }
            return "INDEPENDENT_" + residence.name() + "_DETAILED_NIIT_" + policy.options().niitMode() + "_V1";
        }
        var evidence = Objects.requireNonNull(completed.federalOnly());
        boolean niit = inputs.niitRules() != null;
        if (evidence.modelsNiit() != niit) throw new IllegalArgumentException("Independent federal NIIT evidence differs from its policy.");
        if (inputs.scope() != null) {
            return "INDEPENDENT_STATE_OFF_NIIT_ON_V2/" + inputs.scope()
                    + "/" + evidence.executionPolicy() + "/" + evidence.retirementDecision().status()
                    + (ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(inputs.plan())
                            ? OWNER_ACCESSIBLE_SUCCESSOR_STAMP : "");
        }
        return (niit ? INDEPENDENT_FEDERAL_NIIT_POLICY : INDEPENDENT_FEDERAL_NO_NIIT_POLICY)
                + "/" + evidence.executionPolicy() + "/" + evidence.retirementDecision().status();
    }

    private static RetainedProjectionSnapshot captureIndependentAnnual(FrozenIndependentTaxInputs inputs,
            com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult.Completed completed) {
        if (inputs.estimator() != null) {
            boolean bounded = inputs.usesBoundedNiit();
            if (completed.completedYears().stream().anyMatch(year -> year.basicEstimatedStateTax().isEmpty()
                    || year.getIncomeSources().stream().flatMap(source -> source.niit().stream())
                            .anyMatch(receipt -> (receipt.boundedExclusions() != null) != bounded)
                    || year.getIncomeSources().stream().anyMatch(source -> source.calculationMode().isPresent())
                    || year.getIncomeSources().stream().filter(source -> source.niit().isPresent()).count()
                            != (inputs.niitRules() == null ? 0 : 1))) {
                throw new IllegalArgumentException("Estimator evidence differs from the frozen tax selection.");
            }
            return RetainedProjectionSnapshot.captureIndependentEstimated(completed);
        }
        if (inputs.plan().getIndependentTaxPolicy().options().stateMode()
                == com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode.OFF) {
            if (inputs.niitRules() == null && completed.completedYears().stream().flatMap(year -> year.getIncomeSources().stream())
                    .anyMatch(source -> source.niit().isPresent() || source.calculationMode().isPresent()))
                throw new IllegalArgumentException("Independent federal NIIT-off evidence contains incompatible receipts.");
            return RetainedProjectionSnapshot.captureFederalOnly(completed);
        }
        var expected = inputs.plan().getPlanningAssumptions().getStateTaxAssumptions();
        boolean bounded = inputs.usesBoundedNiit();
        if (completed.federalOnly() != null || completed.completedYears().stream().anyMatch(year ->
                year.stateTaxCalculation().map(state -> state.jurisdiction() != expected.jurisdiction()
                        || state.calculationMethod() != expected.calculationMethod()
                        || state.calculationStatus() != StateTaxCalculationStatus.CALCULATED
                        || state.incomeTax().compareTo(year.getStateIncomeTax()) != 0).orElse(true)
                || year.getIncomeSources().stream().flatMap(source -> source.niit().stream())
                        .anyMatch(receipt -> (receipt.boundedExclusions() != null) != bounded)
                || year.getIncomeSources().stream().anyMatch(source -> source.calculationMode().isPresent())
                || year.getIncomeSources().stream().filter(source -> source.niit().isPresent()).count()
                        != (inputs.niitRules() == null ? 0 : 1))) {
            throw new IllegalArgumentException("Invalid detailed independent annual evidence.");
        }
        var retirement = com.daviddunn.retirementplanner.domain.projection.DetailedRetirementProfile.select(inputs.plan());
        if (retirement.isPresent()) {
            return switch (retirement.get()) {
                case ORDINARY_SEP -> RetainedProjectionSnapshot.capture(completed.projection());
                case IRA_SUCCESSION, DIRECT_IRA ->
                        RetainedProjectionSnapshot.captureSpousalSuccessorOrdinary(completed.projection());
                case DIRECT_IRA_DEATH_YEAR -> RetainedProjectionSnapshot.captureSpousalIraDeathYear(completed.projection());
                case EXPANDED_SUCCESSION, SCHEDULED_ORIGINAL_ROTH_IRA ->
                        RetainedProjectionSnapshot.captureDetailedRetirement(completed);
            };
        }
        return RetainedProjectionSnapshot.capture(completed.projection());
    }

    private static Projection replayIndependentTaxPolicy(int version, String document, String provenance,
            RetainedProjectionSnapshot annual, List<NonInvestableYear> assets, Summary summary, BreakEvenPlanSummary people) {
        var inputs = FrozenIndependentTaxInputs.decode(document);
        if (inputs.snapshotVersion() != version || !inputs.document().equals(document)
                || !(inputs.execute() instanceof com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult.Completed completed)
                || !independentProvenance(inputs, completed).equals(provenance)
                || !captureIndependentAnnual(inputs, completed).equals(annual)) {
            throw new IllegalArgumentException("Independent tax projection differs from frozen economic replay.");
        }
        var projection = completed.projection();
        var plan = inputs.plan();
        if (!basicAssets(plan, projection).equals(assets) || !basicSummary(plan, projection).equals(summary)
                || !BreakEvenPlanSummary.from(plan).equals(people)) {
            throw new IllegalArgumentException("Independent tax projection reporting differs from frozen replay.");
        }
        return projection;
    }
    private static final String BASIC_POLICY = com.daviddunn.retirementplanner.domain.tax.BasicStateTaxEstimator.POLICY;
    private static final ObjectMapper JSON = new ObjectMapper(com.fasterxml.jackson.core.JsonFactory.builder()
            .streamReadConstraints(com.fasterxml.jackson.core.StreamReadConstraints.builder()
                    .maxNumberLength(4096).maxNestingDepth(80).maxStringLength(256000).build())
            .enable(com.fasterxml.jackson.core.StreamReadFeature.STRICT_DUPLICATE_DETECTION).build()).registerModule(new JavaTimeModule())
            .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    public CompleteProjectionSnapshot {
        if (version != VERSION && version != TAXABLE_SURVIVORSHIP_VERSION && version != BASIC_ESTIMATED_VERSION && !isIndependentVersion(version) && !isFrozenAdvancedIraVersion(version))
            throw new IllegalArgumentException("Unsupported complete projection schema.");
        Objects.requireNonNull(id); Objects.requireNonNull(owner); Objects.requireNonNull(sourcePlanId); Objects.requireNonNull(acceptedAt);
        Objects.requireNonNull(inputsDocument); Objects.requireNonNull(inputDigest); Objects.requireNonNull(provenance);
        Objects.requireNonNull(annual); Objects.requireNonNull(summary); Objects.requireNonNull(people);
        nonInvestable = List.copyOf(nonInvestable);
        if (inputsDocument.length() > 256_000 || annual.years().isEmpty() || annual.years().size() > 1000
                || annual.accounts().size() > 1000 || nonInvestable.size() != annual.years().size())
            throw new IllegalArgumentException("Incomplete or oversized projection context.");
        if (!digest(inputsDocument).equals(inputDigest)) throw new IllegalArgumentException("Projection input digest mismatch.");
        if (version != FROZEN_ADVANCED_BOUNDED_NIIT_VERSION && version != FROZEN_INDEPENDENT_FEDERAL_VERSION
                && version != INDEPENDENT_FEDERAL_NIIT_VERSION
                && annual.years().stream()
                .flatMap(year -> year.sources().stream()).anyMatch(source -> source.niit() != null
                        && source.niit().boundedExclusions() != null)) {
            throw new IllegalArgumentException("Bounded NIIT evidence requires its frozen execution authority.");
        }
        if (version != INDEPENDENT_FEDERAL_NIIT_VERSION
                && (annual.schemaVersion() == RetainedProjectionSnapshot.DETAILED_RETIREMENT_SCHEMA
                    || (annual.schemaVersion() == RetainedProjectionSnapshot.SCHEMA
                        || annual.schemaVersion() == RetainedProjectionSnapshot.AVAILABILITY_SCHEMA)
                        && annual.accounts().stream().anyMatch(account -> account.type() == AccountType.SEP_IRA))) {
            throw new IllegalArgumentException("Detailed retirement evidence requires V4 replay.");
        }
        if (isIndependentVersion(version)) {
            replayIndependentTaxPolicy(version, inputsDocument, provenance, annual, nonInvestable, summary, people);
        } else if (isFrozenAdvancedIraVersion(version)) {
            replayFrozenAdvancedIra(version, inputsDocument, provenance, annual, nonInvestable, summary, people);
        } else if (version == BASIC_ESTIMATED_VERSION) {
            if (!BASIC_POLICY.equals(provenance) || annual.schemaVersion() != RetainedProjectionSnapshot.BASIC_ESTIMATED_SCHEMA)
                throw new IllegalArgumentException("Basic estimated complete history requires matching policy and annual schema.");
            replayBasic(inputsDocument, inputDigest, annual, nonInvestable, summary, people);
        } else {
        if (annual.schemaVersion() == RetainedProjectionSnapshot.BASIC_ESTIMATED_SCHEMA || provenance.contains(BASIC_POLICY))
            throw new IllegalArgumentException("Accepted Basic estimated history requires certified live projection replay.");
        boolean federalOnly = RetainedProjectionSnapshot.isFederalOnlySchema(annual.schemaVersion());
        boolean ownerAccessible = usesOwnerAccessibleSuccessors(provenance);
        if (ownerAccessible && (!ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(executionPlan(restoreInputs(inputsDocument)))
                || !(federalOnly || SpousalInheritancePlanningEvidence.applied(annual) || annual.rothSuccession() != null))) {
            throw new IllegalArgumentException("Owner-accessible successor policy requires compatible frozen succession evidence.");
        }
        if (federalOnly) {
            var frozen = executionPlan(restoreInputs(inputsDocument));
            var projection = replayFederalOnly(frozen, annual, provenance);
            var assets = new com.daviddunn.retirementplanner.domain.noninvestable.NonInvestableAssetProjectionService()
                    .project(frozen.getNonInvestableAssets(), projection.getStartYear(), projection.getEndYear())
                    .stream().map(NonInvestableYear::capture).toList();
            var summaries = new com.daviddunn.retirementplanner.domain.projection.summary.ProjectionSummaryService(
                    new com.daviddunn.retirementplanner.domain.projection.statistics.ProjectionStatisticsService(),
                    new com.daviddunn.retirementplanner.domain.projection.summary.IncomeSummaryService());
            if (!assets.equals(nonInvestable) || !Summary.capture(summaries.summarize(frozen, projection)).equals(summary)
                    || !BreakEvenPlanSummary.from(frozen).equals(people)) {
                throw new IllegalArgumentException("Federal-only projection reporting differs from independent replay.");
            }
        } else if (provenance.startsWith(OFF_KEY)) {
            throw new IllegalArgumentException("Federal-only policy requires its retained schema.");
        }
        String baseProvenance = ownerAccessible
                ? provenance.substring(0, provenance.length() - OWNER_ACCESSIBLE_SUCCESSOR_STAMP.length()) : provenance;
        boolean authorizedFunding = !federalOnly && usesAuthorizedSurvivorFunding(annual, baseProvenance);
        boolean versionedRoth = !federalOnly && validateRothScheduling(inputsDocument, annual, provenance);
        boolean federalIra = annual.schemaVersion() == RetainedProjectionSnapshot.FEDERAL_TRADITIONAL_IRA_SCHEMA;
        validateFederalExecution(inputsDocument, baseProvenance, federalIra);
        if (!federalOnly) SpousalInheritancePlanningEvidence.validate(inputsDocument, annual, baseProvenance);
        String calculationProvenance = SpousalInheritancePlanningEvidence.calculationProvenance(baseProvenance);
        if (!federalOnly) {
            ConditionalBenefitExecutionSemantics.validate(inputsDocument,annual,calculationProvenance);
            ContractualPremiumExecutionSemantics.validate(inputsDocument,annual,calculationProvenance);
        }
        if (annual.arkansas() != null) {
            var frozen = restoreInputs(inputsDocument);
            validateArkansasInputs(frozen, annual);
            validateArkansasLifePrincipal(frozen, annual, calculationProvenance);
            boolean regularOnly = annual.arkansas().hasRegularTaxOnlyPolicy();
            if (regularOnly != frozen.getPlanningAssumptions().getStateTaxAssumptions().usesArkansasRegularTaxOnly()
                    || regularOnly && (!hasArkansasProductionStamp(calculationProvenance)
                        || frozen.getFinancialCalculationMode() == FinancialCalculationMode.ADVANCED)) {
                throw new IllegalArgumentException("Arkansas low-income modeling policy differs from the frozen inputs or route.");
            }
            if (hasArkansasProductionStamp(calculationProvenance) && frozen.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction()
                    != com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AR) {
                throw new IllegalArgumentException("Arkansas production provenance requires Arkansas inputs.");
            }
        }
        for (int i = 0; i < annual.years().size(); i++) {
            if (nonInvestable.get(i).year() != annual.years().get(i).year()
                    || (i > 0 && annual.years().get(i).year() != annual.years().get(i - 1).year() + 1))
                throw new IllegalArgumentException("Projection year mismatch.");
        }
        int rothMarker = provenance.indexOf(ROTH_INHERITANCE_KEY);
        if (!federalOnly && annual.rothSuccession() != null) {
            var expected = rothSuccessionStamp(annual);
            int end = rothMarker + expected.length();
            if (rothMarker < 0 || !provenance.startsWith(expected, rothMarker)
                    || end < provenance.length() && provenance.charAt(end) != ';'
                    || rothMarker != provenance.lastIndexOf(ROTH_INHERITANCE_KEY)) {
                throw new IllegalArgumentException("Missing or mismatched Roth succession provenance.");
            }
            replayRothSuccession(inputsDocument, annual, authorizedFunding, ownerAccessible);
        } else if (rothMarker >= 0) {
            throw new IllegalArgumentException("Roth succession provenance requires its retained schema.");
        } else if (federalIra) {
            replayFederalTraditionalIra(inputsDocument, annual, ownerAccessible);
        } else if (!federalOnly && (versionedRoth || SpousalInheritancePlanningEvidence.applied(annual))) {
            validateSpousalIraRmd(inputsDocument, annual, versionedRoth, authorizedFunding, ownerAccessible);
        }
        if (version == TAXABLE_SURVIVORSHIP_VERSION || hasTaxableSuccession(annual)) {
            validateTaxableSuccession(restoreInputs(inputsDocument), annual);
        }
        }
    }

    public boolean basicEstimated() {
        return version == BASIC_ESTIMATED_VERSION;
    }

    public BasicEstimatedProjectionInputs basicInputs() {
        if (!basicEstimated()) throw new IllegalStateException("This snapshot does not use Basic estimated inputs.");
        return BasicEstimatedProjectionInputs.restore(inputsDocument, inputDigest);
    }

    public String planDocument() {
        if (independentTaxPolicy()) return FrozenIndependentTaxInputs.decode(inputsDocument).planDocument();
        if (isFrozenAdvancedIraVersion(version)) return FrozenAdvancedIraInputs.decode(inputsDocument).planDocument();
        return basicEstimated() ? basicInputs().planDocument() : inputsDocument;
    }

    public static CompleteProjectionSnapshot captureBasicEstimated(UUID owner, BasicEstimatedProjectionInputs inputs,
            Projection projection, Instant acceptedAt) {
        var plan = inputs.executionPlan();
        var document = inputs.document();
        return new CompleteProjectionSnapshot(BASIC_ESTIMATED_VERSION, UUID.randomUUID(), owner, owner, acceptedAt,
                document, digest(document), BASIC_POLICY, RetainedProjectionSnapshot.captureBasicEstimated(projection),
                basicAssets(plan, projection), basicSummary(plan, projection), BreakEvenPlanSummary.from(plan));
    }

    private static Projection replayBasic(String document, String digest, RetainedProjectionSnapshot annual,
            List<NonInvestableYear> assets, Summary summary, BreakEvenPlanSummary people) {
        var frozen = BasicEstimatedProjectionInputs.restore(document, digest);
        if (!(frozen.execute() instanceof com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult.Completed completed))
            throw new IllegalArgumentException("Basic estimated economic replay did not complete.");
        var projection = completed.projection();
        var plan = frozen.executionPlan();
        if (!RetainedProjectionSnapshot.captureBasicEstimated(projection).equals(annual)
                || !basicAssets(plan, projection).equals(assets) || !basicSummary(plan, projection).equals(summary)
                || !BreakEvenPlanSummary.from(plan).equals(people))
            throw new IllegalArgumentException("Basic estimated history differs from independent economic replay.");
        return projection;
    }

    private static List<NonInvestableYear> basicAssets(RetirementPlan plan, Projection projection) {
        return new NonInvestableAssetProjectionService().project(plan.getNonInvestableAssets(),
                projection.getStartYear(), projection.getEndYear()).stream().map(NonInvestableYear::capture).toList();
    }

    private static Summary basicSummary(RetirementPlan plan, Projection projection) {
        return Summary.capture(new ProjectionSummaryService(
                new com.daviddunn.retirementplanner.domain.projection.statistics.ProjectionStatisticsService(),
                new IncomeSummaryService()).summarize(plan, projection));
    }

    private static final String OWNER_ACCESS_KEY = "; owner-accessible-successors=";
    public static final String OWNER_ACCESSIBLE_SUCCESSOR_STAMP = OWNER_ACCESS_KEY + "V1";

    private static boolean usesOwnerAccessibleSuccessors(String provenance) {
        int offset = provenance.indexOf(OWNER_ACCESS_KEY);
        if (offset < 0) return false;
        if (!provenance.substring(offset).equals(OWNER_ACCESSIBLE_SUCCESSOR_STAMP)) {
            throw new IllegalArgumentException("Unsupported or malformed successor ordinary access policy.");
        }
        return true;
    }

    /** Recorded suffix only. V4 binds its access decision through the frozen inputs instead. */
    public boolean hasOwnerAccessibleSuccessors() {
        return usesOwnerAccessibleSuccessors(provenance);
    }

    public boolean appliesOwnerAccessibleSuccessors() {
        return hasOwnerAccessibleSuccessors()
                || version == INDEPENDENT_FEDERAL_NIIT_VERSION && !independentFederalNiit()
                    && usesFrozenFederalOwnershipForReporting()
                    && ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(restoreExecutionPlan());
    }

    private static final String OFF_KEY = "federal-only=";
    @com.fasterxml.jackson.annotation.JsonIgnore
    public boolean appliesTaxableSurvivorship() {
        return version == TAXABLE_SURVIVORSHIP_VERSION || hasTaxableSuccession(annual);
    }

    public String taxableSurvivorshipDisclosure() {
        if (independentTaxPolicy() && (federalOnly() || independentEstimator()) && !hasTaxableSuccession(annual)) {
            return "Taxable/cash survivorship: no transfer recorded";
        }
        return "Taxable/cash survivorship: " + (appliesTaxableSurvivorship() ? "V1" : "Legacy (not modeled)");
    }

    private static boolean hasTaxableSuccession(RetainedProjectionSnapshot annual) {
        return annual.years().stream().flatMap(year -> year.balances().stream())
                .anyMatch(balance -> balance.taxableSuccession() != null);
    }

    private static void validateTaxableSuccession(RetirementPlanSnapshot inputs, RetainedProjectionSnapshot annual) {
        var deaths = EffectiveHouseholdDeathView.resolve(inputs.getHousehold(),
                inputs.getPlanningAssumptions().getDeathScenarioAssumptions(), Optional.empty());
        for (var year : annual.years()) {
            var authority = com.daviddunn.retirementplanner.domain.projection.TaxableAccountSuccession.resolve(deaths, year.year());
            for (var balance : year.balances()) {
                var account = annual.accounts().get(balance.account());
                var expected = authority != null && authority.appliesTo(account.type(), account.owner()) ? authority : null;
                if (!Objects.equals(expected, balance.taxableSuccession())) {
                    throw new IllegalArgumentException("Taxable survivor ownership differs from the frozen death chronology.");
                }
            }
        }
        var originals = inputs.getAccountPortfolio().getAccounts();
        for (int index = 0; index < originals.size(); index++) {
            var original = originals.get(index);
            if (original.getType().requiresIndividualOwnership()) continue;
            if (index >= annual.accounts().size()) {
                throw new IllegalArgumentException("Taxable survivor account has no original occurrence.");
            }
            var retained = annual.accounts().get(index);
            if (original.getType() != retained.type() || original.getOwnership() != retained.owner()
                    || !original.getName().equals(retained.name())
                    || original.getCurrentBalance().compareTo(retained.currentBalance()) != 0) {
                throw new IllegalArgumentException("Taxable survivor account differs from its frozen occurrence.");
            }
            for (var year : annual.years()) {
                final int occurrence = index;
                if (year.balances().stream().noneMatch(balance -> balance.account() == occurrence)) {
                    throw new IllegalArgumentException("Taxable survivor account is missing an annual balance.");
                }
            }
        }
    }

    private static ProjectionEngine historicalEngine(RetainedProjectionSnapshot annual, boolean authorizedFunding,
            boolean ownerAccessible) {
        var engine = !hasTaxableSuccession(annual) ? ProjectionEngine.forLegacyTaxableOwnership(authorizedFunding)
                : authorizedFunding ? ProjectionEngine.forAuthorizedSurvivorFunding() : new ProjectionEngine();
        return ownerAccessible ? engine.withOwnerAccessibleSuccessors() : engine;
    }

    public static String federalOnlyStamp(RetirementPlan plan,
            com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult.Completed result) {
        var evidence = Objects.requireNonNull(result.federalOnly());
        var decision = evidence.retirementDecision();
        String scheduleStamp = "";
        if (ProjectionEngine.FEDERAL_ONLY_SURVIVOR_CONVERSION_POLICY.equals(evidence.executionPolicy())
                || ProjectionEngine.FEDERAL_ONLY_ROLLOVER_CONVERSION_POLICY.equals(evidence.executionPolicy())
                || (decision.status() == FederalRetirementDecision.Status.NO_FEDERAL_SUCCESSION_REQUIRED
                    || ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY.equals(evidence.executionPolicy())
                    || ProjectionEngine.FEDERAL_ONLY_403B_POLICY.equals(evidence.executionPolicy())
                    || ProjectionEngine.FEDERAL_ONLY_ROTH_EMPLOYER_POLICY.equals(evidence.executionPolicy())
                    || ProjectionEngine.FEDERAL_ONLY_EXPANDED_EMPLOYER_POLICY.equals(evidence.executionPolicy()))
                    && com.daviddunn.retirementplanner.domain.roth.RothConversionRequest.usesVersionedExecution(
                            plan.getRothConversionRequest())) {
            var request = plan.getRothConversionRequest();
            scheduleStamp = "/" + request.getScheduling().rmdSchedulingPolicy() + "/" + request.getSourcePolicy();
        }
        return OFF_KEY + evidence.executionPolicy() + "/" + plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction().name()
                + "/" + evidence.configuredMode() + "/" + evidence.modelsNiit() + "/" + decision.status()
                + "/" + decision.election() + "/" + decision.deathYearMinimumPolicy() + scheduleStamp;
    }

    /** A failed comparison, never an alternate way to accept retained evidence. */
    public static final class FederalMedicareMismatch extends IllegalArgumentException {
        private FederalMedicareMismatch() {
            super("Federal-only history differs from independent replay in Medicare MAGI.");
        }
    }

    private static com.daviddunn.retirementplanner.domain.projection.Projection replayFederalOnly(
            RetirementPlan frozen, RetainedProjectionSnapshot annual, String provenance) {
        boolean ownerAccessible = usesOwnerAccessibleSuccessors(provenance);
        var outcome = historicalEngine(annual, false, ownerAccessible).projectFederalOnly(frozen);
        if (!(outcome instanceof com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult.Completed completed)) {
            throw new IllegalArgumentException("Federal-only replay did not complete.");
        }
        if (!(federalOnlyStamp(frozen, completed) + (ownerAccessible ? OWNER_ACCESSIBLE_SUCCESSOR_STAMP : "")).equals(provenance)) {
            throw new IllegalArgumentException("Federal-only execution policy differs from independent replay.");
        }
        var replayed = RetainedProjectionSnapshot.captureFederalOnly(completed);
        if (!replayed.equals(annual)) {
            // Identify a known incompatibility without asserting it is the only difference.
            if (replayed.years().size() == annual.years().size()) {
                for (int i = 0; i < annual.years().size(); i++) {
                    if (!Objects.equals(replayed.years().get(i).medicare().magi(), annual.years().get(i).medicare().magi())) {
                        throw new FederalMedicareMismatch();
                    }
                }
            }
            throw new IllegalArgumentException("Federal-only history differs from independent replay.");
        }
        return completed.projection();
    }

    public boolean federalOnly() {
        return RetainedProjectionSnapshot.isFederalOnlySchema(annual.schemaVersion());
    }

    private static final String ROTH_INHERITANCE_KEY = "; roth-inheritance=";
    static final String FEDERAL_EXECUTION_KEY = "; federal-execution=";

    public static String federalTraditionalIraStamp(RetirementPlan plan) {
        var decision = new ProjectionEngine().federalRetirementDecision(plan);
        com.daviddunn.retirementplanner.domain.projection.FederalRetirementIntegration.requireFloridaBasic(plan, decision);
        return FEDERAL_EXECUTION_KEY
                + com.daviddunn.retirementplanner.domain.projection.FederalRetirementIntegration.PROFILE
                + "/" + decision.election().name()
                + "/" + (decision.deathYearMinimumPolicy() ? "DEATH-YEAR-AND-SUCCESSOR" : "SUCCESSOR")
                + "/" + com.daviddunn.retirementplanner.domain.projection.FederalRetirementIntegration.FUNDING;
    }

    private static void validateFederalExecution(String inputs, String provenance, boolean federalIra) {
        int marker = provenance.indexOf(FEDERAL_EXECUTION_KEY);
        if (!federalIra && marker < 0) return;
        if (!federalIra || marker < 0 || marker != provenance.lastIndexOf(FEDERAL_EXECUTION_KEY)
                || !provenance.substring(marker).equals(federalTraditionalIraStamp(executionPlan(restoreInputs(inputs))))) {
            throw new IllegalArgumentException("Missing or mismatched federal retirement execution evidence.");
        }
    }

    private static com.daviddunn.retirementplanner.domain.projection.Projection replayFederalTraditionalIra(
            String inputs, RetainedProjectionSnapshot annual, boolean ownerAccessible) {
        var outcome = historicalEngine(annual, false, ownerAccessible).projectFederalTraditionalIra(executionPlan(restoreInputs(inputs)));
        if (outcome instanceof com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult.Completed completed
                && RetainedProjectionSnapshot.captureFederalTraditionalIra(completed.projection()).equals(annual)) {
            return completed.projection();
        }
        throw new IllegalArgumentException("Federal Traditional IRA history differs from independent replay.");
    }

    public String federalRetirementProfile() {
        return annual.schemaVersion() == RetainedProjectionSnapshot.FEDERAL_TRADITIONAL_IRA_SCHEMA
                ? com.daviddunn.retirementplanner.domain.projection.FederalRetirementIntegration.PROFILE : "";
    }
    private static final String SURVIVOR_FUNDING_KEY = "; survivor-funding=";
    private static final String SURVIVOR_FUNDING_POLICY = "FL-BASIC-AUTHORIZED-SURVIVOR-FUNDING-V1";

    public static String authorizedSurvivorFundingStamp(RetainedProjectionSnapshot annual) {
        if (annual.rothSuccession() != null) {
            return "NONE".equals(annual.rothSuccession().traditionalPolicy())
                    ? "" : SURVIVOR_FUNDING_KEY + SURVIVOR_FUNDING_POLICY;
        }
        return switch (annual.schemaVersion()) {
            case RetainedProjectionSnapshot.SPOUSAL_SUCCESSOR_ORDINARY_SCHEMA,
                 RetainedProjectionSnapshot.SPOUSAL_DEATH_YEAR_IRA_SCHEMA,
                 RetainedProjectionSnapshot.SPOUSAL_POST_RBD_401K_SCHEMA,
                 RetainedProjectionSnapshot.SPOUSAL_POST_RBD_401K_OWNER_SCHEMA,
                 RetainedProjectionSnapshot.SPOUSAL_ORIGINAL_ROLLOVER_IRA_SCHEMA,
                 RetainedProjectionSnapshot.SPOUSAL_COMBINED_IRA_401K_SCHEMA ->
                    SURVIVOR_FUNDING_KEY + SURVIVOR_FUNDING_POLICY;
            default -> "";
        };
    }

    static boolean usesAuthorizedSurvivorFunding(RetainedProjectionSnapshot annual, String provenance) {
        int marker = provenance.indexOf(SURVIVOR_FUNDING_KEY);
        if (marker < 0) return false;
        String stamp = authorizedSurvivorFundingStamp(annual);
        int end = marker + stamp.length();
        if (stamp.isEmpty() || marker != provenance.lastIndexOf(SURVIVOR_FUNDING_KEY)
                || !provenance.startsWith(stamp, marker)
                || end < provenance.length() && provenance.charAt(end) != ';') {
            throw new IllegalArgumentException("Unsupported or mismatched survivor funding policy.");
        }
        return true;
    }

    public static String rothSuccessionStamp(RetainedProjectionSnapshot annual) {
        return annual.rothSuccession() == null ? "" : ROTH_INHERITANCE_KEY + annual.rothSuccession().policy();
    }

    private static Projection replayRothSuccession(String inputsDocument, RetainedProjectionSnapshot annual,
            boolean authorizedFunding, boolean ownerAccessible) {
        var plan = executionPlan(restoreInputs(inputsDocument));
        var engine = historicalEngine(annual, authorizedFunding, ownerAccessible);
        var replay = engine.projectSpousalRothEmployerSuccession(plan);
        if (replay instanceof com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult.Completed completed
                && RetainedProjectionSnapshot.captureRothSuccession(completed).equals(annual)) {
            return completed.projection();
        }
        throw new IllegalArgumentException("Retained Roth events or annual financial results differ from independent replay.");
    }

    private static final String ROTH_POLICY = "; roth-scheduling=FL-BASIC-ROTH-SCHEDULING-V1/";
    private static final String ROTH_SOURCE_POLICY = "; roth-sources=FL-BASIC-SURVIVOR-ROTH-SOURCES-V1";

    private static boolean usesSurvivorSources(com.daviddunn.retirementplanner.domain.roth.RothConversionRequest request) {
        return com.daviddunn.retirementplanner.domain.roth.RothConversionRequest.usesVersionedExecution(request)
                && request.getSourcePolicy() != null;
    }

    public static String rothSchedulingStamp(
            com.daviddunn.retirementplanner.domain.roth.RothConversionRequest request,
            String inputs, RetainedProjectionSnapshot annual) {
        if (!com.daviddunn.retirementplanner.domain.roth.RothConversionRequest.usesVersionedExecution(request)) return "";
        return ROTH_POLICY + request.getScheduling().rmdSchedulingPolicy() + "/"
                + new com.daviddunn.retirementplanner.persistence.AnalysisSnapshotCodec()
                        .executionDigest(java.util.List.of(digest(inputs), annual))
                + (usesSurvivorSources(request) ? ROTH_SOURCE_POLICY : "");
    }

    private static boolean validateRothScheduling(String inputsDocument, RetainedProjectionSnapshot annual, String provenance) {
        try {
            var request = JSON.readTree(inputsDocument).path("rothConversionRequest").has("scheduling")
                    ? restoreInputs(inputsDocument).getRothConversionRequest() : null;
            var stamp = rothSchedulingStamp(request, inputsDocument, annual);
            int marker = provenance.indexOf(ROTH_POLICY);
            int sourceMarker = provenance.indexOf("; roth-sources=");
            if (usesSurvivorSources(request) ? sourceMarker != marker + stamp.length() - ROTH_SOURCE_POLICY.length()
                    || sourceMarker != provenance.lastIndexOf("; roth-sources=")
                    || !hasExactSourceStamp(provenance, sourceMarker) : sourceMarker >= 0) {
                throw new IllegalArgumentException("Missing or mismatched survivor IRA Roth source policy.");
            }
            if (stamp.isEmpty() ? marker >= 0 : marker < 0 || marker != provenance.lastIndexOf(ROTH_POLICY)
                    || !provenance.substring(marker).startsWith(stamp)) {
                throw new IllegalArgumentException("Missing or mismatched versioned Roth scheduling identity.");
            }
            return !stamp.isEmpty();
        } catch (java.io.IOException invalid) {
            throw new IllegalArgumentException("Invalid frozen projection inputs.", invalid);
        }
    }

    private static boolean hasExactSourceStamp(String provenance, int offset) {
        if (offset < 0 || !provenance.startsWith(ROTH_SOURCE_POLICY, offset)) return false;
        int end = offset + ROTH_SOURCE_POLICY.length();
        return end == provenance.length() || provenance.charAt(end) == ';';
    }

    private static com.daviddunn.retirementplanner.domain.projection.Projection validateSpousalIraRmd(
            String inputsDocument, RetainedProjectionSnapshot annual, boolean versionedRoth, boolean authorizedFunding, boolean ownerAccessible) {
        var frozen = executionPlan(restoreInputs(inputsDocument));
        int year = annual.years().getFirst().year();
        var mismatch = com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.Reason.HISTORICAL_EVIDENCE_MISMATCH;
        try {
            // The accepted rows cannot prove their own debits. Independently reproduce the scoped calculation
            // from the frozen opening graph and compare every retained field, including years without a debit.
            var engine = historicalEngine(annual, authorizedFunding, ownerAccessible);
            if (versionedRoth && !matchesVersionedRoute(frozen, annual)) {
                throw new IllegalArgumentException("Retained inheritance policy differs from normal execution.");
            }
            var outcome = annual.schemaVersion() == RetainedProjectionSnapshot.SPOUSAL_COMBINED_IRA_401K_SCHEMA
                    ? engine.projectCombinedSpousalFamilies(frozen)
                    : annual.schemaVersion() == RetainedProjectionSnapshot.SPOUSAL_ORIGINAL_ROLLOVER_IRA_SCHEMA
                    ? engine.projectOriginalRolloverIraFamily(frozen)
                    : versionedRoth ? engine.replayVersionedRothScheduling(frozen) : switch (annual.schemaVersion()) {
                case RetainedProjectionSnapshot.SPOUSAL_POST_RBD_401K_OWNER_SCHEMA -> engine.projectSpousalPostRbd401kOwner(frozen);
                case RetainedProjectionSnapshot.SPOUSAL_POST_RBD_401K_SCHEMA -> engine.projectSpousalPostRbd401k(frozen);
                case RetainedProjectionSnapshot.SPOUSAL_DEATH_YEAR_IRA_SCHEMA -> engine.projectSpousalIraDeathYear(frozen);
                case RetainedProjectionSnapshot.SPOUSAL_SUCCESSOR_ORDINARY_SCHEMA -> engine.projectSpousalSuccessorOrdinary(frozen);
                case RetainedProjectionSnapshot.SPOUSAL_401K_ROLLOVER_SCHEMA -> engine.projectSpousal401kRollover(frozen);
                case RetainedProjectionSnapshot.SPOUSAL_BENEFICIARY_IRA_SCHEMA -> engine.projectSpousalBeneficiaryIraRmd(frozen);
                case RetainedProjectionSnapshot.SPOUSAL_BENEFICIARY_401K_SCHEMA -> engine.projectSpousalBeneficiary401kRmd(frozen);
                default -> engine.projectSpousalIraRmd(frozen);
            };
            if (outcome instanceof com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult.Completed done
                    && switch (annual.schemaVersion()) {
                        case RetainedProjectionSnapshot.SPOUSAL_COMBINED_IRA_401K_SCHEMA ->
                                RetainedProjectionSnapshot.captureCombinedSpousalFamilies(done.projection()).equals(annual);
                        case RetainedProjectionSnapshot.SPOUSAL_ORIGINAL_ROLLOVER_IRA_SCHEMA ->
                                RetainedProjectionSnapshot.captureOriginalRolloverIraFamily(done.projection()).equals(annual);
                        case RetainedProjectionSnapshot.SPOUSAL_POST_RBD_401K_OWNER_SCHEMA ->
                                RetainedProjectionSnapshot.captureSpousalPostRbd401kOwner(done.projection()).equals(annual);
                        case RetainedProjectionSnapshot.SPOUSAL_POST_RBD_401K_SCHEMA ->
                                RetainedProjectionSnapshot.captureSpousalPostRbd401k(done.projection()).equals(annual);
                        case RetainedProjectionSnapshot.SPOUSAL_DEATH_YEAR_IRA_SCHEMA ->
                                RetainedProjectionSnapshot.captureSpousalIraDeathYear(done.projection()).equals(annual);
                        case RetainedProjectionSnapshot.SPOUSAL_SUCCESSOR_ORDINARY_SCHEMA ->
                                RetainedProjectionSnapshot.captureSpousalSuccessorOrdinary(done.projection()).equals(annual);
                        case RetainedProjectionSnapshot.SPOUSAL_401K_ROLLOVER_SCHEMA ->
                                RetainedProjectionSnapshot.captureSpousal401kRollover(done.projection()).equals(annual);
                        case RetainedProjectionSnapshot.SPOUSAL_BENEFICIARY_IRA_SCHEMA ->
                                RetainedProjectionSnapshot.captureSpousalBeneficiaryIraRmd(done.projection()).equals(annual);
                        case RetainedProjectionSnapshot.SPOUSAL_BENEFICIARY_401K_SCHEMA ->
                                RetainedProjectionSnapshot.captureSpousalBeneficiary401kRmd(done.projection()).equals(annual);
                        default -> (versionedRoth ? RetainedProjectionSnapshot.capture(done.projection())
                                : RetainedProjectionSnapshot.captureSpousalIraRmd(done.projection())).equals(annual);
                    }) return done.projection();
        } catch (java.util.concurrent.CancellationException canceled) {
            throw canceled;
        } catch (RuntimeException failure) {
            var invalid = new com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable(year, mismatch,
                    "Frozen inputs do not support the recorded applied IRA calculation.");
            invalid.initCause(failure);
            throw invalid;
        }
        throw new com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable(year, mismatch,
                "Annual obligations, debits or financial totals differ from the frozen calculation.");
    }

    private static boolean matchesVersionedRoute(RetirementPlan plan, RetainedProjectionSnapshot annual) {
        int schema = annual.schemaVersion();
        if (schema == RetainedProjectionSnapshot.SPOUSAL_COMBINED_IRA_401K_SCHEMA)
            return ProjectionEngine.requestsCombinedSpousalFamilies(plan);
        if (schema == RetainedProjectionSnapshot.SPOUSAL_ORIGINAL_ROLLOVER_IRA_SCHEMA)
            return ProjectionEngine.requestsOriginalRolloverIraFamily(plan);
        if (ProjectionEngine.requestsSpousalPostRbd401kOwner(plan))
            return schema == RetainedProjectionSnapshot.SPOUSAL_POST_RBD_401K_OWNER_SCHEMA;
        if (ProjectionEngine.requestsSpousalPostRbd401k(plan))
            return schema == RetainedProjectionSnapshot.SPOUSAL_POST_RBD_401K_SCHEMA;
        if (ProjectionEngine.requestsSpousalIraDeathYear(plan))
            return schema == RetainedProjectionSnapshot.SPOUSAL_DEATH_YEAR_IRA_SCHEMA;
        if (ProjectionEngine.requestsAppliedSpousalIraRmd(plan))
            return schema == RetainedProjectionSnapshot.SPOUSAL_SUCCESSOR_ORDINARY_SCHEMA;
        return schema == RetainedProjectionSnapshot.SCHEMA || schema == RetainedProjectionSnapshot.AVAILABILITY_SCHEMA;
    }

    public RetirementPlan restoreExecutionPlan() {
        if (independentEstimator()) return FrozenIndependentTaxInputs.decode(inputsDocument).plan();
        return basicEstimated() ? basicInputs().executionPlan() : executionPlan(restoreInputs());
    }

    static RetirementPlan executionPlan(RetirementPlanSnapshot input) {
        var plan = new RetirementPlan(input.getHousehold(), input.getAccountPortfolio(), input.getPlanningAssumptions(),
                input.getRothConversionRequest(), input.getNonInvestableAssets());
        plan.setConditionalBenefits(input.getConditionalBenefits());
        if (input.getFinancialCalculationMode() != null) plan.setFinancialCalculationMode(input.getFinancialCalculationMode());
        if (input.getIndependentTaxPolicy() != null) plan.setIndependentTaxPolicy(input.getIndependentTaxPolicy());
        return plan;
    }

    private static void validateArkansasLifePrincipal(RetirementPlanSnapshot inputs, RetainedProjectionSnapshot annual,
            String provenance) {
        var assumptions = inputs.getPlanningAssumptions();
        var definitions = inputs.getConditionalBenefits();
        boolean scoped = annual.arkansas().hasLifePrincipalPolicy();
        if (scoped != (assumptions.getStateTaxAssumptions().jurisdiction() == StateTaxJurisdiction.AR
                && !definitions.isEmpty())) {
            throw new IllegalArgumentException("Arkansas life insurance policy does not match the original inputs.");
        }
        if (!scoped) return;
        if (!hasArkansasProductionStamp(provenance) || !provenance.startsWith(ConditionalBenefitExecutionSemantics.KEY)) {
            throw new IllegalArgumentException("Arkansas life insurance requires deterministic execution provenance.");
        }
        ConditionalBenefitAdmission.requireArkansasLifePrincipal(
                inputs.getHousehold(), definitions, inputs.getFinancialCalculationMode());
        var opening = assumptions.getProjectionStartDate();
        if (annual.years().getFirst().year() != opening.getYear()
                || annual.years().size() != assumptions.getProjectionLengthYears()) {
            throw new IllegalArgumentException("Arkansas life insurance requires the original deterministic horizon.");
        }
        var deaths = EffectiveHouseholdDeathView.resolve(inputs.getHousehold(), assumptions.getDeathScenarioAssumptions(),
                Optional.empty());
        var evaluator = new ConditionalBenefitEvaluator();
        for (int i = 0; i < annual.years().size(); i++) {
            var year = annual.years().get(i);
            var evidence = annual.arkansas().years().get(i).sourceEvidence();
            var recordedDeaths = new EnumMap<AccountOwnership, LocalDate>(AccountOwnership.class);
            for (var owner : inputs.getHousehold().peopleByOwner().keySet()) {
                deaths.deathDate(owner).filter(date -> date.getYear() <= year.year())
                        .ifPresent(date -> recordedDeaths.put(owner, date));
            }
            var expected = evaluator.evaluate(definitions,
                    BenefitEvaluationContext.capture(inputs.getHousehold(), deaths, opening, year.year()));
            var actual = year.sources().stream().map(RetainedProjectionSnapshot.Income::conditionalBenefit)
                    .filter(Objects::nonNull).toList();
            var firstReceipt = i == 0 ? opening : LocalDate.of(year.year(), 1, 1);
            if (!expected.receipts().equals(actual) || !recordedDeaths.equals(evidence.modeledDeaths())
                    || !firstReceipt.equals(evidence.firstProjectedReceipt())) {
                throw new IllegalArgumentException("Arkansas life insurance evidence differs from original death or payment facts.");
            }
            var guaranteed = year.sources().stream().filter(source -> source.kind() == Kind.PENSION)
                    .map(RetainedProjectionSnapshot.Income::gross)
                    .reduce(year.socialSecurity().householdBenefit().add(expected.gross()), BigDecimal::add);
            if (guaranteed.compareTo(year.settlement().guaranteedIncome()) != 0) {
                throw new IllegalArgumentException("Arkansas life insurance is not reconciled to retained household cash sources.");
            }
        }
    }

    public boolean arkansasHistory() {
        return annual.arkansas() != null;
    }

    private static final String ARKANSAS_PRODUCTION = "Arkansas production projection v1";

    private static boolean hasArkansasProductionStamp(String provenance) {
        String stamp = PensionSelectionSemantics.PROVENANCE + ARKANSAS_PRODUCTION;
        return provenance.endsWith(stamp) || provenance.contains(stamp + ContractualPremiumExecutionSemantics.KEY);
    }

    /** Controlled acceptance of an already completed gated projection. Ordinary projection capture remains separate. */
    public static CompleteProjectionSnapshot captureArkansas(UUID owner, RetirementPlan frozenPlan,
            Projection projection, Instant acceptedAt) {
        var retained = RetainedProjectionSnapshot.captureArkansas(projection);
        var inputs = freeze(frozenPlan);
        var nonInvestable = new NonInvestableAssetProjectionService().project(frozenPlan.getNonInvestableAssets(),
                projection.getStartYear(), projection.getEndYear());
        var summary = new ProjectionSummaryService(
                new com.daviddunn.retirementplanner.domain.projection.statistics.ProjectionStatisticsService(),
                new IncomeSummaryService()).summarize(frozenPlan, projection);
        return new CompleteProjectionSnapshot(TAXABLE_SURVIVORSHIP_VERSION, UUID.randomUUID(), owner, owner, acceptedAt, inputs, digest(inputs),
                SpousalInheritancePlanningEvidence.completed(frozenPlan.getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance(),
                        inputs, retained, ConditionalBenefitExecutionSemantics.completed(frozenPlan, inputs, retained,
                        PensionSelectionSemantics.PROVENANCE + (ProjectionEngine.selectsArkansas(frozenPlan)
                                ? ARKANSAS_PRODUCTION : "Controlled Arkansas projection"))),
                retained, nonInvestable.stream().map(NonInvestableYear::capture).toList(),
                Summary.capture(summary), BreakEvenPlanSummary.from(frozenPlan));
    }

    private static void validateArkansasInputs(RetirementPlanSnapshot inputs, RetainedProjectionSnapshot annual) {
        for (int i = 0; i < annual.years().size(); i++) {
            var year = annual.years().get(i);
            var evidence = annual.arkansas().years().get(i).sourceEvidence();
            for (var pension : evidence.pensions()) {
                if (pension.sourceIndex() >= year.sources().size()) {
                    throw new IllegalArgumentException("Arkansas pension reference is outside the retained source list.");
                }
                var source = year.sources().get(pension.sourceIndex());
                findOriginalPension(inputs.getHousehold(), source.description(), source.pension(), pension.origin());
            }
        }
    }

    /** Source occurrence in the original frozen member and income-source order. */
    public static int findOriginalPension(com.daviddunn.retirementplanner.domain.model.Household household,
            String name, RetainedProjectionSnapshot.PensionFacts terms,
            com.daviddunn.retirementplanner.domain.income.RetirementIncomeSourceOrigin origin) {
        var pensions = household.members().stream().flatMap(person -> person.getIncomeSources().stream())
                .filter(com.daviddunn.retirementplanner.domain.income.Pension.class::isInstance)
                .map(com.daviddunn.retirementplanner.domain.income.Pension.class::cast).toList();
        int match = -1;
        for (int i = 0; i < pensions.size(); i++) {
            var pension = pensions.get(i);
            if (pension.getSourceOrigin() == origin && pension.getName().equals(name)
                    && new RetainedProjectionSnapshot.PensionFacts(pension.getOwnership(), pension.getMonthlyBenefit(),
                        pension.getSurvivorMonthlyBenefit(), pension.getAnnualColaRate(), pension.getStartDate(), pension.getEndDate(),
                        pension.getRetirementParticipantFacts(), pension.getPlanClassification()).equals(terms)) {
                if (match != -1) throw new IllegalArgumentException("Ambiguous original Arkansas pension reference.");
                match = i;
            }
        }
        if (match == -1) throw new IllegalArgumentException("Arkansas pension provenance does not identify an original frozen pension.");
        return match;
    }

    public static String freeze(RetirementPlan plan) {
        var inputs = new RetirementPlanSnapshot(plan.getHousehold(), plan.getAccountPortfolio(),
                plan.getPlanningAssumptions(), plan.getRothConversionRequest(), plan.getNonInvestableAssets(), plan.getConditionalBenefits());
        if (plan.getFinancialCalculationMode() != null) inputs.setFinancialCalculationMode(plan.getFinancialCalculationMode());
        if (plan.getIndependentTaxPolicy() != null) inputs.setIndependentTaxPolicy(plan.getIndependentTaxPolicy());
        return freeze(inputs);
    }
    public static String freeze(RetirementPlanSnapshot snapshot) {
        try {
            return JSON.writeValueAsString(snapshot);
        } catch (Exception failure) { throw new IllegalArgumentException("Cannot freeze projection inputs.", failure); }
    }
    public static String digest(String document) {
        return AnalysisSnapshotCodec.sha256(document.getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    static boolean hasCalculationModeField(String document) {
        try {
            JsonNode node = JSON.reader().with(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS).readTree(document);
            return node.has("financialCalculationMode");
        } catch (java.io.IOException invalid) {
            throw new IllegalArgumentException("Invalid original calculation inputs.", invalid);
        }
    }
    public RetirementPlanSnapshot restoreInputs() {
        return restoreInputs(planDocument());
    }

    /**
     * Resolves display assumptions from this accepted projection's digest-validated frozen inputs.
     * The denormalized people metadata is retained for its historical presentation contract; the
     * reduction policy is sourced only from the associated input document.
     */
    public BreakEvenPlanSummary restoreBreakEvenAssumptions() {
        var frozenInputs = restoreInputs();
        var frozenPolicy = BreakEvenPlanSummary.from(frozenInputs).benefitReductionPolicy();
        if (people.benefitReductionPolicy() != null
                && !people.benefitReductionPolicy().equals(frozenPolicy)) {
            throw new IllegalArgumentException("Projection reduction metadata does not match its frozen inputs.");
        }
        return people.withBenefitReductionPolicy(frozenPolicy);
    }

    public static RetirementPlanSnapshot restoreInputs(String document) {
        try { return JSON.readValue(document, RetirementPlanSnapshot.class); }
        catch (Exception failure) { throw new IllegalArgumentException("Invalid projection inputs.", failure); }
    }
    public boolean matches(RetirementPlan plan) {
        if (isFrozenAdvancedIraVersion(version)) return planDocument().equals(freeze(plan));
        if (independentTaxPolicy()) {
            var inputs = FrozenIndependentTaxInputs.decode(inputsDocument);
            return inputs.planDocument().equals(freeze(plan))
                    && (inputs.estimator() == null || inputs.estimator().equals(plan.getBasicStateTaxEstimatorAssumptions()));
        }
        if (!basicEstimated()) return inputDigest.equals(digest(freeze(plan)));
        var frozen = basicInputs();
        return frozen.planDocument().equals(freeze(plan))
                && frozen.assumptions().equals(plan.getBasicStateTaxEstimatorAssumptions());
    }

    public String rothSchedulingDisclosure() {
        boolean independent = independentTaxPolicy() && (federalOnly() || independentEstimator() || independentDetailedSuccession());
        if (!independent && !provenance.startsWith(OFF_KEY) && !provenance.contains(ROTH_POLICY)) return "";
        var request = restoreInputs().getRothConversionRequest();
        if (!com.daviddunn.retirementplanner.domain.roth.RothConversionRequest.usesVersionedExecution(request)) return "";
        boolean survivorSchedule = federalSuccessionApplied();
        var schedule = request.getScheduling();
        String target = switch (request.getStrategy()) {
            case FIXED_AMOUNT -> " $" + request.getAnnualAmount().toPlainString();
            case CUSTOM_TAXABLE_INCOME_TARGET -> " $" + request.getCustomTargetTaxableIncome().toPlainString();
            default -> "";
        };
        return "Applied Roth schedule " + request.getStartYear() + "–" + schedule.conversionEndYear()
                + ". " + schedule.rmdSchedulingPolicy().label() + ". " + request.getFrequency()
                + " " + request.getStrategy().name().replace('_', ' ') + target + "."
                + (usesSurvivorSources(request) ? " Includes eligible survivor-owned traditional IRAs." : " Original sources only.")
                + (survivorSchedule ? " From the death year, only the survivor's own RMDs count toward the cutoff."
                        : " The cutoff uses household RMDs.");
    }

    public String rothConversionDisclosure() {
        var schedule = rothSchedulingDisclosure();
        if (!independentTaxPolicy() || !(federalOnly() || independentEstimator()
                || independentDetailedSuccession() && !schedule.isEmpty())) return schedule;
        return (schedule + " " + RothConversionReporting.totals(annual)).strip();
    }

    private boolean independentDetailedSuccession() {
        return version == INDEPENDENT_FEDERAL_NIIT_VERSION
                && (annual.schemaVersion() == RetainedProjectionSnapshot.SPOUSAL_SUCCESSOR_ORDINARY_SCHEMA
                    || annual.schemaVersion() == RetainedProjectionSnapshot.SPOUSAL_DEATH_YEAR_IRA_SCHEMA
                    || annual.schemaVersion() == RetainedProjectionSnapshot.DETAILED_RETIREMENT_SCHEMA);
    }

    public boolean federalSuccessionApplied() {
        if (independentDetailedSuccession()) return true;
        return independentEstimator() ? FederalRetirementDecision.exposedDeath(restoreExecutionPlan()).isPresent()
                : federalOnly() && provenance.contains("/" + FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED);
    }

    public String yearlyFederalDisclosure() {
        if (independentDetailedSuccession()) {
            return (independentTaxDisclosure() + " | " + inheritancePlanningDisclosure() + " " + rothConversionDisclosure()).strip();
        }
        if (independentEstimator()) {
            var inputs = restoreInputs();
            String conversion = rothConversionDisclosure();
            if (inputs.getHousehold().hasSpouse()) {
                return (independentTaxDisclosure() + " | " + HOUSEHOLD_ESTIMATOR_DISCLOSURE
                        + (federalSuccessionApplied() ? " " + inheritancePlanningDisclosure() : "") + " " + conversion).strip();
            }
            return provenance.equals(ESTIMATOR_NIIT_POLICY) || hasFundedBrokerage(inputs) || !conversion.isEmpty()
                    ? (independentTaxDisclosure() + " " + conversion).strip() : "";
        }
        if (!independentTaxPolicy() || !federalOnly()) return "";
        return (independentTaxDisclosure() + " | " + taxableSurvivorshipDisclosure() + " "
                + inheritancePlanningDisclosure() + " " + rothConversionDisclosure()).strip();
    }

    public String inheritancePlanningDisclosure() {
        var disclosure = recordedInheritancePlanningDisclosure();
        if (federalSuccessionApplied() && (independentTaxPolicy() || provenance.startsWith(OFF_KEY))) {
            var assumptions = restoreInputs().getPlanningAssumptions();
            var death = assumptions.getDeathScenarioAssumptions();
            var survivor = death.getDeathScenario() == com.daviddunn.retirementplanner.domain.model.DeathScenario.PRIMARY_DIES
                    ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
            boolean pretax = annual.accounts().stream().anyMatch(a -> a.owner() != survivor && a.type().isSubjectToOwnerRmd());
            if (pretax) {
                var election = assumptions.getEconomicAssumptions().getSpousalInheritance();
                disclosure = election.treatment().label() + ". " + survivor
                        + " has ordinary access to eligible successor accounts from January 1, "
                        + (death.getDeathYear() + 1) + ". Original account identities are retained for spending and tax funding."
                        + (disclosure.isEmpty() ? "" : " " + disclosure);
            }
        }
        return appliesOwnerAccessibleSuccessors()
                ? (disclosure.isEmpty() ? "" : disclosure + " ")
                    + "Ordinary successor withdrawals use Owner-Accessible V1. Actual plan restrictions and early-distribution penalties are outside the model."
                : disclosure;
    }

    private String recordedInheritancePlanningDisclosure() {
        if (independentDetailedSuccession()) {
            var evidence = annual.rothSuccession();
            if (evidence == null) return "";
            return (evidence.transfers().isEmpty() ? ""
                    : "Each employer position pays its own minimum before any eligible rollover. ")
                    + rothSuccessionDisclosure();
        }
        if (version == FROZEN_INDEPENDENT_FEDERAL_VERSION) {
            var election = restoreInputs().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance();
            var frozen = election != null && provenance.contains("/FEDERAL_COMPOSITION_SUPPORTED")
                    ? election.treatment().label() + ". Original accounts, survivor authority and federal rules are frozen."
                    : "Original accounts and federal rules are frozen.";
            return annual.rothSuccession() != null && !annual.rothSuccession().ownAccounts().isEmpty()
                    ? frozen + " " + rothSuccessionDisclosure() : frozen;
        }
        if (version == FROZEN_ADVANCED_BOUNDED_NIIT_VERSION) {
            var election = restoreInputs().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance();
            if (election != null && provenance.contains("/FEDERAL_COMPOSITION_SUPPORTED/")) {
                return election.treatment().label() + ". Original accounts, survivor authority and federal rules are frozen. Projection " + id + ".";
            }
            return "Original accounts and federal rules are frozen. Projection " + id + ".";
        }
        if (version == FROZEN_ADVANCED_ROTH_EMPLOYER_VERSION) {
            return designatedRothEmployerPlanningDisclosure();
        }
        if (isFrozenAdvancedIraVersion(version)) {
            var election = restoreInputs().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance();
            if (version != FROZEN_ADVANCED_IRA_VERSION
                    && (election == null || provenance.contains("/NO_FEDERAL_SUCCESSION_REQUIRED/"))) {
                return "Original IRA accounts and federal rules are frozen. Projection " + id + ".";
            }
            if (version == FROZEN_ADVANCED_EMPLOYER_VERSION) {
                var products = annual.accounts().stream().filter(account -> account.type().isPretaxEmployerPlan())
                        .map(account -> account.type() + " (original owner: " + account.owner() + ")")
                        .distinct().collect(java.util.stream.Collectors.joining(", "));
                return election.treatment().label() + ". " + products + ". Original survivor authority and federal rules are frozen. Projection "
                        + id + ".";
            }
            return election.treatment().label() + ". Original IRA account and survivor authority are retained. "
                    + "Original federal, RMD, Medicare and NIIT rules are frozen. Projection " + id + ".";
        }
        if (annual.schemaVersion() == RetainedProjectionSnapshot.FEDERAL_ONLY_403B_SCHEMA) {
            var election = restoreInputs().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance();
            return "Traditional 403(b) federal-only assumptions. " + election.treatment().label()
                    + ". Each original contract pays its own RMD. Assumes a fully pretax account balance, "
                    + "sole direct spouse beneficiary, eligible Owner rollover, compatible commencement and ordinary distributions. "
                    + "An applied rollover retains original provenance as a virtual successor IRA.";
        }
        if (annual.schemaVersion() == RetainedProjectionSnapshot.FEDERAL_ONLY_EMPLOYER_SCHEMA) {
            var election = restoreInputs().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance();
            return "Traditional 401(k) federal-only planning assumptions. " + election.treatment().label()
                    + ". Assumes sole direct spouse beneficiary, eligible direct pretax rollover under Owner, "
                    + "compatible RMD commencement and permitted ordinary distributions. "
                    + "An applied rollover retains the original employer occurrence as a virtual successor IRA.";
        }
        var fundingDisclosure = survivorFundingPolicy().isEmpty() ? ""
                : " Survivor spending and tax funding use eligible sources in the configured order.";
        if (provenance.startsWith(OFF_KEY + ProjectionEngine.FEDERAL_ONLY_ROLLOVER_IRAS_POLICY + "/")
                || provenance.startsWith(OFF_KEY + ProjectionEngine.FEDERAL_ONLY_ROLLOVER_CONVERSION_POLICY + "/")) {
            var election = restoreInputs().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance();
            fundingDisclosure += " Original rollover IRAs retain their account identity under the federal-only "
                    + election.treatment().label() + " election. Successor authority begins the following January.";
        }
        if (annual.schemaVersion() == RetainedProjectionSnapshot.FEDERAL_ONLY_EXPANDED_EMPLOYER_SCHEMA) {
            fundingDisclosure += " Governmental 457(b) pretax plans pay separate minimums. "
                    + "The profile assumes eligible direct rollovers and models designated Roth withdrawals as qualified. "
                    + "Actual plan access and Roth qualification are not verified.";
        }
        if (annual.rothSuccession() == null) {
            return ((independentTaxPolicy() ? "" : SpousalInheritancePlanningEvidence.disclosure(inputsDocument, annual))
                    + fundingDisclosure).strip();
        }
        return rothSuccessionDisclosure() + fundingDisclosure;
    }

    private String rothSuccessionDisclosure() {
        var evidence = annual.rothSuccession();
        var description = new StringBuilder(evidence.policy()).append(". Traditional execution: ")
                .append(evidence.traditionalPolicy()).append(". Exact investment growth. ");
        for (var event : evidence.ownAccounts()) {
            description.append(annual.accounts().get(event.source().account()).name())
                    .append(" (original owner ").append(event.originalOwner()).append(") became owned by ").append(event.survivor()).append(" on ")
                    .append(event.effectiveDate()).append(". ");
        }
        for (var event : evidence.transfers()) {
            description.append("Tax-free Roth rollover from ")
                    .append(independentEstimator() || independentDetailedSuccession()
                            ? annual.accounts().get(event.source().account()).type() + " " : "")
                    .append(annual.accounts().get(event.source().account()).name()).append(" to ")
                    .append(annual.accounts().get(event.destination().account()).name())
                    .append(" on ").append(event.effectiveDate()).append(" for $")
                    .append(event.amount().stripTrailingZeros().toPlainString()).append(". ");
            if (event.authorization().version()
                    == com.daviddunn.retirementplanner.domain.financial.SpousalRothRolloverAuthorization.FEDERAL_ASSUMPTION_VERSION) {
                description.append(independentEstimator() || independentDetailedSuccession()
                        ? "Employer permission is assumed. "
                        : "Employer permission is a federal-only planning assumption. ");
            }
        }
        return description.append("Following-January succession assumes qualified Roth withdrawals. ")
                .append("Deceased Roth principal is unavailable for death-year funding.")
                .toString();
    }

    private String designatedRothEmployerPlanningDisclosure() {
        var products = annual.accounts().stream().filter(account -> account.type().isRothEmployerPlan())
                .map(account -> account.type() + " (original owner " + account.owner() + ")")
                .distinct().collect(java.util.stream.Collectors.joining(", "));
        var description = new StringBuilder(products).append(". Withdrawals are modeled as qualified and tax-free. ")
                .append("No lifetime owner RMD. Actual plan access and Roth qualification are outside the model. ");
        if (annual.rothSuccession() != null) {
            for (var event : annual.rothSuccession().transfers()) {
                var source = annual.accounts().get(event.source().account());
                var destination = annual.accounts().get(event.destination().account());
                description.append("Tax-free direct rollover from ").append(source.name()).append(" (")
                        .append(source.owner()).append(") to ").append(destination.owner()).append("'s ")
                        .append(destination.type()).append(" ").append(destination.name()).append(" on ")
                        .append(event.effectiveDate()).append(" for $")
                        .append(event.amount().stripTrailingZeros().toPlainString()).append(". ");
            }
            description.append("Assumes sole eligible spouse and compatible direct rollover terms. ");
        }
        return description.append("Frozen federal rules. Projection ").append(id).append(".").toString();
    }

    public String survivorFundingPolicy() {
        if (independentDetailedSuccession()) {
            return com.daviddunn.retirementplanner.domain.projection.FederalRetirementIntegration.FUNDING;
        }
        if (annual.schemaVersion() == RetainedProjectionSnapshot.FEDERAL_TRADITIONAL_IRA_SCHEMA) {
            return com.daviddunn.retirementplanner.domain.projection.FederalRetirementIntegration.FUNDING;
        }
        return usesAuthorizedSurvivorFunding(annual, provenance) ? SURVIVOR_FUNDING_POLICY : "";
    }
    public boolean spousalIraRmdApplied() {
        return independentDetailedSuccession() || SpousalInheritancePlanningEvidence.applied(annual);
    }
    public com.daviddunn.retirementplanner.domain.projection.Projection restoreProjection() {
        if (independentTaxPolicy()) return replayIndependentTaxPolicy(version, inputsDocument, provenance, annual, nonInvestable, summary, people);
        if (isFrozenAdvancedIraVersion(version)) return replayFrozenAdvancedIra(version, inputsDocument, provenance, annual, nonInvestable, summary, people);
        if (basicEstimated()) return replayBasic(inputsDocument, inputDigest, annual, nonInvestable, summary, people);
        boolean ownerAccessible = hasOwnerAccessibleSuccessors();
        if (federalOnly()) return replayFederalOnly(executionPlan(restoreInputs(inputsDocument)), annual, provenance);
        if (annual.schemaVersion() == RetainedProjectionSnapshot.FEDERAL_TRADITIONAL_IRA_SCHEMA) {
            return replayFederalTraditionalIra(inputsDocument, annual, ownerAccessible);
        }
        boolean authorizedFunding = usesAuthorizedSurvivorFunding(annual, provenance);
        if (annual.rothSuccession() != null) return replayRothSuccession(inputsDocument, annual, authorizedFunding, ownerAccessible);
        if (authorizedFunding || annual.schemaVersion() == RetainedProjectionSnapshot.SPOUSAL_ORIGINAL_ROLLOVER_IRA_SCHEMA
                || annual.schemaVersion() == RetainedProjectionSnapshot.SPOUSAL_COMBINED_IRA_401K_SCHEMA) {
            return validateSpousalIraRmd(inputsDocument, annual, validateRothScheduling(inputsDocument, annual, provenance),
                    authorizedFunding, ownerAccessible);
        }
        if (provenance.contains(ROTH_SOURCE_POLICY) || ownerAccessible) {
            return validateSpousalIraRmd(inputsDocument, annual, validateRothScheduling(inputsDocument, annual, provenance),
                    false, ownerAccessible);
        }
        return spousalIraRmdApplied() ? annual.restoreSpousalIraRmd(this) : annual.restoreProjection();
    }
    /** Separate from exact configured-input identity, which still permits historical swaps. */
    public boolean calculationSemanticsCurrent() {
        if (independentTaxPolicy()) return true;
        if (basicEstimated()) return true;
        if (federalOnly()) return true;
        String calculationProvenance = SpousalInheritancePlanningEvidence.calculationProvenance(provenance);
        if (annual.schemaVersion() == RetainedProjectionSnapshot.FEDERAL_TRADITIONAL_IRA_SCHEMA) {
            var original = restoreInputs();
            return original.getFinancialCalculationMode() == null
                    ? calculationProvenance.startsWith(PensionSelectionSemantics.PROVENANCE)
                    : ConditionalBenefitExecutionSemantics.current(inputsDocument, annual, calculationProvenance);
        }
        if (arkansasHistory()) {
            var reviewed = ArkansasValidationTax.reviewedVersions();
            if (annual.arkansas().hasLifePrincipalPolicy()) {
                reviewed = ArkansasValidationTax.withLifePrincipalPolicy(reviewed);
            }
            if (annual.arkansas().hasRegularTaxOnlyPolicy()) {
                reviewed = ArkansasValidationTax.withRegularTaxOnlyPolicy(reviewed);
            }
            return hasArkansasProductionStamp(calculationProvenance)
                    && annual.arkansas().projectionAlgorithm().equals(ProjectionEngine.ALGORITHM_VERSION)
                    && annual.arkansas().versions().equals(reviewed);
        }
        // A pension-selection stamp cannot attest to an unimplemented benefit capability.
        // Decode property names rather than searching raw JSON (which may escape them).
        try {
            var original = restoreInputs();
            var rothRequested = ProjectionEngine.requestsRothSuccession(executionPlan(original));
            if (rothRequested != (annual.rothSuccession() != null)) return false;
            if (!rothRequested && original.getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance() != null) {
                var plan = executionPlan(original);
                if (annual.schemaVersion() == RetainedProjectionSnapshot.SPOUSAL_COMBINED_IRA_401K_SCHEMA) {
                    if (!ProjectionEngine.requestsCombinedSpousalFamilies(plan)) return false;
                } else if (annual.schemaVersion() == RetainedProjectionSnapshot.SPOUSAL_ORIGINAL_ROLLOVER_IRA_SCHEMA) {
                    if (!ProjectionEngine.requestsOriginalRolloverIraFamily(plan)) return false;
                } else if (ProjectionEngine.requestsSpousalPostRbd401kOwner(plan)) {
                    if (annual.schemaVersion() != RetainedProjectionSnapshot.SPOUSAL_POST_RBD_401K_OWNER_SCHEMA) return false;
                } else if (ProjectionEngine.requestsSpousalPostRbd401k(plan)) {
                    if (annual.schemaVersion() != RetainedProjectionSnapshot.SPOUSAL_POST_RBD_401K_SCHEMA) return false;
                } else if (ProjectionEngine.requestsSpousalIraDeathYear(plan)) {
                    if (annual.schemaVersion() != RetainedProjectionSnapshot.SPOUSAL_DEATH_YEAR_IRA_SCHEMA) return false;
                } else if (annual.schemaVersion() != RetainedProjectionSnapshot.SPOUSAL_SUCCESSOR_ORDINARY_SCHEMA
                        && ProjectionEngine.requestsAppliedSpousalIraRmd(plan)) return false;
            }
            if (original.getPlanningAssumptions().getStateTaxAssumptions().usesArkansasRegularTaxOnly()) return false;
            if (original.getFinancialCalculationMode() != null || !original.getConditionalBenefits().isEmpty()) {
                return ConditionalBenefitExecutionSemantics.current(inputsDocument,annual,calculationProvenance);
            }
        }
        catch (RuntimeException unavailable) { return false; }
        if (calculationProvenance.startsWith(PensionSelectionSemantics.PROVENANCE)) return true;
        if (calculationProvenance.startsWith(PensionSelectionSemantics.KEY + "=")) return false;
        try {
            var original = restoreInputs();
            return !PensionSelectionSemantics.potentiallyAffected(original.getHousehold(), original.getPlanningAssumptions());
        } catch (RuntimeException unavailable) {
            return false;
        }
    }
    public boolean matchesDeterministicInputs(RetirementPlan plan) {
        if (basicEstimated()) return matches(plan);
        if (independentTaxPolicy() || isFrozenAdvancedIraVersion(version)) return matches(plan);
        return sameDeterministicInputs(inputsDocument, freeze(plan));
    }
    public static boolean sameDeterministicInputs(String original, String current) {
        try {
            var exact = JSON.copy().enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                    .setNodeFactory(com.fasterxml.jackson.databind.node.JsonNodeFactory.withExactBigDecimals(true));
            var before = exact.readTree(original);
            var after = exact.readTree(current);
            DeterministicExpenseInputs.removeVolatility(before);
            DeterministicExpenseInputs.removeVolatility(after);
            return JSON.writeValueAsString(before).equals(JSON.writeValueAsString(after));
        } catch (Exception failure) {
            throw new IllegalArgumentException("Cannot assess deterministic inputs.", failure);
        }
    }
    public CompleteProjectionSnapshot ownedBy(UUID identity) {
        return new CompleteProjectionSnapshot(version, id, identity, sourcePlanId, acceptedAt, inputsDocument, inputDigest,
                provenance, annual, nonInvestable, summary, people);
    }
    public List<NonInvestableAssetProjection> restoreNonInvestable() {
        return nonInvestable.stream().map(NonInvestableYear::restore).toList();
    }
    public ProjectionChartModel chart() {
        var projection = restoreProjection();
        var accounts = projection.getYears().stream().flatMap(y -> y.getEndingAccountSnapshots().stream())
                .map(s -> s.getAccount()).distinct().toList();
        return ProjectionChartModel.from(projection.getYears(), restoreNonInvestable(), people, accounts);
    }
    public record Asset(String name, BigDecimal value) {
        public Asset { Objects.requireNonNull(name); Objects.requireNonNull(value); }
    }
    public record NonInvestableYear(int year, List<Asset> assets, BigDecimal total) {
        public NonInvestableYear { assets = List.copyOf(assets); Objects.requireNonNull(total); }
        public static NonInvestableYear capture(NonInvestableAssetProjection source) {
            return new NonInvestableYear(source.getCalendarYear(), source.getAssetValues().stream()
                    .map(a -> new Asset(a.getAssetName(), a.getProjectedValue())).toList(), source.getTotalValue());
        }
        NonInvestableAssetProjection restore() {
            return new NonInvestableAssetProjection(year, assets.stream()
                    .map(a -> new NonInvestableAssetValue(a.name(), a.value())).toList(), total);
        }
    }
    public record Summary(BigDecimal ending, BigDecimal lowest, BigDecimal primarySocialSecurity,
            BigDecimal spouseSocialSecurity, BigDecimal primaryPension, BigDecimal spousePension) {
        public Summary {
            Objects.requireNonNull(ending); Objects.requireNonNull(lowest);
            Objects.requireNonNull(primarySocialSecurity); Objects.requireNonNull(primaryPension);
            if ((spouseSocialSecurity == null) != (spousePension == null))
                throw new IllegalArgumentException("Incomplete spouse income summary.");
        }
        public static Summary capture(ProjectionSummary source) {
            var income = source.getIncomeSummary();
            return new Summary(source.getStatistics().getEndingInvestableAssets(), source.getStatistics().getLowestInvestableAssets(),
                    income.getPrimarySocialSecurityMonthly(), income.getSpouseSocialSecurityMonthly(),
                    income.getPrimaryPensionMonthly(), income.getSpousePensionMonthly());
        }
        public ProjectionSummary restore(Projection projection) {
            var income = spouseSocialSecurity == null ? new IncomeSummary(primarySocialSecurity, primaryPension)
                    : new IncomeSummary(primarySocialSecurity, spouseSocialSecurity, primaryPension, spousePension);
            return new ProjectionSummary(projection, new ProjectionStatistics(ending, lowest), income);
        }
    }
}
