package com.camoalabaster.model;

public record TarotCard(
        String name,
        Arcana arcana,
        Suit suit,
        boolean reversed
) implements OracleDraw {

    public enum Arcana {
        MAJOR, MINOR
    }

    public enum Suit {
        NONE, WANDS, CUPS, SWORDS, PENTACLES
    }

    @Override
    public String label() {
        String orientation = reversed ? "Reversed" : "Upright";
        return name + " (" + orientation + ")";
    }

    @Override
    public String summary() {
        String type = (arcana == Arcana.MAJOR)
                ? "Major Arcana"
                : "Minor Arcana - " + suit.name();
        return label() + " [" + type + "]";
    }
}