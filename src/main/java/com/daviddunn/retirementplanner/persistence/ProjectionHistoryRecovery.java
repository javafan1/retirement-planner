package com.daviddunn.retirementplanner.persistence;

import com.daviddunn.retirementplanner.app.projection.AnalyzerAssociation;
import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.ProjectionRoleManifest;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;
import com.fasterxml.jackson.databind.exc.ValueInstantiationException;

import java.io.IOException;
import java.util.*;
import java.util.stream.Collectors;

/** A review of one failed save. Only the detached copy may be filtered after consent. */
public final class ProjectionHistoryRecovery {
    private final ProjectionRoleManifest original;
    private final ProjectionRoleManifest retained;
    private final Set<UUID> rejected;
    private final List<AnalyzerAssociation> dependent;

    private ProjectionHistoryRecovery(ProjectionRoleManifest original, Set<UUID> rejected) {
        this.original = original;
        this.rejected = Set.copyOf(rejected);
        dependent = original.associations().stream()
                .filter(link -> rejected.stream().anyMatch(link::references)).toList();
        var kept = original.associations().stream().filter(link -> !dependent.contains(link)).toList();
        var pins = original.pinnedProjections().stream()
                .filter(pin -> kept.stream().anyMatch(link -> link.references(pin.id()))).toList();
        retained = new ProjectionRoleManifest(kept.isEmpty() ? 1 : 2, original.owner(), original.current(),
                excludesBaseline() ? null : original.baseline(), kept, pins);
    }

    public boolean excludesBaseline() {
        return original.baseline() != null && rejected.contains(original.baseline().id());
    }

    public int excludedPinCount() {
        return original.pinnedProjections().size() - retained.pinnedProjections().size();
    }

    public int rejectedCount() { return rejected.size(); }
    public List<AnalyzerAssociation> dependentAssociations() { return dependent; }
    public Set<UUID> excludedRuns() {
        return dependent.stream().map(AnalyzerAssociation::runId).collect(Collectors.toUnmodifiableSet());
    }

    /** Verify the actual source again. A diagnostic string alone cannot authorize an exclusion. */
    public static ProjectionHistoryRecovery inspect(RetirementPlan copy) throws IOException {
        var state = Objects.requireNonNull(copy.getProjectionState());
        var source = Objects.requireNonNull(copy.getProjectionComponentSource());
        var current = copy.getProjectionComponents().get(state.current().id());
        if (current == null || !current.owner().equals(state.owner()) || !current.matches(copy)
                || !current.id().equals(state.current().id()) || !state.owner().toString().equals(copy.getPlanId())) {
            throw new IOException("A validated Current matching the editable plan is required.");
        }
        var store = new ProjectionSnapshotComponents();
        current.restoreProjection();
        if (!state.current().digest().equals("0".repeat(64))
                && !current.equals(store.read(source, state.owner(), state.current()))) {
            throw new IOException("Saved Current differs from the accepted result.");
        }
        var candidates = new LinkedHashSet<>(state.pinnedProjections());
        if (state.baseline() != null) {
            if (copy.getBaseline() == null || !state.baseline().id().equals(copy.getBaseline().getProjectionSnapshotId())) {
                throw new IOException("The saved Baseline binding is inconsistent.");
            }
            candidates.add(state.baseline());
        }
        candidates.remove(state.current());
        var rejected = new LinkedHashSet<UUID>();
        for (var ref : candidates) {
            if (ref.digest().equals("0".repeat(64))) continue; // Pending results undergo ordinary Save validation.
            try {
                store.read(source, state.owner(), ref);
            } catch (ValueInstantiationException failure) {
                if (!(failure.getCause() instanceof CompleteProjectionSnapshot.FederalMedicareMismatch)) throw failure;
                var node = new AnalysisSnapshotCodec().rejectedProjectionDocument(
                        store.verifiedProjectionBytes(source, state.owner(), ref));
                if (node.path("version").asInt() != CompleteProjectionSnapshot.TAXABLE_SURVIVORSHIP_VERSION
                        || node.at("/annual/schemaVersion").asInt() != RetainedProjectionSnapshot.FEDERAL_ONLY_SCHEMA
                        || !node.path("provenance").asText().startsWith("federal-only=" + ProjectionEngine.FEDERAL_ONLY_POLICY + "/")
                        || !ref.id().toString().equals(node.path("id").asText())
                        || !state.owner().toString().equals(node.path("owner").asText())
                        || ref.equals(state.baseline()) && !CompleteProjectionSnapshot.freeze(copy.getBaseline().getSnapshot())
                                .equals(node.path("inputsDocument").asText())
                        || state.associations().stream().anyMatch(link -> link.projectionId().equals(ref.id())
                                && !link.projectionInputDigest().equals(node.path("inputDigest").asText()))) {
                    throw failure;
                }
                rejected.add(ref.id());
            }
        }
        if (rejected.isEmpty()) throw new IOException("No eligible historical projection was rejected.");
        var review = new ProjectionHistoryRecovery(state, rejected);
        for (var link : review.dependent) {
            store.verifyAnalyzer(source, link, copy.getPendingAnalyzerAssociations().get(link.runId()),
                    copy.getAssociatedAnalyzerResults().get(link.runId()));
        }
        return review;
    }

    void applyToCopy(RetirementPlan copy) throws IOException {
        if (copy.getProjectionState() != original || !inspect(copy).rejected.equals(rejected)) {
            throw new IOException("Projection history changed after review.");
        }
        if (excludesBaseline()) copy.setBaseline(null);
        copy.setProjectionState(retained);
        // The existing writer materializes only retained references, then clears pending maps.
    }
}
