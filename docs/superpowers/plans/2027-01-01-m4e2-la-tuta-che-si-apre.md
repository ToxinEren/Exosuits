# Animazioni, parte 4e-2 — La tuta che si apre: piano di implementazione

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** chi entra in un telaio, di oggi o pesante, vede la tuta (in terza persona, o guardando un altro che entra) comparire chiusa al posto del telaio, aprirsi e richiudersi addosso in 0,6 secondi, con i numeri della versione A scelta dal proprietario, e sente un colpo di chiusura. A tuta ferma non cambia un pixel, e non si muove nient'altro: né un telaio piazzato, né il braccio in prima persona, né l'anteprima della stazione, né chi compare già vestito. Lo provano nel cloud le pose ferme confrontate con il disegnatore dei riferimenti e i filmati di `m4e_shots.sh`; sul PC la checklist `m4e-animazioni.md`, che si allunga.

**Architecture:** una curva in Java puro (`core/frame/SuitOpening`) dà la posa della tuta a un tempo; `compat/client/OpeningBones` la traduce negli spostamenti e nelle rotazioni di 39 ossa. La posa è un argomento obbligatorio del disegno, e `SuitRendererImpl` scrive tutte e 39 le ossa a ogni disegno, zeri compresi. Il tempo è quello contato dalla 4e-1 (`SuitMotion.sinceEntry`). Un comando di prova, con un pacchetto suo, ferma l'apertura a una percentuale: senza, nessuno scatto sarebbe ripetibile.

**Tech Stack:** Java 17/21, Stonecutter 0.9.8, Architectury Loom e API 9.2.14 / 13.0.11, GeckoLib 4.8 / 4.9, GameTest, JUnit 5, Python 3 con numpy, bash con xdotool, ImageMagick 6 e ffmpeg per il client vero senza schermo.

**Spec:** `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`, §23, vincolante: §23.1, §23.4-§23.9, e §23.11 per ciò che ha lasciato la 4e-1. I numeri del movimento: `docs/superpowers/specs/anteprime/2026-12-25-m4e/README.md`, le righe "Oggi, A" e "Pesante, A". Sfondo, con le sigle G, D, A, L, T, N: `docs/superpowers/specs/ricognizioni/2026-12-25-m4e/`. Dove il design tace o va precisato decide questo piano, in "Decisioni del piano", in fondo.

**Fuori da questa parte (non si toccano):** l'uscita, che non si muove; la testa, il busto e le braccia del pilota; i file `.geo.json`, le texture, le maschere, il file delle animazioni, l'elenco dei mixin; la config e i dati salvati; `docs/memoria/` e `graphify-out/`, che sono di chi coordina.

**Il ramo:** `m4e-tuta-che-si-apre`, dalla testa di `m4e-primo-istante`.

## Global Constraints

- **Tenute dal piano della 4e-1 (`2026-12-25-m4e1-primo-istante.md`, "Global Constraints"), invariate**: dove stanno le condizioni Stonecutter, GeckoLib, il codice client e quello puro; inglese e italiano, con apostrofi ASCII nei commenti; nei commenti si cita il design, mai piano, task, registro o revisione; nessun nome di terzi, di modelli o di fornitori di IA, nessun dato personale; commit firmati, mai `--no-verify`; il rosso si guarda; le regole dei test in mondo, del client vero, di un programma pesante alla volta, dei documenti che restano veri, del grafo; i comandi di fine task.
- **Solo i numeri della A.** Nel gioco entrano quelli della tabella approvata e nessun altro; stanno in `tools/art/designs/suit_opening.json` e nelle costanti di `SuitOpening`, e un JUnit li confronta.
- **A riposo non cambia un pixel.** La posa di riposo è fatta di zeri esatti, anche di segno, e si scrive a ogni disegno su tutte e 39 le ossa: da chi è fermo, dal braccio in prima persona, dall'anteprima della stazione, dai telai piazzati.
- **La posa non sta in `SuitView`** e non si cerca per entità dentro il renderer: arriva come argomento, letta una volta per disegno da chi chiama.
- **Mai le ossa `armor*`**, mai torso e gambe.
- **Sotto `src/main/resources/` cambia solo `en_us.json`**, con le risposte del comando di prova: `git diff <base del ramo> --stat -- src/main/resources ':(glob)src/main/resources-*/**'` mostra solo quel file. Nessun mixin nuovo: se ne può allungare uno che c'è.
- **`tools/log_allowlist.txt` non cambia.**
- **Numero dei test**, uguale sulle quattro varianti:

  | Dopo | 4e-1 | Task 1 | Task 2 | Task 3 | Task 4 | 5-8 |
  |---|---|---|---|---|---|---|
  | JUnit | 600 | 600 | 613 (+13) | 613 | 621 (+8) | 621 |
  | test in mondo | 369 | 369 | 374 (+5) | 374 | 375 (+1) | 375 |

  Vale la differenza. Un task può aggiungere un test in più se serve a coprire un difetto trovato: lo dice nel rapporto con il conto nuovo.
- **Due tentativi.** Se dopo due giri di correzioni S1 o S2 non sono puliti si prova la variante pulita con la libreria (proposta §2); se non lo è nemmeno quella, il ramo non si unisce e il movimento va alla milestone 5 (§23.5).

## Review Focus

1. **Una tuta ferma accanto a una che si apre**, della stessa corporatura: un telaio piazzato, un altro giocatore, la propria nell'inventario. Non deve prendere la posa dell'altra. Task 2: `aStillSuitAfterAnOpenOneIsAtRest`; Task 3, S2.
2. **Esc, l'inventario o la morte a metà dell'apertura**: in pausa si ferma e riprende, il colpo di chiusura suona una volta sola, chi è morto o si è tolto la tuta non lo sente, e chi compare già vestito nemmeno. Task 4: `closesOnceEvenWhenTheGameIsPaused`, `noClosingWithoutTheSuit`, `aSuitThatJustAppearedDoesNotClose`; nel gioco, la checklist in giocatore singolo (nel cloud il server è sempre dedicato, ed Esc non ferma nulla).
3. **Un telaio senza elmo, senza un braccio, o nudo**: si muove ciò che c'è, e il colpo cade quando si chiude l'ultimo pezzo che si muove; un telaio di oggi nudo non si muove e non suona, uno pesante nudo muove le braccia. Task 3, S3; Task 4: `closesWithTheLastPieceThatMoves`.
4. **Uno scudo o una torcia nell'altra mano, entrando nel pesante**, che muove il braccio intero: l'oggetto segue la mano. Task 4: `offhandItemFollowsTheHeavyArm`.
5. **Si entra camminando, girandosi o colpendo**: la posa si somma a quella del corpo, nulla scatta. Task 2: `theOpeningAddsToTheArmPose`.

---

## Nomi, numeri e firme comuni

I percorsi Java sono relativi alla radice dei package della mod; i JUnit sotto `src/test/java/`, i test in mondo in `gametest/`.

| Task | Aspetta | Insieme a |
|---|---|---|
| 1 i numeri e il disegnatore | nulla | 2 |
| 2 la posa nel disegno, il comando | nulla | 1 |
| 3 le pose ferme, il cancello | 1, 2, e gli scatti del codice di prima (chi coordina) | 4 |
| 4 l'ingresso | 2 | 3 |
| 5 gli ingressi filmati | 3, 4 | 6 |
| 6 chi guarda, da buttare | 4 | 5 |
| 7 le quattro varianti (chi coordina) | 5 | 8 |
| 8 checklist e documenti | 5, 6; i numeri dal 7 | 7 |

`tools/art/designs/suit_opening.json`, tempi in tick, spostamenti in pixel della tuta, angoli in gradi; un canale che manca resta fermo:

```json
{
  "ticks": 12,
  "fully_open": 5,
  "standard": {
    "helmet_up":   {"amount": 2.0,  "open": [0, 3], "close": [8, 12], "snap": true},
    "arms_out":    {"amount": 2.5,  "open": [0, 2], "close": [8, 10], "snap": true},
    "arms_turned": {"amount": 12.0, "open": [2, 4], "close": [5, 8],  "snap": false},
    "whole_arms": false
  },
  "heavy": {
    "helmet_back": {"amount": 25.0, "open": [0, 4], "close": [7, 12], "snap": true},
    "arms_out":    {"amount": 1.0,  "open": [0, 2], "close": [9, 11], "snap": true},
    "arms_turned": {"amount": 15.0, "open": [1, 5], "close": [5, 9],  "snap": false},
    "helmet_hinge": [26.5, 1.0],
    "whole_arms": true
  }
}
```

Il valore di un canale al tick `t` è `amount · s((t − open0)/(open1 − open0)) · (1 − c((t − close0)/(close1 − close0)))`, con l'argomento tagliato fra 0 e 1, `s(x) = x²(3 − 2x)`, `c(x) = x²` se `snap`, altrimenti `s`. `helmet_hinge` è (y, z), l'asse da spalla a spalla attorno a cui l'elmo va indietro; le braccia girano attorno al perno del loro osso, (∓5; 22; 0), e vanno in fuori lungo x; `whole_arms` dice se si muove anche l'osso del telaio (`frameRightArm`, `frameLeftArm`) o solo le piastre. Al tick 5 tutto è aperto al massimo, nelle due corporature.

```java
// core/frame/SuitOpening.java, Java puro
public final class SuitOpening {
    public static final float TICKS = 12f;
    public static final float FULLY_OPEN = 5f;
    /** Elmo su (px), elmo indietro (gradi), braccia in fuori (px), braccia girate (gradi). */
    public record Pose(float helmetUpPx, float helmetBackDeg, float armsOutPx, float armsTurnedDeg) {
        public static final Pose REST = new Pose(0f, 0f, 0f, 0f);
    }
    public static Pose at(FrameBuild build, float ticks)        // REST, la stessa istanza, a ticks <= 0, >= TICKS, infinito o NaN
    public static Pose still(FrameBuild build, int percent)     // 0-100: at(build, FULLY_OPEN * percent / 100)
    public static OptionalInt closesAt(FrameBuild build, Set<PieceSlot> mounted) // Task 4: 12 con l'elmo; senza, 10 (oggi) o 11 (pesante) se un braccio si muove; altrimenti vuoto
}
// compat/client/OpeningBones.java: Java puro, niente GeckoLib
public final class OpeningBones {
    public static final List<String> BONES;                      // le 39: 12 pieceHelmet_*, 12 pieceRightArm_*, 13 pieceLeftArm_*, frameRightArm, frameLeftArm
    public record Move(float posX, float posY, float posZ, float rotX, float rotZ) { }  // le unita' e i segni di GeoBone: px e radianti
    public static Move of(String bone, FrameBuild build, SuitOpening.Pose pose)          // tutta zero a riposo e per un osso che quella corporatura non muove
}
// compat/client/SuitRenderer.java: l'argomento in piu', mai null. renderArm non cambia e disegna sempre a riposo
void render(Entity entity, HumanoidModel<?> base, PoseStack pose, MultiBufferSource buffers, int packedLight,
        float partialTick, SuitView view, SuitOpening.Pose opening);
// client/SuitDraw.java
public static void draw(Entity entity, HumanoidModel<?> base, PoseStack pose, MultiBufferSource buffers,
        int packedLight, float partialTick, SuitView view, float undoRaisePx, SuitOpening.Pose opening)
// frame/DebugOpeningPacket.java
public record DebugOpeningPacket(int entityId, int value) {      // 0-100 ferma li', PLAY la fa correre, OFF toglie la prova
    public static final ResourceLocation ID = Ids.of("debug_opening");
    public static final int PLAY = 101, OFF = 102;
    static final PacketCodec<DebugOpeningPacket> CODEC;          // due VarInt
    boolean valid()                                              // value fra 0 e 102
}
// frame/DebugOpening.java, codice comune
public static void register()                                    // init comune, accanto a SuitMotion.register()
public static void send(ServerLevel level, Entity target, int value) // a chi sta entro SuitMotion.RANGE, come l'annuncio
public static boolean accept(DebugOpeningPacket message, Level level) // non si fida e non lancia, come SuitMotion.accept
public static Optional<SuitOpening.Pose> pose(Entity entity, FrameBuild build, float partialTick) // vuoto: nessuna prova in corso su quell'oggetto
// client/SuitClosing.java, Task 4
public static void register()                                    // fine tick del client, accanto a SuitHands.register()
static boolean closes(float before, float now, OptionalInt closesAt) // now finito, e before < closesAt <= now
// frame/SuitMotion.java, Task 4
public static SuitOpening.Pose opening(Player player, FrameBuild build, float partialTick) // la prova se c'e', altrimenti at(build, sinceEntry)
static void replay(Player player)                                // "play" sulla propria tuta: il conto dell'ingresso riparte
```

---

### Task 1: I numeri in un file, e il disegnatore dei riferimenti con la posa

**Files:**
- Create: `tools/art/designs/suit_opening.json`
- Modify: `tools/client/suit_reference.py`, `tools/client/README.md`, `tools/art/README.md`

**Interfaces — Produces:** una tuta di `suit_reference.py` prende un settimo campo facoltativo, `:<apertura 0-100>`, in `compare` e in `lights`; e il campo dei pezzi, oltre a `bare` e `armed`, prende `armed-<pezzo>[-<pezzo>…]`, tutti tranne quelli nominati (`helmet`, `torso`, `right_arm`, `left_arm`, `right_leg`, `left_leg`): il Task 3 confronta anche un telaio senza elmo.

- [ ] **Step 1: Il file**, con il contenuto qui sopra.
- [ ] **Step 2: Il `--selftest`, rosso.** Con una tuta piccola scritta al momento, ossa comprese: a 100, un quadratino su una piastra del braccio destro si vede nel punto calcolato a mano (2,5 px in fuori e 12 gradi attorno al perno), uno sull'elmo 2 px più su, uno sull'elmo del pesante girato di 25 gradi attorno a (26,5; 1), uno sul torso dov'era; `frameRightArm` si muove nel pesante e non in quello di oggi; a 0 ogni pixel uguale a una tuta senza il campo; 101, −1 e un testo escono con 2 e la riga `ERRORE:`. `armed-helmet` è la tuta intera meno le facce dell'elmo; un pezzo che non esiste esce con 2.
- [ ] **Step 3: Il codice.** Ogni faccia porta il nome del suo osso; una funzione sposta e gira i vertici e la normale delle facce che si muovono, al tick `fully_open · percentuale / 100`, prima della posa del corpo. I numeri si leggono dal file, a ogni avvio.
- [ ] **Step 4: Ciò che il proprietario ha visto.** Una volta sola, non committato: gli script con cui sono state fatte le anteprime sono in `.superpowers/sdd/m4e-preparazione/script/`; a 33, 66 e 100, nelle due corporature, i vertici delle facce sono gli stessi entro 0,01 px (gli script giravano le facce dopo i 16 millesimi di pixel di `LIFT`, il gioco prima). Il confronto va nel rapporto.
- [ ] **Step 5: Fine task** (niente `src/`) **e commit.**

### Task 2: La posa nel disegno, e il comando di prova

**Files:**
- Create: `core/frame/SuitOpening.java`, `compat/client/OpeningBones.java`, `frame/DebugOpening.java`, `frame/DebugOpeningPacket.java`, `gametest/DebugOpeningGameTests.java`; test `core/frame/SuitOpeningTest.java`, `compat/client/OpeningBonesTest.java`, `frame/DebugOpeningPacketTest.java`
- Modify: `compat/client/SuitRenderer.java`, `compat/client/ClientCompat.java`, `compat/impl/client/SuitRendererImpl.java`, `client/SuitDraw.java` e i suoi tre chiamanti (`SuitLayer`, `ExoframeEntityRenderer`, `SuitPreview`), `command/ExoframeCommand.java`, `RedstoneExoframes.java`, `en_us.json`, `docs/compat.md` ("Non ha animazioni", il contratto del renderer, l'elenco "Canali registrati oggi"); test `compat/impl/client/SuitRendererImplTest.java`

**Interfaces — Consumes:** `suit_opening.json` (se il Task 1 non è ancora sul ramo, si scrive identico e chi arriva secondo lo riallinea). **Produces:** tutto il blocco qui sopra tranne `closesAt`, `SuitMotion.opening` e `replay`.

- [ ] **Step 1: La curva, test prima.** `SuitOpeningTest`: `restOutsideTheStroke` (a −1, 0, 12, 40, infinito e NaN la stessa istanza `REST`; gli zeri sono +0 al bit); `numbersMatchTheDesignFile` (a ogni quarto di tick, nelle due corporature, `at` è la formula applicata al file, entro 0,0001); `everythingIsFullyOpenAtTheFifthTick`; `noJumpBetweenQuarterTicks` (fra due quarti di tick nessun canale cambia di più di un quarto del suo massimo); `stillPoseFollowsThePercentage` (0 è `REST`, 100 è `at(build, 5)`, 50 è `at(build, 2.5)`).
- [ ] **Step 2: Le ossa, test prima.** `OpeningBonesTest`: `thirtyNineBonesInBothModels` (esistono nei due `.geo.json`, nessuna è `armor*`, nessuna ripetuta); `standardMovesOnlyThePlates` (a 100 `frameRightArm` e `frameLeftArm` fermi, tutti i pezzi di braccia ed elmo mossi, e a riposo tutto zero); `heavyHelmetTurnsAroundItsHinge` (un punto sull'asse, (x; 26,5; 1), resta dov'è entro 0,0001 px, con l'ordine con cui GeckoLib applica spostamento, perno e rotazione). I segni: l'elmo va indietro con `rotX` positiva, il braccio destro si apre con `rotZ` positiva, il sinistro con negativa, e la x degli spostamenti in GeckoLib è invertita (proposta §4): chi scrive lo verifica sui sorgenti delle due versioni, e l'ultima parola l'ha il confronto del Task 3.
- [ ] **Step 3: Il renderer.** `SuitRendererImpl.draw` tiene la posa in un campo come `arm`, scritto all'inizio e tolto nel `finally`; `renderArm` passa `REST`. `applyBaseTransformations`, dopo il limite della testa, scrive le 39 ossa con `setPosX/Y/Z`, `setRotX/Y/Z`, tutte e a ogni chiamata, anche a zero. In `SuitRendererImplTest`, dal metodo vero: `aStillSuitAfterAnOpenOneIsAtRest` (tutte e 39 a zero, e prima erano mosse), `bothPassesWriteTheSameNumbers` (due chiamate con la stessa posa), `theOpeningAddsToTheArmPose` (con le braccia del corpo già girate, `armorRightArm` e `armorLeftArm` sono quelle di una tuta ferma, e solo le ossa figlie portano l'apertura). Rosso da guardare: scrivere solo quando la posa non è `REST` fa cadere il primo. I tre test di oggi si preparano allo stesso modo dei nuovi: senza costruttore il modello e la posa sono nulli.
- [ ] **Step 4: I chiamanti.** `SuitPreview` passa sempre `REST`; `ExoframeEntityRenderer` e `SuitLayer` la prova di `DebugOpening.pose`, altrimenti `REST`: l'ingresso vero si accende con il Task 4, così `m4e_shots.sh` resta com'è fino ad allora.
- [ ] **Step 5: Il pacchetto e il comando.** `DebugOpeningPacketTest`: andata e ritorno; un valore fuori da 0-102 è scartato. `/exoframe debug opening <0-100>`, `play`, `off`, permesso 2. Bersaglio: chi lo esegue, se ha una tuta; altrimenti il telaio piazzato più vicino al punto del comando, entro 8 blocchi; senza, un errore. In questo task `play` su una tuta indossata fa correre solo la prova. Risposte: "Suit opening held at %s%%", "Suit opening playing", "Suit opening back to normal", "You are not wearing an exoframe and there is none within 8 blocks". `DebugOpeningGameTests`, con il registratore dei pacchetti (`packetsTo`, voci `MOD`): `debugOpeningNeedsPermission`, `debugOpeningActsOnTheOwnSuitFirst` (con un telaio piazzato a un blocco), `debugOpeningActsOnTheNearestFrame` (due telai a 2 e 5 blocchi, e uno a 9 da solo che non basta), `debugOpeningReachesOnlyTheRange`, `debugOpeningHoldsPlaysAndStops` (`accept` su un telaio piazzato: 50 tiene la posa, `PLAY` parte chiusa e al tredicesimo tick è a riposo, perché il conto comincia al tick dopo, `OFF` e un valore non valido, e un'entità che non c'è).
- [ ] **Step 6: Uno sguardo.** Su `1.21.1-neoforge`, un telaio di oggi e un pesante armati, di giorno, di tre quarti, a 0, 50 e 100: le immagini nel rapporto, accanto al disegno del Task 1 se c'è.
- [ ] **Step 7: Fine task e commit** (curva e ossa, renderer, comando: tre commit).

### Task 3: Le pose ferme nel client vero (il cancello)

**Files:**
- Modify: `tools/client/m4e_shots.sh`, `tools/client/README.md`

Su `1.20.1-forge` e `1.21.1-neoforge`. Gli scatti del codice di prima, per S1, S5 e S6, li dà chi coordina (il percorso è nell'incarico).

- [ ] **Step 1: S1, a riposo.** `m4p3_shots.sh`, `m4a_shots.sh`, `m4p2_shots.sh` e `m4p1_shots.sh` rifatte con il codice nuovo: gli scatti di giorno dei telai piazzati (il pesante nella fila di `m4p3`, quello di oggi in `piazzato-oggi` di `m4p1`) e della stazione aperta sono uguali al byte a quelli di prima (`cmp`). Per uno scatto che già con il codice di prima non si ripete al byte, 0 pixel di `arm_measure.sh differenza`; il rapporto dice quali.
- [ ] **Step 2: S2 e S3, le tute aperte.** In `m4e_shots.sh` un'esecuzione nuova, `pose`: di giorno, quattro telai piazzati per corporatura, in fila e di fronte alla telecamera come in `m4p3_shots.sh`. Scatti: tutti a riposo; aperti 0, 100, 0, 100; scambiati; 33, 66, 33, 66; un telaio senza elmo e uno con i pezzi nello stato 2, a 50; un pesante nudo, a 100. Nei riquadri dei telai fermi 0 pixel diversi dallo scatto a riposo. In quelli aperti si contano i pixel sbagliati contro `suit_reference.py` con la stessa apertura: la soglia è una per tutti, il doppio del massimo misurato sulle **due** varianti alla prima corsa guardata e giusta, **mai sopra 70**. Su 1.20.1-forge il telaio di oggi ne ha 28-29 già a riposo, anche con il codice di prima: due facce delle gambe sullo stesso piano, che le due versioni della libreria disegnano in ordine diverso. Altrove a riposo sono pochi o 0, e con le ossa girate ce ne sono sempre, arrotondamenti dei bordi inclinati (dai 37 ai 72 misurati nella ricognizione, T15): per questo non si confronta con la stessa tuta a riposo. Un osso dimenticato che si vede ne dà almeno 74.
- [ ] **Step 3: S4, le luci al buio.** Il pesante, perché le luci dell'elmo di oggi sono verdi e `lights` conta le rosse: nella scatola buia che `m4p3_shots.sh` si costruisce (`outline`), a 0 da davanti e a 100 da sopra di 30 gradi, dove gli occhi dell'elmo ribaltato si vedono. `suit_reference.py lights`: `fuori=0`, `mancanti=0`, e `attesi` almeno 10 sull'elmo mosso.
- [ ] **Step 4: S5 e S6, chi non deve muoversi.** Con la propria tuta ferma a 50 e un telaio a 100 in vista, fuori dal riquadro del braccio: 0 pixel diversi dal riposo nel riquadro del braccio in prima persona, nelle due corporature, e 0 nell'anteprima della stazione aperta.
- [ ] **Step 5: Il rosso.** Quattro difetti messi apposta nel codice, uno alla volta, tolti dopo: le ossa scritte solo se la posa non è a riposo (cade S2); un osso grande in meno nell'elenco, `pieceRightArm_s0_p1` (S2); le luci senza la posa (S4); la posa letta da `renderArm` (S5).
- [ ] **Step 6: L'esito**, per ciascuna delle sei prove, in una tabella del rapporto. Se cadono S1 o S2, il rapporto dice quale osso o quale strada; correggere il codice tocca al Task 2. Fine task e commit.

### Task 4: L'ingresso

**Files:**
- Create: `client/SuitClosing.java`, `frame/SwimPose.java`; test `client/SuitClosingTest.java`
- Modify: `core/frame/SuitOpening.java` (`closesAt`), `core/frame/FrameBuild.java` (`openingMargin()`: 0,40 e 0,50), `frame/SuitMotion.java`, `frame/DebugOpening.java`, `frame/SuitSize.java` (`cullingBox`), `entity/ExoframeEntity.java` (`getBoundingBoxForCulling`), `client/SuitLayer.java`, `client/PilotPose.java`, `mixin/client/PlayerRendererMixin.java` (il `partialTick` a `onScale`), `mixin/client/LivingEntityCullingMixin.java`, la registrazione del client; `tools/check_jars.sh` (`TARGETS`); test di quelle classi; `docs/compat.md` (il nuoto; i suoni)

**Interfaces — Consumes:** Task 2. **Produces:** `SuitMotion.opening`, `SuitMotion.replay`, `SuitOpening.closesAt`, `FrameBuild.openingMargin`.

- [ ] **Step 1: L'orologio.** `SuitLayer` chiede `SuitMotion.opening`. `play` sulla propria tuta fa ripartire il conto dell'ingresso (`replay`), mani e suono compresi: è il modo di riascoltarlo.
- [ ] **Step 2: Il riquadro di scarto**, più largo di `openingMargin()` ai lati finché il conto è sotto i 12 tick, o finché c'è una prova; per il telaio piazzato solo con la prova. In mondo, `cullingBoxIsWiderWhileTheSuitOpens`: `SuitMotion.accept` su un giocatore finto vestito, nelle due corporature; largo subito, com'era al tredicesimo tick. `suitGrowsBoxAndEyes` e `heavyWearerHasTheHeavyBoxAndEyes` restano com'erano.
- [ ] **Step 3: Il colpo di chiusura.** A fine tick del client, per ogni giocatore del mondo con una tuta: se fra il tick prima e questo il conto ha passato `closesAt`, `NETHERITE_BLOCK_PLACE` al suo posto (`playLocalSound`, categoria `PLAYERS`, volume 0,6, tono 1,2). `closesAt`: 12 con l'elmo; senza, 10 nel telaio di oggi con un braccio montato, 11 nel pesante, che muove le braccia anche nudo; altrimenti niente (`SuitOpeningTest.closesWithTheLastPieceThatMoves`). Il passaggio è una funzione pura, `closes(prima, adesso, closesAt)`: vera se `adesso` è finito e `prima < closesAt <= adesso`. Il conto è infinito per chi non ha avuto l'annuncio, e vale infinito anche il "prima" di chi il giro vede per la prima volta: altrimenti ogni tuta che compare, al login o arrivando in vista, farebbe il colpo. `SuitClosingTest`: `closesOnceEvenWhenTheGameIsPaused` (lo stesso tick visto molte volte), `closesWhenATickIsSkipped` (da 10 a 13), `noClosingWithoutTheSuit`, `aSuitThatJustAppearedDoesNotClose` (da infinito a infinito, da 0 a infinito, da infinito a 20).
- [ ] **Step 4: L'altra mano, nel pesante.** L'oggetto tenuto segue l'osso del braccio, che si sposta e si gira dentro il braccio del corpo: `PilotPoseTest.offhandItemFollowsTheHeavyArm`, con il braccio già girato di 0,5 e 0,1 radianti e la posa del tick 5, confronta il punto dell'impugnatura con quello portato da `OpeningBones.of("frameLeftArm", …)`, entro 0,01 px; `heldItemsStayWithTheStandardFrame`: nel telaio di oggi, che muove solo le piastre, non cambia un numero. Con `FrameBuildTest.openingMargins` e i cinque qui sopra sono gli otto JUnit del task. Gli agganci dell'oggetto non hanno il `partialTick`: lo annota `onScale`, che nello stesso disegno viene prima.
- [ ] **Step 5: Chi entra nuotando** (§23.8) compare in piedi. Quando arriva l'annuncio i due campi privati `swimAmount` e `swimAmountO` di `LivingEntity` vanno a 0: `frame/SwimPose`, un'interfaccia con un metodo, che il mixin del client già applicato a `LivingEntity` realizza. Non basta: al tick dopo il gioco guarda la posa prima di aggiornarla, rialza il campo di 0,09 e per chi guarda abbassa la tuta di un blocco finché la posa giusta non arriva dal server. Quindi, nel gestore, se la posa è `SWIMMING` anche `player.setPose(Pose.STANDING)`: è quella che il server dirà comunque al tick dopo, perché con la tuta non si nuota (`SuitMovement.afterUpdateSwimming`) e al posto del telaio in piedi ci si sta. In mondo, dentro `announcedPlayerStandsStraightInTheFrame`, che parte da un giocatore in posa di nuoto. `TARGETS` di `tools/check_jars.sh` guarda che nei jar il campo sia rimappato: `field_6243` su Fabric, `f_20931_` su Forge, `swimAmount` su NeoForge. È il primo campo del gioco che un mixin della mod tocca. Una prova nel client vero, con la vasca della checklist, su due varianti: nei primi dieci fotogrammi con la tuta il corpo è in piedi.
- [ ] **Step 6: Fine task e commit.** Da qui gli ingressi di `m4e_shots.sh` sono rossi fino al Task 5: è atteso, le sue classi vogliono una tuta ferma.

### Task 5: Gli ingressi filmati

**Files:**
- Modify: `tools/client/film.py`, `tools/client/m4e_shots.sh`, `tools/client/README.md`

- [ ] **Step 1: La misura, test prima.** `film.py ingresso` riceve un secondo riferimento, la stessa tuta ferma a 100 (`exoframe debug opening 100`), e una classe in più, `apre`: le luci come in `dopo`, e ciascun bordo fra quello a riposo e quello aperto, con la tolleranza che c'è già. La riga guadagna `apre=<N>`, `largo=<pixel>` (quanto più largo del riposo è il fotogramma più aperto) e `ms=<N>`, dal primo fotogramma con la tuta all'ultimo con la **cima** della vernice almeno 2 righe sopra quella del riposo: gli ultimi tick li fa il solo elmo, che di lato non si vede, e la telecamera finisce di salire prima, entro 450 ms (misurato sui 56 ingressi della 4e-1: fra 350 e 450). È la sola misura in verticale. La vernice di un `dopo` sale da nove decimi a 95 centesimi del riferimento (in un ingresso giusto non scende sotto 0,985): così cade anche una tuta senza un braccio. Nel `--selftest`: un'apertura giusta; una che parte aperta; un solo braccio; 18 tick invece di 12; una che non si richiude; una che non si apre.
- [ ] **Step 2: S7.** In ogni ingresso, nelle due corporature: nessun vuoto, nessun altro; `ms` fra 490 e 690 nel telaio di oggi e fra 470 e 670 nel pesante (calcolati 590 e 570; fino a cento in meno, perché la tuta si può vedere la prima volta un tick dopo l'inizio del conto e l'ultima un disegno del gioco prima della fine, e fino a cento in più; i limiti di sotto erano 540 e 520, e bocciavano due corse intere su quattro del codice giusto, con 533 e 500); `largo` almeno tre quarti di quello dello scatto a 100; l'ultimo mezzo secondo tutto `dopo`.
- [ ] **Step 3: S9 e S10.** Le mani come nella 4e-1, senza cambiare soglia. Due filmati da dietro in cui la tuta compare e non si muove, cioè almeno un `dopo` e da lì in poi tutti `dopo`: `debug wear`, e il ritorno nell'Overworld dal Nether con il comando (di là la roccia sembrerebbe tutta luci). Lo slot del petto e la rinascita restano ai test in mondo che ci sono: l'inventario aperto copre le luci, e chi rinasce è senza tuta.
- [ ] **Step 4: Il rosso**, nel codice, uno alla volta: la curva della B; l'orologio che parte quattro tick prima (uno solo sta dentro la tolleranza, e lo prende `EntryClockTest`); `SuitLayer` che passa `REST`; `debug wear` che annuncia.
- [ ] **Step 5: `m4e_shots.sh` intera** su `1.21.1-neoforge` e `1.20.1-forge`, con il file dei tempi aggiornato in testa. Fine task e commit.

### Task 6: Chi guarda (una prova da buttare)

Nessuno ha ancora visto che cosa vede un altro giocatore, né con la 4e-1 né con questa. In un clone a parte, mai committato: un comando di prova mette nel mondo del client vero il giocatore finto dei test in mondo (`compat/impl/GameTestsImpl`, `mockPlayer`), a 6 blocchi, lo fa entrare in un telaio con `FrameEntry.enter` e uscirne. Che cosa manca, da sapere prima: `mockPlayer` è privato e del suo `GameTestHelper` usa solo `getLevel()`; un telaio di `debug place` è di chi ha dato il comando, e chiuso, quindi va aperto con `/exoframe unlock`; nessuno chiama `doTick()` per il finto, perché la sua connessione non è fra quelle del server: lo chiama il comando, a ogni tick, e a ogni tick lo sposta.

- [ ] **Step 1**: il finto si vede, con la sua pelle, e cammina dove il comando lo sposta.
- [ ] **Step 2: S8**, filmato su `1.21.1-neoforge` e `1.20.1-forge`: uno che entra da 3 blocchi di lato e di corsa; due che entrano in due telai della **stessa** corporatura a cinque tick di distanza, perché le ossa in comune sono quelle; uno che entra mentre si apre la propria tuta, in terza persona; uno che entra nuotando. Ognuno si apre al suo posto, per i suoi 12 tick, senza scivolare; il colpo di chiusura non si può sentire nel cloud, ma si conta (un registro del punto in cui suona).
- [ ] **Step 3**: il rapporto, con le strisce dei fotogrammi. Se il finto non si vede, o se ci vuole più di mezza giornata di macchina, ci si ferma e lo si dice: resta alla checklist.

### Task 7: Le quattro varianti (chi coordina)

- [ ] **Step 1**: `m4e_shots.sh` sulle quattro varianti.
- [ ] **Step 2**: le sequenze che mostrano la tuta, sulle quattro varianti, confrontate con gli scatti del codice di prima: `m3a` (una variante), `m3b`, `m3c`, `m3d`, `m4a`, `m4b`, `m4d`, `m4p1`, `m4p2`, `m4p3`. In `m3b` i riferimenti nuovi di `06-entrato-subito` e `07-entrato-mezzo-secondo`.
- [ ] **Step 3**: il server dedicato vero sulle quattro varianti.

### Task 8: Checklist e documenti

**Files:**
- Modify: `docs/test-in-gioco/m4e-animazioni.md`; le righe della proposta §9, "Righe che diventerebbero sbagliate", che la 4e-1 non ha già corretto; design M4 §23 (che cosa è andato diverso, con le misure); `README.md`, `docs/compat.md`, `docs/arte/README.md`, `tools/README.md` riletti sui punti toccati

- [ ] **Step 1: La checklist.** Prima le righe che questa parte rende false: l'introduzione e i passi 2, 4 e 15, che vogliono la tuta ferma e con le braccia giù e chiamano difetto un braccio che si alza; il passo 11, che la vuole coricata; "Cosa non c'è ancora". Poi, al più dieci minuti in più: l'ingresso in terza persona, piano e di corsa, con i due telai; senza elmo e nudo; guardandosi intorno mentre si apre (l'elmo del telaio di oggi può entrare nello spallaccio, §23.8); uno scudo nell'altra mano, nel pesante; l'inventario aperto subito; in giocatore singolo, Esc a metà dell'apertura, la morte e l'uscita a metà, rientrare nel mondo con la tuta addosso; `/exoframe debug opening play` per rivederla e riascoltarla; due giocatori; il colpo di chiusura, con i due comandi `playsound` per confrontare `block.netherite_block.place` e `block.chain.place`. Domande: il colpo va bene? La velocità va bene?
- [ ] **Step 2: I documenti**, ognuno riletto contro il codice. `python3 -I tools/art/names.py` sui file cambiati: nessuna riga nuova.
- [ ] **Step 3: Commit.**

### Task 9: L'ingresso in un pacco solo

Aggiunto il 1° gennaio 2027, dopo il Task 6: circa un ingresso su cento ha un fotogramma disegnato fra un pacchetto e l'altro. Il progetto è design M4 §23.12. Si fa accanto al Task 5, prima dell'ondata di correzioni.

**Files:**
- Modify: `compat/Net.java`, `compat/impl/NetImpl.java`, `frame/SuitMotion.java` (`announce`, `accept`), `frame/FrameEntry.java` (`enter`); `compat/impl/PacketRecorder.java` e `compat/GameTests.java` quanto basta perché un test sappia che cosa ha viaggiato insieme
- Test: `gametest/SuitMotionGameTests.java`
- Modify: `docs/compat.md`, le voci `Net`, "Pacchetti mandati" e "Il primo istante: che cosa resta"; i Javadoc che diventano falsi

**Interfaces:**
- Consumes: `SuitMotionPacket` e il suo canale, che non cambiano; `SuitMotion.sendNear`, che resta per `DebugOpening`; `SuitMotion.sendArmor`, che resta per l'uscita e la morte; `NetworkManager.toPacket` di Architectury (9.2: lato, id, buffer; 13.0: lato, payload, `RegistryAccess`)
- Produces: `<T> void Net.sendBundled(ServerPlayer player, ResourceLocation id, T msg, List<Packet<ClientGamePacketListener>> then)`; `SuitMotion.announce(ServerPlayer player, Vec3 feet, float yaw, ExoframeEntity frame)`

- [ ] **Step 1: I test, rossi.** `enterSendsTheSuitBeforeTheFrameGoes`: a chi entra e a chi guarda un pacco solo con, in quest'ordine, l'annuncio, i quattro slot con i segnaposto, il telaio tolto; a chi entra la posizione del gioco arriva dopo il pacco. Deve cadere con i tre mandati separati e con un ordine diverso. `announcedLocalPlayerMovesOnlyFromAVehicle` diventa `announcedLocalPlayerStandsInPlaceAtOnce`: dalla barca e da terra, al posto dell'annuncio, dritto. Gli altri test sui pacchetti (distanza, ingresso rifiutato, uscita, morte) restano e passano.
- [ ] **Step 2: Il codice**, come in §23.12. L'invio separato degli slot all'ingresso si toglie.
- [ ] **Step 3: Le quattro varianti**: JUnit, test in mondo, `check_jars.sh`, `check_compat.sh`.
- [ ] **Step 4: La conta nel client vero**, con la patch e gli strumenti del Task 6 su una copia da buttare: ingressi con il giocatore nel telaio ancora chiuso **0**, telaio e tuta insieme **0**, né l'uno né l'altra **0**, su almeno 468 ingressi su 1.21.1-neoforge (prima 8) e 252 su ciascuna delle altre tre. Le uscite si contano e non si giudicano.
- [ ] **Step 5: I documenti e il commit.**

## Fine del pezzo (chi coordina)

1. **Prima del Task 3**: gli scatti del codice di prima, dalla testa di `m4e-primo-istante`, sulle quattro varianti, fuori dal repository.
2. **Dopo il Task 5**: la revisione finale di codice e strumenti, una sola ondata, una ri-revisione; poi il Task 7, e la revisione dei documenti dopo l'8.
3. **Verifica finale** sull'HEAD esatto, CI verde, avanti veloce di `main`, grafo, memoria, archivio.
4. **Il messaggio al proprietario**: un filmato del gioco vero con i due telai; che cosa si vede e da dove; il colpo di chiusura da scegliere a orecchio; la checklist; i limiti.

## Decisioni del piano (dove il design tace o va precisato)

1. **La prova da buttare di §23.5 non si butta.** Le sue dieci prove diventano i cancelli dei Task 3, 5 e 6, con il codice vero: il design dice già le classi una per una, e il codice grezzo sarebbe stato quasi lo stesso, scritto due volte. Costo se è sbagliato: qualche commit con i suoi test da togliere da un ramo che su `main` non c'è.
2. **La percentuale del comando dice quanto è aperta**, non quanto tempo è passato: 0 chiusa, 100 tutta aperta, il tick 5 delle due corporature. Costo: la corsa di chiusura non si può fermare; la vedono i filmati e i JUnit.
3. **Le anteprime non si rifanno da uno script del repository** (§23.4 lo prevedeva): il disegnatore dei riferimenti legge lo stesso file di numeri, e il Task 1 lo confronta una volta con gli script delle anteprime, che restano nell'archivio. Costo: per un movimento nuovo quegli script si riprendono da lì.
4. **Il colpo di chiusura segue ciò che si muove**: senza elmo cade con le braccia, e una tuta che non si muove non suona. Costo: una funzione di cinque righe.
5. **Il nuoto si toglie al suo posto**, nei due campi del gioco, e non in `PilotPose.onScale` come diceva §23.4: lì si raddrizzerebbe il corpo e resterebbero le braccia della bracciata, alzate sopra la testa, per mezzo secondo. Azzerati quelli soltanto, il gioco li rialzerebbe al tick dopo: per questo il gestore toglie anche la posa. Costo: un metodo in un mixin che c'è già, e il primo campo del gioco che un nostro mixin tocca, guardato da `check_jars.sh`.
6. **L'oggetto nell'altra mano segue il braccio del pesante** (A25, D32): fermo, resterebbe per un terzo di secondo a sei decimi di blocco dalla mano (dieci pixel dal perno, girati di 15 gradi, più uno, a scala 3). Costo: una trasformazione in più, provata con un JUnit.
7. **Gli ingressi veri si accendono nel Task 4**, non con il disegno: fino ad allora i filmati della 4e-1 restano verdi e dicono se il renderer nuovo ha rotto qualcosa. Costo: nessuno.
8. **La misura della durata passa dalla cima della vernice**, non dai bordi: i gomiti rientrano ben prima che l'elmo si chiuda. Costo: una misura in verticale, che vale solo quando la telecamera è ferma.
9. **L'ingresso viaggia in un pacco solo** (Task 9, design M4 §23.12), perché il Task 6 ha visto che circa un ingresso su cento ha un fotogramma in mezzo. Costo: un metodo in più in `Net`, e la posizione del giocatore locale che la mod scrive un attimo prima del gioco. L'uscita resta com'è: lì il doppio non si distingue.
