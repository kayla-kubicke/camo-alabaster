package com.camoalabaster.mind;

import com.camoalabaster.model.OracleDraw;

public interface OracleDeck<T extends OracleDraw> {
    T draw();
}