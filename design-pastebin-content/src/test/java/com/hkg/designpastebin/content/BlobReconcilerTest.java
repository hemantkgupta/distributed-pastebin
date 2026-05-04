package com.hkg.designpastebin.content;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.assertj.core.api.Assertions.assertThat;

class BlobReconcilerTest {
    @Test
    void detectsOrphansAndDanglingMetadata() {
        ReconciliationDiff diff = new BlobReconciler().diff(
                Set.of("gcs://a", "gcs://orphan"),
                Set.of("gcs://a", "gcs://missing")
        );

        assertThat(diff.orphanBlobs()).containsExactly("gcs://orphan");
        assertThat(diff.danglingMetadata()).containsExactly("gcs://missing");
    }
}
