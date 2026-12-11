# Task 8 re-review, fix round 1 (T1)

**Range:** fix base 259590a, head 957dc09.
- 7af4a26, inside the range, is the coordinator's memory commit (`docs/memoria/LEGGIMI.md` only). It is excluded.
- 957dc09 changes one line, `docs/test-in-gioco/m4b1-riparare.md:191`.
- The diff package has more context lines, but its changed lines are identical to the commit's.

**What I read:**
- T1 in `task-8-review.md`;
- the "Fix round 1 (review T1)" section of `task-8-report.md`, treated as claims;
- design M4 §19.6;
- step 21 and its neighbours at 957dc09.

**How:** read-only. I ran no Gradle, client, server or game test, and no git command that changes state. Javap ran
on the mapped jars in the Gradle cache. Java paths start at `src/main/java/com/toxineren/exoframes/`.

### Finding Verdicts

**T1 (Important), `docs/test-in-gioco/m4b1-riparare.md:191`: step 21 could put the bed out of the suit's reach. ADDRESSED.**

- **What changed.** A word diff of 259590a..957dc09 shows only these changes in the line:
  - "Fai due passi indietro," became "Resta dove sei: con la tuta gli occhi salgono a quasi 2,7 blocchi da terra e la
    portata del clic resta di 4,5 blocchi, quindi un letto più lontano non si raggiunge, e il clic andrebbe in aria."
  - "e, guardando il letto, clic destro" became "e guarda il letto: attorno a lui deve comparire il contorno nero del
    blocco puntato; se non compare, il letto è fuori portata: avvicinati finché compare. Poi clic destro".
  - Both halves of the reviewer's fix are there: the step back is gone, and the click waits for the outline.
- **The eye with the suit is 2.673**, so "quasi 2,7" is right.
  - `frame/SuitSize.java:25` sets `HEIGHT_SCALE = 1.65f`.
  - On 1.20.1, `mixin/PlayerSize120Mixin.java:30-34` returns `SuitSize.eyeHeight` (`SuitSize.java:80-85`): the
    vanilla eye height times 1.65 when standing. Javap of vanilla `Player.getStandingEyeHeight` gives `1.62f` standing.
  - On 1.21.1, `mixin/PlayerSize121Mixin.java:24-28` returns `SuitSize.dimensions` (`SuitSize.java:72-74`,
    `vanilla.scale(WIDTH / VANILLA_WIDTH, HEIGHT_SCALE)`).
    - Javap of the vanilla and NeoForge jars: `EntityDimensions.scale(FF)` multiplies `eyeHeight` by the height factor.
    - `Player.STANDING_DIMENSIONS` is `scalable(0.6f, 1.8f)` with eye height `1.62f`.
- **The block reach with the suit is 4.5 in survival on all four variants**, so "4,5 blocchi" is right.
  - **Vanilla 1.20.1 (the Fabric variant).** Javap of `MultiPlayerGameMode.getPickRange()`: `5.0f` in creative, else
    `4.5f`.
  - **Forge 1.20.1.**
    - Javap of the patched jar: `getPickRange()` returns `LocalPlayer.getBlockReach()`.
    - That is the `forge:block_reach` attribute, default `4.5D` (`ForgeMod.java:160` in
      `forge-1.20.1-47.4.29-sources.jar`). Only creative adds 0.5 (`IForgePlayer.java:38-41`).
    - `GameRenderer.pick` turns a block hit beyond that reach into a miss.
  - **1.21.1, vanilla and NeoForge.**
    - `Player.blockInteractionRange()` reads `Attributes.BLOCK_INTERACTION_RANGE`. The player's attribute supplier adds
      it at `4.5d`.
    - `GameRenderer.pick` passes it to `filterHitResult`, which turns a farther hit into a miss (`Vec3.closerThan`).
  - **The mod changes no reach.**
    - `compat/impl/FrameAttributesImpl.java:55-59` and `:136` touch only speed, knockback resistance, armour,
      toughness and step height.
    - No mixin in `mixin/` or `mixin/client/` targets `GameRenderer` or `MultiPlayerGameMode`.
    - `src/main` has no reach or interaction-range attribute.
- **The distances, recomputed.** The setup:
  - the eye is 2.673 above the grass and the bed top is 9/16 high, so the vertical gap is 2.1105;
  - the player stands at the centre of its block;
  - the bed's foot sits on the grass two blocks ahead (1.5-2.5 away), and its head is beyond (2.5-3.5).

  The results:
  - **Fixed step:** near top edge 2.589, top centre 3.272, far end 4.087. The whole bed is within 4.5.
  - **Old step (two steps back):** 4.087, 4.970 and 5.891. This confirms the review's 4.97.
  - **Off centre:** anywhere along the facing axis of the block, the near edge stays within 2.91 and the top centre
    within 3.67. Only the far end of the head can pass 4.5 (4.52 at the back edge). The outline rule covers that case.
  - **The suit's box** is 0.8 wide (`SuitSize.java:31`), so 0.4 on each side of the player's centre. At least 1.0
    separates that centre from the bed's near face, so staying put does not touch the bed. `frame/DebugWear.java:40-52`
    makes no room check.
- **The outline is the right gate.**
  - **When it is drawn.** Javap of `LevelRenderer.renderLevel` on 1.20.1 and 1.21.1 vanilla: `renderHitOutline` runs
    only when all of these hold:
    - the outline is on: `GameRenderer.shouldRenderBlockOutline`, true for a survival player with the HUD shown;
    - `Minecraft.hitResult` is a `BLOCK` hit;
    - the block is not air and is inside the world border.
  - **Forge and NeoForge.** Forge 1.20.1 and NeoForge 1.21.1 keep the same `BLOCK` test. They then fire their highlight
    event, which nothing in the mod cancels.
  - **The colour** is `(0, 0, 0, 0.4)` on both versions: black.
  - **The click reads the same field:** `Minecraft.startUseItem` uses the same `hitResult`.
  - **What this proves.** An outline on the bed means the click is a block click on the bed. No outline is drawn for:
    - a miss;
    - a placed frame in the line of sight (`entity/ExoframeEntity.java:149-150`, pickable).
- **The step still leads to the accepted limit, with no false report either way.**
  - **The click on the bed, inside the suit:**
    - `frame/SuitRestrictions.java:34-42` shows `SuitTick.LEAVE_FRAME_FIRST` for the main hand and returns
      `EventResult.interruptFalse()`.
    - Architectury turns that into `FAIL` on every loader:
      - **Fabric** (`architectury-fabric` 9.2.14 and 13.0.11): the `UseBlockCallback` lambda returns `asMinecraft()`,
        which is `FAIL`. Fabric API's client `interactBlock` hook (`fabric-events-interaction-v0` 0.6.6 and 0.7.14)
        returns any result other than `PASS`, and sends the packet only on `SUCCESS`.
      - **Forge 9.2.14 and NeoForge 13.0.11:** the handler cancels the event with cancellation result `FAIL`, and
        denies both block and item use. The patched `performUseItemOn` returns that result.
    - `Minecraft.startUseItem` then returns on `FAIL`, before `useItem`. Javap confirms this on four jars:
      - the vanilla 1.20.1 and 1.21.1 jars, which the Fabric variants run;
      - the Forge and NeoForge patched jars.
    - Inside the suit, the kit repairs only in `content/RepairKitItem.java:95-124` (`Item.use`), which is reached
      only through `useItem`. So the kit does not run: its count stays the same, and there is no message and no anvil
      sound.
    - "Leave the exoframe first" shows. On Forge and NeoForge, the server's copy has the same text.
    - This is design §19.6 (`docs/superpowers/specs/2026-11-19-m4-stazione-design.md:936`) and the step's "il kit
      **non** ripara …".
  - **A miss:** there is no outline, so the assistant does not click. That removes T1's false "the kit repairs on the
    bed".
  - **The closing click on the grass:** `RepairKitItem.use` repairs the worst piece of the fresh `wear scrap 3` suit,
    the helmet, by 45. It shows "Helmet: +45", on the grass or in the air. This part is unchanged.
  - **The step's own wording.** It keeps "È un limite accettato (design M4 §19.6), non un errore; annota se invece il
    kit ripara". "Cosa riportare" still asks about step 21 (`m4b1-riparare.md:209`).
- **The quoted texts.** The fix adds no new quoted label. The step's quotes all match:
  - "Red Bed" and "Letto rosso" are `block.minecraft.red_bed`:
    - in the `en_us.json` of the 1.20.1 and 1.21.1 client jars;
    - in the shared `it_it.json` asset, hash `9a07b41f…` in both asset indexes.
  - "Leave the exoframe first" is `message.redstone_exoframes.leave_frame_first` in the mod's `en_us.json`.
  - "Helmet: +45" is `message.redstone_exoframes.repair_kit.done`, "%s: +%s" (`RepairKitItem.java:185`), with
    `piece.redstone_exoframes.helmet` "Helmet" (`frame/SuitDamage.java:187-189`).
  - "pezzo: +45" is the checklist's own pattern, from `m4b1-riparare.md:33`.
- **Hygiene.**
  - The commit touches one file and one line.
  - `git show --check 957dc09` and `git diff --check 7af4a26 957dc09` are clean, and there are no `\u00` escapes.
  - The `regole.md` name grep on the added line prints nothing.
  - The commit object carries a signature header.

### New Breakage in the Fix Diff

None.
- The new sentence's numbers, "quasi 2,7" and "4,5", are right.
- "Contorno nero" matches the game's colour.
- "attorno a lui" refers to the bed. "del blocco puntato" says the outline is that of the targeted half.
- "avvicinati finché compare" is safe in the suit. Walking into the 9/16-high bed can at most step the player onto it.
  From there, the bed below is in reach and still outlined.
- Nothing else in the step or the file changed.

### Out-of-Scope Observations

- **Pre-existing: step 21 starts where step 20 leaves the assistant.**
  - That is suit off, in front of the step-16 frame, within its 3-block entity reach.
  - Steps 17-19 move away from the frames before putting the suit on. Neither the old step 21 nor the new one does.
    - `m4b1-riparare.md:175`: "Allontanati di cinque blocchi dai telai";
    - `:179`: "Lontano dai telai";
    - `:184`: "lontano dai telai".
  - Wearing the suit there is harmless: the frame neither pushes nor blocks (`entity/ExoframeEntity.java:36-37` and
    `:154-156`), and `DebugWear.wear` makes no room check.
  - A frame in the line of sight would still take a click:
    - for the bed click, the new outline rule catches this;
    - the closing click on "l'erba accanto al letto" has no such guard. A kit in the main hand on a placed frame goes
      to `RepairKitItem.usePlaced`, even inside the suit (`frame/FrameInteractions.java:82`, `:112`, `:150-153`). The
      client takes the click as `SUCCESS` (`:127-129`). The kit would then repair the frame, not the suit.
  - The risk is low, because the step says to look at grass. The old two steps back took the assistant out of that
    reach only sometimes.
  - A one-phrase fix for the final wave: "lontano dai telai" at the start of step 21.
- **Two nits in the report's fix-round section.** The checklist cites neither.
  - It cites `SuitSize.eyeHeight` at :81-86 and `dimensions` at :73-75; the file has :80-85 and :72-74.
  - Its 1.20.1 reach check reads the vanilla jar. On Forge 1.20.1, `getPickRange()` comes from the `forge:block_reach`
    attribute instead. That is also 4.5 in survival, so the conclusion holds.

### Verdict

**T1 is ADDRESSED, the fix diff adds no new breakage, and fix round 1 of Task 8 can close.** T2-T4 stay deferred to
the final review; I did not re-verdict them.

Step 21 now keeps the bed in the suit's reach and lets the assistant click only on an outlined bed. That makes the
click a block click on the bed, which the code refuses on all four variants. The step therefore leads to design §19.6's
accepted limit: no repair, and "Leave the exoframe first". The false "the kit repairs" of a miss can no longer happen.

Nothing was run in the game. The PC behaviour is reasoned from the code and javap.
