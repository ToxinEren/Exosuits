# Task 3 report: RepairRule, Piece.repair, the payment helper and the view that grows

Status: DONE (the concerns at the end are observations, with no known defect). Commit `f6036db` on m4-stazione (signed: one `gpgsig` header; both attribution lines; not pushed). BASE of the dispatch f758ba8; the coordinator's memory commit `6c4a1fa` (docs/memoria/LEGGIMI.md only) landed in between and is the parent of `f6036db`.

## What I implemented

- `core/station/RepairRule` (new, pure Java, `public final class`), exactly the API of "Tipi nuovi e cambiati":
  - `record Need(PieceSlot slot, int durability, int maxDurability, int unitPoints)`: the slot must not be null; max > 0; durability and unit points in [0, max].
  - `record Plan(Map<PieceSlot, Integer> points, long units, int reached, int belowMax)`: `points` copied into an unmodifiable `EnumMap`, so it keeps the `PieceSlot` order; every value must be > 0; the three counts must be >= 0.
  - `enum Check { NO_TARGET, FULL, NO_MATERIAL, READY }`.
  - `hasMaterial(Tier)`: true for `SCRAP` only.
  - `unitPoints(int max, double fraction)`: `max(1, round(max * fraction))` in `long`, capped at the maximum; `IllegalArgumentException` for max <= 0 and for a fraction outside [0, 1] or NaN.
  - `unitPoints(Piece, double)`: 0 for a tier without material. It checks the fraction either way.
  - `unitsToFull` rounds up and gives 0 when unit points are 0.
  - `mounted(FrameState, double)`: an unmodifiable map in `PieceSlot` order.
  - `needs(selection, mounted)`: the slot's piece for 0-5, nothing for 6, every mounted piece in `PieceSlot` order for 7; `IllegalArgumentException` outside [0, 7].
  - `check` (`NO_TARGET`, then `FULL`, then `NO_MATERIAL`, then `READY`) rejects a negative `available`.
  - `one` and `all` share one private loop. Units, `units x unit points` and the remaining material are `long`; each piece's points are `min(given x unit points, missing)`, narrowed to `int` only after the `min`. `reached` is the number of slots that receive points; `belowMax` counts repairable needs below the maximum.
  - `worst(Map<PieceSlot, Piece>)` walks `PieceSlot.values()` and compares cross products in `long` with strict `<`, so ties go to the earlier slot and a broken piece beats every other.
  - `kitPoints` is `min(unitPoints(max, fraction), missing)` for every tier.
  - Javadoc cites design M4 §5.8, §19.2 points 1 and 4, and §19.4 choices 4, 5, 7 and 11.
- `core/armor/Piece.repair(int points)` adds the points, summed in `long` and capped at the maximum, and returns the points actually added. A negative argument throws `IllegalArgumentException`.
- `core/station/StationView`:
  - `PieceInfo` gains a sixth component, `unitPoints`, which must lie in [0, maxDurability]. The five-argument constructor stays and puts 0.
  - The record becomes `(..., boolean free, String materialId, int materialCount, Optional<Reply> reply)`. `materialId` must not be null and must pass `fits` (the empty string does); `materialCount` must be >= 0. The nine-argument constructor stays and puts `""`, 0 and no reply; the ten-argument form is gone, and its callers (three in `StationViewCodecTest`, the codec's `read`, `withSelection`, `withReply`) now use the twelve-argument canonical constructor.
  - `of(...)` has a new nine-argument form taking `ToIntFunction<Piece> unitPoints, String materialId, int materialCount`. The six-argument `of` delegates to it with `piece -> 0`, `""` and 0.
  - `withSelection` and `withReply` copy the repair fields.
  - New `repairNeeds()`: `RepairRule.needs(selection, ...)` built from the pieces' `PieceInfo`.
  - The class Javadoc now describes the repair fields, and says that dyes and presets come with 4b-2.
- `station/StationViewCodec`:
  - Each piece's unit points are a `writeVarInt` after the secondary colour.
  - After the selection come the material id, as `writeUtf(id, MAX_TEXT)` read back with `readUtf(MAX_TEXT)`, and the count as a varint; the reply follows.
  - The Javadoc gives the largest view as 636 bytes, under the 650 of §19.3 and under the kilobyte. This was measured: the test asserts exactly 636.
- `frame/Payment` (new, `public final class` next to `Handouts`):
  - `count(ServerPlayer, Predicate<ItemStack>)` sums the matching stacks in long, saturated at `Integer.MAX_VALUE`.
  - `take(ServerPlayer, Predicate<ItemStack>, int amount)` takes up to `amount` and returns how many it took. It calls `inventory.setChanged()` when it took something, and throws `IllegalArgumentException` for a negative amount.
  - Both read the stacks in the cell swap's order: `inventory.items` 0-35 (hotbar 0-8, then inventory 9-35), then `inventory.offhand.get(0)`. Never the cursor, never the armour slots, never `clearOrCountMatchingItems`; the Javadoc says so and cites design M4 §19.4 choice 14.
- `station/StationMenu.viewFor` passes three repair inputs to the nine-argument `of`, then calls `.withReply(reply)` as before:
  - the unit points, through `RepairRule.unitPoints(piece, config.station.repairUnitFraction)`;
  - the material id, `BuiltInRegistries.ITEM.getKey(RepairMaterial.scrap(player.getServer())).toString()`;
  - the count, `Payment.count(player, stack -> stack.is(material))`.
  The Javadoc covers the repair data and says that a change of the count re-sends the view.
- `gametest/GameTestKit`:
  - New `static final class Bench`, moved from `StationActionGameTests`, with `MAIN` (3,1,3), `STAND` (3.5,1,5.5) and `OTHER_STAND` (2.5,1,5.5). All its fields and methods are package-private.
  - Ruling B9: `cleanUp` now also empties `player.inventoryMenu`'s cursor, before `clearContent`. `removeStationAndFrames` already empties the cursor of any open non-inventory menu before closing it.
  - New `assertPress`, `withPieces`, `placedRecord` and `modMessages` (`int`, moved verbatim).
  - Ruling B10: the class Javadoc names `RepairGameTests` (part 4b-1) and says that `Bench` and the four helpers live there because `StationActionGameTests`, `StationMenuGameTests` and `RepairGameTests` use them.
- `gametest/StationActionGameTests` now takes the bench and the helpers from `GameTestKit`:
  - Its own constants, `assertPress`, `withPieces`, `record`, `modMessages` and `Bench` are gone, along with nine unused imports.
  - `record(...)` calls became `placedRecord(...)`, and `OTHER_STAND`/`STAND` became `Bench.OTHER_STAND`/`Bench.STAND`.
  - The class Javadoc links the bench's constants.
  No test body changed otherwise.
- `gametest/StationMenuGameTests`:
  - `helmetAndTorso(p)` became `withPieces(p, PieceSlot.HELMET, PieceSlot.TORSO)` (two uses), and its private `placedRecord` and `helmetAndTorso` are gone.
  - `openingCarriesTheFrameView` builds its expected view with the nine-argument `of`: `RepairRule.unitPoints` with the config's fraction, `"minecraft:iron_ingot"` and count 0. Per ruling B7 its premise uses the six-argument `PieceInfo` with 45. Its Javadoc says so.
- `gametest/RepairGameTests` (two new `add(tests,` lines):
  - `viewCountsTheMaterialWithTheOffhand`, exactly as the brief describes. The opening view gives unit points 45/45/0, `minecraft:iron_ingot` and a count of 6. A tick after 5 ingots go on the cursor, the count is still 6 and `viewsSent` is still 0. A tick after the off hand is emptied, the count is 3 and `viewsSent` is 1.
  - `paymentTakesHotbarThenInventoryThenOffhand`, as the brief describes, with one extra step (see "Deviations").
  - The class Javadoc now covers the view and the payment.
- `docs/compat.md`, the "La vista del telaio" entry. See "Deviations".

## Tests and results

Every command below ran on the committed tree. I ran the whole sequence again after my last edit, a Javadoc-only change in `RepairRule`.

| Command | Result |
|---|---|
| `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` | `BUILD SUCCESSFUL in 38s`. compileJava and test ran on all four variants. |
| JUnit count (the plan's loop) | 1.20.1-forge 439, 1.20.1-fabric 439, 1.21.1-fabric 439, 1.21.1-neoforge 439. That is 421 + 18; the plan's 441 minus the 2 of ruling B12. |
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_jars.sh` | `OK jars` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `bash tools/run_gametests.sh` (2 min 53 s) | `OK 1.20.1-forge: 260 test obbligatori passati, nessun avviso fuori elenco`, and the same line for 1.20.1-fabric, 1.21.1-fabric and 1.21.1-neoforge |

New JUnit per class on 1.21.1-neoforge, with 0 failures and 0 errors in each:
- `RepairRuleTest`: 13.
- `PieceConditionTest`: 10, of which 3 are new.
- `StationViewTest`: 11, of which 1 is new (`ofCarriesUnitPointsMaterialAndCount`).
- `StationViewCodecTest`: 6, of which 1 is new (`roundTripsTheRepairFields`); `fullViewStaysUnderAKilobyte` is renamed, see "Deviations".

Repair-material WARNs in `versions/<v>/build/gametest/server.log` of the final run. From this task on, every station opening calls `RepairMaterial.scrap`, and the counts are still exact:

| Variant | First-use WARN | Unusable-id WARN |
|---|---|---|
| 1.20.1-forge | 0 | 2 |
| 1.20.1-fabric | 1 | 2 |
| 1.21.1-fabric | 1 | 2 |
| 1.21.1-neoforge | 0 | 2 |

## TDD evidence

**RED 1 (Step 2).** I ran `./gradlew --console=plain :1.21.1-neoforge:test` with only the four test files changed. It exited 1 with `BUILD FAILED in 6s`: `:1.21.1-neoforge:compileJava UP-TO-DATE`, `:1.21.1-neoforge:compileTestJava FAILED`.
```
RepairRuleTest.java:57: error: package RepairRule does not exist
    private static List<RepairRule.Need> needs(int selection, FrameState state) {
RepairRuleTest.java:63: error: package RepairRule does not exist
StationViewCodecTest.java:44: error: constructor PieceInfo in record PieceInfo cannot be applied to given types;
StationViewCodecTest.java:53: error: no suitable constructor found for StationView(Map<PieceSlot,PieceInfo>,Optional<CellInfo>,boolean,boolean,boolean,boolean,int,boolean,boolean,String,int,Optional<Reply>)
```
javac hit its limit of 100 errors. This was expected: the compile stops on `RepairRule`, the six-argument `PieceInfo` and the twelve-argument `StationView`, none of which existed yet.

**GREEN 1 (Step 3).** The same command, after `RepairRule`, `Piece.repair`, the view and the codec, gave `BUILD SUCCESSFUL in 11s` and 439 JUnit. `RepairRuleTest` had 13 tests and 0 failures, and the 636-byte assertion passed.

**RED 2 (Step 5).** First the `Bench` move alone: `./gradlew --console=plain :1.21.1-neoforge:compileJava` gave `BUILD SUCCESSFUL`. So the refactor compiled, and the next failure could not come from it. With the two new game tests and the new expectation in `openingCarriesTheFrameView`, `./gradlew --console=plain :1.21.1-neoforge:build` exited 1 with `BUILD FAILED in 2s` and `:1.21.1-neoforge:compileJava FAILED`. All four errors are the new symbol, as ruling B8 allows:
```
RepairGameTests.java:13: error: cannot find symbol
import com.toxineren.exoframes.frame.Payment;
RepairGameTests.java:149: error: cannot find symbol
            int counted = Payment.count(a, iron);
RepairGameTests.java:151: error: cannot find symbol
            int taken = Payment.take(a, iron, 5);
RepairGameTests.java:163: error: cannot find symbol
            taken = Payment.take(a, iron, 3);
```

**GREEN 2 (Steps 6 and 7).** After `Payment` and `viewFor`:
- `./gradlew --console=plain :1.21.1-neoforge:build` gave `BUILD SUCCESSFUL in 11s` and 439 JUnit.
- `bash tools/run_gametests.sh 1.21.1-neoforge` gave `All 260 required tests passed :)` and `OK 1.21.1-neoforge: 260 test obbligatori passati, nessun avviso fuori elenco`.

## Files changed (f6036db)

- `src/main/java/com/toxineren/exoframes/core/station/RepairRule.java` (new)
- `src/main/java/com/toxineren/exoframes/core/armor/Piece.java`
- `src/main/java/com/toxineren/exoframes/core/station/StationView.java`
- `src/main/java/com/toxineren/exoframes/station/StationViewCodec.java`
- `src/main/java/com/toxineren/exoframes/station/StationMenu.java`
- `src/main/java/com/toxineren/exoframes/frame/Payment.java` (new)
- `src/main/java/com/toxineren/exoframes/gametest/GameTestKit.java`
- `src/main/java/com/toxineren/exoframes/gametest/StationActionGameTests.java`
- `src/main/java/com/toxineren/exoframes/gametest/StationMenuGameTests.java`
- `src/main/java/com/toxineren/exoframes/gametest/RepairGameTests.java`
- `src/test/java/com/toxineren/exoframes/core/station/RepairRuleTest.java` (new)
- `src/test/java/com/toxineren/exoframes/core/armor/PieceConditionTest.java`
- `src/test/java/com/toxineren/exoframes/core/station/StationViewTest.java`
- `src/test/java/com/toxineren/exoframes/station/StationViewCodecTest.java`
- `docs/compat.md` (not in the brief's `git add`; see below)

## Deviations from the brief

1. **`docs/compat.md`** is not in the brief's `git add` list, and Decision 3 names Tasks 1, 2, 4 and 6. But this task made its line 278 ("La vista del telaio") untrue: it listed the view's fields without the repair data and said the largest view takes 500 bytes. I fixed that entry in place, following the rule that documents stay true at every task:
   - each piece's unit points, via `RepairRule` and the server's `station.repairUnitFraction`;
   - `materialId` and `materialCount`, via `RepairMaterial.scrap` and `Payment.count`, with the payment order and design M4 §19.4 choices 9 and 14;
   - the codec's strings and the 636 bytes, under the 650 of §19.3;
   - the count is now rebuilt from the inventory.
   I added the file to the commit by its explicit path.
2. **`paymentTakesHotbarThenInventoryThenOffhand` has one more step than the brief.** With the brief's numbers (2 + 2 + 2, take 5), hotbar-before-inventory and inventory-before-hotbar leave the same final state. Those numbers only prove that the off hand is taken last and that the cursor and the head are never taken. So after the brief's assertions, the test puts 2 ingots back in slots 2 and 20 and takes 3. Slot 2 must be empty, slot 20 must hold 1 and the off hand 1, and that proves the hotbar goes first. The test count is unchanged.
3. **More assertions inside tests the brief names, with no new test methods:**
   - `ofCarriesUnitPointsMaterialAndCount` also checks that `withSelection` and `withReply` keep the unit points, the id and the count. `viewFor` ends in `.withReply`, so this matters.
   - The same test checks that the six-argument `of` gives 0, `""` and 0, and that a null id throws `NullPointerException`.
   - `roundTripsTheRepairFields` also forges a 101-character material id and checks that the reader throws `DecoderException`, the cap shared by writer and reader. The test class Javadoc states that cap.
   - `RepairRuleTest` checks that `needs` and `check` reject an out-of-range selection and a negative `available`, and that a piece at the maximum is skipped by `one`.
4. **`StationViewCodecTest.fullViewStaysUnderAKilobyte` is renamed `largestViewStaysWithinItsBudget`.** Its main assertion is now the §19.3 budget: `size <= 650`, plus `assertEquals(636, size)`, the Javadoc's figure, and a read-back of `largest`. That follows Task 1's deferred minor B2. It still checks the full view under 1024 bytes.

## Self-review

- **Scope.** The 18 new `@Test` methods are exactly the brief's. There are 2 new `add(tests,` lines, for 260. The JUnit total is 439, as ruling B12 gives. No test body in `StationActionGameTests` changed beyond the helper names. `assertPress`, `withPieces`, `placedRecord` and `modMessages` behave as before.
- **Style.**
  - Every line is at most 120 characters, measured in characters.
  - The Java sources are ASCII apart from `§`. The accented id in `StationViewTest` is built as `"minecraft:" + (char) 0xE8`, which avoids the tool-parameter escape trap.
  - The Javadoc is in Italian with ASCII apostrophes; identifiers, exceptions and messages are in English.
  - Comments cite only the design. The word "piano" appears only as the Italian name of `RepairRule.Plan`, never for the plan document.
  - `git diff --cached --check` is clean, and the added lines name no model, vendor or person.
- **Fixed during self-review:**
  - three Javadoc lines over 120 characters;
  - the `Check.NO_TARGET` Javadoc wording;
  - a whole-paragraph reflow of `GameTestKit`'s class list, replaced by a minimal edit;
  - `assertPlan` in `RepairRuleTest` first compared the slot order against `Map.of`'s unspecified iteration order. It now compares against the keys sorted in `PieceSlot` order.
- **Behaviour change, by design (§19.4 choice 9):** the view now depends on the viewer's inventory. With the screen open, any change to the material count sends a new view, which rebuilds the preview through `StationScreen.refresh`. No existing `viewsSent()` assertion changed: none of those tests moves iron into or out of the counted slots while a menu is open. `quickMoveSwapsInventoryAndHotbar` moves 3 ingots between two counted slots, so the total stays the same.

## Concerns (observations)

1. **`StationMenuGameTests` keeps its own `modMessages`.** It is private and returns `List<TranslatableContents>`, and it shadows the static import of `GameTestKit.modMessages`, which returns `int`. Design §19.4 choice 15 names only `record`/`placedRecord` and `withPieces`/`helmetAndTorso` as the duplicates to merge, and Decision 5 does not give `modMessages` a return type. So I moved `StationActionGameTests`' `int` version verbatim and left the list version in place. The two methods share a name with different return types; whether to merge them (for example the list version in the kit, with `.size()` at five call sites in `StationActionGameTests`) is the reviewer's call.
2. **`StationMenuGameTests` keeps its own `MAIN`, `STAND` and `OTHER_STAND`.** They have the same values as `Bench`'s, and its tests do not use `Bench`. This is unchanged: it is not one of the named duplicates.
3. **`Bench`'s internal state is package-private too** (`lastScheduled`, `cleaned`, `players`, `frames`, `sounds`, `side`, `helper`, and `join`), because the plan says "campi e metodi package-private".
4. **The stored ids are never compared at runtime.** `viewFor` sends `BuiltInRegistries.ITEM.getKey(material).toString()`. For a configured id that resolves, this is the same id; for the fallback it is `minecraft:iron_ingot`. Both pass `fits`, because config validation allows at most 94 characters of `[a-z0-9_.-]`, `:` and `[a-z0-9_./-]`.
5. **The Fabric hook is still not proven here.** On the Fabric game-test servers the first-use WARN still appears exactly once (see the table), now possibly from the first station a test opens rather than from `repairMaterialFallsBackToIron`. The allowlist's producer field already names both. The Fabric hook itself remains for Task 7's dedicated server.
