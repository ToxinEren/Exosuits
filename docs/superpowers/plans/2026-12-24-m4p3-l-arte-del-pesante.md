# Exoframe pesante, pezzo 4p-3 — L'arte del pesante: piano di implementazione

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** sulle quattro varianti il pesante ha la sua grafica al posto del segnaposto: pistoni, piastre inclinate, la cella rossa accesa dietro le lamelle della schiena, gli occhi rossi nella fessura dell'elmo, l'usura in quattro stati. In terza persona chi lo porta ha la telecamera a 6 blocchi invece di 4, e accovacciandosi il pilota scende con la tuta. La grafica la scrive un generatore del repository, che rifà quella approvata dal proprietario pixel per pixel e ha i suoi controlli; nel client vero un riferimento calcolato confronta lo schermo con i file. Il telaio di oggi non cambia. È la grafica delle immagini del 24/12, a cui il proprietario ha detto sì.

**Architecture:** tre fili. *Il generatore*: `tools/art/heavy.py` con il pacchetto `tools/art/heavy_design/`, nella forma di `station.py` e `station_designs/`; si pulisce prima e si cambia dopo, un passo per commit, e l'impronta SHA-256 dei pixel dice a ogni passo quali texel sono cambiati; i controlli stanno in `heavy_design/checks.py` e le prove negative in `tools/art/selftest.py`. *Le due regole del client*, tutte e due numeri di `client/BuildLook` che nel telaio di oggi non fanno nulla: `cameraFactor`, letto da `client/SuitCamera` che due mixin sottili, uno per versione del gioco, agganciano a `Camera.setup`; lo spostamento del pilota accovacciato, in `client/PilotPose` e `client/SuitLayer`. *Il confronto*: `tools/client/suit_reference.py` disegna la scena dai file del repository come la disegna il gioco e conta i pixel diversi; lo usano `m4p1_shots.sh` per il telaio di oggi e la sequenza nuova `m4p3_shots.sh` per il pesante.

**Tech Stack:** Java 17/21, Stonecutter 0.9.8, Architectury Loom e API 9.2.14 / 13.0.11, GeckoLib 4.8.4 / 4.9.3, Mixin 0.8.5 (Forge) / 0.8.7, JUnit 5, GameTest, Python 3 con numpy 2.5.3 (`tools/art/requirements.txt`), bash con xdotool e ImageMagick 6 per il client vero senza schermo.

**Spec:** `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`, vincolante: §14 "Le decisioni della 4p-3"; dove una riga di §14 contraddice una sezione prima, vale §14. Con §4, §6.3, §7, §10.1, §10.3, §10.4, §11 e §12.8. Il design M4, `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`: §16, decisione 6. Sfondo, con file e righe, in `docs/superpowers/specs/ricognizioni/2026-12-24-m4p3/`: RG è `generatore.md`, RV `controlli.md`, RS `strumenti.md`, RJ `codice.md`, RP `prove.md`, RC `camera.md`. Dove il design tace decide questo piano, in "Decisioni del piano", in fondo.

**Fuori da questa parte (non si toccano):** la forma del pesante, cubo per cubo quella del pacchetto; saltare i cubi spenti nella passata delle luci e ammorbidire il salto della telecamera (§14.4, §14.8: aspettano il PC); le tinte della 4b-2, le animazioni della 4e, M5; il visore delle anteprime (`tools/art/preview/`); i rimedi dell'istante senza tuta e dell'arrivo dal portale (§13); `exo.py` e i file della grafica di oggi; `docs/memoria/` e `graphify-out/`, che sono di chi coordina.

**Le domande del proprietario su questa parte** (design §3.12, §14.1, §14.8):

| Domanda | Valore seguito | Dove sta (un cambio è piccolo) |
|---|---|---|
| gli occhi rossi vanno bene così? | **sì**, il 24/12: "Mi piacciono le immagini del pesante con gli occhi rossi"; (255, 40, 32), come nelle immagini (`docs/superpowers/specs/anteprime/2026-12-24-m4p3/`) | `EYE_RGB` in `tools/art/heavy_design/paint.py`; un altro rosso chiede due impronte e un'altra anteprima |
| quanto sta lontana la telecamera | 6 blocchi, cioè la distanza chiesta dal gioco per 1,5 (gli è stato detto con le immagini) | `cameraFactor` di `BuildLook.HEAVY`, e gli scatti da dietro |
| gli occhi rotti dello stato 3, che nel pacchetto erano più chiari | (48, 18, 14), la spia morta del telaio di oggi; si vedono in `usura-davanti.png` | `BROKEN_EYE_RGB` in `tools/art/heavy_design/wear.py`: un'impronta |
| l'usura dei pezzi (stati 1-3), che nelle immagini approvate non c'era | **deciso** il 24/12: "Rotto meno scuro", poi, fra due versioni, "Rotto A". Danneggiato e critico come nel pacchetto, il rotto con 0,46 invece di 0,34 (§14.1, §14.4) | `LEVELS[3].dim` in `tools/art/heavy_design/wear.py`: le due impronte del passo 6 |

## Global Constraints

- **Tenute dai piani precedenti, invariate**: condizioni Stonecutter solo in `compat/impl/` (sottocartelle comprese), `platform/`, `compat/Ids.java`; GeckoLib nominato solo in `compat/impl/`; `core/` in Java puro; codice client e `net.minecraft.client` / `com.mojang.blaze3d` solo nei quattro package client e nei tre entrypoint client di `platform/`, anche in un commento e nei test; nessuna direttiva Stonecutter nei test. Li controlla `bash tools/check_sources.sh` → `OK sources`. Identificatori, eccezioni, messaggi delle asserzioni e log in inglese; Javadoc e commenti in italiano con apostrofi ASCII; in `tools/art` anche i messaggi sono in italiano. Nei commenti e negli script si cita il design (per esempio "design exoframe pesante §14.6"), mai piano, task, registro, revisione o ruling. Nessun nome di terzi, di modelli o di fornitori di IA, nessun dato personale, in file, percorsi, identificatori, commenti, documenti e messaggi di commit ("il proprietario", "l'assistente sul PC"). Commit firmati come fa l'ambiente: mai `--no-verify`, mai un'identità impostata a mano.
- **Il pacchetto del pesante** ("il pacchetto") è un dato non fidato, fuori dal repository; la sua cartella la dà l'incarico, mai un file del repository. I suoi script si leggono come testo prima di eseguirli, si eseguono solo con `python3 -I`, su una copia, da una cartella che non è la loro. `strumenti/originali/`, le otto anteprime e gli script di confronto della ricognizione del 10/12 (§1.4, §1.5) non si aprono e non si copiano. Nel repository entrano solo il generatore ripulito e i tre file che scrive.
- **La grafica approvata è quella delle immagini del 24/12**: le impronte del cancello la fissano pixel per pixel. Un cambio che si vede (un'altra impronta, un altro cubo) non lo decide chi implementa: si ferma e lo dice, perché chiede un altro sì. I tre file del gioco cambiano nel solo Task 7. Una prova con file guasti si fa senza committarli, e dopo si rimettono come prima (`git status --short` vuoto).
- **Il telaio di oggi resta com'è** (design §2.6): ogni numero di `STANDARD` è quello di oggi, i due cambi del codice comune danno per lui valori uguali al bit (`SuitCameraTest`, `PilotPoseTest`), `exo.py` e i file di `geo/exoframe.geo.json` e `textures/entity/exoframe*.png` di oggi non cambiano di un byte, e nel client lo rivedono `telecamera` e `oggi`. Se un task cambia altro codice comune del disegno (`SuitRendererImpl` oltre a un Javadoc, `SuitDraw`, `SuitBoneRules`, `GlowLayer`), si ferma e lo dice: cade la scelta delle corse finali ridotte (§14.10).
- **I soli mixin nuovi sono i due della telecamera**, uno per versione del gioco (§14.8), **e i due del Task 14**, solo su 1.20.1 (§14.15). Nessun pacchetto nuovo, nessun evento nuovo dei loader; di test in mondo nuovi solo i due del Task 14. `tools/log_allowlist.txt` resta identico a `main`; delle configurazioni dei mixin cambiano le due comuni, `redstone_exoframes.mixins.json`, di una voce ciascuna nella sezione `client`, e con il solo Task 14 quella comune di 1.20.1, di una voce nella sezione `mixins`, e le due solo di Fabric (`git diff main -- tools/log_allowlist.txt ':(glob)**/*.mixins.json'`). Ogni riga WARN o ERROR nuova che nomina la mod fa fallire il task.
- **Una corporatura si sceglie con dati o con uno `switch` esaustivo su `FrameBuild`**, mai con un `if` sul pesante.
- **Un'impronta che non torna è un errore da capire**, non un valore da riscrivere (§14.3). Lo stesso vale per un `KO` diverso da quelli che un task annuncia: si cerca la causa, la soglia non si sposta.
- **Il rosso si guarda.** Ogni prova nuova si vede rossa una volta: sul codice di prima del cambio, oppure con un difetto messo apposta, che il passo nomina, e poi tolto (`git diff` lo conferma). Il rapporto riporta il messaggio della prova rossa.
- **Numero dei test**, uguale sulle quattro varianti. JUnit (girano dentro `build`), contati così: `for v in 1.20.1-forge 1.20.1-fabric 1.21.1-fabric 1.21.1-neoforge; do printf '%s ' "$v"; cat "versions/$v/build/test-results/test/"TEST-*.xml | grep -o '<testsuite [^>]*' | sed -E 's/.* tests="([0-9]+)".*/\1/' | paste -sd+ | bc; done`. Test in mondo: le quattro righe di `bash tools/run_gametests.sh`.

  | Dopo | oggi | Task 1-6 | Task 9 | Task 10, il Java | Task 7 | Task 14 | tutto il resto |
  |---|---|---|---|---|---|---|---|
  | JUnit | 502 | 502 | 505 (+3) | 508 (+3) | 514 (+6) | +2 | uguale |
  | test in mondo | 316 | 316 | 316 | 316 | 316 | 318 (+2) | uguale |

  Le colonne sono nell'ordine in cui i task si fanno ("L'ordine", più sotto). 502 e 316 sono i conti di `644ba24`. Vale la differenza: se la BASE di un task ha un altro numero, il suo arrivo si sposta di altrettanto.

- **Client vero** (`tools/client/client_shot.sh`): `EXO_ACCEPT_EULA=true` vuol dire accettare l'EULA di Minecraft per il server locale di prova, con il consenso del proprietario per le esecuzioni nel cloud; in un contenitore nuovo possono mancare `xdotool`, `mesa-utils` e `libgl1-mesa-dri` (`apt-get install -y`). Valgono le regole degli scatti misurati di `tools/client/README.md`: il primo almeno 12 s dopo il primo passo; F1 e F5 sono interruttori, e ogni esecuzione finisce in prima persona, con l'interfaccia visibile, fuori da una scatola buia; al buio l'interfaccia resta visibile, perché lo script rifiuta uno scatto con meno di 64 colori; un comando che il gioco rifiuta con un errore ferma l'esecuzione (anche un `fill` che non cambia nulla, o un bersaglio che non c'è); uno della mod che risponde con un messaggio d'errore e rende 0 (`exoframe debug place` senza posto, `energy` senza tuta) invece conta come riuscito: se un controllo dopo non se ne accorgerebbe, il passo seguente lo guarda con `execute if entity` o `execute if score`. Ogni soglia di un conteggio di pixel è la metà, arrotondata per difetto alla decina, del valore misurato su `1.21.1-neoforge`, scritta in testa allo script con il valore accanto. **Ogni controllo dice dove guarda e deve poter fallire.**
- **Un programma pesante alla volta** su questa macchina (4 core, 15 GB): una sola build di Gradle, un solo client vero o un solo server dedicato. I comandi lunghi vanno in background, con l'uscita in un file e sotto le due ore l'uno; chi li lancia aspetta guardando quel file, senza chiudere il turno. Si ferma solo ciò che si è avviato. Il generatore del pesante usa un processo e al più mezzo giga: può girare accanto, con `nice -n 19`.
- **I documenti restano veri** nello stesso task: le righe di `docs/compat.md`, `tools/README.md`, `tools/art/README.md` e `tools/client/README.md` che descrivono il comportamento vecchio le corregge il task che lo cambia. `README.md`, `docs/arte/README.md`, i design e le checklist sono del Task 13, salvo dove un task li nomina.
- **Nessun implementatore lancia `graphify update .` né tocca `graphify-out/`**: il grafo lo rifà chi coordina.
- **Ogni task termina con** (comandi esatti): `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` → `BUILD SUCCESSFUL`; il conto dei JUnit della tabella; `bash tools/check_sources.sh` → `OK sources`; `bash tools/check_jars.sh` → `OK jars`; `bash tools/check_data.sh` → `OK data`; `bash tools/check_art.sh` → `OK art`; `bash tools/client/arm_measure.sh --selftest` → `OK arm_measure`; `bash tools/client/client_shot.sh --selftest` → `OK passi`; `bash tools/client/measure_lib.sh --selftest` → `OK measure_lib`; dal Task 6 anche `python3 -I tools/client/suit_reference.py --selftest` → `OK suit_reference`; `bash tools/run_gametests.sh` → quattro righe `OK <variante>: 316 test obbligatori passati, nessun avviso fuori elenco`; commit sul ramo del pezzo. I task che non toccano `src/` (1-6, 8, 11-13) con `git diff --stat <BASE> -- src` vuoto saltano la build, il conto dei JUnit, `check_jars.sh` e i test in mondo, e fanno il resto. Il push lo fa chi coordina.

## Review Focus

1. **Chi guarda attraverso un altro**: la distanza la decide l'entità che la telecamera segue, non chi sta alla tastiera. Uno spettatore su un compagno nel pesante sta a 6 blocchi; su un mostro, anche se lui stesso porta il pesante, a 4. Task 9: con il pesante addosso, in spettatore su un supporto per armature, `telecamera` vuole `6.0000 4.0000 6.0000 4.0000`.
2. **Accovacciati con il torso montato, o con un oggetto nella sinistra**: il pilota è nascosto ma la tuta non si deve muovere di un pixel, e l'oggetto resta nel pugno della tuta, a destra e a sinistra. Task 10: `crouchShiftIsUndoneForTheSuit` e `crouchedHandShiftKeepsTheGrip`.
3. **Un giocatore rimpicciolito o ingrandito** con l'attributo della scala su 1.21.1: la distanza segue ciò che il gioco chiede, 2 diventa 3 e 8 diventa 12, mai un 6 fisso. Task 9: `heavyMultipliesWhatTheGameAsks`.
4. **Un pesante rotto con la cella vuota**: gli occhi già rotti non brillano più di quelli sani spenti. Task 7: `brokenEyesAreNotRed`.
5. **Un'altra macchina**: su una CPU senza l'istruzione che moltiplica e somma insieme il generatore dà gli stessi byte; se un giorno non li dà, `check_art.sh` stampa l'impronta trovata accanto al suo FAIL. Task 3: le impronte con `OPENBLAS_CORETYPE=Haswell`, `Nehalem` e `Sandybridge`.

---

## Nomi, numeri e testi comuni

I percorsi Java sono relativi alla radice dei package della mod (la cartella di `RedstoneExoframes.java` sotto `src/main/java/`); i JUnit sotto `src/test/java/`, scritti qui `test/`. Le risorse comuni sono sotto `src/main/resources/assets/redstone_exoframes/`. Le righe citate sono quelle di `48e6719`: se un testo si è spostato si cerca per contenuto.

**L'ordine.** I numeri dei task non sono l'ordine in cui si fanno. Una sola cosa pesante alla volta (build, client, server), ma due fili di lavoro insieme, perché il generatore non usa né Gradle né il client:

| Filo | Dove | In ordine | Aspetta | Non tocca |
|---|---|---|---|---|
| la grafica, il cammino più lungo | un clone, ramo `m4p3-generatore`; entra con cherry-pick firmati prima del 7 | 1, 2, 3, 4 | nulla | `src/`, `tools/client/` |
| strumenti e gioco | un clone per task, nato dalla testa del ramo del pezzo, che ne prende i commit con cherry-pick firmati | 6; 5 e 9, anche insieme; 10 (Step 1 e 2, il Java); 11 (lo Step 1, sul segnaposto) | il 5 e il 9, il 6; il 10, il 9 | `tools/art/`, `tools/check_art.sh`, `test/art/`, i tre file della grafica |
| insieme | il ramo del pezzo | 7, 8, 11 (dallo Step 2), 14, 10 (dallo Step 3), 12, 13; il 14 e il 10 si possono scambiare, non fare insieme sul client | il 7, i due fili; il 14 e il 10, l'8 | |

- **La telecamera entra prima della grafica.** I due mixin, `telecamera` e `visuale` non dipendono dai tre file: le corse del Task 9 si fanno sul segnaposto mentre il generatore finisce. Le cinque costanti della tuta addosso le misura il Task 8 con tutte le altre, sugli scatti del 7: ognuna si misura una volta sola, sulla grafica vera.
- **Se il generatore finisce prima**, il 7 parte appena il 9 è chiuso, e 10 e 11 vanno interi dopo l'8.
- **File di più task**: `m4p1_shots.sh` (6, 9, 8, 14, 10), `client_shot.sh` (5, 9), `tools/client/README.md` (6, 5, 9, 11, 8, 14, 10, 12), `BuildLook`, `BuildLookTest` e `PilotPoseTest` (9, 10; l'ultimo anche 7), `docs/compat.md` (9, 10, 7, 14), `tools/check_jars.sh` e `build.gradle.kts` (9, 14), `tools/check_art.sh` (1, 3, 7). Due task che ne aprono uno non vanno in due cloni insieme; dove è già così (5 e 9: `client_shot.sh` e il README dei client, in righe diverse) chi coordina rilegge l'unione. Fra i due fili il solo in comune è `tools/README.md` (1, 2 e 3; 6 e 11), in righe diverse.

**Tre fatti da tenere a mente:**

- **La rotazione di un cubo non cambia il suo ingombro**: tutti i 116 cubi ruotati girano attorno al proprio centro. Un segno sbagliato lo vedono solo il telaio "tutto collegato" (18 cubi staccati), i due vertici scritti a mano del JUnit e il confronto con lo schermo.
- **Il disegno di una faccia lo sceglie la parola del dettaglio** (40 parole; le altre otto del pacchetto non disegnano mai nulla e se ne vanno con la pulizia), non il nome del cubo, e il caso è un flusso solo: misura, numero, ordine e materiale dei cubi spostano il rumore di tutte le facce dopo. Il nome di un cubo o un commento non spostano nulla.
- **Nello spazio del modello del giocatore la y cresce verso il basso e la z verso la schiena**; nei file della geometria la y cresce verso l'alto, e un cubo gira di (−rx, +ry, −rz) attorno al suo perno.

**Il cancello** (§14.3). L'impronta è lo SHA-256 dei byte RGBA 1024x1024 (`atlas.tobytes()`), qui le prime sedici cifre; per le ossa, dei byte di `json.dumps(bones, sort_keys=True, separators=(',', ':'))` sulle ossa rilette dal file: `084f9a230016c2fd` in tutti i passi. Nel file del pacchetto sono `bbc83fe5f6c50ea1`: lì le otto ossa `piece*Leg_s*_n`, che non hanno cubi, non hanno nemmeno l'elenco vuoto.

| Passo | Atlante | Maschera | Texel cambiati | Task |
|---|---|---|---|---|
| 1. ripulito e diviso, cella spenta, occhi del pacchetto | `5caac925c04597d7` | `a180d51b711839c5` | 0 e 0 dal pacchetto | 2 |
| 2. cella accesa | `dfbf02ca0efba0f3` | `db28a252c3489267` | 84 e 84 | 3 |
| 3. ombra per componenti, cubi lontani scartati | `ca9360f48acdb0c0` | `db28a252c3489267` | 4 e 0 | 3 |
| 4. occhi rossi | `5740dc08cda5e78f` | `016865452245d9c5` | 20 e 18 | 3 |
| 5. occhi rotti | `91c13e01dd6a9ac4` | `016865452245d9c5` | 2 e 0 | 3 |
| 6. rotto più chiaro (0,46) | `3f9fa27f174102e5` | `6de9c9050a11c682` | 40.871 e 3 | 3 |

**Numeri.**

| Che cosa | Valore | Dove |
|---|---|---|
| distanza della telecamera nel pesante | per 1,5: 4 → 6, 2 → 3, 8 → 12 | `BuildLook.HEAVY.cameraFactor` (`STANDARD`: 1) |
| il pilota accovacciato nel pesante | 4,931 pixel in giù, 5,753 verso la schiena | `BuildLook.HEAVY.crouchDownPx`, `crouchBackPx` (`STANDARD`: 0 e 0) |
| scala e sollevamento con cui il generatore controlla il pilota | 3 e 36 | `SUIT_SCALE`, `PILOT_LIFT_PX` in `heavy_design/checks.py` |
| il seme del generatore | 1234 | `np.random.default_rng`, uno solo per pittura e usura |
| occhi; occhi rotti | (255, 40, 32); (48, 18, 14) | `EYE_RGB`, `BROKEN_EYE_RGB` |
| quanto scurisce ogni stato (danneggiato, critico, rotto) | 0,80; 0,60; 0,46 | `LEVELS` in `heavy_design/wear.py` (`dim`) |
| pixel sbagliati ammessi nel confronto con il riferimento | 20 in `m4p1_shots.sh`, 30 in `m4p3_shots.sh` (Task 11, Step 2: da 15 a 24 arrotondamenti misurati, e 35 non vedrebbe gli occhi di una tuta spenta accesi) | `REF_MAX` nei due script |
| luci del gioco | 251/255 di giorno all'aperto, 252/255 la luce piena | `suit_reference.py` |
| la geometria | 86 ossa, 1527 cubi, 116 ruotati (60 su x, 56 su z), 7365 facce, 4763 toppe | `test/art/HeavyGeometryTest` |

**Tipi e file nuovi o cambiati, con il task che li fa:**

| Tipo o file | Che cosa | Task |
|---|---|---|
| `tools/art/names.py` | `python3 -I tools/art/names.py [--selftest] <cartella o file>…`; uscite 0 pulito, 1 trovato, 2 nulla da controllare | 1 |
| `tools/art/heavy.py` | `python3 -I tools/art/heavy.py --out <dir>`: scrive i tre file, stampa tre righe, `atlante`, `maschera` e `ossa`, ognuna con le prime sedici cifre della sua impronta; uscite 0, 1 (un controllo è fallito, nessun file), 2 (argomenti) | 2 |
| `tools/art/heavy_design/` | `build() -> Model`, nuovo a ogni chiamata, con `Model.cubes`; `paint(model) -> (atlas, mask)`, due matrici `uint8` (1024, 1024, 4); `export.geometry(model) -> dict` | 2 |
| `tools/art/heavy_design/checks.py` | `check(model) -> list[str]`, `check_paint(model, atlas) -> list[str]`; `SUIT_SCALE = 3.0`, `PILOT_LIFT_PX = 36.0`, una costante per riga | 4 |
| `tools/client/suit_reference.py` | comandi `compare` e `lights`, `--selftest` (Task 6) | 6 |
| `test/art/HeavyGeometryTest` | al posto di `HeavyPlaceholderGeometryTest` | 7 |
| `client/BuildLook` | in coda al record, dopo `slownessNarrowsView`: `double cameraFactor` (9), poi `float crouchDownPx, float crouchBackPx` (10) | 9, 10 |
| `client/SuitCamera` | `public static double onDistance(Entity entity, double distance)`, `static double forBuild(Optional<FrameBuild> build, double distance)` | 9 |
| `mixin/client/CameraDistance120Mixin`, `CameraDistance121Mixin` | §14.8, uno per versione del gioco | 9 |
| `client/AimLog` | `static void cameraDistance(double distance)`, chiamata da `SuitCamera`, e il testo `static String camera(double distance)` | 9 |
| `client/PilotPose` | `static Shift crouchShiftPx(BuildLook look, boolean crouching)`, `static Shift handShiftPx(BuildLook look, boolean crouching, float x, float y, float z)`, `static void applyCrouch(PoseStack pose, BuildLook look, boolean crouching)` e `undoCrouch` con gli stessi parametri | 10 |
| `tools/client/m4p3_shots.sh` | la fila di quattro; `M4P3_SOLO_CONTROLLI=1` per i soli controlli | 11 |

**I nomi dei cubi che piani e prove citano** (Task 3; gli altri li sceglie chi traduce, con la stessa regola: parole inglesi minuscole, numeri e sigle com'erano):

| Pacchetto | Mod | Pacchetto | Mod |
|---|---|---|---|
| `botte 23.5 M` | `barrel 23.5 M` | `disco schiena` | `back disc` |
| `botte 17.0 M` | `barrel 17.0 M` | `spallaccio` | `pauldron` |
| `pavimento abitacolo` | `cockpit floor` | `paranocche` | `knuckle guard` |
| `cintura` | `belt` | `trave anche` | `hip beam` |
| `pomello antenna` | `antenna knob` | `testa telaio` | `frame head` |

**Riga del log**: `Camera dist=6.0000` (`EXO_SHOT_AIM_LOG=true`), quattro decimali, il punto qualunque sia la lingua, scritta solo quando il valore cambia. La scrive `SuitCamera.onDistance`, cioè il mixin quando il gioco lo chiama: una riga che manca vuol dire che l'aggancio non c'è. Che il gioco usi davvero quel numero lo prova `indossato`: con le costanti di oggi cade a 6 blocchi (Task 9), con quelle nuove cade a 4 (Task 8).

**I controlli nuovi delle sequenze:**

| Controllo | Dove | Deve valere | Che cosa rifiuta |
|---|---|---|---|
| `oggi` | `m4p1_shots.sh`, esecuzione A (17 controlli; Task 6) | `piazzato-oggi` contro il riferimento, su tutto lo scatto: al più `REF_MAX` pixel sbagliati, su almeno 10 000 della tuta | un cambio nel disegno comune o nei colori del telaio di oggi, visto da davanti e di giorno. Non un cambio nei file, che il riferimento legge (li guarda `check_art.sh`), né la passata delle luci che manca |
| `telecamera` | `m4p1_shots.sh`, esecuzione C (18; Task 9) | tutte le righe `Camera dist=` del log sono, in ordine, `6.0000 4.0000 6.0000 4.0000` | il moltiplicatore che manca, che vale anche per il telaio di oggi, o che guarda il giocatore invece dell'entità seguita |
| `accovacciato` | `m4p1_shots.sh`, esecuzione A (19; Task 10) | da dietro, fra `china-retro` e `china-retro-invisibile`, in `TORSO_RECT`, al più `TORSO_MAX` pixel diversi; di fronte, fra `china-fronte` e `china-fronte-invisibile`, sempre in `TORSO_RECT` (fuori oscillano le braccia della tuta: migliaia di pixel), il riquadro dei pixel diversi, cioè il pilota, entro `ROW_TOL` per lato da `CROUCH_RECT` | la testa del pilota che esce dal collo; un pilota che arretra dalla parte sbagliata o che non si disegna (uno che scende senza arretrare può passare: lo ferma `PilotPoseTest`) |
| `fronte`, `retro` | `m4p3_shots.sh` (Task 11) | la fila contro il riferimento, su tutto lo scatto: al più `REF_MAX` pixel sbagliati, su almeno la metà di quelli della fila (99 980 davanti, 96 592 dietro [calcolo]): un riferimento vuoto dà 0 sbagliati | forme, rotazioni, UV, colori, stati, luci spente (RP§2.4) |
| `luci-fronte`, `luci-retro` | `m4p3_shots.sh` | al buio la misura `luci` cade dove il riferimento ha texel accesi, e li copre tutti; C e D a zero; almeno un pixel atteso | una luce che manca, una di troppo, una tuta spenta che brilla |
| `occhi` | `m4p3_shots.sh` | lo stesso, da vicino, sia al buio sia di giorno nel riquadro 72x30+444+267 (fuori ci sono le spie di A, 126 pixel, e di giorno gli anelli color rame); almeno un pixel atteso in ognuna delle due misure | gli occhi del colore sbagliato, una maschera vuota |

**Le costanti che la grafica e la telecamera spostano** (RP§1, RC§5.4). I valori nuovi sono calcolati; ogni task li scrive, li confronta con la sua corsa e tiene quelli misurati:

| Costante | Oggi | Nuovo | Task |
|---|---|---|---|
| `SIL_RECT` | 154x226+403+120 | 152x224+404+123 | 8 |
| `CELL_RECT` e `CELL_MIN`, in `m4p1` e `m4p2` | 66x28+447+221 e 300 | 66x36+447+221 e 290 (586 pixel) | 8 |
| `ARM_RECT` | 249x170+670+370 | 231x170+670+370 | 8 |
| `MAP_MIN_HALF` | 5770 | circa 4300 (circa 8700 pixel) | 8 |
| `PREVIEW_MIN`, `ROT_MIN`, `PREVIEW_RECT` di `m4p2` | 3410, 4970, 146x216+615+77 | 3980, 6050, 146x217+615+77 | 8 |
| `WORN_RECT` (contano la prima e l'ultima riga) | 288x308+336+215 | 194x226+383+234 | 8 |
| `WORN_RATIO_MIN`, `WORN_RATIO_MAX` | 126, 145 | 93, 107 | 8 |
| `WINDOW_RECT`, `PILOT_MIN` | 99x129+430+310, 4430 | 66x73+447+304, 1220 (circa 2450 pixel) | 8 |
| `CROUCH_RECT` | non c'è | 50x47+455+306 | 10 |

---

### Task 1: Il controllo dei nomi

Il primo commit del pezzo (design §14.6), così prova anche la pulizia del generatore: un nome dell'elenco in un file di `tools/` o delle risorse ferma `check_art.sh`. La forma è quella di RS§4.3-4.5, già provata su una copia.

**Files:**
- Create: `tools/art/names.py`
- Modify: `tools/check_art.sh` (in testa ai passi, dopo la prova negativa), `tools/README.md` (:16, il passo), `tools/art/README.md` (:11-29 comandi, :85-124 prove)

**Interfaces:**
- Produces: `python3 -I tools/art/names.py [--selftest] <cartella o file>…` → 0 pulito, 1 trovato, 2 cartella assente o vuota o file illeggibile. Stampa solo `file:riga`, e per il nome di un file solo la sua cartella; mai il testo della riga. L'elenco, 21 alternative in ROT13, una per riga, è quello di `docs/memoria/regole.md`, "Cosa non scrivere in questa cartella": chi coordina, dopo, fa chiamare a quella pagina lo script.

- [ ] **Step 1: La prova, prima dello script.** `--selftest`, in una cartella temporanea: per ognuna delle 21 alternative una parola che le corrisponde, alla riga 2 di un file, minuscola e maiuscola (42 casi), e deve uscire **proprio** quella riga; un file pulito con accenti Latin-1 → 0 righe; un nome in un file Latin-1 → 1; un nome nel nome di un file → 1, con la sola cartella; una cartella assente e una vuota → 2. In fondo `OK names: 47 casi`.
- [ ] **Step 2: Lo script.** Libreria standard; l'elenco si decodifica in memoria con `codecs.decode(a, 'rot13')` e si compila su byte, senza badare a maiuscole; un byte 0 vuol dire binario e si salta; si saltano `node_modules`, `out`, `__pycache__`.
  Run: `python3 -I tools/art/names.py --selftest` — Expected: `OK names: 47 casi`.
- [ ] **Step 3: Il passo di `check_art.sh`**, com'è in RS§4.3, con la ragione della forma (i registri della CI sono pubblici) in un commento:

  ```bash
  if ! python3 -I tools/art/names.py --selftest || ! python3 -I tools/art/names.py \
          tools src/main/resources src/main/resources-mc1.20.1 src/main/resources-mc1.21.1; then
      echo "FAIL: un nome dell'elenco (file e riga sopra), o il controllo non ha potuto leggere" >&2; exit 1
  fi
  ```

  Run: `bash tools/check_art.sh` — Expected: `OK art`, nessuna riga dal controllo dei nomi.
- [ ] **Step 4: Il rosso.** Un commento con un nome dell'elenco in `tools/art/swing.py`: `check_art.sh` esce con 1, stampa `tools/art/swing.py:<riga>` e il nome non compare nell'uscita. Lo si toglie (`git diff` vuoto su quel file).
- [ ] **Step 5: README e commit.**

  ```bash
  git add tools/art/names.py tools/check_art.sh tools/README.md tools/art/README.md
  git commit -m "tools: nessun nome di terzi nei generatori e nelle risorse, lo controlla check_art.sh"
  ```

### Task 2: Il generatore ripulito (cancello, passo 1)

Il compito che decide se il resto sta in piedi: il generatore del pacchetto, diviso in moduli e senza ciò che non serve, deve ridare gli stessi pixel (design §14.2, §14.3). Nessun miglioramento: ogni cambio viene dopo, con la sua impronta.

**Files:**
- Create: `tools/art/heavy.py`; `tools/art/heavy_design/__init__.py`, `shapes.py`, `upper.py`, `limbs.py`, `surfaces.py`, `atlas.py`, `export.py`, `materials.py`, `details.py`, `shade.py`, `paint.py`, `wear.py`
- Modify: `tools/art/heavy_placeholder.py` (importa `child_bones` da `heavy_design/export.py`), `tools/art/README.md` (comandi, struttura, "Stesso input, stessi byte" con l'eccezione del flusso di numpy), `tools/README.md` (:3-4, :67-69: il segnaposto resta quello del gioco fino al Task 7)

**Interfaces:**
- Consumes: di `tools/art/exo.py` solo `TOP_BONES`, `FACES`, `mirror_name`, `dumps_json`, `write_png`, `write_text`, senza cambiarlo; `child_bones` e le sue costanti si spostano da `heavy_placeholder.py` in `export.py`, e lo script del segnaposto li importa da lì finché vive.
- Produces: `heavy.py --out <dir>` (obbligatorio, come in `station.py`), che scrive `geo/exoframe_heavy.geo.json`, `textures/entity/exoframe_heavy.png` e `textures/entity/exoframe_heavy_glowmask.png`; `build()`, `paint(model)`, `export.geometry(model)` della tabella; `surfaces.overlaps(model) -> list[str]`, i tre rilevatori del pacchetto.

- [ ] **Step 1: La misura di partenza.** Su una copia del pacchetto, letta prima di eseguirla, `python3 -I` del suo generatore: l'impronta dei pixel del suo atlante e della sua maschera, decodificati, è `5caac925c04597d7` e `a180d51b711839c5`. Se non lo è, la macchina non ha un processore con FMA (RG§5): il task si ferma e lo dice, perché i primi due passi vogliono una CPU così.
- [ ] **Step 2: Il confronto, prima dei moduli.** Uno script usa e getta nella cartella del task: prende la cartella scritta da `heavy.py`, confronta i pixel decodificati con quelli del pacchetto (0 texel diversi) e le ossa cubo per cubo con `exoframe-pesante-completo.geo.json` (0 differenze, salvo identificatore, limiti visibili ed elenco vuoto delle ossa senza cubi), e stampa le tre impronte. Senza `heavy.py` esce con un errore.
- [ ] **Step 3: I moduli**, con le responsabilità e le righe di RG§10.2; muore ciò che elenca RG§10.1 (171 righe: opzioni, rami spenti, geometrie che la mod non usa, anteprime tinte, Pillow). `CUBES` globale diventa `Model.cubes`; gli `assert` diventano `ValueError` con un messaggio; `heavy.py` esce con 1, senza file, se `surfaces.overlaps` trova qualcosa. I rami che segnalano gli errori restano: li prova il Task 4 (quelli che con il modello buono non girano mai sono G:890, 900-903, 911, 938, 965, 1010, 1012 e 1042, con le difese a 179, 266, 1614, 1685, 1765 e 1935-1937; RG§10.1). I nomi dei cubi, per ora, restano quelli del pacchetto.
- [ ] **Step 4: L'esportazione** (§14.5): identificatore `geometry.exoframe_heavy`; limiti visibili 4, 6, [0; 3; 0]; `cubes: []` nelle otto ossa `piece*Leg_s*_n`, e nessuna chiave `cubes` nelle sei `armor*`, che non ne hanno; JSON da `exo.dumps_json`, PNG da `exo.write_png`.
  Run: il confronto dello Step 2 — Expected: 0 texel, 0 differenze, le due impronte del passo 1 e quella delle ossa.
- [ ] **Step 5: I commenti.** Si riscrivono in italiano ASCII, uno per blocco, su che cosa fa il codice. Nessuno dice a che cosa somiglia una parte né rimanda a una tavola: si rileggono a occhio le righe di RS§3.1 e RG§8, blocco per blocco, e il rapporto dice quale commento le sostituisce. Le tre funzioni degli smussi restano, con commenti nuovi (RG§9).
  Run: `python3 -I tools/art/names.py tools` — Expected: nessuna riga, uscita 0.
- [ ] **Step 6: Ripetibile.** Due esecuzioni, una dalla radice e una da un'altra cartella: file uguali byte per byte. `--out` che manca → uscita 2. Tempo e memoria nel rapporto.
- [ ] **Step 7: README e commit.** Il messaggio dice le due impronte.

  ```bash
  git add tools/art/heavy.py tools/art/heavy_design tools/art/heavy_placeholder.py tools/art/README.md tools/README.md
  git commit -m "tools: il generatore della grafica del pesante, ripulito, rifa' i pixel approvati"
  ```

### Task 3: Cella, ombra, occhi, rotto più chiaro, nomi in inglese (cancello, passi 2-6)

Sei commit, uno per cambio, ognuno con la sua impronta (design §14.2-14.4). Alla fine il generatore scrive la grafica approvata; `check_art.sh` lo esegue, ma i file del gioco restano il segnaposto fino al Task 7.

**Files:**
- Modify: `tools/art/heavy_design/paint.py`, `shade.py`, `wear.py`, tutti i moduli che nominano un cubo; `tools/check_art.sh`; `tools/README.md` (la riga di `check_art.sh`, il passo nuovo); `tools/art/README.md`

**Interfaces:**
- Produces: `EYE_RGB = (255, 40, 32)` in `paint.py`, `BROKEN_EYE_RGB = (48, 18, 14)` in `wear.py`, accanto alla tabella `LEVELS` del Task 2; la tabella dei 298 nomi dei cubi del modello, vecchio e nuovo, nel rapporto: la usa il Task 4. I nomi della sezione comune sono fissati.

- [ ] **Step 1: La cella.** La faccia sud della cella, che il Task 2 ha lasciato con il solo colore spento (`paint_cell` in `paint.py`), si dipinge (150 + 100t, 18 + 62t, 12 + 26t), la formula del design §4.4, con il `t` che ha già, e tutti i suoi 84 texel si segnano accesi; il colore spento sparisce. Le sue 84 estrazioni restano dove sono nel flusso (la prima è l'uscita 11 019: `np.random.PCG64(1234).advance(11019)` dà lo stato del generatore in quel punto, e uno script usa e getta lo confronta).
  Run: `python3 -I tools/art/heavy.py --out <dir>` — Expected: le impronte del passo 2; il confronto dice 84 e 84 texel, tutti in x 357-370, y 25-30. Commit: `git commit -m "tools: la cella della schiena del pesante e' accesa"`, con le impronte nel corpo, come i cinque dopo.
- [ ] **Step 2: L'ombra.** In `shade.py` il prodotto di matrici (`@`) si scrive per componenti e la norma con `math.sqrt`; per ogni faccia si scartano i cubi più lontani di `REACH`, la lunghezza dei raggi (RG§5, RS§3.2).
  Run: come sopra — Expected: le impronte del passo 3; 4 texel, righe 317, 509, 701 e 893, colonna 873; meno di 10 secondi di CPU (`user` di `time`: a macchina occupata l'orologio ne può segnare anche cinque volte tanti).
- [ ] **Step 3: Altre macchine.** `OPENBLAS_CORETYPE=Haswell`, `Nehalem` e `Sandybridge` davanti allo stesso comando, e `NPY_DISABLE_CPU_FEATURES` con le istruzioni di RG§5: ogni volta le stesse impronte. Il rosso: con il codice dello Step 1 l'atlante è `dfbf02ca0efba0f3` qui e con `Haswell`, `ca9360f48acdb0c0` con `Nehalem` e `Sandybridge`, che è già quello del passo 3: si confronta una macchina con l'altra, non con il passo 3. Commit: `git commit -m "tools: l'ombra della grafica del pesante non dipende dal processore"`.
- [ ] **Step 4: Gli occhi.** Cambia il colore, non il segno che li dice accesi né le estrazioni della loro base (RG§6). Expected: le impronte del passo 4; 20 texel nell'atlante, 18 nella maschera, tutti sulle facce degli occhi (RS§3.3). Commit: `git commit -m "tools: gli occhi del pesante sono rossi, come nelle immagini approvate"`.
- [ ] **Step 5: Gli occhi rotti.** Nello stato 3 i due texel spenti per usura diventano `BROKEN_EYE_RGB`: stessi texel, nessuna estrazione in più. Expected: le impronte del passo 5; 2 texel, la maschera uguale. Commit: `git commit -m "tools: gli occhi rotti del pesante non brillano"`.
- [ ] **Step 6: Il rotto più chiaro.** Nella tabella `LEVELS` di `wear.py` il moltiplicatore dello stato 3 (`dim`) passa da 0,34 a 0,46; il neutro lo segue da sé, e non cambia altro. Expected: le impronte del passo 6; 40.871 texel nell'atlante, tutti fra le righe 832 e 898, e 3 nella maschera (gli occhi ancora accesi dell'elmo rotto). Commit: `git commit -m "tools: i pezzi rotti del pesante sono meno scuri"`.
- [ ] **Step 7: I nomi.** I nomi dei cubi in inglese, con la tabella della sezione comune, e le 40 parole dei dettagli dipinti rimaste dopo la pulizia, con l'argomento `anello` di `disco`, dove si dichiarano e in `details.py`. I nomi scritti a mano sono 148, più il prefisso `elmo `, 24 formati con numeri o sigle e i 4 passati a `disc_x`: nel modello diventano 298 (RS§3.1). `pieceTorso_decal` e `pieceLeftArm_decal` sono nomi di ossa e restano. Le impronte provano le parole dei dettagli (una dimenticata ferma il generatore), non i nomi dei cubi: per quelli uno script usa e getta confronta i cubi di prima e di dopo, uno per uno e nello stesso ordine, e dice che a nome uguale corrisponde nome uguale, che i nomi distinti sono 298 prima e dopo e che nessuno dei 298 è rimasto in italiano.
  Run: come sopra — Expected: le impronte del passo 6, senza un texel diverso.
- [ ] **Step 8: Il passo di `check_art.sh`**: `heavy.py` in `$tmp/heavy-art`, che vuole uscita 0 e le tre righe del passo 6, scritte accanto al comando; le mostra sempre, e se non sono quelle dice quali aspettava. Fino al Task 7 è la sola guardia dell'atlante. I tre file del gioco si confrontano ancora con il segnaposto. I due rossi: un `raise` messo in `heavy.py`, e `EYE_RGB` cambiato di uno → `FAIL`, uscita 1.
  Run: `bash tools/check_art.sh` — Expected: le tre righe con le impronte del passo 6 e `OK art`. Commit: `git commit -m "tools: i nomi dei cubi del pesante in inglese, e check_art.sh lo rigenera"`. Chi coordina guarda la prima corsa in CI: se lì cade per le impronte, la causa si cerca (§14.3).

### Task 4: I controlli della forma e della pittura, con le prove negative

Ciò che il pacchetto controllava per il suo progetto, riscritto per ciò che serve alla mod (design §14.6). Le regole esatte sono RV§2.2-2.5; il conto accanto a ogni prova è quello misurato là.

**Files:**
- Create: `tools/art/heavy_design/checks.py`
- Modify: `tools/art/heavy.py`, `tools/art/selftest.py` (prove 30-40 e l'elenco in testa), `tools/art/README.md` (:63-83 controlli: la riga :78 sulla luminosità "che non cala" è giusta, è l'elenco dei difetti; :85-124 prove)

**Interfaces:**
- Consumes: `build()`, `paint(model)`, `surfaces.overlaps(model)`; i nomi dei cubi del Task 3.
- Produces: una funzione per regola, e le due che le chiamano tutte, `check(model)` e `check_paint(model, atlas)` (la maschera la prova già `GlowMaskTest`); `SUIT_SCALE = 3.0`, `PILOT_LIFT_PX = 36.0`, ognuna sola sulla sua riga perché un JUnit la legge (Task 7).

- [ ] **Step 1: Le prove**, prima dei controlli, con `@case` e gli `import` dentro la prova. Ognuna, salvo la 40, parte da un `build()` nuovo, mette un difetto e chiama la sola regola che prova, sui cubi che le servono (il solo telaio, quando basta). Perciò `checks.py` ha una funzione per regola (le facce sovrapposte restano in `surfaces.overlaps`), che rende l'elenco dei suoi messaggi, la 36 e la 37 anche quante celle e quanti cubi, e prende ciò che la prova cambia: l'elenco delle ossa (30: `Model` non le ha, le dà `export.bones(model)`; l'osso in meno è l'ultimo), il sollevamento (33), i gradi (34), le aperture tappate (36). I numeri della tabella sono di quella regola: `check` intero ne dà altri (le due strisce della 35 2 invece di 1, perché stanno anche fuori dai quarti; il cubo dritto della 33 anche le facce sovrapposte) e costa uno o due secondi di CPU a chiamata, per una cinquantina di casi. Chi aggiunge un cubo e poi chiama `check`, `export.bones` o `paint` richiama prima `surfaces.cull` e `atlas.pack`: senza, il cubo nuovo non ha rettangoli e si ha un `KeyError`. Ogni prova pretende il messaggio e il numero di problemi:

  | Prova | Difetto → problemi | Senza difetto |
  |---|---|---|
  | 30. ossa | un osso rinominato 1; genitore cambiato 1; perno +0,1 → 1; due ossa scambiate 2; uno in meno 1 | 0 |
  | 31. cubi ruotati | un secondo angolo diverso da zero, messo su un cubo già costruito, 1; il perno fuori dal centro di 0,5 → 1. E i rifiuti che ci sono dal Task 2, ognuno con il suo `ValueError`: un cubo senza volume, uno con due angoli, uno ruotato senza perno, `Model.box` con `sym=True` a x negativa, una parola di dettaglio che non esiste; il loro rosso si vede togliendo il controllo | 0 |
  | 32. griglia dei quarti | un cubo dritto spostato di 0,1 → 1 | 0 |
  | 33. pilota libero | sollevamento 35 → 3, 37 → 1, 48 → 38; un cubo del busto, zona `p1`, (2,75; 17; −0,5)..(3,75; 18; 0,5), girato di 45 gradi su z attorno al suo centro, che entra nel braccio solo con uno spigolo, 1 | lo stesso cubo dritto 0; una lastra del telaio (0,5; 22,95; −1)..(2,5; 23,2; 1), girata di −45 gradi su z attorno al suo centro, sullo spigolo della testa, dove entra solo la scatola allineata, 0 |
  | 34. testa della tuta, girata **in giù**, con il muso che scende: in su e di lato non tocca mai, e un segno sbagliato passerebbe sempre (RV§3.5) | di 25 gradi 1, di 32 → 1 | di 20 gradi 0 |
  | 35. facce sovrapposte che si vedono | una lastra del busto, zona `p2`, x −1..1, y 19,5..20,5, z −5..−4, a filo con il davanti delle due `pettorale bombatura` (nome del pacchetto), 2, una per lato; la stessa larga 0,05 (x 0,95..1) e 0,01 (x 0,99..1) → 1; un cubo del telaio di 0,75 di lato al centro di `cilindro schiena` (nome del pacchetto), girato come lui, poi di 90 e di 180 gradi in più, → 4 ogni volta; una scatola dritta del telaio (3,5; 21,5; 4)..(4,5; 22,5; 4,5), a filo con il capo dietro dello stesso cilindro, 1; tolta `barrel 23.5 M` 1 | lo stesso cubo di 0,625 di lato, girato come il cilindro, → 0 |
  | 36. chiuso | i cinque casi di RV§2.3: nudo senza `cockpit floor`, armato senza i quattro cubi `belt`, armato senza i tre `barrel 17.0 M` escono (tolti uno alla volta, apre solo quello davanti, x −3..3); con le sole aperture con nome tappate no | 8088 celle armato, 7656 nudo |
  | 37. collegato | `antenna knob` alzato di 1 → 1; `back disc` arretrato di 1 → 4 (questi due di un lato solo, senza il gemello specchiato); un braccio in fuori di 1 → 34; tutte le rotazioni con il segno opposto 18, sul telaio nudo | un gruppo solo di 257 cubi |
  | 38. atlante | `atlas.pack(model)`, richiamato dopo aver aggiunto un cubo del telaio largo 260 pixel e, in un altro modello, uno alto 56, che riempie la fascia da solo, si ferma tutte e due le volte con il suo `ValueError`, che dice la misura e le righe della fascia; in un modello già impacchettato, una faccia con il rettangolo di un'altra 1 | 0 |
  | 39. usura | un atlante finto di 1024x1024, con un grigio per stato (200, 160, 120 e 68 nelle quattro fasce di 192 righe, dalla 256 in giù) e una delle undici zone ridipinta nello stato 2 con il grigio dello stato 0 → 1 | 0 |
  | 40. `heavy.py` si ferma | `build` sostituito da uno che aggiunge un cubo del busto, zona `p1`, nella testa del pilota (x ±0,5, y 21..22, z ±0,5) e richiama `surfaces.cull` e `atlas.pack`: le facce sovrapposte restano 0, lo vede solo `check` (con una faccia sovrapposta la prova sarebbe verde da subito: su quelle `heavy.py` si ferma già dal Task 2). Uscita 1, cartella vuota, il messaggio su stderr, la pittura mai chiamata: è ciò che tiene i "meno di 5 secondi" di §14.6, e a macchina occupata l'orologio non lo prova. Poi `build` vero e una pittura tutta a zero: uscita 1, cartella vuota, le undici righe di `check_paint`. Infine ogni regola sostituita da una che segnala il proprio nome: `check` e `check_paint` insieme li riportano tutti, perché le prove 30-39 chiamano le regole da sole e di una dimenticata non si accorgerebbe nessuno | |

  Run: `python3 -I tools/art/selftest.py` — Expected: le prove 30-34 e 36-39 falliscono perché `checks.py` non c'è, la 40 perché `heavy.py` dipinge e scrive lo stesso i tre file. La 35 passa subito, perché `surfaces.overlaps` c'è dal Task 2 e dà già una riga per coppia: il suo rosso si vede togliendo da `overlaps`, a turno, uno dei tre rilevatori, e ogni volta ne cade almeno un caso. Anche la metà della 38 su `atlas.pack` è già vera: il suo rosso si vede togliendo da `Shelf.put`, a turno, una delle due condizioni. I secondi di CPU di `heavy.py` quando sbaglia la forma (§14.6: meno di 5) vanno nel rapporto, non in una prova.
- [ ] **Step 2: `checks.py`** (solo numpy): ossa contro `geo/exoframe.geo.json`; pilota a scala 3 e sollevamento 36 con gli assi separatori, margini 0,5 dalla testa e 0,25 da busto e braccia in pixel del giocatore, tolleranza 1e-6, e lo stesso con testa ed elmo girati di 20 gradi in giù attorno a (0, 24, 0); il riempimento a celle di 0,25 nella scatola x ±7, y 12..28, z ±6, con le due aperture `WINDOW` (−2,25; 16,5; −2,25)..(2,25; 22,5; −1,5) e `FLOOR_GAP` (−2,75; 15,5; −1,5)..(2,75; 15,75; −1,25), che ha accanto la ragione per cui resta (§14.6); il telaio tutto insieme, contatto fra cubi ruotati a 1e-3; le fasce dell'atlante; la regola di `paint.check_wear` sulle undici zone dei pezzi, riscritta: la funzione legge le scatole del telaio di oggi, che i cubi del pesante non hanno (RS§2.4). `surfaces.overlaps` dà già una riga per coppia di facce (Task 2), anche quando due rilevatori vedono la stessa: la prova 35 lo tiene fermo.
- [ ] **Step 3: `heavy.py`** nell'ordine costruire (`build()` toglie le facce nascoste e impacchetta, Task 2), `check`, che guarda anche i rettangoli e chiama `surfaces.overlaps` (`heavy.py` non lo chiama più da sé), dipingere, `check_paint`, scrivere; un messaggio per problema su stderr e uscita 1, anche quando a fermarsi con un `ValueError` è `build()`.
  Run: `python3 -I tools/art/selftest.py` — Expected: tutte le prove passano, al più 15 secondi di CPU più di prima. `python3 -I tools/art/heavy.py --out <dir>` — Expected: le impronte del passo 6.
- [ ] **Step 4: README e commit.**

  ```bash
  git add tools/art/heavy_design tools/art/heavy.py tools/art/selftest.py tools/art/README.md
  git commit -m "tools: i controlli della forma e della pittura del pesante, con undici prove negative"
  ```

### Task 5: Le correzioni rimandate agli script di prova

Tre difetti piccoli che la 4p-2 ha lasciato al primo compito che apre gli script (design §13, §14.9; RP§7): un salvataggio del mondo che fallisce, un server morto e un registro vecchio non li vedeva nessuno, e una variabile rimasta nell'ambiente faceva dire `OK` a quattro sequenze senza avviare nulla.

**Files:**
- Modify: `tools/client/client_shot.sh` (:389, :648-653, :782), `m3a_shots.sh` (:33), `m3b_shots.sh` (:50), `m3c_shots.sh` (:59), `m3c_rules_shots.sh` (:80), `m3c2_shots.sh` (:46); `tools/client/README.md` (:60, :328, :344, :360 di oggi); design del pesante §13, la voce sugli script

- [ ] **Step 1: Il rosso, con programmi finti**, su una copia usa e getta che non entra nel repository: `gradlew` nella radice della copia e `tools/client/rcon.py` al posto dei veri, perché lo script li chiama per percorso e non dal `PATH`; `import` e `xdotool` davanti nel `PATH`. In (a) il server finto scrive la riga ERROR un decimo di secondo dopo la risposta, come quello vero: scritta prima, lo `sleep 1` non lo proverebbe nulla. Oggi: (a) una riga ERROR della mod scritta quando arriva `save-all flush` → uscita 0; (b) un server che muore prima dei tre scatti finali → uscita 0 e tre scatti salvati; (c) una build che fallisce → nella cartella c'è il `server.log` di prima; (d) con `EXO_SHOT_STEPS_ONLY=true` e senza EULA, `m3a`, `m3b`, `m3c_rules` e `m3c2` → `OK` e uscita 0, `m3c` → uscita 1 perché manca un log.
- [ ] **Step 2: I tre punti di `client_shot.sh`**: prima di `check_log.py`, `checked "save-all flush" || fail "dopo gli scatti il server non risponde o non riesce a salvare il mondo"` e poi `sleep 1`, con la ragione (la riga dell'errore arriva nel log 60-110 ms dopo la risposta); in `alive`, `kill -0 "$spid" 2>/dev/null || fail "il server si e' fermato prima di $1 (vedi $out/gradle-server.log)"`; accanto alla pulizia iniziale, `rm -f "$sdir/logs/latest.log" "$cdir/logs/latest.log"`.
- [ ] **Step 3: La variabile** nell'`unset` che le cinque sequenze hanno già, con mezza riga nel commento.
  Run: di nuovo i quattro casi — Expected: (a) uscita 1 e la riga in `log-check.txt`; (b) uscita 1 al primo scatto, nessuno salvato; (c) nessun `server.log`; (d) uscita 2 in tutte e cinque.
- [ ] **Step 4: Due corse vere**, `m3c2_shots.sh` su `1.21.1-neoforge` e su `1.20.1-forge`: `save-all flush` non è mai passato da `checked`. Expected: `OK <variante>`, e in `rcon.log` la risposta al salvataggio.
- [ ] **Step 5: I testi** del README che dicevano il contrario, le cause dell'uscita 1 (:342, e la testata di `client_shot.sh`, :116-117: anche il server che si ferma prima di un passo o di uno scatto e il mondo che non si salva), ciò che lo script controlla (:346: anche il server vivo), quando un comando ferma l'esecuzione (:62, come nelle regole comuni di questo piano), la riga in "Cosa non copre" (l'uscita del giocatore e l'arresto del server non li guarda nessuno), la voce di §13. Commit:

  ```bash
  git add tools/client docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md
  git commit -m "tools, client: gli script di prova guardano il salvataggio del mondo e il server fino in fondo"
  ```

### Task 6: Il riferimento calcolato, e il telaio di oggi confrontato pixel per pixel

Lo strumento che dice se lo schermo mostra ciò che c'è nei file (design §14.9). Prima si prova su ciò di cui si sa già il risultato, il telaio di oggi, 0 pixel diversi, e il segnaposto, 11 in una riga sola dove due sue scatole stanno sullo stesso piano, sulle quattro varianti (RP§2.5). Da qui in poi `oggi` fa la guardia al telaio di oggi. La ricetta, punto per punto, è RP§2.6.

**Files:**
- Create: `tools/client/suit_reference.py`
- Modify: `tools/client/m4p1_shots.sh` (il controllo `oggi`, `REF_MAX=20`, i controlli da 16 a 17 con il loro commento, la testata), `tools/client/README.md` (tabella di `m4p1`, le misure, "Cosa non copre"), `tools/README.md` (strumenti e prove)

**Interfaces:**
- Consumes: la geometria, l'atlante e la maschera delle due corporature, dal repository; numpy di `tools/art/requirements.txt`; le PNG lette con `convert <file> rgba:-`.
- Produces, con le uscite di `arm_measure.sh` (0 misurato, 2 argomenti, file illeggibile o numpy che manca, con il comando per installarlo):
  - `suit_reference.py compare <scatto> <sfondo> --camera X,Y,Z,IMBARDATA,INCLINAZIONE --suit <tuta>… [--rect LxA+X+Y] [--out <png>]` → `pixel=<della tuta nel riferimento> sbagliati=<n> riquadro=<LxA+X+Y dei sbagliati>`; `--out` scrive l'immagine del riferimento, per guardarla quando un controllo cade;
  - `suit_reference.py lights <scatto> --camera … --suit <tuta>… [--rect …]` → `attesi=<n> luci=<n> fuori=<n> mancanti=<n>`: i pixel del riferimento presi da un texel acceso che la misura `luci` vedrebbe, quelli che vede nello scatto, quelli visti lontano da un pixel atteso, quelli attesi e non visti;
  - `<tuta>` è `<heavy|standard>:X,Y,Z:IMBARDATA:<bare|armed>:<stato 0-3>:<on|off>`. X,Y,Z sono i piedi, per la tuta e per chi guarda, come nel `/tp` della sequenza.
- Un pixel è sbagliato se nessuno dei nove vicini nell'altra immagine ha il suo colore entro il 4 % (la soglia di `arm_measure.sh`), nei due versi; `fuori` e `mancanti` hanno la stessa tolleranza dei nove vicini.

- [ ] **Step 1: Le prove, prima dello script.** `--selftest`, su una tuta piccola scritta nella cartella temporanea (ossa del telaio e di due pezzi, un cubo ruotato su x e uno su z, due texel accesi): la scena giusta contro sé stessa dà 0; ognuno dei guasti di RP§2.4 ne dà più di `REF_MAX` (angoli opposti; solo z opposto; gambe a ±2; atlante spostato di un texel; colori dei pezzi scambiati; niente passata delle luci; luci spente non scurite; scala 2,95; stato 3 come stato 0; occhi di un altro colore). In fondo `OK suit_reference: N casi`. Rosso: con `compare` che risponde sempre 0 cadono tutti i guasti.
- [ ] **Step 2: Lo script**, secondo RP§2.6: luce del posto 251/255 di giorno, 252/255 per la passata accesa; niente ordine di disegno, la faccia più vicina vince.
- [ ] **Step 3: Contro il gioco.** Sugli scatti delle corse finali della 4p-2, che dà l'incarico: `piazzato-oggi` contro `vuoto`, camera `0.5,-60,-8.5,0,0`, tuta `standard:0.5,-60,0.5:180:armed:0:on`; e `piazzato-pesante` con `heavy`. Expected, sulle quattro varianti: per il telaio di oggi `pixel=12762 sbagliati=0`; per il segnaposto `sbagliati=11`, `pixel` 25 818 sulle due 1.20.1 e 25 822 sulle due 1.21.1.
- [ ] **Step 4: Il controllo `oggi`** fra i `checks` di `m4p1_shots.sh`. Se numpy manca, la sequenza lo dice prima di avviare il gioco.
  Run: `M4P1_SOLO_CONTROLLI=1` sulle quattro cartelle salvate — Expected: quattro volte `OK`, 17 controlli.
- [ ] **Step 5: Il rosso.** L'atlante del telaio di oggi spostato di un texel, non committato → `oggi` `KO` con migliaia di pixel, gli altri sedici `OK`; rimesso, `OK`.
- [ ] **Step 6: README e commit.**

  ```bash
  git add tools/client/suit_reference.py tools/client/m4p1_shots.sh tools/client/README.md tools/README.md
  git commit -m "tools, client: un riferimento calcolato, e il telaio di oggi confrontato pixel per pixel"
  ```

### Task 7: La grafica nel gioco

I tre file del generatore al posto del segnaposto, che sparisce con il suo script e il suo test (design §14.5, §14.7).

**Files:**
- Create: `test/art/HeavyGeometryTest`
- Delete: `tools/art/heavy_placeholder.py`, `test/art/HeavyPlaceholderGeometryTest`
- Modify: `geo/exoframe_heavy.geo.json`, `textures/entity/exoframe_heavy.png`, `textures/entity/exoframe_heavy_glowmask.png`; `tools/check_art.sh` (:7-8, :61-84, il passo del Task 3); `test/art/GlowMaskTest`, `test/client/PilotPoseTest`, `test/client/SuitScaleTest`
- Modify, solo testi che dicono "segnaposto" (§14.14): `README.md` della radice (:11, :31), `compat/impl/client/SuitRendererImpl` (:231-234), `test/client/FirstPersonArmTest` (:49), `test/client/PilotPoseTest` (:38, :202), `test/art/GlowMaskTest` (:19, :37), `tools/README.md` (:3-4, :16, :67-69), `tools/art/README.md` (RS§3.7, le righe di oggi :31-43, :126-130, :239-257, :275-283 e :359-390; non :285-336, perché il visore delle anteprime non cambia, e `--out` è obbligatorio), `docs/compat.md` (:209-210, :217, :295, :296). I numeri del braccio in `HudLayoutTest` (:71, :125, :486) e in `FirstPersonArmTest` (:66) sono già quelli della geometria vera e non si toccano (RJ§1.1)

**Interfaces:**
- Consumes: `heavy.py --out`, `checks.SUIT_SCALE`, `checks.PILOT_LIFT_PX`.
- Produces: la cartella con gli scatti di `m4p1` e `m4p2` su `1.21.1-neoforge`, che serve al Task 8.

- [ ] **Step 1: `HeavyGeometryTest`**, tredici prove, con i numeri di RJ§2.4 e le quattro scatole di RV§2.6:

  | Prova | Che cosa pretende |
  |---|---|
  | `bonesAreTheModsWithTheirPivotsAndNoRotation` | 86 ossa con nomi, padri, perni e ordine di `exoframe.geo.json`, nessuna ruotata; identificatore `geometry.exoframe_heavy` |
  | `rotatedCubesTurnAboutTheirOwnCentre` | 116: `frameBody`, ogni braccio e ogni gamba del telaio 4; per stato `pieceHelmet` `p1` 2 e `p2` 6, `pieceTorso` `p2` 6, ogni gamba `p2` 5; un asse solo, perno al centro entro 0,001; fra destra e sinistra l'angolo su x uguale, quello su z opposto |
  | `rotationSignMatchesTwoHandWrittenVertices` | i due vertici di RJ§2.4, punto 3 |
  | `atlasIs1024AndEveryUvStaysInside` | |
  | `stateCopiesShareGeometryAndShiftTheUv` | stessi cubi; UV dello stato k più in basso di 192k righe |
  | `leftAndRightAreMirrored` | entro 0,001 |
  | `everyBoneFillsItsEnvelope` | la tabella `ENVELOPES`, con le rotazioni, entro 0,001 |
  | `atlasRegionsHoldTheirOwnPatches` | telaio righe 0-223, decalcomanie 224-255 (due, 14x14, trasparenti), stato s da 256 + 192s; 4763 toppe, 2602 usate due volte, nessuna sovrapposta |
  | `cellFaceIsLitBehindTheSlats` | `frameBody` 22 a (357, 25), 14x6, tutto acceso; dietro ha solo le sei lamelle 23-28 |
  | `handAndForearmKeepTheGripFree` | mano di 12 cubi, quelli che il taglio a y 14,25 prende: la loro cima è a 14, il primo cubo escluso finisce a 14,5; un solo pezzo vi entra, `p2` 6, di 0,25 nel pollice; davanti dell'avambraccio dei pezzi a z −2,75 |
  | `pilotBoxesStayClear` | le quattro scatole del pilota (scala 3, sollevamento 36) con margine 0,5 alla testa e 0,25 a busto e braccia: nessun cubo, nemmeno con l'ingombro |
  | `windowShowsThePilotUntilTheTorsoClosesIt` | quattro sbarre (`frameBody` 0-3), 17,75 pixel quadrati liberi; con `p1` e `p2` del torso insieme, 0 |
  | `lightStaysOffRotatedAndPaintedCubes` | nessun texel acceso su cubi ruotati né su ossa `p1`, `p2`, `decal` |

  Run: `./gradlew --console=plain :1.21.1-neoforge:test --tests '*HeavyGeometryTest'` — Expected: con i file del segnaposto cadono otto prove: `rotatedCubesTurnAboutTheirOwnCentre`, `rotationSignMatchesTwoHandWrittenVertices`, `stateCopiesShareGeometryAndShiftTheUv`, `everyBoneFillsItsEnvelope`, `atlasRegionsHoldTheirOwnPatches`, `cellFaceIsLitBehindTheSlats`, `handAndForearmKeepTheGripFree`, `windowShowsThePilotUntilTheTorsoClosesIt`. Le altre cinque passano anche sul segnaposto: si vedono rosse dopo lo Step 3, sui file veri, con un difetto messo in un file, uno alla volta, e poi tolto rifacendo i file con `heavy.py --out`. `bonesAreTheModsWithTheirPivotsAndNoRotation`: il perno di `frameHead` spostato di 0,1; `atlasIs1024AndEveryUvStaysInside`: la faccia della cella, larga 14 texel, con la UV a x 1020 (su una faccia larga 4 texel o meno la prova resterebbe verde); `leftAndRightAreMirrored`: un cubo di `pieceLeftArm_s0_p1` spostato di 0,01 in x; `pilotBoxesStayClear`: la prima sbarra della finestra, `frameBody` 0, arretrata di 1,5 verso il pilota; `lightStaysOffRotatedAndPaintedCubes`: un texel acceso nella maschera su una toppa di `pieceTorso_s0_p2`. Con qualche difetto cade anche un'altra prova: conta che cada quella nominata.
- [ ] **Step 2: Le altre tre.** `GlowMaskTest.brokenEyesAreNotRed`: nessun texel dell'elmo fuori dalla maschera è rosso per la regola di `luci` (r oltre 0,2, g e b sotto 0,45 r). `SuitScaleTest.heavyMatchesTheArtGenerator`: `SUIT_SCALE` e `PILOT_LIFT_PX` di `heavy_design/checks.py`, letti con la stessa espressione di `matchesTheArtGenerator`, sono `BuildLook.HEAVY.scale()` e `pilotRaisePx()`. `PilotPoseTest.heavyGripFallsInsideTheHeavyHand`: nessun cubo della mano è ruotato, perché il suo conto ignorerebbe la rotazione.
  I rossi si vedono dopo lo Step 3, sui file veri, uno alla volta, e poi si tolgono. `brokenEyesAreNotRed`: al posto dell'atlante uno di prova scritto con `BROKEN_EYE_RGB = (81, 13, 10)`; il messaggio nomina i texel, (346, 898) e (347, 898). Prima dello Step 3 resterebbe verde anche così, perché le facce dell'elmo del segnaposto non arrivano a quei due texel. Le altre due nascono verdi: `heavyMatchesTheArtGenerator` cade con `SUIT_SCALE = 2.9` in `checks.py`, poi con `PILOT_LIFT_PX = 35.0`; `heavyGripFallsInsideTheHeavyHand` con una `rotation` data a un dito di `frameRightArm` nel file della geometria.
- [ ] **Step 3: I file.** `python3 -I tools/art/heavy.py --out src/main/resources/assets/redstone_exoframes` → le impronte del passo 6. Via lo script del segnaposto e il suo test. `check_art.sh` rifà i tre file con `heavy.py` in `$tmp` e li confronta con quelli committati (`cmp` per il JSON, `compare_png.py` per le PNG); il messaggio di FAIL dice come rigenerarli. Le tre righe di `heavy.py` con le impronte si vedono sempre, come dal Task 3 (§14.6), anche quando tutto torna: così il registro della CI dice ogni volta se lì l'atlante è lo stesso. Le impronte attese, scritte accanto al comando nel Task 3, si tolgono: da qui il confronto è con i file committati. Il rosso: un texel cambiato in una PNG → `FAIL`.
  Run: `bash tools/check_art.sh` — Expected: `OK art`.
- [ ] **Step 4: Build, JUnit (sei più di prima), jar** (circa 300 KB più grandi l'uno), test in mondo.
- [ ] **Step 5: Nel client vero, guardata.** `m4p1_shots.sh` e `m4p2_shots.sh` su `1.21.1-neoforge`, nella cartella che dà l'incarico. Expected: `m4p2` tutto `OK`; in `m4p1` cadono **solo** `sagoma` (152x224+404+123), `criteri`, `mancino` e `cella`, per la grafica, e `indossato` (righe 234 e 459) e `finestra`, che cadono già dalla telecamera del Task 9: sono le soglie che il Task 8 riscrive (RP§1.1); `oggi` e `telecamera` `OK`. `cella` cade per 78 pixel color rame degli avambracci, che di giorno la misura `luci` prende per rossi e che stanno sul filo della regola: un livello di colore in più o in meno (l'arrotondamento) li porterebbe a 14 o a 98, e con 14 passerebbe (RP§1.3). Se è `OK` non è un difetto: il rapporto dice quanti sono. Un altro `KO` è un difetto. Si guardano `piazzato-pesante`, `cella-giorno`, `cella-buio`, `finestra`, `torso`, `braccio-pesante`, `mappa`, i tre `pugno-*`, `anteprima-*`: la tuta delle immagini approvate, senza facce che sfarfallano, il pilota nella finestra.
- [ ] **Step 6: I testi e il commit.** Dopo, `grep -rn 'heavy_placeholder\|HeavyPlaceholder' src tools docs/compat.md README.md` non trova nulla, salvo le due sequenze e il loro README, che sono del Task 8.

  ```bash
  git add -A src tools/art tools/check_art.sh tools/README.md docs/compat.md README.md
  git commit -m "la grafica vera del pesante nel gioco, al posto del segnaposto"
  ```

### Task 8: Le misure della grafica nelle due sequenze

Le soglie che la grafica e la telecamera spostano, con i loro testi (RP§1, RC§5.4, design §14.9). Nessuna corsa nuova: gli scatti sono quelli del Task 7, più quelli della 4p-2 per il rosso.

**Files:**
- Modify: `tools/client/m4p1_shots.sh` (costanti della tabella comune; `cella`, :728-742; i testi di RP§1.4), `tools/client/m4p2_shots.sh` (:169-170, :182, :187, :190), `tools/client/README.md` (:242-273, :350-362)

- [ ] **Step 1: `cella`.** Di giorno la misura si prende in `CELL_RECT`, come fa `luci-giorno` in `m4p2`: sotto gli avambracci gli anelli color rame contano per `luci` (78 pixel, RP§1.3). Al buio resta su tutto lo scatto, così prova anche che non si accende altro.
- [ ] **Step 2: Le costanti**, tutte quelle della tabella comune con un 8, dal misurato della cartella del Task 7, con la regola della metà; la tabella comune dice che cosa aspettarsi. Se un numero misurato è lontano da quello calcolato (più di due righe o colonne, più del 5 % di un conteggio) si cerca il perché prima di scriverlo. `SAME_FACTOR` resta 20, e il suo commento, che chiede di rimisurare con la grafica vera, si riscrive con ciò che danno gli scatti del Task 7: i pixel del braccio del gioco (`base-prima` contro `base-senza`, 18 075) fuori dalla sagoma della tuta, con i pezzi (`braccio-pesante` contro `tuta-senza`) e nuda (`braccio-nudo` contro `nudo-senza`). Se il braccio del gioco si disegnasse insieme, almeno quelli resterebbero uguali: sul segnaposto sono 28 e 1419 contro i 903 ammessi, quindi quel guasto lo ferma di sicuro `nudo`.
  Run: `M4P1_SOLO_CONTROLLI=1` e `M4P2_SOLO_CONTROLLI=1` su quella cartella — Expected: `OK`, 18 e 6 controlli.
- [ ] **Step 3: Il rosso**, senza client: gli scatti della 4p-2, con il segnaposto e la telecamera a 4 blocchi, contro le costanti nuove → in `m4p1` cadono `sagoma` (cima a 120 contro 123), `criteri` e `mancino` (18 pixel più larghi), `indossato` (cima a 215 contro 234) e, perché quei registri sono di prima, `telecamera` e `visuale`. `finestra` e `cella` guardano solo dentro un riquadro e lì passano: la loro prova resta il guasto vero (RP§1.1). `m4p2` resta `OK`, 6 controlli: il segnaposto dà 6835 pixel a 90 gradi e 9940 fra 0 e 180, sopra le soglie nuove, e un riquadro più basso di una riga, dentro `ROW_TOL`; i rossi di quei controlli sono quelli della 4p-2.
- [ ] **Step 4: I testi.** Via le misure e le ragioni del segnaposto: "grigio e intero", il busto pieno, la visiera che nessuna misura vede. Quelli della tuta addosso, in `m4p1_shots.sh` (:47-50, attorno alle costanti) e nel README (:247, :249, :250): anche la voce `indossato` (:165-172), perché a 6 blocchi il pesante disegnato a 2,75 dà un rapporto di 0,87 e non di 1,20, il disegno di oggi con la grandezza del pesante circa 0,6 e non 0,73, e la testa senza il limite dei 20 gradi porta la cima alla riga 238, 4 sotto quella di `WORN_RECT`; e le prove fatte con gli scatti a 4 blocchi (il fondo a 539, la cima a 220), che con le costanti nuove non provano più nulla. Nella voce di `oggi`, testata e README, si aggiunge che cosa non vede: è una vista sola, da davanti e di giorno, quindi né la passata delle luci che manca né il dietro del telaio. Il commento di `RED` nelle prove di `suit_reference.py` si riscrive senza il segnaposto. Dopo, `grep -n -i 'segnaposto\|HeavyPlaceholder' tools/client/*.sh tools/client/*.py tools/client/README.md` trova solo ciò che non parla della grafica del pesante: i segnaposto negli slot dell'armatura (`m3b_shots.sh`, la testata di `m4p1_shots.sh`, il README), la vignetta della 4c (`m4c_shots.sh`, il README) e il segnaposto da lanciare fuori dall'inventario (README, "Cosa non copre").
- [ ] **Step 5: Commit** — `git commit -m "tools, client: le soglie del pesante misurate sulla grafica vera"` con `git add tools/client`.

### Task 9: La telecamera più lontana

Risposta 9 del proprietario (design §14.8). Un moltiplicatore sulla distanza che il gioco chiede, prima dei raggi che la accorciano nei posti stretti; con 1 non fa nulla.

**Files:**
- Create: `client/SuitCamera`, `mixin/client/CameraDistance120Mixin`, `mixin/client/CameraDistance121Mixin`, `test/client/SuitCameraTest`
- Modify: `client/BuildLook`, `client/AimLog`; `test/client/BuildLookTest`, `AimLogTest`, `PilotPoseTest` (:224, un `BuildLook` scritto a mano); `src/main/resources-mc1.20.1/redstone_exoframes.mixins.json` e `resources-mc1.21.1/` (sesta voce di `client`); `build.gradle.kts` (:205-213, la classe dell'altra versione fuori dalla compilazione, come `otherSizeMixin`); `tools/check_jars.sh` (controllo e2, da :115); `tools/client/m4p1_shots.sh`, `client_shot.sh` (:104-112), `shot.init.gradle` (:7), `tools/client/README.md`; `docs/compat.md` (:269 `cameraFactor` nell'elenco dei numeri di `BuildLook`; :257, dove la riga `Camera dist=` non si aggiunge a quelle che aggancia `AimLog.register()`: la scrive `SuitCamera` quando il mixin lo chiama; "Mixin", con i cinque tipi di :285 e i nomi rimappati di :315; "Configurazione"; i bersagli verificati; una riga nella tabella degli agganci senza evento comune, :362-364; "Limiti noti")

**Interfaces:**
- Produces: `cameraFactor` (`STANDARD` 1, `HEAVY` 1,5) in coda a `BuildLook`; `SuitCamera.onDistance(Entity, double)`, sul modello di `SuitFov`: un `Player` → `forBuild(SuitSize.build(player), distance)`, ogni altra entità → `distance`; una `RuntimeException` va nel log una volta e vale il numero del gioco; il risultato passa ad `AimLog.cameraDistance`, che scrive solo con la proprietà di sviluppo.
- I due mixin, sottili, sul primo argomento di `getMaxZoom` dentro `setup`, senza `index`: `getMaxZoom` ha un argomento solo e Mixin lo trova dal tipo, anche quando un'altra mod ha sostituito quella chiamata; con `index = 0`, sul Mixin 0.8.5 di Forge, in quel caso fallirebbe (RC§2.1). Fra la distanza e `getMaxZoom` c'è un'altra chiamata solo su NeoForge, quella del suo evento:

  ```java
  @Mixin(Camera.class)
  abstract class CameraDistance120Mixin {
      @ModifyArg(
              method = "setup(Lnet/minecraft/world/level/BlockGetter;Lnet/minecraft/world/entity/Entity;ZZF)V",
              at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getMaxZoom(D)D"))
      private double exoframes$cameraDistance(double distance) {
          return SuitCamera.onDistance(((Camera) (Object) this).getEntity(), distance);
      }
  }
  ```

  Su 1.21.1 il bersaglio è `getMaxZoom(F)F`, il metodo prende e rende `float`.

- [ ] **Step 1: I JUnit.** `SuitCameraTest.gamesDistanceStaysWithoutAHeavySuit`: senza corporatura e con `STANDARD`, 4, 2 e 11 tornano uguali al bit. `SuitCameraTest.heavyMultipliesWhatTheGameAsks`: 4 → 6, 2 → 3, 8 → 12. `AimLogTest.cameraCarriesTheDistance`: `Camera dist=6.0000`, anche con `Locale.ITALY`, nella forma di `viewCarriesTheModifier`. `BuildLookTest`: 1 e 1,5 nelle due prove che ci sono. Rosso: non compila; poi, con il fattore del pesante a 1, `4.0` invece di `6.0` in `heavyMultipliesWhatTheGameAsks`, e cade `BuildLookTest`. Le altre due con quel fattore passano e si vedono rosse con un difetto loro, poi tolto: `gamesDistanceStaysWithoutAHeavySuit` con `cameraFactor` di `STANDARD` a 1,5; `cameraCarriesTheDistance` con il testo formattato senza `Locale.ROOT` (`6,0000` in italiano).
- [ ] **Step 2: Il codice**, i due mixin, `build.gradle.kts`, le due configurazioni. Le Javadoc di `AimLog` dicono quattro righe, non tre.
  Run: build — Expected: tre JUnit più di prima (505).
- [ ] **Step 3: `check_jars.sh`** (e2). `CLIENT` dipende dalla versione, come `size_mixin`: le cinque classi di oggi più `client.CameraDistance120Mixin` o `client.CameraDistance121Mixin`. In `TARGETS` i bersagli `setup(` e `getMaxZoom(` su NeoForge, `m_90575_(` e `m_90566_(` su Forge, `method_19321(` e `method_19318(` su Fabric. In `MOJANG` anche `setup(` e `getMaxZoom(`: senza, il jar di NeoForge cade con "nomi Mojang attesi nelle annotazioni", e negli altri tre un nome non rimappato cade comunque, perché manca quello atteso in `TARGETS`, ma senza la riga che ne dice il motivo. La classe della telecamera dell'altra versione non sta nel jar: un controllo accanto a quello di `other_size_mixin`, che guarda solo la grandezza. Il commento di (e2) dice sei classi, non cinque. Il rosso: una voce tolta dalla configurazione di 1.20.1 → `FAIL`.
- [ ] **Step 4: `telecamera` in `m4p1_shots.sh`.** Il passo 6 della C diventa: il pesante a 0 RE, all'aperto, in terza persona; poi in spettatore su un supporto; poi di nuovo sé stesso; poi il telaio di oggi.

  ```bash
  steps_c+=("execute as $u run exoframe debug energy 0" "@attendi 2" "tp $u 40.5 -60 -20.5 0 15" "$F5" "@attendi 2"
      'summon minecraft:armor_stand 40.5 -60 -12.5 {Tags:["visto"]}' "@attendi 1" "gamemode spectator $u"
      "spectate @e[type=minecraft:armor_stand,tag=visto,limit=1] $u" "@attendi 2" "gamemode survival $u"
      "tp $u 40.5 -60 -20.5 0 15" "@attendi 2" "$W off" "@attendi 2" "$W scrap" "@attendi 2" "$W off" "@attendi 2"
      "$F5" "$F5")
  ```

  Il controllo, nella forma di `visuale`, vuole l'intero elenco delle righe `Camera dist=`. `VIEWS` diventa `1.0000 1.1000 1.0000 0.9250 1.0000`: in spettatore si vola, e il gioco allarga di un decimo. I controlli sono 18.
- [ ] **Step 5: Nel client vero.** Le costanti della tuta addosso in terza persona non si toccano: le misura il Task 8, sulla grafica vera. I testi che diventano falsi sì: "Non prova" nella testata di `m4p1_shots.sh` (:288) e nel README (:265), dove la visuale in volo ora si guarda, da spettatore; il numero dei controlli.
  Run: `m4p1_shots.sh 1.21.1-neoforge`, poi `1.20.1-forge` — Expected: 18 controlli, sedici `OK` e due `KO` attesi, `indossato` (con il segnaposto righe 232 e 459) e `finestra`; `Camera dist=` `6.0000 4.0000 6.0000 4.0000`; nessuna riga nuova nei log. Le due classi sono diverse: servono tutte e due le corse.
- [ ] **Step 6: Il rosso nel client**: `cameraFactor` del pesante a 1, non committato, su `1.21.1-neoforge` → `telecamera` `KO` con `4.0000`, mentre `indossato` e `finestra` tornano `OK`, perché le loro costanti sono ancora quelle di 4 blocchi: così si vede che i due `KO` di prima erano della telecamera e di niente altro. Rimesso.
- [ ] **Step 7: I documenti e il commit.** `docs/compat.md`, "Limiti noti": un'altra mod che riscrive `Camera.setup` ferma il client all'avvio con un errore che nomina il mixin; una che moltiplica anche lei si somma.

  ```bash
  git add -A src build.gradle.kts tools/check_jars.sh tools/client docs/compat.md
  git commit -m "nel pesante la telecamera in terza persona sta una volta e mezza piu' lontana"
  ```

### Task 10: Il pilota accovacciato scende con la tuta

Accovacciandosi la tuta, disegnata tre volte più grande, scende tre volte tanto, e la testa del pilota le esce dal collo (design §14.13, RV§5). Il rimedio: accovacciato, il pilota si muove rigido con il busto della tuta.

**Files:**
- Modify: `client/BuildLook`, `client/PilotPose`, `client/SuitLayer`; `test/client/PilotPoseTest`, `BuildLookTest`; `docs/compat.md` (:259 `SuitLayer`, che oltre al sollevamento annulla lo spostamento; :263 `PilotPose`; :269 l'elenco dei numeri di `BuildLook` e di chi li legge; :295 la traslazione di `onScale` e ciò che `SuitLayer` annulla; :296 la formula di `handShiftPx`, che accovacciati nel pesante toglie lo spostamento); `tools/client/m4p1_shots.sh` (esecuzione A, `shots_a`, controllo), `tools/client/README.md`

**Interfaces:**
- Produces: `crouchDownPx`, `crouchBackPx` in coda a `BuildLook` (`STANDARD` 0 e 0; `HEAVY` 4,931f e 5,753f); i quattro metodi di `PilotPose` della tabella comune. `crouchShiftPx` rende `(0; giù; indietro)` nello spazio del modello del giocatore, o zero. `applyCrouch` lo somma, `undoCrouch` lo toglie; con zero non toccano il `PoseStack`. `handShiftPx` con `crouching` toglie lo spostamento da quello di oggi.
- Chi li chiama: `PilotPose.onScale`, dopo `raise`, con `player.isCrouching()`; `SuitLayer.render`, un `pushPose`, `undoCrouch`, `SuitDraw.draw` com'è, `popPose`; `onBeforeHand`. `SuitDraw` non si tocca.

- [ ] **Step 1: I JUnit** in `PilotPoseTest`:
  - `crouchedPilotKeepsItsPlaceInTheSuit`: con i numeri del gioco (busto girato di 0,5 radianti e giù di 3,2; testa giù di 4,2; braccia di 3,2), nel sistema del busto della tuta, che scende di 3 volte tanto, gli otto vertici del busto del pilota stanno dov'erano in piedi entro 0,02 pixel (0,016 vengono da `SuitDraw.FEET_Y`, che è 1,501), i perni di testa e braccia entro 1,01, perché il gioco non li gira con il busto. Senza lo spostamento un vertice è a 7,58;
  - `crouchedHandShiftKeepsTheGrip`: per le due mani, spostamento del pilota più quello dell'oggetto è uguale a quello dell'oggetto senza lo spostamento, entro 1e-4;
  - `crouchShiftIsUndoneForTheSuit`: dopo `applyCrouch` e `undoCrouch` la matrice è quella di prima entro 1e-6; con `STANDARD`, accovacciato o no, e con `HEAVY` in piedi, il `PoseStack` resta uguale al bit.

  Rosso: non compila; poi, con i due numeri a zero, circa 7,58 pixel nella prima prova. `crouchShiftIsUndoneForTheSuit` chiede anche che dopo il solo `applyCrouch`, con `HEAVY` accovacciato, la matrice sia spostata di (0; 4,931/16; 5,753/16) entro 1e-6: senza questa riga due metodi che non fanno nulla passerebbero, con la riga i numeri a zero fanno cadere anche lei. `crouchedHandShiftKeepsTheGrip` con i numeri a zero passa: si vede rossa con `handShiftPx` che ignora `crouching`; `crouchShiftIsUndoneForTheSuit` si vede rossa anche con `undoCrouch` che somma invece di togliere. I difetti poi si tolgono. In `BuildLookTest`: 0 e 0 per `STANDARD`, 4,931 e 5,753 per `HEAVY`, nelle due prove che ci sono.
- [ ] **Step 2: Il codice**, con le righe di `docs/compat.md`. Aprendo `PilotPose`, via i metodi senza chiamanti: `raise(PoseStack)`, `beforeHandTransform` e `afterHandTransform` senza `BuildLook` (riporto della 4p-1).
  Run: build — Expected: tre JUnit più di prima. Commit: `git add -A src docs/compat.md && git commit -m "accovacciandosi nel pesante il pilota scende con la tuta"`. Qui finisce la prima metà, che non aspetta la grafica; il resto viene dopo il Task 8.
- [ ] **Step 3: `accovacciato` in `m4p1_shots.sh`**, in due viste del telaio nudo, nel passo 7 della A. Di fronte, con la telecamera di `finestra`, dopo il `"$VIS"` che segue `finestra-invisibile` e prima di `"$W heavy scrap"` (prima di quel `"$VIS"` il pilota è ancora invisibile, e un secondo `effect clear`, senza un effetto da togliere, fallisce e ferma la corsa); da dietro e guardando 30 gradi in giù in coda al passo, al posto di `"$F5" "$F1" "$W off"`: fino a 15 gradi da dietro non si vedrebbe nulla nemmeno con il difetto (RP§5). I controlli sono 19:

  ```bash
  "@tieni shift 4 china-fronte 3" "$INV" "@attendi 1" "@tieni shift 4 china-fronte-invisibile 3" "$VIS"
  ```

  ```bash
  "$W heavy bare" "tp $u 0.5 -60 -20.5 180 30" "@attendi 3" "$F5" "$F5" "@attendi 3"
  "@tieni shift 4 china-retro 3" "$INV" "@attendi 1" "@tieni shift 4 china-retro-invisibile 3" "$VIS"
  "$F5" "$F5" "$F1" "$W off"
  ```

  Nella stessa esecuzione, in fondo al passo 10 e prima di svuotare le mani, altri tre scatti che si guardano e non si misurano: `pugno-spada` e `pugno-piccone`, di fronte, il corpo allineato a `180 0` e poi la testa a `270 -20` per la spada e a `90 -20` per il piccone, perché verso la telecamera stia la mano che lo tiene (il corpo segue la testa fino a 50 gradi: a 270 si ferma a 220 e mostra la destra); `china-oggi`, la tuta di oggi (`$W scrap`) accovacciata con spada e piccone in mano, dalla stessa vista di `pugno-piccone` (da dietro il braccio copre gli oggetti anche in piedi), che nessuna sequenza mostrava (design §14.10); e, prima, `china-pugno`, il pesante accovacciato con gli stessi oggetti (ruling E9). Vanno al posto del `"$F5" "$F5" "$F1"` che segue `pugno-tre-quarti`; gli otto nomi entrano in `shots_a`, e gli scatti di `m4p1` passano da 25 a 33:

  ```bash
  "$F5" "tp $u 0.5 -60 -20.5 180 0" "@tieni w 0.8" "tp $u 0.5 -60 -20.5 180 0"
  "tp $u 0.5 -60 -20.5 270 -20" "@attendi 3" "@scatto pugno-spada"
  "tp $u 0.5 -60 -20.5 90 -20" "@attendi 3" "@scatto pugno-piccone" "@tieni shift 4 china-pugno 3"
  "$W scrap" "@attendi 3" "@tieni shift 4 china-oggi 3" "$F5" "$F1"
  ```
- [ ] **Step 4: Il rosso nel client**, prima, su `1.21.1-neoforge`: con `crouchDownPx` e `crouchBackPx` a zero `accovacciato` è `KO` per tutte e due le viste, circa 288 pixel da dietro (il giocatore di prova ha vuoto il secondo strato della testa) e un riquadro di circa 42x70+459+261 di fronte; con il segno di `crouchBackPx` cambiato, `KO` per la sola vista di fronte (alto 79 dalla riga 274, largo da 58 a 66). Solo giù, senza arretrare, il riquadro di fronte può passare: quel guasto è di `PilotPoseTest`. Poi con i numeri giusti → `OK`, 19 controlli, `torso` e `finestra` com'erano. Si guardano i cinque scatti accovacciati: la tuta china, niente testa sopra il collo, e in `china-oggi` e `china-pugno` spada e piccone nei pugni come in piedi.
- [ ] **Step 5: I testi e il commit.** Nella testata di `m4p1_shots.sh` e nel README il controllo nuovo, i 32 scatti (28 della A e 4 della B) e ciò che non è più vero: in "Non prova" il pilota accovacciato e da dietro e l'oggetto nel pugno guardato solo a beccheggio 35 (:289-291; README :265), in "Cosa non copre" del README il "restare accovacciati" della voce "Pose da comandi e tasti".

  ```bash
  git add tools/client
  git commit -m "tools, client: il pilota accovacciato non esce dal collo della tuta, visto da dietro e di fronte"
  ```

### Task 11: La sequenza della fila, `m4p3_shots.sh`

Quattro pesanti in fila contro il riferimento, davanti e dietro, di giorno e al buio (design §14.9; scena, passi e controlli in RP§2.2-2.4, con i passi in bash da usare).

**Files:**
- Create: `tools/client/m4p3_shots.sh`
- Modify: `tools/client/measure_lib.sh` (:3, chi lo carica), `tools/client/README.md`, `tools/README.md`

**Interfaces:**
- Consumes: `measure_lib.sh` (`known_variant`, `fresh`, `run_shots`, `logs_read`, `want_shots`, `run_checks`, `finish`, `verdict`), `suit_reference.py compare` e `lights`.
- La fila, a z 30,5, rivolta a nord: A x −5,5 nudo, acceso; B −1,5 armato stato 0, acceso; C 2,5 armato stato 3, a 0 RE; D 6,5 nudo, senza cella. Chi guarda: `0.5 -57 22.5 0 10` e `0.5 -57 38.5 180 10`, su un pilastro; gli occhi di B da `-1.5 -57 26.5 0 0`. Otto scatti, cinque controlli (tabella comune).

- [ ] **Step 1: La sequenza**, con i passi di RP§2.3. `fill … outline` e non `hollow`, che toglierebbe i pilastri; al buio l'interfaccia resta visibile; nessuno scatto misurato di giorno dopo la scatola. Se manca numpy lo dice ed esce con 2 prima di avviare il gioco, come fa `m4p1_shots.sh` dal Task 6 (design §14.9); il rosso: un `python3` finto, senza numpy, davanti nel `PATH` → uscita 2 e nessuno scatto nella cartella.
  Run, sul segnaposto: `bash tools/client/client_shot.sh` con `EXO_SHOT_STEPS_ONLY=true` sui passi, poi `m4p3_shots.sh 1.21.1-neoforge` — Expected: otto scatti, 180-200 secondi; `fronte` e `luci-retro` `OK` (le celle di A e di B, 464 pixel attesi [calcolo]); `retro` cade per le strisce dell'incavo, `luci-fronte` e `occhi` perché il segnaposto ha accesa solo la cella della schiena, quindi zero pixel attesi dove il controllo ne vuole almeno uno (RP§6.4). Ogni altro `KO` si spiega nel rapporto. Commit: `git add tools/client tools/README.md && git commit -m "tools, client: quattro pesanti in fila confrontati con i file, pixel per pixel"`. Qui finisce la prima metà, che non aspetta la grafica.
  Run, con la grafica nel gioco: la stessa sequenza — Expected: `OK`, 5 controlli. Attesi al buio: davanti A 51 e B 31, dietro A 89 e B 141, C e D 0; `occhi` 184 pixel in 56x14+452+275.
- [ ] **Step 2: `REF_MAX`.** Se una vista dà fra 1 e 20 pixel si guardano dove cadono (`riquadro`, `--out`): bordi inclinati, non una parte. Più di 20: si cerca la causa. Solo se sono sparsi sui bordi inclinati, senza un gruppo, è arrotondamento, e `REF_MAX` può salire fino a 35 in `m4p3_shots.sh` (RP§9), con il perché nel commento; altrimenti la soglia non si alza. In `m4p1_shots.sh` resta 20: il telaio di oggi non ha cubi ruotati, e `oggi` dà 0.
- [ ] **Step 3: Il rosso senza client**, con `M4P3_SOLO_CONTROLLI=1`: gli scatti contro un riferimento guasto per ognuna delle dieci righe di RP§2.4; ognuna fa cadere i controlli che la tabella dice.
- [ ] **Step 4: Il rosso nel client**, una volta, su `1.21.1-neoforge`: si costruisce con gli angoli dei cubi di segno opposto e gli occhi bianco-azzurri, nell'atlante e nella maschera (la maschera si disegna sopra: con gli occhi cambiati nel solo atlante, o di un altro rosso, `luci-fronte` e `occhi` restano `OK`), si scatta, **si rimettono i file giusti** e si rifanno i soli controlli → cadono `fronte`, `retro`, `luci-fronte` e `occhi`. Con i file guasti al loro posto il riferimento li leggerebbe e direbbe `OK`.
- [ ] **Step 5:** `m4p3_shots.sh 1.20.1-forge` → `OK`. README (tabella dei controlli, tempi, "Cosa non copre": un errore nei file stessi non lo vede, è del generatore e dei JUnit). Commit:

  ```bash
  git add tools/client tools/README.md
  git commit -m "tools, client: la fila dei quattro pesanti provata sulla grafica vera"
  ```

### Task 12: Le quattro varianti, gli scatti di riferimento, i server dedicati

**Files:**
- Modify: `docs/test-in-gioco/m4p1-screenshot/` (22 file su 24), `docs/test-in-gioco/m4p2-screenshot/` (12 su 18), `tools/client/README.md` (tempi e intervalli); le costanti delle sequenze solo se una variante lo chiede
- Create: `docs/test-in-gioco/m4p3-screenshot/` (12 file: sei nomi per `1.20.1-forge` e `1.21.1-neoforge`); in `m4p1-screenshot/` anche `pugno-spada` e `pugno-piccone` per le due

- [ ] **Step 1: Le corse**, sul codice finale, una variante alla volta: `m4p3`, `m4p1`, `m4p2`, `m4d`, prima `1.21.1-neoforge`, poi `1.20.1-forge`, poi le due Fabric (design §14.10, RP§6.3). Circa 25 minuti per variante. Expected: sedici uscite 0; i valori di una variante lontani da quelli di `1.21.1-neoforge` più di quanto dice la soglia si spiegano, non si allargano le soglie. Se nella parte è cambiato altro codice comune del disegno, tutte e tredici le sequenze.
- [ ] **Step 2: Gli scatti di riferimento** (l'elenco in RP§3), dalle corse finali: `convert <scatto>.png -strip -define png:exclude-chunks=date,time <variante>-<nome>.png`. Si guardano uno per uno prima di committarli.
- [ ] **Step 3: I server dedicati**, uno alla volta, sulle quattro varianti, nell'ambiente di sviluppo (`runServer`, come nelle parti prima; i jar li guarda `check_jars.sh`, e quelli di produzione li prova il PC): un avvio con il file di config di prima della 4p-2; poi due telai scritti nel registro a server fermo, uno di oggi e uno pesante (dalla console un telaio non si piazza), avvio, arresto, riavvio, e si ritrovano con i pezzi e la cella; nessuna riga della mod fuori elenco. Lo script lo dà l'incarico: da due a quattro minuti per variante.
- [ ] **Step 4: Commit** — `git add docs/test-in-gioco tools/client && git commit -m "tools, docs: la 4p-3 sulle quattro varianti, con gli scatti di riferimento e i server dedicati"`

### Task 13: Checklist, documenti, design

**Files:**
- Create: `docs/test-in-gioco/m4p3-grafica-pesante.md`; `docs/test-in-gioco/m4p3-venti-telai/` (il pacchetto di dati dei venti telai)
- Modify: le note in testa a `m4p1-pesante-dentro-e-fuori.md`, `m4p2-pesante-banco-e-stazione.md`, `m4d-grafica.md` (RP§4.3); `README.md` (:11 lo stato; :17 le sezioni nuove del design; :43 le sequenze e gli strumenti: `m4p3_shots.sh`, `suit_reference.py`, di `m4p1_shots.sh` i controlli, che da sedici diventano diciannove, e la durata, e numpy fra ciò che serve alle due; :65 le checklist; :68 i piani; la :31 l'ha già cambiata il Task 7); `docs/arte/README.md` (una sezione "Telaio pesante"); `docs/compat.md` se manca qualcosa; i design del pesante, della M4 e, se serve, della M3

- [ ] **Step 1: La checklist**, i ventuno passi di RP§4.1, nella forma e con le sezioni di `m4p2-pesante-banco-e-stazione.md`: il ramo da cui vengono i jar della CI (quello del pezzo, o `main` dopo l'unione), che cosa fare, che cosa si deve vedere, dove guardare se non torna. Con queste differenze da RP§4.1: accovacciati e senza torso, da dietro e di lato, nessuna testa sopra il collo (§14.13), guardando dritto e in giù; senza torso, guardando in su, la testa esce dalla schiena (accovacciati già da 35 gradi, in piedi solo quasi dritto), ed è accettato: la vede un secondo giocatore alle spalle, e anche chi porta la tuta, in F5 da dietro, se da fermo gira lo sguardo di una quindicina di gradi (accovacciato guardando in su di 45-60 gradi, in piedi di 76-88), quindi è una riga del passo 12 e una del passo 20; sempre al passo 12, accovacciati con i pezzi delle gambe e senza il torso, le cosce della tuta coprono gli angoli in basso della finestra, ed è accettato; al passo 14 la spada si guarda con la testa a `270 -20` e il piccone a `90 -20`, come nei due scatti del Task 10; uno spettatore che guarda un compagno nel pesante sta a 6 blocchi; gli occhi si vedono da un punto alto 4,5 blocchi, non da terra. I punti di vista di RP§4.1 sono calcolati: quelli che nessuna sequenza mostra (almeno i passi 2-6, 7 da terra, 8, 9 a luci spente, 12 di lato e guardando in su, 16 con la cecità) si provano prima nel client vero, su `1.21.1-neoforge`, con una sequenza usa e getta che non entra nel repository, e il testo dice ciò che si è visto. Per ogni altra attesa il rapporto nomina la riga di codice che la rende vera, o la sequenza che la misura; ciò che il cloud non può provare (un secondo giocatore, una scheda video vera, i jar di produzione) lo dice il passo. In fondo "Domande per il proprietario", quelle aperte: la distanza di 6 blocchi e il salto entrando e uscendo; quanto le luci sembrano spente; i fotogrammi dei venti telai; la fonte del modello, prima di pubblicare. Le domande 1, 2 e 3 di §3.12 hanno già la risposta: al più una riga che chiede se nel gioco è come se l'aspettava. Scritta la checklist, un verificatore la controlla passo per passo sul codice: lo lancia chi coordina.
- [ ] **Step 2: I venti pesanti** (RP§4.2; M4 §16, decisione 6): il pacchetto di dati `docs/test-in-gioco/m4p3-venti-telai/` (`pack.mcmeta` e le due funzioni `venti:oggi` e `venti:pesanti`, in `functions/` per 1.20.1 e in `function/` per 1.21.1), da copiare in `<mondo>/datapacks/`; il posto vuoto, venti telai di oggi, venti pesanti; che numeri scrivere; un quinto in meno è la soglia che riporta in evidenza il salto dei cubi spenti. Ogni funzione finisce con `return 1`, che c'è sulle due versioni. Il pacchetto si prova prima di scriverlo nella checklist, nel client vero e su una variante per versione del gioco (`1.20.1-forge`, `1.21.1-neoforge`), con `client_shot.sh`: `exoframe debug place` vuole un giocatore, quindi un server da solo non piazza nulla. `client_shot.sh` rifà il mondo a ogni avvio: il pacchetto si copia in `versions/<variante>/run-shot-server/world/datapacks/venti/` a server acceso (dopo la riga "server pronto"), durante un `@attendi` in testa ai passi, e lo carica il passo `reload`, che trova anche i pacchetti nuovi e finisce prima di rispondere. Poi, per ognuna delle due, il `tp` sul posto, `@attendi 2`, `execute as $u at @s run function venti:oggi` (o `venti:pesanti`) e il conto: `execute store result score #venti exo_shot if entity @e[type=redstone_exoframes:exoframe]` (o `heavy_exoframe`), poi `execute if score #venti exo_shot matches 20`. Senza il `return`, su 1.21.1 una funzione non dice a `execute store success` che è riuscita (su 1.20.1 sì), e lo script fermerebbe la prova con i telai al loro posto. Due corse, un paio di minuti l'una [stima].
- [ ] **Step 3: I documenti che restano.**
  - `docs/arte/README.md`: la sezione "Telaio pesante" con i numeri di RS§6, una riga in "Dove sta cosa" e una frase in "Colori predefiniti del Rottame"; la riga :103, che `TierPaletteTest` legge, non si riscrive.
  - `README.md`. "Stato": la parte 4p-3 fatta (la grafica vera, la telecamera a 6 blocchi, il pilota che accovacciandosi scende con la tuta), e via "arriva con la parte 4p-3"; la riga del design del pesante con §14 e §15; `m4p3_shots.sh` fra le sequenze, `m4p1_shots.sh` con diciannove controlli e la durata misurata, `suit_reference.py` fra gli strumenti e numpy fra ciò che le due sequenze vogliono; la checklist `m4p3-grafica-pesante.md` con i suoi scatti e il pacchetto `m4p3-venti-telai/`; M4p-3 fra i piani. Run: `grep -c 'arriva con la parte 4p-3' README.md` — Expected: 0; `grep -c 'm4p3_shots\|m4p3-grafica-pesante' README.md` — Expected: almeno 2.
  - In testa alle tre checklist vecchie le note di RP§4.3, ognuna ricontrollata sul passo che corregge, senza rinumerare i passi.
- [ ] **Step 4: Il design.** Le frasi sbagliate o vecchie di RG§12, RV§8, RS§9, RJ§7, RP§10, RC§7 che stanno nei design del pesante, della M4 e della M3, ognuna riletta sul file com'è adesso, cercandola con le sue parole: alcune sono già corrette e le righe si sono spostate. I punti che §14 elenca fra le "Sezioni superate da questa, senza essere riscritte" restano come sono, salvo le frasi che l'incarico nomina; le altre frasi sbagliate di quelle sezioni si correggono. Le ricognizioni del 10/12 e del 13/11 non si toccano: dicono ciò che era vero quel giorno. In §14 ciò che l'esecuzione ha cambiato. Una §15, "Riporti della 4p-3", nella forma di §11 e §13: i fatti misurati (le costanti nuove, i pixel sbagliati delle viste, i tempi, il peso dei jar); dove l'esecuzione si è staccata dalla lettera di §14; le voci che §11 e §13 lasciavano alla 4p-3, chiuse una per una (RP§5); "Per le parti dopo": i cubi `p2` delle gambe per la 4b-2 (RJ§5), il salto dei cubi spenti, che aspetta i fotogrammi del PC (§14.4), il rimedio del salto della telecamera, se sul PC dà fastidio (§14.8), le 39 righe del visore (RS§5.4), la fonte del modello prima della pubblicazione (§3.12, domanda 10). In §11 e §13 solo il segno delle voci chiuse.
- [ ] **Step 5: Un controllo dei testi.** `grep -rn -i 'segnaposto' README.md docs/compat.md docs/arte tools/README.md tools/art/README.md tools/client/README.md`: restano l'icona dell'oggetto, il segnaposto del torso e la storia. Le checklist vecchie nominano ancora il segnaposto solo sotto una nota che dice che è di prima della 4p-3.
- [ ] **Step 6: Commit** — `git add README.md docs && git commit -m "docs: la checklist della grafica del pesante, le note, il design dopo la 4p-3"`

---

### Task 14: Secchi, barche, ninfee e bottiglie lontani come gli altri clic

Risposta del proprietario del 24/12 (design §14.15). Su 1.20.1 alcuni oggetti rifanno un raggio loro dagli occhi, lungo 5,0 qualunque cosa si indossi: i secchi e i loro simili su Fabric, il pennello su Fabric e su Forge. Con il pesante diventa la sua portata, 5,75. Il numero del task non è l'ordine: viene dopo l'8.

**Files:**
- Create: `frame/SuitReach`, `mixin/fabric/ItemReachMixin`, `mixin/BrushReach120Mixin`, `test/frame/SuitReachTest`
- Modify: `client/HeavyReach`, `test/client/HeavyReachTest`; `gametest/HeavyFrameGameTests`; `src/main/resources-mc1.20.1/redstone_exoframes.mixins.json` (terza voce di `mixins`) e `redstone_exoframes.fabric.mixins.json` nelle due cartelle `resources-mc*/`; `build.gradle.kts` (le classi escluse per variante, da :206); `tools/check_jars.sh` (e2 ed e3), `tools/README.md` (:16); `tools/client/m4p1_shots.sh` (esecuzione C), `tools/client/README.md`; `docs/compat.md` (:285 i tipi di mixin; :302-308 la portata su Fabric 1.20.1, la configurazione, (e3); :317-319; :341; :459 e :472 nei "Limiti noti"); `docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md` (:49 e il passo 24); i Javadoc di `HeavyReach`, `GameRendererReachMixin`, `compat/FrameAttributes` e `FrameAttributesImpl`, dove dicono da dove viene la portata su Fabric 1.20.1

**Interfaces:**
- Produces: `public static double SuitReach.blockRange(Entity entity, double vanilla)`, comune ai due lati: per un `Player` che indossa il pesante (`SuitSize.build`) fuori dalla creativa (`getAbilities().instabuild` falso) `FrameBuild.HEAVY.blockReach()`; per ogni altro, `null` compreso, `vanilla`. Non lancia: una `RuntimeException` va nel log una volta e vale il numero del gioco. Dentro, la regola pura `static double blockRange(boolean heavy, boolean creative, double vanilla)`, che esce da `HeavyReach`: `HeavyReach.onBlockRange` chiama `SuitReach`.
- I due mixin, sottili. `require = 4` perché un aggancio che ne prende solo alcune piegherebbe il raggio, in silenzio; la priorità 1500 è quella di `GameRendererReachMixin`, per la stessa ragione:

  ```java
  @Mixin(value = Item.class, priority = 1500)
  abstract class ItemReachMixin {
      @ModifyExpressionValue(
              method = "getPlayerPOVHitResult(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/entity/player/Player;"
                      + "Lnet/minecraft/world/level/ClipContext$Fluid;)Lnet/minecraft/world/phys/BlockHitResult;",
              at = @At(value = "CONSTANT", args = "doubleValue=5.0"), require = 4)
      private static double exoframes$itemRange(double vanilla, Level level, Player player, ClipContext.Fluid fluid) {
          return SuitReach.blockRange(player, vanilla);
      }
  }

  @Mixin(BrushItem.class)
  abstract class BrushReach120Mixin {
      @ModifyArg(
              method = "calculateHitResult(Lnet/minecraft/world/entity/LivingEntity;)Lnet/minecraft/world/phys/HitResult;",
              at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;"
                      + "getHitResultOnViewVector(Lnet/minecraft/world/entity/Entity;Ljava/util/function/Predicate;D)"
                      + "Lnet/minecraft/world/phys/HitResult;"),
              index = 2)
      private double exoframes$brushRange(Entity entity, Predicate<Entity> filter, double vanilla) {
          return SuitReach.blockRange(entity, vanilla);
      }
  }
  ```

- La configurazione solo di Fabric: `"package": "com.toxineren.exoframes.mixin"` nelle due cartelle; su 1.20.1 `"mixins": ["fabric.ItemReachMixin"]` e `"client": ["client.fabric.GameRendererReachMixin"]`, su 1.21.1 le sezioni vuote. `ItemReachMixin` si compila solo su `1.20.1-fabric`, `BrushReach120Mixin` solo su 1.20.1.

- [ ] **Step 1: I JUnit.** `SuitReachTest.onlyTheHeavyInSurvivalChangesTheGamesRange`: `blockRange(true, false, 5.0)` e `(true, false, 4.5)` → 5,75; `(true, true, 5.0)` → 5,0; `(false, false, 5.0)` → 5,0 e `(false, false, 4.5)` → 4,5. `SuitReachTest.withoutAPlayerTheGamesRangeStays`: `blockRange((Entity) null, 5.0)` → 5,0. In `HeavyReachTest` le tre righe sui blocchi se ne vanno, le tre sulle entità restano (`entityRangeKeepsTheGameInCreativeAndForTodaysFrame`). Rosso: non compila; poi la prima con la regola che ignora `creative`, la seconda senza il caso `null`.
- [ ] **Step 2: I test in mondo**, prima degli agganci, in `HeavyFrameGameTests`, con l'operatore finto in sopravvivenza e il tick a mano come in `reachModifiersFollowTheBuild`. Piedi in `STAND` (2,5; 1; 2,5), pavimento solido sotto, lo sguardo portato sul punto con `lookAt(EYES, punto)`:

  | Chi | punto | dagli occhi | deve |
  |---|---|---|---|
  | il pesante | (4,8; 1; 4,9) | 5,56 | funzionare |
  | il pesante | (5,9; 1; 5,8) | 6,50 | non fare nulla |
  | il telaio di oggi | (5,9; 1; 5,9) | 5,50 | non fare nulla |

  `itemsWithTheirOwnRayReachAsFarAsTheAim`: un secchio d'acqua, usato come lo usa il server (`gameMode.useItem`), lascia l'acqua sopra il blocco mirato, tolta nello stesso tick; una barca di quercia nasce a meno di un quarto di blocco dal punto, poi tolta; nei due casi "non fare nulla", niente acqua, niente barca, e l'oggetto resta in mano. `brushReachesAsFarAsTheAim`: il pennello usato sul blocco del punto (`useOn`) mette il giocatore a spazzolare (`isUsingItem()`), o no; fra un caso e l'altro il giocatore smette di usarlo.
  Run: `bash tools/run_gametests.sh` su `1.20.1-fabric` e `1.20.1-forge` — Expected, prima del codice: su Fabric cadono tutti e due, su Forge il solo pennello, sempre sulla prima riga della tabella; le altre due righe si vedono rosse una volta con un difetto messo apposta (la portata a 7 per tutti) e poi tolto.
- [ ] **Step 3: Il codice**: `SuitReach`, i due mixin, le configurazioni, `build.gradle.kts`.
  Run: build e test in mondo — Expected: due JUnit più di prima, 318 test in mondo, sulle quattro varianti.
- [ ] **Step 4: `check_jars.sh`.** (e2): su 1.20.1 la sezione `mixins` ha tre classi, su 1.21.1 due e nel jar non c'è `BrushReach120Mixin`; i bersagli del pennello (`calculateHitResult` e `getHitResultOnViewVector`) in `TARGETS` nei nomi di Fabric e di Forge, e in `MOJANG`. (e3): il package nuovo; le due sezioni; nelle cartelle `mixin/fabric/` e `mixin/client/fabric/` esattamente una classe ciascuna su `1.20.1-fabric` e nessuna altrove; di `ItemReachMixin` il bersaglio nei nomi intermediary (la classe di `Item` e il metodo di `getPlayerPOVHitResult`) e non in quelli Mojang. Il rosso, su copie dei jar: la voce `fabric.ItemReachMixin` tolta dalla configurazione; `ItemReachMixin.class` nel jar di Forge; `BrushReach120Mixin` tolta dalla sezione `mixins` → un `FAIL` ciascuno, che nomina il difetto.
- [ ] **Step 5: La barca nel client vero.** Nel percorso di `m4p1_shots.sh`, in piedi, subito dopo il primo `hit_floor 0 -61 -3`:

  ```bash
  steps_c+=("item replace entity $u weapon.mainhand with minecraft:oak_boat" "$T -180.0 56.5" "@click destro"
      "@attendi 1" "execute if entity @e[type=minecraft:boat]" "kill @e[type=minecraft:boat]"
      "item replace entity $u weapon.mainhand with minecraft:slime_block 64")
  ```

  Il punto mirato è a 5,34 dagli occhi, sul blocco vicino: nella tabella delle righe `Aim` una riga in più, con quel blocco su tutte le varianti. Un passo che non riesce ferma già la corsa, quindi i controlli restano 18.
  Run: `m4p1_shots.sh 1.20.1-fabric`, poi `1.21.1-neoforge` — Expected: `OK`, 18 controlli, nessuna riga nuova nei log. Il rosso, su `1.20.1-fabric` con `fabric.ItemReachMixin` tolto dalla configurazione, non committato: la corsa si ferma sul passo della barca. Rimesso.
- [ ] **Step 6: I documenti e il commit.** In `docs/compat.md` il limite di :472 se ne va; al suo posto ciò che resta: in creativa vale il gioco (su Forge 1.20.1 la mira del pesante arriva a 6,25 e il pennello a 5,0), al bordo su Fabric 1.20.1 l'acqua si versa anche dove non c'è il contorno, e una mod che riscrive `getPlayerPOVHitResult` o `calculateHitResult` ferma il gioco all'avvio, anche un server dedicato. Nella checklist i due punti di "Solo su 1.20.1-fabric" del passo 24 diventano una prova sola, per tutte le varianti: con il secchio in mano, sul terzo blocco (`210.5 -60 0.5 180 56`) l'acqua si versa; e una riga dice che con i jar di prima di questa parte su 1.20.1-fabric non succedeva.

  ```bash
  git add -A src build.gradle.kts tools/check_jars.sh tools/README.md tools/client docs/compat.md docs/test-in-gioco/m4p1-pesante-dentro-e-fuori.md
  git commit -m "nel pesante secchi, barche, ninfee, bottiglie e pennello arrivano lontano come gli altri clic, anche su 1.20.1"
  ```

---

## Fine del pezzo (chi coordina)

1. **La rilettura a fondo del codice e la revisione finale di codice e strumenti stanno prima del Task 12**, non dopo: un difetto in `src/` farebbe rifare le sedici corse. Con l'ordine di sopra `src/` è finito dopo il Task 7 (dopo lo Step 2 del 10, se il generatore finisce prima): la rilettura parte lì, mentre gli altri task usano il client. Il codice del Task 14, che viene dopo, lo legge a fondo la seconda metà della revisione, con le misure. Una sola ondata di correzioni, con la sua ri-revisione, poi le corse. La revisione finale dei documenti (checklist, compatibilità, design) viene dopo il Task 13. Dopo il Task 12 si rifà solo ciò che un cambio tocca: codice che disegna il solo pesante, o uno dei tre file della grafica → le sequenze che lo mostrano, sulle quattro varianti, con i loro scatti di riferimento; altro codice comune del disegno → tutte e tredici le sequenze (§14.10); lo script di una sequenza → quella sequenza, o i soli controlli (`*_SOLO_CONTROLLI=1`) se è cambiata una soglia; un testo, o il generatore con le stesse impronte → nulla.
2. **Verifica finale** sull'HEAD esatto: tutti i comandi di fine task, con build e test in mondo; albero pulito; `git diff main -- tools/log_allowlist.txt ':(glob)**/*.mixins.json'` con le sole due voci della telecamera e, del Task 14, `BrushReach120Mixin` nella comune di 1.20.1 e le due configurazioni solo di Fabric. Poi la CI verde, l'avanti veloce di `main`, il grafo, la memoria (con le righe di RC§7), l'archivio.
3. **Il messaggio al proprietario** dice ciò che §14.1 vuole e le immagini non mostrano: accanto al telaio di oggi, con i colori del Rottame e i pezzi non rotti, il pesante è un po' più scuro (57 di luce media contro 61); sulla tuta armata le spie rosse sono coperte dalle piastre. Con quattro scatti del gioco, non del visore, da `1.21.1-neoforge`: `fila-fronte`, `fila-retro`, `occhi-buio` e `torso`, la tuta armata addosso vista di fronte con la telecamera a 6 blocchi (non `indossato-pesante`, che per la misura è dipinto di magenta). Poi che cosa entra, come è stato provato, la checklist, le decisioni prese con il loro costo, i minori rimandati, i limiti accettati, le domande aperte, il passo dopo.

## Se si divide in due unioni

Il taglio è dopo i Task 1-6: il ramo da unire nasce da `main` con i soli commit loro, che non dipendono dagli altri. I Task 1-6 toccano solo gli strumenti: `main` non cambia per chi gioca, i jar sono uguali, e il generatore con i suoi controlli è al sicuro sul ramo principale. Servono la revisione dei sei task, la verifica finale senza client, la CI verde. Tutto il resto si unisce insieme: la grafica senza le sue soglie, la telecamera e il pilota accovacciato lascerebbe `main` con sequenze che cadono e un difetto che si vede. La risposta del proprietario sull'usura, che quella seconda unione voleva, c'è (§14.1).

## Decisioni del piano (dove il design tace o va precisato)

1. **La grafica entra a metà, non alla fine** (Task 7), dopo la telecamera e il codice del pilota accovacciato, che si scrivono e si provano sul segnaposto mentre il generatore finisce. Le soglie si misurano tutte sulla grafica vera, una volta. Costo: due `KO` attesi in `m4p1` dal Task 9 all'8.
2. **`Camera dist=` la scrive l'aggancio**, invece di misurarla da fuori come diceva RC§5.2: quando la telecamera passa da un'entità a un'altra, o dopo un `/tp`, l'ultimo fotogramma è vecchio di un tick e la misura darebbe una riga falsa. Costo: la riga prova che il gioco chiama il mixin, non che usa il numero; quello lo provano le righe 234 e 459 di `indossato`.
3. **`telecamera` guarda anche uno spettatore**, per la prima voce del Review Focus; `visuale` prende due valori in più. Costo: circa 8 secondi per variante.
4. **L'interfaccia di `suit_reference.py`** (Task 6): due comandi, le posizioni scritte come nel `/tp`, un'uscita di `nome=valore`. Costo: nessuno.
5. **Il visore delle anteprime non cambia.** Il sì c'è, e la luce e la telecamera del gioco le ha `suit_reference.py` (`--out`). RS§5.4 resta scritto per la prossima anteprima. Costo: la prossima volta 39 righe.
6. **I nomi dei cubi in inglese** li sceglie chi traduce, salvo i dieci che piani e prove citano. Costo: nessuno, un nome non cambia un pixel.
7. **Le costanti stanno tutte nel Task 8**, anche le cinque che sposta la telecamera: si misurano sugli stessi scatti. Fra il 9 e l'8 due controlli di `m4p1` cadono, fra il 7 e l'8 sei, ed è scritto quali. Costo: due task con `KO` attesi.
8. **Le correzioni agli script prima delle corse** (Task 5): così le corse della parte girano già con i controlli nuovi. Costo: se una corsa cade per il controllo nuovo sul salvataggio, va capita subito.
9. **`oggi` prima di toccare il disegno** (Task 6): è la guardia del telaio di oggi per tutta la parte. Costo: nessuno.
10. **Gli occhi rotti** (48, 18, 14) e il rotto più chiaro sono le sole differenze dal pacchetto oltre agli occhi rossi e alla cella: i primi il proprietario li ha visti in `usura-davanti.png`, il secondo l'ha chiesto lui. Costo: un'impronta ciascuno.
11. **Il rosso dei controlli del client** si fa su una variante sola, `1.21.1-neoforge`; il verde su due (una per versione del gioco) nei Task 9, salvo i due `KO` attesi, e 11, su quattro nel 12. Costo: al Task 12 si vedono un difetto del solo loader Fabric e una costante della tuta addosso che su 1.20.1 non torna, perché il Task 8 le misura sulla sola `1.21.1-neoforge`.
12. **I metodi senza chiamanti di `PilotPose`** spariscono nel Task 10, che apre il file. Costo: nessuno.
13. **Le corse finali sono sedici**, non cinquantadue (design §14.10). Costo: se un altro disegno comune cambiasse senza che nessuno lo dica, lo vedrebbe solo `oggi`.
14. **L'usura è stata mostrata al proprietario prima dell'unione** (design §14.1): il suo sì del 24/12 era su pezzi integri. Ha risposto "Rotto meno scuro" e poi "Rotto A". Costo: nessuno, è deciso.
15. **`check_art.sh` vuole le impronte del passo 6** dal Task 3 al Task 7, non le stampa soltanto. Costo: se la macchina della CI desse altri pixel, la CI sarebbe rossa finché non si capisce perché; è ciò che si vuole sapere prima che la grafica entri.
16. **Il Task 14 entra in questa parte**, aggiunto il 24/12 dopo la risposta del proprietario (design §14.15), e porta con sé il pennello, che lui non ha nominato. Sta prima delle corse finali, che così provano anche lui, e i suoi agganci stanno anche sul server, che il Task 12 avvia. Costo: quattro build con i test in mondo e due corse di `m4p1` in più; i mixin nuovi della parte sono quattro.
