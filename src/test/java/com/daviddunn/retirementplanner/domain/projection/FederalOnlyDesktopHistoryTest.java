package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.application.settings.ApplicationTheme;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.persistence.JsonApplicationSettingsRepository;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FederalOnlyDesktopHistoryTest {
    @ParameterizedTest
    @EnumSource(value = StateTaxJurisdiction.class, names = {"FL", "MI", "AR", "AL", "CA"})
    void acceptsOnlyReplayableFederalOnlyGraph(StateTaxJurisdiction state, @TempDir Path directory) throws Exception {
        var settings = new JsonApplicationSettingsRepository(directory.resolve("settings.json"));
        assertTrue(settings.load().isStateLocalIncomeTaxesEnabled());
        var controller = new ApplicationController(new JsonRetirementPlanRepository(), settings);
        setTaxes(controller, false);
        assertFalse(new JsonApplicationSettingsRepository(directory.resolve("settings.json")).load().isStateLocalIncomeTaxesEnabled());
        var plan = SpousalIraDeathYearExecutionTest.opening(true, true, 2040, "202000", "246000");
        for (var account : List.copyOf(plan.getAccountPortfolio().getAccounts())) {
            if (account.getType() == AccountType.ROTH_IRA) plan.getAccountPortfolio().removeAccount(account);
        }
        plan.setPlanningAssumptions(plan.getPlanningAssumptions().withStateTaxAssumptions(StateTaxAssumptions.simplified(state)));
        controller.newPlan(plan);
        var projection = controller.getCurrentProjection();
        assertNotNull(projection);
        var accepted = controller.getAcceptedProjectionSnapshot();
        assertTrue(accepted.federalOnly());
        assertEquals(state, accepted.restoreProjection().getYears().getFirst().getStateTaxJurisdiction());
        assertTrue(accepted.annual().years().stream().allMatch(y -> y.state() == null && y.stateTax().signum() == 0));
        assertFalse(accepted.annual().traditionalOwnershipForReporting(accepted).apply(2040).isEmpty());
        assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot(1, accepted.id(),
                accepted.owner(), accepted.sourcePlanId(), accepted.acceptedAt(), accepted.inputsDocument(),
                accepted.inputDigest(), "federal-only=unknown", accepted.annual(), accepted.nonInvestable(),
                accepted.summary(), accepted.people()));
        if (state == StateTaxJurisdiction.FL) controller.saveCurrentAsBaseline("Synthetic federal-only baseline");
        boolean modified = controller.isModified();
        setTaxes(controller, true);
        assertEquals(modified, controller.isModified());
        assertFalse(controller.currentProjectionTaxPolicyMatches());
        assertEquals(accepted.id(), controller.getAcceptedProjectionSnapshot().id());
        assertTrue(accepted.restoreProjection().getYears().getFirst().stateLocalTaxesDisabled());
        if (state == StateTaxJurisdiction.FL) {
            controller.invalidateProjection();
            // The fresh Basic request is an estimator. Open the original detailed role
            // explicitly so the two different historical tax authorities are exercised.
            assertTrue(controller.selectsFreshBasicEstimate());
            assertSame(projection, controller.getCurrentProjection());
            assertEquals(accepted.id(), controller.getAcceptedProjectionSnapshot().id());
            LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
            assertNotNull(controller.getCurrentProjection());
            var enabled = controller.getAcceptedProjectionSnapshot();
            assertFalse(enabled.federalOnly());
            assertNotEquals(accepted.id(), enabled.id());
            controller.saveAs(directory.resolve("mixed-tax-history.json"));
            controller.getSnapshotCopyCompletion().toCompletableFuture().get();
            for (var expected : List.of(accepted, enabled)) {
                controller.save();
                var swap = controller.prepareProjectionSwap().toCompletableFuture().get();
                assertTrue(controller.commitProjectionSwap(swap));
                assertEquals(expected.id(), controller.getAcceptedProjectionSnapshot().id());
                assertEquals(expected.annual(), controller.getAcceptedProjectionSnapshot().annual());
            }
        }
        if (state == StateTaxJurisdiction.AR) {
            var mapper = new com.fasterxml.jackson.databind.ObjectMapper()
                    .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
            String document = mapper.writeValueAsString(accepted);
            assertEquals(accepted.annual(), mapper.readValue(document, CompleteProjectionSnapshot.class).annual());
            for (String field : List.of("stateTax", "federalTax")) {
                String tampered = document.replaceFirst("\"" + field + "\":-?[0-9]+(?:\\.[0-9]+)?(?:[Ee][+-]?[0-9]+)?",
                        "\"" + field + "\":987654321");
                assertNotEquals(document, tampered);
                assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                        () -> mapper.readValue(tampered, CompleteProjectionSnapshot.class));
            }
            assertFederalHistoryTamperingRefuses(mapper, document);
            var destination = directory.resolve("off-copy.json");
            controller.saveAs(destination);
            var reopened = new ApplicationController(new JsonRetirementPlanRepository(),
                    new JsonApplicationSettingsRepository(directory.resolve("settings.json")));
            reopened.open(destination);
            reopened.getProjectionRestoration().toCompletableFuture().get();
            var stored = reopened.getAcceptedProjectionSnapshot();
            assertEquals(accepted.id(), stored.id());
            assertEquals(accepted.annual(), stored.annual());
            assertFalse(reopened.currentProjectionTaxPolicyMatches());
            var pdf = directory.resolve("off.pdf");
            new com.daviddunn.retirementplanner.app.export.ProjectionPdfExporter().export(stored.restoreExecutionPlan(),
                    stored.restoreProjection(), stored.restoreNonInvestable(),
                    new com.daviddunn.retirementplanner.app.export.ProjectionPdfReport("Synthetic federal history",
                            stored.chart(), java.math.BigDecimal.ZERO, java.math.BigDecimal.ZERO, null,
                            stored.inheritancePlanningDisclosure()), pdf);
            try (var pdfDocument = org.apache.pdfbox.Loader.loadPDF(pdf.toFile())) {
                assertTrue(new org.apache.pdfbox.text.PDFTextStripper().getText(pdfDocument)
                        .contains("State and local income taxes"));
            }
            var csv = directory.resolve("off.csv");
            new com.daviddunn.retirementplanner.app.export.ProjectionCsvExporter().export(
                    stored.restoreProjection(), stored.restoreNonInvestable(), csv);
            assertTrue(java.nio.file.Files.readString(csv).contains("AR,DISABLED"));
        }
    }

    private static void assertFederalHistoryTamperingRefuses(com.fasterxml.jackson.databind.ObjectMapper mapper,
            String document) throws Exception {
        mapper.enable(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
        mapper.setNodeFactory(com.fasterxml.jackson.databind.node.JsonNodeFactory.withExactBigDecimals(true));
        var pristine = mapper.readTree(document);
        var acceptance = mapper.treeToValue(pristine, CompleteProjectionSnapshot.class);
        for (String pointer : List.of("/annual/accounts/0/owner", "/annual/years/0/rmd",
                "/annual/beneficiaryIraObligations/0/divisor", "/annual/years/0/medicare/total",
                "/annual/years/0/taxFunding", "/annual/years/0/roth", "/annual/years/0/balances/0/endingBalance",
                "/summary/ending", "/nonInvestable/0/total")) {
            var key = com.fasterxml.jackson.core.JsonPointer.compile(pointer);
            var tampered = pristine.deepCopy();
            assertFalse(tampered.at(key).isMissingNode(), pointer);
            var parent = (com.fasterxml.jackson.databind.node.ObjectNode) tampered.at(key.head());
            if (pointer.endsWith("/owner")) parent.put(key.last().getMatchingProperty(), "SPOUSE");
            else parent.put(key.last().getMatchingProperty(), new java.math.BigDecimal("987654321"));
            assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                    () -> mapper.treeToValue(tampered, CompleteProjectionSnapshot.class), pointer);
        }
        for (String stamp : List.of(acceptance.provenance().replace("OFF-V1", "OFF-V2"),
                acceptance.provenance().replace("/AR/", "/CA/"),
                acceptance.provenance().replace("/Basic/", "/Advanced/"),
                acceptance.provenance().replace("/false/", "/true/"),
                acceptance.provenance().replace("SPOUSE_AS_BENEFICIARY", "SPOUSE_AS_OWNER"))) {
            assertNotEquals(acceptance.provenance(), stamp);
            var tampered = (com.fasterxml.jackson.databind.node.ObjectNode) pristine.deepCopy();
            tampered.put("provenance", stamp);
            assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                    () -> mapper.treeToValue(tampered, CompleteProjectionSnapshot.class), stamp);
        }
        var settlement = pristine.deepCopy();
        var receipts = (com.fasterxml.jackson.databind.node.ArrayNode) settlement.at("/annual/years/0/sources");
        var inheritedPayment = java.util.stream.StreamSupport.stream(receipts.spliterator(), false)
                .filter(node -> node.hasNonNull("successorRmdTreatment")).findFirst().orElseThrow();
        ((com.fasterxml.jackson.databind.node.ObjectNode) inheritedPayment).put("owner", "PRIMARY");
        assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                () -> mapper.treeToValue(settlement, CompleteProjectionSnapshot.class));

        for (boolean reorder : List.of(false, true)) {
            var alteredYears = pristine.deepCopy();
            var years = (com.fasterxml.jackson.databind.node.ArrayNode) alteredYears.at("/annual/years");
            var first = years.remove(0);
            if (reorder) years.add(first);
            assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                    () -> mapper.treeToValue(alteredYears, CompleteProjectionSnapshot.class));
        }

        var downgraded = pristine.deepCopy();
        ((com.fasterxml.jackson.databind.node.ObjectNode) downgraded.path("annual")).put("schemaVersion", 1);
        assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                () -> mapper.treeToValue(downgraded, CompleteProjectionSnapshot.class));
    }

    @Test
    void swapsFrozenOffRolesAcrossResidenceAndFederalMode(@TempDir Path directory) throws Exception {
        var controller = new ApplicationController(new JsonRetirementPlanRepository(),
                new JsonApplicationSettingsRepository(directory.resolve("settings.json")));
        setTaxes(controller, false);
        var plan = NonqualifiedAnnuityFinancialTest.fixture(true);
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                .withStateTaxAssumptions(StateTaxAssumptions.simplified(StateTaxJurisdiction.CA)));
        controller.newPlan(plan);
        assertNotNull(controller.getCurrentProjection());
        var basic = controller.getAcceptedProjectionSnapshot();
        controller.saveCurrentAsBaseline("Synthetic Basic OFF");
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                .withStateTaxAssumptions(StateTaxAssumptions.simplified(StateTaxJurisdiction.MI)));
        controller.markModified();
        controller.invalidateProjection();
        assertNotNull(controller.getCurrentProjection());
        var advanced = controller.getAcceptedProjectionSnapshot();
        controller.saveAs(directory.resolve("off-roles.json"));
        controller.getSnapshotCopyCompletion().toCompletableFuture().get();
        setTaxes(controller, true);
        for (var expected : List.of(basic, advanced)) {
            controller.save();
            var swap = controller.prepareProjectionSwap().toCompletableFuture().get();
            assertTrue(controller.commitProjectionSwap(swap));
            var stored = controller.getAcceptedProjectionSnapshot();
            assertEquals(expected.id(), stored.id());
            assertEquals(expected.provenance(), stored.provenance());
            assertEquals(expected.annual(), stored.annual());
            assertTrue(stored.federalOnly());
        }
    }

    @Test
    void malformedPreferenceUsesSafeDefaultAndPreservesFile(@TempDir Path directory) throws Exception {
        var file = directory.resolve("settings.json");
        var text = "{\"stateLocalIncomeTaxesEnabled\":\"false\"}";
        java.nio.file.Files.writeString(file, text);
        var settings = new JsonApplicationSettingsRepository(file);
        assertTrue(settings.load().isStateLocalIncomeTaxesEnabled());
        assertFalse(settings.takeWarnings().isEmpty());
        assertEquals(text, java.nio.file.Files.readString(file));
    }

    private static void setTaxes(ApplicationController controller, boolean enabled) throws Exception {
        controller.getSettingsService().savePreferences(ApplicationTheme.DARK, null, null, false,
                FinancialCalculationMode.BASIC, enabled).toCompletableFuture().get();
    }
}
