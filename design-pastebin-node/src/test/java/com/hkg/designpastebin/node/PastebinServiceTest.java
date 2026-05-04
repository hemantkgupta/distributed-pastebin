package com.hkg.designpastebin.node;

import com.hkg.designpastebin.abuse.RuleBasedAbuseScanner;
import com.hkg.designpastebin.cache.PasteCacheClassifier;
import com.hkg.designpastebin.common.PasteMode;
import com.hkg.designpastebin.common.PasteStatus;
import com.hkg.designpastebin.common.Visibility;
import com.hkg.designpastebin.content.InMemoryBlobStore;
import com.hkg.designpastebin.id.RandomPasteIdGenerator;
import com.hkg.designpastebin.metadata.InMemoryMetadataStore;
import org.junit.jupiter.api.Test;

import java.security.SecureRandom;
import java.time.Duration;
import java.time.Instant;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class PastebinServiceTest {
    @Test
    void createScanReadDeleteFlowUsesMetadataTombstone() {
        Fixture fixture = new Fixture();
        var created = fixture.service.create(new CreatePasteRequest("hello".getBytes(), Optional.empty(),
                Visibility.PUBLIC, PasteMode.SERVER_VISIBLE, Optional.empty()), Instant.EPOCH);

        assertThat(fixture.service.read(created.id(), Instant.EPOCH).httpStatus()).isEqualTo(202);

        fixture.service.completeScan(created.id(), Instant.EPOCH.plusSeconds(1));
        ReadPasteResponse active = fixture.service.read(created.id(), Instant.EPOCH.plusSeconds(2));

        assertThat(active.httpStatus()).isEqualTo(200);
        assertThat(new String(active.body().orElseThrow())).isEqualTo("hello");

        fixture.service.delete(created.id(), Instant.EPOCH.plusSeconds(3));

        assertThat(fixture.service.read(created.id(), Instant.EPOCH.plusSeconds(4)).httpStatus()).isEqualTo(410);
    }

    @Test
    void abuseVerdictFlagsPasteInsteadOfPublishing() {
        Fixture fixture = new Fixture();
        var created = fixture.service.create(new CreatePasteRequest("password=hunter2".getBytes(), Optional.empty(),
                Visibility.PUBLIC, PasteMode.SERVER_VISIBLE, Optional.empty()), Instant.EPOCH);

        fixture.service.completeScan(created.id(), Instant.EPOCH.plusSeconds(1));

        assertThat(fixture.metadataStore.find(created.id()).orElseThrow().status()).isEqualTo(PasteStatus.FLAGGED);
        assertThat(fixture.service.read(created.id(), Instant.EPOCH.plusSeconds(2)).httpStatus()).isEqualTo(410);
    }

    private static final class Fixture {
        final InMemoryBlobStore blobStore = new InMemoryBlobStore();
        final InMemoryMetadataStore metadataStore = new InMemoryMetadataStore();
        final PastebinService service = new PastebinService(
                new RandomPasteIdGenerator(new SecureRandom(), 10),
                blobStore,
                metadataStore,
                new PasteCacheClassifier(Duration.ofMinutes(10), Duration.ofSeconds(30)),
                new RuleBasedAbuseScanner()
        );
    }
}
