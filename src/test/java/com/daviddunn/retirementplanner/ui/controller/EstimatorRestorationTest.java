package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.Expense;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.WithdrawalStrategyType;
import com.daviddunn.retirementplanner.domain.projection.EstimatorAccountsTest;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.file.Files;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.util.*;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class EstimatorRestorationTest {
    @TempDir Path directory;

    @Test
    void reviewedSinglesMatchHistoricalInputsAndCurrentLegacyExecution() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var medicare = new MedicareComparison();
        var ids = new HashSet<String>();
        var states = new HashSet<String>();
        var rules = BasicEstimatedGovernmentRules.captureBundled();
        var crosswalk = Path.of("TAX-CONFIG-B2-G-LEGACY-INDEPENDENT-PRESERVATION-CROSSWALK.csv");
        try (var legacy = new TaxCompatibilityTest.Session(directory, true);
             var explicit = new TaxCompatibilityTest.Session(directory, false);
             var reader = Files.newBufferedReader(crosswalk)) {
            var header = TaxCompatibilityTest.columns(reader.readLine());
            for (String line; (line = reader.readLine()) != null; ) {
                // Unlike the permanent register, G has quoted empty fields.
                var fields = line.substring(1, line.length() - 1).split("\",\"", -1);
                if (!fields[header.indexOf("Pair")].equals("T03")) continue;
                assertEquals(header.size(), fields.length);
                var row = new HashMap<String, String>();
                for (int i = 0; i < header.size(); i++) row.put(header.get(i), fields[i]);
                String id = row.get("LegacyID");
                assertTrue(ids.add(id));
                states.add(row.get("Residence"));
                var reference = fixtures.create(id);
                var live = legacy.observe(id, reference);
                assertEquals("CALCULATED", live.get("outcome"), id);
                assertEquals(3, live.get("authority"), id);
                assertEquals(row.get("LegacySHA256"), live.get("fingerprint"), id);
                assertEquals(row.get("LegacyInputDigest"), live.get("inputDigest"), id);
                // G predates the approved G1H-4 MAGI correction. Check the frozen comparison
                // separately from the exact, unmodified current-to-current financial comparison.
                var historical = medicare.prior(id, null, live);
                assertEquals(row.get("LegacyEvidence"), historical.get("evidence"), id);
                assertEquals(row.get("ReplayDigest"), historical.get("replay"), id);
                assertEquals(row.get("LedgerDigest"), live.get("ledgerDigest"), id);
                var original = legacy.controller.getAcceptedProjectionSnapshot();
                var settlements = original.restoreProjection().getYears().stream()
                        .map(year -> year.basicEstimatedStateTax().orElseThrow()).toList();
                String evidence = null;
                for (var suffix : List.of("", "null", "adv")) {
                    String independentId = row.get("IndependentID").replace("I03-", "I03" + suffix + "-");
                    var scenario = fixtures.create(independentId);
                    var plan = scenario.plan();
                    if (suffix.equals("null")) {
                        // The California builder supplies Basic even without a route override.
                        plan.copyFinancialCalculationModeFrom(fixtures.create("U01-MI-single").plan());
                    }
                    var expectedMode = switch (suffix) {
                        case "null" -> null;
                        case "adv" -> FinancialCalculationMode.ADVANCED;
                        default -> FinancialCalculationMode.BASIC;
                    };
                    assertEquals(expectedMode, plan.getFinancialCalculationMode(), independentId);
                    var actual = explicit.observe(independentId, scenario);
                    assertEquals("CALCULATED", actual.get("outcome"), () -> independentId + " " + actual.get("msg"));
                    String fingerprint = switch (suffix) {
                        case "null" -> "AbsentSHA256";
                        case "adv" -> "OppositeSHA256";
                        default -> "IndependentSHA256";
                    };
                    assertEquals(row.get(fingerprint), actual.get("fingerprint"), independentId);
                    for (String field : List.of("rows", "replay", "ledgerDigest", "ownerAccessible", "taxableSuccession")) {
                        assertEquals(live.get(field), actual.get(field), independentId + " " + field);
                    }
                    if (suffix.isEmpty()) {
                        evidence = (String) actual.get("evidence");
                        assertEquals(row.get("IndependentInputDigest"), actual.get("inputDigest"), independentId);
                    }
                    assertEquals(evidence, actual.get("evidence"), independentId);
                    var snapshot = explicit.controller.getAcceptedProjectionSnapshot();
                    assertTrue(snapshot.independentEstimator());
                    assertEquals(4, snapshot.version());
                    assertEquals(21, snapshot.annual().schemaVersion());
                    assertTrue(snapshot.matches(plan));
                    assertEquals(expectedMode, snapshot.restoreInputs().getFinancialCalculationMode());
                    var inputs = CompleteProjectionSnapshot.FrozenIndependentTaxInputs.decode(snapshot.inputsDocument());
                    assertEquals(rules.sha256(), inputs.governmentRules().sha256());
                    assertEquals(reference.plan().getBasicStateTaxEstimatorAssumptions(), inputs.estimator());
                    assertNull(inputs.niitRules());
                    var years = snapshot.restoreProjection().getYears();
                    assertEquals(settlements, years.stream().map(y -> y.basicEstimatedStateTax().orElseThrow()).toList());
                    assertTrue(years.stream().flatMap(y -> y.getIncomeSources().stream())
                            .noneMatch(s -> s.niit().isPresent() || s.calculationMode().isPresent()));
                }
            }
        }
        assertEquals(103, ids.size());
        assertEquals(50, states.size());
    }

    @ParameterizedTest
    @ValueSource(strings = {"I03null-MI-singleRmdPensionSS", "I03adv-MI-coupleSSLatePrimaryDiesNoExposure",
            "I03null-MI-singleRmdEmployer", "I03bas-MI-singleRmdEmployer", "I03adv-MI-singleRmdEmployer",
            "I03null-MI-coupleRmd", "I03bas-MI-couplePrimaryDiesNoExposurePensionSurv",
            "I03adv-MI-coupleSpouseDiesNoExposureSpouseOnlyPensionSurv",
            "I03null-MI-singleCondAge", "I03adv-MI-coupleSpouseDiesNoExposureCondLife", "I03bas-MI-annuity",
            "I03null-MI-singleRmdConvertBroker", "I03adv-MI-coupleBothConvert", "I03bas-MI-positiveClean"})
    void changedReviewOrCancellationCannotReplaceAcceptedHistory(String id) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var scenario = fixtures.create(id);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            assertEquals("CALCULATED", session.observe(id, scenario).get("outcome"));
            var controller = session.controller;
            var original = controller.getAcceptedProjectionSnapshot();
            var plan = scenario.plan();
            var accepted = plan.getBasicStateTaxEstimatorAssumptions();
            var draft = fixtures.create("I03-MI-reviewDraft").plan().getBasicStateTaxEstimatorAssumptions();
            var pending = controller.beginIndependentTaxProjection();
            pending.completion().toCompletableFuture().get(30, TimeUnit.SECONDS);
            assertThrows(IllegalStateException.class, () -> controller.applyBasicStateTaxEstimatorAssumptions(plan, draft));
            plan.setBasicStateTaxEstimatorAssumptions(draft);
            assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE,
                    controller.finishControlledArkansasProjection(pending));
            assertFalse(controller.canPresentControlledArkansasFailure(pending));
            assertThrows(ApplicationController.BasicProjectionUnavailable.class, controller::beginIndependentTaxProjection);
            if (plan.getHousehold().hasSpouse()) {
                plan.setBasicStateTaxEstimatorAssumptions(fixtures.create("I03-MI-reviewMismatch").plan()
                        .getBasicStateTaxEstimatorAssumptions());
                assertThrows(ApplicationController.BasicProjectionUnavailable.class, controller::beginIndependentTaxProjection);
                assertTrue(controller.basicProjectionReadinessNotice().contains("residence"));
            }
            controller.applyBasicStateTaxEstimatorAssumptions(plan, accepted);
            var cancelled = controller.beginIndependentTaxProjection();
            controller.cancelControlledProjection();
            assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE,
                    controller.finishControlledArkansasProjection(cancelled));
            assertSame(original, controller.getAcceptedProjectionSnapshot());
            StateAdmissionTest.verifyHistory(directory, controller, original);
        }
    }

    @Test
    void marriedCandidatesUseIndependentExecutionAndPreserveLegacyBoundary() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var rules = BasicEstimatedGovernmentRules.captureBundled();
        var inventory = Path.of("TAX-CONFIG-B2-C-FINANCIAL-RESTRICTION-INVENTORY.csv");
        var lines = Files.readAllLines(inventory);
        int column = TaxCompatibilityTest.columns(lines.getFirst()).indexOf("Exact experimental completed IDs");
        var cases = TaxCompatibilityTest.columns(lines.stream().filter(line -> line.startsWith("\"C23\","))
                .findFirst().orElseThrow()).get(column).split(" ");
        assertEquals(25, Set.of(cases).size());
        try (var on = new TaxCompatibilityTest.Session(directory, true);
             var off = new TaxCompatibilityTest.Session(directory, false)) {
            for (String id : cases) {
                var scenario = fixtures.create(id);
                var plan = scenario.plan();
                assertTrue(plan.getHousehold().hasSpouse());
                var session = scenario.enabled() ? on : off;
                if (plan.getIndependentTaxPolicy() == null) {
                    var observation = session.observe(id, scenario);
                    assertEquals("BasicProjectionUnavailable", observation.get("result"), id);
                    assertTrue(observation.get("msg").toString().contains("single-person"), id);
                    var refusal = assertThrows(IllegalArgumentException.class,
                            () -> ProjectionEngine.projectBasicEstimated(plan, rules), id);
                    assertTrue(refusal.getMessage().contains("single-person"));
                    plan.setIndependentTaxPolicy(fixtures.create("I03-MI-single").plan().getIndependentTaxPolicy());
                }
                var live = session.observe(id, scenario);
                assertEquals("CALCULATED", live.get("outcome"), () -> id + " " + live.get("msg"));
                var snapshot = session.controller.getAcceptedProjectionSnapshot();
                assertTrue(snapshot.independentEstimator());
                assertEquals(4, snapshot.version());
                assertEquals(21, snapshot.annual().schemaVersion());
                assertTrue(snapshot.matches(plan));
                var detached = ProjectionEngine.projectIndependentEstimated(plan, rules);
                assertEquals(detached.completedYears().stream().map(y -> y.basicEstimatedStateTax()).toList(),
                        snapshot.restoreProjection().getYears().stream().map(y -> y.basicEstimatedStateTax()).toList());
                var balances = new HashMap<String, BigDecimal>();
                plan.getAccountPortfolio().getAccounts().forEach(a -> balances.put(a.getName(), a.getCurrentBalance()));
                for (var year : snapshot.restoreProjection().getYears()) {
                    var cash = year.getHouseholdCashSettlement();
                    sameAmount(year.getBeginningInvestableAssets().add(year.getInvestmentGrowth())
                                    .add(year.getGuaranteedIncome()).subtract(cash.ordinaryExpenses())
                                    .subtract(year.getAnnualMedicarePremium()).subtract(year.getTotalIncomeTax()),
                            year.getEndingInvestableAssets(), id);
                    sameAmount(year.getPortfolioWithdrawal(), cash.spendingWithdrawal()
                            .add(year.getRmdDistributedInProjection()).add(year.getTaxFundingWithdrawal()), id);
                    var estimate = year.basicEstimatedStateTax().orElseThrow().estimate();
                    sameAmount(year.getAdjustedGrossIncome().multiply(estimate.assumptions().planningRate())
                            .movePointLeft(2).setScale(2, RoundingMode.HALF_UP), year.getStateIncomeTax(), id);
                    sameAmount(year.getGuaranteedIncome(), estimate.federalIncome().pensionAnnuity(), id);
                    if (id.endsWith("NoExposurePension") && year.getCalendarYear() >= 2027) {
                        sameAmount(BigDecimal.ZERO, year.getGuaranteedIncome(), id);
                    }
                    for (var source : year.getIncomeSources()) {
                        assertTrue(source.niit().isEmpty() && source.calculationMode().isEmpty());
                        source.account().ifPresent(a -> {
                            assertEquals(a.owner(), source.owner().orElseThrow(), id);
                            balances.compute(a.name(), (key, balance) -> balance.subtract(source.grossAmount()));
                        });
                    }
                    for (var account : year.getEndingAccountSnapshots()) {
                        sameAmount(balances.get(account.getAccount().getName()), account.getEndingBalance(), id);
                    }
                }
                assertEquals(FinancialCalculationMode.BASIC, plan.getFinancialCalculationMode());
                for (String form : List.of("null", "adv")) {
                    plan.copyFinancialCalculationModeFrom(fixtures.create("I03" + form + "-MI-single").plan());
                    assertEquals(form.equals("null") ? null : FinancialCalculationMode.ADVANCED,
                            plan.getFinancialCalculationMode());
                    var mirrored = session.observe(id, scenario);
                    for (var key : List.of("rows", "ledgerDigest", "evidence", "replay")) {
                        assertEquals(live.get(key), mirrored.get(key), id + " " + key);
                    }
                }
                // Rebuild the original household with its original raw field for the T01 control.
                var control = fixtures.create(id);
                assertEquals(FinancialCalculationMode.BASIC, control.plan().getFinancialCalculationMode());
                control.plan().setIndependentTaxPolicy(fixtures.create("I01-MI-single").plan().getIndependentTaxPolicy());
                var federal = session.observe(id, control);
                assertEquals("CALCULATED", federal.get("outcome"), () -> id + " " + federal.get("msg"));
                assertTrue(session.controller.getAcceptedProjectionSnapshot().federalOnly());
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"ROLLOVER_IRA-SPOUSE", "TRADITIONAL_401K-SPOUSE", "TRADITIONAL_403B-SPOUSE",
            "CERTIFICATE_OF_DEPOSIT-SPOUSE", "CERTIFICATE_OF_DEPOSIT-JOINT", "MONEY_MARKET-SPOUSE",
            "MONEY_MARKET-JOINT", "TREASURY_BILLS-SPOUSE", "TREASURY_BILLS-JOINT",
            "SEP_IRA-SPOUSE", "SIMPLE_IRA-SPOUSE", "TRADITIONAL_GOVERNMENTAL_457B-SPOUSE",
            "ROTH_IRA-SPOUSE", "ROTH_401K-SPOUSE", "ROTH_403B-SPOUSE", "ROTH_GOVERNMENTAL_457B-SPOUSE",
            "BROKERAGE-SPOUSE", "BROKERAGE-JOINT"})
    void additionalProductsKeepOwnershipInBothSavedRoles(String product) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        String id = "I03adv-MI-product-" + product;
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var scenario = fixtures.create(id);
            var result = session.observe(id, scenario);
            assertEquals("CALCULATED", result.get("outcome"), () -> id + " " + result.get("msg"));
            var snapshot = session.controller.getAcceptedProjectionSnapshot();
            assertTrue(snapshot.independentEstimator());
            var owner = scenario.plan().getAccountPortfolio().getAccounts().getFirst().getOwnership();
            assertEquals(owner, snapshot.annual().accounts().getFirst().owner());
            StateAdmissionTest.verifyHistory(directory, session.controller, snapshot);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"Primary", "Spouse", "TaxableFirst"})
    void brokeragePayersAndUnknownGainsSurviveSavedRoles(String example) throws Exception {
        var taxableFirst = example.equals("TaxableFirst");
        var plan = taxableFirst ? EstimatorAccountsTest.mixed(directory, WithdrawalStrategyType.TAXABLE_FIRST)
                : CompatibilityFixtures.planForResults(directory, "I03adv-MI-couple" + example
                        + "DiesNoExposure" + (example.equals("Primary") ? "SpouseOnly" : "") + "PensionBroker");
        if (taxableFirst) {
            var path = Files.createDirectories(Path.of("target", "est-restore-3")).resolve("taxable.json");
            new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository().save(plan, path);
        } else {
            plan.getHousehold().addExpense(new Expense("Additional spending", new BigDecimal("10000")));
        }
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var observed = session.observe(example, new CompatibilityFixtures.Scenario(plan, false));
            assertEquals("CALCULATED", observed.get("outcome"), observed::toString);
            var original = session.controller.getAcceptedProjectionSnapshot();
            var ledger = observed.get("ledger").toString();
            if (taxableFirst) {
                assertTrue(ledger.contains("Spending withdrawal") && ledger.contains("Tax funding"), ledger);
            } else {
                var survivor = example.equals("Primary") ? "SPOUSE" : "PRIMARY";
                assertTrue(ledger.contains("Tax funding (" + survivor + ")"), ledger);
                assertTrue(original.appliesTaxableSurvivorship());
            }
            var brokerage = original.restoreProjection().getYears().stream().flatMap(y -> y.getIncomeSources().stream())
                    .filter(s -> s.account().filter(a -> a.type() == AccountType.BROKERAGE).isPresent()).toList();
            assertFalse(brokerage.isEmpty());
            assertTrue(brokerage.stream().allMatch(s -> s.modeledTaxableAmount().isEmpty()));
            StateAdmissionTest.verifyHistory(directory, session.controller, original);
        }
    }

    private static void sameAmount(BigDecimal expected, BigDecimal actual, String id) {
        assertEquals(0, expected.compareTo(actual), () -> id + " expected " + expected + " vs " + actual);
    }

    @Test
    void estimatorWithNiitCannotFallBackToAnOffReceipt() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var rules = BasicEstimatedGovernmentRules.captureBundled();
        for (String route : List.of("I04null", "I04bas", "I04adv")) {
            var plan = fixtures.create(route + "-MI-single").plan();
            assertThrows(UnsupportedOperationException.class,
                    () -> ProjectionEngine.projectBasicEstimated(plan, rules));
            assertThrows(UnsupportedOperationException.class,
                    () -> ProjectionEngine.projectIndependentEstimated(plan, rules));
            assertThrows(NullPointerException.class, () ->
                    new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(CompleteProjectionSnapshot.freeze(plan),
                            rules, null, plan.getBasicStateTaxEstimatorAssumptions()));
        }
    }
}
