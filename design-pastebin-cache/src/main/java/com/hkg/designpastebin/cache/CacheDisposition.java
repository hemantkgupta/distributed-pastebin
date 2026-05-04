package com.hkg.designpastebin.cache;

public enum CacheDisposition {
    PUBLIC_CACHEABLE,
    PRIVATE_NO_STORE,
    NEGATIVE_TOMBSTONE,
    PENDING_RESTRICTED,
    NOT_FOUND
}
