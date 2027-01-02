package com.toxineren.exoframes.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.toxineren.exoframes.compat.SuitBones;
import com.toxineren.exoframes.compat.client.OpeningBones;
import com.toxineren.exoframes.compat.client.SuitView;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.SuitOpening;
import com.toxineren.exoframes.frame.SuitMotion;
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
 * regola della corporatura copre ({@link #hiddenParts}: nel telaio di oggi ogni pezzo montato la sua, ma un braccio
 * solo insieme al torso; nel pesante il torso tutto il pilota, design exoframe pesante §3.2), e l'oggetto impugnato
 * passa nella mano della tuta, ingrandito della scala della corporatura ({@link BuildLook#scale}: {@link SuitScale#S}
 * nel telaio di oggi, 3 nel pesante), con l'impugnatura della sua mano ({@link #handOffsetPx(BuildLook, boolean)},
 * design exoframe pesante §3.5, §10.4). Mentre la tuta si apre attorno a chi entra l'oggetto segue il braccio del
 * telaio, se si muove ({@link #afterHandTransform}, design M4 §23.4).
 * <p>
 * Il sollevamento e' nello spazio del modello, dopo le rotazioni della posa (sdraiato, nuoto, caduta della morte) e
 * dopo l'attributo {@code scale} di 1.21.1: pilota e tuta (che lo annulla in {@link SuitLayer}, nello stesso spazio)
 * restano allineati tra loro e con il corpo a terra in ogni posa. L'etichetta del nome si disegna fuori da quello
 * spazio e il sollevamento non la sposta: la porta sopra la testa della tuta la grandezza reale
 * ({@link com.toxineren.exoframes.frame.SuitSize}), perche' sta all'altezza dell'ingombro piu' 0,5, cioe' a 3,47 con il
 * telaio di oggi e a 5,45 con il pesante.
 * <p>
 * Accovacciato, il pilota del pesante si sposta anche in giu' e verso la schiena, nello stesso spazio
 * ({@link #crouchShiftPx}): si muove con il busto della tuta invece di uscirle dal collo. La tuta e l'oggetto nella sua
 * mano non lo seguono. Nel telaio di oggi lo spostamento e' zero (design exoframe pesante §14.13).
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

    /**
     * La frazione di tick del giocatore che si sta disegnando: gli agganci dell'oggetto impugnato non l'hanno, e la
     * lascia qui {@link #onScale}, che nello stesso disegno viene prima.
     */
    private static float partialTick;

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
     * testa con l'elmo, il busto con il torso, ogni braccio con il suo pezzo e il torso insieme: senza il torso si vede
     * fra le sbarre del petto, anche con il suo pezzo montato (design M4 §23.3). Nel pesante testa, busto e tutte e due
     * le braccia solo con il torso montato, perche' elmo e braccia non coprono il pilota: senza torso si vede dalla
     * finestra, anche con l'elmo e le braccia montati (design exoframe pesante §3.2; il proprietario lo vuole cosi',
     * domanda 6 di §3.12). Conta solo la presenza del pezzo, non la sua condizione: un pezzo rotto copre come uno
     * integro. L'insieme restituito non si modifica.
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
                    if (pieces.containsKey(PieceSlot.LEFT_ARM)) {
                        covered.add(BodyPart.LEFT_ARM);
                    }
                    if (pieces.containsKey(PieceSlot.RIGHT_ARM)) {
                        covered.add(BodyPart.RIGHT_ARM);
                    }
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
     * Quanto il pilota accovacciato si sposta in piu' di quanto lo muove il gioco, nello spazio del modello del
     * giocatore: (0, giu', verso la schiena), i numeri della corporatura ({@link BuildLook#crouchDownPx},
     * {@link BuildLook#crouchBackPx}). In piedi zero.
     * <p>
     * Il gioco abbassa il busto del modello di 3,2 pixel e lo china di 0,5 radianti; la tuta copia quella posa ed e'
     * disegnata S volte piu' grande, quindi scende S volte tanto. Nel pesante la testa del pilota le uscirebbe dal
     * collo: con lo spostamento il pilota si muove rigido con il busto della tuta, e rispetto a lui sta dov'e' in
     * piedi. In altezza dai piedi il collo della tuta scende da 72 a 62,4 pixel; quello del pilota, 12 piu' in basso,
     * gira con il busto e va a 62,4 - 12 cos 0,5 = 51,869, e di 12 sin 0,5 = 5,753 verso la schiena; il gioco lo
     * lascerebbe a 56,8, 4,931 piu' in alto (design exoframe pesante §14.13). Nel telaio di oggi lo scarto e' un sesto
     * di blocco e non cambia: i due numeri sono zero (design exoframe pesante §2.6). Java puro.
     *
     * @param crouching {@code isCrouching()} del giocatore: la domanda con cui il gioco sceglie la posa del modello
     *                  ({@code PlayerRenderer.setModelProperties}), per chi gioca e per i giocatori che vede
     */
    static Shift crouchShiftPx(BuildLook look, boolean crouching) {
        return crouching ? new Shift(0f, look.crouchDownPx(), look.crouchBackPx()) : new Shift(0f, 0f, 0f);
    }

    /**
     * Spostamento dal perno di un braccio del pilota al perno del braccio della tuta nel telaio di oggi:
     * {@link #handShiftPx(BuildLook, boolean, float, float, float)} con la sua tabella, in cui accovacciarsi non toglie
     * nulla. Java puro.
     */
    static Shift handShiftPx(float x, float y, float z) {
        return handShiftPx(BuildLook.STANDARD, false, x, y, z);
    }

    /**
     * Spostamento dal perno di un braccio del pilota, in (x, y, z) pixel del modello, al perno del braccio della tuta
     * della corporatura. La tuta e' il modello scalato di S ({@link BuildLook#scale}) attorno ai piedi (y = 24) e
     * abbassato del sollevamento ({@link BuildLook#pilotRaisePx}), e il suo osso del braccio segue la posizione del
     * braccio del modello di base: ((S - 1) x, (S - 1)(y - 24) + sollevamento, (S - 1) z). A riposo (perno
     * (+-5, 2, 0)) da' (+-3,25, 1,3, 0) nel telaio di oggi (S = 1,65, sollevamento 15,6) e (+-10, -8, 0) nel pesante
     * (S = 3, sollevamento 36, design exoframe pesante §3.1, §3.5); cambia accovacciati (y = 5,2) e con la skin
     * sottile (y = 2,5). Accovacciati si toglie anche lo spostamento del pilota ({@link #crouchShiftPx}), che la tuta
     * non segue: l'oggetto resta nel suo pugno (design exoframe pesante §14.13). Java puro.
     */
    static Shift handShiftPx(BuildLook look, boolean crouching, float x, float y, float z) {
        float k = look.scale() - 1f;
        Shift crouch = crouchShiftPx(look, crouching);
        return new Shift(k * x - crouch.x(), k * (y - FEET_Y_PX) + look.pilotRaisePx() - crouch.y(),
                k * z - crouch.z());
    }

    /**
     * Solleva il disegno del pilota di {@code raisePx} pixel, nello spazio del modello (y verso il basso, unita' di 16
     * pixel): va applicato dopo la scala del modello del giocatore.
     */
    public static void raise(PoseStack pose, float raisePx) {
        pose.translate(0f, -raisePx / 16f, 0f);
    }

    /**
     * Sposta il disegno del pilota accovacciato ({@link #crouchShiftPx}), nello stesso spazio di {@link #raise}. Se lo
     * spostamento e' zero non tocca {@code pose}, che resta uguale al bit (design exoframe pesante §2.6).
     */
    static void applyCrouch(PoseStack pose, BuildLook look, boolean crouching) {
        translate(pose, crouchShiftPx(look, crouching), 1f);
    }

    /**
     * Toglie cio' che {@link #applyCrouch} ha messo con gli stessi argomenti, per la tuta ({@link SuitLayer}), che si
     * disegna dentro la posa del pilota e non lo segue. Come lui, con uno spostamento zero non tocca {@code pose}.
     */
    static void undoCrouch(PoseStack pose, BuildLook look, boolean crouching) {
        translate(pose, crouchShiftPx(look, crouching), -1f);
    }

    /** Trasla di {@code sign} volte lo spostamento; se e' zero non chiama nulla. */
    private static void translate(PoseStack pose, Shift shift, float sign) {
        if (shift.x() != 0f || shift.y() != 0f || shift.z() != 0f) {
            pose.translate(sign * shift.x() / 16f, sign * shift.y() / 16f, sign * shift.z() / 16f);
        }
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
     * pilota a quello del braccio della tuta della corporatura
     * ({@link #handShiftPx(BuildLook, boolean, float, float, float)}).
     */
    public static void beforeHandTransform(PoseStack pose, ModelPart arm, BuildLook look, boolean crouching) {
        Shift shift = handShiftPx(look, crouching, arm.x, arm.y, arm.z);
        pose.translate(shift.x() / 16f, shift.y() / 16f, shift.z() / 16f);
    }

    /**
     * Spostamento dal punto d'impugnatura del gioco base a quello della mano della tuta nel telaio di oggi:
     * {@link #handOffsetPx(BuildLook, boolean)} con la sua tabella. Java puro.
     */
    static Shift handOffsetPx(boolean leftArm) {
        return handOffsetPx(BuildLook.STANDARD, leftArm);
    }

    /**
     * Spostamento dal punto d'impugnatura del gioco base a quello della mano della tuta della corporatura, nel sistema
     * del braccio e in pixel della tuta non scalata (y verso il basso): verso l'esterno (x negativa per il braccio
     * destro, positiva per il sinistro), verso la mano e, in z, verso la schiena. Nel telaio di oggi
     * {@link #HAND_OFFSET_OUT_PX} in fuori e {@link #HAND_OFFSET_DOWN_PX} verso la mano, nel pugno; nel pesante 1,125
     * in fuori, 0,875 in su verso la spalla e 1,875 verso la schiena, al centro del cavo che la sua mano lascia quando
     * si chiude. E' il punto del gioco, non il manico, che il gioco disegna piu' in su (design exoframe pesante §16).
     * Java puro.
     */
    static Shift handOffsetPx(BuildLook look, boolean leftArm) {
        return new Shift(leftArm ? look.gripOutPx() : -look.gripOutPx(), look.gripDownPx(), look.gripZPx());
    }

    /**
     * Dopo {@code translateToHand}: l'oggetto e la sua distanza dal perno crescono come la tuta della corporatura
     * ({@link BuildLook#scale}: 1,65 nel telaio di oggi, 3 nel pesante, design exoframe pesante §3.5), e l'oggetto
     * passa dalla mano del gioco base a quella della tuta ({@link #handOffsetPx(BuildLook, boolean)}), nel sistema del
     * braccio: segue il braccio in ogni posa.
     * <p>
     * Fra le due cose, il braccio del telaio che si apre (design M4 §23.4): si muove dentro quello del corpo, dalla
     * spalla, che e' il perno di tutti e due, e {@link OpeningBones#of} dice di quanto. Va in fuori e si gira in fuori,
     * e basta: in questo spazio, in cui la x va verso la sinistra di chi indossa la tuta, i numeri sono quelli, con lo
     * stesso segno. Nel telaio di oggi quel braccio sta fermo, e la posa non si tocca: resta uguale al bit.
     */
    public static void afterHandTransform(PoseStack pose, boolean leftArm, FrameBuild build,
            SuitOpening.Pose opening) {
        BuildLook look = BuildLook.of(build);
        float scale = look.scale();
        pose.scale(scale, scale, scale);
        OpeningBones.Move arm = OpeningBones.of(SuitBones.frame(leftArm ? "LeftArm" : "RightArm"), build, opening);
        if (arm.posX() != 0f || arm.rotZ() != 0f) {
            pose.translate(arm.posX() / 16f, 0f, 0f);
            pose.mulPose(Axis.ZP.rotation(arm.rotZ()));
        }
        Shift offset = handOffsetPx(look, leftArm);
        pose.translate(offset.x() / 16f, offset.y() / 16f, offset.z() / 16f);
    }

    // --- Punti d'ingresso dei mixin: una chiamata per aggancio. ---

    /**
     * In coda a {@code PlayerRenderer.scale(AbstractClientPlayer, PoseStack, float)}, che
     * {@code LivingEntityRenderer.render} chiama dentro il proprio push/pop dopo rotazioni e ribaltamento: solleva il
     * pilota di quanto dice la corporatura della vista ({@link BuildLook#pilotRaisePx}, design exoframe pesante §3.1),
     * e se e' accovacciato lo sposta ({@link #applyCrouch}, design exoframe pesante §14.13): le due cose che
     * {@link SuitLayer} annulla per la tuta, e che spariscono con quel pop. Solo per chi indossa la tuta
     * ({@link SuitLayer#suitView}) e non e' spettatore (per lo spettatore il gioco non disegna i layer, quindi nemmeno
     * la tuta), come gli altri punti d'ingresso; nessuno lancia. Annota anche la frazione di tick di questo disegno,
     * per {@link #onAfterHand}.
     */
    public static void onScale(AbstractClientPlayer player, PoseStack pose, float partialTick) {
        PilotPose.partialTick = partialTick;
        if (!player.isSpectator()) {
            SuitView view = SuitLayer.suitView(player);
            if (view != null) {
                BuildLook look = BuildLook.of(view.build());
                raise(pose, look.pilotRaisePx());
                applyCrouch(pose, look, player.isCrouching());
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
     * layer, di cui si legge il braccio che impugna. I numeri sono quelli della corporatura della vista del giocatore
     * ({@link BuildLook#of}, con la corporatura che il client legge dal segnaposto del torso, design exoframe pesante
     * §2.4).
     */
    public static void onBeforeHand(LivingEntity entity, EntityModel<?> model, PoseStack pose, HumanoidArm arm) {
        if (model instanceof HumanoidModel<?> humanoid && entity instanceof AbstractClientPlayer player
                && !player.isSpectator()) {
            SuitView view = SuitLayer.suitView(player);
            if (view != null) {
                beforeHandTransform(pose, arm == HumanoidArm.LEFT ? humanoid.leftArm : humanoid.rightArm,
                        BuildLook.of(view.build()), player.isCrouching());
            }
        }
    }

    /**
     * Subito dopo {@code translateToHand} in {@code ItemInHandLayer.renderArmWithItem}; come prima. La tuta e' aperta
     * quanto la disegna {@link SuitLayer} ({@link SuitMotion#opening}), con la frazione di tick che ha annotato
     * {@link #onScale}.
     */
    public static void onAfterHand(LivingEntity entity, EntityModel<?> model, PoseStack pose, HumanoidArm arm) {
        if (model instanceof HumanoidModel<?> && entity instanceof AbstractClientPlayer player
                && !player.isSpectator()) {
            SuitView view = SuitLayer.suitView(player);
            if (view != null) {
                afterHandTransform(pose, arm == HumanoidArm.LEFT, view.build(),
                        SuitMotion.opening(player, view.build(), partialTick));
            }
        }
    }
}
