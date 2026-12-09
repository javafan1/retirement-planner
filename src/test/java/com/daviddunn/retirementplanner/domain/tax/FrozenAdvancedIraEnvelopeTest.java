package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.FrozenAdvancedIraInputs;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.projection.FederalOnlyExecutionTest;
import com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult;
import com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FrozenAdvancedIraEnvelopeTest {
    @Test
    void canonicalEnvelopeBindsOrdinaryRulesAndKeepsGenuineLegacyMode() {
        var original = inputs();
        var decoded = FrozenAdvancedIraInputs.decode(original.document());
        assertEquals(original.document(), decoded.document());
        var completed = assertInstanceOf(ProjectionExecutionResult.Completed.class, decoded.execute());
        assertEquals(FinancialCalculationMode.ADVANCED, completed.federalOnly().configuredMode());
        assertTrue(completed.federalOnly().modelsNiit());
        var sources = completed.completedYears().getFirst().getIncomeSources();
        assertEquals(FinancialCalculationMode.ADVANCED, sources.stream()
                .flatMap(source -> source.calculationMode().stream()).findFirst().orElseThrow());
        var niit = sources.stream().flatMap(source -> source.niit().stream()).findFirst().orElseThrow();
        assertEquals(0, niit.tax().signum());
        assertEquals(decoded.niitRules(), niit.frozenRules());
        FederalOnlyExecutionTest.assertJointTaxFunding(completed.completedYears().getFirst());
    }

    @Test
    void rejectsMissingAlteredAndConflictingEnvelopeData() throws Exception {
        var original = inputs();
        var mapper = new ObjectMapper();
        for (var key : new String[]{"policy", "governmentRules", "beneficiaryRules", "niitRules"}) {
            var envelope = (ObjectNode) mapper.readTree(original.document());
            envelope.remove(key);
            assertRejected(envelope);
        }
        for (var key : new String[]{"governmentRules", "beneficiaryRules", "niitRules"}) {
            var envelope = (ObjectNode) mapper.readTree(original.document());
            var rules = (ObjectNode) envelope.get(key);
            rules.put("payload", rules.path("payload").asText() + " ");
            assertRejected(envelope);
        }
        assertThrows(IllegalArgumentException.class, () -> FrozenAdvancedIraInputs.decode(original.document()
                .replaceFirst("\\{", "{\"policy\":\"conflicting\",")));
        var plan = original.plan();
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        assertThrows(IllegalArgumentException.class, () -> new FrozenAdvancedIraInputs(original.policy(),
                CompleteProjectionSnapshot.freeze(plan), original.governmentRules(), original.niitRules(), original.beneficiaryRules()));
    }

    private static void assertRejected(ObjectNode envelope) {
        assertThrows(RuntimeException.class, () -> FrozenAdvancedIraInputs.decode(envelope.toString()));
    }

    private static FrozenAdvancedIraInputs inputs() {
        var plan = FederalOnlyExecutionTest.jointTaxFundingFixture();
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        return new FrozenAdvancedIraInputs(CompleteProjectionSnapshot.FROZEN_ADVANCED_IRA_POLICY,
                CompleteProjectionSnapshot.freeze(plan), BasicEstimatedGovernmentRules.captureBundled(),
                FrozenNiitRules.captureBundled(), FrozenSingleLifeRmdTable.captureBundled());
    }
}
