# Ricognizione per la 4b-2, "Verniciare": le prove

Tutto è letto sul clone fermo a `a8d3322` (ramo `m4b2-lettura`); nessuna build, nessun client, nessun server.

**Segni.** [letto] con file:riga; [bytecode] = `javap -c -p` sui quattro jar del gioco; [misurato] con il comando; [calcolato] con il conto; [dedotto]; [proposta] = non c'è ancora, lo consiglio io. [C nome] = uno script di `<scratchpad>/m4b2/prove/`.

**Abbreviazioni.** `J:` = `src/main/java/com/toxineren/exoframes/`, `G:` = `J:gametest/`, `T:` = `src/test/java/com/toxineren/exoframes/`, `tc:` = `tools/client/`, `tg:` = `docs/test-in-gioco/`. M4 = `docs/superpowers/specs/2026-11-19-m4-stazione-design.md`, P = `docs/superpowers/specs/2026-12-11-exoframe-pesante-design.md`, C4 = `docs/superpowers/specs/ricognizioni/2026-12-04-m4b1-codice.md`, CL = `tools/client/README.md`. "Clip" = il ritaglio dell'anteprima negli scatti, `184x232+596+74`.

I nomi delle classi nuove (`DyePalette`, `PaintRegions`, `PaintPlan`, `ColorPreset`, `PaintInfo`) sono quelli proposti dalle ricognizioni sorelle (`server.md`, `dati.md`, `schermata.md`, `colori.md`); se il piano li cambia, i test li seguono.

## 0. In breve

1. Oggi, per variante: **516 JUnit** e **318 test in mondo** [misurato: `grep -rhE '^\s*@Test\b' src/test/java | wc -l`; `cat G:*.java | grep -cE '^[[:space:]]*add\(tests,'`]. Tredici sequenze del client; tre aprono la stazione: `m4a`, `m4b`, `m4p2`. La CI fa JUnit, test in mondo e i controlli di sorgenti, disegni, dati e jar (`build.yml:19-40`), mai il client né il server dedicato [letto].
2. **Di `m4b_shots.sh` non si rompe nulla**: nessun suo controllo guarda la schermata intera. Si rompono quattro controlli altrove, tutti per il magenta della tavolozza: `anteprima`, `rotazione`, `smontaggio` di `m4a` e `anteprima` di `m4p2` (§3.3).
3. Un numero solo li tiene tutti buoni: la soglia del magenta da 0,45 a **0,30**. Misurato su scatti veri con la tavolozza incollata sopra: ritaglio e schermata tornano uguali (18582 e 18582). E provato: i controlli delle sei sequenze che contano il magenta, rifatti con 0,30 sugli scatti delle ultime corse vere delle quattro varianti, passano tutti (§3.3). Va cambiata nelle sue cinque copie, prima del commit che disegna la tavolozza.
4. La prova di vernice e preset entra nella **stessa esecuzione** di `m4b_shots.sh`, dopo il passo 10, già in sopravvivenza: 30 s di passi (38 al peggio) e circa 20 s di misure. La sequenza passa da 193-236 s a circa 243-295 [calcolato].
5. La tinta delle prove è la **lime** (5), con il blu (11) dove servono due colori: negli scatti di oggi i loro colori dipinti danno 0 pixel, e non entrano nelle misure del magenta e delle luci. **Corretto nella verifica**: lo 0 vale per il lime in tutti i 176 scatti del repository; il blu c'è nei due sott'acqua dei Fabric, `vasca-spazio` di `m3c`, fino a 12 023 pixel (colori.md §4.6).
6. Lo strumento principale è `differenza` fra scatti della stessa corsa (0,2 s l'una, attese 0 pixel); `colore` (2 s) solo per dire quale colore è.
7. **Nessuno script riapre un mondo**: `client_shot.sh` cancella la cartella a ogni esecuzione (`tc:client_shot.sh:394`). "I preset restano dopo un riavvio" (M4:454) si prova con un file preparato che il server legge all'avvio della corsa e un controllo del file che scrive alla fine (§3.6): zero secondi in più di gioco.
8. Il server dedicato senza giocatori non apre mai il file dei preset: lì si provano le config vecchie e i colori dei telai dopo un riavvio, non i preset (§4).
9. **Lo script del server dedicato non è nel repository né nell'archivio**: le copie sono due, tutte e due in cartelle temporanee (**corretto nella verifica**: §4.1). Va portato in `tools/` prima di tutto il resto.
10. Quattro cose oggi non le guarda nessun test: i nomi `color_primary` e `color_secondary` (cambiarli cancellerebbe i colori dei mondi con tutti i test verdi), il pagamento fuori dal gioco, un texel acceso su una zona dipinta del telaio di oggi, "All: N" con tutti i pezzi nel client vero (§1.7).
11. Servono 67 JUnit e 34 test in mondo nuovi: circa 583 e 352 per variante (§2).
12. Da rifare **24 scatti di riferimento**, tutti con la schermata; la checklist diventa `m4b-riparare-verniciare.md` con i passi 1-25 di oggi e i nuovi dal 26.

---

## 1. Le prove di oggi

### 1.1 Dove girano

| Prova | Come si lancia | In CI | Quanto dura |
|---|---|---|---|
| JUnit, quattro varianti | `./gradlew :<v>:test` | sì, `build.yml:19` | non misurato qui |
| Test in mondo, quattro varianti | `bash tools/run_gametests.sh` | sì, `:25` | 141-171 s per le quattro (M4:969, con 281 test) [letto] |
| Sorgenti, disegni, dati, jar | `check_sources.sh`, `check_art.sh`, `check_data.sh`, `check_jars.sh` | sì, `:27`, `:36`, `:38`, `:40` | — |
| Sequenze del client, una variante alla volta | `EXO_ACCEPT_EULA=true bash tools/client/<nome>_shots.sh <v> <cartella>` | no | `m4a` 173-196 s, `m4b` 193-236, `m4p2` 221-261 (CL:385) [letto]; tutte e tredici da 52 a 61 minuti per variante [calcolato: somma degli intervalli di CL:385] |
| Server dedicato | script fuori dal repository (§4) | no | 103-175 s per variante [misurato: `server.txt` dell'ultima corsa] |
| Checklist sul PC | `tg:` | no | — |

Quali sequenze rifare: la parte 4p-3 ha rifatto solo quelle toccate, ma **una riga cambiata in `SuitRendererImpl`, `SuitDraw` o `SuitBoneRules` le fa rifare tutte** (P:1129) [letto]. L'anteprima dei colori deve quindi passare dai dati (`SuitView`) e non dal disegno: altrimenti è un'ora per variante.

### 1.2 JUnit su stazione, colori e pagamenti

| Classe (test) | Che cosa prova | Con la 4b-2 |
|---|---|---|
| `T:core/station/StationActionTest` (6) | la tabella dei numeri nei due versi, i buchi, gli argomenti fuori posto. `repairLockPaintAndPresetNumbers` :58 fissa **già** 32-48, 64-80, 96-98 e 100-102 | resta com'è |
| `T:core/station/StationViewTest` (12) | la copia dei pezzi, dei colori non dipinti (`unpaintedColoursStayUnpainted` :91), la scelta iniziale, l'uguaglianza (:170), la risposta e i suoi tetti, unità e materiale (:267), la corporatura (:335) | cresce con i campi nuovi |
| `T:station/StationViewCodecTest` (7) | andata e ritorno; la vista piena scritta byte per byte in esadecimale (`TODAYS_FULL_VIEW` :48, 231 byte) e quella nuda; la più grande ≤ 650 e uguale a 636 (`largestViewStaysWithinItsBudget` :182); un testo troppo lungo rifiutato da chi scrive e da chi legge (:269) | **si rompe** quando la vista cresce |
| `T:core/station/RepairRuleTest` (13) | punti di un'unità, arrotondamenti, unità per eccesso, ordine dei pezzi, pezzo peggiore, numeri grandi | è il modello di `PaintPlanTest` |
| `T:core/station/TickGateTest` (4), `StationReachTest` (8) | una scrittura per tick; la portata della stazione | restano |
| `T:client/StationLayoutTest` (22) | rettangoli dentro la schermata e non sovrapposti (:78), i riquadri riservati alla 4b (`RESERVED_4B` :69), i punti di clic negli scatti (:177), la vista dell'anteprima con corporatura e luci (:248, :266, :283), nessun colore della schermata magenta (:299), i disegni e la legenda (:313), i clic dei posti (:380), la risposta su due righe per 60 tick (:513, :543), i pulsanti della riparazione (:577), il riquadro del materiale (:636) | `RESERVED_4B` **si rompe** |
| `T:client/GuiMapTest` (3) | nomi e posti dei disegni uguali a `tools/art/gui_map.json`; cinque rettangoli elencati come "solo sfondo" (`BACKGROUND_ONLY` :42) | l'elenco **si svuota** |
| `T:client/TierPaletteTest` (2) | i colori del Rottame uguali a `docs/arte/README.md:103` (:22), ogni livello ne ha due | resta; quella riga non si riformula |
| `T:core/armor/AppearanceTest` (5), `T:core/frame/FrameStateAppearanceTest` (2) | colori fuori da 24 bit rifiutati, al più quattro decalcomanie, copia immutabile; montare e smontare azzerano l'aspetto | restano |
| `T:compat/impl/PieceTagsTest` (11) | un pezzo letto dai dati: colori ridotti a 24 bit (:108), colore assente = non dipinto (:125), decalcomanie | cresce: le chiavi per esteso |
| `T:compat/impl/SuitSummaryTagsTest` (11) | il riassunto che i client leggono dall'entità, colori compresi (:162) | resta |
| `T:compat/impl/FrameStateCodecTest` (21) | il registro: l'aspetto va e torna (:97), un record di prima del pesante scritto per esteso, ma **senza colori** (:126-154) | cresce |
| `T:compat/impl/FrameStateSavedDataTest` (31), `RegistryFileTest` (10), `SchemaIdsTest` (2) | schema più nuovo o non numerico in sola lettura (:767, :793), voci non lette riscritte identiche (:508), ogni cambio segna il dato (:824); file troncato, copia precedente, permessi (:84-:315) | restano: modelli per i preset |
| `T:compat/client/SuitViewTest` (7), `SuitBoneRulesTest` (13) | non dipinto = colore del livello (:31); la regione dal suffisso dell'osso (:88), il colore dal pezzo dello slot (:107); corporatura e luci sopravvivono alle copie (:107, :126) | restano |
| `T:art/ExoframeGeometryTest` (10), `HeavyGeometryTest` (13), `GlowMaskTest` (5) | quattro stati e tre regioni per pezzo (:222), stati con le stesse scatole (:257); sul pesante nessun texel acceso su una zona dipinta (:470) | base di `PaintRegionsTest` |
| `T:configfile/ConfigFileTest` (21), `T:core/config/ExoframesConfigTest` (19) | file della 3c (:151), della 4a (:171), senza `heavy` (:210): nessuna riga nel log; decimale in un intero = tutto ai predefiniti (:122); predefiniti e limiti di ogni campo | crescono |
| `T:LangFilesTest` (2) | il solo file inglese, senza chiavi doppie | resta |

Nessun JUnit prova `J:frame/Payment.java`: usa le classi del gioco. Lo provano solo i test in mondo [letto].

### 1.3 In mondo, sulla stazione e sui pagamenti

`G:RepairGameTests.java` (14), il modello di tutto il pezzo:

| Test | Che cosa prova |
|---|---|
| `repairMaterialFallsBackToIron` :98 | un id che non c'è, o l'aria, vale il lingotto, con il suo WARN |
| `viewCountsTheMaterialWithTheOffhand` :124 | la vista conta barra, inventario e seconda mano, come il pagamento |
| `paymentTakesHotbarThenInventoryThenOffhand` :171 | l'ordine del pagamento, senza la stazione |
| `oneUnitRepairsABrokenPiece` :220 | un lingotto preso, 45 punti, il riassunto dell'entità nello stesso tick, un suono |
| `repairAllFromBrokenTakesFourOfFive` :241, `repairAllWithTwoIngotsStopsAtNinety` :257 | "All: N" prende solo ciò che serve, o finché basta |
| `repairWithAllSelectedReachesThePiecesInOrder` :277 | tutti i pezzi, nell'ordine degli slot, saltando chi non ha materiale |
| `fullPiecesAnswerNotNeededOrNoneNeeded` :310, `withoutMaterialAnswersMissing` :337 | le tre risposte di rifiuto, nulla preso, nulla suona |
| `creativeRepairsForFree` :358 | in creativa nulla si paga |
| `paymentGoesHotbarInventoryOffhandNeverCursor` :381 | lo stesso ordine dal pulsante, mai dal cursore |
| `refusedWriteAnswersFailedAndTakesNothing` :418 | il registro rifiuta: `FAILED`, nulla preso |
| `cellOrEmptySlotSelectedGivesNoReply` :441 | cella, posto vuoto, livello senza materiale: `REFUSED` muto |
| `twoMenusRepairingOneFramePayOnce` :466 | due menu nello stesso tick: paga uno solo |

`G:StationActionGameTests.java` (18): scelte libere e nella vista (:120), scelta svuotata da un altro che resta e non fa nulla (:148), montare dal cursore con durata e colore (:182) e i rifiuti (:219), risposta uguale con un numero nuovo (:276), smontare con durata e colore (:315), inventario pieno (:365), cella (:388), **una scrittura per tick per menu** (:440), **record e permesso riletti a ogni azione** (:477), scrittura rifiutata (:512), pezzo senza oggetto (:563), lucchetto (:589, :622, :648, :682), rinforzato (:711), pesante montato, riparato e smontato che resta pesante (:751).

`G:StationMenuGameTests.java` (18): pulsanti di un altro menu o di uno chiuso (:148), spettatori e morti (:186), ricerca del telaio (:226, :257), clic senza telaio o con telai bloccati (:292, :330, :371), chiusura quando il telaio va via (:407, :456, :498, :554), **vista all'apertura confrontata intera** (:630), vista entro un tick e una per tick (:701, :756), diritti e `free` di chi guarda (:808), corporatura (:869), pacchetti in ritardo (:923), spostamento rapido (:961).

`G:RepairKitGameTests.java` (10, :109-:406): il kit; da qui l'uso di `refusePlacedUpdates` e di due giocatori nello stesso tick. `G:StationBlockGameTests.java` (10): solo il blocco, nulla cambia. Colori altrove: `G:ExoframeGameTests.java:392` (`debugWearWithStateAndColors`) e :261, :771, :826, :915, :1614, :2507, :2829; `G:HeavyFrameGameTests.java:382` [letto].

### 1.4 Gli aiuti che un test nuovo trova già (`G:GameTestKit.java`)

| Aiuto | Riga | A che cosa serve alla vernice |
|---|---|---|
| classe `Bench` | :1149 | stazione, telaio, giocatori, registro dei suoni e passi in tick; pulisce da sola |
| `Bench.player` / `operator` / `join` | :1177 / :1185 / :1190 | A in sopravvivenza; un operatore con `isCreative()` vero solo in creativa; un secondo giocatore |
| `Bench.frame`, `adopt`, `open` | :1198, :1203, :1209 | un telaio con lo stato dato, sopra la stazione; il menu aperto |
| `Bench.assertSounds` | :1214 | i suoni, in ordine |
| `Bench.run`, `then`, `last` | :1220, :1237, :1254 | un'azione per tick: il turno di scrittura è uno per tick |
| `assertPress(helper, menu, player, button, Outcome)` | :983 | preme e vuole quell'esito |
| `pressButton` | :978 | il pacchetto vero del gioco |
| `placedRecord` | :1005 | lo stato nel registro |
| `withPieces` | :991, :996 | uno stato con i pezzi dati |
| `sixScrapPieces`, `scrapPiece`, `scrapPieceStack(slot, durata, aspetto)` | :576, :571, :588 | l'ultimo mette un pezzo dipinto sul cursore |
| `openStation`, `frameOnStation`, `placeStation` | :949, :968, :1035 | senza `Bench` |
| `countInMainInventory` | :764 | **non conta la seconda mano** |
| `modMessages`, `messages` | :1016, :174 | ciò che finisce sulla barra delle azioni (deve essere nulla) |
| `standFacingNorth`, `runCommand`, `exoframeCommand` | :699, :689, :708 | i comandi di debug con i colori |

In `G:RepairGameTests.java` ci sono undici aiuti privati che servono uguali: `assertAfter` :505, `assertDurabilities` :518, `scrapAt` :527, `reply` :551, `missing` :559, `assertItem` :571 e gli altri fino a :582. Vanno spostati nel kit, non copiati [proposta].

La facciata `J:compat/GameTests.java` dà: `saveRegistry` :110, `registryFolder` :116, `registryContents` :119, `readRegistry(server, cartella)` :130 (un secondo archivio sulla stessa cartella, come un riavvio), `refusePlacedUpdates` :148 (con `Refusal`, da aprire e chiudere nello stesso corpo). **I preset non hanno nessuno di questi gemelli.** Il modello di un salvataggio riletto è `registryFileIsReadBack` (`G:ExoframeGameTests.java:2901`), di un file rotto `registryFileWithoutSectionsIsReadOnly` (`G:CarryOverGameTests.java:235`) [letto].

### 1.5 Regole e trappole per chi scrive

- **`isCreative()` è sempre vero** per il giocatore finto di `mockServerPlayer` e `survivalPlayer`; `instabuild` segue la modalità (`J:compat/GameTests.java:35-45`). **Corretto nella verifica**: non per tutti. Quello di `operatorPlayer` segue la modalità di gioco (`J:compat/impl/GameTestsImpl.java:124-131`, `:202`): in sopravvivenza le due risposte coincidono e questo errore non si vedrebbe mai. I test del pagamento usano `Bench.player` (un `mockServerPlayer` in sopravvivenza), non `Bench.operator` (`G:GameTestKit.java:1177-1187`) [letto]. Se il codice usa quello sbagliato, in sopravvivenza dipinge gratis e il colore è giusto: lo prende **solo un conto delle tinte rimaste** [letto; dedotto].
- Una scrittura per tick per menu: due pulsanti nello stesso corpo danno `THROTTLED` al secondo. Si usa `Bench.then`.
- Un rifiuto finto (`Refusal`) si apre e si chiude nello stesso corpo sincrono: i test girano insieme sullo stesso registro (`:138-148`).
- Su 1.21.1-neoforge il giocatore finto non riceve pacchetti: si legge `lastSentView` del menu, non la rete.
- Niente condizioni di versione nei test: `tools/check_sources.sh` (regola 6) le vuole solo in `compat/impl/`, `platform/` e `compat/Ids.java`. Il colore di una tinta letto dal gioco ha metodi diversi nelle due versioni: passa dalla facciata.
- La classe nuova si registra in `RedstoneExoframes.init()` (`Compat.gameTests().register`), e ogni test ha la sua riga `add(tests, "nome", …)`, che `run_gametests.sh:23` conta.
- Struttura 8x8x8, al più 100 tick. Config sempre predefinita (`run_gametests.sh:33`): un costo diverso da 1 si prova in JUnit.
- `DyeColor` non si carica in JUnit su 1.20.1-forge ("Not bootstrapped") [dati.md, misurato]: la tavolozza si lega al gioco in mondo.
- Ogni tipo nuovo di `core/` deve comparire in almeno un JUnit (`tools/check_sources.sh`, regola 1c).
- Una riga WARN o ERROR della mod non prevista in `tools/log_allowlist.txt` fa fallire la corsa: la voce va nello stesso commit del test.

### 1.6 Che cosa si rompe da solo

| Dove | Perché | Che cosa farne |
|---|---|---|
| `T:station/StationViewCodecTest` :108, :137, :157, :182, :212, :252, :269 | byte nuovi in coda; il tetto di 650 (la vista con tinte e preset è di 865-866 byte [server.md, dati.md]) | rifare l'esadecimale a mano, non dal codice; il tetto diventa il numero esatto, sotto il kilobyte di M4:171 |
| `T:client/StationLayoutTest` :69, :141 | `RESERVED_4B` vieta ogni widget nei nove riquadri | resta solo quello dei moduli |
| `T:client/GuiMapTest` :42 | `BACKGROUND_ONLY` elenca cinque rettangoli della 4b | i cinque nomi passano fra quelli confrontati |
| `G:StationMenuGameTests.java:630` | confronta la vista intera dell'apertura | aggiungere tinte e preset, tutti vuoti |
| `m4a_shots.sh` `anteprima`, `rotazione`, `smontaggio`; `m4p2_shots.sh` `anteprima` | magenta della tavolozza fuori dal clip | §3.3 |
| lo script del server, confronto fra il file nuovo senza `heavy` e quello del 22/12 | due chiavi nuove in `station` | §4 |

`new StationView(` compare in 37 punti, 32 nei JUnit [misurato: `grep -rn`]: un costruttore di 13 argomenti che mette "nessuna tinta, nessun preset" li lascia tutti com'erano.

Nessun test di oggi pretende che un numero della vernice dia `IGNORED` [misurato: `grep -rn IGNORED G:`]: accenderli non rompe nulla, e finora nessuno avrebbe visto un pulsante che scrive per sbaglio.

### 1.7 I buchi che la 4b-2 trova aperti

1. **I nomi `color_primary` e `color_secondary` non sono scritti per esteso in nessun test**, solo in `J:compat/NbtKeys.java:35,37`, in un Javadoc e in `docs/compat.md:393,399` [misurato: `grep -rn color_primary`]. Chi li cambiasse avrebbe tutto verde e i colori dei mondi persi. Finora erano colori di debug; dalla 4b-2 sono pagati.
2. Il pagamento non ha JUnit; il suo ordine è provato due volte in mondo.
3. Sul telaio di oggi nessun test vieta un texel acceso su una zona `_p1` o `_p2`; sul pesante sì (`T:art/HeavyGeometryTest.java:470`). Una luce lì non prenderebbe la vernice.
4. "All: N" con tutti i pezzi scelti non è mai stato premuto nel client vero: lo dice la sequenza stessa (`tc:m4b_shots.sh:144`). Il passo nuovo 11 lo chiude (§3.4).
5. Nessuno strumento del repository legge un file NBT.

---

## 2. Le prove che servono [proposta]

Una colonna dice l'errore che il test prende: se un test non ne ha uno, non serve.

### 2.1 JUnit (quattro varianti)

**`DyePaletteTest`** (3, `core/station`)

| Test | Vuole | Errore che prende |
|---|---|---|
| `sixteenDyesInGameOrder` | i sedici RGB scritti come numeri nel test, indici 0-15, nomi, tutti diversi | due tinte scambiate, una cifra sbagliata |
| `everyColourFindsItsDyeAndNothingElseDoes` | `byRgb(rgb(i))` = i; vuoto per `3A6EA5`, `D9D9D9`, i due colori del Rottame, `FF00FF` e -1 | la ricerca del colore "più vicino"; il non dipinto preso per bianco |
| `indexOutsideZeroToFifteenIsRejected` | -1 e 16 lanciano | un indice preso dal numero del pulsante senza togliere 32 |

**`PaintRegionsTest`** (2)

| Test | Vuole | Errore |
|---|---|---|
| `tableOfEveryBuildSlotAndRegion` | 24 valori; falso solo per il secondario delle gambe di oggi (o anche del pesante, se così si decide) | gambe del pesante spente per sbaglio, o accese su quello di oggi |
| `ruleMatchesTheGeneratedGeometry` | per ogni corporatura, slot, regione e stato: vero se e solo se l'osso `_p1` o `_p2` ha almeno un cubo, nei **due** file `geo` | la grafica rifatta che aggiunge o toglie una zona. Cubi di oggi, somma dei quattro stati: elmo 8, torso 68, braccio 16, gamba 0; pesante 140, 104, 28, 80 [misurato, C ossa] |

Il file lo apre già `geometry(percorso, …)` di `T:art/HeavyGeometryTest.java:652`, privato: i cubi si contano da lì.

**`PaintPlanTest`** (18: la regola pura di costi e cambi)

| Test | Vuole | Errore |
|---|---|---|
| `oneRegionOfOnePieceCostsOneDye` | cambia solo quella regione di quel pezzo, costo una tinta | due regioni dipinte, conto per pezzo |
| `allPiecesPayOnlyTheRegionsThatChange` | sei pezzi, due già lime: quattro cambi, quattro tinte | paga anche chi è già uguale |
| `sameColourIsNothing` | nessun cambio, nessun costo, `NOTHING` | paga per nulla, manda un pacchetto |
| `tierColourIsFree` | da lime a `UNPAINTED`: -1 nel risultato, nessun costo, `READY` con i conti a zero | il predefinito che costa, o che scrive l'RGB del livello al posto di "non dipinto" |
| `legsSecondaryFollowsTheBuild` | oggi: gamba sola `NOTHING`, "All" 4; pesante: 1 e 6 | la regola di una corporatura usata per l'altra |
| `costScalesWithTheConfig` | 0: nessun costo e `READY`; 64 su sei pezzi: 384 | la chiave di config ignorata; una divisione o un tetto a 64 |
| `missingDyesStopEverything` | 5 su 6: `MISSING`, prima mancante lime | dipinge i primi cinque, come fa la riparazione |
| `creativeNeverMisses` | conti a zero e `free`: `READY` | la creativa bloccata |
| `emptySlotCellAndNoPiecesAreNothing` | `NOTHING` | un'eccezione su uno slot vuoto |
| `decalsAndTheOtherRegionStay` | le decalcomanie e l'altra regione uguali | l'aspetto rifatto da due colori soli: se ne accorgerebbe solo la M5 |
| `onlySlotsWithAPairAndAPieceChange` | preset: coppia senza pezzo e pezzo senza coppia non cambiano e non costano | il preset che paga un pezzo assente |
| `costsAreCountedPerDyeInPaletteOrder` | due tinte sparse su due regioni: due voci, in ordine di indice | la stessa tinta contata due volte |
| `tierColourInsideAPresetIsFree` | non entra nei costi | |
| `colourNoDyeMakesRefusesOnlyWhereItWouldChange` | `3A6EA5` in una regione che cambierebbe: `NOT_A_DYE`; già uguale: nulla; in creativa `READY` | un preset bloccato da una regione che non si tocca |
| `firstMissingFollowsThePalette` | ne mancano due: la prima nell'ordine della tavolozza | un nome a caso, diverso fra server e client |
| `bothRegionsOfAPieceChangeTogether` | un solo cambio per slot con i due colori | il secondo scritto sopra il primo |
| `emptyPresetIsNothing` | `NOTHING` | |
| `presetOfTodaysFrameOnAHeavy` | le gambe tornano al colore del livello nel secondario, gratis (se il pesante ha il secondario) | un costo o un rifiuto non spiegato |

**`ColorPresetTest`** (5): `savedFromTheMountedPiecesOnly`; `unpaintedIsKeptAsTheTierColour` (nel preset -1, non l'RGB del livello); `emptyPairIsNotAnAbsentSlot`; `copiesItsMap`; `rejectsColoursOutOfRange`. **`ColorsTest`** (2): `withChangesOneRegion`, `overKeepsTheDecals`.

**Vista e codec** (6 nuovi, 7 rifatti)

| Test | Vuole | Errore |
|---|---|---|
| `StationViewTest.paintTravelsWithTheSelectionAndTheReply` | `withSelection` e `withReply` tengono tinte, costi e preset | i conti che spariscono alla prima risposta |
| `StationViewTest.equalPaintMakesEqualViews` | due viste fatte da dati uguali sono uguali | un `int[]` nella vista: un pacchetto **a ogni tick** (`J:station/StationMenu.java:425`) |
| `StationViewTest.countsAndPresetsAreCopies` | cambiare la lista data non cambia la vista | un "salva" che la vista già aveva, e che non parte mai |
| `StationViewCodecTest.roundTripsDyesCostsAndPresets` | sedici conti, due costi, tre preset pieni | un ordine diverso fra chi scrive e chi legge |
| `StationViewCodecTest.threeKindsOfAbsence` | preset assente, slot assente e colore assente restano diversi | uno slot non salvato che al client pare "colore del livello" |
| `StationViewCodecTest.presetsReadOnlyTravels` | il segno passa, e le altre bandierine restano | il bit sbagliato, che accende il lucchetto |
| `largestViewStaysWithinItsBudget` e i due esadecimali | il numero esatto (865 o 866 byte secondo la forma) sotto 1024; i byte di oggi più quelli nuovi in coda, **scritti a mano** | un esadecimale copiato dall'uscita del codec non prova nulla |

**Schermata** (`StationLayoutTest`, 10 nuovi)

| Test | Vuole | Errore |
|---|---|---|
| `dyesAreFoundUnderThePointer` | sedici riquadri, e nulla negli spazi fra loro | righe e colonne scambiate |
| `presetRowsAreFoundUnderThePointer` | tre righe, "applica" e "salva" | "salva" al posto di "applica": cancella un preset |
| `paintClicksFollowTheTable` | 32+i, 64+i, 48, 80, 96+k, 100+k | la regione sbagliata |
| `offPaintWidgetsSendNothing` | cella, slot vuoto, "All" senza pezzi, gamba di oggi, preset vuoto, sola lettura: nessun numero | un clic che il server rifiuta in silenzio |
| `dyeIsLitWhenTheCountCoversTheWholeClick` | 5 su 6 spento, 6 acceso; creativa e costo 0 accesi | la tinta accesa che poi risponde "You need" |
| `trialColoursKeepBuildAndLights` | la vista in prova di un pesante con la cella vuota resta pesante e spenta | `new SuitView(pezzi)`, che è il telaio di oggi acceso (P:994): nessun test di oggi lo vedrebbe |
| `trialColoursTouchOnlyWhatThePlanChanges` | solo la regione scelta dei pezzi scelti | tutta la tuta dipinta |
| `trialOfAPresetSkipsAbsentPieces` | i pezzi che mancano non compaiono | un fantasma dipinto |
| `costLinesFitTheirRow` | ogni testo, con il nome più lungo e i conti massimi, in 126 pixel | il testo tagliato |
| `noDyeIsMagentaForTheChecks` | i sedici colori con la regola nuova del magenta | la tavolozza che rompe `m4a` e `m4p2` |

Si allargano `screenPointsAtNineSixtyByFiveFortyMatchTheSequence` (:177, con i punti di §3.2), `table()`, `RESERVED_4B` (solo i moduli) e `GuiMapTest` (elenco "solo sfondo" vuoto).

**Config** (5 nuovi)

| Test | Vuole | Errore |
|---|---|---|
| `ExoframesConfigTest.dyesPerRegionStayBetweenZeroAndSixtyFour` | **per ciascuna** chiave: 0 resta 0, 64 resta 64, -1 e 65 tornano a 1 con il testo esatto | una chiave dimenticata in `validate`: varrebbe sempre 1, in silenzio |
| `ExoframesConfigTest.aWrongKeyLeavesTheOther` | la chiave buona resta | |
| `ConfigFileTest.fileWrittenByPart4b1TakesTheNewKeysSilently` | tre chiavi con valori non predefiniti: restano, le nuove a 1, nessuna riga | il file del proprietario rifatto |
| `ConfigFileTest.fileWrittenByPart4pTakesTheNewKeysSilently` | lo stesso con `heavy` | |
| `ConfigFileTest.halfADyeRefusesTheWholeFile` | `0.5` in una delle due: tutto ai predefiniti, una riga | fissa ciò che il README deve dire |

Si allargano :151, :171 (il controllo di :180 anche sui due nomi nuovi) e :210.

**Il dato dei preset** (`PresetSavedDataTest`, 13; modelli `T:compat/impl/FrameStateSavedDataTest.java` e `RegistryFileTest.java`)

| Test | Vuole | Errore |
|---|---|---|
| `roundTripKeepsEveryPreset` | due giocatori, tre preset | |
| `literalTagIsReadAndWrittenBackTheSame` | un tag con **tutte le chiavi scritte per esteso** | una costante cambiata cancella i preset con ogni altro test verde |
| `emptySlotIsNotAnAbsentSlot` | `helmet: {}` ≠ nessun `helmet` ≠ nessun `p1` | lo slot non salvato che riporta il pezzo al colore del livello |
| `entryWithoutAnUuidIsWrittenBackVerbatim` | la voce resta identica | dati di un altro persi al primo salvataggio |
| `newerSchemaIsReadOnly`, `nonNumericSchemaIsReadOnly` | sola lettura, mai riscritto | un jar vecchio che rovina il file di uno nuovo |
| `readOnlyRefusesToSave`, `everySaveMarksTheDataToBeSaved`, `emptyWorldIsWritable`, `coloursAreMaskedTo24Bits` | come il registro | un preset salvato che non arriva mai sul disco |
| `damagedFileFallsBackToThePreviousCopy`, `bothDamagedFollowsTheDecision`, `failedWriteLeavesTheDataDirty` | come `RegistryFileTest` :143, :177, :110 | un arresto a metà che cancella i preset di tutti |

**I colori dei mondi** (3): `FrameStateCodecTest.paintedRecordWithLiteralKeys` e `PieceTagsTest.literalColourKeys`, con `color_primary` e `color_secondary` scritti nel test (buco 1 di §1.7); `GlowMaskTest.noLitTexelOnPaintedZonesOfTodaysFrame` (buco 3; oggi è vero: 0 texel [colori.md, misurato]).

### 2.2 In mondo: `PaintGameTests` (20)

Scena comune: `Bench`, telaio con sei pezzi, A in sopravvivenza, lime (5) e blu (11). Ogni test conta le tinte rimaste.

| Test | Passi e attese | Errore che prende |
|---|---|---|
| `gameDyesMatchThePalette` | per i sedici: `minecraft:<nome>_dye` è una `DyeItem` con quell'indice, quel nome, e il colore del gioco uguale a `DyePalette` | la tabella copiata male; i `float` di 1.20.1 troncati invece che arrotondati |
| `oneDyePaintsOneRegionOfOnePiece` | torso scelto, pulsante 37: `DONE`; nel registro solo il primario del torso; il riassunto dell'entità uguale **nello stesso tick**; un suono; una lime in meno | il telaio nel mondo che non cambia, la tinta non presa |
| `secondaryPaintsOnlyTheSecondary` | pulsante 75 | regioni scambiate |
| `allPiecesPayOnlyTheRegionsThatChange` | "All", due pezzi già lime: 4 prese | |
| `allIsAllOrNothing` | "All", 5 lime: `REFUSED`, `missing`, nulla cambia, 5 restano, nessun suono | il ciclo che dipinge e poi si ferma |
| `sameColourCostsNothing` | `REFUSED` muto, conto uguale | |
| `tierColourIsFree` | pulsante 48 senza tinte: `DONE`, `UNPAINTED` nel registro | |
| `legsSecondaryFollowsTheBuild` | gamba di oggi `REFUSED`; "All" 4 oggi, 6 sul pesante | |
| `dyesArePaidHotbarInventoryOffhandNeverCursor` | tre pezzi montati, una tinta per posto, una pila sul cursore: tre prese, cursore intatto; con le tinte solo sul cursore `missing` | la pila sul cursore pagata, la seconda mano saltata |
| `creativePaintsForFree` | con `instabuild` il conto non cala; lo stesso giocatore in sopravvivenza paga | il controllo fatto con `isCreative()`, sempre vero nei test (§1.5) |
| `pieceRemovedByAnotherIsNotPainted` | A sceglie l'elmo, B lo smonta, A dipinge: `REFUSED`, nessun altro pezzo dipinto (M4 §5.6) | la scelta che scivola sul pezzo dopo |
| `refusedWriteTakesNoDyes` | registro che rifiuta: `FAILED`, conto intatto | tinte prese prima di scrivere |
| `twoMenusPaintingOneFramePayOnce` | stesso tick, stessa tinta: A paga, B `REFUSED` e tiene le sue | |
| `paintingTakesTheWriteTurn` | due colori nello stesso tick: il secondo `THROTTLED`, il tick dopo `DONE` | un client che dipinge mille volte al secondo |
| `decalsSurvivePainting` | una decalcomania messa nei dati resta | |
| `brokenPieceIsPainted` | durata 0: `DONE`, resta 0 | |
| `paintedPieceKeepsItsColoursOffTheFrame` | smontato, l'oggetto porta i due colori; montato sul pesante li tiene | |
| `paintedFrameKeepsItsColoursWhenWorn` | A entra ed esce: gli stessi colori | |
| `viewCarriesDyesAndCosts` | contate barra, inventario e seconda mano, non il cursore; costi 1 e 1; **cinque tick fermi, `viewsSent` non cresce** | il conto che dice sì e il server no; un pacchetto per tick |
| `anotherPlayersPaintReachesTheView` | B dipinge: la vista di A cambia entro un tick | |

Il permesso non ha un test suo: `press` lo controlla prima di smistare, e lo prova `actionsRecheckTheRecordAndThePermission` (`G:StationActionGameTests.java:477`).

### 2.3 In mondo: `PresetGameTests` (14)

| Test | Passi e attese | Errore che prende |
|---|---|---|
| `savingIsFreeAndTravelsInTheView` | pulsante 100: `DONE`, conto uguale, suono suo; nella vista la riga 1 con i colori, 2 e 3 vuote; il telaio non cambia | |
| `savingReplacesTheOldPreset` | slot che non ci sono più spariscono dal preset | vecchio e nuovo mescolati |
| `applyingPaysEachDyeOnce` | lime e blu su un telaio al colore del livello: 6 e 4, un suono, un tick | dieci scritture |
| `applyingIsAllOrNothing` | manca una blu: `REFUSED`, nessuna lime presa, nominata la prima che manca | |
| `slotsWithoutAPairOrAPieceStay` | come la regola pura, ma sul registro | |
| `tierColoursInAPresetAreFree` | | |
| `colourNoDyeMakesRefusesThePreset` | telaio dipinto `3A6EA5` con il comando, salvato, applicato a un altro: `not_a_dye`; in creativa `DONE` | |
| `emptyPresetDoesNothing`, `bareFrameDoesNotSave` | `REFUSED` muti; il preset di prima resta | un clic che lo cancella |
| `presetsBelongToThePlayer` | B non li vede; A li ritrova riaprendo e su un altro telaio | |
| `refusedWriteKeepsDyes` | applicare con il registro che rifiuta: `FAILED`, conto intatto | |
| `presetsAreReadBack` | salva, fa salvare il gioco, **riapre un secondo archivio sulla stessa cartella**: gli stessi; un altro giocatore nessuno | il dato che non arriva sul disco |
| `newerPresetSchemaIsReadOnly` | cartella temporanea, `schema` 2: salvare rifiutato, segno nella vista, file identico | |
| `damagedPresetFileFollowsTheDecision` | cartella temporanea, file rovinato: le righe esatte del log e l'esito scelto (dati.md, scelta 3) | un'eccezione che ferma l'apertura della stazione |

I giocatori finti hanno un UUID a caso (`J:compat/impl/GameTestsImpl.java:138`): i preset di un test non toccano quelli di un altro. I due test sui file lavorano **solo** su una cartella temporanea, mai sul dato vivo del server, come quelli del registro.

### 2.4 Righe di log da ammettere

In `tools/log_allowlist.txt`, stesso commit, sul modello delle righe di `TESTREG` (:24):
- `= TESTPRE [\S ]*exoframes-preset-test[0-9]+[/\\]redstone_exoframes_presets\.dat`;
- la riga del gioco per un file illeggibile (`Error loading saved data: redstone_exoframes_presets`);
- le righe della mod per file rovinato, copia usata e `schema` più nuovo, con il conteggio `=N`.

Con ambito `gametest`. Con ambito `client` solo se un file rovinato si prova anche su un server vero (§3.6).

### 2.5 Aiuti da aggiungere

- `GameTestKit`: un conto che comprende la seconda mano; `assertColours(frame, slot, primario, secondario)` su registro ed entità insieme; il numero del pulsante da regione e tinta; gli undici aiuti privati di `RepairGameTests`.
- Facciata `J:compat/GameTests.java`: il colore del gioco di una `DyeColor` (metodi diversi nelle due versioni); per i preset i gemelli di `saveRegistry`, `registryFolder`, `registryContents`, `readRegistry`. Senza questi, `presetsAreReadBack` non si può scrivere.
- `StationView`: il costruttore di oggi che mette "nessuna tinta, nessun preset".

### 2.6 Conti

JUnit 516 + 67 = circa 583; in mondo 318 + 34 = 352 [calcolato]. I conti li fissa il piano; `run_gametests.sh` li legge dalle righe `add(tests,`. L'elenco copre ogni voce che M4:429 chiede ai test in mondo della 4b per vernice e preset [letto].

---

## 3. Le sequenze del client

### 3.1 `m4b_shots.sh` oggi (459 righe)

Un'esecuzione, 89 passi, nove scatti, nove controlli. Secondi per passo misurati sul log di una corsa su 1.21.1-neoforge [C tempi_m4b].

| # | Che cosa fa (righe) | Scatti | s |
|---|---|---|---|
| 1 | attesa (:299) | | 12 |
| 2 | rame e ferro dati, `recipe take`, tolti: spariscono gli avvisi delle ricette (:302-304) | | 15 |
| 3 | stazione posata con l'oggetto, fronte a nord (:306-310) | | 3 |
| 4 | tuta rotta indossata, lasciata sopra la stazione con V (:312-314) | | 7 |
| 5 | **sopravvivenza**, un lingotto nella seconda mano, schermata aperta (:316-318) | `rotto` | 14 |
| 6 | "Repair" (:320-321) | `riparato` | 3 |
| 7 | tre lingotti nella barra, "All: 3" (:323-325) | `tutto` | 7 |
| 8 | Escape (:328-331) | `chiusa` | 4 |
| 9 | creativa, il kit sul telaio (:333-335) | `kit-prima`, `kit-telaio`, `kit-telaio-dopo` | 18 |
| 10 | il kit nella tuta, sopravvivenza (:338-345) | `tuta-prima`, `tuta-kit` | 17 |
| 11 | via dalla stazione, tuta addosso, per i tre scatti finali (:347) | | 0 |

| Controllo | Misura | Soglia (misurato) |
|---|---|---|
| `ripara` | giallo `FFFF55` nella barra della durata `252x10+326+126` | 240 (496) |
| `materiale` | chiari, bianco del numero, differenza nel riquadro del materiale `36x36+326+142` | 430 (864), 20 (48), 630 (1276) |
| `seconda-mano` | differenza nel posto della seconda mano `44x38+240+502` | 460 (927) |
| `chiusura` | bianco nello stesso posto, a schermata chiusa | 20 (52) |
| `tutto` | verde `55FF55` nella barra | 1000 (2016) |
| `icona` | magenta di `kit-prima`, scatto intero | 0 |
| `kit-telaio` | differenza in `960x406+0+0` | 62600 (125208) |
| `kit-messaggio` | differenza in `128x24+416+392` | 360 (732) |
| `kit-tuta` | sagoma dell'HUD, e nulla fuori dalle parti attese | 1470 (2940) |

Tempo: 193-236 s, di cui 166-206 di `client_shot.sh` (CL:385) [letto]. Oltre alle attese scritte un passo costa in media 0,08 s, al più 0,20 [misurato su 54 corse, C tempi_tutti].

**Alla fine del passo 10 la scena è quella che serve**: giocatore in sopravvivenza, stazione posata, telaio sopra con l'elmo intero, il torso a 45 punti e gli altri quattro pezzi rotti.

### 3.2 I punti dei widget nuovi [calcolato da `tools/art/gui_layout.py`: punto (x, y) della schermata → (2(82+x), 2(19+y)) nello scatto]

| Widget | Riquadro nello scatto | Centro |
|---|---|---|
| Primary / Secondary | `124x24+326+184` / `124x24+454+184` | 388,196 / 516,196 |
| tinta i | `24x20` a (326+28·(i mod 8), 214+24·(i div 8)) | (338+28·(i mod 8), 224+24·(i div 8)) |
| magenta (2), lime (5), viola (10), blu (11) | | 394,224 · **478,224** · 394,248 · **422,248** |
| predefinito | `28x44+550+214` | 564,236 |
| vaschetta con il predefinito | `256x48+324+212` | |
| colori del preset k = 0, 1, 2 | `144x16+534+(346+36k)`; casella n `10x16` a x 534+12n: elmo primario, elmo secondario, torso primario… | |
| applica / salva del preset k | `36x32` | 704,(354+36k) / 748,(354+36k) |
| riga dei costi | `260x38+518+448` | |

### 3.3 Il magenta della tavolozza

La regola di `arm_measure.sh:137` chiama magenta ogni pixel con il verde sotto 0,45 volte il rosso e il blu. Due tinte del gioco ci cadono: Magenta `C74EBD` (rapporti 0,39 e 0,41) e Purple `8932B8` (0,37 e 0,27) [calcolato].

| Scatto vero con la tavolozza incollata [misurato, C tavolozza_finta e C arm_measure_030] | Regola di oggi: ritaglio / schermata | Con 0,30 |
|---|---|---|
| `stazione-aperta`, tavolozza accesa | 18582 / 19142 | 18582 / 18582 |
| `stazione-aperta`, velata | 18582 / 18902 | 18582 / 18582 |
| `anteprima-0` del pesante, accesa | 14146 / 14706 | 14146 / 14146 |
| `anteprima-0` del pesante, velata | 14146 / 14466 | 14146 / 14146 |

Cadono `anteprima` (:371-378), `rotazione` (:380-390) e `smontaggio` (:400-409) di `m4a`, `anteprima` (:345-349) di `m4p2`: vogliono schermata = ritaglio.

| Strada | Che cosa si tocca | Pro | Contro |
|---|---|---|---|
| **A, consigliata: soglia a 0,30** | una costante in cinque copie: `arm_measure.sh:137` (e :51-54, CL:334), `tools/art/gui.py:58-61`, `T:client/SpriteSheet.java:151-157`, `T:client/StationLayoutTest.java:869-875`, `T:client/HudModelTest.java:238-244` (le ultime due possono chiamare la prima) | nessuno dei quattro controlli cambia; copre anche magenta e viola nelle strisce dei preset; restano vere le frasi "nessun colore della schermata è magenta" (`J:client/StationLayout.java:38-40`, `m4a_shots.sh:111-114`) | nessuno vedrebbe più una tavolozza assente o velata in creativa: serve una misura in più in `m4a` |
| B: schermata = ritaglio + vaschetta (schermata.md §6) | quattro controlli in due script | prova anche che la tavolozza è accesa | non copre le strisce dei preset; ogni sequenza nuova deve ricordarsene |

**La strada A è già provata, senza client** [misurato, C giro030, giro030d e confronta030]: con 0,30 nella regola, i controlli di `m3d`, `m4a`, `m4b`, `m4d`, `m4p1` e `m4p2` rifatti sugli scatti archiviati delle ultime corse vere, quattro varianti: 272 controlli, nessun KO. Tutti i conti del magenta sono uguali tranne uno: `terza-persona` di `m3d` perde 219-221 pixel su circa 23500, la tuta vista attraverso la barra degli oggetti (`561B3D`), e il suo controllo guarda solo la larghezza del riquadro. La tuta delle prove è `FF00FF`, con il verde a zero: dove nulla la copre 0,30 non le toglie un pixel. La misura in più di `m4a`: `colore stazione-aperta 80C71F` in `24x20+466+214`, 240 attesi, soglia 120, 2 s.

### 3.4 Il tratto nuovo di `m4b_shots.sh` [proposta; secondi calcolati, C passi_4b2]

**La tinta: lime.** `80C71F` e i suoi colori dipinti danno 0 pixel in `rotto`, `tutto`, `stazione-aperta`, `kit-telaio`, `kit-telaio-dopo` e `front` di oggi [misurato]; non entra in `magenta`, `luci`, `braci`. Rosso e magenta sì. La lime sblocca cinque ricette [misurato nei jar] (**corretto nella verifica**, era «sei»: `dye_lime_bed`, `dye_lime_carpet`, `dye_lime_wool`, `lime_candle`, `lime_stained_glass_pane_from_glass_pane`; le stesse su 1.20.1 e 1.21.1, e i due loader non ne aggiungono), quindi si dà e si toglie una volta al passo 2, come il rame.

| # | Scena | Scatto | s |
|---|---|---|---|
| 2 bis | una lime data e tolta, dentro l'attesa che c'è già | | 0,2 |
| 11 | via la tuta e la seconda mano; 19 lingotti nella barra; stazione aperta; "All" (276,260), poi "All: 19" (519,160): telaio intero, lingotti finiti | | 7,0 |
| 12 | 6 lime nella barra, puntatore fuori | `tinta-prima` | 1,4 |
| 13 | puntatore sulla lime, nessun clic; il server ha ancora 6 lime | `tinta-prova` | 1,4 |
| 14 | puntatore via; poi Secondary e puntatore sulla lime; poi di nuovo Primary | `tinta-via`, `prova-secondario` | 2,6 |
| 15 | clic sulla lime; il server ne ha 0; puntatore via | `dipinto` | 2,5 |
| 16 | "salva" 1 | `preset-salvato` | 1,3 |
| 17 | predefinito, con **zero** tinte | `colore-livello` | 1,3 |
| 18 | altre 6 lime; puntatore su "applica" 1; ancora 6 | `preset-prova` | 3,6 |
| 19 | clic; 0 lime; puntatore via | `preset-applicato` | 2,5 |
| 20 | Escape; di fronte al telaio, a sei blocchi | `dipinto-nel-mondo` | 2,5 |
| 21 | clic a mano vuota: entra nel telaio dipinto; il server non trova più l'entità | (i tre finali: la tuta dipinta addosso) | 3,4 |
| 22 | il passo 11 di oggi | | 0 |

**29,8 s su 70 passi, 38,2 con il passo più lento.** I comandi, con gli aiuti della sequenza (`$u`, `$NEUTRAL`, l'obiettivo `exo_m4b` del passo 10):

```bash
LIME_SIX="item replace entity $u hotbar.3 with minecraft:lime_dye 6"
LIME_THERE="execute if data entity $u Inventory[{Slot:3b,id:\"minecraft:lime_dye\"}]"
LIME_COUNT="execute store result score #tinte exo_m4b run clear $u minecraft:lime_dye 0"
LIME_STILL="execute if score #tinte exo_m4b matches 6"
LIME_GONE="execute unless data entity $u Inventory[{Slot:3b}]"
    # 11
    "execute as $u run exoframe debug wear off" "item replace entity $u weapon.offhand with minecraft:air"
    "tp $u 0.5 -60 0.5 0 60" "item replace entity $u hotbar.1 with minecraft:iron_ingot 19"
    "execute if data entity $u Inventory[{Slot:1b,id:\"minecraft:iron_ingot\"}]" "@attendi 2" "@click destro"
    "@attendi 2" "@clic 276 260" "@attendi 1" "@clic 519 160" "@attendi 1"
    "execute unless data entity $u Inventory[{Slot:1b}]"
    # 12, 13
    "$LIME_SIX" "$LIME_THERE" "$NEUTRAL" "@attendi 1" "@scatto tinta-prima"
    "@punta 478 224" "@attendi 1" "@scatto tinta-prova" "$LIME_COUNT" "$LIME_STILL"
    # 14, 15
    "$NEUTRAL" "@attendi 1" "@scatto tinta-via"
    "@clic 516 196" "@punta 478 224" "@attendi 1" "@scatto prova-secondario" "@clic 388 196"
    "@clic 478 224" "@attendi 1" "$LIME_GONE" "$NEUTRAL" "@attendi 1" "@scatto dipinto"
    # 16, 17
    "@clic 748 354" "$NEUTRAL" "@attendi 1" "@scatto preset-salvato"
    "@clic 564 236" "$NEUTRAL" "@attendi 1" "@scatto colore-livello"
    # 18, 19
    "$LIME_SIX" "$LIME_THERE" "@attendi 2" "@punta 704 354" "@attendi 1" "@scatto preset-prova"
    "$LIME_COUNT" "$LIME_STILL"
    "@clic 704 354" "@attendi 1" "$LIME_GONE" "$NEUTRAL" "@attendi 1" "@scatto preset-applicato"
    # 20, 21
    "@tieni Escape 0.2" "tp $u 0.5 -60 7.5 180 0" "@attendi 2" "@scatto dipinto-nel-mondo"
    "tp $u 0.5 -60 0.5 0 -40" "@attendi 1" "@click destro" "@attendi 2"
    "execute unless entity @e[type=redstone_exoframes:exoframe,x=0.5,y=-59,z=1.5,distance=..0.2]"
```

Perché così:
- **I 19 lingotti**: il torso da 45 punti ne chiede 3, i quattro pezzi rotti 4 ciascuno. I sei pezzi tornano interi, e il passo prova anche "All: N" con tutti i pezzi, mai premuto finora nel client.
- **Nessuna attesa per una risposta**: una riparazione riuscita non scrive nulla nella riga dei costi (`DONE` senza risposta, `J:station/StationActions.java:157, 197`) [letto]. Se il design ne desse una a chi dipinge o salva, prima di uno scatto della riga servirebbero 3 s: una risposta dura 60 tick (`T:client/StationLayoutTest.java:543`).
- **`hotbar.1` e `hotbar.3`, non la casella scelta**: il gioco scrive il nome dell'oggetto sopra la barra solo per la casella scelta (`Gui.tick`, `getSelected`) [bytecode]. Il passo 7 di oggi, che usa la casella scelta, aspetta 3 s per questo.
- **Da z 7,5 con lo sguardo a nord**: il telaio lasciato da chi lo indossava prende la sua direzione (`J:frame/FrameEntry.java:341`), qui 0, cioè verso sud (nel `tp` del passo 4 il 15 è l'inclinazione). Dal punto dei passi 5 e 9 se ne vede la schiena.

### 3.5 I controlli nuovi (dieci: da nove a diciannove) [proposta]

Regola di casa: la soglia è metà della misura su 1.21.1-neoforge, e ogni controllo rifiuta uno scatto sbagliato ma plausibile. Le misure qui sotto sono calcolate, le fissa la prima corsa. "Falso" = lo scatto da mettere al posto di quello vero, in una copia della cartella, con `M4B_SOLO_CONTROLLI=1`: deve cadere quel controllo. Costa solo le misure.

Se sulla tavolozza resta un suggerimento, copre la parte bassa del clip: si misura allora il clip alto `184x118+596+74` (numeri fra parentesi).

| Controllo | Misura | Atteso | Falso | s |
|---|---|---|---|---|
| `tavolozza` | `colore 80C71F` in `24x20+466+214` | 240 in `tinta-prima` (soglia 120), 0 in `colore-livello`: accesa con le tinte, velata senza. [Corretto dopo le corse vere: in `dipinto` la tinta resta accesa, 240, perché le regioni scelte ce l'hanno già (design §21.4, punto 2)] | `tinta-prima` ← `colore-livello` | 4,1 |
| `prova-colore` | differenza `tinta-prova` / `tinta-prima` nel clip; `colore 538214` nel clip; `tinta-via` / `tinta-prima` nella schermata | 14689 (8751), metà; 6044-6143 (3560), metà; **0** | `tinta-prova` ← `tinta-prima` | 2,5 |
| `regioni` | differenza `prova-secondario` / `tinta-prima` nel clip | 3903 (1839): almeno metà, e **meno di metà del primario** | `prova-secondario` ← `tinta-prova` | 0,2 |
| `costo` | differenza `tinta-prova` / `tinta-prima` nella riga dei costi | almeno la soglia, alta almeno 30: due righe | `tinta-prova` ← `tinta-via` | 0,2 |
| `vernice` | differenza `dipinto` / `tinta-prova` nel clip | **0**: ciò che si vede prima di pagare è ciò che si compra | `dipinto` ← `tinta-via` | 0,2 |
| `predefinito` | differenza `colore-livello` / `tinta-prima` nel clip | **0**, con zero tinte: è gratis | `colore-livello` ← `dipinto` | 0,2 |
| `preset-salva` | `colore 80C71F` in `144x88+534+346` | 960 in `130x16+534+346` (sei caselle primarie, riga 1), 0 in `dipinto` | `preset-salvato` ← `dipinto` | 4,1 |
| `preset-prova` | differenza `preset-prova` / `dipinto` nel clip | **0** | `preset-prova` ← `colore-livello` | 0,2 |
| `preset-applica` | differenza `preset-applicato` / `dipinto` nel clip | **0** | `preset-applicato` ← `colore-livello` | 0,2 |
| `mondo` | `colore 497211` in `960x406+0+0` di `dipinto-nel-mondo` | metà di 7341 (**corretto nella verifica**, era 6800-7900: §10), e 0 in `kit-telaio-dopo` | `dipinto-nel-mondo` ← `kit-telaio-dopo` | 4,1 |

I conti delle tinte li fa il server, con `clear … 0` e uno `scoreboard`, come oggi per la farina d'ossa (:291-295): un passo che non torna ferma la corsa. Prendono il puntatore che paga (passi 13 e 18), il clic che non paga (15 e 19) e il predefinito a pagamento (17).

`0` è un'attesa sicura: l'anteprima resta uguale al pixel fra scatti diversi; lo prova già `montaggio` di `m4a`, che vuole 0 nel ritaglio dopo aver smontato e rimontato l'elmo (:411-419), sulle quattro varianti [letto].

**Totale**: misure al più 20 s; `m4b_shots.sh` da 193-236 s a **circa 243-295** [calcolato]. Diciannove scatti. Una seconda esecuzione, o uno script suo, costerebbe 70-90 s in più prima del primo passo utile.

### 3.6 I preset dopo un riavvio

`client_shot.sh:394` cancella il mondo a ogni esecuzione; il mondo resta sul disco a corsa finita. Il server di `client_shot.sh` è il server dedicato della variante (`runServer`).

| Strada | Che cosa prova | Costo |
|---|---|---|
| **(d) consigliata: un file preparato e il file finale** | la **lettura** da disco su un server dedicato: un file con il preset 3 blu si vede in `rotto` (`colore 3C44AA` = 960 in `144x16+534+418`). La **scrittura**: a fine corsa, dopo `save-all flush` (:788), il file ha il preset 1 lime e il 3 intatto | un'opzione di `client_shot.sh`, gemella di `EXO_SHOT_CLIENT_PREFS` (:353-358), che copia il file in `world/data/` dopo :394 e a fine corsa lo riporta fra gli scatti; un piccolo lettore NBT in Python. **0 s di gioco, circa 2 di misure** |
| (a) il dato letto all'avvio del server, non alla prima stazione | anche file più nuovo o rovinato su un server dedicato, senza client | cambia il codice per la prova; 25-70 s per variante; righe `client` nell'elenco del log |
| (b) una seconda esecuzione sul mondo tenuto | il riavvio vero | 70-90 s per variante, e un'opzione che non cancella il mondo |
| (c) solo il secondario in mondo (`presetsAreReadBack`) e la checklist | il formato, non il server dedicato | 0 |

Consiglio **(d) più (c)**. Per il file: `schema` 1, `DataVersion` 3465 su 1.20.1 e 3955 su 1.21.1, chiave = UUID fuori linea del nome del giocatore della prova (MD5 di `OfflinePlayer:<nome>`, versione 3). Una cartella del mondo con la sola `data/` e senza `level.dat` per il gioco è un mondo nuovo [bytecode, quattro jar]: il file resta. Lo conferma la prima corsa.

### 3.7 Che cosa cambia negli script, voce per voce

| Script | Voce | Riga | Con la 4b-2 |
|---|---|---|---|
| `m4a` | `anteprima` | :371-378 | con 0,30 resta com'è, più la misura lime |
| | `rotazione`, `smontaggio` | :380-390, :400-409 | con 0,30 restano |
| | `scelta`, `montaggio`, `lucchetto`, `vista`, `rinforzato`, `risposta` | :392-398, :411-457 | nessun cambio: guardano rettangoli senza widget nuovi, o differenze con la tavolozza uguale nei due scatti |
| | soglie `MAGENTA_MIN`, `ROT_MIN`, `SEL_MIN`, `PLACE_MIN`, `HELMET_MIN`, `LOCK_MIN`, `SHIELD_MIN`, `REPLY_MIN`, `REPLY_HEIGHT_MIN` | :236-269 | nessuna |
| | rettangoli `SCREEN`, `CLIP`, `PANELS`, `HELMET`, `HOTBAR_SLOT1`, `LOCK`, `SHIELD`, `COST` | :272-279 | nessuno; uno nuovo per la lime |
| | punti cliccati | | nessuno cade su un widget nuovo |
| | testi in testa | :44, :111-114, :170 | l'etichetta di "All"; la tavolozza accesa in creativa |
| | scatti da rifare | | `stazione-aperta`, `scelta-torso`, `smontato`, `rinforzato`, `risposta`, `risposta-lucchetto` |
| `m4p2` | `anteprima` | :345-368, :90 | con 0,30 resta |
| | `icona`, `luci-*`, `bordi`, `scelta` | :325, :339, :370-386, :389-394 | nessun cambio |
| | sette soglie (`ICON_MIN` 450, `ICON_DIFF_MIN` 380, `CELL_MIN` 290, `PREVIEW_MIN` 4000, `ROT_MIN` 6000, `SEL_MIN` 480, `ROW_TOL` 2) e otto rettangoli | :163-198 | nessuna e nessuno |
| | **`prova-pesante`**, nuovo | dopo :260 | sotto |
| | scatti da rifare | | `anteprima-0`, `anteprima-90` |
| `m4b` | i nove controlli, le dieci soglie, i quindici rettangoli | :198-285 | **nessuno cambia** |
| | testi: titolo "parte 4b-1", che cosa si vede in `rotto` / `riparato` / `tutto` (tavolozza velata, tre righe di preset), l'etichetta di "All: N", "Non prova", nome della checklist, durata, "nove controlli", "nove gli scatti" | :2, :4, :33, :40, :47, :108, :144, :148, :150, :155, :158, :322 | da riscrivere |
| | passi 2 bis e 11-22, dieci controlli, rettangoli e soglie loro | | nuovi |
| | scatti da rifare | | `rotto`, `riparato`, `tutto` |
| `arm_measure.sh` | la regola del magenta e il suo commento | :137, :51-54 | 0,30 |
| `client_shot.sh` | l'opzione del file dei preset | :353, :394, :788 | nuova |
| le altre dieci | non aprono la stazione [misurato: `grep -c redstone_exoframes:station`] | | nulla; `m3d`, `m4d` e `m4p1` contano il magenta, e con 0,30 passano (§3.3) |

**`prova-pesante`** [proposta]: con il torso scelto, "All" (276,260), puntatore sulla lime (478,224), scatto, puntatore via: 1,4 s. Controllo: nel clip almeno metà di 9154 pixel diversi da `anteprima-0`, tutti dentro `PREVIEW_RECT` `147x217+614+77`; `colore 619717` almeno metà di 2506-2582. **Rifiuta** l'anteprima in prova che perde la corporatura: il telaio di oggi al suo posto cambierebbe 27643 pixel in `168x223+603+71`, fuori dal riquadro [calcolato, C pesante_prova]. 2,3 s di misure. Gli scatti dopo si confrontano solo nel clip, quindi la scelta cambiata non li tocca.

### 3.8 Gli scatti di riferimento (in repository solo `1.20.1-forge` e `1.21.1-neoforge`)

| Cartella | Da rifare | File |
|---|---|---|
| `tg:m4a-screenshot/` | `stazione-aperta`, `scelta-torso`, `smontato`, `rinforzato`, `stazione-colori-suoi` (viene da una corsa a parte, 80-90 s) | 10 |
| `tg:m4b-screenshot/` | `risposta`, `risposta-lucchetto` (li fa `m4a`), `rotto`, `riparato`, `tutto` | 10 |
| `tg:m4p2-screenshot/` | `anteprima-0`, `anteprima-90` | 4 |

Totale 24. Da aggiungere: `tinta-prova`, `dipinto`, `preset-salvato`, `dipinto-nel-mondo`. Non cambiano `kit-telaio`, `tuta-kit`, `icona-pesante`, `pesante-sulla-stazione`, gli scatti delle luci; `m4a1-screenshot/` è storia. In creativa la tavolozza è accesa, in `rotto`, `riparato` e `tutto` è tutta velata. I file entrano senza metadati, con il comando di `docs/memoria/come-si-fa.md:154` [letto].

L'etichetta nuova di uno dei due "All" si vede in tutti e 24; la riga dei costi e il numero davanti al nome solo in `tinta-prova`. **Vanno decisi prima**, o gli scatti si rifanno due volte.

### 3.9 Che cosa le sequenze non provano

| Cosa | Chi la prova |
|---|---|
| tinte che mancano, ordine del pagamento, colore che nessuna tinta fa, due giocatori, "All" con pezzi già uguali | test in mondo |
| gamba del pesante con il secondario | JUnit, in mondo, checklist |
| jar di produzione, suoni, altre scale, gioco in italiano, riavvio vero, secondo giocatore, mondo della parte prima | checklist |
| una tinta pagata dalla seconda mano a schermata aperta: la strada è quella del ferro, provata da `seconda-mano` e `chiusura` | checklist, un passo |

---

## 4. Il server dedicato

### 4.1 Lo script che c'è

`server.sh` (422 righe), `telai.py` (233), `config-vecchia.py` (47), `config-22-12.json` e `server-quattro.sh` (17). **Non sono nel repository né sul ramo d'archivio** [misurato: `git ls-tree` sul ramo e `git ls-files` sul clone]: la copia letta è in `<scratchpad>/registro-4p3-copia/modelli/` (i primi quattro file in `server/`), una cartella temporanea. **Corretto nella verifica**: non è l'unica. Gli stessi quattro file, uguali byte per byte, sono in `<scratchpad>/registro-4p2-copia/task-9-prove/` (l'ultimo in `server/`), che ha in più `finti/` con `prova.sh` e `server_finto.py`, le prove dello script contro un server finto: vanno salvate anche quelle. `server-quattro.sh` sta solo nella prima. Anche la seconda cartella è temporanea [misurato: md5]. `docs/memoria/come-si-fa.md:156` rimanda ancora ai comandi a mano del piano 4d.

| Avvio | Che cosa fa (righe di `server.sh`) | Che cosa vuole |
|---|---|---|
| `nuova`, solo la prima variante | nessun mondo, nessuna config (:359-380) | la config nuova, tolta la sezione `heavy`, uguale **byte per byte** a `config-22-12.json` |
| `vecchia` | mondo nuovo, parte dal file vecchio (:382-392) | il file non cambia (sha256), nessuna riga `Config file`, `check_log.py client` muto |
| `telai` | due telai scritti nel registro a server fermo, uno di oggi e uno pesante (:394-420) | nascono, si salvano, il registro è lo stesso |
| `riletti` | lo stesso mondo riaperto (:327-347, :422) | le stesse entità, il registro riscritto uguale |

Ultima corsa: quattro avvii e 34 controlli in 175 s su 1.20.1-forge, tre avvii e 28 controlli in 103-131 s sulle altre [misurato: `server.txt` del 25/12]. Usa solo `versions/<v>/run/`.

Il file "vecchio" di oggi, `config-22-12.json`, ha la sezione `station` con le tre chiavi della 4b-1 e nessuna sezione `heavy` [letto]: è già il caso "file della 4b-1".

### 4.2 Che cosa va provato per la 4b-2, e come

| Che cosa | Come, con lo script che c'è | Costo |
|---|---|---|
| **file di prima, in silenzio** | `vecchia` con il file della 4b-1; `telai` e `riletti` con quello della 4p-3 (con `heavy`, 2074 byte, senza le due chiavi nuove): `controlla` confronta il file di ogni avvio | 0 s: avvii che ci sono |
| **il file nuovo** | il confronto di oggi cade: `station` ha due chiavi in più. Catena: file nuovo meno le due chiavi = file della 4p-3, byte per byte; quello meno `heavy` = `config-22-12.json` | 0 s |
| **i colori dei telai dopo un riavvio** | `telai.py` scrive i pezzi **senza colori** (`stato()`, :136-148). Due chiavi `color_primary` e `color_secondary` (interi) su alcuni pezzi, uno solo su un altro: `comando_controlla` (:203-225) confronta già il record intero | 0 s. È l'unica prova fuori da Java, con i nomi delle chiavi scritti per esteso, che un mondo tiene i colori |
| **i preset salvati e riletti** | **non da qui**: senza giocatori il server non apre quel file, e nessun comando della console mostra un preset [dedotto: il dato si legge alla prima stazione aperta] | la strada (d) di §3.6: il server di `client_shot.sh` è lo stesso server dedicato |
| un valore fuori limite | JUnit; il testo della riga è lo stesso | — |

Con il dato dei preset letto all'avvio del server (strada (a)) lo script proverebbe anche file buono, più nuovo e rovinato, 25-70 s in più per variante. Il guadagno è piccolo: il gioco base legge così, e il file rovinato si prova in mondo sulle quattro varianti.

### 4.3 Che cosa cambia nello script

- `config-vecchia.py`: due sottrazioni invece di una; il file della 4p-3 accanto a quello del 22/12.
- `server.sh`: il testo e il confronto di `config-heavy`; il file di ogni avvio come argomento.
- `telai.py`: i colori in `stato()`, e una riga del resoconto che li nomina.
- La cartella: **`tools/server/`** [proposta], con una riga in `tools/README.md` e in `docs/memoria/come-si-fa.md:156`. I percorsi delle prove entrano già da variabili (`T9_ROOT`, `T9_PROVE`); vanno rinominate e i commenti che nominano la 4p riscritti.

---

## 5. Le checklist

### 5.1 Il file

`docs/test-in-gioco/m4b-riparare-verniciare.md`, per tutta la 4b (M4 §5.19, :432). `m4b1-riparare.md` diventa il rimando di poche righe, come `m3c1-consumare.md`: "i passi da 1 a 25 hanno lì gli stessi numeri", più quali rifare con i jar nuovi. È la regola di `come-si-fa.md:180` [letto].

| Parte di `m4b1-riparare.md` | Nella checklist nuova |
|---|---|
| intro :3-9 | nome della parte; i jar si riconoscono dalla **tavolozza**: accesa in creativa, sotto "Repair" |
| note in testa :11-17 | restano quelle sulle parole del comando e sulle righe del log; quelle "con i jar della 4p-…" entrano nel testo, perché i jar sono uno solo |
| "Cosa c'è da vedere" :19-46 | la riparazione resta; si aggiungono regioni, tavolozza, predefinito, colore in prova, costi, preset, le due chiavi; cadono :28, "attenzione a due nomi simili", e :34, il numero senza plurale |
| "Cosa non c'è ancora" :48-52 | cadono la prima voce e l'exoframe pesante; restano gli altri livelli e le animazioni |
| "Già verificato" :54-98 | conti e test di oggi, diciannove controlli |
| passi 1-4, 13, 15-22, 24 | restano |
| passi 5-12, 14, 23 | l'etichetta nuova di uno dei due "All" |
| passi 5-9 | la forma del numero davanti al materiale; con il mouse su "Repair" il costo anche nella riga, se così si decide |
| passo 12 | la riga ha anche i costi sotto il mouse; per 3 s vince la risposta (M4 §19.3) |
| passo 14 | in più i nomi delle tinte in italiano: la riga più lunga |
| passo 25, "Alla fine" | le righe del log restano; il ripristino dei file va nell'ultimo passo nuovo |
| "Cosa riportare" :208 | passi e scatti nuovi |
| domande 1, 2 e 14 :222-228 | cadono: il proprietario ha risposto il 18/12 (M4:518, :519, :531) |

27 righe nominano "All" o "All: N" [misurato: `grep -cE '"All"|"All:'`]: l'etichetta nuova le tocca tutte.

### 5.2 I passi nuovi [proposta]

Dal 26. "Cloud" = c'è già una prova automatica, il passo guarda ciò che lei non vede.

| Passo | Che cosa si fa | Cloud |
|---|---|---|
| 26-27 | config: il file della 4b-1 e quello della 4p-3, `reachBlocks` diverso dal predefinito: nessuna riga, file uguale | JUnit, server |
| 28 | in creativa tutte le tinte accese; in sopravvivenza senza tinte tutte velate | sequenza |
| 29 | i due suoni da riconoscere: `/playsound minecraft:item.dye.use master @s`, `/playsound minecraft:item.book.page_turn master @s` [bytecode: gli id sono questi sui quattro jar] | **no** |
| 30 | Primary e Secondary, su ogni pezzo e sulla cella | in parte |
| 31 | una tinta nella barra, poi nell'inventario, poi nella seconda mano: si accende; **solo sul cursore: spenta** | in mondo |
| 32 | mouse sulla tinta: la tuta in prova e il costo; via: torna; clic: paga, suona, resta | sequenza, non il suono |
| 33 | la stessa tinta un'altra volta: nulla, nessuna tinta presa | in mondo |
| 34 | predefinito, senza tinte: gratis | sequenza |
| 35 | "All" con due pezzi già di quel colore: costa quattro | in mondo |
| 36 | una tinta in meno di quelle che servono: spento, e che cosa dice | JUnit |
| 37 | gambe: Secondary spento con il suo suggerimento; sul pesante secondo la decisione | JUnit |
| 38 | creativa: gratis, le tinte restano | in mondo |
| 39 | tinta pagata **dalla seconda mano a schermata aperta**: la sua icona cala subito | per il ferro |
| 40 | un pezzo dipinto smontato e rimontato: il colore torna. L'icona nell'inventario **non** è colorata: non è un errore | in mondo |
| 41 | il telaio nel mondo, addosso, in terza persona, il braccio in prima persona | sequenza, in parte |
| 42 | un pesante dipinto a due colori | in parte |
| 43 | preset: salva, "empty", applica con il mouse sopra e con il clic, i suggerimenti | sequenza, non i suggerimenti |
| 44 | preset: manca una tinta, nulla cambia; un colore che nessuna tinta fa (`/exoframe debug wear scrap 0 3A6EA5 D9D9D9`, V, salva, applica a un altro) | in mondo |
| **45** | **preset dopo un riavvio**: esci dal mondo e rientra; poi chiudi il gioco e riaprilo | solo il file |
| 46 | **un mondo della parte prima**, con telai dipinti con il comando, aperto con i jar nuovi: com'erano, nessuna riga sul registro | JUnit |
| 47 | un secondo giocatore: preset suoi; vede il telaio ridipinto; la sua schermata cambia | in mondo |
| 48 | uscire dal server con la schermata aperta, e rientrare | **no** |
| 49 | config: `paintDyesPerRegion` 0 (gratis per tutti) e 2; 65 (una riga, vale 1); **0.5 (tutto il file ai predefiniti)** | JUnit |
| 50 | scale 2, 3, 4 e gioco in italiano: la riga con il nome più lungo ("Colorante grigio chiaro") | JUnit in inglese |
| 51 | un file dei preset rovinato (facoltativo): che cosa fa, la riga `ERROR` | in mondo |
| 52 | fine: `ERROR` e `WARN`, ripristino dei file | |

I nomi italiani vengono dal file del gioco base: "Colorante rosso", non "Tinta rossa" come scrive il design [letto]. Ogni passo, prima di entrare nel file, va legato alla riga di codice che lo rende vero (`come-si-fa.md:172`).

### 5.3 Le note sulle checklist vecchie (i passi non si rinumerano)

| File | Dove | Nota |
|---|---|---|
| `m4a-stazione.md` | in testa, "Con i jar della parte 4b-2 e di dopo" | :71 e :117 dicono la vaschetta e le tre righe **vuote**: ora la tavolozza (accesa in creativa, velata senza tinte) e i preset; la riga dei costi si riempie anche con il mouse; l'etichetta nuova (:5, :70-72, :96); scatti rifatti. Il passo del mouse sulla schermata va riletto |
| `m4p2-pesante-banco-e-stazione.md` | in testa, dopo la nota della 4p-3 (:11-19) | passi 10, 11 (:177, "All"), 17 (:214), 18 (:219) e 22: tavolozza e righe dei preset; `anteprima-0` e `anteprima-90` rifatti; dipingere il pesante è nella checklist nuova |
| `m4p3-grafica-pesante.md` | :28 | "La verniciatura… arriva con la parte 4b-2": c'è |
| `m4d-grafica.md` | :42 e :62 | "vale ormai solo per verniciare e per i preset": non vale più |
| `m4c-hud.md` | :72 | la voce sulle azioni della stazione cade |
| `m3b-entrare-e-uscire.md` | :204 | la domanda 11 (secondario delle gambe) è ancora aperta lì: risposta del 18/12, più la regola del pesante |
| `m3a-vedere-il-telaio.md`, `m4a1-banco.md`, `m4p1-pesante-dentro-e-fuori.md` | | nessuna: i colori del comando di debug restano; `m4a1` rimanda già a `m4a` (:17); `m4p1` dipinge solo con quel comando |

---

## 6. I documenti

| Documento | Che cosa dice oggi | Che cosa cambiare |
|---|---|---|
| `README.md:11` | "due colori verniciabili"; "verniciare con la 4b-2"; il file `data/redstone_exoframes_frames.dat` | un paragrafo sulla 4b-2; il secondo file, `redstone_exoframes_presets.dat` |
| `README.md:35` | "318 test" | il conto nuovo |
| `README.md:41` | le chiavi di config parte per parte; "compreso un decimale, come 0.5" | le due chiavi, 0-64, "0 = gratis per tutti", un file di prima le prende in silenzio, `0.5` rifà **tutto** il file |
| `README.md:43` | sequenze con tempi e "nove controlli" per `m4a` e `m4b` | diciannove per `m4b`, i tempi nuovi |
| `README.md:65`, `:68` | elenco delle checklist e dei piani | `m4b-riparare-verniciare.md`; il piano M4b-2 |
| `tools/README.md` | nulla su vernice e preset (:3-11 le sequenze, :25-46 le righe di log ammesse) | la riga di `tools/server/`; le righe di log nuove non lo toccano |
| `tools/client/README.md` | :163-179 `m4a` ("nella schermata il magenta sta solo nel ritaglio" :167); :181-197 `m4b`; :273-284 `m4p2`; :334 la regola del magenta; :366-377 le opzioni; :385 i tempi | la soglia 0,30; diciannove scatti e controlli; `prova-pesante`; l'opzione dei preset; tempi misurati di nuovo; :393 nomina `m4a` e `m4p2` fra le sequenze della stazione e **dimentica `m4b`** |
| `docs/compat.md:14` | "Le nove interfacce comuni" | dieci, con `PresetAccess`; i metodi nuovi di `GameTests` (:83-90) |
| `docs/compat.md:262` | la schermata: "nessuno magenta" | resta vero solo con la soglia a 0,30 |
| `docs/compat.md:276-280` | i numeri 32-48, 64-80 e 96-102 "non fanno nulla"; la vista "636 byte, sotto i 650" | che cosa fanno; il numero nuovo; i campi nuovi della vista |
| `docs/compat.md:382-420` | la tabella NBT (`color_primary` :393, :399) | la tabella del file dei preset |
| `docs/compat.md:439-448` | il registro illeggibile | il paragrafo gemello per i preset |
| `docs/compat.md:450` | "Limiti noti e rinvii" | l'icona del pezzo non mostra il colore; niente tastiera; il preset salvato dal telaio di oggi porta il secondario delle gambe al colore del livello |
| `docs/arte/README.md:25` | "Il pezzo delle gambe ha solo la regione primaria … lo decide il proprietario" | la decisione, per corporatura |
| `docs/arte/README.md:101-105` | i colori del Rottame `8A6F52` / `4A4F55` | **non riformulare :103**: la legge `TierPaletteTest` |
| `docs/arte/README.md:180-182` | il pesante ha la zona secondaria nelle gambe; "qui sotto" per una sezione che sta sopra; con una tinta sola sulle due zone la differenza di luce con il telaio di oggi sparisce | che si dipingono alla stazione; correggere "qui sotto" |
| `docs/arte/README.md` | nulla sulle sedici tinte | una sezione con i valori e i fogli, dopo il sì del proprietario (colori.md, decisione 8) |
| `tools/art/README.md:674-676` | "`StationLayout` non ha ancora (la tavolozza, i preset e la riga dei costi)" | la frase cade: la riga dei costi c'è già dalla 4b-1 |
| `docs/memoria/mappa.md:143`, `come-si-fa.md:156` | il solo `anteprima` di `m4a` da restringere; il server dal piano 4d | quattro controlli in due script; lo script di `tools/server/` |

---

## 7. Decisioni da prendere

| # | Scelta | Consiglio | Perché |
|---|---|---|---|
| 1 | Come togliere la tavolozza dal conto del magenta | **0,45 → 0,30** nelle sue cinque copie, in un commit suo **prima** della tavolozza, più una misura lime in `m4a` | una costante contro quattro controlli in due script; copre anche i preset; già provata su 272 controlli di sei sequenze (§3.3). L'alternativa (schermata = ritaglio + vaschetta, proposta da schermata.md; colori.md propone la soglia) lascia scoperte le strisce |
| 2 | Dove provare vernice e preset | nella stessa esecuzione di `m4b_shots.sh`, dopo il passo 10 | la scena c'è già; un'esecuzione in più costa 70-90 s per variante |
| 3 | Con quale tinta | lime, e blu dove servono due colori | zero pixel di quei colori negli scatti di oggi, tranne il blu sott'acqua (**corretto nella verifica**: §0, n. 5); fuori da `magenta`, `luci`, `braci` |
| 4 | Come misurare | uguaglianze fra scatti della stessa corsa (0 pixel); `colore` solo per dire quale tinta è | 0,2 s contro 2; e prova la cosa giusta: ciò che si vede prima di pagare è ciò che si compra |
| 5 | Il telaio da dipingere | quello che c'è, riparato con "All: 19" | niente telaio nuovo, e prova il pulsante che nessuno ha mai premuto con tutti i pezzi |
| 6 | "Restano dopo un riavvio" | file preparato letto all'avvio e file finale controllato (§3.6, strada (d)), più il secondo archivio in mondo, più un passo sul PC | prova lettura e scrittura su un server dedicato a costo zero |
| 7 | Quando leggere il file dei preset | alla prima stazione aperta, come fa il gioco | leggerlo all'avvio servirebbe solo alla prova |
| 8 | Lo script del server | in `tools/server/`, **primo task** | le copie sono solo in cartelle temporanee (**corretto nella verifica**: due, §4.1) |
| 9 | I telai della prova del server | con i due colori su alcuni pezzi | prova il formato dei colori fuori da Java, a costo zero |
| 10 | Come disegnare il colore in prova | cambiando i dati (`SuitView`), non `SuitDraw` né `SuitRendererImpl` | altrimenti vanno rifatte tutte e tredici le sequenze |
| 11 | Il tetto della vista | il numero esatto della vista nuova, sotto 1024; il 650 se ne va | 650 era il conto della 4b-1; un tetto senza numero esatto non prende un campo doppio |
| 12 | Il secondario delle gambe | per corporatura; i test hanno i due numeri: 4 e 6 con "All", 10 e 12 con un preset | è la regola del design applicata alle due geometrie; se resta spento, cambiano quattro test |
| 13 | L'ordine dei lavori sui testi | etichetta, numero davanti al materiale, riga dei costi e suggerimenti **prima** della schermata | dall'etichetta dipendono i 24 scatti e 27 righe della checklist, dal resto `tinta-prova`, il controllo `costo` e i passi 5-9 |
| 14 | Suggerimenti sulla tavolozza | nessuno | coprono la tuta in prova; con loro i controlli guardano solo metà del clip |
| 15 | Il file dei preset rovinato | solo in mondo, su una cartella temporanea, con le righe esatte del log | su un server vero vorrebbe righe ammesse anche per il client |
| 16 | La checklist | file nuovo, passi 1-25 con i loro numeri, nuovi dal 26, il vecchio diventa un rimando | è la regola di casa |
| 17 | `SERVER_STARTED` per `RepairMaterial` (M4:975) | non in questo pezzo, se quel file non si tocca | cambia i conti delle righe di log per loader |
| 18 | Quali sequenze rifare alla fine | `m4a`, `m4b`, `m4p2` sulle quattro varianti: circa 11-13 minuti per variante [calcolato] | le altre non aprono la stazione, e la regola del magenta nuova è già provata sui loro scatti (§3.3) |

## 8. Rischi

1. Lo script del server sparisce con la cartella temporanea: la 4p-3 si è chiusa e nessuno lo ha portato via.
2. Il primo commit con la tavolozza fa cadere quattro controlli, se la soglia non cambia prima.
3. La regola del magenta vive in cinque copie: cambiarne quattro lascia test e scatti che dicono cose diverse.
4. Un test della creativa con `isCreative()` è sempre verde: senza il conto delle tinte, vernice gratis per tutti.
5. Una vista non uguale a se stessa (una lista viva, un array): un pacchetto a ogni tick, e nessuna schermata sbagliata che lo dica. Lo prende solo il conto di `viewsSent`.
6. Il nome di una chiave cambiato (`color_primary`, o una dei preset) cancella ciò che i giocatori hanno pagato, con tutti i test verdi: servono i tag scritti per esteso.
7. L'anteprima in prova di un pesante che mostra il telaio di oggi: la prendono solo i test nuovi (`trialColoursKeepBuildAndLights`, `prova-pesante`).
8. La lime data a metà sequenza farebbe comparire l'avviso delle ricette sopra gli scatti: va sbloccata al passo 2.
9. Il controllo `costo` confronta la riga dei costi con la riga vuota: se il design desse una risposta anche a chi dipinge o salva, 60 tick, lo scatto andrebbe aspettato 3 s. Oggi chi ripara non ne riceve.
10. Soglie calcolate e non misurate: la prima corsa può spostarle. I controlli a 0 pixel non ne dipendono.
11. `m4b_shots.sh` arriva a cinque minuti: un passo che non torna alla fine costa tutta la corsa. I controlli si provano prima su copie di scatti, senza client.
12. Un WARN o un ERROR nuovo senza la sua voce ammessa fa fallire i test in mondo su tutte le varianti.
13. Un file dei preset lasciato fra una corsa e l'altra nella cartella del server cambierebbe `rotto`: l'opzione nuova deve copiarlo solo quando è chiesta, e il mondo si cancella già.
14. Etichetta decisa tardi: 24 scatti rifatti due volte.

## 9. Sbagliato o non più vero

| Dove | Dice | È |
|---|---|---|
| M4:243, :428, :508 | le gambe non hanno cubi `_p2`; il JUnit lo lega alla geometria | vero per il telaio di oggi; il pesante ne ha 20 per gamba e per stato, 80 in tutto [misurato] |
| M4:128, :153, :245, :251-253, :366-374 | testi in italiano ("Costo: 1 Tinta rossa") | la mod è solo in inglese (M4:946); e il gioco in italiano dice "Colorante rosso" |
| M4:228 | "il primo intero del costruttore di ogni `DyeColor`" | è il **secondo**: il primo è l'indice [bytecode] |
| M4:352 | "la 4b aggiunge le altre quattro chiavi" | due ci sono; ne restano due |
| M4:354 | il solo file della 3c | anche quelli della 4a, della 4b-1 e della 4p, con `heavy` |
| M4:419, :253 | in sola lettura "applica" funziona | con un file illeggibile non c'è nulla da applicare; con uno più nuovo dipende da come lo si legge |
| M4:428 | `PresetPlanTest` | con una regola sola per vernice e preset diventa `PaintPlanTest` |
| M4:429 | "256 all'inizio della 4b" | 318 oggi |
| M4:430, :455, :800, :904, :907 | `/exoframe debug wear rottame` | `scrap`, dalla 4b-1 |
| M4:796 | per `arm_measure.sh` restano "il magenta e il viola" | anche il rosso conta, per `luci` e `braci`; oggi nessuno li misura con la stazione aperta |
| M4:823 | la vista più grande sotto i 650 byte | 636 oggi; 865-866 con la 4b-2 |
| M4:969 | `m4a_shots.sh` 150-170 s; `Done (` in 0,8-3,4 s | 173-196 (CL:385); 2,3-22,4 nell'ultima corsa |
| M4:970 | 443 JUnit e 281 in mondo | 516 e 318 |
| C4:94 | `StationScreen` 387 righe, `StationLayout` 606 | 470 e 914 |
| C4:97-102 | lo sfondo cuoce sei rettangoli della 4b | cinque: `riga.costi` è usata dalla 4b-1 |
| C4:373, :376 | 411 JUnit, 256 in mondo | 516 e 318 |
| C4:380-387 | righe degli aiuti; `Bench` privato di `StationActionGameTests` | tutte spostate; `Bench` è in `G:GameTestKit.java:1149` |
| C4:389 | `m4a_shots.sh` fa dodici scatti e otto controlli | sedici e nove |
| C4:404, :567 | le sequenze e le prove del client sono in creativa | `m4b_shots.sh` ripara in sopravvivenza (:316) e così il kit nella tuta (:338) |
| `tc:m4a_shots.sh:111-114`, CL:167, `J:client/StationLayout.java:38-40` | nella schermata il magenta è solo quello della tuta | falso con la tavolozza e la regola di oggi; torna vero con 0,30 |
| `tc:m4b_shots.sh:144` | "All: N" con tutti i pezzi non è provato dalla sequenza | lo prova il passo 11 nuovo |
| CL:393 | la stazione "fuori dalle sequenze di `m4a_shots.sh` e di `m4p2_shots.sh`" | manca `m4b_shots.sh` |
| `tools/art/README.md:674-675` | `StationLayout` non ha ancora la riga dei costi | c'è dalla 4b-1 |
| `docs/memoria/mappa.md:143` | andrà ristretto il controllo `anteprima` di `m4a` | sono quattro controlli in due script |
| `docs/memoria/come-si-fa.md:156` | i comandi del server sono nel piano 4d | dalla 4p-2 li fa uno script, che non è nel repository |
| `tg:m4b1-riparare.md:222-228`, `tg:m3b-entrare-e-uscire.md:204` | domande 1, 2, 14 e 11 aperte | risposte del 18/12 (M4 §9) |
| `docs/arte/README.md:25` | il secondario delle gambe "lo decide il proprietario" | ha risposto "fai tu"; per il pesante lo decide questo piano (P:524) |
| `docs/arte/README.md:180` | i colori predefiniti sono "qui sotto" | la sezione è sopra, a :101 |

## 10. Non chiuso

| Che cosa | L'osservazione che lo chiude |
|---|---|
| le soglie e i numeri di §3.5 | la prima corsa di `m4b_shots.sh` su 1.21.1-neoforge |
| il conto di `497211` nel mondo: 6803 nel mio calcolo, 7909 in quello di colori.md. **Corretto nella verifica**: sono due scene diverse. Nella scena del passo 20 (telaio a `0.5 -59 1.5` sopra la stazione, chi guarda a `0.5 -60 7.5`, `180 0`) il disegnatore del repository, `tools/client/suit_reference.py`, dà **7341**, tutti dentro `960x406+0+0`, e 0 con i colori del livello; 7909 è con il telaio alla quota di chi guarda, 6803 una proiezione delle sole facce davanti [misurato] | lo scatto `dipinto-nel-mondo`: atteso 7341 |
| i secondi veri del tratto nuovo | la stessa corsa |
| il file dei preset messo prima dell'avvio resta al suo posto in un mondo nuovo | lo stesso: `rotto` con la riga 3 blu |
| se la tavolozza ha suggerimenti, quindi clip intero o alto | la scelta 14 |
| se dipingere e salvare danno una risposta | la scelta del design; i controlli guardano il clip, quindi reggono comunque |
| se in sola lettura per uno `schema` più nuovo i preset si leggono (dati.md) o restano vuoti (server.md) | la scelta del design: cambia l'attesa di `newerSchemaIsReadOnly` |
| il numero di "You need": il totale del clic (server.md) o quante ne mancano (schermata.md) | la scelta del design: cambia l'attesa di `allIsAllOrNothing` |
| che cosa fa un file dei preset rovinato: sola lettura (M4:336, server.md) o copia precedente e poi vuoto e scrivibile (dati.md) | la scelta del design: cambia l'attesa di `bothDamagedFollowsTheDecision` e di `damagedPresetFileFollowsTheDecision` |
| un riavvio vero, con il client | il passo 45 della checklist |

## 11. I file di questa ricognizione

In `<scratchpad>/m4b2/prove/`: `ossa.py` (cubi per regione), `coordinate.py` e `coord2.py` (punti e riquadri), `tinte.py` e `riquadri.py` (colori e tavolozza), `lime.py`, `fronte.py`, `regioni.py`, `sagoma.py`, `previsione.py` (pixel attesi nell'anteprima), `mondo_lime.py` e `pesante_prova.py` (nel mondo e sul pesante), `tavolozza_finta.py` con i quattro scatti `finta-*.png`, `arm_measure_030.sh` e `giro030.sh` (la soglia 0,30), `tempi*.py` e `passi_4b2.py` (secondi), `javadoc_test.py` e `junit_nomi.py` (elenchi dei test).
