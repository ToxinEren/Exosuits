package com.toxineren.exoframes.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.toxineren.exoframes.client.StationLayout.Rect;
import com.toxineren.exoframes.client.StationTarget.Widget;
import com.toxineren.exoframes.compat.Ids;
import com.toxineren.exoframes.compat.client.CompatContainerScreen;
import com.toxineren.exoframes.compat.client.SuitView;
import com.toxineren.exoframes.content.CellItem;
import com.toxineren.exoframes.content.ModItems;
import com.toxineren.exoframes.content.ModuleItem;
import com.toxineren.exoframes.content.PieceItem;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.module.ModuleType;
import com.toxineren.exoframes.core.station.PaintPlan;
import com.toxineren.exoframes.core.station.PaintRegion;
import com.toxineren.exoframes.core.station.StationAction;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.station.StationMenu;
import com.toxineren.exoframes.station.StationTexts;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalInt;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/**
 * La schermata della stazione di manutenzione (design M4 §5.3 e §5.4), con la disposizione di {@link StationLayout} e
 * la grafica nello stile A della texture {@code textures/gui/station.png} (tools/art/gui.py): lo sfondo con i pannelli,
 * le cornici degli slot del giocatore e il fondo dell'anteprima, poi i disegni dei widget nei loro stati. Mostra la
 * vista del telaio che il menu ha dal server ({@link StationMenu#view}):
 * <ul>
 * <li>il pannello del telaio, con i sei posti dei pezzi, la cella e "Tutti" ({@link StationFramePanel});</li>
 * <li>l'intestazione della scelta e la freccia che la smonta ({@link StationHeader});</li>
 * <li>sotto l'intestazione i widget della riparazione (design M4 §19.4): il riquadro del materiale, con l'icona del
 * materiale e quante unita' ne ha il giocatore, "Ripara" e "Max: N", accesi solo quando il clic puo' fare qualcosa
 * ({@link StationRepairPanel});</li>
 * <li>sotto di loro i widget della vernice (design M4 §21.4): le due regioni, le sedici tinte e il predefinito
 * ({@link StationPaintPanel}); la regione scelta vive nella schermata e parte da Primary a ogni apertura, e al server
 * non va nulla;</li>
 * <li>in fondo al pannello centrale i moduli (design moduli §7.1; {@link StationModulePanel}): la striscia dei posti
 * del pezzo scelto e "Craft", che apre al posto della riparazione e della vernice la pagina dove si costruiscono. Che
 * sia aperta lo sa solo la schermata, che nasce con la pagina chiusa: scegliere un altro pezzo la lascia aperta, la
 * cella e "Tutti" la chiudono, e al server non va nulla;</li>
 * <li>sotto l'anteprima le tre righe dei preset di colori, con cio' che e' salvato, "applica" e "salva" (design M4
 * §21.4, punti 5 e 6; {@link StationPresetPanel});</li>
 * <li>nella riga del titolo, se il telaio custodisce un'armatura, la riga che lo dice (come si ritira lo dice il suo
 * suggerimento: dalla stazione non si ritira);</li>
 * <li>nella riga del titolo, a destra, lo scudo, se il telaio e' rinforzato, e il lucchetto, chiuso o aperto come il
 * telaio e spento se il giocatore non puo' cambiarlo (design §5.11);</li>
 * <li>l'anteprima 3D della tuta del telaio ({@link SuitPreview}, con la vista di {@link StationLayout#suitView}), che
 * trascinando con il tasto sinistro nel ritaglio gira di {@link StationLayout#DEGREES_PER_PIXEL} gradi per pixel, con
 * le due frecce in basso; l'angolo vive nella schermata e parte da 0, di fronte, a ogni apertura, e al server non va
 * nulla. Con il mouse su una tinta, sul predefinito o su "applica" la tuta ha i colori che avrebbe dopo il clic,
 * anche se il giocatore non puo' pagarlo, ma non mentre la si gira (design M4 §21.4, punto 7);</li>
 * <li>l'inventario del giocatore, gli slot del menu, che funzionano come nel gioco base;</li>
 * <li>nella vaschetta della riga dei costi ({@link StationLayout#COST_ROW}) la risposta dell'ultimo pulsante, che
 * arriva con la vista (design M4 §19.3): resta {@link StationLayout#REPLY_TICKS} tick del client da una vista con un
 * numero nuovo, o fino al clic che manda un numero al server. L'orologio ({@link StationLayout.ReplyClock}) nasce con
 * la schermata, dal numero della vista dell'apertura, e {@code init()}, che il gioco richiama a ogni cambio della
 * finestra, non lo tocca: una risposta vecchia non torna. Quando non c'e' una risposta, che cosa costa il clic sotto
 * il mouse, su una tinta, sul predefinito, su "applica", su "Ripara" o su "Tutto": il nome sopra e il costo sotto
 * (design M4 §21.4, punto 8); su "Build" il modulo e che cosa manca (design moduli §7.1).</li>
 * </ul>
 * I clic sui widget (design §5.3 e §5.6): sui posti, su "Tutti", sulla freccia, su "Ripara", su "Tutto", sul
 * lucchetto, sulle tinte, sul predefinito, su "applica" e su "salva" il tasto sinistro manda al server il numero che
 * dicono {@link StationLayout#placeButton} (dal posto, dall'oggetto sul cursore e dalle maiuscole),
 * {@link StationLayout#unmountButton}, {@link StationLayout#repairButton} e {@link StationLayout#repairAllButton} (24 e
 * 25 solo quando possono fare qualcosa: spenti non mandano nulla, design M4 §19.4, scelta 4),
 * {@link StationLayout#lockButton} (26 solo con {@code canToggleLock}) e {@link StationPaintRules#button} (32-48 per il
 * primario, 64-80 per il secondario e 96-98 per applicare un preset, solo se cambiano qualcosa e le tinte bastano;
 * 100-102 per salvarlo, solo se il telaio ha un pezzo e i preset si possono scrivere), e per i moduli
 * {@link StationModuleRules#placeButton} (81-90 per toglierne uno, 103-108 per montare quello del cursore) e
 * {@link StationModuleRules#buildButton} (49-58, solo se i materiali bastano), come i menu del gioco base:
 * prima il menu del client (che predice la scelta), poi il pacchetto dei pulsanti. Il server ricontrolla tutto, e ogni
 * cambio che si vede, salvo la scelta, arriva con la vista: anche il lucchetto, la riparazione, la vernice, i preset e
 * i moduli, che il client non predice. Il clic su una regione accesa, o su "Craft" acceso, cambia solo la schermata. Un
 * tasto premuto su un widget non va al gioco base, e nemmeno il suo trascinamento e il suo rilascio: il gioco base, al
 * rilascio, getterebbe la pila del cursore (fuori dalla schermata) o la poserebbe in uno slot, e in creativa il pezzo
 * appena montato e' ancora sul cursore. Passando il mouse su un posto, sulla freccia, sul riquadro del materiale, su
 * "Ripara", su "Tutto", su "Secondary" spento per le gambe, su "applica", su "salva", su un modulo montato, su cio' che
 * la pagina "Craft" elenca, sulla riga dell'armatura, sul lucchetto, sullo scudo o sull'anteprima compare il
 * suggerimento; come per gli slot del gioco base, non con un oggetto sul cursore. Le tinte e il predefinito non ne
 * hanno: coprirebbe la tuta che cambia colore.
 */
public final class StationScreen extends CompatContainerScreen<StationMenu> {
    /** La texture della schermata, scritta da tools/art/gui.py: i posti dei disegni sono in {@link StationLayout}. */
    static final ResourceLocation TEXTURE_ID = Ids.of("textures/gui/station.png");
    /** Il disegno della texture della schermata, per lei e per i suoi pannelli. */
    static final GuiTexture TEXTURE = new GuiTexture(TEXTURE_ID, StationLayout.TEXTURE_W, StationLayout.TEXTURE_H);

    /** Il modello umanoide a riposo che da' la posa alle ossa della tuta; non si disegna mai. */
    private HumanoidModel<LivingEntity> model;
    /** L'angolo dell'anteprima in gradi, in [0, 360): 0 di fronte. */
    private float angle;
    /** Vero mentre il tasto sinistro, premuto nel ritaglio dell'anteprima, gira la tuta. */
    private boolean rotating;
    /** Dove il tasto sinistro e' stato premuto nel ritaglio (ascissa dell'interfaccia), e l'angolo di allora. */
    private double rotationStartX;
    private float rotationStartAngle;
    /**
     * I tasti del mouse premuti su un widget e non ancora lasciati, un bit per tasto ({@link #bit}): il trascinamento e
     * il rilascio di ciascuno non vanno al gioco base, anche se nel frattempo un altro tasto e' stato premuto altrove.
     */
    private int widgetButtons;
    /** Il bersaglio su cui e' tenuto il tasto sinistro, che lo mostra premuto; null altrimenti. */
    private StationTarget leftPressed;
    /**
     * Il bersaglio sotto il mouse, uno per fotogramma ({@link #renderBg}): il widget che si accende, il colore in
     * prova, la riga dei costi e il suggerimento della vernice e dei preset guardano lui. Null fuori dai widget e
     * mentre si gira la tuta: il mouse puo' passare sulla tavolozza, e la tuta cambierebbe colore a ogni tinta.
     */
    private StationTarget hover;
    /**
     * La regione dell'ultimo clic sui suoi due pulsanti (design M4 §21.4, punto 1): Primary all'apertura, poi la stessa
     * finche' la schermata e' aperta, anche quando il gioco richiama {@link #init()}. Quella che si usa, se la scelta
     * del telaio non ce l'ha, la dice {@link StationPaintRules#region}.
     */
    private PaintRegion chosenRegion = PaintRegion.PRIMARY;
    /**
     * Vero dopo il clic che apre la pagina "Craft" (design moduli §7.1), finche' un altro non la chiude o si sceglie la
     * cella o "Tutti"; anche quando il gioco richiama {@link #init()}. Se si vede lo dice
     * {@link StationModuleRules#pageOpen}: per un pezzo senza nulla da costruire ci sono la riparazione e la vernice.
     */
    private boolean craftOpen;
    /** Le regole dei moduli, con il listino della stazione aperta, che non cambia. */
    private final StationModuleRules moduleRules;

    /**
     * Per quanto si mostra la risposta della stazione: nasce con la schermata e non si rifa' in {@link #init()} (design
     * M4 §19.3).
     */
    private final StationLayout.ReplyClock replyClock;
    /** La vista che la schermata mostra: quando il menu ne ha una nuova si rifanno la tuta e le icone. */
    private StationView shown;
    /** La tuta dell'anteprima, dalla vista mostrata. */
    private SuitView suit;
    private StationFramePanel framePanel;
    private StationHeader header;
    private StationRepairPanel repairPanel;
    private StationPaintPanel paintPanel;
    private StationPresetPanel presetPanel;
    private StationModulePanel modulePanel;

    public StationScreen(StationMenu menu, Inventory inventory, Component title) {
        super(menu, inventory, title);
        this.imageWidth = StationLayout.WIDTH;
        this.imageHeight = StationLayout.HEIGHT;
        this.titleLabelX = StationLayout.TITLE.x0();
        this.titleLabelY = StationLayout.TITLE.y0();
        this.inventoryLabelX = StationLayout.INVENTORY_LABEL.x0();
        this.inventoryLabelY = StationLayout.INVENTORY_LABEL.y0();
        this.replyClock = new StationLayout.ReplyClock(replySerial(menu.view()));
        this.moduleRules = new StationModuleRules(menu.offers(), type -> ModItems.module(type).isPresent());
    }

    @Override
    protected void init() {
        super.init();
        model = new HumanoidModel<>(minecraft.getEntityModels().bakeLayer(ModelLayers.PLAYER));
        // I modelli nascono "giovani": GeckoLib copia il segno e rimpicciolirebbe la tuta come quella di un cucciolo.
        model.young = false;
        framePanel = new StationFramePanel(font);
        header = new StationHeader(font, framePanel);
        repairPanel = new StationRepairPanel(font);
        paintPanel = new StationPaintPanel(font);
        presetPanel = new StationPresetPanel(font);
        modulePanel = new StationModulePanel(font, moduleRules);
        shown = null;
        // l'orologio della risposta, la regione scelta e la pagina aperta restano come sono: init() torna a ogni cambio
        // della finestra (design M4 §19.3 e §21.4, punto 1; design moduli §7.1)
    }

    /**
     * Un tick del client a schermata aperta: l'orologio della risposta vede il numero della risposta della vista del
     * menu (0 senza) e perde un tick (design M4 §19.3).
     */
    @Override
    protected void containerTick() {
        super.containerTick();
        replyClock.see(replySerial(menu.view()));
        replyClock.tick();
    }

    /**
     * Lo sfondo della texture (la schermata con i pannelli, le cornici degli slot dell'inventario e il fondo
     * dell'anteprima), poi il pannello del telaio, l'intestazione della scelta con la freccia, i widget della
     * riparazione e quelli della vernice, o la pagina "Craft" aperta, che copre anche la condizione e la barra
     * dell'intestazione, la striscia dei moduli e le righe dei preset, nella riga del titolo lo scudo e il lucchetto, e
     * l'anteprima con le frecce. E' il primo disegno di ogni fotogramma, quindi qui si prende il bersaglio sotto il
     * mouse ({@link #hover}). La fusione accesa per i disegni si spegne in un {@code finally}.
     */
    @Override
    protected void renderBg(GuiGraphics graphics, float delta, int mouseX, int mouseY) {
        StationView view = refresh();
        boolean page = moduleRules.pageOpen(view, craftOpen);
        hover = rotating ? null : StationTarget.at(mouseX - leftPos, mouseY - topPos, page).orElse(null);
        try {
            TEXTURE.blit(graphics, StationLayout.FONDO, leftPos, topPos);
            framePanel.draw(graphics, leftPos, topPos, view, pressed(Widget.ALL), hovered(Widget.ALL));
            header.draw(graphics, leftPos, topPos, view, pressed(Widget.UNMOUNT), hovered(Widget.UNMOUNT));
            if (page) {
                modulePanel.drawPage(graphics, leftPos, topPos, view, leftPressed, hover);
            } else {
                repairPanel.draw(graphics, leftPos, topPos, view, pressed(Widget.REPAIR), hovered(Widget.REPAIR),
                        pressed(Widget.REPAIR_ALL), hovered(Widget.REPAIR_ALL));
                paintPanel.draw(graphics, leftPos, topPos, view, chosenRegion, leftPressed, hover);
            }
            modulePanel.drawStrip(graphics, leftPos, topPos, view, page, leftPressed, hover);
            presetPanel.draw(graphics, leftPos, topPos, view, chosenRegion, leftPressed, hover);
            drawShieldAndLock(graphics, view);
            drawPreview(graphics, previewSuit(view));
        } finally {
            GuiTexture.endBlend();
        }
    }

    /**
     * Lo scudo, solo con il telaio rinforzato, e il lucchetto, chiuso per il telaio bloccato e aperto per quello
     * sbloccato, spento se il giocatore non puo' cambiarlo. Tutto dalla vista: il lucchetto cambia solo quando arriva
     * quella del server.
     */
    private void drawShieldAndLock(GuiGraphics graphics, StationView view) {
        if (view.reinforced()) {
            TEXTURE.blit(graphics, StationLayout.RINFORZATO, leftPos + StationLayout.SHIELD.x0(),
                    topPos + StationLayout.SHIELD.y0());
        }
        StationLayout.ButtonState state = StationLayout.buttonState(view.canToggleLock(), pressed(Widget.LOCK),
                hovered(Widget.LOCK));
        TEXTURE.blit(graphics, StationLayout.lockSprite(!view.unlocked(), state), leftPos + StationLayout.LOCK.x0(),
                topPos + StationLayout.LOCK.y0());
    }

    /**
     * Il titolo e l'etichetta dell'inventario, nel colore del testo (il grigio del gioco base non si legge qui); se il
     * telaio custodisce un'armatura, la riga che lo dice; nella vaschetta della riga dei costi la risposta della
     * stazione, finche' l'orologio la mostra ({@link #drawReply}), e altrimenti che cosa costa il clic sotto il mouse
     * ({@link #drawCostRow}).
     */
    @Override
    protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
        graphics.drawString(font, title, titleLabelX, titleLabelY, StationLayout.TEXT, false);
        graphics.drawString(font, playerInventoryTitle, inventoryLabelX, inventoryLabelY, StationLayout.TEXT, false);
        StationView view = menu.view();
        if (view.hasStowed()) {
            graphics.drawString(font, Component.translatable(StationTexts.HOLDS_ARMOR), StationLayout.STOWED.x0(),
                    StationLayout.STOWED.y0(), StationLayout.TEXT, false);
        }
        if (replyClock.showing()) {
            view.reply().ifPresent(reply -> drawReply(graphics, reply));
        } else if (hover != null) {
            drawCostRow(graphics, view, hover);
        }
    }

    /**
     * La risposta della stazione nella vaschetta della riga dei costi (design M4 §19.3), tradotta ({@link #text}), nel
     * colore del testo ({@link #drawSentence}).
     */
    private void drawReply(GuiGraphics graphics, StationView.Reply reply) {
        drawSentence(graphics, text(reply.key(), reply.args()), StationLayout.TEXT);
    }

    /**
     * Una frase nella vaschetta della riga dei costi, in una riga con la cima a {@link StationLayout#REPLY_TOP_ONE} o
     * in due da {@link StationLayout#REPLY_TOP_TWO} ({@link StationLayout#replyLines}), senza ombra, come le altre
     * scritte della schermata.
     */
    private void drawSentence(GuiGraphics graphics, Component sentence, int colour) {
        List<String> lines = StationLayout.replyLines(sentence.getString(), font::width);
        int y = lines.size() == 1 ? StationLayout.REPLY_TOP_ONE : StationLayout.REPLY_TOP_TWO;
        for (String line : lines) {
            graphics.drawString(font, line, StationLayout.REPLY_X, y, colour, false);
            y += StationLayout.REPLY_LINE_STEP;
        }
    }

    /**
     * La riga dei costi del bersaglio sotto il mouse (design M4 §21.4, punto 8), nella stessa vaschetta: sopra il nome
     * di cio' che si usa, sotto che cosa costa il clic. Per una tinta, per il predefinito e per "applica" le dice
     * {@link StationPaintRules#costLines}; per "Ripara" e "Tutto" il nome e' quello del materiale e il costo quello di
     * {@link StationPaintRules#repairCost}; quella di "Build" la fa {@link #drawBuildCost}. Nulla per gli altri widget
     * e quando quelle regole non danno righe. C'e' anche con un oggetto sul cursore.
     */
    private void drawCostRow(GuiGraphics graphics, StationView view, StationTarget target) {
        List<StationPaintRules.Line> lines = StationPaintRules.costLines(view, chosenRegion, target);
        if (!lines.isEmpty()) {
            StationPaintRules.Line name = lines.get(0);
            drawCost(graphics, text(name.key(), name.args()), lines.get(1));
        }
        StationPaintRules.repairCost(view, target)
                .ifPresent(cost -> drawCost(graphics, repairPanel.materialName(), cost));
        if (target.widget() == Widget.BUILD) {
            moduleRules.row(view, target.index()).ifPresent(type -> drawBuildCost(graphics, view, type));
        }
    }

    /**
     * La riga dei costi di "Build" (design moduli §7.1): il nome del modulo e sotto, in rosso, il primo materiale che
     * manca, con la frase della risposta del server, o che costruirlo e' gratis. Se c'e' tutto basta il nome: quanto
     * costa lo dice la riga della pagina. Una frase che non sta in una riga le prende tutte e due, da sola.
     */
    private void drawBuildCost(GuiGraphics graphics, StationView view, ModuleType type) {
        Optional<Component> missing = moduleRules.missing(view, type).map(modulePanel::missing);
        if (missing.isPresent() && !StationLayout.fitsCostLine(missing.get().getString(), font::width)) {
            drawSentence(graphics, missing.get(), StationLayout.TEXT_MISSING);
            return;
        }
        drawCostLine(graphics, ModuleItem.nameOf(type), StationLayout.COST_TOP_NAME, StationLayout.TEXT);
        missing.ifPresent(cost -> drawCostLine(graphics, cost, StationLayout.COST_TOP_COST,
                StationLayout.TEXT_MISSING));
        moduleRules.freeKey(view, type).ifPresent(key -> drawCostLine(graphics, Component.translatable(key),
                StationLayout.COST_TOP_COST, StationLayout.TEXT_DIM));
    }

    /**
     * Le due righe dei costi: il nome nel colore del testo e il costo spento, o in rosso se manca qualcosa per pagarlo.
     * Una riga troppo lunga perde la fine ({@link StationLayout#fitLine}).
     */
    private void drawCost(GuiGraphics graphics, Component name, StationPaintRules.Line cost) {
        drawCostLine(graphics, name, StationLayout.COST_TOP_NAME, StationLayout.TEXT);
        drawCostLine(graphics, text(cost.key(), cost.args()), StationLayout.COST_TOP_COST,
                cost.missing() ? StationLayout.TEXT_MISSING : StationLayout.TEXT_DIM);
    }

    private void drawCostLine(GuiGraphics graphics, Component line, int y, int colour) {
        graphics.drawString(font, StationLayout.fitLine(line.getString(), StationLayout.COST_WIDTH, font::width),
                StationLayout.COST_X, y, colour, false);
    }

    /**
     * Il testo di una chiave con i suoi argomenti, uno da tradurre con la sua traduzione e uno semplice com'e': di una
     * risposta della stazione, di una riga dei costi o di un suggerimento della vernice o dei preset.
     */
    static MutableComponent text(String key, List<StationView.ReplyArg> args) {
        return Component.translatable(key, args.stream()
                .map(arg -> arg.translatable() ? Component.translatable(arg.text()) : Component.literal(arg.text()))
                .toArray());
    }

    /** Il numero della risposta della vista, 0 senza risposta. */
    private static int replySerial(StationView view) {
        return view.reply().map(StationView.Reply::serial).orElse(0);
    }

    /**
     * Il suggerimento del widget sotto il mouse, con il cursore vuoto: dove lo mette il gioco, o piu' in alto quanto
     * basta perche' la riga dei costi si legga ({@link StationLayout#tooltipY}).
     */
    @Override
    protected void renderContent(GuiGraphics graphics, int mouseX, int mouseY) {
        if (!menu.getCarried().isEmpty()) {
            return;
        }
        List<Component> lines = tooltip(refresh(), mouseX - leftPos, mouseY - topPos);
        if (!lines.isEmpty()) {
            int y = topPos + StationLayout.tooltipY(mouseY - topPos, lines.size());
            graphics.renderComponentTooltip(font, lines, mouseX, y);
        }
    }

    /**
     * Un tasto premuto su un widget ({@link StationTarget}), anche spento, resta della schermata fino al suo rilascio
     * e non va al gioco base; se e' il sinistro, manda il numero del widget o, su una regione, la sceglie, e su "Craft"
     * apre o chiude la sua pagina, quando il clic fa qualcosa ({@link #act}). Il tasto sinistro nel ritaglio
     * dell'anteprima comincia a girare la tuta. Il resto va al gioco base. Ogni tasto si ricorda per conto suo: una
     * pressione fuori dai widget dimentica solo una pressione dello stesso tasto (se il suo rilascio si e' perso, non
     * ruba quello di una pressione andata al gioco base), mentre il rilascio di un tasto tenuto su un widget resta
     * della schermata anche se nel frattempo un altro tasto e' andato al gioco base. Una pressione sinistra smette di
     * girare la tuta.
     */
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        double x = mouseX - leftPos;
        double y = mouseY - topPos;
        if (button == InputConstants.MOUSE_BUTTON_LEFT) {
            rotating = false;
            leftPressed = null;
        }
        Optional<StationTarget> target = StationTarget.at(x, y, moduleRules.pageOpen(menu.view(), craftOpen));
        if (target.isPresent()) {
            widgetButtons |= bit(button);
            if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                leftPressed = target.get();
                act(leftPressed);
            }
            return true;
        }
        widgetButtons &= ~bit(button);
        if (button == InputConstants.MOUSE_BUTTON_LEFT && StationLayout.PREVIEW_CLIP.contains(x, y)) {
            rotating = true;
            rotationStartX = mouseX;
            rotationStartAngle = angle;
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    /**
     * Il trascinamento del tasto premuto su un widget resta della schermata; trascinando con il tasto sinistro premuto
     * nel ritaglio la tuta gira; ogni altro trascinamento va al gioco base, che lo usa per distribuire gli oggetti del
     * cursore negli slot. L'angolo segue la distanza orizzontale dal punto in cui il tasto e' stato premuto, non la
     * somma degli spostamenti {@code dragX}: su 1.21.1 il gioco manda un trascinamento per fotogramma con gli
     * spostamenti accumulati, e il primo comprende anche il movimento fatto prima della pressione nello stesso
     * fotogramma (a pochi fotogrammi al secondo la tuta saltava di centinaia di gradi).
     */
    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if ((widgetButtons & bit(button)) != 0) {
            return true;
        }
        if (button == InputConstants.MOUSE_BUTTON_LEFT && rotating) {
            angle = StationLayout.rotate(rotationStartAngle, mouseX - rotationStartX);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    /**
     * Il rilascio del tasto premuto su un widget, o del tasto sinistro che chiude una rotazione, non va al gioco base:
     * nel gioco base e' il rilascio a posare l'oggetto del cursore, quindi lascerebbe cadere la pila (rilascio fuori
     * dalla schermata) o la poserebbe nello slot sotto il mouse. La pressione non era andata al gioco base
     * ({@link #mouseClicked}), che non ha nulla in sospeso da chiudere. Ogni altro rilascio va al gioco base.
     */
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if ((widgetButtons & bit(button)) != 0) {
            widgetButtons &= ~bit(button);
            if (button == InputConstants.MOUSE_BUTTON_LEFT) {
                leftPressed = null;
            }
            return true;
        }
        if (button == InputConstants.MOUSE_BUTTON_LEFT && rotating) {
            rotating = false;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    /** Vero mentre il tasto sinistro, premuto su un widget di quel tipo, e' tenuto. */
    private boolean pressed(Widget widget) {
        return leftPressed != null && leftPressed.widget() == widget;
    }

    /** Vero con il mouse su un widget di quel tipo ({@link #hover}). */
    private boolean hovered(Widget widget) {
        return hover != null && hover.widget() == widget;
    }

    /** Il bit del tasto del mouse in {@link #widgetButtons}; nessuno per un numero che non e' fra 0 e 31. */
    private static int bit(int button) {
        return button >= 0 && button < Integer.SIZE ? 1 << button : 0;
    }

    /**
     * Il clic sinistro sul bersaglio: il numero che dice la tabella dei clic, dalla vista del menu, o nulla. Su un
     * posto contano l'oggetto sul cursore ({@link #cursor}) e le maiuscole; "Tutti" sceglie tutti i pezzi; la freccia
     * smonta la scelta, se ha qualcosa da smontare; "Ripara" e "Tutto" riparano la scelta se possono fare qualcosa, e
     * spenti non mandano nulla (design M4 §19.4, scelta 4); il lucchetto blocca o sblocca il telaio se la vista dice
     * che il giocatore puo' ({@code canToggleLock}); una tinta e il predefinito dipingono la scelta nella regione che
     * si usa e "applica" da' ai pezzi i colori del suo preset, se cambiano qualcosa e le tinte bastano; "salva" mette
     * nel suo preset i colori dei pezzi, se ce ne sono ({@link StationPaintRules#button}); un posto della striscia
     * monta il modulo del cursore o toglie quello che ha, e "Build" costruisce quello della sua riga, se i materiali
     * bastano ({@link StationModuleRules}). Il clic su una regione accesa cambia solo la schermata, e al server non va
     * nulla (design M4 §21.4, punto 1); lo stesso quello su "Craft" acceso, che apre o chiude la sua pagina, e
     * scegliere la cella o tutti i pezzi la chiude (design moduli §7.1). Il client non cambia ne' il lucchetto ne' i
     * pezzi ne' i loro colori ne' i preset ne' i moduli: li cambia la vista che manda il server.
     */
    private void act(StationTarget target) {
        StationView view = menu.view();
        int index = target.index();
        OptionalInt number = switch (target.widget()) {
            case PLACE -> StationLayout.placeButton(index, cursor(index), Screen.hasShiftDown(),
                    StationLayout.mounted(view, index));
            case ALL -> OptionalInt.of(StationAction.button(StationAction.Kind.SELECT_ALL, 0));
            case UNMOUNT -> StationLayout.unmountButton(view);
            case REPAIR -> StationLayout.repairButton(view);
            case REPAIR_ALL -> StationLayout.repairAllButton(view);
            case LOCK -> StationLayout.lockButton(view);
            case REGION -> {
                PaintRegion region = PaintRegion.values()[index];
                if (StationPaintRules.regionOn(view, region)) {
                    chosenRegion = region;
                }
                yield OptionalInt.empty();
            }
            case DYE, TIER_COLOUR, APPLY, SAVE -> StationPaintRules.button(view, chosenRegion, target);
            case MODULE -> StationModuleRules.placeButton(view, index, cursor(view.selection()));
            case CRAFT -> {
                craftOpen = moduleRules.craftClicked(view, craftOpen);
                yield OptionalInt.empty();
            }
            case BUILD -> moduleRules.buildButton(view, index);
        };
        number.ifPresent(this::send);
        // la scelta nuova, che il menu del client ha gia' predetto
        craftOpen &= StationModuleRules.keepsPage(menu.view());
    }

    /**
     * Manda il numero come i menu del gioco base: il menu del client prima (che riconosce il numero e predice la
     * scelta), poi il pacchetto dei pulsanti al server. Un numero mandato toglie subito la risposta mostrata (design M4
     * §19.3).
     */
    private void send(int number) {
        if (minecraft.player != null && minecraft.gameMode != null && menu.clickMenuButton(minecraft.player, number)) {
            minecraft.gameMode.handleInventoryButtonClick(menu.containerId, number);
            replyClock.clear();
        }
    }

    /**
     * Che cosa c'e' sul cursore per il posto dato, o per la scelta: niente, un modulo, un pezzo che si monta in quello
     * slot, una cella, o altro (un pezzo e' altro per il posto della cella, e con tutti i pezzi scelti).
     */
    private StationLayout.Cursor cursor(int place) {
        ItemStack carried = menu.getCarried();
        if (carried.isEmpty()) {
            return StationLayout.Cursor.EMPTY;
        }
        if (carried.getItem() instanceof ModuleItem) {
            return StationLayout.Cursor.MODULE;
        }
        if (place < StationLayout.CELL_PLACE && carried.getItem() instanceof PieceItem piece
                && piece.kind().slots().contains(PieceSlot.values()[place])) {
            return StationLayout.Cursor.FITTING_PIECE;
        }
        return carried.getItem() instanceof CellItem ? StationLayout.Cursor.CELL : StationLayout.Cursor.OTHER;
    }

    /**
     * La vista del menu, con la tuta dell'anteprima, le icone dei pezzi e quella del materiale rifatte se e' cambiata
     * dall'ultima volta.
     */
    private StationView refresh() {
        StationView view = menu.view();
        if (view != shown) {
            shown = view;
            suit = StationLayout.suitView(view);
            framePanel.update(view);
            repairPanel.update(view);
        }
        return view;
    }

    /**
     * La tuta dell'anteprima: quella del telaio, o con il mouse su una tinta, sul predefinito o su "applica" la stessa
     * con i colori che avrebbe dopo il clic (design M4 §21.4, punto 7), se ne cambia qualcuno. Si rifa' a ogni
     * fotogramma sulla vista mostrata, quindi non c'e' nulla da disfare; c'e' anche se il giocatore non puo' pagare e
     * con un oggetto sul cursore.
     */
    private SuitView previewSuit(StationView view) {
        if (hover == null) {
            return suit;
        }
        PaintPlan plan = StationPaintRules.plan(view, chosenRegion, hover);
        return plan.after().isEmpty() ? suit : StationPaintRules.trial(suit, view, plan);
    }

    /**
     * L'anteprima: la tuta data ({@link #previewSuit}) all'angolo trascinato sul fondo dello sfondo, poi in basso nel
     * ritaglio le frecce che dicono che si gira. {@link SuitPreview#drawInGui} rimette pila delle pose, ritaglio e luce
     * anche se qualcosa lancia.
     */
    private void drawPreview(GuiGraphics graphics, SuitView previewed) {
        Rect clip = StationLayout.PREVIEW_CLIP;
        SuitPreview.drawInGui(graphics, leftPos + clip.x0(), topPos + clip.y0(), leftPos + clip.x1(),
                topPos + clip.y1(), angle, previewed, minecraft.player, model);
        TEXTURE.blit(graphics, StationLayout.FRECCIA_SINISTRA, leftPos + StationLayout.ARROW_LEFT.x0(),
                topPos + StationLayout.ARROW_LEFT.y0());
        TEXTURE.blit(graphics, StationLayout.FRECCIA_DESTRA, leftPos + StationLayout.ARROW_RIGHT.x0(),
                topPos + StationLayout.ARROW_RIGHT.y0());
    }

    /**
     * Le righe del suggerimento nel punto (x, y), relativo all'angolo della schermata; vuote fuori dai widget. I widget
     * della riparazione hanno le righe di {@link StationRepairPanel#tooltip}, ma non sotto la pagina "Craft" aperta,
     * quelli della vernice quelle di {@link StationPaintPanel#tooltip}, i moduli quelle di
     * {@link StationModulePanel#tooltip} e i preset quelle di {@link StationPresetPanel#tooltip}; il lucchetto quelle
     * di {@link StationLayout#lockTooltipKeys}, la prima nel colore del testo e le altre in grigio; lo scudo, se c'e',
     * dice che il telaio e' rinforzato.
     */
    private List<Component> tooltip(StationView view, double x, double y) {
        boolean page = moduleRules.pageOpen(view, craftOpen);
        List<Component> lines = new ArrayList<>(framePanel.tooltip(view, x, y));
        lines.addAll(header.tooltip(x, y));
        if (!page) {
            lines.addAll(repairPanel.tooltip(view, x, y));
        }
        lines.addAll(paintPanel.tooltip(view, chosenRegion, hover));
        lines.addAll(modulePanel.tooltip(view, page, x, y));
        lines.addAll(presetPanel.tooltip(view, chosenRegion, hover));
        if (view.hasStowed() && StationLayout.STOWED.contains(x, y)) {
            lines.add(Component.translatable(StationTexts.HOLDS_ARMOR_HOW));
        }
        if (StationLayout.LOCK.contains(x, y)) {
            List<String> keys = StationLayout.lockTooltipKeys(view);
            lines.add(Component.translatable(keys.get(0)));
            for (String key : keys.subList(1, keys.size())) {
                lines.add(Component.translatable(key).withStyle(ChatFormatting.GRAY));
            }
        }
        if (view.reinforced() && StationLayout.SHIELD.contains(x, y)) {
            lines.add(Component.translatable(StationTexts.REINFORCED));
        }
        if (!rotating && StationLayout.PREVIEW_CLIP.contains(x, y)) {
            lines.add(Component.translatable(StationTexts.ROTATE));
        }
        return lines;
    }
}
