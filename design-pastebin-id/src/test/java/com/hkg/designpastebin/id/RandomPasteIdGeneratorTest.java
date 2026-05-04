package com.hkg.designpastebin.id;

import org.junit.jupiter.api.Test;

import java.security.SecureRandom;

import static org.assertj.core.api.Assertions.assertThat;

class RandomPasteIdGeneratorTest {
    @Test
    void generatesBase62IdsWithConfiguredLength() {
        RandomPasteIdGenerator generator = new RandomPasteIdGenerator(new SecureRandom(), 10);

        String value = generator.nextId().value();

        assertThat(value).hasSize(10).matches("[0-9A-Za-z]{10}");
    }
}
