package com.toxineren.exoframes.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.toxineren.exoframes.core.frame.FrameBuild;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * La distanza della telecamera in terza persona (design exoframe pesante §14.8): nel pesante una volta e mezza quella
 * che il gioco chiede, per tutti gli altri quella del gioco, uguale al bit. Il gioco chiede 4 blocchi; 2 e 8 a un
 * giocatore rimpicciolito o ingrandito a meta' e al doppio con l'attributo della scala di 1.21.1, 11 a uno di 2,75.
 */
class SuitCameraTest {

    @Test
    void gamesDistanceStaysWithoutAHeavySuit() {
        for (double game : List.of(4.0, 2.0, 11.0)) {
            assertEquals(game, SuitCamera.forBuild(Optional.empty(), game), "without a suit");
            assertEquals(game, SuitCamera.forBuild(Optional.of(FrameBuild.STANDARD), game), "with today's torso");
        }
    }

    @Test
    void heavyMultipliesWhatTheGameAsks() {
        Optional<FrameBuild> heavy = Optional.of(FrameBuild.HEAVY);

        assertEquals(6.0, SuitCamera.forBuild(heavy, 4.0), "the game's own distance");
        assertEquals(3.0, SuitCamera.forBuild(heavy, 2.0), "a player scaled to a half");
        assertEquals(12.0, SuitCamera.forBuild(heavy, 8.0), "a player scaled to twice");
    }
}
