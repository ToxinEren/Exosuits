# 4b-2 "Verniciare": la schermata della stazione

Codice letto a `a8d3322`. I percorsi Java partono da `src/main/java/com/toxineren/exoframes/`, i test da `src/test/java/com/toxineren/exoframes/`. "Design" è `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`, "pesante" è `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`, "R§" è `docs/superpowers/specs/ricognizioni/2026-12-04-m4b1-codice.md`.

Segni: [letto] con file:riga; [bytecode] letto con `javap`; [misurato] con il comando; [calcolato] con il conto; [dedotto]. In una tabella o in un elenco il segno sta nel titolo o nella frase prima e vale per tutti; dove una riga ne ha uno suo, vale il suo. Gli script delle misure sono in `<scratchpad>/m4b2/schermata/py/`, cartella temporanea. Le coordinate `x0,y0-x1,y1` sono relative all'angolo della schermata, con `x1` e `y1` esclusi. Nello scatto di 960x540 a scala 2 un punto (x, y) sta a (2(82 + x), 2(19 + y)) [calcolato].

## 0. In breve

1. **Tutti i disegni che §5.3 chiede ci sono già** nella texture approvata il 27/11, con la loro costante in `StationLayout`. La texture del gioco è ancora quella, texel per texel. Non serve toccare il generatore. I colori delle tinte li mette il codice con `GuiGraphics.fill`: sarebbe il suo primo uso nella mod.
2. **Tre aspetti non li ha disegnati nessuno**: il predefinito spento, la casella di un preset per uno slot che il preset non tocca, il segno della tinta attuale. I primi due si fanno con pezzi di disegni approvati, ma il proprietario non li ha visti così: serve il suo sì su un'anteprima. Il terzo si può non fare.
3. **La prova del colore è tutta del client**: una seconda `SuitView` con gli stessi pezzi e i colori in prova. Il renderer non cambia. Deve tenere corporatura e luci.
4. **La riga dei costi come nell'anteprima approvata non regge con il gioco in italiano**: i nomi delle tinte restano nella lingua del giocatore, e con "Cost: 1 × " 9 nomi su 16 escono dalla riga (**corretto nella verifica**: l'anteprima non ha il "×", e nella sua forma i nomi che escono sono 5, §4.3).
5. **Le gambe del pesante hanno la zona secondaria** (20 cubi per gamba): "le gambe non hanno un secondario" vale solo per il telaio di oggi.
6. **La tavolozza rompe quattro controlli** in due script degli scatti, non uno: magenta e viola contano come magenta, 560 pixel a tavolozza accesa.
7. §5.3 non chiede nulla su tastiera e narratore. Oggi la schermata non ha né l'una né l'altro, come le schermate del gioco base disegnate a mano.

## 1. La mappa di oggi

### 1.1 Le classi [letto]

| Classe | Righe | Che cosa fa | Punti utili |
|---|---|---|---|
| `client/StationScreen` | 470 | schermata: ordine del disegno, clic, trascinamento, testi, suggerimenti | `Widget` :75-88; stato :90-118; `init` :132-142; `renderBg` :162-179; `renderLabels` :203-214; `drawReply` :222-233; `renderContent` :242-250; `mouseClicked` :262-286; `mouseDragged` :297-306; `mouseReleased` :315-328; `widgetAt` :331-348; `act` :368-383; `send` :390-395; `refresh` :417-426; `drawPreview` :432-440; `tooltip` :448-469 |
| `client/StationLayout` | 914 | rettangoli, disegni, regole pure, senza classi del gioco (la provano i JUnit) | rettangoli :44-123; risposta :126-146; colori :149-166; disegni :192-333; `ButtonState` :357; `suitView` :421; `buttonState` :468; `placeButton` :623; `repairOffReason` :690; `replyLines` :784; `ReplyClock` :854; `Rect` :895 |
| `client/StationFramePanel` | 211 | posti dei pezzi, cella, "All" | "All" :148-157 |
| `client/StationHeader` | 131 | nome, condizione, durata, freccia che smonta | |
| `client/StationRepairPanel` | 215 | riquadro del materiale, "Repair", "All: N" | pulsante :144-150; suggerimenti :156-196 |
| `client/SuitPreview` | 89 | la tuta 3D nel ritaglio | `drawInGui` :66-88 |
| `client/GuiTexture` | 34 | `blit` di un disegno, con la fusione accesa a ogni chiamata | :24-33 |

Nessun widget del gioco base: tutto è disegnato a mano e non c'è nessun `addRenderableWidget` [letto]. Un solo file sa dove stanno le cose, `StationLayout`, e `GuiMapTest` lo confronta con `tools/art/gui_map.json` nelle due direzioni: **le costanti `Sprite` devono restare lì** (`SpriteSheet.constants(StationLayout.class)`, `StationLayoutTest:318`) [letto].

### 1.2 I rettangoli riservati alla 4b

`RESERVED_4B` (`StationLayoutTest:69-72`) ne ha ancora nove [letto]:

| Rettangolo | Che cos'è | Con la 4b-2 |
|---|---|---|
| 81,73-143,85 e 145,73-207,85 | regioni, 62x12 | entrano in `StationLayout` |
| 81,88-191,110 | tavolozza: 16 riquadri 12x10, passo 14 e 12 | entra |
| 193,88-207,110 | predefinito, 14x22 | entra |
| 177,140-240,149 | etichetta dei preset | entra |
| 177,150-301,166; 177,168-301,184; 177,186-301,202 | righe dei preset | entrano |
| 81,113-171,131 | moduli | **resta riservato a M5** (D1): l'elenco va rinominato e tiene solo questo |

Le parti di una riga k (y0 = 150 + 18k), da `tools/art/gui_layout.py:73-87` [letto]: numero (177, y0+4); striscia 74x10 in (184, y0+3); dodici caselle 5x8 in (185 + 6i, y0+4), primario e secondario di elmo, torso, braccio sinistro, braccio destro, gamba sinistra, gamba destra; applica 261..279 e salva 283..301, alti 16. La tinta i sta in (81 + 14·(i % 8), 88 + 12·(i / 8)) (:66-70).

Lo sfondo cuoce già la vaschetta 80,87-208,111 attorno a tavolozza e predefinito, le scanalature sotto le prime due righe dei preset e la vaschetta dei costi (`tools/art/gui_officina.py:132, 148-151`) [letto]. Della terza riga non cuoce nulla.

### 1.3 I clic [letto]

- Ogni tasto premuto su un widget, anche spento, resta della schermata fino al rilascio (`widgetButtons`, un bit per tasto) e non va al gioco base; solo il sinistro agisce.
- `act` chiede a una funzione pura di `StationLayout` il numero del pulsante; vuoto vuol dire che non si manda nulla (widget spento).
- `send` chiama prima `menu.clickMenuButton` sul client, che predice solo la scelta (0-7) e accetta ogni numero della tabella (`station/StationMenu.java:333-343`), poi manda il pacchetto del gioco base e toglie subito la risposta mostrata.
- I numeri della 4b-2 sono già decodificati (`core/station/StationAction.java`): 32-47 primario, 48 primario del livello, 64-79 secondario, 80 secondario del livello, 96-98 applica, 100-102 salva. Il server oggi li ignora (`station/StationActions.java:107-109`, `handled` :244-249).
- Al server passa **una scrittura per tick per menu**; la seconda si scarta in silenzio (`THROTTLED`, :111-113).
- `Widget` e `leftPressed` non hanno un indice: per 16 tinte e 3 righe servono, sia per sapere quale è premuto sia per sapere quale è sotto il mouse.

### 1.4 I suggerimenti [letto]

`renderContent` li disegna solo con il **cursore vuoto**, e li mette dove li mette il gioco base. Un pulsante spento ha per suggerimento la ragione (`repairOffReason`), o niente se non c'è nulla da fare. "Drag to rotate" compare sopra l'anteprima quando non si sta girando.

### 1.5 La riga dei costi e le risposte

- `COST_ROW` 177,205-307,224 (`StationLayout:123`), vaschetta cotta, interno 178,206-306,223, 128x17. Nello scatto `260x38+518+448`.
- Oggi ci scrive solo `drawReply`: x 179, una riga a y 210 o due a 206 e 215, a capo per parola in 127 pixel di avanzamento (126 visibili), al più due righe e poi "..." [letto, :126-146 e :784-819].
- La risposta si mostra 60 tick da un numero di serie nuovo, o fino al clic che manda un numero. L'orologio nasce con la schermata e `init()` non lo tocca [letto, `StationScreen:111, 141`].
- §19.3: **vince la risposta**, per i suoi 60 tick o fino al clic che la toglie; poi tornano i costi dell'azione sotto il mouse. In codice: in `renderLabels`, se `replyClock.showing()` si disegna la risposta, altrimenti la riga dei costi del bersaglio.
- `renderLabels` ha la posa già spostata sull'angolo della schermata, ma riceve il mouse in coordinate assolute: per il bersaglio va tolto `leftPos`, `topPos` [letto].

### 1.6 L'anteprima 3D

`StationLayout.suitView(view)` fa la `SuitView` da stato e colori della vista; un pezzo non verniciato prende i colori di `client/TierPalette`, `8A6F52` e `4A4F55`, uguali per ogni livello e per le due corporature. `SuitPreview.drawInGui` la disegna nel ritaglio 216,18-308,134 all'angolo dato, con i pixel per blocco della corporatura [letto]:

| | Telaio di oggi | Pesante |
|---|---|---|
| pixel per blocco (`BuildLook:42-58`) | 32 | 22 |
| come sta nel ritaglio | intero | intero, alto circa 108 dei 110 pixel sopra i piedi; la cima dell'elmo alla riga 77 dello scatto, il ritaglio comincia alla 74 [letto, pesante :1215] |

- L'angolo resta finché la schermata è aperta: si può girare la tuta e poi provare un colore.
- Mentre si gira, il puntatore può uscire dal ritaglio (comincia a x 216) e passare sopra la tavolozza (finisce a x 207): l'angolo segue la distanza dal punto premuto (`mouseDragged`) [letto].
- `SuitDraw.draw` non lancia mai, e `SuitRendererImpl` non tiene nulla legato alla vista: la mette in un campo per la durata del disegno (:119, :130). **Una vista nuova a ogni fotogramma va bene** [letto].
- **I colori si vedono solo nell'anteprima e nelle strisce dei preset.** Le icone dei pezzi nel pannello del telaio non cambiano: `item/generated` con il solo `layer0`, nessun colore dell'oggetto [letto].

Quanto si vede di ogni regione, in cubi per stato (primario / secondario / neutro) [misurato, conto dei cubi nelle due geometrie; i quattro stati sono uguali]:

| | Elmo | Torso | Ogni braccio | Ogni gamba |
|---|---|---|---|---|
| oggi | 6 / 2 / 5 | 33 / 17 / 7 | 4 / 4 / 0 | 77 / **0** / 0 |
| pesante | 12 / 35 / 6 | 71 / 26 / 1 | 22 / 7 / 2 | 32 / **20** / 0 |

### 1.7 Che cosa manca alla vista per disegnare

`core/station/StationView` ha pezzi con i loro colori, scelta, `free`, risposta, corporatura (:52-54). La schermata ha bisogno in più di: i sedici conti delle tinte, i due costi per regione, i tre preset (o vuoto), il segno "preset in sola lettura" [dedotto da §5.3, §5.5 e §5.10].

### 1.8 Dove mettere il codice nuovo [dedotto]

- **`StationLayout`** è già a 914 righe: ci vanno solo i rettangoli nuovi (le costanti dei disegni ci sono). Le regole nuove in una classe pura a parte, con il suo JUnit: bersaglio nel punto (x, y), numero del pulsante o vuoto, righe dei costi, `SuitView` in prova.
- **Due pannelli** come `StationRepairPanel`: uno per regioni, tavolozza e predefinito, uno per i preset.
- **Un bersaglio con indice**, per esempio `record Target(Widget widget, int index)`, al posto del solo `Widget` anche in `leftPressed`.
- **Un piano solo**: la regola del core che dice quali regioni cambiano e quanto costano serve al server per pagare, alla riga per i numeri e all'anteprima per i colori, come `RepairRule` fa oggi per i due lati. Deve dare i cambi anche quando non si può pagare, perché la prova si vede lo stesso.
- **La regione scelta** è un campo della schermata: nasce "Primary", e `init()` non la azzera (il gioco lo richiama a ogni cambio della finestra), come fa già l'orologio della risposta.

## 2. I disegni

### 2.1 Che cosa serve e che cosa c'è

Tutto ciò che segue è nella texture del gioco (`textures/gui/station.png`), nella mappa e in `StationLayout` [letto]. Il proprietario ha approvato le anteprime il 27/11 (`tools/art/README.md:625`), e la texture del gioco è uguale all'immagine approvata `schermata-texture.png` in tutti i 98752 texel non trasparenti, tranne i 196 coperti dai numerini scritti sopra i dieci gruppi [misurato, `py/approvata.py`].

| Serve | Disegno | u,v e grandezza | `StationLayout` | `gui_map.json` | Si disegna in |
|---|---|---|---|---|---|
| regione normale, sopra, scelta, spenta | `REGIONE_NORMALE`, `_SOPRA`, `_PREMUTO`, `_SPENTO` | 318,68 / 80 / 92 / 104, 62x12 | :236-242 | :27-30 | angoli delle regioni |
| cornice di una tinta | `TINTA` | 318,140, 12x10 | :308 | :63 | sopra il colore pieno |
| tinta spenta (velo) | `TINTA_SPENTA` | 332,140, 12x10 | :310 | :64 | sopra la cornice |
| tinta sotto il mouse (anello di rame) | `TINTA_SOPRA` | 486,92, 14x12 | :284 | :51 | un pixel fuori |
| predefinito, due finestre | `PREDEFINITO` | 346,140, 14x22 | :312 | :65 | 193,88 |
| predefinito sotto il mouse | `PREDEFINITO_SOPRA` | 362,140, 16x24 | :314 | :66 | 192,87 |
| fondo dei dodici colori | `PRESET_COLORI` | 380,140, 74x10 | :316 | :67 | 184, y0+3 |
| preset vuoto (tratteggio) | `PRESET_VUOTO` | 380,152, 74x10 | :318 | :68 | 184, y0+3 |
| applica, quattro stati | `APPLICA_*` | 457,2 / 18 / 34 / 50, 18x16 | :218-224 | :18-21 | 261, y0 |
| salva, quattro stati | `SALVA_*` | 477,2 / 18 / 34 / 50, 18x16 | :226-232 | :22-25 | 283, y0 |
| vaschette e scanalature | cotte nello sfondo | — | `FONDO` | :102, 111-112, 116-118 | — |

`FRECCIA_SINISTRA_SOPRA` e `FRECCIA_DESTRA_SOPRA` (:278-280) ci sono e nessuno le usa: non sono di questo pezzo.

### 2.2 I colori che mette il codice

- Tinta: si riempie tutto il riquadro 12x10, poi `TINTA`, poi il velo se serve, poi l'anello. Predefinito: primario in 194,89-206,99, secondario in 194,100-206,109, poi `PREDEFINITO`. Preset: prima `PRESET_COLORI`, poi le caselle 5x8. È l'ordine delle anteprime approvate (`tools/art/preview/gui_preview.py:215-332`) [letto].
- **Nessun `GuiGraphics.fill` nella mod oggi** [letto]. `fill(int, int, int, int, int)` ha la stessa firma sui quattro jar, vuole l'alfa (`0xFF000000 | rgb`), e scarica subito: l'ordine riempi-poi-disegna regge. Dopo un riempimento la fusione è spenta, ma `GuiTexture.blit` la riaccende da sé [bytecode].
- **I sedici colori non vanno in `StationLayout.ALL_COLOURS`** (:165): `noScreenColourIsMagentaForTheChecks` (`StationLayoutTest:299-310`) rifiuta ogni colore "magenta", e `C74EBD` e `8932B8` lo sono.
- Un preset salva "colore del livello", non un numero: la casella va riempita con il colore del livello del pezzo montato ora in quello slot, o del Rottame se è vuoto. Oggi è lo stesso per ogni livello [dedotto].

### 2.3 Che cosa manca, e il sì che serve [letto l'elenco dei 68 disegni; dedotto il resto]

| Manca | Con che cosa si fa | Serve il sì? |
|---|---|---|
| **predefinito spento** (cella, slot vuoto) | il velo `TINTA_SPENTA` due volte, in 194,89 e 194,100: resta dentro le due finestre [calcolato; visto in una composizione] | sì: disegno approvato, uso nuovo |
| **casella di uno slot che il preset non tocca** | un ritaglio 5x8 del tratteggio di `PRESET_VUOTO`, alla stessa altezza e colonna. Senza, la casella resta del fondo `18191D`, che accanto al nero `1D1D21` non si distingue [misurato sui pixel della texture] | sì: come sopra |
| **segno della tinta attuale** | niente nella texture. `SCELTA` è un anello 22x22 per i posti, non va bene | no, se non si fa: lo dicono l'anteprima e "Nothing to change" |
| **tinta premuta** | niente. Non serve: il clic si sente e la riga cambia | no |
| parole nuove della riga dei costi (§4.3) | testo, non disegno | no, ma è diversa da quella che ha visto: conviene dirglielo |

Composizioni di prova, fatte con i disegni veri della texture e il font del gioco sopra due scatti veri (non sono scatti): `<scratchpad>/m4b2/schermata/img/`, file `pesante.png`, `forma-a.png`, `forma-b.png` (la riga proposta), `spenta.png` (tutto spento), `striscia.png` (casella non toccata, scura e tratteggiata). Possono servire da base per l'anteprima da mostrare.

### 2.4 Confronto con le anteprime del 27/11

`docs/superpowers/specs/anteprime/2026-11-27-m4d-grafica/schermata-960x540.png` e `schermata-640x480.png` mostrano tutti i widget di §5.3 [letto, viste]: Primary premuto, sedici tinte con il velo su quelle che mancano, anello sulla rossa, predefinito a due finestre, due preset pieni e uno vuoto con applica spento, due righe dei costi. Differenze con ciò che si costruisce:

- le parole sono in italiano: vale §19.7, solo inglese;
- il **suggerimento della tinta ha tre righe** ("Tinta rossa / Primario del torso / Clic: 1 tinta (ne hai 4)"), che né §5.3 né §5.16 chiedono, e copre metà tavolozza e le gambe nell'anteprima;
- le etichette dei pulsanti sono bianche con l'ombra; il gioco dalla 4b-1 le scrive in `E6E6E6` senza ombra (`StationRepairPanel:144-150`);
- nessuna anteprima mostra il pesante con questi widget, né la cella scelta, né un preset con slot non toccati.

## 3. Il colore in prova

### 3.1 La regola

A ogni fotogramma la schermata calcola il bersaglio sotto il mouse. Se è una tinta, il predefinito o "applica", disegna una seconda `SuitView`: gli stessi pezzi e stati, con i colori cambiati nelle regioni che l'azione cambierebbe. Altrimenti disegna quella vera. Serve al client, e ce l'ha già o arriva con la vista: colori e livelli dei pezzi, scelta (predetta dal client), regione, tabella dei sedici RGB, `TierPalette`, quali slot hanno un secondario [dedotto].

Quattro condizioni:

1. **`new SuitView(pezzi, suit.build(), suit.lit())`.** Il costruttore con i soli pezzi è il telaio di oggi a luci accese (`SuitView:39-41`): sul pesante mostrerebbe l'altra tuta. Lo dice anche pesante §13, :994 [letto].
2. **Spenta mentre si gira** (`rotating`): il puntatore può passare sulla tavolozza, e la tuta cambierebbe colore a ogni tinta.
3. **Accesa anche per le tinte con il velo**: §5.4, "si paga solo cliccando: il colore si vede prima".
4. **Accesa anche con un oggetto sul cursore**, come la riga dei costi: chi prende le tinte con il cursore vede "you have 0", perché il cursore non conta mai (§19.4, scelta 14).

All'apertura il gioco mette il puntatore al centro della finestra [bytecode, `MouseHandler.releaseMouse`], cioè nel punto (158, 116), nello spazio vuoto dei moduli [calcolato]: nessun colore parte da solo.

### 3.2 Quando se ne va, e che cosa fa la risposta del server [dedotto dal codice di §1.3 e §1.5]

| Momento | Che cosa si vede |
|---|---|
| il mouse lascia la tinta | la tuta vera, nello stesso fotogramma. Fra una tinta e l'altra ci sono 2 pixel vuoti: un lampo di un fotogramma, che si evita dando a ogni tinta la sua zona 14x12 |
| clic, il server accetta | arriva una vista con quei colori: con il mouse fermo la tuta **non cambia**. Lo dicono il suono, il conto e la riga, che passa a "Nothing to change". Nessuna risposta scritta, come per montare e riparare |
| clic, il server rifiuta | nella riga la risposta (`missing`, `not_a_dye`, `failed`) per 60 tick; il colore in prova resta finché il mouse è lì, poi torna quello vero |
| clic e mouse via prima della risposta | per un andata e ritorno si rivede il colore vecchio. Da accettare: predire il colore vorrebbe uno stato in più da disfare |
| un altro cambia il telaio | la prova si rifà sulla vista nuova da sola, perché nasce a ogni fotogramma |
| `init()`, finestra ridimensionata | nulla da conservare, tranne la regione |

### 3.3 Il preset [dedotto da §5.4 e §5.10]

Uguale, passando su "applica" (non sulla striscia: §5.4 dice "applica"). Per ogni slot che ha una coppia e un pezzo montato: il primario, e il secondario dove la corporatura ce l'ha. Un colore che nessuna tinta fa si può mostrare lo stesso; è il clic che si rifiuta. Su "salva" nessuna prova: dopo il clic cambia la striscia.

### 3.4 I suggerimenti coprono la tuta

Con il posizionatore del gioco base (mouse + (12, −12), uguale sui quattro jar [bytecode]) una riga di suggerimento copre [calcolato]:

| Bersaglio | Copre |
|---|---|
| "Gray Dye" (tinta 7) | 31x16 dell'anteprima |
| "Red Dye" (tinta 14) | 11x16 dell'anteprima, 29x16 della tavolozza |
| "Light Gray Dye" (tinta 8) | 82x16 della tavolozza |
| predefinito | 51x16 dell'anteprima con "Tier color" (**corretto nella verifica**: 57x16 è con "Tier colour") |
| "Secondary" spento, "Legs have no…" | 92x16 dell'anteprima (a 320x240 si ribalta e non copre nulla) |
| applica, solo il titolo | il pulsante "salva" della riga |
| salva | numero, striscia e "applica" della sua riga, e parte dell'inventario (non a 960x540 di interfaccia, dove sta a destra) |
| applica con sei tinte elencate | anche i 29 pixel a destra della riga dei costi, 85 a 320x240 |

Consiglio: **nessun suggerimento su tavolozza e predefinito**, le parole vanno nella riga dei costi. In alternativa `renderTooltip` con un `ClientTooltipPositioner` proprio (stessa firma sui quattro jar [bytecode]) lo può mettere sempre sotto la tavolozza, nello spazio dei moduli.

### 3.5 Come si prova nel client vero [dedotto]

Con la tavolozza a 960x540: centro della tinta i in (338 + 28·(i % 8), 224 + 24·(i / 8)), quindi rossa (506, 248) e magenta (394, 224); predefinito (564, 236); Primary (388, 196); Secondary (516, 196); applica (704, 354 + 36k); salva (748, 354 + 36k) [calcolato].

1. Puntatore neutro, scatto; puntatore sulla rossa, scatto: nel ritaglio `184x232+596+74` molti pixel diversi, e il server ha ancora la tinta.
2. Clic, `execute` controlla la tinta presa, scatto senza muovere il mouse: **0 pixel diversi nel ritaglio**.
3. Puntatore neutro, scatto: ancora 0. Il colore ora è vero.

Con la magenta il comando `magenta` che c'è già misura la prova nel ritaglio senza inventare una misura nuova. **Corretto nella verifica**: solo finché la sua soglia resta 0,45. Con 0,30, il rimedio di colori.md §4.5 e prove.md §3.3, la tinta magenta gli dà 0 pixel [misurato sull'anteprima], e la prova si fa con `colore`, lime e blu (colori.md §4.6).

### 3.6 Quando un widget è spento, e che cosa dice [dedotto da §5.3, §5.10, §19.4 e dalle decisioni di §7]

Un widget spento non manda nulla e il clic resta della schermata, come oggi.

| Widget | Spento quando | Suggerimento |
|---|---|---|
| Primary | cella, slot vuoto, "All" senza pezzi | nessuno |
| Secondary | come Primary; nessun pezzo scelto ha la zona secondaria | solo nel secondo caso, "These legs have no secondary color" |
| tinta (velo) | come Primary; tinte che non bastano, fuori dalla creativa | nessuno: lo dice la riga, in rosso |
| predefinito | come Primary | nessuno |
| applica | nell'ordine: preset vuoto; nulla da cambiare, anche per il telaio nudo; un colore da cambiare che nessuna tinta fa, fuori dalla creativa; tinte che non bastano | "Preset 3 is empty"; "Nothing to change"; "The preset has a color no dye makes"; il titolo e le tinte, in rosso quelle che mancano |
| salva | preset in sola lettura; telaio nudo | "Presets are read-only on this server"; "No pieces to save" |

Una tinta o un predefinito già dati a tutte le regioni scelte restano accesi, ma il clic non manda nulla (decisione 4).

## 4. Le parole

### 4.1 Come sono misurate

Larghezza visibile: somma degli avanzamenti dei glifi del font del gioco (colonna piena più a destra + 1, spazio 4) meno l'ultimo pixel vuoto, come R§5.6 [misurato, `py/larghezze.py`]. Controllo: 16 valori già noti su 16 uguali; fra 1.20.1 e 1.21.1 nessun avanzamento diverso. `font.width` dà un pixel in più. Nella riga dei costi stanno 126 pixel visibili.

### 4.2 I nomi delle tinte, dal gioco base [misurato]

| | Inglese | Italiano | | Inglese | Italiano |
|---|---|---|---|---|---|
| bianco | 45 | 84 | grigio chiaro | **73** | **116** |
| arancione | 57 | 102 | ciano | 45 | 78 |
| magenta | 61 | 92 | viola | 54 | 75 |
| azzurro | 70 | 94 | blu | 42 | 67 |
| giallo | 51 | 78 | marrone | 51 | 94 |
| lime | 41 | 69 | verde | 51 | 82 |
| rosa | 40 | 76 | rosso | 39 | 82 |
| grigio | 45 | 80 | nero | 47 | 76 |

La mod parla solo inglese, ma i nomi degli oggetti del gioco restano nella lingua del giocatore (§19.7). Su 129 lingue misurabili, il nome da solo passa 126 pixel in 11; con "Cost: 1 " davanti in 91, con "Cost: 1 × " in 106 [misurato]. Il nome si prende dalla chiave del gioco base, `item.minecraft.<nome>_dye`, con il nome di `DyePalette`. **Corretto nella verifica**: qui c'era `DyeItem.byColor(DyeColor.byId(i)).getDescription()`. Si compila sui quattro jar, ma rende l'ultimo `DyeItem` creato per quel colore: con una mod che aggiunge una sua tinta può scrivere il nome di quella [bytecode: il costruttore di `DyeItem` fa `ITEM_BY_COLOR.put(colore, this)`, sui quattro]. Così anche server.md §3.3 e dati.md §5.1.

### 4.3 La riga dei costi: due forme [misurato; il consiglio è dedotto]

**A, quella dell'anteprima approvata con il "×" in più**: "Cost: 1 × Red Dye" / "You have 4". **Corretto nella verifica**: l'anteprima dice "Costo: 1 Tinta rossa" / "Ne hai 4", senza "×" [letto: `docs/superpowers/specs/anteprime/2026-11-27-m4d-grafica/schermata-960x540.png`, `tools/art/preview/gui_preview.py:320`]. In quella forma, "Cost: 1 Red Dye", i nomi italiani che escono sono 5 su 16 e in inglese il peggiore è 111 [misurato]; i numeri qui sotto valgono con il "×". In inglese sta (al peggio 121 con una cifra, 127 con due). Con il gioco in italiano 9 nomi su 16 vanno a capo e tolgono il posto alla seconda riga.

**B, consigliata**: riga 1 il nome da solo; riga 2 il conto, `TEXT_DIM`, rosso `FF5555` quando non basta. Un nome italiano non esce mai (al più 116); il conto più lungo possibile per una tinta, "Cost: 384, you have 2304", è 125.

| Sotto il mouse | Riga 1 (y 206) | Riga 2 (y 215) |
|---|---|---|
| tinta che si può pagare | Red Dye | Cost: 1, you have 4 |
| tinta che non basta | Red Dye | Cost: 6, you have 3 (rosso) |
| tinta già data a tutte le regioni scelte | Red Dye | Nothing to change |
| tinta in creativa; con costo 0 in config | Red Dye | Free in creative; Free |
| predefinito | Tier color | Free (o Nothing to change) |
| applica | Preset 1 | Dyes: 10; in rosso Dyes: 10, you lack 2; Free in creative; Nothing to change |
| Repair, Max | Iron Ingot | Cost: 3, you have 12 (oltre 999 unità, solo con una config estrema, non sta: resta "Cost: 999+", 51) |
| salva, regioni, cella o slot vuoto scelti | — | — |

"Dyes: 10" evita il plurale. Quali tinte vuole un preset lo dice il suggerimento di "applica", una riga per tinta, in rosso quelle che mancano. Il costo di "Repair" e "Max" nella riga: §5.3 dice "il costo dell'azione sotto il mouse", e nessuno scatto di oggi ha il puntatore lì.

Conti massimi [calcolato]: una tinta su "All" 6 regioni, un preset 10 (oggi) o 12 (pesante); con la config a 64, 384, 640 e 768. Nell'inventario ne stanno 2368 (37 posti da 64).

### 4.4 Tutti i testi [misurato]

Le chiavi sono `gui.redstone_exoframes.station.*` se non è scritto altro. "Nuova" vuol dire non prevista da §5.16. Limite "—": sta in un suggerimento.

| Chiave | Testo | Pixel | Posto e limite |
|---|---|---|---|
| `primary` | Primary | 37 | regione, 60 |
| `secondary` | Secondary | 53 | regione, 60 |
| `presets` | Presets | 39 | 177,140, 63 |
| `preset_empty` | empty | 27 | striscia, da x 189, 69 |
| (cifra, senza chiave) | 1, 2, 3 | 5 | numero, 6 |
| `repair_all` (cambia) | Max: %s | 29, 35, 47 (3, 24, 999+) | pulsante da 59, 57 |
| `tier_colour` | Tier color | 50 | costi, 126 |
| `cost_have` (nuova) | Cost: %s, you have %s | 95-125 | costi, 126 |
| `no_cost` (nuova) | Free | 23 | costi, 126 |
| `free` (c'è) | Free in creative | 81 | costi, 126 |
| `no_change` (nuova) | Nothing to change | 89 | costi, 126 |
| `preset` (nuova) | Preset %s | 43 | costi, 126 |
| `dyes` (nuova) | Dyes: %s | 41 (47 con tre cifre) | costi, 126 |
| `dyes_lack` (nuova) | Dyes: %s, you lack %s | 99 (117) | costi, 126 |
| `amount` (nuova) | %s × %s | 59-93 | — ("applica", "Repair") |
| `preset_apply` | Apply preset %s | 74 | — |
| `preset_save` | Save the frame's colors to preset %s | 183 | — |
| `preset_replaces` (nuova) | Replaces its colors | 97 | — (seconda riga di "salva" su un preset pieno) |
| `preset_none` (nuova) | Preset %s is empty | 87 | — ("applica" spento) |
| `nothing_to_save` (nuova) | No pieces to save | 89 | — ("salva" spento sul telaio nudo) |
| `presets_read_only` | Presets are read-only on this server | 194 | — |
| `no_secondary` | Legs have no secondary color yet | 176 | — (vedi decisione 6: meglio "These legs have no secondary color", 187) |
| `cost` (cambia) | Cost: %s × %s | 99 con Iron Ingot | — |
| `missing` e `message.…station.missing` (cambiano) | You need: %s × %s | 119 Black Dye, 145 Light Gray Dye, 123 Iron Ingot | risposta: una o due righe. Con le tinte due bastano in 121 lingue su 129 (120 da 100 unità in su); nelle altre 8, russo compreso, la seconda finisce con "..." [misurato]. **Corretto nella verifica**, era 122: la regola della mod (`client/StationLayout.java:784-819`) spezza anche una parola sola più larga della riga |
| `message.…station.not_a_dye` | The preset has a color no dye makes | 189 | risposta, due righe: "The preset has a color" / "no dye makes" |
| `tooltip.redstone_exoframes.station.what` | Repairs, paints and fits the pieces of a placed exoframe | 285 | suggerimento dell'oggetto; sta anche a 320 pixel |

Ogni chiave nuova va in `StationTexts.KEYS` (:104-108), che un test in mondo confronta con il file di lingua (`ChargerGameTests:331`); `station.what` in testa a `StationItem.TOOLTIP_KEYS` (:21-23), dove il Javadoc dice "due righe".

**"color" o "colour"**: il design scrive "colour", il gioco base "Gray Dye" e "Color: %s". Il file di oggi mescola ("still holds armor", ma `:93` "Holds armour"). Consiglio l'americano nei testi, che sta accanto ai nomi del gioco; le chiavi restano come nel design.

### 4.5 L'etichetta di uno dei due "All" [misurato]

"All" sta nel pulsante da 30x16 accanto alla cella e sceglie tutti i pezzi; "All: N" in quello da 59x16 e ripara fino al massimo. Spazio interno 28 e 57.

| Candidata | Al posto di | 3 / 24 / 999+ | Sta |
|---|---|---|---|
| **Max: %s** | All: %s | 29 / 35 / 47 | sì, la consiglio |
| Full: %s | All: %s | 29 / 35 / 47 | sì |
| Suit | All | 17 | sì |

Altre misurate: Fill 25 (43 con 999+), Whole 26; non stanno Pieces 31, "To max: 999+" 63, "Restore: 999+" 69. Perché "Max": "All" sceglie davvero tutti i pezzi, e l'intestazione dice "All pieces"; a mentire è "All: N", che con un pezzo scelto ripara quello solo, fino al massimo.

Da ritoccare con l'etichetta: il Javadoc di `StationTexts:48`; `README.md:11, 43`; `docs/compat.md:253, 262, 278, 280`; `tools/client/README.md:163, 179, 181, 189, 197`; i commenti di `m4b_shots.sh` (:4, 33, 40, 47, 108, 144, 322) e di `m4a_shots.sh` (:44, 170); le checklist `m4b1-riparare.md` (26 righe), `m4a-stazione.md:71-72`, `m4p2-pesante-banco-e-stazione.md:177, 214, 219` [misurato, `grep`]. Le checklist non si rinumerano: una nota in testa. Nessun test Java legge questi testi [letto].

### 4.6 Un numero davanti al nome di un oggetto (§20)

Consiglio **"2 × Iron Ingot"**: l'HUD scrive già "×3" per le celle di scorta (`client/SuitHud.java:55`), non chiede il plurale e vale in ogni lingua. Alternative: "2x Iron Ingot"; "Iron Ingot x2", la forma del gioco base (`container.shulkerBox.itemCount` su 1.21.1, " x" scritto nel codice su 1.20.1 [bytecode]).

Dove cambia: `cost`, `missing`, `message.…missing`, e il letterale `plan.units() + " "` di `StationRepairPanel:193-195`. "+90 points, 2 × Iron Ingot" è 129, in un suggerimento. Gli argomenti di una risposta sono solo ASCII (`StationView:147`), ma "×" sta nel testo della chiave, e il file di lingua ha già "…" [letto].

## 5. Tastiera, narratore, scale, finestre piccole

**Che cosa chiede §5.3**: solo la grandezza, 316x232 in almeno 320x240. Su tastiera e narratore non dice nulla, e nessun altro documento lo fa [letto].

**Tastiera** [bytecode, quattro jar]: Esc e il tasto dell'inventario chiudono; Tab e le frecce cercano fra i widget registrati, che qui non ci sono, e non fanno nulla. I numeri della barra valgono per lo slot sotto il mouse.

**Narratore** [bytecode, quattro jar]: legge il titolo e "Use mouse cursor or Tab button to select element", che qui è falso. Le schermate del gioco base disegnate a mano (`StonecutterScreen`, `LoomScreen`, `EnchantmentScreen`, `CartographyTableScreen`) fanno lo stesso: 0 widget, 0 aggiunte. Se si vuole di più, `updateNarrationState(NarrationElementOutput)` ha la stessa firma sui quattro jar e può leggere le righe del bersaglio sotto il mouse, senza differenze di versione. Consiglio: dichiararlo in `docs/compat.md`, "Limiti noti e rinvii", dove oggi non c'è.

**Rotella**: non usarla per scorrere le tinte. `mouseScrolled` ha tre argomenti su 1.20.1 e quattro su 1.21.1 [bytecode].

**Scale** [calcolato da `Window.calculateScale`, bytecode]: interfaccia, e fra parentesi l'angolo della schermata.

| Finestra | Scala 1 | 2 | 3 | 4 | Auto |
|---|---|---|---|---|---|
| 640x480 | 640x480 (162,124) | 320x240 (2,4) | come 2 | come 2 | 2 |
| 854x480 | 854x480 (269,124) | 427x240 (55,4) | come 2 | come 2 | 2 |
| 1280x720 | 1280x720 (482,244) | 640x360 (162,64) | 427x240 (55,4) | come 3 | 3 |
| 1920x1080 | 1920x1080 (802,424) | 960x540 (322,154) | 640x360 (162,64) | 480x270 (82,19) | 4 |

A scala 1 una tinta è 12x10 pixel veri. A 320x240 i suggerimenti di "applica" si ribaltano a sinistra e coprono la striscia.

**Che cosa devono fare i widget nuovi** [dedotto]:

- stare nei rettangoli di §1.2: la schermata non cresce, quindi le scale non aggiungono vincoli;
- misurare ogni scritta con `font.width`, mai con un numero fisso: con un'altra lingua o con il font Unicode le larghezze cambiano, e una riga che non sta si taglia con la regola delle risposte;
- non perdere la regione quando cambia la finestra, e rifare il resto dalla vista;
- restare senza tasti propri e senza rotella, e lasciare al gioco base Esc e il tasto dell'inventario;
- se si narra, leggere le stesse due righe della riga dei costi, così le parole nascono in un posto solo.

**Due casi in cui la schermata non sta** [calcolato]. Sono limiti della 4a, non di questo pezzo:

- una finestra più piccola di 320x240 pixel veri;
- "Force Unicode Font" con una scala dispari: il gioco la alza di uno dopo il controllo. 1280x720 in Auto diventa 4, cioè 320x180: l'angolo va a y −26, il titolo e **la riga dei costi escono** (179-198 su 180), mentre la tavolozza si vede ancora. Lo stesso a 1366x768 e 1024x768. Rimedio del giocatore: una scala pari scelta a mano.

## 6. Che cosa si rompe nelle prove di oggi [letto; i numeri calcolati]

| Dove | Che cosa succede |
|---|---|
| `StationLayoutTest:69-72, 139-147` | `RESERVED_4B` vieta ogni widget nei nove riquadri: tiene solo i moduli; i nuovi entrano in `table()` |
| `GuiMapTest:42-43, 88-103` | i cinque nomi di `BACKGROUND_ONLY` passano in `matched()`; l'elenco resta vuoto |
| `m4a_shots.sh`: `anteprima` (:371-378), `rotazione` (:380-390), `smontaggio` (:400-409) | vogliono il magenta di tutta la schermata uguale a quello del ritaglio: **falliscono** |
| `m4p2_shots.sh`: `anteprima` (:347-349) | lo stesso, a ogni angolo |

La tavolozza aggiunge 280 pixel per il magenta e 280 per il viola, 560 a tavolozza accesa (gli script girano in creativa) e 320 con il velo; il rosa no [calcolato dalla texture con la regola di `StationLayoutTest:870`]. Un preset salvato con quei colori ne aggiunge altri. Correzione proposta: misurare anche la vaschetta `256x48+324+212` e volere schermata = ritaglio + vaschetta. Il commento di `m4a_shots.sh:114` ("nessun colore della schermata è magenta") diventa falso.

Gli altri controlli non cambiano: ogni scatto misurato ha il puntatore in (10, 10), tranne `prima-della-risposta`, `risposta` e `risposta-finita`, che lo hanno sul posto dell'elmo. Vanno rifatti gli scatti di riferimento con la schermata, in `m4a-screenshot/`, `m4b-screenshot/` e `m4p2-screenshot/`.

## 7. Decisioni, con il consiglio [dedotto]

1. **Riga dei costi**: forma B (§4.3). Con A 9 nomi italiani su 16 escono.
2. **Suggerimenti su tavolozza e predefinito**: nessuno. Coprono la tuta che si sta provando, e la riga dice già tutto.
3. **Quando una tinta è spenta**: quando non basta per l'azione (conto minore di regioni che cambiano × costo). È il principio di §19.4, scelta 4: un pulsante è spento quando il clic non farebbe nulla. Per riparare vuol dire conto a 0, perché si ripara fin dove si arriva; verniciare è tutto o niente (§5.9), quindi conta il costo intero. Il testo di §5.3 ("se il giocatore non ha quella tinta") coincide solo con un pezzo e costo 1.
4. **La tinta che c'è già**: accesa, il clic non manda nulla, la riga dice "Nothing to change". Il velo direbbe che non la si ha.
5. **Etichetta**: "Max: %s". **Numero**: "2 × Iron Ingot".
6. **Secondario delle gambe**: per corporatura, `hasSecondary(slot, build)`, acceso sul pesante. È la regola già scritta nel design: le gambe non ce l'hanno "finché le loro ossa `_p2` non hanno cubi" (§8, scelta 28), e sul pesante li hanno. Pesante §7, :524, lascia la scelta al piano della 4b-2. Va detta al proprietario, che alla domanda 6 ha risposto "fai tu per me è uguale" quando il pesante non c'era. Tenerlo spento lascerebbe 40 cubi del pesante per sempre del colore del livello. Il testo del pulsante spento diventa "These legs have no secondary color".
7. **Regione con una gamba del telaio di oggi**: si mostra e si usa Primary, e la scelta di prima torna con il pezzo dopo. Con "All" Secondary è acceso se almeno un pezzo montato ce l'ha.
8. **Cella, slot vuoto, o "All" senza pezzi**: regioni, tavolozza e predefinito spenti, anche in creativa, nessuna prova, nessun costo. È la regola che §20 ha già fissato per il riquadro del materiale: la scelta vince su "in creativa mai spento".
9. **Salva sul telaio nudo**: spento. Preso alla lettera §5.10 sostituirebbe il preset con uno vuoto, gratis e senza avviso.
10. **Salva su un preset pieno**: nessuna conferma, ma una seconda riga nel suggerimento, "Replaces its colors".
11. **Predefinito spento e casella non toccata**: velo e tratteggio già approvati (§2.3), dopo il sì del proprietario.
12. **Costi di "Repair" e "Max" nella riga**: sì, con la stessa funzione.
13. **Tastiera e narratore**: limite dichiarato.
14. **Numero di `missing` per le tinte**: quante ne mancano ("Ti manca"), non quante ne servono. Si vede solo da una vista in ritardo.
15. **Ortografia**: americana nei testi.

## 8. Rischi [dedotto]

- **Una prova senza corporatura** mostra il telaio di oggi al posto del pesante, e nessun test di oggi lo vedrebbe: serve un JUnit sulla `SuitView` in prova del pesante, spento e acceso.
- **Client e server che contano in modo diverso** le regioni che cambiano: la riga direbbe un costo e il server ne prenderebbe un altro. Da qui il piano unico nel core (§1.8).
- **Dopo il clic nulla si muove** se il mouse resta lì: senza la riga che cambia sembra che il clic non sia andato.
- **`leftPressed` senza indice**: tre "applica" premuti insieme, o sedici tinte.
- **Le quattro misure del magenta** vanno corrette nello stesso task che disegna la tavolozza, o le sequenze cadono.
- **`StationLayout` che cresce ancora**: a 914 righe, ogni regola nuova lì la rende più difficile da rileggere.
- **Grigio `474F52` e secondario del livello `4A4F55`** quasi uguali: negli scatti misurati non si usa il grigio. **Corretto nella verifica**, qui c'era «usare rosso o magenta»: il rosso entra in `luci` e `braci`, il magenta nella misura `magenta` con la soglia di oggi e in nessuna con 0,30. Si usano lime e blu (colori.md §4.6).

## 9. Sbagliato o non più vero [letto: a sinistra il documento, a destra il codice]

| Dove | Dice | È |
|---|---|---|
| design §5.3, :109 | il gioco garantisce almeno 320x240, "ci sta sempre" | no con un framebuffer più piccolo, né con "Force Unicode Font" e scala dispari (§5) |
| design §5.3 :146, §5.9 "Gambe", §5.10 "Applicare" ("il secondario salvo le gambe"), §5.16 `.no_secondary`, §9 domanda 6 | le gambe non hanno un secondario | vale per il telaio di oggi; il pesante ne ha 20 cubi per gamba e per stato |
| design §5.9 | "elmo 8, torso 68, ogni braccio 16, ogni gamba 0" | solo la geometria di oggi; il pesante 140, 104, 28, 80 |
| design §5.3 :153 | "Costo: 1 Tinta rossa" su una riga | con i nomi nella lingua del giocatore esce (§4.2) |
| design §5.3 :147 | una tinta è spenta "se il giocatore non ha quella tinta" | non copre un conto minore del costo, che con "All" è normale (decisione 3) |
| design §5.3 :155 | "Secondario" 55 su 62 | in inglese "Secondary" 53, "Primary" 37 |
| design §5.4 :159 | la scala con `PoseStack.scale`, firme uguali sulle due versioni | passa da `GuiEntityScale`: su 1.20.1 usa `mulPoseMatrix` (`docs/compat.md:237-241`) |
| design §5.16 :358 | testi in `en_us.json` e `it_it.json` | solo inglese (§19.7) |
| design §9, domanda 16 | "All: N" è largo 59 pixel | 59 è il pulsante; il testo va da 23 a 41 |
| design §19.1 :796, "Resta alla 4b-2" | elenco completo | manca `tooltip.….station.what`, rimandata dal piano della 4b-1 (:490, decisione 15) |
| design §19.1 :796 | il magenta e il viola della tavolozza sono un lavoro "per `arm_measure.sh`" | la misura non cambia; cambiano i verdetti degli script che la usano su tutta la schermata (§6) |
| `docs/memoria/mappa.md:143` | va ristretto il controllo `anteprima` di `m4a_shots.sh` | quattro controlli in due script (§6) |
| R§1.1, R§1.4 | `StationMenu` 435 righe, `StationScreen` 387, `StationLayout` 606 | 485, 470, 914 |
| R§1.2 | il server ignora 24 e 25; "Ripara" e "Tutto" fra i riservati | fatti con la 4b-1; ignorati restano 32-48, 64-80, 96-98, 100-102 |
| R§1.5 :97, :485 e design §19.2, punto 8 (:813) | `BACKGROUND_ONLY` ha sei nomi | cinque: `riga.costi` è passata fra i confrontati con la 4b-1 |
| R§5.1, R§5.6 | risposte sulla barra delle azioni; nella riga dei costi non disegna nessuno | dalla 4b-1 le risposte sono nella riga dei costi |
| `tools/art/README.md:674-675` | la riga dei costi manca a `StationLayout` | c'è dalla 4b-1; con la 4b-2 la frase cade tutta |
| anteprima del 27/11, tinta sotto il mouse | un suggerimento di tre righe | nessun testo di §5.3 o §5.16 lo prevede (§2.4) |

R§5.6 regge nei numeri: 195 per "The preset has a colour no dye makes" e 113 per "You need: 1 Iron Ingot" sono confermati, non più stime.

## 10. Aperto

| Che cosa | Che cosa lo chiude |
|---|---|
| la prova del colore disegna uguale sulle quattro varianti | i tre scatti di §3.5 su ognuna: sopra soglia, poi 0 e 0 |
| i 560 pixel magenta della tavolozza sono calcolati | `magenta` in `256x48+324+212` sul primo scatto con la tavolozza |
| il pesante con un colore in prova si legge a 22 pixel per blocco | uno scatto del pesante con il mouse su una tinta |
| i nomi italiani nella riga | la schermata con il gioco in italiano sul PC: il client delle prove gira in inglese |
| il lampo del colore vecchio con la latenza | clic e mouse via subito su un server lontano |
| che cosa dice davvero il narratore | aprire la stazione con il narratore acceso, sul PC |
| velo sul predefinito, tratteggio nella striscia, riga B, secondario sul pesante | la risposta del proprietario a un'anteprima sola con le quattro cose |
