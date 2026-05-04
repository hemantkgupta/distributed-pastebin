package com.hkg.designpastebin.metadata;

import com.hkg.designpastebin.common.PasteId;
import com.hkg.designpastebin.common.PasteMetadata;
import com.hkg.designpastebin.common.PasteMode;
import com.hkg.designpastebin.common.PasteStatus;
import com.hkg.designpastebin.common.Visibility;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryMetadataStoreTest {
    @Test
    void rejectsResurrectionFromTerminalState() {
        InMemoryMetadataStore store = new InMemoryMetadataStore();
        PasteMetadata metadata = metadata();
        store.saveIfAbsent(metadata);

        PasteMetadata deleted = store.transition(metadata.id(), 0, PasteStatus.DELETED, Instant.EPOCH);

        assertThat(deleted.status()).isEqualTo(PasteStatus.DELETED);
        assertThatThrownBy(() -> store.transition(metadata.id(), deleted.version(), PasteStatus.ACTIVE, Instant.EPOCH))
                .isInstanceOf(IllegalStateException.class);
    }

    @Test
    void rejectsStaleVersion() {
        InMemoryMetadataStore store = new InMemoryMetadataStore();
        PasteMetadata metadata = metadata();
        store.saveIfAbsent(metadata);

        assertThatThrownBy(() -> store.transition(metadata.id(), 99, PasteStatus.ACTIVE, Instant.EPOCH))
                .isInstanceOf(IllegalStateException.class);
    }

    private PasteMetadata metadata() {
        return new PasteMetadata(new PasteId("Abc123xyZ0"), Optional.empty(), Visibility.PUBLIC, PasteMode.SERVER_VISIBLE,
                PasteStatus.PENDING, "gcs://bucket/a", "sha", 3, Instant.EPOCH, Optional.empty(),
                Optional.empty(), false, Optional.empty(), 0);
    }
}
