package com.daviddunn.retirementplanner.app.projection;

import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.AccountPortfolio;
import com.daviddunn.retirementplanner.domain.financial.CheckingAccount;
import com.daviddunn.retirementplanner.domain.financial.Expense;
import com.daviddunn.retirementplanner.domain.financial.ExpenseType;
import com.daviddunn.retirementplanner.domain.financial.GrowthCategory;
import com.daviddunn.retirementplanner.domain.financial.TraditionalIRA;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

public class BasicEstimatedLiveProjectionTest {
    @Test
    void zeroRateEstimateAndBothOffModesRetainDistinctPolicyEvidence() {
        var plan = plan();
        plan.setBasicStateTaxEstimatorAssumptions(estimator(
                StateTaxJurisdiction.CA, "0", BasicStateTaxEstimatorAssumptions.Review.ACCEPTED));
        var estimated = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                BasicEstimatedProjectionInputs.freeze(plan).execute()).projection().getFirstYear();
        money("0", estimated.getStateIncomeTax());
        assertFalse(estimated.stateLocalTaxesDisabled());

        var engine = new com.daviddunn.retirementplanner.domain.projection.ProjectionEngine();
        plan.setBasicStateTaxEstimatorAssumptions(null);
        for (var mode : FinancialCalculationMode.values()) {
            plan.setFinancialCalculationMode(mode);
            for (var residence : List.of(StateTaxJurisdiction.CA, StateTaxJurisdiction.MI, StateTaxJurisdiction.AR)) {
                plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                        .withStateTaxAssumptions(StateTaxAssumptions.simplified(residence)));
                var off = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                        engine.projectFederalOnly(plan)).projection().getFirstYear();
                assertTrue(off.stateLocalTaxesDisabled());
                assertEquals(residence, off.getStateTaxJurisdiction());
                money("0", off.getStateIncomeTax());
                money("0", off.getAnnualMedicarePremium());
                money("2977.2716604620800000", off.getTaxFundingWithdrawal());
            }
        }
    }

    @Test
    void liveAnnualEngineConservesTheTwoYearFractionalLedger() {
        var plan = plan();
        var inputs = BasicEstimatedProjectionInputs.freeze(plan);
        var projection = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute()).projection();
        assertEquals(2, projection.getYears().size());
        var first = projection.getYearAt(0);
        var second = projection.getYearAt(1);
        money("5023.81", first.getTaxFundingWithdrawal());
        money("45023.81", first.getAdjustedGrossIncome());
        money("28923.81", first.getFederalTaxableIncome());
        money("3222.8572", first.getFederalIncomeTax());
        money("1800.95", first.getStateIncomeTax());
        money("0.0028", first.getRetainedFromTaxFundingSurplus());
        money("54976.1928", first.getEndingInvestableAssets());
        money("5023.81", second.getTaxFundingWithdrawal());
        money("45023.8072", second.getAdjustedGrossIncome());
        money("3222.856864", second.getFederalIncomeTax());
        money("1800.95", second.getStateIncomeTax());
        money("0.003136", second.getRetainedFromTaxFundingSurplus());
        money("9952.385936", second.getEndingInvestableAssets());
        money("100000", second.getEndingInvestableAssets().add(first.getTotalIncomeTax())
                .add(second.getTotalIncomeTax()).add(new BigDecimal("80000")));
        var retained = RetainedProjectionSnapshot.captureBasicEstimated(projection);
        assertEquals(21, retained.schemaVersion());
        assertEquals(retained, RetainedProjectionSnapshot.captureBasicEstimated(inputs.replayRetained(retained)));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({"40000,4220,1600,5780", "42000,4540,1680,7460"})
    void cashAndPretaxPoolsAreDebitedExactlyAndReplay(String ira, String debit, String state, String closing) {
        var plan = plan();
        var date = LocalDate.of(2026, 1, 1);
        plan.getHousehold().removeExpense(plan.getHousehold().getExpenses().getFirst());
        plan.getHousehold().addExpense(new Expense("First-year spending", new BigDecimal("40000"),
                GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
        plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal(ira));
        plan.getAccountPortfolio().addAccount(new CheckingAccount("Cash", AccountOwnership.PRIMARY, new BigDecimal("10000")));
        var inputs = BasicEstimatedProjectionInputs.freeze(plan);
        var projection = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute()).projection();
        var first = projection.getFirstYear();
        money(debit, first.getTaxFundingWithdrawal());
        money(ira, first.getAdjustedGrossIncome());
        money(state, first.getStateIncomeTax());
        money(closing, first.getEndingInvestableAssets());
        var repeated = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute()).projection();
        assertEquals(RetainedProjectionSnapshot.captureBasicEstimated(projection),
                RetainedProjectionSnapshot.captureBasicEstimated(repeated));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.EnumSource(value = StateTaxJurisdiction.class, names = {"AR", "CA", "FL"})
    void detachedBasicUsesAcceptedEstimateIncludingArkansasAndZeroRate(StateTaxJurisdiction residence) {
        var plan = plan();
        plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                .withStateTaxAssumptions(StateTaxAssumptions.simplified(residence)));
        plan.setBasicStateTaxEstimatorAssumptions(estimator(residence,
                residence == StateTaxJurisdiction.FL ? "0" : "4", BasicStateTaxEstimatorAssumptions.Review.ACCEPTED));
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                BasicEstimatedProjectionInputs.freeze(plan).execute());
        var first = result.projection().getFirstYear();
        money(residence == StateTaxJurisdiction.FL ? "0" : "1800.95", first.getStateIncomeTax());
        assertEquals(21, RetainedProjectionSnapshot.captureBasicEstimated(result.projection()).schemaVersion());
    }

    @Test
    void detachedBasicRefusesAbsentDraftAndMismatchedAcceptance() {
        var plan = plan();
        var rules = com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules.captureBundled();
        for (var assumptions : java.util.Arrays.asList(null,
                estimator(StateTaxJurisdiction.CA, "4", BasicStateTaxEstimatorAssumptions.Review.DRAFT),
                estimator(StateTaxJurisdiction.AR, "4", BasicStateTaxEstimatorAssumptions.Review.ACCEPTED))) {
            plan.setBasicStateTaxEstimatorAssumptions(assumptions);
            var refusal = assertThrows(IllegalArgumentException.class,
                    () -> com.daviddunn.retirementplanner.domain.projection.ProjectionEngine.projectBasicEstimated(plan, rules));
            assertTrue(refusal.getMessage().contains("Review and Apply"));
        }
    }

    private static BasicStateTaxEstimatorAssumptions estimator(StateTaxJurisdiction residence, String rate,
            BasicStateTaxEstimatorAssumptions.Review review) {
        return new BasicStateTaxEstimatorAssumptions(1, residence, new BigDecimal(rate), ZERO, ZERO,
                new BigDecimal("100"), ZERO, ZERO, false, review);
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"survivor", "Roth funding", "brokerage", "bracket fill"})
    void detachedBasicRefusesUnsupportedArkansasShapes(String scenario) {
        var plan = switch (scenario) {
            case "survivor" -> com.daviddunn.retirementplanner.domain.projection.ArkansasProjectionIntegrationTest
                    .couple(LocalDate.of(2026, 1, 1), 2, DeathScenario.PRIMARY_DIES);
            default -> plan();
        };
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                .withStateTaxAssumptions(StateTaxAssumptions.simplified(StateTaxJurisdiction.AR)));
        plan.setBasicStateTaxEstimatorAssumptions(
                estimator(StateTaxJurisdiction.AR, "4", BasicStateTaxEstimatorAssumptions.Review.ACCEPTED));
        if (scenario.equals("Roth funding")) {
            plan.getAccountPortfolio().addAccount(new com.daviddunn.retirementplanner.domain.financial.RothIRA(
                    "Roth", AccountOwnership.PRIMARY, new BigDecimal("10000")));
        }
        if (scenario.equals("brokerage")) {
            plan.getAccountPortfolio().addAccount(new com.daviddunn.retirementplanner.domain.financial.BrokerageAccount(
                    "Unclassified proceeds", AccountOwnership.PRIMARY, new BigDecimal("10000")));
        }
        if (scenario.equals("bracket fill")) {
            plan.setRothConversionRequest(new com.daviddunn.retirementplanner.domain.roth.RothConversionRequest(
                    true, 2026, ZERO, null,
                    com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET,
                    com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency.ONE_TIME, new BigDecimal("23900")));
        }
        var inputs = BasicEstimatedProjectionInputs.freeze(plan);
        var refusal = assertThrows(IllegalArgumentException.class, inputs::execute);
        assertTrue(refusal.getMessage().contains("ordinary single-person IRA/cash plan"), refusal::getMessage);
    }

    @Test
    void publishesExactTwoYearBasicResultAndReopensSavedCopy(@org.junit.jupiter.api.io.TempDir java.nio.file.Path folder)
            throws Exception {
        var store = new com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultStore(
                new com.daviddunn.retirementplanner.persistence.JsonAnalysisSnapshotRepository(folder.resolve("analyses")));
        var installed = com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules.captureBundled();
        var selectedRules = new java.util.concurrent.atomic.AtomicReference<>(installed);
        var controller = new com.daviddunn.retirementplanner.ui.controller.ApplicationController(
                new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository(),
                new com.daviddunn.retirementplanner.persistence.JsonApplicationSettingsRepository(folder.resolve("settings.json")), store) {
            @Override protected com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules basicRulesForNewProjection() {
                return selectedRules.get();
            }
        };
        try {
            controller.newPlan(plan());
            var ticket = controller.beginBasicProjection();
            ticket.completion().toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS);
            assertEquals(com.daviddunn.retirementplanner.ui.controller.ApplicationController.ControlledProjectionStatus.ACCEPTED,
                    controller.finishControlledArkansasProjection(ticket));
            var accepted = controller.getAcceptedProjectionSnapshot();
            assertTrue(accepted.basicEstimated());
            assertEquals(21, accepted.annual().schemaVersion());
            assertTrue(controller.blocksFreshBasicAnalysis());
            var projection = controller.peekCurrentProjection();
            var first = projection.getYearAt(0);
            var second = projection.getYearAt(1);
            money("40000", first.getHouseholdCashSettlement().spendingWithdrawal());
            money("5023.81", first.getTaxFundingWithdrawal());
            money("45023.81", first.getAdjustedGrossIncome());
            money("3222.8572", first.getFederalIncomeTax());
            money("1800.95", first.getStateIncomeTax());
            money("54976.19", first.getEndingAccountSnapshots().getFirst().getEndingBalance());
            money("0.0028", first.getRetainedFromTaxFundingSurplus());
            money("5023.81", second.getTaxFundingWithdrawal());
            money("45023.8072", second.getAdjustedGrossIncome());
            money("3222.856864", second.getFederalIncomeTax());
            money("1800.95", second.getStateIncomeTax());
            money("9952.3828", second.getEndingAccountSnapshots().getFirst().getEndingBalance());
            money("0.003136", second.getRetainedFromTaxFundingSurplus());
            money("39999.9972", second.getAdjustedGrossIncome().subtract(second.getTaxFundingWithdrawal()));
            var lower = new BigDecimal("5023.80");
            for (String agi : List.of("45023.80", "45023.7972")) {
                // 2026 Single: $1,240 on the first $12,400 taxable, then 12%.
                var federal = new BigDecimal("1240").add(new BigDecimal(agi)
                        .subtract(new BigDecimal("16100")).subtract(new BigDecimal("12400")).multiply(new BigDecimal("0.12")));
                var state = new BigDecimal(agi).multiply(new BigDecimal("0.04")).setScale(2, java.math.RoundingMode.HALF_UP);
                assertTrue(lower.compareTo(federal.add(state)) < 0);
            }
            assertNotNull(controller.getAcceptedProjectionChart(projection));
            var original = folder.resolve("original.json");
            var copy = folder.resolve("copy.json");
            controller.saveAs(original);
            controller.getSnapshotCopyCompletion().toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS);
            controller.save();
            controller.saveAs(copy);
            controller.getSnapshotCopyCompletion().toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS);
            var changedDefault = BasicEstimatedGovernmentRulesTest.changed(installed, "combined");
            assertNotEquals(installed.sha256(), changedDefault.sha256());
            selectedRules.set(changedDefault);
            assertNotEquals(accepted.inputDigest(), BasicEstimatedProjectionInputs.freeze(plan(), changedDefault).digest());
            for (var file : List.of(original, copy)) {
                controller.open(file);
                controller.getProjectionRestoration().toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS);
                var reopened = controller.getAcceptedProjectionSnapshot();
                assertEquals(accepted.id(), reopened.id());
                assertEquals(accepted.basicInputs(), reopened.basicInputs());
                assertEquals(accepted.inputDigest(), reopened.inputDigest());
                assertEquals(accepted.annual(), reopened.annual());
                assertEquals(accepted.summary(), reopened.summary());
                assertNotNull(controller.getAcceptedProjectionChart(controller.peekCurrentProjection()));
            }
            assertTamperingRefused(accepted);
        } finally {
            controller.getAnalysisParameters().shutdown();
            assertTrue(store.drain(java.time.Duration.ofSeconds(10)).safeToExit());
            store.shutdownAfterSuccessfulDrain();
            controller.getSettingsService().close();
        }
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.EnumSource(FinancialCalculationMode.class)
    void swapsEstimatedHistoryWithFrozenDetailedHistory(FinancialCalculationMode mode,
            @org.junit.jupiter.api.io.TempDir java.nio.file.Path folder) throws Exception {
        var store = new com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultStore(
                new com.daviddunn.retirementplanner.persistence.JsonAnalysisSnapshotRepository(folder.resolve("analyses")));
        var controller = new com.daviddunn.retirementplanner.ui.controller.ApplicationController(
                new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository(),
                new com.daviddunn.retirementplanner.persistence.JsonApplicationSettingsRepository(folder.resolve("settings.json")), store);
        try {
            var plan = plan();
            plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("42000"));
            plan.getAccountPortfolio().addAccount(new CheckingAccount("Cash", AccountOwnership.PRIMARY, new BigDecimal("10000")));
            var date = LocalDate.of(2026, 1, 1);
            plan.getHousehold().removeExpense(plan.getHousehold().getExpenses().getFirst());
            plan.getHousehold().addExpense(new Expense("First-year spending", new BigDecimal("40000"),
                    GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
            plan.setFinancialCalculationMode(mode);
            plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                    .withStateTaxAssumptions(StateTaxAssumptions.simplified(StateTaxJurisdiction.FL)));
            plan.setBasicStateTaxEstimatorAssumptions(null);
            controller.newPlan(plan);
            if (mode == FinancialCalculationMode.BASIC) {
                assertNotNull(com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder));
            } else assertNotNull(controller.getCurrentProjection());
            var detailed = controller.getAcceptedProjectionSnapshot();
            assertFalse(detailed.basicEstimated());
            controller.saveCurrentAsBaseline("Frozen detailed policy");
            var edited = controller.getCurrentPlan();
            edited.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
            edited.setPlanningAssumptions(edited.getPlanningAssumptions()
                    .withStateTaxAssumptions(StateTaxAssumptions.simplified(StateTaxJurisdiction.CA)));
            edited.setBasicStateTaxEstimatorAssumptions(estimator(StateTaxJurisdiction.CA, "4", BasicStateTaxEstimatorAssumptions.Review.ACCEPTED));
            controller.markModified();
            controller.invalidateProjection();
            var ticket = controller.beginBasicProjection();
            ticket.completion().toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS);
            assertEquals(com.daviddunn.retirementplanner.ui.controller.ApplicationController.ControlledProjectionStatus.ACCEPTED,
                    controller.finishControlledArkansasProjection(ticket));
            var estimated = controller.getAcceptedProjectionSnapshot();
            money("1680", controller.peekCurrentProjection().getFirstYear().getStateIncomeTax());
            money("4540", controller.peekCurrentProjection().getFirstYear().getTaxFundingWithdrawal());
            var saved = folder.resolve("swap.json");
            controller.saveAs(saved);
            controller.getSnapshotCopyCompletion().toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS);
            for (var expected : List.of(detailed, estimated)) {
                assertTrue(controller.commitProjectionSwap(controller.prepareProjectionSwap().toCompletableFuture()
                        .get(15, java.util.concurrent.TimeUnit.SECONDS)));
                var actual = controller.getAcceptedProjectionSnapshot();
                assertEquals(expected.id(), actual.id());
                assertEquals(expected.inputDigest(), actual.inputDigest());
                assertEquals(expected.basicEstimated(), actual.basicEstimated());
                assertEquals(expected.annual(), actual.annual());
                assertEquals(expected.summary(), actual.summary());
                assertNotNull(controller.getAcceptedProjectionChart(controller.peekCurrentProjection()));
                if (expected.basicEstimated())
                    assertEquals(expected.basicInputs().assumptions(), controller.getCurrentPlan().getBasicStateTaxEstimatorAssumptions());
                controller.save();
            }
        } finally {
            controller.getAnalysisParameters().shutdown();
            assertTrue(store.drain(java.time.Duration.ofSeconds(10)).safeToExit());
            store.shutdownAfterSuccessfulDrain();
            controller.getSettingsService().close();
        }
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({"4,0,1600,4220", "0,0,0,2620", "4,10000,1200,3820"})
    void publishesCashFundedEstimateIncludingZeroRateAndDeduction(String rate, String deduction,
            String stateTax, String debit, @org.junit.jupiter.api.io.TempDir java.nio.file.Path folder) throws Exception {
        var store = new com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultStore(
                new com.daviddunn.retirementplanner.persistence.JsonAnalysisSnapshotRepository(folder.resolve("analyses")));
        var controller = new com.daviddunn.retirementplanner.ui.controller.ApplicationController(
                new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository(),
                new com.daviddunn.retirementplanner.persistence.JsonApplicationSettingsRepository(folder.resolve("settings.json")), store);
        try {
            var plan = plan();
            plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("40000"));
            plan.getAccountPortfolio().addAccount(new CheckingAccount("Cash", AccountOwnership.PRIMARY, new BigDecimal("10000")));
            var date = LocalDate.of(2026, 1, 1);
            plan.getHousehold().removeExpense(plan.getHousehold().getExpenses().getFirst());
            plan.getHousehold().addExpense(new Expense("First-year spending", new BigDecimal("40000"),
                    GrowthCategory.GENERAL, date, date, ExpenseType.ONE_TIME));
            plan.setBasicStateTaxEstimatorAssumptions(new BasicStateTaxEstimatorAssumptions(1, StateTaxJurisdiction.CA,
                    new BigDecimal(rate), ZERO, ZERO, new BigDecimal("100"), ZERO, new BigDecimal(deduction), false,
                    BasicStateTaxEstimatorAssumptions.Review.ACCEPTED));
            controller.newPlan(plan);
            var run = controller.beginBasicProjection();
            run.completion().toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS);
            assertEquals(com.daviddunn.retirementplanner.ui.controller.ApplicationController.ControlledProjectionStatus.ACCEPTED,
                    controller.finishControlledArkansasProjection(run));
            var accepted = controller.getAcceptedProjectionSnapshot();
            var year = controller.peekCurrentProjection().getFirstYear();
            money(stateTax, year.getStateIncomeTax());
            money(debit, year.getTaxFundingWithdrawal());
            money("40000", year.getAdjustedGrossIncome());
            assertTrue(accepted.basicEstimated());
            assertEquals(21, accepted.annual().schemaVersion());
            plan.getAccountPortfolio().getAccounts().getLast().setCurrentBalance(ZERO);
            controller.markModified();
            controller.invalidateProjection();
            var insufficient = controller.beginBasicProjection();
            var failure = assertThrows(java.util.concurrent.ExecutionException.class,
                    () -> insufficient.completion().toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS));
            assertInstanceOf(com.daviddunn.retirementplanner.domain.tax.BasicEstimatedTaxFundingCover.Refusal.class,
                    failure.getCause());
            assertThrows(java.util.concurrent.CompletionException.class,
                    () -> controller.finishControlledArkansasProjection(insufficient));
            assertSame(accepted, controller.getAcceptedProjectionSnapshot());
        } finally {
            controller.getAnalysisParameters().shutdown();
            assertTrue(store.drain(java.time.Duration.ofSeconds(10)).safeToExit());
            store.shutdownAfterSuccessfulDrain();
            controller.getSettingsService().close();
        }
    }

    private static void assertTamperingRefused(CompleteProjectionSnapshot accepted) throws Exception {
        var mapper = com.fasterxml.jackson.databind.json.JsonMapper.builder()
                .addModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
                .enable(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS).build();
        com.fasterxml.jackson.databind.node.ObjectNode original = mapper.readValue(
                mapper.writeValueAsBytes(accepted), com.fasterxml.jackson.databind.node.ObjectNode.class);
        for (String change : List.of("version", "provenance", "inputDigest", "rulesDigest", "rulesPayload",
                "summary", "asset", "people", "federalTax", "stateTax", "balance", "cash")) {
            var forged = original.deepCopy();
            var first = (com.fasterxml.jackson.databind.node.ObjectNode) forged.path("annual").path("years").get(0);
            switch (change) {
                case "version" -> forged.put("version", 2);
                case "provenance" -> forged.put("provenance", "LEGACY");
                case "inputDigest" -> forged.put("inputDigest", "0".repeat(64));
                case "rulesDigest", "rulesPayload" -> {
                    var inputs = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(accepted.inputsDocument());
                    var rules = (com.fasterxml.jackson.databind.node.ObjectNode) inputs.path("governmentRules");
                    if (change.equals("rulesDigest")) rules.put("sha256", "0".repeat(64));
                    else rules.put("payload", rules.path("payload").asText() + " ");
                    String altered = mapper.writeValueAsString(inputs);
                    forged.put("inputsDocument", altered);
                    forged.put("inputDigest", CompleteProjectionSnapshot.digest(altered));
                }
                case "summary" -> ((com.fasterxml.jackson.databind.node.ObjectNode) forged.path("summary")).put("ending", 1);
                case "asset" -> ((com.fasterxml.jackson.databind.node.ObjectNode) forged.path("nonInvestable").get(0)).put("total", 1);
                case "people" -> forged.set("people", mapper.createObjectNode());
                case "federalTax", "stateTax" -> first.put(change, 10);
                case "balance" -> ((com.fasterxml.jackson.databind.node.ObjectNode) first.path("balances").get(0)).put("endingBalance", 10);
                case "cash" -> ((com.fasterxml.jackson.databind.node.ObjectNode) first.path("settlement")).put("retainedFromTaxFundingSurplus", 0);
                default -> throw new AssertionError(change);
            }
            assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                    () -> mapper.treeToValue(forged, CompleteProjectionSnapshot.class), change);
        }
    }

    public static RetirementPlan plan() {
        var household = new Household(new Person("Synthetic", "Owner", LocalDate.of(1964, 1, 1)));
        household.addExpense(new Expense("Spending", new BigDecimal("40000")));
        var plan = new RetirementPlan(household, new AccountPortfolio(List.of(
                new TraditionalIRA("IRA", AccountOwnership.PRIMARY, new BigDecimal("100000")))),
                new PlanningAssumptions(null, new TaxAssumptions(ZERO, ZERO, ZERO, ZERO, FilingStatus.SINGLE,
                        new BigDecimal("0.25")), new WithdrawalAssumptions(WithdrawalStrategyType.TAX_DEFERRED_FIRST),
                        null, ZERO, ZERO, 2, LocalDate.of(2026, 1, 1),
                        StateTaxAssumptions.simplified(StateTaxJurisdiction.CA)));
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        plan.setBasicStateTaxEstimatorAssumptions(
                estimator(StateTaxJurisdiction.CA, "4", BasicStateTaxEstimatorAssumptions.Review.ACCEPTED));
        return plan;
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), actual::toPlainString);
    }
}
