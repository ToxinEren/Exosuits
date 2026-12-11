# Task 6, the field repair kit: report

**Status:** DONE. Two commits on `m4-stazione`, both signed (`gpgsig` present) and both with the two attribution lines. Not pushed. BASE was `973db18`. The working tree is clean. Both commits sit on top of `c51f282`, the coordinator's memory commit made while I worked, which touched only `docs/memoria/LEGGIMI.md`.

- `d96e5fb` content, frame: il kit di riparazione da campo, dentro la tuta e su un telaio piazzato, con ricetta, icona e modello
- `07d5a8c` docs: arte, l'icona del kit di riparazione nel gioco con il kit

The second commit is two sentences in `docs/arte/README.md`, lines 151 and 167. Line 151 still said the kit icon "entra nel gioco con il kit della parte 4b (l'oggetto non c'è ancora)", which my last grep for stale kit sentences found. `tools/art/selftest.py` and `tools/art/preview/gui_preview.py` already pass `--kit`, and no CI workflow runs `gui.py`. I reran `bash tools/check_art.sh` (`OK art`) before that commit.

## What I implemented

### `content/RepairKitItem` (new, `extends CompatItem`)

- **Keys:** `TOOLTIP_WHAT`, `TOOLTIP_WHERE`, `DONE`, `NOTHING` and `WHERE`. `TEXT_KEYS` holds all five, and `COOLDOWN_TICKS = 20`.
- **`use`, on the client:** returns `success` when `Compat.frameState().get(player)` is present (the synced copy: the player wears a frame), otherwise `pass`. It touches nothing (choice 12 as corrected).
- **`use`, on the server**, in this order:
  1. No worn frame: `WHERE` on the action bar, and `pass`.
  2. No piece below max (`RepairRule.worst` is empty): `NOTHING`, and `pass`.
  3. Points come from `RepairRule.kitPoints` with `damage.repairKitFraction`.
  4. One `changeWorn` gives the points with `Piece.repair`. If it is refused: `pass`, silently.
  5. Then, only after the write succeeded: `shrink(1)` unless `instabuild`, `addCooldown(this, 20)`, `DONE` with `SuitDamage.pieceName(slot)` and the points, the `KIT` sound at the player, and `sidedSuccess(stack, false)`.
- **`usePlaced(ServerPlayer, PlacedFrame, InteractionHand)`**, in this order:
  1. A hand without a kit: `PASS` (defensive).
  2. During the wait: `CONSUME`, doing nothing.
  3. No worst piece: `NOTHING`, and `CONSUME`.
  4. One `updatePlaced`. If it is refused: `CONSUME`, silently (§19.4, last paragraph).
  5. Otherwise: consume, start the wait, the message, `FramePlacement.refreshView`, `KIT` at the frame's position, and `SUCCESS`.
- **What is shared:** consumption, the wait and the message live in one private `repaired(...)` method. It uses `this` for the cooldown, so the item is never read from a stack already shrunk to empty.
- **Other details:**
  - `getUseDuration` is not overridden.
  - The tooltip has two gray lines and no numbers.
  - The class Javadoc covers where the kit works, the two hands, the wait and why, creative mode, and the version difference (§19.6).

### Wiring

- **`content/ModItems.REPAIR_KIT`:** `new RepairKitItem(new Item.Properties().stacksTo(16))`.
- **`ModCreativeTabs`:** the kit is appended last, and the Javadoc is fixed (B10).
- **`frame/FrameSounds.Sound.KIT`:** `ANVIL_USE` with `PLAYERS`, plus its row in the class Javadoc table (B10).
- **`frame/FrameInteractions`:** new action `REPAIR_KIT`.
  - `action()` keeps the spectator/dead guard for both hands.
  - The main hand acts on what it holds; the kit is checked first.
  - The off hand gives `REPAIR_KIT` only when the main-hand action is `NONE` and the off hand holds a kit.
  - `onInteract` calls `RepairKitItem.usePlaced` after the record and `canUse` checks.
  - `clientResult` is `SUCCESS` for the kit even during the wait, because `action()` never looks at the cooldown.
  - The Javadocs of the class, the enum, `onInteract`, `clientResult` and `action` are updated.
- **`RedstoneExoframes`:** registers `RepairKitGameTests`.
- **`gametest/ChargerGameTests`:** adds `RepairKitItem.TEXT_KEYS` to the keys it looks up, with its Javadoc.
- **`gametest/DataGameTests`:** adds `RecipeCase("repair_kit", "equipment", ModItems.REPAIR_KIT, "_I_", "CrC", "_I_")`. Every "otto" at lines 36, 49, 99, 121, 145, 160 and 161 now reads "nove" (e.g. "i nove avanzamenti", "dei nove"). The class and `RECIPES` Javadocs now cite the kit's design M4 §5.8.
- **`gametest/GameTestKit`:** the class list of test classes now names `RepairKitGameTests` (B10, F10.3).

### Data, art and texts

- **`tools/gen_data.py`:** adds `("repair_kit", "equipment", ("_I_", "CrC", "_I_"))`. The docstring's procedure now names `DataGameTests.RECIPES` (B10). Running `python3 -I tools/gen_data.py` wrote 42 files. Four are new (Create, B10); the other 38 are unchanged.
- **`tools/check_jars.sh` (f3):** `repair_kit:equipment` is in the list, and the comment reads "le nove ricette, i loro nove sblocchi".
- **`tools/check_art.sh`:** `--kit` is in the `gui.py` run and in `gui_regen`. The header comment and the block comment are updated.
- **`textures/item/repair_kit.png`:** generated with `python3 tools/art/gui.py --out src/main/resources/assets/redstone_exoframes --kit --map-json tools/art/gui_map.json`. The three GUI textures and `gui_map.json` came out byte-identical, and git showed no change on them. Scaled up, it matches the approved preview `anteprime/2026-11-27-m4d-grafica/kit-di-riparazione.png`.
- **`models/item/repair_kit.json`:** written by hand, like `station.json`.
- **`lang/en_us.json`:** the six lines, English only (B12); `it_it.json` no longer exists.
  - The item name sits with the item names.
  - The two tooltips follow the station tooltips.
  - The three messages follow the station messages.

### Documents

- **`README.md`:** the art line now reads `gui.py … --kit` and names the kit icon.
- **`tools/README.md`:**
  - The recipe procedure now names `DataGameTests.RECIPES`, which repeats item, category and shape by hand.
  - The counts are updated: 9 recipes and 9 unlocks, 42 files (21 per tree) at three places.
  - The `check_art.sh` row and the "not from gen_placeholders" paragraph name the kit icon written with `--kit`.
- **`tools/art/README.md`:**
  - Lines 47-48: "nei posti del suo atlante" now reads "nei posti dell'atlante della mod". The two correct "suo atlante" on line 46 stay.
  - The kit section: the icon is in the mod, `check_art.sh` writes it with `--kit` and compares it, and the model is hand-written. The regeneration command has `--kit`.
- **`tools/art/gui.py`:** the docstring and the line-47 comment no longer say the item does not exist (B10). This file is not in the brief's `git add` list; I added it explicitly.
- **`docs/compat.md`:**
  - **`CompatItem`:** "A cosa serve" and "Uso" name `RepairKitItem`. They describe its `Item.use` override (same signature on both versions, no seam), that `getUseDuration` is not overridden, and the `instabuild` check (§19.6).
  - **Recipe counts:** "otto ricette" now reads "nove" at lines 85 and 330.
  - **"Limiti noti e rinvii"** has three new bullets:
    - the kit aimed at a bed inside the suit;
    - the off-hand kit with a piece, a cell or an empty main hand;
    - B3: the base game's client skips `Item.use` while the kit waits and tries the other hand. This covers the shield in the off hand, the held key, and a shield in the main hand on a placed frame; food, bow and trident are marked as deduced.

## `RepairKitGameTests`: ten tests, as in Step 1

All tests share a private `Field` fixture, which cleans up even when a test fails:
- the fake players, with `leaveTestFrame` and their inventories cleared;
- the placed frames and their records;
- a sound recording, opened with `listen()` only after the suits are put on, because entering the suit plays `ENTER`.

In-suit uses go through `player.gameMode.useItem(...)`. Placed-frame clicks go through `frame.interactAt(player, (0, 1.6, 0), hand)`. After each use a test checks:
- the record or the worn state;
- the kits in the hand;
- the kit messages, from `kitMessages`, which decodes `DONE` into the piece-name key and the points, so the test checks "Torso: +45" and not only the key;
- the sounds.

1. **`kitInsideTheSuitRepairsTheWorstPiece`:** as in the brief. It also checks the premise that the torso placeholder shows CRITICAL before the use.
2. **`kitOnAPlacedFrameRepairsItsWorstPiece`:** as in the brief. Helmet 0 → 45, the summary becomes DAMAGED (the premise is checked beforehand), 20 manual cooldown ticks, then the Industrial arm 24 → 84 (+60).
3. **`offhandKitWithTheSuitOnRepairsThePlacedFrame`:** `clientResult` gives PASS and SUCCESS. The main-hand click gives PASS, the off-hand click SUCCESS. The placed torso goes to 45, the worn helmet stays at 0, the off hand is empty and the stick stays.
4. **`kitWithNothingToRepairStays`:** the in-suit use gives PASS with "nothing". The frame click right after gives CONSUME with a second "nothing", which also shows that a use that repairs nothing starts no wait. No sound.
5. **`kitInCreativeIsNotUsedUp`:** the creative player uses the kit in the suit, then 20 cooldown ticks (B2), then the placed frame. Both pieces are repaired and the kit count stays 2.
6. **`kitElsewhereSaysWhereAndStays`:** PASS with "where". The kit stays, no wait starts, no sound.
7. **`twoPlayersInOneTickRepairTwice`:** A's click repairs the helmet and B's the torso, both to 45. One kit less for each, and two sounds.
8. **`lockedFrameOfAnotherRefusesTheKit`:** CONSUME, with exactly one mod message, `LOCKED`. The helmet stays at 0, the kit stays, no wait starts, no sound.
9. **`kitWaitsTwentyTicksBetweenUses`:**
   - On the placed frame: SUCCESS, then CONSUME with nothing changed. After 19 ticks the kit is still on cooldown; after the 20th it is not. The third click repairs the torso.
   - In the suit: CONSUME, then PASS (the base game checks the wait), then 20 ticks, then CONSUME.
10. **`refusedWriteKeepsTheKit`:** with `refusePlacedUpdates`, CONSUME. Nothing changes, no mod message, no wait starts, no sound.

## Tests and results

These ran at different points:
- The final battery ran on the exact tree of `d96e5fb`, with nothing changed between it and the commit: the four builds, the JUnit count, the six checks and selftests, and the world tests on the four variants.
- The Step 5 and Step 6 runs, the mutation run and the real-client run came earlier. Only comment and documentation edits followed them: Javadoc rewraps to 120 columns, the `GameTestKit` list, and the README and `compat.md` texts.
- After `d96e5fb`, only `docs/arte/README.md` changed, in `07d5a8c`, and `check_art.sh` was rerun for it.

| Command | Result |
|---|---|
| `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` | `BUILD SUCCESSFUL in 47s` |
| JUnit count (the plan's loop) | 1.20.1-forge 443, 1.20.1-fabric 443, 1.21.1-fabric 443, 1.21.1-neoforge 443; 0 failures and 0 errors on each (B12: the plan's 445 minus 2) |
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_jars.sh` | `OK jars`. The four jars hold the kit's model, icon, recipe and unlock in the folders of their version, and the six lang lines. |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art`, with the kit icon. As a negative check, with the committed icon moved away it printed `FAIL: manca …/textures/item/repair_kit.png (rigenerare con python3 tools/art/gui.py --out … --kit --map-json tools/art/gui_map.json)` and exited 1; the icon was then restored. |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh` (155 s) | `OK 1.20.1-forge`, `OK 1.20.1-fabric`, `OK 1.21.1-fabric`, `OK 1.21.1-neoforge`: each "281 test obbligatori passati, nessun avviso fuori elenco" |
| Step 5: `bash tools/check_data.sh`, `bash tools/check_art.sh` | `OK data`, `OK art` |
| Step 6: `bash tools/run_gametests.sh 1.21.1-neoforge` (33 s) | `OK 1.21.1-neoforge: 281 test obbligatori passati, nessun avviso fuori elenco` |

## TDD evidence

- **RED** (Step 2): I wrote the ten tests, the registration line and `TEXT_KEYS` in `ChargerGameTests`, then ran `./gradlew --console=plain :1.21.1-neoforge:build`. The result was `> Task :1.21.1-neoforge:compileJava FAILED`, with 56 "cannot find symbol" errors in `RepairKitGameTests.java` and `ChargerGameTests.java`:
  - class `RepairKitItem` (4) and variable `RepairKitItem` (20);
  - variable `REPAIR_KIT` (6);
  - variable `KIT` (26).

  This was expected: the game tests are in `src/main`, so `compileJava` stops on the new symbols (B8).
- **GREEN** (Step 6): `bash tools/run_gametests.sh 1.21.1-neoforge` gave `OK 1.21.1-neoforge: 281 test obbligatori passati, nessun avviso fuori elenco`, at the first run.
- **The tests can fail.** Because they passed at the first run, I applied three mutations at once:
  - the `instabuild` check removed from `repaired`;
  - the cooldown check in `usePlaced` replaced by `if (false)`;
  - the off-hand branch of `action()` returning `NONE`.

  The neoforge world tests then failed exactly the three matching tests, with `3 required tests failed`:
  - `kit_in_creative_is_not_used_up`: "after the kit in the suit test-mock-player holds 1 redstone_exoframes:repair_kit, expected 2 kits". This also shows that on 1.21.1 `useItem` does not restore the count.
  - `kit_waits_twenty_ticks_between_uses`: "the second click, at once gave SUCCESS, expected CONSUME".
  - `offhand_kit_with_the_suit_on_repairs_the_placed_frame`: "the client results are PASS for the main hand and PASS for the off hand, expected PASS and SUCCESS".

  Both files were restored from their backups and compared with `cmp` before the final battery.

## Step 7: the real client, one variant (design §19.6)

I ran this on 1.21.1-neoforge, typing `scrap` where the brief says `rottame` (B15):

```
EXO_ACCEPT_EULA=true bash tools/client/client_shot.sh 1.21.1-neoforge /home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/task-6-shots "@attendi 12" "tp Exo 0.5 -60 0.5 0 15" "execute as Exo run exoframe debug wear scrap 3" "@attendi 2" "@tieni v 2" "@attendi 1" "tp Exo 0.5 -60 -1.5 0 -10" "item replace entity Exo weapon.mainhand with redstone_exoframes:repair_kit" "@attendi 3" "@click destro" "@attendi 1" "@scatto kit-messaggio" "@attendi 4" "@click destro" "@attendi 1.5" "@scatto kit-secondo"
```

- It exited 0 in 104 s, and `log-check.txt` is empty (0 bytes). The only proxy refusal was `sessionserver.mojang.com`, which is normal in offline mode.
- With pitch -10 the crosshair fell on the frame left with V, centered on its torso, so I did not need to change the angle.
- In `kit-messaggio` the action bar reads "Helmet: +45" and never shows the WHERE text. In `kit-secondo` it reads "Torso: +45": the wait was over, and in creative the kit stays in the first hotbar slot. Both texts were confirmed on a 960x30 crop of y 390-420, enlarged 2x.
- The WHERE message, had the client fallen through to `Item.use`, would have come from the use packet sent after the entity packets, and would have replaced the DONE text on the action bar.
- The shots, all in the git-ignored task folder:
  - `/home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/task-6-shots/kit-messaggio.png`
  - `/home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/task-6-shots/kit-secondo.png`
  - `/home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/task-6-shots/actionbar-crops.png` (the two action-bar crops)
  - `/home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/task-6-shots/icon-x16.png` (the generated icon, enlarged 16x)

## Files changed (25 in `d96e5fb`, plus `docs/arte/README.md` in `07d5a8c`)

- **Created:**
  - `src/main/java/com/toxineren/exoframes/content/RepairKitItem.java`
  - `src/main/java/com/toxineren/exoframes/gametest/RepairKitGameTests.java`
  - the four data files:
    - `src/main/resources-mc1.20.1/data/redstone_exoframes/recipes/repair_kit.json`
    - `.../advancements/recipes/equipment/repair_kit.json`
    - `src/main/resources-mc1.21.1/data/redstone_exoframes/recipe/repair_kit.json`
    - `.../advancement/recipes/equipment/repair_kit.json`
  - `src/main/resources/assets/redstone_exoframes/textures/item/repair_kit.png`
  - `src/main/resources/assets/redstone_exoframes/models/item/repair_kit.json`
- **Modified:**
  - Java: `ModItems.java`, `ModCreativeTabs.java`, `FrameInteractions.java`, `FrameSounds.java`, `RedstoneExoframes.java`, `DataGameTests.java`, `ChargerGameTests.java`, `GameTestKit.java`
  - resources: `lang/en_us.json`
  - tools: `tools/gen_data.py`, `tools/check_jars.sh`, `tools/check_art.sh`, `tools/art/gui.py`
  - docs: `tools/README.md`, `tools/art/README.md`, `README.md`, `docs/compat.md`

## Deviations from the brief's file list (all documentation that this task made untrue, or B10)

- **`GameTestKit.java`:** only the class Javadoc list of test classes (B10, F10.3).
- **`tools/art/gui.py`:** the docstring and the line-47 comment (B10). Added to `git add` explicitly, since the brief's list omits it.
- **`tools/README.md`:** besides the recipe procedure, the counts the ninth recipe made false (9 recipes/unlocks, 42 files, ventuno per albero, at three places), and the kit icon in the `check_art.sh` row and in the "not from here" paragraph.
- **`docs/compat.md`:** "otto ricette" → "nove" at lines 85 and 330 (Decision 3: the task that makes a sentence old fixes it). Also "A cosa serve" in `CompatItem` names `RepairKitItem`, next to "Uso".
- **`lang/it_it.json`:** not touched; it no longer exists (B12).

## Self-review

- **Rules:** comments cite only the design. No model or vendor names, no plan, task or ruling words. Javadoc and comments are in Italian with ASCII apostrophes; identifiers and assertion messages are in English. My added lines are within 120 characters, and the only non-ASCII character is "§". No fully qualified client class names (rule 8). `git diff --check` is clean.
- **Creative check:** `instabuild`, never `isCreative()`, in the new code.
- **Wait check:** it is only in `usePlaced`, so `clientResult` stays `SUCCESS` during the wait.
- **The registry is the truth:** a single `changeWorn` or `updatePlaced` per use. Consumption, the wait, the message, the refresh and the sound come only after a successful write; a refused write consumes nothing and says nothing.

## Concerns (none blocking)

1. **`README.md:11` still says "con otto ricette".** That is the long narrative of the earlier parts. The brief limits this task's `README.md` change to the art line, and design §19.1 item 8 gives `README.md` to Task 8, so I left it. Task 8 should update it, along with its test count.
2. **The client branch of `RepairKitItem.use` inside the suit is not proven here.** That is the `success` when the synced state shows a worn frame. Game tests cannot reach the client, and Step 7 proves the placed-frame path, which is `clientResult`. The in-suit client path is covered by Task 7's `m4b_shots.sh` (`tuta-kit`) and the PC checklist.
3. **The tooltip's two gray lines are only checked by key**, through `TEXT_KEYS` in the lang-file world test. No world test calls `tooltip`; the plan's ten tests do not include one.
4. **Duplicated test helpers in `RepairKitGameTests`.**
   - `condition(frame, slot)` repeats `RepairGameTests.condition` almost word for word.
   - `assertPlaced` repeats `RepairGameTests.assertDurabilities`.
   - The private `Field` fixture overlaps `GameTestKit.Bench`: players, frames, sounds and cleanup, but without the station. I did not use `Bench`, so the kit tests place no station block.

   I left all three private rather than restructure `GameTestKit` in this task. Whether to merge them is the coordinator's call.
5. **`docs/compat.md` "Limiti noti" relays the client facts of ruling B3** (the base game's client skips `Item.use` during the wait and tries the other hand) as [javap], from the preflight. I did not re-run `javap` myself.
