package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.SpousalInheritancePlanningEvidence;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.RolloverIRA;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.DeathScenario;
import com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency;
import com.daviddunn.retirementplanner.domain.roth.RothConversionRequest;
import com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy;
import com.daviddunn.retirementplanner.domain.roth.RothRmdSchedulingPolicy;
import com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData;
import com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.EnumSource;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class RolloverIraSpousalExecutionTest {
    @Test
    void successorRolloverFundsMedicareAndFederalTaxWithoutDuplicateIncome() {
        var plan = SpousalIraRmdExecutionTest.fixture(DeathScenario.PRIMARY_DIES, 2033,
                "500000", "0", false);
        var portfolio = plan.getAccountPortfolio();
        portfolio.removeAccount(portfolio.getAccounts().getFirst());
        portfolio.getAccounts().getLast().setCurrentBalance(new BigDecimal("5000"));
        portfolio.addAccount(new RolloverIRA("Funding rollover", AccountOwnership.PRIMARY, new BigDecimal("500000")));
        plan.setRothConversionRequest(new RothConversionRequest(true, 2034, new BigDecimal("150000"), null,
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null,
                new RothConversionRequest.Scheduling(1, 2034, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR),
                RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA));
        var projection = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                new ProjectionEngine().projectOriginalRolloverIraFamily(plan)).projection();
        var year = projection.getYearAt(1);
        money("150000", year.getRothConversion());
        assertTrue(year.getAnnualMedicarePremium().signum() > 0);
        assertTrue(year.getTaxFundingWithdrawal().signum() > 0);
        var successorCash = year.getIncomeSources().stream().filter(row -> row.successorOrdinary().isPresent())
                .map(row -> row.grossAmount()).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertTrue(successorCash.signum() > 0);
        money(new BigDecimal("350000").subtract(successorCash).toPlainString(),
                year.getEndingAccountSnapshots().getLast().getEndingBalance());
        money(new BigDecimal("150000").add(successorCash).toPlainString(), year.getAdjustedGrossIncome());
    }

    @ParameterizedTest
    @EnumSource(RothRmdSchedulingPolicy.class)
    void mixedIraGroupGeneratesARealRmdEvent(RothRmdSchedulingPolicy policy) {
        var plan = SpousalIraRmdExecutionTest.fixture(DeathScenario.PRIMARY_DIES, 2034,
                "100000", "15000", false);
        plan.getAccountPortfolio().addAccount(new RolloverIRA("Additional original rollover",
                AccountOwnership.PRIMARY, new BigDecimal("50000")));
        plan.setRothConversionRequest(new RothConversionRequest(true, 2037, new BigDecimal("20000"), null,
                RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null,
                new RothConversionRequest.Scheduling(1, 2037, policy),
                RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA));
        var result = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                new ProjectionEngine().projectOriginalRolloverIraFamily(plan)).projection();
        var year = result.getYearAt(4);
        money("6707.32", year.getRequiredMinimumDistribution());
        money(policy == RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR ? "20000" : "0", year.getRothConversion());
    }

    @Test
    void paidOpeningRefusesAndRetainedRevisionSurvivesSaveSwapAndPdf(
            @org.junit.jupiter.api.io.TempDir java.nio.file.Path folder) throws Exception {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, false, 2040,
                "202000", "246000", 1960, 1965);
        var portfolio = plan.getAccountPortfolio();
        var original = portfolio.getAccounts().getFirst();
        portfolio.removeAccount(original);
        var rollover = new RolloverIRA("Decedent rollover", AccountOwnership.PRIMARY, new BigDecimal("202000"));
        portfolio.addAccount(rollover);
        rollover.setOpeningRmdAccountData(new OpeningRmdAccountData(2040, new BigDecimal("202000"),
                new BigDecimal("4000"), true));
        var failure = assertThrows(SpousalIraRmdUnavailable.class,
                () -> new ProjectionEngine().projectOriginalRolloverIraFamily(plan));
        assertTrue(failure.getMessage().contains("unpaid opening-at-death"));
        rollover.setOpeningRmdAccountData(original.getOpeningRmdAccountData());
        var controller = new ApplicationController();
        controller.newPlan(plan);
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
        var accepted = controller.getAcceptedProjectionSnapshot();
        assertEquals(RetainedProjectionSnapshot.SPOUSAL_ORIGINAL_ROLLOVER_IRA_SCHEMA, accepted.annual().schemaVersion());
        assertTrue(accepted.inheritancePlanningDisclosure().contains("rollover IRAs"));
        for (String marker : new String[]{"", "FORGED-IRA-V1"}) {
            assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot(accepted.version(),
                    accepted.id(), accepted.owner(), accepted.sourcePlanId(), accepted.acceptedAt(),
                    accepted.inputsDocument(), accepted.inputDigest(), accepted.provenance().replace(
                            SpousalInheritancePlanningEvidence.ORIGINAL_ROLLOVER_IRA_POLICY, marker),
                    accepted.annual(), accepted.nonInvestable(), accepted.summary(), accepted.people()));
        }
        controller.saveCurrentAsBaseline("First rollover execution");
        controller.invalidateProjection();
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
        var currentId = controller.getAcceptedProjectionSnapshot().id();
        var file = folder.resolve("synthetic-rollover.json");
        controller.saveAs(file);
        controller.save();
        var reopened = new ApplicationController();
        reopened.open(file);
        reopened.getProjectionRestoration().toCompletableFuture().get(15, java.util.concurrent.TimeUnit.SECONDS);
        assertEquals(currentId, reopened.getAcceptedProjectionSnapshot().id());
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                .get(15, java.util.concurrent.TimeUnit.SECONDS)));
        var frozen = reopened.getAcceptedProjectionSnapshot();
        assertEquals(accepted.id(), frozen.id());
        assertEquals(accepted.annual(), frozen.annual());
        var pdf = folder.resolve("synthetic-rollover.pdf");
        new com.daviddunn.retirementplanner.app.export.ProjectionPdfExporter().export(frozen.restoreExecutionPlan(),
                frozen.restoreProjection(), frozen.restoreNonInvestable(),
                new com.daviddunn.retirementplanner.app.export.ProjectionPdfReport("Synthetic rollover", frozen.chart(),
                        BigDecimal.ZERO, BigDecimal.ZERO, null, frozen.inheritancePlanningDisclosure()), pdf);
        try (var document = org.apache.pdfbox.Loader.loadPDF(pdf.toFile())) {
            var contents = new org.apache.pdfbox.text.PDFTextStripper().getText(document);
            assertTrue(contents.contains("Rollover IRA RMD"));
            assertTrue(contents.contains("Decedent rollover"));
        }
        reopened.save();
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture()
                .get(15, java.util.concurrent.TimeUnit.SECONDS)));
        assertEquals(currentId, reopened.getAcceptedProjectionSnapshot().id());
    }

    @ParameterizedTest
    @CsvSource({"true,true,false", "false,true,false", "true,false,false", "false,false,false", "true,true,true", "false,true,true"})
    void preRbdOwnerConversionHonorsOriginalPriorityAndBeneficiaryStaysExcluded(
            boolean primaryDies, boolean ownerElection, boolean bracketTarget) {
        var plan = SpousalIraRmdExecutionTest.fixture(primaryDies ? DeathScenario.PRIMARY_DIES : DeathScenario.SPOUSE_DIES,
                2033, primaryDies ? "100000" : "15000", primaryDies ? "15000" : "100000", !primaryDies);
        if (!ownerElection) SpousalBeneficiaryIraRmdExecutionTest.select(plan);
        var portfolio = plan.getAccountPortfolio();
        var original = portfolio.getAccounts().getFirst();
        portfolio.removeAccount(original);
        portfolio.addAccount(new RolloverIRA("Inherited source lineage", original.getOwnership(), original.getCurrentBalance()));
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        if (!primaryDies) portfolio.addAccount(new RothIRA("Survivor destination", survivor, BigDecimal.ZERO));
        plan.setRothConversionRequest(new RothConversionRequest(true, 2034,
                bracketTarget ? BigDecimal.ZERO : new BigDecimal("40000"), null,
                bracketTarget ? RothConversionStrategy.CUSTOM_TAXABLE_INCOME_TARGET : RothConversionStrategy.FIXED_AMOUNT,
                RothConversionFrequency.ONE_TIME, bracketTarget ? new BigDecimal("23900") : null,
                new RothConversionRequest.Scheduling(1, 2034, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR),
                ownerElection ? RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA : null));
        var historical = LegacyDetailedStateHistoryFixture.capture(plan, java.util.UUID.randomUUID());
        var projection = historical.restoreProjection();
        money("0", projection.getYearAt(0).getRothConversion());
        var year = projection.getYearAt(1);
        money("0", year.getRequiredMinimumDistribution());
        money(ownerElection ? "40000" : "15000", year.getRothConversion());
        money(ownerElection ? "40000" : "15000", year.getAdjustedGrossIncome());
        var successor = year.getIncomeSources().stream().filter(row -> row.successorConversion().isPresent()).toList();
        assertEquals(ownerElection ? 1 : 0, successor.size());
        if (ownerElection) {
            var receipt = successor.getFirst();
            money("25000", receipt.grossAmount());
            assertEquals(original.getOwnership(), receipt.account().orElseThrow().owner());
            assertEquals(AccountType.ROLLOVER_IRA, receipt.account().orElseThrow().type());
            assertEquals(survivor, receipt.owner().orElseThrow());
            assertEquals(survivor, receipt.destination().orElseThrow().owner());
        }
        money(ownerElection ? "40000" : "15000", historical
                .restoreProjection().getYearAt(1).getRothConversion());
    }

    @ParameterizedTest
    @CsvSource({"true,true", "true,false", "false,true", "false,false"})
    void separateDeathYearMinimumsAndRolloverLineage(boolean primaryDies, boolean beneficiary) {
        var plan = SpousalIraDeathYearExecutionTest.opening(primaryDies, beneficiary, 2040,
                "202000", "246000", 1960, 1965);
        var portfolio = plan.getAccountPortfolio();
        var original = portfolio.getAccounts().getFirst();
        portfolio.removeAccount(original);
        var rollover = new RolloverIRA("Synthetic rollover", original.getOwnership(), original.getCurrentBalance());
        rollover.setOpeningRmdAccountData(original.getOpeningRmdAccountData());
        portfolio.addAccount(rollover);
        var historical = LegacyDetailedStateHistoryFixture.capture(plan, java.util.UUID.randomUUID());
        var year = historical.restoreProjection().getYearAt(0);
        money("20000", year.getRequiredMinimumDistribution());
        money("20000", year.getAdjustedGrossIncome());
        var decedentDebit = year.getIncomeSources().stream().filter(row -> row.successorRmd().isPresent())
                .findFirst().orElseThrow();
        money("10000", decedentDebit.grossAmount());
        assertEquals(original.getOwnership(), decedentDebit.account().orElseThrow().owner());
        assertEquals(AccountType.ROLLOVER_IRA, decedentDebit.account().orElseThrow().type());
        assertEquals(primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY, decedentDebit.owner().orElseThrow());
        money("236000", year.getEndingAccountSnapshots().getFirst().getEndingBalance());
        money("192000", year.getEndingAccountSnapshots().getLast().getEndingBalance());
        money("20000", historical.restoreProjection().getYearAt(0)
                .getRequiredMinimumDistribution());
    }

    private static void money(String expected, BigDecimal actual) {
        assertEquals(0, new BigDecimal(expected).compareTo(actual), () -> "Expected " + expected + ", got " + actual);
    }
}
