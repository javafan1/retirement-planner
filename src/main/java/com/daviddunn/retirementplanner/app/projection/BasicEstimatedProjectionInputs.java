package com.daviddunn.retirementplanner.app.projection;

import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.projection.Projection;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;
import com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.BasicStateTaxEstimator;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.StreamReadConstraints;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.util.Objects;

/** Frozen input identity exclusively for estimated Basic state taxes. */
public record BasicEstimatedProjectionInputs(String policy, String planDocument,
        BasicStateTaxEstimatorAssumptions assumptions, BasicEstimatedGovernmentRules governmentRules) {
    private static final int MAX_DOCUMENT = 512_000;
    private static final JsonMapper JSON = JsonMapper.builder(JsonFactory.builder()
            .streamReadConstraints(StreamReadConstraints.builder().maxDocumentLength(MAX_DOCUMENT)
                    .maxStringLength(256_000).maxNestingDepth(16).maxNumberLength(4096).build())
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build())
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS).build();

    public BasicEstimatedProjectionInputs {
        if (!BasicStateTaxEstimator.POLICY.equals(policy) || governmentRules == null || assumptions == null
                || assumptions.review() != BasicStateTaxEstimatorAssumptions.Review.ACCEPTED
                || planDocument == null || planDocument.length() > 256_000) {
            throw new IllegalArgumentException("Invalid frozen Basic estimated projection inputs.");
        }
        var plan = CompleteProjectionSnapshot.restoreInputs(planDocument);
        if (plan.getFinancialCalculationMode() != FinancialCalculationMode.BASIC
                || plan.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction() != assumptions.jurisdiction()
                || !CompleteProjectionSnapshot.freeze(plan).equals(planDocument)) {
            throw new IllegalArgumentException("Basic estimated inputs require the canonical frozen plan and matching residence.");
        }
    }

    public static BasicEstimatedProjectionInputs freeze(RetirementPlan plan) {
        return freeze(plan, BasicEstimatedGovernmentRules.captureBundled());
    }

    public static BasicEstimatedProjectionInputs freeze(RetirementPlan plan, BasicEstimatedGovernmentRules rules) {
        return new BasicEstimatedProjectionInputs(BasicStateTaxEstimator.POLICY,
                CompleteProjectionSnapshot.freeze(plan), plan.getBasicStateTaxEstimatorAssumptions(), rules);
    }

    public String digest() {
        return CompleteProjectionSnapshot.digest(document());
    }

    public String document() {
        try {
            var document = JSON.writeValueAsString(this);
            if (document.length() > MAX_DOCUMENT) throw new IllegalArgumentException("Frozen Basic inputs are oversized.");
            return document;
        } catch (com.fasterxml.jackson.core.JsonProcessingException failure) {
            throw new IllegalArgumentException("Cannot digest frozen Basic estimated inputs.", failure);
        }
    }

    public static BasicEstimatedProjectionInputs restore(String document, String expectedDigest) {
        if (document == null || document.length() > MAX_DOCUMENT
                || !CompleteProjectionSnapshot.digest(document).equals(expectedDigest)) {
            throw new IllegalArgumentException("Frozen Basic projected inputs digest mismatch.");
        }
        try {
            var restored = JSON.readValue(document, BasicEstimatedProjectionInputs.class);
            if (restored == null || !restored.document().equals(document)) {
                throw new IllegalArgumentException("Frozen Basic projected inputs are not canonical.");
            }
            return restored;
        } catch (com.fasterxml.jackson.core.JsonProcessingException failure) {
            throw new IllegalArgumentException("Invalid frozen Basic projected inputs.", failure);
        }
    }

    /** Direct deterministic evidence run. The complete estimated history publication gate remains closed. */
    public ProjectionExecutionResult executeRulesEvidence() {
        return ProjectionEngine.projectBasicRulesEvidence(executionPlan(), governmentRules);
    }

    public RetirementPlan executionPlan() {
        var plan = CompleteProjectionSnapshot.executionPlan(CompleteProjectionSnapshot.restoreInputs(planDocument));
        plan.setBasicStateTaxEstimatorAssumptions(assumptions);
        return plan;
    }

    public ProjectionExecutionResult execute() {
        return ProjectionEngine.projectBasicEstimated(executionPlan(), governmentRules);
    }

    /** Typed evidence replay only. Complete accepted history still requires a certified live replay producer. */
    public Projection replayRetained(RetainedProjectionSnapshot annual) {
        Objects.requireNonNull(annual);
        var plan = CompleteProjectionSnapshot.restoreInputs(planDocument);
        var planning = plan.getPlanningAssumptions();
        int startYear = planning.getProjectionStartDate().getYear();
        BigDecimal inflation = planning.getEconomicAssumptions().getGeneralInflationRate();
        if (annual.schemaVersion() != RetainedProjectionSnapshot.BASIC_ESTIMATED_SCHEMA
                || annual.years().getFirst().year() != startYear) {
            throw new IllegalArgumentException("Retained result does not use this Basic estimated input policy.");
        }
        int expectedYear = startYear;
        for (var year : annual.years()) {
            var evidence = year.basicEstimate();
            if (year.year() != expectedYear++ || !evidence.estimate().assumptions().equals(assumptions)
                    || evidence.context().projectionStartYear() != startYear
                    || !evidence.context().generalInflation().equals(inflation)) {
                throw new IllegalArgumentException("Retained Basic evidence differs from its frozen inputs.");
            }
        }
        annual.requireBasicEstimatedAccounts(plan.getAccountPortfolio().getAccounts());
        return annual.restoreProjection();
    }
}
