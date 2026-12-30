package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.model.TaxTreatment;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.Reason;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.roth.RothConversionRequest;
import com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy;
import com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode;
import com.daviddunn.retirementplanner.domain.tax.PensionNiitPolicy;
import com.daviddunn.retirementplanner.domain.tax.NiitUnsupportedInputException;
import com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode;

/** Integration gates for the original Traditional IRA federal revision. */
public final class FederalRetirementIntegration {
    public static final String POLICY = "FEDERAL-SPOUSAL-RETIREMENT-V1";
    public static final String PROFILE = "FL-BASIC-TRADITIONAL-IRA-DETERMINISTIC-V1";
    public static final String FUNDING = "FEDERAL-AUTHORIZED-SURVIVOR-FUNDING-V1";

    private FederalRetirementIntegration() { }

    public static void requireFloridaBasic(RetirementPlan plan, FederalRetirementDecision decision) {
        decision.requireSupported();
        var state = plan.getPlanningAssumptions().getStateTaxAssumptions();
        if (state.jurisdiction() != StateTaxJurisdiction.FL
                || state.calculationMethod() != StateTaxAssumptions.CalculationMethod.SIMPLIFIED_STATE_ESTIMATE) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.STATE_INTEGRATION_UNAVAILABLE,
                    "Federal Traditional IRA succession is supported, but the selected state tax integration is unavailable.");
        }
        requireBasicSuccessionSources(plan, decision);
    }

    static void requireFederalOnlySuccession(RetirementPlan plan, FederalRetirementDecision decision) {
        requireFederalOnlySuccession(plan, decision, false);
    }

    static void requireFederalOnlySuccession(RetirementPlan plan, FederalRetirementDecision decision,
            boolean successorAccess) {
        decision.requireSupported();
        var independent = plan.getIndependentTaxPolicy();
        if (PensionNiitPolicy.applies(independent)) {
            PensionNiitPolicy.requireSupported(independent, plan.getHousehold());
        }
        if (independent == null) {
            // A legacy modeled-NIIT request must use its selected frozen authority.
            if (FinancialCalculationPolicy.modelsNiit(plan)) throw unavailableProfile(decision);
        } else if (independent.options().stateMode() != StateIncomeTaxMode.OFF && !independent.estimatorRequested()
                || independent.options().niitMode() == NiitCalculationMode.ON
                        && (!supportsStrictIraSuccession(plan)
                            || !successorAccess && ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(plan))) {
            throw unavailableProfile(decision);
        }
        requireFederalSuccessionSources(plan, decision);
    }

    static boolean supportsStrictIraSuccession(RetirementPlan plan) {
        if (!strictIraSources(plan)
                || !supportedSchedule(plan) || plan.getConditionalBenefits().stream().anyMatch(b -> !b.excludesLifePrincipal())) {
            return false;
        }
        try {
            NonqualifiedAnnuityAdmission.requireSupported(plan, false, true);
            return true;
        } catch (NiitUnsupportedInputException outsideStrictScope) {
            return false;
        }
    }

    // The original Roth scope and conditional combinations retain their reviewed inventory.
    static boolean ordinaryIraSources(RetirementPlan plan) {
        return strictIraSources(plan) && plan.getAccountPortfolio().getAccounts().stream()
                .noneMatch(account -> account.getType().getTaxTreatment() == TaxTreatment.CASH
                        && account.getType() != AccountType.CHECKING);
    }

    private static boolean strictIraSources(RetirementPlan plan) {
        var accounts = plan.getAccountPortfolio().getAccounts();
        var assumptions = plan.getPlanningAssumptions();
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(),
                assumptions.getDeathScenarioAssumptions(), java.util.Optional.empty());
        int last = SpousalIraRmdPolicy.finalRequestYear(plan);
        return plan.getHousehold().hasSpouse()
                && accounts.stream().anyMatch(account -> account.getType() == AccountType.TRADITIONAL_IRA
                        && SpousalInheritanceAdmission.hasFinancialExposure(account)
                        && deaths.deathDate(account.getOwnership()).filter(date -> date.getYear() < last).isPresent())
                && accounts.stream().allMatch(account -> switch (account.getType()) {
                    case TRADITIONAL_IRA, ROTH_IRA, BROKERAGE -> true;
                    default -> account.getType().getTaxTreatment() == TaxTreatment.CASH;
                });
    }

    static boolean supportedSchedule(RetirementPlan plan) {
        var request = plan.getRothConversionRequest();
        return request == null || !request.isEnabled() || RothConversionRequest.usesVersionedExecution(request);
    }

    private static boolean supportsConditionalSources(RetirementPlan plan) {
        // Independent direct IRA succession binds the same owner access on execution and replay.
        var policy = plan.getIndependentTaxPolicy();
        if (policy != null && !policy.federalOnlyWithoutNiit() && !policy.estimatorWithoutNiit()
                && ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(plan)
                && DetailedRetirementProfile.select(plan).orElse(null) != DetailedRetirementProfile.DIRECT_IRA) return false;
        boolean modeled = plan.getIndependentTaxPolicy() == null ? FinancialCalculationPolicy.modelsNiit(plan)
                : plan.getIndependentTaxPolicy().options().niitMode() == NiitCalculationMode.ON;
        // The only modeled-NIIT interaction here is qualified principal on the strict IRA path.
        if (modeled && plan.getAccountPortfolio().getAccounts().stream().anyMatch(a -> a.getType() == AccountType.BROKERAGE)) {
            return false;
        }
        return plan.getConditionalBenefits().stream().allMatch(benefit -> benefit.excludesLifePrincipal()
                || !modeled && benefit.annuityTerms() == null && switch (benefit.trigger().type()) {
                    case DEATH, FIXED_DATE -> true;
                    default -> false;
                });
    }

    static void requireFrozenAdvancedIraSuccession(RetirementPlan plan, FederalRetirementDecision decision,
            boolean sepSimple, boolean employer) {
        boolean succession = decision.status() != FederalRetirementDecision.Status.NO_FEDERAL_SUCCESSION_REQUIRED;
        if (succession || !sepSimple && !employer) {
            decision.requireSupported();
            requireFederalSuccessionSources(plan, decision);
        } else if (!plan.getConditionalBenefits().isEmpty()) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.TAX_SOURCE_ATTRIBUTION_UNSUPPORTED,
                    "Frozen Advanced SEP/SIMPLE does not support conditional benefits.");
        }
        requireFrozenAdvancedIraAccounts(plan, decision, sepSimple, employer, succession);
    }

    static void requireFrozenAdvancedRothEmployer(RetirementPlan plan, FederalRetirementDecision decision) {
        if (decision.status() != FederalRetirementDecision.Status.NO_FEDERAL_SUCCESSION_REQUIRED) {
            decision.requireSupported();
        }
        NonqualifiedAnnuityAdmission.requireSupported(plan, false, true);
        if (!supportsTaxSources(plan)) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.TAX_SOURCE_ATTRIBUTION_UNSUPPORTED,
                    "Advanced designated Roth employer execution requires conversions and conditional benefits to be off.");
        }
        var accounts = plan.getAccountPortfolio().getAccounts();
        if (accounts.stream().map(account -> account.getType()).filter(type -> type.isRothEmployerPlan())
                .distinct().count() != 1) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.UNSUPPORTED_POLICY_OR_ACCOUNT,
                    "Advanced designated Roth employer execution requires one original designated Roth employer product family.");
        }
        for (var account : accounts) {
            if (account.getType().getTaxTreatment() == TaxTreatment.CASH) continue;
            switch (account.getType()) {
                case ROTH_401K, ROTH_403B, ROTH_GOVERNMENTAL_457B, ROTH_IRA -> {
                    if (account.getOpeningRmdAccountData() != null) {
                        throw new SpousalIraRmdUnavailable(decision.year(), Reason.UNRESOLVED_MANDATORY_DISTRIBUTION,
                                account.getType() + " has unresolved opening RMD evidence.");
                    }
                }
                default -> throw new SpousalIraRmdUnavailable(decision.year(), Reason.UNSUPPORTED_POLICY_OR_ACCOUNT,
                        "Advanced designated Roth employer execution does not support " + account.getType() + ".");
            }
        }
        if (plan.getPlanningAssumptions().getProjectionStartDate().getYear() < 2024) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.INVALID_OWNERSHIP_CHRONOLOGY,
                    "The designated Roth employer profile requires a projection start in 2024 or later.");
        }
    }

    static void requireFrozenAdvancedIraAccounts(RetirementPlan plan, FederalRetirementDecision decision,
            boolean sepSimple, boolean employer, boolean succession) {
        NonqualifiedAnnuityAdmission.requireSupported(plan, false, true);
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(),
                plan.getPlanningAssumptions().getDeathScenarioAssumptions(), java.util.Optional.empty());
        boolean originalIraSuccession = false;
        if (employer && plan.getAccountPortfolio().getAccounts().stream()
                .filter(account -> account.getType().isPretaxEmployerPlan()).map(account -> account.getType()).distinct().count() != 1) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.UNSUPPORTED_POLICY_OR_ACCOUNT,
                    "Frozen Advanced employer execution requires one original pretax employer product family.");
        }
        for (var account : plan.getAccountPortfolio().getAccounts()) {
            if (account.getType().getTaxTreatment() == TaxTreatment.CASH) continue;
            switch (account.getType()) {
                case SEP_IRA, SIMPLE_IRA, TRADITIONAL_IRA, ROLLOVER_IRA -> {
                    if (account.getType().isSepOrSimpleIra() && !sepSimple) {
                        throw new SpousalIraRmdUnavailable(decision.year(), Reason.UNSUPPORTED_POLICY_OR_ACCOUNT,
                                "The original frozen Advanced IRA policy does not admit " + account.getType() + ".");
                    }
                    originalIraSuccession |= SpousalInheritanceAdmission.hasFinancialExposure(account)
                            && deaths.deathDate(account.getOwnership())
                                    .filter(date -> date.getYear() == decision.year()).isPresent();
                }
                case TRADITIONAL_401K, TRADITIONAL_403B, TRADITIONAL_GOVERNMENTAL_457B -> {
                    if (!employer) throw new SpousalIraRmdUnavailable(decision.year(), Reason.UNSUPPORTED_POLICY_OR_ACCOUNT,
                            "The frozen Advanced IRA policy does not admit " + account.getType() + ".");
                    originalIraSuccession |= SpousalInheritanceAdmission.hasFinancialExposure(account)
                            && deaths.deathDate(account.getOwnership())
                                    .filter(date -> date.getYear() == decision.year()).isPresent();
                }
                case ROTH_IRA -> {
                    if (SpousalInheritanceAdmission.hasFinancialExposure(account)
                            && (succession ? !deaths.isAlive(account.getOwnership(), decision.year())
                                    : deaths.deathDate(account.getOwnership()).isPresent())) {
                        throw new SpousalIraRmdUnavailable(decision.year(), Reason.UNSUPPORTED_POLICY_OR_ACCOUNT,
                                "Advanced federal IRA succession does not admit a deceased spouse's Roth IRA.");
                    }
                }
                default -> throw new SpousalIraRmdUnavailable(decision.year(), Reason.UNSUPPORTED_POLICY_OR_ACCOUNT,
                        "Advanced federal IRA succession does not support " + account.getType() + ".");
            }
        }
        if ((succession || !sepSimple && !employer) && !originalIraSuccession) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.UNSUPPORTED_POLICY_OR_ACCOUNT,
                    "Advanced federal IRA succession requires an original deceased spouse Traditional or Rollover IRA.");
        }
    }

    static void requireFederalSuccessionSources(RetirementPlan plan, FederalRetirementDecision decision) {
        var request = plan.getRothConversionRequest();
        boolean scheduled = supportedSchedule(plan);
        var policy = plan.getIndependentTaxPolicy();
        boolean estimated = policy != null && policy.estimatorWithoutNiit();
        if (!plan.getConditionalBenefits().isEmpty()
                && (!scheduled && !estimated || !ordinaryIraSources(plan) || !supportsConditionalSources(plan))) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.TAX_SOURCE_ATTRIBUTION_UNSUPPORTED,
                    estimated ? "This combination of conditional benefits and retirement succession is unsupported."
                            : "Federal-only survivor succession does not support conditional benefits.");
        }
        if (!scheduled) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.ROTH_CONVERSION_SCHEDULE_REQUIRED,
                    "Roth conversions are enabled, but the applied configuration does not contain a supported version-1 schedule. "
                            + "Open Roth Conversions and either disable conversions and click Apply, "
                            + "or configure a start/end-year schedule and click Apply. "
                            + "A Roth 401(k) spousal rollover does not require Roth conversions to be enabled.");
        }
        if (request != null && request.isEnabled() && request.getSourcePolicy() != null
                && decision.election() != com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.UNSUPPORTED_POLICY_OR_ACCOUNT,
                    "Choose original conversion sources for Spouse as Beneficiary. Beneficiary-retained assets cannot be converted.");
        }
    }

    private static void requireBasicSuccessionSources(RetirementPlan plan, FederalRetirementDecision decision) {
        if (FinancialCalculationPolicy.resolved(plan) != FinancialCalculationMode.BASIC) throw unavailableProfile(decision);
        if (!supportsTaxSources(plan)) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.TAX_SOURCE_ATTRIBUTION_UNSUPPORTED,
                    "This integration profile requires the ordinary tax source path without a Roth conversion or conditional benefit.");
        }
    }

    private static SpousalIraRmdUnavailable unavailableProfile(FederalRetirementDecision decision) {
        return new SpousalIraRmdUnavailable(decision.year(), Reason.MODE_INTEGRATION_UNAVAILABLE,
                "Federal Traditional IRA succession is supported, but the selected calculation mode is unavailable.");
    }

    public static boolean supportsTaxSources(RetirementPlan plan) {
        var conversion = plan.getRothConversionRequest();
        return plan.getConditionalBenefits().isEmpty() && (conversion == null || !conversion.isEnabled());
    }
}
