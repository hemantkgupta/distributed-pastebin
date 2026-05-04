package com.hkg.designpastebin.cache;

import com.hkg.designpastebin.common.PasteMetadata;
import com.hkg.designpastebin.common.PasteStatus;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

public final class PasteCacheClassifier {
    private final Duration publicTtl;
    private final Duration tombstoneTtl;

    public PasteCacheClassifier(Duration publicTtl, Duration tombstoneTtl) {
        this.publicTtl = publicTtl;
        this.tombstoneTtl = tombstoneTtl;
    }

    public CachePolicy classify(Optional<PasteMetadata> metadata, Instant now) {
        if (metadata.isEmpty()) {
            return CachePolicy.noStore(CacheDisposition.NOT_FOUND);
        }
        PasteMetadata paste = metadata.get();
        if (paste.expiredAt(now) || paste.status() == PasteStatus.DELETED || paste.status() == PasteStatus.EXPIRED || paste.status() == PasteStatus.FLAGGED) {
            return CachePolicy.tombstone(tombstoneTtl);
        }
        if (paste.status() == PasteStatus.PENDING || paste.status() == PasteStatus.RESTRICTED) {
            return CachePolicy.noStore(CacheDisposition.PENDING_RESTRICTED);
        }
        if (paste.publicCacheable()) {
            return CachePolicy.publicCache(publicTtl);
        }
        return CachePolicy.noStore(CacheDisposition.PRIVATE_NO_STORE);
    }
}
