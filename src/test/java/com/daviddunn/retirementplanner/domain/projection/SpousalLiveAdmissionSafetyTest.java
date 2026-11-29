package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.financial.*;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SpousalLiveAdmissionSafetyTest {
    @Test
    void failedFinalYearDeathRefreshKeepsFrozenLastSuccess() {
        var plan = fixture(DeathScenario.PRIMARY_DIES, AccountType.TRADITIONAL_IRA, 2037, "SPOUSE_AS_OWNER");
        var deathAssumptions = plan.getPlanningAssumptions();
        setBothSurvive(plan);
        var controller = new ApplicationController();
        controller.newPlan(plan);
        var acceptedYear = controller.getCurrentProjection().getYearAt(4);
        assertTrue(acceptedYear.getRequiredMinimumDistribution().signum() > 0);
        money("20000", acceptedYear.getRothConversion());
        var accepted = controller.getAcceptedProjectionSnapshot();
        plan.setPlanningAssumptions(deathAssumptions);
        controller.invalidateProjection();

        var refusal = assertThrows(SpousalIraRmdUnavailable.class, controller::getCurrentProjection);
        assertTrue(refusal.getMessage().contains("final projection year"));
        assertEquals(2037, refusal.year());
        assertEquals(accepted.id(), controller.getAcceptedProjectionSnapshot().id());
        money("20000", accepted.restoreProjection().getYearAt(4).getRothConversion());
        assertSame(deathAssumptions, plan.getPlanningAssumptions());
    }

    @ParameterizedTest
    @CsvSource({"INHERITED_TRADITIONAL_IRA", "INHERITED_ROTH_IRA"})
    void existingInheritedPositionRefusesEvenWithoutNewDeath(AccountType type) {
        var plan = fixture(DeathScenario.SPOUSE_DIES, type, 2036, "SPOUSE_AS_OWNER");
        setBothSurvive(plan);
        var controller = new ApplicationController();
        controller.newPlan(plan);
        var legacy = assertThrows(SpousalIraRmdUnavailable.class, controller::getCurrentProjection);
        assertTrue(legacy.getMessage().contains(type.toString()));
        plan.setRothConversionRequest(new RothConversionRequest(true, 2036, new BigDecimal("20000"), null,
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null,
                new RothConversionRequest.Scheduling(1, 2036, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR)));
        var engine = new ProjectionEngine();
        var versioned = assertThrows(SpousalIraRmdUnavailable.class, () -> engine.projectNormalWithRothScheduling(plan));
        assertTrue(versioned.getMessage().contains(type.toString()));
        var replay = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                engine.replayVersionedRothScheduling(plan)).projection();
        money("20000", replay.getYearAt(3).getRothConversion());
    }

    @Test
    void survivorOriginalAndZeroDeceasedPositionRemainUsableWithNoElection() {
        var plan = fixture(DeathScenario.SPOUSE_DIES, AccountType.INHERITED_ROTH_IRA, 2036, "NONE");
        var portfolio = plan.getAccountPortfolio();
        portfolio.removeAccount(portfolio.getAccounts().getFirst());
        portfolio.addAccount(new RothIRA("Empty deceased Roth", AccountOwnership.SPOUSE, BigDecimal.ZERO));
        var controller = new ApplicationController();
        controller.newPlan(plan);
        var year = controller.getCurrentProjection().getYearAt(3);
        money("20000", year.getRothConversion());
        assertEquals(1, year.getIncomeSources().stream().filter(row -> row.successorConversion().isPresent()
                || row.kind() == com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.ROTH_CONVERSION).count());
    }

    @ParameterizedTest
    @CsvSource({
            "SPOUSE_DIES, TRADITIONAL_IRA, 2036, SPOUSE_AS_OWNER",
            "PRIMARY_DIES, TRADITIONAL_IRA, 2036, NONE",
            "PRIMARY_DIES, TRADITIONAL_IRA, 2034, NONE",
            "PRIMARY_DIES, TRADITIONAL_IRA, 2037, SPOUSE_AS_BENEFICIARY",
            "SPOUSE_DIES, ROLLOVER_IRA, 2036, NONE",
            "PRIMARY_DIES, TRADITIONAL_403B, 2036, SPOUSE_AS_OWNER",
            "SPOUSE_DIES, INHERITED_TRADITIONAL_IRA, 2036, SPOUSE_AS_OWNER",
            "PRIMARY_DIES, INHERITED_ROTH_IRA, 2036, SPOUSE_AS_BENEFICIARY"
    })
    void liveControllerRefusesUnsupportedDeathRowsAndPreservesCertifiedOwnerRoute(
            DeathScenario scenario, AccountType type, int deathYear, String election) {
        var plan = fixture(scenario, type, deathYear, election);
        var controller = new ApplicationController();
        controller.newPlan(plan);
        if (scenario == DeathScenario.SPOUSE_DIES && type == AccountType.TRADITIONAL_IRA) {
            var year = controller.getCurrentProjection().getYearAt(deathYear - 2033);
            money("0", year.getRothConversion());
        } else {
            var refusal = assertThrows(SpousalIraRmdUnavailable.class, controller::getCurrentProjection);
            assertEquals(SpousalIraRmdUnavailable.Reason.UNSUPPORTED_POLICY_OR_ACCOUNT, refusal.reason());
            assertTrue(refusal.getMessage().contains(type.toString()), refusal.getMessage());
            assertNull(controller.getAcceptedProjectionSnapshot());
        }
    }

    private static RetirementPlan fixture(DeathScenario scenario, AccountType type, int deathYear, String election) {
        var base = SpousalIraRmdExecutionTest.fixture(scenario, deathYear, "0", "0", false);
        var deceased = scenario == DeathScenario.PRIMARY_DIES ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var portfolio = new AccountPortfolio();
        var balance = new BigDecimal("246000");
        var inherited = new InheritedAccountInformation(LocalDate.of(1940, 1, 1),
                LocalDate.of(2024, 1, 1), BeneficiaryRelationship.SPOUSE);
        Account source = switch (type) {
            case TRADITIONAL_IRA -> new TraditionalIRA("Source", deceased, balance);
            case ROLLOVER_IRA -> new RolloverIRA("Source", deceased, balance);
            case TRADITIONAL_403B -> new Traditional403B("Source", deceased, balance);
            case INHERITED_TRADITIONAL_IRA -> new InheritedTraditionalIRA("Source", deceased, balance, inherited);
            case INHERITED_ROTH_IRA -> new InheritedRothIRA("Source", deceased, balance, inherited);
            default -> throw new AssertionError(type);
        };
        portfolio.addAccount(source);
        var conversionOwner = RothConversionEligibilityPolicy.isSupportedPretaxSource(type)
                ? deceased : (deceased == AccountOwnership.PRIMARY ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY);
        if (conversionOwner != deceased) {
            portfolio.addAccount(new TraditionalIRA("Survivor original", conversionOwner, new BigDecimal("246000")));
        }
        portfolio.addAccount(new RothIRA("Destination", conversionOwner, BigDecimal.ZERO));
        portfolio.addAccount(new CheckingAccount("Reserve", AccountOwnership.JOINT, new BigDecimal("1000000")));
        var assumptions = base.getPlanningAssumptions();
        var plan = new RetirementPlan(base.getHousehold(), portfolio, assumptions.withEconomicAssumptions(
                assumptions.getEconomicAssumptions().withSpousalInheritance(election.equals("NONE") ? null
                        : new SpousalInheritanceAssumption(SpousalInheritanceAssumption.Treatment.valueOf(election)))));
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        plan.setRothConversionRequest(new RothConversionRequest(true, deathYear, new BigDecimal("20000"), null,
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null));
        return plan;
    }

    private static void setBothSurvive(RetirementPlan plan) {
        var old = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(old.getEconomicAssumptions(), old.getTaxAssumptions(),
                old.getWithdrawalAssumptions(), new DeathScenarioAssumptions(DeathScenario.BOTH_SURVIVE, null),
                old.getProjectionLengthYears(), old.getProjectionStartDate(), old.getStateTaxAssumptions()));
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> "Expected " + expected + ", got " + actual);
    }
}
