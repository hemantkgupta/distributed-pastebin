package com.hkg.designpastebin.content;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InMemoryBlobStoreTest {
    @Test
    void storesImmutableDefensiveCopies() {
        InMemoryBlobStore store = new InMemoryBlobStore();
        byte[] body = "hello".getBytes();
        store.putImmutable("gcs://bucket/a", body, Instant.EPOCH);
        body[0] = 'X';

        byte[] read = store.read("gcs://bucket/a").orElseThrow().bytes();
        read[1] = 'X';

        assertThat(new String(store.read("gcs://bucket/a").orElseThrow().bytes())).isEqualTo("hello");
    }

    @Test
    void rejectsOverwritingExistingBlob() {
        InMemoryBlobStore store = new InMemoryBlobStore();
        store.putImmutable("gcs://bucket/a", "one".getBytes(), Instant.EPOCH);

        assertThatThrownBy(() -> store.putImmutable("gcs://bucket/a", "two".getBytes(), Instant.EPOCH))
                .isInstanceOf(IllegalStateException.class);
    }
}
