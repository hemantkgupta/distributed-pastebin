package com.hkg.designpastebin.content;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

public record ReconciliationDiff(Set<String> orphanBlobs, Set<String> danglingMetadata) {
    public ReconciliationDiff {
        orphanBlobs = Collections.unmodifiableSet(new LinkedHashSet<>(orphanBlobs));
        danglingMetadata = Collections.unmodifiableSet(new LinkedHashSet<>(danglingMetadata));
    }
}
