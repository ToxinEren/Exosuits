package com.toxineren.exoframes.core.station;

import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceSlot;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Objects;

/**
 * I due colori di un pezzo, senza le decalcomanie (design M4 §21.7): ognuno e' un RGB in [0, 0xFFFFFF], oppure
 * {@link Appearance#UNPAINTED}, il colore del livello.
 *
 * @throws IllegalArgumentException se un colore non e' ne' l'uno ne' l'altro
 */
public record Colors(int primary, int secondary) {
    public Colors {
        checkColor("primary", primary);
        checkColor("secondary", secondary);
    }

    /**
     * I due colori di un aspetto.
     *
     * @throws NullPointerException se l'aspetto e' null
     */
    public static Colors of(Appearance look) {
        return new Colors(look.primary(), look.secondary());
    }

    /**
     * Il colore di quella regione.
     *
     * @throws NullPointerException se la regione e' null
     */
    public int get(PaintRegion region) {
        return switch (region) {
            case PRIMARY -> primary;
            case SECONDARY -> secondary;
        };
    }

    /**
     * Questi colori con quella regione cambiata; l'altra resta com'e'.
     *
     * @throws NullPointerException se la regione e' null
     * @throws IllegalArgumentException se il colore non e' un RGB ne' {@link Appearance#UNPAINTED}
     */
    public Colors with(PaintRegion region, int colour) {
        return switch (region) {
            case PRIMARY -> new Colors(colour, secondary);
            case SECONDARY -> new Colors(primary, colour);
        };
    }

    /**
     * L'aspetto di prima con questi due colori: le sue decalcomanie restano (design M4 §21.3, punto 3).
     *
     * @throws NullPointerException se l'aspetto e' null
     */
    public Appearance over(Appearance old) {
        return new Appearance(primary, secondary, old.decals());
    }

    /**
     * Rifiuta un colore che non e' un RGB ne' {@link Appearance#UNPAINTED}; {@code name} dice quale, nel messaggio.
     *
     * @throws IllegalArgumentException se il colore non e' ne' l'uno ne' l'altro
     */
    static void checkColor(String name, int color) {
        if (color != Appearance.UNPAINTED && (color < 0 || color > 0xFFFFFF)) {
            throw new IllegalArgumentException(name + " color must be UNPAINTED or in [0, 0xFFFFFF]: " + color);
        }
    }

    /**
     * Una copia non modificabile dei colori per slot, nell'ordine di {@link PieceSlot}.
     *
     * @throws NullPointerException se la mappa, un suo slot o i suoi colori sono null
     */
    static Map<PieceSlot, Colors> copyOf(Map<PieceSlot, Colors> bySlot) {
        Map<PieceSlot, Colors> copy = new EnumMap<>(PieceSlot.class);
        bySlot.forEach((slot, colours) -> copy.put(Objects.requireNonNull(slot, "piece slot must not be null"),
                Objects.requireNonNull(colours, () -> "colors of " + slot + " must not be null")));
        return Collections.unmodifiableMap(copy);
    }
}
