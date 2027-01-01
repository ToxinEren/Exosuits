package com.toxineren.exoframes.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.core.frame.FrameBuild;
import org.junit.jupiter.api.Test;

/**
 * I numeri del solo disegno per corporatura (design exoframe pesante §2.3): il telaio di oggi tiene le costanti di
 * oggi, uguali al bit (design exoframe pesante §2.6), il pesante ha i valori del design (§3.1, §3.2, §3.5, §12.7,
 * §12.11, §14.8, §14.13, §16).
 */
class BuildLookTest {

    @Test
    void standardKeepsTodaysDrawingNumbers() {
        BuildLook look = BuildLook.STANDARD;

        assertEquals(SuitScale.S, look.scale(), "scale");
        assertEquals(SuitScale.PILOT_RAISE_PX, look.pilotRaisePx(), "pilot raise");
        assertEquals(FirstPersonArm.SUIT_PALM_OUT_PX, look.palmOutPx(), "palm out");
        assertEquals(FirstPersonArm.SUIT_PALM_DOWN_PX, look.palmDownPx(), "palm down");
        assertEquals(0f, look.palmZPx(), "palm z");
        assertEquals(PilotPose.HAND_OFFSET_OUT_PX, look.gripOutPx(), "grip out");
        assertEquals(PilotPose.HAND_OFFSET_DOWN_PX, look.gripDownPx(), "grip down");
        assertEquals(0f, look.gripZPx(), "grip z");
        assertEquals(FirstPersonArm.SCALE, look.armScale(), "first person arm scale");
        assertEquals(FirstPersonArm.SIDE_SHIFT_PX, look.armShiftPx(), "first person arm shift");
        assertEquals(Float.POSITIVE_INFINITY, look.headDownLimitDeg(), "no head limit");
        assertEquals(SuitPreview.PIXELS_PER_BLOCK, look.previewPxPerBlock(), "station preview pixels per block");
        assertEquals(32f, look.previewPxPerBlock(), "station preview pixels per block, today's value");
        assertTrue(look.slownessNarrowsView(), "the suit's slowness narrows the view");
        assertEquals(1.0, look.cameraFactor(), "the camera stays where the game puts it");
        assertEquals(0f, look.crouchDownPx(), "the crouched pilot goes no further down than the game puts it");
        assertEquals(0f, look.crouchBackPx(), "the crouched pilot goes no further back than the game puts it");
        assertSame(look, BuildLook.of(FrameBuild.STANDARD));
    }

    @Test
    void heavyHasTheDrawingNumbersOfTheDesign() {
        BuildLook look = BuildLook.HEAVY;

        assertEquals(3f, look.scale(), "scale");
        assertEquals(36f, look.pilotRaisePx(), "pilot raise");
        assertEquals(2.125f, look.palmOutPx(), "palm out");
        assertEquals(8.875f, look.palmDownPx(), "palm down");
        assertEquals(-0.125f, look.palmZPx(), "palm z");
        assertEquals(1.125f, look.gripOutPx(), "grip out");
        assertEquals(-0.875f, look.gripDownPx(), "grip down");
        assertEquals(1.875f, look.gripZPx(), "grip z");
        assertEquals(1.3f, look.armScale(), "first person arm scale");
        assertEquals(0f, look.armShiftPx(), "first person arm shift");
        assertEquals(20f, look.headDownLimitDeg(), "head down limit");
        assertEquals(22f, look.previewPxPerBlock(), "station preview pixels per block");
        assertFalse(look.slownessNarrowsView(), "the suit's slowness leaves the view alone");
        assertEquals(1.5, look.cameraFactor(), "third person camera, times the game's distance");
        assertEquals(4.931f, look.crouchDownPx(), "crouched pilot, further down");
        assertEquals(5.753f, look.crouchBackPx(), "crouched pilot, further back");
        assertSame(look, BuildLook.of(FrameBuild.HEAVY));
    }
}
