> **From the plan header.** Its Global Constraints bind this task. The
> rest is context for the whole plan, not work for this task: your
> requirements are the Task 14 section after the line of dashes.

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
