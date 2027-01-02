package com.toxineren.exoframes.compat.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.compat.SuitSummary;
import com.toxineren.exoframes.compat.SuitSummary.PieceLook;
import com.toxineren.exoframes.compat.client.SuitView.PieceView;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceCondition;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.module.MountedModule;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;
import org.junit.jupiter.api.Test;

/**
 * Vista del renderer ricavata dal riassunto visivo: stati per posizione, colori risolti, corporatura, luci e moduli.
 */
class SuitViewTest {

    /** Colori predefiniti finti, diversi per livello e per regione. */
    private static final ToIntFunction<Tier> PRIMARY = tier -> 0x100000 * tier.level();
    private static final ToIntFunction<Tier> SECONDARY = tier -> 0x000100 * tier.level();

    @Test
    void unpaintedResolvesToTierDefault() {
        SuitSummary summary = new SuitSummary(Map.of(
                PieceSlot.HELMET, new PieceLook(Tier.SCRAP, PieceCondition.INTACT, Appearance.DEFAULT),
                PieceSlot.TORSO, new PieceLook(Tier.ARMORED, PieceCondition.INTACT,
                        new Appearance(0x123456, Appearance.UNPAINTED, List.of())),
                PieceSlot.LEFT_ARM, new PieceLook(Tier.INDUSTRIAL, PieceCondition.INTACT,
                        new Appearance(Appearance.UNPAINTED, 0, List.of()))));

        SuitView view = SuitView.of(summary, PRIMARY, SECONDARY);

        assertEquals(new PieceView(0, 0x100000, 0x000100), view.pieces().get(PieceSlot.HELMET));
        assertEquals(new PieceView(0, 0x123456, 0x000300), view.pieces().get(PieceSlot.TORSO));
        assertEquals(new PieceView(0, 0x200000, 0), view.pieces().get(PieceSlot.LEFT_ARM));
        assertEquals(3, view.pieces().size());
    }

    @Test
    void conditionMapsToState() {
        Map<PieceSlot, PieceLook> pieces = new EnumMap<>(PieceSlot.class);
        pieces.put(PieceSlot.HELMET, new PieceLook(Tier.SCRAP, PieceCondition.INTACT, Appearance.DEFAULT));
        pieces.put(PieceSlot.TORSO, new PieceLook(Tier.SCRAP, PieceCondition.DAMAGED, Appearance.DEFAULT));
        pieces.put(PieceSlot.LEFT_LEG, new PieceLook(Tier.SCRAP, PieceCondition.CRITICAL, Appearance.DEFAULT));
        pieces.put(PieceSlot.RIGHT_LEG, new PieceLook(Tier.SCRAP, PieceCondition.BROKEN, Appearance.DEFAULT));

        SuitView view = SuitView.of(new SuitSummary(pieces), PRIMARY, SECONDARY);

        assertEquals(0, view.pieces().get(PieceSlot.HELMET).state());
        assertEquals(1, view.pieces().get(PieceSlot.TORSO).state());
        assertEquals(2, view.pieces().get(PieceSlot.LEFT_LEG).state());
        assertEquals(3, view.pieces().get(PieceSlot.RIGHT_LEG).state());
        // ogni condizione ha il suo stato, nell'ordine dell'enum
        for (PieceCondition condition : PieceCondition.values()) {
            SuitView single = SuitView.of(new SuitSummary(Map.of(PieceSlot.TORSO,
                    new PieceLook(Tier.SCRAP, condition, Appearance.DEFAULT))), PRIMARY, SECONDARY);
            assertEquals(condition.ordinal(), single.pieces().get(PieceSlot.TORSO).state());
        }
    }

    @Test
    void visualStateFollowsTheCondition() {
        assertEquals(0, SuitView.visualState(PieceCondition.INTACT));
        assertEquals(1, SuitView.visualState(PieceCondition.DAMAGED));
        assertEquals(2, SuitView.visualState(PieceCondition.CRITICAL));
        assertEquals(3, SuitView.visualState(PieceCondition.BROKEN));
        SuitView view = SuitView.of(new SuitSummary(Map.of(PieceSlot.LEFT_ARM,
                new PieceLook(Tier.SCRAP, PieceCondition.CRITICAL, Appearance.DEFAULT))), PRIMARY, SECONDARY);
        assertEquals(2, view.pieces().get(PieceSlot.LEFT_ARM).state());
    }

    @Test
    void bareSummaryGivesEmptyView() {
        SuitView view = SuitView.of(SuitSummary.BARE, PRIMARY, SECONDARY);
        assertTrue(view.pieces().isEmpty());
        assertThrows(UnsupportedOperationException.class,
                () -> view.pieces().put(PieceSlot.HELMET, new PieceView(0, 0, 0)));
    }

    @Test
    void pieceViewKeepsOnlyRgbAndRejectsUnknownState() {
        // colori con bit di alfa (per esempio un predefinito scritto in ARGB): restano solo i 24 bit RGB, mai -1
        assertEquals(new PieceView(1, 0x336699, 0xFFFFFF), new PieceView(1, 0xFF336699, -1));
        SuitView view = SuitView.of(new SuitSummary(Map.of(PieceSlot.HELMET,
                new PieceLook(Tier.SCRAP, PieceCondition.INTACT, Appearance.DEFAULT))),
                tier -> 0x80ABCDEF, tier -> 0xFF000000);
        assertEquals(new PieceView(0, 0xABCDEF, 0), view.pieces().get(PieceSlot.HELMET));

        assertThrows(IllegalArgumentException.class, () -> new PieceView(-1, 0, 0));
        assertThrows(IllegalArgumentException.class, () -> new PieceView(4, 0, 0));
        assertThrows(NullPointerException.class, () -> new SuitView(null));
    }

    /**
     * La vista porta la corporatura del telaio che disegna (design exoframe pesante §2.3): chi la costruisce come oggi
     * ha il telaio di oggi, e {@code withBuild} cambia solo la corporatura.
     */
    @Test
    void viewCarriesTheBuildStandardByDefault() {
        assertEquals(FrameBuild.STANDARD, new SuitView(Map.of()).build());
        SuitView standard = SuitView.of(new SuitSummary(Map.of(PieceSlot.TORSO,
                new PieceLook(Tier.SCRAP, PieceCondition.DAMAGED, Appearance.DEFAULT))), PRIMARY, SECONDARY);
        assertEquals(FrameBuild.STANDARD, standard.build());

        SuitView heavy = standard.withBuild(FrameBuild.HEAVY);

        assertEquals(FrameBuild.HEAVY, heavy.build());
        assertEquals(standard.pieces(), heavy.pieces());
        assertNotEquals(standard, heavy, "the same pieces in another build are another view");
        assertThrows(NullPointerException.class, () -> standard.withBuild(null));
    }

    /**
     * I moduli di ogni pezzo, nel loro ordine e con il segno di quelli che funzionano, e il visore acceso arrivano al
     * disegno com'erano nel riassunto, sul telaio di oggi e sul pesante (design moduli §15.3); uno slot senza pezzo, o
     * con un pezzo senza moduli, non ne ha.
     */
    @Test
    void modulesAndVisorSurviveEveryCopy() {
        List<MountedModule> onTheLeg = List.of(new MountedModule(ModuleType.SHOCKWAVE, false),
                new MountedModule(ModuleType.SERVOS, true));
        Map<PieceSlot, PieceLook> pieces = Map.of(
                PieceSlot.LEFT_LEG, new PieceLook(Tier.SCRAP, PieceCondition.DAMAGED, Appearance.DEFAULT, onTheLeg),
                PieceSlot.TORSO, new PieceLook(Tier.SCRAP, PieceCondition.INTACT, Appearance.DEFAULT));
        SuitView on = SuitView.of(new SuitSummary(pieces, true, true), PRIMARY, SECONDARY);
        SuitView off = SuitView.of(new SuitSummary(pieces), PRIMARY, SECONDARY);

        assertTrue(on.visorOn(), "view of a summary with the visor on");
        assertFalse(off.visorOn(), "view of a summary with the visor off");
        for (FrameBuild build : FrameBuild.values()) {
            SuitView copy = on.withBuild(build);
            assertTrue(copy.visorOn(), "visor on " + build);
            assertFalse(off.withBuild(build).visorOn(), "visor off on " + build);
            assertEquals(onTheLeg, copy.modules(PieceSlot.LEFT_LEG), "modules on " + build);
            assertEquals(List.of(), copy.modules(PieceSlot.TORSO), "a piece without modules on " + build);
            assertEquals(List.of(), copy.modules(PieceSlot.HELMET), "a slot without a piece on " + build);
            assertEquals(Map.of(PieceSlot.LEFT_LEG, onTheLeg), copy.modules(), "slots with modules on " + build);
        }
        assertEquals(List.of(), new SuitView(Map.of()).modules(PieceSlot.LEFT_LEG), "a view made of pieces only");
        assertFalse(new SuitView(Map.of()).visorOn(), "a view made of pieces only");
        assertThrows(UnsupportedOperationException.class, () -> on.modules().remove(PieceSlot.LEFT_LEG));
    }

    /**
     * Ogni tuta nel mondo passa da {@code of} e poi da {@code withBuild}: una copia che rimettesse le luci accese le
     * lascerebbe sempre accese, e lo si vedrebbe solo nel client (design exoframe pesante §12.8).
     */
    @Test
    void lightsSurviveEveryCopy() {
        Map<PieceSlot, PieceLook> pieces = Map.of(PieceSlot.TORSO,
                new PieceLook(Tier.SCRAP, PieceCondition.DAMAGED, Appearance.DEFAULT));
        SuitView lit = SuitView.of(new SuitSummary(pieces), PRIMARY, SECONDARY);
        SuitView unlit = SuitView.of(new SuitSummary(pieces, false, false), PRIMARY, SECONDARY);

        assertTrue(new SuitView(Map.of()).lit(), "a view made of pieces only is lit");
        assertTrue(lit.lit(), "view of a lit summary");
        assertFalse(unlit.lit(), "view of an unlit summary");
        assertEquals(lit.pieces(), unlit.pieces());
        for (FrameBuild build : FrameBuild.values()) {
            assertTrue(lit.withBuild(build).lit(), "lit view on " + build);
            assertFalse(unlit.withBuild(build).lit(), "unlit view on " + build);
        }
    }
}
