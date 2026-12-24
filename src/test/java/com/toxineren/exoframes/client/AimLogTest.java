package com.toxineren.exoframes.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.Locale;
import org.junit.jupiter.api.Test;

/**
 * Le quattro righe del log del client che i controlli di {@code m4p1_shots.sh} leggono: {@code Aim}, la posa, la
 * rotazione con quattro decimali e il colpo, per la mira (design exoframe pesante §10.2), {@code Move}, la posa e la
 * posizione con quattro decimali, per il riquadro in movimento (§6.2), {@code View}, quanto il gioco allarga o stringe
 * la visuale, con quattro decimali, per la visuale del pesante (§6.2, §12.7), e {@code Camera}, la distanza della
 * telecamera in terza persona, con quattro decimali (§14.8). Con il punto decimale qualunque sia la lingua della
 * macchina, perche' i controlli confrontano il testo: con la rotazione o con la posizione del loro {@code tp}, e con i
 * valori attesi della visuale e della distanza.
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

    @Test
    void moveCarriesPoseAndPosition() {
        Locale before = Locale.getDefault();
        try {
            assertMoves();
            Locale.setDefault(Locale.ITALY); // una lingua con la virgola decimale
            assertMoves();
        } finally {
            Locale.setDefault(before);
        }
    }

    @Test
    void viewCarriesTheModifier() {
        Locale before = Locale.getDefault();
        try {
            assertView();
            Locale.setDefault(Locale.ITALY); // una lingua con la virgola decimale
            assertView();
        } finally {
            Locale.setDefault(before);
        }
    }

    @Test
    void cameraCarriesTheDistance() {
        Locale before = Locale.getDefault();
        try {
            assertCamera();
            Locale.setDefault(Locale.ITALY); // una lingua con la virgola decimale
            assertCamera();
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

    /** Il bordo dei tappeti: il pesante in piedi, fermo contro, e accovacciato, salito sul tappeto. */
    private static void assertMoves() {
        assertEquals("Move pose=STANDING pos=23.6000,-60.0000,10.5000", AimLog.move("STANDING", 23.6, -60.0, 10.5),
                "locale " + Locale.getDefault());
        assertEquals("Move pose=CROUCHING pos=23.7080,-59.9375,10.5000",
                AimLog.move("CROUCHING", 23.708, -59.9375, 10.5), "locale " + Locale.getDefault());
    }

    /** Il telaio di oggi, da fermo o in cammino: la visuale stretta dalla sua lentezza. */
    private static void assertView() {
        assertEquals("View fov=0.9250", AimLog.view(0.925f), "locale " + Locale.getDefault());
    }

    /** Il pesante in terza persona, all'aperto: la distanza che il gioco chiede, 4, una volta e mezza. */
    private static void assertCamera() {
        assertEquals("Camera dist=6.0000", AimLog.camera(6.0), "locale " + Locale.getDefault());
    }
}
