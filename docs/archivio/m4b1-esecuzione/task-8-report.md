# Task 8: texts, documents, the PC checklist and the riporti — report

**Status:** DONE_WITH_CONCERNS (four small, deliberate readings of the brief; each is listed under "Concerns" with its reason).

**Commit:** one, on `m4-stazione`, not pushed: `259590a` "docs: checklist della 4b-1 (m4b1-riparare.md), indici, compat e riporti nel design". It is signed (`gpgsig` 1), carries the two attribution lines, and `git show --check` is clean. 13 files, +307 −37. I amended my own unpushed `c72ad1f` once, after the final self-check: the kit's waits became "almeno due secondi" in steps 15, 16 and 19, §19.5's `materiale` row got its number clause, and the no-plural item cites steps 7 and 9. Only documents changed, so the build and test results below still apply. No code, no `en_us.json` change, no run folder, scratch image or log committed. The tree is clean.

## What I implemented, step by step

### Step 1: the texts (no change needed)
- A script compared the 20 rows of the plan's "Testi" table with `en_us.json`: 20 of 20 identical.
- Every key of the table is in `StationTexts.KEYS` or `RepairKitItem.TEXT_KEYS`, except `item.redstone_exoframes.repair_kit`, an item name. The registry scan of `ChargerGameTests.everyItemAndBlockHasAnEnglishName` covers it (`ChargerGameTests.java:306-311`), as the preflight's F10 item 11 noted.
- Every key in the two lists is in `en_us.json`.
- `test ! -e src/main/resources/assets/redstone_exoframes/lang/it_it.json` holds (the English-only rule).
- `./gradlew --console=plain :1.21.1-neoforge:test --tests 'com.toxineren.exoframes.LangFilesTest'` gave `BUILD SUCCESSFUL in 3s`.

### Step 2: the checklist, `docs/test-in-gioco/m4b1-riparare.md` (new, 231 lines)
- **Form.** It follows `m4a1-banco.md`: intro, "Per capire quali jar hai", the language paragraph, "Cosa c'è da vedere", "Cosa non c'è ancora", "Già verificato nella sessione cloud", preparation A-F, 25 numbered steps in six sections, "Cosa riportare" and "Domande per il proprietario" (1, 2 and 14, each with the steps that show it, plus the builder's choices of §19.4).
- **Texts.** Mod texts are quoted in English exactly as `en_us.json` has them. Base-game labels are in Italian with the English in parentheses, taken from the game's language files (the shared `it_it.json` object and the `en_us.json` of both client jars), never from memory. Material names in mod texts follow the game's language ("+45 points, 1 Lingotto di ferro"), because they come from `getHoverName` and from a translatable reply argument.
- **Checked by script.** Every quoted string in the checklist was matched against the mod's `en_us.json` patterns and the base-game files of both versions. All mod strings and labels match. The unmatched quotes are section names, config keys, the `/clear` patterns and the two line halves of a reply that the reference shots show. The language-list names "Italiano (Italia)" and "English (US)" come from the `pack.mcmeta` language block.
- **What the steps cover** (the brief's list, with the dispatch's notes):
  - the station: in survival, "Repair" paid from the off hand, "All: N" from the hotbar, "All" with little iron (order and "Pieces reached"), the payment order (hotbar, inventory, off hand) and the cursor that never counts;
  - the off buttons and their tooltips, creative, and the cell or an empty place selected (Decision 21);
  - the replies in the cost row: the slot-taken reply, both lock replies, ~3 s and the next click, at GUI scales 2, 3 and 4, F11 and a resized window, and one step with the game in Italian (the mod's texts stay English);
  - the kit: recipe unlocked by copper, stacks of 16, last in the creative tab, its tooltip; inside the suit with the HUD coming back; on a placed frame (consumed in survival, not in creative); nothing to repair; elsewhere; the off hand inside the suit and, with a sword in the main hand, on a placed frame with the suit on (the worn HUD stays bar-only); shield, golden apple and bow in the off hand with clicks at least two seconds apart (the wait is one second, and a click at its edge can still fall inside it), then the known limit with two close clicks as an "annota" item; the held key and the double click (the cooldown lag) with an empty off hand, in the suit and on a placed frame; aimed at a bed;
  - waits written as "almeno due secondi" in steps 15, 16 and 19, so no click falls at the edge of the one-second wait;
  - the sounds `REPAIR` and `KIT`, first recognised with `/playsound`, then listened for in each step;
  - the config: the 3c and 4a files read silently and not rewritten; copper with `repairUnitFraction` 0.5 (and the kit still at 45); the unknown id with its WARN at world entry, and no first-use WARN;
  - the second player: the locked frame of another, and two kits on the same frame;
  - the log rule of `m4d-grafica.md`, with every ERROR and WARN of each session, its trace, and the three known lines named (Fabric's data fixer ERROR, the shader WARN, and step 24's own material WARN).
- **Views.** Every view the checklist asks to compare is one the cloud saw:
  - the `m4b-screenshot/` shots (`rotto`, `riparato`, `tutto`, `kit-telaio`, `tuta-kit`, `risposta`, `risposta-lucchetto`) and the redone `m4a-screenshot/`;
  - for the tooltips, Task 5's ad-hoc real-client runs. I looked at `adhoc-sheet1.png` and `adhoc-sheet2.png` in the scratchpad: "You need: 1 Iron Ingot", "Iron Ingot / You have N", "+45 points, 1 Iron Ingot", "+90 points, 2 Iron Ingot", "Pieces reached: 1 of 6 / Cost: 1 Iron Ingot", "Pieces reached: 6 of 6 / Free in creative", the cell's empty box.

  Each step that asks for something the cloud never showed says so explicitly. Those are: "This piece needs no repair", "No piece needs repair", the creative tooltips with a piece selected, the lock reply that locks, scales 3 and 4, the Italian game, the box switched off by iron on the cursor, the recipe-book search in Italian, and every kit case in steps 17-21.
- **The D2 head note.** The new checklist has it too, adapted: with jars older than 4b-1 this checklist cannot be done, so an error on `scrap` sends the assistant back to point A instead of to `rottame` (Concern 3).
- **Durabilities.** I traced them through every step, so each expected number follows from the step before: 45, 90, 135, "All: 2/4/5/10", "Pieces reached 2 of 5 / 1 of 5 / 4 of 4", and the kit's piece order.
- **Code lines.** "Chi scrive nomina la riga di codice che la rende vera" (§15): no checklist in `docs/test-in-gioco/` cites a `.java` line, so the checklist stays in their form, and the step → code table is below in this report.

### Step 3: the head note of `m4a-stazione.md`
`grep -c 'Con i jar della parte 4b-1' docs/test-in-gioco/m4a-stazione.md` gives **1**. The new text is one more paragraph inside the existing 4b-1 block (the one Task 9 wrote, which already holds that phrase), so the grep counts the single 4b-1 note (Concern 1).

The paragraph covers each line from the review findings, at today's line numbers (+59 from the review's):
- **Replies on the action bar and the old `failed` text.**
  - "Montare dal cursore" (:86) and "Il lucchetto" (:89): the reply now sits in the cost row.
  - "I messaggi della stazione" (:90) no longer holds; the `failed` reply is now "Change failed: see the server log".
  - The "I messaggi con la schermata aperta" paragraph (:160) no longer holds: no Esc after the click.
  - Step 16's "Un posto occupato" (:232) is read on screen, without Esc. The arm stays on the cursor and is then mounted on the left-arm place.
  - Step 17's second bullet (:237): the reply appears in the cost row.
  - Step 19 (:242): both lock replies are read on screen, without Esc.
- **"Cosa riportare".** The annotation for steps 16 and 19 changes. The new question at the end is now question 14, asked by `m4b1-riparare.md`.
- **The repair row.** It covers "Cosa c'è da vedere" (:79 and :82), the intro's "Riparare e verniciare arrivano con la parte 4b" (:7), "Cosa non c'è ancora" (:99) and step 10's screen.
- **The redone `m4a-screenshot/` shots**, which now show the repair row.
- **"Già verificato".**
  - `m4a_shots.sh` has nine checks, with `risposta`, so the "otto controlli" text and the last item of the cloud-does-not-prove list (:143) are superseded.
  - There are 281 game tests.
  - The two tests named at :106 now read the reply in the menu.
- **The log rule of `m4d-grafica.md`**, in place of "Cosa riportare"'s line about the mod's ERROR/WARN (:269-271). The note gives the command and the two known harmless lines.
- **The header pointer.** The pointer in the `m4a_shots.sh` header (:166-167), "le guarda la checklist della parte 4b-1", now names an existing checklist, and its step 13 does exactly that. `m4a_shots.sh` itself is outside this task's files and needed no change.

### D2: the debug-words line in all eight checklists
- A script moved the line "Le parole del comando di debug sono ora inglesi…" out of each 4b-1 block. It now sits in a head note of its own, right after that block: "> **Le parole del comando di debug** (con ogni jar): …".
- The eight files are `m3a`, `m3b`, `m3c`, `m3d`, `m4a-stazione`, `m4a1`, `m4c` and `m4d`.
- `m4d-grafica.md`'s note adds: "Il punto B, che usa i jar di prima della 4b-1, scrive già `rottame`". Point B itself is unchanged.

### Step 4: `README.md` and `tools/README.md`
Step 4's greps all pass:
- `grep -c '256 test' README.md` gives 0;
- `grep -rn 'm4b_shots' README.md tools/README.md` gives one line in each (README:40, tools/README.md:6);
- `grep -n 'm4b1-riparare' README.md` gives one line (:62, "Documenti").

`README.md`:
- **:7**: the kit's English name.
- **:11, Stato.**
  - "otto ricette" becomes "nove ricette", with the kit; I counted 9 recipe files per version.
  - "Riparare e verniciare arrivano con la parte 4b" now points at 4b-1 and 4b-2.
  - A 4b-1 paragraph is added. It refers to its checklist through "Documenti" rather than by file name (Concern 2).
- **:34**: "oggi 281 test".
- **:38 (E3)**: a number or true/false in place of the id is read as text and falls back by itself, with its `Config file` line; an array or an object still resets the whole file.
- **:40 (A1)**: `m4a_shots.sh` now lists the reply steps, "nove controlli" and "circa tre minuti". The `m4b_shots.sh` line is added, and `arm_measure.sh` also measures "della riparazione".
- **:62**: the checklist and `m4b-screenshot/`.
- **:65**: the M4b-1 plan.

`tools/README.md`:
- **:6**: `m4b_shots.sh` added to the list of sequences.
- **:34-39 (E1)**: the allowlist lines are all exact except the `client` line of the unknown material, which is "at most once". The default-config sequences never write it, and the dedicated-server step counts it once by itself.
- The kit already had its place in the art and data paragraphs (Task 6); I checked them: `--kit`, `repair_kit.png`, nine recipes and nine unlocks, 21 files per tree.
- The 120-column wrap is kept (checked in characters).

### Step 5: `docs/compat.md`, reread
- **`grep -n 'barra delle azioni'`, line by line.** Each hit is still true:
  - :135, the block's `no_frame` and `locked`;
  - :144, the charger;
  - :264, the exit key;
  - :266, the HUD keys;
  - :275, which says the buttons do not write there;
  - :278, `frame_gone`;
  - :396, `frame_item_full`.

  No sentence says the replies go to the action bar, that 24 and 25 are ignored, or that the kit icon is missing.
- **C2 and J5, fixed by content** (the dispatch's line numbers had shifted). These spots now read "All", "Empty", "All pieces", "Repair", "All: N", "Holds armour", "Reinforced", "The exoframe is no longer available at the station" and "Unlocked":
  - :252 and :261;
  - :276, the shield;
  - :277;
  - :278, `FRAME_GONE`;
  - :279;
  - :396.
- **:252** also gained the repair widgets, the shield and the lock in the `renderBg` and `renderContent` lists, which were missing.
- **J3 (:279)**: "e nei widget della riparazione".
- **:277**: the off-hand slot packet (containerId −2, slot 40) and its record (`setRemoteSlot` of slot 45), and why the whole inventory menu is not sent.
- **K3 (:434-435)**: :434 now says "un oggetto senza un uso suo (una spada, un blocco, un bastone)". The main-hand item with its own use (a shield), plus the deduced food, bow, crossbow and trident cases, moved there from :435. :435 keeps the cooldown case with the off-hand items.

  I re-checked the order with javap on 1.21.1 `Minecraft.startUseItem`: for an entity, `interactAt`, then `interact`, then the item's use, then the next hand. For a block, a `FAIL` returns before the item's use, which is why the kit does not start on a bed. `ShieldItem.use` calls `startUsingItem` and returns `consume`.

### Step 6: design §20, "Riporti della parte 4b-1" (and one line in §19.5)
- **The §19.5 pointer and the `materiale` row.** One line after the m4b check table says that §20 describes how the run changed that sequence. The table's `materiale` row also gets its number clause: white pixels in the number's place, `12x16+350+162`, with a threshold of its own.
- **§20 is self-contained**: no ledger ids, model names or personal data. It has five bullets:
  - **What the run changed of `m4b_shots.sh`.**
    - Step 10 runs in survival with bone meal in the off hand, and the server counts it before and after the click. That is the proof of the client result, shown by forcing the client branch to pass.
    - `kit-tuta` does whole-shot accounting.
    - `materiale` also measures the number.
    - `seconda-mano` and `chiusura` are new, so the sequence has nine checks, not seven. They come with the two payment fixes: the −2 slot packet (and why not the whole inventory menu), and `setRemoteSlot`.
  - **Measured facts.**
    - The ten thresholds of `m4b_shots.sh`, each with its measured value.
    - `MESSAGE_RECT` `128x24+416+392`.
    - `FRAME_RECT` `960x406+0+0`: at the sequence's camera the frame fills the view, so the rect leaves out only the bottom rows. The measured box was `960x398+0+0`, widened by 8 inside the shot.
    - The other first-variant rects.
    - `risposta`: 1040 and 1484 pixels, threshold 520, and `REPLY_HEIGHT_MIN` 30.
    - The durations: m4b 193-208 s, m4a 150-170 s, the dedicated server, and the game tests.
    - 443 and 281 tests (the two `LangFilesTest` checks left with the Italian file).
  - **Builder's choices made precise.**
    - Off without an icon wins in creative with nothing to repair (choice 5 over the letter of choice 8).
    - "All: 999+" in creative shows the exact units nowhere: free wins.
    - The kit and the other hand on the PC: clicks at least two seconds apart, the empty off hand, the sword.
  - **For the first part that touches `RepairMaterial`:** `SERVER_STARTED` would prove the hook on the four game-test servers; Fabric's game-test server does not fire `SERVER_STARTING`.
  - **For 4b-2:** a count before an item name, which has no plural today.

### Step 7: end-of-task commands
See the table below.

## Tests and results

| What | Command | Result |
|---|---|---|
| LangFilesTest (Step 1) | `./gradlew --console=plain :1.21.1-neoforge:test --tests 'com.toxineren.exoframes.LangFilesTest'` | `BUILD SUCCESSFUL in 3s` |
| No Italian file | `test ! -e src/main/resources/assets/redstone_exoframes/lang/it_it.json` | true |
| Builds | `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` | `BUILD SUCCESSFUL in 2s` (51 up-to-date, 1 from cache: no code changed) |
| JUnit, fresh | `./gradlew --console=plain :1.20.1-forge:test --rerun :1.20.1-fabric:test --rerun :1.21.1-fabric:test --rerun :1.21.1-neoforge:test --rerun`, then the plan's count | 443 on each variant, 0 failures and 0 errors, XML at 02:59. 443 is the brief's 445 minus the two `LangFilesTest` checks that left with the Italian file. |
| Checks | `bash tools/check_sources.sh`, `check_jars.sh`, `check_data.sh`, `check_art.sh` | `OK sources`, `OK jars`, `OK data`, `OK art` |
| Selftests | `bash tools/client/arm_measure.sh --selftest`, `bash tools/client/client_shot.sh --selftest` | `OK arm_measure`, `OK passi` |
| Game tests | `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh` (161 s) | `OK <v>: 281 test obbligatori passati, nessun avviso fuori elenco` on the four variants |
| Brief greps | Step 3 and Step 4 commands | 1; 0; one line in each README; one line |
| Quotes | a script over the checklist, the new m4a paragraph and the changed README/compat lines | every mod string matches an `en_us.json` value (with `%s`), every base-game label its language file |
| Hygiene | `git diff --check`, `git show --check HEAD`; a grep for `\u00` escapes, typographic apostrophes, model/vendor names and ledger ids on the added lines; widths of `tools/README.md` | clean (the only grep hit is the pre-existing "il piano" meaning `RepairRule.Plan` in compat.md:277) |

The first JUnit attempt put `--rerun` only at the end, which reruns only the last task. I repeated it with `--rerun` after each task, and the counts above come from that run.

**TDD:** not applicable (documents only). The checks that could fail were the brief's greps and the quote script; I ran both before committing.

## Expectations and the code that makes them true

The plan's §15 rule ("per ogni attesa chi scrive nomina la riga di codice che la rende vera"). Paths are under `src/main/java/com/toxineren/exoframes/`.

| Step | Expectation | Code |
|---|---|---|
| 1, 2 | 3c and 4a files: no `Config file` line, file not rewritten, no `repair` keys added | `configfile/ConfigFile.java:66-68` (writes only when the file is missing); `RedstoneExoframes.java:66-71` (a line only per problem); `ConfigFileTest` :152 and :171 |
| 3 | one kit per recipe, `_I_`/`CrC`/`_I_`, unlocked by copper; stacks of 16; last in the tab; two grey lines | `tools/gen_data.py:57`, `resources-mc1.21.1/data/.../recipe/repair_kit.json`, `.../advancement/recipes/equipment/repair_kit.json`; `content/ModItems.java:68-69`; `content/ModCreativeTabs.java:36`; `content/RepairKitItem.java:171-174` |
| 4 | `wear scrap 3` gives six broken pieces; BAR_ONLY HUD; V leaves the frame on the station | `frame/DebugWear.java:40` (`wear`: replaces the pieces), :100-106 (`durabilityFor`: 0 for a broken piece); `core/frame/HudLevel.java:32-39` |
| 5 | box OFF (veiled, no number), both buttons off, tooltips "Iron Ingot / You have 0", "You need: 1 …"; a click sends nothing | `client/StationLayout.java:702-710` (`material`), :669-678 (buttons), :687-694 (`repairOffReason`); `client/StationRepairPanel.java:117-138`, :156-164, :173-182; `client/StationScreen.java:368-382` (`act`) |
| 6 | box ON "1" with the off hand counted; "+45 points, 1 …"; one unit 0→45, Damaged; off hand emptied at once; smithing sound; no reply | `station/StationMenu.java:222-223` (view: unit points, material, `Payment.count`); `core/station/RepairRule.java:119`, :299 (`plan`); `station/StationActions.java:162-197` (`repair`; `DONE` without a reply at :197); `frame/Payment.java:75-108` (off-hand −2 packet and `setRemoteSlot`); `frame/FrameSounds.java:57`; `core/armor/PieceCondition.java` (45/180 is Damaged) |
| 7 | "All: 3", "+135 points, 3 …", to 180, hotbar slot emptied | `core/station/RepairRule.java:148-155` (`unitsToFull`, by excess), :299; `client/StationLayout.java:734-736` (`unitsLabel`) |
| 8 | box ON "5" at max; "This piece needs no repair"; torso "All: 4", "+180 points, 4 …" | `client/StationLayout.java:702-710`, :687-694; `core/station/RepairRule.java:215` (`check`: FULL) |
| 9 | "All" selects all; "Pieces reached: 2 of 5 / 1 of 5", "Cost: 2 …"; torso and left arm to 45; then "All: 5": torso 180, left arm 135 | `core/station/RepairRule.java:183-207` (`needs`, slot order), :299-319 (`plan`: one unit each / to full while material lasts; `reached`, `belowMax`); `client/StationRepairPanel.java:183-188`; `core/armor/PieceSlot.java:4-10` (order) |
| 10 | hotbar, then inventory, then off hand; the cursor never counts, Repair off with the stack on the cursor | `frame/Payment.java:41-51`, :75-115 (`payable`: `inventory.items` then off hand); `station/StationMenu.java:223` (count without the cursor) |
| 11 | creative: box FREE, "Free in creative", "+45 points, Free in creative", "All: 10", "Pieces reached: 4 of 4", nothing paid, "No piece needs repair"; cell or empty place: box NONE, no tooltip | `client/StationLayout.java:702-710` (NONE before FREE); `client/StationRepairPanel.java:161-162`, :184-194; `station/StationActions.java:168` (`instabuild`), :192-194 (no take when free) |
| 12 | slot-taken reply in the cost row, two lines, ~3 s; a click on "All" clears it; the lock replies; none after reopening | `station/StationActions.java:232-234` (SLOT_TAKEN), :210-222 (lock, replies at :218); `client/StationScreen.java:210-213`, :222-233 (`drawReply`), :390-395 (`send` clears); `client/StationLayout.java:142` (60 ticks), :851-889 (`ReplyClock`); `station/StationMenu` reply empty at opening |
| 13 | F11 and resizing do not bring a reply back; the scale changes only with the screen closed | `client/StationScreen.java:132-143` (`init` leaves the clock), :149-153 (`containerTick`); `KeyboardHandler.keyPress` handles F11 before the screen (javap, 1.20.1 and 1.21.1) |
| 14 | mod texts English, base-game names and "Inventario" Italian | only `en_us.json` (the game loads `en_us` under the chosen language); `client/StationRepairPanel.java:199-201` (`getHoverName`); `StationScreen` `playerInventoryTitle` (base game) |
| 15 | in the suit: worst piece first broken in order, "Helmet: +45", HUD to FULL, kit −1, anvil | `content/RepairKitItem.java:95-124`, :180-186; `core/station/RepairRule.java:270-283` (`worst`), :293 (`kitPoints`); `core/frame/HudLevel.java:38`; `frame/FrameSounds.java:58` |
| 16 | on a placed frame: message, frame refreshed, kit −1; in creative not consumed | `frame/FrameInteractions.java:112`; `content/RepairKitItem.java:139-167`, :181-183 (`instabuild`) |
| 17 | "Nothing to repair" on a full frame and in a full suit; "Use the kit …" elsewhere; kit kept | `content/RepairKitItem.java:104-114` (suit), :150-155 (placed) |
| 18 | off-hand kit with a sword on a placed frame repairs the placed frame, worn HUD unchanged; off-hand kit in the suit repairs the suit | `frame/FrameInteractions.java:127-130` (`clientResult`), :137-147 (`action`: off hand only when the main hand's action is NONE), :150-165 (`mainHandAction`: a sword is NONE); `ExoframeEntity.java:131-136`; javap `Minecraft.startUseItem` |
| 19 | single clicks at least two seconds apart: only the kit acts; close clicks: the shield rises (known limit) | `content/RepairKitItem.java:97-99` (client success with a worn frame), :184 (20-tick cooldown); javap `MultiPlayerGameMode.useItem` (PASS on cooldown) and `startUseItem` (next hand); `ShieldItem.use` (`startUsingItem`, `consume`); `docs/compat.md` "Limiti noti" |
| 20 | held key: about one kit per second; double click: one kit | `content/RepairKitItem.java:79`, :147-149 (placed: CONSUME while waiting); `ServerPlayerGameMode.useItem` checks the cooldown (javap, §19.4 choice 13) |
| 21 | aimed at a bed in the suit: no repair, "Leave the exoframe first" | `frame/SuitRestrictions.java:34-42`; javap `startUseItem` returns on FAIL before the item's use |
| 22 | locked frame of another: LOCKED, kit kept; two kits repair two pieces | `frame/FrameInteractions.java:106-109`, `frame/FramePermissions.canUse` (operator only in creative); `FrameInteractions.java:101` (each click rereads the record) |
| 23 | copper as material, 90-point units, iron untouched; the kit still 45 | `core/config/ConfigValidation.java:208-211`; `station/RepairMaterial.java:49-50`, :59; `station/StationActions.java:163-168` (fraction, material, `instabuild`); `content/RepairKitItem.java:189-191` (`damage.repairKitFraction`) |
| 24 | no `Config file` line; one WARN per world start, none at the menu; no first-use WARN; iron as fallback | `core/config/ConfigValidation.java:396-405` (form only); `station/RepairMaterial.java:50` (`SERVER_STARTING`), :59-70 (WARN and iron), :79-90 |
| m4a note | replies in the cost row, no Esc; repair row; redone shots; log rule | the same lines as steps 6-12; `tools/client/m4a_shots.sh` `risposta`; `m4d-grafica.md` "Cosa riportare" |

## Files changed

- `docs/test-in-gioco/m4b1-riparare.md` (new)
- `docs/test-in-gioco/m4a-stazione.md` (the 4b-1 note; D2)
- `docs/test-in-gioco/m3a-vedere-il-telaio.md`, `m3b-entrare-e-uscire.md`, `m3c-giocarci.md`, `m3d-braccio.md`, `m4a1-banco.md`, `m4c-hud.md`, `m4d-grafica.md` (D2)
- `README.md`, `tools/README.md`
- `docs/compat.md`
- `docs/superpowers/specs/2026-11-19-m4-stazione-design.md` (§19.5 pointer, §20)

The brief's `git add` lacks the seven older checklists; D2 touches them, so I added them by path.

## Self-review

- **Completeness.** I checked against the brief's seven steps and every dispatch note:
  - English only; B12 (443/281); B15 (`scrap`);
  - D2 in eight files; A1 = B3 line by line;
  - E1 and E3;
  - README:11 (nine recipes); README:40 and tools/README:6;
  - C2+J5, J3, K3, and compat:277;
  - B3 (seconds apart, empty off hand, sword) and the kit's real-client-only cases;
  - §20 with B6, J6, E4, B16, B17, B18 (with L1, L2, N1), `FRAME_RECT` and Task 7's values;
  - the §19.5 pointer;
  - the m4d log rule.
- **Fixed during self-review:**
  - The recipe-book note said `kit` would not find "Repair Kit" (it would).
  - An unverified half-sentence about larger windows.
  - A `/clear @s` while wearing the suit: it would also have emptied the armour slots. Step 19 now takes the suit off first.
  - Too few kits for step 20.
  - A needless `/give` in step 24.
  - A missing kit for step 14's tooltip check.
  - Step 25's order: the log is checked with the 3c file before an original file is restored.
  - "un Scrap Arm".
  - In compat.md, a sentence I had added claiming a block in the off hand does nothing on a quick second click. It would be placed if the click aims at a block, so I removed it.
- **Form.** Italian with ASCII apostrophes; no model or vendor names; no personal data. The design §20 cites no plan, task, ledger or review id.

## Concerns

1. **Step 3's grep.** `Con i jar della parte 4b-1` already appeared once in `m4a-stazione.md`, in Task 9's English-texts note. A separate new note with the same opening would make the grep 2, so the Step 3 text is a paragraph inside that same block. The count is 1, and that one note now carries everything 4b-1 changes for that checklist.
2. **README's "una riga" for `m4b1-riparare`.** README paragraphs are single lines, so naming the file both in "Stato" and in "Documenti" would give two. The file is named only in "Documenti"; the Stato paragraph says "con la sua checklist (in «Documenti», qui sotto)". The older parts name their checklist in both places, so this is a small departure from the README's own pattern, made to meet the brief's check.
3. **The D2 note in the new checklist.** The dispatch asked for "the same note". In this checklist the note says what to do on an error: with jars older than 4b-1 this checklist cannot be done, so go back to point A. The older checklists say to type `nudo`/`rottame`/`via` instead, which here would lead the assistant on with jars that have no repair.
4. **Unseen views.** The checklist marks each case the cloud never showed. Those are the not-needed tooltips, the creative single-piece tooltips, the lock reply that locks, scales 3 and 4, the Italian game, the cursor case, and every kit case of steps 17-21. Their expectations come from the code and javap, listed above. None of these is a view from a camera point except the kit on the bed and the HUD, which `tuta-kit` shows. I did not run a new real-client sequence: the task changes documents only, and the dispatch names the m4a and m4b shots as the proof.
5. **Not touched (outside this task's files):** the final-review minors from the ledger (L3, L4, N2, N3, J1, J2, J4, K1, K2, F1, F2, H1, H2, A2, E2, C3) are not in §20, because the dispatch lists what §20 records and those belong to the final review's fix wave.

## Fix round 1 (review T1)

**Status:** DONE. T2, T3 and T4 were not touched (deferred to the final review).

**Commit:** `957dc09` "docs: checklist della 4b-1, il letto del passo 21 resta a portata con la tuta addosso", on top of `7af4a26` (no amend, not pushed). It is signed (`gpgsig` 1), carries the two attribution lines, and `git show --check` is clean. One file, one line: `docs/test-in-gioco/m4b1-riparare.md`, step 21.

### What changed
Step 21 no longer has "Fai due passi indietro". The assistant now:
- stays where it placed the bed, two blocks away, with one sentence saying why (with the suit the eyes rise to almost 2.7 blocks and the click's reach stays 4.5, so a farther bed is not reached and the click would go into the air);
- puts the suit on and looks at the bed until the black outline of the targeted block appears around it, moving closer if it does not;
- only then right-clicks.

The expected result is unchanged: no repair and "Leave the exoframe first", then "Helmet: +45" on the grass beside the bed.

### Checks
- **The suit's eye height.** It is 1.62 × 1.65 = 2.673. The vanilla standing eye is 1.62 (javap: `float 1.62f` in 1.20.1 `Player`; `STANDING_DIMENSIONS` in 1.21.1). The scale is `frame/SuitSize.java:25` (`HEIGHT_SCALE = 1.65f`), applied to the eye by `SuitSize.eyeHeight`, :81-86, on 1.20.1, and through the dimensions, :73-75, on 1.21.1, where the eyes are part of the dimensions.
- **The reach with the suit on.** It is 4.5 in survival on both versions:
  - javap of 1.20.1 `MultiPlayerGameMode.getPickRange()`: `5.0f` in creative, else `4.5f`;
  - javap of 1.21.1: `Player.blockInteractionRange()` reads `Attributes.BLOCK_INTERACTION_RANGE`, whose default is `4.5d`, and the player's attribute supplier sets `4.5d`.

  The mod changes no reach. `compat/impl/FrameAttributesImpl.java:55-59` and :136 touch only movement speed, knockback resistance, armour, armour toughness and step height, and a grep of `src/main` for `PickRange`, `InteractionRange` or reach attributes finds nothing.
- **The distances**, with the player at the centre of its block, the bed's foot on the clicked grass block two ahead, and the bed's top 9/16 above the ground, so 2.111 below the eye:

  ```
  eye 2.673, vertical gap to the bed top 2.111
  fixed: no step back: nearest top edge 2.59, bed centre 3.27, far end 4.09 (reach 4.5)
  old: two steps back: nearest top edge 4.09, bed centre 4.97, far end 5.89 (reach 4.5)
  ```

  With the fix the whole bed is within 4.5. Before it, the bed's centre was 4.97 away, as the reviewer computed. The outline requirement covers a player standing off-centre.
- **The quoted texts of the step**, matched with the same script against the mod's `en_us.json` and the base game's language files:

  ```
  EN    'Red Bed'
  MOD   'pezzo: +45' ['message.redstone_exoframes.repair_kit.done']
  MOD   'Leave the exoframe first' ['message.redstone_exoframes.leave_frame_first']
  MOD   'Helmet: +45' ['message.redstone_exoframes.repair_kit.done']

  --- UNMATCHED ---
  ```

  "Letto rosso" is `block.minecraft.red_bed` in the game's Italian file.
- **Hygiene.** `git diff --check` is clean, with no `\u00` escapes.
- **No build was run.** The change is one line of a document that the build, the tests and the jars do not read, so the results above (443 JUnit, 281 game tests, all checks) still hold.
