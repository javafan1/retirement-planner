package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.income.HouseholdPensionIncomeCalculator.PensionIncomeResult;

import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.HashSet;

/** All admitted recognized investment sources; never an AGI-percentage approximation. */
public final class NetInvestmentIncomeTaxCalculator {
    private final FrozenNiitRules frozenRules;

    public NetInvestmentIncomeTaxCalculator() {
        this(null);
    }

    public NetInvestmentIncomeTaxCalculator(FrozenNiitRules frozenRules) {
        this.frozenRules = frozenRules;
    }

    public NetInvestmentIncomeTaxCalculation calculate(TaxIncome income, FilingStatus status, BigDecimal magi) {
        return calculate(income, status, magi, null);
    }

    NetInvestmentIncomeTaxCalculation calculate(TaxIncome income, FilingStatus status, BigDecimal magi,
            BoundedNiitAuthority bounded) {
        return calculate(income, status, magi, bounded, 0, null);
    }

    NetInvestmentIncomeTaxCalculation calculate(TaxIncome income, FilingStatus status, BigDecimal magi,
            BoundedNiitAuthority bounded, int year, PensionIncomeResult pensions) {
        PensionNiitPolicy.reconcile(income, year, pensions);
        BigDecimal annuities = BigDecimal.ZERO;
        BigDecimal interest = BigDecimal.ZERO;
        BigDecimal distributions = BigDecimal.ZERO;
        BigDecimal conversions = BigDecimal.ZERO;
        var attributed = bounded == null ? null : new HashSet<IncomeSourceAttribution>();
        for (var source : income.getIncomeSources()) {
            if (attributed != null && source.grossAmount().signum() > 0 && !attributed.add(source))
                throw new NiitUnsupportedInputException("Duplicate annual income source evidence.");
            if (bounded != null && bounded.isBrokerageWithdrawal(source)) {
                bounded.requireBrokerageWithdrawal(source);
                continue;
            }
            if (source.grossAmount().signum() == 0) continue;
            switch (source.kind()) {
                case NONQUALIFIED_ANNUITY -> annuities = annuities.add(source.modeledTaxableAmount().orElseThrow());
                case INTEREST -> interest = interest.add(source.modeledTaxableAmount().orElseThrow(
                        () -> new NiitUnsupportedInputException("Taxable personal interest amount is unknown.")));
                case PENSION, SOCIAL_SECURITY, NIIT_EVIDENCE, FINANCIAL_CALCULATION_POLICY -> { }
                case CONDITIONAL_RECURRING, CONDITIONAL_LUMP_SUM -> {
                    if (source.modeledTaxableAmount().orElseThrow().signum() != 0)
                        throw new NiitUnsupportedInputException("Other conditional income lacks an investment-income classification.");
                }
                case ORDINARY_RETIREMENT_WITHDRAWAL, RMD, OPENING_RMD, ROTH_CONVERSION -> {
                    if (source.account().isEmpty() || !source.account().get().type().requiresIndividualOwnership())
                        throw new NiitUnsupportedInputException("Retirement distribution lacks qualified account evidence.");
                    var taxable = source.modeledTaxableAmount().orElseThrow(() -> new NiitUnsupportedInputException("Retirement taxable amount is unknown."));
                    if (source.kind() == com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.ROTH_CONVERSION)
                        conversions = conversions.add(taxable);
                    else distributions = distributions.add(taxable);
                }
                case ORDINARY_WITHDRAWAL -> {
                    if (source.modeledTaxableAmount().isEmpty() || source.modeledTaxableAmount().get().signum() != 0)
                        throw new NiitUnsupportedInputException("Nonqualified withdrawal has no supported recognized-income/basis split.");
                }
                case DIVIDEND, CAPITAL_GAIN, OTHER -> throw new NiitUnsupportedInputException(
                        "Source " + source.kind() + " lacks supported federal NIIT qualification/recognition facts.");
            }
        }
        if (interest.compareTo(income.getTaxableInterestIncome()) != 0)
            throw new NiitUnsupportedInputException("Taxable interest is not completely attributed.");
        if (distributions.compareTo(income.getTaxDeferredWithdrawals()) != 0
                || conversions.compareTo(income.getRothConversion()) != 0
                || annuities.compareTo(income.getConditionalOrdinaryIncome()) != 0)
            throw new NiitUnsupportedInputException("Modeled taxable income is not completely classified for NIIT.");
        return calculate(status, magi, annuities, interest);
    }
    public NetInvestmentIncomeTaxCalculation calculate(FilingStatus status, BigDecimal magi,
            BigDecimal taxableAnnuities, BigDecimal taxableInterest) {
        for (var amount : new BigDecimal[]{magi,taxableAnnuities,taxableInterest}) {
            if (amount == null || amount.signum() < 0 || amount.precision() > 4096 || amount.scale() < -1024 || amount.scale() > 4096)
                throw new IllegalArgumentException("NIIT amount exceeds supported numeric bounds.");
        }
        var threshold = frozenRules == null ? NetInvestmentIncomeTaxRules.threshold(status) : frozenRules.threshold(status);
        var rate = frozenRules == null ? NetInvestmentIncomeTaxRules.rate() : frozenRules.rate();
        var tax = taxableAnnuities.add(taxableInterest).min(magi.subtract(threshold).max(BigDecimal.ZERO))
                .multiply(rate).setScale(2, RoundingMode.HALF_UP);
        return new NetInvestmentIncomeTaxCalculation(NetInvestmentIncomeTaxCalculation.MODEL, status, magi,
                taxableAnnuities, taxableInterest, BigDecimal.ZERO, BigDecimal.ZERO, threshold, rate, tax, frozenRules);
    }
}
