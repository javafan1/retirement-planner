package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;

import static com.daviddunn.retirementplanner.domain.tax.BasicStateTaxEvaluationException.Reason.*;

/** Standalone estimator for accepted assumptions and one explicit annual federal pricing pass. */
public final class BasicStateTaxEstimator {
    public static final String POLICY = "BASIC_ESTIMATED_STATE_TAX_V1";
    private static final MathContext INDEX_PRECISION = MathContext.DECIMAL128;
    private static final MathContext INDEX_WORKING_PRECISION =
            new MathContext(INDEX_PRECISION.getPrecision() + 8, INDEX_PRECISION.getRoundingMode());
    private static final RoundingMode TAX_ROUNDING = RoundingMode.HALF_UP;
    private static final int MAX_DECIMAL_DIGITS = 4096;

    private BasicStateTaxEstimator() {
    }

    /** Inflation is the plan's constant general annual fraction, e.g. 0.025 for 2.5%. */
    public record AnnualContext(int projectionStartYear, int taxYear, BigDecimal generalInflation) {
    }

    public record Estimate(String calculationPolicy, String incomeEvidencePolicy, int taxYear,
            BasicStateTaxEstimatorAssumptions assumptions, BasicStateTaxIncome federalIncome,
            BigDecimal includedSocialSecurity, BigDecimal includedPensionAnnuity,
            BigDecimal includedPretaxDistributions, BigDecimal includedRothConversions,
            BigDecimal includedOther, BigDecimal totalIncludedIncome, BigDecimal annualDeduction,
            BigDecimal estimatedTaxableIncome, BigDecimal estimatedTax, RoundingMode taxRounding) {
    }

    public static Estimate evaluate(BasicStateTaxEstimatorAssumptions assumptions, StateTaxJurisdiction residence,
            TaxIncome income, FederalTaxCalculation federal, AnnualContext context) {
        validateInputs(assumptions, residence, context);
        return price(assumptions, BasicStateTaxIncome.classify(income, federal, context.taxYear()), context);
    }

    static Estimate priceClassified(BasicStateTaxEstimatorAssumptions assumptions,
            BasicStateTaxIncome income, AnnualContext context) {
        validateInputs(assumptions, assumptions == null ? null : assumptions.jurisdiction(), context);
        return price(assumptions, java.util.Objects.requireNonNull(income), context);
    }

    private static void validateInputs(BasicStateTaxEstimatorAssumptions assumptions,
            StateTaxJurisdiction residence, AnnualContext context) {
        if (assumptions == null || assumptions.review() != BasicStateTaxEstimatorAssumptions.Review.ACCEPTED) {
            throw new BasicStateTaxEvaluationException(UNACCEPTED_CONFIGURATION, "Accept the Basic estimator assumptions first.");
        }
        if (assumptions.configurationVersion() != BasicStateTaxEstimatorAssumptions.VERSION) {
            throw new BasicStateTaxEvaluationException(UNSUPPORTED_CONFIGURATION_VERSION,
                    "The Basic estimator configuration version is unsupported.");
        }
        if (assumptions.jurisdiction() != residence) {
            throw new BasicStateTaxEvaluationException(RESIDENCE_MISMATCH,
                    "Accepted assumptions do not match the supplied residence.");
        }
        if (context == null) throw invalidYear();
        validateYear(context.projectionStartYear());
        validateYear(context.taxYear());
        int elapsed = context.taxYear() - context.projectionStartYear();
        if (elapsed < 0) throw invalidYear();
        if (context.generalInflation() == null || context.generalInflation().compareTo(BigDecimal.ONE.negate()) <= 0) {
            throw new BasicStateTaxEvaluationException(INVALID_INFLATION,
                    "General inflation must supply a positive annual multiplier.");
        }
        validateDecimal(context.generalInflation());
    }

    private static Estimate price(BasicStateTaxEstimatorAssumptions assumptions,
            BasicStateTaxIncome classified, AnnualContext context) {
        int elapsed = context.taxYear() - context.projectionStartYear();
        try {
            var ss = include(classified.socialSecurity(), assumptions.socialSecurityInclusion());
            var pension = include(classified.pensionAnnuity(), assumptions.pensionAnnuityInclusion());
            var pretax = include(classified.pretaxDistributions(), assumptions.pretaxDistributionInclusion());
            var conversion = include(classified.rothConversions(), assumptions.rothConversionInclusion());
            var included = ss.add(pension).add(pretax).add(conversion).add(classified.other());
            var deduction = assumptions.startingDeduction() == null ? BigDecimal.ZERO : assumptions.startingDeduction();
            validateDecimal(deduction);
            if (assumptions.indexDeduction() && elapsed > 0 && deduction.signum() > 0
                    && context.generalInflation().signum() != 0) {
                var factor = BigDecimal.ONE.add(context.generalInflation());
                deduction = deduction.multiply(factor.pow(elapsed, INDEX_WORKING_PRECISION), INDEX_PRECISION);
                validateDecimal(deduction);
            }
            validateDecimal(included);
            var taxable = included.subtract(deduction).max(BigDecimal.ZERO);
            validateDecimal(taxable);
            var tax = include(taxable, assumptions.planningRate()).setScale(2, TAX_ROUNDING);
            validateDecimal(tax);
            return new Estimate(POLICY, BasicStateTaxIncome.EVIDENCE_POLICY, context.taxYear(), assumptions, classified,
                    ss, pension, pretax, conversion, classified.other(), included, deduction, taxable, tax, TAX_ROUNDING);
        } catch (ArithmeticException invalid) {
            throw new BasicStateTaxEvaluationException(PRECISION_LIMIT, "Basic estimate exceeds supported decimal precision.");
        }
    }

    private static BigDecimal include(BigDecimal amount, BigDecimal percent) {
        validateDecimal(percent);
        return amount.multiply(percent.movePointLeft(2));
    }

    static void validateDecimal(BigDecimal value) {
        if (value == null) {
            throw new BasicStateTaxEvaluationException(INVALID_AMOUNT, "A required decimal value is missing.");
        }
        if (value.precision() > MAX_DECIMAL_DIGITS || Math.abs((long) value.scale()) > MAX_DECIMAL_DIGITS
                || (long) value.precision() - value.scale() > MAX_DECIMAL_DIGITS) {
            throw new BasicStateTaxEvaluationException(PRECISION_LIMIT, "Basic estimate exceeds supported decimal precision.");
        }
    }

    static void validateYear(int year) {
        if (year < 1000 || year > 9999) throw invalidYear();
    }

    private static BasicStateTaxEvaluationException invalidYear() {
        return new BasicStateTaxEvaluationException(INVALID_YEAR,
                "The annual tax year must be within the supported calendar range and at or after projection start.");
    }
}
