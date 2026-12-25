package com.toxineren.exoframes.core.station;

import java.util.List;
import java.util.OptionalInt;

/**
 * Le sedici tinte del gioco base (design M4 §5.9 e §21.3, punto 1). Una tinta e' il suo indice, da 0 a 15, nell'ordine
 * di {@code DyeColor}; il colore e' il secondo intero del costruttore di quella classe, lo stesso su ogni versione. Sta
 * scritto qui perche' il gioco non lo da' uguale dappertutto: 1.20.1 lo tiene solo come tre {@code float}, 1.21.1 con
 * l'alfa.
 * <p>
 * I valori non cambiano piu' dopo l'uscita: i colori gia' salvati nei preset non sarebbero piu' di nessuna tinta, e
 * quei preset non si potrebbero pagare.
 */
public final class DyePalette {
    /** Quante sono le tinte. */
    public static final int DYES = 16;

    /** Una tinta: il nome che le da' {@code DyeColor.getName()} e il suo RGB. */
    private record Dye(String name, int rgb) {
    }

    private static final List<Dye> PALETTE = List.of(
            new Dye("white", 0xF9FFFE),
            new Dye("orange", 0xF9801D),
            new Dye("magenta", 0xC74EBD),
            new Dye("light_blue", 0x3AB3DA),
            new Dye("yellow", 0xFED83D),
            new Dye("lime", 0x80C71F),
            new Dye("pink", 0xF38BAA),
            new Dye("gray", 0x474F52),
            new Dye("light_gray", 0x9D9D97),
            new Dye("cyan", 0x169C9C),
            new Dye("purple", 0x8932B8),
            new Dye("blue", 0x3C44AA),
            new Dye("brown", 0x835432),
            new Dye("green", 0x5E7C16),
            new Dye("red", 0xB02E26),
            new Dye("black", 0x1D1D21));

    private DyePalette() {
    }

    /**
     * Il colore della tinta, RGB senza alfa.
     *
     * @throws IllegalArgumentException se l'indice non sta fra 0 e 15
     */
    public static int rgb(int dye) {
        return get(dye).rgb();
    }

    /**
     * Il nome della tinta nel gioco, per esempio {@code light_blue}.
     *
     * @throws IllegalArgumentException se l'indice non sta fra 0 e 15
     */
    public static String name(int dye) {
        return get(dye).name();
    }

    /**
     * La chiave del gioco base con il nome della tinta, che traduce il client: per esempio
     * {@code item.minecraft.light_blue_dye}.
     *
     * @throws IllegalArgumentException se l'indice non sta fra 0 e 15
     */
    public static String nameKey(int dye) {
        return "item.minecraft." + name(dye) + "_dye";
    }

    /** La tinta che fa esattamente quel colore; vuoto per ogni altro, anche vicino, e per il "non dipinto". */
    public static OptionalInt byRgb(int rgb) {
        for (int dye = 0; dye < DYES; dye++) {
            if (PALETTE.get(dye).rgb() == rgb) {
                return OptionalInt.of(dye);
            }
        }
        return OptionalInt.empty();
    }

    private static Dye get(int dye) {
        if (dye < 0 || dye >= DYES) {
            throw new IllegalArgumentException("dye must be in [0, " + (DYES - 1) + "]: " + dye);
        }
        return PALETTE.get(dye);
    }
}
