package com.toxineren.exoframes.core.frame;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.frame.SuitSize;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * I numeri delle due corporature di {@link FrameBuild} (design exoframe pesante §2.5; i confini del clic, §12.6):
 * quelli del telaio di oggi sono le costanti di oggi, con la stessa espressione (§2.6); quelli del pesante sono i
 * valori del design, con gli occhi nella fessura della visiera e il riquadro sotto un soffitto a 5 (§3.3). Le costanti
 * di {@link SuitSize} sono costanti di compilazione: il test le legge senza caricare classi di Minecraft.
 */
class FrameBuildTest {
    /** La tolleranza sui numeri calcolati in {@code float}. */
    private static final double FLOAT_DELTA = 1e-6;

    /** La tolleranza sui bonus della portata, calcolati in {@code double}. */
    private static final double BONUS_DELTA = 1e-9;

    /** Ogni numero del telaio di oggi e' la costante di oggi: confronti esatti, senza tolleranza. */
    @Test
    void standardKeepsTodaysNumbers() {
        FrameBuild standard = FrameBuild.STANDARD;
        assertEquals("standard", standard.id());
        assertEquals(SuitSize.HEIGHT_SCALE, standard.heightScale());
        assertEquals(SuitSize.WIDTH, standard.width());
        assertEquals(SuitSize.CULLING_MARGIN, standard.cullingMargin());
        assertEquals(1.0, standard.placedCullingMargin());
        assertEquals(1.8f * SuitSize.HEIGHT_SCALE, standard.standingHeight());
        assertEquals(1.62f * SuitSize.HEIGHT_SCALE, standard.standingEyeHeight());
        assertEquals(1.5f * SuitSize.HEIGHT_SCALE, standard.crouchingHeight());
        assertEquals(1.27f * SuitSize.HEIGHT_SCALE, standard.crouchingEyeHeight());
        assertEquals(4.5, standard.blockReach());
        assertEquals(3.0, standard.entityReach());
        assertEquals(0.0, standard.blockReachBonus());
        assertEquals(0.0, standard.entityReachBonus());
        assertEquals(1.1, standard.legsTop());
        assertEquals(2.2, standard.headBottom());
        assertEquals(List.of(), standard.middleTail());
    }

    @Test
    void heavyHasTheDesignNumbers() {
        FrameBuild heavy = FrameBuild.HEAVY;
        assertEquals("heavy", heavy.id());
        assertEquals(2.75, heavy.heightScale(), FLOAT_DELTA);
        assertEquals(0.8, heavy.width(), FLOAT_DELTA);
        assertEquals(1.6, heavy.cullingMargin(), FLOAT_DELTA);
        assertEquals(1.3, heavy.placedCullingMargin(), FLOAT_DELTA);
        assertEquals(4.95, heavy.standingHeight(), FLOAT_DELTA);
        assertEquals(4.455, heavy.standingEyeHeight(), FLOAT_DELTA);
        assertEquals(4.125, heavy.crouchingHeight(), FLOAT_DELTA);
        assertEquals(3.4925, heavy.crouchingEyeHeight(), FLOAT_DELTA);
        // a carponi e a nuoto il gioco usa 0,6 e 0,4 come altezza e occhi, scalati dal fattore verticale
        assertEquals(1.65, 0.6f * heavy.heightScale(), FLOAT_DELTA);
        assertEquals(1.10, 0.4f * heavy.heightScale(), FLOAT_DELTA);
        assertEquals(5.75, heavy.blockReach(), BONUS_DELTA);
        assertEquals(4.5, heavy.entityReach(), BONUS_DELTA);
        assertEquals(1.25, heavy.blockReachBonus(), BONUS_DELTA);
        assertEquals(1.5, heavy.entityReachBonus(), BONUS_DELTA);
        assertEquals(2.1, heavy.legsTop());
        assertEquals(4.2, heavy.headBottom());
        assertEquals(List.of(PieceSlot.HELMET), heavy.middleTail());
    }

    /**
     * Di quanto si allarga ancora il riquadro di culling mentre la tuta si apre (design M4 §23.4). Il gioco, prima di
     * guardare se si vede, gonfia il riquadro di altri 0,5: cosi' ci sta la tuta tutta aperta con i moduli, indossata o
     * piazzata, che arriva a 1,85 blocchi dal centro nel telaio di oggi e a 2,44 nel pesante (design moduli §15.6).
     */
    @Test
    void openingMargins() {
        assertEquals(0.4, FrameBuild.STANDARD.openingMargin(), FLOAT_DELTA);
        assertEquals(0.5, FrameBuild.HEAVY.openingMargin(), FLOAT_DELTA);
        assertEquals(2.3, reach(FrameBuild.STANDARD, FrameBuild.STANDARD.cullingMargin()), FLOAT_DELTA);
        assertEquals(3.0, reach(FrameBuild.HEAVY, FrameBuild.HEAVY.cullingMargin()), FLOAT_DELTA);
        assertEquals(2.3, reach(FrameBuild.STANDARD, FrameBuild.STANDARD.placedCullingMargin()), FLOAT_DELTA);
        assertEquals(2.7, reach(FrameBuild.HEAVY, FrameBuild.HEAVY.placedCullingMargin()), FLOAT_DELTA);
    }

    /** Fin dove arriva dal centro, di lato, il riquadro di una tuta tutta aperta con quel margine da ferma. */
    private static double reach(FrameBuild build, double stillMargin) {
        return build.width() / 2 + stillMargin + build.openingMargin() + 0.5;
    }

    @Test
    void heavyEyesAreInTheVisorSlitAndTheBoxFitsUnderFive() {
        FrameBuild heavy = FrameBuild.HEAVY;
        float eyes = heavy.standingEyeHeight();
        assertTrue(eyes > 4.44f && eyes < 4.57f, "standing eyes at " + eyes + ", outside the visor slit 4.44..4.57");
        assertTrue(heavy.standingHeight() < 5.0f,
                "standing box " + heavy.standingHeight() + " high does not pass under a ceiling at 5");
        assertTrue(heavy.crouchingHeight() < 4.2f, "crouching box " + heavy.crouchingHeight() + " high, not under 4.2");
        assertEquals(3.4925, heavy.crouchingEyeHeight(), 1e-4);
    }

    @Test
    void idsReadBackAndUnknownIsEmpty() {
        for (FrameBuild build : FrameBuild.values()) {
            assertEquals(Optional.of(build), FrameBuild.byId(build.id()), "id " + build.id() + " does not read back");
        }
        assertEquals(Optional.empty(), FrameBuild.byId("giant"));
        assertEquals(Optional.empty(), FrameBuild.byId(""));
        assertEquals(Optional.empty(), FrameBuild.byId("HEAVY"), "ids are lower case");
        assertEquals(Optional.empty(), FrameBuild.byId(null));
    }
}
