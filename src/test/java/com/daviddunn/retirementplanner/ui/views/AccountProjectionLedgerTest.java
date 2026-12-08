package com.daviddunn.retirementplanner.ui.views;

import com.daviddunn.retirementplanner.domain.financial.Roth401K;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.financial.SpousalRothRolloverLinkage;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.projection.SpousalIraDeathYearExecutionTest;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import javafx.application.Platform;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Slider;
import javafx.scene.control.TableView;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class AccountProjectionLedgerTest {
    @BeforeAll
    static void startFx() throws Exception {
        AssumptionsViewTest.startFx();
    }

    @Test
    void frozenInventoryKeepsDuplicateNamesAndDepletedRothSource() {
        var controller = fixture();
        var frozen = controller.getAcceptedProjectionSnapshot();
        assertEquals(14, frozen.annual().schemaVersion());
        var ledger = new AccountProjectionLedger(frozen);
        var transfer = frozen.annual().rothSuccession().transfers().getFirst();
        int employer = transfer.source().account();
        int destination = transfer.destination().account();
        var first = ledger.rows(0);
        var second = ledger.rows(1);
        assertEquals(first.stream().map(AccountProjectionLedger.Row::occurrence).toList(),
                second.stream().map(AccountProjectionLedger.Row::occurrence).toList());
        assertEquals(2, second.stream().filter(row -> row.name().equals("Identical Roth")).count());
        assertEquals(0, second.get(employer).closing().signum());
        assertEquals(0, new BigDecimal("50000").compareTo(second.get(employer).recordedOut()));
        assertEquals(0, new BigDecimal("50000").compareTo(second.get(destination).recordedIn()));
        assertNull(first.get(employer).recordedOut());
        assertEquals("Restricted", first.get(employer).status());
        assertEquals("Unavailable", first.get(employer).effectiveOwner());
        assertEquals("Transferred out", second.get(employer).status());
        assertEquals("SPOUSE (recipient)", second.get(employer).effectiveOwner());
        assertEquals(0, new BigDecimal("-50000").compareTo(second.get(employer).netChange()));
        var own = frozen.annual().rothSuccession().ownAccounts().getFirst().source().account();
        assertEquals("SPOUSE", second.get(own).effectiveOwner());
        assertEquals("Spouse as Owner", second.get(own).status());
        var original = controller.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst();
        original.setCurrentBalance(new BigDecimal("999999"));
        assertEquals(0, ledger.rows(0).get(employer).opening().compareTo(new BigDecimal("50000")));
    }

    @Test
    @SuppressWarnings("unchecked")
    void yearNavigationKeepsSelectedOccurrenceAndSynchronizesControls() throws Exception {
        var task = new FutureTask<>(() -> {
            var view = new AccountProjectionLedgerView(fixture());
            view.refreshProjections();
            var years = (ComboBox<Integer>) view.lookup("#ledger-year");
            var table = (TableView<AccountProjectionLedger.Row>) view.lookup("#ledger-accounts");
            var previous = (Button) view.lookup("#ledger-previous-year");
            var next = (Button) view.lookup("#ledger-next-year");
            var slider = (Slider) view.lookup("#ledger-year-slider");
            table.getSelectionModel().select(2);
            int occurrence = table.getSelectionModel().getSelectedItem().occurrence();
            assertTrue(previous.isDisabled());
            next.fire();
            assertEquals(2041, years.getValue());
            assertEquals(1, slider.getValue());
            assertEquals(occurrence, table.getSelectionModel().getSelectedItem().occurrence());
            assertTrue(next.isDisabled());
            var scope = (javafx.scene.control.Label) view.lookup("#ledger-scope");
            assertTrue(scope.getText().contains("Spousal Roth Succession"));
            assertFalse(scope.getText().contains("EXACT-GROWTH-V1"));
            var technical = (javafx.scene.control.TitledPane) view.lookup("#ledger-technical");
            assertFalse(technical.isExpanded());
            assertTrue(((javafx.scene.control.Label) technical.getContent()).getText().contains("EXACT-GROWTH-V1"));
            var net = table.getColumns().stream().filter(column -> column.getText().equals("Net change")).findFirst().orElseThrow();
            assertTrue(net.getCellData(0).toString().startsWith("-"));
            assertTrue(net.getCellData(1).toString().startsWith("+"));
            years.setValue(2040);
            slider.setValue(1);
            assertEquals(2041, years.getValue());
            ((CheckBox) view.lookup("#ledger-account-history")).setSelected(true);
            assertEquals(2, table.getItems().size());
            assertTrue(table.getItems().stream().allMatch(row -> row.occurrence() == occurrence));
            previous.fire();
            assertEquals(2040, table.getSelectionModel().getSelectedItem().year());
            return null;
        });
        Platform.runLater(task);
        task.get(30, TimeUnit.SECONDS);
    }

    @Test
    @SuppressWarnings("unchecked")
    void ledgerReadsTheSelectedFrozenRoleAfterReopenAndSwap(@org.junit.jupiter.api.io.TempDir java.nio.file.Path folder)
            throws Exception {
        var controller = fixture();
        var original = controller.getAcceptedProjectionSnapshot();
        controller.saveCurrentAsBaseline("Original");
        var live = controller.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst();
        live.setCurrentBalance(new BigDecimal("60000"));
        controller.invalidateProjection();
        assertNotNull(com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder));
        controller.saveAs(folder.resolve("original.json"));
        var path = folder.resolve("copy.json");
        controller.saveAs(path);
        var reopened = new ApplicationController();
        reopened.open(path);
        reopened.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        var task = new FutureTask<>(() -> {
            var view = new AccountProjectionLedgerView(reopened);
            view.refreshProjections();
            var projections = (ComboBox<Object>) view.lookup("#ledger-projection");
            var table = (TableView<AccountProjectionLedger.Row>) view.lookup("#ledger-accounts");
            assertEquals(0, new BigDecimal("60000").compareTo(table.getItems().getFirst().opening()));
            projections.getSelectionModel().select(1);
            assertEquals("Baseline", projections.getValue().toString());
            assertEquals(0, new BigDecimal("50000").compareTo(table.getItems().getFirst().opening()));
            return null;
        });
        Platform.runLater(task);
        task.get(30, TimeUnit.SECONDS);
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                .get(15, TimeUnit.SECONDS)));
        var afterSwap = reopened.getAcceptedProjectionSnapshot();
        assertEquals(original.id(), afterSwap.id());
        assertEquals(0, new BigDecimal("50000").compareTo(new AccountProjectionLedger(afterSwap).rows(0).getFirst().opening()));
        reopened.save();
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                .get(15, TimeUnit.SECONDS)));
        assertEquals(0, new BigDecimal("60000").compareTo(new AccountProjectionLedger(
                reopened.getAcceptedProjectionSnapshot()).rows(0).getFirst().opening()));
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(ints = {12, 13})
    void olderSchemasShowTraditionalMinimumsAsWithdrawals(int schema) {
        var plan = schema == 12 ? SpousalIraDeathYearExecutionTest.opening(true, true, 2040, "202000", "246000")
                : com.daviddunn.retirementplanner.domain.projection.SpousalPostRbd401kExecutionTest.fixture(
                        true, 2040, 1960, 1965, "404000", "246000");
        var holdings = plan.getAccountPortfolio();
        var original = holdings.getAccounts().getFirst();
        var ira = new com.daviddunn.retirementplanner.domain.financial.RolloverIRA(
                "Original rollover IRA", AccountOwnership.PRIMARY, new BigDecimal("202000"));
        ira.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                2040, new BigDecimal("202000"), BigDecimal.ZERO, true));
        if (schema == 12) holdings.replaceAccount(original, ira);
        else holdings.addAccount(ira);
        var controller = new ApplicationController();
        controller.newPlan(plan);
        assertNotNull(com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture.produceAndOpen(controller, legacyFixtures));
        var frozen = controller.getAcceptedProjectionSnapshot();
        assertEquals(schema, frozen.annual().schemaVersion());
        var historicalEngine = new com.daviddunn.retirementplanner.domain.projection.ProjectionEngine();
        var historical = assertInstanceOf(com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult.Completed.class,
                schema == 12 ? historicalEngine.projectOriginalRolloverIraFamily(plan)
                        : historicalEngine.projectCombinedSpousalFamilies(plan)).projection();
        var oldAnnual = schema == 12
                ? com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot.captureOriginalRolloverIraFamily(historical)
                : com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot.captureCombinedSpousalFamilies(historical);
        assertEquals(oldAnnual, frozen.annual());
        var old = SpousalAdmissionFreshnessTest.markerAbsentControl(frozen, oldAnnual);
        assertTrue(old.survivorFundingPolicy().isEmpty());
        assertEquals(oldAnnual, schema == 12
                ? com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot.captureOriginalRolloverIraFamily(old.restoreProjection())
                : com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot.captureCombinedSpousalFamilies(old.restoreProjection()));

        var ledger = new AccountProjectionLedger(frozen);
        var row = ledger.rows(0).stream().filter(account -> account.name().equals(ira.getName())).findFirst().orElseThrow();
        assertEquals(0, new BigDecimal("202000").compareTo(row.opening()));
        assertEquals(0, new BigDecimal("192000").compareTo(row.closing()));
        var receipt = row.activity().stream().filter(item -> item.description().equals("RMD withdrawal"))
                .findFirst().orElseThrow();
        assertEquals(0, new BigDecimal("10000").compareTo(receipt.out()));
        assertNull(receipt.in());
        assertEquals("SPOUSE (RMD recipient)", row.effectiveOwner());
        assertEquals("Death-year RMD", row.status());
        assertEquals(0, new BigDecimal("-10000").compareTo(row.netChange()));
        assertEquals("SPOUSE (beneficiary)", ledger.rows(1).get(row.occurrence()).effectiveOwner());
        assertEquals("Spouse as Beneficiary", ledger.rows(1).get(row.occurrence()).status());
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(booleans = {true, false})
    void rothEmployerRecipientRemainsDistinctFromOriginalOwnerAfterTransfer(boolean primaryDies) {
        var deceased = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var plan = com.daviddunn.retirementplanner.domain.projection.SpousalIraRmdExecutionTest.fixture(
                primaryDies ? com.daviddunn.retirementplanner.domain.model.DeathScenario.PRIMARY_DIES
                        : com.daviddunn.retirementplanner.domain.model.DeathScenario.SPOUSE_DIES,
                2033, "0", "0", false);
        var original = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new com.daviddunn.retirementplanner.domain.model.PlanningAssumptions(
                original.getEconomicAssumptions(), original.getTaxAssumptions(), original.getWithdrawalAssumptions(),
                original.getDeathScenarioAssumptions(), 4, LocalDate.of(2032, 1, 1), original.getStateTaxAssumptions()));
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().stream().filter(account -> account.getType().requiresIndividualOwnership())
                .forEach(portfolio::removeAccount);
        var employer = new Roth401K("Employer", deceased, new BigDecimal("50000"));
        var destination = new RothIRA("Receiving Roth", survivor, BigDecimal.ZERO);
        portfolio.addAccount(employer);
        portfolio.addAccount(destination);
        SpousalRothRolloverLinkage.confirm(portfolio, employer, LocalDate.of(2033, 1, 1), survivor, destination);
        var controller = new ApplicationController();
        controller.newPlan(plan);
        assertNotNull(com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture.produceAndOpen(controller, legacyFixtures));
        var frozen = controller.getAcceptedProjectionSnapshot();
        var event = frozen.annual().rothSuccession().transfers().getFirst();
        var ledger = new AccountProjectionLedger(frozen);
        var rows = ledger.history(event.source().account());
        assertEquals("Active", rows.get(0).status());
        assertEquals(deceased.toString(), rows.get(0).effectiveOwner());
        assertEquals("Restricted", rows.get(1).status());
        assertEquals("Unavailable", rows.get(1).effectiveOwner());
        for (int index = 2; index < rows.size(); index++) {
            var row = rows.get(index);
            assertEquals(deceased, row.originalOwner());
            assertEquals(survivor + " (recipient)", row.effectiveOwner());
            assertEquals("Transferred out", row.status());
            assertEquals(0, row.closing().signum());
            assertTrue(row.authorityDetail().contains("Receiving Roth (#" + (event.destination().account() + 1) + ")"));
            assertTrue(row.authorityDetail().contains("2034-01-01"));
        }
        assertEquals(0, new BigDecimal("-50000").compareTo(rows.get(2).netChange()));
        assertEquals(0, rows.get(3).netChange().signum());
        assertNull(rows.get(3).recordedOut());
    }

    @Test
    void netChangeKeepsFrozenPrecisionAndRequiresBothValues() {
        var opening = new BigDecimal("1000000000000000000.1234567890123");
        var closing = new BigDecimal("1000000000000000000.1234567890124");
        assertEquals(new BigDecimal("0.0000000000001"), row(opening, closing).netChange());
        assertEquals(new BigDecimal("-0.0000000000001"), row(closing, opening).netChange());
        assertEquals(0, row(closing, closing).netChange().signum());
        assertNull(row(null, closing).netChange());
        assertNull(row(opening, null).netChange());
    }

    private static AccountProjectionLedger.Row row(BigDecimal opening, BigDecimal closing) {
        return new AccountProjectionLedger.Row(0, 2033, "Synthetic account", "Roth IRA", AccountOwnership.PRIMARY,
                "PRIMARY", "Active", "", opening, closing, java.util.List.of());
    }

    @org.junit.jupiter.api.io.TempDir java.nio.file.Path legacyFixtures;

    private ApplicationController fixture() {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, true, 2040, "0", "0");
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().forEach(portfolio::removeAccount);
        var employer = new Roth401K("Original employer", AccountOwnership.PRIMARY, new BigDecimal("50000"));
        var recipient = new RothIRA("Identical Roth", AccountOwnership.SPOUSE, new BigDecimal("40000"));
        portfolio.addAccount(employer);
        portfolio.addAccount(recipient);
        portfolio.addAccount(new RothIRA("Identical Roth", AccountOwnership.SPOUSE, BigDecimal.ZERO));
        portfolio.addAccount(new RothIRA("Original Roth", AccountOwnership.PRIMARY, new BigDecimal("100000")));
        SpousalRothRolloverLinkage.confirm(portfolio, employer, LocalDate.of(2040, 1, 1), AccountOwnership.SPOUSE, recipient);
        var controller = new ApplicationController();
        controller.newPlan(plan);
        assertNotNull(com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture
                .produceAndOpen(controller, legacyFixtures));
        return controller;
    }
}
