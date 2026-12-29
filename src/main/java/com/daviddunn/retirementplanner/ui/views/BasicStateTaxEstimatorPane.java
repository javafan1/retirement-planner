package com.daviddunn.retirementplanner.ui.views;

import com.daviddunn.retirementplanner.app.projection.TaxPolicyResolution;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions.Review;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxReferenceCatalog;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxReferenceCatalog.Entry;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxReferenceCatalog.Field;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy;
import com.daviddunn.retirementplanner.persistence.BasicStateTaxReferenceReader;
import com.daviddunn.retirementplanner.persistence.BasicStateTaxReferenceReader.Availability;
import com.daviddunn.retirementplanner.ui.controls.InputHelp;
import com.daviddunn.retirementplanner.ui.controls.RequiredFieldSupport;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.VBox;

import java.math.BigDecimal;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Review binds to the displayed residence. The workspace supplies a private draft plan. */
final class BasicStateTaxEstimatorPane extends TitledPane {
    private final TextField rate = field("basic-state-rate");
    private final TextField socialSecurity = field("basic-state-social-security");
    private final TextField pension = field("basic-state-pension");
    private final TextField pretax = field("basic-state-pretax");
    private final TextField conversion = field("basic-state-conversion");
    private final TextField deduction = field("basic-state-deduction");
    private final CheckBox indexed = new CheckBox("Adjust deduction for general inflation");
    private final Label residence = new Label();
    private final Label householdPolicy = new Label(
            com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.HOUSEHOLD_ESTIMATOR_DISCLOSURE);
    private final Label summary = new Label();
    private final Label status = new Label();
    private final Label referenceStatus = new Label();
    private final Label referenceGuidance = new Label();
    private final Button restoreDefaults = new Button("Restore State Reference Defaults");
    private final Supplier<Availability> referenceLoader;
    private final Predicate<String> confirmRestore;
    private Availability references;
    private StateTaxJurisdiction draftReference;
    private boolean initialReferencePending;
    private RetirementPlan plan;
    private BasicStateTaxEstimatorAssumptions saved;
    private boolean loading;
    private boolean edited;
    private boolean pendingInput;
    private Runnable draftChanged = () -> { };

    void onDraftChanged(Runnable listener) {
        draftChanged = Objects.requireNonNull(listener);
    }

    boolean hasPendingInput() {
        return pendingInput;
    }
    private BiConsumer<RetirementPlan, BasicStateTaxEstimatorAssumptions> onApply =
            RetirementPlan::setBasicStateTaxEstimatorAssumptions;

    BasicStateTaxEstimatorPane() {
        this(BasicStateTaxReferenceReader::loadBundled, null);
    }

    BasicStateTaxEstimatorPane(Supplier<Availability> referenceLoader, Predicate<String> confirmRestore) {
        super("Basic State Income Tax Estimator", null);
        this.referenceLoader = Objects.requireNonNull(referenceLoader);
        this.confirmRestore = confirmRestore == null ? this::confirmReferenceRestore : confirmRestore;
        setId("basic-state-estimator");
        setExpanded(false);
        setVisible(false);
        managedProperty().bind(visibleProperty());
        status.setId("basic-state-status");
        residence.setId("basic-state-residence");
        summary.setId("basic-state-summary");
        referenceStatus.setId("basic-state-reference-status");
        referenceGuidance.setId("basic-state-reference-guidance");
        referenceStatus.setWrapText(true);
        referenceGuidance.setWrapText(true);
        indexed.setId("basic-state-indexing");
        var notice = new Label("Review the values for this residence, then choose Review and Apply or Save Draft. "
                + "Apply Configuration commits all settings together. Recalculate separately in Results.");
        notice.setWrapText(true);
        status.setWrapText(true);
        summary.setWrapText(true);
        configureHelp(false);
        var details = new TitledPane("Expanded estimation assumptions", new VBox(8,
                row("Pension/annuity inclusion (%)", pension, true),
                row("Traditional retirement distribution inclusion (%)", pretax, true),
                row("Roth conversion inclusion (%)", conversion, true),
                row("Starting annual deduction ($, optional)", deduction, false), indexed));
        details.setId("basic-state-details");
        details.setExpanded(false);
        InputHelp.install(rate, "Enter a planning percentage from 0 through 20. A catalog rate, where available, is a starting suggestion for review.");
        InputHelp.install(pension, "Enter the percentage of federally taxable pension and annuity income included in the estimate.");
        InputHelp.install(pretax, "Enter the percentage of taxable traditional retirement distributions, including required minimum distributions.");
        InputHelp.install(deduction, "Enter an optional nonnegative annual dollar deduction for the estimate.");
        InputHelp.install(indexed, "Use your plan’s general inflation assumption to adjust the deduction in future years.");
        var apply = new Button("Review and Apply");
        apply.setId("basic-state-accept");
        apply.setOnAction(event -> save(Review.ACCEPTED));
        var draft = new Button("Save Draft");
        draft.setId("basic-state-save-draft");
        draft.setOnAction(event -> save(Review.DRAFT));
        var revert = new Button("Revert");
        revert.setId("basic-state-revert");
        revert.setOnAction(event -> reset());
        restoreDefaults.setId("basic-state-restore-reference");
        restoreDefaults.setDisable(true);
        restoreDefaults.setOnAction(event -> restoreReference());
        InputHelp.install(restoreDefaults, "Preview the designated state's reference values. Applying the preview replaces only the editable draft.");
        var buttons = new FlowPane(8, 8, apply, draft, revert);
        householdPolicy.setWrapText(true);
        householdPolicy.managedProperty().bind(householdPolicy.visibleProperty());
        setContent(new VBox(8, notice, householdPolicy, residence, referenceStatus, referenceGuidance, restoreDefaults,
                row("Planning state tax rate (%)", rate, true),
                row("Social Security inclusion (%)", socialSecurity, true), summary, details, status, buttons));
        expandedProperty().addListener((observable, previous, next) -> {
            if (next) showReference();
        });
        for (var field : new TextField[]{rate, socialSecurity, pension, pretax, conversion, deduction}) {
            field.textProperty().addListener((observable, previous, next) -> edited());
        }
        indexed.selectedProperty().addListener((observable, previous, next) -> edited());
    }

    void setOnApply(BiConsumer<RetirementPlan, BasicStateTaxEstimatorAssumptions> callback) {
        onApply = Objects.requireNonNull(callback);
    }

    private void configureHelp(boolean independent) {
        String instruction = independent ? "Enter " : "For independent ESTIMATOR, enter ";
        String conversionHelp = instruction + "0 to 100% of the taxable amount actually converted to a Roth IRA. "
                + "Tax-funding withdrawals follow their own treatment.";
        String benefitHelp = instruction + "0 to 100% of federally taxable Social Security. "
                + "A zero inclusion still allows federal tax on benefits.";
        if (!independent) {
            conversionHelp += " Legacy Basic does not support active conversions.";
            benefitHelp += " Legacy Basic does not support positive benefits.";
        }
        InputHelp.install(conversion, conversionHelp);
        conversion.setAccessibleHelp(conversionHelp);
        InputHelp.install(socialSecurity, benefitHelp);
        socialSecurity.setAccessibleHelp(benefitHelp);
    }

    void load(RetirementPlan next) {
        configureHelp(TaxPolicyResolution.independentEstimator(next));
        var settings = next.getBasicStateTaxEstimatorAssumptions();
        if (plan != next) initialReferencePending = settings == null;
        boolean reload = plan != next || !Objects.equals(saved, settings);
        plan = next;
        householdPolicy.setVisible(TaxPolicyResolution.independentEstimator(next)
                && next.getHousehold().hasSpouse());
        setText(TaxPolicyResolution.independentEstimator(next) ? "State Tax Estimator" : "Basic State Income Tax Estimator");
        saved = settings;
        setVisible(TaxPolicyResolution.independentEstimator(plan)
                || FinancialCalculationPolicy.resolved(plan) == FinancialCalculationMode.BASIC);
        if (reload) reset();
        else refreshStatus();
        if (isExpanded()) showReference();
    }

    void reset() {
        loading = true;
        rate.setText(saved == null ? "" : saved.planningRate().toString());
        socialSecurity.setText(saved == null ? "" : saved.socialSecurityInclusion().toString());
        pension.setText(saved == null ? "" : saved.pensionAnnuityInclusion().toString());
        pretax.setText(saved == null ? "" : saved.pretaxDistributionInclusion().toString());
        conversion.setText(saved == null ? "" : saved.rothConversionInclusion().toString());
        deduction.setText(saved == null || saved.startingDeduction() == null ? "" : saved.startingDeduction().toString());
        indexed.setSelected(saved == null || saved.indexDeduction());
        loading = false;
        edited = false;
        pendingInput = false;
        draftReference = null;
        refreshStatus();
        draftChanged.run();
    }

    private void edited() {
        if (loading) return;
        edited = true;
        pendingInput = true;
        refreshStatus();
        draftChanged.run();
    }

    private void refreshStatus() {
        if (plan == null) return;
        var current = plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction();
        residence.setText("Designated State    " + current.displayName());
        summary.setText("Retirement income inclusion: pension " + displayed(pension)
                + ", traditional distributions " + displayed(pretax) + ", Roth conversions " + displayed(conversion));
        var readiness = BasicStateTaxEstimatorAssumptions.readiness(saved, current);
        if (readiness == BasicStateTaxEstimatorAssumptions.Readiness.RESIDENCE_MISMATCH) {
            status.setText("Residence mismatch. Settings are bound to " + saved.jurisdiction().displayName()
                    + ". Review and apply to bind them to the designated state.");
        } else if (edited) {
            status.setText(draftReference != null && draftReference != current
                    ? "Needs review. The editable draft began with " + draftReference.displayName()
                            + " references. Review it for the designated state."
                    : "Needs review. Edits have not replaced saved settings.");
        } else {
            status.setText(switch (readiness) {
                case UNCONFIGURED -> "Unconfigured";
                case NEEDS_REVIEW -> "Draft saved. Review and apply to accept.";
                case ACCEPTED -> "Accepted for this residence";
                case RESIDENCE_MISMATCH -> throw new IllegalStateException("Residence mismatch must be disclosed.");
            });
        }
    }

    private void showReference() {
        if (plan == null || !isVisible()) return;
        if (references == null) references = referenceLoader.get();
        var catalog = references.catalog().orElse(null);
        var entry = referenceEntry(catalog);
        restoreDefaults.setDisable(entry == null);
        if (entry == null) {
            referenceStatus.setText(catalog == null ? references.diagnostic() : "No reference is available for this residence.");
            referenceGuidance.setText("");
        } else {
            referenceStatus.setText("Reference tax year " + catalog.referenceTaxYear() + " · Catalog " + catalog.catalogVersion());
            var values = entry.suggestions();
            var guidance = new StringBuilder()
                    .append("Planning rate suggestion: ").append(referenceValue(values.get(Field.RATE), "%"))
                    .append(" · ").append(entry.rate().type().name().toLowerCase(java.util.Locale.ROOT).replace('_', ' ')).append('\n')
                    .append("Social Security: ").append(treatment(entry.socialSecurity().treatment()))
                    .append(" · ").append(referenceValue(values.get(Field.SOCIAL_SECURITY), "%")).append('\n')
                    .append("Retirement: pension ").append(treatment(entry.pensionAnnuity().treatment()))
                    .append(", traditional distributions ").append(treatment(entry.pretaxDistributions().treatment()))
                    .append(", Roth conversions ").append(treatment(entry.rothConversions().treatment())).append('.');
            guidance.append("\nDeduction: ").append(entry.deduction().guidance());
            if (!entry.requiredReviewFields().isEmpty()) {
                guidance.append("\nReview required: ").append(String.join(", ",
                        entry.requiredReviewFields().stream().map(Field::label).toList())).append('.');
            }
            if (!entry.limitations().isEmpty()) guidance.append('\n').append(String.join(" ", entry.limitations()));
            referenceGuidance.setText(TaxPolicyResolution.independentEstimator(plan)
                    ? guidance.toString().replace("Basic planning base", "estimated state taxable income")
                    : guidance.toString());
        }
        if (initialReferencePending) {
            initialReferencePending = false;
            if (saved == null && !edited && entry != null && !entry.suggestions().isEmpty()) applyReference(entry);
        }
    }

    private Entry referenceEntry(BasicStateTaxReferenceCatalog catalog) {
        return catalog == null ? null : catalog.lookup(plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction())
                .orElse(null);
    }

    private void restoreReference() {
        if (plan == null || !isVisible()) return;
        showReference();
        var catalog = references.catalog().orElse(null);
        var entry = referenceEntry(catalog);
        if (entry == null) return;
        var owner = plan;
        var values = entry.suggestions();
        var preview = new StringBuilder(entry.displayName()).append(" · Reference tax year ")
                .append(catalog.referenceTaxYear()).append("\n\nCurrent → reference draft\n");
        for (var field : Field.values()) {
            String current = editor(field).getText();
            var suggestion = values.get(field);
            preview.append(field.label()).append(": ").append(current.isBlank() ? "blank" : current)
                    .append(" → ").append(suggestion == null ? field == Field.DEDUCTION ? "blank (optional)" : "unresolved"
                            : suggestion.toString()).append('\n');
        }
        preview.append("\nSaved settings stay in place until you save or apply this draft.");
        if (confirmRestore.test(preview.toString()) && plan == owner && isVisible() && entry == referenceEntry(catalog)) {
            applyReference(entry);
            pendingInput = true;
            draftChanged.run();
        }
    }

    private boolean confirmReferenceRestore(String preview) {
        var confirm = new Alert(Alert.AlertType.CONFIRMATION, preview, ButtonType.OK, ButtonType.CANCEL);
        confirm.setTitle("Restore State Reference Defaults");
        confirm.setHeaderText("Replace editable values with this reference draft?");
        if (getScene() != null && getScene().getWindow() != null) confirm.initOwner(getScene().getWindow());
        if (getScene() != null) confirm.getDialogPane().getStylesheets().setAll(getScene().getStylesheets());
        return confirm.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    private void applyReference(Entry entry) {
        loading = true;
        var values = entry.suggestions();
        for (var field : Field.values()) {
            var value = values.get(field);
            editor(field).setText(value == null ? "" : value.toString());
        }
        loading = false;
        draftReference = entry.code();
        edited = true;
        refreshStatus();
    }

    private TextField editor(Field field) {
        return switch (field) {
            case RATE -> rate;
            case SOCIAL_SECURITY -> socialSecurity;
            case PENSION_ANNUITY -> pension;
            case PRETAX_DISTRIBUTIONS -> pretax;
            case ROTH_CONVERSIONS -> conversion;
            case DEDUCTION -> deduction;
        };
    }

    private static String treatment(BasicStateTaxReferenceCatalog.Treatment treatment) {
        return treatment.name().toLowerCase(java.util.Locale.ROOT).replace('_', ' ');
    }

    private static String referenceValue(BigDecimal value, String unit) {
        return value == null ? "user entry required" : value + unit;
    }

    private void save(Review review) {
        if (plan == null || !isVisible()) return;
        try {
            String deductionText = deduction.getText().strip();
            var proposal = new BasicStateTaxEstimatorAssumptions(BasicStateTaxEstimatorAssumptions.VERSION,
                    plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction(),
                    decimal(rate, "Planning state tax rate"), decimal(socialSecurity, "Social Security inclusion"),
                    decimal(pension, "Pension/annuity inclusion"), decimal(pretax, "Traditional retirement distribution inclusion"),
                    decimal(conversion, "Roth conversion inclusion"),
                    deductionText.isEmpty() ? null : decimal(deduction, "Starting annual deduction"),
                    indexed.isSelected(), review);
            onApply.accept(plan, proposal);
            saved = plan.getBasicStateTaxEstimatorAssumptions();
            reset();
        } catch (IllegalArgumentException | IllegalStateException invalid) {
            status.setText("Cannot save settings. " + invalid.getMessage());
        }
    }

    private static BigDecimal decimal(TextField field, String label) {
        try {
            return new BigDecimal(field.getText().strip());
        } catch (NumberFormatException invalid) {
            throw new IllegalArgumentException(label + " requires a valid decimal number.");
        }
    }

    private static TextField field(String id) {
        var field = new TextField();
        field.setId(id);
        field.setPrefColumnCount(12);
        return field;
    }

    private static VBox row(String name, TextField field, boolean required) {
        var label = new Label(name);
        label.setLabelFor(field);
        if (required) RequiredFieldSupport.attach(label, field);
        return new VBox(3, label, field);
    }

    private static String displayed(TextField field) {
        return field.getText().isBlank() ? "unset" : field.getText().strip() + "%";
    }
}
