# Animazioni, parte 4e-1 — Il primo istante: piano di implementazione

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** sulle quattro varianti, con il telaio di oggi e con il pesante, telaio e tuta si danno il cambio nello stesso istante, all'ingresso, all'uscita e alla morte: mai un attimo senza né l'uno né l'altra, mai tutti e due. Chi entra è subito al posto del telaio, dritto, fermo e senza colpo di braccio, per sé e per chi guarda. In prima persona le mani scendono all'ingresso e mentre R conta. Torna il braccio del pilota che oggi manca senza il torso. Smontare un telaio da dentro non si blocca più con l'inventario quasi pieno, e chi arriva da un'altra dimensione accanto a un muro non ci sale sopra. Lo provano nel cloud i filmati di `m4e_shots.sh`, i test in mondo e il server dedicato; sul PC la checklist `m4e-animazioni.md`.

**Architecture:** il server, nello stesso tick dell'ingresso, manda un annuncio (`frame/SuitMotion`, pacchetto `suit_motion`) e gli slot dell'armatura, poi toglie il telaio; all'uscita e alla morte gli slot partono subito dopo la nascita del telaio. Sul client il gestore dell'annuncio, in codice comune, raddrizza chi è entrato e annota quando, in un conto puro (`core/frame/EntryClock`) che le mani (`client/SuitHands`) leggono e che la 4e-2 userà. Nessun mixin, nessun disegno, nessuna chiave di config, nessun dato salvato.

**Tech Stack:** Java 17/21, Stonecutter 0.9.8, Architectury Loom e API 9.2.14 / 13.0.11, GameTest, JUnit 5, Python 3 con numpy, bash con xdotool, ImageMagick 6 e ffmpeg per il client vero senza schermo.

**Spec:** `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`, §23, vincolante: §23.1-§23.3 e, per la 4e-1, §23.6-§23.8. Il design del pesante, `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`: §12.14 e §13 ("chi riapre `PortalArrival`, `SuitTick` o `Handouts`"). Sfondo, con le sigle G, D, A, T, N: `docs/superpowers/specs/ricognizioni/2026-12-25-m4e/`. Le righe di codice citate sono quelle di `d28b361`: se un testo si è spostato si cerca per contenuto. Dove il design tace decide questo piano, in "Decisioni del piano", in fondo.

**Fuori da questa parte (non si toccano):** il movimento della tuta e tutto §23.4-§23.5 (4e-2: vuole il sì del proprietario); il renderer (`SuitDraw`, `SuitRendererImpl`, `SuitBoneRules`, `GlowLayer`) e `SuitView`; `tools/art/`; `SuitTick`; un verso dell'annuncio per l'uscita; `docs/memoria/` e `graphify-out/`, che sono di chi coordina.

**Il ramo:** `m4e-primo-istante`, dalla testa di `m4b2-verniciare`.

## Global Constraints

- **Tenute dai piani precedenti, invariate**: condizioni Stonecutter solo in `compat/impl/` (sottocartelle comprese), `platform/`, `compat/Ids.java`; GeckoLib nominato solo in `compat/impl/`; `core/` in Java puro, e ogni suo tipo nuovo nominato in un test; codice client e `net.minecraft.client` / `com.mojang.blaze3d` solo nei quattro package client e nei tre entrypoint client di `platform/`, anche in un commento e nei test; nessuna direttiva Stonecutter nei test. Li controlla `bash tools/check_sources.sh` → `OK sources`. Identificatori, eccezioni, messaggi delle asserzioni e log in inglese; Javadoc e commenti in italiano con apostrofi ASCII; sotto `tools/` anche i messaggi sono in italiano. Nei commenti e negli script si cita il design (per esempio "design M4 §23.3"), mai piano, task, registro, revisione o ruling. Nessun nome di terzi, di modelli o di fornitori di IA, nessun dato personale, in file, percorsi, identificatori, commenti, documenti e messaggi di commit ("il proprietario", "l'assistente sul PC"). Commit firmati come fa l'ambiente: mai `--no-verify`, mai un'identità impostata a mano.
- **Nello stesso tick, e in quest'ordine**: ingresso, annuncio → quattro slot → `frame.discard()`; uscita e morte, telaio nato → quattro slot, e all'uscita solo dopo `stepOut`. Nessun invio nuovo per un ingresso rifiutato, un'uscita rifiutata, `debug wear`, la guardia degli slot.
- **Nessun pacchetto del gioco inventato per spostare qualcuno**: il solo pacchetto del gioco che la mod manda da sé è `ClientboundSetEquipmentPacket`.
- **Il gestore non lancia e non si fida**: un valore non finito, un'entità che il client non conosce o che non è un giocatore non fanno nulla.
- **Nessun mixin nuovo, nessun file sotto `src/main/resources/` cambiato** (nemmeno `en_us.json`), nessuna chiave di config, nessun dato salvato: `git diff main --stat -- src/main/resources ':(glob)src/main/resources-*/**'` resta vuoto.
- **`tools/log_allowlist.txt` non cambia.** Ogni riga WARN o ERROR nuova che nomina la mod fa fallire il task.
- **Il rosso si guarda.** Ogni prova nuova si vede rossa una volta: sul codice di prima, oppure con un difetto messo apposta, che il passo nomina, e poi tolto (`git diff` lo conferma). Il rapporto riporta il messaggio della prova rossa. Una soglia che non torna è un errore da capire, non un numero da spostare.
- **Test in mondo**: classi in `gametest/`, un `@GameTestGenerator`, una riga in `RedstoneExoframes.java` dove stanno le altre, ogni test una riga `add(tests,` e un metodo `private static void nome(GameTestHelper helper)`, al più 100 tick, la modalità di gioco impostata dal test, pulizia anche se fallisce. Un test con un ordine o un conto comincia con un controllo positivo: ciò che cerca è davvero arrivato.
- **Numero dei test**, uguale sulle quattro varianti, contato come nel piano della 4b-2 (`2026-12-25-m4b2-verniciare.md`, "Numero dei test"):

  | Dopo | oggi | Task 1 | Task 2 | Task 3 | Task 4 | Task 5 | Task 6 | 7-8 |
  |---|---|---|---|---|---|---|---|---|
  | JUnit | 589 | 589 | 589 | 596 (+7) | 600 (+4) | 600 | 600 | 600 |
  | test in mondo | 353 | 353 | 356 (+3) | 363 (+7) | 363 | 366 (+3) | 368 (+2) | 368 |

  Vale la differenza: se la BASE di un task ha un altro numero, il suo arrivo si sposta di altrettanto. Un task può aggiungere un test in più se serve a coprire un difetto trovato: lo dice nel rapporto con il conto nuovo.
- **Client vero** (`tools/client/client_shot.sh`): `EXO_ACCEPT_EULA=true` vuol dire accettare l'EULA di Minecraft per il server locale di prova, con il consenso del proprietario per le esecuzioni nel cloud; in un contenitore nuovo possono mancare `xdotool`, `mesa-utils` e `libgl1-mesa-dri` (`apt-get install -y`). Valgono le regole degli scatti misurati di `tools/client/README.md`. Finestra 960×540, scala 2. Ogni soglia di un conteggio di pixel è la metà, arrotondata per difetto alla decina, del valore misurato su `1.21.1-neoforge`, scritta in testa allo script con il valore accanto. **Ogni controllo dice dove guarda e deve poter fallire.**
- **I filmati**: tutto in terza persona da dietro (F5 una volta), interfaccia nascosta (F1), visuale orizzontale, sull'erba, di giorno, con la tuta dipinta di magenta e di giallo. La telecamera sale piano dopo l'ingresso (è il gioco): **in verticale non si misura nulla**.
- **Un programma pesante alla volta** su questa macchina (4 core, 15 GB): una sola build di Gradle, un solo client vero o un solo server dedicato, tutti dietro il comando che dà l'incarico. I comandi lunghi vanno in background, con l'uscita in un file e sotto le due ore l'uno; chi li lancia aspetta guardando quel file, senza chiudere il turno. Si ferma solo ciò che si è avviato.
- **I documenti restano veri** nello stesso task: le righe di `docs/compat.md`, `tools/README.md`, `tools/client/README.md` e `tools/art/README.md` che descrivono il comportamento vecchio le corregge il task che lo cambia. `README.md`, `docs/arte/README.md`, i design e le checklist sono del Task 8.
- **Nessun implementatore lancia `graphify update .` né tocca `graphify-out/`**. Per il codice si usa il grafo prima di `grep` (`graphify def`, `callers`, `outline`, `tests`); nei file toccati da un task precedente può essere indietro.
- **Ogni task termina con** (comandi esatti): `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` → `BUILD SUCCESSFUL`; il conto dei JUnit della tabella; `bash tools/check_sources.sh` → `OK sources`; `bash tools/check_jars.sh` → `OK jars`; `bash tools/check_data.sh` → `OK data`; `bash tools/check_art.sh` → `OK art`; `bash tools/client/arm_measure.sh --selftest` → `OK arm_measure`; `bash tools/client/client_shot.sh --selftest` → `OK passi`; `bash tools/client/measure_lib.sh --selftest` → `OK measure_lib`; `python3 -I tools/client/suit_reference.py --selftest` → `OK suit_reference`; `bash tools/run_gametests.sh` → quattro righe `OK <variante>: N test obbligatori passati, nessun avviso fuori elenco`; commit sul ramo del pezzo. I task che non toccano `src/` (1, 7 e 8, con `git diff --stat <BASE> -- src` vuoto) saltano la build, il conto dei JUnit, `check_jars.sh` e i test in mondo, e fanno il resto. Il push lo fa chi coordina.

## Review Focus

1. **Si entra di corsa, girando il mouse**, che è il clic normale: per chi guarda nessuna testa che torna indietro, nessuna gamba che corre, nessuno scivolamento. Task 3: `announcedPlayerStandsStraightInTheFrame` parte da un giocatore già in moto, con il corpo e con la testa.
2. **Si entra da una barca o da un cavallo, anche con qualcuno accanto**: chi entra finisce al posto del telaio, l'altro resta seduto. Task 3: `announcedLocalPlayerMovesOnlyFromAVehicle`, con un secondo passeggero.
3. **Si entra con uno scudo o una torcia nell'altra mano, o tenendo premuto il tasto destro**: le mani scendono una volta sola e risalgono. Task 4: `SuitHandsTest.handsAreDownForFiveTicksAfterAnEntry`; il conto riparte solo con un annuncio nuovo (Task 3, `EntryClockTest.aSecondEntryRestarts`).
4. **R lasciato a metà, una schermata aperta, l'uscita o la morte mentre R conta, R tenuto oltre la fine**: le mani risalgono sempre. Task 4: `SuitHandsTest.handsAreDownOnlyWhileTheCountShows`.
5. **Un telaio con un'armatura custodita smontato da dentro, con l'inventario pieno, tenendo premuto**: si finisce, e nulla si perde. Task 5: `unmountFromInsideSparesTheHand`.

---

## Nomi, numeri e firme comuni

I percorsi Java sono relativi alla radice dei package della mod; i JUnit sotto `src/test/java/`, scritti qui `test/`; i test in mondo in `gametest/`.

| Task | Aspetta | Insieme a |
|---|---|---|
| 1 strumenti e cancello | nulla | — |
| 2 registratore, slot nello stesso tick | 1 | — |
| 3 annuncio, gestore, clic | 2 | 6 |
| 4 mani, braccio del pilota | 3 | 5, 6 |
| 5 `Handouts` | 3 | 4 |
| 6 `PortalArrival` | 2 | 3, 4 |
| 7 sequenza intera, quattro varianti, server | 4, 5, 6 | — |
| 8 checklist e documenti | 7 | — |

"Insieme" vuol dire in due cloni, sempre con una sola cosa pesante alla volta; `docs/compat.md` lo toccano in tanti, e chi arriva secondo lo riallinea.

```java
// core/frame/EntryClock.java, Java puro: la mappa la da' chi lo crea (SuitMotion: MapMaker.weakKeys)
public final class EntryClock<K> {
    public EntryClock(Map<K, Integer> starts)
    public void start(K who, int tickCount)                          // l'inizio e' tickCount + 1
    public float since(K who, int tickCount, float partialTick)      // mai sotto 0; POSITIVE_INFINITY se mai partito
}
// frame/SuitMotionPacket.java
public record SuitMotionPacket(int entityId, double x, double y, double z, float yaw) {
    public static final ResourceLocation ID = Ids.of("suit_motion");
    static final PacketCodec<SuitMotionPacket> CODEC;                // VarInt, tre double, float
    boolean finite()
}
// frame/SuitMotion.java, codice comune
public final class SuitMotion {
    public static final double RANGE = 160.0;                        // blocchi, solo in orizzontale
    public static void register()                                    // init comune, dopo ClientRules.register()
    static void announce(ServerPlayer player, Vec3 feet, float yaw)
    static void sendArmor(ServerPlayer player)                       // i quattro slot, copie, player.serverLevel()
    public static boolean accept(SuitMotionPacket message, Level level, Player local) // local puo' essere null
    public static float sinceEntry(Player player, float partialTick) // EntryClock.since
}
// compat/EntityMotion.java + compat/impl/EntityMotionImpl.java, Compat.entityMotion(): la cucitura di lerpTo
void slideTo(LivingEntity entity, Vec3 feet, float yaw, float pitch, int steps);
// client/SuitHands.java
public static void register()                                        // dopo CellSwapKey.register()
static boolean down(float sinceEntry, boolean counting)              // counting || sinceEntry < 5
static boolean gameHand(float sinceEntry)                            // sinceEntry < 1
// client/CellSwapKey.java
static boolean counting()                                            // vero solo nel tick in cui HOLD da' SHOW_PROGRESS
// frame/Handouts.java
public enum Room { ANY_SLOT, NOT_THE_HAND }
public static void give(ServerPlayer player, ItemStack stack, Room room) // give(player, stack) resta: ANY_SLOT
// frame/FrameFitting.java: le firme corte restano, per la stazione e i test
public static Result unmountPiece(ServerPlayer player, PlacedFrame frame, PieceSlot slot, Handouts.Room room)
public static Result removeCell(ServerPlayer player, PlacedFrame frame, Handouts.Room room)
// compat/GameTests.java, per i test
record Sent(Kind kind, int entityId, Object detail, long gameTime)
enum Kind { ADD_ENTITY, REMOVE_ENTITY, EQUIPMENT, POSITION, MOD }    // detail: EQUIPMENT Map<EquipmentSlot, ItemStack>, MOD il messaggio, altrimenti null
List<Sent> packetsTo(ServerPlayer player)                            // come messagesTo: dalla nascita o dall'ultimo forgetPackets
void forgetPackets(ServerPlayer player)
record Slide(int steps, Vec3 target, int headSteps, float headYaw)
Slide slideOf(ServerPlayer player)                                   // i campi protetti di LivingEntity, letti da MockPlayer
```

---

### Task 1: Filmare, misurare, e vedere rosso il codice di oggi (il cancello)

**Files:**
- Modify: `tools/client/client_shot.sh` (elenco dei passi in testa, controllo dei passi, `--selftest`, `run_step`, `cleanup`, programmi richiesti), `tools/client/README.md`, `tools/README.md`
- Create: `tools/client/film.py`, `tools/client/m4e_shots.sh` (qui solo ingressi e uscita)

**Interfaces — Produces:** il passo `@filma <nome> <secondi>`; `python3 -I tools/client/film.py <film> <riferimento.png|ultimo> [--bordo N] [--pixel F] [--braccio X,Y,LxA]`, che stampa una riga `<nome> fotogrammi=N prima=N dopo=N vuoti=N altri=N` e scrive accanto al film un `.csv` con una riga per fotogramma; `film.py --selftest` → `OK film`.

- [ ] **Step 1: `@filma` nel `--selftest`, rosso.** Giusti: `@filma a 2`, `@filma a 2.5`. Sbagliati: `@filma a`, `@filma a zero`, `@filma a 31`, `@filma front 2`, due volte `@filma a 2`, `@filma a 2` con `@scatto a`. Run: `bash tools/client/client_shot.sh --selftest` → fallisce sul primo.
- [ ] **Step 2: Il passo.** Nome con `add_shot_name`, secondi con `is_seconds` e al più 30; senza `ffmpeg` errore prima di avviare, solo se il passo c'è. In sottofondo: `ffmpeg -nostdin -y -f x11grab -framerate 60 -video_size <L>x<A> -i "$DISPLAY" -t <secondi> -c:v ffv1 <cartella>/<nome>.mkv` con `-progress` su un file: il passo torna quando dice almeno 3 fotogrammi (al più 5 s, poi errore). Un altro `@filma`, gli scatti finali e la chiusura aspettano la fine e ne guardano l'uscita; `cleanup` lo ferma; il film di prima si toglie prima della corsa, come i `.png`. `--selftest` → `OK passi`.
- [ ] **Step 3: `film.py`, prima il suo `--selftest`** con fotogrammi disegnati da numpy: tutti prima e poi dopo; un vuoto in mezzo; una sagoma spostata di lato; la stessa sagoma con i due colori scambiati; una sagoma solo più in alto, che vale `dopo`. Il film si legge a pezzi da un tubo di `ffmpeg` (`rawvideo`, `rgb24`), mai tutto in memoria. Di ogni fotogramma: i pixel magenta (la regola 0,30 di `README.md`), i pixel gialli (rosso e verde sopra il blu con la stessa regola), i bordi sinistro e destro della loro unione. **Come si classifica**: `prima` se somiglia al primo fotogramma; `dopo` se somiglia al riferimento; `vuoto` se magenta e gialli insieme sono sotto un quarto del riferimento; `altro` tutto il resto. Somigliare: i due bordi entro `--bordo` pixel e ciascun colore entro la frazione `--pixel`. Con `ultimo` il riferimento è l'ultimo fotogramma (serve all'uscita).
- [ ] **Step 4: `m4e_shots.sh`**, sullo scheletro di `m4p1_shots.sh` e di `measure_lib.sh`. Per ciascuna corporatura: `exoframe debug wear [heavy] scrap 0 FF00FF FFFF00`; teletrasporto nel posto del telaio con yaw 180 e pitch 0; tre colpi a vuoto, che raddrizzano il corpo (un colpo lo gira del 30% a tick per sei tick); F5, F1, `@scatto riferimento-<corporatura>`; V tenuto, e il telaio dipinto resta lì (`debug place` non prende colori). Poi tre volte: teletrasporto a 1,3 blocchi davanti, girato verso il telaio, `@filma ingresso-<n>-<corporatura> 3`, `@click destro`, attesa; e, dopo il terzo, `@filma uscita-<corporatura> 4` con V tenuto. La sequenza gira con `EXO_SHOT_PLAIN_VIEW=true`, che spegne anche l'effetto della velocità sulla visuale: la tuta rallenta, e il gioco la stringerebbe.
- [ ] **Step 5: Le soglie**, misurate su `1.21.1-neoforge` a scena ferma e scritte in testa allo script con i valori accanto: la stessa scena due volte (il rumore); la tuta girata di 12 gradi, che è l'errore di oggi (G6): `--bordo` è la metà del suo spostamento più piccolo; la tuta girata di 180: `--pixel` è la metà della differenza fra i colori di spalle e di fronte. Se il rumore passa una soglia ci si ferma e si dice.
- [ ] **Step 6: Il cancello.** Sul codice di oggi, `1.21.1-neoforge` e `1.20.1-fabric`: in **ognuno** dei tre ingressi `vuoti` ≥ 1 e `altri` ≥ 1, nell'uscita `altri` ≥ 1, per le due corporature. I numeri vanno nel rapporto e in `README.md`. Se in un ingresso il vuoto non si vede, la ripresa perde fotogrammi: si rimpicciolisce lo schermo (854x480), non si allargano le soglie; dopo due tentativi ci si ferma e si dice.
- [ ] **Step 7: Commit.**

### Task 2: Gli slot nello stesso tick

**Files:**
- Modify: `compat/GameTests.java`, `compat/impl/GameTestsImpl.java` (la connessione di `mockPlayer`, `MockPlayer`), `compat/impl/NetImpl.java` (`sendToPlayer`), `frame/FrameEntry.java` (`enter`, `exit`, `onDeath` e i loro Javadoc), `RedstoneExoframes.java`
- Create: `compat/impl/PacketRecorder.java`, `frame/SuitMotion.java` (qui solo `sendArmor`), `gametest/SuitMotionGameTests.java`

**Interfaces — Produces:** `packetsTo`, `forgetPackets`, `SuitMotion.sendArmor`.

- [ ] **Step 1: Il registratore.** `PacketRecorder` è fatto come `SyncCounter`: annota solo per i giocatori che `mockPlayer` ha iscritto, e per tutti gli altri non fa nulla. La `Connection` del giocatore finto è una sottoclasse che annota in `send` (due argomenti su 1.20.1, tre su 1.21.1) e apre i `ClientboundBundlePacket` (`subPackets`); `NetImpl.sendToPlayer` annota `MOD` in testa, prima del controllo del canale. Una rimozione con più entità dà una voce per entità.
- [ ] **Step 2: Tre test, rossi sul codice di oggi.** Un giocatore che guarda e uno che entra nascono almeno due tick prima del telaio; ogni test comincia con `ADD_ENTITY` del telaio in `packetsTo` del primo, poi `forgetPackets`.
  - `enterSendsTheSuitBeforeTheFrameGoes`: a tutti e due, nello stesso `gameTime`, `EQUIPMENT` di chi entra con i quattro segnaposto e **poi** `REMOVE_ENTITY` del telaio.
  - `exitSendsTheFrameBeforeTheSlots`: `ADD_ENTITY` del telaio e poi `EQUIPMENT`, nello stesso tick, con l'elmo di ferro custodito all'ingresso e il resto vuoto.
  - `deathSendsTheFrameBeforeTheSlots`: lo stesso alla morte, con i quattro slot vuoti.
- [ ] **Step 3: `sendArmor`** con `player.serverLevel().getChunkSource().broadcastAndSend(player, new ClientboundSetEquipmentPacket(player.getId(), …))`, testa, petto, gambe, piedi, copie degli stack. In `enter` fra il teletrasporto e `frame.discard()`; in `exit` dopo `leaveFrame` riuscito e prima di `stepOut`; in `onDeath` dopo `leaveFrame` riuscito. Verdi i tre test, e com'erano `enterAndExitPlayPistonSoundsAndArmorStaysSilent`, `suitGrowsBoxAndEyes`, `heavyWearerHasTheHeavyBoxAndEyes`.
- [ ] **Step 4: Fine task e commit.** Fra questo task e il prossimo la tuta appare girata: è atteso (§23.3, "le tre cose vanno insieme").

### Task 3: L'annuncio, il gestore, il clic

**Files:**
- Create: `core/frame/EntryClock.java`, `frame/SuitMotionPacket.java`, `compat/EntityMotion.java`, `compat/impl/EntityMotionImpl.java`, `test/core/frame/EntryClockTest.java`, `test/frame/SuitMotionPacketTest.java`
- Modify: `frame/SuitMotion.java`, `compat/Compat.java`, `RedstoneExoframes.java`, `frame/FrameEntry.java` (`enter`), `frame/FrameInteractions.java` (`clientResult`, `enter`), `compat/GameTests.java`, `compat/impl/GameTestsImpl.java` (`slideOf`), `gametest/SuitMotionGameTests.java`; `docs/compat.md` (:47, l'elenco dei canali) e le righe della proposta §9 che questo task rende false (Javadoc di `FrameEntry` e `FrameInteractions.clientResult`, `docs/compat.md`)

**Interfaces — Consumes:** `packetsTo`, `sendArmor`. **Produces:** `EntryClock`, `SuitMotionPacket`, `SuitMotion.announce/accept/sinceEntry`, `EntityMotion.slideTo`, `slideOf`.

- [ ] **Step 1: I sette JUnit, rossi.** `EntryClockTest`: `startsAtTheNextTick` (`start(a, 10)`: `since(a, 11, 0f)` 0, `since(a, 13, 0.5f)` 2,5), `neverNegative` (`since(a, 10, 0.9f)` 0), `neverStartedIsInfinite`, `aNewObjectDoesNotInherit` (due chiavi uguali per `equals` e diverse per identità, con una `IdentityHashMap`), `aSecondEntryRestarts`. `SuitMotionPacketTest`: `roundTrip`; `nonFiniteIsNotFinite` (NaN e infinito in ognuno dei quattro numeri).
- [ ] **Step 2: Conto, pacchetto, registrazione**, sul modello di `ClientRulesPacket` e `ClientRules.register`. Il ricevitore passa `accept(msg, local.level(), local)`, e non fa nulla se il giocatore locale non c'è. JUnit verdi.
- [ ] **Step 3: I test in mondo, rossi.** In `enterSendsTheSuitBeforeTheFrameGoes` si aggiunge `MOD` con il messaggio giusto **prima** di `EQUIPMENT`, e `getYHeadRot()` del giocatore uguale allo yaw del telaio appena dopo `enter`. Nuovi:
  - `enterAnnouncesOnceWithinRange`: un `SuitMotionPacket` a chi entra e a chi sta a 159 blocchi in orizzontale e 50 più su, nessuno a chi sta a 161;
  - `refusedEnterAnnouncesNothing`, `debugWearAnnouncesNothing`, `slotRepairAnnouncesNothing`: nessun `MOD` di questo canale, e per il primo nessun `EQUIPMENT`;
  - `announcedPlayerStandsStraightInTheFrame`: un finto girato di 180 gradi, seduto in una barca a 5 blocchi, con `slideTo` e `lerpHeadTo` già partiti verso un altro punto in 3 passi e `walkAnimation.setSpeed(1f)`; dopo `accept(msg, level, null)`: nessun veicolo, posto dell'annuncio entro 1e-6, `yBodyRot`, `yBodyRotO`, `yHeadRot`, `yHeadRotO` allo yaw, `walkAnimation.speed(0f)` e `speed(1f)` a 0, `slideOf` = (1, posto, 1, yaw);
  - `announcedLocalPlayerMovesOnlyFromAVehicle`: con il finto come `local`: da una barca con un secondo passeggero finisce al posto e l'altro resta seduto; da terra non si sposta, ma corpo e testa girano;
  - `enterClickDoesNotSwing`: `CONSUME` da `clientResult` e dal clic, per un ingresso accettato e per uno rifiutato; `SUCCESS` per un pezzo, una cella e il kit nella seconda mano.
- [ ] **Step 4: Il codice**, com'è in §23.3. In `enter`, dopo il teletrasporto: `setYHeadRot`, `announce`, `sendArmor`, `frame.discard()`. Tutto verde.
- [ ] **Step 5: Le prove negative**, una alla volta, con il messaggio nel rapporto: senza `slideTo`, senza `lerpHeadTo`, senza le due righe della camminata, con l'annuncio dopo gli slot.
- [ ] **Step 6: I filmati** di `m4e_shots.sh` su `1.21.1-neoforge` e `1.20.1-fabric`: in ogni ingresso e nell'uscita `vuoti` 0 e `altri` 0.
- [ ] **Step 7: Fine task e commit.**

### Task 4: Le mani, e il braccio del pilota

**Files:**
- Create: `client/SuitHands.java`, `test/client/SuitHandsTest.java`
- Modify: `client/CellSwapKey.java`, `client/FirstPersonArm.java` (`onHandPrepared` e il suo Javadoc), `client/RedstoneExoframesClient.java`, `client/PilotPose.java` (`hiddenParts` e il suo Javadoc), `test/client/PilotPoseTest.java`, `docs/test-in-gioco/m3c-giocarci.md:171`, `docs/test-in-gioco/m3d-braccio.md:42`, le righe della proposta §9 sulle mani e sul pilota

**Interfaces — Consumes:** `SuitMotion.sinceEntry`. **Produces:** `SuitHands.down`, `SuitHands.gameHand`, `CellSwapKey.counting`.

- [ ] **Step 1: `SuitHandsTest`, rosso**: `handsAreDownForFiveTicksAfterAnEntry` (0, 1, 2, 3, 4 giù; 5 e `POSITIVE_INFINITY` su), `handsAreDownOnlyWhileTheCountShows` (con `counting` giù sempre, senza no), `theGameHandShowsUntilItIsDown` (0 e 0,99 sì, 1 no).
- [ ] **Step 2: Il codice.** `SuitHands` a `ClientTickEvent.CLIENT_POST`: se `down(sinceEntry(player, 0f), CellSwapKey.counting())`, `itemUsed` sulle due mani di `gameRenderer.itemInHandRenderer`. `CellSwapKey` tiene il booleano del passo appena calcolato. `onHandPrepared` torna false, dopo il controllo della vista, se `gameHand(sinceEntry(player, 0f))`: il `partialTick`, che il metodo non riceve, non serve, perché per tutto il primo tick il conto sta sotto 1 comunque.
- [ ] **Step 3: Nel client vero**, `1.21.1-neoforge`, in prima persona, due filmati: l'ingresso e R tenuto 2,5 s con una cella carica di scorta. Il riquadro del braccio sta sull'erba: un pixel è del braccio se il rosso non è sotto il verde. Fra 100 e 200 ms dal primo fotogramma dopo il salto, 0 pixel; con R, da 100 ms dopo la prima percentuale all'ultimo fotogramma che la mostra, 0 pixel. **Se ne resta qualche riga**: `onHandPrepared` torna true senza disegnare mentre la mano è nel punto più basso (§23.8). Commit.
- [ ] **Step 4: Il braccio del pilota, in un commit suo.** `PilotPoseTest.armNeedsItsPieceAndTheTorso`, rosso: nel telaio di oggi con il solo braccio destro le parti nascoste sono le gambe; con braccio destro e torso, gambe, busto e braccio destro; con tutti i pezzi, tutte. Il pesante non cambia. Poi il codice, e `m3b` su una variante: in `09-dentro-davanti` il braccio del pilota si vede fra le sbarre; lo scatto si guarda.
- [ ] **Step 5: Fine task e commit.**

### Task 5: Smontare da dentro non riempie la mano

**Files:**
- Modify: `frame/Handouts.java`, `frame/FrameFitting.java`, `frame/FrameInteractions.java` (`unmount` e il suo Javadoc), `gametest/HeavyFrameGameTests.java`; design del pesante §12.14 e §13, `docs/compat.md` ("Limiti noti e rinvii", la voce di `Handouts`), `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md:53`

**Interfaces — Produces:** `Handouts.Room`, `give(player, stack, room)`, le due firme lunghe di `FrameFitting`.

- [ ] **Step 1: Tre test, rossi i primi due**, ognuno con le due corporature:
  - `unmountFromInsideSparesTheHand`: inventario pieno tranne la mano, occhi nel riquadro, un telaio intero con un'armatura custodita: nove clic accovacciati, dopo ognuno dei primi otto la mano è vuota, dopo il nono tiene il telaio; a terra i quattro pezzi d'armatura, i sei pezzi e la cella, una volta ciascuno. Senza armatura custodita, otto clic;
  - `unmountFromInsideFillsTheOtherSlotsFirst`: con tre posti liberi oltre la mano, i primi tre oggetti vanno lì e gli altri a terra;
  - `outsideAndStationStillUseTheHand`: da fuori, e dal pulsante della stazione anche con gli occhi nel riquadro, il pezzo finisce in mano se è l'unico posto.
- [ ] **Step 2: Il codice**: `Room` si sceglie una volta in testa a `unmount` (`FrameEntry.eyesInside(player, record.state().build(), record.position())`) e vale per l'armatura, il pezzo e la cella; il telaio resta con `give(player, item)`. Con `NOT_THE_HAND` si salta lo slot in mano se è vuoto; una pila uguale con spazio vale ancora. `fullInventoryOverflowStaysOnTheGround` non cambia.
- [ ] **Step 3: I documenti, fine task, commit.**

### Task 6: Chi arriva da un'altra dimensione

**Files:**
- Modify: `frame/PortalArrival.java` (codice e Javadoc di `settle`), il Javadoc di `frame/SuitTick.java`, `gametest/HeavyFrameGameTests.java`; design del pesante §12.14 e §13, `docs/compat.md` ("Limiti noti e rinvii", la voce di `PortalArrival`), `docs/test-in-gioco/m4p2-pesante-banco-e-stazione.md:54`

- [ ] **Step 1: I casi, rossi**, con le due corporature: `arrivalBesideAColumnStaysOnTheFloor` (piedi sul pavimento, a 0,3 da una colonna alta 2) e `arrivalAgainstTheWallOfALowRoomStaysInside` (stanza alta 2, soffitto spesso un blocco): si resta sul pavimento, 0,1 più in là, con gli occhi fuori dai blocchi. In `arrivalInsideTheFloorIsLiftedOntoIt` cambiano le due misure con il tappeto, come dice il design del pesante §13.
- [ ] **Step 2: Il codice**, con l'espressione e i valori del design del pesante §13, parola per parola: `findFreePosition` torna il **centro** del riquadro; i piedi stanno mezza altezza più sotto. Se non trova nulla si resta dove si è.
- [ ] **Step 3: I due Javadoc, i documenti, fine task, commit.** Il viaggio dal portale nel client vero non si rifà.

### Task 7: La sequenza intera, le quattro varianti, i server dedicati

**Files:**
- Modify: `tools/client/m4e_shots.sh`, `tools/client/README.md` (i passi, che cosa entra con un clic, chi tiene R, :418 circa), gli scatti di riferimento di `docs/test-in-gioco/m3b-screenshot/`

- [ ] **Step 1: Ciò che manca nella sequenza**: l'ingresso da una barca, per le due corporature (`ride <giocatore> mount <barca>`, il clic dalla barca, il film come gli altri, e sul server il giocatore entro 0,1 blocchi dal posto del telaio e la barca vuota); i due filmati in prima persona del Task 4, con i loro controlli. Ogni controllo si vede rosso una volta.
- [ ] **Step 2: `m4e_shots.sh` sulle quattro varianti.** Tutti i film: `vuoti` 0, `altri` 0; braccio 0 pixel nelle due finestre.
- [ ] **Step 3: Le altre sequenze che il pezzo tocca**, sulle quattro varianti: `m3b` e `m4b` (entrano con un clic), `m3c` e `m3c_rules` (tengono R), `m3d`, `m4p1`. In `m3b` i riferimenti nuovi di `06-entrato-subito`, `07-entrato-mezzo-secondo` e `09-dentro-davanti`, guardati prima di sostituirli. Una soglia che non torna si capisce, non si sposta.
- [ ] **Step 4: Il server dedicato vero** (`tools/server/prova.sh`) sulle quattro varianti: nessuna riga nuova nel log.
- [ ] **Step 5: Commit.**

### Task 8: Checklist e documenti

**Files:**
- Create: `docs/test-in-gioco/m4e-animazioni.md`
- Modify: `docs/test-in-gioco/m3b-entrare-e-uscire.md` (:83, :93, il passo 14 e la sua tabella), le righe rimaste della proposta §9 (design M3 :109, 206, 239, 328; design del pesante :35, 525), il design M4 (§23: che cosa è andato diverso, con le misure vere), `README.md`, `docs/compat.md` riletto per intero sui punti toccati

- [ ] **Step 1: La checklist**, nella forma delle altre, al più venti minuti: entrare in terza persona da davanti, di lato e di corsa, con le due corporature; uscire; morire in terza persona; entrare da una barca muovendo il mouse (la visuale può tornare indietro per un attimo: c'è già oggi); l'ingresso e R in prima persona, con uno scudo nell'altra mano; elmo e un braccio senza torso, visti da davanti; con due giocatori, l'altro che entra di corsa, che non deve scivolare. Domande: le mani giù danno fastidio? Il colpo di braccio che non c'è più manca? Limiti: §23.8, punto "L'ordine dei pacchetti".
- [ ] **Step 2: I documenti**, ognuno riletto contro il codice. `python3 -I tools/art/names.py` sui file cambiati: nessuna riga nuova.
- [ ] **Step 3: Commit.**

## Fine del pezzo (chi coordina)

1. **Rilettura a fondo e revisione finale di codice e strumenti dopo il Task 6, prima delle corse del Task 7**: una sola ondata di correzioni, con la sua ri-revisione. La revisione dei documenti dopo il Task 8.
2. **Verifica finale** sull'HEAD esatto: i comandi di fine task; albero pulito; `src/main/resources` e i file dei mixin senza differenze da `main`; nessuna immagine cambiata fuori da `docs/`. Poi la CI verde, l'avanti veloce di `main`, il grafo, la memoria, l'archivio.
3. **Il messaggio al proprietario**: che cosa si vede di diverso, con due filmati prima e dopo; le mani che scendono all'ingresso e con R; il braccio del pilota che si rivede; la checklist; i limiti; e che il movimento della tuta aspetta la sua scelta fra A e B, se non è ancora arrivata.

## Decisioni del piano (dove il design tace o va precisato)

1. **I fotogrammi si classificano per somiglianza a due scene ferme**, `prima` e `dopo`, invece di riconoscere telaio, tuta e giocatore. Costo: un difetto più piccolo delle soglie passa; le soglie sono la metà dell'errore di oggi.
2. **Il secondo colore giallo** serve a distinguere la schiena dal petto: la sagoma di una tuta girata di 180 gradi è quasi la stessa. Costo: nessuno.
3. **In verticale non si misura**: dopo l'ingresso il gioco alza la telecamera a poco a poco, e la misura sarebbe rossa anche con il codice giusto. Costo: una tuta giusta ma troppo alta o troppo bassa la vedono solo i test in mondo, dal posto.
4. **`EntryClock` riceve la mappa da fuori**: `core/` è Java puro e `MapMaker` è di una libreria. Costo: nessuno.
5. **`Handouts.Room`** invece di un booleano, e le firme corte restano: la stazione e i test di oggi non cambiano. Costo: due metodi in più.
6. **Gli slot arrivano nel Task 2 e l'annuncio nel 3**: fra i due il ramo mostra la tuta girata, ma ognuno ha i suoi test. Costo: nessuno, il ramo non si unisce a metà.
7. **Il braccio del pilota sta con le mani**, in un commit suo: tocca solo `PilotPose`. Costo: nessuno.
