package com.daviddunn.retirementplanner.persistence;

import com.daviddunn.retirementplanner.app.baseline.*;
import com.daviddunn.retirementplanner.app.projection.*;
import com.daviddunn.retirementplanner.app.socialsecurity.results.*;
import com.daviddunn.retirementplanner.domain.baseline.*;
import com.daviddunn.retirementplanner.domain.income.Pension;
import com.daviddunn.retirementplanner.domain.income.RetirementIncomeSourceOrigin;
import com.daviddunn.retirementplanner.domain.model.*;
import com.daviddunn.retirementplanner.domain.noninvestable.NonInvestableAsset;
import com.daviddunn.retirementplanner.domain.projection.LegacyDetailedStateHistoryFixture;
import com.daviddunn.retirementplanner.domain.projection.*;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import com.fasterxml.jackson.databind.ObjectMapper;
import javafx.application.Platform;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import org.junit.jupiter.api.*;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.math.BigDecimal;
import java.nio.file.*;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;
import static com.daviddunn.retirementplanner.app.baseline.BaselineDetailsTest.set;

class ProjectionSnapshotPersistenceTest {
    @ParameterizedTest
    @ValueSource(strings = {"I01null-MI-couplePrimaryDiesYoung",
            "I01adv-MI-successSpouseDiesRmdPostReserveBen-SEP_IRA-SPOUSE",
            "I01adv-MI-reportedBen",
            "I01null-MI-successPrimaryDiesRmdPostReserveOwner-ROLLOVER_IRA-PRIMARY",
            "I01adv-MI-successPrimaryDiesRmdLateReserveComboOwner-TRADITIONAL_401K-PRIMARY",
            "I01-MI-successPrimaryDiesRmdLateReserveComboBen-TRADITIONAL_403B-PRIMARY",
            "I01null-MI-successPrimaryDiesRmdLateReserveComboOwner-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY",
            "I01adv-MI-successPrimaryDiesRmdLateReserveComboBen-TRADITIONAL_GOVERNMENTAL_457B-PRIMARY",
            "I01adv-FL-cutoff", "I01-MI-scheduledBen", "I01null-MI-coupleSpouseDiesRmdConvertSched",
            "I01adv-MI-successPrimaryDiesYoungReserveOwner-ROTH_IRA-PRIMARY",
            "I01null-MI-successPrimaryDiesRmdLateReserveComboBen-ROTH_IRA-PRIMARY",
            "I01adv-FL-all18Owner", "I01-FL-all18SpouseDiesBen"})
    void ordinaryIndependentSuccessionRejectsFalseEvidence(String id, @TempDir Path scratch) throws Exception {
        var plan = com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures.planForResults(scratch, id);
        var frozen = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(CompleteProjectionSnapshot.freeze(plan),
                com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules.captureBundled(), null);
        var run = assertInstanceOf(ProjectionExecutionResult.Completed.class, frozen.execute());
        var snapshot = CompleteProjectionSnapshot.captureIndependentTaxPolicy(UUID.randomUUID(),
                frozen, run, java.time.Instant.now());
        var codec = new AnalysisSnapshotCodec();
        var bytes = codec.encodeProjectionDocument(snapshot).bytes();
        assertEquals(4, snapshot.version());
        assertEquals(snapshot, codec.decodeDocument(bytes, CompleteProjectionSnapshot.class));
        String text;
        try (var gzip = new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(bytes))) {
            text = new String(gzip.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
        var changes = new ArrayList<String>();
        var document = frozen.planDocument();
        boolean young = id.contains("Young");
        var account = snapshot.annual().accounts().getFirst();
        var other = account.owner() == AccountOwnership.PRIMARY ? AccountOwnership.SPOUSE : AccountOwnership.PRIMARY;
        int death = plan.getPlanningAssumptions().getDeathScenarioAssumptions().getDeathYear();
        boolean owner = document.contains("SPOUSE_AS_OWNER");
        var mapper = new ObjectMapper();
        var alterations = new ArrayList<>(List.of(
                document.replace("\"ownership\":\"" + account.owner() + "\"", "\"ownership\":\"" + other + "\""),
                document.replace("\"deathYear\":" + death, "\"deathYear\":" + (young ? death + 1 : death - 1))));
        if (account.type() == AccountType.ROTH_IRA) {
            // Either Traditional election permits the same Roth event. Omit the required election entirely.
            alterations.add(document.replaceFirst(",\"spousalInheritance\":\\{[^}]+}", ""));
        } else {
            alterations.add(document.replace(owner ? "SPOUSE_AS_OWNER" : "SPOUSE_AS_BENEFICIARY",
                    owner ? "SPOUSE_AS_BENEFICIARY" : "SPOUSE_AS_OWNER"));
        }
        if (snapshot.provenance().contains("SURVIVOR-CONVERSION")) {
            alterations.add(id.contains("cutoff")
                    ? document.replace("PERMANENTLY_STOP_AT_FIRST_RMD", "CONTINUE_THROUGH_END_YEAR")
                    : document.replace("\"conversionEndYear\":" + plan.getRothConversionRequest().getScheduling().conversionEndYear(),
                            "\"conversionEndYear\":" + death));
        }
        for (var altered : alterations) {
            assertNotEquals(document, altered);
            var forged = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(
                    altered, frozen.governmentRules(), null).document();
            var changed = text.replace(mapper.writeValueAsString(frozen.document()), mapper.writeValueAsString(forged));
            assertNotEquals(text, changed);
            changes.add(changed.replace(snapshot.inputDigest(), CompleteProjectionSnapshot.digest(forged)));
        }
        if (account.type() == AccountType.ROTH_IRA) {
            changes.add(text.replace("\"source\":{\"account\":0", "\"source\":{\"account\":1"));
            changes.add(text.replace("\"survivor\":\"SPOUSE\"", "\"survivor\":\"PRIMARY\""));
            changes.add(text.replace("\"originalOwner\":\"PRIMARY\"", "\"originalOwner\":\"SPOUSE\""));
            changes.add(text.replace("\"effectiveDate\":\"" + (death + 1), "\"effectiveDate\":\"" + death));
            changes.add(text.replace("\"openingPrincipal\":500000", "\"openingPrincipal\":500001"));
        } else if (snapshot.provenance().contains("SURVIVOR-CONVERSION")) {
            if (id.contains("ConvertSched")) {
                changes.add(text.replace("\"taxFunding\":2877.47", "\"taxFunding\":2878.47"));
                changes.add(text.replace("\"agi\":60312", "\"agi\":60313"));
                changes.add(text.replace("\"taxable\":25000", "\"taxable\":25001"));
                changes.add(text.replace("\"destination\":{\"account\":2", "\"destination\":{\"account\":3"));
            } else {
                changes.add(text.replace("MODELED_SPOUSAL_DEATH_YEAR_IRA_V1", "MODELED_SPOUSE_AS_OWNER_NEXT_YEAR_V1"));
                changes.add(text.replace("\"requestedRoth\":" + (id.contains("cutoff") ? "0" : "20000"),
                        "\"requestedRoth\":10000"));
                if (id.contains("scheduledBen")) {
                    changes.add(text.replace("\"destination\":{\"account\":3", "\"destination\":{\"account\":2"));
                    changes.add(text.replace("\"account\":{\"account\":1", "\"account\":{\"account\":0"));
                    changes.add(text.replace("\"requiredAmount\":42666.67", "\"requiredAmount\":42666.68"));
                }
            }
        } else if (id.contains("all18")) {
            assertEquals(20, snapshot.annual().schemaVersion());
            changes.add(text.replace("\"alreadyDistributed\":0", "\"alreadyDistributed\":1"));
            changes.add(text.replace("\"priorBalance\":192000", "\"priorBalance\":192001"));
            changes.add(text.replace("\"divisor\":14.8", "\"divisor\":14.9"));
            changes.add(text.replace("MODELED_SPOUSAL_DEATH_YEAR_457B_V1", "MODELED_SPOUSAL_DEATH_YEAR_403B_V1"));
            changes.add(text.replace("\"type\":\"ROTH_403B\"", "\"type\":\"ROTH_401K\""));
            changes.add(text.replace("\"destination\":{\"account\":6", "\"destination\":{\"account\":5"));
            changes.add(text.replace("\"destinationAfterCredit\":575000", "\"destinationAfterCredit\":575001"));
            changes.add(text.replace("\"source\":{\"account\":12", "\"source\":{\"account\":11"));
            changes.add(text.replace("\"directRolloverPermitted\":false", "\"directRolloverPermitted\":true"));
            for (var event : snapshot.annual().rothSuccession().transfers()) {
                var authority = event.authorization();
                changes.add(text.replace("\"sourceId\":\"" + authority.sourceId(), "\"sourceId\":\"" + authority.destinationId()));
                changes.add(text.replace("\"destinationId\":\"" + authority.destinationId(), "\"destinationId\":\"" + authority.sourceId()));
                changes.add(text.replace("\"amount\":" + event.amount(), "\"amount\":" + event.amount().add(BigDecimal.ONE)));
            }
            if (owner) changes.add(text.replace("\"eligibleTransferredBalance\":179027.03", "\"eligibleTransferredBalance\":179028.03"));
            else changes.add(text.replace("\"requiredAmount\":28540.53", "\"requiredAmount\":28541.53"));
        } else if (account.type().isPretaxEmployerPlan()) {
            changes.add(text.replace("\"priorBalance\":439372.68", "\"priorBalance\":439373.68"));
            changes.add(text.replace("\"divisor\":12.6", "\"divisor\":12.7"));
            var product = switch (account.type()) {
                case TRADITIONAL_401K -> "401K";
                case TRADITIONAL_403B -> "403B";
                case TRADITIONAL_GOVERNMENTAL_457B -> "457B";
                default -> throw new AssertionError(account.type());
            };
            changes.add(text.replace("MODELED_SPOUSAL_DEATH_YEAR_" + product + "_V1",
                    "MODELED_SPOUSAL_DEATH_YEAR_IRA_V1"));
            if (owner) {
                changes.add(text.replace("\"eligibleTransferredBalance\":404501.83", "\"eligibleTransferredBalance\":404502.83"));
            }
        } else if (account.type() == AccountType.ROLLOVER_IRA) {
            changes.add(text.replace("\"type\":\"ROLLOVER_IRA\"", "\"type\":\"TRADITIONAL_IRA\""));
            changes.add(text.replace("MODELED_SPOUSE_AS_OWNER_NEXT_YEAR_V1", "MODELED_SPOUSAL_BENEFICIARY_IRA_SINGLE_LIFE_V1"));
        } else if (id.contains("reportedBen")) {
            changes.add(text.replace("\"type\":\"ROTH_IRA\"", "\"type\":\"TRADITIONAL_IRA\""));
            changes.add(text.replace("\"firstDistributionYear\":2037", "\"firstDistributionYear\":2036"));
        } else if (young) {
            changes.add(text.replace("MODELED_SPOUSE_AS_OWNER_NEXT_YEAR_V1", "MODELED_SPOUSAL_BENEFICIARY_IRA_SINGLE_LIFE_V1"));
            changes.add(text.replace(snapshot.provenance(), snapshot.provenance() + CompleteProjectionSnapshot.OWNER_ACCESSIBLE_SUCCESSOR_STAMP));
        } else {
            changes.add(text.replace("\"priorBalance\":479674.8", "\"priorBalance\":479675.8"));
            changes.add(text.replace("\"divisor\":13.3", "\"divisor\":13.4"));
            var rules = frozen.governmentRules().sha256();
            var forged = frozen.document().replace(rules, "0".repeat(64));
            changes.add(text.replace(rules, "0".repeat(64))
                    .replace(snapshot.inputDigest(), CompleteProjectionSnapshot.digest(forged)));
        }
        rejectChangedDocuments(codec, text, changes);
    }

    @ParameterizedTest
    @ValueSource(strings = {"I02-MI-couplePrimaryDiesYoung", "I02-FL-all18SpouseDiesBen"})
    void forwardIndependentAuthorityRejectsMismatchedEvidence(String id, @TempDir Path scratch) throws Exception {
        var plan = com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures.planForResults(scratch, id);
        var frozen = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(CompleteProjectionSnapshot.freeze(plan),
                com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules.captureBundled(),
                com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules.captureBundled());
        var run = assertInstanceOf(ProjectionExecutionResult.Completed.class, frozen.execute());
        var snapshot = CompleteProjectionSnapshot.captureIndependentTaxPolicy(UUID.randomUUID(),
                frozen, run, java.time.Instant.now());
        var codec = new AnalysisSnapshotCodec();
        var bytes = codec.encodeProjectionDocument(snapshot).bytes();
        assertEquals(snapshot, codec.decodeDocument(bytes, CompleteProjectionSnapshot.class));
        String text;
        try (var gzip = new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(bytes))) {
            text = new String(gzip.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8);
        }
        // Preserve exact decimals. Recompute the outer digest to reach the embedded rule validator.
        var table = frozen.beneficiaryRules().sha256();
        var corrupt = frozen.document().replace(table, "0".repeat(64));
        var changes = new ArrayList<String>();
        changes.add(text.replace(table, "0".repeat(64))
                .replace(snapshot.inputDigest(), CompleteProjectionSnapshot.digest(corrupt)));
        changes.add(text.replace("INDEPENDENT_STATE_OFF_NIIT_ON_V2", "INDEPENDENT_STATE_OFF_NIIT_ON_V1"));
        if (snapshot.hasOwnerAccessibleSuccessors()) {
            changes.add(text.replace(CompleteProjectionSnapshot.OWNER_ACCESSIBLE_SUCCESSOR_STAMP, ""));
        } else {
            changes.add(text.replace("\"brokerage\":true", "\"brokerage\":false"));
            changes.add(text.replace("\"boundedExclusions\"", "\"invalidScope\""));
        }
        rejectChangedDocuments(codec, text, changes);
    }

    private static void rejectChangedDocuments(AnalysisSnapshotCodec codec, String text, List<String> changes)
            throws java.io.IOException {
        for (var altered : changes) {
            assertNotEquals(text, altered);
            var output = new java.io.ByteArrayOutputStream();
            try (var gzip = new java.util.zip.GZIPOutputStream(output)) {
                gzip.write(altered.getBytes(java.nio.charset.StandardCharsets.UTF_8));
            }
            assertThrows(java.io.IOException.class,
                    () -> codec.decodeDocument(output.toByteArray(), CompleteProjectionSnapshot.class));
        }
    }

    @ParameterizedTest
    @ValueSource(strings = {"ordinary", "older", "six-family"})
    void federalRothEmployerRolloverSurvivesSaveOpenAndBothSwaps(String profile) throws Exception {
        boolean sixFamily = profile.equals("six-family");
        boolean olderOwner = profile.equals("older");
        var plan = sixFamily ? FederalOnlyExecutionTest.sixFamilyPostRbdPlan(true, false)
                : SpousalIraDeathYearExecutionTest.opening(true, false, 2040, "0", "0", olderOwner ? 1960 : 1980, olderOwner ? 1971 : 1981);
        var portfolio = plan.getAccountPortfolio();
        if (!sixFamily) {
            portfolio.getAccounts().forEach(portfolio::removeAccount);
            portfolio.addAccount(new com.daviddunn.retirementplanner.domain.financial.Roth401K(
                    "Synthetic Roth employer", AccountOwnership.PRIMARY, new BigDecimal("350000")));
            if (olderOwner) {
                portfolio.addAccount(new com.daviddunn.retirementplanner.domain.financial.CheckingAccount(
                        "Synthetic Medicare reserve", AccountOwnership.JOINT, new BigDecimal("30000")));
            }
        }
        var setup = new com.daviddunn.retirementplanner.domain.roth.RothConversionDestinationService();
        assertEquals(!sixFamily, setup.applyRolloverDestinations(plan));
        plan.setRothConversionRequest(new com.daviddunn.retirementplanner.domain.roth.RothConversionRequest(
                false, 2041, new BigDecimal("5000"), com.daviddunn.retirementplanner.domain.roth.RothConversionStopRule.NEVER,
                com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.FIXED_AMOUNT,
                com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency.ONE_TIME, null));
        var file = directory.resolve("roth-employer.json");
        var source = controller();
        source.getSettingsService().savePreferences(com.daviddunn.retirementplanner.application.settings.ApplicationTheme.LIGHT,
                null, null, false, FinancialCalculationMode.BASIC, false).toCompletableFuture().get(15, TimeUnit.SECONDS);
        source.newPlan(plan);
        if (sixFamily) assertNotNull(source.getCurrentProjection());
        source.finishPlanSave(source.preparePlanSave(file, true).toCompletableFuture().get(15, TimeUnit.SECONDS));

        var repo = new JsonRetirementPlanRepository();
        var opened = controller(repo);
        opened.getSettingsService().savePreferences(com.daviddunn.retirementplanner.application.settings.ApplicationTheme.LIGHT,
                null, null, false, FinancialCalculationMode.BASIC, false).toCompletableFuture().get(15, TimeUnit.SECONDS);
        opened.finishPlanOpen(opened.preparePlanOpen(file).toCompletableFuture().get(15, TimeUnit.SECONDS));
        opened.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        var persistedIra = assertInstanceOf(com.daviddunn.retirementplanner.domain.financial.RothIRA.class,
                opened.getCurrentPlan().getAccountPortfolio().getAccounts().stream()
                        .filter(account -> account.getType() == AccountType.ROTH_IRA).findFirst().orElseThrow());
        assertEquals(!sixFamily, persistedIra.isModeledDestination());
        assertEquals(0, new BigDecimal(sixFamily ? "100000" : "0").compareTo(persistedIra.getCurrentBalance()));
        assertFalse(setup.applyRolloverDestinations(opened.getCurrentPlan()));
        opened.invalidateProjection();
        assertTrue(opened.isCurrentPlanReadyForProjection());
        assertNotNull(opened.getCurrentProjection());
        var owner = opened.getAcceptedProjectionSnapshot();
        assertEquals(RetainedProjectionSnapshot.FEDERAL_ONLY_ROTH_EMPLOYER_SCHEMA, owner.annual().schemaVersion());
        var transfer = owner.annual().rothSuccession().transfers().getFirst();
        assertEquals(0, new BigDecimal("350000").compareTo(transfer.amount()));
        assertEquals(2, transfer.authorization().version());
        assertFalse(transfer.authorization().directRolloverPermitted());
        opened.saveCurrentAsBaseline("Synthetic owner election");
        var current = opened.getCurrentPlan();
        var assumptions = current.getPlanningAssumptions();
        current.setPlanningAssumptions(assumptions.withEconomicAssumptions(assumptions.getEconomicAssumptions()
                .withSpousalInheritance(new SpousalInheritanceAssumption(SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY))));
        opened.invalidateProjection();
        assertNotNull(opened.getCurrentProjection());
        var beneficiary = opened.getAcceptedProjectionSnapshot();
        byte[] original = Files.readAllBytes(file);
        opened.finishPlanSave(opened.preparePlanSave(file, false).toCompletableFuture().get(15, TimeUnit.SECONDS));
        assertArrayEquals(original, Files.readAllBytes(repo.backupPath(file)));

        var restored = controller(repo);
        restored.finishPlanOpen(restored.preparePlanOpen(file).toCompletableFuture().get(15, TimeUnit.SECONDS));
        restored.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertEquals(beneficiary.annual(), restored.getAcceptedProjectionSnapshot().annual());
        if (sixFamily) {
            assertEquals(6, restored.getCurrentPlan().getAccountPortfolio().getAccounts().stream()
                    .map(account -> account.getType()).distinct().count());
            var frozenDeath = beneficiary.restoreProjection().getYears().getFirst();
            assertEquals(0, new BigDecimal("60000").compareTo(frozenDeath.getRequiredMinimumDistribution()));
            assertEquals(0, new BigDecimal("2840").compareTo(frozenDeath.getFederalIncomeTax()));
            assertEquals(3, beneficiary.annual().beneficiary401kObligations().size());
            assertEquals(3, owner.annual().spousal401kRollovers().size());
        }
        var pdf = directory.resolve("federal-roth.pdf");
        new com.daviddunn.retirementplanner.app.export.ProjectionPdfExporter().export(
                beneficiary.restoreExecutionPlan(), beneficiary.restoreProjection(), beneficiary.restoreNonInvestable(),
                new com.daviddunn.retirementplanner.app.export.ProjectionPdfReport("Synthetic Roth rollover",
                        beneficiary.chart(), BigDecimal.ZERO, BigDecimal.ZERO, null,
                        beneficiary.inheritancePlanningDisclosure()), pdf);
        try (var document = org.apache.pdfbox.Loader.loadPDF(pdf.toFile())) {
            var text = new org.apache.pdfbox.text.PDFTextStripper().getText(document);
            assertTrue(text.contains(sixFamily ? "Decedent Roth 401(k)" : "Synthetic Roth employer"));
            assertTrue(text.contains(sixFamily ? "Survivor Roth IRA" : "Spouse Roth IRA (Modeled)"));
        }
        var csv = directory.resolve("federal-roth.csv");
        new com.daviddunn.retirementplanner.app.export.ProjectionCsvExporter()
                .export(beneficiary.restoreProjection(), beneficiary.restoreNonInvestable(), csv);
        assertTrue(Files.readString(csv).contains("DISABLED"));

        var mapper = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        for (String field : List.of("amount", "sourceClosingPrincipal", "destinationAfterCredit", "effectiveDate")) {
            var tampered = (com.fasterxml.jackson.databind.node.ObjectNode) mapper.readTree(mapper.writeValueAsString(owner));
            var event = (com.fasterxml.jackson.databind.node.ObjectNode) tampered.path("annual").path("rothSuccession")
                    .path("transfers").get(0);
            if (field.equals("effectiveDate")) event.put(field, "2042-01-01");
            else event.put(field, -1);
            assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                    () -> mapper.treeToValue(tampered, CompleteProjectionSnapshot.class));
        }

        var pristine = mapper.readTree(mapper.writeValueAsString(owner));
        for (int oldSchema : List.of(16, 17, 18)) {
            var rejected = pristine.deepCopy();
            ((com.fasterxml.jackson.databind.node.ObjectNode) rejected.path("annual")).put("schemaVersion", oldSchema);
            assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                    () -> mapper.treeToValue(rejected, CompleteProjectionSnapshot.class));
        }
        var invalidAuthority = pristine.deepCopy();
        var authority = (com.fasterxml.jackson.databind.node.ObjectNode) invalidAuthority.path("annual")
                .path("rothSuccession").path("transfers").get(0).path("authorization");
        authority.put("survivor", "PRIMARY");
        assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                () -> mapper.treeToValue(invalidAuthority, CompleteProjectionSnapshot.class));

        if (sixFamily) {
            var exact = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
                    .enable(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                    .setNodeFactory(com.fasterxml.jackson.databind.node.JsonNodeFactory.withExactBigDecimals(true));
            var wire = exact.readTree(exact.writeValueAsString(owner));
            assertEquals(owner.annual(), exact.treeToValue(wire, CompleteProjectionSnapshot.class).annual());
            var nodes = exact.getNodeFactory();
            var mutations = Map.ofEntries(
                    Map.entry("/annual/accounts/0/type", nodes.textNode("ROTH_IRA")),
                    Map.entry("/annual/accounts/0/owner", nodes.textNode("SPOUSE")),
                    Map.entry("/annual/rothSuccession/transfers/0/source/account", nodes.numberNode(6)),
                    Map.entry("/annual/rothSuccession/transfers/0/destination/account", nodes.numberNode(5)),
                    Map.entry("/annual/years/0/rmd", nodes.numberNode(59999)),
                    Map.entry("/annual/years/0/roth", nodes.numberNode(1)),
                    Map.entry("/annual/years/0/growth", nodes.numberNode(1)),
                    Map.entry("/annual/years/0/sources/0/kind", nodes.textNode("ROTH_CONVERSION")),
                    Map.entry("/provenance", nodes.textNode(owner.provenance()
                            .replace("SPOUSE_AS_OWNER", "SPOUSE_AS_BENEFICIARY"))));
            for (var mutation : mutations.entrySet()) {
                var changed = wire.deepCopy();
                int slash = mutation.getKey().lastIndexOf('/');
                var parent = assertInstanceOf(com.fasterxml.jackson.databind.node.ObjectNode.class,
                        changed.at(mutation.getKey().substring(0, slash)));
                String property = mutation.getKey().substring(slash + 1);
                assertTrue(parent.has(property), mutation.getKey());
                parent.set(property, mutation.getValue());
                assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                        () -> exact.treeToValue(changed, CompleteProjectionSnapshot.class), mutation.getKey());
            }
        }

        for (var expected : List.of(owner, beneficiary)) {
            assertTrue(restored.commitProjectionSwap(restored.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
            assertEquals(expected.id(), restored.getAcceptedProjectionSnapshot().id());
            assertEquals(expected.annual(), restored.getAcceptedProjectionSnapshot().annual());
            restored.finishPlanSave(restored.preparePlanSave(file, false).toCompletableFuture().get(15, TimeUnit.SECONDS));
        }
        byte[] primary = Files.readAllBytes(file);
        byte[] backup = Files.readAllBytes(repo.backupPath(file));
        var failingMapper = new ObjectMapper();
        var failingModule = new com.fasterxml.jackson.databind.module.SimpleModule();
        failingModule.addSerializer(RetirementPlan.class, new com.fasterxml.jackson.databind.JsonSerializer<RetirementPlan>() {
            @Override
            public void serialize(RetirementPlan ignored, com.fasterxml.jackson.core.JsonGenerator generator,
                    com.fasterxml.jackson.databind.SerializerProvider serializers) throws java.io.IOException {
                throw new java.io.IOException("Synthetic serialization failure");
            }
        });
        failingMapper.registerModule(failingModule);
        var failingRepository = new JsonRetirementPlanRepository(new AtomicFileWriter(), failingMapper);
        assertThrows(java.io.IOException.class, () -> failingRepository.save(restored.getCurrentPlan(), file));
        assertArrayEquals(primary, Files.readAllBytes(file));
        assertArrayEquals(backup, Files.readAllBytes(repo.backupPath(file)));
    }

    @Test void postRbd403bReceiptsSurviveSaveAsOverwriteAndBothSwaps() throws Exception {
        var plan = SpousalPostRbd401kExecutionTest.fixture(true, 2040, 1960, 1965, "808000", "0");
        var portfolio = plan.getAccountPortfolio();
        var original = portfolio.getAccounts().getFirst();
        var contract = new com.daviddunn.retirementplanner.domain.financial.Traditional403B(
                "Synthetic 403(b) contract", AccountOwnership.PRIMARY, new BigDecimal("808000"));
        contract.setOpeningRmdAccountData(original.getOpeningRmdAccountData());
        portfolio.replaceAccount(original, contract);
        var assumptions = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(assumptions.getEconomicAssumptions(),
                assumptions.getTaxAssumptions(), assumptions.getWithdrawalAssumptions(),
                assumptions.getDeathScenarioAssumptions(), 3, assumptions.getProjectionStartDate(),
                assumptions.getStateTaxAssumptions()));

        var source = controller();
        source.getSettingsService().savePreferences(com.daviddunn.retirementplanner.application.settings.ApplicationTheme.LIGHT,
                null, null, false, FinancialCalculationMode.BASIC, false).toCompletableFuture().get(15, TimeUnit.SECONDS);
        source.newPlan(plan);
        source.getCurrentProjection();
        var beneficiary = source.getAcceptedProjectionSnapshot();
        source.saveCurrentAsBaseline("Synthetic beneficiary election");
        var selected = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(selected.withEconomicAssumptions(selected.getEconomicAssumptions()
                .withSpousalInheritance(new SpousalInheritanceAssumption(SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER))));
        source.invalidateProjection();
        source.getCurrentProjection();
        var owner = source.getAcceptedProjectionSnapshot();
        assertNotEquals(beneficiary.id(), owner.id());
        assertEquals(RetainedProjectionSnapshot.FEDERAL_ONLY_403B_SCHEMA, owner.annual().schemaVersion());
        assertEquals(RetainedProjectionSnapshot.FEDERAL_ONLY_403B_SCHEMA, beneficiary.annual().schemaVersion());
        var file = directory.resolve("post-rbd-403b.json");
        source.finishPlanSave(source.preparePlanSave(file, true).toCompletableFuture().get(15, TimeUnit.SECONDS));

        var failReplacement = new java.util.concurrent.atomic.AtomicBoolean();
        var repo = new JsonRetirementPlanRepository(new AtomicFileWriter((stage, target) -> {
            if (failReplacement.get() && stage == AtomicFileWriter.Stage.REPLACE && target.equals(file)) {
                throw new java.io.IOException("Synthetic primary replacement refusal");
            }
        }), new ObjectMapper());
        var opened = controller(repo);
        opened.finishPlanOpen(opened.preparePlanOpen(file).toCompletableFuture().get(15, TimeUnit.SECONDS));
        opened.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        byte[] beforeOverwrite = Files.readAllBytes(file);
        opened.finishPlanSave(opened.preparePlanSave(file, false).toCompletableFuture().get(15, TimeUnit.SECONDS));
        assertArrayEquals(beforeOverwrite, Files.readAllBytes(repo.backupPath(file)));
        assertEquals(owner.id(), opened.getAcceptedProjectionSnapshot().id());
        assertEquals(beneficiary.id(), opened.getCurrentPlan().getProjectionState().baseline().id());

        assertContractReceipt(opened.getAcceptedProjectionSnapshot(), 2040, "40000", "MODELED_SPOUSAL_DEATH_YEAR_403B_V1");
        assertContractReceipt(opened.getAcceptedProjectionSnapshot(), 2042, "31158.60", "MODELED_SPOUSAL_403B_DIRECT_ROLLOVER_V1");
        for (var expected : List.of(beneficiary, owner)) {
            assertTrue(opened.commitProjectionSwap(opened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
            assertEquals(expected.id(), opened.getAcceptedProjectionSnapshot().id());
            assertEquals(expected.annual(), opened.getAcceptedProjectionSnapshot().annual());
            if (expected == beneficiary) {
                assertContractReceipt(opened.getAcceptedProjectionSnapshot(), 2041, "54468.09",
                        "MODELED_SPOUSAL_BENEFICIARY_403B_SINGLE_LIFE_V1");
            }
            opened.finishPlanSave(opened.preparePlanSave(file, false).toCompletableFuture().get(15, TimeUnit.SECONDS));
        }
        byte[] primary = Files.readAllBytes(file);
        byte[] backup = Files.readAllBytes(repo.backupPath(file));
        failReplacement.set(true);
        var failure = assertThrows(ExecutionException.class,
                () -> opened.preparePlanSave(file, false).toCompletableFuture().get(15, TimeUnit.SECONDS));
        assertEquals("Synthetic primary replacement refusal", failure.getCause().getMessage());
        assertArrayEquals(primary, Files.readAllBytes(file));
        assertArrayEquals(backup, Files.readAllBytes(repo.backupPath(file)));

        var mapper = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
                .enable(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                .setNodeFactory(com.fasterxml.jackson.databind.node.JsonNodeFactory.withExactBigDecimals(true));
        var document = mapper.readTree(mapper.writeValueAsBytes(beneficiary));
        assertEquals(beneficiary.annual(), mapper.treeToValue(document, CompleteProjectionSnapshot.class).annual());
        for (var invalid : List.of(mapper.nullNode(), mapper.getNodeFactory().numberNode(18),
                mapper.getNodeFactory().textNode("UNSUPPORTED_403B_RMD"))) {
            var changed = document.deepCopy();
            var receipts = changed.at("/annual/years/0/sources");
            for (var receipt : receipts) {
                if (receipt.path("successorRmdTreatment").asText().equals("MODELED_SPOUSAL_DEATH_YEAR_403B_V1")) {
                    ((com.fasterxml.jackson.databind.node.ObjectNode) receipt).set("successorRmdTreatment", invalid);
                    break;
                }
            }
            var rejected = assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                    () -> mapper.treeToValue(changed, CompleteProjectionSnapshot.class));
            assertTrue(rejected.getMessage().contains("Unsupported retained successor RMD treatment."));
        }
        for (int schema : List.of(16, 17)) {
            var changed = document.deepCopy();
            ((com.fasterxml.jackson.databind.node.ObjectNode) changed.path("annual")).put("schemaVersion", schema);
            assertThrows(com.fasterxml.jackson.core.JsonProcessingException.class,
                    () -> mapper.treeToValue(changed, CompleteProjectionSnapshot.class));
        }
    }

    private static void assertContractReceipt(CompleteProjectionSnapshot snapshot, int year, String amount, String treatment) {
        var receipt = snapshot.restoreProjection().getYears().stream().filter(row -> row.getCalendarYear() == year)
                .findFirst().orElseThrow().getIncomeSources().stream()
                .filter(source -> source.successorRmd().filter(rmd -> rmd.treatment().name().equals(treatment)).isPresent())
                .findFirst().orElseThrow();
        assertEquals(AccountOwnership.SPOUSE, receipt.owner().orElseThrow());
        var original = receipt.account().orElseThrow();
        assertEquals(AccountOwnership.PRIMARY, original.owner());
        assertEquals(AccountType.TRADITIONAL_403B, original.type());
        assertEquals("Synthetic 403(b) contract", original.name());
        assertEquals(0, new BigDecimal(amount).compareTo(receipt.grossAmount()));
        assertEquals(receipt.grossAmount(), receipt.modeledTaxableAmount().orElseThrow());
    }

    @Test void versionedRothAndLegacyHistoryKeepSeparateIdentitiesAcrossSaveOpenAndSwap() throws Exception {
        var controller = controller();
        var plan = com.daviddunn.retirementplanner.domain.projection.SpousalPostRbd401kOwnerExecutionTest.fixture(true, true);
        controller.newPlan(plan);
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var legacy = controller.getAcceptedProjectionSnapshot();
        controller.saveCurrentAsBaseline("Legacy");
        controller.getCurrentPlan().setRothConversionRequest(new com.daviddunn.retirementplanner.domain.roth.RothConversionRequest(
                true, 2043, new BigDecimal("20000"), null,
                com.daviddunn.retirementplanner.domain.roth.RothConversionStrategy.FIXED_AMOUNT,
                com.daviddunn.retirementplanner.domain.roth.RothConversionFrequency.ONE_TIME, null,
                new com.daviddunn.retirementplanner.domain.roth.RothConversionRequest.Scheduling(1, 2043,
                        com.daviddunn.retirementplanner.domain.roth.RothRmdSchedulingPolicy.CONTINUE_THROUGH_END_YEAR)));
        controller.invalidateProjection();
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var versioned = controller.getAcceptedProjectionSnapshot();
        var path = directory.resolve("versioned-roth.json");
        controller.saveAs(path);
        controller.save();
        var reopened = controller();
        reopened.open(path);
        reopened.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        var restored = reopened.getAcceptedProjectionSnapshot();
        assertEquals(versioned.id(), restored.id());
        assertEquals(versioned.annual(), restored.annual());
        assertTrue(restored.rothSchedulingDisclosure().contains("Continue Through End Year"));
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(legacy.id(), reopened.getAcceptedProjectionSnapshot().id());
        assertEquals("", reopened.getAcceptedProjectionSnapshot().rothSchedulingDisclosure());
        reopened.save();
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(versioned.id(), reopened.getAcceptedProjectionSnapshot().id());
        assertEquals(0, new BigDecimal("20000").compareTo(reopened.getAcceptedProjectionSnapshot()
                .restoreProjection().getYearAt(1).getRothConversion()));
    }

    @Test void employerPostRbdOwnerHistoryCertifiesExclusionAndTransfer() throws Exception {
        var controller = controller();
        var plan = com.daviddunn.retirementplanner.domain.projection.SpousalPostRbd401kOwnerExecutionTest
                .fixture(true, true);
        controller.newPlan(plan);
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var owner = controller.getAcceptedProjectionSnapshot();
        controller.saveCurrentAsBaseline("Post-RBD employer");
        controller.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("435100"));
        controller.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(
                new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(2042,
                        new BigDecimal("435100"), BigDecimal.ZERO, true));
        controller.invalidateProjection();
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var beneficiary = controller.getAcceptedProjectionSnapshot();
        assertEquals(RetainedProjectionSnapshot.SPOUSAL_POST_RBD_401K_OWNER_SCHEMA, beneficiary.annual().schemaVersion());
        assertTrue(beneficiary.provenance().contains(SpousalInheritancePlanningEvidence.POST_RBD_401K_OWNER_POLICY));
        assertTrue(beneficiary.inheritancePlanningDisclosure().contains("January 1"));
        assertEquals(new BigDecimal("12.3"), beneficiary.restoreProjection().getYearAt(1).beneficiary401kRmds().getFirst().divisor());
        assertEquals(0, new BigDecimal("19000.00").compareTo(beneficiary.restoreProjection().getYearAt(0).getIncomeSources().stream()
                .filter(row -> row.successorRmd().isPresent()).findFirst().orElseThrow().grossAmount()));

        var invalidInputs = beneficiary.inputsDocument().replace("2041-04-01", "2040-04-01");
        assertNotEquals(beneficiary.inputsDocument(), invalidInputs);
        var selection = controller.getCurrentPlan().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance();
        var forgedProvenance = SpousalInheritancePlanningEvidence.completed(selection, invalidInputs, beneficiary.annual(),
                ConditionalBenefitExecutionSemantics.completed(plan, invalidInputs, beneficiary.annual(), PensionSelectionSemantics.PROVENANCE));
        assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                () -> new CompleteProjectionSnapshot(beneficiary.version(), beneficiary.id(), beneficiary.owner(),
                        beneficiary.sourcePlanId(), beneficiary.acceptedAt(), invalidInputs,
                        CompleteProjectionSnapshot.digest(invalidInputs), forgedProvenance,
                        beneficiary.annual(), beneficiary.nonInvestable(), beneficiary.summary(), beneficiary.people()));

        var first = directory.resolve("owner-post-rbd-first.json");
        var second = directory.resolve("owner-post-rbd-copy.json");
        controller.saveAs(first);
        controller.save();
        controller.saveAs(second);
        var reopened = controller();
        reopened.open(second);
        reopened.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertEquals(beneficiary.annual(), reopened.getAcceptedProjectionSnapshot().annual());
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(owner.id(), reopened.getAcceptedProjectionSnapshot().id());
        reopened.save();
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(beneficiary.id(), reopened.getAcceptedProjectionSnapshot().id());

        var mapper = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
                .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                .setNodeFactory(com.fasterxml.jackson.databind.node.JsonNodeFactory.withExactBigDecimals(true));
        var selected = controller.getCurrentPlan().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance();
        for (String change : List.of("amount", "recipient", "source", "divisor", "principal", "missing evidence")) {
            var tree = mapper.readTree(mapper.writeValueAsBytes(beneficiary.annual()));
            var sources = (com.fasterxml.jackson.databind.node.ArrayNode) tree.path("years").get(0).path("sources");
            for (int i = 0; i < sources.size(); i++) {
                var row = (com.fasterxml.jackson.databind.node.ObjectNode) sources.get(i);
                if (!row.path("successorRmdTreatment").asText().equals("MODELED_SPOUSAL_DEATH_YEAR_401K_V1")) continue;
                switch (change) {
                    case "amount" -> {
                        row.put("gross", new BigDecimal("19001.00"));
                        row.put("taxable", new BigDecimal("19001.00"));
                    }
                    case "recipient" -> row.put("owner", "PRIMARY");
                    case "source" -> ((com.fasterxml.jackson.databind.node.ObjectNode) row.path("account")).put("account", 1);
                    case "divisor" -> ((com.fasterxml.jackson.databind.node.ObjectNode) tree.path("beneficiary401kObligations").get(0))
                            .put("divisor", new BigDecimal("12.4"));
                    case "principal" -> ((com.fasterxml.jackson.databind.node.ObjectNode) tree.path("spousal401kRollovers").get(0))
                            .put("eligibleTransferredBalance", new BigDecimal("401000"));
                    case "missing evidence" -> sources.remove(i);
                    default -> throw new AssertionError(change);
                }
                break;
            }
            var altered = mapper.treeToValue(tree, RetainedProjectionSnapshot.class);
            var inputs = beneficiary.inputsDocument();
            var provenance = SpousalInheritancePlanningEvidence.completed(selected, inputs, altered,
                    ConditionalBenefitExecutionSemantics.completed(plan, inputs, altered, PensionSelectionSemantics.PROVENANCE));
            assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                    () -> new CompleteProjectionSnapshot(beneficiary.version(), beneficiary.id(), beneficiary.owner(),
                            beneficiary.sourcePlanId(), beneficiary.acceptedAt(), inputs, beneficiary.inputDigest(), provenance,
                            altered, beneficiary.nonInvestable(), beneficiary.summary(), beneficiary.people()), change);
        }
        var lastAccepted = controller.getAcceptedProjectionSnapshot();
        controller.invalidateProjection();
        try {
            Thread.currentThread().interrupt();
            assertThrows(CancellationException.class, () -> LegacyDetailedStateHistoryFixture.capture(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
        } finally {
            Thread.interrupted();
        }
        assertSame(lastAccepted, controller.getAcceptedProjectionSnapshot());
        controller.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(null);
        assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class, () -> LegacyDetailedStateHistoryFixture.capture(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
        assertSame(lastAccepted, controller.getAcceptedProjectionSnapshot());
    }

    @Test void employerPostRbdHistoryCertifiesPerPlanPaymentAndSwaps() throws Exception {
        var controller = controller();
        var plan = com.daviddunn.retirementplanner.domain.projection.SpousalPostRbd401kExecutionTest
                .fixture(true, 2040, 1960, 1965, "808000", "246000");
        controller.newPlan(plan);
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var owner = controller.getAcceptedProjectionSnapshot();
        controller.saveCurrentAsBaseline("Post-RBD employer");
        controller.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("787800"));
        controller.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(
                new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(2040,
                        new BigDecimal("787800"), BigDecimal.ZERO, true));
        controller.invalidateProjection();
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var beneficiary = controller.getAcceptedProjectionSnapshot();
        assertEquals(RetainedProjectionSnapshot.SPOUSAL_POST_RBD_401K_SCHEMA, beneficiary.annual().schemaVersion());
        assertTrue(beneficiary.provenance().contains(SpousalInheritancePlanningEvidence.POST_RBD_401K_POLICY));
        assertTrue(beneficiary.inheritancePlanningDisclosure().contains("January 1"));
        assertEquals(new BigDecimal("14.1"), beneficiary.restoreProjection().getYearAt(1).beneficiary401kRmds().getFirst().divisor());
        assertEquals(0, new BigDecimal("39000.00").compareTo(beneficiary.restoreProjection().getYearAt(0).getIncomeSources().stream()
                .filter(row -> row.successorRmd().isPresent()).findFirst().orElseThrow().grossAmount()));

        var invalidInputs = beneficiary.inputsDocument().replace("2036-04-01", "2037-04-01");
        assertNotEquals(beneficiary.inputsDocument(), invalidInputs);
        var selection = controller.getCurrentPlan().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance();
        var forgedProvenance = SpousalInheritancePlanningEvidence.completed(selection, invalidInputs, beneficiary.annual(),
                ConditionalBenefitExecutionSemantics.completed(plan, invalidInputs, beneficiary.annual(), PensionSelectionSemantics.PROVENANCE));
        assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                () -> new CompleteProjectionSnapshot(beneficiary.version(), beneficiary.id(), beneficiary.owner(),
                        beneficiary.sourcePlanId(), beneficiary.acceptedAt(), invalidInputs,
                        CompleteProjectionSnapshot.digest(invalidInputs), forgedProvenance,
                        beneficiary.annual(), beneficiary.nonInvestable(), beneficiary.summary(), beneficiary.people()));

        var first = directory.resolve("employer-post-rbd-first.json");
        var second = directory.resolve("employer-post-rbd-copy.json");
        controller.saveAs(first);
        controller.save();
        controller.saveAs(second);
        var reopened = controller();
        reopened.open(second);
        reopened.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertEquals(beneficiary.annual(), reopened.getAcceptedProjectionSnapshot().annual());
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(owner.id(), reopened.getAcceptedProjectionSnapshot().id());
        reopened.save();
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(beneficiary.id(), reopened.getAcceptedProjectionSnapshot().id());

        var mapper = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
                .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                .setNodeFactory(com.fasterxml.jackson.databind.node.JsonNodeFactory.withExactBigDecimals(true));
        var selected = controller.getCurrentPlan().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance();
        for (String change : List.of("amount", "recipient", "source", "divisor", "missing evidence")) {
            var tree = mapper.readTree(mapper.writeValueAsBytes(beneficiary.annual()));
            var sources = (com.fasterxml.jackson.databind.node.ArrayNode) tree.path("years").get(0).path("sources");
            for (int i = 0; i < sources.size(); i++) {
                var row = (com.fasterxml.jackson.databind.node.ObjectNode) sources.get(i);
                if (!row.path("successorRmdTreatment").asText().equals("MODELED_SPOUSAL_DEATH_YEAR_401K_V1")) continue;
                switch (change) {
                    case "amount" -> {
                        row.put("gross", new BigDecimal("40001.00"));
                        row.put("taxable", new BigDecimal("40001.00"));
                    }
                    case "recipient" -> row.put("owner", "PRIMARY");
                    case "source" -> ((com.fasterxml.jackson.databind.node.ObjectNode) row.path("account")).put("account", 1);
                    case "divisor" -> ((com.fasterxml.jackson.databind.node.ObjectNode) tree.path("beneficiary401kObligations").get(0))
                            .put("divisor", new BigDecimal("14.2"));
                    case "missing evidence" -> sources.remove(i);
                    default -> throw new AssertionError(change);
                }
                break;
            }
            var altered = mapper.treeToValue(tree, RetainedProjectionSnapshot.class);
            var inputs = beneficiary.inputsDocument();
            var provenance = SpousalInheritancePlanningEvidence.completed(selected, inputs, altered,
                    ConditionalBenefitExecutionSemantics.completed(plan, inputs, altered, PensionSelectionSemantics.PROVENANCE));
            assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                    () -> new CompleteProjectionSnapshot(beneficiary.version(), beneficiary.id(), beneficiary.owner(),
                            beneficiary.sourcePlanId(), beneficiary.acceptedAt(), inputs, beneficiary.inputDigest(), provenance,
                            altered, beneficiary.nonInvestable(), beneficiary.summary(), beneficiary.people()), change);
        }
        var lastAccepted = controller.getAcceptedProjectionSnapshot();
        controller.invalidateProjection();
        try {
            Thread.currentThread().interrupt();
            assertThrows(CancellationException.class, () -> LegacyDetailedStateHistoryFixture.capture(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
        } finally {
            Thread.interrupted();
        }
        assertSame(lastAccepted, controller.getAcceptedProjectionSnapshot());
        controller.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(null);
        assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class, () -> LegacyDetailedStateHistoryFixture.capture(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
        assertSame(lastAccepted, controller.getAcceptedProjectionSnapshot());
    }

    @Test void iraDeathYearHistoryReplaysAndSwapsAcrossBothElections() throws Exception {
        var controller = controller();
        var plan = SpousalIraDeathYearExecutionTest.opening(true, false, 2040, "808000", "246000");
        controller.newPlan(plan);
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var owner = controller.getAcceptedProjectionSnapshot();
        controller.saveCurrentAsBaseline("Death-year owner");
        SpousalBeneficiaryIraRmdExecutionTest.select(controller.getCurrentPlan());
        controller.invalidateProjection();
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var beneficiary = controller.getAcceptedProjectionSnapshot();
        assertEquals(RetainedProjectionSnapshot.SPOUSAL_DEATH_YEAR_IRA_SCHEMA, beneficiary.annual().schemaVersion());
        assertTrue(beneficiary.provenance().contains(SpousalInheritancePlanningEvidence.DEATH_YEAR_IRA_POLICY));
        assertTrue(beneficiary.inheritancePlanningDisclosure().contains("January 1"));
        assertEquals(new BigDecimal("14.1"), beneficiary.restoreProjection().getYearAt(1).beneficiaryIraRmd().divisor());

        var first = directory.resolve("death-year-first.json");
        var second = directory.resolve("death-year-copy.json");
        controller.saveAs(first);
        controller.save();
        controller.saveAs(second);
        var reopened = controller();
        reopened.open(second);
        reopened.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertEquals(beneficiary.annual(), reopened.getAcceptedProjectionSnapshot().annual());
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(owner.id(), reopened.getAcceptedProjectionSnapshot().id());
        reopened.save();
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(beneficiary.id(), reopened.getAcceptedProjectionSnapshot().id());

        var mapper = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
                .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                .setNodeFactory(com.fasterxml.jackson.databind.node.JsonNodeFactory.withExactBigDecimals(true));
        var selected = controller.getCurrentPlan().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance();
        for (String change : List.of("amount", "recipient", "source", "divisor", "missing evidence")) {
            var tree = mapper.readTree(mapper.writeValueAsBytes(beneficiary.annual()));
            var sources = (com.fasterxml.jackson.databind.node.ArrayNode) tree.path("years").get(0).path("sources");
            for (int i = 0; i < sources.size(); i++) {
                var row = (com.fasterxml.jackson.databind.node.ObjectNode) sources.get(i);
                if (!row.path("successorRmdTreatment").asText().equals("MODELED_SPOUSAL_DEATH_YEAR_IRA_V1")) continue;
                switch (change) {
                    case "amount" -> {
                        row.put("gross", new BigDecimal("40001.00"));
                        row.put("taxable", new BigDecimal("40001.00"));
                    }
                    case "recipient" -> row.put("owner", "PRIMARY");
                    case "source" -> ((com.fasterxml.jackson.databind.node.ObjectNode) row.path("account")).put("account", 1);
                    case "divisor" -> ((com.fasterxml.jackson.databind.node.ObjectNode) tree.path("beneficiaryIraObligations").get(0))
                            .put("divisor", new BigDecimal("14.2"));
                    case "missing evidence" -> sources.remove(i);
                    default -> throw new AssertionError(change);
                }
                break;
            }
            var altered = mapper.treeToValue(tree, RetainedProjectionSnapshot.class);
            var inputs = beneficiary.inputsDocument();
            var provenance = SpousalInheritancePlanningEvidence.completed(selected, inputs, altered,
                    ConditionalBenefitExecutionSemantics.completed(plan, inputs, altered, PensionSelectionSemantics.PROVENANCE));
            assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                    () -> new CompleteProjectionSnapshot(beneficiary.version(), beneficiary.id(), beneficiary.owner(),
                            beneficiary.sourcePlanId(), beneficiary.acceptedAt(), inputs, beneficiary.inputDigest(), provenance,
                            altered, beneficiary.nonInvestable(), beneficiary.summary(), beneficiary.people()), change);
        }
        var lastAccepted = controller.getAcceptedProjectionSnapshot();
        controller.invalidateProjection();
        try {
            Thread.currentThread().interrupt();
            assertThrows(CancellationException.class, () -> LegacyDetailedStateHistoryFixture.capture(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
        } finally {
            Thread.interrupted();
        }
        assertSame(lastAccepted, controller.getAcceptedProjectionSnapshot());
        controller.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(null);
        assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class, () -> LegacyDetailedStateHistoryFixture.capture(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
        assertSame(lastAccepted, controller.getAcceptedProjectionSnapshot());
    }

    @Test void employerBeneficiaryHistoryCertifiesOriginalDebitAcrossSavedRoles() throws Exception {
        var controller = controller();
        var plan = SpousalBeneficiaryIraRmdExecutionTest.fixture("32800");
        controller.newPlan(plan);
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var ira = controller.getAcceptedProjectionSnapshot();
        assertEquals(RetainedProjectionSnapshot.SPOUSAL_SUCCESSOR_ORDINARY_SCHEMA, ira.annual().schemaVersion());
        assertNull(ira.annual().beneficiary401kObligations());
        controller.saveCurrentAsBaseline("Beneficiary IRA baseline");

        controller.getCurrentPlan().getAccountPortfolio().addAccount(new com.daviddunn.retirementplanner.domain.financial.Traditional401K(
                "Original employer plan", AccountOwnership.PRIMARY, new BigDecimal("246000")));
        var spendingDate = java.time.LocalDate.of(2035, 1, 1);
        controller.getCurrentPlan().getHousehold().addExpense(new com.daviddunn.retirementplanner.domain.financial.Expense(
                "Synthetic spending", new BigDecimal("280000"), com.daviddunn.retirementplanner.domain.financial.GrowthCategory.GENERAL,
                spendingDate, spendingDate, com.daviddunn.retirementplanner.domain.financial.ExpenseType.ONE_TIME));
        controller.invalidateProjection();
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var employer = controller.getAcceptedProjectionSnapshot();
        assertEquals(RetainedProjectionSnapshot.SPOUSAL_SUCCESSOR_ORDINARY_SCHEMA, employer.annual().schemaVersion());
        assertEquals(3, employer.annual().beneficiary401kObligations().size());
        assertTrue(employer.provenance().contains(SpousalInheritancePlanningEvidence.SUCCESSOR_ORDINARY_POLICY));
        assertTrue(employer.inheritancePlanningDisclosure().contains("ordinary withdrawals"));
        assertNull(controller.prepareAnalyzerAssociation(AnalysisKind.COUPLE_EXHAUSTIVE));

        controller.saveAs(directory.resolve("employer-beneficiary.json"));
        controller.save();
        var copyPath = directory.resolve("employer-beneficiary-copy.json");
        controller.saveAs(copyPath);
        var copy = controller();
        copy.open(copyPath);
        copy.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        var restored = copy.getAcceptedProjectionSnapshot();
        assertEquals(employer.id(), restored.id());
        assertEquals(employer.annual(), restored.annual());

        var year = restored.restoreProjection().getYearAt(2);
        var obligation = year.beneficiary401kRmds().getFirst();
        assertEquals(new BigDecimal("16.4"), obligation.divisor());
        assertEquals(new BigDecimal("15000.00"), obligation.requiredAmount());
        var receipt = year.getIncomeSources().stream().filter(row -> row.account().filter(obligation.source()::equals).isPresent())
                .findFirst().orElseThrow();
        assertEquals(AccountType.TRADITIONAL_401K, receipt.account().orElseThrow().type());
        assertEquals(AccountOwnership.PRIMARY, receipt.account().orElseThrow().owner());
        assertEquals(AccountOwnership.SPOUSE, receipt.owner().orElseThrow());
        assertEquals(receipt.grossAmount(), receipt.modeledTaxableAmount().orElseThrow());
        var ordinary = year.getIncomeSources().stream()
                .filter(row -> row.successorOrdinary().isPresent() && row.account().filter(obligation.source()::equals).isPresent())
                .toList();
        assertEquals(2, ordinary.size());
        assertTrue(ordinary.stream().allMatch(row -> row.owner().orElseThrow() == AccountOwnership.SPOUSE));
        assertEquals(0, new BigDecimal("246000").subtract(receipt.grossAmount())
                .subtract(ordinary.stream().map(com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution::grossAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add))
                .compareTo(year.getEndingAccountSnapshots().stream()
                        .filter(position -> position.getAccount().getType() == AccountType.TRADITIONAL_401K)
                        .findFirst().orElseThrow().getEndingBalance()));

        assertTrue(copy.commitProjectionSwap(copy.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(ira.id(), copy.getAcceptedProjectionSnapshot().id());
        assertEquals(ira.annual(), copy.getAcceptedProjectionSnapshot().annual());
        copy.save();
        assertTrue(copy.commitProjectionSwap(copy.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(employer.id(), copy.getAcceptedProjectionSnapshot().id());
        assertEquals(employer.annual(), copy.getAcceptedProjectionSnapshot().annual());
    }

    @Test void employerBeneficiaryReplayRejectsForgedObligationsAndKeepsLastSuccess() throws Exception {
        var controller = controller();
        var plan = SpousalBeneficiary401kRmdExecutionTest.fixture("246000");
        controller.newPlan(plan);
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var accepted = controller.getAcceptedProjectionSnapshot();
        var annual = accepted.annual();
        var first = annual.beneficiary401kObligations().getFirst();
        var selected = controller.getCurrentPlan().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance();
        var input = accepted.inputsDocument();
        var forged = new RetainedProjectionSnapshot.EmployerBeneficiaryObligation(first.source(), first.year(),
                first.firstDistributionYear(), first.beneficiary(), new BigDecimal("82000"), first.divisor(), new BigDecimal("5000.00"));
        var alteredObligations = new ArrayList<>(annual.beneficiary401kObligations());
        alteredObligations.set(0, forged);
        var altered = new RetainedProjectionSnapshot(annual.schemaVersion(), annual.accounts(), annual.years(), annual.metrics(),
                annual.strategy(), annual.advancedSocialSecurityPathUsed(), annual.warnings(), null, null,
                annual.beneficiaryIraObligations(), alteredObligations);
        var provenance = SpousalInheritancePlanningEvidence.completed(selected, input, altered,
                ConditionalBenefitExecutionSemantics.completed(plan, input, altered, PensionSelectionSemantics.PROVENANCE));
        var failure = assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                () -> new CompleteProjectionSnapshot(accepted.version(), accepted.id(), accepted.owner(), accepted.sourcePlanId(),
                        accepted.acceptedAt(), input, accepted.inputDigest(), provenance, altered, accepted.nonInvestable(),
                        accepted.summary(), accepted.people()));
        assertEquals(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.Reason.HISTORICAL_EVIDENCE_MISMATCH,
                failure.reason());

        controller.invalidateProjection();
        try {
            Thread.currentThread().interrupt();
            assertThrows(CancellationException.class, () -> LegacyDetailedStateHistoryFixture.capture(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
        } finally {
            Thread.interrupted();
        }
        assertSame(accepted, controller.getAcceptedProjectionSnapshot());
        controller.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst().setOpeningRmdAccountData(
                new com.daviddunn.retirementplanner.domain.rmd.OpeningRmdAccountData(2033, new BigDecimal("246000"), BigDecimal.ONE));
        assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class, () -> LegacyDetailedStateHistoryFixture.capture(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
        assertSame(accepted, controller.getAcceptedProjectionSnapshot());
    }

    @Test void beneficiaryHistoryAndOwnerBaselineRestoreTheSameHouseholdUnderSeparatePolicies() throws Exception {
        var controller = controller();
        var plan = SpousalIraRmdExecutionTest.fixture(DeathScenario.PRIMARY_DIES, 2034, "246000", "123000", false);
        controller.newPlan(plan);
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var owner = controller.getAcceptedProjectionSnapshot();
        controller.saveCurrentAsBaseline("Own IRA comparison");
        SpousalBeneficiaryIraRmdExecutionTest.select(controller.getCurrentPlan());
        controller.invalidateProjection();
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var beneficiary = controller.getAcceptedProjectionSnapshot();
        assertEquals(RetainedProjectionSnapshot.SPOUSAL_SUCCESSOR_ORDINARY_SCHEMA, beneficiary.annual().schemaVersion());
        assertEquals(3, beneficiary.annual().beneficiaryIraObligations().size());
        assertNull(owner.annual().beneficiaryIraObligations());
        assertTrue(beneficiary.provenance().contains(SpousalInheritancePlanningEvidence.SUCCESSOR_ORDINARY_POLICY));
        assertTrue(beneficiary.inheritancePlanningDisclosure().contains("SPOUSE AS BENEFICIARY applied"));
        assertNull(controller.prepareAnalyzerAssociation(AnalysisKind.COUPLE_EXHAUSTIVE));

        var first = directory.resolve("beneficiary-original.json");
        var second = directory.resolve("beneficiary-copy.json");
        controller.saveAs(first);
        controller.save();
        controller.saveAs(second);
        var copy = controller();
        copy.open(second);
        copy.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        var restored = copy.getAcceptedProjectionSnapshot();
        assertEquals(beneficiary.id(), restored.id());
        assertEquals(beneficiary.annual(), restored.annual());
        var year = restored.restoreProjection().getYearAt(2);
        assertEquals(new BigDecimal("16.4"), year.beneficiaryIraRmd().divisor());
        assertEquals(0, new BigDecimal("15000").compareTo(year.beneficiaryIraRmd().requiredAmount()));
        var row = year.getIncomeSources().stream().filter(receipt -> receipt.successorRmd().isPresent()).findFirst().orElseThrow();
        assertEquals(AccountOwnership.SPOUSE, row.owner().orElseThrow());
        assertEquals(AccountOwnership.PRIMARY, row.account().orElseThrow().owner());
        assertTrue(copy.commitProjectionSwap(copy.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(owner.id(), copy.getAcceptedProjectionSnapshot().id());
        assertEquals(owner.provenance(), copy.getAcceptedProjectionSnapshot().provenance());
        assertEquals(owner.annual(), copy.getAcceptedProjectionSnapshot().annual());
        copy.save();
        assertTrue(copy.commitProjectionSwap(copy.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(beneficiary.id(), copy.getAcceptedProjectionSnapshot().id());
    }

    @Test void beneficiaryHistoryRequiresAnExactFrozenObligationAndPreservesLastSuccess() throws Exception {
        var controller = controller();
        var plan = SpousalBeneficiaryIraRmdExecutionTest.fixture("246000");
        controller.newPlan(plan);
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var accepted = controller.getAcceptedProjectionSnapshot();
        var annual = accepted.annual();
        var first = annual.beneficiaryIraObligations().getFirst();
        var selected = controller.getCurrentPlan().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance();
        var input = accepted.inputsDocument();
        for (var forged : List.of(
                new com.daviddunn.retirementplanner.domain.rmd.BeneficiaryIraRmd(first.year(), first.firstDistributionYear(),
                        first.decedent(), first.beneficiary(), first.priorBalance(), new BigDecimal("24.6"), first.requiredAmount()),
                new com.daviddunn.retirementplanner.domain.rmd.BeneficiaryIraRmd(first.year(), first.firstDistributionYear() + 1,
                        first.decedent(), first.beneficiary(), first.priorBalance(), null, BigDecimal.ZERO))) {
            var obligations = new ArrayList<>(annual.beneficiaryIraObligations());
            obligations.set(0, forged);
            var altered = new RetainedProjectionSnapshot(annual.schemaVersion(), annual.accounts(), annual.years(), annual.metrics(),
                    annual.strategy(), annual.advancedSocialSecurityPathUsed(), annual.warnings(), null, null, obligations);
            var provenance = SpousalInheritancePlanningEvidence.completed(selected, input, altered,
                    ConditionalBenefitExecutionSemantics.completed(plan, input, altered, PensionSelectionSemantics.PROVENANCE));
            var failure = assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                    () -> new CompleteProjectionSnapshot(accepted.version(), accepted.id(), accepted.owner(),
                            accepted.sourcePlanId(), accepted.acceptedAt(), input, accepted.inputDigest(), provenance,
                            altered, accepted.nonInvestable(), accepted.summary(), accepted.people()));
            assertEquals(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.Reason.HISTORICAL_EVIDENCE_MISMATCH,
                    failure.reason());
        }
        controller.invalidateProjection();
        try {
            Thread.currentThread().interrupt();
            assertThrows(CancellationException.class, () -> LegacyDetailedStateHistoryFixture.capture(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
        } finally {
            Thread.interrupted();
        }
        assertSame(accepted, controller.getAcceptedProjectionSnapshot());
        controller.getCurrentPlan().getAccountPortfolio().addAccount(new com.daviddunn.retirementplanner.domain.financial.Traditional403B(
                "Unsupported inherited 403(b)", AccountOwnership.PRIMARY, BigDecimal.ONE));
        assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class, () -> LegacyDetailedStateHistoryFixture.capture(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
        assertSame(accepted, controller.getAcceptedProjectionSnapshot());
    }

    @Test void alternateBeneficiaryFactsAndElectionsCannotBeSilentlyDiscarded() throws Exception {
        var input = CompleteProjectionSnapshot.freeze(SpousalBeneficiary401kRmdExecutionTest.fixture("246000"));
        var mapper = new ObjectMapper();
        for (var field : Map.of("beneficiaryRelationship", "CHILD", "beneficiaryTrust", "TRUST",
                "beneficiaryMethod", "TEN_YEAR", "spouseAsEmployeeElection", "true", "afterTaxBasis", "100",
                "outstandingPlanLoan", "100", "designatedRothBalance", "100", "sharedEmployerPlanId", "Plan A",
                "lifeExpectancyPayoutAllowed", "false").entrySet()) {
            var doc = mapper.readTree(input);
            var account = assertInstanceOf(com.fasterxml.jackson.databind.node.ObjectNode.class,
                    doc.path("accountPortfolio").path("accounts").get(0));
            account.put(field.getKey(), field.getValue());
            assertThrows(IllegalArgumentException.class, () -> CompleteProjectionSnapshot.restoreInputs(doc.toString()), field.getKey());
        }
    }

    @ParameterizedTest
    @ValueSource(booleans = {false, true})
    void retainedDeferralKeepsNoDivisorAndNoBeneficiaryReceipt(boolean employer) throws Exception {
        var controller = controller();
        var plan = SpousalBeneficiaryIraRmdExecutionTest.select(
                SpousalIraRmdExecutionTest.fixture(DeathScenario.SPOUSE_DIES, 2034, "246000", "123000", true));
        if (employer) {
            plan.getAccountPortfolio().replaceAccount(plan.getAccountPortfolio().getAccounts().getFirst(),
                    new com.daviddunn.retirementplanner.domain.financial.Traditional401K(
                            "Original employer plan", AccountOwnership.SPOUSE, new BigDecimal("123000")));
        }
        controller.newPlan(plan);
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var accepted = controller.getAcceptedProjectionSnapshot();
        var codec = new AnalysisSnapshotCodec();
        var restored = codec.decodeDocument(codec.encodeProjectionDocument(accepted).bytes(), CompleteProjectionSnapshot.class);
        assertEquals(accepted, restored);
        var deferred = restored.restoreProjection().getYearAt(2);
        if (employer) {
            var obligation = deferred.beneficiary401kRmds().getFirst();
            assertEquals(2037, obligation.firstDistributionYear());
            assertNull(obligation.divisor());
            assertEquals(0, obligation.requiredAmount().signum());
        } else {
            assertEquals(2037, deferred.beneficiaryIraRmd().firstDistributionYear());
            assertNull(deferred.beneficiaryIraRmd().divisor());
            assertEquals(0, deferred.beneficiaryIraRmd().requiredAmount().signum());
        }
        assertTrue(deferred.getIncomeSources().stream().noneMatch(source -> source.successorRmd().isPresent()));
    }

    @Test void acceptedEmployerRolloverRestoresAcrossRolesWithIraOnlyBaseline() throws Exception {
        var controller = controller();
        var plan = SpousalIraRmdExecutionTest.fixture(DeathScenario.PRIMARY_DIES, 2034, "246000", "123000", false);
        controller.newPlan(plan);
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var iraOnly = controller.getAcceptedProjectionSnapshot();
        assertEquals(RetainedProjectionSnapshot.SPOUSAL_SUCCESSOR_ORDINARY_SCHEMA, iraOnly.annual().schemaVersion());
        assertNull(iraOnly.annual().spousal401kRollovers());
        controller.saveCurrentAsBaseline("Original IRA-only baseline");

        var changed = Spousal401kRolloverExecutionTest.fixture(DeathScenario.PRIMARY_DIES, 2034);
        var primary = controller.getCurrentPlan().getHousehold().getPrimaryPerson();
        primary.setBirthDate(changed.getHousehold().getPrimaryPerson().getBirthDate());
        primary.setIncomeSources(changed.getHousehold().getPrimaryPerson().getIncomeSources());
        controller.getCurrentPlan().getAccountPortfolio().replaceAccount(controller.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst(),
                changed.getAccountPortfolio().getAccounts().getFirst());
        controller.invalidateProjection();
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var rollover = controller.getAcceptedProjectionSnapshot();
        assertEquals(RetainedProjectionSnapshot.SPOUSAL_SUCCESSOR_ORDINARY_SCHEMA, rollover.annual().schemaVersion());
        assertTrue(rollover.provenance().contains(SpousalInheritancePlanningEvidence.SUCCESSOR_ORDINARY_POLICY));
        assertTrue(rollover.inheritancePlanningDisclosure().contains("traditional 401(k) direct rollover"));
        assertEquals(1, rollover.restoreProjection().getYearAt(2).spousal401kRollovers().size());
        assertNull(controller.prepareAnalyzerAssociation(AnalysisKind.COUPLE_EXHAUSTIVE));

        var first = directory.resolve("rollover-source.json");
        var copyPath = directory.resolve("rollover-copy.json");
        controller.saveAs(first);
        controller.save();
        controller.saveAs(copyPath);
        var copy = controller();
        copy.open(copyPath);
        copy.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        var restored = copy.getAcceptedProjectionSnapshot();
        assertEquals(rollover.id(), restored.id());
        assertEquals(rollover.annual(), restored.annual());
        var restoredYear = restored.restoreProjection().getYearAt(4);
        var receipt = restoredYear.getIncomeSources().stream().filter(s -> s.successorRmd().isPresent()).findFirst().orElseThrow();
        assertEquals(AccountType.TRADITIONAL_401K, receipt.account().orElseThrow().type());
        assertEquals(AccountOwnership.SPOUSE, receipt.owner().orElseThrow());
        assertTrue(copy.commitProjectionSwap(copy.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(iraOnly.id(), copy.getAcceptedProjectionSnapshot().id());
        assertEquals(iraOnly.provenance(), copy.getAcceptedProjectionSnapshot().provenance());
        assertEquals(iraOnly.annual(), copy.getAcceptedProjectionSnapshot().annual());
        copy.save();
        assertTrue(copy.commitProjectionSwap(copy.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(rollover.id(), copy.getAcceptedProjectionSnapshot().id());
    }

    @Test void rolloverCertificationRejectsForgedEconomicsAndKeepsLastAcceptedOnRefusal() throws Exception {
        var controller = controller();
        var plan = Spousal401kRolloverExecutionTest.fixture(DeathScenario.PRIMARY_DIES, 2034);
        controller.newPlan(plan);
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var accepted = controller.getAcceptedProjectionSnapshot();
        var annual = accepted.annual();
        var original = annual.spousal401kRollovers().getFirst();
        for (var forged : List.of(
                new RetainedProjectionSnapshot.Rollover(original.source(), original.survivor(), original.effectiveDate(),
                        original.eligibleTransferredBalance().add(BigDecimal.ONE)),
                new RetainedProjectionSnapshot.Rollover(original.source(), original.survivor(), original.effectiveDate().plusYears(1),
                        original.eligibleTransferredBalance()))) {
            var altered = new RetainedProjectionSnapshot(annual.schemaVersion(), annual.accounts(), annual.years(),
                    annual.metrics(), annual.strategy(), annual.advancedSocialSecurityPathUsed(), annual.warnings(),
                    annual.arkansas(), List.of(forged));
            var selected = controller.getCurrentPlan().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance();
            var provenance = SpousalInheritancePlanningEvidence.completed(selected, accepted.inputsDocument(), altered,
                    ConditionalBenefitExecutionSemantics.completed(plan, accepted.inputsDocument(), altered, PensionSelectionSemantics.PROVENANCE));
            var failure = assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                    () -> new CompleteProjectionSnapshot(accepted.version(), accepted.id(), accepted.owner(),
                            accepted.sourcePlanId(), accepted.acceptedAt(), accepted.inputsDocument(), accepted.inputDigest(),
                            provenance, altered, accepted.nonInvestable(), accepted.summary(), accepted.people()));
            assertEquals(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.Reason.HISTORICAL_EVIDENCE_MISMATCH,
                    failure.reason());
        }
        assertThrows(IllegalArgumentException.class, () -> new RetainedProjectionSnapshot(annual.schemaVersion(),
                annual.accounts(), annual.years(), annual.metrics(), annual.strategy(), annual.advancedSocialSecurityPathUsed(),
                annual.warnings(), annual.arkansas(), List.of(original, original)));
        controller.invalidateProjection();
        try {
            Thread.currentThread().interrupt();
            assertThrows(CancellationException.class, () -> LegacyDetailedStateHistoryFixture.capture(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
        } finally {
            Thread.interrupted();
        }
        assertSame(accepted, controller.getAcceptedProjectionSnapshot());
        controller.getCurrentPlan().getAccountPortfolio().addAccount(new com.daviddunn.retirementplanner.domain.financial.Roth401K(
                "Unsupported designated Roth", AccountOwnership.PRIMARY, BigDecimal.ONE));
        assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class, () -> LegacyDetailedStateHistoryFixture.capture(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
        assertSame(accepted, controller.getAcceptedProjectionSnapshot());
    }

    @Test void unsupportedEmployerFactsCannotBeSilentlyDroppedFromFrozenInputs() throws Exception {
        var plan = Spousal401kRolloverExecutionTest.fixture(DeathScenario.PRIMARY_DIES, 2034);
        var mapper = new ObjectMapper();
        for (var field : Map.of("beneficiaryRelationship", "CHILD", "trustBeneficiary", "TRUST",
                "directRolloverAvailable", "false", "afterTaxBasis", "100", "planLoanBalance", "100",
                "receivingAccountType", "ROTH_IRA").entrySet()) {
            var doc = mapper.readTree(CompleteProjectionSnapshot.freeze(plan));
            var source = assertInstanceOf(com.fasterxml.jackson.databind.node.ObjectNode.class,
                    doc.path("accountPortfolio").path("accounts").get(0));
            source.put(field.getKey(), field.getValue());
            assertThrows(IllegalArgumentException.class, () -> CompleteProjectionSnapshot.restoreInputs(doc.toString()), field.getKey());
        }
    }

    @Test void appliedSpousalIraEvidenceRestoresExactDebitAndBothHistoricalRoles() throws Exception {
        var controller = controller();
        var plan = SpousalIraRmdExecutionTest.fixture(DeathScenario.PRIMARY_DIES, 2034, "246000", "123000", false);
        var selected = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(selected.withEconomicAssumptions(
                selected.getEconomicAssumptions().withSpousalInheritance(null)));
        controller.newPlan(plan);
        assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                () -> LegacyDetailedStateHistoryFixture.capture(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
        // Construct the pre-D2 retained artifact using the historical generic arithmetic.
        var legacyProjection = new ProjectionEngine().project(plan);
        var inputs = CompleteProjectionSnapshot.freeze(plan);
        var owner = controller.getAnalysisSessionId();
        var summary = new com.daviddunn.retirementplanner.domain.projection.summary.ProjectionSummaryService(
                new com.daviddunn.retirementplanner.domain.projection.statistics.ProjectionStatisticsService(),
                new com.daviddunn.retirementplanner.domain.projection.summary.IncomeSummaryService())
                .summarize(plan, legacyProjection);
        var nonInvestable = new com.daviddunn.retirementplanner.domain.noninvestable.NonInvestableAssetProjectionService()
                .project(plan.getNonInvestableAssets(), legacyProjection.getStartYear(), legacyProjection.getEndYear());
        var annual = RetainedProjectionSnapshot.capture(legacyProjection);
        var provenance = ConditionalBenefitExecutionSemantics.completed(plan, inputs, annual,
                PensionSelectionSemantics.PROVENANCE + "Accepted normal projection; retained schema " + annual.schemaVersion());
        var legacy = new CompleteProjectionSnapshot(1, UUID.randomUUID(), owner, owner, java.time.Instant.now(),
                inputs, CompleteProjectionSnapshot.digest(inputs), provenance, annual,
                nonInvestable.stream().map(CompleteProjectionSnapshot.NonInvestableYear::capture).toList(),
                CompleteProjectionSnapshot.Summary.capture(summary),
                com.daviddunn.retirementplanner.domain.breakeven.BreakEvenPlanSummary.from(plan));
        plan.setBaseline(new ProjectionBaseline(legacy.restoreInputs(), java.time.LocalDateTime.now(),
                "Legacy IRA result", legacy.id()));
        plan.installProjectionComponents(Map.of(legacy.id(), legacy));
        plan.setProjectionState(new ProjectionRoleManifest(1, owner, null,
                new ProjectionRoleManifest.Reference(legacy.id(), "0".repeat(64))));
        plan.setPlanningAssumptions(selected);
        controller.invalidateProjection();
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var applied = controller.getAcceptedProjectionSnapshot();
        assertTrue(applied.spousalIraRmdApplied());
        assertTrue(applied.inheritancePlanningDisclosure().contains("applied to qualifying"));
        assertTrue(applied.provenance().contains(SpousalInheritancePlanningEvidence.SUCCESSOR_ORDINARY_POLICY));
        assertTrue(controller.currentProjectionDeterministicallyApplicable());
        assertThrows(IllegalArgumentException.class, () -> applied.annual().restoreProjection());
        assertNull(controller.prepareAnalyzerAssociation(AnalysisKind.COUPLE_EXHAUSTIVE));
        var receipt = applied.restoreProjection().getYearAt(4).getIncomeSources().stream()
                .filter(source -> source.successorRmd().isPresent()).findFirst().orElseThrow();
        assertEquals(AccountOwnership.PRIMARY, receipt.account().orElseThrow().owner());
        assertEquals(AccountOwnership.SPOUSE, receipt.owner().orElseThrow());
        assertEquals(0, new BigDecimal("15000.00").compareTo(receipt.grossAmount()));

        var first = directory.resolve("owner-ira.json");
        var second = directory.resolve("owner-ira-copy.json");
        controller.saveAs(first);
        controller.save();
        controller.saveAs(second);
        var reopened = controller();
        reopened.open(second);
        reopened.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertEquals(applied.id(), reopened.getAcceptedProjectionSnapshot().id());
        assertEquals(applied.annual(), reopened.getAcceptedProjectionSnapshot().annual());
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(legacy.id(), reopened.getAcceptedProjectionSnapshot().id());
        assertEquals(legacy.annual(), reopened.getAcceptedProjectionSnapshot().annual());
        assertEquals(legacy.inputsDocument(), reopened.getAcceptedProjectionSnapshot().inputsDocument());
        reopened.save();
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(applied.id(), reopened.getAcceptedProjectionSnapshot().id());
    }

    @Test void refusedAndCanceledSpousalIraRunsKeepAcceptedHistory() throws Exception {
        var controller = controller();
        var plan = SpousalIraRmdExecutionTest.fixture(DeathScenario.PRIMARY_DIES, 2034, "246000", "123000", false);
        controller.newPlan(plan);
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var accepted = controller.getAcceptedProjectionSnapshot();
        controller.invalidateProjection();
        try {
            Thread.currentThread().interrupt();
            assertThrows(CancellationException.class, () -> LegacyDetailedStateHistoryFixture.capture(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
        } finally {
            Thread.interrupted();
        }
        assertSame(accepted, controller.getAcceptedProjectionSnapshot());
        controller.getCurrentPlan().getAccountPortfolio().addAccount(new com.daviddunn.retirementplanner.domain.financial.Traditional401K(
                "Deceased plan", AccountOwnership.PRIMARY, new BigDecimal("10000")));
        assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                () -> LegacyDetailedStateHistoryFixture.capture(controller.getCurrentPlan(), controller.getAnalysisSessionId()));
        assertSame(accepted, controller.getAcceptedProjectionSnapshot());
    }

    @ParameterizedTest
    @ValueSource(ints = {4, 5, 6, 7, 8})
    void appliedSnapshotChecksFinancialGraphEvenWithRecomputedProvenance(int appliedSchema) throws Exception {
        var controller = controller();
        var fixture = switch (appliedSchema) {
            case 5 -> Spousal401kRolloverExecutionTest.fixture(DeathScenario.PRIMARY_DIES, 2034);
            case 6 -> SpousalBeneficiaryIraRmdExecutionTest.fixture("246000");
            case 7, 8 -> SpousalBeneficiary401kRmdExecutionTest.fixture("246000");
            default -> SpousalIraRmdExecutionTest.fixture(DeathScenario.PRIMARY_DIES, 2034, "246000", "123000", false);
        };
        if (appliedSchema == 8) {
            var date = java.time.LocalDate.of(2035, 1, 1);
            fixture.getHousehold().addExpense(new com.daviddunn.retirementplanner.domain.financial.Expense(
                    "Synthetic spending", new BigDecimal("125000"), com.daviddunn.retirementplanner.domain.financial.GrowthCategory.GENERAL,
                    date, date, com.daviddunn.retirementplanner.domain.financial.ExpenseType.ONE_TIME));
        }
        controller.newPlan(fixture);
        LegacyDetailedStateHistoryFixture.produceAndOpen(controller, directory);
        var live = controller.getAcceptedProjectionSnapshot();
        var accepted = appliedSchema == 8 ? live : retainedPriorSpousalPolicy(live, appliedSchema);
        var input = accepted.inputsDocument();
        var plan = accepted.restoreExecutionPlan();
        var selected = controller.getCurrentPlan().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance();
        var mapper = new ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
                .disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS)
                .enable(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                .setNodeFactory(com.fasterxml.jackson.databind.node.JsonNodeFactory.withExactBigDecimals(true));
        for (String alteration : List.of("receipt amount", "payee", "receipt year", "duplicate receipt", "source occurrence",
                "closing balance", "obligation", "AGI")) {
            var node = mapper.readTree(mapper.writeValueAsBytes(accepted.annual()));
            var year = (com.fasterxml.jackson.databind.node.ObjectNode) node.path("years").get(appliedSchema >= 6 ? 2 : 4);
            String marker = appliedSchema == 8 ? "successorOrdinaryTreatment" : "successorRmdTreatment";
            var receipt = year.path("sources").valueStream().filter(s -> s.has(marker)).findFirst()
                    .map(com.fasterxml.jackson.databind.node.ObjectNode.class::cast).orElseThrow();
            switch (alteration) {
                case "receipt amount" -> {
                    receipt.put("gross", new BigDecimal("15001.00"));
                    receipt.put("taxable", new BigDecimal("15001.00"));
                }
                case "payee" -> receipt.put("owner", "PRIMARY");
                case "receipt year" -> receipt.put("taxYear", 2036);
                case "duplicate receipt" -> ((com.fasterxml.jackson.databind.node.ArrayNode) year.path("sources")).add(receipt.deepCopy());
                case "source occurrence" -> ((com.fasterxml.jackson.databind.node.ObjectNode) receipt.path("account")).put("account", 1);
                case "closing balance" -> ((com.fasterxml.jackson.databind.node.ObjectNode) year.path("balances").get(0))
                        .put("endingBalance", new BigDecimal("231001.00"));
                case "obligation" -> year.put("rmd", new BigDecimal("14999.00"));
                case "AGI" -> year.put("agi", new BigDecimal("15001.00"));
                default -> throw new AssertionError(alteration);
            }
            var altered = mapper.treeToValue(node, RetainedProjectionSnapshot.class);
            var stamp = SpousalInheritancePlanningEvidence.completed(selected, input, altered,
                    ConditionalBenefitExecutionSemantics.completed(plan, input, altered, PensionSelectionSemantics.PROVENANCE));
            var failure = assertThrows(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.class,
                    () -> new CompleteProjectionSnapshot(accepted.version(), accepted.id(), accepted.owner(),
                            accepted.sourcePlanId(), accepted.acceptedAt(), input, accepted.inputDigest(),
                            stamp, altered, accepted.nonInvestable(), accepted.summary(), accepted.people()), alteration);
            assertEquals(com.daviddunn.retirementplanner.domain.rmd.SpousalIraRmdUnavailable.Reason.HISTORICAL_EVIDENCE_MISMATCH,
                    failure.reason());
        }
    }

    private CompleteProjectionSnapshot retainedPriorSpousalPolicy(CompleteProjectionSnapshot live, int schema) throws Exception {
        var plan = live.restoreExecutionPlan();
        var engine = new ProjectionEngine();
        var outcome = switch (schema) {
            case 4 -> engine.projectSpousalIraRmd(plan);
            case 5 -> engine.projectSpousal401kRollover(plan);
            case 6 -> engine.projectSpousalBeneficiaryIraRmd(plan);
            case 7 -> engine.projectSpousalBeneficiary401kRmd(plan);
            default -> throw new AssertionError(schema);
        };
        var projection = assertInstanceOf(ProjectionExecutionResult.Completed.class, outcome).projection();
        var prior = switch (schema) {
            case 4 -> RetainedProjectionSnapshot.captureSpousalIraRmd(projection);
            case 5 -> RetainedProjectionSnapshot.captureSpousal401kRollover(projection);
            case 6 -> RetainedProjectionSnapshot.captureSpousalBeneficiaryIraRmd(projection);
            case 7 -> RetainedProjectionSnapshot.captureSpousalBeneficiary401kRmd(projection);
            default -> throw new AssertionError(schema);
        };
        var inputs = live.inputsDocument();
        var provenance = SpousalInheritancePlanningEvidence.completed(
                plan.getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance(), inputs, prior,
                ConditionalBenefitExecutionSemantics.completed(plan, inputs, prior, PensionSelectionSemantics.PROVENANCE));
        var snapshot = new CompleteProjectionSnapshot(live.version(), live.id(), live.owner(), live.sourcePlanId(),
                live.acceptedAt(), inputs, live.inputDigest(), provenance, prior, live.nonInvestable(), live.summary(), live.people());
        var codec = new AnalysisSnapshotCodec();
        var restored = codec.decodeDocument(codec.encodeProjectionDocument(snapshot).bytes(), CompleteProjectionSnapshot.class);
        assertEquals(snapshot, restored);
        assertFalse(restored.calculationSemanticsCurrent());
        assertTrue(restored.restoreProjection().getYears().stream().flatMap(year -> year.getIncomeSources().stream())
                .noneMatch(source -> source.successorOrdinary().isPresent()));
        return restored;
    }

    @Test void pendingInheritanceChoiceKeepsLegacyLedgerAndRoundTripsThroughBothRoles() throws Exception {
        var c = controller();
        c.getCurrentProjection();
        var legacy = c.getAcceptedProjectionSnapshot();
        assertTrue(legacy.inheritancePlanningDisclosure().isEmpty());
        assertFalse(legacy.inputsDocument().contains("spousalInheritance"));
        var fingerprints = new AnalysisFingerprintService();
        var analysisInputs = AnalysisFingerprintService.Inputs.none();
        var legacyFingerprint = fingerprints.fingerprint(AnalysisKind.COUPLE_EXHAUSTIVE, c.getCurrentPlan(), analysisInputs);
        c.saveCurrentAsBaseline("Legacy inputs");
        var plan = c.getCurrentPlan();
        var assumptions = plan.getPlanningAssumptions();
        var owner = new SpousalInheritanceAssumption(SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER);
        var beneficiary = new SpousalInheritanceAssumption(SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY);
        plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(
                assumptions.getEconomicAssumptions().withSpousalInheritance(owner)));
        assertNotEquals(legacyFingerprint, fingerprints.fingerprint(AnalysisKind.COUPLE_EXHAUSTIVE, plan, analysisInputs));
        assertFalse(c.currentProjectionDeterministicallyApplicable());
        c.invalidateProjection();
        c.getCurrentProjection();
        var pending = c.getAcceptedProjectionSnapshot();
        assertEquals(legacy.annual(), pending.annual());
        assertNotEquals(legacy.inputDigest(), pending.inputDigest());
        assertTrue(pending.inheritancePlanningDisclosure().contains("SPOUSE AS OWNER"));
        assertTrue(pending.inheritancePlanningDisclosure().contains("legacy"));
        assertTrue(pending.provenance().contains("spousal-inheritance-planning=v1/"));
        assertTrue(c.currentProjectionDeterministicallyApplicable());

        var first = directory.resolve("inheritance.json");
        var second = directory.resolve("inheritance-copy.json");
        c.saveAs(first);
        c.save();
        c.saveAs(second);
        var copy = controller();
        set(copy, "projectionEngine", throwing());
        copy.open(second);
        copy.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertEquals(owner, copy.getCurrentPlan().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance());
        assertEquals(pending.id(), copy.getAcceptedProjectionSnapshot().id());
        assertEquals(pending.inputDigest(), copy.getAcceptedProjectionSnapshot().inputDigest());
        assertEquals(pending.provenance(), copy.getAcceptedProjectionSnapshot().provenance());
        assertTrue(copy.commitProjectionSwap(copy.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(legacy.id(), copy.getAcceptedProjectionSnapshot().id());
        assertEquals(legacy.inputsDocument(), copy.getAcceptedProjectionSnapshot().inputsDocument());
        assertEquals(legacy.provenance(), copy.getAcceptedProjectionSnapshot().provenance());
        assertNull(copy.getCurrentPlan().getPlanningAssumptions().getEconomicAssumptions().getSpousalInheritance());
        copy.save();
        assertTrue(copy.commitProjectionSwap(copy.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(pending.id(), copy.getAcceptedProjectionSnapshot().id());

        copy.getCurrentPlan().setPlanningAssumptions(assumptions.withEconomicAssumptions(
                assumptions.getEconomicAssumptions().withSpousalInheritance(beneficiary)));
        copy.markModified();
        assertFalse(copy.currentProjectionDeterministicallyApplicable());
        copy.save();
        assertEquals(beneficiary, new JsonRetirementPlanRepository().load(second).getPlanningAssumptions()
                .getEconomicAssumptions().getSpousalInheritance());
        assertEquals(pending.id(), copy.getAcceptedProjectionSnapshot().id());
        assertTrue(copy.getAcceptedProjectionSnapshot().inheritancePlanningDisclosure().contains("SPOUSE AS OWNER"));
    }

    @Test void pendingChoiceRequiresMatchingVersionedHistoryEvidence() throws Exception {
        var c = controller();
        var plan = c.getCurrentPlan();
        var assumptions = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(assumptions.getEconomicAssumptions()
                .withSpousalInheritance(new SpousalInheritanceAssumption(SpousalInheritanceAssumption.Treatment.SPOUSE_AS_BENEFICIARY))));
        c.getCurrentProjection();
        var original = c.getAcceptedProjectionSnapshot();
        for (var bad : List.of(PensionSelectionSemantics.PROVENANCE,
                original.provenance().replace("planning=v1", "planning=v2"),
                original.provenance().replace("SPOUSE_AS_BENEFICIARY", "SPOUSE_AS_OWNER"))) {
            assertThrows(IllegalArgumentException.class, () -> new CompleteProjectionSnapshot(original.version(), original.id(),
                    original.owner(), original.sourcePlanId(), original.acceptedAt(), original.inputsDocument(), original.inputDigest(),
                    bad, original.annual(), original.nonInvestable(), original.summary(), original.people()));
        }
    }

    @Test void arkansasAcceptanceKeepsItsExistingCalculationPolicyAlongsidePendingSelection() {
        var plan = com.daviddunn.retirementplanner.domain.projection.ArkansasLifePrincipalProjectionTest.fixture(
                java.time.LocalDate.of(2026, 1, 1), 2, DeathScenario.BOTH_SURVIVE, 0, "0");
        var projection = com.daviddunn.retirementplanner.domain.projection.ArkansasLifePrincipalProjectionTest.run(plan);
        var owner = UUID.randomUUID();
        var legacy = CompleteProjectionSnapshot.captureArkansas(owner, plan, projection, java.time.Instant.EPOCH);
        var assumptions = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(assumptions.withEconomicAssumptions(assumptions.getEconomicAssumptions()
                .withSpousalInheritance(new SpousalInheritanceAssumption(SpousalInheritanceAssumption.Treatment.SPOUSE_AS_OWNER))));
        var selected = CompleteProjectionSnapshot.captureArkansas(owner, plan,
                com.daviddunn.retirementplanner.domain.projection.ArkansasLifePrincipalProjectionTest.run(plan), java.time.Instant.EPOCH);
        assertEquals(legacy.annual(), selected.annual());
        assertTrue(selected.arkansasHistory());
        assertTrue(selected.calculationSemanticsCurrent());
        assertTrue(selected.inheritancePlanningDisclosure().contains("SPOUSE AS OWNER"));
    }

    @Test void genuineArkansasHistoryKeepsItsResultsAndAnalyzerThroughSaveAsAndRepeatedSwaps() throws Exception {
        var controller = controller();
        var plan = com.daviddunn.retirementplanner.domain.projection.ArkansasProjectionIntegrationTest.single(
                java.time.LocalDate.of(1965, 7, 1), java.time.LocalDate.of(2026, 1, 1), 2,
                WithdrawalStrategyType.TAXABLE_FIRST, "1000000");
        plan.getAccountPortfolio().addAccount(new com.daviddunn.retirementplanner.domain.financial.CheckingAccount(
                "Tax reserve", AccountOwnership.PRIMARY, new BigDecimal("50000")));
        controller.newPlan(plan);
        var owner = controller.getAnalysisSessionId();
        plan.assignPlanId(owner);
        var start = plan.getPlanningAssumptions().getProjectionStartDate();
        var pension = new Pension("Original employer pension", AccountOwnership.PRIMARY, start, null,
                new BigDecimal("4500"), BigDecimal.ZERO);
        plan.getHousehold().getPrimaryPerson().addIncomeSource(pension);
        var engine = com.daviddunn.retirementplanner.domain.projection.ArkansasProjectionIntegrationTest.validationEngine();
        var baselineEngine = com.daviddunn.retirementplanner.domain.projection.ArkansasProjectionIntegrationTest.confirmedPensionEngine();
        var baseline = CompleteProjectionSnapshot.captureArkansas(owner, plan, baselineEngine.project(plan), java.time.Instant.now());
        pension.setSourceOrigin(RetirementIncomeSourceOrigin.EMPLOYER_RETIREMENT_PLAN);
        pension.setPlanClassification(com.daviddunn.retirementplanner.domain.income.PensionPlanClassification.DEFINED_BENEFIT_414J);
        var projection = engine.project(plan);
        var current = CompleteProjectionSnapshot.captureArkansas(owner, plan, projection, java.time.Instant.now());
        var started = java.time.Instant.parse("2026-01-01T00:00:00Z");
        var completed = started.plusSeconds(1);
        var settings = new com.daviddunn.retirementplanner.app.montecarlo.MonteCarloSettings(2, 19L, BigDecimal.ZERO, BigDecimal.ZERO);
        var people = current.people();
        var display = new com.daviddunn.retirementplanner.app.montecarlo.MonteCarloSnapshot.Display(
                people, "Primary", null, List.of(),
                new com.daviddunn.retirementplanner.app.montecarlo.MonteCarloSnapshot.Chart(List.of(), List.of(), List.of(), List.of()),
                projection.getStartYear(), projection.getEndYear(), false, 0, "Bounded Arkansas test.");
        var captured = ArkansasAnalysisProvenance.capture(engine, AnalysisKind.INDIVIDUAL_MONTE_CARLO_FIXED, List.of(current), () -> {
            var analyzed = new com.daviddunn.retirementplanner.app.montecarlo.MonteCarloAnalyzer(engine)
                    .analyze(plan, settings, projection, index -> ProjectionEconomicPath.constant(index == 0
                            ? new BigDecimal(".04") : new BigDecimal("-.02")));
            return com.daviddunn.retirementplanner.app.montecarlo.MonteCarloSnapshotMapping.fixed(analyzed, plan,
                    display, started, completed, "a".repeat(64));
        });
        var payload = (com.daviddunn.retirementplanner.app.montecarlo.MonteCarloSnapshot) captured.payload();
        var fingerprints = new com.daviddunn.retirementplanner.app.montecarlo.MonteCarloFingerprintService().storedFingerprint(payload);
        var completion = new AcceptedAnalysisCompletion(owner, directory.resolve("arkansas-original.json"), payload.kind(),
                UUID.randomUUID(), completed, fingerprints.fingerprint(), fingerprints.contextFingerprint(),
                AnalysisVersions.calculatedAlgorithms(payload.kind(), payload), AnalysisVersions.references(payload.kind()),
                payload, new SnapshotContext("Single", display.primaryName(), null, started, List.of(), List.of(), List.of(), Map.of()))
                .withArkansasExecution(captured);
        var zeroHash = "0".repeat(64);
        var association = new AnalyzerAssociation(1, owner, current.id(), current.inputDigest(), completion.kind(),
                completion.runId(), completion.inputFingerprint(), completion.contextFingerprint(), zeroHash, zeroHash, completed);
        plan.setBaseline(new ProjectionBaseline(baseline.restoreInputs(), java.time.LocalDateTime.now(), "Legacy origin", baseline.id()));
        plan.installProjectionComponents(Map.of(current.id(), current, baseline.id(), baseline));
        plan.installPendingAnalyzerAssociations(Map.of(completion.runId(), completion));
        plan.setProjectionState(new ProjectionRoleManifest(2, owner, new ProjectionRoleManifest.Reference(current.id(), zeroHash),
                new ProjectionRoleManifest.Reference(baseline.id(), zeroHash), List.of(association), List.of()));

        var before = System.nanoTime();
        controller.saveAs(directory.resolve("arkansas-original.json"));
        long saveMillis = (System.nanoTime() - before) / 1_000_000;
        var reopened = controller();
        set(reopened, "projectionEngine", throwing());
        before = System.nanoTime();
        reopened.open(controller.getCurrentFile());
        reopened.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        long reloadMillis = (System.nanoTime() - before) / 1_000_000;
        assertEquals(current.annual(), reopened.getAcceptedProjectionSnapshot().annual());
        assertFalse(reopened.currentProjectionDeterministicallyApplicable());
        assertNull(reopened.prepareAnalyzerAssociation(completion.kind()));
        var restored = reopened.loadAssociatedAnalyzer(reopened.getAnalyzerAssociations(current.id()).getFirst()).toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertEquals(current.id(), restored.arkansasExecution().dependencies().getFirst().projectionId());
        assertEquals(StateTaxJurisdiction.AR, restored.arkansasExecution().jurisdiction());
        assertEquals(19, ((com.daviddunn.retirementplanner.app.montecarlo.MonteCarloSnapshot) restored.payload()).settings().seed());
        assertEquals(payload, restored.payload());
        assertEquals(AnalysisCompatibilityPolicy.State.OUTDATED, new AnalysisCompatibilityPolicy().assess(
                restored, fingerprints, restored.algorithms(), restored.references()).state());
        assertEquals(AnalysisCompatibilityPolicy.State.CURRENT, new AnalysisCompatibilityPolicy().assessArkansas(
                restored, fingerprints, restored.algorithms(), restored.references(), ArkansasValidationTax.reviewedVersions()).state());
        assertThrows(IllegalArgumentException.class, () -> restored.arkansasExecution().validateAssociation(baseline.id(), baseline.inputDigest()));
        var codec = new AnalysisSnapshotCodec();
        System.out.println("Arkansas two-year lifecycle saveMs=" + saveMillis + ", reloadMs=" + reloadMillis
                + ", analysisBytes=" + codec.raw(restored).length + ", analysisGzipBytes=" + codec.encode(restored).length);

        for (var expected : List.of(baseline, current, baseline)) {
            assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
            assertEquals(expected.id(), reopened.getAcceptedProjectionSnapshot().id());
            assertEquals(expected.annual(), reopened.getAcceptedProjectionSnapshot().annual());
            assertEquals(expected == current ? AnalysisResultFreshness.Association.CURRENT_PROJECTION
                    : AnalysisResultFreshness.Association.HISTORICAL_PROJECTION, reopened.analysisAssociation(restored));
            reopened.save();
        }
        reopened.saveAs(directory.resolve("arkansas-copy.json"));
        var copied = controller();
        set(copied, "projectionEngine", throwing());
        copied.open(reopened.getCurrentFile());
        copied.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertNotEquals(owner, copied.getAnalysisSessionId());
        assertEquals(baseline.id(), copied.getAcceptedProjectionSnapshot().id());
        assertEquals(current.id(), copied.getCurrentPlan().getProjectionState().baseline().id());
        var rebound = copied.loadAssociatedAnalyzer(copied.getAnalyzerAssociations(current.id()).getFirst())
                .toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertEquals(restored.arkansasExecution(), rebound.arkansasExecution());
        assertEquals(copied.getAnalysisSessionId(), rebound.planId());
        assertEquals(restored.payloadDigest(), rebound.payloadDigest());

        assertTrue(copied.commitProjectionSwap(copied.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        var frozenCsv = directory.resolve("arkansas-history.csv");
        var exporter = new com.daviddunn.retirementplanner.app.export.ProjectionCsvExporter();
        exporter.export(copied.peekCurrentProjection(), List.of(), frozenCsv);
        var originalCsv = Files.readString(frozenCsv);
        assertTrue(originalCsv.contains("Arkansas retained history"));
        var changed = (Pension) copied.getCurrentPlan().getHousehold().getPrimaryPerson().getIncomeSources().getFirst();
        changed.setSourceOrigin(RetirementIncomeSourceOrigin.UNKNOWN);
        assertFalse(copied.currentProjectionInputsMatch());
        assertEquals(AnalysisResultFreshness.Association.INPUTS_EDITED, copied.analysisAssociation(rebound));
        exporter.export(copied.getAcceptedProjectionSnapshot().annual().restoreProjection(), List.of(), frozenCsv);
        assertEquals(originalCsv, Files.readString(frozenCsv));
        var scenario = new com.daviddunn.retirementplanner.app.socialsecurity.RetirementPlanScenarioCopyService()
                .copyAsScenario(copied.getCurrentPlan());
        assertNotEquals(copied.getCurrentPlan().getPlanId(), scenario.getPlanId());
        assertNull(scenario.getProjectionState());
        assertNull(scenario.getBaseline().getProjectionSnapshotId());
        assertTrue(scenario.getAssociatedAnalyzerResults().isEmpty());
    }

    @Test void pensionOriginChangesOnlyFrozenInputsAndSurvivesSaveAsScenarioAndRoleSwaps() throws Exception {
        var c = controller();
        var plan = c.getCurrentPlan();
        var person = plan.getHousehold().getPrimaryPerson();
        var start = plan.getPlanningAssumptions().getProjectionStartDate();
        var pension = new Pension("Origin fixture", AccountOwnership.PRIMARY, start, null,
                new BigDecimal("1000"), BigDecimal.ZERO);
        person.addIncomeSource(pension);
        c.invalidateProjection();
        c.getCurrentProjection();
        var legacy = c.getAcceptedProjectionSnapshot();
        assertFalse(legacy.inputsDocument().contains("sourceOrigin"));
        assertEquals(legacy.inputDigest(), CompleteProjectionSnapshot.digest(
                CompleteProjectionSnapshot.freeze(legacy.restoreInputs())));
        assertEquals(RetirementIncomeSourceOrigin.UNKNOWN, pensionOrigin(legacy.restoreInputs().getHousehold()));
        var fingerprints = new AnalysisFingerprintService();
        var inputs = AnalysisFingerprintService.Inputs.none();
        var legacyFingerprint = fingerprints.fingerprint(AnalysisKind.COUPLE_EXHAUSTIVE, plan, inputs);
        var socialInputs = new AnalysisFingerprintService.Inputs(BigDecimal.ONE, BigDecimal.ONE, start, start,
                BigDecimal.ZERO, null, null, List.of(), List.of(), null);
        var socialFingerprint = fingerprints.fingerprint(AnalysisKind.COUPLE_SOCIAL_SECURITY, plan, socialInputs);
        c.saveCurrentAsBaseline("Original pension origin");

        var classified = new Pension(pension.getName(), pension.getOwnership(), start, null,
                pension.getMonthlyBenefit(), pension.getAnnualColaRate());
        classified.setSourceOrigin(RetirementIncomeSourceOrigin.EMPLOYER_RETIREMENT_PLAN);
        person.setIncomeSources(person.getIncomeSources().stream().map(s -> s == pension ? classified : s).toList());
        c.markModified();
        c.invalidateProjection();
        c.getCurrentProjection();
        var updated = c.getAcceptedProjectionSnapshot();
        assertNotEquals(legacy.inputDigest(), updated.inputDigest());
        assertNotEquals(legacyFingerprint, fingerprints.fingerprint(AnalysisKind.COUPLE_EXHAUSTIVE, plan, inputs));
        assertEquals(socialFingerprint, fingerprints.fingerprint(AnalysisKind.COUPLE_SOCIAL_SECURITY, plan, socialInputs));
        assertEquals(legacy.annual(), updated.annual(), "Accepted-state annual serialization is independent of source origin.");
        assertEquals(RetirementIncomeSourceOrigin.EMPLOYER_RETIREMENT_PLAN, pensionOrigin(
                new com.daviddunn.retirementplanner.app.socialsecurity.RetirementPlanScenarioCopyService().copy(plan).getHousehold()));
        c.saveAs(directory.resolve("pension-origin-original.json"));
        c.saveAs(directory.resolve("pension-origin-copy.json"));
        var reopened = controller();
        set(reopened, "projectionEngine", throwing());
        reopened.open(c.getCurrentFile());
        reopened.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertEquals(updated.id(), reopened.getAcceptedProjectionSnapshot().id());
        assertEquals(RetirementIncomeSourceOrigin.EMPLOYER_RETIREMENT_PLAN, pensionOrigin(reopened.getCurrentPlan().getHousehold()));
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(RetirementIncomeSourceOrigin.UNKNOWN, pensionOrigin(reopened.getCurrentPlan().getHousehold()));
        assertEquals(legacy.inputDigest(), reopened.getAcceptedProjectionSnapshot().inputDigest());
        reopened.save();
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(RetirementIncomeSourceOrigin.EMPLOYER_RETIREMENT_PLAN, pensionOrigin(reopened.getCurrentPlan().getHousehold()));
    }

    private static RetirementIncomeSourceOrigin pensionOrigin(Household household) {
        return household.getPrimaryPerson().getIncomeSources().stream().filter(Pension.class::isInstance)
                .map(Pension.class::cast).filter(pension -> "Origin fixture".equals(pension.getName()))
                .findFirst().orElseThrow().getSourceOrigin();
    }

    private com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition enabledBenefit(String amount) {
        var f = com.daviddunn.retirementplanner.domain.benefit.BenefitFixtures.monthly();
        f = com.daviddunn.retirementplanner.domain.benefit.BenefitFixtures.change(f,"grossAmount",new BigDecimal(amount));
        return com.daviddunn.retirementplanner.domain.benefit.BenefitFixtures.change(f,"trigger",
                new com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.Trigger(
                        com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitDefinition.TriggerType.FIXED_DATE,
                        java.time.LocalDate.of(2026,1,1),null,null));
    }

    @Test void enabledDeterministicCapabilitiesSurviveSaveAsRestartAndBothSwapDirections() throws Exception {
        var c = controller(); var first = enabledBenefit("2500");
        c.getCurrentPlan().setConditionalBenefits(List.of(first)); c.markModified(); c.invalidateProjection(); c.getCurrentProjection();
        var baseline = c.getAcceptedProjectionSnapshot();
        assertTrue(baseline.provenance().startsWith(ConditionalBenefitExecutionSemantics.KEY));
        assertTrue(baseline.calculationSemanticsCurrent()); assertTrue(c.currentProjectionDeterministicallyApplicable());
        for (var kind : AnalysisKind.values()) if (kind.shape()==AnalysisKind.Shape.COUPLE) {
            assertNotNull(c.prepareAnalyzerAssociation(kind,"a".repeat(64)),"Verified B3 family may capture admission: "+kind);
        }
        c.saveCurrentAsBaseline("Original conditional stream");
        var second = enabledBenefit("4000");
        c.getCurrentPlan().setConditionalBenefits(List.of(second)); c.markModified(); c.invalidateProjection(); c.getCurrentProjection();
        var current = c.getAcceptedProjectionSnapshot(); assertNotEquals(baseline.inputDigest(),current.inputDigest());
        c.saveAs(directory.resolve("enabled-benefits.json")); c.save();
        c.saveAs(directory.resolve("enabled-benefits-copy.json"));
        var copy = controller(); set(copy,"projectionEngine",throwing()); copy.open(c.getCurrentFile());
        copy.getProjectionRestoration().toCompletableFuture().get(15,TimeUnit.SECONDS);
        assertEquals(current.id(),copy.getAcceptedProjectionSnapshot().id()); assertTrue(copy.currentProjectionDeterministicallyApplicable());
        assertEquals(current.annual(),copy.getAcceptedProjectionSnapshot().annual());
        assertEquals(second,copy.getCurrentPlan().getConditionalBenefits().getFirst());
        var swap = copy.prepareProjectionSwap().toCompletableFuture().get(15,TimeUnit.SECONDS); assertTrue(copy.commitProjectionSwap(swap));
        assertEquals(first,copy.getCurrentPlan().getConditionalBenefits().getFirst());
        assertEquals(baseline.annual(),copy.getAcceptedProjectionSnapshot().annual()); assertTrue(copy.currentProjectionDeterministicallyApplicable());
        copy.save(); swap = copy.prepareProjectionSwap().toCompletableFuture().get(15,TimeUnit.SECONDS); assertTrue(copy.commitProjectionSwap(swap));
        assertEquals(second,copy.getCurrentPlan().getConditionalBenefits().getFirst()); assertEquals(current.inputDigest(),copy.getAcceptedProjectionSnapshot().inputDigest());
        assertTrue(copy.currentProjectionDeterministicallyApplicable()); copy.save();
    }

    @Test void explicitCapabilitiesAreBoundToOriginalInputsAndAnnualEvidenceAndCannotMasqueradeAsLegacy() throws Exception {
        var c = controller(); c.getCurrentPlan().setConditionalBenefits(List.of(enabledBenefit("2500"))); c.invalidateProjection(); c.getCurrentProjection();
        var original = c.getAcceptedProjectionSnapshot();
        for (var provenance : List.of(original.provenance().replace("deterministic-annual-v1","unknown-model"),
                PensionSelectionSemantics.PROVENANCE,original.provenance().replace("binding=","binding=f"))) {
            assertThrows(IllegalArgumentException.class,()->new CompleteProjectionSnapshot(original.version(),original.id(),original.owner(),original.sourcePlanId(),original.acceptedAt(),
                    original.inputsDocument(),original.inputDigest(),provenance,original.annual(),original.nonInvestable(),original.summary(),original.people()));
        }
        c.getCurrentPlan().setConditionalBenefits(List.of(enabledBenefit("4000")));
        var altered = CompleteProjectionSnapshot.freeze(c.getCurrentPlan());
        assertThrows(IllegalArgumentException.class,()->new CompleteProjectionSnapshot(original.version(),original.id(),original.owner(),original.sourcePlanId(),original.acceptedAt(),
                altered,CompleteProjectionSnapshot.digest(altered),original.provenance(),original.annual(),original.nonInvestable(),original.summary(),original.people()));
        assertEquals("2500",original.restoreInputs().getConditionalBenefits().getFirst().grossAmount().toPlainString());
    }

    @Test void anEngineThatIgnoresApplicablePaymentsCannotReplacePreviousAcceptedHistory() throws Exception {
        var c = controller(); var prior = c.getCurrentProjection(); var original = c.getAcceptedProjectionSnapshot();
        c.getCurrentPlan().setConditionalBenefits(List.of(enabledBenefit("2500"))); c.markModified(); c.invalidateProjection();
        set(c,"projectionEngine",new ProjectionEngine() {
            @Override public ProjectionExecutionResult projectWithOutcome(RetirementPlan plan) { return new ProjectionExecutionResult.Completed(prior.getYears()); }
        });
        var failure = assertThrows(IllegalArgumentException.class,c::getCurrentProjection);
        assertTrue(failure.getMessage().contains("every applicable conditional benefit"));
        assertEquals(original.id(),c.getAcceptedProjectionSnapshot().id()); assertEquals(original.annual(),c.getAcceptedProjectionSnapshot().annual());
        c.saveAs(directory.resolve("failed-completion-preserved.json"));
        assertEquals(original.annual(),c.getAcceptedProjectionSnapshot().annual());
    }

    @Test void retainedIncomeKnownOptionalExtensionPreservesExactLegacyDecimalsAndStrictOriginalFields() throws Exception {
        var mapper = new com.fasterxml.jackson.databind.ObjectMapper().registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule())
                .enable(com.fasterxml.jackson.databind.DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES);
        var legacy = new RetainedProjectionSnapshot.Income(com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Kind.INTEREST,
                com.daviddunn.retirementplanner.domain.income.IncomeSourceAttribution.Purpose.INCOME,null,null,null,"Exact legacy amount",
                new BigDecimal("123456789.123456789012300"),new BigDecimal("123456789.123456789012300"),2026,null);
        var wire = mapper.writeValueAsBytes(legacy); assertFalse(new String(wire,java.nio.charset.StandardCharsets.UTF_8).contains("conditionalBenefit"));
        assertEquals(legacy,mapper.readValue(wire,RetainedProjectionSnapshot.Income.class));
        var node = (com.fasterxml.jackson.databind.node.ObjectNode)mapper.readTree(wire); node.remove("kind");
        assertThrows(Exception.class,()->mapper.treeToValue(node,RetainedProjectionSnapshot.Income.class));
        node.put("kind","INTEREST"); node.put("unexpected",true);
        assertThrows(Exception.class,()->mapper.treeToValue(node,RetainedProjectionSnapshot.Income.class));
    }

    @Test void isolatedFundingSurplusRetainsItsOriginalResultThroughSaveAsAndBothSwaps() throws Exception {
        var c = controller();
        c.getCurrentProjection();
        var original = c.getAcceptedProjectionSnapshot();
        var projection = com.daviddunn.retirementplanner.domain.tax.ArkansasAccountFundingTest.accountingFixture();
        var expected = RetainedProjectionSnapshot.capture(projection);
        var ending = projection.getFinalInvestableAssets();
        var isolated = new CompleteProjectionSnapshot(1, UUID.randomUUID(), original.owner(), original.sourcePlanId(),
                original.acceptedAt(), original.inputsDocument(), original.inputDigest(), "Nonproduction Arkansas cash fixture",
                expected, List.of(new CompleteProjectionSnapshot.NonInvestableYear(2026, List.of(), BigDecimal.ZERO)),
                new CompleteProjectionSnapshot.Summary(ending, ending, BigDecimal.ZERO, BigDecimal.ZERO,
                        BigDecimal.ZERO, BigDecimal.ZERO), original.people());
        var codec = new AnalysisSnapshotCodec();
        var originalBytes = codec.encodeProjectionDocument(original).bytes();
        var oldRoundTrip = codec.decodeDocument(originalBytes, CompleteProjectionSnapshot.class);
        assertArrayEquals(originalBytes, codec.encodeProjectionDocument(oldRoundTrip).bytes());
        var plan = c.getCurrentPlan();
        plan.setBaseline(new ProjectionBaseline(isolated.restoreInputs(), java.time.LocalDateTime.now(), "Isolated surplus", isolated.id()));
        plan.installProjectionComponents(Map.of(original.id(), original, isolated.id(), isolated));
        plan.setProjectionState(new ProjectionRoleManifest(1, original.owner(),
                new ProjectionRoleManifest.Reference(original.id(), "0".repeat(64)),
                new ProjectionRoleManifest.Reference(isolated.id(), "0".repeat(64))));
        set(c, "projectionEngine", throwing());
        c.saveAs(directory.resolve("surplus-original.json"));
        c.saveAs(directory.resolve("surplus-copy.json"));
        var restored = controller();
        set(restored, "projectionEngine", throwing());
        restored.open(c.getCurrentFile());
        restored.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertEquals(original.annual(), restored.getAcceptedProjectionSnapshot().annual());
        assertTrue(restored.commitProjectionSwap(restored.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(isolated.id(), restored.getAcceptedProjectionSnapshot().id());
        assertEquals(expected, restored.getAcceptedProjectionSnapshot().annual());
        assertEquals(0, new BigDecimal("1.34").compareTo(restored.getAcceptedProjectionSnapshot().annual()
                .restoreProjection().getFirstYear().getRetainedFromTaxFundingSurplus()));
        restored.save();
        assertTrue(restored.commitProjectionSwap(restored.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(original.id(), restored.getAcceptedProjectionSnapshot().id());
        assertEquals(original.annual(), restored.getAcceptedProjectionSnapshot().annual());
        restored.save();
    }

    @Test void benefitBearingPlanSaveAsSaveAndRestartNeverExecuteOrLoseStoredDefinitions() throws Exception {
        var c = controller();
        var benefit = com.daviddunn.retirementplanner.domain.benefit.BenefitFixtures.monthly();
        c.getCurrentPlan().setConditionalBenefits(List.of(benefit));
        c.markModified();
        set(c, "projectionEngine", throwing());
        var first = directory.resolve("stored-benefits.json");
        c.saveAs(first); c.save();
        var owner = c.getCurrentPlan().getPlanId();
        var second = directory.resolve("stored-benefits-copy.json");
        c.saveAs(second);
        assertNotEquals(owner, c.getCurrentPlan().getPlanId());
        assertEquals(List.of(benefit), new JsonRetirementPlanRepository().load(first).getConditionalBenefits());
        assertEquals(List.of(benefit), new JsonRetirementPlanRepository().load(second).getConditionalBenefits());
        var copy = controller(); set(copy, "projectionEngine", throwing()); copy.open(second);
        copy.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertEquals(List.of(benefit), copy.getCurrentPlan().getConditionalBenefits());
        assertTrue(copy.getProjectionSnapshotNotice().contains("deterministic projection"));
        copy.save();
        assertEquals(List.of(benefit), new JsonRetirementPlanRepository().load(second).getConditionalBenefits());
        set(copy, "projectionEngine", new ProjectionEngine()); copy.invalidateProjection();
        assertNotNull(copy.getCurrentProjection());
        assertTrue(copy.getAcceptedProjectionSnapshot().calculationSemanticsCurrent());
        assertEquals(List.of(benefit),copy.getAcceptedProjectionSnapshot().restoreInputs().getConditionalBenefits());
    }

    @Test void benefitEditsPreserveOriginalHistoricalProjectionAndBaselineWithoutRecalculation() throws Exception {
        var c = controller(); c.getCurrentProjection(); c.saveCurrentAsBaseline("Before benefits");
        var original = c.getAcceptedProjectionSnapshot();
        var token = c.prepareAnalyzerAssociation(AnalysisKind.COUPLE_WEIGHTED, "a".repeat(64));
        var completion = new AcceptedAnalysisCompletion(c.getAnalysisSessionId(), c.getCurrentFile(), token.kind(), token.ticket(),
                java.time.Instant.now(), "a".repeat(64), "b".repeat(64), AnalysisVersions.algorithms(token.kind()),
                AnalysisVersions.references(token.kind()), com.daviddunn.retirementplanner.ui.socialsecurity.SnapshotFixtures.couple(),
                com.daviddunn.retirementplanner.ui.socialsecurity.SnapshotFixtures.context());
        assertTrue(c.associateAnalyzer(token, completion));
        c.saveAs(directory.resolve("original-history.json"));
        // Pending associations have placeholder digests until their first durable save.
        var originalAssociation = c.getAnalyzerAssociations(original.id()).getFirst();
        c.getCurrentPlan().setConditionalBenefits(List.of(com.daviddunn.retirementplanner.domain.benefit.BenefitFixtures.monthly()));
        c.markModified();
        assertFalse(c.currentProjectionInputsMatch());
        assertFalse(c.currentProjectionDeterministicallyApplicable());
        assertFalse(c.projectionSwapUnavailableReason().isEmpty());
        assertNull(c.prepareAnalyzerAssociation(AnalysisKind.COUPLE_EXHAUSTIVE, "a".repeat(64)));
        set(c, "projectionEngine", throwing());
        c.save(); c.saveAs(directory.resolve("edited-history.json"));
        var copy = controller(); set(copy, "projectionEngine", throwing()); copy.open(c.getCurrentFile());
        copy.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        var retained = copy.getAcceptedProjectionSnapshot();
        assertEquals(original.id(), retained.id());
        assertEquals(original.inputsDocument(), retained.inputsDocument());
        assertEquals(original.inputDigest(), retained.inputDigest());
        assertEquals(original.annual(), retained.annual());
        var restoredAssociation = copy.getAnalyzerAssociations(retained.id()).getFirst();
        assertEquals(originalAssociation.runId(), restoredAssociation.runId());
        assertEquals(originalAssociation.projectionId(), restoredAssociation.projectionId());
        assertEquals(originalAssociation.payloadDigest(), restoredAssociation.payloadDigest());
        assertEquals(originalAssociation.inputFingerprint(), restoredAssociation.inputFingerprint());
        var restoredAnalysis = copy.loadAssociatedAnalyzer(restoredAssociation).toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertEquals(completion.payload(), restoredAnalysis.payload());
        assertEquals(completion.context(), restoredAnalysis.context());
        assertEquals(completion.algorithms(), restoredAnalysis.algorithms());
        assertTrue(retained.restoreInputs().getConditionalBenefits().isEmpty());
        assertTrue(copy.getCurrentPlan().getBaseline().getSnapshot().getConditionalBenefits().isEmpty());
        assertEquals(1, copy.getCurrentPlan().getConditionalBenefits().size());
        assertFalse(copy.currentProjectionDeterministicallyApplicable());
        copy.save();
        assertEquals(original.annual(), copy.getAcceptedProjectionSnapshot().annual());
        var frozen = CompleteProjectionSnapshot.freeze(copy.getCurrentPlan());
        var unsupported = new CompleteProjectionSnapshot(retained.version(), UUID.randomUUID(), retained.owner(),
                retained.sourcePlanId(), retained.acceptedAt(), frozen, CompleteProjectionSnapshot.digest(frozen),
                PensionSelectionSemantics.PROVENANCE, retained.annual(), retained.nonInvestable(), retained.summary(), retained.people());
        assertFalse(unsupported.calculationSemanticsCurrent(), "Pension provenance cannot certify conditional-benefit execution");
    }

    @Test void syntheticNonexecutableSnapshotInputsSurviveBothSwapDirectionsWithoutBecomingCurrentCalculations() throws Exception {
        var c = controller(); c.getCurrentProjection();
        var original = c.getAcceptedProjectionSnapshot();
        var candidate = new com.daviddunn.retirementplanner.app.socialsecurity.RetirementPlanScenarioCopyService().copy(c.getCurrentPlan());
        var benefit = com.daviddunn.retirementplanner.domain.benefit.BenefitFixtures.monthly();
        candidate.setConditionalBenefits(List.of(benefit));
        var frozen = CompleteProjectionSnapshot.freeze(candidate);
        // Synthetic copy fixture, explicitly not evidence of a computed conditional-benefit result.
        var unsupported = new CompleteProjectionSnapshot(1, UUID.randomUUID(), original.owner(), original.sourcePlanId(), original.acceptedAt(),
                frozen, CompleteProjectionSnapshot.digest(frozen), "Nonexecutable domain-copy fixture", original.annual(),
                original.nonInvestable(), original.summary(), original.people());
        var plan = c.getCurrentPlan();
        plan.setBaseline(new ProjectionBaseline(unsupported.restoreInputs(), java.time.LocalDateTime.now(), "Domain-copy fixture", unsupported.id()));
        plan.installProjectionComponents(Map.of(original.id(), original, unsupported.id(), unsupported));
        plan.setProjectionState(new ProjectionRoleManifest(1, original.owner(),
                new ProjectionRoleManifest.Reference(original.id(), "0".repeat(64)),
                new ProjectionRoleManifest.Reference(unsupported.id(), "0".repeat(64))));
        set(c, "projectionEngine", throwing()); c.saveAs(directory.resolve("copy-fixture.json"));
        var prepared = c.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertTrue(c.commitProjectionSwap(prepared));
        assertEquals(List.of(benefit), c.getCurrentPlan().getConditionalBenefits());
        assertEquals(unsupported.inputDigest(), c.getAcceptedProjectionSnapshot().inputDigest());
        assertFalse(c.currentProjectionDeterministicallyApplicable());
        c.save();
        assertEquals(List.of(benefit), new JsonRetirementPlanRepository().load(c.getCurrentFile()).getConditionalBenefits());
        prepared = c.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertTrue(c.commitProjectionSwap(prepared));
        assertTrue(c.getCurrentPlan().getConditionalBenefits().isEmpty());
        assertEquals(List.of(benefit), c.getCurrentPlan().getBaseline().getSnapshot().getConditionalBenefits());
        assertEquals(original.id(), c.getAcceptedProjectionSnapshot().id());
        assertEquals(original.annual(), c.getAcceptedProjectionSnapshot().annual());
    }

    @Test void unsupportedExecutionUsesExistingAccessibleStatusWithoutALoadBlockingModal() throws Exception {
        com.daviddunn.retirementplanner.ui.wizard.NewPlanWizardTestSupport.startFx();
        var c = controller();
        c.getCurrentPlan().setConditionalBenefits(List.of(com.daviddunn.retirementplanner.domain.benefit.BenefitFixtures.monthly()));
        com.daviddunn.retirementplanner.ui.wizard.NewPlanWizardTestSupport.fx(() -> {
            var window = new com.daviddunn.retirementplanner.ui.MainWindow(c,
                    com.daviddunn.retirementplanner.application.branding.ApplicationBranding.defaults(), null, null);
            var scene = window.createScene();
            var handler = window.getClass().getDeclaredMethod("handleProjectionFailure", Exception.class);
            handler.setAccessible(true);
            handler.invoke(window, new com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitAdmission.UnsupportedExecutionException());
            var notice = (Label) scene.lookup("#projection-funding-notice");
            assertTrue(notice.isVisible()); assertTrue(notice.isManaged());
            assertTrue(notice.isWrapText()); assertTrue(notice.isFocusTraversable());
            assertEquals(com.daviddunn.retirementplanner.domain.benefit.ConditionalBenefitAdmission.MESSAGE, notice.getText());
            assertEquals(notice.getText(), notice.getAccessibleText());
        });
    }

    @Test void legacyPensionResultsRemainReadableSavableAndSwappableButNeverClaimCorrectedApplicability() throws Exception {
        var c = controller();
        var plan = c.getCurrentPlan();
        var a = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(a.getEconomicAssumptions(), a.getTaxAssumptions(),
                a.getWithdrawalAssumptions(), new DeathScenarioAssumptions(DeathScenario.PRIMARY_DIES, 2027, 67),
                a.getProjectionLengthYears(), a.getProjectionStartDate(), a.getStateTaxAssumptions()));
        plan.getHousehold().getPrimaryPerson().addIncomeSource(new com.daviddunn.retirementplanner.domain.income.Pension(
                "Synthetic survivor", AccountOwnership.PRIMARY, java.time.LocalDate.of(2026, 1, 1), null,
                BigDecimal.ZERO, BigDecimal.ZERO, new BigDecimal("2500")));
        c.getCurrentProjection();
        c.saveCurrentAsBaseline("Legacy input context");
        var fresh = c.getAcceptedProjectionSnapshot();
        assertTrue(fresh.provenance().startsWith(PensionSelectionSemantics.PROVENANCE));
        // Synthetic legacy provenance: numerical evidence is retained exactly, not reinterpreted.
        var legacy = new CompleteProjectionSnapshot(fresh.version(), fresh.id(), fresh.owner(), fresh.sourcePlanId(), fresh.acceptedAt(),
                fresh.inputsDocument(), fresh.inputDigest(), "Accepted normal projection; original build version not recorded",
                fresh.annual(), fresh.nonInvestable(), fresh.summary(), fresh.people());
        plan.installProjectionComponents(Map.of(legacy.id(), legacy));
        var file = directory.resolve("legacy-pension.json");
        c.saveAs(file);
        var copy = controller();
        set(copy, "projectionEngine", throwing());
        copy.open(file);
        copy.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        var originalAnnual = copy.getAcceptedProjectionSnapshot().annual();
        assertEquals(legacy.annual(), originalAnnual);
        assertTrue(copy.currentProjectionInputsMatch(), "Input identity remains distinct from algorithm applicability");
        assertFalse(copy.currentProjectionDeterministicallyApplicable());
        assertTrue(copy.getProjectionSnapshotNotice().contains("Historical/outdated pension-tax"));
        assertNull(copy.prepareAnalyzerAssociation(AnalysisKind.COUPLE_EXHAUSTIVE, "a".repeat(64)));
        assertThrows(IllegalStateException.class, () -> copy.saveCurrentAsBaseline("Must not relabel old semantics"));
        copy.save();
        copy.saveAs(directory.resolve("legacy-pension-copy.json"));
        assertEquals(legacy.id(), copy.getAcceptedProjectionSnapshot().id());
        assertEquals(legacy.inputDigest(), copy.getAcceptedProjectionSnapshot().inputDigest());
        assertEquals(originalAnnual, copy.getAcceptedProjectionSnapshot().annual());
        // An explicit new calculation can coexist with the immutable old baseline.
        set(copy, "projectionEngine", new ProjectionEngine());
        copy.invalidateProjection();
        copy.getCurrentProjection();
        assertTrue(copy.currentProjectionDeterministicallyApplicable());
        var correctedId = copy.getAcceptedProjectionSnapshot().id();
        assertNotEquals(legacy.id(), correctedId);
        copy.save();
        set(copy, "projectionEngine", throwing());
        var prepared = copy.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertTrue(copy.commitProjectionSwap(prepared));
        assertEquals(legacy.id(), copy.getAcceptedProjectionSnapshot().id());
        assertFalse(copy.currentProjectionDeterministicallyApplicable());
        assertEquals(originalAnnual, copy.getAcceptedProjectionSnapshot().annual());
        copy.save();
        prepared = copy.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertTrue(copy.commitProjectionSwap(prepared));
        assertEquals(correctedId, copy.getAcceptedProjectionSnapshot().id());
        assertTrue(copy.currentProjectionDeterministicallyApplicable());
    }
    @TempDir Path directory;
    final List<ApplicationController> controllers = new ArrayList<>();
    ApplicationController controller() throws Exception { return controller(new JsonRetirementPlanRepository()); }
    ApplicationController controller(JsonRetirementPlanRepository repository) throws Exception {
        var c = new ApplicationController(repository, new JsonApplicationSettingsRepository(directory.resolve("settings-" + controllers.size())),
                new AnalysisResultStore(new JsonAnalysisSnapshotRepository(directory.resolve("analysis-" + controllers.size()))));
        c.newPlan(BaselineDetailsTest.plan(true)); controllers.add(c); return c;
    }
    @AfterEach void finishWrites() throws Exception {
        for (var c : controllers) {
            c.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
            c.getSnapshotCopyCompletion().toCompletableFuture().get(15, TimeUnit.SECONDS);
            assertTrue(c.getAnalysisParameters().drain(Duration.ofSeconds(10)).complete()); c.getAnalysisParameters().shutdown();
            var drain = c.getAnalysisResults().drain(Duration.ofSeconds(10)); assertTrue(drain.safeToExit(), drain.toString());
            c.getAnalysisResults().shutdownAfterSuccessfulDrain();
        }
    }
    static ProjectionEngine throwing() {
        return new ProjectionEngine() {
            @Override public Projection project(RetirementPlan p) { throw new AssertionError("Restoration must not project"); }
            @Override public ProjectionExecutionResult projectWithOutcome(RetirementPlan p) { throw new AssertionError("Restoration must not project"); }
        };
    }

    @Test void noInflationCurrentAndBaselineRestoreExactlyWithoutEngineExecution() throws Exception {
        var c = controller();
        var household = c.getCurrentPlan().getHousehold();
        for (var expense : List.copyOf(household.getExpenses())) household.removeExpense(expense);
        household.addExpense(new com.daviddunn.retirementplanner.domain.financial.Expense("Fixed nominal spending", new BigDecimal("1234.5600"),
                com.daviddunn.retirementplanner.domain.financial.GrowthCategory.NONE));
        c.invalidateProjection();
        var original = c.getCurrentProjection();
        c.saveCurrentAsBaseline("No Inflation baseline");
        var accepted = c.getAcceptedProjectionSnapshot();
        set(c, "projectionEngine", throwing());
        var file = directory.resolve("no-inflation.json"); c.saveAs(file);
        var copy = controller(); set(copy, "projectionEngine", throwing()); copy.open(file);
        copy.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertNotNull(copy.peekCurrentProjection(), copy.getProjectionSnapshotNotice());
        assertEquals(accepted.id(), copy.getAcceptedProjectionSnapshot().id());
        assertEquals(accepted.inputsDocument(), copy.getAcceptedProjectionSnapshot().inputsDocument());
        assertEquals(accepted.inputDigest(), copy.getAcceptedProjectionSnapshot().inputDigest());
        assertEquals(accepted.chart(), copy.getAcceptedProjectionSnapshot().chart());
        compareFinancialGetters(original, copy.peekCurrentProjection());
        assertEquals(com.daviddunn.retirementplanner.domain.financial.GrowthCategory.NONE,
                copy.getCurrentPlan().getHousehold().getExpenses().getFirst().getGrowthCategory());
        assertEquals(accepted.id(), copy.getCurrentPlan().getBaseline().getProjectionSnapshotId());
        var previousOwner = copy.getCurrentPlan().getPlanId();
        copy.saveAs(directory.resolve("independent.json"));
        assertNotEquals(previousOwner, copy.getCurrentPlan().getPlanId());
        assertEquals(accepted.id(), copy.getAcceptedProjectionSnapshot().id());
        assertEquals(accepted.inputDigest(), copy.getAcceptedProjectionSnapshot().inputDigest());
    }
    static void compareFinancialGetters(Projection original, Projection restored) throws Exception {
        assertEquals(original.size(), restored.size());
        for (int i = 0; i < original.size(); i++) {
            var a = original.getYearAt(i); var b = restored.getYearAt(i);
            for (var getter : ProjectionYear.class.getMethods()) {
                if (!getter.getName().startsWith("get") || getter.getParameterCount() != 0 || !(getter.getReturnType() == BigDecimal.class || getter.getReturnType() == int.class)) continue;
                try { assertEquals(getter.invoke(a), getter.invoke(b), getter.getName()); }
                catch (java.lang.reflect.InvocationTargetException absent) {
                    assertThrows(java.lang.reflect.InvocationTargetException.class, () -> getter.invoke(b), getter.getName());
                }
            }
            assertEquals(a.getSocialSecurityResult(), b.getSocialSecurityResult());
            assertEquals(a.getEndingAccountSnapshots().size(), b.getEndingAccountSnapshots().size());
            for (int j = 0; j < a.getEndingAccountSnapshots().size(); j++) {
                var x = a.getEndingAccountSnapshots().get(j); var y = b.getEndingAccountSnapshots().get(j);
                assertEquals(x.getEndingBalance(), y.getEndingBalance());
                assertEquals(x.getAccount().getType(), y.getAccount().getType());
                assertEquals(x.getAccount().getOwnership(), y.getAccount().getOwnership());
                assertNotSame(x.getAccount(), y.getAccount());
            }
        }
    }
    @ParameterizedTest @ValueSource(booleans = {false, true})
    void exactInputsAnnualValuesSummaryAndChartSurviveFreshControllerWithoutEngine(boolean couple) throws Exception {
        var c = controller(); c.newPlan(BaselineDetailsTest.plan(couple));
        c.getCurrentPlan().addNonInvestableAsset(new NonInvestableAsset("Frozen home", new BigDecimal("123456.789000"), new BigDecimal("0.0250")));
        var projection = c.getCurrentProjection(); var accepted = c.getAcceptedProjectionSnapshot();
        assertFalse(c.isModified(), "Capturing a completed result does not dirty financial inputs");
        assertTrue(c.currentProjectionInputsMatch());
        assertEquals(new BigDecimal("1000000.0012300"), accepted.restoreInputs().getAccountPortfolio().getAccounts().getFirst().getCurrentBalance());
        assertThrows(UnsupportedOperationException.class, () -> accepted.annual().years().clear());
        accepted.restoreInputs().getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(BigDecimal.ZERO);
        assertTrue(accepted.matches(c.getCurrentPlan()));
        c.saveCurrentAsBaseline("Original");
        set(c, "projectionEngine", throwing()); // Capturing, saving and restoring cannot use an engine.
        var file = directory.resolve("original.json"); c.saveAs(file);
        var copy = controller(); set(copy, "projectionEngine", throwing()); copy.open(file);
        set(copy, "projectionSummaryService", new com.daviddunn.retirementplanner.domain.projection.summary.ProjectionSummaryService(
                new com.daviddunn.retirementplanner.domain.projection.statistics.ProjectionStatisticsService(),
                new com.daviddunn.retirementplanner.domain.projection.summary.IncomeSummaryService()) {
            @Override public com.daviddunn.retirementplanner.domain.projection.summary.ProjectionSummary summarize(RetirementPlan plan, Projection p) {
                throw new AssertionError("Restoration must not recalculate income or financial summaries");
            }
        });
        copy.getProjectionRestoration().toCompletableFuture().get(10, TimeUnit.SECONDS);
        assertNotNull(copy.peekCurrentProjection(), copy.getProjectionSnapshotNotice());
        var restored = copy.getAcceptedProjectionSnapshot();
        assertEquals(accepted.id(), restored.id()); assertEquals(accepted.acceptedAt(), restored.acceptedAt());
        assertEquals(accepted.inputsDocument(), restored.inputsDocument()); assertEquals(accepted.summary(), restored.summary());
        assertEquals(accepted.chart(), restored.chart()); assertEquals(accepted.nonInvestable(), restored.nonInvestable());
        compareFinancialGetters(projection, copy.peekCurrentProjection());
        compareFinancialGetters(projection, copy.getBaselineProjection());
        assertEquals(accepted.summary().primarySocialSecurity(), copy.getCurrentProjectionSummary().getIncomeSummary().getPrimarySocialSecurityMonthly());
        assertEquals(couple, copy.getCurrentProjectionSummary().getIncomeSummary().hasSpouse());
        assertFalse(copy.isModified()); assertTrue(copy.currentProjectionInputsMatch());
    }
    @Test void baselineCaptureRejectsStaleInputsAndRetainsOriginalThroughFailuresAndCancellation() throws Exception {
        var c = controller(); assertThrows(IllegalStateException.class, () -> c.saveCurrentAsBaseline("No result"));
        c.getCurrentProjection(); var first = c.getAcceptedProjectionSnapshot();
        set(c, "projectionEngine", throwing()); c.saveCurrentAsBaseline("Accepted");
        assertEquals(first.id(), c.getCurrentPlan().getBaseline().getProjectionSnapshotId());
        c.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("1000100"));
        assertFalse(c.currentProjectionInputsMatch());
        assertThrows(IllegalStateException.class, () -> c.saveCurrentAsBaseline("Stale"));
        assertEquals(first.id(), c.getCurrentPlan().getBaseline().getProjectionSnapshotId());
        for (RuntimeException failure : List.of(new CancellationException(), new IllegalStateException("Fatal"))) {
            c.invalidateProjection();
            set(c, "projectionEngine", new ProjectionEngine() { @Override public ProjectionExecutionResult projectWithOutcome(RetirementPlan p) { throw failure; } });
            assertThrows(failure.getClass(), c::getCurrentProjection);
            assertEquals(first.id(), c.getAcceptedProjectionSnapshot().id());
            assertNull(c.peekCurrentProjection());
        }
    }
    @Test void distinctRolesAndYearMappingReconcileWithUnchangedComparisonAndIndependentSaveAs() throws Exception {
        var c = controller(); var plan = c.getCurrentPlan();
        var a = plan.getPlanningAssumptions();
        plan.setPlanningAssumptions(new PlanningAssumptions(a.getEconomicAssumptions(), a.getTaxAssumptions(), a.getWithdrawalAssumptions(),
                a.getDeathScenarioAssumptions(), 31, java.time.LocalDate.of(2026, 1, 1), a.getStateTaxAssumptions()));
        c.getCurrentProjection(); c.saveCurrentAsBaseline("Original 2056 ending"); var baseline = c.getAcceptedProjectionSnapshot();
        plan.getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("1100000.0012300")); c.markModified(); c.invalidateProjection();
        var comparison = c.compareProjections(); var current = c.getAcceptedProjectionSnapshot();
        assertNotEquals(baseline.id(), current.id());
        var details = c.prepareBaselineDetails(c.peekCurrentProjection()); assertNotNull(details);
        var last = details.baselineChart().years().getLast(); assertEquals(2056, last.year());
        assertEquals(c.getBaselineProjection().getLastYear().getEndingInvestableAssets(), last.values().get(com.daviddunn.retirementplanner.ui.charts.ProjectionChartMetric.INVESTABLE_ASSETS));
        assertEquals(c.peekCurrentProjection().getLastYear().getEndingInvestableAssets().subtract(last.values().get(com.daviddunn.retirementplanner.ui.charts.ProjectionChartMetric.INVESTABLE_ASSETS)), comparison.getEndingInvestableAssetsChange());
        var file = directory.resolve("a.json"); c.saveAs(file); byte[] original = Files.readAllBytes(file);
        var originalOwner = c.getCurrentPlan().getPlanId(); c.saveAs(directory.resolve("b.json"));
        assertNotEquals(originalOwner, c.getCurrentPlan().getPlanId()); assertArrayEquals(original, Files.readAllBytes(file));
        assertEquals(current.id(), c.getAcceptedProjectionSnapshot().id()); assertEquals(current.owner(), c.getAcceptedProjectionSnapshot().sourcePlanId());
        assertEquals(c.getCurrentPlan().getPlanId(), c.getAcceptedProjectionSnapshot().owner().toString());
        var copy = controller(); set(copy, "projectionEngine", throwing()); copy.open(file); copy.getProjectionRestoration().toCompletableFuture().get(10, TimeUnit.SECONDS);
        assertEquals(originalOwner, copy.getAcceptedProjectionSnapshot().owner().toString());
        assertEquals(details.rows(), (copy.compareProjections() != null ? copy.prepareBaselineDetails(copy.peekCurrentProjection()) : null).rows());
    }
    @Test void legacyBaselineSuppressesRebuiltChartAndNoOriginalResultsAreInventedOnOpen() throws Exception {
        var c = controller(); c.getCurrentPlan().setBaseline(ProjectionBaselineFactory.create(c.getCurrentPlan(), "Legacy"));
        c.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("1200000"));
        c.compareProjections();
        assertNull(c.prepareBaselineDetails(c.peekCurrentProjection()).baselineChart());
        assertNull(c.getCurrentPlan().getBaseline().getProjectionSnapshotId());
        var file = directory.resolve("legacy.json"); c.saveAs(file);
        var copy = controller(); set(copy, "projectionEngine", throwing()); copy.open(file); copy.getProjectionRestoration().toCompletableFuture().get(10, TimeUnit.SECONDS);
        assertNotNull(copy.peekCurrentProjection()); assertNull(copy.getBaselineProjection());
        assertEquals("Legacy", copy.getCurrentPlan().getBaseline().getDescription());
    }
    @Test void corruptedComponentsStayUnavailableAndCannotDestroyDurableManifest() throws Exception {
        var c = controller(); c.getCurrentProjection(); c.saveCurrentAsBaseline("Original"); var file = directory.resolve("corrupt.json"); c.saveAs(file);
        byte[] planBytes = Files.readAllBytes(file);
        var ref = c.getCurrentPlan().getProjectionState().current();
        var component = directory.resolve(".retirement-planner-projections").resolve(c.getCurrentPlan().getPlanId()).resolve(ref.id() + ".json.gz");
        Files.write(component, new byte[]{1, 2, 3});
        var copy = controller(); set(copy, "projectionEngine", throwing()); copy.open(file); copy.getProjectionRestoration().toCompletableFuture().get(10, TimeUnit.SECONDS);
        assertNull(copy.getCurrentProjection()); assertTrue(copy.getProjectionSnapshotNotice().contains("unavailable"));
        assertThrows(java.io.IOException.class, copy::save); assertArrayEquals(planBytes, Files.readAllBytes(file));
    }
    @Test void metadataIsFinanciallyIsolatedAndRoleVersionsAreStrict() throws Exception {
        var plan = BaselineDetailsTest.plan(true); var service = new AnalysisFingerprintService();
        var inputs = new AnalysisFingerprintService.Inputs(BigDecimal.ONE, BigDecimal.ONE, java.time.LocalDate.of(2026, 1, 1), java.time.LocalDate.of(2026, 1, 1), BigDecimal.ZERO, null, null, List.of(), List.of(), null);
        var before = service.fingerprint(AnalysisKind.COUPLE_EXHAUSTIVE, plan, inputs);
        var mc = new com.daviddunn.retirementplanner.app.montecarlo.MonteCarloFingerprintService();
        var settings = new com.daviddunn.retirementplanner.app.montecarlo.MonteCarloSettings(100, 417,
                new BigDecimal("0.05"), new BigDecimal("0.12"));
        var monteCarloBefore = mc.assess(com.daviddunn.retirementplanner.app.montecarlo.MonteCarloFingerprintService.standalone(plan, settings, null));
        plan.setProjectionState(new ProjectionRoleManifest(1, UUID.fromString(plan.getPlanId()), null, null));
        assertEquals(before, service.fingerprint(AnalysisKind.COUPLE_EXHAUSTIVE, plan, inputs));
        assertEquals(monteCarloBefore, mc.assess(com.daviddunn.retirementplanner.app.montecarlo.MonteCarloFingerprintService.standalone(plan, settings, null)));
        assertThrows(IllegalArgumentException.class, () -> new ProjectionRoleManifest(3, UUID.randomUUID(), null, null));
        var copied = new com.daviddunn.retirementplanner.app.socialsecurity.RetirementPlanScenarioCopyService().copy(plan);
        assertNull(copied.getProjectionState());
    }
    @Test void copiedFileCannotReuseAnotherPathAndDirtyIsNotProjectionFreshness() throws Exception {
        var c = controller(); c.getCurrentProjection();
        c.markModified(); assertTrue(c.currentProjectionInputsMatch());
        var file = directory.resolve("owned.json"); c.saveAs(file); assertFalse(c.isModified());
        var account = c.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst();
        account.setCurrentBalance(account.getCurrentBalance().add(BigDecimal.ONE));
        assertFalse(c.currentProjectionInputsMatch()); assertFalse(c.isModified());
        var copied = directory.resolve("copied.json"); Files.copy(file, copied);
        var reopened = controller(); set(reopened, "projectionEngine", throwing()); reopened.open(copied);
        reopened.getProjectionRestoration().toCompletableFuture().get(10, TimeUnit.SECONDS);
        assertNull(reopened.peekCurrentProjection()); assertTrue(reopened.getProjectionSnapshotNotice().contains("unavailable"));
        assertNotNull(reopened.getCurrentPlan().getProjectionState());
    }
    @Test void savedOutdatedInputsRemainHistoricalAndBackupRecoveryRestoresOriginalResults() throws Exception {
        var c = controller();
        c.getCurrentPlan().setPlanningAssumptions(new PlanningAssumptions(new BigDecimal("0.03"),
                new BigDecimal("0.0250"), 31, java.time.LocalDate.of(2026, 1, 1)));
        c.getCurrentProjection(); c.saveCurrentAsBaseline("Original 31-year baseline");
        c.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("1150000"));
        c.invalidateProjection(); var original = c.getCurrentProjection();
        var codec = new AnalysisSnapshotCodec(); long start = System.nanoTime();
        var encoded = codec.encodeProjectionDocument(c.getAcceptedProjectionSnapshot()); long encodedAt = System.nanoTime();
        var decoded = codec.decodeDocument(encoded.bytes(), CompleteProjectionSnapshot.class); long decodedAt = System.nanoTime();
        compareFinancialGetters(original, decoded.annual().restoreProjection()); long restoredAt = System.nanoTime();
        Files.createDirectories(Path.of("target/phase12d-previews"));
        Files.writeString(Path.of("target/phase12d-previews/component-capacity.txt"),
                "Calculated fixture: years=31; accounts=" + decoded.annual().accounts().size()
                + "; rawBytes=" + encoded.rawBytes() + "; gzipBytes=" + encoded.bytes().length
                + "; encodeMs=" + (encodedAt-start)/1_000_000 + "; decodeMs=" + (decodedAt-encodedAt)/1_000_000
                + "; independentReconstructionCheckMs=" + (restoredAt-decodedAt)/1_000_000);
        var file = directory.resolve("outdated.json"); c.saveAs(file);
        c.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("1200000")); c.markModified(); c.save();
        var reopened = controller(); set(reopened, "projectionEngine", throwing()); reopened.open(file);
        reopened.getProjectionRestoration().toCompletableFuture().get(10, TimeUnit.SECONDS);
        assertFalse(reopened.currentProjectionInputsMatch()); assertTrue(reopened.getProjectionSnapshotNotice().contains("Outdated"));
        reopened.compareProjections(); assertTrue(reopened.prepareBaselineDetails(reopened.peekCurrentProjection()).status().toLowerCase().contains("outdated"));
        compareFinancialGetters(original, reopened.peekCurrentProjection());
        var backup = controller(); set(backup, "projectionEngine", throwing()); backup.openRecoveredPlan(file);
        backup.getProjectionRestoration().toCompletableFuture().get(10, TimeUnit.SECONDS);
        assertTrue(backup.isModified()); assertTrue(backup.currentProjectionInputsMatch());
        compareFinancialGetters(original, backup.peekCurrentProjection());
        backup.saveAs(directory.resolve("recovered.json"));
        assertEquals(decoded.id(), backup.getAcceptedProjectionSnapshot().id());
    }
    @Test void queuedRestorationCannotAttachToAnotherPlanOrReplaceANewAcceptedRun() throws Exception {
        var c = controller(); c.getCurrentProjection(); var file = directory.resolve("race.json"); c.saveAs(file);
        for (boolean switchPlan : new boolean[]{false, true}) {
            var entered = new CountDownLatch(1); var release = new CountDownLatch(1);
            var barrier = c.getAnalysisResults().background(() -> { entered.countDown(); assertTrue(release.await(10, TimeUnit.SECONDS)); return null; });
            assertTrue(entered.await(10, TimeUnit.SECONDS)); c.open(file); var loading = c.getProjectionRestoration();
            if (switchPlan) c.newPlan(BaselineDetailsTest.plan(false)); else c.invalidateProjection();
            var newer = c.getCurrentProjection(); var id = c.getAcceptedProjectionSnapshot().id();
            release.countDown(); barrier.toCompletableFuture().get(10, TimeUnit.SECONDS); loading.toCompletableFuture().get(10, TimeUnit.SECONDS);
            assertSame(newer, c.peekCurrentProjection()); assertEquals(id, c.getAcceptedProjectionSnapshot().id());
        }
    }
    @Test void longDecimalsAndClearBaselineKeepTheCurrentRole() throws Exception {
        var c = controller();
        c.getCurrentPlan().setPlanningAssumptions(new PlanningAssumptions(new BigDecimal("0.03" + "0".repeat(350)),
                new BigDecimal("0.0250"), 3, java.time.LocalDate.of(2026, 1, 1)));
        var original = c.getCurrentProjection(); c.saveCurrentAsBaseline("Long decimal");
        assertTrue(c.getAcceptedProjectionSnapshot().inputsDocument().contains("0.03" + "0".repeat(350)));
        var file = directory.resolve("long.json"); c.saveAs(file);
        c.getCurrentPlan().setBaseline(null); c.save(); assertNull(c.getCurrentPlan().getProjectionState().baseline());
        var copy = controller(); set(copy, "projectionEngine", throwing()); copy.open(file); copy.getProjectionRestoration().toCompletableFuture().get(10, TimeUnit.SECONDS);
        compareFinancialGetters(original, copy.peekCurrentProjection()); assertNull(copy.getBaselineProjection());
        assertNotNull(copy.getCurrentPlan().getProjectionState().current());
    }
    @ParameterizedTest @ValueSource(strings = {"VERIFY", "REPLACE"})
    void failedPlanCommitPreservesOldPrimaryAndRetryUsesAcceptedMemoryWithoutCalculation(String stage) throws Exception {
        var fail = new java.util.concurrent.atomic.AtomicBoolean();
        var repository = new JsonRetirementPlanRepository(new AtomicFileWriter((s, p) -> {
            if (fail.get() && s.name().equals(stage)) throw new java.io.IOException("Injected plan transaction failure");
        }), new ObjectMapper());
        var c = controller(repository); c.getCurrentProjection(); c.saveCurrentAsBaseline("A"); var file = directory.resolve("atomic.json"); c.saveAs(file);
        c.getCurrentPlan().getAccountPortfolio().getAccounts().getFirst().setCurrentBalance(new BigDecimal("1200000")); c.invalidateProjection(); c.getCurrentProjection();
        byte[] before = Files.readAllBytes(file); var accepted = c.getAcceptedProjectionSnapshot(); fail.set(true);
        assertThrows(java.io.IOException.class, c::save); assertArrayEquals(before, Files.readAllBytes(file));
        assertSame(accepted, c.getAcceptedProjectionSnapshot());
        fail.set(false); set(c, "projectionEngine", throwing()); c.save();
        var reopened = controller(); set(reopened, "projectionEngine", throwing()); reopened.open(file); reopened.getProjectionRestoration().toCompletableFuture().get(10, TimeUnit.SECONDS);
        assertEquals(accepted.id(), reopened.getAcceptedProjectionSnapshot().id());
    }
}
