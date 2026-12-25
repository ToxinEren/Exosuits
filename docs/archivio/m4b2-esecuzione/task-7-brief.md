> **From the plan header.** Its Global Constraints bind this task. The
> rest is context for the whole plan, not work for this task: your
> requirements are the Task 7 section after the line of dashes.

# La stazione, parte 4b-2 — Verniciare: piano di implementazione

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

Se il sì alle due A arriva prima del Task 6 o del 9, il task fa la A; se arriva dopo, è un task a sé di poche righe, con gli scatti di riferimento che ne cambiano.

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

---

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
