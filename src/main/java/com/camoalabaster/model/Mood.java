package com.camoalabaster.model;

public enum Mood {
    DETACHED,
    EXISTENTIAL,
    CYNICAL,
    MANIC,
    MELANCHOLIC;

    public static Mood fromString(String raw) {
        if (raw == null || raw.isBlank()) {
            return DETACHED;
        }
        try {
            return Mood.valueOf(raw.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return DETACHED;
        }
    }
}