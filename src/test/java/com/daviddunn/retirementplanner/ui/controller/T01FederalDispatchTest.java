package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.TaxPolicyResolution;
import com.daviddunn.retirementplanner.domain.financial.CheckingAccount;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.projection.IndependentTaxProjection;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode;
import com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode;
import com.daviddunn.retirementplanner.ui.views.CompatibilityLedger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class T01FederalDispatchTest {
    @TempDir Path directory;

    @Test
    void brokerageKeepsTheCertifiedOffOffWorkerAcrossRawInputs() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var reference = accepted(session, fixtures, "I01-MI-singleBroker",
                    "b3f0065d8807f437b6a45e7890573eee1d161f83dc0e459ff094ac5b47db9f08");
            assertEquals("f93ebbd8adec5372297b5c829cad9ae3c5e352cb1704a93f6d4482cd20f70bd2",
                    CompatibilityLedger.capture(reference).rowsDigest());
            var first = reference.restoreProjection().getFirstYear();
            assertEquals(0, new BigDecimal("32434.80").compareTo(first.getPortfolioWithdrawal()));
            assertEquals(0, new BigDecimal("567565.20").compareTo(first.getEndingInvestableAssets()));
            var absent = accepted(session, fixtures, "I01null-MI-singleBroker",
                    "ee9d9f2a8c12b9b7ff755db296ca702c7c6b803505c3fa4bfbd1ed7a021260ff");
            assertNull(absent.restoreInputs().getFinancialCalculationMode());
            assertFalse(absent.planDocument().contains("\"financialCalculationMode\""));
            var advanced = accepted(session, fixtures, "I01adv-MI-singleBroker",
                    "8a3953fb11ef83ebb49f87e6b1b73e78b44ec6354d65974c55abc587a3700cf5");
            assertEquals(FinancialCalculationMode.ADVANCED, advanced.restoreInputs().getFinancialCalculationMode());
            assertEquivalent(reference, absent);
            assertEquivalent(reference, advanced);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "MI-singleRmdPensionSS", "MI-singleRmdEmployerConvert", "MI-singleSurplusGrowBroker",
            "MI-coupleBothConvert", "MI-couplePrimaryDiesNoExposurePensionSurv",
            "MI-coupleSpouseDiesNoExposureCondDeath", "MI-product-TRADITIONAL_401K-SPOUSE",
            "MI-productConvert-ROLLOVER_IRA-PRIMARY", "FL-positive", "AZ-singleCondDate"
    })
    void ordinaryProfilesUseIdenticalAnnualEvidence(String profile) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var id = "I01-" + profile;
            var observed = session.observe(id, fixtures.create(id));
            assertEquals("CALCULATED", observed.get("outcome"), profile);
            var reference = session.controller.getAcceptedProjectionSnapshot();
            assertEquals(FinancialCalculationMode.BASIC, reference.restoreInputs().getFinancialCalculationMode());
            assertTrue(reference.provenance().endsWith("/NO_FEDERAL_SUCCESSION_REQUIRED"));
            for (var route : List.of("I01null", "I01adv")) {
                var variant = route + "-" + profile;
                var scenario = fixtures.create(variant);
                // Some fixture builders supply their own mode before route overrides.
                if (route.equals("I01null")) {
                    scenario.plan().copyFinancialCalculationModeFrom(fixtures.create("U01-MI-single").plan());
                    assertNull(scenario.plan().getFinancialCalculationMode());
                }
                var comparison = session.observe(variant, scenario);
                assertEquals("CALCULATED", comparison.get("outcome"), () -> variant + " " + comparison.get("msg"));
                var snapshot = session.controller.getAcceptedProjectionSnapshot();
                assertOff(snapshot);
                assertTrue(snapshot.matches(scenario.plan()));
                assertFalse(snapshot.matches(reference.restoreExecutionPlan()));
                assertEquivalent(reference, snapshot);
                for (var key : List.of("rows", "evidence", "ledgerDigest", "replay")) {
                    assertEquals(observed.get(key), comparison.get(key), key);
                }
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01", "I01null", "I01adv"})
    void currentRoleRoundTripAndFalseEvidenceRejection(String route) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var id = route + "-MI-singleRmdConvertBroker";
            var observation = session.observe(id, fixtures.create(id));
            assertEquals("CALCULATED", observation.get("outcome"));
            var snapshot = session.controller.getAcceptedProjectionSnapshot();
            assertOff(snapshot);
            assertTrue(session.controller.blocksFreshBasicAnalysis());

            var altered = fixtures.create(id).plan();
            altered.getAccountPortfolio().getAccounts().getFirst().deposit(BigDecimal.ONE);
            var inputs = CompleteProjectionSnapshot.FrozenIndependentTaxInputs.decode(snapshot.inputsDocument());
            var forged = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(
                    CompleteProjectionSnapshot.freeze(altered), inputs.governmentRules(), null).document();
            assertNotEquals(snapshot.inputsDocument(), forged);
            assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot(
                    snapshot.version(), snapshot.id(), snapshot.owner(), snapshot.sourcePlanId(), snapshot.acceptedAt(),
                    forged, CompleteProjectionSnapshot.digest(forged), snapshot.provenance(), snapshot.annual(),
                    snapshot.nonInvestable(), snapshot.summary(), snapshot.people()));
            assertSame(snapshot, session.controller.getAcceptedProjectionSnapshot());
            StateAdmissionTest.verifyHistory(directory, session.controller, snapshot);
            if (Boolean.getBoolean("aledrix.g1a.fixtures")) {
                var folder = java.nio.file.Files.createDirectories(Path.of("target", "b2g1a", "windows"));
                var file = folder.resolve(id + ".json");
                assertFalse(java.nio.file.Files.exists(file), "Use a fresh fixture directory");
                session.controller.saveAs(file);
                session.controller.getSnapshotCopyCompletion().toCompletableFuture().get(30, TimeUnit.SECONDS);
                session.controller.newPlan();
                session.controller.open(file);
                session.controller.getProjectionRestoration().toCompletableFuture().get(30, TimeUnit.SECONDS);
                assertEquals(snapshot.id(), session.controller.getCurrentPlan().getBaseline().getProjectionSnapshotId());
                assertOff(session.controller.getAcceptedProjectionSnapshot());
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01", "I01null", "I01adv"})
    void ordinaryFundingAndOpeningEvidenceRemainMandatory(String route) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var id = route + "-MI-singleBroker";
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var shortage = fixtures.create(id);
            shortage.plan().getAccountPortfolio().getAccounts().forEach(a -> a.setCurrentBalance(BigDecimal.ZERO));
            session.controller.newPlan(shortage.plan());
            var run = session.controller.beginIndependentTaxProjection();
            run.completion().toCompletableFuture().get(30, TimeUnit.SECONDS);
            assertEquals(ApplicationController.ControlledProjectionStatus.INSUFFICIENT_FUNDS,
                    session.controller.finishControlledArkansasProjection(run));
            assertEquals(2026, session.controller.getCurrentFundingFailure().orElseThrow().calendarYear());
            assertNull(session.controller.getAcceptedProjectionSnapshot());
        }

        var plan = fixtures.create(id).plan();
        plan.getHousehold().getPrimaryPerson().setBirthDate(LocalDate.of(1945, 1, 1));
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules();
        var missing = assertThrows(IllegalStateException.class,
                () -> IndependentTaxProjection.executeFrozen(plan, rules, null));
        assertTrue(missing.getMessage().startsWith("Opening RMD information is required"));
        plan.getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(
                new OpeningRmdAccountData(2025, new BigDecimal("500000"), BigDecimal.ZERO));
        var wrongYear = assertThrows(IllegalStateException.class,
                () -> IndependentTaxProjection.executeFrozen(plan, rules, null));
        assertTrue(wrongYear.getMessage().contains("is for 2025, but the projection starts in 2026"));
    }

    @Test
    void authenticBrokerageControlsKeepTheirOriginalReceiptPolicies() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            for (var route : List.of("U01", "L01", "L03")) {
                var id = route + "-MI-singleBroker";
                var observed = session.observe(id, fixtures.create(id));
                assertEquals("CALCULATED", observed.get("outcome"));
                var role = session.controller.getAcceptedProjectionSnapshot();
                boolean advanced = route.equals("L03");
                assertFalse(role.independentTaxPolicy());
                assertEquals(advanced ? 9 : 2, role.version());
                assertEquals(switch (route) {
                    case "U01" -> "ed72271c6486aaa4eb592f51ae3dc527f411fbc9c33738e70d47264bb21d7ecf";
                    case "L01" -> "d5656338b4e3ab69f0848dd50784e272446d29155bd22c03548ab05d871ecbe4";
                    default -> "932d795fb426745357bacd05dfe46d8e03a447fe6b2ce9e5f2e9aee21336dcdf";
                }, observed.get("evidence"));
                for (var year : role.restoreProjection().getYears()) {
                    var receipts = year.getIncomeSources().stream().flatMap(s -> s.niit().stream()).toList();
                    assertEquals(advanced ? 1 : 0, receipts.size());
                    if (advanced) assertTrue(receipts.getFirst().boundedExclusions().brokerage());
                }
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01", "I01null", "I01adv"})
    void rawProvenanceCannotAuthorizeJointCashOrUnprovenSuccession(String route) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var single = fixtures.create(route + "-MI-singleBroker").plan();
        single.getAccountPortfolio().addAccount(new CheckingAccount("Joint", AccountOwnership.JOINT, BigDecimal.ONE));
        var rules = BasicEstimatedGovernmentRules.captureBundled().rules();
        var invalid = assertThrows(IllegalArgumentException.class,
                () -> IndependentTaxProjection.executeFrozen(single, rules, null));
        assertTrue(invalid.getMessage().contains("Joint accounts require a spouse"));

        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            for (var profile : List.of("missingElection", "coupleSpouseDiesRmdConvertBen", "couplePrimaryDiesOldRmd",
                    "successPrimaryDiesRmdLateReserveComboOwner-ROTH_IRA-PRIMARY")) {
                var id = route + "-MI-" + profile;
                var observed = session.observe(id, fixtures.create(id));
                assertEquals("EXPECTED_REFUSAL", observed.get("outcome"), id);
                assertNull(session.controller.getAcceptedProjectionSnapshot());
                if (route.equals("I01")) {
                    var reason = switch (profile) {
                        case "missingElection" -> "Review the spousal inheritance election";
                        case "coupleSpouseDiesRmdConvertBen" -> "supported version-1 schedule";
                        case "couplePrimaryDiesOldRmd" -> "1960-or-later cohort";
                        default -> "original Traditional IRA succession prerequisites";
                    };
                    assertTrue(observed.get("msg").toString().contains(reason), id);
                }
            }
        }
    }

    @Test
    void cancellationAndLateCompletionCannotReplaceTheAcceptedResult() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var id = "I01adv-MI-singleBroker";
            assertEquals("CALCULATED", session.observe(id, fixtures.create(id)).get("outcome"));
            var controller = session.controller;
            var accepted = controller.getAcceptedProjectionSnapshot();
            var cancelled = controller.beginIndependentTaxProjection();
            cancelled.cancel();
            cancelled.completion().handle((work, failure) -> null).toCompletableFuture().get(30, TimeUnit.SECONDS);
            assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE,
                    controller.finishControlledArkansasProjection(cancelled));
            assertSame(accepted, controller.getAcceptedProjectionSnapshot());
            var stale = controller.beginIndependentTaxProjection();
            stale.completion().toCompletableFuture().get(30, TimeUnit.SECONDS);
            controller.getCurrentPlan().getAccountPortfolio().getAccounts().getLast().deposit(BigDecimal.ONE);
            controller.markModified();
            assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE,
                    controller.finishControlledArkansasProjection(stale));
            assertSame(accepted, controller.getAcceptedProjectionSnapshot());
        }
    }

    private static void assertEquivalent(CompleteProjectionSnapshot reference, CompleteProjectionSnapshot actual) {
        assertNotEquals(reference.inputDigest(), actual.inputDigest());
        assertEquals(reference.annual(), actual.annual());
        assertEquals(reference.nonInvestable(), actual.nonInvestable());
        assertEquals(reference.summary(), actual.summary());
        assertEquals(reference.people(), actual.people());
        assertEquals(reference.provenance(), actual.provenance());
        assertEquals(reference.inheritancePlanningDisclosure(), actual.inheritancePlanningDisclosure());
        assertEquals(reference.taxableSurvivorshipDisclosure(), actual.taxableSurvivorshipDisclosure());
        assertEquals(reference.rothSchedulingDisclosure(), actual.rothSchedulingDisclosure());
        assertEquals(CompatibilityLedger.capture(reference), CompatibilityLedger.capture(actual));
    }

    private static CompleteProjectionSnapshot accepted(TaxCompatibilityTest.Session session,
            CompatibilityFixtures fixtures, String id, String fingerprint) throws Exception {
        var scenario = fixtures.create(id);
        var plan = scenario.plan();
        var document = CompleteProjectionSnapshot.freeze(plan);
        var observed = session.observe(id, scenario);
        assertEquals(fingerprint, observed.get("fingerprint"), id);
        assertEquals("CALCULATED", observed.get("outcome"), () -> id + " " + observed.get("msg"));
        assertEquals("033c71d758e33372613fc74bcddc98a939fdf4ea51d073305fddb3112c9e5bac", observed.get("replay"));
        var snapshot = session.controller.getAcceptedProjectionSnapshot();
        assertOff(snapshot);
        assertEquals(document, snapshot.planDocument());
        assertEquals(document, CompleteProjectionSnapshot.freeze(plan));
        var history = TaxPolicyResolution.historical(snapshot);
        var intent = TaxPolicyResolution.fresh(plan, false);
        assertEquals(intent.rawMode(), history.rawMode());
        assertEquals(intent.independent(), history.independent());
        var options = history.independent().orElseThrow().options();
        assertEquals(StateIncomeTaxMode.OFF, options.stateMode());
        assertEquals(NiitCalculationMode.OFF, options.niitMode());
        return snapshot;
    }

    private static void assertOff(CompleteProjectionSnapshot snapshot) {
        assertEquals(4, snapshot.version());
        assertEquals(16, snapshot.annual().schemaVersion());
        var inputs = CompleteProjectionSnapshot.FrozenIndependentTaxInputs.decode(snapshot.inputsDocument());
        assertEquals(snapshot.inputsDocument(), inputs.document());
        assertEquals(BasicEstimatedGovernmentRules.captureBundled().sha256(), inputs.governmentRules().sha256());
        assertNull(inputs.niitRules());
        assertNull(inputs.scope());
        assertEquals("State income tax: OFF | NIIT: Not Modeled", snapshot.independentTaxDisclosure());
        for (var year : snapshot.restoreProjection().getYears()) {
            assertTrue(year.stateLocalTaxesDisabled());
            assertTrue(year.stateTaxCalculation().isEmpty());
            assertTrue(year.basicEstimatedStateTax().isEmpty());
            assertTrue(year.arkansasValidationTax().isEmpty());
            assertEquals(0, year.getStateIncomeTax().signum());
            assertTrue(year.getIncomeSources().stream().noneMatch(s ->
                    s.niit().isPresent() || s.calculationMode().isPresent()));
        }
    }
}
