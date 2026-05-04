package com.hkg.designpastebin.common;

import java.util.Objects;

public record PasteId(String value) {
    public PasteId {
        Objects.requireNonNull(value, "value");
        if (!value.matches("[0-9A-Za-z]{8,16}")) {
            throw new IllegalArgumentException("paste id must be 8-16 Base62 characters");
        }
    }
}
