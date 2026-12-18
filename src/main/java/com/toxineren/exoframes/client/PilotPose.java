package com.toxineren.exoframes.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.toxineren.exoframes.compat.client.SuitView;
import com.toxineren.exoframes.core.armor.PieceSlot;
import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;

/**
 * Il pilota dentro la tuta (design, par. 4.7 e 5.2): il disegno del giocatore che indossa la tuta si solleva del
 * sollevamento della corporatura della tuta ({@link BuildLook#pilotRaisePx}: {@link SuitScale#PILOT_RAISE_PX} pixel del
 * modello nel telaio di oggi, 36 nel pesante, design exoframe pesante §3.1), perde le gambe (sempre) e le parti che la
 * regola della corporatura copre ({@link #hiddenParts}: nel telaio di oggi ogni pezzo montato la sua, nel pesante il
 * torso tutto il pilota, design exoframe pesante §3.2), e l'oggetto impugnato passa nella mano della tuta, ingrandito
 * di {@link SuitScale#S}.
 * <p>
 * Il sollevamento e' nello spazio del modello, dopo le rotazioni della posa (sdraiato, nuoto, caduta della morte) e
 * dopo l'attributo {@code scale} di 1.21.1: pilota e tuta (che lo annulla in {@link SuitLayer}, nello stesso spazio)
 * restano allineati tra loro e con il corpo a terra in ogni posa. L'etichetta del nome si disegna fuori da quello
 * spazio e il sollevamento non la sposta: la porta sopra la testa della tuta la grandezza reale
 * ({@link com.toxineren.exoframes.frame.SuitSize}), perche' sta all'altezza dell'ingombro piu' 0,5, cioe' a 3,47 con il
 * telaio di oggi e a 5,45 con il pesante.
 * <p>
 * La logica del pilota sta qui. I due mixin client ({@code mixin/client/PlayerRendererMixin} e
 * {@code mixin/client/ItemInHandLayerMixin}) non hanno stato e fanno una sola chiamata per aggancio: gli agganci del
 * pilota (i due di {@code PlayerRendererMixin} sulla scala e sul modello in posa, i due di
 * {@code ItemInHandLayerMixin} sull'oggetto impugnato) chiamano i metodi {@code on...} di questa classe, e nessuno di
 * questi lancia; il terzo aggancio di {@code PlayerRendererMixin}, il braccio in prima persona, chiama
 * {@link FirstPersonArm} (design, par. 13).
 */
public final class PilotPose {
    /**
     * Spostamento dell'oggetto impugnato verso l'esterno, in pixel della tuta non scalata, dal punto d'impugnatura del
     * gioco base (1 px fuori dal perno del braccio) al centro del palmo della mano della tuta (x da 7,25 a 12,25 dal
     * centro in tools/art/designs/frame.py, quindi 9,75): 9,75 - 6 = 3,75. Provato sulla geometria generata in
     * {@code PilotPoseTest}.
     */
    static final float HAND_OFFSET_OUT_PX = 3.75f;

    /**
     * Spostamento dell'oggetto impugnato lungo il braccio, verso la mano, in pixel della tuta non scalata: il gioco base
     * impugna a 10 px dal perno (a y 12 nella geometria, perno a 22), la tuta stringe nel pugno, tra il palmo (che
     * comincia a y 8,5) e la punta delle dita: a y 8, cioe' 4 px piu' in basso.
     */
    static final float HAND_OFFSET_DOWN_PX = 4f;

    /** Altezza dei piedi nello spazio del modello del giocatore, in pixel (y verso il basso). */
    private static final float FEET_Y_PX = 24f;

    /** Parti del modello del giocatore che si possono nascondere, ognuna con il suo secondo strato della skin. */
    public enum BodyPart {
        HEAD, BODY, LEFT_ARM, RIGHT_ARM, LEGS
    }

    /** Uno spostamento in pixel del modello del giocatore (y verso il basso). */
    record Shift(float x, float y, float z) {
    }

    private PilotPose() {
    }

    /**
     * Le parti del pilota da non disegnare, con la regola della corporatura della vista ({@link SuitView#build}, che il
     * client legge dal segnaposto del torso, design exoframe pesante §2.4). Le gambe sempre. Nel telaio di oggi la
     * testa con l'elmo, il busto con il torso, ogni braccio con il suo pezzo. Nel pesante testa, busto e tutte e due le
     * braccia solo con il torso montato, perche' elmo e braccia non coprono il pilota: senza torso si vede dalla
     * finestra, anche con l'elmo e le braccia montati (design exoframe pesante §3.2; e' la domanda 6 di §3.12, ancora
     * aperta, e "sempre nascosto" sarebbe una riga). Conta solo la presenza del pezzo, non la sua condizione: un pezzo
     * rotto copre come uno integro. L'insieme restituito non si modifica.
     */
    public static Set<BodyPart> hiddenParts(SuitView view) {
        Map<PieceSlot, ?> pieces = view.pieces();
        Set<BodyPart> parts = EnumSet.of(BodyPart.LEGS);
        parts.addAll(switch (view.build()) {
            case STANDARD -> {
                Set<BodyPart> covered = EnumSet.noneOf(BodyPart.class);
                if (pieces.containsKey(PieceSlot.HELMET)) {
                    covered.add(BodyPart.HEAD);
                }
                if (pieces.containsKey(PieceSlot.TORSO)) {
                    covered.add(BodyPart.BODY);
                }
                if (pieces.containsKey(PieceSlot.LEFT_ARM)) {
                    covered.add(BodyPart.LEFT_ARM);
                }
                if (pieces.containsKey(PieceSlot.RIGHT_ARM)) {
                    covered.add(BodyPart.RIGHT_ARM);
                }
                yield covered;
            }
            case HEAVY -> pieces.containsKey(PieceSlot.TORSO)
                    ? EnumSet.of(BodyPart.HEAD, BodyPart.BODY, BodyPart.LEFT_ARM, BodyPart.RIGHT_ARM)
                    : EnumSet.noneOf(BodyPart.class);
        });
        return Collections.unmodifiableSet(parts);
    }

    /**
     * Spostamento dal perno di un braccio del pilota, in (x, y, z) pixel del modello, al perno del braccio della tuta.
     * La tuta e' il modello scalato di S attorno ai piedi (y = 24) e abbassato del sollevamento, e il suo osso del
     * braccio segue la posizione del braccio del modello di base: ((S - 1) x, (S - 1)(y - 24) + sollevamento,
     * (S - 1) z). A riposo (perno (+-5, 2, 0)) da' (+-3,25, 1,3, 0) a S = 1,65; cambia accovacciati (y = 5,2) e con
     * la skin sottile (y = 2,5). Java puro.
     */
    static Shift handShiftPx(float x, float y, float z) {
        float k = SuitScale.S - 1f;
        return new Shift(k * x, k * (y - FEET_Y_PX) + SuitScale.PILOT_RAISE_PX, k * z);
    }

    /**
     * True se il disegno del giocatore va adattato alla tuta: la indossa ({@link SuitLayer#wearsSuit}) e non e'
     * spettatore (per lo spettatore il gioco non disegna i layer, quindi nemmeno la tuta). Non lancia mai.
     */
    public static boolean applies(AbstractClientPlayer player) {
        return SuitLayer.wearsSuit(player) && !player.isSpectator();
    }

    /** Solleva il disegno del pilota quanto nel telaio di oggi: {@link #raise(PoseStack, float)} con il suo numero. */
    public static void raise(PoseStack pose) {
        raise(pose, BuildLook.STANDARD.pilotRaisePx());
    }

    /**
     * Solleva il disegno del pilota di {@code raisePx} pixel, nello spazio del modello (y verso il basso, unita' di 16
     * pixel): va applicato dopo la scala del modello del giocatore.
     */
    public static void raise(PoseStack pose, float raisePx) {
        pose.translate(0f, -raisePx / 16f, 0f);
    }

    /** Spegne le parti date e il loro secondo strato della skin. */
    public static void hide(PlayerModel<?> model, Set<BodyPart> parts) {
        for (BodyPart part : parts) {
            switch (part) {
                case HEAD -> {
                    model.head.visible = false;
                    model.hat.visible = false;
                }
                case BODY -> {
                    model.body.visible = false;
                    model.jacket.visible = false;
                }
                case LEFT_ARM -> {
                    model.leftArm.visible = false;
                    model.leftSleeve.visible = false;
                }
                case RIGHT_ARM -> {
                    model.rightArm.visible = false;
                    model.rightSleeve.visible = false;
                }
                case LEGS -> {
                    model.leftLeg.visible = false;
                    model.rightLeg.visible = false;
                    model.leftPants.visible = false;
                    model.rightPants.visible = false;
                }
            }
        }
    }

    /**
     * Prima di {@code translateToHand}, nello spazio del modello del giocatore: dal perno attuale del braccio del
     * pilota a quello del braccio della tuta ({@link #handShiftPx}).
     */
    public static void beforeHandTransform(PoseStack pose, ModelPart arm) {
        Shift shift = handShiftPx(arm.x, arm.y, arm.z);
        pose.translate(shift.x() / 16f, shift.y() / 16f, shift.z() / 16f);
    }

    /**
     * Spostamento dal punto d'impugnatura del gioco base a quello della mano della tuta, nel sistema del braccio e in
     * pixel della tuta non scalata (y verso il basso): verso l'esterno (x negativa per il braccio destro, positiva per
     * il sinistro) e verso la mano. Java puro.
     */
    static Shift handOffsetPx(boolean leftArm) {
        return new Shift(leftArm ? HAND_OFFSET_OUT_PX : -HAND_OFFSET_OUT_PX, HAND_OFFSET_DOWN_PX, 0f);
    }

    /**
     * Dopo {@code translateToHand}: l'oggetto e la sua distanza dal perno crescono come la tuta, e l'oggetto passa
     * dalla mano del gioco base a quella della tuta ({@link #handOffsetPx}), nel sistema del braccio: segue il braccio
     * in ogni posa.
     */
    public static void afterHandTransform(PoseStack pose, boolean leftArm) {
        pose.scale(SuitScale.S, SuitScale.S, SuitScale.S);
        Shift offset = handOffsetPx(leftArm);
        pose.translate(offset.x() / 16f, offset.y() / 16f, offset.z() / 16f);
    }

    // --- Punti d'ingresso dei mixin: una chiamata per aggancio. ---

    /**
     * In coda a {@code PlayerRenderer.scale(AbstractClientPlayer, PoseStack, float)}, che
     * {@code LivingEntityRenderer.render} chiama dentro il proprio push/pop dopo rotazioni e ribaltamento: solleva il
     * pilota di quanto dice la corporatura della vista ({@link BuildLook#pilotRaisePx}, design exoframe pesante §3.1),
     * lo stesso sollevamento che {@link SuitLayer} annulla per la tuta; il sollevamento sparisce con quel pop. Stesse
     * condizioni di {@link #applies}.
     */
    public static void onScale(AbstractClientPlayer player, PoseStack pose) {
        if (!player.isSpectator()) {
            SuitView view = SuitLayer.suitView(player);
            if (view != null) {
                raise(pose, BuildLook.of(view.build()).pilotRaisePx());
            }
        }
    }

    /**
     * Subito dopo {@code setModelProperties} in {@code PlayerRenderer.render}, che a ogni fotogramma riaccende le parti
     * del modello: qui si spengono quelle coperte.
     */
    public static void onModelPrepared(AbstractClientPlayer player, PlayerModel<?> model) {
        if (!player.isSpectator()) {
            SuitView view = SuitLayer.suitView(player);
            if (view != null) {
                hide(model, hiddenParts(view));
            }
        }
    }

    /**
     * Prima di {@code translateToHand} in {@code ItemInHandLayer.renderArmWithItem}; {@code model} e' il modello del
     * layer, di cui si legge il braccio che impugna.
     */
    public static void onBeforeHand(LivingEntity entity, EntityModel<?> model, PoseStack pose, HumanoidArm arm) {
        if (model instanceof HumanoidModel<?> humanoid && entity instanceof AbstractClientPlayer player
                && applies(player)) {
            beforeHandTransform(pose, arm == HumanoidArm.LEFT ? humanoid.leftArm : humanoid.rightArm);
        }
    }

    /** Subito dopo {@code translateToHand} in {@code ItemInHandLayer.renderArmWithItem}; stesse condizioni di prima. */
    public static void onAfterHand(LivingEntity entity, EntityModel<?> model, PoseStack pose, HumanoidArm arm) {
        if (model instanceof HumanoidModel<?> && entity instanceof AbstractClientPlayer player && applies(player)) {
            afterHandTransform(pose, arm == HumanoidArm.LEFT);
        }
    }
}
