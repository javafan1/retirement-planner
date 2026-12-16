package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.benefit.NonqualifiedAnnuityAdmission;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules;
import com.daviddunn.retirementplanner.domain.tax.NiitUnsupportedInputException;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class FederalSuccessionCapabilityTest {
    @TempDir Path scratch;

    @ParameterizedTest
    @ValueSource(strings = {"I02", "I02bas"})
    void independentElectionDoesNotBorrowLegacyPricing(String route) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, route + "-MI-scheduledBen");
        var raw = plan.getFinancialCalculationMode();
        var government = BasicEstimatedGovernmentRules.captureBundled();
        var niit = FrozenNiitRules.captureBundled();
        assertThrows(IllegalArgumentException.class, () -> new ProjectionEngine().projectFederalOnly(plan));
        var run = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                IndependentTaxProjection.executeFrozen(plan, government.rules(), niit));
        assertTrue(run.federalOnly().modelsNiit());
        assertEquals(raw, plan.getFinancialCalculationMode());
        var first = run.completedYears().getFirst();
        assertEquals(0, new BigDecimal("2840").compareTo(first.getFederalIncomeTax()));
        var obligation = run.completedYears().getLast().beneficiaryIraRmd();
        assertEquals(2041, obligation.firstDistributionYear());
        assertEquals(0, new BigDecimal("768000").compareTo(obligation.priorBalance()));
        assertEquals(0, new BigDecimal("18").compareTo(obligation.divisor()));
        assertEquals(0, new BigDecimal("42666.67").compareTo(obligation.requiredAmount()));
        assertTrue(run.completedYears().stream().flatMap(year -> year.getIncomeSources().stream())
                .noneMatch(source -> source.calculationMode().isPresent()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"MI-all18Owner", "MI-all18Ben", "FL-all18Owner", "FL-all18Ben",
            "FL-all18SpouseDiesOwner", "FL-all18SpouseDiesBen"})
    void strictCannotSubstituteForBounded(String profile) throws Exception {
        var independent = CompatibilityFixtures.planForResults(scratch, "I02-" + profile);
        var legacy = CompatibilityFixtures.planForResults(scratch, "L03-" + profile);
        var engine = new ProjectionEngine();
        assertFalse(engine.requiresBoundedFederalNiit(independent));
        assertTrue(engine.requiresBoundedFederalNiit(legacy));
        var missing = assertThrows(NiitUnsupportedInputException.class,
                () -> NonqualifiedAnnuityAdmission.requireSupported(independent, false, true));
        assertTrue(missing.getMessage().contains("Brokerage"));
        assertDoesNotThrow(() -> NonqualifiedAnnuityAdmission.requireBoundedFederalSupported(legacy));
        assertThrows(IllegalArgumentException.class, () -> CompleteProjectionSnapshot.freezeAdvancedBoundedNiit(
                CompleteProjectionSnapshot.freeze(independent)));
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                CompleteProjectionSnapshot.freezeAdvancedBoundedNiit(CompleteProjectionSnapshot.freeze(legacy)).execute());
        assertEquals(0, new BigDecimal(profile.endsWith("Ben") ? "103405.39" : "92035.59")
                .compareTo(result.completedYears().getLast().getRequiredMinimumDistribution()));
    }

    @ParameterizedTest
    @ValueSource(strings = {"I02-MI-couplePrimaryDiesCondDeath", "I02-MI-couplePrimaryDiesPension",
            "I02-MI-couplePrimaryDiesBroker", "I02-MI-coupleSpouseDiesCondDeathLump"})
    void strictRetainsSourceRefusals(String id) throws Exception {
        var plan = CompatibilityFixtures.planForResults(scratch, id);
        assertThrows(NiitUnsupportedInputException.class,
                () -> NonqualifiedAnnuityAdmission.requireSupported(plan, false, true));
        assertThrows(SpousalIraRmdUnavailable.class, () -> IndependentTaxProjection.executeFrozen(plan,
                BasicEstimatedGovernmentRules.captureBundled().rules(), FrozenNiitRules.captureBundled()));
    }
}
