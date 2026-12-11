### Finding Verdicts

**L1 (Critical): `frame/Payment.java:78`. The inventory-menu broadcast marked armor slots 5-8 as sent, while the client drops those packets under the station** — ADDRESSED.
- **The code at 586cdd1.** Java paths start at the mod's package root under `src/main/java`.
  - `frame/Payment.java:93-99`: `player.inventoryMenu.broadcastChanges()` is gone.
  - `take` still marks the inventory changed (`:93-95`).
  - Only when it shrank the off-hand stack does it send anything. It detects that by identity (`:77`, `:79`, `:88-90`). It then sends one `ClientboundContainerSetSlotPacket(INVENTORY_SLOT, 0, Inventory.SLOT_OFFHAND, inventory.getItem(Inventory.SLOT_OFFHAND))` after the loop (`:96-99`), with `INVENTORY_SLOT = -2` (`:24-29`).
  - The payment no longer marks any inventory-menu slot as sent. The armor slots are again re-sent by the inventory menu after the close, as in vanilla.
  - **Javadoc:** rewritten and accurate (`:57-65`). It says what is sent, that the client applies it with any menu open, and why the whole inventory menu is not sent.
  - **Texts:** the ones that described the broadcast are rewritten: `tools/client/m4b_shots.sh:42-45` and `:94-96`, `tools/client/README.md:175` and `:181`. A grep finds no other text that describes the broadcast as the mechanism.
- **javap on the four mapped merged jars of the Gradle cache** (vanilla 1.20.1, Forge 1.20.1-47.4.29, vanilla 1.21.1, NeoForge 21.1.266). The results are the same on all four.
  - **The client:** `ClientPacketListener.handleContainerSetSlot` applies containerId -2 as `player.getInventory().setItem(slot, stack)`, with no screen or menu test (offsets 72-90).
  - **The off-hand slot:**
    - `Inventory.SLOT_OFFHAND` = 40, and `offhand` is public.
    - `setItem` and `getItem` walk items (36), armor (4) and off hand (1), so slot 40 is the off hand.
  - **The packet:**
    - its constructor copies the stack (`ItemStack.copy` before `putfield itemStack`);
    - vanilla `Inventory.placeItemBackInInventory(ItemStack, boolean)` sends the same `(-2, 0, slot, getItem(slot))` through `ServerPlayer.connection`.
  - **The server:**
    - `ServerPlayer.tick` broadcasts only `containerMenu`;
    - `doCloseContainer` runs `removed`, then `inventoryMenu.transferState(containerMenu)`, then the loader's close event (Forge and NeoForge), then `containerMenu = inventoryMenu`;
    - `transferState` copies `lastSlots` and `remoteSlots` only for the slots both menus share.
- **The builds carry it.** I ran javap on the compiled `frame/Payment.class` in each variant's build output. All four show `bipush -2`, `bipush 40` and `ServerGamePacketListenerImpl.send`, and none has `broadcastChanges`.
- **The covering runs, rechecked** with `M4B_SOLO_CONTROLLI=1` on `task-7-shots/fix2/` (here `fix2/`):
  - **The four variants:** each gives `ok seconda-mano: riparato contro rotto pixel=927 riquadro=44x38+240+502`, eight `ok`, exit 0, and a 0-byte `log-check.txt`.
  - **`fix2/mutation-no-packet`** (1.21.1-neoforge):
    - the checks give `KO seconda-mano … pixel=0`, the other seven `ok`, and exit 1;
    - its rcon log shows `execute unless data entity Exo Inventory[{Slot:-106b}]` → `Test passed`. So the server took the ingot, and only the client view stayed.
- **The world test** `paymentTakesHotbarThenInventoryThenOffhand` (`gametest/RepairGameTests.java:171-212`) pays from the off hand twice.
  - The new send therefore runs on the mock player, which has a real `Connection` over an `EmbeddedChannel` (`compat/impl/GameTestsImpl.java:147-152`).
  - `fix2/final-gametests.txt` shows `OK <v>: 281 test obbligatori passati, nessun avviso fuori elenco` on the four variants.
- **What the inventory menu sends after the close:** right in the common case, wrong in one (N1 below).

**L2 (Important): `tools/client/m4b_shots.sh:228-232` and `:363-369`. `materiale` passed without the "1" (812) and with an unlit box (620)** — ADDRESSED.
- **The code:**
  - `NUMBER_RECT=12x16+350+162` (`m4b_shots.sh:187-189`);
  - `WHITE=FFFFFF` (`:224-227`);
  - `NUMBER_MIN=20`, with its measured values beside it (`:241-244`);
  - the check now also requires `colore rotto FFFFFF NUMBER_RECT` ≥ `NUMBER_MIN`, and prints that measure (`:375-384`).
- **The texts:**
  - each says what each part proves: the header (`:88-93`), the `BRIGHT_MIN` comment (`:236-240`), the README row (`README.md:180`) and the README rect list (`:175`);
  - "l'icona e il numero" is now true.
- **Rerun on the four `fix2` folders:** each gives `numero di rotto colore=48 riquadro=10x14+350+162`, with `chiari=864` and `pixel=1276`.
- **My own measures:**
  - `NUMBER_RECT` holds no white pixels in `riparato` or `tutto` on any of the four variants.
  - It also holds none in either committed `docs/test-in-gioco/m4a-screenshot/*-stazione-aperta.png`, the lit box in creative with no number (`chiari=812`).
  - The whole `MATERIAL_RECT` of `rotto` has 100 white pixels, in `30x20+330+156`. The ingot's white pixels measure 52 in `stazione-aperta` (`26x8+330+156`, both variants), and none of them is in `NUMBER_RECT`.
  - `NUMBER_RECT` is the bottom-right corner of `MATERIAL_RECT` and holds the glyph and its shadow.
- **The doctored copy** (`fix2/negative/no-number/`):
  - its `rotto` differs from the real 1.21.1-neoforge `rotto` in 88 pixels (AE, no fuzz), all inside `12x16+350+162`;
  - in that area it equals `stazione-aperta` (`differenza` 0);
  - rerun: `KO materiale: rotto chiari=812 …; numero di rotto colore=0 …; riparato contro rotto pixel=1296 …` is the only KO, and the exit is 1.
- **Threshold 20, not the finding's 24.**
  - The plan's rule gives 20 (`docs/superpowers/plans/2026-12-04-m4b1-riparare.md:39`: half the measured value, rounded down to the ten). So does the script's (`m4b_shots.sh:230-231`).
  - The implementer reported the deviation.
  - Either value separates 48 from 0.

### New Breakage in the Fix Diff

**N1 (Important): after an off-hand payment, the client can keep the paid-down off hand after the close.** This happens when the off hand comes back, during the same station session, to the exact stack it held when the station opened.
- **Where:** `frame/Payment.java:96-99`.
  - The -2 packet updates the client's off hand.
  - It does not update the inventory menu's record of what the client holds (`remoteSlots[45]`). That record keeps its value from before the station opened.
- **Why.** Every point below is from javap, the same on the four jars.
  - After the close, `inventoryMenu.broadcastChanges()` calls `triggerSlotListeners` and then `synchronizeSlotToRemote` for each slot.
  - `synchronizeSlotToRemote` sends only when the stack does not `matches` `remoteSlots`. Forge also requires `!equals(stack, true)` before sending.
  - `transferState` leaves slot 45 alone, because the station menu has no off hand.
  - So slot 45 is re-sent after the close only when the server's off hand differs from that old record.
  - In the common case the off hand still holds the paid-down stack, so it differs and the re-send is harmless. That is what the runs show.
- **Scenario:**
  1. The player is in survival, with three iron ingots in the off hand and none in the hotbar or the inventory. They open the station, and the record for slot 45 is three ingots.
  2. "Repair" takes one ingot from the off hand, which now holds two. The -2 packet shows two.
  3. Before closing, the player picks up one iron ingot, thrown by another player or dropped earlier.
     - `Inventory.add` → `getSlotWithRemainingSpace` puts it in slot 40 (`bipush 40` right after the selected slot, on the four jars).
     - The selected slot holds no ingot, because the payment empties the hotbar and the inventory before it touches the off hand.
     - The off hand holds three again.
     - Nothing reaches the player's own client:
       - the station menu has no off hand;
       - `ServerPlayer.tick` broadcasts only the open menu;
       - `LivingEntity.handleEquipmentChanges` uses `ServerChunkCache.broadcast` (my javap). The first review's javap found that this goes to trackers only.
     - The mutation run shows this part in a real client. With the packet removed, the server emptied the off hand (`execute unless data … Slot:-106b` passed), and the client still showed the ingot under the station (`seconda-mano` 0).
     - `/give` (`GiveCommand`) and `/item replace` (`ItemCommands.setEntityItem`) broadcast only `containerMenu`, so they lead to the same result.
  4. On close, the three ingots match the record of three, so nothing is sent.
  - The client shows two ingots and the server has three. This lasts until that slot changes again or a full resync.
- **A shorter case on the m4b sequence itself:**
  - Step 5's `item replace` runs with the inventory menu open, so the record is one ingot.
  - At `riparato`, the payment has taken the off hand from one ingot to empty.
  - Now run `item replace entity Exo weapon.offhand with minecraft:iron_ingot 1` with the station still open, then Escape.
  - The client shows an empty off hand while the server holds the ingot.
- **New in this round:**
  - at 2f810c5 the broadcast set the record when it sent, so the close re-sent three;
  - before B18 the client never saw two.
- **Severity: Important, not Critical,** against the first review's yardstick:
  - in the natural case the client shows fewer items than the server has, with no phantom item;
  - it needs a partial off-hand payment, and then the same stack coming back exactly within the session;
  - vanilla's `placeItemBackInInventory` uses the same pattern: it sends the -2 packet without touching any menu (javap: no menu reference in its body). Its callers include closing a menu and the recipe book;
  - the server stays authoritative, and nothing is lost or duplicated.
  - The re-send skipped at the close is established from bytecode only; I did not observe it in a client.
- **Fix:**
  - Right after the send, call `player.inventoryMenu.setRemoteSlot(InventoryMenu.SHIELD_SLOT, inventory.getItem(Inventory.SLOT_OFFHAND))`.
    - `setRemoteSlot` is public on the four jars and copies the stack; `SHIELD_SLOT` is 45.
    - After that, the close re-sends slot 45 exactly when the server differs from what the client was sent.
  - Add one sentence to the Javadoc.
  - Proof: a one-off run like the mutations, using the `item replace` case above with a shot after the close. Today the off-hand slot stays empty; with the fix the ingot shows.

**Nothing else is new:**
- **The packet:**
  - it goes once per payment, and only when the off hand was shrunk;
  - no slot other than 40 is written or marked as sent;
  - the hotbar and the inventory stay with the station menu (Inventory 0-35, `station/StationMenu.java:170-180`).
- **With the inventory menu open** (the world test), the next broadcast re-sends slot 45 with the same value, which is harmless.
- **L2:**
  - the rect and the threshold are as above;
  - `m3` is on the `local` line (`m4b_shots.sh:359`);
  - `shellcheck -x -P SCRIPTDIR` is clean;
  - no line is over 120 characters;
  - `git diff --check 2f810c5 586cdd1` is clean.
- **The report's claims hold:**
  - **The diff and the commits:**
    - the diff file's changed lines equal `git diff 2f810c5 586cdd1 -- src tools`;
    - the two commits touch only `Payment.java`, `m4b_shots.sh` and `README.md`;
    - each commit has a `gpgsig` header, which this checkout cannot verify, and the two attribution lines.
  - **Builds and tests:**
    - the JUnit XML shows 443 tests, 0 failures and 0 errors on each variant, written at 00:48-00:49;
    - `fix2/final-build.txt` ends with `BUILD SUCCESSFUL` and lists the four `:test` tasks.
  - **The m4b runs:** the four logs each show eight `ok` and `OK <v>`.
  - **The reference shots:**
    - `compare -metric AE` gives 0 between the committed `rotto`, `riparato`, `tutto`, `kit-telaio` and `tuta-kit` and the `fix2` runs, on 1.21.1-neoforge and 1.20.1-forge;
    - neither commit adds or changes a PNG.
  - No covering test or run exercises N1: no sequence or world test changes the off hand during a station session after a payment.

### Out-of-Scope Observations
- **`docs/compat.md:277`** ("Riparare") describes `Payment.take` without the off-hand slot packet. This belongs to Task 8, as the review and the report say.
- **Design §19.5's `materiale` row** (`docs/superpowers/specs/2026-11-19-m4-stazione-design.md:912`) still puts the icon and the number under one brightness threshold. The script now measures the number with its own white threshold. One phrase would fix it when §19.5 is corrected for B17 and B18 (the review's note on concern 5).

### Verdict
**Fix round:** Findings remain open — N1 (Important, new breakage in the fix diff: after a -2 send, the inventory menu's record of the off hand stays stale); L1 and L2 addressed.
