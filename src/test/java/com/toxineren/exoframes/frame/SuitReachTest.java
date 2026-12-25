package com.toxineren.exoframes.frame;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.world.entity.Entity;
import org.junit.jupiter.api.Test;

/**
 * La portata sui blocchi di chi indossa il pesante (design exoframe pesante §3.4, §14.15), una regola sola: per la mira
 * del client su Fabric 1.20.1, che il gioco vuole lunga 4,5 (5,0 in creativa), e per gli oggetti che rifanno un raggio
 * loro dagli occhi, che su 1.20.1 il gioco fa lungo 5,0.
 */
class SuitReachTest {
    private static final double EPS = 1e-9;

    @Test
    void onlyTheHeavyInSurvivalChangesTheGamesRange() {
        assertEquals(5.75, SuitReach.blockRange(true, false, 5.0), EPS, "heavy, an item's own ray");
        assertEquals(5.75, SuitReach.blockRange(true, false, 4.5), EPS, "heavy, the aim");
        assertEquals(5.0, SuitReach.blockRange(true, true, 5.0), "heavy in creative");
        assertEquals(5.0, SuitReach.blockRange(false, false, 5.0), "without the heavy, an item's own ray");
        assertEquals(4.5, SuitReach.blockRange(false, false, 4.5), "without the heavy, the aim");
    }

    @Test
    void withoutAPlayerTheGamesRangeStays() {
        assertEquals(5.0, SuitReach.blockRange((Entity) null, 5.0), "no entity");
    }
}
