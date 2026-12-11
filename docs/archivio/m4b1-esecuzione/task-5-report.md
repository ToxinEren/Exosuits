# Task 5 report: the repair widgets in the station screen

Status: DONE. Commit `973db18` on m4-stazione. It is signed (one `gpgsig` header), ends with both attribution lines and is not pushed.

The dispatch's BASE was e174972. The coordinator's memory commit `964dc1d` (docs/memoria only) landed in between and is the parent of `973db18`.

## What I implemented

### `client/StationLayout` (pure Java)

- **Rectangles.**
  - `MATERIAL` 81,52-99,70.
  - `REPAIR` 102,53-146,69.
  - `REPAIR_ALL` 148,53-207,69.
  - `MATERIAL_INSET = 1`: the icon and the veil sit one pixel inside the box.
- **`enum Material { NONE, OFF, ON, FREE }`.** `material(view)` returns, in order:
  1. `NONE` when `check` is `NO_TARGET`, in any game mode (design M4 §19.4 choice 5);
  2. `FREE` with `free`;
  3. `OFF` with a count of 0;
  4. `ON` otherwise.
- **Button rules.**
  - `repairButton` gives 24 and `repairAllButton` gives 25, only when `RepairRule.check(view.repairNeeds(), available)` is `READY`. `available` is `Long.MAX_VALUE` with `free`, otherwise the view's count.
  - Otherwise both are empty, so an off button sends nothing (choice 4).
- **`repairOffReason`.**
  - On `FULL`: `NONE_NEEDED` when the selection is `SELECT_ALL`, otherwise `NOT_NEEDED`. This is the server's rule.
  - On `NO_MATERIAL`: `MISSING_TIP`.
  - On `NO_TARGET` or `READY`: empty.
- **Plans.** `repairPlan` and `repairAllPlan` are `RepairRule.one` and `all` over the view's needs, with the same `available`.
- **Labels.** `unitsLabel(long)` gives "999+" above 999; `countLabel(int)` gives "99+" above 99. There is no guard on negative input: the inputs are a `Plan.units` and a view count, and both are already validated as non-negative.
- **Sprites.**
  - `repairSprite` and `repairAllSprite` pick `RIPARA_*` and `RIPARA_TUTTO_*` by `ButtonState`.
  - `materialSprite` gives `MATERIALE` for `ON` and `FREE`, and `MATERIALE_SPENTO` for `OFF` and `NONE`.
- **`lockButton(view)`** gives 26 only with `canToggleLock`. This is the lock rule moved out of `StationScreen.act` (design §15).
- The class Javadoc is updated.

### `client/StationRepairPanel` (new, `final`, package-private, 215 lines)

- **`update(view)`** rebuilds the icon only when the material id changes. The icon is the item of the id in the client registry, using `ResourceLocation.tryParse`, `BuiltInRegistries.ITEM.containsKey` and `get`. An id that does not parse, is unknown, or is air gives an empty icon. It never calls `RepairMaterial`, which would warn and fall back to iron.
- **`draw(...)`** draws:
  - the box sprite of the state;
  - unless the state is `NONE`, the icon at +1 with `renderFakeItem`;
  - with `ON`, the number with `renderItemDecorations(font, icon, x, y, countLabel(count))`;
  - with `OFF`, `MATERIALE_VELO` over the icon. The pose is translated to z 200, because items draw at z 150 and their numbers at 200, so the veil stays on top even with the depth test on.
  - the two buttons in `buttonState(on, pressed, hover)`, with labels centred like "Tutti": "Repair", and `REPAIR_ALL` with `unitsLabel(repairAllPlan(view).units())`. The label colour is `TEXT` when the button is on and `TEXT_DIM` when it is off.
- **`tooltip(view, x, y)`**, following design §19.4 choices 4, 5, 6, 8 and 13:
  - **Material box.** Nothing with `NONE`. Otherwise the item name (the id when the client does not know the item), then a grey line: "You have N" with the exact count, or "Free in creative".
  - **A lit button, one piece selected.** `repair_tip` with the plan's points actually given (the sum of the plan's points, which is that piece's capped points) and the cost "N name", composed in code. In creative the cost is the `free` text.
  - **A lit button, "All" selected.** `repair_reach` (reached of belowMax, from that button's plan), then a grey `cost` line, or `free`.
  - **An off button.** The `repairOffReason` text. `MISSING_TIP` gets the arguments "1" and the name.
  - **`NO_TARGET`.** Nothing.

### `client/StationScreen`

- `Widget.REPAIR` and `Widget.REPAIR_ALL` are added to `widgetAt`. Off buttons still claim the press, like the lock.
- `act` uses `repairButton`, `repairAllButton` and `lockButton`.
- The panel is created in `init()`, updated in `refresh()`, drawn in `renderBg` after the header and before the shield, the lock and the preview (inside the existing try/finally), and asked for tooltips.
- The Javadocs of the class, `renderBg`, `mouseClicked`, `act`, `refresh` and `tooltip` are updated.

### `station/StationTexts` and `lang/en_us.json` (English only, ruling B12)

- Eight constants, each with a Javadoc that cites the design and names no client class:
  - `REPAIR`, `REPAIR_ALL`, `REPAIR_TIP`, `REPAIR_REACH`;
  - `COST`, `HAVE`, `FREE`, `MISSING_TIP`.
- All eight are added to `KEYS`, after `REINFORCED`.
- The eight lines go into `en_us.json` right after `gui.redstone_exoframes.station.reinforced`, with the plan's exact English texts ("Repair", "All: %s", "+%s points, %s", "Pieces reached: %s of %s", "Cost: %s %s", "You have %s", "Free in creative", "You need: %s %s").

### `test/client/StationLayoutTest`

Four new `@Test` methods take it from 16 to 20 tests, and the variant total from 439 to 443.

Changes inside existing tests:
- `RESERVED_4B` loses the three repair rectangles, and its Javadoc is updated.
- `table()` takes `MATERIAL`, `REPAIR` and `REPAIR_ALL`.
- In `widgetsStayInsideTheScreenAndDoNotOverlap`, the three new rectangles must sit inside `PIECE_PANEL` and not overlap the header parts or the unmount arrow.
- `screenPointsAtNineSixtyByFiveFortyMatchTheSequence` checks:
  - `MATERIAL` is "36x36+326+142";
  - `DURABILITY_BAR` is "252x10+326+126";
  - the centres are "412,160" and "519,160";
  - both points hit their widget.

The four new tests:
- `repairButtonsSendOnlyWhenTheyCanDoSomething`: the full list from the brief. The no-target cases (cell, empty slot, Industrial helmet, "All" with only the Industrial) run in both survival and creative.
- `materialBoxShowsWhatThePlayerCanPay`:
  - `ON`, `OFF`, and `FREE` with a count of 0 and of 2;
  - `NONE` for the cell, an empty slot and the Industrial piece, in both modes;
  - `ON` with "All", where the Scrap pieces are at max and a damaged Industrial arm does not count.
- `repairWidgetsTakeTheirSpritesAndCappedLabels`:
  - the sprites for all four states, sized like their widgets;
  - `materialSprite` for all four `Material` values;
  - `MATERIALE_VELO` as big as the inset icon, 16x16;
  - the label caps from the brief.
- `lockClickSendsOnlyWithCanToggleLock`.

### `docs/compat.md:261` (deviation, see below)

Three precise additions to the `StationScreen`/`StationLayout` paragraph:
- the third panel class;
- the new rules and sprites;
- the repair row in the screen description, and "Ripara"/"Tutto" in the click sentence (no number from an off widget; an off widget still keeps the press).

## Tests and results

All of these ran on the committed tree. Nothing changed between the runs and the commit.

| Command | Result |
|---|---|
| `./gradlew --console=plain :1.20.1-forge:build :1.20.1-fabric:build :1.21.1-fabric:build :1.21.1-neoforge:build :1.20.1-forge:collectJar :1.20.1-fabric:collectJar :1.21.1-fabric:collectJar :1.21.1-neoforge:collectJar` | `BUILD SUCCESSFUL in 43s`. All four `test` tasks ran fresh. |
| JUnit count (the plan's loop) | 1.20.1-forge 443, 1.20.1-fabric 443, 1.21.1-fabric 443, 1.21.1-neoforge 443, each with 0 failures and 0 errors. That is the plan's 445 minus 2 (B12). |
| `bash tools/check_sources.sh` | `OK sources` |
| `bash tools/check_jars.sh` | `OK jars` |
| `bash tools/check_data.sh` | `OK data` |
| `bash tools/check_art.sh` | `OK art` |
| `bash tools/client/arm_measure.sh --selftest` | `OK arm_measure` |
| `bash tools/client/client_shot.sh --selftest` | `OK passi` |
| `EXO_ACCEPT_EULA=true bash tools/run_gametests.sh` (166 s) | `OK <variant>: 271 test obbligatori passati, nessun avviso fuori elenco` for all four variants. The text-key game test sees the eight new keys. |

### Step 5: the real client, `m4a_shots.sh`

| Variant | Time | Checks | Final line | `log-check.txt` |
|---|---|---|---|---|
| 1.21.1-neoforge | 188 s | nine `ok` | `OK 1.21.1-neoforge` | empty |
| 1.20.1-forge | 183 s | nine `ok` | `OK 1.20.1-forge` | empty |

Every measured value equals the values in the script header and the earlier runs:
- `scelta` 972;
- `smontaggio` 952 and a drop of 497;
- `montaggio` 0/0;
- `lucchetto` and `vista` 144;
- `rinforzato` 552;
- `risposta` 1040/1484/0;
- `rotazione` 24245 on neoforge and 24503 on forge.

This is as the brief expects. In creative with the pieces at max, the widgets stay in one state in every shot: the box with the iron-ingot icon and no number (`FREE`), and "Repair" and "All: 0" off.

I looked at `stazione-aperta` on both variants by cropping and viewing the piece panel:
- the box has the bronze frame (`MATERIALE`) and the ingot icon, with no number;
- "Repair" and "All: 0" use the dark off sprites with dimmed labels;
- the header and the bar are unchanged.

The piece-panel crop (268x236+318+72) of `stazione-aperta`, `girata`, `scelta-torso`, `montato` and `sbloccato` is pixel-identical between the two variants: `compare -metric AE` gives 0 for each.

The shots are not committed. They are in:
- `<scratchpad>/m4a-neoforge/`
- `<scratchpad>/m4a-forge/`

The repair-row crops I viewed:
- `<scratchpad>/neo-aperta-crop.png`
- `<scratchpad>/forge-aperta-crop.png`

### Extra: ad-hoc real-client runs of the states m4a never reaches, on both versions

The sequence is uncommitted:
- `<scratchpad>/adhoc-repair.sh`
- `<scratchpad>/adhoc-repair2.sh`, the same sequence with the variant as a second argument and two extra shots after `l`: 150 ingots, and a hover on the box.

The setup was m4a's station placement, then `exoframe debug wear scrap 3` (six broken pieces) left on the station with V, then survival, then opening the station.

| Run | Variant | Time | Shots | `log-check.txt` | Output folder |
|---|---|---|---|---|---|
| 1 | 1.21.1-neoforge | 138 s | 17 | empty | `<scratchpad>/adhoc-run/` |
| 2 | 1.20.1-forge | 161 s | 19 | empty | `<scratchpad>/adhoc-run-forge/` |

Comparing the 17 common shots between the two versions:
- The piece panel (268x236+318+72) is pixel-identical in every one: `compare -metric AE` gives 0 for each. This covers the veil, the number, the lit, hover and off sprites, the labels, the in-panel part of the tooltips and the result of the clicks on 24 and 25.
- On the wider crop 560x150+316+66, which holds the whole tooltips, the 7 to 14 differing pixels all sit at window x 803 and beyond. That is outside the screen (which ends at x 796), in the world behind it.

In the forge run:
- `l2-tanti-lingotti` shows "99+" in the box and "All: 22".
- `l3-riquadro-tanti` shows "Iron Ingot", then "You have 150".
- The difference between the "99+" shot and the creative shot without a number is bounded by `36x16+326+162` in window pixels, inside the box `36x36+326+142`. So the capped number and its shadow stay in the widget (Review Focus 4).

I viewed the shots on these contact sheets:
- run 1, shots a-i: `<scratchpad>/adhoc-sheet1.png`;
- run 1, shots j-q: `<scratchpad>/adhoc-sheet2.png`;
- run 2, the "99+" shots: `<scratchpad>/adhoc-sheet-forge-99.png`.

The sequence, in order:

| Step | What was on screen |
|---|---|
| 0 ingots | `OFF`: grey frame and the ingot veiled (so the veil does draw over the icon); both buttons off; "All: 0". |
| Hover Repair | "You need: 1 Iron Ingot". |
| Hover the box | "Iron Ingot", then "You have 0". |
| `give` 2 ingots | `ON` with the "2" number; both buttons lit; "All: 2". |
| Hover the box | "You have 2". |
| Hover Repair | "+45 points, 1 Iron Ingot", with the hover sprite. |
| Hover All | "+90 points, 2 Iron Ingot". |
| Click Repair | The first real click on 24 from the client. The helmet went to "Damaged 45 / 180" with the yellow bar, the box shows "1" and the label is "All: 1". |
| Click "All" (select), hover Repair, then hover All | Both show "Pieces reached: 1 of 6", then "Cost: 1 Iron Ingot". |
| Click All (25) | 0 ingots: veiled `OFF`, "All: 0". |
| Hover All | "You need: 1 Iron Ingot". |
| `gamemode creative` | `FREE` icon with no number; both buttons lit; "All: 22" (2 + 5 × 4). |
| Hover Repair | "Pieces reached: 6 of 6", then "Free in creative". |
| Hover the box | "Iron Ingot", then "Free in creative". |
| Select the cell in creative | `NONE`: dark frame, no icon; both buttons off; "All: 0". |
| Hover Repair | No tooltip. |

## TDD evidence

**RED (Step 2).**
- I first changed only `StationLayoutTest`, then ran `./gradlew --console=plain :1.21.1-neoforge:test --tests 'com.toxineren.exoframes.client.StationLayoutTest'`. It ended `BUILD FAILED in 3s`, with `Task :1.21.1-neoforge:compileTestJava FAILED`.
- There were 164 `error: cannot find symbol` lines, all on the new symbols: `Material` (the import at line 10 first), `MATERIAL` (line 190), `REPAIR`, `REPAIR_ALL`, `material`, `repairButton`, `repairAllButton`, `repairOffReason`, `repairPlan`, `repairAllPlan`, `unitsLabel`, `countLabel`, `repairSprite`, `repairAllSprite`, `lockButton`, `MATERIAL_INSET` and `MISSING_TIP`.
- This failure was expected: the step expects a compile stop on `MATERIAL`, and ruling B8 accepts a stop on any new symbol.

**GREEN (Step 3).** After the rules in `StationLayout` and the eight `StationTexts` constants, the same command gave `BUILD SUCCESSFUL in 4s`. The suite's XML shows `tests="20" failures="0" errors="0" skipped="0"`.

## Files changed (973db18)

- `src/main/java/com/toxineren/exoframes/client/StationLayout.java`
- `src/main/java/com/toxineren/exoframes/client/StationRepairPanel.java` (new)
- `src/main/java/com/toxineren/exoframes/client/StationScreen.java`
- `src/main/java/com/toxineren/exoframes/station/StationTexts.java`
- `src/main/resources/assets/redstone_exoframes/lang/en_us.json`
- `src/test/java/com/toxineren/exoframes/client/StationLayoutTest.java`
- `docs/compat.md` (one paragraph, line 261; outside the brief's `git add`, added by explicit path)

## Deviations from the brief

1. **`docs/compat.md:261` is changed although the brief does not list it.** That paragraph names the screen's panel classes, the `StationLayout` rules and the widgets that send numbers. After this task it would omit the third panel and the repair buttons. I added only those items, so the document stays true (as Tasks 3 and 4 did).
2. **`lang/it_it.json` is not touched** (B12). The eight keys are in `en_us.json` only.
3. **The commit subject is the brief's,** `client: ...`, although the commit also touches `station/`, the language file and `docs/`.
4. **The brief's `git add` names the `client` and `lang` directories.** I added the exact files instead.

## Self-review

- **Scope.**
  - Exactly four new `@Test` methods.
  - No game tests added.
  - `GuiMapTest` is unchanged: the three widgets are drawn by code, not baked into the background.
  - No new `Sprite` constants, so the sprite-sheet coverage test is unchanged.
  - No `isCreative()`.
  - No reference to `RepairMaterial` from the client.
- **Rules.**
  - The client uses only view data (unit points, material id, count, `free`) with `RepairRule`.
  - `NONE` comes before `FREE` (choice 5 over choice 8).
  - `NONE_NEEDED` is chosen by `selection == SELECT_ALL`, as on the server.
  - Labels are capped; tooltips carry the exact numbers.
- **Style.**
  - Every changed or new line is at most 120 characters, counted in characters. I rechecked this with Python on the five Java files as committed (`git show HEAD:<file>`): 0 lines over 120. Four lines had been rewrapped before the commit.
  - The only non-ASCII character is `§`.
  - Javadoc and comments are in Italian with ASCII apostrophes; identifiers and assertion messages are in English.
  - Comments cite only the design (choices 4, 5, 6, 8, 10, 11 and 13 of M4 §19.4). The plan's Decisions 8 and 21 are not named. The only "piano" hits are the name of `RepairRule.Plan`, as in Tasks 3 and 4.
  - The memory folder's forbidden-names grep, run over the diff and the new file, prints nothing.
  - `git diff --cached --check` is clean.
- **Fixed during the work.**
  - A placeholder constant in the first draft of `StationRepairPanel`'s "All" tooltip, before the first compile.
  - Four over-long Javadoc and comment lines.

## Issues, concerns and notes for later tasks

1. **Task 7: the m4a reference shots are now stale.** The `docs/test-in-gioco/m4a-screenshot/` shots (`stazione-aperta`, `scelta-torso`, `smontato` and `rinforzato` of 1.20.1-forge and 1.21.1-neoforge) still show the screen without the repair row. Design §19.1 item 7 gives redoing them to Task 7.
2. **Task 7: the m4a descriptions are incomplete.** The `m4a_shots.sh` header (step 6, what to look at in `stazione-aperta`) and `tools/client/README.md:172` do not mention the repair row. That README paragraph's "La sequenza non prova" list could name the repair widgets' states and tooltips, which `m4b_shots.sh` will measure.
3. **A server-only material leaves an empty box.** If the client does not know the material (a mod present only on the server), the box has no icon and therefore no number, because `renderItemDecorations` draws nothing for an empty stack. The tooltip shows the id and the count. The Javadoc says so; the real client never showed this case.
4. **The "N name" cost has no key.** The cost inside `repair_tip` ("1 Iron Ingot") is composed in code as `units + " " + name`, with no ninth key, because the plan has eight. English only, so the word order is fixed.
5. **Unseen in the real client, on either version.** The pressed sprite of the two buttons (I only clicked, I did not hold) and the `NOT_NEEDED` and `NONE_NEEDED` tooltips of off buttons (the JUnit tests cover their keys; the ad-hoc runs showed the `MISSING_TIP` text twice). Everything else in the repair row was seen on 1.21.1-neoforge and 1.20.1-forge, pixel-identical between them. The two Fabric variants were not run in the real client: they have the same code and run in the game tests.
