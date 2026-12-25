> **From the plan header.** Its Global Constraints bind this task. The
> rest is context for the whole plan, not work for this task: your
> requirements are the Task 7 section after the line of dashes.

# Exoframe pesante, pezzo 4p-3 — L'arte del pesante: piano di implementazione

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
- **I soli mixin nuovi sono i due della telecamera**, uno per versione del gioco (§14.8). Nessun pacchetto nuovo, nessun evento nuovo dei loader, nessun test in mondo nuovo. `tools/log_allowlist.txt` resta identico a `main`; delle configurazioni dei mixin cambiano solo le due comuni, `redstone_exoframes.mixins.json`, di una voce ciascuna nella sezione `client` (`git diff main -- tools/log_allowlist.txt ':(glob)**/*.mixins.json'`). Ogni riga WARN o ERROR nuova che nomina la mod fa fallire il task.
- **Una corporatura si sceglie con dati o con uno `switch` esaustivo su `FrameBuild`**, mai con un `if` sul pesante.
- **Un'impronta che non torna è un errore da capire**, non un valore da riscrivere (§14.3). Lo stesso vale per un `KO` diverso da quelli che un task annuncia: si cerca la causa, la soglia non si sposta.
- **Il rosso si guarda.** Ogni prova nuova si vede rossa una volta: sul codice di prima del cambio, oppure con un difetto messo apposta, che il passo nomina, e poi tolto (`git diff` lo conferma). Il rapporto riporta il messaggio della prova rossa.
- **Numero dei test**, uguale sulle quattro varianti. JUnit (girano dentro `build`), contati così: `for v in 1.20.1-forge 1.20.1-fabric 1.21.1-fabric 1.21.1-neoforge; do printf '%s ' "$v"; cat "versions/$v/build/test-results/test/"TEST-*.xml | grep -o '<testsuite [^>]*' | sed -E 's/.* tests="([0-9]+)".*/\1/' | paste -sd+ | bc; done`. Test in mondo: le quattro righe di `bash tools/run_gametests.sh`.

  | Dopo | oggi | Task 1-6 | Task 9 | Task 10, il Java | Task 7 | tutto il resto |
  |---|---|---|---|---|---|---|
  | JUnit | 502 | 502 | 505 (+3) | 508 (+3) | 514 (+6) | 514 |
  | test in mondo | 316 | 316 | 316 | 316 | 316 | 316 |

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
| insieme | il ramo del pezzo | 7, 8, 10 (dallo Step 3), 11 (dallo Step 2), 12, 13 | il 7, i due fili | |

- **La telecamera entra prima della grafica.** I due mixin, `telecamera` e `visuale` non dipendono dai tre file: le corse del Task 9 si fanno sul segnaposto mentre il generatore finisce. Le cinque costanti della tuta addosso le misura il Task 8 con tutte le altre, sugli scatti del 7: ognuna si misura una volta sola, sulla grafica vera.
- **Se il generatore finisce prima**, il 7 parte appena il 9 è chiuso, e 10 e 11 vanno interi dopo l'8.
- **File di più task**: `m4p1_shots.sh` (6, 9, 8, 10), `client_shot.sh` (5, 9), `tools/client/README.md` (6, 5, 9, 11, 8, 10, 12), `BuildLook`, `BuildLookTest` e `PilotPoseTest` (9, 10; l'ultimo anche 7), `docs/compat.md` (9, 10, 7), `tools/check_art.sh` (1, 3, 7). Due task che ne aprono uno non vanno in due cloni insieme; dove è già così (5 e 9: `client_shot.sh` e il README dei client, in righe diverse) chi coordina rilegge l'unione. Fra i due fili il solo in comune è `tools/README.md` (1, 2 e 3; 6 e 11), in righe diverse.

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
| pixel sbagliati ammessi nel confronto con il riferimento | 20 | `REF_MAX` in `m4p1_shots.sh` e `m4p3_shots.sh` |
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
