package com.toxineren.exoframes.client;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/**
 * Quando le mani stanno giu' in prima persona ({@link SuitHands}, design M4 §23.3): per i primi cinque tick di un
 * ingresso e mentre il cambio della cella mostra la percentuale; e fino a quando si vede ancora la mano del gioco.
 */
class SuitHandsTest {

    @Test
    void handsAreDownForFiveTicksAfterAnEntry() {
        for (float ticks = 0f; ticks <= 4f; ticks++) {
            assertTrue(SuitHands.down(ticks, false), "down at tick " + ticks);
        }
        assertFalse(SuitHands.down(5f, false), "up again at tick 5");
        assertFalse(SuitHands.down(Float.POSITIVE_INFINITY, false), "up for who never entered a frame");
    }

    @Test
    void handsAreDownOnlyWhileTheCountShows() {
        for (float ticks : new float[] {0f, 5f, 100f, Float.POSITIVE_INFINITY}) {
            assertTrue(SuitHands.down(ticks, true), "down while counting, at tick " + ticks);
        }
        assertFalse(SuitHands.down(5f, false), "up when the count stops");
        assertFalse(SuitHands.down(100f, false), "up when the count stops, long after an entry");
        assertFalse(SuitHands.down(Float.POSITIVE_INFINITY, false), "up when the count stops, without an entry");
    }

    @Test
    void theGameHandShowsUntilItIsDown() {
        assertTrue(SuitHands.gameHand(0f), "the hand of the game goes down in the first tick");
        assertTrue(SuitHands.gameHand(0.99f), "still the hand of the game at the end of the first tick");
        assertFalse(SuitHands.gameHand(1f), "the arm of the suit from the second tick");
        assertFalse(SuitHands.gameHand(Float.POSITIVE_INFINITY), "the arm of the suit for who never entered a frame");
    }
}
