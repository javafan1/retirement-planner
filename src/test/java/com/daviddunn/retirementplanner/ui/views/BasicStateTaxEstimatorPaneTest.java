package com.daviddunn.retirementplanner.ui.views;

import com.daviddunn.retirementplanner.domain.financial.AccountPortfolio;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions.Review;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.Household;
import com.daviddunn.retirementplanner.domain.model.Person;
import com.daviddunn.retirementplanner.domain.model.PlanningAssumptions;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.scene.layout.VBox;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class BasicStateTaxEstimatorPaneTest {
    @BeforeAll
    static void startFx() throws Exception {
        AssumptionsViewTest.startFx();
    }

    @ParameterizedTest
    @ValueSource(strings = {"light", "dark"})
    void editorValidatesAppliesRevertsAndFollowsAppliedModeAndResidence(String theme) throws Exception {
        AssumptionsViewTest.fx(() -> {
            var plan = new RetirementPlan(new Household(new Person("Synthetic", "Owner", LocalDate.of(1960, 1, 1))),
                    new AccountPortfolio(), new PlanningAssumptions(BigDecimal.ZERO, BigDecimal.ZERO, 1,
                    LocalDate.of(2026, 1, 1)));
            plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
            var view = new AssumptionsView();
            var root = new VBox(view.planningModeView());
            var scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource("/css/theme-" + theme + ".css").toExternalForm());
            view.load(plan);
            root.applyCss();
            var pane = (TitledPane) root.lookup("#basic-state-estimator");
            assertTrue(pane.isVisible());
            assertTrue(pane.isManaged());
            pane.setExpanded(true);
            root.applyCss();
            ((TitledPane) pane.lookup("#basic-state-details")).setExpanded(true);
            root.applyCss();
            var accept = (Button) pane.lookup("#basic-state-accept");
            var saveDraft = (Button) pane.lookup("#basic-state-save-draft");
            var revert = (Button) pane.lookup("#basic-state-revert");
            var status = (Label) pane.lookup("#basic-state-status");
            assertTrue(status.getText().startsWith("Needs review"));
            field(pane, "basic-state-rate").clear();
            accept.fire();
            assertNull(plan.getBasicStateTaxEstimatorAssumptions());
            assertTrue(status.getText().contains("requires a valid decimal number"));

            var rate = field(pane, "basic-state-rate");
            var deduction = field(pane, "basic-state-deduction");
            field(pane, "basic-state-social-security").setText("0.00");
            field(pane, "basic-state-pension").setText("100");
            field(pane, "basic-state-pretax").setText("60.500");
            var conversion = field(pane, "basic-state-conversion");
            assertTrue(conversion.getAccessibleHelp().contains("actually converted to a Roth IRA"));
            conversion.setText("25");
            assertTrue(((CheckBox) pane.lookup("#basic-state-indexing")).isSelected());
            rate.setText("20.01");
            accept.fire();
            assertTrue(status.getText().contains("between 0% and 20%"));
            assertNull(plan.getBasicStateTaxEstimatorAssumptions());
            rate.setText("20.000");
            deduction.setText("-1");
            accept.fire();
            assertTrue(status.getText().contains("nonnegative"));
            deduction.setText("1600.00");
            var apply = (Button) root.lookup("#apply-configuration");
            saveDraft.fire();
            assertNull(plan.getBasicStateTaxEstimatorAssumptions());
            apply.fire();
            assertEquals(Review.DRAFT, plan.getBasicStateTaxEstimatorAssumptions().review());
            accept.fire();
            assertEquals(Review.DRAFT, plan.getBasicStateTaxEstimatorAssumptions().review());
            apply.fire();
            var reviewed = plan.getBasicStateTaxEstimatorAssumptions();
            assertEquals(Review.ACCEPTED, reviewed.review());
            assertEquals(new BigDecimal("20.000"), reviewed.planningRate());
            assertEquals(0, new BigDecimal("25").compareTo(reviewed.rothConversionInclusion()));
            assertTrue(((Label) pane.lookup("#basic-state-summary")).getText().contains("60.500%"));
            rate.setText("0");
            assertTrue(status.getText().startsWith("Needs review"));
            revert.fire();
            assertEquals(reviewed, plan.getBasicStateTaxEstimatorAssumptions());
            assertEquals("20.000", rate.getText());
            rate.setText("1");
            view.cancelChanges();
            assertEquals("20.000", rate.getText());

            plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                    .withStateTaxAssumptions(StateTaxAssumptions.simplified(StateTaxJurisdiction.FL)));
            view.load(plan);
            assertTrue(status.getText().startsWith("Residence mismatch"));
            assertEquals(reviewed, plan.getBasicStateTaxEstimatorAssumptions());
            accept.fire();
            assertEquals(reviewed, plan.getBasicStateTaxEstimatorAssumptions());
            apply.fire();
            var rebound = plan.getBasicStateTaxEstimatorAssumptions();
            assertEquals(StateTaxJurisdiction.FL, rebound.jurisdiction());
            assertEquals(reviewed.planningRate(), rebound.planningRate());

            view.refreshResidenceChoices(false);
            view.load(plan);
            assertFalse(pane.isVisible());
            assertFalse(pane.isManaged());
            assertEquals(rebound, plan.getBasicStateTaxEstimatorAssumptions());
            plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
            view.load(plan);
            assertFalse(pane.isVisible());
            assertFalse(pane.isManaged());
            view.refreshResidenceChoices(true);
            plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
            view.load(plan);
            assertTrue(pane.isVisible());
            assertEquals(rebound, plan.getBasicStateTaxEstimatorAssumptions());
        });
    }

    private static TextField field(TitledPane pane, String id) {
        return (TextField) pane.lookup("#" + id);
    }
}
