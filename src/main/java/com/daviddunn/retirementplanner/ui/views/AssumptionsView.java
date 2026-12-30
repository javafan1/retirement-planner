package com.daviddunn.retirementplanner.ui.views;

import com.daviddunn.retirementplanner.domain.model.ArkansasLowIncomePolicy;
import com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;

import com.daviddunn.retirementplanner.domain.income.Pension;
import com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode;
import com.daviddunn.retirementplanner.domain.tax.state.AlabamaPensionPreflight;
import com.daviddunn.retirementplanner.ui.controls.AlabamaPensionNotice;

import com.daviddunn.retirementplanner.ui.controls.InputHelp;
import com.daviddunn.retirementplanner.ui.controls.RequiredFieldSupport;
import com.daviddunn.retirementplanner.ui.wizard.WizardFieldRow;
import com.daviddunn.retirementplanner.ui.help.PlanningInputHelp;
import com.daviddunn.retirementplanner.domain.model.DeathScenario;
import com.daviddunn.retirementplanner.domain.model.DeathScenarioAssumptions;
import com.daviddunn.retirementplanner.domain.model.EconomicAssumptions;
import com.daviddunn.retirementplanner.domain.model.PlanningAssumptions;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption;
import com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption.Treatment;
import com.daviddunn.retirementplanner.app.projection.SpousalInheritancePlanningEvidence;
import com.daviddunn.retirementplanner.app.projection.TaxPolicyResolution;
import com.daviddunn.retirementplanner.domain.model.TaxAssumptions;
import com.daviddunn.retirementplanner.domain.income.SocialSecurityIncome;
import com.daviddunn.retirementplanner.domain.income.SocialSecurityBenefitStartDateCalculator;
import com.daviddunn.retirementplanner.domain.income.SurvivorBenefitClaimingPolicy;
import com.daviddunn.retirementplanner.domain.model.Person;
import com.daviddunn.retirementplanner.ui.help.HelpText;
import com.daviddunn.retirementplanner.ui.rmd.OpeningRmdWorkflowService;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.value.ObservableBooleanValue;
import javafx.geometry.Insets;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.RadioButton;
import javafx.scene.control.Separator;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.control.TitledPane;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Objects;
import java.util.function.Supplier;

public class AssumptionsView extends VBox {

    /*
     * Projection assumptions.
     */
    private final DatePicker projectionStartDatePicker;
    private final TextField projectionLengthField;

    /*
     * Death scenario assumptions.
     */
    private final ComboBox<DeathScenario>
            deathScenarioComboBox;

    private final TextField deathYearField;
    private final Label survivorAgeLabel = new Label("Survivor Benefit Claiming Age");

    private final ComboBox<Integer>
            survivorClaimingAgeComboBox;

    private final TextField postDeathExpenseFactorField;

    /*
     * Economic assumptions.
     */
    private final TextField investmentReturnField;
    private final TextField inflationRateField;
    private final TextField healthcareInflationField;
    private final TextField socialSecurityColaField;
    private final TextField socialSecurityBenefitReductionField;
    private final TextField socialSecurityBenefitReductionYearField;
    private final ObservableBooleanValue socialSecurityReductionPercentRequired;
    private final ObservableBooleanValue socialSecurityReductionYearRequired;
    private static final String SOCIAL_SECURITY_REDUCTION_OPTIONAL_HELP =
            "Optional. Leave both fields blank to use full scheduled Social Security benefits. "
                    + "If either field is entered, both are required.";
    private final VBox socialSecurityBenefitRows = new VBox(8);
    private final List<SocialSecurityDraftRow> socialSecurityDraftRows = new ArrayList<>();
    private VBox socialSecurityBenefitsCard;

    /*
     * Tax assumptions.
     */
    private final ComboBox<com.daviddunn.retirementplanner.domain.rules.FilingStatus> filingStatusComboBox = new ComboBox<>();
    private final ComboBox<com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction> stateJurisdictionComboBox = new ComboBox<>();
    private final ComboBox<ArkansasLowIncomePolicy> arkansasLowIncomePolicy = new ComboBox<>();
    private final AlabamaPensionNotice alabamaPensionNotice = new AlabamaPensionNotice("assumptions-alabama-pension-notice");
    private final Label horizonLabel = new Label();
    private final TextField federalBracketGrowthField;
    private final TextField standardDeductionGrowthField;
    private final TextField futureFederalMarginalRateAdjustmentField;
    private final TextField futureFederalMarginalRateEffectiveYearField;
    private final TextField stateIncomeTaxRateField;
    private final TextField localIncomeTaxRateField;
    private final TextField estimatedHeirTaxRateField;

    private final Label statusLabel;
    private final java.util.Map<Control, WizardFieldRow> guidedRows = new java.util.HashMap<>();
    private final List<RequiredFieldSupport.Attachment> requiredFieldAttachments = new ArrayList<>();
    private final java.util.Map<Control, RequiredFieldSupport.Attachment> requiredAttachmentsByControl =
            new java.util.IdentityHashMap<>();
    private final List<RequiredFieldSupport.Attachment> socialSecurityRequiredAttachments = new ArrayList<>();
    private final SimpleBooleanProperty coupleHousehold = new SimpleBooleanProperty();
    private final TitledPane guidedAdvanced = new TitledPane();
    private final Button openingRmdButton;

    private final Button applyButton = new Button("Apply");
    private final Button cancelButton = new Button("Cancel");
    private final ToggleGroup inheritanceChoices = new ToggleGroup();
    private final Label inheritanceNotice = new Label();
    private final VBox inheritanceControls = createInheritanceControls();
    private final ReadOnlyBooleanWrapper dirty = new ReadOnlyBooleanWrapper();
    private boolean loading;
    private final boolean guidedCreation;
    private RetirementPlan currentPlan;
    private PlanningModeView planningMode;
    private final BasicStateTaxEstimatorPane basicStateEstimator = new BasicStateTaxEstimatorPane();
    private boolean savedTaxPreference = true;
    private java.util.function.BooleanSupplier taxPreference = () -> savedTaxPreference;
    private java.util.function.Consumer<Boolean> saveTaxPreference = enabled -> savedTaxPreference = enabled;
    private boolean calculationModeEdited;
    private boolean planEdits;
    private java.util.function.BooleanSupplier taxConfigurationReady = () -> true;

    public void setTaxConfigurationReady(java.util.function.BooleanSupplier ready) {
        taxConfigurationReady = Objects.requireNonNull(ready);
    }

    private boolean lastApplyChangedTaxConfiguration;
    public boolean lastApplyChangedTaxConfiguration() { return lastApplyChangedTaxConfiguration; }

    /*
     * MainWindow registers a callback here so
     * projections can be refreshed whenever
     * assumptions change.
     */
    private Runnable onPlanChanged;
    private Runnable onOpeningRmdRequested;
    private Runnable onWorkspaceEditCompleted;

    public AssumptionsView() {

        this(false);
    }

    /** Compact initial-plan presentation, using the same inputs, parser and atomic apply path. */
    public AssumptionsView(boolean guidedCreation) {

        this.guidedCreation = guidedCreation;

        setPadding(new Insets(20));
        setSpacing(15);

        /*
         * Projection fields.
         */
        projectionStartDatePicker =
                new DatePicker();

        projectionLengthField =
                new TextField();

        /*
         * Death scenario fields.
         */
        deathScenarioComboBox =
                new ComboBox<>();

        deathScenarioComboBox
                .getItems()
                .addAll(
                        DeathScenario.values());

        deathYearField =
                new TextField();

        survivorClaimingAgeComboBox =
                new ComboBox<>();

        deathScenarioComboBox
                .valueProperty()
                .addListener(
                        (observable,
                         oldValue,
                         newValue) ->
                                updateDeathScenarioFields());

        postDeathExpenseFactorField =
                new TextField("100");

        /*
         * Economic fields.
         */
        investmentReturnField =
                new TextField();

        inflationRateField =
                new TextField();

        healthcareInflationField =
                new TextField();

        socialSecurityColaField =
                new TextField();

        socialSecurityBenefitReductionField = new TextField();
        socialSecurityBenefitReductionField.setId("social-security-benefit-reduction-percent");
        socialSecurityBenefitReductionYearField = new TextField();
        socialSecurityBenefitReductionYearField.setId("social-security-benefit-reduction-year");
        socialSecurityReductionPercentRequired = javafx.beans.binding.Bindings.createBooleanBinding(
                () -> socialSecurityBenefitReductionField.getText().isBlank()
                        && !socialSecurityBenefitReductionYearField.getText().isBlank(),
                socialSecurityBenefitReductionField.textProperty(),
                socialSecurityBenefitReductionYearField.textProperty());
        socialSecurityReductionYearRequired = javafx.beans.binding.Bindings.createBooleanBinding(
                () -> !socialSecurityBenefitReductionField.getText().isBlank()
                        && socialSecurityBenefitReductionYearField.getText().isBlank(),
                socialSecurityBenefitReductionField.textProperty(),
                socialSecurityBenefitReductionYearField.textProperty());

        /*
         * Tax fields.
         */
        federalBracketGrowthField =
                new TextField();

        standardDeductionGrowthField =
                new TextField();

        futureFederalMarginalRateAdjustmentField =
                new TextField();

        futureFederalMarginalRateEffectiveYearField =
                new TextField();

        stateIncomeTaxRateField =
                new TextField();

        localIncomeTaxRateField =
                new TextField();

        estimatedHeirTaxRateField =
                new TextField();

        statusLabel =
                new Label();

        applyButton.setOnAction(e -> {
            if (hasPendingTaxConfiguration()) {
                statusLabel.setText("Use Apply Configuration or Cancel in Tax Configuration first.");
                return;
            }
            if (applyChanges() && onWorkspaceEditCompleted != null) onWorkspaceEditCompleted.run();
        });
        cancelButton.setOnAction(e -> {
            cancelChanges();
            if (onWorkspaceEditCompleted != null) onWorkspaceEditCompleted.run();
        });
        applyButton.disableProperty().bind(dirty.not());
        cancelButton.disableProperty().bind(dirty.not());

        openingRmdButton =
                new Button("Opening RMD Information...");

        openingRmdButton.setOnAction(
                e -> requestOpeningRmdInformation());

        GridPane grid =
                new GridPane();

        grid.setHgap(10);
        grid.setVgap(10);

        int row = 0;


        /*
         * =================================================
         * Projection
         * =================================================
         */

        Label projectionHeading =
                new Label("Planning Horizon");

        projectionHeading.setStyle(
                "-fx-font-weight: bold;");

        grid.add(
                projectionHeading,
                0,
                row++,
                3,
                1);

        grid.add(
                new Separator(),
                0,
                row++,
                3,
                1);

        grid.add(
                new Label("Projection Start Date:"),
                0,
                row);

        grid.add(
                projectionStartDatePicker,
                1,
                row++);

        horizonLabel.setText("Assumed second death / end of household projection:");
        grid.add(
                horizonLabel,
                0,
                row);

        grid.add(new HBox(8, projectionLengthField, new Label("years")), 1, row++);

        grid.add(
                openingRmdButton,
                1,
                row++);


        grid.add(
                new Label("Household survival scenario:"),
                0,
                row);

        grid.add(
                deathScenarioComboBox,
                1,
                row++);

        grid.add(
                new Label("Death Year:"),
                0,
                row);

        grid.add(
                deathYearField,
                1,
                row++);

        grid.add(
                survivorAgeLabel,
                0,
                row);

        grid.add(
                survivorClaimingAgeComboBox,
                1,
                row++);

        grid.add(
                new Label("Post-Death Expense Factor (%):"),
                0,
                row);

        grid.add(
                postDeathExpenseFactorField,
                1,
                row++);

        if (guidedCreation) {
            grid.add(inheritanceControls, 0, row++, 2, 1);
        }

        /*
         * =================================================
         * Economic Assumptions
         * =================================================
         */

        Label economicHeading =
                new Label("Economic Assumptions");

        economicHeading.setStyle(
                "-fx-font-weight: bold;");

        grid.add(
                economicHeading,
                0,
                row++,
                3,
                1);

        grid.add(
                new Separator(),
                0,
                row++,
                3,
                1);

        grid.add(
                new Label(
                        "Annual Investment Return (%):"),
                0,
                row);

        grid.add(
                investmentReturnField,
                1,
                row++);

        grid.add(
                new Label(
                        "General Inflation Rate (%):"),
                0,
                row);

        grid.add(
                inflationRateField,
                1,
                row++);

        grid.add(
                new Label(
                        "Healthcare Inflation Rate (%):"),
                0,
                row);

        grid.add(
                healthcareInflationField,
                1,
                row++);

        grid.add(
                new Label(
                        "Social Security COLA (%):"),
                0,
                row);

        grid.add(
                socialSecurityColaField,
                1,
                row++);

        grid.add(new Label("Social Security Benefit Reduction (%):"), 0, row);
        grid.add(socialSecurityBenefitReductionField, 1, row++);
        grid.add(new Label("Reduction Effective Year:"), 0, row);
        grid.add(socialSecurityBenefitReductionYearField, 1, row++);

        /*
         * =================================================
         * Tax Assumptions
         * =================================================
         */

        Label taxHeading =
                new Label("Tax Assumptions");

        taxHeading.setStyle(
                "-fx-font-weight: bold;");

        grid.add(
                taxHeading,
                0,
                row++,
                3,
                1);

        grid.add(
                new Separator(),
                0,
                row++,
                3,
                1);

        filingStatusComboBox.getItems().setAll(com.daviddunn.retirementplanner.domain.rules.FilingStatus.values());
        filingStatusComboBox.setId("filing-status");
        InputHelp.install(filingStatusComboBox, "Configured tax filing status used for tax and Medicare/IRMAA calculations. Select it independently of whether this plan includes a spouse. Existing modeled survivor-year transitions still apply to couple death scenarios.");
        grid.add(new Label("Filing Status:"), 0, row);
        grid.add(filingStatusComboBox, 1, row++);
        filingStatusComboBox.valueProperty().addListener((observable, oldValue, newValue) -> updateDirty());
        refreshResidenceChoices(true);
        stateJurisdictionComboBox.setVisibleRowCount(11);
        enableStateSearch();
        stateJurisdictionComboBox.setId("state-of-residence");
        InputHelp.install(stateJurisdictionComboBox, "Full-year residence for every projection year. Michigan uses the modeled retirement rules; Alaska, Florida, Nevada, New Hampshire, South Dakota, Tennessee, Texas and Wyoming have no modeled individual state income tax under validated 2026 rules, projected forward without tax-law forecasting. Illinois subtracts assessed federally taxable qualified retirement income; unassessed pension qualification is conservatively taxable. Pennsylvania supports ordinary IRA retirement receipts, complete IRA-to-Roth IRA transfers, Social Security and ordinary investments; missing plan qualification or basis/history makes the projection unavailable. Illinois and Pennsylvania use the 2026 baseline without future indexing. Arizona uses a bounded full-year domestic Single/MFJ planning estimate. Federally taxable Social Security is subtracted; ordinary retirement income and taxable Roth conversions remain taxable. Brokerage proceeds are not automatically taxable income; Arizona uses modeled taxable investment income. Unmodeled realized gains may cause actual tax to be higher, while omitted qualifying Arizona gain subtractions may overestimate tax. Government/military pension exclusions, special bond adjustments, itemization and dependent/refundable credits are outside the estimate. Arizona holds baseline state parameters nominally fixed for planning, with the temporary senior subtraction ending after 2028. Local taxes, part-year moves and income sourced to other states are not modeled. " + String.join(" ", com.daviddunn.retirementplanner.domain.tax.state.NorthCarolinaProductionTaxCalculator.planningLimitations(2026, 2026)) + " " + String.join(" ", com.daviddunn.retirementplanner.domain.tax.state.KentuckyProductionTaxCalculator.planningLimitations(2026, 2026)) + " " + String.join(" ", com.daviddunn.retirementplanner.domain.tax.state.GeorgiaProductionTaxCalculator.planningLimitations(2026, 2026)) + " " + String.join(" ", com.daviddunn.retirementplanner.domain.tax.state.VirginiaProductionTaxCalculator.planningLimitations(2026, 2026)) + " " + String.join(" ", com.daviddunn.retirementplanner.domain.tax.state.OklahomaProductionTaxCalculator.planningLimitations(2026, 2026)) + " " + String.join(" ", com.daviddunn.retirementplanner.domain.tax.state.MississippiProductionTaxCalculator.planningLimitations(2026, 2026)) + " " + String.join(" ", com.daviddunn.retirementplanner.domain.tax.state.AlabamaProductionTaxCalculator.planningLimitations(2026, 2026)) + " Arkansas uses the reviewed statutory schedule at cents precision. Future years use fixed reviewed parameters. Verify employer pension origin from the plan documents. The estimate is unavailable when retirement source, timing, basis, additional tax, or low-income rules require material evidence.");
        Label stateLabel = new Label(guidedCreation ? "State of Residence" : "Designated State");
        stateLabel.setLabelFor(stateJurisdictionComboBox);
        grid.add(stateLabel, 0, row);
        Label requiredLegend = guidedCreation
                ? new Label("* Required") : RequiredFieldSupport.createLegend();
        requiredLegend.setId("assumptions-required-legend");
        grid.add(requiredLegend, 2, row);
        grid.add(stateJurisdictionComboBox, 1, row++);
        stateJurisdictionComboBox.valueProperty().addListener((observable, oldValue, newValue) -> {
            updateDirty();
            if (!loading && planningMode != null) planningMode.render();
        });
        grid.add(
                new Label(
                        "Federal Tax Bracket Growth (%):"),
                0,
                row);

        grid.add(
                federalBracketGrowthField,
                1,
                row++);

        grid.add(
                new Label(
                        "Standard Deduction Growth (%):"),
                0,
                row);

        grid.add(
                standardDeductionGrowthField,
                1,
                row++);

        grid.add(
                new Label(
                        "Future Federal Tax Rate Change (% points):"),
                0,
                row);

        grid.add(
                futureFederalMarginalRateAdjustmentField,
                1,
                row++);

        grid.add(
                new Label("Effective Year:"),
                0,
                row);

        grid.add(
                futureFederalMarginalRateEffectiveYearField,
                1,
                row++);

        grid.add(
                new Label(
                        "Legacy State Income Tax Rate (%):"),
                0,
                row);

        grid.add(
                stateIncomeTaxRateField,
                1,
                row++);

        grid.add(
                new Label(
                        "Local Income Tax Rate (%):"),
                0,
                row);

        grid.add(
                localIncomeTaxRateField,
                1,
                row++);

        grid.add(
                new Label(
                        "Estimated Heir Tax Rate (%):"),
                0,
                row);

        grid.add(
                estimatedHeirTaxRateField,
                1,
                row++);

        InputHelp.install(projectionStartDatePicker, PlanningInputHelp.START);
        InputHelp.install(projectionLengthField, HelpText.PLANNING_HORIZON);
        InputHelp.link(horizonLabel, projectionLengthField);
        InputHelp.install(deathScenarioComboBox, PlanningInputHelp.DEATH_SCENARIO);
        InputHelp.install(deathYearField, PlanningInputHelp.DEATH_YEAR);
        InputHelp.install(postDeathExpenseFactorField, PlanningInputHelp.EXPENSE_FACTOR);
        InputHelp.install(investmentReturnField, HelpText.INVESTMENT_RETURN);
        InputHelp.install(inflationRateField, HelpText.GENERAL_INFLATION);
        InputHelp.install(healthcareInflationField, HelpText.HEALTHCARE_INFLATION);
        InputHelp.install(socialSecurityColaField, HelpText.SOCIAL_SECURITY_COLA);
        String reductionHelp = "Allows you to model a potential future reduction in Social Security retirement and survivor benefits. Enter the percentage by which benefits would decrease and the calendar year when the reduction would begin. The reduction is assumed to remain in effect for all subsequent years. This is a planning scenario, not an enacted change to Social Security law. A value of 0% uses currently scheduled benefits. Leave both fields blank to use full scheduled benefits; if either field is entered, both are required.";
        InputHelp.install(socialSecurityBenefitReductionField, reductionHelp);
        InputHelp.install(socialSecurityBenefitReductionYearField, reductionHelp);
        InputHelp.install(federalBracketGrowthField, PlanningInputHelp.BRACKET_GROWTH);
        InputHelp.install(standardDeductionGrowthField, PlanningInputHelp.DEDUCTION_GROWTH);
        InputHelp.install(futureFederalMarginalRateAdjustmentField, PlanningInputHelp.RATE_CHANGE);
        InputHelp.install(futureFederalMarginalRateEffectiveYearField, PlanningInputHelp.RATE_YEAR);
        InputHelp.install(stateIncomeTaxRateField, PlanningInputHelp.STATE_RATE);
        InputHelp.install(localIncomeTaxRateField, PlanningInputHelp.LOCAL_RATE);
        InputHelp.install(estimatedHeirTaxRateField, PlanningInputHelp.HEIR_RATE);
        InputHelp.install(openingRmdButton, PlanningInputHelp.OPENING_RMD);
        InputHelp.linkGridLabels(grid);
        InputHelp.link(horizonLabel, projectionLengthField);
        InputHelp.link(survivorAgeLabel, survivorClaimingAgeComboBox);
        attachRequired(grid, projectionStartDatePicker);
        attachRequired(grid, projectionLengthField);
        attachRequired(grid, postDeathExpenseFactorField);
        attachRequired(grid, investmentReturnField);
        attachRequired(grid, inflationRateField);
        attachRequired(grid, healthcareInflationField);
        attachRequired(grid, socialSecurityColaField);
        attachRequired(grid, socialSecurityBenefitReductionField, socialSecurityReductionPercentRequired);
        attachRequired(grid, socialSecurityBenefitReductionYearField, socialSecurityReductionYearRequired);
        attachRequired(grid, filingStatusComboBox);
        requiredFieldAttachments.add(RequiredFieldSupport.attach(stateLabel, stateJurisdictionComboBox));
        attachRequired(grid, federalBracketGrowthField);
        attachRequired(grid, standardDeductionGrowthField);
        attachRequired(grid, stateIncomeTaxRateField);
        attachRequired(grid, localIncomeTaxRateField);
        attachRequired(grid, estimatedHeirTaxRateField);
        var rateChangeActive = javafx.beans.binding.Bindings.createBooleanBinding(
                () -> !futureFederalMarginalRateAdjustmentField.getText().isBlank()
                        || !futureFederalMarginalRateEffectiveYearField.getText().isBlank(),
                futureFederalMarginalRateAdjustmentField.textProperty(),
                futureFederalMarginalRateEffectiveYearField.textProperty());
        attachRequired(grid, futureFederalMarginalRateAdjustmentField, rateChangeActive);
        attachRequired(grid, futureFederalMarginalRateEffectiveYearField, rateChangeActive);
        var activeDeathScenario = javafx.beans.binding.Bindings.createBooleanBinding(
                () -> coupleHousehold.get() && deathScenarioComboBox.getValue() != null
                        && deathScenarioComboBox.getValue() != DeathScenario.BOTH_SURVIVE,
                coupleHousehold, deathScenarioComboBox.valueProperty());
        attachRequired(grid, deathScenarioComboBox, coupleHousehold);
        attachRequired(grid, deathYearField, activeDeathScenario);
        attachRequired(grid, survivorClaimingAgeComboBox, activeDeathScenario);
        HBox buttonBar = new HBox(10, applyButton, cancelButton);
        buttonBar.setPadding(new Insets(10));
        getChildren().addAll(grid, buttonBar, statusLabel);

        for (TextField field : textFields()) {
            field.textProperty().addListener((observable, oldValue, newValue) -> updateDirty());
        }
        projectionStartDatePicker.valueProperty().addListener((observable, oldValue, newValue) -> {
            projectionStartDatePicker.getEditor().setText(
                    projectionStartDatePicker.getConverter().toString(newValue));
            updateDirty();
        });
        projectionStartDatePicker.getEditor().textProperty().addListener((observable, oldValue, newValue) -> updateDirty());
        deathScenarioComboBox.valueProperty().addListener((observable, oldValue, newValue) -> updateDirty());
        inheritanceChoices.selectedToggleProperty().addListener((observable, oldValue, newValue) -> updateDirty());
        deathYearField.textProperty().addListener((observable, oldValue, newValue) -> {
            updateDeathScenarioFields();
            updateDirty();
        });
        survivorClaimingAgeComboBox.valueProperty().addListener((observable, oldValue, newValue) -> updateDirty());

        /*
         * Establish the initial disabled state.
         */
        updateDeathScenarioFields();
        if (guidedCreation) {
            configureGuidedCreation(grid);
        } else {
            configureSections(grid, buttonBar);
        }
    }

    /** Presentation only: reuse every original input, label, tooltip and action. */
    private void configureSections(GridPane original, HBox buttons) {
        InputHelp.link(survivorAgeLabel, survivorClaimingAgeComboBox);
        if (survivorClaimingAgeComboBox.getAccessibleHelp() == null) {
            survivorClaimingAgeComboBox.setAccessibleHelp(HelpText.SURVIVOR_BENEFIT_CLAIMING_AGE);
        }
        getStyleClass().add("assumptions-view");
        getStylesheets().add(Objects.requireNonNull(getClass().getResource("/css/assumptions.css")).toExternalForm());
        deathScenarioComboBox.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(DeathScenario value) {
                if (value == null) return "";
                return switch (value) {
                    case BOTH_SURVIVE -> "Both survive";
                    case PRIMARY_DIES -> "Primary dies";
                    case SPOUSE_DIES -> "Spouse dies";
                };
            }
            @Override public DeathScenario fromString(String text) {
                return Arrays.stream(DeathScenario.values()).filter(value -> toString(value).equals(text))
                        .findFirst().orElseThrow(() -> new IllegalArgumentException("Select a household survival scenario."));
            }
        });
        VBox timeline = section(original, "Planning Timeline", projectionStartDatePicker, projectionLengthField);
        original.getChildren().remove(openingRmdButton);
        timeline.getChildren().add(openingRmdButton);
        VBox survivor = section(original, "Household & Survivor Planning", deathScenarioComboBox, deathYearField,
                survivorClaimingAgeComboBox, postDeathExpenseFactorField);
        survivor.getChildren().add(inheritanceControls);
        VBox economic = section(original, "Economic & Investment Assumptions", investmentReturnField,
                inflationRateField, healthcareInflationField, socialSecurityColaField);
        socialSecurityBenefitsCard = new VBox(
                10,
                sectionHeading("Social Security Claiming Ages & Benefits"),
                socialSecurityBenefitRows);
        socialSecurityBenefitsCard.setId("assumptions-social-security-benefits");
        socialSecurityBenefitsCard.getStyleClass().add("assumptions-card");
        socialSecurityBenefitsCard.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        Label socialSecurityReductionHelp = new Label(SOCIAL_SECURITY_REDUCTION_OPTIONAL_HELP);
        socialSecurityReductionHelp.setId("social-security-reduction-optional-help");
        socialSecurityReductionHelp.getStyleClass().add("assumptions-optional-help");
        socialSecurityReductionHelp.setWrapText(true);
        socialSecurityReductionHelp.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        VBox socialSecurityReductionCard = new VBox(8,
                sectionHeading("Future Social Security Benefit Reduction"),
                socialSecurityReductionHelp,
                inputRow(original, socialSecurityBenefitReductionField),
                inputRow(original, socialSecurityBenefitReductionYearField));
        socialSecurityReductionCard.setId("assumptions-social-security-reduction");
        socialSecurityReductionCard.getStyleClass().add("assumptions-card");
        socialSecurityReductionCard.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        planningMode = new PlanningModeView(
                stateJurisdictionComboBox, inputRow(original, stateJurisdictionComboBox),
                arkansasLowIncomeSettings(), alabamaPensionNotice,
                inputRow(original, stateIncomeTaxRateField), inputRow(original, localIncomeTaxRateField),
                basicStateEstimator, applyButton, cancelButton, statusLabel,
                () -> {
                    if (!loading) {
                        calculationModeEdited = true;
                        updateDirty();
                    }
                }, enabled -> {
                    populateResidenceChoices(enabled);
                    updateDirty();
                }, this::updateDirty, () -> {
                    if (applyConfiguration() && onWorkspaceEditCompleted != null) onWorkspaceEditCompleted.run();
                });
        basicStateEstimator.onDraftChanged(this::updateDirty);
        basicStateEstimator.setOnApply((draft, proposal) -> {
            draft.setBasicStateTaxEstimatorAssumptions(proposal);
            planningMode.render();
        });
        VBox tax = section(original, "Income Tax Assumptions", filingStatusComboBox,
                federalBracketGrowthField, standardDeductionGrowthField);
        VBox adjustment = new VBox(8, inputRow(original, futureFederalMarginalRateAdjustmentField),
                inputRow(original, futureFederalMarginalRateEffectiveYearField));
        adjustment.getStyleClass().add("assumptions-rate-adjustment");
        tax.getChildren().add(adjustment);
        VBox estate = section(original, "Estate & Heir Assumptions", estimatedHeirTaxRateField);
        List<VBox> sections = List.of(timeline, survivor, economic, socialSecurityBenefitsCard,
                socialSecurityReductionCard, tax, estate);
        HBox cards = new HBox(16);
        cards.setId("assumptions-sections");
        cards.setFillHeight(false);
        VBox left = new VBox(16);
        VBox right = new VBox(16);
        left.setId("assumptions-left-column");
        right.setId("assumptions-right-column");
        left.setMinWidth(0);
        right.setMinWidth(0);
        HBox.setHgrow(left, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(right, javafx.scene.layout.Priority.ALWAYS);
        cards.getChildren().addAll(left, right);
        var wideLayout = cards.widthProperty().greaterThanOrEqualTo(1000);
        left.prefWidthProperty().bind(javafx.beans.binding.Bindings.when(wideLayout)
                .then(cards.widthProperty().subtract(16).divide(2)).otherwise(cards.widthProperty()));
        right.prefWidthProperty().bind(cards.widthProperty().subtract(16).divide(2));
        Runnable arrange = () -> {
            boolean wide = wideLayout.get();
            left.getChildren().clear();
            right.getChildren().clear();
            right.setVisible(wide);
            right.setManaged(wide);
            if (wide) {
                left.getChildren().addAll(timeline, economic, socialSecurityBenefitsCard,
                        socialSecurityReductionCard, estate);
                right.getChildren().addAll(survivor, tax);
            } else {
                left.getChildren().addAll(sections);
            }
        };
        wideLayout.addListener((observable, before, after) -> arrange.run());
        arrange.run();
        var scroll = new javafx.scene.control.ScrollPane(cards);
        scroll.setId("assumptions-scroll");
        scroll.setFitToWidth(true); scroll.setHbarPolicy(javafx.scene.control.ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setMinHeight(0);
        VBox.setVgrow(scroll, javafx.scene.layout.Priority.ALWAYS);
        buttons.setPadding(Insets.EMPTY);
        var required = original.getChildren().stream().filter(Label.class::isInstance).map(Label.class::cast)
                .filter(label -> "assumptions-required-legend".equals(label.getId())).findFirst().orElseThrow();
        original.getChildren().remove(required);
        buttons.getChildren().add(required);
        statusLabel.setWrapText(true);
        statusLabel.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        Label scope = new Label("Assumptions and Tax Configuration share a draft. Confirm tax edits in Tax Configuration. Cancel discards both sets of edits.");
        scope.setWrapText(true);
        VBox footer = new VBox(8, buttons, scope, statusLabel);
        footer.getStyleClass().add("assumptions-footer");
        getChildren().setAll(scroll, footer);
        setMinHeight(0);
    }

    private VBox section(GridPane original, String title, Control... inputs) {
        Label heading = sectionHeading(title);
        VBox card = new VBox(10, heading);
        card.getStyleClass().add("assumptions-card");
        card.setMaxHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        for (Control input : inputs) card.getChildren().add(inputRow(original, input));
        return card;
    }

    private VBox createInheritanceControls() {
        var owner = new RadioButton(Treatment.SPOUSE_AS_OWNER.label());
        owner.setId("spousal-inheritance-owner");
        owner.setUserData(Treatment.SPOUSE_AS_OWNER);
        owner.setToggleGroup(inheritanceChoices);
        InputHelp.install(owner, "Model a qualifying traditional IRA as the survivor's own IRA. "
                + "Assume eligible traditional 401(k) assets roll into the survivor's own traditional IRA.");

        var beneficiary = new RadioButton(Treatment.SPOUSE_AS_BENEFICIARY.label());
        beneficiary.setId("spousal-inheritance-beneficiary");
        beneficiary.setUserData(Treatment.SPOUSE_AS_BENEFICIARY);
        beneficiary.setToggleGroup(inheritanceChoices);
        InputHelp.install(beneficiary, "Use spousal beneficiary distribution rules. Required distributions may begin "
                + "later, depending on the deceased spouse's age and the account type. Inherited beneficiary "
                + "accounts are excluded from ordinary Roth conversion sources.");

        var help = new Label("Both choices keep the assets in the surviving household. Employer plans may restrict "
                + "payouts and rollovers. The proposed treatments use supported planning assumptions.");
        inheritanceNotice.setId("spousal-inheritance-pending");
        for (var label : List.of(help, inheritanceNotice)) {
            label.setWrapText(true);
            label.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
            label.getStyleClass().add("assumptions-optional-help");
        }
        var controls = new VBox(6, sectionHeading("Spousal Retirement Account Inheritance"), owner, beneficiary, help, inheritanceNotice);
        controls.setId("spousal-inheritance-settings");
        controls.setMinWidth(0);
        return controls;
    }

    private VBox arkansasLowIncomeSettings() {
        var label = new Label("Arkansas Low-Income Tax Treatment");
        label.setLabelFor(arkansasLowIncomePolicy);
        label.setWrapText(true);
        arkansasLowIncomePolicy.setId("arkansas-low-income-policy");
        arkansasLowIncomePolicy.getItems().setAll(ArkansasLowIncomePolicy.values());
        arkansasLowIncomePolicy.setValue(ArkansasLowIncomePolicy.STRICT);
        arkansasLowIncomePolicy.setMaxWidth(Double.MAX_VALUE);
        arkansasLowIncomePolicy.setMinWidth(0);
        arkansasLowIncomePolicy.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(ArkansasLowIncomePolicy policy) { return policy == null ? "" : policy.label(); }
            @Override public ArkansasLowIncomePolicy fromString(String label) {
                return Arrays.stream(ArkansasLowIncomePolicy.values()).filter(policy -> policy.label().equals(label))
                        .findFirst().orElseThrow(() -> new IllegalArgumentException("Select Arkansas low-income tax treatment."));
            }
        });
        var explanation = "Regular Tax Only excludes Arkansas's low-income exemption/schedule and additional low-income "
                + "credit. Arkansas taxes may be overstated. This may affect projected withdrawals, Roth conversions and ending "
                + "assets. Other unsupported tax situations may still prevent a projection.";
        InputHelp.install(arkansasLowIncomePolicy, explanation);
        var help = new Label(explanation);
        help.setWrapText(true);
        help.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        help.getStyleClass().add("assumptions-optional-help");
        var row = new VBox(5, label, arkansasLowIncomePolicy, help);
        row.visibleProperty().bind(stateJurisdictionComboBox.valueProperty().isEqualTo(StateTaxJurisdiction.AR));
        row.managedProperty().bind(row.visibleProperty());
        requiredFieldAttachments.add(RequiredFieldSupport.attach(label, arkansasLowIncomePolicy));
        arkansasLowIncomePolicy.valueProperty().addListener((obs, previous, next) -> updateDirty());
        return row;
    }

    private void attachRequired(GridPane grid, Control input) {
        attachRequired(grid, input, new SimpleBooleanProperty(true));
    }

    private void attachRequired(GridPane grid, Control input, ObservableBooleanValue required) {
        Label label = grid.getChildren().stream()
                .filter(Label.class::isInstance).map(Label.class::cast)
                .filter(candidate -> candidate.getLabelFor() == input)
                .findFirst().orElseThrow(() -> new IllegalStateException(
                        "Missing associated label for required Assumptions control " + input.getId()));
        var attachment = RequiredFieldSupport.attach(label, input, required);
        requiredFieldAttachments.add(attachment);
        requiredAttachmentsByControl.put(input, attachment);
    }

    private void detachRequired(Control input) {
        var attachment = requiredAttachmentsByControl.remove(input);
        if (attachment != null) {
            requiredFieldAttachments.remove(attachment);
            attachment.close();
        }
    }

    /** Releases indicator listeners when the main application discards this view. */
    public void dispose() {
        requiredFieldAttachments.forEach(RequiredFieldSupport.Attachment::close);
        requiredFieldAttachments.clear();
        requiredAttachmentsByControl.clear();
        socialSecurityRequiredAttachments.forEach(RequiredFieldSupport.Attachment::close);
        socialSecurityRequiredAttachments.clear();
    }

    private Label sectionHeading(String title) {
        Label heading = new Label(title);
        heading.getStyleClass().add("assumptions-section-heading");
        return heading;
    }

    private void loadSocialSecurityBenefitRows(RetirementPlan plan) {
        socialSecurityRequiredAttachments.forEach(RequiredFieldSupport.Attachment::close);
        socialSecurityRequiredAttachments.clear();
        socialSecurityBenefitRows.getChildren().clear();
        socialSecurityDraftRows.clear();
        addSocialSecurityBenefitRow(plan.getHousehold().getPrimaryPerson());
        plan.getHousehold().spouse().ifPresent(this::addSocialSecurityBenefitRow);
        if (socialSecurityBenefitsCard != null) {
            socialSecurityBenefitsCard.setVisible(!socialSecurityDraftRows.isEmpty());
            socialSecurityBenefitsCard.setManaged(!socialSecurityDraftRows.isEmpty());
        }
    }

    private void addSocialSecurityBenefitRow(Person person) {
        person.getIncomeSources().stream()
                .filter(SocialSecurityIncome.class::isInstance)
                .map(SocialSecurityIncome.class::cast)
                .findFirst().ifPresent(source -> {
                    Label owner = new Label(person.getFirstName() + " — Claiming Age");
                    owner.getStyleClass().add("assumption-person-label");
                    ComboBox<Integer> age = new ComboBox<>();
                    age.getItems().setAll(62, 63, 64, 65, 66, 67, 68, 69, 70);
                    age.setValue(source.getClaimingAge());
                    age.setId(person == currentPlan.getHousehold().getPrimaryPerson()
                            ? "primary-social-security-claiming-age" : "spouse-social-security-claiming-age");
                    InputHelp.install(age, PlanningInputHelp.CLAIMING_AGE);
                    InputHelp.link(owner, age);
                    socialSecurityRequiredAttachments.add(RequiredFieldSupport.attach(owner, age));
                    Label amount = new Label();
                    amount.getStyleClass().add("assumption-value");
                    Label amountTitle = new Label("Monthly Benefit (" + source.getBenefitValuationYear() + " dollars)");
                    amountTitle.setWrapText(true);
                    amountTitle.getStyleClass().add("assumption-label");
                    amountTitle.setLabelFor(amount);
                    SocialSecurityBenefitPreview.update(person, source, age.getValue(), amount);
                    SocialSecurityDraftRow draft = new SocialSecurityDraftRow(person, source, age);
                    age.valueProperty().addListener((observable, before, value) -> {
                        SocialSecurityBenefitPreview.update(person, source, value, amount);
                        updateDirty();
                    });
                    GridPane claimingAgeRow = alignedPresentationRow(owner, age);
                    GridPane benefitRow = alignedPresentationRow(amountTitle, amount);
                    VBox personRows = new VBox(6, claimingAgeRow, benefitRow);
                    Tooltip tooltip = new Tooltip(SocialSecurityBenefitPreview.explanation(source));
                    tooltip.setWrapText(true);
                    tooltip.setMaxWidth(360);
                    amountTitle.setTooltip(tooltip);
                    socialSecurityBenefitRows.getChildren().add(personRows);
                    socialSecurityDraftRows.add(draft);
                });
    }

    private GridPane alignedPresentationRow(Label label, Control value) {
        label.setWrapText(true);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        label.setLabelFor(value);
        value.setMaxWidth(Double.MAX_VALUE);
        GridPane row = new GridPane();
        row.setHgap(12);
        row.setVgap(5);
        row.add(label, 0, 0);
        row.add(value, 1, 0);
        Runnable arrange = () -> {
            boolean stacked = row.getWidth() < 430;
            var labels = new javafx.scene.layout.ColumnConstraints();
            labels.setPercentWidth(stacked ? 100 : 55);
            var values = new javafx.scene.layout.ColumnConstraints();
            values.setPercentWidth(45);
            row.getColumnConstraints().setAll(stacked ? List.of(labels) : List.of(labels, values));
            GridPane.setColumnIndex(label, 0);
            GridPane.setRowIndex(label, 0);
            GridPane.setColumnIndex(value, stacked ? 0 : 1);
            GridPane.setRowIndex(value, stacked ? 1 : 0);
        };
        row.widthProperty().addListener((observable, before, after) -> arrange.run());
        arrange.run();
        return row;
    }

    private List<SocialSecurityIncome> readUpdatedSocialSecuritySources() {
        List<SocialSecurityIncome> updated = new ArrayList<>();
        for (SocialSecurityDraftRow row : socialSecurityDraftRows) {
            Integer age = row.age.getValue();
            if (age == null) {
                throw new InputException(row.age, "Social Security claiming age: Select an age from 62 to 70.");
            }
            LocalDate start = SocialSecurityBenefitStartDateCalculator.calculate(row.person, age).orElse(null);
            if (start == null) {
                throw new InputException(row.age, "Social Security claiming age: A valid date of birth is required.");
            }
            SocialSecurityIncome old = row.source;
            // Applying configuration must not normalize saved dates for untouched elections.
            if (!guidedCreation && age == old.getClaimingAge()) {
                updated.add(old);
                continue;
            }
            updated.add(new SocialSecurityIncome(old.getName(), old.getOwnership(), start, old.getEndDate(),
                    old.getFullRetirementMonthlyBenefit(), age, old.getAnnualColaRate(), old.getBenefitValuationYear()));
        }
        return updated;
    }

    private boolean socialSecurityChanged(List<SocialSecurityIncome> updated) {
        for (int index = 0; index < socialSecurityDraftRows.size(); index++) {
            SocialSecurityIncome proposed = updated.get(index);
            SocialSecurityIncome original = socialSecurityDraftRows.get(index).source;
            if (proposed.getClaimingAge() != original.getClaimingAge()
                    || !Objects.equals(proposed.getStartDate(), original.getStartDate())) return true;
        }
        return false;
    }

    private void applySocialSecuritySources(List<SocialSecurityIncome> updated) {
        for (int index = 0; index < socialSecurityDraftRows.size(); index++) {
            SocialSecurityDraftRow row = socialSecurityDraftRows.get(index);
            SocialSecurityIncome proposed = updated.get(index);
            if (proposed.getClaimingAge() != row.source.getClaimingAge()
                    || !Objects.equals(proposed.getStartDate(), row.source.getStartDate())) {
                row.person.replaceIncomeSource(row.source, proposed);
            }
        }
    }

    private static final class SocialSecurityDraftRow {
        private final Person person;
        private final SocialSecurityIncome source;
        private final ComboBox<Integer> age;
        private SocialSecurityDraftRow(Person person, SocialSecurityIncome source, ComboBox<Integer> age) {
            this.person = person;
            this.source = source;
            this.age = age;
        }
    }

    private GridPane inputRow(GridPane original, Control input) {
        Label label = original.getChildren().stream().filter(Label.class::isInstance).map(Label.class::cast)
                .filter(candidate -> candidate.getLabelFor() == input).findFirst().orElseThrow();
        javafx.scene.Node editor = input == projectionLengthField ? input.getParent() : input;
        ((javafx.scene.layout.Pane) editor.getParent()).getChildren().remove(editor);
        original.getChildren().remove(label);
        label.setWrapText(true); label.setMaxWidth(Double.MAX_VALUE);
        label.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        input.setMaxWidth(Double.MAX_VALUE);
        if (editor instanceof HBox) HBox.setHgrow(input, javafx.scene.layout.Priority.ALWAYS);
        GridPane row = new GridPane();
        row.setHgap(12); row.setVgap(5);
        row.getChildren().addAll(label, editor);
        Runnable arrange = () -> {
            boolean stacked = row.getWidth() < 430;
            var labels = new javafx.scene.layout.ColumnConstraints(); labels.setPercentWidth(stacked ? 100 : 55);
            var values = new javafx.scene.layout.ColumnConstraints(); values.setPercentWidth(45);
            row.getColumnConstraints().setAll(stacked ? List.of(labels) : List.of(labels, values));
            GridPane.setColumnIndex(label, 0); GridPane.setRowIndex(label, 0);
            GridPane.setColumnIndex(editor, stacked ? 0 : 1); GridPane.setRowIndex(editor, stacked ? 1 : 0);
        };
        row.widthProperty().addListener((observable, before, after) -> arrange.run());
        arrange.run();
        return row;
    }

    private void configureGuidedCreation(GridPane fullGrid) {
        fullGrid.setVisible(false);
        fullGrid.setManaged(false);
        GridPane compact = new GridPane();
        compact.setId("wizard-basic-assumptions");
        VBox advancedFields = new VBox(10);
        advancedFields.setId("wizard-advanced-fields");
        compact.setHgap(12);
        compact.setVgap(10);
        var labels = new javafx.scene.layout.ColumnConstraints();
        labels.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        var inputs = new javafx.scene.layout.ColumnConstraints();
        inputs.setHgrow(javafx.scene.layout.Priority.ALWAYS);
        compact.getColumnConstraints().addAll(labels, inputs);
        List<Control> controls = List.of(projectionStartDatePicker, projectionLengthField,
                investmentReturnField, inflationRateField, healthcareInflationField,
                socialSecurityColaField, socialSecurityBenefitReductionField,
                socialSecurityBenefitReductionYearField, filingStatusComboBox, stateJurisdictionComboBox);
        List<String> names = List.of("Projection start date", "Projection length (years)",
                "Investment return (%)", "General inflation (%)", "Healthcare inflation (%)",
                "Social Security COLA (%)", "Social Security Benefit Reduction (%)", "Reduction Effective Year",
                "Filing status", "State of Residence");
        List<String> ids = List.of("start", "length", "return", "inflation", "healthcare", "cola",
                "social-security-reduction", "social-security-reduction-year", "filing-status", "state-of-residence");
        int basicRow = 0;
        for (int row = 0; row < controls.size(); row++) {
            Control input = controls.get(row);
            ((javafx.scene.layout.Pane) input.getParent()).getChildren().remove(input);
            input.setId("wizard-assumption-" + ids.get(row));
            input.setMaxWidth(Double.MAX_VALUE);
            Label label = new Label(names.get(row) + " *");
            label.setLabelFor(input);
            if (row == 4 || row == 5 || row == 6 || row == 7) {
                var requiredness = row == 6 || row == 7
                        ? WizardFieldRow.Requiredness.CONDITIONALLY_REQUIRED
                        : WizardFieldRow.Requiredness.REQUIRED;
                var field = new WizardFieldRow(names.get(row), requiredness,
                        input, row == 7 ? "Calendar year" : "Percentage per year", input.getTooltip().getText());
                guidedRows.put(input, field);
                if (input == socialSecurityBenefitReductionField
                        || input == socialSecurityBenefitReductionYearField) {
                    detachRequired(input);
                    ObservableBooleanValue required = input == socialSecurityBenefitReductionField
                            ? socialSecurityReductionPercentRequired : socialSecurityReductionYearRequired;
                    var attachment = RequiredFieldSupport.attach(field.getFieldLabel(), input, required);
                    requiredFieldAttachments.add(attachment);
                    requiredAttachmentsByControl.put(input, attachment);
                }
                if (input == socialSecurityBenefitReductionField) {
                    Label optionalHelp = new Label(SOCIAL_SECURITY_REDUCTION_OPTIONAL_HELP);
                    optionalHelp.setId("wizard-social-security-reduction-optional-help");
                    optionalHelp.getStyleClass().add("assumptions-optional-help");
                    optionalHelp.setWrapText(true);
                    optionalHelp.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
                    advancedFields.getChildren().add(optionalHelp);
                }
                advancedFields.getChildren().add(field);
            }
            else if (row < 3) {
                var field = new WizardFieldRow(names.get(row), WizardFieldRow.Requiredness.REQUIRED,
                        input, List.of("Calendar date", "Years", "Percentage per year").get(row),
                        input.getTooltip().getText());
                guidedRows.put(input, field);
                compact.add(field, 0, basicRow++, 2, 1);
            }
            else {
                compact.add(label, 0, basicRow);
                compact.add(input, 1, basicRow++);
            }
        }
        Label required = new Label("* Required. Existing defaults are shown; review them for your plan.");
        required.setWrapText(true);
        required.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        statusLabel.setWrapText(true);
        statusLabel.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        statusLabel.getStyleClass().add("wizard-field-error");
        statusLabel.visibleProperty().bind(statusLabel.textProperty().isNotEmpty());
        statusLabel.managedProperty().bind(statusLabel.visibleProperty());
        Label basicHeading = new Label("Basic Assumptions");
        basicHeading.getStyleClass().add("wizard-person-heading");
        Label interpretation = new Label("Return is an assumed annual percentage, not guaranteed. General inflation affects applicable spending and rule amounts. "
                + "The horizon includes the opening calendar year, which may be partial. Filing status and state select tax rules; household choice does not set them.");
        interpretation.setWrapText(true);
        interpretation.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        guidedAdvanced.setId("wizard-advanced-assumptions");
        guidedAdvanced.setText("Advanced Assumptions");
        guidedAdvanced.setAccessibleText("Advanced Assumptions: healthcare inflation, Social Security COLA, and future Social Security benefit reduction");
        guidedAdvanced.setContent(advancedFields);
        guidedAdvanced.setAnimated(false);
        guidedAdvanced.setFocusTraversable(true);
        guidedAdvanced.setExpanded(false);
        Label summary = new Label();
        summary.setId("wizard-advanced-summary");
        summary.setWrapText(true);
        summary.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        summary.textProperty().bind(javafx.beans.binding.Bindings.createStringBinding(() ->
                "Healthcare inflation (entered %): " + pendingText(healthcareInflationField)
                        + " · Social Security COLA (entered %): " + pendingText(socialSecurityColaField)
                        + " · Social Security benefit reduction: " + reductionSummaryText(),
                healthcareInflationField.textProperty(), socialSecurityColaField.textProperty(),
                socialSecurityBenefitReductionField.textProperty(), socialSecurityBenefitReductionYearField.textProperty()));
        summary.visibleProperty().bind(guidedAdvanced.expandedProperty().not());
        summary.managedProperty().bind(summary.visibleProperty());
        getChildren().setAll(required, basicHeading, interpretation, compact, alabamaPensionNotice,
                summary, guidedAdvanced, fullGrid, statusLabel);
        setPadding(new Insets(8));
    }

    private void clearGuidedErrors() {
        if (!guidedCreation) return;
        lookupAll(":invalid").forEach(input -> input.pseudoClassStateChanged(
                javafx.css.PseudoClass.getPseudoClass("invalid"), false));
        guidedRows.values().forEach(WizardFieldRow::clearIssue);
        statusLabel.setText("");
    }

    private static String pendingText(TextField field) {
        return field.getText().isBlank() ? "Needs attention (blank)" : field.getText();
    }

    private String reductionSummaryText() {
        if (socialSecurityBenefitReductionField.getText().isBlank()
                && socialSecurityBenefitReductionYearField.getText().isBlank()) {
            return "Full scheduled benefits (optional)";
        }
        return pendingText(socialSecurityBenefitReductionField) + " beginning "
                + pendingText(socialSecurityBenefitReductionYearField);
    }

    private void showGuidedError(Control input, String message) {
        if (!guidedCreation) return;
        if (input == healthcareInflationField || input == socialSecurityColaField
                || input == socialSecurityBenefitReductionField || input == socialSecurityBenefitReductionYearField)
            guidedAdvanced.setExpanded(true);
        input.pseudoClassStateChanged(javafx.css.PseudoClass.getPseudoClass("invalid"), true);
        if (guidedRows.containsKey(input)) guidedRows.get(input).setIssue(message);
    }

    public void load(
            RetirementPlan plan) {

        if (plan != currentPlan) alabamaPensionNotice.update(List.of());

        currentPlan = Objects.requireNonNull(plan);
        loading = true;
        calculationModeEdited = false;
        if (!guidedCreation) populateResidenceChoices(taxPreference.getAsBoolean());
        updateHouseholdPresentation();
        loadSocialSecurityBenefitRows(plan);

        PlanningAssumptions assumptions =
                plan.getPlanningAssumptions();

        EconomicAssumptions economicAssumptions =
                assumptions
                        .getEconomicAssumptions();
        var inheritance = economicAssumptions.getSpousalInheritance();
        inheritanceChoices.selectToggle(inheritance == null ? null : inheritanceChoices.getToggles().stream()
                .filter(toggle -> toggle.getUserData() == inheritance.treatment()).findFirst().orElseThrow());

        TaxAssumptions taxAssumptions =
                assumptions
                        .getTaxAssumptions();

        DeathScenarioAssumptions
                deathScenarioAssumptions =
                assumptions
                        .getDeathScenarioAssumptions();

        /*
         * Projection.
         */
        projectionStartDatePicker.setValue(
                assumptions
                        .getProjectionStartDate());

        projectionLengthField.setText(
                Integer.toString(
                        assumptions
                                .getProjectionLengthYears()));

        /*
         * Death scenario.
         */
        deathScenarioComboBox.setValue(
                deathScenarioAssumptions
                        .getDeathScenario());

        Integer deathYear =
                deathScenarioAssumptions
                        .getDeathYear();

        deathYearField.setText(
                deathYear != null
                        ? Integer.toString(deathYear)
                        : "");

        survivorClaimingAgeComboBox.setValue(
                deathScenarioAssumptions
                        .getSurvivorClaimingAge());

        BigDecimal postDeathExpenseFactor =
                deathScenarioAssumptions
                        .getPostDeathExpenseFactor();

        postDeathExpenseFactorField.setText(
                postDeathExpenseFactor
                        .multiply(BigDecimal.valueOf(100))
                        .stripTrailingZeros()
                        .toPlainString());

        projectionStartDatePicker.getEditor().setText(
                projectionStartDatePicker.getConverter().toString(assumptions.getProjectionStartDate()));
        updateDeathScenarioFields();

        /*
         * Economic assumptions.
         */
        investmentReturnField.setText(
                toPercent(
                        economicAssumptions
                                .getExpectedAnnualInvestmentReturn()));

        inflationRateField.setText(
                toPercent(
                        economicAssumptions
                                .getExpectedAnnualInflationRate()));

        healthcareInflationField.setText(
                toPercent(
                        economicAssumptions
                                .getHealthcareInflationRate()));

        socialSecurityColaField.setText(
                toPercent(
                        economicAssumptions
                                .getSocialSecurityColaRate()));
        boolean defaultSocialSecurityReduction = economicAssumptions.getSocialSecurityBenefitReductionPercent()
                .compareTo(BigDecimal.ZERO) == 0
                && economicAssumptions.getSocialSecurityBenefitReductionEffectiveYear() == 2032;
        socialSecurityBenefitReductionField.setText(defaultSocialSecurityReduction ? ""
                : economicAssumptions.getSocialSecurityBenefitReductionPercent().stripTrailingZeros().toPlainString());
        socialSecurityBenefitReductionYearField.setText(defaultSocialSecurityReduction ? ""
                : Integer.toString(economicAssumptions.getSocialSecurityBenefitReductionEffectiveYear()));

        /*
         * Tax assumptions.
         */
        filingStatusComboBox.setValue(taxAssumptions.getFilingStatus());
        var residence = plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction();
        if (!stateJurisdictionComboBox.getItems().contains(residence)) stateJurisdictionComboBox.getItems().add(residence);
        stateJurisdictionComboBox.setValue(residence);
        arkansasLowIncomePolicy.setValue(plan.getPlanningAssumptions().getStateTaxAssumptions().arkansasLowIncomePolicy());
        federalBracketGrowthField.setText(
                toPercent(
                        taxAssumptions
                                .getFederalTaxBracketGrowthRate()));

        standardDeductionGrowthField.setText(
                toPercent(
                        taxAssumptions
                                .getStandardDeductionGrowthRate()));

        BigDecimal futureFederalMarginalRateAdjustment =
                taxAssumptions
                        .getFutureFederalMarginalRateAdjustment();

        futureFederalMarginalRateAdjustmentField.setText(
                futureFederalMarginalRateAdjustment != null
                        ? toPercent(
                        futureFederalMarginalRateAdjustment)
                        : "");

        Integer futureFederalMarginalRateEffectiveYear =
                taxAssumptions
                        .getFutureFederalMarginalRateEffectiveYear();

        futureFederalMarginalRateEffectiveYearField.setText(
                futureFederalMarginalRateEffectiveYear != null
                        ? futureFederalMarginalRateEffectiveYear.toString()
                        : "");

        stateIncomeTaxRateField.setText(
                toPercent(
                        taxAssumptions
                                .getStateIncomeTaxRate()));

        localIncomeTaxRateField.setText(
                toPercent(
                        taxAssumptions
                                .getLocalIncomeTaxRate()));

        estimatedHeirTaxRateField.setText(
                toPercent(
                        taxAssumptions
                                .getEstimatedHeirTaxRateOnTaxDeferredAssets()));

        statusLabel.setText("");

        updateOpeningRmdButtonVisibility();
        if (!guidedCreation) {
            planningMode.load(plan, stateLocalTaxesEnabled);
        }
        loading = false;
        updateDeathScenarioFields();
        updateDirty();
    }

    private void updateHouseholdPresentation() {
        boolean couple = currentPlan.getHousehold().hasSpouse();
        var policy = currentPlan.getIndependentTaxPolicy();
        inheritanceNotice.setText(policy != null && policy.estimatorRequested()
                ? "The estimator uses this election for eligible pretax accounts. Roth succession uses Spouse as Owner. "
                    + "Review the applied minimums, transfers and account owners in Results."
                : policy != null && policy.options().stateMode() == StateIncomeTaxMode.OFF
                ? "The federal projection applies the selected treatment to eligible accounts. "
                    + "Review Results for the applied ownership, required distributions and rollovers."
                : SpousalInheritancePlanningEvidence.EDITOR_NOTICE);
        coupleHousehold.set(couple);
        inheritanceControls.setVisible(couple);
        inheritanceControls.setManaged(couple);
        if (guidedCreation) {
            GridPane inputGrid = (GridPane) deathScenarioComboBox.getParent();
            int firstCoupleRow = GridPane.getRowIndex(deathScenarioComboBox);
            int lastCoupleRow = GridPane.getRowIndex(postDeathExpenseFactorField);
            inputGrid.getChildren().stream().filter(node -> GridPane.getRowIndex(node) != null
                    && GridPane.getRowIndex(node) >= firstCoupleRow && GridPane.getRowIndex(node) <= lastCoupleRow)
                    .forEach(node -> { node.setVisible(couple); node.setManaged(couple); });
        } else {
            for (Control input : List.of(deathScenarioComboBox, deathYearField, survivorClaimingAgeComboBox, postDeathExpenseFactorField)) {
                GridPane row = (GridPane) input.getParent();
                row.getChildren().forEach(node -> { node.setVisible(couple); node.setManaged(couple); });
                row.setVisible(couple); row.setManaged(couple);
            }
            var card = deathScenarioComboBox.getParent().getParent();
            card.setVisible(couple); card.setManaged(couple);
        }
        horizonLabel.setText(couple ? "Assumed second death / end of household projection:" : "Configured projection length:");
        String horizonHelpText = couple ? HelpText.PLANNING_HORIZON
                : "Number of calendar years in the configured deterministic projection, including the starting year, which may be partial. Mortality-weighted analyses use their own lifetime scenarios.";
        InputHelp.install(projectionLengthField, horizonHelpText);
        InputHelp.link(horizonLabel, projectionLengthField);
    }

    public PlanningModeView planningModeView() {
        return planningMode;
    }

    public void configureTaxPreference(java.util.function.BooleanSupplier read,
                                       java.util.function.Consumer<Boolean> save) {
        taxPreference = Objects.requireNonNull(read);
        saveTaxPreference = Objects.requireNonNull(save);
        refreshResidenceChoices(read.getAsBoolean());
    }

    public boolean hasPlanEdits() {
        return planEdits;
    }

    private boolean preferenceChanged() {
        return !guidedCreation && planningMode.preferenceChanged();
    }

    public boolean save(RetirementPlan plan) {
        if (plan != currentPlan) return false;
        // File Save persists the applied policy. Only Apply Configuration may adopt or change it.
        return hasPendingTaxConfiguration() || applyChanges();
    }

    public void refresh(RetirementPlan plan) {
        if (plan != currentPlan || !isDirty()) {
            load(plan);
        }
        else {
            updateHouseholdPresentation();
            if (!guidedCreation) planningMode.refreshPlanInputs();
            updateDirty();
            updateOpeningRmdButtonVisibility();
        }
    }

    public ReadOnlyBooleanProperty dirtyProperty() {
        return dirty.getReadOnlyProperty();
    }

    public boolean isDirty() {
        return dirty.get();
    }

    public void cancelChanges() {
        alabamaPensionNotice.update(List.of());
        if (currentPlan != null) {
            load(currentPlan);
            if (!guidedCreation) basicStateEstimator.reset();
        }
    }

    public void setOnReviewPension(java.util.function.Consumer<Pension> action) {
        alabamaPensionNotice.setOnReview(action);
    }

    public boolean validateChanges() {
        if (currentPlan == null) {
            return false;
        }
        clearGuidedErrors();
        try {
            readValidated();
            readUpdatedSocialSecuritySources();
            return true;
        }
        catch (InputException exception) {
            statusLabel.setText(exception.getMessage());
            showGuidedError(exception.control, exception.getMessage());
            exception.control.requestFocus();
            return false;
        }
    }

    public boolean hasPendingTaxConfiguration() {
        if (guidedCreation || currentPlan == null) return false;
        var state = currentPlan.getPlanningAssumptions().getStateTaxAssumptions();
        return planningMode.pending() || preferenceChanged() || calculationModeEdited
                && currentPlan.getFinancialCalculationMode() != planningMode.mode()
                || state.jurisdiction() != stateJurisdictionComboBox.getValue()
                || state.arkansasLowIncomePolicy() != arkansasLowIncomePolicy.getValue();
    }

    public boolean applyChanges() {
        if (!guidedCreation && currentPlan != null && planningMode.pending()) {
            statusLabel.setText("Use Apply Configuration or Cancel in Tax Configuration first.");
            return false;
        }
        return applyConfiguration();
    }

    private boolean applyConfiguration() {
        if (currentPlan == null) return false;
        if (hasPendingTaxConfiguration() && !taxConfigurationReady.getAsBoolean()) {
            statusLabel.setText("Wait for the plan and saved results to finish loading or saving, then apply again.");
            return false;
        }
        if (!guidedCreation && !planningMode.validateDraft()) {
            statusLabel.setText("Complete the tax settings. Review, save a draft or revert any pending estimator edits.");
            return false;
        }
        clearGuidedErrors();
        PlanningAssumptions updated;
        List<SocialSecurityIncome> updatedSocialSecurity;
        try {
            if (calculationModeEdited && currentPlan.getIndependentTaxPolicy() != null)
                throw new InputException(planningMode.modeControl(), "The legacy calculation mode cannot edit an independent tax policy.");
            if (calculationModeEdited && planningMode.mode() == null)
                throw new InputException(planningMode.modeControl(), "Select a financial calculation mode.");
            updated = readValidated();
            updatedSocialSecurity = readUpdatedSocialSecuritySources();
        }
        catch (InputException exception) {
            statusLabel.setText(exception.getMessage());
            showGuidedError(exception.control, exception.getMessage());
            exception.control.requestFocus();
            updateDirty();
            return false;
        }
        if (preferenceChanged()) {
            try {
                saveTaxPreference.accept(planningMode.enabled());
            } catch (java.util.concurrent.CompletionException failure) {
                statusLabel.setText("Tax preference could not be saved. Check settings permissions and retry.");
                return false;
            }
        }
        boolean assumptionsChanged = !values(updated).equals(values(currentPlan.getPlanningAssumptions()));
        boolean modeChanged = calculationModeEdited && currentPlan.getFinancialCalculationMode() != planningMode.mode();
        var policy = currentPlan.getIndependentTaxPolicy();
        var proposed = guidedCreation ? policy : planningMode.proposedPolicy();
        var estimate = guidedCreation ? currentPlan.getBasicStateTaxEstimatorAssumptions() : planningMode.proposedEstimate();
        boolean estimateChanged = !Objects.equals(estimate, currentPlan.getBasicStateTaxEstimatorAssumptions());
        boolean policyChanged = !Objects.equals(policy, proposed);
        boolean residenceChanged = !updated.getStateTaxAssumptions().equals(
                currentPlan.getPlanningAssumptions().getStateTaxAssumptions());
        if (residenceChanged) {
            var residenceOnly = currentPlan.getPlanningAssumptions().withStateTaxAssumptions(updated.getStateTaxAssumptions());
            if (values(updated).equals(values(residenceOnly))) updated = residenceOnly;
        }
        lastApplyChangedTaxConfiguration = modeChanged || policyChanged || estimateChanged || residenceChanged;
        boolean changed = assumptionsChanged || socialSecurityChanged(updatedSocialSecurity) || lastApplyChangedTaxConfiguration;
        if (changed) {
            // Every proposal has been validated before changing the plan or notifying listeners.
            if (policyChanged) currentPlan.setIndependentTaxPolicy(proposed);
            if (estimateChanged) currentPlan.setBasicStateTaxEstimatorAssumptions(estimate);
            if (assumptionsChanged) currentPlan.setPlanningAssumptions(updated);
            if (modeChanged) currentPlan.setFinancialCalculationMode(Objects.requireNonNull(planningMode.mode()));
            applySocialSecuritySources(updatedSocialSecurity);
        }
        if (!guidedCreation) planningMode.reviewed();
        load(currentPlan);
        statusLabel.setText(lastApplyChangedTaxConfiguration ? "Tax configuration applied. Recalculate Projection in Results."
                : "Assumptions applied.");
        if (changed) {
            notifyPlanChanged();
        }
        return true;
    }

    private boolean stateLocalTaxesEnabled = true;

    public void refreshResidenceChoices(boolean taxesEnabled) {
        savedTaxPreference = taxesEnabled;
        populateResidenceChoices(taxesEnabled);
    }

    private void enableStateSearch() {
        var prefix = new StringBuilder();
        var reset = new javafx.animation.PauseTransition(javafx.util.Duration.seconds(1));
        reset.setOnFinished(event -> prefix.setLength(0));
        stateJurisdictionComboBox.addEventFilter(javafx.scene.input.KeyEvent.KEY_TYPED, event -> {
            if (event.isControlDown() || event.isMetaDown() || event.isAltDown()
                    || !event.getCharacter().matches("[A-Za-z]")) return;
            prefix.append(event.getCharacter());
            var choices = stateJurisdictionComboBox.getItems();
            var match = choices.stream().filter(state ->
                    state.displayName().regionMatches(true, 0, prefix.toString(), 0, prefix.length())).findFirst();
            match.ifPresent(stateJurisdictionComboBox::setValue);
            if (match.isEmpty()) prefix.setLength(0);
            reset.playFromStart();
            event.consume();
        });
    }

    private void populateResidenceChoices(boolean taxesEnabled) {
        stateLocalTaxesEnabled = taxesEnabled;
        if (!taxesEnabled) alabamaPensionNotice.update(List.of());
        boolean wasLoading = loading;
        loading = true;
        try {
            var selected = stateJurisdictionComboBox.getValue();
            var choices = taxesEnabled && (currentPlan == null || currentPlan.getIndependentTaxPolicy() == null)
                    && (wasLoading || planningMode == null || !planningMode.independent())
                    ? StateTaxJurisdiction.alphabeticalChoices()
                    : java.util.Arrays.stream(StateTaxJurisdiction.values())
                            .sorted(java.util.Comparator.comparing(StateTaxJurisdiction::displayName)).toList();
            stateJurisdictionComboBox.getSelectionModel().clearSelection();
            stateJurisdictionComboBox.setItems(javafx.collections.FXCollections.observableArrayList(choices));
            if (selected != null && !choices.contains(selected)) stateJurisdictionComboBox.getItems().add(selected);
            stateJurisdictionComboBox.getSelectionModel().select(selected);
        } finally {
            loading = wasLoading;
        }
    }

    private void updateDirty() {
        if (loading) {
            return;
        }
        try {
            var draft = currentPlan == null ? null : readValidated();
            boolean assumptionsDiffer = draft != null
                    && !values(draft).equals(values(currentPlan.getPlanningAssumptions()));
            refreshPensionNotice(draft);
            boolean socialSecurityDiffers = socialSecurityDraftRows.stream()
                    .anyMatch(row -> row.age.getValue() == null || row.age.getValue() != row.source.getClaimingAge());
            planEdits = currentPlan != null && (assumptionsDiffer || socialSecurityDiffers || calculationModeEdited
                    && (planningMode.mode() == null || currentPlan.getFinancialCalculationMode() != planningMode.mode()));
            dirty.set(planEdits || preferenceChanged() || !guidedCreation && planningMode.pending());
        }
        catch (InputException exception) {
            planEdits = currentPlan != null;
            dirty.set(planEdits);
            refreshPensionNotice(currentPlan == null || stateJurisdictionComboBox.getValue() == null ? null
                    : currentPlan.getPlanningAssumptions().withStateTaxAssumptions(
                            com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions.simplified(stateJurisdictionComboBox.getValue())));
        }
    }

    private void refreshPensionNotice(PlanningAssumptions draft) {
        alabamaPensionNotice.update(draft == null || !usesDetailedStateTax() ? List.of()
                : AlabamaPensionPreflight.pensionsToReview(currentPlan.getHousehold(), draft));
    }

    private boolean usesDetailedStateTax() {
        if (planningMode != null) {
            return planningMode.detailed();
        }
        return TaxPolicyResolution.fresh(currentPlan, stateLocalTaxesEnabled)
                .prospective()
                .map(options -> options.stateMode() == StateIncomeTaxMode.FIFTY_STATES)
                .orElse(false);
    }

    private List<TextField> textFields() {
        return List.of(projectionLengthField, deathYearField, postDeathExpenseFactorField,
                investmentReturnField, inflationRateField, healthcareInflationField,
                socialSecurityColaField, socialSecurityBenefitReductionField,
                socialSecurityBenefitReductionYearField, federalBracketGrowthField, standardDeductionGrowthField,
                futureFederalMarginalRateAdjustmentField, futureFederalMarginalRateEffectiveYearField,
                stateIncomeTaxRateField, localIncomeTaxRateField, estimatedHeirTaxRateField);
    }

    private PlanningAssumptions readValidated() {
        LocalDate start = read(projectionStartDatePicker, "Projection start date", () ->
                Objects.requireNonNull(projectionStartDatePicker.getConverter().fromString(
                        projectionStartDatePicker.getEditor().getText()), "A date is required."));
        int length = read(projectionLengthField, "Planning horizon (years)", () -> {
            int value = Integer.parseInt(projectionLengthField.getText().trim());
            if (value <= 0) {
                throw new IllegalArgumentException("Must be greater than zero.");
            }
            return value;
        });
        SocialSecurityReductionDraft reduction = readSocialSecurityReduction();
        PlanningAssumptions applied = currentPlan.getPlanningAssumptions();
        var chosen = inheritanceChoices.getSelectedToggle();
        var inheritance = !currentPlan.getHousehold().hasSpouse()
                ? applied.getEconomicAssumptions().getSpousalInheritance()
                : chosen == null ? null : new SpousalInheritanceAssumption((Treatment) chosen.getUserData());
        EconomicAssumptions economic = new EconomicAssumptions(
                percent(investmentReturnField, "Annual investment return"),
                percent(inflationRateField, "General inflation"),
                percent(healthcareInflationField, "Healthcare inflation"),
                percent(socialSecurityColaField, "Social Security COLA"),
                reduction.percent(),
                reduction.effectiveYear()).withSpousalInheritance(inheritance);
        BigDecimal bracket = percent(federalBracketGrowthField, "Federal tax bracket growth");
        BigDecimal deduction = percent(standardDeductionGrowthField, "Standard deduction growth");
        FutureFederalTaxRateChangeInput future =
                readFutureFederalRateChange(applied.getTaxAssumptions());
        BigDecimal state = percent(stateIncomeTaxRateField, "State income tax rate");
        BigDecimal local = percent(localIncomeTaxRateField, "Local income tax rate");
        BigDecimal heir = percent(estimatedHeirTaxRateField, "Estimated heir tax rate");
        var filingStatus = read(filingStatusComboBox, "Filing status", () ->
                Objects.requireNonNull(filingStatusComboBox.getValue(), "A selection is required."));
        TaxAssumptions tax = read(estimatedHeirTaxRateField, "Estimated heir tax rate", () ->
                new TaxAssumptions(bracket, deduction, state, local,
                        filingStatus, heir,
                        future.adjustment(), future.effectiveYear()));
        DeathScenario scenario = !currentPlan.getHousehold().hasSpouse() ? DeathScenario.BOTH_SURVIVE : read(deathScenarioComboBox, "Death scenario", () ->
                Objects.requireNonNull(deathScenarioComboBox.getValue(), "A selection is required."));
        DeathScenarioAssumptions appliedDeath = applied.getDeathScenarioAssumptions();
        boolean active = scenario != DeathScenario.BOTH_SURVIVE;
        // Preserve stored dormant policy on an unrelated edit, but retain the existing
        // clear-year/age behavior when explicitly switching an active scenario off.
        Integer dormantYear = appliedDeath.getDeathScenario() == DeathScenario.BOTH_SURVIVE
                ? appliedDeath.getDeathYear() : null;
        Integer dormantAge = appliedDeath.getDeathScenario() == DeathScenario.BOTH_SURVIVE
                ? appliedDeath.getSurvivorClaimingAge() : null;
        Integer year = !active ? dormantYear : read(deathYearField, "Death year", () -> {
            String text = deathYearField.getText().trim();
            Integer value = text.isEmpty() ? null : Integer.valueOf(text);
            if (value == null) {
                throw new IllegalArgumentException("A year is required.");
            }
            if (value != null && value <= 0) {
                throw new IllegalArgumentException("Must be greater than zero.");
            }
            return value;
        });
        Integer age = !active ? dormantAge : read(survivorClaimingAgeComboBox, "Survivor Benefit Claiming Age", () -> {
            Integer value = survivorClaimingAgeComboBox.getValue();
            if (value == null) {
                throw new IllegalArgumentException("An age is required.");
            }
            var choices = SurvivorBenefitClaimingPolicy.choices(currentPlan.getHousehold(), scenario, year);
            if (!choices.ages().contains(value)) {
                throw new IllegalArgumentException("Choose a valid age for the selected death scenario and year.");
            }
            // Immediate-at-death display uses the survivor's attained age. Keep the stored
            // election for the same scenario so ordinary Save preserves the projection inputs.
            Integer storedAge = appliedDeath.getSurvivorClaimingAge();
            if (choices.immediateAtDeath() && storedAge != null && scenario == appliedDeath.getDeathScenario()
                    && Objects.equals(year, appliedDeath.getDeathYear())) {
                return storedAge;
            }
            return value;
        });
        BigDecimal factor = percent(postDeathExpenseFactorField, "Post-death expense factor");
        DeathScenarioAssumptions death = read(postDeathExpenseFactorField, "Post-death expense factor", () ->
                new DeathScenarioAssumptions(scenario, year, age, factor));
        var jurisdiction = read(stateJurisdictionComboBox, "State of Residence", () ->
                Objects.requireNonNull(stateJurisdictionComboBox.getValue(), "A selection is required."));
        var lowIncomePolicy = guidedCreation ? applied.getStateTaxAssumptions().arkansasLowIncomePolicy()
                : read(arkansasLowIncomePolicy, "Arkansas Low-Income Tax Treatment", () ->
                        Objects.requireNonNull(arkansasLowIncomePolicy.getValue(), "A selection is required."));
        return new PlanningAssumptions(economic, tax, applied.getWithdrawalAssumptions(), death, length, start,
                new StateTaxAssumptions(jurisdiction, StateTaxAssumptions.CalculationMethod.SIMPLIFIED_STATE_ESTIMATE,
                        null, lowIncomePolicy));
    }

    private FutureFederalTaxRateChangeInput readFutureFederalRateChange(TaxAssumptions applied) {
        String adjustmentText = futureFederalMarginalRateAdjustmentField.getText().trim();
        String yearText = futureFederalMarginalRateEffectiveYearField.getText().trim();
        BigDecimal exactAdjustment = adjustmentText.replace("%", "").isBlank()
                ? null
                : read(futureFederalMarginalRateAdjustmentField, "Future federal tax rate change",
                        () -> parsePercent(adjustmentText.replace("%", "")));
        if (!yearText.isEmpty()) {
            read(futureFederalMarginalRateEffectiveYearField, "Effective year", () -> {
                int year = Integer.parseInt(yearText);
                if (year <= 0) {
                    throw new IllegalArgumentException("Must be positive.");
                }
                return year;
            });
        }
        Control missingField = exactAdjustment == null
                ? futureFederalMarginalRateAdjustmentField
                : futureFederalMarginalRateEffectiveYearField;
        FutureFederalTaxRateChangeInput parsed = read(missingField, "Future federal tax rate change",
                () -> FutureFederalTaxRateChangeInput.parse(adjustmentText, yearText));
        BigDecimal appliedAdjustment = applied.getFutureFederalMarginalRateAdjustment();
        // An untouched persisted rate must not be rounded by the shared input parser.
        if (exactAdjustment != null && appliedAdjustment != null
                && exactAdjustment.compareTo(appliedAdjustment) == 0) {
            return new FutureFederalTaxRateChangeInput(appliedAdjustment, parsed.effectiveYear());
        }
        return parsed;
    }

    // Only editable values participate. Normalize BigDecimals without losing numeric precision.
    private static List<Object> values(PlanningAssumptions assumptions) {
        EconomicAssumptions economic = assumptions.getEconomicAssumptions();
        TaxAssumptions tax = assumptions.getTaxAssumptions();
        DeathScenarioAssumptions death = assumptions.getDeathScenarioAssumptions();
        return Arrays.<Object>asList(assumptions.getProjectionStartDate(), assumptions.getProjectionLengthYears(),
                economic.getExpectedAnnualInvestmentReturn(), economic.getGeneralInflationRate(),
                economic.getHealthcareInflationRate(), economic.getSocialSecurityColaRate(),
                economic.getSocialSecurityBenefitReductionPercent(),
                economic.getSocialSecurityBenefitReductionEffectiveYear(),
                economic.getSpousalInheritance(),
                tax.getFilingStatus(), tax.getFederalTaxBracketGrowthRate(), tax.getStandardDeductionGrowthRate(),
                tax.getFutureFederalMarginalRateAdjustment(), tax.getFutureFederalMarginalRateEffectiveYear(),
                assumptions.getStateTaxAssumptions(), tax.getStateIncomeTaxRate(), tax.getLocalIncomeTaxRate(), tax.getEstimatedHeirTaxRateOnTaxDeferredAssets(),
                death.getDeathScenario(), death.getDeathYear(), death.getSurvivorClaimingAge(),
                death.getPostDeathExpenseFactor()).stream()
                .map(value -> value instanceof BigDecimal decimal ? decimal.stripTrailingZeros() : value)
                .toList();
    }

    private BigDecimal percent(TextField field, String name) {
        return read(field, name, () -> parsePercent(field.getText()));
    }

    private BigDecimal reductionPercent(TextField field) {
        return read(field, "Social Security Benefit Reduction", () -> {
            BigDecimal value = new BigDecimal(field.getText().trim().replace("%", ""));
            if (value.compareTo(BigDecimal.ZERO) < 0 || value.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("Enter a percentage from 0 through 100.");
            }
            return value;
        });
    }

    private SocialSecurityReductionDraft readSocialSecurityReduction() {
        boolean percentBlank = socialSecurityBenefitReductionField.getText().trim().isEmpty();
        boolean yearBlank = socialSecurityBenefitReductionYearField.getText().trim().isEmpty();
        if (percentBlank && yearBlank) {
            return new SocialSecurityReductionDraft(BigDecimal.ZERO, 2032);
        }
        if (percentBlank) {
            return read(socialSecurityBenefitReductionField, "Social Security Benefit Reduction", () -> {
                throw new IllegalArgumentException("Enter a percentage when an effective year is specified.");
            });
        }
        if (yearBlank) {
            return read(socialSecurityBenefitReductionYearField, "Reduction Effective Year", () -> {
                throw new IllegalArgumentException("Enter an effective year when a reduction percentage is specified.");
            });
        }
        return new SocialSecurityReductionDraft(
                reductionPercent(socialSecurityBenefitReductionField),
                reductionYear(socialSecurityBenefitReductionYearField));
    }

    private record SocialSecurityReductionDraft(BigDecimal percent, int effectiveYear) { }

    private int reductionYear(TextField field) {
        return read(field, "Reduction Effective Year", () -> {
            String text = field.getText().trim();
            if (!text.matches("[0-9]{4}")) {
                throw new IllegalArgumentException("Enter a four-digit calendar year from 1000 through 9999.");
            }
            int year = Integer.parseInt(text);
            if (year < 1000 || year > 9999) {
                throw new IllegalArgumentException("Enter a four-digit calendar year from 1000 through 9999.");
            }
            return year;
        });
    }

    private static <T> T read(Control control, String name, Supplier<T> parser) {
        try {
            return parser.get();
        }
        catch (RuntimeException exception) {
            throw new InputException(control, name + ": "
                    + (exception instanceof NumberFormatException ? "Enter a valid number."
                    : exception.getMessage() == null ? "Enter a valid value." : exception.getMessage()));
        }
    }

    private static final class InputException extends IllegalArgumentException {
        private final Control control;

        private InputException(Control control, String message) {
            super(message);
            this.control = control;
        }
    }

    private void updateDeathScenarioFields() {

        if (loading) {
            return;
        }

        boolean deathScenarioActive =
                deathScenarioComboBox.getValue()
                        != null
                        && deathScenarioComboBox.getValue()
                        != DeathScenario.BOTH_SURVIVE;

        deathYearField.setDisable(
                !deathScenarioActive);

        SurvivorBenefitClaimingControls.update(currentPlan, deathScenarioComboBox.getValue(),
                deathYearField.getText(), survivorClaimingAgeComboBox, survivorAgeLabel);

        postDeathExpenseFactorField.setDisable(
                !deathScenarioActive);
    }

    private BigDecimal parsePercent(
            String text) {

        return new BigDecimal(
                text.trim())
                .divide(
                        new BigDecimal("100"));
    }

    private String toPercent(
            BigDecimal rate) {

        return rate
                .multiply(
                        new BigDecimal("100"))
                .stripTrailingZeros()
                .toPlainString();
    }

    public void setOnPlanChanged(
            Runnable onPlanChanged) {

        this.onPlanChanged =
                onPlanChanged;
    }

    public void setOnOpeningRmdRequested(
            Runnable onOpeningRmdRequested) {

        this.onOpeningRmdRequested = onOpeningRmdRequested;
    }

    public void setOnWorkspaceEditCompleted(Runnable callback) {
        onWorkspaceEditCompleted = callback;
    }

    private void requestOpeningRmdInformation() {

        if (onOpeningRmdRequested != null) {
            onOpeningRmdRequested.run();
        }
    }

    private void updateOpeningRmdButtonVisibility() {

        boolean stale = currentPlan != null && !OpeningRmdWorkflowService.staleAccounts(currentPlan).isEmpty();
        boolean visible = stale || currentPlan != null && new OpeningRmdWorkflowService().isRequired(currentPlan);

        openingRmdButton.setVisible(visible);
        openingRmdButton.setManaged(visible);
        openingRmdButton.setText(stale
                ? "Review Opening RMD Information..." : "Opening RMD Information...");
    }

    private void notifyPlanChanged() {

        if (onPlanChanged != null) {
            onPlanChanged.run();
        }
    }
}
