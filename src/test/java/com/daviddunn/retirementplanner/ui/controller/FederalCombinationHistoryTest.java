package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.FederalOnlyExecutionTest;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.ui.views.CompatibilityLedger;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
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
    @org.junit.jupiter.params.provider.CsvSource({
            "L01,2,false", "L03,2,false", "I02null,4,false", "I02bas,4,false", "I02adv,4,true",
            "L03,9,false", "I02null,10,true"})
    void ordinarySchedulesRetainTheAppliedWindowAndHouseholdCutoff(
            String route, int version, boolean preference) throws Exception {
        var id = route + "-MI-coupleSpouseDiesRmdConvertSched" + (version >= 9 ? "Broker" : "");
        var plan = bothAlive(new CompatibilityFixtures(directory).create(id).plan());
        try (var session = new TaxCompatibilityTest.Session(directory, preference)) {
            var result = session.observe(id, new CompatibilityFixtures.Scenario(plan, preference));
            assertEquals(version, result.get("authority"), result::toString);
            var accepted = session.controller.getAcceptedProjectionSnapshot();
            assertFalse(accepted.federalSuccessionApplied());
            assertTrue(accepted.rothSchedulingDisclosure().contains("household RMDs"));
            assertTrue(accepted.rothSchedulingDisclosure().contains("Original sources only"));
            var years = accepted.restoreProjection().getYears();
            assertEquals(List.of(0, 25000, 25000, 25000),
                    years.stream().map(y -> y.getRothConversion().intValueExact()).toList());
            for (var year : years) {
                var receipt = year.getIncomeSources().stream().flatMap(s -> s.niit().stream()).findFirst();
                assertEquals(!route.equals("L01"), receipt.isPresent());
                receipt.ifPresent(n -> assertEquals(version >= 9, n.boundedExclusions() != null));
            }
            rejectChangedWindow(accepted);
            StateAdmissionTest.verifyHistory(directory, session.controller, accepted);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"positive", "positiveClean", "positiveTarget", "positiveCleanTarget",
            "productConvert-SEP_IRA-PRIMARY",
            "productConvert-SIMPLE_IRA-PRIMARY", "productConvertClosed-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY",
            "productConvertAvailable-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY",
            "productConvertAvailable-TRADITIONAL_401K-PRIMARY", "productConvertAvailable-TRADITIONAL_403B-PRIMARY",
            "productConvert-ROLLOVER_IRA-PRIMARY", "singleConvertBroker", "singleConvert"})
    void oneTimeV1MatchesTheEstablishedOrdinaryWorker(String profile) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        for (var route : List.of("L03", "I02null", "I02bas", "I02adv")) {
            String id = route + "-MI-" + profile;
            var scenario = fixtures.create(id);
            var plan = scenario.plan();
            if (profile.endsWith("Target")) {
                plan.setRothConversionRequest(new RothConversionRequest(true, 2030, BigDecimal.ZERO,
                        RothConversionStopRule.NEVER, RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET,
                        RothConversionFrequency.ONE_TIME, new BigDecimal("267800")));
            }
            var request = plan.getRothConversionRequest();
            try (var session = new TaxCompatibilityTest.Session(directory, false)) {
                var reference = session.observe(id, scenario);
                assertEquals("CALCULATED", reference.get("outcome"), () -> id + reference.get("msg"));
                var original = session.controller.getAcceptedProjectionSnapshot();
                var scheduled = original.restoreExecutionPlan();
                scheduled.setRothConversionRequest(new RothConversionRequest(true, request.getStartYear(),
                        request.getAnnualAmount(), null, request.getStrategy(), request.getFrequency(),
                        request.getCustomTargetTaxableIncome(), new RothConversionRequest.Scheduling(1,
                                request.getStartYear(), RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR)));
                var setup = RothConversionConfiguration.scheduling(scheduled, true);
                assertTrue(setup.supported(), () -> id + setup.guidance());
                assertFalse(setup.survivorIra());
                var current = session.observe(id, new CompatibilityFixtures.Scenario(scheduled, false));
                for (String field : List.of("authority", "schema", "rows", "evidence", "replay", "ledgerDigest")) {
                    assertEquals(reference.get(field), current.get(field), () -> id + " " + field + current.get("msg"));
                }
                var snapshot = session.controller.getAcceptedProjectionSnapshot();
                assertEquals(original.annual(), snapshot.annual());
                var first = snapshot.restoreProjection().getFirstYear();
                var receipt = com.daviddunn.retirementplanner.domain.projection.BoundedNiitProjectionTest.niit(first);
                assertEquals(first.getAdjustedGrossIncome(), receipt.magi());
                if (profile.startsWith("positive")) {
                    assertEquals(21888, receipt.tax().movePointRight(2).intValueExact());
                    assertEquals(5760, receipt.taxableAnnuities().intValueExact());
                    if (profile.endsWith("Target")) {
                        assertTrue(first.getFederalTaxableIncome().subtract(new BigDecimal("267800")).abs()
                                .compareTo(new BigDecimal("0.01")) <= 0);
                    } else {
                        assertEquals(294240, first.getRothConversion().intValueExact());
                        assertEquals(profile.equals("positiveClean") ? 1410960 : 1063920,
                                first.getAnnualMedicarePremium().movePointRight(2).intValueExact());
                    }
                } else {
                    assertEquals(profile.contains("Closed") ? 0 : 25000, first.getRothConversion().intValueExact());
                    assertEquals(0, receipt.tax().signum());
                }
            }
        }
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
        var original = snapshot.inputsDocument();
        var changed = original.replace("\"conversionEndYear\":2037", "\"conversionEndYear\":2036")
                .replace("\\\"conversionEndYear\\\":2037", "\\\"conversionEndYear\\\":2036");
        assertNotEquals(original, changed);
        var failure = assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot(
                snapshot.version(), snapshot.id(), snapshot.owner(), snapshot.sourcePlanId(), snapshot.acceptedAt(),
                changed, CompleteProjectionSnapshot.digest(changed), snapshot.provenance(),
                snapshot.annual(), snapshot.nonInvestable(), snapshot.summary(), snapshot.people()));
        assertTrue(failure.getMessage().contains(snapshot.independentTaxPolicy()
                ? "differs from frozen economic replay" : "replay"), failure::getMessage);
    }
}
