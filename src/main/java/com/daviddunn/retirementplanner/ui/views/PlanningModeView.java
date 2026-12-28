package com.daviddunn.retirementplanner.ui.views;

import com.daviddunn.retirementplanner.app.projection.TaxPolicyResolution;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy;
import com.daviddunn.retirementplanner.domain.tax.LegacyTaxPolicyCompatibility;
import com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode;
import com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.geometry.Insets;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.util.function.Consumer;

/** Second presentation of the shared Assumptions edit session. No projection decisions live here. */
public final class PlanningModeView extends VBox {
    private static final String OFF = "State Taxes OFF";
    private static final String BASIC = "Basic State Estimator";
    private static final String ESTIMATOR = "State Tax Estimator";

    private final ComboBox<NiitCalculationMode> niitChoice = new ComboBox<>();
    private final SimpleBooleanProperty niitChanged = new SimpleBooleanProperty();
    private final Label disclosure = text("");
    private final VBox niitEditor;
    private static final String DETAILED = "Detailed State Calculations";
    private static final String ON = "State Taxes ON";

    private final ToggleGroup modes = new ToggleGroup();
    private final RadioButton basic = choice("Basic Mode", "mode-basic",
            "Simplified financial calculations. Net Investment Income Tax (NIIT) is not modeled.");
    private final RadioButton advanced = choice("Advanced Mode", "mode-advanced",
            "Advanced financial calculations, including supported Net Investment Income Tax (NIIT) treatment.");
    private final Button establish = new Button("Use Selected Mode Explicitly");
    private final ComboBox<String> treatment = new ComboBox<>();
    private final CheckBox independentEstimator = new CheckBox("Use independent State Tax Estimator (NIIT OFF)");
    private final VBox estimatorChoice;
    private final Label explanation = text("");
    private final Label retained = text("Your state of residence is retained, but state and local income taxes are not calculated.");
    private final Label summary = text("");
    private final Label heading = text("");
    private final Label introduction = text("");
    private final Label preferenceLabel = text("");
    private final Label legacyHelp = text("");
    private final VBox modeCard;
    private final VBox details;
    private final ComboBox<StateTaxJurisdiction> residence;
    private final BasicStateTaxEstimatorPane estimator;
    private final Label estimatorNotice = text("Apply the mode and residence first. Then review the estimator for the saved residence.");
    private RetirementPlan plan;
    private boolean savedPreference;
    private boolean updating;

    PlanningModeView(ComboBox<StateTaxJurisdiction> residence, Node residenceRow,
                     Node arkansas, Node pensionNotice, Node stateRate, Node localRate,
                     BasicStateTaxEstimatorPane estimator, Button originalApply, Button originalCancel, Label status,
                     Runnable modeEdited, Consumer<Boolean> preferenceEdited, Runnable applyIndependentEstimator,
                     Consumer<NiitCalculationMode> applyNiit) {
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
        modeCard = card("Planning Mode", basic, advanced, legacyHelp, establish);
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
        var preference = card("State Tax Configuration", preferenceLabel, treatment,
                text("Application-wide preference for new projections of legacy plans. "
                        + "Independent tax policies and saved results keep their own treatment."), explanation);
        var location = card("State of Residence", residenceRow, retained);
        details = card("Detailed State Settings", arkansas, pensionNotice, stateRate, localRate);
        details.setId("detailed-state-settings");
        heading.getStyleClass().add("assumptions-section-heading");
        summary.setId("selected-configuration");
        niitChoice.setId("federal-niit");
        niitChoice.getItems().setAll(NiitCalculationMode.OFF, NiitCalculationMode.ON);
        niitChoice.valueProperty().addListener((o, old, next) -> render());
        var niitLabel = text("Federal NIIT");
        niitLabel.setLabelFor(niitChoice);
        niitEditor = new VBox(6, niitLabel, niitChoice, disclosure);
        var selected = new VBox(10, heading, summary, niitEditor,
                text("Editor selections only. Results and history reflect the configuration used when calculated."));
        selected.getStyleClass().add("assumptions-card");
        independentEstimator.setId("independent-estimator");
        independentEstimator.setWrapText(true);
        independentEstimator.disableProperty().bind(originalApply.disableProperty().not());
        independentEstimator.disableProperty().addListener((o, old, disabled) -> {
            if (disabled) independentEstimator.setSelected(false);
        });
        estimatorChoice = card("Estimator for this plan", independentEstimator,
                text("Supports married households. Apply or cancel other edits first. Apply Configuration replaces "
                        + "legacy routing for this plan only. This editor cannot switch it back. "
                        + "Saved estimator assumptions are retained. Recalculate separately."));
        independentEstimator.selectedProperty().addListener((o, old, selectedEstimator) -> render());
        treatment.disableProperty().bind(independentEstimator.selectedProperty());
        var left = new VBox(14, estimatorChoice, modeCard, preference);
        var right = new VBox(14, location, selected, details);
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
        var content = new VBox(14, introduction, columns, estimatorNotice, estimator);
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
        apply.disableProperty().bind(originalApply.disableProperty().and(independentEstimator.selectedProperty().not()).and(niitChanged.not()));
        apply.setOnAction(event -> {
            if (independentEstimator.isSelected()) applyIndependentEstimator.run();
            else if (niitChanged.get()) applyNiit.accept(niitChoice.getValue());
            else originalApply.fire();
        });
        cancel.disableProperty().bind(originalCancel.disableProperty().and(independentEstimator.selectedProperty().not()).and(niitChanged.not()));
        cancel.setOnAction(event -> {
            independentEstimator.setSelected(false);
            if (niitChanged.get()) niitChoice.setValue(plan.getIndependentTaxPolicy().options().niitMode());
            originalCancel.fire();
        });
        var message = text("");
        message.textProperty().bind(status.textProperty());
        var footer = new VBox(6, new FlowPane(10, 6, apply, cancel,
                text("Apply and Cancel include pending Assumptions edits.")), message);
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

    void load(RetirementPlan plan, boolean enabled) {
        this.plan = plan;
        savedPreference = enabled;
        updating = true;
        boolean independent = plan.getIndependentTaxPolicy() != null;
        independentEstimator.setSelected(false);
        boolean editable = independent && plan.getIndependentTaxPolicy().options().stateMode() != StateIncomeTaxMode.FIFTY_STATES;
        show(niitEditor, editable);
        show(niitChoice, editable);
        niitChoice.setDisable(!editable);
        niitChoice.setValue(editable ? plan.getIndependentTaxPolicy().options().niitMode() : null);
        show(independentEstimator, !independent);
        show(estimatorChoice, !independent);
        introduction.setText(independent
                ? "Apply Configuration to accept changes to this plan. Then select Recalculate Projection in Results."
                : "Configure the financial calculation mode and state income tax treatment for this plan.");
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

    void render() {
        if (plan == null || updating) return;
        var policy = plan.getIndependentTaxPolicy();
        boolean independent = policy != null;
        var state = residence.getValue();
        String route;
        String niit;
        String prefix;
        boolean pendingEstimator = independentEstimator.isSelected();
        var selection = niitChoice.getValue();
        niitChanged.set(independent && niitEditor.isVisible() && selection != null && selection != policy.options().niitMode());
        disclosure.setText(selection == NiitCalculationMode.ON
                ? "Net Investment Income Tax is calculated within supported modeling boundaries."
                : "Net Investment Income Tax is not modeled.");
        modeCard.setDisable(independent || pendingEstimator);
        if (pendingEstimator) {
            heading.setText("Proposed Independent Tax Policy");
            route = ESTIMATOR;
            niit = "OFF";
            prefix = "Apply Configuration to use the independent estimator for this plan.";
            explanation.setText("The legacy preference will stay unchanged.");
        } else if (independent) {
            heading.setText("Independent Tax Policy");
            route = switch (policy.options().stateMode()) {
                case OFF -> OFF;
                case ESTIMATOR -> ESTIMATOR;
                case FIFTY_STATES -> DETAILED;
            };
            niit = policy.options().niitMode().name();
            prefix = "Saved plan policy" + (niitChanged.get() ? " (NIIT change pending)" : "");
            explanation.setText("Changing this preference does not change this plan’s independent tax policy.");
        } else {
            heading.setText("Selected Calculation Configuration");
            route = treatment.getValue();
            niit = mode() == FinancialCalculationMode.BASIC ? "Not Modeled" : "Supported income sources only";
            prefix = "Financial Calculation Mode    " + mode();
            if (establish.isVisible()) {
                prefix += " (implicit)";
                legacyHelp.setText("This plan has no explicit mode. Its original routing is retained until you explicitly choose a mode.");
            }
            explanation.setText(switch (route) {
                case OFF -> "State and local income tax calculations are bypassed. Available in both Basic and Advanced modes.";
                case ON -> "The existing legacy calculation route is preserved. An implicit Basic mode does not select the Basic State Estimator.";
                case BASIC -> "The legacy estimator supports single-person plans only. For married households, "
                        + "use the independent State Tax Estimator above. This choice keeps NIIT off.";
                default -> "Uses the existing individual state income tax calculator for the selected state, where supported. Available in Advanced mode.\n\n"
                        + "Some account types, income sources and spousal succession scenarios remain subject to existing state-specific calculation restrictions.";
            });
        }
        summary.setText(prefix + "\n\nState Tax Method    " + route
                + "\nState of Residence    " + (state == null ? "Select a state" : state.displayName())
                + (niitEditor.isVisible() ? "\nSaved Federal NIIT    " : "\nFederal NIIT    ") + niit);
        show(retained, OFF.equals(route));
        show(details, DETAILED.equals(route) || ON.equals(route));
        boolean estimate = BASIC.equals(route) || ESTIMATOR.equals(route);
        estimator.setVisible(estimate);
        boolean needsBasic = !TaxPolicyResolution.independentEstimator(plan)
                && FinancialCalculationPolicy.resolved(plan) != FinancialCalculationMode.BASIC;
        boolean pending = pendingEstimator || needsBasic || plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction() != state;
        estimatorNotice.setText(pendingEstimator ? "Apply Configuration before reviewing the estimator."
                : independent && needsBasic
                ? "The saved estimator can be viewed here. Editing is unavailable under the existing plan restrictions."
                : independent ? "Apply the residence first. Then review the estimator for the saved residence."
                : "Apply the mode and residence first. Then review the estimator for the saved residence.");
        estimator.setDisable(pending);
        show(estimatorNotice, estimate && pending);
    }
}
