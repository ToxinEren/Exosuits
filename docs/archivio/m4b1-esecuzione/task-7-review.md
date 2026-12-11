# Task 7 review: m4b_shots.sh, the reference shots, the dedicated server and fix round 1

- **Range:** base 01689b0, head 2f810c5. The task's commits are `6cce674` (the sequence, the texts and the shots), `779e3e1` (`Payment.java`, ruling B18) and `2f810c5` (the sequence after B17 and B18, the texts and six shots). The coordinator's docs commits `7d52bd6`, `c76318a` and `d78b4f8` are excluded. The checkout is clean on `m4-stazione` at 2f810c5.
- **Paths:** Java paths are relative to the mod's package root, the folder of `RedstoneExoframes.java` under `src/main/java/`. Every other path starts at the checkout root. The run folders are in `.superpowers/sdd/2026-12-04-m4b1-riparare/task-7-shots/` (here `shots/`).
- **How:** read-only. I ran no Gradle, client or server. Scratch files went only to a `mktemp -d` folder. What I ran:
  - `M4B_SOLO_CONTROLLI=1 bash tools/client/m4b_shots.sh` on the four fix-round folders.
  - `M4A_SOLO_CONTROLLI=1 bash tools/client/m4a_shots.sh` on `shots/fix1/1.21.1-neoforge/m4a` and on `shots/1.20.1-forge/m4a`.
  - The same checks on the 13 doctored copies, the three B1 copies and the two mutation folders.
  - `client_shot.sh --selftest`, and the m4b exit cases.
  - `check_log.py client` on the four copied dedicated-server logs.
  - `javap` on the four mapped merged jars of the Gradle cache: vanilla 1.20.1, Forge 1.20.1-47.4.29, vanilla 1.21.1 and NeoForge 21.1.266.
  - `compare -metric AE`, the PNG chunk check, `shellcheck -x` and `git diff --check`.

### Spec Compliance verdict

**Compliant with the brief, design §19 and the rulings, with one defect that the ruling's own risk check finds (L1), and one check that proves less than §19.5 says (L2).**

- **The sequence and the texts follow:**
  - §19.1 item 7;
  - §19.5 (the shots, the measured-shot rules, the dedicated server);
  - §19.4 choice 12 and §19.6 as corrected;
  - §19.7 (the shots read the English texts).
- **The rulings:** B5, B12, B15, deferred B1, J7, B17 and B18 as written.
- **Two deviations from the text of §19.5 are ruled and sound:**
  - step 10 now runs in survival with bone meal (B17);
  - `kit-tuta`'s whole-shot accounting has three more allowed regions. A survival click consumes the kit (slot 0), moves the right hand and shows the armor row. The check still guards the off hand and the ground, as copies k and l and mutation 1 show.
- **For the coordinator:** design §19.5 still describes `kit-tuta` in creative, with "four corners" and seven checks (implementer's concern 5). That is a design correction, not this task's files.

**`m4b_shots.sh`: form**
- **The header:**
  - the eleven steps, each with what to look at (`:14-77`), and the eight checks (`:79-113`);
  - the measured-shot rules, with the two B5 exceptions (`:114-122`);
  - "Non prova", the durations and the exits 0/1/2 (`:124-148`).
- **Citations:** design M4 §19.4, §19.5, §19.6 and §5.12 only. There are no plan, task or ruling words, and the forbidden-names grep of `regole.md:129` finds nothing in the four `tools/client` files or in `Payment.java`.
- **Thresholds:** each has its measured value and box beside it (`:221-255`), and each is half the 1.21.1-neoforge value rounded down to the ten. I checked all eight against the reruns: 240/496, 430/864, 630/1276, 460/927, 1000/2016, 62600/125208, 360/732, 1470/2940.
- **Variants and exits:**
  - the three `unset` lines (`:150-156`);
  - an unknown variant exits 2 before anything else (`:167-175`): `1.19-forge` gives exit 2, with or without `M4B_SOLO_CONTROLLI=1`, and so do no arguments;
  - an empty folder: `FAIL 1.21.1-neoforge: mancano gli scatti: rotto … tuta-kit`, exit 1;
  - `client_shot.sh --selftest`: `OK passi`.
- **Debug words:** only `bare`, `scrap` and `off` appear as command words (`debug wear scrap 3` at `:282` and `:304`). `shellcheck -x` is clean, no line is over 120 characters, and `git diff --check` is clean.

**The checks, rerun** (`M4B_SOLO_CONTROLLI=1`, the four folders of `shots/fix1/`)

On each variant: eight `ok`, `OK <v> … (esecuzione saltata, solo i controlli)`, exit 0, and `log-check.txt` 0 bytes. The values are identical to the implementer's `m4b-final-checks.txt`.

| Check | neoforge | 1.20.1-forge | 1.20.1-fabric | 1.21.1-fabric |
|---|---|---|---|---|
| `ripara` (rotto green/yellow; riparato yellow/green) | 0/0; 496/0 | same | same | same |
| `materiale` (bright; diff) | 864; 1276 | same | same | same |
| `seconda-mano` | 927 in `44x38+240+502` | same | same | same |
| `tutto` (green; yellow) | 2016; 0 | same | same | same |
| `icona` | 0 | 0 | 0 | 0 |
| `kit-telaio` (box `960x398+0+0`) | 125208 | 125243 | 125265 | 125266 |
| `kit-messaggio` (box `108x16+426+396`) | 732 | 732 | 732 | 732 |
| `kit-tuta` (silhouette; shot = parts) | 2940; 67505 | 2940; 67487 | 2940; 67412 | 2940; 67409 |

`M4A_SOLO_CONTROLLI=1` on two folders (neoforge fix round, forge first round) gives nine `ok` and exit 0, with `risposta` at 1040 in `198x32+522+450` and 1484 in `192x34+522+450`.

**The rectangles**
- **The screen and HUD rects:** `BAR_RECT` and `MATERIAL_RECT` are the brief's (`StationLayoutTest`). `HUD_RECT`, `SIL_RECT` and the corners are kept by `HudLayoutTest`.
- **`MESSAGE_RECT=128x24+416+392`:** it contains the measured "Torso: +45", `108x16+426+396`, and excludes the 512-pixel "where" text (copy i: box `512x17+224+396`, KO).
- **`FRAME_RECT=960x406+0+0`:** it is the measured `960x398+0+0` widened by 8 pixels and clipped to the shot. It guards only the lowest 134 rows (see L3).
- **`OFFHAND_RECT=44x38+240+502`:** it is the measured box itself. It does not touch the first-person left hand (`213x209+0+331`, 20855 pixels between the two shots).
- **`kit-tuta`'s accounting is exact.**
  - The only overlap among the parts is `HUD_RECT` with the bottom-left corner, which is `HUD_CORNER_RECT` and is subtracted (`140x70+4+466` = x 4-143, y 466-535).
  - The bottom-right corner (`144x80+816+460`) lies inside `HAND_RECT` (x 666-959, y 259-539) and is not counted twice.
  - `ARMOR_RECT`, `SLOT0_RECT` and `HAND_RECT` overlap nothing.
  - The equality has no lower bound on the armor, slot 0 or the hand. "The kit consumed" rests on the sequence assertion `execute unless data … Slot:0b` (`:311`), which is right.

**Doctored copies and mutations (rerun with the final script)**
- **First-round copies a-i:** each fails its target.
  - a and b: `ripara` and `materiale`;
  - c: `tutto`;
  - d: `icona` and `kit-telaio`;
  - e: `kit-telaio` and `kit-messaggio`;
  - f and i: `kit-messaggio`;
  - g and h: `kit-tuta`.
  - All nine now also show `KO seconda-mano`, because they were cut from first-round shots, taken before the off-hand sync. That is expected, not a defect.
- **Fix-round copies:**
  - j: `seconda-mano` 0;
  - k: `kit-tuta` 67636 against 67505;
  - l: `kit-tuta` 68466 against 67505;
  - m: silhouette 0.
- **Mutation 2** (no broadcast): `KO seconda-mano … pixel=0`, and the other seven checks are ok.
- **Mutation 1** (client branch `pass`): `KO kit-tuta` 181170 against 76722, and the run log says `client_shot.sh e' uscito con 1`. The rcon log has "Found 3 matching item(s)", then "Test failed".
- **Conclusion:** every check can fail, and does on a copy made to break it. L2 is the exception: it covers a part of `materiale` that cannot fail.

**B17**
- **Step order** (`m4b_shots.sh:304-311`; the same order in `shots/fix1/1.21.1-neoforge/m4b-final/rcon.log`):
  1. `debug wear scrap 3`, then `gamemode survival`;
  2. one kit in the main hand (an `item replace` with no count), asserted in `Slot:0b`;
  3. `bone_meal 4` in the off hand, and the objective;
  4. `BONE_IN_OFFHAND`, `BONE_COUNT` and `BONE_FOUR`;
  5. grass at `0 -61 -6` with air above;
  6. 11 s, `tuta-prima`, the click, 4 s, `tuta-kit`;
  7. `unless data … Slot:0b`, then the three bone-meal assertions again.
- **The cooldown:** step 9's use came 17.5 s earlier (1.5 + 4 + 1 + 11 s), against a cooldown of 20 ticks (`content/RepairKitItem.java:79`).
- **Both versions:**
  - `clear Exo minecraft:bone_meal 0` counts without removing, with one syntax on both, so it never reads `Count:4b` or `count:4`.
  - The rcon logs of all four variants show "Found 4 matching item(s)" and "Test passed" before and after the click.
  - Each command runs as `execute store success … run …`, so a failed `clear` or `if score` stops the run, as mutation 1 did.
- **World and step precondition:**
  - The world is fresh on every run (`client_shot.sh:333`), so `scoreboard objectives add exo_m4b` cannot collide.
  - The client branch the step relies on is `content/RepairKitItem.java:97-99` (success when the synced worn state is present).

**B18: the javap facts**

The same on all four jars:
- **`ClientPacketListener.handleContainerSetSlot`:**
  - id -1: `containerMenu.setCarried` (unless in the creative screen; offsets 43-68);
  - id -2: `getInventory().setItem(slot)` (71-90);
  - id 0 and `InventoryMenu.isHotbarSlot(slot)`: `inventoryMenu.setItem(slot, stateId, stack)`, whatever menu is open (135-210);
  - otherwise, only when the id equals `containerMenu.containerId` (213-250);
  - else the packet is dropped (253 `return`).
- **`InventoryMenu`:**
  - `isHotbarSlot(i)` is `(i >= 36 && i < 45) || i == 45`;
  - result 0, craft 1-4, armor 5-8, main 9-35, hotbar 36-44, `SHIELD_SLOT` 45.
- **So the client applies a containerId 0 update of slot 45 with the station open (the implementer's claim holds),** and it drops every containerId 0 update of slots 0-35.
- **`ServerPlayer`:**
  - `tick` broadcasts only `containerMenu` (42-45);
  - `doCloseContainer` runs `removed`, then `inventoryMenu.transferState(containerMenu)`, then sets `containerMenu = inventoryMenu`;
  - `doTick` has no inventory-menu broadcast.
- **`AbstractContainerMenu`:**
  - `transferState` copies `lastSlots` and `remoteSlots` only for slots present in both menus (same container and container slot);
  - `synchronizeSlotToRemote` writes `remoteSlots` before `sendSlotChange`.

**B18: which slots the station syncs, and the ghost-item risk**
- **The station menu's slots** (`station/StationMenu.java:170-180`) are Inventory 9-35 (menu slots 0-26) and Inventory 0-8 (27-35): main and hotbar only. There is no armor, off hand or 2x2 grid.
- **Exposed slots:** under the open station, the client drops containerId 0 updates of inventory-menu slots 0-35. Main 9-35 is re-sent by the station menu itself, and on close `transferState` aligns those remote states. That leaves inventory-menu slots 0-8 (result, 2x2 grid, armor), which neither the client applies nor the station menu syncs.
- **The 2x2 grid is always empty while the station is open:** `InventoryMenu.removed` clears `craftSlots` on the server when the inventory screen closes (javap, four jars).
- **No station action writes the armor slots:**
  - `StationActions` mount takes from the station's cursor;
  - unmount goes through `Handouts.give`, into main and hotbar, since pieces and cells stack to 1 and never land on the off hand;
  - repair takes through `Payment.take` from hotbar, main and off hand;
  - the lock writes only the frame.
- **But armor slots 5-8 do change during an open station session from outside:**
  - armor damage from a hit (`Player.hurtArmor`), or a piece breaking;
  - a dispenser equipping armor;
  - `/item replace … armor.*`;
  - the mod's own `SlotGuard` rewriting the worn suit's torso placeholder when its summary changes (`frame/SlotGuard.java:100-123`, `Placeholders.setArmorSlot`). Nothing stops a wearer from opening a station on another placed frame: `content/StationBlock.java:233-268` has no worn check, and `frame/SuitRestrictions.java:35` refuses only beds.
- **Those changes have no other channel to the player's own client:** `LivingEntity.handleEquipmentChanges` → `ServerChunkCache.broadcast` → `ChunkMap$TrackedEntity.broadcast`, which sends to `seenBy` only, and `updatePlayer` returns at once for the entity itself (javap, four jars).
- **Result:** L1.

**B1 and J7** (`tools/client/m4a_shots.sh`)
- **B1:** `REPLY_HEIGHT_MIN=30` (`:265-268`) sits beside its measured values: 32 and 34, a first line alone 16 and 14, a single line at most 16. The `risposta` check adds `[ "$BA" -ge "$REPLY_HEIGHT_MIN" ]` to both replies (`:460-467`).
  - The README `risposta` row (`tools/client/README.md:169`) gives `REPLY_HEIGHT_MIN` with the same values.
  - The copies in `shots/negative/m4a/` confirm it: `one-line` is KO with box `198x16`, `one-line-lock` is KO with box `192x14`, and `ok` passes. Their pixel counts (792, 796) are above `REPLY_MIN`, so the old check passed them.
- **J7:** step 6's "da guardare" text (`:42-48`), the "Non prova" list (`:168-171`) and README `:173` (the reference sentence and its list) now name the repair row and its proof.
- **The other m4a checks are unchanged:** the diff touches only the `risposta` lines and a `local want`.

**The dedicated server** (`shots/<v>/server/` and `server-run.txt`)

On each of the four variants:
- `Done (` then `Stopping the server`, with Gradle exit 0;
- `check_log.py client` silent, exit 0 (I reran it on the four copies);
- the material WARN once and the first-use WARN 0 times;
- the only other mod-related line is Fabric's "No data fixer registered for exoframe", which is allowlisted (`tools/log_allowlist.txt:60`).

| Variant | `Done (` | Material WARN | First-use WARN |
|---|---|---|---|
| 1.21.1-neoforge | 0.828 s | 1 | 0 |
| 1.20.1-forge | 3.385 s | 1 | 0 |
| 1.20.1-fabric | 3.107 s | 1 | 0 |
| 1.21.1-fabric | 1.007 s | 1 | 0 |

- **The config file was removed:** `versions/<v>/run/config/redstone_exoframes.json` does not exist on any variant, and the helper's output lists the folder after `rm`.
- **The server code changed after these runs** (`779e3e1`), but only `Payment.take`. The start hook is proven again by the four fix-round m4b runs: they use the new code, start a dedicated server and leave an empty `log-check.txt` (§19.5: each real-client sequence proves the hook).

**The reference shots**
- **All 14 PNGs of `docs/test-in-gioco/m4b-screenshot/` are looked at:**
  - `rotto`: the box with the ingot and "1", "Repair" lit, "All: 1", the ingot in the off-hand slot.
  - `riparato`: "Damaged", "45 / 180", the yellow quarter bar, the box veiled, both buttons dim, the off-hand slot gone.
  - `tutto`: "Intact", "180 / 180", the full green bar.
  - `kit-telaio`: "Torso: +45" on the action bar.
  - `tuta-kit`: the whole HUD with the silhouette and the vignette marks, the armor row, slot 0 empty, the suit's arm, bone meal with "4".
  - `risposta` and `risposta-lucchetto`: two-line replies.
- **m4a-screenshot:** six of the ten looked at (both `stazione-aperta`, forge `scelta-torso`, neoforge `smontato`, forge `rinforzato`, neoforge `stazione-colori-suoi`). Each shows the repair row: the ingot lit, no number, "Repair" and "All: 0" dim.
- **Two non-committed source shots:** 1.20.1-forge `kit-prima` (the kit icon and model, no magenta) and 1.20.1-fabric `tuta-prima` (the bar-only HUD, the block outline on the grass).
- **Metadata:** the chunk check gives `ok` and only `IDAT`/`IEND`/`IHDR` for all 24 committed files.
- **Pixel identity:** `compare -metric AE` is 0 between each committed `riparato`, `tutto`, `tuta-kit`, `rotto` and `kit-telaio` and its fix-round source, on both variants, and 0 for `risposta` and `risposta-lucchetto` against the first-round m4a shots. The redone ones differ from the first-round sources by 35876-123288.

**Texts, mutations and committed files**
- **Committed files:**
  - `git diff --stat 01689b0..2f810c5` holds only the intended files. Under `src/`, only `frame/Payment.java` (+8 −2) changed, and `RepairKitItem.java` is untouched, so no mutation is left.
  - No run folder or scratch file is committed, and the tree is clean.
- **Test counts:** the four JUnit XML sets read 443 tests, 0 failures and 0 errors (23:34, after `779e3e1`). The game-test log reads `OK <v>: 281 test obbligatori passati` on four lines (B12).
- **The texts are true of the code, except:**
  - the `materiale` claim (L2);
  - the inventory-menu claims (L1);
  - two wording points (L3).

### Issues

- **L1 (Critical): the payment's inventory-menu broadcast leaves armor slots stale on the client after the station closes (a ghost item).**
  - **Where:**
    - `frame/Payment.java:76-79` (`player.inventoryMenu.broadcastChanges()` at `:78`). Its only production caller is `station/StationActions.java:193`; the world tests `gametest/RepairGameTests.java:186-204` also call it, with the inventory menu as the open menu (`:179`);
    - the Javadoc `frame/Payment.java:49-53` ("gli altri posti li manda gia' il menu della stazione");
    - the implementer's report, `task-7-report.md:246` ("the station menu syncs them anyway"), is wrong for inventory-menu slots 0-8.
  - **Scenario:**
    1. A survival player has the station open on a placed frame. A mob hit damages the helmet (inventory-menu slot 5), or a helmet at 1 durability breaks. No packet reaches the player's own client: equipment packets go to trackers only, and the station menu has no armor slot.
    2. The player clicks "Repair" and pays one ingot. `Payment.take`'s broadcast sends slot 5 with containerId 0. The client drops it (`handleContainerSetSlot`, 213-253), but `remoteSlots[5]` is recorded as sent.
    3. On close, `transferState` copies only Inventory 0-35, so the inventory menu's next broadcast finds nothing to send. The client keeps the old helmet (its old durability, or a broken helmet still drawn in the inventory screen and on the player model) until that slot changes again or a full resync.
    4. Without `:78`, vanilla sends slot 5 on the first tick after close.
    5. The same holds for a suit wearer using a station on another frame. `SlotGuard.java:122` rewrites the torso placeholder when the worn summary changes during the session. After a paid repair the client keeps the old placeholder, which `client/SuitLayer.java:94-104` and `client/FirstPersonArm.java:192` draw.
  - **Reach:** the server stays authoritative and nothing is lost or duplicated. It needs an armor change during the same station session, before a paid repair.
  - **Fix:** the ruling's own fallback.
    - Replace `:78` with one inventory-slot packet for the off hand, sent only when the payment shrank the off hand: `player.connection.send(new ClientboundContainerSetSlotPacket(-2, 0, Inventory.SLOT_OFFHAND, inventory.offhand.get(0).copy()))`.
    - This is the vanilla form of `Inventory.placeItemBackInInventory(stack, true)`, the same on both versions (javap; `SLOT_OFFHAND` = 40). The client applies -2 whatever menu is open (71-90). The inventory menu then re-sends slot 45 itself after close, with the same value.
    - Rewrite the Javadoc `:49-53`, and the texts that describe the broadcast: `tools/client/m4b_shots.sh:40-43` and `:90-92`, `tools/client/README.md:175` and `:181`.
    - Then:
      - m4b on the four variants (`seconda-mano` must stay 927);
      - mutation 2 again (the packet removed gives 0);
      - the builds, JUnit and game tests;
      - `riparato` and `tutto` redone only if their pixels change.

- **L2 (Important): the brightness half of `materiale` cannot fail on a missing number, or on an unlit box; the texts and design §19.5 say it proves "l'icona e il numero".**
  - **Where:**
    - `tools/client/m4b_shots.sh:86-89` (header), `:228-232` (`BRIGHT_MIN=430`), `:363-369` (the check and its `want`, "(l'icona e il numero)");
    - `tools/client/README.md:180`;
    - design §19.5's table: "in `rotto` almeno una soglia di pixel chiari (l'icona del lingotto e il suo numero)".
  - **Scenario:** in `MATERIAL_RECT`:
    - the lit box with the ingot and "1" measures 864;
    - the lit box with the ingot and no number (creative, the committed `m4a-screenshot/*-stazione-aperta.png`, both variants) measures 812;
    - the unlit box with the veiled ingot measures 620.
    - All three pass 430. A `rotto` without its "1" also passes the difference half (riparato against the lit box without a number: 1296 ≥ 630), so no check sees the number the design names.
    - The number is 84 pixels (`12x16+350+162`, rotto against stazione-aperta). Copies a and b fail on the difference half, so the check as a whole can fail.
  - **Fix:**
    - Add a measure of the number, `colore rotto FFFFFF 12x16+350+162` ≥ `NUMBER_MIN`. I measured 48, in box `10x14+350+162`, on neoforge and forge `rotto`, and 0 in `riparato` and in the creative lit box. That gives a threshold of 24 with the value beside it, under `materiale` or as a check of its own.
    - Or, if the coordinator prefers, correct the four texts to say that the brightness half proves an icon in the box, and that the number is looked at, not measured.

- **L3 (Minor): two texts say more than the checks.**
  - **Where:** `tools/client/m4b_shots.sh:118-122` and `README.md:188`; `tools/client/m4b_shots.sh:396`.
  - **Scenario:**
    - (a) The header's exceptions paragraph names only `FRAME_RECT` among the rects taken from the first variant's own difference. Ruling B5 wants such exceptions stated in the header. `OFFHAND_RECT` (`:183-186`, the measured box) and `HAND_RECT` (`:207-216`, the measured box widened by 8) are the same kind; their comments and the README say so, but the paragraph that lists "due eccezioni" does not (implementer's concern 7).
    - (b) `kit-telaio`'s `want` ends "e nient'altro", while `FRAME_RECT` covers 960x406 of the 960x540 shot. Only the lowest 134 rows are guarded. The header (`:97-98`) and the README row (`:184`) are qualified correctly.
  - **Fix:** one sentence in the exceptions paragraph, for example "lo stesso per OFFHAND_RECT e HAND_RECT". Qualify the `want`: "e nient'altro sotto la riga 406".

- **L4 (Minor): `m9` and `m10` are not local in `checks()`.**
  - **Where:** `tools/client/m4b_shots.sh:347` declares `m1 … m8`; `:416-417` assign `m9` and `m10`.
  - **Scenario:** two globals leak out of `checks()`. Nothing reads them today.
  - **Fix:** add `m9 m10` to the `local` line.

**Not this task's (non-blocking, with their owner)**
- Design §19.5's text for step 10 and `kit-tuta` predates B17 and B18 (implementer's concern 5): the coordinator's design correction.
- `README.md:40` and `tools/README.md:6` do not name `m4b_shots.sh`, and `README.md:40` says m4a has "otto controlli"; `docs/test-in-gioco/m4a-stazione.md` needs its head note for the redone references; `docs/compat.md:277` describes `Payment.take` without the sync. These belong to Task 8 (§19.1 item 8). The `compat.md` line will follow the L1 fix.

### Cannot verify

- **No run of my own.** I ran no client, server or Gradle (read-only). These outcomes rest on the implementer's run folders, logs and XML, which I re-read, and on the checks I reran on the shots and logs:
  - the eight `ok` runs on four variants;
  - the m4a run;
  - the two mutation runs;
  - the dedicated-server runs;
  - the builds, JUnit and game tests.
- **Both mutations were run on 1.21.1-neoforge only.** On the other three variants, the off-hand sync and the bone-meal behaviour rest on:
  - the passing runs, with identical measures (`seconda-mano` 927; "Found 4" before and after the click);
  - the identical client bytecode on the four jars.
- **L1 is established from bytecode** (javap on the four jars) and from the source, not observed in a client. No sequence changes an armor slot during a station session.
- **Commit signatures:** both fix commits carry a `gpgsig` header, but this checkout cannot verify them (no allowed-signers file).

### Assessment: Needs fixes

- **L1 (Critical, by the definition of this review):** a ghost armor slot on the client after a paid repair, introduced by `Payment.java:78`. The fix is the ruling's own fallback, a single -2 packet for slot 40.
- **L2 (Important):** a `materiale` part that cannot fail on what the design says it proves.
- **L3 and L4 (Minor):** can go with the same round.

Everything else is right and proven:
- the form;
- the other checks and their thresholds;
- the doctored copies;
- the B17 assertions and their order;
- the B1 height check;
- the J7 texts;
- the dedicated server;
- the stripped reference shots.
