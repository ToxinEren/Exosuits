package com.toxineren.exoframes.client;

import com.toxineren.exoframes.compat.client.SuitView;
import com.toxineren.exoframes.core.armor.Appearance;
import com.toxineren.exoframes.core.armor.PieceCondition;
import com.toxineren.exoframes.core.armor.PieceSlot;
import com.toxineren.exoframes.core.armor.Tier;
import com.toxineren.exoframes.core.module.MountedModule;
import com.toxineren.exoframes.core.station.DyePalette;
import com.toxineren.exoframes.core.station.PaintRegion;
import com.toxineren.exoframes.core.station.RepairRule;
import com.toxineren.exoframes.core.station.StationAction;
import com.toxineren.exoframes.core.station.StationAction.Kind;
import com.toxineren.exoframes.core.station.StationView;
import com.toxineren.exoframes.station.StationTexts;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.ToIntFunction;

/**
 * La disposizione della schermata della stazione (design §5.3), in Java puro, senza classi di Minecraft: i rettangoli
 * dei widget, i colori dei testi, il colore di una condizione, il giro dell'anteprima e la vista della tuta dalla vista
 * del telaio; le regole dei clic sui posti del pannello del telaio, sulla freccia per smontare e sul lucchetto, che
 * dicono quale numero mandare al server (design §5.3 e §5.6), lo stato di un pulsante, che sceglie il suo disegno, le
 * righe del suggerimento del lucchetto e se i numeri della durata stanno accanto alla condizione; i widget della
 * riparazione (design M4 §19.4): lo stato del riquadro del materiale, i numeri di "Ripara" e di "Tutto", che mandano
 * qualcosa solo quando possono fare qualcosa, la ragione per cui sono spenti, i loro piani e le etichette con il
 * tetto, tutto dalla vista con le regole di {@link RepairRule}, le stesse del server; la risposta della stazione
 * nella riga dei costi, le sue righe e i suoi tick (design M4 §19.3: {@link #replyLines}, {@link ReplyClock}); i
 * posti della vernice e dei preset (design M4 §21.4), cioe' le due regioni, le sedici tinte e il predefinito con le
 * loro zone del mouse, le righe dei preset e le due dei costi ({@link #fitLine}): che cosa fa la vernice lo dice
 * {@link StationPaintRules}; i posti dei moduli (design moduli §7.1), cioe' la striscia in fondo al pannello centrale,
 * "Craft" e la pagina che apre: che cosa fanno lo dice {@link StationModuleRules}; che cosa c'e' sotto il puntatore,
 * in tutta la schermata, lo dice {@link StationTarget}; poi i disegni della schermata nella loro texture (parte 4d,
 * stile A: {@code textures/gui/station.png}, scritta da tools/art/gui.py), con i nomi della mappa del generatore, anche
 * quelli dei widget delle parti 4a-2 e 4b, e quale disegno va con una condizione o con lo stato di un pulsante. I
 * rettangoli sono in pixel dell'interfaccia, relativi all'angolo in alto a sinistra della schermata, con il bordo
 * destro e quello in basso esclusi; ogni disegno ha la grandezza del rettangolo che riempie. Lo sfondo e' opaco (il
 * mondo dietro la schermata non deve trasparire), i bordi dei posti e i riempimenti della barra hanno i colori esatti
 * della legenda, e nessun texel e' magenta per tools/client/arm_measure.sh (il magenta, nella schermata, e' solo quello
 * della tuta nell'anteprima): lo controlla StationLayoutTest sulla PNG del mod, insieme ai colori dei testi.
 */
final class StationLayout {
    /** Larghezza della schermata. */
    static final int WIDTH = 316;
    /** Altezza della schermata. */
    static final int HEIGHT = 232;

    /** Il titolo, con l'etichetta in alto a sinistra. */
    static final Rect TITLE = new Rect(8, 6, 140, 15);
    /** Il pannello del telaio, a sinistra: i sei posti dei pezzi e la cella. */
    static final Rect FRAME_PANEL = new Rect(7, 17, 73, 135);
    /**
     * I posti dei pezzi nel pannello del telaio, in forma di corpo visto di fronte come l'anteprima all'inizio (il
     * braccio destro a sinistra): ciascuno e' uno slot di 18x18 dentro un bordo di 1 pixel.
     */
    static final Map<PieceSlot, Rect> PIECE_SLOTS = pieceSlots();
    /** Il posto della cella, sotto i pezzi. */
    static final Rect CELL = new Rect(19, 101, 39, 121);
    /** Il pannello centrale, con l'intestazione della scelta. */
    static final Rect PIECE_PANEL = new Rect(77, 17, 211, 135);
    /** Il nome della scelta: il pezzo, la cella o tutti i pezzi. */
    static final Rect NAME = new Rect(81, 22, 191, 31);
    /** La condizione del pezzo scelto, nel suo colore. */
    static final Rect CONDITION = new Rect(81, 34, 150, 43);
    /** La durata e la durata massima del pezzo scelto, allineate a destra. */
    static final Rect DURABILITY_NUMBERS = new Rect(152, 34, 207, 43);
    /** La barra della durata del pezzo scelto (o della carica della cella). */
    static final Rect DURABILITY_BAR = new Rect(81, 44, 207, 49);
    /**
     * Il riquadro del materiale, sotto la barra, a forma di slot: l'icona del materiale che ripara la scelta e quante
     * unita' ne ha il giocatore, senza nessun oggetto dentro (design §5.3 e M4 §19.4). Non prende il clic.
     */
    static final Rect MATERIAL = new Rect(81, 52, 99, 70);
    /** Il pulsante "Ripara", accanto al riquadro: un'unita' di materiale alla scelta (design §5.3 e §5.8). */
    static final Rect REPAIR = new Rect(102, 53, 146, 69);
    /**
     * Il pulsante "Max: N", accanto a "Ripara": ripara la scelta fin dove si arriva, e N sono le unita' che costa
     * (design §5.3 e §5.8).
     */
    static final Rect REPAIR_ALL = new Rect(148, 53, 207, 69);
    /** Il pulsante "Primary", sotto il materiale: le tinte dipingono il primario (design M4 §21.4, punto 1). */
    static final Rect REGION_PRIMARY = new Rect(81, 73, 143, 85);
    /** Il pulsante "Secondary", accanto a "Primary": le tinte dipingono il secondario. */
    static final Rect REGION_SECONDARY = new Rect(145, 73, 207, 85);
    /**
     * Il predefinito, a destra delle sedici tinte ({@link #dye}) nella stessa vaschetta: mostra i due colori del
     * livello, e riporta la scelta a quelli (design M4 §21.4, punto 3).
     */
    static final Rect TIER_COLOUR = new Rect(193, 88, 207, 110);
    /** La zona del mouse del predefinito, un pixel in piu' per lato: tocca quelle delle tinte ({@link #dyeZone}). */
    static final Rect TIER_COLOUR_ZONE = TIER_COLOUR.grow(1);
    /** I posti della striscia dei moduli ({@link #moduleSlot}), al piu' (design moduli §7.1). */
    static final int MODULE_SLOTS = 5;
    /**
     * Il pulsante "Craft", in fondo al pannello centrale accanto alla striscia dei moduli: apre e chiude la pagina dove
     * si costruisce, {@link #CRAFT_PAGE} (design moduli §7.1).
     */
    static final Rect CRAFT = new Rect(175, 114, 205, 130);
    /**
     * La pagina che "Craft" apre (design moduli §7.1): copre la condizione, la barra della durata, la riparazione e la
     * vernice, con cio' che lo sfondo cuoce attorno alla barra e alle tinte. Il nome, la freccia che smonta, la
     * striscia e "Craft" restano.
     */
    static final Rect CRAFT_PAGE = new Rect(79, 33, 209, 112);
    /** Le righe della pagina "Craft": {@link #craftIcon}, {@link #craftMaterial} e {@link #craftBuild}. */
    static final int CRAFT_ROWS = 4;
    /** Il pannello dell'anteprima 3D della tuta. */
    static final Rect PREVIEW_PANEL = new Rect(215, 17, 309, 135);
    /** Il ritaglio dell'anteprima, dentro il suo pannello: la tuta non ne esce, e trascinarci dentro la gira. */
    static final Rect PREVIEW_CLIP = new Rect(216, 18, 308, 134);
    /** L'etichetta dell'inventario del giocatore. */
    static final Rect INVENTORY_LABEL = new Rect(8, 139, 80, 148);
    /** Le tre file dell'inventario principale del giocatore, cornici degli slot comprese. */
    static final Rect INVENTORY = new Rect(7, 149, 169, 203);
    /** La barra degli oggetti del giocatore, cornici degli slot comprese. */
    static final Rect HOTBAR = new Rect(7, 207, 169, 225);
    /** Il pannello dei preset, sotto l'anteprima: le loro tre righe e, in fondo, la riga dei costi. */
    static final Rect PRESETS_PANEL = new Rect(175, 138, 309, 225);
    /** L'etichetta dei preset, sopra le loro tre righe ({@link #presetNumber} e gli altri; design M4 §21.4). */
    static final Rect PRESETS_LABEL = new Rect(177, 140, 240, 149);
    /**
     * La riga dell'armatura custodita, nella riga del titolo, sulla sua piastra: "Custodisce un'armatura", solo se il
     * telaio ne custodisce una (design §5.7); come si ritira lo dice il suo suggerimento. E' testo del codice: la
     * texture non ha un disegno per lei.
     */
    static final Rect STOWED = new Rect(144, 6, 274, 15);
    /** Il pulsante "Tutti", sotto i posti: sceglie tutti i pezzi montati (design §5.3). */
    static final Rect ALL_BUTTON = new Rect(41, 103, 71, 119);
    /** La freccia accanto al nome della scelta: smonta il pezzo scelto, o la cella, nell'inventario (design §5.3). */
    static final Rect UNMOUNT = new Rect(195, 20, 207, 32);
    /**
     * Lo scudo di bronzo nella riga del titolo, accanto al lucchetto: c'e' solo se il telaio e' rinforzato (design
     * §5.3 e §5.11), con il suggerimento che lo dice. Non prende il clic.
     */
    static final Rect SHIELD = new Rect(276, 3, 290, 15);
    /**
     * Il lucchetto nella riga del titolo, chiuso o aperto come il telaio: blocca o sblocca il telaio per gli altri
     * (design §5.3 e §5.11), ed e' spento se il giocatore non puo'.
     */
    static final Rect LOCK = new Rect(292, 3, 308, 15);
    /**
     * La freccia a sinistra in fondo all'anteprima, a 3 pixel dai bordi del ritaglio (prima della parte 4d era il
     * carattere "<" negli stessi pixel): dice che la tuta si gira trascinando.
     */
    static final Rect ARROW_LEFT = new Rect(219, 122, 224, 129);
    /** La freccia a destra in fondo all'anteprima, specchio di {@link #ARROW_LEFT} (prima il carattere ">"). */
    static final Rect ARROW_RIGHT = new Rect(300, 122, 305, 129);
    /**
     * La riga dei costi, in fondo al pannello dei preset ({@code riga.costi} di tools/art/gui_layout.py), con la sua
     * vaschetta cotta nello sfondo (178,206-306,223): la schermata ci scrive la risposta della stazione (design M4
     * §19.3).
     */
    static final Rect COST_ROW = new Rect(177, 205, 307, 224);

    /** L'ascissa delle righe della risposta, dentro la vaschetta della riga dei costi. */
    static final int REPLY_X = 179;
    /**
     * La larghezza di una riga della risposta, in pixel dell'interfaccia: gli avanzamenti del font, ultimo pixel
     * compreso, quindi il testo sta nella vaschetta fino al suo bordo chiaro escluso.
     */
    static final int REPLY_WIDTH = 127;
    /** La cima della risposta di una riga, al centro della vaschetta. */
    static final int REPLY_TOP_ONE = 210;
    /** La cima della prima di due righe: le due riempiono i 17 pixel della vaschetta. */
    static final int REPLY_TOP_TWO = 206;
    /** Il passo fra le due righe della risposta: l'altezza di una riga del font. */
    static final int REPLY_LINE_STEP = 9;
    /**
     * I tick del client per cui la risposta resta, da una vista con un numero nuovo (design M4 §19.3): quanto un
     * messaggio sulla barra delle azioni.
     */
    static final int REPLY_TICKS = 60;
    /** Le righe della risposta, al piu'. */
    private static final int REPLY_MAX_LINES = 2;
    /** Cio' che chiude una riga tagliata: la seconda di una risposta che ne avrebbe di piu', o una dei costi. */
    private static final String ELLIPSIS = "...";

    /**
     * L'ascissa delle due righe dei costi, nella vaschetta della riga dei costi ({@link #COST_ROW}): il nome di cio'
     * che sta sotto il mouse e che cosa costa (design M4 §21.4, punto 8).
     */
    static final int COST_X = 180;
    /**
     * La larghezza di una riga dei costi, in pixel dell'interfaccia e negli avanzamenti del font: finisce dove finisce
     * quella di una risposta. Una riga piu' larga la taglia {@link #fitLine}.
     */
    static final int COST_WIDTH = 126;
    /** La cima della riga del nome. */
    static final int COST_TOP_NAME = 206;
    /** La cima della riga del costo, subito sotto. */
    static final int COST_TOP_COST = 215;

    /** Il testo. */
    static final int TEXT = 0xFFE6E6E6;
    /** Il testo spento: uno slot vuoto. */
    static final int TEXT_DIM = 0xFF9AA0A6;
    /** Un costo che il giocatore non puo' pagare, perche' le tinte o il materiale non bastano (design M4 §21.4). */
    static final int TEXT_MISSING = 0xFFFF5555;
    /** Un pezzo integro: il verde della legenda, che e' quella dell'HUD (design §5.3 e §5.12). */
    static final int CONDITION_INTACT = HudModel.GREEN;
    /** Un pezzo danneggiato: il giallo della legenda dell'HUD. */
    static final int CONDITION_DAMAGED = HudModel.YELLOW;
    /** Un pezzo critico: il rosso della legenda dell'HUD. */
    static final int CONDITION_CRITICAL = HudModel.RED;
    /** Un pezzo rotto: il grigio della legenda dell'HUD. */
    static final int CONDITION_BROKEN = HudModel.GREY;

    /**
     * Tutti i colori dei testi della schermata, per il controllo del magenta e dell'opacita'. Gli altri colori che
     * disegna da se' non sono scritti qui: quelli delle tinte vengono da {@link DyePalette}, quelli del livello da
     * {@link TierPalette}. Tutto il resto viene dalla texture ({@link #TEXTURE_W}).
     */
    static final List<Integer> ALL_COLOURS = List.of(TEXT, TEXT_DIM, TEXT_MISSING, CONDITION_INTACT,
            CONDITION_DAMAGED, CONDITION_CRITICAL, CONDITION_BROKEN);

    /**
     * Fra il bordo di un posto del pannello del telaio e la sua icona, o il fantasma di un posto vuoto: il bordo e la
     * cornice dello slot.
     */
    static final int ICON_INSET = 2;
    /**
     * Fra il bordo del riquadro del materiale ({@link #MATERIAL}) e la sua icona, o il velo sopra di lei
     * ({@link #MATERIALE_VELO}): la cornice dello slot.
     */
    static final int MATERIAL_INSET = 1;
    /** Il posto della cella, dopo i sei dei pezzi numerati come {@link PieceSlot}: lo stesso numero della scelta. */
    static final int CELL_PLACE = StationView.SELECT_CELL;
    /** I pixel che separano almeno, nell'intestazione, la condizione dai numeri della durata. */
    static final int HEADER_GAP = 4;

    /** La larghezza della texture della schermata (tools/art/gui.py, {@code textures/gui/station.png}). */
    static final int TEXTURE_W = 512;
    /** L'altezza della texture della schermata. */
    static final int TEXTURE_H = 256;

    /**
     * Lo sfondo della schermata, opaco, con le parti che non cambiano mai (cornice, pannelli, slot del giocatore, prese
     * dei posti, vaschetta della tavolozza, incavo della barra, fondo dell'anteprima, riga dei costi).
     */
    static final Sprite FONDO = new Sprite(0, 0, 316, 232);
    /**
     * Il fondo della pagina "Craft" ({@link #CRAFT_PAGE}), da mettere uno sotto l'altro dalla sua cima: la fascia di
     * {@link #FONDO} fra la barra della durata e la tavolozza (79,50-209,86), che li' e' pannello liscio, ripetuta fino
     * in fondo. La pagina non ha un disegno suo nella texture (design moduli §7.1).
     */
    static final List<Sprite> CRAFT_BACKGROUND = craftBackground(new Rect(79, 50, 209, 86));
    /** Il pulsante "Tutti" (41,103-71,119), normale. */
    static final Sprite TUTTI_NORMALE = new Sprite(318, 2, 30, 16);
    /** Il pulsante "Tutti" (41,103-71,119), sotto il mouse. */
    static final Sprite TUTTI_SOPRA = new Sprite(318, 18, 30, 16);
    /** Il pulsante "Tutti" (41,103-71,119), premuto. */
    static final Sprite TUTTI_PREMUTO = new Sprite(318, 34, 30, 16);
    /** Il pulsante "Tutti" (41,103-71,119), spento. */
    static final Sprite TUTTI_SPENTO = new Sprite(318, 50, 30, 16);
    /** Il pulsante "Ripara" (102,53-146,69), normale. */
    static final Sprite RIPARA_NORMALE = new Sprite(350, 2, 44, 16);
    /** Il pulsante "Ripara" (102,53-146,69), sotto il mouse. */
    static final Sprite RIPARA_SOPRA = new Sprite(350, 18, 44, 16);
    /** Il pulsante "Ripara" (102,53-146,69), premuto. */
    static final Sprite RIPARA_PREMUTO = new Sprite(350, 34, 44, 16);
    /** Il pulsante "Ripara" (102,53-146,69), spento. */
    static final Sprite RIPARA_SPENTO = new Sprite(350, 50, 44, 16);
    /** Il pulsante "Max: N" (148,53-207,69), normale. */
    static final Sprite RIPARA_TUTTO_NORMALE = new Sprite(396, 2, 59, 16);
    /** Il pulsante "Max: N" (148,53-207,69), sotto il mouse. */
    static final Sprite RIPARA_TUTTO_SOPRA = new Sprite(396, 18, 59, 16);
    /** Il pulsante "Max: N" (148,53-207,69), premuto. */
    static final Sprite RIPARA_TUTTO_PREMUTO = new Sprite(396, 34, 59, 16);
    /** Il pulsante "Max: N" (148,53-207,69), spento. */
    static final Sprite RIPARA_TUTTO_SPENTO = new Sprite(396, 50, 59, 16);
    /** Il pulsante "applica" di un preset, con il pennello, normale. */
    static final Sprite APPLICA_NORMALE = new Sprite(457, 2, 18, 16);
    /** Il pulsante "applica" di un preset, con il pennello, sotto il mouse. */
    static final Sprite APPLICA_SOPRA = new Sprite(457, 18, 18, 16);
    /** Il pulsante "applica" di un preset, con il pennello, premuto. */
    static final Sprite APPLICA_PREMUTO = new Sprite(457, 34, 18, 16);
    /** Il pulsante "applica" di un preset, con il pennello, spento. */
    static final Sprite APPLICA_SPENTO = new Sprite(457, 50, 18, 16);
    /** Il pulsante "salva" di un preset, con il libro, normale. */
    static final Sprite SALVA_NORMALE = new Sprite(477, 2, 18, 16);
    /** Il pulsante "salva" di un preset, con il libro, sotto il mouse. */
    static final Sprite SALVA_SOPRA = new Sprite(477, 18, 18, 16);
    /** Il pulsante "salva" di un preset, con il libro, premuto. */
    static final Sprite SALVA_PREMUTO = new Sprite(477, 34, 18, 16);
    /** Il pulsante "salva" di un preset, con il libro, spento. */
    static final Sprite SALVA_SPENTO = new Sprite(477, 50, 18, 16);
    /** Lo scudo di bronzo del telaio rinforzato (276,3-290,15). */
    static final Sprite RINFORZATO = new Sprite(497, 2, 14, 12);
    /** Un pulsante delle regioni, "Primario" o "Secondario", normale. */
    static final Sprite REGIONE_NORMALE = new Sprite(318, 68, 62, 12);
    /** Un pulsante delle regioni, "Primario" o "Secondario", sotto il mouse. */
    static final Sprite REGIONE_SOPRA = new Sprite(318, 80, 62, 12);
    /** Un pulsante delle regioni, "Primario" o "Secondario", premuto. */
    static final Sprite REGIONE_PREMUTO = new Sprite(318, 92, 62, 12);
    /** Un pulsante delle regioni, "Primario" o "Secondario", spento. */
    static final Sprite REGIONE_SPENTO = new Sprite(318, 104, 62, 12);
    /** Il pulsante a freccia che smonta la scelta (195,20-207,32), normale. */
    static final Sprite SMONTA_NORMALE = new Sprite(382, 68, 12, 12);
    /** Il pulsante a freccia che smonta la scelta (195,20-207,32), sotto il mouse. */
    static final Sprite SMONTA_SOPRA = new Sprite(382, 80, 12, 12);
    /** Il pulsante a freccia che smonta la scelta (195,20-207,32), premuto. */
    static final Sprite SMONTA_PREMUTO = new Sprite(382, 92, 12, 12);
    /** Il pulsante a freccia che smonta la scelta (195,20-207,32), spento. */
    static final Sprite SMONTA_SPENTO = new Sprite(382, 104, 12, 12);
    /** Il lucchetto (292,3-308,15), chiuso, normale. */
    static final Sprite BLOCCO_CHIUSO_NORMALE = new Sprite(396, 68, 16, 12);
    /** Il lucchetto (292,3-308,15), chiuso, sotto il mouse. */
    static final Sprite BLOCCO_CHIUSO_SOPRA = new Sprite(396, 80, 16, 12);
    /** Il lucchetto (292,3-308,15), chiuso, premuto. */
    static final Sprite BLOCCO_CHIUSO_PREMUTO = new Sprite(396, 92, 16, 12);
    /** Il lucchetto (292,3-308,15), chiuso, spento. */
    static final Sprite BLOCCO_CHIUSO_SPENTO = new Sprite(396, 104, 16, 12);
    /** Il lucchetto (292,3-308,15), aperto, normale. */
    static final Sprite BLOCCO_APERTO_NORMALE = new Sprite(414, 68, 16, 12);
    /** Il lucchetto (292,3-308,15), aperto, sotto il mouse. */
    static final Sprite BLOCCO_APERTO_SOPRA = new Sprite(414, 80, 16, 12);
    /** Il lucchetto (292,3-308,15), aperto, premuto. */
    static final Sprite BLOCCO_APERTO_PREMUTO = new Sprite(414, 92, 16, 12);
    /** Il lucchetto (292,3-308,15), aperto, spento. */
    static final Sprite BLOCCO_APERTO_SPENTO = new Sprite(414, 104, 16, 12);
    /** Il riquadro del materiale (81,52-99,70), acceso: il giocatore ha materiale o non paga. */
    static final Sprite MATERIALE = new Sprite(432, 68, 18, 18);
    /** Il riquadro del materiale (81,52-99,70), spento: senza materiale o senza nulla da riparare. */
    static final Sprite MATERIALE_SPENTO = new Sprite(432, 88, 18, 18);
    /** Il velo 16x16 sopra l'icona del materiale spento. */
    static final Sprite MATERIALE_VELO = new Sprite(452, 68, 16, 16);
    /** La freccia sinistra in fondo all'anteprima (ARROW_LEFT). */
    static final Sprite FRECCIA_SINISTRA = new Sprite(470, 68, 5, 7);
    /** La freccia destra in fondo all'anteprima (ARROW_RIGHT). */
    static final Sprite FRECCIA_DESTRA = new Sprite(477, 68, 5, 7);
    /** La freccia sinistra in fondo all'anteprima (ARROW_LEFT), piu' chiara, per il mouse nel ritaglio. */
    static final Sprite FRECCIA_SINISTRA_SOPRA = new Sprite(470, 77, 5, 7);
    /** La freccia destra in fondo all'anteprima (ARROW_RIGHT), piu' chiara, per il mouse nel ritaglio. */
    static final Sprite FRECCIA_DESTRA_SOPRA = new Sprite(477, 77, 5, 7);
    /** Il secondo bordo, bianco, attorno al posto scelto (il posto allargato di 1). */
    static final Sprite SCELTA = new Sprite(486, 68, 22, 22);
    /** L'anello di rame attorno alla tinta sotto il mouse (la tinta allargata di 1). */
    static final Sprite TINTA_SOPRA = new Sprite(486, 92, 14, 12);
    /** Un posto del pannello del telaio con un pezzo integro: il bordo verde 55FF55. */
    static final Sprite POSTO_INTEGRO = new Sprite(318, 118, 20, 20);
    /** Un posto del pannello del telaio con un pezzo danneggiato: il bordo giallo FFFF55. */
    static final Sprite POSTO_DANNEGGIATO = new Sprite(338, 118, 20, 20);
    /** Un posto del pannello del telaio con un pezzo critico: il bordo rosso FF5555. */
    static final Sprite POSTO_CRITICO = new Sprite(358, 118, 20, 20);
    /** Un posto del pannello del telaio con un pezzo rotto: il bordo grigio 8A8A8A. */
    static final Sprite POSTO_ROTTO = new Sprite(378, 118, 20, 20);
    /** Un posto del pannello del telaio senza pezzo (o senza cella): il bordo grigio 464646. */
    static final Sprite POSTO_VUOTO = new Sprite(398, 118, 20, 20);
    /** Il posto della cella con la cella: il bordo rosso della redstone C81E1E. */
    static final Sprite POSTO_CELLA = new Sprite(418, 118, 20, 20);
    /** L'icona in trasparenza dell'elmo in un posto vuoto (a +2 nel posto). */
    static final Sprite FANTASMA_ELMO = new Sprite(440, 118, 16, 16);
    /** L'icona in trasparenza del torso in un posto vuoto (a +2 nel posto). */
    static final Sprite FANTASMA_TORSO = new Sprite(456, 118, 16, 16);
    /** L'icona in trasparenza di un braccio in un posto vuoto (a +2 nel posto). */
    static final Sprite FANTASMA_BRACCIO = new Sprite(472, 118, 16, 16);
    /** L'icona in trasparenza di una gamba in un posto vuoto (a +2 nel posto). */
    static final Sprite FANTASMA_GAMBA = new Sprite(488, 118, 16, 16);
    /** L'icona in trasparenza della cella in un posto vuoto (a +2 nel posto). */
    static final Sprite FANTASMA_CELLA = new Sprite(456, 134, 16, 16);
    /** La cornice di una tinta (12x10): prima il colore della tinta, poi la cornice sopra. */
    static final Sprite TINTA = new Sprite(318, 140, 12, 10);
    /** Il velo di una tinta che il giocatore non ha, sopra il colore. */
    static final Sprite TINTA_SPENTA = new Sprite(332, 140, 12, 10);
    /** La cornice del colore del livello (193,88-207,110): prima i due colori, poi la cornice sopra. */
    static final Sprite PREDEFINITO = new Sprite(346, 140, 14, 22);
    /** L'anello di rame attorno al colore del livello sotto il mouse. */
    static final Sprite PREDEFINITO_SOPRA = new Sprite(362, 140, 16, 24);
    /** Il fondo dei dodici colori di un preset (colori.x0 - 1, colori.y0 - 1): poi i colori 5x8 sopra. */
    static final Sprite PRESET_COLORI = new Sprite(380, 140, 74, 10);
    /** Il fondo di un preset vuoto, su cui si scrive "empty" ({@link #presetEmptyLabel}). */
    static final Sprite PRESET_VUOTO = new Sprite(380, 152, 74, 10);
    /** Il fondo della barra della durata (81,44-207,49). */
    static final Sprite DURATA_FONDO = new Sprite(2, 234, 126, 5);
    /** Il riempimento della barra della durata di un pezzo integro: verde 55FF55, la prima riga piu' chiara. */
    static final Sprite DURATA_INTEGRO = new Sprite(2, 240, 126, 5);
    /** Il riempimento della barra della durata di un pezzo danneggiato: giallo FFFF55, la prima riga piu' chiara. */
    static final Sprite DURATA_DANNEGGIATO = new Sprite(2, 246, 126, 5);
    /** Il riempimento della barra della durata di un pezzo critico: rosso FF5555, la prima riga piu' chiara. */
    static final Sprite DURATA_CRITICO = new Sprite(130, 234, 126, 5);
    /** Il riempimento della barra della durata di un pezzo rotto: grigio 8A8A8A, la prima riga piu' chiara. */
    static final Sprite DURATA_ROTTO = new Sprite(130, 240, 126, 5);
    /**
     * Il riempimento della barra della durata della carica della cella: il rosso della redstone C81E1E, la prima riga
     * piu' chiara.
     */
    static final Sprite DURATA_CELLA = new Sprite(130, 246, 126, 5);


    /** I gradi di giro dell'anteprima per pixel dell'interfaccia trascinato (design §5.4). */
    static final double DEGREES_PER_PIXEL = 1.5;

    /** Le unita' piu' alte che l'etichetta di "Tutto" scrive per intero: oltre, "999+". */
    private static final long MAX_UNITS_LABEL = 999;
    /** Il conto piu' alto che il riquadro del materiale scrive per intero: oltre, "99+". */
    private static final int MAX_COUNT_LABEL = 99;

    /** Che cosa c'e' sul cursore, per il posto cliccato: decide il clic su un posto (design §5.3). */
    enum Cursor {
        /** Niente. */
        EMPTY,
        /** Un pezzo del tipo del posto: il suo tipo si monta nello slot del posto. */
        FITTING_PIECE,
        /** Una cella. */
        CELL,
        /** Un modulo: si monta sul pezzo del posto, se ci va (design moduli §7.1). */
        MODULE,
        /** Altro: un pezzo di un altro tipo, un oggetto qualunque (e un pezzo, per il posto della cella). */
        OTHER
    }

    /** Lo stato di un pulsante della schermata, con il suo disegno nella texture. */
    enum ButtonState {
        NORMAL,
        /** Sotto il mouse. */
        HOVER,
        /** Premuto: il tasto sinistro premuto sul pulsante e non ancora lasciato, o la scelta che il pulsante fa. */
        PRESSED,
        /** Spento: il clic non fa nulla. */
        OFF
    }

    /** Lo stato del riquadro del materiale, con il suo disegno nella texture (design M4 §19.4, scelte 5 e 8). */
    enum Material {
        /** Nulla da riparare nella scelta (la cella, uno slot vuoto, un pezzo che la stazione non ripara): spento. */
        NONE,
        /** Il giocatore non ha materiale: spento, con l'icona sotto il velo. */
        OFF,
        /** Il giocatore ha materiale: l'icona con il conto. */
        ON,
        /** Il giocatore non paga (la capacita' {@code instabuild}): acceso, con l'icona e senza numero. */
        FREE
    }

    private StationLayout() {
    }

    /** L'ascissa dell'angolo della schermata, centrata in un'interfaccia larga {@code guiWidth}. */
    static int leftPos(int guiWidth) {
        return (guiWidth - WIDTH) / 2;
    }

    /** L'ordinata dell'angolo della schermata, centrata in un'interfaccia alta {@code guiHeight}. */
    static int topPos(int guiHeight) {
        return (guiHeight - HEIGHT) / 2;
    }

    /**
     * Il riquadro di una tinta della tavolozza, nell'ordine di {@link DyePalette}: due file da otto nella vaschetta
     * cotta nello sfondo. E' il posto del suo colore, con la cornice ({@link #TINTA}); il mouse la prende nella sua
     * zona ({@link #dyeZone}).
     */
    static Rect dye(int dye) {
        int x = 81 + 14 * (dye % 8);
        int y = 88 + 12 * (dye / 8);
        return new Rect(x, y, x + 12, y + 10);
    }

    /**
     * La zona del mouse di una tinta: il suo riquadro con un pixel in piu' per lato, quanto l'anello che lo circonda
     * ({@link #TINTA_SOPRA}). Le sedici zone e {@link #TIER_COLOUR_ZONE} riempiono la vaschetta 80,87-208,111 senza
     * sovrapporsi: passando da una tinta all'altra la tuta in prova non lampeggia (design M4 §21.4, punto 2).
     */
    static Rect dyeZone(int dye) {
        return dye(dye).grow(1);
    }

    /**
     * La finestra del predefinito ({@link #TIER_COLOUR}) che mostra il colore del livello di quella regione (design M4
     * §21.4, punto 3): dentro la cornice {@link #PREDEFINITO}, il primario sopra la riga che la divide e il secondario
     * sotto.
     */
    static Rect tierColourWindow(PaintRegion region) {
        Rect inside = TIER_COLOUR.grow(-1);
        // la riga opaca della cornice fra le due finestre
        int bar = TIER_COLOUR.y0() + 11;
        return switch (Objects.requireNonNull(region, "region must not be null")) {
            case PRIMARY -> new Rect(inside.x0(), inside.y0(), inside.x1(), bar);
            case SECONDARY -> new Rect(inside.x0(), bar + 1, inside.x1(), inside.y1());
        };
    }

    /** Il numero di un preset (0-2), all'inizio della sua riga (design M4 §21.4). */
    static Rect presetNumber(int preset) {
        int y = presetTop(preset) + 4;
        return new Rect(177, y, 183, y + 8);
    }

    /** La striscia di un preset: il fondo dei suoi dodici colori ({@link #PRESET_COLORI}, {@link #PRESET_VUOTO}). */
    static Rect presetStrip(int preset) {
        int y = presetTop(preset) + 3;
        return new Rect(184, y, 258, y + 10);
    }

    /** Una delle dodici caselle (0-11) dentro il bordo della striscia di un preset, con un pixel fra una e l'altra. */
    static Rect presetBox(int preset, int box) {
        int x = 185 + 6 * box;
        int y = presetTop(preset) + 4;
        return new Rect(x, y, x + 5, y + 8);
    }

    /** Il posto di "empty" nella striscia di un preset vuoto, sopra il suo tratteggio ({@link #PRESET_VUOTO}). */
    static Rect presetEmptyLabel(int preset) {
        Rect inside = presetStrip(preset).grow(-1);
        return new Rect(inside.x0() + 4, inside.y0(), inside.x1(), inside.y1());
    }

    /** Il pulsante che applica un preset, con il pennello ({@link #applySprite}). */
    static Rect presetApply(int preset) {
        int y = presetTop(preset);
        return new Rect(261, y, 279, y + 16);
    }

    /** Il pulsante che salva un preset, con il libro ({@link #saveSprite}). */
    static Rect presetSave(int preset) {
        int y = presetTop(preset);
        return new Rect(283, y, 301, y + 16);
    }

    /** La cima della riga di un preset: tre righe alte 16, una ogni 18 pixel. */
    private static int presetTop(int preset) {
        return 150 + 18 * preset;
    }

    /**
     * Un posto (0-4) della striscia dei moduli, sotto la vernice (design moduli §7.1): grande come il riquadro del
     * materiale, con il suo disegno ({@link #materialSprite}). Quanti ne ha il pezzo scelto lo dice
     * {@link StationModuleRules#places}.
     */
    static Rect moduleSlot(int place) {
        int x = 81 + 18 * place;
        return new Rect(x, 113, x + 18, 131);
    }

    /** L'icona del modulo di una riga (0-3) della pagina "Craft", con lo stesso disegno dei posti della striscia. */
    static Rect craftIcon(int row) {
        int y = craftTop(row);
        return new Rect(81, y, 99, y + 18);
    }

    /** Un materiale (0-3) del costo di una riga della pagina "Craft", con lo stesso disegno. */
    static Rect craftMaterial(int row, int column) {
        int x = 101 + 18 * column;
        int y = craftTop(row);
        return new Rect(x, y, x + 18, y + 18);
    }

    /** Il pulsante "Build" di una riga della pagina "Craft", sopra a {@link #CRAFT} e grande uguale. */
    static Rect craftBuild(int row) {
        int y = craftTop(row) + 1;
        return new Rect(CRAFT.x0(), y, CRAFT.x1(), y + CRAFT.height());
    }

    /** La cima di una riga della pagina "Craft": quattro righe alte 18, una ogni 19 pixel. */
    private static int craftTop(int row) {
        return 35 + 19 * row;
    }

    /**
     * L'ascissa della scritta di "Craft" e di "Build", larga {@code width} (gli avanzamenti del font): al centro del
     * pulsante per i pixel che si vedono, perche' l'ultima colonna di un avanzamento e' vuota. "Craft" riempie quasi
     * tutto il suo, e un pixel di lato si noterebbe.
     */
    static int labelX(Rect button, int width) {
        return button.x0() + (button.width() - (width - 1)) / 2;
    }

    /** La fascia dello sfondo ripetuta fino a riempire {@link #CRAFT_PAGE}, l'ultima volta tagliata. */
    private static List<Sprite> craftBackground(Rect band) {
        List<Sprite> bands = new ArrayList<>();
        for (int y = CRAFT_PAGE.y0(); y < CRAFT_PAGE.y1(); y += band.height()) {
            bands.add(FONDO.part(band.x0(), band.y0(), band.width(), Math.min(band.height(), CRAFT_PAGE.y1() - y)));
        }
        return List.copyOf(bands);
    }

    /**
     * Il colore della condizione di un pezzo: la legenda e' quella dell'HUD, design §5.3 e §5.12
     * ({@link HudModel#conditionColor}), cosi' un cambio di colore si fa in un posto solo.
     */
    static int conditionColor(PieceCondition condition) {
        return HudModel.conditionColor(condition);
    }

    /**
     * L'angolo dell'anteprima dopo un trascinamento di {@code dragX} pixel dell'interfaccia: {@link #DEGREES_PER_PIXEL}
     * gradi per pixel, riportato in [0, 360). Uno spostamento non finito (che il gioco non manda) lascia l'angolo dove
     * sta, cosi' l'anteprima non si perde.
     */
    static float rotate(float angleDegrees, double dragX) {
        double drag = Double.isFinite(dragX) ? dragX : 0.0;
        double turned = (angleDegrees + DEGREES_PER_PIXEL * drag) % 360.0;
        float angle = (float) (turned < 0.0 ? turned + 360.0 : turned);
        // un valore appena sotto 360 diventa 360 nel passaggio a float: e' di nuovo 0
        return angle >= 360f ? 0f : angle;
    }

    /**
     * La vista della tuta dell'anteprima dalla vista del telaio (design §5.4): per ogni pezzo montato lo stato visivo
     * della sua condizione ({@link SuitView#visualState}, come per il telaio nel mondo), e un colore
     * {@link Appearance#UNPAINTED} prende il colore predefinito del livello da {@link TierPalette}; gli slot senza
     * pezzo restano fuori, come in {@link SuitView#of}; la corporatura e' quella della vista (design exoframe pesante
     * §12.11). Le luci sono accese solo se la vista ha una cella con almeno 1 RE, la regola di {@code SuitSummary.of}
     * (design exoframe pesante §12.8). I moduli sono quelli montati sui pezzi, con se funzionano; il visore e' spento,
     * perche' nell'anteprima tutto e' a riposo (design moduli §15.4).
     */
    static SuitView suitView(StationView view) {
        Map<PieceSlot, SuitView.PieceView> pieces = new EnumMap<>(PieceSlot.class);
        view.pieces().forEach((slot, info) -> pieces.put(slot, new SuitView.PieceView(
                SuitView.visualState(PieceCondition.of(info.durability(), info.maxDurability())),
                colour(info.primary(), info.tier(), TierPalette::primary),
                colour(info.secondary(), info.tier(), TierPalette::secondary))));
        Map<PieceSlot, List<MountedModule>> modules = new EnumMap<>(PieceSlot.class);
        view.pieces().forEach((slot, info) -> modules.put(slot, info.modules()));
        boolean lit = view.cell().map(cell -> cell.stored() > 0).orElse(false);
        return new SuitView(pieces, view.build(), lit, modules, false);
    }

    /**
     * Il colore che si vede di una regione dipinta {@code painted}, RGB senza alfa: quello, o con
     * {@link Appearance#UNPAINTED} quello del livello, che {@code tierDefault} prende da {@link TierPalette}. Lo usano
     * anche la tuta con il colore in prova ({@link StationPaintRules#trial}) e le strisce dei preset
     * ({@link StationPaintRules#presetBoxes}), cosi' non dicono mai colori diversi.
     */
    static int colour(int painted, Tier tier, ToIntFunction<Tier> tierDefault) {
        return painted == Appearance.UNPAINTED ? tierDefault.applyAsInt(tier) : painted;
    }

    /**
     * Il posto del pannello del telaio di un pezzo nella sua condizione, con il bordo del colore della legenda
     * ({@link #conditionColor}); senza pezzo {@link #POSTO_VUOTO}, con la cella {@link #POSTO_CELLA}.
     */
    static Sprite place(PieceCondition condition) {
        return switch (Objects.requireNonNull(condition, "condition must not be null")) {
            case INTACT -> POSTO_INTEGRO;
            case DAMAGED -> POSTO_DANNEGGIATO;
            case CRITICAL -> POSTO_CRITICO;
            case BROKEN -> POSTO_ROTTO;
        };
    }

    /**
     * Il riempimento della barra della durata di un pezzo nella sua condizione, nel colore della legenda; per la cella
     * {@link #DURATA_CELLA}. Si disegna largo quanto la durata, sopra {@link #DURATA_FONDO}.
     */
    static Sprite durability(PieceCondition condition) {
        return switch (Objects.requireNonNull(condition, "condition must not be null")) {
            case INTACT -> DURATA_INTEGRO;
            case DAMAGED -> DURATA_DANNEGGIATO;
            case CRITICAL -> DURATA_CRITICO;
            case BROKEN -> DURATA_ROTTO;
        };
    }

    /**
     * Lo stato di un pulsante: spento prima di tutto, poi premuto, poi sotto il mouse, altrimenti normale.
     *
     * @param enabled vero se il clic sul pulsante fa qualcosa
     * @param pressed vero se il pulsante e' premuto (il tasto sinistro tenuto, o la scelta che fa)
     * @param hover   vero se il mouse ci sta sopra
     */
    static ButtonState buttonState(boolean enabled, boolean pressed, boolean hover) {
        if (!enabled) {
            return ButtonState.OFF;
        }
        if (pressed) {
            return ButtonState.PRESSED;
        }
        return hover ? ButtonState.HOVER : ButtonState.NORMAL;
    }

    /**
     * Il disegno del pulsante "Tutti" ({@link #ALL_BUTTON}) nello stato dato, e di quelli dei moduli, grandi uguale:
     * "Craft" ({@link #CRAFT}) e "Build" ({@link #craftBuild}). L'etichetta la scrive il codice.
     */
    static Sprite allSprite(ButtonState state) {
        return switch (Objects.requireNonNull(state, "state must not be null")) {
            case NORMAL -> TUTTI_NORMALE;
            case HOVER -> TUTTI_SOPRA;
            case PRESSED -> TUTTI_PREMUTO;
            case OFF -> TUTTI_SPENTO;
        };
    }

    /** Il disegno della freccia che smonta ({@link #UNMOUNT}) nello stato dato. */
    static Sprite unmountSprite(ButtonState state) {
        return switch (Objects.requireNonNull(state, "state must not be null")) {
            case NORMAL -> SMONTA_NORMALE;
            case HOVER -> SMONTA_SOPRA;
            case PRESSED -> SMONTA_PREMUTO;
            case OFF -> SMONTA_SPENTO;
        };
    }

    /**
     * Il disegno del lucchetto ({@link #LOCK}) nello stato dato: chiuso per un telaio bloccato, aperto per uno
     * sbloccato.
     */
    static Sprite lockSprite(boolean locked, ButtonState state) {
        Objects.requireNonNull(state, "state must not be null");
        if (locked) {
            return switch (state) {
                case NORMAL -> BLOCCO_CHIUSO_NORMALE;
                case HOVER -> BLOCCO_CHIUSO_SOPRA;
                case PRESSED -> BLOCCO_CHIUSO_PREMUTO;
                case OFF -> BLOCCO_CHIUSO_SPENTO;
            };
        }
        return switch (state) {
            case NORMAL -> BLOCCO_APERTO_NORMALE;
            case HOVER -> BLOCCO_APERTO_SOPRA;
            case PRESSED -> BLOCCO_APERTO_PREMUTO;
            case OFF -> BLOCCO_APERTO_SPENTO;
        };
    }

    /**
     * Il disegno di un pulsante delle regioni ({@link #REGION_PRIMARY}, {@link #REGION_SECONDARY}) nello stato dato;
     * l'etichetta la scrive il codice.
     */
    static Sprite regionSprite(ButtonState state) {
        return switch (Objects.requireNonNull(state, "state must not be null")) {
            case NORMAL -> REGIONE_NORMALE;
            case HOVER -> REGIONE_SOPRA;
            case PRESSED -> REGIONE_PREMUTO;
            case OFF -> REGIONE_SPENTO;
        };
    }

    /** Il disegno di "applica" ({@link #presetApply}) nello stato dato. */
    static Sprite applySprite(ButtonState state) {
        return switch (Objects.requireNonNull(state, "state must not be null")) {
            case NORMAL -> APPLICA_NORMALE;
            case HOVER -> APPLICA_SOPRA;
            case PRESSED -> APPLICA_PREMUTO;
            case OFF -> APPLICA_SPENTO;
        };
    }

    /** Il disegno di "salva" ({@link #presetSave}) nello stato dato. */
    static Sprite saveSprite(ButtonState state) {
        return switch (Objects.requireNonNull(state, "state must not be null")) {
            case NORMAL -> SALVA_NORMALE;
            case HOVER -> SALVA_SOPRA;
            case PRESSED -> SALVA_PREMUTO;
            case OFF -> SALVA_SPENTO;
        };
    }

    /** Il disegno di "Ripara" ({@link #REPAIR}) nello stato dato; l'etichetta la scrive il codice. */
    static Sprite repairSprite(ButtonState state) {
        return switch (Objects.requireNonNull(state, "state must not be null")) {
            case NORMAL -> RIPARA_NORMALE;
            case HOVER -> RIPARA_SOPRA;
            case PRESSED -> RIPARA_PREMUTO;
            case OFF -> RIPARA_SPENTO;
        };
    }

    /** Il disegno di "Max: N" ({@link #REPAIR_ALL}) nello stato dato; l'etichetta la scrive il codice. */
    static Sprite repairAllSprite(ButtonState state) {
        return switch (Objects.requireNonNull(state, "state must not be null")) {
            case NORMAL -> RIPARA_TUTTO_NORMALE;
            case HOVER -> RIPARA_TUTTO_SOPRA;
            case PRESSED -> RIPARA_TUTTO_PREMUTO;
            case OFF -> RIPARA_TUTTO_SPENTO;
        };
    }

    /**
     * Il disegno del riquadro del materiale ({@link #MATERIAL}) nel suo stato: acceso quando il giocatore ha materiale
     * o non paga, spento senza materiale o senza nulla da riparare. Icona, numero e velo li mette il codice.
     */
    static Sprite materialSprite(Material material) {
        return switch (Objects.requireNonNull(material, "material must not be null")) {
            case ON, FREE -> MATERIALE;
            case OFF, NONE -> MATERIALE_SPENTO;
        };
    }

    /**
     * Le chiavi delle righe del suggerimento del lucchetto, nell'ordine (design §5.3 e §5.11): il telaio bloccato o
     * sbloccato; poi, se il giocatore non puo' cambiarlo, che solo il proprietario puo'; poi, se la regola
     * {@code server.ownerOnlyFrames} del server e' spenta, che li' tutti possono usare ogni telaio. Tutto viene dalla
     * vista: il client non valuta regole con la propria config.
     */
    static List<String> lockTooltipKeys(StationView view) {
        List<String> keys = new ArrayList<>();
        keys.add(view.unlocked() ? StationTexts.UNLOCKED : StationTexts.LOCKED);
        if (!view.canToggleLock()) {
            keys.add(StationTexts.OWNER_ONLY);
        }
        if (!view.ownerOnly()) {
            keys.add(StationTexts.EVERYONE);
        }
        return List.copyOf(keys);
    }

    /**
     * Il fantasma di un posto vuoto, l'icona in trasparenza del suo tipo, da disegnare dove starebbe l'icona (a
     * {@link #ICON_INSET} nel posto): l'elmo, il torso, un braccio per i due bracci, una gamba per le due gambe e la
     * cella per il posto della cella.
     *
     * @param place il posto: 0-5 i pezzi nell'ordine di {@link PieceSlot}, {@link #CELL_PLACE} la cella
     * @throws IllegalArgumentException per un posto che non c'e'
     */
    static Sprite ghostSprite(int place) {
        checkPlace(place);
        if (place == CELL_PLACE) {
            return FANTASMA_CELLA;
        }
        return switch (PieceSlot.values()[place]) {
            case HELMET -> FANTASMA_ELMO;
            case TORSO -> FANTASMA_TORSO;
            case LEFT_ARM, RIGHT_ARM -> FANTASMA_BRACCIO;
            case LEFT_LEG, RIGHT_LEG -> FANTASMA_GAMBA;
        };
    }

    /**
     * Il posto del pannello del telaio nel punto dato, relativo all'angolo della schermata: 0-5 i pezzi nell'ordine di
     * {@link PieceSlot}, {@link #CELL_PLACE} la cella; vuoto fuori dai posti.
     */
    static OptionalInt placeAt(double x, double y) {
        for (PieceSlot slot : PieceSlot.values()) {
            if (PIECE_SLOTS.get(slot).contains(x, y)) {
                return OptionalInt.of(slot.ordinal());
            }
        }
        return CELL.contains(x, y) ? OptionalInt.of(CELL_PLACE) : OptionalInt.empty();
    }

    /** Vero se nella vista il posto ha il suo pezzo, o la sua cella, montato. */
    static boolean mounted(StationView view, int place) {
        checkPlace(place);
        return place == CELL_PLACE ? view.cell().isPresent() : view.pieces().containsKey(PieceSlot.values()[place]);
    }

    /**
     * Il numero che manda il clic sinistro su un posto del pannello del telaio (design §5.3 e §5.6), o vuoto se il clic
     * non manda nulla. Con le maiuscole smonta cio' che e' montato nel posto (16 + slot, 22 la cella), qualunque cosa
     * ci sia sul cursore, e su un posto vuoto non fa nulla. Senza: con il cursore vuoto sceglie il posto (lo slot, 6 la
     * cella); con un pezzo del tipo del posto lo monta (8 + slot: se lo slot e' occupato lo dice il server); con una
     * cella sul posto della cella la monta (14, o la scambia con quella montata); con un modulo lo monta sul pezzo del
     * posto (103 + slot: se li' non ci va il server risponde perche', design moduli §7.1); con altro non fa nulla. Il
     * posto cliccato e' quello: diversamente dalle mani, nessun ripiego sull'altro lato. Il server ricontrolla tutto.
     *
     * @param place   il posto: 0-5 i pezzi nell'ordine di {@link PieceSlot}, {@link #CELL_PLACE} la cella
     * @param cursor  che cosa c'e' sul cursore, per quel posto
     * @param shift   vero con le maiuscole premute
     * @param mounted vero se nella vista il posto ha il suo pezzo, o la sua cella ({@link #mounted})
     * @throws IllegalArgumentException per un posto che non c'e'
     */
    static OptionalInt placeButton(int place, Cursor cursor, boolean shift, boolean mounted) {
        checkPlace(place);
        Objects.requireNonNull(cursor, "cursor must not be null");
        boolean cell = place == CELL_PLACE;
        if (shift) {
            if (!mounted) {
                return OptionalInt.empty();
            }
            return OptionalInt.of(cell ? StationAction.button(Kind.UNMOUNT_CELL, 0)
                    : StationAction.button(Kind.UNMOUNT_PIECE, place));
        }
        return switch (cursor) {
            case EMPTY -> OptionalInt.of(cell ? StationAction.button(Kind.SELECT_CELL, 0)
                    : StationAction.button(Kind.SELECT_PIECE, place));
            case FITTING_PIECE -> cell ? OptionalInt.empty() : OptionalInt.of(StationAction.button(Kind.MOUNT_PIECE,
                    place));
            case CELL -> cell ? OptionalInt.of(StationAction.button(Kind.MOUNT_CELL, 0)) : OptionalInt.empty();
            case MODULE -> cell ? OptionalInt.empty() : OptionalInt.of(StationAction.button(Kind.MOUNT_MODULE, place));
            case OTHER -> OptionalInt.empty();
        };
    }

    /**
     * Il numero che manda la freccia ({@link #UNMOUNT}): smonta lo slot scelto se ha un pezzo (16 + slot), la cella se
     * e' scelta e c'e' (22); vuoto altrimenti, e con tutti i pezzi scelti: la freccia e' spenta.
     */
    static OptionalInt unmountButton(StationView view) {
        int selection = view.selection();
        if (selection == StationView.SELECT_ALL || !mounted(view, selection)) {
            return OptionalInt.empty();
        }
        return OptionalInt.of(selection == CELL_PLACE ? StationAction.button(Kind.UNMOUNT_CELL, 0)
                : StationAction.button(Kind.UNMOUNT_PIECE, selection));
    }

    /**
     * Il numero che manda il lucchetto ({@link #LOCK}): 26, che blocca o sblocca il telaio, solo se la vista dice che
     * il giocatore lo puo' cambiare ({@code canToggleLock}, design §5.11); vuoto altrimenti: il lucchetto e' spento. Il
     * client non predice il lucchetto, che cambia con la vista del server.
     */
    static OptionalInt lockButton(StationView view) {
        return view.canToggleLock() ? OptionalInt.of(StationAction.button(Kind.TOGGLE_LOCK, 0)) : OptionalInt.empty();
    }

    /**
     * Il numero che manda "Ripara" ({@link #REPAIR}): 24 se puo' fare qualcosa, cioe' se le regole della riparazione
     * dicono {@link RepairRule.Check#READY} per i bisogni della scelta con il materiale del giocatore (tutto quello
     * che serve se non paga, altrimenti il conto della vista); vuoto altrimenti: il pulsante e' spento e il clic non
     * manda nulla (design M4 §19.4, scelta 4).
     */
    static OptionalInt repairButton(StationView view) {
        return repairCheck(view) == RepairRule.Check.READY ? OptionalInt.of(StationAction.button(Kind.REPAIR_ONE, 0))
                : OptionalInt.empty();
    }

    /** Il numero che manda "Tutto" ({@link #REPAIR_ALL}): 25 alla condizione di {@link #repairButton}. */
    static OptionalInt repairAllButton(StationView view) {
        return repairCheck(view) == RepairRule.Check.READY ? OptionalInt.of(StationAction.button(Kind.REPAIR_ALL, 0))
                : OptionalInt.empty();
    }

    /**
     * La chiave della ragione per cui "Ripara" e "Tutto" sono spenti, quella del loro suggerimento (design M4 §19.4,
     * scelta 4): ogni pezzo riparabile della scelta al massimo, {@link StationTexts#NOT_NEEDED} con un pezzo e
     * {@link StationTexts#NONE_NEEDED} con tutti i pezzi, come le risposte del server; nessuna unita' di materiale,
     * {@link StationTexts#MISSING_TIP}. Vuota con i pulsanti accesi e quando la scelta non ha nulla da riparare (la
     * cella, uno slot vuoto, un pezzo che la stazione non ripara: nessun suggerimento, scelta 5).
     */
    static Optional<String> repairOffReason(StationView view) {
        return switch (repairCheck(view)) {
            case FULL -> Optional.of(view.selection() == StationView.SELECT_ALL ? StationTexts.NONE_NEEDED
                    : StationTexts.NOT_NEEDED);
            case NO_MATERIAL -> Optional.of(StationTexts.MISSING_TIP);
            case NO_TARGET, READY -> Optional.empty();
        };
    }

    /**
     * Lo stato del riquadro del materiale ({@link #MATERIAL}): {@link Material#NONE} se la scelta non ha nulla da
     * riparare, anche in creativa (design M4 §19.4, scelta 5: il riquadro dice la stessa cosa dei due pulsanti
     * spenti); altrimenti {@link Material#FREE} se il giocatore non paga (scelta 8), {@link Material#OFF} con il conto
     * a 0, {@link Material#ON} con del materiale.
     */
    static Material material(StationView view) {
        if (repairCheck(view) == RepairRule.Check.NO_TARGET) {
            return Material.NONE;
        }
        if (view.free()) {
            return Material.FREE;
        }
        return view.materialCount() == 0 ? Material.OFF : Material.ON;
    }

    /**
     * Il piano di "Ripara" per la vista ({@link RepairRule#one}): un'unita' a ogni bisogno riparabile della scelta
     * sotto il massimo, finche' basta il materiale del giocatore (tutto quello che serve se non paga).
     */
    static RepairRule.Plan repairPlan(StationView view) {
        return RepairRule.one(view.repairNeeds(), available(view));
    }

    /**
     * Il piano di "Tutto" per la vista ({@link RepairRule#all}): le unita' che portano ogni bisogno riparabile della
     * scelta al massimo, finche' basta il materiale del giocatore (tutto quello che serve se non paga); le sue unita'
     * sono la N di "Max: N".
     */
    static RepairRule.Plan repairAllPlan(StationView view) {
        return RepairRule.all(view.repairNeeds(), available(view));
    }

    /**
     * L'etichetta delle unita' di "Max: N": il numero, oltre {@value #MAX_UNITS_LABEL} "999+", cosi' resta nel
     * pulsante con qualunque config (centinaia di lingotti con una frazione piccola o una durata enorme); il numero
     * esatto e' nel suggerimento.
     */
    static String unitsLabel(long units) {
        return units > MAX_UNITS_LABEL ? MAX_UNITS_LABEL + "+" : Long.toString(units);
    }

    /**
     * Il numero del riquadro del materiale: il conto, oltre {@value #MAX_COUNT_LABEL} "99+", cosi' resta nel riquadro;
     * il conto esatto e' nel suggerimento.
     */
    static String countLabel(int count) {
        return count > MAX_COUNT_LABEL ? MAX_COUNT_LABEL + "+" : Integer.toString(count);
    }

    /** Che cosa dicono le regole della riparazione dei bisogni della scelta, con il materiale del giocatore. */
    private static RepairRule.Check repairCheck(StationView view) {
        return RepairRule.check(view.repairNeeds(), available(view));
    }

    /**
     * Le unita' di materiale che il giocatore puo' dare: tutte quelle che servono se non paga ({@code free}, come il
     * server in creativa), altrimenti il conto della vista, fatto dal server come le prende.
     */
    private static long available(StationView view) {
        return view.free() ? Long.MAX_VALUE : view.materialCount();
    }

    /**
     * Vero se, nella riga della condizione dell'intestazione, i numeri allineati a destra in
     * {@link #DURABILITY_NUMBERS} stanno accanto alla condizione scritta da {@link #CONDITION} con almeno
     * {@link #HEADER_GAP} pixel fra le due: altrimenti i numeri di un pezzo perdono "/ massimo" (design §5.3; con
     * durate massime da 10 000 in su "10000 / 10000" e' largo 74 pixel). La cella non ha condizione: la larghezza a
     * sinistra e' 0, e i suoi numeri stanno nella riga intera.
     *
     * @param leftWidth  la larghezza del testo della condizione, in pixel dell'interfaccia
     * @param rightWidth la larghezza del testo dei numeri
     */
    static boolean fitsBeside(int leftWidth, int rightWidth) {
        return CONDITION.x0() + leftWidth + HEADER_GAP <= DURABILITY_NUMBERS.x1() - rightWidth;
    }

    /**
     * Le righe della risposta della stazione (design M4 §19.3), larghe al piu' {@link #REPLY_WIDTH} secondo
     * {@code width} (gli avanzamenti del font): a capo per parola, prendendo le parole finche' la riga sta nella
     * larghezza, e per caratteri una parola piu' larga della riga. Al piu' due righe: un testo che ne avrebbe di piu'
     * (il nome di un oggetto di un'altra mod) tiene le prime due, e la seconda perde caratteri dalla fine finche' con
     * "..." sta nella larghezza; gli spazi rimasti alla fine se ne vanno prima dei puntini. Un testo vuoto non ha
     * righe.
     */
    static List<String> replyLines(String text, ToIntFunction<String> width) {
        Objects.requireNonNull(text, "text must not be null");
        Objects.requireNonNull(width, "width must not be null");
        List<String> lines = new ArrayList<>();
        String line = "";
        for (String word : text.split(" ")) {
            if (word.isEmpty()) {
                continue;
            }
            String joined = line.isEmpty() ? word : line + " " + word;
            if (width.applyAsInt(joined) <= REPLY_WIDTH) {
                line = joined;
                continue;
            }
            if (!line.isEmpty()) {
                lines.add(line);
            }
            line = word;
            while (width.applyAsInt(line) > REPLY_WIDTH) {
                int fit = longestFittingPrefix(line, width);
                lines.add(line.substring(0, fit));
                line = line.substring(fit);
            }
        }
        if (!line.isEmpty()) {
            lines.add(line);
        }
        if (lines.size() <= REPLY_MAX_LINES) {
            return List.copyOf(lines);
        }
        return List.of(lines.get(0), cutLine(lines.get(1), REPLY_WIDTH, width));
    }

    /**
     * Una riga larga al piu' {@code width} secondo {@code measure} (gli avanzamenti del font): il testo com'e', se ci
     * sta; altrimenti perde caratteri dalla fine finche' con "..." sta nella larghezza, come la seconda riga di una
     * risposta ({@link #replyLines}). Serve alle righe dei costi: il nome di una tinta in un'altra lingua, o un conto
     * piu' lungo, non esce dalla vaschetta (design M4 §21.4, punto 8).
     */
    static String fitLine(String text, int width, ToIntFunction<String> measure) {
        Objects.requireNonNull(text, "text must not be null");
        Objects.requireNonNull(measure, "measure must not be null");
        return measure.applyAsInt(text) <= width ? text : cutLine(text, width, measure);
    }

    /**
     * Vero se il testo sta intero in una delle due righe dei costi ({@link #COST_WIDTH}) secondo {@code measure}. Cio'
     * che manca per costruire non si taglia: se non ci sta prende tutte e due le righe, a capo come una risposta
     * ({@link #replyLines}; design moduli §7.1).
     */
    static boolean fitsCostLine(String text, ToIntFunction<String> measure) {
        return measure.applyAsInt(text) <= COST_WIDTH;
    }

    /** Il testo tagliato in fondo e chiuso con "...", largo al piu' {@code width}, senza spazi prima dei puntini. */
    private static String cutLine(String text, int width, ToIntFunction<String> measure) {
        String cut = text;
        while (!cut.isEmpty() && measure.applyAsInt(cut + ELLIPSIS) > width) {
            cut = cut.substring(0, cut.length() - 1);
        }
        return cut.stripTrailing() + ELLIPSIS;
    }

    /** Quanti caratteri della parola, dall'inizio, stanno in una riga della risposta: almeno uno. */
    private static int longestFittingPrefix(String word, ToIntFunction<String> width) {
        int fit = 1;
        while (fit < word.length() && width.applyAsInt(word.substring(0, fit + 1)) <= REPLY_WIDTH) {
            fit++;
        }
        return fit;
    }

    /**
     * L'ordinata da dare al gioco per un suggerimento di {@code lines} righe con il mouse a {@code mouseY}, tutte e due
     * dall'angolo della schermata: quella del mouse, o piu' in alto quanto basta perche' il fondo del riquadro non
     * passi la cima della riga dei costi ({@link #COST_ROW}). Li' sta quante tinte mancano ad "applica", che il
     * suggerimento non dice, o la risposta della stazione, e il riquadro si disegna sopra le scritte (design M4 §21.4,
     * punto 6).
     * <p>
     * Quanto e' grande il riquadro e' una regola del gioco, uguale sulle due versioni e sui loro loader
     * ({@code DefaultTooltipPositioner}, {@code GuiGraphics.renderTooltipInternal} e {@code TooltipRenderUtil}): il
     * testo comincia 12 pixel sopra l'ordinata, e' alto 10 per riga, 8 se la riga e' una sola, e il riquadro ne esce di
     * 4. Se cambiasse, i JUnit non lo vedrebbero: lo vede tools/client/m4b_shots.sh.
     * <p>
     * Il prezzo: fra l'anteprima e la riga dei costi stanno al piu' il titolo e cinque tinte. Da sei tinte diverse in
     * su il riquadro copre un angolo dell'anteprima.
     */
    static int tooltipY(int mouseY, int lines) {
        int height = lines == 1 ? 8 : 10 * lines;
        int bottom = mouseY - 12 + height + 4;
        return mouseY - Math.max(0, bottom - COST_ROW.y0());
    }

    /** @throws IllegalArgumentException per un posto che non e' fra 0 e {@link #CELL_PLACE} */
    private static void checkPlace(int place) {
        if (place < 0 || place > CELL_PLACE) {
            throw new IllegalArgumentException("place must be in [0, " + CELL_PLACE + "]: " + place);
        }
    }

    private static Map<PieceSlot, Rect> pieceSlots() {
        Map<PieceSlot, Rect> slots = new EnumMap<>(PieceSlot.class);
        slots.put(PieceSlot.HELMET, new Rect(30, 21, 50, 41));
        slots.put(PieceSlot.RIGHT_ARM, new Rect(9, 43, 29, 63));
        slots.put(PieceSlot.TORSO, new Rect(30, 43, 50, 63));
        slots.put(PieceSlot.LEFT_ARM, new Rect(51, 43, 71, 63));
        slots.put(PieceSlot.RIGHT_LEG, new Rect(19, 65, 39, 85));
        slots.put(PieceSlot.LEFT_LEG, new Rect(41, 65, 61, 85));
        return Collections.unmodifiableMap(slots);
    }

    /**
     * Quanto resta la risposta della stazione nella schermata (design M4 §19.3): {@link StationLayout#REPLY_TICKS}
     * tick del client da una vista con un numero nuovo, o fino al clic che manda un numero al server. Nasce con la
     * schermata, dal numero della vista dell'apertura (0 senza risposta), e la schermata non lo rifa' quando cambia la
     * finestra: il gioco richiama allora {@code init()}, e una risposta vecchia tornerebbe.
     */
    static final class ReplyClock {
        /** Il numero dell'ultima risposta vista. */
        private int lastSerial;
        /** I tick che restano alla risposta: mostrata finche' sono positivi. */
        private int ticks;

        /** L'orologio di una schermata che si apre con la vista del numero dato, che non mostra. */
        ReplyClock(int openingSerial) {
            this.lastSerial = openingSerial;
        }

        /**
         * Il numero della risposta della vista mostrata (0 senza risposta): uno diverso dall'ultimo visto la mostra per
         * {@link StationLayout#REPLY_TICKS} tick.
         */
        void see(int serial) {
            if (serial != lastSerial) {
                lastSerial = serial;
                ticks = REPLY_TICKS;
            }
        }

        /** Un tick del client: la risposta perde un tick, se ne ha. */
        void tick() {
            if (ticks > 0) {
                ticks--;
            }
        }

        /** Il clic che manda un numero al server: la risposta se ne va subito. */
        void clear() {
            ticks = 0;
        }

        /** Vero mentre la risposta si mostra. */
        boolean showing() {
            return ticks > 0;
        }
    }

    /** Un rettangolo [x0, x1) x [y0, y1) in pixel dell'interfaccia, relativo all'angolo della schermata. */
    record Rect(int x0, int y0, int x1, int y1) {
        /** Vero se il punto, relativo all'angolo della schermata, sta nel rettangolo. */
        boolean contains(double x, double y) {
            return x >= x0 && x < x1 && y >= y0 && y < y1;
        }

        int width() {
            return x1 - x0;
        }

        int height() {
            return y1 - y0;
        }

        /** Il rettangolo allargato di {@code by} pixel per lato, come il bordo della scelta attorno a un posto. */
        Rect grow(int by) {
            return new Rect(x0 - by, y0 - by, x1 + by, y1 + by);
        }
    }
}
