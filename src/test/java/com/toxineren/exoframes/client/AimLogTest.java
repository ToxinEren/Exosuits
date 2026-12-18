package com.toxineren.exoframes.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Locale;
import org.junit.jupiter.api.Test;

/**
 * La riga {@code Aim} del log del client, che il controllo della mira di {@code m4p1_shots.sh} legge (design exoframe
 * pesante §10.2): la posa, la rotazione con quattro decimali e il colpo, con il punto decimale qualunque sia la lingua
 * della macchina, perche' il controllo confronta il testo con la rotazione del suo {@code tp}.
 */
class AimLogTest {
    @Test
    void lineCarriesPoseRotationAndHit() {
        Locale before = Locale.getDefault();
        try {
            assertLines();
            Locale.setDefault(Locale.ITALY); // una lingua con la virgola decimale
            assertLines();
        } finally {
            Locale.setDefault(before);
        }
    }

    /** Le due righe del percorso: il bersaglio vicino in piedi e il caso a carponi. */
    private static void assertLines() {
        assertEquals("Aim pose=STANDING rot=-180.0000,63.4092 hit=BLOCK 0,-61,-3",
                AimLog.line("STANDING", -180f, 63.4092f, "BLOCK 0,-61,-3"), "locale " + Locale.getDefault());
        assertEquals("Aim pose=SWIMMING rot=-66.5668,-45.3897 hit=MISS",
                AimLog.line("SWIMMING", -66.5668f, -45.3897f, "MISS"), "locale " + Locale.getDefault());
    }
}
