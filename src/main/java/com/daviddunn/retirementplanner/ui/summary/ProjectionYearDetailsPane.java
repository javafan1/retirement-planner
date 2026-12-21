package com.daviddunn.retirementplanner.ui.summary;

import com.daviddunn.retirementplanner.domain.model.TaxTreatment;
import com.daviddunn.retirementplanner.domain.projection.ProjectedAccountSnapshot;
import com.daviddunn.retirementplanner.domain.projection.ProjectionAssetType;
import com.daviddunn.retirementplanner.domain.projection.ProjectionYear;
import com.daviddunn.retirementplanner.ui.util.UIFormatters;

import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;
import java.util.function.Function;

public class ProjectionYearDetailsPane
        extends BorderPane {

    private ProjectionYear year;

    /*
     * The baseline is optional.
     *
     * null means that the user has not created
     * a baseline projection yet.
     */
    private ProjectionYear baselineYear;

    private BigDecimal
            nonInvestableAssetValue;

    private BigDecimal
            baselineNonInvestableAssetValue;
    private String assumptionDisclosure;

    private final VBox content = new VBox(15);
    private final ScrollPane scrollPane = new ScrollPane(content);


    public ProjectionYearDetailsPane(
            ProjectionYear year,
            ProjectionYear baselineYear,
            BigDecimal nonInvestableAssetValue,
            BigDecimal baselineNonInvestableAssetValue) {

        content.setPadding(new Insets(15));
        content.setMinWidth(1000);
        scrollPane.setFitToWidth(true);
        scrollPane.setFitToHeight(false);
        scrollPane.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scrollPane.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        setCenter(scrollPane);
        setProjectionYear(year, baselineYear, nonInvestableAssetValue, baselineNonInvestableAssetValue);
    }

    /** Rebuild every year-dependent section while retaining the pane and its scroll position. */
    public void setProjectionYear(
            ProjectionYear year,
            ProjectionYear baselineYear,
            BigDecimal nonInvestableAssetValue,
            BigDecimal baselineNonInvestableAssetValue) {

        this.year = year;

        this.baselineYear =
                baselineYear;

        this.nonInvestableAssetValue =
                Objects.requireNonNullElse(nonInvestableAssetValue, BigDecimal.ZERO);

        /*
         * This is intentionally allowed to be null.
         *
         * null means there is no baseline.
         */
        this.baselineNonInvestableAssetValue =
                baselineNonInvestableAssetValue;


        double verticalPosition = scrollPane.getVvalue();
        double horizontalPosition = scrollPane.getHvalue();
        content.getChildren().clear();
        if (year == null) {
            content.getChildren().add(new Label("No projection year selected."));
            return;
        }


        content.getChildren().add(
                createTitle(year));

        if (year.getIncomeSources().stream().anyMatch(s -> s.calculationMode().isPresent())
                || baselineYear != null && baselineYear.getIncomeSources().stream().anyMatch(s -> s.calculationMode().isPresent())) {
            String explanation = com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.disclosure(year.getIncomeSources());
            if (baselineYear != null) explanation += " Original saved Baseline: "
                    + com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.disclosure(baselineYear.getIncomeSources());
            if (differentCalculationModes()) explanation += " These original results use different modes; numerical differences are hidden. Run a new common-mode comparison for like-for-like outcomes.";
            Label policy = new Label(explanation);
            policy.setId("year-financial-calculation-mode");
            policy.setWrapText(true);
            policy.setMaxWidth(1000);
            content.getChildren().add(policy);
        }

        if (assumptionDisclosure != null) {
            Label disclosure = new Label(assumptionDisclosure);
            disclosure.setWrapText(true);
            disclosure.getStyleClass().add("assumption-note");
            content.getChildren().add(disclosure);
        }


        GridPane grid =
                createComparisonGrid();


        int row = 1;

        row =
                createCashFlowRows(
                        grid,
                        row);

        row =
                createIncomeSourceRows(
                        grid,
                        row);

        row =
                createRetirementActivityRows(
                        grid,
                        row);

        row =
                createTaxRows(
                        grid,
                        row);

        row =
                createMedicareRows(
                        grid,
                        row);

        row =
                createPortfolioRows(
                        grid,
                        row);

        createEstateRows(
                grid,
                row);


        content.getChildren().add(
                grid);


        scrollPane.setVvalue(verticalPosition);
        scrollPane.setHvalue(horizontalPosition);
    }

    public void setAssumptionDisclosure(String value) {
        assumptionDisclosure = value == null || value.isBlank() ? null : value;
        if (year != null) setProjectionYear(year, baselineYear, nonInvestableAssetValue, baselineNonInvestableAssetValue);
    }


    // ============================================================
    // Comparison Grid
    // ============================================================

    private GridPane createComparisonGrid() {

        GridPane grid =
                new GridPane();

        grid.setHgap(15);
        grid.setVgap(6);


        ColumnConstraints labelColumn =
                new ColumnConstraints();

        labelColumn.setMinWidth(230);

        labelColumn.setHgrow(
                Priority.ALWAYS);


        ColumnConstraints valueColumn =
                new ColumnConstraints();

        valueColumn.setMinWidth(130);

        valueColumn.setHalignment(
                HPos.RIGHT);

        valueColumn.setHgrow(
                Priority.ALWAYS);


        grid.getColumnConstraints().addAll(
                labelColumn,
                valueColumn,
                valueColumn,
                valueColumn,
                valueColumn);


        addComparisonHeaders(
                grid);


        return grid;
    }


    private void addComparisonHeaders(
            GridPane grid) {

        addHeader(
                grid,
                "Metric",
                0,
                0);

        addHeader(
                grid,
                "Current Projection",
                1,
                0);

        addHeader(
                grid,
                "Baseline Projection",
                2,
                0);

        addHeader(
                grid,
                "$ Difference",
                3,
                0);

        addHeader(
                grid,
                "% Difference",
                4,
                0);
    }


    private void addHeader(
            GridPane grid,
            String text,
            int column,
            int row) {

        Label label =
                createHeaderLabel(
                        text);

        GridPane.setHalignment(
                label,
                HPos.RIGHT);

        grid.add(
                label,
                column,
                row);
    }


    private Label createHeaderLabel(
            String text) {

        Label label =
                new Label(text);

        label.setStyle(
                "-fx-text-fill: #2563eb; " +
                        "-fx-font-weight: bold;");

        return label;
    }


    // ============================================================
    // Year Cash Flow
    // ============================================================

    private int createCashFlowRows(
            GridPane grid,
            int row) {

        row =
                addSectionHeader(
                        grid,
                        row,
                        "Year Cash Flow");

        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Guaranteed Income",
                        year.getGuaranteedIncome(),
                        getBaselineValue(
                                ProjectionYear::
                                        getGuaranteedIncome));

        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Annual Expenses",
                        year.getAnnualExpenses(),
                        getBaselineValue(
                                ProjectionYear::
                                        getAnnualExpenses));

        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Cash Flow Need",
                        year.getCashFlowNeed(),
                        getBaselineValue(
                                ProjectionYear::getCashFlowNeed));

        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Portfolio Withdrawal",
                        year.getPortfolioWithdrawal(),
                        getBaselineValue(
                                ProjectionYear::getPortfolioWithdrawal));

        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Tax Funding Withdrawal",
                        year.getTaxFundingWithdrawal(),
                        getBaselineValue(
                                ProjectionYear::getTaxFundingWithdrawal));

        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Total Income Tax",
                        year.getTotalIncomeTax(),
                        getBaselineValue(
                                ProjectionYear::getTotalIncomeTax));

        return addMoneyComparisonRow(
                grid,
                row,
                "Total Annual Medicare Premium",
                year.getAnnualMedicarePremium(),
                getBaselineValue(
                        ProjectionYear::getAnnualMedicarePremium));
    }


    // ============================================================
    // Income Sources
    // ============================================================

    private int createIncomeSourceRows(
            GridPane grid,
            int row) {

        row =
                addSectionHeader(
                        grid,
                        row,
                        "Income Sources");

        row =
                addSubsectionHeader(
                        grid,
                        row,
                        "Social Security");

        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Primary Own Benefit / Candidate",
                        year.getSocialSecurityResult()
                                .primaryOwnBenefit(),
                        getBaselineValue(value ->
                                value.getSocialSecurityResult()
                                        .primaryOwnBenefit()));

        if (year.getSocialSecurityResult().hasSpouse() || (baselineYear != null && baselineYear.getSocialSecurityResult().hasSpouse())) {
            row =
                    addMoneyComparisonRow(
                            grid,
                            row,
                            "Spouse Own Benefit / Candidate",
                            year.getSocialSecurityResult()
                                    .spouseOwnBenefit(),
                            getBaselineValue(value ->
                                    value.getSocialSecurityResult()
                                            .spouseOwnBenefit()));

            row =
                    addMoneyComparisonRow(
                            grid,
                            row,
                            "Primary Survivor Candidate",
                            year.getSocialSecurityResult()
                                    .primarySurvivorCandidate(),
                            getBaselineValue(value ->
                                    value.getSocialSecurityResult()
                                            .primarySurvivorCandidate()));

            row =
                    addMoneyComparisonRow(
                            grid,
                            row,
                            "Spouse Survivor Candidate",
                            year.getSocialSecurityResult()
                                    .spouseSurvivorCandidate(),
                            getBaselineValue(value ->
                                    value.getSocialSecurityResult()
                                            .spouseSurvivorCandidate()));

        }

        row =
                addTextComparisonRow(
                        grid,
                        row,
                        "Primary Selected Benefit",
                        year.getSocialSecurityResult()
                                .primarySelection()
                                .getDisplayName(),
                        getBaselineText(value ->
                                value.getSocialSecurityResult()
                                        .primarySelection()
                                        .getDisplayName()));

        if (year.getSocialSecurityResult().hasSpouse() || (baselineYear != null && baselineYear.getSocialSecurityResult().hasSpouse())) {
            row =
                    addTextComparisonRow(
                            grid,
                            row,
                            "Spouse Selected Benefit",
                            year.getSocialSecurityResult().hasSpouse() ? year.getSocialSecurityResult().spouseSelection().getDisplayName() : "Not applicable",
                            getBaselineText(value ->
                                    value.getSocialSecurityResult().hasSpouse() ? value.getSocialSecurityResult().spouseSelection().getDisplayName() : "Not applicable"));

        }

        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Household Social Security Received",
                        year.getSocialSecurityResult()
                                .householdBenefit(),
                        getBaselineValue(value ->
                                value.getSocialSecurityResult()
                                        .householdBenefit()));

        if (year.getIncomeSources().stream().anyMatch(s -> s.calculationMode().isPresent())
                || baselineYear != null && baselineYear.getIncomeSources().stream().anyMatch(s -> s.calculationMode().isPresent()))
            row = addTextComparisonRow(grid,row,"Financial Calculation Mode",
                    com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.completedMode(year.getIncomeSources()).label(),
                    getBaselineText(value -> com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.completedMode(value.getIncomeSources()).label()));
        var kinds = new java.util.ArrayList<>(java.util.List.of(com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.CONDITIONAL_RECURRING,
                com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.CONDITIONAL_LUMP_SUM));
        if (year.getIncomeSources().stream().anyMatch(s -> s.kind() == com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.NONQUALIFIED_ANNUITY)
                || baselineYear != null && baselineYear.getIncomeSources().stream().anyMatch(s -> s.kind() == com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.NONQUALIFIED_ANNUITY))
            kinds.add(com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.NONQUALIFIED_ANNUITY);
        if (year.getIncomeSources().stream().anyMatch(s -> s.conditionalBenefit().isPresent())
                || baselineYear != null && baselineYear.getIncomeSources().stream().anyMatch(s -> s.conditionalBenefit().isPresent())) {
            row = addSubsectionHeader(grid,row,"Conditional Benefits Received");
            for (var kind : kinds) {
                java.util.function.Function<ProjectionYear,BigDecimal> total = value -> value.getIncomeSources().stream()
                        .filter(s -> s.kind() == kind).map(com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution::grossAmount)
                        .reduce(BigDecimal.ZERO,BigDecimal::add);
                row = addMoneyComparisonRow(grid,row,kind == com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.NONQUALIFIED_ANNUITY ? "Nonqualified Annuity Gross Income"
                        : kind == kinds.getFirst() ? "Conditional Monthly Income" : "Conditional Lump-Sum Receipts",
                        total.apply(year),getBaselineValue(total));
            }
            for (var source : year.getIncomeSources()) if (source.conditionalBenefit().isPresent()) {
                var receipt = source.conditionalBenefit().orElseThrow();
                var detail = new Label((receipt.annuityBasis() == null ? "Received: " : "Modeled annuity: ") + receipt.label() + " / " + receipt.recipient() + " / "
                        + (receipt.pattern() == com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.PaymentPattern.ONE_TIME_LUMP_SUM ? "Lump sum " + receipt.eventDate() : receipt.months() + (receipt.annuityBasis() == null ? " monthly payments" : " eligible monthly payments"))
                        + (receipt.annuityBasis() != null ? " / gross: " + receipt.gross().toPlainString() + "; taxable: " + receipt.taxable().toPlainString()
                            + "; investment recovery: " + receipt.excluded().toPlainString() + "; closing recoverable investment: " + receipt.annuityBasis().closing().toPlainString()
                        : receipt.taxCharacter() == com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.TaxCharacter.QUALIFIED_LIFE_INSURANCE_DEATH_PRINCIPAL_EXCLUDED
                        ? " / federally excluded life principal: " + receipt.excluded().toPlainString()
                            + "; taxable: " + receipt.taxable().toPlainString() + "; future earnings may be taxable"
                        : " / fully taxable"));
                detail.setWrapText(true); detail.setMinWidth(0); detail.setMaxWidth(850); detail.setAccessibleText(detail.getText());
                grid.add(detail,0,row++,5,1);
            }
        }

        if (year.getIncomeSources().stream().anyMatch(s -> s.niit().isPresent())
                || baselineYear != null && baselineYear.getIncomeSources().stream().anyMatch(s -> s.niit().isPresent())) {
            java.util.function.Function<ProjectionYear,BigDecimal> niit = value -> value.getIncomeSources().stream()
                    .flatMap(s -> s.niit().stream()).map(com.daviddunn.retirementplanner.domain.tax.NetInvestmentIncomeTaxCalculation::tax)
                    .reduce(BigDecimal.ZERO,BigDecimal::add);
            var scope = boundedNiitScope(year).or(() -> baselineYear == null
                    ? java.util.Optional.empty() : boundedNiitScope(baselineYear));
            if (scope.isPresent()) {
                java.util.function.Function<ProjectionYear,String> text = value -> value.getIncomeSources().stream()
                        .flatMap(source -> source.niit().stream()).findFirst()
                        .map(receipt -> UIFormatters.money(receipt.tax()) + (receipt.boundedExclusions() == null ? ""
                                : " (modeled sources only)"))
                        .orElse("NIIT Not Modeled");
                row = addTextComparisonRow(grid,row,"Federal NIIT (included when modeled)",text.apply(year),getBaselineText(text));
                var note = new Label(scope.orElseThrow().disclosure());
                note.setWrapText(true);
                note.setMaxWidth(850);
                grid.add(note, 0, row++, 5, 1);
                var exclusions = boundedNiitScope(year).map(value -> "Current. " + value.annualDisclosure()).orElse("");
                if (baselineYear != null) {
                    exclusions += boundedNiitScope(baselineYear).map(value -> " Baseline. " + value.annualDisclosure()).orElse("");
                }
                var annualNote = new Label(exclusions.strip());
                annualNote.setWrapText(true);
                annualNote.setMaxWidth(850);
                grid.add(annualNote, 0, row++, 5, 1);
            } else if (year.getIncomeSources().stream().noneMatch(s -> s.niit().isPresent())
                    || baselineYear != null && baselineYear.getIncomeSources().stream().noneMatch(s -> s.niit().isPresent())) {
                java.util.function.Function<ProjectionYear,String> text = value -> value.getIncomeSources().stream().anyMatch(s -> s.niit().isPresent())
                        ? UIFormatters.money(niit.apply(value)) : "NIIT Not Modeled";
                row = addTextComparisonRow(grid,row,"Federal NIIT (included when modeled)",text.apply(year),getBaselineText(text));
            } else row = addMoneyComparisonRow(grid,row,"Federal NIIT (included in federal tax)",niit.apply(year),getBaselineValue(niit));
        }

        return row;
    }

    private static java.util.Optional<com.daviddunn.retirementplanner.domain.tax.BoundedNiitAuthority.Exclusions>
            boundedNiitScope(ProjectionYear year) {
        return year.getIncomeSources().stream().flatMap(source -> source.niit().stream())
                .map(com.daviddunn.retirementplanner.domain.tax.NetInvestmentIncomeTaxCalculation::boundedExclusions)
                .filter(java.util.Objects::nonNull).findFirst();
    }


    // ============================================================
    // Retirement Account Activity
    // ============================================================

    private int createRetirementActivityRows(
            GridPane grid,
            int row) {

        row =
                addSectionHeader(
                        grid,
                        row,
                        "Retirement Account Activity");

        row =
                addSubsectionHeader(
                        grid,
                        row,
                        "Roth Conversions");

        row = addMoneyComparisonRow(
                grid, row, "Requested Roth Conversion",
                year.getRequestedRothConversion(), null);
        row = addMoneyComparisonRow(
                grid, row, "Roth Conversion",
                year.getRothConversion(),
                getBaselineValue(ProjectionYear::getRothConversion));
        row = addMoneyComparisonRow(
                grid, row, "Roth Conversion Shortfall",
                year.getRothConversionShortfall(), null);
        row = addMoneyComparisonRow(
                grid, row, "Primary Roth Conversion",
                year.getPrimaryRothConversion(), null);
        if (year.getSocialSecurityResult().hasSpouse()) {
            row = addMoneyComparisonRow(
                    grid, row, "Spouse Roth Conversion",
                    year.getSpouseRothConversion(), null);
        }

        for (var receipt : year.getIncomeSources()) {
            if (receipt.kind() == com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.ROTH_CONVERSION
                    && receipt.account().isPresent() && receipt.destination().isPresent()) {
                var detail = new Label(com.daviddunn.retirementplanner.app.projection.RothConversionReporting.transfer(receipt)
                        + " | " + com.daviddunn.retirementplanner.ui.util.UIFormatters.money(receipt.grossAmount()));
                detail.setWrapText(true);
                detail.setMinWidth(0);
                detail.setMaxWidth(850);
                grid.add(detail, 0, row++, 5, 1);
            }
        }
        row = addSubsectionHeader(
                grid, row, "Required Minimum Distributions");

        row = addMoneyComparisonRow(
                grid, row, "Required Minimum Distribution",
                year.getRequiredMinimumDistribution(),
                getBaselineValue(
                        ProjectionYear::getRequiredMinimumDistribution));
        row = addMoneyComparisonRow(
                grid, row, "RMD Distributed Before Projection",
                year.getRmdDistributedBeforeProjection(),
                getBaselineValue(
                        ProjectionYear::getRmdDistributedBeforeProjection));
        row = addMoneyComparisonRow(
                grid, row, "RMD Distributed in Projection",
                year.getRmdDistributedInProjection(),
                getBaselineValue(
                        ProjectionYear::getRmdDistributedInProjection));

        return addMoneyComparisonRow(
                grid, row, "Excess RMD",
                year.getExcessRmd(),
                getBaselineValue(ProjectionYear::getExcessRmd));
    }


    // ============================================================
    // Taxes
    // ============================================================

    private int createTaxRows(
            GridPane grid,
            int row) {

        row =
                addSectionHeader(
                        grid,
                        row,
                        "Taxes");

        row = createFederalTaxRows(grid, row);
        row = createMichiganTaxRows(grid, row);

        row = addSubsectionHeader(
                grid, row, "Tax Summary");

        row = addMoneyComparisonRow(
                grid, row, "Total Income Tax",
                year.getTotalIncomeTax(),
                getBaselineValue(ProjectionYear::getTotalIncomeTax));

        return addPercentageComparisonRow(
                grid, row, "Combined Effective Tax Rate",
                year.getCombinedEffectiveTaxRate(),
                getBaselineValue(
                        ProjectionYear::getCombinedEffectiveTaxRate));
    }

    private int createFederalTaxRows(
            GridPane grid,
            int row) {

        row =
                addSubsectionHeader(
                        grid,
                        row,
                        "Federal");


        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Adjusted Gross Income",
                        year.getAdjustedGrossIncome(),
                        getBaselineValue(
                                ProjectionYear::
                                        getAdjustedGrossIncome));


        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Taxable Social Security",
                        year.getTaxableSocialSecurity(),
                        getBaselineValue(
                                ProjectionYear::
                                        getTaxableSocialSecurity));


        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Standard Deduction",
                        year.getFederalStandardDeduction(),
                        getBaselineValue(
                                ProjectionYear::
                                        getFederalStandardDeduction));


        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Federal Taxable Income",
                        year.getFederalTaxableIncome(),
                        getBaselineValue(
                                ProjectionYear::
                                        getFederalTaxableIncome));


        return addMoneyComparisonRow(
                grid,
                row,
                "Federal Income Tax",
                year.getFederalIncomeTax(),
                getBaselineValue(
                        ProjectionYear::
                                getFederalIncomeTax));
    }


    // ============================================================
    private int createMichiganTaxRows(
            GridPane grid,
            int row) {

        var arkansas = year.arkansasValidationTax().orElse(null);
        var baselineArkansas = baselineYear == null ? null : baselineYear.arkansasValidationTax().orElse(null);
        if (arkansas != null || baselineArkansas != null) {
            var displayed = arkansas != null ? arkansas : baselineArkansas;
            row = addSubsectionHeader(grid, row, displayed.restoredHistory() ? "Arkansas Retained History" : "Arkansas Planning Estimate");
            row = addMoneyComparisonRow(grid, row, "Arkansas State Income Tax", arkansas == null ? null : year.getStateIncomeTax(),
                    getBaselineValue(y -> y.arkansasValidationTax().isPresent() ? y.getStateIncomeTax() : null));
            row = addMoneyComparisonRow(grid, row, "Taxable Funding Income", arkansas == null ? null : arkansas.taxableFundingIncome(),
                    getBaselineValue(y -> y.arkansasValidationTax().map(t -> t.taxableFundingIncome()).orElse(null)));
            row = addMoneyComparisonRow(grid, row, "Arkansas Retirement Exclusion", arkansas == null ? null : arkansas.provenance().election().retirementExclusion(),
                    getBaselineValue(y -> y.arkansasValidationTax().map(t -> t.provenance().election().retirementExclusion()).orElse(null)));
            String election = arkansasSeniorElection(year);
            String baselineElection = getBaselineText(ProjectionYearDetailsPane::arkansasSeniorElection);
            if (election != null || baselineElection != null) {
                row = addTextComparisonRow(grid, row, "Arkansas 65 Special", election == null ? "—" : election, baselineElection);
            }
            row = addTextComparisonRow(grid, row, "Arkansas Tax Rules", java.util.Objects.toString(arkansasPolicy(year, "arkansas-income-tax-rules"), "—"),
                    getBaselineText(y -> arkansasPolicy(y, "arkansas-income-tax-rules")));
            row = addTextComparisonRow(grid, row, "Arkansas Funding Policy", java.util.Objects.toString(arkansasPolicy(year, "arkansas-tax-funding"), "—"),
                    getBaselineText(y -> arkansasPolicy(y, "arkansas-tax-funding")));
            String target = arkansasTargetPolicy(year);
            String baselineTarget = getBaselineText(ProjectionYearDetailsPane::arkansasTargetPolicy);
            if (target != null || baselineTarget != null) {
                row = addTextComparisonRow(grid, row, "Arkansas Roth Target Policy", target == null ? "—" : target, baselineTarget);
            }
            if (arkansas != null) return row;
        }
        if (year.stateLocalTaxesDisabled()) {
            return addMoneyComparisonRow(grid, row, "State and local income taxes: Disabled", year.getStateIncomeTax(),
                    getBaselineValue(ProjectionYear::getStateIncomeTax));
        }
        if (year.basicEstimatedStateTax().isPresent()) {
            return addMoneyComparisonRow(grid, row, "Estimated State Income Tax (Basic)", year.getStateIncomeTax(),
                    getBaselineValue(y -> y.basicEstimatedStateTax().isPresent() ? y.getStateIncomeTax() : null));
        }
        if (year.getStateTaxJurisdiction() != com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MI) {
            row = addSubsectionHeader(grid, row, year.getStateTaxJurisdiction().displayName());
            int taxRow = row;
            int nextRow = addMoneyComparisonRow(grid, row, year.getStateTaxJurisdiction().displayName() + " State Income Tax",
                    year.getStateIncomeTax(), getBaselineValue(y -> y.arkansasValidationTax().isPresent() ? null : y.getStateIncomeTax()));
            year.stateTaxCalculation().ifPresent(result -> {
                for (var node : grid.getChildren()) {
                    if (node instanceof javafx.scene.control.Label label
                            && java.util.Objects.equals(GridPane.getRowIndex(node), taxRow)) {
                        var tooltip = new javafx.scene.control.Tooltip(String.join("\n", result.limitations()));
                        if (result.jurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.IA
                                || result.jurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AZ
                                || result.jurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.NC
                                || result.jurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.KY
                || result.jurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.GA
                || result.jurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.VA
                || result.jurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.OK
                || result.jurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MS
                || result.jurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AL) {
                            tooltip.setWrapText(true);
                            tooltip.setMaxWidth(650);
                        }
                        label.setTooltip(tooltip);
                    }
                }
            });
            return nextRow;
        }

        row =
                addSubsectionHeader(
                        grid,
                        row,
                        "Michigan");


        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Retirement Income",
                        year.getMichiganRetirementIncome(),
                        getBaselineValue(
                                ProjectionYear::
                                        getMichiganRetirementIncome));


        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Retirement Deduction",
                        year.getMichiganRetirementDeduction(),
                        getBaselineValue(
                                ProjectionYear::
                                        getMichiganRetirementDeduction));


        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Michigan Taxable Income",
                        year.getMichiganTaxableIncome(),
                        getBaselineValue(
                                ProjectionYear::
                                        getMichiganTaxableIncome));


        return addMoneyComparisonRow(
                grid,
                row,
                "Michigan Income Tax",
                year.getMichiganIncomeTax(),
                getBaselineValue(y -> y.arkansasValidationTax().isPresent() ? null : y.getMichiganIncomeTax()));
    }


    // ============================================================
    // Medicare / IRMAA
    // ============================================================

    private int createMedicareRows(
            GridPane grid,
            int row) {

        row =
                addSectionHeader(
                        grid,
                        row,
                        "Medicare / IRMAA");


        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Modified Adjusted Gross Income",
                        year.getModifiedAdjustedGrossIncome(),
                        getBaselineValue(
                                ProjectionYear::
                                        getModifiedAdjustedGrossIncome));


        row =
                addTextComparisonRow(
                        grid,
                        row,
                        "IRMAA Bracket",
                        year.getIrmaaBracketDisplay(),
                        getBaselineText(
                                ProjectionYear::
                                        getIrmaaBracketDisplay));


        row =
                addSubsectionHeader(
                        grid,
                        row,
                        "Part B");

        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Monthly Part B Premium",
                        year.getMonthlyPartBPremium(),
                        getBaselineValue(
                                ProjectionYear::
                                        getMonthlyPartBPremium));


        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Annual Part B Premium",
                        year.getAnnualPartBPremium(),
                        getBaselineValue(
                                ProjectionYear::
                                        getAnnualPartBPremium));


        row =
                addSubsectionHeader(
                        grid,
                        row,
                        "Part D");

        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Monthly Part D Premium",
                        year.getMonthlyPartDPremium(),
                        getBaselineValue(
                                ProjectionYear::
                                        getMonthlyPartDPremium));


        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Annual Part D Premium",
                        year.getAnnualPartDPremium(),
                        getBaselineValue(
                                ProjectionYear::
                                        getAnnualPartDPremium));


        return addMoneyComparisonRow(
                grid,
                row,
                "Total Annual Medicare Premium",
                year.getAnnualMedicarePremium(),
                getBaselineValue(
                        ProjectionYear::
                                getAnnualMedicarePremium));
    }


    // ============================================================
    // Portfolio
    // ============================================================

    private int createPortfolioRows(
            GridPane grid,
            int row) {

        row = addSectionHeader(grid, row, "Portfolio");
        row = addSubsectionHeader(
                grid, row, "Portfolio Activity");

        row = addMoneyComparisonRow(
                grid, row, "Beginning Assets",
                year.getBeginningInvestableAssets(),
                getBaselineValue(
                        ProjectionYear::getBeginningInvestableAssets));
        row = addMoneyComparisonRow(
                grid, row, "Investment Growth",
                year.getInvestmentGrowth(),
                getBaselineValue(ProjectionYear::getInvestmentGrowth));
        row = addMoneyComparisonRow(
                grid, row, "Ending Assets",
                year.getEndingInvestableAssets(),
                getBaselineValue(
                        ProjectionYear::getEndingInvestableAssets));

        row = addSubsectionHeader(
                grid, row, "Ending Portfolio Composition");

        row = addMoneyComparisonRow(
                grid, row, "Tax-Deferred Accounts",
                getEndingBalanceByAssetType(
                        year, ProjectionAssetType.TAX_DEFERRED),
                getBaselineAccountBalanceByAssetType(
                        ProjectionAssetType.TAX_DEFERRED));
        row = addMoneyComparisonRow(
                grid, row, "Roth Accounts",
                getEndingBalanceByAssetType(
                        year, ProjectionAssetType.ROTH),
                getBaselineAccountBalanceByAssetType(
                        ProjectionAssetType.ROTH));
        row = addMoneyComparisonRow(
                grid, row, "Taxable Accounts",
                getEndingBalanceByTaxTreatment(
                        year, TaxTreatment.TAXABLE),
                getBaselineAccountBalanceByTaxTreatment(
                        TaxTreatment.TAXABLE));
        row = addMoneyComparisonRow(
                grid, row, "Cash Accounts",
                getEndingBalanceByTaxTreatment(
                        year, TaxTreatment.CASH),
                getBaselineAccountBalanceByTaxTreatment(
                        TaxTreatment.CASH));

        row = addSubsectionHeader(
                grid, row, "Retained Non-Qualified Assets");

        row = addMoneyComparisonRow(
                grid, row, "Beginning Retained Non-Qualified Assets",
                year.getBeginningRetainedNonQualifiedAssets(),
                getBaselineValue(
                        ProjectionYear::getBeginningRetainedNonQualifiedAssets));
        row = addMoneyComparisonRow(
                grid, row, "Growth on Retained Non-Qualified Assets",
                year.getRetainedNonQualifiedAssetGrowth(),
                getBaselineValue(
                        ProjectionYear::getRetainedNonQualifiedAssetGrowth));
        row = addMoneyComparisonRow(
                grid, row, "Retained Household Surplus",
                year.getRetainedHouseholdSurplus(),
                getBaselineValue(ProjectionYear::getRetainedHouseholdSurplus));

        row = addMoneyComparisonRow(
                grid, row, "Retained from Excess RMD",
                year.getRetainedFromExcessRmd(),
                getBaselineValue(ProjectionYear::getRetainedFromExcessRmd));

        row = addMoneyComparisonRow(
                grid, row, "Retained from Guaranteed Income",
                year.getRetainedFromGuaranteedIncome(),
                getBaselineValue(ProjectionYear::getRetainedFromGuaranteedIncome));

        var fundingSurplus = year.getRetainedFromTaxFundingSurplus();
        var baselineFundingSurplus = getBaselineValue(ProjectionYear::getRetainedFromTaxFundingSurplus);
        if (fundingSurplus.signum() > 0 || baselineFundingSurplus != null && baselineFundingSurplus.signum() > 0) {
            row = addMoneyComparisonRow(grid, row, "Retained from Tax-Funding Surplus",
                    fundingSurplus, baselineFundingSurplus);
        }

        row = addMoneyComparisonRow(
                grid, row, "New Excess RMD",
                year.getExcessRmd(),
                getBaselineValue(ProjectionYear::getExcessRmd));

        return addMoneyComparisonRow(
                grid, row, "Ending Retained Non-Qualified Assets",
                year.getEndingRetainedNonQualifiedAssets(),
                getBaselineValue(
                        ProjectionYear::getEndingRetainedNonQualifiedAssets));
    }


    // ============================================================
    // Estate & Net Worth
    // ============================================================

    private int createEstateRows(
            GridPane grid,
            int row) {

        row =
                addSectionHeader(
                        grid,
                        row,
                        "Estate & Net Worth");


        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Ending Investable Assets",
                        year.getEndingInvestableAssets(),
                        getBaselineValue(
                                ProjectionYear::
                                        getEndingInvestableAssets));


        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Non-Investable Assets",
                        nonInvestableAssetValue,
                        baselineNonInvestableAssetValue);


        BigDecimal totalNetWorth =
                year.getEndingInvestableAssets()
                        .add(
                                nonInvestableAssetValue);


        BigDecimal baselineTotalNetWorth =
                getBaselineTotalGrossEstate();

        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Total Net Worth",
                        totalNetWorth,
                        baselineTotalNetWorth);


        row =
                addMoneyComparisonRow(
                        grid,
                        row,
                        "Estimated Heir Tax",
                        year.getEstimatedHeirTax(),
                        getBaselineValue(
                                ProjectionYear::
                                        getEstimatedHeirTax));


        return addMoneyComparisonRow(
                grid,
                row,
                "Projected After-Tax Estate",
                year.getAfterTaxEstateValue(),
                getBaselineValue(
                        ProjectionYear::
                                getAfterTaxEstateValue));
    }


    // ============================================================
    // Comparison Rows
    // ============================================================

    private int addMoneyComparisonRow(
            GridPane grid,
            int row,
            String description,
            BigDecimal current,
            BigDecimal baseline) {

        addDescription(
                grid,
                description,
                row);


        addRightAligned(
                grid,
                current == null ? "—" : UIFormatters.money(current),
                1,
                row);


        /*
         * No baseline exists.
         *
         * Do not treat this as zero.
         */
        if (baseline == null || current == null) {

            addRightAligned(
                    grid,
                    baseline == null ? "—" : UIFormatters.money(baseline),
                    2,
                    row);

            addDifferenceAligned(
                    grid,
                    "—",
                    null,
                    3,
                    row);

            addDifferenceAligned(
                    grid,
                    "—",
                    null,
                    4,
                    row);

            return row + 1;
        }


        BigDecimal difference =
                current.subtract(
                        baseline);


        addRightAligned(
                grid,
                UIFormatters.money(
                        baseline),
                2,
                row);


        addDifferenceAligned(
                grid,
                formatMoneyDifference(
                        difference),
                difference,
                3,
                row);


        addDifferenceAligned(
                grid,
                formatPercentDifference(
                        baseline,
                        difference),
                difference,
                4,
                row);


        return row + 1;
    }


    private int addPercentageComparisonRow(
            GridPane grid,
            int row,
            String description,
            BigDecimal current,
            BigDecimal baseline) {

        addDescription(
                grid,
                description,
                row);


        addRightAligned(
                grid,
                UIFormatters.percent(
                        current),
                1,
                row);


        if (baseline == null) {

            addRightAligned(
                    grid,
                    "—",
                    2,
                    row);

            addDifferenceAligned(
                    grid,
                    "—",
                    null,
                    3,
                    row);

            addDifferenceAligned(
                    grid,
                    "—",
                    null,
                    4,
                    row);

            return row + 1;
        }


        BigDecimal difference =
                current.subtract(
                        baseline);


        addRightAligned(
                grid,
                UIFormatters.percent(
                        baseline),
                2,
                row);


        /*
         * Effective tax rate is shown as a
         * percentage-point difference.
         */
        addDifferenceAligned(
                grid,
                formatPercentagePointDifference(
                        difference),
                difference,
                3,
                row);


        /*
         * We don't show a relative percentage
         * change for a percentage metric.
         */
        addDifferenceAligned(
                grid,
                "—",
                null,
                4,
                row);


        return row + 1;
    }


    private static String arkansasPolicy(ProjectionYear year, String key) {
        return year.arkansasValidationTax().map(tax -> tax.versions().get(key)).orElse(null);
    }

    private static String arkansasTargetPolicy(ProjectionYear year) {
        return year.arkansasValidationTax().filter(tax -> tax.targetMetrics().isPresent())
                .map(tax -> tax.versions().get("arkansas-roth-target")).orElse(null);
    }

    private static String arkansasSeniorElection(ProjectionYear year) {
        return year.arkansasValidationTax().map(tax -> tax.provenance().election().recipients().stream()
                .filter(recipient -> recipient.senior())
                .map(recipient -> recipient.owner() + ": " + (recipient.claimRetirementPool() ? "Retirement pool" : "65 Special"))
                .collect(java.util.stream.Collectors.joining(", ")))
                .filter(text -> !text.isEmpty()).orElse(null);
    }

    private int addTextComparisonRow(
            GridPane grid,
            int row,
            String description,
            String current,
            String baseline) {

        addDescription(
                grid,
                description,
                row);


        addRightAligned(
                grid,
                current,
                1,
                row);


        addRightAligned(
                grid,
                baseline == null
                        ? "—"
                        : baseline,
                2,
                row);


        addDifferenceAligned(
                grid,
                "—",
                null,
                3,
                row);


        addDifferenceAligned(
                grid,
                "—",
                null,
                4,
                row);


        return row + 1;
    }


    private void addDescription(
            GridPane grid,
            String description,
            int row) {

        grid.add(
                new Label(description),
                0,
                row);
    }


    private void addRightAligned(
            GridPane grid,
            String text,
            int column,
            int row) {

        Label label =
                new Label(text);

        GridPane.setHalignment(
                label,
                HPos.RIGHT);

        grid.add(
                label,
                column,
                row);
    }


    private void addDifferenceAligned(
            GridPane grid,
            String text,
            BigDecimal difference,
            int column,
            int row) {

        Label label =
                createDifferenceLabel(
                        text,
                        difference);

        GridPane.setHalignment(
                label,
                HPos.RIGHT);

        grid.add(
                label,
                column,
                row);
    }


    private Label createDifferenceLabel(
            String text,
            BigDecimal difference) {

        if (differentCalculationModes()) {
            text = "\u2014";
            difference = null;
        }

        Label label =
                new Label(text);


        if (difference == null) {

            label.setStyle(
                    "-fx-text-fill: -fx-text-base-color;");

            return label;
        }


        int comparison =
                difference.compareTo(
                        BigDecimal.ZERO);


        if (comparison > 0) {
            label.getStyleClass().add("comparison-positive");
            label.setStyle("-fx-font-weight: bold;");

        } else if (comparison < 0) {

            label.getStyleClass().add("comparison-negative");
            label.setStyle("-fx-font-weight: bold;");

        } else {

            label.setStyle(
                    "-fx-text-fill: -fx-text-base-color; " +
                            "-fx-font-weight: bold;");
        }


        return label;
    }


    private int addSectionHeader(
            GridPane grid,
            int row,
            String title) {

        Label label =
                new Label(title);

        label.setStyle(
                "-fx-text-fill: #2563eb; " +
                        "-fx-font-size: 14px; " +
                        "-fx-font-weight: bold;");


        grid.add(
                label,
                0,
                row,
                5,
                1);


        return row + 1;
    }


    private int addSubsectionHeader(
            GridPane grid,
            int row,
            String title) {

        Label label =
                new Label(title);

        label.setStyle(
                "-fx-text-fill: -fx-text-base-color; " +
                        "-fx-font-size: 12px; " +
                        "-fx-font-weight: bold;");

        GridPane.setMargin(
                label,
                new Insets(
                        8,
                        0,
                        0,
                        10));

        grid.add(
                label,
                0,
                row,
                5,
                1);

        return row + 1;
    }


    // ============================================================
    // Baseline Helpers
    // ============================================================

    private boolean differentCalculationModes() {
        return year != null && baselineYear != null
                && com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.completedMode(year.getIncomeSources())
                    != com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.completedMode(baselineYear.getIncomeSources());
    }

    private BigDecimal getBaselineValue(
            Function<
                    ProjectionYear,
                    BigDecimal> getter) {

        if (baselineYear == null) {
            return null;
        }

        return getter.apply(
                baselineYear);
    }


    private String getBaselineText(
            Function<
                    ProjectionYear,
                    String> getter) {

        if (baselineYear == null) {
            return null;
        }

        return getter.apply(
                baselineYear);
    }


    private BigDecimal
    getBaselineAccountBalanceByAssetType(
            ProjectionAssetType assetType) {

        if (baselineYear == null) {
            return null;
        }

        return getEndingBalanceByAssetType(
                baselineYear,
                assetType);
    }


    private BigDecimal
    getBaselineAccountBalanceByTaxTreatment(
            TaxTreatment taxTreatment) {

        if (baselineYear == null) {
            return null;
        }

        return getEndingBalanceByTaxTreatment(
                baselineYear,
                taxTreatment);
    }


    private BigDecimal
    getBaselineTotalGrossEstate() {

        if (baselineYear == null
                || baselineNonInvestableAssetValue
                == null) {

            return null;
        }

        return baselineYear
                .getEndingInvestableAssets()
                .add(
                        baselineNonInvestableAssetValue);
    }


    // ============================================================
    // Formatting
    // ============================================================

    private String formatMoneyDifference(
            BigDecimal difference) {

        if (difference.compareTo(
                BigDecimal.ZERO) > 0) {

            return "+"
                    + UIFormatters.money(
                    difference);
        }

        return UIFormatters.money(
                difference);
    }


    private String formatPercentDifference(
            BigDecimal baseline,
            BigDecimal difference) {

        if (baseline.compareTo(
                BigDecimal.ZERO) == 0) {

            return "—";
        }


        BigDecimal percent =
                difference
                        .divide(
                                baseline,
                                6,
                                RoundingMode.HALF_UP)
                        .multiply(
                                BigDecimal.valueOf(100));


        String sign =
                percent.compareTo(
                        BigDecimal.ZERO) > 0
                        ? "+"
                        : "";


        return sign
                + percent
                .setScale(
                        1,
                        RoundingMode.HALF_UP)
                .toPlainString()
                + "%";
    }


    private String
    formatPercentagePointDifference(
            BigDecimal difference) {

        String sign =
                difference.compareTo(
                        BigDecimal.ZERO) > 0
                        ? "+"
                        : "";


        return sign
                + UIFormatters.percent(
                difference);
    }


    // ============================================================
    // Title
    // ============================================================

    private Label createTitle(
            ProjectionYear year) {

        Label label =
                new Label(
                        "Projection Summary - "
                                + year.getCalendarYear()
                                + " (Age "
                                + year.getPrimaryPersonAge()
                                + ")");


        label.setStyle(
                "-fx-font-size:18px; " +
                        "-fx-font-weight:bold;");


        return label;
    }


    // ============================================================
    // Account Balance Helpers
    // ============================================================

    private BigDecimal getEndingBalanceByAssetType(
            ProjectionYear year,
            ProjectionAssetType assetType) {

        return year
                .getEndingAccountSnapshots()
                .stream()
                .filter(snapshot ->
                        snapshot.getAccount()
                                .getProjectionAssetType()
                                == assetType)
                .map(
                        ProjectedAccountSnapshot::
                                getEndingBalance)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add);
    }


    private BigDecimal getEndingBalanceByTaxTreatment(
            ProjectionYear year,
            TaxTreatment taxTreatment) {

        return year
                .getEndingAccountSnapshots()
                .stream()
                .filter(snapshot ->
                        snapshot
                                .getAccount()
                                .getTaxTreatment()
                                == taxTreatment)
                .map(
                        ProjectedAccountSnapshot::
                                getEndingBalance)
                .reduce(
                        BigDecimal.ZERO,
                        BigDecimal::add);
    }
}
