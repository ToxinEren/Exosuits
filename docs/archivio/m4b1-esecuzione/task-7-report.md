# Task 7: m4b_shots.sh, the reference shots and the dedicated server — report

**Status:** DONE_WITH_CONCERNS. The concerns are below; none blocks the task.

**Commit:** one, on `m4-stazione`, not pushed: `6cce674` "tools: la sequenza m4b_shots.sh (riparare e il kit nel client vero) e gli scatti di riferimento della 4b-1".
- It is signed (`gpgsig` 1) and carries the two attribution lines. `git show --check` is clean.
- It sits on `7d52bd6`, the coordinator's memory commit made while I worked. That commit touched only `docs/memoria/{LEGGIMI,mappa,regole}.md`.
- I amended my own unpushed commit twice:
  - from `c723cd6`, to give `m4b_shots.sh` mode 100755 like every other sequence script;
  - from `0fb7b32`, to correct two texts after the final review (what `kit-tuta` proves, and the `FRAME_RECT` wording; see concerns 1 and 2). This changed comments and README text only, no script logic.
- The working tree is clean. No run folder, scratch image or log is committed.

28 files: `tools/client/m4b_shots.sh` (new), `tools/client/m4a_shots.sh`, `tools/client/measure_lib.sh`, `tools/client/README.md`, 14 new PNGs in `docs/test-in-gioco/m4b-screenshot/` and 10 redone PNGs in `docs/test-in-gioco/m4a-screenshot/`.

All run folders, logs and scratch copies are in `/home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/task-7-shots/` (git-ignored). Each variant has these subfolders: `<v>/m4b/`, `<v>/m4a/`, `<v>/server/`, and `<v>/colori-suoi/` (forge and neoforge only). Next to them sit the console logs `<v>/m4b-run1.txt`, `m4a-run1.txt`, `server-run.txt`, `m4b-final-checks.txt` and `m4a-final-checks.txt`. The negative tests are in `negative/`, and the final battery logs are `final-*.txt`.

## What I implemented

### `tools/client/m4b_shots.sh` (new, in the form of `m4a_shots.sh`)

- **Header:** the eleven steps of the brief, each with what to look at in its shots, written from the actual shots, plus the seven checks. It also states the measured-shot rules with the two new ones (4 s after an action-bar message, 3 s after the held item changes).
- **Ruling B5's two exceptions:**
  - `kit-telaio` is taken 1.5 s after the kit's message, with the message still on screen and the kit's 20-tick wait over.
  - `FRAME_RECT` comes from the first variant's own difference, widened by 8 pixels per side.
- **The rest of the header:** "Non prova", the durations, and the exits. It cites the design (§19.5, §19.4, §19.6, §5.12), never the plan.
- **Shared behaviour with `m4a_shots.sh`:**
  - It unsets `EXO_SHOT_SERVER_CONFIG`, `EXO_SHOT_CLIENT_PREFS` and `EXO_SHOT_MAIN_HAND`.
  - An unknown variant exits 2 before anything else, even with `M4B_SOLO_CONTROLLI=1`.
  - `M4B_SOLO_CONTROLLI=1` reruns the checks only. A non-empty `log-check.txt` still fails, and the OK line ends with "(esecuzione saltata, solo i controlli)".
  - The checks run only when all eight shots exist. The output lines are `ok`/`KO`, then `OK`/`FAIL`, with exits 0/1/2.
- **Steps:** exactly the brief's, with `scrap` for `rottame` (B15) at steps 4 and 10. There are 43 client steps.
- **Checks:** exactly the brief's seven: `ripara`, `materiale`, `tutto`, `icona`, `kit-telaio`, `kit-messaggio`, `kit-tuta`. The rects are the brief's, with `HUD_CORNER_RECT=140x70+4+466` for the shared piece.
- **Thresholds:** each is half the 1.21.1-neoforge value, rounded down to the ten, with the measured value and its box beside it.

  | Threshold | Value | Measured |
  |---|---|---|
  | `RIPARA_MIN` | 240 | 496 |
  | `BRIGHT_MIN` | 430 | 864 (floor 280) |
  | `MATERIAL_MIN` | 630 | 1276 |
  | `TUTTO_MIN` | 1000 | 2016 |
  | `KIT_FRAME_MIN` | 62600 | 125208 |
  | `KIT_MESSAGE_MIN` | 360 | 732 |
  | `KIT_SUIT_MIN` | 1470 | 2940 |

- **`MESSAGE_RECT=128x24+416+392`:** confirmed. "Torso: +45" measures `108x16+426+396` on all four variants.
- **`FRAME_RECT=960x406+0+0`:** the measured box `960x398+0+0` widened by 8 per side, kept inside the shot (see concern 1).

### `tools/client/m4a_shots.sh`

- **Deferred B1, the second line of the reply:** a new `REPLY_HEIGHT_MIN=30` sits beside its measured values.
  - The two-line boxes are 32 and 34 px tall. A first line alone is 16 and 14; a single line at the one-line top (y 458) is at most 16.
  - The `risposta` check now also requires each reply's difference box to be at least that tall. I chose the box height over the lower band `260x20+518+466`. That band also catches the lower half of a single line drawn at the one-line top (rows 458–473 overlap 466–473), so a reply that lost its second line could still pass it.
  - Header and `checks()` updated. RED/GREEN is below.
- **Deferred J7:** step 6's "da guardare" text now names the material box: the iron ingot, lit, with no number in creative. It also names "Repair" and "All: 0" off with dim labels, and says the row is the same in every screen shot.
- The "Non prova" list now names the repair and the kit (proved by `m4b_shots.sh`). I also rejoined a stray short comment line in that paragraph.

### `tools/client/measure_lib.sh`

The header now also names `m4b_shots.sh`.

### `tools/client/README.md`

- The usage line for `m4b_shots.sh`.
- A new `m4b_shots.sh` section after `m4a_shots.sh`:
  - the phases, with what to look at;
  - the rects, and the checks table with the values measured on the four variants;
  - the thresholds paragraph with B5's two exceptions;
  - "OK non dice…", the reference shots and "La sequenza non prova".
- Two new rules in the measured-shot rules list. I checked their timings with javap on the 1.21.1 `Gui`:
  - the action bar lasts 60 ticks and fades over the last 20;
  - the item name lasts 40 ticks and fades over the last 10.
- For m4a:
  - J7: the `stazione-aperta` text names the repair row;
  - J7: the reference-shot sentence says the shots were redone in 4b-1 with the repair row, and that `risposta` and `risposta-lucchetto` are in `m4b-screenshot/`;
  - J7: the "La sequenza non prova" list names the repair and the kit;
  - B1: the `risposta` table row has `REPLY_HEIGHT_MIN` with its values.
- `m4b_shots.sh` added to the `measure_lib.sh` paragraph and to the three environment-variable rows (it unsets all three).
- `m4b_shots.sh` durations added to "Quanto dura".

### Reference shots

Each was converted with `convert … -strip -define png:exclude-chunks=date,time`.

- **`docs/test-in-gioco/m4b-screenshot/`** (14 new): for `1.20.1-forge` and `1.21.1-neoforge`, `rotto`, `riparato`, `tutto`, `kit-telaio` and `tuta-kit` from m4b, plus `risposta` and `risposta-lucchetto` from m4a.
- **`docs/test-in-gioco/m4a-screenshot/`** (10 redone): `stazione-aperta`, `scelta-torso`, `smontato` and `rinforzato` from m4a, plus `stazione-colori-suoi`.
  - `stazione-colori-suoi` came from the separate `client_shot.sh` run of the 4a recipe, with `debug place scrap`.
  - That run exited 0 with an empty `log-check.txt`: 93 s on neoforge, 92 s on forge.
- **Chunk check:** the coordinator's Python check reports `ok` for all 24 files, with only IHDR, IDAT and IEND.
- **Pixel identity:** `compare -metric AE` gives 0 between each file and its source shot, so the committed images are the ones I looked at.
- **Viewed with the Read tool:** every one of the 24. The 1.21.1-neoforge set and 1.20.1-forge `tuta-kit` were viewed through their pixel-identical source files, and the rest as the committed files.

## Tests and results

| What | Command | Result |
|---|---|---|
| Steps selftest | `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| Steps dry run | `EXO_SHOT_STEPS_ONLY=true bash tools/client/m4b_shots.sh 1.21.1-neoforge <dir>` | `OK passi: 43`, then `FAIL … mancano gli scatti`, exit 1 |
| Empty folder | `M4B_SOLO_CONTROLLI=1 bash tools/client/m4b_shots.sh 1.21.1-neoforge <empty>` | `FAIL 1.21.1-neoforge: mancano gli scatti: rotto riparato tutto kit-prima kit-telaio kit-telaio-dopo tuta-prima tuta-kit`, exit 1 |
| Unknown variant | `1.19-forge`, with and without `M4B_SOLO_CONTROLLI=1`; also no arguments | exit 2 in each case |
| m4b, the four variants | `EXO_ACCEPT_EULA=true bash tools/client/m4b_shots.sh <v> …/task-7-shots/<v>/m4b`, one at a time | seven `ok`, `OK <v>`, exit 0, `log-check.txt` 0 bytes on each. 185 s neoforge, 188 s 1.20.1-forge, 183 s 1.20.1-fabric, 183 s 1.21.1-fabric (`client_shot.sh` 168/171/166/165 s) |
| m4a, the four variants | `EXO_ACCEPT_EULA=true bash tools/client/m4a_shots.sh <v> …/<v>/m4a` | nine `ok`, `OK <v>`, exit 0, empty `log-check.txt` on each. 164/170/150/162 s. Values as before, `risposta` 1040 in `198x32+522+450` and 1484 in `192x34+522+450` |
| Final checks on all eight folders | `M4B_SOLO_CONTROLLI=1` and `M4A_SOLO_CONTROLLI=1`, final scripts | 7 ok / 9 ok on each variant, exit 0 |
| Dedicated server, the four variants | scratch helper (below): `eula=true`, `rm -rf versions/<v>/run/world`, the minimal config, `./gradlew --console=plain :<v>:runServer` until `Done (`, then `stop` | see the next table |
| Build | `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` | `BUILD SUCCESSFUL` (52 tasks up-to-date: no Java changed) |
| JUnit, fresh | `./gradlew --console=plain :<v>:test --rerun` for the four, then the plan's count | 443 on each variant, 0 failures and 0 errors, XML from 22:36. 443 is the brief's 445 minus 2 (B12). |
| Source, jar, data and art checks | `bash tools/check_sources.sh`, `check_jars.sh`, `check_data.sh`, `check_art.sh` | `OK sources`, `OK jars`, `OK data`, `OK art` |
| Measuring tool selftest | `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| Game tests | `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh` (171 s) | four lines `OK <v>: 281 test obbligatori passati, nessun avviso fuori elenco` |
| Mutation, client `pass` | `RepairKitItem.java:98-99` made to return `pass` always, then `m4b_shots.sh 1.21.1-neoforge …/mutation-client-pass/m4b` (193 s), then the file restored from its backup | seven `ok`, `kit-tuta` with the same measures: it cannot see the client result (concern 1). After the restore `git diff` is empty, and the rebuild gives `BUILD SUCCESSFUL` (neoforge `compileJava` from cache), `OK jars` and 443 JUnit on each variant |
| Lint | `shellcheck -x` (from `tools/client`) on `m4a_shots.sh` and `m4b_shots.sh`; `git diff --check`; widths ≤ 120 characters; the forbidden-names grep of `regole.md` on the changed files | clean. `measure_lib.sh` alone keeps its SC2154 for `measure`, which predates this task (same at HEAD). |

### The dedicated server

| Variant | Result | `check_log.py client` | material WARN | first-use WARN |
|---|---|---|---|---|
| 1.21.1-neoforge | `Done (0.828s)`, then `Stopping the server` | silent, exit 0 | 1 | 0 |
| 1.20.1-forge | `Done (3.385s)` | silent, exit 0 | 1 | 0 |
| 1.20.1-fabric | `Done (3.107s)` | silent, exit 0 | 1 | 0 |
| 1.21.1-fabric | `Done (1.007s)` | silent, exit 0 | 1 | 0 |

- **Each run:**
  - The material WARN is the line `station.repairMaterialScrap: minecraft:no_such_item is not an item that can be paid with, using minecraft:iron_ingot`, from `Redstone Exoframes`, just after `Done (`.
  - No `Config file` line appears, and the mod left the minimal file unchanged.
  - Each `latest.log` is dated this run (22:24–22:25) and is copied to `<v>/server/latest.log`.
  - The config file was removed after each run.
- **How `stop` reached the server:** `run/server.properties` has RCON off. The helper starts Gradle with its stdin on a FIFO held open, waits for `Done (`, and writes `stop` into the FIFO. Gradle exited 0 in 17–23 s per variant.
- **The helper** is `<scratchpad>/dedicated.sh`. It is scratch, not committed.

## TDD evidence (scripts: the checks must be able to fail)

### RED for B1

The previous `m4a_shots.sh` (from `7d52bd6`) was run with `M4A_SOLO_CONTROLLI=1` on copies of good m4a shots, with the second line erased by pasting the lower band from the shot before the reply:
- **slot reply:** `ok risposta: slot occupato pixel=792 riquadro=198x16+522+450 …`, so the old check accepted a one-line reply;
- **lock reply:** `ok … lucchetto pixel=796 riquadro=192x14+522+450 …`.

### GREEN for B1

The new script on the same copies:
- `KO risposta: slot occupato pixel=792 riquadro=198x16+522+450 …` and `FAIL … controlli falliti: risposta`;
- the lock copy is KO too;
- on the untouched copy: `ok risposta: … 198x32 … 192x34 …`.

### m4b: nine altered copies of the neoforge shots

Each was run with `M4B_SOLO_CONTROLLI=1`, and each fails its target. Log: `…/task-7-shots/negative/m4b-negative.txt`.

| Copy | Checks that fail |
|---|---|
| (a) `riparato` = `rotto` | `ripara` and `materiale` |
| (b) `rotto` = `riparato` | `ripara`: yellow in `rotto`; `materiale`: difference 0 |
| (c) `tutto` = `riparato` | `tutto` |
| (d) a 16×16 magenta square on the hotbar kit | `icona` (256 magenta); `kit-telaio` too (box `960x522`) |
| (e) `kit-telaio-dopo` still with the message | `kit-telaio` (box `960x412` > 406) and `kit-messaggio` |
| (f) no message | `kit-messaggio` |
| (g) `tuta-kit` = `tuta-prima` | `kit-tuta` |
| (h) a mark on the action bar of `tuta-kit` | `kit-tuta` (8624 in the shot against 7311 in the group and corners) |
| (i) a 512-px band at the action bar | `kit-messaggio` (box `512x17+224+396`) |

### First m4b run

It ran with provisional thresholds (10; `BRIGHT_MIN` 280; `FRAME_RECT` the whole shot) and passed. I then set the thresholds from that run. The other three variants ran with the final thresholds.

## What the shots show (all looked at)

- **`rotto`:** "Scrap Helmet", "Broken" in gray, "0 / 180", the empty bar; the box with the ingot and "1"; "Repair" lit and "All: 1".
- **`riparato`:** "Damaged" in yellow, "45 / 180", the yellow bar at a quarter; the box off with the ingot veiled; both buttons off.
- **`tutto`:** "Intact" in green, "180 / 180", the full green bar.
- **`kit-telaio`:** "Torso: +45" on the action bar, and the torso plates turned from black to brown.
- **`tuta-prima`:** the bar-only HUD and no vignette.
- **`tuta-kit`:** the full HUD with the silhouette (yellow helmet) and the vignette reflections in the top corners.
- **`kit-prima`:** the kit icon in the hotbar and the kit model in hand, on 1.20.1-forge too. No magenta on any variant.
- **m4a station shots:** the repair row everywhere, with the ingot lit and no number, and "Repair" and "All: 0" dim.

## Concerns

1. **`kit-tuta` does NOT prove the kit's client-side result inside the suit.** The coordinator's note expected it to, and the Task 6 cannot-verify rests on it.
   - **Mutation test:** I made the client branch of `RepairKitItem.use` return `pass` always (`RepairKitItem.java:98-99`) and ran `m4b_shots.sh` once on 1.21.1-neoforge (`…/task-7-shots/mutation-client-pass/`). All seven checks passed with the same measures (`kit-tuta`: silhouette 2940, shot 7311).
   - I then restored the file from its backup. `git diff` is empty, the tree is clean, and a rebuild gives `OK jars` and 443 JUnit.
   - **Why:** `MultiPlayerGameMode.useItem` sends the use packet whatever the client's `Item.use` returns. At step 10 the off hand is empty, so a client `pass` only lets the loop try the empty off hand: the server still repairs and the HUD still comes back.
   - **What `kit-tuta` does prove:** a real right click inside the suit reaches the kit's server use, the HUD returns whole (silhouette and vignette), and nothing else on screen changes.
   - **Texts corrected:** the script header, the README `kit-tuta` row and both "non prova" lists, which now name the client result as not proven.
   - **Still open:** whether the same click also uses an off-hand item stays with the PC checklist (the shield step of Task 8).
   - **Possible follow-up for the coordinator** (not done; it changes the brief's sequence): put bone meal in the off hand at step 10. With a client `pass`, the off hand's use would grow grass in view and fail `kit-tuta`'s "nothing outside the HUD and corners".
2. **`FRAME_RECT` is wide: `960x406+0+0`.**
   - At the brief's camera (0.5 −60 0.5, pitch −40, one block below the frame), the frame fills the view above the action bar. The torso change reaches the screen edges: the measured box is `960x398+0+0` on all four variants, and the diff mask shows the top plates plus both shoulders.
   - The rect excludes only the lowest 134 rows: the hotbar, and the lower parts of the message and of the held kit. The kit's upper part (from y about 270) and message rows 396–405 are inside it. I corrected the wording in the script, the README row and the README paragraph.
   - It still catches the failures that matter: a changed hotbar (box 522 tall) and a message left in `kit-telaio-dopo` (box 412). Both were shown above.
   - A camera a few blocks back would give a tighter frame box. The brief fixes the camera, so I did not change it.
3. **Stale off-hand icon under the station screen (vanilla behaviour, not changed).**
   - In `riparato` and `tutto`, the off-hand slot under the screen still shows the iron ingot, while the server's off hand is empty: the `execute unless data … Slot:-106b` check passed.
   - `ServerPlayer.tick` broadcasts only the open menu (javap on 1.21.1: `containerMenu.broadcastChanges()` only). The station menu has no off-hand slot, so the client sees the off hand empty only when the screen closes (`kit-prima` has none).
   - The station's own widgets are right, because they read the count from the view. A player paying from the off hand sees the ingot there until closing.
   - This is written in the script header and the README, and the reference shots show it. The PC checklist (Task 8) may want a line on it. A fix, such as broadcasting the inventory menu after `Payment.take`, would be code outside this task.
4. **`BRIGHT_MIN` 430 does not separate a lit box (864) from a switched-off one (620, the veiled icon).** The brief's rule gives 430. A box that never lights is caught by `materiale`'s difference part and by `ripara` (copies (a) and (b)). This is written beside the threshold.
5. **`README.md:40` and `tools/README.md:6` list the sequence scripts without `m4b_shots.sh`.** `README.md:40` also still says m4a has "otto controlli". §19.1 item 8 gives both files to Task 8, so I left them. Also for Task 8: a head note in `docs/test-in-gioco/m4a-stazione.md` for the redone `m4a-screenshot/` references, which now show the repair row (`docs/memoria/come-si-fa.md` asks for one when a graphic that an older part shows changes; §19.1 item 8 gives that file to Task 8).
6. **A forward reference.** The m4b header and README section point to `docs/test-in-gioco/m4b1-riparare.md`, which Task 8 writes (named in design §19.5). The same was true of `m4a_shots.sh` before.
7. **The old config file in `versions/<v>/run/config/` is gone.** Each held a 3c-era default `redstone_exoframes.json` (15 November). Following Step 5, I overwrote it with the minimal file and removed it after the run. The folders are git-ignored, and the next `runServer` writes the defaults again.
8. **The JUnit count.** The build was up to date, so I reran the four test tasks with `--rerun` for fresh XML: 443, matching B12 (not the brief's 445).

## Self-review

- **Completeness:**
  - Steps 1–7 of the brief are done.
  - The coordinator's notes are applied: B15, B12, B5 stated in the header, B1, J7, `kit-tuta` and `icona` on four variants, `check_log` scope `client`, the folders, and the chunk check.
- **Form:**
  - The script follows `m4a_shots.sh`.
  - Comments are in Italian with ASCII apostrophes; "§" is the only non-ASCII character.
  - It cites only the design; no plan, task or ledger words. No model or vendor names, and no personal data.
  - Lines are at most 120 characters, and `shellcheck` is clean.
- **Fixed during self-review:**
  - Two `verdict` calls passed the expected text as two arguments. Each now uses one `want` string.
  - Seven lines in `m4b_shots.sh` were over 120 characters.
  - I removed an unverified README claim about the screen covering the item name.
  - After the final review, two overclaims in the committed texts:
    - `kit-tuta` was described as proving the client-side success. The mutation run disproved it, and the texts now say what it proves (concern 1).
    - `FRAME_RECT` was described as leaving out the whole held kit and message. Only their lower parts are left out (concern 2).
  - I also confirmed in `StationMenu.java:171-178` that the menu holds only inventory slots 9–35 and hotbar slots 0–8, with no off-hand slot. The committed docs state this.
- **Not built (YAGNI):**
  - No change to `client_shot.sh`: its selftest covers the step forms, and `Escape` is checked at run time.
  - No helper beyond what the checks need.

## Fix round 1 (rulings B17 and B18)

**Status:** DONE_WITH_CONCERNS: one deliberate deviation in `kit-tuta`, explained below.

**Commits** on `m4-stazione`, on top of your `d78b4f8` (no amend, not pushed), both signed (`gpgsig` 1), with the two attribution lines and `git show --check` clean:
- `779e3e1` station: il lingotto pagato dalla seconda mano lascia subito la mano anche sul client, con la stazione aperta (`frame/Payment.java`, +8 −2)
- `2f810c5` tools: m4b_shots.sh, il kit nella tuta in sopravvivenza con la farina d'ossa nella seconda mano e il controllo della seconda mano pagata (`m4b_shots.sh`, `tools/client/README.md`, six reference shots)

Run folders: `/home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/task-7-shots/fix1/` (git-ignored).

### B18: the off-hand payment shows on the client at once

**javap facts, on 1.20.1 and 1.21.1 (mapped merged jars):**
- `InventoryMenu.isHotbarSlot(i)` is `(i >= 36 && i < 45) || i == 45`, and `InventoryMenu.SHIELD_SLOT = 45` (the off hand).
- `ClientPacketListener.handleContainerSetSlot` handles the container id in this order:
  - `-1`: the carried item;
  - `-2`: `player.getInventory().setItem`;
  - otherwise, if the id is `0` and `isHotbarSlot(slot)`: `player.inventoryMenu.setItem(slot, stateId, stack)`. This branch does not look at the open menu.
  - only after that, the open menu's id.
- So a containerId 0 update of slot 45 reaches the off hand while the station is open, on both versions. The `-2` fallback was not needed.
- On the server:
  - `ServerPlayer.tick` broadcasts only `containerMenu`.
  - `AbstractContainerMenu.broadcastChanges` syncs the slots, then sends the carried item only if it differs from `remoteCarried`. The inventory menu's carried item stays empty while another menu is open, so the extra broadcast sends no carried packet.
  - Non-hotbar slots of id 0 are ignored by the client while another menu is open, and the station menu syncs them anyway.

**Code:**
- `Payment.take`, the only path of every station payment, now ends `if (taken > 0) { inventory.setChanged(); player.inventoryMenu.broadcastChanges(); }`.
- Its Javadoc, in Italian with ASCII apostrophes, says why. The server sends only the open menu, and the station menu has no off-hand slot, so the client would see the paid off hand still full until the screen closes (design M4 §19.4, choice 9). It also says the client applies the inventory menu's update to the off-hand slot with another menu open, on both versions.

**The check:** `seconda-mano`, the difference between `riparato` and `rotto` in `OFFHAND_RECT=44x38+240+502`, must be at least `OFFHAND_MIN=460`.
- The rect is the measured difference box: the visible part of the off-hand slot under the screen.
- The count is 927, the same on all four variants.
- The rect leaves out the first-person off hand at the left of the screen, which empties too: 20855 pixels in `213x209+0+331`.

### B17: the kit's client result inside the suit

**Step 10 now runs in survival**, in this order:
1. `debug wear scrap 3`, then `gamemode survival`.
2. One kit in the main hand (`execute if data … Slot:0b, id repair_kit`).
3. `item replace … weapon.offhand with minecraft:bone_meal 4`, then three assertions:
   - `execute if data … Slot:-106b, id bone_meal`;
   - `execute store result score #farina exo_m4b run clear Exo minecraft:bone_meal 0`;
   - `execute if score #farina exo_m4b matches 4`.

   The `exo_m4b` objective is created first. `clear` with 0 counts without removing, with the same syntax on both versions, which avoids `Count:4b` versus `count:4`.
4. `execute if block 0 -61 -6 minecraft:grass_block` and `… 0 -60 -6 minecraft:air`: the crosshair's block, where bone meal grows grass and flowers.
5. 11 s, then `tuta-prima`, the click, 4 s, then `tuta-kit`.
6. `execute unless data … Slot:0b` (the kit consumed), then the same three bone-meal assertions: still 4.

**Why a sequence assertion and not a check of its own:**
- It is the server's own count, exact and version-independent.
- It is the same form as the other inventory assertions of the sequence (the off-hand ingot, the hotbar ingots).
- It stops the run at the failing step, with the reply in `rcon.log`.
- `tuta-kit` is taken before the after-click assertions, so a failing run still has all eight shots, and `kit-tuta` also reports the visual evidence.
- A pixel check of the off-hand "4" would depend on the client's font and display.

**Deviation: `kit-tuta` had to change.**
- With the kit consumed in survival, the click changes three more places that sit outside the HUD group and the corners:
  - the armor row above the hearts: the repaired helmet gives 2 armor points, so the row appears (2412 pixels, the whole `162x18+298+442`);
  - hotbar slot 0, the kit gone (716 pixels in `32x28+304+504`, inside `32x32+304+502`);
  - the right hand in first person, where the suit's arm replaces the kit (58300 pixels in `286x273+674+267`).
- The old "nothing outside the HUD and the corners" condition therefore failed: 67505 pixels against 17597.
- **New condition:**
  - the silhouette still differs by at least `KIT_SUIT_MIN`;
  - the whole-shot difference must equal the sum over the group, the three corners top-left, top-right and bottom-left, `ARMOR_RECT`, `SLOT0_RECT` and `HAND_RECT`, minus `HUD_CORNER_RECT`.
- `HAND_RECT=294x281+666+259` is the measured hand box widened by 8 and kept inside the shot, as with `FRAME_RECT`. It contains the bottom-right corner, so that corner is no longer counted on its own, and the regions do not overlap otherwise.
- The check therefore still guards the rest of the screen: the off hand with its bone meal and "4", and the ground. Copies k and l below show it.
- The ruling did not foresee this. If you would rather have a different form, it is one function.

### Runs

**m4b, final script, one variant at a time:** eight `ok`, `OK <v>`, exit 0 and an empty `log-check.txt` on each.

| Variant | Total | `client_shot.sh` |
|---|---|---|
| 1.21.1-neoforge (a fresh run with the final script and the restored source) | 191 s | 173 s |
| 1.20.1-forge | 204 s | 186 s |
| 1.20.1-fabric | 190 s | 170 s |
| 1.21.1-fabric | 197 s | 178 s |

- `seconda-mano` is 927 on all four.
- `kit-tuta`'s whole-shot total: 67505 / 67487 / 67412 / 67409, always equal to the expected parts.
- The other checks have the values of the first round.
- A checks-only rerun on the four folders gives 8 ok each.

**m4a on 1.21.1-neoforge:** nine `ok`, exit 0, empty `log-check.txt`, 161 s. `stazione-aperta`, `scelta-torso`, `smontato`, `rinforzato`, `risposta` and `risposta-lucchetto` are pixel-identical to the first round (AE 0): nothing else moved.

**Negative copies of the neoforge shots**, all failing as targeted (`fix1/negative/`):
- j, the off-hand slot pasted back from `rotto`: `seconda-mano` KO, 0 pixels.
- k, the off-hand count area painted: `kit-tuta` KO, 67636 against 67505.
- l, a patch on the ground near the crosshair: `kit-tuta` KO, 68466.
- m, `tuta-kit` = `tuta-prima`: `kit-tuta` KO.

**Mutation 1 (B17):** `RepairKitItem.java:98-99` forced to return `pass`, the `Payment` change in place, m4b on neoforge (`fix1/mutation-client-pass/`).
- The run stopped with `ERRORE: comando rifiutato o non riuscito: "execute if score #farina exo_m4b matches 4"`, after `clear` replied "Found 3 matching item(s) on player Exo". `client_shot.sh` exited 1 and m4b gave FAIL.
- `kit-tuta` was KO too: 181170 against 76722 expected, because tall grass and a flower grew where the crosshair points and the off-hand slot showed 3.
- The file was restored from its backup.

**Mutation 2 (B18):** the `broadcastChanges()` line removed from `Payment.take`, m4b on neoforge (`fix1/mutation-no-broadcast/`).
- `KO seconda-mano: riparato contro rotto pixel=0 riquadro=0x0+0+0`; the other seven checks were ok.
- The file was restored from its backup.
- After both mutations `git diff` held only the intended changes. The final neoforge run and the four builds came after the restore.

**End-of-task commands:**

| Command | Result |
|---|---|
| The four builds and `collectJar` | `BUILD SUCCESSFUL in 32s`; the four test tasks ran (the code changed) |
| JUnit count | 443 on each variant, 0 failures and 0 errors, XML at 23:34 |
| Source, jar, data and art checks | `OK sources`, `OK jars`, `OK data`, `OK art` |
| The two selftests | `OK arm_measure`, `OK passi` |
| `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh` (141 s) | four lines `OK <v>: 281 test obbligatori passati, nessun avviso fuori elenco` |

### Reference shots

- **Redone:** the shots that changed, i.e. `riparato`, `tutto` and `tuta-kit` of `1.20.1-forge` and `1.21.1-neoforge` (six files, AE 35876–123288 against the committed ones).
  - `riparato` and `tutto`: the off-hand slot under the screen is now empty.
  - `tuta-kit`: survival, the suit's arm where the kit was, bone meal ×4 in the off hand, the armor row, the full HUD with the vignette.
- **Kept:** `rotto` and `kit-telaio` are pixel-identical (AE 0), and so are the m4a ones.
- **Checks on the six:** stripped with `convert … -strip -define png:exclude-chunks=date,time`, pixel-identical to their sources (AE 0), chunk check `ok` (IHDR, IDAT and IEND only), and each committed file looked at with the Read tool.

### Texts

- **`m4b_shots.sh` header:**
  - steps 5, 6, 9 and 10;
  - the new check;
  - `kit-tuta`: what it proves now, the expected parts, and the mutation result;
  - "Non prova": no longer lists the client result. It still names the kit held in the off hand, and a shield or food in place of the bone meal, for the PC checklist;
  - durations and "otto controlli".
- **Comments:** threshold and rect comments with the four variants' values. `CORNER_BOTTOM_RIGHT` is removed (it sits inside `HAND_RECT`).
- **`tools/client/README.md`, m4b section:** the same, plus the new rects, the `seconda-mano` row, the rewritten `kit-tuta` row, the off-hand sync explained in the intro, and "Quanto dura".

### Concerns of the first round, now

- Concern 1 is resolved: the bone-meal assertions prove the client result, shown by mutation 1.
- Concern 3 is resolved: the off-hand sync is fixed and checked by `seconda-mano`, shown by mutation 2.

### Remaining concerns

1. **`kit-tuta`'s new form** (see "Deviation" above). It is your call whether to keep it.
2. **The crosshair hits `0 -61 -6` only 4 cm past the edge of `0 -61 -5`** (eye at 2.673 in the suit, pitch 60). Both blocks are grass with air above in the flat world, so bone meal would act on either. The assertion names the computed one, and mutation 1 proved bone meal does act there.
3. **For Task 8, unchanged from the first round:**
   - `README.md:40` and `tools/README.md:6` should name m4b;
   - `m4a-stazione.md` needs a head note.
4. **The bone-meal precondition on the other three variants.** A passing run keeps the count at 4 either way, and mutation 1 ran only on neoforge. So I checked that `tuta-prima` shows the block outline, i.e. a targeted block within reach, on every variant.
   - The outline's bottom-edge band `160x2+400+275` has a mean gray of 0.221 on all four, against 0.356 for the grass just below.
   - The crop `180x140+390+145` matches neoforge with AE 0 (1.21.1-fabric), 1 (1.20.1-fabric) and 108 of 25200 (1.20.1-forge). The forge difference is grass shading, which differs slightly between the versions, as m4c records.
   - Both mutations were proven on 1.21.1-neoforge only.
5. **Superseded design text, for you to record (Task 8, §20).** Design §19.5 still describes:
   - the kit-in-suit step in creative;
   - `kit-tuta` as "nessuno fuori dal gruppo dell'HUD … e dai quattro angoli";
   - seven checks, with no off-hand sync check.

   The script follows the rulings B17 and B18 and cites §19.5. I did not edit the design.
6. **`docs/compat.md:277`** describes the station payment through `Payment.take` without the new inventory-menu broadcast. It is not false, but now incomplete; it is outside this round's files (Task 8's rereading of `compat.md`).
7. **Not done (optional): the header's exceptions paragraph** still names only `FRAME_RECT` as taken from the first variant's own difference. `OFFHAND_RECT` and `HAND_RECT` are too; their constants' comments and the README say so. I left the paragraph as is, to keep to the two commits without an amend.

## Fix round 2 (review L1, L2)

**Status:** DONE_WITH_CONCERNS. The one concern is `NUMBER_MIN` 20 instead of the brief's 24 (see L2). L3 and L4 were not touched (deferred).

**Commits** on `m4-stazione`, on top of your `72e5e9c`, both signed (`gpgsig` 1), with the two attribution lines, `git show --check` clean, no amend, not pushed:
- `24f66ac` station: il posto della seconda mano pagata al client con il pacchetto di un posto dell'inventario, non il menu dell'inventario intero (`frame/Payment.java`, plus the four texts that described the broadcast)
- `586cdd1` tools: m4b_shots.sh, materiale misura anche il numero del riquadro del materiale

**How I split the commits:** the L1 text lines sit in the same two tool files as the L2 changes, so I wrote L1-only copies of them (HEAD plus the L1 text edits), staged those with `Payment.java`, and committed. Then I restored the full tested files and committed the rest. The tree at `586cdd1` is byte-identical to the files the runs used (`cmp`).

Run folders: `/home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/task-7-shots/fix2/`.

### L1: the -2 packet instead of the inventory-menu broadcast

**Code (`frame/Payment.java`):**
- `take` records whether a stack it shrank is the off-hand stack (`stack == inventory.offhand.get(0)`).
- After the loop, and only then, it sends `player.connection.send(new ClientboundContainerSetSlotPacket(INVENTORY_SLOT, 0, Inventory.SLOT_OFFHAND, inventory.getItem(Inventory.SLOT_OFFHAND)))`.
- `INVENTORY_SLOT = -2`, a private constant with its Javadoc.
- The `player.inventoryMenu.broadcastChanges()` call is gone.
- The method Javadoc now says three things:
  - the off-hand slot is sent with the inventory-slot packet, as vanilla does when it puts an item back into the inventory;
  - the client applies it with any menu open, on both versions, while hotbar and main inventory come from the station menu;
  - why not the whole inventory menu: the client drops its slots 0-35, armor included, while another menu is open, and the server would still mark them as sent, so an armor piece changed during the same screen would stay stale on the client after closing.

**javap facts, 1.20.1 and 1.21.1 (mapped merged jars):**
- `Inventory.SLOT_OFFHAND = 40`, and `Inventory.offhand` is public.
- `ClientboundContainerSetSlotPacket(int, int, int, ItemStack)` exists, and the constructor copies the stack (`ItemStack.copy` before `putfield itemStack`).
- `ServerPlayer.connection` is public, and `send(Packet<?>)` is on `ServerGamePacketListenerImpl` (1.20.1) or inherited from `ServerCommonPacketListenerImpl` (1.21.1).
- Vanilla `Inventory.placeItemBackInInventory(ItemStack, boolean)` sends exactly `new ClientboundContainerSetSlotPacket(-2, 0, slot, getItem(slot))` through `((ServerPlayer) player).connection` (offsets 84-110).
- The client side of `-2` (`player.getInventory().setItem`, whatever menu is open) was established in the first fix round.

**Texts:**
- `m4b_shots.sh`: step 6 and the `seconda-mano` description.
- `tools/client/README.md`: the m4b intro (which also says why the whole menu isn't sent) and the `seconda-mano` row.
- No text still describes the inventory-menu broadcast as the mechanism; the one remaining README mention is the new sentence explaining why it isn't sent.

**Correction of my first fix round:** this report's line 246 ("Non-hotbar slots of id 0 are ignored by the client while another menu is open, and the station menu syncs them anyway") was wrong for inventory-menu slots 0-8 (the 2x2 grid and the armor). The station menu has no such slots, so the broadcast marked the armor slots as sent while the client dropped them. That is the defect L1 fixes.

### L2: the number of the material box

**Code (`m4b_shots.sh`):**
- `NUMBER_RECT=12x16+350+162` and `WHITE=FFFFFF`.
- `NUMBER_MIN=20`, with the measured values beside it: 48 in `10x14+350+162` on all four variants; 0 in `riparato` and in the creative lit box without a number.
- On the brief's "threshold 24": half of 48 is 24, and the script's rule (header, and the plan's Global Constraints) rounds down to the ten, so 20. That keeps it consistent with every other threshold; both values separate 48 from 0.
- `materiale` now also requires `colore rotto FFFFFF NUMBER_RECT` ≥ `NUMBER_MIN`. The check's output adds `numero di rotto colore=…`.

**Texts:** the header's `materiale` lines, the `BRIGHT_MIN` comment (the lit box without a number has 812, which I measured on both committed `stazione-aperta` shots), and the README `materiale` row and rect list. The claims "l'icona e il numero" are now true.

**Measure on the four real `rotto`:** `colore=48 riquadro=10x14+350+162` on 1.21.1-neoforge, 1.20.1-forge, 1.20.1-fabric and 1.21.1-fabric. This came from checks-only reruns of the first fix round's folders and from the four new runs.

**Doctored `rotto`** (`fix2/negative/no-number/`): neoforge `rotto` with `12x16+350+162` pasted from the creative lit box (`m4a-screenshot/1.21.1-neoforge-stazione-aperta.png`).
- Result: `KO materiale: rotto chiari=812 …; numero di rotto colore=0 riquadro=0x0+0+0; riparato contro rotto pixel=1296 …`, then `FAIL 1.21.1-neoforge: controlli falliti: materiale`.
- The brightness and difference parts pass (812 ≥ 430, 1296 ≥ 630), so the new number measure alone catches the missing "1".

### Runs (final code, one variant at a time)

`EXO_ACCEPT_EULA=true bash tools/client/m4b_shots.sh <v> …/fix2/<v>/m4b`:

| Variant | Exit | Time | Checks | `materiale` number | `seconda-mano` |
|---|---|---|---|---|---|
| 1.21.1-neoforge | 0 | 207 s | 8 `ok` | 48 | 927 |
| 1.20.1-forge | 0 | 204 s | 8 `ok` | 48 | 927 |
| 1.20.1-fabric | 0 | 199 s | 8 `ok` | 48 | 927 |
| 1.21.1-fabric | 0 | 197 s | 8 `ok` | 48 | 927 |

- `log-check.txt` is 0 bytes on each.
- **Reference shots:** no change. `compare -metric AE` between the committed `rotto`, `riparato`, `tutto`, `kit-telaio` and `tuta-kit` and the new runs gives 0 for all five, on both 1.21.1-neoforge and 1.20.1-forge. Nothing was redone.

**Mutation, the -2 packet removed** (the `if (fromOffhand) { … send … }` block deleted, m4b on 1.21.1-neoforge, `fix2/mutation-no-packet/`):
- `KO seconda-mano: riparato contro rotto pixel=0 riquadro=0x0+0+0`, the other seven `ok`, then `FAIL 1.21.1-neoforge: controlli falliti: seconda-mano`.
- `Payment.java` was restored from its backup (`cmp` equal), before the other three variants and the builds.

**End-of-task commands:**

| Command | Result |
|---|---|
| `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` | `BUILD SUCCESSFUL in 40s`; the four `:test` tasks ran |
| JUnit count | 443 on each variant, 0 failures and 0 errors, XML at 00:48-00:49 |
| `check_sources.sh`, `check_jars.sh`, `check_data.sh`, `check_art.sh` | `OK sources`, `OK jars`, `OK data`, `OK art` |
| `arm_measure.sh --selftest`, `client_shot.sh --selftest` | `OK arm_measure`, `OK passi` |
| `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh` (156 s) | `OK <v>: 281 test obbligatori passati, nessun avviso fuori elenco` on the four variants |

Other checks: `shellcheck -x` clean; lines at most 120 characters; the forbidden-names grep and a grep for ledger words on the added lines are clean. Before the commits, `ce9a648` and `72e5e9c` (yours) touched only `docs/`.

### Notes

- **The mutation ran on 1.21.1-neoforge only.** On the other three variants the off-hand sync rests on the passing runs (927, identical shots) and on identical client bytecode.
- **The ghost-armor scenario was never run in a client**, before or after the fix. The fix removes its cause by construction: `grep -c 'inventoryMenu\|broadcastChanges' src/main/java/com/toxineren/exoframes/frame/Payment.java` gives 0, so the payment no longer marks any inventory-menu slot as sent.
- **No game test covers the -2 packet**, because game tests cannot see the client view. `paymentTakesHotbarThenInventoryThenOffhand` exercises the off-hand branch on the server, with the mock player's connection, in the 281 green tests.
- **For Task 8, unchanged:** `docs/compat.md:277` should now describe the off-hand slot packet, as the reviewer noted.

## Fix round 3 (re-review N1)

**Status:** DONE.

**Commits** on `m4-stazione`, on top of `586cdd1`, both signed (`gpgsig` 1), with the two attribution lines, `git show --check` clean, no amend, not pushed:
- `a53eec7` station: dopo l'invio del posto della seconda mano pagata il menu dell'inventario lo segna come mandato, cosi' la chiusura lo rimanda quando serve (`frame/Payment.java`, +10 −3)
- `0c0f6d5` tools: m4b_shots.sh, il lingotto rimesso nella seconda mano a schermata aperta si vede dopo la chiusura (controllo chiusura) (`m4b_shots.sh`, `tools/client/README.md`)

Run folders: `/home/user/exosuits/.superpowers/sdd/2026-12-04-m4b1-riparare/task-7-shots/fix3/`.

### The fix (`frame/Payment.java`)

- **Code:** right after the -2 send, `player.inventoryMenu.setRemoteSlot(InventoryMenu.SHIELD_SLOT, sent)`, where `sent` is the off-hand stack that was just sent.
- **Javadoc:** after the send, the off-hand slot counts as sent in the inventory menu (`setRemoteSlot`, slot `InventoryMenu.SHIELD_SLOT`). So at the close the inventory menu re-sends it exactly when the server's off hand differs from what the client received, even if it has meanwhile come back to what it was when the station opened.
- **javap on both versions:** `AbstractContainerMenu.setRemoteSlot(int, ItemStack)` is public and stores `stack.copy()` in `remoteSlots` (`ItemStack.copy`, then `NonNullList.set`). `Player.inventoryMenu` is `public final`, and `InventoryMenu.SHIELD_SLOT = 45` (checked in the first fix round).

### The permanent check (`m4b_shots.sh`, step 8)

**Steps:**
1. With the station still open: `item replace entity $u weapon.offhand with minecraft:iron_ingot 1`. This puts back the record of step 5, one ingot, and is asserted with `execute if data … Slot:-106b, id iron_ingot`.
2. `@tieni Escape 0.2`, `@attendi 2`, then `@scatto chiusa`.
3. `item replace entity $u weapon.offhand with minecraft:air` and `execute unless data … Slot:-106b`, then `@attendi 1`, so steps 9 and 10 start as before.
- The sequence now has 45 client steps and nine shots.

**New check, `chiusura`:**
- `colore chiusa FFFFFF OFFHAND_RECT` must be at least `CLOSE_MIN=20`, with the measured value beside it: 52 in `26x8+248+514`, the ingot's highlights, the same 52 as the ingot in the material box. Half of 52 is 26, rounded down to the ten.
- **Why white:** after the close nothing darkens the slot, and the grass behind it has no pure white. Under the open station the screen's dark backdrop removes the ingot's white too (0 in `rotto`, and 0 in `riparato` and `tutto`), so the check reads only the shot after the close.
- **Named in:** the header (step 8, the check list, "nove controlli", "tutti e nove gli scatti", the durations) and the README (the intro, a `chiusura` row, `chiusa` among the shots to look at, "Quanto dura").

### Runs (final code, one variant at a time)

`EXO_ACCEPT_EULA=true bash tools/client/m4b_shots.sh <v> …/fix3/<v>/m4b`:

| Variant | Exit | Time | `client_shot.sh` | Checks | `chiusura` | `seconda-mano` |
|---|---|---|---|---|---|---|
| 1.21.1-neoforge | 0 | 196 s | 174 s | 9 `ok` | 52 | 927 |
| 1.20.1-forge | 0 | 208 s | 187 s | 9 `ok` | 52 | 927 |
| 1.20.1-fabric | 0 | 193 s | 171 s | 9 `ok` | 52 | 927 |
| 1.21.1-fabric | 0 | 197 s | 175 s | 9 `ok` | 52 | 927 |

- `log-check.txt` is 0 bytes on each.
- The neoforge run used the provisional threshold (10). The checks-only rerun with the final script gives 9 `ok` on all four folders.
- **Reference shots:** no change. `compare -metric AE` between the committed `rotto`, `riparato`, `tutto`, `kit-telaio` and `tuta-kit` and the new runs gives 0 for all five, on 1.21.1-neoforge and 1.20.1-forge. `chiusa` is not a reference shot; I looked at it: the ingot in the off-hand slot and in the left hand.

**Mutation, `setRemoteSlot` removed** (m4b on 1.21.1-neoforge, `fix3/mutation-no-remote/`):
- Result: `KO chiusura: chiusa colore=0 riquadro=0x0+0+0`, the other eight `ok`, then `FAIL 1.21.1-neoforge: controlli falliti: chiusura`.
- The rcon log shows the server held the ingot at that point (`execute if data … Slot:-106b, id iron_ingot` → `Test passed, count: 1`), while the mutated `chiusa` shows no off-hand slot and no ingot in the left hand. N1 is therefore reproduced in a real client, and the fix removes it.
- `Payment.java` was restored from its backup (`cmp` equal) before the other three variants and the builds.

**End-of-task commands:**

| Command | Result |
|---|---|
| `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` | `BUILD SUCCESSFUL in 35s`; the four `:test` tasks ran |
| JUnit count | 443 on each variant, 0 failures and 0 errors, XML at 01:45 |
| `check_sources.sh`, `check_jars.sh`, `check_data.sh`, `check_art.sh` | `OK sources`, `OK jars`, `OK data`, `OK art` |
| `arm_measure.sh --selftest`, `client_shot.sh --selftest` | `OK arm_measure`, `OK passi` |
| `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh` (157 s) | `OK <v>: 281 test obbligatori passati, nessun avviso fuori elenco` on the four variants |

Other checks: `shellcheck -x` clean; lines at most 120 characters (`Payment.java` and the script); `EXO_SHOT_STEPS_ONLY=true` gives `OK passi: 45`; the forbidden-names grep and a grep for ledger words on the added lines are clean.

### Notes

- The mutation ran on 1.21.1-neoforge only. On the other three variants the fix rests on the passing `chiusura` (52 on each) and on identical bytecode.
- `docs/compat.md:277`, for Task 8, should now also mention the off-hand slot packet and its record.
- **The "52, like the ingot in the material box" comparison is my own measure:** `arm_measure.sh colore <committed m4a stazione-aperta> FFFFFF 36x36+326+142` gives `colore=52 riquadro=26x8+330+156` on both 1.21.1-neoforge and 1.20.1-forge. That is the same count and the same 26x8 shape as `chiusa`'s `26x8+248+514`.
- **The builds carry the fix.** `javap -c -p` on `build/classes/java/main/com/toxineren/exoframes/frame/Payment.class` of the four variants, after the restore and the final builds, gives `setRemoteSlot` 1, `ServerGamePacketListenerImpl.send` 1 and `broadcastChanges` 0 on each.
- For Task 8: design §19.5 still lists seven checks for m4b. There are now nine: `seconda-mano` from B18 and `chiusura` from this round.
