package com.daviddunn.retirementplanner.domain.projection;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import java.util.TreeMap;
import java.util.regex.Pattern;

import static org.junit.jupiter.api.Assertions.assertTrue;

class StateTaxArchitectureTest {
    private static final Path DOMAIN =
            Path.of("src/main/java/com/daviddunn/retirementplanner/domain");
    private static final Pattern GENERIC_TYPES = Pattern.compile(
            "(ProjectionEngine|ProjectedWithdrawalAllocator|FederalRetirement\\w*|SpousalIraRmdPolicy|"
                    + "TaxFundingCalculator|AnnualStateTaxPolicy)\\.java");
    private static final Pattern NON_CODE = Pattern.compile("/\\*[\\s\\S]*?\\*/|//[^\\r\\n]*|\"(?:\\\\.|[^\"\\\\])*\"");
    private static final Pattern STATE_REFERENCE = Pattern.compile(
            "\\b(?:Alabama|Alaska|Arizona|Arkansas|California|Colorado|Connecticut|Delaware|Florida|Georgia|Hawaii|Idaho|Illinois|Indiana|Iowa|Kansas|Kentucky|Louisiana|Maine|Maryland|Massachusetts|Michigan|Minnesota|Mississippi|Missouri|Montana|Nebraska|Nevada|NewHampshire|NewJersey|NewMexico|NewYork|NorthCarolina|NorthDakota|Ohio|Oklahoma|Oregon|Pennsylvania|RhodeIsland|SouthCarolina|SouthDakota|Tennessee|Texas|Utah|Vermont|Virginia|Washington|WestVirginia|Wisconsin|Wyoming)\\w*\\b|\\bStateTaxJurisdiction\\s*\\.\\s*(?:AL|AK|AZ|AR|CA|CO|CT|DE|FL|GA|HI|ID|IL|IN|IA|KS|KY|LA|ME|MD|MA|MI|MN|MS|MO|MT|NE|NV|NH|NJ|NM|NY|NC|ND|OH|OK|OR|PA|RI|SC|SD|TN|TX|UT|VT|VA|WA|WV|WI|WY)\\b|\\bcase\\s+(?:AL|AK|AZ|AR|CA|CO|CT|DE|FL|GA|HI|ID|IL|IN|IA|KS|KY|LA|ME|MD|MA|MI|MN|MS|MO|MT|NE|NV|NH|NJ|NM|NY|NC|ND|OH|OK|OR|PA|RI|SC|SD|TN|TX|UT|VT|VA|WA|WV|WI|WY)\\b");

    // Existing Arkansas control/proof, Florida historical retirement gates, Michigan context
    // transport and bracket-fill policy selection. Increases require architecture review.
    private static final String LEGACY_ALLOWANCE = """
            1 FederalRetirementIntegration.java StateTaxJurisdiction.FL
            2 ProjectionEngine.java ArkansasAnnualFunding
            13 ProjectionEngine.java ArkansasLowIncomeDiagnostic
            8 ProjectionEngine.java ArkansasProjectionUnavailableException
            11 ProjectionEngine.java ArkansasProjectionValidation
            7 ProjectionEngine.java ArkansasRecipientDiagnostic
            4 ProjectionEngine.java ArkansasRunControl
            3 ProjectionEngine.java ArkansasRunObserver
            4 ProjectionEngine.java ArkansasTaxIssue
            1 ProjectionEngine.java StateTaxJurisdiction.AR
            1 ProjectionEngine.java StateTaxJurisdiction.FL
            4 RothConversionBracketFillCalculator.java MichiganTaxContext
            1 RothConversionBracketFillCalculator.java StateTaxJurisdiction.AL
            1 RothConversionBracketFillCalculator.java StateTaxJurisdiction.GA
            1 RothConversionBracketFillCalculator.java StateTaxJurisdiction.KY
            1 RothConversionBracketFillCalculator.java StateTaxJurisdiction.MS
            1 RothConversionBracketFillCalculator.java StateTaxJurisdiction.OK
            1 SpousalIraRmdPolicy.java StateTaxJurisdiction.FL
            4 TaxFundingCalculator.java MichiganTaxContext
            """;

    @Test
    void genericFinancialExecutionDoesNotGainNamedStateDependencies() throws IOException {
        var allowance = new TreeMap<String, Integer>();
        for (String entry : LEGACY_ALLOWANCE.strip().split("\\R")) {
            String[] parts = entry.strip().split(" ", 2);
            allowance.put(parts[1], Integer.parseInt(parts[0]));
        }
        var actual = new TreeMap<String, Integer>();
        try (var paths = Files.walk(DOMAIN)) {
            for (Path source : paths.filter(StateTaxArchitectureTest::protectedSource).toList()) {
                var code = NON_CODE.matcher(Files.readString(source)).replaceAll(" ");
                var matches = STATE_REFERENCE.matcher(code);
                while (matches.find()) {
                    String dependency = source.getFileName() + " " + matches.group().replaceAll("\\s+", "");
                    actual.merge(dependency, 1, Integer::sum);
                }
            }
        }
        assertTrue(actual.keySet().stream().anyMatch(key -> key.startsWith("ProjectionEngine.java ")),
                "The ratchet must scan the existing projection engine");
        var unexpected = actual.entrySet().stream()
                .filter(entry -> entry.getValue() > allowance.getOrDefault(entry.getKey(), 0))
                .map(Map.Entry::toString).toList();
        assertTrue(unexpected.isEmpty(), () -> "New named-state dependencies require architecture review: " + unexpected);
    }

    private static boolean protectedSource(Path path) {
        if (!path.getFileName().toString().endsWith(".java")) {
            return false;
        }
        String module = DOMAIN.relativize(path).getName(0).toString();
        return module.equals("rmd") || module.equals("roth")
                || GENERIC_TYPES.matcher(path.getFileName().toString()).matches();
    }
}
