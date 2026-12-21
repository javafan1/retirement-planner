package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.FederalOnlyExecutionTest;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.ui.views.CompatibilityLedger;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class FederalCombinationHistoryTest {
    @TempDir Path directory;

    static RetirementPlan bothAlive(RetirementPlan plan) {
        var a = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(a.getEconomicAssumptions(), a.getTaxAssumptions(),
                a.getWithdrawalAssumptions(), new DeathScenarioAssumptions(DeathScenario.BOTH_SURVIVE, null),
                a.getProjectionLengthYears(), a.getProjectionStartDate(), a.getStateTaxAssumptions()));
        return plan;
    }

    @ParameterizedTest
    @ValueSource(strings = {"BothAlive", "Rollover", "RolloverLong", "SixOwner", "SixBeneficiary"})
    void p2ReplaysWithOriginalAccountsAndBothHistoryRoles(String example) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        CompleteProjectionSnapshot reference = null;
        for (var route : List.of("I01null", "I01bas", "I01adv")) {
            var id = route + "-MI-coupleSpouseDiesRmdConvertSched";
            var plan = fixtures.create(id).plan();
            boolean ordinary = example.equals("BothAlive");
            boolean six = example.startsWith("Six");
            boolean beneficiary = example.equals("SixBeneficiary");
            if (six) {
                // Reuse the same rollover authorization IDs across all three raw representations.
                var combined = reference == null ? FederalOnlyExecutionTest.sixFamilyPostRbdPlan(true, beneficiary)
                        : reference.restoreExecutionPlan();
                combined.copyFinancialCalculationModeFrom(plan);
                combined.setIndependentTaxPolicy(plan.getIndependentTaxPolicy());
                plan = combined;
            } else if (ordinary) {
                bothAlive(plan);
            } else {
                FederalOnlyExecutionTest.replaceIraProduct(plan, 1, AccountType.ROLLOVER_IRA);
                var request = plan.getRothConversionRequest();
                var opted = new RothConversionRequest(true, request.getStartYear(), request.getAnnualAmount(), null,
                        request.getStrategy(), request.getFrequency(), null, request.getScheduling(),
                        RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA);
                if (example.equals("RolloverLong")) opted = FederalRothAuthoringTest.extend(plan, true);
                assertTrue(new RothConversionDestinationService().apply(plan, opted).changed());
            }
            var eligibility = RothConversionConfiguration.scheduling(plan, false);
            assertTrue(eligibility.supported(), eligibility::guidance);
            assertEquals(!ordinary && !beneficiary, eligibility.survivorIra());
            var document = CompleteProjectionSnapshot.freeze(plan);
            try (var session = new TaxCompatibilityTest.Session(directory, false)) {
                var outcome = session.observe(example, new CompatibilityFixtures.Scenario(plan, false));
                assertEquals("CALCULATED", outcome.get("outcome"), outcome::toString);
                var snapshot = session.controller.getAcceptedProjectionSnapshot();
                assertEquals(document, snapshot.planDocument());
                assertEquals(4, snapshot.version());
                if (six) {
                    assertEquals("", snapshot.rothSchedulingDisclosure());
                } else {
                    var banner = snapshot.rothSchedulingDisclosure();
                    assertTrue(banner.contains("Applied Roth schedule 2035–" + (example.endsWith("Long") ? 2060 : 2037)), banner);
                    assertEquals(ordinary, banner.contains("household RMDs"));
                    assertEquals(!ordinary, banner.contains("survivor's own RMDs"));
                    assertEquals(!ordinary, banner.contains("Includes eligible survivor-owned"));
                    assertTrue(snapshot.rothConversionDisclosure().contains(example.endsWith("Long")
                            ? "original sources $175,000.00 and successor sources $200,000.00"
                            : "original sources $75,000.00 and successor sources $0.00"));
                }
                assertEquals(six ? 19 : 16, snapshot.annual().schemaVersion());
                assertEquals(!ordinary, snapshot.usesFrozenFederalOwnershipForReporting());
                var ownership = snapshot.annual().traditionalOwnershipForReporting(snapshot);
                var years = snapshot.restoreProjection().getYears();
                if (ordinary) {
                    assertNull(snapshot.annual().rothSuccession());
                    assertTrue(ownership.apply(2036).isEmpty());
                    assertTrue(snapshot.provenance().endsWith("/NO_FEDERAL_SUCCESSION_REQUIRED"));
                    assertEquals(List.of(0, 25000, 25000, 25000),
                            years.stream().map(y -> y.getRothConversion().intValueExact()).toList());
                    rejectChangedWindow(snapshot);
                } else if (six) {
                    assertEquals(AccountOwnership.SPOUSE, ownership.apply(2041).get(1).effectiveRmdRecipient().orElseThrow());
                    assertEquals(60000, years.getFirst().getRequiredMinimumDistribution().intValueExact());
                    assertEquals(350000, snapshot.annual().rothSuccession().transfers().getFirst().amount().intValueExact());
                    assertEquals(beneficiary ? 0 : 3, years.getLast().spousal401kRollovers().size());
                    assertTrue(CompatibilityLedger.capture(snapshot).observation().contains("Tax-free rollover"));
                } else {
                    assertEquals(AccountOwnership.PRIMARY, ownership.apply(2036).get(1).effectiveRmdRecipient().orElseThrow());
                    if (example.equals("RolloverLong")) {
                        FederalRothAuthoringTest.assertOwnerReport(snapshot);
                        assertTrue(years.get(8).getIncomeSources().stream().anyMatch(s -> s.successorConversion().isPresent()
                                && s.account().orElseThrow().type() == AccountType.ROLLOVER_IRA));
                    } else {
                        assertEquals(25000, years.getLast().getRothConversion().intValueExact());
                        CompatibilityLedger.verifySuccession(snapshot);
                    }
                }
                assertTrue(RothConversionConfiguration.same(plan.getRothConversionRequest(),
                        snapshot.restoreInputs().getRothConversionRequest()));
                if (reference == null) reference = snapshot;
                assertEquals(reference.annual(), snapshot.annual());
                assertEquals(reference.summary(), snapshot.summary());
                assertEquals(CompatibilityLedger.capture(reference), CompatibilityLedger.capture(snapshot));
                if (route.equals("I01adv")) {
                    if (Boolean.getBoolean("aledrix.g1h2.fixtures")) {
                        var folder = Files.createDirectories(Path.of("target", "b2g1h2", "windows"));
                        var path = folder.resolve(example + ".json");
                        assertFalse(Files.exists(path), "Use a fresh fixture directory");
                        var controller = session.controller;
                        controller.saveAs(path);
                        controller.getSnapshotCopyCompletion().toCompletableFuture().get(30, TimeUnit.SECONDS);
                        controller.newPlan();
                        controller.open(path);
                        controller.getProjectionRestoration().toCompletableFuture().get(30, TimeUnit.SECONDS);
                        assertEquals(snapshot.annual(), controller.getAcceptedProjectionSnapshot().annual());
                    }
                    StateAdmissionTest.verifyHistory(directory, session.controller, snapshot);
                }
            }
        }
    }

    private static void rejectChangedWindow(CompleteProjectionSnapshot snapshot) {
        var original = CompleteProjectionSnapshot.FrozenIndependentTaxInputs.decode(snapshot.inputsDocument());
        var changed = original.planDocument().replace("\"conversionEndYear\":2037", "\"conversionEndYear\":2036");
        assertNotEquals(original.planDocument(), changed);
        var inputs = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(changed, original.governmentRules(), null);
        var failure = assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot(
                snapshot.version(), snapshot.id(), snapshot.owner(), snapshot.sourcePlanId(), snapshot.acceptedAt(),
                inputs.document(), CompleteProjectionSnapshot.digest(inputs.document()), snapshot.provenance(),
                snapshot.annual(), snapshot.nonInvestable(), snapshot.summary(), snapshot.people()));
        assertTrue(failure.getMessage().contains("differs from frozen economic replay"), failure::getMessage);
    }
}
