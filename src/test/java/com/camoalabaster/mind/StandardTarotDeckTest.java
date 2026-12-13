package com.camoalabaster.mind;

import com.camoalabaster.model.TarotCard;
import com.camoalabaster.model.TarotCard.Arcana;
import com.camoalabaster.model.TarotCard.Suit;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.random.RandomGenerator;

import static org.assertj.core.api.Assertions.assertThat;

class StandardTarotDeckTest {

    @Test
    void deckContainsExactly78Cards() {
        StandardTarotDeck deck = new StandardTarotDeck();
        assertThat(deck.size()).isEqualTo(78);
    }

    @Test
    void deckContainsAll22MajorAnd56MinorArcanaCards() {
        // Custom sequential generator to step through all 78 indices cleanly
        RandomGenerator sequentialRandom = new RandomGenerator() {
            private int index = 0;

            @Override
            public long nextLong() {
                return 0L;
            }

            @Override
            public int nextInt(int bound) {
                return index++ % bound;
            }

            @Override
            public boolean nextBoolean() {
                return false; // Always Upright for structural verification
            }
        };

        StandardTarotDeck deck = new StandardTarotDeck(sequentialRandom);
        List<TarotCard> allCards = new ArrayList<>(78);
        for (int i = 0; i < 78; i++) {
            allCards.add(deck.draw());
        }

        Set<String> uniqueNames = new HashSet<>();
        for (TarotCard card : allCards) {
            uniqueNames.add(card.name());
        }

        assertThat(uniqueNames).hasSize(78);
        assertThat(allCards)
                .filteredOn(card -> card.arcana() == Arcana.MAJOR)
                .hasSize(22);
        assertThat(allCards)
                .filteredOn(card -> card.arcana() == Arcana.MINOR)
                .hasSize(56);

        for (Suit suit : List.of(Suit.WANDS, Suit.CUPS, Suit.SWORDS, Suit.PENTACLES)) {
            assertThat(allCards)
                    .filteredOn(card -> card.suit() == suit)
                    .hasSize(14);
        }
    }

    @Test
    void seededGeneratorProducesDeterministicDraws() {
        StandardTarotDeck deckA = new StandardTarotDeck(new Random(42L));
        StandardTarotDeck deckB = new StandardTarotDeck(new Random(42L));

        for (int i = 0; i < 10; i++) {
            assertThat(deckA.draw()).isEqualTo(deckB.draw());
        }
    }

    @Test
    void cardCharacteristicsFormatOrientationAndDescriptionProperly() {
        TarotCard uprightFool = new TarotCard("The Fool", Arcana.MAJOR, Suit.NONE, false);
        TarotCard reversedCups = new TarotCard("Ace of Cups", Arcana.MINOR, Suit.CUPS, true);

        assertThat(uprightFool.orientation()).isEqualTo("The Fool (Upright)");
        assertThat(uprightFool.description()).isEqualTo("The Fool (Upright) [Major Arcana]");

        assertThat(reversedCups.orientation()).isEqualTo("Ace of Cups (Reversed)");
        assertThat(reversedCups.description()).isEqualTo("Ace of Cups (Reversed) [Minor Arcana - CUPS]");
    }
}
