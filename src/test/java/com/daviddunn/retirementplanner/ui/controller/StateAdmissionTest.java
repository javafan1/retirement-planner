package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.TaxPolicyResolution;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.projection.ProjectionYear;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.ui.views.CompatibilityLedger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;

import static com.daviddunn.retirementplanner.domain.model.AccountOwnership.PRIMARY;
import static com.daviddunn.retirementplanner.domain.model.AccountType.*;
import static java.math.BigDecimal.ZERO;
import static java.math.RoundingMode.*;
import static org.junit.jupiter.api.Assertions.*;

class StateAdmissionTest {
    @TempDir Path directory;

    static Set<String> approved() {
        return ApprovedAdmissions.REGISTER.keySet();
    }

    @ParameterizedTest
    @MethodSource("approved")
    void priceAndReplay(String id) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var scenario = fixtures.create(id);
        var change = ApprovedAdmissions.REGISTER.get(id);
        try (var session = new TaxCompatibilityTest.Session(directory, scenario.enabled())) {
            var result = session.observe(id, scenario);
            assertEquals(change.fingerprint(), result.get("fingerprint"));
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            assertEquals(change.authority(), "V" + result.get("authority"));
            assertEquals(change.schema(), result.get("schema").toString());
            var snapshot = session.controller.getAcceptedProjectionSnapshot();
            var request = TaxPolicyResolution.fresh(scenario.plan(), scenario.enabled());
            var accepted = TaxPolicyResolution.historical(snapshot);
            assertEquals(request.rawMode(), accepted.rawMode());
            assertEquals(request.independent(), accepted.independent());
            assertEquals(CompatibilityLedger.capture(snapshot).rowsDigest(), result.get("ledgerDigest"));
            var years = snapshot.restoreProjection().getYears();
            assertEquals(2, years.size());
            var original = scenario.plan().getAccountPortfolio().getAccounts();
            var restored = snapshot.restoreInputs().getAccountPortfolio().getAccounts();
            assertEquals(original.size(), restored.size());
            for (int index = 0; index < original.size(); index++) {
                var source = original.get(index);
                var frozen = restored.get(index);
                assertEquals(source.getType(), frozen.getType());
                assertEquals(source.getOwnership(), frozen.getOwnership());
                equal(source.getCurrentBalance(), frozen.getCurrentBalance());
                assertEquals(source.getRetirementParticipantFacts(), frozen.getRetirementParticipantFacts());
            }
            for (var y : years) {
                money("2434.80", y.getAnnualMedicarePremium());
                for (var source : y.getIncomeSources()) {
                    if (source.account().isEmpty()) continue;
                    assertEquals(PRIMARY, source.account().orElseThrow().owner());
                    assertEquals(PRIMARY, source.owner().orElseThrow());
                }
                if (change.group().startsWith("B")) {
                    cents("1945.65", y.getFederalIncomeTax());
                    cents(y.getCalendarYear() == 2026 ? "465619.55" : "431239.09", y.getEndingInvestableAssets());
                    money("0", y.getRequiredMinimumDistribution());
                    money("0", y.getRothConversion());
                    assertEquals(id.startsWith("I01") || id.startsWith("I02"), y.stateLocalTaxesDisabled());
                    if (!y.stateLocalTaxesDisabled()) assertTrue(y.stateTaxCalculation().orElseThrow().michiganDetails().isPresent());
                    var receipts = y.getIncomeSources().stream().flatMap(s -> s.niit().stream()).toList();
                    assertEquals(id.startsWith("I02") || id.startsWith("I06") ? 1 : 0, receipts.size());
                    receipts.forEach(receipt -> money("0", receipt.tax()));
                } else if (change.group().equals("C02")) {
                    michigan(id, y);
                } else {
                    estimator(id, y);
                }
            }
            verifyHistory(directory, session.controller, snapshot);
            if (change.group().startsWith("B")) {
                var control = id.substring(0, 3) + "-MI-single";
                var reference = session.observe(control, fixtures.create(control));
                for (var key : List.of("rows", "ledgerDigest", "evidence", "replay")) {
                    assertEquals(reference.get(key), result.get(key), key);
                }
            }
        }
    }

    static void verifyHistory(Path directory, ApplicationController controller, CompleteProjectionSnapshot original) throws Exception {
        controller.saveAs(directory.resolve("original.json"));
        controller.saveCurrentAsBaseline("Original");
        var accounts = controller.getCurrentPlan().getAccountPortfolio().getAccounts();
        accounts.getLast().deposit(n("100"));
        controller.markModified();
        controller.invalidateProjection();
        if (original.independentTaxPolicy() || original.basicEstimated()) {
            var work = original.independentTaxPolicy()
                    ? controller.beginIndependentTaxProjection() : controller.beginBasicProjection();
            work.completion().toCompletableFuture().get(30, TimeUnit.SECONDS);
            assertEquals(ApplicationController.ControlledProjectionStatus.ACCEPTED,
                    controller.finishControlledArkansasProjection(work));
        } else {
            assertNotNull(controller.getCurrentProjection());
        }
        var edited = controller.getAcceptedProjectionSnapshot();
        assertNotEquals(original.inputDigest(), edited.inputDigest());
        controller.save();
        var fork = directory.resolve("fork.json");
        controller.saveAs(fork);
        controller.getSnapshotCopyCompletion().toCompletableFuture().get(30, TimeUnit.SECONDS);
        controller.newPlan();
        controller.open(fork);
        controller.getProjectionRestoration().toCompletableFuture().get(30, TimeUnit.SECONDS);
        for (var expected : List.of(edited, original, edited)) {
            if (!expected.id().equals(controller.getAcceptedProjectionSnapshot().id())) {
                var swap = controller.prepareProjectionSwap().toCompletableFuture().get(30, TimeUnit.SECONDS);
                assertTrue(controller.commitProjectionSwap(swap));
                controller.save();
            }
            var plan = controller.getCurrentPlan();
            var baseline = plan.getProjectionComponents().get(plan.getBaseline().getProjectionSnapshotId());
            assertRole(expected, controller.getAcceptedProjectionSnapshot());
            assertRole(expected == edited ? original : edited, baseline);
            assertEquals(expected.restoreInputs().getFinancialCalculationMode(), plan.getFinancialCalculationMode());
            assertEquals(expected.restoreInputs().getIndependentTaxPolicy(), plan.getIndependentTaxPolicy());
            assertTrue(expected.matches(plan));
        }
    }

    private static void assertRole(CompleteProjectionSnapshot expected, CompleteProjectionSnapshot actual) {
        assertEquals(expected.id(), actual.id());
        assertEquals(TaxPolicyResolution.historical(expected), TaxPolicyResolution.historical(actual));
        assertEquals(expected.inputsDocument(), actual.inputsDocument());
        assertEquals(expected.annual(), actual.annual());
        assertEquals(expected.rothConversionDisclosure(), actual.rothConversionDisclosure());
        assertEquals(expected.inheritancePlanningDisclosure(), actual.inheritancePlanningDisclosure());
        assertEquals(expected.taxableSurvivorshipDisclosure(), actual.taxableSurvivorshipDisclosure());
        assertEquals(CompatibilityLedger.capture(expected), CompatibilityLedger.capture(actual));
        assertEquals(expected.annual().years().size(), actual.restoreProjection().getYears().size());
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.EnumSource(value = AccountType.class,
            names = {"MONEY_MARKET", "ROLLOVER_IRA"})
    void mixedEmployerExtensionDoesNotAdmitOtherFundingFamilies(AccountType product) throws Exception {
        var plan = new CompatibilityFixtures(directory).create("L02-MI-singleRmdEmployer").plan();
        plan.getAccountPortfolio().addAccount(com.daviddunn.retirementplanner.domain.financial.AccountFactory
                .create(product, "Additional pool", PRIMARY, n("150000")));
        try (var session = new TaxCompatibilityTest.Session(directory, true)) {
            var controller = session.controller;
            controller.newPlan(plan);
            assertThrows(ApplicationController.BasicProjectionUnavailable.class, controller::beginBasicProjection);
            assertNull(controller.getAcceptedProjectionSnapshot());
            var rules = com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules.captureBundled();
            assertThrows(IllegalArgumentException.class,
                    () -> com.daviddunn.retirementplanner.domain.projection.ProjectionEngine.projectBasicEstimated(plan, rules));
        }
    }

    @Test
    void changedStateMethodOrPreferenceRejectsCompletedWork() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, true)) {
            var controller = session.controller;
            var independent = fixtures.create("I05-MI-singleBroker").plan();
            controller.newPlan(independent);
            var detailed = controller.beginIndependentTaxProjection();
            detailed.completion().toCompletableFuture().get(30, TimeUnit.SECONDS);
            independent.setIndependentTaxPolicy(fixtures.create("I01-MI-single").plan().getIndependentTaxPolicy());
            assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE,
                    controller.finishControlledArkansasProjection(detailed));
            assertNull(controller.getAcceptedProjectionSnapshot());

            controller.newPlan(fixtures.create("L02-MI-singleRmdEmployer").plan());
            var estimate = controller.beginBasicProjection();
            estimate.completion().toCompletableFuture().get(30, TimeUnit.SECONDS);
            controller.getSettingsService().savePreferences(
                    com.daviddunn.retirementplanner.application.settings.ApplicationTheme.LIGHT,
                    null, null, false, com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.BASIC,
                    false).toCompletableFuture().get(30, TimeUnit.SECONDS);
            assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE,
                    controller.finishControlledArkansasProjection(estimate));
            assertNull(controller.getAcceptedProjectionSnapshot());
        }
    }

    @Test
    void nativeFixturesRoundTrip() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var repository = new JsonRetirementPlanRepository();
        var output = Files.createDirectories(Path.of("target", "b2d", "windows"));
        for (var id : List.of("L03-FL-funded", "L04-AZ-arizona", "L02-CA-estCA", "L02-MI-couple",
                "L02-MI-productTaxFund-MONEY_MARKET-PRIMARY", "L02-MI-singleRmdEmployer")) {
            var fixture = fixtures.create(id);
            var path = output.resolve(id + ".json");
            repository.save(fixture.plan(), path);
            var reopened = repository.load(path);
            assertEquals(CompleteProjectionSnapshot.freeze(fixture.plan()), CompleteProjectionSnapshot.freeze(reopened));
            assertEquals(fixture.plan().getBasicStateTaxEstimatorAssumptions(), reopened.getBasicStateTaxEstimatorAssumptions());
            try (var session = new TaxCompatibilityTest.Session(directory, fixture.enabled())) {
                var result = session.observe(id, new CompatibilityFixtures.Scenario(reopened, fixture.enabled()));
                if (id.endsWith("couple")) assertTrue(result.get("msg").toString().contains("single-person"));
                else assertEquals("CALCULATED", result.get("outcome"), id);
            }
        }
    }

    // Frozen single worksheet. No other brackets are reached in the estimator cases.
    private static BigDecimal federal(BigDecimal income) {
        var taxable = income.subtract(n("16100")).max(ZERO);
        return taxable.min(n("12400")).multiply(n(".10"))
                .add(taxable.subtract(n("12400")).max(ZERO).min(n("38000")).multiply(n(".12")))
                .add(taxable.subtract(n("50400")).max(ZERO).multiply(n(".22")));
    }

    private static BigDecimal state(BigDecimal income) {
        return income.multiply(n(".0425")).setScale(2, HALF_UP);
    }

    private static void estimator(String id, ProjectionYear y) {
        boolean second = y.getCalendarYear() == 2027;
        boolean zero = id.contains("Zero");
        boolean pensions = id.contains("TaxFund");
        boolean pretax = !zero && ApprovedAdmissions.REGISTER.get(id).group().equals("C27");
        var estimate = y.basicEstimatedStateTax().orElseThrow().estimate();
        money("4.25", estimate.assumptions().planningRate());
        assertTrue(y.stateTaxCalculation().isEmpty());
        var income = pensions ? n("72000") : ZERO;
        var expenses = zero ? ZERO : pensions ? n("60000") : n("30000");
        var net = expenses.add(n("2434.80")).subtract(income);
        var spend = net.max(ZERO);
        var available = net.negate().max(ZERO);
        var retained = second && pretax ? n(pensions ? ".0044" : ".0032") : ZERO;
        var funding = pensions ? n(pretax ? "684.48" : "504.80") : pretax ? n("3690.34") : ZERO;
        var distribution = pretax ? spend.add(funding).subtract(retained) : ZERO;
        var agi = income.add(distribution);
        var tax = federal(agi).add(state(agi));
        equal(expenses, y.getAnnualExpenses());
        equal(income, y.getGuaranteedIncome());
        equal(distribution, estimate.includedPretaxDistributions());
        equal(income, estimate.includedPensionAnnuity());
        equal(agi, estimate.estimatedTaxableIncome());
        equal(agi, y.getAdjustedGrossIncome());
        // Ordinary Medicare retains the MAGI of the initial price before funding the premium.
        var medicareIncome = pretax && !pensions ? n("33217.91").subtract(retained) : income;
        equal(medicareIncome, y.getModifiedAdjustedGrossIncome());
        equal(federal(agi), y.getFederalIncomeTax());
        equal(state(agi), y.getStateIncomeTax());
        equal(funding, y.getTaxFundingWithdrawal());
        equal(spend.add(funding), y.getPortfolioWithdrawal());
        equal(retained, y.getBeginningRetainedNonQualifiedAssets());
        equal(available.add(funding).subtract(tax), y.getEndingRetainedNonQualifiedAssets());
        assertTrue(available.add(funding).compareTo(tax.setScale(2, CEILING)) >= 0);
        if (funding.signum() > 0) {
            var lower = pretax ? agi.subtract(n(".01")) : agi;
            assertTrue(available.add(funding).subtract(n(".01")).compareTo(
                    federal(lower).add(state(lower)).setScale(2, CEILING)) < 0);
        }
        var first = zero ? n("400000") : n("500000");
        var extra = id.contains("Employer") ? n("350000") : id.contains("SecondIRA") ? n("150000") : ZERO;
        var previous = second ? first.add(id.contains("Grow") ? n("20000") : ZERO).subtract(spend).subtract(funding) : first;
        var growth = id.contains("Grow") ? previous.multiply(n(".04")).setScale(2, HALF_UP) : ZERO;
        equal(previous.add(extra).add(retained), y.getBeginningInvestableAssets());
        equal(growth, y.getInvestmentGrowth());
        equal(previous.add(extra).add(growth).add(retained).subtract(net).subtract(tax), y.getEndingInvestableAssets());
        var expectedRmd = second && id.contains("Rmd") ? n(id.contains("Employer") ? "30712.26"
                : id.contains("SecondIRA") ? "23165.09" : "17504.71") : ZERO;
        equal(expectedRmd, y.getRequiredMinimumDistribution());
        equal(expectedRmd, y.getRmdDistributedInProjection());
        var active = y.getEndingAccountSnapshots().get(zero ? 1 : 0);
        var type = active.getAccount().getType();
        equal(funding.subtract(pensions ? retained : ZERO), debit(y, type, "TAX_FUNDING"));
        var employer = second && id.contains("Employer");
        if (expectedRmd.signum() > 0) {
            equal(employer ? n("17504.71") : expectedRmd, rmd(y, type));
            if (employer) {
                money("7547.17", rmd(y, TRADITIONAL_401K));
                money("5660.38", rmd(y, TRADITIONAL_403B));
            }
        }
        var employerDebits = employer ? n("13207.55") : ZERO;
        equal(spend.subtract(pensions ? ZERO : retained).subtract(employerDebits), debit(y, type, "CASH_FLOW"));
        equal(previous.add(growth).subtract(spend).subtract(funding).add(retained).add(employerDebits),
                active.getEndingBalance());
        if (id.contains("Employer")) {
            money(second ? "192452.83" : "200000", y.getEndingAccountSnapshots().get(1).getEndingBalance());
            money(second ? "144339.62" : "150000", y.getEndingAccountSnapshots().get(2).getEndingBalance());
        }
        if (id.contains("SecondIRA")) money("150000", y.getEndingAccountSnapshots().get(1).getEndingBalance());
    }

    private static BigDecimal rmd(ProjectionYear year, AccountType type) {
        return year.getIncomeSources().stream().filter(s -> s.kind() == IncomeSourceAttribution.Kind.RMD
                && s.account().orElseThrow().type() == type)
                .map(IncomeSourceAttribution::grossAmount).reduce(ZERO, BigDecimal::add);
    }

    private static BigDecimal debit(ProjectionYear year, AccountType type, String purpose) {
        return year.getIncomeSources().stream().filter(s -> s.purpose().name().equals(purpose)
                && s.account().filter(a -> a.type() == type).isPresent())
                .map(IncomeSourceAttribution::grossAmount).reduce(ZERO, BigDecimal::add);
    }

    private static void michigan(String id, ProjectionYear y) {
        boolean second = y.getCalendarYear() == 2027;
        boolean surplus = id.contains("Surplus");
        var details = y.stateTaxCalculation().orElseThrow().michiganDetails().orElseThrow();
        money("0", details.incomeTax());
        assertTrue(y.getIncomeSources().stream().noneMatch(s -> s.niit().isPresent()));
        y.getIncomeSources().stream().filter(s -> s.account().filter(a -> a.type() == BROKERAGE).isPresent())
                .forEach(s -> assertTrue(s.modeledTaxableAmount().isEmpty()));
        var rmd = !second ? ZERO : surplus ? n("19622.64") : id.contains("Rmd") ? n("18867.92") : ZERO;
        var conversion = second && id.contains("Convert") ? n("25000") : ZERO;
        var agi = rmd.add(conversion).add(second && surplus ? n("2171.32") : ZERO);
        equal(rmd, y.getRequiredMinimumDistribution());
        equal(conversion, y.getRothConversion());
        equal(agi, y.getAdjustedGrossIncome());
        equal(agi, y.getModifiedAdjustedGrossIncome());
        equal(federal(agi), y.getFederalIncomeTax());
        equal(surplus ? ZERO : n("32434.80").subtract(rmd), debit(y, BROKERAGE, "CASH_FLOW"));
        equal(surplus ? ZERO : federal(agi), debit(y, BROKERAGE, "TAX_FUNDING"));
        var ends = switch (id.substring(7)) {
            case "singleBroker" -> List.of("567565.20", "535130.40");
            case "singleRmdBroker" -> List.of("567565.20", "534853.61");
            case "singleRmdConvertBroker" -> List.of("617565.20", "582046.25");
            case "singleBrokerGrow" -> List.of("591565.20", "582793.01");
            case "singleSurplusGrowBroker" -> List.of("641005.20", "683081.21");
            case "product-BROKERAGE-PRIMARY" -> List.of("467565.20", "435130.40");
            default -> throw new AssertionError(id);
        };
        equal(n(ends.get(second ? 1 : 0)), y.getEndingInvestableAssets());
    }

    @Test
    void positiveMichiganLiabilityAboveRetirementDeduction() throws Exception {
        var id = "I05-MI-singleRmdConvertBroker";
        var scenario = new CompatibilityFixtures(directory).create(id);
        scenario.plan().setRothConversionRequest(new RothConversionRequest(true, 2027, n("80000"),
                RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME));
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var result = session.observe("positiveMichigan", scenario);
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            var year = session.controller.getCurrentProjection().getYearAt(1);
            var state = year.stateTaxCalculation().orElseThrow().michiganDetails().orElseThrow();
            money("67610", state.retirementDeduction());
            money("25357.92", state.taxableIncome());
            money("1077.7116", year.getStateIncomeTax());
            equal(year.getTotalIncomeTax(), debit(year, BROKERAGE, "TAX_FUNDING"));
        }
    }

    private static BigDecimal n(String value) { return new BigDecimal(value); }
    private static void cents(String expected, BigDecimal actual) { money(expected, actual.setScale(2, HALF_UP)); }
    private static void money(String expected, BigDecimal actual) { equal(n(expected), actual); }
    private static void equal(BigDecimal expected, BigDecimal actual) {
        assertEquals(0, expected.compareTo(actual), () -> "Expected " + expected + " but got " + actual);
    }
}
