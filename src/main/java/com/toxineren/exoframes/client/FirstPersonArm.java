package com.toxineren.exoframes.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.toxineren.exoframes.compat.client.ClientCompat;
import com.toxineren.exoframes.compat.client.SuitView;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.frame.SuitMotion;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.joml.Quaternionf;

/**
 * Il braccio della tuta in prima persona (design, par. 13). Dovunque il gioco base disegna in prima persona il braccio
 * del giocatore (la mano principale vuota; il braccio o le braccia che reggono una mappa), chi indossa la tuta vede al
 * suo posto il braccio della tuta di quel lato: il braccio del telaio sempre, e il pezzo del braccio montato su quel
 * lato con lo stato e i colori che mostra la terza persona. Il braccio del pilota e la sua manica non si disegnano.
 * Senza la tuta, con un altro oggetto in mano e nel primo tick di un ingresso ({@link #onHandPrepared}) non cambia
 * nulla.
 * <p>
 * <b>Grandezza e posto.</b> Il braccio si disegna K volte la sua misura di modello, messo in modo che il centro del
 * palmo della tuta cada sul centro della mano del gioco base, spostato di s pixel lungo {@link #sideDirection}. K, s e
 * il palmo sono della corporatura della vista ({@link BuildLook#armScale}, {@link BuildLook#armShiftPx} e il palmo con
 * la sua z, {@link #suitPalmPx(BuildLook, boolean)}): nel telaio di oggi K {@link #SCALE} e s {@link #SIDE_SHIFT_PX};
 * nel pesante K 1,3 senza spostamento, l'unico candidato che passa i criteri al primo giro, con il palmo del pesante
 * (design exoframe pesante §3.5, §10.4). Nel sistema del braccio (origine nel perno, assi ruotati come il braccio di
 * base, pixel del modello, y verso la mano), con {@code h_v} = {@link #baseHandPx}, {@code h_s} = il palmo e
 * {@code d = s * sideDirection}, un punto {@code X} del braccio della tuta va in {@code h_v + d + K * (X - h_s)}: il
 * palmo ({@code X = h_s}) cade su {@code h_v + d}, e il perno ({@code X = 0}) va in {@code h_v + d - K * h_s}
 * ({@link #pivotShiftPx(BuildLook, boolean)}).
 * <p>
 * <b>Perche' nel sistema del braccio.</b> E' il sistema in cui il renderer della tuta mette l'osso del braccio (ne
 * copia perno e rotazione dal braccio del modello di base), quindi l'aritmetica vale in ogni posa: l'oscillazione del
 * colpo, il cambio d'oggetto e le pose della mappa vengono dalle trasformazioni del gioco base, a monte, e non si
 * rifanno. Una traslazione nello spazio della vista non andrebbe bene: su 1.21.1 la pila delle pose della mano
 * comincia con l'inversa della matrice della telecamera.
 * <p>
 * <b>Perche' {@code young}.</b> Il modello del giocatore nasce con il segno {@code young} acceso, e lo spegne solo il
 * disegno in terza persona; il renderer della tuta lo copia dal modello di base e rimpicciolirebbe il braccio come
 * quello di un cucciolo finche' il giocatore non passa dalla terza persona. Lo si spegne prima di disegnare.
 * <p>
 * Nessun campo statico di un tipo di Minecraft: i test unitari caricano la classe senza avviare il gioco.
 */
public final class FirstPersonArm {
    /**
     * K: quante volte la sua misura di modello e' grande il braccio in prima persona. Misurati nel client vero
     * (1.21.1-neoforge, 960x540, a riposo; le misure del valore scelto sono uguali al pixel sulle quattro varianti) i
     * candidati 1,65 (la scala della terza persona, {@link SuitScale#S}), 1,3 e 1,0 contro i criteri di design, par.
     * 13: (a) le nocche e le dita del pugno della tuta intere sullo schermo e un tratto di avambraccio in vista, nel
     * quarto in basso a destra; il palmo e l'avambraccio possono uscire dal bordo destro o da quello in basso, come il
     * braccio del gioco base esce dal bordo in basso, e il pollice non serve (a ogni grandezza resta dietro il palmo);
     * (b) nessun pixel nel mirino, nella barra degli oggetti e nel rettangolo dell'HUD della mano, design M4 §5.12
     * (nella 3d era la riga dell'energia, in alto a sinistra); (c) fra il 3 % e il 14 % dello schermo. Cosi' (a) l'ha
     * decisa chi coordina, dopo aver visto che nessuna grandezza tiene il palmo lontano dal bordo destro senza passare
     * dietro la barra. <b>1,3 con lo spostamento 4,5 l'ha scelto chi coordina, guardando gli scatti</b>, fra le
     * grandezze che passano, e non "il K piu' grande". Le misure sono di {@code tools/client/arm_measure.sh sagoma},
     * il braccio con i sei pezzi e, fra parentesi, il telaio nudo; il riquadro e' quello con i pezzi; "bordo da y" e'
     * la prima riga in cui lo scatto differisce da quello senza braccio nelle colonne x 952-959.
     * <ul>
     * <li>Con il palmo sul centro della mano di base ({@link #SIDE_SHIFT_PX} 0) nessun K passa (b), perche'
     * l'avambraccio finisce dietro la barra degli oggetti: 1,65 copertura 13,26 (11,87), barra 13175 (7965), riquadro
     * 469x237+491+303; 1,3 copertura 9,61 (8,55), barra 8468 (4469), riquadro 406x205+554+335; 1,0 copertura 7,05
     * (6,00), barra 4868 (1877), riquadro 358x177+602+363 (il telaio nudo non tocca il bordo destro; con i pezzi
     * bordo da y 514).</li>
     * <li>1,3 con 4,5, scelto: barra 0 (0), mirino 0, energia 0 (il rettangolo della riga dell'energia di allora,
     * 360x30+0+0), copertura 8,77 (7,72), riquadro 286x205+674+335 (260x205+700+335). Si vedono intere la fila di
     * nocche d'ottone e le tre dita scure, che arrivano a x 886; il palmo d'acciaio e' al bordo destro da y 420 circa
     * (bordo da y 407 (418): con i pezzi e' la piastra del dorso che lo copre), e sotto l'avambraccio esce dal bordo
     * destro e da quello in basso. Il pollice non si vede.</li>
     * <li>1,65 con 6,5 (a 6,0 barra 731): passa, copertura 10,33 (9,10), riquadro 288x237+672+303; nocche e dita
     * sullo schermo, ma il braccio copre un decimo dello schermo con il palmo contro il bordo destro da meta' altezza
     * (bordo da y 336 (361)).</li>
     * <li>1,0 con 3,0 (a 2,5 barra 14 con i pezzi, riquadro 291x177+669+363): passa, copertura 6,85 (6,17), riquadro
     * 279x177+681+363; nocche e dita sullo schermo, il palmo al bordo destro piu' in basso (bordo da y 463
     * (465)).</li>
     * </ul>
     */
    static final float SCALE = 1.3f;

    /**
     * Di quanti pixel del modello il palmo si sposta dal centro della mano del gioco base lungo
     * {@link #sideDirection}: un multiplo di 0,5 fra 0 e 8, il minimo che a K = {@link #SCALE} tiene il braccio fuori
     * dalla barra degli oggetti (design, par. 13, secondo giro: a spostamento zero non ci riesce nessun K, vedi
     * {@link #SCALE}). A K 1,3, misurato nel client vero: con 4,0 l'avambraccio con i pezzi entra ancora nel
     * rettangolo della barra (barra 634, riquadro 298x205+662+335); con 4,5 ne resta fuori di 4 pixel (barra 0,
     * riquadro 286x205+674+335; il rettangolo finisce a x 670). Gli spostamenti minimi degli altri due K, misurati
     * allo stesso modo: 6,5 a K 1,65 e 3,0 a K 1,0 (mezzo pixel meno: barra 731 e 14). Mezzo pixel di modello sposta
     * il braccio di circa 12 pixel dello schermo.
     */
    static final float SIDE_SHIFT_PX = 4.5f;

    /**
     * Centro della mano del gioco base verso l'esterno, in pixel dal perno: la scatola del braccio classico va in x da
     * -3 a 1 per il destro, centro -1. Con la skin sottile sarebbe 0,5: mezzo pixel non si insegue.
     */
    static final float BASE_HAND_OUT_PX = 1f;

    /**
     * Centro della mano del gioco base lungo il braccio, in pixel dal perno: la mano sono gli ultimi 4 pixel della
     * scatola del braccio (y da 6 a 10), centro 8.
     */
    static final float BASE_HAND_DOWN_PX = 8f;

    /**
     * Centro del palmo della tuta verso l'esterno, in pixel dal perno: il cubo del palmo di {@code frameRightArm} va in
     * x da -12,25 a -7,25 nella geometria ({@code palm} in tools/art/designs/frame.py), centro -9,75; il perno e' a
     * x = -5: 9,75 - 5 = 4,75. Provato sulla geometria generata in {@code FirstPersonArmTest}.
     */
    static final float SUIT_PALM_OUT_PX = 4.75f;

    /**
     * Centro del palmo della tuta lungo il braccio, in pixel dal perno: il cubo del palmo va in y da 8,5 a 10,25 nella
     * geometria (y verso l'alto), centro 9,375; il perno e' a y = 22: 22 - 9,375 = 12,625.
     */
    static final float SUIT_PALM_DOWN_PX = 12.625f;

    /**
     * Le tre componenti di {@link #sideDirection}, la direzione che con il braccio a riposo sullo schermo va verso
     * l'esterno senza cambiare distanza, lunga 1. Vengono dalle rotazioni con cui il gioco base mette il braccio in
     * prima persona ({@code ItemInHandRenderer.renderPlayerArm}: Y 45 gradi, Z 120, X 200, Y -135, uguali su 1.20.1 e
     * 1.21.1; per il sinistro gli angoli su Y e Z cambiano segno) seguite da {@code zRot} +-0,1 rad del braccio: detta
     * R quella rotazione, R per questa direzione da' (+-1, 0, 0), cioe' la prima riga di R. Provato in
     * {@code FirstPersonArmTest}.
     */
    static final float SIDE_DIR_OUT = 0.3328f;

    /** Componente lungo il braccio, verso la mano, di {@link #sideDirection}; vedi {@link #SIDE_DIR_OUT}. */
    static final float SIDE_DIR_DOWN = 0.3687f;

    /** Componente in profondita' (z del braccio) di {@link #sideDirection}; vedi {@link #SIDE_DIR_OUT}. */
    static final float SIDE_DIR_BACK = 0.8679f;

    private FirstPersonArm() {
    }

    /**
     * Il centro della mano del gioco base nel sistema del braccio, in pixel dal perno (y verso la mano): x negativa
     * per il braccio destro, positiva per il sinistro. Java puro.
     */
    static PilotPose.Shift baseHandPx(boolean leftArm) {
        return new PilotPose.Shift(leftArm ? BASE_HAND_OUT_PX : -BASE_HAND_OUT_PX, BASE_HAND_DOWN_PX, 0f);
    }

    /**
     * Il centro del palmo della tuta di oggi nel sistema del braccio: {@link #suitPalmPx(BuildLook, boolean)} con la
     * sua tabella. Java puro.
     */
    static PilotPose.Shift suitPalmPx(boolean leftArm) {
        return suitPalmPx(BuildLook.STANDARD, leftArm);
    }

    /**
     * Il centro del palmo della tuta della corporatura nel sistema del braccio, in pixel della tuta non scalata dal
     * perno (y verso la mano): x negativa per il braccio destro, positiva per il sinistro, e la z del palmo. Nel telaio
     * di oggi ({@link #SUIT_PALM_OUT_PX}, {@link #SUIT_PALM_DOWN_PX}, 0); nel pesante (2,125; 8,875; -0,125), nel cavo
     * della sua mano, appena sotto il tetto (design exoframe pesante §3.5, §16). Java puro.
     */
    static PilotPose.Shift suitPalmPx(BuildLook look, boolean leftArm) {
        return new PilotPose.Shift(leftArm ? look.palmOutPx() : -look.palmOutPx(), look.palmDownPx(), look.palmZPx());
    }

    /**
     * La direzione, nel sistema del braccio, che a riposo sullo schermo va verso l'esterno (destra per il braccio
     * destro, sinistra per il sinistro): x negativa per il destro, positiva per il sinistro. Java puro.
     */
    static PilotPose.Shift sideDirection(boolean leftArm) {
        return new PilotPose.Shift(leftArm ? SIDE_DIR_OUT : -SIDE_DIR_OUT, SIDE_DIR_DOWN, SIDE_DIR_BACK);
    }

    /**
     * Dove va il perno del braccio della tuta di oggi, con il palmo di oggi e la grandezza e lo spostamento dati:
     * {@code baseHandPx + sideShiftPx * sideDirection - scale * suitPalmPx}. Cosi' il palmo, ingrandito di
     * {@code scale} attorno al perno spostato, cade sul centro della mano di base piu' lo spostamento laterale. A
     * spostamento zero, braccio destro: (6,8375, -12,83125, 0) a 1,65, (5,175, -8,4125, 0) a 1,3, (3,75, -4,625, 0) a
     * 1,0. Java puro.
     */
    static PilotPose.Shift pivotShiftPx(boolean leftArm, float scale, float sideShiftPx) {
        return pivotShiftPx(leftArm, suitPalmPx(leftArm), scale, sideShiftPx);
    }

    /**
     * Dove va il perno del braccio della tuta della corporatura, in pixel dal perno del braccio di base e nel suo
     * sistema: la mano del gioco base meno K volte il palmo della corporatura, piu' lo spostamento lungo
     * {@link #sideDirection} ({@link BuildLook#armScale}, {@link BuildLook#armShiftPx}). Nel telaio di oggi
     * {@code pivotShiftPx(leftArm, SCALE, SIDE_SHIFT_PX)}; nel pesante, braccio destro, (1,7625; -3,5375; 0,1625)
     * (design exoframe pesante §3.5, §10.4). Java puro.
     */
    static PilotPose.Shift pivotShiftPx(BuildLook look, boolean leftArm) {
        return pivotShiftPx(leftArm, suitPalmPx(look, leftArm), look.armScale(), look.armShiftPx());
    }

    /** {@code baseHandPx + sideShiftPx * sideDirection - scale * palm}, nel sistema del braccio. Java puro. */
    private static PilotPose.Shift pivotShiftPx(boolean leftArm, PilotPose.Shift palm, float scale,
            float sideShiftPx) {
        PilotPose.Shift hand = baseHandPx(leftArm);
        PilotPose.Shift side = sideDirection(leftArm);
        return new PilotPose.Shift(hand.x() + sideShiftPx * side.x() - scale * palm.x(),
                hand.y() + sideShiftPx * side.y() - scale * palm.y(),
                hand.z() + sideShiftPx * side.z() - scale * palm.z());
    }

    /** Lo slot del pezzo del braccio: {@code LEFT_ARM} per il sinistro, {@code RIGHT_ARM} per il destro. Java puro. */
    static PieceSlot armSlot(boolean leftArm) {
        return leftArm ? PieceSlot.LEFT_ARM : PieceSlot.RIGHT_ARM;
    }

    // --- Punto d'ingresso del mixin: una chiamata per aggancio. ---

    /**
     * In {@code PlayerRenderer.renderHand}, subito dopo la chiamata a {@code PlayerModel.setupAnim}: il gioco base ha
     * gia' preparato il modello (le proprieta' del giocatore, nessun attacco, non accovacciato, nessun nuoto, la posa
     * a riposo) e sta per disegnare {@code arm}, il braccio destro o sinistro di {@code model}. Se il giocatore indossa
     * la tuta disegna al suo posto il braccio della tuta di quel lato, con K, spostamento e palmo della corporatura
     * della vista ({@link BuildLook#of}, con la corporatura che il client legge dal segnaposto del torso, design
     * exoframe pesante §2.4), e restituisce true: il chiamante interrompe il metodo di base, che non disegna ne' il
     * braccio ne' la manica. Altrimenti restituisce false e il gioco disegna il suo braccio; lo fa anche con la tuta,
     * nel primo tick di un ingresso: la mano che si aveva scende, e sale il braccio della tuta ({@link SuitHands},
     * design M4 §23.3). Non lancia: {@code RuntimeException} e {@code LinkageError} vanno nel log una volta per
     * caricamento dei renderer ({@link SuitDraw#logFailureOnce}), il gioco disegna il suo braccio (se l'errore arriva
     * dopo il disegno del braccio della tuta, per esempio nella passata delle luci, si vedono i due) e {@code pose}
     * resta com'era. {@code partialTick} e' 0, perche' {@code renderHand} non ne ha uno e non serve: il braccio della
     * tuta si muove solo con quello del gioco, e il conto dell'ingresso sta sotto 1 per tutto il primo tick comunque.
     */
    public static boolean onHandPrepared(AbstractClientPlayer player, PlayerModel<AbstractClientPlayer> model,
            ModelPart arm, PoseStack pose, MultiBufferSource buffers, int packedLight) {
        SuitView view = SuitLayer.suitView(player); // non lancia; null: senza tuta, disegna il gioco
        if (view == null || SuitHands.gameHand(SuitMotion.sinceEntry(player, 0f))) {
            return false;
        }
        try {
            boolean left = arm == model.leftArm;
            arm.xRot = 0f; // come fa il metodo di base nell'istruzione che segue l'aggancio
            // Il modello nasce "giovane" e lo corregge solo il disegno in terza persona: GeckoLib copia il segno
            // e dimezzerebbe il braccio. Un giocatore non e' mai un cucciolo.
            model.young = false;
            // Copia privata della posa, come SuitDraw.draw: se il renderer lancia a meta', le sue pose restano qui.
            PoseStack local = new PoseStack();
            local.last().pose().set(pose.last().pose());
            local.last().normal().set(pose.last().normal());
            arm.translateAndRotate(local); // nel sistema del braccio di base: perno e rotazione
            BuildLook look = BuildLook.of(view.build());
            PilotPose.Shift pivot = pivotShiftPx(look, left);
            local.translate(pivot.x() / 16f, pivot.y() / 16f, pivot.z() / 16f);
            local.scale(look.armScale(), look.armScale(), look.armScale());
            // Ritorno allo spazio del modello: perno e rotazione del braccio li rimette il renderer della tuta.
            local.mulPose(new Quaternionf().rotationZYX(arm.zRot, arm.yRot, arm.xRot).conjugate());
            local.translate(-arm.x / 16f, -arm.y / 16f, -arm.z / 16f);
            ClientCompat.suitRenderer().renderArm(player, model, local, buffers, packedLight, 0f, view, armSlot(left));
            return true;
        } catch (RuntimeException | LinkageError e) {
            SuitDraw.logFailureOnce(e); // il gioco disegna il suo braccio
            return false;
        }
    }
}
