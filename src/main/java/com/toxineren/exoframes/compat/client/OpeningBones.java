package com.toxineren.exoframes.compat.client;

import com.toxineren.exoframes.compat.SuitBones;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.SuitOpening;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Le ossa della geometria che la tuta muove aprendosi, e di quanto (design M4 §23.4), in Java puro (nessun tipo di
 * Minecraft o di GeckoLib), cosi' i test le provano senza il gioco; {@code SuitRendererImpl} scrive cio' che esce da
 * qui.
 * <p>
 * Sono le ossa dei pezzi dell'elmo e delle braccia, in ogni stato, e i due bracci del telaio. Mai quelle di primo
 * livello, che hanno la posa del corpo e a cui il movimento si somma, e mai torso e gambe, che toccherebbero. Un pezzo
 * che non c'e' ha le ossa nascoste ({@link SuitBoneRules}): si muove cio' che c'e'.
 */
public final class OpeningBones {
    /** Le ossa che il movimento scrive, ognuna una volta: l'elmo, il braccio destro, il sinistro, i due del telaio. */
    public static final List<String> BONES;

    /** L'altezza del perno delle ossa dell'elmo, il collo, in pixel della tuta; la profondita' e' zero. */
    private static final float HELMET_PIVOT_Y = 24f;

    private static final Move STILL = new Move(0f, 0f, 0f, 0f, 0f);

    /** Che cosa e' ogni osso di {@link #BONES}. */
    private static final Map<String, Part> PARTS;

    static {
        Map<String, Part> parts = new LinkedHashMap<>();
        addPiece(parts, PieceSlot.HELMET, Part.HELMET);
        addPiece(parts, PieceSlot.RIGHT_ARM, Part.RIGHT_PLATES);
        addPiece(parts, PieceSlot.LEFT_ARM, Part.LEFT_PLATES);
        parts.put(SuitBones.frame("RightArm"), Part.RIGHT_FRAME_ARM);
        parts.put(SuitBones.frame("LeftArm"), Part.LEFT_FRAME_ARM);
        BONES = List.copyOf(parts.keySet());
        PARTS = Map.copyOf(parts);
    }

    private OpeningBones() {
    }

    /**
     * Di quanto si muove un osso, nelle unita' e con i segni di {@code GeoBone}: pixel e radianti. La libreria tiene le
     * ossa con la x dei file della geometria cambiata di segno: una {@code posX} positiva porta verso la sinistra di
     * chi indossa la tuta, una {@code rotZ} positiva alza il braccio destro in fuori, una {@code rotX} positiva porta
     * indietro cio' che sta sopra il perno.
     */
    public record Move(float posX, float posY, float posZ, float rotX, float rotZ) {
    }

    /**
     * Di quanto si muove l'osso nella corporatura e nella posa date: zeri esatti, anche di segno, a riposo e per un
     * osso che quella corporatura tiene fermo.
     *
     * @throws IllegalArgumentException se l'osso non e' uno di {@link #BONES}
     */
    public static Move of(String bone, FrameBuild build, SuitOpening.Pose pose) {
        Part part = PARTS.get(bone);
        if (part == null) {
            throw new IllegalArgumentException("not a bone of the opening: " + bone);
        }
        return switch (part) {
            case HELMET -> helmet(pose);
            case RIGHT_PLATES -> rightArm(pose);
            case LEFT_PLATES -> leftArm(pose);
            case RIGHT_FRAME_ARM -> SuitOpening.movesWholeArms(build) ? rightArm(pose) : STILL;
            case LEFT_FRAME_ARM -> SuitOpening.movesWholeArms(build) ? leftArm(pose) : STILL;
        };
    }

    /**
     * Di quanto si muove un osso di un modulo montato sul pezzo di uno slot, nella corporatura e nella posa date: con
     * il suo pezzo, quindi con l'elmo o con le piastre di un braccio; zeri esatti a riposo, e sempre per torso e gambe,
     * che stanno fermi (design moduli §15.1). I tre numeri sono il perno dell'osso rispetto a quello delle ossa del
     * pezzo, nelle unita' e con i segni di {@code GeoBone}: le ossa dei moduli hanno quello del loro padre, che e' lo
     * stesso, ma con un altro il modulo resterebbe lo stesso attaccato al pezzo.
     */
    public static Move ofModule(PieceSlot slot, FrameBuild build, SuitOpening.Pose pose, float x, float y, float z) {
        Move piece = switch (slot) {
            case HELMET -> helmet(pose);
            case RIGHT_ARM -> rightArm(pose);
            case LEFT_ARM -> leftArm(pose);
            case TORSO, LEFT_LEG, RIGHT_LEG -> STILL;
        };
        // Il pezzo gira attorno al suo perno, l'osso del modulo attorno al proprio: per restare con il pezzo si sposta
        // anche di quanto il suo perno girerebbe attorno a quello del pezzo (prima rotX, poi rotZ, come GeckoLib).
        double turnedY = y * Math.cos(piece.rotX()) - z * Math.sin(piece.rotX());
        double turnedZ = y * Math.sin(piece.rotX()) + z * Math.cos(piece.rotX());
        double turnedX = x * Math.cos(piece.rotZ()) - turnedY * Math.sin(piece.rotZ());
        turnedY = x * Math.sin(piece.rotZ()) + turnedY * Math.cos(piece.rotZ());
        return new Move((float) (piece.posX() - (turnedX - x)), (float) (piece.posY() + (turnedY - y)),
                (float) (piece.posZ() + (turnedZ - z)), piece.rotX(), piece.rotZ());
    }

    /**
     * L'elmo sale, e va indietro attorno all'asse di {@link SuitOpening#HINGE_Y} e {@link SuitOpening#HINGE_Z}. Un osso
     * gira solo attorno al suo perno: lo spostamento in piu' rimette l'asse dov'era prima di girare.
     */
    private static Move helmet(SuitOpening.Pose pose) {
        double back = Math.toRadians(pose.helmetBackDeg());
        double y = SuitOpening.HINGE_Y - HELMET_PIVOT_Y;
        double z = SuitOpening.HINGE_Z;
        double turnedY = y * Math.cos(back) - z * Math.sin(back);
        double turnedZ = y * Math.sin(back) + z * Math.cos(back);
        return new Move(0f, (float) (pose.helmetUpPx() + (y - turnedY)), (float) (z - turnedZ), (float) back, 0f);
    }

    // Le braccia vanno in fuori e girano attorno alla spalla, che e' il perno delle loro ossa. 0f - x e non -x: a
    // riposo lo zero resta positivo.

    private static Move rightArm(SuitOpening.Pose pose) {
        return new Move(0f - pose.armsOutPx(), 0f, 0f, 0f, (float) Math.toRadians(pose.armsTurnedDeg()));
    }

    private static Move leftArm(SuitOpening.Pose pose) {
        return new Move(pose.armsOutPx(), 0f, 0f, 0f, 0f - (float) Math.toRadians(pose.armsTurnedDeg()));
    }

    /** Le ossa del pezzo di uno slot: i tre colori di ogni stato e, se c'e', la decalcomania. */
    private static void addPiece(Map<String, Part> parts, PieceSlot slot, Part part) {
        for (int state = 0; state < SuitBones.STATES; state++) {
            for (String region : SuitBones.REGIONS) {
                parts.put(SuitBones.piece(slot, state, region), part);
            }
        }
        if (SuitBones.DECAL_SLOTS.contains(slot)) {
            parts.put(SuitBones.decal(slot), part);
        }
    }

    /** Che parte della tuta e' un osso. */
    private enum Part {
        HELMET, RIGHT_PLATES, LEFT_PLATES, RIGHT_FRAME_ARM, LEFT_FRAME_ARM
    }
}
