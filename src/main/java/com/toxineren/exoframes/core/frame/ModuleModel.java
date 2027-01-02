package com.toxineren.exoframes.core.frame;

import java.util.Objects;

/**
 * I numeri dei modelli dei moduli che servono al codice, per corporatura: da dove escono le fiamme del jetpack, e di
 * quanto scorrono in giu' martelli e lame quando si usano (design moduli §15.4). In unita' del modello e nelle
 * coordinate dei file {@code geo/exoframe*_modules.geo.json}: y in su, z negativa davanti.
 * <p>
 * Sono quelli della grafica approvata dal proprietario, e cambiano solo con lei: un test li confronta con le geometrie.
 * Le parti del modello le nomina {@code compat/ModuleBones}.
 *
 * @param flameX quanto sta a lato la bocca di ogni ugello, da cui pende la fiamma: a destra x negativa, a sinistra
 *     positiva
 * @param flameY l'altezza della bocca
 * @param flameZ quanto sta dietro
 * @param ramTravel di quanto scendono i martelli dell'onda d'urto
 * @param edgeTravel di quanto la lama scende dalla custodia; nel pesante, il suo primo segmento
 * @param secondEdgeTravel di quanto il secondo segmento scende rispetto al primo, che scende anche lui; 0 nel telaio di
 *     oggi, dove la lama e' una sola
 */
public record ModuleModel(float flameX, float flameY, float flameZ, float ramTravel, float edgeTravel,
        float secondEdgeTravel) {
    private static final ModuleModel STANDARD = new ModuleModel(4.75f, 14.25f, 12.25f, 0.75f, 5.5f, 0f);
    private static final ModuleModel HEAVY = new ModuleModel(3.75f, 16f, 7.25f, 1.25f, 3.5f, 3.5f);

    /** I numeri dei moduli di una corporatura. */
    public static ModuleModel of(FrameBuild build) {
        return switch (Objects.requireNonNull(build, "build must not be null")) {
            case STANDARD -> STANDARD;
            case HEAVY -> HEAVY;
        };
    }
}
