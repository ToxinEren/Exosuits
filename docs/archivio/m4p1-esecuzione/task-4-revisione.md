### Spec Compliance

- ✅ Conforme alla specifica del Task 4 (BASE `4638590`, HEAD `9b04077`, un commit).
  - Ognuno degli otto file della lista del brief ha il suo hunk, e nient'altro cambia: nel diff non ci sono `graphify-out/`, `ModCreativeTabs`, `FramePlacement` ne' `tools/gen_data.py`.
  - Ho letto il file del diff in tre passate (1161 righe). I hunk di `useOn`, `enter` e `stepOut` finiscono in codice non cambiato, e per giudicarli non servivano le loro code.
  - **I riquadri** (Step 3).
    - `frame/FrameEntry.java:143`: `enter` misura `SuitSize.standingBox(record.state().build(), spot)`. Il Javadoc (`:90-93`) dice 0,8 x 2,97 e 0,8 x 4,95, e che per entrare nel pesante servono cinque blocchi liberi (design exoframe pesante §3.3).
    - `frame/FrameEntry.java:200-208`: `exit` legge lo stato indossato e ne prende la corporatura prima di `leaveFrame`, con un commento (`:204`). Il controllo degli altri telai usa `standingBox(build, spot.position())` (`:206`).
    - `:217` e `:368-372`: `stepOut` riceve la stessa corporatura, quella del telaio appena lasciato, e misura `standingBox(build, frame)`.
    - I Javadoc di `exit` (`:171-177`, `:187-189`) e di `stepOut` (`:355-367`) citano §3.3; il passo resta a 1,0, perche' la larghezza e' la stessa.
    - `onDeath` (`:232`) e `FramePlacement.groundBelow` non cambiano, come vuole la Decisione 19.
  - **L'oggetto** (Step 4).
    - `content/ModItems.java:19-20`: `EXOFRAME` diventa `new ExoframeItem(FrameBuild.STANDARD, ...)`, con lo stesso id e lo stesso `stacksTo(1)`.
    - `:22-28`: `HEAVY_EXOFRAME` (`heavy_exoframe`, `FrameBuild.HEAVY`, `stacksTo(1)`). Il Javadoc dice fuori dalla scheda, senza ricetta e con l'icona di oggi (design §2.3, §6).
    - `:90-99`: `frameItem(build)`, uno `switch` esaustivo sull'enum.
    - `content/ExoframeItem.java:76-87`: il campo `build`, il costruttore `(FrameBuild, Item.Properties)` con `requireNonNull` e messaggio in inglese, e `build()`.
    - `:104`: `pickedUp` da' `ModItems.frameItem(state.build())`.
    - `:158`: `useOn` crea `new FrameState(RedstoneExoframes.config(), build)`; il resto e' come prima.
    - I Javadoc: quello della classe (`:34-40`) cita design §2.2 e §6 (ricetta, scheda e icona arrivano dopo); poi quelli di `pickedUp` (`:89-100`) e di `useOn` (`:136`, `:140`).
    - `lang/en_us.json:3`: `item.redstone_exoframes.heavy_exoframe` = "Heavy Exoframe", subito dopo `exoframe`, con il testo della tabella "Testi".
    - `models/item/heavy_exoframe.json:1-6`: `minecraft:item/generated`, con `layer0` `redstone_exoframes:item/exoframe`.
    - `gametest/GameTestKit.java:415`: `useExoframeItem` chiama `stack.getItem().useOn(...)`, e il suo Javadoc (`:405-407`) lo dice.
  - **I cinque test in mondo** (Step 1).
    - Sono registrati in `generate()` (`HeavyFrameGameTests.java:147-152`), con i nomi del brief.
    - Ognuno e' un `private static void` che chiude con `helper.succeed()`. Mette i giocatori in sopravvivenza, pulisce in `finally` e non usa conteggi globali.
    - `heavyDeathLeavesAHeavy` (`:589`), primo passo: sei pezzi, una cella e un elmo stivato con danno 5. Dopo `kill()`, `assertDeathLeavesAHeavy` (`:862-892`) controlla:
      - il record piazzato ai piedi, con lo stesso oggetto stato (`record.state() == state`, `:880`), la stessa cella e `hasStowed`;
      - un `heavy_exoframe` nel punto;
      - nessun oggetto a terra (`:889`);
      - un solo elmo stivato, uguale, con danno 5 (`:891`).
    - `heavyDeathLeavesAHeavy`, secondo passo (Review Focus 3):
      - la galleria ha il pavimento in y 1 e il soffitto in y 5: tre blocchi liberi sopra i piedi, che stanno in y 2;
      - il pesante si indossa con `DebugWear.wear(crawler, HEAVY, ...)` (`:606`), e l'elmo si stiva a mano (`:607`);
      - la premessa `Pose.SWIMMING` arriva dopo `SuitSize.tick` e `doTick()` (`:610`).
    - `heavyEntryNeedsFiveFreeBlocks` (`:629`):
      - una lastra in alto nel blocco 4 sopra `PLACED_HEAVY_FEET` (`:636`, faccia di sotto a 4,5): `enter` da' falso, `assertNotEntered` passa e arriva un solo `NO_ROOM`;
      - poi pietra nel blocco 5 (`:645`, faccia di sotto a 5,0): `enter` da' vero e mette i segnaposto del pesante.
    - `heavyExitIsRefusedWhereTheHeavyBoxTouchesAFrame` (`:667`, Review Focus 2):
      - con un telaio di oggi a `WORN_FEET` + 3,5 (`:677`), l'uscita si rifiuta e nulla cambia: stesso record, segnaposto del pesante, nessun elmo restituito, nulla piazzato, giocatore fermo, un `FRAME_TAKEN`;
      - con il telaio spostato a + 5,0 (`:690`), l'uscita riesce, l'elmo torna in testa e il telaio lasciato e' un `heavy_exoframe`.
    - `heavyPickUpGivesAHeavyItem` (`:710`):
      - B raccoglie il pesante di A e ha un `heavy_exoframe` e nessun `exoframe`, per id (`:724`);
      - i dati sono `FrameItemData(Optional.of(A), true, true, empty, Map.of())` (`:728`);
      - record ed entita' non ci sono piu'.
    - `heavyItemPlacesAHeavyFrame` (`:745`): con `survivalPlayer` e la premessa dei cinque blocchi liberi, l'oggetto posa un `heavy_exoframe` con un record `HEAVY` vuoto di `p`, e la pila si consuma (`:764`).
  - **Le tre correzioni della revisione del Task 3.**
    1. `GameTestKit.java:366`: `spawnFrame(level, frameId, feet, 0f, state.build())`.
    2. `HeavyFrameGameTests.java:850-852`: `back.tick()`, poi `!back.isRemoved() && level.getEntity(frameId) == back`; nessun test nuovo.
    3. Il Javadoc della classe e' riallineato (`:69-78`).
  - **I documenti.**
    - `docs/compat.md:107`: ingresso, uscita e passo fuori con il riquadro della corporatura, e i tre test nuovi.
    - Nella stessa voce c'e' la riga di `groundBelow` che chiede il brief ("resta con il riquadro di oggi: con la stessa larghezza il risultato e' lo stesso"), con il perche' e con la deviazione dalla lettera di design §3.3.
    - `:405`: "L'oggetto per corporatura" e i due test dell'oggetto.
  - **Conti e prove**, letti in `task-4-prove/`, non rigirati.
    - 462 JUnit su ognuna delle quattro varianti, con `failures=0 errors=0`.
    - Quattro righe `OK <variante>: 295 test obbligatori passati, nessun avviso fuori elenco`.
    - `OK sources`, `OK jars`, `OK data`, `OK art`, `OK arm_measure`, `OK passi`.
    - RED: la compilazione si ferma su `HEAVY_EXOFRAME` (`tdd/red-build.log:9`), poi falliscono i quattro test citati nel rapporto (`tdd/red-gametests.txt:123-138`).
    - GREEN: "All 295 required tests passed" (`tdd/green-gametests.txt:1300`).
  - **Regole di scrittura** sulle righe aggiunte (controllate sul file del diff):
    - nessuna riga Java o JSON oltre 120 caratteri;
    - nessun carattere non ASCII oltre a `§`, quindi solo apostrofi ASCII;
    - nessuna citazione di piano, task, decisione o revisione;
    - messaggi delle asserzioni ed eccezioni in inglese.
  - **Controlli fuori dal diff** (il rischio, e che cosa ho letto).
    - **La guardia di `exit` passa da `wornFrameId` a `get`: cambia il significato?** No.
      - `compat/FrameStateAccess.java:61-67`: `get` legge il dato salvato senza crearlo.
      - `compat/impl/FrameStateAccessImpl.java:63-73` e `:254-258`: i due metodi leggono lo stesso `FrameStateSavedData.get(server).worn(uuid)`.
    - **L'oggetto del pesante finisce nella scheda creativa?** No: `content/ModCreativeTabs.java:28-36` elenca gli oggetti uno per uno, senza `HEAVY_EXOFRAME`.
    - **Un record pesante puo' diventare un oggetto `exoframe` per un'altra strada, o il codice riconosce l'oggetto telaio solo da `EXOFRAME`?** No.
      - Fuori da `gametest/`, `ModItems.EXOFRAME` compare solo in `ModCreativeTabs.java:30`, e non c'e' nessun `instanceof ExoframeItem`.
      - La stringa `"exoframe"` compare solo nella registrazione dell'oggetto (`ModItems.java:19`), nel comando e nel tipo di entita'.
      - `pickedUp` ha un solo chiamante di produzione, `frame/FrameInteractions.java:243`.
    - **`useExoframeItem` usa `stack.getItem()`: cambia qualcosa per le chiamate di oggi?** No.
      - Le quattro chiamate con lo stack sono `FrameItemGameTests.java:128`, `:165`, `:204` e `:312`.
      - Tutte passano stack di `exoframe`, che vengono da `takeFrameItem` o dalla riga `:294`.
    - **Resta un riquadro di oggi su un telaio indossato o appena lasciato?** No: fra le chiamate a `standingBox(` in produzione, l'unica con un solo argomento e' `frame/FramePlacement.java:89`, cioe' `groundBelow`.
    - **La frase di `docs/compat.md` su `groundBelow` e' giusta?** Si'.
      - `FramePlacement.java:82-96` lascia cadere il riquadro con `Shapes.collide(Axis.Y, ...)`, che ignora le forme gia' toccate. A parita' di larghezza il punto d'arrivo non dipende dall'altezza.
      - Design §3.3 (riga 167 della specifica) elenca `FramePlacement.java:87` fra i posti con il riquadro della corporatura. "Deviazione dalla lettera" e' quindi esatto.
    - **La pulizia toglie il telaio piazzato a y 7,0?** Si'.
      - `GameTestKit.java:145` fissa `STRUCTURE_SIZE = 8`, e `:1014-1019` costruisce `structureBox`.
      - Il punto sta dentro il riquadro della struttura.
    - **Le righe del suggerimento dell'oggetto dicono le misure del telaio di oggi?** No: `lang/en_us.json:120-125` sono testi senza numeri.
    - **Al passo fuori il giocatore ha gia' la grandezza del gioco?** Si'.
      - `leaveFrame` chiama `WornState.changed` (`FrameEntry.java:346`), che chiama `refreshDimensions()` (`frame/WornState.java:42`).
      - L'analisi del rapporto sulla finestra stretta di `stepOut` e' quindi giusta (Minor 1).
    - **Il `back.tick()` aggiunto fa davvero il controllo del tipo?** Si'. In `entity/ExoframeEntity.java:106-108` e `:126-127`, al primo `tick()` (`checkedRegistry`) l'entita' si confronta con il record e si scarta se il tipo e' sbagliato.
    - **Ci sono righe WARN o ERROR nuove che nominano la mod?** No.
      - Normalizzate, le righe di `task-4-prove/tdd/green-server.log` e di `task-3-prove/tdd/green-server.log` sono le stesse, con gli stessi conti, sulla variante `1.21.1-neoforge` (290 test nel Task 3, 295 nel Task 4).
      - `tools/log_allowlist.txt` vuole conti esatti per loader, e le quattro varianti dicono "nessun avviso fuori elenco".
    - **C'e' rumore nuovo nella build?** No.
      - L'avviso di deprecazione di `1.20.1-forge:compileJava` (`fine-build.log:12`) c'era gia' in `task-3-prove/fine/fine-build.log:12`.
      - Quello di `1.21.1-neoforge:compileJava` (`fine-build.log:86`) c'era gia' in `task-3-prove/tdd/green-build.log:9`.
    - **Letture dei file cambiati oltre ai hunk**, solo per i numeri di riga e per i controlli sopra:
      - ricerche di una riga in `FrameEntry.java`, `ExoframeItem.java`, `ModItems.java`, `HeavyFrameGameTests.java`, `en_us.json` e `docs/compat.md`;
      - `GameTestKit.java:145`, `:730-750`, `:812-830` e `:1008-1019`;
      - `HeavyFrameGameTests.java:961-998`.
- ⚠️ Non verificabile dal diff:
  - **L'oggetto nel client vero e nel server dedicato.**
    - In questo task `heavy_exoframe` non e' mai stato caricato in un client vero o in un server dedicato, e i passi del brief non lo chiedono.
    - Il nome, l'icona e l'assenza di un avviso di modello mancante nel log del client li provano solo le prove della parte (`m4p1_shots.sh` e il server dedicato).
    - Il rischio e' basso: il modello e' uguale a `models/item/exoframe.json`, e la texture esiste.
  - **`groundBelow` e la larghezza.**
    - `groundBelow` con il riquadro di oggi (`frame/FramePlacement.java:89`) da' lo stesso punto solo finche' le due corporature sono larghe uguali, cioe' 0,8, e la domanda 4 del proprietario e' aperta.
    - Se cambia `FrameBuild.HEAVY.width()`, `groundBelow` deve passare al riquadro della corporatura.

### Strengths

- **TDD fatto bene.**
  - Ci sono due RED. Nel primo la compilazione si ferma sul solo simbolo atteso.
  - Nel secondo l'implementatore ha scambiato l'ordine dei passi 3 e 4. Falliscono esattamente i quattro test che il codice nuovo deve far passare, ciascuno per la sua ragione (`red-gametests.txt:123-138`).
  - Il test della morte e' dichiarato per quello che e': una guardia, che passava gia'.
- **Prove ai due lati di ogni confine.**
  - Ingresso: con la lastra a 4,5 si rifiuta, con il soffitto a 5,0 si entra.
  - Uscita: con il telaio a 3,5 si rifiuta, a 5,0 si esce; 0,05 di margine da 4,95.
  - Ogni coppia distingue il riquadro del pesante sia da quello di oggi sia da uno troppo alto.
- **Asserzioni forti.**
  - Lo stato del record e' lo stesso oggetto, e la cella e' la stessa.
  - L'elmo stivato si toglie con `takeStowedOfPlaced` e si confronta, danno compreso.
  - Gli oggetti si contano per id, compresa l'assenza di `exoframe`, e i dati si confrontano per uguaglianza.
  - La premessa `Pose.SWIMMING` impedisce al secondo passo della morte di passare a vuoto.
- **`exit` legge la corporatura nel punto giusto.**
  - La legge prima di `leaveFrame`, e un commento dice perche'.
  - La stessa variabile serve al controllo degli altri telai e al passo fuori.
- **`frameItem` e' uno `switch` esaustivo**: una corporatura nuova non compila finche' non ha il suo oggetto.
- **Il telaio di oggi e' identico per costruzione.**
  - `standingBox(feet)` delega a `STANDARD` (`SuitSize.java:126-127`).
  - `EXOFRAME` tiene il suo id e le sue proprieta'.
  - Per le chiamate di oggi `useExoframeItem` usa lo stesso `useOn`.
- **Il rapporto e' onesto.**
  - Segnala da se' il passo fuori non provato, le duplicazioni e il grafo indietro.
  - Le affermazioni che ho controllato sono esatte: la guardia di `exit`, il `refreshDimensions` prima del passo fuori, il RED.
- **La struttura.**
  - L'unico file nuovo e' il modello, di 6 righe.
  - `HeavyFrameGameTests.java` passa da 681 a 1005 righe (+331/-7): i cinque test che il piano mette in questa classe e cinque aiuti privati, nello stesso tema della classe.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. **`frame/FrameEntry.java:372`: nessun test distingue il riquadro della corporatura nel passo fuori.**
   - Al passo fuori il giocatore ha gia' gli occhi del gioco, a 1,62, perche' `WornState.changed` chiama `refreshDimensions()` (`WornState.java:42`).
   - Il riquadro cambia l'esito solo con gli occhi fra 2,97 e 4,95 sopra i piedi del telaio: un giocatore che esce in salto, in caduta o in volo.
   - Con il ritorno a `standingBox(frame)`, i 295 test passerebbero tutti.
   - Eppure il passo fuori esiste proprio per questo caso: senza, il clic dopo prende il pesante al posto del blocco (design §12.14).
   - La correzione non cambia il conto dei test. In un test d'uscita del pesante che c'e' gia', il giocatore esce sollevato di circa 2 blocchi sopra il punto di riposo, e il test verifica che faccia il passo fuori.
   - Per esempio nella meta' che riesce di `heavyExitIsRefusedWhereTheHeavyBoxTouchesAFrame` (`HeavyFrameGameTests.java:689-696`).
2. **Aiuti dei test copiati.**
   - Le copie:
     - `pickUp` (`HeavyFrameGameTests.java:975-979`) e' identico a `FrameItemGameTests.java:276-280`;
     - `removeFramesAndDrops` (`:985-998`) ripete i tre cicli di `FrameItemGameTests.cleanUp` (`:353-367`);
     - `sixScrapPieces` (`:963-969`) ripete il blocco di `ExoframeGameTests.java:319-323` e `:2475-2479`.
   - La ragione del rapporto ("il file non e' nella lista") vale per le copie vecchie, non per le nuove.
     - Le nuove potevano stare in `GameTestKit`, che era nella lista e tiene gli aiuti comuni.
     - Togliere le vecchie vuol dire toccare `FrameItemGameTests` ed `ExoframeGameTests`, fuori dalla lista: lo decide chi coordina.
   - Minor e non Important: e' impalcatura dei test, e nessuna logica di gioco e' duplicata. Se le copie divergessero si vedrebbe un test che fallisce o che lascia sporco, non un comportamento sbagliato nel gioco.
   - Correzione: spostare i tre aiuti in `GameTestKit`, ora o in un task di pulizia, e usarli anche da `FrameItemGameTests` ed `ExoframeGameTests`.

### Assessment

**Task quality:** Approved

**Reasoning:** Il diff fa cio' che chiede il Task 4: chiude la regola di design §6 per l'uscita, la morte, l'ingresso e la raccolta, e il telaio di oggi resta identico per costruzione. I cinque test in mondo provano i due lati di ogni confine, e quattro falliscono in RED per la ragione giusta. Restano due punti Minor: il riquadro del passo fuori, che nessun test distingue, e tre aiuti dei test copiati.
