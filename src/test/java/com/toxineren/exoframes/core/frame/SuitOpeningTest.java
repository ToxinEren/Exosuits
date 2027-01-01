package com.toxineren.exoframes.core.frame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.frame.SuitOpening.Pose;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.OptionalInt;
import java.util.Set;
import org.junit.jupiter.api.Test;

/**
 * La tuta che si apre ({@link SuitOpening}, design M4 §23.4): prima e dopo e' chiusa, con zeri esatti; non fa mai un
 * salto; e i suoi numeri sono quelli di {@code suit_opening.json}, il movimento scelto dal proprietario, da cui li
 * legge anche il disegnatore dei riferimenti.
 */
class SuitOpeningTest {

    /** I numeri del movimento, fuori da src: build.gradle.kts elenca il file fra cio' da cui dipende questa prova. */
    private static final String DESIGN = "tools/art/designs/suit_opening.json";

    /** I quattro canali con i nomi del file, nell'ordine di {@link #channels}. */
    private static final List<String> CHANNELS = List.of("helmet_up", "helmet_back", "arms_out", "arms_turned");

    /** Tutto cio' che il file puo' dire di una corporatura: un nome in piu' il gioco non lo saprebbe. */
    private static final Set<String> KNOWN =
            Set.of("helmet_up", "helmet_back", "arms_out", "arms_turned", "helmet_hinge", "whole_arms");

    /** Ogni canale al suo massimo, per corporatura (design M4 §23.9, la versione A). */
    private static final Map<FrameBuild, Pose> WIDEST = Map.of(
            FrameBuild.STANDARD, new Pose(2f, 0f, 2.5f, 12f),
            FrameBuild.HEAVY, new Pose(0f, 25f, 1f, 15f));

    @Test
    void restOutsideTheStroke() {
        for (FrameBuild build : FrameBuild.values()) {
            for (float ticks : new float[] {-1f, 0f, 12f, 40f, Float.POSITIVE_INFINITY, Float.NaN}) {
                assertSame(Pose.REST, SuitOpening.at(build, ticks), build + " at tick " + ticks);
            }
        }
        for (float channel : channels(Pose.REST)) {
            assertEquals(0, Float.floatToRawIntBits(channel), "a channel at rest is not a positive zero: " + channel);
        }
    }

    @Test
    void numbersMatchTheDesignFile() throws IOException {
        JsonObject design = design();
        assertEquals(design.get("ticks").getAsFloat(), SuitOpening.TICKS, "ticks");
        assertEquals(design.get("fully_open").getAsFloat(), SuitOpening.FULLY_OPEN, "fully_open");
        for (FrameBuild build : FrameBuild.values()) {
            JsonObject movement = design.getAsJsonObject(build.id());
            assertTrue(KNOWN.containsAll(movement.keySet()), build + " has channels the game does not know: "
                    + movement.keySet());
            for (int quarter = 0; quarter <= 4 * SuitOpening.TICKS; quarter++) {
                float ticks = quarter / 4f;
                float[] pose = channels(SuitOpening.at(build, ticks));
                for (int i = 0; i < pose.length; i++) {
                    assertEquals(fromDesign(movement, CHANNELS.get(i), ticks), pose[i], 1e-4,
                            build + " " + CHANNELS.get(i) + " at tick " + ticks);
                }
            }
            assertEquals(movement.get("whole_arms").getAsBoolean(), SuitOpening.movesWholeArms(build),
                    build + " whole_arms");
        }
        JsonArray hinge = design.getAsJsonObject(FrameBuild.HEAVY.id()).getAsJsonArray("helmet_hinge");
        assertEquals(List.of(hinge.get(0).getAsFloat(), hinge.get(1).getAsFloat()),
                List.of(SuitOpening.HINGE_Y, SuitOpening.HINGE_Z), "helmet_hinge");
    }

    @Test
    void everythingIsFullyOpenAtTheFifthTick() {
        for (FrameBuild build : FrameBuild.values()) {
            assertEquals(WIDEST.get(build), SuitOpening.at(build, 5f), build + " at tick 5");
        }
    }

    /** Dal tick prima dell'inizio a quello dopo la fine: un salto si vedrebbe come uno scatto. */
    @Test
    void noJumpBetweenQuarterTicks() {
        for (FrameBuild build : FrameBuild.values()) {
            float[] widest = channels(WIDEST.get(build));
            float[] before = channels(SuitOpening.at(build, -1f));
            for (int quarter = -3; quarter <= 52; quarter++) {
                float[] now = channels(SuitOpening.at(build, quarter / 4f));
                for (int i = 0; i < now.length; i++) {
                    assertTrue(Math.abs(now[i] - before[i]) <= widest[i] / 4f, build + " " + CHANNELS.get(i)
                            + " jumps from " + before[i] + " to " + now[i] + " at tick " + quarter / 4f);
                }
                before = now;
            }
        }
    }

    @Test
    void stillPoseFollowsThePercentage() {
        for (FrameBuild build : FrameBuild.values()) {
            assertSame(Pose.REST, SuitOpening.still(build, 0), build + " at 0");
            assertEquals(SuitOpening.at(build, 2.5f), SuitOpening.still(build, 50), build + " at 50");
            assertEquals(SuitOpening.at(build, 5f), SuitOpening.still(build, 100), build + " at 100");
        }
    }

    /**
     * Il colpo di chiusura cade con l'ultimo pezzo che si muove: l'elmo, se c'e', e altrimenti le braccia. Il telaio di
     * oggi muove le sole piastre, quindi senza elmo e senza braccia non si chiude niente; il pesante muove i suoi
     * bracci anche nudo. Torso e gambe non contano.
     */
    @Test
    void closesWithTheLastPieceThatMoves() {
        for (FrameBuild build : FrameBuild.values()) {
            assertCloses(12, build, Set.of(PieceSlot.values()));
            assertCloses(12, build, Set.of(PieceSlot.HELMET));
        }
        assertCloses(10, FrameBuild.STANDARD, Set.of(PieceSlot.LEFT_ARM));
        assertCloses(10, FrameBuild.STANDARD, Set.of(PieceSlot.RIGHT_ARM, PieceSlot.TORSO));
        assertCloses(11, FrameBuild.HEAVY, Set.of(PieceSlot.LEFT_ARM, PieceSlot.RIGHT_ARM));
        assertCloses(11, FrameBuild.HEAVY, Set.of());
        Set<PieceSlot> still = Set.of(PieceSlot.TORSO, PieceSlot.LEFT_LEG, PieceSlot.RIGHT_LEG);
        assertCloses(11, FrameBuild.HEAVY, still);
        assertEquals(OptionalInt.empty(), SuitOpening.closesAt(FrameBuild.STANDARD, still), "only torso and legs");
        assertEquals(OptionalInt.empty(), SuitOpening.closesAt(FrameBuild.STANDARD, Set.of()), "bare");
    }

    /**
     * Con quei pezzi la tuta si chiude a quel tick, e la curva lo dice anche lei: un quarto di tick prima l'elmo, o
     * senza elmo le braccia, sono ancora aperti, e a quel tick non piu'.
     */
    private static void assertCloses(int expected, FrameBuild build, Set<PieceSlot> mounted) {
        String what = build + " with " + mounted;
        assertEquals(OptionalInt.of(expected), SuitOpening.closesAt(build, mounted), what);
        int first = mounted.contains(PieceSlot.HELMET) ? 0 : 2; // i due canali dell'elmo, poi i due delle braccia
        float[] before = channels(SuitOpening.at(build, expected - 0.25f));
        float[] closed = channels(SuitOpening.at(build, expected));
        assertTrue(before[first] + before[first + 1] > 0f, what + ": already closed before tick " + expected);
        assertEquals(0f, closed[first] + closed[first + 1], what + ": still open at tick " + expected);
    }

    private static float[] channels(Pose pose) {
        return new float[] {pose.helmetUpPx(), pose.helmetBackDeg(), pose.armsOutPx(), pose.armsTurnedDeg()};
    }

    /**
     * Il valore di un canale a un tick, dai numeri del file (design M4 §23.4): si apre come {@code x * x * (3 - 2 * x)}
     * fra i due tick di {@code open}, e si chiude allo stesso modo, o come {@code x * x} con {@code snap}, fra i due di
     * {@code close}. Un canale che nel file non c'e' resta fermo.
     */
    private static double fromDesign(JsonObject movement, String name, double ticks) {
        if (!movement.has(name)) {
            return 0;
        }
        JsonObject channel = movement.getAsJsonObject(name);
        double open = progress(channel.getAsJsonArray("open"), ticks);
        double close = progress(channel.getAsJsonArray("close"), ticks);
        double closed = channel.get("snap").getAsBoolean() ? close * close : close * close * (3 - 2 * close);
        return channel.get("amount").getAsDouble() * open * open * (3 - 2 * open) * (1 - closed);
    }

    private static double progress(JsonArray between, double ticks) {
        double from = between.get(0).getAsDouble();
        double to = between.get(1).getAsDouble();
        return Math.max(0, Math.min(1, (ticks - from) / (to - from)));
    }

    /** Il file, cercato risalendo dalla cartella di lavoro (i test girano in versions/<variante>). */
    private static JsonObject design() throws IOException {
        for (Path dir = Path.of("").toAbsolutePath(); dir != null; dir = dir.getParent()) {
            Path file = dir.resolve(DESIGN);
            if (Files.isRegularFile(file)) {
                return JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
            }
        }
        return fail(DESIGN + " not found going up from " + Path.of("").toAbsolutePath());
    }
}
