package com.toxineren.exoframes.compat.client;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.toxineren.exoframes.compat.client.OpeningBones.Move;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.SuitOpening;
import com.toxineren.exoframes.core.frame.SuitOpening.Pose;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.EnumMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Le ossa della tuta che si apre ({@link OpeningBones}, design M4 §23.4): quali sono, quali si muovono nelle due
 * corporature, e dove finisce un punto della tuta. I punti sono in pixel e nelle coordinate dei file della geometria:
 * la destra di chi indossa la tuta e' a x negativa, la schiena a z positiva.
 */
class OpeningBonesTest {

    /** Un osso fermo. Fra record uno zero negativo non e' uguale a uno positivo. */
    private static final Move STILL = new Move(0f, 0f, 0f, 0f, 0f);

    /** Le ossa della geometria di ogni corporatura, ciascuna con il suo perno. */
    private static final Map<FrameBuild, Map<String, double[]>> PIVOTS = new EnumMap<>(FrameBuild.class);

    @BeforeAll
    static void load() throws IOException {
        PIVOTS.put(FrameBuild.STANDARD, pivots("/assets/redstone_exoframes/geo/exoframe.geo.json"));
        PIVOTS.put(FrameBuild.HEAVY, pivots("/assets/redstone_exoframes/geo/exoframe_heavy.geo.json"));
    }

    /** Nei due file le ossa dell'elmo, delle braccia e dei due bracci del telaio sono queste 39, e solo loro. */
    @Test
    void thirtyNineBonesInBothModels() {
        assertEquals(39, OpeningBones.BONES.size(), "bones that the opening writes");
        PIVOTS.forEach((build, pivots) -> {
            TreeSet<String> expected = new TreeSet<>(pivots.keySet());
            expected.removeIf(bone -> !bone.matches("piece(Helmet|RightArm|LeftArm)_.*|frame(Right|Left)Arm"));
            assertEquals(expected, new TreeSet<>(OpeningBones.BONES), build + " model");
        });
    }

    /**
     * Un modulo sull'elmo o su un braccio si muove con il suo pezzo (design moduli §15.1): con lo stesso perno come le
     * sue ossa, e con un altro ogni punto finisce dove lo porta il pezzo. Su torso e gambe sta fermo.
     */
    @Test
    void aModuleOpensWithItsPiece() {
        Map<PieceSlot, String> pieces = Map.of(PieceSlot.HELMET, "pieceHelmet_s0_p1", PieceSlot.RIGHT_ARM,
                "pieceRightArm_s0_p1", PieceSlot.LEFT_ARM, "pieceLeftArm_s0_p1");
        for (FrameBuild build : FrameBuild.values()) {
            for (int percent : new int[] {0, 50, 100}) {
                Pose pose = SuitOpening.still(build, percent);
                for (PieceSlot slot : PieceSlot.values()) {
                    String what = build + " " + slot + " open at " + percent;
                    Move piece = pieces.containsKey(slot) ? OpeningBones.of(pieces.get(slot), build, pose) : STILL;
                    assertEquals(piece, OpeningBones.ofModule(slot, build, pose, 0f, 0f, 0f), what);
                    // un perno spostato, e un punto del modulo, in pixel dal perno del pezzo
                    Move moved = OpeningBones.ofModule(slot, build, pose, 4f, -6f, 2f);
                    double[] point = {3, -9, -5};
                    double[] withThePiece = turned(piece, point);
                    double[] withItsOwnPivot = turned(moved, new double[] {point[0] - 4, point[1] + 6, point[2] - 2});
                    assertArrayEquals(withThePiece, new double[] {withItsOwnPivot[0] + 4, withItsOwnPivot[1] - 6,
                        withItsOwnPivot[2] + 2}, 1e-5, what + ", with another pivot");
                }
            }
        }
    }

    /**
     * Dove va un punto dell'osso, dal suo perno, come lo porta GeckoLib: gira su x e poi su z, e si sposta, con la x
     * dello spostamento cambiata di segno.
     */
    private static double[] turned(Move move, double[] point) {
        double y = point[1] * Math.cos(move.rotX()) - point[2] * Math.sin(move.rotX());
        double z = point[1] * Math.sin(move.rotX()) + point[2] * Math.cos(move.rotX());
        return new double[] {point[0] * Math.cos(move.rotZ()) - y * Math.sin(move.rotZ()) - move.posX(),
            point[0] * Math.sin(move.rotZ()) + y * Math.cos(move.rotZ()) + move.posY(), z + move.posZ()};
    }

    /**
     * A riposo ogni osso e' fermo, a zeri positivi. Tutto aperto, nel telaio di oggi si muovono i pezzi dell'elmo e
     * delle braccia e non i due bracci del telaio, che nel pesante vanno con i loro pezzi. L'elmo di oggi sale
     * soltanto; le mani vanno in fuori, ciascuna dal suo lato.
     */
    @Test
    void standardMovesOnlyThePlates() {
        for (FrameBuild build : FrameBuild.values()) {
            for (String bone : OpeningBones.BONES) {
                assertEquals(STILL, OpeningBones.of(bone, build, Pose.REST), build + " " + bone + " at rest");
                Move open = OpeningBones.of(bone, build, SuitOpening.still(build, 100));
                assertEquals(build == FrameBuild.HEAVY || bone.startsWith("piece"), !open.equals(STILL),
                        build + " " + bone + " moves when fully open: " + open);
            }
        }
        assertEquals(new Move(0f, 2f, 0f, 0f, 0f), OpeningBones.of("pieceHelmet_s0_p1", FrameBuild.STANDARD,
                SuitOpening.still(FrameBuild.STANDARD, 100)), "the standard helmet, fully open");
        // la mano, 14 pixel sotto il perno della spalla e 5 piu' in fuori: girata di 12 gradi e spostata di 2,5 pixel;
        // nel pesante girata di 15 e spostata di 1
        assertPoint("pieceRightArm_s0_p1", FrameBuild.STANDARD, 100, new double[] {-10, 8, 0}, -15.3015, 9.3455, 0);
        assertPoint("pieceLeftArm_s0_p1", FrameBuild.STANDARD, 100, new double[] {10, 8, 0}, 15.3015, 9.3455, 0);
        assertPoint("frameRightArm", FrameBuild.HEAVY, 100, new double[] {-10, 8, 0}, -14.4531, 9.7711, 0);
        assertPoint("frameLeftArm", FrameBuild.HEAVY, 100, new double[] {10, 8, 0}, 14.4531, 9.7711, 0);
    }

    /**
     * Un pezzo ha altre ossa per ogni stato visivo, e si muove allo stesso modo in tutti: le tre regioni dei quattro
     * stati, e la decalcomania, come la prima regione di quando e' integro.
     */
    @Test
    void everyStateOfAPieceMovesTheSame() {
        for (FrameBuild build : FrameBuild.values()) {
            for (int percent : new int[] {50, 100}) {
                Pose pose = SuitOpening.still(build, percent);
                for (String bone : OpeningBones.BONES) {
                    if (bone.startsWith("piece")) {
                        String whole = bone.substring(0, bone.indexOf('_')) + "_s0_p1";
                        assertEquals(OpeningBones.of(whole, build, pose), OpeningBones.of(bone, build, pose),
                                build + " " + bone + " at " + percent + ", against " + whole);
                    }
                }
            }
        }
    }

    /**
     * L'elmo del pesante va indietro attorno al suo asse da spalla a spalla, che non passa dal perno del suo osso: un
     * punto dell'asse resta dov'e' per tutta la corsa, e uno sopra l'asse va verso la schiena.
     */
    @Test
    void heavyHelmetTurnsAroundItsHinge() {
        for (String bone : OpeningBones.BONES) {
            if (bone.startsWith("pieceHelmet_")) {
                for (int percent = 0; percent <= 100; percent += 5) {
                    for (double x : new double[] {-3, 0, 3}) {
                        assertPoint(bone, FrameBuild.HEAVY, percent, new double[] {x, 26.5, 1}, x, 26.5, 1);
                    }
                }
                // un pixel e mezzo sopra l'asse, girato di 25 gradi
                assertPoint(bone, FrameBuild.HEAVY, 100, new double[] {0, 28, 1}, 0, 27.8595, 1.6339);
            }
        }
    }

    /** Con la tuta aperta a quella percentuale il punto, che segue quell'osso, finisce li', entro 0,0001 pixel. */
    private static void assertPoint(String bone, FrameBuild build, int percent, double[] point, double... expected) {
        double[] actual = moved(OpeningBones.of(bone, build, SuitOpening.still(build, percent)),
                PIVOTS.get(build).get(bone), point);
        assertArrayEquals(expected, actual, 1e-4, "a point of " + build + " " + bone + " at " + percent);
    }

    /**
     * Dove finisce un punto il cui osso si muove cosi', con i passi e l'ordine di GeckoLib ({@code prepMatrixForBone},
     * uguale nelle due versioni): gira attorno al perno, prima sulla x e poi sulla z, e poi si sposta. Le ossa cotte
     * hanno la x dei file cambiata di segno, e lo spostamento e' gia' cambiato di segno anche lui.
     */
    private static double[] moved(Move move, double[] pivot, double[] point) {
        double x = pivot[0] - point[0];
        double y = point[1] - pivot[1];
        double z = point[2] - pivot[2];
        double tiltedY = y * Math.cos(move.rotX()) - z * Math.sin(move.rotX());
        double tiltedZ = y * Math.sin(move.rotX()) + z * Math.cos(move.rotX());
        double turnedX = x * Math.cos(move.rotZ()) - tiltedY * Math.sin(move.rotZ());
        double turnedY = x * Math.sin(move.rotZ()) + tiltedY * Math.cos(move.rotZ());
        return new double[] {pivot[0] - turnedX + move.posX(), pivot[1] + turnedY + move.posY(),
            pivot[2] + tiltedZ + move.posZ()};
    }

    private static Map<String, double[]> pivots(String geo) throws IOException {
        Map<String, double[]> pivots = new TreeMap<>();
        try (InputStream in = OpeningBonesTest.class.getResourceAsStream(geo)) {
            assertNotNull(in, "missing resource: " + geo);
            try (Reader reader = new InputStreamReader(in, StandardCharsets.UTF_8)) {
                JsonObject geometry = JsonParser.parseReader(reader).getAsJsonObject()
                        .getAsJsonArray("minecraft:geometry").get(0).getAsJsonObject();
                for (JsonElement element : geometry.getAsJsonArray("bones")) {
                    JsonObject bone = element.getAsJsonObject();
                    JsonArray pivot = bone.getAsJsonArray("pivot");
                    pivots.put(bone.get("name").getAsString(), new double[] {pivot.get(0).getAsDouble(),
                        pivot.get(1).getAsDouble(), pivot.get(2).getAsDouble()});
                }
            }
        }
        return pivots;
    }
}
