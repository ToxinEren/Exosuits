package com.toxineren.exoframes.core.station;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.frame.FrameState;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Le regole della riparazione (design M4 §5.8 e §19.2, scelte 4, 5, 7 e 11 di §19.4): i punti di un'unita' di
 * materiale, arrotondati all'intero piu' vicino, almeno 1 e mai oltre il massimo; solo il Rottame ha un materiale alla
 * stazione; le unita' fino al massimo, per eccesso; i bisogni della scelta e il controllo che dice se "Ripara" e
 * "Tutto" possono agire; i piani di "Ripara" (un'unita' a pezzo) e di "Tutto" (fino al massimo), nell'ordine di
 * {@link PieceSlot} finche' il materiale basta, con i pezzi raggiunti; il pezzo messo peggio del kit e i suoi punti; i
 * conti in {@code long}, che non traboccano vicino a {@code Integer.MAX_VALUE}.
 */
class RepairRuleTest {
    /** La parte di un'unita' della config predefinita ({@code station.repairUnitFraction}). */
    private static final double QUARTER = 0.25;

    private final ExoframesConfig cfg = ExoframesConfig.defaults();

    /** Un pezzo Rottame dello slot con la durata data su 180, il massimo predefinito del Rottame. */
    private static Piece scrap(PieceSlot slot, int durability) {
        return new Piece(slot, Tier.SCRAP, 180, durability);
    }

    /** Uno stato con i pezzi dati, ciascuno nel suo slot. */
    private FrameState state(Piece... pieces) {
        FrameState state = new FrameState(cfg);
        for (Piece piece : pieces) {
            state.mount(piece);
        }
        return state;
    }

    /** Uno stato con i sei pezzi Rottame da 180 alla durata data. */
    private FrameState sixScrap(int durability) {
        FrameState state = new FrameState(cfg);
        for (PieceSlot slot : PieceSlot.values()) {
            state.mount(scrap(slot, durability));
        }
        return state;
    }

    /** I bisogni della scelta nello stato, con la frazione predefinita: come li fa il server. */
    private static List<RepairRule.Need> needs(int selection, FrameState state) {
        return RepairRule.needs(selection, RepairRule.mounted(state, QUARTER));
    }

    /** Il piano deve dare quei punti, nell'ordine di {@link PieceSlot}, con quelle unita' e quei conti. */
    private static void assertPlan(Map<PieceSlot, Integer> points, long units, int reached, int belowMax,
            RepairRule.Plan plan) {
        assertEquals(points, plan.points(), "points of " + plan);
        assertEquals(points.keySet().stream().sorted().toList(), List.copyOf(plan.points().keySet()),
                "slot order of " + plan);
        assertEquals(units, plan.units(), "units of " + plan);
        assertEquals(reached, plan.reached(), "pieces reached by " + plan);
        assertEquals(belowMax, plan.belowMax(), "repairable pieces below the maximum in " + plan);
    }

    @Test
    void unitPointsRoundAQuarterOfTheMaximum() {
        assertEquals(45, RepairRule.unitPoints(180, QUARTER));
        assertEquals(90, RepairRule.unitPoints(360, QUARTER));
        assertEquals(130, RepairRule.unitPoints(520, QUARTER));
        // 162,5 arrotondato all'intero piu' vicino: l'incudine del gioco base troncherebbe a 162
        assertEquals(163, RepairRule.unitPoints(650, QUARTER));
        assertEquals(200, RepairRule.unitPoints(800, QUARTER));
    }

    @Test
    void unitPointsAreAtLeastOneAndAtMostTheMaximum() {
        assertEquals(1, RepairRule.unitPoints(3, QUARTER));
        assertEquals(1, RepairRule.unitPoints(180, 0.001));
        assertEquals(1, RepairRule.unitPoints(180, 0));
        assertEquals(180, RepairRule.unitPoints(180, 1));
        assertThrows(IllegalArgumentException.class, () -> RepairRule.unitPoints(0, QUARTER));
        assertThrows(IllegalArgumentException.class, () -> RepairRule.unitPoints(180, -0.1));
        assertThrows(IllegalArgumentException.class, () -> RepairRule.unitPoints(180, 1.1));
        assertThrows(IllegalArgumentException.class, () -> RepairRule.unitPoints(180, Double.NaN));
    }

    @Test
    void onlyScrapHasAStationMaterial() {
        for (Tier tier : Tier.values()) {
            assertEquals(tier == Tier.SCRAP, RepairRule.hasMaterial(tier), "material of " + tier);
        }
        assertEquals(45, RepairRule.unitPoints(scrap(PieceSlot.HELMET, 0), QUARTER));
        assertEquals(0, RepairRule.unitPoints(new Piece(PieceSlot.HELMET, Tier.INDUSTRIAL, 240, 0), QUARTER));
    }

    @Test
    void unitsToFullRoundUpAndKitPointsStopAtTheMaximum() {
        assertEquals(4, RepairRule.unitsToFull(0, 180, 45));
        assertEquals(3, RepairRule.unitsToFull(45, 180, 45));
        assertEquals(1, RepairRule.unitsToFull(179, 180, 45));
        assertEquals(0, RepairRule.unitsToFull(180, 180, 45));
        assertEquals(0, RepairRule.unitsToFull(0, 180, 0));

        assertEquals(10, RepairRule.kitPoints(scrap(PieceSlot.TORSO, 170), QUARTER));
        // il kit ripara ogni livello: alla stazione l'Industriale non ha materiale, e un'unita' gli darebbe 0
        Piece industrialArm = new Piece(PieceSlot.LEFT_ARM, Tier.INDUSTRIAL, 240, 0);
        assertEquals(60, RepairRule.kitPoints(industrialArm, QUARTER));
        assertEquals(0, RepairRule.unitPoints(industrialArm, QUARTER));
    }

    @Test
    void needsAndCheckFollowTheSelection() {
        FrameState state = state(scrap(PieceSlot.HELMET, 0), new Piece(PieceSlot.LEFT_ARM, Tier.INDUSTRIAL, 240, 100));
        state.insertCell(new EnergyCell(10_000, 5_000));
        Map<PieceSlot, RepairRule.Need> mounted = RepairRule.mounted(state, QUARTER);
        RepairRule.Need helmet = new RepairRule.Need(PieceSlot.HELMET, 0, 180, 45);
        RepairRule.Need arm = new RepairRule.Need(PieceSlot.LEFT_ARM, 100, 240, 0);
        assertEquals(Map.of(PieceSlot.HELMET, helmet, PieceSlot.LEFT_ARM, arm), mounted);

        assertEquals(List.of(helmet), RepairRule.needs(0, mounted));
        assertEquals(List.of(), RepairRule.needs(1, mounted));
        assertEquals(List.of(), RepairRule.needs(StationView.SELECT_CELL, mounted));
        assertEquals(List.of(helmet, arm), RepairRule.needs(StationView.SELECT_ALL, mounted));
        assertThrows(IllegalArgumentException.class, () -> RepairRule.needs(-1, mounted));
        assertThrows(IllegalArgumentException.class, () -> RepairRule.needs(StationView.SELECT_ALL + 1, mounted));

        assertEquals(RepairRule.Check.NO_TARGET, RepairRule.check(needs(1, state), 5));
        assertEquals(RepairRule.Check.NO_TARGET, RepairRule.check(needs(StationView.SELECT_CELL, state), 5));
        FrameState industrialOnly = state(new Piece(PieceSlot.LEFT_ARM, Tier.INDUSTRIAL, 240, 100));
        assertEquals(RepairRule.Check.NO_TARGET, RepairRule.check(needs(StationView.SELECT_ALL, industrialOnly), 5));
        // un pezzo al massimo si guarda prima del materiale
        FrameState full = state(scrap(PieceSlot.HELMET, 180));
        assertEquals(RepairRule.Check.FULL, RepairRule.check(needs(0, full), 0));
        assertEquals(RepairRule.Check.FULL, RepairRule.check(needs(0, full), 5));
        assertEquals(RepairRule.Check.NO_MATERIAL, RepairRule.check(needs(0, state), 0));
        assertEquals(RepairRule.Check.READY, RepairRule.check(needs(0, state), 1));
        assertEquals(RepairRule.Check.READY, RepairRule.check(needs(StationView.SELECT_ALL, state), 1));
        // in creativa il materiale e' Long.MAX_VALUE: mai NO_MATERIAL
        for (int selection = 0; selection <= StationView.SELECT_ALL; selection++) {
            assertNotEquals(RepairRule.Check.NO_MATERIAL, RepairRule.check(needs(selection, state), Long.MAX_VALUE),
                    "selection " + selection);
        }
        assertThrows(IllegalArgumentException.class, () -> RepairRule.check(needs(0, state), -1));
    }

    @Test
    void repairOneGivesOneUnitToTheSelectedPiece() {
        assertPlan(Map.of(PieceSlot.HELMET, 45), 1, 1, 1,
                RepairRule.one(needs(0, state(scrap(PieceSlot.HELMET, 0))), 1));
        assertPlan(Map.of(PieceSlot.HELMET, 45), 1, 1, 1,
                RepairRule.one(needs(0, state(scrap(PieceSlot.HELMET, 0))), 5));
        assertPlan(Map.of(PieceSlot.HELMET, 10), 1, 1, 1,
                RepairRule.one(needs(0, state(scrap(PieceSlot.HELMET, 170))), 1));
    }

    @Test
    void repairOneWithAllSelectedFollowsSlotOrderWhileMaterialLasts() {
        assertPlan(Map.of(PieceSlot.HELMET, 45, PieceSlot.TORSO, 45), 2, 2, 6,
                RepairRule.one(needs(StationView.SELECT_ALL, sixScrap(0)), 2));

        FrameState withIndustrial = sixScrap(0);
        withIndustrial.mount(new Piece(PieceSlot.LEFT_ARM, Tier.INDUSTRIAL, 240, 0));
        assertPlan(Map.of(PieceSlot.HELMET, 45, PieceSlot.TORSO, 45, PieceSlot.RIGHT_ARM, 45), 3, 3, 5,
                RepairRule.one(needs(StationView.SELECT_ALL, withIndustrial), 3));

        FrameState torsoFull = sixScrap(0);
        torsoFull.mount(scrap(PieceSlot.TORSO, 180));
        assertPlan(Map.of(PieceSlot.HELMET, 45, PieceSlot.LEFT_ARM, 45), 2, 2, 5,
                RepairRule.one(needs(StationView.SELECT_ALL, torsoFull), 2));
    }

    @Test
    void repairAllGoesToTheMaximumByExcess() {
        assertPlan(Map.of(PieceSlot.HELMET, 180), 4, 1, 1,
                RepairRule.all(needs(0, state(scrap(PieceSlot.HELMET, 0))), 5));
        assertPlan(Map.of(PieceSlot.HELMET, 10), 1, 1, 1,
                RepairRule.all(needs(0, state(scrap(PieceSlot.HELMET, 170))), 5));
        // 163 punti a unita': tre ne danno 489, la quarta porta oltre i 650 e costa intera
        assertPlan(Map.of(PieceSlot.HELMET, 650), 4, 1, 1,
                RepairRule.all(needs(0, state(new Piece(PieceSlot.HELMET, Tier.SCRAP, 650, 0))), Long.MAX_VALUE));
    }

    @Test
    void repairAllStopsWhenTheMaterialRunsOut() {
        assertPlan(Map.of(PieceSlot.HELMET, 90), 2, 1, 1,
                RepairRule.all(needs(0, state(scrap(PieceSlot.HELMET, 0))), 2));
        assertPlan(Map.of(PieceSlot.HELMET, 180, PieceSlot.TORSO, 45), 5, 2, 6,
                RepairRule.all(needs(StationView.SELECT_ALL, sixScrap(0)), 5));
    }

    @Test
    void reachedCountsOnlyRepairablePiecesBelowTheMaximum() {
        List<RepairRule.Need> full = needs(StationView.SELECT_ALL, sixScrap(180));
        for (long available : new long[] {0, 5, Long.MAX_VALUE}) {
            assertPlan(Map.of(), 0, 0, 0, RepairRule.one(full, available));
            assertPlan(Map.of(), 0, 0, 0, RepairRule.all(full, available));
        }

        // un Industriale rotto non e' riparabile alla stazione: non conta fra i pezzi sotto il massimo
        FrameState brokenIndustrial = sixScrap(180);
        brokenIndustrial.mount(new Piece(PieceSlot.LEFT_ARM, Tier.INDUSTRIAL, 240, 0));
        assertPlan(Map.of(), 0, 0, 0, RepairRule.one(needs(StationView.SELECT_ALL, brokenIndustrial), 5));
        assertPlan(Map.of(), 0, 0, 0, RepairRule.all(needs(StationView.SELECT_ALL, brokenIndustrial), 5));
        brokenIndustrial.mount(scrap(PieceSlot.LEFT_LEG, 0));
        assertPlan(Map.of(PieceSlot.LEFT_LEG, 45), 1, 1, 1,
                RepairRule.one(needs(StationView.SELECT_ALL, brokenIndustrial), 5));
        assertPlan(Map.of(PieceSlot.LEFT_LEG, 180), 4, 1, 1,
                RepairRule.all(needs(StationView.SELECT_ALL, brokenIndustrial), 5));
    }

    @Test
    void worstPieceIsTheLowestShareWithTiesInSlotOrder() {
        FrameState spread = state(scrap(PieceSlot.HELMET, 90), new Piece(PieceSlot.TORSO, Tier.SCRAP, 360, 100),
                scrap(PieceSlot.LEFT_ARM, 60));
        assertEquals(Optional.of(PieceSlot.TORSO), RepairRule.worst(spread.pieces()));

        // un quarto tutti e due: vince il primo nell'ordine di PieceSlot
        FrameState tie = state(scrap(PieceSlot.HELMET, 45), new Piece(PieceSlot.TORSO, Tier.SCRAP, 360, 90));
        assertEquals(Optional.of(PieceSlot.HELMET), RepairRule.worst(tie.pieces()));

        // i pezzi al massimo non si guardano
        FrameState oneBelow = state(scrap(PieceSlot.HELMET, 180), new Piece(PieceSlot.TORSO, Tier.SCRAP, 360, 359));
        assertEquals(Optional.of(PieceSlot.TORSO), RepairRule.worst(oneBelow.pieces()));
        assertEquals(Optional.empty(), RepairRule.worst(sixScrap(180).pieces()));
        assertEquals(Optional.empty(), RepairRule.worst(Map.of()));
    }

    @Test
    void brokenPieceAlwaysComesFirst() {
        FrameState nearlyBroken = state(new Piece(PieceSlot.HELMET, Tier.SCRAP, 1000, 1), scrap(PieceSlot.TORSO, 0));
        assertEquals(Optional.of(PieceSlot.TORSO), RepairRule.worst(nearlyBroken.pieces()));
        FrameState bothBroken = state(scrap(PieceSlot.HELMET, 0), scrap(PieceSlot.TORSO, 0));
        assertEquals(Optional.of(PieceSlot.HELMET), RepairRule.worst(bothBroken.pieces()));
    }

    @Test
    void largeDurabilitiesDoNotOverflow() {
        int max = Integer.MAX_VALUE;
        // premessa: in double le due quote sono lo stesso numero, quindi solo i prodotti in long vedono il torso peggio
        assertEquals((double) (max - 2) / max, (double) (max - 3) / (max - 1));
        FrameState close = state(new Piece(PieceSlot.HELMET, Tier.SCRAP, max, max - 2),
                new Piece(PieceSlot.TORSO, Tier.SCRAP, max - 1, max - 3));
        assertEquals(Optional.of(PieceSlot.TORSO), RepairRule.worst(close.pieces()));

        double tiny = 1e-9;
        assertEquals(2, RepairRule.unitPoints(max, tiny));
        FrameState huge = new FrameState(cfg);
        for (PieceSlot slot : PieceSlot.values()) {
            huge.mount(new Piece(slot, Tier.SCRAP, max, 0));
        }
        RepairRule.Plan plan = RepairRule.all(RepairRule.needs(StationView.SELECT_ALL, RepairRule.mounted(huge, tiny)),
                Long.MAX_VALUE);
        assertEquals(6L * 1_073_741_824L, plan.units());
        for (PieceSlot slot : PieceSlot.values()) {
            assertEquals(Integer.valueOf(max), plan.points().get(slot), "points of " + slot);
        }
        assertTrue(plan.reached() == 6 && plan.belowMax() == 6, "pieces in " + plan);

        assertEquals(536_870_912, RepairRule.kitPoints(new Piece(PieceSlot.HELMET, Tier.SCRAP, max, 0), QUARTER));
    }
}
