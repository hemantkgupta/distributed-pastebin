package com.hkg.designpastebin.node;

import com.hkg.designpastebin.common.PasteMode;
import com.hkg.designpastebin.common.Visibility;

import java.time.Instant;
import java.util.Optional;

public record CreatePasteRequest(
        byte[] body,
        Optional<String> ownerId,
        Visibility visibility,
        PasteMode mode,
        Optional<Instant> expiresAt
) {
    public CreatePasteRequest {
        body = body.clone();
        ownerId = ownerId == null ? Optional.empty() : ownerId;
        expiresAt = expiresAt == null ? Optional.empty() : expiresAt;
    }
}
