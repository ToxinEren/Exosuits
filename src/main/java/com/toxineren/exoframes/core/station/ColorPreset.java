package com.toxineren.exoframes.core.station;

import com.toxineren.exoframes.core.armor.PieceSlot;
import java.util.Map;
import java.util.Objects;

/**
 * Un preset di colori (design M4 §5.10 e §21.5): la coppia di ogni slot che aveva un pezzo quando e' stato salvato,
 * cioe' {@link PaintPlan#mounted} di quel momento. Uno slot senza coppia non si tocca applicandolo; una coppia di due
 * colori del livello invece c'e', e riporta il pezzo al suo colore. Che cosa cambia e quanto costa lo dice
 * {@link PaintPlan#preset}. La mappa e' una copia non modificabile, nell'ordine di {@link PieceSlot}.
 *
 * @throws NullPointerException se la mappa, un suo slot o una sua coppia sono null
 */
public record ColorPreset(Map<PieceSlot, Colors> slots) {
    /** Il preset vuoto: nessuno slot ha una coppia, e applicarlo non cambia nulla. */
    public static final ColorPreset EMPTY = new ColorPreset(Map.of());

    public ColorPreset {
        slots = Colors.copyOf(Objects.requireNonNull(slots, "slots must not be null"));
    }
}
