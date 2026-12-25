package com.toxineren.exoframes.client;

import com.toxineren.exoframes.client.StationLayout.ButtonState;
import com.toxineren.exoframes.client.StationLayout.Rect;
import com.toxineren.exoframes.client.StationTarget.Widget;
import com.toxineren.exoframes.core.station.PaintRegion;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.core.station.StationView.PaintInfo;
import com.toxineren.exoframes.station.StationTexts;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * Le tre righe dei preset di colori nella schermata della stazione (design M4 §21.4, punti 5 e 6), sotto l'anteprima e
 * sopra la riga dei costi, dalla vista del telaio:
 * <ul>
 * <li>l'etichetta "Presets" e il numero di ogni riga;</li>
 * <li>la striscia di cio' che e' salvato, uguale sui due telai: dodici caselle, il primario e il secondario di ogni
 * pezzo nell'ordine di {@code PieceSlot}. La casella di un pezzo che il preset non ha lascia vedere il fondo scuro
 * della striscia, senza nulla sopra (design M4 §21.11). Un preset vuoto ha un tratteggio e "empty";</li>
 * <li>"applica", il pennello, e "salva", il libro: accesi quando il clic manda un numero, con il suggerimento che dice
 * che cosa fanno o perche' sono spenti.</li>
 * </ul>
 * Che cosa e' acceso, i colori delle caselle e i testi li dice {@link StationPaintRules}: qui si disegna e basta. Che
 * cosa farebbe "applica" su questo telaio lo mostrano l'anteprima e la riga dei costi della schermata. Disegna con la
 * texture della schermata ({@link StationScreen#TEXTURE}) sopra lo sfondo: chi disegna spegne la fusione alla fine.
 */
final class StationPresetPanel {
    private final Font font;

    StationPresetPanel(Font font) {
        this.font = font;
    }

    /**
     * L'etichetta e le tre righe, con l'angolo della schermata in ({@code left}, {@code top}); {@code chosen} e' la
     * regione scelta nella schermata, {@code pressed} il bersaglio su cui e' tenuto il tasto sinistro e {@code hover}
     * quello sotto il mouse, null se non c'e'.
     */
    void draw(GuiGraphics graphics, int left, int top, StationView view, PaintRegion chosen, StationTarget pressed,
            StationTarget hover) {
        drawText(graphics, left, top, Component.translatable(StationTexts.PRESETS), StationLayout.PRESETS_LABEL,
                StationLayout.TEXT);
        for (int preset = 0; preset < PaintInfo.PRESETS; preset++) {
            drawText(graphics, left, top, Component.literal(Integer.toString(preset + 1)),
                    StationLayout.presetNumber(preset), StationLayout.TEXT);
            drawStrip(graphics, left, top, preset, StationPaintRules.presetBoxes(view, preset));
            StationTarget apply = new StationTarget(Widget.APPLY, preset);
            StationPaintPanel.blit(graphics, left, top,
                    StationLayout.applySprite(state(view, chosen, apply, pressed, hover)),
                    StationLayout.presetApply(preset));
            StationTarget save = new StationTarget(Widget.SAVE, preset);
            StationPaintPanel.blit(graphics, left, top,
                    StationLayout.saveSprite(state(view, chosen, save, pressed, hover)),
                    StationLayout.presetSave(preset));
        }
    }

    /**
     * Le righe del suggerimento del bersaglio sotto il mouse ({@code hover}, null se non c'e'), se e' "applica" o
     * "salva": la prima nel colore del testo, le altre in grigio, in rosso una tinta che non basta (design M4 §21.4,
     * punto 6).
     */
    List<Component> tooltip(StationView view, PaintRegion chosen, StationTarget hover) {
        if (hover == null || hover.widget() != Widget.APPLY && hover.widget() != Widget.SAVE) {
            return List.of();
        }
        List<Component> lines = new ArrayList<>();
        for (StationPaintRules.Line line : StationPaintRules.tooltip(view, chosen, hover)) {
            MutableComponent text = StationScreen.text(line.key(), line.args());
            lines.add(lines.isEmpty() ? text
                    : text.withStyle(line.missing() ? ChatFormatting.RED : ChatFormatting.GRAY));
        }
        return lines;
    }

    /**
     * Lo stato di un pulsante: acceso se il clic manda un numero. Il bersaglio si confronta tutto, preset compreso:
     * premendo "applica" di una riga le altre due restano come sono.
     */
    private static ButtonState state(StationView view, PaintRegion chosen, StationTarget button, StationTarget pressed,
            StationTarget hover) {
        return StationLayout.buttonState(StationPaintRules.button(view, chosen, button).isPresent(),
                button.equals(pressed), button.equals(hover));
    }

    /** La striscia di un preset: il fondo e sopra le sue caselle, o il tratteggio e "empty" se non ne ha. */
    private void drawStrip(GuiGraphics graphics, int left, int top, int preset, List<OptionalInt> boxes) {
        Rect strip = StationLayout.presetStrip(preset);
        if (boxes.isEmpty()) {
            StationPaintPanel.blit(graphics, left, top, StationLayout.PRESET_VUOTO, strip);
            drawText(graphics, left, top, Component.translatable(StationTexts.PRESET_EMPTY),
                    StationLayout.presetEmptyLabel(preset), StationLayout.TEXT_DIM);
            return;
        }
        StationPaintPanel.blit(graphics, left, top, StationLayout.PRESET_COLORI, strip);
        for (int box = 0; box < boxes.size(); box++) {
            OptionalInt colour = boxes.get(box);
            // un pezzo che il preset non ha: resta il fondo scuro della striscia, senza nulla sopra (design M4 §21.11)
            if (colour.isPresent()) {
                StationPaintPanel.fill(graphics, left, top, StationLayout.presetBox(preset, box), colour.getAsInt());
            }
        }
    }

    /** Una scritta con la cima e l'inizio del suo riquadro, senza ombra come le altre della schermata. */
    private void drawText(GuiGraphics graphics, int left, int top, Component text, Rect r, int colour) {
        graphics.drawString(font, text, left + r.x0(), top + r.y0(), colour, false);
    }
}
