# Task 3 — Il telaio piazzato: rapporto

Stato: DONE. Commit `961e957` sul ramo `m4p1-pesante` (BASE `00b5380`), firmato, non spinto.

## Che cosa ho fatto

- `entity/ExoframeEntity.java`:
  - `alignToRecord` (il confronto del primo tick sul server): oltre a "nessun record" e "record in un'altra
    dimensione", si elimina (`discard()`, falso) anche se `getType() != ModEntities.type(record.state().build()).get()`.
    Il controllo sta prima dello spostamento e del riassunto; in silenzio, senza righe nel log (nessun avviso nuovo).
    Il riallineamento la ricrea poi con `FramePlacement.spawnView`, che sceglie il tipo dal record (Task 1a).
  - Javadoc della classe, di `tick` e di `alignToRecord`: il tipo e' la corporatura del record, l'entita' dell'altro
    tipo si elimina e il riallineamento la ricrea del tipo giusto (design exoframe pesante §2.7, §6); cosi' si
    sostituisce anche un'entita' di un jar piu' vecchio, del tipo di oggi su un record del pesante.
  - Culling: `getBoundingBoxForCulling()` = `getBoundingBox().inflate(m, 0, m)` con `m = build().placedCullingMargin()`
    (1,0 per `STANDARD`, lo stesso valore di prima; 1,3 per `HEAVY`), con il Javadoc (design exoframe pesante §3.3).
    Tolta la costante privata `CULLING_INFLATE` e l'import di `SuitSize`, che serviva solo a lei.
- `frame/FramePlacement.java`: `place` misura `SuitSize.standingBox(state.build(), feet)` (prima il riquadro di oggi);
  il Javadoc lo dice (0,8 x 2,97 il telaio di oggi, 0,8 x 4,95 il pesante, design exoframe pesante §3.3).
  `groundBelow` non cambia.
- `command/ExoframeCommand.java`: sotto `place` un letterale `heavy` con `bare` e `scrap`;
  `place(context, build, scrap, feedback)` crea `new FrameState(cfg, build)`; i rami di oggi passano
  `FrameBuild.STANDARD` e restano com'erano (stesse chiavi, stesso comportamento). Javadoc della classe (le due forme
  nuove, design exoframe pesante §6.1) e del metodo.
- `lang/en_us.json`: `commands.redstone_exoframes.debug.place.heavy_bare` "Placed a bare heavy exoframe" e
  `...place.heavy_scrap` "Placed a scrap heavy exoframe", subito dopo `place.scrap`.
- `gametest/HeavyFrameGameTests.java`: i tre test nuovi (sotto), due costanti (`EXOFRAME_TYPE`,
  `HEAVY_EXOFRAME_TYPE`), tre aiuti privati (`assertReplaced`, `assertBoxAndCulling`, `typeId`), il Javadoc della
  classe; il Javadoc di `PLACED_HEAVY_FEET` e `PLACED_TODAY_FEET` non e' piu' "del test del registro" (le usano anche
  i test nuovi). `GameTestKit` non cambia: gli aiuti che servivano c'erano gia'.
- La correzione dalla revisione del Task 2 (Minor 3), in `heavyRecordIsSavedAndReadBack`: le etichette delle
  asserzioni dicono "as saved" invece di "in the file" (`asSaved` al posto di `inFile`, "read back differs from the
  entry as saved"), e i Javadoc del test e di `assertSavedAndReadBack` dicono "come li scrive il salvataggio
  (`GameTests.registryContents`, il tag in memoria, non i byte del file)" e "quella salvata". Il comportamento non
  cambia. Le due etichette "registry file not written" e "registry file not read back" restano: parlano davvero del
  file.
- `docs/compat.md`: nella voce `CompatEntity` ("Uso") il primo tick del telaio piazzato con il tipo, il riallineamento
  che lo ricrea del tipo giusto, il culling per corporatura (1,0 e 1,3), `FramePlacement.place` con il riquadro della
  corporatura (anche per `debug place heavy`), e i tre test in mondo nuovi; nella voce `ExoframeEntityRenderer` il
  culling con i due margini.

## Test

Test in mondo nuovi (3; 287 -> 290), in `HeavyFrameGameTests`:

- `wrongTypeEntityIsReplacedByTheRecordsType`: un record piazzato `HEAVY` (`Compat.frameState().place`, yaw 30) con
  un'entita' `exoframe` e il suo id (`spawnFrame(..., STANDARD)`), e al contrario un record `STANDARD` (yaw -60) con
  un'entita' `heavy_exoframe`. Il primo tick di ciascuna lo da' il test subito dopo l'aggiunta al livello (come
  `ExoframeGameTests.frameEntityKeepsItsIdentityAndSummary`): con un passo ritardato le verifiche del riallineamento
  di altri test, che condividono il livello e la memoria di `FrameRealign`, potrebbero ricreare l'entita' prima delle
  asserzioni. Dopo il tick: `isRemoved()` e `level.getEntity(id) == null`. Poi `FrameRealign.checkNow(level)` due
  volte di fila; per ciascun record: `level.getEntity(id)` e' un'entita' nuova (non quella eliminata), del tipo della
  corporatura del record (`heavy_exoframe` / `exoframe`, per id di registro), nel punto e con l'orientamento del
  record, una sola con quell'id attorno al punto, e il record e' ancora li' con la sua corporatura. Nessuna asserzione
  sul numero restituito da `checkNow`. Pulizia per id (record tolti, entita' scartate) anche se fallisce.
- `placedHeavyHasItsBoxAndCulling`: un pesante piazzato con `placeFrame` (stato `HEAVY`): piedi nel punto, 0,8 x
  4,95, riquadro uguale (`near`) a quello atteso scritto con i numeri, e `getBoundingBoxForCulling()` uguale al
  riquadro allargato di 1,3 in x e z, stessa altezza; il telaio di oggi piazzato: 0,8 x 2,97, allargato di 1,0.
- `debugPlaceHeavyBareAndScrap`, nella forma di `ExoframeGameTests.debugPlaceBareAndScrap`, con `exoframeCommand`
  (che da' il risultato): `debug place heavy bare` da' 1, un `heavy_exoframe` ai piedi del giocatore (pietra sotto),
  record `HEAVY` del giocatore, senza pezzi ne' cella, yaw 90; `debug place heavy scrap` altrove (giocatore due blocchi
  sopra il suolo, il comando cerca il suolo) da' 1, `heavy_exoframe`, record `HEAVY` del giocatore con i sei pezzi
  Rottame e la cella carica; in un terzo punto, con un blocco di pietra nel blocco 4 sopra i piedi (faccia di sotto a
  4,0), `debug place heavy scrap` da' 0 e nulla e' piazzato (`assertNothingPlacedAt`), e li' `debug place scrap` (il
  telaio di oggi, 2,97) da' 1, un `exoframe` con record `STANDARD`.

JUnit: nessuno nuovo (462 come prima, come vuole la tabella).

## TDD

- RED. `./gradlew --console=plain :1.21.1-neoforge:build` -> `BUILD SUCCESSFUL` (i test nuovi usano solo API che
  c'erano gia': i comandi sono stringhe). Poi `bash tools/run_gametests.sh 1.21.1-neoforge` ->
  `FAIL 1.21.1-neoforge: Gradle e' uscito con 1`, con nel log esattamente i tre test nuovi, ciascuno per la ragione
  attesa:

  ```
  redstone_exoframes:wrong_type_entity_is_replaced_by_the_records_type failed at -14166689, -60, 373938! a redstone_exoframes:exoframe on a record of the other build is still in the level after its first tick
  redstone_exoframes:placed_heavy_has_its_box_and_culling failed at -14166676, -60, 373938! the placed heavy: culling box AABB[-1.4166675900000006E7, -59.0, 373943.09999999404] -> [-1.4166673099999994E7, -54.05000019073486, 373945.90000000596], expected the box widened by 1.3 on the sides
  redstone_exoframes:debug_place_heavy_bare_and_scrap failed at -14166767, -60, 373952! Incorrect argument for command at position 21: ...bug place <--[HERE]
  3 required tests failed :(
  ```

  Atteso: senza il controllo del tipo l'entita' sbagliata resta; il culling era allargato di 1,0 per ogni tipo (x da
  ...675,9 a ...673,1: 0,8 + 2 x 1,0); il ramo `heavy` di `place` non esisteva. Il riquadro 0,8 x 4,95 del pesante
  piazzato passava gia' (il tipo e' del Task 1a): il test e' fallito sul culling.
- GREEN. Dopo i passi 3 e 4: `./gradlew --console=plain :1.21.1-neoforge:build` -> `BUILD SUCCESSFUL`;
  `bash tools/run_gametests.sh 1.21.1-neoforge` ->
  `OK 1.21.1-neoforge: 290 test obbligatori passati, nessun avviso fuori elenco` (`All 290 required tests passed :)`).
  Le righe WARN ed ERROR del log sono le stesse di prima (quelle volute dai test di oggi), nessuna nuova.

## Client vero (Step 5)

`EXO_ACCEPT_EULA=true bash tools/client/client_shot.sh 1.21.1-neoforge
.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-3-prove/piazzato-debug "@attendi 12"
"tp Exo 0.5 -60 0.5 180 0" "execute as Exo run exoframe debug place heavy scrap"
"execute if entity @e[type=redstone_exoframes:heavy_exoframe,x=0.5,y=-60,z=0.5,distance=..0.2]"
"tp Exo 0.5 -60 -8.5 0 0" "@attendi 3" "@scatto piazzato-debug"` -> uscita 0 in 80 s, `log-check.txt` vuoto (0
byte), "log: nessun avviso o errore del mod fuori dall'elenco degli avvisi voluti". In `rcon.log` il comando risponde
"Placed a scrap heavy exoframe" (la chiave nuova) e il controllo `execute if entity` "Test passed, count: 1"; nel
`server.log` "Frame ... placed by Exo in minecraft:overworld at 0.50, -60.00, 0.50".

Lo scatto: `/home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/task-3-prove/piazzato-debug/piazzato-debug.png`.
Il pesante e' intero, dall'elmo ai piedi, dentro lo scatto, con i pezzi Rottame. Guardato a vista e misurato: la
differenza con lo scatto vuoto del Task 1d dallo stesso punto (`task-1d-prove/cancello/1.21.1-neoforge/vuoto.png`),
nel riquadro 660x380+0+0 (fuori dalla mano e dalla barra, che qui sono visibili), con `compare -fuzz 8%` e un'apertura
di 1 pixel, ha il riquadro `154x226+403+120`: uguale a quello dello scatto `piazzato-pesante` del Task 1d sulla stessa
variante (il pesante lasciato con V) e a `SIL_RECT` di `m4p1_shots.sh`. Rispetto a quello scatto cambiano solo
l'interfaccia visibile (mano, mirino, barra) e una piccola ombra fra le gambe (opzioni predefinite, senza
`EXO_SHOT_PLAIN_VIEW`).

## Comandi di fine task

Tutti dopo l'ultimo cambio dei file del commit (dopo, solo questo rapporto), in quest'ordine. Le uscite stanno in
`task-3-prove/fine/` (`fine-build.log`, `fine-junit.txt`, `fine-checks.txt`, `gametests.txt`); quelle di RED e
GREEN in `task-3-prove/tdd/` (log di Gradle, `server.log` del server dei test, le righe OK/FAIL di
`run_gametests.sh`); l'esecuzione del client vero in `task-3-prove/piazzato-debug/` (con le due maschere della
sagoma, `silhouette-diff.png` e `silhouette-diff-1d.png`). Le cartelle sono sotto
`/home/user/exosuits/.superpowers/sdd/2026-12-11-m4p1-pesante-dentro-e-fuori/`.

- `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build
  :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` ->
  `BUILD SUCCESSFUL in 27s` (52 task, 31 eseguiti). I JUnit di 1.21.1-neoforge erano aggiornati dalla build GREEN
  dello stesso codice (23:00); quelli delle altre tre girati in questa build (23:04).
- Il conto dei JUnit della tabella:

  ```
  1.20.1-forge 462
  1.20.1-fabric 462
  1.21.1-fabric 462
  1.21.1-neoforge 462
  ```

  nessun fallimento ne' errore nei rapporti XML.
- `bash tools/check_sources.sh` -> `OK sources`
- `bash tools/check_jars.sh` -> `OK jars`
- `bash tools/check_data.sh` -> `OK data`
- `bash tools/check_art.sh` -> `OK art`
- `bash tools/client/arm_measure.sh --selftest` -> `OK arm_measure`
- `bash tools/client/client_shot.sh --selftest` -> `OK passi`
- `bash tools/run_gametests.sh` (uscita 0):

  ```
  OK 1.20.1-forge: 290 test obbligatori passati, nessun avviso fuori elenco
  OK 1.20.1-fabric: 290 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-fabric: 290 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-neoforge: 290 test obbligatori passati, nessun avviso fuori elenco
  ```

- Commit `961e957` ("entity, frame, command: il telaio piazzato del suo tipo al primo tick, il culling e il riquadro
  del pesante, debug place heavy"), con i file per nome come nel brief; firmato dall'ambiente (`gpgsig` nel commit),
  con le righe di attribuzione dell'ambiente in fondo. `git status` pulito dopo il commit; nulla in `graphify-out/`
  o in `.superpowers/` e' entrato.

## File cambiati

- `src/main/java/com/toxineren/exoframes/entity/ExoframeEntity.java`
- `src/main/java/com/toxineren/exoframes/frame/FramePlacement.java`
- `src/main/java/com/toxineren/exoframes/command/ExoframeCommand.java`
- `src/main/resources/assets/redstone_exoframes/lang/en_us.json`
- `src/main/java/com/toxineren/exoframes/gametest/HeavyFrameGameTests.java`
- `docs/compat.md`

## Revisione di me stesso

Riletto il diff intero:

- Completezza: i tre test del brief, con tutte le loro asserzioni (anche "nessuna asserzione sul numero restituito",
  e il caso al contrario); il controllo del tipo nel posto del brief, con i Javadoc della classe e del metodo; il
  culling con `build().placedCullingMargin()` e `CULLING_INFLATE` tolta; `place` con il riquadro della corporatura
  e il suo Javadoc; i due rami e le due chiavi con i testi della tabella "Testi"; `docs/compat.md`; la correzione
  "as saved". Le forme di oggi del comando non cambiano (stesse chiavi, `FrameBuild.STANDARD`, stesso stato).
- Il telaio di oggi resta com'e': per `STANDARD` il riquadro di `place` e' quello di prima
  (`standingBox(feet)` vale `STANDARD`), il culling 1,0 (lo prova ancora `frameEntityHasTheSuitBox`), e i 287 test
  in mondo di prima passano sulle quattro varianti.
- Nessun avviso nuovo: l'entita' del tipo sbagliato si elimina in silenzio, come quella senza record.
- Regole: commenti e Javadoc in italiano con apostrofi ASCII (nel Java l'unico carattere non ASCII aggiunto e' `§`,
  come nel resto del codice); messaggi delle asserzioni in inglese; nei commenti si cita solo il design; nessun nome
  vietato nelle righe aggiunte (controllato con grep); righe entro 120 caratteri (l'unica a 121 nel comando,
  `ExoframeCommand.java:90`, c'era gia'); `git diff --check` pulito; solo i file della lista del task.
- Scelta nei test: in `wrongTypeEntityIsReplacedByTheRecordsType` il primo tick lo da' il test (`frame.tick()`)
  subito dopo `addFreshEntity`, invece di aspettare quello del server. Con un passo ritardato due verifiche di fila
  del riallineamento fatte da un altro test (per esempio `missingEntityIsRecreated`, che chiama `checkNow` due volte)
  potrebbero ricreare l'entita' prima delle asserzioni e rendere falso `getEntity(id) == null`. E' la strada di
  `frameEntityKeepsItsIdentityAndSummary`; che il server chiami quel tick e' gia' provato da
  `entityWithoutRecordDiscardsItself` ed `entityOfRecordInAnotherDimensionDiscardsItself`, che passano dallo stesso
  `alignToRecord`. Lo dice il Javadoc del test.
- Nel test del comando il rifiuto si prova con `debug place heavy scrap` (poi `debug place scrap` nello stesso
  punto): stesso contenuto, corporatura diversa, quindi il rifiuto viene solo dal riquadro.

## Problemi e preoccupazioni

Nessuna che blocchi. Da sapere:

- Il grafo di `graphify-out/` e' indietro rispetto al codice: i tre test e gli aiuti nuovi di
  `HeavyFrameGameTests`, la firma nuova di `ExoframeCommand.place` (con la corporatura) e la costante
  `ExoframeEntity.CULLING_INFLATE` tolta. Non l'ho aggiornato (lo fa chi coordina).
- Fuori dai file del task, quindi non toccati: il Javadoc della classe `FrameRealign` dice ancora solo che "l'entita'
  senza record si elimina da se' al primo tick" (vero, ma non nomina il tipo ne' la dimensione); `README.md`, nella
  riga "Comandi", non nomina ancora `debug wear heavy` (Task 1a) ne' `debug place heavy` (gli indici e il README sono
  degli ultimi compiti della parte, design §6).
- `GameTestKit.frameWithStowedBoots` (`GameTestKit.java:356-366`) crea sempre l'entita' del tipo di oggi
  (`spawnFrame(level, frameId, feet, 0f)`), qualunque sia la corporatura dello stato che riceve. Oggi nessuno la
  chiama con uno stato del pesante; con il controllo del tipo al primo tick, un pesante passato li' avrebbe
  un'entita' che si elimina da sola (e il riallineamento la ricreerebbe solo dopo due verifiche). Se il Task 4
  (morte e uscita del pesante) la usa con `HEAVY`, deve passare `state.build()` a `spawnFrame`.
- Durante l'esecuzione del client vero il proxy ha rifiutato `sessionserver.mojang.com` (il client in modalita'
  offline ci prova comunque): innocuo, l'esecuzione e' uscita con 0 e i log sono puliti.
