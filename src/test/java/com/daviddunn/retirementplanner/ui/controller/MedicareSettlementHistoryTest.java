package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.export.ProjectionCsvExporter;
import com.daviddunn.retirementplanner.domain.financial.Expense;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

public class MedicareSettlementHistoryTest {
    @TempDir Path folder;

    public static RetirementPlan crossing(Path folder, String route) throws Exception {
        var plan = CompatibilityFixtures.planForResults(folder, route + "-MI-single");
        var household = plan.getHousehold();
        household.removeExpense(household.getExpenses().getFirst());
        household.addExpense(new Expense("Living", new BigDecimal(switch (route) {
            case "I03", "I04" -> "87000";
            case "I05", "I06" -> "90000";
            default -> "93000";
        })));
        return plan;
    }

    @ParameterizedTest
    @ValueSource(strings = {"I01", "I02", "I03", "I04", "I05", "I06"})
    void independentHistory(String route) throws Exception {
        var plan = crossing(folder, route);
        try (var session = new TaxCompatibilityTest.Session(folder, false)) {
            var result = session.observe(route, new CompatibilityFixtures.Scenario(plan, false));
            var controller = session.controller;
            if (route.equals("I04")) {
                assertEquals("EXPECTED_REFUSAL", result.get("outcome"));
                assertEquals("The state tax estimator with NIIT on is not supported.", result.get("msg"));
                assertNull(controller.getAcceptedProjectionSnapshot());
                return;
            }
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            var snapshot = controller.getAcceptedProjectionSnapshot();
            var projection = snapshot.restoreProjection();
            for (var year : projection.getYears()) {
                assertEquals(year.getAdjustedGrossIncome(), year.getModifiedAdjustedGrossIncome());
                assertEquals(0, year.getAnnualMedicarePremium().compareTo(new BigDecimal("3583.20")));
                assertTrue(year.getIrmaaBracket().contains(year.getAdjustedGrossIncome()));
                assertEquals(route.equals("I02") || route.equals("I06") ? 1 : 0,
                        year.getIncomeSources().stream().filter(s -> s.niit().isPresent()).count());
                assertEquals(route.equals("I01") || route.equals("I02"), year.getStateIncomeTax().signum() == 0);
            }
            if (route.equals("I01")) {
                var csv = folder.resolve("year.csv");
                new ProjectionCsvExporter().export(projection, snapshot.restoreNonInvestable(), csv);
                var line = Files.readAllLines(csv).get(1);
                assertTrue(line.contains("3583.20") && line.contains("387495.90"), line);
            }
            if (Boolean.getBoolean("aledrix.g1h4.fixtures")) {
                var file = fixture(route);
                controller.saveAs(file);
                controller.getSnapshotCopyCompletion().toCompletableFuture().get(30, TimeUnit.SECONDS);
                controller.newPlan();
                controller.open(file);
                controller.getProjectionRestoration().toCompletableFuture().get(30, TimeUnit.SECONDS);
                assertEquals(snapshot.annual(), controller.getAcceptedProjectionSnapshot().annual());
            }
            StateAdmissionTest.verifyHistory(folder, controller, snapshot);
        }
    }

    @ParameterizedTest
    @CsvSource({"I01,409838.95,14109.60,75829.35,940161.05", "I02,414693.26,17580.00,77213.26,935306.74"})
    void niitFundingCanCrossTheJointThreshold(String route, BigDecimal agi, BigDecimal premium,
            BigDecimal tax, BigDecimal ending) throws Exception {
        var id = route + "-MI-positiveClean";
        var scenario = new CompatibilityFixtures(folder).create(id);
        var plan = scenario.plan();
        // The history edit must increase Roth savings, leaving no unclassified Brokerage gains.
        var portfolio = plan.getAccountPortfolio();
        var empty = portfolio.getAccounts().getLast();
        assertEquals(0, empty.getCurrentBalance().signum());
        portfolio.removeAccount(empty);
        plan.getHousehold().addExpense(new Expense("Additional spending", new BigDecimal("14300")));
        try (var session = new TaxCompatibilityTest.Session(folder, false)) {
            var result = session.observe(id, scenario);
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            var accepted = session.controller.getAcceptedProjectionSnapshot();
            var year = accepted.restoreProjection().getFirstYear();
            assertEquals(agi, year.getAdjustedGrossIncome().setScale(2, java.math.RoundingMode.HALF_UP));
            assertEquals(year.getAdjustedGrossIncome(), year.getModifiedAdjustedGrossIncome());
            assertTrue(year.getIrmaaBracket().contains(year.getAdjustedGrossIncome()));
            assertEquals(premium, year.getAnnualMedicarePremium());
            assertEquals(tax, year.getFederalIncomeTax().setScale(2, java.math.RoundingMode.HALF_UP));
            assertEquals(tax, year.getTaxFundingWithdrawal().setScale(2, java.math.RoundingMode.HALF_UP));
            assertEquals(ending, year.getEndingInvestableAssets());
            var niit = year.getIncomeSources().stream().flatMap(source -> source.niit().stream()).toList();
            if (route.equals("I02")) {
                assertEquals(1, niit.size());
                assertEquals(new BigDecimal("218.88"), niit.getFirst().tax());
            } else {
                assertTrue(niit.isEmpty());
            }
            StateAdmissionTest.verifyHistory(folder, session.controller, accepted);
        }
    }

    private static Path fixture(String name) throws Exception {
        var file = Files.createDirectories(Path.of("target", "b2g1h4", "windows")).resolve(name + ".json");
        assertFalse(Files.exists(file));
        return file;
    }

    @ParameterizedTest
    @CsvSource({"L01,couplefileMARRIED_FILING_SEPARATELY", "L03,couplefileMARRIED_FILING_SEPARATELY",
            "L01,fileHEAD_OF_HOUSEHOLD", "L02,fileHEAD_OF_HOUSEHOLD", "L03,fileHEAD_OF_HOUSEHOLD",
            "L01,fileQUALIFYING_SURVIVING_SPOUSE", "L02,fileQUALIFYING_SURVIVING_SPOUSE",
            "L03,fileQUALIFYING_SURVIVING_SPOUSE"})
    void unsupportedStatus(String route, String profile) throws Exception {
        var id = route + "-MI-" + profile;
        var scenario = new CompatibilityFixtures(folder).create(id);
        try (var session = new TaxCompatibilityTest.Session(folder, scenario.enabled())) {
            var result = session.observe(id, scenario);
            assertEquals("EXPECTED_REFUSAL", result.get("outcome"));
            assertEquals(route.equals("L02") ? "estimator admission" : "controller projection", result.get("stage"));
            assertEquals("Medicare IRMAA rules are unavailable for "
                    + scenario.plan().getPlanningAssumptions().getTaxAssumptions().getFilingStatus()
                    + ". Projections support Single and Married Filing Jointly only.", result.get("msg"));
            assertNull(session.controller.getAcceptedProjectionSnapshot());
            if (Boolean.getBoolean("aledrix.g1h4.fixtures")) {
                new JsonRetirementPlanRepository().save(scenario.plan(), fixture(id));
            }
        }
    }
}
