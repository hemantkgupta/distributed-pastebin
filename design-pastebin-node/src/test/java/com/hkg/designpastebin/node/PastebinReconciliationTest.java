package com.hkg.designpastebin.node;

import com.hkg.designpastebin.common.PasteId;
import com.hkg.designpastebin.common.PasteMetadata;
import com.hkg.designpastebin.common.PasteMode;
import com.hkg.designpastebin.common.PasteStatus;
import com.hkg.designpastebin.common.Visibility;
import com.hkg.designpastebin.content.InMemoryBlobStore;
import com.hkg.designpastebin.metadata.InMemoryMetadataStore;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class PastebinReconciliationTest {
    @Test
    void reportsBlobMetadataDrift() {
        InMemoryBlobStore blobs = new InMemoryBlobStore();
        InMemoryMetadataStore metadata = new InMemoryMetadataStore();
        blobs.putImmutable("gcs://bucket/orphan", "orphan".getBytes(), Instant.EPOCH);
        metadata.saveIfAbsent(new PasteMetadata(new PasteId("Abc123xyZ0"), Optional.empty(), Visibility.PUBLIC,
                PasteMode.SERVER_VISIBLE, PasteStatus.ACTIVE, "gcs://bucket/missing", "sha", 7, Instant.EPOCH,
                Optional.empty(), Optional.empty(), false, Optional.empty(), 0));

        var diff = new PastebinReconciliation(blobs, metadata).inspect();

        assertThat(diff.orphanBlobs()).containsExactly("gcs://bucket/orphan");
        assertThat(diff.danglingMetadata()).containsExactly("gcs://bucket/missing");
    }
}
