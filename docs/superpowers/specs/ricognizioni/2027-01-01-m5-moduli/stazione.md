# Moduli, ricognizione: fabbricare, montare, vedere lo stato

Sola lettura sul ramo `m5-moduli` (`1fc3a98`), 1 gennaio 2027. Area: gli oggetti, la stazione, il server, l'HUD e i tasti; non gli effetti nel mondo né i modelli sulla tuta. I percorsi senza altro stanno sotto `src/main/java/…/exoframes/`; GIOCO è il documento di gioco del 4 novembre. Marchi: **[javap]** letto nei jar del gioco e dei loader, **[codice]** nel codice, con file e riga, **[misurato]** fatto girare o contato, **[dedotto]** ragionamento mio. Un file con la riga vale [codice]; proposte e scelte sono mie e non hanno marchio.

## In breve

- **Fabbricare usa quasi solo ciò che c'è**: pulsante numerato, conto dell'inventario, pagamento, consegna e risposta "You need: …" sono quelli di riparazione e vernice. Non scrive il telaio.
- **Montare e togliere** passano da `FrameFitting`, accanto ai pezzi. Manca un metodo che tolga *un* modulo: oggi si tolgono solo tutti quelli di uno slot.
- **Schermata, scelta A**: la striscia dei posti dove M4 l'ha riservata e un pulsante "Craft" che apre una pagina nel pannello centrale. Nessun disegno nuovo in `station.png`; la stessa pagina servirà ai pezzi dei livelli 2-5.
- **Costi, scelta**: una tabella nella config, dietro un tipo puro che domani si può riempire da altrove. Un tipo di ricetta del gioco chiede due cuciture nuove e non sa contare gli ingredienti.
- **Un oggetto per modulo**, pila da 16, nessun dato dentro; si monta solo alla stazione.
- **Da cambiare prima che un modulo sia un oggetto pagato**: oggi al caricamento il server **butta** i moduli fuori regola.
- **N**: un pacchetto come il cambio cella, decide il server. Ciò che serve all'HUD arriva già al client, tranne la ricarica del jetpack.
- **HUD**: cinque riquadri 18x18 riempiono giusti i 98 pixel riservati.
- **Per il proprietario**: su una tuta Rottame i cinque moduli insieme non entrano. Ogni gamba ha un posto, e lo vogliono sia l'onda d'urto sia i servomotori.

## 1. La stazione oggi

**Come un clic diventa un pagamento**

1. Il client trova che cosa c'è sotto il mouse (`StationTarget.at`, puro) e sceglie un numero, o nulla [codice `client/StationTarget.java:58-101`, `client/StationScreen.java:325-349, 419-440`].
2. `send` avvisa il menu del client, che predice solo la scelta, e manda il pacchetto dei pulsanti del gioco [codice `StationScreen.java:447-452`, `station/StationMenu.java:335-345`]. Su 1.20.1 il numero è un byte con segno, su 1.21.1 un intero a lunghezza variabile [javap]: si resta fra 0 e 127.
3. Sul server il gioco controlla id del menu, spettatore e `stillValid`, poi chiama `clickMenuButton`; se torna vero chiama `broadcastChanges` [javap, quattro jar].
4. `StationActions.press` [codice `station/StationActions.java:108-155`]: numero sconosciuto o giocatore morto, niente; una scelta, subito; altrimenti **una scrittura per tick per menu**, telaio **riletto dal registro**, permesso `FramePermissions.canUse`, e l'azione.
5. L'azione che paga (`repair` :183-219; `StationPaint.carryOut`, `station/StationPaint.java:118-149`): un piano puro, il controllo dei conti, **un solo** `updatePlaced`; solo se riesce `Payment.take`, poi la vista dell'entità e il suono.

**Che cosa è atomico.** Tutto gira sul thread del server e fra il conto e il prelievo non passa nulla; il registro viene prima degli oggetti, quindi un rifiuto (`FAILED`) non fa pagare [codice, righe sopra]. `Payment` prende da barra, inventario e seconda mano, mai dal cursore (`frame/Payment.java:56-70, 94-127`).

**I numeri dei pulsanti** [codice `core/station/StationAction.java:46-62`]. Occupati 65, fino a 102; liberi 15, 23, 27-31, 49-63, 81-95, 99, 103-127 [misurato]. Proposta:

| Numeri | Azione | Argomento |
|---|---|---|
| 49-58 | fabbrica un modulo | `ModuleType` |
| 81-90 | togli dal pezzo scelto un modulo | `ModuleType`: per tipo, non per posto, così una lista cambiata da un altro giocatore non fa togliere il modulo sbagliato |
| 103-108 | monta su un pezzo il modulo del cursore | `PieceSlot` |
| 112-127 | tenuti per fabbricare i pezzi dei livelli 2-5 | 4 livelli x 4 tipi = 16 |

**La vista** (`StationView`, `core/station/StationView.java:54-57`) parte nei dati d'apertura e poi solo quando cambia, al più una per tick (`StationMenu.java:399-435`); si confronta con `equals`, quindi solo liste e record, mai array. La più grande è di 866 byte (`StationViewCodecTest:255-280`; il tetto del design M4 è un kilobyte). Testi: al più 100 caratteri ASCII.

**Le risposte** (chiave, al più due argomenti, numero d'ordine) stanno tre secondi nella riga dei costi 177,205-307,224, su due righe da 127 pixel (`client/StationLayout.java:143-177`). Oggi sono otto: slot occupato, bloccato, sbloccato, non serve, non serve a nessuno, manca il materiale ("You need: %s × %s"), colore che nessuna tinta fa, scrittura fallita. Con il mouse su un widget la stessa riga dà nome e costo ("Cost: N, you have M"), 126 pixel a riga (`client/StationScreen.java:259-267`).

**Che cosa si riusa**

| Oggi | Fabbrica | Monta, togli |
|---|---|---|
| `StationAction`, `press` (limite, rilettura, permesso) | com'è, più i numeri | com'è, più i numeri |
| `Payment.countBy` e `take` | com'è: un giro solo per tutti i materiali | non serve |
| `Handouts.give` (inventario, il resto a terra fermo) | com'è | com'è, per togliere |
| `updatePlaced`, `refreshView` | no: il telaio non cambia, come "salva preset" (`StationPaint.java:87-95`) | com'è |
| risposta "You need: …" | com'è: il primo materiale che manca | quattro risposte nuove (§2) |
| `RepairMaterial` (id → oggetto all'avvio, con WARN) | da allargare a una lista | no |
| `FrameFitting` | no | due metodi nuovi, `mountModule` e `unmountModule` |

**Che cosa manca nel core**: `FrameState.uninstallModule(slot, tipo)` (oggi c'è solo `takeModules(slot)`, `core/frame/FrameState.java:121-128`) e un `canInstall` in sola lettura sullo stato: l'installatore è privato e `installModule` scrive (:143-155).

**Un limite da sapere**: la stazione si apre solo con un telaio piazzato e usabile entro due blocchi (`StationMenu.stillValid`, :452-478). Quindi anche per fabbricare ce ne vuole uno. Va bene: il telaio viene prima dei moduli.

## 2. Dove sta nella schermata

Coordinate di `tools/art/gui_map.json` e `client/StationLayout.java:54-143`. Lo sfondo cuoce solo: canale della durata 81,44-207,49, vaschetta delle tinte 80,87-208,111, scanalature dei preset 0 e 1, riga dei costi. I posti dei moduli non ci sono: `moduli.riservato` 81,113-171,131 (`tools/art/gui_layout.py:40`) è pannello liscio [misurato]. Ho disegnato A e B sopra uno scatto vero a grandezza naturale, e a scala 3 si leggono [misurato; le due di A sono `schermata-striscia.png` e `schermata-craft.png`, accanto a questo file].

### A. Striscia e pagina "Craft" nel pannello centrale (scelta)

Chiusa: la schermata di oggi più l'ultima riga.
```
x 77  81                                                   207 211
 17 +------------------------------------------------------------+  pannello.pezzo 77,17-211,135
 20 | Scrap Torso                                            [^] |  nome 81,22   smonta 195,20
 34 | Intact                                         180 / 180   |  durata.barra 81,44-207,49
 52 | [Fe] [  Repair  ] [     Max: 3     ]                       |  81,52   102,53   148,53
 73 | [   Primary   ] [  Secondary  ]                            |  81,73   145,73
 88 | # # # # # # # #  sedici tinte, due file              [ T ] |  tavolozza 81,88-191,110
113 | [jet][   ][   ][   ][   ]                        [ Craft ] |  posti 81+18i,113 18x18; 175,114-205,130
135 +------------------------------------------------------------+
```
Aperta ("Craft" premuto): copre solo 79,33-209,112; nome, striscia, preset, anteprima e inventario restano.
```
 20 | Scrap Torso                                            [^] |
 35 | [jet]  [Fe 10][Cu 6][Bl 2][Rs 1]                 [ Build ] |  riga r, y0 = 35+19r, r = 0..3
 54 | ...    icona 81,y0   materiali 101+18j,y0   Build 175,y0+1-205,y0+17
 92 | (quarta riga, finisce a 110)                               |
113 | [jet][   ]                                       [>Craft<] |
```
- **Scegliere il posto**: il pezzo si sceglie a sinistra, come oggi. La striscia mostra `min(5, max(capienza, montati))` posti: uno o due con il Rottame, cinque con il torso Prototipo. Con la cella o "All" è vuota e "Craft" è spento.
- **Fabbricare**: la pagina mostra i moduli che vanno su quel pezzo, anche se il pezzo non c'è ancora. Con i cinque di adesso 1 per elmo, torso e braccio, 2 per la gamba; con tutti e dieci al più 4 (`core/module/ModuleType.java:7-16`). Il materiale che manca ha il velo e il numero rosso; "Build" spento dice nella riga dei costi la stessa frase della risposta.
- **Montare uno che si ha**: si prende dall'inventario con il mouse e si clicca un posto della striscia, o il pezzo nella sagoma. **Togliere**: clic a mano vuota su un modulo montato, va nell'inventario.
- **Perché è rifiutato**: una risposta per motivo di `ModuleInstaller` (`core/module/ModuleInstaller.java:31-45`). Larghezze con il font del gioco: "Goes on the torso" 91, "No free module slot" 98, "Already fitted on this piece" 137, "Needs an Armored piece or better" 173 pixel; le ultime due vanno su due righe, e ci stanno [misurato]. L'onda d'urto su una gamba sola si monta ma non va: lo dice il suggerimento del posto ("Needs one on each leg").
- **Dallo sfondo**: nulla. Il fondo della pagina è la fascia 79,50-209,86 dello stesso `fondo`, che ha i soli due colori del pannello liscio [misurato], ripetuta tre volte; posti con il disegno `materiale`, "Craft" e "Build" con `tutti.*` (30x16), velo con `materiale.velo`.
- **Il generatore**: nulla per cominciare. Poi, se si vuole, `officina.fondo` 130x79: nell'atlante c'è un riquadro libero di 196x92 a 316,164 [misurato].
- **Nel codice**: `StationTarget.at` deve sapere se la pagina è aperta (a pagina aperta Ripara e tinte non prendono clic); due pannelli nuovi; regole pure a parte, come `StationPaintRules`. Che la pagina sia aperta lo sa solo il client, come la regione dei colori.

### B. Al posto dei preset
```
x 175                                       309
138 | Modules                                  |  titolo 177,140
150 | [jet][shk][vis][bld][srv]                |  moduli 177+20i,150
186 | [Fe 10][Cu 6][Bl 2][Rs 1]      [ Build ] |  materiali 177+20j,186   Build 273,187-303,203
205 | Jetpack / You need: 2 x Blaze Rod        |  riga.costi
225 +------------------------------------------+
```
I cinque moduli si vedono insieme e il pannello del pezzo resta intero. Ma le scanalature dei preset sono cotte nello sfondo: serve una toppa 132x65 nell'atlante e un anello di scelta 20x20, fatti dal generatore. I preset spariscono mentre si fabbrica e oltre sei moduli non entra altro.

### C. Una pagina sua, a tutta schermata
Un secondo sfondo 316x232, con la lista a sinistra e costo e anteprima a destra. Non entra nell'atlante (512x256, libero 196x92) [misurato]: vuole una seconda texture, e generatore, mappa, `GuiMapTest`, `StationLayoutTest` e `check_art.sh` si raddoppiano. È il posto giusto se le voci diventano decine.

| | A | B | C |
|---|---|---|---|
| disegni nuovi | nessuno | toppa e anello | uno sfondo intero |
| quando si può costruire | subito | dopo il sì del proprietario sui disegni | dopo il sì |
| pezzi dei livelli 2-5 (16 voci) | sì: 4 livelli per tipo di pezzo, 4 righe | no | sì |
| che cosa nasconde | riparazione e vernice | i preset | tutto, anteprima compresa |

**Scelta: A.** Non aspetta la grafica, non sposta nulla di approvato e mostra proprio ciò che va sul pezzo scelto.

Trappole: il suggerimento di un widget si scrive in due posti, regole e pannello, e nessun JUnit se ne accorge (design M4 §22); una costante `Sprite` in `StationLayout` senza il suo disegno nella mappa fa fallire `GuiMapTest` (:122-138), quindi la fascia liscia va creata nel pannello o passata dal generatore; `StationLayoutTest.RESERVED_4B` (:71) va tolto.

## 3. Da dove vengono i costi

**Che cosa è promesso.** "I pezzi dei tier 2-5 e i moduli si craftano qui, non nel banco da lavoro" (GIOCO:105); livello 4 "upgrade dalla Corazzata (smithing template)" e livello 5 "schema trovato solo nel Laboratorio sepolto" (GIOCO:73-74); la stazione "è anche il blocco su cui M5 metterà la fabbricazione dei pezzi dei livelli 2-5 e dei moduli" (design M4, riga 13).

| | Tabella nella config | Tipo di ricetta del gioco | File di dati nostri, con un ascoltatore |
|---|---|---|---|
| quattro varianti | nessuna cucitura | due: su 1.20.1 `Recipe<C extends Container>`, `getId()`, `fromJson`/`fromNetwork`/`toNetwork`; su 1.21.1 `Recipe<T extends RecipeInput>`, senza `getId()`, `MapCodec` e `StreamCodec` [javap] | quasi nessuna: `SimpleJsonResourceReloadListener` ha le stesse firme [javap], e la libreria comune ai loader ha `ReloadListenerRegistry` su tutte e quattro [nei suoi sorgenti] |
| quantità | sì | no: `Ingredient` non ha un conto, e solo NeoForge ne aggiunge uno suo, `SizedIngredient` [javap]; da scrivere | sì |
| verso il client | nei dati d'apertura | lo manda il gioco a chi entra e a ogni `/reload` [javap] | nei dati d'apertura |
| errori | un valore sbagliato torna al suo predefinito, con un avviso | il gioco scrive un ERROR e salta la ricetta [javap]: quel modulo non si fabbrica più | da scrivere |
| strumenti e prove | `ConfigValidation` e i suoi JUnit | `gen_data.py` accetta solo `crafting_shaped` (:218), più `check_jars.sh` (f3) e `DataGameTests` | `check_jars.sh`, `/reload` a stazione aperta |
| chi fa un modpack | un file per server | data pack; i mod che mostrano le ricette vorrebbero comunque un'integrazione nostra, e il libro del client scrive un WARN per ogni tipo che non conosce, salvo `isSpecial()` [javap] | data pack |

**Scelta: la config**, `station.moduleCosts`, dietro un tipo puro (`core/station/BuildCost`: lista di id e quantità; `BuildPlan`: controlla e dice che cosa manca). Menu, vista e schermata vedono solo quello: se un giorno servono i data pack si cambia chi lo riempie. Regole:
- al più quattro materiali per voce (i posti della riga), da 1 a 64 l'uno; lista vuota = gratis, come zero tinte oggi;
- forma degli id nella convalida pura (`itemId` c'è già, `core/config/ConfigValidation.java:419`), esistenza all'avvio del server come `RepairMaterial` (`station/RepairMaterial.java:50-71`): un id sbagliato fa tornare tutta la voce al costo della mod, con un WARN;
- **nel file la tabella nasce vuota, e vuoto vuol dire "i costi della mod"**. Il file si scrive una volta sola e non si riscrive mai (`configfile/ConfigFile.java:44, 66-69`): con i numeri dentro, chi ha provato l'alpha terrebbe per sempre i costi vecchi;
- un modulo scritto male o una quantità con la virgola fanno rifiutare tutto il file (`ConfigFile.java:85-92`), come per ogni mappa di oggi.

Il listino va solo nei dati d'apertura: circa 0,5 KB per cinque moduli, al più 1,9 KB con id lunghissimi; il tetto è 32 600 byte (`station/StationViewCodec.java:29`) [misurato, calcolo]. Nella vista vanno i conti di ciò che si possiede e, per pezzo, capienza e moduli: 866 + 18 + 51 = 935 byte con dieci materiali, 985 con venti. Resta sotto il kilobyte.

**I pezzi dei livelli 2-5** usano le stesse voci, pagina e numeri (112-127). Il livello 4 parte da un pezzo Corazzata che deve tenere moduli, colori e durata, il livello 5 vuole lo schema: due regole di codice in più, con qualunque delle tre vie.

## 4. Costi e durata della cella

Oggi, in materiali grezzi [misurato da `tools/gen_data.py`]: telaio 6 ferro, 1 rame, 9 redstone; un pezzo 3-7 ferro e 1 rame; cella 2 rame, 2 redstone, 1 quarzo; stazione 35 ferro, 3 rame, 9 redstone; kit 2 ferro, 2 rame, 1 redstone; pesante 54 ferro, 18 rame, 9 redstone. Una tuta pronta (telaio, sei pezzi, cella, caricatore, 20 polveri): 34 ferro, 12 rame, 40 redstone, 1 quarzo. Per il quarzo, chi ha una tuta che cammina di solito è già stato nel Nether [dedotto].

| Modulo | Costo proposto | Quando si può avere |
|---|---|---|
| Servomotori | 4 ferro, 4 rame, 2 pistoni, 4 redstone | subito, con la prima tuta |
| Visore notturno | 2 ferro, 4 rame, 2 lastre di vetro, 4 polvere di luminite | Nether, come la cella |
| Lama idraulica | 8 ferro, 2 rame, 1 pistone, 2 diamanti | miniera profonda |
| Jetpack | 10 ferro, 6 rame, 2 verghe di blaze, 1 blocco di redstone | fortezza del Nether |
| Onda d'urto, **per gamba** (ne servono due) | 6 ferro, 2 rame, 1 pistone, 1 TNT | qualche creeper |

Tutti e cinque: 41 ferro, 20 rame, 18 redstone più i materiali speciali, cioè poco più di una seconda tuta. I materiali speciali dicono che cosa fa il modulo e mettono un ordine: servomotori, visore, lama, onda d'urto, jetpack. Sono tutti del gioco base.

**Quanto dura una cella** (10 000 RE), con le classi vere del core e la config predefinita [misurato]. Minuti fino al 10 %, dove i moduli si spengono, e fino a zero:

| | oggi: fermo | cammino | corsa | pesante: fermo | cammino | corsa |
|---|---|---|---|---|---|---|
| nessun modulo | 75 / 83 | 18,8 / 20,8 | 7,5 / 8,3 | 25 / 28 | 6,3 / 6,9 | 2,5 / 2,8 |
| servomotori | 21 / 30 | 11,5 / 13,6 | 6,0 / 6,8 | 7,1 / 9,9 | 3,8 / 4,5 | 2,0 / 2,3 |
| visore acceso | 30 / 38 | 13,6 / 15,7 | 6,5 / 7,4 | 10 / 13 | 4,5 / 5,2 | 2,2 / 2,5 |
| servomotori e visore | 15 / 23 | 9,4 / 11,5 | 5,4 / 6,2 | 5,0 / 7,8 | 3,1 / 3,8 | 1,8 / 2,1 |
| jetpack sempre premuto, fino al 10 % | 2,4 | 2,2 | 1,9 | 0,8 | 0,7 | 0,6 |

L'ultima riga è il caso limite, senza i quattro secondi per volo. Lama: 901 colpi da una cella piena al 10 %, 301 nel pesante. Onda d'urto: 46 atterraggi, 16 nel pesante. Un volo di quattro secondi: 248 RE, 744 nel pesante.

Due cose da notare. **I servomotori consumano anche da fermi** (5 RE al secondo contro i 2 dell'attesa): chi sta fermo passa da 75 a 21 minuti. È la regola di oggi, modulo passivo sempre acceso. **Uno o due servomotori sono la stessa cosa**: stesso consumo e stessa velocità (0,85 → 1,02; pesante 0,55 → 0,66).

## 5. L'oggetto modulo

**Un oggetto per modulo**, non uno solo con i dati: nome, icona, suggerimento e pila vengono da soli, il costo nella config è un id, nessun dato da salvare due volte sulle due versioni. Costa cinque righe in `content/ModItems.java`, una classe `ModuleItem` su `CompatItem` come `RepairKitItem`, cinque modelli JSON e i testi.
- **Id**: `module_` più l'id di `ModuleType`: `module_jetpack`, `module_shockwave`, `module_night_vision`, `module_hydraulic_blade`, `module_servos`, gli stessi nomi delle icone nell'incarico della grafica (§6). Fino ad allora icone segnaposto da `tools/gen_placeholders.py`.
- **Pila da 16**, come il kit: le due onde d'urto stanno in un posto solo e si montano con due clic. Nessun dato, nessuna durata.
- **Suggerimento**: due righe grigie, dove va e che cosa fa, **senza numeri**: consumi e danno li decide la config del server, e il client non usa la sua (DEC-23).
- **Nomi proposti**: Servos ("Leg. You walk faster."), Night Visor ("Helmet. Press N to see in the dark."), Hydraulic Blade ("Arm. Your hits deal more damage."), Jetpack ("Torso. Hold jump in the air to fly."), Shockwave ("Legs, one on each. Land from high up to strike around you.").
- **Scheda creativa** dopo i pezzi (`content/ModCreativeTabs.java:29-39`); nessun tag; solo `en_us.json` (`LangFilesTest`).
- Gli altri cinque tipi restano senza oggetto: trattati come un pezzo senza oggetto, cioè mai tolti da soli, con un WARN (`frame/FrameFitting.java:159-165`).

**A mano, senza stazione**: oggi con un modulo in mano il clic sul telaio non fa nulla (`frame/FrameInteractions.java:157-172`). Scelta: **non si monta**, ma un messaggio sulla barra dice dove. GIOCO:81 vuole l'installazione alla stazione, e a mano si potrebbe mettere ma non togliere *un* modulo. La regola sta in `FrameFitting`, quindi si può aprire dopo senza rifare nulla.

**Che fine fanno i moduli**

| Caso | Oggi | Da fare |
|---|---|---|
| pezzo smontato, a mano o alla stazione | restano dentro l'oggetto pezzo (`FrameInteractions.pieceStack`, :287-294) | il suggerimento del pezzo non li nomina (`content/PieceItem.java:131-140`): una riga per modulo, o sembrano spariti |
| pezzo rimontato | tornano, senza controlli (`FrameFitting.java:78-89`) | lasciare così. Con i controlli si perderebbero moduli pagati, e fallirebbero i test in mondo che montano un visore su braccio o gamba (`ExoframeGameTests:262, 827, 1613, 1754-1764, 2831`) |
| pezzo rotto, poi riparato con kit o stazione | restano montati, spenti, poi si riaccendono | nulla |
| pezzo gettato, in una cassa | viaggiano nei dati dell'oggetto, sulle due versioni | nulla |
| telaio eliminato con un comando | i pezzi cadono a terra con i moduli (`frame/FrameRemoval.java:43`) | nulla |
| uscita, morte | il telaio resta piazzato con tutto | nulla |
| posti ridotti nella config | **al riavvio i moduli in più si buttano**, con un WARN (`compat/impl/FrameStateCodec.java:155, 216-224`) | tenerli |

**Da cambiare: il caricamento sul server.** `docs/compat.md:511` e il design M3 (§12.14) lasciano la scelta "a quando esisteranno gli oggetti modulo", cioè adesso. Scelta: `restoreModules` anche sul server, come fa già la lettura del client (`FrameStateCodec.java:153`). Un modulo in più continua a funzionare e si può togliere; non se ne possono aggiungere altri. Cambiano `FrameStateCodecTest.trustedReadKeepsModulesTheReaderConfigWouldRefuse` (:324-343, che oggi pretende lo scarto) e la voce di `docs/compat.md`.

**Mondi e versioni diverse**
- Pezzo e registro salvano già i moduli per id (`NbtKeys.MODULES`, `FrameStateCodec.java:67, 80`; `compat/impl/PieceTags.java:128-139`). I dieci id esistono da M2: **nessuno `schema` da alzare**, nessuna migrazione.
- Un id sconosciuto si salta con un WARN e si perde al salvataggio dopo (`compat/impl/SchemaIds.java:65-72`). Vale solo per tipi nuovi, oltre i dieci: lì lo `schema` va alzato.
- Un client con la mod di prima su un server nuovo non entra, perché gli mancano cinque oggetti nel registro: Fabric "Received unknown remote registry entries from server", Forge "Failed to synchronize registry data from server", NeoForge il messaggio `registries.sync.server-with-unknown-keys` [javap]. Non serve un nostro controllo di versione.

## 6. Accendere e spegnere

- **Il tasto N è libero** nel gioco: fra le lettere, di serie usa solo A C D E F L P Q S T W X [javap]. F3+N è una combinazione di debug (78 in `handleDebugKeys`), e allora `keyPress` non registra il clic: il visore non scatta [javap, quattro jar].
- **Modello**: `client/HudKeys.java:54-85`, registrato e letto a fine tick con `consumeClick`; con una schermata aperta il clic si scarta. Nuovo `client/ModuleKeys`, stessa categoria.
- **Pacchetto** C2S `module_toggle`, con il tipo del modulo, gestito come `frame/CellSwap.java:48-118`. Il server guarda il **suo** registro: il giocatore indossa un telaio, è vivo, non è spettatore, il modulo è montato ed è un interruttore; al più un cambio per tick. Chi registra un pacchetto C2S deve nominare `Compat.frameState()` (regola 5 di `tools/check_sources.sh`). `docs/compat.md:372` lo dà ancora "rinviato (M4)".
- **Scrittura**: `mutate` e poi `syncTo`, non `changeWorn`, che segna un cambio strutturale e fa salvare tutto il registro all'uscita del giocatore (`compat/impl/FrameRegistry.java:156-189`). `syncTo` va chiamato a mano: sotto il 10 % l'interruttore cambia ma gli effetti no, e `SuitTick` non manderebbe nulla subito (`frame/SuitTick.java:220-224`).
- **Che cosa ricorda**: `activeToggles` è la volontà del giocatore e si salva; l'accensione vera la calcola `FrameRules.evaluate` (`core/frame/FrameRules.java:79-92`). Quindi sotto il 10 % il visore si spegne da solo e si riaccende con una cella nuova; resta com'era dopo uscita, morte e riavvio; torna spento se si toglie il modulo o il pezzo (`core/frame/FrameState.java:121-128`) [dedotto il resto].
- **Senza un visore montato**: un messaggio sulla barra. La riga dei tasti in chat all'ingresso (`frame/EntryHints.java:44-49`) deve nominare N.

**Che cosa arriva già al client** (`compat/impl/FrameStateSyncPacket.java`: stato intero, più `canSprint`, `canSwim`, `energyState`): moduli montati, interruttori, durata dei pezzi, energia bassa o finita.

| Stato sull'HUD | Da dove viene |
|---|---|
| montato, acceso | `modules()`, `activeToggles()` |
| spento per energia bassa | `energyState` del server, mai una soglia del client (DEC-23) |
| pezzo rotto | durata del pezzo |
| onda d'urto su una gamba sola | `FrameRules.moduleOperational` (:139-149), che non legge la config: il client la può chiamare |
| jetpack in ricarica | **manca**. Se il volo lo conta il client basta un suo contatore, ma i secondi massimi devono venire dal server: un campo in più in `client_rules` (`frame/ClientRules.java`) |

Il testo `energy_low` ("Energy low: no sprinting") va aggiornato: sotto il 10 % si spengono anche i moduli.

## 7. L'HUD

Riservato dal design M4 (§5.12, riga 278): x da w−100 a w−2, y da 54 a 72. Cinque riquadri 18x18 con 2 pixel fra l'uno e l'altro fanno 98: giusti.
```
                                   w-100                         w-2
y  1-51   effetti del gioco, due file da 24
y 54-72                            [jet] [shk] [vis] [bld] [srv]
```
**Regole proposte**: un riquadro per tipo montato, non per copia, nell'ordine di `ModuleType`, allineati a destra; solo con `HudLevel.FULL`, cioè con un elmo che funziona, come la sagoma; nascosti con H, F1 e da spettatore come il resto (`client/SuitHud.java:159-167`); stesso posto anche senza effetti attivi e per i mancini.

| Stato | Disegno (i colori di oggi, `client/HudModel.java`) |
|---|---|
| acceso, o pronto | icona piena, bordo verde |
| spento con N | icona a metà, bordo scuro |
| energia bassa o finita | icona a metà, bordo rosso |
| pezzo rotto, o manca la seconda gamba | icona a metà, bordo grigio |
| jetpack in ricarica | bordo giallo e una barretta di 2 pixel in fondo |

- **Passivi** (servomotori, lama, onda d'urto): sempre mostrati. Dire "c'è e funziona" è il loro compito: se una gamba si rompe, si capisce perché la tuta rallenta.
- **Consumo istantaneo** (GIOCO:118): non lo metterei. A 18 pixel un numero non si legge e il server non lo manda. La barra dell'energia dice già la stessa cosa.
- **Icone**: la PNG dell'oggetto disegnata come texture, con `GuiTexture` 16x16, non come oggetto. `blit` e `setColor` hanno le stesse firme sulle quattro varianti [javap], e non c'è il problema del velo che finisce sotto l'oggetto, che alla stazione chiede di alzare la z (`client/StationRepairPanel.java:129-136`).
- **Lo stato lo decide una classe pura** (`core/frame/ModuleStatus`) e `HudModel` lo porta. In `hud.png` restano libere le righe da v 73 in giù [misurato]: cinque cornici 18x18 dal generatore, con il sì del proprietario; prima, `fill` con i colori di `HudModel`.

**Chi passa di lì** [javap le formule, misurato il conto]
- Effetti: le due file finiscono a y 51. Libero.
- Barre dei boss: centrate e larghe 182; toccano il riquadro solo sotto i 382 pixel di larghezza e con almeno tre barre.
- **Punteggio laterale: lo copre** da 9 righe a 480x270 e da 7 a 427x240, mai a 640x360. La formula è la stessa sui quattro jar. Per ora si accetta: dovrebbe stare sopra il nostro HUD su NeoForge 1.21.1 e sotto sulle altre, come le icone degli effetti con la vignetta (`tools/client/README.md:222`) [dedotto], e H toglie il nostro.
- Avvisi in alto a destra (ricette, progressi): 32 pixel l'uno, il secondo arriva a y 64 e copre per qualche secondo. Si accetta.

## 8. Altri giocatori e il server

- **Permessi**: gli stessi dei pezzi. `FramePermissions.canUse` (`frame/FramePermissions.java:28-37`) si rilegge a ogni pulsante: proprietario, telaio sbloccato o senza proprietario, regola spenta, operatore in creativa. Chi può togliere un braccio può togliere una lama. Nessuna regola nuova.
- **Due persone sullo stesso telaio**: ogni menu rilegge il registro a ogni clic e l'altro vede il cambio entro un tick. Se il modulo è già stato tolto, il secondo clic non fa nulla [dedotto da `press`]. Fabbricare prende dall'inventario di chi clicca e non tocca il telaio.
- **Telaio bloccato, raccolto o indossato da un altro**: la schermata si chiude con il messaggio di oggi (`StationMenu.java:452-478`). Con il pagamento tutto in un tick non resta nulla a metà.
- **Server con altri valori**: costi, capienza dei posti e gratuità in creativa arrivano dal server con apertura e vista. Il client non li calcola mai.
- **Più di cinque posti nella config**: `pieces.baseModuleSlots` non ha un massimo (`ConfigValidation.java:148-155`). Non serve metterlo: più di quattro tipi per pezzo non esistono e non ci sono doppioni, quindi basta che il disegno si fermi a cinque.
- **Gli altri che guardano**: il modulo montato deve comparire sulla tuta di tutti. Passa dal riassunto visivo (`compat/SuitSummary.java:20-25`), che oggi non ha moduli: è della ricognizione sul disegno. Alla stazione basta la vista, che i moduli li avrà.

## 9. Le prove che ci sono

JUnit 624 in tutto; in mondo 376 per variante [misurato].

| Gruppo | Oggi | Che cosa aggiungere |
|---|---|---|
| azioni e vista: `StationActionTest` 6, `StationViewTest` 15, `StationViewCodecTest` 10 | 31 | numeri nuovi e buchi, moduli nella vista, i byte della più grande |
| schermata: `StationLayoutTest` 24, `StationTargetTest` 3, `StationPaintRulesTest` 11, `GuiMapTest` 3 | 41 | striscia, pagina aperta e chiusa, testi che entrano nella riga dei costi |
| regole: `ModuleInstallerTest` 7, `ModuleTypeTest` 6, `FrameRulesTest` 38, `FrameStateTest` 4 | 55 | togliere un modulo, controllo in sola lettura, `BuildPlan` |
| dati: `FrameStateCodecTest` 22, `PieceTagsTest` 12, `FrameStateSavedDataTest` 31, `FrameStateSyncPacketTest` 3 | 68 | caricamento che non butta nulla |
| config e testi: `ExoframesConfigTest` 21, `ConfigFileTest` 24, `LangFilesTest` 2 | 47 | tabella dei costi, file di M4 che prende la chiave nuova in silenzio |
| HUD: `HudLayoutTest` 12, `HudLevelTest` 3, `HudModelTest` 10 | 25 | stati dei moduli, riquadri a ogni grandezza |
| in mondo, stazione: azioni 18, blocco 10, menu 18, riparazione 14, vernice 20, preset 15 | 95 | fabbrica (paga, manca, creativa, inventario pieno), monta, togli, quattro rifiuti, due giocatori, registro in sola lettura |
| in mondo, telaio ed energia: 98 e 31; kit 10; dati 6 | 145 | N dal client, riavvio con posti ridotti, pezzo rotto e riparato |
| nel client vero: `m4a_shots.sh` 16 scatti, `m4b_shots.sh` 22, `m4c_shots.sh` (HUD, tre esecuzioni), `m4p2_shots.sh` 14 | | una sequenza nuova: fabbrica, monta, togli, N, HUD nei cinque stati |

Le sequenze della stazione dovrebbero restare valide: la striscia sta dentro il pannello che già misurano. Gli scatti di riferimento delle checklist invece invecchiano [dedotto]. Un ramo `/exoframe debug module` accanto a `debug energy` (`command/ExoframeCommand.java:206-209`) permette di provare HUD ed effetti prima della stazione.

## 10. Decisioni che sono del proprietario

1. **I cinque moduli non stanno insieme su una tuta Rottame**, l'unica che c'è: onda d'urto su tutte e due le gambe, un posto per gamba, servomotori fuori [misurato con le regole vere]. Dal livello 2 ci stanno tutti. Vie: lasciare la scelta al giocatore, due posti per gamba, oppure l'onda d'urto su una gamba sola, contro il documento di gioco. Intanto: **un posto, si sceglie**. Nella prima parte non cambia nulla, perché l'onda d'urto arriva nella seconda. Se i posti diventano due, chi ha già il file di config deve cambiarlo a mano.
2. **Un servomotore o due?** Per le regole uno basta; la grafica li disegna su tutte e due le gambe. Intanto: **uno basta**, e si vede sulla gamba che lo ha.
3. **La tabella dei costi** del §4. Intanto: quei numeri.
4. **Montare anche a mano, senza stazione?** Intanto: **no**, con un messaggio che dice dove.
5. **Le icone senza un elmo che funziona?** Intanto: **nascoste**, come la sagoma. Chi vola senza elmo non vede la ricarica.
6. **Il consumo in numeri sotto le icone**, come nel documento di gioco? Intanto: **no**.

## 11. Rischi da provare nel client vero, a perdere

1. La pagina "Craft" con le icone vere e l'interfaccia a scala 1 e 2: quattro materiali in fila con i numeri si leggono? Il bozzetto, a scala 3, dice di sì.
2. Le icone dell'HUD in gioco, di giorno sulla neve e di notte, con il visore acceso, che cambia la luce.
3. Punteggio laterale di 9 o più righe, effetti e avvisi insieme, su NeoForge 1.21.1 e su 1.20.1: l'ordine di chi copre chi è diverso.
4. N premuto mentre si apre la chat o l'inventario, e due volte nello stesso tick con un server lento.

## 12. Fatti che contraddicono i documenti

1. GIOCO:81, i moduli "consumano energia solo quando sono attivi": i servomotori consumano anche da fermi.
2. La richiesta "tutti e cinque visibili sulla tuta" non si può ottenere con i pezzi Rottame (§10.1).
3. I cinque posti del torso non si riempiono mai: per il torso ci sono due tipi di modulo, e quattro al massimo per l'elmo, senza doppioni. Oggi se ne usa uno.
4. "Nulla si perde e nulla si duplica" (design M4, riga 33), ma il caricamento butta i moduli fuori regola (§5).
5. `docs/compat.md:372` dà `module_toggle` "rinviato (M4)": è M5. La voce :511 va chiusa.
6. Il messaggio dell'energia bassa parla solo dello scatto.
7. Design M4 §5.12: nel riquadro dei moduli "può stare il punteggio laterale". Solo con almeno 7 righe, e mai a 640x360.
8. L'incarico della grafica mette i servomotori su tutte e due le gambe; le regole ne vogliono una.

## 13. L'ordine che proporrei per la prima parte

1. Core: togliere un modulo, controllo in sola lettura, `BuildCost` e `BuildPlan`, config, numeri dei pulsanti; caricamento che non butta nulla.
2. I tre oggetti della prima parte (servomotori, visore, lama) con icone segnaposto, testi, righe nel suggerimento del pezzo. Registrare tutti e cinque subito darebbe due oggetti che non fanno nulla.
3. Server della stazione: fabbrica, monta, togli, vista e apertura.
4. Schermata A.
5. N e `module_toggle`, poi l'HUD.
6. Sequenza nel client vero e checklist per il PC.
