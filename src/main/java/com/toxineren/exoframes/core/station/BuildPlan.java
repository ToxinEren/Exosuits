package com.toxineren.exoframes.core.station;

import java.util.Objects;
import java.util.Optional;
import java.util.function.ToIntFunction;

/**
 * Se cio' che si ha basta per costruire (design moduli §6 e §7.3), in Java puro: la stessa risposta per il server, che
 * prende i materiali, e per la schermata, che li mostra.
 */
public final class BuildPlan {
    private BuildPlan() {
    }

    /**
     * Il primo materiale che non basta, nell'ordine del costo, con quanti ne servono in tutto: non quanti ne mancano.
     * Vuoto se bastano tutti, e sempre se il costo e' gratis. Non guarda la creativa, dove non si paga.
     *
     * @param owned quanti oggetti di quell'id ha chi costruisce
     * @throws NullPointerException se il costo o la funzione sono null
     */
    public static Optional<BuildCost.Line> missing(BuildCost cost, ToIntFunction<String> owned) {
        Objects.requireNonNull(cost, "cost must not be null");
        Objects.requireNonNull(owned, "owned must not be null");
        return cost.lines().stream().filter(line -> owned.applyAsInt(line.item()) < line.count()).findFirst();
    }
}
