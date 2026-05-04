package com.hkg.designpastebin.common;

public enum PasteStatus {
    PENDING,
    ACTIVE,
    RESTRICTED,
    FLAGGED,
    EXPIRED,
    DELETED;

    public boolean terminal() {
        return this == FLAGGED || this == EXPIRED || this == DELETED;
    }

    public boolean serveable() {
        return this == ACTIVE;
    }
}
