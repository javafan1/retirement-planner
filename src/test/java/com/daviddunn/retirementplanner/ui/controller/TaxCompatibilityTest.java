package com.daviddunn.retirementplanner.ui.controller;

import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.projection.TaxPolicyResolution;
import com.daviddunn.retirementplanner.app.socialsecurity.results.AnalysisResultStore;
import com.daviddunn.retirementplanner.application.settings.ApplicationTheme;
import com.daviddunn.retirementplanner.domain.model.FinancialCalculationMode;
import com.daviddunn.retirementplanner.domain.projection.Projection;
import com.daviddunn.retirementplanner.domain.rmd.FrozenSingleLifeRmdTable;
import com.daviddunn.retirementplanner.domain.rules.BasicEstimatedGovernmentRules;
import com.daviddunn.retirementplanner.domain.tax.FinancialCalculationPolicy;
import com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules;
import com.daviddunn.retirementplanner.domain.tax.LegacyTaxPolicyCompatibility;
import com.daviddunn.retirementplanner.domain.tax.TaxCalculationOptions;
import com.daviddunn.retirementplanner.persistence.*;
import com.daviddunn.retirementplanner.ui.views.CompatibilityLedger;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.*;
import java.util.concurrent.CompletionException;
import java.util.concurrent.TimeUnit;

import static com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.digest;
import static org.junit.jupiter.api.Assertions.*;

/** Executes the actual CALC-COMPAT-A entry points. Never predicts a snapshot from the requested pair. */
class TaxCompatibilityTest {
    private static final ObjectMapper JSON = new ObjectMapper().registerModule(new JavaTimeModule());
    private static final Path REGISTER = Path.of("ALEDRIX-CALCULATION-COMPATIBILITY-MATRIX.csv");
    private static final String ABSENT = "NOT_APPLICABLE";
    private static final List<String> SUPPLEMENT = List.of(
            "I02-FL-all18Owner", "I02-FL-all18Ben", "I02-FL-all18SpouseDiesOwner", "I02-FL-all18SpouseDiesBen",
            "U01-FL-annuity", "U02-FL-annuity", "L03-FL-annuity", "L04-FL-annuity",
            "U02-AR-singleRegular", "L04-AR-singleRegular", "U02-AR-singleHigh", "U02-AR-couplePrimaryDiesNoExposureCondLife");

    @TempDir Path directory;

    @Test
    void reproduceRegisterAndObserveAcceptedHistory() throws Exception {
        // Refuse a mismatched build environment before attributing failures to any scenario.
        FrozenNiitRules.captureBundled();
        FrozenSingleLifeRmdTable.captureBundled();
        assertEquals("ca8f1efa664ade989ad5c706ad54b340abcfb73c09348476f1d9e8244b8e0ce2",
                BasicEstimatedGovernmentRules.captureBundled().sha256(),
                "Use the B1 comparison's CRLF government rules and LF NIIT and RMD resources");
        var medicare = new MedicareComparison();
        var fixtures = new CompatibilityFixtures(directory);
        var attempts = new HashSet<String>();
        var distinct = new HashSet<String>();
        var totals = new TreeMap<String, Integer>();
        var detailed = new TreeMap<String, Integer>();
        var t06 = new LinkedHashSet<String>();
        var output = Path.of("target", "tax-compatibility.jsonl");
        try (var off = new Session(directory, false);
             var on = new Session(directory, true);
             var capabilities = new CapabilityComparison();
             var reader = Files.newBufferedReader(REGISTER);
             var policies = Files.newBufferedWriter(Path.of("target", "tax-policy.jsonl"));
             var writer = Files.newBufferedWriter(output)) {
            var header = columns(reader.readLine().replace("\uFEFF", ""));
            assertEquals(48, header.size());
            for (String line; (line = reader.readLine()) != null; ) {
                var fields = columns(line);
                assertEquals(header.size(), fields.size());
                var row = new HashMap<String, String>();
                for (int i = 0; i < fields.size(); i++) row.put(header.get(i), fields.get(i));
                String hash = row.get("Frozen probe SHA256");
                assertTrue(distinct.add(hash), hash);
                for (String id : List.of(row.get("Scenario ID"), row.get("Alias IDs"))) {
                    if (ABSENT.equals(id)) continue;
                    assertTrue(attempts.add(id), id);
                    var scenario = fixtures.create(id);
                    var session = scenario.enabled() ? on : off;
                    var request = TaxPolicyResolution.fresh(scenario.plan(), scenario.enabled());
                    var result = capabilities.observe(session, id, scenario, !id.equals(row.get("Scenario ID")));
                    assertEquals(hash, result.get("fingerprint"), id);
                    var prior = medicare.prior(id, row, result);
                    if (!ApprovedAdmissions.verify(row, prior, id)) verify(row, prior, id);
                    result.put("registerClassification", "EXECUTION_ERROR".equals(prior.get("outcome"))
                            ? "INVALID_INPUT" : prior.get("registerClassification"));
                    var pair = request.prospective().orElseThrow();
                    assertEquals(row.get("State-tax treatment").replace("DETAILED", "FIFTY_STATES"),
                            pair.stateMode().name(), id);
                    String niit = switch (row.get("Federal NIIT treatment")) {
                        case "modeled" -> "ON";
                        case "not modeled" -> "OFF";
                        default -> row.get("Federal NIIT treatment");
                    };
                    assertEquals(niit, pair.niitMode().name(), id);
                    policies.write(JSON.writeValueAsString(session.describe(request, result)) + "\n");
                    writer.write(JSON.writeValueAsString(result) + "\n");
                    if (id.equals(row.get("Scenario ID"))) {
                        totals.merge(result.get("outcome").toString(), 1, Integer::sum);
                        var route = row.get("Route ID");
                        if (route.equals("I06")) assertTrue(t06.add(id));
                        if (route.equals("I05") || route.equals("I06")) {
                            detailed.merge(route + "/" + result.get("outcome"), 1, Integer::sum);
                        }
                    }
                }
            }
            assertEquals(3083, attempts.size());
            assertEquals(3051, distinct.size());
            assertEquals(Map.of("CALCULATED", 1885, "EXPECTED_REFUSAL", 1166), totals);
            assertEquals(Map.of("I05/CALCULATED", 110, "I05/EXPECTED_REFUSAL", 13,
                    "I06/CALCULATED", 96, "I06/EXPECTED_REFUSAL", 27), detailed);
            for (String id : SUPPLEMENT) {
                var scenario = fixtures.create(id);
                var session = scenario.enabled() ? on : off;
                var request = TaxPolicyResolution.fresh(scenario.plan(), scenario.enabled());
                var result = capabilities.observe(session, id, scenario, false);
                medicare.prior(id, null, result);
                assertTrue(distinct.add(result.get("fingerprint").toString()), id);
                if (id.startsWith("I02-")) {
                    var legacy = TaxPolicyResolution.fresh(fixtures.create(id.replace("I02-", "L03-")).plan(), false);
                    assertEquals(legacy.prospective(), request.prospective(), id);
                    assertNotEquals(legacy.independent(), request.independent(), id);
                    ApprovedAdmissions.verifyAccepted(result, id, ApprovedAdmissions.FORWARD.get(id));
                }
                policies.write(JSON.writeValueAsString(session.describe(request, result)) + "\n");
                writer.write(JSON.writeValueAsString(result) + "\n");
            }
            capabilities.verify();
        }
        verifyAnnualControls(output, t06);
        // Recover certified Group D before following the earlier reversal chain.
        assertEquals("4f29f57d5cd35fc1275b1e6f0aa8a2bff369ae2cc1202b006ce2f2a19b0e1810",
                ApprovedAdmissions.reconstructGroupD("compatibility"));
        assertEquals("370cf3d96bb08691735057529bcd5c9a4cd5399fd82cb1520136a4ef33a2a790",
                ApprovedAdmissions.reconstructGroupD("policy"));
        assertEquals("94b0893c6f520c8019274b80a1fe8057c76ca86ebff84699d62b5ff3e952987d",
                ApprovedAdmissions.reconstructGroupD("capability"));

        assertEquals(5, ApprovedAdmissions.DETAILED_D.size());
        assertEquals("2255d649ebe4127dbf04d8873998e0a11368ea59f1a0ebcde329ac92e4b99a5b",
                ApprovedAdmissions.reconstructGroupCD2("compatibility"));
        assertEquals("9bd851d8837c07b0590edbfefea914e625dbea4ac426b85a62b208ef69586e32",
                ApprovedAdmissions.reconstructGroupCD2("policy"));
        assertEquals("25acda8bba92d5436f15593f08eac02fae33ec9f28f8b5f4259fc59d8a20b231",
                ApprovedAdmissions.reconstructGroupCD2("capability"));
        // Recover certified C-D1 by reversing only the eight approved original Roth admissions.
        assertEquals(8, ApprovedAdmissions.DETAILED_CD2.size());
        assertEquals("c5e296fa086013f1dd52adc27000d6d2028725258c46fa0afd94584d2adabf72",
                ApprovedAdmissions.reconstructGroupCD1("compatibility"));
        assertEquals("634f62d24fcb6f0d23678b6ea6aa008c67d53ad663e4b6ca11cd84b606eba48a",
                ApprovedAdmissions.reconstructGroupCD1("policy"));
        assertEquals("203eb946a3cc5884a4103cfe8f9777b3f092bdfc9c90f54de057edaf17b71e22",
                ApprovedAdmissions.reconstructGroupCD1("capability"));
        // Reverse just the two approved scheduled IRA profiles before the existing chain.
        assertEquals("751a231764ae82e55509634ee45dcc7f5d60b9b08bf235eba133468ac84b48e7",
                ApprovedAdmissions.reconstructGroupCC("compatibility"));
        assertEquals("ae3de742848c02de00672b7db74a9c8bcf70e3a524dd8c8ab86c8dad6ba4a873",
                ApprovedAdmissions.reconstructGroupCC("policy"));
        assertEquals("f0f9aa93f89388daaa5268c8c8e8fcc24b725681c7cca081155f73387a59a50d",
                ApprovedAdmissions.reconstructGroupCC("capability"));
        assertEquals("df2a9accbfaf4e1fd261261418ba61645ecdfbf8766bc95358a6d4f0f3b3d8ef",
                ApprovedAdmissions.reconstructGroupCB("compatibility"));
        assertEquals("351217793f086d12a7e7dcef4279681cbceca69b609310ec765715d65f216ac4",
                ApprovedAdmissions.reconstructGroupCB("policy"));
        assertEquals("fedb8e122d07b5102ac2440c5ff71e434b88a617563e9e1e21380d51eecf0a59",
                ApprovedAdmissions.reconstructGroupCB("capability"));
        assertEquals("ec653d41e48f60d18072858e81053b00dbf1d1cc9669499451a33b83d7d76fe9",
                ApprovedAdmissions.reconstructGroupCA("compatibility"));
        assertEquals("1e4f3c1b8266f0bce7c68f8375bbc507db84027f175127f7b71d514763ffe7d7",
                ApprovedAdmissions.reconstructGroupCA("policy"));
        assertEquals("7d6e9002d2477954576628c18cb5ae47b874cfc9cb34c9ea4c78f036dbb941c3",
                ApprovedAdmissions.reconstructGroupCA("capability"));
        assertEquals("891f01963d0b0a6d9c6fc1f8f4f079218c227223d231e98ab04f9ac39fe1eecf",
                ApprovedAdmissions.reconstructGroupB("compatibility"));
        assertEquals("b8ff1e19c430dfbdd327d46e96269ecb048af220ae62ebe5f9ef4f7278483a01",
                ApprovedAdmissions.reconstructGroupB("policy"));
        assertEquals("0144700f5c6a4628cd2b9a57f45cb1c1a7a13da7b40585f0e0c6f5678e011f09",
                ApprovedAdmissions.reconstructGroupB("capability"));
        assertEquals("2c7a72a8d2e4c4724b8d87fdf345aa43aa379ea915c0a0e5d45e02b28fd103c7",
                ApprovedAdmissions.reconstructGroupA("compatibility"));
        assertEquals("5a01bde8f237e61879cea6bbe41b22226a5eb7bcd89fd22c976f7de77bf911fa",
                ApprovedAdmissions.reconstructGroupA("policy"));
        assertEquals("3a96837a6fcbc58ca16e07a22a90d9481a517902cc0bca56558bebf08f778732",
                ApprovedAdmissions.reconstructGroupA("capability"));
        assertEquals("607c44943d848ef652a3e246501c56fdc42fb88e3c9a2419ef64428b13d2ef34",
                ApprovedAdmissions.reconstructB3a("compatibility"));
        assertEquals("c810d6958e9533ce0a83f2df77b22ef0629ff7192d7bb5791ea3b2378ac76813",
                ApprovedAdmissions.reconstructB3a("policy"));
        assertEquals("82ec338c99184d6c1f871f151cef15f154711685c770913c57c3eb088ddaeb37",
                ApprovedAdmissions.reconstructB3a("capability"));
        assertEquals("65ad9229fc796f596c58776d1a0a70e9cb7709b2eb38977b6f29d49a51713f72",
                ApprovedAdmissions.reconstructR1("compatibility"));
        assertEquals("b2b11c5a5f07080b218d54d5c9cbb07ae93f2d3f15c553f8af5899e8ccc503d2",
                ApprovedAdmissions.reconstructR1("policy"));
        assertEquals("62a7768b2cba08f958b1e41939e5393c716a9422b0630b4770345d7966768022",
                ApprovedAdmissions.reconstructR1("capability"));
        assertEquals("4baa1691bf598218517dd9a8d6954ccf628bc1cb690d3e077f5847bb0116f474",
                ApprovedAdmissions.reconstructEstimatorEight("compatibility"));
        assertEquals("171f32f75445f073520e2fab1fa89cb7728556366c152b83157a110798111c6a",
                ApprovedAdmissions.reconstructEstimatorEight("policy"));
        assertEquals("c476cccfd164b9c401fa7abaf36f426d34f83a6dfe40bba48f1b02e4d93553f3",
                ApprovedAdmissions.reconstructEstimatorEight("capability"));
        assertEquals("69d387206687afdbdb088c4df48b3dd234cc2b61608c18e6873476075458cb50",
                ApprovedAdmissions.reconstructEstimatorSeven("compatibility"));
        assertEquals("0e6fdb5296d1f5026318c4d0d71ae04d2d7a77d19aa1eaa01687c65c2e4f3bc8",
                ApprovedAdmissions.reconstructEstimatorSeven("policy"));
        assertEquals("24320c8d0a8bbfd7dae84b25342cf925b97df0bfe5b0f42e1baace04005f6eeb",
                ApprovedAdmissions.reconstructEstimatorSeven("capability"));
        // Restore the 29 newly admitted exposures and ten more specific refusal diagnostics.
        assertEquals("2a3835986320d3677b506bd94750e3cb41c67af1ec138add6d0c67fde222fb7b",
                ApprovedAdmissions.reconstructEstimatorSix("compatibility"));
        assertEquals("78ac9d695eab9a047797eb7c855135244ed642cf03aa13af878b657a878887af",
                ApprovedAdmissions.reconstructEstimatorSix("policy"));
        assertEquals("904cccba08799ff5b79e67d68254aeb0f836cc2dfc94ce08c5a793100b309c59",
                ApprovedAdmissions.reconstructEstimatorSix("capability"));
        // Reverse the five C24 and four previously C23 conversion requests first.
        assertEquals("ddc9c5c7615b66c4e7e8df589f2d5e64d32a2b4464caf7a65d1cf008cf1632ff",
                ApprovedAdmissions.reconstructEstimatorFive("compatibility"));
        assertEquals("18447dbc639ff7287ffb2eff7debe3f05e8c791f95e8e937a255868e54b5a501",
                ApprovedAdmissions.reconstructEstimatorFive("policy"));
        assertEquals("e3dcbeb81b8f4c15679fd18837b95d7e6f057550abf16cca14096fde161fa489",
                ApprovedAdmissions.reconstructEstimatorFive("capability"));
        // Restore the exact conditional admission refusals before reversing earlier admissions.
        assertEquals("534008ec0d82aca2e6aa7e287486f386b591f456f52a1f4917e93231d0972633",
                ApprovedAdmissions.reconstructEstimatorFour("compatibility"));
        assertEquals("ed32feef83190ccc410fa7d8ec8f70853256870161f8ca872f9c66854937a2b6",
                ApprovedAdmissions.reconstructEstimatorFour("policy"));
        assertEquals("43de236b8c71d7588f6f84a9a7e19c45f8e9b384a847a5bd4624c431b9a27129",
                ApprovedAdmissions.reconstructEstimatorFour("capability"));
        assertEquals("24ac8227994ab78171353d45656c6bd89bfba55f3bb0f10834e360c846863f6c",
                ApprovedAdmissions.reconstructEstimatorThree("compatibility"));
        assertEquals("12a67eaa6e226ef5c51ab169bf398db6892fc16624761f0af0b76e590e8bb488",
                ApprovedAdmissions.reconstructEstimatorThree("policy"));
        assertEquals("dfcab5d88efb9e3013f0255d912cbeabd59aadb79bd31cbe4e51b0a68f16f4b7",
                ApprovedAdmissions.reconstructEstimatorThree("capability"));
        // Reverse eight C28 admissions and the newly reached Social Security funding refusal.
        assertEquals("be4239062ea3d80c76bcba01904901c784e874dd77c3768428d235a732f6b3b5",
                ApprovedAdmissions.reconstructEstimatorTwo("compatibility"));
        assertEquals("2712ddad3f03156d27ee41bbf7437870052503494ac068113aa59a5b7342da01",
                ApprovedAdmissions.reconstructEstimatorTwo("policy"));
        assertEquals("dee87836a46caf9f3e640e77bfa2bab5d10e35939f160365c5921e493efd2532",
                ApprovedAdmissions.reconstructEstimatorTwo("capability"));
        // Reverse nine V4 admissions and the specific diagnostics for the other 52 C23 V4 requests.
        assertEquals("95383a7be170b17490d3cd122ab90c931e4cb3364e6ea3fdfe3a2c9d3dfb8e52",
                ApprovedAdmissions.reconstructEstimatorOne("compatibility"));
        assertEquals("e21f5b7e750b26bbaa963d200c664b5a8f552ab3ab8ec333bce22a5093ca9f29",
                ApprovedAdmissions.reconstructEstimatorOne("policy"));
        assertEquals("874f56d82e3c78e1fbdb5357e64bee779573e662c9a8438ec4febc736af03583",
                ApprovedAdmissions.reconstructEstimatorOne("capability"));
        // Reverse the twelve bounded admissions, then the strict SEP admission, checking both checkpoints.
        assertEquals("02e3b9abd30f711a80e2cfd16373809d8350450f470bce2df52b0ce082c94a25",
                ApprovedAdmissions.reconstructG2a("compatibility",
                        "df6637eefad122a636c4b5507045b9bb50ccda3f638cc6676c1cc5bc5da9fa46"));
        assertEquals("6e917b711e87b4d3288cdccd3c16d2734271cda260b3fe8c759e0af5700614d0",
                ApprovedAdmissions.reconstructG2a("policy",
                        "fc89052edf99047b78d78a7daa1ce41299ebc9d2f9f1cfd59a7bf74e9fcebcc1"));
        assertEquals("467803ca01c1fba59de10659af6398fa828b4e14352de5995c7bd25ad95435de",
                ApprovedAdmissions.reconstructG2a("capability",
                        "5c41edaf2d148f64b02e405f623123c88166eece0fb445df43d0d73d29c47232"));
        medicare.reconstruct();
        verifyLegacyStateControls("T05", false, 106);
        verifyLegacyStateControls("T06", false, 292);
        verifyLegacyStateControls("T06", true, 2);
        // Paired B1 behavior fingerprint on e577c891. The financial oracles remain in their fixture tests.
        assertEquals("12214408e0f7d9f0381ecd4be0a3f16c2f52d06271f4a14131509c22c182b30c",
                ApprovedAdmissions.originalDigest("compatibility", true), "Compare tax-compatibility.jsonl with the protected baseline");
        assertEquals("8c173c467367b64f76e8f991bb986abf087e890294702bae8b9a6f440f6d5f8c",
                ApprovedAdmissions.originalDigest("policy", true));
        assertEquals("b0499c5f60e025716d84bda3ea00fee47dd9e9827bd90e30b0e8b01584584d26",
                ApprovedAdmissions.originalDigest("capability", true));

        // Reconstruct B2-D separately, preserving every B2-D admission.
        assertEquals("679d7dd17717641e6f970caf4e9689a647ddffbfbcd604bd43a7f6a8482d2d12",
                ApprovedAdmissions.originalDigest("compatibility", false));
        assertEquals("72ef24f38a79bc1be7c20b9e79d97b68056b20027247d109e01ad854d5cbb89e",
                ApprovedAdmissions.originalDigest("policy", false));
        assertEquals("598900b69301a1ae8372595ea8560975b2274eb5aa2c0b2b989f8e50b080ef25",
                ApprovedAdmissions.originalDigest("capability", false));

        // Reverse only the seven V10 admissions to reconstruct the certified B2-E streams.
        assertEquals("340fef688aed1222b2e937b6b23d5cb131297af684e138b856b8e3f9aea66b33",
                ApprovedAdmissions.certifiedDigest("compatibility"));
        assertEquals("6d3b72fdc6d78f46a4a07d5b7bc82590ae18b6296fcac60136bedc6e0b50608b",
                ApprovedAdmissions.certifiedDigest("policy"));
        assertEquals("2a8729aedac1dd66a5c514c8776d463c1c5c6263818190f3d97fd49801ea97a4",
                ApprovedAdmissions.certifiedDigest("capability"));

        // Recover all three certified G1H-3 streams before checking the new live pins.
        assertEquals("62e07ab71e07e4742227e7c3f14de28b5639c9cc9e7950d5f10e065d5f0fe5fa",
                digest(Files.readString(MedicareComparison.reconstructed("compatibility"))));
        assertEquals("70ca55a57d0e2555b49fd9f94240d33f26e5862f777f99ebf8cf30751f590af8",
                digest(Files.readString(MedicareComparison.reconstructed("policy"))));
        assertEquals("3af2b706903112fecb440f1b6700f1eb88fb26beeda20a3dfa54689e59070fab",
                digest(Files.readString(MedicareComparison.reconstructed("capability"))));

        // Group D plus the predeclared Detailed NIIT admissions and reviewed diagnostics.
        assertEquals("7dee7d84d97bfbab24e19716350d785ab29bd1c0487b4657217d549e9490148f",
                digest(Files.readString(output)));
        assertEquals("1c8d29d19dba341c02126568dab83616f52d5754c7a6adcc58bade4eec8da2d9",
                digest(Files.readString(Path.of("target", "tax-policy.jsonl"))));
        assertEquals("68d7ce9cf4954c0a2abc6f146c655cb1412da71503dd91dd343b7ae1d6f4969a",
                digest(Files.readString(Path.of("target", "tax-capability.jsonl"))));
    }

    // Compare at the crosswalk's original Medicare revision. The live streams are pinned separately.
    private static void verifyLegacyStateControls(String pair, boolean arkansas, int count) throws Exception {
        var references = new HashMap<String, List<String>>();
        try (var lines = Files.lines(Path.of("TAX-CONFIG-B2-G-LEGACY-INDEPENDENT-PRESERVATION-CROSSWALK.csv"))) {
            lines.skip(1).map(ApprovedAdmissions::fields)
                    .filter(r -> r.get(6).equals(pair) && r.get(5).equals("AR") == arkansas)
                    .forEach(r -> assertNull(references.put(r.getFirst(), r)));
        }
        assertEquals(count, references.size());
        for (var line : Files.readAllLines(MedicareComparison.reconstructed("compatibility"))) {
            var row = JSON.readTree(line);
            var id = row.required("id").asText();
            var prior = references.remove(id);
            if (prior == null) continue;
            assertEquals(prior.get(1), row.required("fingerprint").asText(), id);
            assertEquals(prior.get(10), "V" + row.required("authority").asText(), id);
            assertEquals(prior.get(11), row.required("schema").asText(), id);
            assertEquals(prior.get(13), row.required("stamp").asText(), id);
            assertEquals(prior.get(14), row.required("inputDigest").asText(), id);
            assertEquals(prior.get(15), row.required("evidence").asText(), id);
            assertEquals(prior.get(16), row.required("ledgerDigest").asText(), id);
            assertEquals(prior.get(17), row.required("replay").asText(), id);
        }
        assertTrue(references.isEmpty(), references::toString);
    }

    private static void verifyAnnualControls(Path output, Set<String> t06) throws Exception {
        var reader = JSON.reader().with(com.fasterxml.jackson.databind.DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
        var rows = new HashMap<String, JsonNode>();
        for (var line : Files.readAllLines(output)) {
            var row = reader.readTree(line);
            rows.put(row.required("id").asText(), row);
        }
        assertEquals(3095, rows.size());
        assertEquals(1925, rows.values().stream().filter(r -> r.required("outcome").asText().equals("CALCULATED")).count());
        assertEquals(1170, rows.values().stream().filter(r -> r.required("outcome").asText().equals("EXPECTED_REFUSAL")).count());
        for (var id : ApprovedAdmissions.DETAILED_B.keySet()) {
            var detailed = rows.get(id);
            for (var route : List.of("L01", "I01")) {
                var federal = rows.get(id.replace("I05", route));
                assertEquals(federal.required("ledgerDigest"), detailed.required("ledgerDigest"), id);
                var control = federal.required("rows").deepCopy();
                assertTrue(control.get(0).required("off").asBoolean(), id);
                ((ObjectNode) control.get(0)).put("off", false);
                assertEquals(control, detailed.required("rows"), id);
            }
        }
        // L04 observes the same funded IRA draws with an explicit zero NIIT receipt.
        for (var id : ApprovedAdmissions.DETAILED_A.keySet()) {
            var independent = rows.get(id);
            var legacy = rows.get(id.replace("I05", "L04"));
            assertEquals(legacy.required("ledgerDigest"), independent.required("ledgerDigest"), id);
            var actual = independent.required("rows");
            assertEquals(2, actual.size(), id);
            for (int i = 0; i < actual.size(); i++) {
                var control = (ObjectNode) legacy.required("rows").get(i).deepCopy();
                assertEquals(0, control.required("niit").decimalValue().signum(), id);
                assertFalse(control.hasNonNull("bounded"), id);
                control.remove(List.of("status", "niit", "bounded"));
                assertEquals(control, actual.get(i), id);
                assertFalse(actual.get(i).required("off").asBoolean(), id);
            }
        }
        verifyEstimatorIntersection(rows);
        verifyDetailedNiit(rows, t06);
    }

    private static void verifyDetailedNiit(Map<String, JsonNode> rows, Set<String> t06) {
        assertEquals(123, t06.size());
        int strict = 0;
        int bounded = 0;
        int positive = 0;
        for (var id : t06) {
            if (!rows.get(id).has("rows")) continue;
            var actual = rows.get(id);
            var off = rows.get("I05" + id.substring(3));
            assertEquals(off.required("schema"), actual.required("schema"), id);
            assertEquals(4, actual.required("authority").asInt(), id);
            var years = actual.required("rows");
            boolean limited = years.get(0).hasNonNull("bounded");
            if (limited) bounded++;
            else strict++;
            boolean positiveTax = false;
            var control = off.required("rows").deepCopy();
            if (id.equals("I06-FL-positive") || id.equals("I06-FL-positivePension")) {
                control = rows.get(id.replace("I06", "I02")).required("rows").deepCopy();
                ((ObjectNode) control.get(0)).put("off", false);
                assertEquals(new BigDecimal("218.88"), years.get(0).required("niit").decimalValue());
            }
            var financial = years.deepCopy();
            for (var year : financial) {
                assertFalse(year.required("off").asBoolean(), id);
                assertEquals(limited, year.hasNonNull("bounded"), id);
                positiveTax |= year.required("niit").decimalValue().signum() > 0;
                if (!control.get(0).has("niit")) ((ObjectNode) year).remove(List.of("niit", "bounded", "status"));
            }
            assertTrue(control.equals((left, right) -> left.isNumber() && right.isNumber()
                    ? left.decimalValue().compareTo(right.decimalValue()) : left.equals(right) ? 0 : 1,
                    financial), id + " " + financial);
            if (positiveTax) positive++;
        }
        assertEquals(78, strict);
        assertEquals(18, bounded);
        assertEquals(2, positive);
    }

    // Compare every T04 attempt, including aliases, against T02 and T03. Also check T02 pension receipts against T01.
    private static void verifyEstimatorIntersection(Map<String, JsonNode> rows) {
        int strictAdmissions = 0;
        int refused = 0;
        var bounded = new HashSet<String>();
        for (var id : rows.keySet()) {
            if (!id.startsWith("I04")) continue;
            var actual = rows.get(id);
            // The unsuffixed T02 single already uses Advanced.
            var federal = rows.get(id.equals("I04adv-MI-single") ? "I02-MI-single" : "I02" + id.substring(3));
            var estimator = rows.get("I03" + id.substring(3));
            boolean modeled = federal.has("rows") && federal.required("rows").get(0).hasNonNull("niit");
            assertEquals(modeled && estimator.has("rows"), actual.has("rows"), () -> id + " " + actual.path("msg"));
            if (!actual.has("rows")) {
                refused++;
                continue;
            }
            if (ApprovedAdmissions.BOUNDED_PENSIONS.contains(id.substring(3))) {
                assertEquals("APPROVED_PENSION_BOUNDED", actual.required("registerClassification").asText(), id);
                bounded.add(id);
            } else if (ApprovedAdmissions.BOUNDED_ESTIMATOR.contains(id)) {
                assertEquals(10, federal.required("authority").asInt(), id);
                assertEquals("APPROVED_EST9_BOUNDED", actual.required("registerClassification").asText(), id);
                bounded.add(id);
            } else {
                strictAdmissions++;
            }
            var annual = actual.required("rows");
            assertEquals(estimator.required("rows").size(), annual.size(), id);
            assertEquals(federal.required("rows").size(), annual.size(), id);
            for (int i = 0; i < annual.size(); i++) {
                var year = (ObjectNode) annual.get(i);
                var counterpart = federal.required("rows").get(i);
                assertEquals(counterpart.required("status"), year.required("status"), id);
                assertEquals(counterpart.required("niit"), year.required("niit"), id);
                assertEquals(bounded.contains(id), year.hasNonNull("bounded"), id);
                assertEquals(counterpart.required("bounded"), year.required("bounded"), id);
                if (year.required("niit").decimalValue().signum() == 0) {
                    var comparable = year.deepCopy();
                    comparable.remove(List.of("status", "niit", "bounded"));
                    // Adding a zero-cent NIIT can change the scale of an exact zero federal total.
                    var expected = estimator.required("rows").get(i);
                    assertTrue(expected.equals((left, right) -> left.isNumber() && right.isNumber()
                                    ? left.decimalValue().compareTo(right.decimalValue()) : left.equals(right) ? 0 : 1,
                            comparable), () -> id + " expected " + expected + " vs " + comparable);
                } else if (bounded.contains(id)) {
                    assertTrue(Set.of("I04-FL-positive", "I04-FL-positivePension").contains(id), id);
                    var off = estimator.required("rows").get(i);
                    var tax = year.required("niit").decimalValue();
                    assertEquals(new BigDecimal("218.88"), tax);
                    for (var key : List.of("fed", "fund", "withdraw")) {
                        assertEquals(0, off.required(key).decimalValue().add(tax)
                                .compareTo(year.required(key).decimalValue()), key);
                    }
                    assertEquals(0, off.required("end").decimalValue().subtract(tax)
                            .compareTo(year.required("end").decimalValue()));
                    for (var key : List.of("fed", "state", "fund", "magi", "medicare", "end", "estate")) {
                        assertEquals(0, counterpart.required(key).decimalValue()
                                .compareTo(year.required(key).decimalValue()), key);
                    }
                } else {
                    assertEquals("I04-MI-positiveClean", id);
                    assertEquals(new BigDecimal("96146.66"), year.required("fund").decimalValue());
                    assertEquals(new BigDecimal("78325.2784"), year.required("fed").decimalValue());
                    assertEquals(new BigDecimal("17821.38"), year.required("state").decimalValue());
                }
            }
        }
        assertEquals(63, strictAdmissions);
        var expectedBounded = new HashSet<>(ApprovedAdmissions.BOUNDED_ESTIMATOR);
        ApprovedAdmissions.BOUNDED_PENSIONS.forEach(suffix -> expectedBounded.add("I04" + suffix));
        assertEquals(expectedBounded, bounded);
        assertEquals(18, bounded.size());
        assertEquals(24, refused);

        for (var id : ApprovedAdmissions.PENSIONS.keySet()) {
            var actual = rows.get(id).required("rows");
            var control = rows.get((id.startsWith("I02") ? "I01" : "I03") + id.substring(3)).required("rows");
            assertEquals(control.size(), actual.size(), id);
            for (int i = 0; i < actual.size(); i++) {
                var year = (ObjectNode) actual.get(i).deepCopy();
                assertEquals(year.required("agi"), year.required("magi"), id);
                var tax = year.required("niit").decimalValue();
                if (id.endsWith("positivePension")) {
                    assertEquals(new BigDecimal("218.88"), tax);
                    assertEquals(0, new BigDecimal("336000").compareTo(year.required("magi").decimalValue()));
                    continue;
                }
                assertEquals(0, tax.signum(), id);
                year.remove(List.of("status", "niit", "bounded"));
                assertTrue(control.get(i).equals((left, right) -> left.isNumber() && right.isNumber()
                                ? left.decimalValue().compareTo(right.decimalValue()) : left.equals(right) ? 0 : 1,
                        year), id + " " + year);
            }
        }
    }

    // This fixed register has one physical line per row and all fields quoted, including embedded JSON.
    static List<String> columns(String line) {
        assertTrue(line.startsWith("\"") && line.endsWith("\""));
        String escaped = line.substring(1, line.length() - 1).replace("\"\"", "\0");
        return Arrays.stream(escaped.split("\",\"", -1)).map(value -> value.replace('\0', '"')).toList();
    }

    private static void verify(Map<String, String> row, Map<String, Object> result, String id) {
        assertEquals(row.get("Actual outcome"), result.get("outcome"), () -> id + " " + result.get("msg"));
        if (result.containsKey("authority")) {
            if (id.startsWith("L03-FL-all18")) {
                assertEquals(CompleteProjectionSnapshot.FROZEN_ADVANCED_BOUNDED_NIIT_VERSION, result.get("authority"), id);
            }
            assertEquals(row.get("Calculation authority"), "V" + result.get("authority"), id);
            assertEquals(row.get("Annual schema"), result.get("schema").toString(), id);
            assertEquals(row.get("Authority detail"), result.get("stamp"), id);
            assertEquals(row.get("Ledger observation"), result.get("ledger"), id);
        } else {
            assertEquals(row.get("Refusal message"), result.getOrDefault("funding", result.get("msg")), id);
            if (!result.containsKey("funding")) {
                assertEquals(row.get("Notes"), result.get("result") + " / " + result.get("stage"), id);
            }
        }
        result.put("registerClassification", row.get("Restriction classification"));
    }

    private enum Admission { SUPPORTED, REFUSED, INVALID, FUNDING_FAILURE, EXECUTION_ERROR }

    private record Observation(String id, String intent, TaxCalculationOptions prospective, String readiness,
            String entry, Admission admission, Integer authority, Integer annualSchema) { }

    static final class Session implements AutoCloseable {
        final ApplicationController controller;

        Session(Path directory, boolean enabled) throws Exception {
            controller = new ApplicationController(new JsonRetirementPlanRepository(),
                    new JsonApplicationSettingsRepository(directory.resolve(enabled + ".json")),
                    new AnalysisResultStore(new JsonAnalysisSnapshotRepository(directory.resolve("history" + enabled))));
            controller.getSettingsService().savePreferences(ApplicationTheme.LIGHT, null, null, false,
                    FinancialCalculationMode.BASIC, enabled).toCompletableFuture().get();
        }

        // Unexecuted requests have no observation. Only an accepted role supplies actual authority.
        private Observation describe(TaxPolicyResolution.Fresh request, Map<String, Object> result) {
            var accepted = controller.getAcceptedProjectionSnapshot();
            var id = result.get("id").toString();
            String intent = request.independent().isPresent() ? "INDEPENDENT"
                    : request.intent() instanceof LegacyTaxPolicyCompatibility.Unresolved unresolved
                        ? unresolved.name() : request.rawMode().orElseThrow().name();
            var admission = switch (result.get("outcome").toString()) {
                case "CALCULATED" -> Admission.SUPPORTED;
                case "EXPECTED_REFUSAL" -> result.containsKey("funding") ? Admission.FUNDING_FAILURE
                        : "INVALID_INPUT".equals(result.get("registerClassification")) ? Admission.INVALID : Admission.REFUSED;
                case "EXECUTION_ERROR" -> Admission.EXECUTION_ERROR;
                default -> throw new AssertionError(id);
            };
            assertEquals(admission == Admission.SUPPORTED, accepted != null, id);
            if (accepted != null) {
                var history = TaxPolicyResolution.historical(accepted);
                assertEquals(request.rawMode(), history.rawMode(), id);
                assertEquals(request.independent(), history.independent(), id);
                assertEquals(result.get("inputDigest"), history.inputDigest(), id);
                assertEquals(result.get("stamp"), history.provenance(), id);
            }
            return new Observation(id, intent, request.prospective().orElseThrow(),
                    request.estimatorReadiness().map(Enum::name).orElse(ABSENT), result.get("entry").toString(),
                    admission, (Integer) result.get("authority"), (Integer) result.get("schema"));
        }

        Map<String, Object> observe(String id, CompatibilityFixtures.Scenario scenario) throws Exception {
            var p = scenario.plan();
            var result = new LinkedHashMap<String, Object>();
            result.put("id", id);
            result.put("mode", p.getFinancialCalculationMode());
            result.put("resolved", FinancialCalculationPolicy.resolved(p));
            result.put("independent", p.getIndependentTaxPolicy());
            result.put("preference", controller.getSettingsService().taxPreference());
            assertEquals(scenario.enabled(), controller.stateLocalIncomeTaxesEnabled());
            var residence = p.getPlanningAssumptions().getStateTaxAssumptions().jurisdiction();
            result.put("residence", residence);
            var document = CompleteProjectionSnapshot.freeze(p);
            result.put("planDigest", digest(document));
            result.put("fingerprint", digest(document + "|" + p.getBasicStateTaxEstimatorAssumptions()
                    + "|" + scenario.enabled()));
            controller.newPlan(p);
            String stage = "dispatch";
            Projection projection;
            try {
                ApplicationController.ControlledProjectionRun run = null;
                if (p.getIndependentTaxPolicy() != null) {
                    stage = "independent admission";
                    result.put("entry", "independent");
                    run = controller.beginIndependentTaxProjection();
                } else if (controller.selectsFreshBasicEstimate()) {
                    stage = "estimator admission";
                    result.put("entry", "estimator");
                    run = controller.beginBasicProjection();
                } else if (controller.usesControlledArkansasProjection()) {
                    stage = "Arkansas admission";
                    result.put("entry", "Arkansas");
                    run = controller.beginArkansasProjection(progress -> { });
                } else {
                    result.put("entry", !scenario.enabled() ? "federal"
                            : residence.usesNoGeneralIndividualIncomeTaxModel() ? "no general tax" : "individual state");
                }
                if (run != null) {
                    run.completion().handle((value, failure) -> null).toCompletableFuture().get(60, TimeUnit.SECONDS);
                    stage = "controlled execution/publication";
                    assertEquals("ACCEPTED", controller.finishControlledArkansasProjection(run).name(), id);
                }
                stage = "controller projection";
                projection = controller.getCurrentProjection();
            } catch (RuntimeException thrown) {
                Throwable failure = thrown;
                while (failure instanceof CompletionException && failure.getCause() != null) {
                    failure = failure.getCause();
                }
                assertNull(controller.getAcceptedProjectionSnapshot(), id);
                result.put("stage", stage);
                result.put("result", failure.getClass().getSimpleName());
                result.put("msg", failure.getMessage());
                String type = failure.getClass().getSimpleName();
                boolean knownRefusal = switch (type) {
                    case "IllegalArgumentException" -> failure.getMessage().startsWith("SEP, SIMPLE and the expanded")
                            || failure.getMessage().startsWith("Unsupported production state tax jurisdiction");
                    case "BasicProjectionUnavailable", "NiitUnsupportedInputException", "UnsupportedOperationException",
                            "SpousalIraRmdUnavailable", "Refusal", "SchedulingUnavailable", "StateTaxUnavailableException",
                            "UnsupportedExecutionException", "ArkansasProjectionUnavailableException" -> true;
                    default -> false;
                };
                result.put("outcome", knownRefusal ? "EXPECTED_REFUSAL" : "EXECUTION_ERROR");
                return result;
            }
            if (projection == null) {
                assertTrue(controller.getCurrentFundingFailure().isPresent(), id);
                assertNull(controller.getAcceptedProjectionSnapshot(), id);
                result.put("outcome", "EXPECTED_REFUSAL");
                result.put("funding", controller.getCurrentFundingFailure().toString());
                return result;
            }
            var snapshot = controller.getAcceptedProjectionSnapshot();
            assertNotNull(snapshot, id);
            result.put("outcome", "CALCULATED");
            result.put("authority", snapshot.version());
            result.put("schema", snapshot.annual().schemaVersion());
            result.put("stamp", snapshot.provenance());
            result.put("inputDigest", snapshot.inputDigest());
            result.put("ownerAccessible", snapshot.hasOwnerAccessibleSuccessors());
            result.put("taxableSuccession", snapshot.appliesTaxableSurvivorship());
            // Map.copyOf does not preserve Arkansas version-map iteration order across JVMs.
            String evidence = JSON.writer(com.fasterxml.jackson.databind.SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS)
                    .writeValueAsString(List.of(snapshot.annual(), snapshot.nonInvestable(), snapshot.summary(), snapshot.people()));
            result.put("evidence", digest(evidence));
            var ledger = CompatibilityLedger.capture(snapshot);
            result.put("ledger", ledger.observation());
            result.put("ledgerDigest", ledger.rowsDigest());
            var rows = annual(projection);
            result.put("rows", rows);
            result.put("replay", digest(JSON.writeValueAsString(annual(snapshot.restoreProjection()))));
            return result;
        }

        @Override
        public void close() throws InterruptedException {
            controller.getAnalysisParameters().drain(Duration.ofSeconds(10));
            controller.getAnalysisParameters().shutdown();
            controller.getAnalysisResults().drain(Duration.ofSeconds(10));
            controller.getAnalysisResults().shutdownAfterSuccessfulDrain();
            controller.getSettingsService().close();
        }
    }

    private static List<Map<String, Object>> annual(Projection projection) {
        var rows = new ArrayList<Map<String, Object>>();
        for (var y : projection.getYears()) {
            var row = new LinkedHashMap<String, Object>();
            rows.add(row);
            row.put("year", y.getCalendarYear());
            row.put("fed", y.getFederalIncomeTax());
            row.put("state", y.getStateIncomeTax());
            row.put("off", y.stateLocalTaxesDisabled());
            row.put("rmd", y.getRequiredMinimumDistribution());
            row.put("distributed", y.getRmdDistributedInProjection());
            row.put("conv", y.getRothConversion());
            row.put("primary", y.getPrimaryRothConversion());
            row.put("spouse", y.spouseRothConversion().orElse(null));
            row.put("fund", y.getTaxFundingWithdrawal());
            row.put("withdraw", y.getPortfolioWithdrawal());
            row.put("income", y.getGuaranteedIncome());
            row.put("agi", y.getAdjustedGrossIncome());
            row.put("magi", y.getModifiedAdjustedGrossIncome());
            row.put("medicare", y.getAnnualMedicarePremium());
            row.put("growth", y.getInvestmentGrowth());
            row.put("retained", y.getRetainedNonQualifiedAssetGrowth());
            row.put("retainedBalance", y.getEndingRetainedNonQualifiedAssets());
            row.put("end", y.getEndingInvestableAssets());
            row.put("estate", y.getAfterTaxEstateValue());
            row.put("balances", y.getEndingAccountSnapshots().stream().map(b -> b.getEndingBalance()).toList());
            row.put("debits", y.getIncomeSources().stream().filter(source -> source.account().isPresent())
                    .map(source -> List.of(source.kind(), source.purpose(), source.account().orElseThrow().type(),
                            source.account().orElseThrow().name(), source.account().orElseThrow().owner(),
                            source.owner().toString(), source.grossAmount())).toList());
            for (var source : y.getIncomeSources()) {
                source.niit().ifPresent(receipt -> {
                    row.put("niit", receipt.tax());
                    row.put("bounded", receipt.boundedExclusions());
                    row.put("status", receipt.filingStatus());
                });
            }
        }
        return rows;
    }
}
