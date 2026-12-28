package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.income.HouseholdPensionIncomeCalculator.PensionIncomeResult;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.income.Pension;
import com.daviddunn.retirementplanner.domain.income.RetirementIncomeSourceOrigin;
import com.daviddunn.retirementplanner.domain.model.Household;

import java.math.BigDecimal;
import java.util.HashSet;

/** Temporary assumption for deterministic independent federal and estimator NIIT only. */
public final class PensionNiitPolicy {
    private PensionNiitPolicy() { }

    public static boolean applies(IndependentPlanTaxPolicy policy) {
        return policy != null && policy.options().niitMode() == NiitCalculationMode.ON
                && (policy.options().stateMode() == StateIncomeTaxMode.OFF || policy.estimatorRequested());
    }

    public static boolean configured(Household household) {
        return household.members().stream().flatMap(person -> person.getIncomeSources().stream())
                .anyMatch(Pension.class::isInstance);
    }

    public static void requireSupported(IndependentPlanTaxPolicy policy, Household household) {
        for (var person : household.members()) {
            for (var source : person.getIncomeSources()) {
                if (!(source instanceof Pension pension)) continue;
                if (!applies(policy)) {
                    throw new NiitUnsupportedInputException(
                            "Generic pension inputs cannot establish federal qualified-plan exclusion from NIIT.");
                }
                requireOrdinary(pension.getName(), pension.getSourceOrigin());
            }
        }
    }

    private static void requireOrdinary(String name, RetirementIncomeSourceOrigin origin) {
        if (origin != RetirementIncomeSourceOrigin.UNKNOWN
                && origin != RetirementIncomeSourceOrigin.EMPLOYER_RETIREMENT_PLAN) {
            throw NiitUnsupportedInputException.pension("Pension '" + name + "' has an unsupported "
                    + (origin == RetirementIncomeSourceOrigin.INDIVIDUALLY_PURCHASED_CONTRACT
                            ? "individually purchased contract" : "special arrangement")
                    + ". Review the pension source. Only ordinary employer or unknown-origin pensions are modeled with NIIT.");
        }
    }

    /** Compare every trial to the exact receipts selected by the household payment calendar. */
    static void reconcile(TaxIncome income, int year, PensionIncomeResult expected) {
        if (expected == null && income.getPensionIncome().signum() != 0) {
            throw new NiitUnsupportedInputException("Pension qualified-plan facts are unavailable.");
        }
        var seen = expected == null ? null : new HashSet<IncomeSourceAttribution>();
        BigDecimal taxable = BigDecimal.ZERO;
        for (var source : income.getIncomeSources()) {
            if (source.kind() != IncomeSourceAttribution.Kind.PENSION) continue;
            if (expected == null || source.owner().isEmpty() || source.purpose() != IncomeSourceAttribution.Purpose.INCOME
                    || source.account().isPresent() || source.destination().isPresent()
                    || source.taxYear().orElseThrow(PensionNiitPolicy::mismatch) != year
                    || source.grossAmount().signum() <= 0
                    || source.grossAmount().compareTo(source.modeledTaxableAmount().orElseThrow(PensionNiitPolicy::mismatch)) != 0
                    || !expected.sources().contains(source)) {
                throw mismatch();
            }
            if (!seen.add(source)) throw NiitUnsupportedInputException.pension("Duplicate annual pension evidence.");
            requireOrdinary(source.description(), source.pension().orElseThrow(PensionNiitPolicy::mismatch).sourceOrigin());
            taxable = taxable.add(source.grossAmount());
        }
        if (expected != null && (seen.size() != expected.sources().size()
                || taxable.compareTo(expected.total()) != 0 || taxable.compareTo(income.getPensionIncome()) != 0)) {
            throw mismatch();
        }
    }

    private static NiitUnsupportedInputException mismatch() {
        return NiitUnsupportedInputException.pension("Taxable pension income must match the selected annual pension receipts.");
    }
}
