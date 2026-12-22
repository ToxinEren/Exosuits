# Task 2 — La corporatura nel registro: rapporto

Stato: DONE. Commit `fa23eca` sul ramo `m4p1-pesante` (BASE `39d0ba6`), non spinto.

## Che cosa ho fatto

- `compat/NbtKeys.java`: la chiave `BUILD = "build"`, con il Javadoc (string, l'id di `FrameBuild`, scritta solo
  per il pesante, assente = telaio di oggi; id sconosciuto o valore non stringa = voce che non si legge, conservata
  grezza; design exoframe pesante §2.3, §2.7). Nel Javadoc della classe `BUILD` si aggiunge alle chiavi che esistono
  solo nello stato del telaio.
- `compat/impl/FrameStateCodec.java`, come "Le regole del codec":
  - `write`: `build` con `state.build().id()` dopo le chiavi di oggi, solo se la corporatura non e' `STANDARD`;
    per il telaio di oggi il tag resta quello di prima.
  - `read` e `readTrusted` (il `read` privato comune): la corporatura si legge prima di creare lo stato
    (`new FrameState(cfg, readBuild(root))`). `readBuild`: `root.get(BUILD)` null -> `STANDARD`; un `StringTag`
    -> `FrameBuild.byId`; un valore di un altro tipo o un id sconosciuto ->
    `IllegalArgumentException("unknown frame build: " + SchemaIds.safeId(value.getAsString()))`. Il controllo
    della presenza non guarda il tipo (con `contains(BUILD, TAG_STRING)` un `build: 3` varrebbe assente e il
    pesante diventerebbe un telaio di oggi). `safeId` (64 caratteri, niente caratteri di controllo) perche' il
    messaggio arriva nel WARN del registro con `e.toString()` senza altra pulizia; per i valori normali il messaggio
    e' esattamente `"unknown frame build: " + valore` (`giant`, vuoto, `3`).
  - Javadoc della classe: la chiave nello schema (dopo le altre, solo per il pesante, assente = telaio di oggi) e
    l'eccezione alla lettura tollerante (un id sconosciuto lancia invece di valere il telaio di oggi, che il primo
    salvataggio scriverebbe per sempre; il registro salta il record e lo conserva grezzo; il client non riceve mai un
    id che il server non conosce).
- `compat/impl/FrameRegistryFormat.java`: solo il Javadoc delle righe 53-57, con la regola per le versioni dopo
  (chi aggiunge una corporatura alza lo schema; il pesante e' arrivato con lo schema 2 per scelta; un id di
  corporatura sconosciuto non si scarta come un pezzo ma fa del record una voce che non si legge, conservata grezza).
  Nessun cambio di codice: la voce il cui lettore lancia si salta gia' con l'avviso di oggi e resta grezza.
- `docs/compat.md`, "Schema NBT": la riga di `build` nella tabella (dopo `carry_milli`) e una riga "Che cosa fa un
  jar più vecchio con un pesante" con il rimando a design exoframe pesante §2.7.

## Test

JUnit (4 nuovi, 458 -> 462):

- `FrameStateCodecTest.recordWithoutBuildKeyIsStandard`: il tag di prima del pesante (scritto a mano, vedi sotto)
  si legge con `STANDARD` e con tutto il resto, con `read` e con `readTrusted`.
- `FrameStateCodecTest.heavyBuildRoundTripsAndStandardWritesNoKey`: lo stato `STANDARD` di `populated()` scrive un
  tag senza `build` uguale a quello di prima del pesante, chiave per chiave (`populatedTagBeforeTheHeavy()`, scritto
  a mano con chiavi e id per esteso); lo stesso stato `HEAVY` scrive `build: "heavy"` (uno `StringTag`) e, tolta la
  chiave, il tag uguale a quello di oggi; va e torna con `read` e con `readTrusted`; e il record del registro con il
  pesante e un elmo stivato va e torna (stato `HEAVY` e armatura stivata uguali) attraverso `FrameStateSavedData`.
  L'armatura stivata non e' nello stato ma nel record (`FrameRecord`), percio' la prova passa dal registro.
- `FrameStateCodecTest.unknownBuildIdIsRefused`: `build: "giant"`, `build: ""` e `build: 3` (un `IntTag`) fanno
  lanciare `IllegalArgumentException` a `read` e a `readTrusted`, con i messaggi esatti
  `unknown frame build: giant`, `unknown frame build: ` e `unknown frame build: 3`.
- `FrameStateSavedDataTest.unknownBuildIdKeepsTheEntryUnread` (Review Focus 4): due voci piazzate con lo stesso
  stato, una con `build: "heavy"` e una con `build: "giant"` e un elmo stivato; la prima si legge con `HEAVY`, la
  seconda resta grezza (`placed` null, `placedIn` solo la prima); riscritto, il file ha la voce `giant` uguale alla
  copia presa prima del caricamento e la voce `heavy` uguale alla sua (con `build: "heavy"`), e un secondo giro di
  caricamento e salvataggio da' lo stesso tag. "Byte per byte nel suo CompoundTag" e' provato con l'uguaglianza del
  `CompoundTag` (chiavi, tipi e valori), come gli altri test delle voci grezze: i byte serializzati di un compound
  dipendono dall'ordine della sua HashMap, che una copia puo' cambiare, quindi non sono un confronto stabile.
- `assertSameState` confronta ora anche `build()` (tutti i test di oggi la usano con `STANDARD` dai due lati), e
  `populated()` diventa `populated(FrameBuild)` con `populated()` = `STANDARD`.

Test in mondo (1 nuovo, 286 -> 287): `HeavyFrameGameTests.heavyRecordIsSavedAndReadBack`, nella forma della parte
"salva e rileggi" di `ExoframeGameTests.registryFileIsReadBack`: un pesante indossato (`wearFrameAt` con
`scrapState(..., HEAVY)`), un pesante piazzato e un telaio di oggi piazzato (`placeFrame`), ciascuno con sei pezzi e
cella; `GameTests.saveRegistry`, `registryContents` (il registro come lo scrive il salvataggio nel file) e
`readRegistry` sulla cartella del file. Per ognuna delle tre voci del test: nel file e riletta, sei pezzi e cella,
`build: "heavy"` per i due pesanti e nessuna chiave per quello di oggi; la voce riletta uguale a quella del file.
Solo le voci del test (gli altri test usano lo stesso registro), tutto in un tick, pulizia nel `finally`
(`cleanUp` e i telai della struttura). Niente voci stivate grezze, gruppi orfani o copie troncate: nessuna riga
WARN o ERROR nuova (l'elenco degli avvisi non cambia).

## TDD

Ordine: prima i test (JUnit e test in mondo) e la sola costante `NbtKeys.BUILD`, perche' il RED fosse di
asserzioni e non di compilazione; poi il codec.

**RED, JUnit.** `./gradlew --console=plain :1.21.1-neoforge:test --tests 'com.toxineren.exoframes.compat.impl.*'`
(codec ancora quello di prima) -> `89 tests completed, 3 failed`, `BUILD FAILED`:

```
FrameStateCodecTest > unknownBuildIdIsRefused() FAILED
    org.opentest4j.AssertionFailedError: Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.
FrameStateCodecTest > heavyBuildRoundTripsAndStandardWritesNoKey() FAILED
    org.opentest4j.AssertionFailedError: expected: <"heavy"> but was: <null>      (riga 194)
FrameStateSavedDataTest > unknownBuildIdKeepsTheEntryUnread() FAILED
    org.opentest4j.AssertionFailedError: expected: <HEAVY> but was: <STANDARD>
```

Attesi: il codec di prima ignora la chiave (nessuna eccezione, nessun `build` scritto, `heavy` letto come
`STANDARD`). `recordWithoutBuildKeyIsStandard` passa gia' al RED, ed e' giusto: fissa il comportamento di oggi
(senza chiave il telaio di oggi), che il task deve tenere. In `heavyBuildRoundTripsAndStandardWritesNoKey` il
fallimento e' alla riga 194, dopo che le righe 188-190 (il tag del telaio di oggi uguale a
`populatedTagBeforeTheHeavy()`) sono passate con il codec di prima: cosi' il tag scritto a mano e' provato uguale a
quello che la versione di prima scrive davvero.

**RED, test in mondo.** `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh 1.21.1-neoforge` (codec di prima) ->

```
redstone_exoframes:heavy_record_is_saved_and_read_back failed at ...! the worn heavy read back has build null, expected heavy
1 required tests failed :(
   - redstone_exoframes:heavy_record_is_saved_and_read_back
FAIL 1.21.1-neoforge: Gradle e' uscito con 1
```

Atteso: senza la chiave scritta il pesante si rilegge come un telaio di oggi. Solo il test nuovo fallisce. (Il
fallimento ha nominato "read back" prima di "in the file" perche' l'ordine di `Map.of` non e' fissato: l'ho reso
fisso, prima il file e poi la rilettura.)

**GREEN.** Dopo il codec:

- `./gradlew --console=plain :1.21.1-neoforge:test --tests 'com.toxineren.exoframes.compat.impl.*'` ->
  `BUILD SUCCESSFUL`, 89 test di `compat.impl`, 0 falliti.
- Passo 5: `./gradlew --console=plain :1.21.1-neoforge:build` -> `BUILD SUCCESSFUL in 9s` (il task `test` eseguito,
  risultati nuovi), conto dei JUnit `1.21.1-neoforge 462`;
  `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh 1.21.1-neoforge` -> `All 287 required tests passed :)`,
  `OK 1.21.1-neoforge: 287 test obbligatori passati, nessun avviso fuori elenco`.

## Comandi di fine task

Eseguiti due volte: la seconda dopo l'ultima modifica (due paragrafi di Javadoc riportati a 120 colonne), sul codice
del commit; le uscite qui sotto sono della seconda, uguali alla prima.

- `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build
  :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` ->
  `BUILD SUCCESSFUL in 25s` (i quattro `compileJava` e i quattro `test` eseguiti, non presi dalla cache).
- Conto dei JUnit (il comando del piano), 0 fallimenti ed errori su ogni variante:

  ```
  1.20.1-forge 462
  1.20.1-fabric 462
  1.21.1-fabric 462
  1.21.1-neoforge 462
  ```

- `bash tools/check_sources.sh` -> `OK sources`
- `bash tools/check_jars.sh` -> `OK jars`
- `bash tools/check_data.sh` -> `OK data`
- `bash tools/check_art.sh` -> `OK art`
- `bash tools/client/arm_measure.sh --selftest` -> `OK arm_measure`
- `bash tools/client/client_shot.sh --selftest` -> `OK passi`
- `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh` -> uscita 0:

  ```
  OK 1.20.1-forge: 287 test obbligatori passati, nessun avviso fuori elenco
  OK 1.20.1-fabric: 287 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-fabric: 287 test obbligatori passati, nessun avviso fuori elenco
  OK 1.21.1-neoforge: 287 test obbligatori passati, nessun avviso fuori elenco
  ```

- Commit `fa23eca` "compat: la corporatura nel registro dei telai, scritta solo per il pesante, e l'id sconosciuto
  conservato grezzo", con i sette file per percorso, firmato dall'ambiente, con le righe di attribuzione
  dell'ambiente come i commit di prima del ramo; nessun push.

## File cambiati

- `src/main/java/com/toxineren/exoframes/compat/NbtKeys.java`
- `src/main/java/com/toxineren/exoframes/compat/impl/FrameStateCodec.java`
- `src/main/java/com/toxineren/exoframes/compat/impl/FrameRegistryFormat.java` (solo Javadoc)
- `src/test/java/com/toxineren/exoframes/compat/impl/FrameStateCodecTest.java`
- `src/test/java/com/toxineren/exoframes/compat/impl/FrameStateSavedDataTest.java`
- `src/main/java/com/toxineren/exoframes/gametest/HeavyFrameGameTests.java`
- `docs/compat.md`

## Auto-revisione

Riletto tutto il diff. Trovato e corretto prima del commit:

- L'ordine dei controlli del test in mondo dipendeva da `Map.of` (non fissato): ora prima la voce nel file, poi
  quella riletta.
- Il primo `unknownBuildIdKeepsTheEntryUnread` costruiva la voce del pesante con il `write` sotto prova: ora le due
  voci sono lo stesso stato di oggi con `build` messo a mano (`"heavy"` e `"giant"`), cioe' dati fissi, e il
  confronto e' con copie prese prima del caricamento.
- Tre righe di Javadoc a 121 caratteri in file che vanno a capo a 120: riportate a 120.
- Due frasi (italiano del Javadoc del test in mondo, inglese di un messaggio d'asserzione) riscritte.

Controllato anche: nessuna direttiva Stonecutter nei file toccati; il test in mondo nomina solo `compat`
(`Compat`, `GameTests`, `NbtKeys`), mai `compat.impl` (regola 4, `OK sources`); il pacchetto dello stato
(`FrameStateSyncPacket`) usa lo stesso `write`, quindi porta `build` per il pesante come vuole design exoframe
pesante §2.4, e il suo test (giro del pacchetto e 17 byte per lo stato assente) non cambia; i chiamanti del codec
sono il registro (`FrameStateSavedData`, che cattura il lancio e conserva la voce) e il client (`readTrusted`, che
riceve solo id scritti dal server); nessun "Task", piano o revisione citati nei commenti o in `docs/compat.md`;
apostrofi ASCII nei commenti Java; nessun file sotto `graphify-out/` o `.superpowers/` messo nel commit.

## Problemi e dubbi

- Il grafo di graphify in `graphify-out/` e' indietro rispetto al codice: non l'ho aggiornato ne' messo nel commit,
  come chiede l'incarico (lo aggiorna chi coordina).
- Il messaggio dell'eccezione passa il valore da `SchemaIds.safeId` (al piu' 64 caratteri, caratteri di controllo
  sostituiti), un passo in piu' rispetto alla formula del piano (`"unknown frame build: " + valore`): finisce in un
  WARN del registro senza altra pulizia, e cosi' fanno gia' gli id sconosciuti di `SchemaIds`. Per i valori normali
  il messaggio e' identico alla formula. Per il valore vuoto il messaggio finisce con `unknown frame build: `.
- "Nel file" del test in mondo e' il registro come lo scrive il salvataggio (`GameTests.registryContents`, lo stesso
  `write` che `saveRegistry` mette nel file, nello stesso tick) e quello che `readRegistry` rilegge dal file; il file
  non e' letto a byte come NBT grezzo. Se la revisione lo vuole letterale, c'e' una strada senza Stonecutter e senza
  aiuti nuovi: `NbtIo.read(DataInput)` ha la stessa firma nei due jar (javap, 1.20.1 e 1.21.1), quindi
  `NbtIo.read(new DataInputStream(new BufferedInputStream(new GZIPInputStream(Files.newInputStream(file)))))
  .getCompound("data")` nel test stesso. Non l'ho fatto: non aggiunge un caso che fallisce, perche' la chiave del
  pesante e' provata dal file con la rilettura, e la chiave assente del telaio di oggi sullo stesso `write` che il
  salvataggio usa.
- Il test in mondo controlla solo le tre voci sue, non l'uguaglianza dell'intero registro come
  `registryFileIsReadBack`: gli altri test usano lo stesso registro nello stesso momento, e una voce di un altro test
  che non torna identica (per esempio una cella con una capacita' diversa da quella della config) lo farebbe fallire
  senza colpa.
