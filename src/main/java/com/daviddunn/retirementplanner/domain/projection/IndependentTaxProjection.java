package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.model.TaxTreatment;
import com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode;
import com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode;
import com.daviddunn.retirementplanner.domain.tax.TaxCalculationOptions;
import com.daviddunn.retirementplanner.domain.tax.TaxFundingCalculator;

import java.util.Objects;

/** Bounded independent tax-policy execution using the certified retirement capability. */
public final class IndependentTaxProjection {
    private IndependentTaxProjection() { }

    record Result(TaxCalculationOptions options, StateTaxJurisdiction residence, ProjectionExecutionResult outcome) { }

    public static ProjectionExecutionResult executeFrozen(RetirementPlan plan,
            com.daviddunn.retirementplanner.domain.rules.GovernmentRules governmentRules,
            com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules niitRules) {
        var policy = Objects.requireNonNull(plan.getIndependentTaxPolicy(), "Independent tax policy required.");
        policy.requireSupported(plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction());
        var funding = new TaxFundingCalculator();
        if (policy.options().stateMode() == StateIncomeTaxMode.OFF && policy.options().niitMode() == NiitCalculationMode.OFF) {
            if (plan.getFinancialCalculationMode() != FinancialCalculationMode.BASIC)
                throw new UnsupportedOperationException("Federal-only execution without NIIT requires the certified Basic retirement capability.");
            if (niitRules != null) throw new IllegalArgumentException("NIIT off cannot bind NIIT rules.");
            return ProjectionEngine.forFrozenIndependentTaxPolicy(funding.withNiitMode(NiitCalculationMode.OFF),
                    governmentRules, ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(plan)).projectFederalOnly(plan);
        }
        boolean detailed = policy.options().stateMode() == StateIncomeTaxMode.FIFTY_STATES;
        requireCapability(plan, detailed);
        if (detailed && !policy.detailedMichiganRequested()) {
            return ProjectionEngine.forFrozenIndependentTaxPolicy(funding.withFrozenNiitRules(niitRules),
                    governmentRules).projectLiveNormalWithoutSpousalTreatment(plan);
        }
        if (policy.detailedMichiganRequested()) {
            if (niitRules != null) throw new IllegalArgumentException("Michigan with NIIT off cannot bind NIIT rules.");
            return ProjectionEngine.forFrozenIndependentTaxPolicy(funding.withNiitMode(NiitCalculationMode.OFF),
                    governmentRules).projectLiveNormalWithoutSpousalTreatment(plan);
        }
        return ProjectionEngine.forFrozenIndependentTaxPolicy(funding.withFrozenNiitRules(niitRules),
                governmentRules).projectFederalOnly(plan);
    }

    static Result execute(RetirementPlan plan, TaxCalculationOptions options) {
        Objects.requireNonNull(plan, "Retirement plan is required.");
        Objects.requireNonNull(options, "Independent tax options are required.");
        var residence = plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction();
        boolean federalOnly = options.stateMode() == StateIncomeTaxMode.OFF
                && options.niitMode() == NiitCalculationMode.ON;
        boolean detailedMichigan = options.stateMode() == StateIncomeTaxMode.FIFTY_STATES
                && options.niitMode() == NiitCalculationMode.OFF && residence == StateTaxJurisdiction.MI;
        if (!federalOnly && !detailedMichigan) {
            throw new UnsupportedOperationException("Independent tax execution is limited to federal-only NIIT or detailed Michigan without NIIT.");
        }
        requireCapability(plan, detailedMichigan);
        var engine = ProjectionEngine.forIndependentTaxPolicy(new TaxFundingCalculator().withNiitMode(options.niitMode()));
        var outcome = federalOnly ? engine.projectFederalOnly(plan) : engine.projectLiveNormalWithoutSpousalTreatment(plan);
        return new Result(options, residence, outcome);
    }

    private static void requireCapability(RetirementPlan plan, boolean detailedMichigan) {
        if (plan.getFinancialCalculationMode() != FinancialCalculationMode.ADVANCED) {
            throw new UnsupportedOperationException("Independent execution requires the existing explicit Advanced retirement profile.");
        }
        if (detailedMichigan && plan.getAccountPortfolio().getAccounts().stream().anyMatch(account ->
                account.getType().getTaxTreatment() == TaxTreatment.TAXABLE && account.getCurrentBalance().signum() > 0)) {
            throw new UnsupportedOperationException("Independent Michigan execution does not admit unclassified brokerage balances.");
        }
    }
}
