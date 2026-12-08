package com.daviddunn.retirementplanner.ui;

import com.daviddunn.retirementplanner.app.projection.BasicEstimatedProjectionInputs;
import com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultStore;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult;
import com.daviddunn.retirementplanner.persistence.JsonAnalysisSnapshotRepository;
import com.daviddunn.retirementplanner.persistence.JsonApplicationSettingsRepository;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static com.daviddunn.retirementplanner.domain.projection.ArkansasProjectionIntegrationTest.selectArkansas;
import static com.daviddunn.retirementplanner.domain.projection.ArkansasProjectionIntegrationTest.surplusPlan;
import static com.daviddunn.retirementplanner.ui.PlanFileOperationsTest.fx;
import static org.junit.jupiter.api.Assertions.*;

class BasicCandidateLifecycleTest {
    @BeforeAll static void startFx() throws Exception { PlanFileOperationsTest.startFx(); }

    @Test void inputOnlyArkansasRefusesBeforeWorkAndCanRetry(@TempDir Path folder) throws Exception {
        try (var fixture = new Fixture(folder)) {
            var plan = selectArkansas(surplusPlan("1000000", 1));
            plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
            Path file = folder.resolve("input-only.json");
            new JsonRetirementPlanRepository().save(plan, file);
            fx(() -> {
                fixture.controller.open(file);
                fixture.show();
                fixture.recalculate();
                assertTrue(fixture.notice().contains("Review and Apply"));
                assertNull(fixture.controller.ticket);
                fixture.recalculate();
                assertTrue(fixture.notice().contains("Review and Apply"));
                assertNull(fixture.controller.ticket);
                assertNull(fixture.controller.getAcceptedProjectionSnapshot());
                return null;
            });
            fixture.store.background(() -> null).toCompletableFuture().get(10, TimeUnit.SECONDS);
            assertEquals(0, fixture.controller.executions.get());
        }
    }

    @Test void inputOnlyBasicRemainsEmptyUntilExplicitWorkIsAccepted(@TempDir Path folder) throws Exception {
        try (var fixture = new Fixture(folder)) {
            var plan = selectArkansas(surplusPlan("1000000", 1));
            plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
            plan.setBasicStateTaxEstimatorAssumptions(assumptions("4"));
            Path file = folder.resolve("ready-input-only.json");
            new JsonRetirementPlanRepository().save(plan, file);
            fx(() -> {
                fixture.controller.open(file);
                fixture.show();
                return null;
            });
            fixture.controller.getProjectionRestoration().toCompletableFuture().get(10, TimeUnit.SECONDS);
            fx(() -> {
                assertTrue(fixture.notice().contains("Recalculate Projection"), fixture::notice);
                assertNull(fixture.controller.ticket);
                assertNull(fixture.controller.getCurrentProjection());
                fixture.recalculate();
                return null;
            });
            await(fixture.controller.started);
            fx(() -> {
                assertNotNull(fixture.controller.ticket);
                assertNull(fixture.controller.getAcceptedProjectionSnapshot());
                assertNull(fixture.controller.getCurrentProjection());
                assertNull(fixture.controller.getCurrentProjectionSummary());
                fixture.controller.cancelControlledProjection();
                return null;
            });
            fixture.controller.release.countDown();
            fixture.store.background(() -> null).toCompletableFuture().get(10, TimeUnit.SECONDS);
            assertNull(fixture.controller.getAcceptedProjectionSnapshot());
        }
    }

    @Test void realBasicWorkCannotReplaceAcceptedHistoryAfterCancellationOrSupersession(@TempDir Path folder)
            throws Exception {
        try (var fixture = new Fixture(folder)) {
            var controller = fixture.controller;
            var accepted = fixture.acceptThenEditToBasic();
            var projection = controller.peekCurrentProjection();
            var chart = controller.getAcceptedProjectionChart(projection);
            var summary = controller.getCurrentProjectionSummary();
            var queued = new CountDownLatch(1);
            fixture.store.background(() -> { await(queued); return null; });
            try {
                var canceled = controller.beginBasicProjection();
                controller.cancelControlledProjection();
                queued.countDown();
                assertThrows(java.util.concurrent.ExecutionException.class,
                        () -> canceled.completion().toCompletableFuture().get(10, TimeUnit.SECONDS));
                assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE,
                        controller.finishControlledArkansasProjection(canceled));
                assertEquals(0, controller.executions.get());
            } finally {
                queued.countDown();
            }

            var old = controller.beginBasicProjection();
            await(controller.started);
            controller.getCurrentPlan().setBasicStateTaxEstimatorAssumptions(assumptions("5"));
            var latest = controller.beginBasicProjection();
            controller.release.countDown();
            assertThrows(java.util.concurrent.ExecutionException.class,
                    () -> old.completion().toCompletableFuture().get(10, TimeUnit.SECONDS));
            latest.completion().toCompletableFuture().get(10, TimeUnit.SECONDS);
            assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE,
                    controller.finishControlledArkansasProjection(old));
            assertSame(accepted, controller.getAcceptedProjectionSnapshot());
            assertSame(projection, controller.peekCurrentProjection());
            assertSame(chart, controller.getAcceptedProjectionChart(projection));
            assertSame(summary, controller.getCurrentProjectionSummary());
            assertFalse(controller.currentProjectionDeterministicallyApplicable());
            assertEquals(ApplicationController.ControlledProjectionStatus.ACCEPTED,
                    controller.finishControlledArkansasProjection(latest));
            assertEquals(2, controller.executions.get());
            var published = controller.getAcceptedProjectionSnapshot();
            assertNotEquals(accepted.id(), published.id());
            assertTrue(published.basicEstimated());
            assertEquals(assumptions("5"), published.basicInputs().assumptions());
            assertTrue(controller.currentProjectionDeterministicallyApplicable());
        }
    }

    @Test void ownerCancellationAfterWorkerFinishesKeepsHistory(@TempDir Path folder) throws Exception {
        try (var fixture = new Fixture(folder)) {
            var accepted = fixture.acceptThenEditToBasic();
            var run = fixture.controller.beginBasicProjection();
            fixture.controller.release.countDown();
            run.completion().toCompletableFuture().get(10, TimeUnit.SECONDS);
            run.cancel();
            assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE,
                    fixture.controller.finishControlledArkansasProjection(run));
            assertSame(accepted, fixture.controller.getAcceptedProjectionSnapshot());
        }
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({
            "draft, Review and Apply", "residence, current plan residence",
            "rollover, account type", "brokerage, account type",
            "conversion, Roth conversions", "bracket fill, bracket fill"
    })
    void unsupportedBasicAdmissionsDoNotScheduleFinancialWork(String shape, String message, @TempDir Path folder) throws Exception {
        try (var fixture = new Fixture(folder)) {
            var accepted = fixture.acceptThenEditToBasic();
            var plan = fixture.controller.getCurrentPlan();
            switch (shape) {
                case "draft" -> plan.setBasicStateTaxEstimatorAssumptions(assumptions(StateTaxJurisdiction.AR,
                        "4", BasicStateTaxEstimatorAssumptions.Review.DRAFT));
                case "residence" -> plan.setBasicStateTaxEstimatorAssumptions(assumptions(StateTaxJurisdiction.CA,
                        "4", BasicStateTaxEstimatorAssumptions.Review.ACCEPTED));
                case "rollover" -> plan.getAccountPortfolio().addAccount(new com.daviddunn.retirementplanner.domain.financial.RolloverIRA(
                        "Rollover", com.daviddunn.retirementplanner.domain.model.AccountOwnership.PRIMARY, BigDecimal.TEN));
                case "brokerage" -> plan.getAccountPortfolio().addAccount(new com.daviddunn.retirementplanner.domain.financial.BrokerageAccount(
                        "Brokerage", com.daviddunn.retirementplanner.domain.model.AccountOwnership.PRIMARY, BigDecimal.TEN));
                case "conversion", "bracket fill" -> plan.setRothConversionRequest(
                        new com.daviddunn.retirementplanner.domain.roth.RothConversionRequest(true, 2026,
                                BigDecimal.TEN, null,
                                shape.equals("conversion") ? com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.FIXED_AMOUNT
                                        : com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET,
                                com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency.ONE_TIME, shape.equals("conversion") ? null : BigDecimal.TEN));
                default -> throw new AssertionError(shape);
            }
            var refusal = assertThrows(ApplicationController.BasicProjectionUnavailable.class,
                    fixture.controller::beginBasicProjection);
            assertTrue(refusal.getMessage().contains(message), refusal::getMessage);
            fixture.store.background(() -> null).toCompletableFuture().get(10, TimeUnit.SECONDS);
            assertEquals(0, fixture.controller.executions.get());
            assertFalse(fixture.controller.isArkansasProjectionRunning());
            assertSame(accepted, fixture.controller.getAcceptedProjectionSnapshot());
        }
    }

    @Test void closingRecalculateOwnerSuppressesPendingWorkerFeedback(@TempDir Path folder) throws Exception {
        try (var fixture = new Fixture(folder)) {
            var accepted = fixture.acceptThenEditToBasic();
            fx(() -> {
                fixture.show();
                fixture.recalculate();
                assertNotNull(fixture.controller.ticket);
                return null;
            });
            await(fixture.controller.started);
            var ticket = fixture.controller.ticket;
            fx(() -> { fixture.owner.hide(); return null; });
            fixture.controller.release.countDown();
            assertThrows(java.util.concurrent.ExecutionException.class,
                    () -> ticket.completion().toCompletableFuture().get(10, TimeUnit.SECONDS));
            fx(() -> {
                assertFalse(fixture.owner.isShowing());
                assertFalse(fixture.controller.isArkansasProjectionRunning());
                assertSame(accepted, fixture.controller.getAcceptedProjectionSnapshot());
                assertTrue(Window.getWindows().stream().noneMatch(window -> window instanceof Stage dialog
                        && dialog.isShowing() && dialog.getOwner() == fixture.owner));
                return null;
            });
        }
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(booleans = {false, true})
    void pendingBasicFailureDefersToOwnerModalAndRespectsOwnerClosure(boolean closeOwner, @TempDir Path folder)
            throws Exception {
        try (var fixture = new Fixture(folder)) {
            var accepted = fixture.acceptThenEditToBasic();
            fixture.controller.failAfterExecution = true;
            var blocker = fx(() -> {
                fixture.show();
                fixture.recalculate();
                var modal = new Stage();
                modal.initOwner(fixture.owner);
                modal.initModality(javafx.stage.Modality.WINDOW_MODAL);
                modal.setScene(new javafx.scene.Scene(new Label("Review in progress")));
                modal.show();
                return modal;
            });
            await(fixture.controller.started);
            fixture.controller.release.countDown();
            fixture.store.background(() -> null).toCompletableFuture().get(10, TimeUnit.SECONDS);
            var shown = new CountDownLatch(1);
            javafx.collections.ListChangeListener<Window> watch = change -> {
                if (fixture.warningPresent()) shown.countDown();
            };
            try {
                fx(() -> {
                    assertFalse(fixture.warningPresent());
                    Window.getWindows().addListener(watch);
                    if (closeOwner) fixture.owner.hide();
                    blocker.hide();
                    return null;
                });
                if (!closeOwner) await(shown);
                fx(() -> {
                    assertEquals(!closeOwner, fixture.warningPresent());
                    assertSame(accepted, fixture.controller.getAcceptedProjectionSnapshot());
                    return null;
                });
            } finally {
                fx(() -> { Window.getWindows().removeListener(watch); blocker.hide(); return null; });
            }
        }
    }

    private static BasicStateTaxEstimatorAssumptions assumptions(String rate) {
        return assumptions(StateTaxJurisdiction.AR, rate, BasicStateTaxEstimatorAssumptions.Review.ACCEPTED);
    }

    private static BasicStateTaxEstimatorAssumptions assumptions(StateTaxJurisdiction residence, String rate,
            BasicStateTaxEstimatorAssumptions.Review review) {
        var zero = BigDecimal.ZERO;
        return new BasicStateTaxEstimatorAssumptions(1, residence, new BigDecimal(rate), zero,
                zero, new BigDecimal("100"), zero, zero, false, review);
    }

    private static void await(CountDownLatch latch) throws InterruptedException {
        assertTrue(latch.await(10, TimeUnit.SECONDS), "Controlled worker boundary was not reached");
    }

    private static final class WorkerController extends ApplicationController {
        private final CountDownLatch started = new CountDownLatch(1);
        private final CountDownLatch release = new CountDownLatch(1);
        private final AtomicInteger executions = new AtomicInteger();
        private boolean failAfterExecution;
        private ControlledProjectionRun ticket;

        private WorkerController(Path folder, AnalysisResultStore store) {
            super(new JsonRetirementPlanRepository(), new JsonApplicationSettingsRepository(folder.resolve("settings.json")), store);
        }

        @Override public synchronized ControlledProjectionRun beginBasicProjection() {
            ticket = super.beginBasicProjection();
            return ticket;
        }

        @Override protected ProjectionExecutionResult executeBasicCandidate(BasicEstimatedProjectionInputs inputs) {
            executions.incrementAndGet();
            started.countDown();
            try {
                await(release);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw new AssertionError(interrupted);
            }
            var outcome = super.executeBasicCandidate(inputs);
            if (failAfterExecution) throw new IllegalStateException("Synthetic worker failure after real execution");
            return outcome;
        }
    }

    private static final class Fixture implements AutoCloseable {
        private final AnalysisResultStore store;
        private final WorkerController controller;
        private Stage owner;

        private Fixture(Path folder) {
            store = new AnalysisResultStore(new JsonAnalysisSnapshotRepository(folder.resolve("analyses")));
            controller = new WorkerController(folder, store);
        }

        private com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot acceptThenEditToBasic() {
            var plan = surplusPlan("1000000", 1);
            plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
            controller.newPlan(plan);
            assertNotNull(controller.getCurrentProjection());
            var accepted = controller.getAcceptedProjectionSnapshot();
            controller.getCurrentPlan().setFinancialCalculationMode(FinancialCalculationMode.BASIC);
            controller.getCurrentPlan().setPlanningAssumptions(selectArkansas(plan).getPlanningAssumptions());
            controller.getCurrentPlan().setBasicStateTaxEstimatorAssumptions(assumptions("4"));
            controller.markModified();
            controller.invalidateProjection();
            return accepted;
        }

        private void show() {
            var main = new MainWindow(controller);
            owner = new Stage();
            owner.setScene(main.createScene());
            main.setStage(owner);
            owner.show();
        }

        private void recalculate() {
            var menuBar = (javafx.scene.control.MenuBar) owner.getScene().lookup(".menu-bar");
            menuBar.getMenus().stream().filter(menu -> "view-menu".equals(menu.getId())).findFirst().orElseThrow()
                    .getItems().stream().filter(item -> "view-results-summary".equals(item.getId())).findFirst().orElseThrow().fire();
            ((Button) owner.getScene().lookup("#recalculate-projection")).fire();
        }

        private String notice() {
            return ((Label) owner.getScene().lookup("#projection-funding-notice")).getText();
        }

        private boolean warningPresent() {
            return Window.getWindows().stream().anyMatch(window -> window instanceof Stage dialog
                    && dialog.isShowing() && dialog.getOwner() == owner
                    && "Basic Estimated Projection Unavailable".equals(dialog.getTitle()));
        }

        @Override public void close() throws Exception {
            controller.release.countDown();
            if (owner != null) fx(() -> { owner.hide(); return null; });
            assertTrue(controller.getAnalysisParameters().drain(Duration.ofSeconds(10)).complete());
            controller.getAnalysisParameters().shutdown();
            assertTrue(store.drain(Duration.ofSeconds(10)).safeToExit());
            store.shutdownAfterSuccessfulDrain();
            controller.getSettingsService().close();
        }
    }
}
