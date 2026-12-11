# Task 5 review: the repair widgets in the station screen

- **Range:** base e174972, head 973db18 (Task 5's own commit; the coordinator's memory commit 964dc1d in between is excluded). The checkout is clean at 973db18.
- **Paths:** relative to the mod's package root (the folder of `RedstoneExoframes.java` under `src/main/java/`), with tests under `test/`, as in the plan. Paths that start with `src/main/resources/`, `docs/`, `tools/` or `versions/` are from the checkout root. `scratchpad/...` is the session scratchpad whose full path `task-5-report.md` writes out.
- **How:** read-only. No Gradle, client or server run.
  - I compiled copies of `StationLayout` and of the four new tests with `javac` in a `mktemp -d` scratch folder, `scratchpad/review5-mut.FeXu`. I added one small wrapper test of my own with the new screen-point assertions, so the extracted set has 5 tests.
  - They ran against the committed classes of `versions/1.21.1-neoforge/build/classes/java/main` and the JUnit jars of the Gradle cache. I used them for mutation checks only.
  - My zoom crops are in that folder too (`zooms/`).

### Spec Compliance verdict

**Compliant.** The code meets every requirement of the brief, of design §5.3, §5.8 and §19 that this task touches (§19.1 item 5, §19.4 choices 4, 5, 6, 8, 9, 10, 11 and 13, §19.7), of plan Decisions 8 and 21, and of rulings B6, B8 and B12.

**The pure rules** (`client/StationLayout.java`, pure Java; `check_sources.sh` gives `OK sources`)

- **Rectangles.**
  - `MATERIAL` 81,52-99,70 (:73), `REPAIR` 102,53-146,69 (:75) and `REPAIR_ALL` 148,53-207,69 (:80). They equal `tools/art/gui_layout.py:33-35` and the plan's "Disposizione" table.
  - `MATERIAL_INSET` is 1 (:177).
- **`material` (:702-710).**
  - `NONE` comes first, when `check` is `NO_TARGET`, in any mode (Decision 21 / B6).
  - Then `FREE` with `free`, `OFF` with a count of 0, and `ON` otherwise.
  - With `FULL` the box stays `ON`, `OFF` or `FREE`, as the brief asks ("`ON` con Tutti e i pezzi riparabili al massimo").
- **`repairButton` and `repairAllButton` (:669-678)** give 24 and 25 only when `RepairRule.check(view.repairNeeds(), available)` is `READY`; otherwise they are empty.
- **`available` (:755-757)** is `Long.MAX_VALUE` with `free`, otherwise the view's count. This is exactly the server's rule (`station/StationActions.java:168-169`).
- **`repairOffReason` (:687-694).**
  - `FULL` gives `NONE_NEEDED` with selection 7, otherwise `NOT_NEEDED`. This is the server's rule (`StationActions.java:174-177`).
  - `NO_MATERIAL` gives `MISSING_TIP`.
  - `NO_TARGET` and `READY` give empty.
- **Plans and labels.**
  - `repairPlan` and `repairAllPlan` are `RepairRule.one` and `all` with the same `available` (:716-727).
  - `unitsLabel` gives "999+" above 999 (:734-736).
  - `countLabel` gives "99+" above 99 (:742-744).
- **Sprites (:518-546).** `RIPARA_*` and `RIPARA_TUTTO_*` follow the four `ButtonState`s. `MATERIALE` is for `ON` and `FREE`; `MATERIALE_SPENTO` is for `OFF` and `NONE`.
- **`lockButton` (:659-661)** gives 26 only with `canToggleLock`. `StationScreen.act` uses it (:380): the rule that §15 found inline in `act` is now pure and tested.
- **DEC-23 holds.** The client reads only view data: unit points per piece, `materialId`, `materialCount` and `free`. Neither `client/` file uses `RepairMaterial`, `isCreative()` or the client config.

**The click mapping** (`client/StationScreen.java`)

- `widgetAt` returns `REPAIR` and `REPAIR_ALL` (:341-346). An off widget still takes the press, like the arrow and the lock.
- `act` maps `REPAIR` to `repairButton(view)` and `REPAIR_ALL` to `repairAllButton(view)` (:378-379), then calls `number.ifPresent(this::send)` (:382). **An off button sends nothing**, so `replyClock.clear()` does not run either. This is design §19.4 choice 4 as corrected.
- On the client menu, `clickMenuButton` decodes 24 and 25 as writing actions, without a prediction, and returns true. So `send` does reach `handleInventoryButtonClick` (`station/StationMenu.java:334-342`).
- The ad-hoc real-client runs clicked 24 (h-riparato: helmet 0 to 45, box "1", "All: 1") and 25 (k-tutto-pagato).

**The panel** (`client/StationRepairPanel.java`: `final`, package-private, in `client/`)

- **`update` (:66-73)** rebuilds the icon only when the id changes. `materialIcon` (:207-214) uses `tryParse`, `containsKey` and `get`, and treats air as empty. `StationScreen.refresh` calls it (:423); `init()` creates the panel (:139).
- **`drawMaterial` (:117-138)** draws:
  - the state sprite;
  - except for `NONE`, the icon at +1 with `renderFakeItem`;
  - with `ON`, `renderItemDecorations(font, icon, x, y, countLabel(count))`;
  - with `OFF`, `MATERIALE_VELO` at z 200 in a push/pop with `finally`.
- **Buttons (:83-91, :144-150).**
  - The state is `buttonState(on, pressed, hover)`.
  - The label is centred exactly like "Tutti" (`client/StationFramePanel.java:155-156`).
  - The colour is `TEXT` when on and `TEXT_DIM` when off.
  - "All: N" uses `unitsLabel(repairAllPlan(view).units())`.
- **Tooltips (:98-196) follow Decision 8.**
  - The box has none with `NONE`. Otherwise it shows the name (or the id when the client does not know it), then a grey "You have N" with the exact count, or "Free in creative".
  - A lit button with one piece shows `repair_tip` with the plan's points actually given (capped, choice 13) and "N name", or the `free` text.
  - A lit button with "Tutti" shows `repair_reach` (reached of belowMax), then a grey `cost` or `free`.
  - An off button shows `repairOffReason`, with "1" and the name for `MISSING_TIP`.
  - With `NO_TARGET` there is no tooltip.
- **`StationScreen` wiring.** `renderBg` draws the panel inside the existing try/finally (:171-173), and `tooltip` adds its lines (:451). The Javadocs of the class, `renderBg`, `mouseClicked`, `act`, `refresh` and `tooltip` are updated and true.

**Texts (B12, §19.7)**

- Eight constants are in `station/StationTexts.java:46-72` and in `KEYS` (:104-108). Their Javadocs are Italian, cite the design and name no client class.
- The eight lines are in `src/main/resources/assets/redstone_exoframes/lang/en_us.json:89-96`, with the plan's exact English texts. `en_us.json` is the only file in that folder.
- The text-key game test reads `StationTexts.KEYS` (`gametest/ChargerGameTests.java:329`).

**English widths, measured.** I took the glyph advances from `ascii.png` of the 1.21.1 game jar in the Gradle cache. The real shots confirm them: "Repair" is 62 window px (31 GUI px) and "All: 22" is 58 (29 GUI px), at the computed offsets.

| Label | Advance | Visible | Widget | Margins |
|---|---|---|---|---|
| "Repair" | 32 | 31 | `REPAIR`, 44 px | 6 left, 7 right |
| "All: 999+" (the cap) | 42 | 41 | `REPAIR_ALL`, 59 px | 8 left, 10 right |
| "99+" (the cap) | 18 | 17, plus a 1 px shadow | `MATERIAL`, 18 px | 0 (see J2) |

So Review Focus 4 holds: both capped labels stay inside their widgets.

**JUnit and its strength** (`test/client/StationLayoutTest.java`)

- **Existing tests, changed.**
  - `RESERVED_4B` drops the three rectangles (:66).
  - `table()` and the header group take them (:686, :105). They must sit inside `PIECE_PANEL` and must not overlap the header (:134).
  - The screen points "36x36+326+142", "252x10+326+126", "412,160" and "519,160" are checked, plus `hits` on both centres (:190-203). I rechecked them by hand: 2·(82+81)=326, 2·(19+52)=142, 2·(82+124)=412 and 2·(82+177.5)=519.
- **The four new tests** cover the brief's full list:
  - `repairButtonsSendOnlyWhenTheyCanDoSomething` (:537). Its no-target cases run in both modes.
  - `materialBoxShowsWhatThePlayerCanPay` (:596).
  - `repairWidgetsTakeTheirSpritesAndCappedLabels` (:625).
  - `lockClickSendsOnlyWithCanToggleLock` (:463).
- **RED.** The implementer's `scratchpad/t5-red.log` shows `compileTestJava FAILED` and "82 errors". These are the 164 "cannot find symbol" lines the report counts, because the log prints each error twice. The first error is `StationLayout.Material` (line 10), and all errors are on the new symbols. Ruling B8 accepts this.
- **Mutation check (stronger evidence).** On the committed code the extracted tests are green: 5 tests (the four new ones plus my screen-point wrapper), 0 failures. I made 19 single mutations of `StationLayout`, and **18 fail** the tests:
  - `repairButton` always 24, or 24 unless `NO_TARGET`;
  - 25 replaced by 24, and 25 unless `NO_TARGET`;
  - `free` ignored;
  - `FREE` before `NONE`;
  - `FULL` treated as `NONE`;
  - `NONE_NEEDED` and `NOT_NEEDED` swapped;
  - a reason for `NO_TARGET`;
  - the server key `MISSING` instead of `MISSING_TIP`;
  - the lock without `canToggleLock`;
  - the boundaries of both labels;
  - `OFF` drawn lit;
  - `one` and `all` swapped in either plan;
  - an inset of 2;
  - a rectangle one pixel wider.

  The one survivor is J1.

**Counts.**

- 439 to 443 `@Test` at source level (`git grep` at both commits).
- The test results in `versions/*/build/test-results/test/` add up to 443 on each of the four variants, with 0 failures. `StationLayoutTest` has 20 tests.
- `scratchpad/t5-gametests.log` has four `OK <variant>: 271 test obbligatori passati, nessun avviso fuori elenco`.
- These match the dispatch: B12 gives 443 (the plan's 445 minus 2) and 271.

**Freshness of that evidence.**

- The five sources were last modified at 19:50:10 or earlier. The main class files are from 19:47 to 19:50:21, and the test class files from 19:50 to 20:02.
- The m4a runs were 19:53 to 19:57, the ad-hoc runs 19:58 to 20:13, the test XML 20:02 and the game-test log 20:06.
- The commit is from 20:07:15, and the tree is clean. So the runs used the committed code.

**The real client.** I opened `scratchpad/neo-aperta-crop.png`, `adhoc-sheet1.png`, `adhoc-sheet2.png` and `adhoc-sheet-forge-99.png`, and zooms I cropped from `adhoc-run/a-senza-ferro.png` and `adhoc-run-forge/l2-tanti-lingotti.png`. The widgets look as the design says:

- **`stazione-aperta`, creative, helmet at max.** The box is bronze (`FREE`) with the ingot and no number. "Repair" and "All: 0" use the off sprites with dimmed labels.
  - The crop is pixel-identical between 1.21.1-neoforge and 1.20.1-forge (`compare -metric AE` gives 0).
  - So is the piece-panel crop of the full shots.
- **Survival, 0 ingots.** Grey frame and the ingot under the veil; both buttons off. The tooltips read "You need: 1 Iron Ingot" and "Iron Ingot / You have 0".
- **Two ingots.** "2" in the box; "Repair" lit and in its hover sprite with "+45 points, 1 Iron Ingot"; "All: 2" with "+90 points, 2 Iron Ingot".
- **"All pieces".** "Pieces reached: 1 of 6 / Cost: 1 Iron Ingot".
- **Creative, "All pieces".** "All: 22", "Pieces reached: 6 of 6 / Free in creative" and "Iron Ingot / Free in creative".
- **Creative, the cell selected.** Dark frame, no icon, both off, "All: 0", and no tooltip on Repair: B6 as intended.
- **150 ingots.** "99+" in the box and "You have 150" in the tooltip.

**m4a_shots.sh regression.**

- `scratchpad/m4a-neoforge.out` and `m4a-forge.out` each have nine `ok` lines and the final `OK <variant>`, and their `log-check.txt` files are empty.
- Every value equals the header and the earlier runs: scelta 972, smontaggio 952 with a drop of 497, montaggio 0/0 (648 in hotbar slot 1), lucchetto and vista 144, rinforzato 552, risposta 1040/1484/0, rotazione 24245 and 24503.
- **Why the risk is low.**
  - In the sequence the selection only goes from the helmet to the torso. Both are at max in creative, so they are `FULL` and the box is `FREE`.
  - The helmet is unmounted while the torso is selected.
  - So the repair row is the same in every measured pair, and it lies inside the `scelta` box `408x236+178+72`. It has no magenta.
- Decision 14 asks for one variant per version, and the task ran two.

**docs/compat.md:261 (the change outside the brief's list)** is true of the code:

- the three panel classes;
- `lockButton`, `repairButton` and `repairAllButton`, "nessuno da un widget spento";
- the `material` states in order;
- `repairOffReason`, the plans and the caps;
- the three new sprite rules;
- the repair row;
- an off widget that keeps the press.

Plan Decision 3 ("i documenti restano veri a ogni task") justifies it. Lines 275 and 277 stay true. J3 to J5 list what is left.

**Style.**

- No changed line is over 120 characters, and `git diff --check` is clean.
- The only non-ASCII character in the added code lines is `§`: with `§` removed, a search for non-ASCII finds 0. Apostrophes are ASCII.
- Comments cite the design only. Every "piano" hit is `RepairRule.Plan`.
- There are no model or vendor names and no personal data in the diff.
- The commit is signed (one `gpgsig`), carries the brief's subject and the environment's attribution lines, and touches 7 files.

### Issues

**J1 — Minor — `test/client/StationLayoutTest.java:598-599`**
- **Scenario.** The box state is tested at counts 2 and 0 only. The mutant `materialCount() <= 1 ? OFF : ON` (box off with one ingot) passes every test: it is the only one of the 19 mutants that survives. §5.3 says "spento se ne ha zero". The code is right (`client/StationLayout.java:709`), but nothing pins the boundary.
- **Fix.** Add one assertion: `ON` for `repairView(broken, 0, false, 1)`.

**J2 — Minor (visual) — `client/StationRepairPanel.java:128`, `client/StationLayout.java:742-744`**
- **Scenario.** "99+" is 18 px of advance in an 18 px box. `renderItemDecorations` therefore starts it at x+17-18, which is the box's left frame column (GUI x 81). Its shadow ends on the right frame column (98) and on the bottom frame row (69). A zoom of `adhoc-run-forge/l2-tanti-lingotti.png` shows the white glyph over the bronze left border and shadow gaps in the bottom border.
- It stays inside `MATERIAL`, so Review Focus 4 holds and the implementer's bound `36x16+326+162` is right. It is the plan's cap.
- **Fix.** None required. If the owner minds, a two-glyph cap ("99", with the exact count in the tooltip) needs a plan decision. Otherwise the PC checklist (Task 8) can look at it.

**J3 — Minor (docs) — `docs/compat.md:279`**
- **Scenario.** "La schermata la mostra nel pannello del telaio, nell'intestazione e nell'anteprima" no longer lists every place that shows the view. Since this task the repair widgets show `free`, `materialId`, `materialCount` and the unit points too, fields that the same paragraph describes.
- **Fix.** Add "e nei widget della riparazione".

**J4 — Minor (docs) — `client/StationLayout.java:267-270`**
- **Scenario.** The Javadocs predate the four states:
  - `MATERIALE` says "quando il giocatore ne ha", but it is also the creative box with any count (`FREE`);
  - `MATERIALE_SPENTO` says "il giocatore non ne ha", but it is also the box with nothing to repair (`NONE`), even with material.

  `materialSprite`'s Javadoc (:537-540) is right.
- **Fix.** Add one clause to each, or point to `materialSprite`.

**J5 — Minor (docs, the deferred Task 9 C2 pattern) — `docs/compat.md:261`**
- **Scenario.** The new text names the widgets "Ripara" and "Tutto: N", but the screen shows "Repair" and "All: N" (§19.7). The paragraph already does the same with "Tutti", "Vuoto" and "Custodisce un'armatura".
- **Fix.** Fold it into C2, for Task 8's reread of compat.md.

**J6 — Minor (optional) — `client/StationRepairPanel.java:184-185, 193-194`**
- **Scenario.** In creative, a large config gives "All: 999+", but the tooltip shows "Free in creative" in place of the cost. So the exact units appear nowhere. Decision 8 says both "in creativa il testo `free`" and "il numero esatto è nel suggerimento". The code follows the first, and nothing is paid in creative.
- **Fix.** None needed. Task 8 can record the precedence in §20.

**J7 — Minor (deferred to Task 7, already in the implementer's notes) — `tools/client/m4a_shots.sh:36-42`, `tools/client/README.md:172`, `docs/test-in-gioco/m4a-screenshot/*-stazione-aperta.png`, `*-scelta-torso.png`, `*-smontato.png`, `*-rinforzato.png`**
- **Scenario.** The step-6 "da guardare" text, the README's reference-shot sentence and its "La sequenza non prova" list, and the reference shots themselves all predate the repair row.
- **Fix.** Design §19.1 item 7 gives these to Task 7.

Observation, not an issue: "Cost: 2 Iron Ingot" and "+90 points, 2 Iron Ingot" have no plural. These are the plan's English texts, for Task 8's text reread.

### Cannot verify

- I did not re-run any build, JUnit, game test or real client (the dispatch forbids it). The counts and runs above come from the implementer's artifacts on disk, whose timestamps match the committed tree.
- **Not seen in a real client:**
  - the pressed sprite of either button;
  - the `NOT_NEEDED` and `NONE_NEEDED` off tooltips (JUnit covers their keys);
  - a click on an off button. Code (`StationScreen.java:378-382`) and JUnit prove it sends nothing; no run clicked one;
  - a real "All: 999+" or a capped "+N points" (the widths are computed and checked against measured labels);
  - the single-piece creative tooltip "+N points, Free in creative";
  - the box of an unknown material (no icon, so no count; the Javadoc and the report say so).
- **The two Fabric variants** ran only the game tests and the JUnit. They have the same code, and Decision 14 asks for one variant per version.
- **My mutation checks** ran with Java 21 against the 1.21.1-neoforge classes only. The rules are pure Java with no Stonecutter directives, so the four variants compile the same source.

### Assessment: Approved

The rules, the click mapping (an off button sends nothing), the panel, the texts, the counts and the real-client evidence all match the brief and the binding design. The seven findings are Minor: a one-line test gap (J1), a cosmetic note on the plan's cap (J2), three documentation touches (J3 to J5), an optional precedence note (J6) and the items already deferred to Task 7 (J7). None blocks the task.
