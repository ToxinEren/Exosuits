package com.toxineren.exoframes.client;

import static com.toxineren.exoframes.client.NightVisor.next;
import static com.toxineren.exoframes.client.NightVisor.switched;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.client.NightVisor.Sight;
import com.toxineren.exoframes.client.NightVisor.Step;
import java.util.EnumSet;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Le decisioni del visore notturno ({@link NightVisor}, design moduli §10): che cosa fare della vista sul giocatore a
 * ogni tick, e quando suonare. Che nel buio si veda davvero, e che una pozione vera resti com'e', lo dice solo il
 * client vero.
 */
class NightVisorTest {
    /** Acceso, c'e' la nostra vista ferma: anche al posto di una coda, se la cella nuova arriva mentre sfarfalla. */
    @Test
    void whileItIsLitTheSightIsSteady() {
        assertEquals(Step.LIGHT, next(Sight.NONE, true, true), "nothing on the player");
        assertEquals(Step.KEEP, next(Sight.STEADY, true, true), "already there");
        assertEquals(Step.LIGHT, next(Sight.TAIL, true, true), "a new cell during the tail");
        assertEquals(Step.LIGHT, next(Sight.SPENT, true, true), "a new cell as the tail ends");
    }

    /** L'effetto di una pozione o di un comando non si tocca mai, comunque stia il visore. */
    @Test
    void aRealPotionIsNeverTouched() {
        for (boolean lit : new boolean[] {false, true}) {
            for (boolean wanted : new boolean[] {false, true}) {
                assertEquals(Step.KEEP, next(Sight.FOREIGN, lit, wanted), "lit " + lit + ", wanted " + wanted);
            }
        }
    }

    /** Chi lo spegne, esce dalla tuta, muore o fa da spettatore non lo vuole piu': ogni vista nostra va via subito. */
    @Test
    void whenItIsNoLongerWantedItGoesAtOnce() {
        for (Sight ours : EnumSet.of(Sight.STEADY, Sight.TAIL, Sight.SPENT)) {
            assertEquals(Step.CLEAR, next(ours, false, false), ours + " on the player");
        }
        assertEquals(Step.KEEP, next(Sight.NONE, false, false), "nothing on the player");
    }

    /** Se lo spegne la tuta, per energia o elmo rotto, prima la coda, che finisce da se' e poi si toglie. */
    @Test
    void whenTheSuitTurnsItOffItFadesFirst() {
        assertEquals(Step.FADE, next(Sight.STEADY, false, true), "lit until the tick before");
        assertEquals(Step.KEEP, next(Sight.TAIL, false, true), "during the tail");
        assertEquals(Step.CLEAR, next(Sight.SPENT, false, true), "at the end of the tail");
    }

    /**
     * La coda nasce solo dalla nostra vista ferma: non c'e' per il giocatore nuovo che il gioco crea dopo un portale,
     * ne' quando una pozione finisce a visore gia' spento, ne' per chi entra in un telaio scarico.
     */
    @Test
    void noTailWithoutTheSteadySight() {
        assertEquals(Step.KEEP, next(Sight.NONE, false, true), "wanted, off, nothing on the player");
    }

    /** Si sente quando si accende o si spegne addosso; non entrando, uscendo, morendo o rientrando nel gioco. */
    @Test
    void soundsOnlyWhenItSwitchesOnTheWearer() {
        Optional<Boolean> noFrame = Optional.empty();
        Optional<Boolean> off = Optional.of(false);
        Optional<Boolean> on = Optional.of(true);
        assertTrue(switched(off, on), "from off to on");
        assertTrue(switched(on, off), "from on to off");
        assertFalse(switched(on, on), "still on");
        assertFalse(switched(off, off), "still off");
        assertFalse(switched(noFrame, on), "a frame that comes with the visor on");
        assertFalse(switched(on, noFrame), "the frame left, or lost, with the visor on");
        assertFalse(switched(noFrame, noFrame), "never in a frame");
    }
}
