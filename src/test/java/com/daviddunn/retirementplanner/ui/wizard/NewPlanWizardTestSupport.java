package com.daviddunn.retirementplanner.ui.wizard;

import com.daviddunn.retirementplanner.domain.model.MortalityCategory;
import com.daviddunn.retirementplanner.ui.MainWindow;
import com.daviddunn.retirementplanner.ui.components.PersonCard;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import com.daviddunn.retirementplanner.ui.views.AssumptionsView;
import com.daviddunn.retirementplanner.ui.views.ResultsSummaryView;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.DialogPane;
import javafx.scene.control.TextField;
import javafx.stage.Window;

import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

public final class NewPlanWizardTestSupport {

    private NewPlanWizardTestSupport() { }

    public static void startFx() throws Exception {
        FutureTask<Void> task = new FutureTask<>(() -> {
            Platform.setImplicitExit(false);
            return null;
        });
        try {
            Platform.startup(task);
        }
        catch (IllegalStateException alreadyStarted) {
            Platform.runLater(task);
        }
        task.get(20, TimeUnit.SECONDS);
    }

    public static void fx(Action action) throws Exception {
        FutureTask<Void> task = new FutureTask<>(() -> {
            action.run();
            return null;
        });
        Platform.runLater(task);
        task.get(30, TimeUnit.SECONDS);
    }

    public interface Action {
        void run() throws Exception;
    }

    /** Wait for real FX layout pulses, rather than sleeping for a guessed window-manager delay. */
    public static void pulses() throws Exception {
        var completed = new java.util.concurrent.CompletableFuture<Void>();
        fx(() -> new javafx.animation.AnimationTimer() {
            private int count;
            @Override public void handle(long now) {
                if (++count == 2) {
                    stop();
                    completed.complete(null);
                }
            }
        }.start());
        completed.get(20, TimeUnit.SECONDS);
    }

    @SuppressWarnings("unchecked")
    public static <T> T field(Object owner, String name) throws Exception {
        var field = owner.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return (T) field.get(owner);
    }

    /** Complete the required post-wizard review without adopting a different tax policy. */
    public static void reviewNewPlanConfiguration(MainWindow window) throws Exception {
        ApplicationController controller = field(window, "controller");
        AssumptionsView assumptions = field(window, "assumptionsView");
        var editor = assumptions.planningModeView();
        var plan = controller.getCurrentPlan();
        var mode = plan.getFinancialCalculationMode();
        assertEquals("planning-mode", field(window, "selectedWorkspaceId"));
        assertTrue(editor.reviewRequired());
        assertTrue(assumptions.hasPendingTaxConfiguration());
        assertFalse(assumptions.hasPlanEdits());
        assertNull(plan.getIndependentTaxPolicy());
        assertNull(controller.peekCurrentProjection());
        assertNull(controller.getAcceptedProjectionSnapshot());
        var apply = (Button) editor.lookup("#apply-configuration");
        assertFalse(apply.isDisabled());
        apply.fire();
        assertFalse(editor.reviewRequired());
        assertFalse(assumptions.hasPendingTaxConfiguration());
        assertFalse(assumptions.isDirty());
        assertEquals("results-summary", field(window, "selectedWorkspaceId"));
        assertSame(plan, controller.getCurrentPlan());
        assertEquals(mode, plan.getFinancialCalculationMode());
        assertNull(plan.getIndependentTaxPolicy());
        assertFalse(controller.isModified());
        assertNull(controller.peekCurrentProjection());
        assertNull(controller.getAcceptedProjectionSnapshot());
    }

    public static void recalculateFromResults(MainWindow window) throws Exception {
        ResultsSummaryView results = field(window, "resultsSummaryView");
        assertEquals("results-summary", field(window, "selectedWorkspaceId"));
        var recalculate = (Button) results.lookup("#recalculate-projection");
        assertFalse(recalculate.isDisabled());
        recalculate.fire();
    }

    public static PersonCard person(DialogPane pane, String id) {
        return (PersonCard) pane.lookup("#wizard-" + id);
    }

    public static void fill(PersonCard card, String first, String last,
                            LocalDate date, MortalityCategory category) throws Exception {
        ((TextField) field(card, "firstNameField")).setText(first);
        ((TextField) field(card, "lastNameField")).setText(last);
        ((DatePicker) field(card, "birthDatePicker")).setValue(date);
        ((ComboBox<MortalityCategory>) field(card, "mortalityCategory")).setValue(category);
    }

    public static Button button(DialogPane pane, String text) {
        return (Button) pane.lookupButton(pane.getButtonTypes().stream()
                .filter(type -> type.getText().equals(text)).findFirst().orElseThrow());
    }

    public static DialogPane activeWizardPane() {
        return List.copyOf(Window.getWindows()).stream()
                .filter(Window::isShowing).map(window -> window.getScene().getRoot())
                .filter(DialogPane.class::isInstance).map(DialogPane.class::cast)
                .filter(pane -> "new-plan-wizard".equals(pane.getId())).findFirst().orElseThrow();
    }

    public static NewRetirementPlanWizard householdWizard() {
        var draft = new NewPlanDraft();
        return new NewRetirementPlanWizard(null, draft, List.of(new HouseholdWizardStep(draft)));
    }

    public static AtomicInteger answerCreate(boolean couple, String departureChoice) {
        AtomicInteger prompts = new AtomicInteger();
        Platform.runLater(() -> {
            DialogPane pane = activeWizardPane();
            try {
                fill(person(pane, "primary"), "Alex", "Example", LocalDate.of(1964, 5, 6), MortalityCategory.FEMALE);
                if (couple) {
                    ((Button) pane.lookup("#wizard-add-spouse")).fire();
                    fill(person(pane, "spouse"), "Sam", "Example", LocalDate.of(1966, 7, 8), MortalityCategory.MALE);
                }
                if (departureChoice != null) {
                    Platform.runLater(() -> List.copyOf(Window.getWindows()).stream()
                            .filter(Window::isShowing).map(window -> window.getScene().getRoot())
                            .filter(DialogPane.class::isInstance).map(DialogPane.class::cast)
                            .filter(dialog -> !"new-plan-wizard".equals(dialog.getId()))
                            .forEach(dialog -> {
                                prompts.incrementAndGet();
                                button(dialog, departureChoice).fire();
                            }));
                }
                for (int step = 0; step < 7 && button(pane, "Next").isVisible(); step++) {
                    button(pane, "Next").fire();
                }
                button(pane, "Create Plan").fire();
            }
            catch (Exception exception) {
                button(pane, "Cancel").fire();
                throw new AssertionError(exception);
            }
        });
        return prompts;
    }

    public static void answerSpouseRemoval(boolean confirm) {
        Platform.runLater(() -> List.copyOf(Window.getWindows()).stream().filter(Window::isShowing)
                .map(window -> window.getScene().getRoot()).filter(DialogPane.class::isInstance).map(DialogPane.class::cast)
                .filter(pane -> "wizard-remove-spouse-confirmation".equals(pane.getId())).findFirst()
                .ifPresent(pane -> button(pane, confirm ? "Remove Spouse" : "Cancel").fire()));
    }
}
