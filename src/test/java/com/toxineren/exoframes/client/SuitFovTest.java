package com.toxineren.exoframes.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.toxineren.exoframes.core.frame.FrameBuild;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Il conto della visuale nel pesante (design exoframe pesante §12.7, §6.2): dal valore del gioco esce la lentezza della
 * tuta, e tutto il resto conta come prima; con il telaio di oggi resta il valore del gioco. Le velocita' sono quelle
 * dell'attributo del giocatore, con il cammino a 0,1 e la corsa a 0,13, moltiplicate per 0,55 nel pesante e per 0,165 a
 * cella vuota.
 */
class SuitFovTest {
    /** La velocita' di cammino del giocatore ({@code Abilities.getWalkingSpeed()}). */
    private static final double WALKING_SPEED = 0.1;

    private static final double TOLERANCE = 1e-5;

    @Test
    void heavySlownessIsTakenOutOfTheView() {
        assertTakenOut(1.0, 0.775, 0.055, -0.45, "walking");
        assertTakenOut(1.15, 0.8575, 0.0715, -0.45, "sprinting");
        assertTakenOut(1.0, 0.5825, 0.0165, -0.835, "walking on an empty cell");

        // la corporatura del torso decide se si toglie; senza torso si toglie, perche' a chi esce gli slot arrivano
        // prima degli attributi
        assertEquals(1.0, walkingWith(Optional.of(FrameBuild.HEAVY)), TOLERANCE, "with the heavy's torso");
        assertEquals(0.775, walkingWith(Optional.of(FrameBuild.STANDARD)), TOLERANCE, "with today's torso");
        assertEquals(1.0, walkingWith(Optional.empty()), TOLERANCE, "without a torso");
    }

    @Test
    void everythingElseStillCounts() {
        // in volo il gioco parte da 1,1 invece che da 1
        assertEquals(1.1, view(0.8525, 0.055, -0.45), TOLERANCE, "flying");
        // Lentezza II: la velocita' ancora per 0,7
        assertEquals(0.85, view(0.6925, 0.0385, -0.45), TOLERANCE, "Slowness II");
    }

    @Test
    void gameValueStaysWithoutAUsableChange() {
        float game = 0.775f;
        assertEquals(game, SuitFov.withoutSuit(game, 0.055, WALKING_SPEED, 0.0), "no suit modifier");
        assertEquals(game, SuitFov.withoutSuit(game, 0.055, 0.0, -0.45), "walking speed 0");
        assertEquals(game, SuitFov.withoutSuit(game, 0.055, WALKING_SPEED, -1.0), "modifier -1");
        assertEquals(game, SuitFov.withoutSuit(game, 0.055, WALKING_SPEED, -1.5), "modifier -1.5");
    }

    /** Prima la premessa, il valore di partenza e' quello del gioco con quella velocita', poi l'attesa. */
    private static void assertTakenOut(double expected, double game, double speed, double suitChange, String when) {
        assertEquals((speed / WALKING_SPEED + 1.0) / 2.0, game, TOLERANCE, "the game's own value, " + when);
        assertEquals(expected, view(game, speed, suitChange), TOLERANCE, when);
    }

    private static double view(double game, double speed, double suitChange) {
        return SuitFov.withoutSuit((float) game, speed, WALKING_SPEED, suitChange);
    }

    /** La visuale di chi cammina con la lentezza del pesante, con il torso della corporatura data o senza. */
    private static double walkingWith(Optional<FrameBuild> build) {
        return SuitFov.forBuild(build, 0.775f, 0.055, WALKING_SPEED, -0.45);
    }
}
