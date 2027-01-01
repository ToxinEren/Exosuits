package com.toxineren.exoframes.client;

import com.toxineren.exoframes.client.StationLayout.ButtonState;
import com.toxineren.exoframes.client.StationLayout.Material;
import com.toxineren.exoframes.client.StationLayout.Rect;
import com.toxineren.exoframes.client.StationTarget.Widget;
import com.toxineren.exoframes.content.ModItems;
import com.toxineren.exoframes.content.ModuleItem;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.module.MountedModule;
import com.toxineren.exoframes.core.station.BuildCost;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.station.StationTexts;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.ItemStack;

/**
 * I moduli nel pannello centrale della schermata della stazione (design moduli §7.1), con i loro suggerimenti:
 * <ul>
 * <li>in fondo la striscia dei posti del pezzo scelto, ognuno con l'icona del suo modulo, nel riquadro del materiale.
 * Un modulo montato e spento (§5.1) sta sotto il velo, nel riquadro spento; il suggerimento ha il nome e, in grigio,
 * perche' non va o come si toglie. Un posto libero non ne ha;</li>
 * <li>accanto "Craft", premuto con la sua pagina aperta e spento quando per la scelta non c'e' nulla da costruire;</li>
 * <li>la pagina aperta, al posto della riparazione e della vernice: il pannello liscio, e per ogni modulo che va sul
 * pezzo scelto una riga con la sua icona, i materiali, ognuno con quanti ne vuole il costo, e "Build". Un materiale che
 * non basta ha il riquadro spento, il velo e il numero rosso. Il suggerimento dell'icona e' quello dell'oggetto modulo;
 * quello di un materiale ha il nome e, in grigio, quanti ne ha il giocatore, o che in creativa e' gratis.</li>
 * </ul>
 * Quanti posti, quali righe, che cosa basta e che cosa e' acceso lo dice {@link StationModuleRules}: qui si disegna e
 * basta. I moduli e i materiali sono i loro oggetti; un materiale che il client non conosce lascia il riquadro senza
 * icona e senza numero, e il suo id al posto del nome, come nella riparazione. Disegna con la texture della schermata
 * ({@link StationScreen#TEXTURE}) sopra lo sfondo: chi disegna spegne la fusione alla fine.
 */
final class StationModulePanel {
    private final Font font;
    private final StationModuleRules rules;
    /** Le icone dei moduli gia' disegnati: vuota per un tipo senza oggetto, che puo' montare solo un comando. */
    private final Map<ModuleType, ItemStack> moduleIcons = new EnumMap<>(ModuleType.class);
    /** Le icone dei materiali gia' disegnati, per id: un id ha sempre lo stesso oggetto. */
    private final Map<String, ItemStack> materialIcons = new HashMap<>();

    StationModulePanel(Font font, StationModuleRules rules) {
        this.font = font;
        this.rules = rules;
    }

    /**
     * La striscia e "Craft", con l'angolo della schermata in ({@code left}, {@code top}); {@code pageOpen} vero con la
     * pagina aperta, {@code pressed} il bersaglio su cui e' tenuto il tasto sinistro e {@code hover} quello sotto il
     * mouse, null se non c'e'.
     */
    void drawStrip(GuiGraphics graphics, int left, int top, StationView view, boolean pageOpen, StationTarget pressed,
            StationTarget hover) {
        for (int place = 0; place < StationModuleRules.places(view); place++) {
            Rect r = StationLayout.moduleSlot(place);
            ItemStack icon = StationModuleRules.module(view, place).map(MountedModule::type).map(this::moduleIcon)
                    .orElse(ItemStack.EMPTY);
            drawBox(graphics, left + r.x0(), top + r.y0(), icon, StationModuleRules.offReason(view, place).isEmpty());
        }
        drawButton(graphics, left, top, StationLayout.CRAFT, StationTexts.CRAFT, rules.craftOn(view), pageOpen,
                new StationTarget(Widget.CRAFT, 0), pressed, hover);
    }

    /** La pagina aperta, sopra cio' che copre: il pannello liscio e le sue righe. I parametri di {@link #drawStrip}. */
    void drawPage(GuiGraphics graphics, int left, int top, StationView view, StationTarget pressed,
            StationTarget hover) {
        int y = top + StationLayout.CRAFT_PAGE.y0();
        for (Sprite band : StationLayout.CRAFT_BACKGROUND) {
            StationScreen.TEXTURE.blit(graphics, band, left + StationLayout.CRAFT_PAGE.x0(), y);
            y += band.height();
        }
        List<ModuleType> rows = rules.rows(view);
        for (int row = 0; row < rows.size(); row++) {
            Rect icon = StationLayout.craftIcon(row);
            drawBox(graphics, left + icon.x0(), top + icon.y0(), moduleIcon(rows.get(row)), true);
            List<BuildCost.Line> lines = rules.cost(rows.get(row)).lines();
            for (int column = 0; column < lines.size(); column++) {
                drawMaterial(graphics, left, top, StationLayout.craftMaterial(row, column), lines.get(column),
                        rules.enough(view, lines.get(column)));
            }
            drawButton(graphics, left, top, StationLayout.craftBuild(row), StationTexts.BUILD,
                    rules.buildButton(view, row).isPresent(), false, new StationTarget(Widget.BUILD, row), pressed,
                    hover);
        }
    }

    /**
     * Le righe del suggerimento nel punto (x, y), relativo all'angolo della schermata: di un modulo della striscia e,
     * con la pagina aperta, dell'icona di una sua riga o di un suo materiale; vuote altrove. Che cosa manca a "Build"
     * sta nella riga dei costi ({@link #missing}).
     */
    List<Component> tooltip(StationView view, boolean pageOpen, double x, double y) {
        for (int place = 0; place < StationModuleRules.places(view); place++) {
            if (StationLayout.moduleSlot(place).contains(x, y)) {
                return placeTooltip(view, place);
            }
        }
        List<ModuleType> rows = pageOpen ? rules.rows(view) : List.of();
        for (int row = 0; row < rows.size(); row++) {
            if (StationLayout.craftIcon(row).contains(x, y)) {
                return moduleTooltip(rows.get(row));
            }
            List<BuildCost.Line> lines = rules.cost(rows.get(row)).lines();
            for (int column = 0; column < lines.size(); column++) {
                if (StationLayout.craftMaterial(row, column).contains(x, y)) {
                    return materialTooltip(view, lines.get(column).item());
                }
            }
        }
        return List.of();
    }

    /** Che cosa manca per costruire, con la frase della risposta del server: quanti ne vuole il costo, e il nome. */
    Component missing(BuildCost.Line line) {
        return Component.translatable(StationTexts.MISSING, line.count(), materialName(line.item()));
    }

    /** Un riquadro con la sua icona, acceso, o spento e con il velo. */
    private static void drawBox(GuiGraphics graphics, int x, int y, ItemStack icon, boolean on) {
        StationScreen.TEXTURE.blit(graphics, StationLayout.materialSprite(on ? Material.ON : Material.OFF), x, y);
        int iconX = x + StationLayout.MATERIAL_INSET;
        int iconY = y + StationLayout.MATERIAL_INSET;
        graphics.renderFakeItem(icon, iconX, iconY);
        if (!on) {
            StationRepairPanel.drawVeil(graphics, iconX, iconY);
        }
    }

    /** Un materiale del costo: il riquadro, e sopra, velo compreso, quanti ne servono, in rosso se non bastano. */
    private void drawMaterial(GuiGraphics graphics, int left, int top, Rect r, BuildCost.Line line, boolean enough) {
        ItemStack icon = materialIcon(line.item());
        drawBox(graphics, left + r.x0(), top + r.y0(), icon, enough);
        // il gioco scrive il numero in bianco: il rosso, lo stesso di TEXT_MISSING, sta nel testo
        String count = Integer.toString(line.count());
        graphics.renderItemDecorations(font, icon, left + r.x0() + StationLayout.MATERIAL_INSET,
                top + r.y0() + StationLayout.MATERIAL_INSET, enough ? count : ChatFormatting.RED + count);
    }

    /**
     * "Craft" o un "Build" nel suo stato, con la scritta al centro ({@link StationLayout#labelX}), nel colore del testo
     * se e' acceso e spenta se no; {@code held} vero se e' premuto per la scelta che fa.
     */
    private void drawButton(GuiGraphics graphics, int left, int top, Rect r, String label, boolean on, boolean held,
            StationTarget button, StationTarget pressed, StationTarget hover) {
        ButtonState state = StationLayout.buttonState(on, held || button.equals(pressed), button.equals(hover));
        StationPaintPanel.blit(graphics, left, top, StationLayout.allSprite(state), r);
        Component text = Component.translatable(label);
        graphics.drawString(font, text, left + StationLayout.labelX(r, font.width(text)),
                top + r.y0() + (r.height() - font.lineHeight) / 2 + 1, on ? StationLayout.TEXT : StationLayout.TEXT_DIM,
                false);
    }

    private List<Component> placeTooltip(StationView view, int place) {
        List<Component> lines = new ArrayList<>();
        StationModuleRules.module(view, place).ifPresent(module -> lines.add(ModuleItem.nameOf(module.type())));
        StationModuleRules.placeTip(view, place)
                .ifPresent(key -> lines.add(Component.translatable(key).withStyle(ChatFormatting.GRAY)));
        return lines;
    }

    /** Il nome di un modulo da costruire e le righe del suo oggetto: dove va e che cosa fa. */
    private List<Component> moduleTooltip(ModuleType type) {
        List<Component> lines = new ArrayList<>();
        lines.add(ModuleItem.nameOf(type));
        ModItems.module(type).ifPresent(item -> item.tooltip(moduleIcon(type), lines, false));
        return lines;
    }

    private List<Component> materialTooltip(StationView view, String material) {
        MutableComponent have = view.free() ? Component.translatable(StationTexts.FREE)
                : Component.translatable(StationTexts.HAVE, rules.owned(view, material));
        return List.of(materialName(material), have.withStyle(ChatFormatting.GRAY));
    }

    /** Il nome del materiale, quello del suo oggetto; l'id se il client non lo conosce. */
    private Component materialName(String material) {
        ItemStack icon = materialIcon(material);
        return icon.isEmpty() ? Component.literal(material) : icon.getHoverName();
    }

    private ItemStack materialIcon(String material) {
        return materialIcons.computeIfAbsent(material, StationRepairPanel::materialIcon);
    }

    private ItemStack moduleIcon(ModuleType type) {
        return moduleIcons.computeIfAbsent(type, each -> ModItems.module(each).map(ItemStack::new)
                .orElse(ItemStack.EMPTY));
    }
}
