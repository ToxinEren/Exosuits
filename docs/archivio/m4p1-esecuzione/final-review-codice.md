# Revisione finale della prima metà della 4p-1: area codice e build

Base `b8316ee` (`main`), head `32c0f7c`. I percorsi Java sono relativi alla radice dei package della mod, come nel piano; i JUnit sotto `test/`.

**Come ho letto.** Il pacchetto `final-review-codice.diff` (6120 righe) l'ho letto per intero, in cinque passate:

1. build e configurazioni dei mixin;
2. client: `BuildLook`, disegno, renderer, `HeavyReach` e il mixin;
3. stato, codec e registro;
4. `frame/`, contenuti, entità e comando;
5. test in mondo e JUnit.

Non ho cambiato il checkout, il suo indice, HEAD o i rami. Non ho fatto build e non ho rigirato test.

**Le prove valgono per HEAD.** Fra `9b04077` (Task 4) e `32c0f7c`, `git diff --stat` su `src/` e `build.gradle.kts` è vuoto: dopo il Task 4 sono cambiati solo documenti e scatti. Valgono quindi i conti del rapporto del Task 4:

- 462 JUnit sulle quattro varianti;
- quattro righe `OK <variante>: 295 test obbligatori passati`;
- `OK sources`, `OK jars`, `OK data`, `OK art`.

Valgono anche le esecuzioni del 4u-a: `m4p1_shots.sh` e le dieci sequenze di oggi sulle quattro varianti, con i `log-check.txt` vuoti, e il server dedicato.

**Fuori dal pacchetto ho aperto, ciascuno per un rischio preciso:**

- La regola "un pesante non diventa mai un telaio di oggi" e i chiamanti di oggi:
  - `frame/FrameRealign.java`, `frame/FrameRemoval.java`, `frame/FrameSight.java`;
  - `frame/FrameEntry.java`: `onDeath`, `leaveFrame`, `stepOut`, `standingSpot`, `restingSpot`;
  - `frame/DebugWear.java` (`remove`) e `client/SuitLayer.java` (`wearsSuit`, `suitView`);
  - `compat/impl/FrameStateAccessImpl.java`: `get`, `wornFrameId`, `takeStowed` in sola lettura;
  - `compat/impl/FrameRegistryFormat.java` (che cosa prende il lettore del registro).
- L'ordine fra la grandezza e la guardia degli slot (U-4): `RedstoneExoframes.java:91` e `frame/SlotGuard.java:64`.
- Numeri del telaio di oggi rimasti nel codice che il pesante usa: `compat/impl/DamageClassifierImpl.java` e i testi del suggerimento in `lang/en_us.json`.
- I Minor rimandati e la copertura del culling:
  - `test/compat/impl/SchemaIdsTest.java` e `test/compat/impl/FrameStateSavedDataTest.java:57-66`;
  - `gametest/FrameItemGameTests.java:276` e `gametest/ExoframeGameTests.java:505-535`.
- Un avviso dei mixin di Fabric passerebbe? `tools/check_log.py` (solo la regola che riconosce la mod) e il diff di `tools/log_allowlist.txt`.
- `progress.md` di questa cartella: i Minor rimandati alla revisione finale. Due di questa area mancano dall'elenco dei ruling (sotto).
- I jar in `build/libs/all`, letti con `unzip -l` e `strings`: dove stanno la configurazione e la classe del mixin. Sono del 17/12 alle 23:57, tre minuti prima del commit del Task 4, e da allora `src/` non è cambiato; che abbiano il codice di HEAD è quindi dedotto, non provato.
- `javap` di `EntitySectionStorage`, nei jar del gioco della cache di Gradle: 1.20.1 e 1.21.1 base, Forge 47.4.29, NeoForge 21.1.266. Serve per il margine verticale della ricerca delle entità (Minor 1).
- `grep` su tutto `src/main/java` per chi:
  - legge `build()` e crea un `FrameState`;
  - usa `BY_SLOT`, `EXOFRAME`, `pickedUp` o `standingBox`;
  - crea un `ExoframeEntity`.

### Strengths

1. **"Un pesante non diventa mai un telaio di oggi" (design §6) regge per costruzione.** La regola si verifica in pochi punti.
   - **La corporatura nasce con lo stato.** `FrameState.build` è `final` e nessun metodo lo scrive. Nel codice di produzione `new FrameState(` compare in quattro posti, e ciascuno passa una corporatura:
     - `compat/impl/FrameStateCodec.java:123` la legge dal tag;
     - `compat/impl/FrameStateAccessImpl.java:86` la riceve dalla chiamata;
     - `content/ExoframeItem.java:158` la prende dall'oggetto;
     - `command/ExoframeCommand.java:458` la prende dal ramo del comando.
   - **Il codec.** Scrive la chiave solo fuori da `STANDARD`. Un id sconosciuto, o un valore che non è una stringa, fa lanciare la lettura prima che lo stato nasca. Il registro prende ogni `RuntimeException` del lettore (`FrameRegistryFormat.java:131`, `:152`, `:191`) e conserva la voce grezza. Lo prova `unknownBuildIdKeepsTheEntryUnread`, su due salvataggi.
   - **L'entità.** `FramePlacement.spawnView` (`:112`) è l'unico posto che crea un `ExoframeEntity`, e ne prende il tipo dal record.
     - Al primo tick l'entità del tipo sbagliato si elimina (`entity/ExoframeEntity.java:124-127`), e il riallineamento la ricrea con `spawnView`.
     - Uscita e morte passano da `leaveFrame` e quindi da `spawnView`.
     - L'ingresso veste con la corporatura del record.
     - La raccolta dà `ModItems.frameItem(state.build())`: il suo unico chiamante di produzione è `frame/FrameInteractions.java:243`.
     - L'oggetto posa un telaio della sua corporatura.
     - `FrameRemoval` non restituisce un oggetto telaio.
   - **Il jar vecchio che non salva** [dedotto, non provato]. Un jar senza il pesante che apre il mondo e non cambia il registro non lo riscrive, perché il dato non è da salvare. Il record resta allora `build: "heavy"`, ma nel chunk torna un `exoframe`. Anche questo lo copre il controllo del primo tick, come dice il Javadoc di `alignToRecord`.
2. **Il telaio di oggi è quello di prima, riga per riga.**
   - **`SuitSize` per `STANDARD`.** `dimensions`, `eyeHeight`, `standingBox` e `cullingBox` danno gli stessi `float` con le stesse espressioni (0,8f / 0,6f; 1,65f; 1,8f · 1,65f; 0,5f).
     - `tick` confronta uno di tre `Optional` costanti, quindi non alloca nulla.
     - Per il telaio di oggi ricalcola negli stessi casi di prima.
   - **L'entità e il tipo.** Il culling di `ExoframeEntity` vale `0.5f + 0.5` = 1,0, come la costante tolta. `ModEntities.EXOFRAME` non cambia.
   - **Il client.**
     - Scala e sollevamento vengono da `BuildLook.STANDARD`, che nomina le costanti di oggi.
     - `PilotPose.onScale` ha la stessa condizione di `applies`, perché `wearsSuit` vale `suitView != null`.
     - `ClientCompat.suitRenderer()` ha solo due chiamanti, tutti e due di disegno (`SuitDraw.java:86`, `FirstPersonArm.java:213`): creare il renderer al primo disegno non cambia nulla.
   - **Il codec.** `heavyBuildRoundTripsAndStandardWritesNoKey` confronta il tag di oggi con uno scritto a mano chiave per chiave. Il pacchetto di sincronizzazione usa lo stesso `write`.
   - **I chiamanti di oggi** (Decisione 4) ci sono tutti e valgono `STANDARD`.
3. **DEC-23 rispettato.** Ho diviso per lato i lettori di `build()` di tutto `src/main/java`, `gametest/` escluso.
   - **Sul server leggono il registro:**
     - `SlotGuard.java:104`, `DebugWear.java:58` e `:66`;
     - `FramePlacement.java:47` e `:112`;
     - `FrameEntry.java:143`, `:156` e `:204`;
     - `ExoframeItem.java:104`;
     - `ExoframeEntity.java:126`, solo con un `ServerLevel`.
   - **Sul client** si legge solo `SuitView.build()` oppure `ExoframeEntity.build()`:
     - la vista viene dal torso (`Placeholders.torsoBuild` in `SuitLayer.decode`) o dal tipo dell'entità (`ExoframeEntityRenderer.java:92`);
     - `ExoframeEntity.build()` legge il tipo dell'entità.
   - Nessun codice client legge la corporatura dallo stato di `FrameStateClientCache`. `BY_SLOT` si usa solo dentro `Placeholders`.
4. **Switch esaustivi dove uno sbaglio costerebbe di più.** Lo sono `ModEntities.type`, `ModItems.frameItem`, `BuildLook.of`, `SuitModel`, la maschera di `SuitRendererImpl` e il messaggio di `debug wear ... scrap`. Una corporatura nuova non compila finché non ha tipo, oggetto, numeri e file.
5. **La configurazione dei mixin solo di Fabric fa quello che dice.**
   - I tre agganci restituiscono il valore del gioco (`HeavyReach`), con una chiamata ciascuno e senza stato.
   - Nei jar di `build/libs/all` la classe sta solo in quello di 1.20.1-fabric, con `Lnet/minecraft/class_757;` e `method_3190(F)V`. La configurazione sta solo nei due jar Fabric, ed è elencata in `fabric.mod.json`.
   - Nei log del client non c'è nessun avviso dei mixin. `check_log.py` segnala ogni WARN che contiene "exoframe" e ogni errore di applicazione di un mixin, e i `log-check.txt` di 1.20.1-fabric sono vuoti.
   - Le esclusioni di `build.gradle.kts` seguono la forma di quella della grandezza, con il perché scritto accanto.
6. **Log.** Il codice non aggiunge nessuna riga di log, e `tools/log_allowlist.txt` cambia esattamente delle due righe di `heavy_exoframe`.
7. **Test forti, ai due lati di ogni confine.** Ogni entrata del Review Focus di questa metà ha il suo test:
   - il torso dell'altra corporatura nei due versi, con il riassunto del record e nessun torso nell'inventario;
   - l'uscita: rifiutata con un telaio a 3,5 sopra i piedi, riuscita a 5,0;
   - la morte in una galleria alta 3, con la premessa `SWIMMING`;
   - l'id sconosciuto, riscritto identico per due salvataggi;
   - il cambio di corporatura, con l'elmo stivato restituito una volta sola.

   I segnaposto si contano per id. `HeavyPlaceholderGeometryTest` scrive l'eccezione dei rientri per nome e vuole proprio 0,05.
8. **Forma.**
   - Javadoc e commenti sono in italiano con apostrofi ASCII; l'unico carattere non ASCII aggiunto è `§`.
   - Nessuna riga Java aggiunta supera i 120 caratteri.
   - Non ci sono direttive Stonecutter nuove.
   - Si cita solo il design.

### Issues

#### Critical (Must Fix)

Nessuno.

#### Important (Should Fix)

Nessuno.

#### Minor (Nice to Have)

1. **La ricerca delle entità del gioco non vede un pesante dall'alto, nella fascia fra 4,0 e 4,95 sopra i suoi piedi, quando nel mezzo passa un confine di sezione.**
   - **Dove:**
     - `frame/FramePlacement.java:47-49` (`place`);
     - `frame/FrameEntry.java:206` (il controllo `FRAME_TAKEN` dell'uscita);
     - `frame/FrameEntry.java:447` (`standingSpot` del passo fuori);
     - con un effetto minore, `frame/FrameSight.java:40-41`.
   - **Che cosa.** `getEntitiesOfClass` cerca solo nelle sezioni di 16 blocchi comprese fra la `minY` del riquadro meno 4,0 e la sua `maxY`, senza margine in alto. Lo dice `javap` di `EntitySectionStorage.forEachAccessibleNonEmptySection`, uguale su 1.20.1 e 1.21.1 base, su Forge 47.4.29 e su NeoForge 21.1.266.
     - Un'entità sta nella sezione del blocco dei suoi piedi, e il pesante è il primo telaio alto più di 4 (4,95).
     - Il caso: il pesante ha i piedi in f, appena sotto un multiplo di 16 (16k − 0,95 < f < 16k), e un altro riquadro parte fra 16k + 4 e f + 4,95. I due riquadri si toccano, ma la ricerca non trova il pesante.
     - Un esempio: il pesante con i piedi a y 63,5, su una lastra, e un altro telaio con i piedi fra 68,0 e 68,45.
   - **Perché conta.** In quella fascia succedono due cose:
     - `place` posa un secondo telaio dentro la cima del pesante;
     - l'uscita non dice `FRAME_TAKEN`.

     Ne vengono due riquadri sovrapposti, in altezza fino a 0,95: proprio ciò che quelle regole evitano (design §12.14). È il Review Focus 2 al contrario.
     - Il verso provato dal test va bene: il riquadro alto del pesante che cerca un telaio sopra di sé lo trova, perché la ricerca arriva alla `maxY`.
     - Il telaio di oggi, alto 2,97, non ne soffre.
     - **Che cosa serve perché succeda.** L'uscita e `debug place` posano il telaio ai piedi del giocatore. Basta quindi un ripiano accanto al pesante, con il piano fra 4,0 e 4,95 sopra i suoi piedi, e il giocatore fermo sul bordo, con il riquadro sopra la testa del pesante. L'oggetto invece posa al centro di un blocco: lì serve un blocco costruito dentro la cima del pesante, e il telaio non impedisce di costruire.
     - È Minor per tre ragioni. Servono quel ripiano e un pavimento del pesante a quell'altezza. Nulla si perde o si duplica. In questa metà il pesante viene solo dai comandi.
   - **Come sistemare.**
     - Una ricerca comune dei telai che toccano un riquadro, da usare nei tre posti: il riquadro cercato si allarga in basso di almeno 0,95, cioè l'altezza del telaio più alto meno 4, e il risultato si filtra con `getBoundingBox().intersects(box)`.
     - Va scritto nei riporti di design §11. Si fa dove si riapre il piazzamento (la 4p-2, il piazzare dall'oggetto) o in un task della seconda metà.
     - La prova: i piedi del pesante appena sotto un multiplo di 16, un ripiano accanto con il piano fra 4,0 e 4,95 sopra di essi, e da lì un'uscita o un `debug place`, che devono rifiutarsi.
     - `FrameSight`: il primo ramo, con gli occhi dentro un telaio, può mancare il pesante. Il secondo ramo lo trova lo stesso, perché cerca in un riquadro allargato di 1,0. Si perde solo la scelta del centro più vicino.

2. **Nessun test prova il culling di chi indossa il pesante (0,8).**
   - **Dove:** `frame/SuitSize.java:145-154` e il test `gametest/HeavyFrameGameTests.java:164`.
   - **Che cosa.** Per il telaio di oggi c'è `gametest/ExoframeGameTests.java:518` e `:528` (allargato di 0,5). Per il pesante `FrameBuildTest` prova il numero, non che `cullingBox` lo usi.
   - **Perché conta.** Tornare a `SuitSize.CULLING_MARGIN` passerebbe tutti i 462 JUnit e i 295 test in mondo. Nel gioco si vedrebbe un braccio della tuta che sparisce al bordo dello schermo.
   - **Come sistemare.** In `heavyWearerHasTheHeavyBoxAndEyes`, dopo `wear`, un'asserzione: `near(SuitSize.cullingBox(player, box), box.inflate(0.8, 0, 0.8))`, con i conti uguali.
     - Si fa insieme al Minor rimandato del passo fuori (sotto), nello stesso giro di test in mondo.
     - Il posto è un task della seconda metà che li rigira già: per esempio il Task 7, che aggiunge un test a questa classe.

3. **In quattro punti la corporatura si sceglie con un ternario o con degli `if`, non con uno switch esaustivo.**
   - **Dove:** `content/ModEntities.java:61-62` (`buildOf`: "se no quella di oggi"), `frame/Placeholders.java:72-75` (`placeholder`), `:99-108` (`torsoBuild`) e `:58-68` (`isPlaceholder`).
   - **Perché conta.** Con una terza corporatura questi punti compilano lo stesso, e le danno il tipo, il torso e la grandezza del telaio di oggi. È proprio il verso che design §6 vieta. Invece `type`, `frameItem`, `BuildLook.of`, `SuitModel` e la maschera non compilerebbero.
   - **È anche una nota sul piano**, che vuole questa forma ("`STANDARD` altrimenti").
   - **Come sistemare.** `buildOf` e `torsoBuild` come ricerca su `FrameBuild.values()`, per `buildOf` il tipo di `type(b)` e per `torsoBuild` il torso di `placeholder(b, CHEST)`; `placeholder` come switch.
   - **Quando.** All'arrivo di una corporatura nuova, che secondo design §2.7 alza anche lo schema, oppure insieme al Minor 2 del Task 1b (sotto). Non c'è fretta: oggi le corporature sono queste due.

### Ruling (area codice)

- **T1a-1: d'accordo.** Ora la regola vale: alla prima unione tutte le sue strade sono coperte (Strengths 1).
- **T1a-2 e U-4: d'accordo con l'accettazione.** La grandezza sbagliata non resta: dura un tick.
  - **Anche il server tiene la grandezza sbagliata per una parte del tick.** `SuitSize.tick` gira su `PLAYER_PRE` e la guardia su `PLAYER_POST` (`RedstoneExoframes.java:91`, `SlotGuard.java:64`). Nel mezzo `updatePlayerPose` può scegliere una posa adatta al riquadro piccolo. Per esempio, sotto un soffitto fra 4,125 e 4,95 il giocatore starebbe in piedi per un tick, poi tornerebbe accovacciato [dedotto dall'ordine dei tick, non provato].
  - **Resta un caso transitorio e raro.** Lo innesca un comando o un'altra mod che scrive gli slot armatura. Vale anche al contrario: il telaio di oggi può stare un tick a 4,95.
  - **Il test fa bene a scriverlo come atteso.** `heavyWearerHasTheHeavyBoxAndEyes` vuole 2,97 dopo il tick della grandezza, e così prova il ricalcolo al cambio di corporatura.
  - **Correggerlo costa troppo per questa unione.** Toccherebbe i tempi della guardia del telaio di oggi (design §2.6) e le prove nel client vero.
- **T2-1: d'accordo, e il rischio è anche più basso di come lo descrive il ruling.** Ogni corporatura ha nei registri un tipo di entità e un torso suoi (design §2.2). Per quanto so, la sincronizzazione dei registri dei tre loader non lascia entrare un client a cui mancano voci del server [dedotto, non provato qui]. Quindi un client non riceve mai uno stato con una corporatura che non conosce, finché ogni corporatura nuova porta le sue voci. Il Javadoc di `readTrusted` va corretto lo stesso (sotto).
- **D4 (il rientro di 0,05): d'accordo.** `HeavyPlaceholderGeometryTest` scrive le facce per nome e vuole esattamente 0,05. Il lato sinistro è specchiato anche nell'eccezione.
- **Gli altri ruling non sono di quest'area.** T1b-1, T1d-1..4, D1-D3, D5, U-0..U-3 e U-5 riguardano scatti, sequenze, il segnaposto generato o il processo: spettano a strumenti e documenti.

### Deferred minors of the task reviews (your area)

**Dall'elenco dei ruling:**

| Minor rimandato | Verdetto | Ragione |
|---|---|---|
| Task 2: `compat/impl/FrameStateCodec.java:93-118`, i Javadoc di `read` e `readTrusted` non dicono che lanciano `IllegalArgumentException`; a `:114` "cosi' un tag corrotto non fa lanciare {@code restoreModules}" | **fix before merge** | La frase di `:114` è vera alla lettera (parla di `restoreModules`), ma è fuorviante: chi la legge capisce che il metodo non lancia mai per un tag rovinato, e nessun `@throws` dice il contrario. Il contratto è cambiato, il metodo non lo dice, e nessun task dopo apre il codec. Il chiamante che non prende l'eccezione è il client (T2-1). Basta un `@throws` per metodo: solo Javadoc, basta la build. |
| Task 2: `test/compat/impl/FrameStateCodecTest.java:202-208` ripete `stowedEntry` | can stay | Sono sette righe di dati di prova. Usare l'aiuto di un'altra classe di test legherebbe due classi per poco. |
| Task 2: "in the file" in `HeavyFrameGameTests` | obsolete | Corretto nel Task 3: ora dice "as saved" e "read back", e il Javadoc di `heavyRecordIsSavedAndReadBack` (`:401`) parla del tag in memoria. |
| Task 2: `FrameStateCodec.java:202-203`, il ramo di `SchemaIds.safeId` senza una prova | can stay | `safeId` ha la sua prova (`SchemaIdsTest.safeIdIsTruncatedAndHasNoControlCharacters`), e il registro salta la voce per qualunque eccezione del lettore. |
| Task 3: `GameTestKit.frameWithStowedBoots` crea il tipo di oggi | obsolete | `GameTestKit.java:366` passa `state.build()`. |
| Task 3: nessun `heavy_exoframe` del tipo giusto vive oltre il primo tick | obsolete | `assertReplaced` dà `back.tick()` (`:850`) e controlla che resti. |
| Task 3: il Javadoc della classe `HeavyFrameGameTests` va a capo male | obsolete | Riallineato (`:68-79`). |
| Task 4: nessuna prova del riquadro di `stepOut` (`frame/FrameEntry.java:372`) | can stay | La riga è giusta: legge la corporatura prima di `leaveFrame`, la stessa del controllo dell'uscita, che è provato. Il passo fuori non tocca la regola di design §6. L'asserzione (chi esce circa 2 blocchi sopra il punto di riposo fa il passo) va nel primo task della seconda metà che rigira i test in mondo, con il Minor 2 qui sopra. Farla ora vorrebbe un giro sulle quattro varianti solo per una guardia. |
| Task 4: `pickUp`, `removeFramesAndDrops` e `sixScrapPieces` copiati | can stay | Sono impalcatura di test, poche righe. Togliere le copie vecchie tocca le classi di test del telaio di oggi e vuole un giro sulle quattro varianti: va in un task della seconda metà che apre `GameTestKit`. |

**Mancano dall'elenco dei ruling.** Tre punti di `progress.md` (righe 27, 55 e 75) rimandano alla revisione finale due Minor di quest'area che l'elenco non riporta:

| Minor rimandato | Verdetto | Ragione |
|---|---|---|
| Task 1b, Minor 2: tre switch per un solo schema di nomi, divisi fra `compat/impl/client/SuitModel.java:26-33` e `SuitRendererImpl.java:88-92` | can stay | Sono esaustivi: una corporatura nuova non compila senza i tre file. Il Task 6 apre `SuitRendererImpl` e può riunirli, insieme al Minor 3 qui sopra. |
| Task 3: il Javadoc della classe `frame/FrameRealign.java:30` nomina solo l'entità senza record | **fix before merge** | Nessun task dopo apre il file. L'elenco del Javadoc si presenta come completo, ma gli manca l'entità del tipo sbagliato: si elimina al primo tick, e il riallineamento la ricrea del tipo del record. Basta una frase, solo Javadoc, nello stesso commit del codec. |

Restano ai task della seconda metà a cui `progress.md` li manda, e non chiedono nulla prima di questa unione:

- Task 5: i Minor 3 e 4 del Task 1b (nessuna prova che i cubi riempiano l'ingombro tranne il tunnel; collezioni `static final` riempite in `@BeforeAll` in `HeavyPlaceholderGeometryTest` e `GlowMaskTest`);
- Task 6: il Minor 3 del Task 1c. Il testo del log a `compat/impl/client/SuitRendererImpl.java:153` dice ancora "logged once per session", mentre ora vale per sessione e per corporatura.

Gli altri rimandati non sono di quest'area:

- il Minor 1 del Task 1b (`tools/check_art.sh`, i cicli di confronto ripetuti) e il Minor 1 del Task 1c (`tools/check_jars.sh`, dove (e3) ripete quattro controlli di (e2)): vanno al revisore di strumenti e documenti;
- quelli del Task 1d e del 4u-a riguardano `tools/` e i README: stessa area.

### Declined to judge

- Pilota (con la regola di oggi per le parti nascoste), oggetto in mano, braccio in prima persona, testa della tuta e portata del pesante, che oggi hanno i numeri del telaio di oggi o del gioco: sono della seconda metà ("Se si divide in due unioni").
- Fasce del clic (un pesante piazzato si clicca con quelle di oggi), stazione (vista senza corporatura, anteprima a 32), ricetta, scheda creativa e icona dell'oggetto: sono della 4p-2.
- I limiti di design §3.3 (un pesante lasciato sotto meno di 4,2 non si svuota né si raccoglie; i portali sono di sola andata): sono scelte del design, provate dalla checklist della 4p-2.
- Un jar più vecchio che rilegge i pesanti come telai di oggi (design §2.7): è una scelta del design, con lo schema che resta 2.
- Il client che legge lo stato con `readTrusted` senza prendere l'eccezione (T2-1): è un ruling, giudicato sopra.
- Come si compone il mixin con quelli di altre mod su `GameRenderer.pick` (Decisione 22): in questa metà gli agganci non cambiano nulla; si prova con la portata.
- Il pesante indossato su un veicolo o una cavalcatura, alto 4,95 anche da seduto: il design tace, e il codice è lo stesso del telaio di oggi, che questo ramo non tocca. È un passo per la checklist sul PC.
- `debug wear` dell'altra corporatura con il registro in sola lettura: il comando dice che è riuscito e non cambia nulla, come le forme di oggi in sola lettura. È un comando di debug, con il comportamento di prima.
- Il segnaposto generato (`geo/exoframe_heavy.geo.json` e le PNG): è fuori dal pacchetto; ne ho letto solo il test.
- Script, README, checklist, `docs/compat.md`, il controllo (e3) di `check_jars.sh` e `check_log.py`: sono dell'area strumenti e documenti. Di `log_allowlist.txt` ho guardato solo che cambiasse delle due righe.

### Assessment

**Ready to merge:** With fixes

**Reasoning:** Il codice tiene per costruzione le due regole che contano (il pesante resta un pesante, il telaio di oggi è identico), e una prova copre ogni entrata del Review Focus di questa metà. Prima dell'avanti veloce bastano due correzioni di Javadoc, senza cambi di comportamento (`FrameStateCodec.read`/`readTrusted` e la classe `FrameRealign`), mentre i tre Minor vanno nei riporti e nei task dopo.
