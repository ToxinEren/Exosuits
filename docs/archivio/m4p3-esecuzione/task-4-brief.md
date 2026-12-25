> **From the plan header.** Its Global Constraints bind this task. The
> rest is context for the whole plan, not work for this task: your
> requirements are the Task 4 section after the line of dashes.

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
