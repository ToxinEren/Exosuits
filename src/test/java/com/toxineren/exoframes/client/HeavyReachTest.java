package com.toxineren.exoframes.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.core.frame.FrameBuild;
import org.junit.jupiter.api.Test;

/**
 * Le regole della mira del pesante su Fabric 1.20.1 (design exoframe pesante §3.4, §10.2), con i numeri del percorso
 * di design §10.2: i piedi in (0,5; -60; 0,2) sull'erba a y -60, e per il caso a carponi in (60,5; -60; 0,5). Si
 * scarta un blocco che il server di Fabric 1.20.1 rifiuterebbe: il centro oltre 5,95 dagli occhi in piedi, da quelli
 * accovacciati o da quelli che il client ha in quel momento, oppure a 8 o piu' dai piedi. Solo per il pesante; in
 * creativa e con il telaio di oggi la mira resta quella del gioco.
 */
class HeavyReachTest {
    private static final double EPS = 1e-9;

    /** Gli occhi del pesante in piedi, accovacciato e a carponi (design exoframe pesante §2.5, §10.2). */
    private static final double STANDING_EYES = 4.455;
    private static final double CROUCHING_EYES = 3.4925;
    private static final double CRAWLING_EYES = 1.10;

    /**
     * Le celle provate dai piedi in (0,5; -60; 0,2): il vicino, il mezzo e il lontano del pavimento del percorso, il
     * bersaglio alto, il pulsante, la cella sotto il bersaglio alto, e una cella che scartano solo gli occhi
     * accovacciati.
     */
    private static final int[][] COURSE_CELLS = {
        {0, -61, -3}, {1, -61, -4}, {4, -61, -3}, {2, -52, 0}, {0, -52, -1}, {0, -53, 0}, {5, -55, -3}
    };

    @Test
    void courseFloorTargetsFollowTheServerRule() {
        // gli stessi esiti con gli occhi accovacciati: il punto degli occhi in piedi vale sempre
        for (double eyes : new double[] {STANDING_EYES, CROUCHING_EYES}) {
            assertFalse(onCourse(FrameBuild.HEAVY, 0, -61, -3, eyes), "near cell (0, -61, -3), eyes at " + eyes);
            assertTrue(onCourse(FrameBuild.HEAVY, 1, -61, -4, eyes),
                    "middle cell (1, -61, -4), 6.264 from the standing eyes, eyes at " + eyes);
            assertTrue(onCourse(FrameBuild.HEAVY, 4, -61, -3, eyes),
                    "far cell (4, -61, -3), 6.917 from the standing eyes, eyes at " + eyes);
        }
        // e il punto degli occhi accovacciati vale anche in piedi: il centro di (5, -55, -3) sta a 5,778 dagli occhi in
        // piedi e a 7,908 dai piedi, ma a 6,027 da quelli accovacciati
        assertTrue(onCourse(FrameBuild.HEAVY, 5, -55, -3, STANDING_EYES),
                "(5, -55, -3) standing, 6.027 from the crouching eyes");
    }

    @Test
    void highTargetsAreDiscardedEightBlocksFromTheFeet() {
        assertTrue(onCourse(FrameBuild.HEAVY, 2, -52, 0, STANDING_EYES),
                "high target (2, -52, 0), 8.737 from the feet");
        assertTrue(onCourse(FrameBuild.HEAVY, 0, -52, -1, STANDING_EYES), "button (0, -52, -1), 8.529 from the feet");
        assertFalse(onCourse(FrameBuild.HEAVY, 0, -53, 0, STANDING_EYES),
                "(0, -53, 0), 7.506 from the feet and 3.06 from the eyes");
        // il server vuole il centro a meno di 8 dai piedi: a 8 esatti si scarta
        assertTrue(HeavyReach.discards(FrameBuild.HEAVY, 0.5, -59.5, 0.5, 0, -52, 0, STANDING_EYES),
                "(0, -52, 0) exactly 8 from the feet in (0.5, -59.5, 0.5)");
    }

    @Test
    void crawlingEyesAreTheThirdPoint() {
        assertTrue(HeavyReach.discards(FrameBuild.HEAVY, 60.5, -60.0, 0.5, 64, -55, 2, CRAWLING_EYES),
                "(64, -55, 2), 6.274 from the crawling eyes");
        assertFalse(HeavyReach.discards(FrameBuild.HEAVY, 60.5, -60.0, 0.5, 64, -55, 2, STANDING_EYES),
                "(64, -55, 2) standing: 4.593 from the standing eyes, 4.902 from the crouching ones, 7.089 from "
                        + "the feet");
    }

    @Test
    void jumpingTowerIsOutOfReach() {
        // in un salto i piedi stanno abbastanza in alto da posarci sotto un blocco intero dal terzo tick, a 1,0013 dal
        // pavimento, all'ottavo, a 1,0244: da li' il centro del blocco su cui si posa e' gia' oltre 5,95 dagli occhi in
        // piedi, che contano anche da accovacciati (design exoframe pesante §12.14)
        for (double eyes : new double[] {STANDING_EYES, CROUCHING_EYES}) {
            assertTrue(floorBelow(1.0013, eyes),
                    "feet 1.0013 above the floor, 5.9563 from the standing eyes, eyes at " + eyes);
            assertTrue(floorBelow(1.0244, eyes),
                    "feet 1.0244 above the floor, 5.9794 from the standing eyes, eyes at " + eyes);
            assertFalse(floorBelow(0.99, eyes),
                    "feet 0.99 above the floor, 5.945 from the standing eyes, eyes at " + eyes);
        }
    }

    @Test
    void onlyTheHeavyDiscards() {
        for (double eyes : new double[] {STANDING_EYES, CROUCHING_EYES, CRAWLING_EYES}) {
            for (int[] cell : COURSE_CELLS) {
                assertFalse(onCourse(FrameBuild.STANDARD, cell[0], cell[1], cell[2], eyes),
                        "today's frame discarded (" + cell[0] + ", " + cell[1] + ", " + cell[2] + "), eyes at " + eyes);
            }
            assertFalse(HeavyReach.discards(FrameBuild.STANDARD, 60.5, -60.0, 0.5, 64, -55, 2, eyes),
                    "today's frame discarded (64, -55, 2), eyes at " + eyes);
            assertFalse(HeavyReach.discards(FrameBuild.STANDARD, 0.5, -59.5, 0.5, 0, -52, 0, eyes),
                    "today's frame discarded (0, -52, 0) 8 from the feet, eyes at " + eyes);
        }
    }

    @Test
    void rangesKeepTheGameInCreativeAndForTodaysFrame() {
        assertEquals(5.75, HeavyReach.blockRange(true, false, 4.5), EPS, "heavy block range");
        assertEquals(5.0, HeavyReach.blockRange(true, true, 5.0), "heavy block range in creative");
        assertEquals(4.5, HeavyReach.blockRange(false, false, 4.5), "block range without the heavy");
        assertEquals(20.25, HeavyReach.entityRangeSqr(true, false, 9.0), EPS, "heavy squared entity range");
        assertEquals(9.0, HeavyReach.entityRangeSqr(true, true, 9.0), "heavy squared entity range in creative");
        assertEquals(9.0, HeavyReach.entityRangeSqr(false, false, 9.0), "squared entity range without the heavy");
    }

    /** Lo scarto del blocco sotto i piedi, con i piedi al centro della sua cella e a {@code height} dalla sua cima. */
    private static boolean floorBelow(double height, double eyes) {
        return HeavyReach.discards(FrameBuild.HEAVY, 0.5, -60.0 + height, 0.5, 0, -61, 0, eyes);
    }

    /** Lo scarto di una cella del percorso, con i piedi in (0,5; -60; 0,2) e gli occhi dati. */
    private static boolean onCourse(FrameBuild build, int x, int y, int z, double eyes) {
        return HeavyReach.discards(build, 0.5, -60.0, 0.2, x, y, z, eyes);
    }
}
