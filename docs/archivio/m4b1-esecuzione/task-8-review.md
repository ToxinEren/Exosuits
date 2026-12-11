# Task 8 review (spec compliance and quality)

Commit reviewed: `259590a` on `m4-stazione` (BASE `d034712`), 13 files, documents only. Read-only review: no Gradle,
client or server run; javap and the cached sources/jars only; scratch in the session scratchpad.

### Spec Compliance verdict

**Compliant with the brief, the dispatch and design §19/§15, with one Important checklist flaw (T1) and three Minor
ones.** Evidence:

- **Dispatch notes and rulings, each applied where it says.**
  - English only: `lang/it_it.json` absent (`test ! -e` true, `git ls-files | grep it_it` empty). The checklist
    quotes the mod in English and has a step with the game in Italian (`m4b1-riparare.md:159-165`).
  - B12: 443/281 in the checklist (`:50`, `:52`), `README.md:34` ("oggi 281 test") and §20 (`design:968`).
  - B15: every debug command in the checklist uses `scrap`/`off`.
  - D2: the old line was removed from inside the 4b-1 block of all eight checklists. A separate `> **Le parole del
    comando di debug** (con ogni jar)` blockquote now sits just before "Cosa c'è da vedere" in each:
    - m3a:22, m3b:44, m3c:87, m3d:27;
    - m4a-stazione:76, m4a1:59, m4c:42, m4d:24.
    The blank line before it makes it a block of its own, where an older-jar reader sees it. `m4d-grafica.md:24`
    adds that point B already writes `rottame` (`:88`, `:91`). The new checklist has the adapted note (`:11`).
    The steps of the older files really use `bare`/`scrap`/`off`; only m4d point B uses `rottame`.
  - A1 = B3: `README.md:40` now says "nove controlli, circa tre minuti" and names the reply steps. The m4a note
    (`m4a-stazione.md:68-74`) covers each line of the review at today's numbering:
    - 27→94 and 30→97: the reply now sits in the cost row;
    - 31→98: the `failed` text is now "Change failed: see the server log";
    - 47→114: the two tests now read the reply in the menu;
    - 101→168: no Esc;
    - 173→240, 178→245 and 183→250;
    - the Cosa-riportare annotation (277) and log rule (279), the question (293), and the cloud list (151).
    The header pointer of `m4a_shots.sh:167` now resolves to step 13.
  - E1: `tools/README.md:35-39` is true. `log_allowlist.txt:64` is the only line with a non-exact count (`client | 1`);
    lines 29-60 are `=N` or per-loader.
  - E3: `README.md:38` is true of `ConfigValidation.itemId` (`:396-407`). Gson's string adapter reads a number or a
    boolean as text; an array or an object throws, and `ConfigFile.load` then falls back for the whole file.
  - README:11 says nine recipes: nine files in each data tree.
  - C2+J5, J3 and K3: `compat.md:252`, 261, 276-279, 396, 434 and 435 are done. No Italian quote of a mod text is
    left (the remaining Italian quotes are section names).
  - compat:277: the −2 packet for slot 40 and `setRemoteSlot(45)` match `Payment.java:101-106`.
  - B3: the step with the shield and food uses clicks at least 2 s apart (`:184`). The held-key step empties the off
    hand (`:190`), and the weapon step uses a sword (`:179`). §20 records this.
  - The kit cases that only a real client shows are steps 19-21. The client/server cooldown lag is covered by the
    double click in step 20.
  - §20 records B6, J6, E4, B16, B17, B18 with L1/L2/N1, `FRAME_RECT` and Task 7's values. §19.5 has its pointer
    (`design:919`), and its `materiale` row has the number clause (`design:912`).
- **The checklist** has the form of `m4a1-banco.md`:
  - the intro and how to recognise the jars;
  - the sections "Cosa c'è / Cosa non c'è / Già verificato", preparation A-F and 25 steps;
  - "Cosa riportare" with the m4d log rule, word for word plus the step-24 WARN (`:212`);
  - questions 1, 2 and 14, matching design §9 (`:220-222`).

  Every base-game label was checked against the shared `it_it.json` (hash 9a07b41f…) and both `en_us.json`. Every mod
  string was checked against `en_us.json`. All match, including "Allow Commands" on 1.21.1
  (`selectWorld.allowCommands.new`), "Sostituito una casella di … con …" and "Trovato una corrispondenza di …".

  I traced every expected number through RepairRule, `StationLayout.material`/`repairOffReason` and
  `StationRepairPanel.tooltip`. All hold:
  - "All: 1/3/4/2/5/10";
  - "Pieces reached 2 of 5 / 1 of 5 / 2 of 5 / 4 of 4";
  - the durabilities 45/90/135/180;
  - Damaged at exactly 90 (`PieceCondition:26`);
  - Intact at 135;
  - the payment order (`Payment.java:111-115`);
  - the cursor excluded;
  - the kit's worst-piece order (`RepairRule:270-283`).

  Also verified: the `/give` targets (`Inventory.getSlotWithRemainingSpace` checks the selected slot, then the off
  hand, which is empty at each give) and the reference shots (all 14 cited files exist; each shot matches its
  description).
- **The report's step-to-code table**, sampled on steps 1-2, 3, 4, 5, 6, 7, 9, 10, 11, 12, 13 and 15-24 (all the kit
  steps and all the payment steps). Every cited line says what the table claims. Examples:
  - `StationLayout:669-678/687-694/702-710`, `StationScreen:368-382/390-395`, `StationLayout:851-889`;
  - `RepairKitItem:95-124/139-167/180-186`, `FrameInteractions:106-109/112/127-130/137-165`,
    `SuitRestrictions:34-42`;
  - `FramePermissions.canUse:28-37` (an operator only in creative), `Payment:41-51/75-115`,
    `RepairMaterial:50/59-70/79-90`.
  - javap on 1.20.1 `Minecraft.startUseItem` confirms the order `interactAt`, `interact`, `useItemOn`, and the return
    on `FAIL` before `useItem`.
  - javap on both versions' `KeyboardHandler.keyPress` confirms that F11 and F2 are handled before the screen.
- **README.md, tools/README.md and compat.md**: every changed sentence is true of the code and the tools. That
  covers the counts, the nine checks of `m4b_shots.sh`, the off-hand packet and its record, and the kit (the recipe,
  stacks of 16, the tab order at `ModCreativeTabs:36`, the cooldown at `RepairKitItem:79`). `tools/README.md` stays
  within 120 characters.
- **§20.**
  - The ten thresholds and the measured values equal the head of `m4b_shots.sh:195-282` (MESSAGE/FRAME/OFFHAND/HAND/
    NUMBER/ARMOR/SLOT0 rects).
  - The `risposta` values equal `m4a_shots.sh:260-268`.
  - The durations equal Task 7's report (m4b 196/208/193/197 and 174/187/171/175; m4a 150-170; Done 0.828-3.385 s;
    Gradle 17-23 s; game tests 141-171 s).
  - E4 checks out: Architectury Fabric maps Fabric API's `SERVER_STARTED`, and Fabric API fires it in
    `MinecraftServer.runServer`.
  - No names, no personal data, no ledger ids. A grep of the added lines for the forbidden names (`regole.md`) and
    for ledger ids is clean.
- **Counts.** The JUnit XML gives 443 on each variant, 0 failures, written at 02:59. The game-test logs of each
  variant (03:02-03:03) say "All 281 required tests passed", and 281 = 282 `add(tests,` minus the one in
  `GameTestKit`'s Javadoc.
- **The implementer's four interpretations** are all acceptable:
  1. The m4a paragraph sits inside the existing 4b-1 block, so the grep gives 1.
  2. The checklist is named only in "Documenti".
  3. The adapted D2 note sends an older-jar reader back to point A: this checklist cannot be done with those jars.
  4. Views are marked instead of shown by a new run. This holds, except for T2.

### Issues

- **T1 — Important — `docs/test-in-gioco/m4b1-riparare.md:191` (step 21, the kit aimed at a bed).**
  - **The setup can leave the bed out of reach.** The bed's foot is placed "a due blocchi da te", then "Fai due
    passi indietro", then the suit goes on. With the suit the eye is at 1.62 × 1.65 = 2.67 (`SuitSize.java:80-85`;
    compat.md:287). The block reach stays 4.5 in survival (1.20.1 `getPickRange`; 1.21.1 `blockInteractionRange`),
    and the mod does not change it.
  - **The numbers.** If "due passi" is read as two blocks, the bed spans 3.5-5.5 blocks horizontally from the
    player, and its top is 2.11 below the eye. Only its nearest ~0.47 block is within 4.5: √(3.975² + 2.11²) ≈ 4.5.
    The bed's centre is ≈ 4.97 away.
  - **Scenario.** The assistant looks "at the bed" (its centre) and clicks. That is a miss, so
    `Minecraft.startUseItem` goes straight to the item's use. The kit repairs ("Helmet: +45", anvil), and "Leave the
    exoframe first" never appears. Following the step to the letter, the assistant records that the accepted limit
    of design §19.6 does not happen, a false finding about `SuitRestrictions`. With one block back, the bed is in
    reach and the step works.
  - **Fix.** Drop "Fai due passi indietro" (or write "un passo"). Add "con il bordo nero del mirino attorno al letto:
    se non c'è, avvicinati finché compare".
- **T2 — Minor — `m4b1-riparare.md:120` (step 3) and `:92` (the list of what the cloud does not prove).**
  - Step 3 asks to look at two things no cloud real client ever showed:
    - the kit's tooltip, "Repair Kit" with its two grey lines (Task 6 checked it only by key: task-6-report
      item 3);
    - the kit as the last item of the "Redstone Exoframes" tab.
  - Neither step 3 nor `:92` marks them, while the report says every unseen view is marked. Both are low-risk:
    `RepairKitItem.tooltip:171-174` and `ModCreativeTabs:36`.
  - **Fix.** Add them to the `:92` list (or say "nel client del cloud non visti" in step 3).
- **T3 — Minor — `m4b1-riparare.md:36` (and the limits paragraph `:39`).**
  - The paragraph overstates "dalla seconda mano: dentro la tuta sempre". Inside the suit, a main-hand item with
    its own use takes the click before the off-hand kit (`Minecraft.startUseItem` tries the main hand first): a
    shield, food or a bow, or a block on a block click.
  - "con … la mano vuota nella principale vince la principale (… entra nel telaio)" is not true with the suit on.
    The main-hand ENTER action is refused with "You are already inside an exoframe", and the off-hand kit is not
    used either (`FrameInteractions:137-165`).
  - No step exercises either case, so no false report follows.
  - **Fix.** Write "dentro la tuta, se la mano principale non usa da sé il suo oggetto (vuota, una spada)". Also add
    "con la tuta addosso, la mano vuota fa rifiutare l'ingresso e il kit non ripara".
- **T4 — Minor — `m4b1-riparare.md:224` and `:231`.**
  - The intro calls the list "le scelte di design M4 §19.4", but its last bullet, no plural before the item name, is
    a §20 riporto (B16), not a §19.4 choice.
  - **Fix.** Write "§19.4 e §20".

Outside the diff (pre-existing, not this task's lines): `m3a-vedere-il-telaio.md:3` and `m3b-entrare-e-uscire.md:3`
still name the PC assistant by its personal name, against `regole.md` ("l'assistente sul PC"). Task 8 edited these
two files (D2) but not those lines. This is for the coordinator to decide; it is not a Task 8 finding.

### Cannot verify

- The PC behaviours the checklist marks as unseen. These are:
  - scales 3 and 4 and when the game offers 4;
  - where the Italian game wraps lines;
  - the bed click on Forge/NeoForge;
  - the held-key cadence ("tre o quattro" kits in 3 s depends on the client receiving the cooldown packet);
  - the second-player LAN flow.

  I reasoned each from code and javap; none was run.
- Builds and suites were not re-run, per the assignment. The counts come from the existing XML and game-test logs,
  whose times precede the 03:03 commit.
- `MultiPlayerGameMode.useItem` / `ServerPlayerGameMode.useItem` and the cooldown internals: I did not re-javap them
  and relied on design §19.4 (choice 13) and compat.md:435. I did verify `startUseItem`, `KeyboardHandler` F11/F2 and
  the `SERVER_STARTED` wiring.
- Task 5's ad-hoc tooltip shots live only in the session scratchpad (`adhoc-sheet1.png` and `adhoc-sheet2.png`). I
  looked at them: they show the tooltips the report lists. They are not in the repo.
- The report's m4a line numbers are BASE numbers (for example "Montare dal cursore :86"), while today it is :94
  (+8 after this commit). This does not affect the delivered note.

### Assessment: Needs fixes

One Important item, T1: step 21 can put the bed out of the suit's reach and produce a false "the kit repairs on a
bed". It is a one-line fix. T2-T4 are Minor and can be deferred or fixed in the same pass. Everything else is
accurate and complete:
- the dispatch rulings, D2, the m4a note and the README/compat edits;
- §20 and its values;
- the counts, and the checklist's other 24 steps and their code lines.
