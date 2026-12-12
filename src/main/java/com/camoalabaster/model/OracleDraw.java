package com.camoalabaster.model;

public sealed interface OracleDraw permits TarotCard {
    String label();
    String summary();
}