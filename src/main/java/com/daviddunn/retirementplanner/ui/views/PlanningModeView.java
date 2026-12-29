package com.daviddunn.retirementplanner.ui.views;

import com.daviddunn.retirementplanner.app.projection.TaxPolicyResolution;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.tax.*;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.Objects;
import java.util.function.Consumer;

/** Tax Configuration retains the original workspace ID and the shared Assumptions transaction. */
public final class PlanningModeView extends VBox {
    private static final String OFF = "State Taxes OFF";
    private static final String BASIC = "Basic State Estimator";
    private static final String ESTIMATOR = "State Tax Estimator";
    private static final String DETAILED = "Detailed State Calculations";
    private static final String ON = "State Taxes ON";

    private final ToggleGroup methods = new ToggleGroup();
    private final ComboBox<NiitCalculationMode> niitChoice = new ComboBox<>();
    private final CheckBox adoption = new CheckBox("Use independent tax settings for this plan");
    private final Label availability = text("");
    private final Label disclosure = text("");
    private final VBox methodEditor;
    private final VBox niitEditor;
    private final Runnable draftEdited;
    private RetirementPlan draft;
    private boolean reviewRequired;

    private final ToggleGroup modes = new ToggleGroup();
    private final RadioButton basic = choice("Basic Mode", "mode-basic",
            "Simplified financial calculations. Net Investment Income Tax (NIIT) is not modeled.");
    private final RadioButton advanced = choice("Advanced Mode", "mode-advanced",
            "Advanced financial calculations, including supported Net Investment Income Tax (NIIT) treatment.");
    private final Button establish = new Button("Use Selected Mode Explicitly");
    private final ComboBox<String> treatment = new ComboBox<>();
    private final Label explanation = text("");
    private final Label retained = text("Your state of residence is retained, but state and local income taxes are not calculated.");
    private final Label summary = text("");
    private final Label introduction = text("");
    private final Label preferenceLabel = text("");
    private final Label legacyHelp = text("");
    private final VBox modeCard;
    private final VBox details;
    private final VBox legacyRates;
    private final ComboBox<StateTaxJurisdiction> residence;
    private final BasicStateTaxEstimatorPane estimator;
    private RetirementPlan plan;
    private boolean savedPreference;
    private boolean updating;

    PlanningModeView(ComboBox<StateTaxJurisdiction> residence, Node residenceRow,
                     Node arkansas, Node pensionNotice, Node stateRate, Node localRate,
                     BasicStateTaxEstimatorPane estimator, Button originalApply, Button originalCancel, Label status,
                     Runnable modeEdited, Consumer<Boolean> preferenceEdited, Runnable draftEdited,
                     Runnable applyConfiguration) {
        this.draftEdited = draftEdited;
        this.residence = residence;
        this.estimator = estimator;
        setId("planning-mode-editor");
        setSpacing(12);
        setPadding(new Insets(12));
        getStyleClass().add("assumptions-view");
        getStylesheets().add(getClass().getResource("/css/assumptions.css").toExternalForm());

        establish.setId("establish-financial-calculation-mode");
        establish.setOnAction(event -> {
            selectExplicitMode();
            modeEdited.run();
            render();
        });
        modeCard = card("Legacy calculation mode", basic, advanced, legacyHelp, establish);
        modes.selectedToggleProperty().addListener((o, old, next) -> {
            if (updating || plan == null || next == null) return;
            selectExplicitMode();
            modeEdited.run();
            render();
        });
        treatment.setId("state-tax-treatment");
        treatment.setMaxWidth(380);
        preferenceLabel.setLabelFor(treatment);
        treatment.valueProperty().addListener((o, old, next) -> {
            if (!updating && plan != null && next != null) {
                preferenceEdited.accept(enabled());
                render();
            }
        });
        var preference = card("Legacy application preference", preferenceLabel, treatment,
                text("Applies to legacy plans only. Editing this preference changes the application setting."), explanation);
        var location = card("Residence", residenceRow, retained);
        details = card("Detailed State Settings", arkansas, pensionNotice,
                text("The selected jurisdiction and plan inputs determine which detailed rules are available."));
        legacyRates = card("Legacy rate fields", stateRate, localRate);
        details.setId("detailed-state-settings");
        summary.setId("selected-configuration");
        availability.setId("calculation-availability");
        adoption.setId("adopt-independent-tax");
        adoption.setWrapText(true);
        var adoptionHelp = text("Apply Configuration changes this plan to independent settings. "
                + "Fresh Social Security and Monte Carlo analyses are unavailable for independent plans. "
                + "Saved analyses remain accessible. To keep legacy access, use Save As before adoption "
                + "and reopen the original for legacy authoring. This editor cannot undo adoption.");
        adoptionHelp.visibleProperty().bind(adoption.visibleProperty());
        adoptionHelp.managedProperty().bind(adoption.visibleProperty());
        methodEditor = card("State Tax Method",
                method("Off", StateIncomeTaxMode.OFF),
                method(ESTIMATOR, StateIncomeTaxMode.ESTIMATOR),
                method(DETAILED, StateIncomeTaxMode.FIFTY_STATES),
                text("Off retains your residence. Detailed calculations can include a calculated zero. "
                        + "Availability depends on the jurisdiction and the plan."));
        niitChoice.setId("federal-niit");
        niitChoice.getItems().setAll(NiitCalculationMode.OFF, NiitCalculationMode.ON);
        niitChoice.setConverter(new javafx.util.StringConverter<>() {
            public String toString(NiitCalculationMode value) {
                return value == null ? "" : value == NiitCalculationMode.ON ? "On" : "Off";
            }
            public NiitCalculationMode fromString(String value) {
                return NiitCalculationMode.valueOf(value.toUpperCase(java.util.Locale.ROOT));
            }
        });
        var niitLabel = text("Federal Net Investment Income Tax");
        niitLabel.setLabelFor(niitChoice);
        niitLabel.getStyleClass().add("assumptions-section-heading");
        niitEditor = new VBox(6, niitLabel, niitChoice, disclosure);
        niitEditor.getStyleClass().add("assumptions-card");
        var selected = card("Calculation availability", availability, summary,
                text("Results and history retain the settings used for the selected calculation."));
        adoption.selectedProperty().addListener((o, old, next) -> {
            if (!updating) {
                if (!next) {
                    // Abandon the provisional adoption, including any review made under it.
                    draft = createDraft(plan);
                    estimator.load(draft);
                }
                preferenceEdited.accept(enabled());
                edited();
            }
        });
        niitChoice.valueProperty().addListener((o, old, next) -> edited());
        methods.selectedToggleProperty().addListener((o, old, next) -> edited());
        var left = new VBox(14, location, methodEditor, niitEditor);
        var right = new VBox(14, selected, details);
        var columns = new GridPane();
        columns.setHgap(16);
        columns.setVgap(14);
        columns.add(left, 0, 0);
        columns.add(right, 1, 0);
        GridPane.setValignment(right, javafx.geometry.VPos.TOP);
        GridPane.setValignment(left, javafx.geometry.VPos.TOP);
        Runnable layout = () -> {
            boolean wide = getWidth() >= 940;
            var first = new ColumnConstraints();
            first.setPercentWidth(wide ? 50 : 100);
            columns.getColumnConstraints().setAll(first);
            if (wide) {
                var second = new ColumnConstraints();
                second.setPercentWidth(50);
                columns.getColumnConstraints().add(second);
            }
            GridPane.setColumnIndex(right, wide ? 1 : 0);
            GridPane.setRowIndex(right, wide ? 0 : 1);
        };
        widthProperty().addListener((o, old, next) -> {
            if ((old.doubleValue() >= 940) != (next.doubleValue() >= 940)) layout.run();
        });
        layout.run();
        var legacy = new TitledPane("Legacy settings and analyzer access", new VBox(12, modeCard, preference, legacyRates));
        legacy.setId("legacy-tax-settings");
        legacy.setExpanded(false);
        var content = new VBox(14, introduction, adoption, adoptionHelp, columns, estimator, legacy);
        content.setPadding(new Insets(4, 12, 6, 4));
        var scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        scroll.setMinHeight(0);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        var apply = new Button("Apply Configuration");
        apply.setId("apply-configuration");
        var cancel = new Button("Cancel");
        cancel.setId("cancel-configuration");
        apply.disableProperty().bind(originalApply.disableProperty());
        apply.setOnAction(event -> applyConfiguration.run());
        cancel.disableProperty().bind(originalCancel.disableProperty());
        cancel.setOnAction(event -> originalCancel.fire());
        var message = text("");
        message.textProperty().bind(status.textProperty());
        var footer = new VBox(6, new FlowPane(10, 6, apply, cancel,
                text("Apply and Cancel include Assumptions edits. Save the applied plan and recalculate separately in Results.")), message);
        footer.getStyleClass().add("assumptions-footer");
        getChildren().setAll(scroll, footer);
    }

    private RadioButton choice(String title, String id, String description) {
        var button = new RadioButton(title + "\n" + description);
        button.setId(id);
        button.setToggleGroup(modes);
        button.setWrapText(true);
        button.setMaxWidth(Double.MAX_VALUE);
        button.setMinHeight(USE_PREF_SIZE);
        button.getStyleClass().add("planning-choice");
        return button;
    }

    private static Label text(String value) {
        var label = new Label(value);
        label.setWrapText(true);
        label.setMinWidth(0);
        label.setMinHeight(USE_PREF_SIZE);
        label.setMaxWidth(Double.MAX_VALUE);
        return label;
    }

    private static VBox card(String title, Node... fields) {
        var label = text(title);
        label.getStyleClass().add("assumptions-section-heading");
        var box = new VBox(10, label);
        box.getChildren().addAll(fields);
        box.getStyleClass().add("assumptions-card");
        return box;
    }

    private static void show(Node node, boolean visible) {
        node.setVisible(visible);
        node.setManaged(visible);
    }

    private RadioButton method(String label, StateIncomeTaxMode value) {
        var choice = new RadioButton(label);
        choice.setToggleGroup(methods);
        choice.setUserData(value);
        choice.setId("tax-method-" + value.name().toLowerCase(java.util.Locale.ROOT));
        choice.setWrapText(true);
        return choice;
    }

    private void edited() {
        if (updating || plan == null) return;
        render();
        draftEdited.run();
    }

    void load(RetirementPlan plan, boolean enabled) {
        if (this.plan != plan) reviewRequired = false;
        this.plan = plan;
        savedPreference = enabled;
        updating = true;
        boolean independent = plan.getIndependentTaxPolicy() != null;
        var options = TaxPolicyResolution.fresh(plan, enabled).prospective().orElseThrow();
        methods.selectToggle(methods.getToggles().stream()
                .filter(choice -> choice.getUserData() == options.stateMode()).findFirst().orElseThrow());
        adoption.setSelected(false);
        show(adoption, !independent);
        niitChoice.setValue(options.niitMode());
        draft = createDraft(plan);
        estimator.load(draft);
        introduction.setText(independent
                ? "Independent tax settings. Apply Configuration updates the plan. Fresh Social Security and Monte Carlo analyses are unavailable. Saved analyses remain accessible."
                : "This plan uses legacy settings. Keep them for supported analyzer workflows or explicitly adopt independent settings.");
        if (reviewRequired) requireReview();
        show(modeCard, !independent);
        modeCard.setDisable(independent);
        modes.selectToggle(independent ? null :
                FinancialCalculationPolicy.resolved(plan) == FinancialCalculationMode.BASIC ? basic : advanced);
        show(establish, !independent && plan.getFinancialCalculationMode() == null);
        show(legacyHelp, establish.isVisible());
        preferenceLabel.setText(independent ? "Application preference for legacy plans" : "State and Local Income Tax Treatment");
        options(enabled);
        render();
    }

    private static RetirementPlan createDraft(RetirementPlan plan) {
        // Only the private root is edited. Household and account references are read-only.
        var draft = new RetirementPlan(plan.getHousehold(), plan.getAccountPortfolio(), plan.getPlanningAssumptions(),
                plan.getRothConversionRequest(), plan.getNonInvestableAssets(), null, plan.getConditionalBenefits());
        draft.copyFinancialCalculationModeFrom(plan);
        draft.setBasicStateTaxEstimatorAssumptions(plan.getBasicStateTaxEstimatorAssumptions());
        if (plan.getIndependentTaxPolicy() != null) draft.setIndependentTaxPolicy(plan.getIndependentTaxPolicy());
        return draft;
    }

    private void selectExplicitMode() {
        show(establish, false);
        show(legacyHelp, false);
        options(enabled());
    }

    private void options(boolean enabled) {
        updating = true;
        var intent = LegacyTaxPolicyCompatibility.interpret(
                LegacyTaxPolicyCompatibility.Source.FRESH_CONFIGURATION,
                establish.isVisible() ? null : mode(), true);
        String active = plan.getIndependentTaxPolicy() != null ? ON
                : intent instanceof LegacyTaxPolicyCompatibility.ConfiguredIntent configured
                ? configured.options().stateMode() == StateIncomeTaxMode.ESTIMATOR ? BASIC : DETAILED
                : ON;
        treatment.getSelectionModel().clearSelection();
        treatment.setItems(javafx.collections.FXCollections.observableArrayList(OFF, active));
        treatment.getSelectionModel().select(enabled ? 1 : 0);
        updating = false;
    }

    FinancialCalculationMode mode() {
        return basic.isSelected() ? FinancialCalculationMode.BASIC
                : advanced.isSelected() ? FinancialCalculationMode.ADVANCED : null;
    }

    Control modeControl() {
        return basic;
    }

    boolean enabled() {
        return !OFF.equals(treatment.getValue());
    }

    boolean preferenceChanged() {
        return plan != null && enabled() != savedPreference;
    }

    public void requireReview() {
        reviewRequired = true;
        introduction.setText("Review the prefilled settings. Choose independent settings or keep the legacy route, then apply before calculating.");
        draftEdited.run();
    }

    public boolean reviewRequired() {
        return reviewRequired;
    }

    void reviewed() {
        reviewRequired = false;
    }

    boolean independent() {
        return plan != null && (plan.getIndependentTaxPolicy() != null || adoption.isSelected());
    }

    IndependentPlanTaxPolicy proposedPolicy() {
        if (!independent()) return null;
        var method = (StateIncomeTaxMode) methods.getSelectedToggle().getUserData();
        return new IndependentPlanTaxPolicy(1, new TaxCalculationOptions(method, niitChoice.getValue()));
    }

    BasicStateTaxEstimatorAssumptions proposedEstimate() {
        return draft.getBasicStateTaxEstimatorAssumptions();
    }

    boolean pending() {
        return plan != null && (reviewRequired || estimator.hasPendingInput()
                || independent() && (niitChoice.getValue() == null || methods.getSelectedToggle() == null
                    || !Objects.equals(plan.getIndependentTaxPolicy(), proposedPolicy()))
                || !Objects.equals(plan.getBasicStateTaxEstimatorAssumptions(), proposedEstimate()));
    }

    boolean detailed() {
        return independent() ? methods.getSelectedToggle() != null
                && methods.getSelectedToggle().getUserData() == StateIncomeTaxMode.FIFTY_STATES
                : DETAILED.equals(treatment.getValue()) || ON.equals(treatment.getValue());
    }

    boolean validateDraft() {
        if (independent() && (methods.getSelectedToggle() == null || niitChoice.getValue() == null)) {
            availability.setText("Select both a state tax method and Federal NIIT.");
            niitChoice.requestFocus();
            return false;
        }
        if (estimator.hasPendingInput()) {
            availability.setText("Return to State Tax Estimator. Choose Review and Apply, Save Draft or Revert before applying the configuration.");
            estimator.setExpanded(true);
            estimator.requestFocus();
            return false;
        }
        return true;
    }

    void refreshPlanInputs() {
        if (plan == null) return;
        // Rebind read-only inputs after unrelated edits without replacing the pending review.
        draft.setRothConversionRequest(plan.getRothConversionRequest());
        draft.setConditionalBenefits(plan.getConditionalBenefits());
        render();
    }

    void render() {
        if (plan == null || updating) return;
        boolean explicit = independent();
        boolean adopting = adoption.isSelected();
        show(methodEditor, explicit);
        show(niitEditor, explicit);
        show(niitChoice, explicit);
        niitChoice.setDisable(!explicit);
        modeCard.setDisable(explicit);
        treatment.setDisable(adopting);
        adoption.setDisable(preferenceChanged() || plan.getFinancialCalculationMode() != null
                && plan.getFinancialCalculationMode() != mode() || plan.getFinancialCalculationMode() == null
                && !establish.isVisible());
        var state = residence.getValue();
        if (state == null || explicit && (niitChoice.getValue() == null || methods.getSelectedToggle() == null)) {
            availability.setText("Select a designated state, tax method and Federal NIIT.");
            return;
        }
        String route;
        String niit;
        String prefix;
        if (explicit) {
            var policy = proposedPolicy();
            route = switch (policy.options().stateMode()) {
                case OFF -> OFF;
                case ESTIMATOR -> ESTIMATOR;
                case FIFTY_STATES -> DETAILED;
            };
            niit = niitChoice.getValue().name();
            draft.setIndependentTaxPolicy(policy);
            prefix = "Independent tax configuration";
            disclosure.setText(niitChoice.getValue() == NiitCalculationMode.ON
                    ? "Net Investment Income Tax is calculated within supported modeling boundaries."
                    : "Net Investment Income Tax is not modeled.");
            explanation.setText("Changing this preference does not change an independent tax policy.");
        } else {
            route = treatment.getValue();
            niit = mode() == FinancialCalculationMode.BASIC ? "Not Modeled" : "Supported income sources only";
            prefix = "Financial Calculation Mode    " + mode();
            if (establish.isVisible()) {
                prefix += " (implicit)";
                legacyHelp.setText("This plan has no explicit mode. The original routing remains until you explicitly choose a mode.");
                niit = TaxPolicyResolution.fresh(plan, enabled()).prospective().orElseThrow().niitMode().name();
            }
            explanation.setText(switch (route) {
                case OFF -> "State and local income tax calculations are bypassed.";
                case ON -> "The original legacy route is preserved. An implicit mode does not select the estimator.";
                case BASIC -> "The legacy estimator supports single-person plans only. Independent settings support married households.";
                default -> "Uses the available individual state calculator and legacy source restrictions.";
            });
        }
        summary.setText(prefix + "\nState Tax Method    " + route
                + "\nDesignated State    " + state.displayName() + "\nFederal NIIT    " + niit);
        show(retained, OFF.equals(route));
        show(details, detailed());
        show(legacyRates, !explicit && detailed());
        boolean estimate = BASIC.equals(route) || ESTIMATOR.equals(route);
        draft.setPlanningAssumptions(plan.getPlanningAssumptions().withStateTaxAssumptions(
                new com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions(state,
                        com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions.CalculationMethod.SIMPLIFIED_STATE_ESTIMATE,
                        null, plan.getPlanningAssumptions().getStateTaxAssumptions().arkansasLowIncomePolicy())));
        estimator.setVisible(estimate);
        if (estimate) {
            estimator.load(draft);
            estimator.setVisible(true);
        }
        estimator.setDisable(!explicit && FinancialCalculationPolicy.resolved(plan) != FinancialCalculationMode.BASIC);
        availability.setText(explicit ? ApplicationController.taxConfigurationNotice(draft)
                : "Legacy calculation and analyzer availability depend on the application preference and plan inputs.");
    }
}
