> **From the plan header.** Its Global Constraints bind this task. The
> rest is context for the whole plan, not work for this task: your
> requirements are the Task 1 section after the line of dashes.

# Exoframe pesante, pezzo 4p-2 — Fabbricarlo, e la stazione: piano di implementazione

**Goal:** sulle quattro varianti il pesante si fabbrica (`BKB` / `BRB` / `BKB`), sta nella scheda creativa con la sua icona e un suggerimento che dice quanto spazio vuole e che cosa costa, si piazza dall'oggetto dove ci sono cinque blocchi liberi, anche sulla stazione, e mai dentro un altro telaio, neanche posandolo su un ripiano accanto alla testa di un pesante; la stazione lo mostra intero a 22 pixel per blocco e lo monta, smonta e ripara; a mano, da terra, si arriva a ogni suo pezzo, elmo compreso; protegge, consuma e rallenta tre volte il telaio di oggi, con tre moltiplicatori nella config; le luci di tutti e due i telai si spengono senza cella o a 0 RE; la stazione di manutenzione si fabbrica con un'incudine e un blocco di redstone. Per il resto il telaio di oggi è quello di prima. `m4p2_shots.sh`, le sequenze di oggi e i server dedicati lo provano nel cloud, la checklist `m4p2-pesante-banco-e-stazione.md` sul PC.

**Architecture:** quattro fili, ciascuno con un posto solo per la sua regola. *La corporatura alla stazione*: `StationView` prende un componente `build`, che viaggia nel bit 6 delle bandierine e che `withSelection` e `withReply` tengono; i numeri che ne dipendono sono dati, i pixel per blocco dell'anteprima in `client/BuildLook`, i confini dei clic e la coda della fascia di mezzo in `core/frame/FrameBuild`. *Il per 3*: vive in `core/frame/FrameRules`, sul solo server, dalla corporatura dello stato e dalla sezione `heavy` della config; `EnergyMeter` conta il tick in `long`. *La ricerca dei telai*: i tre posti che cercano un telaio che tocca un riquadro passano da `FramePlacement.framesTouching`, che guarda più in basso di quanto fa il gioco. *Le luci*: "accesa" nasce in `SuitSummary.of` dalla cella, viaggia nel tag `visual` solo quando è falsa (`unlit`), la copia `SuitView`, e la passata `GlowLayer` ridisegna la maschera scura, con la luce del posto, quando è falsa. Dati e icona li scrivono i generatori di `tools/`; le sequenze del client vero mettono in comune lo scheletro in `tools/client/measure_lib.sh`, e `m4p2_shots.sh` nasce lì sopra.

**Tech Stack:** Java 17/21, Stonecutter 0.9.8, Architectury Loom e API 9.2.14 / 13.0.11, GeckoLib 4.8.4 / 4.9.3, Gson per la config, GameTest, JUnit 5, Python 3 con la sola libreria standard (`tools/gen_data.py`, `tools/gen_placeholders.py`), bash con xdotool e ImageMagick 6 per il client vero senza schermo.

**Spec:** `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`, vincolante: §12 "Le decisioni della 4p-2" e §6.2, con il suo blocco "Prove che con il difetto devono essere rosse"; dove una riga di §12 contraddice una sezione prima, vale §12. Con §2, §3, §4.5, §7, §8 e §11. Il design M4, `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`: §5.1, §5.16, §9 (domande 7 e 13), §16-§20 per le luci e le sequenze. Sfondo, con file e righe: la ricognizione `docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md` ("RB§", come nel design). Dove il design tace decide questo piano, in "Decisioni del piano", in fondo.

**Fuori da questa parte (non si toccano):** la grafica vera del pesante e il suo pacchetto (4p-3), la telecamera più lontana in terza persona (spike 6), un aggancio sul campo visivo (domanda 12), le tinte della 4b-2, la 4e, M5; il lampo allo scambio dei torsi, `readTrusted` con una corporatura sconosciuta, i secchi su Fabric 1.20.1 e tutto ciò che serve solo a una terza corporatura (§12.12); i metodi senza corporatura e senza chiamanti di `client/PilotPose.java` (il file non si apre); `docs/memoria/` e `graphify-out/`, che sono di chi coordina.

**Le domande del proprietario su questa parte** (design §3.12 e §12; si segue il valore "intanto"):

| Domanda | Valore seguito | Dove sta (un cambio è piccolo) |
|---|---|---|
| 12, il campo visivo del pesante | quello del gioco: da 70 a 54 gradi, anche da fermo | nessun codice; la checklist lo dice, con l'opzione "FOV Effects" che lo spegne (§12.7) |
| la protezione per 2 al posto del per 3 (§12.1) | per 3, al più 30 punti | il predefinito di `heavy.protectionMultiplier` in `ExoframesConfig.Heavy`: 2,0 e nient'altro cambia |
| secchi, barche, ninfee e bottiglie del pesante su Fabric 1.20.1 | si fermano a 5 blocchi, il contorno a 5,75 | nessun codice; `docs/compat.md`, "Limiti noti" |

Le risposte già date che questa parte mette in gioco: 4, 7 e 8 del design del pesante, 7 e 13 di M4 §9. La checklist dice che cosa se ne vede (Task 10a).

## Global Constraints

- **Tenute dai piani precedenti, invariate**: condizioni Stonecutter solo in `compat/impl/` (sottocartelle comprese), `platform/`, `compat/Ids.java`; GeckoLib nominato solo in `compat/impl/`; `core/` in Java puro; codice client e `net.minecraft.client` / `com.mojang.blaze3d` solo nei quattro package client e nei tre entrypoint client di `platform/`, anche in un commento e nei test; ogni tipo di `core/` nominato in un test; nessuna direttiva Stonecutter nei test. Li controlla `bash tools/check_sources.sh` → `OK sources`. Identificatori, eccezioni, messaggi delle asserzioni e log in inglese; Javadoc e commenti in italiano con apostrofi ASCII. Nei commenti e negli script si cita il design (per esempio "design exoframe pesante §12.6"), mai piano, task, registro, revisione o ruling. Nessun nome di terzi, di modelli o di fornitori di IA, nessun dato personale, in file, percorsi, identificatori, commenti, documenti e messaggi di commit ("il proprietario", "l'assistente sul PC"). Commit firmati come fa l'ambiente: mai `--no-verify`, mai un'identità impostata a mano.
- **Il telaio di oggi resta com'è** (design §2.6), con due sole eccezioni volute dal proprietario: la ricetta della stazione e le luci spente senza cella o a 0 RE. Ogni numero di `STANDARD` è quello di oggi, i JUnit e i test in mondo che lo tengono fermo non cambiano attesa (salvo una, in `SuitSummaryTagsTest`: uno stato senza cella non è più `BARE`, Task 6a), e le sequenze di oggi passano con le soglie di oggi. I due scatti di riferimento della 3b con un telaio senza cella (`1.21.1-neoforge-piazzato.png`, `1.20.1-forge-braccio-destro.png`) non si rifanno.
- **Il registro è la verità** (DEC-10, design §2.2): la corporatura nasce con il record e non cambia mai; un pesante montato, smontato, riparato, raccolto e posato di nuovo resta un pesante; nulla si perde e nulla si duplica (DEC-14).
- **Il client non valuta regole con la propria config** (DEC-23): i tre moltiplicatori di `heavy` li legge solo `FrameRules` sul server; la corporatura e "accesa" il client le riceve con la vista, il riassunto e il tipo dell'entità, mai dal proprio stato.
- **Nessun mixin nuovo, nessun pacchetto nuovo, nessun evento nuovo dei loader.** `tools/log_allowlist.txt` e le configurazioni dei mixin restano identici a `main` (`git diff --stat main -- tools/log_allowlist.txt ':(glob)**/*.mixins.json'` vuoto). Ogni riga WARN o ERROR nuova che nomina la mod fa fallire il task.
- **Una corporatura si sceglie con dati o con uno `switch` esaustivo su `FrameBuild`**, mai con un `if` sul pesante (design §11, §12.6): una terza corporatura non deve compilare in silenzio.
- **Test in mondo**: una riga `add(tests,` e un metodo `private static void nome(GameTestHelper helper)` che chiude con `helper.succeed()`, al più 100 tick, la modalità di gioco impostata dal test, pulizia in `finally`, mai conteggi globali; i tick della mod (`SuitTick.tick`, `SlotGuard.tick`) si chiamano a mano, come dice il Javadoc di `GameTestKit`. Le classi ci sono già tutte: nessuna registrazione nuova in `RedstoneExoframes.init()`.
- **Il rosso si guarda.** Una prova elencata nel design come "con il difetto deve essere rossa" si vede rossa una volta: sul codice di prima del cambio, oppure, dove il codice è già giusto o la prova lì non compila, con un difetto messo apposta, che il passo nomina, e poi tolto (`git diff` lo conferma). Il rapporto riporta il messaggio della prova rossa.
- **Numero dei test**, uguale sulle quattro varianti. JUnit (girano dentro `build`), contati così: `for v in 1.20.1-forge 1.20.1-fabric 1.21.1-fabric 1.21.1-neoforge; do printf '%s ' "$v"; cat "versions/$v/build/test-results/test/"TEST-*.xml | grep -o '<testsuite [^>]*' | sed -E 's/.* tests="([0-9]+)".*/\1/' | paste -sd+ | bc; done`. Test in mondo: le quattro righe `OK <variante>: N test obbligatori passati, nessun avviso fuori elenco` di `bash tools/run_gametests.sh`.

  | Dopo | oggi | Task 1 | Task 2 | Task 3 | Task 4 | Task 5a | Task 5b | Task 6a | Task 6b | Task 7 | Task 8 | Task 9 | Task 10a | Task 10b |
  |---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
  | JUnit | 481 | 484 | 484 | 484 | 485 | 492 | 493 | 497 | 497 | 497 | 497 | 497 | 497 | 497 |
  | test in mondo | 296 | 296 | 298 | 305 | 308 | 310 | 310 | 310 | 312 | 312 | 312 | 312 | 312 | 312 |

  481 e 296 sono i conti di `25a64bc`; se alla BASE del Task 1 sono diversi, ogni numero si sposta della stessa differenza.

- **Client vero** (`tools/client/client_shot.sh`): `EXO_ACCEPT_EULA=true` vuol dire accettare l'EULA di Minecraft per il server locale di prova, con il consenso del proprietario per le esecuzioni nel cloud; in un contenitore nuovo possono mancare `xdotool`, `mesa-utils` e `libgl1-mesa-dri` (`apt-get install -y`). Config e preferenze predefinite, `Exo` in creativa all'inizio in 0,5 −60 0,5 rivolto a sud, finestra 960x540, scala 2. Ogni comando passa da `execute store success`: uno con risultato 0 ferma l'esecuzione (un `fill` che non cambia nulla, un `kill` senza bersagli, un `clear` su un inventario vuoto). Regole degli scatti misurati (`tools/client/README.md`): il primo almeno 12 s dopo il primo passo; niente `gamemode` negli 11 s prima; 4 s dopo un messaggio sulla barra delle azioni; 3 s dopo che cambia l'oggetto in mano; 8 s dopo un oggetto che sblocca ricette; F1 e F5 sono interruttori, e ogni esecuzione finisce in prima persona, con l'interfaccia visibile, fuori da una scatola buia; al buio l'interfaccia resta visibile, perché lo script rifiuta uno scatto con meno di 64 colori. Ogni soglia di un conteggio di pixel è la metà, arrotondata per difetto alla decina e mai sotto 10, del valore misurato su `1.21.1-neoforge`, scritta in testa allo script con il valore accanto (provvisoria a 10 finché non è misurata); i riquadri si misurano sulla prima variante. **Ogni controllo dice dove guarda e deve poter fallire**: il task scrive quale immagine sbagliata ma plausibile rifiuta, e lo prova su una copia guastata della cartella degli scatti, con la forma "solo controlli" della sequenza.
- **Un programma pesante alla volta** su questa macchina (4 core, 15 GB): una sola build di Gradle, un solo client vero o un solo server dedicato. I comandi lunghi vanno in background, con l'uscita in un file e sotto le due ore l'uno, dove l'ambiente li ferma; chi li lancia aspetta con un ciclo che guarda quel file, senza chiudere il turno. `./gradlew --stop` fra un client e una build se la memoria non basta. Si ferma solo ciò che si è avviato.
- **I documenti restano veri** nello stesso task: le righe di `docs/compat.md`, `tools/README.md` e `tools/client/README.md` che descrivono il comportamento vecchio le corregge il task che lo cambia. `README.md`, i design e le checklist sono dei Task 10a e 10b, salvo dove un task li nomina.
- **Nessun implementatore lancia `graphify update .` né tocca `graphify-out/`**: il grafo lo rifà chi coordina.
- **Ogni task termina con** (comandi esatti): `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` → `BUILD SUCCESSFUL`; il conto dei JUnit della tabella; `bash tools/check_sources.sh` → `OK sources`; `bash tools/check_jars.sh` → `OK jars`; `bash tools/check_data.sh` → `OK data`; `bash tools/check_art.sh` → `OK art`; `bash tools/client/arm_measure.sh --selftest` → `OK arm_measure`; `bash tools/client/client_shot.sh --selftest` → `OK passi`; dal Task 7 anche `bash tools/client/measure_lib.sh --selftest` → `OK measure_lib`; `bash tools/run_gametests.sh` → quattro righe `OK <variante>: N test obbligatori passati, nessun avviso fuori elenco` con la N della tabella; commit sul ramo `m4p2-banco`. I Task 7, 8, 9, 10a e 10b non toccano `src/`: con `git diff --stat <BASE> -- src` vuoto saltano la build, il conto dei JUnit e `check_jars.sh`, che leggono ciò che lascia la build, e i test in mondo, e fanno il resto (Decisione 19). Il push lo fa chi coordina.

## Review Focus

1. **Un tappeto o una lastra sotto i piedi, con cinque blocchi contati** (4,9375 liberi, non 5): l'oggetto del pesante si rifiuta con il messaggio di sempre e resta in mano; tolto il tappeto, con lo stesso soffitto, si piazza. Task 3: `heavyItemNeedsFiveFreeBlocks`.
2. **L'energia che torna** dopo una tuta finita a secco: con R entra una cella carica, e al tick dopo le luci si riaccendono e protezione e velocità tornano quelle piene. Task 6b: `wornTorsoLightsFollowTheCell`.
3. **Un `visual` scritto dal jar di prima, senza la chiave `unlit`, su un telaio con la cella vuota** (un mondo riaperto con i jar nuovi): si legge acceso, senza errori, e il primo tick lo corregge. Task 6a: `unlitIsWrittenOnlyWithTheLightsOff`; Task 6b: l'ultimo passo di `wornTorsoLightsFollowTheCell`.
4. **Una config estrema**: la base del rallentamento a 0, a 0,75 o a 1, con il moltiplicatore da 1 a 10: la velocità non va mai sotto zero e il pesante non è mai più svelto del telaio di oggi. Task 5a: `heavyBasePenaltyNeverMakesItFasterThanToday`.
5. **Un ingrediente quasi giusto**: lingotti di rame al posto dei blocchi, un blocco di rame ossidato o cerato, un'incudine scheggiata o danneggiata: il banco da lavoro non dà nulla. Task 2: `nearMissesCraftNothing`.

---

## Nomi, numeri e testi comuni

I percorsi Java sono relativi alla radice dei package della mod (la cartella di `RedstoneExoframes.java` sotto `src/main/java/`); i JUnit sotto `src/test/java/`, scritti qui `test/`. Le risorse comuni sono sotto `src/main/resources/assets/redstone_exoframes/` (la lingua in `lang/en_us.json`); i dati, che scrive `tools/gen_data.py`, sotto `src/main/resources-mc1.20.1/data/` e `src/main/resources-mc1.21.1/data/`. Le righe citate sono quelle di `25a64bc`.

### Fatti del gioco e del codice

- **La ricerca delle entità** (RB§2.3, design §11): `level.getEntitiesOfClass(tipo, riquadro)` guarda le sezioni da `minY − 4` in su, e un'entità sta nella sezione dei suoi piedi. Un pesante con i piedi appena sotto un multiplo di 16 non si trova quindi da un riquadro che comincia fra 4,0 e 4,95 sopra di loro, anche se i due si toccano.
- **Chi clicca da fuori della tuta**: accovacciato ha gli occhi a 1,27; in sopravvivenza arriva a 3,0 sulle entità e a 4,5 sui blocchi. Il clic di un giocatore accovacciato con un oggetto in mano salta l'uso del blocco: sulla stazione posa il telaio, mentre in piedi la apre.
- **Le viste della stazione**: ogni vista del server, apertura compresa, passa da `withReply` (`StationMenu.viewFor`); `withSelection` la chiama solo la predizione del client (`StationMenu.select`). Una corporatura persa in `withReply` si vede in ogni anteprima; una persa in `withSelection` dura un tick, fino alla vista del server: la prova solo il JUnit (Decisione 20).
- **Il campo visivo negli scatti**: a cella vuota il gioco stringe la visuale di chi indossa la tuta (da 65 a 44 gradi il telaio di oggi, design §12.5). Due scatti, uno a 0 RE e uno carico, hanno la stessa inquadratura solo con `EXO_SHOT_PLAIN_VIEW=true` (Decisione 6). Un telaio piazzato guardato da fuori non ha questo problema.
- **La passata delle luci**: `GlowLayer.render` chiama `reRender` con un colore che GeckoLib moltiplica per quello di ogni osso (design §12.8): un intero su 1.21.1 (`color.argbInt()`), quattro float su 1.20.1.
- **La struttura dei test in mondo** è 8x8x8 e non contiene multipli di 16; su 1.21.1 il gioco la chiude con pareti e soffitto di barriere, il soffitto alto un blocco sopra di lei [javap]. Il primo multiplo di 16 libero sopra è oggi −48 sulle due versioni.

### I numeri

| | `STANDARD` | `HEAVY` | Dove | Task |
|---|---|---|---|---|
| pixel dell'interfaccia per blocco nell'anteprima | 32 (`SuitPreview.PIXELS_PER_BLOCK`) | 22 | `BuildLook.previewPxPerBlock()` | 1 |
| le gambe finiscono a, la testa comincia a, in blocchi dai piedi | 1,1 e 2,2 | 2,1 e 4,2 | `FrameBuild.legsTop()`, `headBottom()` | 4 |
| che cosa segue nella fascia di mezzo | nulla | l'elmo | `FrameBuild.middleTail()` | 4 |

**Il per 3** (design §12.1-§12.4), nel solo `FrameRules`, con `heavy` la sezione nuova della config:

- *protezione* del pesante: `min(30, heavy.protectionMultiplier × somma dei pezzi integri)`, poi la riduzione a cella vuota; il telaio di oggi non ha un tetto;
- *consumi* del pesante: il moltiplicatore di oggi (1, o 1,25 con il busto rotto) per `heavy.consumptionMultiplier`;
- *penalità di base* del pesante: `min(base × m, max(base, 0,75))`, con `base` = `frame.baseSpeedPenalty` e `m` = `heavy.speedPenaltyMultiplier`; gambe rotte (× 0,85 ciascuna) e cella vuota (× 0,30) moltiplicano come oggi.

| Campo di `heavy` (double) | Predefinito | Valido | Fuori |
|---|---|---|---|
| `protectionMultiplier`, `consumptionMultiplier`, `speedPenaltyMultiplier` | 3,0 | sopra 0 e al più 10 (`ConfigValidation.MAX_MULTIPLIER`) | il predefinito, con una riga fra i problemi |

**Le luci**: accese se e solo se lo stato ha una cella con almeno 1 RE, per tutti e due i telai; spente, la maschera si ridisegna con la luce del posto (`packedLight`) e il colore `Color.ofOpaque(0x383838)`, 0,22 sui tre canali.

### Tipi nuovi e cambiati, con il task che li fa

- **`core/station/StationView`** (Task 1): tredicesimo componente, in coda, `FrameBuild build` (`NullPointerException` "build must not be null"). I costruttori di oggi a 9 e a 12 argomenti restano e valgono `STANDARD`; le due `of` prendono `state.build()`; `withSelection` e `withReply` lo tengono.
- **`station/StationViewCodec`** (Task 1): `private static final int BUILD_HEAVY = 1 << 6`, il bit della corporatura, che la scrittura prende da uno `switch` esaustivo (0 per `STANDARD`); la vista resta lunga quanto oggi.
- **`client/BuildLook`** (Task 1): dodicesimo componente, in coda, `float previewPxPerBlock`. **`client/SuitPreview.drawInGui`** (Task 1) scala con `BuildLook.of(view.build()).previewPxPerBlock()`.
- **`client/StationLayout.suitView(StationView)`** (Task 1): la vista della tuta ha la corporatura della vista; dal Task 6a anche "accesa", da `view.cell()`.
- **`content/ExoframeItem`** (Task 2): le righe del suggerimento della corporatura, da uno `switch` esaustivo su `build()`; le due chiavi nuove in `TEXT_KEYS`.
- **`gametest/GameTestKit`**: `craftingGrid` con le lettere `B` (`Items.IRON_BLOCK`), `K` (`Items.COPPER_BLOCK`), `A` (`Items.ANVIL`) e senza `T` (Task 2); `static InteractionResult pickUp(ExoframeEntity frame, ServerPlayer player)`, `static void removeFramesAndDrops(GameTestHelper helper)`, `static SuitSummary sixScrapPieces()`, portati da `HeavyFrameGameTests` (Task 3); `static FrameState withPieces(ServerPlayer owner, FrameBuild build, PieceSlot... slots)`, che la forma di oggi chiama con `STANDARD` (Task 4).
- **`frame/FramePlacement`** (Task 3): `static List<ExoframeEntity> framesTouching(ServerLevel level, AABB box)`, i telai con un'entità il cui riquadro interseca `box`, anche quelli che la ricerca del gioco non vede.
- **`core/frame/FrameBuild`** (Task 4): `public double legsTop()`, `public double headBottom()`, `public List<PieceSlot> middleTail()` (non modificabile). **`core/frame/ClickZones`** (Task 4): `public static List<PieceSlot> bandNearestFirst(FrameBuild build, double height, double right)`; `LEGS_TOP` e `HEAD_BOTTOM` se ne vanno, `ARM_OFFSET` resta.
- **`core/config/ExoframesConfig`** (Task 5a): `public static final class Heavy` con i tre `public double`, e il campo `public Heavy heavy = new Heavy()`.
- **`core/frame/FrameRules`** (Task 5a): `public static final int HEAVY_MAX_ARMOR_POINTS = 30`, accanto a `IRON_ARMOR_POINTS`, e `static final double HEAVY_MAX_SPEED_PENALTY = 0.75`. **`core/energy/EnergyMeter.tick`** (Task 5a): stessa firma, il conto in `long`.
- **`client/AimLog`** (Task 5b): `static String move(String pose, double x, double y, double z)`.
- **`compat/SuitSummary`** (Task 6a): `SuitSummary(Map<PieceSlot, PieceLook> pieces, boolean lit)`; `new SuitSummary(pieces)` e `BARE` valgono accesi; `of(FrameState)` calcola `lit` da `cell() != null && !cell().isEmpty()`. **`compat/NbtKeys.UNLIT`** = `"unlit"` (Task 6a).
- **`compat/client/SuitView`** (Task 6a): `SuitView(Map<PieceSlot, PieceView> pieces, FrameBuild build, boolean lit)`; `new SuitView(pieces)` vale `STANDARD` e accesa; il costruttore a due argomenti se ne va, così il compilatore ferma ogni copia che dimentica il campo; `withBuild` lo tiene, `of(summary, …)` lo copia.

### Testi e ricette

Due chiavi nuove, solo in `en_us.json`, accanto a quelle del suggerimento di `exoframe` (Task 2; i testi sono del design §12.10):

| Chiave | Testo |
|---|---|
| `tooltip.redstone_exoframes.heavy_exoframe.room` | `Needs 5 free blocks of height` |
| `tooltip.redstone_exoframes.heavy_exoframe.tradeoff` | `Protects more, but walks slower and uses more energy` |

Le due ricette (design §12.9; `C` resta il **lingotto** di rame):

| Oggetto, categoria | Righe | Simboli |
|---|---|---|
| `heavy_exoframe`, `equipment` | `BKB`, `BRB`, `BKB` | `B` `minecraft:iron_block`, `K` `minecraft:copper_block`, `R` `minecraft:redstone_block` |
| `station`, `misc` | `CCC`, `IAI`, `IRI` | `C` `minecraft:copper_ingot`, `I` `minecraft:iron_ingot`, `A` `minecraft:anvil`, `R` `minecraft:redstone_block` |

### Le righe del log

- INFO, solo con `-Dredstone_exoframes.aim_log=true` (Task 5b): `Move pose=<POSA> pos=<x>,<y>,<z>`, con `%.4f` e `Locale.ROOT`, a ogni tick del client in cui cambia, accanto alla riga `Aim ...` di oggi, che non cambia.
- Le righe dei problemi della config, solo per un file che li ha: `heavy.<campo>: <valore> is invalid (...), using default 3.0` e `heavy: section missing, using defaults`, nella forma di oggi. Un file scritto prima della 4p-2 non ne ha nessuna.
- Nessuna riga WARN o ERROR nuova.

### L'anteprima del pesante sulla stazione: passi e misure (Task 1 e 8)

I passi sono quelli dei passi 3, 5, 6 e 7 di `tools/client/m4a_shots.sh`, con il pesante; `NEUTRAL` è `@punta 10 10`:

1. la stazione, posata dall'oggetto come al passo 3 di `m4a_shots.sh`: la metà principale in 0 −60 1, la laterale in −1 −60 1;
2. `tp Exo 0.5 -59 1.5 0 15`, `exoframe debug wear heavy scrap 0 FF00FF FF00FF`, 2 s, `@tieni v 2`, 1 s; il controllo `execute if entity @e[type=redstone_exoframes:heavy_exoframe,x=0.5,y=-59,z=1.5,distance=..0.2]`;
3. `tp Exo 0.5 -60 0.5 0 60`, 1 s, `@click destro`, 2 s, `NEUTRAL`, 1 s: scatto `anteprima-0`;
4. `@clic 244 144` (il posto del torso), `NEUTRAL`, 1 s: `anteprima-scelta`;
5. `@trascina 620 250 648 250`, 0,5 s, `NEUTRAL`, 1 s: `anteprima-21`; poi allo stesso modo `620 250 712 250`: `anteprima-90`; poi `620 250 740 250`: `anteprima-180` (0,75 gradi per pixel dello schermo).

Riquadri, a 960x540 e scala 2: `CLIP_RECT` `184x232+596+74` e `SCREEN_RECT` `632x464+164+38`, quelli di `m4a_shots.sh`; `PANELS_RECT` `408x236+178+72`; `INSIDE_RECT` `182x229+597+76`, il ritaglio meno una colonna per lato, l'ultima riga e le prime due (il pixel dell'interfaccia libero sopra l'elmo). Il pesante di fronte è atteso in un riquadro di circa 147x216 [calcolo]; il telaio di oggi, a 32, ne occupa 167x198 [misurato].

| Controllo | Misura | Deve valere | Che cosa rifiuta |
|---|---|---|---|
| `anteprima` | `magenta` dei quattro angoli, in `CLIP_RECT` e in `SCREEN_RECT` | almeno `PREVIEW_MIN` nel ritaglio, lo stesso numero nella schermata; a 0 gradi ogni lato del riquadro entro 2 pixel da `PREVIEW_RECT` (al cancello: altezza fra 206 e 218) | un'anteprima vuota; il telaio di oggi al posto del pesante (alto 198); il pesante a un'altra scala |
| `bordi` | il riquadro del magenta dei quattro angoli; `differenza` di ogni angolo con `anteprima-0` nelle quattro strisce del bordo (`184x2+596+74`, `184x1+596+305`, `1x232+596+74`, `1x232+779+74`) | il riquadro dentro `INSIDE_RECT`; 0 pixel in ogni striscia | il pesante a 32, che tocca la riga in alto; una parte grigia, non dipinta, che girando tocca il bordo |
| `scelta` | `differenza anteprima-scelta anteprima-0` in `PANELS_RECT` e in `CLIP_RECT` | almeno `SEL_MIN` nei pannelli (il clic è arrivato), 0 nel ritaglio | una vista che dopo il clic ha perso la corporatura |

### `m4p2_shots.sh`: passi, posti e mire (Task 8)

Un'esecuzione sola di `client_shot.sh`, con la mano destra e `EXO_SHOT_PLAIN_VIEW=true` (design §6.2: con gli effetti sul campo visivo i riquadri dipenderebbero dalla stretta di §12.7), senza animali e senza riga della mira; "solo controlli" con `M4P2_SOLO_CONTROLLI=1`. "La cella carica" è `redstone_exoframes:redstone_cell` con 10 000 RE, scritta per versione come in `m3b_shots.sh`; "mano vuota" è `item replace entity Exo weapon.mainhand with minecraft:air`.

1. *attesa*: `@attendi 12`.
2. *ricetta*: `give Exo minecraft:copper_ingot`, 2 s, `recipe take Exo redstone_exoframes:heavy_exoframe` (riesce solo se il rame l'ha sbloccata), `clear Exo`, 12 s.
3. *icona*, nel secondo posto della barra, che non è in mano: `item replace entity Exo hotbar.1 with redstone_exoframes:heavy_exoframe`, 3 s, `icona-pesante`; lo stesso con `redstone_exoframes:exoframe`, `icona-oggi`; con `minecraft:air`, `icona-vuota`.
4. *posa a terra*: `fill -6 -61 24 6 -61 37 minecraft:stone` (il pavimento, uguale nei quattro scatti dopo); l'oggetto del pesante in mano; `tp Exo 0.5 -60 27.5 0 28.3687`, 1 s, `@click destro`, 1 s; un `heavy_exoframe` entro 0,2 da 0,5 −60 30,5 e nessun `exoframe`; mano vuota.
5. *spento e acceso*, con l'osservatore in `0.5 -60 35.5 180 -15`, come gli scatti della cella di `m4p1_shots.sh`: 8 s, `spento-giorno`; `fill -6 -61 24 6 -54 37 minecraft:stone hollow`, 8 s, `spento-buio`; la cella carica in mano, `tp Exo 0.5 -60 33 180 0`, 1 s, `@click destro`, 1 s, mano vuota, di nuovo dall'osservatore, 8 s, `acceso-buio`; `fill -6 -60 24 6 -54 37 minecraft:air`, 8 s, `acceso-giorno`.
6. *posa sulla stazione*: la stazione come al passo 1 di "L'anteprima…"; `setblock 0 -60 3 minecraft:stone`, su cui sta il giocatore; l'oggetto del pesante in mano; `tp Exo 0.5 -59 3.5 180 32.4`, 1 s, `@click destro maiuscole` (la faccia di sopra della metà principale), 1 s; un `heavy_exoframe` entro 0,2 da 0,5 −59 1,5; mano vuota; `tp Exo 0.5 -60 -5.5 0 0`, 3 s, `pesante-sulla-stazione`; `tp Exo 0.5 -59 3.5 180 0`, 1 s, `@click destro maiuscole`, 1 s: raccolto, cioè nessun `heavy_exoframe` lì e uno nell'inventario; `clear Exo`.
7. *anteprima*: i passi 2-5 di "L'anteprima…", poi `@tieni Escape 0.2`; il pesante si toglie come al passo 16 di `m4a_shots.sh` (`tp Exo 0.5 -60 0.5 0 -40`, `exoframe remove`, `kill @e[type=minecraft:item]`).
8. *smontare da terra*, con `gamemode survival Exo`: in 0,5 −60 −20,5, rivolto a nord, `exoframe debug place heavy scrap`; poi, accovacciato (occhi a 1,27, portata 3,0) e a mano vuota, con `@click destro maiuscole` e 1 s dopo ogni clic, letto nell'inventario sul server:

   | Fascia | `tp Exo` | Altezza colpita, raggio [calcolo] | Che cosa arriva, un clic alla volta |
   |---|---|---|---|
   | mezzo, cinque clic | `0.5 -60 -22.1 0 -55.2532` | 3,0, a 2,105 | `scrap_torso`; un `scrap_arm`; due `scrap_arm`; `scrap_helmet`, e ancora nessuna `redstone_cell`; la `redstone_cell` |
   | gambe, tre clic | `0.5 -60 -22.1 0 12.6804` | 1,0, a 1,230 | uno `scrap_leg`; due `scrap_leg`; il telaio vuoto torna `heavy_exoframe` e l'entità non c'è più |
   | testa, un clic, su un secondo pesante armato nello stesso posto dopo `clear Exo` | `0.5 -60 -21.2 0 -84.2223` | 4,235, a 2,980 | `scrap_helmet`, e nessuno `scrap_torso` |

   I conti di due pezzi uguali si leggono con `execute store result score #conto exo_shot run clear Exo <oggetto> 0`, come in `m3c_shots.sh`.
9. *fine*: `gamemode creative Exo`, `tp Exo 0.5 -60 -5.5 0 15`, 4 s.

Ai tre controlli di "L'anteprima…" se ne aggiungono tre, sugli scatti dei passi 3 e 5. `SLOT1_RECT` è `32x32+344+502` [calcolo: il primo posto, `32x32+304+502`, più 40 pixel]; `CELL_RECT` `66x28+447+221` e `CELL_MIN` 300 sono quelli di `m4p1_shots.sh`, con la stessa inquadratura.

| Controllo | Misura | Deve valere | Che cosa rifiuta |
|---|---|---|---|
| `icona` | in `SLOT1_RECT`: `magenta icona-pesante`, `differenza icona-pesante icona-vuota`, `differenza icona-pesante icona-oggi` | 0; almeno `ICON_MIN`; almeno `ICON_DIFF_MIN` | la texture che manca (a scacchi magenta); nessuna icona; l'icona del telaio di oggi al posto della sua |
| `luci-giorno` | `luci spento-giorno CELL_RECT`; `differenza acceso-giorno spento-giorno` | 0; almeno `CELL_MIN` pixel, tutti in `CELL_RECT` | una cella sempre accesa; un pesante che non c'è; una cella carica che non riaccende nulla; un pesante che si sposta o cambia |
| `luci-buio` | lo stesso con `spento-buio` e `acceso-buio` | lo stesso | lo stesso, al buio |

### Lo scheletro delle sequenze (Task 7)

`tools/client/measure_lib.sh` tiene ciò che oggi sei sequenze (`m3d`, `m4a`, `m4b`, `m4c`, `m4d`, `m4p1`) hanno in copia. La sequenza imposta `here`, `measure`, `variant` e `SOLO` (il valore della sua variabile, per esempio `SOLO=${M4A_SOLO_CONTROLLI:-}`), le soglie `COVER_MIN`, `COVER_MAX` e `SAME_FACTOR` se le usa, e poi carica il file, prima di avviare qualunque cosa. Oltre a `failed`, il file tiene `problems` (le ragioni di un FAIL, nell'ordine) e `missing` (gli scatti che mancano).

| Funzione | Che cosa fa |
|---|---|
| `known_variant <variante>` | vero se è una delle quattro; altrimenti la riga `ERRORE: variante sconosciuta ...` di oggi su stderr, e falso: la sequenza esce con 2 prima di ogni altra cosa, anche in "solo controlli" |
| `fresh <cartella> [<scatto>...]` | toglie `log-check.txt` e gli scatti dati, così un'uscita anticipata non lascia leggere quelli di un'altra volta |
| `run_shots <nome> <cartella> <passo>...` | lancia `client_shot.sh` (o lo script in `CLIENT_SHOT`, per la prova) con la variante; se esce con un errore aggiunge a `problems` la frase di oggi, con `esecuzione <nome>: ` davanti se il nome non è vuoto, e dà falso. Le variabili `EXO_SHOT_*` dell'esecuzione le mette chi chiama, davanti alla chiamata |
| `logs_read <nome> <cartella>` | in "solo controlli": un `log-check.txt` non vuoto, o che manca, è un problema (la regola di `m4p1_shots.sh`, ora per tutte) |
| `want_shots <cartella> <prefisso> <scatto>...` | aggiunge a `missing` gli scatti che mancano, con il prefisso (`mancino/`) nel nome |
| `run_checks <funzione>` | chiama la funzione dei controlli se non manca nessuno scatto; altrimenti, se non ci sono già problemi, `mancano gli scatti: ...` |
| `close <a> <b>` | vero se `a` dista da `b` al più un ventesimo di `b` |
| `rect_of`, `near`, `judge` | quelle di `m4p1_shots.sh`, spostate com'erano, perché le usa anche `m4p2_shots.sh` |
| `finish <cartella>` | aggiunge `controlli falliti: ...`, scrive l'ultima riga (`OK <variante>: scatti in <cartella>`, con ` (esecuzione saltata, solo i controlli)` in "solo controlli", o `FAIL <variante>: ...` su stderr) ed esce con 0 o 1 |

`CRITERIA` si scrive da `COVER_MIN` e `COVER_MAX`, non più a mano: con 300 e 1400 resta `mirino=0 barra=0 hud=0, copertura fra 3.00 e 14.00`. `bash tools/client/measure_lib.sh --selftest` prova lo scheletro senza client e stampa `OK measure_lib`.

---

### Task 1: Il cancello: l'anteprima del pesante a 22 pixel per blocco

La corporatura nella vista della stazione e l'anteprima che la legge, nella forma più piccola che il client vero può guardare sulle quattro varianti (design §6.2, primo compito, e §12.11: prende il posto dello spike 5, che non si fa). Nessun task dopo comincia prima che il cancello passi. `withSelection` e `withReply` sono qui perché il cancello li prova; i test in mondo della stazione sono del Task 4. Il task corregge anche l'esempio del secchio della checklist della 4p-1 (§12.12).

**Files:**
- Modify: `core/station/StationView.java`, `station/StationViewCodec.java`, `client/BuildLook.java`, `client/SuitPreview.java`, `client/StationLayout.java` (solo `suitView`)
- Test: `test/core/station/StationViewTest.java`, `test/station/StationViewCodecTest.java`, `test/client/BuildLookTest.java`, `test/client/StationLayoutTest.java`, `test/client/PilotPoseTest.java` (solo la sua `new BuildLook(...)`: un argomento in più, `h.previewPxPerBlock()`)
- Modify: `docs/compat.md` ("La vista del telaio" e la voce di `SuitPreview`), `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md` (solo il passo 24)

**Interfaces:**
- Produces: le voci del Task 1 di "Tipi nuovi e cambiati".
- Consumes: `FrameState.build()`, `SuitView.withBuild(FrameBuild)`, `BuildLook.of(FrameBuild)`; "L'anteprima del pesante sulla stazione: passi e misure".

- [ ] **Step 1: i byte di oggi, presi prima di cambiare.** In `StationViewCodecTest.roundTripsAFullViewAndTheOpening` un'asserzione in più: i byte di `fullView()` scritti dal codec, in esadecimale, sono `TODAYS_FULL_VIEW`, una costante copiata dal messaggio dell'asserzione fatta fallire una volta sul codice della BASE; in `roundTripsABareFrameWithoutCell` i byte della vista nuda sono sette zeri. Run: `./gradlew --console=plain :1.21.1-neoforge:test --tests '*StationViewCodecTest*'` → `BUILD SUCCESSFUL`: da qui le viste del telaio di oggi sono ferme, byte per byte.
- [ ] **Step 2: i JUnit che falliscono.**
  - `StationViewTest.buildTravelsWithTheSelectionAndTheReply`: `StationView.of(new FrameState(cfg, HEAVY), true, true, 0, false, false)` ha `build()` `HEAVY`, e lo tiene dopo `withSelection(3)`, dopo `withReply(Optional.of(reply))` e dopo i due in fila, nei due ordini; lo stesso con uno stato `STANDARD` dà `STANDARD`; le forme a 9 e a 12 argomenti danno `STANDARD`; due viste che differiscono solo per la corporatura non sono uguali; con `build` null `NullPointerException`.
  - `StationViewCodecTest.heavyBuildIsFlagBitSix`: la vista nuda e `fullView()`, ciascuna `STANDARD` e `HEAVY`: stessa lunghezza, un byte solo diverso, e quello diverso di `0x40`; rilette, ridanno la loro corporatura. `largestViewStaysWithinItsBudget` prova la vista più grande anche con `HEAVY`: 636 byte.
  - `BuildLookTest`, nei due metodi che ha già (`standardKeepsTodaysDrawingNumbers`, `heavyHasTheDrawingNumbersOfTheDesign`): `previewPxPerBlock()` vale `SuitPreview.PIXELS_PER_BLOCK`, cioè `32f`, per `STANDARD` e `22f` per `HEAVY`.
  - `StationLayoutTest.previewCarriesTheBuildOfTheView`: `suitView` di una vista `HEAVY` ha `build()` `HEAVY`, di una `STANDARD` `STANDARD`, con gli stessi pezzi.
- [ ] **Step 3: falliscono.** Run: `./gradlew --console=plain :1.21.1-neoforge:build` — Expected: la compilazione dei test si ferma su `build()` e su `previewPxPerBlock()`, che non ci sono.
- [ ] **Step 4: la vista e il codec** come in "Tipi nuovi e cambiati". Il Javadoc di `StationView` dice che la corporatura serve al disegno dell'anteprima; quello di `StationViewCodec` aggiunge il bit 6 all'elenco delle bandierine.
- [ ] **Step 5: il disegno.** `BuildLook` con il componente nuovo (Javadoc del parametro: pixel dell'interfaccia per blocco nell'anteprima della stazione, design exoframe pesante §12.11); `SuitPreview.drawInGui` lo legge dalla vista, e i suoi Javadoc dicono la corporatura (oggi a 32 la tuta armata è alta circa 3,09 blocchi; il pesante a 22 circa 108 pixel dei 110 sopra i piedi); `StationLayout.suitView` aggiunge `withBuild(view.build())`.
- [ ] **Step 6: passano.** Run: la build e i test in mondo dei Global Constraints — Expected: 484 JUnit e 296 test in mondo per variante.
- [ ] **Step 7: il cancello nel client vero.** Uno script usa e getta nella cartella temporanea dell'ambiente, mai nel repository (Decisione 1), che lancia `client_shot.sh` con `EXO_SHOT_PLAIN_VIEW=true` e i passi 1-5 di "L'anteprima del pesante sulla stazione", poi `@tieni Escape 0.2` e `tp Exo 0.5 -60 -5.5 0 15`, e misura con `arm_measure.sh`. Run: `EXO_ACCEPT_EULA=true bash <cartella temporanea>/cancello.sh <variante> <cartella>` su `1.21.1-neoforge`, poi `1.20.1-forge`, `1.20.1-fabric`, `1.21.1-fabric`, una alla volta. Expected, su ciascuna: `client_shot.sh` esce con 0 e `log-check.txt` è vuoto; `anteprima`, `bordi` e `scelta` valgono, con `PREVIEW_MIN` e `SEL_MIN` a metà di ciò che misura la prima variante. Il rapporto riporta per ogni angolo il magenta, il suo riquadro e i pixel dello schermo liberi sopra l'elmo. Lo script e, per variante, `anteprima-0` e `anteprima-90` si copiano in `.superpowers/sdd/<piano>/task-1-prove/`, accanto alle carte dell'esecuzione: fuori da git, ma resta da un task all'altro; il percorso va nel rapporto.
- [ ] **Step 8: il controllo negativo.** Con `previewPxPerBlock` di `HEAVY` portato a 32 per prova, su `1.21.1-neoforge`: `bordi` fallisce, con il riquadro del magenta che comincia alla riga 74. Lo scatto `anteprima-0` di questa corsa va in `task-1-prove/` come `anteprima-0-a-32.png` (serve al Task 8), e si rimette 22; `git diff client/BuildLook.java` mostra solo 22.
- [ ] **Step 9: il telaio di oggi.** Run: `EXO_ACCEPT_EULA=true bash tools/client/m4a_shots.sh <variante> <cartella>` sulle quattro varianti — Expected: `OK <variante>: scatti in <cartella>`, con le soglie di oggi.
- [ ] **Step 10: il secchio, e i documenti.** Al passo 24 della checklist della 4p-1 l'esempio "Solo su 1.20.1-fabric" punta al terzo blocco davanti, che il primo punto dello stesso passo ha già scavato. Il testo nuovo lo prova in un posto intatto [calcolo: occhi a 4,455]: `/give @s minecraft:water_bucket`; `/tp @s 210.5 -60 0.5 180 56` (il terzo blocco, a 5,37 dagli occhi: il contorno c'è, il clic destro non versa nulla); `/tp @s 210.5 -60 0.5 180 65.8` (il secondo, a 4,88: l'acqua si versa), poi `/setblock 210 -60 -2 minecraft:air`. In `docs/compat.md` la vista ha la corporatura nel bit 6 e l'anteprima due scale.
- [ ] **Step 11: i comandi di fine task e il commit.**

  ```bash
  git add src/main/java src/test/java docs/compat.md docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md
  git commit -m "station, client: la corporatura nella vista della stazione, e l'anteprima del pesante a 22 pixel per blocco"
  ```

  Se il cancello non passa su una variante: ci si ferma qui, si committa il lavoro con `client: anteprima del pesante a 22 pixel per blocco NON passata su <varianti>: in attesa di una decisione`, e decide chi coordina (il ripiego del design è 20, §5.5).
