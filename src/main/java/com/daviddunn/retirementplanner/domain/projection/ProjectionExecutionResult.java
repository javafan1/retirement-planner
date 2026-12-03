package com.daviddunn.retirementplanner.domain.projection;

import java.util.List;
import java.util.Objects;

/**
 * Immutable completed-year list; no fabricated failing year. Account metadata retains
 * ordinary ProjectionYear reference semantics. Monte Carlo retains only scalar values.
 */
public sealed interface ProjectionExecutionResult {

    enum Status {
        COMPLETED,
        INSUFFICIENT_FUNDS
    }

    Status status();

    List<ProjectionYear> completedYears();

    /** Internal B1 provenance. Persisting an OFF graph requires its own replay contract. */
    record FederalOnlyEvidence(String executionPolicy,
            com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode configuredMode,
            boolean modelsNiit, FederalRetirementDecision retirementDecision) {
        public com.daviddunn.retirementplanner.domain.tax.StateLocalTaxPolicy stateLocalTaxPolicy() {
            return com.daviddunn.retirementplanner.domain.tax.StateLocalTaxPolicy.DISABLED;
        }
    }

    record Completed(List<ProjectionYear> completedYears, RothSuccessionExecutionEvidence rothSuccession,
            FederalOnlyEvidence federalOnly)
            implements ProjectionExecutionResult {

        public Completed(List<ProjectionYear> completedYears) {
            this(completedYears, null, null);
        }

        public Completed(List<ProjectionYear> completedYears, RothSuccessionExecutionEvidence rothSuccession) {
            this(completedYears, rothSuccession, null);
        }

        public Completed {
            completedYears = List.copyOf(completedYears);
        }

        @Override
        public Status status() {
            return Status.COMPLETED;
        }

        public Projection projection() {
            var result = new Projection();
            completedYears.forEach(result::addYear);
            return result;
        }
    }

    record InsufficientFunds(
            List<ProjectionYear> completedYears,
            FundingFailure fundingFailure) implements ProjectionExecutionResult {

        public InsufficientFunds {
            completedYears = List.copyOf(completedYears);
            Objects.requireNonNull(fundingFailure);
        }

        @Override
        public Status status() {
            return Status.INSUFFICIENT_FUNDS;
        }
    }
}
