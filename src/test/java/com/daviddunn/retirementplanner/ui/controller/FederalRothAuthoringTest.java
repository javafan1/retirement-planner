package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.FinancialCapabilityResolution;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.ui.views.CompatibilityLedger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class FederalRothAuthoringTest {
    @TempDir Path directory;
    private final RothConversionDestinationService destinations = new RothConversionDestinationService();

    static RothConversionRequest extend(RetirementPlan plan, boolean successor) {
        var a = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(a.getEconomicAssumptions(), a.getTaxAssumptions(),
                a.getWithdrawalAssumptions(), a.getDeathScenarioAssumptions(), 27, a.getProjectionStartDate(),
                a.getStateTaxAssumptions()));
        return new RothConversionRequest(true, 2035, new BigDecimal("25000"), null,
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ANNUAL, null,
                new RothConversionRequest.Scheduling(1, 2060, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR),
                successor ? RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA : null);
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01null", "I01bas", "I01adv", "I02null", "I02bas", "I02adv"})
    void ownerReportUsesActualSuccessorReceiptsAndRestoredOwnership(String route) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        for (boolean preference : List.of(false, true)) {
            var id = route + (preference ? "-MI" : "-FL") + "-coupleSpouseDiesRmdConvertSched";
            var plan = fixtures.create(id).plan();
            var proposed = extend(plan, true);
            var saved = plan.getRothConversionRequest();
            var before = CompleteProjectionSnapshot.freeze(plan);
            assertTrue(ProjectionEngine.supportsVersionedRothScheduling(plan));
            assertTrue(ProjectionEngine.supportsSurvivorIraConversionSources(plan));
            assertTrue(destinations.ownersRequiringDestination(plan, proposed).isEmpty());
            assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
            assertSame(saved, plan.getRothConversionRequest());
            assertTrue(destinations.apply(plan, proposed).changed());
            var capability = FinancialCapabilityResolution.Inputs.capture(plan, preference).resolve();
            assertTrue(capability.policy().applicablePreference().isEmpty());
            assertEquals(FinancialCapabilityResolution.State.OFF, capability.state());
            assertEquals(FinancialCapabilityResolution.Boundary.EXECUTION_REQUIRED, capability.boundary());
            try (var session = new TaxCompatibilityTest.Session(directory, preference)) {
                var result = session.observe(id, new CompatibilityFixtures.Scenario(plan, preference));
                assertEquals("CALCULATED", result.get("outcome"), result::toString);
                var snapshot = session.controller.getAcceptedProjectionSnapshot();
                assertEquals(4, snapshot.version());
                assertEquals(route.endsWith("null"), snapshot.restoreInputs().getFinancialCalculationMode() == null);
                assertOwnerReport(snapshot);
                if (preference && route.endsWith("adv")) {
                    StateAdmissionTest.verifyHistory(directory, session.controller, snapshot);
                }
            }
        }
    }

    static void assertOwnerReport(CompleteProjectionSnapshot snapshot) {
        var years = snapshot.restoreProjection().getYears();
        assertEquals(27, years.size());
        var ownership = snapshot.annual().traditionalOwnershipForReporting(snapshot);
        assertEquals(AccountOwnership.PRIMARY, ownership.apply(2036).get(1).effectiveRmdRecipient().orElseThrow());
        money("18895.68", years.get(1).getRequiredMinimumDistribution());
        money("38165.46", years.get(2).getRequiredMinimumDistribution());
        money("5399.8552", years.get(2).getFederalIncomeTax());
        money("47065.46", years.get(2).getFederalTaxableIncome());
        // The 2038 tax trial crosses a cent. The extra debit carries through the 2042 transfer.
        money("2383.075352077571981312", years.get(4).getTaxFundingWithdrawal());
        money("5354.74544224930863775744", years.get(4).getFederalIncomeTax());
        money("802784.23", years.get(7).getEndingInvestableAssets());
        money("28528.88", years.get(8).getRequiredMinimumDistribution());
        money("0", years.get(8).getEndingAccountSnapshots().getFirst().getEndingBalance());
        money("464994.689396261850005504", years.get(8).getEndingAccountSnapshots().get(1).getEndingBalance());
        money("425000", years.get(15).getEndingAccountSnapshots().get(2).getEndingBalance());
        money("142748.29", years.getLast().getEndingInvestableAssets());
        money("375000", years.stream().map(y -> y.getRothConversion()).reduce(BigDecimal.ZERO, BigDecimal::add));
        for (var y : years) {
            int year = y.getCalendarYear();
            assertTrue(y.stateLocalTaxesDisabled());
            var receipts = y.getIncomeSources().stream().filter(s -> s.successorConversion().isPresent()).toList();
            assertEquals(year >= 2042 && year <= 2049 ? 1 : 0, receipts.size());
            money(year >= 2035 && year <= 2049 ? "25000" : "0", y.getRothConversion());
            money(year >= 2050 ? "25000" : "0", y.getRothConversionShortfall());
            for (var receipt : receipts) {
                assertEquals(AccountOwnership.SPOUSE, receipt.account().orElseThrow().owner());
                assertEquals(AccountOwnership.PRIMARY, receipt.owner().orElseThrow());
                assertEquals(AccountOwnership.PRIMARY, receipt.destination().orElseThrow().owner());
                money("25000", receipt.grossAmount());
                money("25000", receipt.modeledTaxableAmount().orElseThrow());
            }
        }
        CompatibilityLedger.verifySuccession(snapshot);
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01-FL-all18Owner", "I02bas-FL-all18Owner", "I02adv-MI-all18SpouseDiesBen"})
    void directRolloverPreservesEstablishedPricingAndTransferLinks(String id) throws Exception {
        var scenario = new CompatibilityFixtures(directory).create(id);
        var plan = scenario.plan();
        var before = CompleteProjectionSnapshot.freeze(plan);
        assertTrue(destinations.ownersRequiringRolloverDestination(plan).isEmpty());
        assertFalse(destinations.applyRolloverDestinations(plan));
        assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            assertEquals("CALCULATED", session.observe(id, scenario).get("outcome"));
            var snapshot = session.controller.getAcceptedProjectionSnapshot();
            assertEquals(id.startsWith("I02") ? 10 : 4, snapshot.version());
            var death = snapshot.restoreProjection().getFirstYear();
            money("72000", death.getRequiredMinimumDistribution());
            money("4280", death.getFederalIncomeTax());
            var transfers = snapshot.annual().rothSuccession().transfers();
            assertEquals(3, transfers.size());
            money("475000", transfers.stream().map(t -> t.amount()).reduce(BigDecimal.ZERO, BigDecimal::add));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01adv-MI-couplePrimaryDiesRmdReserveConvertSched", "I02null-FL-coupleSpouseDiesRmdReserveConvertSched",
            "I02bas-MI-couplePrimaryDiesRmdReserveBrokerConvertSched"})
    void survivorWithoutAnyOriginalIraCanReceiveConversion(String id) throws Exception {
        var scenario = new CompatibilityFixtures(directory).create(id);
        var plan = scenario.plan();
        var survivor = id.contains("PrimaryDies") ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts(survivor).forEach(portfolio::removeAccount);
        var proposed = plan.getRothConversionRequest();
        var withSuccessor = new RothConversionRequest(true, 2035, proposed.getAnnualAmount(), null,
                proposed.getStrategy(), proposed.getFrequency(), null, proposed.getScheduling(),
                RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA);
        assertTrue(destinations.ownersRequiringDestination(plan, proposed).isEmpty());
        assertEquals(List.of(survivor), destinations.ownersRequiringDestination(plan, withSuccessor));
        assertEquals(List.of(survivor), destinations.apply(plan, withSuccessor).createdOwners());
        assertTrue(destinations.ownersRequiringDestination(plan, withSuccessor).isEmpty());
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var observation = session.observe(id, scenario);
            assertEquals("CALCULATED", observation.get("outcome"), observation::toString);
            var projection = session.controller.getAcceptedProjectionSnapshot().restoreProjection();
            money("0", projection.getYearAt(1).getRothConversion());
            var next = projection.getYearAt(2);
            money("25000", next.getRothConversion());
            assertTrue(next.getIncomeSources().stream().anyMatch(s -> s.successorConversion().isPresent()
                    && s.destination().orElseThrow().owner() == survivor));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01adv-MI-couplePrimaryDiesRmdConvertSchedBen", "I02null-FL-coupleSpouseDiesRmdConvertSchedBen",
            "I02-MI-coupleSpouseDiesFullNoBenefitNoPenSchedBen"})
    void beneficiaryCanRepairOrDisableButCannotOptIn(String id) throws Exception {
        var scenario = new CompatibilityFixtures(directory).create(id);
        var plan = scenario.plan();
        var original = plan.getRothConversionRequest();
        var legacy = new RothConversionRequest(true, 2035, original.getAnnualAmount(), RothConversionStopRule.NEVER,
                original.getStrategy(), original.getFrequency());
        plan.setRothConversionRequest(legacy);
        var scheduling = RothConversionConfiguration.scheduling(plan, true);
        assertTrue(scheduling.supported());
        assertFalse(scheduling.survivorIra());
        var opted = new RothConversionRequest(true, 2035, original.getAnnualAmount(), null, original.getStrategy(),
                original.getFrequency(), null, original.getScheduling(),
                RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA);
        assertThrows(IllegalArgumentException.class, () -> destinations.apply(plan, opted));
        assertSame(legacy, plan.getRothConversionRequest());
        assertTrue(destinations.apply(plan, original).changed());
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var observation = session.observe(id, scenario);
            assertEquals("CALCULATED", observation.get("outcome"), observation::toString);
            var rows = session.controller.getAcceptedProjectionSnapshot().restoreProjection().getYears();
            assertTrue(rows.stream().anyMatch(y -> y.getRothConversion().signum() > 0));
            assertTrue(rows.stream().flatMap(y -> y.getIncomeSources().stream()).noneMatch(s -> s.successorConversion().isPresent()));
        }
        assertTrue(destinations.apply(plan, RothConversionConfiguration.disabled(original)).changed());
        assertFalse(plan.getRothConversionRequest().isEnabled());
        assertEquals(original.getScheduling(), plan.getRothConversionRequest().getScheduling());
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01adv-MI-coupleSpouseDiesFullSched", "I02bas-MI-coupleSpouseDiesRmdConvertCondLifeSched"})
    void supportedConditionalIncomeReachesSettlement(String id) throws Exception {
        var scenario = new CompatibilityFixtures(directory).create(id);
        var plan = scenario.plan();
        var request = plan.getRothConversionRequest();
        plan.setRothConversionRequest(null);
        var availability = RothConversionConfiguration.scheduling(plan, false);
        assertTrue(availability.survivorIra(), availability::guidance);
        assertTrue(destinations.apply(plan, request).changed());
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var observation = session.observe(id, scenario);
            assertEquals("CALCULATED", observation.get("outcome"), observation::toString);
            assertEquals("Independent tax projection updated. "
                    + session.controller.getAcceptedProjectionSnapshot().independentTaxDisclosure(),
                    session.controller.getProjectionSnapshotNotice());
            var year = session.controller.getAcceptedProjectionSnapshot().restoreProjection().getYearAt(1);
            assertTrue(year.getIncomeSources().stream().anyMatch(s -> s.conditionalBenefit().isPresent()));
            money("25000", year.getRothConversion());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I02null", "I01null", "I01bas", "I01adv"})
    void unavailableUntilFollowingJanuaryCannotCoverDeathYearShortage(String route) throws Exception {
        var plan = new CompatibilityFixtures(directory).create(route + "-FL-coupleSpouseDiesRmdConvertSched").plan();
        if (route.startsWith("I01")) {
            com.daviddunn.retirementplanner.domain.projection.FederalOnlyExecutionTest.replaceIraProduct(
                    plan, 1, AccountType.ROLLOVER_IRA);
        }
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts(AccountOwnership.PRIMARY).forEach(portfolio::removeAccount);
        var request = plan.getRothConversionRequest();
        destinations.apply(plan, new RothConversionRequest(true, 2035, request.getAnnualAmount(), null,
                request.getStrategy(), request.getFrequency(), null, request.getScheduling(),
                RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA));
        try (var session = new TaxCompatibilityTest.Session(directory, true)) {
            var controller = session.controller;
            controller.newPlan(plan);
            var run = controller.beginIndependentTaxProjection();
            run.completion().toCompletableFuture().get(30, java.util.concurrent.TimeUnit.SECONDS);
            assertEquals(ApplicationController.ControlledProjectionStatus.INSUFFICIENT_FUNDS,
                    controller.finishControlledArkansasProjection(run));
            assertEquals(2035, controller.getCurrentFundingFailure().orElseThrow().calendarYear());
            assertNull(controller.getAcceptedProjectionSnapshot());
            assertEquals("Projection not completed: insufficient eligible funds.", controller.getProjectionSnapshotNotice());
        }
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"I03", "I04"})
    void estimatorOwnerConsentCreatesOnlyTheSurvivorDestination(String route) throws Exception {
        var plan = new CompatibilityFixtures(directory).create(route + "-FL-couplePrimaryDies").plan();
        var request = extend(plan, true);
        var before = CompleteProjectionSnapshot.freeze(plan);
        assertTrue(ProjectionEngine.supportsVersionedRothScheduling(plan));
        assertTrue(ProjectionEngine.supportsSurvivorIraConversionSources(plan));
        assertEquals(List.of(AccountOwnership.SPOUSE), destinations.ownersRequiringDestination(plan, request));
        assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
        assertEquals(List.of(AccountOwnership.SPOUSE), destinations.apply(plan, request).createdOwners());
        assertFalse(destinations.apply(plan, request).changed());
    }

    @Test void unsupportedRequestsRemainRefused() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        for (var id : List.of("I02-MI-coupleSpouseDiesRmdConvertCondDeathSched", "I01-MI-missingElection",
                "I01-FL-single", "I02-FL-single", "I03-FL-couplePrimaryDiesBen", "I04-FL-couplePrimaryDiesBen",
                "I05-MI-coupleSpouseDies", "I06-MI-coupleSpouseDies")) {
            var plan = fixtures.create(id).plan();
            var proposed = extend(plan, true);
            var scheduling = RothConversionConfiguration.scheduling(plan, true);
            assertEquals(id.equals("I01-FL-single") || id.equals("I02-FL-single")
                    || id.equals("I03-FL-couplePrimaryDiesBen") || id.equals("I04-FL-couplePrimaryDiesBen"), scheduling.supported(), id);
            assertFalse(scheduling.survivorIra(), id);
            var before = CompleteProjectionSnapshot.freeze(plan);
            assertThrows(IllegalArgumentException.class, () -> destinations.apply(plan, proposed), id);
            assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
        }
        var employer = fixtures.create("I01bas-MI-successPrimaryDies-TRADITIONAL_401K-PRIMARY").plan();
        assertFalse(RothConversionConfiguration.scheduling(employer, false).survivorIra());
        var finalYear = fixtures.create("I01-MI-coupleSpouseDiesRmdConvertSched").plan();
        var a = finalYear.getPlanningAssumptions();
        finalYear.setPlanningAssumptions(new PlanningAssumptions(a.getEconomicAssumptions(), a.getTaxAssumptions(),
                a.getWithdrawalAssumptions(), a.getDeathScenarioAssumptions(), 2, a.getProjectionStartDate(), a.getStateTaxAssumptions()));
        assertFalse(RothConversionConfiguration.scheduling(finalYear, false).supported());
    }

    @Test void legacyFederalConsentUsesOnlySourcesAvailableInsideTheAppliedWindow() throws Exception {
        var plan = new CompatibilityFixtures(directory)
                .create("L03-MI-productConvertClosed-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY").plan();
        var portfolio = plan.getAccountPortfolio();
        portfolio.removeAccount(portfolio.getAccounts().getLast());
        var a = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(a.getEconomicAssumptions(), a.getTaxAssumptions(),
                a.getWithdrawalAssumptions(), a.getDeathScenarioAssumptions(), 6,
                a.getProjectionStartDate(), a.getStateTaxAssumptions()));
        for (int end : List.of(2029, 2030)) {
            var request = new RothConversionRequest(true, 2026, new BigDecimal("10000"), null,
                    RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ANNUAL, null,
                    new RothConversionRequest.Scheduling(1, end, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR));
            var expected = end < 2030 ? List.of() : List.of(AccountOwnership.PRIMARY);
            assertEquals(expected, destinations.ownersRequiringDestination(plan, request, true));
            assertEquals(1, portfolio.getAccounts().size());
            assertEquals(expected, destinations.apply(plan, request, true).createdOwners());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01adv", "I02bas"})
    void openingInheritedMetadataSurvivesButExposureStillRefuses(String route) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var repository = new JsonRetirementPlanRepository();
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            for (var type : List.of(AccountType.INHERITED_TRADITIONAL_IRA, AccountType.INHERITED_ROTH_IRA)) {
                var id = route + "-MI-product-" + type.name() + "-PRIMARY";
                var plan = fixtures.create(id).plan();
                var opening = plan.getAccountPortfolio().getAccounts().getFirst();
                for (var data : List.of(new OpeningRmdAccountData(
                        2026, BigDecimal.TEN, BigDecimal.ZERO), new OpeningRmdAccountData(
                        2026, BigDecimal.ZERO, BigDecimal.ONE))) {
                    assertThrows(IllegalArgumentException.class, () -> opening.setOpeningRmdAccountData(data));
                }
                var path = directory.resolve(type.name() + ".json");
                repository.save(plan, path);
                var restored = repository.load(path);
                assertEquals(CompleteProjectionSnapshot.freeze(plan), CompleteProjectionSnapshot.freeze(restored));
                var eligibility = RothConversionConfiguration.scheduling(restored, false);
                assertFalse(eligibility.supported());
                assertTrue(eligibility.guidance().contains("inherited opening account"), eligibility::guidance);
                var outcome = session.observe(id, new CompatibilityFixtures.Scenario(restored, false));
                assertEquals("EXPECTED_REFUSAL", outcome.get("outcome"), outcome::toString);
                assertNull(session.controller.getAcceptedProjectionSnapshot());
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01null", "I02adv"})
    void twoEmptyModeledDestinationsRemainDistinctAndUsable(String route) throws Exception {
        var id = route + "-MI-coupleSpouseDiesRmdConvertSched";
        var scenario = new CompatibilityFixtures(directory).create(id);
        var plan = scenario.plan();
        var portfolio = plan.getAccountPortfolio();
        for (var account : portfolio.getAccounts()) {
            if (account instanceof RothIRA) {
                portfolio.replaceAccount(account, new RothIRA(account.getName(), account.getOwnership(), BigDecimal.ZERO, true));
            }
        }
        var proposed = extend(plan, true);
        assertTrue(destinations.apply(plan, proposed).createdOwners().isEmpty());
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var observation = session.observe(id, scenario);
            assertEquals("CALCULATED", observation.get("outcome"), observation::toString);
            var snapshot = session.controller.getAcceptedProjectionSnapshot();
            var years = snapshot.restoreProjection().getYears();
            money("375000", years.stream().map(y -> y.getRothConversion()).reduce(BigDecimal.ZERO, BigDecimal::add));
            money("42748.29", years.getLast().getEndingInvestableAssets());
            assertEquals(8, years.stream().flatMap(y -> y.getIncomeSources().stream())
                    .filter(s -> s.successorConversion().isPresent()).count());
            CompatibilityLedger.verifySuccession(snapshot, 3);
            for (var account : portfolio.getAccounts()) {
                money(account instanceof RothIRA ? "0" : "500000", account.getCurrentBalance());
            }
        }
    }

    @Test void originalOnlyControlAndOptionalNativeFiles() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        for (var id : List.of("I01adv-MI-coupleSpouseDiesRmdConvertSched", "I02null-FL-coupleSpouseDiesRmdConvertSched",
                "I02bas-FL-all18Owner")) {
            var scenario = fixtures.create(id);
            var plan = scenario.plan();
            if (!id.contains("all18")) destinations.apply(plan, extend(plan, false));
            try (var session = new TaxCompatibilityTest.Session(directory, false)) {
                var result = session.observe(id, scenario);
                assertEquals("CALCULATED", result.get("outcome"), result::toString);
                var snapshot = session.controller.getAcceptedProjectionSnapshot();
                if (!id.contains("all18")) {
                    var rows = snapshot.restoreProjection().getYears();
                    money("175000", rows.stream().map(y -> y.getRothConversion()).reduce(BigDecimal.ZERO, BigDecimal::add));
                    assertTrue(rows.stream().flatMap(y -> y.getIncomeSources().stream())
                            .noneMatch(s -> s.successorConversion().isPresent()));
                }
                if (Boolean.getBoolean("aledrix.g1h1.fixtures")) {
                    var folder = java.nio.file.Files.createDirectories(Path.of("target", "b2g1h1", "windows"));
                    var file = folder.resolve(id + ".json");
                    assertFalse(java.nio.file.Files.exists(file), "Use a fresh fixture directory");
                    var controller = session.controller;
                    controller.saveAs(file);
                    controller.getSnapshotCopyCompletion().toCompletableFuture().get(30, java.util.concurrent.TimeUnit.SECONDS);
                    controller.newPlan();
                    controller.open(file);
                    controller.getProjectionRestoration().toCompletableFuture().get(30, java.util.concurrent.TimeUnit.SECONDS);
                    assertEquals(snapshot.annual(), controller.getAcceptedProjectionSnapshot().annual());
                }
            }
        }
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> expected + " vs " + actual);
    }
}
