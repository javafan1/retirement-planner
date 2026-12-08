package com.daviddunn.retirementplanner.ui.views;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.SpousalInheritancePlanningEvidence;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.Expense;
import com.daviddunn.retirementplanner.domain.financial.ExpenseType;
import com.daviddunn.retirementplanner.domain.financial.GrowthCategory;
import com.daviddunn.retirementplanner.domain.financial.Roth401K;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.financial.SpousalRothRolloverLinkage;
import com.daviddunn.retirementplanner.domain.financial.Traditional403B;
import com.daviddunn.retirementplanner.domain.financial.TraditionalIRA;
import com.daviddunn.retirementplanner.domain.income.SocialSecurityIncome;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;
import com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult;
import com.daviddunn.retirementplanner.domain.projection.SpousalIraRmdExecutionTest;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.tax.TaxFundingCalculator;
import com.daviddunn.retirementplanner.domain.tax.state.ProductionStateTaxResult;
import com.daviddunn.retirementplanner.domain.tax.state.ProductionStateTaxService;
import com.daviddunn.retirementplanner.domain.tax.state.StateTaxCalculationStatus;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class SpousalAdmissionFreshnessTest {
    @ParameterizedTest
    @CsvSource({"PRIMARY_DIES,SPOUSE_AS_OWNER", "PRIMARY_DIES,SPOUSE_AS_BENEFICIARY",
            "SPOUSE_DIES,SPOUSE_AS_OWNER", "SPOUSE_DIES,SPOUSE_AS_BENEFICIARY"})
    void retainedTwoIraRunUsesCertifiedTraditionalAuthority(DeathScenario death,
            SpousalInheritanceAssumption.Treatment treatment) {
        var plan = twoIras(death, treatment);
        excludeMedicareThroughHorizon(plan);
        var deceased = death == DeathScenario.PRIMARY_DIES ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var originalAccount = plan.getAccountPortfolio().getAccounts(deceased).getFirst();
        plan.getAccountPortfolio().addAccount(new TraditionalIRA(originalAccount.getName(), deceased, BigDecimal.ZERO));
        var controller = new ApplicationController();
        controller.newUserPlan(plan);
        assertNull(controller.getAcceptedProjectionSnapshot());
        assertTrue(ProjectionEngine.requestsAppliedSpousalIraRmd(plan));
        assertFalse(ProjectionEngine.requestsRothSuccession(plan));
        assertFalse(ProjectionEngine.requestsSpousalIraDeathYear(plan));
        var accepted = com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture.capture(plan, java.util.UUID.randomUUID());

        assertEquals(15, accepted.annual().schemaVersion());
        assertTrue(accepted.provenance().contains("FEDERAL-SPOUSAL-RETIREMENT-V1"));
        var ledger = new AccountProjectionLedger(accepted);
        boolean primaryDies = death == DeathScenario.PRIMARY_DIES;
        int occurrence = primaryDies ? 0 : 1;
        assertEquals("Restricted", ledger.rows(0).get(occurrence).status());
        var successor = ledger.rows(1).get(occurrence);
        var survivor = primaryDies ? "SPOUSE" : "PRIMARY";
        assertEquals(treatment == SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER
                ? survivor : survivor + " (beneficiary)", successor.effectiveOwner());
        assertEquals(0, new BigDecimal("100000").compareTo(successor.closing()));
        assertEquals(successor.effectiveOwner(), ledger.rows(1).getLast().effectiveOwner());
        assertEquals(0, ledger.rows(1).getLast().closing().signum());
        assertNotEquals(successor.occurrence(), ledger.rows(1).getLast().occurrence());
        assertEquals(0, accepted.restoreProjection().getYearAt(0).getRequiredMinimumDistribution().signum());

        var legacyRun = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                new ProjectionEngine().projectSpousalSuccessorOrdinary(plan));
        var oldAnnual = RetainedProjectionSnapshot.captureSpousalSuccessorOrdinary(legacyRun.projection());
        var old = markerAbsentControl(accepted, oldAnnual);
        assertTrue(old.survivorFundingPolicy().isEmpty());
        assertEquals(oldAnnual, RetainedProjectionSnapshot.captureSpousalSuccessorOrdinary(old.restoreProjection()));
        assertEquals(successor.effectiveOwner(), new AccountProjectionLedger(old).rows(1).get(occurrence).effectiveOwner());
    }

    static CompleteProjectionSnapshot markerAbsentControl(CompleteProjectionSnapshot accepted,
            RetainedProjectionSnapshot oldAnnual) {
        var plan = accepted.restoreExecutionPlan();
        var oldCalculation = accepted.federalRetirementProfile().isEmpty()
                ? accepted.provenance().split("; ", 3)[2]
                        .replace("; survivor-funding=" + accepted.survivorFundingPolicy(), "")
                : com.daviddunn.retirementplanner.app.projection.ConditionalBenefitExecutionSemantics.completed(
                        plan, accepted.inputsDocument(), oldAnnual,
                        com.daviddunn.retirementplanner.app.projection.PensionSelectionSemantics.PROVENANCE);
        var oldProvenance = SpousalInheritancePlanningEvidence.completed(
                plan.getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance(),
                accepted.inputsDocument(), oldAnnual, oldCalculation);
        return new CompleteProjectionSnapshot(accepted.version(), accepted.id(), accepted.owner(), accepted.sourcePlanId(),
                accepted.acceptedAt(), accepted.inputsDocument(), accepted.inputDigest(), oldProvenance,
                oldAnnual, accepted.nonInvestable(), accepted.summary(), accepted.people());
    }

    @ParameterizedTest
    @CsvSource({"PRIMARY_DIES,SPOUSE_AS_OWNER", "PRIMARY_DIES,SPOUSE_AS_BENEFICIARY",
            "SPOUSE_DIES,SPOUSE_AS_OWNER", "SPOUSE_DIES,SPOUSE_AS_BENEFICIARY"})
    void deathYearFundingUsesSurvivorAfterHistoricalAllocatorRefuses(DeathScenario death,
            SpousalInheritanceAssumption.Treatment treatment, @TempDir Path directory) {
        var plan = twoIras(DeathScenario.BOTH_SURVIVE, treatment);
        var deceased = death == DeathScenario.PRIMARY_DIES ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var survivor = deceased == AccountOwnership.PRIMARY ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var survivorIra = plan.getAccountPortfolio().getAccounts(survivor).getFirst();
        plan.getAccountPortfolio().removeAccount(survivorIra);
        plan.getAccountPortfolio().addAccount(survivorIra);
        var controller = new ApplicationController();
        controller.newUserPlan(plan);
        assertNotNull(com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture
                .produceAndOpen(controller, directory));
        plan = controller.getCurrentPlan();
        var previous = controller.getAcceptedProjectionSnapshot();
        plan.setPlanningAssumptions(twoIras(death, treatment).getPlanningAssumptions());
        changed(controller);
        assertTrue(ProjectionEngine.requestsAppliedSpousalIraRmd(plan));
        var edited = plan;
        var originalFailure = assertThrows(SpousalIraRmdUnavailable.class,
                () -> new ProjectionEngine().projectSpousalSuccessorOrdinary(edited));
        assertTrue(originalFailure.getMessage().contains("lacks effective ordinary successor withdrawal authorization"));
        assertSame(previous, controller.getAcceptedProjectionSnapshot());
        assertEquals(1, previous.annual().schemaVersion());
        assertNotNull(com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture
                .produceAndOpen(controller, directory));
        var accepted = controller.getAcceptedProjectionSnapshot();
        assertNotEquals(previous.id(), accepted.id());
        assertTrue(accepted.provenance().contains("FEDERAL-AUTHORIZED-SURVIVOR-FUNDING-V1"));
        var year = accepted.restoreProjection().getYearAt(0);
        assertEquals(0, new BigDecimal("100000").compareTo(year.getEndingAccountSnapshots().getFirst().getEndingBalance()));
        assertEquals(0, new BigDecimal("97565.20").compareTo(year.getEndingAccountSnapshots().get(1).getEndingBalance()));
        assertEquals(0, new BigDecimal("2434.80").compareTo(year.getAdjustedGrossIncome()));
        assertEquals(0, year.getRequiredMinimumDistribution().signum());
        assertEquals(0, year.getTaxFundingWithdrawal().signum());
        var receipt = year.getIncomeSources().stream().filter(source -> source.account().isPresent()).findFirst().orElseThrow();
        assertEquals(survivor, receipt.owner().orElseThrow());
    }

    @ParameterizedTest
    @CsvSource({"false", "true"})
    void deathYearTaxFundingUsesTheSameSourceAndReplaysAfterSaveAndSwap(boolean mixed, @TempDir Path directory) throws Exception {
        var plan = twoIras(DeathScenario.PRIMARY_DIES, SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER);
        excludeMedicareThroughHorizon(plan);
        var death = LocalDate.of(2033, 1, 1);
        plan.getHousehold().addExpense(new Expense("Synthetic one-time expense", new BigDecimal("41200"),
                GrowthCategory.GENERAL, death, death, ExpenseType.ONE_TIME));
        if (mixed) {
            var portfolio = plan.getAccountPortfolio();
            var employer = new Roth401K("Synthetic employer Roth", AccountOwnership.PRIMARY, new BigDecimal("50000"));
            var destination = new RothIRA("Synthetic receiving Roth IRA", AccountOwnership.SPOUSE, BigDecimal.ZERO);
            portfolio.addAccount(new RothIRA("Synthetic deceased Roth IRA", AccountOwnership.PRIMARY, new BigDecimal("100000")));
            portfolio.addAccount(employer);
            portfolio.addAccount(destination);
            SpousalRothRolloverLinkage.confirm(portfolio, employer, death, AccountOwnership.SPOUSE, destination);
        }
        var controller = new ApplicationController();
        controller.newUserPlan(plan);
        assertNotNull(com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture
                .produceAndOpen(controller, directory));
        var original = controller.getAcceptedProjectionSnapshot();
        assertEquals(mixed ? 14 : 15, original.annual().schemaVersion());
        var year = original.restoreProjection().getYearAt(0);
        var cash = year.getHouseholdCashSettlement();
        // MFJ deduction 32,200 and the 10% bracket give t = 0.10 * (41,200 + t - 32,200).
        nearMoney("41200", cash.spendingWithdrawal());
        nearMoney("1000", year.getTaxFundingWithdrawal());
        nearMoney("1000", year.getFederalIncomeTax());
        nearMoney("42200", year.getAdjustedGrossIncome());
        nearMoney("100000", year.getEndingAccountSnapshots().getFirst().getEndingBalance());
        nearMoney("57800", year.getEndingAccountSnapshots().get(1).getEndingBalance());
        assertTrue(year.getIncomeSources().stream().filter(source -> source.account().isPresent())
                .allMatch(source -> source.owner().orElseThrow() == AccountOwnership.SPOUSE));
        if (mixed) {
            var transfer = original.annual().rothSuccession().transfers().getFirst();
            nearMoney("50000", transfer.destinationAfterCredit());
            assertEquals(death.plusYears(1), transfer.effectiveDate());
        }
        var originalProvenance = original.provenance();
        String appliedRevision = mixed ? "; survivor-funding=" + original.survivorFundingPolicy()
                : CompleteProjectionSnapshot.federalTraditionalIraStamp(plan);
        assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot(original.version(),
                original.id(), original.owner(), original.sourcePlanId(), original.acceptedAt(), original.inputsDocument(),
                original.inputDigest(), originalProvenance.replace(appliedRevision, ""),
                original.annual(), original.nonInvestable(), original.summary(), original.people()));
        assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot(original.version(),
                original.id(), original.owner(), original.sourcePlanId(), original.acceptedAt(), original.inputsDocument(),
                original.inputDigest(), originalProvenance.replace(appliedRevision, appliedRevision + "-UNSUPPORTED"),
                original.annual(), original.nonInvestable(), original.summary(), original.people()));

        controller.saveCurrentAsBaseline("Synthetic funding baseline");
        controller.invalidateProjection();
        assertNotNull(com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture
                .produceAndOpen(controller, directory));
        var current = controller.getAcceptedProjectionSnapshot();
        Path file = directory.resolve("synthetic-funding.json");
        controller.saveAs(file);
        var reopened = new ApplicationController();
        reopened.open(file);
        reopened.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertEquals(current.annual(), reopened.getAcceptedProjectionSnapshot().annual());
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                .get(15, TimeUnit.SECONDS)));
        assertEquals(original.id(), reopened.getAcceptedProjectionSnapshot().id());
        assertEquals(original.annual(), reopened.getAcceptedProjectionSnapshot().annual());
        reopened.save();
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                .get(15, TimeUnit.SECONDS)));
        assertEquals(current.id(), reopened.getAcceptedProjectionSnapshot().id());
    }

    @Test
    void syntheticStateLiabilityChangesAmountsWithoutChangingAuthority() {
        var plan = twoIras(DeathScenario.PRIMARY_DIES, SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER);
        excludeMedicareThroughHorizon(plan);
        var death = LocalDate.of(2033, 1, 1);
        plan.getHousehold().addExpense(new Expense("Synthetic one-time expense", new BigDecimal("41200"),
                GrowthCategory.GENERAL, death, death, ExpenseType.ONE_TIME));
        var state = new ProductionStateTaxService(java.util.Map.of(StateTaxJurisdiction.FL, request ->
                new ProductionStateTaxResult(StateTaxJurisdiction.FL, request.assumptions().calculationMethod(),
                        StateTaxCalculationStatus.CALCULATED,
                        request.taxYear() == 2033 ? new BigDecimal("900") : BigDecimal.ZERO,
                        java.util.List.of("Synthetic fixed liability"), java.util.Optional.empty())));
        var engine = new ProjectionEngine(new TaxFundingCalculator(state));
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class, engine.projectFederalTraditionalIra(plan));
        var year = result.projection().getYearAt(0);
        nearMoney("2000", year.getTaxFundingWithdrawal());
        nearMoney("1100", year.getFederalIncomeTax());
        nearMoney("900", year.getStateIncomeTax());
        nearMoney("43200", year.getAdjustedGrossIncome());
        nearMoney("100000", year.getEndingAccountSnapshots().getFirst().getEndingBalance());
        nearMoney("56800", year.getEndingAccountSnapshots().get(1).getEndingBalance());
    }

    @Test
    void successorReceiptsAreAttributedInEveryStatePricingTrial() {
        var plan = twoIras(DeathScenario.PRIMARY_DIES, SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER);
        excludeMedicareThroughHorizon(plan);
        var yearStart = LocalDate.of(2034, 1, 1);
        plan.getHousehold().addExpense(new Expense("Synthetic successor expense", new BigDecimal("25100"),
                GrowthCategory.GENERAL, yearStart, yearStart, ExpenseType.ONE_TIME));
        var trials = new java.util.concurrent.atomic.AtomicInteger();
        var state = new ProductionStateTaxService(java.util.Map.of(StateTaxJurisdiction.FL, request -> {
            if (request.taxYear() == 2034) {
                var receipts = request.income().getIncomeSources().stream()
                        .filter(source -> source.account().isPresent()).toList();
                assertFalse(receipts.isEmpty());
                for (var source : receipts) {
                    assertEquals(AccountOwnership.PRIMARY, source.account().orElseThrow().owner());
                    assertEquals(AccountOwnership.SPOUSE, source.owner().orElseThrow());
                    assertTrue(source.successorOrdinary().isPresent());
                }
                if (receipts.stream().anyMatch(source -> source.purpose()
                        == com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Purpose.TAX_FUNDING)) {
                    trials.incrementAndGet();
                }
            }
            return new ProductionStateTaxResult(StateTaxJurisdiction.FL, request.assumptions().calculationMethod(),
                    StateTaxCalculationStatus.CALCULATED, BigDecimal.ZERO, java.util.List.of(), java.util.Optional.empty());
        }));
        var engine = new ProjectionEngine(new TaxFundingCalculator(state));
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class, engine.projectFederalTraditionalIra(plan));
        nearMoney("1000", result.projection().getYearAt(1).getTaxFundingWithdrawal());
        assertTrue(trials.get() > 1);
    }

    @Test
    void insufficientAuthorizedFundingRetainsThePriorSnapshot(@TempDir Path directory) {
        var treatment = SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER;
        var plan = twoIras(DeathScenario.BOTH_SURVIVE, treatment);
        var controller = new ApplicationController();
        controller.newUserPlan(plan);
        assertNotNull(com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture
                .produceAndOpen(controller, directory));
        plan = controller.getCurrentPlan();
        var prior = controller.getAcceptedProjectionSnapshot();
        plan.setPlanningAssumptions(twoIras(DeathScenario.PRIMARY_DIES, treatment).getPlanningAssumptions());
        plan.getAccountPortfolio().getAccounts(AccountOwnership.SPOUSE).getFirst().setCurrentBalance(BigDecimal.ZERO);
        changed(controller);
        var outcome = ProjectionEngine.forAuthorizedSurvivorFunding().projectFederalTraditionalIra(plan);
        var failure = assertInstanceOf(ProjectionExecutionResult.InsufficientFunds.class, outcome).fundingFailure();
        assertEquals(2033, failure.calendarYear());
        assertEquals(0, failure.availableAmount().signum());
        assertSame(prior, controller.getAcceptedProjectionSnapshot());
    }

    private static void nearMoney(String expected, BigDecimal actual) {
        assertTrue(new BigDecimal(expected).subtract(actual).abs().compareTo(new BigDecimal("0.01")) <= 0,
                () -> "Expected " + expected + ", got " + actual);
    }

    @ParameterizedTest
    @CsvSource({"PRIMARY_DIES,PRIMARY,SPOUSE", "SPOUSE_DIES,SPOUSE,PRIMARY"})
    void retainedSchemaOneSurvivesRefusalsAndConfirmedRolloverUsesFrozenOccurrences(DeathScenario death,
            AccountOwnership deceased, AccountOwnership survivor, @TempDir Path directory) {
        var plan = twoIras(DeathScenario.BOTH_SURVIVE, SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER);
        excludeMedicareThroughHorizon(plan);
        var controller = new ApplicationController();
        controller.newPlan(plan);
        assertNotNull(com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture
                .produceAndOpen(controller, directory));
        plan = controller.getCurrentPlan();
        var legacy = controller.getAcceptedProjectionSnapshot();
        assertEquals(1, legacy.annual().schemaVersion());
        var deathPlan = twoIras(death, SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER);
        plan.setPlanningAssumptions(deathPlan.getPlanningAssumptions());
        changed(controller);
        assertSame(legacy, controller.getAcceptedProjectionSnapshot());
        assertFalse(legacy.matches(plan));

        var portfolio = plan.getAccountPortfolio();
        var destination = new RothIRA("Receiving IRA", survivor, BigDecimal.ZERO);
        portfolio.addAccount(destination);
        assertFalse(ProjectionEngine.requestsRothSuccession(plan));
        assertDetachedSchema(plan, 8, "survivor Roth IRA only");
        portfolio.addAccount(new RothIRA("Own treatment IRA", deceased, new BigDecimal("100000")));
        assertTrue(ProjectionEngine.requestsRothSuccession(plan));
        assertDetachedSchema(plan, 14, "add deceased Roth IRA");
        var employer = new Roth401K("Designated employer Roth", deceased, new BigDecimal("50000"));
        portfolio.addAccount(employer);
        changed(controller);
        assertTrue(ProjectionEngine.requestsRothSuccession(plan));
        refuse(controller, legacy, "confirm");

        SpousalRothRolloverLinkage.confirm(portfolio, employer, LocalDate.of(2033, 1, 1), survivor, destination);
        var unsupported = new Traditional403B("Synthetic unsupported employer", deceased, new BigDecimal("123456"));
        portfolio.addAccount(unsupported);
        changed(controller);
        var family = refuse(controller, legacy, "Unsupported deceased retirement account in Roth succession");
        assertTrue(family.getMessage().contains(unsupported.getName()));
        assertTrue(family.getMessage().contains(deceased.name()));
        assertFalse(family.getMessage().contains("123456"));
        portfolio.removeAccount(unsupported);
        changed(controller);
        assertNotNull(com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture
                .produceAndOpen(controller, directory));
        var accepted = controller.getAcceptedProjectionSnapshot();
        assertNotEquals(legacy.id(), accepted.id());
        assertEquals(14, accepted.annual().schemaVersion());
        var event = accepted.annual().rothSuccession().transfers().getFirst();
        assertEquals(LocalDate.of(2034, 1, 1), event.effectiveDate());
        assertEquals(0, new BigDecimal("50000").compareTo(event.amount()));
        assertEquals(0, event.sourceClosingPrincipal().signum());
        assertEquals(0, new BigDecimal("50000").compareTo(event.destinationAfterCredit()));
        var editedPortfolio = controller.getCurrentPlan().getAccountPortfolio();
        var restoredDestination = editedPortfolio.getAccounts().stream()
                .filter(account -> account.getOwnership() == survivor && account.getName().equals(destination.getName()))
                .findFirst().orElseThrow();
        editedPortfolio.removeAccount(restoredDestination);
        editedPortfolio.addAccount(new RothIRA(destination.getName(), survivor, BigDecimal.ZERO));
        changed(controller);
        refuse(controller, accepted, "receiving Roth IRA");
    }

    private static RetirementPlan twoIras(DeathScenario death, SpousalInheritanceAssumption.Treatment treatment) {
        var plan = SpousalIraRmdExecutionTest.fixture(death, 2033, "100000", "100000", false);
        var assumptions = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(assumptions.getEconomicAssumptions()
                .withSpousalInheritance(new SpousalInheritanceAssumption(treatment))));
        for (var account : java.util.List.copyOf(plan.getAccountPortfolio().getAccounts())) {
            if (account.getType() != AccountType.TRADITIONAL_IRA) plan.getAccountPortfolio().removeAccount(account);
        }
        return plan;
    }

    private static void changed(ApplicationController controller) {
        controller.markModified();
        controller.invalidateProjection();
    }

    private static void excludeMedicareThroughHorizon(RetirementPlan plan) {
        var birth = LocalDate.of(1973, 6, 15);
        plan.getHousehold().peopleByOwner().forEach((owner, person) -> {
            person.setBirthDate(birth);
            java.util.List.copyOf(person.getIncomeSources()).forEach(person::removeIncomeSource);
            person.addIncomeSource(new SocialSecurityIncome("Synthetic zero benefit", owner, birth.plusYears(70),
                    null, BigDecimal.ZERO, 70, BigDecimal.ZERO, 2033));
        });
    }

    private static void assertDetachedSchema(RetirementPlan plan, int schema, String scenario) {
        var snapshot = com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture
                .capture(plan, java.util.UUID.randomUUID());
        assertEquals(schema, snapshot.annual().schemaVersion(), scenario);
    }

    private static SpousalIraRmdUnavailable refuse(ApplicationController controller, CompleteProjectionSnapshot previous,
            String detail) {
        var failure = assertThrows(SpousalIraRmdUnavailable.class, () -> ProjectionEngine.forAuthorizedSurvivorFunding()
                .projectSpousalRothEmployerSuccession(controller.getCurrentPlan()));
        assertTrue(failure.getMessage().toLowerCase(java.util.Locale.ROOT).contains(detail.toLowerCase(java.util.Locale.ROOT)),
                failure::getMessage);
        assertSame(previous, controller.getAcceptedProjectionSnapshot());
        assertFalse(previous.matches(controller.getCurrentPlan()));
        System.out.printf("refusal revision=%d digest=%s before=%s accepted=%s schema=%d fresh=false reason=%s%n",
                controller.getSourcePlanRevision(), CompleteProjectionSnapshot.digest(
                        CompleteProjectionSnapshot.freeze(controller.getCurrentPlan())),
                previous.id(), previous.id(), previous.annual().schemaVersion(), failure.getMessage());
        return failure;
    }
}
