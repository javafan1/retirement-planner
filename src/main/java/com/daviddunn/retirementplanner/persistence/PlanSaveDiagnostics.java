package com.daviddunn.retirementplanner.persistence;

import com.daviddunn.retirementplanner.application.branding.ApplicationVersion;
import com.daviddunn.retirementplanner.app.projection.CompleteProjectionSnapshot;
import com.daviddunn.retirementplanner.app.socialsecurity.results.RetainedProjectionSnapshot;
import com.daviddunn.retirementplanner.domain.projection.ProjectionEngine;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Objects;
import java.nio.channels.FileChannel;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermission;
import java.time.Instant;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Privacy-safe, bounded diagnostics for one plan save. Never stores paths or exception messages. */
public final class PlanSaveDiagnostics {
    private static final Logger LOG = Logger.getLogger(PlanSaveDiagnostics.class.getName());
    private static final int MAX_CAUSES = 8;
    private static final int MAX_FRAMES = 12;
    private static final long MAX_LOG_BYTES = 256 * 1024;
    private static final Object FILE_LOCK = new Object();

    public enum Operation { SAVE, SAVE_AS, SAVE_RECOVERED_COPY }

    public enum Stage {
        OWNER_CAPTURE,
        PLAN_COPY_RECONSTRUCTION,
        DESTINATION_CHECK,
        PLAN_VALIDATION,
        PROJECTION_COMPONENT_PREPARATION,
        JSON_SERIALIZATION,
        PROJECTION_MANIFEST_SERIALIZATION,
        JSON_ROUND_TRIP_VERIFICATION,
        TEMP_FILE_CREATE,
        TEMP_FILE_WRITE,
        TEMP_FILE_FORCE,
        TEMP_FILE_CLOSE,
        CANDIDATE_VERIFICATION,
        BACKUP_VERIFICATION,
        BACKUP_PUBLICATION,
        ATOMIC_TARGET_REPLACEMENT,
        PLAN_FILE_COMMITTED,
        RECEIPT_FINISH,
        PREFERENCE_WRITE,
        COMPLETE,
        UNKNOWN
    }

    private final Operation operation;
    private volatile Stage stage = Stage.OWNER_CAPTURE;
    private volatile boolean fileWritingStarted;
    private volatile boolean atomicReplacementAttempted;
    private volatile String projectionRole;
    private volatile String projectionVersion;

    void selectProjection(boolean current, boolean baseline) {
        projectionRole = current ? (baseline ? "CURRENT_AND_BASELINE" : "CURRENT")
                : baseline ? "BASELINE" : "PINNED";
        projectionVersion = null;
    }

    void clearProjection() {
        projectionRole = null;
        projectionVersion = null;
    }

    void projectionVersion(int version, int schema, String provenance) {
        // These fields can come from a rejected document. Never copy its provenance or any IDs.
        String authority = "UNKNOWN";
        if (version == CompleteProjectionSnapshot.VERSION || version == CompleteProjectionSnapshot.TAXABLE_SURVIVORSHIP_VERSION) {
            authority = RetainedProjectionSnapshot.isFederalOnlySchema(schema) ? "LEGACY_FEDERAL_ONLY" : "LEGACY";
        } else if (version == CompleteProjectionSnapshot.BASIC_ESTIMATED_VERSION) {
            authority = "BASIC_ESTIMATED";
        } else if (CompleteProjectionSnapshot.isIndependentVersion(version)) {
            authority = "INDEPENDENT";
        } else if (CompleteProjectionSnapshot.isFrozenAdvancedIraVersion(version)) {
            authority = "FROZEN_ADVANCED";
        }
        projectionVersion = ", authority=" + authority
                + ", completeVersion=" + (authority.equals("UNKNOWN") ? "unknown" : version)
                + ", annualSchema=" + (schema >= 1 && schema <= RetainedProjectionSnapshot.BASIC_ESTIMATED_SCHEMA ? schema : "unknown");
        if (authority.equals("LEGACY_FEDERAL_ONLY") && provenance != null) {
            for (String worker : java.util.List.of(ProjectionEngine.FEDERAL_ONLY_POLICY,
                    ProjectionEngine.FEDERAL_ONLY_MIXED_IRAS_POLICY, ProjectionEngine.FEDERAL_ONLY_SURVIVOR_CONVERSION_POLICY,
                    ProjectionEngine.FEDERAL_ONLY_ROLLOVER_IRAS_POLICY, ProjectionEngine.FEDERAL_ONLY_ROLLOVER_CONVERSION_POLICY,
                    ProjectionEngine.FEDERAL_ONLY_EMPLOYER_POLICY, ProjectionEngine.FEDERAL_ONLY_403B_POLICY,
                    ProjectionEngine.FEDERAL_ONLY_ROTH_EMPLOYER_POLICY, ProjectionEngine.FEDERAL_ONLY_EXPANDED_EMPLOYER_POLICY)) {
                if (provenance.startsWith("federal-only=" + worker + "/")) {
                    projectionVersion += ", worker=" + worker;
                    break;
                }
            }
        }
    }

    public String projectionContext() {
        return projectionRole == null ? "" : ", componentRole=" + projectionRole
                + (projectionVersion == null ? "" : projectionVersion);
    }

    /** Match exact application-owned literals only. Never interpolate an exception message. */
    public static String failureReason(Throwable failure) {
        var seen = new IdentityHashMap<Throwable, Boolean>();
        Throwable root = failure;
        while (root.getCause() != null && seen.size() < MAX_CAUSES && seen.put(root, Boolean.TRUE) == null) {
            root = root.getCause();
        }
        return switch (root.getMessage()) {
            case "Federal-only history differs from independent replay in Medicare MAGI." -> "FEDERAL_REPLAY_MEDICARE_MAGI";
            case "Federal-only history differs from independent replay." -> "FEDERAL_REPLAY_ANNUAL_EVIDENCE";
            case "Federal-only execution policy differs from independent replay." -> "FEDERAL_REPLAY_POLICY";
            case "Federal-only replay did not complete." -> "FEDERAL_REPLAY_INCOMPLETE";
            case "Federal-only projection reporting differs from independent replay." -> "FEDERAL_REPLAY_REPORTING";
            case "Independent tax projection differs from frozen economic replay." -> "INDEPENDENT_REPLAY_EVIDENCE";
            case "Basic estimated history differs from independent economic replay." -> "BASIC_REPLAY_EVIDENCE";
            case "Projection component checksum mismatch." -> "COMPONENT_CHECKSUM";
            case "Projection component ownership mismatch." -> "COMPONENT_OWNERSHIP";
            case "Baseline inputs and original results do not belong together." -> "BASELINE_INPUTS";
            case null, default -> "UNCLASSIFIED";
        };
    }

    public PlanSaveDiagnostics(Operation operation) {
        this.operation = Objects.requireNonNull(operation);
    }

    public Operation operation() { return operation; }
    public Stage stage() { return stage; }
    public boolean fileWritingStarted() { return fileWritingStarted; }
    public boolean atomicReplacementAttempted() { return atomicReplacementAttempted; }

    public void stage(Stage value) { stage = Objects.requireNonNull(value); }
    public void fileWritingStartedNow() { fileWritingStarted = true; }
    public void atomicReplacementAttemptedNow() { atomicReplacementAttempted = true; }

    /** Emits only allowlisted metadata and application-owned class/method frame names. */
    public static void logFailure(PlanSaveDiagnostics diagnostics, Throwable failure) {
        Objects.requireNonNull(failure);
        var context = diagnostics == null ? new PlanSaveDiagnostics(Operation.SAVE) : diagnostics;
        String record = "timestamp=" + Instant.now() + ", " + format(context, failure);
        LOG.log(Level.SEVERE, record);
        try {
            Path directory = Path.of(System.getProperty("user.home"), ".retirement-planner", "diagnostics");
            writeRecord(directory, record);
        } catch (RuntimeException | java.io.IOException unavailable) {
            // Diagnostics must never mask the original plan-save failure.
            LOG.log(Level.WARNING, "Plan-save diagnostic file could not be updated.");
        }
    }

    static void writeRecord(Path directory, String record) throws java.io.IOException {
        Objects.requireNonNull(directory);
        Objects.requireNonNull(record);
        synchronized (FILE_LOCK) {
            Path normalizedDirectory = directory.toAbsolutePath().normalize();
            Path applicationDirectory = normalizedDirectory.getParent();
            if (applicationDirectory != null && Files.isSymbolicLink(applicationDirectory))
                throw new java.io.IOException("Application data directory is a symbolic link.");
            Files.createDirectories(normalizedDirectory);
            if (Files.isSymbolicLink(normalizedDirectory)) throw new java.io.IOException("Diagnostic directory is a symbolic link.");
            Path file = normalizedDirectory.resolve("plan-save-diagnostics.log");
            if (Files.exists(file, LinkOption.NOFOLLOW_LINKS)
                    && (!Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS) || Files.isSymbolicLink(file))) {
                throw new java.io.IOException("Diagnostic target is not a regular application log.");
            }
            try {
                Files.setPosixFilePermissions(normalizedDirectory, Set.of(PosixFilePermission.OWNER_READ,
                        PosixFilePermission.OWNER_WRITE, PosixFilePermission.OWNER_EXECUTE));
            } catch (UnsupportedOperationException ignored) { }
            Set<OpenOption> options = Set.of(StandardOpenOption.CREATE, StandardOpenOption.WRITE,
                    StandardOpenOption.APPEND, LinkOption.NOFOLLOW_LINKS);
            try (FileChannel channel = FileChannel.open(file, options); var ignored = channel.lock()) {
                byte[] bytes = (record + System.lineSeparator()).getBytes(java.nio.charset.StandardCharsets.UTF_8);
                if (bytes.length >= MAX_LOG_BYTES) {
                    bytes = java.util.Arrays.copyOfRange(bytes,
                            bytes.length - (int) MAX_LOG_BYTES + 1, bytes.length);
                }
                if (channel.size() + bytes.length > MAX_LOG_BYTES) channel.truncate(0);
                channel.position(channel.size());
                var buffer = java.nio.ByteBuffer.wrap(bytes);
                while (buffer.hasRemaining()) channel.write(buffer);
                channel.force(true);
            }
            try {
                Files.setPosixFilePermissions(file, Set.of(PosixFilePermission.OWNER_READ, PosixFilePermission.OWNER_WRITE));
            } catch (UnsupportedOperationException ignored) { }
        }
    }

    static String format(PlanSaveDiagnostics diagnostics, Throwable failure) {
        var causes = new ArrayList<String>();
        var frames = new ArrayList<String>();
        var seen = new IdentityHashMap<Throwable, Boolean>();
        Throwable current = failure;
        var chain = new ArrayList<Throwable>();
        while (current != null && causes.size() < MAX_CAUSES && seen.put(current, Boolean.TRUE) == null) {
            causes.add(safeClassName(current.getClass().getName()));
            chain.add(current);
            current = current.getCause();
        }
        // Preserve the throw site even if async wrappers have many application frames.
        for (var cause : chain.reversed()) {
            if (frames.size() < MAX_FRAMES) {
                for (var frame : cause.getStackTrace()) {
                    if (!frame.getClassName().startsWith("com.daviddunn.retirementplanner.")) continue;
                    frames.add(safeToken(frame.getClassName()) + "#" + safeToken(frame.getMethodName())
                            + (frame.getLineNumber() > 0 ? ":" + frame.getLineNumber() : ""));
                    if (frames.size() == MAX_FRAMES) break;
                }
            }
        }
        String version;
        try { version = ApplicationVersion.current().productVersion(); }
        catch (RuntimeException unavailable) { version = "unavailable"; }
        return "Plan save failure diagnostics: operation=" + diagnostics.operation()
                + ", version=" + safeToken(version)
                + ", stage=" + diagnostics.stage()
                + ", fileWritingStarted=" + diagnostics.fileWritingStarted()
                + ", atomicReplacementAttempted=" + diagnostics.atomicReplacementAttempted()
                + diagnostics.projectionContext()
                + ", reason=" + failureReason(failure)
                + ", exceptionClasses=" + causes
                + ", applicationFrames=" + frames;
    }

    private static String safeClassName(String value) {
        return safeToken(value);
    }

    private static String safeToken(String value) {
        if (value == null) return "unknown";
        String safe = value.replaceAll("[^A-Za-z0-9_.$-]", "_");
        return safe.length() > 180 ? safe.substring(0, 180) : safe;
    }
}
