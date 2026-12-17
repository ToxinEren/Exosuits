package com.toxineren.exoframes.core.frame;

import java.util.Optional;

/**
 * La corporatura di un telaio (design exoframe pesante §2.2, §2.3): il telaio di oggi ({@link #STANDARD}) o il pesante
 * ({@link #HEAVY}). Nasce con lo stato del telaio e non cambia mai ({@link FrameState#build()}). Qui stanno i numeri
 * che servono al server o ai due lati (§2.5): ingombro e occhi di chi lo indossa, culling, telaio piazzato, portata;
 * quelli del solo disegno stanno in una tabella del client. {@link #STANDARD} ha le costanti di oggi, calcolate con la
 * stessa espressione (§2.6). Nessun numero viene dalla config: server e client devono avere per forza gli stessi
 * (§2.4).
 * <p>
 * Le altezze sono {@code float}, calcolate come il gioco: l'altezza o gli occhi del giocatore vanilla nella posa, per
 * il fattore verticale {@link #heightScale()}. A carponi e a nuoto il gioco fa lo stesso con 0,6 e 0,4.
 */
public enum FrameBuild {
    /** Il telaio di oggi: le costanti di oggi e la portata del gioco (design exoframe pesante §2.6). */
    STANDARD("standard", 1.65f, 0.8f, 0.5f, 4.5, 3.0),
    /**
     * Il pesante (design exoframe pesante §2.5, §3.3, §3.4): 0,8 x 4,95 in piedi, con gli occhi a 4,455 nella fessura
     * della visiera, e la portata di 5,75 sui blocchi e di 3,85 sulle entita'.
     */
    HEAVY("heavy", 2.75f, 0.8f, 0.8f, 5.75, 3.85);

    /** La portata del gioco sui blocchi, in blocchi dagli occhi. */
    public static final double VANILLA_BLOCK_REACH = 4.5;

    /** La portata del gioco sulle entita', in blocchi dagli occhi. */
    public static final double VANILLA_ENTITY_REACH = 3.0;

    private final String id;
    private final float heightScale;
    private final float width;
    private final float cullingMargin;
    private final double blockReach;
    private final double entityReach;

    FrameBuild(String id, float heightScale, float width, float cullingMargin, double blockReach,
            double entityReach) {
        this.id = id;
        this.heightScale = heightScale;
        this.width = width;
        this.cullingMargin = cullingMargin;
        this.blockReach = blockReach;
        this.entityReach = entityReach;
    }

    /** L'id della corporatura, minuscolo: quello che il registro dei telai scrive per il pesante. */
    public String id() {
        return id;
    }

    /**
     * Il fattore verticale dell'ingombro e degli occhi di chi indossa il telaio, rispetto al giocatore vanilla: uno
     * solo per il riquadro e per gli occhi (design exoframe pesante §3.3).
     */
    public float heightScale() {
        return heightScale;
    }

    /** La larghezza dell'ingombro di chi indossa il telaio, e del telaio piazzato. */
    public float width() {
        return width;
    }

    /**
     * Allargamento orizzontale, per lato, del riquadro di culling di chi indossa il telaio (design exoframe pesante
     * §3.3).
     */
    public float cullingMargin() {
        return cullingMargin;
    }

    /**
     * Allargamento orizzontale, per lato, del riquadro di culling del telaio piazzato: quello di chi lo indossa piu'
     * 0,5, un margine per i pezzi (design exoframe pesante §3.3).
     */
    public double placedCullingMargin() {
        return cullingMargin + 0.5;
    }

    /** L'altezza in piedi, anche del telaio piazzato: quella del giocatore vanilla, 1,8, per il fattore verticale. */
    public float standingHeight() {
        return 1.8f * heightScale;
    }

    /** Gli occhi in piedi: quelli del giocatore vanilla, 1,62, per il fattore verticale. */
    public float standingEyeHeight() {
        return 1.62f * heightScale;
    }

    /** L'altezza accovacciato: quella del giocatore vanilla, 1,5, per il fattore verticale. */
    public float crouchingHeight() {
        return 1.5f * heightScale;
    }

    /** Gli occhi accovacciato: quelli del giocatore vanilla, 1,27, per il fattore verticale. */
    public float crouchingEyeHeight() {
        return 1.27f * heightScale;
    }

    /** La portata sui blocchi, in blocchi dagli occhi (design exoframe pesante §3.4). */
    public double blockReach() {
        return blockReach;
    }

    /** La portata sulle entita', in blocchi dagli occhi (design exoframe pesante §3.4). */
    public double entityReach() {
        return entityReach;
    }

    /** La portata sui blocchi meno quella del gioco ({@link #VANILLA_BLOCK_REACH}): 0 per il telaio di oggi. */
    public double blockReachBonus() {
        return blockReach - VANILLA_BLOCK_REACH;
    }

    /** La portata sulle entita' meno quella del gioco ({@link #VANILLA_ENTITY_REACH}): 0 per il telaio di oggi. */
    public double entityReachBonus() {
        return entityReach - VANILLA_ENTITY_REACH;
    }

    /** La corporatura con l'id dato; vuoto per un id sconosciuto, anche scritto con le maiuscole, o null. */
    public static Optional<FrameBuild> byId(String id) {
        for (FrameBuild build : values()) {
            if (build.id.equals(id)) {
                return Optional.of(build);
            }
        }
        return Optional.empty();
    }
}
