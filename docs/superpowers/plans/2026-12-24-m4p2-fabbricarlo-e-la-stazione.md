# Exoframe pesante, pezzo 4p-2 — Fabbricarlo, e la stazione: piano di implementazione

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** sulle quattro varianti il pesante si fabbrica (`BKB` / `BRB` / `BKB`), sta nella scheda creativa con la sua icona e un suggerimento che dice quanto spazio vuole e che cosa costa, si piazza dall'oggetto dove ci sono cinque blocchi liberi, anche sulla stazione, e mai dentro un altro telaio, neanche posandolo su un ripiano accanto alla testa di un pesante; la stazione lo mostra intero a 22 pixel per blocco e lo monta, smonta e ripara; a mano, da terra, si arriva a ogni suo pezzo, elmo compreso; protegge, consuma e rallenta tre volte il telaio di oggi, con tre moltiplicatori nella config; le luci di tutti e due i telai si spengono senza cella o a 0 RE; la stazione di manutenzione si fabbrica con un'incudine e un blocco di redstone. Per il resto il telaio di oggi è quello di prima. `m4p2_shots.sh`, le sequenze di oggi e i server dedicati lo provano nel cloud, la checklist `m4p2-pesante-banco-e-stazione.md` sul PC.

**Architecture:** quattro fili, ciascuno con un posto solo per la sua regola. *La corporatura alla stazione*: `StationView` prende un componente `build`, che viaggia nel bit 6 delle bandierine e che `withSelection` e `withReply` tengono; i numeri che ne dipendono sono dati, i pixel per blocco dell'anteprima in `client/BuildLook`, i confini dei clic e la coda della fascia di mezzo in `core/frame/FrameBuild`. *Il per 3*: vive in `core/frame/FrameRules`, sul solo server, dalla corporatura dello stato e dalla sezione `heavy` della config; `EnergyMeter` conta il tick in `long`. *La ricerca dei telai*: i tre posti che cercano un telaio che tocca un riquadro passano da `FramePlacement.framesTouching`, che guarda più in basso di quanto fa il gioco. *Le luci*: "accesa" nasce in `SuitSummary.of` dalla cella, viaggia nel tag `visual` solo quando è falsa (`unlit`), la copia `SuitView`, e la passata `GlowLayer` ridisegna la maschera scura, con la luce del posto, quando è falsa. Dati e icona li scrivono i generatori di `tools/`; le sequenze del client vero mettono in comune lo scheletro in `tools/client/measure_lib.sh`, e `m4p2_shots.sh` nasce lì sopra.

**Tech Stack:** Java 17/21, Stonecutter 0.9.8, Architectury Loom e API 9.2.14 / 13.0.11, GeckoLib 4.8.4 / 4.9.3, Gson per la config, GameTest, JUnit 5, Python 3 con la sola libreria standard (`tools/gen_data.py`, `tools/gen_placeholders.py`), bash con xdotool e ImageMagick 6 per il client vero senza schermo.

**Spec:** `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`, vincolante: §12 "Le decisioni della 4p-2" e §6.2, con il suo blocco "Prove che con il difetto devono essere rosse"; dove una riga di §12 contraddice una sezione prima, vale §12. Con §2, §3, §4.5, §7, §8 e §11. Il design M4, `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`: §5.1, §5.16, §9 (domande 7 e 13), §16-§20 per le luci e le sequenze. Sfondo, con file e righe: la ricognizione `docs/superpowers/specs/ricognizioni/2026-12-24-m4p2.md` ("RB§", come nel design). Dove il design tace decide questo piano, in "Decisioni del piano", in fondo.

**Fuori da questa parte (non si toccano):** la grafica vera del pesante e il suo pacchetto (4p-3), la telecamera più lontana in terza persona (spike 6), le tinte della 4b-2, la 4e, M5; il lampo allo scambio dei torsi, `readTrusted` con una corporatura sconosciuta, i secchi su Fabric 1.20.1 e tutto ciò che serve solo a una terza corporatura (§12.12); i metodi senza corporatura e senza chiamanti di `client/PilotPose.java` (il file non si apre); `docs/memoria/` e `graphify-out/`, che sono di chi coordina.

**Le domande del proprietario su questa parte** (design §3.12 e §12; si segue il valore "intanto"):

| Domanda | Valore seguito | Dove sta (un cambio è piccolo) |
|---|---|---|
| la protezione per 2 al posto del per 3 (§12.1) | per 3, al più 30 punti | il predefinito di `heavy.protectionMultiplier` in `ExoframesConfig.Heavy`: 2,0 e nient'altro cambia |
| secchi, barche, ninfee e bottiglie del pesante su Fabric 1.20.1 | si fermano a 5 blocchi, il contorno a 5,75 | nessun codice; `docs/compat.md`, "Limiti noti" |

Le risposte già date che questa parte mette in gioco: 4, 7, 8 e 12 del design del pesante (la 12, "Togli lo zoom", è del 24/12 ed è il Task 8b), 7 e 13 di M4 §9. La checklist dice che cosa se ne vede (Task 10a).

## Global Constraints

- **Tenute dai piani precedenti, invariate**: condizioni Stonecutter solo in `compat/impl/` (sottocartelle comprese), `platform/`, `compat/Ids.java`; GeckoLib nominato solo in `compat/impl/`; `core/` in Java puro; codice client e `net.minecraft.client` / `com.mojang.blaze3d` solo nei quattro package client e nei tre entrypoint client di `platform/`, anche in un commento e nei test; ogni tipo di `core/` nominato in un test; nessuna direttiva Stonecutter nei test. Li controlla `bash tools/check_sources.sh` → `OK sources`. Identificatori, eccezioni, messaggi delle asserzioni e log in inglese; Javadoc e commenti in italiano con apostrofi ASCII. Nei commenti e negli script si cita il design (per esempio "design exoframe pesante §12.6"), mai piano, task, registro, revisione o ruling. Nessun nome di terzi, di modelli o di fornitori di IA, nessun dato personale, in file, percorsi, identificatori, commenti, documenti e messaggi di commit ("il proprietario", "l'assistente sul PC"). Commit firmati come fa l'ambiente: mai `--no-verify`, mai un'identità impostata a mano.
- **Il telaio di oggi resta com'è** (design §2.6), con due eccezioni volute dal proprietario: la ricetta della stazione e le luci spente senza cella o a 0 RE; le altre differenze, nate con i Task 8b, 8c e 8e, sono in design §12.13. Ogni numero di `STANDARD` è quello di oggi, i JUnit e i test in mondo che lo tengono fermo non cambiano attesa (salvo una, in `SuitSummaryTagsTest`: uno stato senza cella non è più `BARE`, Task 6a), e le sequenze di oggi passano con le soglie di oggi. I due scatti di riferimento della 3b con un telaio senza cella (`1.21.1-neoforge-piazzato.png`, `1.20.1-forge-braccio-destro.png`) non si rifanno.
- **Il registro è la verità** (DEC-10, design §2.2): la corporatura nasce con il record e non cambia mai; un pesante montato, smontato, riparato, raccolto e posato di nuovo resta un pesante; nulla si perde e nulla si duplica (DEC-14).
- **Il client non valuta regole con la propria config** (DEC-23): i tre moltiplicatori di `heavy` li legge solo `FrameRules` sul server; la corporatura e "accesa" il client le riceve con la vista, il riassunto e il tipo dell'entità, mai dal proprio stato.
- **Un solo mixin nuovo, quello della visuale (Task 8b, design §12.7); nessun pacchetto nuovo, nessun evento nuovo dei loader.** `tools/log_allowlist.txt` resta identico a `main`; delle configurazioni dei mixin cambiano solo le due comuni, `redstone_exoframes.mixins.json`, di una voce ciascuna nella sezione `client` (`git diff main -- tools/log_allowlist.txt ':(glob)**/*.mixins.json'`). Ogni riga WARN o ERROR nuova che nomina la mod fa fallire il task.
- **Una corporatura si sceglie con dati o con uno `switch` esaustivo su `FrameBuild`**, mai con un `if` sul pesante (design §11, §12.6): una terza corporatura non deve compilare in silenzio.
- **Test in mondo**: una riga `add(tests,` e un metodo `private static void nome(GameTestHelper helper)` che chiude con `helper.succeed()`, al più 100 tick, la modalità di gioco impostata dal test, pulizia in `finally`, mai conteggi globali; i tick della mod (`SuitTick.tick`, `SlotGuard.tick`) si chiamano a mano, come dice il Javadoc di `GameTestKit`. Le classi ci sono già tutte: nessuna registrazione nuova in `RedstoneExoframes.init()`.
- **Il rosso si guarda.** Una prova elencata nel design come "con il difetto deve essere rossa" si vede rossa una volta: sul codice di prima del cambio, oppure, dove il codice è già giusto o la prova lì non compila, con un difetto messo apposta, che il passo nomina, e poi tolto (`git diff` lo conferma). Il rapporto riporta il messaggio della prova rossa.
- **Numero dei test**, uguale sulle quattro varianti. JUnit (girano dentro `build`), contati così: `for v in 1.20.1-forge 1.20.1-fabric 1.21.1-fabric 1.21.1-neoforge; do printf '%s ' "$v"; cat "versions/$v/build/test-results/test/"TEST-*.xml | grep -o '<testsuite [^>]*' | sed -E 's/.* tests="([0-9]+)".*/\1/' | paste -sd+ | bc; done`. Test in mondo: le quattro righe `OK <variante>: N test obbligatori passati, nessun avviso fuori elenco` di `bash tools/run_gametests.sh`.

  | Dopo | oggi | Task 1 | Task 2 | Task 3 | Task 4 | Task 5a | Task 5b | Task 6a | Task 6b | Task 7 | Task 8 | Task 8b | Task 8c | Task 8d | Task 8e | Task 9 | Task 10a | Task 10b |
  |---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|---|
  | JUnit | 481 | 484 | 484 | 484 | 485 | 492 | 493 | 497 | 497 | 497 | 497 | 501 | 502 | 502 | 502 | 502 | 502 | 502 |
  | test in mondo | 296 | 296 | 298 | 305 | 308 | 310 | 310 | 310 | 312 | 312 | 312 | 312 | 315 | 315 | 316 | 316 | 316 | 316 |

  481 e 296 sono i conti di `25a64bc`; se alla BASE del Task 1 sono diversi, ogni numero si sposta della stessa differenza.

- **Client vero** (`tools/client/client_shot.sh`): `EXO_ACCEPT_EULA=true` vuol dire accettare l'EULA di Minecraft per il server locale di prova, con il consenso del proprietario per le esecuzioni nel cloud; in un contenitore nuovo possono mancare `xdotool`, `mesa-utils` e `libgl1-mesa-dri` (`apt-get install -y`). Config e preferenze predefinite, `Exo` in creativa all'inizio in 0,5 −60 0,5 rivolto a sud, finestra 960x540, scala 2. Ogni comando passa da `execute store success`: uno con risultato 0 ferma l'esecuzione (un `fill` che non cambia nulla, un `kill` senza bersagli, un `clear` su un inventario vuoto). Regole degli scatti misurati (`tools/client/README.md`): il primo almeno 12 s dopo il primo passo; niente `gamemode` negli 11 s prima; 4 s dopo un messaggio sulla barra delle azioni; 3 s dopo che cambia l'oggetto in mano; 8 s dopo un oggetto che sblocca ricette; F1 e F5 sono interruttori, e ogni esecuzione finisce in prima persona, con l'interfaccia visibile, fuori da una scatola buia; al buio l'interfaccia resta visibile, perché lo script rifiuta uno scatto con meno di 64 colori. Ogni soglia di un conteggio di pixel è la metà, arrotondata per difetto alla decina e mai sotto 10, del valore misurato su `1.21.1-neoforge`, scritta in testa allo script con il valore accanto (provvisoria a 10 finché non è misurata); i riquadri si misurano sulla prima variante. **Ogni controllo dice dove guarda e deve poter fallire**: il task scrive quale immagine sbagliata ma plausibile rifiuta, e lo prova su una copia guastata della cartella degli scatti, con la forma "solo controlli" della sequenza.
- **Un programma pesante alla volta** su questa macchina (4 core, 15 GB): una sola build di Gradle, un solo client vero o un solo server dedicato. I comandi lunghi vanno in background, con l'uscita in un file e sotto le due ore l'uno, dove l'ambiente li ferma; chi li lancia aspetta con un ciclo che guarda quel file, senza chiudere il turno. `./gradlew --stop` fra un client e una build se la memoria non basta. Si ferma solo ciò che si è avviato.
- **I documenti restano veri** nello stesso task: le righe di `docs/compat.md`, `tools/README.md` e `tools/client/README.md` che descrivono il comportamento vecchio le corregge il task che lo cambia. `README.md`, i design e le checklist sono dei Task 10a e 10b, salvo dove un task li nomina.
- **Nessun implementatore lancia `graphify update .` né tocca `graphify-out/`**: il grafo lo rifà chi coordina.
- **Ogni task termina con** (comandi esatti): `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` → `BUILD SUCCESSFUL`; il conto dei JUnit della tabella; `bash tools/check_sources.sh` → `OK sources`; `bash tools/check_jars.sh` → `OK jars`; `bash tools/check_data.sh` → `OK data`; `bash tools/check_art.sh` → `OK art`; `bash tools/client/arm_measure.sh --selftest` → `OK arm_measure`; `bash tools/client/client_shot.sh --selftest` → `OK passi`; dal Task 7 anche `bash tools/client/measure_lib.sh --selftest` → `OK measure_lib`; `bash tools/run_gametests.sh` → quattro righe `OK <variante>: N test obbligatori passati, nessun avviso fuori elenco` con la N della tabella; commit sul ramo `m4p2-banco`. I Task 7, 8, 8d, 9, 10a e 10b (non l'8b e l'8c) non toccano `src/`: con `git diff --stat <BASE> -- src` vuoto saltano la build, il conto dei JUnit e `check_jars.sh`, che leggono ciò che lascia la build, e i test in mondo, e fanno il resto (Decisione 19). Il push lo fa chi coordina.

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

### Task 2: Le due ricette, la scheda, l'icona e il suggerimento

Il pesante si fabbrica, la stazione costa un'incudine, e l'oggetto del pesante ha il suo posto, la sua faccia e due righe sue (design §12.9, §12.10).

**Files:**
- Modify: `tools/gen_data.py`; Create, con il generatore: `resources-mc1.20.1/data/redstone_exoframes/recipes/heavy_exoframe.json`, `.../advancements/recipes/equipment/heavy_exoframe.json`, `resources-mc1.21.1/data/redstone_exoframes/recipe/heavy_exoframe.json`, `.../advancement/recipes/equipment/heavy_exoframe.json`; Modify, con il generatore: i due `station.json` delle ricette
- Modify: `tools/check_jars.sh` (il controllo (f3): l'elenco prende `heavy_exoframe:equipment`, il commento dice dieci ricette e dieci sblocchi)
- Modify: `tools/gen_placeholders.py`; Create, con il generatore: `textures/item/heavy_exoframe.png`; Modify: `models/item/heavy_exoframe.json` (`layer0` `redstone_exoframes:item/heavy_exoframe`)
- Modify: `content/ModCreativeTabs.java`, `content/ExoframeItem.java`, `content/ModItems.java` (Javadoc), `lang/en_us.json`
- Test: `gametest/DataGameTests.java`, `gametest/GameTestKit.java` (`craftingGrid`), `gametest/FrameItemGameTests.java`
- Modify: `tools/README.md` (diciannove file, `heavy_exoframe.png` e non più `exoframe.png` per il pesante; 10 ricette, 10 sblocchi, 46 file, ventitré per albero; via la frase su `T`), `docs/compat.md` (dieci ricette)

**Interfaces:**
- Produces: le ricette `redstone_exoframes:heavy_exoframe` e `redstone_exoframes:station`; `ExoframeItem.TEXT_KEYS` con le due chiavi nuove; le lettere `B`, `K`, `A` di `craftingGrid`.
- Consumes: "Testi e ricette".

- [ ] **Step 1: i test in mondo che falliscono.**
  - `craftingGrid`: le lettere nuove, senza `T` (Javadoc compreso). `DataGameTests.RECIPES`: dieci voci, con `new RecipeCase("heavy_exoframe", "equipment", ModItems.HEAVY_EXOFRAME, "BKB", "BRB", "BKB")` dopo `exoframe` e la stazione con `"CCC", "IAI", "IRI"`; le parole "nove" dei Javadoc diventano "dieci". I quattro test che scorrono la tabella non cambiano.
  - `DataGameTests.nearMissesCraftNothing`: per ogni caso la premessa è che la griglia giusta dia l'oggetto, uno; poi un posto cambiato, e il banco non dà nulla. Il pesante: `Items.COPPER_INGOT` nei posti 1 e 7 (la trappola delle due `C`, §12.9); un solo lingotto, nel posto 7; `Items.EXPOSED_COPPER` nel posto 1; `Items.WAXED_COPPER_BLOCK` nel posto 1. La stazione: `Items.CHIPPED_ANVIL` e poi `Items.DAMAGED_ANVIL` nel posto 4; la forma di prima (`Items.CRAFTING_TABLE` nel posto 4 e `Items.REDSTONE` nel 7).
  - `FrameItemGameTests.heavyTooltipSaysTheRoomAndTheTradeoff`: su un `heavy_exoframe` senza dati le chiavi sono, nell'ordine, `tooltip.redstone_exoframes.heavy_exoframe.room`, `...heavy_exoframe.tradeoff` e le quattro dei comandi, tutte grigie; su uno raccolto, sbloccato e rinforzato, prima "Unlocked" e "Reinforced" in oro, poi le sei.
- [ ] **Step 2: falliscono.** Run: `bash tools/run_gametests.sh 1.21.1-neoforge` — Expected: rossi `everyRecipeIsFoundByKey` ("no recipe with the key redstone_exoframes:heavy_exoframe"), `everyRecipeCraftsFromItsShape`, `everyRecipeHasItsUnlockAdvancement`, `aCopperIngotUnlocksEveryRecipe`, `nearMissesCraftNothing` (sulla premessa) e `heavyTooltipSaysTheRoomAndTheTradeoff`.
- [ ] **Step 3: i dati.** In `tools/gen_data.py` i tre simboli nuovi, `T` tolto, le due righe di `RECIPES` (il pesante dopo `exoframe`). Run: `python3 -I tools/gen_data.py && bash tools/check_data.sh` → `OK data`; `git status --short 'src/main/resources-mc*'` mostra quattro file nuovi e due cambiati. `tools/check_jars.sh` (f3) con la voce nuova.
- [ ] **Step 4: l'icona.** In `tools/gen_placeholders.py` una griglia `HEAVY_EXOFRAME` di 16x16 con i colori di `SPRITE_COLORS`, contornata da `draw_sprite` come le vicine, e la sua voce in `SCRAP_ICONS`. Il disegno è del costruttore: una sagoma larga e tozza, con le spalle fino ai bordi e la testa piccola fra le spalle, contro quella sottile di `EXOFRAME`; almeno 60 pixel su 256 diversi da `exoframe.png` (il conto va nel rapporto). Run: `python3 -I tools/gen_placeholders.py && bash tools/check_art.sh` → `OK art`. Il modello dell'oggetto punta alla texture nuova.
- [ ] **Step 5: l'oggetto e la scheda.** `ExoframeItem.tooltip`: le due righe della corporatura, grigie, dopo le due delle bandierine e prima delle quattro dei comandi, da uno `switch` esaustivo che per `STANDARD` non ne dà nessuna. `ModCreativeTabs.register`: `CreativeTabRegistry.append(MAIN, ModItems.EXOFRAME, ModItems.HEAVY_EXOFRAME)`. I Javadoc di `ExoframeItem`, `ModItems.HEAVY_EXOFRAME` e `ModCreativeTabs` dicono la ricetta, la scheda e l'icona sua (design exoframe pesante §12.9, §12.10). I due testi in `en_us.json`.
- [ ] **Step 6: passano**, con i comandi di fine task: 484 JUnit, 298 test in mondo, `OK data`, `OK jars`, `OK art`.
- [ ] **Step 7: commit.**

  ```bash
  git add tools/gen_data.py tools/gen_placeholders.py tools/check_jars.sh tools/README.md docs/compat.md src/main
  git commit -m "data, content: le ricette del pesante e della stazione, la scheda creativa, l'icona e il suggerimento"
  ```

### Task 3: Piazzarlo dall'oggetto, e la ricerca dei telai dall'alto

Le prove del piazzare che la 4p-1 ha lasciato, e la ricerca sola che vede un pesante anche da sopra (design §12.12, §6.2).

**Files:**
- Modify: `frame/FramePlacement.java`, `frame/FrameEntry.java` (le due ricerche, in `exit` e in `standingSpot`)
- Modify: `gametest/GameTestKit.java` (gli aiuti portati da `HeavyFrameGameTests`, con i loro Javadoc), `gametest/FrameItemGameTests.java` (il suo `pickUp` se ne va)
- Test: `gametest/HeavyFrameGameTests.java`

**Interfaces:**
- Produces: `FramePlacement.framesTouching`; in `GameTestKit` `pickUp`, `removeFramesAndDrops`, `sixScrapPieces`.
- Consumes: `SuitSize.standingBox(FrameBuild, Vec3)`, `GameTestKit.useExoframeItem`, `clickBlock`, `placeStation`, `structureBox`.

- [ ] **Step 1: gli aiuti comuni**, spostati senza cambiarli; `removeFramesAndDrops` e `cleanUp` restano chiamati dagli stessi test. Run: `bash tools/run_gametests.sh 1.21.1-neoforge` → 298 passati.
- [ ] **Step 2: i test del piazzare.** Il codice è già giusto (lo prova un caso solo, `heavyItemPlacesAHeavyFrame`), quindi si vedono rossi con un difetto messo apposta: per i primi due `SuitSize.standingBox(feet)`, il riquadro di oggi, in `FramePlacement.place`; per il terzo `ModItems.EXOFRAME` al posto di `ModItems.frameItem(state.build())` in `ExoframeItem.pickedUp`.
  - `heavyItemNeedsFiveFreeBlocks` (Review Focus 1), con un giocatore in sopravvivenza, sulla pietra (3, 1, 3): con un blocco al quinto posto sopra la pietra (quattro liberi) l'uso è rifiutato: la pila è ancora di uno, un messaggio `ExoframeItem.NO_ROOM`, nessun record e nessuna entità; con il blocco al sesto posto (cinque liberi) e un tappeto sulla pietra (4,9375 liberi), cliccato il tappeto, ancora rifiutato, allo stesso modo; tolto il tappeto, con lo stesso soffitto, il pesante c'è e la pila è finita.
  - `heavyItemGoesOnTheStationCrouched`: la stazione posata con `placeStation`, un giocatore in sopravvivenza accovacciato con l'oggetto in mano, il clic vero del gioco (`clickBlock` sulla metà principale). Con quattro blocchi liberi sopra: rifiutato, pila intatta, nessun record. Con cinque: un `heavy_exoframe` con i piedi al centro della faccia di sopra della metà principale, e la pila finita.
  - `heavyPlacedAgainKeepsOwnerAndFlags`: il pesante di A, sbloccato e rinforzato, lo raccoglie B (`pickUp`) e lo posa di nuovo: tipo `heavy_exoframe`, corporatura `HEAVY`, proprietario ancora A, le due bandierine; raccolto da A e posato di nuovo da B, il proprietario è B e le bandierine restano.
- [ ] **Step 3: i tre test dall'alto**, sopra la struttura, in coordinate assolute; sul codice di oggi sono rossi. `L` è il primo multiplo di 16 almeno due blocchi sopra `structureBox(helper).maxY`; `b` un blocco in x al centro della struttura; il pesante sta in x = `b` + 0,5, con i piedi a `L` − 0,5, piazzato con `FramePlacement.place`; tutto il resto sta sulla sua riga in z. Un aiuto comune afferma la premessa: il riquadro di un telaio di oggi in x = `b` + 0,5 con i piedi a `L` + 4 interseca quello del pesante, e `getEntitiesOfClass(ExoframeEntity.class, ...)` su quel riquadro, non allargato, è vuoto. La pulizia in `finally` toglie pietre, entità e record per id: `removeFramesAndDrops` lassù non arriva.
  - `placingSeesAHeavyAcrossASection`: `FramePlacement.place` di un telaio di oggi in x = `b` + 0,5 a `L` + 4 dà vuoto; a `L` + 4,5, dove i due non si toccano (il pesante finisce a `L` + 4,45), riesce.
  - `leavingSeesAHeavyAcrossASection`: una pietra nel blocco `b` + 1 con la cima a `L` + 4; un giocatore con un telaio di oggi lì sopra, in x = `b` + 1,0: `FrameEntry.exit` dà falso, un messaggio `FrameEntry.FRAME_TAKEN`, e lo indossa ancora.
  - `steppingOutSeesAHeavyAcrossASection`: due pietre nei blocchi `b` − 2 e `b` − 1 con la cima a `L` + 4; un giocatore con un telaio di oggi in x = `b` − 1,1, rivolto a +x (yaw −90): l'uscita riesce e il giocatore è a `b` − 2,1 (il passo dietro), non a `b` − 0,1, dentro la testa del pesante.
- [ ] **Step 4: il passo fuori.** `steppingOutOfAHeavyInTheAirUsesItsBox`: un pesante indossato con i piedi 2,5 blocchi sopra un pavimento, il giocatore rivolto a +z. Premessa: il punto 4,12 sopra il pavimento, dove staranno i suoi occhi da fuori (2,5 + 1,62), sta in `SuitSize.standingBox(HEAVY, …)` del telaio posato a terra e non in `standingBox(STANDARD, …)`. Attesa: dopo `FrameEntry.exit` il giocatore ha i piedi sul pavimento, un blocco davanti al centro del telaio. Il codice è già giusto: rosso con `FrameBuild.STANDARD` al posto di `build` in `FrameEntry.stepOut`.
- [ ] **Step 5: i rossi, in due corse.** Run: `bash tools/run_gametests.sh 1.21.1-neoforge` con i tre difetti apposta dei passi 2 e 4: falliscono tutti e sette i test nuovi (e i test del pesante di oggi che guardano il riquadro o l'oggetto raccolto). Tolti i difetti, di nuovo: falliscono solo i tre dall'alto.
- [ ] **Step 6: `FramePlacement.framesTouching`.** Cerca nel riquadro allargato in basso di `max(0, altezza in piedi più alta fra FrameBuild.values() − 4)`, cioè 0,95, e tiene solo i telai il cui riquadro interseca quello di partenza (`AABB.intersects`). La usano `place`, `FrameEntry.exit` e `FrameEntry.standingSpot`; il Javadoc dice perché (design exoframe pesante §12.12), e quello di `place` non cambia regola. `FrameSight` resta com'è.
- [ ] **Step 7: il filtro visto rosso, poi passano.** Con il codice nuovo, tolto per prova il filtro `intersects` da `framesTouching`: `bash tools/run_gametests.sh 1.21.1-neoforge` → rosso `placingSeesAHeavyAcrossASection`, sul caso a `L` + 4,5 (il messaggio va nel rapporto). Rimesso (`git diff`), i comandi di fine task: 484 JUnit, 305 test in mondo per variante. `grep -rn "getEntitiesOfClass(ExoframeEntity" src/main/java --include=*.java | grep -v gametest` trova solo `framesTouching` e la ricerca di `FrameSight`.
- [ ] **Step 8: commit.**

  ```bash
  git add src/main/java
  git commit -m "frame, gametest: un telaio non si posa piu' dentro la testa di un pesante, e le prove del piazzare dall'oggetto"
  ```

### Task 4: La stazione con un pesante sopra, e i clic

Che cosa la stazione fa con un pesante, e un pesante che si smonta a mano da terra, elmo compreso (design §12.6, §6.2).

**Files:**
- Modify: `core/frame/FrameBuild.java`, `core/frame/ClickZones.java`, `frame/FrameInteractions.java` (la chiamata in `unmount`, con `state.build()`, e i `{@value}` del Javadoc della classe)
- Modify: `gametest/GameTestKit.java` (`withPieces` con la corporatura), `gametest/StationMenuGameTests.java`, `gametest/StationActionGameTests.java`, `gametest/HeavyFrameGameTests.java`
- Test: `test/core/frame/ClickZonesTest.java`, `test/core/frame/FrameBuildTest.java`

**Interfaces:**
- Produces: `FrameBuild.legsTop()`, `headBottom()`, `middleTail()`; `ClickZones.bandNearestFirst(FrameBuild, double, double)`; `GameTestKit.withPieces(ServerPlayer, FrameBuild, PieceSlot...)`.
- Consumes: `StationView.build()` (Task 1); `GameTestKit.Bench`.

- [ ] **Step 1: i JUnit che falliscono.**
  - `FrameBuildTest`: in `standardKeepsTodaysNumbers` 1,1, 2,2 e coda vuota; in `heavyHasTheDesignNumbers` 2,1, 4,2 e `List.of(PieceSlot.HELMET)`.
  - `ClickZonesTest`: i tre test di oggi passano `FrameBuild.STANDARD`, con le stesse attese (i due confini si leggono da `FrameBuild`); `heavyBandsAndTheHelmetLast`: con `HEAVY`, a destra di 0,1, sotto 2,1 `RIGHT_LEG`, `LEFT_LEG`; a 2,1 e appena sotto 4,2 `TORSO`, `RIGHT_ARM`, `LEFT_ARM`, `HELMET`; a destra di 0,26 `RIGHT_ARM`, `TORSO`, `LEFT_ARM`, `HELMET`; da 4,2 in su solo `HELMET`; a 1,27, l'altezza degli occhi di chi è accovacciato, le gambe.
- [ ] **Step 2: i test in mondo.**
  - `HeavyFrameGameTests.heavyClickBandsReachTheHelmet`, rosso sul codice di oggi: un pesante con sei pezzi e una cella da 3 000 RE, il proprietario in sopravvivenza accovacciato a mano vuota. Cinque clic a 3,0, al centro: busto, braccio sinistro, braccio destro, **elmo**, cella, letti nell'inventario dopo ogni clic; due a 2,09: le gambe; un altro: il telaio vuoto torna `heavy_exoframe`. Un secondo pesante armato: un clic a 4,2 dà l'elmo e nient'altro. Controllo, un telaio di oggi armato: quattro clic a 1,6 danno busto, due braccia e la cella, e l'elmo resta montato.
  - `StationMenuGameTests.heavyViewCarriesItsBuild`: con `Bench`, un pesante con elmo e torso. La vista dell'apertura è `HEAVY`; scritta e riletta, il menu del client è `HEAVY`, anche dopo il suo `select(1)`; dopo il pulsante 1 e, al tick dopo, un elmo sul posto occupato (`REFUSED`, con la risposta), l'ultima vista mandata ha la scelta 1, la risposta e `HEAVY`. Con un telaio di oggi la vista è `STANDARD`.
  - `StationActionGameTests.heavyIsFittedAndRepairedAtTheStation`: sul pesante di A con il torso a 60 su 180, un'azione per tick: un elmo dal cursore si monta (pulsante 8); il torso si ripara di un'unità con un lingotto di ferro (scelta 1, pulsante 24: 105); l'elmo si smonta (16) e torna ad A. Dopo ogni azione il record è ancora `HEAVY`, l'entità è un `heavy_exoframe` e il suo riassunto ha il cambio.

  I due della stazione sono verdi da subito, perché il Task 1 e la 4p-1 hanno già il codice: tengono fermo ciò che la 4p-2 promette. Il primo si vede rosso con un difetto apposta, la forma a 12 argomenti in `StationView.withReply`; il secondo è una guardia (Decisione 21).
- [ ] **Step 3: falliscono.** Run: `./gradlew --console=plain :1.21.1-neoforge:build` — Expected: la compilazione si ferma su `legsTop()` e sulla firma di `bandNearestFirst`. Con le firme al loro posto e ancora i numeri di oggi, `bash tools/run_gametests.sh 1.21.1-neoforge`: rosso `heavyClickBandsReachTheHelmet` (il primo clic a 3,0 toglie l'elmo) e, con il difetto del passo 2 in `withReply`, poi tolto (`git diff`), `heavyViewCarriesItsBuild`.
- [ ] **Step 4: il codice.** `FrameBuild` con tre parametri in più nel costruttore (Javadoc: i confini del clic su un telaio piazzato e che cosa segue nella fascia di mezzo, design exoframe pesante §12.6); `ClickZones` legge i confini dalla corporatura e aggiunge la coda in fondo alla fascia di mezzo, senza un `if` sul pesante; `FrameInteractions.unmount` passa `state.build()`, e il resto della regola (armatura stivata, cella, raccolta) non cambia. I Javadoc dicono i numeri delle due corporature in parole, non con `{@value}`.
- [ ] **Step 5: passano**, con i comandi di fine task: 485 JUnit, 308 test in mondo per variante.
- [ ] **Step 6: commit.**

  ```bash
  git add src/main/java src/test/java
  git commit -m "frame, station: le fasce del clic per corporatura, con l'elmo in coda nel pesante, e le prove della stazione con un pesante sopra"
  ```

### Task 5a: Il per 3: regole, config e contatore

Protezione, consumi e rallentamento del pesante, dai tre moltiplicatori della config, con il contatore dell'energia che non trabocca (design §12.1-§12.5). Con la velocità cambiano anche i tempi dei due soffitti di `m4p1_shots.sh`, nello stesso task: con quelli di oggi il secondo passerebbe per soli 0,2 blocchi (§12.12).

**Files:**
- Modify: `core/config/ExoframesConfig.java`, `core/config/ConfigValidation.java`, `core/frame/FrameRules.java`, `core/frame/FrameBuild.java` (solo il Javadoc della classe), `core/energy/EnergyMeter.java`
- Test: `test/core/energy/EnergyMeterTest.java`, `test/core/config/ExoframesConfigTest.java`, `test/configfile/ConfigFileTest.java`, `test/core/frame/FrameRulesTest.java`, `gametest/EnergyGameTests.java`
- Modify: `tools/client/m4p1_shots.sh` (il passo 6 dell'esecuzione A, la testata), `tools/client/README.md` (i tempi e le velocità di `m4p1_shots.sh`), `README.md` (il solo paragrafo della config)

**Interfaces:**
- Produces: `ExoframesConfig.heavy`; `FrameRules.HEAVY_MAX_ARMOR_POINTS`, `HEAVY_MAX_SPEED_PENALTY`.
- Consumes: "Il per 3" di "I numeri"; `FrameState.build()`; `ConfigValidation.MAX_MULTIPLIER`.

- [ ] **Step 1: il contatore, prima.** `EnergyMeterTest.hugeTicksAreCountedInLong`: `new EnergyMeter(new EnergyRates(2, 8, 100_000, 15))` su `EnergyCell.full(10_000_000)`, un `tick` con `SPRINT`, 40 000 000 millesimi di moduli e moltiplicatore 60 toglie 2 700 000 RE; un contatore e una cella nuovi, con moltiplicatore 100, 4 500 000; il riporto resta 0. Run: `./gradlew --console=plain :1.21.1-neoforge:test --tests '*EnergyMeterTest*'` — Expected: rosso, `expected: <2700000> but was: <0>` (e 205 032 per il secondo).
- [ ] **Step 2: `EnergyMeter.tick` in `long`**: i millesimi del tick, la somma con il riporto e gli RE interi; alla cella si chiede al più `Integer.MAX_VALUE`. Run: lo stesso comando → verde.
- [ ] **Step 3: la config, i JUnit che falliscono.**
  - `ExoframesConfigTest.defaultsMatchSpec`: i tre moltiplicatori a 3,0. `heavyMultipliersStayAboveZeroAndAtMostTen`: per ciascun campo 0, −1, NaN, infinito e 10,5 danno 3,0 e un problema solo, che comincia con `heavy.<campo>`; 0,001, 1,0 e 10,0 restano, senza problemi.
  - `ConfigFileTest.fileWithoutTheHeavySectionTakesItsDefaultsSilently`, come quello della sezione `station`: i predefiniti senza `heavy` nel file: nessun problema, i tre a 3,0, il file identico. `nullHeavySectionIsOneProblem`: `{"heavy": null}` dà i soli problemi `List.of("heavy: section missing, using defaults")` e i predefiniti.
  - Run: `./gradlew --console=plain :1.21.1-neoforge:build` — Expected: la compilazione dei test si ferma su `heavy`.
- [ ] **Step 4: la sezione `heavy`** in `ExoframesConfig` (Javadoc: che cosa moltiplica ciascuno, che servono al solo server, design exoframe pesante §12.4) e in `ConfigValidation`, con `c.positive(nome, valore, predefinito, MAX_MULTIPLIER)` e il Javadoc della classe e di `MAX_MULTIPLIER`. Il Javadoc di `FrameBuild` dice che i numeri di quella tabella non vengono dalla config, e che i tre moltiplicatori del pesante stanno nella sezione `heavy`.
- [ ] **Step 5: le regole, i test che falliscono.** In `FrameRulesTest`:
  - `heavyAddsTheReachBonusWhateverTheEnergyAndPieces` si riscrive, non si allenta, e diventa `heavyDiffersFromTodayOnlyInItsOwnNumbers`: per ogni riga i due telai preparati allo stesso modo, i componenti qui sotto e il bonus della portata (1,25 e 1,5 contro 0 e 0), e tutti gli altri componenti di `FrameEffects` uguali.

    | Stato | Protezione, pesante e oggi | Velocità | Consumi |
    |---|---|---|---|
    | senza pezzi né cella | 0 e 0 | 0,165 e 0,255 | 3 e 1 |
    | sei pezzi, cella vuota | 15 e 7,5 | 0,165 e 0,255 | 3 e 1 |
    | sei pezzi, cella piena | 30 e 15 | 0,55 e 0,85 | 3 e 1 |
    | gambe rotte tutte e due, cella piena | 30 e 10,5 | 0,397375 e 0,614125 | 3 e 1 |
    | busto rotto, cella piena | 30 e 10,5 | 0,55 e 0,85 | 3,75 e 1,25 |

  - `heavyProtectionStopsAtThirtyBeforeTheEmptyCell`: 30, non 45, con sei pezzi; 15, non 22,5, a cella vuota; 30 senza il busto; 24,75 (25 punti) senza busto ed elmo; 13,5 (14 punti) con il solo busto. Il telaio di oggi non ha un tetto: con `tiers.protectionMultiplier.SCRAP` a 3,0 ne ha 45, il pesante 30.
  - `heavyBasePenaltyNeverMakesItFasterThanToday` (Review Focus 4): le quattro righe di design §12.3, velocità con sei pezzi e cella piena: (0,15; 3) 0,55; (0,50; 3) 0,25; (0,90; 3) 0,10; (0,15; 0,5) 0,925. Poi per ogni base fra 0, 0,15, 0,5, 0,75, 0,9 e 1 e ogni moltiplicatore fra 1, 3 e 10 la velocità del pesante sta fra 0 e quella del telaio di oggi.
  - `heavyReadsItsMultipliersFromTheConfig`: protezione 1,5, consumi 5, rallentamento 2, tutti diversi fra loro e da 3: il pesante con sei pezzi e la cella piena ha 22,5 punti, consumi 5, velocità 0,70 e un salto (`jump`) da 75 RE; `STANDARD`, con la stessa config, 15, 1, 0,85 e 15 RE.
  - In mondo, in `EnergyGameTests` (con una forma di `prepared` che prende la corporatura): `heavyModifiersAreThreeTimesTodays`: `frame_armor` 30 e `frame_speed` −0,45 con sei pezzi e 5 000 RE; 15 e −0,835 a 0 RE; di nuovo carico e senza il busto, 30. `heavyDrainsThreeTimesTodays`: da 5 000 RE venti tick di cammino portano a 4 976; un salto da solo, nel suo tick, su un altro giocatore, a 4 955.
  - Run: la build di una variante, poi `bash tools/run_gametests.sh 1.21.1-neoforge` — Expected: rossi i quattro JUnit (il pesante ha 15 punti, 0,85 e 1) e i due in mondo (`frame_armor` 15, 4 992, 4 985).
- [ ] **Step 6: `FrameRules`**, con la corporatura dello stato in uno `switch` esaustivo: la penalità di base, il tetto della protezione prima della riduzione a cella vuota, il moltiplicatore dei consumi in `consumptionMultiplier`, da cui passano già attività, moduli, salto e usi. Il Javadoc della classe dice i tre moltiplicatori.
- [ ] **Step 7: passano.** Run: la build e i test in mondo dei Global Constraints — Expected: 492 JUnit e 310 test in mondo per variante.
- [ ] **Step 8: i due soffitti** di `m4p1_shots.sh`, passo 6: `@tieni w 3` diventa `@tieni w 5` sotto il primo soffitto; l'altro `@tieni w 3`, che ferma il pesante contro i tappeti, resta; `@tieni shift+w 8` diventa `@tieni shift+w 12`. La testata dice i tempi nuovi e le velocità nuove, 0,12 blocchi per tick di cammino e 0,15 di corsa al posto di 0,18 e 0,24. Run: `EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh 1.21.1-neoforge <cartella>` → `OK 1.21.1-neoforge: scatti in <cartella>`.
- [ ] **Step 9: i documenti e il commit.** `README.md`, paragrafo della config: la sezione `heavy`, i tre campi, il predefinito 3,0, i limiti, che cosa succede a un file scritto prima. Poi i comandi di fine task.

  ```bash
  git add src/main/java src/test/java tools/client/m4p1_shots.sh tools/client/README.md README.md
  git commit -m "core, gametest: il pesante protegge, consuma e rallenta per tre, con i moltiplicatori nella config e il contatore in long"
  ```

### Task 5b: Il riquadro del client in movimento

Il controllo che la 4p-1 non aveva: un client che dà al pesante una grandezza diversa da quella del server, mentre cammina contro un soffitto (design §6.2, §11). Le due gallerie passano dall'esecuzione A di `m4p1_shots.sh` alla C, in sopravvivenza, e una riga nuova del log del client dice dove sta il giocatore.

**Files:**
- Modify: `client/AimLog.java`, `tools/client/m4p1_shots.sh`, `tools/client/client_shot.sh` (solo il commento di `EXO_SHOT_AIM_LOG`), `tools/client/README.md`
- Test: `test/client/AimLogTest.java`

**Interfaces:**
- Produces: `AimLog.move(String, double, double, double)`; la riga `Move ...`; il controllo `bordo`.
- Consumes: i tempi del Task 5a.

- [ ] **Step 1: il JUnit che fallisce.** `AimLogTest.moveCarriesPoseAndPosition`, con la lingua di partenza e con `Locale.ITALY`: `AimLog.move("STANDING", 23.6, -60.0, 10.5)` è `Move pose=STANDING pos=23.6000,-60.0000,10.5000`; `move("CROUCHING", 23.708, -59.9375, 10.5)` è `Move pose=CROUCHING pos=23.7080,-59.9375,10.5000`. Run: la build di una variante — Expected: la compilazione si ferma su `move`.
- [ ] **Step 2: `AimLog`** scrive la riga `Move` accanto a quella `Aim`, con la stessa proprietà di sviluppo, a ogni tick in cui la posa o la posizione cambiano; la riga `Aim` non cambia. Run: 493 JUnit.
- [ ] **Step 3: le gallerie nella C.** I tre `fill` e i passi del passo 6 lasciano l'esecuzione A ed entrano nella C subito dopo la preparazione, prima dei bersagli (Decisione 12), in sopravvivenza, con lo stesso pesante addosso e i tempi del Task 5a; i controlli `execute if|unless` restano gli stessi. La testata si rinumera; la frase "Il riquadro del client in movimento non ha un controllo che possa fallire" se ne va, e `mosso` rimanda a `bordo`.
- [ ] **Step 4: il controllo `bordo`**, in `course_checks`: legge `percorso/client.log` dalla prima riga `Move` con `pos=22.5000,-60.0000,10.5000` (il `tp` della seconda galleria) alla prima riga `Move pose=CROUCHING` dopo di lei. Vale se c'è almeno una riga `STANDING` con x di almeno 23,59 (W ha portato il client contro i tappeti) e nessuna riga con x oltre 23,65 o y diversa da −60.0000. Senza la riga di partenza o senza quella di arrivo è `KO`. La riga del controllo scrive la x più grande e le y viste. Rifiuta un client più basso del server, che al bordo salta fra 23,600 e 23,708 e sale sul tappeto, e un client che non scrive la riga.
- [ ] **Step 5: verde, e rosso con il difetto.** Run: `m4p1_shots.sh` su `1.21.1-neoforge` → `OK`, con `ok bordo`. Poi il difetto apposta, su `1.20.1-fabric`: in `frame/SuitSize.dimensions` l'altezza del telaio di oggi (`FrameBuild.STANDARD.heightScale()`) quando `player.level().isClientSide()`; la sequenza esce con 1 e scrive `KO bordo`, con la x oltre 23,65 (il percorso dopo può fermarsi per lo stesso difetto, e i controlli della C girano lo stesso, perché i log ci sono). Tolto il difetto (`git diff` senza `SuitSize`), di nuovo su `1.20.1-fabric` → `OK`. Su copie della cartella buona, con `M4P1_SOLO_CONTROLLI=1`: senza righe `Move`, e con una riga `Move pose=STANDING pos=23.7080,-59.9375,10.5000` aggiunta prima di `CROUCHING`: `KO bordo` tutte e due.
- [ ] **Step 6: i testi.** La testata di `m4p1_shots.sh` e `tools/client/README.md`: le gallerie nella C, la riga di `bordo` nella tabella dei controlli, la riga `Move` in `EXO_SHOT_AIM_LOG`, le durate nuove delle tre esecuzioni e l'intervallo informativo di `torso` ("nello scatto intero da … a …") con i valori delle due varianti misurate; il Task 9 li completa con le altre due.
- [ ] **Step 7: i comandi di fine task (493 JUnit, 310 test in mondo) e il commit.**

  ```bash
  git add src/main/java src/test/java tools/client
  git commit -m "client, tools: la posizione del client nel log, e un controllo che vede un pesante basso contro un soffitto"
  ```

> **Qui il pezzo si può dividere** (vedi "Se si divide in due unioni", in fondo): fin qui il pesante si fabbrica, si piazza, si arma, si smonta e vale tre volte tanto, e le luci sono quelle di oggi.

### Task 6a: Le luci spente senza cella o a 0 RE: i dati, la passata e lo sguardo

La risposta del proprietario alla domanda 13 di M4 §9, per i due telai e per ogni disegno della tuta (design §12.8). Il 6a e il 6b sono gli ultimi che toccano `src/`; se il limite settimanale stringe si tolgono insieme (vedi "Se si divide in due unioni"). Il modo di spegnere non è mai stato visto nel client: il 6a ci arriva con la strada più corta, e il 6b non comincia finché chi coordina non ha guardato gli scatti. Le righe di `docs/compat.md` le corregge il 6b, quando il modo è deciso.

**Files:**
- Modify: `compat/SuitSummary.java`, `compat/NbtKeys.java`, `compat/impl/SuitSummaryTags.java`, `compat/client/SuitView.java`, `client/StationLayout.java` (`suitView`), `compat/impl/client/SuitRendererImpl.java` (solo `GlowLayer`)
- Test: `test/compat/impl/SuitSummaryTagsTest.java`, `test/compat/client/SuitViewTest.java`, `test/client/StationLayoutTest.java`, `test/client/PilotPoseTest.java` (le due viste con la corporatura passano da `withBuild`)

**Interfaces:**
- Produces: `SuitSummary.lit()`, `SuitView.lit()`, `NbtKeys.UNLIT`.
- Consumes: `StationView.build()` e `cell()` (Task 1); `FrameState.cell()`, `EnergyCell.isEmpty()`.

- [ ] **Step 1: i JUnit che falliscono.** Dove si prova una vista spenta, prima la premessa: la stessa, con la cella carica, è accesa.
  - `SuitSummaryTagsTest.lightsFollowTheCellOfTheState`: `SuitSummary.of` di uno stato senza cella e con una cella a 0 RE ha `lit()` falso; a 1 RE (sotto il 10 %) e piena, vero; `new SuitSummary(pieces)` e `BARE` veri. In `ofFrameStateCopiesTierConditionAndAppearance` uno stato vuoto non è più `BARE`: è `new SuitSummary(Map.of(), false)`.
  - `SuitSummaryTagsTest.unlitIsWrittenOnlyWithTheLightsOff` (Review Focus 3): acceso, il compound `visual` ha la sola chiave `pieces`, come oggi; spento ha anche `unlit` a vero, e riletto è uguale; un `visual` senza `unlit`, con `unlit` falso o con un testo al suo posto si legge acceso.
  - `SuitViewTest.lightsSurviveEveryCopy`: un riassunto spento, `new SuitSummary(pieces, false)`, resta spento dopo `SuitView.of` e dopo `withBuild` con ciascuna corporatura; acceso, resta acceso; `new SuitView(pieces)` è accesa. L'attesa di `NullPointerException` per la corporatura passa da `withBuild(null)`.
  - `StationLayoutTest.previewOfAHeavyWithAnEmptyCellIsHeavyAndOff`: `suitView` di una vista `HEAVY` con la cella a 0 su 10 000 è `HEAVY` e spenta; con 1 RE è accesa; senza cella è spenta.
  - Run: la build di una variante — Expected: la compilazione si ferma su `lit()`.
- [ ] **Step 2: i dati**, come in "Tipi nuovi e cambiati": il componente nel riassunto e nella vista, la chiave `unlit` scritta solo a luci spente e letta con tolleranza, `StationLayout.suitView` che ricava "accesa" da `view.cell()`. Nessun altro costruttore a due argomenti di `SuitView` resta.
- [ ] **Step 3: la passata.** `GlowLayer.render` legge la vista del disegno in corso del suo renderer. Accesa: come oggi, `LightTexture.FULL_BRIGHT` e il colore del renderer. Spenta: `packedLight`, la luce del posto che `render` riceve, e `Color.ofOpaque(0x383838)`, in una costante con il suo perché (design exoframe pesante §12.8); il resto della passata non cambia. Il Javadoc dice i due casi, e che spenta si disegna lo stesso perché i texel accesi sono dipinti rossi anche nell'atlante. Run: 497 JUnit.
- [ ] **Step 4: i quattro test visti rossi.** Il rosso del passo 1 è solo di compilazione. Con quattro difetti messi apposta, insieme: `SuitSummary.of` che finisce con `new SuitSummary(pieces)`; `SuitView.withBuild` che passa `lit` vero; `StationLayout.suitView` che passa `lit` vero; `SuitSummaryTags.read` che ignora `unlit`. Run: `./gradlew --console=plain :1.21.1-neoforge:test` — Expected: rossi, nell'ordine dei difetti, `lightsFollowTheCellOfTheState` (con `ofFrameStateCopiesTierConditionAndAppearance`), `lightsSurviveEveryCopy`, `previewOfAHeavyWithAnEmptyCellIsHeavyAndOff`, `unlitIsWrittenOnlyWithTheLightsOff`; i messaggi vanno nel rapporto. Tolti (`git diff`), di nuovo 497 JUnit.
- [ ] **Step 5: lo sguardo.** Un'esecuzione usa e getta di `client_shot.sh` su `1.21.1-neoforge`, con `EXO_SHOT_PLAIN_VIEW=true`, di giorno e poi nella scatola buia di `m4d_shots.sh`: la tuta di oggi (`debug wear scrap 0`) da dietro e di fronte, a 0 RE e a 10 000 RE; il pesante piazzato con `debug place heavy bare` (senza cella) e con `debug place heavy scrap`, da dietro, in F2 come in `m4p1_shots.sh`. Il rapporto dà i percorsi degli scatti e i numeri di `luci`. Chi coordina, chiuso il task, li guarda e decide:
  - *va bene*: si passa al 6b;
  - *un altro grigio*: al più 0,23 per canale, perché oltre la misura `luci` conta di nuovo i texel della maschera; si cambia la costante e si rifanno gli scatti;
  - *il ripiego* del design: a luci spente la passata si salta. Allora di giorno le luci restano rosse, `spenta-giorno` nel 6b e `luci-giorno` nel Task 8 non si fanno, e la checklist lo dice.
- [ ] **Step 6: i comandi di fine task (497 JUnit, 310 test in mondo) e il commit.**

  ```bash
  git add src/main/java src/test/java
  git commit -m "client, compat: le luci spente senza cella o a 0 RE, da guardare"
  ```

### Task 6b: Le luci spente, provate in mondo e nel client vero

Le prove, le sequenze e i documenti delle luci, quando chi coordina ha deciso il modo di spegnere.

**Files:**
- Test: `gametest/CellGameTests.java`
- Modify: `tools/client/m4d_shots.sh`, `tools/client/arm_measure.sh` (la prova), `tools/client/README.md`, `tools/client/client_shot.sh` (un commento)
- Modify: `docs/compat.md` (il riassunto visivo, la passata delle luci, `SuitView`, la chiave `visual`), `docs/test-in-gioco/m4d-grafica.md` (il punto B e il passo 15), `docs/test-in-gioco/m3a-vedere-il-telaio.md`, `docs/test-in-gioco/m3b-entrare-e-uscire.md` (la parola "Dettagliata")

**Interfaces:**
- Produces: i controlli `spenta-giorno` e `spenta-buio` di `m4d_shots.sh`.
- Consumes: `SuitSummary.lit()` e la passata spenta (Task 6a), con l'esito dello sguardo; `CellSwap.handle`, `SuitTick.tick`, `SlotGuard.tick`.

- [ ] **Step 1: i test in mondo**, in `CellGameTests`.
  - `placedFrameLightsFollowTheCell`, per ciascuna corporatura: un telaio piazzato senza pezzi con una cella da 3 000 RE ha `frame.summary().lit()` vero; tolta la cella a mano, accovacciati, falso; rimessa, vero; scambiata con una cella vuota, falso.
  - `wornTorsoLightsFollowTheCell` (Review Focus 2 e 3): un giocatore in sopravvivenza con la tuta e una cella da 1 RE; dopo `SuitTick.tick` e `SlotGuard.tick` il riassunto sul segnaposto del torso è acceso. Un salto svuota la cella: al tick dopo è spento. `CellSwap.handle` con una cella da 9 000 RE nell'inventario: al tick dopo è acceso, `frame_armor` è 15 e `frame_speed` −0,15. Di nuovo a 0 RE, un altro stack del torso con il riassunto acceso, come lo lascia un salvataggio di prima, messo nello slot del petto: il primo tick lo corregge.
  - Rossi con un difetto apposta: `new SuitSummary(pieces)` in fondo a `SuitSummary.of`. Run: `bash tools/run_gametests.sh 1.21.1-neoforge` con il difetto (due rossi) e senza (312 passati).
- [ ] **Step 2: `m4d_shots.sh`, la coppia spenta e accesa** (Decisione 6). Una seconda esecuzione di `client_shot.sh`, in `<cartella>/spenta`, con `EXO_SHOT_PLAIN_VIEW=true`: la prima, con i passi e le soglie di oggi, non cambia. La tuta di oggi dipinta di magenta (`debug wear scrap 0 FF00FF FF00FF`), vista da dietro; di giorno `debug energy 0`, 5 s, `spenta-giorno`, `debug energy 10000`, 5 s, `accesa-giorno`; nella scatola buia `accesa-buio`, `debug energy 0`, 5 s, `spenta-buio`; poi la scatola via, `debug wear off` e la prima persona. Con la vista piatta il campo visivo resta a 70 gradi invece di 65, e le luci accese attese sono circa 2270 pixel invece di 2771 [calcolo], sopra `LUCI_RETRO_MIN`. Due controlli:

    | Controllo | Misura in `SCENE_RECT` | Deve valere | Che cosa rifiuta |
    |---|---|---|---|
    | `spenta-giorno` | `luci spenta-giorno`; `magenta spenta-giorno`; `luci accesa-giorno` | 0; almeno `SPENTA_MAGENTA_MIN`; almeno `LUCI_RETRO_MIN` | luci sempre accese; una tuta che non si disegna; luci che non tornano |
    | `spenta-buio` | `luci spenta-buio`; `luci accesa-buio` | 0; almeno `LUCI_RETRO_MIN` | luci sempre accese al buio; luci che non tornano |

  - Nello stesso file, le voci di M4 §18 e §20: `unset EXO_SHOT_MAIN_HAND`; una variante sconosciuta esce con 2 prima di tutto; in "solo controlli" un `log-check.txt` non vuoto fa fallire e l'ultima riga lo dice, come in `m4a_shots.sh`; il controllo `giorno` vuole anche `chiari luce-fronte VISOR_RECT` di almeno 350 (misurati 719), e così rifiuta una tuta che di giorno, di fronte, non ha il vetro della visiera; la testata dice dove si misura il resto dell'aspetto di giorno (`dipinto` di `m3d_shots.sh`, `anteprima` di `m4a_shots.sh`), che `ossa` sul telaio nudo vede anche ciò che è acceso dietro le sbarre della gabbia, e che `LUCI_RETRO_MIN`, metà di 2771, controlla anche `notte` (2745 e 2756).
  - In `arm_measure.sh`, nell'immagine `buio.png` della prova, tre rettangoli: `rgb(200,120,30)` in 100,200-119,209, `rgb(45,5,5)` in 200,200-229,209, `rgb(30,50,60)` in 300,200-319,209. `luci` di tutta l'immagine resta `luci=1100 riquadro=130x20+100+100`; `chiari` diventa `chiari=1400 riquadro=220x110+100+100`; le altre uscite non cambiano. Run: `bash tools/client/arm_measure.sh --selftest` → `OK arm_measure`; con una delle condizioni di `luci` tolta per prova, fallisce.
- [ ] **Step 3: nel client vero.** Run: `EXO_ACCEPT_EULA=true bash tools/client/m4d_shots.sh <variante> <cartella>` su `1.21.1-neoforge` (da cui `SPENTA_MAGENTA_MIN`) e su `1.20.1-forge` — Expected: `OK`, con i controlli di oggi alle soglie di oggi e i due nuovi. Su copie della cartella: `accesa-giorno` al posto di `spenta-giorno`, uno scatto senza tuta (`vuoto` di `m4p1_shots.sh`) al posto di `spenta-giorno`, `spenta-buio` al posto di `accesa-buio`: `KO` ogni volta, sul controllo giusto.
- [ ] **Step 4: i documenti.** `docs/compat.md` nelle voci nominate sopra (la chiave `unlit`, che un client di prima ignora tenendo le luci accese; la passata spenta; il componente `lit`). In `tools/client/README.md` la seconda esecuzione, i due controlli, la riga di `EXO_SHOT_MAIN_HAND` che nomina `m4d_shots.sh`. In `m4d-grafica.md`: al punto B "ricomincia da questo punto" non rifà "Le opzioni della misura", che annoterebbe i valori già cambiati, e la doppia frase "riavvia il gioco" / "Avvia il gioco" diventa una; al passo 15 la prova "con una mod alla volta" salta il `/fill … hollow` se la stanza c'è già. "Dettagliata" diventa "Sofisticata" in `m3a-vedere-il-telaio.md` (due volte), in `m3b-entrare-e-uscire.md` e nel commento di `client_shot.sh` sulle opzioni (`grep -rn Dettagliata docs/test-in-gioco tools/client` vuoto).
- [ ] **Step 5: i comandi di fine task (497 JUnit, 312 test in mondo) e il commit.**

  ```bash
  git add src/main/java tools/client docs/compat.md docs/test-in-gioco
  git commit -m "gametest, tools, docs: le luci spente senza cella o a 0 RE, provate in mondo e nel client vero"
  ```

### Task 7: Lo scheletro delle sequenze in `measure_lib.sh`

Sei sequenze portano in copia l'esecuzione, i problemi e il verdetto, e le copie già divergono (design §11, §12.12). Prima della settima il comune va in un posto solo, con una prova sua. Nessun comportamento della mod cambia: `src/` non si tocca.

**Files:**
- Modify: `tools/client/measure_lib.sh`, `tools/client/m3d_shots.sh`, `m4a_shots.sh`, `m4b_shots.sh`, `m4c_shots.sh`, `m4d_shots.sh`, `m4p1_shots.sh` (stessa cartella), `tools/client/m3c_shots.sh` (solo i testi su "moved wrongly"), `tools/client/README.md`

**Interfaces:**
- Produces: le funzioni di "Lo scheletro delle sequenze"; `bash tools/client/measure_lib.sh --selftest` → `OK measure_lib`.
- Consumes: le sequenze com'erano alla BASE del task.

- [ ] **Step 1: le cartelle di confronto.** Gli script della BASE (`git show <BASE>:tools/client/<file>`) in una cartella temporanea, `vecchi/`. Per ogni sequenza una cartella buona di `1.21.1-neoforge`: quelle dei Task 1, 5b e 6b per `m4a`, `m4p1` e `m4d` se ci sono ancora, altrimenti una corsa; una corsa per `m3d`, `m4b` e `m4c`. Tutte `OK`.
- [ ] **Step 2: la prova dello scheletro, prima.** `measure_lib.sh --selftest`, che il file riconosce solo quando è eseguito e non caricato con `source`; al posto di `client_shot.sh` uno script finto (`CLIENT_SHOT`) che crea i file che gli si dicono ed esce con il codice che gli si dà. Prova: una variante giusta e una sconosciuta; un'esecuzione riuscita, una uscita con 3, una con un `log-check.txt` non vuoto, con e senza nome; una uscita subito, che non lascia passare gli scatti di una volta prima; `EXO_SHOT_PLAIN_VIEW=true run_shots ...` che arriva allo script finto; in "solo controlli" un `log-check.txt` vuoto, uno non vuoto e uno che manca; uno scatto che manca (i controlli non girano); `finish` con tutto a posto (uscita 0, con e senza il suffisso), con un controllo fallito e con un problema (uscita 1, `FAIL`); `CRITERIA` con 300 e 1400 e con 305 e 999 (`3.05 e 9.99`); `close` con 95, 94, 105 e 106 contro 100. Run: `bash tools/client/measure_lib.sh --selftest` — Expected: `FAIL`, le funzioni non ci sono.
- [ ] **Step 3: le funzioni**, come nella tabella. Run: → `OK measure_lib`.
- [ ] **Step 4: le sei sequenze** caricano il file in testa e perdono le loro copie (`problems`, `run`, la pulizia, `missing`, `close`, il verdetto finale; `m4p1_shots.sh` anche `rect_of`, `near` e `judge`). Restano loro i passi, i riquadri, le soglie, i controlli e le variabili `EXO_SHOT_*` di ogni esecuzione. Le testate dicono la regola comune: una variante sconosciuta esce con 2, e in "solo controlli" un `log-check.txt` non vuoto o che manca fa fallire.
- [ ] **Step 5: le uscite sono le stesse.** Per ogni sequenza, in "solo controlli", lo script di `vecchi/` e quello nuovo sulla cartella buona e su tre copie guastate (uno scatto tolto; uno scatto sostituito da un altro, che fa fallire un controllo; un `log-check.txt` con una riga). `diff` delle uscite e dei codici: uguali, tranne tre differenze volute, da elencare nel rapporto: il suffisso `(esecuzione saltata, solo i controlli)` in `m3d` e `m4c`; il `log-check.txt` non vuoto, che `m3d` e `m4c` prima lasciavano passare; quello che manca, che prima fermava solo `m4p1`. Una variante sconosciuta esce con 2 in tutte e sei (`m3d` e `m4c` uscivano con 1).
- [ ] **Step 6: con il client vero.** Run: `m4a_shots.sh` (un'esecuzione) e `m4p1_shots.sh` (tre) su `1.21.1-neoforge` → `OK`. Le altre le rifà il Task 9.
- [ ] **Step 7: "moved wrongly" in `m3c_shots.sh`.** La testata e il messaggio d'errore dicono che cosa prova la riga: uno scarto di oltre un quarto di blocco in un tick fra client e server; la sua assenza non prova che i due siano d'accordo, perché la tuta cammina a 0,18 blocchi per tick e corre a 0,24. La regola (nessuna riga) resta.
- [ ] **Step 8: `tools/client/README.md`**: la voce di `measure_lib.sh` con le funzioni nuove, la prova e che cosa imposta chi lo carica; le voci delle sequenze dove dicevano regole diverse. Poi i comandi di fine task (con il selftest nuovo) e il commit.

  ```bash
  git add tools/client
  git commit -m "tools: lo scheletro delle sequenze del client in un posto solo, con la sua prova"
  ```

### Task 8: `m4p2_shots.sh`

La sequenza della parte: ciò che nessun test in mondo vede, perché chiama il clic senza la portata e non disegna nulla (design §6.2). Vuole un clic nel mondo da accovacciati, che `client_shot.sh` non sa fare.

**Files:**
- Create: `tools/client/m4p2_shots.sh`
- Modify: `tools/client/client_shot.sh` (il passo `@click`), `tools/client/README.md`, `tools/README.md` (l'elenco delle sequenze)

**Interfaces:**
- Produces: `EXO_ACCEPT_EULA=true bash tools/client/m4p2_shots.sh <variante> <cartella>`; il passo `@click destro|sinistro [maiuscole]`.
- Consumes: "`m4p2_shots.sh`: passi, posti e mire", "L'anteprima del pesante sulla stazione", lo scheletro del Task 7; lo scatto a 32 del Task 1, in `task-1-prove/` (se non c'è più si rifà, con `previewPxPerBlock` di `HEAVY` a 32 per prova).

- [ ] **Step 1: il clic da accovacciati.** Nel `--selftest` di `client_shot.sh`: fra i passi giusti `@click destro maiuscole` e `@click sinistro maiuscole`; fra gli sbagliati `@click maiuscole`, `@click destro shift`, `@click destro maiuscole 1`. Run: `bash tools/client/client_shot.sh --selftest` — Expected: `FAIL` sui due giusti. Poi il passo: Maiusc sinistro giù, 0,5 s (il giocatore si accovaccia e il server lo sa), il clic, 0,2 s, Maiusc su; il tasto è in `held_key`, così un'interruzione lo rilascia. Run: → `OK passi`.
- [ ] **Step 2: lo script**, con lo scheletro: la testata con i passi, i controlli, che cosa rifiuta ciascuno, che cosa non prova e quanto dura (cita il design, mai il piano); i passi 1-9 e i sei controlli delle sezioni comuni; le soglie provvisorie a 10 e `PREVIEW_RECT` vuoto finché non è misurato, con la regola di `judge` di `m4p1_shots.sh` (un riquadro vuoto è `KO` e scrive il misurato). Non prova: il jar di produzione; il rifiuto con quattro blocchi, il libro delle ricette vero e la fabbricazione (test in mondo e checklist); il vetro della visiera.
- [ ] **Step 3: la prima variante.** Run: `EXO_ACCEPT_EULA=true bash tools/client/m4p2_shots.sh 1.21.1-neoforge <cartella>`; si scrivono `PREVIEW_MIN`, `PREVIEW_RECT`, `SEL_MIN`, `ICON_MIN`, `ICON_DIFF_MIN` con il valore misurato accanto. Poi, con `M4P2_SOLO_CONTROLLI=1` → `OK 1.21.1-neoforge: scatti in <cartella> (esecuzione saltata, solo i controlli)`.
- [ ] **Step 4: i rossi**, su copie della cartella, ciascuno sul controllo giusto:

  | Copia guastata | `KO` atteso |
  |---|---|
  | `icona-oggi` al posto di `icona-pesante`; `icona-vuota` al posto di `icona-pesante`; un rettangolo `F800F8` in `SLOT1_RECT` | `icona` |
  | `acceso-giorno` al posto di `spento-giorno`; `icona-vuota`, dove il pesante non c'è, al posto di `spento-giorno` | `luci-giorno` |
  | `spento-buio` al posto di `acceso-buio` | `luci-buio` |
  | `stazione-aperta` di `m4a_shots.sh` (il telaio di oggi) al posto di `anteprima-0` | `anteprima` |
  | lo scatto a 32 del Task 1 al posto di `anteprima-90` | `bordi` |
  | `anteprima-0` al posto di `anteprima-scelta`; `scelta-torso` di `m4a_shots.sh` al suo posto | `scelta` |

  E un controllo sul server, durante l'esecuzione: con l'elmo tolto da `FrameBuild.HEAVY.middleTail()` per prova, su `1.21.1-neoforge`, l'esecuzione si ferma al quarto clic della fascia di mezzo. Poi si rimette.
- [ ] **Step 5: una seconda variante**, `1.20.1-fabric` → `OK`, senza toccare le soglie.
- [ ] **Step 6: i documenti, i comandi di fine task e il commit.** `tools/client/README.md`: la voce della sequenza con la tabella dei controlli, il passo nuovo in "Passi del client", le righe delle variabili `EXO_SHOT_*` che elencano gli script. `git diff --stat <BASE> -- src` vuoto.

  ```bash
  git add tools/client tools/README.md
  git commit -m "tools: la sequenza del pesante al banco e alla stazione nel client vero, e il clic da accovacciati"
  ```

### Task 8b: La visuale del pesante

La risposta del proprietario alla domanda 12, arrivata il 24/12 a parte in corso: "Togli lo zoom", solo nel pesante (design §12.7; le prove in §6.2, "La visuale del pesante"). Viene prima delle quarantotto corse, perché tocca `src/` (Decisione 23).

**Files:**
- Create: `client/SuitFov.java`, `mixin/client/AbstractClientPlayerFovMixin.java`, `test/client/SuitFovTest.java`
- Modify: `client/BuildLook.java`, `client/AimLog.java`, `compat/FrameAttributes.java`, `compat/impl/FrameAttributesImpl.java`, `src/main/resources-mc1.20.1/redstone_exoframes.mixins.json`, `src/main/resources-mc1.21.1/redstone_exoframes.mixins.json`, `gametest/EnergyGameTests.java` (`assertModifiers`), `test/client/BuildLookTest.java`, `test/client/AimLogTest.java`, `tools/check_jars.sh` (e2), `tools/client/m4p1_shots.sh` (l'esecuzione C, i suoi controlli, la testata), `tools/client/client_shot.sh` (solo il commento di `EXO_SHOT_AIM_LOG`), `tools/client/README.md`, `docs/compat.md`

**Interfaces:**
- Produces: `double FrameAttributes.speedChange(Player player)`, l'importo del modificatore `frame_speed` del giocatore, 0,0 se non c'è; `boolean BuildLook.slownessNarrowsView()`, l'ultimo componente del record; `SuitFov.onSpeedApplied(AbstractClientPlayer player, float modifier)`, pubblico, e `static float SuitFov.withoutSuit(float modifier, double speed, double walkingSpeed, double suitChange)`, del pacchetto; la riga `View fov=<valore>` di `AimLog`; il controllo `visuale` di `m4p1_shots.sh`.
- Consumes: `SuitSize.build(Player)`, `BuildLook.of(FrameBuild)`, `Compat.attributes()`.

- [ ] **Step 1: i JUnit.** `SuitFovTest`, tre test, attese con uno scarto di 1e-5: `heavySlownessIsTakenOutOfTheView` (velocità di cammino 0,1: 0,775 con velocità 0,055 e −0,45 → 1; 0,8575 con 0,0715 e −0,45 → 1,15; 0,5825 con 0,0165 e −0,835 → 1; ogni valore di partenza è prima affermato uguale a (velocità / 0,1 + 1) / 2); `everythingElseStillCounts` (in volo 0,8525 con 0,055 e −0,45 → 1,1; Lentezza II 0,6925 con 0,0385 e −0,45 → 0,85); `gameValueStaysWithoutAUsableChange` (il valore dato, uguale al bit, con modificatore 0, con velocità di cammino 0, con modificatore −1 e −1,5). `AimLogTest.viewCarriesTheModifier`: `AimLog.view(0.925f)` è `View fov=0.9250`, anche con `Locale.ITALY`. `BuildLookTest`: `STANDARD` stringe, `HEAVY` no, nei due test che ci sono. Run: → rossi, o non compilano dove il nome non c'è ancora.
- [ ] **Step 2: la lettura del modificatore.** `FrameAttributes.speedChange`, per versione come `reach` (UUID e `getAmount()` su 1.20.1, id e `amount()` su 1.21.1), con il suo posto nell'elenco delle differenze del Javadoc. In `EnergyGameTests.assertModifiers` anche `Compat.attributes().speedChange(player)` è la velocità data; i test in mondo restano 312.
- [ ] **Step 3: il conto e l'aggancio.** `SuitFov.withoutSuit` è la formula di design §12.7, con il valore del gioco se il modificatore è 0, se la velocità di cammino è 0 o se 1 + modificatore non è positivo. `onSpeedApplied` legge la corporatura con `SuitSize.build(player)`: se è quella di una riga che stringe (`BuildLook.of(b).slownessNarrowsView()`) il valore non cambia, altrimenti, anche senza torso, toglie `speedChange`; chiamata a ogni tick per ogni giocatore, non lancia, come `HeavyReach` (una riga nel log per avvio, e il valore del gioco). Il mixin, elencato per quinto nella sezione `client` delle due configurazioni comuni:

  ```java
  @Mixin(AbstractClientPlayer.class)
  abstract class AbstractClientPlayerFovMixin {
      @ModifyVariable(method = "getFieldOfViewModifier()F", at = @At(value = "STORE", ordinal = 2), ordinal = 0)
      private float exoframes$suitView(float modifier) {
          return SuitFov.onSpeedApplied((AbstractClientPlayer) (Object) this, modifier);
      }
  }
  ```

  Il bersaglio nei jar: `method_3118` sulle due Fabric (`class_742`), `m_108565_` su Forge, il nome Mojang su NeoForge. Prima di scriverlo si riguarda con `javap -c` che il terzo `fstore` del primo float locale sia quello della velocità, nei quattro jar.
- [ ] **Step 4: `tools/check_jars.sh` (e2)**: la quinta classe ammessa nella sezione `client`, il suo bersaglio in `TARGETS` per loader e versione, e `getFieldOfViewModifier(` fra i nomi Mojang. Run: `bash tools/check_jars.sh` → `OK jars`; e, su una copia dei jar, rosso con la voce tolta da un `redstone_exoframes.mixins.json`.
- [ ] **Step 5: la riga `View` e il controllo `visuale`.** `AimLog`: `static String view(float modifier)`, `View fov=%.4f` con `Locale.ROOT`, da `player.getFieldOfViewModifier()`, scritta quando cambia, con la sua ultima riga. In `m4p1_shots.sh`, esecuzione C, fra il caso a carponi e il passo "fine": un passo in più, *visuale*, con il pesante ancora addosso: `execute as Exo run exoframe debug energy 0`, 2 s; `debug wear off`, 2 s; `debug wear scrap`, 2 s; `debug wear off`, 2 s; il passo "fine" perde il suo `debug wear off`, che non troverebbe nulla da togliere. `visuale` legge tutte le righe `View fov=` di `percorso/client.log`, in ordine: `ok` solo se sono esattamente `1.0000 0.9250 1.0000`, e la riga del controllo le scrive. Nella testata: il passo, il controllo, che cosa rifiuta, e i tempi misurati di nuovo.
- [ ] **Step 6: nel client vero.** `EXO_ACCEPT_EULA=true bash tools/client/m4p1_shots.sh 1.21.1-neoforge <cartella>` → `OK`, con `ok visuale`. Sulle altre tre, una sequenza usa e getta di `client_shot.sh` con `EXO_SHOT_AIM_LOG=true`: il pesante a cella piena e fermo, in cammino, a 0 RE, `off`, il telaio di oggi, `off` → le stesse tre righe `View`. **Il rosso**: con `slownessNarrowsView` del pesante a vero per prova, la stessa sequenza usa e getta dà `0.7750` e `0.5825`; e `visuale` dice `KO` con `M4P1_SOLO_CONTROLLI=1` su una copia della cartella con quel log al posto del suo. Poi si toglie.
- [ ] **Step 7: i documenti, i comandi di fine task e il commit.** `docs/compat.md`: `FrameAttributes` (la lettura nuova), `AimLog` (tre righe), "Mixin" (un quinto tipo, la voce nella sezione `client`, i nomi nei jar, il bersaglio verificato) e "Limiti noti e rinvii" (una mod che riscrive `getFieldOfViewModifier` per intero ferma il client all'avvio, come per `pick`). `tools/client/README.md`: `m4p1_shots.sh`, la tabella dei controlli, `EXO_SHOT_AIM_LOG`.

  ```bash
  git add src tools/check_jars.sh tools/client docs/compat.md
  git commit -m "fix: nel pesante la lentezza della tuta non stringe piu' la visuale"
  ```

### Task 8c: Rientrare, arrivare, riapparire

Tre correzioni al codice trovate rileggendolo a fondo mentre partivano le corse (design §12.14; le prove in §6.2, "Dalla rilettura del codice"). Le corse ripartono dopo questo task (Decisione 24).

**Files:**
- Create: `frame/PortalArrival.java`
- Modify: `frame/FrameEntry.java`, `frame/SuitTick.java`, `entity/ExoframeEntity.java`, `frame/FramePlacement.java` (solo il Javadoc di `refreshView`), `client/SuitFov.java`, `gametest/ExoframeGameTests.java`, `gametest/HeavyFrameGameTests.java`, `test/client/SuitFovTest.java`, `test/client/HeavyReachTest.java`, `docs/compat.md` (solo le righe che diventano false)

**Interfaces:**
- Produces: `static void PortalArrival.settle(ServerPlayer player)`, del pacchetto `frame`; `static float SuitFov.forBuild(Optional<FrameBuild> build, float modifier, double speed, double walkingSpeed, double suitChange)`, del pacchetto `client`, pura.
- Consumes: `SuitSize.standingBox(FrameBuild, Vec3)`, `Compat.frameState().placed(server, frameId)`, `SuitSummary.of(FrameState)`, `ExoframeEntity.setSummary`.

- [ ] **Step 1: rientrare a cella vuota.** Il test in mondo, accanto a `exitInAShaftStaysInPlace`: `deadCellLetsYouBackInFromInsideTheFrame`, per `STANDARD` e per `HEAVY`, con la cella a 0 RE e poi senza cella. Un pozzo di pietra largo uno, più alto della corporatura; il giocatore indossa il telaio in fondo; premessa: `FrameEntry.exit` è vero, la posizione non cambia e gli occhi stanno in `SuitSize.standingBox(build, piedi del telaio)`; poi il clic vero a mano vuota, con il punto colpito negli occhi (così lo manda il client). Attese: il giocatore indossa di nuovo quel telaio (stesso `frameId`), nessun messaggio `NO_CELL`. Controprova, nello stesso test: un altro giocatore, padrone di un telaio uguale e a un blocco dal suo centro, fa lo stesso clic e resta fuori con un `NO_CELL`. Rosso sul codice di oggi: il primo resta fuori con `NO_CELL`. Poi `FrameEntry.enter`: la cella non si guarda se gli occhi del giocatore stanno in quel riquadro; la condizione è la stessa di `stepOut`, in un metodo solo che chiamano tutti e due; l'ordine degli altri rifiuti non cambia. Il Javadoc di `enter` dice la regola nuova e il perché. In `enterRefusedWithoutAChargedCell` il giocatore finto si mette a un blocco dal telaio, dentro il test, perché l'esito non dipenda da dove nasce.
- [ ] **Step 2: arrivare da un portale.** Il test in mondo in `HeavyFrameGameTests`: `arrivalInsideTheFloorIsLiftedOntoIt`. Un pavimento di pietra spesso tre, tre blocchi d'aria sopra e un soffitto; un giocatore nel pesante con i piedi 1,95 sotto la cima del pavimento. Il cambio di dimensione si fa come nel test di `EnergyGameTests` che usa `setServerLevel` (un `SuitTick.tick` nell'altra dimensione, poi il ritorno, poi il `tick` che la vede cambiata). Attese: prima, senza cambio di dimensione, un `tick` non lo muove; dopo il `tick` che la vede cambiata i piedi stanno sulla cima del pavimento, con la stessa x e z, e al tick del giocatore la posa è `SWIMMING`; con i piedi già sul pavimento lo stesso cambio non lo muove. Rosso sul codice di oggi: resta sotto. Poi `PortalArrival.settle`, chiamato da `SuitTick.tick` nel ramo della dimensione nuova: se il riquadro della posa a carponi del giocatore (`player.getDimensions(Pose.SWIMMING)`) urta dove sta, prova i piedi a `ceil(y)` e a `ceil(y) + 1`, stessa x e z, e con il primo libero lo porta lì con `player.teleportTo(level, x, y, z, yaw, pitch)`; altrimenti nulla. Un'eccezione resta dentro il `try` del tick.
- [ ] **Step 3: riapparire.** Il test in mondo, accanto a quelli del primo tick in `ExoframeGameTests`: `reloadedFrameShowsItsRecordBeforeAnyTick`. Un telaio piazzato con dei pezzi e senza cella; la sua entità salvata in un tag (`saveWithoutId` più l'id del tipo) e riletta con `EntityType.loadEntityRecursive` nello stesso livello; premessa: il riassunto del record è diverso da `SuitSummary.BARE` nei pezzi e nelle luci. Attesa: prima di ogni tick `summary()` è uguale a `SuitSummary.of(record.state())`. Seconda attesa: riletta con un UUID che il registro non conosce resta `BARE` e non lancia. Rosso sul codice di oggi: `BARE`. Poi `ExoframeEntity.readAdditionalSaveData`: se `level()` è un `ServerLevel` e il suo server è sul proprio thread (`isSameThread()`), e il registro ha il record piazzato con quell'identità, `setSummary(SuitSummary.of(stato))`. `tick` e `alignToRecord` non cambiano; i commenti che dicono che il riassunto arriva al primo tick si correggono.
- [ ] **Step 4: due JUnit.** `SuitFov.forBuild` è la scelta di `onSpeedApplied` senza il gioco: il valore dato se la corporatura c'è e stringe, altrimenti, anche senza torso, `withoutSuit`; `onSpeedApplied` la chiama. In `SuitFovTest.heavySlownessIsTakenOutOfTheView` tre asserzioni: 0,775 con 0,055, 0,1 e −0,45 dà 1 per `HEAVY`, 0,775 per `STANDARD`, 1 senza torso. `HeavyReachTest.jumpingTowerIsOutOfReach`: il blocco `(0, -61, 0)` con i piedi in (0,5; −60 + h; 0,5) è scartato con h 1,0013 e 1,0244 e non con 0,99, con gli occhi in piedi e con quelli accovacciati.
- [ ] **Step 5: nel client vero**, sequenze usa e getta di `client_shot.sh`, su `1.20.1-forge` e `1.21.1-neoforge`. (a) Il pozzo: in sopravvivenza, il pesante a 0 RE in fondo a un pozzo largo uno profondo 6; V tenuto; il telaio c'è e il giocatore è rimasto lì; un clic a mano vuota: di nuovo dentro (il registro dal server, `Frame ... entered`). (b) Il viaggio: un portale di ossidiana con l'interno largo 2 e alto 6, il pesante dentro che salta tenendo lo spazio finché il viaggio scatta; all'arrivo, in un portale nuovo, la y del giocatore letta dal server è intera, il blocco sotto è ossidiana e la posa è a carponi. Per il rosso di (b), lo stesso viaggio con la chiamata a `settle` tolta per prova, almeno su una variante: la y resta sotto il pavimento. (c) Un server dedicato che si riavvia con un telaio piazzato nei chunk dello spawn: nessuna riga WARN o ERROR della mod, perché adesso il registro può essere letto mentre il server prepara il mondo.
- [ ] **Step 6: i comandi di fine task (502 JUnit, 315 test in mondo) e il commit.**

  ```bash
  git add src docs/compat.md
  git commit -m "fix: a cella vuota si rientra dal riquadro del telaio, dal portale si arriva sul pavimento, il telaio riletto ha subito il suo aspetto"
  ```

### Task 8d: Tre difese negli script di prova

I tre rilievi minori della revisione degli strumenti, corretti prima che le corse ripartano, così le corse li usano (Decisione 24). Solo `tools/client/`: nessun jar cambia.

**Files:**
- Modify: `tools/client/measure_lib.sh`, `tools/client/arm_measure.sh`, `tools/client/client_shot.sh`, `tools/client/m3c_shots.sh`, le sette sequenze che chiamano `run_checks` (`m3d`, `m4a`, `m4b`, `m4c`, `m4d`, `m4p1`, `m4p2`), `tools/client/README.md`

- [ ] **Step 1: il verdetto conta i controlli.** `run_checks <funzione> <quanti>`: il secondo argomento è obbligatorio (senza, o non un intero positivo, un `KO` che lo dice); `finish` fallisce se i controlli valutati non sono quelli dichiarati, con `controlli valutati N, attesi M`. I numeri: 14 in `m3d`, 9 in `m4a`, 9 in `m4b`, 17 in `m4c`, 11 in `m4d`, 16 in `m4p1` (con i quattro di `course_checks`), 6 in `m4p2`; si ricontano nel codice. Un caso nuovo di `measure_lib.sh --selftest`: un errore aritmetico a metà dei controlli dà FAIL e uscita diversa da 0.
- [ ] **Step 2: la prova degli aiuti.** In `measure_lib.sh --selftest` due casi (una misura che non riesce e un riquadro vuoto; `criteria_bc` e `not_base_arm`), in `arm_measure.sh --selftest` uno (`luci` su un file vuoto). Il rosso si vede guastando una copia, un aiuto alla volta: `take_measure` che tace, `val` che dà 0 invece di −1, `box` che lascia i valori di prima, `inside` che accetta un riquadro vuoto, `verdict` senza la sua guardia, `criteria_bc` senza il mirino, `not_base_arm` sempre vero.
- [ ] **Step 3: i due log.** `m3c_shots.sh` fallisce se `server.log` manca o è vuoto. `client_shot.sh` fallisce se `check_log.py` esce con un codice diverso da 0, e in quel caso toglie il `log-check.txt` che resterebbe vuoto.
- [ ] **Step 4: sulle cartelle già fatte.** Con `*_SOLO_CONTROLLI=1`, su copie delle cartelle delle corse di `1.21.1-neoforge`, le sette sequenze danno `OK` e gli stessi numeri di righe `ok`. I comandi di fine task (senza build) e il commit.

  ```bash
  git add tools/client
  git commit -m "tools: il verdetto di una sequenza conta i controlli girati, e due log mancanti non passano piu' per puliti"
  ```

### Task 8e: Ritocchi all'arrivo, e smontare da dentro

I quattro rilievi minori di una rilettura a fondo del solo 8c, corretti prima che le corse ricomincino (Decisione 25; design §12.14; le prove in §6.2, "Dalla rilettura del codice").

**Files:**
- Modify: `frame/PortalArrival.java`, `frame/SuitTick.java`, `frame/FrameInteractions.java`, `frame/FrameEntry.java` (solo perché `FrameInteractions` usi `eyesInside`), `gametest/HeavyFrameGameTests.java`, `gametest/ExoframeGameTests.java`, `docs/compat.md`

- [ ] **Step 1: tre altezze invece di due.** In `arrivalInsideTheFloorIsLiftedOntoIt`: con un tappeto sul pavimento che tocca di lato il riquadro a carponi, chi arriva 1,95 sotto il pavimento sta un blocco sopra. Rosso oggi: non si muove. Il caso a −2,95, che con tre altezze si solleva, diventa −3,95. Poi `PortalArrival.settle` prova `ceil(y)`, `+1` e `+2`.
- [ ] **Step 2: a carponi da subito.** Nello stesso test, un blocco dove finirebbero gli occhi in piedi (4,455 sopra il pavimento): dopo il tick della mod che lo sposta, prima di quello del gioco, la posa è `SWIMMING` e `isInWall()` è falso. Rosso oggi. Poi `settle` mette la posa dopo `resetPosition()`; quella finale la sceglie il gioco in fondo allo stesso tick, e chi in piedi ci sta torna in piedi.
- [ ] **Step 3: chi non si sposta.** Nello stesso test: un cambio di dimensione visto alle coordinate del tick prima, dentro il pavimento, e uno spettatore nel pesante, dentro il pavimento, restano dove sono. Rossi oggi. Poi `SuitTick.tick` chiama `settle` solo se la posizione non è quella del tick prima, e `settle` lascia stare gli spettatori. `returnFromTheNether` fa il suo tick nel Nether in un altro punto.
- [ ] **Step 4: smontare da dentro il riquadro.** Il test in mondo `frameUnderYourFeetComesApartFromInside`, accanto a `deadCellLetsYouBackInFromInsideTheFrame`, per `STANDARD` e `HEAVY`: un pozzo largo uno; sul fondo un telaio piazzato del giocatore, con i sei pezzi e la cella; il giocatore, nello stesso punto e accovacciato, ne indossa uno uguale. Premesse: `FrameEntry.exit` rifiuta, e gli occhi stanno nel riquadro in piedi dell'altro. Poi solo clic accovacciati a mano vuota, nel punto degli occhi: il telaio sotto si smonta fino all'ultimo pezzo, torna oggetto, ed `exit` riesce; i clic si contano. Controprova: lo stesso clic di chi ha gli occhi fuori dal riquadro, su un telaio con le sole gambe e senza cella, non toglie nulla. Rosso oggi: le gambe non vengono mai via. Poi `FrameInteractions.unmount`: dove oggi finisce muto con dei pezzi ancora montati, se gli occhi del giocatore stanno nel riquadro in piedi del telaio toglie il primo pezzo rimasto.
- [ ] **Step 5: `docs/compat.md`**: ciò che diventa falso, e un limite noto: chi cade senza posto accanto nel telaio bloccato di un altro ci resta.
- [ ] **Step 6: nel client vero**, sequenze usa e getta: su `1.20.1-forge` un viaggio saltando da un portale alto 6 a uno con l'interno alto 4, con la salute letta a ogni tick, con la posa messa subito e senza; su `1.21.1-neoforge` due pesanti in un pozzo largo uno, come nello step 4.
- [ ] **Step 7: i comandi di fine task (502 JUnit, 316 test in mondo) e il commit.**

  ```bash
  git add src docs/compat.md
  git commit -m "fix: dal portale si arriva sul pavimento anche accanto a un gradino e senza danno, e un telaio si smonta tutto da dentro il suo riquadro"
  ```

### Task 9: Le quattro varianti: sequenze, server dedicati, scatti

Tutto ciò che il cloud può provare, sull'ultimo codice (design §2.6, §6.2).

**Files:**
- Create: `docs/test-in-gioco/m4p2-screenshot/<variante>-<scatto>.png`
- Modify: `tools/client/m4p1_shots.sh`, `tools/client/m4p2_shots.sh`, `tools/client/m4d_shots.sh`, `tools/client/README.md` (solo i valori e i tempi misurati sulle quattro varianti)

**Interfaces:**
- Consumes: tutte le sequenze.
- Produces: gli scatti di riferimento e i numeri che i Task 10a e 10b citano.

- [ ] **Step 1: quarantotto corse**, una alla volta, in background, circa tre ore e mezzo di macchina; un comando per variante, una variante dopo l'altra (`1.21.1-neoforge`, `1.20.1-forge`, `1.20.1-fabric`, `1.21.1-fabric`), perché le quattro insieme supererebbero il tetto di un comando in background:

  ```bash
  v=<variante>
  for s in m3a m3b m3c m3c_rules m3c2 m3d m4a m4b m4c m4d m4p1 m4p2; do
    EXO_ACCEPT_EULA=true bash "tools/client/${s}_shots.sh" "$v" "<cartella>/$v/$s" >"<cartella>/$v-$s.log" 2>&1
    echo "$v $s $?" >>"<cartella>/esiti.txt"
  done
  ```

  Expected: quarantotto righe che finiscono con 0. Le soglie delle dieci sequenze di oggi sono quelle di oggi: se una sola fallisce ci si ferma e si cerca la causa, non si sposta la soglia. Una corsa caduta per l'ambiente (il server che non parte, lo schermo virtuale) si ripete una volta, e il rapporto lo dice.
- [ ] **Step 2: i valori delle quattro varianti** accanto alle soglie di `m4p2_shots.sh` e dei due controlli nuovi di `m4d_shots.sh`; in `m4p1_shots.sh` le durate delle tre esecuzioni e l'intervallo informativo di `torso`. Nessuna soglia cambia: con `*_SOLO_CONTROLLI=1` le cartelle danno ancora `OK`.
- [ ] **Step 3: il server dedicato** sulle quattro varianti, con un file di config scritto prima della 4p-2. Una volta sola, sulla prima variante: `eula=true` in `versions/<v>/run/eula.txt`, `rm -rf versions/<v>/run/world versions/<v>/run/config/redstone_exoframes.json`, `./gradlew --console=plain :<v>:runServer` fino a `Done (`, `stop`: il file nuovo ha la sezione `heavy`; tolta la sezione con uno script, il file è quello di prima (Decisione 14). Poi su ogni variante: quel file in `versions/<v>/run/config/`, il mondo tolto, `runServer` fino a `Done (`, `stop`. Expected: nessuna riga `Config file`, il file identico (`sha256sum` prima e dopo); `python3 -I tools/check_log.py client --variant <v> versions/<v>/run/logs/latest.log` esce con 0; su Forge e NeoForge lo stesso controllo anche sull'uscita della console, perché le righe con la data gli sfuggono.
- [ ] **Step 4: gli scatti di riferimento**, da `1.20.1-forge` e `1.21.1-neoforge`, diciotto file: di `m4p2_shots.sh` `icona-pesante`, `pesante-sulla-stazione`, `anteprima-0`, `anteprima-90`, `spento-giorno`, `acceso-giorno`, `acceso-buio`; di `m4d_shots.sh` `spenta-giorno` e `accesa-giorno`, con i nomi `oggi-spenta-giorno` e `oggi-accesa-giorno`. Ognuno con `convert <sorgente>.png -strip -define png:exclude-chunks=date,time docs/test-in-gioco/m4p2-screenshot/<variante>-<scatto>.png` e il controllo dei chunk di `docs/memoria/come-si-fa.md` (nessun `tEXt`, `iTXt`, `zTXt`, `eXIf`, `tIME`). Si guardano uno per uno, ingranditi. Gli scatti di riferimento delle parti di prima non si rifanno.
- [ ] **Step 5: i comandi di fine task e il commit.**

  ```bash
  git add docs/test-in-gioco/m4p2-screenshot tools/client
  git commit -m "tools, docs: la 4p-2 sulle quattro varianti, con gli scatti di riferimento e i server dedicati"
  ```

### Task 10a: La checklist

**Files:**
- Create: `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md`

**Interfaces:**
- Produces: la checklist che `README.md` e i riporti del Task 10b citano.
- Consumes: i nomi, i testi e i numeri di tutti i task; i valori e gli scatti del Task 9; le righe che chi coordina passa nell'incarico.

- [ ] **Step 1: la checklist `m4p2-pesante-banco-e-stazione.md`**, nella forma di `m4p1-pesante-dentro-e-fuori.md` e con le regole di `docs/memoria/come-si-fa.md`, "Checklist PC": per l'assistente sul PC, che non ha seguito il lavoro e non può fare domande; passi numerati da 1 con le caselle, ciascuno con il comando, il tasto o l'etichetta e ciò che deve succedere; le scritte della mod da `en_us.json`, quelle del gioco dal suo file italiano, con l'inglese fra parentesi; la regola del log di `m4d-grafica.md`; per ogni attesa chi scrive nomina la riga di codice che la rende vera, e ogni comando e ogni vista promessa si prova prima nel client vero con una sequenza usa e getta. "Cosa non c'è ancora": la grafica vera, la telecamera più lontana. I passi, in quest'ordine (design §6.2):
  - *le ricette*, in sopravvivenza: con il primo lingotto di rame il ricettario del banco da lavoro ha Heavy Exoframe e Maintenance Station; tutte e due si fabbricano dalle materie prime; non danno nulla un'incudine scheggiata e una danneggiata, un blocco di rame esposto e uno cerato, i lingotti di rame al posto dei blocchi;
  - *l'oggetto*: nella scheda creativa subito dopo Exoframe, la sua icona accanto a quella, le due righe grigie del suggerimento sopra le quattro dei comandi;
  - *piazzarlo* con cinque blocchi liberi e con quattro (il messaggio, l'oggetto ancora in mano), accovacciati sulla stazione, e su un ripiano accanto alla testa di un pesante, dove si rifiuta;
  - *la stazione con un pesante sopra*: intero nell'anteprima mentre lo si gira, montare, smontare, riparare;
  - *smontarlo a mano da terra*, elmo compreso, anche in una caverna alta 3, dove si svuota e si raccoglie senza scavare; guardando dritto il terzo clic, dopo le due gambe, toglie la cella, e con lei le luci;
  - *il per 3 accanto al telaio di oggi*, con i numeri di design §12.5: il danno dello stesso colpo nei due telai, la fila dell'armatura piena anche con il busto rotto, il passo e la corsa a salti, quanto dura la cella; poi `heavy.protectionMultiplier` a 2,0 nella config, il gioco riavviato, e il busto e una gamba rotti: la fila cala a otto icone e mezza (17 punti), mentre con il per 3 gli stessi due la lasciano piena (25 punti); con un solo pezzo rotto resta piena anche con il per 2;
  - *la visuale*: nel pesante la stessa di un giocatore senza tuta da fermo, camminando e a cella vuota, più larga correndo; nel telaio di oggi stretta come prima, di più a cella vuota;
  - *le luci dei due telai* spente e riaccese, di giorno e di notte, vetro della visiera compreso, anche con le mod di grafica del proprietario;
  - *il portale del Nether* alto 5, andata e ritorno, con l'arrivo in un portale nuovo della misura minima (§3.3);
  - *per il proprietario*: che cosa si vede delle sue risposte 4, 7, 8 e 12 del design del pesante e 7 e 13 di M4 §9; la protezione per 2 al posto del per 3 (§12.1).

  Scritta, un verificatore la controlla passo per passo sul codice: lo lancia chi coordina, con la revisione del task.
- [ ] **Step 2: i comandi di fine task e il commit.** `git diff --stat <BASE> -- src` vuoto.

  ```bash
  git add docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md
  git commit -m "docs: la checklist del pesante al banco e alla stazione"
  ```

### Task 10b: Note, README, documenti e riporti

**Files:**
- Modify: `README.md`; le note in testa a `docs/test-in-gioco/m4a-stazione.md`, `m4a1-banco.md`, `m3b-entrare-e-uscire.md`, `m4d-grafica.md`, `m4p1-pesante-dentro-e-fuori.md`; `docs/superpowers/specs/2026-11-19-m4-stazione-design.md` (§5.1, §16, §20); `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md` (un §13)
- Modify, solo dove la rilettura trova una frase vecchia: `docs/compat.md`, `tools/README.md`, `tools/client/README.md`

**Interfaces:**
- Consumes: la checklist del Task 10a; i nomi, i testi e i numeri di tutti i task; i valori misurati del Task 9; le righe che chi coordina passa nell'incarico (minori rimandati, ruling).

- [ ] **Step 1: le note in testa alle checklist di prima**, nella forma "Con i jar della parte 4p-2 e di dopo", con i passi che cambiano (i passi non si rinumerano):
  - `m4a-stazione.md` e `m4a1-banco.md`: il passo 3, la ricetta nuova (tre lingotti di rame, quattro di ferro, un'incudine intera, un blocco di redstone) con i `/give` giusti, e la domanda 7 chiusa;
  - `m3b-entrare-e-uscire.md`: un telaio appena posato, o senza cella, ha le spie scure, e i due scatti di riferimento con il telaio senza cella lo mostrano acceso;
  - `m4d-grafica.md`: le luci si spengono senza cella o a 0 RE, e quali passi guardano un telaio in quello stato;
  - `m4p1-pesante-dentro-e-fuori.md`: la ricetta, la scheda e l'icona ci sono; l'anteprima è quella del pesante; le fasce del clic sono 2,1 e 4,2, con l'elmo in coda; il per 3, e la visuale che nel pesante non si stringe; ai passi 4 e 26 W per cinque secondi, e accovacciati una quindicina; il passo 24 corretto.

  Poi Run: `grep -ln 'heavy\|luci\|spie\|[Rr]icett\|Stazione' docs/test-in-gioco/*.md`: ogni passo trovato si legge, e cambia solo se con i jar nuovi dà un risultato diverso da quello scritto; l'elenco va nel rapporto.
- [ ] **Step 2: `README.md`.** "Stato": la parte 4p-2 fatta (fabbricarlo, piazzarlo, la stazione, il per 3, le luci), la ricetta della stazione, dieci ricette, il pesante non più "senza ricetta, fuori dalla scheda creativa e con l'icona dell'oggetto Telaio", le luci accese solo con una cella carica; "oggi 316 test"; la riga di `m4p2_shots.sh` fra le sequenze; la checklist in "Documenti". Run: `grep -c '296 test\|nove ricette\|senza ricetta' README.md` — Expected: 0; `grep -c 'm4p2_shots\|316 test\|m4p2-pesante-banco-e-stazione' README.md` — Expected: almeno 3.
- [ ] **Step 3: i documenti di `docs/` e `tools/`, riletti.** `docs/compat.md`: nessuna frase dice più nove ricette, una sola scala dell'anteprima, luci sempre accese o un `SuitView` a due componenti. `tools/README.md` e `tools/client/README.md`: i conti dei file, le sette sequenze con lo scheletro, `m4p2_shots.sh`. Nel design M4: §5.1 dice che la ricetta è entrata con la 4p-2; §16, decisione 3, che le luci sono accese solo con almeno 1 RE nella cella (design exoframe pesante §12.8); §20 che le voci di §18 su `m4d_shots.sh`, `arm_measure.sh`, `m4d-grafica.md`, "Dettagliata" e la riga lunga di `SuitDraw.java` (già a posto) sono chiuse.
- [ ] **Step 4: §13 del design del pesante**, "Riporti della 4p-2", nella forma di §11: i fatti misurati nel client vero (l'anteprima ai quattro angoli e i pixel liberi sopra l'elmo, i riquadri e le soglie, `luci` spente e accese, i tempi delle sequenze); le deviazioni dalla lettera del design, una riga ciascuna, fra cui la coppia spenta e accesa di `m4d_shots.sh` in una seconda esecuzione (Decisione 6) e l'esito dello sguardo sulle luci; le voci di §11 chiuse (lo scheletro, la ricerca dall'alto, il riquadro nel passo fuori, quello del client in movimento, il piazzare dall'oggetto); la visuale del pesante, risposta arrivata a parte in corso (Task 8b); ciò che resta: il lampo allo scambio dei torsi, `readTrusted`, i secchi su Fabric 1.20.1, i posti che una terza corporatura cambia, per M5 i livelli sopra il Rottame che a un pesante intero non danno punti (§12.1) e gli strati nuovi prima di `GlowLayer`; per la 4p-3 il colore spento da riguardare sulla maschera vera e `PREVIEW_RECT` da rimisurare; e le righe che chi coordina passa nell'incarico.
- [ ] **Step 5: i comandi di fine task e il commit.** `git diff --stat <BASE> -- src` vuoto; `git diff main -- tools/log_allowlist.txt ':(glob)**/*.mixins.json'`: solo la voce della visuale nelle due configurazioni comuni.

  ```bash
  git add README.md docs/test-in-gioco docs/compat.md docs/superpowers/specs/2026-11-19-m4-stazione-design.md \
      docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md tools/README.md tools/client/README.md
  git commit -m "docs: le note sulle checklist di prima, gli indici e i riporti della 4p-2"
  ```

## Se si divide in due unioni

Se il limite settimanale lo chiede, come nella 4p-1:

- **Il punto: dopo il Task 5b.** Il pesante si fabbrica, si piazza, la stazione lo mostra e lo ripara, si smonta da terra e vale tre volte tanto; le luci restano accese come oggi; nulla è a metà. Conti: 493 JUnit, 310 test in mondo. Non prima del per 3 (Decisione 22).
- **La prima unione** aggiunge: le dieci sequenze di oggi e `m4p1_shots.sh` sulle quattro varianti (il ciclo del Task 9 senza `m4p2`); i server dedicati (Task 9, Step 3); due scatti di riferimento, `anteprima-0` e `anteprima-90`, dalle corse del cancello su `1.20.1-forge` e `1.21.1-neoforge`, tenute in `task-1-prove/` (se non ci sono più, il cancello si rifà su quelle due); una prima checklist `m4p2-pesante-banco-e-stazione.md` senza i passi delle luci, che dice che cosa il client del cloud non ha ancora visto (il piazzare dall'oggetto, i clic da terra, l'icona: solo test in mondo); le note di `m4a-stazione.md`, `m4a1-banco.md` e `m4p1-pesante-dentro-e-fuori.md`; `README.md`, `tools/README.md`, `docs/compat.md`; un §13 con i riporti fin lì.
- **La seconda unione** (Task 6a-10b) rifà tutte le sequenze e i server, gli scatti, e completa checklist, note, indici e §13.
- **Se si toglie solo il compito delle luci** (Task 6a e 6b), gli altri stanno in piedi: i conti restano 493 e 310; in `m4p2_shots.sh` cadono `luci-giorno`, `luci-buio` e gli scatti `spento-*`; il Task 7 porta in `m4d_shots.sh` le voci di M4 §18 sulla variante, sulla mano e sulla testata, il Task 8 mette "Sofisticata" al posto di "Dettagliata" nel commento di `client_shot.sh`; le voci su `arm_measure.sh` e sulle checklist restano aperte, e il §13 lo dice; checklist e note non parlano di luci spente, e la risposta del proprietario alla domanda 13 resta da fare.

## Decisioni del piano (dove il design tace o va precisato)

1. **Il cancello gira da uno script usa e getta.** Il design mette lo scheletro comune prima della settima sequenza e il cancello prima di tutto: una forma provvisoria di `m4p2_shots.sh` sarebbe la settima copia. Passi, riquadri e misure stanno nelle sezioni comuni e il Task 8 li riprende uguali. Costo se sbagliato: fino al Task 8 il cancello non si rifà dal repository.
2. **La corporatura nella vista è del Task 1, i test in mondo della stazione del Task 4.** Il cancello non può guardare l'anteprima senza la vista e il codec. Costo: chi rivede il Task 4 trova due test verdi da subito (Decisione 21).
3. **`StationView` tiene le forme corte, `SuitView` perde quella a due argomenti.** Le forme corte di `StationView` servono a una ventina di chiamate dei test, e le due copie pericolose hanno il loro JUnit; per le luci le copie passano da più posti, e il compilatore le trova tutte. Costo: tre righe di test.
4. **La coda della fascia di mezzo è un elenco di slot in `FrameBuild`**, non un sì o no: `ClickZones` la aggiunge senza sapere che cosa contiene. Costo: nessuno, è un dato in più.
5. **Quanto in basso cercare si calcola** dalla corporatura più alta (4,95 − 4), non si scrive 0,95: una corporatura più alta non riapre il difetto. Costo: una riga di conto.
6. **La coppia spenta e accesa della tuta di oggi è una seconda esecuzione di `m4d_shots.sh`, con la vista piatta.** Il design la vuole in quella sequenza e con la stessa inquadratura, ma `m4d_shots.sh` gira con gli effetti sul campo visivo, e a 0 RE la visuale passa da 65 a 44 gradi (§12.5): nella stessa esecuzione i due scatti sarebbero inquadrati diversamente. Costo: circa un minuto e mezzo in più per corsa.
7. **Il passo `@click destro|sinistro maiuscole`.** Posare sulla stazione e smontare vogliono un clic nel mondo da accovacciati, e nessun passo di oggi lo fa; il modificatore è quello di `@clic`. Costo: una dozzina di righe, con la loro prova.
8. **`bordo` trova il `tp` dalla riga `Move` con la posizione di partenza**: i comandi del server non sono nel log del client. Costo: se il gioco arrotondasse quella posizione in un altro modo il controllo sarebbe `KO`, non `ok`.
9. **In "solo controlli" un `log-check.txt` che manca fa fallire ogni sequenza**, la regola di `m4p1_shots.sh`. Senza quel file l'esecuzione si è fermata prima di leggere i log. Costo: una cartella vecchia senza il file va rifatta.
10. **Nel compito delle luci i dati vengono un passo prima dello sguardo.** Il design dice che il compito comincia dagli scatti, ma senza la chiave `unlit` il client non sa che la tuta è spenta: prima il meno che la fa vedere (Task 6a), poi la sosta, poi tutto il resto (Task 6b). Costo se il colore non piace: una costante e quattro minuti di client.
11. **I tempi dei soffitti cambiano nel Task 5a, le gallerie si spostano nel 5b.** Così a ogni commit `m4p1_shots.sh` passa. Costo: lo stesso passo si tocca due volte.
12. **Nella C le gallerie vengono prima dei bersagli.** Il design dice la C, non il posto. Con il difetto messo apposta il client ha altri occhi e un altro riquadro, e il percorso si ferma alla prima mira da accovacciato: con le gallerie in fondo `bordo` sarebbe `KO` perché mancano le righe, non per la x. Costo: nessuno.
13. **In `m4p2_shots.sh` il pavimento di pietra viene prima di tutti gli scatti della cella**: la scatola buia lo cambierebbe a metà, e la coppia di giorno sarebbe diversa per il pavimento. Costo: nessuno.
14. **Il file di config "di prima" si ottiene togliendo `heavy` da quello scritto dai jar nuovi**, come fanno i JUnit: le altre sezioni non cambiano, quindi è quello che scriveva la 4p-1. Costo: nessuno, finché nessun altro campo cambia.
15. **L'icona si misura nel secondo posto della barra, non in mano**: in mano cambierebbero anche il braccio e il nome sopra la barra. Serve anche lo scatto con il posto vuoto, perché un'icona che non si disegna è "senza magenta e diversa". Costo: uno scatto.
16. **`bordi` confronta anche le strisce fra un angolo e l'altro**: il magenta vede solo i pezzi, e il design dice "nessun pixel della tuta". Costo: dodici misure in più.
17. **L'ordine nella scheda creativa lo guarda solo la checklist**: i server non ne costruiscono il contenuto, e nessuna sequenza apre l'inventario creativo. Costo: un ordine sbagliato si vede solo sul PC.
18. **Un telaio piazzato riletto dal disco è acceso e nudo fino al suo primo tick**, come oggi per i pezzi: il riassunto predefinito dell'entità non cambia. Costo: un tick, che nessuno vede. **Superata dal Task 8c** (design §12.14): con la distanza di simulazione più corta di quella di vista il primo tick non arriva finché un giocatore non si avvicina, e il costo era sbagliato.
19. **I Task 7, 8, 9, 10a e 10b non rifanno la build, il conto dei JUnit, `check_jars.sh` e i test in mondo**: non toccano `src/`, e in un contenitore nuovo l'uscita della build non c'è. Li rifà la verifica finale di chi coordina. Costo: un errore di build nato altrove si vedrebbe lì.
20. **Una corporatura persa in `withSelection` la prova solo il JUnit** (`buildTravelsWithTheSelectionAndTheReply`): sul client dura un tick, fino alla vista del server. Il controllo `scelta`, dopo il clic, prova la vista del server e il codec. Costo: nessuno scatto vedrebbe quel tick.
21. **Una prova che tiene fermo codice già giusto si vede rossa una volta con un difetto apposta**: il piazzare, il posare di nuovo e il passo fuori (Task 3), la vista della stazione con un pesante (Task 4). `heavyIsFittedAndRepairedAtTheStation` no, è solo una guardia: le azioni della stazione non guardano la corporatura e hanno già le loro prove. Costo: se la guardia non guardasse nulla, non si saprebbe.
22. **Il pezzo si divide dopo il Task 5b, non dopo il Task 4**: il suggerimento dice "Protects more, but walks slower and uses more energy", e fino al per 3 non sarebbe vero. Costo: la prima unione aspetta altri due task.
23. **La visuale del pesante è un task a parte, l'8b, prima delle quarantotto corse.** La risposta del proprietario è arrivata mentre girava il Task 8. Dopo le corse vorrebbe rifarle, perché cambia ciò che il client disegna. Le soglie misurate non si muovono: le esecuzioni con gli scatti del pesante hanno la vista piatta (`EXO_SHOT_PLAIN_VIEW=true`), e il telaio di oggi stringe come prima. Costo: circa un'ora in più prima delle corse.
24. **Una rilettura a fondo del codice apre due task in più, l'8c e l'8d, a corse appena cominciate** (24/12). Ha trovato un difetto importante, il giocatore chiuso nel telaio a cella vuota, e quattro minori. Si correggono i tre che cambiano il gioco, perché le corse vanno rifatte comunque; per gli altri due, il clic tenuto e la salita su Fabric 1.20.1, bastano i documenti (design §12.14). Nella stessa finestra entrano le tre difese degli script, che altrimenti si potevano toccare solo a corse finite. Costo: le tredici corse già fatte si ripetono, circa un'ora di macchina, più il tempo dei due task.
25. **Una seconda rilettura, del solo 8c, apre l'8e** (24/12). Nessun rilievo critico o importante; quattro minori, tre nel codice appena scritto dell'arrivo dal portale, il quarto un altro modo di restare chiusi, con un telaio addosso sopra un altro telaio in un pozzo largo uno, che c'era già. Si correggono ora perché dopo le corse ogni riga di `src/` le farebbe rifare. Dopo l'8e `src/` si riapre solo per un difetto critico o importante: un minore va nei riporti o nei limiti. Costo: le dodici corse di 1.21.1-neoforge, già passate sul codice dell'8c, si ripetono, circa un'ora di macchina.
