package com.daviddunn.retirementplanner.app.projection;

import com.daviddunn.retirementplanner.domain.financial.AccountPortfolio;
import com.daviddunn.retirementplanner.domain.financial.TraditionalIRA;
import com.daviddunn.retirementplanner.domain.income.Pension;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.BasicStateTaxEstimatorAssumptions;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.Household;
import com.daviddunn.retirementplanner.domain.model.Person;
import com.daviddunn.retirementplanner.domain.model.PlanningAssumptions;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.model.TaxAssumptions;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;
import com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

class BasicEstimatedGovernmentRulesTest {
    private static final JsonMapper JSON = JsonMapper.builder().build();
    private static final LocalDate START = LocalDate.of(2026, 1, 1);

    @Test
    void exactBytesAreDefensivelyCapturedAndRestored() {
        var seed = BasicEstimatedGovernmentRules.captureBundled();
        var bytes = seed.payload().getBytes(StandardCharsets.UTF_8);
        var frozen = BasicEstimatedGovernmentRules.capture(bytes);
        Arrays.fill(bytes, (byte) 0);
        assertEquals(seed, frozen);
        assertEquals(CompleteProjectionSnapshot.digest(seed.payload()), frozen.sha256());
        assertEquals("2026.1", frozen.rules().getRulesVersion());
        assertEquals(START, frozen.rules().getEffectiveDate());
        assertThrows(UnsupportedOperationException.class, () -> frozen.rules().getFederalTaxRules().clear());
        assertThrows(UnsupportedOperationException.class, () -> frozen.rules().getIrmaaRules().getBrackets().clear());
        assertThrows(UnsupportedOperationException.class, () -> frozen.rules().getRmdRules().getUniformLifetimeTable().clear());
    }

    @Test
    void originalRulesDriveFederalMedicareAndRmdAfterDifferentDefaultIsSelected(
            @org.junit.jupiter.api.io.TempDir Path folder) throws Exception {
        var installed = BasicEstimatedGovernmentRules.captureBundled();
        var original = changed(installed, "combined");
        var plan = plan();
        String legacyIdentity = CompleteProjectionSnapshot.freeze(plan);
        var frozen = BasicEstimatedProjectionInputs.freeze(plan, original);
        var current = BasicEstimatedProjectionInputs.freeze(plan, installed);
        assertEquals(installed.rules().getRulesVersion(), original.rules().getRulesVersion());
        assertNotEquals(installed.sha256(), original.sha256());
        assertNotEquals(current.digest(), frozen.digest());
        assertEquals(frozen.digest(), BasicEstimatedProjectionInputs.freeze(plan, original).digest());
        assertEquals(legacyIdentity, frozen.planDocument());
        var initial = amounts(frozen);
        assertEquals(List.of("109000.5", "14930.11", "2434.8", "0", "10600"), initial);
        assertEquals(List.of("109000.5", "15150.11", "3583.2", "0", "10000"), amounts(current));

        var saved = folder.resolve("detached-basic.json");
        Files.writeString(saved, frozen.document(), StandardCharsets.UTF_8);
        var restored = BasicEstimatedProjectionInputs.restore(Files.readString(saved), frozen.digest());
        assertEquals(frozen, restored);
        assertEquals(initial, amounts(restored));
        assertEquals(amounts(current), amounts(BasicEstimatedProjectionInputs.freeze(plan)));
        assertEquals(initial, amounts(frozen));
        assertEquals(legacyIdentity, CompleteProjectionSnapshot.freeze(plan));

        // Legacy construction independently selects the installed rule bundle.
        var legacy = new ProjectionEngine().projectFederalOnly(plan).completedYears().getFirst();
        assertMoney("15150.11", legacy.getFederalIncomeTax());
        assertMoney("3583.20", legacy.getAnnualMedicarePremium());
    }

    @Test
    void eachAlteredRuleChangesItsOwnIndependentOracle() throws Exception {
        var defaults = BasicEstimatedGovernmentRules.captureBundled();
        var plan = plan();
        assertEquals(List.of("109000.5", "15150.11", "2434.8", "0", "10000"),
                amounts(BasicEstimatedProjectionInputs.freeze(plan, changed(defaults, "medicare"))));
        assertEquals(List.of("109000.5", "14930.11", "3583.2", "0", "10000"),
                amounts(BasicEstimatedProjectionInputs.freeze(plan, changed(defaults, "federal"))));
        assertEquals(List.of("109000.5", "15150.11", "3583.2", "0", "10600"),
                amounts(BasicEstimatedProjectionInputs.freeze(plan, changed(defaults, "rmd"))));
    }

    @ParameterizedTest
    @ValueSource(strings = {"federalTaxRules", "irmaaRules", "rmdRules", "effectiveDate"})
    void missingRuleSectionsRefuseEvenWithCorrectDigest(String field) throws Exception {
        var root = root(BasicEstimatedGovernmentRules.captureBundled());
        root.remove(field);
        assertThrows(IllegalArgumentException.class, () -> capture(root.toString()));
    }

    @Test
    void malformedAndTamperedRulesRefuse() throws Exception {
        var seed = BasicEstimatedGovernmentRules.captureBundled();
        assertThrows(IllegalArgumentException.class, () -> new BasicEstimatedGovernmentRules(
                seed.format(), seed.payload() + " ", seed.sha256()));
        assertThrows(IllegalArgumentException.class, () -> new BasicEstimatedGovernmentRules(
                seed.format(), seed.payload(), "0".repeat(64)));
        assertThrows(IllegalArgumentException.class, () -> new BasicEstimatedGovernmentRules(
                "md5", seed.payload(), seed.sha256()));
        assertThrows(IllegalArgumentException.class, () -> new BasicEstimatedGovernmentRules(
                seed.format(), null, seed.sha256()));
        assertThrows(IllegalArgumentException.class, () -> new BasicEstimatedGovernmentRules(
                seed.format(), seed.payload(), null));
        assertThrows(IllegalArgumentException.class, () -> capture(seed.payload().replaceFirst("\\{", "{\"taxYear\":2026,")));
        assertThrows(IllegalArgumentException.class, () -> capture(seed.payload().replace("2026.1", "2099.1")));
        assertThrows(IllegalArgumentException.class, () -> capture(seed.payload().replace("2026-01-01", "2025-01-01")));
        assertThrows(IllegalArgumentException.class, () -> capture(seed.payload().replace("16100", "-16100")));
        assertThrows(IllegalArgumentException.class, () -> capture(seed.payload().replace("16100", "1e999999")));
        assertThrows(IllegalArgumentException.class, () -> capture(seed.payload().replace("1959", "1958")));
        assertThrows(IllegalArgumentException.class, () -> capture(seed.payload().replaceFirst("\\{", "{\"unknown\":1,")));
        assertThrows(IllegalArgumentException.class, () -> capture(seed.payload() + "null"));
        assertThrows(IllegalArgumentException.class, () -> capture("{invalid"));
        assertThrows(IllegalArgumentException.class, () -> BasicEstimatedGovernmentRules.capture(new byte[]{(byte) 0xc0, (byte) 0x80}));
        assertThrows(IllegalArgumentException.class, () -> capture(" ".repeat(65537)));
    }

    @Test
    void tamperedEnvelopeAndUnavailableBindingRefuse() throws Exception {
        var originals = BasicEstimatedGovernmentRules.captureBundled();
        var a = BasicEstimatedProjectionInputs.freeze(plan(), originals);
        var b = BasicEstimatedProjectionInputs.freeze(plan(), changed(originals, "federal"));
        assertThrows(IllegalArgumentException.class, () -> BasicEstimatedProjectionInputs.restore(b.document(), a.digest()));
        var mutated = (ObjectNode) JSON.readTree(a.document());
        mutated.remove("governmentRules");
        assertRefusedEvenWithRecomputedIdentity(mutated);
        mutated = (ObjectNode) JSON.readTree(a.document());
        mutated.put("policy", "DETAILED");
        assertRefusedEvenWithRecomputedIdentity(mutated);
    }

    private static void assertRefusedEvenWithRecomputedIdentity(ObjectNode mutated) {
        String document = mutated.toString();
        assertThrows(IllegalArgumentException.class,
                () -> BasicEstimatedProjectionInputs.restore(document, CompleteProjectionSnapshot.digest(document)));
    }

    private static List<String> amounts(BasicEstimatedProjectionInputs inputs) {
        var years = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.executeRulesEvidence()).completedYears();
        assertEquals(2, years.size());
        var first = years.getFirst();
        return List.of(first.getAdjustedGrossIncome(), first.getFederalIncomeTax(), first.getAnnualMedicarePremium(),
                first.getRequiredMinimumDistribution(), years.get(1).getRequiredMinimumDistribution()).stream()
                .map(value -> value.stripTrailingZeros().toPlainString()).toList();
    }

    static BasicEstimatedGovernmentRules changed(BasicEstimatedGovernmentRules seed, String scope) throws Exception {
        var root = root(seed);
        if (scope.equals("medicare") || scope.equals("combined")) {
            var tiers = root.path("irmaaRules").path("brackets");
            ((ObjectNode) tiers.get(0)).put("maximumModifiedAdjustedGrossIncome", 109001);
            ((ObjectNode) tiers.get(1)).put("minimumModifiedAdjustedGrossIncome", 109001);
        }
        if (scope.equals("federal") || scope.equals("combined")) {
            ((ObjectNode) root.path("federalTaxRules").get(0)).put("standardDeduction", 17100);
        }
        if (scope.equals("rmd") || scope.equals("combined")) {
            ((ObjectNode) root.path("rmdRules").path("uniformLifetimeTable").get(1))
                    .put("distributionPeriod", new BigDecimal("25"));
        }
        return capture(root.toString());
    }

    private static ObjectNode root(BasicEstimatedGovernmentRules seed) throws Exception {
        return (ObjectNode) JSON.readTree(seed.payload());
    }

    private static BasicEstimatedGovernmentRules capture(String text) {
        return BasicEstimatedGovernmentRules.capture(text.getBytes(StandardCharsets.UTF_8));
    }

    private static RetirementPlan plan() {
        var person = new Person("Synthetic", "Owner", LocalDate.of(1954, 1, 1));
        person.addIncomeSource(new Pension("Pension", AccountOwnership.PRIMARY, START, null,
                new BigDecimal("9083.375"), ZERO));
        var plan = new RetirementPlan(new Household(person),
                new AccountPortfolio(List.of(new TraditionalIRA("IRA", AccountOwnership.PRIMARY, new BigDecimal("265000")))),
                new PlanningAssumptions(null, new TaxAssumptions(ZERO, ZERO, ZERO, ZERO, FilingStatus.SINGLE,
                        new BigDecimal("0.25")), null, null, ZERO, ZERO, 2, START,
                        StateTaxAssumptions.simplified(StateTaxJurisdiction.FL)));
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        plan.setBasicStateTaxEstimatorAssumptions(new BasicStateTaxEstimatorAssumptions(1, StateTaxJurisdiction.FL,
                ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, false, BasicStateTaxEstimatorAssumptions.Review.ACCEPTED));
        return plan;
    }

    private static void assertMoney(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), actual::toPlainString);
    }
}
