package com.daviddunn.retirementplanner.ui;

import com.daviddunn.retirementplanner.domain.income.Pension;
import com.daviddunn.retirementplanner.domain.tax.state.AlabamaPensionPreflight;
import com.daviddunn.retirementplanner.ui.controls.AlabamaPensionNotice;

import com.daviddunn.retirementplanner.domain.income.SocialSecurityIncome;
import com.daviddunn.retirementplanner.domain.model.Person;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.projection.Projection;
import com.daviddunn.retirementplanner.domain.projection.SpousalInheritanceAdmission;
import com.daviddunn.retirementplanner.ui.summary.ProjectionYearDetailsRequest;
import com.daviddunn.retirementplanner.domain.projection.summary.ProjectionSummary;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.roth.RothConversionRequest;
import com.daviddunn.retirementplanner.domain.roth.RothConversionDestinationService;
import com.daviddunn.retirementplanner.ui.charts.PortfolioChartView;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import com.daviddunn.retirementplanner.persistence.PlanSaveDiagnostics;
import com.daviddunn.retirementplanner.persistence.ProjectionHistoryRecovery;
import com.daviddunn.retirementplanner.ui.views.RothConversionView;
import com.daviddunn.retirementplanner.ui.socialsecurity.SocialSecurityStrategyAnalyzerDialog;

import com.daviddunn.retirementplanner.ui.views.*;
import com.daviddunn.retirementplanner.ui.dialogs.*;

import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.Button;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.Menu;
import javafx.scene.control.MenuBar;
import javafx.scene.control.MenuItem;
import javafx.scene.control.RadioMenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SeparatorMenuItem;
import javafx.scene.control.Tooltip;
import javafx.scene.control.ToggleGroup;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.geometry.Pos;
import javafx.stage.FileChooser;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.io.File;
import java.math.BigDecimal;
import java.util.function.Consumer;
import java.util.List;
import java.util.LinkedHashMap;
import java.util.Map;
import org.kordamp.ikonli.fontawesome5.FontAwesomeSolid;
import org.kordamp.ikonli.javafx.FontIcon;
import com.daviddunn.retirementplanner.ui.navigation.WorkspaceScreenFrame;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;


public class MainWindow {

    private final ApplicationController controller;
    private final RothConversionDestinationService rothDestinationService = new RothConversionDestinationService();
    private final com.daviddunn.retirementplanner.ui.introduction.AnalyzerIntroductionGate introductionGate;

    private final BorderPane root;
    private final StackPane workspace;
    private final Map<String, Node> workspaceViews = new LinkedHashMap<>();
    private final Map<String, Node> workspaceScreens = new LinkedHashMap<>();
    private final Map<String, RadioMenuItem> workspaceMenuItems = new LinkedHashMap<>();
    private final Map<String, Node> workspaceFocusOwners = new LinkedHashMap<>();
    private String selectedWorkspaceId = "results-summary";

    private final HouseholdView householdView;
    private final AccountsView accountsView;
    private final IncomeSourcesView incomeSourcesView;
    private final ProjectionYearView projectionYearView;
    private final ExpensesView expensesView;
    private final AssumptionsView assumptionsView;
    private final ResultsView resultsView;
    private final DashboardView dashboardView;
    private final PortfolioChartView portfolioChartView;
    private final RothConversionView rothConversionView;
    private final ResultsSummaryView resultsSummaryView;
    private AccountProjectionLedgerView accountProjectionLedgerView;
    private final NonInvestableAssetsView nonInvestableAssetsView;

    private Stage stage;
    private Stage yearlyDetailsStage;
    private com.daviddunn.retirementplanner.ui.settings.ApplicationThemeManager themes;
    private final com.daviddunn.retirementplanner.application.branding.ApplicationBranding branding;
    private final boolean applicationOwnedPreferences;
    private Exception startupProjectionFailure;
    private boolean collectingViewEdits;
    private final Label statusLabel;
    private final Label projectionFundingNotice = new Label();
    private final AlabamaPensionNotice projectionPensionNotice = new AlabamaPensionNotice("projection-alabama-pension-notice");

    public MainWindow() {
        this(new ApplicationController(), true);
    }

    public MainWindow(ApplicationController controller) {
        this(controller, false);
    }

    private MainWindow(ApplicationController controller, boolean reopenLastPlan) {
        this(controller, reopenLastPlan,
                com.daviddunn.retirementplanner.application.branding.ApplicationBranding.defaults(), null, false, null);
    }

    /** Prepared startup consumes existing caches; does not reopen/invalidate/recalculate them. */
    public MainWindow(ApplicationController controller,
            com.daviddunn.retirementplanner.application.branding.ApplicationBranding branding,
            com.daviddunn.retirementplanner.ui.settings.ApplicationThemeManager themes,
            Exception startupProjectionFailure) {
        this(controller, false, branding, themes, true, startupProjectionFailure);
    }

    private MainWindow(ApplicationController controller, boolean reopenLastPlan,
            com.daviddunn.retirementplanner.application.branding.ApplicationBranding branding,
            com.daviddunn.retirementplanner.ui.settings.ApplicationThemeManager sharedThemes,
            boolean preparedStartup, Exception startupProjectionFailure) {
        this.controller = java.util.Objects.requireNonNull(controller);
        this.introductionGate = new com.daviddunn.retirementplanner.ui.introduction.AnalyzerIntroductionGate(controller.getSettingsService());
        this.branding = java.util.Objects.requireNonNull(branding);
        this.themes = sharedThemes;
        this.applicationOwnedPreferences = preparedStartup;

        householdView = new HouseholdView();
        accountsView = new AccountsView();
        incomeSourcesView = new IncomeSourcesView();
        projectionYearView = new ProjectionYearView();
        expensesView = new ExpensesView();
        assumptionsView = new AssumptionsView();
        assumptionsView.configureTaxPreference(controller::stateLocalIncomeTaxesEnabled, this::saveTaxPreference);
        assumptionsView.setTaxConfigurationReady(() -> !planOperationActive && !swappingProjections
                && !controller.isPlanFileBusy() && controller.getProjectionRestoration().toCompletableFuture().isDone());
        resultsView = new ResultsView();
        resultsSummaryView =
                new ResultsSummaryView(controller);
        dashboardView = new DashboardView();
        portfolioChartView = new PortfolioChartView();
        rothConversionView =
                new RothConversionView();
        rothConversionView.setFederalOnly(controller::federalOnlyForFreshProjection);
        resultsSummaryView.setFederalOnly(controller::federalOnlyForFreshProjection);
        nonInvestableAssetsView =
                new NonInvestableAssetsView();

        statusLabel = new Label("Ready");

        root = new BorderPane();
        workspace = createWorkspace();

        wireEvents();
        controller.addSourcePlanRevisionListener(() -> {
            dismissArkansasProgress();
            dismissProjectionFailureWarning();
        });

        root.setTop(createApplicationMenuRow());
        root.setCenter(workspace);
        root.setBottom(createStatusBar());

        //loadCurrentPlan();
        if (reopenLastPlan) controller.openLastPlan();
        loadCurrentPlan(reopenLastPlan, preparedStartup);
        this.startupProjectionFailure = startupProjectionFailure;
    }

    private void wireEvents() {

        Runnable finishWorkspaceEdit = this::navigateToResultsSummary;
        householdView.setOnWorkspaceEditCompleted(finishWorkspaceEdit);
        assumptionsView.setOnWorkspaceEditCompleted(finishWorkspaceEdit);
        rothConversionView.setOnWorkspaceEditCompleted(finishWorkspaceEdit);

        householdView.setOnPlanChanged(() -> {
            if (collectingViewEdits) {
                controller.markModified();
                controller.invalidateProjection();
                updateWindowTitle();
            }
            else {
                onPlanChanged();
            }
        });

        expensesView.setOnPlanChanged(
                this::onExpenseChanged);

        incomeSourcesView.setOnPlanChanged(
                this::onPlanChanged);
        assumptionsView.setOnReviewPension(this::reviewPension);
        projectionPensionNotice.setOnReview(this::reviewPension);

        accountsView.setOnPlanChanged(
                this::onPlanChanged);

        assumptionsView.setOnPlanChanged(() -> {
            if (assumptionsView.lastApplyChangedTaxConfiguration()) {
                controller.markModified();
                controller.invalidateTaxConfiguration();
                dismissArkansasProgress();
                refreshProjectionViews(false, controller.peekCurrentProjection() != null);
                updateWindowTitle();
                statusLabel.setText(controller.getCurrentPlan().getIndependentTaxPolicy() != null
                        ? "Tax configuration applied. Select Recalculate Projection in Results. Saved results retain their original settings."
                        : "Legacy tax settings applied. Recalculate in Results. Historical results are preserved.");
                return;
            }
            if (collectingViewEdits) {
                controller.markModified();
                controller.invalidateProjection();
                updateWindowTitle();
            }
            else {
                onPlanChanged();
            }
        });

        assumptionsView.setOnOpeningRmdRequested(
                this::showOpeningRmdDialog);

        resultsView.setOnYearDoubleClick(
                this::showProjectionYearSummary);
        resultsView.setOnBreakEvenAnalysis(this::showBreakEvenAnalysis);
        resultsSummaryView.setOnBreakEvenAnalysis(this::showBreakEvenAnalysis);
        resultsSummaryView.setOnBaselineDetails(this::showBaselineDetails);
        resultsSummaryView.setOnSwapProjections(this::swapCurrentAndBaseline);
        resultsSummaryView.setRecalculationGuard(() -> {
            if (planOperationActive || swappingProjections || controller.isPlanFileBusy()
                    || !controller.getProjectionRestoration().toCompletableFuture().isDone()) {
                statusLabel.setText("Wait for the plan operation to finish before recalculating.");
                return false;
            }
            if (!assumptionsView.hasPendingTaxConfiguration()) return true;
            statusLabel.setText("Apply or cancel pending edits in Tax Configuration before recalculating.");
            return false;
        });
        resultsSummaryView.setIndependentRecalculateAction(updated -> {
            var plan = controller.getCurrentPlan();
            var existing = plan.getPlanningAssumptions().getEconomicAssumptions();
            var proposed = updated.getEconomicAssumptions();
            if (existing.getExpectedAnnualInvestmentReturn().compareTo(proposed.getExpectedAnnualInvestmentReturn()) != 0
                    || existing.getGeneralInflationRate().compareTo(proposed.getGeneralInflationRate()) != 0) {
                plan.setPlanningAssumptions(updated);
                controller.markModified();
                assumptionsView.refresh(plan);
                updateWindowTitle();
            }
            runControlledTaxProjection(controller.selectsFreshBasicEstimate());
        });
        resultsSummaryView.setBasicRecalculateAction(() -> {
            assumptionsView.refresh(controller.getCurrentPlan());
            resultsSummaryView.refreshProjectionActions();
            projectionFundingNotice.setText("");
            runControlledTaxProjection(true);
        });

        rothConversionView.setTransactionalApplyHandler(this::applyRothConversionRequest);

        resultsSummaryView.setOnYearDoubleClick(
                this::showProjectionYearSummary);
        resultsSummaryView.setOnYearlyDetailsRequested(this::showYearlyProjectionDetails);

        resultsSummaryView.setOnEconomicAssumptionsApply(
                updatedAssumptions -> {

                    controller
                            .getCurrentPlan()
                            .setPlanningAssumptions(
                                    updatedAssumptions);

                    controller.markModified();

                    //refreshAllViews();
                    onPlanChanged();

                    //updateWindowTitle();
                });

        resultsSummaryView.setOnDeathScenarioApply(
                updatedAssumptions -> {

                    controller
                            .getCurrentPlan()
                            .setPlanningAssumptions(
                                    updatedAssumptions);

                    controller.markModified();


                    refreshAllViews();

                    //updateWindowTitle();
                });

        resultsSummaryView.setRothConversionTransactionHandler(this::applyRothConversionRequest);

        resultsSummaryView.setOnSocialSecurityApply(
                updates -> {

                    for (ResultsSummaryView.SocialSecurityUpdate update :
                            updates) {

                        Person person =
                                update.getPerson();

                        SocialSecurityIncome oldSource =
                                person.getIncomeSources()
                                        .stream()
                                        .filter(
                                                SocialSecurityIncome.class::isInstance)
                                        .map(
                                                SocialSecurityIncome.class::cast)
                                        .findFirst()
                                        .orElse(null);

                        if (oldSource != null) {

                            person.replaceIncomeSource(
                                    oldSource,
                                    update.getSource());
                        }
                    }

                    controller.markModified();

                    refreshAllViews();
                });

        nonInvestableAssetsView.setOnAssetsChanged(
                () -> {

                    controller.markModified();

                    refreshProjectionViews();

                    updateWindowTitle();

                    statusLabel.setText(
                            "Non-investable assets updated.");
                });

    }

    public Scene createScene() {
        var scene = new Scene(root, 1200, 800);
        scene.focusOwnerProperty().addListener((observable, previous, focused) -> {
            Node activeView = workspaceViews.get(selectedWorkspaceId);
            if (focused != null && isWithin(focused, activeView)) {
                workspaceFocusOwners.put(selectedWorkspaceId, focused);
            }
        });
        if (themes == null) themes = com.daviddunn.retirementplanner.ui.settings.ApplicationThemeManager.start(controller.getSettingsService().snapshot().getTheme());
        com.daviddunn.retirementplanner.ui.settings.ApplicationThemeManager.prepare(scene);
        return scene;
    }

    public void closeApplicationPreferences() {
        if (applicationOwnedPreferences) return;
        controller.getSettingsService().close();
        if (themes != null) themes.close();
    }

    private HBox createApplicationMenuRow() {
        MenuBar menuBar = createMenuBar();
        menuBar.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(menuBar, Priority.ALWAYS);

        FontIcon gear = new FontIcon(FontAwesomeSolid.COG);
        gear.setMouseTransparent(true);
        Button settingsButton = new Button(null, gear);
        settingsButton.setId("application-settings-button");
        settingsButton.setAccessibleText("Settings");
        settingsButton.setAccessibleHelp("Open application settings");
        settingsButton.setTooltip(new Tooltip("Settings"));
        settingsButton.setFocusTraversable(true);
        settingsButton.getStyleClass().add("settings-gear-button");
        settingsButton.setOnAction(event -> openApplicationSettings());

        HBox row = new HBox(menuBar, settingsButton);
        row.setAlignment(Pos.CENTER_LEFT);
        row.getStyleClass().add("application-menu-row");
        return row;
    }

    private void saveTaxPreference(boolean enabled) {
        awaitPlanFile(controller.getSettingsService().saveStateLocalIncomeTaxesEnabled(enabled),
                "Saving application tax preference...");
        if (selectedWorkspaceId.equals("account-projection-ledger")) accountProjectionLedgerView.refreshProjections();
        statusLabel.setText(controller.getCurrentPlan().getIndependentTaxPolicy() == null
                ? "Tax preference changed. Run a new projection to apply it."
                : "Tax preference saved for legacy plans. This plan's independent tax policy is unchanged.");
    }

    private void openApplicationSettings() {
        if (themes == null) {
            themes = com.daviddunn.retirementplanner.ui.settings.ApplicationThemeManager.start(
                    controller.getSettingsService().snapshot().getTheme());
        }
        new com.daviddunn.retirementplanner.ui.settings.ApplicationSettingsDialog(
                root.getScene().getWindow(), controller.getSettingsService(), themes).showAndWait();

    }

    private MenuBar createMenuBar() {

        Menu fileMenu = new Menu("File");

        MenuItem newItem = new MenuItem("New");
        MenuItem openItem = new MenuItem("Open...");
        MenuItem saveItem = new MenuItem("Save");
        MenuItem saveAsItem = new MenuItem("Save As...");
        MenuItem saveBaselineItem =
                new MenuItem("Save Current as Baseline");
        MenuItem settingsItem = new MenuItem("Application Settings...");
        settingsItem.setOnAction(event -> openApplicationSettings());
        MenuItem exitItem = new MenuItem("Exit");
        saveItem.setOnAction(e -> onSave());
        saveAsItem.setOnAction(e -> onSaveAs());
        openItem.setOnAction(e -> onOpen());
        exitItem.setOnAction(e -> onExit());

        newItem.setOnAction(e -> onNew());
        saveBaselineItem.setOnAction(
                e -> onSaveCurrentAsBaseline());

        fileMenu.getItems().addAll(
                newItem,
                openItem,
                saveItem,
                saveAsItem,
                new SeparatorMenuItem(),
                saveBaselineItem,
                new SeparatorMenuItem(),
                settingsItem,
                exitItem);

        Menu viewMenu = createViewMenu();

        Menu analysisMenu = new Menu("Analysis");
        MenuItem socialSecurityAnalyzerItem =
                new MenuItem("Social Security Strategy Analyzer...");
        socialSecurityAnalyzerItem.setOnAction(event -> {
            var owner = controller.getCurrentPlan();
            if (owner == null || planOperationActive || swappingProjections || controller.blocksFreshBasicAnalysis()) return;
            var identity = owner.getPlanId();
            long revision = controller.getSourcePlanRevision();
            introductionGate.openWithoutIntroduction(stage,
                    () -> !planOperationActive && !swappingProjections && !controller.blocksFreshBasicAnalysis()
                            && controller.getCurrentPlan() == owner
                            && java.util.Objects.equals(identity, owner.getPlanId()) && controller.getSourcePlanRevision() == revision,
                    finished -> {
                        try {
                            var dialog = new SocialSecurityStrategyAnalyzerDialog(stage, controller);
                            dialog.configureIntroductions();
                            dialog.show();
                        } finally { finished.run(); }
                    });
        });
        analysisMenu.getItems().add(socialSecurityAnalyzerItem);
        MenuItem monteCarloItem = new MenuItem("Monte Carlo Retirement Analysis...");
        monteCarloItem.setId("monte-carlo-analysis-menu");
        monteCarloItem.setOnAction(event -> showIntroducedDialog(
                com.daviddunn.retirementplanner.application.settings.AnalyzerIntroduction.MONTE_CARLO_ANALYSIS,
                () -> new com.daviddunn.retirementplanner.ui.montecarlo.MonteCarloAnalysisDialog(stage, controller)));
        analysisMenu.getItems().add(monteCarloItem);
        MenuItem comparisonItem = new MenuItem("Monte Carlo Strategy Comparison...");
        comparisonItem.setId("monte-carlo-comparison-menu");
        MenuItem comparisonNotice = new MenuItem(
                com.daviddunn.retirementplanner.ui.montecarlo.MonteCarloStrategyComparisonRunService.MISSING_BASELINE);
        comparisonNotice.setDisable(true);
        MenuItem singlePersonNotice = new MenuItem("Monte Carlo comparison requires matching household composition.");
        singlePersonNotice.setId("single-person-monte-carlo-notice");
        singlePersonNotice.setDisable(true);
        analysisMenu.getItems().add(singlePersonNotice);
        Runnable updateComparison = () -> {
            var plan = controller.getCurrentPlan();
            boolean taxesEnabled = controller.stateLocalIncomeTaxesEnabled();
            boolean basicBlocked = controller.blocksFreshBasicAnalysis();
            monteCarloItem.setDisable(plan == null || !taxesEnabled || basicBlocked);
            boolean available = com.daviddunn.retirementplanner.ui.montecarlo.MonteCarloStrategyComparisonRunService.available(plan);
            boolean sameComposition = available && plan.getHousehold().hasSpouse()
                    == plan.getBaseline().getSnapshot().getHousehold().hasSpouse();
            comparisonItem.setDisable(!taxesEnabled || basicBlocked || !available || !sameComposition);
            socialSecurityAnalyzerItem.setDisable(!taxesEnabled || basicBlocked);
            comparisonNotice.setText(taxesEnabled
                    ? com.daviddunn.retirementplanner.ui.montecarlo.MonteCarloStrategyComparisonRunService.MISSING_BASELINE
                    : "Fresh federal-only analysis is not available in this release.");
            singlePersonNotice.setText("Monte Carlo comparison requires the same household composition in Current Plan and Saved Baseline.");
            singlePersonNotice.setVisible(available && !sameComposition);
            comparisonNotice.setVisible(!taxesEnabled || !available);
        };
        updateComparison.run();
        analysisMenu.setOnShowing(event -> updateComparison.run());
        comparisonItem.setOnAction(event -> showIntroducedDialog(
                com.daviddunn.retirementplanner.application.settings.AnalyzerIntroduction.MONTE_CARLO_COMPARISON,
                () -> new com.daviddunn.retirementplanner.ui.montecarlo.MonteCarloStrategyComparisonDialog(stage, controller)));
        analysisMenu.getItems().addAll(comparisonItem, comparisonNotice);

        Menu helpMenu = new Menu("Help");

        MenuItem aboutItem = new MenuItem("About " + branding.productName());
        aboutItem.setId("about-application-menu");
        aboutItem.setOnAction(event ->
                new com.daviddunn.retirementplanner.ui.startup.AboutApplicationDialog(stage, branding).show());

        helpMenu.getItems().add(aboutItem);

        return new MenuBar(fileMenu, viewMenu, analysisMenu, helpMenu);
    }

    private void requestIntroduction(com.daviddunn.retirementplanner.application.settings.AnalyzerIntroduction entry,
            java.util.function.Consumer<Runnable> launch) {
        var owner = controller.getCurrentPlan();
        if (owner == null || controller.blocksFreshBasicAnalysis()) return;
        var identity = owner.getPlanId();
        var baseline = owner.getBaseline();
        long revision = controller.getSourcePlanRevision();
        introductionGate.request(stage, entry, !owner.getHousehold().hasSpouse(),
                () -> !planOperationActive && !swappingProjections && !controller.blocksFreshBasicAnalysis()
                        && controller.getCurrentPlan() == owner
                        && java.util.Objects.equals(identity, owner.getPlanId()) && controller.getSourcePlanRevision() == revision
                        && (entry != com.daviddunn.retirementplanner.application.settings.AnalyzerIntroduction.MONTE_CARLO_COMPARISON
                            || owner.getBaseline() == baseline && com.daviddunn.retirementplanner.ui.montecarlo.MonteCarloStrategyComparisonRunService.available(owner)
                                && owner.getHousehold().hasSpouse() == baseline.getSnapshot().getHousehold().hasSpouse()),
                launch);
    }

    private void showIntroducedDialog(com.daviddunn.retirementplanner.application.settings.AnalyzerIntroduction entry,
            java.util.function.Supplier<Dialog<?>> create) {
        requestIntroduction(entry, finished -> {
            var dialog = create.get();
            var previous = dialog.getOnHidden();
            dialog.setOnHidden(event -> {
                try { if (previous != null) previous.handle(event); }
                finally { finished.run(); }
            });
            dialog.show();
        });
    }
    private StackPane createWorkspace() {
        StackPane host = new StackPane();
        host.setId("main-workspace");
        host.setAccessibleRoleDescription("Main application workspace");

        workspaceViews.put("results-summary", resultsSummaryView);
        accountProjectionLedgerView = new AccountProjectionLedgerView(controller);
        workspaceViews.put("account-projection-ledger", accountProjectionLedgerView);
        workspaceViews.put("household", householdView);
        workspaceViews.put("accounts", accountsView);
        workspaceViews.put("income", incomeSourcesView);
        workspaceViews.put("expenses", expensesView);
        workspaceViews.put("non-investable-assets", nonInvestableAssetsView);
        workspaceViews.put("assumptions", assumptionsView);
        workspaceViews.put("planning-mode", assumptionsView.planningModeView());
        workspaceViews.put("roth-conversions", rothConversionView);

        Map<String, String> inputTitles = Map.of(
                "account-projection-ledger", "Account Projection Ledger",
                "household", "Household",
                "accounts", "Accounts",
                "income", "Income",
                "expenses", "Expenses",
                "non-investable-assets", "Non-Investible Assets",
                "assumptions", "Assumptions",
                "planning-mode", "Tax Configuration",
                "roth-conversions", "Roth Conversions");

        workspaceViews.forEach((id, view) -> {
            Node screen = id.equals("results-summary")
                    ? view
                    : new WorkspaceScreenFrame(inputTitles.get(id), id, view, this::navigateToResultsSummary);
            boolean selected = id.equals(selectedWorkspaceId);
            screen.setVisible(selected);
            screen.setManaged(selected);
            workspaceScreens.put(id, screen);
            host.getChildren().add(screen);
        });
        return host;
    }

    private Menu createViewMenu() {
        Menu menu = new Menu("View");
        menu.setId("view-menu");
        ToggleGroup selection = new ToggleGroup();

        addWorkspaceMenuItem(menu, selection, "results-summary", "Results Summary");
        addWorkspaceMenuItem(menu, selection, "account-projection-ledger", "Account Projection Ledger");
        menu.getItems().add(new SeparatorMenuItem());
        addWorkspaceMenuItem(menu, selection, "household", "Household");
        addWorkspaceMenuItem(menu, selection, "accounts", "Accounts");
        addWorkspaceMenuItem(menu, selection, "income", "Income");
        addWorkspaceMenuItem(menu, selection, "expenses", "Expenses");
        addWorkspaceMenuItem(menu, selection, "non-investable-assets", "Non-Investible Assets");
        addWorkspaceMenuItem(menu, selection, "assumptions", "Assumptions");
        addWorkspaceMenuItem(menu, selection, "planning-mode", "Tax Configuration");
        addWorkspaceMenuItem(menu, selection, "roth-conversions", "Roth Conversions");
        workspaceMenuItems.get(selectedWorkspaceId).setSelected(true);
        return menu;
    }

    private void addWorkspaceMenuItem(Menu menu, ToggleGroup selection, String viewId, String label) {
        RadioMenuItem item = new RadioMenuItem(label);
        item.setId("view-" + viewId);
        item.setToggleGroup(selection);
        item.setOnAction(event -> selectWorkspace(viewId));
        menu.getItems().add(item);
        workspaceMenuItems.put(viewId, item);
    }

    private void selectWorkspace(String viewId) {
        Node next = workspaceScreens.get(viewId);
        if (next == null || viewId.equals(selectedWorkspaceId)) return;

        Scene scene = root.getScene();
        Node currentFocus = scene == null ? null : scene.getFocusOwner();
        if (currentFocus != null && isWithin(currentFocus, workspaceScreens.get(selectedWorkspaceId))) {
            workspaceFocusOwners.put(selectedWorkspaceId, currentFocus);
        }

        selectedWorkspaceId = viewId;
        if (viewId.equals("account-projection-ledger")) accountProjectionLedgerView.refreshProjections();
        projectionPensionNotice.setWorkspaceVisible(!viewId.equals("planning-mode"));
        workspaceScreens.forEach((id, view) -> {
            boolean selected = id.equals(viewId);
            view.setVisible(selected);
            view.setManaged(selected);
        });
        workspaceMenuItems.forEach((id, item) -> {
            boolean selected = id.equals(viewId);
            item.setSelected(selected);
        });

        javafx.application.Platform.runLater(() -> {
            Node remembered = workspaceFocusOwners.get(viewId);
            if (remembered != null && isVisibleWithin(remembered, next)) {
                remembered.requestFocus();
            }
            else {
                Node content = workspaceViews.get(viewId);
                Node firstFocusable = firstFocusable(content);
                if (firstFocusable != null) firstFocusable.requestFocus();
                else content.requestFocus();
            }
        });
    }

    private void navigateToResultsSummary() {
        selectWorkspace("results-summary");
    }

    private void reviewPension(Pension pension) {
        selectWorkspace("income");
        incomeSourcesView.selectPension(pension);
    }

    private static boolean isWithin(Node candidate, Node ancestor) {
        if (candidate == null || ancestor == null) return false;
        for (Node current = candidate; current != null; current = current.getParent()) {
            if (current == ancestor) return true;
        }
        return false;
    }

    private static boolean isVisibleWithin(Node candidate, Node ancestor) {
        return candidate != null && candidate.isVisible() && isWithin(candidate, ancestor);
    }

    private static Node firstFocusable(Node node) {
        if (node.isFocusTraversable() && node.isVisible() && !node.isDisabled()) return node;
        if (node instanceof Parent parent) {
            for (Node child : parent.getChildrenUnmodifiable()) {
                Node found = firstFocusable(child);
                if (found != null) return found;
            }
        }
        return null;
    }

    private javafx.scene.layout.VBox createStatusBar() {

        projectionFundingNotice.setId("projection-funding-notice");
        projectionFundingNotice.setWrapText(true);
        projectionFundingNotice.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        projectionFundingNotice.setFocusTraversable(true);
        projectionFundingNotice.accessibleTextProperty().bind(projectionFundingNotice.textProperty());
        projectionFundingNotice.visibleProperty().bind(projectionFundingNotice.textProperty().isNotEmpty());
        projectionFundingNotice.managedProperty().bind(projectionFundingNotice.visibleProperty());
        projectionFundingNotice.setStyle("-fx-background-color: -fx-control-inner-background; -fx-text-fill: -fx-text-base-color; -fx-border-color: #c49532; -fx-padding: 8;");
        var statusBar = new javafx.scene.layout.VBox(5, projectionPensionNotice, projectionFundingNotice, statusLabel);
        statusBar.setPadding(new Insets(5));

        return statusBar;
    }


    private void loadCurrentPlan() {

        loadCurrentPlan(true);
    }

    private void loadCurrentPlan(boolean runProjection) {
        loadCurrentPlan(runProjection, false);
    }

    private void loadCurrentPlan(boolean runProjection, boolean preparedStartup) {

        RetirementPlan plan = controller.getCurrentPlan();
        projectionPensionNotice.update(List.of());

        householdView.load(plan);
        accountsView.load(plan);
        incomeSourcesView.load(plan);
        expensesView.load(plan);
        assumptionsView.load(plan);
        rothConversionView.load(plan);
        nonInvestableAssetsView.load(plan);

        updateWindowTitle();

        if (controller.isRestoredProjectionMode()) {
            refreshProjectionViews(false, true);
            observeProjectionRestoration(plan);
        }
        else if (preparedStartup) {
            refreshProjectionViews(false, false, true);
        }
        else if (runProjection && pensionsToReview(plan).isEmpty()) {
            refreshAllViews();
        }
        else {
            refreshProjectionViews(false);
        }
    }

    private void observeProjectionRestoration(RetirementPlan plan) {
        var restoring = controller.getProjectionRestoration();
        restoring.whenComplete((ignored, failure) -> javafx.application.Platform.runLater(() -> {
            if (controller.getCurrentPlan() != plan || !controller.isRestoredProjectionMode()) return;
            if (controller.getProjectionRestoration() != restoring) observeProjectionRestoration(plan);
            else refreshProjectionViews(false, true);
        }));
    }

    private boolean saveCurrentPlan() {

        RetirementPlan plan = controller.getCurrentPlan();

        // Validate Assumptions and Roth before Household's atomic validation/apply.
        if (!assumptionsView.validateChanges()) {
            statusLabel.setText("Please correct the Assumptions or Tax Configuration edits before saving.");
            return false;
        }
        if (!rothConversionView.validateChanges()) {
            statusLabel.setText("Please correct the Roth Conversion edits before saving.");
            return false;
        }
        boolean viewsHadEdits = householdView.isDirty()
                || assumptionsView.hasPlanEdits() && !assumptionsView.hasPendingTaxConfiguration()
                || rothConversionView.isDirty();
        boolean householdApplied;
        collectingViewEdits = true;
        try {
            householdApplied = householdView.save(plan);
            if (householdApplied && !assumptionsView.save(plan)) {
                statusLabel.setText("Please correct the Assumptions or Tax Configuration edits before saving.");
                return false;
            }
            if (householdApplied && !rothConversionView.save(plan)) {
                statusLabel.setText("Please correct the Roth Conversion edits before saving.");
                return false;
            }
        }
        finally {
            collectingViewEdits = false;
        }
        if (!householdApplied) {
            statusLabel.setText("Please correct the Household edits before saving.");
            return false;
        }
        accountsView.save(plan);
        incomeSourcesView.save(plan);
        expensesView.save(plan);
        if (viewsHadEdits) {
            refreshProjectionViews();
        }
        return true;

    }

    private boolean onSave() {

        if (planOperationActive || swappingProjections) return false;

        if (!controller.hasCurrentFile()) {
            return onSaveAs();
        }

        if (!saveCurrentPlan()) {
            return false;
        }

        boolean durable = false;
        try {
            var receipt = awaitPlanFile(controller.preparePlanSave(controller.getCurrentFile(), false), "Saving retirement plan…");
            durable = true;
            controller.finishPlanSave(receipt);
            controller.markPlanSaveDiagnosticStage(PlanSaveDiagnostics.Stage.PREFERENCE_WRITE);
            awaitPlanFile(controller.getPlanPreferenceWrite(), "Updating application preferences…");
            controller.markPlanSaveDiagnosticStage(PlanSaveDiagnostics.Stage.COMPLETE);

            updateWindowTitle();

            statusLabel.setText(assumptionsView.hasPendingTaxConfiguration()
                    ? "Applied plan saved. Pending Tax Configuration and Assumptions edits remain in the editor."
                    : controller.isModified() ? "Captured plan saved. Newer changes remain unsaved." : "Plan saved.");
            showPersistenceWarnings();

        } catch (Exception ex) {

            PlanSaveDiagnostics.logFailure(controller.getPlanSaveDiagnostics(), ex);

            statusLabel.setText(
                    "Save failed.");

            if (!durable) return showSaveFailure();
            showSavedEarlierSnapshotNotice();
            return false;
        }
        return !controller.isModified();
    }

    private boolean onSaveAs() {

        if (planOperationActive || swappingProjections) return false;

        // Invalid drafts must also block Save before an untitled plan opens the file chooser.
        if (!assumptionsView.validateChanges()) {
            statusLabel.setText("Please correct the Assumptions or Tax Configuration edits before saving.");
            return false;
        }

        if (!rothConversionView.validateChanges()) {
            statusLabel.setText("Please correct the Roth Conversion edits before saving.");
            return false;
        }

        File file = choosePlanSaveFile();

        if (file == null) {
            return false;
        }

        if (!saveCurrentPlan()) {
            return false;
        }

        boolean durable = false;
        try {
            var receipt = awaitPlanFile(controller.preparePlanSave(file.toPath(), true), "Saving retirement plan as…");
            durable = true;
            controller.finishPlanSave(receipt);
            controller.markPlanSaveDiagnosticStage(PlanSaveDiagnostics.Stage.PREFERENCE_WRITE);
            awaitPlanFile(controller.getPlanPreferenceWrite(), "Updating application preferences…");
            controller.markPlanSaveDiagnosticStage(PlanSaveDiagnostics.Stage.COMPLETE);
            observeSnapshotCopyWarnings();

            statusLabel.setText(assumptionsView.hasPendingTaxConfiguration()
                    ? "Applied plan saved. Pending Tax Configuration and Assumptions edits remain in the editor."
                    : controller.isModified() ? "Captured plan saved. Newer changes remain unsaved." : "Plan saved.");

            updateWindowTitle();
            showPersistenceWarnings();

        } catch (Exception ex) {

            PlanSaveDiagnostics.logFailure(controller.getPlanSaveDiagnostics(), ex);

            statusLabel.setText("Save failed.");

            if (!durable) return showSaveFailure();
            showSavedEarlierSnapshotNotice();
            return false;
        }
        return !controller.isModified();
    }

    private void onOpen() {

        if (planOperationActive || swappingProjections) return;

        if (!confirmPlanDeparture()) {
            return;
        }

        FileChooser fileChooser = new FileChooser();

        fileChooser.setTitle("Open Retirement Plan");

        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter(
                        "JSON Files",
                        "*.json"));

        if (!preparePlanChooser(fileChooser)) return;
        File file;
        try { file = fileChooser.showOpenDialog(root.getScene().getWindow()); }
        catch (IllegalArgumentException unavailable) {
            fileChooser.setInitialDirectory(null);
            statusLabel.setText("Preferred folder unavailable; using the system file chooser location.");
            file = fileChooser.showOpenDialog(root.getScene().getWindow());
        }

        if (file == null) {
            return;
        }

        boolean prepared = false;
        try {
            var loaded = awaitPlanFile(controller.preparePlanOpen(file.toPath()), "Loading retirement plan…");
            prepared = true;
            controller.finishPlanOpen(loaded);
            awaitPlanFile(controller.getPlanPreferenceWrite(), "Updating application preferences…");

            loadCurrentPlan();

            updateWindowTitle();

            statusLabel.setText(controller.getRecoveredBackupPath() == null
                    ? "Plan opened." : "Recovered backup — unsaved. Review, then Save As to a different filename.");
            showPersistenceWarnings();
        } catch (Exception ex) {

            statusLabel.setText("Open failed.");

            if (prepared) {
                var notice = new Alert(Alert.AlertType.WARNING,
                        "The active plan or accepted analysis changed while loading. The loaded plan was not applied. Review current changes before opening another plan.", ButtonType.OK);
                notice.setTitle("Plan changed while loading"); if (stage != null) notice.initOwner(stage); notice.showAndWait();
            } else offerPlanRecovery(file.toPath());
        }
    }

    /** Native chooser retains platform overwrite confirmation; overridable for cancellation tests. */
    protected File choosePlanSaveFile() {
        FileChooser chooser = new FileChooser();
        chooser.setTitle("Save Retirement Plan");
        chooser.setInitialFileName("RetirementPlan.json");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("JSON Files", "*.json"));
        if (!preparePlanChooser(chooser)) return null;
        try { return chooser.showSaveDialog(root.getScene().getWindow()); }
        catch (IllegalArgumentException unavailable) {
            chooser.setInitialDirectory(null);
            statusLabel.setText("Preferred folder unavailable; using the system file chooser location.");
            return chooser.showSaveDialog(root.getScene().getWindow());
        }
    }

    /** Modal nested event loop keeps FX responsive while potentially slow directory probes run off FX. */
    private boolean preparePlanChooser(FileChooser chooser) {
        var plan = controller.getCurrentPlan();
        var path = controller.getCurrentFile();
        var service = controller.getSettingsService();
        var settings = service.snapshot();
        var progress = new Dialog<ButtonType>(); progress.setTitle("Choose Retirement Plan Location");
        progress.initOwner(root.getScene().getWindow()); progress.setContentText("Checking available plan folders…");
        progress.getDialogPane().getButtonTypes().setAll(ButtonType.CANCEL);
        var resolved = new java.util.concurrent.atomic.AtomicReference<com.daviddunn.retirementplanner.application.settings.PlanDirectoryResolver.Resolution>();
        var probeFailed = new java.util.concurrent.atomic.AtomicBoolean();
        var request = service.background(() -> com.daviddunn.retirementplanner.application.settings.PlanDirectoryResolver.resolve(settings, path, System.getProperty("user.home")));
        request.whenComplete((value, failure) -> javafx.application.Platform.runLater(() -> {
            if (!progress.isShowing()) return;
            if (failure == null) resolved.set(value);
            else {
                probeFailed.set(true);
                resolved.set(new com.daviddunn.retirementplanner.application.settings.PlanDirectoryResolver.Resolution(null, false));
            }
            progress.close();
        }));
        progress.showAndWait();
        if (controller.getCurrentPlan() != plan || !java.util.Objects.equals(controller.getCurrentFile(), path)) return false;
        var value = resolved.get();
        if (value == null) { statusLabel.setText("Folder selection canceled or unavailable. No plan was changed."); return false; }
        if (value.preferredUnavailable()) statusLabel.setText("Default plan directory unavailable; using an available fallback folder.");
        if (probeFailed.get()) statusLabel.setText("Folder validation unavailable; using the native file chooser location.");
        if (value.directory() != null) chooser.setInitialDirectory(value.directory().toFile());
        return true;
    }

    private boolean showSaveFailure() {
        var review = controller.projectionRecoveryOffer();
        if (review.isPresent()) return offerRecoveredCopy(review.orElseThrow());
        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Unable to save plan");
        alert.setHeaderText("The plan was not saved.");
        var diagnostics = controller.getPlanSaveDiagnostics();
        if (diagnostics != null && diagnostics.stage() == PlanSaveDiagnostics.Stage.PROJECTION_COMPONENT_PREPARATION) {
            alert.setContentText("The application could not prepare saved projection history. "
                    + "The plan and backup were preserved. Save As also requires valid history. "
                    + "Keep the original files and review the plan save diagnostics.");
        } else {
            alert.setContentText("Existing plan data was preserved. Check folder permissions, read-only or locked files, available space and adjacent backup ownership. The location must support atomic replacement. If the existing file is damaged, use Open to review its backup, or Save As to a different filename.");
        }
        alert.showAndWait();
        return false;
    }

    private void observeSnapshotCopyWarnings() {
        controller.getSnapshotCopyCompletion().thenAccept(warnings -> {
            if (!warnings.isEmpty()) javafx.application.Platform.runLater(() -> {
                if (stage != null && stage.isShowing()) showPersistenceWarnings();
            });
        });
    }

    private boolean offerRecoveredCopy(ProjectionHistoryRecovery review) {
        var saveCopy = new ButtonType("Save Recovered Copy…", ButtonBar.ButtonData.OTHER);
        var prompt = new Alert(Alert.AlertType.CONFIRMATION, "", ButtonType.CANCEL, saveCopy);
        if (stage != null) prompt.initOwner(stage);
        prompt.setTitle("Save Recovered Copy");
        prompt.setHeaderText("Save failed because older Medicare income differs from replay.");
        var text = new StringBuilder("Save a new plan with all editable financial inputs, the validated Current projection "
                + "and compatible history. The original plan and backup will stay unchanged.\n\n"
                + "The copy will exclude the following history\n");
        if (review.excludesBaseline()) text.append("• The saved Baseline and its frozen inputs\n");
        text.append("• Incompatible federal-only projections (V2, annual schema 16) — ")
                .append(review.rejectedCount()).append("\n");
        if (review.excludedPinCount() > 0) text.append("• Historical pins removed, including any left without a result — ")
                .append(review.excludedPinCount()).append("\n");
        var links = review.dependentAssociations();
        text.append("• Dependent analyzer results and links — ").append(links.size());
        for (var link : links) {
            text.append("\n    ").append(link.kind().name().replace('_', ' ')).append(" · ").append(link.acceptedAt());
        }
        text.append("\n\nChoose Save Recovered Copy to accept these exclusions, then choose an unused JSON filename. "
                + "The copy opens after saving.");
        if (review.excludesBaseline()) text.append(" You can then use Save Current as Baseline.");
        var disclosure = new Label(text.toString());
        disclosure.setWrapText(true);
        disclosure.setPrefWidth(490);
        var scroll = new ScrollPane(disclosure);
        scroll.setFitToWidth(true);
        scroll.setPrefViewportWidth(510);
        scroll.setPrefViewportHeight(300);
        prompt.getDialogPane().setContent(scroll);
        if (prompt.showAndWait().orElse(ButtonType.CANCEL) != saveCopy) return false;
        File destination = choosePlanSaveFile();
        if (destination == null) return false;

        boolean published = false;
        try {
            var receipt = awaitPlanFile(controller.prepareRecoveredCopy(destination.toPath(), review),
                    "Validating and saving recovered copy…");
            published = true;
            controller.finishPlanSave(receipt);
        } catch (Exception failure) {
            PlanSaveDiagnostics.logFailure(controller.getPlanSaveDiagnostics(), failure);
            if (published) showSavedEarlierSnapshotNotice();
            else {
                var warning = new Alert(Alert.AlertType.ERROR,
                        "The recovered copy could not be saved. The original plan is unchanged. "
                                + "Use a new JSON filename on a writable local volume that supports hard links. "
                                + "If the problem continues, review the save diagnostics.", ButtonType.OK);
                if (stage != null) warning.initOwner(stage);
                warning.showAndWait();
            }
            return false;
        }
        loadCurrentPlan(false);
        awaitPlanFile(controller.getPlanPreferenceWrite(), "Updating application preferences…");
        observeSnapshotCopyWarnings();
        statusLabel.setText("Recovered copy saved. The original plan and backup are unchanged.");
        showPersistenceWarnings();
        return true;
    }

    private void showSavedEarlierSnapshotNotice() {
        statusLabel.setText("The captured plan was saved; newer active changes were retained. Review and save again.");
        var notice = new Alert(Alert.AlertType.WARNING,
                "The captured plan was durably saved, but the active plan changed before completion. Newer edits and plan ownership were not replaced. Review the active plan and save again.", ButtonType.OK);
        notice.setTitle("Saved earlier plan state");
        if (stage != null) notice.initOwner(stage);
        notice.showAndWait();
    }

    public void showPersistenceWarnings() {
        var warnings = controller.takePersistenceWarnings();
        if (!warnings.isEmpty()) {
            statusLabel.setText(statusLabel.getText() + " Local storage notice (details in tooltip).");
            var details = new javafx.scene.control.Tooltip(String.join("\n\n", warnings));
            details.setWrapText(true);
            details.setMaxWidth(520);
            statusLabel.setTooltip(details);
        }
    }

    /** Called once after the stage is visible; no automatic backup activation. */
    public void showStartupPersistenceNotices() {
        if (startupProjectionFailure != null) {
            var failure = startupProjectionFailure;
            startupProjectionFailure = null;
            handleProjectionFailure(failure);
        }
        showPersistenceWarnings();
        if (controller.getFailedOpenPath() != null) {
            offerPlanRecovery(controller.getFailedOpenPath());
        }
    }

    private void offerPlanRecovery(java.nio.file.Path original) {
        boolean available;
        try { available = awaitPlanFile(controller.prepareBackupAvailability(original), "Checking recovery backup…"); }
        catch (RuntimeException unavailable) { available = false; }
        Alert alert = new Alert(available ? Alert.AlertType.CONFIRMATION : Alert.AlertType.WARNING);
        alert.setTitle("Unable to open plan");
        alert.setHeaderText("The original file was preserved.");
        ButtonType recover = new ButtonType("Review backup");
        alert.setContentText(available
                ? "A validated adjacent backup is available. Open it as an unsaved plan for review? Save As will be required; the damaged original will not be overwritten automatically."
                : "No valid adjacent backup is available. Use Open to select another plan. No plan file was changed.");
        if (available) alert.getButtonTypes().setAll(recover, ButtonType.CANCEL);
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == recover) {
            try {
                controller.finishPlanOpen(awaitPlanFile(controller.preparePlanRecovery(original), "Loading recovery backup…"));
                loadCurrentPlan();
                updateWindowTitle();
                statusLabel.setText("Recovered backup — unsaved. Review, then Save As to a different filename.");
            } catch (Exception failure) {
                statusLabel.setText("Backup could not be opened. Original files were preserved.");
            }
        }
    }

    private boolean confirmPlanDeparture() {

        if (!controller.isModified() && !householdView.isDirty()
                && !assumptionsView.isDirty() && !rothConversionView.isDirty()) {
            return true;
        }
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Unsaved Changes");
        alert.setHeaderText("Save changes before continuing?");
        alert.setContentText("The plan has unsaved changes or unapplied Household, Assumptions, Tax Configuration, or Roth Conversion edits.");
        ButtonType save = new ButtonType("Save");
        ButtonType discard = new ButtonType("Discard");
        alert.getButtonTypes().setAll(save, discard, ButtonType.CANCEL);
        ButtonType choice = alert.showAndWait().orElse(ButtonType.CANCEL);
        if (choice == discard) {
            householdView.cancelChanges();
            assumptionsView.cancelChanges();
            rothConversionView.cancelChanges();
            return true;
        }
        if (choice == save) {
            if (assumptionsView.hasPendingTaxConfiguration()) {
                statusLabel.setText("Apply or cancel Tax Configuration edits before saving and leaving this plan.");
                return false;
            }
            return onSave();
        }
        return false;
    }
    private void onExit() {
        if (planOperationActive || swappingProjections) return;

        if (!confirmPlanDeparture()) {
            return;
        }

        finishExitAfterResultWrites(() -> root.getScene().getWindow().hide());
    }

    private boolean drainingAnalysisResults;

    /** Preserve the existing plan-departure decision, then drain accepted result I/O off FX. */
    private void finishExitAfterResultWrites(Runnable closeWindow) {
        if (drainingAnalysisResults) return;
        controller.cancelControlledProjection();
        dismissArkansasProgress();
        dismissProjectionFailureWarning();
        var store = controller.getAnalysisResults();
        var parameters = controller.getAnalysisParameters();
        if (!store.needsDrain() && !parameters.needsDrain()) { parameters.shutdown(); closeWindow.run(); return; }
        drainingAnalysisResults = true;
        parameters.beginExit();
        var notice = new Alert(Alert.AlertType.INFORMATION, "Saving completed analysis results before exit…", ButtonType.CANCEL);
        notice.setHeaderText("Finishing result saves");
        if (stage != null) notice.initOwner(stage);
        notice.show();
        notice.setOnHidden(event -> {
            if (notice.getResult() == ButtonType.CANCEL) { store.resumeAfterCancelledExit(); parameters.resumeAfterCancelledExit(); }
        });
        Thread.ofVirtual().name("analysis-result-exit-drain").start(() -> {
            var outcome = store.drain(java.time.Duration.ofSeconds(30));
            com.daviddunn.retirementplanner.app.analysis.parameters.AnalysisParameterCoordinator.Drain parameterOutcome;
            try { parameterOutcome = parameters.drain(java.time.Duration.ofSeconds(30)); }
            catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); return; }
            boolean parametersSaved = parameterOutcome.complete() && parameterOutcome.failed() == 0;
            javafx.application.Platform.runLater(() -> {
                boolean cancelled = notice.getResult() == ButtonType.CANCEL;
                notice.setOnHidden(null); notice.close(); drainingAnalysisResults = false;
                if (outcome.safeToExit() && parametersSaved && !cancelled) { parameters.shutdown(); closeWindow.run(); return; }
                store.resumeAfterCancelledExit();
                parameters.resumeAfterCancelledExit();
                if (cancelled) return;
                var retry = new ButtonType("Retry result saves");
                var warning = new Alert(Alert.AlertType.WARNING,
                        "The application remains open because completed results or accepted parameters are not durably saved. Previous saved data was preserved.", retry, ButtonType.CANCEL);
                warning.setHeaderText("Analysis results could not be saved");
                if (stage != null) warning.initOwner(stage);
                if (warning.showAndWait().orElse(ButtonType.CANCEL) == retry) {
                    store.retryFailed(); parameters.retryFailed(); finishExitAfterResultWrites(closeWindow);
                }
            });
        });
    }
    private void showProjectionYearSummary(
            ProjectionYearDetailsRequest request) {

        Projection baseline = controller.getCurrentPlan().getBaseline() == null
                ? null : controller.getBaselineProjection();

        ProjectionYearDetailsDialog dialog = new ProjectionYearDetailsDialog(
                request,
                baseline == null ? List.of() : baseline.getYears(),
                baseline == null ? List.of()
                        : controller.getBaselineNonInvestableAssetProjections());
        dialog.show();
    }

    private void showBreakEvenAnalysis(com.daviddunn.retirementplanner.domain.breakeven.BreakEvenAnalysisResult result) {
        var context = controller.prepareBreakEvenContext(result);
        var dialog = new com.daviddunn.retirementplanner.ui.breakeven.BreakEvenAnalysisDialog(
                result, context, controller.prepareBreakEvenInsight(result));
        if (stage != null) dialog.initOwner(stage);
        dialog.showAndWait();
    }

    private void showBaselineDetails(com.daviddunn.retirementplanner.app.baseline.BaselineDetailsSession session) {
        var owner = controller.getCurrentPlan();
        var baseline = owner.getBaseline();
        var dialog = new com.daviddunn.retirementplanner.ui.baseline.BaselineDetailsDialog(session, controller);
        if (stage != null) dialog.initOwner(stage);
        var remove = controller.addSourcePlanRevisionListener(() -> {
            if (controller.getCurrentPlan() != owner || owner.getBaseline() != baseline) dialog.close();
        });
        try { dialog.showAndWait(); }
        finally { remove.run(); }
    }

    private boolean swappingProjections;
    private long swapUiEpoch;
    private boolean planOperationActive;
    private Runnable releaseSwapFeedback;
    private PlanOperationFeedback swapFeedback;
    private PlanOperationFeedback arkansasProgress;
    private ProjectionFailureWarning projectionFailureWarning;

    private void dismissArkansasProgress() {
        if (arkansasProgress == null) return;
        arkansasProgress.close();
        arkansasProgress = null;
    }

    private void dismissProjectionFailureWarning() {
        if (projectionFailureWarning == null) return;
        projectionFailureWarning.close();
        projectionFailureWarning = null;
    }

    private void runArkansasProjection() {
        runControlledTaxProjection(false);
    }

    private boolean prepareRothRollovers(RetirementPlan plan) {
        var owners = rothDestinationService.ownersRequiringRolloverDestination(plan);
        if (!RothDestinationCreationDialog.confirm(stage, owners, true)) {
            statusLabel.setText("A designated Roth employer plan rollover needs a survivor Roth IRA. Recalculate to create one.");
            return false;
        }
        if (rothDestinationService.applyRolloverDestinations(plan)) {
            controller.markModified();
            accountsView.load(plan);
            updateWindowTitle();
        }
        return true;
    }

    private void runControlledTaxProjection(boolean basic) {
        dismissArkansasProgress();
        dismissProjectionFailureWarning();
        boolean independent = controller.getCurrentPlan().getIndependentTaxPolicy() != null;
        boolean independentFederal = independent && controller.federalOnlyForFreshProjection();
        boolean independentDetailed = independent && !independentFederal && !basic;
        String name = independentDetailed ? "detailed state projection"
                : independentFederal ? "federal projection"
                : basic && independent ? "State Tax Estimator projection"
                : basic ? "Basic estimated projection" : "Arkansas projection";
        try {
            var plan = controller.getCurrentPlan();
            if (independentFederal) SpousalInheritanceAdmission.requireNoOpeningBeneficiaryObligation(plan);
            if (independent && !independentDetailed && !prepareRothRollovers(plan)) return;
            var feedback = new PlanOperationFeedback(stage, "Preparing " + name + "…");
            arkansasProgress = feedback;
            int totalYears = controller.getCurrentPlan().getPlanningAssumptions().getProjectionLengthYears();
            var run = independent ? controller.beginIndependentTaxProjection()
                    : basic ? controller.beginBasicProjection() : controller.beginArkansasProjection(completed -> javafx.application.Platform.runLater(() -> {
                if (arkansasProgress == feedback && controller.isArkansasProjectionRunning()) {
                    var message = "Arkansas projection running… " + completed + " of " + totalYears + " years completed.";
                    statusLabel.setText(message);
                    feedback.message(message);
                }
            }));
            Runnable cancel = () -> {
                controller.cancelControlledProjection();
                dismissArkansasProgress();
                statusLabel.setText(name + " cancelled.");
            };
            feedback.phase("Calculating " + name + "…", cancel);
            statusLabel.setText("Calculating " + name + "…");
            run.completion().whenComplete((ignored, failure) -> javafx.application.Platform.runLater(() -> {
                if (arkansasProgress != feedback) return;
                dismissArkansasProgress();
                ApplicationController.ControlledProjectionStatus outcome;
                try {
                    outcome = controller.finishControlledArkansasProjection(run);
                } catch (Exception error) {
                    if (independentDetailed) {
                        if (controller.canPresentControlledArkansasFailure(run)) presentDetailedFailure(error);
                    } else if (independentFederal) {
                        if (controller.canPresentControlledArkansasFailure(run)) presentFederalFailure(error);
                    } else if (basic) presentBasicWorkerFailure(error, run);
                    else presentArkansasProjectionFailure(error, run);
                    return;
                }
                switch (outcome) {
                    case ACCEPTED -> refreshProjectionViews(false, true);
                    case INSUFFICIENT_FUNDS -> {
                        projectionFundingNotice.setText(ProjectionFailureMessages.insufficientFundingMessage(
                                controller.getCurrentFundingFailure().orElseThrow()));
                        statusLabel.setText("Projection not completed: insufficient eligible funds.");
                    }
                    case OBSOLETE -> { }
                }
            }));
        } catch (Exception error) {
            dismissArkansasProgress();
            if (independentDetailed) presentDetailedFailure(error);
            else if (independentFederal) presentFederalFailure(error);
            else if (basic) {
                showEstimatorMessage(error.getMessage());
            } else presentArkansasProjectionFailure(error, null);
        }
    }

    private void presentDetailedFailure(Exception error) {
        if (ProjectionFailureMessages.isCancelled(error)) return;
        var cause = error instanceof java.util.concurrent.CompletionException && error.getCause() != null
                ? error.getCause() : error;
        String message = "Detailed state calculation unavailable. "
                + ProjectionFailureMessages.detailedReason(controller.getCurrentPlan(), cause)
                + (controller.getAcceptedProjectionSnapshot() == null ? "" : " Previous results retained.");
        projectionFundingNotice.setText(message);
        statusLabel.setText(message);
        resultsSummaryView.refreshProjectionActions();
    }

    private void presentFederalFailure(Exception error) {
        if (ProjectionFailureMessages.isCancelled(error)) return;
        var cause = error instanceof java.util.concurrent.CompletionException && error.getCause() != null
                ? error.getCause() : error;
        presentFederalFailure(ProjectionFailureMessages.federalEditFailure(controller.getCurrentPlan(), cause)
                .orElseGet(() -> cause.getMessage() == null ? "Review the federal projection inputs." : cause.getMessage()));
    }

    private void presentFederalFailure(String reason) {
        projectionFundingNotice.setText(reason);
        statusLabel.setText(controller.getAcceptedProjectionSnapshot() == null
                ? "Federal projection could not be completed."
                : "Federal projection refused. Previous projection retained under its original inputs and tax policy.");
        presentFederalRetirementRefusal("Projection Could Not Be Calculated", reason);
    }

    private void presentBasicWorkerFailure(Exception error, ApplicationController.ControlledProjectionRun run) {
        if (ProjectionFailureMessages.isCancelled(error) || stage == null || !stage.isShowing()
                || !controller.canPresentControlledArkansasFailure(run)) return;
        var owner = stage;
        boolean independent = controller.getCurrentPlan().getIndependentTaxPolicy() != null;
        statusLabel.setText(independent ? "State Tax Estimator projection could not be completed."
                : "Basic estimated projection could not be completed.");
        projectionFailureWarning = new ProjectionFailureWarning(owner,
                independent ? "State Tax Estimator Unavailable" : "Basic Estimated Projection Unavailable",
                ProjectionFailureMessages.medicareFailure(error)
                        .orElse("Review the plan inputs. Previous accepted results are retained."),
                () -> stage == owner && !drainingAnalysisResults && !planOperationActive && !swappingProjections
                        && controller.canPresentControlledArkansasFailure(run),
                () -> firstFocusable(workspaceViews.get(selectedWorkspaceId)));
        projectionFailureWarning.show();
    }

    private void presentArkansasProjectionFailure(Exception error, ApplicationController.ControlledProjectionRun run) {
        if (ProjectionFailureMessages.isCancelled(error)) return;
        System.getLogger(MainWindow.class.getName()).log(System.Logger.Level.WARNING, "Arkansas projection failed", error);
        if (ProjectionFailureMessages.arkansasFailure(error).isPresent()) {
            handleProjectionFailure(error);
            return;
        }

        boolean conditionalIncome = ProjectionFailureMessages.isArkansasConditionalIncomeRefusal(error);
        statusLabel.setText(conditionalIncome ? "Projection unavailable: Arkansas conditional income."
                : "Arkansas projection could not be completed.");
        if (controller.getAcceptedProjectionSnapshot() != null) {
            projectionFundingNotice.setText("Previous results retained. The projection for your current inputs was not completed.");
        }
        var owner = stage;
        if (owner == null || !owner.isShowing() || drainingAnalysisResults) return;
        var plan = controller.getCurrentPlan();
        long revision = controller.getSourcePlanRevision();
        dismissProjectionFailureWarning();
        projectionFailureWarning = new ProjectionFailureWarning(owner, ProjectionFailureMessages.medicareFailure(error)
                .orElse(conditionalIncome
                ? ProjectionFailureMessages.ARKANSAS_CONDITIONAL_INCOME
                : ProjectionFailureMessages.ARKANSAS_UNEXPECTED_FAILURE),
                () -> stage == owner && !drainingAnalysisResults && !planOperationActive && !swappingProjections
                        && controller.getCurrentPlan() == plan && controller.getSourcePlanRevision() == revision
                        && (run == null || controller.canPresentControlledArkansasFailure(run)),
                () -> firstFocusable(workspaceViews.get(selectedWorkspaceId)));
        projectionFailureWarning.show();
    }

    /** Preserve synchronous departure decisions while the nested FX event loop keeps repainting.
     * Only the detached worker runs expensive file work. No blocking Future.get on FX. */
    private <T> T awaitPlanFile(java.util.concurrent.CompletionStage<T> work, String message) {
        if (!javafx.application.Platform.isFxApplicationThread()) throw new IllegalStateException("FX owner required.");
        if (planOperationActive) throw new IllegalStateException("Another plan operation is in progress.");
        if (!controller.isArkansasProjectionRunning()) dismissArkansasProgress();
        dismissProjectionFailureWarning();
        planOperationActive = true;
        var feedback = new PlanOperationFeedback(stage, message);

        var top = root.getTop(); var center = root.getCenter();
        boolean topDisabled = top.isDisable(), centerDisabled = center.isDisable();
        top.setDisable(true); center.setDisable(true);
        Object loop = new Object();
        var completed = new java.util.concurrent.atomic.AtomicReference<T>();
        var failed = new java.util.concurrent.atomic.AtomicReference<Throwable>();
        try {
            work.whenComplete((value, failure) -> javafx.application.Platform.runLater(() -> {
                completed.set(value); failed.set(failure);
                javafx.application.Platform.exitNestedEventLoop(loop, null);
            }));
            javafx.application.Platform.enterNestedEventLoop(loop);
            if (failed.get() != null) throw new java.util.concurrent.CompletionException(failed.get());
            return completed.get();
        } finally {
            feedback.close();
            top.setDisable(topDisabled); center.setDisable(centerDisabled); planOperationActive = false;
        }
    }

    private void swapCurrentAndBaseline() {
        if (swappingProjections || planOperationActive) return;
        ++swapUiEpoch;
        var owner = controller.getCurrentPlan();
        String reason = controller.projectionSwapUnavailableReason();
        // Saving drafts currently applies inputs and can project. Never invoke that route from swapping.
        if (householdView.isDirty() || assumptionsView.isDirty() || rothConversionView.isDirty())
            reason = "Apply or cancel pending input edits, then run and accept a matching projection before swapping. No calculation was started.";
        if (!reason.isEmpty()) { showSwapNotice(reason); return; }
        var roles = owner.getProjectionState();
        if (roles.current().id().equals(roles.baseline().id())) {
            showSwapNotice("Current and baseline already refer to the same original projection. Nothing was changed."); return;
        }
        if (controller.isModified()) {
            if (!controller.hasCurrentFile()) { showSwapNotice("Save this plan explicitly before swapping. Save As is not performed by the swap command."); return; }
            var save = new ButtonType("Save and Continue", ButtonBar.ButtonData.OK_DONE);
            var confirmation = new Alert(Alert.AlertType.CONFIRMATION,
                    "The former baseline becomes the editable current plan; the former current becomes the baseline. No calculation runs. Save the current plan before continuing?",
                    save, ButtonType.CANCEL);
            confirmation.setTitle("Save Before Swapping Projections?");
            confirmation.setHeaderText("Save Before Swapping Projections?");
            if (stage != null) confirmation.initOwner(stage);
            if (confirmation.showAndWait().orElse(ButtonType.CANCEL) != save) return;
            if (controller.getCurrentPlan() != owner || owner.getProjectionState() != roles
                    || !controller.projectionSwapUnavailableReason().isEmpty()) {
                showSwapNotice("The plan or projection changed while confirmation was open. Nothing was swapped."); return;
            }
            swappingProjections = true;
            runSwapBackground(controller.saveBeforeProjectionSwap(), owner, false, saved -> {
                controller.finishProjectionSwapSave(saved);
                prepareProjectionSwap(owner);
            });
        } else {
            swappingProjections = true;
            prepareProjectionSwap(owner);
        }
    }

    private void prepareProjectionSwap(RetirementPlan owner) {
        dismissProjectionFailureWarning();
        runSwapBackground(controller.prepareProjectionSwap(), owner, true, prepared -> {
            boolean changed = controller.commitProjectionSwap(prepared);
            if (changed) loadCurrentPlan(false); // Accepted caches only; no invalidate/reproject path.
            statusLabel.setText(changed ? controller.getProjectionSnapshotNotice() : "Both roles already identify the same projection. Nothing changed.");
            updateWindowTitle();
            swappingProjections = false;
        });
    }

    private <T> void runSwapBackground(java.util.concurrent.CompletionStage<T> work, RetirementPlan owner,
            boolean canCancelPreparation, java.util.function.Consumer<T> success) {
        long operation = swapUiEpoch;
        if (releaseSwapFeedback == null) {
            planOperationActive = true;
            var feedback = new PlanOperationFeedback(stage, "Preparing projection swap…");
            swapFeedback = feedback;

            var top = root.getTop(); var center = root.getCenter();
            boolean topDisabled = top.isDisable(), centerDisabled = center.isDisable();
            top.setDisable(true); center.setDisable(true);
            releaseSwapFeedback = () -> {
                feedback.close();
                top.setDisable(topDisabled); center.setDisable(centerDisabled); planOperationActive = false;
            };
        }
        swapFeedback.phase(canCancelPreparation ? "Preparing projection swap…" : "Saving retirement plan before swap…",
                canCancelPreparation ? () -> {
                    ++swapUiEpoch; controller.cancelProjectionSwap(); swappingProjections = false; finishSwapFeedback();
                    statusLabel.setText("Projection swap canceled. Original roles were retained.");
                } : null);
        work.whenComplete((value, failure) -> javafx.application.Platform.runLater(() -> {
            if (operation != swapUiEpoch) return; // Never release or cancel a newer request's feedback/generation.
            if (controller.getCurrentPlan() != owner || stage != null && !stage.isShowing()) {
                controller.cancelProjectionSwap(); swappingProjections = false; finishSwapFeedback(); return;
            }
            try {
                if (failure != null) throw new java.util.concurrent.CompletionException(failure);
                success.accept(value);
            } catch (RuntimeException rejected) {
                controller.cancelProjectionSwap(); swappingProjections = false;
                finishSwapFeedback();
                showSwapNotice("Projection swap could not be completed. Original roles were retained. Review persistence and projection readiness before retrying.");
            } finally {
                if (!swappingProjections) finishSwapFeedback();
            }
        }));
    }

    private void finishSwapFeedback() {
        if (releaseSwapFeedback != null) { var release = releaseSwapFeedback; releaseSwapFeedback = null; swapFeedback = null; release.run(); }
    }

    private void showSwapNotice(String text) {
        var notice = new Alert(Alert.AlertType.INFORMATION, text, ButtonType.OK);
        notice.setTitle("Swap Current and Baseline"); notice.setHeaderText("Projection swap");
        if (stage != null) notice.initOwner(stage);
        notice.showAndWait();
    }
    private void refreshProjectionViews() {

        refreshProjectionViews(true);
    }

    private void refreshProjectionViews(boolean runProjection) {
        refreshProjectionViews(runProjection, false);
    }

    private void refreshProjectionViews(boolean runProjection, boolean restored) {
        refreshProjectionViews(runProjection, restored, false);
    }

    private void refreshProjectionViews(boolean runProjection, boolean restored, boolean preparedStartup) {
        if (runProjection && !restored && !preparedStartup && assumptionsView.planningModeView().reviewRequired()) {
            statusLabel.setText("Review Tax Configuration before the first calculation.");
            return;
        }
        if (runProjection && !restored && !preparedStartup) dismissProjectionFailureWarning();
        var pensions = pensionsToReview(controller.getCurrentPlan());
        projectionPensionNotice.update(pensions);

        if (runProjection && !restored && !preparedStartup && controller.selectsFreshBasicEstimate()) {
            controller.invalidateProjection();
            dismissArkansasProgress();
            assumptionsView.refresh(controller.getCurrentPlan());
            resultsSummaryView.refreshProjectionActions();
            showBasicReadinessNotice();
            return;
        }

        if (runProjection && !restored && !preparedStartup
                && controller.usesControlledArkansasProjection()
                && controller.isCurrentPlanReadyForProjection()) {
            assumptionsView.refresh(controller.getCurrentPlan());
            resultsSummaryView.refreshProjectionActions();
            projectionFundingNotice.setText("");
            runArkansasProjection();
            return;
        }

        resultsView.setBreakEvenAnalysis(null);
        resultsSummaryView.setBreakEvenAnalysis(null);

        boolean federalOnly = controller.federalOnlyForFreshProjection();
        boolean independentFederal = federalOnly && controller.getCurrentPlan().getIndependentTaxPolicy() != null;
        if (!restored && !preparedStartup && !(federalOnly && runProjection)) controller.invalidateProjection();
        projectionFundingNotice.setText("");

        boolean evaluatingCurrent = runProjection && !restored && !preparedStartup;
        try {
            if (evaluatingCurrent && federalOnly) {
                var plan = controller.getCurrentPlan();
                rothConversionView.refresh(plan);
                resultsSummaryView.refreshRothEditor(plan);
                if (!independentFederal && !prepareRothRollovers(plan)) return;
                if (independentFederal && controller.isCurrentPlanReadyForProjection()) {
                    runControlledTaxProjection(false);
                    return;
                }
                if (independentFederal) controller.invalidateProjection();
            }
            boolean displayDetailedHistory = evaluatingCurrent && !federalOnly
                    && controller.getCurrentPlan().getIndependentTaxPolicy() != null;
            Projection projection = restored || preparedStartup || displayDetailedHistory ? controller.peekCurrentProjection()
                    : !runProjection ? null
                    : federalOnly && !independentFederal ? controller.recalculateLegacyFederalProjection()
                    : controller.getCurrentProjection();
            evaluatingCurrent = false;
            var retainedFundingFailure = controller.getCurrentFundingFailure();
            if (projection == null && retainedFundingFailure.isPresent() && controller.getAcceptedProjectionSnapshot() != null
                    && (federalOnly
                    || com.daviddunn.retirementplanner.domain.projection.ProjectionEngine.requestsAppliedSpousalIraRmd(controller.getCurrentPlan()))) {
                projectionFundingNotice.setText(ProjectionFailureMessages.insufficientFundingMessage(retainedFundingFailure.orElseThrow()));
                statusLabel.setText("Projection not completed. Previous accepted result retained.");
                assumptionsView.refresh(controller.getCurrentPlan());
                return;
            }

            ProjectionSummary summary =
                    (runProjection || (restored || preparedStartup) && projection != null) ? controller.getCurrentProjectionSummary() : null;

            dashboardView.load(summary);
            portfolioChartView.load(projection);
            projectionYearView.load(projection);
            resultsView.load(
                    projection,
                    (runProjection || (restored || preparedStartup) && projection != null) ? controller.getCurrentNonInvestableAssetProjections() : List.of(),
                    projection != null && projection == controller.peekCurrentProjection() ? controller.getAcceptedProjectionSnapshot() : null);
            assumptionsView.refresh(
                    controller.getCurrentPlan());

            resultsSummaryView.load(
                    controller.getCurrentPlan(),
                    projection,
                    (runProjection || (restored || preparedStartup) && projection != null) ? controller.getCurrentNonInvestableAssetProjections() : List.of());

            var breakEven = controller.getCachedBreakEvenAnalysis();
            resultsView.setBreakEvenAnalysis(breakEven);
            resultsSummaryView.setBreakEvenAnalysis(breakEven);

            var funding = controller.getCurrentFundingFailure();
            funding.ifPresent(failure -> projectionFundingNotice.setText(
                    ProjectionFailureMessages.insufficientFundingMessage(failure)));
            statusLabel.setText(funding.isPresent() ? "Projection not completed: insufficient eligible funds."
                    : projection == null
                            ? !pensions.isEmpty() && !runProjection
                                    ? "Review the pension classifications or select Recalculate Projection to continue."
                                    : "Complete the required plan information to run a projection."
                            : "Projection updated.");
            if (projection == null && controller.selectsFreshBasicEstimate()
                    && controller.getProjectionRestoration().toCompletableFuture().isDone()) {
                showBasicReadinessNotice();
            }
            if (restored || displayDetailedHistory && projection != null)
                statusLabel.setText(controller.getProjectionSnapshotNotice());
            if (selectedWorkspaceId.equals("account-projection-ledger")) accountProjectionLedgerView.refreshProjections();
        }
        catch (Exception ex) {
            // A broken rollover link can refuse during setup, before the legacy engine
            // invalidates its cache. Keep the accepted history separate from the live accounts.
            if (evaluatingCurrent && federalOnly && !independentFederal
                    && ex instanceof SpousalIraRmdUnavailable refusal
                    && refusal.reason() == SpousalIraRmdUnavailable.Reason.UNSUPPORTED_POLICY_OR_ACCOUNT) {
                controller.invalidateProjection();
            }
            assumptionsView.refresh(controller.getCurrentPlan());
            handleProjectionFailure(ex, evaluatingCurrent && !pensions.isEmpty() && AlabamaPensionPreflight.explainsFailure(ex));
        }
    }

    private List<Pension> pensionsToReview(RetirementPlan plan) {
        return (plan.getIndependentTaxPolicy() != null || controller.stateLocalIncomeTaxesEnabled())
                && !controller.federalOnlyForFreshProjection()
                && !controller.selectsFreshBasicEstimate()
                ? AlabamaPensionPreflight.pensionsToReview(plan.getHousehold(), plan.getPlanningAssumptions())
                : List.of();
    }

    private void showBasicReadinessNotice() {
        showEstimatorMessage(controller.basicProjectionReadinessNotice());
    }

    private void showEstimatorMessage(String message) {
        if (controller.getCurrentPlan().getIndependentTaxPolicy() != null && message != null) {
            message = message.replace("Basic state-tax assumptions", "State Tax Estimator assumptions")
                    .replace("Basic estimated projection", "State Tax Estimator projection");
        }
        projectionFundingNotice.setText(message);
        statusLabel.setText(message);
    }

    public void setStage(Stage stage) {

        this.stage = stage;
        com.daviddunn.retirementplanner.ui.pdf.PdfExportDirectoryContext.attach(
                stage, controller.getSettingsService());
        stage.setOnHidden(event -> {
            controller.cancelControlledProjection();
            dismissArkansasProgress();
            dismissProjectionFailureWarning();
            closeYearlyDetailsWindow();
        });
        stage.setOnCloseRequest(event -> {
            if (planOperationActive || swappingProjections) {
                event.consume();
            } else if (!confirmPlanDeparture()) {
                event.consume();
            } else {
                controller.cancelControlledProjection();
                dismissArkansasProgress();
                if (controller.getAnalysisResults().needsDrain()) {
                    event.consume();
                    finishExitAfterResultWrites(stage::hide);
                }
            }
        });

        updateWindowTitle();
    }

    private void showYearlyProjectionDetails() {
        if (stage == null || resultsView.getTable().getItems().isEmpty()) return;
        if (yearlyDetailsStage == null) {
            yearlyDetailsStage = new Stage();
            yearlyDetailsStage.initOwner(stage);
            yearlyDetailsStage.initModality(javafx.stage.Modality.NONE);
            yearlyDetailsStage.setTitle(branding.productName() + " — Yearly Projection Details");
            var bounds = Screen.getScreensForRectangle(stage.getX(), stage.getY(),
                    Math.max(1, stage.getWidth()), Math.max(1, stage.getHeight()))
                    .stream().findFirst().orElse(Screen.getPrimary()).getVisualBounds();
            double usableWidth = Math.max(320, bounds.getWidth() - 32);
            double usableHeight = Math.max(300, bounds.getHeight() - 80);
            yearlyDetailsStage.setMinWidth(Math.min(760, usableWidth));
            yearlyDetailsStage.setMinHeight(Math.min(500, usableHeight));
            yearlyDetailsStage.setWidth(Math.min(1450, usableWidth));
            yearlyDetailsStage.setHeight(Math.min(850, usableHeight));
            yearlyDetailsStage.setX(bounds.getMinX() + Math.max(0, (bounds.getWidth() - yearlyDetailsStage.getWidth()) / 2));
            yearlyDetailsStage.setY(bounds.getMinY() + Math.max(0, (bounds.getHeight() - yearlyDetailsStage.getHeight()) / 2));
            Scene detailsScene = new Scene(resultsView);
            com.daviddunn.retirementplanner.ui.settings.ApplicationThemeManager.prepare(detailsScene);
            yearlyDetailsStage.setScene(detailsScene);
        }
        if (!yearlyDetailsStage.isShowing()) yearlyDetailsStage.show();
        yearlyDetailsStage.toFront();
        yearlyDetailsStage.requestFocus();
    }

    private void closeYearlyDetailsWindow() {
        if (yearlyDetailsStage != null && yearlyDetailsStage.isShowing()) {
            yearlyDetailsStage.hide();
        }
    }


    private void updateWindowTitle() {

        if (stage == null) {
            return;
        }

        StringBuilder title =
                new StringBuilder(branding.applicationTitle());

        title.append(" - ");

        if (controller.hasCurrentFile()) {

            title.append(
                    controller.getCurrentFile()
                            .getFileName());
        }
        else {

            title.append("Untitled");
        }

        if (controller.isModified()) {

            title.append(" *");
        }

        stage.setTitle(
                title.toString());
    }

    private void onNew() {
        if (planOperationActive || swappingProjections) return;

        new com.daviddunn.retirementplanner.ui.wizard.NewRetirementPlanWizard(stage, controller.getSettingsService().snapshot().getDefaultFinancialCalculationMode(),
                controller.stateLocalIncomeTaxesEnabled())
                .showAndWait().ifPresent(plan -> {
                    // Opening/canceling the wizard must preserve even unapplied tab edits.
                    if (!confirmPlanDeparture()) {
                        return;
                    }
                    controller.newUserPlan(plan);
                    loadCurrentPlan(false);
                    assumptionsView.planningModeView().requireReview();
                    selectWorkspace("planning-mode");
                    statusLabel.setText("New plan. Review Tax Configuration before the first calculation.");
                });
    }

    private void refreshAllViews() {

        RetirementPlan plan =
                controller.getCurrentPlan();

        householdView.refresh(plan);
        accountsView.load(plan);
        incomeSourcesView.load(plan);
        expensesView.load(plan);
        assumptionsView.refresh(plan);
        rothConversionView.refresh(plan);

        refreshProjectionViews();

        updateWindowTitle();
    }

    private void onPlanChanged() {

        controller.markModified();

        refreshProjectionViews();

        updateWindowTitle();
    }

    /** Shared transactional Apply boundary for both Roth conversion configuration surfaces. */
    private boolean applyRothConversionRequest(RothConversionRequest request) {
        RetirementPlan plan = controller.getCurrentPlan();
        if (plan == null) {
            return false;
        }
        try {
            boolean federalOnly = controller.federalOnlyForFreshProjection();
            var requiredOwners = rothDestinationService.ownersRequiringDestination(plan, request, federalOnly);
            if (!requiredOwners.isEmpty()
                    && !RothDestinationCreationDialog.confirm(stage, requiredOwners)) {
                return false;
            }
            var result = rothDestinationService.apply(plan, request, federalOnly);
            if (result.changed()) {
                controller.markModified();
                if (collectingViewEdits) {
                    controller.invalidateProjection();
                    updateWindowTitle();
                } else {
                    refreshAllViews();
                }
            }
            return true;
        } catch (RuntimeException failure) {
            String message = failure.getMessage() == null
                    ? "Roth conversion changes could not be applied."
                    : failure.getMessage();
            statusLabel.setText(message);
            Alert alert = new Alert(Alert.AlertType.ERROR, message, ButtonType.OK);
            alert.setTitle("Roth Conversion");
            alert.setHeaderText("The conversion settings were not changed.");
            if (stage != null) alert.initOwner(stage);
            alert.showAndWait();
            return false;
        }
    }

    private void onExpenseChanged() {
        boolean retain = controller.currentProjectionDeterministicallyApplicable();
        controller.markModified(); // Always advance execution guards, including simulation-only edits.
        if (retain) {
            resultsSummaryView.refreshProjectionActions();
            statusLabel.setText("Expense assumptions updated. Accepted deterministic results are unchanged.");
        } else refreshProjectionViews();
        updateWindowTitle();
    }

    private void showOpeningRmdDialog() {

        OpeningRmdDialog dialog =
                new OpeningRmdDialog(
                        controller.getCurrentPlan());

        dialog.showAndWait().ifPresent(saved -> {
            controller.markModified();
            statusLabel.setText("Opening RMD information updated.");
            refreshAllViews();
        });
    }

    private void handleProjectionFailure(
            Exception exception) {
        handleProjectionFailure(exception, false);
    }

    private void presentFederalRetirementRefusal(String title, String reason) {
        var retained = controller.getAcceptedProjectionSnapshot();
        if (retained != null) resultsSummaryView.markProjectionRetained();
        var owner = stage;
        if (owner == null || !owner.isShowing() || drainingAnalysisResults) return;
        var plan = controller.getCurrentPlan();
        long revision = controller.getSourcePlanRevision();
        String message = reason + (retained == null ? ""
                : "\n\nThe previous successful projection is retained under its original inputs and tax policy.");
        dismissProjectionFailureWarning();
        projectionFailureWarning = new ProjectionFailureWarning(owner, title, message,
                () -> stage == owner && !drainingAnalysisResults && controller.getCurrentPlan() == plan
                        && controller.getSourcePlanRevision() == revision
                        && controller.getAcceptedProjectionSnapshot() == retained,
                () -> firstFocusable(workspaceViews.get(selectedWorkspaceId)));
        projectionFailureWarning.show();
    }

    private void handleProjectionFailure(Exception exception, boolean detectedPensionFailure) {
        if (controller.federalOnlyForFreshProjection()) {
            var guidance = ProjectionFailureMessages.federalEditFailure(controller.getCurrentPlan(), exception);
            if (guidance.isPresent()) {
                if (ProjectionFailureMessages.isOpeningRmdValidation(exception) && stage != null && stage.isShowing()) {
                    if (controller.getAcceptedProjectionSnapshot() != null) resultsSummaryView.markProjectionRetained();
                    requestOpeningRmdCorrection(guidance.get());
                } else {
                    presentFederalFailure(guidance.get());
                }
                return;
            }
        }
        var medicare = ProjectionFailureMessages.medicareFailure(exception);
        if (medicare.isPresent()) {
            projectionFundingNotice.setText(medicare.get());
            statusLabel.setText(medicare.get());
            presentFederalRetirementRefusal("Medicare Projection Unavailable", medicare.get());
            return;
        }
        if (exception instanceof ApplicationController.BasicProjectionUnavailable) {
            projectionFundingNotice.setText(exception.getMessage());
            statusLabel.setText(exception.getMessage());
            return;
        }
        var arkansas = ProjectionFailureMessages.arkansasFailure(exception);
        if (arkansas.isPresent()) {
            var failure = arkansas.orElseThrow();
            var choices = failure.pensionsToReview().stream()
                    .filter(review -> controller.resolveArkansasPensionReview(failure, review).isPresent()).toList();
            var warning = new ArkansasProjectionWarning(stage, failure, choices);
            statusLabel.setText("Projection unavailable: Arkansas state income tax could not be estimated for " + failure.year() + ".");
            warning.dialog().showAndWait().flatMap(warning::selectedReview)
                    .flatMap(review -> controller.resolveArkansasPensionReview(failure, review))
                    .ifPresent(pension -> {
                        reviewPension(pension);
                        incomeSourcesView.editSelectedPension(pension, () -> {
                            controller.markModified();
                            updateWindowTitle();
                            refreshProjectionViews();
                        });
                    });
            return;
        }
        if (ProjectionFailureMessages.isArkansasConditionalIncomeRefusal(exception)) {
            presentArkansasProjectionFailure(exception, null);
            return;
        }
        if (exception instanceof SpousalIraRmdUnavailable refusal) {
            projectionFundingNotice.setText(exception.getMessage());
            statusLabel.setText(exception.getMessage());
            if (controller.federalOnlyForFreshProjection()) {
                presentFederalRetirementRefusal(refusal.reason()
                                == SpousalIraRmdUnavailable.Reason.ROTH_CONVERSION_SCHEDULE_REQUIRED
                        ? "Roth Conversion Schedule Required" : "Projection Could Not Be Calculated", refusal.getMessage());
            }
            if (selectedWorkspaceId.equals("account-projection-ledger")) accountProjectionLedgerView.refreshProjections();
            return;
        }
        if (exception instanceof java.util.concurrent.CancellationException) {
            statusLabel.setText("Projection canceled. Previous accepted result retained when available.");
            return;
        }
        resultsView.load(null, List.of());
        resultsSummaryView.setYearlyDetailsAvailable(false);
        if (exception instanceof com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitAdmission.UnsupportedExecutionException) {
            String message = exception.getMessage();
            projectionFundingNotice.setText(message);
            statusLabel.setText(message);
            return;
        }

        if (detectedPensionFailure) {
            statusLabel.setText("State Tax Unavailable. Alabama could not estimate tax without a pension classification.");
            return;
        }

        var unavailableMessage = ProjectionFailureMessages.stateTaxUnavailableMessage(exception);
        if (unavailableMessage.isPresent()) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("State Tax Unavailable");
            alert.setHeaderText("State income tax could not be estimated.");
            alert.setContentText(unavailableMessage.orElseThrow());
            alert.showAndWait();
            statusLabel.setText("Projection unavailable: state income tax could not be estimated.");
            return;
        }

        if (ProjectionFailureMessages.isOpeningRmdValidation(exception)) {
            requestOpeningRmdCorrection(exception.getMessage());
            return;
        }

        /*
         * There is no application logging facility yet. Preserve the
         * existing developer-observable stack trace while keeping the
         * user-facing failure concise and non-technical.
         */
        exception.printStackTrace();

        Alert alert = new Alert(Alert.AlertType.ERROR);
        alert.setTitle("Projection Unavailable");
        alert.setHeaderText("The projection could not be completed.");
        alert.setContentText(
                ProjectionFailureMessages.unexpectedProjectionFailureMessage());
        alert.showAndWait();

        statusLabel.setText("Projection could not be completed.");
    }
    private void requestOpeningRmdCorrection(String message) {
        statusLabel.setText("Opening RMD information needs review.");
        var enter = new ButtonType("Enter Opening RMD Information");
        var alert = new Alert(Alert.AlertType.WARNING, message, ButtonType.CANCEL, enter);
        alert.setTitle("Opening RMD Information Required");
        alert.setHeaderText("Review opening RMD information.");
        if (alert.showAndWait().orElse(ButtonType.CANCEL) == enter) showOpeningRmdDialog();
    }

    private void onSaveCurrentAsBaseline() {
        if (planOperationActive || swappingProjections) return;

        if (!controller.currentProjectionInputsMatch()) {
            new Alert(Alert.AlertType.INFORMATION,
                    "Run and accept a projection matching the current inputs before capturing a baseline. No calculation was started.").showAndWait();
            return;
        }

        RetirementPlan plan =
                controller.getCurrentPlan();

        if (plan.getBaseline() != null) {

            Alert alert =
                    new Alert(
                            Alert.AlertType.CONFIRMATION);

            alert.setTitle(
                    "Replace Existing Baseline");

            alert.setHeaderText(
                    "Replace Existing Baseline?");

            alert.setContentText(
                    "An existing baseline is already "
                            + "saved for this plan.\n\n"
                            + "Saving the current projection "
                            + "will replace it. "
                            + "The existing baseline cannot "
                            + "be recovered.");

            ButtonType replaceButton =
                    new ButtonType(
                            "Replace Baseline");

            alert.getButtonTypes().setAll(
                    ButtonType.CANCEL,
                    replaceButton);

            alert.showAndWait();

            if (alert.getResult()
                    != replaceButton) {

                return;
            }
        }

        controller.saveCurrentAsBaseline(
                "Baseline");

        refreshProjectionViews(false, true);
        statusLabel.setText("Original accepted projection captured as baseline. Save the plan to retain it across restarts.");

        updateWindowTitle();

        statusLabel.setText(
                "Current projection saved as baseline.");
    }
}
