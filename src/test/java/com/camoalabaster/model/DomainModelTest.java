package com.camoalabaster.model;

import com.camoalabaster.model.TarotCard.Arcana;
import com.camoalabaster.model.TarotCard.Suit;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DomainModelTest {

    @Test
    void moodFromStringHandlesCaseWhitespaceAndFallbacks() {
        assertThat(Mood.fromString("existential")).isEqualTo(Mood.EXISTENTIAL);
        assertThat(Mood.fromString("  CYNICAL \n")).isEqualTo(Mood.CYNICAL);
        assertThat(Mood.fromString("unknown_mood")).isEqualTo(Mood.DETACHED);
        assertThat(Mood.fromString(null)).isEqualTo(Mood.DETACHED);
        assertThat(Mood.fromString("   ")).isEqualTo(Mood.DETACHED);
    }

    @Test
    void headlineFormatsCleanlyAndRejectsBlankFields() {
        Instant now = Instant.parse("2026-12-13T12:00:00Z");
        Headline headline = new Headline("Nature", "Microplastics found in deep ocean trenches", "https://nature.com", now);

        assertThat(headline.formatted()).isEqualTo("[Nature] Microplastics found in deep ocean trenches");
        assertThat(headline.fetchedAt()).isEqualTo(now);

        assertThatThrownBy(() -> new Headline("  ", "Valid Title", null, now))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Headline("Nature", "", null, now))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void diaryEntryDefensivelyCopiesHeadlinesList() {
        TarotCard card = new TarotCard("The Tower", Arcana.MAJOR, Suit.NONE, true);
        Headline h1 = new Headline("Drudge", "Markets jitter on AI compute crunch", null, Instant.now());
        List<Headline> mutableList = new ArrayList<>(List.of(h1));

        DiaryEntry entry = new DiaryEntry(
                LocalDate.of(2026, 12, 13),
                card,
                mutableList,
                "Humanity builds towers of silicon while worrying about electricity.",
                Mood.CYNICAL
        );

        // Mutating original list must not affect DiaryEntry
        mutableList.clear();
        assertThat(entry.headlines()).hasSize(1);
        assertThatThrownBy(() -> entry.headlines().add(h1))
                .isInstanceOf(UnsupportedOperationException.class);
    }

    @Test
    void songRejectsBlankTitleOrLyrics() {
        LocalDate today = LocalDate.of(2026, 12, 13);

        // lol, "human infrastructure anxiety"
        Song validSong = new Song(
                today,
                "Silicon Tower",
                "124 BPM, dark synth-pop, icy vocals",
                "[Verse 1]\nCounting watts in the dark...",
                "A reflection on human infrastructure anxiety."
        );
        assertThat(validSong.title()).isEqualTo("Silicon Tower");

        assertThatThrownBy(() -> new Song(today, " ", "synth-pop", "[Verse 1]\nLyrics", "Summary"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new Song(today, "Title", "synth-pop", "", "Summary"))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
