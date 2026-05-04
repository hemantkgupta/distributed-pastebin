package com.hkg.designpastebin.security;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.time.Instant;
import java.util.Base64;
import java.util.Objects;

public final class SignedUrlSigner {
    private final byte[] secret;

    public SignedUrlSigner(byte[] secret) {
        this.secret = Objects.requireNonNull(secret, "secret").clone();
    }

    public String sign(String path, Instant expiresAt) {
        String payload = path + "\n" + expiresAt.getEpochSecond();
        return Base64.getUrlEncoder().withoutPadding().encodeToString(hmac(payload));
    }

    public boolean verify(String path, Instant expiresAt, String signature, Instant now) {
        if (!expiresAt.isAfter(now)) {
            return false;
        }
        return sign(path, expiresAt).equals(signature);
    }

    private byte[] hmac(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret, "HmacSHA256"));
            return mac.doFinal(payload.getBytes(StandardCharsets.UTF_8));
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("HMAC unavailable", e);
        }
    }
}
