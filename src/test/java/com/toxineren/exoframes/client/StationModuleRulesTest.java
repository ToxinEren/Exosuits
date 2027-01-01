package com.toxineren.exoframes.client;

import static com.toxineren.exoframes.client.EnglishTexts.text;
import static com.toxineren.exoframes.client.EnglishTexts.width;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.client.StationLayout.Cursor;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.module.ModuleFamily;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.module.MountedModule;
import com.toxineren.exoframes.core.station.BuildCost;
import com.toxineren.exoframes.core.station.BuildCosts;
import com.toxineren.exoframes.core.station.BuildOffers;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.core.station.StationView.PieceInfo;
import com.toxineren.exoframes.station.StationTexts;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;

/**
 * Le regole dei moduli nella schermata della stazione (design moduli §7.1), senza il gioco: i posti della striscia, e
 * perche' un modulo montato non va; i clic che montano e tolgono; quando "Craft" e' acceso e la sua pagina aperta; le
 * righe della pagina, i materiali che bastano e quelli che mancano, e il numero di "Build"; i testi, che stanno nella
 * riga dei costi.
 */
class StationModuleRulesTest {
    private static final ModuleType SERVOS = ModuleType.SERVOS;
    private static final ModuleType VISOR = ModuleType.NIGHT_VISION;
    private static final ModuleType BLADE = ModuleType.HYDRAULIC_BLADE;
    private static final ModuleType SHOCKWAVE = ModuleType.SHOCKWAVE;

    private static final String IRON = "minecraft:iron_ingot";
    private static final String COPPER = "minecraft:copper_ingot";
    private static final String PISTON = "minecraft:piston";
    private static final String REDSTONE = "minecraft:redstone";

    /** I nomi inglesi dei materiali dei costi della mod, che sono del gioco. */
    private static final Map<String, String> MATERIAL_NAMES = Map.of(IRON, "Iron Ingot", COPPER, "Copper Ingot", PISTON,
            "Piston", REDSTONE, "Redstone Dust", "minecraft:spyglass", "Spyglass", "minecraft:glowstone_dust",
            "Glowstone Dust", "minecraft:diamond", "Diamond");

    /** Il listino con i costi della mod, e le sue regole: ogni tipo ha un oggetto. */
    private static final BuildOffers OFFERS = standardOffers();
    private static final StationModuleRules RULES = rules(OFFERS);

    @Test
    void stripShowsThePlacesOfThePieceAndEveryModule() {
        // i posti della vista, con i moduli nell'ordine di montaggio e poi quelli liberi
        StationView one = view(Map.of(PieceSlot.HELMET, piece(1)), PieceSlot.HELMET);
        assertEquals(1, StationModuleRules.places(one));
        assertEquals(Optional.empty(), StationModuleRules.module(one, 0));
        MountedModule shockwave = new MountedModule(SHOCKWAVE, true);
        MountedModule servos = new MountedModule(SERVOS, true);
        StationView three = view(Map.of(PieceSlot.LEFT_LEG, piece(3, shockwave, servos)), PieceSlot.LEFT_LEG);
        assertEquals(3, StationModuleRules.places(three));
        assertEquals(List.of(Optional.of(shockwave), Optional.of(servos), Optional.empty()),
                List.of(StationModuleRules.module(three, 0), StationModuleRules.module(three, 1),
                        StationModuleRules.module(three, 2)));
        // un modulo oltre i posti e' montato e si deve poter togliere: ha un posto anche lui (design moduli §5.1)
        assertEquals(2, StationModuleRules.places(view(Map.of(PieceSlot.LEFT_LEG, piece(1, shockwave, servos)),
                PieceSlot.LEFT_LEG)));
        assertEquals(1, StationModuleRules.places(view(Map.of(PieceSlot.LEFT_LEG, piece(0, servos)),
                PieceSlot.LEFT_LEG)));
        // cinque e basta: di piu' nella striscia non entrano
        assertEquals(5, StationModuleRules.places(view(Map.of(PieceSlot.TORSO, piece(10)), PieceSlot.TORSO)));
        // nessuno senza un pezzo da mostrare
        Map<PieceSlot, PieceInfo> legs = Map.of(PieceSlot.LEFT_LEG, piece(3, servos));
        for (int selection : new int[] {StationView.selectionOf(PieceSlot.RIGHT_LEG), StationView.SELECT_CELL,
            StationView.SELECT_ALL}) {
            assertEquals(0, StationModuleRules.places(view(legs, selection)), "places with selection " + selection);
            assertEquals(Optional.empty(), StationModuleRules.module(view(legs, selection), 0),
                    "a module with selection " + selection);
        }
    }

    @Test
    void slotTooltipSaysWhyItDoesNotWork() {
        MountedModule on = new MountedModule(SERVOS, true);
        MountedModule off = new MountedModule(SERVOS, false);
        PieceInfo leg = piece(1, off);
        assertTip("Click to take it off", Map.of(PieceSlot.LEFT_LEG, piece(1, on), PieceSlot.RIGHT_LEG, piece(1, on)));
        // se funziona lo dice il server, e la schermata non lo contraddice (design moduli §5.4)
        assertTip("Click to take it off", Map.of(PieceSlot.LEFT_LEG, piece(0, on)));
        // una gamba sola: l'altra non c'e', non ce l'ha, ce l'ha oltre i posti o e' rotta (design moduli §5.3)
        assertTip("Needs one on each leg", Map.of(PieceSlot.LEFT_LEG, leg));
        assertTip("Needs one on each leg", Map.of(PieceSlot.LEFT_LEG, leg, PieceSlot.RIGHT_LEG, piece(1)));
        assertTip("Needs one on each leg", Map.of(PieceSlot.LEFT_LEG, leg, PieceSlot.RIGHT_LEG,
                piece(1, new MountedModule(SHOCKWAVE, false), off)));
        assertTip("Needs one on each leg", Map.of(PieceSlot.LEFT_LEG, leg, PieceSlot.RIGHT_LEG, broken(1, off)));
        // questo pezzo e' rotto, e vale anche per un modulo oltre i posti
        assertTip("Piece broken", Map.of(PieceSlot.LEFT_LEG, broken(1, off), PieceSlot.RIGHT_LEG, leg));
        assertTip("Piece broken", Map.of(PieceSlot.LEFT_LEG, broken(0, off), PieceSlot.RIGHT_LEG, leg));
        // oltre i posti, anche quando l'altra gamba e' a posto
        assertTip("No slot for it on this frame", Map.of(PieceSlot.LEFT_LEG, piece(0, off), PieceSlot.RIGHT_LEG, leg));
        // al suo posto, e non va: manca l'energia, che e' di tutto il telaio e non si dice qui
        assertTip("Click to take it off", Map.of(PieceSlot.LEFT_LEG, leg, PieceSlot.RIGHT_LEG, leg));
        StationView visor = view(Map.of(PieceSlot.HELMET, piece(1, new MountedModule(VISOR, false))), PieceSlot.HELMET);
        assertEquals(Optional.empty(), StationModuleRules.offReason(visor, 0), "a visor without energy");
        assertEquals("Click to take it off", tip(visor, 0));
        // il secondo di due, e un posto libero, che non dice nulla
        StationView two = view(Map.of(PieceSlot.LEFT_LEG, piece(1, new MountedModule(SHOCKWAVE, false), off)),
                PieceSlot.LEFT_LEG);
        assertEquals("Needs one on each leg", tip(two, 0));
        assertEquals("No slot for it on this frame", tip(two, 1));
        assertEquals(Optional.empty(), StationModuleRules.placeTip(view(Map.of(PieceSlot.HELMET, piece(1)),
                PieceSlot.HELMET), 0), "a free place");
    }

    @Test
    void stripClicksFitAndTakeOff() {
        MountedModule servos = new MountedModule(SERVOS, true);
        Map<PieceSlot, PieceInfo> pieces = new EnumMap<>(PieceSlot.class);
        pieces.put(PieceSlot.HELMET, piece(1, new MountedModule(VISOR, false)));
        pieces.put(PieceSlot.LEFT_LEG, piece(2, servos));
        pieces.put(PieceSlot.RIGHT_LEG, piece(1));
        StationView left = view(pieces, PieceSlot.LEFT_LEG);
        // un modulo sul mouse va sul pezzo scelto, da un posto libero o da uno pieno: se non ci sta lo dice il server
        assertEquals(OptionalInt.of(107), StationModuleRules.placeButton(left, 0, Cursor.MODULE));
        assertEquals(OptionalInt.of(107), StationModuleRules.placeButton(left, 1, Cursor.MODULE));
        assertEquals(OptionalInt.of(108), StationModuleRules.placeButton(view(pieces, PieceSlot.RIGHT_LEG), 0,
                Cursor.MODULE));
        assertEquals(OptionalInt.of(103), StationModuleRules.placeButton(view(pieces, PieceSlot.HELMET), 0,
                Cursor.MODULE));
        // a mano vuota si toglie quello del posto, per tipo, che vada o no; un posto libero non fa nulla
        assertEquals(OptionalInt.of(90), StationModuleRules.placeButton(left, 0, Cursor.EMPTY));
        assertEquals(OptionalInt.empty(), StationModuleRules.placeButton(left, 1, Cursor.EMPTY));
        assertEquals(OptionalInt.of(83), StationModuleRules.placeButton(view(pieces, PieceSlot.HELMET), 0,
                Cursor.EMPTY));
        // con altro sul mouse nulla, e nemmeno dove la striscia non ha un posto
        for (Cursor cursor : List.of(Cursor.FITTING_PIECE, Cursor.CELL, Cursor.OTHER)) {
            assertEquals(OptionalInt.empty(), StationModuleRules.placeButton(left, 0, cursor), cursor.toString());
        }
        for (Cursor cursor : Cursor.values()) {
            assertEquals(OptionalInt.empty(), StationModuleRules.placeButton(left, 2, cursor), "past the places");
            for (int selection : new int[] {StationView.selectionOf(PieceSlot.TORSO), StationView.SELECT_CELL,
                StationView.SELECT_ALL}) {
                assertEquals(OptionalInt.empty(), StationModuleRules.placeButton(view(pieces, selection), 0, cursor),
                        cursor + " with selection " + selection);
            }
        }
    }

    @Test
    void rowsAreTheModulesOfThePiece() {
        Map<PieceSlot, List<ModuleType>> wanted = new EnumMap<>(Map.of(
                PieceSlot.HELMET, List.of(VISOR), PieceSlot.TORSO, List.of(),
                PieceSlot.LEFT_ARM, List.of(BLADE), PieceSlot.RIGHT_ARM, List.of(BLADE),
                PieceSlot.LEFT_LEG, List.of(SERVOS), PieceSlot.RIGHT_LEG, List.of(SERVOS)));
        wanted.forEach((slot, rows) -> {
            assertEquals(rows, RULES.rows(view(six(), slot)), "rows of " + slot);
            assertEquals(rows, RULES.rows(view(Map.of(), slot)), "rows of " + slot + ", which is not fitted");
        });
        StationView leg = view(six(), PieceSlot.LEFT_LEG);
        // senza un oggetto o senza un costo un modulo non si costruisce
        assertEquals(List.of(), new StationModuleRules(OFFERS, type -> type != SERVOS).rows(leg));
        assertEquals(List.of(), rules(new BuildOffers(Map.of())).rows(leg));
        // l'ordine e' quello del listino; una voce che non e' un modulo non ha una riga
        Map<String, BuildCost> offers = new LinkedHashMap<>();
        offers.put(BuildCosts.keyOf(SERVOS), new BuildCost(List.of()));
        offers.put("reinforced_frame", new BuildCost(List.of(new BuildCost.Line(IRON, 4))));
        offers.put(BuildCosts.keyOf(SHOCKWAVE), new BuildCost(List.of()));
        assertEquals(List.of(SERVOS, SHOCKWAVE), rules(new BuildOffers(offers)).rows(leg));
        // la pagina ha quattro righe, e nessun pezzo ha piu' di quattro tipi di modulo
        for (ModuleFamily family : ModuleFamily.values()) {
            long types = Arrays.stream(ModuleType.values()).filter(type -> type.family() == family).count();
            assertTrue(types <= StationLayout.CRAFT_ROWS, family + " has " + types + " modules, more than the rows");
        }
    }

    @Test
    void craftIsOffForTheCellAndForAll() {
        for (Map<PieceSlot, PieceInfo> pieces : List.of(six(), Map.<PieceSlot, PieceInfo>of())) {
            for (int selection : new int[] {StationView.SELECT_CELL, StationView.SELECT_ALL}) {
                StationView view = view(pieces, selection);
                String what = "selection " + selection + ", " + pieces.size() + " pieces";
                assertEquals(List.of(), RULES.rows(view), what);
                assertFalse(RULES.craftOn(view), what);
                // la pagina aperta si chiude, e con il pezzo dopo non torna
                assertFalse(RULES.pageOpen(view, true), what);
                assertFalse(StationModuleRules.keepsPage(view), what);
                assertFalse(RULES.craftClicked(view, false), what + ": a click on \"Craft\", which is off");
            }
            for (PieceSlot slot : List.of(PieceSlot.HELMET, PieceSlot.LEFT_ARM, PieceSlot.RIGHT_LEG)) {
                StationView view = view(pieces, slot);
                String what = slot + ", " + pieces.size() + " pieces";
                assertTrue(RULES.craftOn(view), what);
                assertTrue(RULES.pageOpen(view, true), what);
                assertFalse(RULES.pageOpen(view, false), what);
                assertTrue(StationModuleRules.keepsPage(view), what);
                // un clic la apre, un altro la chiude
                assertTrue(RULES.craftClicked(view, false), what);
                assertFalse(RULES.craftClicked(view, true), what);
            }
        }
    }

    /**
     * Il torso, che in questa parte non ha moduli da costruire: la pagina non si apre vuota, e lo dice il pulsante
     * spento. Chi ce l'aveva aperta su un altro pezzo la ritrova su quello dopo.
     */
    @Test
    void emptyPageSaysSo() {
        for (Map<PieceSlot, PieceInfo> pieces : List.of(six(), Map.<PieceSlot, PieceInfo>of())) {
            StationView torso = view(pieces, PieceSlot.TORSO);
            assertEquals(List.of(), RULES.rows(torso));
            assertFalse(RULES.craftOn(torso), "\"Craft\" is on for the torso");
            assertFalse(RULES.pageOpen(torso, true), "an empty page is open");
            assertTrue(StationModuleRules.keepsPage(torso), "the torso forgets the open page");
            assertTrue(RULES.craftClicked(torso, true), "a click on \"Craft\", which is off, forgets it");
            assertFalse(RULES.craftClicked(torso, false), "a click on \"Craft\", which is off, opens the page");
        }
    }

    @Test
    void buildSendsOnlyWhatCanBePaid() {
        // 49 + il modulo nell'ordine di ModuleType, con i materiali giusti in tasca
        for (Map.Entry<PieceSlot, Integer> entry : Map.of(PieceSlot.HELMET, 51, PieceSlot.RIGHT_ARM, 54,
                PieceSlot.LEFT_LEG, 58).entrySet()) {
            StationView view = view(six(), entry.getKey());
            ModuleType type = RULES.rows(view).get(0);
            StationView exact = view.withOwned(owned(RULES.cost(type)));
            assertEquals(OptionalInt.of(entry.getValue()), RULES.buildButton(exact, 0), type.toString());
            assertEquals(Optional.empty(), RULES.missing(exact, type), type.toString());
            // nessuna riga sotto la prima
            assertEquals(OptionalInt.empty(), RULES.buildButton(exact, 1), type.toString());
            // uno in meno di un materiale qualunque: nulla, e manca proprio quello, con quanti ne vuole il costo in
            // tutto, come nella risposta del server
            for (BuildCost.Line line : RULES.cost(type).lines()) {
                List<Integer> counts = new ArrayList<>(exact.owned());
                counts.set(OFFERS.materials().indexOf(line.item()), line.count() - 1);
                StationView shorter = view.withOwned(counts);
                assertEquals(OptionalInt.empty(), RULES.buildButton(shorter, 0), type + " without a " + line.item());
                assertEquals(Optional.of(line), RULES.missing(shorter, type), type + " without a " + line.item());
                for (BuildCost.Line other : RULES.cost(type).lines()) {
                    assertEquals(!other.equals(line), RULES.enough(shorter, other), other + " when " + line + " lacks");
                }
                // in creativa non si paga
                StationView creative = free(shorter);
                assertEquals(OptionalInt.of(entry.getValue()), RULES.buildButton(creative, 0), "creative " + type);
                assertEquals(Optional.empty(), RULES.missing(creative, type), "creative " + type);
                assertTrue(RULES.enough(creative, line), "creative " + line);
            }
        }
        // ne mancano due: il primo nell'ordine del costo
        StationView leg = view(six(), PieceSlot.LEFT_LEG);
        StationView iron = leg.withOwned(owned(new BuildCost(List.of(new BuildCost.Line(IRON, 4)))));
        assertEquals(Optional.of(new BuildCost.Line(COPPER, 4)), RULES.missing(iron, SERVOS));
        assertEquals(4, RULES.owned(iron, IRON));
        assertEquals(0, RULES.owned(iron, COPPER));
        // una vista senza conti, o con meno di quelli del listino: non si ha nulla, e nulla si rompe
        assertEquals(Optional.of(new BuildCost.Line(IRON, 4)), RULES.missing(leg, SERVOS));
        assertEquals(OptionalInt.empty(), RULES.buildButton(leg, 0));
        assertEquals(0, RULES.owned(leg, "minecraft:dirt"), "a material no entry wants");
        // una voce gratis si costruisce senza nulla, e lo dice; in creativa e' gratis tutto
        StationModuleRules gratis = rules(new BuildOffers(Map.of(BuildCosts.keyOf(SERVOS), new BuildCost(List.of()))));
        assertEquals(OptionalInt.of(58), gratis.buildButton(leg, 0));
        assertEquals(Optional.of(StationTexts.NO_COST), gratis.freeKey(leg, SERVOS));
        assertEquals(Optional.of(StationTexts.NO_COST), gratis.freeKey(free(leg), SERVOS));
        assertEquals(Optional.of(StationTexts.FREE), RULES.freeKey(free(leg), SERVOS));
        assertEquals(Optional.empty(), RULES.freeKey(leg, SERVOS));
        // e con la cella o "All", dove la pagina non c'e', non si costruisce nulla
        for (int selection : new int[] {StationView.SELECT_CELL, StationView.SELECT_ALL}) {
            assertEquals(OptionalInt.empty(), RULES.buildButton(free(view(six(), selection)), 0));
        }
    }

    /**
     * La riga dei costi ha due righe da 127 pixel: ci stanno intere, senza puntini, le risposte ai clic sui moduli e
     * cio' che "Build" spento dice, con i costi della mod; e i nomi dei moduli, che stanno sopra, in una riga.
     */
    @Test
    void everyModuleTextFitsTheCostLine() {
        List<String> texts = new ArrayList<>();
        for (ModuleFamily family : ModuleFamily.values()) {
            texts.add(text(StationTexts.GOES_ON_PREFIX + family.name().toLowerCase(Locale.ROOT)));
        }
        for (PieceSlot slot : PieceSlot.values()) {
            texts.add(String.format(text(StationTexts.EMPTY_SLOT),
                    text("piece.redstone_exoframes." + slot.name().toLowerCase(Locale.ROOT))));
        }
        for (Tier tier : Tier.values()) {
            texts.add(String.format(text(StationTexts.TIER_TOO_LOW), tier.id()));
        }
        texts.add(text(StationTexts.NO_MODULE_SLOT));
        texts.add(text(StationTexts.MODULE_FITTED));
        Map<String, Boolean> sentences = new LinkedHashMap<>();
        OFFERS.offers().forEach((key, cost) -> {
            String name = text("item.redstone_exoframes." + key);
            assertTrue(StationLayout.fitsCostLine(name, EnglishTexts::width), name + " is " + width(name));
            for (BuildCost.Line line : cost.lines()) {
                String material = MATERIAL_NAMES.get(line.item());
                assertNotNull(material, "no English name here for " + line.item());
                String sentence = String.format(text(StationTexts.MISSING), line.count(), material);
                texts.add(sentence);
                sentences.put(sentence, StationLayout.fitsCostLine(sentence, EnglishTexts::width));
            }
        });
        for (String text : texts) {
            List<String> lines = StationLayout.replyLines(text, EnglishTexts::width);
            assertTrue(lines.size() <= 2, lines.toString());
            assertEquals(text, String.join(" ", lines), "the whole text");
        }
        // sotto il nome sta una frase di una riga sola; una piu' larga va a capo da sola, come nella risposta
        assertEquals(Boolean.TRUE, sentences.get("You need: 4 \u00D7 Iron Ingot"), "124 pixels");
        assertEquals(Boolean.FALSE, sentences.get("You need: 12 \u00D7 Iron Ingot"), "130 pixels");
        assertEquals(List.of("You need: 4 \u00D7 Copper", "Ingot"),
                StationLayout.replyLines("You need: 4 \u00D7 Copper Ingot", EnglishTexts::width));
        for (String key : List.of(StationTexts.FREE, StationTexts.NO_COST)) {
            assertTrue(StationLayout.fitsCostLine(text(key), EnglishTexts::width), text(key));
        }
        // le scritte dei due pulsanti, dentro il loro bordo e con lo stesso spazio ai due lati: l'ultima colonna di un
        // avanzamento e' vuota
        assertEquals("Craft", text(StationTexts.CRAFT));
        assertEquals("Build", text(StationTexts.BUILD));
        assertEquals(177, StationLayout.labelX(StationLayout.CRAFT, width("Craft")), "177-203 in 175-205");
        assertEquals(179, StationLayout.labelX(StationLayout.craftBuild(0), width("Build")), "179-201 in 175-205");
    }

    /** Il suggerimento del primo modulo della gamba sinistra, scelta, con quei pezzi. */
    private static void assertTip(String tip, Map<PieceSlot, PieceInfo> pieces) {
        StationView view = view(pieces, PieceSlot.LEFT_LEG);
        assertEquals(tip, tip(view, 0), pieces.toString());
        // sotto il velo solo un modulo che ha una ragione per non andare
        assertEquals(!tip.equals("Click to take it off"), StationModuleRules.offReason(view, 0).isPresent(),
                pieces.toString());
    }

    private static String tip(StationView view, int place) {
        return text(StationModuleRules.placeTip(view, place).orElseThrow());
    }

    private static BuildOffers standardOffers() {
        Map<String, BuildCost> offers = new LinkedHashMap<>();
        for (String key : BuildCosts.keys()) {
            offers.put(key, BuildCosts.standard(key).orElseThrow());
        }
        return new BuildOffers(offers);
    }

    private static StationModuleRules rules(BuildOffers offers) {
        return new StationModuleRules(offers, type -> true);
    }

    /** I conti di chi ha proprio i materiali di quel costo, e nient'altro, nell'ordine del listino. */
    private static List<Integer> owned(BuildCost cost) {
        return OFFERS.materials().stream().map(item -> cost.lines().stream().filter(line -> line.item().equals(item))
                .mapToInt(BuildCost.Line::count).sum()).toList();
    }

    /** Un pezzo Rottame intero con quei posti e quei moduli. */
    private static PieceInfo piece(int places, MountedModule... modules) {
        return new PieceInfo(Tier.SCRAP, 180, 180, Appearance.UNPAINTED, Appearance.UNPAINTED, 45, places,
                List.of(modules));
    }

    /** Lo stesso pezzo, rotto. */
    private static PieceInfo broken(int places, MountedModule... modules) {
        return new PieceInfo(Tier.SCRAP, 0, 180, Appearance.UNPAINTED, Appearance.UNPAINTED, 45, places,
                List.of(modules));
    }

    /** I sei pezzi, con un posto libero l'uno. */
    private static Map<PieceSlot, PieceInfo> six() {
        Map<PieceSlot, PieceInfo> six = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            six.put(slot, piece(1));
        }
        return six;
    }

    private static StationView view(Map<PieceSlot, PieceInfo> pieces, PieceSlot slot) {
        return view(pieces, StationView.selectionOf(slot));
    }

    private static StationView view(Map<PieceSlot, PieceInfo> pieces, int selection) {
        return new StationView(pieces, Optional.empty(), false, false, false, false, selection, false, false);
    }

    /** La stessa vista per un giocatore che non paga. */
    private static StationView free(StationView view) {
        return new StationView(view.pieces(), Optional.empty(), false, false, false, false, view.selection(), false,
                true).withOwned(view.owned());
    }
}
