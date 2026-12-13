package com.camoalabaster.model;

// Gem's description:
// "A sealed interface representing any daily omen or symbolic pull Camo makes."

// Updated class and abstract method names so code is easier to read.
public sealed interface CardCharacteristics permits TarotCard {
    String orientation();
    String description();
}