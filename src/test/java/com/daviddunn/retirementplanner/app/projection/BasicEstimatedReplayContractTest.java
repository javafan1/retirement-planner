package com.daviddunn.retirementplanner.app.projection;

import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.app.export.ProjectionPdfExporter;
import com.daviddunn.retirementplanner.app.export.ProjectionPdfReport;
import com.daviddunn.retirementplanner.domain.financial.AccountPortfolio;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.financial.TraditionalIRA;
import com.daviddunn.retirementplanner.domain.income.HouseholdSocialSecurityResult;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Purpose;
import com.daviddunn.retirementplanner.domain.income.SocialSecurityBenefitSelection;
import com.daviddunn.retirementplanner.domain.medicare.MedicarePremiumCalculation;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.*;
import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.daviddunn.retirementplanner.domain.rules.IrmaaBracket;
import com.daviddunn.retirementplanner.domain.tax.*;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;

import static org.junit.jupiter.api.Assertions.*;

class BasicEstimatedReplayContractTest {
    private static final BigDecimal ZERO = BigDecimal.ZERO;
    private static final int START = 2026;
    private static final ObjectMapper JSON = new ObjectMapper().registerModule(new JavaTimeModule())
            .enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
            .setNodeFactory(JsonNodeFactory.withExactBigDecimals(true));

    @ParameterizedTest
    @EnumSource(StateTaxJurisdiction.class)
    void exactAnnualRoundTripForEveryResidence(StateTaxJurisdiction state) throws Exception {
        var fixture = fixture(state);
        var annual = RetainedProjectionSnapshot.captureBasicEstimated(fixture.projection());
        var restored = JSON.readValue(JSON.writeValueAsString(annual), RetainedProjectionSnapshot.class);
        var inputs = JSON.readValue(JSON.writeValueAsString(fixture.inputs()), BasicEstimatedProjectionInputs.class);
        assertEquals(annual, restored);
        assertEquals(fixture.inputs().digest(), inputs.digest());
        var year = inputs.replayRetained(restored).getFirstYear();
        assertEquals(state, year.getStateTaxJurisdiction());
        assertEquals(state == StateTaxJurisdiction.FL ? n("0.00") : n("1600.00"), year.getStateIncomeTax());
        var estimate = year.basicEstimatedStateTax().orElseThrow().estimate();
        assertEquals(BasicStateTaxEstimator.POLICY, estimate.calculationPolicy());
        assertEquals(BasicStateTaxIncome.EVIDENCE_POLICY, estimate.incomeEvidencePolicy());
        assertEquals(n("43000.00"), estimate.totalIncludedIncome());
        assertEquals(n("40000.00"), estimate.estimatedTaxableIncome());
        assertEquals(n("70500"), estimate.federalIncome().federalAgi());
        assertEquals(n("70000"), year.getEndingInvestableAssets());
        assertTrue(year.stateTaxCalculation().isEmpty());
        assertFalse(year.stateLocalTaxesDisabled());
        assertThrows(IllegalArgumentException.class, () -> RetainedProjectionSnapshot.capture(fixture.projection()));
    }

    @Test
    void zeroEstimateAndOffRemainSeparateRuntimeVariants() {
        var estimated = fixture(StateTaxJurisdiction.FL).projection().getFirstYear();
        var off = fixture(StateTaxJurisdiction.FL, false).projection().getFirstYear();
        assertEquals(0, estimated.getStateIncomeTax().compareTo(off.getStateIncomeTax()));
        assertFalse(estimated.stateLocalTaxesDisabled());
        assertTrue(off.stateLocalTaxesDisabled());
        assertTrue(off.basicEstimatedStateTax().isEmpty());
    }

    @Test
    void syntheticPdfLabelsEstimatedStateTaxWithoutDetailedMichiganEvidence(@TempDir Path directory) throws Exception {
        var fixture = fixture(StateTaxJurisdiction.MI);
        var retained = RetainedProjectionSnapshot.captureBasicEstimated(fixture.projection());
        var projection = fixture.inputs().replayRetained(retained);
        var charts = com.daviddunn.retirementplanner.ui.charts.ProjectionChartModel.from(projection.getYears(),
                List.of(), com.daviddunn.retirementplanner.domain.breakeven.BreakEvenPlanSummary.from(fixture.plan().getHousehold()),
                fixture.plan().getAccountPortfolio().getAccounts());
        var report = new ProjectionPdfReport("Synthetic estimate", charts, ZERO, ZERO, null);
        var file = directory.resolve("synthetic-basic.pdf");
        new ProjectionPdfExporter().export(fixture.plan(), projection, List.of(), report, file);
        try (var document = org.apache.pdfbox.Loader.loadPDF(file.toFile())) {
            var content = new org.apache.pdfbox.text.PDFTextStripper().getText(document);
            assertTrue(content.contains("ESTIMATED STATE INCOME TAX (BASIC)"));
            assertTrue(content.contains("Basic estimate"));
        }
    }

    @Test
    void scopeSpecificDigestAndLegacyPublicationGate() throws Exception {
        var fixture = fixture(StateTaxJurisdiction.CA);
        var before = CompleteProjectionSnapshot.freeze(fixture.plan());
        var changed = new BasicStateTaxEstimatorAssumptions(1, StateTaxJurisdiction.CA, n("5"), ZERO, n("35"),
                n("75"), n("100"), n("3000"), false, BasicStateTaxEstimatorAssumptions.Review.ACCEPTED);
        fixture.plan().setBasicStateTaxEstimatorAssumptions(changed);
        assertEquals(before, CompleteProjectionSnapshot.freeze(fixture.plan()));
        var changedInputs = BasicEstimatedProjectionInputs.freeze(fixture.plan());
        assertNotEquals(fixture.inputs().digest(), changedInputs.digest());
        var retained = RetainedProjectionSnapshot.captureBasicEstimated(fixture.projection());
        assertThrows(IllegalArgumentException.class, () -> changedInputs.replayRetained(retained));

        try (var stream = getClass().getResourceAsStream("/state-est-b0/michigan-basic.json")) {
            var legacy = (ObjectNode) JSON.readTree(stream);
            var accepted = JSON.treeToValue(legacy, CompleteProjectionSnapshot.class);
            assertTrue(accepted.restoreProjection().getFirstYear().stateTaxCalculation().isPresent());
            legacy.set("annual", JSON.valueToTree(retained));
            assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                    () -> JSON.treeToValue(legacy, CompleteProjectionSnapshot.class));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"calculationPolicy", "incomeEvidencePolicy", "estimatedTax", "estimatedTaxableIncome",
            "totalIncludedIncome", "annualDeduction", "taxYear", "federalAgi", "pensionAnnuity", "planningRate",
            "socialSecurityInclusion", "pensionAnnuityInclusion", "pretaxDistributionInclusion", "rothConversionInclusion",
            "startingDeduction", "indexDeduction", "jurisdiction", "configurationVersion", "projectionStartYear",
            "generalInflation", "missing", "schema", "roth", "stateTax", "duplicateVariant", "unknownVariant"})
    void alteredEvidenceRefuses(String field) throws Exception {
        var fixture = fixture(StateTaxJurisdiction.CA);
        var root = (ObjectNode) JSON.readTree(JSON.writeValueAsString(
                RetainedProjectionSnapshot.captureBasicEstimated(fixture.projection())));
        var row = (ObjectNode) root.path("years").get(0);
        var basic = (ObjectNode) row.path("basicEstimate");
        var estimate = (ObjectNode) basic.path("estimate");
        switch (field) {
            case "missing" -> basic.remove("context");
            case "unknownVariant" -> basic.put("variant", "future");
            case "duplicateVariant" -> {
                try (var stream = getClass().getResourceAsStream("/state-est-b0/michigan-basic.json")) {
                    row.set("state", JSON.readTree(stream).path("annual").path("years").get(0).path("state"));
                }
            }
            case "schema" -> root.put("schemaVersion", RetainedProjectionSnapshot.SCHEMA);
            case "roth", "stateTax" -> row.put(field, 11_111);
            case "projectionStartYear" -> ((ObjectNode) basic.path("context")).put(field, START + 1);
            case "generalInflation" -> ((ObjectNode) basic.path("context")).put(field, "0.025");
            case "calculationPolicy", "incomeEvidencePolicy" -> estimate.put(field, "unsupported");
            case "federalAgi", "pensionAnnuity" -> ((ObjectNode) estimate.path("federalIncome")).put(field, 42);
            case "jurisdiction" -> ((ObjectNode) estimate.path("assumptions")).put(field, "FL");
            case "indexDeduction" -> ((ObjectNode) estimate.path("assumptions")).put(field, true);
            default -> {
                if (estimate.has(field)) estimate.put(field, 42);
                else ((ObjectNode) estimate.path("assumptions")).put(field, 42);
            }
        }
        // Residence alone is structurally valid for the same arithmetic; the frozen input binds it.
        if (field.equals("jurisdiction") || field.equals("indexDeduction")) {
            var restored = JSON.treeToValue(root, RetainedProjectionSnapshot.class);
            assertThrows(IllegalArgumentException.class, () -> fixture.inputs().replayRetained(restored));
        } else {
            assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                    () -> JSON.treeToValue(root, RetainedProjectionSnapshot.class));
        }
    }

    @Test
    void indexedArithmeticUsesTheFrozenYearAndInflation() throws Exception {
        var assumptions = new BasicStateTaxEstimatorAssumptions(1, StateTaxJurisdiction.CA,
                n("4"), ZERO, n("50"), n("75"), n("100"), n("20000"), true,
                BasicStateTaxEstimatorAssumptions.Review.ACCEPTED);
        var expected = List.of(n("20000"), n("20500"), n("21012.50"));
        for (int elapsed = 0; elapsed < expected.size(); elapsed++) {
            int year = START + elapsed;
            var settlement = BasicEstimatedStateTaxSettlement.price(assumptions, assumptions.jurisdiction(),
                    new TaxIncome(ZERO, ZERO, ZERO, ZERO, ZERO), federal(ZERO, ZERO, ZERO),
                    new BasicStateTaxEstimator.AnnualContext(START, year, n("0.025")));
            var restored = JSON.readValue(JSON.writeValueAsString(settlement), BasicEstimatedStateTaxSettlement.class);
            assertEquals(settlement, restored);
            assertEquals(0, expected.get(elapsed).compareTo(restored.estimate().annualDeduction()));
        }
    }

    private record Fixture(RetirementPlan plan, BasicEstimatedProjectionInputs inputs, Projection projection) {
    }

    private static Fixture fixture(StateTaxJurisdiction state) {
        return fixture(state, true);
    }

    private static Fixture fixture(StateTaxJurisdiction state, boolean estimated) {
        var pretax = new TraditionalIRA("Synthetic IRA", AccountOwnership.PRIMARY, n("100000"));
        var roth = new RothIRA("Synthetic Roth", AccountOwnership.PRIMARY, ZERO);
        var assumptions = new BasicStateTaxEstimatorAssumptions(1, state,
                state == StateTaxJurisdiction.FL ? ZERO : n("4"), ZERO, n("50"), n("75"), n("100"),
                n("3000"), false, BasicStateTaxEstimatorAssumptions.Review.ACCEPTED);
        var plan = new RetirementPlan(new Household(new Person("Synthetic", "Owner", LocalDate.of(1964, 1, 1)), null),
                new AccountPortfolio(List.of(pretax, roth)),
                new PlanningAssumptions(ZERO, n("0.025"), 1, LocalDate.of(START, 1, 1))
                        .withStateTaxAssumptions(StateTaxAssumptions.simplified(state)));
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        plan.setBasicStateTaxEstimatorAssumptions(assumptions);
        var conversion = new IncomeSourceAttribution(Kind.ROTH_CONVERSION, Purpose.CONVERSION,
                Optional.of(AccountOwnership.PRIMARY), Optional.of(IncomeSourceAttribution.AccountReference.capture(pretax)),
                Optional.of(IncomeSourceAttribution.AccountReference.capture(roth)), pretax.getName(), n("10000"),
                Optional.of(n("10000")), OptionalInt.of(START), Optional.empty());
        var income = new TaxIncome(n("20000"), n("20000"), n("30000"), n("10000"), n("500"), List.of(
                row(Kind.PENSION, "20000"), row(Kind.SOCIAL_SECURITY, "20000"), row(Kind.INTEREST, "500"),
                IncomeSourceAttribution.withdrawal(pretax, n("30000"), Kind.ORDINARY_RETIREMENT_WITHDRAWAL,
                        Purpose.CASH_FLOW).inYear(START), conversion));
        var federal = federal(n("70500"), n("10000"), n("5000"));
        var basic = BasicEstimatedStateTaxSettlement.price(assumptions, state, income, federal,
                new BasicStateTaxEstimator.AnnualContext(START, START, n("0.025")));
        BigDecimal taxes = federal.getFederalIncomeTax().add(basic.estimate().estimatedTax());
        BigDecimal spending = n("70500").subtract(taxes);
        var cash = HouseholdCashSettlement.calculate(n("40500"), ZERO, n("30000"), ZERO, spending, ZERO, taxes);
        var irmaa = new IrmaaBracket(FilingStatus.SINGLE, ZERO, null, true, false, ZERO, ZERO);
        var medicare = new MedicarePremiumCalculation(n("70500"), irmaa, 0, ZERO, ZERO, ZERO, ZERO, ZERO);
        var ss = new HouseholdSocialSecurityResult(n("20000"), null, null, null, null, null,
                SocialSecurityBenefitSelection.OWN, null, n("20000"));
        var projection = new Projection();
        projection.addYear(new ProjectionYear(1, START, n("100000"), ZERO, n("40500"), ss, spending,
                spending.subtract(n("40500")), n("30000"), ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, ZERO, cash,
                n("70000"), List.of(new ProjectedAccountSnapshot(pretax, n("60000")),
                        new ProjectedAccountSnapshot(roth, n("10000"))),
                federal, null, medicare, ZERO, n("10000"), n("10000"), n("10000"), null, ZERO, n("70000"),
                62, income.getIncomeSources(), null, List.of(), null, List.of(), estimated ? null : state,
                estimated ? basic : null));
        return new Fixture(plan, BasicEstimatedProjectionInputs.freeze(plan), projection);
    }

    private static IncomeSourceAttribution row(Kind kind, String amount) {
        return IncomeSourceAttribution.aggregate(kind, Purpose.INCOME, kind.name(), n(amount),
                kind == Kind.SOCIAL_SECURITY ? Optional.empty() : Optional.of(n(amount))).inYear(START);
    }

    private static FederalTaxCalculation federal(BigDecimal agi, BigDecimal ss, BigDecimal tax) {
        return new FederalTaxCalculation(agi, ss, ZERO, agi, tax);
    }

    private static BigDecimal n(String value) {
        return new BigDecimal(value);
    }
}
