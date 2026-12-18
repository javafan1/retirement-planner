package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.TaxPolicyResolution;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;
import com.daviddunn.retirementplanner.domain.projection.ProjectionYear;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.ui.views.CompatibilityLedger;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.MethodSource;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.*;

import static com.daviddunn.retirementplanner.domain.model.AccountOwnership.*;
import static com.daviddunn.retirementplanner.domain.model.AccountType.*;
import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

class FederalAdmissionTest {
    @TempDir Path directory;

    static Set<String> candidates() {
        return ApprovedAdmissions.FEDERAL.keySet();
    }

    @ParameterizedTest
    @MethodSource("candidates")
    void executeAndRestore(String id) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var scenario = fixtures.create(id);
        var plan = scenario.plan();
        var change = ApprovedAdmissions.FEDERAL.get(id);
        var document = CompleteProjectionSnapshot.freeze(plan);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var result = session.observe(id, scenario);
            assertEquals(change.fingerprint(), result.get("fingerprint"));
            assertEquals(document, CompleteProjectionSnapshot.freeze(plan));
            if (ApprovedAdmissions.ACCESS.equals(id)) {
                assertTrue(ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(plan));
                assertEquals("CALCULATED", result.get("outcome"));
                assertEquals(true, result.get("ownerAccessible"));
                var frozen = CompleteProjectionSnapshot.FrozenIndependentTaxInputs.decode(
                        session.controller.getAcceptedProjectionSnapshot().inputsDocument());
                var refusal = assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                        () -> com.daviddunn.retirementplanner.domain.projection.IndependentTaxProjection.executeFrozen(
                                plan, frozen.governmentRules().rules(), frozen.niitRules()));
                assertEquals(change.diagnostic(), refusal.getMessage());
                var control = fixtures.create(id.replace("I02", "L03"));
                var legacy = session.observe(id.replace("I02", "L03"), control);
                assertEquals(true, legacy.get("ownerAccessible"));
                assertEquals(legacy.get("ledgerDigest"), result.get("ledgerDigest"));
                assertEquals(legacy.get("rows"), result.get("rows"));
                var balances = session.controller.getCurrentProjection().getYears().get(2).getEndingAccountSnapshots();
                cents("438386.36", balances.getFirst().getEndingBalance());
                cents("470000", balances.getLast().getEndingBalance());
                return;
            }
            assertEquals("CALCULATED", result.get("outcome"), () -> id + " " + result.get("msg"));
            var snapshot = session.controller.getAcceptedProjectionSnapshot();
            assertTrue(snapshot.matches(plan));
            assertEquals(change.authority(), "V" + snapshot.version());
            assertEquals(16, snapshot.annual().schemaVersion());
            var intent = TaxPolicyResolution.fresh(plan, false);
            var history = TaxPolicyResolution.historical(snapshot);
            assertEquals(intent.independent(), history.independent());
            assertEquals(intent.rawMode(), history.rawMode());
            CompatibilityLedger.verifySuccession(snapshot);
            verifyYears(id, plan, snapshot);
            StateAdmissionTest.verifyHistory(directory, session.controller, snapshot);
            if (id.startsWith("I") || change.group().equals("B10") && id.startsWith("L03")) {
                var control = (id.startsWith("I02") ? "L03" : "L01") + id.substring(3);
                var reference = session.observe(control, fixtures.create(control));
                assertEquals(reference.get("ledgerDigest"), result.get("ledgerDigest"));
                assertEquals(economics(reference), economics(result));
            }
        }
    }

    // Compare the economics separately. The full streams and verifyYears protect receipt scope.
    private static List<Map<?, ?>> economics(Map<String, Object> result) {
        List<Map<?, ?>> rows = new ArrayList<>();
        for (var entry : (List<?>) result.get("rows")) {
            Map<Object, Object> row = new HashMap<>((Map<?, ?>) entry);
            row.replaceAll((key, value) -> value instanceof BigDecimal n ? n.stripTrailingZeros() : value);
            row.remove("bounded");
            row.remove("niit");
            row.remove("status");
            rows.add(row);
        }
        return rows;
    }

    private static void verifyYears(String id, RetirementPlan plan, CompleteProjectionSnapshot snapshot) {
        var years = snapshot.restoreProjection().getYears();
        var death = plan.getPlanningAssumptions().getDeathScenarioAssumptions();
        int died = death.getDeathYear();
        var survivor = death.getDeathScenario() == DeathScenario.PRIMARY_DIES ? SPOUSE : PRIMARY;
        var spending = id.contains("reported") || id.contains("scheduled") ? ZERO : new BigDecimal("30000");
        var opening = plan.getAccountPortfolio().getAccounts().stream().map(a -> a.getCurrentBalance())
                .reduce(ZERO, BigDecimal::add);
        var retained = ZERO;
        for (var y : years) {
            int year = y.getCalendarYear();
            assertTrue(y.stateLocalTaxesDisabled());
            cents("0", y.getStateIncomeTax());
            cents("0", y.getInvestmentGrowth());
            var accounts = y.getEndingAccountSnapshots().stream().map(b -> b.getEndingBalance())
                    .reduce(ZERO, BigDecimal::add);
            var end = accounts.add(y.getEndingRetainedNonQualifiedAssets());
            close(end, y.getEndingInvestableAssets());
            close(opening.add(y.getGuaranteedIncome()).subtract(spending)
                    .subtract(y.getAnnualMedicarePremium()).subtract(y.getFederalIncomeTax()), end);
            opening = end;
            var receipts = y.getIncomeSources().stream().flatMap(r -> r.niit().stream()).toList();
            assertEquals(id.startsWith("I02") || id.startsWith("L03") ? 1 : 0, receipts.size());
            for (var receipt : receipts) {
                assertEquals(snapshot.version() == 9, receipt.boundedExclusions() != null);
                cents("0", receipt.tax());
                assertEquals(year <= died ? "MARRIED_FILING_JOINTLY" : "SINGLE", receipt.filingStatus().name());
            }
            BigDecimal rmd = ZERO, tax = ZERO, converted = ZERO, cash = ZERO;
            for (var source : y.getIncomeSources()) {
                if (source.account().isEmpty()) continue;
                var ref = source.account().orElseThrow();
                if (ref.type().requiresIndividualOwnership()) {
                    assertEquals(year < died ? ref.owner() : survivor, source.owner().orElseThrow());
                }
                if (source.kind() == IncomeSourceAttribution.Kind.ROTH_CONVERSION) {
                    assertEquals(TRADITIONAL_IRA, ref.type());
                    assertEquals(survivor, ref.owner());
                    assertEquals(ROTH_IRA, source.destination().orElseThrow().type());
                    assertEquals(survivor, source.destination().orElseThrow().owner());
                    converted = converted.add(source.grossAmount());
                } else if (source.kind() == IncomeSourceAttribution.Kind.RMD) {
                    assertEquals(TRADITIONAL_IRA, ref.type());
                    rmd = rmd.add(source.grossAmount());
                } else if (source.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING) {
                    tax = tax.add(source.grossAmount());
                } else {
                    cash = cash.add(source.grossAmount());
                }
            }
            close(y.getRmdDistributedInProjection(), rmd);
            close(y.getRequiredMinimumDistribution(), rmd);
            if (id.endsWith("Ben") && year > died) {
                var obligation = y.beneficiaryIraRmd();
                assertEquals(survivor, obligation.beneficiary());
                assertEquals(survivor == PRIMARY ? SPOUSE : PRIMARY, obligation.decedent());
                int first = id.contains("reported") ? 2037 : died + 1;
                assertEquals(first, obligation.firstDistributionYear());
                if (year < first) {
                    assertNull(obligation.divisor());
                    cents("0", obligation.requiredAmount());
                } else {
                    String factor = id.contains("scheduled") ? "18" : year == 2036 ? "14.1" : "13.3";
                    var divisor = new BigDecimal(factor);
                    assertEquals(0, divisor.compareTo(obligation.divisor()));
                    var amount = obligation.priorBalance().divide(divisor, 2, java.math.RoundingMode.HALF_UP);
                    assertEquals(0, amount.compareTo(obligation.requiredAmount()));
                }
            }
            close(y.getRothConversion(), converted);
            var need = spending.add(y.getAnnualMedicarePremium()).subtract(y.getGuaranteedIncome()).subtract(rmd).max(ZERO);
            close(need.subtract(retained).max(ZERO), cash);
            close(y.getTaxFundingWithdrawal().subtract(retained.subtract(need).max(ZERO)).max(ZERO), tax);
            retained = y.getEndingRetainedNonQualifiedAssets();
            if (!plan.getConditionalBenefits().isEmpty()) conditional(id, y, died, survivor, plan);
            if (id.contains("reported") && year == 2035) cents(id.endsWith("Ben") ? "10000" : "15000", rmd);
            if (id.contains("scheduled")) {
                cents("20000", converted);
                if (year == 2040) {
                    cents("40000", rmd);
                    cents("60000", y.getAdjustedGrossIncome());
                    cents("2840", y.getFederalIncomeTax());
                    var balances = y.getEndingAccountSnapshots();
                    cents("768000", balances.getFirst().getEndingBalance());
                    cents("80000", balances.get(1).getEndingBalance());
                    cents("30000", balances.getLast().getEndingBalance());
                } else cents(id.endsWith("Ben") ? "42666.67" : "0", rmd);
            }
            if (id.contains("Sched")) cents(year >= died ? "25000" : "0", converted);
            if (id.contains("Reserve")) {
                cents("0", y.getFederalIncomeTax());
                cents("0", converted);
                cents("0", retained);
                cents("500000", y.getEndingAccountSnapshots().getFirst().getEndingBalance());
                if (!id.contains("Combo")) cents("0", rmd);
                else if (year == 2035) cents("10162.60", rmd);
            }
        }
        if (id.contains("Reserve")) {
            var own = snapshot.annual().rothSuccession().ownAccounts();
            assertEquals(1, own.size());
            var event = own.getFirst();
            assertEquals(survivor == PRIMARY ? SPOUSE : PRIMARY, event.originalOwner());
            assertEquals(survivor, event.survivor());
            assertEquals(LocalDate.of(died + 1, 1, 1), event.effectiveDate());
            cents("500000", event.openingPrincipal());
            cents(id.contains("Young") ? "580000" : id.contains("Combo") ? "780521.60" : "565391.20", opening);
        }
    }

    private static void conditional(String id, ProjectionYear y, int died, AccountOwnership survivor, RetirementPlan plan) {
        int year = y.getCalendarYear();
        boolean date = id.endsWith("Date");
        boolean life = id.endsWith("Life");
        boolean lump = life || id.endsWith("Lump");
        boolean due = date ? year < died : lump ? year == died : year >= died;
        var payments = y.getIncomeSources().stream().filter(s -> s.conditionalBenefit().isPresent()).toList();
        assertEquals(due ? 1 : 0, payments.size());
        if (due) {
            var receipt = payments.getFirst().conditionalBenefit().orElseThrow();
            receipt.validateDefinition(plan.getConditionalBenefits().getFirst());
            assertEquals(date ? PRIMARY : survivor, payments.getFirst().owner().orElseThrow());
            assertEquals(LocalDate.of(date ? 2026 : died, 1, 1), receipt.eventDate());
            assertEquals(LocalDate.of(year, 1, 1), receipt.paymentStart());
            assertEquals(lump ? 0 : 12, receipt.months());
            cents(lump ? "10000" : "6000", receipt.gross());
            cents(life ? "10000" : "0", receipt.excluded());
            cents(life ? "0" : lump ? "10000" : "6000", receipt.taxable());
        }
        if (id.contains("Full")) {
            var pensions = y.getIncomeSources().stream().filter(s -> s.pension().isPresent()).toList();
            assertEquals(2, pensions.size());
            for (var source : pensions) {
                var original = source.pension().orElseThrow().originalOwner();
                assertEquals(year < died ? original : survivor, source.owner().orElseThrow());
                cents(year < died || original == survivor ? "36000" : "18000", source.grossAmount());
            }
            cents(year < died ? "33048" : "18360", y.getSocialSecurityResult().householdBenefit());
            if (year >= died) cents("78360", y.getGuaranteedIncome());
            if (year == died) {
                cents("20325.20", y.getRequiredMinimumDistribution());
                cents("120931.20", y.getAdjustedGrossIncome());
                cents("10151.74", y.getFederalIncomeTax());
            }
            if (year == died + 1) cents(id.endsWith("Ben") ? "54645.58" : "40281.64", y.getRequiredMinimumDistribution());
        } else if (year == died) {
            cents(life ? "22434.80" : "32460.89", y.getAdjustedGrossIncome());
            cents(life ? "0" : "26.09", y.getFederalIncomeTax());
        } else if (year > died) {
            cents("1945.65", y.getFederalIncomeTax());
        }
    }

    @Test
    void shortageIsNotADeathYearRothWithdrawal() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            for (var id : ApprovedAdmissions.SHORTAGES) {
                var result = session.observe(id, fixtures.create(id));
                assertEquals("EXPECTED_REFUSAL", result.get("outcome"));
                assertNull(session.controller.getAcceptedProjectionSnapshot());
                var failure = session.controller.getCurrentFundingFailure().orElseThrow();
                assertEquals(2035, failure.calendarYear());
                cents("30000", failure.shortfallAmount());
                cents("0", failure.availableAmount());
            }
        }
    }

    @Test
    void cancelledOrEditedIndependentSuccessionDoesNotPublish() throws Exception {
        var plan = new CompatibilityFixtures(directory).create("I02-MI-scheduledOwner").plan();
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var controller = session.controller;
            controller.newPlan(plan);
            assertNull(controller.getCurrentProjection());
            var cancelled = controller.beginIndependentTaxProjection();
            cancelled.cancel();
            cancelled.completion().handle((work, failure) -> null).toCompletableFuture()
                    .get(30, java.util.concurrent.TimeUnit.SECONDS);
            assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE,
                    controller.finishControlledArkansasProjection(cancelled));
            assertNull(controller.getAcceptedProjectionSnapshot());
            var late = controller.beginIndependentTaxProjection();
            late.completion().toCompletableFuture().get(30, java.util.concurrent.TimeUnit.SECONDS);
            plan.getAccountPortfolio().getAccounts().getLast().deposit(BigDecimal.ONE);
            controller.markModified();
            assertEquals(ApplicationController.ControlledProjectionStatus.OBSOLETE,
                    controller.finishControlledArkansasProjection(late));
            assertNull(controller.getAcceptedProjectionSnapshot());
        }
    }

    @Test
    void nativeFixturesRoundTrip() throws Exception {
        var output = Files.createDirectories(Path.of("target", "b2e", "windows"));
        var fixtures = new CompatibilityFixtures(directory);
        var repository = new JsonRetirementPlanRepository();
        for (var id : List.of("L03-FL-all18Owner", "L01-MI-couplePrimaryDiesFullSchedOwner",
                "L01-MI-coupleSpouseDiesFullSchedBen", "L03-MI-couplePrimaryDiesCondLife",
                "L01-MI-successPrimaryDiesYoungReserveOwner-ROTH_IRA-PRIMARY",
                "L03-MI-successSpouseDiesRmdPostReserveBen-ROTH_IRA-SPOUSE",
                "L03-MI-successPrimaryDiesRmdOwner-ROTH_IRA-PRIMARY", "L04-AZ-arizona")) {
            var fixture = fixtures.create(id);
            var path = output.resolve(id + ".json");
            repository.save(fixture.plan(), path);
            var reopened = repository.load(path);
            assertEquals(CompleteProjectionSnapshot.freeze(fixture.plan()), CompleteProjectionSnapshot.freeze(reopened));
            try (var session = new TaxCompatibilityTest.Session(directory, fixture.enabled())) {
                var result = session.observe(id, new CompatibilityFixtures.Scenario(reopened, fixture.enabled()));
                if (ApprovedAdmissions.SHORTAGES.contains(id)) assertNotNull(result.get("funding"));
                else assertEquals("CALCULATED", result.get("outcome"), id);
            }
        }
    }

    private static void cents(String expected, BigDecimal actual) {
        assertEquals(new BigDecimal(expected).setScale(2), actual.setScale(2, java.math.RoundingMode.HALF_UP));
    }

    private static void close(BigDecimal expected, BigDecimal actual) {
        assertTrue(expected.subtract(actual).abs().compareTo(new BigDecimal("0.01")) <= 0,
                () -> expected + " vs " + actual);
    }
}
