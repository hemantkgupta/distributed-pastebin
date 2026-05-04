package com.hkg.designpastebin.security;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class SignedUrlSignerTest {
    @Test
    void rejectsExpiredSignature() {
        SignedUrlSigner signer = new SignedUrlSigner("test-secret".getBytes());
        Instant expiresAt = Instant.EPOCH.plusSeconds(10);
        String signature = signer.sign("/objects/a", expiresAt);

        assertThat(signer.verify("/objects/a", expiresAt, signature, Instant.EPOCH.plusSeconds(11))).isFalse();
        assertThat(signer.verify("/objects/a", expiresAt, signature, Instant.EPOCH.plusSeconds(1))).isTrue();
    }
}
