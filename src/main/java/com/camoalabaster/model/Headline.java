package com.camoalabaster.model;

import java.time.Instant;
import java.util.Objects;

public record Headline(
        String source,
        String title,
        String url,
        Instant fetchedAt
) {
    public Headline {
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(title, "title must not be null");
        if (source.isBlank()) {
            throw new IllegalArgumentException("source must not be blank");
        }
        if (title.isBlank()) {
            throw new IllegalArgumentException("title must not be blank");
        }
        fetchedAt = (fetchedAt != null) ? fetchedAt : Instant.now();
    }

    public String formatted() {
        return "[" + source + "] " + title;
    }
}
