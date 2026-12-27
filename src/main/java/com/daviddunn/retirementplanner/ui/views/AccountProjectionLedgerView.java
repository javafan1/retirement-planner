package com.daviddunn.retirementplanner.ui.views;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.*;
import javafx.scene.layout.*;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

public final class AccountProjectionLedgerView extends VBox {
    private record Choice(String label, CompleteProjectionSnapshot snapshot, boolean current) {
        @Override public String toString() { return label; }
    }

    private final ApplicationController controller;
    private final ComboBox<Choice> projection = new ComboBox<>();
    private final ComboBox<Integer> year = new ComboBox<>();
    private final Button previous = new Button("<");
    private final Button next = new Button(">");
    private final Slider slider = new Slider();
    private final CheckBox history = new CheckBox("Selected account across all years");
    private final Label scope = new Label();
    private final Label policyDetails = new Label();
    private final TitledPane technical = new TitledPane("Technical information", policyDetails);
    private String policySummary = "";
    private final TableView<AccountProjectionLedger.Row> accounts = new TableView<>();
    private final TextArea detail = new TextArea();
    private final NumberFormat currency = NumberFormat.getCurrencyInstance();
    private AccountProjectionLedger ledger;
    private CompleteProjectionSnapshot displayed;
    private Integer occurrence;
    private int yearIndex;
    private boolean updating;

    public AccountProjectionLedgerView(ApplicationController controller) {
        this.controller = controller;
        setPadding(new Insets(12));
        setSpacing(8);
        projection.setId("ledger-projection");
        projection.setAccessibleText("Frozen projection");
        year.setId("ledger-year");
        year.setAccessibleText("Projection year");
        previous.setId("ledger-previous-year");
        previous.setAccessibleText("Previous projection year");
        next.setId("ledger-next-year");
        next.setAccessibleText("Next projection year");
        slider.setId("ledger-year-slider");
        slider.setAccessibleText("Projection year slider");
        slider.setMajorTickUnit(1);
        slider.setMinorTickCount(0);
        slider.setBlockIncrement(1);
        slider.setSnapToTicks(true);
        slider.setPrefWidth(180);
        history.setId("ledger-account-history");
        var controls = new HBox(8, new Label("Projection"), projection, new Label("Year"),
                previous, year, next, slider);
        controls.setAlignment(Pos.CENTER_LEFT);
        scope.setWrapText(true);
        scope.setId("ledger-scope");
        technical.setId("ledger-technical");
        technical.setExpanded(false);
        technical.setAnimated(false);
        policyDetails.setWrapText(true);
        var evidence = new Label("Balances reflect the saved projection. Some account transactions and investment growth "
                + "details are unavailable. Net change includes all changes in account value.");
        evidence.setWrapText(true);
        accounts.setId("ledger-accounts");
        accounts.setPlaceholder(new Label("No frozen account rows available"));
        accounts.setColumnResizePolicy(TableView.UNCONSTRAINED_RESIZE_POLICY);
        column("Year", 62, row -> Integer.toString(row.year()), false);
        column("Account", 190, row -> row.name() + " (#" + (row.occurrence() + 1) + ")", false);
        column("Account type", 120, AccountProjectionLedger.Row::type, false);
        column("Original owner", 100, row -> row.originalOwner().toString(), false);
        column("Effective owner / recipient", 165, AccountProjectionLedger.Row::effectiveOwner, false);
        column("Account status", 140, AccountProjectionLedger.Row::status, false);
        column("Opening balance", 118, row -> money(row.opening()), true);
        column("Recorded in", 112, row -> money(row.recordedIn()), true);
        column("Recorded out", 112, row -> money(row.recordedOut()), true);
        column("Growth / loss", 100, row -> "Unavailable", true);
        column("Net change", 118, row -> change(row.netChange()), true);
        column("Closing balance", 118, row -> money(row.closing()), true);
        detail.setId("ledger-account-detail");
        detail.setEditable(false);
        detail.setWrapText(true);
        detail.setPrefRowCount(6);
        VBox.setVgrow(accounts, Priority.ALWAYS);
        getChildren().addAll(controls, scope, technical, evidence, history, accounts, new Label("Account activity"), detail);

        projection.valueProperty().addListener((observable, before, after) -> {
            if (!updating) display(after == null ? null : after.snapshot());
        });
        year.valueProperty().addListener((observable, before, after) -> {
            if (!updating && ledger != null && after != null) selectYear(ledger.years().indexOf(after));
        });
        slider.valueProperty().addListener((observable, before, after) -> {
            if (!updating) selectYear((int) Math.round(after.doubleValue()));
        });
        previous.setOnAction(event -> selectYear(yearIndex - 1));
        next.setOnAction(event -> selectYear(yearIndex + 1));
        history.selectedProperty().addListener((observable, before, after) -> {
            if (!updating) refreshRows();
        });
        accounts.getSelectionModel().selectedItemProperty().addListener((observable, before, after) -> {
            if (!updating && after != null) {
                occurrence = after.occurrence();
                if (history.isSelected()) selectYear(ledger.years().indexOf(after.year()));
                else updateDetail(after);
            }
        });
        display(null);
    }

    public void refreshProjections() {
        var previousChoice = projection.getValue();
        UUID selected = previousChoice == null ? null : previousChoice.snapshot().id();
        var plan = controller.getCurrentPlan();
        List<Choice> choices = new ArrayList<>();
        if (plan != null) {
            var current = controller.getAcceptedProjectionSnapshot();
            if (current != null) {
                String label = current.matches(plan)
                        ? "Current (accepted)" : "Current (retained — inputs changed)";
                if (current.matches(plan) && !controller.currentProjectionTaxPolicyMatches()) {
                    label = "Current (retained, tax preference changed)";
                }
                choices.add(new Choice(label, current, true));
            }
            if (plan.getBaseline() != null && plan.getBaseline().getProjectionSnapshotId() != null) {
                var baseline = plan.getProjectionComponents().get(plan.getBaseline().getProjectionSnapshotId());
                if (baseline != null) choices.add(new Choice("Baseline", baseline, false));
            }
            plan.getProjectionComponents().values().stream()
                    .filter(snapshot -> choices.stream().noneMatch(choice -> choice.snapshot().id().equals(snapshot.id())))
                    .sorted(Comparator.comparing(CompleteProjectionSnapshot::acceptedAt).reversed()
                            .thenComparing(CompleteProjectionSnapshot::id))
                    .forEach(snapshot -> choices.add(new Choice("History " + snapshot.acceptedAt()
                            + " (" + snapshot.id().toString().substring(0, 8) + ")", snapshot, false)));
        }
        var chosen = choices.stream().filter(choice -> previousChoice != null && (previousChoice.current()
                ? choice.current() : choice.snapshot().id().equals(selected))).findFirst()
                .orElse(choices.isEmpty() ? null : choices.getFirst());
        updating = true;
        projection.getItems().setAll(choices);
        projection.setValue(chosen);
        updating = false;
        display(chosen == null ? null : chosen.snapshot());
    }

    private void display(CompleteProjectionSnapshot snapshot) {
        boolean changed = snapshot == null || displayed == null || !snapshot.id().equals(displayed.id());
        if (changed) {
            ledger = snapshot == null ? null : new AccountProjectionLedger(snapshot);
            occurrence = null;
            yearIndex = 0;
        }
        displayed = snapshot;
        if (changed) updatePolicies(snapshot);
        updating = true;
        if (changed) history.setSelected(false);
        year.getItems().setAll(ledger == null ? List.of() : ledger.years());
        slider.setMax(ledger == null ? 0 : ledger.years().size() - 1);
        updating = false;
        if (ledger == null) {
            scope.setText("No accepted projection is available to inspect.");
            accounts.getItems().clear();
            detail.clear();
            updateControls();
        } else {
            if (!ledger.rows(yearIndex).isEmpty() && occurrence == null) occurrence = 0;
            selectYear(yearIndex);
        }
    }

    private void selectYear(int index) {
        if (ledger == null || index < 0 || index >= ledger.years().size()) return;
        yearIndex = index;
        refreshRows();
    }

    private void refreshRows() {
        if (ledger == null) return;
        updating = true;
        List<AccountProjectionLedger.Row> shown = history.isSelected() && occurrence != null
                ? ledger.history(occurrence) : ledger.rows(yearIndex);
        accounts.getItems().setAll(shown);
        shown.stream().filter(row -> occurrence != null && row.occurrence() == occurrence
                        && row.year() == ledger.years().get(yearIndex))
                .findFirst().ifPresent(row -> accounts.getSelectionModel().select(row));
        updateControls();
        updateDetail(accounts.getSelectionModel().getSelectedItem());
        updating = false;
    }

    private void updateControls() {
        boolean unavailable = ledger == null;
        year.setDisable(unavailable);
        previous.setDisable(unavailable || yearIndex == 0);
        next.setDisable(unavailable || yearIndex == ledger.years().size() - 1);
        slider.setDisable(unavailable || slider.getMax() == 0);
        history.setDisable(occurrence == null);
        if (!unavailable) {
            year.setValue(ledger.years().get(yearIndex));
            slider.setValue(yearIndex);
            scope.setText("Projection year " + year.getValue() + " | Historical format: Schema "
                    + displayed.annual().schemaVersion() + policySummary);
        }
    }

    private void updatePolicies(CompleteProjectionSnapshot snapshot) {
        policySummary = "";
        technical.setVisible(snapshot != null);
        technical.setManaged(snapshot != null);
        if (snapshot == null) {
            policyDetails.setText("");
            return;
        }
        policySummary = " | " + snapshot.taxableSurvivorshipDisclosure();
        if (snapshot.appliesOwnerAccessibleSuccessors()) policySummary += " | Ordinary successor access: V1";
        var frozen = snapshot.restoreExecutionPlan();
        var assumptions = frozen.getPlanningAssumptions();
        var death = assumptions.getDeathScenarioAssumptions();
        var roth = snapshot.annual().rothSuccession();
        boolean designatedRoth = snapshot.version() == CompleteProjectionSnapshot.FROZEN_ADVANCED_ROTH_EMPLOYER_VERSION;
        var traditional = designatedRoth ? "" : roth == null
                ? java.util.regex.Pattern.compile("spousal-inheritance-applied=([^;]+)")
                        .matcher(snapshot.provenance()).results().findFirst().map(match -> match.group(1)).orElse("")
                : roth.traditionalPolicy();
        if (roth != null) {
            policySummary += " | Roth inheritance: Spousal Roth Succession";
        }
        if (!traditional.isEmpty() && !traditional.equals("NONE")
                || snapshot.federalSuccessionApplied() && roth == null) {
            var selection = assumptions.getEconomicAssumptions().getSpousalInheritance();
            if (selection != null) policySummary += " | Traditional inheritance: " + selection.treatment().label();
        }
        if (snapshot.federalOnly()) policySummary += " | State and local income taxes: Disabled";
        policyDetails.setText("Projection ID: " + snapshot.id()
                + (snapshot.federalOnly() ? "\nState and local income taxes: Disabled ($0)" : "")
                + "\nRetained schema " + snapshot.annual().schemaVersion()
                + (designatedRoth ? "\nFrozen policy: " + CompleteProjectionSnapshot.FROZEN_ADVANCED_ROTH_EMPLOYER_POLICY : "")
                + "\nFrozen calculation: " + assumptions.getStateTaxAssumptions().jurisdiction() + " / "
                + (snapshot.independentTaxPolicy() ? snapshot.independentTaxDisclosure()
                        : com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.resolved(frozen))
                + (snapshot.independentTaxPolicy() && (snapshot.federalOnly() || snapshot.independentEstimator())
                        ? "\n" + snapshot.rothConversionDisclosure() : "")
                + (snapshot.independentTaxPolicy() && (snapshot.federalOnly() || snapshot.federalSuccessionApplied())
                        ? "\n" + snapshot.inheritancePlanningDisclosure() : "")
                + "\nFrozen death scenario: " + death.getDeathScenario()
                + (death.getDeathYear() == null ? "" : " (" + death.getDeathYear() + ")")
                + (roth == null ? "" : "\nRoth policy: " + roth.policy())
                + (traditional.isEmpty() || traditional.equals("NONE") ? "" : "\nTraditional policy: " + traditional)
                + (snapshot.survivorFundingPolicy().isEmpty() ? "" : "\nFunding policy: " + snapshot.survivorFundingPolicy())
                + (snapshot.federalRetirementProfile().isEmpty() ? ""
                        : "\nIntegrated profile: " + snapshot.federalRetirementProfile()));
    }

    private void updateDetail(AccountProjectionLedger.Row row) {
        if (row == null) {
            detail.clear();
            return;
        }
        var text = new StringBuilder(row.name()).append(" | ").append(row.year()).append('\n')
                .append("Original owner: ").append(row.originalOwner()).append('\n')
                .append("Effective owner / recipient: ").append(row.effectiveOwner()).append('\n')
                .append("Account status: ").append(row.status()).append('\n')
                .append("Opening balance: ").append(money(row.opening())).append('\n')
                .append("Recorded incoming: ").append(money(row.recordedIn())).append('\n')
                .append("Recorded outgoing: ").append(money(row.recordedOut())).append('\n')
                .append("Net balance change: ").append(change(row.netChange())).append('\n')
                .append("Closing balance: ").append(money(row.closing())).append('\n');
        if (!row.authorityDetail().isEmpty()) text.append(row.authorityDetail()).append('\n');
        var annual = displayed.annual();
        for (var receipt : annual.years().get(ledger.years().indexOf(row.year())).sources()) {
            if (receipt.kind() == com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.ROTH_CONVERSION
                    && receipt.account() != null && receipt.destination() != null
                    && (receipt.account().account() == row.occurrence() || receipt.destination().account() == row.occurrence())) {
                text.append(com.daviddunn.retirementplanner.app.projection.RothConversionReporting.transfer(annual, receipt))
                        .append(" | ").append(money(receipt.gross())).append('\n');
            }
        }
        var roth = displayed.annual().rothSuccession();
        if (roth != null && row.status().equals("Transferred out")) {
            roth.transfers().stream().filter(event -> event.source().account() == row.occurrence())
                    .findFirst().ifPresent(event -> text.append("Transferred amount: ").append(money(event.amount())).append('\n'));
        }
        if (row.activity().isEmpty()) text.append("No attributed activity available.\n");
        for (var event : row.activity()) {
            text.append(event.description());
            if (event.in() != null) text.append(" | In ").append(money(event.in()));
            if (event.out() != null) text.append(" | Out ").append(money(event.out()));
            if (event.taxable() != null) text.append(" | Taxable ").append(money(event.taxable()));
            text.append('\n');
        }
        detail.setText(text.append("Investment growth: Unavailable\nFull reconciliation: Unavailable without a complete account journal.").toString());
        detail.positionCaret(0);
    }

    private void column(String title, double width, Function<AccountProjectionLedger.Row, String> value, boolean numeric) {
        var column = new TableColumn<AccountProjectionLedger.Row, String>(title);
        column.setPrefWidth(width);
        column.setSortable(false);
        column.setCellValueFactory(cell -> new ReadOnlyStringWrapper(value.apply(cell.getValue())));
        if (numeric) column.setStyle("-fx-alignment: CENTER-RIGHT;");
        accounts.getColumns().add(column);
    }

    private String change(BigDecimal value) {
        return value != null && value.signum() > 0 ? "+" + money(value) : money(value);
    }

    private String money(BigDecimal value) {
        return value == null ? "Unavailable" : currency.format(value);
    }
}
