> **From the plan header.** Its Global Constraints bind this task. The
> rest is context for the whole plan, not work for this task: your
> requirements are the Task 2 section after the line of dashes.

# Animazioni, parte 4e-2 — La tuta che si apre: piano di implementazione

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
