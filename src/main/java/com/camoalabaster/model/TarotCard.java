package com.camoalabaster.model;

// Gem's description:
// "An immutable Java record holding the card's name, arcana/suit,
// and orientation, with a clean formatter for her diary prompts."

// The tarot card object, basically.
public record TarotCard(
        String name,
        Arcana arcana,
        Suit suit,
        boolean reversed
) implements CardCharacteristics {

    public enum Arcana {
        MAJOR, MINOR
    }

    public enum Suit {
        NONE, WANDS, CUPS, SWORDS, PENTACLES
    }

    @Override
    public String orientation() {
        String orientation = reversed ? "Reversed" : "Upright";
        return name + " (" + orientation + ")";
    }

    @Override
    public String description() {
        String type = (arcana == Arcana.MAJOR)
                ? "Major Arcana"
                : "Minor Arcana - " + suit.name();
        return orientation() + " [" + type + "]";
    }
}