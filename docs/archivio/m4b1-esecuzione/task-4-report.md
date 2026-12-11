# Task 4 report: repair at the station (buttons 24 and 25)

Status: DONE. Commit `e174972` on m4-stazione. It is signed (one `gpgsig` header), carries both attribution lines and is not pushed.

The dispatch's BASE was f6036db. The coordinator's memory commits `85e6f42` and `c11bb1c` (docs/memoria only) landed in between, and `c11bb1c` is the parent of `e174972`.

## What I implemented

### Server (`station/StationActions`)

- `handled` now includes `REPAIR_ONE` and `REPAIR_ALL`.
- The `switch` in `press` sends them to a new private method, `repair(menu, player, frame, toFull)`.
- Like the other writing actions, they run after the write turn, the record check and `canUse`.

`repair` follows "Le regole della riparazione" in order:

1. **Needs.** `RepairRule.needs(menu.selection(), RepairRule.mounted(frame.state(), config.station.repairUnitFraction))`.
2. **Material and count.** The material is `RepairMaterial.scrap(server)`, matched with `stack.is(material)`. In creative (`getAbilities().instabuild`, never `isCreative()`), `available` is `Long.MAX_VALUE`. Otherwise it is `Payment.count`.
3. **`RepairRule.check`:**
   - `NO_TARGET`: `REFUSED`, no reply.
   - `FULL`: reply `NOT_NEEDED`, or `NONE_NEEDED` when the selection is `SELECT_ALL`; `REFUSED`.
   - `NO_MATERIAL`: reply `MISSING` with `plain("1")` and `RepairMaterial.nameArg(material)`; `REFUSED`.
4. **The write.** The plan comes from `RepairRule.one` (24) or `RepairRule.all` (25). One `updatePlaced` gives each slot in the plan its points with `Piece.repair`.
   - If the registry refuses, the method returns `FAILED` and takes nothing.
   - The `FAILED` reply comes from the existing tail of `press`, so there is exactly one reply.
5. **Only after a successful write:**
   - outside creative, `Payment.take(player, isMaterial, Math.toIntExact(plan.units()))` (ruling B11);
   - `FramePlacement.refreshView`;
   - one `FrameSounds.Sound.REPAIR` at `frame.position()`;
   - `DONE`, with no reply.

Each press re-reads the record. So a second menu on the same frame in the same tick sees the repaired pieces and pays nothing for nothing (Review Focus 1).

Javadoc changes in `StationActions`:
- the class Javadoc covers §5.8, repair through `RepairRule`/`Payment` and the three new replies;
- `press` step 3 now lists only painting and presets as ignored;
- `press` step 6 describes the steps of 24 and 25 (design M4 §5.6, §5.8, §19.4 choices 4, 5, 11, 14);
- `repair` has a numbered Javadoc;
- the `handled` Javadoc is updated.

### Other code

- **`station/RepairMaterial.nameArg(Item)`:**
  - If the key of `getDescriptionId()` passes `StationView.fits`, it returns `ReplyArg.translatable(key)`.
  - Otherwise it returns `ReplyArg.plain(BuiltInRegistries.ITEM.getKey(item).toString())`.
  - A null item gives NPE. The Javadoc explains why the id of a resolved material always fits.
  - One class-Javadoc paragraph is added.
- **`station/StationTexts`:** `NOT_NEEDED`, `NONE_NEEDED` and `MISSING` (`message.redstone_exoframes.station.not_needed|none_needed|missing`), appended to `KEYS`.
- **`lang/en_us.json` only** (ruling B12): three lines right after `station.lock.done`:
  - `"This piece needs no repair"`
  - `"No piece needs repair"`
  - `"You need: %s %s"`
- **`frame/FrameSounds`:** `REPAIR(SoundEvents.SMITHING_TABLE_USE, SoundSource.BLOCKS)`. The Javadoc table gains the repair row: at the frame's point, one sound per button even when several pieces are repaired, design M4 §5.17 (ruling B10).

### Follow-ups folded in from earlier reviews

- **Task 1's A3 (`client/StationLayout.replyLines`).** The cut second line is now `second.stripTrailing() + "..."`, and the Javadoc says so.
  - The test is the pinned expectation in the existing `StationLayoutTest.replyWrapsInTwoLinesClosedWithDots`, which becomes `"its owner can use..."` (it was `"its owner can use ..."`), with a comment.
  - No new `@Test`, so JUnit stays at 439.
- **Task 3's G1 (`gametest/RepairGameTests.paymentTakesHotbarThenInventoryThenOffhand`).** After phase 2, `Payment.take(a, iron, 99)` must return 2, empty slot 20 and the off hand, and leave the cursor at 5 and the head at 1. The Javadoc says so. The game-test count is unchanged.

### Docs

- **`core/station/StationAction.java:34`** (ruling B10): the class Javadoc said the 4b numbers "(riparare, verniciare, i preset)" are decoded and ignored until they have a handler. It now names only painting and presets (part 4b-2).
- **`docs/compat.md`:**
  - In "I pulsanti", the unhandled numbers are now "(verniciare, i preset)", and the flow names "il lucchetto o la riparazione (vedi sotto)".
  - A new sibling bullet, "**Riparare**", after "Il lucchetto e lo scudo", gives the server flow of 24 and 25, the three replies, `nameArg`, the payment order, the `REPAIR` sound, the re-read record and the eleven game tests.
  - In "La vista del telaio", the sentence "Hanno una risposta solo ..." now includes `not_needed`, `none_needed` and `missing`.

### Game tests (`gametest/RepairGameTests`): eleven new `add(tests,` lines

A is in survival unless said otherwise. A's frame has Scrap pieces with a maximum of 180 at the stated durabilities, and the ingots are in slot 0 unless said otherwise.

After every button the test checks:
- the record: the exact map of slot to durability (`assertDurabilities`);
- the presser's iron, `countInMainInventory` plus the off hand (`ingotsOf`);
- `menu.reply()`;
- the bench's sounds;
- `modMessages(player) == 0`.

Two helpers carry the last four checks: `assertAfter` and `assertNothingToRepair`.

| Test | What it checks |
|---|---|
| `oneUnitRepairsABrokenPiece` | Helmet 0, 1 ingot, 24 gives `DONE`: helmet 45, 0 ingots, `[REPAIR]`, no reply. Premise: before the press the summary's helmet is not `DAMAGED`. After the press it is `DAMAGED` in the same tick (see Concerns 1). |
| `repairAllFromBrokenTakesFourOfFive` | 25: helmet 180, 1 ingot left. |
| `repairAllWithTwoIngotsStopsAtNinety` | 25: helmet 90, 0 ingots. |
| `repairWithAllSelectedReachesThePiecesInOrder` | Six pieces at 0, 2 ingots; 7, then 24 on the next tick: 45/45/0/0/0/0 and one `REPAIR`. Next tick: the left arm becomes Industrial 100/240 through `updatePlaced`, 3 ingots, 24 gives 90/90/100/45/0/0 with 0 ingots and `[REPAIR, REPAIR]`. |
| `fullPiecesAnswerNotNeededOrNoneNeeded` | Helmet and torso at 180, 3 ingots. 24 gives `REFUSED` and reply 1 `NOT_NEEDED`. Next tick, 7 then 25 gives `REFUSED` and reply 2 `NONE_NEEDED`. Ingots stay at 3, no sounds. |
| `withoutMaterialAnswersMissing` | 24 gives `REFUSED` with `MISSING` (`plain("1")`, `translatable("item.minecraft.iron_ingot")`), serial 1. Next tick, 25 gives the same reply with serial 2. The helmet stays at 0. |
| `creativeRepairsForFree` | Creative, with the premise `view().free()`. 25: helmet 180, still 2 ingots, `[REPAIR]`. |
| `paymentGoesHotbarInventoryOffhandNeverCursor` | Helmet and torso at 0. Iron: 1 in slot 3, 2 in slot 12, 3 in the off hand, 5 on the station menu's cursor. 25 on the helmet: 180, slots 3 and 12 empty, off hand 2, cursor 5. Next tick: off hand emptied, 1, then 24 gives `REFUSED` with `MISSING`; the cursor still holds 5 and the torso stays at 0. |
| `refusedWriteAnswersFailedAndTakesNothing` | With `refusePlacedUpdates`, `StationActions.press(menu, a, 24)` gives `FAILED`, reply 1 `FAILED`, 2 ingots, helmet 0, no sound. |
| `cellOrEmptySlotSelectedGivesNoReply` | Industrial helmet 100/240 from the registry, a cell, 3 ingots. One tick each: 6 then 24; 1 then 25; 0 then 24; 7 then 25. Each gives `REFUSED`, no reply, 3 ingots, helmet 100, no sounds. |
| `twoMenusRepairingOneFramePayOnce` | Unlocked frame, helmet at 0; A and B (`OTHER_STAND`) each have 5 ingots and a menu. Same tick: A's 25 gives `DONE` (180, A has 1); B's 25 gives `REFUSED` with `NOT_NEEDED` (B keeps 5). One `REPAIR` in total. |

The class Javadoc is extended to cover the buttons, the replies and the per-button checks.

## Tests and results

All commands ran on the tree that was then committed (`e174972`). The only changes after the GREEN runs were `docs/compat.md` prose. After those I ran the full sequence below.

| Command | Result |
|---|---|
| `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` | `BUILD SUCCESSFUL in 37s` |
| JUnit count (the plan's loop) | 1.20.1-forge 439, 1.20.1-fabric 439, 1.21.1-fabric 439, 1.21.1-neoforge 439, all with 0 failures and 0 errors. That is the plan's 441 minus 2 (ruling B12), unchanged from Task 3. |
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_jars.sh` | `OK jars` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh` (2 min 49 s) | `OK 1.20.1-forge: 271 test obbligatori passati, nessun avviso fuori elenco`, and the same line for 1.20.1-fabric, 1.21.1-fabric and 1.21.1-neoforge |

Repair-material WARNs in `versions/<v>/build/gametest/server.log` of the final run, unchanged from Task 3:

| Variant | First-use WARN | Unusable-id WARN |
|---|---|---|
| 1.20.1-forge | 0 | 2 |
| 1.20.1-fabric | 1 | 2 |
| 1.21.1-fabric | 1 | 2 |
| 1.21.1-neoforge | 0 | 2 |

## TDD evidence

**RED, game tests (Step 3).** The tree had the eleven tests, the G1 lines and the Step 2 constants: the three keys in `StationTexts`/`KEYS`, `en_us.json` and `Sound.REPAIR`. `StationActions` was untouched. I ran `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh 1.21.1-neoforge`:
- the build compiled, so no B8 compile failure was involved;
- the server ran `271 GAME TESTS`;
- it reported `11 required tests failed :(`, and the script ended `FAIL 1.21.1-neoforge: Gradle e' uscito con 1`.

All eleven failed for the expected reason: 24 and 25 still gave `IGNORED`. From the log:
```
redstone_exoframes:full_pieces_answer_not_needed_or_none_needed failed ... button 24 of test-mock-player gave IGNORED, expected REFUSED
redstone_exoframes:without_material_answers_missing failed ... button 24 of test-mock-player gave IGNORED, expected REFUSED
redstone_exoframes:creative_repairs_for_free failed ... button 25 of test-mock-player gave IGNORED, expected DONE
redstone_exoframes:payment_goes_hotbar_inventory_offhand_never_cursor failed ... button 25 of test-mock-player gave IGNORED, expected DONE
redstone_exoframes:one_unit_repairs_a_broken_piece failed ... button 24 of test-mock-player gave IGNORED, expected DONE
redstone_exoframes:repair_with_all_selected_reaches_the_pieces_in_order failed ... button 24 of test-mock-player gave IGNORED, expected DONE
redstone_exoframes:refused_write_answers_failed_and_takes_nothing failed ... 24 with the write refused gave IGNORED
redstone_exoframes:repair_all_with_two_ingots_stops_at_ninety failed ... button 25 of test-mock-player gave IGNORED, expected DONE
redstone_exoframes:repair_all_from_broken_takes_four_of_five failed ... button 25 of test-mock-player gave IGNORED, expected DONE
redstone_exoframes:cell_or_empty_slot_selected_gives_no_reply failed ... button 24 of test-mock-player gave IGNORED, expected REFUSED
redstone_exoframes:two_menus_repairing_one_frame_pay_once failed ... button 25 of test-mock-player gave IGNORED, expected DONE
```
`paymentTakesHotbarThenInventoryThenOffhand`, with the G1 lines, passed in this run, because `Payment.take` already existed.

**RED, A3 (JUnit).** With only the expectation changed, I ran `./gradlew --console=plain :1.21.1-neoforge:test --tests 'com.toxineren.exoframes.client.StationLayoutTest'`. It exited 1: `StationLayoutTest > replyWrapsInTwoLinesClosedWithDots() FAILED`, `expected: <its owner can use...> but was: <its owner can use ...>`, `16 tests completed, 1 failed`.

**GREEN (Step 5).**
- After `StationActions`, `nameArg`, the `StationAction` Javadoc and the `stripTrailing` fix, `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh 1.21.1-neoforge` gave `All 271 required tests passed :)` and `OK 1.21.1-neoforge: 271 test obbligatori passati, nessun avviso fuori elenco`.
- The same `StationLayoutTest` command gave `BUILD SUCCESSFUL in 3s`, with the suite at `tests="16" failures="0" errors="0"`.

## Files changed (e174972)

- `src/main/java/com/toxineren/exoframes/station/StationActions.java`
- `src/main/java/com/toxineren/exoframes/station/RepairMaterial.java`
- `src/main/java/com/toxineren/exoframes/station/StationTexts.java`
- `src/main/java/com/toxineren/exoframes/frame/FrameSounds.java`
- `src/main/resources/assets/redstone_exoframes/lang/en_us.json`
- `src/main/java/com/toxineren/exoframes/gametest/RepairGameTests.java`
- `docs/compat.md`
- `src/main/java/com/toxineren/exoframes/client/StationLayout.java` (A3; not in the brief's `git add`)
- `src/test/java/com/toxineren/exoframes/client/StationLayoutTest.java` (A3; not in the brief's `git add`)
- `src/main/java/com/toxineren/exoframes/core/station/StationAction.java` (B10, one Javadoc sentence; not in the brief's `git add`)

## Deviations from the brief

1. **Three files outside the brief's `git add`, added by explicit path.**
   - `StationLayout.java` and `StationLayoutTest.java` carry the A3 fix that the dispatch assigns to this task.
   - `StationAction.java` carries one class-Javadoc sentence that this task made stale (ruling B10).
2. **`lang/it_it.json` is not touched**, because it no longer exists (ruling B12). The three keys are in `en_us.json` only.
3. **The A3 "test" is an updated expectation, not a new `@Test`**, so JUnit stays at the dispatch's 439.
4. **The summary check in `oneUnitRepairsABrokenPiece` uses a premise of "not `DAMAGED`", not "`BROKEN`"** (see Concerns 1).
5. **The commit subject is the brief's**, `station: ...`, although the commit also touches `client/`, `core/`, `frame/` and `gametest/`.

## Self-review

- **Scope.**
  - Exactly 11 new `add(tests,` lines: the file has 14, and 271 in total.
  - No new `@Test` methods.
  - No other deferred minors were pulled in (F1, F2, E2 stay deferred).
  - No `isCreative()` in new code.
  - `Payment.take` gets `Math.toIntExact(plan.units())` only outside creative, where `units <= available = count <= Integer.MAX_VALUE`.
- **Replies.**
  - `FAILED` comes from the existing tail of `press`, so it is serial 1, as the test expects.
  - `NO_TARGET` gives no reply.
  - `NONE_NEEDED` is used only with `SELECT_ALL`. With "Tutti" and a single repairable piece at the maximum, the reply is `none_needed`, as the plan says ("con la scelta 7").
- **Order (design §5.6, steps 6-9).**
  - Checks, then one `updatePlaced`, then take, then `refreshView`, then sound.
  - The `updatePlaced` lambda only calls `Piece.repair` on slots in the plan. The plan was built from the live state read in the same call on the server thread, so every slot still has its piece.
- **Style.**
  - Every changed line is at most 120 characters, counted in characters.
  - The added Java and JSON lines are ASCII apart from `§`; `compat.md` uses real accented letters, like the rest of the file.
  - The Javadoc is in Italian with ASCII apostrophes; identifiers and assertion messages are in English.
  - Comments cite only the design. "piano" in the new Javadoc is the name of `RepairRule.Plan`, as in Task 3.
  - No model, vendor or personal names.
  - `git diff --cached --check` was clean.
- **Fixed during self-review:**
  - two Javadoc lines over 120 characters (counted in characters);
  - one code line over 120;
  - the creative test's Javadoc cited §19.4 choice 8, which is about the client's widget, so it now cites §5.6 and §5.8;
  - the new compat.md bullet first claimed that the screen already applies `RepairRule` to the view. It does not yet: the widgets arrive later. I removed that clause.

## Concerns (observations, no known defect)

1. **The entity summary premise.** `GameTestKit.spawnFrame` does not set a summary. A freshly spawned frame entity has the bare summary until its first tick (`ExoframeEntity.alignToRecord`). So in the spawn tick the helmet is absent from the summary, not `BROKEN`.
   - The test asserts "not `DAMAGED`" before the press and `DAMAGED` right after it, in the same tick.
   - Only `refreshView` can produce `DAMAGED` there. Removing that call would fail the test, as it would with a `BROKEN` premise.
   - The premise also stays true if `spawnFrame` ever starts setting the summary.
2. **`nameArg`'s fallback branch is not exercised.** No vanilla item has a description key that fails `fits`.
   - The branch (the id as plain text) is reasoned in the Javadoc. `StationViewCodecTest` already covers the 100-character bound, including a 94-character block id whose key has exactly 100 characters (lines 119, 170, 195-199).
   - Testing it would need an item with a redefined key, or a new JUnit (the count is fixed at 439), so I left it.
3. **The screen does not send 24 or 25 yet**: the widgets come later in this part. A real client cannot reach the new code until then. Only the game tests prove it now, on all four variants.
4. **The `oneUnitRepairsABrokenPiece` premise message** reads "premise: before 24 the entity summary already has the helmet damaged". It fires only if the premise breaks.
