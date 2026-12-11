### Task 3: `RepairRule`, `Piece.repair`, l'aiuto che paga e la vista che cresce

**Files:**
- Create: `core/station/RepairRule.java`, `frame/Payment.java`
- Modify: `core/armor/Piece.java`, `core/station/StationView.java`, `station/StationViewCodec.java` (per pezzo i punti di un'unità dopo il secondario; dopo la scelta l'id del materiale, `writeUtf(id, MAX_TEXT)`, e il conto, poi la risposta; il Javadoc: la vista più grande 636 byte, sotto i 650 di §19.3), `station/StationMenu.java` (`viewFor` con i dati della riparazione, "Le regole della riparazione")
- Modify: `gametest/GameTestKit.java`, `gametest/StationActionGameTests.java`, `gametest/StationMenuGameTests.java` (i doppioni fusi; in `openingCarriesTheFrameView` la vista attesa ha i dati della riparazione: Decisione 12), `gametest/RepairGameTests.java`
- Create: `test/core/station/RepairRuleTest.java`; Modify: `test/core/armor/PieceConditionTest.java`, `test/core/station/StationViewTest.java`, `test/station/StationViewCodecTest.java`

**Interfaces:**
- Consumes: `StationView.Reply` (Task 1); `RepairMaterial.scrap`, `station.repairUnitFraction` (Task 2).
- Produces: in "Tipi nuovi e cambiati" le voci del Task 3: `RepairRule` intero, `Piece.repair`, `StationView` con i dati della riparazione e `repairNeeds()`, `Payment.count` e `take`, `Bench` e gli aiuti in `GameTestKit`.

- [ ] **Step 1: i JUnit che falliscono.** `RepairRuleTest`, tredici, con i valori di "Le regole della riparazione":
  - `unitPointsRoundAQuarterOfTheMaximum`: 180 → 45, 360 → 90, 520 → 130, 650 → 163, 800 → 200.
  - `unitPointsAreAtLeastOneAndAtMostTheMaximum`: `unitPoints(3, 0.25)` 1, `(180, 0.001)` 1, `(180, 0)` 1, `(180, 1)` 180; `IllegalArgumentException` per un massimo 0 e per le frazioni −0,1, 1,1 e NaN.
  - `onlyScrapHasAStationMaterial`: `hasMaterial` vero per `SCRAP`, falso per gli altri quattro; `unitPoints(pezzo, 0.25)` 45 per un Rottame da 180, 0 per un Industriale.
  - `unitsToFullRoundUpAndKitPointsStopAtTheMaximum`: `unitsToFull(0, 180, 45)` 4, `(45, 180, 45)` 3, `(179, 180, 45)` 1, `(180, 180, 45)` 0, `(0, 180, 0)` 0; `kitPoints` di un pezzo a 170 su 180 con 0,25: 10, e di un braccio Industriale a 0 su 240: 60 (il kit ripara ogni livello, scelta 11; `unitPoints(pezzo, …)` gli darebbe 0).
  - `needsAndCheckFollowTheSelection`: da uno stato con elmo Rottame a 0, sinistro Industriale a 100 su 240 e una cella, `needs` per la scelta 0 (l'elmo, 45), 1 (vuoto), 6 (vuoto), 7 (elmo e braccio, nell'ordine, il braccio con 0 punti); `check` dà `NO_TARGET` per 1, 6 e per 7 con il solo Industriale, `FULL` con l'elmo a 180, `NO_MATERIAL` con 0 disponibili, `READY` con 1, e con `Long.MAX_VALUE` mai `NO_MATERIAL`.
  - `repairOneGivesOneUnitToTheSelectedPiece`: un elmo a 0 con 1 disponibile → punti {HELMET: 45}, 1 unità, raggiunti 1 su 1; a 170 → 10 punti.
  - `repairOneWithAllSelectedFollowsSlotOrderWhileMaterialLasts`: sei pezzi a 0 e 2 disponibili → elmo e torso a 45, 2 unità, raggiunti 2 su 6; con il braccio sinistro non riparabile e 3 disponibili → elmo, torso e braccio destro, raggiunti 3 su 5; i pezzi al massimo saltati.
  - `repairAllGoesToTheMaximumByExcess`: elmo a 0 con 5 → 180 punti, 4 unità; a 170 con 5 → 10 punti, 1 unità; un massimo di 650 da 0 con `Long.MAX_VALUE` → 650 punti, 4 unità.
  - `repairAllStopsWhenTheMaterialRunsOut`: elmo a 0 con 2 → 90 punti, 2 unità; sei pezzi a 0 con 5 → elmo 180 e torso 45, 5 unità, raggiunti 2.
  - `reachedCountsOnlyRepairablePiecesBelowTheMaximum`: con tutti i pezzi al massimo `one` e `all` danno 0 unità, raggiunti 0 su 0; i non riparabili non contano in `belowMax`.
  - `worstPieceIsTheLowestShareWithTiesInSlotOrder`: elmo 90/180, torso 100/360, braccio sinistro 60/180 → torso; elmo 45/180 e torso 90/360 (un quarto tutti e due) → elmo; i pezzi al massimo saltati; nessuno sotto il massimo → vuoto.
  - `brokenPieceAlwaysComesFirst`: elmo 1/1000 e torso 0/180 → torso; elmo e torso a 0 → elmo.
  - `largeDurabilitiesDoNotOverflow`: `worst` con l'elmo a `Integer.MAX_VALUE − 2` su `Integer.MAX_VALUE` e il torso a `Integer.MAX_VALUE − 3` su `Integer.MAX_VALUE − 1` dà il torso (i prodotti in `long` lo decidono, i `double` no); `all` di sei pezzi a 0 su `Integer.MAX_VALUE`, con i punti di `unitPoints(Integer.MAX_VALUE, 1e-9)` (2), e `Long.MAX_VALUE` disponibili → 6 · 1 073 741 824 unità e `Integer.MAX_VALUE` punti per pezzo; `kitPoints` di un pezzo a 0 su `Integer.MAX_VALUE` con 0,25 → 536 870 912.
  - `PieceConditionTest`, tre: `repairAddsPointsUpToTheMaximum` (170 su 180, `repair(45)` dà 10 e porta a 180; `repair(0)` dà 0), `repairRefusesNegativePoints`, `repairAddsInLongNearIntMax` (un pezzo a `Integer.MAX_VALUE − 5` su `Integer.MAX_VALUE`, `repair(Integer.MAX_VALUE)` dà 5).
  - `StationViewTest.ofCarriesUnitPointsMaterialAndCount`: `of(…, p -> RepairRule.unitPoints(p, 0.25), "minecraft:iron_ingot", 6)` su elmo Rottame a 0 e sinistro Industriale: punti 45 e 0, id e conto; `repairNeeds()` per le scelte 0, 6 e 7; il costruttore rifiuta punti negativi o oltre il massimo, un conto negativo e un id di 101 caratteri o con "è".
  - `StationViewCodecTest.roundTripsTheRepairFields`: punti 0, 45 e `Integer.MAX_VALUE`, un id di 94 caratteri, conto 0 e `Integer.MAX_VALUE`, con e senza risposta; `fullView()` e `largest` li prendono.
- [ ] **Step 2: falliscono.** Run: `./gradlew --console=plain :1.21.1-neoforge:test` — Expected: la compilazione si ferma su `RepairRule`.
- [ ] **Step 3: `RepairRule`, `Piece.repair`, la vista e il codec** come in "Tipi nuovi e cambiati" e "Le regole della riparazione" (Javadoc: design M4 §5.8 e §19.2, scelte 4, 5, 7, 11). Run: `./gradlew --console=plain :1.21.1-neoforge:test` — Expected: `BUILD SUCCESSFUL`, 441 test.
- [ ] **Step 4: `Bench` in `GameTestKit` e i test in mondo che falliscono.** Prima lo spostamento, che non cambia nessun test (Decisione 5): `Bench` e gli aiuti in `GameTestKit`, `StationActionGameTests` li usa da lì, `record` e `placedRecord` diventano `placedRecord`, `helmetAndTorso(p)` diventa `withPieces(p, HELMET, TORSO)`, e in `StationMenuGameTests.openingCarriesTheFrameView` la vista attesa prende i dati della riparazione (Decisione 12). Poi, in `RepairGameTests` con `Bench`:
  - `viewCountsTheMaterialWithTheOffhand`: sul telaio di A con elmo Rottame a 0, torso a 180 e un braccio sinistro Industriale a 100 su 240 (montato con `updatePlaced`, come `unmountWithoutAnItemKeepsThePiece`); A ha 2 lingotti nello slot 0, 1 nello slot 12, 3 nella seconda mano, 1 nella testa (`setItemSlot(HEAD, …)`); la vista dell'apertura ha i punti 45, 45 e 0, `minecraft:iron_ingot` e il conto 6 (la testa non conta); poi 5 lingotti sul cursore del menu: al tick dopo `lastSentView()` ha ancora 6 e `viewsSent()` non è salito; poi la seconda mano vuota: al tick dopo la vista mandata ha 3.
  - `paymentTakesHotbarThenInventoryThenOffhand`: A, senza menu della stazione, con 2 lingotti nello slot 2, 2 nello slot 20, 2 nella seconda mano, 5 sul cursore del suo menu e 1 nella testa: `Payment.count` 6; `Payment.take(a, è ferro, 5)` dà 5, svuota gli slot 2 e 20, lascia 1 nella seconda mano, 5 sul cursore e 1 nella testa.
- [ ] **Step 5: falliscono.** Run: `./gradlew --console=plain :1.21.1-neoforge:build` — Expected: la compilazione si ferma su `Payment` (i test in mondo stanno in `src/main`).
- [ ] **Step 6: `Payment` e `viewFor`.** `Payment` (Javadoc: l'ordine del cambio cella, mai il cursore, non `clearOrCountMatchingItems`, design M4 §19.4 scelta 14); `viewFor` con `RepairMaterial.scrap(player.getServer())`, la frazione della config e `Payment.count`.
- [ ] **Step 7: passano.** Run: `bash tools/run_gametests.sh 1.21.1-neoforge` — Expected: `OK 1.21.1-neoforge: 260 test obbligatori passati, nessun avviso fuori elenco`.
- [ ] **Step 8: i comandi di fine task** (441 JUnit, 260 test in mondo), poi il commit:

```bash
git add src/main/java/com/toxineren/exoframes/core src/main/java/com/toxineren/exoframes/station/StationViewCodec.java src/main/java/com/toxineren/exoframes/station/StationMenu.java src/main/java/com/toxineren/exoframes/frame/Payment.java src/main/java/com/toxineren/exoframes/gametest src/test/java/com/toxineren/exoframes/core src/test/java/com/toxineren/exoframes/station/StationViewCodecTest.java
git commit -m "core, station: le regole della riparazione e la vista con i punti, il materiale e il suo conto"
```
