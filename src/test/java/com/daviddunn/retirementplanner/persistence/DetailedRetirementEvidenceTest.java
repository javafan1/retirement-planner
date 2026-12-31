package com.daviddunn.retirementplanner.persistence;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult;
import com.daviddunn.retirementplanner.domain.projection.RothSuccessionExecutionEvidence;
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
    @ValueSource(strings = {
            "couplePrimaryDiesCondDate", "couplePrimaryDiesCondDeath", "coupleSpouseDiesCondDeathLump",
            "couplePrimaryDiesFullSchedOwner", "coupleSpouseDiesFullSchedBen",
            "couplePrimaryDiesRmdConvertSched", "couplePrimaryDiesRmdConvertSchedBen",
            "coupleSpouseDiesRmdConvertSched", "coupleSpouseDiesRmdConvertSchedBen",
            "couplePrimaryDiesFullNoBenefitNoPenSchedOwner", "couplePrimaryDiesFullNoBenefitSchedOwner",
            "coupleSpouseDiesFullNoBenefitNoPenSchedBen", "coupleSpouseDiesFullNoBenefitSchedBen",
            "scheduledOwner", "scheduledBen", "reportedOwner", "reportedBen", "all18Owner", "all18Ben", "product-SEP_IRA-PRIMARY",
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
        if (saved.annual().schemaVersion() == 22) {
            assertThrows(IllegalArgumentException.class, saved.annual()::restoreProjection);
            reject(document, a -> ((ObjectNode) a.at("/years/1/state")).put("method", "EFFECTIVE_RATE_OVERRIDE"));
            reject(document, a -> ((ObjectNode) a.at("/years/1")).putObject("basicEstimate"));
        }
        boolean taxableBenefit = profile.contains("CondDate") || profile.contains("CondDeath") || profile.contains("FullSched");
        if (taxableBenefit) {
            int year = profile.contains("CondDate") ? 0 : 1;
            var sources = saved.annual().years().get(year).sources();
            var payment = sources.stream().filter(s -> s.conditionalBenefit() != null).findFirst().orElseThrow();
            var list = "/years/" + year + "/sources";
            var source = list + "/" + sources.indexOf(payment);
            var receipt = source + "/conditionalBenefit";
            reject(document, a -> ((ObjectNode) a.at(receipt)).put("recipient",
                    payment.owner().name().equals("PRIMARY") ? "SPOUSE" : "PRIMARY"));
            reject(document, a -> ((ObjectNode) a.at(receipt)).put("eventDate", "2025-01-01"));
            reject(document, a -> ((ObjectNode) a.at(receipt)).put("taxCharacter",
                    "QUALIFIED_LIFE_INSURANCE_DEATH_PRINCIPAL_EXCLUDED"));
            reject(document, a -> ((ArrayNode) a.at(list)).add(a.at(source).deepCopy()));
            reject(document, a -> ((ObjectNode) a.at("/years/0/state")).put("jurisdiction", "FL"));
        }
        if (profile.contains("Sched")) {
            reject(document, a -> a.put("schemaVersion", 9));
            reject(document, a -> a.remove("rothSuccession"));
            reject(document, a -> ((ObjectNode) a.get("rothSuccession"))
                    .put("policy", RothSuccessionExecutionEvidence.EMPLOYER_SUCCESSION));
            reject(document, a -> ((ObjectNode) a.get("rothSuccession")).put("traditionalPolicy", "NONE"));
            reject(document, a -> ((ArrayNode) a.at("/rothSuccession/ownAccounts")).removeAll());
            reject(document, a -> ((ArrayNode) a.at("/rothSuccession/ownAccounts"))
                    .add(a.at("/rothSuccession/ownAccounts/0").deepCopy()));
            reject(document, a -> ((ObjectNode) a.at("/rothSuccession/ownAccounts/0/source")).put("account", 0));
            reject(document, a -> ((ObjectNode) a.at("/rothSuccession/ownAccounts/0")).put("originalOwner", "JOINT"));
            reject(document, a -> ((ObjectNode) a.at("/rothSuccession/ownAccounts/0")).put("survivor", "JOINT"));
            reject(document, a -> ((ObjectNode) a.at("/rothSuccession/ownAccounts/0")).put("openingPrincipal", 49999));
            reject(document, a -> ((ObjectNode) a.at("/rothSuccession/ownAccounts/0")).put("modeledDeathYear", 2034));
            reject(document, a -> ((ObjectNode) a.at("/rothSuccession/ownAccounts/0")).put("effectiveDate", "2035-01-01"));
            reject(document, a -> {
                var accounts = (ArrayNode) a.required("accounts");
                accounts.insert(0, accounts.remove(1));
            });
            reject(document, a -> a.putArray("beneficiary401kObligations"));
            reject(document, a -> a.putArray("spousal401kRollovers"));
            reject(document, a -> ((ObjectNode) a.at("/accounts/0")).put("type", "TRADITIONAL_401K"));
            reject(document, a -> ((ObjectNode) a.at("/years/2/state")).put("jurisdiction", "FL"));
            reject(document, a -> ((ObjectNode) a.at("/years/2/state")).put("status", "UNAVAILABLE"));
            reject(document, a -> ((ObjectNode) a.at("/years/2")).put("year", 2035));
            reject(document, a -> ((ObjectNode) a.at("/years/2/sources/0")).put("calculationMode", "BASIC"));
            for (var field : java.util.List.of("requestedRoth", "roth", "spouseRoth", "primaryRoth", "rmdDuring",
                    "rmdBefore", "taxFunding", "retainedEnding", "federalTax", "stateTax")) {
                reject(document, a -> ((ObjectNode) a.at("/years/1")).put(field, 1));
            }
            reject(document, a -> ((ObjectNode) a.at("/years/1/settlement")).put("incomeTaxes", 1));
            reject(document, a -> ((ObjectNode) a.at("/years/1/medicare")).put("participants", 2));
            reject(document, a -> {
                var sources = (ArrayNode) a.at("/years/1/sources");
                sources.insert(0, sources.remove(1));
            });
            var rows = saved.annual().years().get(1).sources();
            int conversion = rows.indexOf(rows.stream().filter(s -> s.destination() != null).findFirst().orElseThrow());
            String receipt = "/years/1/sources/" + conversion;
            reject(document, a -> ((ArrayNode) a.at("/years/1/sources")).remove(conversion));
            reject(document, a -> ((ObjectNode) a.at(receipt)).put("owner", "JOINT"));
            reject(document, a -> ((ObjectNode) a.at(receipt + "/account")).put("account", profile.contains("PrimaryDies") ? 0 : 1));
            reject(document, a -> ((ObjectNode) a.at(receipt + "/destination")).put("account",
                    saved.annual().rothSuccession().ownAccounts().getFirst().source().account()));
            if (profile.endsWith("Ben")) {
                reject(document, a -> a.remove("beneficiaryIraObligations"));
                for (var field : java.util.List.of("firstDistributionYear", "divisor", "priorBalance", "requiredAmount")) {
                    reject(document, a -> ((ObjectNode) a.at("/beneficiaryIraObligations/0")).put(field, 1));
                }
            }
            if (profile.contains("Full")) {
                reject(document, a -> ((ObjectNode) a.at("/years/1/socialSecurity")).put("householdBenefit", 1));
                for (int position : new int[]{2, 3}) {
                    reject(document, a -> ((ObjectNode) a.at("/years/1/balances/" + position)).remove("taxableSuccession"));
                    reject(document, a -> ((ObjectNode) a.at("/years/1/balances/" + position)).put("endingBalance", 1));
                }
                if (profile.contains("NoPen")) {
                    reject(document, a -> ((ObjectNode) a.at("/years/0/sources/2/account")).put("account", 2));
                } else {
                    reject(document, a -> ((ObjectNode) a.at("/years/1/sources/3/pension")).put("survivor", 1));
                    reject(document, a -> ((ObjectNode) a.at("/years/1/sources/3")).put("owner", "JOINT"));
                    reject(document, a -> ((ObjectNode) a.at("/years/1/state/michigan/decisions/2"))
                            .put("qualification", "QUALIFYING"));
                }
            }
        } else if (profile.startsWith("scheduled")) {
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
        } else if (profile.contains("Pension") || profile.contains("Cond") || profile.contains("Broker")) {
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
            } else if (taxableBenefit) {
                reject(document, a -> ((ObjectNode) a.at("/years/1/sources/0")).put("owner", "JOINT"));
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
            reject(document, a -> ((ObjectNode) a.get("rothSuccession"))
                    .put("policy", RothSuccessionExecutionEvidence.FEDERAL_IRA_POLICY));
            reject(document, a -> ((ObjectNode) a.at("/years/0")).put("roth", 1));
            reject(document, a -> ((ObjectNode) a.at("/years/0")).put("requestedRoth", 1));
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
            reject(document, a -> ((ObjectNode) a.at("/years/0")).put("requestedRoth", 1));
            reject(document, a -> ((ObjectNode) a.at("/years/0")).put("roth", 1));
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
