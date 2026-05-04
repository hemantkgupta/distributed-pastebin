package com.hkg.designpastebin.abuse;

import com.hkg.designpastebin.common.PasteId;
import com.hkg.designpastebin.common.PasteStatus;
import com.hkg.designpastebin.common.SafetyVerdict;
import com.hkg.designpastebin.metadata.MetadataStore;

import java.time.Instant;

public final class ScanVerdictApplier {
    private final MetadataStore metadataStore;

    public ScanVerdictApplier(MetadataStore metadataStore) {
        this.metadataStore = metadataStore;
    }

    public void apply(PasteId id, long expectedVersion, SafetyVerdict verdict, Instant now) {
        metadataStore.attachVerdict(id, expectedVersion, verdict);
        long verdictVersion = expectedVersion + 1;
        if (verdict.clean()) {
            metadataStore.transition(id, verdictVersion, PasteStatus.ACTIVE, now);
        } else {
            metadataStore.transition(id, verdictVersion, PasteStatus.FLAGGED, now);
        }
    }
}
