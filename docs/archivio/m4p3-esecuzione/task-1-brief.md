> **From the plan header.** Its Global Constraints bind this task. The
> rest is context for the whole plan, not work for this task: your
> requirements are the Task 1 section after the line of dashes.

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
| gli occhi rotti dello stato 3, che nel pacchetto erano più chiari | (48, 18, 14), la spia morta del telaio di oggi; non si vede in nessuna immagine mandata: glielo dice il messaggio di fine parte | `BROKEN_EYE_RGB` in `tools/art/heavy_design/wear.py`: un'impronta |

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

  | Dopo | oggi | Task 1-6 | Task 7 | Task 8 | Task 9 | Task 10-13 |
  |---|---|---|---|---|---|---|
  | JUnit | 502 | 502 | 508 (+6) | 508 | 511 (+3) | 514 (+3) |
  | test in mondo | 316 | 316 | 316 | 316 | 316 | 316 |

  502 e 316 sono i conti di `644ba24`. Vale la differenza: se la BASE di un task ha un altro numero, il suo arrivo si sposta di altrettanto.

- **Client vero** (`tools/client/client_shot.sh`): `EXO_ACCEPT_EULA=true` vuol dire accettare l'EULA di Minecraft per il server locale di prova, con il consenso del proprietario per le esecuzioni nel cloud; in un contenitore nuovo possono mancare `xdotool`, `mesa-utils` e `libgl1-mesa-dri` (`apt-get install -y`). Valgono le regole degli scatti misurati di `tools/client/README.md`: il primo almeno 12 s dopo il primo passo; F1 e F5 sono interruttori, e ogni esecuzione finisce in prima persona, con l'interfaccia visibile, fuori da una scatola buia; al buio l'interfaccia resta visibile, perché lo script rifiuta uno scatto con meno di 64 colori; un comando con risultato 0 ferma l'esecuzione. Ogni soglia di un conteggio di pixel è la metà, arrotondata per difetto alla decina, del valore misurato su `1.21.1-neoforge`, scritta in testa allo script con il valore accanto. **Ogni controllo dice dove guarda e deve poter fallire.**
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

**L'ordine.** I Task 1-4 fanno il generatore e i suoi controlli, il 5 e il 6 gli strumenti del client; il gioco cambia dal 7 in poi. I primi quattro non toccano né `src/` né `tools/client/`: chi coordina può farli andare in un clone a parte mentre nel checkout vanno il 5 e il 6, e portarli con un cherry-pick firmato. I soli file in comune sono `tools/README.md` e `tools/check_art.sh`. Dal 7 in poi un task alla volta, nell'ordine.

**Tre fatti da tenere a mente:**

- **La rotazione di un cubo non cambia il suo ingombro**: tutti i 116 cubi ruotati girano attorno al proprio centro. Un segno sbagliato lo vedono solo il telaio "tutto collegato" (18 cubi staccati), i due vertici scritti a mano del JUnit e il confronto con lo schermo.
- **Il disegno di una faccia si sceglie dal nome del cubo**, e il caso è un flusso solo: misura, numero, ordine e materiale dei cubi spostano il rumore di tutte le facce dopo. Un nome o un commento non spostano nulla.
- **Nello spazio del modello del giocatore la y cresce verso il basso e la z verso la schiena**; nei file della geometria la y cresce verso l'alto, e un cubo gira di (−rx, +ry, −rz) attorno al suo perno.

**Il cancello** (§14.3). L'impronta è lo SHA-256 dei byte RGBA 1024x1024 (`atlas.tobytes()`), qui le prime sedici cifre; per le ossa, dei byte di `json.dumps(bones, sort_keys=True, separators=(',', ':'))`, che danno `bbc83fe5f6c50ea1` in tutti i passi.

| Passo | Atlante | Maschera | Texel cambiati | Task |
|---|---|---|---|---|
| 1. ripulito e diviso, cella spenta, occhi del pacchetto | `5caac925c04597d7` | `a180d51b711839c5` | 0 e 0 dal pacchetto | 2 |
| 2. cella accesa | `dfbf02ca0efba0f3` | `db28a252c3489267` | 84 e 84 | 3 |
| 3. ombra per componenti, cubi lontani scartati | `ca9360f48acdb0c0` | `db28a252c3489267` | 4 e 0 | 3 |
| 4. occhi rossi | `5740dc08cda5e78f` | `016865452245d9c5` | 20 e 18 | 3 |
| 5. occhi rotti | `91c13e01dd6a9ac4` | `016865452245d9c5` | 2 e 0 | 3 |

**Numeri.**

| Che cosa | Valore | Dove |
|---|---|---|
| distanza della telecamera nel pesante | per 1,5: 4 → 6, 2 → 3, 8 → 12 | `BuildLook.HEAVY.cameraFactor` (`STANDARD`: 1) |
| il pilota accovacciato nel pesante | 4,931 pixel in giù, 5,753 verso la schiena | `BuildLook.HEAVY.crouchDownPx`, `crouchBackPx` (`STANDARD`: 0 e 0) |
| scala e sollevamento con cui il generatore controlla il pilota | 3 e 36 | `SUIT_SCALE`, `PILOT_LIFT_PX` in `heavy_design/checks.py` |
| il seme del generatore | 1234 | `np.random.default_rng`, uno solo per pittura e usura |
| occhi; occhi rotti | (255, 40, 32); (48, 18, 14) | `EYE_RGB`, `BROKEN_EYE_RGB` |
| pixel sbagliati ammessi nel confronto con il riferimento | 20 | `REF_MAX` in `m4p1_shots.sh` e `m4p3_shots.sh` |
| luci del gioco | 251/255 di giorno all'aperto, 252/255 la luce piena | `suit_reference.py` |
| la geometria | 86 ossa, 1527 cubi, 116 ruotati (60 su x, 56 su z), 7365 facce, 4763 toppe | `test/art/HeavyGeometryTest` |

**Tipi e file nuovi o cambiati, con il task che li fa:**

| Tipo o file | Che cosa | Task |
|---|---|---|
| `tools/art/names.py` | `python3 -I tools/art/names.py [--selftest] <cartella o file>…`; uscite 0 pulito, 1 trovato, 2 nulla da controllare | 1 |
| `tools/art/heavy.py` | `python3 -I tools/art/heavy.py --out <dir>`: scrive i tre file, stampa tre righe `atlante <sha>`, `maschera <sha>`, `ossa <sha>`; uscite 0, 1 (un controllo è fallito, nessun file), 2 (argomenti) | 2 |
| `tools/art/heavy_design/` | `build() -> Model`, nuovo a ogni chiamata, con `Model.cubes`; `paint(model) -> (atlas, mask)`, due matrici `uint8` (1024, 1024, 4); `export.geometry(model) -> dict` | 2 |
| `tools/art/heavy_design/checks.py` | `check(model) -> list[str]`, `check_paint(model, atlas, mask) -> list[str]`; `SUIT_SCALE = 3.0`, `PILOT_LIFT_PX = 36.0`, una costante per riga | 4 |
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

**Riga del log**: `Camera dist=6.0000` (`EXO_SHOT_AIM_LOG=true`), quattro decimali, il punto qualunque sia la lingua, scritta solo quando il valore cambia. La scrive `SuitCamera.onDistance`, cioè il mixin quando il gioco lo chiama: una riga che manca vuol dire che l'aggancio non c'è. Che il gioco usi davvero quel numero lo prova `indossato`, che a 4 blocchi cade.

**I controlli nuovi delle sequenze:**

| Controllo | Dove | Deve valere | Che cosa rifiuta |
|---|---|---|---|
| `oggi` | `m4p1_shots.sh`, esecuzione A (17 controlli; Task 6) | `piazzato-oggi` contro il riferimento, su tutto lo scatto: al più `REF_MAX` pixel sbagliati, su almeno 10 000 della tuta | un cambio nel disegno comune, nei file o nei colori del telaio di oggi |
| `telecamera` | `m4p1_shots.sh`, esecuzione C (18; Task 9) | tutte le righe `Camera dist=` del log sono, in ordine, `6.0000 4.0000 6.0000 4.0000` | il moltiplicatore che manca, che vale anche per il telaio di oggi, o che guarda il giocatore invece dell'entità seguita |
| `accovacciato` | `m4p1_shots.sh`, esecuzione A (19; Task 10) | fra `accovacciato` e `accovacciato-invisibile`, in `TORSO_RECT`, al più `TORSO_MAX` pixel diversi | la testa del pilota che esce dal collo |
| `fronte`, `retro` | `m4p3_shots.sh` (Task 11) | la fila contro il riferimento, su tutto lo scatto: al più `REF_MAX` | forme, rotazioni, UV, colori, stati, luci spente (RP§2.4) |
| `luci-fronte`, `luci-retro` | `m4p3_shots.sh` | al buio la misura `luci` cade dove il riferimento ha texel accesi, e li copre tutti; C e D a zero | una luce che manca, una di troppo, una tuta spenta che brilla |
| `occhi` | `m4p3_shots.sh` | lo stesso, da vicino, al buio e di giorno nel riquadro 72x30+444+267; almeno un pixel atteso | gli occhi del colore sbagliato, una maschera vuota |

**Le costanti che la grafica e la telecamera spostano** (RP§1, RC§5.4). I valori nuovi sono calcolati; ogni task li scrive, li confronta con la sua corsa e tiene quelli misurati:

| Costante | Oggi | Nuovo | Task |
|---|---|---|---|
| `SIL_RECT` | 154x226+403+120 | 152x224+404+123 | 8 |
| `CELL_RECT` e `CELL_MIN`, in `m4p1` e `m4p2` | 66x28+447+221 e 300 | 66x36+447+221 e 290 (586 pixel) | 8 |
| `ARM_RECT` | 249x170+670+370 | 231x170+670+370 | 8 |
| `MAP_MIN_HALF` | 5770 | circa 4300 (circa 8700 pixel) | 8 |
| `PREVIEW_MIN`, `ROT_MIN`, `PREVIEW_RECT` di `m4p2` | 3410, 4970, 146x216+615+77 | 3980, 6050, 146x217+615+77 | 8 |
| `WORN_RECT` (contano la prima e l'ultima riga) | 288x308+336+215 | 194x226+383+234 | 9 |
| `WORN_RATIO_MIN`, `WORN_RATIO_MAX` | 126, 145 | 93, 107 | 9 |
| `WINDOW_RECT`, `PILOT_MIN` | 99x129+430+310, 4430 | 66x73+447+304, 1220 (circa 2450 pixel) | 9 |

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
