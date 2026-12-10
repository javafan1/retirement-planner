package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.Reason;
import com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy;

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
        decision.requireSupported();
        requireBasicMode(plan, decision);
        requireFederalSuccessionSources(plan, decision);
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
        com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission.requireFederalSupported(plan);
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
            switch (account.getType()) {
                case ROTH_401K, ROTH_403B, ROTH_GOVERNMENTAL_457B, ROTH_IRA -> {
                    if (account.getOpeningRmdAccountData() != null) {
                        throw new SpousalIraRmdUnavailable(decision.year(), Reason.UNRESOLVED_MANDATORY_DISTRIBUTION,
                                account.getType() + " has unresolved opening RMD evidence.");
                    }
                }
                case CHECKING, SAVINGS, CERTIFICATE_OF_DEPOSIT, MONEY_MARKET, TREASURY_BILLS, TAXABLE_OTHER -> { }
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
        com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission.requireFederalSupported(plan);
        var deaths = EffectiveHouseholdDeathView.resolve(plan.getHousehold(),
                plan.getPlanningAssumptions().getDeathScenarioAssumptions(), java.util.Optional.empty());
        boolean originalIraSuccession = false;
        if (employer && plan.getAccountPortfolio().getAccounts().stream()
                .filter(account -> account.getType().isPretaxEmployerPlan()).map(account -> account.getType()).distinct().count() != 1) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.UNSUPPORTED_POLICY_OR_ACCOUNT,
                    "Frozen Advanced employer execution requires one original pretax employer product family.");
        }
        for (var account : plan.getAccountPortfolio().getAccounts()) {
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
                case CHECKING, SAVINGS, CERTIFICATE_OF_DEPOSIT, MONEY_MARKET, TREASURY_BILLS, TAXABLE_OTHER -> { }
                default -> throw new SpousalIraRmdUnavailable(decision.year(), Reason.UNSUPPORTED_POLICY_OR_ACCOUNT,
                        "Advanced federal IRA succession does not support " + account.getType() + ".");
            }
        }
        if ((succession || !sepSimple && !employer) && !originalIraSuccession) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.UNSUPPORTED_POLICY_OR_ACCOUNT,
                    "Advanced federal IRA succession requires an original deceased spouse Traditional or Rollover IRA.");
        }
    }

    private static void requireFederalSuccessionSources(RetirementPlan plan, FederalRetirementDecision decision) {
        var request = plan.getRothConversionRequest();
        if (!plan.getConditionalBenefits().isEmpty()) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.TAX_SOURCE_ATTRIBUTION_UNSUPPORTED,
                    "Federal-only survivor succession does not support conditional benefits.");
        }
        if (request != null && request.isEnabled()
                && !com.daviddunn.retirementplanner.domain.roth.RothConversionRequest.usesVersionedExecution(request)) {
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
        requireBasicMode(plan, decision);
        if (!supportsTaxSources(plan)) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.TAX_SOURCE_ATTRIBUTION_UNSUPPORTED,
                    "This integration profile requires the ordinary tax source path without a Roth conversion or conditional benefit.");
        }
    }

    private static void requireBasicMode(RetirementPlan plan, FederalRetirementDecision decision) {
        if (FinancialCalculationPolicy.resolved(plan) != FinancialCalculationMode.BASIC) {
            throw new SpousalIraRmdUnavailable(decision.year(), Reason.MODE_INTEGRATION_UNAVAILABLE,
                    "Federal Traditional IRA succession is supported, but the selected calculation mode is unavailable.");
        }
    }

    public static boolean supportsTaxSources(RetirementPlan plan) {
        var conversion = plan.getRothConversionRequest();
        return plan.getConditionalBenefits().isEmpty() && (conversion == null || !conversion.isEnabled());
    }
}
