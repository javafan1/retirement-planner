package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.PersonReference;
import com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission;
import com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityTerms;
import com.daviddunn.retirementplanner.domain.income.Pension;
import com.daviddunn.retirementplanner.domain.income.PensionPlanClassification;
import com.daviddunn.retirementplanner.domain.income.RetirementIncomeSourceOrigin;
import com.daviddunn.retirementplanner.domain.income.SocialSecurityIncome;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.DeathScenario;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.model.TaxTreatment;
import com.daviddunn.retirementplanner.domain.model.WithdrawalStrategyType;
import com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency;
import com.daviddunn.retirementplanner.domain.roth.RothConversionStopRule;
import com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.tax.BoundedNiitAuthority;
import com.daviddunn.retirementplanner.domain.tax.IndependentPlanTaxPolicy;
import com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode;
import com.daviddunn.retirementplanner.domain.tax.PensionNiitPolicy;
import com.daviddunn.retirementplanner.domain.tax.NiitUnsupportedInputException;
import com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode;
import com.daviddunn.retirementplanner.domain.tax.TaxCalculationOptions;
import com.daviddunn.retirementplanner.domain.tax.TaxFundingCalculator;

import java.util.EnumSet;
import java.util.Objects;

/** Bounded independent tax-policy execution using the certified retirement capability. */
public final class IndependentTaxProjection {
    private IndependentTaxProjection() { }

    private static final class DetailedAdapters {
        private static final com.daviddunn.retirementplanner.domain.tax.state.ProductionStateTaxService SERVICE =
                new com.daviddunn.retirementplanner.domain.tax.state.ProductionStateTaxService();
    }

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

    /** V4 Detailed preserves strict ordinary histories. Mixed products alone establish
     * bounded pricing only within a supported Detailed succession profile. */
    public static boolean usesBoundedDetailedNiit(RetirementPlan plan) {
        var policy = plan.getIndependentTaxPolicy();
        return policy != null && policy.detailedRequested() && policy.options().niitMode() == NiitCalculationMode.ON
                && (ProjectionEngine.hasExcludedOpeningSource(plan) || DetailedRetirementProfile.select(plan).isPresent())
                && niitScope(plan).orElse(null) == FederalScope.BOUNDED;
    }

    // V4 state calculations share federal source classification, not federal dispatch.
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

    private static boolean ordinarySingle(RetirementPlan plan) {
        return !plan.getHousehold().hasSpouse()
                && plan.getPlanningAssumptions().getTaxAssumptions().getFilingStatus() == FilingStatus.SINGLE
                && plan.getConditionalBenefits().isEmpty()
                && plan.getAccountPortfolio().getAccounts().stream().allMatch(a ->
                        a.getOwnership() == AccountOwnership.PRIMARY && a.getOpeningRmdAccountData() == null);
    }

    private static boolean ordinarySingleIra(RetirementPlan plan) {
        var accounts = plan.getAccountPortfolio().getAccounts();
        var conversion = plan.getRothConversionRequest();
        return accounts.size() == 1 && accounts.getFirst().getType() == AccountType.TRADITIONAL_IRA
                && ordinarySingle(plan) && plan.getHousehold().getPrimaryPerson().getIncomeSources().isEmpty()
                && (conversion == null || !conversion.isEnabled());
    }

    private static boolean sharedDetailedProfile(RetirementPlan plan) {
        return ordinarySingleIra(plan) || sharedZeroAnnuity(plan);
    }

    private static boolean sharedZeroAnnuity(RetirementPlan plan) {
        var assumptions = plan.getPlanningAssumptions();
        var household = plan.getHousehold();
        if (!assumptions.getStateTaxAssumptions().jurisdiction().usesNoGeneralIndividualIncomeTaxModel()
                || !household.hasSpouse()
                || assumptions.getTaxAssumptions().getFilingStatus() != FilingStatus.MARRIED_FILING_JOINTLY
                || assumptions.getDeathScenarioAssumptions().getDeathScenario() != DeathScenario.BOTH_SURVIVE
                || plan.getConditionalBenefits().size() != 1) return false;

        // Only the domestic single-life contract. The worker validates dates and remaining basis.
        var payment = plan.getConditionalBenefits().getFirst();
        if (payment.recipient() != PersonReference.PRIMARY || payment.annuityTerms() == null
                || payment.annuityTerms().qualification() != NonqualifiedAnnuityTerms.Qualification
                        .DOMESTIC_STANDARD_DEDUCTION_GENERAL_RULE_FIXED_SINGLE_LIFE_V1) return false;

        var required = EnumSet.of(AccountType.TRADITIONAL_IRA, AccountType.ROTH_IRA, AccountType.BROKERAGE);
        for (var account : plan.getAccountPortfolio().getAccounts()) {
            if (account.getOwnership() != AccountOwnership.PRIMARY || account.getOpeningRmdAccountData() != null
                    || !required.remove(account.getType())
                    || account.getType() == AccountType.BROKERAGE && account.getCurrentBalance().signum() <= 0) return false;
        }
        return required.isEmpty() && supportedAnnuityIncome(plan);
    }

    private static boolean supportedAnnuityIncome(RetirementPlan plan) {
        var conversion = plan.getRothConversionRequest();
        boolean converts = conversion != null && conversion.isEnabled();
        if (converts && (conversion.getStrategy() != RothConversionStrategy.FIXED_AMOUNT
                || conversion.getFrequency() != RothConversionFrequency.ONE_TIME
                || conversion.getStopRule() != RothConversionStopRule.NEVER
                || conversion.getScheduling() != null)) return false;

        boolean pensionIncluded = false;
        for (var person : plan.getHousehold().peopleByOwner().entrySet()) {
            for (var income : person.getValue().getIncomeSources()) {
                if (income.getOwnership() != person.getKey()) return false;
                if (income instanceof SocialSecurityIncome ss && ss.getFullRetirementMonthlyBenefit().signum() == 0) continue;
                if (!converts || pensionIncluded || !(income instanceof Pension pension)
                        || pension.getOwnership() != AccountOwnership.PRIMARY
                        || pension.getSourceOrigin() != RetirementIncomeSourceOrigin.UNKNOWN
                        || pension.getPlanClassification() != PensionPlanClassification.UNKNOWN
                        || pension.getSurvivorMonthlyBenefit() != null && pension.getSurvivorMonthlyBenefit().signum() != 0) {
                    return false;
                }
                pensionIncluded = true;
            }
        }
        return true;
    }

    /** Shared by preflight, controlled admission and frozen replay, before any legacy profile checks. */
    public static void requireConfiguration(RetirementPlan plan) {
        var policy = Objects.requireNonNull(plan.getIndependentTaxPolicy(), "Independent tax policy required.");
        var residence = plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction();
        policy.requireSupported(residence);
        // Profile selection can reject a pension origin even before the first payment.
        if (policy.detailedRequested() && PensionNiitPolicy.applies(policy)) {
            PensionNiitPolicy.requireSupported(policy, plan.getHousehold());
        }
        var retirement = DetailedRetirementProfile.select(plan);
        if (retirement.isPresent()) {
            DetailedAdapters.SERVICE.requireRetirement(residence, retirement.get());
            return;
        }
        if (policy.detailedRequested() && !sharedDetailedProfile(plan) && residence != StateTaxJurisdiction.MI) {
            throw new UnsupportedOperationException(IndependentPlanTaxPolicy.MICHIGAN_PROFILE_ONLY);
        }
    }

    public static ProjectionExecutionResult executeFrozen(RetirementPlan plan,
            com.daviddunn.retirementplanner.domain.rules.GovernmentRules governmentRules,
            com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules niitRules) {
        var policy = Objects.requireNonNull(plan.getIndependentTaxPolicy(), "Independent tax policy required.");
        requireConfiguration(plan);
        var options = policy.options();
        if (options.stateMode() == StateIncomeTaxMode.ESTIMATOR) {
            throw new UnsupportedOperationException("Estimator execution requires frozen reviewed assumptions.");
        }
        boolean federalOnly = options.stateMode() == StateIncomeTaxMode.OFF;
        boolean modeled = options.niitMode() == NiitCalculationMode.ON;
        if (modeled && niitRules == null) throw new IllegalArgumentException("NIIT requires frozen rules.");
        if (!modeled && niitRules != null) throw new IllegalArgumentException("NIIT off cannot bind NIIT rules.");
        var funding = new TaxFundingCalculator();
        if (usesBoundedDetailedNiit(plan)) {
            funding = funding.withBoundedNiit(niitRules, new BoundedNiitAuthority(plan.getAccountPortfolio().getAccounts()));
        } else {
            funding = modeled ? funding.withFrozenNiitRules(niitRules) : funding.withNiitMode(NiitCalculationMode.OFF);
        }
        var engine = ProjectionEngine.forFrozenIndependentTaxPolicy(
                funding,
                governmentRules, federalOnly && !modeled && ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(plan));
        requireCapability(plan, options);
        if (federalOnly && modeled) return engine.projectIndependentStrict(plan, null);
        return federalOnly ? engine.projectFederalOnly(plan) : projectDetailed(plan, engine, options);
    }

    private static ProjectionExecutionResult projectDetailed(RetirementPlan plan, ProjectionEngine engine,
            TaxCalculationOptions options) {
        var policy = plan.getIndependentTaxPolicy();
        if (policy != null && options.equals(policy.options()) && DetailedRetirementProfile.select(plan).isPresent()) {
            return engine.projectDetailedRetirement(plan);
        }
        if (policy != null && options.equals(policy.options()) && policy.detailedRequested() && sharedDetailedProfile(plan)) {
            if (FederalRetirementCapability.select(plan, engine) != FederalRetirementCapability.Profile.ORDINARY
                    || engine.federalRetirementDecision(plan).status()
                            != FederalRetirementDecision.Status.NO_FEDERAL_SUCCESSION_REQUIRED) {
                throw new UnsupportedOperationException("Detailed state settlement requires ordinary IRA treatment.");
            }
            return engine.projectWithOutcome(plan);
        }
        // Previously supported Michigan profiles retain their original retirement and source safeguards.
        if (plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction() != StateTaxJurisdiction.MI) {
            throw new UnsupportedOperationException(IndependentPlanTaxPolicy.MICHIGAN_PROFILE_ONLY);
        }
        return engine.projectLiveNormalWithoutSpousalTreatment(plan);
    }

    static Result execute(RetirementPlan plan, TaxCalculationOptions options) {
        Objects.requireNonNull(plan, "Retirement plan is required.");
        Objects.requireNonNull(options, "Independent tax options are required.");
        var residence = plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction();
        boolean federalOnly = options.stateMode() == StateIncomeTaxMode.OFF
                && options.niitMode() == NiitCalculationMode.ON;
        var policy = plan.getIndependentTaxPolicy();
        if (!federalOnly) {
            if (options.stateMode() != StateIncomeTaxMode.FIFTY_STATES || options.niitMode() != NiitCalculationMode.OFF) {
                throw new UnsupportedOperationException("Independent execution requires federal NIIT or supported detailed state tax without NIIT.");
            }
            if (policy != null && options.equals(policy.options())) {
                requireConfiguration(plan);
            } else if (residence != StateTaxJurisdiction.MI) {
                throw new UnsupportedOperationException("Shared detailed execution requires a matching independent plan policy.");
            }
        }
        var engine = ProjectionEngine.forIndependentTaxPolicy(new TaxFundingCalculator().withNiitMode(options.niitMode()));
        requireCapability(plan, options);
        // Options-only callers have no independent plan authority for a specialist profile.
        var outcome = !federalOnly ? projectDetailed(plan, engine, options)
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
        requireConfiguration(plan);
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

        if (ordinarySingleIra(plan) || policy != null && options.equals(policy.options())
                && policy.detailedRequested()
                && (sharedZeroAnnuity(plan) || DetailedRetirementProfile.select(plan).isPresent())) return;

        var accounts = plan.getAccountPortfolio().getAccounts();
        var income = plan.getHousehold().getPrimaryPerson().getIncomeSources();
        var conversion = plan.getRothConversionRequest();
        boolean converts = conversion != null && conversion.isEnabled();

        boolean independentDetailed = policy != null && options.equals(policy.options()) && policy.detailedRequested();
        if (!independentDetailed && plan.getFinancialCalculationMode() != FinancialCalculationMode.ADVANCED) {
            throw new UnsupportedOperationException("Independent execution requires the existing explicit Advanced retirement profile.");
        }
        if (options.stateMode() == StateIncomeTaxMode.FIFTY_STATES && accounts.stream().anyMatch(account ->
                account.getType().getTaxTreatment() == TaxTreatment.TAXABLE && account.getCurrentBalance().signum() > 0)) {
            // Michigan only (jurisdiction validated above). Brokerage proceeds have unknown gains.
            if ((options.niitMode() == NiitCalculationMode.OFF || independentDetailed && usesBoundedDetailedNiit(plan))
                    && ordinarySingle(plan)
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
