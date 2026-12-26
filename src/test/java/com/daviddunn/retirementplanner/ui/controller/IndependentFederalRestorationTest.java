package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.AccountFactory;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.ProjectionYear;
import com.daviddunn.retirementplanner.ui.views.CompatibilityLedger;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static com.daviddunn.retirementplanner.domain.model.AccountOwnership.*;
import static org.junit.jupiter.api.Assertions.*;

class IndependentFederalRestorationTest {
    @TempDir Path scratch;

    @ParameterizedTest
    @ValueSource(strings = {"L03-MI-couplePrimaryDiesYoung", "L03-FL-all18SpouseDiesBen"})
    void desktopInputs(String id) throws Exception {
        var fixture = new CompatibilityFixtures(scratch).create(id);
        var path = Files.createDirectories(Path.of("target", "b2e2", "windows")).resolve(id + ".json");
        var repository = new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository();
        repository.save(fixture.plan(), path);
        try (var session = new TaxCompatibilityTest.Session(scratch, false)) {
            var result = session.observe(id, new CompatibilityFixtures.Scenario(repository.load(path), false));
            assertEquals(id.endsWith("Young") ? 5 : 9, result.get("authority"));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I02-MI-couplePrimaryDiesYoung", "I02bas-MI-coupleSpouseDiesYoung"})
    void firstAccessibleOccurrenceFundsBothDebits(String id) throws Exception {
        var fixtures = new CompatibilityFixtures(scratch);
        var scenario = fixtures.create(id);
        var plan = scenario.plan();
        var deceased = id.contains("SpouseDies") ? SPOUSE : PRIMARY;
        var survivor = deceased == PRIMARY ? SPOUSE : PRIMARY;
        if (deceased == SPOUSE) {
            var portfolio = plan.getAccountPortfolio();
            var primary = portfolio.getAccounts().getFirst();
            portfolio.removeAccount(primary);
            portfolio.addAccount(primary);
        }
        var first = plan.getAccountPortfolio().getAccounts().getFirst();
        assertEquals(deceased, first.getOwnership());
        try (var session = new TaxCompatibilityTest.Session(scratch, false)) {
            var result = session.observe(id, scenario);
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            var snapshot = session.controller.getAcceptedProjectionSnapshot();
            assertTrue(snapshot.hasOwnerAccessibleSuccessors());
            CompatibilityLedger.verifySuccession(snapshot);
            var years = snapshot.restoreProjection().getYears();
            var death = years.get(1);
            for (var balance : death.getEndingAccountSnapshots()) money("470000", balance.getEndingBalance());
            assertTrue(death.getIncomeSources().stream().flatMap(r -> r.account().stream())
                    .allMatch(ref -> ref.owner() == survivor));
            var next = years.get(2);
            var debits = next.getIncomeSources().stream().filter(r -> r.account().isPresent()).toList();
            assertEquals(2, debits.size());
            // Solve T = 1240 + .12 * (30000 + T - 16100 - 12400), independently of the funding loop.
            var grossUp = new BigDecimal("1420").divide(new BigDecimal(".88"), 2, RoundingMode.HALF_UP);
            for (var debit : debits) {
                var ref = debit.account().orElseThrow();
                assertEquals(first.getName(), ref.name());
                assertEquals(deceased, ref.owner());
                assertEquals(survivor, debit.owner().orElseThrow());
                money(debit.purpose() == IncomeSourceAttribution.Purpose.CASH_FLOW ? "30000" : grossUp.toString(),
                        debit.grossAmount());
            }
            money(grossUp.toString(), next.getTaxFundingWithdrawal());
            money(grossUp.toString(), next.getFederalIncomeTax());
            money("438386.36", next.getEndingAccountSnapshots().getFirst().getEndingBalance());
            money("470000", next.getEndingAccountSnapshots().getLast().getEndingBalance());
            money("0", next.getRequiredMinimumDistribution());
            money("0", next.getRothConversion());
            assertNull(receipt(next).boundedExclusions());
            money("500000", first.getCurrentBalance());
            history(id, session.controller, snapshot);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"MI-all18Owner", "MI-all18Ben", "FL-all18Owner", "FL-all18Ben",
            "FL-all18SpouseDiesOwner", "FL-all18SpouseDiesBen", "MI-all18SpouseDiesBen"})
    void mixedPortfolios(String profile) throws Exception {
        var fixtures = new CompatibilityFixtures(scratch);
        var id = (profile.contains("MI-all18Spouse") ? "I02bas-" : "I02-") + profile;
        try (var session = new TaxCompatibilityTest.Session(scratch, false)) {
            var reference = session.observe("L03-" + profile, fixtures.create("L03-" + profile));
            assertEquals(9, reference.get("authority"));
            var result = session.observe(id, fixtures.create(id));
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            for (var key : List.of("rows", "ledgerDigest", "replay")) assertEquals(reference.get(key), result.get(key), key);
            var snapshot = session.controller.getAcceptedProjectionSnapshot();
            assertEquals(18, snapshot.annual().accounts().stream().map(a -> a.type()).distinct().count());
            var survivor = profile.contains("SpouseDies") ? PRIMARY : SPOUSE;
            var transfers = snapshot.annual().rothSuccession().transfers();
            assertEquals(3, transfers.size());
            assertTrue(transfers.stream().allMatch(t -> t.authorization().survivor() == survivor));
            money("475000", transfers.stream().map(t -> t.amount()).reduce(BigDecimal.ZERO, BigDecimal::add));
            var years = snapshot.restoreProjection().getYears();
            var death = years.getFirst();
            money("72000", death.getRequiredMinimumDistribution());
            money("72000", death.getAdjustedGrossIncome());
            money("4280", death.getFederalIncomeTax());
            money(profile.endsWith("Ben") ? "103405.39" : "92035.59", years.getLast().getRequiredMinimumDistribution());
            for (var year : years) {
                assertTrue(year.stateLocalTaxesDisabled());
                assertNotNull(receipt(year).boundedExclusions());
                money("0", receipt(year).tax());
            }
            history(id, session.controller, snapshot);
        }
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({"I02-FL-positive,true", "I02bas-FL-positive,true",
            "I02-FL-positiveBelow,true", "I02-FL-positive,false", "I02bas-FL-positiveBelow,false"})
    void recognizedAnnuityAndBrokerage(String id, boolean employer) throws Exception {
        var scenario = new CompatibilityFixtures(scratch).create(id);
        if (employer) scenario.plan().getAccountPortfolio().addAccount(AccountFactory.create(
                AccountType.TRADITIONAL_401K, "Employer", PRIMARY, new BigDecimal("10000")));
        try (var session = new TaxCompatibilityTest.Session(scratch, false)) {
            var result = session.observe(id, scenario);
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            var snapshot = session.controller.getAcceptedProjectionSnapshot();
            var year = snapshot.restoreProjection().getFirstYear();
            var niit = receipt(year);
            assertTrue(niit.boundedExclusions().brokerage());
            assertTrue(niit.boundedExclusions().disclosure().contains("embedded gains"));
            money("5760", niit.taxableAnnuities());
            if (id.endsWith("Below")) {
                money("0", niit.tax());
                return;
            }
            money("294240", year.getRothConversion());
            money("300000", niit.magi());
            money("10639.20", year.getAnnualMedicarePremium());
            money("218.88", niit.tax());
            money("49686.88", year.getFederalIncomeTax());
            var brokerage = year.getIncomeSources().stream().filter(r -> r.account()
                    .filter(ref -> ref.type() == AccountType.BROKERAGE).isPresent()).toList();
            assertEquals(2, brokerage.size());
            for (var source : brokerage) {
                assertTrue(source.modeledTaxableAmount().isEmpty());
                money(source.purpose() == IncomeSourceAttribution.Purpose.CASH_FLOW ? "16239.20" : "49686.88",
                        source.grossAmount());
            }
            if (employer) history(id, session.controller, snapshot);
            else StateAdmissionTest.verifyHistory(scratch, session.controller, snapshot);
        }
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.CsvSource({"I02null-FL-strictSavings,4", "I02bas-FL-sixFamily,10"})
    void repairedFederalAuthoritiesSurviveBothHistoryRoles(String id, int version) throws Exception {
        try (var session = new TaxCompatibilityTest.Session(scratch, true)) {
            var plan = new CompatibilityFixtures(scratch).create(id).plan();
            var result = session.observe(id, new CompatibilityFixtures.Scenario(plan, true));
            assertEquals(version, result.get("authority"));
            var snapshot = session.controller.getAcceptedProjectionSnapshot();
            for (var year : snapshot.restoreProjection().getYears()) {
                assertEquals(version == 4, receipt(year).boundedExclusions() == null);
            }
            StateAdmissionTest.verifyHistory(scratch, session.controller, snapshot);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"I02null-MI-singleCashGrow", "I02bas-MI-couplePrimaryDiesFullNoBenefitNoPenSchedOwner",
            "I02null-MI-successPrimaryDiesYoungReserveOwner-ROTH_IRA-PRIMARY",
            "I02-MI-coupleSpouseDiesRmdConvertSchedBen", "L03-MI-coupleSpouseDiesRmdConvertSchedBen"})
    void retainedScopeSurvivesBothHistoryRoles(String id) throws Exception {
        try (var session = new TaxCompatibilityTest.Session(scratch, false)) {
            var result = session.observe(id, new CompatibilityFixtures(scratch).create(id));
            boolean legacy = id.startsWith("L03");
            boolean strict = !legacy && id.endsWith("ConvertSchedBen");
            assertEquals(legacy ? 9 : strict ? 4 : 10, result.get("authority"), id);
            var snapshot = session.controller.getAcceptedProjectionSnapshot();
            for (var year : snapshot.restoreProjection().getYears()) {
                assertEquals(strict, receipt(year).boundedExclusions() == null);
            }
            StateAdmissionTest.verifyHistory(scratch, session.controller, snapshot);
        }
    }

    private static com.daviddunn.retirementplanner.domain.tax.NetInvestmentIncomeTaxCalculation receipt(ProjectionYear year) {
        return year.getIncomeSources().stream().flatMap(r -> r.niit().stream()).findFirst().orElseThrow();
    }

    private void history(String id, ApplicationController controller, CompleteProjectionSnapshot snapshot) throws Exception {
        assertEquals(10, snapshot.version());
        assertTrue(snapshot.independentFederalNiit());
        assertTrue(snapshot.inputsDocument().contains("beneficiaryRules"));
        assertThrows(IllegalArgumentException.class, () -> replace(snapshot, 4, snapshot.provenance()));
        assertThrows(IllegalArgumentException.class, () -> replace(snapshot, 10, snapshot.provenance() + "/invalid"));
        StateAdmissionTest.verifyHistory(scratch, controller, snapshot);
        var output = Files.createDirectories(Path.of("target", "b2e2", "windows"));
        var name = id.endsWith("positive") ? id + "-with401k" : id;
        var fixture = output.resolve(name + ".json");
        controller.saveAs(fixture);
        controller.getSnapshotCopyCompletion().toCompletableFuture().get(30, java.util.concurrent.TimeUnit.SECONDS);
        controller.newPlan();
        controller.open(fixture);
        controller.getProjectionRestoration().toCompletableFuture().get(30, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(snapshot.id(), controller.getCurrentPlan().getBaseline().getProjectionSnapshotId());
        assertEquals(10, controller.getAcceptedProjectionSnapshot().version());
    }

    private static void replace(CompleteProjectionSnapshot original, int version, String stamp) {
        new CompleteProjectionSnapshot(version, original.id(), original.owner(), original.sourcePlanId(),
                original.acceptedAt(), original.inputsDocument(), original.inputDigest(), stamp, original.annual(),
                original.nonInvestable(), original.summary(), original.people());
    }

    private static void money(String expected, BigDecimal value) {
        assertEquals(new BigDecimal(expected).setScale(2), value.setScale(2, RoundingMode.HALF_UP));
    }
}
