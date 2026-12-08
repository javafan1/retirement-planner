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

/** Bounded deterministic execution. No controller, history or analyzer publication route. */
public final class IndependentTaxProjection {
    private IndependentTaxProjection() { }

    record Result(TaxCalculationOptions options, StateTaxJurisdiction residence, ProjectionExecutionResult outcome) { }

    public static ProjectionExecutionResult executeFrozenFederalNiit(RetirementPlan plan,
            com.daviddunn.retirementplanner.domain.rules.GovernmentRules governmentRules,
            com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules niitRules) {
        var policy = Objects.requireNonNull(plan.getIndependentTaxPolicy(), "Independent tax policy required.");
        policy.requireFederalNiit();
        if (plan.getFinancialCalculationMode() != FinancialCalculationMode.ADVANCED) {
            throw new UnsupportedOperationException("Independent execution requires the certified Advanced retirement capability.");
        }
        return ProjectionEngine.forFrozenFederalNiit(new TaxFundingCalculator().withFrozenNiitRules(niitRules),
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
        // Keep existing retirement capability gates independent of the new NIIT choice.
        if (plan.getFinancialCalculationMode() != FinancialCalculationMode.ADVANCED) {
            throw new UnsupportedOperationException("Independent execution requires the existing explicit Advanced retirement profile.");
        }
        if (detailedMichigan && plan.getAccountPortfolio().getAccounts().stream().anyMatch(account ->
                account.getType().getTaxTreatment() == TaxTreatment.TAXABLE && account.getCurrentBalance().signum() > 0)) {
            throw new UnsupportedOperationException("Independent Michigan execution does not admit unclassified brokerage balances.");
        }
        var engine = ProjectionEngine.forIndependentTaxPolicy(new TaxFundingCalculator().withNiitMode(options.niitMode()));
        var outcome = federalOnly ? engine.projectFederalOnly(plan) : engine.projectLiveNormalWithoutSpousalTreatment(plan);
        return new Result(options, residence, outcome);
    }
}
