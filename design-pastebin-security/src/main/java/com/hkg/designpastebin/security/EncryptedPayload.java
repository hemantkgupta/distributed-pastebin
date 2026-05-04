package com.hkg.designpastebin.security;

import java.util.Arrays;

public final class EncryptedPayload {
    private final byte[] nonce;
    private final byte[] ciphertext;

    public EncryptedPayload(byte[] nonce, byte[] ciphertext) {
        this.nonce = Arrays.copyOf(nonce, nonce.length);
        this.ciphertext = Arrays.copyOf(ciphertext, ciphertext.length);
    }

    public byte[] nonce() {
        return Arrays.copyOf(nonce, nonce.length);
    }

    public byte[] ciphertext() {
        return Arrays.copyOf(ciphertext, ciphertext.length);
    }
}
