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
import com.toxineren.exoframes.core.station.ColorPreset;
import com.toxineren.exoframes.core.station.Colors;
import com.toxineren.exoframes.core.station.DyePalette;
import com.toxineren.exoframes.core.station.PaintPlan;
import com.toxineren.exoframes.core.station.PaintRegion;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.core.station.StationView.PaintInfo;
import com.toxineren.exoframes.core.station.StationView.PieceInfo;
import com.toxineren.exoframes.station.StationTexts;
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
 * sono larghe; dei tre preset i numeri di "applica" e di "salva", la tuta in prova, i colori della striscia, le righe
 * dei costi e i suggerimenti. Le tinte delle prove sono il lime sul primario e il blu sul secondario.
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

    /** Un preset con il lime e il blu in tutti e sei gli slot. */
    private static final ColorPreset LIME_AND_BLUE = preset(LIME, BLUE);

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
            if (!List.of(Widget.DYE, Widget.TIER_COLOUR, Widget.APPLY, Widget.SAVE).contains(widget)) {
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

    /** La tabella di design M4 §21.4, punto 8, con i testi inglesi; "applica" ha la sua prova, piu' sotto. */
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
        // un preset sul pesante, dodici regioni da 64 tinte
        for (int count : new int[] {768, 0}) {
            lines.addAll(StationPaintRules.costLines(presetView(HEAVY, six, ALL, false, 64, have(LIME_DYE, count),
                    preset(LIME, LIME)), PRIMARY, apply(0)));
        }
        List<String> texts = lines.stream().map(StationPaintRulesTest::english).toList();
        assertTrue(texts.containsAll(List.of("Light Gray Dye", "Light Blue Dye", "Cost: 384, you have 2368",
                "Cost: 384, you have 383", "Free in creative", "Free", "Tier color", "Nothing to change", "Preset 1",
                "Dyes: 768", "Dyes: 768, you lack 768")), texts.toString());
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

    /**
     * "Applica" manda 96 + il preset e "salva" 100 + il preset, qualunque sia la scelta del telaio; spenti non mandano
     * nulla (design M4 §21.4, punti 4 e 6).
     */
    @Test
    void presetClicksFollowTheTable() {
        Map<PieceSlot, PieceInfo> six = six(piece(UNPAINTED, UNPAINTED));
        for (FrameBuild build : FrameBuild.values()) {
            for (int selection = 0; selection <= ALL; selection++) {
                StationView view = presetView(build, six, selection, false, 1, PLENTY, LIME_AND_BLUE, LIME_AND_BLUE,
                        LIME_AND_BLUE);
                for (int preset = 0; preset < 3; preset++) {
                    for (PaintRegion chosen : PaintRegion.values()) {
                        String what = "preset " + preset + ", " + chosen + ", selection " + selection + " on " + build;
                        assertEquals(OptionalInt.of(96 + preset),
                                StationPaintRules.button(view, chosen, apply(preset)), "apply " + what);
                        assertEquals(OptionalInt.of(100 + preset),
                                StationPaintRules.button(view, chosen, save(preset)), "save " + what);
                    }
                }
            }
        }
        // ogni "applica" guarda il suo preset; "salva" non guarda che cosa c'e' gia'
        StationView onlySecond = presetView(STANDARD, six, HELMET, false, 1, PLENTY, ColorPreset.EMPTY, LIME_AND_BLUE);
        assertEquals(List.of(OptionalInt.empty(), OptionalInt.of(97), OptionalInt.empty()), List.of(
                StationPaintRules.button(onlySecond, PRIMARY, apply(0)),
                StationPaintRules.button(onlySecond, PRIMARY, apply(1)),
                StationPaintRules.button(onlySecond, PRIMARY, apply(2))));
        assertEquals(OptionalInt.of(102), StationPaintRules.button(onlySecond, PRIMARY, save(2)));

        // le tinte: sul telaio di oggi il preset ne vuole sei lime e quattro blu, tutte o niente
        List<Integer> enough = have(LIME_DYE, 6, BLUE_DYE, 4);
        List<Integer> oneShort = have(LIME_DYE, 6, BLUE_DYE, 3);
        assertPresetClicks(true, true, "enough dyes", presetView(STANDARD, six, CELL, false, 1, enough,
                LIME_AND_BLUE));
        assertPresetClicks(false, true, "a dye short", presetView(STANDARD, six, CELL, false, 1, oneShort,
                LIME_AND_BLUE));
        assertPresetClicks(true, true, "a dye short in creative", presetView(STANDARD, six, CELL, true, 1, oneShort,
                LIME_AND_BLUE));
        assertPresetClicks(true, true, "no dyes at cost 0", presetView(STANDARD, six, CELL, false, 0, have(),
                LIME_AND_BLUE));
        // un colore che nessuna tinta fa: solo in creativa, qualunque sia il costo
        for (int cost : new int[] {0, 1}) {
            ColorPreset noDye = preset(LIME, NO_DYE);
            assertPresetClicks(false, true, "a color no dye makes at cost " + cost,
                    presetView(STANDARD, six, ALL, false, cost, PLENTY, noDye));
            assertPresetClicks(true, true, "a color no dye makes in creative at cost " + cost,
                    presetView(STANDARD, six, ALL, true, cost, PLENTY, noDye));
        }
        // spenti anche in creativa: il preset vuoto, i colori che ci sono gia', un telaio senza pezzi, la sola lettura
        for (boolean free : new boolean[] {false, true}) {
            assertPresetClicks(false, true, "an empty preset, free " + free,
                    presetView(STANDARD, six, ALL, free, 1, PLENTY));
            assertPresetClicks(false, true, "the colours of the frame, free " + free,
                    presetView(STANDARD, six(piece(LIME, BLUE)), ALL, free, 1, PLENTY, LIME_AND_BLUE));
            assertPresetClicks(false, false, "a frame without pieces, free " + free,
                    presetView(STANDARD, Map.of(), HELMET, free, 1, PLENTY, LIME_AND_BLUE));
            assertPresetClicks(false, false, "read-only presets, free " + free,
                    readOnly(presetView(STANDARD, six, ALL, free, 1, PLENTY, LIME_AND_BLUE)));
        }
    }

    /** "Applica" e "salva" del preset 1 mandano 96 e 100, o sono spenti e non mandano nulla. */
    private static void assertPresetClicks(boolean applyOn, boolean saveOn, String what, StationView view) {
        assertEquals(applyOn ? OptionalInt.of(96) : OptionalInt.empty(),
                StationPaintRules.button(view, PRIMARY, apply(0)), "apply with " + what);
        assertEquals(saveOn ? OptionalInt.of(100) : OptionalInt.empty(),
                StationPaintRules.button(view, PRIMARY, save(0)), "save with " + what);
    }

    /**
     * Con il mouse su "applica" la tuta ha i colori del preset nei soli pezzi montati, qualunque sia la scelta e anche
     * se non si puo' pagare: i pezzi che mancano non compaiono, uno slot che il preset non ha resta com'e', e il
     * secondario di una gamba cambia solo sul pesante (design M4 §21.4, punto 7). La striscia mostra invece cio' che e'
     * salvato, uguale sui due telai (punto 5).
     */
    @Test
    void trialOfAPresetSkipsAbsentPieces() {
        Map<PieceSlot, Colors> saved = new EnumMap<>(PieceSlot.class);
        saved.put(PieceSlot.HELMET, new Colors(LIME, BLUE));
        saved.put(PieceSlot.TORSO, new Colors(UNPAINTED, BLUE));
        saved.put(PieceSlot.LEFT_LEG, new Colors(LIME, BLUE));
        saved.put(PieceSlot.RIGHT_LEG, new Colors(NO_DYE, UNPAINTED));
        Map<PieceSlot, PieceInfo> pieces = new EnumMap<>(PieceSlot.class);
        pieces.put(PieceSlot.HELMET, new PieceInfo(Tier.SCRAP, 60, 180, UNPAINTED, UNPAINTED));
        pieces.put(PieceSlot.TORSO, new PieceInfo(Tier.INDUSTRIAL, 240, 240, LIME, LIME));
        pieces.put(PieceSlot.LEFT_ARM, new PieceInfo(Tier.SCRAP, 0, 180, LIME, LIME));
        pieces.put(PieceSlot.LEFT_LEG, piece(NO_DYE, NO_DYE));

        OptionalInt none = OptionalInt.empty();
        List<OptionalInt> strip = List.of(OptionalInt.of(LIME), OptionalInt.of(BLUE), OptionalInt.of(SCRAP_PRIMARY),
                OptionalInt.of(BLUE), none, none, none, none, OptionalInt.of(LIME), OptionalInt.of(BLUE),
                OptionalInt.of(NO_DYE), OptionalInt.of(SCRAP_SECONDARY));
        for (FrameBuild build : FrameBuild.values()) {
            Map<PieceSlot, SuitView.PieceView> trial = Map.of(
                    PieceSlot.HELMET, new SuitView.PieceView(1, LIME, BLUE),
                    PieceSlot.TORSO, new SuitView.PieceView(0, SCRAP_PRIMARY, BLUE),
                    PieceSlot.LEFT_LEG, new SuitView.PieceView(0, LIME, build == HEAVY ? BLUE : NO_DYE));
            for (int selection = 0; selection <= ALL; selection++) {
                StationView view = presetView(build, pieces, selection, false, 1, have(), new ColorPreset(saved));
                String what = "selection " + selection + " on " + build;
                assertEquals(trial, changed(view, PRIMARY, apply(0)), what);
                PaintPlan plan = StationPaintRules.plan(view, PRIMARY, apply(0));
                assertEquals(StationLayout.suitView(paid(view, plan)),
                        StationPaintRules.trial(StationLayout.suitView(view), view, plan), "after paying, " + what);
                assertEquals(strip, StationPaintRules.presetBoxes(view, 0), "the strip, " + what);
                // un preset vuoto non ha caselle, e ne' lui ne' "salva" mettono un colore in prova
                assertEquals(List.of(), StationPaintRules.presetBoxes(view, 1), what);
                assertEquals(Map.of(), changed(view, PRIMARY, apply(1)), what);
                assertEquals(Map.of(), changed(view, PRIMARY, save(0)), what);
                assertEquals(Map.of(), changed(readOnly(view), PRIMARY, apply(0)), "read-only, " + what);
            }
        }
        // anche un colore che nessuna tinta fa, che il clic rifiuta
        StationView refused = presetView(STANDARD, Map.of(PieceSlot.HELMET, piece(LIME, LIME)), ALL, false, 1, PLENTY,
                preset(NO_DYE, NO_DYE));
        assertEquals(Map.of(PieceSlot.HELMET, new SuitView.PieceView(0, NO_DYE, NO_DYE)),
                changed(refused, PRIMARY, apply(0)));
        // un colore del livello nella striscia: del pezzo montato in quello slot, o del Rottame se e' vuoto
        StationView view = view(STANDARD, pieces, ALL);
        assertEquals(Tier.INDUSTRIAL, StationPaintRules.presetTier(view, PieceSlot.TORSO));
        assertEquals(Tier.SCRAP, StationPaintRules.presetTier(view, PieceSlot.RIGHT_LEG));
    }

    /**
     * Le righe dei costi e i suggerimenti di "applica" e di "salva" (design M4 §21.4, punti 6 e 8), con i testi
     * inglesi: vale la prima riga della tabella che fa al caso.
     */
    @Test
    void presetLinesAndTooltipsFollowTheTable() {
        Map<PieceSlot, PieceInfo> six = six(piece(UNPAINTED, UNPAINTED));
        List<String> nothing = List.of();
        List<String> noChange = List.of("Preset 1", "Nothing to change");
        List<String> title = List.of("Apply preset 1");

        // le tinte che vuole, una riga per tinta nell'ordine della tavolozza; quelle che mancano in rosso, e quante
        assertApply(List.of("Preset 1", "Dyes: 10"), List.of("Apply preset 1", "6 × Lime Dye", "4 × Blue Dye"),
                presetView(STANDARD, six, HELMET, false, 1, have(LIME_DYE, 6, BLUE_DYE, 4), LIME_AND_BLUE));
        assertApply(List.of("Preset 1", "Dyes: 10, you lack 2 (red)"),
                List.of("Apply preset 1", "6 × Lime Dye", "4 × Blue Dye (red)"),
                presetView(STANDARD, six, HELMET, false, 1, have(LIME_DYE, 64, BLUE_DYE, 2), LIME_AND_BLUE));
        assertApply(List.of("Preset 1", "Dyes: 24, you lack 15 (red)"),
                List.of("Apply preset 1", "12 × Lime Dye (red)", "12 × Blue Dye (red)"),
                presetView(HEAVY, six, HELMET, false, 2, have(LIME_DYE, 2, BLUE_DYE, 7), LIME_AND_BLUE));
        // dodici tinte diverse, una per regione del pesante: dodici righe sotto il titolo
        Map<PieceSlot, Colors> twelve = new EnumMap<>(PieceSlot.class);
        List<String> rows = new ArrayList<>(title);
        for (PieceSlot slot : PieceSlot.values()) {
            twelve.put(slot, new Colors(DyePalette.rgb(2 * slot.ordinal()), DyePalette.rgb(2 * slot.ordinal() + 1)));
            rows.add("1 × " + text(DyePalette.nameKey(2 * slot.ordinal())));
            rows.add("1 × " + text(DyePalette.nameKey(2 * slot.ordinal() + 1)));
        }
        assertEquals(13, rows.size());
        assertApply(List.of("Preset 1", "Dyes: 12"), rows,
                presetView(HEAVY, six, ALL, false, 1, PLENTY, new ColorPreset(twelve)));

        // nessuna tinta da pagare: solo colori del livello, o il costo a 0, che vince sulla creativa; poi la creativa
        for (boolean free : new boolean[] {false, true}) {
            assertApply(List.of("Preset 1", "Free"), title, presetView(STANDARD, six(piece(LIME, BLUE)), ALL, free, 1,
                    have(), preset(UNPAINTED, UNPAINTED)));
            assertApply(List.of("Preset 1", "Free"), title, presetView(STANDARD, six, ALL, free, 0, have(),
                    LIME_AND_BLUE));
        }
        assertApply(List.of("Preset 1", "Free in creative"), title, presetView(STANDARD, six, ALL, true, 1, have(),
                LIME_AND_BLUE));

        // un colore che nessuna tinta fa, anche se altre tinte mancano; in creativa si applica, e non e' un colore del
        // livello: "Free" solo con il costo a 0
        ColorPreset noDye = preset(NO_DYE, NO_DYE);
        for (ColorPreset refused : List.of(noDye, preset(LIME, NO_DYE))) {
            for (int cost : new int[] {0, 1}) {
                assertApply(nothing, List.of("The preset has a color no dye makes"),
                        presetView(STANDARD, six, ALL, false, cost, have(), refused));
            }
        }
        assertApply(List.of("Preset 1", "Free in creative"), title, presetView(STANDARD, six, ALL, true, 1, have(),
                noDye));
        assertApply(List.of("Preset 1", "Free"), title, presetView(STANDARD, six, ALL, true, 0, have(), noDye));

        for (boolean free : new boolean[] {false, true}) {
            for (int cost : new int[] {0, 1}) {
                // i colori che ci sono gia', anche uno che nessuna tinta fa
                assertApply(noChange, List.of("Nothing to change"), presetView(STANDARD, six(piece(LIME, BLUE)), ALL,
                        free, cost, have(), LIME_AND_BLUE));
                assertApply(noChange, List.of("Nothing to change"), presetView(STANDARD, six(piece(NO_DYE, NO_DYE)),
                        ALL, free, cost, have(), noDye));
                // un telaio senza pezzi, che si apre con l'elmo vuoto scelto
                StationView bare = presetView(HEAVY, Map.of(), HELMET, free, cost, PLENTY, LIME_AND_BLUE);
                assertApply(noChange, List.of("Nothing to change"), bare);
                assertSave(List.of("No pieces to save"), bare, 0);
                // un preset vuoto, con il suo numero, vince su un telaio senza pezzi
                assertEquals(List.of("Preset 3 is empty"), shown(StationPaintRules.tooltip(bare, PRIMARY, apply(2))));
                assertEquals(nothing, shown(StationPaintRules.costLines(bare, PRIMARY, apply(2))));
                assertApply(nothing, List.of("Preset 1 is empty"), presetView(STANDARD, six, ALL, free, cost, PLENTY));
                // la sola lettura vince su tutto; il server manda allora tre preset vuoti
                for (StationView view : List.of(bare, presetView(STANDARD, six, ALL, free, cost, PLENTY),
                        presetView(STANDARD, six, ALL, free, cost, PLENTY, LIME_AND_BLUE))) {
                    assertApply(nothing, List.of("Presets are read-only on this server"), readOnly(view));
                    assertSave(List.of("Presets are read-only on this server"), readOnly(view), 0);
                }
            }
            // "salva" acceso, con o senza tinte: su un preset vuoto e su uno pieno, anche con gli stessi colori
            StationView view = presetView(STANDARD, six(piece(LIME, BLUE)), CELL, free, 1, have(), LIME_AND_BLUE);
            assertSave(List.of("Save the frame's colors to preset 1", "Replaces its colors"), view, 0);
            assertSave(List.of("Save the frame's colors to preset 2"), view, 1);
        }

        // la scelta non conta: con la cella le stesse righe, mentre per una tinta non ce n'e' nessuna
        StationView helmet = presetView(STANDARD, six, HELMET, false, 1, have(LIME_DYE, 5), LIME_AND_BLUE);
        StationView cell = helmet.withSelection(CELL);
        assertEquals(StationPaintRules.costLines(helmet, PRIMARY, apply(0)),
                StationPaintRules.costLines(cell, SECONDARY, apply(0)));
        assertEquals(StationPaintRules.tooltip(helmet, PRIMARY, apply(0)),
                StationPaintRules.tooltip(cell, SECONDARY, apply(0)));
        assertApply(List.of("Preset 1", "Dyes: 10, you lack 5 (red)"),
                List.of("Apply preset 1", "6 × Lime Dye (red)", "4 × Blue Dye (red)"), cell);
        assertEquals(nothing, shown(StationPaintRules.costLines(cell, PRIMARY, dye(LIME_DYE))));

        // le scritte delle righe stanno nel loro posto
        assertEquals("Presets", text(StationTexts.PRESETS));
        assertTrue(width("Presets") <= StationLayout.PRESETS_LABEL.width(), "Presets is " + width("Presets"));
        assertEquals("empty", text(StationTexts.PRESET_EMPTY));
        assertTrue(width("empty") <= StationLayout.presetEmptyLabel(2).width(), "empty is " + width("empty"));
        assertTrue(width("3") <= StationLayout.presetNumber(2).width(), "3 is " + width("3"));
    }

    /** "Applica" sul preset 1 ha quelle righe dei costi e quel suggerimento; " (red)" chiude una riga in rosso. */
    private static void assertApply(List<String> cost, List<String> tooltip, StationView view) {
        assertEquals(cost, shown(StationPaintRules.costLines(view, PRIMARY, apply(0))), "cost lines " + brief(view));
        assertEquals(tooltip, shown(StationPaintRules.tooltip(view, PRIMARY, apply(0))), "tooltip " + brief(view));
    }

    /** "Salva" su quel preset ha quel suggerimento e nessuna riga dei costi. */
    private static void assertSave(List<String> tooltip, StationView view, int preset) {
        assertEquals(tooltip, shown(StationPaintRules.tooltip(view, PRIMARY, save(preset))), "tooltip " + brief(view));
        assertEquals(List.of(), shown(StationPaintRules.costLines(view, PRIMARY, save(preset))), "cost " + brief(view));
    }

    /** Di quale vista parla un messaggio, in breve. */
    private static String brief(StationView view) {
        return "with " + view.pieces().size() + " pieces on " + view.build() + ", selection " + view.selection()
                + ", free " + view.free() + ", " + view.paint().presetDyesPerRegion() + " dyes per region";
    }

    /** Le righe in inglese, con " (red)" in fondo a quelle in rosso. */
    private static List<String> shown(List<Line> lines) {
        return lines.stream().map(line -> english(line) + (line.missing() ? " (red)" : "")).toList();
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

    private static StationTarget apply(int preset) {
        return new StationTarget(Widget.APPLY, preset);
    }

    private static StationTarget save(int preset) {
        return new StationTarget(Widget.SAVE, preset);
    }

    /** Un preset con quei due colori in tutti e sei gli slot. */
    private static ColorPreset preset(int primary, int secondary) {
        Map<PieceSlot, Colors> slots = new EnumMap<>(PieceSlot.class);
        for (PieceSlot slot : PieceSlot.values()) {
            slots.put(slot, new Colors(primary, secondary));
        }
        return new ColorPreset(slots);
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
    private static PaintInfo paint(int dyesPerRegion, List<Integer> dyes) {
        return new PaintInfo(dyes, dyesPerRegion, 9, PaintInfo.NONE.presets(), false);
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

    /**
     * La vista di chi ha quei preset, vuoti quelli non dati, dove una loro regione che cambia vuole
     * {@code dyesPerRegion} tinte; il costo di una tinta della tavolozza, 9, non e' mai quello.
     */
    private static StationView presetView(FrameBuild build, Map<PieceSlot, PieceInfo> pieces, int selection,
            boolean free, int dyesPerRegion, List<Integer> dyes, ColorPreset... presets) {
        List<ColorPreset> three = new ArrayList<>(PaintInfo.NONE.presets());
        for (int preset = 0; preset < presets.length; preset++) {
            three.set(preset, presets[preset]);
        }
        return view(build, pieces, selection, free, 9, dyes)
                .withPaint(new PaintInfo(dyes, 9, dyesPerRegion, three, false));
    }

    /** La stessa vista con i preset in sola lettura. */
    private static StationView readOnly(StationView view) {
        PaintInfo paint = view.paint();
        return view.withPaint(new PaintInfo(paint.dyes(), paint.dyesPerRegion(), paint.presetDyesPerRegion(),
                paint.presets(), true));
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
