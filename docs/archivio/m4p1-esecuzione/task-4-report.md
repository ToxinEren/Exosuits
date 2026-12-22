# Task 4 — Uscita, morte, ingresso e raccolta per corporatura, con l'oggetto `heavy_exoframe`: rapporto

Stato: DONE. Commit `9b04077` sul ramo `m4p1-pesante` (BASE `4638590`), firmato, non spinto.

## Che cosa ho fatto

- `frame/FrameEntry.java`:
  - `enter`: lo spazio si misura con `SuitSize.standingBox(record.state().build(), spot)` (prima il riquadro di
    oggi). Javadoc: il riquadro in piedi della corporatura del record (0,8 x 2,97 il telaio di oggi, 0,8 x 4,95 il
    pesante, design exoframe pesante §3.3); per entrare nel pesante servono cinque blocchi liberi.
  - `exit`: legge lo stato indossato con `frames.get(player)` e ne prende la corporatura prima di `restingSpot` e di
    `leaveFrame` (dopo `exit` il record non e' piu' indossato, lo dice un commento); il controllo dell'altro telaio
    nel punto di riposo usa `SuitSize.standingBox(build, spot.position())`; `stepOut(player, left.get(), build)`. La
    guardia passa da `frames.wornFrameId(player).isEmpty()` a `worn.isEmpty()`: stesso significato, perche' sul server
    `get` e `wornFrameId` leggono lo stesso `FrameRecord` del dato salvato (`FrameStateAccessImpl.java:64-73`,
    `:255-258`). Javadoc: il riquadro della corporatura del record indossato (il pesante tocca anche un telaio fino a
    4,95 sopra i piedi), e il passo fuori con il riquadro del telaio lasciato, della sua corporatura; ho anche
    riallineato le righe del paragrafo, dove un "Il" restava a fine di una riga corta.
  - `stepOut(player, spot, build)`: gli occhi nel riquadro in piedi della corporatura del telaio appena lasciato
    (`SuitSize.standingBox(build, frame)`). Il passo resta a 1,0 dal centro: la larghezza e' la stessa (design §3.3).
    Javadoc aggiornato e riallineato.
  - `onDeath`: nessun cambio di codice. Il tipo dell'entita' lasciata alla morte viene gia' dal record
    (`FramePlacement.spawnView`, Task 1a) e il punto da `FramePlacement.groundBelow`, che resta con il riquadro di oggi
    (Decisione 19). Il test della morte e' quindi una guardia, non un passaggio da rosso a verde (vedi TDD).
- `content/ModItems.java`: `EXOFRAME` con `new ExoframeItem(FrameBuild.STANDARD, ...)`; `HEAVY_EXOFRAME`
  (`heavy_exoframe`, `new ExoframeItem(FrameBuild.HEAVY, new Item.Properties().stacksTo(1))`), subito dopo
  `EXOFRAME`, fuori da `ModCreativeTabs` (non toccato); `public static RegistrySupplier<ExoframeItem>
  frameItem(FrameBuild build)`, uno `switch` come `ModEntities.type`. Javadoc: senza ricetta, fuori dalla scheda e con
  l'icona di oggi, che arrivano con il pezzo che lo fa fabbricare (design exoframe pesante §6).
- `content/ExoframeItem.java`: il campo `private final FrameBuild build`, il costruttore
  `ExoframeItem(FrameBuild build, Item.Properties properties)` (`NullPointerException` per null) e `build()`; tolto il
  costruttore a un argomento, che aveva come unico chiamante `ModItems`. `useOn` crea `new FrameState(cfg, build)`, il
  resto com'era; `pickedUp` da' `new ItemStack(ModItems.frameItem(state.build()).get())`. Javadoc della classe (la
  corporatura dell'oggetto e della raccolta, design exoframe pesante §2.2, §6), di `pickedUp` e di `useOn` (lo stato
  della corporatura dell'oggetto, il riquadro della sua corporatura in `FramePlacement.place`).
- `lang/en_us.json`: `item.redstone_exoframes.heavy_exoframe` "Heavy Exoframe", subito dopo
  `item.redstone_exoframes.exoframe` (l'ordine di `ModItems`).
- `models/item/heavy_exoframe.json` (nuovo): `minecraft:item/generated` con `layer0`
  `redstone_exoframes:item/exoframe`; e' identico byte per byte a `models/item/exoframe.json` (`cmp`), con la stessa
  forma di `exoframe_heavy_torso.json`.
- `gametest/GameTestKit.java`:
  - `useExoframeItem(..., ItemStack, ...)` chiama `stack.getItem().useOn(...)` invece di
    `ModItems.EXOFRAME.get().useOn(...)`; le chiamate di oggi passano uno stack di `EXOFRAME`, quindi per loro nulla
    cambia. Javadoc aggiornato.
  - Correzione 1 della revisione del Task 3: `frameWithStowedBoots` crea l'entita' con
    `spawnFrame(level, frameId, feet, 0f, state.build())`; i sei chiamanti di oggi passano stati di oggi. Javadoc
    aggiornato.
- `gametest/HeavyFrameGameTests.java`: i cinque test nuovi (sotto), le costanti `EXOFRAME_ITEM`,
  `HEAVY_EXOFRAME_ITEM`, `WORN_FEET` (3,5; 2; 3,5), `GALLERY_FEET` (5,5; 2; 1,5) e `ITEM_STONE` (3, 1, 3), e gli aiuti
  privati `assertDeathLeavesAHeavy`, `firstById`, `sixScrapPieces`, `pickUp` (lo stesso clic di
  `FrameItemGameTests.pickUp`, che e' privato in un file fuori dalla lista) e `removeFramesAndDrops` (record piazzati
  nella struttura, anche senza entita', entita' e oggetti a terra: come la pulizia di `FrameItemGameTests`).
  - Correzione 2 della revisione del Task 3: in `assertReplaced`, dopo le asserzioni di prima, `back.tick()` e poi
    `!back.isRemoved() && level.getEntity(frameId) == back`: un `heavy_exoframe` (e un `exoframe`) del tipo giusto
    vive oltre il suo primo tick, nei due versi, sulle quattro varianti. Il numero dei test non cambia.
  - Correzione 3: il Javadoc della classe riallineato (niente piu' riga corta "id dei due torsi"), con i temi nuovi.
- `docs/compat.md`:
  - nella voce `CompatEntity` ("Uso"): l'ingresso, l'uscita e il passo fuori (`FrameEntry`) con il riquadro in piedi
    della corporatura del record (design exoframe pesante §3.3), cinque blocchi liberi per entrare nel pesante, la sua
    uscita rifiutata dove il riquadro alto 4,95 tocca un altro telaio, la morte che lascia il pesante anche dove non
    sta; la riga "`FramePlacement.groundBelow` resta con il riquadro di oggi: con la stessa larghezza il risultato e'
    lo stesso", con il perche' e la deviazione dalla lettera di design §3.3 (che lo elenca fra i posti con il riquadro
    della corporatura), senza citare il piano; i tre test in mondo nuovi di quell'area;
  - dopo il paragrafo "L'oggetto telaio raccolto": "L'oggetto per corporatura" (la raccolta da'
    `ModItems.frameItem(state.build())`, `exoframe` o `heavy_exoframe`, con le stesse chiavi; ogni oggetto posa un
    telaio della sua corporatura; `heavy_exoframe` in pile da 1, senza ricetta, fuori dalla scheda, con l'icona di
    `exoframe`) e i due test in mondo dell'oggetto.

## Test

Test in mondo nuovi (5; 290 -> 295), in `HeavyFrameGameTests`; ogni test mette i giocatori in sopravvivenza (quello
dell'oggetto e' di `Compat.gameTests().survivalPlayer`) e pulisce in `finally`:

- `heavyDeathLeavesAHeavy`, nella forma di `ExoframeGameTests.deathLeavesTheFrameWithEverythingInside`:
  - primo passo: elmo di ferro (danno 5) in testa, `wearFrameAt` di uno `scrapState(..., 5_000, HEAVY)` in
    (3,5; 2; 3,5): l'elmo si stiva; `kill()`. Dopo (`assertDeathLeavesAHeavy`): giocatore morto, nessun record
    indossato, nessun segnaposto; il record piazzato ai piedi, nella dimensione del test, con lo stesso oggetto stato
    (pesante, sei pezzi, la stessa cella) e `hasStowed`; l'entita' e' un `heavy_exoframe` nel punto, non tolta; nessun
    oggetto a terra entro 2,5 dai piedi (`deathDrops`); l'elmo stivato e' uno solo, uguale, con il danno 5
    (`assertOneStowedHelmet` su `takeStowedOfPlaced`);
  - secondo passo (Review Focus 3): un secondo giocatore (il primo e' morto) in una galleria alta 3 (pavimento di
    pietra in y 1 e soffitto di pietra in y 5, x 4..6, z 0..2; piedi in (5,5; 2; 1,5)), vestito con
    `DebugWear.wear(p, HEAVY, sei pezzi Rottame intatti)`, l'elmo stivato a mano con `frames.stow` (DebugWear non
    stiva), `SuitSize.tick` e un `doTick()`: premessa `Pose.SWIMMING`; stato, cella e piedi letti subito prima di
    `kill()` (il tick del giocatore puo' aver consumato la cella); poi le stesse asserzioni.
- `heavyEntryNeedsFiveFreeBlocks`, nella forma di `ExoframeGameTests.enterRefusedUnderLowCeiling`: un pesante
  piazzato, carico e del giocatore in `PLACED_HEAVY_FEET` (1,5; 1; 6,5), il giocatore con un elmo di ferro; una lastra
  di pietra in alto nel blocco 4 sopra i piedi (faccia di sotto a 4,5): `enter` falso, `assertNotEntered` (record ed
  entita' al loro posto, nessun record indossato, l'elmo in testa, nessun segnaposto) e un solo messaggio
  `ExoframeItem.NO_ROOM`; tolta la lastra, pietra nel blocco 5 sopra i piedi (faccia di sotto a 5,0): `enter` vero, il
  pesante indossato e i segnaposto del pesante per id.
- `heavyExitIsRefusedWhereTheHeavyBoxTouchesAFrame` (Review Focus 2), nella forma di
  `CarryOverGameTests.exitRefusedOverAnotherFrame`, con i numeri del brief: il pesante indossato in (3,5; 2; 3,5) con
  un elmo stivato, un telaio di oggi piazzato in (3,5; 5,5; 3,5): `exit` falso, lo stesso record indossato, i
  segnaposto del pesante per id, nessun elmo di ferro sul giocatore, nulla piazzato, il giocatore fermo, un messaggio
  `FRAME_TAKEN`; il telaio "spostato" in (3,5; 7,0; 3,5) (tolto con `removeFrame` e piazzato di nuovo: l'entita' e'
  immobile e il record tiene la posizione): `exit` vero, l'elmo di nuovo in testa, l'entita' del record lasciato e'
  un `heavy_exoframe`.
- `heavyPickUpGivesAHeavyItem`: il pesante vuoto di A, sbloccato e rinforzato (stato scritto cosi'), in
  `PLACED_HEAVY_FEET`; B accovacciato a mano vuota, clic a un metro dai piedi: `SUCCESS`, record ed entita' tolti; B ha
  un solo `redstone_exoframes:heavy_exoframe` e nessun `redstone_exoframes:exoframe` (per id, in tutto l'inventario e
  sul cursore), e i dati dell'oggetto sono `FrameItemData(Optional.of(A), true, true, Optional.empty(), Map.of())`.
- `heavyItemPlacesAHeavyFrame` (Decisione 17): giocatore di `survivalPlayer`, portato nella struttura; pietra in
  (3, 1, 3) con premessa sui cinque blocchi liberi sopra; `useExoframeItem(helper, p, new
  ItemStack(ModItems.HEAVY_EXOFRAME.get()), ITEM_STONE, true)`: l'entita' e' un `heavy_exoframe`, il record e' `HEAVY`,
  di `p`, senza pezzi ne' cella; la pila e' consumata (lo stack e la mano principale sono vuoti).

Rafforzato: `wrongTypeEntityIsReplacedByTheRecordsType` (correzione 2, in `assertReplaced`).

JUnit: nessuno nuovo (462, come vuole la tabella).

## TDD

Le uscite stanno in `task-4-prove/tdd/` (log di Gradle, `server.log` del server dei test, righe OK/FAIL), sotto
`/home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/`.

- RED 1, compilazione (Step 2). Con i cinque test scritti e `GameTestKit` gia' corretto:
  `./gradlew --console=plain :1.21.1-neoforge:build` -> `BUILD FAILED in 2s`, un solo errore:

  ```
  HeavyFrameGameTests.java:754: error: cannot find symbol
              ItemStack stack = new ItemStack(ModItems.HEAVY_EXOFRAME.get());
    symbol:   variable HEAVY_EXOFRAME
    location: class ModItems
  1 error
  ```

  Atteso: l'oggetto del pesante non esisteva; ogni altro simbolo dei test c'era gia'.
- RED 2, comportamento (un'esecuzione in piu', con l'ordine dei passi 3 e 4 scambiato). Per vedere ogni test nuovo
  fallire per la sua ragione ho fatto prima la sola registrazione dell'oggetto (`HEAVY_EXOFRAME`, `frameItem`, il
  costruttore con la corporatura e `build()`, il modello, la chiave del nome), lasciando com'erano `useOn` (stato di
  oggi), `pickedUp` (sempre `exoframe`) e i riquadri di `FrameEntry`. `bash tools/run_gametests.sh 1.21.1-neoforge` ->
  `FAIL 1.21.1-neoforge: Gradle e' uscito con 1`, con 295 test avviati e nel log esattamente questi quattro:

  ```
  redstone_exoframes:heavy_entry_needs_five_free_blocks failed at -6792487, -60, 8322629! entered the heavy under a slab 4.5 above the feet
  redstone_exoframes:heavy_exit_is_refused_where_the_heavy_box_touches_a_frame failed at -6792474, -60, 8322629! exit with a frame 3.5 above the feet accepted
  redstone_exoframes:heavy_pick_up_gives_a_heavy_item failed at -6792461, -60, 8322629! B has 0 redstone_exoframes:heavy_exoframe and 1 redstone_exoframes:exoframe, expected one and none
  redstone_exoframes:heavy_item_places_a_heavy_frame failed at -6792448, -60, 8322629! the heavy item placed a redstone_exoframes:exoframe
  4 required tests failed :(
  ```

  Atteso: il riquadro di oggi (2,97) passa sotto la lastra a 4,5 e non arriva al telaio 3,5 sopra i piedi; la raccolta
  dava sempre `exoframe`; `useOn` creava uno stato di oggi. `heavyDeathLeavesAHeavy` passava gia' (il tipo alla morte
  viene da `spawnView` dal Task 1a): e' una guardia della linea di design §6. Anche
  `wrongTypeEntityIsReplacedByTheRecordsType` con il tick nuovo passava (il tipo giusto resta, come deve).
- GREEN (Step 5), dopo i riquadri di `FrameEntry` e `useOn`/`pickedUp`:
  `./gradlew --console=plain :1.21.1-neoforge:build` -> `BUILD SUCCESSFUL in 8s`;
  `bash tools/run_gametests.sh 1.21.1-neoforge` ->
  `OK 1.21.1-neoforge: 295 test obbligatori passati, nessun avviso fuori elenco` (`All 295 required tests passed :)`).
  Dopo il GREEN ho cambiato solo Javadoc (righe oltre 120 caratteri riallineate); i comandi di fine task girano sui
  file finali.

## Comandi di fine task

Tutti dopo l'ultimo cambio dei file del commit (dopo, solo questo rapporto), in quest'ordine, da uno script nel blocco
appunti che li lancia uno dopo l'altro (una sola esecuzione di Gradle alla volta), dalle 23:56:48 alle 00:00:00 UTC.
Le uscite stanno in `task-4-prove/fine/` (`fine-build.log`, `fine-junit.txt`, `fine-junit-failures.txt`,
`fine-checks.txt`, `gametests-full.txt`, `gametests.txt`, `fine-status.txt`).

- `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build
  :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` ->
  `BUILD SUCCESSFUL in 28s` (52 task, 37 eseguiti). I JUnit delle quattro varianti sono girati in questa build
  (rapporti XML delle 23:56:57-23:57:17).
- Il conto dei JUnit della tabella (il comando del brief):

  ```
  1.20.1-forge 462
  1.20.1-fabric 462
  1.21.1-fabric 462
  1.21.1-neoforge 462
  ```

  nessun fallimento ne' errore nei rapporti XML (`failures=0 errors=0` sulle quattro).
- `bash tools/check_sources.sh` -> `OK sources`
- `bash tools/check_jars.sh` -> `OK jars`
- `bash tools/check_data.sh` -> `OK data`
- `bash tools/check_art.sh` -> `OK art`
- `bash tools/client/arm_measure.sh --selftest` -> `OK arm_measure`
- `bash tools/client/client_shot.sh --selftest` -> `OK passi`
- `bash tools/run_gametests.sh` (uscita 0):

  ```
  OK 1.20.1-forge: 295 test obbligatori passati, nessun avviso fuori elenco
  OK 1.20.1-fabric: 295 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-fabric: 295 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-neoforge: 295 test obbligatori passati, nessun avviso fuori elenco
  ```

- Commit `9b04077` ("frame, content: uscita, morte, ingresso e raccolta con il riquadro e l'oggetto del pesante"),
  con i file per nome come nel brief (`git add` di `gametest/` ha preso solo i due file cambiati li'), con un corpo
  come i commit dei task di prima e le righe di attribuzione dell'ambiente in fondo; firmato dall'ambiente (`gpgsig`
  nel commit). `git status` pulito dopo il commit; nulla in `graphify-out/` o in `.superpowers/` e' entrato.

## File cambiati

- `src/main/java/com/toxineren/exoframes/frame/FrameEntry.java`
- `src/main/java/com/toxineren/exoframes/content/ModItems.java`
- `src/main/java/com/toxineren/exoframes/content/ExoframeItem.java`
- `src/main/resources/assets/redstone_exoframes/lang/en_us.json`
- `src/main/resources/assets/redstone_exoframes/models/item/heavy_exoframe.json` (nuovo)
- `src/main/java/com/toxineren/exoframes/gametest/HeavyFrameGameTests.java`
- `src/main/java/com/toxineren/exoframes/gametest/GameTestKit.java`
- `docs/compat.md`

## Revisione di me stesso

Riletto il diff intero:

- Completezza: i cinque test del brief con le loro asserzioni (anche "nulla cade a terra", i due passi della morte, il
  messaggio `NO_ROOM` e quello `FRAME_TAKEN`, il riquadro di 7,0 per il telaio spostato, l'id `heavy_exoframe` e
  nessun `exoframe`, la pila consumata); `enter`, `exit` e `stepOut` con il riquadro della corporatura e i loro
  Javadoc; `groundBelow` non toccato; `HEAVY_EXOFRAME`, `frameItem`, `ExoframeItem(FrameBuild, Item.Properties)`,
  `build()`, `useOn`, `pickedUp`; il modello e la chiave del nome con il testo della tabella "Testi"; `useExoframeItem`
  con l'oggetto dello stack; le tre correzioni della revisione del Task 3; `docs/compat.md` con la riga di
  `groundBelow`.
- Il telaio di oggi resta com'e': per `STANDARD` i riquadri di `enter`, `exit` e `stepOut` sono quelli di prima
  (`standingBox(feet)` vale `STANDARD`, stessa espressione); `EXOFRAME` ha lo stesso id e le stesse proprieta', posa
  uno stato `STANDARD` come `new FrameState(cfg)`, e la raccolta di un telaio di oggi da' ancora `exoframe`. I 290 test
  in mondo di prima passano sulle quattro varianti, e `useExoframeItem` per le chiamate di oggi chiama lo stesso
  `useOn`.
- Nessun avviso nuovo nel log (il controllo di `run_gametests.sh` lo dice sulle quattro varianti).
- Regole: Javadoc e commenti in italiano con apostrofi ASCII (nel Java l'unico carattere non ASCII aggiunto e' `§`);
  messaggi delle asserzioni in inglese; si cita solo il design (anche in `docs/compat.md`, dove la deviazione di
  `groundBelow` cita design §3.3 e non il piano); nessun nome vietato nelle righe aggiunte (grep sul diff in stage);
  righe aggiunte entro 120 caratteri (controllate dopo il GREEN, cinque Javadoc riallineati); `git diff --check`
  pulito; solo i file della lista del task.
- Che cosa nessun test distingue: il riquadro di `stepOut`. Dopo l'uscita il giocatore ha la grandezza del gioco
  (occhi a 1,62 dai suoi piedi) e il telaio sta sul suolo sotto di lui, quindi il riquadro del pesante cambia l'esito
  solo se gli occhi stanno fra 2,97 e 4,95 sopra i piedi del telaio: un giocatore che esce tra circa 1,35 e 3,33 sopra
  il suolo (in volo in creativa, in un salto o in caduta). Con il riquadro di oggi resterebbe li', e il clic dopo
  prenderebbe il pesante. Nessuno dei cinque test lo prova e non ne ho aggiunto un sesto: il numero 295 e' fissato
  dalla tabella. Il cambio e' un argomento in piu' a `standingBox`, con la corporatura letta nello stesso punto di
  quella del controllo dell'uscita, che il test dell'uscita prova.
- La guardia di `exit` passa da `wornFrameId(player)` a `get(player)` (serve lo stato per la corporatura): sul server
  le due letture vengono dallo stesso `FrameRecord`, quindi i casi "non indossa un telaio" sono gli stessi; i test di
  oggi sull'uscita (spettatore, giocatore senza vita, nessun telaio) passano.
- Duplicazioni volute: `pickUp` e la pulizia dei record piazzati nella struttura ripetono quelle di
  `FrameItemGameTests`, dove sono private e il file non e' nella lista del task.

## Problemi e preoccupazioni

Nessuna che blocchi. Da sapere:

- Questo task non ha girato il client vero ne' il server dedicato: i suoi passi non li prevedono. L'oggetto nuovo
  ha il modello identico byte per byte a quello di `exoframe` (stessa texture, che esiste), quindi nel client non ci
  si aspetta un avviso di modello mancante; lo vedranno le prove della parte (sequenze e server dedicato).

- Il grafo di `graphify-out/` e' indietro rispetto al codice: `ModItems.HEAVY_EXOFRAME` e `frameItem`,
  `ExoframeItem.build()` e il costruttore nuovo (quello a un argomento non c'e' piu'), la firma nuova di
  `FrameEntry.stepOut`, i cinque test e gli aiuti nuovi di `HeavyFrameGameTests`. Non l'ho aggiornato (lo fa chi
  coordina).
- Il test della morte e' una guardia: passava gia' prima dei cambi di questo task (il tipo alla morte viene da
  `spawnView` dal Task 1a). Lo dice la sezione TDD.
- Fuori dalla lista, non toccati e ancora giusti: il Javadoc di `ModCreativeTabs` elenca gli oggetti della scheda
  (l'oggetto del pesante non c'e', come vuole il brief); `GameTestKit.useExoframeItemOnSide` usa sempre l'oggetto di
  oggi (lo mette in mano lui stesso). Ricetta, scheda creativa e icona propria di `heavy_exoframe` sono della 4p-2;
  un jar senza il pesante perde gli oggetti `heavy_exoframe` come ogni oggetto di una mod tolta (design §2.7).
