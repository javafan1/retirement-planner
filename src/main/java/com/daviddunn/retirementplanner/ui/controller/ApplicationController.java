package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.application.settings.ApplicationSettings;
import com.daviddunn.retirementplanner.domain.baseline.*;
import com.daviddunn.retirementplanner.domain.breakeven.*;
import com.daviddunn.retirementplanner.domain.factory.RetirementPlanFactory;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.income.Pension;
import com.daviddunn.retirementplanner.domain.projection.ArkansasLowIncomeDiagnostic;
import com.daviddunn.retirementplanner.domain.projection.ArkansasProjectionUnavailableException;
import com.daviddunn.retirementplanner.domain.projection.IndependentTaxProjection;
import com.daviddunn.retirementplanner.domain.tax.StateIncomeTaxMode;
import com.daviddunn.retirementplanner.domain.tax.state.ArkansasPensionPreflight;
import com.daviddunn.retirementplanner.domain.projection.Projection;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;
import com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult;
import com.daviddunn.retirementplanner.domain.projection.FundingFailure;
import com.daviddunn.retirementplanner.domain.projection.ProjectionReadiness;
import com.daviddunn.retirementplanner.domain.projection.ProjectionYear;
import com.daviddunn.retirementplanner.domain.projection.statistics.ProjectionStatisticsService;
import com.daviddunn.retirementplanner.domain.projection.summary.IncomeSummaryService;
import com.daviddunn.retirementplanner.domain.projection.summary.ProjectionSummary;
import com.daviddunn.retirementplanner.domain.projection.summary.ProjectionSummaryService;
import com.daviddunn.retirementplanner.persistence.JsonApplicationSettingsRepository;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.persistence.PlanSaveDiagnostics;
import com.daviddunn.retirementplanner.persistence.ProjectionHistoryRecovery;
import com.daviddunn.retirementplanner.persistence.RetirementPlanRepository;
import com.daviddunn.retirementplanner.domain.noninvestable.NonInvestableAssetProjection;
import com.daviddunn.retirementplanner.domain.noninvestable.NonInvestableAssetProjectionService;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletionStage;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import com.daviddunn.retirementplanner.app.projection.*;
import com.daviddunn.retirementplanner.app.projection.FinancialCapabilityResolution.Entry;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;


public class ApplicationController {

    private volatile long sourcePlanRevision;
    private final java.util.List<Runnable> sourcePlanListeners = new java.util.ArrayList<>();
    private final java.util.List<Runnable> analysisBindingListeners = new java.util.ArrayList<>();

    /** File/UUID changes are distinct from financial revisions, including successful first Save and Save As. */
    public Runnable addAnalysisBindingListener(Runnable listener) {
        analysisBindingListeners.add(java.util.Objects.requireNonNull(listener));
        return () -> analysisBindingListeners.remove(listener);
    }
    private void analysisBindingChanged() {
        analysisParameters.bind(currentPlan, currentFile);
        java.util.List.copyOf(analysisBindingListeners).forEach(Runnable::run);
    }

    public long getSourcePlanRevision() {
        return sourcePlanRevision;
    }

    /** UI-thread notification; the returned removal action belongs to the subscriber. */
    public Runnable addSourcePlanRevisionListener(Runnable listener) {
        sourcePlanListeners.add(java.util.Objects.requireNonNull(listener));
        return () -> sourcePlanListeners.remove(listener);
    }

    private void sourcePlanChanged() {
        sourcePlanRevision++;
        cancelControlledProjection();
        java.util.List.copyOf(sourcePlanListeners).forEach(Runnable::run);
    }

    private volatile RetirementPlan currentPlan;
    public record CommonModeComparison(RetirementPlan owner, ProjectionBaseline originalBaseline,
            Projection originalCurrent, long sourceRevision, Projection baseline, Projection current,
            com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode mode,
            List<NonInvestableAssetProjection> baselineNonInvestable, List<NonInvestableAssetProjection> currentNonInvestable,
            BreakEvenPlanSummary baselineAssumptions, BreakEvenPlanSummary currentAssumptions,
            String currentInputDigest, String baselineInputDigest) {
        public CommonModeComparison {
            baselineNonInvestable = List.copyOf(baselineNonInvestable);
            currentNonInvestable = List.copyOf(currentNonInvestable);
            if (com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.completedMode(baseline) != mode
                    || com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.completedMode(current) != mode)
                throw new IllegalArgumentException("Both comparison results must use the selected financial policy.");
        }
    }
    private CommonModeComparison commonModeComparison;

    /** Explicit new calculation only. Saved Current/Baseline records are never overwritten. */
    public java.util.concurrent.CompletionStage<CommonModeComparison> calculateCommonModeComparison() {
        var owner = currentPlan;
        if (blocksFreshBasicAnalysis()) {
            throw new UnsupportedOperationException("Fresh analysis with Basic estimated state tax is not available.");
        }
        if (!stateLocalIncomeTaxesEnabled() || getAcceptedProjectionSnapshot() != null
                && getAcceptedProjectionSnapshot().federalOnly()) {
            throw new UnsupportedOperationException("Fresh federal-only comparison is not available in this release.");
        }
        if (owner == null || owner.getBaseline() == null || currentProjection == null || !currentProjectionDeterministicallyApplicable())
            throw new IllegalStateException("Run a current projection before calculating a common-mode comparison.");
        if (hasAppliedSpousalIraComparisonSide()) {
            throw new UnsupportedOperationException("Strategy comparison cannot apply the Florida spousal IRA RMD policy.");
        }
        var baseline = owner.getBaseline();
        var originalCurrent = currentProjection;
        long revision = sourcePlanRevision;
        var currentDigest = CompleteProjectionSnapshot.digest(CompleteProjectionSnapshot.freeze(owner));
        var baselineDigest = CompleteProjectionSnapshot.digest(CompleteProjectionSnapshot.freeze(baseline.getSnapshot()));
        var copier = new com.daviddunn.retirementplanner.app.socialsecurity.RetirementPlanScenarioCopyService();
        var a = copier.copy(owner);
        var snapshot = baseline.getSnapshot();
        var b = new RetirementPlan(snapshot.getHousehold(),snapshot.getAccountPortfolio(),snapshot.getPlanningAssumptions(),
                snapshot.getRothConversionRequest(),snapshot.getNonInvestableAssets());
        b.setConditionalBenefits(snapshot.getConditionalBenefits());
        b = copier.copy(b);
        var mode = com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.resolved(owner);
        a.setFinancialCalculationMode(mode); b.setFinancialCalculationMode(mode);
        var frozenBaseline = b;
        return analysisResults.background(() -> {
            var pb = projectComparisonSide(frozenBaseline);
            var pa = projectComparisonSide(a);
            return new CommonModeComparison(owner,baseline,originalCurrent,revision,pb,pa,mode,
                    nonInvestableAssetProjectionService.project(frozenBaseline.getNonInvestableAssets(),pb.getStartYear(),pb.getEndYear()),
                    nonInvestableAssetProjectionService.project(a.getNonInvestableAssets(),pa.getStartYear(),pa.getEndYear()),
                    BreakEvenPlanSummary.from(frozenBaseline),BreakEvenPlanSummary.from(a),currentDigest,baselineDigest);
        });
    }

    private Projection projectComparisonSide(RetirementPlan frozenPlan) {
        if (!ProjectionEngine.selectsArkansas(frozenPlan)) return projectionEngine.project(frozenPlan);
        var engine = ProjectionEngine.forArkansasProduction();
        return engine.runArkansasAnalysis(com.daviddunn.retirementplanner.domain.analysis.AnalysisCancellationToken.none(),
                () -> engine.project(frozenPlan));
    }

    public boolean acceptCommonModeComparison(CommonModeComparison completed) {
        if (!stateLocalIncomeTaxesEnabled() || completed.owner() != currentPlan || completed.originalBaseline() != currentPlan.getBaseline()
                || completed.mode() != com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.resolved(currentPlan)
                || completed.originalCurrent() != currentProjection || completed.sourceRevision() != sourcePlanRevision
                || !completed.currentInputDigest().equals(CompleteProjectionSnapshot.digest(CompleteProjectionSnapshot.freeze(currentPlan)))
                || !completed.baselineInputDigest().equals(CompleteProjectionSnapshot.digest(CompleteProjectionSnapshot.freeze(currentPlan.getBaseline().getSnapshot())))) return false;
        commonModeComparison = completed;
        insightSourceResult = null;
        cachedBreakEvenInsight = null;
        return true;
    }

    public String commonModeComparisonDisclosure() {
        var result = currentCommonModeComparison();
        return result == null ? "" : "New comparison — Financial Calculation Mode: " + result.mode().label()
                + ". Both candidates were recomputed under this policy. Original saved Baseline details and history remain unchanged.";
    }

    private CommonModeComparison currentCommonModeComparison() {
        var result = commonModeComparison;
        return stateLocalIncomeTaxesEnabled() && result != null && result.owner() == currentPlan && result.originalBaseline() == currentPlan.getBaseline()
                && result.originalCurrent() == currentProjection && result.sourceRevision() == sourcePlanRevision ? result : null;
    }
    private ProjectionSummary currentProjectionSummary;
    private Path currentFile;
    private volatile Projection currentProjection;
    private volatile boolean restoredProjectionMode;
    private volatile String projectionSnapshotNotice = "";
    private volatile java.util.concurrent.CompletionStage<Void> projectionRestoration = java.util.concurrent.CompletableFuture.completedFuture(null);
    private com.daviddunn.retirementplanner.ui.charts.ProjectionChartModel currentDetailsChart;

    public java.util.concurrent.CompletionStage<Void> getProjectionRestoration() { return projectionRestoration; }
    public boolean isRestoredProjectionMode() { return restoredProjectionMode; }
    public String getProjectionSnapshotNotice() {
        var accepted = getAcceptedProjectionSnapshot();
        if (accepted == null && restoredProjectionMode && currentPlan != null
                && currentPlan.getProjectionState() != null && currentPlan.getProjectionState().current() != null) {
            return projectionSnapshotNotice;
        }
        var policy = currentPlan == null ? null : currentPlan.getIndependentTaxPolicy();
        boolean estimator = TaxPolicyResolution.independentEstimator(currentPlan);
        if (policy != null) {
            // The Florida spousal schema and legacy mode checks below do not describe federal results.
            if (currentFundingFailure != null) return "Projection not completed: insufficient eligible funds.";
            if (accepted == null) return projectionSnapshotNotice;
            if (!accepted.independentTaxPolicy() || !accepted.matches(currentPlan)) {
                if (estimator) return "Outdated projection. Review the state estimate and recalculate for the current inputs.";
                if (policy.options().stateMode() == StateIncomeTaxMode.FIFTY_STATES)
                    return "Outdated projection. Recalculate for the selected detailed state and NIIT settings.";
                return "Outdated projection. Recalculate to use the current inputs with state income tax OFF and NIIT "
                        + policy.options().niitMode() + ".";
            }
            if (currentProjection == null) return projectionSnapshotNotice;
            return (projectionSnapshotNotice + " " + accepted.independentTaxDisclosure()).strip();
        }
        if (accepted != null && accepted.arkansasHistory() && !accepted.calculationSemanticsCurrent()) {
            return "Historical Arkansas projection restored with its original inputs and policies. " + projectionSnapshotNotice;
        }
        if (accepted != null && accepted.arkansasHistory()) {
            return currentProjectionDeterministicallyApplicable() ? projectionSnapshotNotice
                    : "Previous Arkansas projection retained. Run a new projection for the current inputs.";
        }
        if (accepted != null && !accepted.spousalIraRmdApplied() && currentPlan != null
                && ProjectionEngine.requestsAppliedSpousalIraRmd(currentPlan)) {
            return "Previous projection retained. Run a new projection to request Florida Basic spousal retirement treatment.";
        }
        if (currentPlan != null && com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.requiresResultCapability(currentPlan)) {
            try { com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitAdmission.requireDeterministicSupported(currentPlan); }
            catch (UnsupportedOperationException unsupported) {
                return unsupported.getMessage();
            }
            var original = getAcceptedProjectionSnapshot();
            return original != null && original.matches(currentPlan) && original.calculationSemanticsCurrent() ? projectionSnapshotNotice
                    : "Run a new deterministic projection to include the configured "
                            + (currentPlan.getFinancialCalculationMode() != null ? "financial calculation mode and financial inputs"
                                : com.daviddunn.retirementplanner.domain.financial.ContractualPremiums.configured(currentPlan) ? "conditional benefits or contractual premiums" : "conditional benefits")
                            + ". Prior results retain their original frozen assumptions. " + projectionSnapshotNotice;
        }
        return accepted != null && !accepted.calculationSemanticsCurrent()
                ? "Historical/outdated pension-tax calculation semantics. Original results are preserved; run a new projection for corrected pension selection. " + projectionSnapshotNotice
                : projectionSnapshotNotice;
    }
    public CompleteProjectionSnapshot getAcceptedProjectionSnapshot() {
        var state = currentPlan == null ? null : currentPlan.getProjectionState();
        return state == null || state.current() == null ? null : currentPlan.getProjectionComponents().get(state.current().id());
    }

    public boolean hasAppliedSpousalIraComparisonSide() {
        var current = getAcceptedProjectionSnapshot();
        if (current != null && current.spousalIraRmdApplied()) return true;
        var baseline = currentPlan == null ? null : currentPlan.getBaseline();
        var id = baseline == null ? null : baseline.getProjectionSnapshotId();
        var retained = id == null ? null : currentPlan.getProjectionComponents().get(id);
        return retained != null && retained.spousalIraRmdApplied();
    }
    private final java.util.Map<com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind, java.util.UUID> analyzerAdmissions = new java.util.EnumMap<>(com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind.class);
    private record AssociationNotice(java.util.UUID owner, String text) { }
    private final java.util.Map<com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind, AssociationNotice> associationNotices = new java.util.EnumMap<>(com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind.class);
    public String getAnalyzerAssociationNotice(com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind kind) {
        var notice = associationNotices.get(kind);
        if (notice != null && notice.owner().equals(getAnalysisSessionId()) && notice.text().startsWith("Historical association accepted")
                && currentPlan.getPendingAnalyzerAssociations().values().stream().noneMatch(c -> c.kind() == kind))
            return "Historical association saved with its original projection.";
        return notice != null && notice.owner().equals(getAnalysisSessionId()) ? notice.text() : "";
    }
    public synchronized AnalyzerAdmission prepareAnalyzerAssociation(com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind kind) {
        return prepareAnalyzerAssociation(kind, null);
    }
    public synchronized AnalyzerAdmission prepareAnalyzerAssociation(com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind kind, String requestFingerprint) {
        var snapshot = getAcceptedProjectionSnapshot();
        boolean arkansas = snapshot != null && snapshot.arkansasHistory() && snapshot.calculationSemanticsCurrent()
                && kind != com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind.COUPLE_SOCIAL_SECURITY
                && kind != com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind.INDIVIDUAL_SOCIAL_SECURITY;
        return prepareAnalyzerAssociation(kind, requestFingerprint, arkansas);
    }

    synchronized AnalyzerAdmission prepareControlledArkansasAnalyzerAssociation(
            com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind kind, String requestFingerprint) {
        return prepareAnalyzerAssociation(kind, requestFingerprint, true);
    }

    private AnalyzerAdmission prepareAnalyzerAssociation(com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind kind,
            String requestFingerprint, boolean controlledArkansas) {
        var ticket = java.util.UUID.randomUUID(); analyzerAdmissions.put(kind, ticket);
        var projection = getAcceptedProjectionSnapshot();
        if (projection != null && projection.spousalIraRmdApplied() && !isSocialSecurityOnly(kind)) return null;
        if (projection == null || !stateLocalIncomeTaxesEnabled() || !currentProjectionTaxPolicyMatches()
                || !currentProjectionInputsMatch() || !canAssociateProjection(projection, controlledArkansas)
                || (kind.shape() == com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind.Shape.COUPLE) != currentPlan.getHousehold().hasSpouse()) return null;
        return new AnalyzerAdmission(getAnalysisSessionId(), projection.id(), projection.inputDigest(), kind,
                projectionEpoch.get(), sourcePlanRevision, ticket, requestFingerprint);
    }
    /** Called only at an eligible result acceptance, never passive restoration. Save commits the immutable pin. */
    public synchronized boolean associateAnalyzer(AnalyzerAdmission admission, com.daviddunn.retirementplanner.app.socialsecurity.results.AcceptedAnalysisCompletion completion) {
        var projection = getAcceptedProjectionSnapshot();
        boolean arkansas = completion.arkansasExecution() != null && projection != null && projection.calculationSemanticsCurrent();
        return associateAnalyzer(admission, completion, arkansas);
    }

    synchronized boolean associateControlledArkansasAnalyzer(AnalyzerAdmission admission,
            com.daviddunn.retirementplanner.app.socialsecurity.results.AcceptedAnalysisCompletion completion) {
        return associateAnalyzer(admission, completion, true);
    }

    private boolean canAssociateProjection(CompleteProjectionSnapshot projection, boolean controlledArkansas) {
        if (projection.basicEstimated() || blocksFreshBasicAnalysis()) return false;
        return controlledArkansas
                ? projection.arkansasHistory() && !projection.annual().arkansas().hasLifePrincipalPolicy()
                        && !projection.annual().arkansas().hasRegularTaxOnlyPolicy()
                        && (projection.calculationSemanticsCurrent()
                        || projection.id().equals(controlledArkansasProjectionId))
                : !projection.arkansasHistory() && projection.calculationSemanticsCurrent();
    }

    private static boolean isSocialSecurityOnly(com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind kind) {
        return kind == com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind.COUPLE_SOCIAL_SECURITY
                || kind == com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind.INDIVIDUAL_SOCIAL_SECURITY;
    }

    /** Captured on the owner thread before admitting Arkansas financial analysis. */
    public CompleteProjectionSnapshot requireArkansasProjectionForAnalysis() {
        if (currentPlan != null) {
            com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitAdmission.requireAnalyzerSupported(currentPlan);
        }
        var accepted = getAcceptedProjectionSnapshot();
        if (accepted == null || !accepted.arkansasHistory() || !accepted.calculationSemanticsCurrent()
                || !currentProjectionInputsMatch()) {
            throw new IllegalArgumentException("Run and accept an Arkansas projection for the current plan inputs before starting this analysis.");
        }
        return accepted;
    }

    /** Lightweight owner-thread guard for progress and publication from the controlled worker. */
    public synchronized boolean analyzerRequestIsCurrent(AnalyzerAdmission admission) {
        var current = getAcceptedProjectionSnapshot();
        return admission != null && current != null && admission.planId().equals(getAnalysisSessionId())
                && admission.sourceRevision() == sourcePlanRevision && admission.projectionGeneration() == projectionEpoch.get()
                && admission.ticket().equals(analyzerAdmissions.get(admission.kind()))
                && admission.projectionId().equals(current.id()) && admission.projectionInputDigest().equals(current.inputDigest());
    }

    public synchronized boolean pairedAnalyzerRequestIsCurrent(AnalyzerAdmission admission, CompleteProjectionSnapshot baseline) {
        if (!analyzerRequestIsCurrent(admission)) return false;
        var state = currentPlan.getProjectionState();
        return state.baseline() != null && state.baseline().id().equals(baseline.id())
                && currentPlan.getProjectionComponents().get(baseline.id()) == baseline;
    }

    private boolean associateAnalyzer(AnalyzerAdmission admission,
            com.daviddunn.retirementplanner.app.socialsecurity.results.AcceptedAnalysisCompletion completion, boolean controlledArkansas) {
        completion.validateCapabilities();
        if (currentPlan != null && com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.requiresResultCapability(currentPlan)
                && completion.kind() != com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind.COUPLE_SOCIAL_SECURITY
                && completion.kind() != com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind.INDIVIDUAL_SOCIAL_SECURITY
                && completion.benefitExecution() == null
                && !(completion.payload() instanceof com.daviddunn.retirementplanner.app.montecarlo.MonteCarloSnapshot mc
                        && mc.benefitExecution() != null)) return false;
        if (admission == null) {
            if (completion.planId().equals(getAnalysisSessionId())) associationNotices.put(completion.kind(), new AssociationNotice(completion.planId(),
                    "Last-success result has no unchanged accepted projection admission. Existing historical pins are retained independently."));
            return false;
        }
        var original = getAcceptedProjectionSnapshot();
        if (original == null || original.arkansasHistory() && original.annual().arkansas().hasRegularTaxOnlyPolicy()) return false;
        if (original.spousalIraRmdApplied() && !isSocialSecurityOnly(completion.kind())) return false;
        if (admission.kind() != completion.kind() || !admission.planId().equals(completion.planId())
                || !completion.inputFingerprint().equals(admission.requestFingerprint())
                || !admission.ticket().equals(completion.runId())
                || !admission.planId().equals(getAnalysisSessionId()) || admission.projectionGeneration() != projectionEpoch.get()
                || admission.sourceRevision() != sourcePlanRevision || !admission.ticket().equals(analyzerAdmissions.get(admission.kind()))
                || !currentProjectionInputsMatch() || !admission.projectionId().equals(getAcceptedProjectionSnapshot().id())
                || !(canAssociateProjection(getAcceptedProjectionSnapshot(), controlledArkansas)
                    || controlledArkansas && completion.arkansasExecution() != null
                        && completion.arkansasExecution().version() == 2
                        && completion.arkansasExecution().executionEvidence().paired() != null
                        && getAcceptedProjectionSnapshot().calculationSemanticsCurrent())
                || !admission.projectionInputDigest().equals(getAcceptedProjectionSnapshot().inputDigest())) return false;
        UUID alternative = null;
        if (controlledArkansas) {
            if (completion.arkansasExecution() == null
                    || !completion.arkansasExecution().policiesMatch(
                            com.daviddunn.retirementplanner.domain.projection.ArkansasValidationTax.reviewedVersions())) return false;
            var provenance = completion.arkansasExecution();
            try {
                if (original.calculationSemanticsCurrent()) {
                    // Workers verified annual digests and the exact payload. Only the original
                    // immutable objects can redeem that proof on the owner thread.
                    provenance.validateAssociation(original.id(), original.inputDigest());
                    if (completion.observedArkansas() == null
                            || !completion.observedArkansas().dependenciesStillInstalled(currentPlan.getProjectionComponents())) return false;
                } else {
                    var presentation = completion.presentationSnapshot(new com.daviddunn.retirementplanner.persistence.AnalysisSnapshotCodec());
                    new com.daviddunn.retirementplanner.persistence.ProjectionSnapshotComponents().validateArkansasAnalyzer(
                            presentation, original, currentPlan.getProjectionComponents());
                }
                alternative = provenance.dependencies().stream().map(d -> d.projectionId())
                        .filter(id -> !id.equals(original.id())).findFirst().orElse(null);
                if (provenance.dependencies().size() == 2) {
                    var baseline = currentPlan.getProjectionState().baseline();
                    if (baseline == null || !baseline.id().equals(provenance.dependencies().get(1).projectionId())) return false;
                }
            } catch (IOException | IllegalArgumentException invalid) {
                return false;
            }
        } else if (completion.arkansasExecution() != null) {
            return false;
        }
        var state = currentPlan.getProjectionState();
        var refs = new java.util.ArrayList<>(state.associations());
        refs.removeIf(a -> a.projectionId().equals(admission.projectionId()) && a.kind() == admission.kind());
        if (refs.size() >= 30) {
            associationNotices.put(completion.kind(), new AssociationNotice(completion.planId(),
                    "Historical association capacity reached (30). Existing pins retained; this last-success result is not historically pinned."));
            return false;
        }
        refs.add(new AnalyzerAssociation(alternative == null ? 1 : 2, admission.planId(), admission.projectionId(), admission.projectionInputDigest(),
                completion.kind(), completion.runId(), completion.inputFingerprint(), completion.contextFingerprint(),
                "0".repeat(64), "0".repeat(64), completion.completedAt(), alternative));
        var pending = new java.util.LinkedHashMap<>(currentPlan.getPendingAnalyzerAssociations());
        pending.put(completion.runId(), completion);
        pending.keySet().removeIf(id -> refs.stream().noneMatch(a -> a.runId().equals(id)));
        currentPlan.installPendingAnalyzerAssociations(pending);
        var projectionPins = new java.util.LinkedHashMap<>(currentPlan.getPendingPinnedProjections());
        projectionPins.put(admission.projectionId(), original);
        if (alternative != null) projectionPins.put(alternative, currentPlan.getProjectionComponents().get(alternative));
        currentPlan.installPendingPinnedProjections(projectionPins);
        currentPlan.setProjectionState(new ProjectionRoleManifest(2, state.owner(), state.current(), state.baseline(), refs, state.pinnedProjections()));
        analyzerAdmissions.remove(admission.kind());
        associationNotices.put(completion.kind(), new AssociationNotice(completion.planId(), "Historical association accepted in memory. Ordinary plan Save commits the immutable pin."));
        return true;
    }
    public java.util.List<AnalyzerAssociation> getAnalyzerAssociations(java.util.UUID projectionId) {
        var state = currentPlan.getProjectionState();
        return state == null ? java.util.List.of() : state.associations().stream().filter(a -> a.projectionId().equals(projectionId)).toList();
    }
    public java.util.concurrent.CompletionStage<com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisSnapshot> loadAssociatedAnalyzer(AnalyzerAssociation reference) {
        var owner = currentPlan; var state = owner.getProjectionState(); var file = owner.getProjectionComponentSource();
        if (state == null || !state.associations().contains(reference)) return java.util.concurrent.CompletableFuture.failedFuture(new IllegalArgumentException("Association is not attached to this plan."));
        var pending = owner.getPendingAnalyzerAssociations().get(reference.runId());
        var memory = owner.getAssociatedAnalyzerResults().get(reference.runId());
        var projection = owner.getProjectionComponents().containsKey(reference.projectionId()) ? owner.getProjectionComponents().get(reference.projectionId())
                : owner.getPendingPinnedProjections().get(reference.projectionId());
        var projectionReference = state.current() != null && state.current().id().equals(reference.projectionId()) ? state.current()
                : state.baseline() != null && state.baseline().id().equals(reference.projectionId()) ? state.baseline()
                : state.pinnedProjections().stream().filter(p -> p.id().equals(reference.projectionId())).findFirst().orElseThrow();
        return analysisResults.background(() -> {
            var store = new com.daviddunn.retirementplanner.persistence.ProjectionSnapshotComponents();
            var original = projection != null ? projection : store.read(file, reference.owner(), projectionReference);
            if (!original.id().equals(reference.projectionId()) || !original.owner().equals(reference.owner())
                    || !original.inputDigest().equals(reference.projectionInputDigest())) throw new IllegalArgumentException("Analyzer projection provenance mismatch.");
            if ((reference.kind().shape() == com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind.Shape.COUPLE)
                    != original.restoreInputs().getHousehold().hasSpouse()) throw new IllegalArgumentException("Analyzer projection household mismatch.");
            var analysis = store.resolveAnalyzer(reference, pending, memory, file);
            verifyArkansasAnalyzer(store, file, state, original, analysis, owner.getProjectionComponents());
            return analysis;
        });
    }

    private static void verifyArkansasAnalyzer(com.daviddunn.retirementplanner.persistence.ProjectionSnapshotComponents store,
            java.nio.file.Path file, ProjectionRoleManifest state, CompleteProjectionSnapshot original,
            com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisSnapshot analysis,
            java.util.Map<java.util.UUID, CompleteProjectionSnapshot> available) throws java.io.IOException {
        if (!original.arkansasHistory() && analysis.arkansasExecution() == null) return;
        var verified = new java.util.HashMap<>(available);
        verified.put(original.id(), original);
        if (analysis.arkansasExecution() != null) {
            var refs = new java.util.ArrayList<>(state.pinnedProjections());
            if (state.current() != null) refs.add(state.current());
            if (state.baseline() != null) refs.add(state.baseline());
            for (var dependency : analysis.arkansasExecution().dependencies()) {
                if (verified.containsKey(dependency.projectionId())) continue;
                var ref = refs.stream().filter(r -> r.id().equals(dependency.projectionId())).findFirst()
                        .orElseThrow(() -> new java.io.IOException("Arkansas analyzer projection dependency is unavailable."));
                verified.put(ref.id(), store.read(file, state.owner(), ref));
            }
        }
        store.validateArkansasAnalyzer(analysis, original, verified);
    }

    /** Freeze the component lookup on the owner thread. Restoring a v2 last-success result verifies it on the I/O worker. */
    public java.util.function.Consumer<com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisSnapshot>
            captureAnalyzerDependencyVerification() {
        var state = currentPlan.getProjectionState();
        var file = currentPlan.getProjectionComponentSource();
        var components = new java.util.HashMap<>(currentPlan.getProjectionComponents());
        components.putAll(currentPlan.getPendingPinnedProjections());
        return analysis -> {
            var provenance = analysis.arkansasExecution();
            if (provenance == null || provenance.version() != 2) return;
            if (state == null || !state.owner().equals(analysis.planId())) {
                throw new IllegalArgumentException("Original Arkansas analyzer source projections are unavailable.");
            }
            var id = provenance.dependencies().getFirst().projectionId();
            var store = new com.daviddunn.retirementplanner.persistence.ProjectionSnapshotComponents();
            var original = components.get(id);
            try {
                if (original == null) {
                    var refs = new java.util.ArrayList<>(state.pinnedProjections());
                    if (state.current() != null) refs.add(state.current());
                    if (state.baseline() != null) refs.add(state.baseline());
                    var reference = refs.stream().filter(value -> value.id().equals(id)).findFirst()
                            .orElseThrow(() -> new IOException("Original accepted projection is unavailable."));
                    original = store.read(file, state.owner(), reference);
                }
                verifyArkansasAnalyzer(store, file, state, original, analysis, components);
            } catch (IOException invalid) {
                throw new IllegalArgumentException("Original Arkansas analyzer dependencies could not be verified.", invalid);
            }
        };
    }
    public boolean stateLocalIncomeTaxesEnabled() {
        return settingsService.snapshot().isStateLocalIncomeTaxesEnabled();
    }

    /** One dispatch decision for both worker selection and its controller admission checks. */
    protected Entry freshProjectionEntry(boolean stateTaxesEnabled) {
        return FinancialCapabilityResolution.freshEntry(currentPlan, stateTaxesEnabled);
    }

    public boolean usesControlledArkansasProjection() {
        return freshProjectionEntry(stateLocalIncomeTaxesEnabled()) == Entry.ARKANSAS;
    }

    public boolean currentProjectionTaxPolicyMatches() {
        var snapshot = getAcceptedProjectionSnapshot();
        return snapshot != null && (snapshot.independentTaxPolicy() ? snapshot.matches(currentPlan)
                : currentPlan.getIndependentTaxPolicy() == null && snapshot.federalOnly() != stateLocalIncomeTaxesEnabled());
    }

    public boolean currentProjectionInputsMatch() {
        var snapshot = getAcceptedProjectionSnapshot();
        return snapshot != null && currentProjection != null && snapshot.matches(currentPlan);
    }

    public boolean hasCurrentArkansasAnalysisDependencies(com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisSnapshot saved) {
        var execution = saved.arkansasExecution();
        var current = getAcceptedProjectionSnapshot();
        if (execution == null || current == null || !current.calculationSemanticsCurrent()
                || analysisAssociation(saved) != com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultFreshness.Association.CURRENT_PROJECTION) {
            return false;
        }
        if (execution.dependencies().size() == 1) return true;
        var baseline = currentPlan.getProjectionState().baseline();
        var dependency = execution.dependencies().get(1);
        var installed = baseline == null ? null : currentPlan.getProjectionComponents().get(baseline.id());
        return installed != null && dependency.projectionId().equals(installed.id())
                && dependency.inputDigest().equals(installed.inputDigest()) && installed.calculationSemanticsCurrent();
    }

    /** Read-only presentation of recorded provenance, independent of execution revisions and durability. */
    public com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultFreshness.Association analysisAssociation(
            com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisSnapshot saved) {
        var projection = getAcceptedProjectionSnapshot();
        var manifest = currentPlan.getProjectionState();
        if (saved != null && saved.arkansasExecution() != null && saved.arkansasExecution().version() == 2 && manifest != null) {
            var pending = currentPlan.getPendingAnalyzerAssociations().get(saved.runId());
            if (pending != null && pending.planId().equals(getAnalysisSessionId()) && pending.planId().equals(saved.planId())
                    && pending.kind() == saved.kind() && pending.payload() == saved.payload()
                    && pending.context() == saved.context() && pending.arkansasExecution() == saved.arkansasExecution()
                    && pending.inputFingerprint().equals(saved.inputFingerprint())) {
                var dependency = pending.arkansasExecution().dependencies().getFirst();
                if (projection == null || !projection.id().equals(dependency.projectionId()))
                    return com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultFreshness.Association.HISTORICAL_PROJECTION;
                return currentProjectionInputsMatch()
                        ? com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultFreshness.Association.CURRENT_PROJECTION
                        : com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultFreshness.Association.INPUTS_EDITED;
            }
        }
        return com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultFreshness.association(saved,
                getAnalysisSessionId(), projection == null ? null : projection.id(),
                projection == null ? null : projection.inputDigest(), currentProjectionInputsMatch(),
                manifest == null ? java.util.List.of() : manifest.associations());
    }

    private long swapSequence;
    private boolean swapPreparing;
    private boolean breakEvenExplicitOnly;
    private boolean projectionSwapNeedsSave;

    private void projectionRolesSaved() {
        if (projectionSwapNeedsSave) {
            projectionSwapNeedsSave = false;
            projectionSnapshotNotice = "Current and baseline projection roles saved with their original results. Break-Even requires an explicit request.";
        }
    }

    /** Cache-only readiness; component validation is performed on the bounded worker. */
    public synchronized String projectionSwapUnavailableReason() {
        var state = currentPlan == null ? null : currentPlan.getProjectionState();
        if (swapPreparing) return "A projection swap is already being prepared.";
        if (!projectionRestoration.toCompletableFuture().isDone()) return "Wait for original projection restoration.";
        if (state == null || state.current() == null || state.baseline() == null || currentPlan.getBaseline() == null)
            return "Complete saved current and baseline projection snapshots are required. Legacy input-only baselines cannot be swapped.";
        if (!state.owner().equals(getAnalysisSessionId()) || !state.baseline().id().equals(currentPlan.getBaseline().getProjectionSnapshotId()))
            return "Projection ownership or baseline references are inconsistent.";
        if (!currentProjectionInputsMatch()) return "Run and accept a successful projection matching the configured inputs before swapping. Saving alone does not make a stale projection current.";
        if (!currentPlan.getProjectionComponents().containsKey(state.baseline().id())) return "Original baseline results are unavailable.";
        if (analysisParameters.needsDrain() || !snapshotCopy.toCompletableFuture().isDone())
            return "Complete or retry pending parameter saves and historical copying before swapping.";
        if (com.daviddunn.retirementplanner.ui.MainApplication.analysisJobs().isBusy()) return "Wait for the active Social Security analysis to finish or cancel.";
        return "";
    }

    /** An opaque prepared transaction; callers cannot access or mutate its detached target graphs. */
    public static final class PreparedProjectionSwap {
        private final RetirementPlan owner;
        private final ProjectionRoleManifest manifest;
        private final ProjectionBaseline baseline;
        private final java.nio.file.Path file;
        private final long epoch, revision, sequence;
        private final boolean dirty;
        private final RetirementPlan target;
        private final RestoredProjection nextCurrent, nextBaseline;
        private PreparedProjectionSwap(RetirementPlan owner, ProjectionRoleManifest manifest, ProjectionBaseline baseline,
                java.nio.file.Path file, long epoch, long revision, long sequence, boolean dirty,
                RetirementPlan target, RestoredProjection nextCurrent, RestoredProjection nextBaseline) {
            this.owner = owner; this.manifest = manifest; this.baseline = baseline; this.file = file;
            this.epoch = epoch; this.revision = revision; this.sequence = sequence; this.dirty = dirty;
            this.target = target; this.nextCurrent = nextCurrent; this.nextBaseline = nextBaseline;
        }
    }

    /** No engine work, no writes, and no publication on this worker. */
    public synchronized java.util.concurrent.CompletionStage<PreparedProjectionSwap> prepareProjectionSwap() {
        if (planFileBusy) return java.util.concurrent.CompletableFuture.failedFuture(new IllegalStateException("A plan file operation is in progress."));
        String reason = projectionSwapUnavailableReason();
        if (!reason.isEmpty()) return java.util.concurrent.CompletableFuture.failedFuture(new IllegalStateException(reason));
        if (modified) return java.util.concurrent.CompletableFuture.failedFuture(new IllegalStateException("Save the plan before swapping projections."));
        var owner = currentPlan; var manifest = owner.getProjectionState(); var baseline = owner.getBaseline();
        var basicEstimator = owner.getBasicStateTaxEstimatorAssumptions();
        var file = currentFile; long epoch = projectionEpoch.get(), revision = sourcePlanRevision, sequence = ++swapSequence;
        var components = owner.getProjectionComponents();
        cancelControlledProjection();
        swapPreparing = true;
        return analysisResults.background(() -> {
            var store = new com.daviddunn.retirementplanner.persistence.ProjectionSnapshotComponents();
            var verified = new java.util.LinkedHashMap<java.util.UUID, CompleteProjectionSnapshot>();
            for (var reference : new ProjectionRoleManifest.Reference[]{manifest.current(), manifest.baseline()}) {
                var memory = components.get(reference.id());
                var snapshot = memory;
                if (!reference.digest().equals("0".repeat(64))) {
                    if (memory != null && memory.spousalIraRmdApplied()) {
                        store.verifyAppliedProjectionForSwap(owner.getProjectionComponentSource(), manifest.owner(), reference, memory);
                    } else {
                        snapshot = store.read(owner.getProjectionComponentSource(), manifest.owner(), reference);
                    }
                }
                if (snapshot == null || !snapshot.owner().equals(manifest.owner()) || !snapshot.id().equals(reference.id())
                        || memory != null && !memory.equals(snapshot)) throw new IllegalStateException("Projection component validation failed.");
                if (memory != null) snapshot = memory; // Verified identical immutable data; do not retain another large DTO graph.
                if (reference.digest().equals("0".repeat(64))) store.validatePendingProjection(snapshot);
                if (!CompleteProjectionSnapshot.freeze(snapshot.restoreInputs()).equals(snapshot.planDocument()))
                    throw new IllegalStateException("Original projection inputs cannot be restored exactly.");
                verified.put(snapshot.id(), snapshot);
            }
            var originalCurrent = verified.get(manifest.current().id());
            var originalBaseline = verified.get(manifest.baseline().id());
            if (!originalBaseline.planDocument().equals(CompleteProjectionSnapshot.freeze(baseline.getSnapshot())))
                throw new IllegalStateException("Original baseline inputs and results do not match.");
            // Validate original role-associated artifacts sequentially, without retaining decoded graphs.
            for (var association : manifest.associations()) {
                var original = verified.get(association.projectionId());
                if (original == null) continue; // Earlier pinned projections do not change roles.
                if (!association.projectionInputDigest().equals(original.inputDigest())
                        || (association.kind().shape() == com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisKind.Shape.COUPLE)
                            != original.restoreInputs().getHousehold().hasSpouse())
                    throw new IllegalStateException("Historical analyzer projection binding is inconsistent.");
                var pending = owner.getPendingAnalyzerAssociations().get(association.runId());
                var memory = owner.getAssociatedAnalyzerResults().get(association.runId());
                if (original.arkansasHistory() || association.alternativeProjectionId() != null) {
                    var analysis = store.resolveAnalyzer(association, pending, memory, owner.getProjectionComponentSource());
                    verifyArkansasAnalyzer(store, owner.getProjectionComponentSource(), manifest, original, analysis, verified);
                } else {
                    store.verifyAnalyzer(owner.getProjectionComponentSource(), association, pending, memory);
                }
            }
            var inputs = originalBaseline.restoreInputs();
            var target = new RetirementPlan(inputs.getHousehold(), inputs.getAccountPortfolio(), inputs.getPlanningAssumptions(),
                    inputs.getRothConversionRequest(), inputs.getNonInvestableAssets(), owner.getPlanId(), inputs.getConditionalBenefits());
            target.setBasicStateTaxEstimatorAssumptions(originalBaseline.basicEstimated()
                    ? originalBaseline.basicInputs().assumptions() : originalBaseline.independentEstimator()
                            ? originalBaseline.restoreExecutionPlan().getBasicStateTaxEstimatorAssumptions() : basicEstimator);
            if (inputs.getFinancialCalculationMode() != null) target.setFinancialCalculationMode(inputs.getFinancialCalculationMode());
            if (inputs.getIndependentTaxPolicy() != null) target.setIndependentTaxPolicy(inputs.getIndependentTaxPolicy());
            target.setBaseline(new ProjectionBaseline(originalCurrent.restoreInputs(),
                    java.time.LocalDateTime.ofInstant(originalCurrent.acceptedAt(), java.time.ZoneId.systemDefault()),
                    "Original accepted projection " + originalCurrent.id(), originalCurrent.id()));
            // Exchange references directly: neither archive new pins nor alter immutable provenance.
            target.setProjectionState(new ProjectionRoleManifest(manifest.version(), manifest.owner(), manifest.baseline(), manifest.current(),
                    manifest.associations(), manifest.pinnedProjections()));
            target.installProjectionComponents(verified);
            target.setProjectionComponentSource(owner.getProjectionComponentSource());
            if (!originalBaseline.matches(target)) throw new IllegalStateException("Restored financial inputs differ from the accepted document.");
            return new PreparedProjectionSwap(owner, manifest, baseline, file, epoch, revision, sequence, false, target,
                    RestoredProjection.prepare(originalBaseline), RestoredProjection.prepare(originalCurrent));
        }).whenComplete((prepared, failure) -> {
            if (failure != null) synchronized (ApplicationController.this) { if (swapSequence == sequence) swapPreparing = false; }
        });
    }

    public synchronized void cancelProjectionSwap() { ++swapSequence; swapPreparing = false; }

    // Dedicated bounded file work, independent of analyzer/result queues. Idle threads expire.
    private final java.util.concurrent.ThreadPoolExecutor planFiles = new java.util.concurrent.ThreadPoolExecutor(
            1, 1, 10, java.util.concurrent.TimeUnit.SECONDS, new java.util.concurrent.ArrayBlockingQueue<>(1), task -> {
                var thread = new Thread(task, "retirement-plan-file"); thread.setDaemon(true); return thread;
            }, new java.util.concurrent.ThreadPoolExecutor.AbortPolicy());
    private boolean planFileBusy;
    private long planFileSequence;
    private volatile PlanSaveDiagnostics planSaveDiagnostics;
    public synchronized boolean isPlanFileBusy() { return planFileBusy; }
    public PlanSaveDiagnostics getPlanSaveDiagnostics() { return planSaveDiagnostics; }
    public void markPlanSaveDiagnosticStage(PlanSaveDiagnostics.Stage stage) {
        var diagnostics = planSaveDiagnostics;
        if (diagnostics != null) diagnostics.stage(stage);
    }
    private synchronized void beginPlanFile() {
        if (planFileBusy || swapPreparing) throw new IllegalStateException("Another plan operation is in progress.");
        cancelControlledProjection();
        planFileBusy = true;
        ++planFileSequence;
        planFiles.allowCoreThreadTimeOut(true);
    }
    private synchronized void endPlanFile() { planFileBusy = false; }

    private record RecoveryOffer(ProjectionRoleManifest manifest, Path source, long revision, long epoch,
                                 ProjectionHistoryRecovery review) { }
    private volatile RecoveryOffer recoveryOffer;

    public synchronized Optional<ProjectionHistoryRecovery> projectionRecoveryOffer() {
        var offer = recoveryOffer;
        if (offer == null || currentPlan == null || planFileBusy || swapPreparing
                || currentPlan.getProjectionState() != offer.manifest()
                || !java.util.Objects.equals(currentFile, offer.source())
                || offer.revision() != sourcePlanRevision || offer.epoch() != projectionEpoch.get()
                || !currentProjectionInputsMatch()) return Optional.empty();
        return Optional.of(offer.review());
    }

    /** Only called after the user confirms the specific exclusions in the failed Save review. */
    public synchronized CompletionStage<PlanSave> prepareRecoveredCopy(Path destination, ProjectionHistoryRecovery consent) {
        if (consent == null || projectionRecoveryOffer().orElse(null) != consent) {
            throw new IllegalStateException("Repeat Save to review the current history before recovery.");
        }
        return preparePlanSave(destination, true, consent);
    }

    public static final class PlanSave {
        private final ProjectionSwapSave capture;
        private final Path destination;
        private final boolean fork;
        private final List<String> warnings;
        private final long sequence;
        private final ProjectionHistoryRecovery recovery;
        private PlanSave(ProjectionSwapSave capture, Path destination, boolean fork, List<String> warnings, long sequence,
                         ProjectionHistoryRecovery recovery) {
            this.recovery = recovery;
            this.capture = capture; this.destination = destination; this.fork = fork; this.warnings = warnings;
            this.sequence = sequence;
        }
    }

    /** Capture only immutable documents/maps on the owner thread; no live graph reaches the writer. */
    public synchronized java.util.concurrent.CompletionStage<PlanSave> preparePlanSave(Path destination, boolean saveAs) {
        return preparePlanSave(destination, saveAs, null);
    }

    private CompletionStage<PlanSave> preparePlanSave(Path destination, boolean saveAs, ProjectionHistoryRecovery recovery) {
        var diagnostics = new PlanSaveDiagnostics(recovery != null ? PlanSaveDiagnostics.Operation.SAVE_RECOVERED_COPY : saveAs
                ? PlanSaveDiagnostics.Operation.SAVE_AS : PlanSaveDiagnostics.Operation.SAVE);
        planSaveDiagnostics = diagnostics;
        beginPlanFile();
        if (recovery == null) recoveryOffer = null;
        long sequence = planFileSequence;
        try {
            if (destination == null) throw new IllegalStateException("No file selected.");
            if (recoveredBackupPath != null && recoveredBackupPath.equals(destination.toAbsolutePath().normalize()))
                throw new IllegalStateException("Choose a different filename; preserve the recovery backup.");
            diagnostics.stage(PlanSaveDiagnostics.Stage.OWNER_CAPTURE);
            var owner = currentPlan; var file = currentFile; var revision = sourcePlanRevision; var epoch = projectionEpoch.get();
            var basicEstimator = owner.getBasicStateTaxEstimatorAssumptions();
            var inputs = CompleteProjectionSnapshot.freeze(owner); var baseline = owner.getBaseline();
            diagnostics.stage(PlanSaveDiagnostics.Stage.PLAN_COPY_RECONSTRUCTION);
            var baselineInputs = baseline == null ? null : CompleteProjectionSnapshot.freeze(baseline.getSnapshot());
            var manifest = owner.getProjectionState(); var configurations = owner.getAnalyzerConfigurations();
            var components = owner.getProjectionComponents(); var pending = owner.getPendingAnalyzerAssociations();
            var pinned = owner.getPendingPinnedProjections(); var analyzers = owner.getAssociatedAnalyzerResults();
            var source = owner.getProjectionComponentSource(); var identity = owner.getPlanId();
            Path identitySource = file != null ? file : recoveredOriginalPath;
            boolean fork = saveAs && identitySource != null && !identitySource.toAbsolutePath().normalize().equals(destination.toAbsolutePath().normalize());
            if (recovery != null && !fork) throw new IllegalStateException("Recovery requires a new destination.");
            var proposed = fork || identity == null ? java.util.UUID.randomUUID() : RetirementPlan.validatedPlanId(identity);
            boolean sameActiveFile = !fork && file != null && file.toAbsolutePath().normalize().equals(destination.toAbsolutePath().normalize());
            Runnable parameterFence = repository instanceof JsonRetirementPlanRepository json
                    ? json.parameterWriteFence(destination, configurations, sameActiveFile) : () -> { };
            return java.util.concurrent.CompletableFuture.supplyAsync(() -> {
                try {
                    diagnostics.stage(PlanSaveDiagnostics.Stage.PLAN_COPY_RECONSTRUCTION);
                    var roots = CompleteProjectionSnapshot.restoreInputs(inputs);
                    var copy = new RetirementPlan(roots.getHousehold(), roots.getAccountPortfolio(), roots.getPlanningAssumptions(),
                            roots.getRothConversionRequest(), roots.getNonInvestableAssets(), identity, roots.getConditionalBenefits());
                    copy.setBasicStateTaxEstimatorAssumptions(basicEstimator);
                    if (roots.getFinancialCalculationMode() != null) copy.setFinancialCalculationMode(roots.getFinancialCalculationMode());
                    if (roots.getIndependentTaxPolicy() != null) copy.setIndependentTaxPolicy(roots.getIndependentTaxPolicy());
                    if (baseline != null) copy.setBaseline(new ProjectionBaseline(CompleteProjectionSnapshot.restoreInputs(baselineInputs),
                            baseline.getSavedAt(), baseline.getDescription(), baseline.getProjectionSnapshotId()));
                    if (configurations != null) copy.setAnalyzerConfigurations(configurations);
                    copy.setProjectionState(manifest); copy.installProjectionComponents(components); copy.installPendingAnalyzerAssociations(pending);
                    copy.installPendingPinnedProjections(pinned); copy.installAssociatedAnalyzerResults(analyzers); copy.setProjectionComponentSource(source);
                    if (repository instanceof JsonRetirementPlanRepository json) {
                        if (recovery != null) {
                            if (!inputs.equals(CompleteProjectionSnapshot.freeze(copy))) throw new IOException("Recovery inputs changed.");
                            json.saveRecoveredCopy(copy, destination, proposed, parameterFence, diagnostics, recovery);
                        } else {
                            try {
                                json.saveWithIdentity(copy, destination, proposed, parameterFence, diagnostics);
                            } catch (com.fasterxml.jackson.databind.exc.ValueInstantiationException failure) {
                                if (diagnostics.stage() == PlanSaveDiagnostics.Stage.PROJECTION_COMPONENT_PREPARATION
                                        && failure.getCause() instanceof CompleteProjectionSnapshot.FederalMedicareMismatch
                                        && source != null && manifest != null && manifest.current() != null) {
                                    try {
                                        recoveryOffer = new RecoveryOffer(manifest, file, revision, epoch,
                                                ProjectionHistoryRecovery.inspect(copy));
                                    } catch (IOException | RuntimeException ineligible) {
                                        failure.addSuppressed(ineligible);
                                    }
                                }
                                throw failure;
                            }
                        }
                    } else { copy.assignPlanId(proposed); repository.save(copy, destination); }
                    diagnostics.stage(PlanSaveDiagnostics.Stage.COMPLETE);
                    var warnings = new java.util.ArrayList<String>();
                    if (repository instanceof JsonRetirementPlanRepository json) warnings.addAll(json.takeWarnings());
                    return new PlanSave(new ProjectionSwapSave(owner, copy, file, revision, epoch, inputs, identity,
                            manifest, baseline, configurations), destination, fork, List.copyOf(warnings), sequence, recovery);
                } catch (IOException failure) { throw new java.util.concurrent.CompletionException(failure); }
            }, planFiles).whenComplete((saved, failure) -> { if (failure != null) endPlanFile(); });
        } catch (RuntimeException failure) { endPlanFile(); throw failure; }
    }

    /** A durable receipt does not authorize clearing later edits or publishing into a different plan. */
    public synchronized void finishPlanSave(PlanSave receipt) {
        if (!planFileBusy || receipt.sequence != planFileSequence) throw new IllegalStateException("This Save receipt is obsolete.");
        try {
            markPlanSaveDiagnosticStage(PlanSaveDiagnostics.Stage.RECEIPT_FINISH);
            var saved = receipt.capture;
            persistenceWarnings.addAll(receipt.warnings);
            if (currentPlan != saved.owner || !java.util.Objects.equals(currentFile, saved.file)
                    || !java.util.Objects.equals(currentPlan.getPlanId(), saved.planId))
                throw new IllegalStateException("The captured plan was saved, but the active plan changed; its state was not replaced.");
            boolean metadataMatches = currentPlan.getProjectionState() == saved.manifest
                    && currentPlan.getBaseline() == saved.baseline && currentPlan.getAnalyzerConfigurations() == saved.configurations
                    && java.util.Objects.equals(currentPlan.getBasicStateTaxEstimatorAssumptions(),
                            saved.committed.getBasicStateTaxEstimatorAssumptions());
            boolean inputsMatch = sourcePlanRevision == saved.revision && projectionEpoch.get() == saved.epoch
                    && saved.inputs.equals(CompleteProjectionSnapshot.freeze(currentPlan));
            boolean identityChanges = !java.util.Objects.equals(saved.planId, saved.committed.getPlanId());
            if (identityChanges && (!metadataMatches || !inputsMatch)) {
                modified = true;
                throw new IllegalStateException("The captured copy was saved, but newer active changes prevented activating Save As. Retry Save As.");
            }
            var committed = saved.committed;
            if (receipt.recovery != null) {
                currentPlan = committed;
                recoveryOffer = null;
                analyzerAdmissions.clear();
                cachedBaselineIdentity = null;
                baselineProjection = null;
                baselineNonInvestableAssetProjections = null;
                baselineProjectionAssumptions = null;
                baselineDetailsInputs = null;
                baselineDetailsChart = null;
                detailsComparison = null;
                detailsComparisonOwner = null;
                detailsComparisonBaseline = null;
                detailsComparisonCurrent = null;
                projectionSnapshotNotice = "Recovered copy saved with the validated Current projection.";
            }
            currentPlan.assignPlanId(RetirementPlan.validatedPlanId(committed.getPlanId()));
            currentFile = receipt.destination;
            if (receipt.recovery != null) {
                sourcePlanChanged();
                if (currentDetailsContext != null) {
                    currentDetailsContext = new com.daviddunn.retirementplanner.app.baseline.BaselineDetailsSession.Accepted(
                            currentDetailsContext.inputs(), currentDetailsContext.runId(), committed.getPlanId(),
                            currentDetailsContext.completedAt(), sourcePlanRevision);
                }
            } else if (metadataMatches) {
                currentPlan.setProjectionState(committed.getProjectionState()); currentPlan.installProjectionComponents(committed.getProjectionComponents());
                currentPlan.installPendingAnalyzerAssociations(committed.getPendingAnalyzerAssociations());
                currentPlan.installPendingPinnedProjections(committed.getPendingPinnedProjections());
                currentPlan.installAssociatedAnalyzerResults(committed.getAssociatedAnalyzerResults());
                currentPlan.setProjectionComponentSource(committed.getProjectionComponentSource());
            }
            analysisParameters.saved(currentPlan, currentFile);
            modified = !inputsMatch || !metadataMatches;
            if (metadataMatches) projectionRolesSaved();
            recoveredOriginalPath = null; recoveredBackupPath = null;
            applicationSettings.setLastOpenedPlan(currentFile.toString());
            recordLastPlanLater(currentFile);
            if (receipt.fork && saved.planId != null) {
                try {
                    var isolated = new com.daviddunn.retirementplanner.app.socialsecurity.RetirementPlanScenarioCopyService().copy(currentPlan);
                    snapshotCopy = analysisResults.cloneSnapshots(RetirementPlan.validatedPlanId(saved.planId),
                            RetirementPlan.validatedPlanId(currentPlan.getPlanId()), currentFile, isolated,
                            receipt.recovery == null ? java.util.Set.of() : receipt.recovery.excludedRuns());
                } catch (RuntimeException unavailable) {
                    var warning = "The new plan was saved, but historical analysis copying could not start.";
                    persistenceWarnings.add(warning);
                    snapshotCopy = java.util.concurrent.CompletableFuture.completedFuture(List.of(warning));
                }
            }
            analysisBindingChanged();
            if (restoredProjectionMode && currentProjection == null) restoreProjectionSnapshots();
            markPlanSaveDiagnosticStage(PlanSaveDiagnostics.Stage.COMPLETE);
        } finally { endPlanFile(); }
    }

    public static final class PlanOpen {
        private final RetirementPlan previous, loaded;
        private final Path previousFile, file, recovery;
        private final long revision, epoch;
        private final String inputs;
        private final JsonRetirementPlanRepository.PreparedLoad repositoryLoad;
        private final long sequence;
        private final ProjectionRoleManifest manifest;
        private final ProjectionBaseline baseline;
        private final com.daviddunn.retirementplanner.app.analysis.parameters.AnalysisParameterConfigurations configurations;
        private PlanOpen(RetirementPlan previous, RetirementPlan loaded, Path previousFile, Path file, Path recovery,
                long revision, long epoch, String inputs, JsonRetirementPlanRepository.PreparedLoad repositoryLoad, long sequence,
                ProjectionRoleManifest manifest, ProjectionBaseline baseline,
                com.daviddunn.retirementplanner.app.analysis.parameters.AnalysisParameterConfigurations configurations) {
            this.previous = previous; this.loaded = loaded; this.previousFile = previousFile; this.file = file;
            this.recovery = recovery; this.revision = revision; this.epoch = epoch; this.inputs = inputs;
            this.repositoryLoad = repositoryLoad;
            this.sequence = sequence;
            this.manifest = manifest; this.baseline = baseline; this.configurations = configurations;
        }
    }

    public synchronized java.util.concurrent.CompletionStage<PlanOpen> preparePlanOpen(Path file) {
        beginPlanFile();
        long sequence = planFileSequence;
        try {
            var previous = currentPlan; var previousFile = currentFile;
            long revision = sourcePlanRevision, epoch = projectionEpoch.get();
            String inputs = CompleteProjectionSnapshot.freeze(previous);
            var manifest = previous.getProjectionState(); var baseline = previous.getBaseline(); var configurations = previous.getAnalyzerConfigurations();
            return java.util.concurrent.CompletableFuture.supplyAsync(() -> {
                try {
                    Path recovery = repository instanceof JsonRetirementPlanRepository json ? json.originalForBackup(file).orElse(null) : null;
                    var prepared = repository instanceof JsonRetirementPlanRepository json ? json.prepareLoad(file) : null;
                    var loaded = prepared == null ? repository.load(file) : prepared.plan();
                    return new PlanOpen(previous, loaded, previousFile, file, recovery, revision, epoch, inputs, prepared, sequence,
                            manifest, baseline, configurations);
                } catch (IOException failure) { throw new java.util.concurrent.CompletionException(failure); }
            }, planFiles).whenComplete((opened, failure) -> { if (failure != null) endPlanFile(); });
        } catch (RuntimeException failure) { endPlanFile(); throw failure; }
    }

    public java.util.concurrent.CompletionStage<Boolean> prepareBackupAvailability(Path file) {
        return java.util.concurrent.CompletableFuture.supplyAsync(() -> hasValidBackup(file), planFiles);
    }
    public java.util.concurrent.CompletionStage<PlanOpen> preparePlanRecovery(Path original) {
        if (!(repository instanceof JsonRetirementPlanRepository json))
            return java.util.concurrent.CompletableFuture.failedFuture(new IllegalStateException("Backup recovery is unavailable."));
        return preparePlanOpen(json.backupPath(original));
    }

    public synchronized void finishPlanOpen(PlanOpen prepared) {
        if (!planFileBusy || prepared.sequence != planFileSequence) throw new IllegalStateException("This Open receipt is obsolete.");
        try {
            if (currentPlan != prepared.previous || !java.util.Objects.equals(currentFile, prepared.previousFile)
                    || sourcePlanRevision != prepared.revision || projectionEpoch.get() != prepared.epoch
                    || currentPlan.getProjectionState() != prepared.manifest || currentPlan.getBaseline() != prepared.baseline
                    || currentPlan.getAnalyzerConfigurations() != prepared.configurations
                    || !prepared.inputs.equals(CompleteProjectionSnapshot.freeze(currentPlan)))
                throw new IllegalStateException("The active plan changed during loading. The loaded plan was not applied.");
            if (prepared.repositoryLoad != null && repository instanceof JsonRetirementPlanRepository json) json.adoptLoad(prepared.repositoryLoad);
            currentPlan = prepared.loaded; currentFile = prepared.recovery == null ? prepared.file : null;
            recoveredOriginalPath = prepared.recovery;
            recoveredBackupPath = prepared.recovery == null ? null : prepared.file.toAbsolutePath().normalize();
            failedOpenPath = null; modified = prepared.recovery != null;
            projectionChanged(); analysisParameters.bind(currentPlan, currentFile); sourcePlanChanged(); restoreProjectionSnapshots();
            if (prepared.recovery == null) {
                applicationSettings.setLastOpenedPlan(prepared.file.toString());
                recordLastPlanLater(prepared.file);
            }
        } finally { endPlanFile(); }
    }

    private java.util.concurrent.CompletionStage<Void> planPreferenceWrite = java.util.concurrent.CompletableFuture.completedFuture(null);
    public java.util.concurrent.CompletionStage<Void> getPlanPreferenceWrite() { return planPreferenceWrite; }
    private void recordLastPlanLater(Path file) {
        planPreferenceWrite = settingsService.recordLastPlanAsync(file.toString()).thenRun(() -> {
            var notices = applicationSettingsRepository.takeWarnings();
            synchronized (ApplicationController.this) { persistenceWarnings.addAll(notices); }
        }).exceptionally(failure -> {
            synchronized (ApplicationController.this) {
                persistenceWarnings.add("The plan operation succeeded, but application settings could not be saved.");
            }
            return null;
        });
    }

    public static final class ProjectionSwapSave {
        private final RetirementPlan owner, committed;
        private final Path file;
        private final long revision, epoch;
        private final String inputs;
        private final String planId;
        private final ProjectionRoleManifest manifest;
        private final ProjectionBaseline baseline;
        private final com.daviddunn.retirementplanner.app.analysis.parameters.AnalysisParameterConfigurations configurations;
        private ProjectionSwapSave(RetirementPlan owner, RetirementPlan committed, Path file, long revision, long epoch,
                String inputs, String planId, ProjectionRoleManifest manifest, ProjectionBaseline baseline,
                com.daviddunn.retirementplanner.app.analysis.parameters.AnalysisParameterConfigurations configurations) {
            this.owner = owner; this.committed = committed; this.file = file; this.revision = revision; this.epoch = epoch;
            this.inputs = inputs; this.planId = planId; this.manifest = manifest; this.baseline = baseline; this.configurations = configurations;
        }
    }

    /** Same ordinary repository Save transaction, with captured binding and owner-thread finalization. */
    public synchronized java.util.concurrent.CompletionStage<ProjectionSwapSave> saveBeforeProjectionSwap() {
        if (planFileBusy) return java.util.concurrent.CompletableFuture.failedFuture(new IllegalStateException("A plan file operation is in progress."));
        if (currentFile == null) return java.util.concurrent.CompletableFuture.failedFuture(new IllegalStateException("Save the plan explicitly first."));
        var owner = currentPlan; var file = currentFile; var revision = sourcePlanRevision; var epoch = projectionEpoch.get();
        var basicEstimator = owner.getBasicStateTaxEstimatorAssumptions();
        var inputs = CompleteProjectionSnapshot.freeze(owner); var baseline = owner.getBaseline();
        var baselineInputs = baseline == null ? null : CompleteProjectionSnapshot.freeze(baseline.getSnapshot());
        var manifest = owner.getProjectionState(); var configurations = owner.getAnalyzerConfigurations();
        var components = owner.getProjectionComponents(); var pending = owner.getPendingAnalyzerAssociations();
        var pinned = owner.getPendingPinnedProjections(); var analyzers = owner.getAssociatedAnalyzerResults();
        var source = owner.getProjectionComponentSource(); var identity = owner.getPlanId();
        Runnable parameterFence = repository instanceof JsonRetirementPlanRepository json
                ? json.parameterWriteFence(file, configurations, true) : () -> { };
        return analysisResults.background(() -> {
            var roots = CompleteProjectionSnapshot.restoreInputs(inputs);
            var copy = new RetirementPlan(roots.getHousehold(), roots.getAccountPortfolio(), roots.getPlanningAssumptions(),
                    roots.getRothConversionRequest(), roots.getNonInvestableAssets(), identity, roots.getConditionalBenefits());
            copy.setBasicStateTaxEstimatorAssumptions(basicEstimator);
            if (roots.getFinancialCalculationMode() != null) copy.setFinancialCalculationMode(roots.getFinancialCalculationMode());
            if (roots.getIndependentTaxPolicy() != null) copy.setIndependentTaxPolicy(roots.getIndependentTaxPolicy());
            if (baseline != null) copy.setBaseline(new ProjectionBaseline(CompleteProjectionSnapshot.restoreInputs(baselineInputs),
                    baseline.getSavedAt(), baseline.getDescription(), baseline.getProjectionSnapshotId()));
            if (configurations != null) copy.setAnalyzerConfigurations(configurations);
            copy.setProjectionState(manifest); copy.installProjectionComponents(components); copy.installPendingAnalyzerAssociations(pending);
            copy.installPendingPinnedProjections(pinned); copy.installAssociatedAnalyzerResults(analyzers); copy.setProjectionComponentSource(source);
            // The ordinary atomic transaction may materialize/clear its argument's transient maps.
            // Never pass the live object: a later accepted analysis must not be cleared by this Save.
            if (repository instanceof JsonRetirementPlanRepository json)
                json.saveWithIdentity(copy, file, RetirementPlan.validatedPlanId(identity), parameterFence);
            else repository.save(copy, file);
            if (repository instanceof JsonRetirementPlanRepository json) {
                var notices = json.takeWarnings();
                synchronized (ApplicationController.this) { persistenceWarnings.addAll(notices); }
            }
            return new ProjectionSwapSave(owner, copy, file, revision, epoch, inputs, identity, manifest, baseline, configurations);
        });
    }

    public synchronized void finishProjectionSwapSave(ProjectionSwapSave saved) {
        if (currentPlan != saved.owner || !java.util.Objects.equals(currentFile, saved.file)
                || !java.util.Objects.equals(currentPlan.getPlanId(), saved.planId)
                || sourcePlanRevision != saved.revision || projectionEpoch.get() != saved.epoch
                || currentPlan.getProjectionState() != saved.manifest || currentPlan.getBaseline() != saved.baseline
                || currentPlan.getAnalyzerConfigurations() != saved.configurations
                || !java.util.Objects.equals(currentPlan.getBasicStateTaxEstimatorAssumptions(),
                        saved.committed.getBasicStateTaxEstimatorAssumptions())
                || !saved.inputs.equals(CompleteProjectionSnapshot.freeze(currentPlan)))
            throw new IllegalStateException("The plan changed during Save. The original file operation completed, but nothing was swapped.");
        var committed = saved.committed;
        currentPlan.assignPlanId(RetirementPlan.validatedPlanId(committed.getPlanId()));
        currentPlan.setProjectionState(committed.getProjectionState()); currentPlan.installProjectionComponents(committed.getProjectionComponents());
        currentPlan.installPendingAnalyzerAssociations(committed.getPendingAnalyzerAssociations());
        currentPlan.installPendingPinnedProjections(committed.getPendingPinnedProjections());
        currentPlan.installAssociatedAnalyzerResults(committed.getAssociatedAnalyzerResults());
        currentPlan.setProjectionComponentSource(committed.getProjectionComponentSource());
        analysisParameters.saved(currentPlan, currentFile); modified = false;
        projectionRolesSaved();
        applicationSettings.setLastOpenedPlan(currentFile.toString()); recordLastPlanLater(currentFile); analysisBindingChanged();
    }

    /** Called by the application/FX owner. All throwing reconstruction occurred before this boundary. */
    public synchronized boolean commitProjectionSwap(PreparedProjectionSwap prepared) {
        java.util.Objects.requireNonNull(prepared);
        if (prepared.sequence != swapSequence) throw new IllegalStateException("This swap preparation is obsolete. Nothing was swapped.");
        if (!swapPreparing || prepared.sequence != swapSequence || currentPlan != prepared.owner
                || !prepared.manifest.owner().equals(getAnalysisSessionId())
                || currentPlan.getProjectionState() != prepared.manifest || currentPlan.getBaseline() != prepared.baseline
                || !java.util.Objects.equals(currentFile, prepared.file) || projectionEpoch.get() != prepared.epoch
                || sourcePlanRevision != prepared.revision || modified != prepared.dirty || !currentProjectionInputsMatch()
                || analysisParameters.needsDrain() || com.daviddunn.retirementplanner.ui.MainApplication.analysisJobs().isBusy()) {
            cancelProjectionSwap(); throw new IllegalStateException("The plan, inputs, analysis, or projection changed while preparing the swap. Nothing was swapped.");
        }
        swapPreparing = false;
        if (prepared.manifest.current().id().equals(prepared.manifest.baseline().id())) return false;
        var target = prepared.target;
        // Retain plan-owned nonfinancial settings and accepted pending artifacts, not historical input copies.
        if (currentPlan.getAnalyzerConfigurations() != null) target.setAnalyzerConfigurations(currentPlan.getAnalyzerConfigurations());
        target.installPendingAnalyzerAssociations(currentPlan.getPendingAnalyzerAssociations());
        target.installAssociatedAnalyzerResults(currentPlan.getAssociatedAnalyzerResults());
        target.installPendingPinnedProjections(currentPlan.getPendingPinnedProjections());
        var current = prepared.nextCurrent; var baseline = prepared.nextBaseline;
        projectionEpoch.incrementAndGet(); analyzerAdmissions.clear();
        currentProjectionSummary = current.summary(); currentNonInvestableAssetProjections = current.nonInvestable();
        currentProjectionAssumptions = current.assumptions(); currentDetailsChart = current.chart();
        currentDetailsContext = new com.daviddunn.retirementplanner.app.baseline.BaselineDetailsSession.Accepted(
                current.inputs(), current.snapshot().id(), target.getPlanId(), current.snapshot().acceptedAt(), sourcePlanRevision + 1);
        currentProjection = current.projection(); currentFundingFailure = null;
        baselineProjection = baseline.projection(); baselineNonInvestableAssetProjections = baseline.nonInvestable();
        baselineProjectionAssumptions = baseline.assumptions(); baselineDetailsInputs = baseline.inputs(); baselineDetailsChart = baseline.chart();
        cachedBaselineIdentity = target.getBaseline();
        detailsComparison = null; detailsComparisonCurrent = null; detailsComparisonBaseline = null; detailsComparisonOwner = null;
        insightCurrentProjection = null; insightBaselineProjection = null; insightBaselineIdentity = null; breakEvenExplicitOnly = true;
        restoredProjectionMode = true; projectionRestoration = java.util.concurrent.CompletableFuture.completedFuture(null);
        projectionSnapshotNotice = "Current and baseline projections swapped from original saved results. Save the plan to keep this arrangement. Break-Even requires an explicit request.";
        currentPlan = target; modified = true;
        if (longevitySettingsOwner == prepared.owner) longevitySettingsOwner = target;
        projectionSwapNeedsSave = true;
        analysisParameters.bind(target, currentFile);
        sourcePlanChanged();
        return true;
    }

    public boolean canRequestBreakEven() {
        if (currentCommonModeComparison() != null) return true;
        if (currentPlan == null || currentPlan.getBaseline() == null || currentProjection == null || baselineProjection == null
                || cachedBaselineIdentity != currentPlan.getBaseline()) return false;
        if (baselineProjection.getYears().getFirst().stateLocalTaxesDisabled()
                != currentProjection.getYears().getFirst().stateLocalTaxesDisabled()) return false;
        return currentCommonModeComparison() != null || com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.completedMode(baselineProjection)
                == com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.completedMode(currentProjection);
    }
    public BreakEvenAnalysisResult requestBreakEvenAnalysis() {
        return computeBreakEvenAnalysis();
    }
    public com.daviddunn.retirementplanner.ui.charts.ProjectionChartModel getAcceptedProjectionChart(Projection displayed) {
        return displayed == currentProjection ? currentDetailsChart : null;
    }

    private void attachSnapshot(CompleteProjectionSnapshot snapshot) {
        var previous = currentPlan.getProjectionState();
        var baseline = previous == null ? null : previous.baseline();
        if (currentPlan.getBaseline() == null || baseline != null
                && !baseline.id().equals(currentPlan.getBaseline().getProjectionSnapshotId())) baseline = null;
        var components = new java.util.LinkedHashMap<java.util.UUID, CompleteProjectionSnapshot>();
        if (baseline != null && currentPlan.getProjectionComponents().containsKey(baseline.id()))
            components.put(baseline.id(), currentPlan.getProjectionComponents().get(baseline.id()));
        components.put(snapshot.id(), snapshot);
        currentPlan.installProjectionComponents(components);
        currentPlan.setProjectionState(previous == null ? new ProjectionRoleManifest(1, snapshot.owner(),
                new ProjectionRoleManifest.Reference(snapshot.id(), "0".repeat(64)), baseline)
                : previous.withRoles(snapshot.owner(), new ProjectionRoleManifest.Reference(snapshot.id(), "0".repeat(64)), baseline));
    }

    private record RestoredProjection(CompleteProjectionSnapshot snapshot, Projection projection,
            ProjectionSummary summary, List<NonInvestableAssetProjection> nonInvestable,
            com.daviddunn.retirementplanner.ui.charts.ProjectionChartModel chart,
            com.daviddunn.retirementplanner.app.baseline.ProjectionInputs inputs,
            BreakEvenPlanSummary assumptions) {
        static RestoredProjection prepare(CompleteProjectionSnapshot snapshot) {
            if (snapshot == null) return null;
            var projection = snapshot.restoreProjection();
            return new RestoredProjection(snapshot, projection, snapshot.summary().restore(projection),
                    snapshot.restoreNonInvestable(), snapshot.chart(),
                    com.daviddunn.retirementplanner.app.baseline.ProjectionInputs.capture(snapshot.restoreInputs()),
                    snapshot.restoreBreakEvenAssumptions());
        }
    }
    private record RoleRead(RestoredProjection result, String rejection) { }
    private record RestoredComponents(RoleRead current, RoleRead baseline) { }

    private static RoleRead restoreRole(
            com.daviddunn.retirementplanner.persistence.ProjectionSnapshotComponents store,
            Path source, UUID owner, ProjectionRoleManifest.Reference reference) {
        if (reference == null) return new RoleRead(null, null);
        try {
            return new RoleRead(RestoredProjection.prepare(store.read(source, owner, reference)), null);
        } catch (IOException | IllegalArgumentException invalid) {
            // A referenced but unavailable role is reported below. Keep its manifest reference
            // so Save must still validate the original bytes, including any analyzer pins.
            return new RoleRead(null, PlanSaveDiagnostics.failureReason(invalid));
        }
    }

    private synchronized void restoreProjectionSnapshots() {
        var owner = currentPlan;
        var manifest = owner.getProjectionState();
        var selectedBaseline = owner.getBaseline();
        String baselineInputs = selectedBaseline == null ? null : CompleteProjectionSnapshot.freeze(selectedBaseline.getSnapshot());
        restoredProjectionMode = true;
        breakEvenExplicitOnly = true;
        if (manifest == null) {
            projectionRestoration = java.util.concurrent.CompletableFuture.completedFuture(null);
            projectionSnapshotNotice = "Original projection results were not recorded. Run a projection explicitly to calculate new results.";
            return;
        }
        var source = owner.getProjectionComponentSource();
        long epoch = projectionEpoch.get();
        var ready = new java.util.concurrent.CompletableFuture<Void>();
        projectionRestoration = ready;
        projectionSnapshotNotice = "Loading original projection results…";
        analysisResults.background(() -> {
            var store = new com.daviddunn.retirementplanner.persistence.ProjectionSnapshotComponents();
            var current = restoreRole(store, source, manifest.owner(), manifest.current());
            var baseline = java.util.Objects.equals(manifest.current(), manifest.baseline())
                    ? current : restoreRole(store, source, manifest.owner(), manifest.baseline());
            if (baseline.result() != null && (selectedBaseline == null
                    || !manifest.baseline().id().equals(selectedBaseline.getProjectionSnapshotId())
                    || !baseline.result().snapshot().planDocument().equals(baselineInputs)))
                throw new IllegalArgumentException("Baseline input/result association is inconsistent.");
            return new RestoredComponents(current, baseline);
        }).whenComplete((prepared, failure) -> {
                    try {
                        synchronized (this) {
                            if (currentPlan != owner || owner.getProjectionState() != manifest
                                    || owner.getBaseline() != selectedBaseline) return;
                            boolean edited = projectionEpoch.get() != epoch;
                            if (edited && (failure != null || prepared.baseline().result() == null
                                    || !baselineInputs.equals(CompleteProjectionSnapshot.freeze(selectedBaseline.getSnapshot())))) return;
                            if (failure != null) { projectionSnapshotNotice = "Original projection results are unavailable: component validation failed. Saved references were preserved."; return; }
                            var baseline = prepared.baseline().result();
                            // An edit can invalidate Current while Open is pending. Only the unchanged
                            // frozen Baseline may still be installed for the next explicit calculation.
                            var current = edited ? null : prepared.current().result();
                            var objects = new java.util.LinkedHashMap<UUID, CompleteProjectionSnapshot>();
                            if (current != null) objects.put(current.snapshot().id(), current.snapshot());
                            if (baseline != null) objects.put(baseline.snapshot().id(), baseline.snapshot());
                            owner.installProjectionComponents(objects);
                            if (baseline != null) {
                                cachedBaselineIdentity = selectedBaseline;
                                baselineProjection = baseline.projection();
                                baselineNonInvestableAssetProjections = baseline.nonInvestable();
                                baselineProjectionAssumptions = baseline.assumptions();
                                baselineDetailsInputs = baseline.inputs();
                                baselineDetailsChart = baseline.chart();
                            }
                            if (edited) return;
                            if (current != null) {
                                currentProjectionSummary = current.summary();
                                currentNonInvestableAssetProjections = current.nonInvestable();
                                currentProjectionAssumptions = current.assumptions();
                                currentDetailsChart = current.chart();
                                currentDetailsContext = new com.daviddunn.retirementplanner.app.baseline.BaselineDetailsSession.Accepted(
                                        current.inputs(), current.snapshot().id(), current.snapshot().owner().toString(),
                                        current.snapshot().acceptedAt(), sourcePlanRevision);
                                currentProjection = current.projection();
                            }
                            if (prepared.current().rejection() != null || prepared.baseline().rejection() != null) {
                                var rejected = new java.util.ArrayList<String>();
                                if (prepared.current().rejection() != null) rejected.add("Current (" + prepared.current().rejection() + ")");
                                if (prepared.baseline().rejection() != null) rejected.add("Baseline (" + prepared.baseline().rejection() + ")");
                                projectionSnapshotNotice = String.join(" and ", rejected)
                                        + " unavailable. Component validation failed. Saved references were preserved.";
                                return;
                            }
                            projectionSnapshotNotice = current == null ? "Original current projection results were not recorded."
                                    : current.snapshot().matchesDeterministicInputs(owner) ? "Original projection restored from saved results."
                                    : "Outdated original projection — editable inputs differ from the accepted inputs.";
                        }
                    } finally { ready.complete(null); }
                });
    }
    private final java.util.concurrent.atomic.AtomicLong projectionEpoch = new java.util.concurrent.atomic.AtomicLong();
    private ControlledProjectionRun controlledRun;
    private ControlledPensionReview controlledReview;
    private UUID controlledArkansasProjectionId;

    private record ControlledProjectionBinding(Thread ownerThread, RetirementPlan owner, UUID ownerId, long epoch,
            long revision, String inputs,
            com.daviddunn.retirementplanner.application.settings.ApplicationSettingsService.TaxPreference taxPreference) { }
    private record ControlledPensionReview(ControlledProjectionBinding binding, ArkansasProjectionUnavailableException failure) { }
    private record ControlledProjectionWork(RestoredProjection accepted, FundingFailure shortfall) { }

    public enum ControlledProjectionStatus { ACCEPTED, INSUFFICIENT_FUNDS, OBSOLETE }

    /** Owner-thread ticket. The worker receives the captured input document, never the editable plan. */
    public static final class ControlledProjectionRun {
        private final ControlledProjectionBinding binding;
        private final AtomicBoolean cancelled;
        private final CompletionStage<ControlledProjectionWork> work;
        // The canonical plan document omits estimator assumptions for both V3 and V4.
        private final BasicStateTaxEstimatorAssumptions estimator;

        private ControlledProjectionRun(ControlledProjectionBinding binding, AtomicBoolean cancelled,
                CompletionStage<ControlledProjectionWork> work,
                BasicStateTaxEstimatorAssumptions estimator) {
            this.binding = binding;
            this.cancelled = cancelled;
            this.work = work;
            this.estimator = estimator;
        }

        private boolean matchesEstimator(RetirementPlan plan) {
            return estimator == null || estimator.equals(plan.getBasicStateTaxEstimatorAssumptions());
        }

        public void cancel() { cancelled.set(true); }
        public CompletionStage<Void> completion() { return work.thenAccept(ignored -> { }); }
    }

    public synchronized ControlledProjectionRun beginArkansasProjection(IntConsumer completedYears) {
        if (!usesControlledArkansasProjection()) {
            throw new IllegalStateException("Select Arkansas as the plan's state of residence first.");
        }
        return beginControlledArkansasProjection(ProjectionEngine.forArkansasProduction(), completedYears);
    }

    synchronized ControlledProjectionRun beginControlledArkansasProjection(ProjectionEngine engine, IntConsumer completedYears) {
        return beginControlledArkansasProjection(engine, completedYears, ArkansasLowIncomeDiagnosticFile.forRun());
    }

    synchronized ControlledProjectionRun beginControlledArkansasProjection(ProjectionEngine engine, IntConsumer completedYears,
            Optional<Consumer<ArkansasLowIncomeDiagnostic>> diagnostic) {
        java.util.Objects.requireNonNull(engine);
        java.util.Objects.requireNonNull(completedYears);
        var taxPreference = settingsService.taxPreference();
        if (!taxPreference.enabled()) {
            throw new IllegalStateException("Controlled Arkansas execution requires state and local income taxes to be enabled.");
        }
        if (!isCurrentPlanReadyForProjection() || planFileBusy || swapPreparing
                || !projectionRestoration.toCompletableFuture().isDone()) {
            throw new IllegalStateException("The plan is not ready for a controlled projection.");
        }
        cancelControlledProjection();
        var inputs = CompleteProjectionSnapshot.freeze(currentPlan);
        var ownerId = getAnalysisSessionId();
        var binding = new ControlledProjectionBinding(Thread.currentThread(), currentPlan, ownerId, projectionEpoch.incrementAndGet(),
                sourcePlanRevision, inputs, taxPreference);
        currentFundingFailure = null;
        var cancelled = new AtomicBoolean();
        var work = analysisResults.background(() -> calculateControlledArkansas(engine, ownerId, inputs, cancelled,
                completedYears, diagnostic));
        controlledRun = new ControlledProjectionRun(binding, cancelled, work, null);
        return controlledRun;
    }

    public boolean selectsFreshBasicEstimate() {
        return TaxPolicyResolution.independentEstimator(currentPlan)
                || freshProjectionEntry(stateLocalIncomeTaxesEnabled()) == Entry.ESTIMATOR;
    }

    public boolean blocksFreshBasicAnalysis() {
        var snapshot = getAcceptedProjectionSnapshot();
        var baseline = currentPlan == null ? null : currentPlan.getBaseline();
        var baselineSnapshot = baseline == null || baseline.getProjectionSnapshotId() == null ? null
                : currentPlan.getProjectionComponents().get(baseline.getProjectionSnapshotId());
        return currentPlan != null && currentPlan.getIndependentTaxPolicy() != null
                || baselineSnapshot != null && baselineSnapshot.independentTaxPolicy()
                || snapshot != null && snapshot.independentTaxPolicy()
                || selectsFreshBasicEstimate() && !restoredProjectionMode
                || snapshot != null && snapshot.basicEstimated()
                || baselineSnapshot != null && baselineSnapshot.basicEstimated();
    }

    public static final class BasicProjectionUnavailable extends RuntimeException {
        private BasicProjectionUnavailable(String message) { super(message); }
    }

    private static void requireBasicAdmission(RetirementPlan plan) {
        var residence = plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction();
        switch (com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions.readiness(
                plan.getBasicStateTaxEstimatorAssumptions(), residence)) {
            case UNCONFIGURED, NEEDS_REVIEW -> throw new BasicProjectionUnavailable(
                    "Review and Apply the Basic state-tax assumptions before recalculating.");
            case RESIDENCE_MISMATCH -> throw new BasicProjectionUnavailable(
                    "Review and Apply Basic state-tax assumptions for the current plan residence.");
            case ACCEPTED -> { }
        }
        if (TaxPolicyResolution.independentEstimator(plan)) {
            try {
                ProjectionEngine.requireIndependentEstimatedHousehold(plan);
            } catch (IllegalArgumentException | com.daviddunn.retirementplanner.domain.tax.NiitUnsupportedInputException refusal) {
                throw new BasicProjectionUnavailable(refusal.getMessage());
            }
        } else if (plan.getHousehold().hasSpouse()) {
            throw new BasicProjectionUnavailable("Basic estimated state tax currently supports single-person plans only.");
        } else if (plan.getRothConversionRequest() != null && plan.getRothConversionRequest().isEnabled()) {
            throw new BasicProjectionUnavailable("Basic estimated state tax does not yet support Roth conversions or bracket fill.");
        }
        if (!plan.getConditionalBenefits().isEmpty() && !TaxPolicyResolution.independentEstimator(plan)) {
            throw new BasicProjectionUnavailable("Basic estimated state tax does not yet support conditional benefits.");
        }
        ProjectionEngine.unsupportedEstimatedAccount(plan).ifPresent(account -> {
            throw new BasicProjectionUnavailable("Basic estimated state tax does not yet support account type "
                    + account.getType() + " or its ownership.");
        });
        try {
            com.daviddunn.retirementplanner.domain.medicare.MedicarePremiumCalculator.requireSupportedFilingStatus(
                    plan.getPlanningAssumptions().getTaxAssumptions().getFilingStatus());
        } catch (UnsupportedOperationException unavailable) {
            throw new BasicProjectionUnavailable(unavailable.getMessage());
        }
    }

    /** A passive description of the explicit Recalculate boundary. It never freezes inputs or starts work. */
    public String basicProjectionReadinessNotice() {
        if (!isCurrentPlanReadyForProjection())
            return "Complete the required plan information before recalculating.";
        try {
            requireBasicAdmission(currentPlan);
        } catch (BasicProjectionUnavailable refusal) {
            return refusal.getMessage();
        }
        return "Select Recalculate Projection to start the Basic estimated projection.";
    }

    protected com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules basicRulesForNewProjection() {
        return com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules.captureBundled();
    }

    public boolean federalOnlyForFreshProjection() {
        if (currentPlan == null) return false;
        var policy = TaxPolicyResolution.fresh(currentPlan, stateLocalIncomeTaxesEnabled());
        return FinancialCapabilityResolution.stateFor(currentPlan, policy) == FinancialCapabilityResolution.State.OFF;
    }

    /** Advisory only. Run admission and pricing still belong to the existing worker. */
    public static String taxConfigurationNotice(RetirementPlan draft) {
        var policy = java.util.Objects.requireNonNull(draft.getIndependentTaxPolicy());
        var state = draft.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction();
        try {
            if (policy.estimatorRequested()) {
                requireBasicAdmission(draft);
            } else if (policy.options().stateMode() == StateIncomeTaxMode.FIFTY_STATES) {
                IndependentTaxProjection.requireDetailedProfile(draft);
            }
            if (!ProjectionReadiness.isReady(draft)) {
                return "Complete the required plan information before recalculating.";
            }
            var capability = FinancialCapabilityResolution.Inputs.capture(draft, null).resolve();
            if (capability.boundary() != FinancialCapabilityResolution.Boundary.EXECUTION_REQUIRED) {
                return "Review before calculating. " + capability.detail();
            }
            return "Eligibility will be checked when you select Recalculate Projection in Results.";
        } catch (BasicProjectionUnavailable | IllegalArgumentException | IllegalStateException | UnsupportedOperationException refusal) {
            var reason = policy.detailedWithoutNiit()
                    ? com.daviddunn.retirementplanner.ui.ProjectionFailureMessages.detailedReason(draft, refusal)
                    : java.util.Objects.toString(refusal.getMessage(), "Review plan inputs.")
                    .replace("Basic state-tax assumptions", "State Tax Estimator assumptions")
                    .replace("Basic estimated state tax", "State Tax Estimator");
            return "Calculation unavailable for " + state.displayName() + ". " + reason
                    + " You can still apply and save these choices.";
        }
    }

    public synchronized ControlledProjectionRun beginIndependentTaxProjection() {
        if (!isCurrentPlanReadyForProjection() || currentPlan.getIndependentTaxPolicy() == null
                || planFileBusy || swapPreparing || !projectionRestoration.toCompletableFuture().isDone()) {
            throw new IllegalStateException("The plan is not ready for independent tax execution.");
        }
        var request = TaxPolicyResolution.fresh(currentPlan, null);
        var policy = request.independent().orElseThrow();
        IndependentTaxProjection.requireConfiguration(currentPlan);
        boolean estimated = FinancialCapabilityResolution.stateFor(currentPlan, request)
                == FinancialCapabilityResolution.State.ESTIMATOR;
        if (estimated) requireBasicAdmission(currentPlan);
        var document = CompleteProjectionSnapshot.freeze(currentPlan);
        var accepted = getAcceptedProjectionSnapshot();
        var inputs = accepted != null && accepted.independentTaxPolicy() && accepted.matches(currentPlan)
                ? CompleteProjectionSnapshot.FrozenIndependentTaxInputs.decode(accepted.inputsDocument())
                : new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(document, basicRulesForNewProjection(),
                        policy.options().niitMode() == com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.OFF ? null
                                : com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules.captureBundled(),
                        estimated ? currentPlan.getBasicStateTaxEstimatorAssumptions() : null);
        cancelControlledProjection();
        var owner = getAnalysisSessionId();
        var binding = new ControlledProjectionBinding(Thread.currentThread(), currentPlan, owner,
                projectionEpoch.incrementAndGet(), sourcePlanRevision, document, null);
        var cancelled = new AtomicBoolean();
        var work = analysisResults.background(() -> {
            var cancellation = (com.daviddunn.retirementplanner.domain.analysis.AnalysisCancellationToken) cancelled::get;
            cancellation.throwIfCancellationRequested();
            var outcome = inputs.execute();
            cancellation.throwIfCancellationRequested();
            if (outcome instanceof ProjectionExecutionResult.InsufficientFunds shortfall)
                return new ControlledProjectionWork(null, shortfall.fundingFailure());
            var snapshot = CompleteProjectionSnapshot.captureIndependentTaxPolicy(owner, inputs,
                    (ProjectionExecutionResult.Completed) outcome, java.time.Instant.now());
            var prepared = RestoredProjection.prepare(snapshot);
            cancellation.throwIfCancellationRequested();
            return new ControlledProjectionWork(prepared, null);
        });
        controlledRun = new ControlledProjectionRun(binding, cancelled, work, inputs.estimator());
        return controlledRun;
    }

    public synchronized ControlledProjectionRun beginBasicProjection() {
        cancelControlledProjection();
        var taxPreference = settingsService.taxPreference();
        if (freshProjectionEntry(taxPreference.enabled()) != Entry.ESTIMATOR
                || !isCurrentPlanReadyForProjection() || planFileBusy || swapPreparing
                || !projectionRestoration.toCompletableFuture().isDone()) {
            throw new BasicProjectionUnavailable("The plan is not ready for a Basic estimated projection.");
        }
        requireBasicAdmission(currentPlan);
        var inputs = com.daviddunn.retirementplanner.app.projection.BasicEstimatedProjectionInputs.freeze(
                currentPlan, basicRulesForNewProjection());
        var owner = getAnalysisSessionId();
        var binding = new ControlledProjectionBinding(Thread.currentThread(), currentPlan, owner,
                projectionEpoch.incrementAndGet(), sourcePlanRevision, inputs.planDocument(), taxPreference);
        var cancelled = new AtomicBoolean();
        var work = analysisResults.background(() -> {
            var cancellation = (com.daviddunn.retirementplanner.domain.analysis.AnalysisCancellationToken) cancelled::get;
            cancellation.throwIfCancellationRequested();
            var outcome = executeBasicCandidate(inputs);
            cancellation.throwIfCancellationRequested();
            if (outcome instanceof ProjectionExecutionResult.InsufficientFunds shortfall)
                return new ControlledProjectionWork(null, shortfall.fundingFailure());
            var completed = (ProjectionExecutionResult.Completed) outcome;
            var snapshot = CompleteProjectionSnapshot.captureBasicEstimated(owner, inputs, completed.projection(), java.time.Instant.now());
            cancellation.throwIfCancellationRequested();
            var prepared = RestoredProjection.prepare(snapshot);
            cancellation.throwIfCancellationRequested();
            return new ControlledProjectionWork(prepared, null);
        });
        controlledRun = new ControlledProjectionRun(binding, cancelled, work, inputs.assumptions());
        return controlledRun;
    }

    protected ProjectionExecutionResult executeBasicCandidate(
            com.daviddunn.retirementplanner.app.projection.BasicEstimatedProjectionInputs inputs) {
        return inputs.execute();
    }

    private static ControlledProjectionWork calculateControlledArkansas(ProjectionEngine engine, UUID owner, String inputs,
            AtomicBoolean cancelled, IntConsumer completedYears,
            Optional<Consumer<ArkansasLowIncomeDiagnostic>> diagnostic) {
        var cancellation = (com.daviddunn.retirementplanner.domain.analysis.AnalysisCancellationToken) cancelled::get;
        cancellation.throwIfCancellationRequested();
        var frozen = CompleteProjectionSnapshot.restoreInputs(inputs);
        var plan = new RetirementPlan(frozen.getHousehold(), frozen.getAccountPortfolio(), frozen.getPlanningAssumptions(),
                frozen.getRothConversionRequest(), frozen.getNonInvestableAssets(), owner.toString(), frozen.getConditionalBenefits());
        if (frozen.getFinancialCalculationMode() != null) plan.setFinancialCalculationMode(frozen.getFinancialCalculationMode());
        var outcome = ArkansasRecipientDiagnosticFile.evaluate(cancellation,
                () -> engine.projectArkansasWithOutcome(plan, cancellation, completedYears, diagnostic));
        if (outcome instanceof ProjectionExecutionResult.InsufficientFunds insufficient) {
            return new ControlledProjectionWork(null, insufficient.fundingFailure());
        }
        var projection = ((ProjectionExecutionResult.Completed) outcome).projection();
        var snapshot = CompleteProjectionSnapshot.captureArkansas(owner, plan, projection, java.time.Instant.now());
        if (!snapshot.inputsDocument().equals(inputs)) {
            throw new IllegalStateException("Controlled projection inputs changed during evaluation.");
        }
        cancellation.throwIfCancellationRequested();
        var prepared = RestoredProjection.prepare(snapshot);
        if (ProjectionEngine.selectsArkansas(plan)) {
            prepared = new RestoredProjection(snapshot, projection, snapshot.summary().restore(projection),
                    prepared.nonInvestable(), prepared.chart(), prepared.inputs(), prepared.assumptions());
        }
        return new ControlledProjectionWork(prepared, null);
    }

    /** Owner-thread completion. A cancelled, superseded, edited or replaced request cannot publish. */
    public synchronized ControlledProjectionStatus finishControlledArkansasProjection(ControlledProjectionRun run) {
        if (Thread.currentThread() != run.binding.ownerThread()) {
            throw new IllegalStateException("The projection must be accepted on its owner thread.");
        }
        if (run != controlledRun) return ControlledProjectionStatus.OBSOLETE;
        var future = run.work.toCompletableFuture();
        if (!future.isDone() && !run.cancelled.get()) throw new IllegalStateException("Projection is still running.");
        controlledRun = null;
        if (run.binding.taxPreference() == null) return finishControlledArkansasWork(run, future);
        return settingsService.ifTaxPreferenceMatches(run.binding.taxPreference(), () -> finishControlledArkansasWork(run, future),
                () -> ControlledProjectionStatus.OBSOLETE);
    }

    private ControlledProjectionStatus finishControlledArkansasWork(ControlledProjectionRun run,
            java.util.concurrent.CompletableFuture<ControlledProjectionWork> future) {
        if ((run.binding.taxPreference() != null && !run.binding.taxPreference().enabled()) || run.cancelled.get() || planFileBusy || swapPreparing
                || !matchesControlledBinding(run.binding)) return ControlledProjectionStatus.OBSOLETE;
        if (!run.matchesEstimator(currentPlan)) {
            return ControlledProjectionStatus.OBSOLETE;
        }
        ControlledProjectionWork work;
        try {
            work = future.join();
        } catch (CompletionException exception) {
            if (exception.getCause() instanceof ArkansasProjectionUnavailableException failure) {
                controlledReview = new ControlledPensionReview(run.binding, failure);
                throw failure;
            }
            throw exception;
        }
        if (work.shortfall() != null) {
            currentFundingFailure = work.shortfall();
            return ControlledProjectionStatus.INSUFFICIENT_FUNDS;
        }
        var accepted = work.accepted();
        if (accepted.snapshot().independentTaxPolicy() && !accepted.snapshot().matches(currentPlan))
            return ControlledProjectionStatus.OBSOLETE;
        attachSnapshot(accepted.snapshot());
        controlledArkansasProjectionId = run.estimator == null && !accepted.snapshot().independentTaxPolicy()
                ? accepted.snapshot().id() : null;
        currentFundingFailure = null;
        currentProjectionAssumptions = accepted.assumptions();
        currentDetailsContext = new com.daviddunn.retirementplanner.app.baseline.BaselineDetailsSession.Accepted(
                accepted.inputs(), accepted.snapshot().id(), currentPlan.getPlanId(), accepted.snapshot().acceptedAt(), sourcePlanRevision);
        currentProjectionSummary = accepted.summary();
        currentNonInvestableAssetProjections = accepted.nonInvestable();
        currentDetailsChart = accepted.chart();
        currentProjection = accepted.projection();
        restoredProjectionMode = true;
        projectionSnapshotNotice = accepted.snapshot().independentTaxPolicy() ? "Independent tax projection updated."
                : run.estimator == null ? "Arkansas projection updated." : "Basic estimated projection updated.";
        return ControlledProjectionStatus.ACCEPTED;
    }

    private boolean matchesControlledBinding(ControlledProjectionBinding binding) {
        return (binding.taxPreference() == null || settingsService.taxPreference().equals(binding.taxPreference()))
                && currentPlan == binding.owner() && sourcePlanRevision == binding.revision()
                && projectionEpoch.get() == binding.epoch() && getAnalysisSessionId().equals(binding.ownerId())
                && binding.inputs().equals(CompleteProjectionSnapshot.freeze(currentPlan));
    }

    /** A completed failure may wait for another modal to close before showing on its owner thread. */
    public synchronized boolean canPresentControlledArkansasFailure(ControlledProjectionRun run) {
        return Thread.currentThread() == run.binding.ownerThread() && !run.cancelled.get()
                && !planFileBusy && !swapPreparing && matchesControlledBinding(run.binding)
                && run.matchesEstimator(currentPlan);
    }

    public synchronized void cancelControlledProjection() {
        if (controlledRun != null) controlledRun.cancel();
        controlledRun = null;
        controlledReview = null;
    }

    public synchronized boolean isArkansasProjectionRunning() {
        return controlledRun != null && !controlledRun.cancelled.get();
    }

    /** Resolves presentation data on the owner thread only while the failed request still identifies the active inputs. */
    public synchronized Optional<Pension> resolveArkansasPensionReview(
            ArkansasProjectionUnavailableException failure, ArkansasPensionPreflight.Review review) {
        if (controlledReview == null || controlledReview.failure() != failure || !failure.pensionsToReview().contains(review)
                || !matchesControlledBinding(controlledReview.binding())) return Optional.empty();
        return ArkansasPensionPreflight.resolve(currentPlan.getHousehold(), review);
    }
    private volatile com.daviddunn.retirementplanner.app.baseline.BaselineDetailsSession.Accepted currentDetailsContext;
    private com.daviddunn.retirementplanner.app.baseline.ProjectionInputs baselineDetailsInputs;
    private com.daviddunn.retirementplanner.ui.charts.ProjectionChartModel baselineDetailsChart;
    private ProjectionComparison detailsComparison;
    private Projection detailsComparisonCurrent;
    private ProjectionBaseline detailsComparisonBaseline;
    private RetirementPlan detailsComparisonOwner;
    private FundingFailure currentFundingFailure;
    private Projection baselineProjection;
    private ProjectionBaseline cachedBaselineIdentity;
    private BreakEvenPlanSummary baselineProjectionAssumptions;
    private BreakEvenPlanSummary currentProjectionAssumptions;
    private List<NonInvestableAssetProjection> currentNonInvestableAssetProjections;
    private RetirementPlan longevitySettingsOwner;
    private com.daviddunn.retirementplanner.domain.socialsecurity.analysis.LongevitySessionSettings longevitySettings;

    public com.daviddunn.retirementplanner.domain.socialsecurity.analysis.LongevitySessionSettings getLongevitySessionSettings() {
        if (longevitySettingsOwner != currentPlan || longevitySettings == null) {
            longevitySettingsOwner = currentPlan;
            longevitySettings = com.daviddunn.retirementplanner.domain.socialsecurity.analysis.LongevitySessionSettings
                    .defaults(currentPlan.getPlanningAssumptions().getProjectionStartDate());
        }
        return longevitySettings;
    }

    public void setLongevitySessionSettings(com.daviddunn.retirementplanner.domain.socialsecurity.analysis.LongevitySessionSettings settings) {
        longevitySettingsOwner = currentPlan;
        longevitySettings = java.util.Objects.requireNonNull(settings);
    }

    public BreakEvenContext prepareBreakEvenContext(BreakEvenAnalysisResult result) {
        return new com.daviddunn.retirementplanner.app.breakeven.BreakEvenContextFactory()
                .create(result, getLongevitySessionSettings());
    }

    private List<NonInvestableAssetProjection>
            baselineNonInvestableAssetProjections;

    private final BaselineProjectionService
            baselineProjectionService;

    private final ProjectionComparisonService
            projectionComparisonService;

    private final ProjectionEngine projectionEngine;
    private final ProjectionSummaryService projectionSummaryService;
    private final RetirementPlanRepository repository;
    private final com.daviddunn.retirementplanner.app.analysis.parameters.AnalysisParameterCoordinator analysisParameters;

    public com.daviddunn.retirementplanner.app.analysis.parameters.AnalysisParameterCoordinator getAnalysisParameters() {
        analysisParameters.bind(currentPlan, currentFile);
        return analysisParameters;
    }
    private final com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultStore analysisResults;
    private java.util.concurrent.CompletionStage<List<String>> snapshotCopy = java.util.concurrent.CompletableFuture.completedFuture(List.of());

    public java.util.concurrent.CompletionStage<List<String>> getSnapshotCopyCompletion() { return snapshotCopy; }

    public com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultStore getAnalysisResults() { return analysisResults; }

    public boolean canPersistAnalysisResults() { return currentFile != null && currentPlan.getPlanId() != null; }
    private RetirementPlan analysisSessionOwner;
    private java.util.UUID legacyAnalysisSession;
    public java.util.UUID getAnalysisSessionId() {
        if (currentPlan.getPlanId() != null) return RetirementPlan.validatedPlanId(currentPlan.getPlanId());
        if (analysisSessionOwner != currentPlan) {
            analysisSessionOwner = currentPlan; legacyAnalysisSession = java.util.UUID.randomUUID();
        }
        return legacyAnalysisSession;
    }
    private boolean modified;
    private final java.util.List<String> persistenceWarnings = new java.util.ArrayList<>();
    private Path failedOpenPath;
    private Path recoveredOriginalPath;
    private Path recoveredBackupPath;

    private final JsonApplicationSettingsRepository
            applicationSettingsRepository;

    private final ApplicationSettings
            applicationSettings;

    private final NonInvestableAssetProjectionService
            nonInvestableAssetProjectionService;

    public ApplicationController() {
        this(new JsonRetirementPlanRepository(), new JsonApplicationSettingsRepository());
    }

    public ApplicationController(RetirementPlanRepository repository,
            JsonApplicationSettingsRepository settingsRepository) {
        this(repository, settingsRepository,
                com.daviddunn.retirementplanner.app.socialsecurity.results.ApplicationAnalysisResults.store());
    }

    public ApplicationController(RetirementPlanRepository repository,
            JsonApplicationSettingsRepository settingsRepository,
            com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultStore analysisResults) {
        this(repository, settingsRepository, analysisResults,
                new com.daviddunn.retirementplanner.application.settings.ApplicationSettingsService(settingsRepository));
    }

    /** Application startup supplies the single existing preference authority. */
    public ApplicationController(RetirementPlanRepository repository,
            JsonApplicationSettingsRepository settingsRepository,
            com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultStore analysisResults,
            com.daviddunn.retirementplanner.application.settings.ApplicationSettingsService sharedSettings) {

        this.analysisResults = java.util.Objects.requireNonNull(analysisResults);

        projectionEngine =
                new ProjectionEngine();

        projectionSummaryService =
                new ProjectionSummaryService(
                        new ProjectionStatisticsService(),
                        new IncomeSummaryService());

        nonInvestableAssetProjectionService =
                new NonInvestableAssetProjectionService();

        baselineProjectionService =
                new BaselineProjectionService(
                        projectionEngine);

        projectionComparisonService =
                new ProjectionComparisonService();

        this.repository = java.util.Objects.requireNonNull(repository);
        analysisParameters = new com.daviddunn.retirementplanner.app.analysis.parameters.AnalysisParameterCoordinator(
                repository instanceof JsonRetirementPlanRepository json ? json : null);

        applicationSettingsRepository = java.util.Objects.requireNonNull(settingsRepository);

        settingsService = java.util.Objects.requireNonNull(sharedSettings);
        applicationSettings = settingsService.snapshot();
        persistenceWarnings.addAll(applicationSettingsRepository.takeWarnings());

        newPlan();
    }

    private boolean startupPrepared;

    /**
     * Exclusive pre-view startup only: no controls/listeners exist yet. Uses the ordinary
     * acceptance/restoration methods, then transfers ownership through the startup future.
     * Never use this as a general asynchronous projection or plan-open API.
     */
    public Exception prepareStartup() {
        synchronized (this) {
            if (startupPrepared || !sourcePlanListeners.isEmpty() || !analysisBindingListeners.isEmpty()
                    || currentFile != null || modified || sourcePlanRevision != 1) {
                throw new IllegalStateException("Startup preparation requires a fresh, unsubscribed controller.");
            }
            startupPrepared = true;
        }
        openLastPlan();
        if (!restoredProjectionMode && !selectsFreshBasicEstimate() && (!stateLocalIncomeTaxesEnabled()
                || com.daviddunn.retirementplanner.domain.tax.state.AlabamaPensionPreflight.pensionsToReview(
                        currentPlan.getHousehold(), currentPlan.getPlanningAssumptions()).isEmpty())) {
            try {
                getCurrentProjection();
                getCurrentProjectionSummary();
                getCurrentNonInvestableAssetProjections();
            } catch (Exception failure) {
                return failure; // Same recoverable projection-error presentation as normal refresh.
            }
        }
        return null;
    }

    public List<NonInvestableAssetProjection>
    getCurrentNonInvestableAssetProjections() {

        if (currentNonInvestableAssetProjections != null) {
            return currentNonInvestableAssetProjections;
        }

        RetirementPlan plan =
                getCurrentPlan();

        Projection projection =
                getCurrentProjection();

        if (currentNonInvestableAssetProjections != null) return currentNonInvestableAssetProjections;
        if (plan == null
                || projection == null) {

            return List.of();
        }

        List<ProjectionYear> years =
                projection.getYears();

        if (years.isEmpty()) {
            return List.of();
        }

        int firstYear =
                years.get(0)
                        .getCalendarYear();

        int lastYear =
                years.get(years.size() - 1)
                        .getCalendarYear();

        currentNonInvestableAssetProjections = nonInvestableAssetProjectionService
                .project(
                        plan.getNonInvestableAssets(),
                        firstYear,
                        lastYear);
        return currentNonInvestableAssetProjections;
    }

    public RetirementPlan getCurrentPlan() {
        return currentPlan;
    }

    /**
     * Existing UI can continue using this.
     */
    public Projection getCurrentProjection() {

        var taxPreference = settingsService.taxPreference();
        if (restoredProjectionMode) return currentProjection;
        var entry = freshProjectionEntry(taxPreference.enabled());
        if (entry == Entry.INDEPENDENT) {
            // A retained role is still displayable through peekCurrentProjection, even after adoption.
            return currentProjectionDeterministicallyApplicable() ? currentProjection : null;
        }
        if (entry == Entry.UNRESOLVED || !isCurrentPlanReadyForProjection()) return null;
        if (entry == Entry.ESTIMATOR || entry == Entry.ARKANSAS) return currentProjection;
        boolean federalOnly = entry == Entry.FEDERAL;

        if (currentFundingFailure != null) {
            return null;
        }

        if (currentProjection == null) {
            var runPlan = currentPlan;
            long revision = sourcePlanRevision;
            long epoch = projectionEpoch.incrementAndGet();
            var inputs = com.daviddunn.retirementplanner.app.baseline.ProjectionInputs.capture(runPlan);
            String inputDocument = CompleteProjectionSnapshot.freeze(runPlan);
            var frozen = CompleteProjectionSnapshot.restoreInputs(inputDocument);
            var executionPlan = new RetirementPlan(frozen.getHousehold(), frozen.getAccountPortfolio(),
                    frozen.getPlanningAssumptions(), frozen.getRothConversionRequest(), frozen.getNonInvestableAssets());
            executionPlan.setConditionalBenefits(frozen.getConditionalBenefits());
            if (frozen.getFinancialCalculationMode() != null) executionPlan.setFinancialCalculationMode(frozen.getFinancialCalculationMode());
            java.util.UUID ownerIdentity = getAnalysisSessionId();
            // Federal selection and execution share this detached revision. The normal detailed
            // fallback still receives runPlan to preserve its established account identities.
            boolean rothSuccession = !federalOnly && ProjectionEngine.requestsRothSuccession(executionPlan);
            boolean combinedFamilies = !federalOnly && ProjectionEngine.requestsCombinedSpousalFamilies(executionPlan);
            boolean originalRolloverFamily = !federalOnly && ProjectionEngine.requestsOriginalRolloverIraFamily(executionPlan);
            boolean appliedSpousal = !federalOnly && ProjectionEngine.requestsAppliedSpousalIraRmd(executionPlan);
            boolean deathYearIra = !federalOnly && ProjectionEngine.requestsSpousalIraDeathYear(executionPlan);
            boolean postRbd401k = !federalOnly && ProjectionEngine.requestsSpousalPostRbd401k(executionPlan);
            boolean postRbdOwner = !federalOnly && ProjectionEngine.requestsSpousalPostRbd401kOwner(executionPlan);
            var engine = rothSuccession || combinedFamilies || originalRolloverFamily || appliedSpousal
                    ? ProjectionEngine.forAuthorizedSurvivorFunding() : projectionEngine;
            boolean federalTraditionalIra = appliedSpousal && !rothSuccession && !combinedFamilies && !originalRolloverFamily
                    && com.daviddunn.retirementplanner.domain.projection.FederalRetirementIntegration.supportsTaxSources(executionPlan)
                    && engine.federalRetirementDecision(executionPlan).status()
                        == com.daviddunn.retirementplanner.domain.projection.FederalRetirementDecision.Status.FEDERAL_COMPOSITION_SUPPORTED;
            boolean ownerAccessible = (federalOnly || appliedSpousal || originalRolloverFamily || combinedFamilies || rothSuccession)
                    && ProjectionEngine.needsOwnerAccessibleSuccessorPolicy(executionPlan);
            if (ownerAccessible) engine = engine.withOwnerAccessibleSuccessors();
            var frozenIra = federalOnly ? switch (FinancialCapabilityResolution.legacyFederalProfile(
                    executionPlan, taxPreference.enabled(), engine)) {
                case BOUNDED_NIIT -> CompleteProjectionSnapshot.freezeAdvancedBoundedNiit(inputDocument);
                case DESIGNATED_ROTH -> CompleteProjectionSnapshot.freezeAdvancedRothEmployer(inputDocument);
                case SEP_SIMPLE -> CompleteProjectionSnapshot.freezeAdvancedIra(inputDocument, true);
                case PRETAX_EMPLOYER -> CompleteProjectionSnapshot.freezeAdvancedIra(inputDocument, false, true);
                case IRA -> CompleteProjectionSnapshot.freezeAdvancedIra(inputDocument);
                case ORDINARY -> null;
            } : null;
            var outcome = frozenIra != null ? frozenIra.execute()
                    : federalOnly ? engine.projectFederalOnly(executionPlan)
                    : federalTraditionalIra ? engine.projectFederalTraditionalIra(executionPlan)
                    : rothSuccession ? engine.projectSpousalRothEmployerSuccession(executionPlan)
                    : combinedFamilies ? engine.projectCombinedSpousalFamilies(executionPlan)
                    : originalRolloverFamily ? engine.projectOriginalRolloverIraFamily(executionPlan)
                    : com.daviddunn.retirementplanner.domain.roth.RothConversionRequest.usesVersionedExecution(executionPlan.getRothConversionRequest())
                    ? engine.projectNormalWithRothScheduling(executionPlan)
                    : postRbdOwner ? engine.projectSpousalPostRbd401kOwner(executionPlan)
                    : postRbd401k ? engine.projectSpousalPostRbd401k(executionPlan)
                    : deathYearIra ? engine.projectSpousalIraDeathYear(executionPlan)
                    : appliedSpousal ? engine.projectSpousalSuccessorOrdinary(executionPlan)
                    : engine.projectLiveNormalWithoutSpousalTreatment(runPlan);
            CompleteProjectionSnapshot complete = null;
            ProjectionSummary completedSummary = null;
            Projection completedProjection = null;
            com.daviddunn.retirementplanner.ui.charts.ProjectionChartModel completedChart = null;
            if (outcome instanceof ProjectionExecutionResult.Completed done) {
                var projection = done.projection();
                completedProjection = projection;
                completedSummary = projectionSummaryService.summarize(executionPlan, projection);
                var nonInvestable = nonInvestableAssetProjectionService.project(executionPlan.getNonInvestableAssets(), projection.getStartYear(), projection.getEndYear());
                var retained = federalOnly ? RetainedProjectionSnapshot.captureFederalOnly(done)
                        : federalTraditionalIra ? RetainedProjectionSnapshot.captureFederalTraditionalIra(projection)
                        : rothSuccession ? RetainedProjectionSnapshot.captureRothSuccession(done)
                        : combinedFamilies ? RetainedProjectionSnapshot.captureCombinedSpousalFamilies(projection)
                        : originalRolloverFamily ? RetainedProjectionSnapshot.captureOriginalRolloverIraFamily(projection)
                        : postRbdOwner ? RetainedProjectionSnapshot.captureSpousalPostRbd401kOwner(projection)
                        : postRbd401k ? RetainedProjectionSnapshot.captureSpousalPostRbd401k(projection)
                        : deathYearIra ? RetainedProjectionSnapshot.captureSpousalIraDeathYear(projection)
                        : appliedSpousal ? RetainedProjectionSnapshot.captureSpousalSuccessorOrdinary(projection)
                        : RetainedProjectionSnapshot.capture(projection);
                complete = frozenIra != null
                        ? CompleteProjectionSnapshot.captureFrozenAdvancedIra(ownerIdentity, frozenIra, done, java.time.Instant.now())
                        : new CompleteProjectionSnapshot(CompleteProjectionSnapshot.TAXABLE_SURVIVORSHIP_VERSION, java.util.UUID.randomUUID(), ownerIdentity, ownerIdentity, java.time.Instant.now(),
                        inputDocument, CompleteProjectionSnapshot.digest(inputDocument),
                        (federalOnly ? CompleteProjectionSnapshot.federalOnlyStamp(executionPlan, done)
                        : com.daviddunn.retirementplanner.app.projection.SpousalInheritancePlanningEvidence.completed(
                                frozen.getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance(), inputDocument, retained,
                                com.daviddunn.retirementplanner.app.projection.ConditionalBenefitExecutionSemantics.completed(executionPlan,inputDocument,retained,
                                com.daviddunn.retirementplanner.app.projection.PensionSelectionSemantics.PROVENANCE
                                + "Accepted normal projection; retained schema " + retained.schemaVersion() + "; original build version not recorded"
                                + CompleteProjectionSnapshot.rothSchedulingStamp(frozen.getRothConversionRequest(), inputDocument, retained)
                                + CompleteProjectionSnapshot.rothSuccessionStamp(retained)
                                + CompleteProjectionSnapshot.authorizedSurvivorFundingStamp(retained)
                                + (federalTraditionalIra ? CompleteProjectionSnapshot.federalTraditionalIraStamp(executionPlan) : ""))))
                                + (ownerAccessible ? CompleteProjectionSnapshot.OWNER_ACCESSIBLE_SUCCESSOR_STAMP : ""),
                        retained, nonInvestable.stream().map(CompleteProjectionSnapshot.NonInvestableYear::capture).toList(),
                        CompleteProjectionSnapshot.Summary.capture(completedSummary), BreakEvenPlanSummary.from(executionPlan));
                completedChart = complete.chart(); // Validate/detach before publishing any accepted state.
            }
            // Normal projection is synchronous today. The token also rejects reentrant/late work
            // after invalidation, a newer calculation or a plan switch, without another scheduler.
            synchronized (this) {
                var capturedSnapshot = complete;
                var capturedSummary = completedSummary;
                var capturedProjection = completedProjection;
                var capturedChart = completedChart;
                return settingsService.ifTaxPreferenceMatches(taxPreference, () -> {
                if (currentPlan != runPlan || sourcePlanRevision != revision || projectionEpoch.get() != epoch) return currentProjection;
                if (!inputDocument.equals(CompleteProjectionSnapshot.freeze(runPlan))) return currentProjection;
                if (outcome instanceof ProjectionExecutionResult.InsufficientFunds insufficient) {
                    currentFundingFailure = insufficient.fundingFailure();
                    return null; // Never expose a completed-year prefix as a complete projection.
                }
                currentProjectionAssumptions = capturedSnapshot.restoreBreakEvenAssumptions();
                currentDetailsContext = new com.daviddunn.retirementplanner.app.baseline.BaselineDetailsSession.Accepted(
                        inputs, capturedSnapshot.id(), runPlan.getPlanId(), capturedSnapshot.acceptedAt(), revision);
                attachSnapshot(capturedSnapshot);
                currentProjectionSummary = capturedSummary;
                currentNonInvestableAssetProjections = capturedSnapshot.restoreNonInvestable();
                currentDetailsChart = capturedChart;
                currentProjection = capturedProjection;
                return currentProjection;
                }, () -> currentProjection);
            }
        }

        return currentProjection;
    }

    /** Read-only cache lookup; never starts financial work on the JavaFX thread. */
    public Projection peekCurrentProjection() {
        return currentProjection;
    }

    /** Read-only cached failure, cleared with projection invalidation; never starts another projection. */
    public java.util.Optional<FundingFailure> getCurrentFundingFailure() {
        return java.util.Optional.ofNullable(currentFundingFailure);
    }

    public boolean isCurrentPlanReadyForProjection() {

        return ProjectionReadiness.isReady(
                currentPlan);
    }

    public Projection getBaselineProjection() {

        ProjectionBaseline selectedBaseline = currentPlan == null ? null : currentPlan.getBaseline();
        if (cachedBaselineIdentity != selectedBaseline) {
            baselineProjection = null;
            baselineNonInvestableAssetProjections = null;
            baselineProjectionAssumptions = null;
            baselineDetailsInputs = null;
            baselineDetailsChart = null;
            cachedBaselineIdentity = selectedBaseline;
        }

        if (baselineProjection == null
                && currentPlan != null
                && currentPlan.getBaseline() != null) {

            var originalId = selectedBaseline.getProjectionSnapshotId();
            if (originalId != null) {
                var original = currentPlan.getProjectionComponents().get(originalId);
                if (original == null) return null;
                baselineProjection = original.restoreProjection();
                baselineNonInvestableAssetProjections = original.restoreNonInvestable();
                baselineProjectionAssumptions = original.restoreBreakEvenAssumptions();
                baselineDetailsInputs = com.daviddunn.retirementplanner.app.baseline.ProjectionInputs.capture(original.restoreInputs());
                baselineDetailsChart = original.chart();
                return baselineProjection;
            }
            if (!stateLocalIncomeTaxesEnabled()) return null; // No fresh legacy baseline pricing under OFF.
            if (restoredProjectionMode) return null; // Legacy results cannot be recovered by an implicit run.
            if (selectedBaseline.getSnapshot().getPlanningAssumptions().getStateTaxAssumptions().jurisdiction()
                    == com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction.AR) return null;

            var owner = currentPlan;
            var inputs = com.daviddunn.retirementplanner.app.baseline.ProjectionInputs.capture(selectedBaseline.getSnapshot());
            var prepared =
                    baselineProjectionService
                            .projectBaseline(
                                    selectedBaseline);
            if (currentPlan != owner || currentPlan.getBaseline() != selectedBaseline || cachedBaselineIdentity != selectedBaseline) return null;
            baselineProjection = prepared;
            baselineDetailsInputs = inputs;
            baselineProjectionAssumptions = BreakEvenPlanSummary.from(selectedBaseline.getSnapshot());
        }

        return baselineProjection;
    }

    public List<NonInvestableAssetProjection>
    getBaselineNonInvestableAssetProjections() {

        Projection projection = getBaselineProjection();

        if (baselineNonInvestableAssetProjections != null) {
            return baselineNonInvestableAssetProjections;
        }

        if (projection == null) {
            return List.of();
        }

        List<ProjectionYear> years =
                projection.getYears();

        if (years.isEmpty()) {
            return List.of();
        }

        int firstYear =
                years.get(0)
                        .getCalendarYear();

        int lastYear =
                years.get(years.size() - 1)
                        .getCalendarYear();

        baselineNonInvestableAssetProjections =
                nonInvestableAssetProjectionService
                        .project(
                                currentPlan
                                        .getBaseline()
                                        .getSnapshot()
                                        .getNonInvestableAssets(),
                                firstYear,
                                lastYear);

        // Prepare presentation values while the actual source account registry is still available.
        // Failure of optional chart presentation must not change projection/comparison behavior.
        try {
            baselineDetailsChart = com.daviddunn.retirementplanner.ui.charts.ProjectionChartModel.from(projection.getYears(),
                    baselineNonInvestableAssetProjections, baselineProjectionAssumptions,
                    currentPlan.getBaseline().getSnapshot().getAccountPortfolio().getAccounts());
        } catch (RuntimeException unavailableChart) { baselineDetailsChart = null; }

        return baselineNonInvestableAssetProjections;
    }

    private BreakEvenAnalysisResult insightSourceResult;
    private Projection insightCurrentProjection;
    private Projection insightBaselineProjection;
    private ProjectionBaseline insightBaselineIdentity;
    private java.util.function.Supplier<BreakEvenAnalyzer> breakEvenAnalyzerFactory = BreakEvenAnalyzer::new;
    private com.daviddunn.retirementplanner.domain.breakeven.BreakEvenInsight cachedBreakEvenInsight;

    /** Reads only populated result caches. Opening an analysis never projects a plan. */
    public BreakEvenAnalysisResult getCachedBreakEvenAnalysis() {
        if (breakEvenExplicitOnly) return canRequestBreakEven() && currentPlan.getBaseline() == insightBaselineIdentity
                && currentProjection == insightCurrentProjection && baselineProjection == insightBaselineProjection ? insightSourceResult : null;
        return computeBreakEvenAnalysis();
    }

    private BreakEvenAnalysisResult computeBreakEvenAnalysis() {
        var common = currentCommonModeComparison();
        if (common != null) {
            var result = breakEvenAnalyzerFactory.get().analyze(
                    new BreakEvenProjectionSnapshot(common.baseline().getYears(),common.baselineNonInvestable(),common.baselineAssumptions()),
                    new BreakEvenProjectionSnapshot(common.current().getYears(),common.currentNonInvestable(),common.currentAssumptions()));
            insightSourceResult = result; insightCurrentProjection = currentProjection; insightBaselineProjection = baselineProjection;
            insightBaselineIdentity = currentPlan.getBaseline();
            cachedBreakEvenInsight = new com.daviddunn.retirementplanner.domain.breakeven.BreakEvenInsightService()
                    .prepare(result,common.baseline().getYears(),common.current().getYears());
            return result;
        }
        if (currentPlan != null && baselineProjection != null && currentProjection != null && !canRequestBreakEven()) return null;
        if (currentPlan == null || currentPlan.getBaseline() == null
                || cachedBaselineIdentity != currentPlan.getBaseline()
                || baselineProjection == null || currentProjection == null
                || baselineProjectionAssumptions == null || currentProjectionAssumptions == null
                || baselineNonInvestableAssetProjections == null || currentNonInvestableAssetProjections == null) {
            return null;
        }
        var result = breakEvenAnalyzerFactory.get().analyze(
                new BreakEvenProjectionSnapshot((common == null ? baselineProjection : common.baseline()).getYears(),
                        baselineNonInvestableAssetProjections, baselineProjectionAssumptions),
                new BreakEvenProjectionSnapshot((common == null ? currentProjection : common.current()).getYears(),
                        currentNonInvestableAssetProjections, currentProjectionAssumptions));
        insightSourceResult = result;
        insightCurrentProjection = currentProjection;
        insightBaselineProjection = baselineProjection;
        insightBaselineIdentity = currentPlan.getBaseline();
        cachedBreakEvenInsight = new com.daviddunn.retirementplanner.domain.breakeven.BreakEvenInsightService()
                .prepare(result, (common == null ? baselineProjection : common.baseline()).getYears(),
                        (common == null ? currentProjection : common.current()).getYears());
        return result;
    }

    /** Observes the same populated projection caches; never invokes lazy projection getters. */
    public com.daviddunn.retirementplanner.domain.breakeven.BreakEvenInsight prepareBreakEvenInsight(BreakEvenAnalysisResult result) {
        return result == insightSourceResult ? cachedBreakEvenInsight
                : new com.daviddunn.retirementplanner.domain.breakeven.BreakEvenInsightService().prepare(result);
    }

    public ProjectionComparison compareProjections() {

        if (currentPlan == null) {
            throw new IllegalStateException(
                    "No current plan.");
        }

        if (currentPlan.getBaseline() == null) {
            throw new IllegalStateException(
                    "No baseline projection exists.");
        }

        var comparisonOwner = currentPlan;
        var comparisonBaseline = currentPlan.getBaseline();
        var common = currentCommonModeComparison();
        Projection baseline =
                common == null ? getBaselineProjection() : common.baseline();

        // Comparison reads the displayed accepted pair even while the edited plan is stale.
        Projection current = common != null ? common.current()
                : currentPlan.getIndependentTaxPolicy() != null ? peekCurrentProjection() : getCurrentProjection();

        if (baseline == null || current == null) throw new IllegalStateException("A frozen baseline and current projection are required.");
        if (baseline.getYears().getFirst().stateLocalTaxesDisabled() != current.getYears().getFirst().stateLocalTaxesDisabled()) {
            throw new UnsupportedOperationException("Current and Baseline used different state and local tax policies.");
        }
        var comparison = projectionComparisonService.compare(
                baseline,
                common == null ? getBaselineNonInvestableAssetProjections() : common.baselineNonInvestable(),
                current,
                common == null ? getCurrentNonInvestableAssetProjections() : common.currentNonInvestable());
        if (comparisonOwner == currentPlan && comparisonBaseline == currentPlan.getBaseline() && (current == currentProjection || common != null)) {
            detailsComparison = comparison;
            detailsComparisonCurrent = currentProjection;
            detailsComparisonBaseline = comparisonBaseline;
            detailsComparisonOwner = comparisonOwner;
        }
        return comparison;
    }

    /** Cache-only eligibility. Never calculates or compares editable UI drafts. */
    public synchronized boolean canViewBaselineDetails(Projection displayed) {
        if (currentPlan != null && currentPlan.getBaseline() != null && displayed != null && displayed == currentProjection
                && baselineProjection != null && cachedBaselineIdentity == currentPlan.getBaseline()
                && baselineDetailsInputs != null && currentDetailsContext != null
                && com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.completedMode(baselineProjection)
                    != com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.completedMode(displayed)) return true;
        return currentPlan != null && currentPlan.getBaseline() != null && displayed != null
                && currentPlan == detailsComparisonOwner
                && displayed == currentProjection && displayed == detailsComparisonCurrent
                && currentPlan.getBaseline() == detailsComparisonBaseline
                && com.daviddunn.retirementplanner.app.baseline.BaselineDetailsSession.differs(detailsComparison);
    }

    /** A detached, read-only handoff; opening a dialog does not prepare missing financial caches. */
    public synchronized com.daviddunn.retirementplanner.app.baseline.BaselineDetailsSession prepareBaselineDetails(Projection displayed) {
        if (!canViewBaselineDetails(displayed)) return null;
        var baseline = currentPlan.getBaseline();
        var context = currentDetailsContext;
        String status = context == null ? "Current projection inputs: Not recorded. Live plan values are not substituted."
                : (getAcceptedProjectionSnapshot() != null ? currentProjectionDeterministicallyApplicable() : context.sourceRevision() == sourcePlanRevision) ? "Current projection — frozen effective inputs"
                : "Potentially outdated projection — inputs or financial calculation semantics differ. Original frozen results are preserved.";
        if (baselineProjection != null && (baseline.getSnapshot().getFinancialCalculationMode() != null
                || displayed.getYearAt(0).getIncomeSources().stream().anyMatch(s -> s.calculationMode().isPresent())))
            status += " Original Baseline: " + com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.disclosure(baselineProjection.getYearAt(0).getIncomeSources())
                    + " Current result: " + com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.disclosure(displayed.getYearAt(0).getIncomeSources());
        return new com.daviddunn.retirementplanner.app.baseline.BaselineDetailsSession(baseline.getDescription(), baseline.getSavedAt(),
                context == null ? null : context.runId(), context == null ? null : context.planIdentity(), context == null ? null : context.completedAt(),
                displayed.isEmpty() ? "Not recorded" : displayed.getStartYear() + "–" + displayed.getEndYear(), status,
                com.daviddunn.retirementplanner.app.baseline.BaselineParameterComparison.compare(baselineDetailsInputs, context == null ? null : context.inputs()),
                baseline.getProjectionSnapshotId() != null && cachedBaselineIdentity == baseline && baselineProjection != null ? baselineDetailsChart : null);
    }

    public void saveCurrentAsBaseline(
            String description) {

        if (currentPlan == null) {
            throw new IllegalStateException(
                    "No current plan.");
        }

        var accepted = getAcceptedProjectionSnapshot();
        if (accepted == null || currentProjection == null || !accepted.matches(currentPlan) || !accepted.calculationSemanticsCurrent())
            throw new IllegalStateException("Run and accept a projection matching the current inputs before capturing a baseline. No calculation was started.");
        ProjectionBaseline baseline = new ProjectionBaseline(accepted.restoreInputs(), java.time.LocalDateTime.now(), description, accepted.id());

        currentPlan.setBaseline(
                baseline);
        var state = currentPlan.getProjectionState();
        currentPlan.setProjectionState(state.withRoles(state.owner(), state.current(), state.current()));

        baselineProjection = null;
        baselineNonInvestableAssetProjections = null;

        modified = true;
        sourcePlanChanged();
    }

    /**
     * New UI should use this.
     */
    public ProjectionSummary getCurrentProjectionSummary() {

        if (currentProjectionSummary == null) {

            Projection projection =
                    getCurrentProjection();

            if (projection == null) {
                return null;
            }

            // Acceptance already froze the summary from the same detached execution inputs.
            if (currentProjectionSummary != null) return currentProjectionSummary;
            currentProjectionSummary =
                    projectionSummaryService.summarize(
                            currentPlan,
                            projection);
        }

        return currentProjectionSummary;
    }


    public BigDecimal getNonInvestableAssetValue(
            int calendarYear) {

        List<NonInvestableAssetProjection> projections =
                getCurrentNonInvestableAssetProjections();

        return projections.stream()
                .filter(projection ->
                        projection.getCalendarYear()
                                == calendarYear)
                .findFirst()
                .map(NonInvestableAssetProjection::getTotalValue)
                .orElse(BigDecimal.ZERO);
    }


    public void invalidateProjection() {
        projectionChanged();
    }

    /** Synchronous federal Apply keeps the last accepted display if the edited inputs are refused. */
    public Projection recalculateLegacyFederalProjection() {
        var plan = currentPlan;
        var revision = sourcePlanRevision;
        var accepted = getAcceptedProjectionSnapshot();
        var projection = currentProjection;
        var details = currentDetailsContext;
        var chart = currentDetailsChart;
        var summary = currentProjectionSummary;
        var assets = currentNonInvestableAssetProjections;
        var assumptions = currentProjectionAssumptions;
        invalidateProjection();
        try {
            return getCurrentProjection();
        } catch (IllegalArgumentException | IllegalStateException refusal) {
            if (currentPlan == plan && revision == sourcePlanRevision && currentProjection == null
                    && projection != null && accepted != null && accepted == getAcceptedProjectionSnapshot()
                    && details != null && accepted.id().equals(details.runId())) {
                currentDetailsContext = details;
                currentDetailsChart = chart;
                currentProjectionSummary = summary;
                currentNonInvestableAssetProjections = assets;
                currentProjectionAssumptions = assumptions;
                currentProjection = projection;
                restoredProjectionMode = true;
                projectionSnapshotNotice = "Projection refused. Previous results retain their original inputs and tax policy.";
            }
            throw refusal;
        }
    }

    /** Financial applicability is separate from exact configured-document swap eligibility. */
    public boolean currentProjectionDeterministicallyApplicable() {
        var snapshot = getAcceptedProjectionSnapshot();
        return snapshot != null && currentProjection != null && currentProjectionTaxPolicyMatches()
                && snapshot.matchesDeterministicInputs(currentPlan)
                && snapshot.calculationSemanticsCurrent();
    }

    public RetirementPlan newPlan() {

        return newUserPlan(RetirementPlanFactory.createSinglePersonPlan());
    }

    /** User creation boundary only; load, history and generic isolated plans never consult preferences. */
    public RetirementPlan newUserPlan(RetirementPlan plan) {
        plan.initializeNewPlanRothSchedulingDraft();
        if (plan.getIndependentTaxPolicy() == null && plan.getFinancialCalculationMode() == null)
            plan.setFinancialCalculationMode(settingsService.snapshot().getDefaultFinancialCalculationMode());
        return newPlan(plan);
    }

    /** Activates an isolated, completed new-plan draft using the existing New lifecycle. */
    public RetirementPlan newPlan(RetirementPlan plan) {

        java.util.Objects.requireNonNull(plan, "New plan is required.").validateHouseholdReferences();
        currentPlan = plan;
        sourcePlanChanged();

        currentFile = null;
        analysisParameters.bind(currentPlan, currentFile);
        recoveredOriginalPath = null;
        recoveredBackupPath = null;

        modified = false;

        projectionChanged();

        return currentPlan;
    }

    public RetirementPlan open(
            Path file)
            throws IOException {

        if (isPlanFileBusy()) throw new IllegalStateException("A plan file operation is in progress.");

        if (repository instanceof JsonRetirementPlanRepository json) {
            var original = json.originalForBackup(file);
            if (original.isPresent()) {
                openRecoveredPlan(original.orElseThrow());
                return currentPlan;
            }
        }

        currentPlan =
                repository.load(file);
        sourcePlanChanged();
//
//        System.out.println(
//                "Primary Birth Date = "
//                        + currentPlan.getHousehold()
//                        .getPrimaryPerson()
//                        .getBirthDate());
//
//        System.out.println(
//                "Spouse Birth Date = "
//                        + currentPlan.getHousehold()
//                        .getSpouse()
//                        .getBirthDate());

        currentFile =
                file;
        analysisParameters.bind(currentPlan, currentFile);
        recoveredOriginalPath = null;
        recoveredBackupPath = null;
        failedOpenPath = null;

        modified = false;

        applicationSettings.setLastOpenedPlan(
                file.toString());

        saveSettingsQuietly();

        projectionChanged();
        restoreProjectionSnapshots();

        return currentPlan;
    }

    public boolean openLastPlan() {

//        System.out.println(
//                "Opening plan: "
//                        + applicationSettings.getLastOpenedPlan());

        if (!applicationSettings.isAutomaticallyOpenLastPlan()) {
            return false;
        }

        if (!applicationSettings.hasLastOpenedPlan()) {
            return false;
        }
//
//        System.out.println(
//                "Opening plan: "
//                        + applicationSettings.getLastOpenedPlan());

        try {

            open(Path.of(
                    applicationSettings.getLastOpenedPlan()));

//            System.out.println(
//                    "Primary Birth Date = "
//                            + currentPlan.getHousehold()
//                            .getPrimaryPerson()
//                            .getBirthDate());
//
//            System.out.println(
//                    "Spouse Birth Date = "
//                            + currentPlan.getHousehold()
//                            .getSpouse()
//                            .getBirthDate());

            return true;

        } catch (IOException | RuntimeException ex) {
            try {
                failedOpenPath = Path.of(applicationSettings.getLastOpenedPlan());
            } catch (RuntimeException invalidPath) {
                failedOpenPath = null;
            }
            persistenceWarnings.add("The last plan could not be opened. Its original file was preserved. Use Open to select a plan or review an available backup.");
            return false;
        }
    }

    public void save()
            throws IOException {

        if (isPlanFileBusy()) throw new IllegalStateException("A plan file operation is in progress.");

        if (currentFile == null) {

            throw new IllegalStateException(
                    "No file selected.");
        }

        repository.save(
                currentPlan,
                currentFile);
        analysisParameters.saved(currentPlan, currentFile);

        modified = false;
        projectionRolesSaved();

        applicationSettings.setLastOpenedPlan(
                currentFile.toString());

        saveSettingsQuietly();
        collectSaveWarnings();
        analysisBindingChanged();
        if (restoredProjectionMode && currentProjection == null) restoreProjectionSnapshots();
    }

    public void saveAs(
            Path file)
            throws IOException {

        if (isPlanFileBusy()) throw new IllegalStateException("A plan file operation is in progress.");

        if (recoveredBackupPath != null
                && recoveredBackupPath.equals(file.toAbsolutePath().normalize())) {
            throw new IOException("Choose a different filename; the recovery backup must be preserved.");
        }

        String originalId = currentPlan.getPlanId();
        Path identitySource = currentFile != null ? currentFile : recoveredOriginalPath;
        boolean fork = identitySource != null && !identitySource.toAbsolutePath().normalize().equals(file.toAbsolutePath().normalize());
        java.util.UUID proposed = fork || originalId == null ? java.util.UUID.randomUUID() : RetirementPlan.validatedPlanId(originalId);
        if (repository instanceof JsonRetirementPlanRepository json) {
            json.saveWithIdentity(currentPlan, file, proposed);
        } else {
            // Keep alternate repositories/test seams transactional with respect to active identity too.
            var copy = new com.daviddunn.retirementplanner.app.socialsecurity.RetirementPlanScenarioCopyService().copy(currentPlan);
            copy.assignPlanId(proposed);
            repository.save(copy, file);
            currentPlan.assignPlanId(proposed);
        }

        currentFile =
                file;

        analysisParameters.saved(currentPlan, currentFile);

        modified = false;
        projectionRolesSaved();

        applicationSettings.setLastOpenedPlan(
                file.toString());

        recoveredOriginalPath = null;
        recoveredBackupPath = null;
        saveSettingsQuietly();
        collectSaveWarnings();
        if (fork && originalId != null) {
            try {
                var isolated = new com.daviddunn.retirementplanner.app.socialsecurity.RetirementPlanScenarioCopyService().copy(currentPlan);
                snapshotCopy = analysisResults.cloneSnapshots(RetirementPlan.validatedPlanId(originalId), proposed, file, isolated);
            } catch (RuntimeException failure) {
                var warning = "The new plan was saved, but historical analysis copying could not start.";
                persistenceWarnings.add(warning);
                snapshotCopy = java.util.concurrent.CompletableFuture.completedFuture(List.of(warning));
            }
        } else snapshotCopy = java.util.concurrent.CompletableFuture.completedFuture(List.of());
        analysisBindingChanged();
        if (restoredProjectionMode && currentProjection == null) restoreProjectionSnapshots();
    }

    private final com.daviddunn.retirementplanner.application.settings.ApplicationSettingsService settingsService;

    public com.daviddunn.retirementplanner.application.settings.ApplicationSettingsService getSettingsService() {
        return settingsService;
    }

    private void saveSettingsQuietly() {
        try {
            settingsService.recordLastPlan(applicationSettings.getLastOpenedPlan());
            persistenceWarnings.addAll(applicationSettingsRepository.takeWarnings());
        } catch (RuntimeException failure) {
            persistenceWarnings.add("The plan operation succeeded, but application settings could not be saved. The application remains usable.");
        }
    }

    private void collectSaveWarnings() {
        if (repository instanceof JsonRetirementPlanRepository json) {
            persistenceWarnings.addAll(json.takeWarnings());
        }
    }

    public synchronized List<String> takePersistenceWarnings() {
        persistenceWarnings.addAll(analysisResults.takeOperationWarnings());
        var result = List.copyOf(persistenceWarnings);
        persistenceWarnings.clear();
        return result;
    }

    public Path getFailedOpenPath() { return failedOpenPath; }
    public Path getRecoveredOriginalPath() { return recoveredOriginalPath; }
    public Path getRecoveredBackupPath() { return recoveredBackupPath; }

    public boolean hasValidBackup(Path original) {
        if (!(repository instanceof JsonRetirementPlanRepository json)) return false;
        try {
            json.loadBackup(original);
            return true;
        } catch (IOException | RuntimeException unavailable) {
            return false;
        }
    }

    /** Explicit UI-approved recovery. Save must use Save As, never the backup source. */
    public void openRecoveredPlan(Path original) throws IOException {
        if (!(repository instanceof JsonRetirementPlanRepository json)) {
            throw new IOException("Backup recovery is unavailable.");
        }
        var recovered = json.loadBackup(original);
        newPlan(recovered);
        recoveredOriginalPath = original.toAbsolutePath().normalize();
        recoveredBackupPath = json.backupPath(original);
        modified = true;
        restoreProjectionSnapshots();
    }

    public boolean hasCurrentFile() {
        return currentFile != null;
    }

    public Path getCurrentFile() {
        return currentFile;
    }

    public void invalidateTaxConfiguration() {
        projectionChanged(true);
    }

    private void projectionChanged() {
        projectionChanged(false);
    }

    private synchronized void projectionChanged(boolean retainTaxHistory) {
        cancelControlledProjection();
        controlledArkansasProjectionId = null;
        cancelProjectionSwap();
        breakEvenExplicitOnly = false;
        projectionSwapNeedsSave = false;
        // Preserve immutable observations for an already-open historical report, but detach the live pair.
        insightCurrentProjection = null;
        insightBaselineProjection = null;
        insightBaselineIdentity = null;
        projectionEpoch.incrementAndGet();
        var accepted = getAcceptedProjectionSnapshot();
        if (currentPlan != null && (retainTaxHistory || currentPlan.getIndependentTaxPolicy() != null)
                && accepted != null && currentDetailsContext != null && accepted.id().equals(currentDetailsContext.runId())) {
            restoredProjectionMode = false;
            currentFundingFailure = null;
            projectionSnapshotNotice = "Previous accepted projection retained with its original inputs.";
            return;
        }
        if (selectsFreshBasicEstimate() && accepted != null
                && currentDetailsContext != null && accepted.id().equals(currentDetailsContext.runId())) {
            restoredProjectionMode = false;
            currentFundingFailure = null;
            projectionSnapshotNotice = "Previous accepted projection retained. Recalculate for the current Basic inputs.";
            return;
        }
        if (ProjectionEngine.selectsArkansas(currentPlan) && accepted != null && accepted.arkansasHistory()
                && currentDetailsContext != null && accepted.id().equals(currentDetailsContext.runId())) {
            currentFundingFailure = null;
            projectionSnapshotNotice = "Previous Arkansas projection retained. Run a new projection for the current inputs.";
            return;
        }
        restoredProjectionMode = false;
        currentDetailsChart = null;
        projectionSnapshotNotice = "";
        currentProjection = null;
        currentDetailsContext = null;
        detailsComparison = null;
        detailsComparisonCurrent = null;
        detailsComparisonBaseline = null;
        detailsComparisonOwner = null;
        currentFundingFailure = null;
        currentProjectionSummary = null;
        currentProjectionAssumptions = null;
        currentNonInvestableAssetProjections = null;
    }

    public String getCurrentPlanName() {

        if (currentFile == null) {
            return "Untitled";
        }

        return currentFile
                .getFileName()
                .toString();
    }

    public String getCurrentPlanDisplayName() {

        if (currentFile == null) {
            return "Untitled";
        }

        return currentFile.getFileName().toString();
    }


    public BigDecimal getBaselineNonInvestableAssetValue(
            int calendarYear) {

        if (currentPlan == null
                || currentPlan.getBaseline() == null) {

            return null;
        }

        List<NonInvestableAssetProjection> projections =
                getBaselineNonInvestableAssetProjections();

        return projections.stream()
                .filter(projection ->
                        projection.getCalendarYear()
                                == calendarYear)
                .findFirst()
                .map(
                        NonInvestableAssetProjection::
                                getTotalValue)
                .orElse(null);
    }


    /** Configuration-only edits must leave accepted projection and analysis revisions intact. */
    public synchronized void applyBasicStateTaxEstimatorAssumptions(RetirementPlan owner,
            com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions assumptions) {
        java.util.Objects.requireNonNull(assumptions);
        if (owner != currentPlan || planFileBusy || swapPreparing || isArkansasProjectionRunning()) {
            throw new IllegalStateException("Finish the active plan operation before applying estimator assumptions.");
        }
        if ((!TaxPolicyResolution.independentEstimator(owner)
                && com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy.resolved(owner)
                != com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode.BASIC)
                || assumptions.jurisdiction() != owner.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction()) {
            throw new IllegalStateException("Review estimator assumptions for the active plan and its saved residence.");
        }
        if (!assumptions.equals(owner.getBasicStateTaxEstimatorAssumptions())) {
            owner.setBasicStateTaxEstimatorAssumptions(assumptions);
            modified = true;
        }
    }

    public void markModified() {

        modified = true;
        sourcePlanChanged();
    }

    public boolean isModified() {

        return modified;
    }



}
