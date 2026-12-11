# Task 4 review: repair at the station (buttons 24 and 25)

- **Range:** base f6036db, head e174972 (Task 4's own commit; docs/memoria excluded).
- **Paths:** relative to the mod's package root (the folder of `RedstoneExoframes.java` under `src/main/java/`), with tests under `test/`, as in the plan. Paths that start with `src/main/resources/`, `docs/` or `versions/` are from the checkout root.

### Spec Compliance verdict

**Compliant.** Every requirement of the brief that touches this task is in the code. So is every requirement of design §5.6, §5.8, §19.3, §19.4 (choices 4, 5, 7, 9, 10, 11 and 14) and §19.7. The coordinator's rulings are applied.

**The server flow** (`station/StationActions.java`)

- **Dispatch.**
  - `handled` includes `REPAIR_ONE` and `REPAIR_ALL` (:244-249).
  - The `switch` sends them to `repair(menu, player, frame, toFull)` (:125-126).
  - This happens after the write turn (:110-113), the record and `canUse` (:114-117), as for mounting and the lock.
- **`repair` (:162-198) follows "Le regole della riparazione" in order.**
  - Needs: `RepairRule.needs(menu.selection(), RepairRule.mounted(state, station.repairUnitFraction))` (:163-165).
  - Material: `RepairMaterial.scrap(server)`, matched with `stack.is(material)` (:166-167).
  - `free`: `getAbilities().instabuild` (:168). The new code has no `isCreative()`.
  - `available`: `Long.MAX_VALUE` when free, otherwise `Payment.count` (:169).
- **`check` (:170-185).**
  - `NO_TARGET`: `REFUSED`, no reply.
  - `FULL`: reply `none_needed` with selection 7, otherwise `not_needed`; `REFUSED`.
  - `NO_MATERIAL`: reply `missing` with `plain("1")` and `nameArg(material)`; `REFUSED`.
  - `FULL` is checked before `NO_MATERIAL`, as §19.4 choice 4 asks ("guardati per primi").
- **The write.**
  - The plan is `one` for 24 and `all` for 25 (:186).
  - One `updatePlaced` gives each slot of the plan its points through `Piece.repair` (:188-191).
  - A refusal returns `FAILED`. `press` then adds the single `failed` reply (:130-132).
- **After a successful write only** (§5.6 step 9: take, refresh, sound):
  - outside creative, `Payment.take(player, isMaterial, Math.toIntExact(plan.units()))` (:192-194; ruling B11);
  - `FramePlacement.refreshView` (:195);
  - one `REPAIR` at `frame.position()` (:196);
  - `DONE`, with no reply (:197).
- **The two plans** come from Task 3's pure rule, used unchanged (`core/station/RepairRule.java:299-319`):
  - 24 gives one unit to each repairable need below the maximum, in `PieceSlot` order;
  - 25 gives each one the units to full, rounded up, in the same order, while the material lasts.

**Texts and the sound**

- **The keys.** `StationTexts.NOT_NEEDED`, `NONE_NEEDED` and `MISSING` are at `station/StationTexts.java:63-73`.
  - All three are in `KEYS` (:76-79).
  - `ChargerGameTests` checks `KEYS` against the language file. Its `LANG_FILES` is `en_us.json` only (`gametest/ChargerGameTests.java:115`).
- **The English texts** are at `src/main/resources/assets/redstone_exoframes/lang/en_us.json:71-73`.
  - They read "This piece needs no repair", "No piece needs repair" and "You need: %s %s", exactly as in §19.3 and the plan's table.
  - There is no `it_it.json` (ruling B12, §19.7).
- **`RepairMaterial.nameArg`** (`station/RepairMaterial.java:101-106`) follows §19.3.
  - It returns the description key when `StationView.fits` accepts it, otherwise the registry id as plain text.
  - For the default material that is `translatable("item.minecraft.iron_ingot")`, pinned by `withoutMaterialAnswersMissing`.
- **The sound.** `FrameSounds.Sound.REPAIR(SMITHING_TABLE_USE, BLOCKS)` is at `frame/FrameSounds.java:55`.
  - Its row in the class Javadoc table is at :28-30 (ruling B10).
  - javap confirms that `SoundEvents.SMITHING_TABLE_USE` is a plain `SoundEvent` on 1.20.1 and on 1.21.1, as §5.17 says.

**Docs**

- **Javadoc.** All of these are true of the code:
  - the class Javadoc (`StationActions.java:24-38`);
  - steps 3 and 6 of `press` (:71-72, :77-90);
  - `repair` (:136-161);
  - `handled` (:240-243);
  - `core/station/StationAction.java:34-35`, which now says only painting and presets are decoded and ignored.
- **`docs/compat.md`.** I read every clause against the code, and all are true.
  - "I pulsanti" (:275) names only painting and presets as unhandled, and points to the repair.
  - A new bullet, "Riparare" (:277), describes the server flow.
  - "La vista del telaio" (:279) lists the three new replies.
- **Nothing else went stale.** Grep finds no other place in `src/`, the READMEs or `docs/compat.md` that lists the replies or the sounds.
- **Not this task's.** `README.md` and `m4a-stazione.md` still say repair arrives with part 4b. They belong to Task 8 (Decision 16, §19.1 item 8).
- **Files outside the brief's `git add`.** `StationLayout.java`, `StationLayoutTest.java` (A3) and `StationAction.java` (B10) are justified, and the coordinator accepted them.

**Folded-in rulings**

- **A3** (`client/StationLayout.java:640`).
  - The cut second line is now `second.stripTrailing() + "..."`, and the Javadoc (:598-605) says so.
  - `test/client/StationLayoutTest.java:473` now pins `"its owner can use..."`; it was `"its owner can use ..."`. The report's RED run shows it failing on the old code.
  - Stripping only shortens the line, so the width bound still holds.
- **G1** (`gametest/RepairGameTests.java:204-210`). After phase 2, `take(a, iron, 99)` must:
  - return 2;
  - empty slot 20 and the off hand;
  - leave the cursor at 5 and the head at 1.

  This is exactly what Task 3's review asked, and the game-test count does not change.
- **B11:** `Math.toIntExact` (:193).
- **B12:** 439 `@Test` in `src/test`, and 271 `add(tests, "` lines (grep finds 272; the extra one is in `GameTestKit`'s Javadoc).
- **B10:** the `REPAIR` row and the `StationAction` sentence.

**Game tests.** There are eleven, one per bullet of the brief, each with the brief's numbers (`RepairGameTests.java:220-488`). After every repair press, two helpers check the result:
- `assertDurabilities`: the record's exact map of slot to durability;
- `assertAfter`:
  - the presser's iron, counting the main inventory and the off hand;
  - `menu.reply()`;
  - the bench's sounds;
  - that no mod message reached the action bar.

**Item safety (the questions of the dispatch)**

1. **A refused write cannot lose ingots.**
   - The take comes only after a successful write (:188-194).
   - A refusal applies nothing:
     - `compat/impl/FrameStateAccessImpl.java:196-207` returns `false` for the test refusal and for a read-only registry, before calling `data.updatePlaced`;
     - `compat/impl/FrameRegistry.java:270-282` returns `false` for a record that is not placed.
   - Since nothing was taken, nothing has to be given back.
   - `refusedWriteAnswersFailedAndTakesNothing` (:418-437) pins it: `FAILED`, reply 1 `failed`, still 2 ingots, helmet 0, no sound.
2. **Exactness: the take is the plan's units, never more.**
   - `take` receives exactly `plan.units()`.
   - `units <= available` by construction (`RepairRule.java:311`). Outside creative, `available = Payment.count <= Integer.MAX_VALUE`, so `toIntExact` cannot throw.
   - `count` and `take` walk the same stacks with the same filter (`frame/Payment.java:32-42`, :53-75, :78-82).
   - Nothing between :169 and :193 touches the inventory. The rules are pure, and `updatePlaced` only mutates the frame and marks the data dirty (`compat/impl/FrameStateSavedData.java:418-421`). So `take` takes exactly `units`.
   - Pinned by:
     - `repairAllFromBrokenTakesFourOfFive`: 5 ingots, 4 taken;
     - `repairAllWithTwoIngotsStopsAtNinety`: 2 ingots, 2 taken;
     - the two "Tutti" steps: 2 taken, then 3.
   - Two costs are §5.8 by design: "Tutto" pays the last unit whole even when it overshoots, and "Ripara" pays one unit for a piece that misses less than a unit.
3. **Partial repairs.** With too little material the plan stops in `PieceSlot` order (`RepairRule.java:305-317`):
   - 2 ingots on the helmet give 90;
   - "Tutti" with 2 ingots gives helmet and torso 45, the other pieces 0;
   - with 3 more, after the left arm became Industrial: 90, 90, the Industrial left arm skipped, the right arm 45.
4. **A creative player pays nothing.**
   - `free` skips the take (:192).
   - It also makes `available` `Long.MAX_VALUE`. So `NO_MATERIAL` never happens, and nothing overflows: `available - units` never goes negative, and `units` stays a `long`.
   - `creativeRepairsForFree` (:358-375) gives 180 and leaves 2 ingots. Its premise `view().free()` shows the server's `instabuild`.
5. **The off hand pays last; the cursor and the armour never pay** (`Payment.java:78-82`). `paymentGoesHotbarInventoryOffhandNeverCursor` (:381-412) pins it:
   - A has 1 + 2 + 3 payable ingots and 5 on the station menu's cursor;
   - 25 takes 4: it empties slots 3 and 12, leaves the off hand at 2 (from 3) and the cursor at 5;
   - next tick, with iron only on the cursor, 24 gives `missing`, and the cursor still holds 5.
6. **A full inventory is harmless.** Repair only removes items and hands nothing out, so nothing can drop or be lost (§5.18: "pagare non dà nulla indietro").
7. **Exceptions.** The only throw during the write could come from the lambda, and it cannot:
   - `Plan` rejects points <= 0 (`RepairRule.java:70-72`), so `Piece.repair` never throws.
   - Every slot of the plan still has its piece. The plan was built from the same live state (`compat/PlacedFrame.java:14`), on the same thread, with nothing in between.
   - Even a throw there would give a free partial repair, never a loss.
   - `refreshView` and the sound run after the take. A throw there would leave the repair paid for, not duplicated.
8. **One write per press.**
   - There is one `updatePlaced` (:188). `refreshView` only reads (`frame/FramePlacement.java:124-131`).
   - The repair takes the menu's write turn: `StationAction.writes()` is true for 24 and 25. So a second press on the same menu in the same tick is `THROTTLED`.
9. **Two players, same tick** (Review Focus 1). Each press re-reads the live record (:114) and builds its plan from it. `twoMenusRepairingOneFramePayOnce` (:466-488) pins it:
   - A's 25 gives `DONE`: helmet 180, A keeps 1;
   - B's 25 in the same tick gives `REFUSED` with `not_needed`, and B keeps 5;
   - one `REPAIR` in total.
10. **The view is refreshed.**
    - `oneUnitRepairsABrokenPiece` checks the entity summary in the same tick: not `DAMAGED` before the press, `DAMAGED` right after (:226-232).
    - The summary changes only through `setSummary` (`entity/ExoframeEntity.java:70-84`). So only the `refreshView` at :195 can satisfy the check.
    - The station view goes out through `clickMenuButton`, which gives `true` for `DONE` (`station/StationMenu.java:347-348`), and then the vanilla `broadcastChanges`. After a refusal with a reply, it goes out at the next tick.

**The tests would fail without the feature.** All eleven gave `IGNORED` in the report's RED run. They would also catch the likely wrong implementations:
- taking before the write (the refused-write test);
- taking `available` instead of `units` (four of five);
- paying in creative;
- one sound per piece instead of per button (the "Tutti" test);
- a missing or early `refreshView` (the summary check);
- counting or taking the cursor;
- swapping `not_needed` and `none_needed`;
- wrong `missing` arguments (exact `Reply` equality);
- counting the Industrial piece (the second step of the "Tutti" test);
- a stale snapshot for the second player.

### Issues

**H1 (Minor). A false style claim in the report.**
- **Where:** `station/StationActions.java:151`.
- **Scenario:**
  - The line has 121 characters.
  - The report's self-review ("Style") says every changed line has at most 120.
  - Nothing enforces 120: `tools/check_sources.sh` does not check it, and 68 lines in `src/` already exceed it. So the only problem is the wrong claim.
- **Fix:** rewrap the line by moving "pezzo" to :152, or drop the claim.

**H2 (Minor, optional hardening). The take's result is ignored.**
- **Where:** `station/StationActions.java:193`.
- **Scenario:**
  - The number `Payment.take` returns is ignored.
  - Today it always equals `plan.units()` (item 2 above).
  - A later change could put an inventory change between the count (:169) and the take. A short take would then repair for free, with no trace.
  - Ruling B11 chose `toIntExact` to expose a broken invariant instead of hiding it, and the same reasoning applies here.
- **Fix:** compare the result with `plan.units()`, and log an ERROR when they differ. After the write, an exception would only skip the refresh and the sound.

No Critical or Important issues.

### Cannot verify

- **Runs.** I ran no Gradle, game tests or client. I read the evidence on disk instead.
  - **JUnit XML** (stamped 19:03): 439 tests on each of the four variants, 0 failures and 0 errors.
  - **Game-test server logs** (`versions/<v>/build/gametest/server.log`, 19:06-19:08): "All 271 required tests passed" on all four variants.
  - **Fabric reports.** The two `report.xml` files list the eleven new tests and `paymentTakesHotbarThenInventoryThenOffhand`, with no `<failure>`.
  - **Material WARNs** match the allowlist. I counted the two lines separately in each `server.log`:
    - first use: 0, 1, 1, 0 (1.20.1-forge, 1.20.1-fabric, 1.21.1-fabric, 1.21.1-neoforge);
    - unusable id: 2 on each variant.
  - **The built sources.** The 1.21.1-neoforge sources jar, built at 19:03, matches HEAD for every main source and resource file this commit touched.
    - The one difference is an import the build adds (`GameTestKit.Bench`).
    - That import also appears in `StationActionGameTests`, which this commit does not touch.
    - `StationLayoutTest.java` is not in that jar; the 19:03 JUnit XML covers it (`StationLayoutTest`: 16 tests, 0 failures).
  - **Timing.** All of this predates the commit (19:08:41). The report says only `docs/compat.md` prose changed after the GREEN runs, and compat.md is not compiled.
  - **RED runs.** They cannot be checked: their logs have been overwritten.
  - **Checks.** I ran `bash tools/check_sources.sh`, which is read-only: `OK sources`. I did not re-run `check_jars`, `check_data`, `check_art` or the two selftests.
- **`nameArg`'s fallback** (the id as plain text, :104-105) is never exercised.
  - No vanilla item has a description key that fails `fits`.
  - A game test cannot build a fake `Item` after the registries freeze.
  - It holds by reading, and the implementer says so.
- **A non-default material.** Every test uses the default iron ingot, so a server that hard-coded iron would pass them all.
  - By reading, the count, the take and the `missing` name all use `RepairMaterial.scrap(server)` (:166).
  - Design §19.5 leaves `minecraft:copper_ingot` to the PC checklist.
- **The real client.**
  - Buttons 24 and 25 cannot be sent until the widgets arrive in Task 5.
  - When the off hand pays with the screen open, the client sees the change only after the screen closes. Design §19.2, point 2, and Task 3's review accept this. The server stays the truth, so no duplicate is possible.

### Assessment: Approved

The task is complete and faithful to the brief, to §5.8 and to §19. Item safety holds:
- material is taken only after the registry accepts the write;
- exactly the plan's units are taken;
- nothing is taken in creative;
- nothing is ever taken from the cursor or the armour.

The tests exercise real behaviour and would catch the plausible wrong implementations. H1 and H2 are Minor and can be fixed the next time `StationActions` is touched.

Observations, not issues:
- **Review Focus 1.** Only the `not_needed` branch is pinned; that is the brief's test.
  - The other branch says the second player pays only what it really repairs, for example A's 24 and B's 25 in the same tick.
  - It holds by reading: the same re-read at :114.
- **Hotbar before inventory.** `paymentGoesHotbarInventoryOffhandNeverCursor` empties both the hotbar stack and the inventory stack, so it cannot tell their order apart.
  - `paymentTakesHotbarThenInventoryThenOffhand` pins that order on `Payment` itself.
  - The server calls the same `take`.
- **`not_needed` before `missing`.** With no material, the order is pinned in the pure rule (`test/core/station/RepairRuleTest.java:140`), not at the server. The server's `switch` maps each result to one reply.
