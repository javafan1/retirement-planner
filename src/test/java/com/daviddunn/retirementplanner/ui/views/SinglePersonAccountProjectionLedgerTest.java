package com.daviddunn.retirementplanner.ui.views;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.*;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import javafx.application.Platform;
import javafx.scene.control.*;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

import static com.daviddunn.retirementplanner.domain.model.AccountOwnership.PRIMARY;
import static org.junit.jupiter.api.Assertions.*;

class SinglePersonAccountProjectionLedgerTest {
    @BeforeAll
    static void startFx() throws Exception {
        AssumptionsViewTest.startFx();
    }

    @Test
    void singleOwnerLedgerShowsIndependentOccurrencesAndActualSourceAttribution() {
        var controller = fixture();
        var snapshot = controller.getAcceptedProjectionSnapshot();
        assertFalse(snapshot.restoreInputs().getHousehold().hasSpouse());
        assertNull(snapshot.restoreInputs().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance());
        assertNull(snapshot.annual().rothSuccession());
        var ledger = new AccountProjectionLedger(snapshot);
        var initial = ledger.rows(0);
        var order = initial.stream().map(AccountProjectionLedger.Row::occurrence).toList();
        assertEquals(7, initial.size());
        assertEquals(2, initial.stream().filter(row -> row.name().equals("Traditional")).count());
        assertEquals(2, initial.stream().filter(row -> row.name().equals("Roth")).count());
        assertEquals(0, initial.get(0).closing().signum());
        assertEquals(0, initial.get(4).closing().signum());
        assertEquals("Active", initial.get(4).status());
        money("0", initial.get(4).netChange());
        money("5000", initial.get(3).netChange());
        assertNull(initial.get(4).recordedIn());
        assertNull(initial.get(6).recordedIn());

        var rmd = initial.stream().flatMap(row -> row.activity().stream())
                .filter(event -> event.description().equals("RMD withdrawal"))
                .map(AccountProjectionLedger.Activity::out).reduce(BigDecimal.ZERO, BigDecimal::add);
        money("11000", rmd);
        assertTrue(initial.get(0).activity().stream().anyMatch(event -> event.description().equals("RMD withdrawal")));
        var employer = initial.get(5).activity().stream().filter(event -> event.description().equals("RMD withdrawal"))
                .findFirst().orElseThrow();
        money("1000", employer.out());
        assertNull(employer.in());
        money("5000", initial.get(3).recordedIn());
        assertTrue(initial.get(3).activity().stream().anyMatch(event -> event.description().equals("Roth conversion in")));
        assertTrue(initial.get(1).activity().stream().anyMatch(event -> event.description().equals("Roth conversion out")));

        for (int year = 0; year < ledger.years().size(); year++) {
            var rows = ledger.rows(year);
            assertEquals(order, rows.stream().map(AccountProjectionLedger.Row::occurrence).toList());
            for (var row : rows) {
                assertEquals(PRIMARY, row.originalOwner());
                assertEquals("PRIMARY", row.effectiveOwner());
                assertTrue(row.activity().stream().noneMatch(event ->
                        event.description().contains("Survivor") || event.description().contains("rollover")));
                var frozenBalance = snapshot.annual().years().get(year).balances().stream()
                        .filter(balance -> balance.account() == row.occurrence()).findFirst().orElseThrow();
                assertEquals(frozenBalance.endingBalance(), row.closing());
                if (year > 0) assertEquals(ledger.rows(year - 1).get(row.occurrence()).closing(), row.opening());
            }
            money("0", rows.getFirst().closing());
            assertEquals("Depleted", rows.getFirst().status());
            money("0", rows.get(4).closing());
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void yearControlsAndFrozenRoleSelectionNeverChangePlanInputs(@TempDir Path folder) throws Exception {
        var controller = fixture();
        var original = controller.getAcceptedProjectionSnapshot();
        controller.saveCurrentAsBaseline("Single baseline");
        var changed = controller.getCurrentPlan().getAccountPortfolio().getAccounts().get(6);
        changed.setCurrentBalance(new BigDecimal("210000"));
        controller.invalidateProjection();
        assertNotNull(controller.getCurrentProjection());
        var current = controller.getAcceptedProjectionSnapshot();
        controller.saveAs(folder.resolve("single-source.json"));
        var copy = folder.resolve("single-copy.json");
        controller.saveAs(copy);
        var reopened = new ApplicationController();
        reopened.open(copy);
        reopened.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);

        var task = new FutureTask<>(() -> {
            var before = CompleteProjectionSnapshot.freeze(reopened.getCurrentPlan());
            long revision = reopened.getSourcePlanRevision();
            var view = new AccountProjectionLedgerView(reopened);
            view.refreshProjections();
            var projections = (ComboBox<Object>) view.lookup("#ledger-projection");
            var years = (ComboBox<Integer>) view.lookup("#ledger-year");
            var table = (TableView<AccountProjectionLedger.Row>) view.lookup("#ledger-accounts");
            var previous = (Button) view.lookup("#ledger-previous-year");
            var next = (Button) view.lookup("#ledger-next-year");
            var slider = (Slider) view.lookup("#ledger-year-slider");
            assertTrue(previous.isDisabled());
            assertEquals("Unavailable", table.getColumns().stream().filter(column -> column.getText().equals("Growth / loss"))
                    .findFirst().orElseThrow().getCellData(0));
            assertEquals("Unavailable", table.getColumns().stream().filter(column -> column.getText().equals("Recorded in"))
                    .findFirst().orElseThrow().getCellData(4));
            table.getSelectionModel().select(6);
            money("210000", table.getSelectionModel().getSelectedItem().opening());
            next.fire();
            assertEquals(2041, years.getValue());
            assertEquals(1, slider.getValue());
            assertEquals(6, table.getSelectionModel().getSelectedItem().occurrence());
            years.setValue(2042);
            assertTrue(next.isDisabled());
            slider.setValue(0);
            assertEquals(2040, years.getValue());
            assertTrue(previous.isDisabled());
            ((CheckBox) view.lookup("#ledger-account-history")).setSelected(true);
            assertEquals(3, table.getItems().size());
            assertTrue(table.getItems().stream().allMatch(row -> row.occurrence() == 6));

            projections.getSelectionModel().select(1);
            assertEquals("Baseline", projections.getValue().toString());
            money("200000", table.getItems().get(6).opening());
            assertEquals(before, CompleteProjectionSnapshot.freeze(reopened.getCurrentPlan()));
            assertEquals(revision, reopened.getSourcePlanRevision());
            assertEquals(current.id(), reopened.getAcceptedProjectionSnapshot().id());
            return null;
        });
        Platform.runLater(task);
        task.get(30, TimeUnit.SECONDS);

        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                .get(15, TimeUnit.SECONDS)));
        assertEquals(original.id(), reopened.getAcceptedProjectionSnapshot().id());
        money("200000", new AccountProjectionLedger(reopened.getAcceptedProjectionSnapshot()).rows(0).get(6).opening());
        reopened.save();
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                .get(15, TimeUnit.SECONDS)));
        assertEquals(current.id(), reopened.getAcceptedProjectionSnapshot().id());
    }

    @Test
    void currentLedgerIdentifiesRetainedInputsAfterAnEdit() throws Exception {
        var task = new FutureTask<>(() -> {
            var controller = fixture();
            var accepted = controller.getAcceptedProjectionSnapshot();
            var view = new AccountProjectionLedgerView(controller);
            view.refreshProjections();
            var projections = (ComboBox<?>) view.lookup("#ledger-projection");
            assertEquals("Current (accepted)", projections.getValue().toString());
            controller.getCurrentPlan().getAccountPortfolio().addAccount(
                    new RothIRA("Later editable account", PRIMARY, BigDecimal.ZERO));
            controller.markModified();
            controller.invalidateProjection();
            view.refreshProjections();
            assertEquals("Current (retained — inputs changed)", projections.getValue().toString());
            assertSame(accepted, controller.getAcceptedProjectionSnapshot());
            return null;
        });
        Platform.runLater(task);
        task.get(30, TimeUnit.SECONDS);
    }

    @Test
    void unsupportedSinglePersonCoupleDeathScenarioDoesNotCreateASurvivor() {
        var plan = fixture().getCurrentPlan();
        var existing = plan.getPlanningAssumptions();
        var death = new DeathScenarioAssumptions(DeathScenario.PRIMARY_DIES, 2042, 67, BigDecimal.ONE);
        var invalid = new PlanningAssumptions(existing.getEconomicAssumptions(), existing.getTaxAssumptions(),
                existing.getWithdrawalAssumptions(), death, 3, LocalDate.of(2040, 1, 1),
                existing.getStateTaxAssumptions());
        var refusal = assertThrows(IllegalArgumentException.class,
                () -> new RetirementPlan(plan.getHousehold(), plan.getAccountPortfolio(), invalid));
        assertTrue(refusal.getMessage().contains("single-person"));
    }

    @Test
    void workspaceMenuOpensAndClosesLedgerWithoutRecalculating() throws Exception {
        var task = new FutureTask<>(() -> {
            var controller = fixture();
            var window = new com.daviddunn.retirementplanner.ui.MainWindow(controller);
            var root = window.createScene().getRoot();
            var accepted = controller.getAcceptedProjectionSnapshot();
            var before = CompleteProjectionSnapshot.freeze(controller.getCurrentPlan());
            long revision = controller.getSourcePlanRevision();
            var menu = com.daviddunn.retirementplanner.ui.MainWindowTestSupport.menuBar(root).getMenus().get(1);
            var item = menu.getItems().stream().filter(entry -> "view-account-projection-ledger".equals(entry.getId()))
                    .findFirst().orElseThrow();
            item.fire();
            var table = (TableView<?>) root.lookup("#ledger-accounts");
            assertEquals(7, table.getItems().size());
            var frame = table.getParent().getParent();
            ((Button) frame.lookup(".workspace-close-button")).fire();
            assertTrue(menu.getItems().stream().filter(entry -> "view-results-summary".equals(entry.getId()))
                    .map(RadioMenuItem.class::cast).findFirst().orElseThrow().isSelected());
            assertEquals(before, CompleteProjectionSnapshot.freeze(controller.getCurrentPlan()));
            assertEquals(revision, controller.getSourcePlanRevision());
            assertSame(accepted, controller.getAcceptedProjectionSnapshot());
            return null;
        });
        Platform.runLater(task);
        task.get(30, TimeUnit.SECONDS);
    }

    private static ApplicationController fixture() {
        var person = new Person("Primary", "Synthetic", LocalDate.of(1965, 2, 1));
        var accounts = new AccountPortfolio();
        accounts.addAccount(new TraditionalIRA("Traditional", PRIMARY, new BigDecimal("100")));
        accounts.addAccount(new TraditionalIRA("Traditional", PRIMARY, new BigDecimal("200000")));
        accounts.addAccount(new RolloverIRA("Rollover", PRIMARY, new BigDecimal("45900")));
        accounts.addAccount(new RothIRA("Roth", PRIMARY, new BigDecimal("40000")));
        accounts.addAccount(new RothIRA("Roth", PRIMARY, BigDecimal.ZERO));
        accounts.addAccount(new Traditional401K("Employer account", PRIMARY, new BigDecimal("24600")));
        accounts.addAccount(new CheckingAccount("Checking", PRIMARY, new BigDecimal("200000")));
        for (var account : accounts.getAccounts()) {
            if (account.getType().isSubjectToOwnerRmd()) {
                account.setOpeningRmdAccountData(new OpeningRmdAccountData(2040, account.getCurrentBalance(), BigDecimal.ZERO));
            }
        }
        var assumptions = new PlanningAssumptions(
                new EconomicAssumptions(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO),
                new TaxAssumptions(BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, FilingStatus.SINGLE, BigDecimal.ZERO),
                new WithdrawalAssumptions(WithdrawalStrategyType.TAXABLE_FIRST),
                new DeathScenarioAssumptions(DeathScenario.BOTH_SURVIVE, null), 3, LocalDate.of(2040, 1, 1),
                StateTaxAssumptions.simplified(StateTaxJurisdiction.FL));
        var plan = new RetirementPlan(new Household(person), accounts, assumptions);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2040, new BigDecimal("5000"),
                RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME));
        var controller = new ApplicationController();
        controller.newPlan(plan);
        assertNotNull(controller.getCurrentProjection());
        return controller;
    }

    private static void money(String expected, BigDecimal value) {
        assertNotNull(value);
        assertEquals(0, new BigDecimal(expected).compareTo(value), () -> "Actual " + value);
    }
}
