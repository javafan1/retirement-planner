package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultStore;
import com.daviddunn.retirementplanner.domain.financial.AccountPortfolio;
import com.daviddunn.retirementplanner.domain.financial.CheckingAccount;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.financial.TraditionalIRA;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.model.Household;
import com.daviddunn.retirementplanner.domain.model.Person;
import com.daviddunn.retirementplanner.domain.model.PlanningAssumptions;
import com.daviddunn.retirementplanner.domain.model.RetirementPlan;
import com.daviddunn.retirementplanner.domain.model.StateTaxAssumptions;
import com.daviddunn.retirementplanner.domain.model.StateTaxJurisdiction;
import com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency;
import com.daviddunn.retirementplanner.domain.roth.RothConversionRequest;
import com.daviddunn.retirementplanner.domain.roth.RothConversionStopRule;
import com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy;
import com.daviddunn.retirementplanner.domain.tax.TaxFundingCalculator;
import com.daviddunn.retirementplanner.domain.tax.state.ProductionStateTaxService;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxCalculationStatus;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxUnavailableException;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxUnavailableReason;
import com.daviddunn.retirementplanner.persistence.JsonAnalysisSnapshotRepository;
import com.daviddunn.retirementplanner.persistence.JsonApplicationSettingsRepository;
import com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class AdvancedStatePreservationBaselineTest {

    @ParameterizedTest
    @CsvSource({
            "MI,0", "IL,0", "PA,0", "IA,0", "AZ,195", "NC,578.55",
            "KY,193.55", "GA,499", "VA,929.30", "OK,259", "MS,0", "AL,1481",
            "AK,0", "FL,0", "NV,0", "NH,0", "SD,0", "TN,0", "TX,0", "WY,0"
    })
    void explicitAdvancedRoutesFixedConversionThroughEveryOrdinaryProductionLane(
            StateTaxJurisdiction state, String expectedTax) {
        var plan = plan(FinancialCalculationMode.ADVANCED, state);
        var year = new ProjectionEngine().project(plan).getFirstYear();
        var detail = year.stateTaxCalculation().orElseThrow();
        assertEquals(state, detail.jurisdiction());
        assertEquals(StateTaxCalculationStatus.CALCULATED, detail.calculationStatus());
        assertCashFundedConversion(year, expectedTax);
    }

    @ParameterizedTest
    @CsvSource({
            "MI,203563.35,4104.65,243600.01,756399.99",
            "FL,207668,0,243600,756400",
            "IL,207668,0,243600,756400"
    })
    void advancedBracketFillAndPretaxTaxFundingMatchThePredecessorWorksheet(
            StateTaxJurisdiction state, String conversion, String stateTax, String agi, String closingIra) {
        var plan = plan(FinancialCalculationMode.ADVANCED, state);
        var accounts = plan.getAccountPortfolio().getAccounts();
        accounts.get(0).setCurrentBalance(new BigDecimal("1000000"));
        accounts.get(1).setCurrentBalance(new BigDecimal("100000"));
        accounts.get(2).setCurrentBalance(BigDecimal.ZERO);
        plan.getHousehold().getPrimaryPerson().setBirthDate(LocalDate.of(1963, 6, 4));
        plan.getHousehold().getSpouse().setBirthDate(LocalDate.of(1965, 2, 28));
        plan.setRothConversionRequest(new RothConversionRequest(true, 2026, BigDecimal.ZERO,
                RothConversionStopRule.FIRST_HOUSEHOLD_RMD, RothConversionStrategy.FILL_22_PERCENT_BRACKET,
                RothConversionFrequency.ONE_TIME));
        var year = new ProjectionEngine().project(plan).getFirstYear();
        money(conversion, year.getRothConversion(), "conversion");
        money(stateTax, year.getStateIncomeTax(), "state tax");
        money("35932", year.getFederalIncomeTax(), "federal tax");
        var tax = new BigDecimal("35932").add(new BigDecimal(stateTax));
        money(tax.toPlainString(), year.getTaxFundingWithdrawal(), "pretax tax funding");
        // Michigan settles one cent above the target under the certified solver tolerance.
        money(agi, year.getAdjustedGrossIncome(), "AGI");
        money(closingIra, year.getEndingAccountSnapshots().getFirst().getEndingBalance(), "IRA after funding");
    }

    @Test
    void advancedIowaRefusesMissingAnnualFilerContextWithoutPublishing() {
        var plan = plan(FinancialCalculationMode.ADVANCED, StateTaxJurisdiction.IA);
        var singleHousehold = new Household(plan.getHousehold().getPrimaryPerson());
        var invalid = new RetirementPlan(singleHousehold, plan.getAccountPortfolio(), plan.getPlanningAssumptions());
        invalid.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        invalid.setRothConversionRequest(plan.getRothConversionRequest());
        var failure = assertThrows(StateTaxUnavailableException.class, () -> new ProjectionEngine().project(invalid));
        assertEquals(2026, failure.taxYear());
        assertEquals(List.of(StateTaxUnavailableReason.UNSUPPORTED_MODEL_RULE), failure.result().unavailableReasons());
        assertEquals(List.of("Iowa filing status does not establish the represented filer(s)."),
                failure.result().limitations());
        assertTrue(failure.result().estimatedIncomeTax().isEmpty());
        money("500000", invalid.getAccountPortfolio().getAccounts().getFirst().getCurrentBalance(), "persisted IRA");
    }

    @ParameterizedTest
    @EnumSource(FinancialCalculationMode.class)
    void offBypassesDetailedCollaboratorBeforeJurisdictionOrPricing(FinancialCalculationMode mode) {
        var throwing = new ProductionStateTaxService(Map.of(StateTaxJurisdiction.MI, request -> {
            throw new AssertionError("State calculator invoked with state tax OFF");
        }));
        var engine = new ProjectionEngine(new TaxFundingCalculator(throwing));
        for (var state : List.of(StateTaxJurisdiction.MI, StateTaxJurisdiction.CA, StateTaxJurisdiction.AR)) {
            var result = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                    engine.projectFederalOnly(plan(mode, state)));
            var year = result.projection().getFirstYear();
            assertTrue(year.stateLocalTaxesDisabled());
            assertTrue(year.stateTaxCalculation().isEmpty());
            assertTrue(year.arkansasValidationTax().isEmpty());
            assertCashFundedConversion(year, "0");
        }
    }

    @Test
    void advancedUnsupportedJurisdictionAndOverrideKeepTheirDiagnostics() {
        var plan = plan(FinancialCalculationMode.ADVANCED, StateTaxJurisdiction.CO);
        var failure = assertThrows(IllegalArgumentException.class, () -> new ProjectionEngine().project(plan));
        assertEquals("Unsupported production state tax jurisdiction.", failure.getMessage());
        money("500000", plan.getAccountPortfolio().getAccounts().getFirst().getCurrentBalance(), "persisted IRA");
        var override = assertThrows(IllegalArgumentException.class, () -> new StateTaxAssumptions(
                StateTaxJurisdiction.MI, StateTaxAssumptions.CalculationMethod.EFFECTIVE_RATE_OVERRIDE,
                new BigDecimal("0.04")));
        assertEquals("Effective state tax rate override is not enabled in this release.", override.getMessage());
        var amount = assertThrows(IllegalArgumentException.class, () -> new StateTaxAssumptions(
                StateTaxJurisdiction.MI, StateTaxAssumptions.CalculationMethod.SIMPLIFIED_STATE_ESTIMATE,
                new BigDecimal("0.04")));
        assertEquals("Simplified state estimates must not contain an override rate.", amount.getMessage());
    }

    @ParameterizedTest
    @EnumSource(FinancialCalculationMode.class)
    void detailedOnHistoryRetainsAcceptedModeAndStateAfterReopen(
            FinancialCalculationMode mode, @TempDir Path folder) throws Exception {
        var controller = controller(folder.resolve("original"));
        if (mode == FinancialCalculationMode.BASIC) {
            LegacyDetailedStateHistoryFixture.open(controller, folder.resolve("legacy-source.json"),
                    LegacyDetailedStateHistoryFixture.michigan(mode), null);
            assertNull(controller.getCurrentPlan().getBasicStateTaxEstimatorAssumptions());
        } else {
            controller.newPlan(plan(mode, StateTaxJurisdiction.MI));
        }
        var projection = controller.getCurrentProjection();
        assertNotNull(projection);
        var frozen = controller.getAcceptedProjectionSnapshot();
        assertFalse(frozen.federalOnly());
        assertEquals(mode, frozen.restoreInputs().getFinancialCalculationMode());
        var path = folder.resolve("synthetic-history.json");
        controller.saveAs(path);

        var reopened = controller(folder.resolve("reopened"));
        reopened.open(path);
        reopened.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertEquals(frozen.ownedBy(java.util.UUID.fromString(reopened.getCurrentPlan().getPlanId())),
                reopened.getAcceptedProjectionSnapshot());
        var restored = reopened.getAcceptedProjectionSnapshot().restoreProjection().getFirstYear();
        assertEquals(StateTaxJurisdiction.MI, restored.getStateTaxJurisdiction());
        var details = restored.stateTaxCalculation().orElseThrow().michiganDetails().orElseThrow();
        money("40000", details.eligibleRetirementIncome(), "Michigan retirement eligibility");
        money("0", details.taxableIncome(), "Michigan base");
        assertCashFundedConversion(restored, "0");
    }

    @ParameterizedTest
    @EnumSource(FinancialCalculationMode.class)
    void predecessorDetailedOnSnapshotRestoresWithoutRepricing(FinancialCalculationMode mode) throws Exception {
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper()
                .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        var resource = "/state-est-b0/michigan-" + mode.name().toLowerCase(java.util.Locale.ROOT) + ".json";
        try (var input = getClass().getResourceAsStream(resource)) {
            assertNotNull(input, resource);
            var frozen = mapper.readValue(input, com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.class);
            assertEquals(1, frozen.annual().schemaVersion());
            assertEquals(2, frozen.version());
            assertEquals(mode, frozen.restoreInputs().getFinancialCalculationMode());
            assertFalse(frozen.federalOnly());
            assertTrue(frozen.provenance().contains("Accepted normal projection; retained schema 1"));
            var restored = frozen.restoreProjection().getFirstYear();
            assertEquals(StateTaxJurisdiction.MI, restored.getStateTaxJurisdiction());
            assertCashFundedConversion(restored, "0");
        }
    }

    private static ApplicationController controller(Path folder) {
        return new ApplicationController(new JsonRetirementPlanRepository(),
                new JsonApplicationSettingsRepository(folder.resolve("settings")),
                new AnalysisResultStore(new JsonAnalysisSnapshotRepository(folder.resolve("analysis"))));
    }

    private static RetirementPlan plan(FinancialCalculationMode mode, StateTaxJurisdiction state) {
        var owner = AccountOwnership.PRIMARY;
        var household = new Household(new Person("Synthetic", "Participant", LocalDate.of(1966, 1, 1)),
                new Person("Synthetic", "Spouse", LocalDate.of(1967, 1, 1)));
        var accounts = new AccountPortfolio(List.of(
                new TraditionalIRA("Original IRA", owner, new BigDecimal("500000")),
                new RothIRA("Roth IRA", owner, BigDecimal.ZERO),
                new CheckingAccount("Cash reserve", owner, new BigDecimal("20000"))));
        var assumptions = new PlanningAssumptions(BigDecimal.ZERO, BigDecimal.ZERO, 1, LocalDate.of(2026, 1, 1))
                .withStateTaxAssumptions(StateTaxAssumptions.simplified(state));
        var plan = new RetirementPlan(household, accounts, assumptions);
        plan.setFinancialCalculationMode(mode);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2026, new BigDecimal("40000"),
                RothConversionStopRule.NEVER, RothConversionStrategy.FIXED_AMOUNT,
                RothConversionFrequency.ONE_TIME, null));
        return plan;
    }

    private static void assertCashFundedConversion(ProjectionYear year, String expectedStateTax) {
        // 2026 joint. 40,000 - 32,200 deduction leaves 7,800 at 10%.
        var stateTax = new BigDecimal(expectedStateTax);
        var totalTax = new BigDecimal("780").add(stateTax);
        money("40000", year.getRothConversion(), "conversion");
        money("40000", year.getAdjustedGrossIncome(), "AGI");
        money("7800", year.getFederalTaxableIncome(), "federal base");
        money("780", year.getFederalIncomeTax(), "federal tax");
        money("0", year.getTaxableSocialSecurity(), "taxable Social Security");
        money(expectedStateTax, year.getStateIncomeTax(), "state tax");
        money("0", year.getRequiredMinimumDistribution(), "RMD");
        money("0", year.getEndingRetainedNonQualifiedAssets(), "retained cash");
        money(totalTax.toPlainString(), year.getTaxFundingWithdrawal(), "tax funding");
        var balances = year.getEndingAccountSnapshots();
        assertEquals(List.of("Original IRA", "Roth IRA", "Cash reserve"),
                balances.stream().map(b -> b.getAccount().getName()).toList());
        money("460000", balances.get(0).getEndingBalance(), "pretax closing");
        money("40000", balances.get(1).getEndingBalance(), "Roth closing");
        money(new BigDecimal("20000").subtract(totalTax).toPlainString(),
                balances.get(2).getEndingBalance(), "cash closing");
        money(new BigDecimal("520000").subtract(totalTax).toPlainString(),
                year.getEndingInvestableAssets(), "investable closing");
        money(new BigDecimal("405000").subtract(totalTax).toPlainString(),
                year.getAfterTaxEstateValue(), "estate after 25% haircut on closing IRA");
    }

    private static void money(String expected, BigDecimal actual, String field) {
        assertEquals(new BigDecimal(expected).setScale(2), actual.setScale(2, RoundingMode.HALF_UP), field);
    }
}
