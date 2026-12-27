# La stazione, parte 4b-2 — Verniciare: piano di implementazione

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** sulle quattro varianti, sul telaio di oggi e sul pesante, alla stazione si dipinge con le tinte del gioco: una tinta cambia il colore della regione scelta di un pezzo, o di tutti, e se ne paga una per ogni regione che cambia; prima di pagare l'anteprima mostra quel colore e la riga dei costi dice quanto costa; tornare al colore del livello è gratis. Ogni giocatore ha tre preset di colori, che si salvano gratis, si applicano pagando e ci sono ancora dopo un riavvio. Un file di config della 4b-1 e uno della parte del pesante funzionano senza righe nel log. Lo provano nel cloud `m4a_shots.sh`, `m4b_shots.sh` allungato, `m4p2_shots.sh` e il server dedicato, sul PC la checklist `m4b-riparare-verniciare.md`.

**Architecture:** un piano solo, in Java puro. `core/station/PaintPlan` dice quali regioni cambiano e in che colore, quante tinte di ognuna servono e se si può; quali regioni ha un pezzo lo dice `PaintRegions`, che prende la corporatura. Lo usano il server per agire (`station/StationPaint`: un solo `updatePlaced`, poi si paga con `frame/Payment`) e la schermata per il velo, la riga dei costi e il colore in prova (`client/StationPaintRules`), con i dati che arrivano nella vista (`StationView.PaintInfo`: i sedici conti, i due costi, i tre preset, la sola lettura). I preset stanno in un file loro nella cartella dati dell'overworld, scritto con lo scrittore sicuro del registro (`RegistryFile`), dietro la cucitura `compat/PresetAccess`. Il colore in prova è una copia della `SuitView` con altri colori: il disegno della tuta non cambia. Nessun pacchetto, nessun mixin, nessun disegno nuovo.

**Tech Stack:** Java 17/21, Stonecutter 0.9.8, Architectury Loom e API 9.2.14 / 13.0.11, GameTest, JUnit 5, Python 3, bash con xdotool e ImageMagick 6 per il client vero senza schermo.

**Spec:** `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`, vincolante: §21 intero, e le sezioni che usa, corrette con lui (§5.3-§5.19, §19.3, §19.4). Dove §21 dice altro da un'altra sezione o da un rapporto, vale §21. Il design del pesante, `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`: §7 e §12.11. Sfondo, con file e righe, in `docs/superpowers/specs/ricognizioni/2026-12-25-m4b2/`: RS è `server.md`, RC `schermata.md`, RD `dati.md`, RL `colori.md`, RP `prove.md`, RV `design.md` (le decisioni V1-V48). Le righe di codice citate sono quelle di `a8d3322`: se un testo si è spostato si cerca per contenuto. Dove il design tace decide questo piano, in "Decisioni del piano", in fondo.

**Fuori da questa parte (non si toccano):** i disegni della texture e `tools/art/`, salvo la soglia del Task 1; il disegno della tuta (`SuitDraw`, `SuitRendererImpl`, `SuitBoneRules`, `GlowLayer`); i moduli (M5: il riquadro 81,113-171,131 resta riservato); le animazioni (4e); gli altri livelli; i colori nell'icona o nel suggerimento di un pezzo sciolto, un segno sulla tinta che c'è già, un velo diverso per il nero (§21.11: vogliono un sì); tastiera e narratore; il riporto di §20 su `RepairMaterial`; `docs/memoria/` e `graphify-out/`, che sono di chi coordina.

**Le domande del proprietario su questa parte** (design §21.11):

| Domanda | Valore seguito finché non risponde | Dove sta (un cambio è piccolo) |
|---|---|---|
| 1, il predefinito quando la scelta non ha pezzi: A il velo, B acceso e muto | **B** | il ramo "spento" del predefinito in `StationPaintPanel` (Task 6): la A disegna `TINTA_SPENTA` in 194,89 e 194,100 |
| 2, la casella di uno slot che il preset non tocca: A il tratteggio, B il fondo scuro | **B** | il ramo "slot assente" in `StationPresetPanel` (Task 9): la A disegna 5x8 pixel di `PRESET_VUOTO`, da (381 + 6·i, 153) della texture |
| il prezzo sul pesante | una tinta per regione, come sul telaio di oggi (12 per la tuta intera, contro 10) | `PaintRegions` e le due chiavi di config |

Se il sì alle due A arriva prima del Task 6 o del 9, il task fa la A; se arriva dopo, è un task a sé di poche righe, con gli scatti di riferimento che ne cambiano. **Risposta del 27 dicembre: 1 A, 2 B.** Il velo è il Task 9 del piano della 4e-1.

## Global Constraints

- **Tenute dai piani precedenti, invariate**: condizioni Stonecutter solo in `compat/impl/` (sottocartelle comprese), `platform/`, `compat/Ids.java`; GeckoLib nominato solo in `compat/impl/`; `core/` in Java puro, e ogni suo tipo nuovo nominato in un test; codice client e `net.minecraft.client` / `com.mojang.blaze3d` solo nei quattro package client e nei tre entrypoint client di `platform/`, anche in un commento e nei test; nessuna direttiva Stonecutter nei test. Li controlla `bash tools/check_sources.sh` → `OK sources`. Identificatori, eccezioni, messaggi delle asserzioni e log in inglese; Javadoc e commenti in italiano con apostrofi ASCII; sotto `tools/` anche i messaggi sono in italiano. Nei commenti e negli script si cita il design (per esempio "design M4 §21.3"), mai piano, task, registro, revisione o ruling. Nessun nome di terzi, di modelli o di fornitori di IA, nessun dato personale, in file, percorsi, identificatori, commenti, documenti e messaggi di commit ("il proprietario", "l'assistente sul PC"). Commit firmati come fa l'ambiente: mai `--no-verify`, mai un'identità impostata a mano.
- **Le regole stanno una volta sola**: che cosa cambia, quanto costa e se si può lo dice solo `PaintPlan`; quali regioni ha un pezzo solo `PaintRegions`; quali tinte ci sono solo `DyePalette`. Nessun altro file confronta una corporatura con uno slot, conta tinte per regione o scrive uno dei sedici colori (eccezione: `DyePaletteTest`, che li ha scritti a mano).
- **Il registro è la verità** (§5.6): un solo `updatePlaced` per clic, con il piano calcolato **prima**; solo se è riuscito si prendono le tinte, si rifà il riassunto e si suona. Si paga con `frame/Payment`: barra, inventario, seconda mano, mai il cursore. Gratis lo decide `getAbilities().instabuild`, mai `isCreative()`.
- **Il client non valuta regole con la propria config**: usa solo la vista. Ciò che un clic può fare lo dice `PaintPlan` sui dati della vista; il server ricalcola tutto.
- **La vista si confronta con `equals` a ogni tick**: nei suoi record solo liste e mappe copiate (`List.copyOf`), mai un array, mai una collezione viva.
- **`NbtKeys` cresce soltanto**: nessuna costante esistente cambia (`git diff` senza righe tolte, salvo un Javadoc). Il formato dei telai non cambia di un byte.
- **La corporatura non si perde**: la vista in prova nasce da `new SuitView(pezzi, suit.build(), suit.lit())`, mai dal costruttore con i soli pezzi, che è il telaio di oggi a luci accese.
- **`tools/log_allowlist.txt`** cambia nel solo Task 7, con le righe dei test sui file dei preset. Ogni altra riga WARN o ERROR nuova che nomina la mod fa fallire il task.
- **Il rosso si guarda.** Ogni prova nuova si vede rossa una volta: sul codice di prima, oppure con un difetto messo apposta, che il passo nomina, e poi tolto (`git diff` lo conferma). Il rapporto riporta il messaggio della prova rossa. Una soglia che non torna è un errore da capire, non un numero da spostare.
- **Test in mondo**: come nei piani di prima (classi in `gametest/`, un `@GameTestGenerator`, una riga in `RedstoneExoframes.java:106-121`, ogni test una riga `add(tests,` e un metodo `private static void nome(GameTestHelper helper)`, al più 100 tick, la modalità di gioco impostata dal test, pulizia anche se fallisce). Due scritture sullo stesso menu stanno in tick diversi. Ogni test che paga conta le tinte rimaste. I test sui file dei preset lavorano solo su una cartella temporanea, mai sul dato vivo del server.
- **Numero dei test**, uguale sulle quattro varianti. JUnit (girano dentro `build`), contati così: `for v in 1.20.1-forge 1.20.1-fabric 1.21.1-fabric 1.21.1-neoforge; do printf '%s ' "$v"; cat "versions/$v/build/test-results/test/"TEST-*.xml | grep -o '<testsuite [^>]*' | sed -E 's/.* tests="([0-9]+)".*/\1/' | paste -sd+ | bc; done`. Test in mondo: le quattro righe di `bash tools/run_gametests.sh`.

  | Dopo | oggi | Task 1 | Task 2 | Task 3 | Task 4 | Task 5 | Task 6 | Task 7 | Task 8 | Task 9 | 10-12 |
  |---|---|---|---|---|---|---|---|---|---|---|---|
  | JUnit | 516 | 516 | 554 (+38) | 560 (+6) | 560 | 571 (+11) | 571 | 584 (+13) | 584 | 588 (+4) | 588 |
  | test in mondo | 318 | 318 | 318 | 320 (+2) | 338 (+18) | 338 | 338 | 341 (+3) | 353 (+12) | 353 | 353 |

  Vale la differenza: se la BASE di un task ha un altro numero, il suo arrivo si sposta di altrettanto. Un task può aggiungere un test in più se serve a coprire un difetto trovato: lo dice nel rapporto con il conto nuovo.
- **Testi**: le chiavi e le parole di §21.8, solo in `en_us.json`; ogni chiave della schermata in `StationTexts.KEYS`. Il task che usa una chiave la aggiunge.
- **Client vero** (`tools/client/client_shot.sh`): `EXO_ACCEPT_EULA=true` vuol dire accettare l'EULA di Minecraft per il server locale di prova, con il consenso del proprietario per le esecuzioni nel cloud; in un contenitore nuovo possono mancare `xdotool`, `mesa-utils` e `libgl1-mesa-dri` (`apt-get install -y`). Valgono le regole degli scatti misurati di `tools/client/README.md`. Finestra 960×540, scala 2, `leftPos` 82 e `topPos` 19: il punto (x, y) della schermata è (2·(82 + x), 2·(19 + y)) dello scatto; il puntatore a riposo sta in (10, 10). Ogni soglia di un conteggio di pixel è la metà, arrotondata per difetto alla decina, del valore misurato su `1.21.1-neoforge`, scritta in testa allo script con il valore accanto. **Ogni controllo dice dove guarda e deve poter fallire.**
- **Un programma pesante alla volta** su questa macchina (4 core, 15 GB): una sola build di Gradle, un solo client vero o un solo server dedicato, tutti dietro il comando che dà l'incarico. I comandi lunghi vanno in background, con l'uscita in un file e sotto le due ore l'uno; chi li lancia aspetta guardando quel file, senza chiudere il turno. Si ferma solo ciò che si è avviato.
- **I documenti restano veri** nello stesso task: le righe di `docs/compat.md`, `tools/README.md`, `tools/client/README.md` e `tools/art/README.md` che descrivono il comportamento vecchio le corregge il task che lo cambia. `README.md`, `docs/arte/README.md`, i design e le checklist sono del Task 12.
- **Nessun implementatore lancia `graphify update .` né tocca `graphify-out/`**. Per il codice si usa il grafo prima di `grep` (`graphify def`, `callers`, `outline`, `tests`); nei file toccati da un task precedente può essere indietro.
- **Ogni task termina con** (comandi esatti): `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` → `BUILD SUCCESSFUL`; il conto dei JUnit della tabella; `bash tools/check_sources.sh` → `OK sources`; `bash tools/check_jars.sh` → `OK jars`; `bash tools/check_data.sh` → `OK data`; `bash tools/check_art.sh` → `OK art`; `bash tools/client/arm_measure.sh --selftest` → `OK arm_measure`; `bash tools/client/client_shot.sh --selftest` → `OK passi`; `bash tools/client/measure_lib.sh --selftest` → `OK measure_lib`; `python3 -I tools/client/suit_reference.py --selftest` → `OK suit_reference`; `bash tools/run_gametests.sh` → quattro righe `OK <variante>: N test obbligatori passati, nessun avviso fuori elenco`; commit sul ramo del pezzo. I task che non toccano `src/` (10-12, con `git diff --stat <BASE> -- src` vuoto) saltano la build, il conto dei JUnit, `check_jars.sh` e i test in mondo, e fanno il resto. Il push lo fa chi coordina.

## Review Focus

1. **Due clic svelti sulla stessa tinta, o su due tinte, con un server lontano**: il secondo parte prima che arrivi la vista del primo. Nessuna tinta si paga due volte: la stessa tinta non cambia più nulla, un'altra nello stesso tick si perde senza pagare. Task 4: `sameColourCostsNothing` ripete il pulsante al tick dopo, `paintingTakesTheWriteTurn` conta le tinte dopo il secondo clic.
2. **Tinte sparse, rinominate all'incudine, o tutte sul cursore**: ciò che la riga dice di avere è ciò che il server prende. Una tinta con un altro nome vale; quelle sul cursore no, e la riga dice "you have 0". Task 3: `viewCarriesDyesAndCosts` con una pila rinominata e una sul cursore; Task 4: `dyesArePaidHotbarInventoryOffhandNeverCursor`.
3. **Da un pezzo con il secondario a una gamba del telaio di oggi**, con Secondary scelta: si vede Primary acceso, la prova colora il primario, e parte il numero del primario; tornando all'elmo torna Secondary. Task 5: `regionFallsBackToPrimaryAndComesBack`.
4. **Il gioco in un'altra lingua, o conti a quattro cifre**: il nome della tinta è più lungo. La riga perde la fine e prende "...", non esce dalla vaschetta. Task 5: `costLinesFitTheirRow`.
5. **Un preset salvato sul pesante e applicato al telaio di oggi, o a un telaio con meno pezzi**: si paga solo ciò che cambia davvero, l'anteprima mostra prima il risultato, nessun pezzo che manca compare. Task 2: `presetOfTodaysFrameOnAHeavy` e il suo verso opposto; Task 8: `slotsWithoutAPairOrAPieceStay`; Task 9: `trialOfAPresetSkipsAbsentPieces`.

---

## Nomi, numeri e firme comuni

I percorsi Java sono relativi alla radice dei package della mod (la cartella di `RedstoneExoframes.java` sotto `src/main/java/`); i JUnit sotto `src/test/java/`, scritti qui `test/`; i test in mondo in `gametest/`. Le risorse sono sotto `src/main/resources/assets/redstone_exoframes/`.

**L'ordine.** Un task alla volta tocca un file; due task si possono fare insieme, in due cloni, solo nelle coppie dette qui, sempre con una sola cosa pesante alla volta.

| Task | Aspetta | Insieme a |
|---|---|---|
| 1 strumenti | nulla | — |
| 2 tinte, regioni, piano, chiavi di config | 1 | — |
| 3 conto delle tinte, vista | 2 | 7 |
| 4 dipingere sul server | 3 | 5, 7 |
| 5 regole pure della schermata | 3 | 4, 7 |
| 6 regioni, tavolozza, prova, costi nella schermata | 4, 5 | 7 |
| 7 file dei preset | 2 | 3, 4, 5, 6 |
| 8 salvare e applicare sul server | 4, 7 | — |
| 9 righe dei preset nella schermata | 6, 8 | — |
| 10 sequenze | 9 | — |
| 11 quattro varianti, server, scatti di riferimento | 10, e la rilettura di "Fine del pezzo", punto 1 | — |
| 12 checklist e documenti | 11 (il testo si può preparare dopo il 9) | — |

**Le firme del core** sono quelle di §21.7, tutte `public`; in più `static String DyePalette.nameKey(int dye)`, che dà `item.minecraft.<nome>_dye`. Le altre, che il design non fissa:

```java
// core/station/StationView: quattordicesimo componente "paint", dopo build
record PaintInfo(List<Integer> dyes, int dyesPerRegion, int presetDyesPerRegion, List<ColorPreset> presets, boolean presetsReadOnly)
    static final PaintInfo NONE;                         // sedici 0, costi 0, tre ColorPreset.EMPTY, falso
Map<PieceSlot, Colors> colours();                        // dei pezzi montati, dai PieceInfo
StationView withPaint(PaintInfo paint);
// frame/Payment
static int[] countBy(ServerPlayer player, ToIntFunction<ItemStack> kind, int kinds);     // un tipo fuori da [0, kinds) non conta
// station/DyeStacks (package-private)
static OptionalInt dyeOf(ItemStack stack);   static List<Integer> count(ServerPlayer player);   // sedici conti
static void take(ServerPlayer player, PaintPlan.Cost cost);   static StationView.ReplyArg nameArg(int dye);
// station/StationPaint (package-private)
static StationActions.Outcome paint(StationMenu menu, ServerPlayer player, PlacedFrame frame, PaintRegion region, int colour);
static StationActions.Outcome applyPreset(StationMenu menu, ServerPlayer player, PlacedFrame frame, int preset);   // 0-2
static StationActions.Outcome savePreset(ServerPlayer player, PlacedFrame frame, int preset);
static StationView.PaintInfo info(ServerPlayer player, ExoframesConfig.Station config);
// compat/PresetAccess, Compat.presets()
List<ColorPreset> presets(MinecraftServer server, UUID player);      // sempre tre; in sola lettura tre EMPTY
boolean readOnly(MinecraftServer server);
boolean save(MinecraftServer server, UUID player, int preset, ColorPreset colours);      // falso in sola lettura, e nulla cambia
// compat/GameTests (solo per i test in mondo)
int gameDyeColour(int dye);                              // il colore che il gioco da' alla tinta, 24 bit
Optional<List<ColorPreset>> readPresets(MinecraftServer server, Path dataFolder, UUID player);   // un secondo archivio; vuoto se in sola lettura
Refusal refusePresets(MinecraftServer server);           // finche' e' aperto i preset sono in sola lettura, senza log
// client/StationTarget (Java puro): che cosa c'e' sotto il puntatore
record StationTarget(Widget widget, int index) {         // index: il posto, la regione (0, 1), la tinta, il preset; altrimenti 0
    enum Widget { PLACE, ALL, UNMOUNT, REPAIR, REPAIR_ALL, LOCK, REGION, DYE, TIER_COLOUR, APPLY, SAVE }
    static Optional<StationTarget> at(double x, double y); }
// client/StationPaintRules (Java puro)
record Line(String key, List<StationView.ReplyArg> args, boolean missing) {}             // missing: in rosso
static PaintRegion region(StationView view, PaintRegion chosen);                         // quella che si usa davvero
static boolean regionOn(StationView view, PaintRegion region);
static PaintPlan plan(StationView view, PaintRegion chosen, StationTarget target);       // DYE, TIER_COLOUR, APPLY; per gli altri un piano vuoto
static OptionalInt button(StationView view, PaintRegion chosen, StationTarget target);   // vuoto: il clic non manda nulla
static boolean veiled(StationView view, PaintRegion chosen, int dye);
static SuitView trial(SuitView suit, StationView view, PaintPlan plan);
static List<Line> costLines(StationView view, PaintRegion chosen, StationTarget target); // nessuna o due
static Optional<Line> repairCost(StationView view, StationTarget target);                // la seconda riga di "Repair" e "Max"
static List<Line> tooltip(StationView view, PaintRegion chosen, StationTarget target);   // REGION, APPLY, SAVE
static int tierColour(StationView view, PaintRegion region);                             // il predefinito: pezzo scelto, primo montato, Rottame
```

**La vista nel buffer** (in coda, dopo la risposta; i byte di oggi restano un prefisso): sedici conti e due costi, interi variabili; un byte, bit 0-2 "il preset 1, 2, 3 non è vuoto", bit 3 la sola lettura; per ogni preset non vuoto un byte con gli slot che hanno una coppia (bit nell'ordine di `PieceSlot`) e, per ognuno, primario e secondario come `int`. Con `NONE` sono 19 byte a zero. Al più 80 + 2 + 1 + 147 = 230, e la vista più grande è di 866 byte.

**I rettangoli nuovi di `StationLayout`** (angoli come gli altri: x0, y0, x1, y1): `REGION_PRIMARY` (81, 73, 143, 85), `REGION_SECONDARY` (145, 73, 207, 85), `dye(i)` 12x10 in (81 + 14·(i mod 8), 88 + 12·(i div 8)) e `dyeZone(i)` 14x12 un pixel più fuori, `TIER_COLOUR` (193, 88, 207, 110) e `TIER_COLOUR_ZONE` (192, 87, 208, 111), `PRESETS_LABEL` (177, 140, 240, 149), `presetNumber(k)` in (177, y0 + 4), `presetStrip(k)` 74x10 in (184, y0 + 3), `presetBox(k, i)` 5x8 in (185 + 6·i, y0 + 4), `presetApply(k)` 18x16 in (261, y0), `presetSave(k)` 18x16 in (283, y0), con y0 = 150 + 18·k. Le zone delle tinte e del predefinito riempiono insieme la vaschetta 80,87-208,111 senza sovrapporsi. Per la riga dei costi `COST_X` 180, `COST_WIDTH` 126, `COST_TOP_NAME` 206, `COST_TOP_COST` 215; `TEXT_MISSING` `0xFFFF5555`; `static String fitLine(String text, int width, ToIntFunction<String> measure)`, che toglie caratteri dalla fine e mette "..." come `replyLines`.

**I colori delle prove**: lime (tinta 5, `80C71F`, pulsanti 37 e 69) sul primario, blu (11, `3C44AA`, pulsanti 43 e 75) sul secondario; `3A6EA5` è il colore che nessuna tinta fa.

### Task 1: Gli strumenti prima della tavolozza (il cancello)

Tre cose che il resto dà per fatte: lo script del server dedicato nel repository, la soglia del magenta che lascia passare le sedici tinte, e un file dei preset messo nel mondo prima dell'avvio che il gioco non tocca. Se la terza non regge, la strada (d) di RP§3.6 cade prima di averci scritto sopra i controlli.

**Files:**
- Create: `tools/nbt.py` (il lettore e lo scrittore NBT che oggi stanno in `telai.py`); `tools/server/server.sh`, `quattro.sh`, `telai.py`, `config_vecchia.py`, `config-4b1.json`, `config-4p3.json`, `prova.sh`, `server_finto.py`; `tools/client/preset_file.py`
- Modify: `tools/client/client_shot.sh` (l'opzione `EXO_SHOT_PRESET_FILE`); `tools/client/arm_measure.sh:137` con il commento :51-54 e il selftest; `tools/art/gui.py:58-61`; `test/client/SpriteSheet.java:151-157`, `test/client/StationLayoutTest.java:869-875`, `test/client/HudModelTest.java:238-244`; `tools/README.md`, `tools/client/README.md` (:334, l'opzione nuova accanto a `EXO_SHOT_CLIENT_PREFS`)

**Interfaces:**
- Consumes: la cartella degli script del server e quella delle corse archiviate, che dà l'incarico.
- Produces: `bash tools/server/server.sh <variante> [riletti]` e `bash tools/server/quattro.sh <cartella delle prove> [variante...]`, con `EXO_SERVER_ROOT`, `EXO_SERVER_PROVE`, `EXO_SERVER_PASSO`, `EXO_SERVER_ATTESA_*` al posto di `T9_*`; `bash tools/server/prova.sh <cartella che non esiste>` → `OK server.sh: ...`; `EXO_SHOT_PRESET_FILE=<file>`: lo script lo copia in `world/data/redstone_exoframes_presets.dat` dopo aver tolto il mondo, e dopo `save-all flush` riporta quel file fra gli scatti con lo stesso nome; `python3 -I tools/client/preset_file.py write <file> <variante> <giocatore> <preset>:<primario>/<secondario>...` (`-` = colore del livello, gli stessi due colori sui sei slot) e `read <file> <giocatore>` → tre righe, `1 helmet=80C71F/- torso=80C71F/- ...` o `1 empty`.

- [ ] **Step 1: Lo script del server.** I file dell'incarico entrano con i nomi qui sopra; i commenti dicono che cosa si prova e citano il design (§21.9 qui, §12 del pesante), senza "Task", "passo del piano", date di esecuzione né `4p`; `telai.py` e `preset_file.py` prendono `tools/nbt.py` con `sys.path.insert(0, …)`, come `tools/art/heavy.py`. Una cosa sola cambia: `telai.py` dà due colori a tre pezzi del telaio di oggi e uno solo a una gamba del pesante (`color_primary`, `color_secondary`, interi scritti per esteso), e il resoconto li nomina; il confronto del record intero, che c'è già, li ritrova dopo un riavvio.
  Run: `bash tools/server/prova.sh <cartella>` — Expected: `OK server.sh: ...`, gli stessi casi di prima.
- [ ] **Step 2: Contro il gioco**, su `1.21.1-neoforge`: `bash tools/server/quattro.sh <cartella> 1.21.1-neoforge` — Expected: `esce 0`, quattro avvii, `OK 1.21.1-neoforge: ...`.
- [ ] **Step 3: Commit** `tools: lo script del server dedicato nel repository, con le sue prove`.
- [ ] **Step 4: La soglia del magenta, prima il rosso.** Nel selftest di `arm_measure.sh`: tre riquadri `C74EBD`, `8932B8` e `B02E26` non sono magenta, `FF00FF` e `400040` sì. Run: `bash tools/client/arm_measure.sh --selftest` — Expected: KO sui primi due con 0,45.
- [ ] **Step 5: 0,30** in `arm_measure.sh`, nel suo commento (che dice perché: le sedici tinte del gioco ne restano fuori, e il viola, la più vicina, non scende sotto 0,349 nemmeno sulla tuta dipinta; ciò che il commento elenca come magenta si ricontrolla: il nome di un oggetto epico, `FF55FF`, a 0,30 non lo è più), in `gui.py` e in `SpriteSheet.magenta`; `StationLayoutTest` e `HudModelTest` chiamano quella. La regola della lampada non si tocca. Expected: il selftest `OK arm_measure`, `check_art.sh` `OK art`, la build verde. Poi `M4D_SOLO_CONTROLLI=1`, `M4P1_…`, `M4P2_…`, `M4P3_…` sulle sedici cartelle archiviate dell'incarico (su copie) — Expected: sedici `OK`.
- [ ] **Step 6: Commit** `tools, client: la soglia del magenta a 0,30, che lascia fuori le sedici tinte del gioco`.
- [ ] **Step 7: Il file dei preset in una corsa vera.** `preset_file.py` con la forma di §21.5, punto 5 (`schema` 1, `DataVersion` 3465 o 3955, chiave l'UUID fuori linea del giocatore: MD5 di `OfflinePlayer:<nome>`, versione 3); `EXO_SHOT_PRESET_FILE` con le stesse guardie di `EXO_SHOT_CLIENT_PREFS` (percorso reso assoluto, file che manca, file che è la copia stessa fra gli scatti), e la copia fra i file che lo script toglie prima di cominciare. Run, su `1.21.1-neoforge` e `1.20.1-forge`: `write` con `3:3C44AA/-`, `client_shot.sh` senza passi, `read` del file riportato — Expected: il file è identico byte per byte a quello preparato (nessuno lo legge ancora), e `read` dà `3 helmet=3C44AA/- ...` e due `empty`. Se il gioco lo toglie o ferma l'avvio, il task si ferma qui e lo dice.
- [ ] **Step 8: README e commit** `tools: un file dei preset nel mondo della prova, e la sua lettura`. Fine task: `tools/README.md` ha una riga per `tools/server/`; i comandi di fine task.

### Task 2: Le tinte, le regioni, il piano e le due chiavi

Tutto Java puro: nulla nel gioco lo usa ancora.

**Files:**
- Create: `core/station/DyePalette.java`, `PaintRegion.java`, `PaintRegions.java`, `Colors.java`, `ColorPreset.java`, `PaintPlan.java`; `test/core/station/DyePaletteTest.java`, `PaintRegionsTest.java`, `ColorsTest.java`, `ColorPresetTest.java`, `PaintPlanTest.java`
- Modify: `core/config/ExoframesConfig.java` (`Station`, dopo `repairUnitFraction`), `core/config/ConfigValidation.java` (`MAX_DYES_PER_REGION` = 64 e le due righe di RD§1.3); `test/core/config/ExoframesConfigTest.java`, `test/configfile/ConfigFileTest.java`, `test/art/GlowMaskTest.java`, `test/compat/impl/FrameStateCodecTest.java`, `test/compat/impl/PieceTagsTest.java`; `tools/server/config_vecchia.py` e le sue prove; `docs/compat.md` (se elenca le chiavi)

**Interfaces:**
- Consumes: `Appearance`, `FrameBuild`, `PieceSlot`, `FrameState`, `StationView.SELECT_CELL` e `SELECT_ALL`.
- Produces: i sei tipi con le firme di §21.7 e `DyePalette.nameKey`; `config.station.paintDyesPerRegion` e `presetDyesPerRegion`.

Il piano, passo per passo: gli slot da guardare (il pezzo scelto; con "All" i montati nell'ordine di `PieceSlot`; per un preset quelli con una coppia e un pezzo), poi in ognuno le regioni (quella data; per un preset tutte e due), saltando quelle che `PaintRegions` nega e quelle che hanno già quel colore. Un colore che cambia entra in `after`; se non è `UNPAINTED` è una tinta di `byRgb`, che aggiunge `dyesPerRegion` al suo conto, oppure mette `notADye`, anche con il costo a 0. `costs` ha solo le voci sopra zero.

- [ ] **Step 1: I test che falliscono**: `DyePaletteTest` (3), `PaintRegionsTest` (2), `ColorsTest` (2), `ColorPresetTest` (5), `PaintPlanTest` (18), con le attese di RP§2.1. Precisazioni: `tableOfEveryBuildSlotAndRegion` vuole falso solo per il secondario delle gambe di `STANDARD`; `ruleMatchesTheGeneratedGeometry` conta i cubi delle ossa `_p1` e `_p2` nei due file con l'aiuto di `test/art/HeavyGeometryTest.java:652`, reso visibile al package dei test; `sixteenDyesInGameOrder` ha i sedici numeri di §5.9 scritti a mano, e i sedici `nameKey`; `presetOfTodaysFrameOnAHeavy` prova anche il verso opposto: dal pesante a oggi il secondario delle gambe non cambia, non costa e non è in `after`.
- [ ] **Step 2: La config**: i cinque test di RP§2.1, "Config", ciascun limite provato su **ognuna** delle due chiavi, con i messaggi esatti di §21.6; si allargano :151, :171 e :210 di `ConfigFileTest`. `config_vecchia.py` toglie anche le due chiavi: file nuovo meno loro = `config-4p3.json`, quello meno `heavy` = `config-4b1.json`, byte per byte; `bash tools/server/prova.sh <cartella>` → `OK server.sh`.
- [ ] **Step 3: Le guardie di oggi**, che nascono verdi e si guardano rosse con un difetto messo apposta: `FrameStateCodecTest.paintedRecordWithLiteralKeys` e `PieceTagsTest.literalColourKeys` (rosse con `color_primary` cambiato in `NbtKeys`), `GlowMaskTest.noLitTexelOnPaintedZonesOfTodaysFrame` (rossa con un texel acceso spostato su un osso `_p1`).
- [ ] **Step 4: Rossi.** Run: `./gradlew --console=plain :1.21.1-neoforge:test` — Expected: la compilazione si ferma su `DyePalette`.
- [ ] **Step 5: I tipi e le due chiavi.** Run: lo stesso — Expected: `BUILD SUCCESSFUL`, 554 test.
- [ ] **Step 6: Fine task e commit** `core: le sedici tinte, le due regioni per corporatura, il piano della vernice e le sue due chiavi`.

### Task 3: Il conto delle tinte e i dati della vernice nella vista

**Files:**
- Create: `station/DyeStacks.java` (per ora `dyeOf` e `count`), `station/StationPaint.java` (per ora solo `info`), `gametest/PaintGameTests.java`
- Modify: `core/station/StationView.java` (con il Javadoc :36-40), `station/StationViewCodec.java` (con il Javadoc :18-24: il numero nuovo e il formato in coda), `station/StationMenu.java` (`viewFor`, una riga), `frame/Payment.java`, `compat/GameTests.java` e `compat/impl/GameTestsImpl.java` (il colore del gioco di una tinta), `RedstoneExoframes.java`, `gametest/GameTestKit.java`, `gametest/StationMenuGameTests.java`; `test/core/station/StationViewTest.java`, `test/station/StationViewCodecTest.java`; `docs/compat.md:276-280` (la vista e i suoi byte), :83-90 (i metodi di `GameTests`)

**Interfaces:**
- Consumes: Task 2.
- Produces: `PaintInfo`, `colours()`, `withPaint`; `Payment.countBy`; `DyeStacks`; `StationPaint.info`, con tre preset vuoti e scrivibili fino al Task 8; `GameTests.gameDyeColour`; in `GameTestKit` gli aiuti di RP§2.5 (il conto con la seconda mano, `assertColours`, il numero del pulsante, quelli privati di `RepairGameTests` che servono).

- [ ] **Step 1: I JUnit che falliscono**: i sei di RP§2.1, "Vista e codec", e i sette che si allargano. I byte attesi si scrivono a mano dal formato qui sopra, non dall'uscita del codec: `TODAYS_FULL_VIEW` e la vista nuda più 19 zeri; `largestViewStaysWithinItsBudget` vuole 866. Tre aiuti di oggi danno per ultimo il byte della risposta o fanno la vista con 13 argomenti: `withBuild` (:93) copia anche `paint`; in `replyTextsShareOneCapForWriterAndReader` (:285) la risposta falsa si scrive dopo i primi byte della vista, tolti quello della risposta e i 19 della vernice, o la lettura non lancia più; in mondo, `StationMenuGameTests.openingCarriesTheFrameView` (:648) aspetta i costi 1 e 1.
- [ ] **Step 2: La vista e il codec.** Il costruttore a 13 argomenti mette `NONE`; `withSelection` e `withReply` copiano `paint`; `PaintInfo` rifiuta un numero di conti diverso da 16, di preset diverso da 3, un conto o un costo negativo. Run: `./gradlew --console=plain :1.21.1-neoforge:test` — Expected: 560 test.
- [ ] **Step 3: I due test in mondo che falliscono.** `gameDyesMatchThePalette` come in RP§2.2. `viewCarriesDyesAndCosts`: 3 lime nella barra, 2 lime rinominate nell'inventario, 1 blu nella seconda mano, 4 lime sul cursore → conti 5 e 1, costi 1 e 1, tre preset vuoti; cinque tick fermi e `viewsSent` non cresce; una lime tolta e la vista dopo dice 4.
- [ ] **Step 4: Il conto.** `countBy` in un giro solo su `payable`; `dyeOf` con `instanceof DyeItem` e `getDyeColor().getId()`, vuoto oltre 15; `viewFor` aggiunge `.withPaint(StationPaint.info(player, config.station))`. Run: `bash tools/run_gametests.sh 1.21.1-neoforge` — Expected: 320.
- [ ] **Step 5: Fine task e commit** `station: la vista porta le tinte del giocatore, i due costi e i tre preset`.

### Task 4: Dipingere sul server

**Files:**
- Modify: `station/StationPaint.java` (`paint` e il metodo comune `carryOut(menu, player, frame, plan)`), `station/DyeStacks.java` (`take`, `nameArg`), `station/StationActions.java` (quattro casi; `handled` tiene fuori solo i preset; Javadoc :42, :57, :71-72), `core/station/StationAction.java` (Javadoc :34-35), `frame/FrameSounds.java` (`PAINT`, `DYE_USE`, `PLAYERS`, e la tabella del Javadoc), `station/StationTexts.java` e `lang/en_us.json` (`message…station.missing` diventa "You need: %s × %s"), `gametest/PaintGameTests.java`, `docs/compat.md:276-280`

**Interfaces:**
- Consumes: `PaintPlan`, `DyeStacks`, `Payment`, `Colors.over`, `FrameState.appearance` e `setAppearance`, `FramePlacement.refreshView`.
- Produces: i pulsanti 32-48 e 64-80; `FrameSounds.Sound.PAINT`; `carryOut`, che il Task 8 riusa.

- [ ] **Step 1: I diciotto test che falliscono**, gli altri di RP§2.2 con le loro attese. In più: `sameColourCostsNothing` ripete il pulsante anche al tick dopo un `DONE`, e il conto non cala una seconda volta; `allIsAllOrNothing` vuole la risposta `missing` con gli argomenti `plain("6")` e `translatable("item.minecraft.lime_dye")`; `paintingTakesTheWriteTurn` conta le tinte dopo il secondo pulsante.
- [ ] **Step 2: Rossi.** Run: `bash tools/run_gametests.sh 1.21.1-neoforge` — Expected: `FAIL`, i diciotto con `IGNORED` al posto dell'esito.
- [ ] **Step 3: `carryOut`** nell'ordine di §21.3, punto 7. Dentro `updatePlaced` solo `setAppearance(slot, colori.over(appearance(slot)))` per gli slot di `after`; le tinte si prendono dopo, voce per voce. `FAILED` lo scrive già `press`.
- [ ] **Step 4: Verdi.** Run: lo stesso — Expected: `OK 1.21.1-neoforge: 338 test obbligatori passati, nessun avviso fuori elenco`.
- [ ] **Step 5: Fine task e commit** `station: dipingere alla stazione, pagando una tinta per ogni regione che cambia`.

### Task 5: Le regole pure della schermata

Nessun disegno: ciò che la schermata deve sapere, provato senza il gioco.

**Files:**
- Create: `client/StationTarget.java`, `client/StationPaintRules.java`; `test/client/StationTargetTest.java`, `test/client/StationPaintRulesTest.java`
- Modify: `client/StationLayout.java` (i rettangoli e le costanti qui sopra; `colour(…)` :431 visibile al package; Javadoc di `ALL_COLOURS`: i colori delle tinte vengono da `DyePalette`), `station/StationTexts.java` e `lang/en_us.json` (le chiavi che le righe nominano: `primary`, `secondary`, `no_secondary`, `tier_colour`, `cost_have`, `no_cost`, `no_change`), `test/client/StationLayoutTest.java`

**Interfaces:**
- Consumes: Task 2 e 3; `RepairRule`, `StationLayout.repairPlan` e `repairAllPlan`.
- Produces: `StationTarget` (senza `APPLY` e `SAVE`) e `StationPaintRules` con le firme di sopra. `StationTarget.at` comprende i widget di oggi, nell'ordine di `StationScreen.widgetAt`; le righe dei preset (`APPLY`, `SAVE`) le aggiunge il Task 9, con `costLines`, `button` e `tooltip` di quei due.

Le righe del costo, nell'ordine: piano senza cambi, `no_change`; nessuna voce di costo, `no_cost` ("Free"); in creativa, `free`; altrimenti `cost_have` con il totale e il conto, in rosso se il conto è minore. `repairCost`: vuoto se la scelta non ha nulla da riparare; in creativa `free`; altrimenti `cost_have` con le unità del piano, almeno 1, in rosso a conto 0. Con la cella, uno slot vuoto o "All" senza pezzi una tinta e il predefinito non hanno righe, nemmeno in creativa; un preset sì, perché non guarda la scelta (Task 9).

- [ ] **Step 1: I test che falliscono** (11):
  - `StationTargetTest`: `dyesAreFoundUnderThePointer` (le sedici zone 14x12 e il predefinito riempiono 80,87-208,111 senza buchi e senza sovrapporsi; un pixel fuori, nulla), `todaysWidgetsAreFoundWhereTheyWere` (il centro e i quattro angoli di ogni widget di oggi).
  - `StationPaintRulesTest`: `paintClicksFollowTheTable` (32 + i, 64 + i, 48, 80), `offPaintWidgetsSendNothing` (cella, slot vuoto, "All" senza pezzi, anche in creativa, e lì `tierColour` è del Rottame; tinta velata; colore che c'è già), `regionFallsBackToPrimaryAndComesBack` (Secondary scelta: gamba di oggi → si usa Primary e parte 32 + i, elmo → di nuovo Secondary; gamba del pesante → Secondary), `dyeIsLitWhenTheCountCoversTheWholeClick`, `trialColoursKeepBuildAndLights`, `trialColoursTouchOnlyWhatThePlanChanges` (RP§2.1), `costLinesFollowTheTable` (ogni riga di §21.4, punto 8, che non è di un preset), `costLinesFitTheirRow`.
  - `StationLayoutTest.noDyeIsMagentaForTheChecks`: i sedici colori con `SpriteSheet.magenta`.
  - `costLinesFitTheirRow` misura con gli avanzamenti del font del gioco, scritti nel test per i caratteri ASCII che servono e controllati su tre larghezze note ("Max: 3" 29, "Max: 24" 35, "Max: 999+" 47 pixel visibili): ogni riga inglese con il nome più lungo ("Light Gray Dye", "Light Blue Dye") e i conti 384 e 2368 sta in 126; una riga più lunga esce da `fitLine` con "..." e ci sta.
- [ ] **Step 2: Rossi, poi le due classi.** Run: `./gradlew --console=plain :1.21.1-neoforge:test` — Expected: prima la compilazione si ferma su `StationTarget`, poi `BUILD SUCCESSFUL`, 571 test.
- [ ] **Step 3: Fine task e commit** `client: le regole della vernice nella schermata della stazione, senza il gioco`.

### Task 6: Regioni, tavolozza, predefinito, colore in prova e costi nella schermata

**Files:**
- Create: `client/StationPaintPanel.java`
- Modify: `client/StationScreen.java` (`StationTarget` al posto di `Widget`; la regione scelta; la prova; la riga dei costi; Javadoc della classe), `client/StationRepairPanel.java` (`amount` al posto del testo di :193-195, il nome del materiale per la riga dei costi), `station/StationTexts.java`, `lang/en_us.json` (le voci di §21.8 che cambiano: `repair_all`, `cost`, `missing`, `holds_armor`; nuove `amount` e `tooltip…station.what`), `content/StationItem.java:18-23` e `:29` (tre righe), i Javadoc di `StationTexts.java:48` e `:54`, `test/client/StationLayoutTest.java` (`table()`, `RESERVED_4B` con i soli moduli e le righe dei preset, i punti a 960×540 di RP§3.2), `test/client/GuiMapTest.java` (`tavolozza` e `predefinito` passano in `matched()`), `docs/compat.md:262`, `tools/client/README.md` (la schermata)

**Interfaces:**
- Consumes: Task 4 e 5.
- Produces: `StationPaintPanel(Font font)` con `void draw(GuiGraphics graphics, int left, int top, StationView view, PaintRegion chosen, StationTarget pressed, StationTarget hover)` e `List<Component> tooltip(StationView view, PaintRegion chosen, StationTarget hover)` (`pressed` e `hover` null se non c'è nulla); in `StationScreen` il campo `chosenRegion`, che `init()` non tocca, e `drawCostRow`.

- [ ] **Step 1: I test che cambiano, rossi**: `table()`, i punti a 960×540, `RESERVED_4B`, `GuiMapTest`. Run: `./gradlew --console=plain :1.21.1-neoforge:test --tests '*StationLayoutTest' --tests '*GuiMapTest'` — Expected: rossi finché i rettangoli non entrano nelle tabelle.
- [ ] **Step 2: `StationScreen` con `StationTarget`**, senza altro: `widgetAt` se ne va, `leftPressed` è uno `StationTarget`, `act` usa l'indice. La schermata è quella di prima.
- [ ] **Step 3: Il pannello.** L'ordine del disegno di §21.4 e RC§2.2: `fill` con `0xFF000000 | rgb` del riquadro intero, `TINTA`, il velo, l'anello; predefinito: i due colori, `PREDEFINITO`, l'anello. Le regioni con `REGIONE_PREMUTO` per quella che si usa e `REGIONE_SPENTO` per quella che non si può usare. Un clic su una regione accesa cambia solo `chosenRegion`.
- [ ] **Step 4: La prova e i costi.** Il bersaglio sotto il mouse si calcola una volta per fotogramma, ed è null mentre si gira la tuta. `drawPreview` riceve `StationPaintRules.trial(...)` con un piano che cambia qualcosa, altrimenti `suit`. In `renderLabels`, se `replyClock.showing()` la risposta, altrimenti le due righe (il mouse meno `leftPos` e `topPos`); per "Repair" e "Max" la prima riga è il nome del materiale. Prova e righe ci sono anche con un oggetto sul cursore; i suggerimenti no.
- [ ] **Step 5: Nel client vero**, `1.21.1-neoforge` e `1.20.1-forge`: `bash tools/client/m4a_shots.sh <variante> <cartella>` — Expected: `OK <variante>`, i controlli di prima (è la prova che la soglia del Task 1 basta). Poi una corsa di `client_shot.sh` con i passi 12-15 di RP§3.4 su un telaio con i sei pezzi interi — da guardare, con quattro scatti nel rapporto: la tuta in prova con il puntatore sulla lime e la riga "Lime Dye / Cost: 1, you have 6", il clic che dipinge, il velo a zero tinte. Il comando intero, con i suoi passi, sta nel rapporto: il Task 9 lo allunga e il Task 10 lo riprende nella sequenza.
- [ ] **Step 6: Il rosso della prova**: `trial` che usa `new SuitView(pezzi)` → `trialColoursKeepBuildAndLights` rosso; rimesso.
- [ ] **Step 7: Fine task e commit** `client: regioni, tavolozza e colore in prova nella schermata della stazione, con i costi`.

### Task 7: Il file dei preset

**Files:**
- Create: `compat/PresetAccess.java`, `compat/impl/PresetAccessImpl.java`, `compat/impl/PresetSavedData.java`, `compat/impl/PresetTags.java`, `gametest/PresetGameTests.java` (per ora i tre test sui file), `test/compat/impl/PresetSavedDataTest.java`
- Modify: `compat/Compat.java` (`presets()`), `NbtKeys` (`players`, `p1`-`p3`; Javadoc di `SCHEMA`), `compat/impl/RegistryFile.java` (`Recovery` dice anche se la copia precedente si legge; Javadoc della classe e di `Kind`: non è più solo del registro, e con `UNREADABLE` decide chi chiama), `compat/GameTests.java` e `compat/impl/GameTestsImpl.java` (`readPresets`, gemello di `readRegistry`, attesa del lavoratore di I/O di NeoForge compresa; per salvare e per la cartella bastano `saveRegistry`, che scrive tutto l'archivio dell'overworld, e `registryFolder`: il loro Javadoc lo dice), `RedstoneExoframes.java`, `tools/log_allowlist.txt`; `docs/compat.md` (:14 dieci interfacce, :83-90, la tabella del file accanto a :382-420, il paragrafo gemello di :439-448)

**Interfaces:**
- Consumes: `ColorPreset`, `Colors`; `PieceTags.readAppearance` e `writeAppearance`; `RegistryFile`; `SchemaIds`.
- Produces: `Compat.presets()` con la firma di sopra; il file di §21.5, punto 5.

`PresetSavedData` copia la forma di `FrameStateSavedData` (`get`, `afterUnreadFile`, `readItself`, `isDirty` falso in sola lettura, `save` con `RegistryFile.write`), con queste differenze: niente "strutturale"; `load` non lancia mai; ogni salvataggio che cambia qualcosa segna il dato da salvare; un dato senza `schema` né `players`, o con un `players` che non è un compound, vale come un file che non si legge anche se il gioco l'ha letto (§21.5, punto 8), mentre `schema` senza `players` è un file senza preset. **Che cosa si usa quando il file non si legge** lo decide una funzione pura del package, `PresetSavedData.start(RegistryFile.Recovery)`, sui cinque casi della tabella di §21.5, punto 7: copia, vuoto e scrivibile, sola lettura. Ciò che viene dalla copia e ciò che riparte da vuoto nasce da salvare.

- [ ] **Step 1: I tredici JUnit che falliscono**, di RP§2.1, "Il dato dei preset". `bothDamagedFollowsTheDecision` prova i cinque casi con una `Recovery` scritta a mano, e due casi veri su una cartella temporanea: tutti e due i file rovinati (vuoto, scrivibile, da salvare, il file messo da parte con lo stesso contenuto) e un file che non si riesce a mettere da parte perché il nome, di 240 caratteri, con il suffisso non ci sta più (sola lettura, nulla scritto; togliere i permessi alla cartella non basta, da root). `emptyWorldIsWritable` prova anche il dato senza `schema` né `players` con la copia buona accanto: vale la copia. `entryWithoutAnUuidIsWrittenBackVerbatim` prova anche un valore che non è un compound: resta identico, finché quel giocatore non salva un preset suo. `literalTagIsReadAndWrittenBackTheSame` ha tutte le chiavi scritte per esteso, `schema` compreso.
- [ ] **Step 2: Il dato, i tag, la cucitura.** Run: `./gradlew --console=plain :1.21.1-neoforge:test :1.20.1-forge:test` — Expected: rossi, poi 584 test.
- [ ] **Step 3: I tre test in mondo**, su una cartella temporanea `exoframes-preset-test<numero>`: `presetsAreReadBack` (salva per un giocatore finto con `Compat.presets()`, `saveRegistry`, il file copiato nella cartella temporanea, `readPresets`: gli stessi tre, un altro giocatore nessuno), `newerPresetSchemaIsReadOnly` (`schema` 2: `readPresets` vuoto, un ERROR, il file identico byte per byte; che salvare dia falso lo prova il JUnit), `damagedPresetFileFollowsTheDecision` (file rovinato con la copia buona, poi con la copia rovinata; dopo il secondo un salvataggio riesce e si rilegge). Le righe del log di RP§2.4 in `tools/log_allowlist.txt`, ognuna con il suo conteggio e il nome del test, in questo stesso commit: con `=N` una riga che nessun test provoca è rossa.
  Run: `bash tools/run_gametests.sh` — Expected: 341 sulle quattro varianti; con una riga dell'elenco tolta, `FAIL` con quella riga.
- [ ] **Step 4: Fine task e commit** `compat: tre preset di colori per giocatore, in un file loro`.

### Task 8: Salvare e applicare sul server

**Files:**
- Modify: `station/StationPaint.java` (`applyPreset`, `savePreset`, `info` con i preset veri), `station/StationActions.java` (due casi; `handled` se ne va), `core/station/StationAction.java` (Javadoc :121-127), `frame/FrameSounds.java` (`PRESET_SAVED`, `BOOK_PAGE_TURN`, `PLAYERS`), `station/StationTexts.java` e `lang/en_us.json` (`message…station.not_a_dye`), `compat/GameTests.java` e `compat/impl/GameTestsImpl.java` (`refusePresets(server)`, sul modello di `refusePlacedUpdates`: finché è aperto il dato è in sola lettura, senza log), `gametest/PresetGameTests.java`; `docs/compat.md:276-280`

**Interfaces:**
- Consumes: `carryOut` del Task 4, `Compat.presets()`, `PaintPlan.preset` e `mounted`.
- Produces: i pulsanti 96-98 e 100-102; la vista con i preset del giocatore.

- [ ] **Step 1: I dodici test che falliscono**: gli altri undici di RP§2.3, più `readOnlyPresetsAreClosed`: con `refusePresets` aperto e chiuso nello stesso corpo, senza aspettare un tick, `StationPaint.info` ha il segno e tre preset vuoti, i pulsanti 96 e 100 danno `REFUSED` e le tinte restano; dopo, il preset di prima c'è ancora. `slotsWithoutAPairOrAPieceStay` prova anche un preset del pesante applicato al telaio di oggi: il secondario delle gambe non si paga e nel registro resta com'era.
  Run: `bash tools/run_gametests.sh 1.21.1-neoforge` — Expected: `FAIL`, i dodici con `IGNORED`.
- [ ] **Step 2: Le due azioni.** `savePreset` prende `PaintPlan.mounted(stato)` e chiama `Compat.presets().save`; senza pezzi, o se quella dà falso, `REFUSED`. `applyPreset` è `carryOut` con `presetDyesPerRegion`. In `press` i casi del `switch` sono tutti, senza `default`.
- [ ] **Step 3: Verdi.** Run: lo stesso — Expected: 353.
- [ ] **Step 4: Fine task e commit** `station: salvare e applicare i preset di colori`.

### Task 9: Le tre righe dei preset nella schermata

**Files:**
- Create: `client/StationPresetPanel.java`
- Modify: `client/StationTarget.java` e `client/StationPaintRules.java` (`APPLY`, `SAVE`), `client/StationScreen.java`, `station/StationTexts.java`, `lang/en_us.json` (`dyes`, `dyes_lack`, `preset`, `presets`, `preset_empty`, `preset_apply`, `preset_none`, `preset_save`, `preset_replaces`, `nothing_to_save`, `presets_read_only`), `test/client/StationTargetTest.java`, `StationPaintRulesTest.java`, `StationLayoutTest.java` (`RESERVED_4B`: i soli moduli), `GuiMapTest.java` (`BACKGROUND_ONLY` vuoto); `docs/compat.md:262`

**Interfaces:**
- Consumes: Task 6 e 8.
- Produces: `StationPresetPanel(Font font)` con gli stessi due metodi di `StationPaintPanel`.

- [ ] **Step 1: I quattro test che falliscono**: `presetRowsAreFoundUnderThePointer` (tre righe, i due pulsanti, nulla sulla striscia), `presetClicksFollowTheTable` (96 + k, 100 + k; vuoto in ogni caso spento della tabella di §21.4, punto 6), `trialOfAPresetSkipsAbsentPieces`, `presetLinesAndTooltipsFollowTheTable` (ogni riga delle due tabelle, punti 6 e 8, che riguarda un preset; la prima che fa al caso vince; con 12 tinte diverse le righe sono 13; un preset che porta solo a colori del livello dice "Free"; con la cella scelta "applica" ha la sua prova, il suo costo e il suo numero; un telaio senza pezzi, che si apre con l'elmo vuoto scelto, dice "Nothing to change" e "No pieces to save").
- [ ] **Step 2: Le regole e il pannello.** Le caselle: prima `PRESET_COLORI`, poi i `fill`; "colore del livello" con il colore del pezzo montato in quello slot, o del Rottame. Il numero, "empty" e l'etichetta senza ombra, come i testi della schermata. Run: `./gradlew --console=plain :1.21.1-neoforge:test` — Expected: rossi, poi 588.
- [ ] **Step 3: Nel client vero**, su `1.21.1-neoforge` e `1.20.1-forge`: la corsa del Task 6 allungata con i passi 16-19 di RP§3.4 — da guardare, con quattro scatti: il preset salvato, il predefinito, la prova del preset, il preset applicato. Il comando intero sta nel rapporto.
- [ ] **Step 4: Fine task e commit** `client: tre preset di colori nella schermata della stazione`.

### Task 10: Le sequenze

**Files:**
- Modify: `tools/client/m4b_shots.sh` (passi 2 bis e 11-22, dieci controlli, i testi in testa), `tools/client/m4a_shots.sh` (la misura lime, i testi), `tools/client/m4p2_shots.sh` (`prova-pesante`), `tools/client/README.md` (:163-197, :273-284, :366-377, :385, :393)

**Interfaces:**
- Consumes: la schermata intera; `EXO_SHOT_PRESET_FILE` e `preset_file.py` del Task 1; gli aiuti di `measure_lib.sh`.
- Produces: `m4b_shots.sh` con diciannove scatti e venti controlli; `m4p2_shots.sh` con un controllo in più.

- [ ] **Step 1: `m4b_shots.sh`**: i passi di RP§3.4 (12-19 dalle corse dei Task 6 e 9, che dà l'incarico), i controlli di RP§3.5, e il ventesimo, `preset-file`: la corsa parte con un file che ha il preset 3 blu (`3:3C44AA/-`), in `rotto` la terza riga ha 960 pixel `3C44AA` in `144x16+534+418`, e nel file riportato alla fine il preset 1 è lime e il 3 è quello di prima. In `dipinto` la risposta di un clic non c'è: chi dipinge non scrive nulla.
- [ ] **Step 2: La prima corsa** su `1.21.1-neoforge`: le misure si leggono, le soglie sono la metà, e i valori calcolati di RP§3.5 che non tornano si capiscono prima di cambiarli.
  Run: `bash tools/client/m4b_shots.sh 1.21.1-neoforge <cartella>` — Expected: `OK 1.21.1-neoforge`, venti controlli.
- [ ] **Step 3: Ogni controllo sa fallire.** Per ognuno degli undici nuovi lo scatto falso di RP§3.5 (per `preset-file` il file di partenza al posto di quello finale) in una copia della cartella, con `M4B_SOLO_CONTROLLI=1` — Expected: cade quel controllo, e il rapporto dice quali altri.
- [ ] **Step 4: `prova-pesante`** in `m4p2_shots.sh`, e la misura lime in `m4a_shots.sh`, ognuna con il suo scatto falso. Run su `1.21.1-neoforge` — Expected: `OK` tutte e due.
- [ ] **Step 5: Le tre sequenze su `1.20.1-forge`** — Expected: `OK`, con le stesse soglie.
- [ ] **Step 6: Fine task e commit** `tools: le sequenze della stazione provano la vernice e i preset`.

### Task 11: Le quattro varianti, i server dedicati, gli scatti di riferimento

Codice e strumenti sono già passati dalla rilettura di "Fine del pezzo", punto 1.

**Files:**
- Modify: `docs/test-in-gioco/m4a-screenshot/`, `m4b-screenshot/`, `m4p2-screenshot/` (dodici scatti rifatti e quattro nuovi, RP§3.8, ognuno su `1.20.1-forge` e `1.21.1-neoforge`: ventiquattro file e otto), `tools/client/README.md` (i tempi misurati)

**Interfaces:**
- Consumes: tutto il codice e gli strumenti, sull'HEAD esatto.
- Produces: gli esiti con i tempi, e gli scatti, per il Task 12.

- [ ] **Step 1: Le sequenze** `m4a`, `m4b` e `m4p2` sulle quattro varianti, una alla volta in background — Expected: dodici `OK`, nessuna riga nuova nei log del client e del server.
- [ ] **Step 2: Il server dedicato** sulle quattro varianti: `bash tools/server/quattro.sh <cartella>` — Expected: quattro `OK`: la config nuova meno le due chiavi è quella del pesante byte per byte; i due file di prima restano com'erano, senza righe; i telai dipinti rinascono con i loro colori dopo un riavvio.
- [ ] **Step 3: Gli scatti di riferimento** senza metadati, con il comando di `docs/memoria/come-si-fa.md:154`; `stazione-colori-suoi` vuole la sua corsa a parte. Si guardano uno per uno: il rapporto dice che cosa mostra ognuno dei quattro nuovi.
- [ ] **Step 4: Commit** `docs: scatti di riferimento della stazione con la vernice e i preset`.

### Task 12: Checklist e documenti

**Files:**
- Create: `docs/test-in-gioco/m4b-riparare-verniciare.md`
- Modify: `docs/test-in-gioco/m4b1-riparare.md` (il rimando), le checklist di RP§5.3 (solo note, nessun passo rinumerato), `README.md` (:11, :35, :41, :43, :65, :68), `docs/compat.md` (:450 e ciò che i task non hanno toccato), `docs/arte/README.md` (:25, :180-182, la sezione "Le sedici tinte" dopo :105; **:103 non si riformula**, la legge `TierPaletteTest`), `tools/art/README.md:674-676`, i riporti nei due design

**Interfaces:**
- Consumes: le parole vere dei testi, gli esiti e i tempi del Task 11.
- Produces: la checklist che il proprietario segue sul PC.

- [ ] **Step 1: La checklist.** I passi 1-25 di `m4b1-riparare.md` con il loro numero e i cambi di RP§5.1; i passi 26-52 di RP§5.2, ognuno legato alla riga di codice che lo rende vero. Tre passi hanno in più: 45 (preset dopo un riavvio) dice di salvare, uscire dal mondo e chiudere il gioco; 48 (uscire dal server a schermata aperta) che nulla è stato pagato; 51 (file rovinato) che cancellare il solo `redstone_exoframes_presets.dat` riporta i preset della copia `_old`, quindi per ripartire da zero si tolgono tutti e due. Una nota in testa: due clic svelti su due tinte ne possono perdere uno, senza pagarlo; su un server lontano, se dopo il clic il mouse lascia subito la tinta, il colore vecchio può rivedersi per un attimo.
- [ ] **Step 2: I documenti**, voce per voce da RP§6, tolte quelle già fatte dai task. `README.md` dice che `0.5` in una delle due chiavi rimette tutto il file ai predefiniti, e nomina il secondo file di dati. `docs/compat.md` dichiara i limiti: l'icona di un pezzo dipinto non mostra i colori, niente tastiera né narratore, un preset salvato dal telaio di oggi riporta al colore del livello il secondario delle gambe del pesante, un arresto brusco può perdere i preset salvati dopo l'ultimo salvataggio del mondo.
- [ ] **Step 3: I controlli dei documenti**: ogni percorso e ogni passo citato esiste; nessun nome di terzi (`python3 -I tools/art/names.py <file toccati>`: solo i falsi noti); `bash tools/check_art.sh` — Expected: `OK art`.
- [ ] **Step 4: Commit** `docs: la checklist della stazione intera, con la vernice e i preset, e i documenti`.

---

## Fine del pezzo (chi coordina)

1. **Rilettura a fondo e revisione finale di codice e strumenti dopo il Task 10, prima delle corse**: un difetto in `src/` farebbe rifare le dodici corse. Una sola ondata di correzioni, con la sua ri-revisione, poi il Task 11. La revisione dei documenti dopo il Task 12. Dopo il Task 11 si rifà solo ciò che un cambio tocca.
2. **Verifica finale** sull'HEAD esatto: tutti i comandi di fine task; albero pulito; `git diff main --stat -- tools/art ':(glob)**/*.mixins.json'` con le sole righe della soglia in `tools/art/gui.py` e della frase in `tools/art/README.md`; nessun file di immagine cambiato sotto `src/main/resources/`. Poi la CI verde, l'avanti veloce di `main`, il grafo, la memoria, l'archivio.
3. **Il messaggio al proprietario** dice che cosa si può fare, che cosa costa (dodici tinte per un pesante intero a due colori, dieci per il telaio di oggi: il prezzo è suo), le cose di "Da dirgli" (§21.11), le due domande se sono ancora aperte, la checklist, i limiti, il passo dopo. Con quattro scatti del gioco.

## Decisioni del piano (dove il design tace o va precisato)

1. **Le corse brevi dei Task 6 e 9 non hanno controlli misurati**: si guardano, e i loro passi li riprende il Task 10, che scrive la sequenza intera una volta sola. Costo: fra il Task 6 e il 10 un difetto della schermata lo prendono solo i JUnit e quelle corse.
2. **`noDyeIsMagentaForTheChecks` sta nel Task 5** e non nel 2: prima della schermata nessun colore delle tinte si vede. Costo: nessuno.
3. **`handled`** tiene fuori i preset dal Task 4 al Task 8: senza, i loro numeri arriverebbero al ramo che lancia, sul thread del server. Costo: nessuno.
4. **Il file dei preset che non si legge** (Task 7): la decisione è una funzione pura sull'esito di `RegistryFile.recover`, che dice anche se la copia precedente si legge (§21.5, punto 7): il caso di un file che non si può spostare non si prepara in un test, e lì ripartire da vuoto distruggerebbe l'unica copia buona. Costo: un campo in più in `Recovery`, che il registro non guarda.
5. **La prova del file dei preset sta nel cancello** (Task 1), prima di scrivere il codice che lo legge: è l'unica cosa della strada (d) che nessuno ha ancora visto girare. Costo: due corse brevi del client.
6. **I telai dipinti nella prova del server** entrano già nel Task 1, con il codice di oggi, che tiene i colori: se poi cambiano, si sa chi è stato. Le due chiavi in più nel confronto della config le toglie il Task 2, che le aggiunge. Costo: il Task 2 aspetta il Task 1.
7. **`EXO_SHOT_PRESET_FILE` riporta il file con il suo nome fra gli scatti**, e lo legge `preset_file.py`, che non conosce il codice della mod: chiavi e forma ci sono scritte per esteso. Costo: un file in più da cambiare se cambia il formato, ed è ciò che si vuole.
8. **Il nome della tinta sta in `DyePalette.nameKey`**, una volta sola, per la riga dei costi, il suggerimento di "applica" e la risposta del server. Costo: nessuno.
9. **Gli argomenti di una riga sono `StationView.ReplyArg`**, che distingue già testo e chiave da tradurre. Costo: nessuno.
10. **Il ventesimo controllo**, `preset-file`, sta in `m4b_shots.sh` e non in uno script suo. Costo: due secondi di misure.
