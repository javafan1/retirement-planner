package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.ConditionalBenefitExecutionSemantics;
import com.daviddunn.retirementplanner.app.projection.PensionSelectionSemantics;
import com.daviddunn.retirementplanner.app.projection.SpousalInheritancePlanningEvidence;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.*;

class FederalRetirementFoundationTest {
    @Test
    void advancedDesktopRequestRefusesWithoutReplacingThePriorFederalGraph(@TempDir java.nio.file.Path directory)
            throws Exception {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, true, 2040, "202000", "246000");
        for (var account : java.util.List.copyOf(plan.getAccountPortfolio().getAccounts())) {
            if (account.getType() == AccountType.ROTH_IRA) plan.getAccountPortfolio().removeAccount(account);
        }
        var controller = new ApplicationController();
        controller.newPlan(plan);
        assertNotNull(controller.getCurrentProjection());
        var accepted = controller.getAcceptedProjectionSnapshot();
        assertEquals(15, accepted.annual().schemaVersion());
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        controller.markModified();
        controller.invalidateProjection();
        assertEquals(SpousalIraRmdUnavailable.Reason.MODE_INTEGRATION_UNAVAILABLE,
                assertThrows(SpousalIraRmdUnavailable.class, controller::getCurrentProjection).reason());
        assertSame(accepted, controller.getAcceptedProjectionSnapshot());
        var pdf = directory.resolve("synthetic-federal-snapshot.pdf");
        new com.daviddunn.retirementplanner.app.export.ProjectionPdfExporter().export(accepted.restoreExecutionPlan(),
                accepted.restoreProjection(), accepted.restoreNonInvestable(),
                new com.daviddunn.retirementplanner.app.export.ProjectionPdfReport("Synthetic federal history",
                        accepted.chart(), java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO, null,
                        accepted.inheritancePlanningDisclosure()), pdf);
        try (var document = org.apache.pdfbox.Loader.loadPDF(pdf.toFile())) {
            var contents = new org.apache.pdfbox.text.PDFTextStripper().getText(document);
            assertTrue(contents.contains(FederalRetirementIntegration.POLICY));
            assertTrue(contents.contains("Florida Basic deterministic integration"));
        }
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void frozenFederalReplayMatchesLegacyAndRejectsInvalidPolicyEvidence(boolean primaryDies, boolean beneficiary)
            throws Exception {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, 2040, "202000", "246000");
        for (var account : java.util.List.copyOf(plan.getAccountPortfolio().getAccounts())) {
            if (account.getType() == AccountType.ROTH_IRA) plan.getAccountPortfolio().removeAccount(account);
        }
        var engine = new ProjectionEngine();
        var decision = engine.federalRetirementDecision(plan);
        assertEquals(FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED, decision.status());
        assertTrue(decision.deathYearMinimumPolicy());
        for (var state : new StateTaxJurisdiction[]{StateTaxJurisdiction.FL, StateTaxJurisdiction.MI}) {
            for (var mode : FinancialCalculationMode.values()) {
                var before = plan.getPlanningAssumptions();
                plan.setPlanningAssumptions(before.withStateTaxAssumptions(StateTaxAssumptions.simplified(state)));
                plan.setFinancialCalculationMode(mode);
                assertEquals(decision, engine.federalRetirementDecision(plan));
                if (state == StateTaxJurisdiction.MI || mode == FinancialCalculationMode.ADVANCED) {
                    var refusal = assertThrows(SpousalIraRmdUnavailable.class,
                            () -> FederalRetirementIntegration.requireFloridaBasic(plan, decision));
                    assertEquals(state == StateTaxJurisdiction.MI
                            ? SpousalIraRmdUnavailable.Reason.STATE_INTEGRATION_UNAVAILABLE
                            : SpousalIraRmdUnavailable.Reason.MODE_INTEGRATION_UNAVAILABLE, refusal.reason());
                }
                plan.setPlanningAssumptions(before);
            }
        }
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        var legacy = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                ProjectionEngine.forAuthorizedSurvivorFunding().projectSpousalIraDeathYear(plan));
        var next = assertInstanceOf(ProjectionExecutionResult.Completed.class, engine.projectFederalTraditionalIra(plan));
        assertEquals(RetainedProjectionSnapshot.captureFederalTraditionalIra(legacy.projection()),
                RetainedProjectionSnapshot.captureFederalTraditionalIra(next.projection()));
        assertReplay(plan, next.projection());
    }

    private static void assertReplay(RetirementPlan plan, Projection projection) throws Exception {
        var controller = new ApplicationController();
        controller.newPlan(plan);
        assertNotNull(controller.getCurrentProjection());
        var control = controller.getAcceptedProjectionSnapshot();
        var annual = RetainedProjectionSnapshot.captureFederalTraditionalIra(projection);
        var election = plan.getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance();
        var stamp = CompleteProjectionSnapshot.federalTraditionalIraStamp(plan);
        var calculation = ConditionalBenefitExecutionSemantics.completed(plan, control.inputsDocument(), annual,
                PensionSelectionSemantics.PROVENANCE + stamp);
        var provenance = SpousalInheritancePlanningEvidence.completed(election, control.inputsDocument(), annual, calculation);
        var federal = snapshot(control, annual, provenance);
        assertEquals(annual, RetainedProjectionSnapshot.captureFederalTraditionalIra(federal.restoreProjection()));
        assertEquals(control.id(), federal.id());
        assertThrows(IllegalArgumentException.class, () -> snapshot(control, annual, provenance.replace(stamp, "")));
        assertThrows(IllegalArgumentException.class, () -> snapshot(control, annual, provenance + stamp));
        assertThrows(IllegalArgumentException.class, () -> snapshot(control, annual,
                provenance.replace(FederalRetirementIntegration.PROFILE, "UNKNOWN")));
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper()
                .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
                .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                .setNodeFactory(com.fasterxml.jackson.databind.node.JsonNodeFactory.withExactBigDecimals(true));
        for (String change : java.util.List.of("balance", "receipt", "recipient", "occurrence")) {
            var graph = mapper.readTree(mapper.writeValueAsBytes(annual));
            var year = graph.path("years").get(0);
            if (change.equals("balance")) {
                var balance = (com.fasterxml.jackson.databind.node.ObjectNode) year.path("balances").get(0);
                balance.put("endingBalance", balance.get("endingBalance").decimalValue().add(java.math.BigDecimal.ONE));
            } else {
                var rows = (com.fasterxml.jackson.databind.node.ArrayNode) year.path("sources");
                for (int i = 0; i < rows.size(); i++) {
                    var row = (com.fasterxml.jackson.databind.node.ObjectNode) rows.get(i);
                    if (!row.path("successorRmdTreatment").asText().equals("MODELED_SPOUSAL_DEATH_YEAR_IRA_V1")) continue;
                    if (change.equals("receipt")) rows.remove(i);
                    if (change.equals("recipient")) row.put("owner", row.path("owner").asText().equals("PRIMARY") ? "SPOUSE" : "PRIMARY");
                    if (change.equals("occurrence")) {
                        var account = (com.fasterxml.jackson.databind.node.ObjectNode) row.path("account");
                        account.put("account", 1 - account.path("account").asInt());
                    }
                    break;
                }
            }
            var forged = mapper.treeToValue(graph, RetainedProjectionSnapshot.class);
            assertNotEquals(annual, forged);
            var forgedCalculation = ConditionalBenefitExecutionSemantics.completed(plan, control.inputsDocument(), forged,
                    PensionSelectionSemantics.PROVENANCE + stamp);
            var forgedProvenance = SpousalInheritancePlanningEvidence.completed(election, control.inputsDocument(), forged,
                    forgedCalculation);
            assertTrue(assertThrows(IllegalArgumentException.class, () -> snapshot(control, forged, forgedProvenance))
                    .getMessage().contains("independent replay"));
        }
    }

    private static CompleteProjectionSnapshot snapshot(CompleteProjectionSnapshot control,
            RetainedProjectionSnapshot annual, String provenance) {
        return new CompleteProjectionSnapshot(control.version(), control.id(), control.owner(), control.sourcePlanId(),
                control.acceptedAt(), control.inputsDocument(), control.inputDigest(), provenance, annual,
                control.nonInvestable(), control.summary(), control.people());
    }
}
