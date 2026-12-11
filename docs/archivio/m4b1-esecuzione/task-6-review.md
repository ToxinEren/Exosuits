# Task 6 review: the field repair kit

- **Range:** base 973db18, head 07d5a8c. The range holds `d96e5fb` (the kit) and `07d5a8c` (two sentences in `docs/arte/README.md`). The coordinator's memory commit `c51f282` sits between them and is excluded. The checkout is clean at 07d5a8c, and both commits are signed.
- **Paths:** Java paths are relative to the mod's package root, the folder of `RedstoneExoframes.java` under `src/main/java/`, with JUnit under `test/` (as in the plan). Every other path starts at the checkout root.
- **How:** read-only. I ran no Gradle, client or server.
  - **Checks on a copy.** I extracted a `git archive 07d5a8c` copy into a `mktemp -d` folder and ran these there:
    - `bash tools/check_data.sh`: `OK data`.
    - `bash tools/check_art.sh`: `OK art`.
    - The negative case, with the committed icon moved away: `FAIL: manca src/main/resources/assets/redstone_exoframes/textures/item/repair_kit.png (rigenerare con python3 tools/art/gui.py --out src/main/resources/assets/redstone_exoframes --kit --map-json tools/art/gui_map.json)`, exit 1.
    - `bash tools/check_sources.sh`: `OK sources`.
    - `bash tools/check_jars.sh` on copies of the four jars in `build/libs/all`: `OK jars`.
  - **javap on the cached mapped jars** of 1.20.1 and 1.21.1, for the game facts cited below. I also ran it on the four built jars, for the kit class itself.
  - **Read only:** the existing JUnit XML results, the world-test logs and the Step 7 shots.

### Spec Compliance verdict

**Compliant.** The commit meets every requirement of the brief, of design §5.8 and of §19 that this task touches:
- §19.1 item 6;
- §19.2 point 7;
- §19.4 choices 7, 11, 12 and 13, and its last paragraph;
- §19.5 (`RepairKitGameTests`, `DataGameTests.RECIPES`);
- §19.6 (`instabuild`, and the one-variant real-client run);
- §19.7 (English only).

It also follows the coordinator's rulings: B2, B3, B10, B12, B15, the corrected kit rules and B8. I found no Critical and no Important issue, only three Minor ones (K1-K3).

**The kit inside the suit** (`content/RepairKitItem.java:95-124`)
- **Client (:97-100).** It returns `success` when `Compat.frameState().get(player)` is present, and `pass` otherwise. It touches nothing.
  - On the client `get` is the synced copy (`compat/impl/FrameStateAccessImpl.java:63-72`, `clientView`). This is the corrected choice 12: with a worn frame, the same click never reaches the other hand.
- **Server, in this order:**
  1. No worn frame: `WHERE` and `pass` (:104-108).
  2. `RepairRule.worst` empty: `NOTHING` and `pass` (:109-114).
  3. Points from `RepairRule.kitPoints(piece, damage.repairKitFraction)` (:115-116, :189-191).
  4. One `changeWorn` with `Piece.repair(points)`. If it is refused: `pass`, silently (:118-120).
  5. Only then: `repaired(...)`, `KIT` at `serverPlayer.position()`, and `sidedSuccess(stack, false)` (:121-123).
- **The cooldown** is checked by the base game before `Item.use`. javap on both versions: `ServerPlayerGameMode.useItem` calls `ItemCooldowns.isOnCooldown` and returns `PASS` before `ItemStack.use`.

**The kit on a placed frame**
- **`usePlaced` (`content/RepairKitItem.java:139-167`):**
  1. A hand without a kit gives `PASS` (:144-146).
  2. On cooldown: `CONSUME`, doing nothing (:147-149).
  3. `worst` empty: `NOTHING` and `CONSUME` (:150-155).
  4. One `updatePlaced`. If it is refused: `CONSUME`, silently (:157-162).
  5. Then `repaired`, `FramePlacement.refreshView`, `KIT` at `frame.position()`, and `SUCCESS` (:163-166).
- **The entry in `frame/FrameInteractions.java`:**
  - The action `REPAIR_KIT` (:72-73).
  - `onInteract` reads `action`, then the record (:101-105), then `canUse` with `LOCKED` (:106-109). Only then does it call `RepairKitItem.usePlaced(player, record, hand)` (:112).
- **`action` (:137-147):**
  - The spectator/dead guard applies to both hands.
  - The main hand returns `mainHandAction`. There the kit is checked first (:152-154), so the kit is used even with the suit on.
  - The off hand gives `REPAIR_KIT` only when the main hand's action is `NONE` and the off hand holds a kit (:145-146).
- **`clientResult` (:127-130)** uses the same `action`, which never reads the cooldown. So it gives `SUCCESS` for the kit even while the kit waits (choice 13).

**After the write, one place** (`repaired`, `content/RepairKitItem.java:180-186`)
- `shrink(1)` unless `getAbilities().instabuild` (:181-183).
- `addCooldown(this, COOLDOWN_TICKS)`, with 20 at :79 (:184). `this` is used, never the item of a stack that may already be empty.
- `DONE` with `SuitDamage.pieceName(slot)` and the points (:185).
- The new code never calls `isCreative()`.

**The invariants asked for**
- **Never consumed without a repair.**
  - `repaired` is reached only after the write returned true (:118-121, :159-163).
  - A non-empty `worst` means a piece below its maximum. `unitPoints` is at least 1 and the missing points are at least 1, so `kitPoints` is at least 1 (`core/station/RepairRule.java:119-125`, `:293-296`).
  - `Piece.repair` adds exactly `points`, because `points` never exceeds the missing points (`core/armor/Piece.java:82-90`).
  - The `WHERE`, `NOTHING`, cooldown, `LOCKED` and refused-write paths never touch the stack.
- **Never twice per use.** Each path makes one write.
  - **One click gives one packet that repairs.**
    - The client stops at the first hand whose `interactAt` consumes the action. javap of `Minecraft.startUseItem` on both versions: `interactAt` → `consumesAction` → return. Otherwise it goes on to `interact`, then `useItem`, then the next hand.
    - The client gives `SUCCESS` in three cases, so no other hand or use follows:
      - the kit in the main hand on a placed frame;
      - the kit in the off hand on a placed frame, when the main hand's action is `NONE`;
      - the kit in the suit, when the synced state shows a worn frame.
  - **A second packet does nothing.** Both hands holding kits, or the client cooldown lagging the server's, send another packet. The cooldown is per `Item`:
    - `usePlaced` checks it (:147);
    - `ServerPlayerGameMode.useItem` checks it before `Item.use`.
  - **Two players in one tick** each re-read the record (`frame/FrameInteractions.java:101`), so they repair different pieces (`twoPlayersInOneTickRepairTwice`).
- **Never consumed in creative, on both versions.** The `instabuild` check in `repaired` covers both paths.
  - javap confirms the version difference. `ServerPlayerGameMode.useItem` of 1.20.1 calls `isCreative()` and then `ItemStack.setCount(i)` after `use`; that of 1.21.1 has neither. So the kit's own check is what keeps kits on 1.21.1.
- **A refused write keeps the kit.** The suit path gives `pass` (:118-120) and the placed path `CONSUME` (:159-162), with no message, no cooldown and no sound.
  - The suit branch is defensive. With a read-only registry, `get` is already empty (`compat/FrameStateAccess.java` class Javadoc), so `WHERE` comes first.

**Worst piece, and every tier**
- **`RepairRule.worst` (`core/station/RepairRule.java:270-283`)**
  - It walks `PieceSlot.values()` in order and replaces the current choice only on a strictly lower share, with cross products in `long` (:322-324). So ties keep the first slot, and a broken piece beats any piece that is not broken.
- **`kitPoints`** uses `unitPoints(maxDurability, fraction)` for every tier (:293-296), not the station's `hasMaterial` rule.
- **JUnit (`test/core/station/RepairRuleTest.java`):**
  - Relative beats absolute: torso 100/360 against arm 60/180 (:219-222).
  - Ties keep the first slot (:225-226).
  - A broken piece comes first, even against 1/1000 (:236-241).
  - The cap: 10 points at 170/180 (:111).
  - The Industrial tier gets 60 (:113-115).
- **World test.** `kitOnAPlacedFrameRepairsItsWorstPiece` repairs the broken helmet first, then the Industrial arm at 24/240, from 24 to 84.

**Wiring**
- `content/ModItems.java:68`: `new RepairKitItem(new Item.Properties().stacksTo(16))`.
- `content/ModCreativeTabs.java:36`: the kit is last in the creative tab, and the Javadoc is fixed (:15).
- `frame/FrameSounds.java:58`: `KIT(SoundEvents.ANVIL_USE, SoundSource.PLAYERS)`, with its row in the class Javadoc.
- `RedstoneExoframes.java:119`: `register(RepairKitGameTests.class)`.
- `gametest/ChargerGameTests.java:336`: `RepairKitItem.TEXT_KEYS` is among the wanted keys. The kit's item name is covered by the registry loop (:306-311).
- `gametest/DataGameTests.java:62`: `RecipeCase("repair_kit", "equipment", ModItems.REPAIR_KIT, "_I_", "CrC", "_I_")`, and every "otto" now reads "nove".
- **The override in the jars.** javap on the four built jars shows the `use` override under each loader's name for `Item.use`: `method_7836` on the two Fabric jars, `m_7203_` on 1.20.1-forge, `use` on 1.21.1-neoforge.

**Data**
- **The recipe files** are `src/main/resources-mc1.20.1/data/redstone_exoframes/recipes/repair_kit.json` and `src/main/resources-mc1.21.1/data/redstone_exoframes/recipe/repair_kit.json`.
  - Both have `crafting_shaped`, the pattern `" I "`, `"CrC"`, `" I "`, iron, copper and redstone, `count` 1, and category `equipment`.
  - The result key is `item` on 1.20.1 and `id` on 1.21.1.
- **The two unlocks** are in `.../advancements/recipes/equipment/` and `.../advancement/recipes/equipment/`. They use `has_copper_ingot` (`inventory_changed`, copper) or `has_the_recipe`, and the reward is the recipe.
- **The generator:** `tools/gen_data.py:57`, with the procedure in its docstring (:19-22). `check_data.sh` gives `OK data`.
- **`tools/check_jars.sh:286` (f3)** has `repair_kit:equipment`, and its comment says "nove" (:270). `OK jars`; each jar has its version's recipe and unlock (`unzip -l`).

**Art and model**
- **The icon:** `src/main/resources/assets/redstone_exoframes/textures/item/repair_kit.png`.
  - It is 16x16 RGBA, 188 bytes, with only the IHDR, IDAT and IEND chunks, so it carries no metadata.
  - Scaled up, it is the approved preview `docs/superpowers/specs/anteprime/2026-11-27-m4d-grafica/kit-di-riparazione.png`.
- **`tools/check_art.sh:105-106`** passes `--kit` to the run and to `gui_regen`. The icon is compared with `compare_png.py`, and the negative case fails as shown above.
- **The model:** `src/main/resources/assets/redstone_exoframes/models/item/repair_kit.json` is `item/generated` with `redstone_exoframes:item/repair_kit`, the same form as `station.json`.
  - The real client on 1.21.1-neoforge draws it in the hotbar (`task-6-shots/kit-messaggio.png`), with no magenta.

**Texts**
- **`lang/en_us.json`** has the six lines of the plan's table, verbatim:
  - the name at :13;
  - the three messages at :75-77;
  - the two tooltips at :130-131.
- **No other lang file.** `it_it.json` is absent (B12). The file has 137 keys, with no duplicates and no empty values.
- **The piece names** that `DONE` uses exist (:105-110).
- **The tooltip** has two gray lines and no numbers (`content/RepairKitItem.java:170-174`).

**Tests** (`gametest/RepairKitGameTests.java`)
- **The ten tests of Step 1** are present, in the brief's order (:87-98), and each one asserts what the brief asks:
  - Each use is driven through `gameMode.useItem` or `interactAt`.
  - Each test checks the exact worn or record durabilities, the exact kit counts, the exact kit messages (`DONE` decoded to the piece key and points, :433-451) and the exact sounds.
  - `Field` cleans up in `finally` (:615-622, :632-644).
- **B2 holds:** `kitInCreativeIsNotUsedUp` ticks the cooldowns 20 times between the two uses (:256).
- **The counts, from the existing artifacts:**
  - JUnit: 443 on each variant, with 0 failures and 0 errors (plan loop over `versions/*/build/test-results/test/TEST-*.xml`, 21:04).
  - World tests: "All 281 required tests passed" in each variant's `run-gametest/logs/latest.log` (21:06-21:08). 281 is also what the runner's anchored regex `^[[:space:]]*add\(tests,` counts; 271 before.
  - Every file of `d96e5fb` was last modified by 21:03:09, before those runs. The commit followed at 21:08:36.
- **The three mutations of the report** each hit an asserted line:
  - `instabuild` removed: `kitInCreativeIsNotUsedUp` asserts the kit count after the suit use (:254), which discriminates on 1.21.1, and after the placed use (:260), which discriminates on every version.
  - The cooldown check removed: `kitWaitsTwentyTicksBetweenUses` asserts `CONSUME` and the unchanged torso (:367-370).
  - The off-hand branch removed: `offhandKitWithTheSuitOnRepairsThePlacedFrame` asserts `clientResult(OFF)` is `SUCCESS` (:187-191).
- **Other mutations would also fail:**
  - removing `refreshView` (:148-157 of the tests);
  - consuming before the placed write (:414-425);
  - calling the kit before `canUse` (:333-341).

**Docs** (true of the code)
- **The Javadocs**, all matching the code:
  - the class and methods of `RepairKitItem` (where the kit works, the two hands, the wait and why, creative and the version difference);
  - `FrameInteractions`: the class, `Action`, `onInteract`, `clientResult` and `action`;
  - `FrameSounds`;
  - the `DataGameTests` and `GameTestKit` lists.
- **`docs/compat.md`:**
  - **`CompatItem`, "A cosa serve" and "Uso" (:112, :115).** `Item.use` has the same signature on both versions; javap confirms `ItemStack.use(Level, Player, InteractionHand) → InteractionResultHolder` on both. The section also covers `getUseDuration` not overridden and the `instabuild` check (§19.6).
  - **"nove" ricette** (:85, :330).
  - **The three bullets of "Limiti noti"** (:433-435):
    - The bed: `frame/SuitRestrictions.java:34-41` cancels the click for both hands, with the message on the main hand only.
    - The off-hand kit loses to a piece, a cell or an empty main hand (enter, or unmount when crouching). The refusal when already inside is `ALREADY_INSIDE` or `NO_CELL`, in `frame/FrameEntry.java:125-136`.
    - B3: I re-checked its [javap] bracket on both versions. The `MultiPlayerGameMode.useItem` lambda returns `PASS` on cooldown, before `ItemStack.use`, and still builds the use packet. `startUseItem` loops over the two hands. `handleKeybinds` repeats only while `keyUse.isDown()`, `rightClickDelay == 0` and `!isUsingItem()`.
- **The art docs:**
  - `README.md:30`: the art line with `--kit` and the kit icon.
  - `tools/README.md`: the `check_art.sh` row, the recipe procedure naming `DataGameTests.RECIPES`, and "9 ricette, 9 sblocchi, 42 file, ventuno per albero". Ventuno is 9 + 9 + 2 loot tables + 1 tag, which matches (f3).
  - `tools/art/README.md`: :47-48 "dell'atlante della mod", and the kit section with the model by hand.
  - `tools/art/gui.py`: the docstring and the :47 comment.
  - `docs/arte/README.md`: :151 and :167.
- **The file rules.** The added lines name no plan, task, ruling, model or vendor, and carry no personal path or e-mail. The added Java lines are within 120 characters, and their only non-ASCII character is "§". `git diff --check` is clean.

### Issues

- **K1 (Minor): the kit tests add private duplicates of helpers that design M4 §19.4 choice 15 wanted merged.**
  - **Where:**
    - `gametest/RepairKitGameTests.java:552-555` (`condition`) repeats `gametest/RepairGameTests.java:545-548` word for word.
    - `RepairKitGameTests.java:497-503` (`assertPlaced`) repeats `RepairGameTests.java:518-524` (`assertDurabilities`).
    - The private `Field` fixture (:566-645) overlaps `GameTestKit.Bench`: players, frames, sounds, and cleanup in `finally`.
  - **Scenario:** a later change to how the entity summary or the record durabilities are read must be made twice. These are the doubles that §15 and choice 15 set out to remove, and that the implementer flagged (report, concern 4).
  - **Fix:** move `condition(ExoframeEntity, PieceSlot)` and the durability assertion into `GameTestKit`, package-private, and use them from both classes. Keeping `Field` private is defensible, since the kit tests place no station block. This can also be a later clean-up: no behaviour changes.

- **K2 (Minor): no world test shows a capped kit message.** Choice 13 says the message gives "i punti dati davvero, con il tetto" ("Torso: +10" if 10 are missing).
  - **Where:** `gametest/RepairKitGameTests.java`. Every kit use there gives a full unit: +45 or +60.
  - **Scenario:** the code is right by construction. One `points` value feeds both `Piece.repair` and the `DONE` argument (`content/RepairKitItem.java:116-121`, `:157-163`), and JUnit covers the cap (`test/core/station/RepairRuleTest.java:111`). But a change that computed the message from `unitPoints` would pass every world test.
  - **Fix (optional):** in one existing test, make the worst piece one with fewer than 45 points missing, for example a suit whose worst piece is at 170/180. Then assert `done(slot, 10)` and a durability of 180.

- **K3 (Minor): `docs/compat.md:434-435` put the "main-hand item with its own use" case in the cooldown bullet.** Meanwhile the off-hand bullet promises a repair when the main hand holds "un'arma".
  - **Where:** `docs/compat.md:434` says the off-hand kit repairs "quando la mano principale non vi fa nulla (un'arma, un blocco, un bastone)". The fact that a main-hand shield consumes the click first is only in :435, the bullet about the wait, together with the bow and the trident (marked deduced).
  - **Scenario:** a reader of :434 expects the off-hand kit to repair with any weapon in the main hand. A bow with arrows, a crossbow or a trident starts its own use in `useItem` (main hand), and the off-hand `interactAt` never runs. javap confirms the order in `Minecraft.startUseItem`: `interactAt`, `interact`, then `useItem` for the main hand, then the off hand. That has nothing to do with the cooldown.
  - **Fix:** move the sentence "sul telaio piazzato uno scudo nella mano principale consuma il clic prima che si provi il kit della seconda…" into :434. Write the parenthesis as "(un oggetto senza un uso suo, come una spada, un blocco o un bastone)", and keep the deduced cases (food, bow, trident) next to it.

**Not Task 6's to fix (non-blocking, with their owner)**
- `README.md:11` still says "con otto ricette", and the README's world-test count still reads 256 (:34). Both belong to Task 8 (plan Decision 16; design §19.1 item 8), and the implementer flagged the first.
- The client branch of the in-suit `use` (`content/RepairKitItem.java:97-100`) is covered by Task 7's `m4b_shots.sh` `kit-tuta` check, and by the Task 8 checklist (kit in the main hand and shield in the off hand inside the suit; key held).
- The two gray tooltip lines are checked only by key in this task (report, concern 3). They are a line of the PC checklist, as for the other items (`docs/compat.md:114`).

### Cannot verify

- **I re-ran no build, JUnit, world test or real client.**
  - The counts rest on existing artifacts: 443 JUnit per variant with 0 failures from the XML, and "All 281 required tests passed" in the four world-test logs. They are timestamped after the last edit of every committed file and before the commit, which agrees with the report. The `07d5a8c` change is documentation only.
- **The three mutation runs** are the implementer's. I only checked that each mutated line is asserted by the named test.
- **The client-side `success` of `use` with a worn frame** cannot be observed in world tests (`level.isClientSide()` is false there). Step 7 exercised only the placed-frame path, on one variant (1.21.1-neoforge):
  - `kit-messaggio` shows "Helmet: +45" and `kit-secondo` "Torso: +45", and never the `WHERE` text;
  - `log-check.txt` is empty, and no mod WARN or ERROR appears in `server.log` or `client.log`.
- **The behaviours only a real client shows:**
  - the kit aimed at a bed inside the suit;
  - the shield, food or bow in the other hand;
  - the key held down;
  - the client/server cooldown lag.

  I checked them against javap and the code, not in a game.
- **The kit model on the 1.20.1 variants in a real client.** The model is the same file as on 1.21.1, which the hotbar shot shows.
- **The suit's refused-write branch** (`content/RepairKitItem.java:118-120`) has no test. No helper refuses `changeWorn`, and the branch is unreachable in practice (see above). I checked it by reading only.

### Assessment: Approved

The kit is correct on every invariant the review asked about:
- it is never consumed for nothing;
- it never repairs twice in one use;
- it is never consumed in creative, on either version;
- a refused write keeps it;
- it picks the worst piece, of any tier;
- it waits 20 ticks between uses;
- the client returns success both inside the suit and on a placed frame;
- the off hand works on a placed frame.

The recipe, unlock, icon, model, texts, counts and docs match the spec and the rulings. K1-K3 are Minor and can be fixed now or carried as follow-ups.
