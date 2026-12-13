package com.camoalabaster.model;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

public record DiaryEntry(
        LocalDate date,
        TarotCard tarotCard,
        List<Headline> headlines,
        String reflection,
        Mood nextMood
) {
    public DiaryEntry {
        Objects.requireNonNull(date, "date must not be null");
        Objects.requireNonNull(tarotCard, "tarotCard must not be null");
        Objects.requireNonNull(reflection, "reflection must not be null");
        Objects.requireNonNull(nextMood, "nextMood must not be null");
        if (reflection.isBlank()) {
            throw new IllegalArgumentException("reflection must not be blank");
        }
        headlines = (headlines != null) ? List.copyOf(headlines) : List.of();
    }
}