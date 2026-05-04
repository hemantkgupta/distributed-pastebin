package com.hkg.designpastebin.content;

import java.time.Instant;
import java.util.LinkedHashSet;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public final class InMemoryBlobStore implements BlobStore {
    private final ConcurrentHashMap<String, BlobObject> objects = new ConcurrentHashMap<>();

    @Override
    public BlobObject putImmutable(String uri, byte[] bytes, Instant now) {
        BlobObject object = new BlobObject(uri, bytes, Checksum.sha256(bytes), now);
        BlobObject existing = objects.putIfAbsent(uri, object);
        if (existing != null) {
            throw new IllegalStateException("immutable blob already exists: " + uri);
        }
        return object;
    }

    @Override
    public Optional<BlobObject> read(String uri) {
        return Optional.ofNullable(objects.get(uri));
    }

    @Override
    public boolean delete(String uri) {
        return objects.remove(uri) != null;
    }

    @Override
    public Set<String> listUris() {
        return new LinkedHashSet<>(objects.keySet());
    }
}
