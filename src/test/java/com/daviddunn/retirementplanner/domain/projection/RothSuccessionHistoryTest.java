package com.daviddunn.retirementplanner.domain.projection;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.SpousalInheritancePlanningEvidence;
import com.daviddunn.retirementplanner.app.projection.ConditionalBenefitExecutionSemantics;
import com.daviddunn.retirementplanner.app.projection.PensionSelectionSemantics;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.financial.Roth401K;
import com.daviddunn.retirementplanner.domain.financial.RothIRA;
import com.daviddunn.retirementplanner.domain.financial.SpousalRothRolloverLinkage;
import com.daviddunn.retirementplanner.domain.model.AccountOwnership;
import com.daviddunn.retirementplanner.domain.roth.RothConversionRequest;
import com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy;
import com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency;
import com.daviddunn.retirementplanner.domain.roth.RothRmdSchedulingPolicy;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.*;

class RothSuccessionHistoryTest {
    @ParameterizedTest
    @CsvSource({"true,true", "false,false"})
    void mixedDesktopResultsReopenWithTheActualRothEventsAndTraditionalMinimums(
            boolean primaryDies, boolean owner, @TempDir Path folder) throws Exception {
        var plan = CombinedSpousalExecutionTest.fixture(primaryDies, owner, true);
        var deceased = primaryDies ? AccountOwnership.PRIMARY : AccountOwnership.SPOUSE;
        var survivor = primaryDies ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        var source = new Roth401K("Original Roth employer", deceased, new BigDecimal("50000"));
        var accounts = plan.getAccountPortfolio();
        accounts.addAccount(source);
        accounts.addAccount(new RothIRA("Original deceased Roth IRA", deceased, new BigDecimal("100000")));
        accounts.addAccount(new RothIRA("Survivor Roth IRA", survivor, new BigDecimal("40000")));
        SpousalRothRolloverLinkage.confirm(accounts, source, LocalDate.of(2040, 1, 1), survivor,
                SpousalRothRolloverLinkage.firstDestination(accounts, survivor));

        if (owner) {
            plan.setRothConversionRequest(new RothConversionRequest(true, 2041, new BigDecimal("20000"), null,
                    RothConversionStrategy.FIXED_AMOUNT, RothConversionFrequency.ONE_TIME, null,
                    new RothConversionRequest.Scheduling(1, 2041, RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR),
                    RothConversionRequest.SourcePolicy.VERSION_1_SURVIVOR_OWNED_IRA));
        }
        var controller = new ApplicationController();
        controller.newPlan(plan);
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
        var accepted = controller.getAcceptedProjectionSnapshot();
        assertEquals(14, accepted.annual().schemaVersion());
        assertTrue(accepted.calculationSemanticsCurrent());
        var event = accepted.annual().rothSuccession().transfers().getFirst();
        assertEquals(0, new BigDecimal("50000").compareTo(event.amount()));
        assertEquals(LocalDate.of(2041, 1, 1), event.effectiveDate());
        assertEquals(survivor, accepted.annual().rothSuccession().ownAccounts().getFirst().survivor());
        assertEquals(0, new BigDecimal("40000").compareTo(
                accepted.restoreProjection().getYearAt(0).getRequiredMinimumDistribution()));
        assertTrue(accepted.inheritancePlanningDisclosure().contains("Tax-free Roth rollover"));
        if (owner) assertEquals(0, new BigDecimal("20000").compareTo(accepted.restoreProjection().getYearAt(1).getRothConversion()));
        var originalResult = assertInstanceOf(ProjectionExecutionResult.Completed.class,
                new ProjectionEngine().projectSpousalRothEmployerSuccession(plan));
        var originalAnnual = RetainedProjectionSnapshot.captureRothSuccession(originalResult);
        var originalProvenance = SpousalInheritancePlanningEvidence.completed(
                plan.getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance(), accepted.inputsDocument(),
                originalAnnual, accepted.provenance().split("; ", 3)[2]
                        .replace(CompleteProjectionSnapshot.authorizedSurvivorFundingStamp(originalAnnual), ""));
        var originalSnapshot = new CompleteProjectionSnapshot(accepted.version(), accepted.id(), accepted.owner(),
                accepted.sourcePlanId(), accepted.acceptedAt(), accepted.inputsDocument(), accepted.inputDigest(),
                originalProvenance, originalAnnual, accepted.nonInvestable(), accepted.summary(), accepted.people());
        assertTrue(originalSnapshot.survivorFundingPolicy().isEmpty());
        assertEquals(accepted.annual(), originalAnnual);
        assertEquals(0, new BigDecimal("40000").compareTo(
                originalSnapshot.restoreProjection().getYearAt(0).getRequiredMinimumDistribution()));
        assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot(accepted.version(),
                accepted.id(), accepted.owner(), accepted.sourcePlanId(), accepted.acceptedAt(),
                accepted.inputsDocument(), accepted.inputDigest(),
                accepted.provenance().replace(RothSuccessionExecutionEvidence.POLICY, "UNSUPPORTED"),
                accepted.annual(), accepted.nonInvestable(), accepted.summary(), accepted.people()));

        var annual = accepted.annual();
        var evidence = annual.rothSuccession();
        var altered = new RetainedProjectionSnapshot.RothTransfer(event.source(),
                primaryDies ? event.destination() : event.source(),
                primaryDies ? event.effectiveDate() : event.effectiveDate().plusYears(1),
                primaryDies ? event.amount().add(BigDecimal.ONE) : event.amount(), event.sourceOpeningPrincipal(),
                event.sourceClosingPrincipal(), event.destinationOpeningPrincipal(),
                event.destinationAfterCredit(), event.authorization());
        var forged = new RetainedProjectionSnapshot(14, annual.accounts(), annual.years(), annual.metrics(),
                annual.strategy(), annual.advancedSocialSecurityPathUsed(), annual.warnings(), annual.arkansas(),
                annual.spousal401kRollovers(), annual.beneficiaryIraObligations(), annual.beneficiary401kObligations(),
                new RetainedProjectionSnapshot.RothSuccession(evidence.policy(), evidence.traditionalPolicy(),
                        evidence.ownAccounts(), java.util.List.of(altered)));
        var frozenPlan = accepted.restoreExecutionPlan();
        var provenance = SpousalInheritancePlanningEvidence.completed(
                frozenPlan.getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance(),
                accepted.inputsDocument(), forged, ConditionalBenefitExecutionSemantics.completed(
                        frozenPlan, accepted.inputsDocument(), forged, PensionSelectionSemantics.PROVENANCE
                                + CompleteProjectionSnapshot.rothSchedulingStamp(
                                        frozenPlan.getRothConversionRequest(), accepted.inputsDocument(), forged)
                                + CompleteProjectionSnapshot.rothSuccessionStamp(forged)
                                + CompleteProjectionSnapshot.authorizedSurvivorFundingStamp(forged)));
        var failure = assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot(
                accepted.version(), accepted.id(), accepted.owner(), accepted.sourcePlanId(), accepted.acceptedAt(),
                accepted.inputsDocument(), accepted.inputDigest(), provenance, forged, accepted.nonInvestable(),
                accepted.summary(), accepted.people()));
        assertTrue(failure.getMessage().contains("independent replay"), failure::getMessage);

        var path = folder.resolve("roth-copy.json");
        controller.saveCurrentAsBaseline("Frozen Roth baseline");
        controller.invalidateProjection();
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
        var current = controller.getAcceptedProjectionSnapshot();
        controller.saveAs(folder.resolve("roth-original.json"));
        controller.saveAs(path);
        var reopened = new ApplicationController();
        reopened.open(path);
        reopened.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertEquals(current.id(), reopened.getAcceptedProjectionSnapshot().id());
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        var swapped = reopened.getAcceptedProjectionSnapshot();
        assertEquals(accepted.id(), swapped.id());
        assertEquals(accepted.annual(), swapped.annual());
        var pdf = folder.resolve("roth-frozen.pdf");
        new com.daviddunn.retirementplanner.app.export.ProjectionPdfExporter().export(swapped.restoreExecutionPlan(),
                swapped.restoreProjection(), swapped.restoreNonInvestable(),
                new com.daviddunn.retirementplanner.app.export.ProjectionPdfReport("Synthetic Roth", swapped.chart(),
                        BigDecimal.ZERO, BigDecimal.ZERO, null, swapped.inheritancePlanningDisclosure()), pdf);
        try (var document = org.apache.pdfbox.Loader.loadPDF(pdf.toFile())) {
            var contents = new org.apache.pdfbox.text.PDFTextStripper().getText(document).replaceAll("\\s+", " ");
            assertTrue(contents.contains("Tax-free Roth rollover"));
            assertTrue(contents.contains("Original Roth employer"));
            assertTrue(contents.contains("2041-01-01"));
        }
        reopened.save();
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(current.id(), reopened.getAcceptedProjectionSnapshot().id());
    }

    @Test
    void staleAuthorizationPreservesPreviouslyAcceptedResult(@org.junit.jupiter.api.io.TempDir java.nio.file.Path folder) {
        var plan = SpousalIraDeathYearExecutionTest.opening(true, true, 2040, "0", "0", 1980, 1981);
        var accounts = plan.getAccountPortfolio();
        accounts.getAccounts().forEach(accounts::removeAccount);
        var source = new Roth401K("Original Roth employer", AccountOwnership.PRIMARY, new BigDecimal("50000"));
        var destination = new RothIRA("Receiving Roth IRA", AccountOwnership.SPOUSE, BigDecimal.ZERO);
        accounts.addAccount(source);
        accounts.addAccount(destination);
        SpousalRothRolloverLinkage.confirm(accounts, source, LocalDate.of(2040, 1, 1),
                AccountOwnership.SPOUSE, destination);
        var controller = new ApplicationController();
        controller.newPlan(plan);
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, folder);
        var accepted = controller.getAcceptedProjectionSnapshot();
        var restoredAccounts = controller.getCurrentPlan().getAccountPortfolio();
        restoredAccounts.removeAccount(restoredAccounts.getAccounts().stream()
                .filter(account -> account.getName().equals(destination.getName())).findFirst().orElseThrow());
        restoredAccounts.addAccount(new RothIRA("Receiving Roth IRA", AccountOwnership.SPOUSE, BigDecimal.ZERO));
        controller.invalidateProjection();
        assertThrows(IllegalArgumentException.class, () ->
                LegacyDetailedStateHistoryFixture.capture(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
        assertEquals(accepted.id(), controller.getAcceptedProjectionSnapshot().id());
    }
}
