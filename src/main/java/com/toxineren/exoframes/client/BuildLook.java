package com.toxineren.exoframes.client;

import com.toxineren.exoframes.core.frame.FrameBuild;
import java.util.Objects;

/**
 * I numeri del solo disegno di una corporatura (design exoframe pesante §2.3): la tabella del client accanto a
 * {@link FrameBuild}, che tiene i numeri che servono al server o ai due lati. Java puro, senza classi di Minecraft:
 * le costanti di oggi che {@link #STANDARD} prende dalle loro classi sono costanti di compilazione. {@link #STANDARD}
 * ha le costanti di oggi, che non cambiano (design exoframe pesante §2.6); {@link #HEAVY} i valori del design. Le
 * distanze sono in pixel del modello, quelle del braccio e della mano in pixel della tuta non scalata, come le
 * costanti di oggi.
 *
 * @param scale la scala della tuta attorno ai piedi, e dell'oggetto nella sua mano
 * @param pilotRaisePx il sollevamento del pilota nello spazio del modello del giocatore
 * @param palmOutPx il centro del palmo della tuta verso l'esterno, dal perno del braccio
 * @param palmDownPx il centro del palmo lungo il braccio, dal perno
 * @param palmZPx il centro del palmo in profondita', dal perno
 * @param gripOutPx l'oggetto impugnato verso l'esterno, dal punto d'impugnatura del gioco base
 * @param gripDownPx l'oggetto impugnato lungo il braccio, verso la mano; negativo, verso la spalla
 * @param gripZPx l'oggetto impugnato in profondita', verso la schiena
 * @param armScale la grandezza K del braccio della tuta in prima persona
 * @param armShiftPx lo spostamento del palmo in prima persona lungo la direzione laterale
 * @param headDownLimitDeg di quanti gradi al piu' la testa della tuta guarda in giu'; infinito: nessun limite
 * @param previewPxPerBlock i pixel dell'interfaccia per blocco nell'anteprima della stazione (design exoframe pesante
 *                          §12.11)
 * @param slownessNarrowsView vero se la lentezza della tuta stringe la visuale di chi la indossa, come fa nel gioco
 *                            ogni lentezza; falso se {@link SuitFov} la toglie dal conto (design exoframe pesante
 *                            §12.7)
 * @param cameraFactor per quanto {@link SuitCamera} moltiplica la distanza che il gioco chiede per la telecamera in
 *                     terza persona di chi indossa la tuta; 1: quella del gioco (design exoframe pesante §14.8)
 * @param crouchDownPx di quanto {@link PilotPose} porta il pilota accovacciato piu' in basso di dove lo mette il gioco,
 *                     perche' segua il busto della tuta; 0: dove lo mette il gioco (design exoframe pesante §14.13)
 * @param crouchBackPx di quanto lo porta piu' verso la schiena, per la stessa ragione
 */
public record BuildLook(float scale, float pilotRaisePx, float palmOutPx, float palmDownPx, float palmZPx,
        float gripOutPx, float gripDownPx, float gripZPx, float armScale, float armShiftPx, float headDownLimitDeg,
        float previewPxPerBlock, boolean slownessNarrowsView, double cameraFactor, float crouchDownPx,
        float crouchBackPx) {

    /** Il telaio di oggi: le costanti di oggi, e la testa senza limite. */
    public static final BuildLook STANDARD = new BuildLook(SuitScale.S, SuitScale.PILOT_RAISE_PX,
            FirstPersonArm.SUIT_PALM_OUT_PX, FirstPersonArm.SUIT_PALM_DOWN_PX, 0f, PilotPose.HAND_OFFSET_OUT_PX,
            PilotPose.HAND_OFFSET_DOWN_PX, 0f, FirstPersonArm.SCALE, FirstPersonArm.SIDE_SHIFT_PX,
            Float.POSITIVE_INFINITY, SuitPreview.PIXELS_PER_BLOCK, true, 1.0, 0f, 0f);

    /**
     * Il pesante: scala 3 e il pilota sollevato di 12 volte la scala, 36 px (design exoframe pesante §3.1); il palmo
     * nel cavo della mano, appena sotto il suo tetto, (-7,125; 13,125; -0,125) con il perno in (-5, 22, 0) (§3.5, §16);
     * l'impugnatura che porta il punto del gioco base al centro di quel cavo, (-7,125; 12,875; -0,125), attorno a cui
     * la mano si chiude (§16); il braccio in prima persona a K 1,3 senza spostamento (§3.5); la testa al piu' 20 gradi
     * in giu' (§3.2); l'anteprima a 22 pixel per blocco, il numero intero piu' alto con cui il pesante armato sta tutto
     * nel ritaglio della stazione (§3.7, §12.11); la sua lentezza non stringe la visuale (§12.7); la telecamera in
     * terza persona una volta e mezza piu' lontana, 6 blocchi invece di 4 (§14.8); il pilota accovacciato 4,931 px piu'
     * in basso e 5,753 verso la schiena, dove lo vuole il busto della tuta (§14.13, {@link PilotPose#crouchShiftPx}).
     */
    public static final BuildLook HEAVY = new BuildLook(3f, 36f, 2.125f, 8.875f, -0.125f, 1.125f, -0.875f, 1.875f,
            1.3f, 0f, 20f, 22f, false, 1.5, 4.931f, 5.753f);

    /** La riga della corporatura. */
    public static BuildLook of(FrameBuild build) {
        return switch (Objects.requireNonNull(build, "build must not be null")) {
            case STANDARD -> STANDARD;
            case HEAVY -> HEAVY;
        };
    }
}
