> **From the plan header.** Its Global Constraints bind this task. The
> rest is context for the whole plan, not work for this task: your
> requirements are the Task 1 section after the line of dashes.

# Animazioni, parte 4e-1 — Il primo istante: piano di implementazione

**Goal:** sulle quattro varianti, con il telaio di oggi e con il pesante, telaio e tuta si danno il cambio nello stesso istante, all'ingresso, all'uscita e alla morte: mai un attimo senza né l'uno né l'altra, mai tutti e due. Chi entra è subito al posto del telaio, dritto, fermo e senza colpo di braccio, per sé e per chi guarda. In prima persona le mani scendono all'ingresso e mentre R conta. Torna il braccio del pilota che oggi manca senza il torso. Smontare un telaio da dentro non si blocca più con l'inventario quasi pieno, e chi arriva da un'altra dimensione accanto a un muro non ci sale sopra. Lo provano nel cloud i filmati di `m4e_shots.sh`, i test in mondo e il server dedicato; sul PC la checklist `m4e-animazioni.md`.

**Architecture:** il server, nello stesso tick dell'ingresso, manda un annuncio (`frame/SuitMotion`, pacchetto `suit_motion`) e gli slot dell'armatura, poi toglie il telaio; all'uscita e alla morte gli slot partono subito dopo la nascita del telaio. Sul client il gestore dell'annuncio, in codice comune, raddrizza chi è entrato e annota quando, in un conto puro (`core/frame/EntryClock`) che le mani (`client/SuitHands`) leggono e che la 4e-2 userà. Nessun mixin, nessun disegno, nessuna chiave di config, nessun dato salvato.

**Tech Stack:** Java 17/21, Stonecutter 0.9.8, Architectury Loom e API 9.2.14 / 13.0.11, GameTest, JUnit 5, Python 3 con numpy, bash con xdotool, ImageMagick 6 e ffmpeg per il client vero senza schermo.

**Spec:** `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`, §23, vincolante: §23.1-§23.3 e, per la 4e-1, §23.6-§23.8. Il design del pesante, `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`: §12.14 e §13 ("chi riapre `PortalArrival`, `SuitTick` o `Handouts`"). Sfondo, con le sigle G, D, A, T, N: `docs/superpowers/specs/ricognizioni/2026-12-25-m4e/`. Le righe di codice citate sono quelle di `d28b361`: se un testo si è spostato si cerca per contenuto. Dove il design tace decide questo piano, in "Decisioni del piano", in fondo.

**Fuori da questa parte (non si toccano):** il movimento della tuta e tutto §23.4-§23.5 (4e-2, il pezzo dopo); il renderer (`SuitDraw`, `SuitRendererImpl`, `SuitBoneRules`, `GlowLayer`) e `SuitView`; `tools/art/`; `SuitTick`, tranne ciò che dice il Task 6; un verso dell'annuncio per l'uscita; `docs/memoria/` e `graphify-out/`, che sono di chi coordina.

**Il ramo:** `m4e-primo-istante`, dalla testa di `m4b2-verniciare`.

## Global Constraints

- **Tenute dai piani precedenti, invariate**: condizioni Stonecutter solo in `compat/impl/` (sottocartelle comprese), `platform/`, `compat/Ids.java`; GeckoLib nominato solo in `compat/impl/`; `core/` in Java puro, e ogni suo tipo nuovo nominato in un test; codice client e `net.minecraft.client` / `com.mojang.blaze3d` solo nei quattro package client e nei tre entrypoint client di `platform/`, anche in un commento e nei test; nessuna direttiva Stonecutter nei test. Li controlla `bash tools/check_sources.sh` → `OK sources`. Identificatori, eccezioni, messaggi delle asserzioni e log in inglese; Javadoc e commenti in italiano con apostrofi ASCII; sotto `tools/` anche i messaggi sono in italiano. Nei commenti e negli script si cita il design (per esempio "design M4 §23.3"), mai piano, task, registro, revisione o ruling. Nessun nome di terzi, di modelli o di fornitori di IA, nessun dato personale, in file, percorsi, identificatori, commenti, documenti e messaggi di commit ("il proprietario", "l'assistente sul PC"). Commit firmati come fa l'ambiente: mai `--no-verify`, mai un'identità impostata a mano.
- **Nello stesso tick, e in quest'ordine**: ingresso, annuncio → quattro slot → `frame.discard()`; uscita, telaio nato → quattro slot → `stepOut`; morte, telaio nato → quattro slot. Nessun invio nuovo per un ingresso rifiutato, un'uscita rifiutata, `debug wear`, la guardia degli slot.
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
- **I filmati degli ingressi e delle uscite**: terza persona da dietro (F5 una volta), interfaccia nascosta (F1: i cuori sono rossi come le luci), visuale orizzontale, sull'erba, di giorno, tuta dipinta di magenta. La telecamera sale o scende per qualche tick (è il gioco): **in verticale non si misura nulla**. I due filmati in prima persona hanno invece l'interfaccia **visibile**: con F1 il gioco non disegna né la mano né la percentuale.
- **Un programma pesante alla volta** su questa macchina (4 core, 15 GB): una sola build di Gradle, un solo client vero o un solo server dedicato, tutti dietro il comando che dà l'incarico. I comandi lunghi vanno in background, con l'uscita in un file e sotto le due ore l'uno; chi li lancia aspetta guardando quel file, senza chiudere il turno. Si ferma solo ciò che si è avviato.
- **I documenti restano veri** nello stesso task: le righe di `docs/compat.md`, `tools/README.md`, `tools/client/README.md` e `tools/art/README.md` che descrivono il comportamento vecchio le corregge il task che lo cambia. `README.md`, `docs/arte/README.md`, i design e le checklist sono del Task 8.
- **Nessun implementatore lancia `graphify update .` né tocca `graphify-out/`**. Per il codice si usa il grafo prima di `grep` (`graphify def`, `callers`, `outline`, `tests`); nei file toccati da un task precedente può essere indietro.
- **Ogni task termina con** (comandi esatti): `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` → `BUILD SUCCESSFUL`; il conto dei JUnit della tabella; `bash tools/check_sources.sh` → `OK sources`; `bash tools/check_jars.sh` → `OK jars`; `bash tools/check_data.sh` → `OK data`; `bash tools/check_art.sh` → `OK art`; `bash tools/client/arm_measure.sh --selftest` → `OK arm_measure`; `bash tools/client/client_shot.sh --selftest` → `OK passi`; `bash tools/client/measure_lib.sh --selftest` → `OK measure_lib`; `python3 -I tools/client/suit_reference.py --selftest` → `OK suit_reference`; `python3 -I tools/client/film.py --selftest` → `OK film`; `bash tools/run_gametests.sh` → quattro righe `OK <variante>: N test obbligatori passati, nessun avviso fuori elenco`; commit sul ramo del pezzo. I task che non toccano `src/` (1, 7 e 8, con `git diff --stat <BASE> -- src` vuoto) saltano la build, il conto dei JUnit, `check_jars.sh` e i test in mondo, e fanno il resto. Il push lo fa chi coordina.

## Review Focus

1. **Si entra di corsa, girando il mouse**, che è il clic normale: per chi guarda nessuna testa che torna indietro, nessuna gamba che corre, nessuno scivolamento. Task 3: `announcedPlayerStandsStraightInTheFrame` parte da un giocatore già in moto, con il corpo e con la testa.
2. **Si entra da una barca o da un cavallo, anche con qualcuno accanto**: chi entra finisce al posto del telaio, l'altro resta seduto. Task 3: `announcedLocalPlayerMovesOnlyFromAVehicle`, con un secondo passeggero.
3. **Si entra con uno scudo o una torcia nell'altra mano, o tenendo premuto il tasto destro**: le mani scendono una volta sola e risalgono. Task 4: `SuitHandsTest.handsAreDownForFiveTicksAfterAnEntry`; il conto riparte solo con un annuncio nuovo (Task 3, `EntryClockTest.aSecondEntryRestarts`).
4. **R lasciato a metà, una schermata aperta, l'uscita o la morte mentre R conta, R tenuto oltre la fine**: le mani risalgono sempre. Task 4: `SuitHandsTest.handsAreDownOnlyWhileTheCountShows`, e il filmato con R ancora giù dopo la fine del conto.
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
| 9 il velo della stazione | nulla; prima del 7 | 2-6 |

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
record Sent(Kind kind, int entityId, Object detail, long gameTime)     // POSITION: l'id del giocatore; MOD: -1, l'id sta nel messaggio
enum Kind { ADD_ENTITY, REMOVE_ENTITY, EQUIPMENT, POSITION, MOD }    // detail: EQUIPMENT Map<EquipmentSlot, ItemStack>, MOD il messaggio, altrimenti null
List<Sent> packetsTo(ServerPlayer player)                            // come messagesTo: dalla nascita o dall'ultimo forgetPackets
void forgetPackets(ServerPlayer player)
void acknowledgeChunks(ServerPlayer player)                          // 1.21.1: connection.chunkSender.onChunkBatchReceivedByClient(64f); 1.20.1: nulla
record Slide(int steps, Vec3 target, int headSteps, float headYaw)
Slide slideOf(ServerPlayer player)                                   // i campi protetti di LivingEntity, letti da MockPlayer
```

---

### Task 1: Filmare, misurare, e vedere rosso il codice di oggi (il cancello)

**Files:**
- Modify: `tools/client/client_shot.sh` (elenco dei passi in testa, controllo dei passi, `--selftest`, `run_step`, `cleanup`, programmi richiesti), `tools/client/README.md`, `tools/README.md`
- Create: `tools/client/film.py`, `tools/client/m4e_shots.sh` (qui solo ingressi e uscita)

**Interfaces — Produces:** il passo `@filma <nome> <secondi>`; `python3 -I tools/client/film.py`, che scrive una riga in uscita e, accanto al film, un `.csv` con una riga per fotogramma:
- `ingresso <film> <riferimento.png> <centro>` → `<nome> fotogrammi=N prima=N dopo=N vuoti=N altri=N`
- `uscita <film>` → la stessa riga; il riferimento è l'ultimo fotogramma
- `--selftest` → `OK film`

- [ ] **Step 1: `@filma` nel `--selftest`, rosso.** Giusti: `@filma a 2`, `@filma a 2.5`. Sbagliati: `@filma a`, `@filma a zero`, `@filma a 31`, `@filma front 2`, due volte `@filma a 2`, `@filma a 2` con `@scatto a` (`steps_only` oggi prende un passo solo: lo si allarga). Run: `bash tools/client/client_shot.sh --selftest` → fallisce sul primo.
- [ ] **Step 2: Il passo.** Nome con `add_shot_name`, secondi con `is_seconds` e al più 30; senza `ffmpeg` errore prima di avviare, solo se il passo c'è. In sottofondo: `ffmpeg -nostdin -y -f x11grab -framerate 60 -video_size <L>x<A> -i "$DISPLAY" -t <secondi> -c:v ffv1 <cartella>/<nome>.mkv` con `-progress` su un file: il passo torna quando dice almeno 3 fotogrammi (al più 5 s, poi errore). Un altro `@filma`, gli scatti finali e la chiusura aspettano la fine e guardano tre cose, che se mancano fanno fallire la corsa: l'uscita di `ffmpeg`, `drop_frames` 0, almeno 58 fotogrammi al secondo. `cleanup` lo ferma prima di Xvfb; i `.mkv` di prima si tolgono all'avvio come i `.png`. `--selftest` → `OK passi`.
- [ ] **Step 3: `film.py`, prima il suo `--selftest`** con fotogrammi disegnati da numpy: tutti prima e poi dopo; un vuoto in mezzo; la tuta storta, cioè il centro delle luci spostato di 20 pixel con gli stessi bordi; il telaio visto di fronte, con meno di metà delle luci; una sagoma solo più in alto e una con le braccia che ondeggiano di 10 pixel, che valgono `dopo`; un'uscita con telaio e tuta fianco a fianco, che vale `altro`. Il film si legge a pezzi da un tubo di `ffmpeg` (`rawvideo`, `rgb24`), mai tutto in memoria. Di ogni fotogramma si prendono i pixel magenta con i loro bordi sinistro e destro, e i pixel rosso lampada con il loro centro orizzontale (le regole `magenta` e `luci` di `arm_measure.sh`). **Come si classifica**, in quest'ordine:
  - `vuoto`: i magenta sono meno di un quarto del riferimento;
  - `dopo`: i due bordi entro 14 pixel da quelli del riferimento e, negli ingressi, le luci almeno la metà e il loro centro entro `<centro>` pixel;
  - `prima`: i due bordi entro 14 pixel da quelli del primo fotogramma e, negli ingressi, le luci meno della metà del riferimento;
  - `altro`: tutto il resto.
- [ ] **Step 4: `m4e_shots.sh`**, sullo scheletro di `m4p1_shots.sh` e di `measure_lib.sh`, con `EXO_SHOT_PLAIN_VIEW=true` (spegne anche l'effetto della velocità sulla visuale) e **una corsa di `client_shot.sh` per corporatura**: F5 e F1 sono interruttori e si premono una volta sola. In ogni corsa:
  1. `exoframe debug wear [heavy] scrap 0 FF00FF FF00FF`, teletrasporto nel posto del telaio con yaw 180 e pitch 0, tre `@click sinistro` a vuoto con `@attendi 0.5` fra l'uno e l'altro (ognuno raddrizza il corpo del 30% a tick per cinque tick; senza attesa ne vale uno solo), `@attendi 1`, F5, F1, `@scatto riferimento`, `@filma fermo 4`, `@attendi 4` (`@filma` torna ai primi fotogrammi: senza attesa ciò che segue finisce nel film);
  2. `@tieni v 2`, `@attendi 1`: il telaio dipinto resta lì (`debug place` non prende colori);
  3. sei volte: teletrasporto a 1,3 blocchi davanti e girato verso il telaio, `@attendi 1` (il primo fotogramma fa da riferimento di `prima`), `@filma ingresso-<n> 3`, `@click destro`, `@attendi 3`; poi un blocco di pietra davanti al telaio (`setblock`), `@filma uscita-<n> 3`, `@tieni v 2`, `@attendi 1`, via la pietra. Si toglie solo lì: un `setblock` che non cambia nulla è un comando fallito, e ferma la corsa. Con la pietra chi esce va a sinistra, e telaio e tuta si vedono fianco a fianco; senza, il telaio nasconde la tuta.
- [ ] **Step 5: Le soglie.** Quelle dello Step 3 e `<centro>` 10 (5 per il pesante) vengono da una prova su disegni e scatti veri: le braccia a riposo spostano i bordi di 8-10 pixel; il centro delle luci sta fermo, e a 12 gradi, l'errore di oggi (G6), si sposta di 20 (10 nel pesante). Qui si confermano su `1.21.1-neoforge` con il film `fermo`, lungo un'ondeggiata intera: tutti i fotogrammi `dopo`, il centro fermo entro 3 pixel. Se no ci si ferma e si dice.
- [ ] **Step 6: Il cancello.** Sul codice di oggi, `1.21.1-neoforge` e `1.20.1-fabric`, per ognuna delle due corporature: `altri` ≥ 1 in **ogni** ingresso; `vuoti` ≥ 1 almeno in uno dei dodici ingressi; `altri` ≥ 1 almeno in una delle dodici uscite. L'attimo vuoto e quello doppio durano al più un fotogramma del client, capitano in meno di metà dei casi, e in una stessa corsa i due orologi restano sfasati allo stesso modo: se una delle due somme è zero si rifà la corsa, al più tre volte, poi ci si ferma e si dice. I numeri vanno nel rapporto e in `README.md`. Se la ripresa perde fotogrammi si rimpicciolisce lo schermo (854x480) e si rifà lo Step 5: non si allargano le soglie.
- [ ] **Step 7: Commit.**
