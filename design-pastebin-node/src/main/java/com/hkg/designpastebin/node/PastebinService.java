package com.hkg.designpastebin.node;

import com.hkg.designpastebin.abuse.AbuseScanner;
import com.hkg.designpastebin.abuse.ScanVerdictApplier;
import com.hkg.designpastebin.cache.CacheDisposition;
import com.hkg.designpastebin.cache.CachePolicy;
import com.hkg.designpastebin.cache.PasteCacheClassifier;
import com.hkg.designpastebin.common.PasteId;
import com.hkg.designpastebin.common.PasteMetadata;
import com.hkg.designpastebin.common.PasteStatus;
import com.hkg.designpastebin.content.BlobObject;
import com.hkg.designpastebin.content.BlobStore;
import com.hkg.designpastebin.id.RandomPasteIdGenerator;
import com.hkg.designpastebin.metadata.MetadataStore;

import java.time.Instant;
import java.util.Optional;

public final class PastebinService {
    private final RandomPasteIdGenerator idGenerator;
    private final BlobStore blobStore;
    private final MetadataStore metadataStore;
    private final PasteCacheClassifier cacheClassifier;
    private final AbuseScanner abuseScanner;
    private final ScanVerdictApplier verdictApplier;

    public PastebinService(
            RandomPasteIdGenerator idGenerator,
            BlobStore blobStore,
            MetadataStore metadataStore,
            PasteCacheClassifier cacheClassifier,
            AbuseScanner abuseScanner
    ) {
        this.idGenerator = idGenerator;
        this.blobStore = blobStore;
        this.metadataStore = metadataStore;
        this.cacheClassifier = cacheClassifier;
        this.abuseScanner = abuseScanner;
        this.verdictApplier = new ScanVerdictApplier(metadataStore);
    }

    public PasteMetadata create(CreatePasteRequest request, Instant now) {
        for (int attempt = 0; attempt < 5; attempt++) {
            PasteId id = idGenerator.nextId();
            String blobUri = "gcs://pastebin/body/" + id.value() + "/" + now.toEpochMilli() + "-" + attempt;
            BlobObject blob = blobStore.putImmutable(blobUri, request.body(), now);
            PasteMetadata metadata = new PasteMetadata(id, request.ownerId(), request.visibility(), request.mode(),
                    PasteStatus.PENDING, blob.uri(), blob.checksumSha256(), blob.size(), now, request.expiresAt(),
                    Optional.empty(), false, Optional.empty(), 0);
            if (metadataStore.saveIfAbsent(metadata)) {
                return metadata;
            }
        }
        throw new IllegalStateException("unable to allocate unique paste id after retries");
    }

    public void completeScan(PasteId id, Instant now) {
        PasteMetadata metadata = metadataStore.find(id).orElseThrow();
        byte[] body = blobStore.read(metadata.blobUri()).orElseThrow().bytes();
        verdictApplier.apply(id, metadata.version(), abuseScanner.scan(metadata, body), now);
    }

    public ReadPasteResponse read(PasteId id, Instant now) {
        Optional<PasteMetadata> metadata = metadataStore.find(id);
        CachePolicy policy = cacheClassifier.classify(metadata, now);
        if (metadata.isEmpty()) {
            return new ReadPasteResponse(404, PasteStatus.DELETED, Optional.empty(), policy);
        }
        PasteMetadata paste = metadata.get();
        if (policy.disposition() == CacheDisposition.NEGATIVE_TOMBSTONE || paste.expiredAt(now)) {
            return new ReadPasteResponse(410, paste.status(), Optional.empty(), policy);
        }
        if (policy.disposition() == CacheDisposition.PENDING_RESTRICTED) {
            return new ReadPasteResponse(202, paste.status(), Optional.empty(), policy);
        }
        if (!paste.status().serveable()) {
            return new ReadPasteResponse(403, paste.status(), Optional.empty(), policy);
        }
        return new ReadPasteResponse(200, paste.status(), blobStore.read(paste.blobUri()).map(BlobObject::bytes), policy);
    }

    public PasteMetadata delete(PasteId id, Instant now) {
        PasteMetadata metadata = metadataStore.find(id).orElseThrow();
        return metadataStore.transition(id, metadata.version(), PasteStatus.DELETED, now);
    }
}
