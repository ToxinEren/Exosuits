> **From the plan header.** Its Global Constraints bind this task. The
> rest is context for the whole plan, not work for this task: your
> requirements are the Task 3 section after the line of dashes.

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
