package com.toxineren.exoframes.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.toxineren.exoframes.client.StationPaintRules.Line;
import com.toxineren.exoframes.client.StationTarget.Widget;
import com.toxineren.exoframes.compat.client.SuitView;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.station.DyePalette;
import com.toxineren.exoframes.core.station.PaintPlan;
import com.toxineren.exoframes.core.station.PaintRegion;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.core.station.StationView.PieceInfo;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

/**
 * Le regole della vernice nella schermata della stazione (design M4 §21.4), senza il gioco: i numeri dei clic e quando
 * un clic non manda nulla, la regione che torna a Primary dove il secondario non c'e', il velo delle tinte, la tuta con
 * il colore in prova, che resta quella vera con altri colori, le righe dei costi, con i loro testi inglesi, e quanto
 * sono larghe. Le tinte delle prove sono il lime sul primario e il blu sul secondario.
 */
class StationPaintRulesTest {
    private static final PaintRegion PRIMARY = PaintRegion.PRIMARY;
    private static final PaintRegion SECONDARY = PaintRegion.SECONDARY;
    private static final FrameBuild STANDARD = FrameBuild.STANDARD;
    private static final FrameBuild HEAVY = FrameBuild.HEAVY;

    /** Il colore del livello. */
    private static final int UNPAINTED = Appearance.UNPAINTED;
    private static final int LIGHT_BLUE_DYE = 3;
    private static final int LIME_DYE = 5;
    private static final int LIME = DyePalette.rgb(LIME_DYE);
    private static final int LIGHT_GRAY_DYE = 8;
    private static final int BLUE_DYE = 11;
    private static final int BLUE = DyePalette.rgb(BLUE_DYE);
    private static final int RED_DYE = 14;
    /** Un colore che nessuna tinta fa. */
    private static final int NO_DYE = 0x3A6EA5;
    /** I due colori del Rottame, quelli di docs/arte/README.md. */
    private static final int SCRAP_PRIMARY = 0x8A6F52;
    private static final int SCRAP_SECONDARY = 0x4A4F55;

    private static final int HELMET = StationView.selectionOf(PieceSlot.HELMET);
    private static final int LEFT_LEG = StationView.selectionOf(PieceSlot.LEFT_LEG);
    private static final int CELL = StationView.SELECT_CELL;
    private static final int ALL = StationView.SELECT_ALL;

    private static final StationTarget TIER_COLOUR = new StationTarget(Widget.TIER_COLOUR, 0);
    private static final StationTarget REPAIR = new StationTarget(Widget.REPAIR, 0);
    private static final StationTarget REPAIR_ALL = new StationTarget(Widget.REPAIR_ALL, 0);

    /** Una pila di ogni tinta. */
    private static final List<Integer> PLENTY = Collections.nCopies(16, 64);

    /** Il file di lingua della mod. */
    private static JsonObject enUs;

    @BeforeAll
    static void loadEnglish() throws IOException {
        try (InputStream in = StationPaintRulesTest.class.getResourceAsStream(
                "/assets/redstone_exoframes/lang/en_us.json")) {
            assertNotNull(in, "en_us.json");
            enUs = JsonParser.parseReader(new InputStreamReader(in, StandardCharsets.UTF_8)).getAsJsonObject();
        }
    }

    /** La tabella dei pulsanti: 32 + tinta e 48 per il primario, 64 + tinta e 80 per il secondario. */
    @Test
    void paintClicksFollowTheTable() {
        for (int selection : new int[] {HELMET, ALL}) {
            StationView view = view(STANDARD, six(piece(NO_DYE, NO_DYE)), selection);
            for (int dye = 0; dye < 16; dye++) {
                assertEquals(OptionalInt.of(32 + dye), StationPaintRules.button(view, PRIMARY, dye(dye)),
                        "primary, dye " + dye + ", selection " + selection);
                assertEquals(OptionalInt.of(64 + dye), StationPaintRules.button(view, SECONDARY, dye(dye)),
                        "secondary, dye " + dye + ", selection " + selection);
            }
            assertEquals(OptionalInt.of(48), StationPaintRules.button(view, PRIMARY, TIER_COLOUR));
            assertEquals(OptionalInt.of(80), StationPaintRules.button(view, SECONDARY, TIER_COLOUR));
        }
    }

    @Test
    void offPaintWidgetsSendNothing() {
        // la cella, uno slot vuoto, "All" senza pezzi: tutto spento, anche in creativa (design M4 §21.4, punto 4)
        PieceInfo industrial = new PieceInfo(Tier.INDUSTRIAL, 240, 240, NO_DYE, NO_DYE);
        for (boolean free : new boolean[] {false, true}) {
            Map<String, StationView> nothingToPaint = new LinkedHashMap<>();
            nothingToPaint.put("the cell", view(HEAVY, six(industrial), CELL, free, 1, PLENTY));
            nothingToPaint.put("an empty slot", view(HEAVY, Map.of(PieceSlot.TORSO, industrial), HELMET, free, 1,
                    PLENTY));
            nothingToPaint.put("\"All\" without pieces", view(HEAVY, Map.of(), ALL, free, 1, PLENTY));
            nothingToPaint.forEach((selected, view) -> {
                String what = selected + ", free " + free;
                assertFalse(StationPaintRules.paintable(view), "something to paint with " + what);
                for (PaintRegion region : PaintRegion.values()) {
                    assertFalse(StationPaintRules.regionOn(view, region), region + " is on with " + what);
                    assertEquals(List.of(), StationPaintRules.tooltip(view, region, region(region)), what);
                    for (int dye = 0; dye < 16; dye++) {
                        assertTrue(StationPaintRules.veiled(view, region, dye), "dye " + dye + " is lit with " + what);
                    }
                    for (StationTarget target : paintTargets()) {
                        String where = target + ", " + region + ", " + what;
                        assertEquals(OptionalInt.empty(), StationPaintRules.button(view, region, target), where);
                        assertEquals(Map.of(), StationPaintRules.plan(view, region, target).after(), where);
                        assertEquals(List.of(), StationPaintRules.costLines(view, region, target), where);
                    }
                }
                // il predefinito mostra i colori del Rottame, qualunque sia il livello dei pezzi montati
                assertEquals(Tier.SCRAP, StationPaintRules.shownTier(view), what);
                assertEquals(SCRAP_PRIMARY, StationPaintRules.tierColour(view, PRIMARY), what);
                assertEquals(SCRAP_SECONDARY, StationPaintRules.tierColour(view, SECONDARY), what);
            });
        }
        // con un pezzo scelto il livello e' il suo, con "All" quello del primo montato (design M4 §21.4, punto 3)
        Map<PieceSlot, PieceInfo> mixed = Map.of(PieceSlot.TORSO, industrial, PieceSlot.LEFT_LEG,
                new PieceInfo(Tier.PROTOTYPE, 240, 240, NO_DYE, NO_DYE));
        for (int selection : new int[] {LEFT_LEG, ALL}) {
            assertTrue(StationPaintRules.paintable(view(STANDARD, mixed, selection)), "selection " + selection);
        }
        assertEquals(Tier.PROTOTYPE, StationPaintRules.shownTier(view(STANDARD, mixed, LEFT_LEG)));
        assertEquals(Tier.INDUSTRIAL, StationPaintRules.shownTier(view(STANDARD, mixed, ALL)));

        // una tinta con il velo: cinque lime per sei pezzi
        StationView oneShort = view(STANDARD, six(piece(UNPAINTED, UNPAINTED)), ALL, false, 1, have(LIME_DYE, 5));
        assertTrue(StationPaintRules.veiled(oneShort, PRIMARY, LIME_DYE));
        assertEquals(OptionalInt.empty(), StationPaintRules.button(oneShort, PRIMARY, dye(LIME_DYE)));

        // il colore che c'e' gia', di una tinta o del livello: non parte nulla, che si paghi o no
        for (boolean free : new boolean[] {false, true}) {
            StationView painted = view(STANDARD, six(piece(LIME, UNPAINTED)), ALL, free, 1, PLENTY);
            assertEquals(OptionalInt.empty(), StationPaintRules.button(painted, PRIMARY, dye(LIME_DYE)));
            assertEquals(OptionalInt.empty(), StationPaintRules.button(painted, SECONDARY, TIER_COLOUR));
        }

        // le regioni cambiano solo la schermata; i numeri dei widget di prima non li dicono queste regole
        StationView view = view(STANDARD, six(piece(NO_DYE, NO_DYE)), HELMET);
        for (Widget widget : Widget.values()) {
            if (widget != Widget.DYE && widget != Widget.TIER_COLOUR) {
                StationTarget target = new StationTarget(widget, 0);
                assertEquals(OptionalInt.empty(), StationPaintRules.button(view, PRIMARY, target), target.toString());
                assertEquals(Map.of(), StationPaintRules.plan(view, PRIMARY, target).after(), target.toString());
                assertEquals(List.of(), StationPaintRules.costLines(view, PRIMARY, target), target.toString());
            }
        }
    }

    /** Secondary resta scelta, ma dove nessun pezzo ce l'ha si usa Primary (design M4 §21.4, punto 1). */
    @Test
    void regionFallsBackToPrimaryAndComesBack() {
        Map<PieceSlot, PieceInfo> pieces = six(piece(NO_DYE, NO_DYE));
        for (int leg : new int[] {LEFT_LEG, StationView.selectionOf(PieceSlot.RIGHT_LEG)}) {
            StationView todaysLeg = view(STANDARD, pieces, leg);
            assertEquals(PRIMARY, StationPaintRules.region(todaysLeg, SECONDARY));
            assertTrue(StationPaintRules.regionOn(todaysLeg, PRIMARY));
            assertFalse(StationPaintRules.regionOn(todaysLeg, SECONDARY));
            for (int dye = 0; dye < 16; dye++) {
                assertEquals(OptionalInt.of(32 + dye), StationPaintRules.button(todaysLeg, SECONDARY, dye(dye)));
            }
            assertEquals(OptionalInt.of(48), StationPaintRules.button(todaysLeg, SECONDARY, TIER_COLOUR));
            assertEquals(Map.of(PieceSlot.values()[leg], new SuitView.PieceView(0, LIME, NO_DYE)),
                    changed(todaysLeg, SECONDARY, dye(LIME_DYE)));
            // il solo pulsante spento lo spiega
            assertEquals(List.of("Legs have no secondary color on this exoframe"),
                    StationPaintRules.tooltip(todaysLeg, SECONDARY, region(SECONDARY)).stream()
                            .map(StationPaintRulesTest::english).toList());
            assertEquals(List.of(), StationPaintRules.tooltip(todaysLeg, SECONDARY, region(PRIMARY)));

            // con l'elmo Secondary torna da se'
            assertSecondaryIsUsed(todaysLeg.withSelection(HELMET));
            assertSecondaryIsUsed(view(HEAVY, pieces, leg));
        }

        // "All" ha il secondario se almeno un pezzo montato ce l'ha
        assertSecondaryIsUsed(view(STANDARD, pieces, ALL));
        StationView onlyLegs = view(STANDARD, Map.of(PieceSlot.LEFT_LEG, piece(NO_DYE, NO_DYE), PieceSlot.RIGHT_LEG,
                piece(NO_DYE, NO_DYE)), ALL);
        assertEquals(PRIMARY, StationPaintRules.region(onlyLegs, SECONDARY));
        assertEquals(1, StationPaintRules.tooltip(onlyLegs, SECONDARY, region(SECONDARY)).size());
        // Primary scelta resta Primary
        assertEquals(PRIMARY, StationPaintRules.region(view(HEAVY, pieces, ALL), PRIMARY));
    }

    private static void assertSecondaryIsUsed(StationView view) {
        String what = view.build() + ", selection " + view.selection();
        assertEquals(SECONDARY, StationPaintRules.region(view, SECONDARY), what);
        assertTrue(StationPaintRules.regionOn(view, SECONDARY), what);
        assertEquals(OptionalInt.of(64 + BLUE_DYE), StationPaintRules.button(view, SECONDARY, dye(BLUE_DYE)), what);
        assertEquals(List.of(), StationPaintRules.tooltip(view, SECONDARY, region(SECONDARY)), what);
    }

    /** Il velo guarda tutto il clic, come il server: tutto o niente (design M4 §21.3, punto 5, e §21.4, punto 2). */
    @Test
    void dyeIsLitWhenTheCountCoversTheWholeClick() {
        Map<PieceSlot, PieceInfo> six = six(piece(UNPAINTED, UNPAINTED));
        assertVeil(true, view(STANDARD, six, ALL, false, 1, have(LIME_DYE, 5)), PRIMARY, LIME_DYE);
        assertVeil(false, view(STANDARD, six, ALL, false, 1, have(LIME_DYE, 6)), PRIMARY, LIME_DYE);
        // ogni tinta guarda il suo conto
        assertVeil(true, view(STANDARD, six, ALL, false, 1, have(LIME_DYE, 6)), PRIMARY, BLUE_DYE);
        // il secondario di tutti: quattro pezzi sul telaio di oggi, sei sul pesante
        assertVeil(true, view(STANDARD, six, ALL, false, 1, have(BLUE_DYE, 3)), SECONDARY, BLUE_DYE);
        assertVeil(false, view(STANDARD, six, ALL, false, 1, have(BLUE_DYE, 4)), SECONDARY, BLUE_DYE);
        assertVeil(true, view(HEAVY, six, ALL, false, 1, have(BLUE_DYE, 5)), SECONDARY, BLUE_DYE);
        assertVeil(false, view(HEAVY, six, ALL, false, 1, have(BLUE_DYE, 6)), SECONDARY, BLUE_DYE);
        // il costo per regione e' quello della vernice nella vista, fino al massimo della config
        assertVeil(true, view(STANDARD, six, HELMET, false, 64, have(LIME_DYE, 63)), PRIMARY, LIME_DYE);
        assertVeil(false, view(STANDARD, six, HELMET, false, 64, have(LIME_DYE, 64)), PRIMARY, LIME_DYE);

        // in creativa e con il costo a 0 nessuna tinta ha il velo, nemmeno senza averne
        for (int dye = 0; dye < 16; dye++) {
            assertVeil(false, view(STANDARD, six, ALL, true, 1, have()), PRIMARY, dye);
            assertVeil(false, view(STANDARD, six, ALL, false, 0, have()), PRIMARY, dye);
        }
        // una tinta gia' su tutte le regioni scelte resta accesa, anche senza averne
        StationView painted = view(STANDARD, six(piece(LIME, UNPAINTED)), ALL, false, 1, have());
        assertFalse(StationPaintRules.veiled(painted, PRIMARY, LIME_DYE));
        assertTrue(StationPaintRules.veiled(painted, PRIMARY, BLUE_DYE));
    }

    /** La tinta ha il velo o no, e il suo clic manda un numero solo senza. */
    private static void assertVeil(boolean veiled, StationView view, PaintRegion region, int dye) {
        String what = "dye " + dye + ", " + region + ", " + view.paint().dyes() + ", " + view.paint().dyesPerRegion()
                + " for each region of selection " + view.selection() + " on " + view.build();
        assertEquals(veiled, StationPaintRules.veiled(view, region, dye), "veil of " + what);
        assertEquals(veiled, StationPaintRules.button(view, region, dye(dye)).isEmpty(), "silence of " + what);
    }

    /**
     * La tuta in prova e' quella vera con altri colori: la vista del pesante con la cella vuota resta pesante e spenta
     * (design M4 §21.4, punto 7, e §21.10).
     */
    @Test
    void trialColoursKeepBuildAndLights() {
        for (FrameBuild build : FrameBuild.values()) {
            for (int stored : new int[] {0, 1}) {
                StationView view = new StationView(six(piece(UNPAINTED, UNPAINTED)),
                        Optional.of(new StationView.CellInfo(stored, 10_000)), false, false, false, false, ALL, false,
                        false, "", 0, Optional.empty(), build).withPaint(paint(1, PLENTY));
                String what = build + " with " + stored + " RE";
                SuitView suit = StationLayout.suitView(view);
                SuitView trial = StationPaintRules.trial(suit, view,
                        StationPaintRules.plan(view, PRIMARY, dye(LIME_DYE)));
                assertEquals(build, trial.build(), what);
                assertEquals(stored > 0, trial.lit(), "lights of a " + what);
                assertEquals(LIME, trial.pieces().get(PieceSlot.HELMET).primaryRgb(), what);
                // un piano che non cambia nulla lascia la tuta com'e'
                assertEquals(suit, StationPaintRules.trial(suit, view,
                        StationPaintRules.plan(view, PRIMARY, TIER_COLOUR)), what);
            }
        }
        // il telaio nudo, che si apre con l'elmo vuoto scelto
        StationView bare = view(HEAVY, Map.of(), HELMET);
        SuitView suit = StationLayout.suitView(bare);
        assertEquals(suit, StationPaintRules.trial(suit, bare, StationPaintRules.plan(bare, PRIMARY, dye(LIME_DYE))));
    }

    @Test
    void trialColoursTouchOnlyWhatThePlanChanges() {
        Map<PieceSlot, PieceInfo> pieces = new EnumMap<>(PieceSlot.class);
        pieces.put(PieceSlot.HELMET, new PieceInfo(Tier.SCRAP, 60, 180, UNPAINTED, UNPAINTED));
        pieces.put(PieceSlot.TORSO, new PieceInfo(Tier.SCRAP, 0, 180, LIME, UNPAINTED));
        pieces.put(PieceSlot.LEFT_LEG, new PieceInfo(Tier.SCRAP, 180, 180, NO_DYE, NO_DYE));

        // un pezzo, una regione: la condizione e l'altro colore restano, e un colore del livello resta il suo
        StationView helmet = view(STANDARD, pieces, HELMET);
        assertEquals(Map.of(PieceSlot.HELMET, new SuitView.PieceView(1, LIME, SCRAP_SECONDARY)),
                changed(helmet, PRIMARY, dye(LIME_DYE)));
        assertEquals(Map.of(PieceSlot.HELMET, new SuitView.PieceView(1, SCRAP_PRIMARY, BLUE)),
                changed(helmet, SECONDARY, dye(BLUE_DYE)));
        // "All" sul telaio di oggi: il secondario della gamba non si tocca, quello del pesante si'
        StationView all = view(STANDARD, pieces, ALL);
        assertEquals(Map.of(PieceSlot.HELMET, new SuitView.PieceView(1, SCRAP_PRIMARY, BLUE), PieceSlot.TORSO,
                new SuitView.PieceView(3, LIME, BLUE)), changed(all, SECONDARY, dye(BLUE_DYE)));
        assertEquals(new SuitView.PieceView(0, NO_DYE, BLUE),
                changed(view(HEAVY, pieces, ALL), SECONDARY, dye(BLUE_DYE)).get(PieceSlot.LEFT_LEG));
        // il predefinito: i colori del Rottame dove c'era una tinta, e nient'altro
        assertEquals(Map.of(PieceSlot.TORSO, new SuitView.PieceView(3, SCRAP_PRIMARY, SCRAP_SECONDARY),
                PieceSlot.LEFT_LEG, new SuitView.PieceView(0, SCRAP_PRIMARY, NO_DYE)),
                changed(all, PRIMARY, TIER_COLOUR));
        // la prova c'e' anche per una tinta che il giocatore non ha
        assertEquals(changed(all, PRIMARY, dye(RED_DYE)),
                changed(view(STANDARD, pieces, ALL, false, 1, have()), PRIMARY, dye(RED_DYE)));

        // ogni clic, sui due telai: la tuta in prova e' quella della vista che arriva dopo averlo pagato
        for (FrameBuild build : FrameBuild.values()) {
            for (int selection = 0; selection <= ALL; selection++) {
                StationView view = view(build, pieces, selection);
                for (PaintRegion region : PaintRegion.values()) {
                    for (StationTarget target : paintTargets()) {
                        PaintPlan plan = StationPaintRules.plan(view, region, target);
                        assertEquals(StationLayout.suitView(paid(view, plan)),
                                StationPaintRules.trial(StationLayout.suitView(view), view, plan),
                                target + ", " + region + ", selection " + selection + " on " + build);
                    }
                }
            }
        }
    }

    /** La tabella di design M4 §21.4, punto 8, senza i preset, con i testi inglesi. */
    @Test
    void costLinesFollowTheTable() {
        Map<PieceSlot, PieceInfo> helmet = Map.of(PieceSlot.HELMET, piece(UNPAINTED, UNPAINTED));
        Map<PieceSlot, PieceInfo> six = six(piece(UNPAINTED, UNPAINTED));
        int red = DyePalette.rgb(RED_DYE);

        // una tinta: basta, non basta
        assertCost("Red Dye", "Cost: 1, you have 4", false,
                view(STANDARD, helmet, HELMET, false, 1, have(RED_DYE, 4)), dye(RED_DYE));
        assertCost("Red Dye", "Cost: 6, you have 3", true,
                view(STANDARD, six, ALL, false, 1, have(RED_DYE, 3)), dye(RED_DYE));
        assertCost("Red Dye", "Cost: 1, you have 1", false,
                view(STANDARD, helmet, HELMET, false, 1, have(RED_DYE, 1)), dye(RED_DYE));
        // il conto e' quello della regione scelta: i secondari di "All" sul telaio di oggi sono quattro, i primari sei
        StationView fourBlue = view(STANDARD, six, ALL, false, 1, have(BLUE_DYE, 4));
        assertCost("Blue Dye", "Cost: 4, you have 4", false, fourBlue, SECONDARY, dye(BLUE_DYE));
        assertCost("Blue Dye", "Cost: 6, you have 4", true, fourBlue, PRIMARY, dye(BLUE_DYE));
        // gia' su tutte le regioni scelte: vince su tutto il resto
        Map<PieceSlot, PieceInfo> painted = Map.of(PieceSlot.HELMET, piece(red, UNPAINTED));
        assertCost("Red Dye", "Nothing to change", false,
                view(STANDARD, painted, HELMET, false, 1, have()), dye(RED_DYE));
        assertCost("Red Dye", "Nothing to change", false,
                view(STANDARD, painted, HELMET, true, 0, have()), dye(RED_DYE));
        // in creativa; con il costo a 0, che vince sulla creativa
        assertCost("Red Dye", "Free in creative", false,
                view(STANDARD, six, ALL, true, 1, have()), dye(RED_DYE));
        assertCost("Red Dye", "Free", false, view(STANDARD, six, ALL, false, 0, have()), dye(RED_DYE));
        assertCost("Red Dye", "Free", false, view(STANDARD, six, ALL, true, 0, have()), dye(RED_DYE));
        // il predefinito e' gratis per tutti; se e' gia' cosi', nulla da cambiare
        for (boolean free : new boolean[] {false, true}) {
            assertCost("Tier color", "Free", false, view(STANDARD, painted, HELMET, free, 1, have()), TIER_COLOUR);
            assertCost("Tier color", "Nothing to change", false,
                    view(STANDARD, helmet, HELMET, free, 1, have()), TIER_COLOUR);
        }

        // "Repair" e "Max": la prima riga, il nome del materiale, la sa solo il registro del gioco
        Map<PieceSlot, PieceInfo> worn = Map.of(PieceSlot.HELMET, scrap(45));
        assertRepairCost("Cost: 1, you have 12", false, repairView(worn, HELMET, false, 12), REPAIR);
        assertRepairCost("Cost: 3, you have 12", false, repairView(worn, HELMET, false, 12), REPAIR_ALL);
        for (StationTarget button : List.of(REPAIR, REPAIR_ALL)) {
            assertRepairCost("Cost: 1, you have 0", true, repairView(worn, HELMET, false, 0), button);
            // sei bisogni e due lingotti: il clic ne usa due, mai piu' di quelli che ci sono
            assertRepairCost("Cost: 2, you have 2", false, repairView(six(scrap(0)), ALL, false, 2), button);
            assertRepairCost("Free in creative", false, repairView(worn, HELMET, true, 0), button);
            assertEquals(List.of(), StationPaintRules.costLines(repairView(worn, HELMET, false, 12), PRIMARY, button));
            // nulla da riparare: la cella, uno slot vuoto, un pezzo che la stazione non ripara, tutto al massimo
            for (boolean free : new boolean[] {false, true}) {
                PieceInfo industrial = new PieceInfo(Tier.INDUSTRIAL, 100, 240, UNPAINTED, UNPAINTED, 0);
                for (StationView nothing : List.of(repairView(worn, CELL, free, 12),
                        repairView(worn, HELMET + 1, free, 12), repairView(six(industrial), ALL, free, 12),
                        repairView(six(scrap(180)), ALL, free, 12))) {
                    assertEquals(Optional.empty(), StationPaintRules.repairCost(nothing, button), nothing.toString());
                }
            }
        }
        // ogni altro widget non ha un costo di riparazione
        for (Widget widget : Widget.values()) {
            if (widget != Widget.REPAIR && widget != Widget.REPAIR_ALL) {
                assertEquals(Optional.empty(), StationPaintRules.repairCost(repairView(worn, HELMET, false, 12),
                        new StationTarget(widget, 0)), widget.toString());
            }
        }
    }

    /**
     * Le righe inglesi stanno nella vaschetta con il nome piu' lungo e i conti piu' alti: 384 tinte, "All" con la
     * config al massimo, e 2 368, un inventario pieno (design M4 §21.3, punto 4). Una riga piu' lunga perde la fine.
     */
    @Test
    void costLinesFitTheirRow() {
        // la misura e' quella del gioco: tre larghezze note di "Max: N", in pixel che si vedono (§21.4, punto 10)
        assertEquals(29, width("Max: 3") - 1);
        assertEquals(35, width("Max: 24") - 1);
        assertEquals(47, width("Max: 999+") - 1);

        List<Line> lines = new ArrayList<>();
        Map<PieceSlot, PieceInfo> six = six(piece(UNPAINTED, UNPAINTED));
        for (int dye : new int[] {LIGHT_GRAY_DYE, LIGHT_BLUE_DYE}) {
            for (int count : new int[] {2368, 383}) {
                lines.addAll(StationPaintRules.costLines(view(STANDARD, six, ALL, false, 64, have(dye, count)),
                        PRIMARY, dye(dye)));
            }
            lines.addAll(StationPaintRules.costLines(view(STANDARD, six, ALL, true, 64, have()), PRIMARY, dye(dye)));
            lines.addAll(StationPaintRules.costLines(view(STANDARD, six, ALL, false, 0, have()), PRIMARY, dye(dye)));
        }
        lines.addAll(StationPaintRules.costLines(view(STANDARD, six, ALL), PRIMARY, TIER_COLOUR));
        // sei pezzi da 64 punti, uno per unita': anche "Max" costa 384
        PieceInfo slow = new PieceInfo(Tier.SCRAP, 0, 64, UNPAINTED, UNPAINTED, 1);
        lines.add(StationPaintRules.repairCost(repairView(six(slow), ALL, false, 2368), REPAIR_ALL).orElseThrow());
        List<String> texts = lines.stream().map(StationPaintRulesTest::english).toList();
        assertTrue(texts.containsAll(List.of("Light Gray Dye", "Light Blue Dye", "Cost: 384, you have 2368",
                "Cost: 384, you have 383", "Free in creative", "Free", "Tier color", "Nothing to change")),
                texts.toString());
        for (String text : texts) {
            assertTrue(width(text) <= 126, text + " is " + width(text) + " pixels wide");
            assertEquals(text, StationLayout.fitLine(text, StationLayout.COST_WIDTH, StationPaintRulesTest::width));
        }
        assertEquals(126, width("Cost: 384, you have 2368"), "the widest line");

        // una riga piu' lunga, qui di sei pixel, perde i caratteri della fine e si chiude con i puntini
        String longer = "Cost: 2368, you have 2368";
        assertEquals(132, width(longer));
        String cut = StationLayout.fitLine(longer, StationLayout.COST_WIDTH, StationPaintRulesTest::width);
        assertEquals("Cost: 2368, you have 23...", cut);
        assertTrue(width(cut) <= 126, cut + " is " + width(cut) + " pixels wide");
        // lo spazio rimasto alla fine se ne va prima dei puntini, come nelle risposte
        assertEquals("Light...", StationLayout.fitLine("Light Gray Dye", width("Light ..."),
                StationPaintRulesTest::width));

        // le due righe riempiono la vaschetta 178,206-306,223, e finiscono dove finiscono quelle di una risposta
        int end = StationLayout.COST_X + StationLayout.COST_WIDTH;
        assertEquals(180, StationLayout.COST_X);
        assertEquals(306, end);
        assertEquals(StationLayout.REPLY_X + StationLayout.REPLY_WIDTH, end);
        assertEquals(206, StationLayout.COST_TOP_NAME);
        assertEquals(215, StationLayout.COST_TOP_COST);
    }

    /** I sedici numeri della tavolozza e il predefinito: tutto cio' che dipinge. */
    private static List<StationTarget> paintTargets() {
        List<StationTarget> targets = new ArrayList<>();
        for (int dye = 0; dye < 16; dye++) {
            targets.add(dye(dye));
        }
        targets.add(TIER_COLOUR);
        return targets;
    }

    private static StationTarget dye(int dye) {
        return new StationTarget(Widget.DYE, dye);
    }

    private static StationTarget region(PaintRegion region) {
        return new StationTarget(Widget.REGION, region.ordinal());
    }

    /** Un pezzo Rottame intero con quei due colori. */
    private static PieceInfo piece(int primary, int secondary) {
        return new PieceInfo(Tier.SCRAP, 180, 180, primary, secondary);
    }

    /** Un pezzo Rottame da 180 alla durata data, che la stazione ripara di 45 punti a unita'. */
    private static PieceInfo scrap(int durability) {
        return new PieceInfo(Tier.SCRAP, durability, 180, UNPAINTED, UNPAINTED, 45);
    }

    /** I sei pezzi, tutti uguali. */
    private static Map<PieceSlot, PieceInfo> six(PieceInfo each) {
        Map<PieceSlot, PieceInfo> six = new EnumMap<>(PieceSlot.class);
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

    /** I dati della vernice: il costo di un preset, 9, non e' mai quello di una tinta. */
    private static StationView.PaintInfo paint(int dyesPerRegion, List<Integer> dyes) {
        return new StationView.PaintInfo(dyes, dyesPerRegion, 9, StationView.PaintInfo.NONE.presets(), false);
    }

    /** La vista di chi ha una pila di ogni tinta e ne paga una per regione. */
    private static StationView view(FrameBuild build, Map<PieceSlot, PieceInfo> pieces, int selection) {
        return view(build, pieces, selection, false, 1, PLENTY);
    }

    /** La vista di quei pezzi con quella scelta, in creativa ({@code free}) o no, con quel costo e quelle tinte. */
    private static StationView view(FrameBuild build, Map<PieceSlot, PieceInfo> pieces, int selection, boolean free,
            int dyesPerRegion, List<Integer> dyes) {
        return new StationView(pieces, Optional.empty(), false, false, false, false, selection, false, free, "", 0,
                Optional.empty(), build).withPaint(paint(dyesPerRegion, dyes));
    }

    /** Una vista con i dati della riparazione: il lingotto di ferro, e quanti ne ha il giocatore. */
    private static StationView repairView(Map<PieceSlot, PieceInfo> pieces, int selection, boolean free, int count) {
        return new StationView(pieces, Optional.empty(), false, false, false, false, selection, false, free,
                "minecraft:iron_ingot", count, Optional.empty()).withPaint(paint(1, PLENTY));
    }

    /** I pezzi che nella tuta in prova non sono quelli della tuta vera; gli slot sono gli stessi. */
    private static Map<PieceSlot, SuitView.PieceView> changed(StationView view, PaintRegion region,
            StationTarget target) {
        SuitView suit = StationLayout.suitView(view);
        SuitView trial = StationPaintRules.trial(suit, view, StationPaintRules.plan(view, region, target));
        assertEquals(suit.pieces().keySet(), trial.pieces().keySet(), "slots on trial");
        Map<PieceSlot, SuitView.PieceView> changed = new EnumMap<>(PieceSlot.class);
        trial.pieces().forEach((slot, look) -> {
            if (!look.equals(suit.pieces().get(slot))) {
                changed.put(slot, look);
            }
        });
        return changed;
    }

    /** La vista che il server manda dopo aver applicato il piano: gli stessi pezzi, con i colori nuovi. */
    private static StationView paid(StationView view, PaintPlan plan) {
        Map<PieceSlot, PieceInfo> pieces = new EnumMap<>(PieceSlot.class);
        pieces.putAll(view.pieces());
        plan.after().forEach((slot, colours) -> pieces.computeIfPresent(slot, (same, old) -> new PieceInfo(old.tier(),
                old.durability(), old.maxDurability(), colours.primary(), colours.secondary(), old.unitPoints())));
        return view(view.build(), pieces, view.selection());
    }

    /** Con Primary scelta il bersaglio ha due righe con quei testi, la seconda in rosso o no. */
    private static void assertCost(String name, String cost, boolean red, StationView view, StationTarget target) {
        assertCost(name, cost, red, view, PRIMARY, target);
    }

    /** Con quella regione scelta il bersaglio ha due righe con quei testi, la seconda in rosso o no. */
    private static void assertCost(String name, String cost, boolean red, StationView view, PaintRegion chosen,
            StationTarget target) {
        List<Line> lines = StationPaintRules.costLines(view, chosen, target);
        assertEquals(List.of(name, cost), lines.stream().map(StationPaintRulesTest::english).toList());
        assertEquals(List.of(false, red), lines.stream().map(Line::missing).toList(), "red lines of " + lines);
    }

    /** "Repair" o "Max" hanno quella seconda riga, in rosso o no. */
    private static void assertRepairCost(String cost, boolean red, StationView view, StationTarget target) {
        Line line = StationPaintRules.repairCost(view, target).orElseThrow();
        assertEquals(cost, english(line), target.toString());
        assertEquals(red, line.missing(), "red " + line);
    }

    /** La riga come la scrive un client in inglese. */
    private static String english(Line line) {
        return String.format(text(line.key()), line.args().stream()
                .map(arg -> arg.translatable() ? text(arg.text()) : arg.text()).toArray());
    }

    /**
     * Il testo inglese di una chiave: quello del file della mod o, per il nome di una tinta, quello del gioco, cioe' il
     * suo nome con le iniziali maiuscole e "Dye".
     */
    private static String text(String key) {
        if (key.startsWith("item.minecraft.") && key.endsWith("_dye")) {
            StringBuilder name = new StringBuilder();
            for (String word : key.substring("item.minecraft.".length()).split("_")) {
                name.append(name.isEmpty() ? "" : " ").append(Character.toUpperCase(word.charAt(0)))
                        .append(word.substring(1));
            }
            return name.toString();
        }
        assertTrue(enUs.has(key), "en_us.json lacks " + key);
        return enUs.get(key).getAsString();
    }

    /** La larghezza di un testo ASCII nel font del gioco, come la dice {@code Font.width}: gli avanzamenti sommati. */
    private static int width(String text) {
        return text.chars().map(StationPaintRulesTest::advance).sum();
    }

    /**
     * L'avanzamento di un carattere ASCII stampabile nel font del gioco: le colonne del suo disegno piu' una vuota, e 4
     * per lo spazio. Lo stesso su ogni versione.
     */
    private static int advance(int c) {
        assertTrue(c >= 0x20 && c <= 0x7E, "not a printable ASCII character: " + c);
        if ("!',.:;i|".indexOf(c) >= 0) {
            return 2;
        }
        if ("`l".indexOf(c) >= 0) {
            return 3;
        }
        if (" \"()*I[]t{}".indexOf(c) >= 0) {
            return 4;
        }
        if ("<>fk".indexOf(c) >= 0) {
            return 5;
        }
        return "@~".indexOf(c) >= 0 ? 7 : 6;
    }
}
