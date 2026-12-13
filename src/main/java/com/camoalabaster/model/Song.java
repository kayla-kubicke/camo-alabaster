package com.camoalabaster.model;

import java.time.LocalDate;
import java.util.Objects;

public record Song(
        LocalDate date,
        String title,
        String styleTags,
        String lyrics,
        String summary
) {
    public Song {
        Objects.requireNonNull(date, "date must not be null");
        Objects.requireNonNull(title, "title must not be null");
        Objects.requireNonNull(styleTags, "styleTags must not be null");
        Objects.requireNonNull(lyrics, "lyrics must not be null");
        Objects.requireNonNull(summary, "summary must not be null");

        if (title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        if (lyrics.isBlank()) {
            throw new IllegalArgumentException("lyrics must not be blank");
        }
    }
}
