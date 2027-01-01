package com.toxineren.exoframes.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

/**
 * Quando la tuta che si e' aperta attorno a chi entra si richiude ({@link SuitClosing}, design M4 §23.4): il colpo si
 * sente una volta sola, e mai per una tuta che compare gia' addosso.
 */
class SuitClosingTest {
    /** Il conto di chi non e' entrato in nessun telaio, o che il giro dei tick non ha ancora visto. */
    private static final float NEVER = Float.POSITIVE_INFINITY;

    /** Il tick in cui si chiude una tuta con l'elmo. */
    private static final OptionalInt HELMET = OptionalInt.of(12);

    /**
     * In pausa il conto sta fermo e il giro dei tick no: lo stesso tick si vede molte volte, qui uno qualunque
     * dell'ingresso. Il colpo resta uno, al tick 12.
     */
    @Test
    void closesOnceEvenWhenTheGameIsPaused() {
        for (int paused = 0; paused <= 15; paused++) {
            int closings = 0;
            float before = NEVER;
            for (int tick = 0; tick <= 15; tick++) {
                for (int seen = 0; seen < (tick == paused ? 40 : 1); seen++) {
                    if (SuitClosing.closes(before, tick, HELMET)) {
                        closings++;
                        assertEquals(12, tick, "the tick of the closing, paused at " + paused);
                    }
                    before = tick;
                }
            }
            assertEquals(1, closings, "closings, paused at tick " + paused);
        }
    }

    @Test
    void closesWhenATickIsSkipped() {
        assertTrue(SuitClosing.closes(10f, 13f, HELMET), "from tick 10 to tick 13");
        assertFalse(SuitClosing.closes(13f, 14f, HELMET), "again, a tick later");
    }

    /** Senza la tuta, o con una di cui non si muove niente, non c'e' un tick in cui si chiude. */
    @Test
    void noClosingWithoutTheSuit() {
        for (int tick = 1; tick <= 15; tick++) {
            assertFalse(SuitClosing.closes(tick - 1, tick, OptionalInt.empty()), "nothing to close at tick " + tick);
        }
    }

    /**
     * Di chi il giro dei tick vede per la prima volta non c'e' un conto di prima, e vale infinito: puo' essere entrato
     * da un pezzo, e a qualunque tick sia non si sente nulla. Dal tick dopo il suo colpo cade come gli altri.
     */
    @Test
    void whoIsSeenForTheFirstTimeMakesNoSound() {
        for (int tick = 0; tick <= 20; tick++) {
            assertFalse(SuitClosing.sounds(null, tick, HELMET), "seen for the first time at tick " + tick);
        }
        assertFalse(SuitClosing.sounds(null, NEVER, HELMET), "seen for the first time, never entered");
        assertTrue(SuitClosing.sounds(11f, 12f, HELMET), "seen at tick 11, then at tick 12");
    }

    /** Chi non ha la tuta, perche' non l'ha mai avuta, se l'e' tolta o e' morto, non ha un tick in cui si chiude. */
    @Test
    void whoHasNoSuitMakesNoSound() {
        for (int tick = 1; tick <= 20; tick++) {
            assertFalse(SuitClosing.sounds(tick - 1f, tick, OptionalInt.empty()), "without the suit at tick " + tick);
        }
    }

    /**
     * Una tuta che compare gia' addosso, entrando nel mondo o arrivando in vista: nessun annuncio, quindi un conto
     * infinito, oppure la prima volta che il giro la vede, quindi infinito il conto di prima.
     */
    @Test
    void aSuitThatJustAppearedDoesNotClose() {
        assertFalse(SuitClosing.closes(NEVER, NEVER, HELMET), "never entered");
        assertFalse(SuitClosing.closes(0f, NEVER, HELMET), "from an entry to none");
        assertFalse(SuitClosing.closes(NEVER, 20f, HELMET), "seen for the first time long after its entry");
        assertFalse(SuitClosing.closes(NEVER, 12f, HELMET), "seen for the first time at the tick of the closing");
    }
}
