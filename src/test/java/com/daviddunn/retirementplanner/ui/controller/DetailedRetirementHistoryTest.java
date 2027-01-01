package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.FinancialCapabilityResolution;
import com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution;
import com.daviddunn.retirementplanner.domain.income.Pension;
import com.daviddunn.retirementplanner.domain.income.PensionPlanClassification;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.ui.ProjectionFailureMessages;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxUnavailableException;
import com.daviddunn.retirementplanner.ui.views.CompatibilityLedger;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxCalculationStatus;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;

import static java.math.BigDecimal.ZERO;
import static org.junit.jupiter.api.Assertions.*;

class DetailedRetirementHistoryTest {
    private static final ObjectMapper JSON = new ObjectMapper().registerModule(new JavaTimeModule());
    @TempDir Path directory;

    @ParameterizedTest
    @ValueSource(strings = {"couplePrimaryDiesCondDate", "couplePrimaryDiesCondDeath", "coupleSpouseDiesCondDeathLump",
            "couplePrimaryDiesFullSchedOwner", "coupleSpouseDiesFullSchedBen"})
    void taxableBenefitSamples(String profile) throws Exception {
        var id = "I05-MI-" + profile;
        var repository = new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository();
        var plan = new CompatibilityFixtures(directory).create(id).plan();
        plan.getHousehold().peopleByOwner().forEach((owner, person) ->
                person.setMortalityCategory(owner == AccountOwnership.PRIMARY ? MortalityCategory.MALE : MortalityCategory.FEMALE));
        var sample = Path.of("docs", "STATE-RESTORE-2A-GROUP-D-samples", id + ".json");
        var loaded = repository.load(Files.copy(sample, directory.resolve(id + ".json")));
        assertEquals(CompleteProjectionSnapshot.freeze(plan), CompleteProjectionSnapshot.freeze(loaded));
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var result = session.observe(id, new CompatibilityFixtures.Scenario(loaded, false));
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            var saved = session.controller.getAcceptedProjectionSnapshot();
            if (profile.contains("Full")) DirectIraOracles.verifyOriginalRoth(profile, saved);
            else DirectIraOracles.verifyIncome(profile, saved);
            money(switch (profile) {
                case "couplePrimaryDiesCondDate" -> "866721.43";
                case "couplePrimaryDiesCondDeath" -> "878721.43";
                case "coupleSpouseDiesCondDeathLump" -> "873611.98";
                case "couplePrimaryDiesFullSchedOwner" -> "1427066.04";
                case "coupleSpouseDiesFullSchedBen" -> "1420626.18";
                default -> throw new AssertionError(profile);
            }, saved.annual().years().getLast().ending());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"couplePrimaryDiesCondDate", "couplePrimaryDiesCondDeath", "coupleSpouseDiesCondDeathLump",
            "couplePrimaryDiesFullSchedOwner", "coupleSpouseDiesFullSchedBen"})
    void taxableBenefitHistory(String profile) throws Exception {
        var id = "I05-MI-" + profile;
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var result = session.observe(id, fixtures.create(id));
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            var saved = session.controller.getAcceptedProjectionSnapshot();
            var output = Files.createDirectories(Path.of("target", "group-d-observations"));
            Files.writeString(output.resolve(id + ".json"), JSON.writeValueAsString(result));
            Files.writeString(output.resolve(id + "-annual.json"), JSON.writeValueAsString(saved.annual()));
            if (profile.contains("Full")) DirectIraOracles.verifyOriginalRoth(profile, saved);
            else DirectIraOracles.verifyIncome(profile, saved);
            ApprovedAdmissions.verifyAccepted(result, id, ApprovedAdmissions.DETAILED_D.get(id));
            StateAdmissionTest.verifyHistory(directory, session.controller, saved);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"coupleSpouseDiesCondDeathBen", "couplePrimaryDiesCondDeathLumpBen",
            "coupleSpouseDiesFullSchedOwner", "couplePrimaryDiesFullSchedBen"})
    void mirroredBenefits(String profile) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            for (var route : List.of("I01", "I03", "I05")) {
                var id = route + "-MI-" + profile;
                var result = session.observe(id, fixtures.create(id));
                assertEquals("CALCULATED", result.get("outcome"), result::toString);
                var saved = session.controller.getAcceptedProjectionSnapshot();
                if (profile.contains("Full")) DirectIraOracles.verifyOriginalRoth(profile, saved);
                else DirectIraOracles.verifyIncome(profile, saved);
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"couplePrimaryDiesCondDeath", "coupleSpouseDiesFullSchedBen"})
    void conditionalRefusalAndRecovery(String profile) throws Exception {
        var id = "I05-MI-" + profile;
        var scenario = new CompatibilityFixtures(directory).create(id);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var controller = session.controller;
            assertEquals("CALCULATED", session.observe(id, scenario).get("outcome"));
            var previous = controller.getAcceptedProjectionSnapshot();
            var plan = controller.getCurrentPlan();
            var original = plan.getPlanningAssumptions();
            plan.setPlanningAssumptions(original.withStateTaxAssumptions(StateTaxAssumptions.simplified(StateTaxJurisdiction.PA)));
            controller.markModified();
            var refused = controller.beginIndependentTaxProjection();
            refused.completion().handle((value, failure) -> null).toCompletableFuture().get(60, TimeUnit.SECONDS);
            var failure = assertThrows(CompletionException.class,
                    () -> controller.finishControlledArkansasProjection(refused)).getCause();
            assertTrue(failure.getMessage().contains("no validated Pennsylvania tax classification"), failure::getMessage);
            assertSame(previous, controller.getAcceptedProjectionSnapshot());
            plan.setPlanningAssumptions(original);
            controller.markModified();
            var recovered = controller.beginIndependentTaxProjection();
            recovered.completion().toCompletableFuture().get(60, TimeUnit.SECONDS);
            assertEquals("ACCEPTED", controller.finishControlledArkansasProjection(recovered).name());
            assertEquals(previous.annual(), controller.getAcceptedProjectionSnapshot().annual());
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"PA", "IA"})
    void pensionRefusalRetainsAcceptedProjection(String code) throws Exception {
        var state = StateTaxJurisdiction.valueOf(code);
        var id = "I05null-MI-coupleSpouseDiesFullNoBenefitSchedBen";
        var plan = new CompatibilityFixtures(directory).create(id).plan();
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var controller = session.controller;
            controller.newPlan(plan);
            for (boolean accepted : List.of(false, true)) {
                if (accepted) {
                    plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                            .withStateTaxAssumptions(StateTaxAssumptions.michigan()));
                    controller.markModified();
                    var recovery = controller.beginIndependentTaxProjection();
                    recovery.completion().toCompletableFuture().get(60, TimeUnit.SECONDS);
                    assertEquals("ACCEPTED", controller.finishControlledArkansasProjection(recovery).name());
                }
                var previous = controller.getAcceptedProjectionSnapshot();
                assertEquals(accepted, previous != null);
                plan.setPlanningAssumptions(plan.getPlanningAssumptions()
                        .withStateTaxAssumptions(StateTaxAssumptions.simplified(state)));
                controller.markModified();
                var run = controller.beginIndependentTaxProjection();
                run.completion().handle((value, failure) -> null).toCompletableFuture().get(60, TimeUnit.SECONDS);
                var failure = assertThrows(CompletionException.class,
                        () -> controller.finishControlledArkansasProjection(run)).getCause();
                assertSame(previous, controller.getAcceptedProjectionSnapshot());
                var unavailable = assertInstanceOf(StateTaxUnavailableException.class, failure);
                var message = ProjectionFailureMessages.detailedFailure(plan, unavailable, previous != null);
                assertTrue(message.contains(state.displayName() + " in 2034"), message);
                assertTrue(message.contains("MISSING_RETIREMENT_QUALIFICATION"), message);
                assertEquals(accepted, message.endsWith("Previous results retained."));
                for (var text : List.of(message, ProjectionFailureMessages.stateTaxUnavailableMessage(unavailable).orElseThrow())) {
                    assertTrue(text.contains("cannot verify whether the pension plan qualifies"), text);
                    assertTrue(text.contains("No selection or date in the current Pension editor"), text);
                    assertFalse(text.contains("survivor"), text);
                }
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "couplePrimaryDiesRmdConvertSched", "couplePrimaryDiesRmdConvertSchedBen",
            "coupleSpouseDiesRmdConvertSched", "coupleSpouseDiesRmdConvertSchedBen",
            "couplePrimaryDiesFullNoBenefitNoPenSchedOwner", "couplePrimaryDiesFullNoBenefitSchedOwner",
            "coupleSpouseDiesFullNoBenefitNoPenSchedBen", "coupleSpouseDiesFullNoBenefitSchedBen"})
    void originalRothHistory(String profile) throws Exception {
        var id = "I05-MI-" + profile;
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var result = session.observe(id, fixtures.create(id));
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            var saved = session.controller.getAcceptedProjectionSnapshot();
            assertEquals(22, saved.annual().schemaVersion());
            DirectIraOracles.verifyOriginalRoth(profile, saved);
            ApprovedAdmissions.verifyAccepted(result, id, ApprovedAdmissions.DETAILED_CD2.get(id));
            var output = Files.createDirectories(Path.of("target", "cd2-observations"));
            Files.writeString(output.resolve(id + ".json"), JSON.writeValueAsString(result));
            Files.writeString(output.resolve(id + "-annual.json"), JSON.writeValueAsString(saved.annual()));
            StateAdmissionTest.verifyHistory(directory, session.controller, saved);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"scheduledOwner", "scheduledBen"})
    void scheduledHistory(String profile) throws Exception {
        var id = "I05-MI-" + profile;
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var result = session.observe(id, fixtures.create(id));
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            var saved = session.controller.getAcceptedProjectionSnapshot();
            DirectIraOracles.verifyScheduled(profile, saved);
            ApprovedAdmissions.verifyAccepted(result, id, ApprovedAdmissions.DETAILED_CD1.get(id));
            var output = Files.createDirectories(Path.of("target", "cd1-observations"));
            Files.writeString(output.resolve(id + ".json"), JSON.writeValueAsString(result));
            Files.writeString(output.resolve(id + "-annual.json"), JSON.writeValueAsString(saved.annual()));
            StateAdmissionTest.verifyHistory(directory, session.controller, saved);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"couplePrimaryDiesPension", "couplePrimaryDiesPensionSurv",
            "coupleSpouseDiesBothPensionSurv", "couplePrimaryDiesCondLife", "couplePrimaryDiesBroker"})
    void directIncomeHistory(String profile) throws Exception {
        var id = "I05-MI-" + profile;
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var result = session.observe(id, fixtures.create(id));
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            var saved = session.controller.getAcceptedProjectionSnapshot();
            ApprovedAdmissions.verifyAccepted(result, id, ApprovedAdmissions.DETAILED_CC.get(id));
            var output = Files.createDirectories(Path.of("target", "2acc-observations"));
            Files.writeString(output.resolve(id + ".json"), JSON.writeValueAsString(result));
            Files.writeString(output.resolve(id + "-annual.json"), JSON.writeValueAsString(saved.annual()));
            StateAdmissionTest.verifyHistory(directory, session.controller, saved);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"couplePrimaryDiesYoung", "couplePrimaryDiesRmd", "couplePrimaryDiesRmdBen",
            "coupleSpouseDiesRmdBen", "coupleSpouseDiesRmdPost"})
    void directIraHistory(String profile) throws Exception {
        var id = "I05-MI-" + profile;
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var result = session.observe(id, fixtures.create(id));
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            var saved = session.controller.getAcceptedProjectionSnapshot();
            DirectIraOracles.verify(profile, saved);
            ApprovedAdmissions.verifyAccepted(result, id, ApprovedAdmissions.DETAILED_CB.get(id));
            var output = Files.createDirectories(Path.of("target", "2acb-observations"));
            Files.writeString(output.resolve(id + ".json"), JSON.writeValueAsString(result));
            Files.writeString(output.resolve(id + "-annual.json"), JSON.writeValueAsString(saved.annual()));
            StateAdmissionTest.verifyHistory(directory, session.controller, saved);
        }
    }

    private static void fundingBalances(RetirementPlan plan) {
        var accounts = plan.getAccountPortfolio().getAccounts();
        accounts.getFirst().setCurrentBalance(new BigDecimal("68000"));
        accounts.get(1).setCurrentBalance(new BigDecimal("32800"));
        var a = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(a.getEconomicAssumptions(), a.getTaxAssumptions(),
                new WithdrawalAssumptions(WithdrawalStrategyType.TAX_DEFERRED_FIRST), a.getDeathScenarioAssumptions(),
                a.getProjectionLengthYears(), a.getProjectionStartDate(), a.getStateTaxAssumptions()));
    }

    @Test
    void youngOwnerReceivesLifePrincipalBeforeSuccessorAccess() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            for (var route : List.of("I01", "I03", "I05null")) {
                var id = route + "-TX-couplePrimaryDiesYoungCondLife";
                var result = session.observe(id, fixtures.create(id));
                assertEquals("CALCULATED", result.get("outcome"), result::toString);
                var saved = session.controller.getAcceptedProjectionSnapshot();
                assertTrue(saved.appliesOwnerAccessibleSuccessors());
                var years = saved.annual().years();
                assertEquals(0, new BigDecimal("10000").compareTo(years.get(1).income()));
                assertTrue(years.get(1).sources().stream().noneMatch(s -> s.successorOrdinaryTreatment() != null));
                assertTrue(years.get(2).sources().stream().anyMatch(s -> s.successorOrdinaryTreatment() != null));
            }
        }
    }

    @Test
    void jointBrokerageFundsSurvivorTaxes() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            for (var route : List.of("I01", "I03", "I05")) {
                var id = route + "-MI-couplePrimaryDiesBroker";
                var scenario = fixtures.create(id);
                fundingBalances(scenario.plan());
                var result = session.observe(id, scenario);
                assertEquals("CALCULATED", result.get("outcome"), result::toString);
                var saved = session.controller.getAcceptedProjectionSnapshot();
                var year = saved.annual().years().get(2);
                var funding = year.sources().stream()
                        .filter(source -> source.purpose() == IncomeSourceAttribution.Purpose.TAX_FUNDING).toList();
                var debit = funding.getLast();
                assertEquals(2, debit.account().account());
                assertEquals(AccountOwnership.JOINT, saved.annual().accounts().get(2).owner());
                assertEquals(AccountOwnership.SPOUSE, debit.owner());
                assertNull(debit.taxable());
                assertTrue(debit.gross().signum() > 0);
                assertEquals(0, funding.stream().map(s -> s.gross()).reduce(ZERO, BigDecimal::add).compareTo(year.taxFunding()));
                var balance = new BigDecimal("100000");
                for (var row : saved.annual().years()) {
                    for (var source : row.sources()) {
                        if (source.account() != null && source.account().account() == 2) {
                            assertNull(source.taxable());
                            balance = balance.subtract(source.gross());
                        }
                    }
                    assertEquals(0, balance.compareTo(row.balances().getLast().endingBalance()), id);
                }
                if (route.equals("I05")) {
                    assertEquals(0, new BigDecimal("2207.34285533").compareTo(debit.gross()));
                    assertEquals(3, funding.size());
                    assertNotNull(funding.getFirst().successorOrdinaryTreatment());
                    StateAdmissionTest.verifyHistory(directory, session.controller, saved);
                }
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"couplePrimaryDiesPensionSurv", "couplePrimaryDiesPensionSurvBen",
            "coupleSpouseDiesBothPensionSurv", "coupleSpouseDiesBothPensionSurvBen",
            "couplePrimaryDiesFullNoBenefitSchedOwner", "coupleSpouseDiesFullNoBenefitSchedBen",
            "couplePrimaryDiesFullSchedOwner", "coupleSpouseDiesFullSchedBen"})
    void alabamaClassifiedPensions(String profile) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            for (var type : List.of(PensionPlanClassification.DEFINED_BENEFIT_414J,
                    PensionPlanClassification.DEFINED_CONTRIBUTION)) {
                var routes = profile.contains("FullSched") ? List.of("I01", "I03", "I05")
                        : List.of("I01", "I03", "I05", "I02", "I04", "I06");
                for (var route : routes) {
                    var id = route + "-AL-" + profile;
                    var scenario = fixtures.create(id);
                    scenario.plan().getHousehold().members().forEach(person -> person.getIncomeSources().stream()
                            .filter(Pension.class::isInstance).map(Pension.class::cast).forEach(p -> p.setPlanClassification(type)));
                    var result = session.observe(id, scenario);
                    assertEquals("CALCULATED", result.get("outcome"), result::toString);
                    var saved = session.controller.getAcceptedProjectionSnapshot();
                    boolean modeled = List.of("I02", "I04", "I06").contains(route);
                    if (!modeled) {
                        if (profile.contains("Sched")) DirectIraOracles.verifyOriginalRoth(profile, saved);
                        else DirectIraOracles.verifyIncome(profile, saved);
                    }
                    for (var year : saved.annual().years()) {
                        var niit = year.sources().stream().filter(s -> s.niit() != null).toList();
                        assertEquals(modeled ? 1 : 0, niit.size());
                        if (modeled) {
                            assertEquals(0, niit.getFirst().niit().tax().signum());
                            assertEquals(0, niit.getFirst().niit().magi().compareTo(year.agi()));
                        }
                        year.sources().stream().filter(s -> s.pension() != null)
                                .forEach(s -> assertEquals(type, s.pension().planClassification()));
                    }
                    if (route.equals("I05") || route.equals("I06")) {
                        assertEquals(type == PensionPlanClassification.DEFINED_BENEFIT_414J,
                                saved.annual().years().getFirst().stateTax().signum() == 0);
                    }
                }
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "I05null-MI-couplePrimaryDiesRmdConvertSched", "I05bas-TX-coupleSpouseDiesRmdConvertSchedBen",
            "I05-NC-couplePrimaryDiesRmdConvertSchedBen", "I05-MI-coupleSpouseDiesRmdConvertSched",
            "I05bas-MI-couplePrimaryDiesFullNoBenefitNoPenSchedOwner", "I05null-MI-coupleSpouseDiesFullNoBenefitSchedBen",
            "I05-PA-couplePrimaryDiesFullNoBenefitSchedOwner"})
    void originalRothSamples(String id) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var repository = new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository();
        var output = Files.createDirectories(Path.of("target", "cd2-samples"));
        var plan = fixtures.create(id).plan();
        plan.getHousehold().peopleByOwner().forEach((owner, person) ->
                person.setMortalityCategory(owner == AccountOwnership.PRIMARY ? MortalityCategory.MALE : MortalityCategory.FEMALE));
        var sample = Path.of("docs", "STATE-RESTORE-2A-GROUP-C-D2-samples", id + ".json");
        var loaded = repository.load(Files.copy(sample, directory.resolve(id + ".json")));
        assertEquals(CompleteProjectionSnapshot.freeze(plan), CompleteProjectionSnapshot.freeze(loaded));
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var scenario = new CompatibilityFixtures.Scenario(loaded, false);
            var result = session.observe(id, scenario);
            if (id.contains("-PA-")) {
                assertEquals("EXPECTED_REFUSAL", result.get("outcome"), result::toString);
                assertTrue(result.get("msg").toString().contains("MISSING_RETIREMENT_QUALIFICATION"));
                loaded.setPlanningAssumptions(loaded.getPlanningAssumptions().withStateTaxAssumptions(StateTaxAssumptions.michigan()));
                result = session.observe(id, scenario);
            }
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            Files.writeString(output.resolve(id + ".result"), JSON.writeValueAsString(result));
            var saved = session.controller.getAcceptedProjectionSnapshot();
            DirectIraOracles.verifyOriginalRoth(id, saved);
            money(switch (id.split("-")[1]) {
                case "NC" -> "943748.07";
                case "TX" -> "948589.25";
                case "PA" -> "1416903.84"; // Recovered in Michigan
                case "MI" -> id.contains("Full") ? id.contains("NoPen") ? "1232609.37" : "1406991.18"
                        : id.contains("PrimaryDies") ? "950705.87" : "953942.42";
                default -> throw new AssertionError(id);
            }, saved.annual().years().getLast().ending());
        }
    }

    @Test
    void scheduledSamples() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var repository = new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository();
        var output = Files.createDirectories(Path.of("target", "cd1-samples"));
        for (var id : List.of("I05null-MI-scheduledOwner", "I05bas-MI-scheduledBen",
                "I05-TX-scheduledSpouseDiesOwner", "I05null-NC-scheduledSpouseDiesBen",
                "I05-MI-scheduledCutoff", "I05bas-MI-scheduledSuccessor", "I05-MI-scheduledMissingEvidence")) {
            var plan = fixtures.create(id).plan();
            plan.getHousehold().peopleByOwner().forEach((owner, person) ->
                    person.setMortalityCategory(owner == AccountOwnership.PRIMARY ? MortalityCategory.MALE : MortalityCategory.FEMALE));
            var sample = Path.of("docs", "STATE-RESTORE-2A-samples", id + ".json");
            var loaded = repository.load(Files.copy(sample, directory.resolve(id + ".json")));
            assertEquals(CompleteProjectionSnapshot.freeze(plan), CompleteProjectionSnapshot.freeze(loaded));
            try (var session = new TaxCompatibilityTest.Session(directory, false)) {
                var result = session.observe(id, new CompatibilityFixtures.Scenario(loaded, false));
                Files.writeString(output.resolve(id + ".result"), JSON.writeValueAsString(result));
                if (id.endsWith("MissingEvidence")) {
                    assertEquals("EXPECTED_REFUSAL", result.get("outcome"), result::toString);
                    assertEquals("SpousalIraRmdUnavailable", result.get("result"));
                    loaded.getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(
                            fixtures.create("I05-MI-scheduledOwner").plan().getAccountPortfolio()
                                    .getAccounts().getFirst().getOpeningRmdAccountData());
                    assertEquals("CALCULATED", session.observe(id, new CompatibilityFixtures.Scenario(loaded, false)).get("outcome"));
                    continue;
                }
                assertEquals("CALCULATED", result.get("outcome"), result::toString);
                var saved = session.controller.getAcceptedProjectionSnapshot();
                if (id.endsWith("Successor")) {
                    assertTrue(saved.restoreProjection().getYears().getLast().getIncomeSources().stream()
                            .anyMatch(s -> s.successorConversion().isPresent()));
                    assertTrue(saved.rothConversionDisclosure().contains("successor sources $70,911.75"));
                    StateAdmissionTest.verifyHistory(directory, session.controller, saved);
                } else if (id.endsWith("Cutoff")) {
                    assertTrue(saved.annual().years().stream().allMatch(y -> y.roth().signum() == 0));
                } else DirectIraOracles.verifyScheduled(id, saved);
            }
        }
    }

    @Test
    void directIncomeSamples() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var repository = new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository();
        var samples = Path.of("docs", "STATE-RESTORE-2A-samples");
        for (var id : List.of("I05null-MI-couplePrimaryDiesPension", "I05bas-MI-couplePrimaryDiesPensionSurv",
                "I05-MI-coupleSpouseDiesBothPensionSurv", "I05-MI-couplePrimaryDiesCondLife",
                "I05bas-MI-couplePrimaryDiesBroker", "I05-MI-couplePrimaryDiesBrokerFunding",
                "I05null-TX-coupleSpouseDiesCondLifeBen", "I05-AL-couplePrimaryDiesPensionSurvClassBen",
                "I05bas-AL-couplePrimaryDiesPensionSurv", "I05null-PA-coupleSpouseDiesBrokerBen",
                "I05-IA-couplePrimaryDiesCondLife", "I05bas-IA-coupleSpouseDiesBothPensionSurvBen")) {
            var plan = fixtures.create(id).plan();
            if (id.endsWith("BrokerFunding")) fundingBalances(plan);
            plan.getHousehold().peopleByOwner().forEach((owner, person) ->
                    person.setMortalityCategory(owner == AccountOwnership.PRIMARY ? MortalityCategory.MALE : MortalityCategory.FEMALE));
            var copy = Files.copy(samples.resolve(id + ".json"), directory.resolve(id + ".json"));
            var loaded = repository.load(copy);
            assertEquals(CompleteProjectionSnapshot.freeze(plan), CompleteProjectionSnapshot.freeze(loaded));
            try (var session = new TaxCompatibilityTest.Session(directory, false)) {
                var result = session.observe(id, new CompatibilityFixtures.Scenario(loaded, false));
                if (id.contains("-IA-") || id.contains("-PA-") || id.startsWith("I05bas-AL")) {
                    assertEquals("EXPECTED_REFUSAL", result.get("outcome"), result::toString);
                } else {
                    assertEquals("CALCULATED", result.get("outcome"), result::toString);
                    var saved = session.controller.getAcceptedProjectionSnapshot();
                    CompatibilityLedger.verifySuccession(saved);
                    if (id.contains("ClassBen")) {
                        var receipt = saved.restoreProjection().getYears().get(1).getIncomeSources().stream()
                                .flatMap(s -> s.pension().stream()).findFirst().orElseThrow();
                        assertEquals(PensionPlanClassification.DEFINED_BENEFIT_414J, receipt.planClassification());
                        assertEquals("EMPLOYER_RETIREMENT_PLAN", receipt.sourceOrigin().name());
                        StateAdmissionTest.verifyHistory(directory, session.controller, saved);
                    }
                }
                var output = Files.createDirectories(Path.of("target", "2acc-sample-verification"));
                Files.writeString(output.resolve(id + ".json"), JSON.writeValueAsString(result));
            }
        }
    }

    @Test
    void directIraSamples() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var repository = new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository();
        var samples = Path.of("docs", "STATE-RESTORE-2A-samples");
        for (var id : List.of("I05null-MI-couplePrimaryDiesYoung", "I05bas-MI-couplePrimaryDiesRmd",
                "I05-MI-couplePrimaryDiesRmdBen", "I05null-TX-coupleSpouseDiesRmdBen",
                "I05bas-MI-coupleSpouseDiesRmdPost", "I05-MS-coupleSpouseDiesYoungBen",
                "I05-PA-couplePrimaryDiesYoung", "I05bas-IA-coupleSpouseDiesYoung")) {
            var plan = fixtures.create(id).plan();
            plan.getHousehold().peopleByOwner().forEach((owner, person) ->
                    person.setMortalityCategory(owner == AccountOwnership.PRIMARY ? MortalityCategory.MALE : MortalityCategory.FEMALE));
            var copy = Files.copy(samples.resolve(id + ".json"), directory.resolve(id + ".json"));
            var loaded = repository.load(copy);
            assertEquals(CompleteProjectionSnapshot.freeze(plan), CompleteProjectionSnapshot.freeze(loaded));
            try (var session = new TaxCompatibilityTest.Session(directory, false)) {
                var result = session.observe(id, new CompatibilityFixtures.Scenario(loaded, false));
                if (id.contains("-IA-") || id.contains("-PA-")) {
                    assertEquals("StateTaxUnavailableException", result.get("result"), result::toString);
                } else {
                    assertEquals("CALCULATED", result.get("outcome"), result::toString);
                    CompatibilityLedger.verifySuccession(session.controller.getAcceptedProjectionSnapshot());
                }
                var output = Files.createDirectories(Path.of("target", "2acb-sample-verification"));
                Files.writeString(output.resolve(id + ".json"), JSON.writeValueAsString(result));
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"reportedOwner", "reportedBen", "all18Owner", "all18Ben", "product-SEP_IRA-PRIMARY"})
    void michiganHistory(String profile) throws Exception {
        var id = "I05-MI-" + profile;
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            var result = session.observe(id, fixtures.create(id));
            assertEquals("CALCULATED", result.get("outcome"), result::toString);
            var saved = session.controller.getAcceptedProjectionSnapshot();
            verify(profile, StateTaxJurisdiction.MI, saved);
            var output = Files.createDirectories(Path.of("target", "2aca-observations"));
            Files.writeString(output.resolve(id + ".json"), JSON.writeValueAsString(result));
            Files.writeString(output.resolve(id + "-annual.json"), JSON.writeValueAsString(saved.annual()));
            ApprovedAdmissions.verifyAccepted(result, id, ApprovedAdmissions.DETAILED_CA.get(id));
            StateAdmissionTest.verifyHistory(directory, session.controller, saved);
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"reportedOwner", "reportedBen", "all18Owner", "all18Ben", "product-SEP_IRA-PRIMARY",
            "reportedPrimaryDiesOwner", "reportedPrimaryDiesBen", "all18SpouseDiesOwner", "all18SpouseDiesBen"})
    void matrix(String profile) throws Exception {
        compareAcrossStates(profile, false);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "couplePrimaryDiesYoung", "couplePrimaryDiesRmd", "couplePrimaryDiesRmdBen",
            "coupleSpouseDiesRmdBen", "coupleSpouseDiesRmdPost",
            "couplePrimaryDiesYoungBen", "coupleSpouseDiesYoung", "coupleSpouseDiesYoungBen",
            "coupleSpouseDiesRmd", "couplePrimaryDiesRmdPost", "couplePrimaryDiesRmdPostBen",
            "coupleSpouseDiesRmdPostBen"})
    void directIraMatrix(String profile) throws Exception {
        compareAcrossStates(profile, true);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "couplePrimaryDiesPension", "couplePrimaryDiesPensionBen",
            "coupleSpouseDiesSpouseOnlyPension", "coupleSpouseDiesSpouseOnlyPensionBen",
            "couplePrimaryDiesPensionSurv", "couplePrimaryDiesPensionSurvBen",
            "coupleSpouseDiesSpouseOnlyPensionSurv", "coupleSpouseDiesSpouseOnlyPensionSurvBen",
            "couplePrimaryDiesBothPensionSurv", "couplePrimaryDiesBothPensionSurvBen",
            "coupleSpouseDiesBothPensionSurv", "coupleSpouseDiesBothPensionSurvBen",
            "couplePrimaryDiesCondLife", "couplePrimaryDiesCondLifeBen",
            "coupleSpouseDiesCondLife", "coupleSpouseDiesCondLifeBen",
            "couplePrimaryDiesBroker", "couplePrimaryDiesBrokerBen",
            "coupleSpouseDiesBroker", "coupleSpouseDiesBrokerBen"})
    void directIncomeMatrix(String profile) throws Exception {
        compareAcrossStates(profile, true);
    }

    @ParameterizedTest
    @ValueSource(strings = {"scheduledOwner", "scheduledBen", "scheduledSpouseDiesOwner", "scheduledSpouseDiesBen"})
    void scheduledMatrix(String profile) throws Exception {
        compareAcrossStates(profile, true);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "couplePrimaryDiesRmdConvertSched", "couplePrimaryDiesRmdConvertSchedBen",
            "coupleSpouseDiesRmdConvertSched", "coupleSpouseDiesRmdConvertSchedBen",
            "couplePrimaryDiesFullNoBenefitNoPenSchedOwner", "couplePrimaryDiesFullNoBenefitSchedOwner",
            "coupleSpouseDiesFullNoBenefitNoPenSchedBen", "coupleSpouseDiesFullNoBenefitSchedBen",
            "couplePrimaryDiesFullNoBenefitNoPenSchedBen", "couplePrimaryDiesFullNoBenefitSchedBen",
            "coupleSpouseDiesFullNoBenefitNoPenSchedOwner", "coupleSpouseDiesFullNoBenefitSchedOwner"})
    void originalRothMatrix(String profile) throws Exception {
        compareAcrossStates(profile, true);
    }

    @ParameterizedTest
    @ValueSource(strings = {"couplePrimaryDiesCondDate", "couplePrimaryDiesCondDeath", "coupleSpouseDiesCondDeathLump"})
    void taxableBenefitMatrix(String profile) throws Exception {
        compareAcrossStates(profile, true);
    }

    @ParameterizedTest
    @ValueSource(strings = {"couplePrimaryDiesFullSchedOwner", "coupleSpouseDiesFullSchedBen"})
    void scheduledBenefitMatrix(String profile) throws Exception {
        compareAcrossStates(profile, true);
    }

    @ParameterizedTest
    @ValueSource(strings = {"product-SEP_IRA-PRIMARY", "all18Owner", "all18SpouseDiesBen", "reportedOwner",
            "couplePrimaryDiesYoung", "coupleSpouseDiesRmdPost", "couplePrimaryDiesPensionSurv",
            "coupleSpouseDiesBrokerBen", "scheduledBen", "couplePrimaryDiesRmdConvertSched",
            "couplePrimaryDiesFullNoBenefitSchedOwner", "coupleSpouseDiesFullNoBenefitSchedBen"})
    void detailedNiitAcrossStates(String profile) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            for (var code : "MI AZ NC VA IL FL AK NV NH SD TN TX WY PA IA KY GA OK MS AL".split(" ")) {
                String suffix = "-" + code + "-" + profile;
                for (var route : List.of("I02", "I04")) {
                    var control = session.observe(route + suffix, fixtures.create(route + suffix));
                    assertEquals("CALCULATED", control.get("outcome"), control::toString);
                }
                var off = session.observe("I05" + suffix, fixtures.create("I05" + suffix));
                var on = session.observe("I06" + suffix, fixtures.create("I06" + suffix));
                assertEquals(off.get("outcome"), on.get("outcome"), on::toString);
                if (off.containsKey("msg")) {
                    assertEquals("EXPECTED_REFUSAL", on.get("outcome"));
                    assertEquals(off.get("msg"), on.get("msg"));
                    continue;
                }
                assertEquals("CALCULATED", on.get("outcome"), on::toString);
                var snapshot = session.controller.getAcceptedProjectionSnapshot();
                assertEquals(off.get("schema"), on.get("schema"));
                assertEquals(off.get("ledgerDigest"), on.get("ledgerDigest"));
                var rows = JSON.valueToTree(on.get("rows"));
                for (var year : rows) {
                    assertFalse(year.required("off").booleanValue());
                    assertEquals(0, year.required("niit").decimalValue().signum());
                    ((com.fasterxml.jackson.databind.node.ObjectNode) year).remove(List.of("niit", "bounded", "status"));
                }
                assertEquals(JSON.valueToTree(off.get("rows")), rows, suffix);
                for (var year : snapshot.annual().years()) {
                    assertEquals(code, year.state().jurisdiction().name());
                    assertEquals(StateTaxCalculationStatus.CALCULATED, year.state().status());
                }
            }
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"coupleRmdBothPensionSS", "coupleRmdBothPensionSSConvert",
            "coupleSpouseDiesFullNoBenefitSchedOwner", "couplePrimaryDiesFullNoBenefitSchedBen",
            "all18SpouseDiesOwner", "all18SpouseDiesBen"})
    void marriedDetailedNiit(String profile) throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        try (var session = new TaxCompatibilityTest.Session(directory, false)) {
            for (String route : List.of("I01", "I02", "I03", "I04", "I05", "I06")) {
                String id = route + "-MI-" + profile;
                var result = session.observe(id, fixtures.create(id));
                assertEquals("CALCULATED", result.get("outcome"), result::toString);
                var snapshot = session.controller.getAcceptedProjectionSnapshot();
                if (profile.startsWith("coupleRmd")) {
                    var last = snapshot.annual().years().getLast();
                    assertTrue(last.rmd().signum() > 0);
                    assertEquals(2, last.sources().stream().filter(s -> s.pension() != null).count());
                    assertEquals(profile.endsWith("Convert"), last.roth().signum() > 0);
                }
                if (route.equals("I06")) {
                    StateAdmissionTest.verifyHistory(directory, session.controller, snapshot);
                }
            }
        }
    }

    private void compareAcrossStates(String profile, boolean direct) throws Exception {
        boolean taxableBenefit = profile.contains("CondDate") || profile.contains("CondDeath") || profile.contains("FullSched");
        boolean scheduled = profile.startsWith("scheduled");
        boolean originalRoth = profile.contains("Sched");
        boolean income = direct && !originalRoth && !scheduled && !profile.contains("Young") && !profile.contains("Rmd");
        var matrix = taxableBenefit ? "group-d-matrix" : originalRoth ? "cd2-matrix"
                : scheduled ? "cd1-matrix" : income ? "2acc-matrix" : "2acb-matrix";
        var fixtures = new CompatibilityFixtures(directory);
        try (var on = new TaxCompatibilityTest.Session(directory, true);
             var off = new TaxCompatibilityTest.Session(directory, false)) {
            for (var code : "MI AZ NC VA IL FL AK NV NH SD TN TX WY PA IA KY GA OK MS AL".split(" ")) {
                var state = StateTaxJurisdiction.valueOf(code);
                var suffix = "-" + code + "-" + profile;
                var federal = off.observe("I01" + suffix, fixtures.create("I01" + suffix));
                assertEquals("CALCULATED", federal.get("outcome"), federal::toString);
                var control = off.controller.getAcceptedProjectionSnapshot();
                var estimate = off.observe("I03" + suffix, fixtures.create("I03" + suffix));
                assertEquals("CALCULATED", estimate.get("outcome"), estimate::toString);
                var estimated = off.controller.getAcceptedProjectionSnapshot();
                assertEquals(21, estimated.annual().schemaVersion());
                assertEquals(control.annual().accounts(), estimated.annual().accounts());
                if (originalRoth) {
                    DirectIraOracles.verifyOriginalRoth(profile, control);
                    DirectIraOracles.verifyOriginalRoth(profile, estimated);
                } else if (scheduled) {
                    DirectIraOracles.verifyScheduled(profile, control);
                    DirectIraOracles.verifyScheduled(profile, estimated);
                } else if (income) {
                    DirectIraOracles.verifyIncome(profile, control);
                    DirectIraOracles.verifyIncome(profile, estimated);
                } else if (direct) {
                    DirectIraOracles.verify(profile, control);
                    DirectIraOracles.verify(profile, estimated);
                }
                boolean refused = direct ? profile.contains("Young") && List.of("IA", "PA").contains(code)
                        : !profile.startsWith("reported")
                        && List.of("PA", "IA", "KY", "GA", "OK", "MS", "AL").contains(code);
                if (income) refused = code.equals("PA") || code.equals("IA")
                        || code.equals("AL") && profile.contains("Pension");
                if (originalRoth) refused = profile.contains("Full") && !profile.contains("NoPen")
                        && List.of("PA", "IA", "AL").contains(code);
                CompleteProjectionSnapshot reference = null;
                for (var route : List.of("I05null", "I05bas", "I05")) {
                    for (var session : List.of(off, on)) {
                        var id = route + suffix;
                        var plan = fixtures.create(id).plan();
                        assertEquals(switch (route) {
                            case "I05null" -> null;
                            case "I05bas" -> FinancialCalculationMode.BASIC;
                            default -> FinancialCalculationMode.ADVANCED;
                        }, plan.getFinancialCalculationMode(), id);
                        if (scheduled || originalRoth) {
                            var setup = com.daviddunn.retirementplanner.domain.roth.RothConversionConfiguration.scheduling(plan, false);
                            assertTrue(setup.supported(), setup::guidance);
                            assertEquals(!profile.endsWith("Ben"), setup.survivorIra());
                        }
                        var input = FinancialCapabilityResolution.Inputs.capture(plan, session == on);
                        assertNull(input.preference());
                        var capability = input.resolve();
                        var result = session.observe(id, new CompatibilityFixtures.Scenario(plan, session == on));
                        assertEquals(input.document(), CompleteProjectionSnapshot.freeze(plan), id);
                        if ((income || originalRoth) && refused) {
                            assertEquals("EXPECTED_REFUSAL", result.get("outcome"), result::toString);
                            var message = result.get("msg").toString();
                            if (profile.contains("Life") || taxableBenefit && !code.equals("AL")) {
                                assertEquals(FinancialCapabilityResolution.Boundary.SOURCE, capability.boundary());
                                assertEquals(capability.detail(), message);
                            } else {
                                assertEquals(FinancialCapabilityResolution.Boundary.EXECUTION_REQUIRED, capability.boundary());
                                assertEquals("StateTaxUnavailableException", result.get("result"), result::toString);
                                assertTrue(message.contains(state.displayName() + (originalRoth ? " in 2034" : " in 2026")), message);
                                var reason = code.equals("AL") ? "DB-versus-DC" : profile.contains("Broker")
                                        ? "MISSING_DISTRIBUTION_BASIS" : "MISSING_RETIREMENT_QUALIFICATION";
                                assertTrue(message.contains(reason), message);
                            }
                            if (route.equals("I05") && session == off) {
                                var output = Files.createDirectories(Path.of("target", matrix));
                                Files.writeString(output.resolve(code + "-" + profile + ".json"), JSON.writeValueAsString(result));
                            }
                            continue;
                        }
                        if (direct && refused) {
                            assertEquals(FinancialCapabilityResolution.Boundary.EXECUTION_REQUIRED, capability.boundary());
                            assertEquals("EXPECTED_REFUSAL", result.get("outcome"), result::toString);
                            assertEquals("StateTaxUnavailableException", result.get("result"), result::toString);
                            String message = result.get("msg").toString();
                            assertTrue(message.contains(state.displayName() + " in 2026"), message);
                            assertTrue(message.contains(code.equals("PA") ? "MISSING_DISTRIBUTION_BASIS"
                                    : "MISSING_RETIREMENT_QUALIFICATION"), message);
                            continue;
                        }
                        if (refused) {
                            assertEquals(FinancialCapabilityResolution.Boundary.CONFIGURATION, capability.boundary(), id);
                            assertEquals("EXPECTED_REFUSAL", result.get("outcome"), result::toString);
                            assertEquals("UnsupportedOperationException", result.get("result"), id);
                            assertEquals(capability.detail(), result.get("msg"), id);
                            assertTrue(capability.detail().contains(profile.startsWith("product")
                                    ? "SEP IRA receipt classification" : "employer plan qualification"));
                            continue;
                        }
                        assertEquals("CALCULATED", result.get("outcome"), result::toString);
                        assertEquals(FinancialCapabilityResolution.Boundary.EXECUTION_REQUIRED, capability.boundary());
                        var saved = session.controller.getAcceptedProjectionSnapshot();
                        assertEquals(plan.getFinancialCalculationMode(), saved.restoreInputs().getFinancialCalculationMode());
                        if (reference == null) {
                            if (direct) {
                                if (originalRoth) DirectIraOracles.verifyOriginalRoth(profile, saved);
                                else if (scheduled) DirectIraOracles.verifyScheduled(profile, saved);
                                else if (income) DirectIraOracles.verifyIncome(profile, saved);
                                else DirectIraOracles.verify(profile, saved);
                                var output = Files.createDirectories(Path.of("target", matrix));
                                Files.writeString(output.resolve(code + "-" + profile + ".json"),
                                        JSON.writeValueAsString(saved.annual()));
                            } else {
                                verify(profile, state, saved);
                            }
                            reference = saved;
                            var detail = saved.annual();
                            for (var other : List.of(control.annual(), estimated.annual())) {
                                assertEquals(other.accounts(), detail.accounts());
                                assertEquals(other.spousal401kRollovers(), detail.spousal401kRollovers());
                                // Each route funds its own taxes before the next December balance.
                                // Direct cases check each obligation against its own prior balance.
                                if (!direct) assertEquals(other.beneficiaryIraObligations(), detail.beneficiaryIraObligations());
                                assertEquals(other.beneficiary401kObligations(), detail.beneficiary401kObligations());
                                if (originalRoth) assertEquals(other.rothSuccession(), detail.rothSuccession());
                                if (other.rothSuccession() != null) {
                                    assertEquals(other.rothSuccession().transfers(), detail.rothSuccession().transfers());
                                }
                            }
                            if (state.usesNoGeneralIndividualIncomeTaxModel()) {
                                assertEquals(federal.get("ledgerDigest"), result.get("ledgerDigest"));
                                var rows = JSON.valueToTree(federal.get("rows"));
                                rows.forEach(y -> ((com.fasterxml.jackson.databind.node.ObjectNode) y).put("off", false));
                                assertEquals(rows, JSON.valueToTree(result.get("rows")), id);
                            }
                        } else {
                            assertEquals(reference.annual(), saved.annual(), id);
                        }
                    }
                }
            }
        }
    }

    private static void verify(String profile, StateTaxJurisdiction state, CompleteProjectionSnapshot saved) {
        assertEquals(4, saved.version());
        var annual = saved.annual();
        boolean sep = profile.startsWith("product");
        boolean expanded = profile.startsWith("all18");
        boolean beneficiary = profile.endsWith("Ben");
        assertEquals(sep ? 1 : expanded ? 22 : 8, annual.schemaVersion());
        assertEquals(!sep, saved.federalSuccessionApplied());
        assertEquals(!sep, saved.usesFrozenFederalOwnershipForReporting());
        var years = saved.restoreProjection().getYears();
        for (var year : years) {
            var row = annual.years().get(year.getCalendarYear() - years.getFirst().getCalendarYear());
            boolean joint = !sep && year == years.getFirst();
            assertEquals(joint ? "MARRIED_FILING_JOINTLY" : "SINGLE", row.medicare().bracket().filingStatus().name());
            assertEquals(1, row.medicare().participants());
            assertEquals(0, row.agi().compareTo(row.medicare().magi()));
            assertEquals(0, row.medicare().total().compareTo(year.getAnnualMedicarePremium()));
            assertFalse(year.stateLocalTaxesDisabled());
            assertEquals(state, year.getStateTaxJurisdiction());
            assertEquals(StateTaxCalculationStatus.CALCULATED, year.stateTaxCalculation().orElseThrow().calculationStatus());
            assertTrue(year.getIncomeSources().stream().noneMatch(source -> source.niit().isPresent()));
            money("2434.80", year.getAnnualMedicarePremium());
            DetailedRetirementOracles.verify(state, profile, annual, row, joint);
            var balance = year.getEndingAccountSnapshots().stream().map(a -> a.getEndingBalance())
                    .reduce(year.getEndingRetainedNonQualifiedAssets(), BigDecimal::add);
            money(year.getEndingInvestableAssets().toPlainString(), balance.setScale(2, java.math.RoundingMode.HALF_UP));
        }
        if (sep) {
            assertTrue(years.getFirst().getTaxFundingWithdrawal().signum() > 0);
            return;
        }
        CompatibilityLedger.verifySuccession(saved);
        assertFalse(annual.traditionalOwnershipForReporting(saved).apply(years.getLast().getCalendarYear()).isEmpty());
        if (state == StateTaxJurisdiction.MI) {
            assertTrue(saved.independentTaxDisclosure().contains("successor"));
        }
        if (expanded) {
            money("72000", years.getFirst().getRequiredMinimumDistribution());
            money("4280", years.getFirst().getFederalIncomeTax());
            money(beneficiary ? "103405.39" : "92035.59", years.getLast().getRequiredMinimumDistribution());
            assertEquals(4, annual.beneficiary401kObligations().size());
            if (beneficiary) assertNull(annual.spousal401kRollovers());
            else assertEquals(4, annual.spousal401kRollovers().size());
            for (int i = 0; i < 4; i++) {
                var minimum = annual.beneficiary401kObligations().get(i);
                assertEquals(List.of(2, 3, 4, 8).get(i), minimum.source().account());
                money(i == 0 ? "384000" : "192000", minimum.priorBalance());
                money("14.8", minimum.divisor());
                money(i == 0 ? "25945.95" : "12972.97", minimum.requiredAmount());
                if (!beneficiary) {
                    var transfer = annual.spousal401kRollovers().get(i);
                    assertEquals(minimum.source(), transfer.source());
                    assertEquals(minimum.beneficiary(), transfer.survivor());
                    money(i == 0 ? "358054.05" : "179027.03", transfer.eligibleTransferredBalance());
                }
            }
            var roth = annual.rothSuccession();
            assertFalse(roth.policy().contains("ONLY") || roth.policy().contains("FL-BASIC"));
            assertEquals(3, roth.transfers().size());
            for (int i = 0; i < 3; i++) {
                var credit = roth.transfers().get(i);
                assertEquals(List.of(7, 11, 12).get(i), credit.source().account());
                assertEquals(6, credit.destination().account());
                money(List.of("350000", "50000", "75000").get(i), credit.amount());
                money("0", credit.sourceClosingPrincipal());
            }
            money("575000", roth.transfers().getLast().destinationAfterCredit());
            money("475000", roth.transfers().stream().map(t -> t.amount()).reduce(ZERO, BigDecimal::add));
        } else {
            money(beneficiary ? "10000" : "15000", years.get(2).getRequiredMinimumDistribution());
            money(beneficiary ? "19118.96" : "14806.26", years.getLast().getRequiredMinimumDistribution());
            assertEquals(beneficiary, years.getLast().beneficiaryIraRmd() != null);
        }
    }

    @Test
    void nativeSamples() throws Exception {
        var fixtures = new CompatibilityFixtures(directory);
        var repository = new com.daviddunn.retirementplanner.persistence.JsonRetirementPlanRepository();
        var samples = Path.of("docs", "STATE-RESTORE-2A-samples");
        for (var id : List.of("I05null-MI-reportedOwner", "I05bas-MI-reportedBen", "I05-TX-all18Owner",
                "I05null-MI-all18Ben", "I05bas-NC-product-SEP_IRA-PRIMARY", "I05-PA-product-SEP_IRA-PRIMARY")) {
            var plan = fixtures.create(id).plan();
            plan.getHousehold().peopleByOwner().forEach((owner, person) ->
                    person.setMortalityCategory(owner == AccountOwnership.PRIMARY ? MortalityCategory.MALE : MortalityCategory.FEMALE));
            var file = Files.copy(samples.resolve(id + ".json"), directory.resolve(id + ".json"));
            var loaded = repository.load(file);
            assertEquals(CompleteProjectionSnapshot.freeze(plan), CompleteProjectionSnapshot.freeze(loaded));
            try (var session = new TaxCompatibilityTest.Session(directory, false)) {
                var result = session.observe(id, new CompatibilityFixtures.Scenario(loaded, false));
                assertEquals(id.contains("-PA-") ? "EXPECTED_REFUSAL" : "CALCULATED", result.get("outcome"), result::toString);
            }
        }
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> expected + " vs " + actual);
    }
}
