package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.TaxTreatment;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.UUID;

import static com.daviddunn.retirementplanner.domain.tax.BasicStateTaxEvaluationException.Reason.*;

/** Mutually exclusive federal AGI categories from one annual pricing pass. */
public record BasicStateTaxIncome(BigDecimal socialSecurity, BigDecimal pensionAnnuity,
        BigDecimal pretaxDistributions, BigDecimal rothConversions, BigDecimal other,
        BigDecimal federalAgi) {
    public static final String EVIDENCE_POLICY = "FEDERAL_TYPED_TAX_INCOME_V1";

    public static BasicStateTaxIncome classify(TaxIncome income, FederalTaxCalculation federal, int year) {
        BasicStateTaxEstimator.validateYear(year);
        if (income == null || federal == null) {
            throw new BasicStateTaxEvaluationException(MISSING_FEDERAL_EVIDENCE,
                    "Both annual federal pricing inputs and the federal result are required.");
        }
        var totals = new EnumMap<Bucket, BigDecimal>(Bucket.class);
        var receipts = new HashSet<IncomeSourceAttribution>();
        var conditionalIds = new HashSet<UUID>();
        for (var source : income.getIncomeSources()) {
            if (source.taxYear().orElse(-1) != year) {
                throw inconsistent("A source does not belong to the requested tax year.");
            }
            if (!receipts.add(source) || source.conditionalBenefit().isPresent()
                    && !conditionalIds.add(source.conditionalBenefit().orElseThrow().benefitId())) {
                throw new BasicStateTaxEvaluationException(DUPLICATE_RECEIPT,
                        "Annual federal evidence contains duplicate or indistinguishable receipts.");
            }
            BasicStateTaxEstimator.validateDecimal(source.grossAmount());
            switch (source.kind()) {
                case SOCIAL_SECURITY -> totals.merge(Bucket.GROSS_SS, source.grossAmount(), BigDecimal::add);
                case PENSION -> add(totals, Bucket.PENSION, taxable(source));
                case RMD, OPENING_RMD, ORDINARY_RETIREMENT_WITHDRAWAL ->
                        add(totals, Bucket.PRETAX, retirement(source));
                case ROTH_CONVERSION -> {
                    var executed = taxable(source);
                    if (source.purpose() != IncomeSourceAttribution.Purpose.CONVERSION
                            || executed.compareTo(source.grossAmount()) != 0
                            || source.account().isPresent() != source.destination().isPresent()
                            || source.account().isPresent()
                            && (source.account().orElseThrow().type().getTaxTreatment() != TaxTreatment.TAX_DEFERRED
                            || source.destination().orElseThrow().type() != AccountType.ROTH_IRA)) {
                        throw inconsistent("Conversion evidence does not identify an executed pretax transfer.");
                    }
                    add(totals, Bucket.CONVERSION, executed);
                }
                case INTEREST -> add(totals, Bucket.INTEREST, taxable(source));
                case NONQUALIFIED_ANNUITY -> {
                    if (source.conditionalBenefit().orElseThrow().annuityBasis() == null) {
                        throw new BasicStateTaxEvaluationException(UNSUPPORTED_ANNUITY,
                                "Annuity receipts require the federal taxable and basis partition.");
                    }
                    add(totals, Bucket.ANNUITY, taxable(source));
                }
                case CONDITIONAL_LUMP_SUM, CONDITIONAL_RECURRING ->
                        add(totals, Bucket.CONDITIONAL, taxable(source));
                case ORDINARY_WITHDRAWAL -> {
                    // Preserve the actual debit and unknown gain. Only classified cash has explicit zero principal tax.
                    if (BoundedNiitAuthority.isBrokerageDebit(source)) {
                        if (!BoundedNiitAuthority.hasUnknownGainProceeds(source)) throw unsupported();
                    } else if (taxable(source).signum() != 0) throw unsupported();
                }
                case NIIT_EVIDENCE, FINANCIAL_CALCULATION_POLICY -> {
                    // Validated zero-income federal metadata.
                }
                case DIVIDEND, CAPITAL_GAIN, OTHER -> throw unsupported();
            }
        }

        var grossSs = checked(totals, Bucket.GROSS_SS, income.getSocialSecurityIncome());
        var ss = federal.getTaxableSocialSecurity();
        BasicStateTaxEstimator.validateDecimal(ss);
        if (ss.compareTo(grossSs) > 0) throw inconsistent("Taxable Social Security exceeds gross benefits.");
        var pension = checked(totals, Bucket.PENSION, income.getPensionIncome());
        var pretax = checked(totals, Bucket.PRETAX, income.getTaxDeferredWithdrawals());
        var conversion = checked(totals, Bucket.CONVERSION, income.getRothConversion());
        var interest = checked(totals, Bucket.INTEREST, income.getTaxableInterestIncome());
        var annuity = totals.getOrDefault(Bucket.ANNUITY, BigDecimal.ZERO);
        var conditional = totals.getOrDefault(Bucket.CONDITIONAL, BigDecimal.ZERO);
        if (annuity.add(conditional).compareTo(income.getConditionalOrdinaryIncome()) != 0) {
            throw inconsistent("Conditional and annuity receipts do not match the federal conditional total.");
        }
        return new BasicStateTaxIncome(ss, pension.add(annuity), pretax, conversion,
                interest.add(conditional), federal.getAdjustedGrossIncome());
    }

    public BasicStateTaxIncome {
        for (var amount : new BigDecimal[]{socialSecurity, pensionAnnuity, pretaxDistributions,
                rothConversions, other, federalAgi}) {
            BasicStateTaxEstimator.validateDecimal(amount);
            if (amount.signum() < 0) {
                throw new BasicStateTaxEvaluationException(INVALID_AMOUNT, "Signed federal adjustments are outside Basic V1.");
            }
        }
        if (socialSecurity.add(pensionAnnuity).add(pretaxDistributions).add(rothConversions).add(other)
                .compareTo(federalAgi) != 0) {
            throw new BasicStateTaxEvaluationException(UNRECONCILED_AGI,
                    "Classified income does not reconcile with modeled federal AGI.");
        }
    }

    private enum Bucket { GROSS_SS, PENSION, PRETAX, CONVERSION, INTEREST, ANNUITY, CONDITIONAL }

    private static BigDecimal checked(EnumMap<Bucket, BigDecimal> totals, Bucket bucket, BigDecimal expected) {
        BasicStateTaxEstimator.validateDecimal(expected);
        var amount = totals.getOrDefault(bucket, BigDecimal.ZERO);
        if (amount.compareTo(expected) != 0) {
            throw inconsistent("Source amounts do not match the federal " + bucket.name() + " total.");
        }
        return expected;
    }

    private static void add(EnumMap<Bucket, BigDecimal> totals, Bucket bucket, BigDecimal amount) {
        BasicStateTaxEstimator.validateDecimal(amount);
        totals.merge(bucket, amount, BigDecimal::add);
    }

    private static BigDecimal taxable(IncomeSourceAttribution source) {
        return source.modeledTaxableAmount().orElseThrow(BasicStateTaxIncome::unsupported);
    }

    private static BigDecimal retirement(IncomeSourceAttribution source) {
        var amount = taxable(source);
        var treatment = source.account().map(account -> account.type().getTaxTreatment())
                .orElse(TaxTreatment.TAX_DEFERRED);
        if (treatment == TaxTreatment.ROTH
                && source.kind() == IncomeSourceAttribution.Kind.ORDINARY_RETIREMENT_WITHDRAWAL
                && amount.signum() == 0) return amount;
        if (treatment != TaxTreatment.TAX_DEFERRED || amount.compareTo(source.grossAmount()) != 0) {
            throw inconsistent("Retirement distribution differs from supported fully pretax or qualified Roth evidence.");
        }
        if (source.kind() == IncomeSourceAttribution.Kind.RMD && source.account().isEmpty()) {
            throw inconsistent("An executed in-period RMD requires its paying account.");
        }
        return amount;
    }

    private static BasicStateTaxEvaluationException unsupported() {
        return new BasicStateTaxEvaluationException(UNSUPPORTED_SOURCE,
                "The annual income source lacks a supported federal taxable classification.");
    }

    private static BasicStateTaxEvaluationException inconsistent(String message) {
        return new BasicStateTaxEvaluationException(INCONSISTENT_EVIDENCE, message);
    }
}
