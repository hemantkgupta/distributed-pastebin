package com.hkg.designpastebin.common;

import java.time.Instant;
import java.util.Objects;
import java.util.Optional;

public record PasteMetadata(
        PasteId id,
        Optional<String> ownerId,
        Visibility visibility,
        PasteMode mode,
        PasteStatus status,
        String blobUri,
        String checksumSha256,
        long contentLength,
        Instant createdAt,
        Optional<Instant> expiresAt,
        Optional<Instant> deletedAt,
        boolean legalHold,
        Optional<SafetyVerdict> safetyVerdict,
        long version
) {
    public PasteMetadata {
        Objects.requireNonNull(id, "id");
        ownerId = ownerId == null ? Optional.empty() : ownerId;
        Objects.requireNonNull(visibility, "visibility");
        Objects.requireNonNull(mode, "mode");
        Objects.requireNonNull(status, "status");
        Objects.requireNonNull(blobUri, "blobUri");
        Objects.requireNonNull(checksumSha256, "checksumSha256");
        Objects.requireNonNull(createdAt, "createdAt");
        expiresAt = expiresAt == null ? Optional.empty() : expiresAt;
        deletedAt = deletedAt == null ? Optional.empty() : deletedAt;
        safetyVerdict = safetyVerdict == null ? Optional.empty() : safetyVerdict;
        if (contentLength < 0) {
            throw new IllegalArgumentException("contentLength must be non-negative");
        }
        if (version < 0) {
            throw new IllegalArgumentException("version must be non-negative");
        }
    }

    public boolean publicCacheable() {
        return visibility == Visibility.PUBLIC && mode == PasteMode.SERVER_VISIBLE && status == PasteStatus.ACTIVE;
    }

    public boolean expiredAt(Instant now) {
        return expiresAt.map(expiry -> !expiry.isAfter(now)).orElse(false);
    }

    public PasteMetadata withStatus(PasteStatus next, Instant now) {
        Optional<Instant> deletedTime = next.terminal() ? Optional.of(now) : deletedAt;
        return new PasteMetadata(id, ownerId, visibility, mode, next, blobUri, checksumSha256, contentLength,
                createdAt, expiresAt, deletedTime, legalHold, safetyVerdict, version + 1);
    }

    public PasteMetadata withVerdict(SafetyVerdict verdict) {
        return new PasteMetadata(id, ownerId, visibility, mode, status, blobUri, checksumSha256, contentLength,
                createdAt, expiresAt, deletedAt, legalHold, Optional.of(verdict), version + 1);
    }
}
