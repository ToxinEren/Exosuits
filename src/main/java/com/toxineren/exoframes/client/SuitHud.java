package com.toxineren.exoframes.client;

import com.toxineren.exoframes.RedstoneExoframes;
import com.toxineren.exoframes.client.HudLayout.Rect;
import com.toxineren.exoframes.compat.Compat;
import com.toxineren.exoframes.compat.FrameIndicators;
import com.toxineren.exoframes.compat.Ids;
import com.toxineren.exoframes.compat.client.ClientCompat;
import com.toxineren.exoframes.content.ModItems;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.energy.EnergyState;
import com.toxineren.exoframes.core.frame.FrameState;
import com.toxineren.exoframes.core.frame.HudLevel;
import com.toxineren.exoframes.core.module.ModuleStatus;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.frame.SuitSize;
import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.event.events.client.ClientTickEvent;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/**
 * L'HUD della tuta (design M4 §5.12): al posto della riga dell'energia di M3, per chi indossa la tuta, un gruppo
 * nell'angolo in basso opposto alla mano principale ({@link HudLayout}) con la barra dell'energia, la percentuale, le
 * celle di scorta e l'avviso e, con un elmo che funziona, la sagoma dei sei pezzi colorata per condizione, in alto a
 * destra un riquadro per ogni tipo di modulo montato (design moduli §8) e, in prima persona, la vignetta del casco nei
 * quattro angoli dello schermo. Che cosa disegnare lo decide {@link HudModel}, calcolato una volta per tick del client
 * (il partialTick non serve: l'HUD cambia a tick) dalla copia dello stato del server ({@code clientView}) e dagli
 * indicatori che il server manda ({@code clientIndicators}): il client non confronta la carica con soglie sue (DEC-23).
 * Si disegna dal gancio dell'HUD di {@code ClientRenderHooks} a ogni fotogramma, con i disegni della texture dell'HUD
 * (piastra, sagoma, avviso, icona della cella, cornice e riempimento della barra: {@link HudLayout}), i testi, le icone
 * e i bordi dei moduli e la texture della vignetta, tutto a scala 1, senza toccare la pila delle pose; nulla con
 * l'interfaccia nascosta (F1), con l'HUD nascosto da H ({@link ClientPrefs}), da spettatore. La texture dell'HUD e
 * quella della vignetta sono quelle della parte 4d nello stile A, scritte da tools/art/gui.py. Una
 * {@code RuntimeException} nel tick o nel disegno non chiude il gioco: quel tick l'HUD sparisce, o quel fotogramma non
 * si disegna, con un ERROR una volta per sessione ciascuno (si azzerano all'uscita dal mondo), e la fusione accesa per
 * i disegni si spegne comunque. Solo client. {@link #register()} gira una volta durante l'init della mod, che su Forge
 * e NeoForge e' un thread del caricamento delle mod; tutto il resto (tick, disegno, azzeramento e lo stato che
 * condividono) gira sul thread del client.
 */
final class SuitHud {
    /** La percentuale dell'energia, con il numero come argomento. */
    static final String PERCENT = "hud." + RedstoneExoframes.MOD_ID + ".percent";
    /** Il testo al posto della barra di un telaio senza cella, che nella riga del testo non entra (design §5.12). */
    static final String NO_CELL = "hud." + RedstoneExoframes.MOD_ID + ".no_cell";
    /** Il segno davanti al numero delle celle di scorta: il segno di moltiplicazione (U+00D7). */
    private static final String TIMES = "\u00d7";
    /**
     * La texture della vignetta del casco, generata da tools/art/gui.py: i quattro angoli di
     * {@link HudLayout#VIGNETTE_W} x {@link HudLayout#VIGNETTE_H} gia' al loro posto, nell'ordine di
     * {@link HudLayout#vignetteCorners} due per riga (alto a sinistra, alto a destra; basso a sinistra, basso a
     * destra), cosi' il disegno non specchia nulla e ogni angolo ha il suo disegno (i riflessi solo in alto).
     */
    static final ResourceLocation VIGNETTE_TEXTURE = Ids.of("textures/gui/hud_vignette.png");
    private static final GuiTexture VIGNETTE = new GuiTexture(VIGNETTE_TEXTURE, 2 * HudLayout.VIGNETTE_W,
            2 * HudLayout.VIGNETTE_H);
    /**
     * I quattro angoli nella texture della vignetta, nell'ordine di {@link HudLayout#vignetteCorners}: l'angolo i nella
     * colonna i % 2 e nella riga i / 2.
     */
    private static final List<Sprite> VIGNETTE_CORNERS = List.of(
            new Sprite(0, 0, HudLayout.VIGNETTE_W, HudLayout.VIGNETTE_H),
            new Sprite(HudLayout.VIGNETTE_W, 0, HudLayout.VIGNETTE_W, HudLayout.VIGNETTE_H),
            new Sprite(0, HudLayout.VIGNETTE_H, HudLayout.VIGNETTE_W, HudLayout.VIGNETTE_H),
            new Sprite(HudLayout.VIGNETTE_W, HudLayout.VIGNETTE_H, HudLayout.VIGNETTE_W, HudLayout.VIGNETTE_H));
    /** La texture dei disegni dell'HUD, generata da tools/art/gui.py: i posti sono in {@link HudLayout}. */
    static final ResourceLocation HUD_TEXTURE = Ids.of("textures/gui/hud.png");
    private static final GuiTexture HUD = new GuiTexture(HUD_TEXTURE, HudLayout.TEXTURE_W, HudLayout.TEXTURE_H);
    /** L'icona di un modulo: tutta la sua texture. */
    private static final Sprite MODULE_ICON = new Sprite(0, 0, HudLayout.MODULE_ICON, HudLayout.MODULE_ICON);
    /**
     * La texture dell'icona di ogni tipo di modulo gia' disegnato: la PNG del suo oggetto, come texture e non come
     * oggetto (design moduli §8); vuota per un tipo che un oggetto non ce l'ha. Solo sul thread del client.
     */
    private static final Map<ModuleType, Optional<GuiTexture>> MODULE_ICONS = new EnumMap<>(ModuleType.class);

    /** Il modello dell'ultimo tick: quello che il disegno mostra fino al tick dopo. */
    private static HudModel model = HudModel.NONE;
    /** Lo stato dell'energia del tick prima, per il lampeggio dell'avviso. */
    private static Optional<EnergyState> energyBefore = Optional.empty();
    /** I tick passati nello stato dell'energia di adesso ({@link HudModel#ticksInState}). */
    private static long ticksInState;
    /** Vero dopo il primo ERROR della sessione nel tick. */
    private static boolean updateFailureLogged;
    /** Vero dopo il primo ERROR della sessione nel disegno. */
    private static boolean drawFailureLogged;

    private SuitHud() {
    }

    /**
     * Aggancia il disegno all'HUD del gioco e il calcolo del modello al tick del client, e l'azzeramento all'uscita
     * dal mondo. Una volta, da {@link RedstoneExoframesClient#init()}: durante l'init della mod, su Forge e NeoForge
     * in un thread del caricamento delle mod.
     */
    static void register() {
        ClientCompat.renderHooks().addHudRenderer(SuitHud::render);
        ClientTickEvent.CLIENT_POST.register(SuitHud::tick);
        ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> reset());
    }

    /**
     * Il modello di questo tick: {@link HudModel#NONE} senza giocatore, altrimenti dal livello
     * ({@link HudLevel#of}), dallo stato dell'energia del server e dai tick passati in quello stato, e dalle celle di
     * scorta, contate solo se l'HUD ha qualcosa da disegnare.
     */
    private static void tick(Minecraft minecraft) {
        try {
            LocalPlayer player = minecraft.player;
            if (player == null) {
                model = HudModel.NONE;
                return;
            }
            Optional<FrameState> view = Compat.frameState().clientView(player);
            HudLevel level = HudLevel.of(SuitSize.wearsSuit(player), view);
            Optional<FrameIndicators> indicators = Compat.frameState().clientIndicators(player);
            Optional<EnergyState> energy = indicators.map(FrameIndicators::energyState);
            ticksInState = HudModel.ticksInState(energyBefore, energy, ticksInState);
            energyBefore = energy;
            int spareCells = level == HudLevel.NONE ? 0 : spareCells(player);
            model = HudModel.of(level, view.orElse(null), indicators, spareCells, ticksInState);
        } catch (RuntimeException e) {
            model = HudModel.NONE;
            if (!updateFailureLogged) {
                updateFailureLogged = true;
                RedstoneExoframes.LOGGER.error("Suit HUD update failed with {}; the HUD is hidden until an update "
                        + "works (logged once per session)", e.getClass().getName(), e);
            }
        }
    }

    /**
     * Le celle di scorta (design §5.12, riga "celle di scorta"): la somma delle pile di celle di redstone con carica
     * maggiore di zero nell'inventario (barra compresa) e nella seconda mano, che resta giusta anche se un giorno le
     * celle si impilassero. La cella montata nel telaio non e' nell'inventario e non conta.
     */
    private static int spareCells(Player player) {
        Inventory inventory = player.getInventory();
        return chargedCells(inventory.items) + chargedCells(inventory.offhand);
    }

    private static int chargedCells(List<ItemStack> stacks) {
        int cells = 0;
        for (ItemStack stack : stacks) {
            if (stack.is(ModItems.REDSTONE_CELL.get()) && Compat.itemData().cellEnergy(stack) > 0) {
                cells += stack.getCount();
            }
        }
        return cells;
    }

    /**
     * Disegna il modello dell'ultimo tick: per prima, con {@link HudLevel#FULL}, in prima persona e con la preferenza
     * accesa ({@link ClientPrefs#vignette()}), la vignetta, sotto tutto il resto; poi, nell'angolo della mano
     * principale di adesso, la piastra del livello, con {@link HudLevel#FULL} la sagoma e, in alto a destra, i moduli,
     * poi il sottogruppo dell'energia. La fusione accesa per i disegni si spegne in un {@code finally}.
     */
    private static void render(GuiGraphics graphics) {
        try {
            HudModel shown = model;
            Minecraft minecraft = Minecraft.getInstance();
            LocalPlayer player = minecraft.player;
            if (shown.level() == HudLevel.NONE || minecraft.options.hideGui || ClientPrefs.hudHidden()
                    || player == null || player.isSpectator()) {
                return;
            }
            int w = graphics.guiWidth();
            int h = graphics.guiHeight();
            try {
                if (shown.level() == HudLevel.FULL && minecraft.options.getCameraType().isFirstPerson()
                        && ClientPrefs.vignette()) {
                    drawVignette(graphics, w, h);
                }
                boolean mainRight = player.getMainArm() == HumanoidArm.RIGHT;
                Rect plate = HudLayout.plate(w, h, mainRight, shown.level());
                HUD.blit(graphics, shown.level() == HudLevel.FULL ? HudLayout.PIASTRA : HudLayout.PIASTRA_BARRA,
                        plate.x0(), plate.y0());
                if (shown.level() == HudLevel.FULL) {
                    drawSilhouette(graphics, HudLayout.silhouetteGroup(w, h, mainRight), shown);
                    drawModules(graphics, w, shown);
                }
                drawEnergy(graphics, minecraft.font, HudLayout.energyGroup(w, h, mainRight), shown);
            } finally {
                GuiTexture.endBlend();
            }
        } catch (RuntimeException e) {
            if (!drawFailureLogged) {
                drawFailureLogged = true;
                RedstoneExoframes.LOGGER.error("Suit HUD drawing failed with {}; the HUD is skipped for this frame "
                        + "(logged once per session)", e.getClass().getName(), e);
            }
        }
    }

    /**
     * La vignetta del casco (design M4 §5.12, "Vignetta"): i quattro angoli della texture, ciascuno nel suo angolo
     * dell'interfaccia ({@link HudLayout#vignetteCorners}), a scala 1, con la fusione accesa ({@link GuiTexture#blit}):
     * la texture e' traslucida. Il gancio dell'HUD disegna dopo tutto l'HUD del gioco base, e la differenza fra i
     * loader e' voluta (design M4 §5.12 e §10): solo su NeoForge 1.21.1 gli elementi del gioco base che toccano gli
     * angoli (le icone degli effetti in alto a destra, l'indicatore del salvataggio e i sottotitoli in basso a destra)
     * stanno sopra la vignetta, perche' NeoForge manda il suo evento dentro il gestore degli strati, con il test di
     * profondita' acceso, e gli strati del gioco base stanno a z piu' alte; su Fabric 1.21.1, dove Fabric API lo manda
     * alla fine di {@code Gui.render}, dopo che il test di profondita' si e' spento, e sulle due 1.20.1 la vignetta
     * copre le icone degli effetti, i sottotitoli e l'indicatore del salvataggio, che con Forge 1.20.1 non si disegna
     * affatto ({@code ForgeGui} non chiama il {@code Gui.render} del gioco base, l'unico che lo disegna). Gli avvisi in
     * alto a destra (i toast) stanno sopra su tutte e quattro le varianti: il gioco base li disegna dopo l'HUD e dopo
     * le schermate ({@code GameRenderer.render}).
     */
    private static void drawVignette(GuiGraphics graphics, int w, int h) {
        List<Rect> corners = HudLayout.vignetteCorners(w, h);
        for (int i = 0; i < corners.size(); i++) {
            VIGNETTE.blit(graphics, VIGNETTE_CORNERS.get(i), corners.get(i).x0(), corners.get(i).y0());
        }
    }

    /** I sei pezzi, ciascuno ritagliato dalla figura dei suoi colori e messo nel suo rettangolo della sagoma. */
    private static void drawSilhouette(GuiGraphics graphics, Rect group, HudModel shown) {
        for (Map.Entry<PieceSlot, HudModel.Paint> piece : shown.silhouette().entrySet()) {
            Rect place = HudLayout.piece(piece.getKey()).offset(group.x0(), group.y0());
            HUD.blit(graphics, HudLayout.silhouettePiece(HudLayout.figure(piece.getValue()), piece.getKey()),
                    place.x0(), place.y0());
        }
    }

    /**
     * I riquadri dei moduli montati (design moduli §8), al bordo destro di un'interfaccia larga {@code w}
     * ({@link HudLayout#modules}): le icone, piene o a meta' ({@link HudModel#moduleAlpha}), poi i bordi
     * ({@link HudModel#moduleBorder}). Un tipo senza oggetto, che monta solo il comando di prova, ha il bordo e nessuna
     * icona. Prima tutte le icone e poi tutti i bordi perche' su NeoForge 1.21.1 il gancio gira con il test di
     * profondita' acceso, e un bordo, quando finisce, lo spegne: le icone dopo passerebbero sopra il punteggio laterale
     * del gioco, che li' sta davanti al nostro HUD, e i bordi sotto.
     */
    private static void drawModules(GuiGraphics graphics, int w, HudModel shown) {
        if (shown.modules().isEmpty()) {
            return;
        }
        List<Rect> boxes = HudLayout.modules(shown.modules().size()).stream().map(box -> box.offset(w, 0)).toList();
        int i = 0;
        try {
            for (Map.Entry<ModuleType, ModuleStatus> module : shown.modules().entrySet()) {
                Rect box = boxes.get(i++);
                Optional<GuiTexture> icon = MODULE_ICONS.computeIfAbsent(module.getKey(), SuitHud::moduleIcon);
                if (icon.isPresent()) {
                    graphics.setColor(1.0F, 1.0F, 1.0F, HudModel.moduleAlpha(module.getValue()));
                    icon.get().blit(graphics, MODULE_ICON, box.x0() + 1, box.y0() + 1);
                }
            }
        } finally {
            graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
        }
        i = 0;
        for (ModuleStatus status : shown.modules().values()) {
            Rect box = boxes.get(i++);
            graphics.renderOutline(box.x0(), box.y0(), box.width(), box.height(), HudModel.moduleBorder(status));
        }
    }

    /** La texture dell'icona di un tipo di modulo; vuota se non ha un oggetto, e quindi nemmeno la sua PNG. */
    private static Optional<GuiTexture> moduleIcon(ModuleType type) {
        return ModItems.module(type).map(item -> new GuiTexture(Ids.of(HudLayout.moduleIcon(type)),
                HudLayout.MODULE_ICON, HudLayout.MODULE_ICON));
    }

    /**
     * Il sottogruppo dell'energia: l'avviso se acceso, la percentuale (dopo il posto dell'avviso, se c'e') o, senza
     * cella, il testo al posto della barra; l'icona della cella e "xN" allineati a destra; la cornice della barra e il
     * riempimento largo {@link HudModel#fillWidth}, nel colore dell'energia.
     */
    private static void drawEnergy(GuiGraphics graphics, Font font, Rect group, HudModel shown) {
        int x = group.x0();
        int y = group.y0();
        int colour = shown.energyColor();
        if (shown.warningOn()) {
            HUD.blit(graphics, HudLayout.warning(colour), x + HudLayout.WARNING.x0(), y + HudLayout.WARNING.y0());
        }
        if (shown.hasCell()) {
            int textX = shown.warningSlot() ? HudLayout.TEXT_X_AFTER_WARNING : HudLayout.TEXT_X;
            graphics.drawString(font, Component.translatable(PERCENT, shown.percent()), x + textX,
                    y + HudLayout.TEXT_Y, colour, true);
        } else {
            graphics.drawString(font, Component.translatable(NO_CELL), x + HudLayout.NO_CELL_X,
                    y + HudLayout.NO_CELL_Y, HudModel.GREY, true);
        }
        Component spare = Component.literal(TIMES + shown.spareCells());
        int spareX = x + HudLayout.spareTextX(font.width(spare));
        HUD.blit(graphics, HudLayout.cellIcon(shown.spareCells()), spareX - 1 - HudLayout.CELL_ICON_W,
                y + HudLayout.TEXT_Y);
        graphics.drawString(font, spare, spareX, y + HudLayout.TEXT_Y, shown.spareColor(), true);
        if (shown.hasCell()) {
            HUD.blit(graphics, HudLayout.BARRA_CORNICE, x + HudLayout.BAR_FRAME.x0(), y + HudLayout.BAR_FRAME.y0());
            if (shown.fillWidth() > 0) {
                HUD.blit(graphics, HudLayout.barFill(colour).left(shown.fillWidth()), x + HudLayout.BAR_FILL.x0(),
                        y + HudLayout.BAR_FILL.y0());
            }
        }
    }

    /** Dimentica lo stato dell'energia, i tick passati in lui e i due ERROR gia' scritti. All'uscita dal mondo. */
    private static void reset() {
        energyBefore = Optional.empty();
        ticksInState = 0;
        updateFailureLogged = false;
        drawFailureLogged = false;
    }
}
