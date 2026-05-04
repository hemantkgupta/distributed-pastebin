package com.hkg.designpastebin.cache;

import com.hkg.designpastebin.common.PasteId;
import com.hkg.designpastebin.common.PasteMetadata;
import com.hkg.designpastebin.common.PasteMode;
import com.hkg.designpastebin.common.PasteStatus;
import com.hkg.designpastebin.common.Visibility;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class PasteCacheClassifierTest {
    private final PasteCacheClassifier classifier = new PasteCacheClassifier(Duration.ofMinutes(10), Duration.ofSeconds(30));

    @Test
    void classifiesPublicActiveAsCdnCacheable() {
        CachePolicy policy = classifier.classify(Optional.of(metadata(PasteStatus.ACTIVE, Visibility.PUBLIC)), Instant.EPOCH);

        assertThat(policy.disposition()).isEqualTo(CacheDisposition.PUBLIC_CACHEABLE);
        assertThat(policy.cdnAllowed()).isTrue();
    }

    @Test
    void classifiesDeletedAsTombstone() {
        CachePolicy policy = classifier.classify(Optional.of(metadata(PasteStatus.DELETED, Visibility.PUBLIC)), Instant.EPOCH);

        assertThat(policy.disposition()).isEqualTo(CacheDisposition.NEGATIVE_TOMBSTONE);
        assertThat(policy.cdnAllowed()).isFalse();
    }

    @Test
    void classifiesPrivateAsNoStore() {
        CachePolicy policy = classifier.classify(Optional.of(metadata(PasteStatus.ACTIVE, Visibility.PRIVATE)), Instant.EPOCH);

        assertThat(policy.disposition()).isEqualTo(CacheDisposition.PRIVATE_NO_STORE);
    }

    private PasteMetadata metadata(PasteStatus status, Visibility visibility) {
        return new PasteMetadata(new PasteId("Abc123xyZ0"), Optional.empty(), visibility, PasteMode.SERVER_VISIBLE,
                status, "gcs://bucket/a", "sha", 3, Instant.EPOCH, Optional.empty(),
                Optional.empty(), false, Optional.empty(), 0);
    }
}
