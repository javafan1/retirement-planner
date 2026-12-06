package com.daviddunn.retirementplanner.ui.views;

import com.daviddunn.retirementplanner.domain.financial.Account;
import com.daviddunn.retirementplanner.domain.financial.AccountPortfolio;
import com.daviddunn.retirementplanner.domain.financial.RothEmployerAccount;
import com.daviddunn.retirementplanner.domain.financial.SpousalRothRolloverLinkage;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.projection.SpousalInheritanceAdmission;
import com.daviddunn.retirementplanner.ui.dialogs.AccountDialog;

import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.beans.property.ReadOnlyStringWrapper;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.Optional;

public class AccountsView extends BorderPane {

    private final TableView<Account> table;

    private final Button addButton;
    private final Button editButton;
    private final Button removeButton;

    private RetirementPlan currentPlan;

    /*
     * MainWindow registers a callback here so
     * projections can be refreshed whenever
     * an account changes.
     */
    private Runnable onPlanChanged;

    public AccountsView() {

        table = new TableView<>();
//        table.setOnMouseClicked(event -> {
//
//            if (event.getClickCount() == 2 &&
//                    table.getSelectionModel().getSelectedItem() != null) {
//
//                onEdit();
//            }
//        });
        table.setRowFactory(tv -> {

            TableRow<Account> row = new TableRow<>();

            row.setOnMouseClicked(event -> {

                if (event.getClickCount() == 2 &&
                        !row.isEmpty()) {

                    table.getSelectionModel()
                            .select(row.getItem());

                    onEdit();
                }
            });

            return row;
        });

        createColumns();

        addButton = new Button("Add");
        editButton = new Button("Edit");
        removeButton = new Button("Remove");
        Button confirmRothRollover = new Button("Confirm Roth 401(k) rollover");
        var selection = table.getSelectionModel().selectedItemProperty();
        confirmRothRollover.visibleProperty().bind(selection.map(account -> account instanceof RothEmployerAccount)
                .orElse(false));
        confirmRothRollover.managedProperty().bind(confirmRothRollover.visibleProperty());
        confirmRothRollover.setOnAction(event -> onConfirmRothRollover());

        editButton.disableProperty().bind(
                table.getSelectionModel()
                        .selectedItemProperty()
                        .isNull());

        removeButton.disableProperty().bind(
                table.getSelectionModel()
                        .selectedItemProperty()
                        .isNull());

        addButton.setOnAction(
                e -> onAdd());

        editButton.setOnAction(
                e -> onEdit());

        removeButton.setOnAction(
                e -> onRemove());

        HBox buttonBar =
                new HBox(10);

        buttonBar.setPadding(
                new Insets(10));

        buttonBar.getChildren().addAll(
                addButton,
                editButton,
                removeButton,
                confirmRothRollover);

        setCenter(table);
        setBottom(buttonBar);
    }

    private void createColumns() {

        TableColumn<Account, String> nameColumn =
                new TableColumn<>("Name");

        nameColumn.setCellValueFactory(cellData ->
                new ReadOnlyStringWrapper(
                        cellData.getValue()
                                .getName()));

        TableColumn<Account, String> typeColumn =
                new TableColumn<>("Type");

        typeColumn.setCellValueFactory(cellData ->
                new ReadOnlyStringWrapper(
                        cellData.getValue()
                                .getType()
                                .toString()));

        TableColumn<Account, BigDecimal> balanceColumn =
                new TableColumn<>("Balance");

        balanceColumn.setCellValueFactory(cellData ->
                new ReadOnlyObjectWrapper<>(
                        cellData.getValue()
                                .getCurrentBalance()));

        balanceColumn.setCellFactory(column ->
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
                                    NumberFormat
                                            .getCurrencyInstance()
                                            .format(value));
                        }
                    }
                });

        table.getColumns().addAll(
                nameColumn,
                typeColumn,
                balanceColumn);

        table.setColumnResizePolicy(
                TableView.CONSTRAINED_RESIZE_POLICY_ALL_COLUMNS);
    }

    public void load(
            RetirementPlan plan) {

        currentPlan = plan;

        refreshTable();
    }

    public void save(
            RetirementPlan plan) {

        /*
         * Nothing to do.
         *
         * Add/Edit/Remove modify the
         * domain model directly.
         */
    }

    private void refreshTable() {

        if (currentPlan == null) {

            table.getItems().clear();
            return;
        }

        table.getItems().setAll(
                getPortfolio()
                        .getAccounts());
    }

    private AccountPortfolio getPortfolio() {

        return currentPlan
                .getAccountPortfolio();
    }

    private Account getSelectedAccount() {

        return table
                .getSelectionModel()
                .getSelectedItem();
    }

    private void onAdd() {

        AccountDialog dialog =
                new AccountDialog(null, currentPlan.getHousehold());

        Optional<Account> result =
                dialog.showAndWait();

        result.ifPresent(account -> {

            getPortfolio()
                    .addAccount(account);

            refreshTable();

            notifyPlanChanged();
        });
    }

    private void onEdit() {

        Account selected =
                getSelectedAccount();

        if (selected == null) {
            return;
        }

        AccountDialog dialog =
                new AccountDialog(selected, currentPlan.getHousehold());

        Optional<Account> result =
                dialog.showAndWait();

        result.ifPresent(account -> {

            getPortfolio()
                    .replaceAccount(
                            selected,
                            account);

            refreshTable();

            notifyPlanChanged();
        });
    }

    private void onConfirmRothRollover() {
        if (!(getSelectedAccount() instanceof RothEmployerAccount source) || currentPlan == null) {
            return;
        }
        var admission = SpousalInheritanceAdmission.inspect(currentPlan);
        AccountOwnership deceased = switch (admission.deathScenario()) {
            case PRIMARY_DIES -> AccountOwnership.PRIMARY;
            case SPOUSE_DIES -> AccountOwnership.SPOUSE;
            default -> null;
        };
        if (!admission.spousePresent() || deceased != source.getOwnership() || admission.effectiveDeathYear() == null) {
            showRothRolloverError("Set a modeled death for the original owner of this " + source.getType() + " first.");
            return;
        }
        var survivor = deceased == AccountOwnership.PRIMARY ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        if (admission.effectiveDeathYear() >= admission.finalProjectionYear()) {
            showRothRolloverError("The projection must include the January following the modeled death.");
            return;
        }
        var death = LocalDate.of(admission.effectiveDeathYear(), 1, 1);
        var portfolio = getPortfolio();
        try {
            var destination = SpousalRothRolloverLinkage.firstDestination(portfolio, survivor);
            var confirm = new ButtonType("Confirm direct rollover", ButtonBar.ButtonData.OK_DONE);
            var dialog = new Alert(Alert.AlertType.CONFIRMATION, """
                    Source: %s (%s)
                    Receiving Roth IRA: %s (%s, modeled survivor)
                    Modeled transfer date: %s

                    By confirming, you attest that the surviving spouse is the qualifying beneficiary,
                    the plan permits a direct rollover on the modeled date, and the entire remaining
                    balance is available and eligible. Required beneficiary distributions cannot be
                    rolled over. Confirm only if no unresolved mandatory amount affects the balance.

                    This is a planning attestation. Aledrix cannot verify plan-administrator rules.
                    """.formatted(source.getName(), deceased, destination.getName(), survivor,
                    death.plusYears(1)), confirm, ButtonType.CANCEL);
            dialog.setTitle("Confirm " + source.getType() + " direct rollover");
            dialog.setHeaderText("Confirm the source and receiving Roth IRA");
            if (getScene() != null) {
                dialog.initOwner(getScene().getWindow());
            }
            if (dialog.showAndWait().filter(confirm::equals).isPresent()) {
                SpousalRothRolloverLinkage.confirm(portfolio, source, death, survivor, destination);
                notifyPlanChanged();
            }
        } catch (IllegalArgumentException refusal) {
            showRothRolloverError(refusal.getMessage());
        }
    }

    private void showRothRolloverError(String message) {
        var alert = new Alert(Alert.AlertType.WARNING, message, ButtonType.OK);
        alert.setTitle("Roth 401(k) direct rollover");
        alert.setHeaderText("Rollover confirmation unavailable");
        if (getScene() != null) {
            alert.initOwner(getScene().getWindow());
        }
        alert.showAndWait();
    }

    private void onRemove() {

        Account selected =
                getSelectedAccount();

        if (selected == null) {
            return;
        }

        getPortfolio()
                .removeAccount(selected);

        refreshTable();

        notifyPlanChanged();
    }

    public TableView<Account> getTable() {
        return table;
    }

    /*
     * Called by MainWindow to register
     * what should happen when the plan changes.
     */
    public void setOnPlanChanged(
            Runnable onPlanChanged) {

        this.onPlanChanged =
                onPlanChanged;
    }

    /*
     * Notify MainWindow that an account
     * change may affect the projection.
     */
    private void notifyPlanChanged() {

        if (onPlanChanged != null) {
            onPlanChanged.run();
        }
    }
}