package com.hkg.designpastebin.metadata;

import com.hkg.designpastebin.common.PasteId;
import com.hkg.designpastebin.common.PasteMetadata;
import com.hkg.designpastebin.common.PasteStatus;
import com.hkg.designpastebin.common.SafetyVerdict;

import java.time.Instant;
import java.util.Collection;
import java.util.Optional;

public interface MetadataStore {
    boolean saveIfAbsent(PasteMetadata metadata);

    Optional<PasteMetadata> find(PasteId id);

    PasteMetadata transition(PasteId id, long expectedVersion, PasteStatus nextStatus, Instant now);

    PasteMetadata attachVerdict(PasteId id, long expectedVersion, SafetyVerdict verdict);

    Collection<PasteMetadata> all();
}
