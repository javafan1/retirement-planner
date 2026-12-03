package com.daviddunn.retirementplanner.domain.projection;

import java.util.Objects;

final class ProjectionYearCalculation {

    private final ProjectionYear projectionYear;
    private final ProjectedPortfolio endingPortfolio;
    private final boolean positiveMandatoryRmd;
    private final java.util.Set<com.daviddunn.retirementplanner.domain.model.AccountOwnership> ownerIraRmdEvents;

    ProjectionYearCalculation(
            ProjectionYear projectionYear,
            ProjectedPortfolio endingPortfolio, boolean positiveMandatoryRmd,
            java.util.Set<com.daviddunn.retirementplanner.domain.model.AccountOwnership> ownerIraRmdEvents) {
        this.ownerIraRmdEvents = java.util.Set.copyOf(ownerIraRmdEvents);
        this.positiveMandatoryRmd = positiveMandatoryRmd;

        this.projectionYear =
                Objects.requireNonNull(
                        projectionYear,
                        "Projection year is required.");

        this.endingPortfolio =
                Objects.requireNonNull(
                        endingPortfolio,
                        "Ending projected portfolio is required.");
    }

    ProjectionYear getProjectionYear() {
        return projectionYear;
    }

    boolean positiveMandatoryRmd() { return positiveMandatoryRmd; }

    java.util.Set<com.daviddunn.retirementplanner.domain.model.AccountOwnership> ownerIraRmdEvents() {
        return ownerIraRmdEvents;
    }

    ProjectedPortfolio getEndingPortfolio() {
        return endingPortfolio;
    }
}