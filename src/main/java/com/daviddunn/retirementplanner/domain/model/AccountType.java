package com.daviddunn.retirementplanner.domain.model;

import com.daviddunn.retirementplanner.domain.projection.ProjectionAssetType;
import com.daviddunn.retirementplanner.domain.rmd.RmdAccountCategory;

public enum AccountType {

    TRADITIONAL_IRA(
            "Traditional IRA",
            TaxTreatment.TAX_DEFERRED,
            true,
            true),

    ROLLOVER_IRA(
            "Rollover IRA",
            TaxTreatment.TAX_DEFERRED,
            true,
            true),

    SEP_IRA("SEP IRA", TaxTreatment.TAX_DEFERRED, true, true),

    SIMPLE_IRA("SIMPLE IRA", TaxTreatment.TAX_DEFERRED, true, true),

    TRADITIONAL_401K(
            "Traditional 401(k)",
            TaxTreatment.TAX_DEFERRED,
            true,
            true),

    TRADITIONAL_403B(
            "Traditional 403(b)",
            TaxTreatment.TAX_DEFERRED,
            true,
            true),

    TRADITIONAL_GOVERNMENTAL_457B("Traditional Governmental 457(b)", TaxTreatment.TAX_DEFERRED, true, true),

    ROTH_IRA(
            "Roth IRA",
            TaxTreatment.ROTH,
            false,
            true),

    ROTH_401K(
            "Roth 401(k)",
            TaxTreatment.ROTH,
            false,
            true),

    ROTH_403B("Roth 403(b)", TaxTreatment.ROTH, false, true),

    ROTH_GOVERNMENTAL_457B("Roth Governmental 457(b)", TaxTreatment.ROTH, false, true),

    INHERITED_TRADITIONAL_IRA(
            "Inherited Traditional IRA",
            TaxTreatment.TAX_DEFERRED,
            false,
            true),

    INHERITED_ROTH_IRA(
            "Inherited Roth IRA",
            TaxTreatment.ROTH,
            false,
            true),

    BROKERAGE(
            "Brokerage",
            TaxTreatment.TAXABLE,
            false,
            false),

    CHECKING(
            "Checking",
            TaxTreatment.CASH,
            false,
            false),

    SAVINGS(
            "Savings",
            TaxTreatment.CASH,
            false,
            false),

    CERTIFICATE_OF_DEPOSIT(
            "Certificate of Deposit (CD)",
            TaxTreatment.CASH,
            false,
            false),

    MONEY_MARKET(
            "Money Market",
            TaxTreatment.CASH,
            false,
            false),

    TREASURY_BILLS(
            "Treasury Bills",
            TaxTreatment.CASH,
            false,
            false),

    TAXABLE_OTHER(
            "Taxable Other",
            TaxTreatment.CASH,
            false,
            false);

    private final String displayName;
    private final TaxTreatment taxTreatment;
    private final boolean subjectToOwnerRmd;
    private final boolean individuallyOwnedRetirementAccount;

    AccountType(
            String displayName,
            TaxTreatment taxTreatment,
            boolean subjectToOwnerRmd,
            boolean individuallyOwnedRetirementAccount) {

        this.displayName = displayName;
        this.taxTreatment = taxTreatment;
        this.subjectToOwnerRmd = subjectToOwnerRmd;
        this.individuallyOwnedRetirementAccount =
                individuallyOwnedRetirementAccount;
    }

    public TaxTreatment getTaxTreatment() {
        return taxTreatment;
    }

    public boolean isSubjectToOwnerRmd() {
        return subjectToOwnerRmd;
    }

    public boolean requiresIndividualOwnership() {
        return individuallyOwnedRetirementAccount;
    }

    public boolean allowsOwnership(
            AccountOwnership ownership) {

        return !requiresIndividualOwnership() ||
                ownership != AccountOwnership.JOINT;
    }


    public boolean isSepOrSimpleIra() {
        return this == SEP_IRA || this == SIMPLE_IRA;
    }

    public boolean requiresExpandedEmployerFederalProfile() {
        return this == TRADITIONAL_GOVERNMENTAL_457B || this == ROTH_403B || this == ROTH_GOVERNMENTAL_457B;
    }

    public boolean isRothEmployerPlan() {
        return this == ROTH_401K || this == ROTH_403B || this == ROTH_GOVERNMENTAL_457B;
    }

    public boolean isPretaxEmployerPlan() {
        return this == TRADITIONAL_401K || this == TRADITIONAL_403B || this == TRADITIONAL_GOVERNMENTAL_457B;
    }

    public RmdAccountCategory getRmdAccountCategory() {

        return switch (this) {

            case TRADITIONAL_IRA,
                 SEP_IRA,
                 SIMPLE_IRA,
                 ROLLOVER_IRA ->
                    RmdAccountCategory.IRA;

            case TRADITIONAL_401K ->
                    RmdAccountCategory.TRADITIONAL_401K;

            case TRADITIONAL_403B ->
                    RmdAccountCategory.TRADITIONAL_403B;

            case TRADITIONAL_GOVERNMENTAL_457B -> RmdAccountCategory.GOVERNMENTAL_457B;

            default ->
                    RmdAccountCategory.NOT_APPLICABLE;
        };
    }

    public ProjectionAssetType getProjectionAssetType() {

        return switch (this) {

            case BROKERAGE,
                 CHECKING,
                 CERTIFICATE_OF_DEPOSIT,
                 MONEY_MARKET,
                 TREASURY_BILLS,
                 TAXABLE_OTHER,
                 SAVINGS ->
                    ProjectionAssetType.TAXABLE;

            case TRADITIONAL_IRA,
                 ROLLOVER_IRA,
                 SEP_IRA,
                 SIMPLE_IRA,
                 TRADITIONAL_401K,
                 TRADITIONAL_403B,
                 TRADITIONAL_GOVERNMENTAL_457B,
                 INHERITED_TRADITIONAL_IRA ->
                    ProjectionAssetType.TAX_DEFERRED;

            case ROTH_IRA,
                 ROTH_401K,
                 ROTH_403B,
                 ROTH_GOVERNMENTAL_457B,
                 INHERITED_ROTH_IRA ->
                    ProjectionAssetType.ROTH;
        };
    }

    @Override
    public String toString() {
        return displayName;
    }
}
