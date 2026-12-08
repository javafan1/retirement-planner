package com.daviddunn.retirementplanner.domain.roth;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.SpousalInheritancePlanningEvidence;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.*;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.*;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

class SurvivorIraRothExecutionTest {
    private static final RothRmdSchedulingPolicy CONTINUE = RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR;

    @ParameterizedTest
    @EnumSource(RothRmdSchedulingPolicy.class)
    void emptyDeceasedRetirementInventoryPreservesSurvivorRmdAndFrozenConversion(RothRmdSchedulingPolicy policy) {
        for (boolean spouseDies : new boolean[]{false, true}) {
            for (boolean ownerElection : new boolean[]{false, true}) {
                var plan = fixture(2035, 1964, 1960, "0", "246000", ownerElection, spouseDies);
                var deceased = spouseDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
                var survivor = spouseDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
                var portfolio = plan.getAccountPortfolio();
                portfolio.getAccounts().stream().filter(account -> account.getOwnership() == deceased)
                        .toList().forEach(portfolio::removeAccount);
                portfolio.getAccounts().getFirst().setOpeningRmdAccountData(
                        new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                                2035, new BigDecimal("246000"), BigDecimal.ZERO, true));
                for (boolean explicitSources : new boolean[]{false, true}) {
                    apply(plan, 2035, 2036, "20000", policy, explicitSources);
                    assertFalse(ProjectionEngine.requestsAppliedSpousalIraRmd(plan));
                    var historical = LegacyDetailedStateHistoryFixture.capture(plan, java.util.UUID.randomUUID());
                    var projection = historical.restoreProjection();
                    assertNotNull(projection);
                    var year = projection.getYearAt(0);
                    money("10000", year.getRmdDistributedInProjection());
                    boolean converts = policy == CONTINUE;
                    money(converts ? "20000" : "0", year.getRothConversion());
                    money(converts ? "216000" : "236000", year.getEndingAccountSnapshots().get(0).getEndingBalance());
                    money(converts ? "50000" : "30000", year.getEndingAccountSnapshots().get(1).getEndingBalance());
                    var receipts = year.getIncomeSources().stream()
                            .filter(row -> row.kind() == IncomeSourceAttribution.Kind.ROTH_CONVERSION).toList();
                    assertEquals(converts ? 1 : 0, receipts.size());
                    for (var receipt : receipts) {
                        assertEquals(survivor, receipt.owner().orElseThrow());
                        assertEquals(survivor, receipt.account().orElseThrow().owner());
                        assertEquals(survivor, receipt.destination().orElseThrow().owner());
                        assertTrue(receipt.successorConversion().isEmpty());
                    }
                    money(converts ? "20000" : "0", historical
                            .restoreProjection().getYearAt(0).getRothConversion());
                }
            }
        }
    }

    @ParameterizedTest
    @EnumSource(value = AccountType.class, names = {"ROTH_IRA", "ROLLOVER_IRA", "TRADITIONAL_401K", "TRADITIONAL_403B"})
    void mixedRetirementFamiliesStillRequireSeparateSuccessionTreatment(AccountType type) {
        var plan = fixture(2040, 1960, 1965, "808000", "0", true);
        plan.getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(
                new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                        2040, new BigDecimal("808000"), BigDecimal.ZERO, true));
        var amount = new BigDecimal("1000");
        var owner = AccountOwnership.PRIMARY;
        var additional = switch (type) {
            case ROTH_IRA -> new RothIRA("Additional Roth", owner, amount);
            case ROLLOVER_IRA -> new RolloverIRA("Additional rollover", owner, amount);
            case TRADITIONAL_401K -> new Traditional401K("Additional 401(k)", owner, amount);
            case TRADITIONAL_403B -> new Traditional403B("Additional 403(b)", owner, amount);
            default -> throw new AssertionError(type);
        };
        plan.getAccountPortfolio().addAccount(additional);
        apply(plan, 2041, 2041, "20000", CONTINUE, false);
        var refusal = assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                () -> new ProjectionEngine().projectNormalWithRothScheduling(plan));
        var selected = type == AccountType.TRADITIONAL_401K ? type : AccountType.TRADITIONAL_IRA;
        var excluded = type == AccountType.TRADITIONAL_401K ? AccountType.TRADITIONAL_IRA : type;
        assertTrue(refusal.getMessage().contains("selected " + selected + " route"), refusal.getMessage());
        assertTrue(refusal.getMessage().contains("additional deceased-owned account type: " + excluded), refusal.getMessage());
    }

    @Test
    void finalYearDeathAllowsEmptyInventoryButStillRefusesAnUnsupportedSource() {
        var plan = fixture(2033, 1968, 1964, "0", "100000", false, true);
        var portfolio = plan.getAccountPortfolio();
        portfolio.getAccounts().stream().filter(account -> account.getOwnership() == AccountOwnership.SPOUSE)
                .toList().forEach(portfolio::removeAccount);
        setDeathScenario(plan, new DeathScenarioAssumptions(DeathScenario.SPOUSE_DIES, 2035));
        apply(plan, 2035, 2035, "20000", CONTINUE, true);
        var finalYear = run(plan).getYearAt(2);
        money("0", finalYear.getRequiredMinimumDistribution());
        money("20000", finalYear.getRothConversion());
        money("80000", finalYear.getEndingAccountSnapshots().getFirst().getEndingBalance());
        portfolio.addAccount(new RolloverIRA("Unsupported decedent rollover", AccountOwnership.SPOUSE,
                new BigDecimal("25000")));
        var refusal = assertThrows(RothConversionRequest.SchedulingUnavailable.class, () -> run(plan));
        assertEquals(1, refusal.inheritanceAdmission().orElseThrow().deceasedAccountTypes().get(AccountType.ROLLOVER_IRA));
    }

    @ParameterizedTest
    @EnumSource(SpousalInheritanceAssumption.Treatment.class)
    void deathYearMinimumCoversBothOrdinaryIrasAlongsideTaxableHoldings(
            SpousalInheritanceAssumption.Treatment election) {
        for (boolean spouseDies : new boolean[]{false, true}) {
            var plan = fixture(2040, 1960, 1965, "404000", "0",
                    election == SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER, spouseDies);
            var portfolio = plan.getAccountPortfolio();
            var first = portfolio.getAccounts().getFirst();
            portfolio.removeAccount(portfolio.getAccounts().get(1));
            var second = new TraditionalIRA("Second decedent IRA", first.getOwnership(), new BigDecimal("404000"));
            portfolio.addAccount(second);
            portfolio.addAccount(new CheckingAccount("Decedent cash", first.getOwnership(), new BigDecimal("25000")));
            for (var source : java.util.List.of(first, second)) {
                source.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                        2040, new BigDecimal("404000"), BigDecimal.ZERO, true));
            }
            apply(plan, 2040, 2040, "20000", CONTINUE, false);
            var year = run(plan).getYearAt(0);
            money("40000", year.getRequiredMinimumDistribution());
            money("40000", year.getRmdDistributedInProjection());
            money("0", year.getRothConversion());
            money("768000", year.getEndingAccountSnapshots().getFirst().getEndingBalance()
                    .add(year.getEndingAccountSnapshots().get(4).getEndingBalance()));
        }
    }

    @Test
    void effectiveYearMovesOnlyEligiblePrincipalAndCertifiesFrozenGraph() {
        var plan = fixture(2030, 1968, 1964, "500000", "0", true);
        apply(plan, 2030, 2031, "40000", CONTINUE, true);
        var historical = LegacyDetailedStateHistoryFixture.capture(plan, java.util.UUID.randomUUID());
        var projection = historical.restoreProjection();
        money("0", projection.getYearAt(0).getRothConversion());
        var year = projection.getYearAt(1);
        money("40000", year.getRothConversion());
        money("460000", year.getEndingAccountSnapshots().get(0).getEndingBalance());
        money("0", year.getEndingAccountSnapshots().get(2).getEndingBalance());
        money("70000", year.getEndingAccountSnapshots().get(3).getEndingBalance());
        money("40000", year.getAdjustedGrossIncome());
        var receipt = year.getIncomeSources().stream().filter(row -> row.kind() == IncomeSourceAttribution.Kind.ROTH_CONVERSION)
                .findFirst().orElseThrow();
        assertEquals(AccountOwnership.SPOUSE, receipt.owner().orElseThrow());
        assertEquals(AccountOwnership.PRIMARY, receipt.account().orElseThrow().owner());
        assertEquals(AccountOwnership.SPOUSE, receipt.destination().orElseThrow().owner());
        assertEquals(LocalDate.of(2031, 1, 1), receipt.successorConversion().orElseThrow()
                .spouseAsOwnerEffectiveDate().orElseThrow());
        var frozen = historical;
        assertTrue(frozen.provenance().contains("FL-BASIC-SURVIVOR-ROTH-SOURCES-V1"));
        money("40000", frozen.restoreProjection().getYearAt(1).getRothConversion());
        assertThrows(IllegalArgumentException.class, () -> restore(frozen, frozen.inputsDocument(),
                frozen.provenance().replace("; roth-sources=FL-BASIC-SURVIVOR-ROTH-SOURCES-V1", "")));
        assertThrows(IllegalArgumentException.class, () -> restore(frozen, frozen.inputsDocument(),
                frozen.provenance().replace("FL-BASIC-SURVIVOR-ROTH-SOURCES-V1", "FL-BASIC-SURVIVOR-ROTH-SOURCES-V12")));

        apply(plan, 2030, 2031, "39000", CONTINUE, true);
        String forged = CompleteProjectionSnapshot.freeze(plan);
        String provenance = forgedProvenance(plan, forged, frozen.annual());
        assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                () -> restore(frozen, forged, provenance));
        apply(plan, 2030, 2031, "40000", CONTINUE, false);
        var originalScope = CompleteProjectionSnapshot.freeze(plan);
        var originalProvenance = forgedProvenance(plan, originalScope, frozen.annual());
        assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                () -> restore(frozen, originalScope, originalProvenance));

        apply(plan, 2032, 2032, "40000", CONTINUE, true);
        var changedSchedule = CompleteProjectionSnapshot.freeze(plan);
        assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                () -> restore(frozen, changedSchedule, forgedProvenance(plan, changedSchedule, frozen.annual())));

        apply(plan, 2030, 2031, "40000", CONTINUE, true);
        var assumptions = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(assumptions.getEconomicAssumptions(),
                assumptions.getTaxAssumptions(), assumptions.getWithdrawalAssumptions(),
                new DeathScenarioAssumptions(DeathScenario.PRIMARY_DIES, 2031), 3, assumptions.getProjectionStartDate(),
                assumptions.getStateTaxAssumptions()));
        var changedDate = CompleteProjectionSnapshot.freeze(plan);
        assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                () -> restore(frozen, changedDate, forgedProvenance(plan, changedDate, frozen.annual())));
    }

    @ParameterizedTest
    @EnumSource(RothRmdSchedulingPolicy.class)
    void householdMinimumPrecedesConversionAndRemainsSeparate(RothRmdSchedulingPolicy policy) {
        var plan = fixture(2034, 1963, 1960, "246000", "0", true);
        apply(plan, 2035, 2035, "20000", policy, true);
        var year = run(plan).getYearAt(1);
        money("10000", year.getRequiredMinimumDistribution());
        money(policy == CONTINUE ? "20000" : "0", year.getRothConversion());
        money(policy == CONTINUE ? "216000" : "236000", year.getEndingAccountSnapshots().getFirst().getEndingBalance());
        money(policy == CONTINUE ? "30000" : "10000", year.getAdjustedGrossIncome());
    }

    @Test
    void originalSourcePriorityAndExhaustion() {
        var plan = fixture(2030, 1968, 1964, "100000", "15000", true);
        apply(plan, 2031, 2031, "40000", CONTINUE, true);
        var year = run(plan).getYearAt(1);
        money("75000", year.getEndingAccountSnapshots().get(0).getEndingBalance());
        money("0", year.getEndingAccountSnapshots().get(1).getEndingBalance());
        money("70000", year.getEndingAccountSnapshots().get(3).getEndingBalance());

        var depleted = fixture(2030, 1968, 1964, "5000", "10000", true);
        apply(depleted, 2031, 2031, "30000", CONTINUE, true);
        year = run(depleted).getYearAt(1);
        money("30000", year.getRequestedRothConversion());
        money("15000", year.getRothConversion());
        money("15000", year.getRothConversionShortfall());
        money("0", year.getEndingAccountSnapshots().get(0).getEndingBalance());
        money("0", year.getEndingAccountSnapshots().get(1).getEndingBalance());
    }

    @Test
    void postRbdDeathPaysDeathYearMinimumBeforeReverseDirectionSuccession() {
        var plan = fixture(2040, 1960, 1965, "808000", "0", true, true);
        var source = plan.getAccountPortfolio().getAccounts().getFirst();
        source.setOpeningRmdAccountData(new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(
                2040, new BigDecimal("808000"), BigDecimal.ZERO, true));
        plan.getAccountPortfolio().removeAccount(plan.getAccountPortfolio().getAccounts().get(1));
        apply(plan, 2040, 2041, "20000", CONTINUE, true);
        var projection = run(plan);
        money("40000", projection.getYearAt(0).getRequiredMinimumDistribution());
        money("0", projection.getYearAt(0).getRothConversion());
        var year = projection.getYearAt(1);
        money("20000", year.getRothConversion());
        var receipt = year.getIncomeSources().stream().filter(row -> row.successorConversion().isPresent()).findFirst().orElseThrow();
        assertEquals(AccountOwnership.PRIMARY, receipt.owner().orElseThrow());
        assertEquals(AccountOwnership.SPOUSE, receipt.account().orElseThrow().owner());
        assertEquals(AccountOwnership.PRIMARY, receipt.destination().orElseThrow().owner());
    }

    @Test
    void legacyPolicyAndBeneficiaryTreatmentCannotSupplySuccessorConversion() {
        var owner = fixture(2030, 1968, 1964, "100000", "0", true);
        apply(owner, 2031, 2031, "20000", CONTINUE, false);
        money("0", run(owner).getYearAt(1).getRothConversion());
        var beneficiary = fixture(2030, 1968, 1964, "100000", "0", false);
        apply(beneficiary, 2031, 2031, "20000", CONTINUE, false);
        money("0", run(beneficiary).getYearAt(1).getRothConversion());
        apply(beneficiary, 2031, 2031, "20000", CONTINUE, true);
        assertThrows(SurvivorIraConversionSources.Unavailable.class, () -> run(beneficiary));
    }

    @Test
    void januaryAgeBoundaryIsExact() {
        var younger = fixture(2030, 1968, 1972, "100000", "0", true);
        apply(younger, 2031, 2031, "20000", CONTINUE, true);
        assertThrows(SurvivorIraConversionSources.Unavailable.class, () -> run(younger));
        var older = fixture(2030, 1968, 1971, "100000", "0", true);
        apply(older, 2031, 2031, "20000", CONTINUE, true);
        money("20000", run(older).getYearAt(1).getRothConversion());
    }

    @Test
    void unsupportedStateAndContextRefuseWithoutReplacingLastSuccess() {
        var plan = fixture(2030, 1968, 1964, "100000", "0", true);
        apply(plan, 2031, 2031, "20000", CONTINUE, true);
        var controller = new ApplicationController() {
            @Override public boolean selectsFreshBasicEstimate() { return false; }
        };
        controller.newPlan(plan);
        controller.getCurrentProjection();
        var accepted = controller.getAcceptedProjectionSnapshot();
        assertThrows(RothConversionRequest.SchedulingUnavailable.class, () -> new ProjectionEngine().projectWithOutcome(plan));
        var request = plan.getRothConversionRequest();
        var disabled = RothConversionConfiguration.disabled(request);
        assertFalse(disabled.isEnabled());
        assertEquals(request.getSourcePolicy(), disabled.getSourcePolicy());
        plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                .withStateTaxAssumptions(StateTaxAssumptions.simplified(StateTaxJurisdiction.MI)));
        controller.invalidateProjection();
        assertThrows(RothConversionRequest.SchedulingUnavailable.class, controller::getCurrentProjection);
        assertSame(accepted, controller.getAcceptedProjectionSnapshot());
        assertSame(request, plan.getRothConversionRequest());
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(booleans = {false, true})
    void controllerRefreshAfterSpouseDiesFirstUsesNormalScheduling(boolean successor) {
        var plan = fixture(2030, 1968, 1964, "100000", "0", true, true);
        var applied = plan.getPlanningAssumptions();
        setDeathScenario(plan, new DeathScenarioAssumptions(DeathScenario.BOTH_SURVIVE, null));
        apply(plan, 2031, 2031, "20000", CONTINUE, false);
        var controller = new ApplicationController() {
            @Override public boolean selectsFreshBasicEstimate() { return false; }
        };
        controller.newPlan(plan);
        controller.getCurrentProjection();
        plan.setPlanningAssumptions(applied);
        apply(plan, 2031, 2031, "20000", CONTINUE, successor);
        var request = plan.getRothConversionRequest();
        controller.markModified();
        controller.invalidateProjection();
        var refreshed = controller.getCurrentProjection();
        money("0", refreshed.getYearAt(0).getRothConversion());
        money(successor ? "20000" : "0", refreshed.getYearAt(1).getRothConversion());
        assertSame(request, plan.getRothConversionRequest());
        var frozen = controller.getAcceptedProjectionSnapshot();
        assertEquals(successor, frozen.provenance().contains("FL-BASIC-SURVIVOR-ROTH-SOURCES-V1"));
        if (successor) {
            var receipt = frozen.restoreProjection().getYearAt(1).getIncomeSources().stream()
                    .filter(row -> row.successorConversion().isPresent()).findFirst().orElseThrow();
            assertEquals(AccountOwnership.PRIMARY, receipt.owner().orElseThrow());
            assertEquals(AccountOwnership.SPOUSE, receipt.account().orElseThrow().owner());
            assertEquals(AccountOwnership.PRIMARY, receipt.destination().orElseThrow().owner());
        }
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(booleans = {false, true})
    void deathInFinalYearRefusesBeforeSourceAdmissionAndKeepsLastSuccess(boolean successor) {
        var plan = fixture(2030, 1968, 1964, "100000", "0", true, true);
        apply(plan, 2031, 2031, "20000", CONTINUE, successor);
        var request = plan.getRothConversionRequest();
        var controller = new ApplicationController() {
            @Override public boolean selectsFreshBasicEstimate() { return false; }
        };
        controller.newPlan(plan);
        controller.getCurrentProjection();
        var accepted = controller.getAcceptedProjectionSnapshot();
        setDeathScenario(plan, new DeathScenarioAssumptions(DeathScenario.SPOUSE_DIES, 2032));
        controller.markModified();
        controller.invalidateProjection();
        var refusal = assertThrows(RothConversionRequest.SchedulingUnavailable.class, controller::getCurrentProjection);
        assertTrue(refusal.getMessage().contains("a projection year after death"));
        var admission = refusal.inheritanceAdmission().orElseThrow();
        assertEquals(2032, admission.finalProjectionYear());
        assertEquals(SpousalInheritanceAdmission.Prerequisite.NO_FOLLOWING_PROJECTION_YEAR,
                admission.routeFailures().get(SpousalInheritanceAdmission.Route.OWNER_IRA));
        assertSame(accepted, controller.getAcceptedProjectionSnapshot());
        assertSame(request, plan.getRothConversionRequest());
        assertEquals(2032, plan.getPlanningAssumptions().getDeathScenarioAssumptions().getDeathYear());
    }

    private static void setDeathScenario(RetirementPlan plan, DeathScenarioAssumptions deaths) {
        var old = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(old.getEconomicAssumptions(), old.getTaxAssumptions(),
                old.getWithdrawalAssumptions(), deaths, old.getProjectionLengthYears(), old.getProjectionStartDate(),
                old.getStateTaxAssumptions()));
    }

    @Test
    void outerAdmissionDistinguishesMissingDecedentRouteFromAdvancedMode() {
        var plan = fixture(2030, 1968, 1964, "100000", "15000", true, true);
        apply(plan, 2031, 2031, "20000", CONTINUE, false);
        plan.getAccountPortfolio().removeAccount(plan.getAccountPortfolio().getAccounts().getFirst());
        var missingRoute = assertThrows(RothConversionRequest.SchedulingUnavailable.class, () -> run(plan));
        assertTrue(missingRoute.getMessage().contains("matching deceased spouse retirement account"));
        plan.setFinancialCalculationMode(FinancialCalculationMode.ADVANCED);
        var advanced = assertThrows(RothConversionRequest.SchedulingUnavailable.class, () -> run(plan));
        assertEquals("Version-1 Roth scheduling requires a supported Florida Basic normal projection.", advanced.getMessage());
    }

    @Test
    void employerOwnerRouteRefusesR4SourceScopeAfterPassingR3Admission() {
        var plan = SpousalPostRbd401kOwnerExecutionTest.fixture(true, true);
        apply(plan, 2043, 2043, "20000", CONTINUE, true);
        assertTrue(ProjectionEngine.supportsVersionedRothScheduling(plan));
        var refused = assertThrows(SurvivorIraConversionSources.Unavailable.class, () -> run(plan));
        assertTrue(refused.getMessage().contains("Spouse-as-Owner IRA"));
    }

    @ParameterizedTest
    @EnumSource(SpousalInheritanceAssumption.Treatment.class)
    void legacyLiveJsonMatchesFreshAdmissionForBothElections(SpousalInheritanceAssumption.Treatment treatment,
            @org.junit.jupiter.api.io.TempDir java.nio.file.Path folder) throws Exception {
        var fresh = SpousalIraRmdExecutionTest.fixture(DeathScenario.SPOUSE_DIES, 2033, "50000", "100000", false);
        fresh.getAccountPortfolio().getAccounts().get(3).setCurrentBalance(new BigDecimal("2000000"));
        fresh.getAccountPortfolio().addAccount(new RothIRA("Synthetic primary destination", AccountOwnership.PRIMARY,
                BigDecimal.ZERO));
        var assumptions = fresh.getPlanningAssumptions();
        fresh.setPlanningAssumptions(new PlanningAssumptions(
                assumptions.getEconomicAssumptions().withSpousalInheritance(new SpousalInheritanceAssumption(treatment)),
                assumptions.getTaxAssumptions(), assumptions.getWithdrawalAssumptions(), assumptions.getDeathScenarioAssumptions(),
                23, assumptions.getProjectionStartDate(), assumptions.getStateTaxAssumptions()));
        apply(fresh, 2035, 2035, "20000", CONTINUE, false);
        var repository = new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository();
        var modernFile = folder.resolve("modern-synthetic.json");
        repository.save(fresh, modernFile);
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper();
        var oldJson = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(modernFile.toFile());
        oldJson.remove(java.util.List.of("financialCalculationMode", "planId", "projectionState"));
        var roth = (com.fasterxml.jackson.databind.node.ObjectNode) oldJson.path("rothConversionRequest");
        assertFalse(roth.has("sourcePolicy"));
        for (var account : oldJson.path("accountPortfolio").path("accounts")) {
            ((com.fasterxml.jackson.databind.node.ObjectNode) account).remove("retirementParticipantFacts");
        }
        var legacyFile = folder.resolve("legacy-synthetic.json");
        mapper.writeValue(legacyFile.toFile(), oldJson);
        var controller = new ApplicationController();
        var legacy = controller.open(legacyFile);
        controller.getProjectionRestoration().toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(SpousalInheritanceAdmission.inspect(fresh), SpousalInheritanceAdmission.inspect(legacy));
        var diagnostic = SpousalInheritanceAdmission.inspect(legacy);
        assertTrue(diagnostic.spousePresent());
        assertEquals(2033, diagnostic.effectiveDeathYear());
        assertEquals(2055, diagnostic.finalProjectionYear());
        assertEquals(1, diagnostic.spouseTraditionalIras());
        assertEquals(1, diagnostic.deceasedAccountTypes().get(AccountType.TRADITIONAL_IRA));
        assertEquals(treatment, diagnostic.inheritanceTreatment());
        assertNull(legacy.getRothConversionRequest().getSourcePolicy());
        assertEquals(AccountOwnership.SPOUSE, legacy.getAccountPortfolio().getAccounts().get(1).getOwnership());
        assertInstanceOf(TraditionalIRA.class, legacy.getAccountPortfolio().getAccounts().get(1));
        var route = treatment == SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER
                ? SpousalInheritanceAdmission.Route.OWNER_IRA : SpousalInheritanceAdmission.Route.BENEFICIARY_IRA;
        assertEquals(SpousalInheritanceAdmission.Prerequisite.NONE, diagnostic.routeFailures().get(route));
        controller.invalidateProjection();
        var projection = controller.getCurrentProjection();
        assertNotNull(projection, controller.getProjectionSnapshotNotice());
        money("20000", projection.getYearAt(2).getRothConversion());
        money("20000", run(fresh).getYearAt(2).getRothConversion());
        assertFalse(projection.getYearAt(2).getIncomeSources().stream().anyMatch(row -> row.successorConversion().isPresent()));
        money("20000", controller.getAcceptedProjectionSnapshot().restoreProjection().getYearAt(2).getRothConversion());
        var roundTrip = folder.resolve("legacy-resaved.json");
        controller.saveAs(roundTrip);
        assertEquals(diagnostic, SpousalInheritanceAdmission.inspect(repository.load(roundTrip)));

        var savedDeath = legacy.getPlanningAssumptions().getDeathScenarioAssumptions();
        setDeathScenario(legacy, new DeathScenarioAssumptions(DeathScenario.BOTH_SURVIVE, null));
        controller.markModified();
        controller.invalidateProjection();
        assertNotNull(controller.getCurrentProjection());
        setDeathScenario(legacy, savedDeath);
        controller.markModified();
        controller.invalidateProjection();
        money("20000", controller.getCurrentProjection().getYearAt(2).getRothConversion());
        assertNull(legacy.getRothConversionRequest().getSourcePolicy());

        var preferencePlan = repository.load(modernFile);
        apply(preferencePlan, 2035, 2035, "20000", CONTINUE, true);
        preferencePlan.setRothConversionRequest(RothConversionConfiguration.disabled(preferencePlan.getRothConversionRequest()));
        var preferenceFile = folder.resolve("disabled-survivor-preference.json");
        repository.save(preferencePlan, preferenceFile);
        var dormant = repository.load(preferenceFile).getRothConversionRequest();
        assertFalse(dormant.isEnabled());
        assertEquals(RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA, dormant.getSourcePolicy());

        var spouse = (com.fasterxml.jackson.databind.node.ObjectNode) oldJson.path("accountPortfolio").path("accounts").get(1);
        spouse.put("accountType", "rollover");
        var mismatchedFile = folder.resolve("synthetic-rollover-subtype.json");
        mapper.writeValue(mismatchedFile.toFile(), oldJson);
        var mismatched = repository.load(mismatchedFile);
        var refusal = assertThrows(RothConversionRequest.SchedulingUnavailable.class, () -> run(mismatched));
        var evidence = refusal.inheritanceAdmission().orElseThrow();
        assertEquals(0, evidence.spouseTraditionalIras());
        assertEquals(1, evidence.deceasedAccountTypes().get(AccountType.ROLLOVER_IRA));
        assertEquals(SpousalInheritanceAdmission.Prerequisite.NO_MATCHING_DECEASED_SOURCE,
                evidence.routeFailures().get(route));

        spouse.put("accountType", "traditional");
        var economic = (com.fasterxml.jackson.databind.node.ObjectNode) oldJson.path("planningAssumptions")
                .path("economicAssumptions");
        economic.remove("spousalInheritance");
        var noElectionFile = folder.resolve("synthetic-no-election.json");
        mapper.writeValue(noElectionFile.toFile(), oldJson);
        var noElection = repository.load(noElectionFile);
        var missingElection = assertThrows(RothConversionRequest.SchedulingUnavailable.class, () -> run(noElection));
        assertEquals(SpousalInheritanceAdmission.Prerequisite.MISSING_ELECTION,
                missingElection.inheritanceAdmission().orElseThrow().routeFailures().get(route));
    }

    @Test
    void targetSolverUsesSuccessorCapacityAndActualReceipt() {
        var plan = fixture(2030, 1968, 1964, "100000", "0", true);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2031, BigDecimal.ZERO, null,
                RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET, RothConversionFrequency.ONE_TIME,
                new BigDecimal("30000"), new RothConversionRequest.Scheduling(1, 2031, CONTINUE),
                RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA));
        var year = run(plan).getYearAt(1);
        // The 2026 $16,100 deduction indexed at 2.5% for five years rounds to $18,216.
        money("48216", year.getRothConversion());
        money("30000", year.getFederalTaxableIncome());
        money("51784", year.getEndingAccountSnapshots().getFirst().getEndingBalance());
    }

    @Test
    void missingSurvivorDestinationRequiresConfirmation() {
        var plan = fixture(2030, 1968, 1964, "100000", "0", true);
        var roth = plan.getAccountPortfolio().getAccounts().get(3);
        plan.getAccountPortfolio().removeAccount(roth);
        apply(plan, 2031, 2031, "20000", CONTINUE, true);
        assertTrue(new RothConversionDestinationService().ownersRequiringDestination(plan, plan.getRothConversionRequest())
                .contains(AccountOwnership.SPOUSE));
        assertThrows(SurvivorIraConversionSources.Unavailable.class, () -> run(plan));
        assertFalse(plan.getAccountPortfolio().getAccounts().contains(roth));
    }

    @Test
    void taxableFundingAndMedicareDebitsReconcileWithSeparateConversion() {
        var plan = fixture(2029, 1968, 1964, "500000", "0", true);
        // The opening year has no covered spouse. The first successor year includes tax and Medicare.
        plan.getAccountPortfolio().removeAccount(plan.getAccountPortfolio().getAccounts().getLast());
        apply(plan, 2030, 2030, "150000", CONTINUE, true);
        var year = run(plan).getYearAt(1);
        money("150000", year.getRothConversion());
        money("180000", year.getEndingAccountSnapshots().get(3).getEndingBalance());
        assertTrue(year.getIncomeSources().stream().anyMatch(row -> row.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING
                && row.successorOrdinary().isPresent()));
        BigDecimal cashDebits = year.getIncomeSources().stream()
                .filter(row -> row.successorOrdinary().isPresent())
                .map(IncomeSourceAttribution::grossAmount).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, new BigDecimal("350000").subtract(cashDebits)
                .compareTo(year.getEndingAccountSnapshots().getFirst().getEndingBalance()));
        assertEquals(0, new BigDecimal("150000").add(cashDebits).compareTo(year.getAdjustedGrossIncome()));
    }

    @ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"owner", "account", "destination", "gross", "rmd"})
    void rebuiltStampCannotCertifyForgedAnnualConversion(String field) throws Exception {
        var plan = fixture(2034, 1963, 1960, "246000", "0", true);
        apply(plan, 2035, 2035, "20000", CONTINUE, true);
        var historical = LegacyDetailedStateHistoryFixture.capture(plan, java.util.UUID.randomUUID());
        var frozen = historical;
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper()
                .registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        com.fasterxml.jackson.databind.JsonNode data = mapper.valueToTree(frozen.annual());
        var row = (com.fasterxml.jackson.databind.node.ObjectNode) java.util.stream.StreamSupport.stream(
                data.path("years").get(1).path("sources").spliterator(), false)
                .filter(source -> source.path("kind").asText().equals(field.equals("rmd") ? "RMD" : "ROTH_CONVERSION"))
                .findFirst().orElseThrow();
        switch (field) {
            case "owner" -> row.put(field, "PRIMARY");
            case "account", "destination" -> {
                var reference = (com.fasterxml.jackson.databind.node.ObjectNode) row.get(field);
                reference.put("account", field.equals("account") ? 1 : 2);
            }
            case "gross", "rmd" -> {
                int amount = field.equals("rmd") ? 9999 : 19999;
                row.put("gross", amount);
                row.put("taxable", amount);
            }
            default -> throw new AssertionError(field);
        }
        var annual = mapper.treeToValue(data, RetainedProjectionSnapshot.class);
        var inputs = frozen.inputsDocument();
        String provenance = forgedProvenance(plan, inputs, annual);
        assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                () -> new CompleteProjectionSnapshot(frozen.version(), frozen.id(),
                frozen.owner(), frozen.sourcePlanId(), frozen.acceptedAt(), inputs, frozen.inputDigest(), provenance,
                annual, frozen.nonInvestable(), frozen.summary(), frozen.people()));
    }

    private static String forgedProvenance(RetirementPlan plan, String inputs, RetainedProjectionSnapshot annual) {
        return SpousalInheritancePlanningEvidence.completed(plan.getPlanningAssumptions().getEconomicAssumptions()
                        .getSpousalInheritance(), inputs, annual,
                com.daviddunn.retirementplanner.app.projection.ConditionalBenefitExecutionSemantics.completed(plan, inputs, annual,
                        com.daviddunn.retirementplanner.app.projection.PensionSelectionSemantics.PROVENANCE + "Synthetic tamper"
                                + CompleteProjectionSnapshot.rothSchedulingStamp(plan.getRothConversionRequest(), inputs, annual)));
    }

    @Test
    void saveAsOpenAndSwapKeepSeparateAppliedSourcePolicies(@org.junit.jupiter.api.io.TempDir java.nio.file.Path folder)
            throws Exception {
        var plan = fixture(2030, 1968, 1964, "100000", "0", true);
        apply(plan, 2031, 2031, "20000", CONTINUE, false);
        var controller = new ApplicationController();
        controller.newPlan(plan);
        com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
        var original = controller.getAcceptedProjectionSnapshot();
        controller.saveCurrentAsBaseline("Original owners");
        apply(controller.getCurrentPlan(), 2031, 2031, "20000", CONTINUE, true);
        controller.invalidateProjection();
        com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
        var successor = controller.getAcceptedProjectionSnapshot();
        var file = folder.resolve("synthetic-roth.json");
        controller.saveAs(file);
        controller.save();
        var reopened = new ApplicationController();
        reopened.open(file);
        reopened.getProjectionRestoration().toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(successor.id(), reopened.getAcceptedProjectionSnapshot().id());
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                .get(15, java.util.concurrent.TimeUnit.SECONDS)));
        assertEquals(original.id(), reopened.getAcceptedProjectionSnapshot().id());
        reopened.save();
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                .get(15, java.util.concurrent.TimeUnit.SECONDS)));
        assertEquals(successor.id(), reopened.getAcceptedProjectionSnapshot().id());
        money("20000", reopened.getAcceptedProjectionSnapshot().restoreProjection().getYearAt(1).getRothConversion());
    }

    private static CompleteProjectionSnapshot restore(CompleteProjectionSnapshot frozen, String inputs, String provenance) {
        return new CompleteProjectionSnapshot(frozen.version(), frozen.id(), frozen.owner(), frozen.sourcePlanId(),
                frozen.acceptedAt(), inputs, CompleteProjectionSnapshot.digest(inputs), provenance, frozen.annual(),
                frozen.nonInvestable(), frozen.summary(), frozen.people());
    }

    private static RetirementPlan fixture(int death, int decedentBirth, int survivorBirth, String inherited,
            String original, boolean owner) {
        return fixture(death, decedentBirth, survivorBirth, inherited, original, owner, false);
    }

    private static RetirementPlan fixture(int death, int decedentBirth, int survivorBirth, String inherited,
            String original, boolean owner, boolean spouseDies) {
        var decedent = new Person("Decedent", "Synthetic", LocalDate.of(decedentBirth, 6, 1));
        var survivor = new Person("Survivor", "Synthetic", LocalDate.of(survivorBirth, 7, 1));
        var decedentOwner = spouseDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var survivorOwner = spouseDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var household = spouseDies ? new Household(survivor, decedent) : new Household(decedent, survivor);
        var portfolio = new AccountPortfolio();
        portfolio.addAccount(new TraditionalIRA("Decedent IRA", decedentOwner, new BigDecimal(inherited)));
        portfolio.addAccount(new TraditionalIRA("Original survivor IRA", survivorOwner, new BigDecimal(original)));
        portfolio.addAccount(new RothIRA("Decedent Roth", decedentOwner, BigDecimal.ZERO));
        portfolio.addAccount(new RothIRA("Survivor Roth", survivorOwner, new BigDecimal("30000")));
        portfolio.addAccount(new CheckingAccount("Settlement cash", AccountOwnership.JOINT, new BigDecimal("1000000")));
        var opening = LocalDate.of(death, 1, 1);
        var defaults = new PlanningAssumptions(BigDecimal.ZERO, BigDecimal.ZERO, 3, opening);
        var inheritance = new SpousalInheritanceAssumption(owner ? SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER
                : SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY);
        var plan = new RetirementPlan(household, portfolio, new PlanningAssumptions(
                defaults.getEconomicAssumptions().withSpousalInheritance(inheritance), defaults.getTaxAssumptions(),
                defaults.getWithdrawalAssumptions(), new DeathScenarioAssumptions(
                        spouseDies ? DeathScenario.SPOUSE_DIES : DeathScenario.PRIMARY_DIES, death),
                3, opening, StateTaxAssumptions.simplified(StateTaxJurisdiction.FL)));
        plan.setFinancialCalculationMode(FinancialCalculationMode.BASIC);
        return plan;
    }

    private static void apply(RetirementPlan plan, int start, int end, String amount, RothRmdSchedulingPolicy policy, boolean successor) {
        plan.setRothConversionRequest(new RothConversionRequest(true, start, new BigDecimal(amount), null,
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ANNUAL, null,
                new RothConversionRequest.Scheduling(1, end, policy),
                successor ? RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA : null));
    }

    private static Projection run(RetirementPlan plan) {
        return assertInstanceOf(ProjectionExecutionResult.Completed.class,
                new ProjectionEngine().projectNormalWithRothScheduling(plan)).projection();
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> expected + " differs from " + actual);
    }
}
