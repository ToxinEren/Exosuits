package com.toxineren.exoframes.core.frame;

import com.toxineren.exoframes.core.armor.PieceSlot;
import java.util.List;
import java.util.Optional;

/**
 * La corporatura di un telaio (design exoframe pesante §2.2, §2.3): il telaio di oggi ({@link #STANDARD}) o il pesante
 * ({@link #HEAVY}). Nasce con lo stato del telaio e non cambia mai ({@link FrameState#build()}). Qui stanno i numeri
 * che servono al server o ai due lati (§2.5): ingombro e occhi di chi lo indossa, culling, portata, telaio piazzato e i
 * confini del clic che lo smonta a mano (§12.6); quelli del solo disegno stanno in una tabella del client.
 * {@link #STANDARD} ha le costanti di oggi, calcolate con la stessa espressione (§2.6). I numeri di questa tabella non
 * vengono dalla config: server e client devono avere per forza gli stessi (§2.4). I tre moltiplicatori del pesante
 * (protezione, consumi e rallentamento), che servono al solo server, stanno nella sezione {@code heavy} della config
 * (§12.4).
 * <p>
 * Le altezze sono {@code float}, calcolate come il gioco: l'altezza o gli occhi del giocatore vanilla nella posa, per
 * il fattore verticale {@link #heightScale()}. A carponi e a nuoto il gioco fa lo stesso con 0,6 e 0,4.
 */
public enum FrameBuild {
    /**
     * Il telaio di oggi: le costanti di oggi e la portata del gioco (design exoframe pesante §2.6); piazzato, le gambe
     * sotto 1,1 dai piedi, la testa da 2,2 e in mezzo solo il busto e le braccia (§12.6).
     */
    STANDARD("standard", 1.65f, 0.8f, 1.0f, 1.0f, 0.4f, 4.5, 3.0, 1.1, 2.2, List.of()),
    /**
     * Il pesante (design exoframe pesante §2.5, §3.3, §3.4): 0,8 x 4,95 in piedi, con gli occhi a 4,455 nella fessura
     * della visiera, e la portata di 5,75 sui blocchi e di 4,5 sulle entita'; piazzato, le gambe sotto 2,1 dai piedi,
     * la testa da 4,2 e in mezzo, dopo il busto e le braccia, anche l'elmo (§12.6).
     */
    HEAVY("heavy", 2.75f, 0.8f, 1.6f, 1.3f, 0.5f, 5.75, 4.5, 2.1, 4.2, List.of(PieceSlot.HELMET));

    /** La portata del gioco sui blocchi, in blocchi dagli occhi. */
    public static final double VANILLA_BLOCK_REACH = 4.5;

    /** La portata del gioco sulle entita', in blocchi dagli occhi. */
    public static final double VANILLA_ENTITY_REACH = 3.0;

    private final String id;
    private final float heightScale;
    private final float width;
    private final float cullingMargin;
    private final float placedCullingMargin;
    private final float openingMargin;
    private final double blockReach;
    private final double entityReach;
    private final double legsTop;
    private final double headBottom;
    private final List<PieceSlot> middleTail;

    FrameBuild(String id, float heightScale, float width, float cullingMargin, float placedCullingMargin,
            float openingMargin, double blockReach, double entityReach, double legsTop, double headBottom,
            List<PieceSlot> middleTail) {
        this.id = id;
        this.heightScale = heightScale;
        this.width = width;
        this.cullingMargin = cullingMargin;
        this.placedCullingMargin = placedCullingMargin;
        this.openingMargin = openingMargin;
        this.blockReach = blockReach;
        this.entityReach = entityReach;
        this.legsTop = legsTop;
        this.headBottom = headBottom;
        this.middleTail = middleTail;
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
     * §3.3): con gli 0,5 che il gioco aggiunge, copre la tuta con i suoi moduli fino a 1,9 blocchi dal centro nel
     * telaio di oggi e a 2,5 nel pesante. Ne esce solo la lama, tutta fuori durante un colpo (design moduli §15.6).
     */
    public float cullingMargin() {
        return cullingMargin;
    }

    /**
     * Allargamento orizzontale, per lato, del riquadro di culling del telaio piazzato (design exoframe pesante §3.3).
     * Fermo e con le braccia giu' gli basta meno che a chi lo indossa: con i moduli arriva a 1,51 blocchi dal centro
     * nel telaio di oggi e a 1,83 nel pesante.
     */
    public double placedCullingMargin() {
        return placedCullingMargin;
    }

    /**
     * Allargamento orizzontale, per lato, in piu' di {@link #cullingMargin} o di {@link #placedCullingMargin}, mentre
     * la tuta si apre (design M4 §23.4): tutta aperta, da ferma e con i moduli, arriva a 1,85 blocchi dal centro nel
     * telaio di oggi e a 2,44 nel pesante.
     */
    public float openingMargin() {
        return openingMargin;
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

    /**
     * Dove finiscono le gambe del telaio piazzato, in blocchi dai piedi: un clic piu' in basso e' sulle gambe (design
     * exoframe pesante §12.6).
     */
    public double legsTop() {
        return legsTop;
    }

    /**
     * Dove comincia la testa del telaio piazzato, in blocchi dai piedi: un clic a questa altezza o piu' in su e' sulla
     * testa, e fra le gambe e lei c'e' la fascia di mezzo, il busto e le braccia (design exoframe pesante §12.6).
     */
    public double headBottom() {
        return headBottom;
    }

    /**
     * Che cosa segue il busto e le braccia nella fascia di mezzo del telaio piazzato, nell'ordine in cui il clic lo
     * smonta (design exoframe pesante §12.6): nulla nel telaio di oggi; nel pesante l'elmo, perche' chi lo smonta da
     * terra, accovacciato, arriva al piu' a 4,27 dai piedi, appena sopra dove comincia la testa. Non modificabile.
     */
    public List<PieceSlot> middleTail() {
        return middleTail;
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
