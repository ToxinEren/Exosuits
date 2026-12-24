package com.toxineren.exoframes.core.frame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.core.armor.PieceSlot;
import java.util.List;
import org.junit.jupiter.api.Test;

/** Le zone del clic su un telaio piazzato ({@link ClickZones}) ai loro confini, per le due corporature. */
class ClickZonesTest {
    private static final double TINY = 1e-9;

    @Test
    void heightBordersAreOnePointOneAndTwoPointTwo() {
        assertEquals(1.1, FrameBuild.STANDARD.legsTop());
        assertEquals(2.2, FrameBuild.STANDARD.headBottom());
        assertEquals(List.of(PieceSlot.LEFT_LEG, PieceSlot.RIGHT_LEG),
                ClickZones.bandNearestFirst(FrameBuild.STANDARD, 0.0, -0.1));
        assertEquals(List.of(PieceSlot.LEFT_LEG, PieceSlot.RIGHT_LEG),
                ClickZones.bandNearestFirst(FrameBuild.STANDARD, 1.1 - TINY, -0.1));
        assertEquals(List.of(PieceSlot.TORSO, PieceSlot.LEFT_ARM, PieceSlot.RIGHT_ARM),
                ClickZones.bandNearestFirst(FrameBuild.STANDARD, 1.1, -0.1));
        assertEquals(List.of(PieceSlot.TORSO, PieceSlot.LEFT_ARM, PieceSlot.RIGHT_ARM),
                ClickZones.bandNearestFirst(FrameBuild.STANDARD, 2.2 - TINY, -0.1));
        assertEquals(List.of(PieceSlot.HELMET), ClickZones.bandNearestFirst(FrameBuild.STANDARD, 2.2, -0.1));
        assertEquals(List.of(PieceSlot.HELMET), ClickZones.bandNearestFirst(FrameBuild.STANDARD, 2.97, 0.4));
        // un giocatore accovacciato fuori dal telaio clicca all'altezza dei suoi occhi (1,27): fascia di mezzo
        assertEquals(PieceSlot.TORSO, ClickZones.bandNearestFirst(FrameBuild.STANDARD, 1.27, 0.0).get(0));
    }

    @Test
    void armBorderIsAQuarterBlockFromTheCentre() {
        assertEquals(0.25, ClickZones.ARM_OFFSET);
        assertEquals(List.of(PieceSlot.TORSO, PieceSlot.RIGHT_ARM, PieceSlot.LEFT_ARM),
                ClickZones.bandNearestFirst(FrameBuild.STANDARD, 1.6, 0.25));
        assertEquals(List.of(PieceSlot.RIGHT_ARM, PieceSlot.TORSO, PieceSlot.LEFT_ARM),
                ClickZones.bandNearestFirst(FrameBuild.STANDARD, 1.6, 0.25 + TINY));
        assertEquals(List.of(PieceSlot.TORSO, PieceSlot.LEFT_ARM, PieceSlot.RIGHT_ARM),
                ClickZones.bandNearestFirst(FrameBuild.STANDARD, 1.6, -0.25));
        assertEquals(List.of(PieceSlot.LEFT_ARM, PieceSlot.TORSO, PieceSlot.RIGHT_ARM),
                ClickZones.bandNearestFirst(FrameBuild.STANDARD, 1.6, -0.25 - TINY));
        assertEquals(List.of(PieceSlot.RIGHT_LEG, PieceSlot.LEFT_LEG),
                ClickZones.bandNearestFirst(FrameBuild.STANDARD, 0.5, TINY));
        assertEquals(List.of(PieceSlot.LEFT_LEG, PieceSlot.RIGHT_LEG),
                ClickZones.bandNearestFirst(FrameBuild.STANDARD, 0.5, 0.0),
                "the exact centre counts as the left side");
        assertTrue(ClickZones.onRightSide(TINY));
        assertFalse(ClickZones.onRightSide(0.0));
    }

    /**
     * Le fasce del pesante (design exoframe pesante §12.6): le gambe sotto 2,1 dai piedi, l'elmo da 4,2 in su, e
     * nella fascia di mezzo ancora l'elmo, dopo il busto e le braccia.
     */
    @Test
    void heavyBandsAndTheHelmetLast() {
        FrameBuild heavy = FrameBuild.HEAVY;
        List<PieceSlot> legs = List.of(PieceSlot.RIGHT_LEG, PieceSlot.LEFT_LEG);
        List<PieceSlot> middle = List.of(PieceSlot.TORSO, PieceSlot.RIGHT_ARM, PieceSlot.LEFT_ARM, PieceSlot.HELMET);
        List<PieceSlot> middleByTheArm =
                List.of(PieceSlot.RIGHT_ARM, PieceSlot.TORSO, PieceSlot.LEFT_ARM, PieceSlot.HELMET);
        List<PieceSlot> head = List.of(PieceSlot.HELMET);

        assertEquals(legs, ClickZones.bandNearestFirst(heavy, 0.0, 0.1));
        assertEquals(legs, ClickZones.bandNearestFirst(heavy, 2.1 - TINY, 0.1));
        assertEquals(middle, ClickZones.bandNearestFirst(heavy, 2.1, 0.1));
        assertEquals(middle, ClickZones.bandNearestFirst(heavy, 4.2 - TINY, 0.1));
        assertEquals(middleByTheArm, ClickZones.bandNearestFirst(heavy, 2.1, 0.26));
        assertEquals(middleByTheArm, ClickZones.bandNearestFirst(heavy, 4.2 - TINY, 0.26));
        assertEquals(head, ClickZones.bandNearestFirst(heavy, 4.2, 0.1));
        assertEquals(head, ClickZones.bandNearestFirst(heavy, 4.95, 0.26));
        // chi e' accovacciato e guarda dritto clicca all'altezza dei suoi occhi (1,27): le gambe
        assertEquals(legs, ClickZones.bandNearestFirst(heavy, 1.27, 0.1));
    }

    /** La destra del telaio per i quattro orientamenti e per uno obliquo: yaw 0 ha la destra verso -X. */
    @Test
    void rightIsTheFramesOwnRightForAnyYaw() {
        assertEquals(1.0, ClickZones.rightOf(0f, -1.0, 0.0), TINY);
        assertEquals(-1.0, ClickZones.rightOf(0f, 1.0, 0.0), TINY);
        assertEquals(0.0, ClickZones.rightOf(0f, 0.0, 1.0), TINY, "in front is neither side");
        assertEquals(1.0, ClickZones.rightOf(90f, 0.0, -1.0), TINY, "facing west the right is north");
        assertEquals(1.0, ClickZones.rightOf(180f, 1.0, 0.0), TINY, "facing north the right is east");
        assertEquals(1.0, ClickZones.rightOf(-90f, 0.0, 1.0), TINY, "facing east the right is south");
        assertEquals(1.0, ClickZones.rightOf(270f, 0.0, 1.0), TINY, "yaw is not wrapped");
        double diagonal = Math.sqrt(0.5);
        assertEquals(1.0, ClickZones.rightOf(45f, -diagonal, -diagonal), 1e-6, "facing south-west");
    }
}
