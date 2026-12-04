package com.daviddunn.retirementplanner.ui.charts;

import com.daviddunn.retirementplanner.app.export.*;
import com.daviddunn.retirementplanner.domain.projection.*;
import com.daviddunn.retirementplanner.domain.noninvestable.*;
import com.daviddunn.retirementplanner.domain.income.SocialSecurityIncome;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.DeathScenario;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import com.daviddunn.retirementplanner.ui.views.ResultsSummaryView;
import javafx.scene.control.ComboBox;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.apache.pdfbox.rendering.PDFRenderer;
import org.junit.jupiter.api.*;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.LocalDate;
import java.util.*;
import static org.junit.jupiter.api.Assertions.*;

class ProjectionPdfExportTest {
    @BeforeAll static void startFx() throws Exception { ProjectionChartViewTest.startFx(); }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"live", "ira", "401k", "403b", "roth", "mixed", "state-on"})
    void resultsHandlerExportsSelectedAcceptedProjection(String profile, @org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var controller = pdfTestController(folder, profile.equals("state-on"));
        ProjectionChartViewTest.fx(() -> {
            var plan = switch (profile) {
                case "live", "state-on" -> SpousalIraRmdExecutionTest.fixture(DeathScenario.BOTH_SURVIVE, 2034,
                        "100000", "100000", false);
                case "ira" -> SpousalIraDeathYearExecutionTest.opening(false, true, 2040, "808000", "246000");
                case "401k", "403b" -> SpousalPostRbd401kExecutionTest.fixture(true, 2040, 1960, 1965, "808000", "0");
                case "mixed" -> FederalOnlyExecutionTest.sixFamilyPostRbdPlan(false, false);
                default -> SpousalIraDeathYearExecutionTest.opening(true, true, 2040, "0", "0", 1980, 1981);
            };
            var portfolio = plan.getAccountPortfolio();
            if (profile.equals("403b")) {
                var original = portfolio.getAccounts().getFirst();
                var contract = new com.daviddunn.retirementplanner.domain.financial.Traditional403B(
                        "Original contract", original.getOwnership(), original.getCurrentBalance());
                contract.setOpeningRmdAccountData(original.getOpeningRmdAccountData());
                portfolio.replaceAccount(original, contract);
            } else if (profile.equals("roth")) {
                portfolio.getAccounts().forEach(portfolio::removeAccount);
                portfolio.addAccount(new com.daviddunn.retirementplanner.domain.financial.Roth401K(
                        "Original Roth employer", AccountOwnership.PRIMARY, new BigDecimal("350000")));
                assertTrue(new RothConversionDestinationService().applyRolloverDestinations(plan));
            }

            controller.newPlan(plan);
            var projection = assertNotNullProjection(controller);
            var accepted = controller.getAcceptedProjectionSnapshot();
            var state = plan.getProjectionState();
            if (!profile.equals("state-on")) {
                assertEquals(switch (profile) {
                    case "401k" -> 17;
                    case "403b" -> 18;
                    case "roth", "mixed" -> 19;
                    default -> 16;
                }, accepted.annual().schemaVersion());
            }
            var summary = new ResultsSummaryView(controller);
            summary.load(plan, projection, accepted.restoreNonInvestable());
            String viewed = runResultsPdf(summary, folder, true);
            String saved = runResultsPdf(summary, folder, false);
            assertEquals(viewed, saved);
            assertTrue(saved.contains(Integer.toString(projection.getFirstYear().getCalendarYear())));
            if (profile.equals("roth")) assertTrue(saved.contains("Original Roth employer"));
            if (profile.equals("mixed")) assertTrue(saved.contains("Decedent Roth 401(k)"));
            assertSame(accepted, controller.getAcceptedProjectionSnapshot());
            assertSame(state, plan.getProjectionState());
            assertSame(projection, controller.peekCurrentProjection());
        });
    }

    @Test
    void resultsHandlerExportsReopenedAndSwappedFederalHistory(@org.junit.jupiter.api.io.TempDir Path folder)
            throws Exception {
        var controller = pdfTestController(folder, false);
        var plan = FederalOnlyExecutionTest.sixFamilyPostRbdPlan(true, false);
        controller.newPlan(plan);
        assertNotNullProjection(controller);
        var owner = controller.getAcceptedProjectionSnapshot();
        controller.saveCurrentAsBaseline("Original owner result");
        var assumptions = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(assumptions.getEconomicAssumptions()
                .withSpousalInheritance(new com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption(
                        com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY))));
        controller.invalidateProjection();
        assertNotNullProjection(controller);
        var beneficiary = controller.getAcceptedProjectionSnapshot();
        var file = folder.resolve("history.json");
        controller.finishPlanSave(controller.preparePlanSave(file, true).toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS));
        byte[] previous = Files.readAllBytes(file);
        controller.finishPlanSave(controller.preparePlanSave(file, false).toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS));
        assertArrayEquals(previous, Files.readAllBytes(new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository()
                .backupPath(file)));

        var reopened = pdfTestController(folder.resolve("reopened"), false);
        reopened.finishPlanOpen(reopened.preparePlanOpen(file).toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS));
        reopened.getProjectionRestoration().toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(beneficiary.id(), reopened.getAcceptedProjectionSnapshot().id());
        var priorTax = new ArrayList<String>();
        for (var expected : List.of(beneficiary, owner, beneficiary)) {
            if (!reopened.getAcceptedProjectionSnapshot().id().equals(expected.id())) {
                assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                        .get(15, java.util.concurrent.TimeUnit.SECONDS)));
                reopened.finishPlanSave(reopened.preparePlanSave(file, false).toCompletableFuture()
                        .get(15, java.util.concurrent.TimeUnit.SECONDS));
            }
            var beforeExport = Files.readAllBytes(file);
            ProjectionChartViewTest.fx(() -> {
                var accepted = reopened.getAcceptedProjectionSnapshot();
                assertEquals(expected.id(), accepted.id());
                assertEquals(expected.annual(), accepted.annual());
                var state = reopened.getCurrentPlan().getProjectionState();
                var summary = new ResultsSummaryView(reopened);
                summary.load(reopened.getCurrentPlan(), reopened.peekCurrentProjection(), accepted.restoreNonInvestable());
                var viewed = runResultsPdf(summary, folder, true);
                assertEquals(viewed, runResultsPdf(summary, folder, false));
                assertTrue(viewed.contains("Decedent Roth 401(k)"));
                assertTrue(viewed.contains(expected == owner ? "8,220" : "10,494"));
                priorTax.add(viewed);
                assertSame(state, reopened.getCurrentPlan().getProjectionState());
                assertSame(accepted, reopened.getAcceptedProjectionSnapshot());
            });
            assertArrayEquals(beforeExport, Files.readAllBytes(file));
        }
        assertEquals(priorTax.getFirst(), priorTax.getLast());
        assertNotEquals(priorTax.get(0), priorTax.get(1));

        ProjectionChartViewTest.fx(() -> {
            var accepted = reopened.getAcceptedProjectionSnapshot();
            var summary = new ResultsSummaryView(reopened);
            summary.load(reopened.getCurrentPlan(), reopened.peekCurrentProjection(), accepted.restoreNonInvestable());
            // A failed replacement calculation can clear the live cache while the Summary retains its displayed result.
            reopened.getCurrentPlan().setRothConversionRequest(new RothConversionRequest(true, 2041, new BigDecimal("5000"),
                    RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null));
            reopened.invalidateProjection();
            assertNull(reopened.peekCurrentProjection());
            assertEquals(priorTax.getLast(), runResultsPdf(summary, folder, true));
            assertSame(accepted, reopened.getAcceptedProjectionSnapshot());
        });
    }

    @Test
    void resultsHandlerRefusesDetachedFederalProjectionWithoutBorrowingCurrentHistory(
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        var controller = pdfTestController(folder, false);
        ProjectionChartViewTest.fx(() -> {
            var plan = FederalOnlyExecutionTest.sixFamilyPostRbdPlan(false, false);
            controller.newPlan(plan);
            var current = assertNotNullProjection(controller);
            var accepted = controller.getAcceptedProjectionSnapshot();
            var detached = accepted.restoreProjection();
            assertNotSame(current, detached);
            var summary = new ResultsSummaryView(controller);
            summary.load(plan, detached, accepted.restoreNonInvestable());

            assertNull(invokeResultsPdf(summary, folder, true));
            var pane = javafx.stage.Window.getWindows().stream()
                    .filter(javafx.stage.Window::isShowing)
                    .map(window -> window.getScene().getRoot())
                    .filter(javafx.scene.control.DialogPane.class::isInstance)
                    .map(javafx.scene.control.DialogPane.class::cast)
                    .filter(dialog -> dialog.getContentText() != null
                            && dialog.getContentText().contains("no matching accepted projection record"))
                    .findFirst().orElseThrow();
            ((javafx.scene.control.Button) pane.lookupButton(pane.getButtonTypes().getFirst())).fire();
            assertSame(accepted, controller.getAcceptedProjectionSnapshot());
            assertSame(current, controller.peekCurrentProjection());
        });
    }

    private static ApplicationController pdfTestController(Path folder, boolean taxesEnabled) throws Exception {
        Files.createDirectories(folder);
        var repository = new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository();
        var settings = new com.daviddunn.retirementplanner.persistence.JsonApplicationSettingsRepository(folder.resolve("settings"));
        var results = new com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultStore(
                new com.daviddunn.retirementplanner.persistence.JsonAnalysisSnapshotRepository(folder.resolve("analysis")));
        var controller = new ApplicationController(repository, settings, results);
        controller.getSettingsService().savePreferences(
                com.daviddunn.retirementplanner.application.settings.ApplicationTheme.LIGHT,
                null, null, false, com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.BASIC,
                taxesEnabled).toCompletableFuture().get();
        return controller;
    }

    private static Projection assertNotNullProjection(ApplicationController controller) {
        var projection = controller.getCurrentProjection();
        assertNotNull(projection);
        return projection;
    }

    private static String runResultsPdf(ResultsSummaryView summary, Path folder, boolean view) {
        var output = invokeResultsPdf(summary, folder, view);
        assertNotNull(output, "Results View PDF must open its rendered preview");
        assertTrue(Files.isRegularFile(output));
        try (var pdf = Loader.loadPDF(output.toFile())) {
            return new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ").trim();
        } catch (java.io.IOException failure) {
            throw new AssertionError(failure);
        }
    }

    private static Path invokeResultsPdf(ResultsSummaryView summary, Path folder, boolean view) {
        var opened = new java.util.concurrent.atomic.AtomicReference<Path>();
        var destination = folder.resolve("saved.pdf");
        var workflow = new com.daviddunn.retirementplanner.ui.pdf.PdfExportWorkflowCoordinator<>(
                owner -> view ? com.daviddunn.retirementplanner.ui.pdf.PdfExportChoice.VIEW
                        : com.daviddunn.retirementplanner.ui.pdf.PdfExportChoice.SAVE,
                (owner, name) -> Optional.of(destination),
                new com.daviddunn.retirementplanner.ui.pdf.PdfPreviewStore(folder.resolve("preview")),
                opened::set, Runnable::run, Runnable::run);
        try {
            var field = ResultsSummaryView.class.getDeclaredField("projectionPdfWorkflow");
            field.setAccessible(true);
            field.set(summary, workflow);
            var method = ResultsSummaryView.class.getDeclaredMethod("exportProjectionPdf");
            method.setAccessible(true);
            javafx.application.Platform.runLater(() -> javafx.stage.Window.getWindows().stream()
                    .filter(javafx.stage.Window::isShowing)
                    .map(window -> window.getScene().getRoot())
                    .filter(javafx.scene.control.DialogPane.class::isInstance)
                    .map(javafx.scene.control.DialogPane.class::cast)
                    .findFirst().ifPresent(pane -> ((javafx.scene.control.Button) pane.lookupButton(
                            pane.getButtonTypes().getFirst())).fire()));
            method.invoke(summary);
            return view ? opened.get() : destination;
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError(failure);
        }
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(ints = {2034, 2037})
    void deathScenarioApplyRefreshesNormalVersionedProjection(int deathYear) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var plan = SpousalIraRmdExecutionTest.fixture(DeathScenario.BOTH_SURVIVE, 2034, "0", "100000", false);
            var request = new RothConversionRequest(true, 2035, new BigDecimal("20000"), null,
                    RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null,
                    new RothConversionRequest.Scheduling(1, 2035, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR));
            plan.setRothConversionRequest(request);
            var controller = new ApplicationController();
            controller.newPlan(plan);
            var initial = controller.getCurrentProjection();
            var accepted = controller.getAcceptedProjectionSnapshot();
            var view = new ResultsSummaryView(controller);
            view.load(plan, initial, List.of());
            new javafx.scene.Scene(view);
            view.applyCss();
            var failure = new java.util.concurrent.atomic.AtomicReference<RuntimeException>();
            view.setOnDeathScenarioApply(assumptions -> {
                plan.setPlanningAssumptions(assumptions);
                controller.markModified();
                controller.invalidateProjection();
                try {
                    controller.getCurrentProjection();
                } catch (RuntimeException refused) {
                    failure.set(refused);
                }
            });
            @SuppressWarnings("unchecked")
            ComboBox<String> scenario = (ComboBox<String>) deathControl(view, "deathScenarioComboBox");
            scenario.setValue("Spouse Dies");
            ((javafx.scene.control.TextField) deathControl(view, "deathYearField")).setText(Integer.toString(deathYear));
            var age = (ComboBox<?>) deathControl(view, "survivorAgeComboBox");
            age.getSelectionModel().selectFirst();
            assertEquals(DeathScenario.BOTH_SURVIVE, plan.getPlanningAssumptions().getDeathScenarioAssumptions().getDeathScenario());
            ((javafx.scene.control.Button) view.lookup(".apply-death")).fire();
            assertEquals(DeathScenario.SPOUSE_DIES, plan.getPlanningAssumptions().getDeathScenarioAssumptions().getDeathScenario());
            assertSame(request, plan.getRothConversionRequest());
            if (deathYear == 2034) {
                assertNull(failure.get());
                assertNotEquals(accepted.id(), controller.getAcceptedProjectionSnapshot().id());
            } else {
                var refused = assertInstanceOf(RothConversionRequest.SchedulingUnavailable.class, failure.get());
                assertTrue(refused.getMessage().contains("a projection year after death"));
                assertSame(accepted, controller.getAcceptedProjectionSnapshot());
            }
        });
    }

    private static Object deathControl(ResultsSummaryView view, String name) {
        try {
            var field = ResultsSummaryView.class.getDeclaredField(name);
            field.setAccessible(true);
            return field.get(view);
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError(failure);
        }
    }

    @Test void survivorSourceScopeIsShownInBothEditorsAndFrozenPdf(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var plan = SpousalIraRmdExecutionTest.fixture(DeathScenario.PRIMARY_DIES, 2034, "100000", "0", false);
            var request = new RothConversionRequest(true, 2035, new BigDecimal("20000"), null,
                    RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null,
                    new RothConversionRequest.Scheduling(1, 2035, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR),
                    RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA);
            plan.setRothConversionRequest(request);
            var controller = new ApplicationController();
            controller.newPlan(plan);
            var projection = controller.getCurrentProjection();
            var frozen = controller.getAcceptedProjectionSnapshot();
            var dedicated = new com.daviddunn.retirementplanner.ui.views.RothConversionView();
            dedicated.load(plan);
            var summary = new ResultsSummaryView(controller);
            summary.load(plan, projection, List.of());
            new javafx.scene.Scene(summary);
            summary.applyCss();
            for (var editor : List.of(dedicated, summary)) {
                var source = assertInstanceOf(javafx.scene.control.CheckBox.class, editor.lookup("#survivor-ira-roth-sources"));
                assertTrue(source.isSelected());
                source.setSelected(false);
                assertSame(request, plan.getRothConversionRequest());
            }
            plan.setRothConversionRequest(null);
            try {
                var file = folder.resolve("survivor-source.pdf");
                new ProjectionPdfExporter().export(frozen.restoreExecutionPlan(), frozen.restoreProjection(),
                        frozen.restoreNonInvestable(), summary.prepareProjectionPdfReport(), file);
                try (var pdf = Loader.loadPDF(file.toFile())) {
                    var contents = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
                    assertTrue(contents.contains("Includes eligible survivor-owned traditional IRAs"));
                }
            } catch (java.io.IOException failure) {
                throw new java.io.UncheckedIOException(failure);
            }
        });
    }

    @Test void versionedPdfShowsFrozenWindowAfterEditingTheLiveRequest(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var controller = new ApplicationController();
            var plan = SpousalPostRbd401kOwnerExecutionTest.fixture(true, true);
            plan.setRothConversionRequest(new com.daviddunn.retirementplanner.domain.roth.RothConversionRequest(
                    true, 2043, new BigDecimal("20000"), null,
                    com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.FIXED_AMOUNT,
                    com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency.ONE_TIME, null,
                    new com.daviddunn.retirementplanner.domain.roth.RothConversionRequest.Scheduling(1, 2043,
                            com.daviddunn.retirementplanner.domain.roth.RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR)));
            controller.newPlan(plan);
            var projection = controller.getCurrentProjection();
            var frozen = controller.getAcceptedProjectionSnapshot();
            plan.setRothConversionRequest(null);
            var summary = new ResultsSummaryView(controller);
            summary.load(plan, projection, List.of());
            try {
                var file = folder.resolve("versioned-roth.pdf");
                new ProjectionPdfExporter().export(frozen.restoreExecutionPlan(), frozen.restoreProjection(),
                        frozen.restoreNonInvestable(), summary.prepareProjectionPdfReport(), file);
                try (var pdf = Loader.loadPDF(file.toFile())) {
                    var text = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
                    assertTrue(text.contains("Roth End Year"));
                    assertTrue(text.contains("Continue Through End Year"));
                }
            } catch (java.io.IOException failure) {
                throw new java.io.UncheckedIOException(failure);
            }
        });
    }

    @Test void legacyNullStopIsSafeInBothEditorsAndFrozenPdf(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var controller = new ApplicationController();
            var plan = SpousalPostRbd401kOwnerExecutionTest.fixture(true, true);
            plan.setRothConversionRequest(new com.daviddunn.retirementplanner.domain.roth.RothConversionRequest(
                    false, 2042, BigDecimal.ZERO, null,
                    com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.FIXED_AMOUNT,
                    com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency.ONE_TIME));
            controller.newUserPlan(plan);
            var projection = controller.getCurrentProjection();
            var frozen = controller.getAcceptedProjectionSnapshot();
            var summary = new ResultsSummaryView(controller);
            summary.load(plan, projection, List.of());
            var report = summary.prepareProjectionPdfReport();
            var view = new com.daviddunn.retirementplanner.ui.views.RothConversionView();
            view.load(plan);
            assertNotNull(view.lookup("#pending-roth-scheduling"));
            new javafx.scene.Scene(summary);
            summary.applyCss();
            assertNotNull(summary.lookup("#pending-roth-scheduling"));
            assertNull(frozen.restoreInputs().getRothConversionRequest().getStopRule());
            var file = folder.resolve("legacy-null-stop.pdf");
            try {
                new ProjectionPdfExporter().export(frozen.restoreExecutionPlan(), frozen.restoreProjection(),
                        frozen.restoreNonInvestable(), report, file);
                try (var pdf = Loader.loadPDF(file.toFile())) {
                    var text = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
                    assertTrue(text.contains("Legacy unspecified (no RMD stop)"));
                }
            } catch (java.io.IOException failure) {
                throw new java.io.UncheckedIOException(failure);
            }
        });
    }

    @Test void employerPostRbdOwnerPdfFreezesRolloverSequence(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var controller = new ApplicationController();
            var plan = com.daviddunn.retirementplanner.domain.projection.SpousalPostRbd401kOwnerExecutionTest
                    .fixture(true, true);
            controller.newPlan(plan);
            var projection = controller.getCurrentProjection();
            var frozen = controller.getAcceptedProjectionSnapshot();
            var assumptions = plan.getPlanningAssumptions();
            plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(
                    assumptions.getEconomicAssumptions().withSpousalInheritance(null)));
            var summary = new ResultsSummaryView(controller);
            summary.load(plan, projection, List.of());
            var report = summary.prepareProjectionPdfReport();
            assertEquals(frozen.inheritancePlanningDisclosure(), report.inheritancePlanningDisclosure());
            var file = folder.resolve("employer-owner-post-rbd.pdf");
            try {
                new ProjectionPdfExporter().export(frozen.restoreExecutionPlan(), frozen.restoreProjection(),
                        frozen.restoreNonInvestable(), report, file);
                try (var pdf = Loader.loadPDF(file.toFile())) {
                    var text = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
                    assertTrue(text.contains("SPOUSE AS OWNER applied in Florida Basic"));
                    assertTrue(text.contains("modeled January 1 post-RBD death"));
                    assertTrue(text.contains("beneficiary minimum before the eligible remainder rolls directly"));
                }
            } catch (java.io.IOException failure) {
                throw new java.io.UncheckedIOException(failure);
            }
        });
    }

    @Test void employerPostRbdPdfRetainsAcceptedDisclosure(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var controller = new ApplicationController();
            var plan = com.daviddunn.retirementplanner.domain.projection.SpousalPostRbd401kExecutionTest
                    .fixture(true, 2040, 1960, 1965, "808000", "246000");
            controller.newPlan(plan);
            var projection = controller.getCurrentProjection();
            var frozen = controller.getAcceptedProjectionSnapshot();
            var assumptions = plan.getPlanningAssumptions();
            plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(
                    assumptions.getEconomicAssumptions().withSpousalInheritance(null)));
            var summary = new ResultsSummaryView(controller);
            summary.load(plan, projection, List.of());
            var report = summary.prepareProjectionPdfReport();
            assertEquals(frozen.inheritancePlanningDisclosure(), report.inheritancePlanningDisclosure());
            var file = folder.resolve("employer-post-rbd.pdf");
            try {
                new ProjectionPdfExporter().export(frozen.restoreExecutionPlan(), frozen.restoreProjection(),
                        frozen.restoreNonInvestable(), report, file);
                try (var pdf = Loader.loadPDF(file.toFile())) {
                    var text = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
                    assertTrue(text.contains("SPOUSE AS BENEFICIARY applied to traditional 401(k)s"));
                    assertTrue(text.contains("Death is modeled January 1"));
                    assertTrue(text.contains("Actual plans may require faster payouts"));
                }
            } catch (java.io.IOException failure) {
                throw new java.io.UncheckedIOException(failure);
            }
        });
    }

    @Test void deathYearPdfRetainsAcceptedDisclosure(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var controller = new ApplicationController();
            var plan = SpousalIraDeathYearExecutionTest.opening(true, true, 2040, "808000", "246000");
            controller.newPlan(plan);
            var projection = controller.getCurrentProjection();
            var frozen = controller.getAcceptedProjectionSnapshot();
            var assumptions = plan.getPlanningAssumptions();
            plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(
                    assumptions.getEconomicAssumptions().withSpousalInheritance(null)));
            var summary = new ResultsSummaryView(controller);
            summary.load(plan, projection, List.of());
            var report = summary.prepareProjectionPdfReport();
            assertEquals(frozen.inheritancePlanningDisclosure(), report.inheritancePlanningDisclosure());
            var file = folder.resolve("death-year.pdf");
            try {
                new ProjectionPdfExporter().export(frozen.restoreExecutionPlan(), frozen.restoreProjection(),
                        frozen.restoreNonInvestable(), report, file);
                try (var pdf = Loader.loadPDF(file.toFile())) {
                    var text = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
                    assertTrue(text.contains("SPOUSE AS BENEFICIARY applied to traditional IRAs in Florida Basic"));
                    assertTrue(text.contains("The modeled death date is January 1"));
                }
            } catch (java.io.IOException failure) {
                throw new java.io.UncheckedIOException(failure);
            }
        });
    }

    @Test void employerRolloverPdfRetainsFrozenScopeAfterLiveAssumptionEdits(@org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var controller = new ApplicationController();
            var plan = Spousal401kRolloverExecutionTest.fixture(
                    com.daviddunn.retirementplanner.domain.model.DeathScenario.PRIMARY_DIES, 2034);
            controller.newPlan(plan);
            var projection = controller.getCurrentProjection();
            var accepted = controller.getAcceptedProjectionSnapshot();
            var assumptions = plan.getPlanningAssumptions();
            plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(
                    assumptions.getEconomicAssumptions().withSpousalInheritance(null)));
            var summary = new ResultsSummaryView(controller);
            summary.load(plan, projection, List.of());
            var report = summary.prepareProjectionPdfReport();
            assertEquals(accepted.inheritancePlanningDisclosure(), report.inheritancePlanningDisclosure());
            var file = folder.resolve("accepted-employer-rollover.pdf");
            try {
                new ProjectionPdfExporter().export(accepted.restoreExecutionPlan(), accepted.restoreProjection(),
                        accepted.restoreNonInvestable(), report, file);
                try (var pdf = Loader.loadPDF(file.toFile())) {
                    var text = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
                    assertTrue(text.contains("traditional 401(k) direct rollover to own-IRA treatment"));
                    assertTrue(text.contains("employer-plan terms may restrict rollovers"));
                }
            } catch (java.io.IOException failure) {
                throw new java.io.UncheckedIOException(failure);
            }
        });
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"owner", "ira beneficiary", "401(k) beneficiary"})
    void appliedIraPdfUsesAcceptedDisclosureAfterLiveChoiceChanges(String treatment,
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        ProjectionChartViewTest.fx(() -> {
            var controller = new ApplicationController();
            boolean beneficiary = !treatment.equals("owner");
            var plan = switch (treatment) {
                case "ira beneficiary" -> SpousalBeneficiaryIraRmdExecutionTest.fixture("246000");
                case "401(k) beneficiary" -> SpousalBeneficiary401kRmdExecutionTest.fixture("246000");
                default -> SpousalIraRmdExecutionTest.fixture(
                        com.daviddunn.retirementplanner.domain.model.DeathScenario.PRIMARY_DIES, 2034, "246000", "123000", false);
            };
            controller.newPlan(plan);
            var projection = controller.getCurrentProjection();
            var frozen = controller.getAcceptedProjectionSnapshot();
            var assumptions = plan.getPlanningAssumptions();
            plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(assumptions.getEconomicAssumptions()
                    .withSpousalInheritance(new com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption(
                            beneficiary ? com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER
                                    : com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY))));
            var summary = new ResultsSummaryView(controller);
            summary.load(plan, projection, List.of());
            var report = summary.prepareProjectionPdfReport();
            assertEquals(frozen.inheritancePlanningDisclosure(), report.inheritancePlanningDisclosure());
            var document = folder.resolve("applied-ira.pdf");
            try {
                new ProjectionPdfExporter().export(frozen.restoreExecutionPlan(), frozen.restoreProjection(),
                        frozen.restoreNonInvestable(), report, document);
                try (var pdf = Loader.loadPDF(document.toFile())) {
                    String text = new PDFTextStripper().getText(pdf).replaceAll("\\s+", " ");
                    assertTrue(text.contains(beneficiary ? "SPOUSE AS BENEFICIARY applied to qualifying"
                            : "SPOUSE AS OWNER applied to qualifying"));
                    assertTrue(text.contains("ordinary withdrawals for expenses and taxes in Florida Basic"));
                    assertFalse(text.contains(beneficiary ? "SPOUSE AS OWNER" : "SPOUSE AS BENEFICIARY"));
                    if (treatment.equals("401(k) beneficiary")) {
                        assertTrue(text.contains("Beneficiary 401(k) RMDs use recalculated Single Life expectancy"));
                        assertTrue(text.contains("assumes additional payouts are available"));
                        assertTrue(text.contains("employer-plan terms may restrict payout options"));
                    }
                }
            } catch (java.io.IOException failure) {
                throw new java.io.UncheckedIOException(failure);
            }
        });
    }

    @Test void allChartsUsePreparedDataAndExportIgnoresMetricSelectionWithoutChangingCsv() throws Exception {
        ProjectionChartViewTest.fx(() -> {
            try {
                var plan = ProjectionChartReconciliationTest.roundingPlan();
                var primary = plan.getHousehold().getPrimaryPerson();
                var spouse = plan.getHousehold().getSpouse();
                primary.setFirstName("Alex"); spouse.setFirstName("Sam");
                primary.addIncomeSource(new SocialSecurityIncome("Alex SS", AccountOwnership.PRIMARY,
                        LocalDate.of(2033, 6, 4), null, new BigDecimal("3000"), 70, BigDecimal.ZERO, 2027));
                spouse.addIncomeSource(new SocialSecurityIncome("Sam SS", AccountOwnership.SPOUSE,
                        LocalDate.of(2027, 2, 28), null, new BigDecimal("2000"), 62, BigDecimal.ZERO, 2027));
                plan.addNonInvestableAsset(new NonInvestableAsset("Home equity", new BigDecimal("500000"), new BigDecimal("0.02")));
                plan.setRothConversionRequest(new com.daviddunn.retirementplanner.domain.roth.RothConversionRequest(true, 2027,
                        new BigDecimal("75000"), com.daviddunn.retirementplanner.domain.roth.RothConversionStopRule.NEVER,
                        com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.FIXED_AMOUNT,
                        com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency.ANNUAL));
                // Only fixture setup runs a projection. Both exports use these exact results.
                var projection = new ProjectionEngine().project(plan);
                var non = new NonInvestableAssetProjectionService().project(plan.getNonInvestableAssets(), 2027, 2056);
                var summary = new ResultsSummaryView(new ApplicationController());
                summary.load(plan, projection, non);
                new javafx.scene.Scene(summary, 1400, 900); summary.applyCss(); summary.layout();
                var mapper = new com.fasterxml.jackson.databind.ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
                String before = mapper.writeValueAsString(plan);
                Path folder = Path.of("target", "projection-pdf-preview"); Files.createDirectories(folder);
                var csv = new ProjectionCsvExporter();
                csv.export(projection, non, folder.resolve("before.csv"));
                var selector = (ComboBox<ProjectionChartMetric>) summary.lookup("#projection-chart-metric");
                selector.setValue(ProjectionChartMetric.INVESTABLE_ASSETS);
                var a = summary.prepareProjectionPdfReport();
                assertTrue(a.charts().years().stream().allMatch(ProjectionChartModel.Point::compositionComplete));
                assertEquals(2, a.charts().claims().size());
                assertFalse(a.charts().rothPeriods().isEmpty()); assertFalse(a.charts().rmdPeriods().isEmpty());
                assertTrue(a.charts().rothPeriods().getFirst().lastYear() >= a.charts().rmdPeriods().getFirst().firstYear());
                assertEquals(2027, a.charts().years().getFirst().year()); assertEquals(2056, a.charts().years().getLast().year());
                var direct = ProjectionChartModel.from(projection.getYears(), non,
                        com.daviddunn.retirementplanner.domain.breakeven.BreakEvenPlanSummary.from(plan.getHousehold()), plan.getAccountPortfolio().getAccounts());
                assertEquals(direct, a.charts());
                assertTrue(a.averageEffectiveTaxRate().signum() > 0);
                assertEquals(projection.getYears().getLast().getAfterTaxEstateValue().add(non.getLast().getTotalValue()), a.afterTaxEstateHeirValue());
                var exporter = new ProjectionPdfExporter();
                exporter.export(plan, projection, non, a, folder.resolve("retirement-projection.pdf"));
                selector.setValue(ProjectionChartMetric.SOCIAL_SECURITY);
                var b = summary.prepareProjectionPdfReport();
                assertEquals(a, b);
                exporter.export(plan, projection, non, b, folder.resolve("other-selection.pdf"));
                csv.export(projection, non, folder.resolve("after.csv"));
                assertArrayEquals(Files.readAllBytes(folder.resolve("before.csv")), Files.readAllBytes(folder.resolve("after.csv")));
                assertEquals(before, mapper.writeValueAsString(plan));
                try (var doc = Loader.loadPDF(folder.resolve("retirement-projection.pdf").toFile());
                     var second = Loader.loadPDF(folder.resolve("other-selection.pdf").toFile())) {
                    String text = new PDFTextStripper().getText(doc);
                    assertEquals(text, new PDFTextStripper().getText(second));
                    for (String heading : List.of("RETIREMENT PLAN PROJECTION REPORT", "EXECUTIVE RESULTS SUMMARY", "AVERAGE EFFECTIVE TAX RATE",
                            "PROJECTION SUMMARY", "KEY ASSUMPTIONS", "Social Security Claiming Age", "Roth Strategy", "Filing Status")) assertTrue(text.contains(heading), heading);
                    assertFalse(text.contains("Social Security benefit reduction"), "Zero keeps the prior PDF assumptions block uncluttered.");
                    for (var metric : ProjectionChartMetric.values()) assertTrue(text.contains(metric.toString()), metric.toString());
                    assertTrue(text.contains("Taxable / Cash")); assertTrue(text.contains("Total Investable Assets (orange)"));
                    assertTrue(text.contains("Sam claims at 62")); assertTrue(text.contains("Alex claims at 70"));
                    assertTrue(text.contains("Roth Conversions")); assertTrue(text.contains("RMDs"));
                    assertFalse(text.contains("Detailed asset composition is unavailable"));
                    assertEquals(13, text.split("PROJECTION CHARTS", -1).length - 1);
                    var renderer = new PDFRenderer(doc);
                    for (int page = 0; page < doc.getNumberOfPages(); page++) {
                        assertEquals(792, doc.getPage(page).getMediaBox().getWidth());
                        var extract = new PDFTextStripper(); extract.setStartPage(page + 1); extract.setEndPage(page + 1);
                        assertTrue(extract.getText(doc).length() > 80, "No blank page " + page);
                        var resources = doc.getPage(page).getResources();
                        for (var name : resources.getXObjectNames()) assertFalse(resources.getXObject(name) instanceof org.apache.pdfbox.pdmodel.graphics.image.PDImageXObject);
                        javax.imageio.ImageIO.write(renderer.renderImageWithDPI(page, 110), "png", folder.resolve(String.format("page-%02d.png", page + 1)).toFile());
                    }
                    // Contact sheets facilitate inspection of every page, not only sample pages.
                    for (int start = 0; start < doc.getNumberOfPages(); start += 6) {
                        var sheet = new java.awt.image.BufferedImage(1584, 3 * 612, java.awt.image.BufferedImage.TYPE_INT_RGB);
                        var graphics = sheet.createGraphics(); graphics.setColor(java.awt.Color.WHITE); graphics.fillRect(0, 0, sheet.getWidth(), sheet.getHeight());
                        for (int index = start; index < Math.min(start + 6, doc.getNumberOfPages()); index++) {
                            var image = renderer.renderImageWithDPI(index, 72);
                            graphics.drawImage(image, ((index - start) % 2) * 792, ((index - start) / 2) * 612, null);
                        }
                        graphics.dispose(); javax.imageio.ImageIO.write(sheet, "png", folder.resolve("contact-" + start + ".png").toFile());
                    }
                }
            } catch (java.io.IOException exception) { throw new java.io.UncheckedIOException(exception); }
        });
    }

    @Test void projectionPdfDisclosesNonzeroReductionFromTheCapturedPlan() throws Exception {
        var plan = ProjectionChartReconciliationTest.roundingPlan();
        var current = plan.getPlanningAssumptions();
        var old = current.getEconomicAssumptions();
        plan.setPlanningAssumptions(new com.daviddunn.retirementplanner.domain.model.PlanningAssumptions(
                new com.daviddunn.retirementplanner.domain.model.EconomicAssumptions(old.getExpectedAnnualInvestmentReturn(),
                        old.getGeneralInflationRate(), old.getHealthcareInflationRate(), old.getSocialSecurityColaRate(),
                        new BigDecimal("22"), 2032), current.getTaxAssumptions(), current.getWithdrawalAssumptions(),
                current.getDeathScenarioAssumptions(), current.getProjectionLengthYears(), current.getProjectionStartDate(),
                current.getStateTaxAssumptions()));
        var projection = new ProjectionEngine().project(plan);
        var charts = ProjectionChartModel.from(projection.getYears(), List.of(),
                com.daviddunn.retirementplanner.domain.breakeven.BreakEvenPlanSummary.from(plan.getHousehold()),
                plan.getAccountPortfolio().getAccounts());
        var report = new ProjectionPdfReport("Reduction source", charts, BigDecimal.ZERO, BigDecimal.ZERO, null);
        Path file = Path.of("target", "projection-reduction-disclosure.pdf");
        Files.createDirectories(file.getParent());
        new ProjectionPdfExporter().export(plan, projection, List.of(), report, file);
        try (var document = Loader.loadPDF(file.toFile())) {
            String text = new PDFTextStripper().getText(document);
            assertTrue(text.contains("Social Security benefit reduction"));
            assertTrue(text.contains("22% beginning 2032"));
        }
    }

    @Test void projectionPdfLabelsFrozenInheritanceChoiceAsPlanningOnly() throws Exception {
        var plan = ProjectionChartReconciliationTest.roundingPlan();
        var projection = new ProjectionEngine().project(plan);
        var charts = ProjectionChartModel.from(projection.getYears(), List.of(),
                com.daviddunn.retirementplanner.domain.breakeven.BreakEvenPlanSummary.from(plan.getHousehold()),
                plan.getAccountPortfolio().getAccounts());
        var report = new ProjectionPdfReport("Synthetic planning disclosure", charts, BigDecimal.ZERO, BigDecimal.ZERO, null,
                "SPOUSE AS BENEFICIARY. Saved for future use. Current projections use legacy inheritance calculations.");
        Path file = Path.of("target", "projection-inheritance-planning-disclosure.pdf");
        new ProjectionPdfExporter().export(plan, projection, List.of(), report, file);
        try (var document = Loader.loadPDF(file.toFile())) {
            String text = new PDFTextStripper().getText(document);
            assertTrue(text.contains("SPOUSE AS BENEFICIARY"));
            assertTrue(text.contains("Saved for future use"));
            assertTrue(text.replaceAll("\\s+", " ").contains("legacy inheritance calculations"));
        }
    }
    @Test void materialCompositionFailureKeepsTotalAndExistingBaselineValues() throws Exception {
        var plan = ProjectionChartReconciliationTest.roundingPlan();
        var year = com.daviddunn.retirementplanner.testutil.ProjectionYearBuilder.aProjectionYear()
                .withCalendarYear(2027).withEndingInvestableAssets(100).build();
        var projection = new Projection(); projection.addYear(year);
        var charts = ProjectionChartModel.from(projection.getYears(), List.of(), null, plan.getAccountPortfolio().getAccounts());
        var value = new BigDecimal("1234.56");
        var comparison = new com.daviddunn.retirementplanner.domain.baseline.ProjectionComparison(2027,
                value, value, value, value, value, value, value, value, value, value, value, value, value, value);
        var report = new ProjectionPdfReport("Fallback and Baseline fixture", charts, BigDecimal.ZERO, value, comparison);
        Path file = Path.of("target", "projection-pdf-preview", "fallback-baseline.pdf");
        Files.createDirectories(file.getParent());
        new ProjectionPdfExporter().export(plan, projection, List.of(), report, file);
        try (var doc = Loader.loadPDF(file.toFile())) {
            String text = new PDFTextStripper().getText(doc);
            assertTrue(text.contains("Detailed asset composition is unavailable for this projection."));
            assertTrue(text.contains("BASELINE COMPARISON - 2027"));
            assertTrue(text.contains("$1,234.56"));
            assertTrue(text.contains("Investable After-Tax Estate"));
            assertEquals(13, text.split("PROJECTION CHARTS", -1).length - 1);
            javax.imageio.ImageIO.write(new PDFRenderer(doc).renderImageWithDPI(0, 110), "png",
                    file.resolveSibling("baseline-summary.png").toFile());
        }
    }
    @Test void detachedProjectionCaptureRendersTheSamePdfContentWithoutReprojecting() throws Exception {
        var plan = ProjectionChartReconciliationTest.roundingPlan();
        var projection = new ProjectionEngine().project(plan);
        var assets = new NonInvestableAssetProjectionService().project(plan.getNonInvestableAssets(),
                projection.getStartYear(), projection.getEndYear());
        var report = new ProjectionPdfReport("Frozen identity", ProjectionChartModel.from(projection.getYears(),
                assets, com.daviddunn.retirementplanner.domain.breakeven.BreakEvenPlanSummary.from(plan.getHousehold()),
                plan.getAccountPortfolio().getAccounts()), BigDecimal.ZERO, BigDecimal.ZERO, null);
        var isolatedPlan = new com.daviddunn.retirementplanner.app.socialsecurity.RetirementPlanScenarioCopyService().copy(plan);
        var isolatedProjection = com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot
                .capture(projection).restoreProjection();
        Path first = Path.of("target", "projection-pdf-preview", "direct-capture.pdf");
        Path second = Path.of("target", "projection-pdf-preview", "detached-capture.pdf");
        Files.createDirectories(first.getParent());
        new ProjectionPdfExporter().export(plan, projection, assets, report, first);
        new ProjectionPdfExporter().export(isolatedPlan, isolatedProjection, assets, report, second);
        try (var direct = Loader.loadPDF(first.toFile()); var detached = Loader.loadPDF(second.toFile())) {
            assertEquals(new PDFTextStripper().getText(direct), new PDFTextStripper().getText(detached));
            assertEquals(direct.getNumberOfPages(), detached.getNumberOfPages());
        }
    }
    }
