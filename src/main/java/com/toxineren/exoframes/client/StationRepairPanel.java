package com.toxineren.exoframes.client;

import com.toxineren.exoframes.client.StationLayout.Material;
import com.toxineren.exoframes.client.StationLayout.Rect;
import com.toxineren.exoframes.core.station.RepairRule;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.station.StationTexts;
import java.util.List;
import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * I widget della riparazione nel pannello centrale della schermata della stazione (design M4 §5.3, §5.8 e §19.4),
 * sotto la barra della durata, dalla vista del telaio, con i loro suggerimenti:
 * <ul>
 * <li>il riquadro del materiale, a forma di slot, nello stato di {@link StationLayout#material}: con del materiale
 * l'icona del materiale con il conto ({@link StationLayout#countLabel}); senza, l'icona sotto il velo, nel riquadro
 * spento; in creativa l'icona senza numero; spento e senza icona se la scelta non ha nulla da riparare (la cella, uno
 * slot vuoto, un pezzo che la stazione non ripara). Il suggerimento: il nome del materiale e, in grigio, quante unita'
 * ne ha il giocatore, o che in creativa e' gratis;</li>
 * <li>"Ripara" e "Max: N", accesi solo quando il clic puo' fare qualcosa ({@link StationLayout#repairButton}), con
 * l'etichetta nel colore del testo, spenta se il pulsante e' spento; N sono le unita' del piano di "Tutto", con il
 * tetto ({@link StationLayout#unitsLabel}). Il suggerimento di un pulsante acceso dice che cosa fa il suo piano: con
 * un pezzo scelto i punti che il pezzo riceve davvero e il costo; con tutti i pezzi quanti ne raggiunge su quelli da
 * riparare e, in grigio, il costo; in creativa, al posto del costo, che e' gratis. Quello di un pulsante spento dice
 * perche' ({@link StationLayout#repairOffReason}); con nulla da riparare non c'e'.</li>
 * </ul>
 * Tutto viene dalla vista, con le regole della riparazione del server (design M4 §19.4): il client non usa la propria
 * config. Il materiale e' l'oggetto dell'id della vista nel registro del client; un id che il client non conosce (un
 * oggetto di una mod solo sul server) lascia il riquadro senza icona, e quindi senza numero, e i suggerimenti scrivono
 * l'id al posto del nome (scelta 10).
 * <p>
 * Disegna con la texture della schermata ({@link StationScreen#TEXTURE}) sopra lo sfondo: chi disegna spegne la fusione
 * alla fine. L'icona si rifa' solo quando la vista porta un altro materiale ({@link #update}).
 */
final class StationRepairPanel {
    /**
     * La quota a cui si disegna il velo, sopra l'icona del materiale: il gioco disegna le icone a 150 (piu' lo spessore
     * del modello) e i loro numeri a 200, come qui il velo.
     */
    private static final float OVER_ICON_Z = 200f;

    private final Font font;
    /** L'id del materiale dell'icona: vuoto, e senza icona, prima della prima vista. */
    private String iconId = "";
    /** L'icona del materiale: vuota se il client non conosce l'id. */
    private ItemStack icon = ItemStack.EMPTY;

    StationRepairPanel(Font font) {
        this.font = font;
    }

    /**
     * L'icona del materiale della vista, rifatta se l'id e' cambiato: l'oggetto dell'id nel registro del client, vuota
     * se l'id non si legge, se il registro non lo ha o se e' l'aria.
     */
    void update(StationView view) {
        String id = view.materialId();
        if (id.equals(iconId)) {
            return;
        }
        iconId = id;
        icon = materialIcon(id);
    }

    /**
     * Il riquadro del materiale, "Ripara" e "Tutto", con l'angolo della schermata in ({@code left}, {@code top});
     * {@code repairPressed} e {@code allPressed} veri mentre il tasto sinistro e' tenuto premuto sul pulsante,
     * {@code repairHover} e {@code allHover} con il mouse sopra.
     */
    void draw(GuiGraphics graphics, int left, int top, StationView view, boolean repairPressed, boolean repairHover,
            boolean allPressed, boolean allHover) {
        drawMaterial(graphics, left, top, view);
        boolean repairOn = StationLayout.repairButton(view).isPresent();
        drawButton(graphics, font, left, top, StationLayout.REPAIR,
                StationLayout.repairSprite(StationLayout.buttonState(repairOn, repairPressed, repairHover)),
                Component.translatable(StationTexts.REPAIR), repairOn);
        boolean allOn = StationLayout.repairAllButton(view).isPresent();
        drawButton(graphics, font, left, top, StationLayout.REPAIR_ALL,
                StationLayout.repairAllSprite(StationLayout.buttonState(allOn, allPressed, allHover)),
                Component.translatable(StationTexts.REPAIR_ALL,
                        StationLayout.unitsLabel(StationLayout.repairAllPlan(view).units())), allOn);
    }

    /**
     * Le righe del suggerimento nel punto (x, y), relativo all'angolo della schermata: quelle del riquadro del
     * materiale, di "Ripara" o di "Tutto"; vuote altrove.
     */
    List<Component> tooltip(StationView view, double x, double y) {
        if (StationLayout.MATERIAL.contains(x, y)) {
            return materialTooltip(view);
        }
        if (StationLayout.REPAIR.contains(x, y)) {
            return buttonTooltip(view, StationLayout.repairButton(view).isPresent(), StationLayout.repairPlan(view));
        }
        if (StationLayout.REPAIR_ALL.contains(x, y)) {
            return buttonTooltip(view, StationLayout.repairAllButton(view).isPresent(),
                    StationLayout.repairAllPlan(view));
        }
        return List.of();
    }

    /**
     * Il riquadro nel suo stato; poi, salvo con nulla da riparare, l'icona dentro la cornice, con il conto se il
     * giocatore ha del materiale e sotto il velo se non ne ha.
     */
    private void drawMaterial(GuiGraphics graphics, int left, int top, StationView view) {
        Material material = StationLayout.material(view);
        Rect r = StationLayout.MATERIAL;
        StationScreen.TEXTURE.blit(graphics, StationLayout.materialSprite(material), left + r.x0(), top + r.y0());
        if (material == Material.NONE) {
            return;
        }
        int x = left + r.x0() + StationLayout.MATERIAL_INSET;
        int y = top + r.y0() + StationLayout.MATERIAL_INSET;
        graphics.renderFakeItem(icon, x, y);
        if (material == Material.ON) {
            graphics.renderItemDecorations(font, icon, x, y, StationLayout.countLabel(view.materialCount()));
        } else if (material == Material.OFF) {
            drawVeil(graphics, x, y);
        }
    }

    /**
     * Il velo sopra un'icona gia' disegnata in quel punto, piu' in alto di lei ({@link #OVER_ICON_Z}), cosi' le sta
     * sopra anche con il controllo della profondita' acceso. Lo usano anche i moduli ({@link StationModulePanel}).
     */
    static void drawVeil(GuiGraphics graphics, int x, int y) {
        graphics.pose().pushPose();
        try {
            graphics.pose().translate(0f, 0f, OVER_ICON_Z);
            StationScreen.TEXTURE.blit(graphics, StationLayout.MATERIALE_VELO, x, y);
        } finally {
            graphics.pose().popPose();
        }
    }

    /**
     * Un pulsante: il disegno del suo stato e l'etichetta centrata come quella di "Tutti", nel colore del testo se e'
     * acceso, spenta se no. Lo usano anche le due regioni della vernice ({@link StationPaintPanel}) e i moduli
     * ({@link StationModulePanel}).
     */
    static void drawButton(GuiGraphics graphics, Font font, int left, int top, Rect r, Sprite sprite, Component label,
            boolean on) {
        StationScreen.TEXTURE.blit(graphics, sprite, left + r.x0(), top + r.y0());
        graphics.drawString(font, label, left + r.x0() + (r.width() - font.width(label)) / 2,
                top + r.y0() + (r.height() - font.lineHeight) / 2 + 1, on ? StationLayout.TEXT : StationLayout.TEXT_DIM,
                false);
    }

    /**
     * Il suggerimento del riquadro: nessuno con nulla da riparare; altrimenti il nome del materiale e, in grigio, il
     * conto intero del giocatore, o che in creativa e' gratis.
     */
    private List<Component> materialTooltip(StationView view) {
        Material material = StationLayout.material(view);
        if (material == Material.NONE) {
            return List.of();
        }
        MutableComponent second = material == Material.FREE ? Component.translatable(StationTexts.FREE)
                : Component.translatable(StationTexts.HAVE, view.materialCount());
        return List.of(materialName(), second.withStyle(ChatFormatting.GRAY));
    }

    /**
     * Il suggerimento di "Ripara" o di "Tutto", con il piano del pulsante. Acceso, con un pezzo scelto: i punti che il
     * pezzo riceve davvero (mai piu' di quelli che gli mancano, design M4 §19.4, scelta 13) e il costo, unita' e nome;
     * con tutti i pezzi: quanti ne raggiunge su quelli riparabili sotto il massimo (scelta 6) e, in grigio, il costo;
     * in creativa, al posto del costo, che e' gratis. Spento: la ragione, con "1" e il nome se manca il materiale
     * (scelta 4); nessuna riga con nulla da riparare.
     */
    private List<Component> buttonTooltip(StationView view, boolean on, RepairRule.Plan plan) {
        if (!on) {
            Optional<String> reason = StationLayout.repairOffReason(view);
            if (reason.isEmpty()) {
                return List.of();
            }
            String key = reason.get();
            return List.of(key.equals(StationTexts.MISSING_TIP) ? Component.translatable(key, "1", materialName())
                    : Component.translatable(key));
        }
        if (view.selection() == StationView.SELECT_ALL) {
            MutableComponent cost = view.free() ? Component.translatable(StationTexts.FREE)
                    : Component.translatable(StationTexts.COST, plan.units(), materialName());
            return List.of(Component.translatable(StationTexts.REPAIR_REACH, plan.reached(), plan.belowMax()),
                    cost.withStyle(ChatFormatting.GRAY));
        }
        long points = 0;
        for (int given : plan.points().values()) {
            points += given;
        }
        Component cost = view.free() ? Component.translatable(StationTexts.FREE)
                : Component.translatable(StationTexts.AMOUNT, plan.units(), materialName());
        return List.of(Component.translatable(StationTexts.REPAIR_TIP, points, cost));
    }

    /**
     * Il nome del materiale, quello del suo oggetto; l'id della vista se il client non conosce l'oggetto. E' anche la
     * prima riga dei costi di "Ripara" e di "Tutto" (design M4 §21.4, punto 8).
     */
    Component materialName() {
        return icon.isEmpty() ? Component.literal(iconId) : icon.getHoverName();
    }

    /**
     * L'icona dell'oggetto dell'id nel registro del client: vuota se l'id non si legge, se il registro non lo ha o se
     * e' l'aria (una pila vuota). La usano anche i materiali con cui si costruisce ({@link StationModulePanel}).
     */
    static ItemStack materialIcon(String id) {
        ResourceLocation location = ResourceLocation.tryParse(id);
        if (location == null || !BuiltInRegistries.ITEM.containsKey(location)) {
            return ItemStack.EMPTY;
        }
        Item item = BuiltInRegistries.ITEM.get(location);
        return item == Items.AIR ? ItemStack.EMPTY : new ItemStack(item);
    }
}
