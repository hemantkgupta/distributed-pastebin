package com.hkg.designpastebin.node;

import com.hkg.designpastebin.cache.CachePolicy;
import com.hkg.designpastebin.common.PasteStatus;

import java.util.Arrays;
import java.util.Optional;

public final class ReadPasteResponse {
    private final int httpStatus;
    private final PasteStatus pasteStatus;
    private final Optional<byte[]> body;
    private final CachePolicy cachePolicy;

    public ReadPasteResponse(int httpStatus, PasteStatus pasteStatus, Optional<byte[]> body, CachePolicy cachePolicy) {
        this.httpStatus = httpStatus;
        this.pasteStatus = pasteStatus;
        this.body = body.map(bytes -> Arrays.copyOf(bytes, bytes.length));
        this.cachePolicy = cachePolicy;
    }

    public int httpStatus() {
        return httpStatus;
    }

    public PasteStatus pasteStatus() {
        return pasteStatus;
    }

    public Optional<byte[]> body() {
        return body.map(bytes -> Arrays.copyOf(bytes, bytes.length));
    }

    public CachePolicy cachePolicy() {
        return cachePolicy;
    }
}
