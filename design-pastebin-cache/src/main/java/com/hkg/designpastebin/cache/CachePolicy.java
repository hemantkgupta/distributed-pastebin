package com.hkg.designpastebin.cache;

import java.time.Duration;

public record CachePolicy(CacheDisposition disposition, Duration ttl, boolean cdnAllowed) {
    public static CachePolicy publicCache(Duration ttl) {
        return new CachePolicy(CacheDisposition.PUBLIC_CACHEABLE, ttl, true);
    }

    public static CachePolicy noStore(CacheDisposition disposition) {
        return new CachePolicy(disposition, Duration.ZERO, false);
    }

    public static CachePolicy tombstone(Duration ttl) {
        return new CachePolicy(CacheDisposition.NEGATIVE_TOMBSTONE, ttl, false);
    }
}
