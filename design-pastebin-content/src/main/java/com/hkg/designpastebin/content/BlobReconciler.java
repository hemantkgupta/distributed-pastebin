package com.hkg.designpastebin.content;

import java.util.LinkedHashSet;
import java.util.Set;

public final class BlobReconciler {
    public ReconciliationDiff diff(Set<String> blobUris, Set<String> metadataBlobUris) {
        Set<String> orphanBlobs = new LinkedHashSet<>(blobUris);
        orphanBlobs.removeAll(metadataBlobUris);

        Set<String> danglingMetadata = new LinkedHashSet<>(metadataBlobUris);
        danglingMetadata.removeAll(blobUris);

        return new ReconciliationDiff(orphanBlobs, danglingMetadata);
    }
}
