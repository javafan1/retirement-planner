package com.daviddunn.retirementplanner.ui.settings;

import com.daviddunn.retirementplanner.application.settings.*;
import javafx.application.Platform;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.*;
import javafx.event.ActionEvent;

/** Detached editing session; save acknowledgement is durable, Cancel rolls back preview only. */
public final class ApplicationSettingsDialog extends Dialog<Void> {
    private final ComboBox<ApplicationTheme> theme = new ComboBox<>();
    private final TextField directory = new TextField();
    private final TextField exportDirectory = new TextField();
    private final Label notice = new Label();
    private final ComboBox<com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode> calculationMode = new ComboBox<>();
    private boolean saving;
    private boolean committed;
    private boolean resetIntroductions;

    public ApplicationSettingsDialog(Window owner, ApplicationSettingsService service, ApplicationThemeManager themes) {
        initOwner(owner); initModality(Modality.WINDOW_MODAL);
        setTitle("Application Settings"); setHeaderText("Application preferences"); setResizable(true);
        var initial = service.snapshot();
        calculationMode.getItems().setAll(com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.values());
        calculationMode.setValue(initial.getDefaultFinancialCalculationMode());
        calculationMode.setId("default-financial-calculation-mode");
        calculationMode.setAccessibleText("Default Financial Calculation Mode for new plans");
        com.daviddunn.retirementplanner.ui.controls.InputHelp.install(calculationMode,
                "Default for new plans only. Basic does not model NIIT. Advanced retains bounded NIIT source checks. Both choices and all application features are freely available; saved existing plans keep their own mode.");
        var stateTaxes = new CheckBox("Enable state and local income taxes");
        stateTaxes.setId("enable-state-local-income-taxes");
        stateTaxes.setSelected(initial.isStateLocalIncomeTaxesEnabled());
        com.daviddunn.retirementplanner.ui.controls.InputHelp.install(stateTaxes,
                "Applies to new projections. Federal taxes and Medicare still apply. Saved results keep their original tax policy.");
        var calculationHelp = new Label("Default for newly created plans only. Existing plans keep their saved mode.\nBasic: Standard retirement projections with all currently supported financial analysis features. Net Investment Income Tax (NIIT) is not calculated.\nAdvanced: Includes supported NIIT calculations. Certain plans may require additional investment-income details before NIIT-inclusive projections can run.");
        calculationHelp.setWrapText(true);
        theme.getItems().setAll(ApplicationTheme.values()); theme.setValue(initial.getTheme());
        theme.setConverter(new javafx.util.StringConverter<>() {
            @Override public String toString(ApplicationTheme value) { return value == ApplicationTheme.DARK ? "Dark" : "Light"; }
            @Override public ApplicationTheme fromString(String value) { return ApplicationTheme.valueOf(value.toUpperCase(java.util.Locale.ROOT)); }
        });
        theme.setAccessibleText("Application theme");
        theme.valueProperty().addListener((o, old, next) -> { if (next != null) themes.apply(next); });
        directory.setText(initial.getDefaultPlanDirectory() == null ? "" : initial.getDefaultPlanDirectory());
        directory.setAccessibleText("Default retirement-plan directory");
        directory.setId("default-plan-directory");
        exportDirectory.setText(initial.getDefaultExportDirectory() == null ? "" : initial.getDefaultExportDirectory());
        exportDirectory.setAccessibleText("Default export directory");
        exportDirectory.setId("default-export-directory");
        directory.textProperty().addListener((observable, oldValue, newValue) -> {
            if (java.util.Objects.equals(oldValue, newValue)) return;
            try {
                var planPath = newValue == null || newValue.isBlank()
                        ? java.nio.file.Path.of(System.getProperty("user.home"))
                        : java.nio.file.Path.of(newValue.trim());
                exportDirectory.setText(planPath.toAbsolutePath().normalize().resolve("export").toString());
            } catch (RuntimeException invalidPath) {
                notice.setText("Choose a valid retirement-plan directory before deriving the export directory.");
            }
        });
        var browse = new Button("Browse…"); var clear = new Button("Use System Default");
        clear.setOnAction(e -> directory.clear());
        browse.setOnAction(e -> {
            browse.setDisable(true);
            var draft = service.snapshot();
            try { draft.setDefaultPlanDirectory(directory.getText().trim()); }
            catch (IllegalArgumentException invalid) { browse.setDisable(false); notice.setText("Directory preference is too long."); return; }
            service.background(() -> PlanDirectoryResolver.resolve(draft, null, System.getProperty("user.home")))
                    .whenComplete((resolved, failure) -> Platform.runLater(() -> {
                        browse.setDisable(false); if (!isShowing()) return;
                        if (failure != null) { notice.setText("Directory validation failed. Try another location."); return; }
                        var chooser = new DirectoryChooser(); chooser.setTitle("Default Retirement-Plan Directory");
                        if (resolved.directory() != null) chooser.setInitialDirectory(resolved.directory().toFile());
                        try { var selected = chooser.showDialog(getOwner()); if (selected != null) directory.setText(selected.getAbsolutePath()); }
                        catch (RuntimeException unavailable) { notice.setText("Directory is no longer available. Try another location."); }
                    }));
        });
        var browseExport = new Button("Browse…");
        browseExport.setId("browse-default-export-directory");
        browseExport.setOnAction(event -> {
            var chooser = new DirectoryChooser();
            chooser.setTitle("Default Export Directory");
            try {
                var current = java.nio.file.Path.of(exportDirectory.getText().trim());
                if (java.nio.file.Files.isDirectory(current) && java.nio.file.Files.isReadable(current)) {
                    chooser.setInitialDirectory(current.toFile());
                }
            } catch (RuntimeException ignored) { }
            try {
                var selected = chooser.showDialog(getOwner());
                if (selected != null) exportDirectory.setText(selected.getAbsolutePath());
            } catch (RuntimeException unavailable) {
                notice.setText("Export directory is unavailable. Choose another location.");
            }
        });
        var themeLabel = new Label("Theme"); themeLabel.setLabelFor(theme);
        var folderLabel = new Label("Default retirement-plan directory"); folderLabel.setLabelFor(directory);
        var exportFolderLabel = new Label("Default Export Directory"); exportFolderLabel.setLabelFor(exportDirectory);
        var exportHelp = new Label("Used as the starting folder for Save PDF. Changing the retirement-plan directory resets this to its export subfolder; you can then choose a different folder.");
        exportHelp.setWrapText(true);
        exportHelp.setTooltip(new javafx.scene.control.Tooltip(exportHelp.getText()));
        var help = new Label("Used for plan Open and Save As. Existing plan Save and PDF/CSV exports keep their locations."); help.setWrapText(true);
        notice.setWrapText(true); notice.getStyleClass().add("settings-notice");
        var introductions = new Label("Analyzer Introductions");
        var introductionHelp = new Label("Restore the introductory explanations shown before opening Social Security and Monte Carlo analyzers.");
        introductionHelp.setWrapText(true);
        var reset = new Button("Show All Analyzer Introductions Again");
        reset.setId("reset-analyzer-introductions");
        reset.setAccessibleHelp("Reset all six introductions when these application settings are saved. Cancel discards this reset.");
        reset.setOnAction(event -> {
            resetIntroductions = true;
            notice.setText("Introductions will be shown again after Save.");
        });
        var body = new VBox(10, themeLabel, theme, new Label("Financial Calculation Mode"), calculationMode, calculationHelp, stateTaxes,
                folderLabel, directory, new HBox(8, browse, clear), help,
                exportFolderLabel, new HBox(8, exportDirectory, browseExport), exportHelp,
                new Separator(), introductions, introductionHelp, reset, notice);
        HBox.setHgrow(exportDirectory, Priority.ALWAYS);
        body.setPadding(new javafx.geometry.Insets(14)); body.setMinWidth(0);
        var scroll = new ScrollPane(body); scroll.setFitToWidth(true);
        getDialogPane().setContent(scroll); getDialogPane().setPrefSize(600, 520);
        var save = new ButtonType("Save", ButtonBar.ButtonData.OK_DONE);
        getDialogPane().getButtonTypes().setAll(save, ButtonType.CANCEL);
        getDialogPane().lookupButton(save).addEventFilter(ActionEvent.ACTION, e -> {
            e.consume(); if (saving) return;
            if (calculationMode.getValue() == null) { notice.setText("Select Basic or Advanced before saving."); return; }
            saving = true; body.setDisable(true); getDialogPane().lookupButton(save).setDisable(true);
            getDialogPane().lookupButton(ButtonType.CANCEL).setDisable(true); notice.setText("Saving application preferences…");
            service.savePreferences(theme.getValue(), directory.getText().trim(), exportDirectory.getText().trim(), resetIntroductions, calculationMode.getValue(), stateTaxes.isSelected()).whenComplete((ignored, failure) -> Platform.runLater(() -> {
                saving = false; body.setDisable(false); getDialogPane().lookupButton(save).setDisable(false);
                getDialogPane().lookupButton(ButtonType.CANCEL).setDisable(false);
                if (failure != null) { notice.setText("Preferences were not saved. Check the directory, permissions or settings recovery notice, then retry or Cancel."); return; }
                committed = true; themes.apply(service.snapshot().getTheme()); close();
            }));
        });
        setOnCloseRequest(e -> { if (saving) e.consume(); });
        setOnHidden(e -> { if (!committed) themes.apply(service.snapshot().getTheme()); });
        ApplicationThemeManager.prepare(getDialogPane().getScene());
    }
}
