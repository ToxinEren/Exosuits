package com.toxineren.exoframes.core.station;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.Piece;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.config.ExoframesConfig;
import com.toxineren.exoframes.core.energy.EnergyCell;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.frame.FrameRules;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.module.ModuleSlots;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.module.MountedModule;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.Test;

/**
 * La vista del telaio che la stazione manda al client (design M4 §5.5): fatta dallo stato del record, con i pezzi, la
 * cella, le bandierine e la scelta; un valore incoerente si rifiuta, e una vista fatta non cambia piu'. La risposta
 * dell'ultimo pulsante (design M4 §19.3): il numero, la chiave e al piu' due argomenti, testi ASCII entro il tetto,
 * assente nella vista di {@code of} e copiata dalla predizione della scelta. I dati della riparazione (design M4
 * §19.4): i punti di un'unita' per pezzo, l'id del materiale e il suo conto, e i bisogni della scelta. La corporatura
 * del telaio (design exoframe pesante §2.4), che la scelta e la risposta tengono. I dati della vernice (design M4
 * §21.7): i colori dei pezzi, le tinte del giocatore, i due costi e i tre preset, copiati e uguali se fatti da dati
 * uguali. I posti e i moduli di ogni pezzo, e quanto il giocatore ha dei materiali con cui si costruisce (design moduli
 * §7.4).
 */
class StationViewTest {
    /** La chiave della risposta di "Ripara" senza materiale, con i suoi due argomenti (design M4 §19.3). */
    private static final String MISSING = "message.redstone_exoframes.station.missing";

    private final ExoframesConfig cfg = ExoframesConfig.defaults();

    private Piece fresh(PieceSlot slot) {
        return Piece.fresh(slot, Tier.SCRAP, cfg.tiers);
    }

    /** Uno stato con i soli pezzi Rottame nuovi degli slot dati. */
    private FrameState mounted(PieceSlot... slots) {
        FrameState state = new FrameState(cfg);
        for (PieceSlot slot : slots) {
            state.mount(fresh(slot));
        }
        return state;
    }

    /** L'elmo consumato e dipinto del primo caso, il torso nuovo, la cella e le due bandierine dello stato. */
    private FrameState paintedHelmetAndTorso() {
        FrameState state = new FrameState(cfg);
        state.mount(new Piece(PieceSlot.HELMET, Tier.SCRAP, 180, 60));
        state.setAppearance(PieceSlot.HELMET, new Appearance(0x3A6EA5, Appearance.UNPAINTED, List.of()));
        state.mount(fresh(PieceSlot.TORSO));
        state.insertCell(new EnergyCell(10_000, 7_420));
        state.setUnlocked(true);
        state.setReinforced(true);
        return state;
    }

    /**
     * I dati della vernice di un giocatore, rifatti da capo a ogni chiamata: sedici conti tutti diversi, due costi
     * diversi, due preset di uno slot solo con in mezzo quello vuoto, e la sola lettura.
     */
    private static StationView.PaintInfo paint() {
        List<Integer> dyes = new ArrayList<>();
        for (int dye = 0; dye < DyePalette.DYES; dye++) {
            dyes.add(dye);
        }
        return new StationView.PaintInfo(dyes, 1, 2, List.of(
                new ColorPreset(Map.of(PieceSlot.HELMET, new Colors(0x3A6EA5, Appearance.UNPAINTED))),
                ColorPreset.EMPTY,
                new ColorPreset(Map.of(PieceSlot.LEFT_LEG, new Colors(Appearance.UNPAINTED, 0x123456)))), true);
    }

    @Test
    void ofCopiesPiecesCellAndFlags() {
        StationView view = StationView.of(paintedHelmetAndTorso(), true, false, 0, true, false);

        assertEquals(Map.of(
                PieceSlot.HELMET, new StationView.PieceInfo(Tier.SCRAP, 60, 180, 0x3A6EA5, Appearance.UNPAINTED),
                PieceSlot.TORSO, new StationView.PieceInfo(Tier.SCRAP, 180, 180, Appearance.UNPAINTED,
                        Appearance.UNPAINTED)), view.pieces());
        assertEquals(Optional.of(new StationView.CellInfo(7_420, 10_000)), view.cell());
        assertTrue(view.unlocked());
        assertTrue(view.reinforced());
        assertTrue(view.canToggleLock());
        assertFalse(view.ownerOnly());
        assertEquals(0, view.selection());
        assertTrue(view.hasStowed());
        assertFalse(view.free());

        StationView other = StationView.of(mounted(PieceSlot.TORSO), false, true, 1, false, true);
        assertEquals(Optional.empty(), other.cell());
        assertFalse(other.unlocked());
        assertFalse(other.reinforced());
        assertFalse(other.canToggleLock());
        assertTrue(other.ownerOnly());
        assertEquals(1, other.selection());
        assertFalse(other.hasStowed());
        assertTrue(other.free());
    }

    @Test
    void unpaintedColoursStayUnpainted() {
        FrameState state = mounted(PieceSlot.LEFT_LEG, PieceSlot.RIGHT_ARM);
        state.setAppearance(PieceSlot.RIGHT_ARM, new Appearance(Appearance.UNPAINTED, 0x000000, List.of()));
        StationView view = StationView.of(state, false, true, 2, false, false);

        StationView.PieceInfo leg = view.pieces().get(PieceSlot.LEFT_LEG);
        assertEquals(Appearance.UNPAINTED, leg.primary());
        assertEquals(Appearance.UNPAINTED, leg.secondary());
        assertEquals(-1, leg.primary());
        StationView.PieceInfo arm = view.pieces().get(PieceSlot.RIGHT_ARM);
        assertEquals(Appearance.UNPAINTED, arm.primary());
        assertEquals(0x000000, arm.secondary());

        // i colori per slot che la schermata da' alle regole della vernice: gli stessi che il server legge dal record
        Map<PieceSlot, Colors> colours = view.colours();
        assertEquals(Map.of(PieceSlot.LEFT_LEG, new Colors(Appearance.UNPAINTED, Appearance.UNPAINTED),
                PieceSlot.RIGHT_ARM, new Colors(Appearance.UNPAINTED, 0x000000)), colours);
        assertEquals(PaintPlan.mounted(state), colours);
        assertThrows(UnsupportedOperationException.class, () -> colours.remove(PieceSlot.LEFT_LEG));
    }

    @Test
    void initialSelectionIsTheFirstMountedPieceOrTheHelmet() {
        assertEquals(0, StationView.initialSelection(mounted()));
        assertEquals(1, StationView.initialSelection(mounted(PieceSlot.TORSO)));
        assertEquals(2, StationView.initialSelection(mounted(PieceSlot.RIGHT_ARM, PieceSlot.LEFT_ARM)));
        assertEquals(0, StationView.initialSelection(mounted(PieceSlot.LEFT_LEG, PieceSlot.RIGHT_LEG,
                PieceSlot.HELMET)));
    }

    @Test
    void selectionNumbersFollowTheButtonTable() {
        assertEquals(0, StationView.selectionOf(PieceSlot.HELMET));
        assertEquals(1, StationView.selectionOf(PieceSlot.TORSO));
        assertEquals(2, StationView.selectionOf(PieceSlot.LEFT_ARM));
        assertEquals(3, StationView.selectionOf(PieceSlot.RIGHT_ARM));
        assertEquals(4, StationView.selectionOf(PieceSlot.LEFT_LEG));
        assertEquals(5, StationView.selectionOf(PieceSlot.RIGHT_LEG));
        assertEquals(6, StationView.SELECT_CELL);
        assertEquals(7, StationView.SELECT_ALL);
    }

    @Test
    void constructorRejectsInconsistentValues() {
        Map<PieceSlot, StationView.PieceInfo> none = Map.of();
        assertThrows(IllegalArgumentException.class,
                () -> new StationView(none, Optional.empty(), false, false, false, false, 8, false, false));
        assertThrows(IllegalArgumentException.class,
                () -> new StationView(none, Optional.empty(), false, false, false, false, -1, false, false));
        assertThrows(IllegalArgumentException.class,
                () -> new StationView.PieceInfo(Tier.SCRAP, 181, 180, Appearance.UNPAINTED, Appearance.UNPAINTED));
        assertThrows(IllegalArgumentException.class,
                () -> new StationView.PieceInfo(Tier.SCRAP, -1, 180, Appearance.UNPAINTED, Appearance.UNPAINTED));
        assertThrows(IllegalArgumentException.class,
                () -> new StationView.PieceInfo(Tier.SCRAP, 0, 0, Appearance.UNPAINTED, Appearance.UNPAINTED));
        assertThrows(IllegalArgumentException.class,
                () -> new StationView.PieceInfo(Tier.SCRAP, 90, 180, 0x1000000, Appearance.UNPAINTED));
        assertThrows(IllegalArgumentException.class,
                () -> new StationView.PieceInfo(Tier.SCRAP, 90, 180, Appearance.UNPAINTED, -2));
        assertThrows(IllegalArgumentException.class, () -> new StationView.CellInfo(-1, 10_000));
        assertThrows(IllegalArgumentException.class, () -> new StationView.CellInfo(0, 0));
        assertThrows(NullPointerException.class,
                () -> new StationView(null, Optional.empty(), false, false, false, false, 0, false, false));
        assertThrows(NullPointerException.class,
                () -> new StationView(none, null, false, false, false, false, 0, false, false));
        Map<PieceSlot, StationView.PieceInfo> nullInfo = new EnumMap<>(PieceSlot.class);
        nullInfo.put(PieceSlot.HELMET, null);
        assertThrows(NullPointerException.class,
                () -> new StationView(nullInfo, Optional.empty(), false, false, false, false, 0, false, false));
        assertThrows(NullPointerException.class,
                () -> new StationView.PieceInfo(null, 90, 180, Appearance.UNPAINTED, Appearance.UNPAINTED));

        // la vernice: sedici conti, tre preset, nulla di negativo (design M4 §21.7)
        List<Integer> dyes = paint().dyes();
        List<ColorPreset> presets = paint().presets();
        List<Integer> seventeen = new ArrayList<>(dyes);
        seventeen.add(0);
        List<ColorPreset> four = new ArrayList<>(presets);
        four.add(ColorPreset.EMPTY);
        List<Integer> negative = new ArrayList<>(dyes);
        negative.set(DyePalette.DYES - 1, -1);
        for (List<Integer> counts : List.of(List.<Integer>of(), dyes.subList(0, DyePalette.DYES - 1), seventeen,
                negative)) {
            assertThrows(IllegalArgumentException.class,
                    () -> new StationView.PaintInfo(counts, 1, 1, presets, false), "the counts " + counts);
        }
        for (List<ColorPreset> other : List.of(List.<ColorPreset>of(), presets.subList(0, 2), four)) {
            assertThrows(IllegalArgumentException.class,
                    () -> new StationView.PaintInfo(dyes, 1, 1, other, false), other.size() + " presets");
        }
        assertThrows(IllegalArgumentException.class, () -> new StationView.PaintInfo(dyes, -1, 1, presets, false));
        assertThrows(IllegalArgumentException.class, () -> new StationView.PaintInfo(dyes, 1, -1, presets, false));
        assertThrows(NullPointerException.class, () -> new StationView.PaintInfo(null, 1, 1, presets, false));
        assertThrows(NullPointerException.class, () -> new StationView.PaintInfo(dyes, 1, 1, null, false));
        assertThrows(NullPointerException.class, () -> new StationView(none, Optional.empty(), false, false, false,
                false, 0, false, false, "", 0, Optional.empty(), FrameBuild.STANDARD, null, List.of()));

        // i posti, da nessuno a uno per tipo di modulo, e i moduli; i conti dei materiali (design moduli §7.4)
        for (int places : new int[] {-1, ModuleType.values().length + 1}) {
            assertThrows(IllegalArgumentException.class, () -> new StationView.PieceInfo(Tier.SCRAP, 90, 180,
                    Appearance.UNPAINTED, Appearance.UNPAINTED, 0, places, List.of()), places + " places");
        }
        assertThrows(NullPointerException.class, () -> new StationView.PieceInfo(Tier.SCRAP, 90, 180,
                Appearance.UNPAINTED, Appearance.UNPAINTED, 0, 1, null));
        StationView bare = new StationView(none, Optional.empty(), false, false, false, false, 0, false, false);
        assertThrows(IllegalArgumentException.class, () -> bare.withOwned(List.of(4, -1)));
        assertThrows(NullPointerException.class, () -> bare.withOwned(null));
    }

    @Test
    void withSelectionChangesOnlyTheSelection() {
        StationView first = StationView.of(paintedHelmetAndTorso(), true, false, 0, true, false);
        StationView all = first.withSelection(StationView.SELECT_ALL);

        assertEquals(StationView.of(paintedHelmetAndTorso(), true, false, StationView.SELECT_ALL, true, false), all);
        assertEquals(0, first.selection());
        assertEquals(StationView.SELECT_ALL, all.selection());
        assertThrows(IllegalArgumentException.class, () -> first.withSelection(8));
        assertThrows(IllegalArgumentException.class, () -> first.withSelection(-1));
    }

    @Test
    void equalContentMakesEqualViews() {
        StationView first = StationView.of(paintedHelmetAndTorso(), true, true, 0, false, false);
        StationView second = StationView.of(paintedHelmetAndTorso(), true, true, 0, false, false);
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());

        FrameState worn = paintedHelmetAndTorso();
        worn.pieces().get(PieceSlot.TORSO).damage(1);
        assertNotEquals(first, StationView.of(worn, true, true, 0, false, false));

        Map<PieceSlot, StationView.PieceInfo> pieces = first.pieces();
        StationView.PieceInfo torso = pieces.get(PieceSlot.TORSO);
        assertThrows(UnsupportedOperationException.class, () -> pieces.put(PieceSlot.LEFT_ARM, torso));
        assertThrows(UnsupportedOperationException.class, () -> pieces.remove(PieceSlot.TORSO));

        FrameState state = paintedHelmetAndTorso();
        StationView made = StationView.of(state, true, true, 0, false, false);
        state.pieces().get(PieceSlot.HELMET).damage(10);
        state.unmount(PieceSlot.TORSO);
        state.removeCell();
        state.setUnlocked(false);
        assertEquals(first, made);

        Map<PieceSlot, StationView.PieceInfo> source = new EnumMap<>(PieceSlot.class);
        source.put(PieceSlot.HELMET, torso);
        StationView fromSource = new StationView(source, Optional.empty(), false, false, false, false, 0, false,
                false);
        source.put(PieceSlot.TORSO, torso);
        assertEquals(Map.of(PieceSlot.HELMET, torso), fromSource.pieces());
    }

    @Test
    void replyCarriesItsSerialKeyAndArguments() {
        StationView view = StationView.of(paintedHelmetAndTorso(), true, false, 0, false, false);
        assertEquals(Optional.empty(), view.reply());
        assertEquals(Optional.empty(), new StationView(Map.of(), Optional.empty(), false, false, false, false, 0,
                false, false).reply());

        StationView.Reply reply = new StationView.Reply(2, MISSING, List.of(StationView.ReplyArg.plain("1"),
                StationView.ReplyArg.translatable("item.minecraft.iron_ingot")));
        StationView answered = view.withReply(Optional.of(reply));
        assertEquals(Optional.of(reply), answered.reply());
        assertEquals(2, reply.serial());
        assertEquals(MISSING, reply.key());
        assertEquals(List.of(new StationView.ReplyArg("1", false),
                new StationView.ReplyArg("item.minecraft.iron_ingot", true)), reply.args());
        assertFalse(reply.args().get(0).translatable());
        assertTrue(reply.args().get(1).translatable());
        // il resto della vista non cambia, e la vista di prima resta senza risposta
        assertEquals(view, answered.withReply(Optional.empty()));
        assertEquals(Optional.empty(), view.reply());
        assertThrows(UnsupportedOperationException.class, () -> reply.args().add(StationView.ReplyArg.plain("2")));

        // lo stesso testo con un altro numero e' un'altra risposta: la vista riparte anche se dice la stessa cosa
        StationView again = view.withReply(Optional.of(new StationView.Reply(3, MISSING, reply.args())));
        assertNotEquals(answered, again);
        assertEquals(answered, view.withReply(Optional.of(new StationView.Reply(2, MISSING, reply.args()))));
    }

    @Test
    void replyRejectsTextsOverTheCapOrNotAscii() {
        String hundred = "k".repeat(StationView.MAX_TEXT);
        String tooLong = hundred + "k";
        List<StationView.ReplyArg> none = List.of();
        assertThrows(IllegalArgumentException.class, () -> new StationView.Reply(0, MISSING, none));
        assertThrows(IllegalArgumentException.class, () -> new StationView.Reply(1, "", none));
        assertThrows(IllegalArgumentException.class, () -> new StationView.Reply(1, tooLong, none));
        assertThrows(IllegalArgumentException.class, () -> StationView.ReplyArg.plain(tooLong));
        assertThrows(IllegalArgumentException.class, () -> StationView.ReplyArg.translatable(tooLong));
        assertThrows(IllegalArgumentException.class, () -> new StationView.Reply(1, MISSING, List.of(
                StationView.ReplyArg.plain("1"), StationView.ReplyArg.plain("2"), StationView.ReplyArg.plain("3"))));
        assertThrows(IllegalArgumentException.class, () -> new StationView.Reply(1, "message.\u00e8", none));
        assertThrows(NullPointerException.class, () -> new StationView.Reply(1, null, none));
        assertThrows(NullPointerException.class, () -> new StationView.Reply(1, MISSING, null));
        assertThrows(NullPointerException.class, () -> StationView.ReplyArg.plain(null));

        // chiave e argomento di 100 caratteri passano, con il numero piu' grande
        StationView.Reply longest = new StationView.Reply(Integer.MAX_VALUE, hundred, List.of(
                StationView.ReplyArg.plain(hundred), StationView.ReplyArg.translatable(hundred)));
        assertEquals(hundred, longest.key());
        assertEquals(StationView.MAX_ARGS, longest.args().size());

        assertTrue(StationView.fits(hundred));
        assertTrue(StationView.fits(""));
        assertTrue(StationView.fits(" ~"));
        assertFalse(StationView.fits(tooLong));
        assertFalse(StationView.fits("\u00e8"));
        assertFalse(StationView.fits("two\nlines"));
        assertFalse(StationView.fits(null));
    }

    /**
     * I dati della riparazione (design M4 §19.2 e §19.4, scelte 9 e 11): per pezzo i punti di un'unita' dati dalla
     * funzione del server, l'id del materiale e il suo conto; i bisogni della scelta; la scelta e la risposta non li
     * toccano, e la vista di {@code of} a sei argomenti non ne ha.
     */
    @Test
    void ofCarriesUnitPointsMaterialAndCount() {
        FrameState state = new FrameState(cfg);
        state.mount(new Piece(PieceSlot.HELMET, Tier.SCRAP, 180, 0));
        state.mount(new Piece(PieceSlot.LEFT_ARM, Tier.INDUSTRIAL, 240, 100));
        StationView view = StationView.of(state, true, false, 0, false, false, p -> RepairRule.unitPoints(p, 0.25),
                p -> 0, slot -> List.of(), "minecraft:iron_ingot", 6);

        assertEquals(new StationView.PieceInfo(Tier.SCRAP, 0, 180, Appearance.UNPAINTED, Appearance.UNPAINTED, 45),
                view.pieces().get(PieceSlot.HELMET));
        assertEquals(new StationView.PieceInfo(Tier.INDUSTRIAL, 100, 240, Appearance.UNPAINTED, Appearance.UNPAINTED,
                0), view.pieces().get(PieceSlot.LEFT_ARM));
        assertEquals("minecraft:iron_ingot", view.materialId());
        assertEquals(6, view.materialCount());

        RepairRule.Need helmet = new RepairRule.Need(PieceSlot.HELMET, 0, 180, 45);
        RepairRule.Need arm = new RepairRule.Need(PieceSlot.LEFT_ARM, 100, 240, 0);
        assertEquals(List.of(helmet), view.repairNeeds());
        assertEquals(List.of(), view.withSelection(StationView.SELECT_CELL).repairNeeds());
        StationView all = view.withSelection(StationView.SELECT_ALL);
        assertEquals(List.of(helmet, arm), all.repairNeeds());
        StationView answered = all.withReply(Optional.of(new StationView.Reply(1, MISSING, List.of())));
        assertEquals(view.pieces(), answered.pieces());
        assertEquals("minecraft:iron_ingot", answered.materialId());
        assertEquals(6, answered.materialCount());

        StationView without = StationView.of(state, true, false, 0, false, false);
        assertEquals(0, without.pieces().get(PieceSlot.HELMET).unitPoints());
        assertEquals("", without.materialId());
        assertEquals(0, without.materialCount());

        assertThrows(IllegalArgumentException.class, () -> new StationView.PieceInfo(Tier.SCRAP, 0, 180,
                Appearance.UNPAINTED, Appearance.UNPAINTED, -1));
        assertThrows(IllegalArgumentException.class, () -> new StationView.PieceInfo(Tier.SCRAP, 0, 180,
                Appearance.UNPAINTED, Appearance.UNPAINTED, 181));
        Map<PieceSlot, StationView.PieceInfo> none = Map.of();
        Optional<StationView.CellInfo> noCell = Optional.empty();
        assertThrows(IllegalArgumentException.class, () -> new StationView(none, noCell, false, false, false, false,
                0, false, false, "minecraft:iron_ingot", -1, Optional.empty()));
        String tooLong = "a_mod:" + "p".repeat(StationView.MAX_TEXT - 5);
        assertEquals(StationView.MAX_TEXT + 1, tooLong.length());
        assertThrows(IllegalArgumentException.class, () -> new StationView(none, noCell, false, false, false, false,
                0, false, false, tooLong, 0, Optional.empty()));
        // una e con l'accento grave: non e' ASCII
        String accented = "minecraft:" + (char) 0xE8;
        assertThrows(IllegalArgumentException.class, () -> new StationView(none, noCell, false, false, false, false,
                0, false, false, accented, 0, Optional.empty()));
        assertThrows(NullPointerException.class, () -> new StationView(none, noCell, false, false, false, false,
                0, false, false, null, 0, Optional.empty()));
    }

    @Test
    void withSelectionKeepsTheReply() {
        StationView.Reply reply = new StationView.Reply(1, "message.redstone_exoframes.slot_taken", List.of());
        StationView answered = StationView.of(paintedHelmetAndTorso(), true, false, 0, false, false)
                .withReply(Optional.of(reply));
        StationView all = answered.withSelection(StationView.SELECT_ALL);

        assertEquals(StationView.SELECT_ALL, all.selection());
        assertEquals(Optional.of(reply), all.reply());
        assertEquals(answered.withSelection(0), answered);
    }

    /**
     * La corporatura del telaio (design exoframe pesante §2.4 e §12.11): la vista la prende dallo stato, e la scelta e
     * la risposta, che rifanno il record, la tengono, da sole e una dopo l'altra nei due ordini; le due forme corte del
     * costruttore sono del telaio di oggi.
     */
    @Test
    void buildTravelsWithTheSelectionAndTheReply() {
        Optional<StationView.Reply> reply = Optional.of(new StationView.Reply(1, MISSING, List.of()));
        for (FrameBuild build : FrameBuild.values()) {
            StationView view = StationView.of(new FrameState(cfg, build), true, true, 0, false, false);
            assertEquals(build, view.build(), "from the state");
            assertEquals(build, view.withSelection(3).build(), "after the selection");
            assertEquals(build, view.withReply(reply).build(), "after the reply");
            assertEquals(build, view.withSelection(3).withReply(reply).build(), "after the selection and the reply");
            assertEquals(build, view.withReply(reply).withSelection(3).build(), "after the reply and the selection");
        }

        Map<PieceSlot, StationView.PieceInfo> none = Map.of();
        Optional<StationView.CellInfo> noCell = Optional.empty();
        assertEquals(FrameBuild.STANDARD, new StationView(none, noCell, false, false, false, false, 0, false, false)
                .build(), "the form of nine arguments");
        assertEquals(FrameBuild.STANDARD, new StationView(none, noCell, false, false, false, false, 0, false, false,
                "", 0, Optional.empty()).build(), "the form of twelve arguments");
        StationView standard = new StationView(none, noCell, false, false, false, false, 0, false, false, "", 0,
                Optional.empty(), FrameBuild.STANDARD);
        StationView heavy = new StationView(none, noCell, false, false, false, false, 0, false, false, "", 0,
                Optional.empty(), FrameBuild.HEAVY);
        assertNotEquals(standard, heavy, "the same frame in another build is another view");
        assertThrows(NullPointerException.class, () -> new StationView(none, noCell, false, false, false, false, 0,
                false, false, "", 0, Optional.empty(), null));
    }

    /**
     * La vernice (design M4 §21.7): la vista dello stato non ne ha, {@code withPaint} la mette e non cambia altro; la
     * scelta e la risposta, che rifanno il record, la tengono, da sole e una dopo l'altra nei due ordini, come la
     * corporatura.
     */
    @Test
    void paintTravelsWithTheSelectionAndTheReply() {
        assertEquals(new StationView.PaintInfo(Collections.nCopies(DyePalette.DYES, 0), 0, 0,
                Collections.nCopies(3, ColorPreset.EMPTY), false), StationView.PaintInfo.NONE);
        Optional<StationView.Reply> reply = Optional.of(new StationView.Reply(1, MISSING, List.of()));
        for (FrameBuild build : FrameBuild.values()) {
            StationView plain = StationView.of(new FrameState(cfg, build), true, true, 0, false, false,
                    piece -> 0, piece -> 0, slot -> List.of(), "minecraft:iron_ingot", 6);
            assertEquals(StationView.PaintInfo.NONE, plain.paint(), "from the state");
            StationView view = plain.withPaint(paint());
            assertEquals(paint(), view.paint(), "after the paint");
            assertEquals(paint(), view.withSelection(3).paint(), "after the selection");
            assertEquals(paint(), view.withReply(reply).paint(), "after the reply");
            assertEquals(paint(), view.withSelection(3).withReply(reply).paint(), "after the selection and the reply");
            assertEquals(paint(), view.withReply(reply).withSelection(3).paint(), "after the reply and the selection");
            StationView answered = plain.withSelection(3).withReply(reply);
            assertEquals(answered, answered.withPaint(paint()).withPaint(StationView.PaintInfo.NONE),
                    "the paint changes nothing else");
        }
    }

    /**
     * Due viste fatte da dati uguali sono uguali, vernice compresa (design M4 §21.7): a ogni tick il server ne fa una e
     * la manda se non e' uguale all'ultima, quindi con un array fra i dati partirebbe un pacchetto a ogni tick. Un
     * conto, un costo, un preset o la sola lettura diversi fanno invece un'altra vista.
     */
    @Test
    void equalPaintMakesEqualViews() {
        StationView first = StationView.of(paintedHelmetAndTorso(), true, true, 0, false, false).withPaint(paint());
        StationView second = StationView.of(paintedHelmetAndTorso(), true, true, 0, false, false).withPaint(paint());
        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());

        StationView.PaintInfo p = paint();
        List<Integer> oneMore = new ArrayList<>(p.dyes());
        oneMore.set(DyePalette.DYES - 1, DyePalette.DYES);
        List<ColorPreset> saved = List.of(p.presets().get(0), p.presets().get(0), p.presets().get(2));
        for (StationView.PaintInfo other : List.of(
                new StationView.PaintInfo(oneMore, 1, 2, p.presets(), true),
                new StationView.PaintInfo(p.dyes(), 0, 2, p.presets(), true),
                new StationView.PaintInfo(p.dyes(), 1, 1, p.presets(), true),
                new StationView.PaintInfo(p.dyes(), 1, 2, saved, true),
                new StationView.PaintInfo(p.dyes(), 1, 2, p.presets(), false))) {
            assertNotEquals(first, first.withPaint(other), "the view with " + other);
        }
    }

    /**
     * I conti e i preset di una vista sono copie (design M4 §21.7): se chi li ha dati li cambia la vista resta com'era,
     * e quella dopo e' diversa. Con una lista viva un preset appena salvato starebbe gia' nell'ultima vista mandata, e
     * non partirebbe mai.
     */
    @Test
    void countsAndPresetsAreCopies() {
        List<Integer> dyes = new ArrayList<>(paint().dyes());
        List<ColorPreset> presets = new ArrayList<>(paint().presets());
        StationView empty = new StationView(Map.of(), Optional.empty(), false, false, false, false, 0, false, false);
        StationView view = empty.withPaint(new StationView.PaintInfo(dyes, 1, 2, presets, true));
        dyes.set(5, 64);
        presets.set(1, presets.get(0));

        assertEquals(paint(), view.paint());
        assertNotEquals(view, empty.withPaint(new StationView.PaintInfo(dyes, 1, 2, presets, true)));
        assertThrows(UnsupportedOperationException.class, () -> view.paint().dyes().set(5, 64));
        assertThrows(UnsupportedOperationException.class, () -> view.paint().presets().set(1, ColorPreset.EMPTY));
    }

    /** La vista dello stato con i posti e i moduli che le da' il server: quelli delle regole, con questa config. */
    private StationView fitted(FrameState state) {
        return StationView.of(state, true, false, 0, false, false, piece -> 0,
                piece -> ModuleSlots.capacity(piece.slot(), piece.tier(), state.reinforced(), cfg.pieces),
                slot -> new FrameRules(cfg).modulesOn(state, slot), "", 0);
    }

    /** Un pezzo Rottame nuovo con quei posti e quei moduli. */
    private StationView.PieceInfo scrap(int places, MountedModule... modules) {
        return new StationView.PieceInfo(Tier.SCRAP, 180, 180, Appearance.UNPAINTED, Appearance.UNPAINTED, 0, places,
                List.of(modules));
    }

    /**
     * I posti e i moduli di ogni pezzo montato (design moduli §7.4), nell'ordine di montaggio, e quali funzionano li':
     * con un posto solo nell'elmo il secondo modulo resta montato e spento, e un servomotore senza il suo compagno non
     * va. Con il telaio rinforzato e l'altro servomotore vanno tutti; con l'energia bassa nessuno. I posti che le
     * regole danno si fermano fra nessuno e uno per tipo: la config non ha un tetto, e una stazione non si deve rompere
     * per questo. Una vista fatta non cambia se cambia lo stato.
     */
    @Test
    void viewCarriesPlacesModulesAndWhichWork() {
        FrameState state = mounted(PieceSlot.HELMET, PieceSlot.TORSO, PieceSlot.LEFT_LEG, PieceSlot.RIGHT_LEG);
        state.insertCell(new EnergyCell(10_000, 10_000));
        state.restoreModules(PieceSlot.HELMET, List.of(ModuleType.SCANNER, ModuleType.NIGHT_VISION));
        state.restoreModules(PieceSlot.LEFT_LEG, List.of(ModuleType.SERVOS));
        StationView first = fitted(state);
        assertEquals(Map.of(
                PieceSlot.HELMET, scrap(1, new MountedModule(ModuleType.SCANNER, true),
                        new MountedModule(ModuleType.NIGHT_VISION, false)),
                PieceSlot.TORSO, scrap(2),
                PieceSlot.LEFT_LEG, scrap(1, new MountedModule(ModuleType.SERVOS, false)),
                PieceSlot.RIGHT_LEG, scrap(1)), first.pieces());

        state.setReinforced(true);
        state.restoreModules(PieceSlot.RIGHT_LEG, List.of(ModuleType.SERVOS));
        assertEquals(Map.of(
                PieceSlot.HELMET, scrap(2, new MountedModule(ModuleType.SCANNER, true),
                        new MountedModule(ModuleType.NIGHT_VISION, true)),
                PieceSlot.TORSO, scrap(3),
                PieceSlot.LEFT_LEG, scrap(2, new MountedModule(ModuleType.SERVOS, true)),
                PieceSlot.RIGHT_LEG, scrap(2, new MountedModule(ModuleType.SERVOS, true))), fitted(state).pieces());
        assertEquals(scrap(1, new MountedModule(ModuleType.SERVOS, false)), first.pieces().get(PieceSlot.LEFT_LEG),
                "the view made before");

        state.insertCell(new EnergyCell(10_000, 500));
        assertEquals(List.of(false, false, false, false), fitted(state).pieces().values().stream()
                .flatMap(piece -> piece.modules().stream()).map(MountedModule::works).toList(), "at low energy");

        List<MountedModule> modules = new ArrayList<>(List.of(new MountedModule(ModuleType.SERVOS, true)));
        StationView.PieceInfo leg = new StationView.PieceInfo(Tier.SCRAP, 180, 180, Appearance.UNPAINTED,
                Appearance.UNPAINTED, 0, 1, modules);
        modules.clear();
        assertEquals(scrap(1, new MountedModule(ModuleType.SERVOS, true)), leg, "after its source was emptied");

        for (int places : new int[] {Integer.MIN_VALUE, Integer.MAX_VALUE}) {
            StationView clamped = StationView.of(state, true, false, 0, false, false, piece -> 0, piece -> places,
                    slot -> List.of(), "", 0);
            assertEquals(places < 0 ? 0 : ModuleType.values().length, clamped.pieces().get(PieceSlot.TORSO).places(),
                    places + " places");
        }
    }

    /**
     * I conti dei materiali (design moduli §7.4): la vista dello stato non ne ha, {@code withOwned} li mette, copiati,
     * e non cambia altro. La scelta, la risposta e la vernice, che rifanno il record, li tengono, e tengono i posti e i
     * moduli dei pezzi: persi, la schermata li vedrebbe sparire a ogni clic.
     */
    @Test
    void ownedTravelsWithTheSelectionTheReplyAndThePaint() {
        FrameState state = mounted(PieceSlot.LEFT_LEG);
        state.restoreModules(PieceSlot.LEFT_LEG, List.of(ModuleType.SERVOS));
        StationView plain = fitted(state);
        assertEquals(List.of(), plain.owned());

        List<Integer> counts = new ArrayList<>(List.of(4, 0, 300));
        StationView view = plain.withOwned(counts);
        counts.set(0, 5);
        Optional<StationView.Reply> reply = Optional.of(new StationView.Reply(1, MISSING, List.of()));
        for (StationView made : List.of(view, view.withSelection(StationView.SELECT_ALL), view.withReply(reply),
                view.withPaint(paint()), view.withSelection(3).withReply(reply).withPaint(paint()))) {
            assertEquals(List.of(4, 0, 300), made.owned(), "the counts of " + made);
            assertEquals(plain.pieces(), made.pieces(), "the pieces of " + made);
        }
        assertEquals(plain, view.withOwned(List.of()), "the counts change nothing else");
        assertNotEquals(view, plain.withOwned(counts), "another count is another view");
        assertThrows(UnsupportedOperationException.class, () -> view.owned().set(0, 64));
    }
}
