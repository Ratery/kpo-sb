package com.hse.finance.domain;

public final class Ids {
    private Ids() {
    }

    public static String requireId(String value) {
        if (value == null) {
            throw new IllegalArgumentException("Id cannot be null");
        }
        String trimmed = value.trim();
        if (trimmed.length() != 8) {
            throw new IllegalArgumentException("Id must contain exactly 8 characters");
        }
        return trimmed;
    }
}
