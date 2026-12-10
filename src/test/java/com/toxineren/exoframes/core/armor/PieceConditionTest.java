package com.toxineren.exoframes.core.armor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.toxineren.exoframes.core.config.ExoframesConfig;
import org.junit.jupiter.api.Test;

class PieceConditionTest {

    @Test
    void fiftyPercentIsDamaged() {
        assertEquals(PieceCondition.DAMAGED, PieceCondition.of(50, 100));
    }

    @Test
    void fiftyOnePercentIsIntact() {
        assertEquals(PieceCondition.INTACT, PieceCondition.of(51, 100));
    }

    @Test
    void fourteenPercentIsCritical() {
        assertEquals(PieceCondition.CRITICAL, PieceCondition.of(14, 100));
    }

    @Test
    void fifteenPercentIsDamaged() {
        assertEquals(PieceCondition.DAMAGED, PieceCondition.of(15, 100));
    }

    @Test
    void zeroIsBroken() {
        assertEquals(PieceCondition.BROKEN, PieceCondition.of(0, 100));
    }

    @Test
    void repairKitRestoresQuarter() {
        Piece piece = new Piece(PieceSlot.TORSO, Tier.INDUSTRIAL, 100, 10);
        piece.repairFraction(0.25);
        assertEquals(35, piece.durability());
    }

    @Test
    void freshPieceUsesTierDurabilityFromConfig() {
        Piece piece = Piece.fresh(PieceSlot.HELMET, Tier.ARMORED, ExoframesConfig.defaults().tiers);
        assertEquals(520, piece.maxDurability());
        assertEquals(520, piece.durability());
        assertEquals(PieceCondition.INTACT, piece.condition());
    }

    /** I punti di una riparazione si fermano al massimo, e il pezzo dice quanti ne ha presi (design M4 §5.8). */
    @Test
    void repairAddsPointsUpToTheMaximum() {
        Piece piece = new Piece(PieceSlot.HELMET, Tier.SCRAP, 180, 170);
        assertEquals(0, piece.repair(0));
        assertEquals(170, piece.durability());
        assertEquals(10, piece.repair(45));
        assertEquals(180, piece.durability());
        assertEquals(0, piece.repair(45));
        assertEquals(180, piece.durability());
    }

    @Test
    void repairRefusesNegativePoints() {
        Piece piece = new Piece(PieceSlot.TORSO, Tier.SCRAP, 180, 90);
        assertThrows(IllegalArgumentException.class, () -> piece.repair(-1));
        assertEquals(90, piece.durability());
    }

    /**
     * La somma si fa in {@code long}: vicino a {@code Integer.MAX_VALUE} un {@code int} traboccherebbe (design M4
     * §19.4, scelta 7).
     */
    @Test
    void repairAddsInLongNearIntMax() {
        Piece piece = new Piece(PieceSlot.LEFT_LEG, Tier.SCRAP, Integer.MAX_VALUE, Integer.MAX_VALUE - 5);
        assertEquals(5, piece.repair(Integer.MAX_VALUE));
        assertEquals(Integer.MAX_VALUE, piece.durability());
    }
}
