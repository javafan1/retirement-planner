package com.daviddunn.retirementplanner.app.projection;

import com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitAdmission;
import com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission;
import com.daviddunn.retirementplanner.domain.income.Pension;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.FederalRetirementCapability;
import com.daviddunn.retirementplanner.domain.projection.IndependentTaxProjection;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;
import com.daviddunn.retirementplanner.domain.projection.SpousalInheritanceAdmission;
import com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.roth.RothConversionRequest;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/**
 * Fresh deterministic scenario only. A candidate is subject to worker admission, settlement and
 * evidence validation. There is deliberately no projection, accepted authority or annual schema here.
 */
public record FinancialCapabilityResolution(
        TaxPolicyResolution.Fresh policy,
        Facts facts,
        Entry entry,
        State state,
        Niit niit,
        Optional<FederalRetirementCapability> federal,
        Boundary boundary,
        String detail) {

    public enum Entry { UNRESOLVED, FEDERAL, ESTIMATOR, INDEPENDENT, INDIVIDUAL, SHARED_ZERO, ARKANSAS }
    public enum State { UNRESOLVED, OFF, ESTIMATOR, INDIVIDUAL, SHARED_ZERO, ARKANSAS }
    public enum Niit { UNAVAILABLE, LEGACY_OMITTED, EXPLICIT_OFF, STRICT, BOUNDED }
    public enum Boundary { PREFERENCE, CONFIGURATION, ESTIMATOR_REVIEW, JURISDICTION, RETIREMENT, SOURCE, EXECUTION_REQUIRED }
    public enum Evidence { UNRESOLVED, ORDINARY_ANNUAL, ARKANSAS_LEDGER, ESTIMATOR_INPUTS, INDEPENDENT_INPUTS, FROZEN_FEDERAL }

    /** Prospective evidence obligation only. Acceptance still requires the complete worker-specific contract. */
    public Evidence requiredEvidence() {
        if (boundary == Boundary.CONFIGURATION || boundary == Boundary.JURISDICTION) return Evidence.UNRESOLVED;
        return switch (entry) {
            case UNRESOLVED -> Evidence.UNRESOLVED;
            case INDEPENDENT -> Evidence.INDEPENDENT_INPUTS;
            case ESTIMATOR -> Evidence.ESTIMATOR_INPUTS;
            case ARKANSAS -> Evidence.ARKANSAS_LEDGER;
            case INDIVIDUAL, SHARED_ZERO -> Evidence.ORDINARY_ANNUAL;
            case FEDERAL -> federal.orElseThrow().profile() == FederalRetirementCapability.Profile.ORDINARY
                    ? Evidence.ORDINARY_ANNUAL : Evidence.FROZEN_FEDERAL;
        };
    }

    public FinancialCapabilityResolution {
        Objects.requireNonNull(policy);
        Objects.requireNonNull(facts);
        Objects.requireNonNull(entry);
        Objects.requireNonNull(state);
        Objects.requireNonNull(niit);
        Objects.requireNonNull(federal);
        Objects.requireNonNull(boundary);
        Objects.requireNonNull(detail);
    }

    /** Use the worker's detached plan and rule context without running prospective source or succession checks. */
    public static FederalRetirementCapability.Profile legacyFederalProfile(
            RetirementPlan executionPlan, boolean stateTaxesEnabled, ProjectionEngine engine) {
        var policy = TaxPolicyResolution.fresh(executionPlan, stateTaxesEnabled);
        if (policy.independent().isPresent() || policy.prospective().orElseThrow().stateMode() != StateIncomeTaxMode.OFF) {
            throw new IllegalArgumentException("Legacy federal selection requires a legacy state-off request.");
        }
        return FederalRetirementCapability.select(executionPlan, engine);
    }

    // Only full prospective inspection needs all three resources. Live workers bind their own applicable rules.
    private static final class Bundled {
        static final BasicEstimatedGovernmentRules GOVERNMENT = BasicEstimatedGovernmentRules.captureBundled();
        static final Rules IDENTITIES = new Rules(GOVERNMENT.sha256(), FrozenNiitRules.captureBundled().sha256(),
                FrozenSingleLifeRmdTable.captureBundled().sha256());
    }

    public record Rules(String government, String niit, String singleLife) { }

    /** The canonical document omits estimator assumptions. Capture those and the applicable preference separately. */
    public record Inputs(String document, BasicStateTaxEstimatorAssumptions estimator, Boolean preference) {
        public Inputs {
            Objects.requireNonNull(document);
        }

        public static Inputs capture(RetirementPlan plan, Boolean preference) {
            Objects.requireNonNull(plan);
            return new Inputs(CompleteProjectionSnapshot.freeze(plan), plan.getBasicStateTaxEstimatorAssumptions(),
                    plan.getIndependentTaxPolicy() == null ? preference : null);
        }

        public FinancialCapabilityResolution resolve() {
            var plan = CompleteProjectionSnapshot.executionPlan(CompleteProjectionSnapshot.restoreInputs(document));
            if (estimator != null) plan.setBasicStateTaxEstimatorAssumptions(estimator);
            var policy = TaxPolicyResolution.fresh(plan, preference);
            return assess(plan, policy, Facts.from(plan, CompleteProjectionSnapshot.digest(document)));
        }
    }

    public record AccountFact(AccountType product, AccountOwnership owner, boolean positive, Integer openingRmdYear) { }
    public record Cohort(AccountOwnership owner, Integer birthYear, Integer rmdStartingAge) {
        private static Cohort from(AccountOwnership owner, Person person) {
            var birth = person.getBirthDate();
            if (birth == null) return new Cohort(owner, null, null);
            try {
                return new Cohort(owner, birth.getYear(), Bundled.GOVERNMENT.rules().getRmdRules().getRmdStartingAge(birth));
            } catch (IllegalArgumentException unavailable) {
                return new Cohort(owner, birth.getYear(), null);
            }
        }
    }

    /** Compact immutable observations. The document digest also binds amounts, dates and source-specific terms. */
    public record Facts(String documentDigest, Rules rules, StateTaxJurisdiction residence,
            SpousalInheritanceAdmission inheritance, List<Cohort> cohorts, List<AccountFact> accounts, List<String> sources,
            BigDecimal investmentReturn, boolean openingCash, boolean conversions, boolean versionedSchedule) {
        public Facts {
            cohorts = List.copyOf(cohorts);
            accounts = List.copyOf(accounts);
            sources = List.copyOf(sources);
        }

        private static Facts from(RetirementPlan plan, String digest) {
            var planning = plan.getPlanningAssumptions();
            var inventory = plan.getAccountPortfolio();
            var cohorts = plan.getHousehold().peopleByOwner().entrySet().stream()
                    .sorted(java.util.Map.Entry.comparingByKey())
                    .map(e -> Cohort.from(e.getKey(), e.getValue())).toList();
            var accounts = inventory.getAccounts().stream()
                    .map(a -> new AccountFact(a.getType(), a.getOwnership(), a.getCurrentBalance().signum() > 0,
                            a.getOpeningRmdAccountData() == null ? null : a.getOpeningRmdAccountData().getDistributionYear()))
                    .toList();
            var sources = new java.util.ArrayList<String>();
            for (var person : plan.getHousehold().members()) {
                for (var income : person.getIncomeSources()) {
                    sources.add(income.getOwnership() + "/" + income.getClass().getSimpleName()
                            + (income instanceof Pension p ? "/" + p.getSourceOrigin() + "/" + p.getPlanClassification()
                            + "/survivor=" + (p.getSurvivorMonthlyBenefit() != null
                            && p.getSurvivorMonthlyBenefit().signum() > 0) : ""));
                }
            }
            for (var benefit : plan.getConditionalBenefits()) {
                sources.add(benefit.category() + "/" + benefit.trigger().type() + "/" + benefit.paymentPattern()
                        + "/" + benefit.taxCharacter() + (benefit.annuityTerms() == null ? ""
                        : "/" + benefit.annuityTerms().qualification()));
            }
            var request = plan.getRothConversionRequest();
            return new Facts(digest, Bundled.IDENTITIES, planning.getStateTaxAssumptions().jurisdiction(),
                    SpousalInheritanceAdmission.inspect(plan), cohorts, accounts, sources, planning.getExpectedAnnualInvestmentReturn(),
                    NonqualifiedAnnuityAdmission.hasOpeningNonqualifiedCash(inventory),
                    request != null && request.isEnabled(), RothConversionRequest.usesVersionedExecution(request));
        }
    }

    /** Dispatch only. No bundled resource capture, admission or historical interpretation. */
    public static Entry freshEntry(RetirementPlan plan, boolean stateTaxesEnabled) {
        if (plan == null || plan.getPlanningAssumptions() == null) return Entry.UNRESOLVED;
        var policy = TaxPolicyResolution.fresh(plan, stateTaxesEnabled);
        return entryFor(policy, stateFor(plan, policy));
    }

    public static State stateFor(RetirementPlan plan, TaxPolicyResolution.Fresh policy) {
        if (policy.prospective().isEmpty()) return State.UNRESOLVED;
        return switch (policy.prospective().orElseThrow().stateMode()) {
            case OFF -> State.OFF;
            case ESTIMATOR -> State.ESTIMATOR;
            case FIFTY_STATES -> ProjectionEngine.selectsArkansas(plan) ? State.ARKANSAS
                    : plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction().usesNoGeneralIndividualIncomeTaxModel()
                            ? State.SHARED_ZERO : State.INDIVIDUAL;
        };
    }

    private static Entry entryFor(TaxPolicyResolution.Fresh policy, State state) {
        return policy.independent().isPresent() ? Entry.INDEPENDENT : switch (state) {
            case OFF -> Entry.FEDERAL;
            case ESTIMATOR -> Entry.ESTIMATOR;
            case ARKANSAS -> Entry.ARKANSAS;
            case SHARED_ZERO -> Entry.SHARED_ZERO;
            case INDIVIDUAL -> Entry.INDIVIDUAL;
            case UNRESOLVED -> throw new IllegalStateException();
        };
    }

    private static FinancialCapabilityResolution assess(RetirementPlan plan, TaxPolicyResolution.Fresh policy, Facts facts) {
        if (policy.prospective().isEmpty()) {
            return new FinancialCapabilityResolution(policy, facts, Entry.UNRESOLVED, State.UNRESOLVED, Niit.UNAVAILABLE,
                    Optional.empty(), Boundary.PREFERENCE, "Legacy state-tax preference was not captured.");
        }
        var options = policy.prospective().orElseThrow();
        var state = stateFor(plan, policy);
        var entry = entryFor(policy, state);
        if (policy.independent().isPresent()) {
            try {
                IndependentTaxProjection.requireConfiguration(plan);
            } catch (UnsupportedOperationException unsupported) {
                return new FinancialCapabilityResolution(policy, facts, entry, state, Niit.UNAVAILABLE,
                        Optional.empty(), Boundary.CONFIGURATION, unsupported.getMessage());
            }
        }
        boolean modelsNiit = options.niitMode() == NiitCalculationMode.ON;
        var niit = modelsNiit ? Niit.STRICT : policy.independent().isPresent() ? Niit.EXPLICIT_OFF : Niit.LEGACY_OMITTED;
        if (state == State.OFF) {
            var federal = FederalRetirementCapability.inspect(plan, Bundled.GOVERNMENT.rules(), modelsNiit);
            var boundary = federal.restriction() == null ? Boundary.EXECUTION_REQUIRED
                    : federal.restriction() == SpousalIraRmdUnavailable.Reason.TAX_SOURCE_ATTRIBUTION_UNSUPPORTED
                    ? Boundary.SOURCE : Boundary.RETIREMENT;
            return new FinancialCapabilityResolution(policy, facts, entry, state,
                    federal.profile() == FederalRetirementCapability.Profile.BOUNDED_NIIT ? Niit.BOUNDED : niit,
                    Optional.of(federal), boundary, federal.detail());
        }
        if (state == State.ESTIMATOR) {
            if (IndependentTaxProjection.usesBoundedEstimatorNiit(plan)) niit = Niit.BOUNDED;
            var review = policy.estimatorReadiness().orElseThrow();
            if (review != BasicStateTaxEstimatorAssumptions.Readiness.ACCEPTED) {
                return new FinancialCapabilityResolution(policy, facts, entry, state, niit, Optional.empty(),
                        Boundary.ESTIMATOR_REVIEW, review.name());
            }
        } else if (!facts.residence().productionAdmitted()) {
            return new FinancialCapabilityResolution(policy, facts, entry, state, niit, Optional.empty(),
                    Boundary.JURISDICTION, "No production calculator for " + facts.residence().name());
        } else {
            try {
                if (IndependentTaxProjection.usesBoundedDetailedNiit(plan)) niit = Niit.BOUNDED;
                ConditionalBenefitAdmission.requireDeterministicSupported(plan, modelsNiit, niit == Niit.BOUNDED);
            } catch (NiitUnsupportedInputException | ConditionalBenefitAdmission.UnsupportedExecutionException refusal) {
                return new FinancialCapabilityResolution(policy, facts, entry, state, niit, Optional.empty(),
                        Boundary.SOURCE, refusal.getMessage());
            }
        }
        return new FinancialCapabilityResolution(policy, facts, entry, state, niit, Optional.empty(),
                Boundary.EXECUTION_REQUIRED, "");
    }
}
