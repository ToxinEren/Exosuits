package com.toxineren.exoframes.core.frame;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.HashMap;
import java.util.IdentityHashMap;
import org.junit.jupiter.api.Test;

/**
 * Il conto dell'ingresso ({@link EntryClock}, design M4 §23.3): parte al tick dopo, non da' mai un tempo negativo, un
 * oggetto nuovo non eredita quello di un altro e un secondo ingresso lo fa ripartire.
 */
class EntryClockTest {

    /** Sta per un giocatore: chi rinasce e' un oggetto nuovo con lo stesso id. */
    private record Someone(int id) {
    }

    private final EntryClock<String> clock = new EntryClock<>(new HashMap<>());

    @Test
    void startsAtTheNextTick() {
        clock.start("a", 10);
        assertEquals(0f, clock.since("a", 11, 0f));
        assertEquals(2.5f, clock.since("a", 13, 0.5f));
    }

    @Test
    void neverNegative() {
        clock.start("a", 10);
        assertEquals(0f, clock.since("a", 10, 0.9f));
    }

    @Test
    void neverStartedIsInfinite() {
        clock.start("a", 10);
        assertEquals(Float.POSITIVE_INFINITY, clock.since("b", 13, 0.5f));
    }

    @Test
    void aNewObjectDoesNotInherit() {
        EntryClock<Someone> byIdentity = new EntryClock<>(new IdentityHashMap<>());
        Someone old = new Someone(7);
        Someone reborn = new Someone(7);
        assertEquals(old, reborn);
        byIdentity.start(old, 10);
        assertEquals(2f, byIdentity.since(old, 13, 0f));
        assertEquals(Float.POSITIVE_INFINITY, byIdentity.since(reborn, 13, 0f));
    }

    @Test
    void aSecondEntryRestarts() {
        clock.start("a", 10);
        clock.start("a", 40);
        assertEquals(0f, clock.since("a", 41, 0f));
        assertEquals(2f, clock.since("a", 43, 0f));
    }
}
