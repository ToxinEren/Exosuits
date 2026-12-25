# Ricognizione per la 4b-2, "Verniciare": la stazione sul server

Letto sul clone fermo al commit `a8d3322`. Per questo rapporto non è girato nessun build, test, client o server.

**Segni.** `file:riga` = letto in quel punto: i file Java partono dalla radice del package, `test:` dalla radice dei test. `M4:n` = riga n del design della stazione, `P:n` del design del pesante, `R:n` della ricognizione del 4/12. [bytecode] = `javap -c -p` sui quattro jar del gioco con i nomi leggibili. [misurato] = con il comando o lo script detto lì. [calcolo] = con la somma. [dedotto] = conclusione mia dal codice letto. **Proposta** = non esiste ancora: è ciò che consiglio di scrivere.

---

## 0. In breve

| Serve alla 4b-2 | C'è già | Manca |
|---|---|---|
| i numeri dei pulsanti | tutti: 32-48, 64-80, 96-98, 100-102 si decodificano (`core/station/StationAction.java:58-63`) | i gestori: oggi il server dà `IGNORED` (`station/StationActions.java:107-109`) |
| i colori di un pezzo | nello stato, sul disco, sull'oggetto sciolto, nel riassunto che vedono tutti, nella vista della stazione, nel disegno dei due telai (§2) | chi li scrive dalla stazione |
| pagare | `frame/Payment.java`: `count` e `take`, con lo stesso ordine | contare sedici tinte in un giro solo |
| la vista | colori, corporatura, `free`, scelta, risposta | i sedici conti, i due costi, i tre preset, se i preset sono in sola lettura |
| le risposte | `missing` e `failed` (`station/StationTexts.java:79`, `:101`) | `not_a_dye`, e la forma del numero davanti al nome |
| i suoni | l'enum e il registratore dei test (`frame/FrameSounds.java:43-58`) | `PAINT`, `PRESET_SAVED` |
| la config | la sezione `station` e il controllo "da 0 a un massimo" (`core/config/ConfigValidation.java:340-343`) | due interi |
| i preset | nulla | regole, cucitura, dato salvato |

I sette fatti che cambiano il progetto rispetto al design:

1. **La regola delle gambe vuole la corporatura.** `PaintRegions.hasSecondary(slot)` (M4:243) non basta più: ogni gamba del pesante ha 20 cubi secondari per stato, quella di oggi 0 (§2.6).
2. **Una funzione pura sola** può dare cambi, costi, colori in prova e motivo del rifiuto, per dipingere e per i preset, uguale su server e client (§3.1). Il design ne prevede una per i preset (`PresetPlan`) e nessuna per dipingere.
3. **Dipingere è tutto o niente** (M4:245), riparare no: `RepairRule` si ferma dove finisce il materiale (`core/station/RepairRule.java:311-316`). Il modello si copia, questa parte no.
4. **La vista più grande passa da 636 a 866 byte** [calcolo, §3.5]: sotto il kilobyte di M4:171, sopra i 650 che un test fissa per la sola 4b-1.
5. **I preset in sola lettura non hanno nulla da applicare** (§3.4): la frase "«applica» funziona" di M4:253 e M4:419 non ha un caso vero.
6. **Il costo di un preset di più colori non ha un posto nel design**: la riga dei costi ha due righe e una tinta (M4:153).
7. **"Free in creative" è l'unico testo per il gratis** (`station/StationTexts.java:67`), ma il colore del livello è gratis per tutti (M4:245).

**Disegni nuovi: nessuno**, per ciò che sta sul server. I due telai si tingono già per regione; anche le fasce secondarie delle gambe del pesante sono già nel gioco (§2.6). L'ordine di costruzione è in §4.3.

---

## 1. La mappa di oggi

### 1.1 Il menu (`station/StationMenu.java`, 485 righe)

| Che cosa | Dove |
|---|---|
| solo i 36 slot del giocatore: 0-26 l'inventario, 27-35 la barra; niente seconda mano, niente armatura, nessuno slot della stazione | `:170-180` |
| il telaio è fissato all'apertura (`frameId`) e non cambia più | `:97`, `:158` |
| la scelta (0-5 il pezzo, 6 la cella, 7 tutti) la tiene il menu del server, cambia solo con i pulsanti 0-7 e il client la predice | `:107`, `:306-315` |
| la vista si rifà da capo a ogni `broadcastChanges`, parte solo se non è uguale all'ultima mandata e al più una volta per tick | `:397-433`; costruita in `viewFor` `:214-224` |
| una sola azione che scrive per tick per menu (`takeWriteTurn`); un contatore che torna indietro fa ripartire il limite | `:321-323` (con `TickGate`) |
| `stillValid`: stesso livello, stazione vicina, vivo, non spettatore, poi record piazzato, a portata e `canUse`; se manca il telaio, una volta il messaggio sulla barra delle azioni e il menu si chiude | `:450-484`, chiave `:72` |
| l'ultima risposta e il suo numero di serie | `:128-130`, `:294-297` |

**Il giro di un clic** [bytecode, quattro jar]: il gestore del gioco passa al thread del server, scarta il pacchetto se il numero del menu non è quello aperto o se il giocatore è spettatore, chiama `stillValid` (falso: solo una riga di debug), poi `clickMenuButton`; se questo dà vero chiama subito `broadcastChanges()`. Quindi un cambio riuscito arriva al client nello stesso tick, se la vista di quel tick non è già partita; un rifiuto con risposta arriva al tick dopo [dedotto da `:347-348` e `:417`]. Il numero del pulsante viaggia in un byte su 1.20.1 e in un intero variabile su 1.21.1 [bytecode]: 102 ci sta in tutti e due.

### 1.2 I numeri dei pulsanti (`core/station/StationAction.java:47-63`)

| Numeri | Azione | Oggi sul server |
|---|---|---|
| 0-5, 6, 7 | sceglie il pezzo, la cella, tutti | fatti; liberi, non usano il turno di scrittura |
| 8-13, 14 | monta dal cursore il pezzo, la cella | fatti |
| 16-21, 22 | smonta il pezzo, la cella | fatti |
| 24, 25, 26 | "Repair", "All: N", il lucchetto | fatti |
| **32-47, 48** | primario della scelta con la tinta 0-15, al colore del livello | si decodificano, `IGNORED` |
| **64-79, 80** | secondario della scelta con la tinta 0-15, al colore del livello | si decodificano, `IGNORED` |
| **96-98** | applica il preset 1-3 | si decodificano, `IGNORED` |
| **100-102** | salva nel preset 1-3 | si decodificano, `IGNORED` |
| 15, 23, 27-31, 49-63, 81-95, 99, 103-127 | — | liberi (63 numeri su 128 [calcolo]) |

L'argomento è `StationAction.arg()` (0-15 per una tinta, 0-2 per un preset, `:42`). Il client manda già ogni numero della tabella: `clickMenuButton` del menu del client dà vero per tutti (`station/StationMenu.java:334-342`). Nessun test di oggi pretende `IGNORED` per questi numeri [misurato: `grep IGNORED` nei test in mondo]; `test:core/station/StationActionTest.java:63-70` e `:118-119` fissano la tabella.

### 1.3 L'ordine di `StationActions.press` (`station/StationActions.java:95-134`)

1. numero fuori tabella o giocatore morto → `IGNORED` (`:98-101`);
2. una scelta → `SELECTED` (`:103-106`);
3. azione senza gestore → `IGNORED`, senza usare il turno (`:107-109`, elenco `handled` `:244-249`);
4. turno del tick già usato → `THROTTLED`, muto (`:111-113`);
5. record assente o `canUse` falso → `REFUSED`, muto (`:114-117`);
6. lo `switch` sul tipo (`:119-129`, con un `default` che lancia);
7. `FAILED` → la risposta `failed` (`:130-132`), una volta per tutte le azioni.

È l'ordine di M4:203. Nel gioco vero il punto 5 non rifiuta quasi mai: `stillValid` ha già fatto lo stesso controllo un istante prima, sullo stesso thread [dedotto da §1.1]; lo vedono i test, che chiamano `press`. `repair` (`:162-198`) è il modello da seguire: bisogni, controllo, risposta, piano, un `updatePlaced`, poi il pagamento, il riassunto, un suono.

### 1.4 La vista

`core/station/StationView.java:52-54`, 13 componenti: pezzi, cella, `unlocked`, `reinforced`, `canToggleLock`, `ownerOnly`, scelta, `hasStowed`, `free`, id e conto del materiale, risposta, corporatura. Per pezzo: livello, durata, massimo, **primario e secondario** (RGB o −1), punti di un'unità (`:197-229`). Le decalcomanie non ci sono. Il Javadoc dice già che tinte e preset arrivano con la 4b-2 (`:39-40`) e che la corporatura "serve solo al disegno dell'anteprima" (`:36-37`): con le regioni non è più vero.

Il codec (`station/StationViewCodec.java`), nell'ordine in cui scrive:

| Parte | Byte al massimo | Riga |
|---|---|---|
| slot montati | 1 | `:66-70` |
| ogni pezzo: id del livello 11, durata 5, massimo 5, due colori 4+4, punti 5 | 6 × 34 = 204 | `:71-81` |
| cella | 11 | `:82-86` |
| bandierine: bit 0-6 usati, il 7 libero | 1 | `:53-59`, `:87-89` |
| scelta | 1 | `:90` |
| materiale: id 101, conto 5 | 106 | `:91-92` |
| risposta: c'è 1, numero 5, chiave 101, quanti 1, due argomenti da 102 | 312 | `:93-102` |
| **totale** | **636** [calcolo; lo stesso di `:20-24`] | |

I tetti: 32 600 byte per i dati extra su Forge e NeoForge (Javadoc `:23-24`); un test vuole la vista più grande ≤ 650, == 636 e quella piena < 1 024 (`test:station/StationViewCodecTest.java:200-208`). La vista viaggia nei dati extra all'apertura (`station/StationOpening.java:28-32`) e poi con `station_view`, al più una per tick.

### 1.5 Le risposte (§19.3 del design)

- Una risposta è un numero di serie, una chiave e al più due argomenti, testi ASCII stampabili di al più 100 caratteri (`core/station/StationView.java:63-65`, `:122-133`, `:142-187`). **Un carattere come `×` non può stare in un argomento**: deve stare nel testo del file di lingua.
- La mette `menu.reply(chiave, argomenti…)`, visibile solo nel package `station` (`station/StationMenu.java:294-297`): i gestori nuovi devono stare lì.
- Il client la mostra per 60 tick o fino al clic che manda un numero (`client/StationLayout.java:854-892`), nella riga dei costi 177,205-307,224 (`:123`), al più due righe da 127 pixel, il resto tagliato con "..." (`:131`, `:784-819`). Con i costi della 4b-2 vince la risposta (M4:850).
- Oggi rispondono: slot occupato, lucchetto (sblocca, blocca), `not_needed`, `none_needed`, `missing`, `failed`. Ogni altro rifiuto è muto, e i cambi riusciti di montaggio e riparazione pure (`station/StationActions.java:31-37`).
- Le chiavi stanno in `StationTexts.KEYS` (`station/StationTexts.java:104-108`), che un test in mondo cerca nel file di lingua (`gametest/ChargerGameTests.java:331`).

### 1.6 Il lucchetto e chi può che cosa (`frame/FramePermissions.java`)

| Azione | Chi | Regola |
|---|---|---|
| scegliere (0-7) | chi ha il menu aperto | — |
| montare, smontare, riparare; **domani dipingere, applicare e salvare un preset** | chi può usare il telaio | `canUse` `:28-37`: regola del server spenta, telaio senza proprietario, proprietario, telaio sbloccato, oppure in creativa con permesso 2 |
| bloccare e sbloccare (26) | il proprietario o un operatore; un telaio senza proprietario solo un operatore | `canToggleLock` `:45-65` |

Conseguenza: chiunque può dipingere il telaio **sbloccato** di un altro, come oggi può smontarlo. Il design non lo dice in chiaro, ma segue da M4:203. Bloccare chiude al tick dopo la schermata degli altri (`station/StationMenu.java:460-467`).

### 1.7 Il pagamento (`frame/Payment.java`)

- `count(player, filtro)` (`:41-51`): somma le pile della barra (0-8), dell'inventario (9-35) e della **seconda mano**. Mai il cursore, mai l'armatura.
- `take(player, filtro, quanti)` (`:75-108`): toglie nello stesso ordine e restituisce quanti ne ha presi; `quanti` negativo lancia, 0 non fa nulla. Se tocca la seconda mano manda da sé al client quel posto, perché a schermata aperta il gioco sincronizza solo i 36 slot del menu (`:101-106`; `docs/memoria/trappole.md:76` dice che vale anche per le tinte).
- **La creativa la decide chi chiama**: `player.getAbilities().instabuild` (`station/StationActions.java:168`, `:192`), mai `isCreative()`; è lo stesso valore che la vista porta come `free` (`station/StationMenu.java:221`).
- `payable` (`frame/Payment.java:111-115`) è privato e fa una lista nuova di 37 pile a ogni chiamata: sedici `count` per tick per menu aperto sarebbero 592 pile scorse e sedici liste [calcolo: 16 × 37]. Non è un problema di prestazioni, ma un giro solo è più corto e più pulito (§3.5).
- Lo usano oggi solo la vista (`station/StationMenu.java:223`) e `repair`.

### 1.8 I suoni (`frame/FrameSounds.java`)

`play(livello, punto, suono)` (`:86-96`) suona per tutti quelli vicini, volume e tono 1, e lo scrive nelle registrazioni dei test. Montare e smontare sono `PLAYERS`; `REPAIR`, `LOCK` e `UNLOCK` sono `BLOCKS`; tutti nel punto del telaio (`:43-58`). `DYE_USE` e `BOOK_PAGE_TURN` sono `SoundEvent` semplici sui quattro jar [bytecode]: due voci nell'enum, nessuna cucitura. Il gioco suona `DYE_USE` con `PLAYERS` quando tinge una pecora e con `BLOCKS` su un cartello [bytecode]: `PLAYERS` di M4:395 va bene.

### 1.9 La config

La sezione `Station` ha oggi tre chiavi (`core/config/ExoframesConfig.java:141-145`), convalidate in `core/config/ConfigValidation.java:204-214`. `Ctx.nonNegative(nome, valore, predefinito, massimo)` (`:340-343`) fa già "da 0 a 64, altrimenti il predefinito con una riga nel log". Un file vecchio prende le chiavi nuove in silenzio (M4:354); i casi da estendere sono in `test:configfile/ConfigFileTest.java:152-188`.

---

## 2. Come vive un colore, oggi

### 2.1 Le classi che lo tengono

| Classe | Che cosa tiene | Dove |
|---|---|---|
| `Appearance` | primario, secondario (RGB a 24 bit o `UNPAINTED` = −1) e al più quattro decalcomanie; `DEFAULT` = mai dipinto; nessun metodo per cambiarne uno solo | `core/armor/Appearance.java:10-32` |
| `FrameState` | una `Appearance` per slot; `setAppearance` lancia se lo slot è vuoto; `DEFAULT` toglie la voce | `core/frame/FrameState.java:44`, `:197-216` |
| `PieceData` | i dati di un pezzo sciolto, aspetto compreso | `compat/ItemDataAccess.java:75-81` |
| `SuitSummary` | per pezzo livello, condizione e aspetto: è ciò che vedono gli altri client, sul telaio piazzato e sulla tuta indossata | `compat/SuitSummary.java:50-59` |
| `StationView.PieceInfo` | i due colori, senza decalcomanie | `core/station/StationView.java:197-229` |
| `SuitView` | i colori da disegnare: −1 è già diventato il colore del livello | `compat/client/SuitView.java:54-65`, `:81-83` |
| `TierPalette` | il colore del livello: `8A6F52` e `4A4F55`, uguale per tutti i livelli e per i due telai; **esiste solo sul client** | `client/TierPalette.java:13-32` |

### 2.2 Chi li scrive

Tre chiamate di `setAppearance` fuori dai test [misurato: `grep -rn "setAppearance("`; il grafo ne vede due più una segnalata dalla sua ricerca di controllo]:

| Chi | Dove | Che colori |
|---|---|---|
| il caricamento del registro | `compat/impl/FrameStateCodec.java:162` | quelli salvati |
| il montaggio, a mano o dalla stazione | `frame/FrameFitting.java:78-88` | quelli dell'oggetto; senza dati `DEFAULT` |
| il comando di debug `/exoframe debug wear [heavy] scrap [stato] [primario] [secondario]` | `frame/DebugWear.java:112`, `command/ExoframeCommand.java:198-229` | **qualunque RGB** (`parseColor` `:482-490`): è la via per avere un colore che nessuna tinta fa |

- **La stazione non li scrive mai.** `/exoframe debug place … scrap` monta pezzi non dipinti (`command/ExoframeCommand.java:454-468`).
- **Ricette e bottino non li scrivono**: nessun `color_primary` o `color_secondary` nei dati e negli script [misurato: `grep -rl` su `*.py`, `*.json`, `*.sh`, nessun risultato].
- Un operatore può dare con un comando del gioco un pezzo con i colori nei dati: montarlo li porta sul telaio [dedotto da `frame/FrameFitting.java:78-80`].

### 2.3 Chi li legge

Sul server: il salvataggio (`compat/impl/FrameStateCodec.java:68`), il riassunto (`compat/SuitSummary.java:55`), la vista della stazione (`core/station/StationView.java:278`), l'oggetto smontato (`frame/FrameInteractions.java:269-276`). Sul client: `SuitView.of`, l'anteprima della stazione (`client/StationLayout.java:421-433`), l'icona del posto (`client/StationFramePanel.java:183-190`) e il disegno, dove l'osso `_p1` prende il primario, `_p2` il secondario, `_n` resta bianco (`compat/client/SuitBoneRules.java:147-158`).

### 2.4 Il formato

Chiavi `color_primary` e `color_secondary` (`compat/NbtKeys.java:35-37`), scritte e lette da un solo aiuto per registro, oggetto e riassunto: `compat/impl/PieceTags.java:63-104`. Colore del livello = **chiave assente**.

**Trappola per il dato dei preset:** la lettura riduce a 24 bit (`& 0xFFFFFF`, `PieceTags.java:95`), quindi un −1 scritto davvero tornerebbe bianco `FFFFFF` [calcolo: `0xFFFFFFFF & 0xFFFFFF`]. Il formato dei preset deve passare dagli stessi aiuti, non scriverne altri. **Corretto nella verifica**: `readColor` e `writeColor` sono `private` (`compat/impl/PieceTags.java:94`, `:98`), quindi da un'altra classe non si chiamano. Dal pacchetto si vedono `readAppearance` (`:63`) e `writeAppearance` (`:72`), da usare con le decalcomanie vuote come in dati.md §2.4 [letto].

### 2.5 Il viaggio

| Che cosa succede | Che cosa fanno i colori | Dove |
|---|---|---|
| pezzo fabbricato o trovato | nessun dato: colore del livello | `frame/FrameFitting.java:80` |
| pezzo montato | dall'oggetto allo slot; montare azzera prima lo slot | `frame/FrameFitting.java:78-88`, `core/frame/FrameState.java:97-103` |
| pezzo smontato (mani, stazione) | dallo slot all'oggetto, con durata e moduli | `frame/FrameFitting.java:140-162`, `content/PieceItem.java:86-99` |
| pezzo in un baule, a terra, dato a un altro | restano nell'oggetto; i pezzi non si impilano (`stacksTo(1)`), quindi due colori diversi non si fondono | `content/ModItems.java:103` |
| telaio raccolto a mano | si raccoglie **solo vuoto**: i pezzi sono già usciti con i loro colori, e l'oggetto telaio non ne porta mai | `frame/FrameInteractions.java:223-261`, `content/ExoframeItem.java:98-121` |
| oggetto telaio con pezzi nei dati (solo da comando) | non si posa: "This exoframe carries pieces…" | `content/ExoframeItem.java:171-176` |
| telaio tolto con il comando | ogni pezzo cade a terra con i suoi colori | `frame/FrameRemoval.java:62-77` |
| si entra, si esce, si muore | è lo stesso record che cambia di stato; il segnaposto del torso prende il riassunto con i colori e lo rifà quando cambia | `frame/FrameEntry.java:120-173`, `:205-250`; `frame/SlotGuard.java:92-140` |
| riparazione, kit, danno | non li toccano | `station/StationActions.java:188-189` |
| cambio sul telaio piazzato | `FramePlacement.refreshView` rifà il riassunto dell'entità; se l'entità non è caricata lo riprende dal record quando torna | `frame/FramePlacement.java:150-164` |

**Un pezzo sciolto dipinto è identico a uno non dipinto** nell'inventario e nel baule: il suggerimento dice solo la durata o "new" (`content/PieceItem.java:132-140`) e nessun modello ha una tinta [misurato: `grep -rn tintindex` e dei gestori di colore degli oggetti, nessun risultato]. Il design non chiede altro; è un'aggiunta possibile, non un difetto della 4b-2.

### 2.6 Che cosa cambia con il pesante

Nei dati, nulla: stesse classi, stesse chiavi, stessi pezzi, stesso colore del livello. La corporatura è fissa nello stato (`core/frame/FrameBuild.java:20-31`) e sceglie solo la geometria. Cambia **dove** il secondario si vede, in cubi per stato, uguali nei quattro stati [misurato con `p2_count.py` sulle due `geo/*.geo.json`; per il pesante lo stesso di P:303-314]:

| Pezzo | Oggi `_p1` / `_p2` / `_n` | Pesante `_p1` / `_p2` / `_n` |
|---|---|---|
| elmo | 6 / 2 / 5 | 12 / 35 / 6 |
| torso | 33 / 17 / 7 | 71 / 26 / 1 |
| ogni braccio | 4 / 4 / 0 | 22 / 7 / 2 |
| ogni gamba | 77 / **0** / 0 | 32 / **20** / 0 |

Sommando i quattro stati, `_p2`: oggi 8, 68, 16, 0 (i numeri di M4:243); pesante 140, 104, 28, 80 [calcolo].

- La regola scritta dal design ("vero se e solo se almeno un osso `_p2` di quel pezzo ha almeno un cubo", M4:243, e la scelta 28, M4:508), applicata alla geometria del pesante, dà **vero** per le sue gambe.
- I pezzi sono comuni ai due telai: una gamba dipinta nel secondario sul pesante e montata su quello di oggi tiene il colore senza mostrarlo, e lo mostra di nuovo quando torna sul pesante.
- Il pezzo **rotto** ha gli stessi cubi degli altri stati: si dipinge e si vede.
- **Accendere quel secondario non chiede disegni nuovi**: i 20 cubi per gamba si disegnano già oggi con il secondario del pezzo, che senza vernice è `4A4F55` (`compat/client/SuitBoneRules.java:147-158`, `client/TierPalette.java:13-32`). Dipingerli cambia solo la tinta.
- Una copia della vista con i colori in prova deve tenere corporatura e luci: `new SuitView(pezzi)` dà il telaio di oggi con le luci accese (`compat/client/SuitView.java:39-46`; P:994).

---

## 3. Verniciare su questo codice (proposta)

### 3.1 Le regole pure, uguali su server e client

```java
// core/station, Java puro
enum PaintRegion { PRIMARY, SECONDARY }

final class PaintRegions {                    // l'unica regola di quali regioni si dipingono
    static boolean has(FrameBuild build, PieceSlot slot, PaintRegion region);
}                                             // falso solo per SECONDARY delle gambe su STANDARD

final class DyePalette {                      // le sedici tinte, in ordine di DyeColor
    static final int DYES = 16;
    static int rgb(int dye);                  // la tabella di M4:230-239, interi
    static String name(int dye);              // "black"
    static OptionalInt byRgb(int rgb);        // esatto; vuoto per un colore che nessuna tinta fa
}

record Colors(int primary, int secondary) {   // ciascuno RGB o Appearance.UNPAINTED
    static Colors of(Appearance look);
    int get(PaintRegion region);
    Colors with(PaintRegion region, int colour);
    Appearance over(Appearance old);          // questi due colori, le decalcomanie di old
}

record ColorPreset(Map<PieceSlot, Colors> slots) {   // slot assente = applicandolo non si tocca
    static final ColorPreset EMPTY;
}

record PaintPlan(Map<PieceSlot, Colors> after, List<Cost> costs, boolean notADye) {
    record Cost(int dye, int units) {}        // units > 0, in ordine di tavolozza
    enum Check { NOTHING, NOT_A_DYE, MISSING, READY }
    static Map<PieceSlot, Colors> mounted(FrameState state);
    static PaintPlan paint(FrameBuild build, Map<PieceSlot, Colors> mounted, int selection,
            PaintRegion region, int colour, int dyesPerRegion);
    static PaintPlan preset(FrameBuild build, Map<PieceSlot, Colors> mounted, ColorPreset preset,
            int dyesPerRegion);
    Check check(List<Integer> have, boolean free);
    Optional<Cost> firstMissing(List<Integer> have);
}
```

- `after` ha solo gli slot che cambiano davvero. Vuoto = nulla da fare.
- `check`, in quest'ordine: `after` vuoto → `NOTHING`; `free` → `READY`; `notADye` → `NOT_A_DYE`; una tinta che non basta → `MISSING`; altrimenti `READY`.
- La forma è quella di `RepairRule` (`needs`, `check`, `plan`: `core/station/RepairRule.java:165-319`), e il client la userebbe come `repairNeeds()` (`core/station/StationView.java:319-324`).
- **Lo stesso piano dà quattro cose alla schermata**: il costo sotto il mouse, spento o acceso, i colori dell'anteprima in prova (`after`), il motivo del rifiuto. Così ciò che si vede prima di pagare è ciò che il server farà.

### 3.2 Il gestore sul server

```java
// station
final class StationPaint {
    static Outcome paint(StationMenu menu, ServerPlayer player, PlacedFrame frame, PaintRegion region, int colour);
    static Outcome applyPreset(StationMenu menu, ServerPlayer player, PlacedFrame frame, int preset);  // 0-2
    static Outcome savePreset(ServerPlayer player, PlacedFrame frame, int preset);                      // 0-2
    static StationView.PaintInfo info(ServerPlayer player, ExoframesConfig.Station config);
    private static Outcome carryOut(StationMenu menu, ServerPlayer player, PlacedFrame frame, PaintPlan plan);
}
final class DyeStacks {                       // fra gli stack del gioco e la tavolozza
    static OptionalInt dyeOf(ItemStack stack);
    static List<Integer> count(ServerPlayer player);
    static void take(ServerPlayer player, PaintPlan.Cost cost);
    static StationView.ReplyArg nameArg(int dye);
}
// frame/Payment, in più
static int[] countBy(ServerPlayer player, ToIntFunction<ItemStack> kind, int kinds);   // un giro solo su payable
```

`carryOut`, uguale per dipingere e applicare un preset:

1. `free` = `instabuild`; i conti con `DyeStacks.count`;
2. `NOTHING` → `REFUSED` muto; `NOT_A_DYE` → risposta e `REFUSED`; `MISSING` → risposta con numero e nome della prima tinta che manca, e `REFUSED`;
3. **un** `updatePlaced`: per ogni voce di `after`, `s.setAppearance(slot, colori.over(s.appearance(slot)))`; falso → `FAILED` (la risposta la mette `press`, `station/StationActions.java:130-132`);
4. solo dopo, e solo se non `free`, `DyeStacks.take` per ogni costo;
5. `FramePlacement.refreshView`, un suono `PAINT` nel punto del telaio, `DONE` senza risposta.

Il piano va calcolato **prima** di `updatePlaced`: un'eccezione dentro la modifica lascia lo stato scritto a metà e segnato da salvare (`compat/impl/FrameRegistry.java:270-282`).

In `press` sei casi nuovi, e con loro ogni tipo che scrive ha un gestore: `handled` se ne va e lo `switch` diventa completo senza `default` che accetti tipi nuovi in silenzio (restano le tre scelte, già uscite prima).

### 3.3 Ogni regola di §5.9 al suo posto

| Regola del design | Dove va |
|---|---|
| sedici tinte dagli interi, mai dai decimali (M4:228) | `DyePalette`. Id, nomi e interi sono gli stessi sui quattro jar, e i sedici RGB sono tutti diversi [misurato con `dye_table.py` sul bytecode di `DyeColor`]. Il gioco dà il colore con metodi diversi: `float[] getTextureDiffuseColors()` su 1.20.1, `int getTextureDiffuseColor()` su 1.21.1 [bytecode]. I test in mondo non hanno condizioni di versione: gli RGB si fissano in JUnit come numeri; indice, nome e oggetto si legano al gioco in mondo |
| la tinta si riconosce con `DyeItem` e `getDyeColor()` (M4:228) | `DyeStacks.dyeOf`: id 0-15, il resto non è una tinta della stazione. Classe e metodi uguali sui quattro jar [bytecode] |
| per pezzo e per regione, "All" = la stessa regione di tutti i pezzi montati (M4:243) | `PaintPlan.paint`, con la scelta del menu |
| le decalcomanie non si toccano | `Colors.over` |
| gambe: secondario spento e rifiutato | `PaintRegions.has`, sulla corporatura dello stato |
| una tinta per ogni regione che cambia; stesso colore gratis e senza effetto (M4:245) | `PaintPlan`: una regione uguale non entra in `after` né nei costi |
| il colore del livello è gratis | `UNPAINTED` non entra nei costi |
| in creativa è gratis | `free` in `check`, e nessun `take` |
| mancano tinte: nulla cambia | `check` prima di `updatePlaced`; vale anche con "All": tutto o niente |
| tutti i client vedono il telaio ridipinto | `FramePlacement.refreshView` (la stessa strada del montaggio) |
| i pezzi sciolti non si dipingono | nessun codice |
| suono `PAINT` | `FrameSounds.Sound.PAINT(DYE_USE, PLAYERS)` |

**Il nome della tinta** viene dall'id del gioco base, `item.minecraft.<nome>_dye` ("Black Dye"), non da `DyeItem.byColor`: il costruttore di ogni `DyeItem` si scrive in quella mappa e una tinta di un'altra mod con lo stesso colore prende il posto di quella del gioco [bytecode]. Il nome lo traduce il client, quindi è nella lingua del giocatore; tutto il resto è in inglese (M4:946).

### 3.4 I casi limite

| Caso | Esito | Il giocatore legge | Suono | Paga |
|---|---|---|---|---|
| slot scelto vuoto, anche svuotato un attimo prima da un altro | `REFUSED` | nulla (M4:201) | — | nulla |
| scelta la cella; "All" senza pezzi | `REFUSED` | nulla | — | nulla |
| secondario di una gamba del telaio di oggi | `REFUSED` | nulla: il pulsante è spento e lo dice il suggerimento | — | nulla |
| "All" e secondario sul telaio di oggi | `DONE` sugli altri pezzi, le gambe si saltano | — | `PAINT` | le regioni cambiate |
| il colore c'è già su tutti i bersagli | `REFUSED` | nulla | — | nulla |
| il colore c'è già su alcuni | `DONE` | — | `PAINT` | solo quelle che cambiano |
| pezzo con decalcomanie | `DONE`, restano | — | `PAINT` | come gli altri |
| pezzo rotto | `DONE` | — | `PAINT` | come gli altri |
| tinte che non bastano | `REFUSED`, nulla a metà | "You need: 6 × Black Dye" | — | nulla |
| tinte sul cursore | non contano; se le ha tutte lì, il quadratino di quel colore si spegne | come sopra | — | mai |
| tinte nella seconda mano | contano; si prendono per ultime, e `take` avvisa il client | — | `PAINT` | sì |
| creativa (`instabuild`) | `DONE` senza guardare i conti | — | `PAINT` | nulla |
| costo 0 nella config del server | `DONE` per tutti | — | `PAINT` | nulla |
| il proprietario blocca il telaio mentre un altro ha la schermata | il clic non arriva a `press`; la schermata si chiude al tick dopo | "The exoframe is no longer available at the station", sulla barra delle azioni | — | nulla |
| telaio indossato, raccolto o tolto | lo stesso | lo stesso | — | nulla |
| la stazione si rompe, il giocatore si allontana o muore | la schermata si chiude | nulla | — | nulla |
| clic arrivato dopo la chiusura | lo scarta il gioco (numero del menu) | nulla | — | nulla |
| clic in ritardo su una vista vecchia | si calcola sullo stato di **adesso** | — | `PAINT` | ciò che cambia davvero: può essere più o meno del costo che leggeva, al massimo di un tick di ritardo più la rete |
| due giocatori alla stessa stazione, stessa tinta | in fila sul thread del server; il secondo non cambia nulla | nulla | uno | solo il primo |
| due giocatori, tinte diverse | vince l'ultimo; la vista dell'altro cambia entro un tick | — | due | tutti e due |
| due scritture dello stesso menu nello stesso tick | `THROTTLED` | nulla | — | nulla |
| il registro rifiuta la scrittura | `FAILED` | "Change failed: see the server log" | — | nulla |
| l'entità del telaio non è caricata | `DONE`; i colori si vedono quando torna | — | `PAINT` | sì |

Il più che un clic può costare [calcolo, con il costo massimo di 64]: 6 × 64 = 384 tinte dipingendo, 12 × 64 = 768 con un preset, su 37 × 64 = 2 368 che si possono portare.

**Preset (§5.10).**

| Caso | Esito | Il giocatore legge | Suono |
|---|---|---|---|
| applicare | `carryOut` con `PaintPlan.preset`: per ogni slot con una coppia **e** un pezzo, primario e secondario se la regione c'è; un solo `updatePlaced` | — | `PAINT` |
| preset vuoto, o tutto già uguale | `REFUSED` | nulla | — |
| manca più di una tinta | `REFUSED`, nulla cambia | la prima che manca nell'ordine della tavolozza | — |
| un colore che nessuna tinta fa, in una regione che cambierebbe | `REFUSED` tutto; in creativa `DONE` | "The preset has a colour no dye makes" | — |
| salvare | la coppia di colori di ogni slot montato, al posto del preset di prima; gratis | — | `PRESET_SAVED` |
| salvare in un registro dei preset in sola lettura | `REFUSED` | nulla: il pulsante è già spento | — |
| due giocatori alla stessa stazione | i preset sono del giocatore: ognuno vede e salva i suoi | | |

- Salvare usa il turno di scrittura e `canUse` come le altre (`writes()` è vero, `core/station/StationAction.java:125-127`), ma **non tocca il telaio**: niente `updatePlaced`, niente `refreshView`. Le frasi "Vero se l'azione cambia il telaio" (`:121-124`) e "Il telaio è cambiato" (`station/StationActions.java:57`) vanno corrette.
- **Sola lettura.** Un dato di uno schema più nuovo non si legge ("come il registro", M4:329; il registro in quel caso esce prima di leggere le voci, `compat/impl/FrameRegistryFormat.java:108-114`), e un file illeggibile nemmeno. In tutti e due i casi il server ha tre preset vuoti: "applica" non ha nulla da applicare.

### 3.5 La vista: che cosa portare perché il client non conti

```java
// dentro core/station/StationView: quattordicesimo componente, dopo build
record PaintInfo(List<Integer> dyes, int dyesPerRegion, int presetDyesPerRegion,
        List<ColorPreset> presets, boolean presetsReadOnly) { static final PaintInfo NONE; }
Map<PieceSlot, Colors> colours();            // dai PieceInfo, per PaintPlan
StationView withPaint(PaintInfo paint);      // come withReply; withSelection e withReply lo tengono
```

| Alla schermata serve | Da dove |
|---|---|
| quadratino spento o acceso | `dyes.get(i)`, oppure `free` |
| costo dell'azione sotto il mouse, che cosa manca, "You have N" | `PaintPlan.paint(...)` o `.preset(...)` su `colours()`, `build()`, `selection()`, i due costi e i conti |
| colori in prova nell'anteprima | `after` dello stesso piano |
| regione "Secondary" spenta | `PaintRegions.has` con `build()` |
| le tre strisce dei preset, "empty" | `presets` |
| "salva" spento | `presetsReadOnly` |

**Byte** [calcolo], in coda alla risposta: 16 conti (intero variabile, al più 5) = 80; 2 costi (0-64) = 2; un byte con i tre bit "questo preset c'è" e il bit della sola lettura = 1; tre preset da 1 + 6 × 8 = 147. Totale 230 → **636 + 230 = 866**. Una vista di tutti i giorni (sei pezzi Rottame, cella piena, tre preset pieni, nessuna risposta) va da 145 a 311.

- In coda i byte di oggi restano un prefisso: `TODAYS_FULL_VIEW` (`test:station/StationViewCodecTest.java:48-60`) e la vista nuda di 7 byte (`:142`) si allungano di 19 zeri con `PaintInfo.NONE` [calcolo: 16 + 2 + 1].
- `new StationView(` compare 37 volte, 32 nei test JUnit [misurato: `grep -rn`]: tenere un costruttore a 13 argomenti che mette `NONE`, come si è fatto per la corporatura (`core/station/StationView.java:97-102`).
- **I conti in una `List<Integer>` immutabile, non in un `int[]`**: l'uguaglianza dei record sugli array guarda il riferimento, e la vista ripartirebbe a ogni tick (`station/StationMenu.java:425`).
- `viewFor` (`station/StationMenu.java:214-224`) aggiunge `.withPaint(StationPaint.info(player, config.station))`: una riga.

### 3.6 I testi

Larghezze [misurate con `text_width.py` sui font del gioco, uguali su 1.20.1 e 1.21.1]; la riga tiene 127 pixel per riga, due righe. Il segno `×` c'è nel primo file del font predefinito delle due versioni, sulla stessa linea delle lettere, largo 6 [misurato].

| Testo | Pixel | Righe |
|---|---|---|
| Cost: 6 × Black Dye | 96 | 1 |
| Cost: 6 × Light Gray Dye (il nome più lungo) | 122 | 1 |
| Cost: 12 × Light Gray Dye | 128 | **2**: di un pixel, ed è lo spazio dopo l'ultima lettera |
| You need: 6 × Black Dye | 120 | 1 |
| You need: 6 × Light Gray Dye | 146 | 2 |
| The preset has a colour no dye makes | 196 | 2 |

Con il nome tradotto in un'altra lingua può servire più posto: le risposte si tagliano già da sé (`client/StationLayout.java:784-819`), la riga dei costi dovrà fare lo stesso.

Chiavi nuove che toccano il server: `message…station.not_a_dye` (in `StationTexts.KEYS`). Cambiano forma, se si sceglie `×`: `gui…station.cost`, `gui…station.missing`, `message…station.missing` ("%s %s" → "%s × %s") e il suggerimento "+%s points, %s" (`client/StationRepairPanel.java:180-195`). Torna alla 4b-2 anche la riga `tooltip…station.what`, "Repairs, paints and fits the pieces of a placed exoframe" (M4:379): il piano della 4b-1 l'ha rimandata a quando i tre verbi fossero veri (decisione 15, `docs/superpowers/plans/2026-12-04-m4b1-riparare.md:490`), e oggi `content/StationItem.java:21-23` ne ha due su tre.

---

## 4. Le classi nuove e l'ordine

### 4.1 Nuove (righe stimate con i Javadoc nello stile del progetto)

| Classe | Una responsabilità | Righe |
|---|---|---|
| `core/station/DyePalette` | la tabella delle sedici tinte | 90 |
| `core/station/PaintRegion` (enum) | le due regioni | 12 |
| `core/station/PaintRegions` | quali regioni ha un pezzo su una corporatura | 45 |
| `core/station/Colors` | la coppia di colori di un pezzo | 60 |
| `core/station/ColorPreset` | un preset | 70 |
| `core/station/PaintPlan` | che cosa cambia, quanto costa, si può | 220 |
| `station/DyeStacks` | dagli stack alle tinte e ritorno | 80 |
| `station/StationPaint` | i sei tipi di pulsante nuovi | 200 |
| `compat/PresetAccess`, `compat/impl/PresetAccessImpl`, `PresetSavedData`, `PresetTags` | la cucitura e il dato dei preset (li studia il lettore "dati") | 60 + 70 + 250 + 100 |

Metro: `RepairRule` è 349 righe, `RepairMaterial` 113, `StationActions` 250 [misurato: `wc -l`]. `StationMenu` è già a 485: lì solo la riga di `viewFor`.

Ogni tipo nuovo di `core/` va nominato in un test (regola 1c di `tools/check_sources.sh`); le condizioni di versione possono stare solo in `compat/impl/`, `platform/` e `compat/Ids.java` (regola 6): `PresetSavedData` ne ha bisogno, il resto no.

### 4.2 Modificate

`core/station/StationView` (+70), `station/StationViewCodec` (+60, Javadoc del formato e dei byte), `station/StationMenu` (+3), `station/StationActions` (sei casi, via `handled`, Javadoc `:42`, `:57`, `:71-72`), `core/station/StationAction` (solo Javadoc `:34-35`, `:121-124`), `station/StationTexts`, `frame/FrameSounds` (due voci e la tabella del Javadoc `:22-33`), `frame/Payment` (+25), `core/config/ExoframesConfig` e `ConfigValidation` (due interi, costante `MAX_DYES_PER_REGION` = 64), `compat/Compat` (`presets()`), `RedstoneExoframes.java:106-121` (le classi di test), `content/StationItem` (una riga), `README.md:41`, `docs/compat.md:276-280`.

### 4.3 L'ordine, un pezzo rivedibile alla volta

| # | Che cosa | Dipende da | Come si prova |
|---|---|---|---|
| 1 | le due chiavi di config; `DyePalette`, `PaintRegion`, `PaintRegions`, `Colors`, `PaintPlan.paint` | — | solo JUnit; `PaintRegionsTest` conta i cubi delle **due** geometrie con l'aiuto che c'è già (`test:art/HeavyGeometryTest.java:652`) |
| 2 | `Payment.countBy`, `DyeStacks`, `PaintInfo` senza preset nella vista e nel codec | 1 | JUnit del codec; in mondo: i sedici oggetti del gioco ↔ indice ↔ nome sulle quattro varianti, il conto con la seconda mano e senza il cursore |
| 3 | `StationPaint.paint`, 32-48 e 64-80, suono, testi | 2 | in mondo, sul banco dei test (`gametest/GameTestKit.java:1149`): i casi di §3.4 |
| 4 | la schermata: regioni, tavolozza, predefinito, anteprima, riga dei costi | 2 (può andare in parallelo con 3) | JUnit di `StationLayout`, poi il client vero |
| 5 | `ColorPreset`, `PaintPlan.preset`, la cucitura e il dato salvato | 1 | JUnit; in mondo la sola lettura e il file rovinato |
| 6 | `applyPreset`, `savePreset`, i preset nella vista (866 byte) | 3, 5 | in mondo, con due giocatori |
| 7 | le tre righe dei preset nella schermata | 4, 6 | client vero |
| 8 | un'etichetta diversa per uno dei due "All", la riga `.what`, `README`, `docs/compat.md`, scatti, server dedicato, checklist | tutti | — |

È l'ordine di M4:466 con la vista messa prima del gestore: così la schermata può partire senza aspettarlo.

Prove in mondo che la parte server non può saltare: una regione costa una tinta e l'entità cambia nello stesso tick; "All" primario conta sei; il secondario di "All" conta quattro sul telaio di oggi e sei sul pesante; stesso colore, colore del livello e creativa non pagano; tinte che mancano, niente a metà; ordine barra, inventario, seconda mano, mai il cursore; scrittura rifiutata (`GameTests.refusePlacedUpdates`), nulla preso; slot svuotato da un altro; due menu con la stessa tinta pagano una volta; le decalcomanie restano; un pezzo dipinto smontato e montato sull'altro telaio tiene i colori. I giocatori finti hanno un UUID a caso ciascuno (`compat/impl/GameTestsImpl.java:138`): i preset di un test non toccano quelli di un altro.

---

## 5. Le decisioni da prendere

| # | Scelta | Consiglio | Perché |
|---|---|---|---|
| 1 | Il secondario delle gambe del pesante | **Acceso** sul pesante, spento sul telaio di oggi: `PaintRegions.has(corporatura, slot, regione)` | È la regola scritta dal design (almeno un cubo `_p2`), applicata alla geometria che c'è; il design del pesante la lascia a questo piano (P:524). Alla domanda 6 il proprietario ha detto "fai tu per me è uguale" (M4:523): la scelta è di chi coordina. Da dirgli nel messaggio di fine parte |
| 2 | Una regola per dipingere e una per i preset, o una sola | **Una sola**, `PaintPlan`, al posto di `PresetPlan` | Stessi cambi, stessi costi, stessa anteprima, stessi rifiuti; cambia solo da dove viene il colore di arrivo |
| 3 | Che numero va in "You need: N" | **Il totale del clic**, non quanto manca | È lo stesso numero di "Cost: N", ed è il minimo per fare qualcosa: la vernice è tutto o niente. Nella riparazione quel numero è sempre 1 (`station/StationActions.java:180-183`), anche lì il minimo per cominciare |
| 4 | Il numero davanti al nome (M4:976) | **"2 × Black Dye"**, anche per il ferro, con `×` nel file di lingua | Toglie il problema del plurale; il segno c'è nei font delle due versioni; un argomento non può portarlo (solo ASCII) |
| 5 | Il costo di un preset di più colori | Riga: "Cost: N dyes" e, se manca, la prima che manca; l'elenco completo nel suggerimento di "applica", una riga per tinta | Due righe da 127 pixel tengono una tinta sola; i dati ci sono già tutti in `costs` e nei conti. Serve un testo nuovo |
| 6 | Il testo del gratis fuori dalla creativa | Una chiave nuova, **"Free"** (24 pixel) | Serve per il colore del livello e per un costo 0 in config: "Free in creative" lì sarebbe falso |
| 7 | "Il colore c'è già" e gli altri rifiuti senza effetto | **Muti**, senza suono | M4:245 "non costa e non fa nulla"; la riparazione tace allo stesso modo quando non ha un bersaglio |
| 8 | Il colore che nessuna tinta fa | Si guarda solo nelle regioni che **cambierebbero**; rifiutato fuori dalla creativa anche con il costo a 0 | Una regione già uguale non si paga, quindi non deve bloccare il resto; una regola sola, che non dipende dalla config |
| 9 | Salvare da un telaio senza pezzi | **Rifiutato**, pulsante spento | Alla lettera (M4:251) cancellerebbe il preset che c'era |
| 10 | Il secondario delle gambe dentro un preset salvato sul telaio di oggi | Si salva **ciò che lo stato tiene** | Applicato al pesante riporta le gambe al colore del livello, gratis, e l'anteprima lo mostra prima. Saltarlo vorrebbe un segno nuovo nel formato (il −1 non si può scrivere, §2.4) |
| 11 | I preset in sola lettura | Preset vuoti, tutti e due i pulsanti spenti, con il testo già previsto | Non c'è nulla di leggibile da applicare (§3.4) |
| 12 | Pezzi rotti | Si dipingono | Il design non li esclude, i cubi ci sono in ogni stato |
| 13 | Dove stanno i gestori | `station/StationPaint`; `StationActions` smista soltanto | `StationActions` è a 250 righe e `reply` è visibile solo nel package `station` |
| 14 | Dove stanno i dati nuovi nella vista | Un record `PaintInfo` in coda, sempre scritto | I byte di oggi restano un prefisso. Il bit 7 delle bandierine ("i dati ci sono") lascerebbe intatti i test, ma nel gioco vero non sarebbe mai spento |
| 15 | I colori nel suggerimento di un pezzo sciolto | **Fuori dalla 4b-2** | Il design non lo chiede; da nominare al proprietario come idea |

---

## 6. I rischi

1. **Più clic nello stesso tick.** Dopo uno scatto della rete "scegli, dipingi, scegli, dipingi" può arrivare tutto insieme: passa la prima scrittura, la seconda è `THROTTLED` e muta, la scelta intanto è andata avanti. È la regola del design (M4:422), ma con la vernice capita più che con la riparazione. Il giocatore vede il colore vecchio e riclicca; non paga nulla.
2. **Salvare è accanto ad applicare** e sostituisce senza chiedere (M4:251): un clic sbagliato perde il preset. Almeno il suggerimento deve dire che sostituisce.
3. **La vista che riparte a ogni tick**, se nel record entra un array o una lista non immutabile (§3.5). Il test che conta gli invii (`viewsSent`) lo prende.
4. **`TODAYS_FULL_VIEW` e i 650 byte** cambiano in modo voluto: chi rivede deve vedere che i byte vecchi sono un prefisso dei nuovi, non un'altra stringa.
5. **Il cursore.** Chi prende le tinte in mano dentro la schermata vede spegnersi quel colore e legge "You need". È la regola di oggi del ferro, ma qui la tentazione di trascinare la tinta sul telaio è più forte. Lo spieghi la checklist, o il suggerimento.
6. **Il secondario nascosto.** Una gamba dipinta sul pesante porta il colore sul telaio di oggi senza mostrarlo; "All" secondario lì la salta e il colore resta. Non costa nulla e non si perde: va solo detto in un Javadoc.
7. **Tinte di altre mod.** Contano se estendono `DyeItem` e hanno uno dei sedici colori (M4:228); un colore aggiunto da altri (id oltre 15) va ignorato, non deve uscire dalla lista di sedici.
8. **`isCreative()` al posto di `instabuild`.** Il giocatore finto dei test (`mockServerPlayer`) dice sempre `isCreative()`, mentre le sue capacità seguono la modalità di gioco (`compat/impl/GameTestsImpl.java:173-177`, `:202`): con il controllo sbagliato in sopravvivenza non pagherebbe mai. Una prova lo prende solo se conta le tinte rimaste: guardare il colore non basta.
9. **I preset non stanno nella coppia di salvataggi dei giocatori e del registro**: dopo un crash possono tornare indietro da soli. Accettato dal design (M4:335).
10. **Un colore di debug su un telaio altrui.** Un operatore può dipingere con qualunque RGB; chi salva quel preset lo potrà applicare solo in creativa. Va provato, ma non è l'unica strada per `NOT_A_DYE`. **Corretto nella verifica**: ci si arriva anche con un pezzo che ha già il colore nei suoi dati e viene montato (§2.2, `frame/FrameFitting.java:78-88`) e con un file dei preset scritto a mano: la regola sta sul colore, non su chi l'ha messo.

---

## 7. Sbagliato o non più vero

**Design della stazione (M4).**

| Riga | Dice | È |
|---|---|---|
| 243 | `hasSecondary(slot)`; "ogni gamba 0" | vero solo per il telaio di oggi: sul pesante 80 cubi per gamba nei quattro stati, e la regola vuole la corporatura |
| 428 | `PaintRegionsTest`: "le ossa `_p2` delle gambe senza cubi" | due geometrie: il test le conta tutte e due |
| 366 | "Legs have no secondary colour yet" | vero solo sul telaio di oggi, mentre le stesse gambe sul pesante ce l'hanno: consiglio "Legs have no secondary colour on this exoframe" |
| 253, 419 | preset in sola lettura: "applica" funziona | in quei casi il server non ha letto nessun preset (§3.4) |
| 245, 153, 369, 373 | "Ti manca: 2 Tinta nera" e gli altri testi italiani | la mod è solo in inglese (M4:946) |
| 358 | due file di lingua con le stesse chiavi | uno solo, `en_us.json` |
| 429 | 256 test in mondo per variante all'inizio della 4b | oggi 318, e 516 JUnit (P:1200) |
| 823 | la vista più grande sotto i 650 byte | era il tetto della 4b-1; con la 4b-2 866, e resta il kilobyte |
| 796 | l'elenco di ciò che resta alla 4b-2 | mancano l'etichetta di uno dei due "All" (M4:533), la forma del numero (M4:976), la riga `.what` della stazione (M4:379) e le regioni per corporatura (P:524) |
| 437 | `PresetPlan` fra le classi di `core/station` | consiglio una classe sola (decisione 2) |

**Regole di questa ricognizione.** "The legs keep their primary colour only (question 6)" fra le risposte del proprietario: la sua risposta è "fai tu per me è uguale"; il solo primario è la scelta di chi coordina, sul telaio di oggi (M4:523).

**Ricognizione del 4/12 (R).** Le righe si sono spostate; i fatti cambiati:

| R | Dice | Oggi |
|---|---|---|
| 22 | `StationMenu` a 435 righe, `:58` | 485 righe, `:67` |
| 24-25, 31 | `select` `:257-266`, `takeWriteTurn` `:272-274`, `viewFor` `:192-197`, `broadcastChanges` `:346-383` | `:306-315`, `:321-323`, `:214-224`, `:397-433` |
| 26 | `StationView` `:39-41` | `:52-54`; in più punti, materiale, conto, risposta e corporatura |
| 37, 39 | sei bandierine; 188 byte la vista più grande | sette; 636 byte |
| 49-50 | `clickMenuButton` del client `:285-293`; il server ignora 24 e 25 | `:334-342`; riparano |
| 169 | "Non esiste un aiuto comune per pagare" | `frame/Payment.java` |
| 548 | il magenta e il viola della tavolozza in `docs/memoria/mappa.md:134` | `:143` |

**Commenti del codice da correggere con la 4b-2** (o con un ritocco a parte): `core/station/StationAction.java:34-35` (i numeri ignorati) e `:121-124`; `station/StationActions.java:42`, `:57`, `:71-72`; `core/station/StationView.java:36-40`; `compat/SuitBones.java:8` (nomina una geometria sola); `command/ExoframeCommand.java:120-123` (dice che la stazione scrive i testi del comando dopo il lucchetto: ha chiavi sue, `station/StationTexts.java:84-86`).

---

## 8. Non chiuso

| Che cosa | L'osservazione che lo chiude |
|---|---|
| il telaio piazzato mostra il colore nuovo subito, nel client vero, sulle quattro varianti (la strada è quella del montaggio, già vista funzionare) | uno scatto: dipingi, chiudi, guarda il telaio nel mondo, per variante |
| l'icona della seconda mano si aggiorna a schermata aperta quando si pagano tinte da lì (stesso `take` del ferro) | sul PC, in sopravvivenza, dieci tinte nella seconda mano e un clic |
| il secondo giocatore vede il cambio di colore e la sua vista aggiornata | due client sullo stesso server, nella checklist |
| il secondario acceso sulle gambe del pesante piace | l'anteprima della stazione con le gambe di un colore diverso, guardata dal proprietario |
