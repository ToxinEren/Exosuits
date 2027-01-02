package com.toxineren.exoframes.client;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.mojang.blaze3d.vertex.PoseStack;

import com.toxineren.exoframes.client.PilotPose.BodyPart;
import com.toxineren.exoframes.compat.client.OpeningBones;
import com.toxineren.exoframes.compat.client.SuitView;
import com.toxineren.exoframes.compat.client.SuitView.PieceView;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.SuitOpening;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.model.geom.ModelPart;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.junit.jupiter.api.Test;

/** Parti del pilota che non si disegnano dentro la tuta (design, par. 4.7 e 5.2). */
class PilotPoseTest {

    /** La geometria generata della tuta di oggi. */
    static final String GEO = "/assets/redstone_exoframes/geo/exoframe.geo.json";

    /** Il taglio della mano della tuta di oggi: i cubi che finiscono sotto il polso. */
    static final double HAND_CUT = 11.25;

    /** La geometria generata del pesante (design exoframe pesante §14.5). */
    static final String HEAVY_GEO = "/assets/redstone_exoframes/geo/exoframe_heavy.geo.json";

    /**
     * Il taglio della mano del pesante: i cubi della mano finiscono entro il polso (y 14), l'avambraccio sale fino al
     * gomito (design exoframe pesante §3.5, §16).
     */
    private static final double HEAVY_HAND_CUT = 14.25;

    /** Il lato del cavo che la mano del pesante lascia quando si chiude (design exoframe pesante §16). */
    private static final double HEAVY_HOLLOW_PX = 0.75;

    /**
     * Punto d'impugnatura del gioco base dal perno del braccio, in pixel del modello (y verso il basso):
     * {@code ItemInHandLayer.renderArmWithItem} dopo {@code translateToHand} ruota di -90 gradi in X e di 180 in Y e
     * trasla di (+-1, 2, -10) / 16, cioe' (-+1, 10, -2) nel sistema del braccio (verificato con javap su 1.20.1 e
     * 1.21.1). Destro: x = -1; sinistro: x = +1.
     */
    private static final float VANILLA_GRIP_X_PX = 1f;
    private static final float VANILLA_GRIP_Y_PX = 10f;
    private static final float VANILLA_GRIP_Z_PX = -2f;

    /**
     * Che cosa fa il gioco al busto del modello accovacciato ({@code HumanoidModel.setupAnim}, verificato con javap nei
     * quattro jar): lo gira di 0,5 radianti e lo abbassa di 3,2 pixel.
     */
    private static final double CROUCHED_BODY_TILT = 0.5;
    private static final double CROUCHED_BODY_DOWN_PX = 3.2;

    private static final PieceView INTACT = new PieceView(0, 0x808080, 0x404040);
    private static final PieceView BROKEN = new PieceView(3, 0x808080, 0x404040);

    @Test
    void legsAreAlwaysHidden() {
        for (PieceSlot slot : PieceSlot.values()) {
            assertTrue(PilotPose.hiddenParts(new SuitView(Map.of(slot, INTACT))).contains(BodyPart.LEGS),
                    "legs hidden with only " + slot);
        }
        Map<PieceSlot, PieceView> all = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            all.put(slot, INTACT);
        }
        assertTrue(PilotPose.hiddenParts(new SuitView(all)).contains(BodyPart.LEGS));
    }

    @Test
    void bareFrameHidesOnlyTheLegs() {
        assertEquals(EnumSet.of(BodyPart.LEGS), PilotPose.hiddenParts(new SuitView(Map.of())));
    }

    @Test
    void eachMountedPieceHidesItsPart() {
        assertEquals(EnumSet.of(BodyPart.LEGS, BodyPart.HEAD), hidden(PieceSlot.HELMET, INTACT));
        assertEquals(EnumSet.of(BodyPart.LEGS, BodyPart.BODY), hidden(PieceSlot.TORSO, INTACT));
        assertEquals(EnumSet.of(BodyPart.LEGS), hidden(PieceSlot.LEFT_ARM, INTACT));
        assertEquals(EnumSet.of(BodyPart.LEGS), hidden(PieceSlot.RIGHT_ARM, INTACT));
        // i pezzi delle gambe coprono parti gia' nascoste comunque
        assertEquals(EnumSet.of(BodyPart.LEGS), hidden(PieceSlot.LEFT_LEG, INTACT));
        assertEquals(EnumSet.of(BodyPart.LEGS), hidden(PieceSlot.RIGHT_LEG, INTACT));

        Map<PieceSlot, PieceView> all = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            all.put(slot, INTACT);
        }
        assertEquals(EnumSet.allOf(BodyPart.class), PilotPose.hiddenParts(new SuitView(all)));
    }

    /**
     * Nel telaio di oggi un braccio del pilota si spegne solo con il suo pezzo e con il torso (design M4 §23.3): senza
     * il torso si vede fra le sbarre anche con il pezzo montato. Un pezzo rotto copre come uno integro. Nel pesante
     * decide il solo torso ({@link #heavyHidesTheHeadBodyAndArmsOnlyWithTheTorso}).
     */
    @Test
    void armNeedsItsPieceAndTheTorso() {
        assertEquals(EnumSet.of(BodyPart.LEGS), standard(Map.of(PieceSlot.RIGHT_ARM, INTACT)),
                "standard frame with only the right arm");
        assertEquals(EnumSet.of(BodyPart.LEGS, BodyPart.BODY, BodyPart.RIGHT_ARM),
                standard(Map.of(PieceSlot.RIGHT_ARM, INTACT, PieceSlot.TORSO, INTACT)),
                "standard frame with the right arm and the torso");
        assertEquals(EnumSet.of(BodyPart.LEGS, BodyPart.BODY, BodyPart.LEFT_ARM),
                standard(Map.of(PieceSlot.LEFT_ARM, BROKEN, PieceSlot.TORSO, INTACT)),
                "standard frame with a broken left arm and the torso");
        Map<PieceSlot, PieceView> all = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            all.put(slot, INTACT);
        }
        assertEquals(EnumSet.allOf(BodyPart.class), standard(all), "standard frame with every piece");
    }

    /**
     * Nel pesante (design exoframe pesante §3.2, domanda 6) le gambe sempre, e testa, busto e le due braccia solo con
     * il torso montato: senza torso il pilota si vede dalla finestra, anche con l'elmo e le braccia. Il telaio di oggi
     * tiene la sua regola.
     */
    @Test
    void heavyHidesTheHeadBodyAndArmsOnlyWithTheTorso() {
        Set<BodyPart> legs = EnumSet.of(BodyPart.LEGS);
        Set<BodyPart> wholePilot = EnumSet.of(BodyPart.LEGS, BodyPart.HEAD, BodyPart.BODY, BodyPart.LEFT_ARM,
                BodyPart.RIGHT_ARM);
        assertEquals(legs, heavy(Map.of()), "bare heavy frame");
        assertEquals(legs, heavy(Map.of(PieceSlot.HELMET, INTACT, PieceSlot.LEFT_ARM, INTACT, PieceSlot.RIGHT_ARM,
                INTACT)), "heavy frame with the helmet and both arms, without the torso");
        assertEquals(wholePilot, heavy(Map.of(PieceSlot.TORSO, INTACT)), "heavy frame with only the torso");
        Map<PieceSlot, PieceView> all = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            all.put(slot, INTACT);
        }
        assertEquals(wholePilot, heavy(all), "heavy frame with every piece");
        assertEquals(EnumSet.of(BodyPart.LEGS, BodyPart.HEAD),
                PilotPose.hiddenParts(new SuitView(Map.of(PieceSlot.HELMET, INTACT)).withBuild(FrameBuild.STANDARD)),
                "standard frame with only the helmet");
    }

    @Test
    void brokenPieceStillHidesItsPart() {
        assertEquals(EnumSet.of(BodyPart.LEGS, BodyPart.HEAD), hidden(PieceSlot.HELMET, BROKEN));
        assertEquals(EnumSet.of(BodyPart.LEGS, BodyPart.BODY), hidden(PieceSlot.TORSO, BROKEN));
        assertEquals(EnumSet.of(BodyPart.LEGS), hidden(PieceSlot.LEFT_ARM, BROKEN));
        assertEquals(EnumSet.of(BodyPart.LEGS), hidden(PieceSlot.RIGHT_ARM, BROKEN));
    }

    @Test
    void handShiftAtRestMovesBothArmsOutwardAndDown() {
        // Perni del braccio classico a riposo nel modello del giocatore (pixel, y verso il basso, piedi a y = 24).
        assertShift(-3.25f, 1.3f, 0f, PilotPose.handShiftPx(-5f, 2f, 0f)); // destro
        assertShift(3.25f, 1.3f, 0f, PilotPose.handShiftPx(5f, 2f, 0f)); // sinistro
    }

    @Test
    void handShiftFollowsTheSneakingArm() {
        // Accovacciati HumanoidModel porta le braccia a y = 5,2: (S - 1)(5,2 - 24) + 15,6 = 3,38.
        assertShift(-3.25f, 3.38f, 0f, PilotPose.handShiftPx(-5f, 5.2f, 0f));
        assertShift(3.25f, 3.38f, 0f, PilotPose.handShiftPx(5f, 5.2f, 0f));
    }

    @Test
    void handShiftScalesEveryAxisAboutTheFeet() {
        // Skin sottile (perno y = 2,5) e un perno spostato in z: ogni asse si scala di S - 1 attorno ai piedi.
        assertShift(-3.25f, 1.625f, 0f, PilotPose.handShiftPx(-5f, 2.5f, 0f));
        assertShift(3.25f, 1.3f, -0.65f, PilotPose.handShiftPx(5f, 2f, -1f));
    }

    /**
     * Nel pesante lo spostamento usa la scala 3 e il sollevamento 36 della sua tabella (design exoframe pesante §3.1,
     * §3.5): ((3 - 1) x, (3 - 1)(y - 24) + 36, (3 - 1) z), qui senza cio' che accovacciati si toglie
     * ({@link #crouchedHandShiftKeepsTheGrip}). Con la tabella di oggi, in piedi e accovacciati, e senza tabella, e'
     * uguale al bit alla formula di oggi (design exoframe pesante §2.6, §14.13), scritta qui con le costanti di
     * {@link SuitScale}: ((S - 1) x, (S - 1)(y - 24) + PILOT_RAISE_PX, (S - 1) z), nei casi dei test qui sopra (a
     * riposo, accovacciati, con la skin sottile, con il perno spostato in z).
     */
    @Test
    void heavyHandShiftUsesTheHeavyScaleAndRaise() {
        assertShift(-10f, -8f, 0f, PilotPose.handShiftPx(BuildLook.HEAVY, false, -5f, 2f, 0f));
        assertShift(-10f, -1.6f, 0f, PilotPose.handShiftPx(BuildLook.HEAVY, false, -5f, 5.2f, 0f));
        float[][] pivots = {{-5f, 2f, 0f}, {5f, 2f, 0f}, {-5f, 5.2f, 0f}, {5f, 5.2f, 0f}, {-5f, 2.5f, 0f},
                {5f, 2f, -1f}};
        float k = SuitScale.S - 1f;
        for (float[] p : pivots) {
            PilotPose.Shift today = new PilotPose.Shift(k * p[0], k * (p[1] - 24f) + SuitScale.PILOT_RAISE_PX,
                    k * p[2]);
            String at = " at (" + p[0] + ", " + p[1] + ", " + p[2] + ")";
            assertEquals(today, PilotPose.handShiftPx(BuildLook.STANDARD, false, p[0], p[1], p[2]),
                    "standard shift, standing" + at);
            assertEquals(today, PilotPose.handShiftPx(BuildLook.STANDARD, true, p[0], p[1], p[2]),
                    "standard shift, crouching" + at);
            assertEquals(today, PilotPose.handShiftPx(p[0], p[1], p[2]), "shift without a table" + at);
        }
    }

    /**
     * Il pilota del pesante accovacciato sta, rispetto al busto della tuta, dov'e' in piedi (design exoframe pesante
     * §14.13). La tuta copia la posa del busto del modello ed e' tre volte piu' grande, quindi scende tre volte tanto:
     * senza lo spostamento ogni punto del busto del pilota sarebbe a 7,59 pixel da dov'era. Con lo spostamento gli otto
     * vertici del busto ci stanno entro 0,02: 0,016 vengono dai piedi del modello, che sono a 1,501 blocchi
     * ({@link SuitDraw#FEET_Y}) e non a 1,5. I perni di testa e braccia, che il gioco abbassa di 4,2 e di 3,2 pixel
     * senza girarli con il busto, entro 1,01.
     */
    @Test
    void crouchedPilotKeepsItsPlaceInTheSuit() {
        for (double x : new double[] {-4, 4}) {
            for (double y : new double[] {0, 12}) {
                for (double z : new double[] {-2, 2}) {
                    double[] crouched = turnX(CROUCHED_BODY_TILT, x, y, z);
                    crouched[1] += CROUCHED_BODY_DOWN_PX;
                    assertSamePlaceInTheSuit(0.02, "body vertex (" + x + ", " + y + ", " + z + ")",
                            new double[] {x, y, z}, crouched);
                }
            }
        }
        assertSamePlaceInTheSuit(1.01, "head pivot", new double[] {0, 0, 0}, new double[] {0, 4.2, 0});
        assertSamePlaceInTheSuit(1.01, "right arm pivot", new double[] {-5, 2, 0}, new double[] {-5, 5.2, 0});
        assertSamePlaceInTheSuit(1.01, "left arm pivot", new double[] {5, 2, 0}, new double[] {5, 5.2, 0});
    }

    /**
     * L'oggetto resta nel pugno della tuta, che il pilota accovacciato non porta con se' (design exoframe pesante
     * §14.13): per le due mani lo spostamento del pilota piu' quello dell'oggetto e' quello dell'oggetto senza lo
     * spostamento, in pixel e nella posa.
     */
    @Test
    void crouchedHandShiftKeepsTheGrip() {
        PilotPose.Shift pilot = PilotPose.crouchShiftPx(BuildLook.HEAVY, true);
        for (float x : new float[] {-5f, 5f}) {
            String hand = x < 0 ? "right hand, " : "left hand, ";
            PilotPose.Shift alone = PilotPose.handShiftPx(BuildLook.HEAVY, false, x, 5.2f, 0f);
            PilotPose.Shift item = PilotPose.handShiftPx(BuildLook.HEAVY, true, x, 5.2f, 0f);
            assertEquals(alone.x(), pilot.x() + item.x(), 1e-4, hand + "x");
            assertEquals(alone.y(), pilot.y() + item.y(), 1e-4, hand + "y");
            assertEquals(alone.z(), pilot.z() + item.z(), 1e-4, hand + "z");

            ModelPart arm = new ModelPart(List.of(), Map.of());
            arm.setPos(x, 5.2f, 0f);
            PoseStack still = modelSpace();
            PilotPose.beforeHandTransform(still, arm, BuildLook.HEAVY, false);
            PoseStack crouched = modelSpace();
            PilotPose.applyCrouch(crouched, BuildLook.HEAVY, true);
            PilotPose.beforeHandTransform(crouched, arm, BuildLook.HEAVY, true);
            assertArrayEquals(matrix(still), matrix(crouched), 1e-6f, hand + "pose");
        }
    }

    /**
     * La tuta non segue il pilota accovacciato (design exoframe pesante §14.13): {@code applyCrouch} porta la posa
     * 4,931 pixel piu' in basso e 5,753 verso la schiena, nello spazio del modello, e {@code undoCrouch} la rimette
     * dov'era. In piedi, e nel telaio di oggi sempre, nessuno dei due la tocca: resta uguale al bit (design exoframe
     * pesante §2.6).
     */
    @Test
    void crouchShiftIsUndoneForTheSuit() {
        PoseStack pose = modelSpace();
        float[] before = matrix(pose);
        float[] moved = new Matrix4f(pose.last().pose()).translate(0f, 4.931f / 16f, 5.753f / 16f).get(new float[16]);

        PilotPose.applyCrouch(pose, BuildLook.HEAVY, true);
        assertArrayEquals(moved, matrix(pose), 1e-6f, "heavy, crouching: the pilot goes down and back");
        PilotPose.undoCrouch(pose, BuildLook.HEAVY, true);
        assertArrayEquals(before, matrix(pose), 1e-6f, "heavy, crouching: the suit stays");

        assertCrouchLeavesThePose("heavy, standing", BuildLook.HEAVY, false);
        assertCrouchLeavesThePose("standard, standing", BuildLook.STANDARD, false);
        assertCrouchLeavesThePose("standard, crouching", BuildLook.STANDARD, true);
    }

    /**
     * L'oggetto impugnato sta nella mano della tuta (design, par. 4.7): il punto d'impugnatura del gioco base, portato
     * sul perno del braccio della tuta, ingrandito di S e spostato di {@link PilotPose#handOffsetPx}, cade dentro un
     * cubo della mano (palmo, dita, pollice) dell'osso frameRightArm o frameLeftArm della geometria generata. I conti
     * sono nel sistema del braccio della tuta non scalato, cioe' in pixel della geometria (y verso l'alto, piedi a 0):
     * la tuta e' la geometria scalata di S, quindi tutto cio' che segue {@code scale(S)} vale in quei pixel.
     */
    @Test
    void heldItemGripFallsInsideTheSuitHand() throws IOException {
        assertGripInHand("frameRightArm", false);
        assertGripInHand("frameLeftArm", true);
    }

    private static void assertGripInHand(String bone, boolean leftArm) throws IOException {
        double[] p = gripPoint(leftArm, PilotPose.handOffsetPx(leftArm));
        List<double[]> hand = handCubes(GEO, bone, HAND_CUT);
        assertTrue(hand.size() > 3, "hand of " + bone + " not found");
        assertTrue(cubesHolding(hand, p, 0) > 0,
                "grip of " + bone + " at (" + p[0] + ", " + p[1] + ", " + p[2] + "), outside the hand");
    }

    /**
     * L'oggetto nel pugno del pesante (design exoframe pesante §16). La mano si chiude attorno a un cavo: un manico
     * grosso quanto lui, con il centro in (-7,125; 12,875; -0,125) per il braccio destro, non la tocca ne' aperta,
     * com'e' nel file, ne' chiusa; chiusa lo tiene da quattro lati, il dorso, le punte delle dita, il tetto e le dita,
     * e aperta dai due che non si muovono, il dorso e il tetto. Il gioco non disegna il manico nel suo punto
     * d'impugnatura ma piu' in su ({@link #toolHandleDownPx}): con l'impugnatura della tabella (1,125 in fuori, 1 lungo
     * il braccio, -0,125 in z), a meta' della mano, il manico della spada e quello degli altri attrezzi passano tutti
     * e due nel cavo; con il punto d'impugnatura al centro del cavo passerebbero sopra la mano, nel polso e
     * nell'avambraccio (y 14,08 e 14,69). Il sinistro e' lo specchio.
     */
    @Test
    void heavyGripFallsInsideTheHeavyHand() throws IOException {
        for (boolean left : new boolean[] {false, true}) {
            String hand = left ? "left hand" : "right hand";
            double[] hollow = {left ? 7.125 : -7.125, 12.875, -0.125};
            assertEquals(List.of("outward", "up"), stops(heavyHand(left, false), hollow, left),
                    "what stops the handle, open " + hand);
            assertEquals(List.of("outward", "inward", "up", "down"), stops(heavyHand(left, true), hollow, left),
                    "what stops the handle, closed " + hand);

            PilotPose.Shift grip = PilotPose.handOffsetPx(BuildLook.HEAVY, left);
            assertEquals(hollow[0], gripPoint(left, grip)[0], 1e-9, "x of the handle, " + hand);
            for (boolean sword : new boolean[] {true, false}) {
                String tool = (sword ? "sword in the " : "pickaxe in the ") + hand;
                double y = 22 - (toolHandleDownPx(sword, hollow[2] - grip.z()) + grip.y());
                assertEquals(hollow[1], y, HEAVY_HOLLOW_PX / 2, "height of the handle, " + tool);
                double centred = 22 - (toolHandleDownPx(sword, VANILLA_GRIP_Z_PX) + 22 - hollow[1] - VANILLA_GRIP_Y_PX);
                assertEquals(sword ? 14.08 : 14.69, centred, 0.01, "with the game's point in the hollow, " + tool);
            }
        }
    }

    /**
     * Dove passa il manico di un attrezzo del gioco base: quanti pixel sotto la spalla, a quella z del braccio, prima
     * dell'impugnatura della tuta. E' la posa in terza persona di {@code models/item/handheld.json}, la stessa su
     * 1.20.1 e 1.21.1 (55 gradi nel piano del disegno, scala 0,85, 4 pixel in avanti e 0,5 in su), portata dal gioco
     * nel punto d'impugnatura: il centro del disegno sta a 9,5 pixel sotto la spalla e a z -6. Il manico della spada e'
     * sulla diagonale del disegno, quello di bastone, piccone, ascia, pala e zappa un pixel accanto.
     */
    private static double toolHandleDownPx(boolean sword, double zPx) {
        double sin = Math.sin(Math.toRadians(55));
        double cos = Math.cos(Math.toRadians(55));
        int beside = sword ? 0 : 1;
        double u = ((-6 - zPx) / 0.85 + beside * cos) / (sin + cos);
        return 9.5 - 0.85 * (u * (cos - sin) + beside * sin);
    }

    /**
     * Mentre il pesante si apre attorno a chi entra si muove il suo braccio intero, e l'oggetto nell'altra mano lo
     * segue (design M4 §23.4). Il braccio del corpo e' gia' girato, come quando si cammina, e la tuta e' tutta aperta:
     * il punto d'impugnatura, passato per gli agganci dell'oggetto, sta dove lo porta l'osso del telaio
     * ({@link #gripInTheSuit}), entro un centesimo di pixel. L'altra mano e' la sinistra, e la destra per un mancino.
     */
    @Test
    void offhandItemFollowsTheHeavyArm() {
        SuitOpening.Pose open = SuitOpening.at(FrameBuild.HEAVY, 5f);
        for (boolean left : new boolean[] {true, false}) {
            String bone = left ? "frameLeftArm" : "frameRightArm";
            ModelPart arm = new ModelPart(List.of(), Map.of());
            arm.setPos(left ? 5f : -5f, 2f, 0f);
            arm.setRotation(0.5f, 0f, 0.1f);

            double[] closed = gripInTheSuit(arm, left, OpeningBones.of(bone, FrameBuild.HEAVY, SuitOpening.Pose.REST));
            double[] opened = gripInTheSuit(arm, left, OpeningBones.of(bone, FrameBuild.HEAVY, open));
            assertTrue(distance(closed, opened) > 9, "premise: the hand of " + bone + " moves " + distance(closed,
                    opened) + " pixels");

            assertEquals(0, distance(closed, heldGrip(arm, left, SuitOpening.Pose.REST)), 0.01,
                    "pixels from the grip to the hand of " + bone + ", closed");
            assertEquals(0, distance(opened, heldGrip(arm, left, open)), 0.01,
                    "pixels from the grip to the hand of " + bone + ", open");
        }
    }

    /**
     * Il telaio di oggi, aprendosi, muove le sole piastre, e i bracci che tengono gli oggetti restano fermi: in ogni
     * istante dell'ingresso la posa dell'oggetto e' quella di prima, ingrandito della scala e portato nell'impugnatura,
     * uguale al bit. Lo stesso nel pesante chiuso.
     */
    @Test
    void heldItemsStayWithTheStandardFrame() {
        for (boolean left : new boolean[] {true, false}) {
            for (int quarter = 0; quarter <= 4 * SuitOpening.TICKS; quarter++) {
                assertHeldStill(FrameBuild.STANDARD, left, SuitOpening.at(FrameBuild.STANDARD, quarter / 4f));
            }
            assertHeldStill(FrameBuild.HEAVY, left, SuitOpening.Pose.REST);
        }
    }

    private static void assertHeldStill(FrameBuild build, boolean left, SuitOpening.Pose opening) {
        BuildLook look = BuildLook.of(build);
        PilotPose.Shift grip = PilotPose.handOffsetPx(look, left);
        PoseStack expected = modelSpace();
        expected.scale(look.scale(), look.scale(), look.scale());
        expected.translate(grip.x() / 16f, grip.y() / 16f, grip.z() / 16f);
        PoseStack held = modelSpace();
        PilotPose.afterHandTransform(held, left, build, opening);
        assertArrayEquals(matrix(expected), matrix(held), build + (left ? " left" : " right") + " hand, " + opening);
    }

    /**
     * Dove gli agganci dell'oggetto portano il punto d'impugnatura del gioco base, in pixel del modello del giocatore
     * (y verso il basso): dal perno del braccio del pilota a quello della tuta, il giro del braccio
     * ({@code translateToHand}), e la mano della tuta aperta cosi'.
     */
    private static double[] heldGrip(ModelPart arm, boolean left, SuitOpening.Pose opening) {
        PoseStack pose = new PoseStack();
        PilotPose.beforeHandTransform(pose, arm, BuildLook.HEAVY, false);
        arm.translateAndRotate(pose);
        PilotPose.afterHandTransform(pose, left, FrameBuild.HEAVY, opening);
        Vector3f grip = pose.last().pose().transformPosition((left ? VANILLA_GRIP_X_PX : -VANILLA_GRIP_X_PX) / 16f,
                VANILLA_GRIP_Y_PX / 16f, VANILLA_GRIP_Z_PX / 16f, new Vector3f());
        return new double[] {grip.x * 16.0, grip.y * 16.0, grip.z * 16.0};
    }

    /**
     * Dove la tuta del pesante porta lo stesso punto, nelle stesse unita', con il suo osso del braccio mosso cosi'. Dal
     * perno della spalla: il movimento dell'osso, con i segni e l'ordine di GeckoLib (si gira, poi si sposta; una rotZ
     * positiva alza il braccio destro, una posX positiva va verso la sinistra), poi il giro del braccio del corpo,
     * prima sulla x e poi sulla z; infine la tuta, grande tre volte attorno ai piedi, che stanno a y 24 piu' il
     * sollevamento del pilota.
     */
    private static double[] gripInTheSuit(ModelPart arm, boolean left, OpeningBones.Move move) {
        double[] grip = gripPoint(left, PilotPose.handOffsetPx(BuildLook.HEAVY, left));
        double[] opened = turnZ(move.rotZ(), grip[0] - (left ? 5 : -5), 22 - grip[1], grip[2]);
        opened[0] += move.posX();
        double[] bent = turnX(arm.xRot, opened[0], opened[1], opened[2]);
        double[] turned = turnZ(arm.zRot, bent[0], bent[1], bent[2]);
        double scale = BuildLook.HEAVY.scale();
        return new double[] {scale * (arm.x + turned[0]),
            24 + BuildLook.HEAVY.pilotRaisePx() + scale * (arm.y - 24 + turned[1]), scale * (arm.z + turned[2])};
    }

    private static double distance(double[] a, double[] b) {
        return Math.hypot(Math.hypot(a[0] - b[0], a[1] - b[1]), a[2] - b[2]);
    }

    /**
     * Il punto d'impugnatura del gioco base portato nella mano della tuta, in pixel della geometria (y verso l'alto,
     * piedi a 0): il perno del braccio della tuta (x = -5 per il destro, 5 per il sinistro; y = 22, il perno del
     * modello armatura) piu' il punto del gioco base nel sistema del braccio e lo spostamento dell'impugnatura. I conti
     * sono nel sistema del braccio della tuta non scalato: la tuta e' la geometria scalata, quindi tutto cio' che segue
     * la scala vale in quei pixel.
     */
    private static double[] gripPoint(boolean leftArm, PilotPose.Shift offset) {
        float side = leftArm ? 1f : -1f;
        float pivotX = 5f * side;
        return new double[] {pivotX + side * VANILLA_GRIP_X_PX + offset.x(), 22 - (VANILLA_GRIP_Y_PX + offset.y()),
                VANILLA_GRIP_Z_PX + offset.z()};
    }

    /** Quanti cubi contengono il punto con almeno {@code margin} pixel da ogni faccia (0: anche sulle facce). */
    static int cubesHolding(List<double[]> cubes, double[] p, double margin) {
        double m = margin - 1e-9;
        int n = 0;
        for (double[] c : cubes) {
            if (p[0] - c[0] >= m && c[3] - p[0] >= m && p[1] - c[1] >= m && c[4] - p[1] >= m && p[2] - c[2] >= m
                    && c[5] - p[2] >= m) {
                n++;
            }
        }
        return n;
    }

    /**
     * Che cosa ferma nella mano del pesante un manico grosso quanto il suo cavo ({@link #HEAVY_HOLLOW_PX}), con il
     * centro nel punto dato: {@code still} se entra in un cubo gia' li', e gli altri nomi se ci entra spostato di un
     * quarto di pixel in fuori, verso il corpo, in su o in giu'. Toccare una faccia non conta.
     */
    private static List<String> stops(List<double[]> hand, double[] grip, boolean leftArm) {
        double out = leftArm ? 0.25 : -0.25;
        Map<String, double[]> shifts = new LinkedHashMap<>();
        shifts.put("still", new double[] {0, 0});
        shifts.put("outward", new double[] {out, 0});
        shifts.put("inward", new double[] {-out, 0});
        shifts.put("up", new double[] {0, 0.25});
        shifts.put("down", new double[] {0, -0.25});
        shifts.values().removeIf(shift -> {
            double[] centre = {grip[0] + shift[0], grip[1] + shift[1], grip[2]};
            return hand.stream().noneMatch(cube -> handleEnters(cube, centre));
        });
        return List.copyOf(shifts.keySet());
    }

    /** True se il manico con il centro dato entra nel cubo. */
    private static boolean handleEnters(double[] cube, double[] centre) {
        for (int i = 0; i < 3; i++) {
            double depth = Math.min(cube[i + 3], centre[i] + HEAVY_HOLLOW_PX / 2)
                    - Math.max(cube[i], centre[i] - HEAVY_HOLLOW_PX / 2);
            if (depth <= 1e-6) {
                return false;
            }
        }
        return true;
    }

    /**
     * La mano del pesante (design exoframe pesante §16): i 6 cubi fermi dell'osso del telaio, sotto il polso, gli 8
     * delle dita e i 2 del pollice. Nel file e' aperta. Chiusa, le dita girano di 90 gradi attorno all'asse z del loro
     * perno, le nocche, da sotto il cavo fino al lato del corpo, e il pollice di 90 dall'altra parte.
     */
    static List<double[]> heavyHand(boolean leftArm, boolean closed) throws IOException {
        String arm = leftArm ? "frameLeftArm" : "frameRightArm";
        double towardsTheBody = closed ? Math.toRadians(leftArm ? -90 : 90) : 0;
        List<double[]> hand = handCubes(HEAVY_GEO, arm, HEAVY_HAND_CUT);
        hand.addAll(turnedBone(arm + "_fingers", towardsTheBody));
        hand.addAll(turnedBone(arm + "_thumb", -towardsTheBody));
        assertEquals(16, hand.size(), "cubes in the hand of " + arm);
        return hand;
    }

    /** I cubi di un osso della mano del pesante, girati di quell'angolo attorno all'asse z del suo perno. */
    private static List<double[]> turnedBone(String bone, double angle) throws IOException {
        JsonArray pivot = bone(HEAVY_GEO, bone).getAsJsonArray("pivot");
        double x = pivot.get(0).getAsDouble();
        double y = pivot.get(1).getAsDouble();
        List<double[]> cubes = new ArrayList<>();
        for (double[] c : handCubes(HEAVY_GEO, bone, HEAVY_HAND_CUT)) {
            double[] a = turnZ(angle, c[0] - x, c[1] - y, c[2]);
            double[] b = turnZ(angle, c[3] - x, c[4] - y, c[5]);
            cubes.add(new double[] {x + Math.min(a[0], b[0]), y + Math.min(a[1], b[1]), c[2],
                    x + Math.max(a[0], b[0]), y + Math.max(a[1], b[1]), c[5]});
        }
        return cubes;
    }

    /**
     * I cubi della mano di un osso del telaio nella geometria data: quelli che finiscono sotto il polso, entro il
     * taglio (y <= 11,25 per la tuta di oggi, 14,25 per il pesante). Nessuno e' ruotato: i conti sulle scatole non
     * vedrebbero la rotazione, e direbbero di si' per un punto che ne e' fuori (design exoframe pesante §14.7).
     */
    static List<double[]> handCubes(String geo, String bone, double cut) throws IOException {
        List<double[]> cubes = new ArrayList<>();
        for (JsonElement cube : bone(geo, bone).getAsJsonArray("cubes")) {
            JsonObject c = cube.getAsJsonObject();
            double[] min = new double[3];
            double[] max = new double[3];
            for (int i = 0; i < 3; i++) {
                min[i] = c.getAsJsonArray("origin").get(i).getAsDouble();
                max[i] = min[i] + c.getAsJsonArray("size").get(i).getAsDouble();
            }
            if (max[1] <= cut) {
                assertFalse(c.has("rotation"), "rotated cube in the hand of " + bone + ": " + c);
                cubes.add(new double[] {min[0], min[1], min[2], max[0], max[1], max[2]});
            }
        }
        return cubes;
    }

    /** L'osso con quel nome nella geometria data, che deve esserci. */
    private static JsonObject bone(String geo, String name) throws IOException {
        try (InputStream in = PilotPoseTest.class.getResourceAsStream(geo)) {
            assertNotNull(in, "missing resource: " + geo);
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                JsonObject geometry = JsonParser.parseReader(reader).getAsJsonObject()
                        .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
                for (JsonElement element : geometry.getAsJsonArray("bones")) {
                    if (element.getAsJsonObject().get("name").getAsString().equals(name)) {
                        return element.getAsJsonObject();
                    }
                }
            }
        }
        return fail("no bone " + name + " in " + geo);
    }

    /** Un punto del modello del pilota accovacciato, visto dal busto della tuta, contro lo stesso punto in piedi. */
    private static void assertSamePlaceInTheSuit(double tolerance, String what, double[] standing, double[] crouched) {
        double[] a = fromSuitBody(standing, false);
        double[] b = fromSuitBody(crouched, true);
        double away = Math.hypot(Math.hypot(b[0] - a[0], b[1] - a[1]), b[2] - a[2]);
        assertEquals(0, away, tolerance, what + " of the crouched pilot, pixels away from its standing place");
    }

    /**
     * Un punto del modello del pilota del pesante nel sistema del busto della tuta, in pixel del modello del giocatore
     * (y verso il basso, z verso la schiena). Il pilota si disegna con il sollevamento e lo spostamento da accovacciato
     * della tabella; il perno del busto della tuta e' quello del modello, scalato attorno ai piedi.
     */
    private static double[] fromSuitBody(double[] p, boolean crouching) {
        BuildLook look = BuildLook.HEAVY;
        PilotPose.Shift shift = PilotPose.crouchShiftPx(look, crouching);
        double feet = SuitDraw.FEET_Y * 16;
        double suitPivot = feet + look.scale() * ((crouching ? CROUCHED_BODY_DOWN_PX : 0) - feet);
        return turnX(crouching ? -CROUCHED_BODY_TILT : 0, p[0] + shift.x(),
                p[1] - look.pilotRaisePx() + shift.y() - suitPivot, p[2] + shift.z());
    }

    /** Il punto girato attorno all'asse x, come il gioco gira una parte del modello. */
    private static double[] turnX(double angle, double x, double y, double z) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        return new double[] {x, y * cos - z * sin, y * sin + z * cos};
    }

    /** Il punto girato attorno all'asse z, come il gioco gira una parte del modello. */
    private static double[] turnZ(double angle, double x, double y, double z) {
        double cos = Math.cos(angle);
        double sin = Math.sin(angle);
        return new double[] {x * cos - y * sin, x * sin + y * cos, z};
    }

    /** I due metodi dello spostamento da accovacciato lasciano la posa uguale al bit. */
    private static void assertCrouchLeavesThePose(String what, BuildLook look, boolean crouching) {
        PoseStack pose = modelSpace();
        float[] before = matrix(pose);
        PilotPose.applyCrouch(pose, look, crouching);
        assertArrayEquals(before, matrix(pose), what + ": applyCrouch leaves the pose");
        PilotPose.undoCrouch(pose, look, crouching);
        assertArrayEquals(before, matrix(pose), what + ": undoCrouch leaves the pose");
    }

    /**
     * Una posa come quella dello spazio del modello del giocatore: una traslazione, x e y ribaltate e la scala 15/16.
     * La x della traslazione e' uno zero negativo, che anche una traslazione di zero farebbe positivo: cosi' il
     * confronto al bit vede una chiamata che non sposta nulla.
     */
    private static PoseStack modelSpace() {
        PoseStack pose = new PoseStack();
        pose.translate(-0f, 1.5f, -3f);
        pose.scale(-0.9375f, -0.9375f, 0.9375f);
        return pose;
    }

    private static float[] matrix(PoseStack pose) {
        return pose.last().pose().get(new float[16]);
    }

    private static void assertShift(float x, float y, float z, PilotPose.Shift shift) {
        assertEquals(x, shift.x(), 1e-4, "x");
        assertEquals(y, shift.y(), 1e-4, "y");
        assertEquals(z, shift.z(), 1e-4, "z");
    }

    private static void assertPoint(double x, double y, double z, double[] p) {
        assertEquals(x, p[0], 1e-9, "x");
        assertEquals(y, p[1], 1e-9, "y");
        assertEquals(z, p[2], 1e-9, "z");
    }

    private static Set<BodyPart> hidden(PieceSlot slot, PieceView piece) {
        return PilotPose.hiddenParts(new SuitView(Map.of(slot, piece)));
    }

    private static Set<BodyPart> standard(Map<PieceSlot, PieceView> pieces) {
        return PilotPose.hiddenParts(new SuitView(pieces).withBuild(FrameBuild.STANDARD));
    }

    private static Set<BodyPart> heavy(Map<PieceSlot, PieceView> pieces) {
        return PilotPose.hiddenParts(new SuitView(pieces).withBuild(FrameBuild.HEAVY));
    }
}
