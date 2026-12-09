package com.daviddunn.retirementplanner.domain.rmd;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;

/** The reviewed beneficiary factors used by the frozen federal IRA profile. */
public final class FrozenSingleLifeRmdTable {
    private static final String DIGEST = "292e292bea25888cbd887679af27e92e7626e1903158a3b76f18ab84eced8c94";
    private static final String RESOURCE = "/rules/rmd-single-life-v1.txt";

    private final String payload;
    private final List<BigDecimal> factors;

    @JsonCreator
    public FrozenSingleLifeRmdTable(@JsonProperty(value = "payload", required = true) String payload,
            @JsonProperty(value = "sha256", required = true) String sha256) {
        if (!DIGEST.equals(sha256) || payload == null || payload.length() > 4096
                || !DIGEST.equals(digest(payload.getBytes(StandardCharsets.UTF_8)))) {
            throw new IllegalArgumentException("Unverified frozen Single Life RMD table.");
        }
        this.payload = payload;
        factors = payload.lines().filter(line -> !line.startsWith("#") && !line.isBlank())
                .flatMap(line -> Arrays.stream(line.trim().split("\\s+"))).map(BigDecimal::new).toList();
        if (factors.size() != 121 || factors.stream().anyMatch(factor -> factor.signum() <= 0)) {
            throw new IllegalArgumentException("Invalid frozen Single Life RMD factors.");
        }
    }

    public static FrozenSingleLifeRmdTable captureBundled() {
        try (var stream = FrozenSingleLifeRmdTable.class.getResourceAsStream(RESOURCE)) {
            if (stream == null) throw new IllegalArgumentException("Bundled Single Life RMD table is unavailable.");
            return new FrozenSingleLifeRmdTable(new String(stream.readNBytes(4097), StandardCharsets.UTF_8), DIGEST);
        } catch (IOException failure) {
            throw new IllegalArgumentException("Cannot read bundled Single Life RMD table.", failure);
        }
    }

    @JsonProperty public String payload() { return payload; }
    @JsonProperty public String sha256() { return DIGEST; }

    BigDecimal divisor(int age) {
        if (age < 0) throw new IllegalArgumentException("A verified Single Life Table divisor is unavailable.");
        return factors.get(Math.min(age, 120));
    }

    private static String digest(byte[] content) {
        try {
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(content));
        } catch (NoSuchAlgorithmException unavailable) {
            throw new IllegalStateException("SHA-256 is unavailable.", unavailable);
        }
    }
}
