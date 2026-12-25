package com.toxineren.exoframes.core.station;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.Decal;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.station.PaintPlan.Check;
import com.toxineren.exoframes.core.station.PaintPlan.Cost;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * Il piano della vernice e dei preset (design M4 §21.3): quali regioni cambiano e in che colore, quante tinte di ognuna
 * servono e se si puo'. Si paga solo cio' che cambia davvero, tutto o niente; il colore del livello e' gratis; una
 * regione che su quella corporatura non c'e' non si tocca; un colore che nessuna tinta fa ferma il clic solo dove
 * cambierebbe qualcosa. Le tinte delle prove sono il lime e il blu.
 */
class PaintPlanTest {
    /** Il colore del livello. */
    private static final int UNPAINTED = Appearance.UNPAINTED;
    private static final int LIME_DYE = 5;
    private static final int LIME = DyePalette.rgb(LIME_DYE);
    private static final int BLUE_DYE = 11;
    private static final int BLUE = DyePalette.rgb(BLUE_DYE);
    /** Un colore che nessuna tinta fa. */
    private static final int NO_DYE = 0x3A6EA5;

    /** Un pezzo mai dipinto. */
    private static final Colors TIER_COLOURS = new Colors(UNPAINTED, UNPAINTED);
    /** Una pila di ogni tinta. */
    private static final List<Integer> PLENTY = Collections.nCopies(16, 64);

    private static final int HELMET = StationView.selectionOf(PieceSlot.HELMET);
    private static final int ALL = StationView.SELECT_ALL;

    /** I sei pezzi, tutti con quei due colori; la mappa si puo' cambiare. */
    private static Map<PieceSlot, Colors> six(Colors each) {
        Map<PieceSlot, Colors> six = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            six.put(slot, each);
        }
        return six;
    }

    /** I conti delle sedici tinte: quelli dati, a coppie tinta e quante, e zero di tutte le altre. */
    private static List<Integer> have(int... dyesAndCounts) {
        List<Integer> have = new ArrayList<>(Collections.nCopies(16, 0));
        for (int i = 0; i < dyesAndCounts.length; i += 2) {
            have.set(dyesAndCounts[i], dyesAndCounts[i + 1]);
        }
        return have;
    }

    /** Il piano deve cambiare quegli slot, nell'ordine di {@link PieceSlot}, e costare quelle tinte. */
    private static void assertPlan(Map<PieceSlot, Colors> after, List<Cost> costs, PaintPlan plan) {
        assertEquals(after, plan.after(), "slots that change in " + plan);
        assertEquals(after.keySet().stream().sorted().toList(), List.copyOf(plan.after().keySet()),
                "slot order of " + plan);
        assertEquals(costs, plan.costs(), "costs of " + plan);
    }

    /** Il piano non deve cambiare nulla ne' costare nulla, con o senza tinte e anche in creativa. */
    private static void assertNothing(PaintPlan plan) {
        assertPlan(Map.of(), List.of(), plan);
        assertFalse(plan.notADye(), plan.toString());
        assertEquals(Check.NOTHING, plan.check(have(), false));
        assertEquals(Check.NOTHING, plan.check(PLENTY, false));
        assertEquals(Check.NOTHING, plan.check(have(), true));
    }

    @Test
    void oneRegionOfOnePieceCostsOneDye() {
        Map<PieceSlot, Colors> mounted =
                Map.of(PieceSlot.HELMET, new Colors(BLUE, BLUE), PieceSlot.TORSO, TIER_COLOURS);
        PaintPlan primary =
                PaintPlan.paint(FrameBuild.STANDARD, mounted, HELMET, PaintRegion.PRIMARY, LIME, 1);
        assertPlan(Map.of(PieceSlot.HELMET, new Colors(LIME, BLUE)), List.of(new Cost(LIME_DYE, 1)), primary);
        assertFalse(primary.notADye());
        assertEquals(Check.READY, primary.check(have(LIME_DYE, 1), false));

        PaintPlan secondary = PaintPlan.paint(FrameBuild.STANDARD, mounted,
                StationView.selectionOf(PieceSlot.TORSO), PaintRegion.SECONDARY, LIME, 1);
        assertPlan(Map.of(PieceSlot.TORSO, new Colors(UNPAINTED, LIME)), List.of(new Cost(LIME_DYE, 1)), secondary);
    }

    @Test
    void allPiecesPayOnlyTheRegionsThatChange() {
        Map<PieceSlot, Colors> mounted = six(new Colors(UNPAINTED, BLUE));
        mounted.put(PieceSlot.TORSO, new Colors(LIME, BLUE));
        mounted.put(PieceSlot.RIGHT_ARM, new Colors(LIME, UNPAINTED));

        PaintPlan plan = PaintPlan.paint(FrameBuild.STANDARD, mounted, ALL, PaintRegion.PRIMARY, LIME, 1);
        Colors painted = new Colors(LIME, BLUE);
        assertPlan(Map.of(PieceSlot.HELMET, painted, PieceSlot.LEFT_ARM, painted, PieceSlot.LEFT_LEG, painted,
                PieceSlot.RIGHT_LEG, painted), List.of(new Cost(LIME_DYE, 4)), plan);
        assertEquals(Check.READY, plan.check(have(LIME_DYE, 4), false));
    }

    @Test
    void sameColourIsNothing() {
        assertNothing(PaintPlan.paint(FrameBuild.STANDARD, Map.of(PieceSlot.HELMET, new Colors(LIME, BLUE)), HELMET,
                PaintRegion.PRIMARY, LIME, 1));
        assertNothing(PaintPlan.paint(FrameBuild.HEAVY, six(new Colors(BLUE, LIME)), ALL, PaintRegion.SECONDARY,
                LIME, 1));
        assertNothing(PaintPlan.paint(FrameBuild.STANDARD, six(new Colors(UNPAINTED, LIME)), ALL,
                PaintRegion.PRIMARY, UNPAINTED, 1));
    }

    /** Il risultato e' "non dipinto", mai il colore del livello scritto in RGB. */
    @Test
    void tierColourIsFree() {
        PaintPlan plan = PaintPlan.paint(FrameBuild.STANDARD, Map.of(PieceSlot.HELMET, new Colors(LIME, BLUE)),
                HELMET, PaintRegion.PRIMARY, UNPAINTED, 1);
        assertPlan(Map.of(PieceSlot.HELMET, new Colors(-1, BLUE)), List.of(), plan);
        assertFalse(plan.notADye());
        assertEquals(Check.READY, plan.check(have(), false));
    }

    @Test
    void legsSecondaryFollowsTheBuild() {
        for (PieceSlot leg : List.of(PieceSlot.LEFT_LEG, PieceSlot.RIGHT_LEG)) {
            Map<PieceSlot, Colors> mounted = Map.of(leg, new Colors(LIME, UNPAINTED));
            int selection = StationView.selectionOf(leg);
            assertNothing(PaintPlan.paint(FrameBuild.STANDARD, mounted, selection, PaintRegion.SECONDARY, BLUE, 1));
            assertPlan(Map.of(leg, new Colors(LIME, BLUE)), List.of(new Cost(BLUE_DYE, 1)),
                    PaintPlan.paint(FrameBuild.HEAVY, mounted, selection, PaintRegion.SECONDARY, BLUE, 1));

            // il secondario preso sul pesante, montato sul telaio di oggi: nessuna azione lo tocca
            Map<PieceSlot, Colors> fromTheHeavy = Map.of(leg, new Colors(LIME, BLUE));
            assertNothing(PaintPlan.paint(FrameBuild.STANDARD, fromTheHeavy, selection, PaintRegion.SECONDARY,
                    UNPAINTED, 1));
            assertPlan(Map.of(leg, new Colors(BLUE, BLUE)), List.of(new Cost(BLUE_DYE, 1)),
                    PaintPlan.paint(FrameBuild.STANDARD, fromTheHeavy, selection, PaintRegion.PRIMARY, BLUE, 1));
        }

        Colors painted = new Colors(UNPAINTED, BLUE);
        assertPlan(Map.of(PieceSlot.HELMET, painted, PieceSlot.TORSO, painted, PieceSlot.LEFT_ARM, painted,
                PieceSlot.RIGHT_ARM, painted), List.of(new Cost(BLUE_DYE, 4)),
                PaintPlan.paint(FrameBuild.STANDARD, six(TIER_COLOURS), ALL, PaintRegion.SECONDARY, BLUE, 1));
        assertPlan(six(painted), List.of(new Cost(BLUE_DYE, 6)),
                PaintPlan.paint(FrameBuild.HEAVY, six(TIER_COLOURS), ALL, PaintRegion.SECONDARY, BLUE, 1));
    }

    /** Da 0, gratis per tutti, a 64, il massimo della config: 384 tinte con "All", 640 e 768 con un preset. */
    @Test
    void costScalesWithTheConfig() {
        PaintPlan free = PaintPlan.paint(FrameBuild.STANDARD, six(TIER_COLOURS), ALL, PaintRegion.PRIMARY, LIME, 0);
        assertPlan(six(new Colors(LIME, UNPAINTED)), List.of(), free);
        assertEquals(Check.READY, free.check(have(), false));
        ColorPreset allLime = new ColorPreset(six(new Colors(LIME, LIME)));
        PaintPlan freePreset = PaintPlan.preset(FrameBuild.HEAVY, six(TIER_COLOURS), allLime, 0);
        assertPlan(six(new Colors(LIME, LIME)), List.of(), freePreset);
        assertEquals(Check.READY, freePreset.check(have(), false));

        assertEquals(List.of(new Cost(LIME_DYE, 384)), PaintPlan.paint(FrameBuild.STANDARD, six(TIER_COLOURS), ALL,
                PaintRegion.PRIMARY, LIME, 64).costs());
        assertEquals(List.of(new Cost(LIME_DYE, 640)),
                PaintPlan.preset(FrameBuild.STANDARD, six(TIER_COLOURS), allLime, 64).costs());
        assertEquals(List.of(new Cost(LIME_DYE, 768)),
                PaintPlan.preset(FrameBuild.HEAVY, six(TIER_COLOURS), allLime, 64).costs());

        assertThrows(IllegalArgumentException.class, () -> PaintPlan.paint(FrameBuild.STANDARD, Map.of(), ALL,
                PaintRegion.PRIMARY, LIME, -1));
        assertThrows(IllegalArgumentException.class, () -> PaintPlan.preset(FrameBuild.STANDARD, Map.of(),
                ColorPreset.EMPTY, -1));
        // un costo che non sta in un int lancia, invece di diventare un altro numero
        assertThrows(ArithmeticException.class, () -> PaintPlan.paint(FrameBuild.STANDARD, six(TIER_COLOURS), ALL,
                PaintRegion.PRIMARY, LIME, Integer.MAX_VALUE));
    }

    /** Tutto o niente: cinque tinte su sei non ne dipingono cinque, e cio' che manca e' il conto di tutto il clic. */
    @Test
    void missingDyesStopEverything() {
        PaintPlan plan = PaintPlan.paint(FrameBuild.STANDARD, six(TIER_COLOURS), ALL, PaintRegion.PRIMARY, LIME, 1);
        List<Integer> oneShort = have(LIME_DYE, 5, BLUE_DYE, 64);
        assertEquals(Check.MISSING, plan.check(oneShort, false));
        assertEquals(Optional.of(new Cost(LIME_DYE, 6)), plan.firstMissing(oneShort));

        List<Integer> enough = have(LIME_DYE, 6);
        assertEquals(Check.READY, plan.check(enough, false));
        assertEquals(Optional.empty(), plan.firstMissing(enough));
    }

    @Test
    void creativeNeverMisses() {
        PaintPlan plan = PaintPlan.paint(FrameBuild.HEAVY, six(TIER_COLOURS), ALL, PaintRegion.SECONDARY, BLUE, 64);
        assertEquals(Check.MISSING, plan.check(have(), false));
        assertEquals(Check.READY, plan.check(have(), true));
    }

    @Test
    void emptySlotCellAndNoPiecesAreNothing() {
        Map<PieceSlot, Colors> torsoOnly = Map.of(PieceSlot.TORSO, TIER_COLOURS);
        assertNothing(PaintPlan.paint(FrameBuild.STANDARD, torsoOnly, HELMET, PaintRegion.PRIMARY, LIME, 1));
        assertNothing(PaintPlan.paint(FrameBuild.STANDARD, six(TIER_COLOURS), StationView.SELECT_CELL,
                PaintRegion.PRIMARY, LIME, 1));
        assertNothing(PaintPlan.paint(FrameBuild.STANDARD, Map.of(), ALL, PaintRegion.PRIMARY, LIME, 1));

        // una scelta o un colore che non esistono non sono "nulla": lanciano anche senza pezzi
        for (int selection : new int[] {-1, 8}) {
            assertThrows(IllegalArgumentException.class, () -> PaintPlan.paint(FrameBuild.STANDARD, Map.of(),
                    selection, PaintRegion.PRIMARY, LIME, 1));
        }
        assertThrows(IllegalArgumentException.class, () -> PaintPlan.paint(FrameBuild.STANDARD, Map.of(), ALL,
                PaintRegion.PRIMARY, 0x1000000, 1));
    }

    /** Il piano riportato sullo stato, come fa il server: un pezzo rotto si dipinge, le decalcomanie restano. */
    @Test
    void decalsAndTheOtherRegionStay() {
        FrameState state = new FrameState(ExoframesConfig.defaults(), FrameBuild.HEAVY);
        state.mount(new Piece(PieceSlot.LEFT_LEG, Tier.SCRAP, 180, 0));
        state.mount(new Piece(PieceSlot.TORSO, Tier.SCRAP, 180, 180));
        List<Decal> decals = List.of(new Decal("minecraft:creeper", "black"));
        state.setAppearance(PieceSlot.TORSO, new Appearance(UNPAINTED, BLUE, decals));

        Map<PieceSlot, Colors> mounted = PaintPlan.mounted(state);
        assertEquals(Map.of(PieceSlot.TORSO, new Colors(UNPAINTED, BLUE), PieceSlot.LEFT_LEG, TIER_COLOURS), mounted);
        PaintPlan plan = PaintPlan.paint(state.build(), mounted, ALL, PaintRegion.PRIMARY, LIME, 1);
        plan.after().forEach((slot, colours) -> state.setAppearance(slot, colours.over(state.appearance(slot))));

        assertEquals(new Appearance(LIME, BLUE, decals), state.appearance(PieceSlot.TORSO));
        assertEquals(new Appearance(LIME, UNPAINTED, List.of()), state.appearance(PieceSlot.LEFT_LEG));
        assertEquals(new Colors(UNPAINTED, BLUE), mounted.get(PieceSlot.TORSO), "the colours read before painting");
    }

    @Test
    void onlySlotsWithAPairAndAPieceChange() {
        ColorPreset preset = new ColorPreset(
                Map.of(PieceSlot.HELMET, new Colors(LIME, BLUE), PieceSlot.TORSO, new Colors(LIME, LIME)));
        Map<PieceSlot, Colors> mounted =
                Map.of(PieceSlot.HELMET, TIER_COLOURS, PieceSlot.LEFT_ARM, new Colors(BLUE, BLUE));
        assertPlan(Map.of(PieceSlot.HELMET, new Colors(LIME, BLUE)),
                List.of(new Cost(LIME_DYE, 1), new Cost(BLUE_DYE, 1)),
                PaintPlan.preset(FrameBuild.STANDARD, mounted, preset, 1));
    }

    /** Il blu si incontra per primo, il lime viene prima nella tavolozza; di ognuno una voce sola. */
    @Test
    void costsAreCountedPerDyeInPaletteOrder() {
        ColorPreset preset = new ColorPreset(Map.of(PieceSlot.HELMET, new Colors(BLUE, LIME),
                PieceSlot.TORSO, new Colors(LIME, BLUE), PieceSlot.RIGHT_LEG, new Colors(BLUE, UNPAINTED)));
        PaintPlan plan = PaintPlan.preset(FrameBuild.STANDARD, six(TIER_COLOURS), preset, 2);
        assertEquals(List.of(new Cost(LIME_DYE, 4), new Cost(BLUE_DYE, 6)), plan.costs());

        assertThrows(IllegalArgumentException.class, () -> new Cost(-1, 1));
        assertThrows(IllegalArgumentException.class, () -> new Cost(16, 1));
        assertThrows(IllegalArgumentException.class, () -> new Cost(LIME_DYE, 0));
        for (int second : new int[] {LIME_DYE, LIME_DYE - 1}) {
            assertThrows(IllegalArgumentException.class, () -> new PaintPlan(Map.of(),
                    List.of(new Cost(LIME_DYE, 1), new Cost(second, 1)), false), "dye " + second + " after lime");
        }
    }

    @Test
    void tierColourInsideAPresetIsFree() {
        ColorPreset preset = new ColorPreset(
                Map.of(PieceSlot.HELMET, new Colors(UNPAINTED, LIME), PieceSlot.TORSO, TIER_COLOURS));
        PaintPlan plan = PaintPlan.preset(FrameBuild.STANDARD, six(new Colors(BLUE, BLUE)), preset, 1);
        assertPlan(Map.of(PieceSlot.HELMET, new Colors(UNPAINTED, LIME), PieceSlot.TORSO, TIER_COLOURS),
                List.of(new Cost(LIME_DYE, 1)), plan);
        assertFalse(plan.notADye());
        assertEquals(Check.READY, plan.check(have(LIME_DYE, 1), false));
    }

    @Test
    void colourNoDyeMakesRefusesOnlyWhereItWouldChange() {
        ColorPreset preset = new ColorPreset(Map.of(PieceSlot.HELMET, new Colors(NO_DYE, LIME)));
        Map<PieceSlot, Colors> neverPainted = Map.of(PieceSlot.HELMET, TIER_COLOURS);
        PaintPlan plan = PaintPlan.preset(FrameBuild.STANDARD, neverPainted, preset, 1);
        assertPlan(Map.of(PieceSlot.HELMET, new Colors(NO_DYE, LIME)), List.of(new Cost(LIME_DYE, 1)), plan);
        assertTrue(plan.notADye());
        // si dice prima delle tinte che mancano, e vale anche con il costo a 0; in creativa si applica
        assertEquals(Check.NOT_A_DYE, plan.check(have(), false));
        assertEquals(Check.NOT_A_DYE, plan.check(PLENTY, false));
        assertEquals(Check.NOT_A_DYE,
                PaintPlan.preset(FrameBuild.STANDARD, neverPainted, preset, 0).check(PLENTY, false));
        assertEquals(Check.READY, plan.check(have(), true));

        // la regione ce l'ha gia': il resto del preset si applica
        PaintPlan alreadyThere = PaintPlan.preset(FrameBuild.STANDARD,
                Map.of(PieceSlot.HELMET, new Colors(NO_DYE, UNPAINTED)), preset, 1);
        assertPlan(Map.of(PieceSlot.HELMET, new Colors(NO_DYE, LIME)), List.of(new Cost(LIME_DYE, 1)), alreadyThere);
        assertFalse(alreadyThere.notADye());
        assertEquals(Check.READY, alreadyThere.check(have(LIME_DYE, 1), false));

        // il secondario di una gamba: sul telaio di oggi quella regione non c'e', sul pesante si'
        ColorPreset leg = new ColorPreset(Map.of(PieceSlot.LEFT_LEG, new Colors(LIME, NO_DYE)));
        Map<PieceSlot, Colors> bareLeg = Map.of(PieceSlot.LEFT_LEG, TIER_COLOURS);
        assertFalse(PaintPlan.preset(FrameBuild.STANDARD, bareLeg, leg, 1).notADye());
        assertTrue(PaintPlan.preset(FrameBuild.HEAVY, bareLeg, leg, 1).notADye());
    }

    @Test
    void firstMissingFollowsThePalette() {
        ColorPreset preset = new ColorPreset(
                Map.of(PieceSlot.HELMET, new Colors(BLUE, LIME), PieceSlot.TORSO, new Colors(BLUE, LIME)));
        PaintPlan plan = PaintPlan.preset(FrameBuild.STANDARD, six(TIER_COLOURS), preset, 1);
        Cost lime = new Cost(LIME_DYE, 2);
        Cost blue = new Cost(BLUE_DYE, 2);
        assertEquals(Optional.of(lime), plan.firstMissing(have()));
        assertEquals(Optional.of(lime), plan.firstMissing(have(LIME_DYE, 1, BLUE_DYE, 1)));
        assertEquals(Optional.of(blue), plan.firstMissing(have(LIME_DYE, 2, BLUE_DYE, 1)));
        assertEquals(Optional.empty(), plan.firstMissing(have(LIME_DYE, 2, BLUE_DYE, 2)));

        // i conti sono sempre sedici, uno per tinta, anche dove non si guardano
        assertThrows(IllegalArgumentException.class, () -> plan.firstMissing(Collections.nCopies(15, 64)));
        assertThrows(IllegalArgumentException.class, () -> plan.check(List.of(), true));
        assertThrows(IllegalArgumentException.class, () -> plan.check(have(BLUE_DYE, -1), false));
    }

    /** I due colori di un pezzo scambiati: un cambio solo, con tutti e due, e due tinte. */
    @Test
    void bothRegionsOfAPieceChangeTogether() {
        ColorPreset preset = new ColorPreset(Map.of(PieceSlot.TORSO, new Colors(LIME, BLUE)));
        PaintPlan plan = PaintPlan.preset(FrameBuild.STANDARD, Map.of(PieceSlot.TORSO, new Colors(BLUE, LIME)),
                preset, 1);
        assertPlan(Map.of(PieceSlot.TORSO, new Colors(LIME, BLUE)),
                List.of(new Cost(LIME_DYE, 1), new Cost(BLUE_DYE, 1)), plan);
        assertThrows(UnsupportedOperationException.class, () -> plan.after().clear());
        assertThrows(UnsupportedOperationException.class, () -> plan.costs().clear());
    }

    @Test
    void emptyPresetIsNothing() {
        assertNothing(PaintPlan.preset(FrameBuild.HEAVY, six(new Colors(LIME, BLUE)), ColorPreset.EMPTY, 1));
    }

    /**
     * Fra i due telai (design M4 §21.5, punto 4). Un preset del telaio di oggi riporta il secondario delle gambe del
     * pesante al colore del livello, gratis; uno del pesante, sul telaio di oggi, quel secondario non lo tocca.
     */
    @Test
    void presetOfTodaysFrameOnAHeavy() {
        Map<PieceSlot, Colors> today = six(new Colors(LIME, BLUE));
        today.put(PieceSlot.LEFT_LEG, new Colors(LIME, UNPAINTED));
        today.put(PieceSlot.RIGHT_LEG, new Colors(LIME, UNPAINTED));
        Map<PieceSlot, Colors> heavy = six(new Colors(LIME, BLUE));

        PaintPlan ontoTheHeavy = PaintPlan.preset(FrameBuild.HEAVY, heavy, new ColorPreset(today), 1);
        assertPlan(Map.of(PieceSlot.LEFT_LEG, new Colors(LIME, UNPAINTED), PieceSlot.RIGHT_LEG,
                new Colors(LIME, UNPAINTED)), List.of(), ontoTheHeavy);
        assertEquals(Check.READY, ontoTheHeavy.check(have(), false));

        ColorPreset fromTheHeavy = new ColorPreset(heavy);
        assertNothing(PaintPlan.preset(FrameBuild.STANDARD, today, fromTheHeavy, 1));
        // se della gamba cambia il primario, il secondario che porta resta il suo
        assertPlan(Map.of(PieceSlot.LEFT_LEG, new Colors(LIME, LIME)), List.of(new Cost(LIME_DYE, 1)),
                PaintPlan.preset(FrameBuild.STANDARD, Map.of(PieceSlot.LEFT_LEG, new Colors(BLUE, LIME)),
                        fromTheHeavy, 1));
    }
}
