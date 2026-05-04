package com.hkg.designpastebin.common;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Objects;
import java.util.Set;

public record SafetyVerdict(boolean clean, Set<SafetyCategory> categories, String scannerVersion) {
    public SafetyVerdict {
        Objects.requireNonNull(categories, "categories");
        Objects.requireNonNull(scannerVersion, "scannerVersion");
        categories = Collections.unmodifiableSet(EnumSet.copyOf(categories));
    }

    public static SafetyVerdict clean(String scannerVersion) {
        return new SafetyVerdict(true, EnumSet.of(SafetyCategory.CLEAN), scannerVersion);
    }

    public static SafetyVerdict flagged(Set<SafetyCategory> categories, String scannerVersion) {
        EnumSet<SafetyCategory> copy = categories.isEmpty()
                ? EnumSet.of(SafetyCategory.REVIEW_REQUIRED)
                : EnumSet.copyOf(categories);
        copy.remove(SafetyCategory.CLEAN);
        return new SafetyVerdict(false, copy, scannerVersion);
    }
}
