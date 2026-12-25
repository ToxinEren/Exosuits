package com.toxineren.exoframes.core.station;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.toxineren.exoframes.core.armor.Appearance;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

/**
 * Le sedici tinte (design M4 §5.9 e §21.3, punto 1), scritte qui una seconda volta, a mano, nell'ordine del gioco. Un
 * valore non cambia piu' dopo l'uscita: i pezzi dipinti e i preset salvati con quello vecchio avrebbero un colore che
 * nessuna tinta fa. Qui non si confrontano con quelle del gioco: senza avviarlo, la sua classe delle tinte non si
 * carica su ogni variante.
 */
class DyePaletteTest {
    /** Una tinta del gioco: il nome, il colore e la chiave con cui il client ne traduce il nome. */
    private record Dye(String name, int rgb, String nameKey) {
    }

    /** L'indice di una tinta e' il suo posto in questa lista. */
    private static final List<Dye> GAME_ORDER = List.of(
            new Dye("white", 0xF9FFFE, "item.minecraft.white_dye"),
            new Dye("orange", 0xF9801D, "item.minecraft.orange_dye"),
            new Dye("magenta", 0xC74EBD, "item.minecraft.magenta_dye"),
            new Dye("light_blue", 0x3AB3DA, "item.minecraft.light_blue_dye"),
            new Dye("yellow", 0xFED83D, "item.minecraft.yellow_dye"),
            new Dye("lime", 0x80C71F, "item.minecraft.lime_dye"),
            new Dye("pink", 0xF38BAA, "item.minecraft.pink_dye"),
            new Dye("gray", 0x474F52, "item.minecraft.gray_dye"),
            new Dye("light_gray", 0x9D9D97, "item.minecraft.light_gray_dye"),
            new Dye("cyan", 0x169C9C, "item.minecraft.cyan_dye"),
            new Dye("purple", 0x8932B8, "item.minecraft.purple_dye"),
            new Dye("blue", 0x3C44AA, "item.minecraft.blue_dye"),
            new Dye("brown", 0x835432, "item.minecraft.brown_dye"),
            new Dye("green", 0x5E7C16, "item.minecraft.green_dye"),
            new Dye("red", 0xB02E26, "item.minecraft.red_dye"),
            new Dye("black", 0x1D1D21, "item.minecraft.black_dye"));

    @Test
    void sixteenDyesInGameOrder() {
        assertEquals(16, DyePalette.DYES);
        assertEquals(DyePalette.DYES, GAME_ORDER.size());
        for (int dye = 0; dye < DyePalette.DYES; dye++) {
            Dye game = GAME_ORDER.get(dye);
            assertEquals(String.format("%06X", game.rgb()), String.format("%06X", DyePalette.rgb(dye)),
                    "colour of dye " + dye);
            assertEquals(game.name(), DyePalette.name(dye), "name of dye " + dye);
            assertEquals(game.nameKey(), DyePalette.nameKey(dye), "name key of dye " + dye);
        }
        assertEquals(16, GAME_ORDER.stream().map(Dye::rgb).distinct().count(), "different colours");
        assertEquals(16, GAME_ORDER.stream().map(Dye::name).distinct().count(), "different names");
    }

    @Test
    void everyColourFindsItsDyeAndNothingElseDoes() {
        for (int dye = 0; dye < DyePalette.DYES; dye++) {
            assertEquals(OptionalInt.of(dye), DyePalette.byRgb(DyePalette.rgb(dye)), DyePalette.name(dye));
        }
        // due colori qualunque, i due del Rottame, il magenta delle prove, il non dipinto e un bianco con l'alfa
        for (int rgb : new int[] {0x3A6EA5, 0xD9D9D9, 0x8A6F52, 0x4A4F55, 0xFF00FF, Appearance.UNPAINTED,
                0xFFF9FFFE}) {
            assertEquals(OptionalInt.empty(), DyePalette.byRgb(rgb), String.format("%08X", rgb));
        }
    }

    @Test
    void indexOutsideZeroToFifteenIsRejected() {
        for (int dye : new int[] {-1, 16}) {
            String message = "dye must be in [0, 15]: " + dye;
            assertEquals(message, assertThrows(IllegalArgumentException.class, () -> DyePalette.rgb(dye))
                    .getMessage());
            assertEquals(message, assertThrows(IllegalArgumentException.class, () -> DyePalette.name(dye))
                    .getMessage());
            assertEquals(message, assertThrows(IllegalArgumentException.class, () -> DyePalette.nameKey(dye))
                    .getMessage());
        }
    }
}
