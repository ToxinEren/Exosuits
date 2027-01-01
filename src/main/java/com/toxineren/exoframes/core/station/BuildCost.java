package com.toxineren.exoframes.core.station;

import java.util.List;
import java.util.Objects;

/**
 * Quanto costa costruire una cosa alla stazione (design moduli §6): al piu' {@value #MAX_LINES} materiali diversi,
 * nell'ordine in cui si mostrano e si cercano; nessuna riga vuol dire gratis. Un materiale e' l'id di un oggetto, in
 * testo: il core non conosce gli oggetti del gioco, e che l'id esista lo controlla {@code station/BuildMaterials}
 * all'avvio del server.
 *
 * @throws NullPointerException se la lista o una sua riga sono null
 * @throws IllegalArgumentException se le righe sono piu' di {@link #MAX_LINES}, o due hanno lo stesso oggetto
 */
public record BuildCost(List<Line> lines) {
    /** I materiali di un costo, al piu': i posti di una riga della pagina dove si costruisce. */
    public static final int MAX_LINES = 4;
    /** Quanti oggetti di un materiale, al piu': una pila. */
    public static final int MAX_COUNT = 64;

    /**
     * Un materiale del costo: l'id dell'oggetto e quanti ne servono.
     *
     * @throws NullPointerException se l'id e' null
     * @throws IllegalArgumentException se non ne servono da 1 a {@link #MAX_COUNT}
     */
    public record Line(String item, int count) {
        public Line {
            Objects.requireNonNull(item, "item must not be null");
            if (count < 1 || count > MAX_COUNT) {
                throw new IllegalArgumentException("count must be in [1, " + MAX_COUNT + "]: " + count);
            }
        }
    }

    public BuildCost {
        lines = List.copyOf(Objects.requireNonNull(lines, "lines must not be null"));
        if (lines.size() > MAX_LINES) {
            throw new IllegalArgumentException("lines must be at most " + MAX_LINES + ": " + lines);
        }
        if (lines.stream().map(Line::item).distinct().count() < lines.size()) {
            throw new IllegalArgumentException("each item must have one line: " + lines);
        }
    }
}
