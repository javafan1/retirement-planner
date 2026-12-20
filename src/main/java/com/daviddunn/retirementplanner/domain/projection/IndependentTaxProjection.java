package com.daviddunn.retirementplanner.domain.projection;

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
import com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode;
import com.daviddunn.retirementplanner.domain.tax.TaxCalculationOptions;
import com.daviddunn.retirementplanner.domain.tax.TaxFundingCalculator;

import java.util.Objects;

/** Bounded independent tax-policy execution using the certified retirement capability. */
public final class IndependentTaxProjection {
    private IndependentTaxProjection() { }

    /** Only these fresh federal requests need evidence beyond the strict V4 contract. */
    public enum FederalScope { STRICT_SUCCESSOR, BOUNDED }

    public static java.util.Optional<FederalScope> forwardScope(RetirementPlan plan) {
        var policy = plan.getIndependentTaxPolicy();
        if (policy == null || policy.options().stateMode() != StateIncomeTaxMode.OFF
                || policy.options().niitMode() != NiitCalculationMode.ON) {
            return java.util.Optional.empty();
        }
        // Comprehensive retirement and Brokerage portfolios cannot be priced by strict V4.
        // Select before execution. A failed strict calculation is never retried as bounded.
        if (ProjectionEngine.hasPositiveBrokerage(plan)
                && plan.getAccountPortfolio().getAccounts().stream().anyMatch(account ->
                        SpousalInheritanceAdmission.hasFinancialExposure(account)
                                && (account.getType().isRothEmployerPlan()
                                    || account.getType().isSubjectToOwnerRmd()
                                        && account.getType() != AccountType.TRADITIONAL_IRA))) {
            return java.util.Optional.of(FederalScope.BOUNDED);
        }
        if (ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(plan)
                && FederalRetirementIntegration.supportsStrictIraSuccession(plan)) {
            return java.util.Optional.of(FederalScope.STRICT_SUCCESSOR);
        }
        return java.util.Optional.empty();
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
        requireCapability(plan, options, engine);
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
        requireCapability(plan, options, engine);
        var outcome = federalOnly ? engine.projectFederalOnly(plan) : engine.projectLiveNormalWithoutSpousalTreatment(plan);
        return new Result(options, residence, outcome);
    }

    /** OFF/OFF compositions using pretax or employer succession, including the verified divisor path. */
    static boolean supportsPretaxOrEmployerSuccession(RetirementPlan plan, FederalRetirementDecision decision) {
        if (decision.status() != FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED) return false;
        if (RothConversionRequest.usesVersionedExecution(plan.getRothConversionRequest())) {
            return plan.getConditionalBenefits().isEmpty() && FederalRetirementIntegration.ordinaryIraSources(plan);
        }
        if (!FederalRetirementIntegration.supportsTaxSources(plan)) return false;
        var accounts = plan.getAccountPortfolio().getAccounts();
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(),
                plan.getPlanningAssumptions().getDeathScenarioAssumptions(), java.util.Optional.empty());
        if (accounts.stream().anyMatch(account -> account.getType() == AccountType.ROTH_IRA)) {
            // A surviving owner's IRA can receive a designated Roth rollover. Original Roth IRA
            // succession remains separate. The federal worker verifies each source and destination.
            if (accounts.stream().anyMatch(account -> account.getType() == AccountType.ROTH_IRA
                    && !deaths.isAlive(account.getOwnership(), decision.year()))) return false;
            return FederalRetirementIntegration.ordinaryIraSources(plan)
                    || accounts.stream().anyMatch(account -> account.getType().isRothEmployerPlan()
                            && account.getType().requiresExpandedEmployerFederalProfile()
                            && SpousalInheritanceAdmission.hasFinancialExposure(account)
                            && !deaths.isAlive(account.getOwnership(), decision.year()));
        }
        if (accounts.stream().anyMatch(account -> account.getType() == AccountType.ROLLOVER_IRA)) {
            return accounts.stream().allMatch(account -> switch (account.getType()) {
                case ROLLOVER_IRA, CHECKING -> true;
                default -> false;
            });
        }
        // One employer family with its own minimums and an optional survivor IRA.
        var employer = accounts.stream().map(account -> account.getType())
                .filter(AccountType::isPretaxEmployerPlan).findFirst().orElse(null);
        if (employer != null) {
            return accounts.stream().allMatch(account -> switch (account.getType()) {
                case TRADITIONAL_401K, TRADITIONAL_403B, TRADITIONAL_GOVERNMENTAL_457B ->
                        account.getType() == employer;
                case TRADITIONAL_IRA -> deaths.isAlive(account.getOwnership(), decision.year());
                case CHECKING -> true;
                default -> false;
            });
        }
        return accounts.stream().allMatch(account -> switch (account.getType()) {
            case TRADITIONAL_IRA, SEP_IRA, SIMPLE_IRA, CHECKING, BROKERAGE -> true;
            default -> false;
        });
    }

    private static void requireCapability(RetirementPlan plan, TaxCalculationOptions options, ProjectionEngine engine) {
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

        // The federal worker validates the actual election, chronology and source authority.
        if (options.stateMode() == StateIncomeTaxMode.OFF && plan.getIndependentTaxPolicy() != null
                && options.equals(plan.getIndependentTaxPolicy().options())
                && (options.niitMode() == NiitCalculationMode.ON || !plan.getConditionalBenefits().isEmpty())
                && FederalRetirementIntegration.ordinaryIraSources(plan)) return;

        if (options.stateMode() == StateIncomeTaxMode.OFF && options.niitMode() == NiitCalculationMode.OFF) {
            var decision = engine.federalOnlyRetirementDecision(plan);
            if (decision.status() == FederalRetirementDecision.Status.NO_FEDERAL_SUCCESSION_REQUIRED
                    || supportsPretaxOrEmployerSuccession(plan, decision)
                    || decision.status() == FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED
                        && SpousalIraRmdPolicy.originalRothRequest(plan, decision.election())) return;
            if (plan.getFinancialCalculationMode() != FinancialCalculationMode.BASIC)
                throw new UnsupportedOperationException("Federal-only execution without NIIT requires the certified Basic retirement capability.");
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
