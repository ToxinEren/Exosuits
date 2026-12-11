# Task 3 review A: spec compliance and code quality

Range: base f758ba8, head f6036db (Task 3's commit; the coordinator's 6c4a1fa, docs/memoria only, excluded by path).
Read: the reviewer prompt, the brief, the dispatch (rulings B12, B7, B9, B10, B11, Task 1's B2, B8), contesto-comune.md,
the implementer's report, the whole diff, design §19 in full plus §5.5, §5.6, §5.8 and §15, and the touched files at
HEAD (`StationMenu`, `RepairMaterial`, `CellSwap`, `ConfigValidation`, `Piece`, `Tier`, `StationScreen.refresh`,
`GameTestKit`, `StationMenuGameTests`, `tools/run_gametests.sh`). Read-only: no Gradle, client, game tests or server
run. The only project script run was the static `bash tools/check_sources.sh`; everything else was read-only
inspection (git, grep, a line-length scan). `git status` is clean before and after.

### Spec Compliance (Verdict: compliant)

Every requirement of the brief and of §19 for this task is present. Each item was checked against the code at HEAD.

- **`RepairRule`** (`core/station/RepairRule.java`, pure Java: imports `java.util` and `core` only):
  - `unitPoints(int, double)` (:119) is `min(max(1, round(max * fraction)), max)` in `long`: 45/90/130/163/200 for
    180/360/520/650/800, at least 1, never above the maximum. It throws IAE for a maximum <= 0 and for a fraction
    outside [0, 1] or NaN (`!(f >= 0 && f <= 1)`).
  - `hasMaterial` (:107) is true for `SCRAP` only. `unitPoints(Piece, double)` (:135) gives 0 for other tiers and
    checks the fraction either way.
  - `unitsToFull` (:148) is a ceiling in `long`, and 0 when the unit is worth 0.
  - `mounted` (:165) and `needs` (:183): 0-5 give the slot's piece if mounted, 6 none, 7 every mounted piece in
    `PieceSlot` order (non-repairable ones included, with 0); IAE outside [0, 7].
  - `check` (:215) looks at NO_TARGET, then FULL, then NO_MATERIAL (`available == 0`), then READY.
  - `one` and `all` share `plan` (:299):
    - Units, `given * unitPoints` and the remaining material are `long`.
    - A piece gets `min(given * unitPoints, missing)`, narrowed to `int` only after the `min`, so points are capped at
      the missing points.
    - `reached` is the number of slots that receive points, and `belowMax` the repairable needs below the maximum.
    - `Plan` copies its points into an unmodifiable `EnumMap` (slot order) and rejects non-positive values.
  - `worst` (:270) walks `PieceSlot.values()` with a strict `<` on `long` cross products (`lowerShare`, :322): ties go
    to the earlier slot, a broken piece beats any other, and the result is empty when nothing is below the maximum.
    Every tier is a candidate.
  - `kitPoints` (:293) is `min(unitPoints(max, fraction), missing)` for every tier.
- **`Piece.repair`** (`core/armor/Piece.java:82`): `(int) min((long) durability + points, max)`. It returns the points
  actually added and throws IAE for a negative argument.
- **`StationView`**:
  - `PieceInfo` has six components with `unitPoints` in [0, max], and the five-argument constructor gives 0.
  - The record is now `(..., free, String materialId, int materialCount, Optional<Reply> reply)`:
    - `materialId` must be non-null and pass `fits` (the empty string does).
    - `materialCount` must be >= 0.
    - The nine-argument constructor gives `""`, 0 and no reply.
  - The nine-argument `of` (:254) is new; the six-argument `of` delegates with `piece -> 0`, `""`, 0.
  - `withSelection` and `withReply` copy the new fields, and `repairNeeds()` (:299) feeds `RepairRule.needs`.
- **`StationViewCodec`**:
  - Each piece's unit points are a varint after the secondary colour (:75).
  - After the selection come `writeUtf(id, MAX_TEXT)` (:87) and the count, with `readUtf(MAX_TEXT)` (:124) on the
    read side; then the reply.
  - I recomputed the Javadoc's 636 bytes (:22) as Task 1's 500 + 6 x 5 (unit-point varints) + 101 (id) + 5 (count).
    "industrial" is the longest tier id (`Tier.java:6`).
  - `StationViewCodecTest.java:128-129` asserts `size <= 650` and exactly 636 (B2).
- **`Payment`** (`frame/Payment.java`):
  - `payable` (:78) reads `inventory.items` 0-35, then `offhand.get(0)`. That is `CellSwap.java:86-89`'s order:
    hotbar, inventory, off hand.
  - Never the cursor or the armour slots, and no `clearOrCountMatchingItems`. The Javadoc says so and cites §19.4
    choice 14.
  - `count` (:32) sums in `long`, saturated at `Integer.MAX_VALUE`.
  - `take` (:53) takes up to `amount`, returns the number taken, calls `setChanged()` when it took something, and
    throws IAE for a negative amount.
- **`viewFor`** (`StationMenu.java:214-224`):
  - It passes `RepairMaterial.scrap(player.getServer())`, `config.station.repairUnitFraction` through
    `RepairRule.unitPoints`, `BuiltInRegistries.ITEM.getKey(material)` and `Payment.count(player, stack ->
    stack.is(material))`.
  - It is the only production builder of a view. `git grep` over `src/main` (game tests excluded) finds only `viewFor`
    (nine-argument `of`), the codec (six-argument `PieceInfo`, twelve-argument constructor), and `of`, `withSelection`
    and `withReply` themselves, all with the long forms. No caller silently keeps a short form.
  - The id always fits: the config allows at most 94 characters of `[a-z0-9_.-]:[a-z0-9_./-]`
    (`ConfigValidation.java:401`), and an unusable id falls back to iron.
- **Bench move and merged helpers** (Decision 5, §19.4 choice 15):
  - `GameTestKit.Bench` is `static final`, with `MAIN` (3,1,3), `STAND` (3.5,1,5.5) and `OTHER_STAND` (2.5,1,5.5), and
    package-private fields and methods.
  - `withPieces`, `placedRecord`, `assertPress` and `modMessages` are in `GameTestKit`.
  - `StationActionGameTests` changed only `record(` to `placedRecord(` and the two `Bench.` qualifications. No
    unqualified `MAIN`/`STAND`/`OTHER_STAND` remain, and `GameTestKit` has no top-level field of those names that
    could be picked up silently.
  - In `StationMenuGameTests`, `helmetAndTorso(p)` became `withPieces(p, HELMET, TORSO)` (two uses), and its own
    `placedRecord` and `helmetAndTorso` are gone. `modMessages` is the one exception; see F1.
- **Tests**:
  - **The 18 new JUnit cases** carry the brief's values:
    - `RepairRuleTest`: 13 cases.
    - `PieceConditionTest`: 3.
    - `StationViewTest.ofCarriesUnitPointsMaterialAndCount`: needs for 0, 6 and 7; rejection of -1/181 points, a
      negative count, a 101-character id and an "e grave".
    - `StationViewCodecTest.roundTripsTheRepairFields`: 0, 45 and MAX points; a 94-character id; counts 0 and MAX;
      with and without a reply; plus a forged 101-character id read back as `DecoderException`.
  - **The two game tests** follow the brief:
    - `viewCountsTheMaterialWithTheOffhand`: 45/45/0, iron, 6; with the cursor, still 6 and 0 views; with the off hand
      emptied, 3 and 1 view.
    - `paymentTakesHotbarThenInventoryThenOffhand` (`RepairGameTests.java:136`) has the brief's step. Its extra step
      (:163) proves hotbar before inventory, and with the first step the whole order H, I, O is pinned.
  - **The tests can fail.** For example:
    - an `int` product in `plan` makes `Plan` throw in `largeDurabilitiesDoNotOverflow`;
    - a `double` comparison in `worst` ties and picks the helmet (the test's own premise asserts the two doubles are
      equal);
    - counting the cursor (as `clearOrCountMatchingItems` does, design §19.4 choice 14) or the head would make
      the count differ from 6;
    - counting the cursor would send a view at `then(1)` (:114);
    - an `int` sum in `Piece.repair` goes negative.
- **Renamed test**: `fullViewStaysUnderAKilobyte` became `largestViewStaysWithinItsBudget`, and the name now matches
  the main assertion (the §19.3 budget). It still checks the full view under 1024 bytes. The old name survives only in
  historical plan text (`2026-11-19-m4a1-il-banco.md:346`, Task 1's section of the 4b-1 plan), with no tool or doc
  depending on it.
- **Counts**:
  - JUnit is 439 on all four variants (the plan's loop over the XML, 0 failures and 0 errors). `@Test` went from 421
    to 439, with no parameterized tests.
  - Game tests: `^\s*add\(tests,` gives 260 (258 + 2), and all four `build/gametest/server.log` files say "All 260
    required tests passed". There are no duplicate test names.
  - The WARN counts are first-use 0/1/1/0 and unusable-id 2 on each variant.
- **Rulings**:
  - B12: no text key added, and JUnit is 439.
  - B7: `openingCarriesTheFrameView`'s premise uses the six-argument `PieceInfo` with 45, and the expected view uses
    the nine-argument `of` with the config fraction, `"minecraft:iron_ingot"` and 0.
  - B9: `cleanUp` empties `inventoryMenu`'s cursor (`GameTestKit.java:1186`). `removeStationAndFrames` empties any
    other open menu's cursor before closing it.
  - B10: the class Javadoc names `RepairGameTests` and the three classes (`GameTestKit.java:93-96`).
  - B11: at this task it is types only (`Plan.units` is `long`, `take(..., int)`). The `toIntExact` is Task 4's.
  - B2: see the codec item above.
  - B8: RED 2 stopped on `Payment` only, per the report (see "Cannot verify").
- **Docs**: `docs/compat.md:278` ("La vista del telaio") is true of the code. It covers the unit points (0 without a
  material), `materialId`/`materialCount` via `RepairMaterial.scrap`/`Payment.count` with the payment order, the
  material id under the same 100-character cap, the 636 bytes, and the count rebuilt from the inventory. The
  repair-material entry (:185-192) is still true: the first-use WARN is still once per Fabric variant, now possibly
  from the first station a test opens. Editing compat.md outside the brief's list follows Decision 3's rule (documents
  true at every task).
- **Project rules**:
  - The Javadoc is Italian with ASCII apostrophes and cites the design (M4 §5.8, §19.2 points 1/2/4, §19.4 choices 4,
    5, 7, 9, 10, 11, 14, 15). The citations match the cited paragraphs.
  - "piano" appears only as the Italian name of `RepairRule.Plan`.
  - No model or vendor names and no personal data appear in the added lines.
  - The changed .java files are ASCII except `§`, at most 120 columns (counted by code point).
  - `bash tools/check_sources.sh` gives `OK sources` (re-run; rule 1c holds through `RepairRuleTest`).
  - The commit is signed, carries the brief's subject and both attribution lines, and adds `docs/compat.md` by path.

### Issues

**Critical**: none.

**Important**: none.

**Minor** (non-blocking):

- **F1. Minor. Two `modMessages` helpers with one name and two return types.**
  - Where: `GameTestKit.java:904-919` (`int`) and `StationMenuGameTests.java:1088-1098` (private
    `List<TranslatableContents>`, same filter). The class-level copy shadows the static import, and its callers (:298,
    :338-339, :347-348, :520, :976, :987-988) use `.size()`, `.isEmpty()` and the list.
  - The `GameTestKit` class Javadoc (:93-96) says the four helpers live there because `StationActionGameTests`,
    `StationMenuGameTests` and `RepairGameTests` use them. Today `modMessages` and `assertPress` are used by
    `StationActionGameTests` only.
  - `StationActionGameTests.java:55` ("Come in `StationMenuGameTests`, sul banco dei test della stazione (`Bench`)")
    reads as if `StationMenuGameTests` used the bench. It does not.
  - Scenario: a later task (4 or 6) needs the mod's messages in `RepairGameTests` or `RepairKitGameTests`. It finds
    two helpers with the same filter and the same name, one counting and one listing. One filter kept in two copies
    drifts: a future change to it lands in one copy only. Nothing breaks today: the shadowing is legal, and removing
    either copy is a compile error, not a silent change.
  - Fix (the implementer left it to the reviewer; this is the reviewer's call):
    - Keep one helper in `GameTestKit` returning `List<TranslatableContents>`, with the richer Javadoc of
      `StationMenuGameTests`.
    - Delete `StationMenuGameTests.java:1083-1098`.
    - Use `modMessages(x).size()` at `StationActionGameTests.java:222, 226, 227, 596, 625`.
    - In the same edit, make `GameTestKit.java:93-96` say which helper serves which class, or just "li usano piu'
      classi dei test della stazione". Make `StationActionGameTests.java:55` say "come in `StationMenuGameTests`, la
      stazione ..." without implying the bench there.
  - If churn in the existing tests is not wanted now, rename the kit's version (`modMessageCount`) instead. Either way,
    fix it now or defer it, at the coordinator's choice.
- **F2. Minor. `StationMenu.broadcastChanges` Javadoc not updated** (`StationMenu.java:385-393`).
  - It still says the view is "rifatta dal record ... con la scelta e l'ultima risposta del menu", and that frame
    changes and new replies make it go out. Since this task, the view also carries the viewer's material count
    (`Payment.count`), and a change of that count sends a view too, by design (§19.4 choice 9).
  - `viewFor` (:211-212) and `docs/compat.md:278` ("e il conto del materiale dall'inventario") were updated; this
    Javadoc, their source-level twin, was not.
  - Scenario: with the screen open, a player picks an iron stack up onto the cursor and puts it back. The count drops
    and rises, and each change sends a `station_view` (two packets, and `viewsSent` +2). Someone reading
    `broadcastChanges` to explain the extra packets, or a `viewsSent()` assertion in a later test that pays iron while
    a menu is open (the repair buttons, design §5.8), finds nothing here that predicts them.
  - Fix: one clause, for example "rifatta dal record e dall'inventario di chi ha aperto il menu (il conto del
    materiale, design M4 §19.4, scelta 9)", and "ogni cambio del telaio ..., del conto del materiale e ogni risposta
    nuova".
  - Optional, and it can wait for Task 8's reread of compat.md: the two new game tests
    (`viewCountsTheMaterialWithTheOffhand`, `paymentTakesHotbarThenInventoryThenOffhand`) are not yet named in
    compat.md as the proof of the count and of the payment order. That is an omission, not an untrue line.

### Cannot verify

- **Gradle, JUnit and game tests (not re-run, per the rules).** Evidence read instead:
  - The `test-results` XML gives 439 tests on each variant, with 0 failures and errors. `RepairRuleTest` has 13 and
    is stamped 18:17:57 to 18:18:24.
  - The four `build/gametest/server.log` files say "All 260 required tests passed" at 18:21-18:22.
  - Every file in the commit was last modified at or before 18:17:19 (`RepairRule.java`, Javadoc only per the
    report), before both runs. The commit was at 18:23. So the runs very likely saw the committed tree, but I cannot
    prove it byte for byte.
- **Not re-run**: `check_jars.sh`, `check_data.sh`, `check_art.sh`, the `arm_measure.sh` and `client_shot.sh`
  self-tests, and the full four-variant build. These rest on the report. `check_sources.sh` was re-run: `OK sources`.
- **The TDD RED steps**: RED 1 stops on `RepairRule` and the new constructors; RED 2 stops on `Payment` only (B8).
  Both are in the report only.
- **The real client**: the view is now resent whenever the material count changes. On the client,
  `StationScreen.refresh` (:391-399) only rebuilds the preview's suit view and the frame panel's icons, and the drag
  angle and the reply clock (`see` only restarts on a new serial) persist. That is read, not seen running.
- **javap**: no cached jar was needed. The four variants compiled `Inventory.items`/`offhand`, `writeUtf(String, int)`
  and `readUtf(int)`, and the reader's 101-character rejection is proven by the JUnit on all four.

### Assessment (Task quality: Approved)

The work is complete, correct and well tested.

- `RepairRule` is small, pure and exhaustive about overflow. The cast comes after the `min`, products are in `long`,
  and the comparison is a strict `<` on `long` cross products, each pinned by a test that fails under the naive
  version.
- The view, codec and budget are consistent with design §19.3, and the 636 figure is asserted exactly.
- `Payment` follows choice 14 to the letter, and its game test now pins the full order H, I, O, not just "off hand
  last". That deviation from the brief improves on it.
- The `Bench` move changed no test body beyond helper names.

F1 and F2 are Minor and non-blocking: F1 is test-helper hygiene, and F2 is one stale Javadoc clause. The
coordinator can have them fixed now or defer them.

The report's other concerns are accepted as is:

- `StationMenuGameTests` keeps its own `MAIN`/`STAND`/`OTHER_STAND`. They are not a §15 duplicate, and that class
  does not use the bench.
- `Bench` internals are package-private, as the plan says ("campi e metodi package-private").
- The material id is never compared at runtime, and it always fits (94-character validation, iron fallback).
- The Fabric start hook is left to the dedicated server of Task 7.
- One wording note, not an issue: compat.md's "contate da `Payment.count` come il server le prende" describes
  `Payment.take`'s order. Buttons 24/25 are still `IGNORED` at this commit, and Task 4 makes the sentence literally
  true.
