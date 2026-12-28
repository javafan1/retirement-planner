package com.daviddunn.retirementplanner.ui.views;

import com.daviddunn.retirementplanner.app.projection.*;
import com.daviddunn.retirementplanner.app.socialsecurity.results.*;
import com.daviddunn.retirementplanner.application.settings.ApplicationTheme;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.*;
import com.daviddunn.retirementplanner.domain.tax.*;
import com.daviddunn.retirementplanner.persistence.*;
import com.daviddunn.retirementplanner.ui.MainWindow;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import com.daviddunn.retirementplanner.ui.settings.ApplicationThemeManager;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;

import static com.daviddunn.retirementplanner.ui.views.CalculationModeUiTest.fx;
import static org.junit.jupiter.api.Assertions.*;

class PlanningModeViewTest {
    @TempDir Path directory;
    private final JsonRetirementPlanRepository repository = new JsonRetirementPlanRepository();

    @BeforeAll static void start() throws Exception {
        AssumptionsViewTest.startFx();
        Files.createDirectories(Path.of("target/ui-mode-a/previews"));
    }

    @SuppressWarnings("unchecked")
    private static ComboBox<String> treatment(PlanningModeView editor) {
        return (ComboBox<String>) editor.lookup("#state-tax-treatment");
    }

    @ParameterizedTest
    @ValueSource(strings = {"basic-off", "estimator", "advanced-off", "detailed", "positive", "refusal"})
    void savedFinancialInputsAndAnnualEvidenceSurviveModeRoundTrip(String scenario) throws Exception {
        var plan = switch (scenario) {
            case "estimator" -> BasicEstimatedLiveProjectionTest.plan();
            case "positive" -> BoundedNiitProjectionTest.positiveNiitFixture();
            case "refusal" -> MixedFederalRestorationTest.reportedMichigan(false);
            case "detailed" -> {
                var fixture = BoundedNiitProjectionTest.fixture(AccountType.CHECKING, "0", "0", true);
                fixture.setPlanningAssumptions(fixture.getPlanningAssumptions().withStateTaxAssumptions(
                        StateTaxAssumptions.simplified(StateTaxJurisdiction.AZ)));
                yield fixture;
            }
            default -> MixedFederalRestorationTest.mixed(true, false);
        };
        if (scenario.equals("basic-off")) plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        var file = directory.resolve("source.json");
        repository.save(plan, file);
        var original = repository.load(file);
        var working = repository.load(file);
        boolean enabled = List.of("estimator", "detailed", "refusal").contains(scenario);
        var preference = new AtomicBoolean(enabled);
        var expected = evidence(original, enabled);
        fx(() -> {
            var view = new AssumptionsView();
            view.configureTaxPreference(preference::get, preference::set);
            view.load(working);
            var editor = view.planningModeView();
            new Scene(editor).getRoot().applyCss();
            assertNull(view.lookup("#state-of-residence"));
            assertNull(view.lookup("#basic-state-estimator"));
            assertNull(view.lookup("#mode-basic"));
            boolean basic = original.getFinancialCalculationMode() == FinancialCalculationMode.BASIC;
            var dropdown = treatment(editor);
            assertEquals(List.of("State Taxes OFF", basic ? "Basic State Estimator" : "Detailed State Calculations"),
                    dropdown.getItems());
            assertEquals(enabled, editor.enabled());
            assertEquals(enabled && basic, editor.lookup("#basic-state-estimator").isVisible());
            assertEquals(enabled && !basic, editor.lookup("#detailed-state-settings").isVisible());
            var residence = (ComboBox<?>) editor.lookup("#state-of-residence");
            assertFalse(editor.lookup("#federal-niit").isVisible());
            var savedState = residence.getValue();
            dropdown.getSelectionModel().select(enabled ? 0 : 1);
            assertEquals(savedState, residence.getValue());
            assertFalse(residence.isDisabled());
            view.cancelChanges();
            assertEquals(enabled, editor.enabled());
            for (boolean toBasic : new boolean[]{!basic, basic}) {
                ((RadioButton) editor.lookup(toBasic ? "#mode-basic" : "#mode-advanced")).fire();
                assertEquals(enabled, editor.enabled());
                assertTrue(view.isDirty());
                assertTrue(view.applyChanges());
                assertEquals(toBasic, working.getFinancialCalculationMode() == FinancialCalculationMode.BASIC);
                assertEquals(savedState, residence.getValue());
            }
            return null;
        });
        var saved = directory.resolve("saved.json");
        repository.save(working, saved);
        var reopened = repository.load(saved);
        assertEquals(CompleteProjectionSnapshot.freeze(original), CompleteProjectionSnapshot.freeze(reopened));
        assertEquals(original.getBasicStateTaxEstimatorAssumptions(), reopened.getBasicStateTaxEstimatorAssumptions());
        assertEquals(expected, evidence(reopened, preference.get()));
    }

    private Object evidence(RetirementPlan plan, boolean enabled) throws Exception {
        if (enabled && plan.getFinancialCalculationMode() == FinancialCalculationMode.BASIC) {
            var inputs = BasicEstimatedProjectionInputs.freeze(plan);
            var result = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute());
            return List.of(inputs.digest(), RetainedProjectionSnapshot.captureBasicEstimated(result.projection()));
        }
        var controller = controller();
        try {
            controller.getSettingsService().saveStateLocalIncomeTaxesEnabled(enabled).toCompletableFuture().get();
            controller.newPlan(plan);
            try {
                assertNotNull(controller.getCurrentProjection());
            } catch (com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable refusal) {
                assertTrue(refusal.getMessage().contains("2033"));
                return List.of(refusal.reason(), refusal.detail());
            }
            var snapshot = controller.getAcceptedProjectionSnapshot();
            return List.of(snapshot.version(), snapshot.inputDigest(), snapshot.annual());
        } finally {
            CalculationModeUiTest.stop(controller);
        }
    }

    private ApplicationController controller() {
        return new ApplicationController(repository, new JsonApplicationSettingsRepository(directory.resolve("settings.json")),
                new AnalysisResultStore(new JsonAnalysisSnapshotRepository(directory.resolve("analysis"))));
    }

    @Test void invalidResidenceCannotCommitPendingPreferenceOrChangeMichigan() throws Exception {
        var plan = MixedFederalRestorationTest.reportedMichigan(false);
        var saved = new AtomicBoolean(true);
        fx(() -> {
            var view = new AssumptionsView();
            view.configureTaxPreference(saved::get, saved::set);
            view.load(plan);
            var editor = view.planningModeView();
            new Scene(editor).getRoot().applyCss();
            var residence = (ComboBox<?>) editor.lookup("#state-of-residence");
            treatment(editor).getSelectionModel().select(0);
            assertEquals(StateTaxJurisdiction.MI, residence.getValue());
            residence.setValue(null);
            assertFalse(view.applyChanges());
            assertTrue(saved.get());
            view.cancelChanges();
            assertEquals(StateTaxJurisdiction.MI, residence.getValue());
            assertTrue(editor.enabled());
            return null;
        });
    }

    @Test void independentPoliciesRemainAuthoritativeAcrossPlansAndPreferenceChanges() throws Exception {
        var controller = controller();
        try {
            var view = fx(AssumptionsView::new);
            fx(() -> {
                new Scene(view.planningModeView()).getRoot().applyCss();
                view.configureTaxPreference(controller::stateLocalIncomeTaxesEnabled,
                        on -> controller.getSettingsService().saveStateLocalIncomeTaxesEnabled(on).toCompletableFuture().join());
                return null;
            });
            for (var state : StateIncomeTaxMode.values()) {
                for (var niit : NiitCalculationMode.values()) {
                    var plan = IndependentTaxProjectionTest.pensionPlan(true);
                    var policy = new IndependentPlanTaxPolicy(1, new TaxCalculationOptions(state, niit));
                    plan.setIndependentTaxPolicy(policy);
                    var path = directory.resolve(state.name() + niit.name() + ".json");
                    repository.save(plan, path);
                    var loaded = repository.load(path);
                    var before = CompleteProjectionSnapshot.freeze(loaded);
                    boolean enabled = controller.stateLocalIncomeTaxesEnabled();
                    fx(() -> {
                        view.load(loaded);
                        var editor = view.planningModeView();
                        assertTrue(editor.lookup("#mode-basic").isDisabled());
                        var text = ((Label) editor.lookup("#selected-configuration")).getText();
                        assertTrue(text.contains("Federal NIIT    " + niit));
                        assertTrue(text.contains("State Tax Method"));
                        assertFalse(text.contains("Basic") || text.contains("Advanced"));
                        var choice = (ComboBox<?>) editor.lookup("#federal-niit");
                        assertEquals(state != StateIncomeTaxMode.FIFTY_STATES, choice.isVisible());
                        assertEquals(state == StateIncomeTaxMode.FIFTY_STATES, choice.isDisabled());
                        if (!choice.isDisabled()) assertEquals(niit, choice.getValue());
                        assertTrue(text.contains("Michigan"));
                        assertTrue(text.contains(switch (state) {
                            case OFF -> "State Taxes OFF";
                            case ESTIMATOR -> "State Tax Estimator";
                            case FIFTY_STATES -> "Detailed State Calculations";
                        }));
                        treatment(editor).getSelectionModel().select(enabled ? 0 : 1);
                        view.cancelChanges();
                        assertEquals(enabled, controller.stateLocalIncomeTaxesEnabled());
                        treatment(editor).getSelectionModel().select(enabled ? 0 : 1);
                        assertTrue(view.applyChanges());
                        assertEquals(!enabled, controller.stateLocalIncomeTaxesEnabled());
                        assertEquals(policy, loaded.getIndependentTaxPolicy());
                        return null;
                    });
                    repository.save(loaded, path);
                    var reopened = repository.load(path);
                    assertEquals(policy, reopened.getIndependentTaxPolicy());
                    assertEquals(before, CompleteProjectionSnapshot.freeze(reopened));
                    assertEquals(!enabled, new JsonApplicationSettingsRepository(directory.resolve("settings.json"))
                            .load().isStateLocalIncomeTaxesEnabled());
                }
            }
        } finally {
            CalculationModeUiTest.stop(controller);
        }
    }

    @Test void applicationNavigationThemesAndSharedPreference() throws Exception {
        var controller = controller();
        try {
            var plan = BasicEstimatedLiveProjectionTest.plan();
            controller.newPlan(plan);
            var before = CompleteProjectionSnapshot.freeze(plan);
            fx(() -> {
                var window = new MainWindow(controller);
                var stage = new Stage();
                var scene = window.createScene();
                var manager = ApplicationThemeManager.start(ApplicationTheme.LIGHT);
                ApplicationThemeManager.prepare(scene);
                try {
                    window.setStage(stage);
                    stage.setScene(scene);
                    stage.setWidth(1160);
                    stage.setHeight(860);
                    stage.show();
                    var editor = (PlanningModeView) scene.lookup("#planning-mode-editor");
                    var menu = ((MenuBar) scene.lookup(".menu-bar")).getMenus().get(1);
                    var item = menu.getItems().stream().filter(i -> "view-planning-mode".equals(i.getId())).findFirst().orElseThrow();
                    var assumptions = menu.getItems().stream().filter(i -> "view-assumptions".equals(i.getId())).findFirst().orElseThrow();
                    var revision = controller.getSourcePlanRevision();
                    var residence = (ComboBox<?>) editor.lookup("#state-of-residence");
                    for (var theme : ApplicationTheme.values()) {
                        manager.apply(theme);
                        item.fire();
                        for (String mode : List.of("basic", "advanced")) {
                            ((RadioButton) editor.lookup("#mode-" + mode)).fire();
                            for (int i = 0; i < 2; i++) {
                                treatment(editor).getSelectionModel().select(i);
                                preview(scene, theme + "-" + mode + "-" + (i == 0 ? "off" : "on"));
                                assertEquals(i, treatment(editor).getSelectionModel().getSelectedIndex(), mode);
                                assertEquals(StateTaxJurisdiction.CA, residence.getValue(), mode);
                                assertEquals(mode, editor.mode().label().toLowerCase(java.util.Locale.ROOT));
                            }
                        }
                        assumptions.fire();
                        preview(scene, theme + "-assumptions");
                        item.fire();
                        ((Button) editor.lookup("#cancel-configuration")).fire();
                        assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
                        assertEquals(revision, controller.getSourcePlanRevision());
                    }
                    item.fire();
                    treatment(editor).getSelectionModel().select(0);
                    ((Button) editor.lookup("#apply-configuration")).fire();
                    assertFalse(controller.stateLocalIncomeTaxesEnabled());
                    assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
                    assertEquals(revision, controller.getSourcePlanRevision());
                } finally {
                    stage.close();
                    manager.close();
                }
                return null;
            });
        } finally {
            CalculationModeUiTest.stop(controller);
        }
    }

    private static void preview(Scene scene, String name) throws Exception {
        for (int pulse = 0; pulse < 3; pulse++) {
            var key = new Object();
            scene.addPostLayoutPulseListener(new Runnable() {
                public void run() {
                    scene.removePostLayoutPulseListener(this);
                    javafx.application.Platform.runLater(() -> javafx.application.Platform.exitNestedEventLoop(key, null));
                }
            });
            javafx.application.Platform.requestNextPulse();
            javafx.application.Platform.enterNestedEventLoop(key);
        }
        assertTrue(scene.getRoot().getStylesheets().stream().anyMatch(sheet ->
                sheet.endsWith("theme-" + name.split("-")[0].toLowerCase(java.util.Locale.ROOT) + ".css")));
        scene.getRoot().applyCss();
        scene.getRoot().layout();
        var image = scene.snapshot(null);
        var bitmap = new java.awt.image.BufferedImage((int) image.getWidth(), (int) image.getHeight(),
                java.awt.image.BufferedImage.TYPE_INT_ARGB);
        for (int y = 0; y < bitmap.getHeight(); y++) {
            for (int x = 0; x < bitmap.getWidth(); x++) bitmap.setRGB(x, y, image.getPixelReader().getArgb(x, y));
        }
        javax.imageio.ImageIO.write(bitmap, "png", Path.of("target/ui-mode-a/previews", name + ".png").toFile());
    }
}
