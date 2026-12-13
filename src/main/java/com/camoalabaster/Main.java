package com.camoalabaster;

import com.camoalabaster.mind.OracleDeck;
import com.camoalabaster.mind.StandardTarotDeck;
import com.camoalabaster.model.TarotCard;

public class Main {
    public static void main(String[] args) {
        OracleDeck<TarotCard> deck = new StandardTarotDeck();

        System.out.println("=== Camo Alabaster: Morning Tarot Pull ===");
        for (int i = 1; i <= 3; i++) {
            TarotCard pull = deck.draw();
            System.out.println("Pull " + i + ": " + pull.description());
        }
    }
}