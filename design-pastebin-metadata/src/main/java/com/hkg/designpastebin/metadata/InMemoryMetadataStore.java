package com.hkg.designpastebin.metadata;

import com.hkg.designpastebin.common.PasteId;
import com.hkg.designpastebin.common.PasteMetadata;
import com.hkg.designpastebin.common.PasteStatus;
import com.hkg.designpastebin.common.SafetyVerdict;

import java.time.Instant;
import java.util.Collection;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryMetadataStore implements MetadataStore {
    private final ConcurrentHashMap<PasteId, PasteMetadata> rows = new ConcurrentHashMap<>();

    @Override
    public boolean saveIfAbsent(PasteMetadata metadata) {
        return rows.putIfAbsent(metadata.id(), metadata) == null;
    }

    @Override
    public Optional<PasteMetadata> find(PasteId id) {
        return Optional.ofNullable(rows.get(id));
    }

    @Override
    public PasteMetadata transition(PasteId id, long expectedVersion, PasteStatus nextStatus, Instant now) {
        return rows.compute(id, (ignored, current) -> {
            if (current == null) {
                throw new IllegalArgumentException("unknown paste: " + id.value());
            }
            ensureExpected(current, expectedVersion);
            ensureLegal(current.status(), nextStatus);
            return current.withStatus(nextStatus, now);
        });
    }

    @Override
    public PasteMetadata attachVerdict(PasteId id, long expectedVersion, SafetyVerdict verdict) {
        return rows.compute(id, (ignored, current) -> {
            if (current == null) {
                throw new IllegalArgumentException("unknown paste: " + id.value());
            }
            ensureExpected(current, expectedVersion);
            if (current.status().terminal()) {
                throw new IllegalStateException("cannot attach verdict to terminal paste");
            }
            return current.withVerdict(verdict);
        });
    }

    @Override
    public Collection<PasteMetadata> all() {
        return rows.values();
    }

    private static void ensureExpected(PasteMetadata current, long expectedVersion) {
        if (current.version() != expectedVersion) {
            throw new IllegalStateException("stale metadata version");
        }
    }

    private static void ensureLegal(PasteStatus current, PasteStatus next) {
        if (current.terminal()) {
            throw new IllegalStateException("terminal paste cannot transition to " + next);
        }
        if (next == PasteStatus.ACTIVE && current != PasteStatus.PENDING && current != PasteStatus.RESTRICTED) {
            throw new IllegalStateException("only pending/restricted paste can become active");
        }
    }
}
