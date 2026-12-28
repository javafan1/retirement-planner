package com.daviddunn.retirementplanner.persistence;

import com.daviddunn.retirementplanner.app.export.ProjectionPdfExporter;
import com.daviddunn.retirementplanner.app.export.ProjectionPdfReport;
import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.application.settings.ApplicationTheme;
import com.daviddunn.retirementplanner.domain.model.AccountType;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.projection.BoundedNiitProjectionTest;
import com.daviddunn.retirementplanner.domain.projection.ProjectionExecutionResult;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules;
import com.daviddunn.retirementplanner.ui.controller.ApplicationController;
import com.daviddunn.retirementplanner.ui.controller.CompatibilityFixtures;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.JsonNodeFactory;
import com.fasterxml.jackson.databind.node.ObjectNode;
import org.apache.pdfbox.Loader;
import org.apache.pdfbox.text.PDFTextStripper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.net.URL;
import java.net.URLClassLoader;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import java.util.regex.Pattern;
import java.util.stream.StreamSupport;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

import static org.junit.jupiter.api.Assertions.*;

public class BoundedNiitHistoryTest {
    @TempDir Path directory;

    @Test
    void productionSaveReopenBothSwapsAndPdfUseAcceptedScope() throws Exception {
        var controller = controller("settings", false);
        controller.newPlan(BoundedNiitProjectionTest.positiveNiitFixture());
        assertNotNull(controller.getCurrentProjection());
        var first = controller.getAcceptedProjectionSnapshot();
        assertScope(first);
        controller.saveCurrentAsBaseline("Recognized source baseline");
        controller.getCurrentPlan().getAccountPortfolio().getAccounts().getLast().setCurrentBalance(new BigDecimal("150000"));
        controller.invalidateProjection();
        assertNotNull(controller.getCurrentProjection());
        var second = controller.getAcceptedProjectionSnapshot();
        assertNotEquals(first.id(), second.id());
        var original = directory.resolve("bounded-original.json");
        var copy = directory.resolve("bounded-copy.json");
        controller.saveAs(original);
        controller.save();
        controller.saveAs(copy);

        var reopened = controller("reopen-settings", true);
        reopened.open(copy);
        reopened.getProjectionRestoration().toCompletableFuture().get(15, TimeUnit.SECONDS);
        assertEquals(second.id(), reopened.getAcceptedProjectionSnapshot().id());
        assertEquals(second.annual(), reopened.getAcceptedProjectionSnapshot().annual());
        assertScope(reopened.getAcceptedProjectionSnapshot());
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(first.id(), reopened.getAcceptedProjectionSnapshot().id());
        assertEquals(first.annual(), reopened.getAcceptedProjectionSnapshot().annual());
        reopened.save();
        assertTrue(reopened.commitProjectionSwap(reopened.prepareProjectionSwap().toCompletableFuture().get(15, TimeUnit.SECONDS)));
        assertEquals(second.id(), reopened.getAcceptedProjectionSnapshot().id());
        assertEquals(second.annual(), reopened.getAcceptedProjectionSnapshot().annual());
        reopened.save();

        var report = directory.resolve("bounded.pdf");
        new ProjectionPdfExporter().export(second.restoreExecutionPlan(), second.restoreProjection(), second.restoreNonInvestable(),
                new ProjectionPdfReport("Bounded NIIT", second.chart(), BigDecimal.ZERO, BigDecimal.ZERO, null,
                        second.inheritancePlanningDisclosure()), report);
        try (var document = Loader.loadPDF(report.toFile())) {
            var text = new PDFTextStripper().getText(document).replaceAll("\\s+", " ");
            assertTrue(text.contains("Limited-scope NIIT is calculated on supported modeled investment income"), text);
            assertTrue(text.contains("$218.88"), text);
            assertTrue(text.contains("Excluded this year: Brokerage income and gains"), text);
        }

        var urls = Arrays.stream(System.getProperty("surefire.test.class.path", System.getProperty("java.class.path"))
                .split(Pattern.quote(File.pathSeparator))).map(Path::of).map(BoundedNiitHistoryTest::url).toArray(URL[]::new);
        try (var isolated = new URLClassLoader(urls, ClassLoader.getPlatformClassLoader()) {
            @Override public URL getResource(String name) {
                return switch (name) {
                    case "rules/niit-2013-v1.json", "rules/government-rules-2026.json", "rules/rmd-single-life-v1.txt" -> null;
                    default -> super.getResource(name);
                };
            }
        }) {
            isolated.loadClass(ReplayProbe.class.getName()).getMethod("replay", Path.class, UUID.class)
                    .invoke(null, copy, second.id());
        }

        var childLog = directory.resolve("bounded-fresh-jvm.log");
        var child = new ProcessBuilder(Path.of(System.getProperty("java.home"), "bin", "java.exe").toString(),
                "-cp", System.getProperty("surefire.test.class.path", System.getProperty("java.class.path")),
                ReplayProbe.class.getName(), copy.toString(), second.id().toString())
                .redirectErrorStream(true).redirectOutput(childLog.toFile()).start();
        try {
            assertTrue(child.waitFor(45, TimeUnit.SECONDS));
            assertEquals(0, child.exitValue(), java.nio.file.Files.readString(childLog));
        } finally {
            if (child.isAlive()) child.destroyForcibly();
        }
    }

    @Test
    void productionCodecRejectsIndependentScopeAndFinancialMutations() throws Exception {
        var controller = controller("mutation-settings", false);
        controller.newPlan(BoundedNiitProjectionTest.positiveNiitFixture());
        assertNotNull(controller.getCurrentProjection());
        var snapshot = controller.getAcceptedProjectionSnapshot();
        var codec = new AnalysisSnapshotCodec();
        var encoded = codec.encodeProjectionDocument(snapshot).bytes();
        assertEquals(snapshot, codec.decodeDocument(encoded, CompleteProjectionSnapshot.class));
        var json = new ObjectMapper().enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                .setNodeFactory(JsonNodeFactory.withExactBigDecimals(true));
        var root = (ObjectNode) json.readTree(new GZIPInputStream(new ByteArrayInputStream(encoded)));
        assertEquals(snapshot, codec.decodeDocument(compress(json, root), CompleteProjectionSnapshot.class));

        for (var change : List.of("version", "missing authority", "authority", "digest", "missing scope", "scope flag",
                "owner", "purpose", "known zero", "NIIT", "MAGI", "income", "growth", "balance", "state")) {
            var altered = root.deepCopy();
            var inputs = (ObjectNode) json.readTree(altered.path("inputsDocument").asText());
            var row = (ObjectNode) altered.at("/annual/years/0");
            var receipt = StreamSupport.stream(row.path("sources").spliterator(), false)
                    .filter(source -> source.hasNonNull("niit")).map(source -> (ObjectNode) source.path("niit"))
                    .findFirst().orElseThrow();
            var debit = StreamSupport.stream(row.path("sources").spliterator(), false)
                    .filter(source -> "Synthetic Brokerage".equals(source.path("description").asText())
                            && "TAX_FUNDING".equals(source.path("purpose").asText()))
                    .map(ObjectNode.class::cast).findFirst().orElseThrow();
            String boundary = "differs from Advanced replay";
            switch (change) {
                case "version" -> {
                    altered.put("version", CompleteProjectionSnapshot.FROZEN_ADVANCED_IRA_VERSION);
                    boundary = "does not match the complete snapshot version";
                }
                case "missing authority" -> {
                    inputs.remove("policy");
                    boundary = "Unsupported frozen federal IRA policy";
                }
                case "authority" -> {
                    inputs.put("policy", CompleteProjectionSnapshot.FROZEN_ADVANCED_IRA_POLICY);
                    boundary = "does not match the complete snapshot version";
                }
                case "digest" -> {
                    altered.put("inputDigest", "0".repeat(64));
                    boundary = "digest mismatch";
                }
                case "missing scope" -> {
                    receipt.remove("boundedExclusions");
                    boundary = "NIIT scope does not match";
                }
                case "scope flag" -> ((ObjectNode) receipt.path("boundedExclusions")).put("brokerage", false);
                case "owner" -> debit.put("owner", "SPOUSE");
                case "purpose" -> debit.put("purpose", "INCOME");
                case "known zero" -> debit.put("taxable", BigDecimal.ZERO);
                case "NIIT" -> {
                    receipt.put("tax", new BigDecimal("218.89"));
                    boundary = "Unsupported or inconsistent NIIT evidence";
                }
                case "income" -> {
                    receipt.put("taxableAnnuities", new BigDecimal("5759.90"));
                    receipt.put("tax", new BigDecimal("218.88")); // Independently still rounds to the same NIIT cents.
                }
                case "MAGI" -> receipt.put("magi", new BigDecimal("300001"));
                case "growth" -> row.put("growth", row.path("growth").decimalValue().add(BigDecimal.ONE));
                case "balance" -> {
                    var lastBalance = (ObjectNode) row.path("balances").get(row.path("balances").size() - 1);
                    lastBalance.put("endingBalance", lastBalance.path("endingBalance").decimalValue().add(BigDecimal.ONE));
                }
                case "state" -> {
                    row.put("stateTax", BigDecimal.ONE);
                    boundary = "Federal-only history requires complete years without state tax";
                }
                default -> throw new AssertionError(change);
            }
            if (change.equals("authority") || change.equals("missing authority")) {
                var document = json.writeValueAsString(inputs);
                altered.put("inputsDocument", document);
                altered.put("inputDigest", CompleteProjectionSnapshot.digest(document));
            }
            var failure = assertThrows(IOException.class,
                    () -> codec.decodeDocument(compress(json, altered), CompleteProjectionSnapshot.class), change);
            var messages = causeMessages(failure);
            if (change.equals("owner")) boundary = "Retained withdrawal owner conflicts with its account authority";
            assertTrue(messages.contains(boundary), change + " " + messages);
        }

        var strictController = controller("strict-settings", false);
        strictController.newPlan(BoundedNiitProjectionTest.fixture(AccountType.CHECKING, "0", "12000", false));
        assertNotNull(strictController.getCurrentProjection());
        var strict = strictController.getAcceptedProjectionSnapshot();
        assertEquals(CompleteProjectionSnapshot.TAXABLE_SURVIVORSHIP_VERSION, strict.version());
        assertNull(BoundedNiitProjectionTest.niit(strict.restoreProjection().getFirstYear()).boundedExclusions());
        var strictBytes = codec.encodeProjectionDocument(strict).bytes();
        assertEquals(strict, codec.decodeDocument(strictBytes, CompleteProjectionSnapshot.class));
        var relabeled = (ObjectNode) json.readTree(new GZIPInputStream(new ByteArrayInputStream(strictBytes)));
        var newInputs = CompleteProjectionSnapshot.freezeAdvancedBoundedNiit(strict.inputsDocument()).document();
        relabeled.put("version", CompleteProjectionSnapshot.FROZEN_ADVANCED_BOUNDED_NIIT_VERSION);
        relabeled.put("inputsDocument", newInputs);
        relabeled.put("inputDigest", CompleteProjectionSnapshot.digest(newInputs));
        var refusal = assertThrows(IOException.class,
                () -> codec.decodeDocument(compress(json, relabeled), CompleteProjectionSnapshot.class));
        assertTrue(causeMessages(refusal).contains("NIIT scope does not match the frozen execution authority"));
    }

    @Test
    void estimatorCodecRequiresScopeFromFrozenSourcesAndChecksEachExclusion() throws Exception {
        var codec = new AnalysisSnapshotCodec();
        var json = new ObjectMapper().enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                .setNodeFactory(JsonNodeFactory.withExactBigDecimals(true));
        for (String profile : List.of("positive", "positiveClean", "singleCashGrow", "singleSurplusGrowBroker")) {
            var plan = CompatibilityFixtures.planForResults(directory, "I04-MI-" + profile);
            var inputs = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(
                    CompleteProjectionSnapshot.freeze(plan), BasicEstimatedGovernmentRules.captureBundled(),
                    FrozenNiitRules.captureBundled(), plan.getBasicStateTaxEstimatorAssumptions());
            var completed = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute());
            var snapshot = CompleteProjectionSnapshot.captureIndependentTaxPolicy(
                    UUID.randomUUID(), inputs, completed, java.time.Instant.EPOCH);
            var bytes = codec.encodeProjectionDocument(snapshot).bytes();
            var root = (ObjectNode) json.readTree(new GZIPInputStream(new ByteArrayInputStream(bytes)));
            assertEquals(snapshot, codec.decodeDocument(compress(json, root), CompleteProjectionSnapshot.class));
            for (var year : root.at("/annual/years")) {
                var receipt = StreamSupport.stream(year.path("sources").spliterator(), false)
                        .filter(source -> source.hasNonNull("niit")).map(source -> (ObjectNode) source.path("niit"))
                        .findFirst().orElseThrow();
                var exclusions = (ObjectNode) receipt.remove("boundedExclusions");
                if (profile.equals("positiveClean")) {
                    assertNull(exclusions);
                    receipt.putObject("boundedExclusions").put("brokerage", true)
                            .put("cashGrowth", false).put("retainedSurplusGrowth", false);
                } else {
                    assertNotNull(exclusions);
                }
                var mismatch = assertThrows(IOException.class,
                        () -> codec.decodeDocument(compress(json, root), CompleteProjectionSnapshot.class));
                assertTrue(causeMessages(mismatch).contains("NIIT scope does not match"));
                if (exclusions == null) {
                    receipt.remove("boundedExclusions");
                    continue;
                }
                receipt.set("boundedExclusions", exclusions);
                for (String key : List.of("brokerage", "cashGrowth", "retainedSurplusGrowth")) {
                    boolean value = exclusions.required(key).booleanValue();
                    exclusions.put(key, !value);
                    var tampered = assertThrows(IOException.class,
                            () -> codec.decodeDocument(compress(json, root), CompleteProjectionSnapshot.class));
                    assertTrue(causeMessages(tampered).contains("differs from frozen economic replay"));
                    exclusions.put(key, value);
                }
            }
        }
    }

    @org.junit.jupiter.params.ParameterizedTest
    @org.junit.jupiter.params.provider.ValueSource(strings = {"I02", "I04"})
    void pensionInputsAndAnnualReceiptsMustReplayTogether(String route) throws Exception {
        var codec = new AnalysisSnapshotCodec();
        var json = new ObjectMapper().enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS)
                .setNodeFactory(JsonNodeFactory.withExactBigDecimals(true));
        for (String profile : List.of("couplePrimaryDiesPensionSurv", "positivePension", "all18Ben")) {
            var plan = CompatibilityFixtures.planForResults(directory, route + "-MI-" + profile);
            if (profile.equals("all18Ben")) {
                plan.getHousehold().getPrimaryPerson().addIncomeSource(new com.daviddunn.retirementplanner.domain.income.Pension(
                        "Original", com.daviddunn.retirementplanner.domain.model.AccountOwnership.PRIMARY,
                        java.time.LocalDate.of(2026, 1, 1), null, BigDecimal.TEN, BigDecimal.ZERO, BigDecimal.ONE));
            }
            var origin = com.daviddunn.retirementplanner.domain.income.RetirementIncomeSourceOrigin.EMPLOYER_RETIREMENT_PLAN;
            plan.getHousehold().getPrimaryPerson().getIncomeSources().stream()
                    .filter(com.daviddunn.retirementplanner.domain.income.Pension.class::isInstance)
                    .map(com.daviddunn.retirementplanner.domain.income.Pension.class::cast)
                    .forEach(p -> p.setSourceOrigin(origin));
            var inputs = new CompleteProjectionSnapshot.FrozenIndependentTaxInputs(
                    CompleteProjectionSnapshot.freeze(plan), BasicEstimatedGovernmentRules.captureBundled(),
                    FrozenNiitRules.captureBundled(), plan.getBasicStateTaxEstimatorAssumptions());
            var completed = assertInstanceOf(ProjectionExecutionResult.Completed.class, inputs.execute());
            var snapshot = CompleteProjectionSnapshot.captureIndependentTaxPolicy(
                    UUID.randomUUID(), inputs, completed, java.time.Instant.EPOCH);
            var bytes = codec.encodeProjectionDocument(snapshot).bytes();
            var root = (ObjectNode) json.readTree(new GZIPInputStream(new ByteArrayInputStream(bytes)));
            var decoded = codec.decodeDocument(compress(json, root), CompleteProjectionSnapshot.class);
            assertEquals(snapshot, decoded);
            int index = profile.startsWith("couple") ? 1 : 0;
            var year = decoded.restoreProjection().getYearAt(index);
            assertEquals(origin, year.getIncomeSources().stream().flatMap(s -> s.pension().stream())
                    .findFirst().orElseThrow().sourceOrigin());
            for (String change : List.of("recipient", "original", "year", "taxable", "remove", "duplicate")) {
                var altered = root.deepCopy();
                var sources = (com.fasterxml.jackson.databind.node.ArrayNode) altered.at("/annual/years/" + index + "/sources");
                var pension = StreamSupport.stream(sources.spliterator(), false).filter(s -> s.hasNonNull("pension"))
                        .map(ObjectNode.class::cast).findFirst().orElseThrow();
                switch (change) {
                    case "recipient" -> pension.put("owner", pension.path("owner").asText().equals("PRIMARY") ? "SPOUSE" : "PRIMARY");
                    case "original" -> ((ObjectNode) pension.path("pension")).put("owner", "SPOUSE");
                    case "year" -> pension.put("taxYear", year.getCalendarYear() + 1);
                    case "taxable" -> pension.put("taxable", BigDecimal.ZERO);
                    case "remove" -> pension.putNull("pension");
                    case "duplicate" -> sources.add(pension.deepCopy());
                    default -> throw new AssertionError(change);
                }
                assertThrows(IOException.class, () -> codec.decodeDocument(compress(json, altered),
                        CompleteProjectionSnapshot.class), profile + " " + change);
            }
        }
    }

    private static String causeMessages(Throwable failure) {
        var text = new StringBuilder();
        for (var cause = failure; cause != null; cause = cause.getCause()) text.append(cause.getMessage()).append('\n');
        return text.toString();
    }

    private static byte[] compress(ObjectMapper mapper, ObjectNode root) throws IOException {
        var bytes = new ByteArrayOutputStream();
        try (var stream = new GZIPOutputStream(bytes)) {
            stream.write(mapper.writeValueAsBytes(root));
        }
        return bytes.toByteArray();
    }

    private static URL url(Path path) {
        try { return path.toUri().toURL(); }
        catch (java.net.MalformedURLException invalid) { throw new AssertionError(invalid); }
    }

    private ApplicationController controller(String settings, boolean stateEnabled) throws Exception {
        var controller = new ApplicationController(new JsonRetirementPlanRepository(),
                new JsonApplicationSettingsRepository(directory.resolve(settings + ".json")));
        controller.getSettingsService().savePreferences(ApplicationTheme.LIGHT, null, null, false,
                stateEnabled ? FinancialCalculationMode.BASIC : FinancialCalculationMode.ADVANCED, stateEnabled)
                .toCompletableFuture().get(15, TimeUnit.SECONDS);
        return controller;
    }

    private static void assertScope(CompleteProjectionSnapshot snapshot) {
        assertEquals(CompleteProjectionSnapshot.FROZEN_ADVANCED_BOUNDED_NIIT_VERSION, snapshot.version());
        assertEquals(RetainedProjectionSnapshot.FEDERAL_ONLY_SCHEMA, snapshot.annual().schemaVersion());
        var year = snapshot.restoreProjection().getFirstYear();
        var niit = BoundedNiitProjectionTest.niit(year);
        assertTrue(niit.boundedExclusions().brokerage());
        assertEquals(0, niit.tax().compareTo(new BigDecimal("218.88")));
        assertTrue(year.getIncomeSources().stream().filter(source -> source.account()
                .filter(account -> account.type() == AccountType.BROKERAGE).isPresent())
                .allMatch(source -> source.modeledTaxableAmount().isEmpty()));
    }

    public static final class ReplayProbe {
        public static void main(String[] args) throws Exception {
            verify(Path.of(args[0]), UUID.fromString(args[1]));
        }

        public static void replay(Path file, UUID id) throws Exception {
            assertNull(ReplayProbe.class.getResource("/rules/niit-2013-v1.json"));
            assertNull(ReplayProbe.class.getResource("/rules/government-rules-2026.json"));
            assertNull(ReplayProbe.class.getResource("/rules/rmd-single-life-v1.txt"));
            verify(file, id);
        }

        private static void verify(Path file, UUID id) throws Exception {
            var plan = new JsonRetirementPlanRepository().load(file);
            var state = plan.getProjectionState();
            var accepted = new ProjectionSnapshotComponents().read(file, state.owner(), state.current());
            assertEquals(id, accepted.id());
            assertScope(accepted);
        }
    }
}
