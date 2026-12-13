package com.camoalabaster.mind;

import com.camoalabaster.model.CardCharacteristics;

// Gem's description:
// "The generic interface for any deck or randomizer
// Camo uses during her morning ritual."

// Just the generic card deck interface; requires card characteristics.
public interface OracleDeck<T extends CardCharacteristics> {
    T draw();
}