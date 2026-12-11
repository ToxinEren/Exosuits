# Task 3, review B: items, repair points and the station view

Range f758ba8..f6036db (the coordinator's 6c4a1fa excluded), branch m4-stazione. Read-only: no edits to the checkout,
no git state changes, scratch only outside the checkout, in the session's scratch directory. Nothing heavy was run
(no Gradle, client, game tests or server): javap on the cached mapped jars (1.20.1, 1.21.1, Forge 1.20.1 sources,
NeoForge 1.21.1) and the build outputs already on disk. Paths are relative to the mod's package root, tests under `test/`, as in the plan.

### Verdict

**Approved.** No path in this task can lose or duplicate an item or a repair point, or break the station view, in a
plausible case.

- `frame/Payment` reads exactly the 36 `items` and then the off hand. It touches no armour and no menu, so neither
  cursor. `count` and `take` walk one shared list, so the view shows what `take` can take.
- `RepairRule` never plans more units than are available, and never gives a piece more points than it is missing. Its
  sums and products are in `long`, and `READY` always buys at least one point, so nothing is paid for nothing.
  `Piece.repair` sums in `long` and returns the points it really added.
- The codec is symmetric. The largest view is exactly 636 bytes; I counted it by hand and the test asserts the same.
  `viewFor` is the only server producer of a view, and none of its new throws can happen with a validated config
  (barring the Forge 1.20.1 alias case under Cannot verify).
- Ruling B9 holds: the bench's cleanup empties every cursor.

There are no Critical or Important issues. There is one Minor issue, a test gap: `take` is never asked for more than
the player has.

### Checks with evidence

**A. Payment against the real inventory**

1. **Which stacks.** `frame/Payment.java:78-82` copies `inventory.items` and appends `inventory.offhand.get(0)`.
   javap of `Inventory.<init>` on 1.20.1 and on 1.21.1:
   - `items` has 36 slots, `armor` 4, `offhand` 1, all three `public final`.
   - So the list is the hotbar (0-8), the main inventory (9-35), then the off hand.
   - The armour is never read. `Payment` names no menu, so neither the open menu's cursor nor the inventory menu's.

   **Holds.** Pinned:
   - `gametest/RepairGameTests.java:141-159` covers the hotbar, main inventory, off hand, head and the inventory
     menu's cursor: the count is 6 with 5 ingots on the cursor and 1 on the head, and after `take(5)` the cursor
     still holds 5 and the head 1.
   - `RepairGameTests.java:104-117` covers the open station menu's cursor and the head, for the count: the count is 6,
     and a tick after 5 ingots go on that cursor no view has been sent.
2. **Order and exact amounts.** `Payment.java:61-70` takes `part = min(count, amount - taken)` from each stack, calls
   `shrink(part)`, and stops at `taken == amount`. **Holds.** Pinned, order included:
   - Phase 1 (`RepairGameTests.java:151-159`) shows the off hand goes last. Taking it first would leave 1 in slot 20.
   - Phase 2 (`:161-167`) shows the hotbar goes before the main inventory. Taking the inventory first would leave 1 in
     slot 2.
3. **`take` asked for more than `count`.** The loop ends after the 37 stacks and returns what it found; it never
   throws. A negative amount gives `IllegalArgumentException` (`:56-58`). An amount of 0 returns 0 before any change
   and skips `setChanged`. **Holds by reading; not pinned (G1).** The server never asks for more than `count` (see C).
4. **A stack shrunk to 0.** javap on both versions: `shrink` calls `grow(-n)`, which calls `setCount`, and `isEmpty()`
   is true for `count <= 0`. So the stack left in the slot reads as empty, as everywhere in vanilla. `setChanged`
   runs when something was taken (`:71-73`). **Holds.**

   Sync: javap shows `ServerPlayer.tick` broadcasts only `containerMenu`. With the station open, the client sees an off
   hand payment only after the screen closes. Design §19.2, point 2, accepts this. The server stays the truth, so no
   duplicate is possible.
5. **A full inventory.** `Payment` only removes; it never has to place anything. In the cleanup, each cursor is
   emptied before the menu closes (`gametest/GameTestKit.java:1162-1163`), so a full inventory never drops it.
6. **NBT or components that do not match.** The filter is `stack.is(material)` (`station/StationMenu.java:223`).
   javap on both versions: `ItemStack.is(Item)` compares only `getItem()`. So any name or data counts and is taken,
   which is design §19.4, choice 14 ("con qualunque nome o dato"). **Holds by design.** No test uses a renamed ingot;
   that is a design choice, not an issue.
7. **Creative mode.** `Payment` has no creative branch. The diff adds no `isCreative()` call, no
   `clearOrCountMatchingItems`, and no cursor write outside test code. The view's `free` is
   `getAbilities().instabuild` (`StationMenu.java:221`), and the view's count is the real count. Skipping the payment
   in creative is Task 4's job, and its creative test is planned there; neither is in this range.
8. **Saturation.** `count` sums in `long` and caps at `Integer.MAX_VALUE` (`Payment.java:35-41`). No in-world
   inventory gets near the cap, so no test can pin it.

**B. Two menus on the same frame in the same tick.** The Review Focus test (`twoMenusRepairingOneFramePayOnce`)
belongs to Task 4 and is not in this range. What Task 3 provides holds:
- Each menu makes its view for its own viewer and rereads the record every tick (`StationMenu.java:416-423`).
- `RepairRule` is pure and works from `mounted(state, fraction)`, read when it is called (`RepairRule.java:165-172`).
- `Piece.repair` returns the points it really added (`core/armor/Piece.java:82-90`).

So a second press in the same tick sees the first repair and gets `FULL` or a smaller plan. `Payment` is per player.
The menus share nothing but the record.

**C. `Math.toIntExact` and large values.** This diff has no `toIntExact` call. The invariant Task 4 relies on holds:
- `RepairRule.java:311`, `given = min(wanted, available - units)`, keeps `units <= available`.
- Outside creative, `available` is `Payment.count`, at most `Integer.MAX_VALUE` (`Payment.java:41`).
- So `Math.toIntExact(plan.units())` cannot throw there.

Pinned: units equal `available` when the material runs out (`test/core/station/RepairRuleTest.java:163-177` and
`:190-196`).

Forward note for Task 4: with `Long.MAX_VALUE` (creative), units reach 6 · 2^30 (`RepairRuleTest.java:258-260`). The
`instabuild` branch must come before the conversion.

No overflow anywhere:
- `given * unitPoints` is at most `missing + unitPoints - 1`, under 2^32.
- The cross products in `worst` are at most (2^31 - 1)^2, under 2^63.
- The sum in `unitsToFull` is under 2^32.
- The narrowing at `:314` comes after `min(…, missing)`.

**D. `RepairRule` and `Piece.repair` at the limits**

- **Maximum durability 1:** for any fraction in [0, 1], `unitPoints(1, f) = min(max(1, round(f)), 1) = 1`
  (`RepairRule.java:124-125`). `one` and `all` then give 1 point for 1 unit, `kitPoints` is 1, and `repair` stops at
  the maximum. **Holds.** Only the floor is pinned (`unitPoints(3, 0.25) == 1`, `RepairRuleTest.java:84`); the
  maximum of 1 follows from it.
- **`Integer.MAX_VALUE`:** all pinned.
  - `worst` compares in `long`, and a `double` tie would pick the helmet (`RepairRuleTest.java:243-250`).
  - `all` on six pieces gives 6 · 2^30 units and `MAX_VALUE` points per piece (`:252-264`).
  - `kitPoints` gives 536 870 912 (`:266`).
  - `repair` near `MAX_VALUE` adds 5 (`test/core/armor/PieceConditionTest.java:75-78`).
- **Fractions:**
  - 1.0 gives 180, pinned (`RepairRuleTest.java:87`); `unitsToFull(0, 180, 180)` is 1 by reading.
  - 0 gives 1 point, pinned (`:86`).
  - NaN, -0.1 and 1.1 throw, pinned (`:89-91`).
  - The station's fraction is always in (0, 1]: `configfile/ConfigFile.java:93-94` gives only a validated or default
    config, and `RedstoneExoframes.setConfig` has one caller in `src/main` (`RedstoneExoframes.java:71`).
- **Broken pieces:** a broken piece wins `worst` (`:235-241`), and every plan test starts from 0.
- **A piece at the maximum:** pinned.
  - `one` and `all` skip it (`RepairRule.java:306`).
  - `check` gives `FULL` before `NO_MATERIAL` (`:226-232`).
  - `unitsToFull` and `kitPoints` give 0, and `repair` adds 0.
  - Tests: `RepairRuleTest.java:108`, `:139-141`, `:173-176`, `:198-204`, and `PieceConditionTest.java:59`.
- **Nothing paid for nothing:** `READY` needs a repairable piece below the maximum and `available >= 1`. That piece
  then gets `given >= 1` and points `>= 1` (`RepairRule.java:305-316`). `FULL` and `NO_TARGET` lead to plans of 0
  units. `Plan` refuses points `<= 0` (`:70-72`).

**E. The view and its codec**

- **Symmetric.** The new fields are written at `station/StationViewCodec.java:75` and `:87-88` and read at the same
  positions, `:112` and `:124-125`. Pinned:
  - round trips with counts 0 and `MAX_VALUE`, unit points 0, 45 and `MAX_VALUE`, and a 94-character id, with and
    without a reply (`test/station/StationViewCodecTest.java:137-161`);
  - the full view through the packet and through the opening (`:67-93`).
- **The 94-character cap.**
  - Config validation (`core/config/ConfigValidation.java:401`) caps the configured id at 94 characters of the item-id
    pattern.
  - On vanilla, Fabric and NeoForge, `containsKey` is a plain map lookup (javap of `MappedRegistry` in the 1.20.1,
    1.21.1 and NeoForge jars). So
    `getKey(material).toString()` (`StationMenu.java:222`) is the configured string or `minecraft:iron_ingot`.
  - Either way it is at most 94 printable ASCII characters, inside `fits` (`core/station/StationView.java:77-80`) and
    inside `writeUtf(…, 100)`.
  - Forge 1.20.1, the fourth variant, follows registry aliases in `containsKey`; that case is under Cannot verify.
  - The plain-id fallback (`nameArg`) comes with Task 4. A 94-character id as plain text fits the same cap, and so do
    its keys of 99 and 100 characters (pinned at `StationViewCodecTest.java:146-149` and `:195-203`).
- **Non-ASCII.** The record refuses it through `fits` (pinned at `test/core/station/StationViewTest.java:308-310`).
  The reader refuses a 101-character id with `DecoderException` (pinned at `StationViewCodecTest.java:165-173`), and
  javap confirms `readUtf(int)` throws on both versions.
- **Size budget.** By hand:
  1 + 6·(11+5+5+4+4+5) + 11 + 1 + 1 + (1+100) + 5 + [1 + 5 + (1+100) + 1 + 2·(1+1+100)] = 636.
  `industrial` is the longest tier id, at 10 characters. Pinned: at most 650 and exactly 636
  (`StationViewCodecTest.java:128-129`).
- **Producers.** Outside `gametest/`, `StationView.of(` and `new StationView(` appear only in `viewFor`
  (`StationMenu.java:220`), in the codec's read, and in the record's own copies. `withSelection` and `withReply` keep
  the repair fields (`StationView.java:278-292`), pinned in `ofCarriesUnitPointsMaterialAndCount`
  (`StationViewTest.java:265`).
- **Throws at opening.** `opening` is called without a catch (`content/StationBlock.java:261`). The new throws in
  `viewFor` are:
  - a fraction outside [0, 1]: impossible, the config is validated;
  - an id failing `fits`: impossible (at most 94 ASCII characters), unless a Forge 1.20.1 alias points at an id
    over 100 characters (see Cannot verify);
  - unit points over the maximum: impossible by `RepairRule.java:125`.

  `broadcastChanges` catches on every tick anyway (`StationMenu.java:401-409`). None of the four game-test logs has a
  `Station view update failed` line.
- **Resends.** The view now changes when the count changes (choice 9). The screen shows a reply again only for a new
  serial (`client/StationLayout.java:690-695`), so a resend for the count never brings an old reply back. The resend
  is pinned at `RepairGameTests.java:120-124`.

**F. `GameTestKit` cleanup (ruling B9).**
- `removeStationAndFrames` empties the cursor of any open menu other than the inventory menu before `closeContainer`
  (`gametest/GameTestKit.java:1160-1165`).
- `cleanUp` empties the inventory menu's cursor before `clearContent` (`:1185-1188`).
- javap on both versions: `clearContent` clears all three compartments, so items, armour and off hand.

I diffed the old `Bench` against the moved one. The only behavioural change is line 1186; the rest is visibility and
the three constants, with the same values. `run`, `then` and `last` call `cleanUp` from `finally`. So the ingots on
the cursors and the heads of both new tests are cleared whether a test passes or fails. Not pinned by a test: this is
test infrastructure.

**G. Other.** The implementer's concerns 1 to 3 (the `modMessages` shadow, the duplicated constants in
`StationMenuGameTests`, the package-private state of `Bench`) are outside this lens. None of them affects items or the
view.

### Issues

**G1 (Minor).** `gametest/RepairGameTests.java:151` and `:163`, with `frame/Payment.java:53-75`.
- Scenario: both calls to `take` ask for less than the player has (5 of 6, then 3 of 5), so `take` never runs short.
  The test cannot catch a `take` that reaches the cursor or the armour only after the payable stacks, or falls back to
  them when short. Nothing pins that asking for more than `count` returns `count`.
- Fix: after phase 2, slot 20 holds 1 and the off hand 1. Add `Payment.take(a, iron, 99)`, which must return 2, empty
  slot 20 and the off hand, and leave 5 on the cursor and 1 on the head. This adds no test method; the count stays 260.

### Cannot verify

- **Runs.** I ran no Gradle, game tests or client. Outputs on disk:
  - The JUnit XML (`RepairRuleTest`'s file) is from 18:17:57 to 18:18:24 across the four variants: 439 tests per
    variant, 0 failures and 0 errors.
  - The game-test logs are from 18:21-18:22: "All 260 required tests passed" on all four variants. The new tests are
    in both Fabric `report.xml` files, without failures.
  - The material WARN counts are 0/1/1/0 for the first-use WARN and 2 per variant for the unusable-id WARN.

  The commit is from 18:23:02, so these outputs are a few minutes older than it. The report says the last edit was
  Javadoc only. I cannot prove the outputs were built from exactly f6036db.
- **The two-menu test** (Review Focus 1) belongs to Task 4 and is not in this range. Section B covers what Task 3
  guarantees for it.
- **Forge 1.20.1 registry aliases.** Forge's `ForgeRegistry.containsKey` follows aliases (Forge sources). A configured
  alias would make `getKey` return the target's canonical id instead of the configured string. That breaks the view
  only if the canonical id is longer than 100 characters: then the record constructor would throw in `viewFor` at
  every opening. Not plausible; noted only.
- **The off hand on the client** after an off-hand payment with the screen open stays stale until the screen closes
  (A.4). Only a real client shows it, from Task 4 on.

### Assessment

Task quality: Approved. The payment helper, the repair rules, `Piece.repair`, the view, its codec and the moved bench
do what the brief, rulings B7, B9, B10, B11, B2 and B8, and design §5.8 and §19 ask. I found no loss, duplication,
overflow or view breakage. G1 is one extra assertion; it can be done now or with Task 4, which is the first task to
call `take`.
