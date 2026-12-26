package com.daviddunn.retirementplanner.app.projection;

import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.tax.*;

import java.util.Objects;
import java.util.Optional;

/** Read-only interpretation at the plan / accepted-result boundary. No admission, pricing or replay. */
public sealed interface TaxPolicyResolution {
    Optional<FinancialCalculationMode> rawMode();
    Optional<IndependentPlanTaxPolicy> independent();

    /** Explicit estimator selection only. Review and worker admission are still required. */
    static boolean independentEstimatorWithoutNiit(RetirementPlan plan) {
        var policy = plan == null ? null : plan.getIndependentTaxPolicy();
        return policy != null && policy.options().stateMode() == StateIncomeTaxMode.ESTIMATOR
                && policy.options().niitMode() == NiitCalculationMode.OFF;
    }

    /**
     * The two optional source fields preserve explicit Basic/Advanced, absence and coexistence.
     * With missing mode the setting can describe a prospective calculation while intent stays ambiguous.
     * Readiness describes the assumptions only. None of these fields promises execution support.
     */
    record Fresh(
            Optional<FinancialCalculationMode> rawMode,
            Optional<IndependentPlanTaxPolicy> independent,
            Optional<Boolean> applicablePreference,
            LegacyTaxPolicyCompatibility.Interpretation intent,
            Optional<TaxCalculationOptions> prospective,
            Optional<BasicStateTaxEstimatorAssumptions.Readiness> estimatorReadiness) implements TaxPolicyResolution {
        public Fresh {
            Objects.requireNonNull(rawMode);
            Objects.requireNonNull(independent);
            Objects.requireNonNull(applicablePreference);
            Objects.requireNonNull(intent);
            Objects.requireNonNull(prospective);
            Objects.requireNonNull(estimatorReadiness);
        }
    }

    /** Null means no captured setting. Never apply the preference to an independent request. */
    static Fresh fresh(RetirementPlan plan, Boolean stateTaxesEnabled) {
        Objects.requireNonNull(plan);
        var mode = plan.getFinancialCalculationMode();
        var policy = plan.getIndependentTaxPolicy();
        var preference = policy == null ? stateTaxesEnabled : null;
        var intent = policy == null
                ? LegacyTaxPolicyCompatibility.interpret(LegacyTaxPolicyCompatibility.Source.FRESH_CONFIGURATION,
                        mode, preference)
                : new LegacyTaxPolicyCompatibility.ConfiguredIntent(policy.options());

        Optional<TaxCalculationOptions> prospective = Optional.empty();
        if (intent instanceof LegacyTaxPolicyCompatibility.ConfiguredIntent configured) {
            prospective = Optional.of(configured.options());
        } else if (mode == null && preference != null) {
            // Only explicit Basic selects the estimator. An annuity can imply guarded NIIT
            // without satisfying any branch that checks for an explicit Advanced mode.
            prospective = Optional.of(new TaxCalculationOptions(
                    preference ? StateIncomeTaxMode.FIFTY_STATES : StateIncomeTaxMode.OFF,
                    FinancialCalculationPolicy.modelsNiit(plan) ? NiitCalculationMode.ON : NiitCalculationMode.OFF));
        }
        var readiness = prospective.filter(pair -> pair.stateMode() == StateIncomeTaxMode.ESTIMATOR)
                .map(pair -> BasicStateTaxEstimatorAssumptions.readiness(plan.getBasicStateTaxEstimatorAssumptions(),
                        plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction()));
        return new Fresh(Optional.ofNullable(mode), Optional.ofNullable(policy),
                Optional.ofNullable(preference), intent, prospective, readiness);
    }

    /** Evidence identifies one accepted run. It cannot establish original legacy user intent. */
    record Historical(
            Optional<FinancialCalculationMode> rawMode,
            Optional<IndependentPlanTaxPolicy> independent,
            int authority,
            int annualSchema,
            String provenance,
            String inputDigest) implements TaxPolicyResolution {
        public Historical {
            Objects.requireNonNull(rawMode);
            Objects.requireNonNull(independent);
            Objects.requireNonNull(provenance);
            Objects.requireNonNull(inputDigest);
        }
    }

    /** Read the selected role's validated inputs. No editable plan or current setting applies. */
    static Historical historical(CompleteProjectionSnapshot accepted) {
        var inputs = Objects.requireNonNull(accepted).restoreInputs();
        return new Historical(Optional.ofNullable(inputs.getFinancialCalculationMode()),
                Optional.ofNullable(inputs.getIndependentTaxPolicy()), accepted.version(),
                accepted.annual().schemaVersion(), accepted.provenance(), accepted.inputDigest());
    }
}
