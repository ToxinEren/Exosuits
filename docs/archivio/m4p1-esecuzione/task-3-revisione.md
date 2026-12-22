### Spec Compliance

- ✅ Conforme alla specifica del Task 3 (BASE `00b5380`, HEAD `961e957`). Ogni file della lista ha il suo hunk; `GameTestKit.java`, nella lista "se serve un aiuto", non cambia, e gli aiuti che servivano c'erano gia'.
  - `entity/ExoframeEntity.java:123-129`: `alignToRecord` si elimina (`discard()`, falso) anche con `getType() != ModEntities.type(placed.get().state().build()).get()` (:126). Il controllo sta prima dello spostamento e del riassunto, senza righe nel log. I Javadoc della classe (:33-35), di `tick` e di `alignToRecord` (:116-122) citano design §2.7 e §6 e il caso del jar piu' vecchio, come chiede lo Step 3.
  - `entity/ExoframeEntity.java:198-206`: `getBoundingBoxForCulling()` = `getBoundingBox().inflate(m, 0.0, m)` con `m = build().placedCullingMargin()`, con Javadoc (§3.3). Tolti la costante privata `CULLING_INFLATE` e l'import di `SuitSize`, che serviva solo a lei.
  - `frame/FramePlacement.java:47`: `SuitSize.standingBox(state.build(), feet)`, con il Javadoc (:31-38). `groundBelow` (:89) resta con il riquadro di oggi, come vuole la Decisione 19 del piano.
  - `command/ExoframeCommand.java:177-183`: sotto `place` il letterale `heavy`, con `bare` e `scrap`. `place(context, build, scrap, feedback)` (:454) crea `new FrameState(RedstoneExoframes.config(), build)` (:458). Le forme di oggi passano `FrameBuild.STANDARD`, con le stesse chiavi (:170-176). Javadoc della classe (:94-98) e del metodo.
  - `lang/en_us.json:29-30`: le due chiavi con i testi esatti della tabella "Testi", subito dopo `place.scrap`. `LANG + feedback` (`ExoframeCommand.java:124`, `:477`) da' proprio `commands.redstone_exoframes.debug.place.heavy_bare` e `.heavy_scrap`.
  - `gametest/HeavyFrameGameTests.java`: i tre test del brief, registrati in `generate()`.
    - `wrongTypeEntityIsReplacedByTheRecordsType` (:406): nei due versi, con `Compat.frameState().place` e `spawnFrame(..., STANDARD|HEAVY)`, due `FrameRealign.checkNow` (:432-433) e nessuna asserzione sul numero restituito.
    - `placedHeavyHasItsBoxAndCulling` (:454): con `placeFrame`, 0,8 x 4,95 allargato di 1,3; il telaio di oggi 0,8 x 2,97 allargato di 1,0.
    - `debugPlaceHeavyBareAndScrap` (:482): con la pietra nel blocco 4 sopra i piedi (:489, faccia di sotto a 4,0); li' il pesante da' 0 e `debug place scrap` da' 1 (:521-532).
  - La correzione assegnata dalla revisione del Task 2: in `assertSavedAndReadBack` (:578-594) etichette e messaggio dicono "as saved" (`asSaved`), e i Javadoc del test (:357-359) e dell'aiuto dicono "come la scrive il salvataggio (`GameTests.registryContents`)". Le due etichette rimaste (:376 e :378) parlano davvero del file (`Files.isRegularFile(file)`, `readRegistry(server, file.getParent())`). Il comportamento non cambia.
  - `docs/compat.md:107` (voce `CompatEntity`, "Uso"): il primo tick anche nel tipo, il riallineamento che ricrea il tipo giusto, il culling 1,0 e 1,3, `place` con il riquadro della corporatura, i tre test nuovi. `docs/compat.md:259` (`ExoframeEntityRenderer`): il culling con i due margini.
  - Vincoli globali:
    - conti: 462 JUnit e 290 test in mondo sulle quattro varianti (`task-3-prove/fine/fine-junit.txt`, `fine/gametests.txt`);
    - controlli: `OK sources`, `OK jars`, `OK data`, `OK art`, `OK arm_measure`, `OK passi` (`fine/fine-checks.txt`);
    - nulla di `graphify-out/` nel diff;
    - soggetto del commit uguale a quello del brief.
- ⚠️ Non verificabile dal diff:
  1. Task 4 (morte, uscita, ingresso e raccolta per corporatura): ogni entita' di un record del pesante deve nascere dal tipo del record. L'aiuto `GameTestKit.frameWithStowedBoots` (:365) lo ignora ancora (Minor 1). Se non si corregge qui, va guardato nella revisione del Task 4.
  2. Le note di deprecazione di javac nella build di fine task: `fine/fine-build.log:12-13` (1.20.1-forge, "Some input files"), `:40-41` (1.20.1-fabric, solo `StationBlock.java`), e `tdd/green-build.log` (1.21.1-neoforge, "Some input files"). Mancano in `tdd/red-build.log`, che ha ricompilato solo la classe dei test.
     - Il file toccato `ExoframeEntity.java` ridefinisce, in codice di prima fuori dagli hunk, `isPushedByFluid()` (:174). Nelle classi del gioco con le patch dei due loader quel metodo e' deprecato: verificato con `javap -v` su `net.minecraft.world.entity.Entity` dei jar uniti di Forge 1.20.1 (47.4.29) e NeoForge 1.21.1 (21.1.266), `Deprecated: true`. Ricompilato perche' il diff tocca il file, basta a spiegare la nota sui due loader.
     - `red-build.log` ha compilato i test nuovi su 1.21.1-neoforge senza nota, e la nota di 1.20.1-fabric nomina solo `StationBlock.java`, che il diff non tocca.
     - Javac pero' riassume le note per tutta la compilazione: su Forge e NeoForge non separa una deprecazione di prima da una nuova. Per questo resta un punto per chi coordina. Se vuole certezza, compila una volta la BASE con `-Xlint:deprecation` e confronta.
  3. Documenti fuori dalla lista del task, da mettere nei compiti di fine parte (design §6):
     - il Javadoc della classe `FrameRealign` (`FrameRealign.java:30`) nomina solo l'entita' senza record, non il tipo;
     - la riga "Comandi" di `README.md:36` non nomina ancora `debug wear heavy` ne' `debug place heavy`.
- Verifiche fatte fuori dal diff, una per rischio nominato:
  - **Letture dei file cambiati, oltre al diff.**
    - `HeavyFrameGameTests.java:355-390`, perche' il hunk taglia `heavyRecordIsSavedAndReadBack` a meta'. La riga 385 coincide con il diff, quindi la copia di lavoro e' quella in revisione. Cercando "in the file", "nel file", "del file" e "file not" restano solo :358 (la precisazione nuova), :376 e :378.
    - `ExoframeCommand.java:466-480`, la coda di `place`, che il hunk taglia a meta' metodo: e' la fonte di `:477`, `LANG + feedback`.
    - `HeavyFrameGameTests.java:311-355` (`heavyExitPlacesTheHeavyType`), per il Minor 2.
    - `HeavyFrameGameTests.java:57-66` (il Javadoc della classe), per il Minor 3.
    - Ricerche di una riga per i numeri citati nei file cambiati, fra cui `ExoframeEntity.java:174` e `FramePlacement.java:89` e `:112`.
  - **Il culling di oggi cambia?** No. `FrameBuild.java:18` e `:78-79` danno `STANDARD.cullingMargin` 0.5f e `placedCullingMargin()` = `cullingMargin + 0.5`. La costante tolta era `SuitSize.CULLING_MARGIN + 0.5`, con `CULLING_MARGIN` = 0.5f (`SuitSize.java:45`): stessa espressione, stesso valore 1,0. `frameEntityHasTheSuitBox` (`ExoframeGameTests.java:980-981`) lo prova ancora.
  - **Il riquadro di `place` cambia per il telaio di oggi?** No. `SuitSize.standingBox(feet)` delega a `standingBox(STANDARD, feet)` (`SuitSize.java:126-128`). In produzione chiamano `FramePlacement.place` solo il comando e `ExoframeItem.useOn` (`ExoframeItem.java:137` e `:150`, `new FrameState(cfg)`, quindi `STANDARD`).
  - **Il controllo del tipo scarta entita' create da altre strade?**
    - In produzione l'unico `new ExoframeEntity(` e' in `FramePlacement.spawnView` (`FramePlacement.java:112`), con la stessa `ModEntities.type(frame.state().build())` del controllo: un'entita' ricreata non puo' essere scartata di nuovo.
    - Nei test, `spawnFrame` a quattro argomenti (`GameTestKit.java:452-454`, tipo di oggi) ha come chiamanti solo test di oggi in `ExoframeGameTests`, piu' `frameWithStowedBoots` (Minor 1).
  - **La frase "alla seconda verifica di fila" di `docs/compat.md` e' giusta?** Si'. In `FrameRealign.java:22-24` e `:82-91` la prima verifica ricorda l'entita' mancante, la seconda la ricrea con `spawnView`.
  - **Le due `checkNow` di fila disturbano altri test che condividono il livello?** No. I chiamanti di oggi (`ExoframeGameTests.java:1122-1124`, `:1179`, `:1203-1204`) verificano tutto nello stesso passo, come il test nuovo. La verifica periodica ogni 100 tick obbliga gia' ogni test a tollerare verifiche in piu'.
  - **Il primo tick dato a mano (`HeavyFrameGameTests.java:426`) toglie la prova del tick del server?** No.
    - Il precedente c'e': `frameEntityKeepsItsIdentityAndSummary` (`ExoframeGameTests.java:896-898`), con la stessa ragione.
    - Il tick del server su `alignToRecord` lo provano `entityWithoutRecordDiscardsItself` ed `entityOfRecordInAnotherDimensionDiscardsItself` (`:1067-1102`, `runAfterDelay(2, ...)`), i cui record non si possono ricreare nel livello del test.
    - Qui invece il record sta nel livello. Con un passo ritardato le due `checkNow` di `missingEntityIsRecreated` o di `realignLeavesUnloadedChunksAlone` potrebbero ricreare l'entita' prima delle asserzioni. La scelta e' giusta.
  - **La forma di `ExoframeGameTests.debugPlaceBareAndScrap`** (`:1296`): stessi posti e stessi passi. Il test nuovo aggiunge il risultato del comando, il tipo dell'entita' e la pulizia in `try/finally`.
  - **`near` sui riquadri** (`GameTestKit.java:641-645`, tolleranza 1e-3): distingue 1,0 da 1,3, e copre l'arrotondamento di 0.8f + 0.5 (1,3000000119).
  - **Prove di RED e GREEN.**
    - RED (`tdd/red-server.log:194-198`, riassunto a :1161) fallisce con esattamente i tre test nuovi, ciascuno per la ragione attesa: entita' sbagliata ancora nel livello; culling allargato di 1,0; ramo `heavy` assente.
    - GREEN (`tdd/green-server.log:1183`): "All 290 required tests passed".
    - Le righe WARN ed ERROR che nominano la mod sono gli stessi messaggi nei due log (cambiano gli UUID), piu' le tre righe dei fallimenti di RED.
  - **Client vero.**
    - `piazzato-debug/log-check.txt` e' vuoto (0 byte); in `rcon.log` ci sono "Placed a scrap heavy exoframe" e "Test passed, count: 1".
    - Le righe WARN ed ERROR di `server.log` e `client.log` sono dell'ambiente e del gioco base; nessuna nomina la mod.
    - Ho aperto una sola immagine, `piazzato-debug.png`, per l'affermazione "il pesante intero nello scatto": c'e', dall'elmo ai piedi.
  - **Regole di scrittura** sulle 263 righe Java aggiunte (lette dal file del diff):
    - nessun carattere non ASCII oltre a `§`, quindi nessun apostrofo tipografico;
    - nessuna citazione di piano, task, decisione o revisione;
    - nessuna riga oltre 120 caratteri.

### Strengths

- Il controllo del tipo e' una sola condizione nel posto giusto (`ExoframeEntity.java:126`): prima dello spostamento e del riassunto, in silenzio come i due casi di oggi. Usa la stessa `ModEntities.type` di `spawnView`, quindi non puo' nascere un ciclo scarta/ricrea.
- Il telaio di oggi e' identico per costruzione:
  - culling con la stessa espressione (`FrameBuild.java:79`);
  - riquadro di `place` dallo stesso `standingBox`;
  - stesse chiavi e stesso stato nei rami di oggi del comando.

  La costante privata e l'import rimasto inutile sono stati tolti.
- I test sono costruiti per fallire per la ragione giusta:
  - Il culling si confronta con numeri scritti nel test, non ricalcolati da `FrameBuild` (`HeavyFrameGameTests.java:624-634`), e RED lo mostra con 1,0 al posto di 1,3.
  - Nel test del comando, il rifiuto sotto il soffitto e' seguito da `debug place scrap` nello stesso punto (:521-532), cosi' il rifiuto viene solo dall'altezza.
  - Quell'asserzione e' l'unica che lega `place` al riquadro della corporatura, e fallirebbe con il riquadro di oggi: in coordinate della struttura 2,0 + 2,97 = 4,97 sta sotto la faccia a 6,0, mentre 2,0 + 4,95 = 6,95 la supera. In RED il test si e' fermato prima, al ramo mancante.
- `wrongTypeEntityIsReplacedByTheRecordsType` prova:
  - i due versi;
  - un'entita' nuova, non quella scartata;
  - una sola entita' con quell'id attorno al punto;
  - il record invariato.

  Spiega nel Javadoc (:401-404) perche' il primo tick lo da' il test, e pulisce per id in `finally` (:436-445).
- La correzione "as saved" e' completa e fatta con giudizio: cambia solo cio' che parlava del tag in memoria e tiene le due etichette che parlano del file vero.
- Il rapporto segnala da se' i tre punti aperti: il rischio di `frameWithStowedBoots`, il Javadoc di `FrameRealign` e il grafo indietro.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. **`gametest/GameTestKit.java:356-366` (la chiamata a :365).**
   - **Che cosa:** `frameWithStowedBoots` accetta uno stato di qualunque corporatura, ma crea sempre l'entita' del tipo di oggi (`spawnFrame(level, frameId, feet, 0f)`).
   - **Perche' conta:** prima di questo task era solo impreciso. Con il controllo del tipo al primo tick, uno stato `HEAVY` passato li' da' un'entita' che si elimina da sola e torna solo dopo due verifiche del riallineamento: un test che la usasse vedrebbe il telaio sparire per una ragione che non e' quella che prova. Oggi i sei punti di chiamata stanno in cinque test di oggi, senza il pesante (`CarryOverGameTests.java:646`, `ExoframeGameTests.java:1920-1921`, `:2783`, `:2853`, `StationMenuGameTests.java:836`), quindi nulla si rompe. Ma l'aiuto descrive un telaio "come dopo una morte", e la morte del pesante e' del Task 4.
   - **Correzione:** una riga, in un file della lista del task: `return spawnFrame(level, frameId, feet, 0f, state.build());`.
2. **Il lato positivo del controllo per il pesante.**
   - **Che cosa:** nessun test in mondo lascia vivere un `heavy_exoframe` del tipo giusto oltre il suo primo tick. Le entita' del pesante dei test nuovi e di `heavyExitPlacesTheHeavyType` (`HeavyFrameGameTests.java:319`) si verificano e si tolgono nello stesso passo, e `assertReplaced` (:602) non da' il tick all'entita' ricreata.
   - **Perche' conta:** "un pesante del suo tipo resta" lo prova solo l'esecuzione del client vero di questo task, su una variante (il pesante ancora nello scatto 3 s dopo). Le quattro varianti lo vedranno solo alla prossima esecuzione di `m4p1_shots.sh`, che non e' fra i comandi di fine task. Per costruzione il ciclo non c'e' (stessa `ModEntities.type`), ma la prova costa due righe.
   - **Correzione:** in `assertReplaced`, `back.tick()` seguito da `helper.assertTrue(!back.isRemoved() && level.getEntity(frameId) == back, ...)`. Copre i due versi sulle quattro varianti.
3. **`gametest/HeavyFrameGameTests.java:62-63`.**
   - **Che cosa:** il Javadoc della classe va a capo male: "...nominano gli" / "id dei due torsi" resta su una riga corta, e "({@code exoframe_torso} ..." continua sulla riga dopo.
   - **Correzione:** solo forma, riformattare il paragrafo.

### Assessment

**Task quality:** Approved

**Reasoning:** Il diff fa cio' che chiede il Task 3 (il tipo confrontato con il record al primo tick, culling e riquadro per corporatura, `debug place heavy bare|scrap`, la correzione "as saved"), con il telaio di oggi identico per costruzione e tre test in mondo che falliscono in RED per la ragione giusta e passano sulle quattro varianti. I tre punti Minor sono un aiuto dei test che diventa una trappola per il Task 4, una prova positiva in piu' a basso costo e un a capo.
