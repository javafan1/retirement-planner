package com.daviddunn.retirementplanner.persistence;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.io.IOException;
import java.nio.file.Path;
import java.time.Instant;
import java.util.UUID;
import java.util.function.Consumer;

import static org.junit.jupiter.api.Assertions.*;

class DetailedRetirementEvidenceTest {
    private final AnalysisSnapshotCodec codec = new AnalysisSnapshotCodec();

    @ParameterizedTest
    @ValueSource(strings = {"scheduledOwner", "scheduledBen", "reportedOwner", "reportedBen", "all18Owner", "all18Ben", "product-SEP_IRA-PRIMARY",
            "couplePrimaryDiesYoung", "couplePrimaryDiesRmd", "couplePrimaryDiesRmdBen",
            "coupleSpouseDiesRmdBen", "coupleSpouseDiesRmdPost",
            "couplePrimaryDiesPension", "couplePrimaryDiesPensionSurv", "coupleSpouseDiesBothPensionSurv",
            "couplePrimaryDiesCondLife", "couplePrimaryDiesBroker"})
    void v4RejectsChangedOrIncompleteEvidence(String profile, @TempDir Path directory) throws Exception {
        var plan = CompatibilityFixtures.planForResults(directory, "I05-MI-" + profile);
        var frozen = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(CompleteProjectionSnapshot.freeze(plan),
                BasicEstimatedGovernmentRules.captureBundled(), null);
        var done = assertInstanceOf(ProjectionExecutionResult.Completed.class, frozen.execute());
        var saved = CompleteProjectionSnapshot.captureIndependentTaxPolicy(UUID.randomUUID(), frozen, done, Instant.now());
        var encoded = codec.encodeProjectionDocument(saved);
        var document = (ObjectNode) codec.rejectedProjectionDocument(encoded.bytes());
        assertEquals(saved.annual(), codec.decodeDocument(codec.encodeProjectionDocument(document).bytes(),
                CompleteProjectionSnapshot.class).annual());

        reject(document, a -> ((ObjectNode) a.at("/years/0/state")).put("incomeTax", 99));
        reject(document, a -> ((ObjectNode) a.at("/years/0")).remove("state"));
        reject(document, a -> ((ObjectNode) a.at("/years/0")).remove("medicare"));
        reject(document, a -> ((ObjectNode) a.at("/years/0/balances/0")).put("endingBalance", 0));
        reject(document, a -> ((ObjectNode) a.at("/years/0/sources/0")).put("niit", 0));
        reject(document, a -> a.put("schemaVersion", 20));
        if (profile.startsWith("scheduled")) {
            reject(document, a -> a.put("schemaVersion", 8));
            reject(document, a -> ((ObjectNode) a.at("/accounts/0/openingRmd")).put("priorBalance", 1));
            for (var field : java.util.List.of("requestedRoth", "roth", "spouseRoth", "primaryRoth", "rmdDuring",
                    "rmdBefore", "taxFunding", "retainedEnding")) {
                reject(document, a -> ((ObjectNode) a.at("/years/0")).put(field, 1));
            }
            reject(document, a -> ((ObjectNode) a.at("/years/0/sources/0")).remove("successorRmdTreatment"));
            reject(document, a -> ((ObjectNode) a.at("/years/0/sources/1")).put("owner", "PRIMARY"));
            reject(document, a -> ((ObjectNode) a.at("/years/0/sources/1/account")).put("account", 0));
            reject(document, a -> ((ObjectNode) a.at("/years/0/sources/1/destination")).put("account", 2));
            reject(document, a -> ((ArrayNode) a.at("/years/0/sources")).remove(1));
            reject(document, a -> ((ObjectNode) a.at("/years/0/state/michigan/decisions/0"))
                    .put("qualification", "QUALIFYING"));
            if (profile.endsWith("Ben")) {
                reject(document, a -> a.remove("beneficiaryIraObligations"));
                reject(document, a -> ((ObjectNode) a.at("/beneficiaryIraObligations/0")).put("divisor", 1));
            }
        } else if (profile.contains("Pension") || profile.contains("CondLife") || profile.contains("Broker")) {
            reject(document, a -> a.put("schemaVersion", 9));
            reject(document, a -> a.put("schemaVersion", 22));
            reject(document, a -> ((ObjectNode) a.at("/years/2")).put("taxFunding", 1));
            reject(document, a -> ((ObjectNode) a.at("/years/1")).put("retainedEnding", 1));
            if (profile.contains("Pension")) {
                reject(document, a -> ((ObjectNode) a.at("/years/0/sources/1/pension")).put("monthly", 1));
                reject(document, a -> ((ObjectNode) a.at("/years/0/state/michigan/decisions/1"))
                        .put("qualification", "QUALIFYING"));
                if (profile.endsWith("Surv")) {
                    reject(document, a -> ((ObjectNode) a.at("/years/1/sources").get(
                            a.at("/years/1/sources").size() - 1)).put("owner", profile.contains("Both") ? "SPOUSE" : "PRIMARY"));
                    reject(document, a -> ((ArrayNode) a.at("/years/1/sources")).remove(a.at("/years/1/sources").size() - 1));
                }
            } else if (profile.contains("CondLife")) {
                reject(document, a -> ((ObjectNode) a.at("/years/1/sources/1/conditionalBenefit")).put("excluded", 0));
                reject(document, a -> ((ObjectNode) a.at("/years/1/sources/1")).put("taxable", 10000));
                reject(document, a -> ((ArrayNode) a.at("/years/1/sources")).add(a.at("/years/1/sources/1").deepCopy()));
            } else {
                reject(document, a -> ((ObjectNode) a.at("/years/1/sources/0")).put("taxable", 0));
                reject(document, a -> ((ObjectNode) a.at("/years/1/sources/0")).put("owner", "JOINT"));
                reject(document, a -> ((ObjectNode) a.at("/years/3/sources/2")).put("purpose", "CASH_FLOW"));
            }
        } else if (profile.startsWith("couple")) {
            boolean young = profile.endsWith("Young");
            reject(document, a -> a.put("schemaVersion", young ? 9 : 8));
            reject(document, a -> a.put("schemaVersion", 22));
            reject(document, a -> ((ObjectNode) a.at("/years/1/balances/0")).put("endingBalance", 1));
            reject(document, a -> ((ObjectNode) a.at("/years/2/sources/0"))
                    .put("owner", profile.contains("PrimaryDies") ? "PRIMARY" : "SPOUSE"));
            if (young) {
                reject(document, a -> ((ObjectNode) a.at("/years/2/sources/1")).remove("successorOrdinaryTreatment"));
                reject(document, a -> ((ObjectNode) a.at("/years/2")).put("taxFunding", 0));
                reject(document, a -> ((ObjectNode) a.at("/years/2/state/michigan/decisions/0"))
                        .put("qualification", "QUALIFYING"));
            } else {
                reject(document, a -> ((ObjectNode) a.at("/years/2")).put("rmdDuring", 1));
                if (profile.endsWith("Ben")) {
                    reject(document, a -> a.remove("beneficiaryIraObligations"));
                    for (var field : java.util.List.of("firstDistributionYear", "divisor", "priorBalance", "requiredAmount")) {
                        reject(document, a -> ((ObjectNode) a.at("/beneficiaryIraObligations/0")).put(field, 1));
                    }
                }
            }
        } else if (profile.startsWith("reported")) {
            reject(document, a -> ((ObjectNode) a.at("/years/4/sources/0")).put("owner", "SPOUSE"));
            reject(document, a -> a.put("schemaVersion", 1));
            if (profile.endsWith("Ben")) reject(document, a -> a.remove("beneficiaryIraObligations"));
        } else if (profile.startsWith("all18")) {
            reject(document, a -> a.remove("rothSuccession"));
            reject(document, a -> ((ObjectNode) a.at("/rothSuccession/transfers/0")).put("amount", 1));
            reject(document, a -> ((ObjectNode) a.at("/rothSuccession/transfers/0/authorization"))
                    .put("destinationId", UUID.randomUUID().toString()));
            reject(document, a -> ((ObjectNode) a.at("/rothSuccession/transfers/0/destination")).put("account", 0));
            reject(document, a -> ((ArrayNode) a.get("beneficiary401kObligations")).remove(1));
            reject(document, a -> ((ObjectNode) a.at("/beneficiary401kObligations/0")).put("divisor", 1));
            if (profile.endsWith("Owner")) reject(document, a -> a.remove("spousal401kRollovers"));
            reject(document, a -> ((ObjectNode) a.at("/years/0/state/michigan/decisions/0"))
                    .put("qualification", "QUALIFYING"));
        } else {
            reject(document, a -> ((ObjectNode) a.at("/accounts/0")).put("type", "SIMPLE_IRA"));
            reject(document, a -> ((ObjectNode) a.at("/years/0")).put("taxFunding", 0));
        }
    }

    private void reject(ObjectNode document, Consumer<ObjectNode> mutation) throws IOException {
        var altered = document.deepCopy();
        mutation.accept((ObjectNode) altered.required("annual"));
        assertNotEquals(document, altered);
        var bytes = codec.encodeProjectionDocument(altered).bytes();
        assertThrows(IOException.class, () -> codec.decodeDocument(bytes, CompleteProjectionSnapshot.class));
    }
}
