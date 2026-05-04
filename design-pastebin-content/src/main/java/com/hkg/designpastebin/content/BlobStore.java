package com.hkg.designpastebin.content;

import java.time.Instant;
import java.util.Optional;
import java.util.Set;

public interface BlobStore {
    BlobObject putImmutable(String uri, byte[] bytes, Instant now);

    Optional<BlobObject> read(String uri);

    boolean delete(String uri);

    Set<String> listUris();
}
