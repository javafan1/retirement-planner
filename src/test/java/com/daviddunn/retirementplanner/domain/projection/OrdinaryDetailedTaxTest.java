package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxCalculationStatus;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxUnavailableException;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxUnavailableReason;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class OrdinaryDetailedTaxTest {
    @TempDir Path scratch;

    private ProjectionExecutionResult execute(RetirementPlan plan) {
        return IndependentTaxProjection.executeFrozen(plan, BasicEstimatedGovernmentRules.captureBundled().rules(), null);
    }

    // Ordinary 2026/27 controls from the B2-G reverse probes, plus the existing Michigan control.
    @ParameterizedTest
    @CsvSource({"AZ,261.95,261.95", "NC,904.05,786.08", "VA,493.04,469.18", "OK,581.35,581.35", "AL,1172.85,1173.11",
            "MI,0,0", "IL,0,0", "PA,0,0", "IA,0,0", "KY,0,0", "GA,0,0", "MS,0,0",
            "FL,0,0", "AK,0,0", "NV,0,0", "NH,0,0", "SD,0,0", "TN,0,0", "TX,0,0", "WY,0,0"})
    void explicitSettlementRetainsActualStateAndAccountDebits(StateTaxJurisdiction residence,
            BigDecimal firstTax, BigDecimal secondTax) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, "I05null-" + residence.name() + "-single");
        var before = CompleteProjectionSnapshot.freeze(plan);
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class, execute(plan));
        assertNull(result.federalOnly());
        assertEquals(2, result.completedYears().size());
        for (var year : result.completedYears()) {
            var state = year.stateTaxCalculation().orElseThrow();
            assertFalse(year.stateLocalTaxesDisabled());
            assertTrue(year.basicEstimatedStateTax().isEmpty());
            assertEquals(residence, state.jurisdiction());
            assertEquals(StateTaxCalculationStatus.CALCULATED, state.calculationStatus());
            assertEquals(0, (year.getCalendarYear() == 2026 ? firstTax : secondTax).compareTo(state.incomeTax()));
            assertEquals(0, year.getAdjustedGrossIncome().compareTo(year.getModifiedAdjustedGrossIncome()));
            assertEquals(0, new BigDecimal("2434.80").compareTo(year.getAnnualMedicarePremium()));
            assertEquals(0, year.getPortfolioWithdrawal().compareTo(year.getAnnualExpenses()
                    .add(year.getAnnualMedicarePremium()).add(year.getTaxFundingWithdrawal())));
            var due = year.getFederalIncomeTax().add(state.incomeTax());
            assertTrue(due.subtract(year.getTaxFundingWithdrawal()).abs().compareTo(new BigDecimal("0.01")) <= 0);
            var sources = year.getIncomeSources();
            assertEquals(List.of(IncomeSourceAttribution.Purpose.CASH_FLOW, IncomeSourceAttribution.Purpose.TAX_FUNDING),
                    sources.stream().map(IncomeSourceAttribution::purpose).toList());
            assertEquals(0, year.getTaxFundingWithdrawal().compareTo(sources.getLast().grossAmount()));
            for (var source : sources) {
                assertEquals(IncomeSourceAttribution.Kind.ORDINARY_RETIREMENT_WITHDRAWAL, source.kind());
                assertEquals(AccountOwnership.PRIMARY, source.owner().orElseThrow());
                assertEquals(AccountType.TRADITIONAL_IRA, source.account().orElseThrow().type());
                assertTrue(source.niit().isEmpty() && source.calculationMode().isEmpty());
            }
        }
        assertEquals(before, CompleteProjectionSnapshot.freeze(plan));
    }

    @Test
    void detailedOptionsUseTheSameWorkerWithoutAdoptingLegacyPlans() throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, "I05bas-NC-single");
        var options = plan.getIndependentTaxPolicy().options();
        var direct = IndependentTaxProjection.execute(plan, options);
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class, direct.outcome());
        var frozen = assertInstanceOf(ProjectionExecutionResult.Completed.class, execute(plan));
        assertEquals(frozen.completedYears().getFirst().stateTaxCalculation(),
                result.completedYears().getFirst().stateTaxCalculation());
        assertEquals(frozen.completedYears().getLast().getEndingInvestableAssets(),
                result.completedYears().getLast().getEndingInvestableAssets());
        var legacy = CompatibilityFixtures.planForResults(scratch, "U02-NC-single");
        assertThrows(UnsupportedOperationException.class, () -> IndependentTaxProjection.execute(legacy, options));
        assertNull(legacy.getIndependentTaxPolicy());
    }

    @Test
    void partialFirstYearAndLaterRmdKeepDetailedSettlement() throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, "I05bas-AZ-singleGrow");
        var p = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(p.getEconomicAssumptions(), p.getTaxAssumptions(),
                p.getWithdrawalAssumptions(), p.getDeathScenarioAssumptions(), 11, LocalDate.of(2026, 7, 1),
                p.getStateTaxAssumptions()));
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class, execute(plan));
        var first = result.completedYears().getFirst();
        var last = result.completedYears().getLast();
        assertTrue(first.getAnnualExpenses().compareTo(new BigDecimal("30000")) < 0);
        assertTrue(first.getInvestmentGrowth().compareTo(new BigDecimal("20000")) < 0);
        assertEquals(2036, last.getCalendarYear());
        assertTrue(last.getRmdDistributedInProjection().signum() > 0);
        assertEquals(StateTaxJurisdiction.AZ, last.stateTaxCalculation().orElseThrow().jurisdiction());
    }

    @Test
    void actualPennsylvaniaQualificationStillRequired() throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, "I05-PA-singleYoung");
        var failure = assertThrows(StateTaxUnavailableException.class, () -> execute(plan));
        assertTrue(failure.result().unavailableReasons().contains(StateTaxUnavailableReason.MISSING_DISTRIBUTION_BASIS));
        assertTrue(failure.result().estimatedIncomeTax().isEmpty());
    }

    @ParameterizedTest
    @ValueSource(strings = {"I05-GA-couplePrimaryDies", "I05-FL-coupleSpouseDies"})
    void originalIraPairUsesTheExistingSuccessionProfile(String id) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, id);
        IndependentTaxProjection.requireDetailedProfile(plan);
        assertEquals(DetailedRetirementProfile.DIRECT_IRA, DetailedRetirementProfile.select(plan).orElseThrow());
        var done = assertInstanceOf(ProjectionExecutionResult.Completed.class, execute(plan));
        assertEquals(0, new BigDecimal("863611.98").compareTo(done.completedYears().getLast().getEndingInvestableAssets()));
    }

    @Test
    void openingDistributionDoesNotInheritOrdinaryAdmission() throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, "I05-AZ-single");
        plan.getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(
                new OpeningRmdAccountData(2026, new BigDecimal("500000"), BigDecimal.ZERO));
        assertThrows(UnsupportedOperationException.class, () -> execute(plan));
    }

    @ParameterizedTest
    @ValueSource(strings = {"I05-IL-positive", "I05-IL-positiveBelow", "I05-IL-positivePension", "I05-FL-singlePension",
            "I05-PA-singleSS", "I05-IL-singleBroker", "I05-NC-singleCondDate", "I05-AL-singleConvert",
            "I05-AZ-singleSched", "I05-GA-couplePrimaryDiesRmdConvert", "I05-FL-coupleSpouseDiesRmdConvert",
            "I05-IA-product-SEP_IRA-PRIMARY", "I05-AL-product-TRADITIONAL_401K-PRIMARY",
            "I05-AL-product-ROLLOVER_IRA-PRIMARY", "I05-AR-single", "I05-CA-single"})
    void advancedModeCannotBypassProfile(String id) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, id);
        assertThrows(UnsupportedOperationException.class, () -> IndependentTaxProjection.requireDetailedProfile(plan));
        assertThrows(UnsupportedOperationException.class, () -> execute(plan));
    }
}
