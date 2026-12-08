package com.daviddunn.retirementplanner.domain.tax;

import com.daviddunn.retirementplanner.domain.rules.FilingStatus;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.Map;
import java.util.Objects;

/** Verified content for the supported, non-indexed NIIT rule revision. */
public final class FrozenNiitRules {
    public static final String FORMAT = "niit-2013-v1";
    private static final String DIGEST = "3fab782a08921243fea5a55e1da94f8ab94cb666e26f24eb5dec405dcdb6956c";
    private static final int MAX_BYTES = 4096;

    private record Rules(String version, int firstTaxYear, BigDecimal rate, Map<FilingStatus, BigDecimal> thresholds) { }

    private final String payload;
    private final Rules rules;

    @com.fasterxml.jackson.annotation.JsonCreator
    public FrozenNiitRules(@JsonProperty(value = "format", required = true) String format,
            @JsonProperty(value = "payload", required = true) String payload,
            @JsonProperty(value = "sha256", required = true) String sha256) {
        if (!FORMAT.equals(format) || !DIGEST.equals(sha256) || payload == null || payload.length() > MAX_BYTES) {
            throw new IllegalArgumentException("Missing or unsupported frozen NIIT rules.");
        }
        var bytes = payload.getBytes(StandardCharsets.UTF_8);
        if (!DIGEST.equals(digest(bytes))) {
            throw new IllegalArgumentException("Frozen NIIT rules SHA-256 mismatch.");
        }
        try {
            rules = new ObjectMapper().readValue(bytes, Rules.class);
        } catch (IOException invalid) {
            throw new IllegalArgumentException("Invalid frozen NIIT rules.", invalid);
        }
        this.payload = payload;
    }

    public static FrozenNiitRules captureBundled() {
        try (var stream = FrozenNiitRules.class.getResourceAsStream("/rules/niit-2013-v1.json")) {
            if (stream == null) throw new IllegalArgumentException("NIIT rules resource is unavailable.");
            return new FrozenNiitRules(FORMAT, new String(stream.readNBytes(MAX_BYTES + 1), StandardCharsets.UTF_8), DIGEST);
        } catch (IOException invalid) {
            throw new IllegalArgumentException("Unable to read NIIT rules.", invalid);
        }
    }

    private static String digest(byte[] bytes) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("SHA-256 is unavailable.", unavailable);
        }
    }

    @JsonProperty public String format() { return FORMAT; }
    @JsonProperty public String payload() { return payload; }
    @JsonProperty public String sha256() { return DIGEST; }

    public int firstTaxYear() { return rules.firstTaxYear(); }
    public BigDecimal rate() { return rules.rate(); }
    public BigDecimal threshold(FilingStatus status) { return Objects.requireNonNull(rules.thresholds().get(status)); }

    @Override public boolean equals(Object other) {
        return other instanceof FrozenNiitRules frozen && payload.equals(frozen.payload);
    }

    @Override public int hashCode() { return payload.hashCode(); }
}
