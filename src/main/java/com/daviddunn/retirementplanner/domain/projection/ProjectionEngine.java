package com.daviddunn.retirementplanner.domain.projection;

import java.util.Optional;
import java.util.Set;
import java.util.function.Consumer;
import com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.TaxCharacter;
import com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitAdmission;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.estate.AfterTaxEstateCalculator;
import com.daviddunn.retirementplanner.domain.financial.Account;
import com.daviddunn.retirementplanner.domain.financial.Expense;
import com.daviddunn.retirementplanner.domain.income.Pension;
import com.daviddunn.retirementplanner.domain.income.HouseholdPensionIncomeCalculator;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy;
import com.daviddunn.retirementplanner.domain.roth.SurvivorIraConversionSources;
import com.daviddunn.retirementplanner.domain.rules.FederalTaxBracket;
import com.daviddunn.retirementplanner.domain.rules.FederalTaxRules;
import com.daviddunn.retirementplanner.domain.income.SocialSecurityIncome;
import com.daviddunn.retirementplanner.domain.income.HouseholdSocialSecurityResult;

import com.daviddunn.retirementplanner.domain.financial.ExpenseType;
import com.daviddunn.retirementplanner.domain.income.IncomeSource;
import com.daviddunn.retirementplanner.domain.medicare.MedicarePremiumCalculation;
import com.daviddunn.retirementplanner.domain.medicare.MedicarePremiumCalculator;
import com.daviddunn.retirementplanner.domain.rmd.HouseholdRmdCalculator;
import com.daviddunn.retirementplanner.domain.rmd.HouseholdRmdResult;
import com.daviddunn.retirementplanner.domain.rmd.RmdBalanceSnapshot;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdCalculation;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdCalculator;
import com.daviddunn.retirementplanner.domain.rules.GovernmentRules;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdMembership;
import com.daviddunn.retirementplanner.domain.retirementownership.Spousal401kRollover;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import static com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Purpose.TAX_FUNDING;
import com.daviddunn.retirementplanner.domain.tax.*;
import com.daviddunn.retirementplanner.domain.tax.state.ArkansasRecipientDiagnostic;
import com.daviddunn.retirementplanner.domain.tax.state.ProductionStateTaxResult;
import com.daviddunn.retirementplanner.domain.tax.state.TaxHouseholdContext;
import com.daviddunn.retirementplanner.domain.withdrawal.*;
import com.daviddunn.retirementplanner.persistence.GovernmentRulesRepository;
import com.daviddunn.retirementplanner.domain.tax.BasicEstimatedTaxFundingCover;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions;


import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.income.HouseholdPensionIncomeCalculator.PensionIncomeResult;
import com.daviddunn.retirementplanner.domain.tax.BoundedNiitAuthority;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;


public class ProjectionEngine {

    public static final String FEDERAL_ONLY_POLICY = "FEDERAL-ONLY-STATE-LOCAL-OFF-V1";

    private enum FrozenEmployerProfile { NONE, PRETAX, DESIGNATED_ROTH }

    /** Shared admission checks, including runs ending at opening without annual execution. */
    public static void validateSinglePersonProjection(RetirementPlan plan, ProjectionEvaluationContext context) {
        validateProjectionInputs(plan, context, com.daviddunn.retirementplanner.domain.tax.StateLocalTaxPolicy.ENABLED,
                com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.modelsNiit(plan));
    }

    private static void validateProjectionInputs(RetirementPlan plan, ProjectionEvaluationContext context,
            com.daviddunn.retirementplanner.domain.tax.StateLocalTaxPolicy policy, boolean modelsNiit) {
        validateProjectionInputs(plan, context, policy, modelsNiit, false, FrozenEmployerProfile.NONE, false, false);
    }

    private static void validateProjectionInputs(RetirementPlan plan, ProjectionEvaluationContext context,
            com.daviddunn.retirementplanner.domain.tax.StateLocalTaxPolicy policy, boolean modelsNiit,
            boolean frozenSepSimple, FrozenEmployerProfile frozenEmployer, boolean boundedNiit,
            boolean independentFederalProducts) {
        if ((!boundedNiit || policy != com.daviddunn.retirementplanner.domain.tax.StateLocalTaxPolicy.DISABLED)
                && plan.getAccountPortfolio().getAccounts().stream().anyMatch(account ->
                account.getType().isSepOrSimpleIra() && !frozenSepSimple
                || account.getType().requiresExpandedEmployerFederalProfile()
                    && !(frozenEmployer == FrozenEmployerProfile.PRETAX
                            && account.getType() == AccountType.TRADITIONAL_GOVERNMENTAL_457B)
                    && !(frozenEmployer == FrozenEmployerProfile.DESIGNATED_ROTH && account.getType().isRothEmployerPlan()))
                && !independentFederalProducts
                && (policy != com.daviddunn.retirementplanner.domain.tax.StateLocalTaxPolicy.DISABLED
                    || FinancialCalculationPolicy.resolved(plan) != FinancialCalculationMode.BASIC)) {
            throw new IllegalArgumentException("SEP, SIMPLE and the expanded employer accounts require Basic mode with state and local income taxes OFF.");
        }
        if (plan.getAccountPortfolio().getAccounts().stream().anyMatch(account ->
                account.getType().isRothEmployerPlan() && account.getType().requiresExpandedEmployerFederalProfile()
                && (plan.getPlanningAssumptions().getProjectionStartDate().getYear() < 2024
                    || account.getOpeningRmdAccountData() != null))) {
            throw new IllegalArgumentException("The expanded designated Roth profile requires 2024 or later and no unresolved opening RMD evidence.");
        }
        if (policy == com.daviddunn.retirementplanner.domain.tax.StateLocalTaxPolicy.DISABLED) {
            if (boundedNiit) {
                com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission.requireBoundedFederalSupported(plan);
            } else {
                com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission.requireSupported(plan, false, modelsNiit);
            }
        } else {
            if (!plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction().productionAdmitted()) {
                throw new IllegalArgumentException("Unsupported production state tax jurisdiction.");
            }
            ConditionalBenefitAdmission.requireDeterministicSupported(plan, modelsNiit, boundedNiit);
        }
        if (plan.getHousehold().hasSpouse()) return;
        if (context.survivorClaimingAge().isPresent()
                || context.socialSecurityStrategy().map(strategy -> strategy.hasSpouse()).orElse(false)
                || context.householdLifetimeScenario().flatMap(HouseholdLifetimeScenario::spouseDeathYear).isPresent()) {
            throw new IllegalArgumentException("A single-person projection cannot contain spouse or survivor assumptions.");
        }
        java.util.Objects.requireNonNull(plan.getHousehold().getPrimaryPerson().getBirthDate(), "Primary birth date is required.");
        for (var account : plan.getAccountPortfolio().getAccounts()) {
            if (account.getOwnership() == AccountOwnership.JOINT) {
                throw new IllegalArgumentException("Joint accounts require a spouse; resolve ownership explicitly before projection.");
            }
        }
        for (var income : plan.getHousehold().getPrimaryPerson().getIncomeSources()) {
            if (income.getOwnership() != AccountOwnership.PRIMARY) {
                throw new IllegalArgumentException("Single-person income must be primary-owned.");
            }
            if (income instanceof Pension pension && pension.getSurvivorMonthlyBenefit() != null
                    && pension.getSurvivorMonthlyBenefit().signum() > 0) {
                throw new IllegalArgumentException("A survivor pension election requires a spouse.");
            }
        }
    }

    private final HouseholdPensionIncomeCalculator householdPensionIncomeCalculator =
            new HouseholdPensionIncomeCalculator();
    private final WithdrawalCalculator withdrawalCalculator;
    private final HouseholdRmdCalculator householdRmdCalculator;
    private final OpeningRmdCalculator openingRmdCalculator;
    private final GovernmentRules governmentRules;
    private final boolean authorizedSurvivorFunding;
    private final boolean legacyTaxableOwnership;
    private final boolean ownerAccessibleSuccessors;
    private final ProjectedWithdrawalAllocator withdrawalAllocator;

    private final TaxFundingCalculator taxFundingCalculator;
    private final GovernmentRuleProjectionService
            governmentRuleProjectionService;

    private final MedicarePremiumCalculator
            medicarePremiumCalculator;

    private final CompoundGrowthService compoundGrowthService;


    private final SocialSecurityProjectionIncomeProvider
            socialSecurityProjectionIncomeProvider;


    private final ScheduledRothConversionPolicy
            scheduledRothConversionPolicy;

    private final ProjectedPortfolioRothConverter
            projectedPortfolioRothConverter ;



    private final RothConversionTargetBracketResolver
            rothConversionTargetBracketResolver;

    private final AfterTaxEstateCalculator afterTaxEstateCalculator =
            new AfterTaxEstateCalculator();


    public static final String ALGORITHM_VERSION = "v1";

    private final ArkansasProjectionValidation arkansasValidation;
    private final boolean arkansasProduction;
    private final ThreadLocal<ArkansasRunObserver> arkansasObserver = new ThreadLocal<>();
    private final ThreadLocal<ArkansasRunControl> arkansasRunControl = new ThreadLocal<>();

    private record ArkansasRunControl(
            com.daviddunn.retirementplanner.domain.analysis.AnalysisCancellationToken cancellation,
            java.util.function.IntConsumer completedYears,
            Optional<Consumer<ArkansasLowIncomeDiagnostic>> lowIncomeDiagnostic, boolean deterministic) { }

    /** Control applies only to an already gated engine. This method cannot grant the capability. */
    public final ProjectionExecutionResult projectArkansasWithOutcome(RetirementPlan frozenPlan,
            com.daviddunn.retirementplanner.domain.analysis.AnalysisCancellationToken cancellation,
            java.util.function.IntConsumer completedYears) {
        return projectArkansasWithOutcome(frozenPlan, cancellation, completedYears, Optional.empty());
    }

    /** Opt-in sink for one deterministic run. Only an escaping exact low-income refusal is reported. */
    public final ProjectionExecutionResult projectArkansasWithOutcome(RetirementPlan frozenPlan,
            com.daviddunn.retirementplanner.domain.analysis.AnalysisCancellationToken cancellation,
            java.util.function.IntConsumer completedYears,
            Optional<Consumer<ArkansasLowIncomeDiagnostic>> lowIncomeDiagnostic) {
        return withArkansasRunControl(cancellation, completedYears, lowIncomeDiagnostic, true, () -> projectWithOutcome(frozenPlan));
    }

    /** Runs an Arkansas analysis on its existing worker with cancellation inside annual proofs. */
    public final <T> T runArkansasAnalysis(
            com.daviddunn.retirementplanner.domain.analysis.AnalysisCancellationToken cancellation,
            java.util.function.Supplier<T> work) {
        return withArkansasRunControl(cancellation, ignored -> { }, Optional.empty(), false, work);
    }

    private <T> T withArkansasRunControl(
            com.daviddunn.retirementplanner.domain.analysis.AnalysisCancellationToken cancellation,
            java.util.function.IntConsumer completedYears,
            Optional<Consumer<ArkansasLowIncomeDiagnostic>> lowIncomeDiagnostic,
            boolean deterministic,
            java.util.function.Supplier<T> work) {
        if (arkansasValidation == null || arkansasRunControl.get() != null) {
            throw new IllegalStateException("Arkansas projection requires an isolated gated engine and one calculation scope.");
        }
        var control = new ArkansasRunControl(java.util.Objects.requireNonNull(cancellation),
                java.util.Objects.requireNonNull(completedYears), java.util.Objects.requireNonNull(lowIncomeDiagnostic), deterministic);
        arkansasRunControl.set(control);
        try {
            cancellation.throwIfCancellationRequested();
            var result = work.get();
            cancellation.throwIfCancellationRequested();
            return result;
        } finally {
            arkansasRunControl.remove();
        }
    }

    @FunctionalInterface
    public interface ArkansasRunObserver {
        void accept(RetirementPlan plan, ProjectionEvaluationContext context, ProjectionExecutionResult result);
    }

    /** Collects completed and funded-prefix facts on the calling thread of a controlled analysis. */
    public <T> T observeArkansasRuns(
            ArkansasRunObserver observer,
            java.util.function.Supplier<T> analysis) {
        if (arkansasValidation == null || arkansasObserver.get() != null) {
            throw new IllegalStateException("Arkansas analysis requires an isolated gated engine and one observation scope.");
        }
        arkansasObserver.set(java.util.Objects.requireNonNull(observer));
        try {
            return analysis.get();
        } finally {
            arkansasObserver.remove();
        }
    }

    public ProjectionEngine() {
        this(new TaxFundingCalculator());
    }

    public static boolean selectsArkansas(RetirementPlan plan) {
        return plan != null && plan.getPlanningAssumptions() != null
                && plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction()
                == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AR;
    }

    /** Production evidence comes only from the frozen plan and executed annual ledgers. */
    public static ProjectionEngine forArkansasProduction() {
        return new ProjectionEngine(new TaxFundingCalculator(),
                new ArkansasProjectionValidation((year, pensions) -> ArkansasProjectionValidation.AnnualEvidence.EMPTY), true);
    }

    /** Supplies the same annual funding boundary for deterministic and structured evaluations. */
    public ProjectionEngine(TaxFundingCalculator taxFundingCalculator) {
        this(taxFundingCalculator, null);
        if (stateLocalTaxesDisabled()) {
            throw new IllegalArgumentException("Use the federal-only entry point for state and local tax bypass.");
        }
        if (taxFundingCalculator.explicitNiitMode().isPresent()) {
            throw new IllegalArgumentException("Explicit NIIT requires the bounded independent tax entry point.");
        }
    }

    static ProjectionEngine forFrozenIndependentTaxPolicy(TaxFundingCalculator calculator, GovernmentRules rules) {
        return forFrozenIndependentTaxPolicy(calculator, rules, false);
    }

    static ProjectionEngine forFrozenIndependentTaxPolicy(TaxFundingCalculator calculator, GovernmentRules rules,
            boolean ownerAccessibleSuccessors) {
        return new ProjectionEngine(calculator, null, false, false, false, ownerAccessibleSuccessors, java.util.Objects.requireNonNull(rules));
    }

    static ProjectionEngine forIndependentTaxPolicy(TaxFundingCalculator calculator) {
        return new ProjectionEngine(calculator, null, false);
    }

    ProjectionEngine(TaxFundingCalculator taxFundingCalculator, ArkansasProjectionValidation arkansasValidation) {
        this(taxFundingCalculator, arkansasValidation, false);
    }

    private ProjectionEngine(TaxFundingCalculator taxFundingCalculator, ArkansasProjectionValidation arkansasValidation,
            boolean arkansasProduction) {
        this(taxFundingCalculator, arkansasValidation, arkansasProduction, false);
    }

    public static ProjectionEngine forAuthorizedSurvivorFunding() {
        return new ProjectionEngine(new TaxFundingCalculator(), null, false, true);
    }

    private ProjectionEngine(TaxFundingCalculator taxFundingCalculator, ArkansasProjectionValidation arkansasValidation,
            boolean arkansasProduction, boolean authorizedSurvivorFunding) {
        this(taxFundingCalculator, arkansasValidation, arkansasProduction, authorizedSurvivorFunding, false);
    }

    private ProjectionEngine(TaxFundingCalculator taxFundingCalculator, ArkansasProjectionValidation arkansasValidation,
            boolean arkansasProduction, boolean authorizedSurvivorFunding, boolean legacyTaxableOwnership) {
        this(taxFundingCalculator, arkansasValidation, arkansasProduction, authorizedSurvivorFunding,
                legacyTaxableOwnership, false);
    }

    private ProjectionEngine(TaxFundingCalculator taxFundingCalculator, ArkansasProjectionValidation arkansasValidation,
            boolean arkansasProduction, boolean authorizedSurvivorFunding, boolean legacyTaxableOwnership,
            boolean ownerAccessibleSuccessors) {
        this(taxFundingCalculator, arkansasValidation, arkansasProduction, authorizedSurvivorFunding,
                legacyTaxableOwnership, ownerAccessibleSuccessors, null);
    }

    private ProjectionEngine(TaxFundingCalculator taxFundingCalculator, ArkansasProjectionValidation arkansasValidation,
            boolean arkansasProduction, boolean authorizedSurvivorFunding, boolean legacyTaxableOwnership,
            boolean ownerAccessibleSuccessors, GovernmentRules frozenRules) {
        this(taxFundingCalculator, arkansasValidation, arkansasProduction, authorizedSurvivorFunding,
                legacyTaxableOwnership, ownerAccessibleSuccessors, frozenRules, null);
    }

    private final AnnualStateTaxPolicy.Estimated estimatedPolicy;

    private ProjectionEngine(TaxFundingCalculator taxFundingCalculator, ArkansasProjectionValidation arkansasValidation,
            boolean arkansasProduction, boolean authorizedSurvivorFunding, boolean legacyTaxableOwnership,
            boolean ownerAccessibleSuccessors, GovernmentRules frozenRules, AnnualStateTaxPolicy.Estimated estimatedPolicy) {
        this.estimatedPolicy = estimatedPolicy;
        this.ownerAccessibleSuccessors = ownerAccessibleSuccessors;
        this.legacyTaxableOwnership = legacyTaxableOwnership;
        this.arkansasValidation = arkansasValidation;
        this.arkansasProduction = arkansasProduction;
        this.authorizedSurvivorFunding = authorizedSurvivorFunding;

        this.withdrawalCalculator =
                new WithdrawalCalculator();

        this.householdRmdCalculator =
                new HouseholdRmdCalculator();

        this.openingRmdCalculator =
                new OpeningRmdCalculator();

        this.withdrawalAllocator =
                new ProjectedWithdrawalAllocator();

        this.governmentRuleProjectionService =
                new GovernmentRuleProjectionService();

        this.taxFundingCalculator =
                java.util.Objects.requireNonNull(taxFundingCalculator);

        this.medicarePremiumCalculator =
                new MedicarePremiumCalculator();

        this.compoundGrowthService = new CompoundGrowthService();


        this.socialSecurityProjectionIncomeProvider =
                new SocialSecurityProjectionIncomeProvider();



        this.scheduledRothConversionPolicy =
                new ScheduledRothConversionPolicy();

        this.projectedPortfolioRothConverter =
                new ProjectedPortfolioRothConverter();

//        this.federalTaxBracketCalculator =
//                new FederalTaxBracketCalculator();
//
//        this.rothConversionBracketFillStrategy =
//                new RothConversionBracketFillStrategy();

        this.rothConversionTargetBracketResolver =
                new RothConversionTargetBracketResolver();


        if (frozenRules != null) {
            this.governmentRules = frozenRules;
        } else try {

            GovernmentRulesRepository repository =
                    new GovernmentRulesRepository();

            this.governmentRules =
                    repository.load(
                            "/rules/government-rules-2026.json");

        } catch (Exception e) {

            throw new IllegalStateException(
                    "Unable to load government rules.",
                    e);
        }
    }

    /** Detached federal evidence harness for the future Basic estimated policy. No state pricing is activated. */
    public static ProjectionExecutionResult projectBasicRulesEvidence(RetirementPlan plan,
            com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules binding) {
        var rules = java.util.Objects.requireNonNull(binding, "Frozen Basic government rules are required.").rules();
        if (plan.getFinancialCalculationMode() != com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.BASIC
                || plan.getHousehold().hasSpouse()
                || plan.getPlanningAssumptions().getProjectionStartDate().getYear() < rules.getTaxYear()
                || plan.getRothConversionRequest() != null && plan.getRothConversionRequest().isEnabled()) {
            throw new IllegalArgumentException("Frozen Basic rules execution requires an ordinary single-person plan in the supported rule years.");
        }
        var engine = new ProjectionEngine(new TaxFundingCalculator().withoutStateLocalTax(), null, false, true,
                false, false, rules);
        var decision = engine.federalOnlyRetirementDecision(plan);
        if (decision.status() != FederalRetirementDecision.Status.NO_FEDERAL_SUCCESSION_REQUIRED) {
            throw new IllegalArgumentException("Frozen Basic rules evidence requires an ordinary owner-only plan.");
        }
        SpousalInheritanceAdmission.requireSafeLiveFallback(plan);
        return engine.runProjection(plan, ProjectionEvaluationContext.empty(), ProjectionEconomicPath.constant(
                plan.getPlanningAssumptions().getExpectedAnnualInvestmentReturn()), true, null);
    }

    /** Shared by independent estimator readiness and detached execution, including replay. */
    public static FederalRetirementDecision requireIndependentEstimatedHousehold(RetirementPlan plan) {
        return requireEstimatedRetirement(plan, new ProjectionEngine().governmentRules).decision();
    }

    private record EstimatedRetirement(FederalRetirementDecision decision, boolean boundedNiit) { }

    private static EstimatedRetirement requireEstimatedRetirement(RetirementPlan plan, GovernmentRules rules) {
        if (plan.getHousehold().hasSpouse()
                && getFilingStatus(plan.getPlanningAssumptions()) != FilingStatus.MARRIED_FILING_JOINTLY) {
            throw new IllegalArgumentException("Married estimator plans require Married Filing Jointly through the death year.");
        }
        plan.validateHouseholdReferences();
        var decision = requireRetirementSources(plan, rules);
        if (plan.getIndependentTaxPolicy().options().niitMode() == NiitCalculationMode.ON) {
            var scope = IndependentTaxProjection.niitScope(plan).orElse(null);
            FederalRetirementCapability.requireEstimatorSources(plan, rules, decision, scope);
            return new EstimatedRetirement(decision, scope == IndependentTaxProjection.FederalScope.BOUNDED);
        }
        return new EstimatedRetirement(decision, false);
    }

    private static FederalRetirementDecision requireRetirementSources(RetirementPlan plan, GovernmentRules rules) {
        var decision = federalOnlyRetirementDecision(plan, rules);
        var request = plan.getRothConversionRequest();
        if (decision.status() == FederalRetirementDecision.Status.NO_FEDERAL_SUCCESSION_REQUIRED) {
            SpousalInheritanceAdmission.requireSafeLiveFallback(plan);
            if (request != null && request.isEnabled() && request.getSourcePolicy() != null) {
                throw new SurvivorIraConversionSources.Unavailable(
                        "Survivor IRA sourcing requires eligible Spouse-as-Owner succession.");
            }
        } else {
            decision.requireSupported();
            FederalRetirementIntegration.requireFederalSuccessionSources(plan, decision);
            if (request != null && request.isEnabled() && request.getSourcePolicy() != null
                    && !SpousalInheritanceAdmission.hasDeceasedIra(plan, decision.year())) {
                throw new SurvivorIraConversionSources.Unavailable(
                        "Survivor IRA sourcing requires an eligible original IRA.");
            }
        }
        return decision;
    }

    FederalRetirementDecision requireDetailedRetirement(RetirementPlan plan) {
        return requireDetailedRetirement(plan, DetailedRetirementProfile.select(plan).orElseThrow());
    }

    private FederalRetirementDecision requireDetailedRetirement(RetirementPlan plan, DetailedRetirementProfile profile) {
        IndependentTaxProjection.requireConfiguration(plan);
        if (plan.getPlanningAssumptions().getProjectionStartDate().getYear() < governmentRules.getTaxYear()) {
            throw new UnsupportedOperationException("Detailed retirement requires a supported government rule year.");
        }
        plan.validateHouseholdReferences();
        if (plan.getIndependentTaxPolicy().options().niitMode() == NiitCalculationMode.ON) {
            // Setup and execution must reject unsupported income before binding successor accounts.
            ConditionalBenefitAdmission.requireDeterministicSupported(plan, true,
                    IndependentTaxProjection.usesBoundedDetailedNiit(plan));
        }
        var decision = requireRetirementSources(plan, governmentRules);
        if (profile != DetailedRetirementProfile.ORDINARY_SEP) decision.requireSupported();
        if (profile == DetailedRetirementProfile.SCHEDULED_ORIGINAL_ROTH_IRA) {
            var death = plan.getPlanningAssumptions().getDeathScenarioAssumptions();
            var deceased = death.getDeathScenario() == DeathScenario.PRIMARY_DIES
                    ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
            var birth = plan.getHousehold().peopleByOwner().get(deceased).getBirthDate();
            if (death.getDeathYear() != birth.getYear() + governmentRules.getRmdRules().getRmdStartingAge(birth)) {
                throw new UnsupportedOperationException("Scheduled original Roth succession requires first distribution year death.");
            }
        }
        return decision;
    }

    ProjectionExecutionResult projectDetailedRetirement(RetirementPlan plan) {
        var profile = DetailedRetirementProfile.select(plan).orElseThrow();
        var decision = requireDetailedRetirement(plan, profile);
        boolean succession = decision.status() == FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED;
        // A trial debit from a successor IRA must reach the state adapter with the same recipient as the final debit.
        var funding = switch (profile) {
            case DIRECT_IRA, DIRECT_IRA_DEATH_YEAR, SCHEDULED_ORIGINAL_ROTH_IRA ->
                    taxFundingCalculator.withCanonicalTrialReceipts();
            default -> taxFundingCalculator;
        };
        var engine = new ProjectionEngine(funding, null, false, true,
                false, succession && needsOwnerAccessibleSuccessorPolicy(plan), governmentRules);
        var workers = succession ? engine.bindSuccession(plan, decision, null, true) : new Succession(null, null);
        return engine.runProjection(plan, ProjectionEvaluationContext.empty(), ProjectionEconomicPath.constant(
                plan.getPlanningAssumptions().getExpectedAnnualInvestmentReturn()), true, workers.retirement(),
                RothConversionRequest.usesVersionedExecution(plan.getRothConversionRequest()), workers.roth(),
                false, FrozenEmployerProfile.NONE, engine.pricingFor(plan), true);
    }

    public static Optional<Account> unsupportedEstimatedAccount(RetirementPlan plan) {
        var policy = plan.getIndependentTaxPolicy();
        return unsupportedEstimatedAccount(plan, policy != null && policy.estimatorRequested());
    }

    private static Optional<Account> unsupportedEstimatedAccount(RetirementPlan plan, boolean independent) {
        boolean married = plan.getHousehold().hasSpouse();
        var accounts = plan.getAccountPortfolio().getAccounts();
        Account extension = null;
        boolean cash = false;
        boolean pretax = false;
        boolean rollover = false;
        boolean employer = false;
        for (var account : accounts) {
            var type = account.getType();
            if (!type.allowsOwnership(account.getOwnership())
                    || !married && account.getOwnership() != AccountOwnership.PRIMARY) {
                return Optional.of(account);
            }
            switch (type) {
                case TRADITIONAL_IRA, CHECKING, SAVINGS, TAXABLE_OTHER -> { }
                case SEP_IRA, SIMPLE_IRA, TRADITIONAL_GOVERNMENTAL_457B, ROTH_IRA, ROTH_401K,
                        ROTH_403B, ROTH_GOVERNMENTAL_457B, BROKERAGE -> {
                    if (!independent) return Optional.of(account);
                    if (extension == null) extension = account;
                }
                case ROLLOVER_IRA, TRADITIONAL_401K, TRADITIONAL_403B,
                        CERTIFICATE_OF_DEPOSIT, MONEY_MARKET, TREASURY_BILLS -> {
                    if (extension == null) extension = account;
                    rollover |= type == AccountType.ROLLOVER_IRA;
                    employer |= type.isPretaxEmployerPlan();
                }
                default -> { return Optional.of(account); }
            }
            if (account.getCurrentBalance().signum() > 0) {
                cash |= type.getTaxTreatment() == TaxTreatment.CASH;
                pretax |= type.getTaxTreatment() == TaxTreatment.TAX_DEFERRED;
            }
        }
        if (extension == null) return Optional.empty();

        var planning = plan.getPlanningAssumptions();
        if (getFilingStatus(planning) != (married ? FilingStatus.MARRIED_FILING_JOINTLY : FilingStatus.SINGLE)) {
            return Optional.of(extension);
        }
        if (independent) return Optional.empty();

        // Legacy V3 keeps B2-D's narrower funding and opening-data evidence.
        if (accounts.stream().anyMatch(a -> a.getOpeningRmdAccountData() != null)
                || cash && pretax || rollover && employer
                || accounts.size() > 1 && planning.getWithdrawalAssumptions().getWithdrawalStrategyType()
                        != WithdrawalStrategyType.TAXABLE_FIRST) {
            return Optional.of(extension);
        }
        return Optional.empty();
    }

    public static ProjectionExecutionResult projectBasicEstimated(RetirementPlan plan,
            com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules binding) {
        var policy = plan.getIndependentTaxPolicy();
        if (policy != null && policy.estimatorRequested() && policy.options().niitMode() == NiitCalculationMode.ON) {
            throw new UnsupportedOperationException("The legacy estimator cannot price independent NIIT.");
        }
        return projectBasicEstimated(plan, binding, false, null);
    }

    public static ProjectionExecutionResult projectIndependentEstimated(RetirementPlan plan,
            com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules binding) {
        return projectIndependentEstimated(plan, binding, null);
    }

    public static ProjectionExecutionResult projectIndependentEstimated(RetirementPlan plan,
            com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules binding,
            FrozenNiitRules niitRules) {
        var policy = java.util.Objects.requireNonNull(plan.getIndependentTaxPolicy());
        if (!policy.estimatorRequested() || (policy.options().niitMode() == NiitCalculationMode.ON) != (niitRules != null)) {
            throw new UnsupportedOperationException("Independent estimator requires matching frozen NIIT rules.");
        }
        return projectBasicEstimated(plan, binding, true, niitRules);
    }

    private static ProjectionExecutionResult projectBasicEstimated(RetirementPlan plan,
            com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules binding, boolean independent,
            FrozenNiitRules niitRules) {
        var rules = java.util.Objects.requireNonNull(binding, "Frozen Basic government rules are required.").rules();
        var assumptions = plan.getBasicStateTaxEstimatorAssumptions();
        var planning = plan.getPlanningAssumptions();
        if ((!independent && plan.getFinancialCalculationMode() != com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.BASIC)
                || BasicStateTaxEstimatorAssumptions.readiness(assumptions, planning.getStateTaxAssumptions().jurisdiction())
                        != BasicStateTaxEstimatorAssumptions.Readiness.ACCEPTED) {
            throw new IllegalArgumentException("Review and Apply Basic state-tax assumptions for the plan residence.");
        }
        if ((!independent && (plan.getHousehold().hasSpouse() || !plan.getConditionalBenefits().isEmpty()))
                || planning.getProjectionStartDate().getYear() < rules.getTaxYear()
                || !independent && plan.getRothConversionRequest() != null && plan.getRothConversionRequest().isEnabled()
                || unsupportedEstimatedAccount(plan, independent).isPresent()) {
            throw new IllegalArgumentException(independent
                    ? "Estimator requires supported account products, funding order and rule years."
                    : "Basic estimated state tax currently requires an ordinary single-person IRA/cash plan without conversions or conditional benefits.");
        }
        var retirement = independent ? requireEstimatedRetirement(plan, rules) : null;
        var decision = independent ? retirement.decision() : null;
        if (!independent) SpousalInheritanceAdmission.requireSafeLiveFallback(plan);
        boolean succession = independent && decision.status() == FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED;
        var funding = new TaxFundingCalculator().withoutStateLocalTax();
        if (independent && retirement.boundedNiit()) {
            funding = funding.forBoundedFederalNiit(niitRules, new BoundedNiitAuthority(plan.getAccountPortfolio().getAccounts()));
        } else if (independent) {
            funding = niitRules == null ? funding.withNiitMode(NiitCalculationMode.OFF)
                    : funding.withFrozenNiitRules(niitRules);
        }
        var estimatedPolicy = new AnnualStateTaxPolicy.Estimated(assumptions, binding, independent,
                independent ? plan.getAccountPortfolio().getAccounts() : List.of(), funding.federalPricing());
        var engine = new ProjectionEngine(funding, null, false, true,
                false, succession && needsOwnerAccessibleSuccessorPolicy(plan), rules, estimatedPolicy);
        var workers = succession ? engine.bindSuccession(plan, decision, null, true) : new Succession(null, null);
        return engine.runProjection(plan, ProjectionEvaluationContext.empty(), ProjectionEconomicPath.constant(
                planning.getExpectedAnnualInvestmentReturn()), true, workers.retirement(),
                RothConversionRequest.usesVersionedExecution(plan.getRothConversionRequest()), workers.roth(),
                false, FrozenEmployerProfile.NONE, engine.pricingFor(plan), independent);
    }

    public Projection project(
            RetirementPlan plan) {

        return project(plan, ProjectionEvaluationContext.empty());
    }

    public Projection project(
            RetirementPlan plan,
            ProjectionEvaluationContext evaluationContext) {

        java.util.Objects.requireNonNull(plan, "Retirement plan is required.");
        return project(plan, evaluationContext, ProjectionEconomicPath.constant(
                plan.getPlanningAssumptions().getExpectedAnnualInvestmentReturn()));
    }

    /** Same financial engine with caller-supplied, immutable annual investment returns. */
    public Projection project(
            RetirementPlan plan,
            ProjectionEvaluationContext evaluationContext,
            ProjectionEconomicPath economicPath) {

        return ((ProjectionExecutionResult.Completed) executeInternal(
                plan, evaluationContext, economicPath, false)).projection();
    }

    public ProjectionExecutionResult projectWithOutcome(RetirementPlan plan) {
        return projectWithOutcome(plan, ProjectionEvaluationContext.empty(), ProjectionEconomicPath.constant(
                plan.getPlanningAssumptions().getExpectedAnnualInvestmentReturn()));
    }

    public static boolean supportsVersionedRothScheduling(RetirementPlan plan) {
        if (plan != null && plan.getIndependentTaxPolicy() != null) {
            return supportsFederalOnlySurvivorScheduling(plan);
        }
        return requestsRothSuccession(plan) || requestsCombinedSpousalFamilies(plan) || requestsOriginalRolloverIraFamily(plan)
                || supportsHistoricalRothScheduling(plan);
    }

    private static boolean supportsHistoricalRothScheduling(RetirementPlan plan) {
        return isFloridaBasic(plan) && (noProjectedDeath(plan)
                || requestsAppliedSpousalIraRmd(plan) || isEmptySpousalRetirementSuccession(plan));
    }

    private static boolean noProjectedDeath(RetirementPlan plan) {
        var assumptions = plan.getPlanningAssumptions();
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(), assumptions.getDeathScenarioAssumptions(),
                Optional.empty());
        int finalYear = SpousalIraRmdPolicy.finalRequestYear(plan);
        return deaths.firstDeathYear().filter(year -> year.getValue() <= finalYear).isEmpty();
    }

    /** Called only after the federal decision has ruled out retirement succession. */
    static void requireOrdinaryFederalSchedule(RetirementPlan plan) {
        var request = plan.getRothConversionRequest();
        if (!RothConversionRequest.usesVersionedExecution(request)) return;
        var policy = plan.getIndependentTaxPolicy();
        if (policy != null && policy.options().stateMode() != StateIncomeTaxMode.OFF && !policy.estimatorRequested()
                || !noProjectedDeath(plan) && !isEmptySpousalRetirementSuccession(plan, true)) {
            throw new RothConversionRequest.SchedulingUnavailable(
                    "Ordinary federal version-1 scheduling requires state tax OFF and no retirement succession.");
        }
        if (request.getSourcePolicy() != null) {
            throw new SurvivorIraConversionSources.Unavailable(
                    "Survivor IRA sourcing requires eligible Spouse-as-Owner succession.");
        }
    }

    private static boolean isFloridaBasic(RetirementPlan plan) {
        return plan != null && plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction()
                == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.FL
                && com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.resolved(plan)
                        == com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.BASIC;
    }

    /** Live normal fallback only. Contextual computations and retained replay keep their established dispatch. */
    public ProjectionExecutionResult projectLiveNormalWithoutSpousalTreatment(RetirementPlan plan) {
        var decision = federalRetirementDecision(plan);
        if (decision.status() == FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED) {
            FederalRetirementIntegration.requireFloridaBasic(plan, decision);
        } else if (!isFloridaBasic(plan)
                && decision.status() == FederalRetirementDecision.Status.FEDERAL_EVIDENCE_REQUIRED) {
            decision.requireSupported();
        }
        SpousalInheritanceAdmission.requireSafeLiveFallback(plan);
        return projectWithOutcome(plan);
    }

    public FederalRetirementDecision federalRetirementDecision(RetirementPlan plan) {
        return FederalRetirementDecision.assess(plan, governmentRules.getRmdRules(), false, false, false, false, false);
    }

    private boolean stateLocalTaxesDisabled() {
        return taxFundingCalculator.stateLocalTaxPolicy() == com.daviddunn.retirementplanner.domain.tax.StateLocalTaxPolicy.DISABLED;
    }

    /** One pricing context per run, including Medicare retries. The engine itself is reusable. */
    private record RunPricing(FinancialCalculationMode rawMode, TaxFundingCalculator funding,
            AnnualStateTaxPolicy settlement, RothConversionBracketFillCalculator bracketFill) {
        RunPricing forPensions(IndependentPlanTaxPolicy policy, PensionIncomeResult receipts) {
            if (!PensionNiitPolicy.applies(policy) || funding.explicitNiitMode().orElse(null) != NiitCalculationMode.ON
                    || (receipts.sources().isEmpty() && receipts.total().signum() == 0)) {
                return this;
            }
            var annual = funding.withAnnualPensions(policy, receipts);
            var settlementPolicy = settlement instanceof AnnualStateTaxPolicy.Estimated estimated
                    ? new AnnualStateTaxPolicy.Estimated(estimated.assumptions(), estimated.rules(), estimated.independent(),
                            estimated.qualifiedRoth(), estimated.brokerage(), annual.federalPricing())
                    : AnnualStateTaxPolicy.ordinary(annual);
            return new RunPricing(rawMode, annual, settlementPolicy, new RothConversionBracketFillCalculator(annual));
        }

        FinancialCalculationMode receiptMode() {
            return funding.explicitNiitMode().isPresent() ? null : rawMode;
        }
    }

    private RunPricing pricingFor(RetirementPlan plan) {
        var funding = taxFundingCalculator.forProjection(plan);
        return new RunPricing(plan.getFinancialCalculationMode(), funding,
                estimatedPolicy == null ? AnnualStateTaxPolicy.ordinary(funding) : estimatedPolicy,
                new RothConversionBracketFillCalculator(funding));
    }

    public static final String FEDERAL_ONLY_MIXED_IRAS_POLICY = "FEDERAL-ONLY-STATE-LOCAL-OFF-MIXED-IRAS-V1";

    public static final String FEDERAL_ONLY_SURVIVOR_CONVERSION_POLICY =
            "FEDERAL-ONLY-SURVIVOR-CONVERSION-ATTRIBUTABLE-RMD-V1";

    public static final String FEDERAL_ONLY_ROLLOVER_IRAS_POLICY =
            "FEDERAL-ONLY-STATE-LOCAL-OFF-ORIGINAL-ROLLOVER-IRAS-V1";

    public static final String FEDERAL_ONLY_ROLLOVER_CONVERSION_POLICY =
            "FEDERAL-ONLY-ORIGINAL-ROLLOVER-IRAS-SURVIVOR-CONVERSION-V1";

    public static final String FEDERAL_ONLY_EMPLOYER_POLICY =
            "FEDERAL-ONLY-TRADITIONAL-401K-SIMPLIFIED-PLAN-V1";

    public static final String FEDERAL_ONLY_EXPANDED_EMPLOYER_POLICY =
            "FEDERAL-ONLY-EXPANDED-EMPLOYER-ACCOUNTS-V1";

    public static final String FEDERAL_ONLY_403B_POLICY =
            "FEDERAL-ONLY-TRADITIONAL-403B-SEPARATE-CONTRACTS-V1";

    public static final String FEDERAL_ONLY_ROTH_EMPLOYER_POLICY =
            "FEDERAL-ONLY-ROTH-401K-SUCCESSION-V1";

    public static boolean hasOriginalRothEmployer(RetirementPlan plan) {
        return plan.getAccountPortfolio().getAccounts().stream()
                .anyMatch(account -> account.getType().isRothEmployerPlan());
    }

    public static boolean supportsFederalOnlyRothEmployerSetup(RetirementPlan plan) {
        return supportsRothEmployerSetup(plan);
    }

    public static boolean supportsRothEmployerSetup(RetirementPlan plan) {
        if (!hasOriginalRothEmployer(plan)) return false;
        if (plan.getIndependentTaxPolicy() != null) {
            if (!plan.getIndependentTaxPolicy().estimatorRequested()
                    && plan.getIndependentTaxPolicy().options().stateMode() != StateIncomeTaxMode.OFF
                    && DetailedRetirementProfile.select(plan).orElse(null) != DetailedRetirementProfile.EXPANDED_SUCCESSION) {
                return false;
            }
            return FederalRetirementCapability.requireSetup(plan, plan.getRothConversionRequest())
                    .retirement().status() == FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED;
        }
        var engine = new ProjectionEngine();
        var decision = engine.federalOnlyRetirementDecision(plan);
        if (decision.status() != FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED) return false;
        FederalRetirementCapability.requireSetup(plan, plan.getRothConversionRequest());
        return true;
    }

    /** The existing ordinary Roth 401(k) profile continues through its established route. */
    public boolean requiresFrozenAdvancedRothEmployer(RetirementPlan plan) {
        return hasOriginalRothEmployer(plan) && (hasExpandedRothEmployer(plan)
                || federalOnlyRetirementDecision(plan).status() != FederalRetirementDecision.Status.NO_FEDERAL_SUCCESSION_REQUIRED);
    }

    private static boolean hasExpandedRothEmployer(RetirementPlan plan) {
        return plan.getAccountPortfolio().getAccounts().stream().anyMatch(account ->
                account.getType().isRothEmployerPlan() && account.getType().requiresExpandedEmployerFederalProfile());
    }

    private static boolean hasOriginal403b(RetirementPlan plan) {
        return plan.getAccountPortfolio().getAccounts().stream()
                .anyMatch(account -> account.getType() == AccountType.TRADITIONAL_403B);
    }

    private static boolean hasOriginal401k(RetirementPlan plan) {
        return plan.getAccountPortfolio().getAccounts().stream()
                .anyMatch(account -> account.getType() == AccountType.TRADITIONAL_401K);
    }

    private static boolean hasOriginalRolloverIra(RetirementPlan plan) {
        return plan.getAccountPortfolio().getAccounts().stream()
                .anyMatch(account -> account.getType() == AccountType.ROLLOVER_IRA);
    }

    public FederalRetirementDecision federalOnlyRetirementDecision(RetirementPlan plan) {
        return federalOnlyRetirementDecision(plan, governmentRules);
    }

    private static FederalRetirementDecision federalOnlyRetirementDecision(RetirementPlan plan, GovernmentRules rules) {
        return FederalRetirementDecision.assess(plan, rules.getRmdRules(), true, hasOriginalRolloverIra(plan),
                hasOriginal401k(plan), hasOriginal403b(plan), true);
    }

    public static boolean supportsFederalOnlySurvivorScheduling(RetirementPlan plan) {
        if (plan != null && plan.getIndependentTaxPolicy() != null) {
            return com.daviddunn.retirementplanner.domain.roth.RothConversionConfiguration.scheduling(plan, true).supported();
        }
        if (plan == null || !plan.getConditionalBenefits().isEmpty()) return false;
        var mode = com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.resolved(plan);
        var engine = new ProjectionEngine();
        var decision = engine.federalOnlyRetirementDecision(plan);
        if (decision.status() != FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED) return false;
        if (mode == com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.BASIC) return true;
        if (plan.getIndependentTaxPolicy() != null) return false;
        try {
            if (engine.requiresBoundedFederalNiit(plan)) {
                com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission.requireBoundedFederalSupported(plan);
            } else {
                if (engine.requiresFrozenAdvancedRothEmployer(plan)) return false;
                boolean sepSimple = hasSepSimpleIra(plan);
                FederalRetirementIntegration.requireFrozenAdvancedIraAccounts(plan, decision, sepSimple,
                        hasPretaxEmployerPlan(plan) && !sepSimple, true);
            }
            return true;
        } catch (SpousalIraRmdUnavailable | com.daviddunn.retirementplanner.domain.tax.NiitUnsupportedInputException refused) {
            return false;
        }
    }

    /** The live profile and its identified replay use the same successor debit rule. */
    public ProjectionEngine withOwnerAccessibleSuccessors() {
        return new ProjectionEngine(taxFundingCalculator, arkansasValidation, arkansasProduction,
                authorizedSurvivorFunding, legacyTaxableOwnership, true);
    }

    /** Identifies inputs for which the legacy ordinary age gate could affect a live result. */
    public static boolean needsOwnerAccessibleSuccessorPolicy(RetirementPlan plan) {
        var assumptions = plan.getPlanningAssumptions();
        var election = assumptions.getEconomicAssumptions().getSpousalInheritance();
        if (!plan.getHousehold().hasSpouse() || election == null
                || election.treatment() != com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER) return false;
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(), assumptions.getDeathScenarioAssumptions(),
                Optional.empty());
        var death = deaths.firstDeathYear().orElse(null);
        if (death == null || death.getValue() >= SpousalIraRmdPolicy.finalRequestYear(plan)) return false;
        var firstSuccessorYear = death.getValue() + 1;
        for (var account : plan.getAccountPortfolio().getAccounts()) {
            var type = account.getType();
            if ((type.isSubjectToOwnerRmd() && !type.isSepOrSimpleIra()
                    && !type.requiresExpandedEmployerFederalProfile())
                    && deaths.deathDate(account.getOwnership()).filter(date -> date.getYear() == death.getValue()).isPresent()) {
                var survivor = account.getOwnership() == AccountOwnership.PRIMARY
                        ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
                var birth = plan.getHousehold().peopleByOwner().get(survivor).getBirthDate();
                if (birth != null && birth.plusYears(59).plusMonths(6).isAfter(java.time.LocalDate.of(firstSuccessorYear, 1, 1))) return true;
            }
        }
        return false;
    }

    /** Historical replay only. Earlier receipts attributed ordinary assets to the input owner. */
    public static ProjectionEngine forLegacyTaxableOwnership(boolean authorizedSurvivorFunding) {
        return new ProjectionEngine(new TaxFundingCalculator(), null, false, authorizedSurvivorFunding, true);
    }

    public static ProjectionExecutionResult projectFrozenAdvancedIra(RetirementPlan plan, GovernmentRules rules,
            com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules niitRules,
            com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable beneficiaryRules) {
        return projectFrozenAdvancedIra(plan, rules, niitRules, beneficiaryRules, false);
    }

    public static boolean hasPretaxEmployerPlan(RetirementPlan plan) {
        return plan.getAccountPortfolio().getAccounts().stream().anyMatch(account -> account.getType().isPretaxEmployerPlan());
    }

    public static boolean hasSepSimpleIra(RetirementPlan plan) {
        return plan.getAccountPortfolio().getAccounts().stream().anyMatch(account -> account.getType().isSepOrSimpleIra());
    }

    public static ProjectionExecutionResult projectFrozenAdvancedIra(RetirementPlan plan, GovernmentRules rules,
            com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules niitRules,
            com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable beneficiaryRules, boolean sepSimple) {
        return projectFrozenAdvancedIra(plan, rules, niitRules, beneficiaryRules, sepSimple, false);
    }

    public static ProjectionExecutionResult projectFrozenAdvancedIra(RetirementPlan plan, GovernmentRules rules,
            com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules niitRules,
            com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable beneficiaryRules, boolean sepSimple, boolean employer) {
        if (employer && (sepSimple || hasSepSimpleIra(plan) || !hasPretaxEmployerPlan(plan))) {
            throw new IllegalArgumentException("Frozen Advanced pretax employer execution requires its original account inventory.");
        }
        if (plan.getFinancialCalculationMode() != com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.ADVANCED
                || plan.getIndependentTaxPolicy() != null || sepSimple && !hasSepSimpleIra(plan)) {
            throw new IllegalArgumentException("Frozen federal IRA execution requires legacy Advanced inputs.");
        }
        var engine = new ProjectionEngine(new TaxFundingCalculator().withFrozenLegacyNiitRules(niitRules),
                null, false, false, false, needsOwnerAccessibleSuccessorPolicy(plan), java.util.Objects.requireNonNull(rules));
        return engine.projectFederalOnly(plan, java.util.Objects.requireNonNull(beneficiaryRules), sepSimple,
                employer ? FrozenEmployerProfile.PRETAX : FrozenEmployerProfile.NONE);
    }

    public static ProjectionExecutionResult projectFrozenAdvancedRothEmployer(RetirementPlan plan, GovernmentRules rules,
            com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules niitRules,
            com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable beneficiaryRules) {
        if (plan.getFinancialCalculationMode() != com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.ADVANCED
                || plan.getIndependentTaxPolicy() != null) {
            throw new IllegalArgumentException("Frozen designated Roth employer execution requires legacy Advanced inputs.");
        }
        var engine = new ProjectionEngine(new TaxFundingCalculator().withFrozenLegacyNiitRules(niitRules),
                null, false, false, false, false, java.util.Objects.requireNonNull(rules));
        return engine.projectFederalOnly(plan, java.util.Objects.requireNonNull(beneficiaryRules), false,
                FrozenEmployerProfile.DESIGNATED_ROTH);
    }

    static boolean hasPositiveBrokerage(RetirementPlan plan) {
        return plan.getAccountPortfolio().getAccounts().stream().anyMatch(account ->
                account.getType() == AccountType.BROKERAGE && account.getCurrentBalance().signum() > 0);
    }

    static boolean hasExcludedOpeningSource(RetirementPlan plan) {
        return hasPositiveBrokerage(plan)
                || plan.getPlanningAssumptions().getExpectedAnnualInvestmentReturn().signum() != 0
                    && com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission
                            .hasOpeningNonqualifiedCash(plan.getAccountPortfolio());
    }

    /** Routes newly composable portfolios while keeping the already admitted frozen profiles on their own paths. */
    public boolean requiresBoundedFederalNiit(RetirementPlan plan) {
        if (plan.getFinancialCalculationMode() != com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.ADVANCED
                || plan.getIndependentTaxPolicy() != null) {
            return false;
        }
        if (hasExcludedOpeningSource(plan)) return true;

        var decision = federalOnlyRetirementDecision(plan);
        var death = decision.status() == FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED
                ? java.util.OptionalInt.of(decision.year()) : java.util.OptionalInt.empty();
        return requiresMixedFederalNiit(plan, death, requiresFrozenAdvancedRothEmployer(plan));
    }

    static boolean requiresMixedFederalNiit(RetirementPlan plan, java.util.OptionalInt death) {
        boolean designated = hasOriginalRothEmployer(plan) && (death.isPresent() || hasExpandedRothEmployer(plan));
        return requiresMixedFederalNiit(plan, death, designated);
    }

    // Composition determines which worker can represent the original accounts. Only
    // actual annual activity determines the exclusion flags on its NIIT receipt.
    private static boolean requiresMixedFederalNiit(RetirementPlan plan, java.util.OptionalInt death,
            boolean designated) {
        var accounts = plan.getAccountPortfolio().getAccounts();
        boolean brokerage = accounts.stream().anyMatch(account -> account.getType() == AccountType.BROKERAGE);
        if (designated) {
            return brokerage || accounts.stream().anyMatch(account -> account.getType().isSubjectToOwnerRmd())
                    || accounts.stream().map(account -> account.getType()).filter(AccountType::isRothEmployerPlan)
                            .distinct().count() > 1;
        }
        if (hasSepSimpleIra(plan) && hasPretaxEmployerPlan(plan)) return true;
        boolean expandedPretax = accounts.stream()
                .anyMatch(account -> account.getType() == AccountType.TRADITIONAL_GOVERNMENTAL_457B);
        if ((death.isPresent() || expandedPretax) && accounts.stream().map(account -> account.getType())
                .filter(AccountType::isPretaxEmployerPlan).distinct().count() > 1) return true;
        if (brokerage && (death.isPresent() || expandedPretax || hasSepSimpleIra(plan))) return true;
        return death.isPresent() && hasExposedRothIraAtDeath(plan, death.getAsInt());
    }

    static boolean hasExposedRothIraAtDeath(RetirementPlan plan, int year) {
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(),
                plan.getPlanningAssumptions().getDeathScenarioAssumptions(), Optional.empty());
        return plan.getAccountPortfolio().getAccounts().stream().anyMatch(account -> account.getType() == AccountType.ROTH_IRA
                && SpousalInheritanceAdmission.hasFinancialExposure(account)
                && !deaths.isAlive(account.getOwnership(), year));
    }

    public static ProjectionExecutionResult projectFrozenAdvancedBoundedNiit(RetirementPlan plan, GovernmentRules rules,
            com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules niitRules,
            com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable beneficiaryRules) {
        return projectFrozenAdvancedBoundedNiit(plan, rules, niitRules, beneficiaryRules, new TaxFundingCalculator());
    }

    static ProjectionExecutionResult projectFrozenAdvancedBoundedNiit(RetirementPlan plan, GovernmentRules rules,
            com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules niitRules,
            com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable beneficiaryRules,
            TaxFundingCalculator fundingCalculator) {
        var engine = boundedFederalWorker(plan, rules, niitRules, fundingCalculator);
        if (!engine.requiresBoundedFederalNiit(plan)) {
            throw new IllegalArgumentException("Frozen bounded NIIT requires newly eligible Advanced federal inputs.");
        }
        return engine.projectFederalOnly(plan, java.util.Objects.requireNonNull(beneficiaryRules), false,
                FrozenEmployerProfile.NONE);
    }

    private static ProjectionEngine boundedFederalWorker(RetirementPlan plan, GovernmentRules rules,
            com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules niitRules,
            TaxFundingCalculator fundingCalculator) {
        var authority = new BoundedNiitAuthority(plan.getAccountPortfolio().getAccounts());
        return new ProjectionEngine(fundingCalculator.forBoundedFederalNiit(niitRules, authority),
                null, false, false, false, needsOwnerAccessibleSuccessorPolicy(plan), java.util.Objects.requireNonNull(rules));
    }

    public static ProjectionExecutionResult projectFrozenIndependentFederal(RetirementPlan plan, GovernmentRules rules,
            com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules niitRules,
            com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable beneficiaryRules) {
        var scope = IndependentTaxProjection.forwardScope(plan).orElseThrow(() ->
                new IllegalArgumentException("Incompatible frozen independent federal request."));
        plan.getIndependentTaxPolicy().requireSupported(plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction());
        var funding = new TaxFundingCalculator();
        var engine = switch (scope) {
            case BOUNDED -> boundedFederalWorker(plan, rules, niitRules, funding);
            case STRICT_SUCCESSOR -> forFrozenIndependentTaxPolicy(funding.withFrozenNiitRules(niitRules), rules,
                    needsOwnerAccessibleSuccessorPolicy(plan));
        };
        if (scope == IndependentTaxProjection.FederalScope.STRICT_SUCCESSOR) {
            return engine.projectIndependentStrict(plan, java.util.Objects.requireNonNull(beneficiaryRules));
        }
        return engine.projectFederalOnly(plan, java.util.Objects.requireNonNull(beneficiaryRules), false,
                FrozenEmployerProfile.NONE);
    }

    ProjectionExecutionResult projectIndependentStrict(RetirementPlan plan,
            com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable beneficiaryRules) {
        var profile = FederalRetirementCapability.strictIndependentProfile(plan, this);
        return switch (profile) {
            case BOUNDED_NIIT -> throw new NiitUnsupportedInputException("Bounded NIIT requires frozen federal inputs.");
            case DESIGNATED_ROTH -> projectFederalOnly(plan, beneficiaryRules, false, FrozenEmployerProfile.DESIGNATED_ROTH);
            case PRETAX_EMPLOYER -> projectFederalOnly(plan, beneficiaryRules, false, FrozenEmployerProfile.PRETAX);
            case SEP_SIMPLE -> projectFederalOnly(plan, beneficiaryRules, true, FrozenEmployerProfile.NONE);
            case IRA, ORDINARY -> projectFederalOnly(plan, beneficiaryRules, false, FrozenEmployerProfile.NONE);
        };
    }

    private record Succession(SpousalIraRmdPolicy retirement, RothEmployerSuccession roth) { }

    /** Bind federal ownership, mandatory distributions and transfers independently of state pricing. */
    private Succession bindSuccession(RetirementPlan plan, FederalRetirementDecision decision,
            com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable beneficiaryRules,
            boolean requireRolloverMinimum) {
        RothEmployerSuccession roth = null;
        boolean mixedIras = hasOriginalRothIra(plan);
        if (mixedIras || hasOriginalRothEmployer(plan)) {
            try {
                roth = hasOriginalRothEmployer(plan) ? RothEmployerSuccession.federalRothEmployer(plan)
                        : RothEmployerSuccession.federalOriginalRothIra(plan);
            } catch (IllegalArgumentException invalid) {
                throw new SpousalIraRmdUnavailable(decision.year(),
                        SpousalIraRmdUnavailable.Reason.UNSUPPORTED_POLICY_OR_ACCOUNT, invalid.getMessage());
            }
        }
        // A post-RBD employer Owner rollover also pays a beneficiary minimum before transfer.
        boolean rolloverMinimum = requireRolloverMinimum && decision.deathYearMinimumPolicy()
                && hasPretaxEmployerPlan(plan);
        if (plan.getIndependentTaxPolicy() != null && beneficiaryRules == null
                && (rolloverMinimum || decision.election() == SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY)) {
            beneficiaryRules = com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable.captureBundled();
        }
        var retirement = SpousalIraRmdPolicy.federalTraditionalIra(plan, governmentRules.getRmdRules(),
                decision.election(), decision.deathYearMinimumPolicy(), mixedIras || roth != null, hasOriginalRolloverIra(plan),
                hasOriginal401k(plan), hasOriginal403b(plan), beneficiaryRules);
        return new Succession(retirement, roth);
    }

    /** Shared deterministic federal settlement with state and local taxation disabled. */
    public ProjectionExecutionResult projectFederalOnly(RetirementPlan plan) {
        return projectFederalOnly(plan, null, false, FrozenEmployerProfile.NONE);
    }

    private ProjectionExecutionResult projectFederalOnly(RetirementPlan plan,
            com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable beneficiaryRules,
            boolean sepSimple, FrozenEmployerProfile employerProfile) {
        var decision = federalOnlyRetirementDecision(plan);
        var engine = new ProjectionEngine(taxFundingCalculator.withoutStateLocalTax(), null, false, true,
                legacyTaxableOwnership, ownerAccessibleSuccessors,
                beneficiaryRules != null || taxFundingCalculator.explicitNiitMode().isPresent() ? governmentRules : null);
        SpousalIraRmdPolicy retirement = null;
        RothEmployerSuccession roth = null;
        boolean mixedIras = false;
        boolean originalRolloverFamily = hasOriginalRolloverIra(plan);
        boolean employer = employerProfile == FrozenEmployerProfile.PRETAX;
        boolean designatedRoth = employerProfile == FrozenEmployerProfile.DESIGNATED_ROTH;
        boolean boundedNiit = taxFundingCalculator.usesBoundedNiit();
        var independent = plan.getIndependentTaxPolicy();
        boolean independentOff = independent != null
                && independent.options().stateMode() == StateIncomeTaxMode.OFF
                && independent.options().niitMode() == NiitCalculationMode.OFF;
        boolean versioned = RothConversionRequest.usesVersionedExecution(plan.getRothConversionRequest());
        if (independent != null
                && (versioned || decision.status() == FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED)
                && taxFundingCalculator.explicitNiitMode().orElse(null) != independent.options().niitMode()) {
            throw new IllegalArgumentException("Independent retirement execution requires matching explicit NIIT pricing.");
        }
        if (designatedRoth) {
            FederalRetirementIntegration.requireFrozenAdvancedRothEmployer(plan, decision);
        } else if (sepSimple || employer) {
            FederalRetirementIntegration.requireFrozenAdvancedIraSuccession(plan, decision, sepSimple, employer);
        }
        if (decision.status() == FederalRetirementDecision.Status.NO_FEDERAL_SUCCESSION_REQUIRED) {
            SpousalInheritanceAdmission.requireSafeLiveFallback(plan);
            requireOrdinaryFederalSchedule(plan);
        } else {
            if (boundedNiit) {
                decision.requireSupported();
                FederalRetirementIntegration.requireFederalSuccessionSources(plan, decision);
            } else if (beneficiaryRules == null || independent != null && !IndependentTaxProjection.hasSpecialistProducts(plan)) {
                FederalRetirementIntegration.requireFederalOnlySuccession(plan, decision,
                        beneficiaryRules != null && ownerAccessibleSuccessors);
            } else if (!sepSimple && !employer && !designatedRoth) {
                FederalRetirementIntegration.requireFrozenAdvancedIraSuccession(plan, decision, false, false);
            }
            mixedIras = hasOriginalRothIra(plan);
            var succession = engine.bindSuccession(plan, decision, beneficiaryRules, independentOff);
            roth = succession.roth();
            retirement = succession.retirement();
        }
        boolean survivorConversion = retirement != null && versioned;
        String policy = plan.getAccountPortfolio().getAccounts().stream()
                .anyMatch(account -> account.getType().requiresExpandedEmployerFederalProfile())
                ? FEDERAL_ONLY_EXPANDED_EMPLOYER_POLICY
                : designatedRoth || retirement != null && hasOriginalRothEmployer(plan) ? FEDERAL_ONLY_ROTH_EMPLOYER_POLICY
                : (retirement != null || employer) && hasOriginal403b(plan) ? FEDERAL_ONLY_403B_POLICY
                : (retirement != null || employer) && hasOriginal401k(plan) ? FEDERAL_ONLY_EMPLOYER_POLICY
                : retirement != null && originalRolloverFamily
                ? (survivorConversion ? FEDERAL_ONLY_ROLLOVER_CONVERSION_POLICY : FEDERAL_ONLY_ROLLOVER_IRAS_POLICY)
                : survivorConversion ? FEDERAL_ONLY_SURVIVOR_CONVERSION_POLICY
                : mixedIras ? FEDERAL_ONLY_MIXED_IRAS_POLICY : FEDERAL_ONLY_POLICY;
        var pricing = engine.pricingFor(plan);
        // Ordinary legacy results bind their original mode (including implicit annuity pricing).
        // Independent schedules already require matching explicit pricing above.
        if (versioned && retirement == null && independent == null && pricing.funding().explicitNiitMode().isPresent()
                && pricing.funding().modelsNiit() != FinancialCalculationPolicy.modelsNiit(plan)) {
            throw new IllegalArgumentException("Ordinary federal scheduling requires matching legacy NIIT pricing.");
        }
        boolean independentFederalProducts = independentOff
                && pricing.funding().explicitNiitMode().orElse(null) == NiitCalculationMode.OFF;
        var outcome = engine.runProjection(plan, ProjectionEvaluationContext.empty(), ProjectionEconomicPath.constant(
                plan.getPlanningAssumptions().getExpectedAnnualInvestmentReturn()), true, retirement, versioned, roth,
                sepSimple, employerProfile, pricing, independentFederalProducts);
        if (outcome instanceof ProjectionExecutionResult.Completed completed) {
            return new ProjectionExecutionResult.Completed(completed.completedYears(), completed.rothSuccession(),
                    new ProjectionExecutionResult.FederalOnlyEvidence(policy,
                            pricing.rawMode(), pricing.funding().modelsNiit(), decision));
        }
        return outcome;
    }

    public ProjectionExecutionResult projectFederalTraditionalIra(RetirementPlan plan) {
        var decision = federalRetirementDecision(plan);
        FederalRetirementIntegration.requireFloridaBasic(plan, decision);
        var engine = new ProjectionEngine(taxFundingCalculator.withCanonicalTrialReceipts(), null, false, true, legacyTaxableOwnership, ownerAccessibleSuccessors);
        var retirement = SpousalIraRmdPolicy.federalTraditionalIra(plan, engine.governmentRules.getRmdRules(),
                decision.election(), decision.deathYearMinimumPolicy());
        return engine.runProjection(plan, ProjectionEvaluationContext.empty(), ProjectionEconomicPath.constant(
                plan.getPlanningAssumptions().getExpectedAnnualInvestmentReturn()), true, retirement);
    }

    public java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership>
            retainedFederalTraditionalIraOwnership(RetirementPlan plan) {
        var decision = federalRetirementDecision(plan);
        FederalRetirementIntegration.requireFloridaBasic(plan, decision);
        return federalOnlyOwnership(plan);
    }

    public java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership>
            federalOnlyOwnership(RetirementPlan plan) {
        return federalOnlyOwnership(plan, Map.of());
    }

    public java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership>
            federalOnlyOwnership(RetirementPlan plan, Map<IncomeSourceAttribution.AccountReference, Spousal401kRollover> rollovers) {
        var decision = federalOnlyRetirementDecision(plan);
        FederalRetirementIntegration.requireFederalOnlySuccession(plan, decision);
        return federalReportingOwnership(plan, governmentRules, decision, rollovers);
    }

    /** Derives ownership for an already validated frozen federal snapshot without running settlement. */
    public static java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership>
            frozenFederalReportingOwnership(RetirementPlan plan, GovernmentRules rules,
                    Map<IncomeSourceAttribution.AccountReference, Spousal401kRollover> rollovers) {
        var decision = federalOnlyRetirementDecision(plan, rules);
        if (decision.status() == FederalRetirementDecision.Status.NO_FEDERAL_SUCCESSION_REQUIRED) return null;
        decision.requireSupported();
        return federalReportingOwnership(plan, rules, decision, rollovers);
    }

    private static java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership>
            federalReportingOwnership(RetirementPlan plan, GovernmentRules rules, FederalRetirementDecision decision,
                    Map<IncomeSourceAttribution.AccountReference, Spousal401kRollover> rollovers) {
        var retirement = SpousalIraRmdPolicy.federalTraditionalIra(plan, rules.getRmdRules(),
                decision.election(), decision.deathYearMinimumPolicy(), hasOriginalRothIra(plan) || hasOriginalRothEmployer(plan), hasOriginalRolloverIra(plan),
                hasOriginal401k(plan), hasOriginal403b(plan));
        return year -> retirement.reportingOwnership(year, rollovers);
    }

    private static boolean hasOriginalRothIra(RetirementPlan plan) {
        return plan.getAccountPortfolio().getAccounts().stream().anyMatch(account -> account.getType() == AccountType.ROTH_IRA);
    }

    private static boolean isEmptySpousalRetirementSuccession(RetirementPlan plan) {
        return isEmptySpousalRetirementSuccession(plan, false);
    }

    private static boolean isEmptySpousalRetirementSuccession(RetirementPlan plan, boolean exposureOnly) {
        var assumptions = plan.getPlanningAssumptions();
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(), assumptions.getDeathScenarioAssumptions(),
                Optional.empty());
        var firstDeath = deaths.firstDeathYear();
        if (!plan.getHousehold().hasSpouse() || firstDeath.isEmpty()
                || firstDeath.get().getValue() < assumptions.getProjectionStartDate().getYear()
                || firstDeath.get().getValue() > SpousalIraRmdPolicy.finalRequestYear(plan)) return false;

        return plan.getAccountPortfolio().getAccounts().stream().noneMatch(account -> {
            // Federal admission follows the decision's exposure test. Keep historical
            // Florida inventory checks unchanged, including their empty positions.
            if (exposureOnly && !SpousalInheritanceAdmission.hasFinancialExposure(account)) return false;
            var type = account.getType();
            return type == AccountType.INHERITED_TRADITIONAL_IRA || type == AccountType.INHERITED_ROTH_IRA
                    || type.requiresIndividualOwnership() && deaths.deathDate(account.getOwnership()).isPresent();
        });
    }

    public static boolean supportsSurvivorIraConversionSources(RetirementPlan plan) {
        if (plan != null && plan.getIndependentTaxPolicy() != null) {
            return com.daviddunn.retirementplanner.domain.roth.RothConversionConfiguration.scheduling(plan, false).survivorIra();
        }
        return (requestsCombinedSpousalFamilies(plan) || requestsOriginalRolloverIraFamily(plan)) && rolloverIraOwnerElection(plan)
                || supportsHistoricalRothScheduling(plan)
                    && (requestsSpousalIraRmd(plan) || isEmptySpousalRetirementSuccession(plan));
    }

    private static boolean rolloverIraOwnerElection(RetirementPlan plan) {
        return plan.getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance().treatment()
                == com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER;
    }

    public static boolean requestsOriginalRolloverIraFamily(RetirementPlan plan) {
        if (!isFloridaBasic(plan)) return false;
        return SpousalIraRmdPolicy.originalRolloverRequested(plan)
                || (requestsSpousalIraRmd(plan) || requestsSpousalBeneficiaryIraRmd(plan))
                    && plan.getAccountPortfolio().getAccounts().stream()
                        .anyMatch(account -> account.getType() == AccountType.ROLLOVER_IRA);
    }

    public static boolean requestsCombinedSpousalFamilies(RetirementPlan plan) {
        return isFloridaBasic(plan)
                && (requestsSpousalIraRmd(plan) || requestsSpousalBeneficiaryIraRmd(plan)
                    || SpousalIraRmdPolicy.originalRolloverRequested(plan))
                && (requestsSpousal401kRollover(plan) || requestsSpousalBeneficiary401kRmd(plan))
                && (modeledIraDeathYear(plan) || requestsOriginalRolloverIraFamily(plan));
    }

    /** Combined execution for normal desktop calculation and independent retained replay. */
    public ProjectionExecutionResult projectCombinedSpousalFamilies(RetirementPlan plan) {
        if (!requestsCombinedSpousalFamilies(plan) || arkansasValidation != null || arkansasProduction) {
            throw new com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable(
                    plan.getPlanningAssumptions().getProjectionStartDate().getYear(),
                    com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.Reason.UNSUPPORTED_POLICY_OR_ACCOUNT,
                    "Combined spousal treatment requires an eligible Florida Basic IRA and 401(k) route.");
        }
        SpousalInheritanceAdmission.requireNoOpeningBeneficiaryObligation(plan);
        var request = plan.getRothConversionRequest();
        boolean versionedRoth = RothConversionRequest.usesVersionedExecution(request);
        boolean owner = rolloverIraOwnerElection(plan);
        if (versionedRoth && request.getSourcePolicy() != null && !owner) {
            throw new SurvivorIraConversionSources.Unavailable(
                    "Survivor IRA conversion requires an admitted Spouse-as-Owner IRA projection.");
        }
        com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitAdmission.requireDeterministicSupported(plan);
        var treatment = owner ? SpousalIraRmdPolicy.Treatment.OWNER_ROLLOVER : SpousalIraRmdPolicy.Treatment.BENEFICIARY_401K;
        var policy = new SpousalIraRmdPolicy(plan, governmentRules.getRmdRules(), treatment, true,
                modeledIraDeathYear(plan), true, true);
        return runProjection(plan, ProjectionEvaluationContext.empty(), ProjectionEconomicPath.constant(
                plan.getPlanningAssumptions().getExpectedAnnualInvestmentReturn()), true, policy, versionedRoth);
    }

    /** Financial execution and independent replay for the explicitly retained original IRA-family revision. */
    public ProjectionExecutionResult projectOriginalRolloverIraFamily(RetirementPlan plan) {
        if (!requestsOriginalRolloverIraFamily(plan) || arkansasValidation != null || arkansasProduction) {
            throw new com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable(
                    plan.getPlanningAssumptions().getProjectionStartDate().getYear(),
                    com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.Reason.UNSUPPORTED_POLICY_OR_ACCOUNT,
                    "The original rollover IRA inheritance revision requires an eligible Florida Basic IRA route.");
        }
        SpousalInheritanceAdmission.requireNoOpeningBeneficiaryObligation(plan);
        var request = plan.getRothConversionRequest();
        boolean versionedRoth = RothConversionRequest.usesVersionedExecution(request);
        boolean owner = rolloverIraOwnerElection(plan);
        if (versionedRoth && request.getSourcePolicy() != null && !owner) {
            throw new SurvivorIraConversionSources.Unavailable(
                    "Survivor IRA conversion requires an admitted Spouse-as-Owner IRA projection.");
        }
        com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitAdmission.requireDeterministicSupported(plan);
        var treatment = owner ? SpousalIraRmdPolicy.Treatment.OWNER_IRA : SpousalIraRmdPolicy.Treatment.BENEFICIARY_IRA;
        var policy = new SpousalIraRmdPolicy(plan, governmentRules.getRmdRules(), treatment, true,
                modeledIraDeathYear(plan), true);
        return runProjection(plan, ProjectionEvaluationContext.empty(), ProjectionEconomicPath.constant(
                plan.getPlanningAssumptions().getExpectedAnnualInvestmentReturn()), true, policy, versionedRoth);
    }

    /** Explicit normal workflow. Contextual and analyzer entry points retain their versioned-request refusal. */
    public ProjectionExecutionResult projectNormalWithRothScheduling(RetirementPlan plan) {
        if (isFloridaBasic(plan)) {
            SpousalInheritanceAdmission.requireNoOpeningBeneficiaryObligation(plan);
        }
        return replayVersionedRothScheduling(plan);
    }

    /** Re-executes the retained policy for independent historical comparison without newer live admission. */
    public ProjectionExecutionResult replayVersionedRothScheduling(RetirementPlan plan) {
        if (!RothConversionRequest.usesVersionedExecution(plan.getRothConversionRequest())
                || arkansasValidation != null || arkansasProduction) {
            throw new RothConversionRequest.SchedulingUnavailable();
        }
        if (!supportsHistoricalRothScheduling(plan)) {
            if (isFloridaBasic(plan)) {
                throw new RothConversionRequest.SchedulingUnavailable(
                        "Version-1 Roth scheduling cannot run with this modeled death. "
                        + "A supported spousal retirement inheritance route requires a matching deceased spouse "
                        + "retirement account, an applicable inheritance election, and a projection year after death.",
                        SpousalInheritanceAdmission.inspect(plan));
            }
            throw new RothConversionRequest.SchedulingUnavailable();
        }
        if (plan.getRothConversionRequest().getSourcePolicy() != null && !(requestsSpousalIraRmd(plan) || isEmptySpousalRetirementSuccession(plan))) {
            throw new SurvivorIraConversionSources.Unavailable("Survivor IRA conversion requires an admitted Spouse-as-Owner IRA projection.");
        }
        com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitAdmission.requireDeterministicSupported(plan);
        boolean ownerEmployer = requestsSpousalPostRbd401kOwner(plan);
        boolean beneficiaryEmployer = requestsSpousalPostRbd401k(plan);
        boolean deathYearIra = requestsSpousalIraDeathYear(plan);
        SpousalIraRmdPolicy policy = null;
        if (requestsAppliedSpousalIraRmd(plan)) {
            var treatment = ownerEmployer ? SpousalIraRmdPolicy.Treatment.OWNER_ROLLOVER
                    : beneficiaryEmployer ? SpousalIraRmdPolicy.Treatment.BENEFICIARY_401K
                    : deathYearIra ? deathYearTreatment(plan) : successorOrdinaryTreatment(plan);
            policy = new SpousalIraRmdPolicy(plan, governmentRules.getRmdRules(), treatment, true,
                    ownerEmployer || beneficiaryEmployer || deathYearIra);
        }
        return runProjection(plan, ProjectionEvaluationContext.empty(), ProjectionEconomicPath.constant(
                plan.getPlanningAssumptions().getExpectedAnnualInvestmentReturn()), true, policy, true);
    }

    /** Only the top-level deterministic workflow dispatches to this financial policy. */
    public static boolean requestsSpousalIraRmd(RetirementPlan plan) {
        return SpousalIraRmdPolicy.requested(plan);
    }

    public static boolean requestsSpousal401kRollover(RetirementPlan plan) {
        return SpousalIraRmdPolicy.rolloverRequested(plan);
    }

    public static boolean requestsSpousalBeneficiaryIraRmd(RetirementPlan plan) {
        return SpousalIraRmdPolicy.beneficiaryRequested(plan);
    }

    public static boolean requestsSpousalBeneficiary401kRmd(RetirementPlan plan) {
        return SpousalIraRmdPolicy.beneficiary401kRequested(plan);
    }

    public static boolean requestsAppliedSpousalIraRmd(RetirementPlan plan) {
        return requestsSpousalIraRmd(plan) || requestsSpousal401kRollover(plan) || requestsSpousalBeneficiaryIraRmd(plan)
                || requestsSpousalBeneficiary401kRmd(plan);
    }

    /** A detached ordinary deterministic input, without analyzer or economic path overrides. */
    public ProjectionExecutionResult projectSpousalIraRmd(RetirementPlan frozenPlan) {
        return projectSpousalIraRmd(frozenPlan, SpousalIraRmdPolicy.Treatment.OWNER_IRA);
    }

    public ProjectionExecutionResult projectSpousal401kRollover(RetirementPlan frozenPlan) {
        return projectSpousalIraRmd(frozenPlan, SpousalIraRmdPolicy.Treatment.OWNER_ROLLOVER);
    }

    public ProjectionExecutionResult projectSpousalBeneficiaryIraRmd(RetirementPlan frozenPlan) {
        return projectSpousalIraRmd(frozenPlan, SpousalIraRmdPolicy.Treatment.BENEFICIARY_IRA);
    }

    public ProjectionExecutionResult projectSpousalBeneficiary401kRmd(RetirementPlan frozenPlan) {
        return projectSpousalIraRmd(frozenPlan, SpousalIraRmdPolicy.Treatment.BENEFICIARY_401K);
    }

    public static boolean requestsSpousalIraDeathYear(RetirementPlan plan) {
        return (requestsSpousalIraRmd(plan) || requestsSpousalBeneficiaryIraRmd(plan)) && modeledIraDeathYear(plan);
    }

    static boolean modeledIraDeathYear(RetirementPlan plan) {
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(),
                plan.getPlanningAssumptions().getDeathScenarioAssumptions(), Optional.empty());
        return plan.getHousehold().peopleByOwner().entrySet().stream().anyMatch(entry -> {
            var birth = entry.getValue().getBirthDate();
            return birth != null && birth.getYear() >= 1960
                    && deaths.deathDate(entry.getKey()).filter(date -> date.getYear() >= birth.getYear() + 75).isPresent();
        });
    }

    public static boolean requestsSpousalPostRbd401k(RetirementPlan plan) {
        return requestsSpousalBeneficiary401kRmd(plan) && modeledPostRbd(plan);
    }

    public static boolean requestsSpousalPostRbd401kOwner(RetirementPlan plan) {
        return requestsSpousal401kRollover(plan) && modeledPostRbd(plan);
    }

    static boolean modeledPostRbd(RetirementPlan plan) {
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(),
                plan.getPlanningAssumptions().getDeathScenarioAssumptions(), Optional.empty());
        return plan.getHousehold().peopleByOwner().entrySet().stream().anyMatch(entry -> {
            var birth = entry.getValue().getBirthDate();
            return birth != null && birth.getYear() >= 1960
                    && deaths.deathDate(entry.getKey())
                            .filter(date -> date.isAfter(LocalDate.of(birth.getYear() + 76, 4, 1))).isPresent();
        });
    }

    public ProjectionExecutionResult projectSpousalPostRbd401kOwner(RetirementPlan plan) {
        return projectSpousalIraRmd(plan, SpousalIraRmdPolicy.Treatment.OWNER_ROLLOVER, true, true);
    }

    public record PostRbd401kOwnerHistory(
            java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership> owner,
            java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership> beforeRollover) { }

    public PostRbd401kOwnerHistory spousalPostRbd401kOwnerHistory(RetirementPlan plan,
            Map<IncomeSourceAttribution.AccountReference, Spousal401kRollover> rollovers) {
        var policy = new SpousalIraRmdPolicy(plan, governmentRules.getRmdRules(),
                SpousalIraRmdPolicy.Treatment.OWNER_ROLLOVER, true, true);
        var verified = Map.copyOf(rollovers);
        return new PostRbd401kOwnerHistory(year -> policy.ownership(year, verified), policy::rolloverPaymentOwnership);
    }

    public ProjectionExecutionResult projectSpousalPostRbd401k(RetirementPlan plan) {
        return projectSpousalIraRmd(plan, SpousalIraRmdPolicy.Treatment.BENEFICIARY_401K, true, true);
    }

    public java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership>
            spousalPostRbd401kOwnership(RetirementPlan frozenPlan) {
        var policy = new SpousalIraRmdPolicy(frozenPlan, governmentRules.getRmdRules(),
                SpousalIraRmdPolicy.Treatment.BENEFICIARY_401K, true, true);
        return policy::ownership;
    }

    public static boolean requiresSpousalOpeningHistory(RetirementPlan plan,
            com.daviddunn.retirementplanner.domain.financial.Account account) {
        if (!(account.getType() == AccountType.TRADITIONAL_IRA && requestsSpousalIraDeathYear(plan)
                || account.getType().getRmdAccountCategory() == com.daviddunn.retirementplanner.domain.rmd.RmdAccountCategory.IRA
                    && (requestsOriginalRolloverIraFamily(plan) || requestsCombinedSpousalFamilies(plan)) && modeledIraDeathYear(plan)
                || account.getType() == AccountType.TRADITIONAL_401K && (requestsSpousalPostRbd401k(plan) || requestsSpousalPostRbd401kOwner(plan)))) return false;
        var assumptions = plan.getPlanningAssumptions();
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(), assumptions.getDeathScenarioAssumptions(),
                Optional.empty());
        var person = plan.getHousehold().peopleByOwner().get(account.getOwnership());
        return person != null && deaths.deathDate(account.getOwnership()).isPresent()
                && assumptions.getProjectionStartDate().getYear() > person.getBirthDate().getYear() + 75;
    }

    public ProjectionExecutionResult projectSpousalIraDeathYear(RetirementPlan frozenPlan) {
        return projectSpousalIraRmd(frozenPlan, deathYearTreatment(frozenPlan), true, true);
    }

    private static SpousalIraRmdPolicy.Treatment deathYearTreatment(RetirementPlan plan) {
        return requestsSpousalBeneficiaryIraRmd(plan) ? SpousalIraRmdPolicy.Treatment.BENEFICIARY_IRA
                : SpousalIraRmdPolicy.Treatment.OWNER_IRA;
    }

    public java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership>
            spousalIraDeathYearOwnership(RetirementPlan frozenPlan) {
        var policy = new SpousalIraRmdPolicy(frozenPlan, governmentRules.getRmdRules(),
                deathYearTreatment(frozenPlan), true, true);
        return policy::ownership;
    }

    public ProjectionExecutionResult projectSpousalSuccessorOrdinary(RetirementPlan frozenPlan) {
        return projectSpousalIraRmd(frozenPlan, successorOrdinaryTreatment(frozenPlan), true);
    }

    /** Resolves the Schema 8 ownership chronology without executing a financial projection. */
    public java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership>
            retainedOrdinarySpousalOwnership(RetirementPlan frozen,
                    Map<IncomeSourceAttribution.AccountReference, Spousal401kRollover> rollovers) {
        var policy = new SpousalIraRmdPolicy(frozen, governmentRules.getRmdRules(), successorOrdinaryTreatment(frozen), true);
        return year -> policy.reportingOwnership(year, rollovers);
    }

    private static SpousalIraRmdPolicy.Treatment successorOrdinaryTreatment(RetirementPlan frozenPlan) {
        return requestsSpousalBeneficiary401kRmd(frozenPlan) ? SpousalIraRmdPolicy.Treatment.BENEFICIARY_401K
                : requestsSpousalBeneficiaryIraRmd(frozenPlan) ? SpousalIraRmdPolicy.Treatment.BENEFICIARY_IRA
                : requestsSpousal401kRollover(frozenPlan) ? SpousalIraRmdPolicy.Treatment.OWNER_ROLLOVER
                : SpousalIraRmdPolicy.Treatment.OWNER_IRA;
    }

    private ProjectionExecutionResult projectSpousalIraRmd(RetirementPlan frozenPlan, SpousalIraRmdPolicy.Treatment treatment) {
        return projectSpousalIraRmd(frozenPlan, treatment, false);
    }

    private ProjectionExecutionResult projectSpousalIraRmd(RetirementPlan frozenPlan,
            SpousalIraRmdPolicy.Treatment treatment, boolean ordinaryEnabled) {
        return projectSpousalIraRmd(frozenPlan, treatment, ordinaryEnabled, false);
    }

    private ProjectionExecutionResult projectSpousalIraRmd(RetirementPlan frozenPlan,
            SpousalIraRmdPolicy.Treatment treatment, boolean ordinaryEnabled, boolean deathYearPolicy) {
        if (arkansasValidation != null) throw new IllegalStateException("Spousal IRA RMD treatment requires Florida Basic.");
        com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitAdmission.requireDeterministicSupported(frozenPlan);
        var policy = new SpousalIraRmdPolicy(frozenPlan, governmentRules.getRmdRules(), treatment, ordinaryEnabled, deathYearPolicy);
        return runProjection(frozenPlan, ProjectionEvaluationContext.empty(), ProjectionEconomicPath.constant(
                frozenPlan.getPlanningAssumptions().getExpectedAnnualInvestmentReturn()), true, policy);
    }

    /** Rebinds authorized rows to the original accounts of a detached, validated historical graph. */
    public java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership>
            spousalIraRmdOwnership(RetirementPlan frozenPlan) {
        var policy = new SpousalIraRmdPolicy(frozenPlan, governmentRules.getRmdRules());
        return policy::ownership;
    }

    public java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership>
            spousal401kRolloverOwnership(RetirementPlan frozenPlan,
                Map<IncomeSourceAttribution.AccountReference,
                        com.daviddunn.retirementplanner.domain.retirementownership.Spousal401kRollover> rollovers) {
        var policy = new SpousalIraRmdPolicy(frozenPlan, governmentRules.getRmdRules(), true);
        var verifiedRollovers = Map.copyOf(rollovers);
        return year -> policy.ownership(year, verifiedRollovers);
    }

    public java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership>
            spousalBeneficiaryIraOwnership(RetirementPlan frozenPlan) {
        var policy = new SpousalIraRmdPolicy(frozenPlan, governmentRules.getRmdRules(), SpousalIraRmdPolicy.Treatment.BENEFICIARY_IRA);
        return policy::ownership;
    }

    public java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership>
            spousalBeneficiary401kOwnership(RetirementPlan frozenPlan) {
        var policy = new SpousalIraRmdPolicy(frozenPlan, governmentRules.getRmdRules(), SpousalIraRmdPolicy.Treatment.BENEFICIARY_401K);
        return policy::ownership;
    }

    /** Known funding constraints become outcomes; unrelated errors still throw. */
    public ProjectionExecutionResult projectWithOutcome(
            RetirementPlan plan,
            ProjectionEvaluationContext context,
            ProjectionEconomicPath economicPath) {
        return executeInternal(plan, context, economicPath, true);
    }

    private ProjectionExecutionResult executeInternal(
            RetirementPlan plan,
            ProjectionEvaluationContext evaluationContext,
            ProjectionEconomicPath economicPath,
            boolean structured) {
        RothConversionRequest.requireExecutable(plan.getRothConversionRequest());
        if (arkansasProduction && (!selectsArkansas(plan) || arkansasRunControl.get() == null)) {
            throw new IllegalStateException("Arkansas production requires Arkansas inputs and a controlled calculation scope.");
        }
        if (selectsArkansas(plan) && !arkansasProduction) {
            throw new ArkansasProjectionUnavailableException(plan.getPlanningAssumptions().getProjectionStartDate().getYear(),
                    ArkansasProjectionUnavailableException.Reason.SOURCE_OR_TAX,
                    "This action requires the controlled Arkansas projection route.",
                    com.daviddunn.retirementplanner.domain.tax.state.ArkansasTaxIssue.of(
                            com.daviddunn.retirementplanner.domain.tax.state.ArkansasTaxIssue.Kind.POLICY), java.util.List.of());
        }
        ProjectionExecutionResult execution;
        try {
            if (arkansasProduction) {
                boolean analysisContext = arkansasObserver.get() != null
                        || !ProjectionEvaluationContext.empty().equals(evaluationContext);
                if (analysisContext && ConditionalBenefitAdmission.hasArkansasConditionalBenefits(plan)
                        || ConditionalBenefitAdmission.usesArkansasRegularTaxOnly(plan)
                            && (analysisContext || !arkansasRunControl.get().deterministic())) {
                    ConditionalBenefitAdmission.requireAnalyzerSupported(plan);
                }
            }
            execution = runProjection(plan, evaluationContext, economicPath, structured, null);
        } catch (com.daviddunn.retirementplanner.domain.tax.NiitUnsupportedInputException failure) {
            if (arkansasValidation == null) throw failure;
            throw arkansasNiitUnavailable(plan.getPlanningAssumptions().getProjectionStartDate().getYear(), failure);
        }
        if (arkansasValidation != null) {
            var observer = arkansasObserver.get();
            if (observer != null) observer.accept(plan, evaluationContext, execution);
        }
        return execution;
    }

    private ProjectionExecutionResult runProjection(
            RetirementPlan plan, ProjectionEvaluationContext evaluationContext,
            ProjectionEconomicPath economicPath, boolean structured, SpousalIraRmdPolicy spousalIra) {
        return runProjection(plan, evaluationContext, economicPath, structured, spousalIra, false);
    }

    public static boolean requestsRothSuccession(RetirementPlan plan) {
        if (!isFloridaBasic(plan)) return false;
        var assumptions = plan.getPlanningAssumptions();
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(), assumptions.getDeathScenarioAssumptions(),
                Optional.empty());
        int finalYear = SpousalIraRmdPolicy.finalRequestYear(plan);
        return plan.getAccountPortfolio().getAccounts().stream().anyMatch(account ->
                (account.getType() == AccountType.ROTH_IRA || account.getType() == AccountType.ROTH_401K)
                        && SpousalInheritanceAdmission.hasFinancialExposure(account)
                        && deaths.deathDate(account.getOwnership()).filter(date -> date.getYear() <= finalYear).isPresent());
    }

    /** Financial execution for a separately applied Roth employer succession policy. */
    public ProjectionExecutionResult projectSpousalRothEmployerSuccession(RetirementPlan plan) {
        RothEmployerSuccession succession;
        try {
            succession = RothEmployerSuccession.requireSupported(plan, isFloridaBasic(plan)
                    && arkansasValidation == null && !arkansasProduction);
        } catch (SpousalIraRmdUnavailable refusal) {
            throw refusal;
        } catch (IllegalArgumentException invalid) {
            var admission = SpousalInheritanceAdmission.inspect(plan);
            int year = admission.effectiveDeathYear() == null
                    ? plan.getPlanningAssumptions().getProjectionStartDate().getYear()
                    : admission.effectiveDeathYear();
            var refusal = new SpousalIraRmdUnavailable(year,
                    SpousalIraRmdUnavailable.Reason.UNSUPPORTED_POLICY_OR_ACCOUNT, invalid.getMessage());
            refusal.initCause(invalid);
            throw refusal;
        }
        com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitAdmission.requireDeterministicSupported(plan);
        var request = plan.getRothConversionRequest();
        boolean versioned = RothConversionRequest.usesVersionedExecution(request);
        var traditional = rothTraditionalPolicy(plan, succession, versioned);
        return runProjection(plan, ProjectionEvaluationContext.empty(), ProjectionEconomicPath.constant(
                plan.getPlanningAssumptions().getExpectedAnnualInvestmentReturn()), true, traditional,
                versioned, succession);
    }

    private SpousalIraRmdPolicy rothTraditionalPolicy(RetirementPlan plan, RothEmployerSuccession succession,
            boolean versioned) {
        var request = plan.getRothConversionRequest();
        SpousalIraRmdPolicy traditional = null;
        if (succession.traditionalIras() || succession.traditionalEmployers()) {
            boolean combined = requestsCombinedSpousalFamilies(plan);
            if (succession.traditionalIras() && succession.traditionalEmployers() && !combined) {
                throw new IllegalArgumentException("The deceased traditional IRA and employer sources need an admitted combined route.");
            }
            boolean rollover = requestsOriginalRolloverIraFamily(plan);
            if (!combined && !rollover && !requestsAppliedSpousalIraRmd(plan)) {
                throw new IllegalArgumentException("Roth succession requires a separately supported traditional inheritance route.");
            }
            boolean ownerEmployer = requestsSpousalPostRbd401kOwner(plan);
            boolean beneficiaryEmployer = requestsSpousalPostRbd401k(plan);
            boolean deathYearIra = requestsSpousalIraDeathYear(plan);
            var treatment = combined
                    ? rolloverIraOwnerElection(plan) ? SpousalIraRmdPolicy.Treatment.OWNER_ROLLOVER
                            : SpousalIraRmdPolicy.Treatment.BENEFICIARY_401K
                    : rollover ? rolloverIraOwnerElection(plan) ? SpousalIraRmdPolicy.Treatment.OWNER_IRA
                            : SpousalIraRmdPolicy.Treatment.BENEFICIARY_IRA
                    : ownerEmployer ? SpousalIraRmdPolicy.Treatment.OWNER_ROLLOVER
                    : beneficiaryEmployer ? SpousalIraRmdPolicy.Treatment.BENEFICIARY_401K
                    : deathYearIra ? deathYearTreatment(plan) : successorOrdinaryTreatment(plan);
            traditional = new SpousalIraRmdPolicy(plan, governmentRules.getRmdRules(), treatment, true,
                    combined || rollover ? modeledIraDeathYear(plan) : ownerEmployer || beneficiaryEmployer || deathYearIra,
                    combined || rollover, combined, true);
            if (versioned && request.getSourcePolicy() != null && !rolloverIraOwnerElection(plan)) {
                throw new SurvivorIraConversionSources.Unavailable(
                        "Survivor IRA conversion requires an admitted Spouse-as-Owner IRA projection.");
            }
        }
        return traditional;
    }

    /** Reads traditional ownership from an already validated frozen Roth composition. No financial run. */
    public java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership>
            retainedRothTraditionalOwnership(RetirementPlan frozen, String traditionalPolicy,
                    Map<IncomeSourceAttribution.AccountReference, Spousal401kRollover> rollovers) {
        var succession = RothEmployerSuccession.requireSupported(frozen, isFloridaBasic(frozen));
        var policy = rothTraditionalPolicy(frozen, succession,
                RothConversionRequest.usesVersionedExecution(frozen.getRothConversionRequest()));
        if (policy == null || !policy.rothCompositionPolicy().equals(traditionalPolicy)) {
            throw new IllegalArgumentException("Traditional composition does not match the retained policy.");
        }
        return year -> policy.reportingOwnership(year, rollovers);
    }

    /** Schema 12 and 13 use their original ownership policy without running annual calculations. */
    public java.util.function.IntFunction<com.daviddunn.retirementplanner.domain.retirementownership.AnnualRetirementOwnership>
            retainedOriginalIraOwnership(RetirementPlan frozen, boolean combined,
                    Map<IncomeSourceAttribution.AccountReference, Spousal401kRollover> rollovers) {
        if (combined ? !requestsCombinedSpousalFamilies(frozen) : !requestsOriginalRolloverIraFamily(frozen)) {
            throw new IllegalArgumentException("Original IRA ownership is outside the recorded policy.");
        }
        var treatment = rolloverIraOwnerElection(frozen)
                ? combined ? SpousalIraRmdPolicy.Treatment.OWNER_ROLLOVER : SpousalIraRmdPolicy.Treatment.OWNER_IRA
                : combined ? SpousalIraRmdPolicy.Treatment.BENEFICIARY_401K : SpousalIraRmdPolicy.Treatment.BENEFICIARY_IRA;
        var policy = new SpousalIraRmdPolicy(frozen, governmentRules.getRmdRules(), treatment, true,
                modeledIraDeathYear(frozen), true, combined);
        return year -> policy.reportingOwnership(year, rollovers);
    }

    private ProjectionExecutionResult runProjection(RetirementPlan plan, ProjectionEvaluationContext evaluationContext,
            ProjectionEconomicPath economicPath, boolean structured, SpousalIraRmdPolicy spousalIra, boolean versionedRoth) {
        return runProjection(plan, evaluationContext, economicPath, structured, spousalIra, versionedRoth, null);
    }

    private ProjectionExecutionResult runProjection(RetirementPlan plan, ProjectionEvaluationContext evaluationContext,
            ProjectionEconomicPath economicPath, boolean structured, SpousalIraRmdPolicy spousalIra, boolean versionedRoth,
            RothEmployerSuccession rothSuccession) {
        return runProjection(plan, evaluationContext, economicPath, structured, spousalIra, versionedRoth, rothSuccession,
                false, FrozenEmployerProfile.NONE, pricingFor(plan), false);
    }

    private ProjectionExecutionResult runProjection(RetirementPlan plan, ProjectionEvaluationContext evaluationContext,
            ProjectionEconomicPath economicPath, boolean structured, SpousalIraRmdPolicy spousalIra, boolean versionedRoth,
            RothEmployerSuccession rothSuccession, boolean frozenSepSimple, FrozenEmployerProfile frozenEmployer,
            RunPricing pricing, boolean independentFederalProducts) {
        java.util.Objects.requireNonNull(plan, "Retirement plan is required.");
        if (!versionedRoth) RothConversionRequest.requireExecutable(plan.getRothConversionRequest());
        plan.validateHouseholdReferences();
        boolean modelsNiit = pricing.funding().modelsNiit();
        boolean boundedNiit = pricing.funding().usesBoundedNiit();
        validateProjectionInputs(plan, evaluationContext, pricing.funding().stateLocalTaxPolicy(), modelsNiit,
                frozenSepSimple, frozenEmployer, boundedNiit, independentFederalProducts);
        if (pricing.settlement() instanceof AnnualStateTaxPolicy.Disabled
                || pricing.settlement() instanceof AnnualStateTaxPolicy.Estimated) {
            MedicarePremiumCalculator.requireSupportedFilingStatus(getFilingStatus(plan.getPlanningAssumptions()));
        }
        java.util.Objects.requireNonNull(economicPath, "Economic path is required.");
        java.util.Objects.requireNonNull(
                evaluationContext,
                "Projection evaluation context is required.");

        Projection projection =
                new Projection();


        /*
         * Create an independent projected portfolio
         * from the user's actual account balances.
         *
         * The RetirementPlan accounts themselves
         * are never modified by the projection.
         */
        ProjectedPortfolio projectedPortfolio =
                ProjectedPortfolio.from(
                        plan.getAccountPortfolio());

        PlanningAssumptions assumptions =
                plan.getPlanningAssumptions();

        LocalDate projectionStartDate =
                assumptions.getProjectionStartDate();

        WithdrawalStrategy withdrawalStrategy =
                WithdrawalStrategyFactory.create(
                        plan
                                .getPlanningAssumptions()
                                .getWithdrawalAssumptions()
                                .getWithdrawalStrategyType());

        int startYear =
                projectionStartDate.getYear();

        int endingYear = evaluationContext.resolveEndingYear(startYear,
                Math.addExact(startYear, assumptions.getProjectionLengthYears() - 1));
        int projectionLength = Math.addExact(Math.subtractExact(endingYear, startYear), 1);
        economicPath.requireCoverage(startYear, endingYear);
        evaluationContext.inflationPath().ifPresent(path -> path.requireCoverage(startYear, endingYear));
        evaluationContext.expensePath().ifPresent(path -> path.validateBinding(
                plan.getHousehold().getExpenses(), startYear, endingYear));

        EffectiveHouseholdDeathView deathView = EffectiveHouseholdDeathView.resolve(
                plan.getHousehold(), assumptions.getDeathScenarioAssumptions(), evaluationContext.householdLifetimeScenario());

        Map<Integer, HouseholdSocialSecurityResult> socialSecurityByYear =
                socialSecurityProjectionIncomeProvider.calculate(
                        plan,
                        startYear,
                        endingYear,
                        evaluationContext,
                        deathView);

        /*
         * There is intentionally no prior-year-end
         * snapshot for the first projection year.
         *
         * The starting portfolio represents balances
         * as of the projection start date, not
         * necessarily the previous December 31.
         */
        RmdBalanceSnapshot priorYearEndSnapshot =
                null;

        boolean lifetimeRun = evaluationContext.householdLifetimeScenario().isPresent();
        var benefitDefinitions = plan.getConditionalBenefits();
        boolean annuityExecution = modelsNiit && !boundedNiit;
        boolean annuityOpeningCash = annuityExecution && com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission.hasOpeningNonqualifiedCash(plan.getAccountPortfolio());
        var benefitPrimaryBirth = plan.getHousehold().getPrimaryPerson().getBirthDate();
        var benefitSpouseBirth = plan.getHousehold().spouse().map(Person::getBirthDate);
        var benefitOpening = plan.getPlanningAssumptions().getProjectionStartDate();
        boolean householdRmdHasOccurred = false;
        boolean versionedRmdHasOccurred = false;
        var priorOwnerIraRmdEvents = java.util.EnumSet.noneOf(AccountOwnership.class);
        BigDecimal generalExpenseMultiplier = BigDecimal.ONE;
        var rothOwners = new java.util.ArrayList<RothSuccessionExecutionEvidence.OwnAccount>();
        var rothTransfers = new java.util.ArrayList<RothSuccessionExecutionEvidence.Transfer>();
        var controlledRun = arkansasValidation == null ? null : arkansasRunControl.get();
        Map<IncomeSourceAttribution.AccountReference,
                com.daviddunn.retirementplanner.domain.retirementownership.Spousal401kRollover> rollovers = Map.of();
        for (int yearOffset = 0;
             yearOffset < projectionLength;
             yearOffset++) {
            if (controlledRun != null) controlledRun.cancellation().throwIfCancellationRequested();
            checkProtectedProjectionCancellation(spousalIra, versionedRoth || rothSuccession != null);

            int calendarYear =
                    startYear + yearOffset;

            if (yearOffset > 0 && evaluationContext.inflationPath().isPresent()) {
                generalExpenseMultiplier = generalExpenseMultiplier.multiply(BigDecimal.ONE.add(
                        evaluationContext.inflationPath().orElseThrow().inflationForYear(calendarYear)));
            }

            ProjectionYearCalculation calculation;
            var conditionalBenefits = benefitDefinitions.isEmpty()
                    ? com.daviddunn.retirementplanner.domain.benefit.AnnualBenefitEvaluation.EMPTY
                    : new com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitEvaluator().evaluate(benefitDefinitions,
                            new com.daviddunn.retirementplanner.domain.benefit.BenefitEvaluationContext(benefitPrimaryBirth,benefitSpouseBirth,deathView,benefitOpening,calendarYear));
            try {
                if (!legacyTaxableOwnership) {
                    projectedPortfolio = projectedPortfolio.withTaxableSuccession(
                            TaxableAccountSuccession.resolve(deathView, calendarYear));
                }
                var annualReturn = economicPath.investmentReturnForYear(calendarYear);
                if (rothSuccession != null) {
                    projectedPortfolio = rothSuccession.applyOpeningTransfers(projectedPortfolio, calendarYear,
                            rothOwners, rothTransfers);
                }
                var mandatory = spousalIra == null ? null
                        : spousalIra.mandatoryBeforeRollover(calendarYear, projectedPortfolio, priorYearEndSnapshot);
                OpeningEmployerPayment openingPayment = null;
                if (mandatory != null) {
                    var obligations = mandatory.beneficiaryEmployerObligations();
                    var payment = withdrawalAllocator.allocateHouseholdRmds(projectedPortfolio,
                            new HouseholdRmdResult(HouseholdRmdResult.zero().ownerResults(), null, obligations), mandatory);
                    openingPayment = new OpeningEmployerPayment(payment, obligations);
                }
                var afterOpeningPayment = openingPayment == null ? projectedPortfolio : openingPayment.allocation().getPortfolio();
                if (spousalIra != null && rollovers.isEmpty()) {
                    rollovers = spousalIra.rolloversAtOpening(calendarYear, afterOpeningPayment, priorYearEndSnapshot, mandatory);
                }
                var membership = spousalIra == null ? null
                        : spousalIra.membership(calendarYear, afterOpeningPayment,
                                priorYearEndSnapshot == null && spousalIra.inSurvivorPeriod(calendarYear)
                                        ? RmdBalanceSnapshot.fromOpeningRmdData(plan.getAccountPortfolio(), calendarYear)
                                        : priorYearEndSnapshot, rollovers, ownerAccessibleSuccessors);
                var annualWithdrawalStrategy = rothSuccession == null
                        ? withdrawalStrategy : rothSuccession.restrict(withdrawalStrategy, calendarYear);
                if (authorizedSurvivorFunding && spousalIra != null) {
                    annualWithdrawalStrategy = spousalIra.restrictOrdinaryFunding(
                            annualWithdrawalStrategy, calendarYear, membership, rothSuccession != null);
                }
                if (annuityExecution) com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission.requireGrowthSupported(
                        annuityOpeningCash, projectedPortfolio.getRetainedNonQualifiedAssets(), annualReturn);
                calculation = calculateProjectionYear(
                            plan,
                            yearOffset,
                            calendarYear,
                            projectedPortfolio,
                            priorYearEndSnapshot,
                            annualWithdrawalStrategy,
                            socialSecurityByYear.getOrDefault(
                                    calendarYear,
                                    HouseholdSocialSecurityResult.zero()),
                            deathView,
                            lifetimeRun,
                            versionedRoth ? versionedRmdHasOccurred : householdRmdHasOccurred,
                            priorOwnerIraRmdEvents,
                            annualReturn,
                            evaluationContext.inflationPath().isPresent() ? generalExpenseMultiplier : null,
                            evaluationContext.expensePath().orElse(null), conditionalBenefits, pricing,
                            spousalIra, membership, openingPayment, rothSuccession, null, new MedicareSettlement());
            } catch (RuntimeException exception) {
                if (arkansasValidation != null && exception instanceof com.daviddunn.retirementplanner.domain.tax.NiitUnsupportedInputException) {
                    throw arkansasNiitUnavailable(calendarYear, exception);
                }
                if (!structured || !(exception.getCause() instanceof FundingConstraint constraint)) {
                    throw exception;
                }
                var household = plan.getHousehold();
                var date = LocalDate.of(calendarYear, 12, 31);
                var failure = new FundingFailure(
                        calendarYear, yearOffset,
                        reportingAge(household.getPrimaryPerson(), date),
                        household.spouse().flatMap(person -> reportingAge(person, date)),
                        constraint.stage, constraint.owner, constraint.required, constraint.available,
                        constraint.required.subtract(constraint.available));
                return new ProjectionExecutionResult.InsufficientFunds(projection.getYears(), failure);
            }

            ProjectionYear projectionYear =
                    calculation.getProjectionYear();

            householdRmdHasOccurred |= projectionYear.getRequiredMinimumDistribution().signum() > 0;
            versionedRmdHasOccurred |= calculation.positiveMandatoryRmd();
            priorOwnerIraRmdEvents.addAll(calculation.ownerIraRmdEvents());
            ProjectedPortfolio endingPortfolio =
                    calculation.getEndingPortfolio();

            projection.addYear(
                    projectionYear);


            /*
             * The ending portfolio represents the
             * modeled December 31 balances for this
             * calendar year.
             *
             * Those balances become the RMD balance
             * snapshot used by the following year.
             */
            priorYearEndSnapshot =
                    RmdBalanceSnapshot.from(
                            LocalDate.of(
                                    calendarYear,
                                    12,
                                    31),
                            endingPortfolio);

            projectedPortfolio =
                    endingPortfolio;
            checkProtectedProjectionCancellation(spousalIra, versionedRoth || rothSuccession != null);
            if (controlledRun != null) {
                controlledRun.cancellation().throwIfCancellationRequested();
                controlledRun.completedYears().accept(projection.getYearsProjected());
            }
        }

        return new ProjectionExecutionResult.Completed(projection.getYears(), rothSuccession == null ? null
                : new RothSuccessionExecutionEvidence(!rothSuccession.federalAuthority()
                        ? spousalIra == null ? "NONE" : spousalIra.rothCompositionPolicy()
                        : pricing.settlement() instanceof AnnualStateTaxPolicy.Detailed
                            ? FederalRetirementIntegration.POLICY
                            : rothTransfers.isEmpty() ? FederalRetirementIntegration.POLICY : FEDERAL_ONLY_ROTH_EMPLOYER_POLICY,
                        rothOwners, rothTransfers));
    }

    private static void checkProtectedProjectionCancellation(SpousalIraRmdPolicy policy, boolean versionedRoth) {
        if ((policy != null || versionedRoth) && Thread.currentThread().isInterrupted()) {
            throw new java.util.concurrent.CancellationException("Projection canceled.");
        }
    }

    private static ArkansasProjectionUnavailableException arkansasNiitUnavailable(int year, RuntimeException failure) {
        return new ArkansasProjectionUnavailableException(year,
                ArkansasProjectionUnavailableException.Reason.SOURCE_OR_TAX, failure.getMessage(),
                com.daviddunn.retirementplanner.domain.tax.state.ArkansasTaxIssue.of(
                        com.daviddunn.retirementplanner.domain.tax.state.ArkansasTaxIssue.Kind.NIIT), java.util.List.of());
    }

    private static Optional<Integer> reportingAge(Person person, LocalDate date) {
        if (person == null || person.getBirthDate() == null) {
            return Optional.empty();
        }
        return Optional.of(person.getAge(date));
    }

    private static void reconcileTaxFundingDebits(int year, List<IncomeSourceAttribution> expected,
            List<IncomeSourceAttribution> executed) {
        if (expected.size() == executed.size()) {
            int index = 0;
            for (; index < expected.size(); index++) {
                var receipt = expected.get(index);
                var debit = executed.get(index);
                if (!receipt.account().equals(debit.account()) || receipt.grossAmount().compareTo(debit.grossAmount()) != 0) {
                    break;
                }
            }
            if (index == expected.size()) return;
        }
        throw new SpousalIraRmdUnavailable(year, SpousalIraRmdUnavailable.Reason.INCONSISTENT_WITHDRAWAL_DEBIT,
                "Tax funding receipts differ from executed source debits.");
    }

    private record OpeningEmployerPayment(ProjectedWithdrawalAllocation allocation,
            List<com.daviddunn.retirementplanner.domain.rmd.Beneficiary401kRmd> obligations) {
        BigDecimal amount() { return allocation.getWithdrawalBreakdown().getTotalWithdrawal(); }
    }

    private ProjectionYearCalculation calculateProjectionYear(
            RetirementPlan plan,
            int yearOffset,
            int calendarYear,
            ProjectedPortfolio projectedPortfolio,
            RmdBalanceSnapshot priorYearEndSnapshot,
            WithdrawalStrategy withdrawalStrategy,
            HouseholdSocialSecurityResult socialSecurityResult,
            EffectiveHouseholdDeathView deathView,
            boolean lifetimeRun,
            boolean householdRmdHasOccurred,
            java.util.Set<AccountOwnership> priorOwnerIraRmdEvents,
            BigDecimal annualInvestmentReturn,
            BigDecimal generalExpenseMultiplier,
            ProjectionExpensePath expensePath,
            com.daviddunn.retirementplanner.domain.benefit.AnnualBenefitEvaluation conditionalBenefits,
            RunPricing pricing,
            SpousalIraRmdPolicy spousalIra,
            SpousalIraRmdMembership membership,
            OpeningEmployerPayment openingPayment,
            RothEmployerSuccession rothSuccession,
            MedicarePremiumCalculation authoritativeMedicarePremium,
            MedicareSettlement medicareSettlement) {

        var financialMode = pricing.receiptMode();
        BigDecimal beginningAssets =
                projectedPortfolio.getTotalBalance();
        var investableAtOpening = openingPayment == null ? projectedPortfolio : openingPayment.allocation().getPortfolio();
        var openingMandatoryAmount = openingPayment == null ? BigDecimal.ZERO : openingPayment.amount();
        var growthBasis = investableAtOpening.getTotalBalance();

        PlanningAssumptions assumptions =
                plan.getPlanningAssumptions();

        LocalDate projectionStartDate =
                assumptions.getProjectionStartDate();

        GovernmentRules projectedGovernmentRules =
                governmentRuleProjectionService.project(
                        governmentRules,
                        assumptions,
                        calendarYear, pricing.funding().stateLocalTaxPolicy());

        BigDecimal investmentGrowth =
                calculateInvestmentGrowth(
                        growthBasis,
                        annualInvestmentReturn,
                        yearOffset,
                        projectionStartDate);

        BigDecimal beginningRetainedNonQualifiedAssets =
                projectedPortfolio.getRetainedNonQualifiedAssets();

        BigDecimal retainedNonQualifiedAssetGrowth =
                calculateRetainedNonQualifiedAssetGrowth(
                        investmentGrowth,
                        beginningRetainedNonQualifiedAssets,
                        growthBasis);

        BigDecimal accountAssetGrowth =
                investmentGrowth.subtract(
                        retainedNonQualifiedAssetGrowth);

        LocalDate projectionDate =
                yearOffset == 0
                        ? projectionStartDate
                        : LocalDate.of(
                        calendarYear,
                        12,
                        31);

        Household household =
                plan.getHousehold();

        boolean survivorIraPeriod = spousalIra != null && spousalIra.inSurvivorPeriod(calendarYear);
        Set<AccountOwnership> eligibleOwners = household.peopleByOwner().keySet().stream()
                .filter(owner -> !lifetimeRun && arkansasValidation == null && !survivorIraPeriod && rothSuccession == null
                        || deathView.isAlive(owner, calendarYear))
                .collect(java.util.stream.Collectors.toUnmodifiableSet());
        Optional<PensionIncomeResult> pensionResult = Optional.of(householdPensionIncomeCalculator
                .calculateWithSources(household, projectionDate, deathView));
        pricing = pricing.forPensions(plan.getIndependentTaxPolicy(), pensionResult.orElseThrow());
        Optional<BigDecimal> authoritativePensionIncome = pensionResult.map(PensionIncomeResult::total);

        BigDecimal guaranteedIncome =
                calculateTotalIncome(
                        household,
                        projectionDate,
                        assumptions,
                        socialSecurityResult,
                        deathView, authoritativePensionIncome);

        var conditionalSources = new java.util.ArrayList<>(conditionalBenefits.receipts().stream().map(IncomeSourceAttribution::conditional).toList());
        if (financialMode != null) conditionalSources.add(IncomeSourceAttribution.calculationPolicy(financialMode, calendarYear));
        if (!conditionalBenefits.receipts().isEmpty()) guaranteedIncome = guaranteedIncome.add(conditionalBenefits.gross());

        BigDecimal annualExpenses =
                calculateProjectedExpenses(
                        household,
                        assumptions,
                        yearOffset,
                        projectionDate,
                        deathView,
                        generalExpenseMultiplier,
                        expensePath);

        BigDecimal cashFlowExpenses =
                annualExpenses.add(
                        authoritativeMedicarePremium == null
                                ? BigDecimal.ZERO
                                : authoritativeMedicarePremium
                                        .totalAnnualMedicarePremium());



        /*
         * Calculate the complete household RMD
         * result rather than immediately reducing
         * it to a single dollar amount.
         */
        OpeningRmdCalculation openingRmdCalculation = yearOffset == 0
                ? openingRmdCalculator.calculate(
                        plan,
                        calendarYear,
                        governmentRules, eligibleOwners)
                : null;

        HouseholdRmdResult annualHouseholdRmdResult =
                openingRmdCalculation != null
                        ? openingRmdCalculation.getAnnualRequirement()
                        : calculateRequiredMinimumDistribution(
                                plan,
                                calendarYear,
                                priorYearEndSnapshot, eligibleOwners, membership);

        HouseholdRmdResult projectedPeriodRmdResult =
                openingRmdCalculation != null
                        ? openingRmdCalculation.getRemainingRequirement()
                        : annualHouseholdRmdResult;

        if (membership != null) {
            var livingAnnual = annualHouseholdRmdResult;
            annualHouseholdRmdResult = membership.addDeathYearRequirement(livingAnnual, projectedGovernmentRules);
            projectedPeriodRmdResult = projectedPeriodRmdResult == livingAnnual ? annualHouseholdRmdResult
                    : membership.addDeathYearRequirement(projectedPeriodRmdResult, projectedGovernmentRules);
        }

        BigDecimal rmdDistributedBeforeProjection =
                openingRmdCalculation != null
                        ? openingRmdCalculation.getDistributedBeforeProjection()
                        : BigDecimal.ZERO;

        var projectedRmdCash = projectedPeriodRmdResult.getTotalRmd().add(openingMandatoryAmount);
        BigDecimal requiredMinimumDistribution =
                annualHouseholdRmdResult
                        .getTotalRmd().add(openingMandatoryAmount)
                        .setScale(
                                2,
                                RoundingMode.HALF_UP);

        WithdrawalResult withdrawalResult =
                withdrawalCalculator
                        .calculateWithdrawal(
                                guaranteedIncome,
                                cashFlowExpenses,
                                projectedRmdCash);

        BigDecimal portfolioWithdrawal =
                withdrawalResult
                        .getTotalWithdrawal()
                        .setScale(
                                2,
                                RoundingMode.HALF_UP);


//        BigDecimal availableTraditionalBalance =
//                plan
//                        .getAccountPortfolio()
//                        .getEligibleTraditionalBalance(
//                                AccountOwnership.PRIMARY);

        ProjectedPortfolio portfolioAfterGrowth = rothSuccession != null
                ? investableAtOpening.withExactGrowth(accountAssetGrowth, retainedNonQualifiedAssetGrowth)
                : investableAtOpening.withGrowth(accountAssetGrowth, retainedNonQualifiedAssetGrowth);

        ProjectedWithdrawalAllocation rmdAllocation =
                withdrawalAllocator.allocateHouseholdRmds(
                        portfolioAfterGrowth,
                        projectedPeriodRmdResult, membership);

        ProjectedPortfolio portfolioAfterRmd =
                rmdAllocation.getPortfolio();

        WithdrawalBreakdown rmdWithdrawalBreakdown =
                openingPayment == null ? rmdAllocation.getWithdrawalBreakdown()
                        : openingPayment.allocation().getWithdrawalBreakdown().plus(rmdAllocation.getWithdrawalBreakdown());

        /*
         * The RMD may satisfy some or all of the
         * household's cash-flow need.
         *
         * Withdraw only the remaining amount that
         * still must come from the portfolio.
         */
        ProjectedWithdrawalAllocation withdrawalAllocation =
                withdrawalAllocator.allocateAdditionalWithdrawal(
                        portfolioAfterRmd,
                        withdrawalResult
                                .getAdditionalWithdrawalRequired(),
                        withdrawalStrategy);

        ProjectedPortfolio portfolioAfterAdditionalWithdrawal =
                withdrawalAllocation.getPortfolio();

        WithdrawalBreakdown withdrawalBreakdown =
                withdrawalAllocation.getWithdrawalBreakdown();
        java.util.function.UnaryOperator<IncomeSourceAttribution> attributeWithdrawal = source -> {
            var attributed = rothSuccession == null ? source : rothSuccession.attribute(source, calendarYear);
            return attributed == source && survivorIraPeriod
                    ? spousalIra.attributeDiscretionarySource(calendarYear, source, membership) : attributed;
        };
        if (survivorIraPeriod || rothSuccession != null) {
            withdrawalBreakdown = withdrawalBreakdown.withIncomeSources(
                    withdrawalBreakdown.getIncomeSources().stream().map(attributeWithdrawal).toList());
        }

        WithdrawalBreakdown totalWithdrawalBreakdown =
                rmdWithdrawalBreakdown.plus(
                        withdrawalBreakdown);

        BigDecimal spendingWithdrawal =
                withdrawalResult.getAdditionalWithdrawalRequired();

        BigDecimal cashBeforeTaxFunding = guaranteedIncome.add(projectedRmdCash).add(spendingWithdrawal);
        BigDecimal availableHouseholdCashForTaxes =
                guaranteedIncome
                        .add(projectedRmdCash)
                        .subtract(cashFlowExpenses)
                        .max(BigDecimal.ZERO);

        RothConversionRequest rothConversionRequest =
                plan.getRothConversionRequest();

        boolean householdSubjectToRmd =
                annualHouseholdRmdResult.getTotalRmd().add(openingMandatoryAmount).signum() > 0;

        TaxHouseholdContext taxContext = TaxHouseholdContext.capture(
                household, projectionDate, assumptions.getDeathScenarioAssumptions(), pensionResult);
        if (lifetimeRun) {
            taxContext = taxContext.withActiveOwners(eligibleOwners);
        }
        List<IncomeSourceAttribution> preConversionSources = new java.util.ArrayList<>();
        if (openingRmdCalculation != null) {
            preConversionSources.addAll(openingRmdCalculation.getIncomeSources());
        }
        pensionResult.ifPresent(result -> preConversionSources.addAll(result.sources()));
        preConversionSources.addAll(conditionalSources);

        FilingStatus projectionFilingStatus = getProjectionFilingStatus(assumptions, projectionDate, deathView);
        var annualInputs = new AnnualStateTaxPolicy.Inputs(
                household, projectionDate, assumptions, projectionFilingStatus, projectedGovernmentRules,
                portfolioAfterAdditionalWithdrawal, totalWithdrawalBreakdown, withdrawalStrategy, BigDecimal.ZERO,
                rmdDistributedBeforeProjection, socialSecurityResult, availableHouseholdCashForTaxes,
                authoritativePensionIncome, preConversionSources, taxContext,
                survivorIraPeriod || rothSuccession != null ? attributeWithdrawal : null, cashBeforeTaxFunding);

        BigDecimal rothConversion = BigDecimal.ZERO;
        BigDecimal arkansasTarget = null;

        boolean versionedRoth = RothConversionRequest.usesVersionedExecution(rothConversionRequest);
        boolean attributableCutoff = versionedRoth && spousalIra != null
                && (plan.getIndependentTaxPolicy() != null || stateLocalTaxesDisabled());
        boolean employerCutoff = attributableCutoff && hasOriginal401k(plan);
        boolean contractCutoff = attributableCutoff && hasOriginal403b(plan);
        var ownerIraRmdEvents = attributableCutoff
                ? annualHouseholdRmdResult.ownerResults().entrySet().stream()
                        .filter(entry -> entry.getValue().getIraRmd().signum() > 0
                                || employerCutoff && entry.getValue().getTraditional401kRmdTotal().signum() > 0
                                || contractCutoff && entry.getValue().getTraditional403bRmdTotal().signum() > 0
                                || entry.getValue().getGovernmental457bRmdTotal().signum() > 0)
                        .map(java.util.Map.Entry::getKey).collect(java.util.stream.Collectors.toUnmodifiableSet())
                : java.util.Set.<AccountOwnership>of();
        boolean useSurvivorEvents = attributableCutoff && spousalIra.inSurvivorPeriod(calendarYear);
        boolean currentStrategyEvent = useSurvivorEvents
                ? ownerIraRmdEvents.contains(spousalIra.survivorOwner()) : householdSubjectToRmd;
        boolean priorStrategyEvent = useSurvivorEvents
                ? priorOwnerIraRmdEvents.contains(spousalIra.survivorOwner()) : householdRmdHasOccurred;
        var conversionOwners = versionedRoth ? eligibleOwners.stream()
                .filter(owner -> deathView.isAlive(owner, calendarYear)).collect(java.util.stream.Collectors.toUnmodifiableSet())
                : eligibleOwners;
        var successorSources = versionedRoth && rothConversionRequest.getSourcePolicy() != null && membership != null
                ? membership.survivorConversionSources() : SurvivorIraConversionSources.NONE;
        if (rothConversionRequest != null && (versionedRoth
                ? scheduledRothConversionPolicy.shouldExecuteVersioned(rothConversionRequest, calendarYear,
                        currentStrategyEvent, priorStrategyEvent)
                : scheduledRothConversionPolicy
                        .shouldExecuteConvert(
                                rothConversionRequest,
                                calendarYear,
                                householdSubjectToRmd || (lifetimeRun && householdRmdHasOccurred)))) {

            RothConversionStrategy strategy =
                    rothConversionRequest.getStrategy();

            if (strategy ==
                    RothConversionStrategy.FIXED_AMOUNT) {

                rothConversion =
                        rothConversionRequest
                                .getAnnualAmount();

            } else {

                BigDecimal targetTaxableIncome;

                if (strategy ==
                        RothConversionStrategy
                                .CUSTOM_TAXABLE_INCOME_TARGET) {

                    targetTaxableIncome =
                            rothConversionRequest
                                    .getCustomTargetTaxableIncome();

                } else {

                    FederalTaxRules federalTaxRules =
                            projectedGovernmentRules
                                    .getFederalTaxRules(
                                            projectionFilingStatus);

                    FederalTaxRules publishedFederalTaxRules =
                            governmentRules
                                    .getFederalTaxRules(
                                            projectionFilingStatus);

                    FederalTaxBracket targetBracket =
                            this.rothConversionTargetBracketResolver
                                    .resolve(
                                            strategy,
                                            publishedFederalTaxRules,
                                            federalTaxRules);

                    targetTaxableIncome =
                            targetBracket.getUpperBound();
                }

                /*
                 * Calculate the Roth conversion required
                 * to reach the selected taxable-income target after
                 * accounting for the tax-funding withdrawal.
                 */
                if (arkansasValidation != null) {
                    arkansasTarget = targetTaxableIncome;
                } else if (attributableCutoff && pricing.settlement() instanceof AnnualStateTaxPolicy.Detailed detailed) {
                    // Price zero and each transfer with the final settlement's successor attribution.
                    rothConversion = pricing.bracketFill().calculateFundedConversion(
                            targetTaxableIncome, portfolioAfterAdditionalWithdrawal, conversionOwners, calendarYear,
                            successorSources, trial -> detailed.settle(annualInputs.afterConversion(trial))
                                    .ordinary().getFederalTaxCalculation().getTaxableIncome());
                } else if (pricing.settlement() instanceof AnnualStateTaxPolicy.Estimated estimator) {
                    rothConversion = pricing.bracketFill().calculateFundedConversion(
                            targetTaxableIncome, portfolioAfterAdditionalWithdrawal, conversionOwners, calendarYear,
                            successorSources, trial -> estimator.settle(annualInputs.afterConversion(trial))
                                    .estimated().federal().getTaxableIncome());
                } else {
                    rothConversion = pricing.bracketFill()
                                .calculateConversion(
                                        household,
                                        projectionDate,
                                        portfolioAfterAdditionalWithdrawal,
                                        totalWithdrawalBreakdown,
                                        withdrawalStrategy,
                                        projectionFilingStatus,
                                        projectedGovernmentRules,
                                        targetTaxableIncome,
                                        BigDecimal.ZERO,
                                        assumptions
                                                .getSocialSecurityColaRate(),
                                        assumptions
                                                .getDeathScenarioAssumptions(),
                                        rmdDistributedBeforeProjection,
                                        socialSecurityResult,
                                        availableHouseholdCashForTaxes,
                                        authoritativePensionIncome, preConversionSources, taxContext, conversionOwners,
                                        assumptions.getStateTaxAssumptions(),
                                        stateLocalTaxesDisabled() || survivorIraPeriod || rothSuccession != null,
                                        successorSources, cashBeforeTaxFunding);
                }
            }
        }

        /*
         * Strategies determine a household target. Limit it to the amount
         * that can actually move from an eligible source into a same-owner
         * Roth destination before it enters household tax calculations.
         */
        BigDecimal requestedRothConversion = rothConversion;
        ProjectedRothConversionResult rothConversionResult;
        TaxFundingResult taxFundingResult = null;
        BasicEstimatedTaxFundingCover.Candidate basicFunding = null;
        ArkansasProjectionValidation.Execution arkansas = null;
        if (arkansasValidation != null) {
            var opening = yearOffset == 0 ? projectionStartDate : LocalDate.of(calendarYear, 1, 1);
            var sources = new java.util.ArrayList<IncomeSourceAttribution>(conditionalSources);
            if (openingRmdCalculation != null) sources.addAll(openingRmdCalculation.getIncomeSources());
            var premium = authoritativeMedicarePremium == null ? BigDecimal.ZERO
                    : authoritativeMedicarePremium.totalAnnualMedicarePremium();
            var control = arkansasRunControl.get();
            boolean captureLowIncome = control != null && control.lowIncomeDiagnostic().isPresent();
            try (var recipientTrace = ArkansasRecipientDiagnostic.isEnabled()
                    ? ArkansasRecipientDiagnostic.annual(
                            deathView.firstDeathYear(), calendarYear, financialMode,
                            assumptions.getStateTaxAssumptions().arkansasLowIncomePolicy(),
                            authoritativeMedicarePremium == null
                                    ? ArkansasRecipientDiagnostic.Pass.INITIAL : ArkansasRecipientDiagnostic.Pass.MEDICARE_AWARE,
                            arkansasTarget == null
                                    ? ArkansasRecipientDiagnostic.RothPath.FIXED_OR_NONE : ArkansasRecipientDiagnostic.RothPath.TARGETED)
                    : null) {
                arkansas = arkansasValidation.execute(plan, pricing.funding(), taxContext, opening, deathView, projectionFilingStatus,
                        projectedGovernmentRules, socialSecurityResult, totalWithdrawalBreakdown,
                        rmdDistributedBeforeProjection, sources, new com.daviddunn.retirementplanner.domain.tax.ArkansasAnnualFunding.Cash(
                                guaranteedIncome, projectedPeriodRmdResult.getTotalRmd(), spendingWithdrawal, annualExpenses, premium),
                        portfolioAfterAdditionalWithdrawal, withdrawalStrategy, rothConversion, arkansasTarget,
                        control == null ? com.daviddunn.retirementplanner.domain.analysis.AnalysisCancellationToken.none()
                                : control.cancellation(), captureLowIncome);
            } catch (ArkansasProjectionUnavailableException failure) {
                if (captureLowIncome) {
                    reportArkansasLowIncome(control, failure, projectionFilingStatus, deathView, financialMode,
                            arkansasTarget != null, authoritativeMedicarePremium != null, conditionalSources);
                }
                throw failure;
            }
            requestedRothConversion = arkansas.conversion().requested();
            rothConversionResult = arkansas.conversion().conversion();
            rothConversion = rothConversionResult.getTotalConversion();
        } else {
            rothConversion = rothConversion.min(
                    projectedPortfolioRothConverter
                            .getMaximumConvertibleAmount(
                                    portfolioAfterAdditionalWithdrawal, conversionOwners, calendarYear, successorSources));

            rothConversionResult =
                    projectedPortfolioRothConverter.convertHousehold(
                            portfolioAfterAdditionalWithdrawal,
                            rothConversion, conversionOwners, calendarYear, successorSources);

            rothConversion = rothConversionResult.getTotalConversion();

            var settlement = pricing.settlement().settle(annualInputs.afterConversion(rothConversionResult));
            taxFundingResult = settlement.ordinary();
            basicFunding = settlement.estimated();
        }

        BigDecimal taxFundingWithdrawal = basicFunding != null ? basicFunding.debit()
                : arkansas == null ? taxFundingResult.getAdditionalWithdrawal()
                : arkansas.funding().spendable();
        BigDecimal totalPortfolioWithdrawal = (arkansas == null ? portfolioWithdrawal
                : totalWithdrawalBreakdown.getTotalWithdrawal()).add(taxFundingWithdrawal);
        FederalTaxCalculation federalTaxCalculation = basicFunding != null ? basicFunding.federal()
                : arkansas == null ? taxFundingResult.getFederalTaxCalculation()
                : arkansas.funding().annualTaxFacts().federal();
        ProductionStateTaxResult stateTaxCalculation = arkansas == null && basicFunding == null
                ? taxFundingResult.getStateTaxCalculation() : null;

        int coveredIndividuals =
                calculateCoveredMedicareParticipants(
                        household,
                        projectionDate,
                        deathView);


        // Price on the funded federal result, including the actual conversion and tax draw.
        // Even a stable premium must carry this pass's income and bracket into annual evidence.
        MedicarePremiumCalculation medicarePremiumCalculation = medicarePremiumCalculator.calculate(
                federalTaxCalculation, projectionFilingStatus, projectedGovernmentRules, coveredIndividuals);

        BigDecimal fundedPremium = authoritativeMedicarePremium == null ? BigDecimal.ZERO
                : authoritativeMedicarePremium.totalAnnualMedicarePremium();
        if (medicareSettlement.retry(calendarYear, fundedPremium, medicarePremiumCalculation.totalAnnualMedicarePremium(),
                projectedGovernmentRules.getIrmaaRules(), projectionFilingStatus, survivorIraPeriod)) {
            checkProtectedProjectionCancellation(spousalIra, versionedRoth || rothSuccession != null);
            return calculateProjectionYear(
                    plan,
                    yearOffset,
                    calendarYear,
                    projectedPortfolio,
                    priorYearEndSnapshot,
                    withdrawalStrategy,
                    socialSecurityResult,
                    deathView,
                    lifetimeRun,
                    householdRmdHasOccurred,
                    priorOwnerIraRmdEvents,
                    annualInvestmentReturn,
                    generalExpenseMultiplier,
                    expensePath,
                    conditionalBenefits,
                    pricing,
                    spousalIra,
                    membership,
                    openingPayment,
                    rothSuccession,
                    medicarePremiumCalculation,
                    medicareSettlement);
        }

        HouseholdCashSettlement cashSettlement;
        ProjectedPortfolio endingPortfolio;
        if (basicFunding != null) {
            cashSettlement = HouseholdCashSettlement.settleMinimumSufficient(guaranteedIncome, projectedRmdCash,
                    spendingWithdrawal, taxFundingWithdrawal, annualExpenses, medicarePremiumCalculation.totalAnnualMedicarePremium(),
                    basicFunding.liability());
            endingPortfolio = basicFunding.allocation().getPortfolio()
                    .withAdditionalRetainedNonQualifiedAssets(cashSettlement.retainedHouseholdSurplus());
        } else if (arkansas != null) {
            var settlement = com.daviddunn.retirementplanner.domain.tax.ArkansasAnnualFunding.settle(arkansas.funding());
            cashSettlement = settlement.cash();
            endingPortfolio = settlement.portfolio();
        } else {
            cashSettlement =
                    HouseholdCashSettlement.calculate(
                            guaranteedIncome,
                            projectedRmdCash,
                            spendingWithdrawal,
                            taxFundingWithdrawal,
                            annualExpenses,
                            medicarePremiumCalculation
                                    .totalAnnualMedicarePremium(),
                            taxFundingResult.getTotalIncomeTax());

            ProjectedPortfolio portfolioAfterTaxWithdrawal;
            if (pricing.funding().usesBoundedNiit() || rothSuccession != null || survivorIraPeriod && spousalIra.ordinaryEnabled) {
                var actual = withdrawalAllocator.allocateTaxFundingWithdrawal(
                        rothConversionResult.getPortfolio(), taxFundingWithdrawal, withdrawalStrategy);
                var expected = taxFundingResult.getIncomeSources().stream()
                        .filter(source -> source.purpose() == TAX_FUNDING).toList();
                var executed = actual.getWithdrawalBreakdown().getIncomeSources();
                reconcileTaxFundingDebits(calendarYear, expected, executed);
                if (pricing.funding().usesBoundedNiit()) {
                    for (int i = 0; i < expected.size(); i++) {
                        var priced = expected.get(i);
                        var debit = attributeWithdrawal.apply(executed.get(i));
                        if (!priced.owner().equals(debit.owner()) || priced.purpose() != debit.purpose()
                                || !priced.taxableSuccession().equals(debit.taxableSuccession())
                                || !priced.modeledTaxableAmount().equals(debit.modeledTaxableAmount())) {
                            throw new IllegalStateException("Bounded NIIT funding evidence differs from executed debits.");
                        }
                    }
                }
                portfolioAfterTaxWithdrawal = actual.getPortfolio();
            } else {
                portfolioAfterTaxWithdrawal = withdrawalAllocator.applyAdditionalWithdrawal(
                        rothConversionResult.getPortfolio(), taxFundingWithdrawal, withdrawalStrategy);
            }

            endingPortfolio =
                    portfolioAfterTaxWithdrawal
                            .withAdditionalRetainedNonQualifiedAssets(
                                    cashSettlement.retainedHouseholdSurplus());
        }

        List<ProjectedAccountSnapshot> endingAccountSnapshots =
                endingPortfolio
                        .getAccountBalances()
                        .stream()
                        .map(projected ->
                                new ProjectedAccountSnapshot(
                                        projected.getAccount(),
                                        projected.getBalance(), endingPortfolio.taxableSuccession(projected.getAccount())))
                        .toList();
        /*
         * Aggregate ending-assets value reported by
         * ProjectionYear.
         *
         * The account-level endingPortfolio is carried
         * forward independently into the next year.
         */
        BigDecimal endingAssets =
                beginningAssets
                        .add(investmentGrowth)
                        .subtract(totalPortfolioWithdrawal)
                        .add(
                                cashSettlement.retainedHouseholdSurplus())
                        .setScale(
                                2,
                                RoundingMode.HALF_UP);
        if (arkansas != null || basicFunding != null) endingAssets = endingPortfolio.getTotalBalance();
        Person primaryPerson =
                household.getPrimaryPerson();

        LocalDate projectionYearEnd =
                LocalDate.of(
                        calendarYear,
                        12,
                        31);

        int primaryPersonAge =
                primaryPerson.getAge(projectionYearEnd);

//        AfterTaxEstateCalculator afterTaxEstateCalculator =
//                new AfterTaxEstateCalculator();

        BigDecimal heirTaxRate =
                plan.getPlanningAssumptions()
                        .getTaxAssumptions()
                        .getEstimatedHeirTaxRateOnTaxDeferredAssets();

        BigDecimal estimatedHeirTax =
                afterTaxEstateCalculator.calculateEstimatedTax(
                        endingAccountSnapshots,
                        heirTaxRate);

        BigDecimal afterTaxEstateValue =
                afterTaxEstateCalculator.calculateAfterTaxEstateValue(
                        endingAssets,
                        estimatedHeirTax);

        List<IncomeSourceAttribution> annualSources = basicFunding != null ? basicFunding.income().getIncomeSources()
                : arkansas == null ? taxFundingResult.getIncomeSources() : arkansas.funding().incomeSources();
        if (basicFunding != null && federalTaxCalculation.niit().isPresent()) {
            annualSources = new java.util.ArrayList<>(annualSources);
            annualSources.add(IncomeSourceAttribution.niit(federalTaxCalculation.niit().orElseThrow(), calendarYear));
        }
        if (pricing.funding().usesBoundedNiit()) {
            boolean brokerage = investableAtOpening.getAccountBalances().stream().anyMatch(position ->
                    position.getAccount().getType() == AccountType.BROKERAGE && position.getBalance().signum() > 0);
            boolean cashGrowth = investableAtOpening.getAccountBalances().stream().anyMatch(position ->
                    position.getAccount().getType().getTaxTreatment() == TaxTreatment.CASH
                            && position.getBalance().compareTo(portfolioAfterGrowth.getBalance(position.getAccount())) != 0);
            federalTaxCalculation = federalTaxCalculation.withBoundedNiitExclusions(new BoundedNiitAuthority.Exclusions(
                    brokerage, cashGrowth, retainedNonQualifiedAssetGrowth.signum() != 0));
            var scopedReceipt = IncomeSourceAttribution.niit(federalTaxCalculation.niit().orElseThrow(), calendarYear);
            annualSources = annualSources.stream().map(source -> source.niit().isPresent() ? scopedReceipt : source).toList();
        }

        ProjectionYear projectionYear =
                new ProjectionYear(
                        yearOffset,
                        calendarYear,
                        beginningAssets,
                        investmentGrowth,
                        guaranteedIncome,
                        socialSecurityResult,
                        annualExpenses,
                        withdrawalResult.getCashFlowNeed(),
                        totalPortfolioWithdrawal,
                        requiredMinimumDistribution,
                        rmdDistributedBeforeProjection,
                        projectedRmdCash,
                        withdrawalResult.getExcessRmd(),
                        beginningRetainedNonQualifiedAssets,
                        retainedNonQualifiedAssetGrowth,
                        endingPortfolio.getRetainedNonQualifiedAssets(),
                        cashSettlement,
                        endingAssets,
                        endingAccountSnapshots,
                        federalTaxCalculation,
                        stateTaxCalculation,
                        medicarePremiumCalculation,
                        taxFundingWithdrawal,
                        requestedRothConversion,
                        rothConversion,
                        rothConversionResult.getConversion(
                                AccountOwnership.PRIMARY),
                        household.hasSpouse() ? rothConversionResult.getConversion(AccountOwnership.SPOUSE) : null,
                        estimatedHeirTax,
                        afterTaxEstateValue,
                        primaryPersonAge, annualSources,
                        arkansas == null ? null : arkansas.disclosure(),
                        membership == null ? List.of() : membership.openingRollovers(),
                        projectedPeriodRmdResult.beneficiaryIraRmd(), openingPayment == null
                                ? projectedPeriodRmdResult.employerBeneficiaryRmds() : openingPayment.obligations(),
                        stateLocalTaxesDisabled() && basicFunding == null ? assumptions.getStateTaxAssumptions().jurisdiction() : null,
                        basicFunding == null ? null : basicFunding.state());

        return new ProjectionYearCalculation(
                projectionYear,
                endingPortfolio, householdSubjectToRmd, ownerIraRmdEvents);
    }

    private static com.daviddunn.retirementplanner.domain.rules.FilingStatus getFilingStatus(PlanningAssumptions assumptions) {
        return assumptions
                .getTaxAssumptions()
                .getFilingStatus();
    }

    private HouseholdRmdResult calculateRequiredMinimumDistribution(
            RetirementPlan plan,
            int calendarYear,
            RmdBalanceSnapshot priorYearEndSnapshot, Set<AccountOwnership> eligibleOwners,
            SpousalIraRmdMembership membership) {

        /*
         * The first projection year does not have
         * a modeled prior December 31 balance.
         */
        if (priorYearEndSnapshot == null) {
            return new HouseholdRmdResult(plan.getHousehold().peopleByOwner().keySet().stream()
                    .collect(java.util.stream.Collectors.toMap(owner -> owner, owner -> com.daviddunn.retirementplanner.domain.rmd.OwnerRmdResult.zero())));
        }

        return householdRmdCalculator.calculate(
                plan,
                priorYearEndSnapshot,
                calendarYear,
                governmentRules, eligibleOwners, membership);
    }

    private BigDecimal calculateInvestmentGrowth(
            BigDecimal beginningAssets,
            BigDecimal annualInvestmentReturn,
            int yearOffset,
            LocalDate projectionStartDate) {

        BigDecimal investmentGrowth =
                beginningAssets.multiply(
                        annualInvestmentReturn);

        /*
         * Prorate investment growth for the
         * partial first calendar year.
         */
        if (yearOffset == 0) {

            int activeMonths =
                    13 -
                            projectionStartDate
                                    .getMonthValue();

            investmentGrowth =
                    investmentGrowth
                            .multiply(
                                    BigDecimal.valueOf(
                                            activeMonths))
                            .divide(
                                    BigDecimal.valueOf(12),
                                    2,
                                    RoundingMode.HALF_UP);
        }

        return investmentGrowth.setScale(
                2,
                RoundingMode.HALF_UP);
    }

    private BigDecimal calculateRetainedNonQualifiedAssetGrowth(
            BigDecimal totalInvestmentGrowth,
            BigDecimal beginningRetainedNonQualifiedAssets,
            BigDecimal beginningInvestableAssets) {

        if (beginningRetainedNonQualifiedAssets.signum() == 0
                || beginningInvestableAssets.signum() == 0) {
            return BigDecimal.ZERO;
        }

        return totalInvestmentGrowth
                .multiply(beginningRetainedNonQualifiedAssets)
                .divide(
                        beginningInvestableAssets,
                        12,
                        RoundingMode.HALF_UP)
                .setScale(
                        2,
                        RoundingMode.HALF_UP);
    }

    private BigDecimal calculateTotalIncome(
            Household household,
            LocalDate projectionDate,
            PlanningAssumptions assumptions,
            HouseholdSocialSecurityResult socialSecurityResult,
            EffectiveHouseholdDeathView deathView, Optional<BigDecimal> authoritativePensionIncome) {

        BigDecimal total =
                BigDecimal.ZERO;

        for (Person person : household.members()) {
            total = total.add(calculateIncome(person, projectionDate, deathView, authoritativePensionIncome.isPresent()));
        }
        total = total.add(
                socialSecurityResult.householdBenefit());

        total = total.add(authoritativePensionIncome.orElseGet(() ->
                calculateSurvivorPensionIncome(
                        household,
                        projectionDate,
                        deathView)));

        return total;
    }

    private BigDecimal calculateSurvivorPensionIncome(
            Household household,
            LocalDate projectionDate,
            EffectiveHouseholdDeathView deathView) {

        if (!household.hasSpouse()) return BigDecimal.ZERO;
        int year = projectionDate.getYear();
        boolean primaryAlive = deathView.isAlive(AccountOwnership.PRIMARY, year);
        boolean spouseAlive = deathView.isAlive(AccountOwnership.SPOUSE, year);
        if (primaryAlive == spouseAlive) {
            return BigDecimal.ZERO;
        }
        Person deceasedPerson = primaryAlive
                ? household.getSpouse() : household.getPrimaryPerson();
        BigDecimal total =
                BigDecimal.ZERO;

        /*
         * Find all pensions belonging to the deceased
         * person that provide survivor benefits.
         */
        for (IncomeSource income :
                deceasedPerson.getIncomeSources()) {

            if (income instanceof Pension pension) {

                total = total.add(
                        pension.getAnnualSurvivorIncome(
                                projectionDate));
            }
        }

        return total;
    }

    private BigDecimal calculateIncome(
            Person person,
            LocalDate projectionDate,
            EffectiveHouseholdDeathView deathView, boolean pensionAlreadyCalculated) {

        BigDecimal total =
                BigDecimal.ZERO;

        for (IncomeSource income :
                person.getIncomeSources()) {

            if (income instanceof SocialSecurityIncome || (pensionAlreadyCalculated && income instanceof Pension)) {
                continue;
            }

            if (!deathView.isAlive(
                    income.getOwnership(),
                    projectionDate.getYear())) {

                continue;
            }

            total = total.add(
                    income.getAnnualIncome(
                            person,
                            projectionDate));
        }

        return total;
    }
    private BigDecimal calculateProjectedExpenses(
            Household household,
            PlanningAssumptions assumptions,
            int yearOffset,
            LocalDate projectionDate,
            EffectiveHouseholdDeathView deathView,
            BigDecimal generalExpenseMultiplier,
            ProjectionExpensePath expensePath) {

        BigDecimal totalExpenses =
                BigDecimal.ZERO;

        var expenses = household.getExpenses();
        for (int expenseIndex = 0; expenseIndex < expenses.size(); expenseIndex++) {
            Expense expense = expenses.get(expenseIndex);

            if (expense.isContractualInsurancePremium()) {
                totalExpenses = totalExpenses.add(com.daviddunn.retirementplanner.domain.financial.ContractualPremiums.annual(
                        expense, assumptions.getProjectionStartDate(), projectionDate.getYear(), deathView));
                continue;
            }

            if (!expense.isActiveDuringYear(
                    projectionDate.getYear(),
                    assumptions.getProjectionStartDate())) {

                continue;
            }

            if (expense.getExpenseType() == ExpenseType.RECURRING
                    && deathView.isHouseholdDeceased(projectionDate.getYear())) {
                continue;
            }

            BigDecimal projectedExpense =
                    calculateProjectedExpense(
                            expense,
                            assumptions,
                            yearOffset,
                            generalExpenseMultiplier);

            if (expensePath != null) {
                var occurrence = expensePath.bindingForExpense(expenseIndex);
                if (occurrence.isPresent()) {
                    BigDecimal multiplier = expensePath.multiplier(occurrence.orElseThrow(), projectionDate.getYear());
                    if (projectedExpense.signum() != 0) {
                        projectedExpense = projectedExpense.multiply(multiplier);
                    }
                }
            }

            /*
             * Only the first projection year may
             * represent a partial calendar year.
             *
             * For Version 1, all active recurring
             * expenses are prorated equally.
             */
            if (yearOffset == 0
                    && expense.getExpenseType()
                    == ExpenseType.RECURRING) {

                int activeMonths =
                        13 -
                                projectionDate
                                        .getMonthValue();

                projectedExpense =
                        projectedExpense
                                .multiply(
                                        BigDecimal.valueOf(
                                                activeMonths))
                                .divide(
                                        BigDecimal.valueOf(12),
                                        2,
                                        RoundingMode.HALF_UP);
            }

            /*
             * Apply the post-death expense adjustment
             * only to recurring expenses.
             *
             * One-time expenses are intentionally
             * excluded from this adjustment.
             */
            if (expense.getExpenseType()
                    == ExpenseType.RECURRING
                    && deathView.hasAnyDeathOccurred(
                            projectionDate.getYear())) {

                projectedExpense =
                        projectedExpense.multiply(
                                assumptions
                                        .getDeathScenarioAssumptions()
                                        .getPostDeathExpenseFactor());
            }

            totalExpenses =
                    totalExpenses.add(
                            projectedExpense);
        }

        return totalExpenses.setScale(
                2,
                RoundingMode.HALF_UP);
    }



    private BigDecimal getExpenseGrowthRate(
            Expense expense,
            PlanningAssumptions assumptions) {

        return expense.isHealthcareExpense()
                ? assumptions.getHealthcareInflationRate()
                : assumptions.getGeneralInflationRate();
    }

    private BigDecimal calculateProjectedExpense(
            Expense expense,
            PlanningAssumptions assumptions,
            int yearOffset,
            BigDecimal generalExpenseMultiplier) {

        if (expense.getGrowthCategory() == com.daviddunn.retirementplanner.domain.financial.GrowthCategory.NONE) {
            return expense.getAnnualAmount();
        }
        if (generalExpenseMultiplier != null && !expense.isHealthcareExpense()) {
            return expense.getAnnualAmount().multiply(generalExpenseMultiplier);
        }

        BigDecimal growthRate =
                getExpenseGrowthRate(
                        expense,
                        assumptions);

        return compoundGrowthService.project(
                expense.getAnnualAmount(),
                growthRate,
                yearOffset);
    }

    private WithdrawalResult calculatePortfolioWithdrawal(
            BigDecimal guaranteedIncome,
            BigDecimal annualExpenses,
            BigDecimal requiredMinimumDistribution) {

        return withdrawalCalculator
                .calculateWithdrawal(
                        guaranteedIncome,
                        annualExpenses,
                        requiredMinimumDistribution);
    }



    private BigDecimal calculateEndingAssets(
            BigDecimal beginningAssets,
            BigDecimal investmentGrowth,
            WithdrawalDisposition withdrawalDisposition) {

        /*
         * Only money actually spent leaves
         * household investable wealth.
         *
         * An excess RMD may leave a tax-deferred
         * account, but when reinvested in a taxable
         * account it remains part of household
         * investable assets.
         */
        return beginningAssets
                .add(investmentGrowth)
                .subtract(
                        withdrawalDisposition
                                .getSpent())
                .setScale(
                        2,
                        RoundingMode.HALF_UP);
    }
    private int calculateCoveredMedicareParticipants(
            Household household,
            LocalDate projectionDate,
            EffectiveHouseholdDeathView deathView) {

        int participants = 0;
        for (var entry : household.peopleByOwner().entrySet()) {
            Person person = entry.getValue();
            if (person.getBirthDate() != null && deathView.isAlive(entry.getKey(), projectionDate.getYear())
                    && person.getAge(projectionDate) >= 65) {
                participants++;
            }
        }
        return participants;
    }


    private static FilingStatus getProjectionFilingStatus(
            PlanningAssumptions assumptions,
            LocalDate projectionDate,
            EffectiveHouseholdDeathView deathView) {

        int year = projectionDate.getYear();
        // The surviving-filer transition is a couple rule, not a change to a single person's configured status.
        if (deathView.state(AccountOwnership.SPOUSE, year) == EffectiveHouseholdDeathView.PersonState.ABSENT) {
            return getFilingStatus(assumptions);
        }
        if (!deathView.hasAnyDeathOccurred(year)
                || deathView.firstDeathYear().orElseThrow().getValue() == year) {
            return getFilingStatus(assumptions);
        }
        return FilingStatus.SINGLE;
    }

    private static void reportArkansasLowIncome(ArkansasRunControl control, ArkansasProjectionUnavailableException failure,
            FilingStatus filing, EffectiveHouseholdDeathView deaths,
            FinancialCalculationMode mode, boolean targetRequested,
            boolean medicareAware, List<IncomeSourceAttribution> sources) {
        var evidence = failure.issue().lowIncomeEvidence().orElse(null);
        if (evidence == null || evidence.exactFundingProbe().isEmpty() || control.cancellation().isCancellationRequested()) {
            return;
        }
        int year = failure.year();
        var firstDeath = deaths.firstDeathYear();
        var deathYear = ArkansasLowIncomeDiagnostic.DeathYear.NO_MODELED_DEATH;
        if (firstDeath.isPresent()) {
            int first = firstDeath.orElseThrow().getValue();
            deathYear = year < first ? ArkansasLowIncomeDiagnostic.DeathYear.BEFORE_FIRST_DEATH
                    : year == first ? ArkansasLowIncomeDiagnostic.DeathYear.FIRST_DEATH_YEAR
                    : ArkansasLowIncomeDiagnostic.DeathYear.LATER_SURVIVOR_YEAR;
        }
        var path = failure.reason() == ArkansasProjectionUnavailableException.Reason.TARGET_PROOF
                ? ArkansasLowIncomeDiagnostic.RothPath.TARGET
                : targetRequested ? ArkansasLowIncomeDiagnostic.RothPath.TARGET_FALLBACK_FIXED
                : ArkansasLowIncomeDiagnostic.RothPath.FIXED;
        boolean lifePaid = sources.stream().flatMap(source -> source.conditionalBenefit().stream())
                .anyMatch(receipt -> receipt.taxCharacter() == TaxCharacter.QUALIFIED_LIFE_INSURANCE_DEATH_PRINCIPAL_EXCLUDED);
        var summary = new ArkansasLowIncomeDiagnostic(year, filing, deathYear,
                mode == null ? FinancialCalculationMode.BASIC : mode, path,
                medicareAware ? ArkansasLowIncomeDiagnostic.Pass.MEDICARE_AWARE : ArkansasLowIncomeDiagnostic.Pass.INITIAL,
                lifePaid, evidence.section301Gross(), evidence.section501Net(), evidence.exactFundingProbe().orElseThrow(),
                failure.reason());
        try {
            control.lowIncomeDiagnostic().orElseThrow().accept(summary);
        } catch (RuntimeException unavailable) {
            System.getLogger(ProjectionEngine.class.getName()).log(System.Logger.Level.WARNING,
                    "Unable to record the optional Arkansas low-income diagnostic.");
        }
    }

}
