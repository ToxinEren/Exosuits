package com.toxineren.exoframes.client;

import com.toxineren.exoframes.client.StationLayout.ButtonState;
import com.toxineren.exoframes.client.StationLayout.Rect;
import com.toxineren.exoframes.client.StationTarget.Widget;
import com.toxineren.exoframes.core.station.DyePalette;
import com.toxineren.exoframes.core.station.PaintRegion;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.station.StationTexts;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;

/**
 * I widget della vernice nel pannello centrale della schermata della stazione (design M4 §21.4), sotto quelli della
 * riparazione, dalla vista del telaio e dalla regione scelta:
 * <ul>
 * <li>"Primary" e "Secondary": premuto quello della regione che si usa, spento quello della regione che nessun pezzo
 * scelto ha. Spento "Secondary" per le gambe, il suo suggerimento lo dice;</li>
 * <li>la tavolozza, sedici tinte: il colore pieno, la cornice, il velo se le tinte del giocatore non bastano per tutto
 * il clic, e l'anello sotto il mouse;</li>
 * <li>il predefinito: i due colori del livello nelle due finestre della sua cornice, e l'anello sotto il mouse.</li>
 * </ul>
 * Con la cella, uno slot vuoto o "Tutti" senza pezzi non c'e' nulla da dipingere: le regioni sono spente e le tinte
 * hanno tutte il velo; il predefinito, che non ha un disegno da spento, resta come da acceso, e sotto il mouse non c'e'
 * l'anello, perche' il clic non fa nulla (design M4 §21.4, punto 4, e §21.11).
 * <p>
 * Che cosa e' acceso, che cosa ha il velo e i colori del livello li dice {@link StationPaintRules}: qui si disegna e
 * basta. Disegna con la texture della schermata ({@link StationScreen#TEXTURE}) sopra lo sfondo: chi disegna spegne la
 * fusione alla fine.
 */
final class StationPaintPanel {
    /** La riga di {@link StationLayout#PREDEFINITO}, dalla cima, che divide la finestra del primario dall'altra. */
    private static final int TIER_COLOUR_BAR = 11;
    /** L'alfa di un colore pieno: {@code GuiGraphics.fill} la vuole, e i colori della vernice sono senza. */
    private static final int OPAQUE = 0xFF000000;

    private final Font font;

    StationPaintPanel(Font font) {
        this.font = font;
    }

    /**
     * Le due regioni, la tavolozza e il predefinito, con l'angolo della schermata in ({@code left}, {@code top});
     * {@code chosen} e' la regione scelta nella schermata, {@code pressed} il bersaglio su cui e' tenuto il tasto
     * sinistro e {@code hover} quello sotto il mouse, null se non c'e'.
     */
    void draw(GuiGraphics graphics, int left, int top, StationView view, PaintRegion chosen, StationTarget pressed,
            StationTarget hover) {
        PaintRegion used = StationPaintRules.region(view, chosen);
        for (PaintRegion region : PaintRegion.values()) {
            StationTarget button = new StationTarget(Widget.REGION, region.ordinal());
            // prima se e' accesa: senza nulla da dipingere si usa il primario, ma e' spento anche lui
            ButtonState state = StationLayout.buttonState(StationPaintRules.regionOn(view, region),
                    region == used || button.equals(pressed), button.equals(hover));
            drawRegion(graphics, left, top, region, state);
        }
        // ogni pezzo ha il primario: spento vuol dire che la scelta non ha pezzi, e nessun clic dipinge
        StationTarget ring = StationPaintRules.regionOn(view, PaintRegion.PRIMARY) ? hover : null;
        for (int dye = 0; dye < DyePalette.DYES; dye++) {
            drawDye(graphics, left, top, dye, StationPaintRules.veiled(view, chosen, dye),
                    new StationTarget(Widget.DYE, dye).equals(ring));
        }
        drawTierColour(graphics, left, top, view, new StationTarget(Widget.TIER_COLOUR, 0).equals(ring));
    }

    /**
     * Le righe del suggerimento del bersaglio sotto il mouse ({@code hover}, null se non c'e'): quella di "Secondary"
     * spento per le gambe. La tavolozza e il predefinito non ne hanno: coprirebbe la tuta che sta cambiando colore, e
     * il nome e il costo stanno nella riga dei costi (design M4 §21.4, punto 9).
     */
    List<Component> tooltip(StationView view, PaintRegion chosen, StationTarget hover) {
        if (hover == null) {
            return List.of();
        }
        return StationPaintRules.tooltip(view, chosen, hover).stream()
                .map(line -> StationScreen.text(line.key(), line.args())).toList();
    }

    /** Il pulsante di una regione nel suo stato, con l'etichetta come quella di "Ripara". */
    private void drawRegion(GuiGraphics graphics, int left, int top, PaintRegion region, ButtonState state) {
        boolean primary = region == PaintRegion.PRIMARY;
        Sprite sprite = switch (state) {
            case NORMAL -> StationLayout.REGIONE_NORMALE;
            case HOVER -> StationLayout.REGIONE_SOPRA;
            case PRESSED -> StationLayout.REGIONE_PREMUTO;
            case OFF -> StationLayout.REGIONE_SPENTO;
        };
        StationRepairPanel.drawButton(graphics, font, left, top,
                primary ? StationLayout.REGION_PRIMARY : StationLayout.REGION_SECONDARY, sprite,
                Component.translatable(primary ? StationTexts.PRIMARY : StationTexts.SECONDARY),
                state != ButtonState.OFF);
    }

    /** Una tinta: il colore in tutto il riquadro, la cornice, il velo e l'anello, che sta un pixel fuori. */
    private static void drawDye(GuiGraphics graphics, int left, int top, int dye, boolean veiled, boolean ring) {
        Rect r = StationLayout.dye(dye);
        fill(graphics, left, top, r, DyePalette.rgb(dye));
        blit(graphics, left, top, StationLayout.TINTA, r);
        if (veiled) {
            blit(graphics, left, top, StationLayout.TINTA_SPENTA, r);
        }
        if (ring) {
            blit(graphics, left, top, StationLayout.TINTA_SOPRA, StationLayout.dyeZone(dye));
        }
    }

    /** Il predefinito: il primario del livello nella finestra in alto, il secondario sotto, la cornice e l'anello. */
    private static void drawTierColour(GuiGraphics graphics, int left, int top, StationView view, boolean ring) {
        Rect r = StationLayout.TIER_COLOUR;
        Rect inside = r.grow(-1);
        int bar = r.y0() + TIER_COLOUR_BAR;
        fill(graphics, left, top, new Rect(inside.x0(), inside.y0(), inside.x1(), bar),
                StationPaintRules.tierColour(view, PaintRegion.PRIMARY));
        fill(graphics, left, top, new Rect(inside.x0(), bar + 1, inside.x1(), inside.y1()),
                StationPaintRules.tierColour(view, PaintRegion.SECONDARY));
        blit(graphics, left, top, StationLayout.PREDEFINITO, r);
        if (ring) {
            blit(graphics, left, top, StationLayout.PREDEFINITO_SOPRA, StationLayout.TIER_COLOUR_ZONE);
        }
    }

    /**
     * Il rettangolo riempito di quel colore, RGB senza alfa. Il riempimento va subito allo schermo, quindi i disegni
     * che vengono dopo gli stanno sopra; spegne la fusione, e il disegno dopo la riaccende da se'.
     */
    private static void fill(GuiGraphics graphics, int left, int top, Rect r, int rgb) {
        graphics.fill(left + r.x0(), top + r.y0(), left + r.x1(), top + r.y1(), OPAQUE | rgb);
    }

    private static void blit(GuiGraphics graphics, int left, int top, Sprite sprite, Rect r) {
        StationScreen.TEXTURE.blit(graphics, sprite, left + r.x0(), top + r.y0());
    }
}
