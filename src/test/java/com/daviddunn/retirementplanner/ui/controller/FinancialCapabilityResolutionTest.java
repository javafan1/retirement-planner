package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.FinancialCapabilityResolution;
import com.daviddunn.retirementplanner.app.projection.FinancialCapabilityResolution.*;
import com.daviddunn.retirementplanner.app.projection.TaxPolicyResolution;
import com.daviddunn.retirementplanner.domain.model.DeathScenario;
import com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption.Treatment;
import com.daviddunn.retirementplanner.domain.projection.FederalRetirementCapability.Profile;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class FinancialCapabilityResolutionTest {
    @TempDir Path directory;
    private CompatibilityFixtures fixtures;

    @BeforeEach
    void setup() throws Exception {
        fixtures = new CompatibilityFixtures(directory);
    }

    private FinancialCapabilityResolution resolve(String id) throws Exception {
        var scenario = fixtures.create(id);
        return Inputs.capture(scenario.plan(), scenario.enabled()).resolve();
    }

    @ParameterizedTest
    @CsvSource({
            "all18Owner, PRIMARY_DIES, SPOUSE_AS_OWNER",
            "all18Ben, PRIMARY_DIES, SPOUSE_AS_BENEFICIARY",
            "all18SpouseDiesOwner, SPOUSE_DIES, SPOUSE_AS_OWNER",
            "all18SpouseDiesBen, SPOUSE_DIES, SPOUSE_AS_BENEFICIARY"
    })
    void boundedSelectionPrecedesRothAndEmployerProfiles(String fixture, DeathScenario death,
            Treatment election) throws Exception {
        var legacy = resolve("L03-FL-" + fixture);
        var independent = resolve("I02-FL-" + fixture);
        assertEquals(legacy.policy().prospective(), independent.policy().prospective());
        assertEquals(18, legacy.facts().accounts().stream().map(AccountFact::product).distinct().count());
        assertEquals(death, legacy.facts().inheritance().deathScenario());
        assertEquals(election, legacy.federal().orElseThrow().retirement().election());
        assertEquals(Profile.BOUNDED_NIIT, legacy.federal().orElseThrow().profile());
        assertEquals(Niit.BOUNDED, legacy.niit());
        assertEquals(Boundary.EXECUTION_REQUIRED, legacy.boundary());
        assertEquals(Entry.INDEPENDENT, independent.entry());
        assertEquals(Niit.BOUNDED, independent.niit());
        assertEquals(Profile.BOUNDED_NIIT, independent.federal().orElseThrow().profile());
        assertEquals(Boundary.EXECUTION_REQUIRED, independent.boundary());
        assertEquals(legacy.federal(), independent.federal());
    }

    @ParameterizedTest
    @CsvSource({
            "I01, OFF, EXPLICIT_OFF, EXECUTION_REQUIRED",
            "I02, OFF, STRICT, EXECUTION_REQUIRED",
            "I03, ESTIMATOR, EXPLICIT_OFF, EXECUTION_REQUIRED",
            "I04, ESTIMATOR, STRICT, EXECUTION_REQUIRED",
            "I05, INDIVIDUAL, EXPLICIT_OFF, EXECUTION_REQUIRED",
            "I06, INDIVIDUAL, STRICT, EXECUTION_REQUIRED"
    })
    void independentOverridesPreference(String route, State state, Niit niit, Boundary boundary) throws Exception {
        var plan = fixtures.create(route + "-MI-single").plan();
        var decision = Inputs.capture(plan, null).resolve();
        assertEquals(decision, Inputs.capture(plan, true).resolve());
        assertEquals(decision, Inputs.capture(plan, false).resolve());
        assertEquals(state, decision.state());
        assertEquals(niit, decision.niit());
        assertEquals(boundary, decision.boundary());
        assertFalse(decision.facts().inheritance().spousePresent());
    }

    @ParameterizedTest
    @CsvSource({
            "L03-MI-reportedOwner, IRA",
            "L03-MI-product-SEP_IRA-PRIMARY, SEP_SIMPLE",
            "L03-MI-successPrimaryDiesRmdLateReserveComboOwner-TRADITIONAL_401K-PRIMARY, PRETAX_EMPLOYER",
            "L03-MI-product-ROTH_403B-PRIMARY, DESIGNATED_ROTH",
            "L03-FL-positive, BOUNDED_NIIT",
            "L03-FL-positiveClean, ORDINARY",
            "L03-FL-singleSurplusGrow, ORDINARY",
            "L03-FL-singleCashGrow, BOUNDED_NIIT"
    })
    void federalPrecedence(String id, Profile profile) throws Exception {
        var decision = resolve(id);
        assertEquals(profile, decision.federal().orElseThrow().profile());
        assertEquals(profile == Profile.ORDINARY ? Evidence.ORDINARY_ANNUAL : Evidence.FROZEN_FEDERAL,
                decision.requiredEvidence());
    }

    @ParameterizedTest
    @CsvSource({
            "L02-CA-noReview, ESTIMATOR_REVIEW",
            "L02-CA-reviewDraft, ESTIMATOR_REVIEW",
            "I03-CA-reviewMismatch, ESTIMATOR_REVIEW",
            "L02-CA-estCA, EXECUTION_REQUIRED",
            "I05-FL-single, EXECUTION_REQUIRED",
            "I05-FL-positive, EXECUTION_REQUIRED",
            "I05-IL-positive, CONFIGURATION",
            "I06-FL-single, EXECUTION_REQUIRED",
            "I05-AR-single, CONFIGURATION",
            "L04-CA-single, JURISDICTION",
            "L03-FL-missingElection, RETIREMENT",
            "L03-MI-successPrimaryDiesRmdPostReserveDestinationOwner-ROTH_401K-PRIMARY, RETIREMENT",
            "L01-MI-successPrimaryDiesRmdOwner-ROTH_401K-PRIMARY, RETIREMENT",
            "L01-MI-product-INHERITED_ROTH_IRA-PRIMARY, RETIREMENT",
            "L01-MI-product-INHERITED_TRADITIONAL_IRA-PRIMARY, RETIREMENT",
            "L01-MI-couplePrimaryDiesOldRmd, RETIREMENT",
            "L03-FL-singlePensionClass, SOURCE",
            "L03-FL-singleCondAge, SOURCE",
            "L01-FL-couplePrimaryDiesCondAge, SOURCE",
            "L01-FL-couplePrimaryDiesNoExposureCondAge, EXECUTION_REQUIRED"
    })
    void distinguishesKnownPrerequisitesFromPendingExecution(String id, Boundary boundary) throws Exception {
        assertEquals(boundary, resolve(id).boundary());
    }

    @Test
    void absenceAndImplicitNiitDoNotManufactureLegacyIntent() throws Exception {
        var scenario = fixtures.create("U01-FL-annuity");
        assertEquals(Boundary.PREFERENCE, Inputs.capture(scenario.plan(), null).resolve().boundary());
        var implicit = Inputs.capture(scenario.plan(), false).resolve();
        assertTrue(implicit.policy().rawMode().isEmpty());
        assertEquals(Niit.STRICT, implicit.niit());
        assertEquals(Niit.LEGACY_OMITTED, resolve("U01-MI-single").niit());
        assertEquals(State.SHARED_ZERO, resolve("U02-FL-single").state());
        assertEquals(State.ARKANSAS, resolve("U02-AR-single").state());
    }

    @Test
    void frozenRequestSurvivesSubsequentEdits() throws Exception {
        var plan = fixtures.create("L03-FL-singleBroker").plan();
        var original = CompleteProjectionSnapshot.freeze(plan);
        var inputs = Inputs.capture(plan, false);
        var before = inputs.resolve();
        assertEquals(original, CompleteProjectionSnapshot.freeze(plan));
        assertThrows(UnsupportedOperationException.class, () -> before.facts().accounts().clear());
        plan.getAccountPortfolio().getAccounts().getLast().setCurrentBalance(BigDecimal.ZERO);
        assertEquals(before, inputs.resolve());
        assertEquals(Niit.BOUNDED, before.niit());
        assertEquals(Niit.STRICT, Inputs.capture(plan, false).resolve().niit());
    }

    @Test
    void freshAssessmentCannotReplaceOrReinterpretAcceptedEvidence() throws Exception {
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var scenario = fixtures.create("L03-FL-all18Owner");
            var controller = session.controller;
            var preference = controller.getSettingsService().taxPreference();
            var first = Inputs.capture(scenario.plan(), false).resolve();
            assertNull(controller.getAcceptedProjectionSnapshot());
            Map<String, Object> result = session.observe("L03-FL-all18Owner", scenario);
            assertEquals(9, result.get("authority"));
            var accepted = controller.getAcceptedProjectionSnapshot();
            var historical = TaxPolicyResolution.historical(accepted);
            assertEquals(first, Inputs.capture(scenario.plan(), false).resolve());
            assertNotEquals(first.entry(), Inputs.capture(scenario.plan(), true).resolve().entry());
            assertSame(accepted, controller.getAcceptedProjectionSnapshot());
            assertEquals(historical, TaxPolicyResolution.historical(accepted));
            assertEquals(preference, controller.getSettingsService().taxPreference());
        }
    }
}
