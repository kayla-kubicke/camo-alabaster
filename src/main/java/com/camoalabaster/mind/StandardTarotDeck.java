package com.camoalabaster.mind;

import com.camoalabaster.model.TarotCard;
import com.camoalabaster.model.TarotCard.Arcana;
import com.camoalabaster.model.TarotCard.Suit;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.List;
import java.util.random.RandomGenerator;

// The actual tarot card deck object; responsible for selecting a card too.
public class StandardTarotDeck implements OracleDeck<TarotCard> {

    private static final List<String> MAJOR_NAMES = List.of(
            "The Fool", "The Magician", "The High Priestess", "The Empress", "The Emperor",
            "The Hierophant", "The Lovers", "The Chariot", "Strength", "The Hermit",
            "Wheel of Fortune", "Justice", "The Hanged Man", "Death", "Temperance",
            "The Devil", "The Tower", "The Star", "The Moon", "The Sun",
            "Judgement", "The World"
    );

    // Don't know why Gem didn't make a suit list. Info is sitting in buidlFullDeck()
    // in a for loop.

    private static final List<String> RANKS = List.of(
            "Ace", "Two", "Three", "Four", "Five", "Six", "Seven",
            "Eight", "Nine", "Ten", "Page", "Knight", "Queen", "King"
    );

    private final List<CardTemplate> deck;
    private final RandomGenerator random;

    private record CardTemplate(String name, Arcana arcana, Suit suit) {}

    public StandardTarotDeck() {
        this(new SecureRandom());
    }

    // Overloaded constructor makes deterministic unit testing easy
    // TODO: Prehaps, I want to update the seed to something... specific.
    public StandardTarotDeck(RandomGenerator random) {
        this.random = random;
        this.deck = buildFullDeck();
    }

    // Asked about the CardTemplate vs TarotCard design choice.
    // I see the choice both ways, just kept it the way it was.
    private List<CardTemplate> buildFullDeck() {
        List<CardTemplate> cards = new ArrayList<>(78);

        for (String major : MAJOR_NAMES) {
            cards.add(new CardTemplate(major, Arcana.MAJOR, Suit.NONE));
        }

        for (Suit suit : List.of(Suit.WANDS, Suit.CUPS, Suit.SWORDS, Suit.PENTACLES)) {
            String formattedSuit = suit.name().charAt(0) + suit.name().substring(1).toLowerCase();
            for (String rank : RANKS) {
                cards.add(new CardTemplate(rank + " of " + formattedSuit, Arcana.MINOR, suit));
            }
        }

        return List.copyOf(cards);
    }

    @Override
    public TarotCard draw() {
        CardTemplate template = deck.get(random.nextInt(deck.size()));
        boolean isReversed = random.nextBoolean();
        return new TarotCard(template.name(), template.arcana(), template.suit(), isReversed);
    }

    public int size() {
        return deck.size();
    }
}