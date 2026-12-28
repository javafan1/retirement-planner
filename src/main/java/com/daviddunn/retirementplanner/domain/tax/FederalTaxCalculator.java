package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.income.HouseholdPensionIncomeCalculator.PensionIncomeResult;

import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.rules.GovernmentRules;

import java.math.BigDecimal;
import java.util.Objects;

public final class FederalTaxCalculator {

    private final NiitCalculationMode explicitNiitMode;
    private final FrozenNiitRules frozenNiitRules;
    private final BoundedNiitAuthority boundedNiit;
    private final PensionIncomeResult pensions;

    private final SocialSecurityTaxCalculator
            socialSecurityTaxCalculator;

    private final FederalTaxableIncomeCalculator
            taxableIncomeCalculator;

    private final FederalIncomeTaxCalculator
            incomeTaxCalculator;

    public FederalTaxCalculator() {
        this(null, null);
    }

    FederalTaxCalculator(NiitCalculationMode explicitNiitMode, FrozenNiitRules frozenNiitRules) {
        this(explicitNiitMode, frozenNiitRules, null);
    }

    FederalTaxCalculator(NiitCalculationMode explicitNiitMode, FrozenNiitRules frozenNiitRules,
            BoundedNiitAuthority boundedNiit) {
        this(explicitNiitMode, frozenNiitRules, boundedNiit, null);
    }

    FederalTaxCalculator(NiitCalculationMode explicitNiitMode, FrozenNiitRules frozenNiitRules,
            BoundedNiitAuthority boundedNiit, PensionIncomeResult pensions) {
        this.pensions = pensions;
        this.boundedNiit = boundedNiit;
        this.frozenNiitRules = frozenNiitRules;
        this.explicitNiitMode = explicitNiitMode;
        this.socialSecurityTaxCalculator =
                new SocialSecurityTaxCalculator();

        this.taxableIncomeCalculator =
                new FederalTaxableIncomeCalculator();

        this.incomeTaxCalculator =
                new FederalIncomeTaxCalculator();
    }

    public FederalTaxCalculation calculate(
            TaxIncome taxIncome,
            FilingStatus filingStatus,
            GovernmentRules projectedGovernmentRules) {

        Objects.requireNonNull(
                taxIncome,
                "Tax income is required.");

        Objects.requireNonNull(
                filingStatus,
                "Filing status is required.");

        Objects.requireNonNull(
                projectedGovernmentRules,
                "Government rules are required.");

        /*
         * Determine how much of Social Security
         * becomes federally taxable.
         */
        BigDecimal taxableSocialSecurity =
                socialSecurityTaxCalculator
                        .calculateTaxableBenefits(
                                taxIncome,
                                filingStatus,
                                projectedGovernmentRules);

        /*
         * Current MVP AGI:
         *
         * Pension income
         * + tax-deferred withdrawals
         * + taxable Social Security.
         */
        BigDecimal adjustedGrossIncome =
                taxIncome
                        .getOrdinaryIncomeBeforeSocialSecurity()
                        .add(
                                taxableSocialSecurity);

        BigDecimal standardDeduction =
                projectedGovernmentRules
                        .getFederalTaxRules(
                                filingStatus)
                        .getStandardDeduction();


        /*
         * Apply the (already projected)
         * standard deduction.
         */
        BigDecimal taxableIncome =
                taxableIncomeCalculator
                        .calculateTaxableIncome(
                                adjustedGrossIncome,
                                filingStatus,
                                projectedGovernmentRules);


        /*
         * Apply the (already projected)
         * progressive tax brackets.
         */
        BigDecimal federalIncomeTax =
                incomeTaxCalculator.calculateTax(
                        taxableIncome,
                        filingStatus,
                        projectedGovernmentRules);

        boolean modelsNiit = explicitNiitMode == null
                ? FinancialCalculationPolicy.modelsNiit(taxIncome.getIncomeSources())
                : explicitNiitMode == NiitCalculationMode.ON;
        if (modelsNiit) {
            if (projectedGovernmentRules.getTaxYear() < (frozenNiitRules == null ? NetInvestmentIncomeTaxRules.firstTaxYear() : frozenNiitRules.firstTaxYear()))
                throw new NiitUnsupportedInputException("NIIT rules do not apply before their statutory effective tax year.");
            var niit = new NetInvestmentIncomeTaxCalculator(frozenNiitRules)
                    .calculate(taxIncome, filingStatus, adjustedGrossIncome, boundedNiit,
                            projectedGovernmentRules.getTaxYear(), pensions);
            return new FederalTaxCalculation(adjustedGrossIncome, taxableSocialSecurity, standardDeduction,
                    taxableIncome, federalIncomeTax.add(niit.tax()), java.util.Optional.of(niit));
        }
        return new FederalTaxCalculation(
                adjustedGrossIncome,
                taxableSocialSecurity,
                standardDeduction,
                taxableIncome,
                federalIncomeTax);
    }
}
