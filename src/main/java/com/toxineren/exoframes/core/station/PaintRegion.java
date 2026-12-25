package com.toxineren.exoframes.core.station;

/**
 * Le due regioni di un pezzo che si dipingono (design M4 §5.9), ognuna con il suo colore in {@link Colors}. Se un pezzo
 * le ha tutte e due lo dice {@link PaintRegions}.
 */
public enum PaintRegion {
    /** La zona del colore primario: ogni pezzo ce l'ha. */
    PRIMARY,
    /** La zona del colore secondario: manca dove {@link PaintRegions#hasSecondary} dice di no. */
    SECONDARY
}
