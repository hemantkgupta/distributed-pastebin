package com.hkg.designpastebin.node;

import com.hkg.designpastebin.content.BlobReconciler;
import com.hkg.designpastebin.content.BlobStore;
import com.hkg.designpastebin.content.ReconciliationDiff;
import com.hkg.designpastebin.metadata.MetadataStore;

import java.util.stream.Collectors;

public final class PastebinReconciliation {
    private final BlobStore blobStore;
    private final MetadataStore metadataStore;
    private final BlobReconciler reconciler = new BlobReconciler();

    public PastebinReconciliation(BlobStore blobStore, MetadataStore metadataStore) {
        this.blobStore = blobStore;
        this.metadataStore = metadataStore;
    }

    public ReconciliationDiff inspect() {
        return reconciler.diff(
                blobStore.listUris(),
                metadataStore.all().stream().map(metadata -> metadata.blobUri()).collect(Collectors.toSet())
        );
    }
}
