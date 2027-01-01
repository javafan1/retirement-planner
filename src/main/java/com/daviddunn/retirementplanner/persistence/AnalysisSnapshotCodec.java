package com.daviddunn.retirementplanner.persistence;

import com.daviddunn.retirementplanner.app.socialsecurity.results.*;
import com.fasterxml.jackson.core.*;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import java.io.*;
import java.security.*;
import java.util.*;
import java.util.zip.*;
import java.util.logging.Logger;

/** Explicit kind-dispatched v1 codec; unsupported families are refused, never partially serialized. */
public final class AnalysisSnapshotCodec {
    public static final int MAX_RAW_BYTES = 32 * 1024 * 1024;
    public static final int MAX_COMPRESSED_BYTES = 16 * 1024 * 1024;
    public static final int MAX_TOKENS = 2_000_000;
    public static final int MAX_ARRAYS = 100_000;
    public static final int MAX_DEPTH = 80;
    public static final int MAX_STRING_LENGTH = 256_000;
    // Exact compounded/weighted BigDecimals can exceed the former 1,024-character cap.
    // This remains bounded independently of the unchanged total document limits.
    public static final int MAX_NUMBER_LENGTH = 4096;
    private static final Logger LOG = Logger.getLogger(AnalysisSnapshotCodec.class.getName());
    private final ObjectMapper mapper;
    private final ObjectMapper exactTrees;
    private final ObjectMapper legacySocialSecurityMapper;

    public AnalysisSnapshotCodec() {
        var factory = JsonFactory.builder().streamReadConstraints(StreamReadConstraints.builder()
                .maxNestingDepth(MAX_DEPTH).maxStringLength(MAX_STRING_LENGTH).maxNumberLength(MAX_NUMBER_LENGTH).build())
                .enable(StreamReadFeature.STRICT_DUPLICATE_DETECTION).build();
        mapper = new ObjectMapper(factory).registerModule(new JavaTimeModule());
        mapper.enable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES);
        mapper.enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);
        mapper.enable(DeserializationFeature.FAIL_ON_NUMBERS_FOR_ENUMS);
        mapper.enable(DeserializationFeature.FAIL_ON_NULL_FOR_PRIMITIVES);
        mapper.enable(DeserializationFeature.FAIL_ON_MISSING_CREATOR_PROPERTIES);
        mapper.disable(MapperFeature.ALLOW_COERCION_OF_SCALARS);
        mapper.enable(SerializationFeature.ORDER_MAP_ENTRIES_BY_KEYS);
        mapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
        mapper.disable(SerializationFeature.WRITE_DURATIONS_AS_TIMESTAMPS);
        var families = new com.fasterxml.jackson.databind.module.SimpleModule();
        families.addDeserializer(AnalysisPayload.class, new JsonDeserializer<AnalysisPayload>() {
            @Override public AnalysisPayload deserialize(JsonParser parser, DeserializationContext context) throws IOException {
                var kind = (AnalysisKind) context.getAttribute("snapshot-kind");
                if (kind != null && kind.isMonteCarlo())
                    return context.readValue(parser, com.daviddunn.retirementplanner.app.montecarlo.MonteCarloSnapshot.class);
                if (kind == AnalysisKind.COUPLE_SOCIAL_SECURITY)
                    return context.readValue(parser, CoupleSocialSecuritySnapshot.class);
                if (kind == AnalysisKind.COUPLE_EXHAUSTIVE)
                    return context.readValue(parser, ExhaustiveSnapshot.class);
                if (kind == AnalysisKind.COUPLE_QUICK)
                    return context.readValue(parser, QuickComparisonSnapshot.class);
                if (kind == AnalysisKind.INDIVIDUAL_DETERMINISTIC)
                    return context.readValue(parser, IndividualDeterministicSnapshot.class);
                if (kind != AnalysisKind.COUPLE_WEIGHTED && kind != AnalysisKind.INDIVIDUAL_WEIGHTED
                        && kind != AnalysisKind.INDIVIDUAL_SOCIAL_SECURITY)
                    throw new IOException("Unsupported analysis payload family.");
                // Decode one nested value; the enclosing ObjectReader enforces document trailing tokens.
                return context.readValue(parser, WeightedSnapshots.Payload.class);
            }
        });
        mapper.registerModule(families);
        exactTrees = mapper.copy().enable(DeserializationFeature.USE_BIG_DECIMAL_FOR_FLOATS);
        exactTrees.setNodeFactory(com.fasterxml.jackson.databind.node.JsonNodeFactory.withExactBigDecimals(true));
        legacySocialSecurityMapper = mapper.copy().addMixIn(
                com.daviddunn.retirementplanner.domain.socialsecurity.analysis.SocialSecurityStrategyRequest.class,
                LegacySocialSecurityStrategyRequest.class);
    }

    @com.fasterxml.jackson.annotation.JsonIgnoreProperties("benefitReductionPolicy")
    private abstract static class LegacySocialSecurityStrategyRequest { }

    public record Content(AnalysisPayload payload, SnapshotContext context,
            @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
            ConditionalBenefitAnalysisExecution benefitExecution,
            @com.fasterxml.jackson.annotation.JsonInclude(com.fasterxml.jackson.annotation.JsonInclude.Include.NON_NULL)
            ArkansasAnalysisProvenance arkansasExecution) { }
    public String digest(AnalysisPayload payload, SnapshotContext context) {
        return digest(payload, context, mapper);
    }
    public String digest(AnalysisPayload payload, SnapshotContext context, ConditionalBenefitAnalysisExecution benefits) {
        return digest(payload, context, benefits, null);
    }
    public String digest(AnalysisPayload payload, SnapshotContext context, ConditionalBenefitAnalysisExecution benefits,
            ArkansasAnalysisProvenance arkansas) {
        return digestContent(new Content(payload, context, benefits, arkansas), mapper);
    }

    private String digest(AnalysisPayload payload, SnapshotContext context, ObjectMapper writer) {
        return digestContent(new Content(payload, context, null, null), writer);
    }
    private String digestContent(Content content, ObjectMapper writer) {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            try (var output = new DigestOutputStream(OutputStream.nullOutputStream(), digest)) {
                writer.writeValue(content.payload() instanceof com.daviddunn.retirementplanner.app.montecarlo.MonteCarloSnapshot
                        || content.payload() instanceof QuickComparisonSnapshot || content.payload() instanceof IndividualDeterministicSnapshot ? limited(output) : output,
                        content);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (IOException | NoSuchAlgorithmException e) { throw new IllegalArgumentException("Invalid snapshot content.", e); }
    }
    public static String sha256(byte[] bytes) {
        try { return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes)); }
        catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }
    /** Canonical bounded content digest for the versioned Arkansas execution proof. */
    public String executionDigest(Object value) {
        try {
            var digest = MessageDigest.getInstance("SHA-256");
            try (var output = limited(new DigestOutputStream(OutputStream.nullOutputStream(), digest))) {
                mapper.writeValue(output, value);
            }
            return HexFormat.of().formatHex(digest.digest());
        } catch (IOException | NoSuchAlgorithmException failure) {
            throw new IllegalArgumentException("Arkansas execution exceeded its canonical evidence budget.", failure);
        }
    }

    /** Worker admission leaves room for the launcher envelope and its frozen comparison rows. */
    public void requireArkansasArchiveCapacity(AnalysisPayload payload, ArkansasAnalysisProvenance provenance) {
        try {
            var buffer = new ByteArrayOutputStream(8192);
            try (var output = limited(buffer)) {
                mapper.writeValue(output, new Content(payload, null, null, provenance));
            }
            var raw = buffer.toByteArray();
            if (raw.length > MAX_RAW_BYTES - 4 * 1024 * 1024) {
                throw new IOException("Analysis data leaves too little room for its retained report context.");
            }
            checkDocument(raw, MAX_TOKENS - 250_000, MAX_ARRAYS - 8_192);
            if (compress(raw).bytes().length > MAX_COMPRESSED_BYTES - 2 * 1024 * 1024)
                throw new IOException("Analysis data leaves too little compressed room for its retained report context.");
        } catch (IOException failure) {
            throw new IllegalArgumentException(
                    "Arkansas analysis exceeded its retained document budget. Previous successful results were retained.", failure);
        }
    }
    public byte[] raw(AnalysisSnapshot snapshot) throws IOException {
        try { validate(snapshot); }
        catch (Exception failure) { throw AnalysisSnapshotSaveException.at(AnalysisSnapshotSaveException.Stage.DTO_VALIDATION, -1, -1, failure); }
        byte[] raw;
        try {
            ObjectMapper snapshotMapper = usesLegacySocialSecurityRequestShape(snapshot)
                    ? legacySocialSecurityMapper : mapper;
            if (snapshot.kind() == AnalysisKind.COUPLE_EXHAUSTIVE) {
                com.fasterxml.jackson.databind.node.ObjectNode tree = exactTrees.valueToTree(snapshot);
                tree.set("payload", new ExhaustiveSnapshotInterning(exactTrees).encode(
                        (com.fasterxml.jackson.databind.node.ObjectNode) tree.get("payload")));
                raw = exactTrees.writeValueAsBytes(tree);
            } else if (snapshot.kind().isMonteCarlo() || snapshot.kind() == AnalysisKind.COUPLE_QUICK
                    || snapshot.kind() == AnalysisKind.INDIVIDUAL_DETERMINISTIC) raw = boundedMonteCarloBytes(snapshot);
            else raw = snapshotMapper.writeValueAsBytes(snapshot);
        }
        catch (Exception failure) { throw AnalysisSnapshotSaveException.at(AnalysisSnapshotSaveException.Stage.SERIALIZATION, -1, -1, failure); }
        if (snapshot.kind() == AnalysisKind.COUPLE_EXHAUSTIVE && (raw.length > MAX_RAW_BYTES
                || Boolean.getBoolean("retirementplanner.snapshot.sizeDiagnostics"))) {
            try { LOG.warning("Exhaustive snapshot size breakdown: " + AnalysisSnapshotSizeDiagnostics.measure(raw)); }
            catch (Exception diagnosticFailure) {
                LOG.warning("Exhaustive snapshot size breakdown unavailable: category=" + diagnosticFailure.getClass().getSimpleName()
                        + " rawBytes=" + raw.length + " maxRawBytes=" + MAX_RAW_BYTES);
            }
        }
        if (raw.length > MAX_RAW_BYTES) throw new AnalysisSnapshotSaveException(AnalysisSnapshotSaveException.Stage.SIZE_LIMIT,
                raw.length, -1, new IOException("Snapshot exceeds the uncompressed size limit."));
        try { checkDocument(raw); }
        catch (IOException failure) {
            throw AnalysisSnapshotSaveException.at(AnalysisSnapshotSaveException.Stage.SIZE_LIMIT, raw.length, -1, failure);
        }
        return raw;
    }
    public record Encoded(byte[] bytes, int rawBytes) { }
    /** MC encoding stops before allocating an oversized byte document; legacy encodings are untouched. */
    private byte[] boundedMonteCarloBytes(AnalysisSnapshot snapshot) throws IOException {
        var bytes = new ByteArrayOutputStream(8192);
        try (var output = limited(bytes)) { mapper.writeValue(output, snapshot); }
        catch (IOException failure) {
            for (Throwable cause = failure; cause != null; cause = cause.getCause())
                if (cause instanceof AnalysisSnapshotSaveException limit) throw limit;
            throw failure;
        }
        return bytes.toByteArray();
    }
    private static OutputStream limited(OutputStream delegate) {
        return new OutputStream() {
            private long count;
            private void reserve(int length) throws IOException {
                if (length > MAX_RAW_BYTES - count) throw new AnalysisSnapshotSaveException(AnalysisSnapshotSaveException.Stage.SIZE_LIMIT,
                        MAX_RAW_BYTES + 1L, -1, new IOException("Snapshot exceeds the uncompressed size limit."));
                count += length;
            }
            @Override public void write(int value) throws IOException { reserve(1); delegate.write(value); }
            @Override public void write(byte[] bytes, int offset, int length) throws IOException { reserve(length); delegate.write(bytes, offset, length); }
            @Override public void flush() throws IOException { delegate.flush(); }
            @Override public void close() throws IOException { delegate.close(); }
        };
    }
    public byte[] encode(AnalysisSnapshot snapshot) throws IOException {
        return encodeMeasured(snapshot).bytes();
    }
    public Encoded encodeMeasured(AnalysisSnapshot snapshot) throws IOException {
        return compress(raw(snapshot));
    }
    /** Package-local document operations for explicit DTO codecs; no additional analysis kind is enabled. */
    /** Bounded standard-projection output; existing analyzer/document encodings remain unchanged. */
    Encoded encodeProjectionDocument(Object document) throws IOException {
        var bytes = new ByteArrayOutputStream(8192);
        try (var output = limited(bytes)) { mapper.writeValue(output, document); }
        byte[] raw = bytes.toByteArray();
        checkDocument(raw);
        return compress(raw);
    }
    Encoded encodeDocument(Object document) throws IOException {
        byte[] raw = mapper.writeValueAsBytes(document);
        if (raw.length > MAX_RAW_BYTES) throw new IOException("Uncompressed snapshot is too large.");
        checkDocument(raw);
        return compress(raw);
    }
    <T> T decodeDocument(byte[] compressed, Class<T> explicitlyAllowedType) throws IOException {
        return decodeDocument(compressed, explicitlyAllowedType, null);
    }

    <T> T decodeDocument(byte[] compressed, Class<T> explicitlyAllowedType, PlanSaveDiagnostics diagnostics) throws IOException {
        var raw = readDocument(compressed);
        if (explicitlyAllowedType == com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.class) {
            var root = exactTrees.readTree(raw);
            int version = root.path("version").isIntegralNumber() ? root.path("version").intValue() : 0;
            if (diagnostics != null) {
                var schema = root.path("annual").path("schemaVersion");
                diagnostics.projectionVersion(version, schema.isIntegralNumber() ? schema.intValue() : 0,
                        root.path("provenance").textValue());
            }
            if (com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.isFrozenAdvancedIraVersion(version)) {
                var input = root.path("inputsDocument");
                var digest = root.path("inputDigest");
                if (!input.isTextual() || !digest.isTextual()
                        || !com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.digest(input.textValue()).equals(digest.textValue())) {
                    throw new IOException("Frozen federal IRA projection input digest mismatch.");
                }
                try {
                    var frozen = com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot
                            .FrozenAdvancedIraInputs.decode(version, input.textValue());
                    return mapper.readerFor(explicitlyAllowedType)
                            .withAttribute(com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules.class, frozen.niitRules())
                            .withAttribute(com.daviddunn.retirementplanner.domain.tax.BoundedNiitAuthority.class,
                                    version == com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.FROZEN_ADVANCED_BOUNDED_NIIT_VERSION)
                            .withAttribute(com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.class,
                                    com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.ON)
                            .readValue(raw);
                } catch (IllegalArgumentException invalid) {
                    throw new IOException("Invalid frozen federal IRA projection.", invalid);
                }
            }
            if (com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.isIndependentVersion(version)) {
                var input = root.path("inputsDocument");
                var digest = root.path("inputDigest");
                if (!input.isTextual() || !digest.isTextual() ||
                        !com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot.digest(input.textValue()).equals(digest.textValue())) {
                    throw new IOException("Independent projection input digest mismatch.");
                }
                try {
                    var frozen = com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot
                            .FrozenIndependentTaxInputs.decode(input.textValue());
                    if (version != frozen.snapshotVersion()) throw new IOException("Independent authority mismatch.");
                    return mapper.readerFor(explicitlyAllowedType)
                            .withAttribute(com.daviddunn.retirementplanner.domain.tax.IndependentPlanTaxPolicy.class,
                                    frozen.niitRules() != null && frozen.plan().getIndependentTaxPolicy().detailedRequested())
                            .withAttribute(com.daviddunn.retirementplanner.domain.tax.BoundedNiitAuthority.class,
                                    frozen.usesBoundedNiit())
                            .withAttribute(com.daviddunn.retirementplanner.domain.tax.FrozenNiitRules.class, frozen.niitRules())
                            .withAttribute(com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.class,
                                    frozen.niitRules() == null ? com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.OFF
                                            : com.daviddunn.retirementplanner.domain.tax.NiitCalculationMode.ON)
                            .readValue(raw);
                } catch (IllegalArgumentException invalid) {
                    throw new IOException("Invalid frozen independent tax projection.", invalid);
                }
            }
        }
        return mapper.readValue(raw, explicitlyAllowedType);
    }
    private Encoded compress(byte[] raw) throws IOException {
        var output = new ByteArrayOutputStream();
        try (var gzip = new GZIPOutputStream(output)) { gzip.write(raw); }
        catch (Exception failure) { throw AnalysisSnapshotSaveException.at(AnalysisSnapshotSaveException.Stage.COMPRESSION, raw.length, output.size(), failure); }
        if (output.size() > MAX_COMPRESSED_BYTES) throw new AnalysisSnapshotSaveException(AnalysisSnapshotSaveException.Stage.SIZE_LIMIT,
                raw.length, output.size(), new IOException("Snapshot exceeds the compressed size limit."));
        return new Encoded(output.toByteArray(), raw.length);
    }
    public AnalysisSnapshot decode(byte[] compressed) throws IOException {
        byte[] raw = readDocument(compressed);
        return decodeSnapshot(raw);
    }
    /** For identification only after strict document decoding has rejected the component. */
    JsonNode rejectedProjectionDocument(byte[] compressed) throws IOException {
        return exactTrees.readTree(readDocument(compressed));
    }

    private byte[] readDocument(byte[] compressed) throws IOException {
        if (compressed.length > MAX_COMPRESSED_BYTES) throw new IOException("Compressed snapshot is too large.");
        byte[] raw;
        try (var gzip = new GZIPInputStream(new ByteArrayInputStream(compressed))) {
            raw = gzip.readNBytes(MAX_RAW_BYTES + 1);
        }
        if (raw.length > MAX_RAW_BYTES) throw new IOException("Uncompressed snapshot is too large.");
        checkDocument(raw);
        return raw;
    }
    private AnalysisSnapshot decodeSnapshot(byte[] raw) throws IOException {
        // Schema check is independent of financial compatibility. Never rewrite an unknown schema.
        var tree = exactTrees.readTree(raw);
        if (tree == null || tree.path("schemaVersion").asInt(-1) != AnalysisSnapshot.SCHEMA)
            throw new IOException("Unsupported analysis snapshot schema; the file was preserved.");
        for (String key : List.of("planId", "runId", "originPlanId")) {
            if (key.equals("originPlanId") && tree.path(key).isNull()) continue;
            try { com.daviddunn.retirementplanner.domain.model.RetirementPlan.validatedPlanId(tree.path(key).asText()); }
            catch (IllegalArgumentException malformed) { throw new IOException("Invalid snapshot identity.", malformed); }
        }
        try {
            var kind = AnalysisKind.valueOf(tree.path("kind").asText());
            AnalysisSnapshot snapshot;
            boolean legacySocialSecurityRequest = kind == AnalysisKind.COUPLE_SOCIAL_SECURITY
                    && supplyLegacyReductionPolicyDefault(tree);
            if (kind == AnalysisKind.COUPLE_EXHAUSTIVE) {
                // Exact decimal tree parsing is scoped to this wire representation; legacy families are untouched.
                var exact = (com.fasterxml.jackson.databind.node.ObjectNode) tree;
                if (exact.path("payload").has("exhaustiveRepresentation")) {
                    exact.set("payload", new ExhaustiveSnapshotInterning(exactTrees).decode(
                            (com.fasterxml.jackson.databind.node.ObjectNode) exact.get("payload")));
                }
                // Traverse shared immutable values directly: never materialize an expanded JSON byte document.
                try (var parser = exact.traverse(exactTrees)) {
                    snapshot = mapper.readerFor(AnalysisSnapshot.class).withAttribute("snapshot-kind", kind).readValue(parser);
                }
            } else if (kind.isMonteCarlo()) {
                snapshot = mapper.readerFor(AnalysisSnapshot.class).without(DeserializationFeature.ACCEPT_FLOAT_AS_INT)
                        .withAttribute("snapshot-kind", kind).readValue(raw);
            } else if (legacySocialSecurityRequest) {
                try (var parser = tree.traverse(exactTrees)) {
                    snapshot = mapper.readerFor(AnalysisSnapshot.class).withAttribute("snapshot-kind", kind).readValue(parser);
                }
            } else snapshot = mapper.readerFor(AnalysisSnapshot.class).withAttribute("snapshot-kind", kind).readValue(raw);
            validate(snapshot);
            return snapshot;
        } catch (RuntimeException e) { throw new IOException("Invalid analysis snapshot; the file was preserved.", e); }
    }

    /** Adds only the default for the known v1 couple-SS request field introduced after v1 snapshots existed. */
    private static boolean supplyLegacyReductionPolicyDefault(com.fasterxml.jackson.databind.JsonNode root) {
        var payload = root.path("payload");
        var request = payload.path("request").path("base");
        if (!(request instanceof com.fasterxml.jackson.databind.node.ObjectNode strategy)
                || !strategy.has("analysisDate") || !strategy.has("primaryElection")
                || !strategy.has("spouseElection") || !strategy.has("socialSecurityColaRate")
                || strategy.has("benefitReductionPolicy")) return false;
        strategy.putNull("benefitReductionPolicy");
        return true;
    }
    private void checkDocument(byte[] raw) throws IOException {
        checkDocument(raw, MAX_TOKENS, MAX_ARRAYS);
    }

    private void checkDocument(byte[] raw, int tokenBudget, int arrayBudget) throws IOException {
        // One summary per numeric field family, rather than thousands of messages for a full search.
        var longNumbers = new LinkedHashMap<String, Integer>();
        try (var parser = mapper.createParser(raw)) {
            int arrays = 0;
            int count = 0;
            var arkansasBudget = new ArkansasDocumentBudget();
            while (true) {
                JsonToken token;
                var enclosing = parser.getParsingContext();
                try { token = parser.nextToken(); }
                catch (com.fasterxml.jackson.core.exc.StreamConstraintsException failure) {
                    // Jackson's constraint message reports lengths, never the numeric value.
                    String path = numericPath(parser.getParsingContext());
                    throw new IOException("Snapshot token constraint at JSON path " + path + ": " + failure.getOriginalMessage(), failure);
                }
                if (token == null) break;
                if (++count > tokenBudget) throw new IOException("Snapshot collection/token limit exceeded.");
                if (parser.currentToken() == JsonToken.START_ARRAY && ++arrays > arrayBudget)
                    throw new IOException("Snapshot collection limit exceeded.");
                arkansasBudget.read(parser, token, enclosing);
                if (token.isNumeric()) {
                    int length = parser.getTextLength();
                    if (length > 1024) {
                        String path = numericPath(parser.getParsingContext());
                        if (length > MAX_NUMBER_LENGTH)
                            throw new IOException("Snapshot numeric token at JSON path " + path + " has length " + length
                                    + "; maximum permitted is " + MAX_NUMBER_LENGTH + ".");
                        longNumbers.merge(path.replaceAll("/[0-9]+(?=/|$)", "/*"), length, Math::max);
                    }
                }
            }
        }
        for (var entry : longNumbers.entrySet()) {
            LOG.info("Exact snapshot numeric tokens: JSON path=" + entry.getKey() + " maximumLength=" + entry.getValue()
                    + " permittedLength=" + MAX_NUMBER_LENGTH + " rawBytes=" + raw.length);
        }
    }

    /** Check v2 cardinality before Jackson allocates any of the retained evidence collections. */
    private static final class ArkansasDocumentBudget {
        private final Map<JsonStreamContext, String> arrays = new IdentityHashMap<>();
        private JsonStreamContext evidence;
        private long receipts;
        private long scenarios;

        void read(JsonParser parser, JsonToken token, JsonStreamContext enclosing) throws IOException {
            if (evidence == null) {
                if (token == JsonToken.START_OBJECT && "executionEvidence".equals(parser.currentName())
                        && enclosing.getParent() != null && "arkansasExecution".equals(enclosing.getParent().getCurrentName())) {
                    evidence = parser.getParsingContext();
                }
                return;
            }
            if (token == JsonToken.END_OBJECT && enclosing == evidence) {
                evidence = null;
                return;
            }
            if (parser.getParsingContext().getNestingDepth() - evidence.getNestingDepth() > 24) {
                throw new IOException("Arkansas retained evidence nesting limit exceeded.");
            }
            if (token == JsonToken.END_ARRAY) {
                arrays.remove(enclosing);
                return;
            }
            String parent = arrays.get(enclosing);
            if (parent != null) {
                int limit = limit(parent);
                if (enclosing.getEntryCount() > limit
                        || "pensionReferences".equals(parent) && ++receipts > ArkansasAnalysisEvidenceV2.MAX_REFERENCES
                        || "scenarios".equals(parent) && ++scenarios > ArkansasWeightedAttribution.MAX_SCENARIO_LINKS) {
                    throw new IOException("Arkansas retained evidence collection limit exceeded.");
                }
            }
            if (token == JsonToken.START_ARRAY) {
                String field = "pensionVectors".equals(parent) ? "pensionReferences" : parser.currentName();
                if (field != null && limit(field) > 0) arrays.put(parser.getParsingContext(), field);
            }
        }

        private static int limit(String field) {
            return switch (field) {
                case "facts" -> ArkansasAnalysisEvidenceV2.MAX_FACTS;
                case "pensionVectors" -> ArkansasAnalysisEvidenceV2.MAX_PENSION_VECTORS;
                case "executions", "candidates" -> ArkansasAnalysisEvidenceV2.MAX_EXECUTIONS;
                case "pensionReferences" -> ArkansasAnalysisEvidenceV2.MAX_REFERENCES_PER_EXECUTION;
                case "scenarios" -> ArkansasWeightedAttribution.MAX_SCENARIO_LINKS;
                case "worlds" -> ArkansasWeightedAttribution.MAX_WORLDS;
                case "trials" -> ArkansasPairedEvidence.MAX_WORLDS;
                default -> 0;
            };
        }
    }
    private static final Set<String> NUMERIC_PATH_FIELDS = numericPathFields();
    private static Set<String> numericPathFields() {
        var fields = new HashSet<String>();
        fields.addAll(Set.of("exhaustiveRepresentation", "tables", "document", "$ref"));
        var types = new ArrayList<Class<?>>();
        types.add(com.daviddunn.retirementplanner.app.montecarlo.MonteCarloSnapshot.class);
        types.add(com.daviddunn.retirementplanner.app.montecarlo.ExpenseExecution.class);
        types.add(com.daviddunn.retirementplanner.app.montecarlo.PairedExpenseExecution.class);
        types.addAll(List.of(com.daviddunn.retirementplanner.app.montecarlo.ExpenseExecution.class.getDeclaredClasses()));
        types.addAll(List.of(com.daviddunn.retirementplanner.app.montecarlo.MonteCarloSnapshot.class.getDeclaredClasses()));
        types.addAll(List.of(WeightedSnapshots.class.getDeclaredClasses()));
        types.addAll(List.of(CoupleSocialSecuritySnapshot.class.getDeclaredClasses()));
        types.add(CoupleSocialSecuritySnapshot.class);
        types.add(ExhaustiveSnapshot.class);
        types.addAll(List.of(ExhaustiveSnapshot.class.getDeclaredClasses()));
        types.addAll(List.of(RetainedProjectionSnapshot.class.getDeclaredClasses()));
        types.addAll(List.of(RetainedProjectionSnapshot.class,
                com.daviddunn.retirementplanner.domain.roth.EmployerRothConversionAvailability.class,
                com.daviddunn.retirementplanner.domain.projection.HouseholdCashSettlement.class,
                com.daviddunn.retirementplanner.domain.income.HouseholdSocialSecurityResult.class,
                com.daviddunn.retirementplanner.domain.projection.summary.ProjectionMetrics.class,
                com.daviddunn.retirementplanner.domain.model.RetirementParticipantFacts.class));
        types.addAll(List.of(
                com.daviddunn.retirementplanner.domain.socialsecurity.analysis.SocialSecurityMortalityWeightedStrategyValue.class,
                com.daviddunn.retirementplanner.domain.socialsecurity.analysis.SocialSecurityMortalityWeightedClaimingGridCell.class,
                com.daviddunn.retirementplanner.domain.socialsecurity.analysis.SocialSecuritySurvivorClaimingOptimizationCell.class,
                com.daviddunn.retirementplanner.domain.socialsecurity.analysis.SocialSecurityJointMortalityScenario.class,
                com.daviddunn.retirementplanner.domain.socialsecurity.analysis.SocialSecurityMortalityProbability.class,
                com.daviddunn.retirementplanner.domain.socialsecurity.analysis.SocialSecurityStrategyRequest.class,
                com.daviddunn.retirementplanner.domain.socialsecurity.analysis.SocialSecurityClaimingElection.class,
                com.daviddunn.retirementplanner.domain.socialsecurity.analysis.SocialSecuritySurvivorClaimingCandidate.class,
                com.daviddunn.retirementplanner.domain.socialsecurity.analysis.SocialSecurityHouseholdClaimingStrategy.class));
        types.addAll(List.of(SnapshotContext.class.getDeclaredClasses()));
        types.addAll(List.of(AnalysisSnapshot.class, SnapshotContext.class,
                com.daviddunn.retirementplanner.app.socialsecurity.LongevityWeightedStrategyAggregate.class,
                com.daviddunn.retirementplanner.app.socialsecurity.LongevityWeightedIntegratedScenarioOutcome.class,
                com.daviddunn.retirementplanner.domain.estate.EstateAtSecondDeathSnapshot.class));
        for (var type : types) if (type.isRecord())
            for (var field : type.getRecordComponents()) fields.add(field.getName());
        return Set.copyOf(fields);
    }
    private static String numericPath(JsonStreamContext context) {
        var parts = new LinkedList<String>();
        for (var current = context; current != null; current = current.getParent()) {
            if (current.inArray()) parts.addFirst(Integer.toString(current.getCurrentIndex()));
            else if (current.inObject() && current.getCurrentName() != null) {
                String name = current.getCurrentName();
                parts.addFirst(NUMERIC_PATH_FIELDS.contains(name) ? name : "<unrecognized-field>");
            }
        }
        return "/" + String.join("/", parts);
    }
    private void validate(AnalysisSnapshot s) throws IOException {
        s.payload().validate(s.kind());
        if (s.payload() instanceof ExhaustiveSnapshot exhaustive && !s.completedAt().equals(exhaustive.completedAt()))
            throw new IOException("Exhaustive completion timestamp does not match its envelope.");
        if (s.payload() instanceof com.daviddunn.retirementplanner.app.montecarlo.MonteCarloSnapshot mc
                && (!s.completedAt().equals(mc.completedAt()) || !s.context().startedAt().equals(mc.startedAt())))
            throw new IOException("Monte Carlo timestamps do not match the envelope.");
        if (s.payload() instanceof com.daviddunn.retirementplanner.app.montecarlo.MonteCarloSnapshot mc
                && (mc.hasExpenseExecution() || mc.benefitExecution() != null || s.arkansasExecution() != null)) {
            var expected = new com.daviddunn.retirementplanner.app.montecarlo.MonteCarloFingerprintService().storedFingerprint(mc);
            if (!expected.valid() || !expected.fingerprint().equals(s.inputFingerprint())
                    || !expected.contextFingerprint().equals(s.contextFingerprint()))
                throw new IOException("Saved stochastic request fingerprint cannot be verified.");
        }
        if (digest(s.payload(), s.context(), s.benefitExecution(), s.arkansasExecution()).equals(s.payloadDigest())) return;
        if (s.kind() == AnalysisKind.COUPLE_SOCIAL_SECURITY
                && usesLegacySocialSecurityRequestShape(s)
                && digest(s.payload(), s.context(), legacySocialSecurityMapper).equals(s.payloadDigest())) return;
        throw new IOException("Snapshot integrity check failed.");
    }

    /** Keep a pre-reduction v1 payload byte-compatible when Save As clones its immutable result. */
    private boolean usesLegacySocialSecurityRequestShape(AnalysisSnapshot snapshot) {
        return snapshot.kind() == AnalysisKind.COUPLE_SOCIAL_SECURITY
                && ((CoupleSocialSecuritySnapshot) snapshot.payload()).request().base().benefitReductionPolicy()
                        .equals(com.daviddunn.retirementplanner.domain.socialsecurity.SocialSecurityBenefitReductionPolicy.none())
                && digest(snapshot.payload(), snapshot.context(), legacySocialSecurityMapper).equals(snapshot.payloadDigest());
    }
}
