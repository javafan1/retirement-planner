package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission;
import com.daviddunn.retirementplanner.domain.income.SocialSecurityIncome;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.model.TaxTreatment;
import com.daviddunn.retirementplanner.domain.model.WithdrawalStrategyType;
import com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency;
import com.daviddunn.retirementplanner.domain.roth.RothConversionRequest;
import com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode;
import com.daviddunn.retirementplanner.domain.tax.NiitUnsupportedInputException;
import com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode;
import com.daviddunn.retirementplanner.domain.tax.TaxCalculationOptions;
import com.daviddunn.retirementplanner.domain.tax.TaxFundingCalculator;

import java.util.Objects;

/** Bounded independent tax-policy execution using the certified retirement capability. */
public final class IndependentTaxProjection {
    private IndependentTaxProjection() { }

    /** Only these fresh federal requests need evidence beyond the strict V4 contract. */
    public enum FederalScope { STRICT_SUCCESSOR, BOUNDED }

    static boolean hasSpecialistProducts(RetirementPlan plan) {
        return plan.getAccountPortfolio().getAccounts().stream().anyMatch(account -> isSpecialist(account.getType()));
    }

    private static boolean isSpecialist(AccountType type) {
        return type.isSepOrSimpleIra() || type == AccountType.ROLLOVER_IRA
                || type.isPretaxEmployerPlan() || type.isRothEmployerPlan();
    }

    public static java.util.Optional<FederalScope> forwardScope(RetirementPlan plan) {
        var policy = plan.getIndependentTaxPolicy();
        if (policy == null || policy.options().stateMode() != StateIncomeTaxMode.OFF
                || policy.options().niitMode() != NiitCalculationMode.ON) {
            return java.util.Optional.empty();
        }
        return niitScope(plan);
    }

    public static boolean usesBoundedEstimatorNiit(RetirementPlan plan) {
        var policy = plan.getIndependentTaxPolicy();
        return policy != null && policy.estimatorRequested() && policy.options().niitMode() == NiitCalculationMode.ON
                && niitScope(plan).orElse(null) == FederalScope.BOUNDED;
    }

    // T04 shares the federal classification, but keeps the estimator's V4 replay contract.
    static java.util.Optional<FederalScope> niitScope(RetirementPlan plan) {
        var death = FederalRetirementDecision.exposedDeath(plan);
        boolean specialist = hasSpecialistProducts(plan);
        // Strict IRA succession covers a mixed Roth schedule when the deceased has an
        // exposed Traditional IRA. A survivor's IRA cannot establish that authority.
        boolean originalRoth = death.isPresent() && !specialist
                && ProjectionEngine.hasExposedRothIraAtDeath(plan, death.getAsInt())
                && !FederalRetirementIntegration.ordinaryIraSources(plan);
        // Empty specialist placeholders alone do not move an ordinary V4 request to V10.
        // The ordinary IRA schedules above keep their strict receipts even with an empty Brokerage.
        boolean mixed = specialist && (death.isPresent() || plan.getAccountPortfolio().getAccounts().stream()
                .anyMatch(account -> isSpecialist(account.getType()) && SpousalInheritanceAdmission.hasFinancialExposure(account)))
                && ProjectionEngine.requiresMixedFederalNiit(plan, death);
        // Mixed specialist inputs already use the bounded profile's source guards.
        // For ordinary inputs preserve the established diagnostics for ineligible income and schedules.
        if ((ProjectionEngine.hasExcludedOpeningSource(plan) || originalRoth || mixed)
                && (specialist || supportsBoundedSources(plan, death.isPresent()))) {
            return java.util.Optional.of(FederalScope.BOUNDED);
        }
        // Specialist succession freezes Single Life even for Owner elections. A post-RBD
        // employer rollover can require a beneficiary minimum before the transfer.
        if ((specialist && death.isPresent())
                || (ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(plan)
                    && FederalRetirementIntegration.supportsStrictIraSuccession(plan))) {
            return java.util.Optional.of(FederalScope.STRICT_SUCCESSOR);
        }
        return java.util.Optional.empty();
    }

    private static boolean supportsBoundedSources(RetirementPlan plan, boolean succession) {
        if (succession && !FederalRetirementIntegration.supportedSchedule(plan)) return false;
        try {
            NonqualifiedAnnuityAdmission.requireBoundedFederalSupported(plan);
            return true;
        } catch (NiitUnsupportedInputException unsupported) {
            // Preserve the existing refusal. No execution or fallback pricing occurs here.
            return false;
        }
    }

    record Result(TaxCalculationOptions options, StateTaxJurisdiction residence, ProjectionExecutionResult outcome) { }

    public static ProjectionExecutionResult executeFrozen(RetirementPlan plan,
            com.daviddunn.retirementplanner.domain.rules.GovernmentRules governmentRules,
            com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules niitRules) {
        var policy = Objects.requireNonNull(plan.getIndependentTaxPolicy(), "Independent tax policy required.");
        policy.requireSupported(plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction());
        var options = policy.options();
        if (options.stateMode() == StateIncomeTaxMode.ESTIMATOR) {
            throw new UnsupportedOperationException("Estimator execution requires frozen reviewed assumptions.");
        }
        boolean federalOnly = options.stateMode() == StateIncomeTaxMode.OFF;
        boolean modeled = options.niitMode() == NiitCalculationMode.ON;
        if (!modeled && niitRules != null) throw new IllegalArgumentException("NIIT off cannot bind NIIT rules.");
        var funding = new TaxFundingCalculator();
        var engine = ProjectionEngine.forFrozenIndependentTaxPolicy(
                modeled ? funding.withFrozenNiitRules(niitRules) : funding.withNiitMode(NiitCalculationMode.OFF),
                governmentRules, federalOnly && !modeled && ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(plan));
        requireCapability(plan, options);
        if (federalOnly && modeled) return engine.projectIndependentStrict(plan, null);
        return federalOnly ? engine.projectFederalOnly(plan) : engine.projectLiveNormalWithoutSpousalTreatment(plan);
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
        var engine = ProjectionEngine.forIndependentTaxPolicy(new TaxFundingCalculator().withNiitMode(options.niitMode()));
        requireCapability(plan, options);
        // Options-only callers have no independent plan authority for a specialist profile.
        var policy = plan.getIndependentTaxPolicy();
        var outcome = !federalOnly ? engine.projectLiveNormalWithoutSpousalTreatment(plan)
                : policy != null && options.equals(policy.options()) ? engine.projectIndependentStrict(plan, null)
                : engine.projectFederalOnly(plan);
        return new Result(options, residence, outcome);
    }

    /** Read-only preview of the same preliminary check used by detailed execution. */
    public static void requireDetailedProfile(RetirementPlan plan) {
        var policy = Objects.requireNonNull(plan.getIndependentTaxPolicy());
        if (policy.options().stateMode() != StateIncomeTaxMode.FIFTY_STATES) {
            throw new IllegalArgumentException("A detailed state policy is required.");
        }
        policy.requireSupported(plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction());
        requireCapability(plan, policy.options());
    }

    private static void requireCapability(RetirementPlan plan, TaxCalculationOptions options) {
        // Explicit federal execution binds the selected worker and its own source,
        // retirement and frozen-rule checks. Only compatibility callers need a raw mode.
        var policy = plan.getIndependentTaxPolicy();
        if (options.stateMode() == StateIncomeTaxMode.OFF
                && (options.niitMode() == NiitCalculationMode.OFF || policy != null && options.equals(policy.options()))) {
            return;
        }

        var accounts = plan.getAccountPortfolio().getAccounts();
        var income = plan.getHousehold().getPrimaryPerson().getIncomeSources();
        var conversion = plan.getRothConversionRequest();
        boolean converts = conversion != null && conversion.isEnabled();
        boolean ordinary = !plan.getHousehold().hasSpouse()
                && plan.getPlanningAssumptions().getTaxAssumptions().getFilingStatus() == FilingStatus.SINGLE
                && plan.getConditionalBenefits().isEmpty()
                && accounts.stream().allMatch(a -> a.getOwnership() == AccountOwnership.PRIMARY
                        && a.getOpeningRmdAccountData() == null);

        // A single original IRA has no succession, expanded product or source qualification dependency.
        if (ordinary && accounts.size() == 1 && accounts.getFirst().getType() == AccountType.TRADITIONAL_IRA
                && income.isEmpty() && !converts) {
            return;
        }

        if (plan.getFinancialCalculationMode() != FinancialCalculationMode.ADVANCED) {
            throw new UnsupportedOperationException("Independent execution requires the existing explicit Advanced retirement profile.");
        }
        if (options.stateMode() == StateIncomeTaxMode.FIFTY_STATES && accounts.stream().anyMatch(account ->
                account.getType().getTaxTreatment() == TaxTreatment.TAXABLE && account.getCurrentBalance().signum() > 0)) {
            // Michigan only (jurisdiction validated above). Brokerage proceeds have unknown gains.
            if (options.niitMode() == NiitCalculationMode.OFF && ordinary
                    && plan.getPlanningAssumptions().getWithdrawalAssumptions().getWithdrawalStrategyType()
                            == WithdrawalStrategyType.TAXABLE_FIRST
                    && (!converts || conversion.getStrategy() == RothConversionStrategy.FIXED_AMOUNT
                            && conversion.getFrequency() == RothConversionFrequency.ONE_TIME
                            && conversion.getScheduling() == null)
                    && income.stream().allMatch(SocialSecurityIncome.class::isInstance)
                    && accounts.stream().allMatch(account -> switch (account.getType()) {
                        case BROKERAGE, TRADITIONAL_IRA, ROTH_IRA -> true;
                        default -> false;
                    })) return;
            throw new UnsupportedOperationException("Independent Michigan execution does not admit unclassified brokerage balances.");
        }
    }
}
