package com.hkg.designpastebin.content;

import java.time.Instant;
import java.util.Arrays;
import java.util.Objects;

public final class BlobObject {
    private final String uri;
    private final byte[] bytes;
    private final String checksumSha256;
    private final Instant createdAt;

    public BlobObject(String uri, byte[] bytes, String checksumSha256, Instant createdAt) {
        this.uri = Objects.requireNonNull(uri, "uri");
        this.bytes = Arrays.copyOf(Objects.requireNonNull(bytes, "bytes"), bytes.length);
        this.checksumSha256 = Objects.requireNonNull(checksumSha256, "checksumSha256");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt");
    }

    public String uri() {
        return uri;
    }

    public byte[] bytes() {
        return Arrays.copyOf(bytes, bytes.length);
    }

    public String checksumSha256() {
        return checksumSha256;
    }

    public Instant createdAt() {
        return createdAt;
    }

    public int size() {
        return bytes.length;
    }
}
