### Task 4: Riparare alla stazione (pulsanti 24 e 25)

**Files:**
- Modify: `station/StationActions.java` (24 e 25 in `handled` e nello `switch`; un metodo privato per la riparazione; il Javadoc dell'ordine), `station/RepairMaterial.java` (`nameArg`), `station/StationTexts.java` (`NOT_NEEDED`, `NONE_NEEDED`, `MISSING`), `frame/FrameSounds.java` (`REPAIR`, e la riga della tabella del Javadoc)
- Modify: `lang/it_it.json`, `lang/en_us.json` (le tre righe del Task 4)
- Modify: `gametest/RepairGameTests.java`, `docs/compat.md` (in "I pulsanti", 24 e 25 non si ignorano più)

**Interfaces:**
- Consumes: `RepairRule` (`mounted`, `needs`, `check`, `one`, `all`), `Payment`, `StationView.ReplyArg`, `StationMenu.reply`, `RepairMaterial.scrap`.
- Produces: `RepairMaterial.nameArg(Item)`; `FrameSounds.Sound.REPAIR`; le tre chiavi.

- [ ] **Step 1: i test in mondo che falliscono**, in `RepairGameTests`, A in sopravvivenza, il telaio di A con i pezzi Rottame alle durate dette, i lingotti nello slot 0 dove non è detto altro; dopo ogni pulsante il record, i lingotti di A (`countInMainInventory` più la seconda mano), la risposta (`menu.reply()`), i suoni e la barra delle azioni (nessun messaggio della mod):
  - `oneUnitRepairsABrokenPiece`: elmo a 0, 1 lingotto, 24 → `DONE`, elmo 45, 0 lingotti, suoni `[REPAIR]`, il riassunto dell'entità con l'elmo danneggiato, nessuna risposta.
  - `repairAllFromBrokenTakesFourOfFive`: elmo a 0, 5 lingotti, 25 → elmo 180, 1 lingotto.
  - `repairAllWithTwoIngotsStopsAtNinety`: elmo a 0, 2 lingotti, 25 → elmo 90, 0 lingotti.
  - `repairWithAllSelectedReachesThePiecesInOrder`: sei pezzi a 0, 2 lingotti; 7 poi, al tick dopo, 24 → elmo e torso 45, gli altri 0, 0 lingotti, un solo `REPAIR`; al tick dopo il braccio sinistro diventa un Industriale a 100 su 240 (`updatePlaced`), 3 lingotti, 24 → elmo e torso 90, il sinistro invariato, il destro 45, 0 lingotti.
  - `fullPiecesAnswerNotNeededOrNoneNeeded`: elmo e torso a 180, 3 lingotti; 24 → `REFUSED`, risposta `NOT_NEEDED`; al tick dopo 7, poi 25 → `REFUSED`, risposta `NONE_NEEDED`; 3 lingotti, nessun suono.
  - `withoutMaterialAnswersMissing`: elmo a 0, nessun lingotto; 24 → `REFUSED`, risposta `MISSING` con gli argomenti `plain("1")` e `translatable("item.minecraft.iron_ingot")`; al tick dopo 25 → la stessa risposta con il numero dopo; l'elmo resta 0.
  - `creativeRepairsForFree`: in creativa, elmo a 0, 2 lingotti; 25 → elmo 180, ancora 2 lingotti.
  - `paymentGoesHotbarInventoryOffhandNeverCursor`: elmo e torso a 0; 1 lingotto nello slot 3, 2 nello slot 12, 3 nella seconda mano, 5 sul cursore; 25 → elmo 180, slot 3 e 12 vuoti, 2 nella seconda mano, 5 sul cursore; al tick dopo la seconda mano vuota, 1 (il torso), 24 → `REFUSED`, risposta `MISSING`, il cursore ancora a 5.
  - `refusedWriteAnswersFailedAndTakesNothing`: elmo a 0, 2 lingotti; con `refusePlacedUpdates` `StationActions.press(menu, a, 24)` dà `FAILED`, risposta `FAILED`, 2 lingotti, l'elmo 0, nessun suono.
  - `cellOrEmptySlotSelectedGivesNoReply`: un elmo Industriale a 100 su 240 (dal registro) e una cella, 3 lingotti; un tick per ciascuno: 6 poi 24; 1 poi 25; 0 poi 24; 7 poi 25 → ogni volta `REFUSED`, nessuna risposta, 3 lingotti, l'elmo a 100.
  - `twoMenusRepairingOneFramePayOnce` (Review Focus 1): il telaio di A sbloccato, elmo a 0; A e B (in `OTHER_STAND`) con 5 lingotti ciascuno e un menu ciascuno; nello stesso tick 25 di A → `DONE` (elmo 180, 1 lingotto ad A), 25 di B → `REFUSED`, risposta `NOT_NEEDED` a B, 5 lingotti a B.
- [ ] **Step 2: le costanti, senza comportamento**, perché i test compilino: le tre chiavi in `StationTexts` (e in `KEYS`) e nei due file di lingua, `Sound.REPAIR` in `FrameSounds`.
- [ ] **Step 3: falliscono.** Run: `bash tools/run_gametests.sh 1.21.1-neoforge` — Expected: `FAIL`, con gli undici test nuovi (24 e 25 danno ancora `IGNORED`).
- [ ] **Step 4: la riparazione** in `StationActions`, nell'ordine di "Le regole della riparazione" (sul server), con le risposte della tabella; `nameArg`. Javadoc di `press`: i passi di 24 e 25 (design M4 §5.6, §5.8, §19.4 scelte 4, 5, 11, 14).
- [ ] **Step 5: passano.** Run: `bash tools/run_gametests.sh 1.21.1-neoforge` — Expected: `OK 1.21.1-neoforge: 271 test obbligatori passati, nessun avviso fuori elenco`.
- [ ] **Step 6: i comandi di fine task** (441 JUnit, 271 test in mondo), poi il commit:

```bash
git add src/main/java/com/toxineren/exoframes/station src/main/java/com/toxineren/exoframes/frame/FrameSounds.java src/main/resources/assets/redstone_exoframes/lang src/main/java/com/toxineren/exoframes/gametest/RepairGameTests.java docs/compat.md
git commit -m "station: Ripara e Tutto alla stazione, pagando dall'inventario, con le risposte non serve e ti manca"
```
