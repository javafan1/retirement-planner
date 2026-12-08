package com.daviddunn.retirementplanner.domain.rules;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.core.JsonFactory;
import com.fasterxml.jackson.core.StreamReadConstraints;
import com.fasterxml.jackson.core.StreamReadFeature;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.MapperFeature;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.LocalDate;
import java.util.EnumSet;
import java.util.HexFormat;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;

/** Exact, validated government inputs for the Basic estimated execution policy. */
public final class BasicEstimatedGovernmentRules {
    private static final String FORMAT = "government-rules-utf8-json-v1";
    private static final int MAX_BYTES = 64 * 1024;
    private static final JsonMapper JSON = JsonMapper.builder(JsonFactory.builder()
            .streamReadConstraints(StreamReadConstraints.builder()
                    .maxDocumentLength(MAX_BYTES).maxNestingDepth(16).maxNumberLength(64).build())
            .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build())
            .addModule(new JavaTimeModule())
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS)
            .enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
            .enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES)
            .enable(DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS)
            .disable(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
            .disable(MapperFeature.ALLOW_COERCION_OF_SCALARS)
            .build();

    private final String payload;
    private final String sha256;
    private final GovernmentRules rules;

    @JsonCreator
    public BasicEstimatedGovernmentRules(@JsonProperty(value = "format", required = true) String format,
            @JsonProperty(value = "payload", required = true) String payload,
            @JsonProperty(value = "sha256", required = true) String sha256) {
        if (!FORMAT.equals(format) || sha256 == null || !sha256.matches("[0-9a-f]{64}")) {
            throw new IllegalArgumentException("Unsupported Basic government rules format or SHA-256 identity.");
        }
        var bytes = encode(payload);
        if (!digest(bytes).equals(sha256)) {
            throw new IllegalArgumentException("Frozen Basic government rules SHA-256 mismatch.");
        }
        try {
            validateNumberBounds(bytes);
            rules = JSON.readValue(bytes, GovernmentRules.class);
            validate(rules);
        } catch (IOException | NullPointerException invalid) {
            throw new IllegalArgumentException("Invalid frozen Basic government rules.", invalid);
        }
        this.payload = payload;
        this.sha256 = sha256;
    }

    public static BasicEstimatedGovernmentRules capture(byte[] content) {
        if (content == null || content.length == 0 || content.length > MAX_BYTES) {
            throw new IllegalArgumentException("Missing or oversized Basic government rules payload.");
        }
        var bytes = content.clone();
        try {
            var text = StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString();
            return new BasicEstimatedGovernmentRules(FORMAT, text, digest(bytes));
        } catch (CharacterCodingException invalid) {
            throw new IllegalArgumentException("Basic government rules require valid UTF-8.", invalid);
        }
    }

    /** Select the current bundled inputs only for a new freeze. Restoration uses the retained payload. */
    public static BasicEstimatedGovernmentRules captureBundled() {
        try (var stream = BasicEstimatedGovernmentRules.class.getResourceAsStream("/rules/government-rules-2026.json")) {
            if (stream == null) throw new IllegalArgumentException("Basic government rules resource is unavailable.");
            return capture(stream.readNBytes(MAX_BYTES + 1));
        } catch (IOException invalid) {
            throw new IllegalArgumentException("Unable to read Basic government rules.", invalid);
        }
    }

    @JsonProperty public String format() { return FORMAT; }
    @JsonProperty public String payload() { return payload; }
    @JsonProperty public String sha256() { return sha256; }

    public GovernmentRules rules() { return rules; }

    @Override
    public boolean equals(Object other) {
        return other instanceof BasicEstimatedGovernmentRules frozen
                && sha256.equals(frozen.sha256) && payload.equals(frozen.payload);
    }

    @Override
    public int hashCode() {
        return sha256.hashCode();
    }

    private static byte[] encode(String payload) {
        if (payload == null || payload.isEmpty() || payload.length() > MAX_BYTES) {
            throw new IllegalArgumentException("Missing or oversized Basic government rules payload.");
        }
        try {
            var encoded = StandardCharsets.UTF_8.newEncoder().encode(CharBuffer.wrap(payload));
            if (encoded.remaining() > MAX_BYTES) throw new IllegalArgumentException("Oversized Basic government rules payload.");
            var bytes = new byte[encoded.remaining()];
            encoded.get(bytes);
            return bytes;
        } catch (CharacterCodingException invalid) {
            throw new IllegalArgumentException("Basic government rules require valid UTF-8.", invalid);
        }
    }

    private static String digest(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("SHA-256 is unavailable.", unavailable);
        }
    }

    private static void validateNumberBounds(byte[] bytes) throws IOException {
        try (var parser = JSON.createParser(bytes)) {
            while (parser.nextToken() != null) {
                if (parser.currentToken().isNumeric()) {
                    var amount = parser.getDecimalValue();
                    if (amount.precision() > 24 || Math.abs((long) amount.scale()) > 12) {
                        throw new IllegalArgumentException("Unsupported Basic government rule number precision.");
                    }
                }
            }
        }
    }

    private static void validate(GovernmentRules rules) {
        if (!"2026.1".equals(rules.getRulesVersion()) || rules.getTaxYear() != 2026
                || !LocalDate.of(2026, 1, 1).equals(rules.getEffectiveDate())) {
            throw new IllegalArgumentException("Unsupported Basic government rules release or effective date.");
        }
        var federalStatuses = EnumSet.noneOf(FilingStatus.class);
        for (var federal : rules.getFederalTaxRules()) {
            if (!federalStatuses.add(federal.getFilingStatus())) {
                throw new IllegalArgumentException("Duplicate federal filing status.");
            }
            var next = BigDecimal.ZERO;
            for (var bracket : federal.getTaxBrackets()) {
                if (next == null || next.compareTo(bracket.getLowerBound()) != 0) {
                    throw new IllegalArgumentException("Federal tax brackets must be contiguous.");
                }
                next = bracket.getUpperBound();
            }
            if (next != null) throw new IllegalArgumentException("Federal brackets require an open-ended top tier.");
        }
        var medicareStatuses = rules.getIrmaaRules().getBrackets().stream()
                .map(IrmaaBracket::getFilingStatus).collect(Collectors.toSet());
        var socialSecurity = rules.getSocialSecurityTaxRules().stream()
                .map(SocialSecurityTaxRules::getFilingStatus).toList();
        var rmdAges = rules.getRmdRules().getUniformLifetimeTable().stream()
                .map(RmdLifeExpectancyFactor::getAge).toList();
        if (!federalStatuses.equals(EnumSet.allOf(FilingStatus.class))
                || !medicareStatuses.equals(EnumSet.of(FilingStatus.SINGLE, FilingStatus.MARRIED_FILING_JOINTLY))
                || !hasExactly(socialSecurity, EnumSet.complementOf(EnumSet.of(FilingStatus.MARRIED_FILING_SEPARATELY)))
                || !hasExactly(rmdAges, IntStream.rangeClosed(72, 120).boxed().collect(Collectors.toSet()))) {
            throw new IllegalArgumentException("Incomplete or duplicate Basic government rules coverage.");
        }
        validateRmdCohorts(rules.getRmdRules().getStartingAgeRules());
    }

    private static void validateRmdCohorts(List<RmdStartingAgeRule> cohorts) {
        LocalDate next = null;
        for (int index = 0; index < cohorts.size(); index++) {
            var cohort = cohorts.get(index);
            var min = cohort.getMinimumBirthDate();
            var max = cohort.getMaximumBirthDate();
            if (cohort.getMinimumBirthYear() != null) min = LocalDate.of(cohort.getMinimumBirthYear(), 1, 1);
            if (cohort.getMaximumBirthYear() != null) max = LocalDate.of(cohort.getMaximumBirthYear(), 12, 31);
            if (!java.util.Objects.equals(min, next) || (max == null) != (index == cohorts.size() - 1)
                    || cohort.getRmdStartingAge() < 70 || cohort.getRmdStartingAge() > 120) {
                throw new IllegalArgumentException("Incomplete or overlapping Basic RMD birth cohorts.");
            }
            next = max == null ? null : max.plusDays(1);
        }
    }

    private static <T> boolean hasExactly(List<T> values, Set<T> required) {
        return values.size() == required.size() && required.containsAll(values);
    }
}
