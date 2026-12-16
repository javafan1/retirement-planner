package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.domain.financial.Account;
import com.daviddunn.retirementplanner.domain.financial.RolloverIRA;
import com.daviddunn.retirementplanner.domain.financial.TraditionalIRA;
import com.daviddunn.retirementplanner.domain.financial.Traditional401K;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.SpousalInheritanceAssumption;
import com.daviddunn.retirementplanner.domain.model.RetirementParticipantFacts;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.domain.roth.*;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class CombinedSpousalExecutionTest {
    @Test
    void combinedRefusalPreservesLastSuccessForPaidOpeningAndMissingPlanTerms() {
        var plan = fixture(true, true, true);
        var employer = plan.getAccountPortfolio().getAccounts().getFirst();
        // Explicit Basic with state enabled selects the estimator. Exercise the actual
        // pre-mode detailed route and independently protect the original Basic history.
        var controller = new ApplicationController();
        controller.newPlan(new com.daviddunn.retirementplanner.domain.model.RetirementPlan(
                plan.getHousehold(), plan.getAccountPortfolio(), plan.getPlanningAssumptions(),
                plan.getRothConversionRequest(), plan.getNonInvestableAssets()));
        assertNotNull(controller.getCurrentProjection());
        var owner = controller.getAnalysisSessionId();
        var detailed = LegacyDetailedStateHistoryFixture.capture(plan, owner);
        assertEquals(13, detailed.annual().schemaVersion());
        assertEquals(detailed.annual().schemaVersion(), controller.getAcceptedProjectionSnapshot().annual().schemaVersion());
        var id = controller.getAcceptedProjectionSnapshot().id();
        var opening = employer.getOpeningRmdAccountData();
        employer.setOpeningRmdAccountData(new OpeningRmdAccountData(2040, new BigDecimal("404000"),
                new BigDecimal("4000"), true));
        controller.invalidateProjection();
        var paid = assertThrows(SpousalIraRmdUnavailable.class, controller::getCurrentProjection);
        assertTrue(paid.getMessage().contains("unpaid opening-at-death"));
        assertEquals(paid.getMessage(), assertThrows(SpousalIraRmdUnavailable.class,
                () -> LegacyDetailedStateHistoryFixture.capture(plan, owner)).getMessage());
        assertEquals(id, controller.getAcceptedProjectionSnapshot().id());
        employer.setOpeningRmdAccountData(opening);
        employer.setRetirementParticipantFacts(RetirementParticipantFacts.UNKNOWN);
        controller.invalidateProjection();
        var terms = assertThrows(SpousalIraRmdUnavailable.class, controller::getCurrentProjection);
        assertTrue(terms.getMessage().contains("401(k)"));
        assertEquals(terms.getMessage(), assertThrows(SpousalIraRmdUnavailable.class,
                () -> LegacyDetailedStateHistoryFixture.capture(plan, owner)).getMessage());
        assertEquals(id, controller.getAcceptedProjectionSnapshot().id());
    }

    @Test
    void combinedSpendingAndTaxFundingConserveRetirementPrincipal() {
        var plan = fixture(true, true, true);
        plan.getAccountPortfolio().getAccounts().stream().filter(account -> account.getType() == AccountType.CHECKING)
                .forEach(account -> account.setCurrentBalance(BigDecimal.ZERO));
        var date = java.time.LocalDate.of(2041, 1, 1);
        plan.getHousehold().addExpense(new com.daviddunn.retirementplanner.domain.financial.Expense(
                "Synthetic spending", new BigDecimal("100000"),
                com.daviddunn.retirementplanner.domain.financial.GrowthCategory.GENERAL, date, date,
                com.daviddunn.retirementplanner.domain.financial.ExpenseType.ONE_TIME));
        var year = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                new ProjectionEngine().projectCombinedSpousalFamilies(plan)).projection().getYearAt(1);
        money("45293.11", year.getRmdDistributedInProjection());
        assertTrue(year.getTaxFundingWithdrawal().signum() > 0);
        assertTrue(year.getAnnualMedicarePremium().signum() > 0);
        var discretionary = year.getIncomeSources().stream().filter(row -> row.kind()
                == com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.ORDINARY_RETIREMENT_WITHDRAWAL)
                .map(row -> row.grossAmount()).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertTrue(discretionary.signum() > 0);
        money(new BigDecimal("45293.11").add(discretionary).toPlainString(), year.getAdjustedGrossIncome());
        var ending = year.getEndingAccountSnapshots();
        money(new BigDecimal("812000").subtract(new BigDecimal("45293.11")).subtract(discretionary).toPlainString(),
                ending.getFirst().getEndingBalance().add(ending.get(1).getEndingBalance()).add(ending.getLast().getEndingBalance()));
    }

    @Test
    void postRbdSeparateEmployerPlansCannotPayEachOthersMinimum() {
        var plan = fixture(false, false, true);
        var portfolio = plan.getAccountPortfolio();
        var first = portfolio.getAccounts().getFirst();
        first.setCurrentBalance(new BigDecimal("303000"));
        first.setOpeningRmdAccountData(new OpeningRmdAccountData(2040, new BigDecimal("303000"), BigDecimal.ZERO, true));
        var second = new Traditional401K("Second plan", first.getOwnership(), new BigDecimal("101000"));
        second.setOpeningRmdAccountData(new OpeningRmdAccountData(2040, new BigDecimal("101000"), BigDecimal.ZERO, true));
        second.setRetirementParticipantFacts(first.getRetirementParticipantFacts());
        portfolio.addAccount(second);
        var projection = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                new ProjectionEngine().projectCombinedSpousalFamilies(plan)).projection();
        var year = projection.getYearAt(0);
        money("40000", year.getRequiredMinimumDistribution());
        money("288000", year.getEndingAccountSnapshots().getFirst().getEndingBalance());
        money("96000", year.getEndingAccountSnapshots().getLast().getEndingBalance());
        assertEquals(2, projection.getYearAt(1).beneficiary401kRmds().size());
    }

    @Test
    void bracketTrialIncludesJanuaryEmployerPaymentAndSurvivorMinimum() {
        var plan = fixture(true, true, false);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2041, BigDecimal.ZERO, null,
                RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET, RothConversionFrequency.ONE_TIME,
                new BigDecimal("50000"),
                new RothConversionRequest.Scheduling(1, 2041, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR),
                RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA));
        var year = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                new ProjectionEngine().projectCombinedSpousalFamilies(plan)).projection().getYearAt(1);
        money("20806.89", year.getRothConversion());
        money("66100", year.getAdjustedGrossIncome());
        money("50000", year.getFederalTaxableIncome());
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void preRbdUsesNoDeathMinimumAndKeepsEachEmployerOccurrence(boolean primaryDies, boolean owner) {
        var plan = SpousalPostRbd401kExecutionTest.fixture(primaryDies, 2033, 1965, 1967, "404000", "246000");
        var portfolio = plan.getAccountPortfolio();
        var employer = portfolio.getAccounts().getFirst();
        // Earlier than both the first distribution year and the next-year transfer boundary.
        employer.setOpeningRmdAccountData(null);
        portfolio.addAccount(new Traditional401K("Second original plan", employer.getOwnership(), new BigDecimal("50000")));
        portfolio.addAccount(new TraditionalIRA("Original IRA", employer.getOwnership(), new BigDecimal("102000")));
        portfolio.addAccount(new RolloverIRA("Original rollover", employer.getOwnership(), new BigDecimal("100000")));
        if (owner) selectOwner(plan, employer);
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                new ProjectionEngine().projectCombinedSpousalFamilies(plan)).projection();
        money("0", result.getYearAt(0).getRequiredMinimumDistribution());
        var next = result.getYearAt(1);
        money("0", next.getRequiredMinimumDistribution());
        money("0", next.getAdjustedGrossIncome());
        if (owner) {
            assertEquals(2, next.spousal401kRollovers().size());
            money("454000", next.spousal401kRollovers().stream().map(event -> event.eligibleTransferredBalance())
                    .reduce(BigDecimal.ZERO, BigDecimal::add));
        } else {
            assertTrue(next.spousal401kRollovers().isEmpty());
            assertEquals(2, next.beneficiary401kRmds().size());
            money("202000", next.beneficiaryIraRmd().priorBalance());
        }
    }

    @ParameterizedTest
    @EnumSource(RothRmdSchedulingPolicy.class)
    void combinedMinimumsControlSchedulingAndEmployerOriginRemainsIneligible(RothRmdSchedulingPolicy policy) {
        var plan = fixture(true, true, true);
        plan.setRothConversionRequest(new RothConversionRequest(true, 2041, new BigDecimal("1000000"), null,
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null,
                new RothConversionRequest.Scheduling(1, 2041, policy),
                RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA));
        var historical = LegacyDetailedStateHistoryFixture.capture(plan, java.util.UUID.randomUUID());
        var year = historical.restoreProjection().getYearAt(1);
        money("45293.11", year.getRequiredMinimumDistribution());
        // Existing portfolio order permits the now-owned rolled IRA to pay the
        // survivor's owner-IRA minimum. It still cannot fund a Roth conversion.
        money(policy == RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR ? "428000" : "0", year.getRothConversion());
        assertFalse(year.getIncomeSources().stream().anyMatch(row -> row.kind()
                == com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.ROTH_CONVERSION
                && row.account().orElseThrow().type() == AccountType.TRADITIONAL_401K));
    }

    @Test
    void combinedHistoryRestoresSwapsAndExportsWithItsOwnPolicy(
            @org.junit.jupiter.api.io.TempDir java.nio.file.Path folder) throws Exception {
        var controller = new ApplicationController();
        controller.newPlan(fixture(true, false, false));
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
        var accepted = controller.getAcceptedProjectionSnapshot();
        assertEquals(13, accepted.annual().schemaVersion());
        assertThrows(IllegalArgumentException.class, () -> new com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot(
                accepted.version(), accepted.id(), accepted.owner(), accepted.sourcePlanId(), accepted.acceptedAt(),
                accepted.inputsDocument(), accepted.inputDigest(), accepted.provenance().replace(
                        "FL-BASIC-SPOUSAL-COMBINED-IRA-401K-V1", ""), accepted.annual(), accepted.nonInvestable(),
                accepted.summary(), accepted.people()));
        var path = folder.resolve("combined.json");
        controller.saveCurrentAsBaseline("Combined baseline");
        controller.invalidateProjection();
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
        var current = controller.getAcceptedProjectionSnapshot();
        controller.saveAs(folder.resolve("first-combined.json"));
        controller.save();
        controller.saveAs(path);
        var reopened = new ApplicationController();
        reopened.open(path);
        reopened.getProjectionRestoration().toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(current.id(), reopened.getAcceptedProjectionSnapshot().id());
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                .get(15, java.util.concurrent.TimeUnit.SECONDS)));
        var frozen = reopened.getAcceptedProjectionSnapshot();
        assertEquals(accepted.id(), frozen.id());
        assertEquals(accepted.annual(), frozen.annual());
        var projection = frozen.restoreProjection();
        money("40000", projection.getYearAt(0).getAdjustedGrossIncome());
        var pdf = folder.resolve("combined.pdf");
        new com.daviddunn.retirementplanner.app.export.ProjectionPdfExporter().export(frozen.restoreExecutionPlan(),
                projection, frozen.restoreNonInvestable(),
                new com.daviddunn.retirementplanner.app.export.ProjectionPdfReport("Synthetic combined", frozen.chart(),
                        BigDecimal.ZERO, BigDecimal.ZERO, null, frozen.inheritancePlanningDisclosure()), pdf);
        try (var document = org.apache.pdfbox.Loader.loadPDF(pdf.toFile())) {
            var contents = new org.apache.pdfbox.text.PDFTextStripper().getText(document);
            assertTrue(contents.contains("Traditional 401(k) RMD"));
            assertTrue(contents.contains("Traditional IRA RMD"));
        }
        reopened.save();
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                .get(15, java.util.concurrent.TimeUnit.SECONDS)));
        assertEquals(current.id(), reopened.getAcceptedProjectionSnapshot().id());
    }

    @ParameterizedTest
    @CsvSource({"true,true,false", "false,true,true", "true,false,true", "false,false,false"})
    void deathYearMinimumsStayWithTheirOriginalGroups(boolean primaryDies, boolean owner, boolean rollover) {
        var plan = fixture(primaryDies, owner, rollover);
        var ira = plan.getAccountPortfolio().getAccounts().getLast();
        var historical = LegacyDetailedStateHistoryFixture.capture(plan, java.util.UUID.randomUUID());
        var projection = historical.restoreProjection();
        var deathYear = projection.getYearAt(0);
        money("40000", deathYear.getRequiredMinimumDistribution());
        money("40000", deathYear.getAdjustedGrossIncome());
        var inherited = deathYear.getIncomeSources().stream().filter(row -> row.successorRmd().isPresent()).toList();
        money("20000", inherited.stream().filter(row -> row.account().orElseThrow().type() == AccountType.TRADITIONAL_401K)
                .findFirst().orElseThrow().grossAmount());
        money("10000", inherited.stream().filter(row -> row.account().orElseThrow().type() == ira.getType())
                .findFirst().orElseThrow().grossAmount());
        money("384000", deathYear.getEndingAccountSnapshots().getFirst().getEndingBalance());
        money("236000", deathYear.getEndingAccountSnapshots().get(1).getEndingBalance());
        money("192000", deathYear.getEndingAccountSnapshots().getLast().getEndingBalance());
        var followingYear = projection.getYearAt(1);
        if (owner) {
            assertNull(followingYear.beneficiaryIraRmd());
            var direct = followingYear.spousal401kRollovers().getFirst();
            money("356765.96", direct.eligibleTransferredBalance());
        } else {
            money("13617.02", followingYear.beneficiaryIraRmd().requiredAmount());
            money("27234.04", followingYear.beneficiary401kRmds().getFirst().requiredAmount());
        }
        money("40000", historical.restoreProjection().getYearAt(0)
                .getRequiredMinimumDistribution());
    }

    static com.daviddunn.retirementplanner.domain.model.RetirementPlan fixture(
            boolean primaryDies, boolean owner, boolean rollover) {
        var plan = SpousalPostRbd401kExecutionTest.fixture(primaryDies, 2040, 1960, 1965, "404000", "246000");
        var employer = plan.getAccountPortfolio().getAccounts().getFirst();
        var balance = new BigDecimal("202000");
        Account ira = rollover ? new RolloverIRA("Original rollover IRA", employer.getOwnership(), balance)
                : new TraditionalIRA("Original ordinary IRA", employer.getOwnership(), balance);
        ira.setOpeningRmdAccountData(new OpeningRmdAccountData(2040, balance, BigDecimal.ZERO, true));
        plan.getAccountPortfolio().addAccount(ira);
        if (owner) selectOwner(plan, employer);
        return plan;
    }

    private static void selectOwner(com.daviddunn.retirementplanner.domain.model.RetirementPlan plan, Account employer) {
        var assumptions = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(assumptions.getEconomicAssumptions()
                .withSpousalInheritance(new SpousalInheritanceAssumption(SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER))));
        var facts = employer.getRetirementParticipantFacts();
        employer.setRetirementParticipantFacts(new RetirementParticipantFacts(facts.separationStatus(),
                facts.separationDate(), facts.retirementConditionsStatus(), facts.retirementConditionsMetDate(),
                facts.confirmedPostRbdBeneficiaryRequiredBeginningDate(), true));
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> "Expected " + expected + ", got " + actual);
    }
}
