package com.hkg.designpastebin.id;

import com.hkg.designpastebin.common.PasteId;

import java.security.SecureRandom;
import java.util.Objects;

public final class RandomPasteIdGenerator {
    private static final char[] BASE62 = "0123456789ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz".toCharArray();

    private final SecureRandom random;
    private final int length;

    public RandomPasteIdGenerator() {
        this(new SecureRandom(), 10);
    }

    public RandomPasteIdGenerator(SecureRandom random, int length) {
        this.random = Objects.requireNonNull(random, "random");
        if (length < 8 || length > 16) {
            throw new IllegalArgumentException("length must be between 8 and 16");
        }
        this.length = length;
    }

    public PasteId nextId() {
        char[] chars = new char[length];
        for (int i = 0; i < chars.length; i++) {
            chars[i] = BASE62[random.nextInt(BASE62.length)];
        }
        return new PasteId(new String(chars));
    }
}
