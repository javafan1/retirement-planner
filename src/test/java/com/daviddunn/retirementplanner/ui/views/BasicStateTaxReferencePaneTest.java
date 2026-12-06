package com.daviddunn.retirementplanner.ui.views;

import com.daviddunn.retirementplanner.app.montecarlo.MonteCarloPlanDocument;
import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisFingerprintService;
import com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions.Review;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;
import com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult;
import com.daviddunn.retirementplanner.persistence.BasicStateTaxReferenceReader;
import com.daviddunn.retirementplanner.persistence.BasicStateTaxReferenceReader.Availability;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.persistence.TestStateReferenceCatalogs;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Optional;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.*;

class BasicStateTaxReferencePaneTest {
    @BeforeAll
    static void startFx() throws Exception {
        AssumptionsViewTest.startFx();
    }

    @ParameterizedTest
    @ValueSource(strings = {"light", "dark"})
    void suggestionsRestoreAndResidenceChangesStayInTheEditor(String theme, @TempDir Path directory) throws Exception {
        var plan = predecessor("basic").restoreExecutionPlan();
        select(plan, StateTaxJurisdiction.FL);
        var catalog = TestStateReferenceCatalogs.representative(TestStateReferenceCatalogs.representativeJson());
        var preview = new AtomicReference<String>();
        var confirm = new AtomicBoolean(false);
        AssumptionsViewTest.fx(() -> {
            var pane = new BasicStateTaxEstimatorPane(() -> new Availability(Optional.of(catalog), ""), text -> {
                preview.set(text);
                return confirm.get();
            });
            open(pane, plan, theme);
            var rate = field(pane, "rate");
            assertEquals("0", rate.getText());
            assertNull(plan.getBasicStateTaxEstimatorAssumptions(), "Reference suggestions are unsaved");
            assertTrue(label(pane, "reference-status").contains("2025"));
            assertTrue(label(pane, "reference-guidance").contains("Social Security: excluded"));
            rate.setText("2.7500");
            ((CheckBox) pane.lookup("#basic-state-indexing")).setSelected(false);
            button(pane, "accept").fire();
            var accepted = plan.getBasicStateTaxEstimatorAssumptions();
            assertEquals(new BigDecimal("2.7500"), accepted.planningRate());
            select(plan, StateTaxJurisdiction.MI);
            pane.load(plan);
            assertTrue(label(pane, "status").startsWith("Residence mismatch"));
            assertTrue(label(pane, "reference-guidance").contains("pension conditional"));
            assertTrue(label(pane, "reference-guidance").contains("Review required"));
            assertEquals("2.7500", rate.getText());
            button(pane, "restore-reference").fire();
            assertTrue(preview.get().contains("2.7500 → 4.1250"));
            assertTrue(preview.get().contains("unresolved"));
            assertEquals("2.7500", rate.getText());
            assertEquals(accepted, plan.getBasicStateTaxEstimatorAssumptions());

            confirm.set(true);
            button(pane, "restore-reference").fire();
            assertEquals("4.1250", rate.getText());
            assertTrue(field(pane, "pension").getText().isBlank());
            assertTrue(field(pane, "pretax").getText().isBlank());
            assertFalse(((CheckBox) pane.lookup("#basic-state-indexing")).isSelected());
            assertEquals(accepted, plan.getBasicStateTaxEstimatorAssumptions());
            button(pane, "accept").fire();
            assertEquals(accepted, plan.getBasicStateTaxEstimatorAssumptions(), "Incomplete suggestions cannot replace accepted settings");

            field(pane, "pension").setText("13.000");
            field(pane, "pretax").setText("45");
            field(pane, "conversion").setText("67");
            button(pane, "accept").fire();
            var edited = plan.getBasicStateTaxEstimatorAssumptions();
            assertEquals(Review.ACCEPTED, edited.review());
            assertEquals(StateTaxJurisdiction.MI, edited.jurisdiction());
            assertEquals(new BigDecimal("13.000"), edited.pensionAnnuityInclusion());
            var file = directory.resolve("synthetic-plan.json");
            var repository = new JsonRetirementPlanRepository();
            repository.save(plan, file);
            var reopened = repository.load(file);
            pane.load(reopened);
            assertEquals(edited, reopened.getBasicStateTaxEstimatorAssumptions());
            assertEquals("13.000", field(pane, "pension").getText());
        });
    }

    @Test
    void advancedAndFederalOnlyPricingDoNotNeedTheCatalog() throws Exception {
        var advanced = predecessor("advanced").restoreExecutionPlan();
        var engine = new ProjectionEngine();
        var expected = RetainedProjectionSnapshot.capture(engine.project(advanced));
        AssumptionsViewTest.fx(() -> {
            var pane = new BasicStateTaxEstimatorPane(() -> {
                throw new AssertionError("Advanced editor accessed the Basic catalog");
            }, preview -> false);
            open(pane, advanced, "light");
            assertFalse(pane.isVisible());
            select(advanced, StateTaxJurisdiction.FL);
            pane.load(advanced);
            select(advanced, StateTaxJurisdiction.MI);
            pane.load(advanced);
            assertEquals(expected, RetainedProjectionSnapshot.capture(engine.project(advanced)));
            select(advanced, StateTaxJurisdiction.CO);
            var failure = assertThrows(IllegalArgumentException.class, () -> engine.project(advanced));
            assertEquals("Unsupported production state tax jurisdiction.", failure.getMessage());
            assertInstanceOf(ProjectionExecutionResult.Completed.class, engine.projectFederalOnly(advanced));

            var basic = predecessor("basic").restoreExecutionPlan();
            var off = engine.projectFederalOnly(basic);
            var unavailable = new BasicStateTaxEstimatorPane(
                    () -> new Availability(Optional.empty(), "State reference catalog unavailable."), p -> false);
            open(unavailable, basic, "light");
            assertTrue(label(unavailable, "reference-status").contains("unavailable"));
            assertTrue(button(unavailable, "restore-reference").isDisabled());
            assertEquals(frozenOff(off), frozenOff(engine.projectFederalOnly(basic)));
        });
    }

    @ParameterizedTest
    @ValueSource(strings = {"light", "dark"})
    void productionCatalogInitializesDraftsAndPreservesAcceptedValues(String theme, @TempDir Path directory) throws Exception {
        var plan = predecessor("basic").restoreExecutionPlan();
        select(plan, StateTaxJurisdiction.FL);
        AssumptionsViewTest.fx(() -> {
            var confirmed = new AtomicBoolean();
            var preview = new AtomicReference<String>();
            var pane = new BasicStateTaxEstimatorPane(BasicStateTaxReferenceReader::loadBundled, text -> {
                preview.set(text);
                return confirmed.get();
            });
            open(pane, plan, theme);
            assertEquals("0", field(pane, "rate").getText());
            assertEquals("0", field(pane, "social-security").getText());
            assertTrue(label(pane, "reference-status").contains("2025"));
            assertNull(plan.getBasicStateTaxEstimatorAssumptions());
            field(pane, "rate").setText("1.2300");
            button(pane, "save-draft").fire();
            assertEquals(Review.DRAFT, plan.getBasicStateTaxEstimatorAssumptions().review());
            button(pane, "accept").fire();
            var saved = plan.getBasicStateTaxEstimatorAssumptions();
            assertEquals(Review.ACCEPTED, saved.review());
            var repository = new JsonRetirementPlanRepository();
            var file = directory.resolve("synthetic-production-reference.json");
            repository.save(plan, file);
            var reopened = repository.load(file);
            pane.load(reopened);
            assertEquals(saved, reopened.getBasicStateTaxEstimatorAssumptions());
            assertEquals("1.2300", field(pane, "rate").getText());

            select(plan, StateTaxJurisdiction.MI);
            pane.load(plan);
            assertTrue(label(pane, "status").startsWith("Residence mismatch"));
            assertTrue(label(pane, "reference-guidance").contains("4.25"));
            assertTrue(label(pane, "reference-guidance").contains("pension conditional"));
            button(pane, "restore-reference").fire();
            assertTrue(preview.get().contains("1.2300"));
            assertTrue(preview.get().contains("unresolved"));
            assertEquals("1.2300", field(pane, "rate").getText());
            confirmed.set(true);
            button(pane, "restore-reference").fire();
            assertEquals("4.25", field(pane, "rate").getText());
            assertEquals("0", field(pane, "social-security").getText());
            assertTrue(field(pane, "pension").getText().isBlank());
            assertEquals(saved, plan.getBasicStateTaxEstimatorAssumptions());

            var other = predecessor("basic").restoreExecutionPlan();
            select(other, StateTaxJurisdiction.CA);
            pane.load(other);
            assertTrue(field(pane, "rate").getText().isBlank());
            assertEquals("0", field(pane, "social-security").getText());
            var conditional = predecessor("basic").restoreExecutionPlan();
            select(conditional, StateTaxJurisdiction.CT);
            pane.load(conditional);
            assertTrue(field(pane, "social-security").getText().isBlank());
            assertTrue(label(pane, "reference-guidance").contains("Social Security: conditional"));
            var workspace = pane.getScene().getRoot();
            workspace.resize(390, 900);
            workspace.layout();
            var guidance = (Label) pane.lookup("#basic-state-reference-guidance");
            assertTrue(guidance.isWrapText());
            assertTrue(guidance.getWidth() > 0 && guidance.getWidth() <= 390);
            assertTrue(guidance.getHeight() > 35, "Conditional guidance wraps in a narrow workspace");
            other.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
            pane.load(other);
            assertFalse(pane.isVisible());
            other.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
            pane.load(other);
            assertTrue(pane.isVisible());
            assertNull(other.getBasicStateTaxEstimatorAssumptions());
        });
    }

    @Test
    void installedCatalogVersionCannotReplaceAcceptedInputsOrRepriceCurrentResults() throws Exception {
        var plan = predecessor("basic").restoreExecutionPlan();
        var engine = new ProjectionEngine();
        var expected = RetainedProjectionSnapshot.capture(engine.project(plan));
        var advancedExpected = RetainedProjectionSnapshot.capture(engine.project(predecessor("advanced").restoreExecutionPlan()));
        var advancedOff = frozenOff(engine.projectFederalOnly(predecessor("advanced").restoreExecutionPlan()));
        var off = frozenOff(engine.projectFederalOnly(plan));
        var document = CompleteProjectionSnapshot.freeze(plan);
        var monteCarlo = MonteCarloPlanDocument.capture(plan);
        var fingerprints = new AnalysisFingerprintService();
        var socialSecurity = fingerprints.fingerprint(AnalysisKind.COUPLE_EXHAUSTIVE, plan, AnalysisFingerprintService.Inputs.none());
        String source = TestStateReferenceCatalogs.representativeJson();
        var first = TestStateReferenceCatalogs.representative(source);
        var updated = TestStateReferenceCatalogs.representative(source.replace("synthetic-test-1", "synthetic-test-2")
                .replace("4.1250", "6.7500"));
        AssumptionsViewTest.fx(() -> {
            var originalPane = new BasicStateTaxEstimatorPane(() -> new Availability(Optional.of(first), ""), p -> true);
            open(originalPane, plan, "light");
            field(originalPane, "rate").setText("3.9900");
            field(originalPane, "pension").setText("25.0");
            field(originalPane, "pretax").setText("35.0");
            field(originalPane, "conversion").setText("45.0");
            button(originalPane, "accept").fire();
            var saved = plan.getBasicStateTaxEstimatorAssumptions();
            assertNotNull(saved);
            plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
            originalPane.load(plan);
            assertEquals(advancedExpected, RetainedProjectionSnapshot.capture(engine.project(plan)));
            plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
            var newerPane = new BasicStateTaxEstimatorPane(() -> new Availability(Optional.of(updated), ""), p -> true);
            open(newerPane, plan, "dark");
            assertTrue(label(newerPane, "reference-status").contains("synthetic-test-2"));
            assertTrue(label(newerPane, "reference-guidance").contains("6.7500"));
            assertEquals("3.9900", field(newerPane, "rate").getText());
            plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
            newerPane.load(plan);
            assertFalse(newerPane.isVisible());
            assertEquals(advancedExpected, RetainedProjectionSnapshot.capture(engine.project(plan)));
            plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
            newerPane.load(plan);
            assertEquals(saved, plan.getBasicStateTaxEstimatorAssumptions());
            assertEquals(expected, RetainedProjectionSnapshot.capture(engine.project(plan)));
            assertEquals(off, frozenOff(engine.projectFederalOnly(plan)));
            assertEquals(document, CompleteProjectionSnapshot.freeze(plan));
            assertEquals(monteCarlo, MonteCarloPlanDocument.capture(plan));
            assertEquals(socialSecurity, fingerprints.fingerprint(AnalysisKind.COUPLE_EXHAUSTIVE,
                    plan, AnalysisFingerprintService.Inputs.none()));
            var installedPane = new BasicStateTaxEstimatorPane();
            open(installedPane, plan, "light");
            assertTrue(label(installedPane, "reference-status").contains("2025"));
            assertEquals(saved, plan.getBasicStateTaxEstimatorAssumptions());
            assertEquals(expected, RetainedProjectionSnapshot.capture(engine.project(plan)));
            assertEquals(off, frozenOff(engine.projectFederalOnly(plan)));
            plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
            installedPane.load(plan);
            assertFalse(installedPane.isVisible());
            assertEquals(advancedExpected, RetainedProjectionSnapshot.capture(engine.project(plan)));
            assertEquals(advancedOff, frozenOff(engine.projectFederalOnly(plan)));
            plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
            assertEquals(document, CompleteProjectionSnapshot.freeze(plan));
        });
    }

    private static void open(BasicStateTaxEstimatorPane pane, RetirementPlan plan, String theme) {
        var root = new VBox(pane);
        var scene = new Scene(root);
        scene.getStylesheets().add(BasicStateTaxReferencePaneTest.class.getResource("/css/theme-" + theme + ".css").toExternalForm());
        pane.load(plan);
        pane.setExpanded(true);
        root.applyCss();
        var details = (TitledPane) pane.lookup("#basic-state-details");
        if (pane.isVisible()) details.setExpanded(true);
        root.applyCss();
    }

    private static RetainedProjectionSnapshot frozenOff(ProjectionExecutionResult result) {
        return RetainedProjectionSnapshot.captureFederalOnly(assertInstanceOf(ProjectionExecutionResult.Completed.class, result));
    }

    private static void select(RetirementPlan plan, StateTaxJurisdiction state) {
        plan.setPlanningAssumptions(plan.getPlanningAssumptions().withStateTaxAssumptions(StateTaxAssumptions.simplified(state)));
    }

    private static CompleteProjectionSnapshot predecessor(String mode) throws Exception {
        var mapper = new ObjectMapper().registerModule(new JavaTimeModule());
        try (var input = BasicStateTaxReferencePaneTest.class.getResourceAsStream("/state-est-b0/michigan-" + mode + ".json")) {
            return mapper.readValue(input, CompleteProjectionSnapshot.class);
        }
    }

    private static TextField field(BasicStateTaxEstimatorPane pane, String name) {
        return (TextField) pane.lookup("#basic-state-" + name);
    }

    private static Button button(BasicStateTaxEstimatorPane pane, String name) {
        return (Button) pane.lookup("#basic-state-" + name);
    }

    private static String label(BasicStateTaxEstimatorPane pane, String name) {
        return ((Label) pane.lookup("#basic-state-" + name)).getText();
    }
}
