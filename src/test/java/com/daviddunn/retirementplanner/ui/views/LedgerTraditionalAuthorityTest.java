package com.daviddunn.retirementplanner.ui.views;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.RolloverIRA;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.financial.TraditionalIRA;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.SpousalIraRmdExecutionTest;
import com.daviddunn.retirementplanner.domain.projection.summary.ProjectionSummaryService;
import com.daviddunn.retirementplanner.domain.projection.summary.IncomeSummaryService;
import com.daviddunn.retirementplanner.domain.projection.statistics.ProjectionStatisticsService;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class LedgerTraditionalAuthorityTest {
    @ParameterizedTest
    @CsvSource({"true,true,false", "false,true,false", "true,false,false", "false,false,false",
            "false,true,true", "false,false,true"})
    void successorAuthorityDoesNotRequireAnAttributedDebit(boolean primaryDies, boolean owner, boolean rollover, @TempDir Path directory) throws Exception {
        var scenario = primaryDies ? DeathScenario.PRIMARY_DIES : DeathScenario.SPOUSE_DIES;
        var deceased = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var plan = SpousalIraRmdExecutionTest.fixture(scenario, 2033, "100000", "100000", false);
        var assumptions = plan.getPlanningAssumptions();
        var election = owner ? SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER
                : SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY;
        plan.setPlanningAssumptions(new PlanningAssumptions(
                assumptions.getEconomicAssumptions().withSpousalInheritance(new SpousalInheritanceAssumption(election)),
                assumptions.getTaxAssumptions(), assumptions.getWithdrawalAssumptions(),
                assumptions.getDeathScenarioAssumptions(), 4, LocalDate.of(2032, 1, 1),
                assumptions.getStateTaxAssumptions()));
        var accounts = plan.getAccountPortfolio();
        var original = accounts.getAccounts(deceased).stream().filter(account -> account instanceof TraditionalIRA)
                .findFirst().orElseThrow();
        accounts.addAccount(new TraditionalIRA(original.getName(), deceased, BigDecimal.ZERO));
        accounts.addAccount(new RothIRA("Deceased Roth", deceased, new BigDecimal("40000")));
        if (rollover) accounts.addAccount(new RolloverIRA("Deceased rollover", deceased, new BigDecimal("50000")));

        var controller = new ApplicationController();
        controller.newPlan(plan);
        assertNotNull(com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture
                .produceAndOpen(controller, directory));
        var snapshot = controller.getAcceptedProjectionSnapshot();
        var planBefore = CompleteProjectionSnapshot.freeze(plan);
        var ledger = new AccountProjectionLedger(snapshot);
        assertEquals(14, snapshot.annual().schemaVersion());
        var iraRows = ledger.rows(0).stream().filter(row -> row.name().equals(original.getName())).toList();
        assertEquals(2, iraRows.size());
        assertNotEquals(iraRows.getFirst().occurrence(), iraRows.getLast().occurrence());
        var expected = survivor + (owner ? "" : " (beneficiary)");
        var expectedStatus = owner ? "Spouse as Owner" : "Spouse as Beneficiary";
        for (var initial : iraRows) {
            int index = initial.occurrence();
            assertEquals(deceased.toString(), initial.effectiveOwner());
            assertEquals("Restricted", ledger.rows(1).get(index).status());
            for (int year = 2; year < 4; year++) {
                var row = ledger.rows(year).get(index);
                assertEquals(expected, row.effectiveOwner());
                assertEquals(expectedStatus, row.status());
                assertEquals(deceased, row.originalOwner());
                assertEquals(snapshot.annual().years().get(year).balances().get(index).endingBalance(), row.closing());
            }
        }
        var zero = ledger.rows(2).get(iraRows.getLast().occurrence());
        assertEquals(0, zero.closing().signum());
        assertTrue(zero.activity().isEmpty());
        if (rollover) {
            assertEquals(expected, ledger.rows(2).stream().filter(row -> row.name().equals("Deceased rollover"))
                    .findFirst().orElseThrow().effectiveOwner());
        }
        assertEquals(planBefore, CompleteProjectionSnapshot.freeze(plan));
        assertSame(snapshot, controller.getAcceptedProjectionSnapshot());
        if (!primaryDies && owner && !rollover) {
            controller.saveCurrentAsBaseline("Traditional owner baseline");
            controller.invalidateProjection();
            assertNotNull(com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture
                    .produceAndOpen(controller, directory));
            var current = controller.getAcceptedProjectionSnapshot();
            Path path = directory.resolve("synthetic-authority.json");
            controller.saveAs(path);
            var reopened = new ApplicationController();
            reopened.open(path);
            reopened.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
            assertEquals(current.id(), reopened.getAcceptedProjectionSnapshot().id());
            int occurrence = iraRows.getLast().occurrence();
            assertEquals(expected, new AccountProjectionLedger(reopened.getAcceptedProjectionSnapshot())
                    .rows(2).get(occurrence).effectiveOwner());
            assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                    .get(15, TimeUnit.SECONDS)));
            assertEquals(snapshot.id(), reopened.getAcceptedProjectionSnapshot().id());
            assertEquals(expected, new AccountProjectionLedger(reopened.getAcceptedProjectionSnapshot())
                    .rows(2).get(occurrence).effectiveOwner());
            reopened.save();
            assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                    .get(15, TimeUnit.SECONDS)));
            assertEquals(current.id(), reopened.getAcceptedProjectionSnapshot().id());
        }
    }

    @org.junit.jupiter.api.Test
    void planningOnlyHistoryCannotSupplySuccessorAuthority() {
        var plan = SpousalIraRmdExecutionTest.fixture(DeathScenario.SPOUSE_DIES, 2033, "100000", "100000", false);
        var projection = new com.daviddunn.retirementplanner.domain.projection.ProjectionEngine().project(plan);
        var annual = com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot.capture(projection);
        var inputs = CompleteProjectionSnapshot.freeze(plan);
        var source = java.util.UUID.randomUUID();
        var provenance = com.daviddunn.retirementplanner.app.projection.SpousalInheritancePlanningEvidence.completed(
                plan.getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance(), inputs, annual,
                com.daviddunn.retirementplanner.app.projection.ConditionalBenefitExecutionSemantics.completed(
                        plan, inputs, annual,
                        com.daviddunn.retirementplanner.app.projection.PensionSelectionSemantics.PROVENANCE));
        var nonInvestable = new com.daviddunn.retirementplanner.domain.noninvestable.NonInvestableAssetProjectionService()
                .project(plan.getNonInvestableAssets(), projection.getStartYear(), projection.getEndYear());
        var snapshot = new CompleteProjectionSnapshot(CompleteProjectionSnapshot.VERSION, java.util.UUID.randomUUID(),
                source, source, java.time.Instant.EPOCH, inputs, CompleteProjectionSnapshot.digest(inputs), provenance,
                annual, nonInvestable.stream().map(CompleteProjectionSnapshot.NonInvestableYear::capture).toList(),
                CompleteProjectionSnapshot.Summary.capture(
                        new ProjectionSummaryService(new ProjectionStatisticsService(), new IncomeSummaryService())
                                .summarize(plan, projection)),
                com.daviddunn.retirementplanner.domain.breakeven.BreakEvenPlanSummary.from(plan));
        var row = new AccountProjectionLedger(snapshot).rows(1).stream()
                .filter(position -> position.name().equals("Original spouse IRA")).findFirst().orElseThrow();
        assertEquals(AccountOwnership.SPOUSE, row.originalOwner());
        assertEquals("Unavailable", row.effectiveOwner());
        assertEquals("Unavailable", row.status());
        assertNotNull(row.closing());
    }
}
