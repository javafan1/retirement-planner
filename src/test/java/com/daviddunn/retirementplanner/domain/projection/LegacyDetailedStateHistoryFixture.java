package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.ConditionalBenefitExecutionSemantics;
import com.daviddunn.retirementplanner.app.projection.PensionSelectionSemantics;
import com.daviddunn.retirementplanner.app.projection.ProjectionRoleManifest;
import com.daviddunn.retirementplanner.app.projection.SpousalInheritancePlanningEvidence;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.baseline.ProjectionBaseline;
import com.daviddunn.retirementplanner.domain.breakeven.BreakEvenPlanSummary;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.roth.RothConversionRequest;
import com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.noninvestable.NonInvestableAssetProjectionService;
import com.daviddunn.retirementplanner.domain.projection.statistics.ProjectionStatisticsService;
import com.daviddunn.retirementplanner.domain.projection.summary.IncomeSummaryService;
import com.daviddunn.retirementplanner.domain.projection.summary.ProjectionSummaryService;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertNotNull;

public final class LegacyDetailedStateHistoryFixture {
    private LegacyDetailedStateHistoryFixture() {
    }

    static CompleteProjectionSnapshot michigan(FinancialCalculationMode mode) throws Exception {
        var name = "/state-est-b0/michigan-" + mode.name().toLowerCase(Locale.ROOT) + ".json";
        try (var input = LegacyDetailedStateHistoryFixture.class.getResourceAsStream(name)) {
            assertNotNull(input, name);
            return new ObjectMapper().registerModule(new JavaTimeModule())
                    .readValue(input, CompleteProjectionSnapshot.class);
        }
    }

    /** The swap test requires a different residence. Use the historical engine explicitly. */
    static CompleteProjectionSnapshot florida(CompleteProjectionSnapshot michigan) {
        var plan = michigan.restoreExecutionPlan();
        plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                .withStateTaxAssumptions(StateTaxAssumptions.simplified(StateTaxJurisdiction.FL)));
        var projection = ProjectionEngine.forLegacyTaxableOwnership(false).project(plan);
        var document = CompleteProjectionSnapshot.freeze(plan);
        var annual = RetainedProjectionSnapshot.capture(projection);
        var assets = new NonInvestableAssetProjectionService()
                .project(plan.getNonInvestableAssets(), projection.getStartYear(), projection.getEndYear());
        var summary = new ProjectionSummaryService(new ProjectionStatisticsService(), new IncomeSummaryService())
                .summarize(plan, projection);
        return new CompleteProjectionSnapshot(michigan.version(), UUID.randomUUID(), michigan.owner(),
                michigan.sourcePlanId(), michigan.acceptedAt(), document, CompleteProjectionSnapshot.digest(document),
                ConditionalBenefitExecutionSemantics.completed(plan, document, annual,
                        PensionSelectionSemantics.PROVENANCE + "Legacy detailed state fixture; retained schema "
                                + annual.schemaVersion()), annual,
                assets.stream().map(CompleteProjectionSnapshot.NonInvestableYear::capture).toList(),
                CompleteProjectionSnapshot.Summary.capture(summary), BreakEvenPlanSummary.from(plan));
    }

    static void open(ApplicationController controller, Path file, CompleteProjectionSnapshot current,
            CompleteProjectionSnapshot baseline) throws Exception {
        var plan = current.restoreExecutionPlan();
        plan.assignPlanId(current.owner());
        var components = new HashMap<UUID, CompleteProjectionSnapshot>();
        components.put(current.id(), current);
        if (baseline != null) {
            components.put(baseline.id(), baseline);
            plan.setBaseline(new ProjectionBaseline(baseline.restoreInputs(), LocalDateTime.of(2026, 1, 1, 0, 0),
                    "Legacy detailed state projection", baseline.id()));
        }
        plan.installProjectionComponents(components);
        plan.setProjectionState(new ProjectionRoleManifest(1, current.owner(), reference(current),
                baseline == null ? null : reference(baseline)));
        new JsonRetirementPlanRepository().save(plan, file);
        controller.finishPlanOpen(controller.preparePlanOpen(file).toCompletableFuture().get(15, TimeUnit.SECONDS));
        controller.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
    }

    /**
     * Produce an original detailed-policy completion explicitly, then bind it by the normal
     * repository and historical Open pathway. This method is never a fresh projection dispatcher.
     */
    public static Projection produceAndOpen(ApplicationController controller, Path scratch) {
        return produceAndOpen(controller, scratch, capture(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
    }

    public static Projection produceAndOpenArkansas(ApplicationController controller, Path scratch) {
        return produceAndOpen(controller, scratch,
                captureArkansas(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
    }

    private static Projection produceAndOpen(ApplicationController controller, Path scratch,
            CompleteProjectionSnapshot snapshot) {
        var plan = controller.getCurrentPlan();
        snapshot.chart();
        var previous = plan.getProjectionState();
        var components = new HashMap<>(plan.getProjectionComponents());
        components.put(snapshot.id(), snapshot);
        plan.installProjectionComponents(components);
        plan.setProjectionState(previous == null
                ? new ProjectionRoleManifest(1, snapshot.owner(), reference(snapshot), null)
                : previous.withRoles(snapshot.owner(), reference(snapshot), previous.baseline()));
        try {
            var file = java.nio.file.Files.createTempDirectory(scratch, "legacy-source-").resolve("fixture.json");
            new JsonRetirementPlanRepository().saveWithIdentity(plan, file, snapshot.owner());
            controller.open(file);
            controller.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
            if (controller.getAcceptedProjectionSnapshot() == null || controller.peekCurrentProjection() == null) {
                throw new IllegalStateException("Canonical historical fixture restoration failed: " + controller.getProjectionSnapshotNotice());
            }
            return controller.peekCurrentProjection();
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("Interrupted restoring the historical fixture.", interrupted);
        } catch (java.io.IOException | java.util.concurrent.ExecutionException | java.util.concurrent.TimeoutException failure) {
            throw new IllegalStateException("Could not persist and open the historical fixture.", failure);
        }
    }

    public static CompleteProjectionSnapshot capture(RetirementPlan runPlan, UUID owner) {
        String inputDocument = CompleteProjectionSnapshot.freeze(runPlan);
        var frozen = CompleteProjectionSnapshot.restoreInputs(inputDocument);
        var executionPlan = new RetirementPlan(frozen.getHousehold(), frozen.getAccountPortfolio(),
        frozen.getPlanningAssumptions(), frozen.getRothConversionRequest(), frozen.getNonInvestableAssets());
        executionPlan.setConditionalBenefits(frozen.getConditionalBenefits());
        if (frozen.getFinancialCalculationMode() != null) executionPlan.setFinancialCalculationMode(frozen.getFinancialCalculationMode());
        UUID ownerIdentity = owner;
        boolean rothSuccession = ProjectionEngine.requestsRothSuccession(executionPlan);
        boolean combinedFamilies = ProjectionEngine.requestsCombinedSpousalFamilies(executionPlan);
        boolean originalRolloverFamily = ProjectionEngine.requestsOriginalRolloverIraFamily(executionPlan);
        boolean appliedSpousal = ProjectionEngine.requestsAppliedSpousalIraRmd(executionPlan);
        boolean deathYearIra = ProjectionEngine.requestsSpousalIraDeathYear(executionPlan);
        boolean postRbd401k = ProjectionEngine.requestsSpousalPostRbd401k(executionPlan);
        boolean postRbdOwner = ProjectionEngine.requestsSpousalPostRbd401kOwner(executionPlan);
        var engine = rothSuccession || combinedFamilies || originalRolloverFamily || appliedSpousal
        ? ProjectionEngine.forAuthorizedSurvivorFunding() : new ProjectionEngine();
        boolean federalTraditionalIra = appliedSpousal && !rothSuccession && !combinedFamilies && !originalRolloverFamily
        && FederalRetirementIntegration.supportsTaxSources(executionPlan)
        && engine.federalRetirementDecision(executionPlan).status()
            == FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED;
        boolean ownerAccessible = (appliedSpousal || originalRolloverFamily || combinedFamilies || rothSuccession)
        && ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(executionPlan);
        if (ownerAccessible) engine = engine.withOwnerAccessibleSuccessors();
        var outcome = federalTraditionalIra ? engine.projectFederalTraditionalIra(executionPlan)
        : rothSuccession ? engine.projectSpousalRothEmployerSuccession(executionPlan)
        : combinedFamilies ? engine.projectCombinedSpousalFamilies(executionPlan)
        : originalRolloverFamily ? engine.projectOriginalRolloverIraFamily(executionPlan)
        : RothConversionRequest.usesVersionedExecution(executionPlan.getRothConversionRequest())
        ? engine.projectNormalWithRothScheduling(executionPlan)
        : postRbdOwner ? engine.projectSpousalPostRbd401kOwner(executionPlan)
        : postRbd401k ? engine.projectSpousalPostRbd401k(executionPlan)
        : deathYearIra ? engine.projectSpousalIraDeathYear(executionPlan)
        : appliedSpousal ? engine.projectSpousalSuccessorOrdinary(executionPlan)
        : engine.projectLiveNormalWithoutSpousalTreatment(runPlan);
        if (!(outcome instanceof ProjectionExecutionResult.Completed done)) {
        throw new IllegalStateException("Historical fixture did not complete.");
        }
        var projection = done.projection();
        var completedSummary = new ProjectionSummaryService(new ProjectionStatisticsService(), new IncomeSummaryService())
            .summarize(executionPlan, projection);
        var nonInvestable = new NonInvestableAssetProjectionService().project(executionPlan.getNonInvestableAssets(), projection.getStartYear(), projection.getEndYear());
        var retained = federalTraditionalIra ? RetainedProjectionSnapshot.captureFederalTraditionalIra(projection)
            : rothSuccession ? RetainedProjectionSnapshot.captureRothSuccession(done)
            : combinedFamilies ? RetainedProjectionSnapshot.captureCombinedSpousalFamilies(projection)
            : originalRolloverFamily ? RetainedProjectionSnapshot.captureOriginalRolloverIraFamily(projection)
            : postRbdOwner ? RetainedProjectionSnapshot.captureSpousalPostRbd401kOwner(projection)
            : postRbd401k ? RetainedProjectionSnapshot.captureSpousalPostRbd401k(projection)
            : deathYearIra ? RetainedProjectionSnapshot.captureSpousalIraDeathYear(projection)
            : appliedSpousal ? RetainedProjectionSnapshot.captureSpousalSuccessorOrdinary(projection)
            : RetainedProjectionSnapshot.capture(projection);
        return new CompleteProjectionSnapshot(CompleteProjectionSnapshot.TAXABLE_SURVIVORSHIP_VERSION, java.util.UUID.randomUUID(), ownerIdentity, ownerIdentity, java.time.Instant.now(),
            inputDocument, CompleteProjectionSnapshot.digest(inputDocument),
            SpousalInheritancePlanningEvidence.completed(
                    frozen.getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance(), inputDocument, retained,
                    ConditionalBenefitExecutionSemantics.completed(executionPlan,inputDocument,retained,
                    PensionSelectionSemantics.PROVENANCE
                    + "Accepted normal projection; retained schema " + retained.schemaVersion() + "; original build version not recorded"
                    + CompleteProjectionSnapshot.rothSchedulingStamp(frozen.getRothConversionRequest(), inputDocument, retained)
                    + CompleteProjectionSnapshot.rothSuccessionStamp(retained)
                    + CompleteProjectionSnapshot.authorizedSurvivorFundingStamp(retained)
                    + (federalTraditionalIra ? CompleteProjectionSnapshot.federalTraditionalIraStamp(executionPlan) : "")))
                    + (ownerAccessible ? CompleteProjectionSnapshot.OWNER_ACCESSIBLE_SUCCESSOR_STAMP : ""),
            retained, nonInvestable.stream().map(CompleteProjectionSnapshot.NonInvestableYear::capture).toList(),
            CompleteProjectionSnapshot.Summary.capture(completedSummary), BreakEvenPlanSummary.from(executionPlan));
    }

    public static CompleteProjectionSnapshot captureArkansas(RetirementPlan plan, UUID owner) {
        var outcome = ProjectionEngine.forArkansasProduction().projectArkansasWithOutcome(plan,
                com.daviddunn.retirementplanner.domain.analysis.AnalysisCancellationToken.none(), ignored -> { });
        var completed = org.junit.jupiter.api.Assertions.assertInstanceOf(ProjectionExecutionResult.Completed.class, outcome);
        return CompleteProjectionSnapshot.captureArkansas(owner, plan, completed.projection(), java.time.Instant.now());
    }

    public static void openArkansas(ApplicationController controller, Path file, RetirementPlan plan) throws Exception {
        open(controller, file, captureArkansas(plan, controller.getAnalysisSessionId()), null);
    }

    private static ProjectionRoleManifest.Reference reference(CompleteProjectionSnapshot snapshot) {
        // The repository binds in-memory components to the digest of the bytes it writes.
        return new ProjectionRoleManifest.Reference(snapshot.id(), "0".repeat(64));
    }
}
