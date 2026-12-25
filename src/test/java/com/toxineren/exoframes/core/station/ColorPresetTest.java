package com.toxineren.exoframes.core.station;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameState;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

/**
 * Che cosa e' un preset (design M4 §5.10 e §21.5, punti 2-5): la coppia di colori di ogni slot che aveva un pezzo
 * quando e' stato salvato. Uno slot assente non si tocca; una coppia di due colori del livello invece c'e', e
 * applicata riporta il pezzo al suo colore.
 */
class ColorPresetTest {
    private static final int LIME = DyePalette.rgb(5);
    private static final int BLUE = DyePalette.rgb(11);
    private static final int UNPAINTED = Appearance.UNPAINTED;
    private static final Colors TIER_COLOURS = new Colors(UNPAINTED, UNPAINTED);

    /** Uno stato del telaio di oggi con un pezzo Rottame, mai dipinto, in ognuno degli slot dati. */
    private static FrameState state(PieceSlot... slots) {
        FrameState state = new FrameState(ExoframesConfig.defaults());
        for (PieceSlot slot : slots) {
            state.mount(new Piece(slot, Tier.SCRAP, 180, 180));
        }
        return state;
    }

    /** Il preset che si salva da quello stato: i colori dei pezzi montati, come li da' {@link PaintPlan#mounted}. */
    private static ColorPreset savedFrom(FrameState state) {
        return new ColorPreset(PaintPlan.mounted(state));
    }

    @Test
    void savedFromTheMountedPiecesOnly() {
        FrameState state = state(PieceSlot.RIGHT_LEG, PieceSlot.HELMET);
        state.setAppearance(PieceSlot.HELMET, new Appearance(LIME, BLUE, List.of()));
        state.setAppearance(PieceSlot.RIGHT_LEG, new Appearance(BLUE, LIME, List.of()));

        ColorPreset saved = savedFrom(state);
        assertEquals(Map.of(PieceSlot.HELMET, new Colors(LIME, BLUE), PieceSlot.RIGHT_LEG, new Colors(BLUE, LIME)),
                saved.slots());
        assertEquals(ColorPreset.EMPTY, savedFrom(state()), "saved from a bare frame");
    }

    @Test
    void unpaintedIsKeptAsTheTierColour() {
        FrameState state = state(PieceSlot.HELMET, PieceSlot.TORSO);
        state.setAppearance(PieceSlot.TORSO, new Appearance(UNPAINTED, BLUE, List.of()));

        ColorPreset saved = savedFrom(state);
        assertEquals(new Colors(-1, -1), saved.slots().get(PieceSlot.HELMET));
        assertEquals(new Colors(-1, BLUE), saved.slots().get(PieceSlot.TORSO));
    }

    @Test
    void emptyPairIsNotAnAbsentSlot() {
        ColorPreset pair = new ColorPreset(Map.of(PieceSlot.HELMET, TIER_COLOURS));
        assertNotEquals(ColorPreset.EMPTY, pair);
        assertTrue(ColorPreset.EMPTY.slots().isEmpty(), ColorPreset.EMPTY.toString());

        Map<PieceSlot, Colors> painted = Map.of(PieceSlot.HELMET, new Colors(LIME, BLUE));
        assertEquals(Map.of(PieceSlot.HELMET, TIER_COLOURS),
                PaintPlan.preset(FrameBuild.STANDARD, painted, pair, 1).after(), "a pair of tier colours");
        assertEquals(Map.of(), PaintPlan.preset(FrameBuild.STANDARD, painted, ColorPreset.EMPTY, 1).after(),
                "an absent slot");
    }

    @Test
    void copiesItsMap() {
        Map<PieceSlot, Colors> given = new LinkedHashMap<>();
        given.put(PieceSlot.RIGHT_LEG, new Colors(BLUE, UNPAINTED));
        given.put(PieceSlot.HELMET, new Colors(LIME, BLUE));
        ColorPreset preset = new ColorPreset(given);
        given.put(PieceSlot.HELMET, TIER_COLOURS);
        given.remove(PieceSlot.RIGHT_LEG);

        assertEquals(Map.of(PieceSlot.HELMET, new Colors(LIME, BLUE), PieceSlot.RIGHT_LEG,
                new Colors(BLUE, UNPAINTED)), preset.slots());
        assertEquals(List.of(PieceSlot.HELMET, PieceSlot.RIGHT_LEG), List.copyOf(preset.slots().keySet()),
                "slot order");
        assertThrows(UnsupportedOperationException.class,
                () -> preset.slots().put(PieceSlot.TORSO, TIER_COLOURS));
    }

    @Test
    void rejectsColoursOutOfRange() {
        for (int colour : new int[] {-2, 0x1000000, 0xFF3A6EA5}) {
            assertEquals("primary color must be UNPAINTED or in [0, 0xFFFFFF]: " + colour,
                    assertThrows(IllegalArgumentException.class, () -> new ColorPreset(
                            Map.of(PieceSlot.HELMET, new Colors(colour, UNPAINTED)))).getMessage());
            assertEquals("secondary color must be UNPAINTED or in [0, 0xFFFFFF]: " + colour,
                    assertThrows(IllegalArgumentException.class, () -> new ColorPreset(
                            Map.of(PieceSlot.HELMET, new Colors(UNPAINTED, colour)))).getMessage());
        }
        Colors limits = new Colors(0, 0xFFFFFF);
        assertEquals(limits, new ColorPreset(Map.of(PieceSlot.HELMET, limits)).slots().get(PieceSlot.HELMET));

        Map<PieceSlot, Colors> withoutColours = new HashMap<>();
        withoutColours.put(PieceSlot.HELMET, null);
        assertThrows(NullPointerException.class, () -> new ColorPreset(withoutColours));
    }
}
