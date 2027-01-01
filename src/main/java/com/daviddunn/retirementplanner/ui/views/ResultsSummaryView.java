package com.daviddunn.retirementplanner.ui.views;

import com.daviddunn.retirementplanner.domain.model.ArkansasLowIncomePolicy;

import com.daviddunn.retirementplanner.ui.controls.InputHelp;
import com.daviddunn.retirementplanner.ui.controls.RequiredFieldSupport;
import com.daviddunn.retirementplanner.ui.help.PlanningInputHelp;
import com.daviddunn.retirementplanner.ui.help.RothInputHelp;
import com.daviddunn.retirementplanner.app.export.ProjectionPdfExporter;
import com.daviddunn.retirementplanner.domain.model.DeathScenario;
import com.daviddunn.retirementplanner.domain.model.DeathScenarioAssumptions;
import com.daviddunn.retirementplanner.domain.model.EconomicAssumptions;
import com.daviddunn.retirementplanner.domain.model.PlanningAssumptions;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.noninvestable.NonInvestableAssetProjection;
import com.daviddunn.retirementplanner.domain.projection.Projection;
import com.daviddunn.retirementplanner.domain.projection.ProjectionAssetType;
import com.daviddunn.retirementplanner.domain.projection.ProjectionYear;
import com.daviddunn.retirementplanner.domain.projection.ProjectedAccountSnapshot;
import com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency;
import com.daviddunn.retirementplanner.domain.roth.RothConversionRequest;
import com.daviddunn.retirementplanner.domain.roth.RothConversionStopRule;
import com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy;
import com.daviddunn.retirementplanner.app.export.ProjectionCsvExporter;
import com.daviddunn.retirementplanner.domain.income.SocialSecurityIncome;
import com.daviddunn.retirementplanner.domain.income.SocialSecurityBenefitCalculator;
import com.daviddunn.retirementplanner.domain.income.SocialSecurityBenefitStartDateCalculator;
import com.daviddunn.retirementplanner.domain.model.Person;
import com.daviddunn.retirementplanner.ui.util.UIFormatters;
import com.daviddunn.retirementplanner.ui.help.HelpText;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import com.daviddunn.retirementplanner.domain.baseline.ProjectionComparison;
import com.daviddunn.retirementplanner.domain.breakeven.BreakEvenAnalysisResult;
import com.daviddunn.retirementplanner.ui.breakeven.BreakEvenAnalysisDialog;

import javafx.geometry.HPos;
import javafx.scene.Node;
import javafx.scene.layout.*;
import javafx.util.converter.NumberStringConverter;
import org.kordamp.ikonli.javafx.FontIcon;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.binding.BooleanBinding;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.util.StringConverter;

import java.io.IOException;
import com.daviddunn.retirementplanner.ui.summary.ProjectionYearDetailsRequest;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Predicate;
import javafx.stage.FileChooser;
import javafx.stage.Window;
import com.daviddunn.retirementplanner.ui.pdf.PdfExportChoice;
import com.daviddunn.retirementplanner.ui.pdf.PdfExportWorkflowCoordinator;
import com.daviddunn.retirementplanner.ui.pdf.PdfExportWorkflowFactory;
import com.daviddunn.retirementplanner.app.export.ProjectionPdfReport;
import com.daviddunn.retirementplanner.app.socialsecurity.RetirementPlanScenarioCopyService;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import java.util.concurrent.atomic.AtomicReference;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;

public class ResultsSummaryView extends BorderPane {

    private final ApplicationController controller;
    private final List<RequiredFieldSupport.Attachment> requiredFieldAttachments = new ArrayList<>();
    private final List<RequiredFieldSupport.Attachment> socialSecurityRequiredAttachments = new ArrayList<>();
    private final SimpleBooleanProperty couplePlan = new SimpleBooleanProperty();

    private final TextField investmentReturnField =
            new TextField();

    private final TextField inflationField =
            new TextField();

    private final Button applyEconomicButton =
            new Button("Apply Economic Assumptions");

    private final Button applyRothButton =
            new Button("Apply Roth Conversion");
    private final Label rothAvailabilityLabel = new Label();
    private RetirementPlan rothDraftOwner;
    private RothConversionRequest rothLoadedRequest;
    private List<Object> rothLoadedFields;

    private final Button applyDeathButton =
            new Button("Apply Planning Horizon");

    private final Button applySocialSecurityButton =
            new Button("Apply Social Security");

    private final CheckBox rothEnabledCheckBox =
            new CheckBox();

    private final com.daviddunn.retirementplanner.ui.controls.PendingRothSchedulingView pendingRothSchedule =
            new com.daviddunn.retirementplanner.ui.controls.PendingRothSchedulingView();
    private final TextField rothStartYearField =
            new TextField();

    private final TextField rothAmountField =
            new TextField();

    private final Label rothAmountLabel =
            new Label("Amount");

    private final TextField rothTargetTaxableIncomeField =
            new TextField();

    private final Label rothTargetTaxableIncomeLabel =
            new Label("Target Taxable Income");

    private final ComboBox<RothConversionFrequency>
            rothFrequencyComboBox =
            new ComboBox<>();

    private final ComboBox<RothConversionStopRule>
            rothStopRuleComboBox =
            new ComboBox<>();

    private final ComboBox<RothConversionStrategy>
            rothStrategyComboBox =
            new ComboBox<>();

    private final VBox socialSecurityContainer =
            new VBox(8);

    private final List<SocialSecurityRow>
            socialSecurityRows =
            new ArrayList<>();

    private final ComboBox<String> deathScenarioComboBox =
            new ComboBox<>();

    private final TextField projectionLengthField = new TextField();
    private final Label calculationModeDisclosure = new Label();
    private final Label inheritancePlanningNotice = new Label();
    private final Label appliedRothSchedule = new Label();
    private final Label planningHorizonValue = new Label();
    private final Label socialSecurityReductionDisclosure = new Label();

    private final TextField deathYearField =
            new TextField();
    private final Label survivorAgeLabel = new Label("Survivor Benefit Claiming Age");

    private final ComboBox<Integer> survivorAgeComboBox =
            new ComboBox<>();

    private TableView<ProjectionYear> projectionTable =
            new TableView<>();

    private ProjectionComparison currentBaselineComparison;

    private final Label projectionRangeLabel =
            new Label();
    private final Label arkansasPolicyNotice = new Label();

    private final Label endingAssetsValue =
            createMetricValueLabel();

    private final Label peakAssetsValue =
            createMetricValueLabel();

    private final Label estateValue =
            createMetricValueLabel();

    private final Label effectiveTaxRateValue =
            createMetricValueLabel();

    private final Label endingAssetsDetail =
            new Label();

    private final Label peakAssetsDetail =
            new Label();

    private final Label estateDetail =
            new Label();

    private final Label taxRateDetail =
            new Label();

    private final Label nonInvestableAssetsValue =
            createMetricValueLabel();

    private final Label netWorthValue =
            createMetricValueLabel();

    private final Label nonInvestableAssetsDetail =
            new Label();

    private final Label netWorthDetail =
            new Label();

    private final com.daviddunn.retirementplanner.ui.charts.ProjectionChartView projectionChart = new com.daviddunn.retirementplanner.ui.charts.ProjectionChartView();

    private Consumer<PlanningAssumptions>
            economicAssumptionsHandler;

    private Consumer<PlanningAssumptions>
            deathScenarioHandler;

    private RetirementPlan currentPlan;

    private Consumer<RothConversionRequest>
            rothConversionHandler;

    private Predicate<RothConversionRequest>
            rothConversionTransactionHandler;

    private Consumer<List<SocialSecurityUpdate>>
            socialSecurityHandler;

    private List<ProjectionYear> detailsYears = List.of();

    private Consumer<ProjectionYearDetailsRequest>
            yearDoubleClickHandler;

    private List<NonInvestableAssetProjection>
            nonInvestableAssetProjections =
            List.of();

    private final ProjectionCsvExporter projectionCsvExporter =
            new ProjectionCsvExporter();

    private com.daviddunn.retirementplanner.ui.charts.ProjectionChartModel pdfChartModel =
            com.daviddunn.retirementplanner.ui.charts.ProjectionChartModel.empty();
    private BigDecimal pdfAverageTaxRate = BigDecimal.ZERO;
    private BigDecimal pdfHeirValue = BigDecimal.ZERO;
    private ProjectionComparison pdfBaselineComparison;

    /** Prepared export values; independent of chart selection, viewport and hover state. */
    public com.daviddunn.retirementplanner.app.export.ProjectionPdfReport prepareProjectionPdfReport() {
        String name = controller.getCurrentFile() == null ? "Unsaved retirement plan"
                : controller.getCurrentFile().getFileName().toString();
        return new com.daviddunn.retirementplanner.app.export.ProjectionPdfReport(
                name, pdfChartModel, pdfAverageTaxRate, pdfHeirValue, pdfBaselineComparison,
                frozenInheritanceDisclosure(currentProjection), displayedSnapshot == null
                        ? "" : displayedSnapshot.taxableSurvivorshipDisclosure(),
                displayedSnapshot != null && displayedSnapshot.independentTaxPolicy()
                        ? displayedSnapshot.independentTaxDisclosure() + " | " + displayedSnapshot.provenance()
                                + " | Projection " + displayedSnapshot.id() + " | Source " + displayedSnapshot.sourcePlanId()
                        : "", displayedSnapshot == null ? "" : displayedSnapshot.rothConversionDisclosure());
    }

    private final PdfExportWorkflowCoordinator<ProjectionPdfExportCapture> projectionPdfWorkflow =
            createProjectionPdfWorkflow();

    private Projection currentProjection;
    private com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot displayedSnapshot;

    private VBox baselineComparisonBox;
    private final VBox comparisonModeNotice = new VBox(6);
    private final Label comparisonModeText = new Label();
    private final Button calculateCommonMode = new Button("Run Comparison Using Current Calculation Mode");
    private final Button breakEvenButton = new Button("Break-Even Analysis");
    private final Button baselineDetailsButton = new Button("View Baseline Details");
    private final Button swapProjectionsButton = new Button("Swap Current and Baseline");
    private Runnable swapProjectionsHandler = () -> { };
    public void setOnSwapProjections(Runnable handler) { swapProjectionsHandler = Objects.requireNonNull(handler); }
    private Consumer<com.daviddunn.retirementplanner.app.baseline.BaselineDetailsSession> baselineDetailsHandler;
    public void setOnBaselineDetails(Consumer<com.daviddunn.retirementplanner.app.baseline.BaselineDetailsSession> handler) {
        baselineDetailsHandler = handler;
    }
    private BreakEvenAnalysisResult breakEvenAnalysis;
    private Consumer<BreakEvenAnalysisResult> breakEvenHandler;

    public void setOnBreakEvenAnalysis(Consumer<BreakEvenAnalysisResult> handler) {
        breakEvenHandler = handler;
    }

    private final Label baselineComparisonYear =
            new Label();

    private final Label growthBaselineLabel =
            new Label();

    private final Label growthCurrentLabel =
            new Label();

    private final Label growthChangeLabel =
            new Label();

    private final Label incomeBaselineLabel =
            new Label();

    private final Label incomeCurrentLabel =
            new Label();

    private final Label incomeChangeLabel =
            new Label();

    private final Label totalTaxesBaselineLabel =
            new Label();

    private final Label totalTaxesCurrentLabel =
            new Label();

    private final Label totalTaxesChangeLabel =
            new Label();

    private final Label peakTaxBaselineLabel =
            new Label();

    private final Label peakTaxCurrentLabel =
            new Label();

    private final Label peakTaxChangeLabel =
            new Label();

    private final Label investableBaselineLabel =
            new Label("—");

    private final Label investableCurrentLabel =
            new Label("—");

    private final Label investableChangeLabel =
            new Label("—");

    private final Label nonInvestableBaselineLabel =
            new Label("—");

    private final Label nonInvestableCurrentLabel =
            new Label("—");

    private final Label nonInvestableChangeLabel =
            new Label("—");

    private final Label netWorthBaselineLabel =
            new Label("—");

    private final Label netWorthCurrentLabel =
            new Label("—");

    private final Label netWorthChangeLabel =
            new Label("—");

    private final Label estateBaselineLabel =
            new Label("—");

    private final Label estateCurrentLabel =
            new Label("—");

    private final Label estateChangeLabel =
            new Label("—");

    private final Label taxBaselineLabel =
            new Label("—");

    private final Label taxCurrentLabel =
            new Label("—");

    private final Label taxChangeLabel =
            new Label("—");

    private final Label investablePercentLabel =
            new Label();

    private final Label nonInvestablePercentLabel =
            new Label();

    private final Label netWorthPercentLabel =
            new Label();

    private final Label estatePercentLabel =
            new Label();

    public ResultsSummaryView(
            ApplicationController controller) {

        this.controller =
                Objects.requireNonNull(
                        controller);



        projectionTable =
                new TableView<>();

        projectionTable.setFixedCellSize(30);

        projectionTable.setColumnResizePolicy(
                TableView
                        .CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);

        /*
         * Root styling is now handled by
         * results-summary.css.
         */
        getStyleClass().add(
                "results-summary");

        getStylesheets().add(
                Objects.requireNonNull(
                                getClass()
                                        .getResource(
                                                "/css/results-summary.css"))
                        .toExternalForm());

        setPadding(
                new Insets(12));

        investmentReturnField.setPrefWidth(90);
        inflationField.setPrefWidth(90);

        investmentReturnField.setAlignment(
                Pos.CENTER_RIGHT);

        inflationField.setAlignment(
                Pos.CENTER_RIGHT);

        InputHelp.install(investmentReturnField, HelpText.INVESTMENT_RETURN);
        InputHelp.install(inflationField, HelpText.GENERAL_INFLATION);
        InputHelp.install(rothEnabledCheckBox, RothInputHelp.ENABLE);
        InputHelp.install(rothStrategyComboBox, RothInputHelp.STRATEGY);
        InputHelp.install(rothStartYearField, RothInputHelp.YEAR);
        InputHelp.install(rothAmountField, RothInputHelp.AMOUNT);
        InputHelp.install(rothTargetTaxableIncomeField, RothInputHelp.TARGET);
        InputHelp.install(rothFrequencyComboBox, RothInputHelp.FREQUENCY);
        InputHelp.install(rothStopRuleComboBox, RothInputHelp.STOP);
        rothStopRuleComboBox.setPromptText("Legacy unspecified (no RMD stop)");
        InputHelp.install(deathScenarioComboBox, PlanningInputHelp.DEATH_SCENARIO);
        InputHelp.install(deathYearField, PlanningInputHelp.DEATH_YEAR);
        configurePlaceholderControls();
        deathYearField.textProperty().addListener((observable, oldValue, newValue) -> updateSurvivorAgeChoices());

        deathScenarioComboBox
                .valueProperty()
                .addListener(
                        (observable, oldValue, newValue) ->
                                updateDeathScenarioControls());

        baselineComparisonBox =
                createBaselineComparisonSection();

        baselineComparisonBox.setVisible(false);
        baselineComparisonBox.setManaged(false);

        projectionTable.setPlaceholder(
                new Label(
                        "No projection available."));

        projectionTable.getStyleClass().add(
                "projection-table");

        projectionTable.setPrefHeight(430);
        projectionTable.setMinHeight(350);
        projectionTable.setMaxHeight(500);

        /*
         * Preserve the existing double-click behavior.
         */
        projectionTable.setRowFactory(tv -> {

            TableRow<ProjectionYear> row =
                    new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2
                        && !row.isEmpty()
                        && yearDoubleClickHandler != null) {

                    yearDoubleClickHandler.accept(
                            new ProjectionYearDetailsRequest(
                                    detailsYears,
                                    row.getItem(),
                                    nonInvestableAssetProjections,
                                    yearDetailsDisclosure()));
                }
            });

            return row;
        });

        createProjectionColumns();
        if (!projectionTable
                .getItems()
                .isEmpty()) {

            projectionTable
                    .getSelectionModel()
                    .select(0);
        }

        applyEconomicButton.setOnAction(
                event -> applyEconomicAssumptions());

        applyRothButton.setOnAction(
                event -> applyRothConversion());

        applyDeathButton.setOnAction(
                event -> applyDeathScenario());

        applySocialSecurityButton.setOnAction(
                event -> applySocialSecurity());

        /*
         * Apply button styling.
         *
         * Behavior remains unchanged.
         */
        applyEconomicButton.getStyleClass().addAll(
                "apply-button",
                "apply-economic");

        applyRothButton.getStyleClass().addAll(
                "apply-button",
                "apply-roth");

        applyDeathButton.getStyleClass().addAll(
                "apply-button",
                "apply-death");

        applySocialSecurityButton.getStyleClass().add(
                "apply-button");

        setTop(
                createHeader());

        ScrollPane resultsScroll = new ScrollPane(createMainContent());
        resultsScroll.setFitToWidth(true);
        resultsScroll.setId("results-content-scroll");
        setCenter(resultsScroll);

        VBox assumptionsPanel =
                createAssumptionPanel();

        setRight(
                assumptionsPanel);

        BorderPane.setMargin(
                assumptionsPanel,
                new Insets(
                        0,
                        0,
                        0,
                        12));

        BorderPane.setAlignment(
                assumptionsPanel,
                Pos.TOP_LEFT);
    }


//    public void setBaselineComparison(
//            ProjectionComparison comparison) {
//
//        this.currentBaselineComparison =
//                comparison;
//
//        updateBaselineComparisonView();
//    }

    private void applyDeathScenario() {

        if (currentPlan == null
                || deathScenarioHandler == null) {

            return;
        }

        try {

            String selectedScenario =
                    deathScenarioComboBox.getValue();

            if (selectedScenario == null) {
                return;
            }

            DeathScenario deathScenario =
                    parseDeathScenario(
                            selectedScenario);

            PlanningAssumptions current =
                    currentPlan
                            .getPlanningAssumptions();

            DeathScenarioAssumptions existing =
                    current
                            .getDeathScenarioAssumptions();

            Integer deathYear = null;

            Integer survivorClaimingAge = null;

            if (deathScenario
                    != DeathScenario.BOTH_SURVIVE) {

                deathYear =
                        Integer.parseInt(
                                deathYearField
                                        .getText()
                                        .trim());

                survivorClaimingAge =
                        survivorAgeComboBox
                                .getValue();

                if (survivorClaimingAge == null) {

                    throw new IllegalArgumentException(
                            "Survivor Benefit Claiming Age is required.");
                }
                if (!com.daviddunn.retirementplanner.domain.income.SurvivorBenefitClaimingPolicy
                        .choices(currentPlan.getHousehold(), deathScenario, deathYear).ages().contains(survivorClaimingAge)) {
                    throw new IllegalArgumentException("Choose a valid Survivor Benefit Claiming Age for the death scenario and year.");
                }
            }

            DeathScenarioAssumptions updatedDeath =
                    new DeathScenarioAssumptions(
                            deathScenario,
                            deathYear,
                            survivorClaimingAge,
                            existing
                                    .getPostDeathExpenseFactor());

            PlanningAssumptions updated =
                    new PlanningAssumptions(
                            current
                                    .getEconomicAssumptions(),
                            current
                                    .getTaxAssumptions(),
                            current
                                    .getWithdrawalAssumptions(),
                            updatedDeath,
                            Integer.parseInt(projectionLengthField.getText().trim()),
                            current
                                    .getProjectionStartDate(), current.getStateTaxAssumptions());

            deathScenarioHandler.accept(
                    updated);

        } catch (Exception ex) {

            showError(
                    "Please enter valid planning horizon values (projection years must be a positive whole number).");
        }
    }


    private void updateDeathScenarioControls() {

        boolean bothSurvive =
                "Both Survive".equals(
                        deathScenarioComboBox.getValue());

        deathYearField.setDisable(
                bothSurvive);

        survivorAgeComboBox.setDisable(
                bothSurvive);

        if (bothSurvive) {

            deathYearField.clear();

            survivorAgeComboBox
                    .getSelectionModel()
                    .clearSelection();
        }

        /*
         * Both Survive is a valid change and must be
         * apply-able.
         */
        applyDeathButton.setDisable(
                deathScenarioComboBox.getValue() == null);
        updateSurvivorAgeChoices();
    }

    private void updateSurvivorAgeChoices() {
        String selected = deathScenarioComboBox.getValue();
        SurvivorBenefitClaimingControls.update(currentPlan,
                selected == null ? null : parseDeathScenario(selected), deathYearField.getText(),
                survivorAgeComboBox, survivorAgeLabel);
    }


    private DeathScenario parseDeathScenario(
            String value) {

        return switch (value) {

            case "Primary Dies" ->
                    DeathScenario.PRIMARY_DIES;

            case "Spouse Dies" ->
                    DeathScenario.SPOUSE_DIES;

            case "Both Survive" ->
                    DeathScenario.BOTH_SURVIVE;

            default ->
                    throw new IllegalArgumentException(
                            "Unknown death scenario: "
                                    + value);
        };
    }


    private void configurePlaceholderControls() {

        /*
         * Roth strategy options.
         */
        rothStrategyComboBox
                .getItems()
                .addAll(
                        RothConversionStrategy.FIXED_AMOUNT,
                        RothConversionStrategy.FILL_12_PERCENT_BRACKET,
                        RothConversionStrategy.FILL_22_PERCENT_BRACKET,
                        RothConversionStrategy.FILL_24_PERCENT_BRACKET,
                        RothConversionStrategy
                                .CUSTOM_TAXABLE_INCOME_TARGET);

        /*
         * User-friendly strategy labels.
         */
        rothStrategyComboBox.setConverter(
                new StringConverter<>() {

                    @Override
                    public String toString(
                            RothConversionStrategy strategy) {

                        if (strategy == null) {
                            return "";
                        }

                        return switch (strategy) {

                            case FIXED_AMOUNT ->
                                    "Fixed Amount";

                            case FILL_12_PERCENT_BRACKET ->
                                    "Fill 12% Bracket";

                            case FILL_22_PERCENT_BRACKET ->
                                    "Fill 22% Bracket";

                            case FILL_24_PERCENT_BRACKET ->
                                    "Fill 24% Bracket";

                            case CUSTOM_TAXABLE_INCOME_TARGET ->
                                    "Custom Taxable Income Target";
                        };
                    }

                    @Override
                    public RothConversionStrategy fromString(
                            String value) {

                        return switch (value) {

                            case "Fixed Amount" ->
                                    RothConversionStrategy
                                            .FIXED_AMOUNT;

                            case "Fill 12% Bracket" ->
                                    RothConversionStrategy
                                            .FILL_12_PERCENT_BRACKET;

                            case "Fill 22% Bracket" ->
                                    RothConversionStrategy
                                            .FILL_22_PERCENT_BRACKET;

                            case "Fill 24% Bracket" ->
                                    RothConversionStrategy
                                            .FILL_24_PERCENT_BRACKET;

                            case "Custom Taxable Income Target" ->
                                    RothConversionStrategy
                                            .CUSTOM_TAXABLE_INCOME_TARGET;

                            default ->
                                    null;
                        };
                    }
                });

        rothFrequencyComboBox
                .getItems()
                .addAll(
                        RothConversionFrequency.values());

        rothStopRuleComboBox
                .getItems()
                .addAll(
                        RothConversionStopRule.values());

        rothEnabledCheckBox.setSelected(false);

        rothStrategyComboBox
                .getSelectionModel()
                .select(
                        RothConversionStrategy.FIXED_AMOUNT);

        rothFrequencyComboBox
                .getSelectionModel()
                .selectFirst();

        rothStopRuleComboBox
                .getSelectionModel()
                .selectFirst();

        rothStartYearField.setPromptText(
                "YYYY");

        rothAmountField.setPromptText(
                "Amount");

        rothTargetTaxableIncomeField.setPromptText(
                "Target Taxable Income");

        applyRothButton.setOnAction(
                event -> applyRothConversion());

        updateRothControls();

        /*
         * Death scenario values.
         */
        deathScenarioComboBox
                .getItems()
                .addAll(
                        "Both Survive",
                        "Primary Dies",
                        "Spouse Dies");

        deathScenarioComboBox
                .getSelectionModel()
                .selectFirst();

        deathYearField.setPromptText(
                "YYYY");

        survivorAgeComboBox.setPromptText(
                "Age");

        applyDeathButton.setDisable(
                true);

        updateDeathScenarioControls();
    }


    private void updateRothControls() {

        var availability = com.daviddunn.retirementplanner.domain.roth.RothConversionConfiguration.assess(currentPlan);
        rothAvailabilityLabel.setText(availability.guidance());
        pendingRothSchedule.refreshAdmission(currentPlan);
        boolean versioned = pendingRothSchedule.selected();
        boolean savedEnabled = currentPlan != null && currentPlan.getRothConversionRequest() != null
                && currentPlan.getRothConversionRequest().isEnabled();
        rothEnabledCheckBox.setDisable(!savedEnabled && !availability.canEnable());

        boolean enabled =
                rothEnabledCheckBox.isSelected() && availability.canEnable();

        RothConversionStrategy strategy =
                rothStrategyComboBox.getValue();

        boolean fixedAmount =
                strategy ==
                        RothConversionStrategy.FIXED_AMOUNT;

        boolean customTarget =
                strategy ==
                        RothConversionStrategy
                                .CUSTOM_TAXABLE_INCOME_TARGET;

        rothStrategyComboBox.setDisable(
                !enabled);

        rothStartYearField.setDisable(
                !enabled);

        rothFrequencyComboBox.setDisable(
                !enabled);

        rothStopRuleComboBox.setDisable(
                !enabled || versioned);

        rothAmountField.setDisable(
                !enabled || !fixedAmount);

        rothAmountLabel.setVisible(
                fixedAmount);

        rothAmountLabel.setManaged(
                fixedAmount);

        rothAmountField.setVisible(
                fixedAmount);

        rothAmountField.setManaged(
                fixedAmount);

        rothTargetTaxableIncomeField.setDisable(
                !enabled || !customTarget);

        rothTargetTaxableIncomeLabel.setVisible(
                customTarget);

        rothTargetTaxableIncomeLabel.setManaged(
                customTarget);

        rothTargetTaxableIncomeField.setVisible(
                customTarget);

        rothTargetTaxableIncomeField.setManaged(
                customTarget);
    }


    private HBox createHeader() {

        Label title =
                new Label(
                        "Results");

        title.getStyleClass().add(
                "results-title");

        projectionRangeLabel.getStyleClass().add(
                "results-subtitle");
        arkansasPolicyNotice.setId("results-arkansas-low-income-policy");
        arkansasPolicyNotice.getStyleClass().add("results-subtitle");
        arkansasPolicyNotice.setWrapText(true);
        arkansasPolicyNotice.setMinWidth(0);
        arkansasPolicyNotice.setMinHeight(Region.USE_PREF_SIZE);
        arkansasPolicyNotice.setVisible(false);
        arkansasPolicyNotice.managedProperty().bind(arkansasPolicyNotice.visibleProperty());

        VBox titleBox =
                new VBox(
                        3,
                        title,
                        projectionRangeLabel,
                        arkansasPolicyNotice);

        Button recalculateButton =
                new Button(
                        "⟳  Recalculate Projection");
        recalculateButton.setId("recalculate-projection");

        recalculateButton.getStyleClass().add(
                "results-action-button");

        recalculateButton.setOnAction(
                event -> {

                    if (economicAssumptionsHandler != null
                            && currentPlan != null) {

                        if (canRecalculate.getAsBoolean()) applyEconomicAssumptions(true);
                    }
                });

        exportButton =
                new Button("Export");
        projectionPdfProgress.setPrefSize(15, 15);
        projectionPdfProgress.setMaxSize(15, 15);

        exportButton.getStyleClass().add(
                "results-action-button");

        exportButton.setDisable(false);

        exportButton.setOnAction(
                event -> showExportDialog());

        var history = new Button("Projection Analyzer History");
        history.getStyleClass().add("results-action-button");
        history.setAccessibleHelp("Inspect recorded original analyzer results without running an analysis.");
        history.setOnAction(event -> {
            if (currentPlan != controller.getCurrentPlan()) return;
            var accepted = controller.getAcceptedProjectionSnapshot();
            var dialog = new com.daviddunn.retirementplanner.ui.socialsecurity.ProjectionAnalyzerHistoryDialog(controller,
                    accepted == null ? null : accepted.id());
            if (getScene() != null) dialog.initOwner(getScene().getWindow());
            dialog.showAndWait();
        });

        HBox actions =
                new HBox(
                        10,
                        recalculateButton,
                        exportButton, history);

        actions.setAlignment(
                Pos.CENTER_RIGHT);

        HBox header =
                new HBox(
                        titleBox,
                        actions);

        HBox.setHgrow(
                titleBox,
                Priority.ALWAYS);

        header.setAlignment(
                Pos.CENTER_LEFT);

        header.setPadding(
                new Insets(
                        0,
                        0,
                        12,
                        0));

        return header;
    }

    private VBox createMainContent() {

        VBox content =
                new VBox(10);

        content.getChildren().add(
                createMetricCards());

        content.getChildren().add(
                baselineComparisonBox);

        VBox projectionSection =
                createProjectionSection();

        content.getChildren().add(projectionChart);
        content.getChildren().add(
                projectionSection);

        return content;
    }
    private VBox createBaselineComparisonSection() {

        VBox section =
                new VBox(8);

        section.getStyleClass().add(
                "baseline-comparison");

        baselineComparisonYear.setText(
                "Baseline Comparison");

        baselineComparisonYear.getStyleClass().add(
                "section-title");

        HBox cards =
                new HBox(10);
        cards.getChildren().addAll(

                createComparisonMetricCard(
                        "Investment Growth",
                        "metric-green",
                        growthBaselineLabel,
                        growthCurrentLabel,
                        growthChangeLabel,
                        true),

                createComparisonMetricCard(
                        "Total Income",
                        "metric-blue",
                        incomeBaselineLabel,
                        incomeCurrentLabel,
                        incomeChangeLabel,
                        true),

                createComparisonMetricCard(
                        "Total Taxes",
                        "metric-orange",
                        totalTaxesBaselineLabel,
                        totalTaxesCurrentLabel,
                        totalTaxesChangeLabel,
                        true),

                createComparisonMetricCard(
                        "Peak Annual Tax",
                        "metric-orange",
                        peakTaxBaselineLabel,
                        peakTaxCurrentLabel,
                        peakTaxChangeLabel,
                        true),

                createComparisonMetricCard(
                        "Investable Assets",
                        "metric-blue",
                        investableBaselineLabel,
                        investableCurrentLabel,
                        investableChangeLabel,
                        true),

                createComparisonMetricCard(
                        "Total Net Worth",
                        "metric-blue",
                        netWorthBaselineLabel,
                        netWorthCurrentLabel,
                        netWorthChangeLabel,
                        true),

                createComparisonMetricCard(
                        "Investable After-Tax Estate",
                        "metric-purple",
                        estateBaselineLabel,
                        estateCurrentLabel,
                        estateChangeLabel,
                        true));

        for (Node card :
                cards.getChildren()) {

            HBox.setHgrow(
                    card,
                    Priority.ALWAYS);
        }

        section.getChildren().addAll(
                comparisonModeNotice,
                baselineComparisonYear,
                new FlowPane(10, 6, breakEvenButton, baselineDetailsButton, swapProjectionsButton),
                cards);
        comparisonModeText.setWrapText(true);
        comparisonModeNotice.getChildren().setAll(comparisonModeText,calculateCommonMode);
        comparisonModeNotice.setVisible(false); comparisonModeNotice.setManaged(false);
        calculateCommonMode.setId("run-common-mode-comparison");
        calculateCommonMode.setOnAction(event -> {
            calculateCommonMode.setDisable(true);
            comparisonModeText.setText("Calculating both candidates using the Current plan's mode…");
            try {
                controller.calculateCommonModeComparison().whenComplete((completed,failure) -> javafx.application.Platform.runLater(() -> {
                    calculateCommonMode.setDisable(false);
                    if(failure != null) { comparisonModeText.setText("Comparison was not completed: " + failure.getMessage()); return; }
                    if(!controller.acceptCommonModeComparison(completed)) { comparisonModeText.setText("Inputs changed; run the comparison again. Previous historical results were preserved."); return; }
                    updateBaselineComparison();
                }));
            } catch(RuntimeException invalid) { calculateCommonMode.setDisable(false); comparisonModeText.setText(invalid.getMessage()); }
        });

        baselineDetailsButton.setId("baseline-details-action");
        swapProjectionsButton.setId("swap-projections-action");
        swapProjectionsButton.setAccessibleHelp("Exchange complete current and baseline projections without recalculation. Save is required for durability.");
        swapProjectionsButton.setOnAction(event -> { if (currentPlan == controller.getCurrentPlan()) swapProjectionsHandler.run(); });
        baselineDetailsButton.setDisable(true);
        baselineDetailsButton.setAccessibleHelp("Inspect saved baseline and frozen current projection inputs without recalculation.");
        baselineDetailsButton.setOnAction(event -> {
            if (currentPlan != controller.getCurrentPlan()) { baselineDetailsButton.setDisable(true); return; }
            var session = controller.prepareBaselineDetails(currentProjection);
            if (session == null) { baselineDetailsButton.setDisable(true); return; }
            if (baselineDetailsHandler != null) baselineDetailsHandler.accept(session);
            else {
                var dialog = new com.daviddunn.retirementplanner.ui.baseline.BaselineDetailsDialog(session, controller);
                if (getScene() != null) dialog.initOwner(getScene().getWindow());
                dialog.showAndWait();
            }
        });

        breakEvenButton.setId("break-even-action");
        breakEvenButton.setDisable(true);
        breakEvenButton.setOnAction(event -> {
            if (currentPlan != controller.getCurrentPlan()) return;
            // Explicit user request, including the first request after a calculation-free swap.
            breakEvenAnalysis = controller.requestBreakEvenAnalysis();
            if (breakEvenAnalysis == null || breakEvenAnalysis.comparableYearCount() == 0) return;
            if (breakEvenHandler != null) {
                breakEvenHandler.accept(breakEvenAnalysis);
                return;
            }
            var dialog = new BreakEvenAnalysisDialog(breakEvenAnalysis);
            if (getScene() != null) dialog.initOwner(getScene().getWindow());
            dialog.showAndWait();
        });

        return section;
    }

    private VBox createComparisonMetricCard(
            String title,
            String styleClass,
            Label baselineLabel,
            Label currentLabel,
            Label changeLabel,
            boolean showPercentChange) {

        VBox card =
                new VBox(5);

        card.getStyleClass().add(
                "comparison-metric-card");

        Label titleLabel =
                new Label(title);

        titleLabel.getStyleClass().add(
                "comparison-card-title");

        HBox baselineRow =
                createComparisonValueRow(
                        "Baseline",
                        baselineLabel);

        HBox currentRow =
                createComparisonValueRow(
                        "Current",
                        currentLabel);

        Label changeTitle =
                new Label("Change");

        changeTitle.getStyleClass().add(
                "comparison-change-title");

        changeLabel.getStyleClass().add(
                "comparison-card-change");

        card.getChildren().addAll(
                titleLabel,
                baselineRow,
                currentRow,
                changeTitle,
                changeLabel);

        return card;
    }

    private HBox createComparisonValueRow(
            String label,
            Label value) {

        Label description =
                new Label(label);

        description.getStyleClass().add(
                "comparison-value-label");

        HBox row =
                new HBox(5);

        row.setAlignment(
                Pos.CENTER_LEFT);

        Region spacer =
                new Region();

        HBox.setHgrow(
                spacer,
                Priority.ALWAYS);

        value.getStyleClass().add(
                "comparison-card-value");

        row.getChildren().addAll(
                description,
                spacer,
                value);

        return row;
    }

    private HBox createMetricCards() {

        HBox cards =
                new HBox(10);

        cards.getChildren().addAll(



//                createMetricCard(
//                        "Peak Investable Assets",
//                        FontAwesomeSolid.SHIELD_ALT,
//                        "metric-green",
//                        "metric-icon-green",
//                        peakAssetsValue,
//                        peakAssetsDetail),

                createMetricCard(
                        "Average Effective Tax Rate",
                        FontAwesomeSolid.PERCENT,
                        "metric-orange",
                        "metric-icon-orange",
                        effectiveTaxRateValue,
                        taxRateDetail),




                createMetricCard(
                        "Ending Investable Assets",
                        FontAwesomeSolid.CHART_LINE,
                        "metric-blue",
                        "metric-icon-blue",
                        endingAssetsValue,
                        endingAssetsDetail),



                createMetricCard(
                        "Home Equity/Other Assets",
                        FontAwesomeSolid.HOME,
                        "metric-orange",
                        "metric-icon-orange",
                        nonInvestableAssetsValue,
                        nonInvestableAssetsDetail),

                createMetricCard(
                        "Total Net Worth",
                        FontAwesomeSolid.DOLLAR_SIGN,
                        "metric-blue",
                        "metric-icon-blue",
                        netWorthValue,
                        netWorthDetail),

        createMetricCard(
                "After-Tax Estate Heir Value",
                FontAwesomeSolid.USERS,
                "metric-purple",
                "metric-icon-purple",
                estateValue,
                estateDetail));

        for (var card :
                cards.getChildren()) {

            HBox.setHgrow(
                    card,
                    Priority.ALWAYS);
        }

        return cards;
    }


    private VBox createMetricCard(
            String title,
            FontAwesomeSolid iconCode,
            String valueColorClass,
            String iconColorClass,
            Label value,
            Label detail) {

        FontIcon icon =
                new FontIcon(iconCode);

        icon.getStyleClass().addAll(
                "metric-icon",
                iconColorClass);

        Label titleLabel =
                new Label(title);

        titleLabel.getStyleClass().add(
                "metric-title");

        value.getStyleClass().add(
                "metric-value");

        value.getStyleClass().add(
                valueColorClass);

        detail.getStyleClass().add(
                "metric-detail");

        VBox text =
                new VBox(
                        4,
                        titleLabel,
                        value,
                        detail);

        HBox content =
                new HBox(
                        12,
                        icon,
                        text);

        content.setAlignment(
                Pos.CENTER_LEFT);

        VBox box =
                new VBox(
                        content);

        box.getStyleClass().add(
                "metric-card");

        box.setMinWidth(170);

        return box;
    }

    private VBox createProjectionSection() {

        Label title =
                new Label(
                        "Projection Summary");

        title.getStyleClass().add(
                "section-title");

        Label subtitle =
                new Label(
                        "(All values in today's dollars)");

        subtitle.getStyleClass().add(
                "section-subtitle");

        yearlyDetailsButton.setId("view-yearly-details");
        yearlyDetailsButton.setAccessibleHelp("Open the detailed annual projection table in a separate window.");
        yearlyDetailsButton.setOnAction(event -> {
            if (yearlyDetailsHandler != null && !yearlyDetailsButton.isDisabled()) {
                yearlyDetailsHandler.run();
            }
        });
        yearlyDetailsButton.setDisable(true);
        HBox heading = new HBox(10, title, subtitle, yearlyDetailsButton);

        heading.setAlignment(
                Pos.CENTER_LEFT);

        VBox section =
                new VBox(
                        8,
                        heading,
                        projectionTable);

        section.getStyleClass().add(
                "summary-section");

        section.setPadding(
                new Insets(12));

        VBox.setVgrow(
                projectionTable,
                Priority.ALWAYS);

        return section;
    }

    private VBox createAssumptionPanel() {

        /*
         * Fixed outer panel.
         *
         * The KEY ASSUMPTIONS heading remains visible while
         * the assumption cards below it scroll vertically.
         */
        VBox panel =
                new VBox(12);

        panel.setPrefWidth(320);
        panel.setMinWidth(300);

        Label heading =
                new Label(
                        "KEY ASSUMPTIONS");

        heading.getStyleClass().add(
                "assumptions-title");

        /*
         * Container holding everything that should scroll.
         */
        VBox assumptionContent =
                new VBox(12);
        // Let fitToWidth size the content to the viewport even at the sidebar's minimum width.
        assumptionContent.setMinWidth(0);
        calculationModeDisclosure.setWrapText(true);
        calculationModeDisclosure.setId("summary-financial-calculation-mode");
        appliedRothSchedule.setWrapText(true);
        appliedRothSchedule.setId("summary-applied-roth");
        appliedRothSchedule.setVisible(false);
        appliedRothSchedule.setManaged(false);
        inheritancePlanningNotice.setWrapText(true);
        inheritancePlanningNotice.setId("summary-spousal-inheritance-planning");

        assumptionContent.getChildren().addAll(
                createDeathPanel(),
                createSocialSecurityPanel(),
                createEconomicPanel(),
                createRothPanel());
        socialSecurityReductionDisclosure.setId("summary-social-security-reduction-disclosure");
        socialSecurityReductionDisclosure.setWrapText(true);
        socialSecurityReductionDisclosure.setMinWidth(0);
        socialSecurityReductionDisclosure.getStyleClass().add("assumption-note");
        socialSecurityReductionDisclosure.setManaged(false);
        socialSecurityReductionDisclosure.setVisible(false);

        Label note =
                new Label(
                        "Changes apply to the current plan. "
                                + "The projection is recalculated when "
                                + "an Apply button is used.");

        note.setWrapText(true);

        note.getStyleClass().add(
                "assumption-note");

        assumptionContent.getChildren().add(
                note);

        /*
         * Scrollable assumptions area.
         */
        ScrollPane scrollPane =
                new ScrollPane(
                        assumptionContent);

        scrollPane.setFitToWidth(true);

        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER);

        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED);

        scrollPane.setPannable(true);

        /*
         * Don't let the ScrollPane impose its own preferred
         * height. The right-hand panel should consume the
         * available height supplied by the BorderPane.
         */
        VBox.setVgrow(
                scrollPane,
                Priority.ALWAYS);

        panel.getChildren().addAll(
                heading,
                calculationModeDisclosure,
                inheritancePlanningNotice,
                appliedRothSchedule,
                scrollPane);

        VBox.setVgrow(
                scrollPane,
                Priority.ALWAYS);

        return panel;
    }

    private VBox createEconomicPanel() {

        Label heading =
                createPanelHeading(
                        "ECONOMIC ASSUMPTIONS",
                        FontAwesomeSolid.CHART_LINE,
                        "assumption-title-blue");

        GridPane grid =
                createTwoColumnGrid();

        Label investmentLabel =
                new Label(
                        "Investment Return");

        investmentLabel.getStyleClass().add(
                "assumption-label");

        grid.add(
                investmentLabel,
                0,
                0);

        investmentReturnField.getStyleClass().add(
                "assumption-field");

        grid.add(
                investmentReturnField,
                1,
                0);

        Label inflationLabel =
                new Label(
                        "General Inflation");

        inflationLabel.getStyleClass().add(
                "assumption-label");

        grid.add(
                inflationLabel,
                0,
                1);

        inflationField.getStyleClass().add(
                "assumption-field");

        grid.add(
                inflationField,
                1,
                1);

        requiredFieldAttachments.add(RequiredFieldSupport.attach(investmentLabel, investmentReturnField));
        requiredFieldAttachments.add(RequiredFieldSupport.attach(inflationLabel, inflationField));

        return createPanel(
                heading,
                grid,
                applyEconomicButton,
                "assumption-card");
    }


    private VBox createRothPanel() {

        Label heading =
                createPanelHeading(
                        "ROTH CONVERSIONS",
                        FontAwesomeSolid.PERCENT,
                        "assumption-title-green");

        GridPane grid =
                createRothConversionGrid();

        Label enabledLabel =
                new Label("Enabled");

        enabledLabel.getStyleClass().add(
                "assumption-label");

        grid.add(
                enabledLabel,
                0,
                0);

        grid.add(
                rothEnabledCheckBox,
                1,
                0);

        Label strategyLabel =
                new Label("Strategy");

        strategyLabel.getStyleClass().add(
                "assumption-label");

        grid.add(
                strategyLabel,
                0,
                1);

        grid.add(
                rothStrategyComboBox,
                1,
                1);

        Label startYearLabel =
                new Label("Start Year");

        startYearLabel.getStyleClass().add(
                "assumption-label");

        grid.add(
                startYearLabel,
                0,
                2);

        rothStartYearField.getStyleClass().add(
                "assumption-field");

        grid.add(
                rothStartYearField,
                1,
                2);

        rothAmountLabel.getStyleClass().add(
                "assumption-label");

        grid.add(
                rothAmountLabel,
                0,
                3);

        rothAmountField.getStyleClass().add(
                "assumption-field");

        grid.add(
                rothAmountField,
                1,
                3);

        rothTargetTaxableIncomeLabel.getStyleClass().add(
                "assumption-label");

        rothTargetTaxableIncomeLabel.setWrapText(
                true);

        grid.add(
                rothTargetTaxableIncomeLabel,
                0,
                4);

        rothTargetTaxableIncomeField.getStyleClass().add(
                "assumption-field");

        grid.add(
                rothTargetTaxableIncomeField,
                1,
                4);

        Label frequencyLabel =
                new Label("Frequency");

        frequencyLabel.getStyleClass().add(
                "assumption-label");

        grid.add(
                frequencyLabel,
                0,
                5);

        grid.add(
                rothFrequencyComboBox,
                1,
                5);

        requiredFieldAttachments.add(RequiredFieldSupport.attach(strategyLabel, rothStrategyComboBox,
                rothEnabledCheckBox.selectedProperty()));
        requiredFieldAttachments.add(RequiredFieldSupport.attach(startYearLabel, rothStartYearField,
                rothEnabledCheckBox.selectedProperty()));
        requiredFieldAttachments.add(RequiredFieldSupport.attach(frequencyLabel, rothFrequencyComboBox,
                rothEnabledCheckBox.selectedProperty()));
        BooleanBinding fixedAmountRequired = javafx.beans.binding.Bindings.createBooleanBinding(
                () -> rothEnabledCheckBox.isSelected()
                        && rothStrategyComboBox.getValue() == RothConversionStrategy.FIXED_AMOUNT,
                rothEnabledCheckBox.selectedProperty(), rothStrategyComboBox.valueProperty());
        BooleanBinding targetRequired = javafx.beans.binding.Bindings.createBooleanBinding(
                () -> rothEnabledCheckBox.isSelected()
                        && rothStrategyComboBox.getValue() == RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET,
                rothEnabledCheckBox.selectedProperty(), rothStrategyComboBox.valueProperty());
        requiredFieldAttachments.add(RequiredFieldSupport.attach(rothAmountLabel, rothAmountField,
                fixedAmountRequired));
        requiredFieldAttachments.add(RequiredFieldSupport.attach(rothTargetTaxableIncomeLabel,
                rothTargetTaxableIncomeField, targetRequired));

//        Label stopRuleLabel =
//                new Label("Stop Rule");
//
//        stopRuleLabel.getStyleClass().add(
//                "assumption-label");

//        grid.add(
//                stopRuleLabel,
//                0,
//                5);
//
//        grid.add(
//                rothStopRuleComboBox,
//                1,
//                5);

        rothStrategyComboBox.setMaxWidth(
                Double.MAX_VALUE);

        rothFrequencyComboBox.setMaxWidth(
                Double.MAX_VALUE);

        rothTargetTaxableIncomeField.setMaxWidth(
                Double.MAX_VALUE);

        rothStopRuleComboBox.setMaxWidth(
                Double.MAX_VALUE);

        rothEnabledCheckBox
                .selectedProperty()
                .addListener(
                        (observable, oldValue, newValue) ->
                                updateRothControls());

        rothStrategyComboBox
                .valueProperty()
                .addListener(
                        (observable, oldValue, newValue) ->
                                updateRothControls());

        rothEnabledCheckBox.selectedProperty().addListener((observable, oldValue, newValue) -> updateRothControls());

        rothAvailabilityLabel.setWrapText(true);
        rothAvailabilityLabel.setAccessibleText("Roth conversion availability");
        var panel = createPanel(
                heading,
                grid,
                applyRothButton,
                "assumption-card");
        panel.getChildren().add(1, rothAvailabilityLabel);
        pendingRothSchedule.onChange(this::updateRothControls);
        panel.getChildren().add(2, pendingRothSchedule);
        var cancel = new Button("Cancel Roth Edits");
        cancel.setOnAction(event -> {
            if (currentPlan != null) {
                rothLoadedFields = null;
                loadRothConversion(currentPlan);
            }
        });
        panel.getChildren().add(cancel);
        return panel;
    }



    private VBox createDeathPanel() {

        Label heading =
                createPanelHeading(
                        "Planning Horizon",
                        FontAwesomeSolid.USERS,
                        "assumption-title-purple");


        GridPane grid =
                createTwoColumnGrid();
        // Only the compact Scenario/Death Year labels occupy the first column.
        grid.getColumnConstraints().getFirst().setMinWidth(javafx.scene.layout.Region.USE_COMPUTED_SIZE);

        Label scenarioLabel =
                new Label("Scenario");

        scenarioLabel.getStyleClass().add(
                "assumption-label");

        grid.add(
                scenarioLabel,
                0,
                0);

        grid.add(
                deathScenarioComboBox,
                1,
                0);

        Label deathYearLabel =
                new Label("Death Year");

        deathYearLabel.getStyleClass().add(
                "assumption-label");

        grid.add(
                deathYearLabel,
                0,
                1);

        deathYearField.getStyleClass().add(
                "assumption-field");

        grid.add(
                deathYearField,
                1,
                1);

        requiredFieldAttachments.add(RequiredFieldSupport.attach(scenarioLabel, deathScenarioComboBox,
                couplePlan));
        BooleanBinding activeDeathScenario = javafx.beans.binding.Bindings.createBooleanBinding(
                () -> couplePlan.get() && deathScenarioComboBox.getValue() != null
                        && !"Both Survive".equals(deathScenarioComboBox.getValue()),
                couplePlan, deathScenarioComboBox.valueProperty());
        requiredFieldAttachments.add(RequiredFieldSupport.attach(deathYearLabel, deathYearField,
                activeDeathScenario));

        survivorAgeLabel.getStyleClass().add(
                "assumption-label");
        survivorAgeLabel.setWrapText(true);
        survivorAgeLabel.setMinWidth(0);
        survivorAgeLabel.setMaxWidth(Double.MAX_VALUE);
        survivorAgeLabel.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);

        grid.add(
                survivorAgeLabel,
                0,
                2,
                2,
                1);

        grid.add(
                survivorAgeComboBox,
                0,
                3,
                2,
                1);
        InputHelp.link(survivorAgeLabel, survivorAgeComboBox);
        requiredFieldAttachments.add(RequiredFieldSupport.attach(survivorAgeLabel, survivorAgeComboBox,
                activeDeathScenario));
        GridPane.setHgrow(survivorAgeComboBox, Priority.ALWAYS);
        survivorAgeComboBox.setMinWidth(0);

        deathScenarioComboBox.setMaxWidth(
                Double.MAX_VALUE);

        survivorAgeComboBox.setMaxWidth(
                Double.MAX_VALUE);

        horizonLabel.setText("Assumed second death / end of household projection");
        horizonLabel.setWrapText(true);
        horizonLabel.getStyleClass().add("assumption-label");
        InputHelp.install(projectionLengthField, HelpText.PLANNING_HORIZON);
        InputHelp.link(horizonLabel, projectionLengthField);
        requiredFieldAttachments.add(RequiredFieldSupport.attach(horizonLabel, projectionLengthField));
        projectionLengthField.getStyleClass().add("assumption-field");
        projectionLengthField.setPrefColumnCount(4);
        planningHorizonValue.getStyleClass().add("assumption-value");
        planningHorizonValue.setTooltip(new Tooltip("Assumed second death / end of household projection"));
        VBox horizon = new VBox(8, planningHorizonValue, horizonLabel,
                new HBox(8, projectionLengthField, new Label("years")), socialSecurityReductionDisclosure);
        for (Node child : grid.getChildren()) {
            GridPane.setRowIndex(child, GridPane.getRowIndex(child) + 1);
        }
        grid.add(horizon, 0, 0, 2, 1);
        return createPanel(
                heading,
                grid,
                applyDeathButton,
                "assumption-card");
    }


    private VBox createPanel(
            Label heading,
            GridPane grid,
            Button button,
            String styleClass) {

        InputHelp.linkGridLabels(grid);

        VBox box =
                new VBox(
                        10,
                        heading,
                        grid,
                        button);

        box.getStyleClass().add(
                styleClass);

        button.setMaxWidth(
                Double.MAX_VALUE);

        return box;
    }


    private GridPane createTwoColumnGrid() {

        GridPane grid =
                new GridPane();

        grid.setHgap(8);
        grid.setVgap(8);

        ColumnConstraints labelColumn =
                new ColumnConstraints();

        ColumnConstraints valueColumn =
                new ColumnConstraints();

        labelColumn.setHgrow(
                Priority.SOMETIMES);

        labelColumn.setMinWidth(160);

        labelColumn.setPrefWidth(190);

        valueColumn.setHgrow(
                Priority.ALWAYS);

        valueColumn.setMinWidth(110);

        grid.getColumnConstraints().addAll(
                labelColumn,
                valueColumn);

        return grid;
    }


    private GridPane createRothConversionGrid() {

        GridPane grid =
                new GridPane();

        grid.setHgap(8);
        grid.setVgap(8);

        ColumnConstraints labelColumn =
                new ColumnConstraints();

        ColumnConstraints valueColumn =
                new ColumnConstraints();

        labelColumn.setMinWidth(80);
        labelColumn.setPrefWidth(95);
        labelColumn.setMaxWidth(105);

        valueColumn.setHgrow(
                Priority.ALWAYS);

        valueColumn.setMinWidth(165);

        grid.getColumnConstraints().addAll(
                labelColumn,
                valueColumn);

        return grid;
    }


    private Label createPanelHeading(
            String text,
            FontAwesomeSolid iconCode,
            String colorClass) {

        FontIcon icon =
                new FontIcon(iconCode);

        icon.getStyleClass().add(
                "sidebar-section-icon");

        icon.getStyleClass().add(
                colorClass);

        Label label =
                new Label(text);

        label.setGraphic(icon);

        label.setGraphicTextGap(8);

        label.getStyleClass().add(
                "assumption-title");

        return label;
    }
    private void createProjectionColumns() {



        TableColumn<ProjectionYear, Integer>
                yearColumn =
                new TableColumn<>("Year");

        yearColumn.setCellValueFactory(
                data ->
                        new ReadOnlyObjectWrapper<>(
                                data.getValue()
                                        .getCalendarYear()));

        TableColumn<ProjectionYear, Integer>
                ageColumn =
                new TableColumn<>("Primary Age");

        ageColumn.setCellValueFactory(
                data ->
                        new ReadOnlyObjectWrapper<>(
                                data.getValue()
                                        .getPrimaryPersonAge()));

        TableColumn<ProjectionYear, BigDecimal>
                beginningAssetsColumn =
                moneyColumn(
                        "Beginning Assets",


                        ProjectionYear::
                                getBeginningInvestableAssets);

        TableColumn<ProjectionYear, BigDecimal>
                growthColumn =
                moneyColumn(
                        "Investment Growth",
                        ProjectionYear::
                                getInvestmentGrowth);

                TableColumn<ProjectionYear, BigDecimal>
                netCashFlowColumn =
                moneyColumn(
                        "Income",
                        ProjectionYear::getGuaranteedIncome);


        TableColumn<ProjectionYear, BigDecimal>
                rothConvColumn =
                moneyColumn(
                        "Roth Conv",
                        ProjectionYear::getRothConversion);

        TableColumn<ProjectionYear, BigDecimal>
                RMDColumn =
                moneyColumn(
                        "RMD",
                        ProjectionYear::getRequiredMinimumDistribution);


        TableColumn<ProjectionYear, BigDecimal>
                combinedTaxColumn =
                moneyColumn(
                        "Taxes",
                        ProjectionYear::
                                getTotalIncomeTax);

        TableColumn<ProjectionYear, BigDecimal>
                taxableIncomeColumn =
                moneyColumn(
                        "Taxable Income",
                        ProjectionYear::
                                getFederalTaxableIncome);


        TableColumn<ProjectionYear, BigDecimal>
                effectiveTaxRateColumn =
                percentColumn(
                        "Eff. Tax Rate",
                        ProjectionYear::
                                getCombinedEffectiveTaxRate);


        TableColumn<ProjectionYear, BigDecimal>
                nonInvestableAssetsColumn =
                moneyColumn(
                        "Non-Investable Assets",
                        year ->
                                getNonInvestableAssetValue(
                                        year.getCalendarYear()));

        TableColumn<ProjectionYear, BigDecimal>
                totalEstateColumn =
                moneyColumn(
                        "Total Estate",
                        this::getTotalEstateValue);

        TableColumn<ProjectionYear, BigDecimal>
                endingAssetsColumn =
                moneyColumn(
                        "Investable Assets",
                        ProjectionYear::
                                getEndingInvestableAssets);

        TableColumn<ProjectionYear, BigDecimal>
                netWorthColumn =
                moneyColumn(
                        "Net Worth",
                        this::getNetWorth);

        projectionTable.getColumns().addAll(
                yearColumn,
                ageColumn,
                beginningAssetsColumn,
               // netCashFlowColumn,
                growthColumn,
                combinedTaxColumn,
                effectiveTaxRateColumn,
                rothConvColumn,
                taxableIncomeColumn,
                RMDColumn,
                nonInvestableAssetsColumn,
                endingAssetsColumn,
                totalEstateColumn,
                netWorthColumn);

        projectionTable.setColumnResizePolicy(
                TableView
                        .CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }


    private TableColumn<ProjectionYear, BigDecimal>
    moneyColumn(
            String title,
            java.util.function.Function<
                    ProjectionYear,
                    BigDecimal> valueFunction) {

        TableColumn<ProjectionYear, BigDecimal>
                column =
                new TableColumn<>(title);

        column.setCellValueFactory(
                data ->
                        new ReadOnlyObjectWrapper<>(
                                valueFunction.apply(
                                        data.getValue())));

        column.setCellFactory(
                ignored ->
                        new javafx.scene.control.TableCell<>() {

                            @Override
                            protected void updateItem(
                                    BigDecimal value,
                                    boolean empty) {

                                super.updateItem(
                                        value,
                                        empty);

                                setText(
                                        empty || value == null
                                                ? null
                                                : compactMoney(value));
                            }
                        });

        return column;
    }


    private TableColumn<ProjectionYear, BigDecimal>
    percentColumn(
            String title,
            java.util.function.Function<ProjectionYear, BigDecimal> getter) {

        TableColumn<ProjectionYear, BigDecimal>
                column =
                new TableColumn<>(title);

        column.setCellValueFactory(
                data ->
                        new ReadOnlyObjectWrapper<>(
                                getter.apply(
                                        data.getValue())));

        column.setCellFactory(
                col ->
                        new TableCell<>() {

                            @Override
                            protected void updateItem(
                                    BigDecimal value,
                                    boolean empty) {

                                super.updateItem(
                                        value,
                                        empty);

                                if (empty || value == null) {
                                    setText(null);
                                } else {
                                    setText(
                                            UIFormatters.percent(
                                                    value));
                                }
                            }
                        });

        return column;
    }

    private void updateBaselineComparison() {

        pdfBaselineComparison = null;
        setBreakEvenAnalysis(null);

        if (currentPlan == null
                || currentProjection == null
                || currentPlan != controller.getCurrentPlan()
                || currentProjection != controller.peekCurrentProjection()
                || currentPlan.getBaseline() == null) {

            baselineComparisonBox.setVisible(false);
            baselineComparisonBox.setManaged(false);

            return;
        }

        if (!controller.getProjectionRestoration().toCompletableFuture().isDone()) {
            showComparisonNotice("Loading saved projections…", false);
            return;
        }
        if (controller.getBaselineProjection() == null) {
            showComparisonNotice(currentPlan.getBaseline().getProjectionSnapshotId() == null
                    ? "This baseline has inputs only. No frozen result is available for comparison."
                    : "Saved baseline results are unavailable. Comparison and Swap require a validated baseline.", false);
            return;
        }
        ProjectionComparison comparison;
        try {
            comparison = controller.compareProjections();
        } catch (UnsupportedOperationException mismatch) {
            showComparisonNotice(mismatch.getMessage(), !controller.blocksFreshBasicAnalysis());
            return;
        }
        for(var node:baselineComparisonBox.getChildren()) { node.setVisible(true); node.setManaged(true); }
        var scope=controller.commonModeComparisonDisclosure();
        comparisonModeNotice.setVisible(!scope.isBlank()); comparisonModeNotice.setManaged(!scope.isBlank());
        comparisonModeText.setText(scope); calculateCommonMode.setVisible(false); calculateCommonMode.setManaged(false);
        setBreakEvenAnalysis(controller.getCachedBreakEvenAnalysis());

        baselineComparisonBox.setVisible(true);
        baselineComparisonBox.setManaged(true);

        updateBaselineComparisonValues(
                comparison);
    }

    private void showComparisonNotice(String message, boolean allowCommonMode) {
        comparisonModeText.setText(message);
        for (var node : baselineComparisonBox.getChildren()) {
            boolean inspectable = node == comparisonModeNotice || node instanceof FlowPane;
            node.setVisible(inspectable);
            node.setManaged(inspectable);
        }
        refreshProjectionActions();
        breakEvenButton.setDisable(!controller.canRequestBreakEven());
        calculateCommonMode.setVisible(allowCommonMode);
        calculateCommonMode.setManaged(allowCommonMode);
        baselineComparisonBox.setVisible(true);
        baselineComparisonBox.setManaged(true);
    }

    private void updateBaselineComparisonValues(
            ProjectionComparison comparison) {

        pdfBaselineComparison = comparison;
        baselineComparisonYear.setText(
                "Baseline Comparison — Baseline ending " + controller.getBaselineProjection().getEndYear()
                        + " | Current ending " + currentProjection.getEndYear() + " (original full horizons)");

        updateMoneyComparison(
                growthBaselineLabel, growthCurrentLabel, growthChangeLabel,
                comparison.getBaselineInvestmentGrowth(),
                comparison.getCurrentInvestmentGrowth(),
                comparison.getInvestmentGrowthChange(), false);

        updateMoneyComparison(
                incomeBaselineLabel, incomeCurrentLabel, incomeChangeLabel,
                comparison.getBaselineTotalIncome(),
                comparison.getCurrentTotalIncome(),
                comparison.getTotalIncomeChange(), false);

        updateMoneyComparison(
                totalTaxesBaselineLabel, totalTaxesCurrentLabel, totalTaxesChangeLabel,
                comparison.getBaselineTotalTaxes(),
                comparison.getCurrentTotalTaxes(),
                comparison.getTotalTaxesChange(), true);

        updateMoneyComparison(
                peakTaxBaselineLabel, peakTaxCurrentLabel, peakTaxChangeLabel,
                comparison.getBaselinePeakAnnualTax(),
                comparison.getCurrentPeakAnnualTax(),
                comparison.getPeakAnnualTaxChange(), true);

        investableBaselineLabel.setText(
                compactMoney(
                        comparison
                                .getBaselineEndingInvestableAssets()));

        investableCurrentLabel.setText(
                compactMoney(
                        comparison
                                .getCurrentEndingInvestableAssets()));

        setChangeLabel(
                investableChangeLabel,
                comparison
                        .getBaselineEndingInvestableAssets(),
                comparison
                        .getEndingInvestableAssetsChange(),
                false);

        investablePercentLabel.setText(
                "("
                        + formatPercentChange(
                        comparison
                                .getBaselineEndingInvestableAssets(),
                        comparison
                                .getEndingInvestableAssetsChange())
                        + ")");

        netWorthBaselineLabel.setText(
                compactMoney(
                        comparison.getBaselineNetWorth()));

        netWorthCurrentLabel.setText(
                compactMoney(
                        comparison.getCurrentNetWorth()));

        setChangeLabel(
                netWorthChangeLabel,
                comparison
                        .getBaselineNetWorth(),
                comparison
                        .getNetWorthChange(),
                false);

        netWorthPercentLabel.setText(
                "("
                        + formatPercentChange(
                        comparison.getBaselineNetWorth(),
                        comparison.getNetWorthChange())
                        + ")");

        estateBaselineLabel.setText(
                compactMoney(
                        comparison.getBaselineAfterTaxEstate()));

        estateCurrentLabel.setText(
                compactMoney(
                        comparison.getCurrentAfterTaxEstate()));

        setChangeLabel(
                estateChangeLabel,
                comparison
                        .getBaselineAfterTaxEstate(),
                comparison
                        .getAfterTaxEstateChange(),
                false);

    }

    private void updateMoneyComparison(
            Label baselineLabel,
            Label currentLabel,
            Label changeLabel,
            BigDecimal baseline,
            BigDecimal current,
            BigDecimal change,
            boolean lowerIsBetter) {

        baselineLabel.setText(compactMoney(baseline));
        currentLabel.setText(compactMoney(current));
        setChangeLabel(
                changeLabel,
                baseline,
                change,
                lowerIsBetter);
    }

    private void setTaxChangeLabel(
            Label label,
            BigDecimal change) {

        label.setText(
                formatChange(
                        change,
                        true));

        label.getStyleClass().removeAll(
                "comparison-positive",
                "comparison-negative",
                "comparison-neutral");

        int result =
                change.compareTo(
                        BigDecimal.ZERO);

        if (result == 0) {

            label.getStyleClass().add(
                    "comparison-neutral");

        } else {

            label.getStyleClass().add(
                    result < 0
                            ? "comparison-positive"
                            : "comparison-negative");
        }
    }

    private void setChangeLabel(
            Label label,
            BigDecimal baseline,
            BigDecimal change,
            boolean lowerIsBetter) {

        String changeText =
                formatChange(
                        change,
                        false);

        String percentText =
                formatPercentChange(
                        baseline,
                        change);

        if (baseline.compareTo(BigDecimal.ZERO) != 0) {

            changeText +=
                    " ("
                            + percentText
                            + ")";
        }

        label.setText(changeText);

        label.getStyleClass().removeAll(
                "comparison-positive",
                "comparison-negative",
                "comparison-neutral");

        int result =
                change.compareTo(
                        BigDecimal.ZERO);

        if (result == 0) {

            label.getStyleClass().add(
                    "comparison-neutral");

        } else {

            boolean favorable =
                    lowerIsBetter
                            ? result < 0
                            : result > 0;

            label.getStyleClass().add(
                    favorable
                            ? "comparison-positive"
                            : "comparison-negative");
        }
    }



    private String formatChange(
            BigDecimal change,
            boolean percentage) {

        if (change.compareTo(
                BigDecimal.ZERO) > 0) {

            return "+"
                    + (percentage
                    ? UIFormatters.percent(change)
                    : compactMoney(change));
        }

        if (change.compareTo(
                BigDecimal.ZERO) < 0) {

            return "-"
                    + (percentage
                    ? UIFormatters.percent(
                    change.abs())
                    : compactMoney(
                    change.abs()));
        }

        return percentage
                ? UIFormatters.percent(
                BigDecimal.ZERO)
                : compactMoney(
                BigDecimal.ZERO);
    }

    private Button exportButton;
    private final Button yearlyDetailsButton = new Button("View Yearly Details");
    private final javafx.scene.control.ProgressIndicator projectionPdfProgress = new javafx.scene.control.ProgressIndicator();
    private Runnable yearlyDetailsHandler;
    private final Label horizonLabel = new Label();

    public void load(
            RetirementPlan plan,
            Projection projection,
            List<NonInvestableAssetProjection>
                    nonInvestableAssetProjections) {

        pdfBaselineComparison = null;
        setBreakEvenAnalysis(null);
        baselineDetailsButton.setDisable(true);

        currentPlan = plan;
        boolean couple = plan.getHousehold().hasSpouse();
        couplePlan.set(couple);
        GridPane deathGrid = (GridPane) deathScenarioComboBox.getParent();
        deathGrid.getChildren().stream().filter(node -> GridPane.getRowIndex(node) > 0)
                .forEach(node -> { node.setVisible(couple); node.setManaged(couple); });
        horizonLabel.setText(couple ? "Assumed second death / end of household projection" : "End of configured projection");
        if (!couple) InputHelp.install(projectionLengthField, "Number of calendar years in the configured deterministic projection, including the starting year.");
        else InputHelp.install(projectionLengthField, HelpText.PLANNING_HORIZON);
        InputHelp.link(horizonLabel, projectionLengthField);
        planningHorizonValue.setTooltip(new Tooltip(horizonLabel.getText()));
        boolean projectionAvailable = projection != null && !projection.isEmpty();
        exportButton.setDisable(!projectionAvailable);
        yearlyDetailsButton.setDisable(!projectionAvailable);
        yearlyDetailsButton.setTooltip(new Tooltip(projectionAvailable
                ? "View the detailed year-by-year results for this projection."
                : "A completed projection is required to view yearly details."));
        exportButton.setTooltip(new Tooltip(projectionAvailable ? "Export the completed projection." : "A completed projection is required to export results."));
        currentProjection = projection;
        displayedSnapshot = projection != null && projection == controller.peekCurrentProjection()
                && plan == controller.getCurrentPlan() ? controller.getAcceptedProjectionSnapshot() : null;
        String inheritanceDisclosure = frozenInheritanceDisclosure(projection);
        if (couple && displayedSnapshot != null && displayedSnapshot.independentTaxPolicy() && displayedSnapshot.federalOnly()) {
            inheritanceDisclosure = (inheritanceDisclosure + " " + displayedSnapshot.taxableSurvivorshipDisclosure()).strip();
        }
        if (inheritanceDisclosure.isEmpty() && couple
                && (displayedSnapshot == null ? plan.getIndependentTaxPolicy() == null : !displayedSnapshot.independentTaxPolicy())
                && plan.getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance() != null) {
            inheritanceDisclosure = "Spousal retirement account inheritance. "
                    + com.daviddunn.retirementplanner.app.projection.SpousalInheritancePlanningEvidence.NOTICE;
        }
        inheritancePlanningNotice.setText(inheritanceDisclosure);
        inheritancePlanningNotice.setVisible(!inheritanceDisclosure.isEmpty());
        inheritancePlanningNotice.setManaged(!inheritanceDisclosure.isEmpty());
        String rothDisclosure = displayedSnapshot == null ? "" : displayedSnapshot.rothConversionDisclosure();
        appliedRothSchedule.setText(rothDisclosure);
        appliedRothSchedule.setVisible(!rothDisclosure.isEmpty());
        appliedRothSchedule.setManaged(!rothDisclosure.isEmpty());
        calculationModeDisclosure.setText(projection == null || projection.isEmpty() ? ""
                : displayedSnapshot != null && displayedSnapshot.independentTaxPolicy() ? displayedSnapshot.independentTaxDisclosure()
                : com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.disclosure(projection.getYearAt(0).getIncomeSources()));

        if (displayedSnapshot != null && (!displayedSnapshot.matches(plan)
                || !controller.currentProjectionTaxPolicyMatches())) {
            calculationModeDisclosure.setText("Outdated projection. Showing results accepted "
                    + displayedSnapshot.acceptedAt() + " with their original inputs. "
                    + calculationModeDisclosure.getText());
        }

        loadAssumptions(plan);

        loadRothConversion(plan);

        loadSocialSecurity(plan);

        detailsYears = projection == null ? List.of() : projection.getYears();

        this.nonInvestableAssetProjections =
                nonInvestableAssetProjections != null
                        ? List.copyOf(nonInvestableAssetProjections)
                        : List.of();


        arkansasPolicyNotice.setVisible(false);
        if (projection == null
                || projection.getYears().isEmpty()) {

            projectionTable
                    .getItems()
                    .clear();

            projectionRangeLabel
                    .setText(
                            "No projection available.");

            clearMetrics();
            clearCharts();

            baselineComparisonBox.setVisible(false);
            baselineComparisonBox.setManaged(false);

            return;
        }

        List<ProjectionYear> years =
                projection.getYears();

        projectionTable
                .getItems()
                .setAll(years);

        ProjectionYear first =
                years.get(0);

        ProjectionYear last =
                years.get(
                        years.size() - 1);

        projectionRangeLabel.setText(
                "Projection: "
                        + first.getCalendarYear()
                        + " - "
                        + last.getCalendarYear()
                        + "  |  "
                        + years.size()
                        + " years | " + first.getStateTaxJurisdiction() + " State Income Tax"
                        + (first.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.FL ? ": $0" : ""));
        var boundedNiit = first.getIncomeSources().stream().flatMap(source -> source.niit().stream())
                .filter(receipt -> receipt.boundedExclusions() != null).findFirst();
        if (boundedNiit.isPresent()) {
            projectionRangeLabel.setText(first.basicEstimatedStateTax().isPresent()
                    ? "State income tax: ESTIMATOR | " + first.getStateTaxJurisdiction()
                            + " | State tax: $" + first.getStateIncomeTax().toPlainString()
                            + " | NIIT: CALCULATED (limited scope)"
                    : !first.stateLocalTaxesDisabled()
                    ? "Detailed state tax | " + first.getStateTaxJurisdiction() + " | State tax: $"
                            + first.getStateIncomeTax().toPlainString() + " | NIIT: CALCULATED (limited scope)"
                    : "State income tax: OFF | NIIT: CALCULATED ON MODELED SOURCES"
                            + " | Investment income exclusions apply");
            var disclosure = new Tooltip(displayedSnapshot != null && displayedSnapshot.independentTaxPolicy()
                    && !first.stateLocalTaxesDisabled() && first.basicEstimatedStateTax().isEmpty()
                    ? displayedSnapshot.independentTaxDisclosure()
                    : boundedNiit.orElseThrow().boundedExclusions().disclosure());
            disclosure.setWrapText(true);
            disclosure.setMaxWidth(480);
            projectionRangeLabel.setTooltip(disclosure);
        } else if (first.basicEstimatedStateTax().isPresent()
                && (displayedSnapshot == null || !displayedSnapshot.independentEstimator())) {
            projectionRangeLabel.setText("Estimated State Income Tax (Basic) | " + first.getStateTaxJurisdiction());
            projectionRangeLabel.setTooltip(null);
        } else if (displayedSnapshot != null && displayedSnapshot.independentFederalNiit()) {
            var niit = first.getIncomeSources().stream().flatMap(source -> source.niit().stream())
                    .map(result -> result.tax()).reduce(java.math.BigDecimal.ZERO, java.math.BigDecimal::add);
            projectionRangeLabel.setText("State income tax: OFF | NIIT: CALCULATED ($" + niit.toPlainString() + ")");
            projectionRangeLabel.setTooltip(null);
        } else if (displayedSnapshot != null && displayedSnapshot.independentTaxPolicy()) {
            projectionRangeLabel.setText(displayedSnapshot.independentTaxDisclosure() + " | State tax: $"
                    + first.getStateIncomeTax().toPlainString());
            projectionRangeLabel.setTooltip(null);
        } else if (first.stateLocalTaxesDisabled()) {
            projectionRangeLabel.setText("State and local income taxes: Disabled ($0) | Residence: "
                    + first.getStateTaxJurisdiction() + " | Federal mode: "
                    + com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.completedMode(projection));
            projectionRangeLabel.setTooltip(null);
        } else if (first.arkansasValidationTax().isPresent()) {
            var arkansas = first.arkansasValidationTax().orElseThrow();
            var policy = arkansas.lowIncomePolicy();
            arkansasPolicyNotice.setText(policy == ArkansasLowIncomePolicy.STRICT
                    ? policy.label() : ArkansasLowIncomePolicy.REGULAR_TAX_DISCLOSURE);
            arkansasPolicyNotice.setVisible(true);
            projectionRangeLabel.setText("Projection: " + first.getCalendarYear() + " - " + last.getCalendarYear()
                    + "  |  " + years.size() + " years | "
                    + (arkansas.restoredHistory() ? "Arkansas retained history" : "Arkansas planning estimate"));
            var tooltip = new Tooltip("Arkansas statutory-cent retirement planning estimate. "
                    + "Future estimates hold reviewed parameters constant. " + policy.label() + ".\n\n"
                    + String.join("\n", arkansas.calculation().limitations()));
            tooltip.setWrapText(true);
            tooltip.setMaxWidth(650);
            projectionRangeLabel.setTooltip(tooltip);
        } else if (first.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.IA) {
            var tooltip = new Tooltip(String.join("\n", new com.daviddunn.retirementplanner.domain.tax.state.IowaProductionTaxCalculator()
                    .planningLimitations(first.getCalendarYear(), last.getCalendarYear())));
            tooltip.setWrapText(true);
            tooltip.setMaxWidth(650);
            projectionRangeLabel.setTooltip(tooltip);
        } else if (first.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AZ) {
            var limitations = years.stream()
                    .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AZ)
                    .flatMap(year -> year.stateTaxCalculation().orElseThrow().limitations().stream().limit(3))
                    .distinct().toList();
            var tooltip = new Tooltip(String.join("\n", limitations));
            tooltip.setWrapText(true);
            tooltip.setMaxWidth(650);
            projectionRangeLabel.setTooltip(tooltip);
        } else if (first.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.NC) {
            var limitations = years.stream()
                    .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.NC)
                    .flatMap(year -> year.stateTaxCalculation().orElseThrow().limitations().stream().filter(note -> !note.startsWith("Annual North Carolina base:")))
                    .distinct().toList();
            var tooltip = new Tooltip(String.join("\n", limitations));
            tooltip.setWrapText(true);
            tooltip.setMaxWidth(650);
            projectionRangeLabel.setTooltip(tooltip);
        } else if (first.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.KY) {
            var limitations = years.stream()
                    .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.KY)
                    .flatMap(year -> year.stateTaxCalculation().orElseThrow().limitations().stream().filter(note -> !note.startsWith("Annual Kentucky base:")))
                    .distinct().toList();
            var tooltip = new Tooltip(String.join("\n", limitations));
            tooltip.setWrapText(true);
            tooltip.setMaxWidth(650);
            projectionRangeLabel.setTooltip(tooltip);
        } else if (first.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.GA) {
            var limitations = years.stream()
                    .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.GA)
                    .flatMap(year -> year.stateTaxCalculation().orElseThrow().limitations().stream().filter(note -> !note.startsWith("Annual Georgia base:")))
                    .distinct().toList();
            var tooltip = new Tooltip(String.join("\n", limitations));
            tooltip.setWrapText(true);
            tooltip.setMaxWidth(650);
            projectionRangeLabel.setTooltip(tooltip);
        } else if (first.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.OK) {
            var limitations = years.stream()
                    .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.OK)
                    .flatMap(year -> year.stateTaxCalculation().orElseThrow().limitations().stream().filter(note -> !note.startsWith("Annual Oklahoma base:")))
                    .distinct().toList();
            var tooltip = new Tooltip(String.join("\n", limitations));
            tooltip.setWrapText(true);
            tooltip.setMaxWidth(650);
            projectionRangeLabel.setTooltip(tooltip);

        } else if (first.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AL) {
            var limitations = years.stream()
                    .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AL)
                    .flatMap(year -> year.stateTaxCalculation().orElseThrow().limitations().stream().filter(note -> !note.startsWith("Annual Alabama base:")))
                    .distinct().toList();
            var tooltip = new Tooltip(String.join("\n", limitations));
            tooltip.setWrapText(true);
            tooltip.setMaxWidth(650);
            projectionRangeLabel.setTooltip(tooltip);
        } else if (first.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MS) {
            var limitations = years.stream()
                    .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.MS)
                    .flatMap(year -> year.stateTaxCalculation().orElseThrow().limitations().stream().filter(note -> !note.startsWith("Annual Mississippi base:")))
                    .distinct().toList();
            var tooltip = new Tooltip(String.join("\n", limitations));
            tooltip.setWrapText(true);
            tooltip.setMaxWidth(650);
            projectionRangeLabel.setTooltip(tooltip);

        } else if (first.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.VA) {
            var limitations = years.stream()
                    .filter(year -> year.getStateTaxJurisdiction() == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.VA)
                    .flatMap(year -> year.stateTaxCalculation().orElseThrow().limitations().stream().filter(note -> !note.startsWith("Annual Virginia base:")))
                    .distinct().toList();
            var tooltip = new Tooltip(String.join("\n", limitations));
            tooltip.setWrapText(true);
            tooltip.setMaxWidth(650);
            projectionRangeLabel.setTooltip(tooltip);
        } else {
            projectionRangeLabel.setTooltip(null);
        }

        updateMetrics(years);
        updateCharts(years);

        projectionTable
                .getSelectionModel()
                .selectLast();
        // Comparison uses the complete horizons and is independent of the selected year.
        updateBaselineComparison();
    }

    public void setBreakEvenAnalysis(BreakEvenAnalysisResult analysis) {
        breakEvenAnalysis = analysis;
        breakEvenButton.setDisable((analysis == null || analysis.comparableYearCount() == 0) && !controller.canRequestBreakEven());
        refreshProjectionActions();
    }

    /** Refresh command eligibility without rebuilding charts or invoking an analysis. */
    public void refreshProjectionActions() {
        String swapReason = controller.projectionSwapUnavailableReason();
        swapProjectionsButton.setDisable(currentPlan != controller.getCurrentPlan() || !swapReason.isEmpty());
        swapProjectionsButton.setTooltip(new Tooltip(swapReason.isEmpty() ? "Exchange original saved projection roles; no calculation runs." : swapReason));
        boolean ready = currentPlan == controller.getCurrentPlan() && controller.canViewBaselineDetails(currentProjection);
        baselineDetailsButton.setDisable(!ready);
        baselineDetailsButton.setTooltip(new Tooltip(ready ? "View saved baseline inputs and frozen completed projection inputs."
                : "A baseline and an accepted current projection with a nonzero existing Baseline Comparison difference are required."));
    }


    private void loadAssumptions(
            RetirementPlan plan) {

        PlanningAssumptions assumptions =
                plan.getPlanningAssumptions();

        int length = assumptions.getProjectionLengthYears();
        int endYear = Math.addExact(assumptions.getProjectionStartDate().getYear(), length - 1);
        projectionLengthField.setText(Integer.toString(length));
        planningHorizonValue.setText("Through " + endYear + " · " + length + (length == 1 ? " year" : " years"));
        EconomicAssumptions economic =
                assumptions
                        .getEconomicAssumptions();
        BigDecimal reduction = economic.getSocialSecurityBenefitReductionPercent();
        if (reduction.signum() > 0) {
            socialSecurityReductionDisclosure.setText("Social Security reduction: "
                    + reduction.stripTrailingZeros().toPlainString() + "% beginning "
                    + economic.getSocialSecurityBenefitReductionEffectiveYear());
            socialSecurityReductionDisclosure.setManaged(true);
            socialSecurityReductionDisclosure.setVisible(true);
        } else {
            socialSecurityReductionDisclosure.setText("");
            socialSecurityReductionDisclosure.setVisible(false);
            socialSecurityReductionDisclosure.setManaged(false);
        }

        investmentReturnField.setText(
                percentForField(
                        economic
                                .getExpectedAnnualInvestmentReturn()));

        inflationField.setText(
                percentForField(
                        economic
                                .getGeneralInflationRate()));

        DeathScenarioAssumptions death =
                assumptions
                        .getDeathScenarioAssumptions();

        deathScenarioComboBox
                .getSelectionModel()
                .select(
                        deathScenarioDisplay(
                                death.getDeathScenario()));

        if (death.getDeathYear() != null) {

            deathYearField.setText(
                    death.getDeathYear()
                            .toString());

        } else {

            deathYearField.clear();
        }

        if (death.getSurvivorClaimingAge() != null) {

            survivorAgeComboBox
                    .getSelectionModel()
                    .select(
                            death.getSurvivorClaimingAge());

        } else {

            survivorAgeComboBox
                    .getSelectionModel()
                    .clearSelection();
        }

        updateDeathScenarioControls();
    }

    private String yearDetailsDisclosure() {
        var reduction = socialSecurityReductionText(displayedSnapshot);
        if (displayedSnapshot == null) return reduction;
        var federal = displayedSnapshot.yearlyFederalDisclosure();
        if (federal.isEmpty()) return reduction;
        return reduction == null ? federal : reduction + "\n" + federal;
    }

    static String socialSecurityReductionText(
            com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot snapshot) {
        if (snapshot == null) return null;
        var economic = snapshot.restoreInputs().getPlanningAssumptions().getEconomicAssumptions();
        var reduction = economic.getSocialSecurityBenefitReductionPercent();
        return reduction.signum() == 0 ? null : "Social Security benefit reduction: "
                + reduction.stripTrailingZeros().toPlainString() + "% beginning "
                + economic.getSocialSecurityBenefitReductionEffectiveYear();
    }


    private void updateMetrics(
            List<ProjectionYear> years) {

        ProjectionYear first =
                years.get(0);

        ProjectionYear last =
                years.get(
                        years.size() - 1);

        ProjectionYear peak =
                years.stream()
                        .max(
                                java.util.Comparator.comparing(
                                        ProjectionYear::
                                                getEndingInvestableAssets))
                        .orElse(last);

        endingAssetsValue.setText(
                compactMoney(
                        last.getEndingInvestableAssets()));

        endingAssetsDetail.setText(
                "Year "
                        + last.getCalendarYear()
                        + " • Age "
                        + last.getPrimaryPersonAge());

        peakAssetsValue.setText(
                UIFormatters.money(
                        peak.getEndingInvestableAssets()));

        peakAssetsDetail.setText(
                "Year "
                        + peak.getCalendarYear()
                        + " • Age "
                        + peak.getPrimaryPersonAge());

        estateValue.setText(
                compactMoney(
                        getTotalEstateValue(last)));

        estateDetail.setText(
                "Year "
                        + last.getCalendarYear()
                        + " • After estimated taxes");

        BigDecimal averageTaxRate =
                years.stream()
                        .map(
                                ProjectionYear::
                                        getCombinedEffectiveTaxRate)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add)
                        .divide(
                                BigDecimal.valueOf(
                                        years.size()),
                                6,
                                RoundingMode.HALF_UP);

        effectiveTaxRateValue.setText(
                UIFormatters.percent(
                        averageTaxRate));

        pdfAverageTaxRate = averageTaxRate;
        pdfHeirValue = getTotalEstateValue(last);
        taxRateDetail.setText(
                "Average over projection");

        NonInvestableAssetProjection
                lastNonInvestableProjection =
                nonInvestableAssetProjections
                        .stream()
                        .filter(projection ->
                                projection.getCalendarYear()
                                        == last.getCalendarYear())
                        .findFirst()
                        .orElse(null);

        BigDecimal endingNonInvestableAssets =
                lastNonInvestableProjection != null
                        ? lastNonInvestableProjection
                        .getTotalValue()
                        : BigDecimal.ZERO;

        BigDecimal totalNetWorth =
                last.getEndingInvestableAssets()
                        .add(endingNonInvestableAssets);

        nonInvestableAssetsValue.setText(
              compactMoney(
                        endingNonInvestableAssets));

        nonInvestableAssetsDetail.setText(
                "Year "
                        + last.getCalendarYear());

        netWorthValue.setText(
                compactMoney(
                        totalNetWorth));

        netWorthDetail.setText(
                "Year "
                        + last.getCalendarYear() +
                " • Investable + Non-Investable");
    }


    private void updateCharts(List<ProjectionYear> years) {
        var accepted = controller.getAcceptedProjectionChart(currentProjection);
        pdfChartModel = accepted != null ? accepted : com.daviddunn.retirementplanner.ui.charts.ProjectionChartModel.from(
                years, nonInvestableAssetProjections,
                com.daviddunn.retirementplanner.domain.breakeven.BreakEvenPlanSummary.from(currentPlan.getHousehold()), currentPlan.getAccountPortfolio().getAccounts());
        projectionChart.load(pdfChartModel);
    }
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


    private void clearMetrics() {

        endingAssetsValue.setText("-");
        peakAssetsValue.setText("-");
        estateValue.setText("-");
        effectiveTaxRateValue.setText("-");

        endingAssetsDetail.setText("");
        peakAssetsDetail.setText("");
        estateDetail.setText("");
        taxRateDetail.setText("");

        nonInvestableAssetsValue.setText("-");
        netWorthValue.setText("-");

        nonInvestableAssetsDetail.setText("");
        netWorthDetail.setText("");

    }


    private void clearCharts() {

        projectionChart.load(com.daviddunn.retirementplanner.ui.charts.ProjectionChartModel.empty());
    }


    private void applyEconomicAssumptions() {
        applyEconomicAssumptions(false);
    }

    private Runnable basicRecalculateAction = () -> { };
    private java.util.function.Consumer<PlanningAssumptions> independentRecalculate;
    private java.util.function.BooleanSupplier canRecalculate = () -> true;

    public void setRecalculationGuard(java.util.function.BooleanSupplier guard) {
        canRecalculate = java.util.Objects.requireNonNull(guard);
    }

    public void setIndependentRecalculateAction(java.util.function.Consumer<PlanningAssumptions> action) {
        independentRecalculate = java.util.Objects.requireNonNull(action);
    }

    public void setBasicRecalculateAction(Runnable action) {
        basicRecalculateAction = java.util.Objects.requireNonNull(action);
    }

    private void applyEconomicAssumptions(boolean recalculate) {
        if (currentPlan == null
                || economicAssumptionsHandler == null) {

            return;
        }

        try {

            BigDecimal investmentReturn =
                    parsePercent(
                            investmentReturnField
                                    .getText());

            BigDecimal generalInflation =
                    parsePercent(
                            inflationField
                                    .getText());

            PlanningAssumptions current =
                    currentPlan
                            .getPlanningAssumptions();

            EconomicAssumptions existingEconomic =
                    current
                            .getEconomicAssumptions();

            EconomicAssumptions updatedEconomic =
                    new EconomicAssumptions(
                            investmentReturn,
                            generalInflation,
                            existingEconomic
                                    .getHealthcareInflationRate(),
                            existingEconomic
                                    .getSocialSecurityColaRate(),
                            existingEconomic.getSocialSecurityBenefitReductionPercent(),
                            existingEconomic.getSocialSecurityBenefitReductionEffectiveYear())
                            .withSpousalInheritance(existingEconomic.getSpousalInheritance());

            PlanningAssumptions updated =
                    new PlanningAssumptions(
                            updatedEconomic,
                            current.getTaxAssumptions(),
                            current
                                    .getWithdrawalAssumptions(),
                            current
                                    .getDeathScenarioAssumptions(),
                            current
                                    .getProjectionLengthYears(),
                            current
                                    .getProjectionStartDate(), current.getStateTaxAssumptions());

            if (recalculate && currentPlan.getIndependentTaxPolicy() != null && independentRecalculate != null) {
                independentRecalculate.accept(updated);
                return;
            }
            economicAssumptionsHandler.accept(
                    updated);
            if (recalculate && controller.selectsFreshBasicEstimate()) basicRecalculateAction.run();

        } catch (Exception ex) {

            showError(
                    ex.getMessage() != null
                            ? ex.getMessage()
                            : "Please enter valid assumption values.");
        }
    }


    private BigDecimal parsePercent(
            String text) {

        String value =
                text
                        .trim()
                        .replace("%", "");

        return new BigDecimal(value)
                .divide(
                        new BigDecimal("100"),
                        8,
                        RoundingMode.HALF_UP);
    }


    private String percentForField(
            BigDecimal decimalRate) {

        return decimalRate
                .multiply(
                        new BigDecimal("100"))
                .setScale(
                        2,
                        RoundingMode.HALF_UP)
                .toPlainString();
    }


    private String deathScenarioDisplay(
            Enum<?> scenario) {

        return switch (scenario.name()) {

            case "PRIMARY_DIES" ->
                    "Primary Dies";

            case "SPOUSE_DIES" ->
                    "Spouse Dies";

            default ->
                    "Both Survive";
        };
    }


    private void showError(
            String message) {

        /*
         * Existing validation/status behavior remains
         * unchanged for now.
         */
        System.err.println(message);
    }


    private static Label createMetricValueLabel() {

        Label label =
                new Label("-");

        /*
         * Font/color now comes from CSS.
         */
        return label;
    }


    public void setOnEconomicAssumptionsApply(
            Consumer<PlanningAssumptions> handler) {

        this.economicAssumptionsHandler =
                handler;
    }


    public void setOnDeathScenarioApply(
            Consumer<PlanningAssumptions> handler) {

        this.deathScenarioHandler =
                handler;
    }


    private void applyRothConversion() {

        if (currentPlan == null
                || rothConversionHandler == null && rothConversionTransactionHandler == null) {

            return;
        }

        try {

            boolean enabled =
                    rothEnabledCheckBox.isSelected();

            /*
             * A plan with no Roth conversion request
             * intentionally loads with blank fields.
             * Disabling the feature must therefore not
             * require or parse those fields.
             */
            if (!enabled) {

                submitRothConversion(
                        com.daviddunn.retirementplanner.domain.roth.RothConversionConfiguration.disabled(
                                currentPlan.getRothConversionRequest()));

                return;
            }

            var saved = currentPlan.getRothConversionRequest();

            RothConversionStrategy strategy =
                    rothStrategyComboBox.getValue();

            if (strategy == null) {

                throw new IllegalArgumentException(
                        "Roth conversion strategy is required.");
            }

            String startYearText =
                    rothStartYearField
                            .getText()
                            .trim();

            if (startYearText.isEmpty()) {

                throw new IllegalArgumentException(
                        "Roth conversion start year is required.");
            }

            int startYear =
                    Integer.parseInt(
                            startYearText);

            BigDecimal annualAmount =
                    saved == null ? BigDecimal.ZERO : saved.getAnnualAmount();

            BigDecimal customTargetTaxableIncome =
                    null;

            /*
             * Only fixed-dollar conversions require
             * an annual amount from the user.
             */
            if (strategy ==
                    RothConversionStrategy.FIXED_AMOUNT) {

                annualAmount =
                        parseMoney(
                                rothAmountField
                                        .getText());
            }

            if (strategy ==
                    RothConversionStrategy
                            .CUSTOM_TAXABLE_INCOME_TARGET) {

                String targetText =
                        rothTargetTaxableIncomeField
                                .getText()
                                .trim();

                if (targetText.isEmpty()) {

                    throw new IllegalArgumentException(
                            "Target taxable income is required.");
                }

                customTargetTaxableIncome =
                        parseMoney(targetText);

                if (customTargetTaxableIncome.signum() < 0) {

                    throw new IllegalArgumentException(
                            "Target taxable income cannot be negative.");
                }
            }

            RothConversionFrequency frequency =
                    rothFrequencyComboBox.getValue();

            RothConversionStopRule stopRule =
                    rothStopRuleComboBox.getValue();

            if (frequency == null) {

                throw new IllegalArgumentException(
                        "Roth conversion frequency is required.");
            }

            if (!pendingRothSchedule.selected() && stopRule == null && (saved == null || saved.getStopRule() != null)) {

                throw new IllegalArgumentException(
                        "Roth conversion stop rule is required.");
            }

            RothConversionRequest request =
                    new RothConversionRequest(
                            enabled,
                            startYear,
                            annualAmount,
                            stopRule,
                            strategy,
                            frequency,
                            customTargetTaxableIncome, pendingRothSchedule.read(), pendingRothSchedule.readSourcePolicy());

            com.daviddunn.retirementplanner.domain.roth.RothConversionConfiguration.validateTransition(currentPlan, request);
            submitRothConversion(request);

        } catch (NumberFormatException ex) {

            showError(
                    "Roth conversion year and monetary values must be valid.");

        } catch (IllegalArgumentException ex) {

            showError(
                    ex.getMessage() != null
                            ? ex.getMessage()
                            : "Please enter valid Roth conversion values.");

        } catch (RuntimeException ex) {

            ex.printStackTrace();

            showError(
                    "Roth conversion changes could not be applied.");
        }
    }


    public void setOnRothConversionApply(
            Consumer<RothConversionRequest> handler) {

        this.rothConversionHandler =
                handler;
    }

    /** Installs the shared confirm-and-commit boundary used by the application window. */
    public void setRothConversionTransactionHandler(Predicate<RothConversionRequest> handler) {
        this.rothConversionTransactionHandler = handler;
    }

    private boolean submitRothConversion(RothConversionRequest request) {
        if (rothConversionTransactionHandler != null) {
            return rothConversionTransactionHandler.test(request);
        }
        if (rothConversionHandler != null) {
            rothConversionHandler.accept(request);
            return true;
        }
        return false;
    }


    private BigDecimal parseMoney(
            String text) {

        return new BigDecimal(
                text
                        .replace("$", "")
                        .replace(",", "")
                        .trim());
    }


    public void setOnSocialSecurityApply(
            Consumer<List<SocialSecurityUpdate>> handler) {

        this.socialSecurityHandler =
                handler;
    }

    public void setOnYearDoubleClick(
            Consumer<ProjectionYearDetailsRequest> handler) {

        this.yearDoubleClickHandler =
                handler;
    }

    /** Registers the action that opens the existing detailed projection view. */
    public void setOnYearlyDetailsRequested(Runnable handler) {
        yearlyDetailsHandler = handler;
    }

    public void setFederalOnly(java.util.function.BooleanSupplier federalOnly) {
        pendingRothSchedule.setFederalOnly(federalOnly);
    }

    public void markProjectionRetained() {
        String label = projectionRangeLabel.getText();
        if (currentProjection != null && !label.startsWith("Retained projection")) {
            projectionRangeLabel.setText("Retained projection (latest request refused) | " + label);
        }
    }

    public void setYearlyDetailsAvailable(boolean available) {
        yearlyDetailsButton.setDisable(!available);
        yearlyDetailsButton.setTooltip(new Tooltip(available
                ? "View the detailed year-by-year results for this projection."
                : "A completed projection is required to view yearly details."));
    }

    private void exportProjectionCsv() {

        if (currentProjection == null
                || currentProjection.isEmpty()) {

            showError(
                    "There is no projection available to export.");

            return;
        }

        FileChooser fileChooser =
                new FileChooser();

        fileChooser.setTitle(
                "Export Retirement Projection");

        fileChooser.setInitialFileName(
                "RetirementProjection.csv");

        FileChooser.ExtensionFilter csvFilter =
                new FileChooser.ExtensionFilter(
                        "CSV Files (*.csv)",
                        "*.csv");

        fileChooser.getExtensionFilters().add(
                csvFilter);

        Window window =
                getScene() == null
                        ? null
                        : getScene().getWindow();

        File selectedFile =
                fileChooser.showSaveDialog(window);

        if (selectedFile == null) {
            return;
        }

        Path file =
                selectedFile.toPath();

        /*
         * Make sure the user gets the expected
         * .csv extension.
         */
        if (!file
                .getFileName()
                .toString()
                .toLowerCase()
                .endsWith(".csv")) {

            file =
                    file.resolveSibling(
                            file.getFileName()
                                    .toString()
                                    + ".csv");
        }

        try {

            var original = controller.getAcceptedProjectionSnapshot();
            if (original != null && original.arkansasHistory() && currentProjection == controller.peekCurrentProjection()) {
                com.daviddunn.retirementplanner.app.export.ArkansasValidationReport.captureAccepted(currentProjection,
                        isLiveArkansasEstimate(currentProjection)).writeCsv(file);
            } else {
                projectionCsvExporter.export(currentProjection, nonInvestableAssetProjections, file);
            }

            showInformation(
                    "Projection exported successfully.",
                    file.toString());

        } catch (IOException ex) {

            ex.printStackTrace();

            showError(
                    "The projection could not be exported.");
        }
    }

    private void showInformation(
            String message,
            String details) {

        Alert alert =
                new Alert(
                        Alert.AlertType.INFORMATION);

        alert.setTitle(
                "Export Complete");

        alert.setHeaderText(
                message);

        alert.setContentText(
                details);

        alert.showAndWait();
    }

    private void showExportDialog() {

        Alert alert =
                new Alert(Alert.AlertType.NONE);

        alert.setTitle(
                "Export Projection");

        alert.setHeaderText(
                "Choose Export Format");

        alert.setContentText(
                "Select the format for your retirement projection.");

        ButtonType csvButton =
                new ButtonType("CSV");

        ButtonType pdfButton =
                new ButtonType("PDF");

        ButtonType cancelButton =
                new ButtonType(
                        "Cancel",
                        ButtonBar.ButtonData.CANCEL_CLOSE);

        alert.getButtonTypes().setAll(
                csvButton,
                pdfButton,
                cancelButton);

        Optional<ButtonType> result =
                alert.showAndWait();

        if (result.isEmpty()) {
            return;
        }

        if (result.get() == csvButton) {

            exportProjectionCsv();

        } else if (result.get() == pdfButton) {

            exportProjectionPdf();
        }
    }

    private void exportProjectionPdf() {

        if (currentProjection == null
                || currentProjection.isEmpty()) {

            showError(
                    "There is no projection available to export.");

            return;
        }
        Window window =
                getScene() == null
                        ? null
                        : getScene().getWindow();
        RetirementPlan selectedPlan = currentPlan;
        Projection selectedProjection = currentProjection;
        var selectedSnapshot = displayedSnapshot;
        AtomicReference<Projection> capturedProjection = new AtomicReference<>();
        projectionPdfWorkflow.start(new PdfExportWorkflowCoordinator.Request<>(
                window,
                "RetirementProjection.pdf",
                () -> currentPlan == selectedPlan && currentProjection == selectedProjection
                        && displayedSnapshot == selectedSnapshot && selectedPlan == controller.getCurrentPlan()
                        && selectedProjection != null && !selectedProjection.isEmpty(),
                () -> {
                    // Freeze all renderer inputs before dispatching background PDF I/O.
                    if (selectedSnapshot != null && selectedSnapshot.arkansasHistory()) {
                        capturedProjection.set(selectedProjection);
                        return new ProjectionPdfExportCapture(null, null, List.of(), null, selectedSnapshot.annual(),
                                isLiveArkansasEstimate(selectedProjection), selectedSnapshot.inheritancePlanningDisclosure()
                                        + (selectedSnapshot.restoreInputs().getHousehold().hasSpouse()
                                                ? " " + selectedSnapshot.taxableSurvivorshipDisclosure() : ""));
                    }
                    if (selectedProjection.getFirstYear().stateLocalTaxesDisabled()
                            && (selectedSnapshot == null || !selectedSnapshot.federalOnly())) {
                        throw new IllegalStateException("The displayed federal-only result has no matching accepted projection record. "
                                + "Select the saved result again or recalculate the current plan, then try again.");
                    }
                    var report = prepareProjectionPdfReport();
                    var capture = selectedSnapshot != null
                            ? new ProjectionPdfExportCapture(selectedSnapshot.restoreExecutionPlan(),
                                    selectedSnapshot.restoreProjection(), selectedSnapshot.restoreNonInvestable(),
                                    report, null, false, "")
                            : new ProjectionPdfExportCapture(new RetirementPlanScenarioCopyService().copy(selectedPlan),
                                    RetainedProjectionSnapshot.capture(selectedProjection).restoreProjection(),
                                    List.copyOf(nonInvestableAssetProjections), report, null, false, "");
                    capturedProjection.set(selectedProjection);
                    return capture;
                },
                (capture, destination) -> {
                    if (capture.arkansas() != null) {
                        com.daviddunn.retirementplanner.app.export.ArkansasValidationReport
                                .captureAccepted(capture.arkansas().restoreProjection(), capture.currentArkansas())
                                .writePdf(destination, capture.inheritanceDisclosure());
                    } else {
                        new ProjectionPdfExporter().export(capture.plan(), capture.projection(),
                                capture.nonInvestableAssets(), capture.report(), destination);
                    }
                },
                () -> capturedProjection.get() != null,
                (choice, path) -> {
                    // A completed file belongs to its frozen projection. Only claim success as current
                    // when that projection is still selected in this Summary.
                    if (choice == PdfExportChoice.SAVE && currentPlan == selectedPlan
                            && currentProjection == capturedProjection.get()
                            && controller.currentProjectionInputsMatch()) {
                        showInformation("Projection exported successfully.", path.toString());
                    }
                },
                failure -> com.daviddunn.retirementplanner.ui.pdf.PdfExportDialogs.showFailure(window, failure),
                busy -> {
                    exportButton.setDisable(busy || currentProjection == null || currentProjection.isEmpty());
                    exportButton.setGraphic(busy ? projectionPdfProgress : null);
                    exportButton.setAccessibleHelp(busy ? "PDF export is in progress." : null);
                }));
    }

    private record ProjectionPdfExportCapture(RetirementPlan plan, Projection projection,
            List<NonInvestableAssetProjection> nonInvestableAssets, ProjectionPdfReport report,
            RetainedProjectionSnapshot arkansas, boolean currentArkansas, String inheritanceDisclosure) { }

    private String frozenInheritanceDisclosure(Projection projection) {
        return displayedSnapshot != null && projection == currentProjection
                ? displayedSnapshot.inheritancePlanningDisclosure() : "";
    }

    private boolean isLiveArkansasEstimate(Projection projection) {
        return projection.getFirstYear().arkansasValidationTax().filter(tax -> !tax.restoredHistory()).isPresent()
                && controller.currentProjectionDeterministicallyApplicable();
    }

    private static PdfExportWorkflowCoordinator<ProjectionPdfExportCapture> createProjectionPdfWorkflow() {
        PdfExportWorkflowCoordinator.DestinationChooser chooser = (owner, suggested) -> {
            FileChooser fileChooser = new FileChooser();
            fileChooser.setTitle("Export Retirement Projection");
            fileChooser.setInitialFileName(suggested);
            fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("PDF Files (*.pdf)", "*.pdf"));
            if (!com.daviddunn.retirementplanner.ui.pdf.PdfExportDirectoryContext.prepare(fileChooser, owner)) return Optional.empty();
            File selected = fileChooser.showSaveDialog(owner);
            if (selected == null) return Optional.empty();
            Path file = selected.toPath();
            if (!file.getFileName().toString().toLowerCase().endsWith(".pdf")) {
                file = file.resolveSibling(file.getFileName().toString() + ".pdf");
            }
            return Optional.of(file);
        };
        return PdfExportWorkflowFactory.create("Export Retirement Projection", chooser);
    }

    /** Allow correction of a refused schedule even before the first accepted projection. */
    public void refreshRothEditor(RetirementPlan plan) {
        if (currentPlan != plan) load(plan, null, List.of());
        else loadRothConversion(plan);
    }

    private void loadRothConversion(
            RetirementPlan plan) {

        boolean keepDraft = rothDraftOwner == plan && rothLoadedFields != null
                && !rothLoadedFields.equals(rothUiFields())
                && com.daviddunn.retirementplanner.domain.roth.RothConversionConfiguration.same(
                        rothLoadedRequest, plan.getRothConversionRequest());
        if (keepDraft) {
            updateRothControls();
            return;
        }
        loadRothConversionFields(plan);
        rothDraftOwner = plan;
        rothLoadedRequest = plan.getRothConversionRequest();
        rothLoadedFields = rothUiFields();
    }

    private List<Object> rothUiFields() {
        return java.util.Arrays.asList(rothEnabledCheckBox.isSelected(), rothStrategyComboBox.getValue(),
                rothStartYearField.getText(), rothAmountField.getText(), rothTargetTaxableIncomeField.getText(),
                rothFrequencyComboBox.getValue(), rothStopRuleComboBox.getValue(), pendingRothSchedule.draftFields());
    }

    private void loadRothConversionFields(RetirementPlan plan) {
        pendingRothSchedule.load(plan);

        RothConversionRequest request =
                plan.getRothConversionRequest();

        if (request == null) {

            rothEnabledCheckBox.setSelected(false);

            rothStrategyComboBox
                    .getSelectionModel()
                    .select(
                            RothConversionStrategy.FIXED_AMOUNT);

            var draft = plan.getNewPlanRothSchedulingDraft();
            rothStartYearField.setText(pendingRothSchedule.selected() && draft != null ? Integer.toString(draft.getStartYear()) : "");
            rothAmountField.clear();
            rothTargetTaxableIncomeField.clear();

            rothFrequencyComboBox
                    .getSelectionModel()
                    .select(
                            pendingRothSchedule.selected() ? RothConversionFrequency.ANNUAL : RothConversionFrequency.ONE_TIME);

            rothStopRuleComboBox
                    .getSelectionModel()
                    .select(
                            RothConversionStopRule.FIRST_HOUSEHOLD_RMD);

            updateRothControls();

            return;
        }

        rothEnabledCheckBox.setSelected(
                request.isEnabled());

        rothStrategyComboBox
                .getSelectionModel()
                .select(
                        request.getStrategy());

        rothStartYearField.setText(
                Integer.toString(
                        request.getStartYear()));

        if (request.getStrategy()
                == RothConversionStrategy.FIXED_AMOUNT) {

            rothAmountField.setText(
                    request.getAnnualAmount()
                            .toPlainString());

        } else {

            rothAmountField.clear();
        }

        if (request.getStrategy()
                == RothConversionStrategy
                .CUSTOM_TAXABLE_INCOME_TARGET) {

            rothTargetTaxableIncomeField.setText(
                    request
                            .getCustomTargetTaxableIncome()
                            .toPlainString());

        } else {

            rothTargetTaxableIncomeField.clear();
        }

        rothFrequencyComboBox
                .getSelectionModel()
                .select(
                        request.getFrequency());

        if (request.getStopRule() != null) {

            rothStopRuleComboBox
                    .getSelectionModel()
                    .select(
                            request.getStopRule());
        } else {

            rothStopRuleComboBox
                    .getSelectionModel()
                    .clearSelection();
        }

        updateRothControls();
    }

    private VBox createSocialSecurityPanel() {

        Label heading =
                createPanelHeading(
                        "SOCIAL SECURITY",
                        FontAwesomeSolid.USER_CLOCK,
                        "assumption-title-blue");

        socialSecurityContainer
                .getStyleClass()
                .add("social-security-content");

        VBox box =
                new VBox(
                        10,
                        heading,
                        socialSecurityContainer,
                        applySocialSecurityButton);

        box.getStyleClass().add(
                "assumption-card");

        applySocialSecurityButton.setMaxWidth(
                Double.MAX_VALUE);

        applySocialSecurityButton.getStyleClass().add(
                "social-security-apply-button");

        return box;
    }

    private void loadSocialSecurity(
            RetirementPlan plan) {

        socialSecurityRequiredAttachments.forEach(RequiredFieldSupport.Attachment::close);
        socialSecurityRequiredAttachments.clear();

        socialSecurityContainer
                .getChildren()
                .clear();

        socialSecurityRows.clear();

        if (plan == null) {
            return;
        }

        addSocialSecuritySource(
                plan.getHousehold()
                        .getPrimaryPerson());

        plan.getHousehold().spouse().ifPresent(this::addSocialSecuritySource);
    }

    private void addSocialSecuritySource(
            Person person) {

        if (person == null) {
            return;
        }

        person.getIncomeSources()
                .stream()
                .filter(SocialSecurityIncome.class::isInstance)
                .map(SocialSecurityIncome.class::cast)
                .findFirst()
                .ifPresent(
                        socialSecurity ->
                                createSocialSecurityRow(
                                        person,
                                        socialSecurity));
    }

    private static final class SocialSecurityRow {

        private final Person person;
        private final SocialSecurityIncome source;
        private final ComboBox<Integer> claimingAgeCombo;
        private final Label benefitLabel;

        private SocialSecurityRow(
                Person person,
                SocialSecurityIncome source,
                ComboBox<Integer> claimingAgeCombo,
                Label benefitLabel) {

            this.person = person;
            this.source = source;
            this.claimingAgeCombo = claimingAgeCombo;
            this.benefitLabel = benefitLabel;
        }
    }

    public static final class SocialSecurityUpdate {

        private final Person person;
        private final SocialSecurityIncome source;

        public SocialSecurityUpdate(
                Person person,
                SocialSecurityIncome source) {

            this.person = person;
            this.source = source;
        }

        public Person getPerson() {
            return person;
        }

        public SocialSecurityIncome getSource() {
            return source;
        }
    }

    private void createSocialSecurityRow(
            Person person,
            SocialSecurityIncome socialSecurity) {
        Label personLabel =
                new Label(
                        person.getFirstName()
                                + " — Claiming Age");

        personLabel.getStyleClass().add(
                "assumption-person-label");

        ComboBox<Integer> ageCombo =
                new ComboBox<>();

        ageCombo.getItems().addAll(
                62,
                63,
                64,
                65,
                66,
                67,
                68,
                69,
                70);





        ageCombo.setPrefWidth(70);
        ageCombo.setMaxWidth(70);

        ageCombo.setValue(
                socialSecurity.getClaimingAge());

        InputHelp.install(ageCombo, PlanningInputHelp.CLAIMING_AGE);
        InputHelp.link(personLabel, ageCombo);
        socialSecurityRequiredAttachments.add(RequiredFieldSupport.attach(personLabel, ageCombo));

        Label benefitLabel =
                new Label();

        benefitLabel.getStyleClass().add(
                "assumption-value");

        updateSocialSecurityPreview(
                person,
                socialSecurity,
                ageCombo,
                benefitLabel);

        ageCombo.valueProperty()
                .addListener(
                        (observable,
                         oldValue,
                         newValue) -> {

                            if (newValue == null) {
                                return;
                            }

                            updateSocialSecurityPreview(
                                    person,
                                    socialSecurity,
                                    ageCombo,
                                    benefitLabel);
                        });

        GridPane grid =
                createTwoColumnGrid();

        grid.add(
                personLabel,
                0,
                0);

        grid.add(
                ageCombo,
                1,
                0);

        Label benefitLabelTitle =
                new Label("Monthly Benefit\n("
                        + socialSecurity.getBenefitValuationYear()
                        + " dollars)");
        benefitLabelTitle.setWrapText(true);

        benefitLabelTitle.getStyleClass().add(
                "assumption-label");

        grid.add(
                benefitLabelTitle,
                0,
                1);

        grid.add(
                benefitLabel,
                1,
                1);

        socialSecurityContainer
                .getChildren()
                .add(grid);

        socialSecurityRows.add(
                new SocialSecurityRow(
                        person,
                        socialSecurity,
                        ageCombo,
                        benefitLabel));

    }

    /** Releases required-indicator listeners when the main application discards this view. */
    public void dispose() {
        requiredFieldAttachments.forEach(RequiredFieldSupport.Attachment::close);
        requiredFieldAttachments.clear();
        socialSecurityRequiredAttachments.forEach(RequiredFieldSupport.Attachment::close);
        socialSecurityRequiredAttachments.clear();
    }

    private void updateSocialSecurityPreview(
            Person person,
            SocialSecurityIncome socialSecurity,
            ComboBox<Integer> ageCombo,
            Label benefitLabel) {
        // Annual projections and analyzers apply their own authoritative payment-year COLA.
        SocialSecurityBenefitPreview.update(
                person, socialSecurity, ageCombo.getValue(), benefitLabel);
    }

    private void applySocialSecurity() {

        if (currentPlan == null ||
                socialSecurityHandler == null) {

            return;
        }

        try {

            List<SocialSecurityUpdate> updatedSources =
                    new ArrayList<>();

            for (SocialSecurityRow row :
                    socialSecurityRows) {

                Integer claimingAge =
                        row.claimingAgeCombo.getValue();

                if (claimingAge == null) {
                    continue;
                }

                SocialSecurityIncome current =
                        row.source;

                LocalDate newStartDate =
                        SocialSecurityBenefitStartDateCalculator
                                .calculate(
                                        row.person,
                                        claimingAge)
                                .orElse(null);

                if (newStartDate == null) {
                    continue;
                }

                SocialSecurityIncome updated =
                        new SocialSecurityIncome(
                                current.getName(),
                                current.getOwnership(),
                                newStartDate,
                                current.getEndDate(),
                                current.getFullRetirementMonthlyBenefit(),
                                claimingAge,
                                current.getAnnualColaRate(),
                                current.getBenefitValuationYear());

                updatedSources.add(
                        new SocialSecurityUpdate(
                                row.person,
                                updated));
            }

            socialSecurityHandler.accept(
                    updatedSources);

        } catch (Exception ex) {

            ex.printStackTrace();

            showError(
                    "Unable to apply Social Security changes.");
        }
    }

    private BigDecimal getNonInvestableAssetValue(
            int calendarYear) {

        return nonInvestableAssetProjections
                .stream()
                .filter(projection ->
                        projection.getCalendarYear()
                                == calendarYear)
                .findFirst()
                .map(NonInvestableAssetProjection::
                        getTotalValue)
                .orElse(BigDecimal.ZERO);
    }

    private BigDecimal getTotalEstateValue(
            ProjectionYear projectionYear) {

        BigDecimal afterTaxEstateValue =
                projectionYear.getAfterTaxEstateValue();

        BigDecimal nonInvestableValue =
                getNonInvestableAssetValue(
                        projectionYear.getCalendarYear());

        return afterTaxEstateValue
                .add(nonInvestableValue);
    }

    private BigDecimal getNetWorth(
            ProjectionYear projectionYear) {

        BigDecimal investableAssets =
                projectionYear.getEndingInvestableAssets();

        BigDecimal nonInvestableAssets =
                getNonInvestableAssetValue(
                        projectionYear.getCalendarYear());

        return investableAssets
                .add(nonInvestableAssets);
    }

    private String compactMoney(
            BigDecimal value) {

        if (value == null) {
            return null;
        }

        BigDecimal absolute =
                value.abs();

        if (absolute.compareTo(
                new BigDecimal("1000000")) >= 0) {

            return value
                    .divide(
                            new BigDecimal("1000000"),
                            1,
                            RoundingMode.HALF_UP)
                    .toPlainString()
                    + "M";
        }

        if (absolute.compareTo(
                new BigDecimal("1000")) >= 0) {

            return value
                    .divide(
                            new BigDecimal("1000"),
                            0,
                            RoundingMode.HALF_UP)
                    .toPlainString()
                    + "K";
        }

        return value
                .setScale(
                        0,
                        RoundingMode.HALF_UP)
                .toPlainString();
    }

    private String formatPercentChange(
            BigDecimal baseline,
            BigDecimal change) {

        if (baseline.compareTo(
                BigDecimal.ZERO) == 0) {

            return "N/A";
        }

        BigDecimal percentChange =
                change
                        .divide(
                                baseline,
                                6,
                                RoundingMode.HALF_UP)
                        .multiply(
                                BigDecimal.valueOf(100));

        String sign =
                percentChange.compareTo(
                        BigDecimal.ZERO) > 0
                        ? "+"
                        : "";

        return sign
                + percentChange
                .setScale(
                        1,
                        RoundingMode.HALF_UP)
                .toPlainString()
                + "%";
    }

}
