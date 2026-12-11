### Finding Verdicts

**N1 (Important): after an off-hand payment, the client could keep the paid-down off hand after the close (`frame/Payment.java:96-99` at 586cdd1)** — ADDRESSED.
- **The code at 0c0f6d5.** Java paths start at the mod's package root under `src/main/java`.
  - `frame/Payment.java:101-106` runs only when the payment shrank the off-hand stack:
    - `sent = inventory.getItem(Inventory.SLOT_OFFHAND)` (`:102`);
    - the -2 packet with `sent` (`:103-104`);
    - `player.inventoryMenu.setRemoteSlot(InventoryMenu.SHIELD_SLOT, sent)` (`:105`).
  - The import is at `:10`. The Javadoc gains one accurate sentence (`:66-70`), with ASCII apostrophes.
  - The inventory menu's record of slot 45 is now what the -2 packet sent. After the close, the inventory menu re-sends slot 45 whenever the server's off hand differs from that record.
  - In N1's case the off hand is back to its opening stack, which differs from the paid-down one, so it is re-sent. An unseen change before the payment can make the two stacks equal; then nothing needs sending, because the client already shows that stack.
- **javap on the four mapped merged jars of the Gradle cache** (vanilla 1.20.1, Forge 1.20.1-47.4.29, vanilla 1.21.1, NeoForge 21.1.266). The results are the same on all four.
  - **`setRemoteSlot`.** `AbstractContainerMenu.setRemoteSlot(int, ItemStack)` is public and stores `stack.copy()` (`ItemStack.copy`, then `NonNullList.set`). So the record is not the live off-hand stack, which `Inventory.add` grows in place.
  - **The slot.** `InventoryMenu.SHIELD_SLOT` is 45. The constructor builds the last slot on inventory slot 40 (`bipush 40`). `Player.inventoryMenu` is `public final`.
  - **What `broadcastChanges` sends.**
    - For each slot it calls `triggerSlotListeners`, then `synchronizeSlotToRemote`.
    - `triggerSlotListeners` reads and writes only `lastSlots` and calls the listeners.
    - `synchronizeSlotToRemote` sends only when `!ItemStack.matches(remoteSlots[i], stack)`. Forge also requires `!stack.equals(remote, true)`.
  - **The close.**
    - `ServerPlayer.doCloseContainer` runs `removed`, then `inventoryMenu.transferState(containerMenu)`, then the loader's close event (Forge, NeoForge), then `containerMenu = inventoryMenu`.
    - `transferState` copies the records only for slots with the same container and index. The station menu holds inventory 0-35 only (`station/StationMenu.java:170-180`), so slot 45 keeps the value the payment set.
  - **A paid-down empty off hand.**
    - `ItemStack.copy()` of an empty stack returns `EMPTY`.
    - `ItemStack.matches(EMPTY, <zero-count ingot>)` is true: counts 0 and 0, `getItem` air for both, both empty.
    - So when the off hand stays paid down to nothing, the close sends nothing, and the client already shows it empty.
- **The builds carry it.** I ran javap on the compiled `frame/Payment.class` in each `versions/<v>/build/classes/java/main`.
  - All four show `bipush -2`, `bipush 40` and `ServerGamePacketListenerImpl.send`, then `getfield ServerPlayer.inventoryMenu`, `bipush 45` and `InventoryMenu.setRemoteSlot`.
  - The three Stonecutter-generated sources carry the call.
  - The working-tree `Payment.java` equals the head's (`git show 0c0f6d5:… | cmp`), so no mutation was left behind.
- **The coordinator's permanent check.** It is there, and it fails without the fix.
  - **Step 8** (`tools/client/m4b_shots.sh:323-328`):
    1. With the station still open, `item replace entity $u weapon.offhand with minecraft:iron_ingot 1`. That is step 5's stack (`:313`), asserted with `execute if data … Slot:-106b, id iron_ingot`.
    2. Escape, `@attendi 2`, `@scatto chiusa`.
    3. `item replace … with minecraft:air`, asserted with `execute unless data … Slot:-106b`, then `@attendi 1`.
  - **The check `chiusura`** (`:412-417`): `colore chiusa FFFFFF OFFHAND_RECT` must be at least `CLOSE_MIN=20`. The measured value is beside the threshold: 52 in `26x8+248+514` (`:261-265`).
  - **Named in** the header and the README:
    - header: step 8 (`:52-58`), the check (`:103-106`), "nove controlli" (`:154`) and "tutti e nove gli scatti" (`:157`);
    - README: `README.md:175`, the row (`:182`) and `:191`.
  - **My rerun with `M4B_SOLO_CONTROLLI=1` and the final script:**
    - each of the four `task-7-shots/fix3/<v>/m4b` folders gives nine `ok`, including `ok chiusura: chiusa colore=52 riquadro=26x8+248+514`, a 0-byte `log-check.txt` and exit 0;
    - `fix3/mutation-no-remote/m4b` (1.21.1-neoforge, `setRemoteSlot` removed) gives `KO chiusura: chiusa colore=0 riquadro=0x0+0+0`, the other eight `ok`, `FAIL 1.21.1-neoforge: controlli falliti: chiusura` and exit 1.
  - **The mutation run, in detail:**
    - Its `rcon.log` shows the step-8 `execute if data … Slot:-106b, id iron_ingot` → `Test passed, count: 1`. The server held the ingot, while the client showed none after the close.
    - So it reproduces N1 in a real client. The first re-review had established N1 from bytecode only.
    - Its `chiusa` differs from the fixed one only in the left hand and the off-hand slot: 47407 pixels at the tool's 4 % threshold, in `284x213+0+327`, 1648 of them in `OFFHAND_RECT`.
    - Its other eight shots equal those of the fixed run (AE 0).
  - **I looked at the shots.** On the four variants, the fixed `chiusa` shows the ingot in the off-hand slot and in the left hand. The mutated one shows neither.

### New Breakage in the Fix Diff

**N2 (Minor): `tools/client/README.md:191` now presents `chiusa` as a reference shot that does not exist.**
- The diff adds `chiusa` to the list of shots to look at. The next sentence reads: "Gli stessi scatti di `1.20.1-forge` e `1.21.1-neoforge`, più `risposta` e `risposta-lucchetto` di `m4a_shots.sh`, sono i riferimenti della checklist della parte 4b-1, in `docs/test-in-gioco/m4b-screenshot/`".
- No `chiusa` exists there:
  - `git ls-tree -r 0c0f6d5 docs/test-in-gioco/m4b-screenshot/` lists 14 files, none of them a `chiusa`;
  - the brief's Step 6 does not name it;
  - the report says `chiusa` is not a reference shot.
- **Fix:** one phrase, such as "Gli stessi scatti, salvo `chiusa`, …".
- The script header has no such sentence.

**N3 (Minor): a client-predicted off-hand change under the station can now leave the record stale, in a sequence that 586cdd1 re-sent at the close.**
- **Where:** the record set at `frame/Payment.java:105`, together with the vanilla off-hand swap key. Each point below is from javap, the same on the four jars.
  - **The swap key.**
    - Over a station slot, it changes the off hand on both sides by prediction. `AbstractContainerMenu.doClick` `SWAP` reads and writes the inventory slot given by the button, which is 40 for that key (`AbstractContainerScreen.checkHotbarKeyPressed`).
    - Neither `StationMenu` nor `StationScreen` with its two base classes (`compat/client/CompatContainerScreen.java`, `compat/impl/client/ContainerScreenBase.java`) overrides this.
    - Nothing updates the inventory menu's record: the click reports only the station menu's slots.
  - **A pickup.**
    - It can grow a non-empty off-hand stack of the same item. `Inventory.addResource` → `getSlotWithRemainingSpace` tries the selected slot, then slot 40, then 0-35, and `hasRemainingSpaceForItem` wants a non-empty stack of the same item with room.
    - It cannot fill an empty off hand: `getFreeSlot` looks in 0-35 only.
- **Sequence,** in survival with the station open:
  1. Three ingots are in the off hand and none elsewhere. "Repair" takes one. The off hand holds two, the -2 packet shows two, and the record is two.
  2. The swap key over an empty station slot moves the two ingots there. The off hand is empty on both sides.
  3. A right click splits them, and the half goes to a slot that is not the selected one.
  4. The swap key over the slot holding one ingot brings it back. The off hand holds one on both sides.
  5. The player picks up one ingot. It goes to slot 40, because the selected slot holds no ingot. The server now holds two, and the client still shows one.
  6. On close, two matches the record of two, so nothing is sent. The client shows one ingot and the server has two, until that slot changes again.
- **Against 586cdd1 and vanilla:**
  - At 586cdd1 the record was the opening stack, three, so this close re-sent two.
  - 586cdd1 had the mirror case: the same swaps and a pickup back to three went unsent. The fix now re-sends that one.
  - Vanilla has the same blind spot, against the opening record, with every menu that lacks the off-hand slot.
- **Severity: Minor.**
  - It takes five deliberate actions at the station, two of them the swap key, and a pickup of the exact count. N1 needed two: a payment and a pickup.
  - The client shows fewer items than the server has; nothing is lost or duplicated, and the server stays authoritative.
  - This is established from bytecode only; I did not observe it in a client.
  - It does not block the round.
- **If it is to be closed:** the record cannot do it alone. The station's close on the server would have to send the off-hand slot once, whatever the record says. Note that `station/StationMenu.java:44-45` says the menu does not override `removed`.

**Checked and clean:**
- **With the inventory menu open.**
  - The station pays from its button, with its own menu open (`station/StationActions.java:193`). The only other caller is the world test `paymentTakesHotbarThenInventoryThenOffhand` (`gametest/RepairGameTests.java:171-212`).
  - In that test, after a payment the next broadcast finds the record equal to the off hand. It does not re-send slot 45, which the -2 packet already delivered.
  - `setRemoteSlot` writes only `remoteSlots`, and `triggerSlotListeners` reads only `lastSlots` (javap, four jars), so the inventory listeners fire as before.
  - `fix3/final-gametests.txt` shows `OK <v>: 281 test obbligatori passati` on the four variants.
- **The rectangle and the threshold.**
  - The measured box `26x8+248+514` lies inside `OFFHAND_RECT` (`44x38+240+502`).
  - It measures 52 on the four variants, against 0 with the mutation. The threshold, 20, is half of 52 rounded down to the ten, as the script's rule says.
  - The white pixels are the ingot's highlights only. I marked them on an enlarged crop, and the slot frame has none.
  - `rotto`, `riparato`, `tutto` and `kit-prima` have 0 white pixels in `OFFHAND_RECT` on the four variants, so the comments' "0 in rotto" holds.
- **The off hand emptied again, and the other steps unchanged.**
  - The `execute unless data … Slot:-106b` after the shot passed on the four variants.
  - The eight older shots of `fix3` equal those of `fix2` (AE 0) on all four variants, so steps 5-7, 9 and 10 did not move.
  - The committed `rotto`, `riparato`, `tutto`, `kit-telaio` and `tuta-kit` of 1.21.1-neoforge and 1.20.1-forge equal the `fix3` runs (AE 0). Neither commit adds or changes a PNG.
- **The measured-shot rules.**
  - `chiusa` comes 2 s after the off hand changes on the client. The 3 s rule (`README.md:259`) covers only the main hand, whose name shows above the hotbar, and step 8 leaves the main hand alone.
  - There is no action-bar message, and no `gamemode` in the 11 s before the shot.
  - No exception is needed.
- **The sequence:** 45 client steps (43 before) and nine shots, as the report says.
- **The texts.**
  - The header (step 8, the check, `CLOSE_MIN`) and the README (the paragraph, the row) describe the mechanism and the measures correctly.
  - No count of eight is left. The only whole-word "otto" in the script, at `:244`, is the rows of the bar.
  - The `client_shot.sh` times (174, 187, 171 and 175 s) match the "fatto in N s" lines of the four logs. The totals are wall-clock times, which the logs do not record.
  - The tooling is clean:
    - `shellcheck -x -P SCRIPTDIR` reports nothing;
    - no line in `Payment.java` or the script is over 120 characters;
    - `git show --check` and `git diff --check 586cdd1 0c0f6d5` are clean.
- **The report's claims hold.**
  - **The diff and the commits:**
    - the diff file's changed lines equal `git diff 586cdd1 0c0f6d5`;
    - the two commits sit on `586cdd1` and touch only the three files;
    - each has a `gpgsig` header, which this checkout cannot verify, and the two attribution lines.
  - **Builds and tests:**
    - the JUnit XML shows 443 tests, 0 failures and 0 errors on each variant, written at 01:45;
    - `fix3/final-build.txt` ends with `BUILD SUCCESSFUL in 35s` and lists the four `:test` tasks;
    - `final-checks.txt` has the six `OK` lines;
    - `final-gametests.txt` shows 281 tests passed on each variant.
  - **The mutation:** it ran on 1.21.1-neoforge only, as the report says. The other three variants rest on `chiusura` 52 and on the compiled bytecode, which I checked.
  - **Not covered:** no run or world test covers N3.

### Out-of-Scope Observations
- **`docs/compat.md:277`** still describes `Payment.take` without the off-hand packet and its record. This is Task 8, as the report says.
- **Design §19.5** (`docs/superpowers/specs/2026-11-19-m4-stazione-design.md:911-917`) lists seven m4b checks; there are now nine. This is also Task 8, as the report says.

### Verdict
**Fix round:** All findings addressed, no new Critical/Important breakage. N1 is addressed. Two Minor items remain, and neither blocks:
- N2: a text slip at `tools/client/README.md:191`, which one phrase fixes;
- N3: a five-action sequence under the station that the new record misses, the same blind spot vanilla has with any menu that lacks the off hand.
