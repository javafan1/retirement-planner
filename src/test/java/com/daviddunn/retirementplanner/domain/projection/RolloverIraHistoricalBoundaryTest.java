package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.financial.RolloverIRA;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency;
import com.daviddunn.retirementplanner.domain.roth.RothConversionRequest;
import com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy;
import com.daviddunn.retirementplanner.domain.roth.RothRmdSchedulingPolicy;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class RolloverIraHistoricalBoundaryTest {
    @ParameterizedTest
    @CsvSource({
            "true, true, false", "true, false, false", "false, true, false", "false, false, false",
            "true, true, true", "true, false, true", "false, true, true", "false, false, true"
    })
    void existingAppliedHistoryIgnoresZeroOpeningRolloverWithPositivePriorValue(
            boolean primaryDies, boolean beneficiary, boolean versioned) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary,
                2040, "808000", "246000", 1960, 1965);
        var owner = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var rollover = new RolloverIRA("Synthetic rollover occurrence", owner, BigDecimal.ZERO);
        rollover.setOpeningRmdAccountData(new OpeningRmdAccountData(2040,
                new BigDecimal("202000"), BigDecimal.ZERO, true));
        plan.getAccountPortfolio().addAccount(rollover);
        if (versioned) {
            plan.setRothConversionRequest(new RothConversionRequest(true, 2042, new BigDecimal("20000"), null,
                    RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null,
                    new RothConversionRequest.Scheduling(1, 2042, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR)));
        }

        var controller = com.daviddunn.retirementplanner.ui.DetailedProjectionTestFixture.controller();
        controller.newPlan(plan);
        assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                controller::getCurrentProjection);
        var engine = new ProjectionEngine();
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                versioned ? engine.replayVersionedRothScheduling(plan) : engine.projectSpousalIraDeathYear(plan)).projection();
        var annual = com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot
                .captureSpousalIraDeathYear(result);
        var inputs = com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.freeze(plan);
        var provenance = com.daviddunn.retirementplanner.app.projection.SpousalInheritancePlanningEvidence.completed(
                plan.getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance(), inputs, annual,
                com.daviddunn.retirementplanner.app.projection.ConditionalBenefitExecutionSemantics.completed(plan, inputs, annual,
                        com.daviddunn.retirementplanner.app.projection.PensionSelectionSemantics.PROVENANCE
                                + "Accepted normal projection; retained schema " + annual.schemaVersion()
                                + com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.rothSchedulingStamp(
                                        plan.getRothConversionRequest(), inputs, annual)));
        var nonInvestable = new com.daviddunn.retirementplanner.domain.noninvestable.NonInvestableAssetProjectionService()
                .project(plan.getNonInvestableAssets(), result.getStartYear(), result.getEndYear());
        var summary = new com.daviddunn.retirementplanner.domain.projection.summary.ProjectionSummaryService(
                new com.daviddunn.retirementplanner.domain.projection.statistics.ProjectionStatisticsService(),
                new com.daviddunn.retirementplanner.domain.projection.summary.IncomeSummaryService()).summarize(plan, result);
        var id = java.util.UUID.randomUUID();
        var snapshot = new com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot(
                1, id, controller.getAnalysisSessionId(), controller.getAnalysisSessionId(), java.time.Instant.now(), inputs,
                com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.digest(inputs), provenance, annual,
                nonInvestable.stream().map(com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.NonInvestableYear::capture).toList(),
                com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.Summary.capture(summary),
                com.daviddunn.retirementplanner.domain.breakeven.BreakEvenPlanSummary.from(plan));
        assertEquals(id, snapshot.id());
        assertTrue(snapshot.spousalIraRmdApplied());
        // The old route counts $808,000 / 20.2 plus $246,000 / 24.6.
        // Including the rollover's persisted prior value would add another $10,000.
        assertEquals(0, new BigDecimal("50000").compareTo(result.getYearAt(0).getRequiredMinimumDistribution()));
        assertEquals(0, new BigDecimal("50000").compareTo(snapshot.restoreProjection().getYearAt(0)
                .getRequiredMinimumDistribution()));
    }
}
