package com.hkg.designpastebin.security;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class FragmentEncryptorTest {
    @Test
    void decryptsEncryptedPayloadWithFragmentKey() {
        FragmentEncryptor encryptor = new FragmentEncryptor();
        var key = encryptor.generateKey();

        EncryptedPayload payload = encryptor.encrypt(key, "secret paste".getBytes());

        assertThat(new String(encryptor.decrypt(key, payload))).isEqualTo("secret paste");
    }
}
