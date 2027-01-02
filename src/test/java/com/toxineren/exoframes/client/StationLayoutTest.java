package com.toxineren.exoframes.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.toxineren.exoframes.client.StationLayout.ButtonState;
import com.toxineren.exoframes.client.StationLayout.Cursor;
import com.toxineren.exoframes.client.StationLayout.Material;
import com.toxineren.exoframes.client.StationLayout.Rect;
import com.toxineren.exoframes.compat.client.SuitView;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceCondition;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.frame.FrameBuild;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.module.MountedModule;
import com.toxineren.exoframes.core.station.DyePalette;
import com.toxineren.exoframes.core.station.PaintRegion;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.station.StationMenu;
import com.toxineren.exoframes.station.StationTexts;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.ToIntFunction;
import org.junit.jupiter.api.Test;

/**
 * La disposizione della schermata della stazione (design §5.3, §5.4 e §5.12): i riquadri dentro la schermata e senza
 * sovrapposizioni, la schermata intera alla grandezza minima dell'interfaccia, i punti che le sequenze di
 * tools/client/ cliccano a 960x540 con la scala 2, i colori delle condizioni, il giro dell'anteprima, la vista della
 * tuta dalla vista del telaio e nessun colore magenta per i controlli degli scatti; i posti sotto il puntatore e i
 * numeri dei clic (design §5.3 e §5.6), l'intestazione che perde il massimo quando non ci sta, il disegno di ogni
 * widget nel suo stato, le righe del suggerimento del lucchetto dalla vista; i disegni della texture della schermata
 * (parte 4d), letti dalla PNG del mod: ogni texel in un disegno con il suo nome, lo sfondo opaco, nessun magenta, la
 * grandezza dei rettangoli che riempiono e i colori esatti della legenda; la risposta della stazione nella riga dei
 * costi (design M4 §19.3), al piu' due righe chiuse da "...", e i suoi 60 tick da un numero nuovo; i suggerimenti dei
 * widget, che quella riga non la coprono (design M4 §21.4, punto 6); i widget della riparazione (design M4 §19.4): il
 * riquadro del materiale nel suo stato, "Ripara" e "Tutto" che mandano il loro numero solo quando possono fare
 * qualcosa, la ragione dei pulsanti spenti, i loro disegni e le etichette con il tetto; il clic sul lucchetto, solo con
 * {@code canToggleLock}; la corporatura del telaio, che passa dalla sua vista a quella della tuta (design exoframe
 * pesante §12.11), e le luci dell'anteprima, dalla cella della vista (design exoframe pesante §12.8); i posti della
 * vernice e dei preset (design M4 §21.4), grandi quanto i loro disegni, e le sedici tinte della tavolozza, che non
 * contano come magenta; la striscia dei moduli e la pagina "Craft", che copre la riparazione e la vernice con il
 * pannello liscio dello sfondo (design moduli §7.1). Che cosa c'e' sotto il puntatore lo prova StationTargetTest, che
 * cosa fa la vernice StationPaintRulesTest, che cosa fanno i moduli StationModuleRulesTest.
 */
class StationLayoutTest {
    /** La scala dell'interfaccia della sequenza del client: finestra 960x540, interfaccia 480x270. */
    private static final int SCALE = 2;
    private static final int GUI_WIDTH = 480;
    private static final int GUI_HEIGHT = 270;
    /** Il passo degli slot del gioco base, cornice compresa. */
    private static final int SLOT = 18;

    private static final Rect SCREEN = new Rect(0, 0, StationLayout.WIDTH, StationLayout.HEIGHT);
    /**
     * Il rosso della redstone della cella: il bordo del suo posto e la sua barra della carica. Il codice non lo scrive
     * piu' (sta nei disegni della texture, CELL_RED di tools/art/gui_layout.py): lo legge solo questa prova.
     */
    private static final int CELL_RED = 0xFFC81E1E;

    /** Una larghezza finta dei testi: 6 pixel per carattere, come le lettere larghe del font del gioco. */
    private static final ToIntFunction<String> SIX_PER_CHARACTER = text -> 6 * text.length();

    @Test
    void widgetsStayInsideTheScreenAndDoNotOverlap() {
        for (Map.Entry<String, Rect> entry : table().entrySet()) {
            Rect r = entry.getValue();
            assertTrue(r.width() > 0 && r.height() > 0, entry.getKey() + " is empty: " + r);
            assertInside(entry.getKey(), r, "the screen", SCREEN);
        }
        assertEquals(List.of(PieceSlot.values()), new ArrayList<>(StationLayout.PIECE_SLOTS.keySet()),
                "the frame panel places");

        Map<String, Rect> places = places();
        // nel pannello del telaio "Tutti" sta accanto ai posti, senza toccare il secondo bordo della scelta
        Map<String, Rect> framePanel = new LinkedHashMap<>(places);
        framePanel.put("ALL_BUTTON", StationLayout.ALL_BUTTON);
        for (Map.Entry<String, Rect> entry : places.entrySet()) {
            assertInside(entry.getKey(), entry.getValue(), "FRAME_PANEL", StationLayout.FRAME_PANEL);
            // il secondo bordo della scelta, fuori dal primo, resta nel pannello e non tocca gli altri posti
            Rect ring = entry.getValue().grow(1);
            assertInside(entry.getKey() + "'s selection border", ring, "FRAME_PANEL", StationLayout.FRAME_PANEL);
            for (Map.Entry<String, Rect> other : framePanel.entrySet()) {
                if (!other.getKey().equals(entry.getKey())) {
                    assertFalse(overlap(ring, other.getValue()), entry.getKey() + "'s selection border "
                            + ring + " overlaps " + other.getKey() + " " + other.getValue());
                }
            }
        }
        assertInside("ALL_BUTTON", StationLayout.ALL_BUTTON, "FRAME_PANEL", StationLayout.FRAME_PANEL);
        // nel pannello centrale la freccia per smontare sta accanto al nome, sopra le altre parti dell'intestazione;
        // sotto la barra della durata il riquadro del materiale, "Ripara" e "Tutto", che non toccano l'intestazione,
        // sotto di loro le due regioni, le sedici tinte e il predefinito, e in fondo i moduli
        Map<String, Rect> header = header();
        header.put("UNMOUNT", StationLayout.UNMOUNT);
        header.putAll(repairWidgets());
        header.putAll(paintWidgets());
        header.putAll(moduleWidgets());
        for (Map.Entry<String, Rect> entry : header.entrySet()) {
            assertInside(entry.getKey(), entry.getValue(), "PIECE_PANEL", StationLayout.PIECE_PANEL);
        }
        // nel pannello dei preset l'etichetta, le tre righe e, in fondo, la riga dei costi
        Map<String, Rect> presets = presetWidgets();
        presets.put("COST_ROW", StationLayout.COST_ROW);
        for (Map.Entry<String, Rect> entry : presets.entrySet()) {
            assertInside(entry.getKey(), entry.getValue(), "PRESETS_PANEL", StationLayout.PRESETS_PANEL);
        }
        assertInside("PREVIEW_CLIP", StationLayout.PREVIEW_CLIP, "PREVIEW_PANEL", StationLayout.PREVIEW_PANEL);
        assertInside("ARROW_LEFT", StationLayout.ARROW_LEFT, "PREVIEW_CLIP", StationLayout.PREVIEW_CLIP);
        assertInside("ARROW_RIGHT", StationLayout.ARROW_RIGHT, "PREVIEW_CLIP", StationLayout.PREVIEW_CLIP);
        assertFalse(overlap(StationLayout.ARROW_LEFT, StationLayout.ARROW_RIGHT), "the two arrows");
        // le frecce a 3 pixel dai bordi del ritaglio, nel suo fondo, l'una lo specchio dell'altra
        Rect clip = StationLayout.PREVIEW_CLIP;
        assertEquals(3, StationLayout.ARROW_LEFT.x0() - clip.x0());
        assertEquals(3, clip.x1() - StationLayout.ARROW_RIGHT.x1());
        assertEquals(StationLayout.ARROW_LEFT.y0(), StationLayout.ARROW_RIGHT.y0());
        assertEquals(StationLayout.ARROW_LEFT.width(), StationLayout.ARROW_RIGHT.width());

        Map<String, Rect> blocks = new LinkedHashMap<>();
        blocks.put("FRAME_PANEL", StationLayout.FRAME_PANEL);
        blocks.put("PIECE_PANEL", StationLayout.PIECE_PANEL);
        blocks.put("PREVIEW_PANEL", StationLayout.PREVIEW_PANEL);
        blocks.put("INVENTORY_LABEL", StationLayout.INVENTORY_LABEL);
        blocks.put("INVENTORY", StationLayout.INVENTORY);
        blocks.put("HOTBAR", StationLayout.HOTBAR);
        blocks.put("TITLE", StationLayout.TITLE);
        blocks.put("STOWED", StationLayout.STOWED);
        blocks.put("SHIELD", StationLayout.SHIELD);
        blocks.put("LOCK", StationLayout.LOCK);
        blocks.put("PRESETS_PANEL", StationLayout.PRESETS_PANEL);
        assertNoOverlap(blocks);
        assertNoOverlap(framePanel);
        assertNoOverlap(header);
        assertNoOverlap(presets);

        // le righe dei preset, nei riquadri che lo sfondo tiene per loro: il numero, la striscia dei colori, "applica"
        // e "salva" uno accanto all'altro, e le dodici caselle in fila dentro il bordo della striscia (design M4 §21.4)
        assertEquals(new Rect(177, 140, 240, 149), StationLayout.PRESETS_LABEL);
        for (int preset = 0; preset < 3; preset++) {
            Rect row = new Rect(177, 150 + 18 * preset, 301, 166 + 18 * preset);
            Rect strip = StationLayout.presetStrip(preset);
            Map<String, Rect> parts = new LinkedHashMap<>();
            parts.put("presetNumber", StationLayout.presetNumber(preset));
            parts.put("presetStrip", strip);
            parts.put("presetApply", StationLayout.presetApply(preset));
            parts.put("presetSave", StationLayout.presetSave(preset));
            parts.forEach((name, r) -> assertInside(name, r, "the row of the preset", row));
            assertNoOverlap(parts);
            assertEquals(List.of(177, 184, 261, 283), parts.values().stream().map(Rect::x0).toList(),
                    "the parts of preset " + preset);
            for (int box = 0; box < 12; box++) {
                int left = strip.x0() + 1 + 6 * box;
                assertEquals(new Rect(left, strip.y0() + 1, left + 5, strip.y1() - 1),
                        StationLayout.presetBox(preset, box), "box " + box + " of preset " + preset);
            }
            assertInside("the last box", StationLayout.presetBox(preset, 11), "its strip", strip.grow(-1));
            // "empty", in un preset vuoto: quattro pixel dopo la prima casella, fino al bordo della striscia
            assertEquals(new Rect(189, row.y0() + 4, 257, row.y0() + 12), StationLayout.presetEmptyLabel(preset),
                    "\"empty\" in preset " + preset);
        }

        // le cornici dei 36 slot del menu, dagli angoli di StationMenu, riempiono inventario e barra
        int left = StationMenu.INVENTORY_X - 1;
        int top = StationMenu.INVENTORY_Y - 1;
        assertEquals(new Rect(left, top, left + 9 * SLOT, top + 3 * SLOT), StationLayout.INVENTORY,
                "INVENTORY and the menu's inventory slots");
        top = StationMenu.HOTBAR_Y - 1;
        assertEquals(new Rect(left, top, left + 9 * SLOT, top + SLOT), StationLayout.HOTBAR,
                "HOTBAR and the menu's hotbar slots");
    }

    @Test
    void screenFitsTheSmallestInterface() {
        assertEquals(2, StationLayout.leftPos(320));
        assertEquals(4, StationLayout.topPos(240));
        assertEquals(55, StationLayout.leftPos(427));
        assertEquals(82, StationLayout.leftPos(480));
        assertEquals(19, StationLayout.topPos(270));

        Rect gui = new Rect(0, 0, 320, 240);
        int left = StationLayout.leftPos(320);
        int top = StationLayout.topPos(240);
        assertInside("the screen", shifted(SCREEN, left, top), "the 320x240 interface", gui);
        for (Map.Entry<String, Rect> entry : table().entrySet()) {
            assertInside(entry.getKey(), shifted(entry.getValue(), left, top), "the 320x240 interface", gui);
        }
    }

    /**
     * La pagina "Craft" aperta (design moduli §7.1): quattro righe uguali con l'icona, quattro materiali e "Build", che
     * non si toccano. Copre la condizione, la barra, la riparazione e la vernice, con cio' che lo sfondo cuoce attorno
     * alla barra e alle tinte, e nient'altro: il nome, la freccia, la striscia e "Craft" restano. Il suo fondo e' il
     * pannello liscio dello sfondo, ripetuto: nessuna grafica nuova.
     */
    @Test
    void craftPageCoversRepairAndPaintWithTheSmoothPanel() {
        Rect page = StationLayout.CRAFT_PAGE;
        assertEquals(new Rect(79, 33, 209, 112), page);
        assertInside("CRAFT_PAGE", page, "PIECE_PANEL", StationLayout.PIECE_PANEL);
        Map<String, Rect> rows = craftWidgets();
        rows.forEach((name, r) -> assertInside(name, r, "CRAFT_PAGE", page));
        assertNoOverlap(rows);
        for (int row = 0; row < 4; row++) {
            int y = 35 + 19 * row;
            assertEquals(new Rect(81, y, 99, y + 18), StationLayout.craftIcon(row), "the icon of row " + row);
            for (int column = 0; column < 4; column++) {
                assertEquals(new Rect(101 + 18 * column, y, 119 + 18 * column, y + 18),
                        StationLayout.craftMaterial(row, column), "material " + column + " of row " + row);
            }
            assertEquals(new Rect(175, y + 1, 205, y + 17), StationLayout.craftBuild(row), "build of row " + row);
        }

        // cio' che copre: con il canale della barra e la vaschetta delle tinte, che lo sfondo cuoce un pixel fuori
        Map<String, Rect> covered = header();
        covered.remove("NAME");
        covered.putAll(repairWidgets());
        covered.putAll(paintWidgets());
        covered.replaceAll((name, r) -> name.equals("CONDITION") || name.equals("DURABILITY_NUMBERS") ? r : r.grow(1));
        covered.forEach((name, r) -> assertInside(name, r, "CRAFT_PAGE", page));
        // e cio' che resta
        Map<String, Rect> left = moduleWidgets();
        left.put("NAME", StationLayout.NAME);
        left.put("UNMOUNT", StationLayout.UNMOUNT);
        left.forEach((name, r) -> assertFalse(overlap(r, page), "the page covers " + name + " " + r));

        // il fondo: una fascia sopra l'altra fino in fondo, ognuna dei due soli colori del pannello liscio
        SpriteSheet sheet = SpriteSheet.load("station.png");
        int height = 0;
        for (Sprite band : StationLayout.CRAFT_BACKGROUND) {
            assertEquals(page.width(), band.width(), "the width of " + band);
            for (int y = 0; y < band.height(); y++) {
                for (int x = 0; x < band.width(); x++) {
                    int colour = sheet.argb(band, x, y);
                    assertTrue(colour == 0xFF292D33 || colour == 0xFF1E2126, "texel " + x + "," + y + " of " + band
                            + " is " + Integer.toHexString(colour) + ", not the smooth panel");
                }
            }
            height += band.height();
        }
        assertEquals(page.height(), height, "the height of the page");
    }

    @Test
    void screenPointsAtNineSixtyByFiveFortyMatchTheSequence() {
        assertEquals("632x464+164+38", onScreen(SCREEN));
        assertEquals("184x232+596+74", onScreen(StationLayout.PREVIEW_CLIP));
        Rect helmet = StationLayout.PIECE_SLOTS.get(PieceSlot.HELMET);
        assertEquals("40x40+224+80", onScreen(helmet));
        assertEquals("408x236+178+72", onScreen(new Rect(StationLayout.FRAME_PANEL.x0(), StationLayout.FRAME_PANEL.y0(),
                StationLayout.PIECE_PANEL.x1(), StationLayout.PIECE_PANEL.y1())), "the frame and piece panels");
        // lo slot 1 della barra, cornice compresa, dagli angoli degli slot di StationMenu
        int slotLeft = StationMenu.INVENTORY_X - 1 + SLOT;
        int slotTop = StationMenu.HOTBAR_Y - 1;
        Rect hotbarSlot1 = new Rect(slotLeft, slotTop, slotLeft + SLOT, slotTop + SLOT);
        assertEquals("36x36+214+452", onScreen(hotbarSlot1));
        assertEquals("32x24+748+44", onScreen(StationLayout.LOCK));
        assertEquals("28x24+716+44", onScreen(StationLayout.SHIELD));
        assertEquals("260x38+518+448", onScreen(StationLayout.COST_ROW));
        // il riquadro del materiale e la barra della durata, che misura tools/client/m4b_shots.sh (design M4 §19.5)
        assertEquals("36x36+326+142", onScreen(StationLayout.MATERIAL));
        assertEquals("252x10+326+126", onScreen(StationLayout.DURABILITY_BAR));
        // la vernice (design M4 §21.4): le due regioni, le sedici tinte in due file da otto, il predefinito e la
        // vaschetta, riempita dalle loro zone del mouse
        assertEquals("124x24+326+184", onScreen(StationLayout.REGION_PRIMARY));
        assertEquals("124x24+454+184", onScreen(StationLayout.REGION_SECONDARY));
        for (int dye = 0; dye < DyePalette.DYES; dye++) {
            int left = 326 + 28 * (dye % 8);
            int top = 214 + 24 * (dye / 8);
            assertEquals("24x20+" + left + "+" + top, onScreen(StationLayout.dye(dye)), "dye " + dye);
            assertEquals((left + 12) + "," + (top + 10), centreOnScreen(StationLayout.dye(dye)),
                    "the centre of dye " + dye);
        }
        // i moduli (design moduli §7.1): i cinque posti della striscia, "Craft", e le quattro righe della sua pagina
        for (int place = 0; place < 5; place++) {
            assertEquals("36x36+" + (326 + 36 * place) + "+264", onScreen(StationLayout.moduleSlot(place)),
                    "place " + place);
            assertEquals((344 + 36 * place) + ",282", centreOnScreen(StationLayout.moduleSlot(place)),
                    "the centre of place " + place);
        }
        assertEquals("60x32+514+266", onScreen(StationLayout.CRAFT));
        assertEquals("544,282", centreOnScreen(StationLayout.CRAFT));
        assertEquals("260x158+322+104", onScreen(StationLayout.CRAFT_PAGE));
        for (int row = 0; row < 4; row++) {
            int middle = 126 + 38 * row;
            assertEquals("344," + middle, centreOnScreen(StationLayout.craftIcon(row)), "icon " + row);
            for (int column = 0; column < 4; column++) {
                assertEquals("36x36+" + (366 + 36 * column) + "+" + (middle - 18),
                        onScreen(StationLayout.craftMaterial(row, column)), "material " + column + " of row " + row);
                assertEquals((384 + 36 * column) + "," + middle,
                        centreOnScreen(StationLayout.craftMaterial(row, column)), "its centre");
            }
            assertEquals("544," + middle, centreOnScreen(StationLayout.craftBuild(row)), "build " + row);
        }
        assertEquals("28x44+550+214", onScreen(StationLayout.TIER_COLOUR));
        assertEquals("24x20+552+216", onScreen(StationLayout.tierColourWindow(PaintRegion.PRIMARY)));
        assertEquals("24x18+552+238", onScreen(StationLayout.tierColourWindow(PaintRegion.SECONDARY)));
        assertEquals("256x48+324+212", onScreen(new Rect(StationLayout.dyeZone(0).x0(), StationLayout.dyeZone(0).y0(),
                StationLayout.TIER_COLOUR_ZONE.x1(), StationLayout.TIER_COLOUR_ZONE.y1())), "the palette's tray");
        // i preset: i dodici colori della prima riga, e il centro di "applica" e di "salva" in tutte e tre
        assertEquals("144x16+534+346", onScreen(StationLayout.presetStrip(0).grow(-1)), "the colours of preset 0");
        for (int preset = 0; preset < 3; preset++) {
            int middle = 354 + 36 * preset;
            assertEquals("704," + middle, centreOnScreen(StationLayout.presetApply(preset)), "apply " + preset);
            assertEquals("748," + middle, centreOnScreen(StationLayout.presetSave(preset)), "save " + preset);
        }

        assertEquals("276,260", centreOnScreen(StationLayout.ALL_BUTTON));
        assertEquals("566,90", centreOnScreen(StationLayout.UNMOUNT));
        assertEquals("244,100", centreOnScreen(helmet));
        assertEquals("244,144", centreOnScreen(StationLayout.PIECE_SLOTS.get(PieceSlot.TORSO)));
        assertEquals("232,470", centreOnScreen(hotbarSlot1));
        assertEquals("764,56", centreOnScreen(StationLayout.LOCK));
        assertEquals("412,160", centreOnScreen(StationLayout.REPAIR));
        assertEquals("519,160", centreOnScreen(StationLayout.REPAIR_ALL));
        assertEquals("388,196", centreOnScreen(StationLayout.REGION_PRIMARY));
        assertEquals("516,196", centreOnScreen(StationLayout.REGION_SECONDARY));
        assertEquals("478,224", centreOnScreen(StationLayout.dye(5)), "lime");
        assertEquals("422,248", centreOnScreen(StationLayout.dye(11)), "blue");
        assertEquals("564,236", centreOnScreen(StationLayout.TIER_COLOUR));
        assertTrue(hits(StationLayout.LOCK, 764, 56), "the lock point");
        assertTrue(hits(StationLayout.REPAIR, 412, 160), "the repair point");
        assertTrue(hits(StationLayout.REPAIR_ALL, 519, 160), "the repair-all point");
        assertTrue(hits(helmet, 244, 100), "the helmet point");
        assertTrue(hits(StationLayout.PIECE_SLOTS.get(PieceSlot.TORSO), 244, 144), "the torso point");
        assertTrue(hits(hotbarSlot1, 232, 470), "the point of hotbar slot 1");
        assertFalse(hits(SCREEN, 100, 250), "the point outside the screen");
        Rect firstSlot = new Rect(StationMenu.INVENTORY_X, StationMenu.INVENTORY_Y, StationMenu.INVENTORY_X + 16,
                StationMenu.INVENTORY_Y + 16);
        assertTrue(hits(firstSlot, 196, 354), "the first inventory slot point");
        assertTrue(hits(StationLayout.PREVIEW_CLIP, 620, 250) && hits(StationLayout.PREVIEW_CLIP, 740, 250),
                "the two ends of the drag");
        assertEquals(60.0, (740 - 620) / (double) SCALE, "the drag in interface pixels");
        assertEquals(90f, StationLayout.rotate(0f, (740 - 620) / (double) SCALE),
                "the drag turns the suit to the side");
        assertFalse(hits(SCREEN, 10, 10), "the neutral point");
    }

    @Test
    void conditionColoursFollowTheLegend() {
        assertEquals(0xFF55FF55, StationLayout.conditionColor(PieceCondition.INTACT));
        assertEquals(0xFFFFFF55, StationLayout.conditionColor(PieceCondition.DAMAGED));
        assertEquals(0xFFFF5555, StationLayout.conditionColor(PieceCondition.CRITICAL));
        assertEquals(0xFF8A8A8A, StationLayout.conditionColor(PieceCondition.BROKEN));
    }

    @Test
    void dragTurnsOneAndAHalfDegreesPerPixel() {
        assertEquals(90f, StationLayout.rotate(0f, 60));
        assertEquals(30f, StationLayout.rotate(300f, 60));
        assertEquals(270f, StationLayout.rotate(0f, -60));

        float[] angles = {0f, 0.5f, 90f, 359.9f, 359.99997f, -90f, 720f};
        double[] drags = {-1e9, -240, -60, -1e-9, 0, 1e-9, 0.25, 60, 240, 1e9, Double.NaN,
            Double.POSITIVE_INFINITY, Double.NEGATIVE_INFINITY};
        for (float angle : angles) {
            for (double drag : drags) {
                float turned = StationLayout.rotate(angle, drag);
                assertTrue(turned >= 0f && turned < 360f, "rotate(" + angle + ", " + drag + ") = " + turned);
            }
        }
    }

    @Test
    void previewViewComesFromTheStationView() {
        Map<PieceSlot, StationView.PieceInfo> pieces = new EnumMap<>(PieceSlot.class);
        pieces.put(PieceSlot.HELMET, new StationView.PieceInfo(Tier.SCRAP, 60, 180, 0x3A6EA5, Appearance.UNPAINTED));
        pieces.put(PieceSlot.TORSO, new StationView.PieceInfo(Tier.SCRAP, 0, 180, Appearance.UNPAINTED,
                Appearance.UNPAINTED));
        StationView view = new StationView(pieces, Optional.empty(), false, false, false, false, 0, false, false);

        assertEquals(Map.of(
                PieceSlot.HELMET, new SuitView.PieceView(1, 0x3A6EA5, TierPalette.secondary(Tier.SCRAP)),
                PieceSlot.TORSO, new SuitView.PieceView(3, TierPalette.primary(Tier.SCRAP),
                        TierPalette.secondary(Tier.SCRAP))), StationLayout.suitView(view).pieces());
    }

    /**
     * L'anteprima disegna il telaio nella corporatura della vista (design exoframe pesante §12.11): cambia solo la
     * corporatura, i pezzi sono gli stessi.
     */
    @Test
    void previewCarriesTheBuildOfTheView() {
        Map<PieceSlot, StationView.PieceInfo> pieces = Map.of(PieceSlot.HELMET, scrap(180), PieceSlot.LEFT_LEG,
                scrap(0));
        SuitView standard = StationLayout.suitView(buildView(pieces, Optional.empty(), FrameBuild.STANDARD));
        SuitView heavy = StationLayout.suitView(buildView(pieces, Optional.empty(), FrameBuild.HEAVY));

        assertEquals(FrameBuild.STANDARD, standard.build());
        assertEquals(FrameBuild.HEAVY, heavy.build());
        assertEquals(pieces.keySet(), heavy.pieces().keySet());
        assertEquals(standard.pieces(), heavy.pieces());
    }

    /**
     * L'anteprima accende le luci con la regola del telaio nel mondo, una cella con almeno 1 RE, letta dalla cella
     * della vista (design exoframe pesante §12.8), e la corporatura resta la sua.
     */
    @Test
    void previewOfAHeavyWithAnEmptyCellIsHeavyAndOff() {
        Map<PieceSlot, StationView.PieceInfo> pieces = Map.of(PieceSlot.TORSO, scrap(180));
        SuitView charged = StationLayout.suitView(buildView(pieces,
                Optional.of(new StationView.CellInfo(1, 10_000)), FrameBuild.HEAVY));
        assertEquals(FrameBuild.HEAVY, charged.build());
        assertTrue(charged.lit(), "lit at 1 RE");

        SuitView empty = StationLayout.suitView(buildView(pieces,
                Optional.of(new StationView.CellInfo(0, 10_000)), FrameBuild.HEAVY));
        assertEquals(FrameBuild.HEAVY, empty.build());
        assertFalse(empty.lit(), "off at 0 RE");
        assertFalse(StationLayout.suitView(buildView(pieces, Optional.empty(), FrameBuild.HEAVY)).lit(),
                "off without a cell");
    }

    /**
     * L'anteprima porta i moduli montati sui pezzi, con se funzionano, come il telaio nel mondo; il visore resta spento
     * anche quando funziona, perche' li' tutto e' a riposo (design moduli §15.4).
     */
    @Test
    void previewCarriesTheModulesOfThePieces() {
        List<MountedModule> leg = List.of(new MountedModule(ModuleType.SERVOS, true),
                new MountedModule(ModuleType.SHOCKWAVE, false));
        List<MountedModule> helmet = List.of(new MountedModule(ModuleType.NIGHT_VISION, true));
        SuitView suit = StationLayout.suitView(buildView(Map.of(
                PieceSlot.HELMET, new StationView.PieceInfo(Tier.SCRAP, 180, 180, 0, 0, 90, 1, helmet),
                PieceSlot.LEFT_LEG, new StationView.PieceInfo(Tier.SCRAP, 180, 180, 0, 0, 90, 2, leg),
                PieceSlot.RIGHT_LEG, scrap(180)), Optional.empty(), FrameBuild.HEAVY));

        assertEquals(Map.of(PieceSlot.HELMET, helmet, PieceSlot.LEFT_LEG, leg), suit.modules());
        assertFalse(suit.visorOn(), "everything is at rest in the preview");
    }

    @Test
    void noScreenColourIsMagentaForTheChecks() {
        assertTrue(SpriteSheet.magenta(0xFFFF00FF), "control: FF00FF is magenta for arm_measure.sh");
        for (PieceCondition condition : PieceCondition.values()) {
            assertTrue(StationLayout.ALL_COLOURS.contains(StationLayout.conditionColor(condition)),
                    "ALL_COLOURS lacks the colour of " + condition);
        }
        for (int colour : StationLayout.ALL_COLOURS) {
            String hex = Integer.toHexString(colour);
            assertEquals(0xFF, colour >>> 24, hex + " is not opaque");
            assertFalse(SpriteSheet.magenta(colour), hex + " is magenta for arm_measure.sh");
        }
    }

    /**
     * Le sedici tinte della tavolozza, che la schermata disegna piene, non contano come magenta nei controlli degli
     * scatti (design M4 §21.9): la piu' vicina e' il viola.
     */
    @Test
    void noDyeIsMagentaForTheChecks() {
        assertTrue(SpriteSheet.magenta(0xFFFF00FF), "control: FF00FF is magenta for arm_measure.sh");
        for (int dye = 0; dye < 16; dye++) {
            int colour = DyePalette.rgb(dye);
            assertFalse(SpriteSheet.magenta(colour), String.format("%s, %06X, is magenta for arm_measure.sh",
                    DyePalette.name(dye), colour));
        }
    }

    @Test
    void spritesCoverTheScreenTextureAndCarryTheLegend() {
        SpriteSheet.assertMagentaRuleWorks();
        SpriteSheet sheet = SpriteSheet.load("station.png");
        assertEquals(StationLayout.TEXTURE_W, sheet.width());
        assertEquals(StationLayout.TEXTURE_H, sheet.height());
        sheet.assertCoveredExactlyBy(SpriteSheet.constants(StationLayout.class));
        // lo sfondo copre la schermata ed e' opaco: il mondo dietro non traspare
        assertEquals(StationLayout.WIDTH, StationLayout.FONDO.width());
        assertEquals(StationLayout.HEIGHT, StationLayout.FONDO.height());
        sheet.assertOpaque("FONDO", StationLayout.FONDO);

        // i posti del pannello del telaio: 20x20, il bordo di 1 pixel nel colore della legenda della condizione, grigio
        // senza pezzo, rosso della redstone con la cella; il secondo bordo bianco
        Rect place = StationLayout.PIECE_SLOTS.get(PieceSlot.HELMET);
        for (PieceCondition condition : PieceCondition.values()) {
            Sprite sprite = StationLayout.place(condition);
            assertEquals(place.width(), sprite.width());
            assertEquals(place.height(), sprite.height());
            sheet.assertRing("the place of a " + condition + " piece", sprite, StationLayout.conditionColor(condition));
        }
        sheet.assertRing("POSTO_VUOTO", StationLayout.POSTO_VUOTO, HudModel.UNMOUNTED_OUTLINE);
        sheet.assertRing("POSTO_CELLA", StationLayout.POSTO_CELLA, CELL_RED);
        assertEquals(place.grow(1).width(), StationLayout.SCELTA.width());
        assertEquals(place.grow(1).height(), StationLayout.SCELTA.height());
        sheet.assertRing("SCELTA", StationLayout.SCELTA, 0xFFFFFFFF);

        // la barra della durata: il fondo e i riempimenti larghi quanto la barra, nel colore della legenda, la prima
        // riga piu' chiara
        Rect bar = StationLayout.DURABILITY_BAR;
        assertEquals(bar.width(), StationLayout.DURATA_FONDO.width());
        assertEquals(bar.height(), StationLayout.DURATA_FONDO.height());
        sheet.assertOpaque("DURATA_FONDO", StationLayout.DURATA_FONDO);
        for (PieceCondition condition : PieceCondition.values()) {
            Sprite fill = StationLayout.durability(condition);
            int colour = StationLayout.conditionColor(condition);
            assertEquals(bar.width(), fill.width());
            assertEquals(bar.height(), fill.height());
            sheet.assertAll("the bar of a " + condition + " piece, first row", fill, 0, 0, fill.width(), 1,
                    HudModel.lighter(colour));
            sheet.assertAll("the bar of a " + condition + " piece", fill, 0, 1, fill.width(), fill.height() - 1,
                    colour);
        }
        sheet.assertAll("DURATA_CELLA", StationLayout.DURATA_CELLA, 0, 1, bar.width(), bar.height() - 1, CELL_RED);

        // il predefinito: i due colori del livello si vedono dove la sua cornice non e' opaca, cioe' nelle due finestre
        Rect frame = StationLayout.TIER_COLOUR;
        Rect primary = StationLayout.tierColourWindow(PaintRegion.PRIMARY);
        Rect secondary = StationLayout.tierColourWindow(PaintRegion.SECONDARY);
        for (int y = 0; y < frame.height(); y++) {
            for (int x = 0; x < frame.width(); x++) {
                int px = frame.x0() + x;
                int py = frame.y0() + y;
                assertEquals(primary.contains(px, py) || secondary.contains(px, py),
                        SpriteSheet.alpha(sheet.argb(StationLayout.PREDEFINITO, x, y)) < 0xFF,
                        "the tier colour shows through texel " + x + "," + y + " of PREDEFINITO");
            }
        }

        // le frecce dell'anteprima
        for (Sprite arrow : List.of(StationLayout.FRECCIA_SINISTRA, StationLayout.FRECCIA_DESTRA,
                StationLayout.FRECCIA_SINISTRA_SOPRA, StationLayout.FRECCIA_DESTRA_SOPRA)) {
            assertEquals(StationLayout.ARROW_LEFT.width(), arrow.width());
            assertEquals(StationLayout.ARROW_LEFT.height(), arrow.height());
        }
    }

    @Test
    void placesAreFoundUnderThePointer() {
        for (PieceSlot slot : PieceSlot.values()) {
            Rect place = StationLayout.PIECE_SLOTS.get(slot);
            assertEquals(OptionalInt.of(slot.ordinal()), StationLayout.placeAt(centreX(place), centreY(place)),
                    "the centre of the place of " + slot);
        }
        assertEquals(OptionalInt.of(6), StationLayout.placeAt(centreX(StationLayout.CELL),
                centreY(StationLayout.CELL)), "the centre of the cell place");
        assertTrue(StationLayout.ALL_BUTTON.contains(56, 111), "premise: (56, 111) is in \"All\"");
        assertEquals(OptionalInt.empty(), StationLayout.placeAt(56, 111), "\"All\" is not a place");
        assertEquals(OptionalInt.empty(), StationLayout.placeAt(0, 0), "the corner of the screen");
    }

    @Test
    void placeClicksFollowTheTable() {
        // senza maiuscole: con il cursore vuoto sceglie, con un pezzo del tipo del posto o una cella sul suo posto
        // monta, con altro nulla
        assertEquals(OptionalInt.of(0), StationLayout.placeButton(0, Cursor.EMPTY, false, false));
        assertEquals(OptionalInt.of(3), StationLayout.placeButton(3, Cursor.EMPTY, false, true));
        assertEquals(OptionalInt.of(6), StationLayout.placeButton(6, Cursor.EMPTY, false, false));
        assertEquals(OptionalInt.of(9), StationLayout.placeButton(1, Cursor.FITTING_PIECE, false, false));
        assertEquals(OptionalInt.of(9), StationLayout.placeButton(1, Cursor.FITTING_PIECE, false, true));
        assertEquals(OptionalInt.empty(), StationLayout.placeButton(6, Cursor.FITTING_PIECE, false, false));
        assertEquals(OptionalInt.of(14), StationLayout.placeButton(6, Cursor.CELL, false, true));
        assertEquals(OptionalInt.empty(), StationLayout.placeButton(2, Cursor.CELL, false, false));
        assertEquals(OptionalInt.empty(), StationLayout.placeButton(4, Cursor.OTHER, false, false));
        // un modulo va sul pezzo di quel posto, anche dove non ci va o il pezzo non c'e': perche' no lo dice il server
        // (design moduli §7.1); sulla cella nulla
        for (int place = 0; place < 6; place++) {
            assertEquals(OptionalInt.of(103 + place), StationLayout.placeButton(place, Cursor.MODULE, false, true));
            assertEquals(OptionalInt.of(103 + place), StationLayout.placeButton(place, Cursor.MODULE, false, false));
        }
        assertEquals(OptionalInt.empty(), StationLayout.placeButton(6, Cursor.MODULE, false, true));
        // con le maiuscole smonta cio' che e' montato, qualunque cosa ci sia sul cursore; un posto vuoto nulla
        assertEquals(OptionalInt.of(21), StationLayout.placeButton(5, Cursor.EMPTY, true, true));
        assertEquals(OptionalInt.of(20), StationLayout.placeButton(4, Cursor.MODULE, true, true));
        assertEquals(OptionalInt.of(22), StationLayout.placeButton(6, Cursor.OTHER, true, true));
        assertEquals(OptionalInt.empty(), StationLayout.placeButton(0, Cursor.FITTING_PIECE, true, false));
        assertThrows(IllegalArgumentException.class, () -> StationLayout.placeButton(7, Cursor.EMPTY, false, false));
        assertThrows(IllegalArgumentException.class, () -> StationLayout.placeButton(-1, Cursor.EMPTY, false, false));

        // la freccia smonta la scelta se c'e': un pezzo o la cella, mai tutti i pezzi
        Map<PieceSlot, StationView.PieceInfo> helmet = Map.of(PieceSlot.HELMET,
                new StationView.PieceInfo(Tier.SCRAP, 180, 180, Appearance.UNPAINTED, Appearance.UNPAINTED));
        Optional<StationView.CellInfo> cell = Optional.of(new StationView.CellInfo(3_000, 10_000));
        assertEquals(OptionalInt.of(16), StationLayout.unmountButton(view(helmet, Optional.empty(), 0)));
        assertEquals(OptionalInt.empty(), StationLayout.unmountButton(view(Map.of(), cell, 0)));
        assertEquals(OptionalInt.of(22), StationLayout.unmountButton(view(helmet, cell, StationView.SELECT_CELL)));
        assertEquals(OptionalInt.empty(), StationLayout.unmountButton(view(helmet, Optional.empty(),
                StationView.SELECT_CELL)));
        assertEquals(OptionalInt.empty(), StationLayout.unmountButton(view(helmet, cell, StationView.SELECT_ALL)));
    }

    @Test
    void numbersStayBesideTheConditionOrLoseTheMaximum() {
        // "Danneggiato" (60 pixel) e "180 / 180" (50); "10000 / 10000" (74) no
        assertTrue(StationLayout.fitsBeside(60, 50));
        assertFalse(StationLayout.fitsBeside(60, 74));
        assertTrue(StationLayout.fitsBeside(60, 30));
        // al pixel: 81 + 60 + 4 = 145 = 207 - 62
        assertTrue(StationLayout.fitsBeside(60, 62));
        assertFalse(StationLayout.fitsBeside(60, 63));
        // la cella, senza condizione, con la capacita' massima della config: "1000000 / 1000000 RE" (114)
        assertTrue(StationLayout.fitsBeside(0, 114));
    }

    @Test
    void widgetsTakeTheirSpriteForTheirState() {
        assertEquals(ButtonState.OFF, StationLayout.buttonState(false, true, true));
        assertEquals(ButtonState.PRESSED, StationLayout.buttonState(true, true, true));
        assertEquals(ButtonState.HOVER, StationLayout.buttonState(true, false, true));
        assertEquals(ButtonState.NORMAL, StationLayout.buttonState(true, false, false));

        assertEquals(List.of(StationLayout.TUTTI_NORMALE, StationLayout.TUTTI_SOPRA, StationLayout.TUTTI_PREMUTO,
                StationLayout.TUTTI_SPENTO), List.of(StationLayout.allSprite(ButtonState.NORMAL),
                StationLayout.allSprite(ButtonState.HOVER), StationLayout.allSprite(ButtonState.PRESSED),
                StationLayout.allSprite(ButtonState.OFF)));
        assertEquals(List.of(StationLayout.SMONTA_NORMALE, StationLayout.SMONTA_SOPRA, StationLayout.SMONTA_PREMUTO,
                StationLayout.SMONTA_SPENTO), List.of(StationLayout.unmountSprite(ButtonState.NORMAL),
                StationLayout.unmountSprite(ButtonState.HOVER), StationLayout.unmountSprite(ButtonState.PRESSED),
                StationLayout.unmountSprite(ButtonState.OFF)));
        assertEquals(List.of(StationLayout.REGIONE_NORMALE, StationLayout.REGIONE_SOPRA, StationLayout.REGIONE_PREMUTO,
                StationLayout.REGIONE_SPENTO), List.of(StationLayout.regionSprite(ButtonState.NORMAL),
                StationLayout.regionSprite(ButtonState.HOVER), StationLayout.regionSprite(ButtonState.PRESSED),
                StationLayout.regionSprite(ButtonState.OFF)));
        assertEquals(List.of(StationLayout.APPLICA_NORMALE, StationLayout.APPLICA_SOPRA, StationLayout.APPLICA_PREMUTO,
                StationLayout.APPLICA_SPENTO), List.of(StationLayout.applySprite(ButtonState.NORMAL),
                StationLayout.applySprite(ButtonState.HOVER), StationLayout.applySprite(ButtonState.PRESSED),
                StationLayout.applySprite(ButtonState.OFF)));
        assertEquals(List.of(StationLayout.SALVA_NORMALE, StationLayout.SALVA_SOPRA, StationLayout.SALVA_PREMUTO,
                StationLayout.SALVA_SPENTO), List.of(StationLayout.saveSprite(ButtonState.NORMAL),
                StationLayout.saveSprite(ButtonState.HOVER), StationLayout.saveSprite(ButtonState.PRESSED),
                StationLayout.saveSprite(ButtonState.OFF)));
        // ogni widget ha la misura dei suoi disegni
        assertEquals(30, StationLayout.ALL_BUTTON.width());
        assertEquals(16, StationLayout.ALL_BUTTON.height());
        assertEquals(12, StationLayout.UNMOUNT.width());
        assertEquals(12, StationLayout.UNMOUNT.height());
        for (ButtonState state : ButtonState.values()) {
            assertSize("allSprite(" + state + ")", StationLayout.allSprite(state), StationLayout.ALL_BUTTON);
            assertSize("allSprite(" + state + ")", StationLayout.allSprite(state), StationLayout.CRAFT);
            for (int row = 0; row < 4; row++) {
                assertSize("allSprite(" + state + ")", StationLayout.allSprite(state), StationLayout.craftBuild(row));
            }
            assertSize("unmountSprite(" + state + ")", StationLayout.unmountSprite(state), StationLayout.UNMOUNT);
            for (Rect region : List.of(StationLayout.REGION_PRIMARY, StationLayout.REGION_SECONDARY)) {
                assertSize("regionSprite(" + state + ")", StationLayout.regionSprite(state), region);
            }
            for (int preset = 0; preset < 3; preset++) {
                assertSize("applySprite(" + state + ")", StationLayout.applySprite(state),
                        StationLayout.presetApply(preset));
                assertSize("saveSprite(" + state + ")", StationLayout.saveSprite(state),
                        StationLayout.presetSave(preset));
            }
        }

        // i fantasmi dei posti vuoti, grandi come l'icona dentro un posto
        assertEquals(List.of(StationLayout.FANTASMA_ELMO, StationLayout.FANTASMA_TORSO, StationLayout.FANTASMA_BRACCIO,
                StationLayout.FANTASMA_BRACCIO, StationLayout.FANTASMA_GAMBA, StationLayout.FANTASMA_GAMBA,
                StationLayout.FANTASMA_CELLA), List.of(StationLayout.ghostSprite(0), StationLayout.ghostSprite(1),
                StationLayout.ghostSprite(2), StationLayout.ghostSprite(3), StationLayout.ghostSprite(4),
                StationLayout.ghostSprite(5), StationLayout.ghostSprite(6)));
        Rect place = StationLayout.PIECE_SLOTS.get(PieceSlot.HELMET);
        Rect icon = new Rect(place.x0() + StationLayout.ICON_INSET, place.y0() + StationLayout.ICON_INSET,
                place.x1() - StationLayout.ICON_INSET, place.y1() - StationLayout.ICON_INSET);
        assertEquals(16, icon.width());
        assertEquals(16, icon.height());
        for (int ghost = 0; ghost <= 6; ghost++) {
            assertSize("ghostSprite(" + ghost + ")", StationLayout.ghostSprite(ghost), icon);
        }

        // la vernice e i preset (design M4 §21.4): la cornice e il velo di una tinta, le cornici con i loro anelli, che
        // riempiono la zona del mouse, e la striscia di un preset pieno o vuoto
        for (int dye = 0; dye < 16; dye++) {
            assertSize("TINTA", StationLayout.TINTA, StationLayout.dye(dye));
            assertSize("TINTA_SPENTA", StationLayout.TINTA_SPENTA, StationLayout.dye(dye));
            assertSize("TINTA_SOPRA", StationLayout.TINTA_SOPRA, StationLayout.dyeZone(dye));
        }
        assertSize("PREDEFINITO", StationLayout.PREDEFINITO, StationLayout.TIER_COLOUR);
        assertSize("PREDEFINITO_SOPRA", StationLayout.PREDEFINITO_SOPRA, StationLayout.TIER_COLOUR_ZONE);
        for (int preset = 0; preset < 3; preset++) {
            assertSize("PRESET_COLORI", StationLayout.PRESET_COLORI, StationLayout.presetStrip(preset));
            assertSize("PRESET_VUOTO", StationLayout.PRESET_VUOTO, StationLayout.presetStrip(preset));
        }
    }

    @Test
    void lockAndShieldTakeTheirSprites() {
        List<ButtonState> states = List.of(ButtonState.NORMAL, ButtonState.HOVER, ButtonState.PRESSED,
                ButtonState.OFF);
        List<Sprite> closed = List.of(StationLayout.BLOCCO_CHIUSO_NORMALE, StationLayout.BLOCCO_CHIUSO_SOPRA,
                StationLayout.BLOCCO_CHIUSO_PREMUTO, StationLayout.BLOCCO_CHIUSO_SPENTO);
        List<Sprite> open = List.of(StationLayout.BLOCCO_APERTO_NORMALE, StationLayout.BLOCCO_APERTO_SOPRA,
                StationLayout.BLOCCO_APERTO_PREMUTO, StationLayout.BLOCCO_APERTO_SPENTO);
        for (int i = 0; i < states.size(); i++) {
            ButtonState state = states.get(i);
            assertEquals(closed.get(i), StationLayout.lockSprite(true, state), "lockSprite(true, " + state + ")");
            assertEquals(open.get(i), StationLayout.lockSprite(false, state), "lockSprite(false, " + state + ")");
        }
        // il lucchetto e lo scudo hanno la misura dei loro disegni
        assertEquals(16, StationLayout.LOCK.width());
        assertEquals(12, StationLayout.LOCK.height());
        assertEquals(14, StationLayout.SHIELD.width());
        assertEquals(12, StationLayout.SHIELD.height());
        for (ButtonState state : ButtonState.values()) {
            assertSize("lockSprite(true, " + state + ")", StationLayout.lockSprite(true, state), StationLayout.LOCK);
            assertSize("lockSprite(false, " + state + ")", StationLayout.lockSprite(false, state), StationLayout.LOCK);
        }
        assertSize("RINFORZATO", StationLayout.RINFORZATO, StationLayout.SHIELD);
    }

    @Test
    void lockTooltipFollowsTheView() {
        // bloccato, il giocatore lo puo' cambiare, la regola del proprietario accesa sul server: la sola prima riga
        assertEquals(List.of(StationTexts.LOCKED), StationLayout.lockTooltipKeys(lockView(false, true, true)));
        // sbloccato, e il giocatore non lo puo' cambiare
        assertEquals(List.of(StationTexts.UNLOCKED, StationTexts.OWNER_ONLY),
                StationLayout.lockTooltipKeys(lockView(true, false, true)));
        // bloccato, con la regola del proprietario spenta sul server
        assertEquals(List.of(StationTexts.LOCKED, StationTexts.EVERYONE),
                StationLayout.lockTooltipKeys(lockView(false, true, false)));
    }

    @Test
    void lockClickSendsOnlyWithCanToggleLock() {
        // il giocatore che puo' cambiarlo manda 26, chiuso o aperto, con qualunque regola del server
        assertEquals(OptionalInt.of(26), StationLayout.lockButton(lockView(false, true, true)));
        assertEquals(OptionalInt.of(26), StationLayout.lockButton(lockView(true, true, false)));
        // chi non puo' non manda nulla: il lucchetto e' spento
        assertEquals(OptionalInt.empty(), StationLayout.lockButton(lockView(false, false, true)));
        assertEquals(OptionalInt.empty(), StationLayout.lockButton(lockView(true, false, false)));
    }

    @Test
    void replyWrapsInTwoLinesClosedWithDots() {
        // le due righe e la riga sola stanno nella riga dei costi
        assertInside("the two reply lines", new Rect(StationLayout.REPLY_X, StationLayout.REPLY_TOP_TWO,
                StationLayout.REPLY_X + StationLayout.REPLY_WIDTH,
                StationLayout.REPLY_TOP_TWO + 2 * StationLayout.REPLY_LINE_STEP), "COST_ROW", StationLayout.COST_ROW);
        assertInside("the single reply line", new Rect(StationLayout.REPLY_X, StationLayout.REPLY_TOP_ONE,
                StationLayout.REPLY_X + StationLayout.REPLY_WIDTH,
                StationLayout.REPLY_TOP_ONE + StationLayout.REPLY_LINE_STEP), "COST_ROW", StationLayout.COST_ROW);

        assertEquals(List.of("Short"), StationLayout.replyLines("Short", SIX_PER_CHARACTER));
        // 26 caratteri, 156 pixel: a capo dopo "already" (20 caratteri, 120 pixel)
        assertEquals(List.of("That slot is already", "taken"),
                StationLayout.replyLines("That slot is already taken", SIX_PER_CHARACTER));
        // tre righe: la seconda perde caratteri dalla fine finche' con "..." sta nella larghezza, e lo spazio rimasto
        // alla fine se ne va prima dei puntini ("its owner can use " diventa "its owner can use...")
        List<String> three = StationLayout.replyLines(
                "Exoframe locked: only its owner can use it, and nobody else may change it now", SIX_PER_CHARACTER);
        assertEquals(2, three.size(), "a text of three lines: " + three);
        assertEquals("Exoframe locked: only", three.get(0));
        assertTrue(three.get(1).endsWith("..."), "the second line does not end with dots: " + three.get(1));
        assertTrue(SIX_PER_CHARACTER.applyAsInt(three.get(1)) <= StationLayout.REPLY_WIDTH,
                "the second line is too wide: " + three.get(1));
        assertEquals("its owner can use...", three.get(1));
        // una parola piu' larga della riga si spezza per caratteri: 21 (126 pixel) e 9
        String word = "x".repeat(30);
        assertEquals(List.of("x".repeat(21), "x".repeat(9)), StationLayout.replyLines(word, SIX_PER_CHARACTER));
        assertEquals(List.of(), StationLayout.replyLines("", SIX_PER_CHARACTER));
    }

    @Test
    void replyShowsForSixtyTicksFromANewSerial() {
        StationLayout.ReplyClock clock = new StationLayout.ReplyClock(0);
        assertFalse(clock.showing(), "a clock born without a reply");
        clock.see(0);
        assertFalse(clock.showing(), "a view without a reply");
        clock.see(1);
        assertTrue(clock.showing(), "a new serial");
        for (int tick = 1; tick < StationLayout.REPLY_TICKS; tick++) {
            clock.tick();
            clock.see(1);
            assertTrue(clock.showing(), "the reply after " + tick + " ticks");
        }
        clock.tick();
        assertFalse(clock.showing(), "the reply after " + StationLayout.REPLY_TICKS + " ticks");
        clock.see(1);
        assertFalse(clock.showing(), "the same serial again");
        clock.see(2);
        assertTrue(clock.showing(), "the next serial");
        clock.clear();
        assertFalse(clock.showing(), "after a click that sends a number");
        clock.see(2);
        assertFalse(clock.showing(), "the cleared serial again");
        clock.tick();
        assertFalse(clock.showing(), "a tick of a cleared clock");

        // la schermata rifatta con un numero gia' visto, come all'apertura: la risposta vecchia non torna
        StationLayout.ReplyClock reopened = new StationLayout.ReplyClock(5);
        reopened.see(5);
        assertFalse(reopened.showing(), "an old reply came back");
        reopened.see(6);
        assertTrue(reopened.showing(), "a new reply after the old one");
    }

    @Test
    void tooltipsNeverCoverTheCostRow() {
        // a ogni ordinata della schermata, quindi anche a quelle dei tre "applica" e dei tre "salva", e da una riga al
        // titolo con dodici tinte: il fondo del riquadro sta dove lo mette il gioco con l'ordinata del mouse, o sulla
        // cima della riga dei costi se la passerebbe
        for (int mouseY = 0; mouseY < StationLayout.HEIGHT; mouseY++) {
            for (int lines = 1; lines <= 13; lines++) {
                assertEquals(Math.min(tooltipBottom(mouseY, lines), 205),
                        tooltipBottom(StationLayout.tooltipY(mouseY, lines), lines),
                        "the bottom with the mouse at y " + mouseY + " and " + lines + " lines");
            }
        }
    }

    @Test
    void repairButtonsSendOnlyWhenTheyCanDoSomething() {
        // l'elmo Rottame rotto, 45 punti a unita', in sopravvivenza con un lingotto: accesi, e "Tutto" ne paga uno
        Map<PieceSlot, StationView.PieceInfo> broken = Map.of(PieceSlot.HELMET, scrap(0));
        StationView oneIngot = repairView(broken, 0, false, 1);
        assertEquals(OptionalInt.of(24), StationLayout.repairButton(oneIngot));
        assertEquals(OptionalInt.of(25), StationLayout.repairAllButton(oneIngot));
        assertEquals(1, StationLayout.repairAllPlan(oneIngot).units());
        assertEquals(Optional.empty(), StationLayout.repairOffReason(oneIngot));
        // senza materiale, fuori dalla creativa: spenti, non mandano nulla, e la ragione dice che cosa manca (design M4
        // §19.4, scelta 4)
        StationView noIngot = repairView(broken, 0, false, 0);
        assertEquals(OptionalInt.empty(), StationLayout.repairButton(noIngot));
        assertEquals(OptionalInt.empty(), StationLayout.repairAllButton(noIngot));
        assertEquals(Optional.of(StationTexts.MISSING_TIP), StationLayout.repairOffReason(noIngot));
        // in creativa nulla si paga: accesi anche a 0, e "Tutto" porta l'elmo al massimo con quattro unita'
        StationView creative = repairView(broken, 0, true, 0);
        assertEquals(OptionalInt.of(24), StationLayout.repairButton(creative));
        assertEquals(OptionalInt.of(25), StationLayout.repairAllButton(creative));
        assertEquals(4, StationLayout.repairAllPlan(creative).units());
        assertEquals(1, StationLayout.repairPlan(creative).units());
        // l'elmo al massimo: spenti, "non serve"
        StationView full = repairView(Map.of(PieceSlot.HELMET, scrap(180)), 0, false, 3);
        assertEquals(OptionalInt.empty(), StationLayout.repairButton(full));
        assertEquals(OptionalInt.empty(), StationLayout.repairAllButton(full));
        assertEquals(Optional.of(StationTexts.NOT_NEEDED), StationLayout.repairOffReason(full));
        // con "Tutti", elmo e torso al massimo: spenti, "nessuno serve"; con il torso rotto e tre lingotti accesi, e
        // "Tutto" ne paga tre, uno meno dei quattro che servono
        Map<PieceSlot, StationView.PieceInfo> pieces = new EnumMap<>(PieceSlot.class);
        pieces.put(PieceSlot.HELMET, scrap(180));
        pieces.put(PieceSlot.TORSO, scrap(180));
        StationView allFull = repairView(pieces, StationView.SELECT_ALL, false, 3);
        assertEquals(OptionalInt.empty(), StationLayout.repairButton(allFull));
        assertEquals(OptionalInt.empty(), StationLayout.repairAllButton(allFull));
        assertEquals(Optional.of(StationTexts.NONE_NEEDED), StationLayout.repairOffReason(allFull));
        pieces.put(PieceSlot.TORSO, scrap(0));
        StationView torsoBroken = repairView(pieces, StationView.SELECT_ALL, false, 3);
        assertEquals(OptionalInt.of(24), StationLayout.repairButton(torsoBroken));
        assertEquals(OptionalInt.of(25), StationLayout.repairAllButton(torsoBroken));
        assertEquals(3, StationLayout.repairAllPlan(torsoBroken).units());
        assertEquals(Optional.empty(), StationLayout.repairOffReason(torsoBroken));
        // nulla da riparare nella scelta, in ogni modalita': la cella, uno slot vuoto, un pezzo Industriale (0 punti
        // di un'unita' alla stazione) scelto da solo o con "Tutti"; spenti e senza ragione (design M4 §19.4, scelte 5 e
        // 11)
        Map<PieceSlot, StationView.PieceInfo> industrial = Map.of(PieceSlot.HELMET, industrial(100));
        for (boolean free : new boolean[] {false, true}) {
            Map<String, StationView> nothing = new LinkedHashMap<>();
            nothing.put("the cell", repairView(broken, StationView.SELECT_CELL, free, 3));
            nothing.put("an empty slot", repairView(broken, 1, free, 3));
            nothing.put("an industrial helmet", repairView(industrial, 0, free, 3));
            nothing.put("all pieces, only industrial", repairView(industrial, StationView.SELECT_ALL, free, 3));
            nothing.forEach((what, view) -> {
                assertEquals(OptionalInt.empty(), StationLayout.repairButton(view), what + ", free " + free);
                assertEquals(OptionalInt.empty(), StationLayout.repairAllButton(view), what + ", free " + free);
                assertEquals(Optional.empty(), StationLayout.repairOffReason(view), what + ", free " + free);
            });
        }
    }

    @Test
    void materialBoxShowsWhatThePlayerCanPay() {
        Map<PieceSlot, StationView.PieceInfo> broken = Map.of(PieceSlot.HELMET, scrap(0));
        assertEquals(Material.ON, StationLayout.material(repairView(broken, 0, false, 2)));
        assertEquals(Material.OFF, StationLayout.material(repairView(broken, 0, false, 0)));
        // in creativa nulla si paga: acceso, con qualunque conto (design M4 §19.4, scelta 8)
        assertEquals(Material.FREE, StationLayout.material(repairView(broken, 0, true, 0)));
        assertEquals(Material.FREE, StationLayout.material(repairView(broken, 0, true, 2)));
        // nulla da riparare nella scelta: spento e senza icona, anche in creativa (design M4 §19.4, scelta 5)
        Map<PieceSlot, StationView.PieceInfo> industrial = Map.of(PieceSlot.HELMET, industrial(100));
        for (boolean free : new boolean[] {false, true}) {
            assertEquals(Material.NONE, StationLayout.material(repairView(broken, StationView.SELECT_CELL, free, 2)),
                    "the cell, free " + free);
            assertEquals(Material.NONE, StationLayout.material(repairView(broken, 1, free, 2)),
                    "an empty slot, free " + free);
            assertEquals(Material.NONE, StationLayout.material(repairView(industrial, 0, free, 2)),
                    "an industrial helmet, free " + free);
        }
        // con "Tutti" e i pezzi riparabili al massimo (l'Industriale danneggiato non conta) il riquadro dice ancora che
        // cosa il giocatore ha, anche se i pulsanti sono spenti
        Map<PieceSlot, StationView.PieceInfo> pieces = new EnumMap<>(PieceSlot.class);
        pieces.put(PieceSlot.HELMET, scrap(180));
        pieces.put(PieceSlot.TORSO, scrap(180));
        pieces.put(PieceSlot.LEFT_ARM, industrial(100));
        StationView allFull = repairView(pieces, StationView.SELECT_ALL, false, 2);
        assertEquals(Material.ON, StationLayout.material(allFull));
        assertEquals(OptionalInt.empty(), StationLayout.repairButton(allFull));
    }

    @Test
    void repairWidgetsTakeTheirSpritesAndCappedLabels() {
        List<ButtonState> states = List.of(ButtonState.NORMAL, ButtonState.HOVER, ButtonState.PRESSED,
                ButtonState.OFF);
        List<Sprite> repair = new ArrayList<>();
        List<Sprite> repairAll = new ArrayList<>();
        for (ButtonState state : states) {
            repair.add(StationLayout.repairSprite(state));
            repairAll.add(StationLayout.repairAllSprite(state));
        }
        assertEquals(List.of(StationLayout.RIPARA_NORMALE, StationLayout.RIPARA_SOPRA, StationLayout.RIPARA_PREMUTO,
                StationLayout.RIPARA_SPENTO), repair);
        assertEquals(List.of(StationLayout.RIPARA_TUTTO_NORMALE, StationLayout.RIPARA_TUTTO_SOPRA,
                StationLayout.RIPARA_TUTTO_PREMUTO, StationLayout.RIPARA_TUTTO_SPENTO), repairAll);
        // il riquadro acceso con il materiale da pagare o in creativa, spento senza materiale o senza nulla da riparare
        assertEquals(StationLayout.MATERIALE, StationLayout.materialSprite(Material.ON));
        assertEquals(StationLayout.MATERIALE, StationLayout.materialSprite(Material.FREE));
        assertEquals(StationLayout.MATERIALE_SPENTO, StationLayout.materialSprite(Material.OFF));
        assertEquals(StationLayout.MATERIALE_SPENTO, StationLayout.materialSprite(Material.NONE));

        // ogni widget ha la misura dei suoi disegni
        assertEquals(44, StationLayout.REPAIR.width());
        assertEquals(16, StationLayout.REPAIR.height());
        assertEquals(59, StationLayout.REPAIR_ALL.width());
        assertEquals(16, StationLayout.REPAIR_ALL.height());
        assertEquals(18, StationLayout.MATERIAL.width());
        assertEquals(18, StationLayout.MATERIAL.height());
        for (ButtonState state : ButtonState.values()) {
            assertSize("repairSprite(" + state + ")", StationLayout.repairSprite(state), StationLayout.REPAIR);
            assertSize("repairAllSprite(" + state + ")", StationLayout.repairAllSprite(state),
                    StationLayout.REPAIR_ALL);
        }
        for (Material material : Material.values()) {
            assertSize("materialSprite(" + material + ")", StationLayout.materialSprite(material),
                    StationLayout.MATERIAL);
            // e lo stesso disegno fa da posto ai moduli, sulla striscia e nella pagina (design moduli §7.1)
            for (int place = 0; place < 5; place++) {
                assertSize("materialSprite(" + material + ")", StationLayout.materialSprite(material),
                        StationLayout.moduleSlot(place));
            }
            for (int row = 0; row < 4; row++) {
                assertSize("materialSprite(" + material + ")", StationLayout.materialSprite(material),
                        StationLayout.craftIcon(row));
                assertSize("materialSprite(" + material + ")", StationLayout.materialSprite(material),
                        StationLayout.craftMaterial(row, 3));
            }
        }
        // l'icona del materiale, e sopra di lei il velo, dentro la cornice del riquadro
        Rect box = StationLayout.MATERIAL;
        int inset = StationLayout.MATERIAL_INSET;
        Rect icon = new Rect(box.x0() + inset, box.y0() + inset, box.x1() - inset, box.y1() - inset);
        assertEquals(16, icon.width());
        assertEquals(16, icon.height());
        assertSize("MATERIALE_VELO", StationLayout.MATERIALE_VELO, icon);

        // le etichette con il tetto, che tengono "Max: N" e il numero del riquadro nei loro widget; il numero esatto
        // e' nel suggerimento
        assertEquals("3", StationLayout.unitsLabel(3));
        assertEquals("999", StationLayout.unitsLabel(999));
        assertEquals("999+", StationLayout.unitsLabel(1000));
        assertEquals("999+", StationLayout.unitsLabel(Long.MAX_VALUE));
        assertEquals("99", StationLayout.countLabel(99));
        assertEquals("99+", StationLayout.countLabel(100));
    }

    /** Tutti i riquadri della tabella "Disposizione della schermata", per nome. */
    private static Map<String, Rect> table() {
        Map<String, Rect> table = new LinkedHashMap<>();
        table.put("TITLE", StationLayout.TITLE);
        table.put("FRAME_PANEL", StationLayout.FRAME_PANEL);
        table.putAll(places());
        table.put("PIECE_PANEL", StationLayout.PIECE_PANEL);
        table.putAll(header());
        table.putAll(repairWidgets());
        table.putAll(paintWidgets());
        table.putAll(moduleWidgets());
        table.put("CRAFT_PAGE", StationLayout.CRAFT_PAGE);
        table.putAll(craftWidgets());
        table.put("PREVIEW_PANEL", StationLayout.PREVIEW_PANEL);
        table.put("PREVIEW_CLIP", StationLayout.PREVIEW_CLIP);
        table.put("INVENTORY_LABEL", StationLayout.INVENTORY_LABEL);
        table.put("INVENTORY", StationLayout.INVENTORY);
        table.put("HOTBAR", StationLayout.HOTBAR);
        table.put("STOWED", StationLayout.STOWED);
        table.put("ALL_BUTTON", StationLayout.ALL_BUTTON);
        table.put("UNMOUNT", StationLayout.UNMOUNT);
        table.put("SHIELD", StationLayout.SHIELD);
        table.put("LOCK", StationLayout.LOCK);
        table.put("PRESETS_PANEL", StationLayout.PRESETS_PANEL);
        table.putAll(presetWidgets());
        table.put("COST_ROW", StationLayout.COST_ROW);
        return table;
    }

    /** I sei posti dei pezzi e la cella. */
    private static Map<String, Rect> places() {
        Map<String, Rect> places = new LinkedHashMap<>();
        StationLayout.PIECE_SLOTS.forEach((slot, r) -> places.put("PIECE_SLOTS " + slot, r));
        places.put("CELL", StationLayout.CELL);
        return places;
    }

    /** Le quattro parti dell'intestazione del pannello centrale. */
    private static Map<String, Rect> header() {
        Map<String, Rect> header = new LinkedHashMap<>();
        header.put("NAME", StationLayout.NAME);
        header.put("CONDITION", StationLayout.CONDITION);
        header.put("DURABILITY_NUMBERS", StationLayout.DURABILITY_NUMBERS);
        header.put("DURABILITY_BAR", StationLayout.DURABILITY_BAR);
        return header;
    }

    /** I tre widget della riparazione nel pannello centrale, sotto la barra della durata (design M4 §19.1). */
    private static Map<String, Rect> repairWidgets() {
        Map<String, Rect> widgets = new LinkedHashMap<>();
        widgets.put("MATERIAL", StationLayout.MATERIAL);
        widgets.put("REPAIR", StationLayout.REPAIR);
        widgets.put("REPAIR_ALL", StationLayout.REPAIR_ALL);
        return widgets;
    }

    /** I widget della vernice nel pannello centrale, sotto quelli della riparazione (design M4 §21.4). */
    private static Map<String, Rect> paintWidgets() {
        Map<String, Rect> widgets = new LinkedHashMap<>();
        widgets.put("REGION_PRIMARY", StationLayout.REGION_PRIMARY);
        widgets.put("REGION_SECONDARY", StationLayout.REGION_SECONDARY);
        for (int dye = 0; dye < DyePalette.DYES; dye++) {
            widgets.put("dye " + dye, StationLayout.dye(dye));
        }
        widgets.put("TIER_COLOUR", StationLayout.TIER_COLOUR);
        return widgets;
    }

    /** In fondo al pannello centrale i cinque posti della striscia dei moduli e "Craft" (design moduli §7.1). */
    private static Map<String, Rect> moduleWidgets() {
        Map<String, Rect> widgets = new LinkedHashMap<>();
        for (int place = 0; place < 5; place++) {
            widgets.put("moduleSlot " + place, StationLayout.moduleSlot(place));
        }
        widgets.put("CRAFT", StationLayout.CRAFT);
        return widgets;
    }

    /** Le quattro righe della pagina "Craft", al posto della riparazione e della vernice (design moduli §7.1). */
    private static Map<String, Rect> craftWidgets() {
        Map<String, Rect> widgets = new LinkedHashMap<>();
        for (int row = 0; row < 4; row++) {
            widgets.put("craftIcon " + row, StationLayout.craftIcon(row));
            for (int column = 0; column < 4; column++) {
                widgets.put("craftMaterial " + row + "," + column, StationLayout.craftMaterial(row, column));
            }
            widgets.put("craftBuild " + row, StationLayout.craftBuild(row));
        }
        return widgets;
    }

    /** L'etichetta e le tre righe dei preset nel loro pannello, sopra la riga dei costi (design M4 §21.4, punto 5). */
    private static Map<String, Rect> presetWidgets() {
        Map<String, Rect> widgets = new LinkedHashMap<>();
        widgets.put("PRESETS_LABEL", StationLayout.PRESETS_LABEL);
        for (int preset = 0; preset < 3; preset++) {
            widgets.put("presetNumber " + preset, StationLayout.presetNumber(preset));
            widgets.put("presetStrip " + preset, StationLayout.presetStrip(preset));
            widgets.put("presetApply " + preset, StationLayout.presetApply(preset));
            widgets.put("presetSave " + preset, StationLayout.presetSave(preset));
        }
        return widgets;
    }

    private static void assertInside(String name, Rect r, String outerName, Rect outer) {
        assertTrue(r.x0() >= outer.x0() && r.y0() >= outer.y0() && r.x1() <= outer.x1() && r.y1() <= outer.y1(),
                name + " " + r + " is not inside " + outerName + " " + outer);
    }

    private static void assertNoOverlap(Map<String, Rect> rects) {
        List<Map.Entry<String, Rect>> entries = new ArrayList<>(rects.entrySet());
        for (int i = 0; i < entries.size(); i++) {
            for (int j = i + 1; j < entries.size(); j++) {
                Map.Entry<String, Rect> a = entries.get(i);
                Map.Entry<String, Rect> b = entries.get(j);
                assertFalse(overlap(a.getValue(), b.getValue()),
                        a.getKey() + " " + a.getValue() + " overlaps " + b.getKey() + " " + b.getValue());
            }
        }
    }

    /** Vero se i due rettangoli hanno almeno un pixel in comune (bordi destro e in basso esclusi). */
    private static boolean overlap(Rect a, Rect b) {
        return a.x0() < b.x1() && b.x0() < a.x1() && a.y0() < b.y1() && b.y0() < a.y1();
    }

    private static Rect shifted(Rect r, int dx, int dy) {
        return new Rect(r.x0() + dx, r.y0() + dy, r.x1() + dx, r.y1() + dy);
    }

    /** Il riquadro, relativo all'angolo della schermata, negli scatti di 960x540 con la scala 2: LxA+X+Y. */
    private static String onScreen(Rect r) {
        int left = StationLayout.leftPos(GUI_WIDTH);
        int top = StationLayout.topPos(GUI_HEIGHT);
        return SCALE * r.width() + "x" + SCALE * r.height() + "+" + SCALE * (left + r.x0()) + "+"
                + SCALE * (top + r.y0());
    }

    /** Il centro del riquadro, relativo all'angolo della schermata, negli scatti di 960x540 con la scala 2: x,y. */
    private static String centreOnScreen(Rect r) {
        int left = StationLayout.leftPos(GUI_WIDTH);
        int top = StationLayout.topPos(GUI_HEIGHT);
        return (SCALE * (left + r.x0()) + SCALE * r.width() / 2) + ","
                + (SCALE * (top + r.y0()) + SCALE * r.height() / 2);
    }

    private static double centreX(Rect r) {
        return (r.x0() + r.x1()) / 2.0;
    }

    private static double centreY(Rect r) {
        return (r.y0() + r.y1()) / 2.0;
    }

    /** Il disegno e' grande come il riquadro in cui si disegna. */
    private static void assertSize(String name, Sprite sprite, Rect r) {
        assertEquals(r.width(), sprite.width(), name + " width");
        assertEquals(r.height(), sprite.height(), name + " height");
    }

    /** Una vista con i pezzi, la cella e la scelta dati, e le bandierine spente. */
    private static StationView view(Map<PieceSlot, StationView.PieceInfo> pieces, Optional<StationView.CellInfo> cell,
            int selection) {
        return new StationView(pieces, cell, false, false, false, false, selection, false, false);
    }

    /** Una vista del telaio della corporatura data con i pezzi e la cella dati, le bandierine spente e la scelta 0. */
    private static StationView buildView(Map<PieceSlot, StationView.PieceInfo> pieces,
            Optional<StationView.CellInfo> cell, FrameBuild build) {
        return new StationView(pieces, cell, false, false, false, false, 0, false, false, "", 0, Optional.empty(),
                build);
    }

    /** Una vista senza pezzi e senza cella, con le tre bandierine del lucchetto date. */
    private static StationView lockView(boolean unlocked, boolean canToggleLock, boolean ownerOnly) {
        return new StationView(Map.of(), Optional.empty(), unlocked, false, canToggleLock, ownerOnly, 0, false, false);
    }

    /**
     * Una vista con i dati della riparazione: i pezzi e la scelta dati, il giocatore in creativa ({@code free}) o no,
     * il lingotto di ferro come materiale e quante unita' ne ha; senza cella e senza risposta.
     */
    private static StationView repairView(Map<PieceSlot, StationView.PieceInfo> pieces, int selection, boolean free,
            int count) {
        return new StationView(pieces, Optional.empty(), false, false, false, false, selection, false, free,
                "minecraft:iron_ingot", count, Optional.empty());
    }

    /** Un pezzo Rottame da 180 alla durata data, con i 45 punti di un'unita' della frazione predefinita, 0,25. */
    private static StationView.PieceInfo scrap(int durability) {
        return new StationView.PieceInfo(Tier.SCRAP, durability, 180, Appearance.UNPAINTED, Appearance.UNPAINTED, 45);
    }

    /** Un pezzo Industriale da 240 alla durata data: la stazione non lo ripara, 0 punti di un'unita'. */
    private static StationView.PieceInfo industrial(int durability) {
        return new StationView.PieceInfo(Tier.INDUSTRIAL, durability, 240, Appearance.UNPAINTED, Appearance.UNPAINTED,
                0);
    }

    /**
     * Il fondo, escluso, del riquadro di un suggerimento di {@code lines} righe che il gioco disegna a quell'ordinata,
     * la stessa regola sulle due versioni: il testo comincia 12 pixel piu' su, e' alto 10 per riga, 8 se la riga e' una
     * sola, e il riquadro ne esce di 4.
     */
    private static int tooltipBottom(int y, int lines) {
        return y - 12 + (lines == 1 ? 8 : 10 * lines) + 4;
    }

    /** Vero se il punto (x, y) degli scatti di 960x540 cade nel riquadro, relativo all'angolo della schermata. */
    private static boolean hits(Rect r, int x, int y) {
        return r.contains(x / (double) SCALE - StationLayout.leftPos(GUI_WIDTH),
                y / (double) SCALE - StationLayout.topPos(GUI_HEIGHT));
    }
}
